#!/usr/bin/env python3
"""Verifica la API real con una base MySQL temporal y genera un informe."""
import argparse
import base64
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
import json
import os
from pathlib import Path
import re
import secrets
import signal
import socket
import subprocess
import time
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen
import uuid

RAIZ = Path(__file__).resolve().parents[1]


def leer_entorno():
    archivo = RAIZ / '.env'
    if not archivo.exists():
        raise RuntimeError('Copia .env.example a .env y completa sus valores.')
    valores = {}
    for linea in archivo.read_text().splitlines():
        linea = linea.strip()
        if linea and not linea.startswith('#') and '=' in linea:
            clave, valor = linea.split('=', 1)
            valores[clave.strip()] = valor.strip().strip('\"\'')
    for clave in ['MYSQL_ROOT_PASSWORD', 'ADMIN_EMAIL', 'ADMIN_PASSWORD']:
        if not valores.get(clave):
            raise RuntimeError(f'Falta configurar {clave} en .env.')
    return valores


def mysql(consulta, valores):
    entorno = os.environ.copy()
    entorno['MYSQL_PWD'] = valores['MYSQL_ROOT_PASSWORD']
    resultado = subprocess.run(
        ['docker', 'compose', 'exec', '-T', '-e', 'MYSQL_PWD', 'mysql',
         'mysql', '-u', 'root', '-N', '-s', '-e', consulta],
        cwd=RAIZ, env=entorno, capture_output=True, text=True,
    )
    if resultado.returncode:
        raise RuntimeError('No se pudo ejecutar MySQL. Revisa Docker, compose.yaml y .env.')


