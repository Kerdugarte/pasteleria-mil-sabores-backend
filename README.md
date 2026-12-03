# Pastelería Mil Sabores — Backend

API REST con Spring Boot, Java 17, MySQL y autenticación JWT. Incluye roles administrador, vendedor y cliente, catálogo, pedidos, stock, cuenta, consultas y recetas. Swagger documenta los endpoints.

## Requisitos

- Docker Desktop instalado y funcionando.
- Internet para descargar las imágenes y dependencias la primera vez.
- El proyecto frontend para abrir la tienda.

Con Docker no necesitas instalar Java, Maven ni MySQL Server por separado. Workbench es opcional para consultar las tablas.

## 1. Preparar el archivo .env

En esta carpeta, donde están `compose.yaml` y `pom.xml`, copia `.env.example` y renombra la copia a `.env`. Completa esta plantilla:

```dotenv
MYSQL_ROOT_PASSWORD=TU_CLAVE_ROOT
MYSQL_PASSWORD=TU_CLAVE_MYSQL
JWT_SECRET=TU_CLAVE_ALEATORIA_DE_AL_MENOS_32_CARACTERES
ADMIN_EMAIL=admin@milsabores.cl
ADMIN_PASSWORD=TU_CLAVE_ADMIN
```

Reemplaza los valores de ejemplo. Las dos primeras claves son para MySQL dentro de Docker; la última es para entrar como administrador en la página. No necesitas conocer la contraseña del computador ni la de otro servidor MySQL.

Para generar `JWT_SECRET`, ejecuta esto en una terminal con Node.js y pega el resultado después de `JWT_SECRET=`:

```bash
node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"
```

No publiques `.env`. `.env.example` sí se incluye en GitHub y no contiene claves reales.

## 2. Iniciar MySQL y el backend

Abre Docker Desktop. En la terminal de esta carpeta ejecuta:

```bash
docker compose --profile completo up --build -d
```

Espera a que termine. El mismo comando funciona en Mac, Linux y Windows. La primera ejecución tarda más porque descarga y construye los componentes.

- Swagger: http://localhost:8089/swagger-ui/index.html
- API: http://localhost:8089/api/v1

Después abre el frontend y sigue su README. No ejecutes Maven al mismo tiempo: el backend ya está funcionando en Docker.

## 3. Entrar a la tienda

En una instalación nueva se cargan las categorías y productos iniciales y se crea el administrador configurado en `.env`. Entra con `ADMIN_EMAIL` y `ADMIN_PASSWORD`. Los clientes se registran en la tienda. El administrador crea las cuentas de vendedores. El vendedor puede registrar pedidos para clientes existentes en `POST /api/v1/pedidos/mostrador` y consultar clientes en `GET /api/v1/pedidos/clientes`; no puede cambiar estados.

Si la base ya tiene un administrador, modificar esas variables no cambia su contraseña existente. El pago del pedido se realiza al recibir o retirar; al marcarlo entregado pasa a pagado.

## Detener o revisar

```bash
docker compose --profile completo stop
```

Para volver a iniciar, repite el comando de inicio. Para revisar problemas:

```bash
docker compose --profile completo ps
docker compose logs --tail 60 backend
```

Si 8089 está ocupado, detén la otra ejecución del backend. MySQL del proyecto utiliza 3307 y puede coexistir con otro MySQL en 3306.

## Workbench y datos

Crea una conexión `mysql` con dirección `127.0.0.1`, puerto `3307`, usuario `milsabores` y la clave `MYSQL_PASSWORD` de `.env`. La base se llama `mil_sabores`.

Docker conserva los datos en un volumen. GitHub no copia ese volumen: otro computador comienza con una base nueva, salvo que importes un respaldo SQL. No cambies las claves de MySQL después de crear el volumen esperando que Docker las cambie automáticamente. No uses `docker compose down -v` si quieres conservar los datos.

## Desarrollo y prueba con Java 17 instalado

Solo para ejecutar Spring Boot desde VS Code, en lugar del contenedor:

```bash
docker compose stop backend
docker compose up -d mysql
./mvnw spring-boot:run
```

En Windows usa `.\mvnw.cmd spring-boot:run`. Para la prueba de arranque: `./mvnw test` o `.\mvnw.cmd test` en Windows, con MySQL funcionando y `.env` completo.

En Swagger usa `POST /api/v1/auth/login`, copia el token de la respuesta y pégalo sin comillas en **Authorize**.

## Integrantes

- Kerly Dugarte
- Suimey Flores

El vendedor también puede registrar pedidos para clientes sin cuenta, con nombre y teléfono opcional. Estos pedidos no crean usuarios ni aparecen en una cuenta personal. El descuento de primera compra se reserva a clientes registrados.

## Boletas y detalle de venta

`pedido` y `detalle_pedido` conservan la orden. Al marcar un pedido como `entregado`, el backend registra el pago y crea una sola `boleta` con sus filas en `detalle_boleta`, dentro de la misma transacción. La base impide dos boletas para el mismo pedido. Cada detalle conserva el nombre, el precio unitario, la cantidad y el importe original; el catálogo puede cambiar sin alterar una venta emitida.

Los pedidos pendientes o cancelados muestran un comprobante de pedido. No se emiten boletas para ellos. El vendedor consulta boletas pero no entrega pedidos ni cambia sus estados. Un cliente consulta solo sus propias boletas. Se admiten ventas sin cuenta de cliente. Son comprobantes académicos, sin integración tributaria con el SII.

Consultas en Swagger:
- `GET /api/v1/boletas`: todas para administrador/vendedor; solo propias para cliente.
- `GET /api/v1/boletas/{id}`: boleta y sus detalles persistidos.
- `GET /api/v1/pedidos/{id}/boleta`: boleta vinculada a un pedido; devuelve 404 si aún no existe o si el cliente no puede acceder al pedido.

La emisión es automática al entregar; no hay endpoints para editar o eliminar una boleta emitida. Los reportes suman las boletas por fecha de emisión. Al iniciar se completan, con fecha de emisión actual, las boletas que falten para pedidos anteriores ya entregados y pagados. Se conservan los pedidos existentes. Regenera el modelo EER de Workbench para visualizar las dos tablas y sus relaciones nuevas.

Las pruebas de `BoletaIntegrationTests` ejecutan el flujo contra MySQL y comprueban permisos HTTP, duplicados, cancelaciones y conservación del detalle. Sus datos se revierten al terminar cada prueba. Ejecutar `./mvnw test` con MySQL activo.
