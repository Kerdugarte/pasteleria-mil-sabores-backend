# Comprobación desde React

Estos pasos permiten repetir la comprobación visual de React → API → MySQL. Registra la fecha y agrega las capturas después de ejecutar cada caso en la versión que se entregará. No publiques contraseñas ni tokens completos.

| Caso | Pasos | Resultado esperado | Capturas que incorporar |
|---|---|---|---|
| Registro y login | Registrar un cliente nuevo y luego iniciar sesión. | La cuenta se guarda en MySQL y permite entrar a Mi cuenta. | Registro confirmado y cuenta abierta. |
| Persistencia de sesión | Con la sesión iniciada, recargar Mi cuenta. | Permanece autenticado y vuelve a cargar los datos. | Página después de recargar. |
| Catálogo | Como administrador, crear un producto y consultarlo en la tienda; después editarlo. | La tienda muestra los datos guardados y actualizados por la API. | Formulario confirmado y tarjeta del producto. |
| Compra | Anotar el stock, agregar una unidad, confirmar la compra y consultar Mis pedidos. | Aparece el pedido y el stock disminuye en una unidad. El pago queda pendiente al recibir o retirar. | Stock antes y después, comprobante y Mis pedidos. |
| Boleta e historial | Como administrador, abrir Pedidos y su boleta. Seleccionar al cliente en Historial. | Coinciden productos, cantidades y total con su compra. | Boleta e historial del cliente. |
| Pago y reportes | Marcar un pedido entregado y revisar Reportes. | El pago pasa a pagado y se incluye en las ventas y productos vendidos del período. | Pedido entregado y ambos reportes. |
| Vendedor | Ingresar con una cuenta de vendedor. Abrir productos, detalle, pedidos y boleta; intentar entrar a /admin/usuarios. | Solo aparecen los accesos permitidos. No puede editar ni eliminar y la ruta ajena redirige a productos. | Menú del vendedor y vista de detalle. |
| Cuenta y privacidad | Guardar una dirección y una preferencia de pago. Salir e ingresar con otro cliente. | Los datos persisten para su propietario y no aparecen en la otra cuenta. | Datos guardados en ambas cuentas. |
| Contacto y recetas | Enviar una consulta y publicar una receta. Consultar el mensaje en administración y recargar el blog. | El mensaje y la receta permanecen guardados en MySQL. | Consulta recibida y receta publicada. |
| Cerrar sesión | Cerrar sesión e intentar volver a una ruta privada. | Solicita iniciar sesión de nuevo. | Pantalla de login. |

Las comprobaciones visuales realizadas durante el desarrollo no reemplazan las capturas de la versión final. Este archivo proporciona los pasos y resultados esperados; las capturas siguen pendientes de incorporación.
