# 🚛 FleetTrack — Vehicle Fleet Management System

> A production-ready Spring Boot monolith for managing vehicle fleets with real-time GPS tracking, maintenance scheduling, JWT security, and HashiCorp Vault secret management.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
  - [1. Clone the Repository](#1-clone-the-repository)
  - [2. Configure Environment Variables](#2-configure-environment-variables)
  - [3. Vault Setup (Dev Mode)](#3-vault-setup-dev-mode)
  - [4. Run with Docker Compose](#4-run-with-docker-compose)
  - [5. Run Locally (without Docker)](#5-run-locally-without-docker)
- [API Reference](#api-reference)
  - [Authentication](#authentication)
  - [Vehicles](#vehicles)
  - [Drivers](#drivers)
  - [Maintenance Records](#maintenance-records)
  - [Live Location (WebSocket)](#live-location-websocket)
  - [Maintenance Alerts](#maintenance-alerts)
- [Environment Variables Reference](#environment-variables-reference)
- [Database Migrations](#database-migrations)
- [Swagger / OpenAPI](#swagger--openapi)
- [Uninstalling](#uninstalling)

---

## Overview

FleetTrack provides a single deployable service that covers the full lifecycle of a vehicle fleet:

- **Vehicle & Driver management** — CRUD with soft-delete, filtering, sorting, and pagination
- **Maintenance records** — track service history and schedule future work
- **Live GPS tracking** — real-time location updates over STOMP/WebSocket
- **Proactive maintenance alerts** — daily scheduler publishes alerts through Redis Pub/Sub and forwards them to WebSocket subscribers
- **JWT-based security** — stateless authentication with role/permission-based access control
- **Secret management** — database credentials and JWT secrets are fetched from HashiCorp Vault at startup via AppRole authentication

---

## 🛠 Tech Stack

### Core Framework
| Technology | Version | Purpose |
|---|---|---|
| **Java** | 17 (LTS) | Primary programming language |
| **Spring Boot** | 4.1.0 | Application framework, auto-configuration |
| **Spring Web (MVC)** | 4.1.0 | REST API layer, request mapping |
| **Spring Validation** | 4.1.0 | Bean Validation (JSR-380), custom constraints |

### Security
| Technology | Version | Purpose |
|---|---|---|
| **Spring Security** | 4.1.0 | Authentication, authorization, CORS, CSRF |
| **JJWT (io.jsonwebtoken)** | 0.12.6 | JWT token generation, parsing, validation |
| **HashiCorp Vault** | 1.21 | Centralized secret management (AppRole auth) |
| **Spring Cloud Vault** | 2025.1.2 | Vault integration — fetches secrets at startup |

### Database & Persistence
| Technology | Version | Purpose |
|---|---|---|
| **PostgreSQL** | 18 | Primary relational database |
| **Spring Data JPA** | 4.1.0 | ORM layer, repository abstraction |
| **Hibernate** | (via JPA) | ORM engine, soft-delete via `@Filter` |
| **Flyway** | (via Boot) | Database schema versioning & migrations |
| **flyway-database-postgresql** | (via Boot) | PostgreSQL-specific Flyway driver |

### Caching & Messaging
| Technology | Version | Purpose |
|---|---|---|
| **Redis** | 7-alpine | Distributed cache + Pub/Sub message broker |
| **Spring Data Redis** | 4.1.0 | Redis template, cache abstraction |
| **Spring Cache** | 4.1.0 | `@Cacheable`, `@CacheEvict` annotations |
| **Redis Pub/Sub** | — | Maintenance alert broadcasting channel |

### Real-Time Communication
| Technology | Version | Purpose |
|---|---|---|
| **Spring WebSocket** | 4.1.0 | STOMP over WebSocket support |
| **STOMP Protocol** | — | Message broker protocol for live location updates |

### API Documentation
| Technology | Version | Purpose |
|---|---|---|
| **SpringDoc OpenAPI** | 3.0.3 | Auto-generates OpenAPI 3 spec from code |
| **Swagger UI** | (bundled) | Interactive API browser at `/swagger-ui.html` |

### Code Generation & Utilities
| Technology | Version | Purpose |
|---|---|---|
| **Lombok** | (via Boot BOM) | Boilerplate reduction (`@Data`, `@Builder`, etc.) |
| **MapStruct** | 1.6.3 | Compile-time type-safe DTO ↔ Entity mapping |
| **Spring Boot AOP / AspectJ** | 4.1.0 | Cross-cutting concerns — structured request logging |

### Build & Containerization
| Technology | Version | Purpose |
|---|---|---|
| **Maven** | 3.9.9 | Build automation, dependency management |
| **Maven Wrapper** | — | Reproducible builds without local Maven install |
| **Docker** | — | Application containerization |
| **Docker Compose** | — | Multi-service local orchestration |
| **Distroless Java 17** | nonroot | Minimal, secure production base image |

### Testing
| Technology | Version | Purpose |
|---|---|---|
| **Spring Boot Test** | 4.1.0 | Integration test support, `@SpringBootTest` |
| **Spring Security Test** | 4.1.0 | Security context mocking in tests |
| **JUnit 5** | (via Boot) | Unit test framework |

### Infrastructure Services (Docker Compose)
| Service | Image | Port |
|---|---|---|
| PostgreSQL | `postgres:18` | `5433` (host) → `5432` (container) |
| Redis | `redis:7-alpine` | `6379` |
| HashiCorp Vault | `hashicorp/vault:1.21` | `8200` |
| FleetTrack App | Built locally | `8080` |

---

## 📁 Project Structure

```
fleet-track-service/
├── src/
│   └── main/
│       ├── java/com/codems/fleettrack/
│       │   ├── FleetTrackApplication.java
│       │   ├── common/
│       │   │   ├── config/             # Redis, Web, JPA Auditing, OpenAPI configs
│       │   │   │   └── properties/     # JwtProperties, CorsConfigProperties, MaintenanceAlertProperties
│       │   │   ├── exceptions/         # GlobalExceptionHandler, BaseException, ErrorType
│       │   │   ├── redis/              # RedisPubSubConfig
│       │   │   ├── security/           # JWT filter, JwtService, SecurityConfig, handlers
│       │   │   ├── validation/         # @UniqueEmail, @CompromisedPassword constraints
│       │   │   └── websocket/          # WebSocketConfig, JwtStompChannelInterceptor
│       │   └── domain/
│       │       ├── auth/               # Registration & login endpoints
│       │       ├── base/               # BaseEntity, BaseResponse, PageResponse, RecordStatus
│       │       ├── alert/              # Maintenance alerts: scheduler, pub/sub, controller
│       │       ├── driver/             # Driver CRUD, DriverStatus enum, specifications
│       │       ├── location/           # GPS location: REST + WebSocket controllers
│       │       ├── maintenance/        # Maintenance records CRUD, MaintenanceStatus
│       │       ├── user/               # User entity & repository
│       │       └── vehicle/            # Vehicle CRUD, VehicleStatus enum, specifications
│       └── resources/
│           ├── application.yaml
│           ├── application-dev.yaml
│           ├── application-prod.yaml
│           ├── logback-spring.xml
│           └── db/
│               ├── migration/          # Flyway versioned migrations (V1–V6)
│               └── seed/              # R__seed_development_data.sql
├── vault/
│   ├── fleettrack-policy.hcl
│   └── fleettrack-secrets.example.json
├── dockerfile
├── docker-compose.yml
├── .env                               # Local environment variables (not committed)
├── .env.example                       # Template for environment variables
└── pom.xml
```

---

## ✅ Prerequisites

| Tool | Minimum Version | Install |
|---|---|---|
| Java JDK | 17 | [adoptium.net](https://adoptium.net) |
| Maven | 3.9+ | [maven.apache.org](https://maven.apache.org) or use `./mvnw` |
| Docker | 24+ | [docs.docker.com](https://docs.docker.com/get-docker/) |
| Docker Compose | v2 | Bundled with Docker Desktop |
| Vault CLI (optional) | 1.17+ | [developer.hashicorp.com/vault](https://developer.hashicorp.com/vault/downloads) |
| Git | any | [git-scm.com](https://git-scm.com) |

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Sarvar55/fleet-track-service.git
cd fleet-track-service
```

### 2. Configure Environment Variables

```bash
cp .env.example .env
```

Open `.env` and adjust the values — especially `DATABASE_PASSWORD`, `VAULT_ROLE_ID`, and `VAULT_SECRET_ID` (filled after Vault setup below).

### 3. Vault Setup (Dev Mode)

> ⚠️ The Vault container runs in **development mode** — data is in-memory only and resets on restart. Never use this configuration in production.

**Step 1 — Start infrastructure services:**

```bash
docker compose up -d vault db redis
```

Wait ~5 seconds for Vault to become healthy, then:

```bash
export VAULT_ADDR=http://127.0.0.1:8200
export VAULT_TOKEN=root
```

**Step 2 — Load secrets into Vault:**

```bash
cp vault/fleettrack-secrets.example.json vault/fleettrack-secrets.json
# Edit vault/fleettrack-secrets.json — set DATABASE_PASSWORD to match .env
vault kv put secret/fleet-track-service @vault/fleettrack-secrets.json
```

**Step 3 — Create policy and AppRole:**

```bash
vault policy write fleet-track vault/fleettrack-policy.hcl

vault auth enable approle

vault write auth/approle/role/fleet-track-service-role \
  token_policies=fleet-track \
  token_ttl=1h \
  token_max_ttl=4h \
  secret_id_num_uses=0 \
  secret_id_ttl=0
```

**Step 4 — Get credentials and update `.env`:**

```bash
# Copy the role_id output into VAULT_ROLE_ID in .env
vault read -field=role_id auth/approle/role/fleet-track-service-role/role-id

# Copy the secret_id output into VAULT_SECRET_ID in .env
vault write -field=secret_id -f auth/approle/role/fleet-track-service-role/secret-id
```

### 4. Run with Docker Compose

```bash
# Build and start everything (app + db + redis + vault)
docker compose up --build

# Or run in detached mode
docker compose up --build -d
```

Application will be available at:
- **API**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

### 5. Run Locally (without Docker)

Make sure PostgreSQL, Redis, and Vault are already running (via Docker Compose or locally), then:

```bash
# Using Maven Wrapper
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Or build the JAR first
./mvnw clean package -DskipTests
java -jar target/fleet-track-*.jar --spring.profiles.active=dev
```

---

## 📡 API Reference

All endpoints (except `/api/auth/**`) require a JWT Bearer token:

```
Authorization: Bearer <your_jwt_token>
```

### Authentication

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new user | ❌ Public |
| `POST` | `/api/auth/login` | Login and receive JWT | ❌ Public |

**Login example:**
```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@fleettrack.local","password":"Admin1234!"}' \
  | jq .token
```

The dev seed creates `admin@fleettrack.local` with password `Admin1234!`.

---

### Vehicles

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/vehicles` | Register a new vehicle |
| `GET` | `/api/vehicles/{id}` | Get vehicle by ID (cached) |
| `GET` | `/api/vehicles` | List vehicles with filters |
| `PUT` | `/api/vehicles/{id}` | Update vehicle |
| `DELETE` | `/api/vehicles/{id}` | Soft-delete vehicle |
| `GET` | `/api/vehicles/summary` | Cached vehicle count summary |

**Query parameters for `GET /api/vehicles`:**
`status`, `modelYear`, `assignedDriverId`, `make`, `model`, `page`, `size`, `sortBy`, `direction`

**Create Vehicle example:**
```bash
curl -X POST http://localhost:8080/api/vehicles \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "make": "Toyota",
    "model": "HiLux",
    "modelYear": 2023,
    "licensePlate": "10-AB-123",
    "status": "AVAILABLE"
  }'
```

---

### Drivers

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/drivers` | Create a driver profile |
| `GET` | `/api/drivers/{id}` | Get driver by ID (cached) |
| `GET` | `/api/drivers` | List drivers with filters |
| `PUT` | `/api/drivers/{id}` | Update driver profile |
| `DELETE` | `/api/drivers/{id}` | Soft-delete driver (only if unassigned) |
| `GET` | `/api/drivers/summary` | Cached driver count summary |

**Query parameters for `GET /api/drivers`:**
`status`, `licenseExpiresBefore`, `licenseExpiresAfter`, `search`, `page`, `size`, `sortBy`, `direction`

---

### Maintenance Records

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/maintenance-records` | Create a maintenance record |
| `GET` | `/api/maintenance-records/{id}` | Get record by ID (cached) |
| `GET` | `/api/maintenance-records` | List records with filters |
| `PUT` | `/api/maintenance-records/{id}` | Update a maintenance record |
| `DELETE` | `/api/maintenance-records/{id}` | Soft-delete a maintenance record |

**Query parameters for `GET /api/maintenance-records`:**
`vehicleId`, `status`, `serviceType`, `serviceDateFrom`, `serviceDateTo`, `nextServiceDueBefore`, `page`, `size`, `sortBy`, `direction`

---

### Live Location (WebSocket)

FleetTrack uses **STOMP over WebSocket** for real-time vehicle location tracking.

**Connection:**
```
ws://localhost:8080/ws
```

Include the JWT token in the STOMP `CONNECT` frame as a native header:
```
Authorization: Bearer <token>
```

| Type | Destination | Description |
|---|---|---|
| Publish | `/app/vehicle-locations/update` | Send a location update |
| Subscribe | `/topic/vehicles/{vehicleId}/location` | Receive location updates |

**REST fallback:**

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/vehicle-locations` | Push a location update via HTTP |
| `GET` | `/api/vehicle-locations/{vehicleId}/latest` | Get last known location |
| `GET` | `/api/vehicle-locations/{vehicleId}/history` | Get full location history |

**Location update payload:**
```json
{
  "vehicleId": "uuid-here",
  "latitude": 40.4093,
  "longitude": 49.8671,
  "speed": 65.5,
  "timestamp": "2024-01-15T10:30:00Z"
}
```

---

### Maintenance Alerts

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/maintenance-alerts` | List pending alerts |
| `PATCH` | `/api/maintenance-alerts/{id}/acknowledge` | Acknowledge an alert |

**WebSocket subscription:**
```
/topic/maintenance-alerts
```

The scheduler runs daily at the time defined by `MAINTENANCE_ALERT_CRON`. It finds vehicles with upcoming maintenance within `MAINTENANCE_ALERT_DAYS_AHEAD` days, publishes alerts to the Redis channel `REDIS_MAINTENANCE_ALERT_CHANNEL`, and the subscriber forwards them to connected WebSocket clients.

---

## ⚙️ Environment Variables Reference

| Variable | Default | Description |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile (`dev` / `prod`) |
| `APP_PORT` | `8080` | Application HTTP port |
| `SERVER_SHUTDOWN` | `graceful` | Graceful shutdown mode |
| `DATABASE_URL` | — | Full JDBC URL for PostgreSQL |
| `DATABASE_USERNAME` | — | PostgreSQL username |
| `DATABASE_PASSWORD` | — | PostgreSQL password (use Vault in prod) |
| `DATABASE_PORT` | `5433` | Host-mapped PostgreSQL port |
| `DATABASE_NAME` | `fleet_track` | PostgreSQL database name |
| `SPRING_DATA_REDIS_HOST` | `localhost` | Redis host |
| `SPRING_DATA_REDIS_PORT` | `6379` | Redis port |
| `SPRING_DATA_REDIS_CONNECT_TIMEOUT` | `2s` | Redis connection timeout |
| `SPRING_DATA_REDIS_TIMEOUT` | `2s` | Redis command timeout |
| `REDIS_MAINTENANCE_ALERT_CHANNEL` | `fleettrack:notifications:maintenance` | Redis Pub/Sub channel name |
| `CACHE_TTL` | `PT5M` | Default cache time-to-live (ISO 8601 duration) |
| `MAINTENANCE_ALERT_DAYS_AHEAD` | `7` | Days ahead to look for due maintenance |
| `MAINTENANCE_ALERT_CRON` | `0 0 8 * * *` | Cron expression for alert scheduler |
| `MAINTENANCE_ALERT_ZONE` | `Asia/Baku` | Timezone for the scheduler |
| `VAULT_URI` | `http://localhost:8200` | HashiCorp Vault address |
| `VAULT_ROLE_ID` | — | Vault AppRole role ID |
| `VAULT_SECRET_ID` | — | Vault AppRole secret ID |
| `VAULT_PORT` | `8200` | Host-mapped Vault port |
| `VAULT_DEV_ROOT_TOKEN_ID` | `root` | Vault dev root token (dev only!) |
| `JWT_EXPIRATION_MS` | `3600000` | JWT token expiry in milliseconds (1 hour) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Allowed CORS origins (comma-separated) |
| `CORS_ALLOW_CREDENTIALS` | `true` | Allow credentials in CORS requests |
| `CORS_ALLOWED_METHODS` | `GET,POST,PUT,PATCH,DELETE,OPTIONS` | Allowed HTTP methods |
| `CORS_ALLOWED_HEADERS` | `*` | Allowed request headers |
| `CORS_MAX_AGE` | `3600` | CORS preflight cache duration in seconds |
| `SPRINGDOC_API_DOCS_PATH` | `/v3/api-docs` | OpenAPI JSON endpoint path |
| `SPRINGDOC_SWAGGER_UI_PATH` | `/swagger-ui.html` | Swagger UI path |

---

## 🗄 Database Migrations

Flyway runs migrations automatically on startup. Migration files are in `src/main/resources/db/migration/`:

| Script | Description |
|---|---|
| `V1__init_schema.sql` | Users, roles, permissions tables |
| `V2__create_vehicles.sql` | Vehicles table |
| `V3__create_drivers.sql` | Drivers table |
| `V4__create_maintenance_records.sql` | Maintenance records table |
| `V5__create_vehicle_locations.sql` | GPS location history table |
| `V6__create_maintenance_alerts.sql` | Maintenance alerts table |
| `R__seed_development_data.sql` | Repeatable dev seed data |

To reset the database (dev only):

```bash
docker compose down -v   # removes volumes
docker compose up -d db redis vault
# Then re-run Vault setup steps 2–3
docker compose up --build app
```

---

## 📄 Swagger / OpenAPI

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interactive Swagger UI |
| `http://localhost:8080/v3/api-docs` | Raw OpenAPI 3 JSON spec |
| `http://localhost:8080/v3/api-docs.yaml` | Raw OpenAPI 3 YAML spec |

To authenticate in Swagger UI:
1. Use `POST /api/auth/login` to get a token
2. Click **Authorize** (🔓 button)
3. Enter: `Bearer <your_token>`

---

## 🗑 Uninstalling

### Stop and remove all containers + networks

```bash
docker compose down
```

### Remove containers, networks, AND all data volumes

```bash
docker compose down -v
```

### Remove the Docker image

```bash
docker rmi fleet-track
```

### Remove all FleetTrack Docker resources at once

```bash
docker compose down -v --rmi all --remove-orphans
```

### Full cleanup (remove cloned project)

```bash
cd ..
rm -rf fleet-track-service
```

> ⚠️ `docker compose down -v` **permanently deletes** the PostgreSQL database volume. All fleet data will be lost.

---

## 📝 License

This project is for educational and portfolio purposes.

---

<div align="center">
  Built with ☕ Java 17 · Spring Boot 4.1 · PostgreSQL · Redis · Vault · Docker
</div>
