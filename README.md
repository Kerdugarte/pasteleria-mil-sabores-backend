# Backend de Pastelería Mil Sabores

API REST con Spring Boot, Java 17, JWT y MySQL 8.4. Workbench permite consultar la base; MySQL se ejecuta en Docker.

## Abrir en otro computador

Necesitas Docker funcionando y Node.js para React. No necesitas instalar MySQL Server ni conocer la contraseña root de otro MySQL del equipo.

1. Descarga las versiones actuales de ambos repositorios.
2. Copia `.env.example` como `.env` en esta carpeta. Completa ambas contraseñas de MySQL, `JWT_SECRET` (al menos 32 caracteres ASCII) y el correo y contraseña del administrador inicial. Estos valores los define el equipo. No publiques `.env`.
3. Desde esta carpeta, ejecuta:

```bash
docker compose --profile completo up --build -d
```

La primera ejecución descarga dependencias y necesita internet. MySQL inicia antes del backend. No ejecutes Maven al mismo tiempo en el puerto 8089.

4. En la carpeta de React:

```bash
npm ci
npm run dev -- --port 5174 --strictPort
```

Abre `http://localhost:5174`. Swagger está en `http://localhost:8089/swagger-ui/index.html`.

Para revisar el arranque:

```bash
docker compose --profile completo ps
docker compose logs --tail 60 backend
```

Para detener sin borrar los datos:

```bash
docker compose --profile completo stop
```

El catálogo se carga una sola vez. El administrador inicial se crea cuando no existe ninguno y sus credenciales están configuradas. En otro equipo, una instalación nueva tiene catálogo y administrador nuevos; para conservar las mismas cuentas y pedidos usa el respaldo indicado en `docs/TRASLADO.md`.

## Workbench

Conexión `mysql`, dirección `127.0.0.1`, puerto `3307`, usuario `milsabores` y contraseña `MYSQL_PASSWORD` de `.env`. No uses la conexión local root del puerto 3306 para este proyecto.

## Desarrollo con Java instalado

Si prefieres ejecutar Java desde VS Code, inicia solo la base:

```bash
docker compose up -d mysql
./mvnw spring-boot:run
```

En Windows: `.\mvnw.cmd spring-boot:run`. Primero detén el servicio backend de Docker si estaba activo.

## Pruebas y documentación

Con MySQL funcionando: `./mvnw test`. En Windows utiliza `.\mvnw.cmd test`.

Pruebas de integración reproducibles: `python3 pruebas/integracion.py` (requieren Python 3 y Java 17; usan una base temporal y no modifican la base de la tienda). Guía y resultados en `docs/pruebas/`.

En Swagger inicia sesión en `POST /api/v1/auth/login` y pega el token sin comillas en **Authorize**. Modelo, endpoints y reglas en `docs/INTEGRACION.md`.

No publiques `.env`, `target/` ni respaldos SQL con datos personales. No uses `docker compose down -v`: elimina el volumen con los datos. Los permisos del instituto deben permitir ejecutar Docker; tener Workbench instalado por sí solo no basta.
