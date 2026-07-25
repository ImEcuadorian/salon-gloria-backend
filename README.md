# Sistema Web de Gestión del Salón de Belleza Gloria

Backend REST para un proyecto universitario limitado a:

- RF01: gestión de clientes.
- RF02: control de inventario.
- RF03: reportes de clientes e inventario.

No incluye citas, ventas, pagos, servicios de belleza ni facturación.

## Tecnologías y requisitos

- Java 25
- Spring Boot 4.1
- Gradle 9.5 (el wrapper está incluido)
- PostgreSQL 17
- Docker y Docker Compose

La aplicación usa Spring Web MVC, Data JPA, Validation, Security, JWT,
Flyway y OpenAPI/Swagger.

## Configuración

Copie el archivo de ejemplo y cambie las claves:

```powershell
Copy-Item .env.example .env
```

Variables principales:

| Variable | Uso |
|---|---|
| `DB_URL` | URL JDBC de PostgreSQL |
| `DB_USERNAME` | Usuario de PostgreSQL |
| `DB_PASSWORD` | Contraseña de PostgreSQL |
| `JWT_SECRET` | Secreto JWT de mínimo 32 caracteres |
| `JWT_EXPIRATION` | Duración del token en segundos |
| `CORS_ALLOWED_ORIGIN` | Origen permitido para el frontend |

El archivo `.env` está ignorado y no debe subirse al repositorio.

## Iniciar PostgreSQL

```powershell
docker compose --env-file .env up -d
docker compose ps
```

Flyway crea las tablas, índices y datos de demostración cuando el backend
se conecta por primera vez.

## Ejecutar el backend

PowerShell no carga automáticamente `.env`. Importe las variables y ejecute:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2])
    }
}
.\gradlew.bat bootRun
```

La API queda disponible en `http://localhost:8080`.

Para generar el JAR:

```powershell
.\gradlew.bat clean build
java -jar build\libs\salon-gloria-backend-0.0.1-SNAPSHOT.jar
```

## Credenciales de demostración

- Usuario: `admin`
- Contraseña inicial: `Admin123*`
- Rol: `ADMIN`

La migración almacena únicamente el hash BCrypt de la contraseña.

## Swagger y colección HTTP

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Colección para IntelliJ IDEA: `salon-gloria.http`

Ejecute primero la solicitud de login de la colección. Esta guarda el JWT
para las solicitudes siguientes.

## Endpoints

Solo el login y Swagger son públicos. Todos los demás endpoints requieren
`Authorization: Bearer <token>`.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Iniciar sesión |
| GET | `/api/clientes` | Listar o buscar clientes activos |
| GET | `/api/clientes/{id}` | Consultar cliente |
| POST | `/api/clientes` | Registrar cliente |
| PUT | `/api/clientes/{id}` | Actualizar cliente |
| DELETE | `/api/clientes/{id}` | Desactivar cliente |
| GET | `/api/clientes/resumen` | Totales activos e inactivos |
| GET | `/api/productos` | Listar, buscar o filtrar productos |
| GET | `/api/productos/{id}` | Consultar producto |
| POST | `/api/productos` | Registrar producto y stock inicial |
| PUT | `/api/productos/{id}` | Actualizar producto sin alterar stock |
| DELETE | `/api/productos/{id}` | Desactivar producto |
| POST | `/api/inventario/movimientos` | Registrar entrada, salida o ajuste |
| GET | `/api/inventario/movimientos` | Listar y filtrar movimientos |
| GET | `/api/inventario/stock-bajo` | Listar stock bajo |
| GET | `/api/reportes/resumen` | Resumen general |
| GET | `/api/reportes/clientes` | Reporte de clientes |
| GET | `/api/reportes/inventario` | Reporte de inventario |
| GET | `/api/reportes/productos-stock-bajo` | Reposición requerida |

Los filtros de fechas usan el formato ISO `yyyy-MM-dd`.

## Reglas principales

- Clientes y productos se desactivan; no se eliminan físicamente.
- El stock solo cambia mediante movimientos.
- Una entrada suma, una salida resta y un ajuste reemplaza el stock.
- Una salida superior al stock disponible se rechaza.
- Cada movimiento y su cambio de stock se guardan en una transacción.
- Los nombres de producto no se pueden repetir, sin distinguir mayúsculas.
- Un producto tiene stock bajo cuando `stockActual <= stockMinimo`.

## Arquitectura

El package base es `io.github.imecuadorian`:

```text
auth/          autenticación, DTO y seguridad JWT
cliente/       controlador, DTO, entidad, repositorio y servicio
inventario/    productos y movimientos de inventario
reporte/       consultas y DTO de reportes (sin entidad Reporte)
common/        configuración, respuestas y manejo global de errores
usuario/       entidad y repositorio de usuarios
```

Las migraciones están en `src/main/resources/db/migration`.

## Datos iniciales

Flyway carga un administrador, cinco clientes, ocho productos y movimientos
de entrada/salida. Tinte, tratamiento capilar y algodón quedan con stock bajo.

## Detener PostgreSQL

```powershell
docker compose down
```

Para borrar también los datos persistidos:

```powershell
docker compose down -v
```
