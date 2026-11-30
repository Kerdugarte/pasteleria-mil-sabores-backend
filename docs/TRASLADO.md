# Trasladar los datos a otro computador

Git transporta el código; el volumen de MySQL queda en cada equipo. Conserva el respaldo de manera privada. El archivo exportado incluye las cuentas y sus contraseñas cifradas, por lo que las credenciales de inicio de sesión siguen siendo las originales.

## Crear un respaldo en el equipo actual

Detén primero el backend para que nadie modifique datos durante el traslado. Desde la carpeta del backend:

```bash
docker compose stop backend
```

Si lo ejecutas con Maven, detén esa terminal con Ctrl+C. Mantén MySQL funcionando.

En Mac/Linux:

```bash
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysqldump -u root --single-transaction --no-tablespaces --set-gtid-purged=OFF --databases mil_sabores' > mil_sabores.sql
tail -n 3 mil_sabores.sql
```

Comprueba que termina con `Dump completed`. En Windows abre una terminal **Command Prompt (cmd)** en la carpeta y ejecuta:

```bat
docker compose exec -T mysql sh -c "MYSQL_PWD=$MYSQL_ROOT_PASSWORD mysqldump -u root --single-transaction --no-tablespaces --set-gtid-purged=OFF --databases mil_sabores" > mil_sabores.sql
```

No uses la redirección de PowerShell antiguo para generar el respaldo: puede cambiar la codificación. Usa cmd como se indica.

## Restaurar en una instalación nueva

Copia privadamente el respaldo a la carpeta del backend del otro equipo. Prepara su `.env` e inicia solamente MySQL:

```bash
docker compose up -d mysql
docker compose ps
```

Espera a que aparezca `healthy`. Antes de iniciar el backend, importa el respaldo. Este proceso reemplaza las tablas de `mil_sabores`; úsalo en la instalación nueva, no sobre datos que quieras conservar.

Mac/Linux:

```bash
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -u root' < mil_sabores.sql
```

Windows, desde **cmd**:

```bat
docker compose exec -T mysql sh -c "MYSQL_PWD=$MYSQL_ROOT_PASSWORD mysql -u root" < mil_sabores.sql
```

Si termina sin errores, inicia el backend:

```bash
docker compose --profile completo up --build -d
```

Comprueba productos, usuarios y pedidos en la tienda. Los cambios posteriores en cada computador son independientes. No se sincronizan por GitHub.