class Verificacion:
    def __init__(self, puerto):
        self.base = f'http://127.0.0.1:{puerto}/api/v1'
        self.peticiones = []
        self.casos = []

    def pedir(self, metodo, ruta, datos=None, token=None, esperado=200, origen=None):
        cabeceras = {'Content-Type': 'application/json'}
        if token:
            cabeceras['Authorization'] = 'Bearer ' + token
        if origen:
            cabeceras['Origin'] = origen
        cuerpo = None if datos is None else json.dumps(datos).encode()
        inicio = time.monotonic()
        try:
            respuesta = urlopen(Request(self.base + ruta, data=cuerpo,
                                       headers=cabeceras, method=metodo), timeout=20)
            codigo = respuesta.status
            contenido = respuesta.read()
            encabezados = dict(respuesta.headers)
        except HTTPError as error:
            codigo = error.code
            contenido = error.read()
            encabezados = dict(error.headers)
        permitidos = esperado if isinstance(esperado, list) else [esperado]
        self.peticiones.append({
            'metodo': metodo, 'ruta': ruta, 'esperado': permitidos,
            'obtenido': codigo, 'correcto': codigo in permitidos,
            'milisegundos': round((time.monotonic() - inicio) * 1000),
        })
        if codigo not in permitidos:
            raise AssertionError(f'{metodo} {ruta}: esperado {permitidos}, obtenido {codigo}.')
        return (json.loads(contenido) if contenido else None), encabezados

    def caso(self, nombre, funcion):
        inicio = len(self.peticiones)
        try:
            funcion()
        except Exception:
            self.casos.append({'nombre': nombre, 'correcto': False,
                               'peticiones': len(self.peticiones) - inicio})
            raise
        self.casos.append({'nombre': nombre, 'correcto': True,
                           'peticiones': len(self.peticiones) - inicio})
        print('OK:', nombre)

    def ejecutar(self, valores):
        pedir = self.pedir
        contexto = {}

        def autenticacion():
            pedir('POST', '/auth/login', {'email': valores['ADMIN_EMAIL'], 'password': 'incorrecta'}, esperado=401)
            login, _ = pedir('POST', '/auth/login', {
                'email': valores['ADMIN_EMAIL'], 'password': valores['ADMIN_PASSWORD'],
            })
            contexto['admin'] = login['token']
            assert login['tipo'] == 'Bearer' and len(login['token'].split('.')) == 3
            parte = login['token'].split('.')[1]
            contenido = json.loads(base64.urlsafe_b64decode(parte + '=' * (-len(parte) % 4)))
            assert contenido['rol'] == 'ADMIN' and contenido['exp'] > time.time()
            pedir('GET', '/usuarios', esperado=401)
            pedir('GET', '/usuarios', token=contexto['admin'])
            renovado, _ = pedir('POST', '/auth/renovar', token=contexto['admin'])
            assert renovado['tipo'] == 'Bearer' and renovado['token']
            partes = contexto['admin'].split('.')
            partes[2] = ('A' if partes[2][0] != 'A' else 'B') + partes[2][1:]
            pedir('GET', '/usuarios', token='.'.join(partes), esperado=401)
        self.caso('Login, JWT, renovación y rechazo de un token alterado', autenticacion)

        def clientes():
            for numero in [1, 2]:
                email = f'cliente-{numero}@integracion.example'
                usuario, _ = pedir('POST', '/auth/registro', {
                    'nombre': f'Cliente {numero}', 'email': email,
                    'password': 'prueba123', 'fechaNacimiento': '2000-05-15', 'rol': 'ADMIN',
                }, esperado=201)
                assert usuario['rol'] == 'CLIENTE' and 'password' not in usuario
                login, _ = pedir('POST', '/auth/login', {'email': email, 'password': 'prueba123'})
                contexto[f'cliente{numero}'] = login['token']
            pedir('GET', '/usuarios', token=contexto['cliente1'], esperado=403)
        self.caso('Registro de clientes y permisos limitados', clientes)
        admin = contexto['admin']
        cliente = contexto['cliente1']
        otro = contexto['cliente2']

        def catalogo():
            _, encabezados = pedir('GET', '/productos', origen='http://localhost:5174')
            assert encabezados.get('Access-Control-Allow-Origin') == 'http://localhost:5174'
            categoria, _ = pedir('POST', '/categorias', {'nombre': 'Categoría de prueba', 'valor': 'categoria-prueba'}, admin, 201)
            contexto['categoria'] = categoria['id']
            producto = {'nombre': 'Postre de prueba', 'descripcion': 'Producto de verificación',
                        'tamano': 'Individual', 'imagen': '/img/Mousse de Chocolate.png',
                        'precio': 10000, 'stock': 5, 'categoria': {'id': categoria['id']}}
            creado, _ = pedir('POST', '/productos', producto, admin, 201)
            contexto['producto'] = creado['id']
            contexto['datosProducto'] = producto
            pedir('GET', f'/productos/{creado["id"]}')
            pedir('PUT', f'/productos/{creado["id"]}', producto, admin)
            pedir('POST', '/productos', producto, cliente, 403)
            pedir('PUT', f'/productos/{creado["id"]}', {**producto, 'stock': -1}, admin, 400)
            pedir('DELETE', f'/categorias/{categoria["id"]}', token=admin, esperado=409)
        self.caso('CORS, CRUD de catálogo y validación del stock', catalogo)

        def cuenta():
            datos = {'nombre': 'Casa', 'direccion': 'Calle de prueba 123', 'comuna': 'Santiago', 'telefono': '912345678'}
            direccion, _ = pedir('POST', '/cuenta/direcciones', datos, cliente, 201)
            ruta = f'/cuenta/direcciones/{direccion["id"]}'
            pedir('PUT', ruta, {**datos, 'nombre': 'Casa nueva'}, cliente)
            pedir('DELETE', ruta, token=otro, esperado=404)
            pedir('PUT', '/cuenta/metodo-pago', {'metodoPago': 'tarjeta'}, cliente)
            cuenta, _ = pedir('GET', '/cuenta', token=cliente)
            assert cuenta['metodoPago'] == 'tarjeta' and cuenta['direcciones'][0]['nombre'] == 'Casa nueva'
            pedir('DELETE', ruta, token=cliente, esperado=204)
        self.caso('Direcciones propias, privacidad y método de pago', cuenta)

        producto = contexto['producto']
        entrega = {'nombre': 'Cliente de prueba', 'telefono': '912345678', 'tipo': 'retiro',
                   'direccion': '', 'comuna': '', 'codigo': '', 'metodoPago': 'efectivo'}
        compra = {'intento': uuid.uuid4().hex, 'productos': [{'id': producto, 'cantidad': 2}], 'entrega': entrega}

        def comprar():
            pedido, _ = pedir('POST', '/pedidos', compra, cliente, 201)
            contexto['pedido'] = pedido['id']
            assert pedido['total'] == 18000 and pedido['porcentaje'] == 10 and pedido['pago'] == 'pendiente'
            repetido, _ = pedir('POST', '/pedidos', compra, cliente, 201)
            assert repetido['id'] == pedido['id']
            actual, _ = pedir('GET', f'/productos/{producto}')
            assert actual['stock'] == 3
            pedir('GET', f'/pedidos/{pedido["id"]}', token=otro, esperado=404)
            propios, _ = pedir('GET', '/pedidos', token=cliente)
            assert all(item['email'] == 'cliente-1@integracion.example' for item in propios)
            pedir('PUT', f'/pedidos/{pedido["id"]}/estado', {'estado': 'cancelado'}, cliente, 403)
        self.caso('Compra, primera promoción, idempotencia y privacidad del pedido', comprar)

        def sin_stock():
            pedir('POST', '/pedidos', {**compra, 'intento': uuid.uuid4().hex,
                                       'productos': [{'id': producto, 'cantidad': 99}]}, cliente, 409)
            actual, _ = pedir('GET', f'/productos/{producto}')
            assert actual['stock'] == 3
        self.caso('Compra rechazada sin descontar existencias', sin_stock)

        def cancelar():
            ruta = f'/pedidos/{contexto["pedido"]}/estado'
            pedir('PUT', ruta, {'estado': 'cancelado'}, admin)
            pedir('PUT', ruta, {'estado': 'cancelado'}, admin)
            actual, _ = pedir('GET', f'/productos/{producto}')
            assert actual['stock'] == 5
            pedir('PUT', ruta, {'estado': 'pendiente'}, admin, 409)
        self.caso('Cancelación y devolución de stock una sola vez', cancelar)

        def simultaneas():
            pedir('PUT', f'/productos/{producto}', {**contexto['datosProducto'], 'stock': 1}, admin)
            def comprar_ultima(token):
                return pedir('POST', '/pedidos', {**compra, 'intento': uuid.uuid4().hex,
                                                  'productos': [{'id': producto, 'cantidad': 1}]}, token, [201, 409])[0]
            with ThreadPoolExecutor(max_workers=2) as ejecutor:
                resultados = list(ejecutor.map(comprar_ultima, [cliente, otro]))
            codigos = [item['obtenido'] for item in self.peticiones[-2:]]
            assert sorted(codigos) == [201, 409]
            contexto['compraFinal'] = next(item for item in resultados if 'id' in item)
        self.caso('Dos compradores para una sola unidad', simultaneas)

        def historico():
            pedido = contexto['compraFinal']['id']
            pedir('PUT', f'/pedidos/{pedido}/estado', {'estado': 'entregado'}, admin)
            pedir('PUT', f'/pedidos/{pedido}/estado', {'estado': 'cancelado'}, admin, 409)
            pedir('DELETE', f'/productos/{producto}', token=admin, esperado=204)
            boleta, _ = pedir('GET', f'/pedidos/{pedido}', token=admin)
            assert boleta['productos'][0]['nombre'] == 'Postre de prueba' and boleta['pago'] == 'pagado'
            pedir('DELETE', f'/categorias/{contexto["categoria"]}', token=admin, esperado=204)
        self.caso('Entrega, pago y conservación del detalle histórico', historico)

        def publicaciones():
            mensaje, _ = pedir('POST', '/mensajes', {'nombre': 'Cliente', 'correo': 'cliente@integracion.example',
                                                   'telefono': '', 'asunto': 'consulta', 'mensaje': 'Consulta de prueba'}, esperado=201)
            pedir('GET', '/mensajes', token=cliente, esperado=403)
            pedir('PUT', f'/mensajes/{mensaje["id"]}', {'leido': True}, admin)
            mensajes, _ = pedir('GET', '/mensajes', token=admin)
            assert next(item for item in mensajes if item['id'] == mensaje['id'])['leido']
            pedir('DELETE', f'/mensajes/{mensaje["id"]}', token=admin, esperado=204)
            receta, _ = pedir('POST', '/recetas', {'autor': 'Comunidad', 'titulo': 'Receta de prueba',
                                                 'dificultad': 'Fácil', 'contenido': 'Preparación de prueba'}, esperado=201)
            recetas, _ = pedir('GET', '/recetas')
            assert any(item['id'] == receta['id'] for item in recetas)
        self.caso('Contacto, lectura administrativa y recetas públicas', publicaciones)


