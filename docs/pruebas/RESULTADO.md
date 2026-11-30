# Resultado de integración

Fecha: 2026-11-30T17:27:48-03:00

Estado: APROBADO

Casos completados: 10 de 10.
Peticiones HTTP comprobadas: 52.
Base temporal eliminada: sí.

| Caso | Resultado | Peticiones |
|---|---|---:|
| Login, JWT, renovación y rechazo de un token alterado | Correcto | 6 |
| Registro de clientes y permisos limitados | Correcto | 5 |
| CORS, CRUD de catálogo y validación del stock | Correcto | 8 |
| Direcciones propias, privacidad y método de pago | Correcto | 6 |
| Compra, primera promoción, idempotencia y privacidad del pedido | Correcto | 6 |
| Compra rechazada sin descontar existencias | Correcto | 2 |
| Cancelación y devolución de stock una sola vez | Correcto | 4 |
| Dos compradores para una sola unidad | Correcto | 3 |
| Entrega, pago y conservación del detalle histórico | Correcto | 5 |
| Contacto, lectura administrativa y recetas públicas | Correcto | 7 |

Estas pruebas recorren la API, los servicios y MySQL reales. No usan mocks.
La interacción visual en React se registra por separado en CASOS_MANUALES.md.
No se guardan contraseñas, JWT ni cuerpos con datos de usuarios en estos resultados.
