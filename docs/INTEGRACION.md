# API e integración

## Recorrido de los datos

React muestra los formularios y las listas. Los módulos de `assets/js` y `services/authService.js` realizan las peticiones a través de `api.js`. Axios envía el token en `Authorization: Bearer ...`. Spring Security valida el JWT y el rol; los controladores reciben los datos, los servicios aplican las reglas y JPA consulta MySQL.

`sesion.js` guarda solamente el token, su vencimiento y los datos básicos del usuario. La contraseña se compara con BCrypt en el backend y nunca se devuelve en las respuestas. La implementación de JWT utiliza Nimbus mediante Spring Security. El token dura una hora y React solicita su renovación cuando quedan menos de cinco minutos, siempre que siga vigente. Un token vencido requiere iniciar sesión nuevamente.

## Modelo

```mermaid
erDiagram
    USUARIOS ||--o{ PEDIDO : realiza
    USUARIOS ||--o{ DIRECCION : guarda
    CATEGORIAS ||--o{ PRODUCTOS : agrupa
    PEDIDO ||--|{ DETALLE_PEDIDO : contiene
    PRODUCTOS o|--o{ DETALLE_PEDIDO : referencia
```

`Pedido` contiene el cliente, fecha, entrega, estado y totales. Sus detalles conservan el nombre, precio y cantidad de cada producto. La boleta se presenta a partir de esos datos; no se recalcula con el catálogo actual. Si se elimina un producto, se conserva el detalle histórico y se retira solamente su referencia al catálogo.

`Usuario` guarda el método de pago preferido; `Direccion` pertenece a un solo usuario. `Mensaje` guarda consultas de contacto y su estado de lectura. `Receta` guarda los aportes públicos del blog. `Configuracion` registra que el catálogo inicial ya fue cargado.

## Endpoints

Todas las rutas empiezan con `/api/v1`. Swagger muestra los cuerpos y tipos de cada petición.

| Recurso | Operaciones | Acceso |
|---|---|---|
| `/auth/registro`, `/auth/login` | POST | Público |
| `/auth/renovar` | POST | Sesión vigente |
| `/usuarios/mi-perfil` | GET, PUT | Usuario autenticado |
| `/usuarios`, `/usuarios/{id}` | GET, POST, PUT, DELETE según ruta | Administrador |
| `/categorias`, `/categorias/{id}` | GET | Público |
| `/categorias`, `/categorias/{id}` | POST, PUT, DELETE según ruta | Administrador |
| `/productos`, `/productos/{id}` | GET | Público |
| `/productos`, `/productos/{id}` | POST, PUT, DELETE según ruta | Administrador |
| `/pedidos`, `/pedidos/{id}` | GET | Administrador y vendedor: todos; cliente: solo propios |
| `/pedidos` | POST | Cliente |
| `/pedidos/{id}/estado` | PUT | Administrador |
| `/cuenta` | GET | Cliente, solo cuenta propia |
| `/cuenta/direcciones`, `/cuenta/direcciones/{id}` | POST, PUT, DELETE según ruta | Cliente, solo direcciones propias |
| `/cuenta/metodo-pago` | PUT | Cliente |
| `/recetas` | GET, POST | Público |
| `/mensajes` | POST | Público |
| `/mensajes`, `/mensajes/{id}` | GET, PUT, DELETE según ruta | Administrador |

La lista de usuarios internos de React muestra administradores y vendedores. El registro público siempre crea clientes; no acepta elegir privilegios. El vendedor solo ve productos, detalles, pedidos y boletas en su menú. El servidor también impide que modifique esos recursos.

## Compra y stock

El carrito permite elegir unidades antes de iniciar sesión. Al confirmar, React envía los IDs, cantidades, datos de entrega y una clave de intento. No envía un total confiable: el servidor consulta precios y existencias y calcula el resultado.

La primera compra no cancelada recibe 10%. El código DUOC40 aplica 40%; los descuentos no se acumulan. El retiro es gratuito. El envío cuesta $3.000 y es gratuito sobre $60.000 de subtotal, antes del descuento.

La compra se guarda dentro de una transacción. Se bloquean el usuario y los productos durante la actualización para evitar vender dos veces la última unidad. Repetir la misma clave de intento devuelve el pedido existente y no vuelve a descontar stock. Si ocurre un error, la transacción revierte los cambios y React conserva el carrito.

El pago queda pendiente porque se realiza al recibir o retirar. Al marcar el pedido entregado se registra como pagado. Cancelar devuelve el stock una sola vez. Los pedidos entregados o cancelados no vuelven a abrirse. Los reportes muestran ventas pagadas no canceladas y agrupan los productos vendidos por cantidad; pueden filtrarse por fecha.

## Verificación

- Frontend: 26 pruebas unitarias con Vitest y Testing Library. Mocks para login, registro, datos de la API y renovación del token.
- Cobertura de los módulos incluidos en la ejecución: aproximadamente 83% de sentencias y 85% de líneas. El porcentaje exacto se genera con `npm run test:coverage`; no representa una cobertura total de todas las páginas.
- Backend: prueba de arranque y conexión con MySQL mediante `./mvnw test`.
- Integración reproducible: 10 casos y 52 peticiones HTTP verificadas con `python3 pruebas/integracion.py`. Se usa una base temporal separada que se elimina al terminar. Consulta [la guía](pruebas/GUIA.md), [el resultado](pruebas/RESULTADO.md) y [el registro de peticiones](pruebas/resultado.json).
- Navegador: catálogo, carrito, login, checkout, comprobante y consulta de pedidos propios.

Los datos de verificación no se incluyen en el catálogo ni en las cuentas de producción. La API devuelve 400 para datos inválidos, 401 para falta de autenticación, 403 para permisos insuficientes, 404 para registros no encontrados y 409 para conflictos como stock insuficiente o datos relacionados.

## Ejecución en otro computador

Clona ambos repositorios. Configura el `.env` del backend y ejecuta `docker compose --profile completo up --build -d`. En React ejecuta `npm ci` y `npm run dev -- --port 5174 --strictPort`. Consulta el README y `docs/TRASLADO.md` para reproducir el arranque y trasladar datos. Si la API usa otra dirección, configura `VITE_API_URL` y permite el origen del frontend en `SecurityConfig`.

El volumen MySQL es local al computador. Para conservar exactamente las cuentas y compras de un equipo necesitas exportar e importar un respaldo, no copiar solamente el código. El catálogo inicial no restaura pedidos ni usuarios personales.
