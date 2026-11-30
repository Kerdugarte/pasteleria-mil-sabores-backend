# Pruebas de integración

El script comprueba la API de Spring Boot con MySQL real. Verifica el recorrido HTTP → controlador → servicio → base de datos → respuesta. No usa mocks ni modifica la base `mil_sabores`.

## Cómo repetir las pruebas

Necesitas Python 3, Java 17 y Docker Desktop. Completa el `.env` del backend, incluyendo `MYSQL_ROOT_PASSWORD`, `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

Desde la carpeta que contiene `pom.xml`:

```bash
docker compose up -d
python3 pruebas/integracion.py
```

En Windows, el comando de Python puede ser `python pruebas/integracion.py`.

El script:

1. Crea una base temporal con un nombre aleatorio que empieza por `ms_integracion_`.
2. Inicia otra instancia del backend en el puerto 18089, enlazada solo a la máquina local. Utiliza una clave JWT temporal diferente a la del backend habitual.
3. Ejecuta diez casos con clientes y productos de prueba.
4. Detiene esa instancia y elimina exclusivamente la base que creó.
5. Guarda los resultados en `docs/pruebas/RESULTADO.md` y `docs/pruebas/resultado.json`.

Tu backend habitual puede seguir ejecutándose en el puerto 8089. Si el puerto de pruebas está ocupado, utiliza `python3 pruebas/integracion.py --puerto 18090`. MySQL debe estar disponible en el puerto 3307, como establece `compose.yaml`.

Si el backend no arranca, consulta `target/integracion.log`. Ese archivo es temporal y no se sube a Git. El script termina con código 0 cuando todo pasa y código 1 cuando ocurre un error. Si informa que no pudo eliminar la base temporal, su nombre aparece en la consola para poder identificarla; no elimines la base habitual.

## Qué se verifica

- Inicio de sesión, generación y renovación del JWT y rechazo de un token alterado.
- Registro público con rol de cliente y rechazo de acciones administrativas.
- CORS, creación, consulta, edición y eliminación de catálogo; rechazo de stock negativo y de eliminar una categoría con productos.
- Direcciones propias y preferencias de pago guardadas; rechazo de acceso a direcciones ajenas.
- Compra con descuento de primera compra, total calculado en el servidor y stock actualizado.
- Repetición del mismo intento sin duplicar el pedido ni descontar stock nuevamente.
- Rechazo de compras sin existencias y protección de pedidos de otros clientes.
- Cancelación con devolución de stock una sola vez.
- Dos compradores simultáneos para una sola unidad: uno obtiene 201 y el otro 409.
- Conservación del detalle del pedido después de eliminar el producto, además de contacto y recetas.

Diez casos no significan diez peticiones: cada caso realiza varias llamadas para preparar, ejecutar y comprobar una operación. El informe indica la cantidad real de peticiones de cada ejecución.

## Qué se entrega como evidencia

Conserva el script, esta guía y los dos informes generados. El JSON registra método, ruta, código esperado, código recibido y duración; no incluye contraseñas, tokens ni respuestas con datos personales. El informe Markdown resume los resultados para su lectura.

Esta verificación automática complementa las 26 pruebas unitarias del frontend. No comprueba por sí sola que un botón de React envíe correctamente los datos ni sustituye las capturas del manual. Para ese recorrido utiliza los casos de `CASOS_MANUALES.md`.