def guardar_informe(verificacion, error, limpieza):
    salida = RAIZ / 'docs' / 'pruebas'
    salida.mkdir(parents=True, exist_ok=True)
    fecha = datetime.now().astimezone().isoformat(timespec='seconds')
    resumen = {'fecha': fecha, 'correcto': error is None and limpieza,
               'casos': verificacion.casos, 'peticiones': verificacion.peticiones,
               'base_temporal_eliminada': limpieza, 'error': error}
    (salida / 'resultado.json').write_text(json.dumps(resumen, ensure_ascii=False, indent=2))
    lineas = ['# Resultado de integración', '', f'Fecha: {fecha}', '',
              f'Estado: {"APROBADO" if resumen["correcto"] else "REVISAR"}', '',
              f'Casos completados: {sum(c["correcto"] for c in verificacion.casos)} de {len(verificacion.casos)}.',
              f'Peticiones HTTP comprobadas: {len(verificacion.peticiones)}.',
              f'Base temporal eliminada: {"sí" if limpieza else "no"}.', '',
              '| Caso | Resultado | Peticiones |', '|---|---|---:|']
    lineas += [f'| {c["nombre"]} | {"Correcto" if c["correcto"] else "Falló"} | {c["peticiones"]} |' for c in verificacion.casos]
    if error:
        lineas += ['', 'Error: ' + error]
    lineas += ['', 'Estas pruebas recorren la API, los servicios y MySQL reales. No usan mocks.',
               'La interacción visual en React se registra por separado en CASOS_MANUALES.md.',
               'No se guardan contraseñas, JWT ni cuerpos con datos de usuarios en estos resultados.']
    (salida / 'RESULTADO.md').write_text('\n'.join(lineas) + '\n')
    print('Informe: docs/pruebas/RESULTADO.md')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--puerto', type=int, default=18089)
    args = parser.parse_args()
    verificacion = Verificacion(args.puerto)
    proceso = None
    creada = False
    limpieza = True
    error = None
    valores = {}
    base = 'ms_integracion_' + uuid.uuid4().hex
    try:
        valores = leer_entorno()
        with socket.socket() as puerto:
            puerto.bind(('127.0.0.1', args.puerto))
        mysql(f'CREATE DATABASE `{base}` CHARACTER SET utf8mb4;', valores)
        creada = True
        entorno = os.environ.copy()
        entorno.update({
            'SPRING_DATASOURCE_URL': f'jdbc:mysql://localhost:3307/{base}',
            'SPRING_DATASOURCE_USERNAME': 'root',
            'SPRING_DATASOURCE_PASSWORD': valores['MYSQL_ROOT_PASSWORD'],
            'SERVER_PORT': str(args.puerto), 'SERVER_ADDRESS': '127.0.0.1',
            'JWT_SECRET': secrets.token_hex(32), 'SPRING_JPA_SHOW_SQL': 'false',
        })
        (RAIZ / 'target').mkdir(exist_ok=True)
        with (RAIZ / 'target' / 'integracion.log').open('w') as log:
            comando = ['mvnw.cmd' if os.name == 'nt' else './mvnw', 'spring-boot:run']
            proceso = subprocess.Popen(comando, cwd=RAIZ, env=entorno, stdout=log,
                                       stderr=subprocess.STDOUT, start_new_session=os.name != 'nt')
            for _ in range(120):
                if proceso.poll() is not None:
                    raise RuntimeError('El backend de prueba no pudo arrancar. Revisa target/integracion.log.')
                try:
                    with urlopen(f'http://127.0.0.1:{args.puerto}/api/v1/productos', timeout=2) as respuesta:
                        if respuesta.status == 200:
                            break
                except (OSError, URLError):
                    time.sleep(1)
            else:
                raise RuntimeError('El backend no respondió dentro del tiempo de espera.')
            verificacion.ejecutar(valores)
    except (Exception, KeyboardInterrupt) as problema:
        error = 'Prueba interrumpida.' if isinstance(problema, KeyboardInterrupt) else str(problema)
        for secreto in valores.values():
            if secreto:
                error = error.replace(secreto, '[omitido]')
        print('REVISAR:', error)
    finally:
        if proceso and proceso.poll() is None:
            if os.name == 'nt':
                subprocess.run(['taskkill', '/PID', str(proceso.pid), '/T', '/F'], capture_output=True)
            else:
                os.killpg(proceso.pid, signal.SIGTERM)
            try:
                proceso.wait(timeout=15)
            except subprocess.TimeoutExpired:
                if os.name != 'nt':
                    os.killpg(proceso.pid, signal.SIGKILL)
                proceso.wait()
        if creada:
            try:
                if not re.fullmatch(r'ms_integracion_[0-9a-f]{32}', base):
                    raise RuntimeError('Nombre inesperado de base temporal.')
                mysql(f'DROP DATABASE `{base}`;', valores)
            except Exception:
                limpieza = False
                print('No se pudo eliminar la base temporal:', base)
        guardar_informe(verificacion, error, limpieza)
    return 0 if error is None and limpieza else 1


if __name__ == '__main__':
    raise SystemExit(main())
