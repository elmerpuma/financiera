# Financiera – Sistema de Cuentas y Transacciones

Aplicación completa para gestión de cuentas bancarias y transacciones, compuesta por:
- Backend (Java 17 + Spring Boot): `auth-service`, `account-service`, `transaction-service`, `gateway-service`
- Frontend (Angular 17)
- Base de datos: H2 en memoria
- Contenedores: Docker + Docker Compose

## Requisitos previos
- Docker Desktop activo y usando contenedores Linux
- Docker Compose v2 (`docker compose`)
- (Opcional para desarrollo local) Java 17+, Maven 3.9+, Node 18+

## Puesta en marcha con Docker
1. En la raíz del proyecto, construir e iniciar:
   - `docker compose up --build`
2. Accesos:
   - Frontend: `http://localhost/`
   - Gateway (API): `http://localhost:8085/`
   - Auth-Service: `http://localhost:8080/`
   - Account-Service: `http://localhost:8081/`
   - Transaction-Service: `http://localhost:8082/`

### Variables de entorno relevantes (Compose)
- `auth-service`: `SPRING_PROFILES_ACTIVE=dev` (siembra usuario demo) y `JWT_SECRET`
- `gateway-service`: `JWT_SECRET`, `AUTH_URL`, `ACCOUNT_URL`, `TX_URL`

## Credenciales de prueba (JWT)
- Usuario: `demo`
- Contraseña: `demo`

Si el login devuelve 401 en Docker, asegúrate de que `auth-service` corre con el perfil `dev` o registra manualmente:
- `POST http://localhost:8085/auth/register`
  - Body: `{ "username": "demo", "password": "demo" }`

## Rutas del Backend (vía Gateway)
- Autenticación
  - `POST /auth/register` – registrar usuario
  - `POST /auth/login` – obtener JWT
- Cuentas (`/acc/api/v1`)
  - `GET /cuentas` – listar cuentas
  - `GET /cuentas/{id}` – detalle
  - `POST /cuentas` – crear cuenta
  - `POST /cuentas/{id}/depositar` – depósito
  - `POST /cuentas/{id}/retirar` – retiro
- Transacciones (`/tx/api/v1`)
  - `GET /cuentas/{id}` – detalle con historial
  - `POST /cuentas/{id}/depositar` – depósito (con registro en historial)
  - `POST /cuentas/{id}/retirar` – retiro (aplica comisión 2% si estándar)
  - `POST /cuentas/{id}/transferir` – transferencia (aplica comisión 1% si estándar)

## Rutas del Frontend
- `/auth` – login
- `/accounts` – listado y creación de cuentas
- `/accounts/:id` – detalle, depósito y retiro
- `/transfer` – transferencia entre cuentas

## Reglas de negocio
- Tipos de cuenta
  - `ESTANDAR`: saldo mínimo 100, comisiones (retiro 2%, transferencia 1%)
  - `PREMIUM`: sin mínimo, sin comisiones
- Cada operación registra historial: tipo, monto, comisión, fecha/hora, origen/destino, usuario

## Desarrollo local (sin Docker)
- Arrancar servicios:
  - `auth-service`: `mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev`
  - `account-service`, `transaction-service`, `gateway-service`: `mvn spring-boot:run`
- Frontend:
  - `cd financiera-frontend`
  - `npm install`
  - `npm start` (Angular dev server en `http://localhost:4200/`)

## Configuración de CORS y seguridad (Gateway)
- Origen permitido: `http://localhost` (y `http://localhost:4200` en desarrollo)
- Métodos permitidos: `GET, POST, PUT, DELETE, OPTIONS`
- Headers permitidos: `*`, `Authorization`, `Content-Type`, `X-User-Id`
- Seguridad WebFlux: `OPTIONS /**` permitido para preflights

## Troubleshooting
- **403/401 en login**: registrar usuario demo o arrancar `auth-service` con `SPRING_PROFILES_ACTIVE=dev`.
- **CORS preflight bloqueado**: reiniciar `gateway-service`; verificar que `OPTIONS` esté permitido y que `allowedOrigins` incluya tu dominio.
- **Puerto en uso**: detener proceso que ocupa el puerto o cambiar `server.port`.
- **Docker pipe error en Windows**: “open //./pipe/dockerDesktopLinuxEngine…” – activar Docker Desktop y cambiar a Linux containers.
- **Frontend muestra “Welcome to nginx!”**: reconstruir frontend (`docker compose build frontend`); confirmar que `dist/financiera-frontend/browser` se copia y que `nginx.conf` hace fallback a `index.html`.

## Notas finales
- H2 es en memoria; los datos se reinician al recrear contenedores o procesos.
- El `gatewayBaseUrl` del frontend apunta a `http://localhost:8085`; si despliegas en otro host, ajústalo en la configuración de entorno del frontend.