# PolicyGate

**Database-backed Role and Permission Management API built with Spring Boot 4.1**

PolicyGate is a production-ready backend that implements fine-grained, database-driven Role-Based Access Control (RBAC). Unlike systems that rely on hardcoded `USER`/`ADMIN` enums, PolicyGate loads every permission authority dynamically from PostgreSQL at authentication time and caches it in Redis. Security administrators can define any permission granularity (e.g. `TASK_CREATE`, `INVOICE_APPROVE`) and assign it to roles without touching source code.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Quick Start (Docker)](#quick-start-docker)
  - [Development Seed Users](#development-seed-users)
- [Configuration](#configuration)
  - [Environment Variables](#environment-variables)
  - [Profiles](#profiles)
- [API Reference](#api-reference)
  - [Authentication](#authentication)
  - [Role Management](#role-management)
  - [Permission Management](#permission-management)
  - [User-Role Assignments](#user-role-assignments)
  - [Role-Permission Assignments](#role-permission-assignments)
  - [Permission Change Logs](#permission-change-logs)
- [Database Schema](#database-schema)
- [Security Design](#security-design)
- [Caching](#caching)
- [Audit Logging](#audit-logging)
- [Running Tests](#running-tests)
- [Production Deployment](#production-deployment)
- [License](#license)

---

## Features

- ✅ **JWT-based stateless authentication** — Register and login with email/password; receive a signed JWT
- ✅ **Dynamic permission authorities** — Authorities are loaded from PostgreSQL, not hardcoded enums
- ✅ **Fine-grained RBAC** — Manage roles and granular permission codes independently
- ✅ **Explicit assignment entities** — `UserRoleAssignment` and `RolePermissionAssignment` are first-class entities with full audit trails
- ✅ **Soft-revocation history** — Revoked assignments are retained as history; only active assignments grant access
- ✅ **Redis permission cache** — Authority lookups are cached in Redis (default TTL: 5 min); mutations evict affected cache entries
- ✅ **Append-only permission change log** — Every creation, update, assignment, and revocation creates an immutable audit record
- ✅ **Flyway-managed schema** — All DDL lives in versioned migration scripts
- ✅ **OpenAPI / Swagger UI** — Full API documentation available at `/swagger-ui.html`
- ✅ **Graceful shutdown** — Docker and production configurations support graceful shutdown phases

---

## Architecture

PolicyGate uses a **vertical slice (domain-driven) package structure**. Each domain module is self-contained with its controller, service, DTOs, entity, mapper, and repository:

```
com.codems.policygate
├── common/                       # Cross-cutting infrastructure
│   ├── config/                   # App-level beans (CORS, Cache, JPA auditing)
│   ├── exceptions/               # Global exception handler and error types
│   ├── security/
│   │   ├── config/               # SecurityConfig, SecurityExpressions, SecurityPaths
│   │   ├── filter/               # JwtAuthenticationFilter
│   │   ├── handler/              # 401 / 403 response handlers
│   │   ├── model/                # SecurityUser (UserDetails impl)
│   │   └── service/              # JwtService, PermissionAuthorityService, CustomUserDetailsService
│   ├── util/                     # ApplicationUtility (current user helper)
│   └── validation/               # @UniqueEmail, @CompromisedPassword constraints
│
└── domain/
    ├── auth/                     # Registration & login endpoints
    ├── base/                     # BaseEntity, BaseResponse, PageResponse, RecordStatus
    ├── permission/               # Permission CRUD + PermissionChangeLog audit
    ├── role/                     # Role CRUD
    ├── assignment/               # UserRoleAssignment + RolePermissionAssignment
    └── user/                     # User entity, repository, mapper
```

### Authority Resolution Flow

```
POST /api/auth/login
        │
        ▼
AuthenticationManager.authenticate()
        │
        ▼
CustomUserDetailsService.loadUserByUsername()
        │
        ▼
PermissionAuthorityService.loadAuthorities(userId)
  ├── Redis cache hit  ──► return cached List<GrantedAuthority>
  └── Cache miss       ──► PermissionRepository.findActiveCodesByUserId()
                               (user active + role active + permission active
                                + user_role_assignment active
                                + role_permission_assignment active)
                           ──► cache in Redis ──► return authorities
        │
        ▼
SecurityUser (UserDetails) built with authorities
        │
        ▼
JwtService.generateAccessToken()  ──► JWT returned to client
```

---

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1 |
| Security | Spring Security 6 · JJWT 0.12.6 |
| Persistence | Spring Data JPA · Hibernate |
| Database | PostgreSQL 18 |
| Caching | Redis 7 (Spring Cache) |
| Migrations | Flyway |
| Mapping | MapStruct 1.6.3 |
| Boilerplate | Lombok |
| API Docs | SpringDoc OpenAPI 3.0.3 |
| Build | Apache Maven 3 |
| Containerization | Docker · Docker Compose |
| Base Image | `distroless/java17-debian12:nonroot` |

---

## Project Structure

```
policy-gate/
├── src/
│   ├── main/
│   │   ├── java/com/codems/policygate/
│   │   │   ├── PolicyGateApplication.java
│   │   │   ├── common/
│   │   │   └── domain/
│   │   └── resources/
│   │       ├── application.yaml              # Profile selector only
│   │       ├── application-dev.yaml          # Development configuration
│   │       ├── application-prod.yaml         # Production configuration
│   │       ├── logback-spring.xml            # Structured logging
│   │       └── db/
│   │           ├── migration/
│   │           │   ├── V1__init_schema.sql
│   │           │   ├── V2__create_permission_change_logs.sql
│   │           │   ├── V3__create_rbac_tables.sql
│   │           │   └── V4__enforce_permission_change_logs_append_only.sql
│   │           └── seed/
│   │               └── R__seed_development_data.sql
│   └── test/
├── secrets/                   # Docker secrets (gitignored)
│   ├── DB_PASSWORD.example
│   └── JWT_SECRET.example
├── .env.example               # Common env vars template
├── .env.dev.example           # Dev-specific env vars template
├── .env.prod.example          # Production env vars template
├── docker-compose.yml         # Development stack
├── docker-compose-prod.yml    # Production stack
├── dockerfile                 # Multi-stage build
├── pom.xml
└── REQUIREMENTS.md            # Functional requirements specification
```

---

## Getting Started

### Prerequisites

- Docker ≥ 24 and Docker Compose plugin
- *(Optional for local dev without Docker)* Java 17 · Maven 3.9+ · PostgreSQL · Redis

### Quick Start (Docker)

**1. Copy environment and secret templates:**

```bash
cp .env.example .env
cp .env.dev.example .env.dev        # optional overrides
cp secrets/DB_PASSWORD.example secrets/DB_PASSWORD
cp secrets/JWT_SECRET.example secrets/JWT_SECRET
```

**2. Edit secrets (replace placeholder values):**

```bash
# secrets/DB_PASSWORD  ← put your PostgreSQL password here
# secrets/JWT_SECRET   ← put a random 32+ char string here
```

**3. Start the development stack:**

```bash
docker compose up --build
```

The stack starts three containers:

| Container | Image | Port |
|---|---|---|
| `db` | `postgres:18` | `5433` (host) → `5432` |
| `policygate-redis` | `redis:7-alpine` | `6380` (host) → `6379` |
| `policygate` | Built from `dockerfile` | `8080` |

**4. Open:**

- API base: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Development Seed Users

When running with `SPRING_PROFILES_ACTIVE=dev`, Flyway loads the repeatable migration `R__seed_development_data.sql` which creates two accounts:

| Display Name | Email | Password | Role |
|---|---|---|---|
| Administrator | `admin@policygate.local` | `PolicyGate-Dev-Admin-7xQ!2026` | `SECURITY_ADMIN` |
| Auditor | `auditor@policygate.local` | `PolicyGate-Dev-Auditor-4mZ!2026` | `AUDITOR` |

> **Warning:** These credentials exist only in the `dev` profile. The seed script is excluded from production Flyway locations. Change them before using any shared development environment.

The `SECURITY_ADMIN` role is pre-assigned every management permission. The `AUDITOR` role receives `ROLE_READ`, `PERMISSION_READ`, and `AUDIT_LOG_READ`.

---

## Configuration

### Environment Variables

| Variable | Required | Default | Description |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | No | `dev` | Active Spring profile (`dev` / `prod`) |
| `DATABASE_URL` | Yes | `jdbc:postgresql://db:5432/policy_gate` | JDBC URL |
| `DATABASE_USERNAME` | Yes | `user` | Database username |
| `DATABASE_PASSWORD` | Yes | *(secret file)* | Database password (via Docker secret) |
| `POSTGRES_DB` | No | `policy_gate` | PostgreSQL database name |
| `POSTGRES_USER` | No | `user` | PostgreSQL superuser name |
| `POSTGRES_PORT` | No | `5433` | Host-side port mapping for PostgreSQL |
| `REDIS_PORT` | No | `6380` | Host-side port mapping for Redis |
| `APP_PORT` | No | `8080` | Host-side port mapping for the app |
| `PERMISSION_AUTHORITY_CACHE_TTL` | No | `PT5M` | ISO-8601 duration for permission cache TTL |
| `JWT_SECRET` | Yes | *(secret file)* | HMAC-SHA signing key (min. 32 chars) |

### Profiles

| Profile | Flyway locations | SQL logging | Swagger |
|---|---|---|---|
| `dev` | `db/migration` + `db/seed` | Enabled | Enabled |
| `prod` | `db/migration` only | Disabled | Disabled |

---

## API Reference

All management endpoints require the `X-VERSION-API: 1.0` request header and a valid `Authorization: Bearer <jwt>` header.

### Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | None | Register a new user |
| `POST` | `/api/auth/login` | None | Login and receive a JWT |

**Register request:**
```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "S3cur3P@ssw0rd!"
}
```

**Login request:**
```json
{
  "email": "alice@example.com",
  "password": "S3cur3P@ssw0rd!"
}
```

**Login response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresAt": "2026-07-17T12:00:00Z",
  "user": {
    "id": 1,
    "username": "alice",
    "email": "alice@example.com"
  }
}
```

### Role Management

| Method | Endpoint | Authority Required | Description |
|---|---|---|---|
| `POST` | `/api/roles` | `ROLE_CREATE` | Create a new role |
| `PUT` | `/api/roles/{id}` | `ROLE_UPDATE` | Update role name, description, or active state |
| `GET` | `/api/roles` | `ROLE_READ` | List all roles (paginated) |

**Create role request:**
```json
{
  "name": "TASK_MANAGER",
  "description": "Can create and assign tasks"
}
```

### Permission Management

| Method | Endpoint | Authority Required | Description |
|---|---|---|---|
| `POST` | `/api/permissions` | `PERMISSION_CREATE` | Define a new permission code |
| `PUT` | `/api/permissions/{id}` | `PERMISSION_UPDATE` | Update description or active state |
| `GET` | `/api/permissions` | `PERMISSION_READ` | List all permissions (paginated) |

> Permission `code` is **immutable** after creation. Deactivating a permission immediately evicts the Redis cache for all affected users.

**Create permission request:**
```json
{
  "code": "TASK_CREATE",
  "description": "Allows creating new tasks"
}
```

### User-Role Assignments

| Method | Endpoint | Authority Required | Description |
|---|---|---|---|
| `POST` | `/api/users/{userId}/roles` | `USER_ROLE_ASSIGN` | Assign a role to a user |
| `DELETE` | `/api/users/{userId}/roles/{roleId}` | `USER_ROLE_REVOKE` | Revoke a role from a user |
| `GET` | `/api/users/{userId}/roles` | `ROLE_READ` | List active roles for a user |

Only active users and active roles can be assigned. Duplicate active assignments are rejected with `409 Conflict`. Revoked assignments are retained as history.

### Role-Permission Assignments

| Method | Endpoint | Authority Required | Description |
|---|---|---|---|
| `POST` | `/api/roles/{roleId}/permissions` | `ROLE_PERMISSION_ASSIGN` | Assign a permission to a role |
| `DELETE` | `/api/roles/{roleId}/permissions/{permissionId}` | `ROLE_PERMISSION_REVOKE` | Revoke a permission from a role |
| `GET` | `/api/roles/{roleId}/permissions` | `PERMISSION_READ` | List active permissions for a role |

Every assignment and revocation operation also writes a `PermissionChangeLog` record within the same transaction.

### Permission Change Logs

| Method | Endpoint | Authority Required | Description |
|---|---|---|---|
| `GET` | `/api/permission-change-logs` | `AUDIT_LOG_READ` | List permission change events (paginated) |

**Sample log entry:**
```json
{
  "id": 42,
  "action": "ASSIGNED_TO_ROLE",
  "permissionId": 7,
  "roleId": 2,
  "actorUserId": 1,
  "changedAt": "2026-07-16T10:30:00Z"
}
```

Possible `action` values: `CREATED`, `UPDATED`, `DELETED`, `ASSIGNED_TO_ROLE`, `REMOVED_FROM_ROLE`.

---

## Database Schema

```
users
  id, username, email, password, enabled, account_non_locked,
  status (ACTIVE|DELETED), created_at, updated_at, created_by, updated_by, deleted_at

roles
  id, name (UPPER_SNAKE unique), description, active,
  created_at, updated_at, created_by, updated_by

permissions
  id, code (UPPER_SNAKE unique, immutable), description, active,
  created_at, updated_at, created_by, updated_by

user_role_assignments
  id, user_id → users, role_id → roles,
  revoked_at, revoked_by,
  created_at, updated_at, created_by, updated_by
  UNIQUE INDEX on (user_id, role_id) WHERE revoked_at IS NULL

role_permission_assignments
  id, role_id → roles, permission_id → permissions,
  revoked_at, revoked_by,
  created_at, updated_at, created_by, updated_by
  UNIQUE INDEX on (role_id, permission_id) WHERE revoked_at IS NULL

permission_change_logs  [append-only via DB trigger]
  id, action, permission_id, role_id, actor_user_id, changed_at
```

Partial unique indexes on the assignment tables enforce the constraint that only one active assignment per pair can exist, while still allowing historical revoked rows.

---

## Security Design

- **Stateless sessions** — No `HttpSession`; every request must carry a valid JWT.
- **Filter chain** — `JwtAuthenticationFilter` runs before `UsernamePasswordAuthenticationFilter`, validates the token, and populates `SecurityContextHolder`.
- **Method-level authorization** — `@EnableMethodSecurity` + `@PreAuthorize(SecurityExpressions.HAS_*)` guards service methods. The authority constants in `SecurityExpressions` are the single source of truth.
- **Permission codes as authorities** — Active permission codes (e.g. `TASK_CREATE`) are mapped to `SimpleGrantedAuthority` and become Spring Security authorities. No ROLE_ prefix convention is used.
- **503 on disabled/locked accounts** — `CustomUserDetailsService` enforces `enabled` and `account_non_locked` flags.
- **Custom error handlers** — `CustomAuthenticationEntryPoint` returns `401`; `CustomAccessDeniedHandler` returns `403` — both in the standard `BaseResponse` envelope.
- **Compromised password check** — `@CompromisedPassword` validation annotation rejects known-breached passwords on registration.
- **Distroless base image** — The production Docker image uses `gcr.io/distroless/java17-debian12:nonroot`; no shell, no package manager, non-root user.

---

## Caching

Spring Cache with a Redis backend manages three named caches:

| Cache name | Key | Eviction trigger |
|---|---|---|
| `permissionAuthorities` | `userId` | Role/permission mutation; assignment or revocation |
| `userRoles` | `userId` | User-role assignment or revocation |
| `rolePermissions` | `roleId` | Role-permission assignment or revocation |
| `roles` | Pageable hash | Role create or update |

Default TTL is **5 minutes**, configurable via `PERMISSION_AUTHORITY_CACHE_TTL` (ISO-8601 duration). A targeted `@CacheEvict(key = "#userId")` is used where possible; `allEntries = true` is used only when a change can affect multiple users (e.g. deactivating a role).

---

## Audit Logging

Every permission lifecycle event produces an immutable `permission_change_logs` row. The append-only guarantee is enforced at the database level by a trigger (migration `V4`) that prevents `UPDATE` and `DELETE` on this table.

Tracked events:

| Action | Triggered by |
|---|---|
| `CREATED` | `PermissionService.create()` |
| `UPDATED` | `PermissionService.update()` |
| `ASSIGNED_TO_ROLE` | `AssignmentService.assignPermissionToRole()` |
| `REMOVED_FROM_ROLE` | `AssignmentService.revokePermissionFromRole()` |

The log record and the mutation that caused it are committed in the **same transaction** (requirement `DATA-004`).

---

## Running Tests

```bash
./mvnw test
```

Spring Security test support is included (`spring-security-test`) for testing secured endpoints without a running container.

---

## Production Deployment

Use the production Docker Compose file which disables the seed profile and sets stricter defaults:

```bash
cp .env.prod.example .env.prod
# Edit .env.prod with real credentials
docker compose -f docker-compose-prod.yml --env-file .env.prod up -d
```

Key production differences:

- `SPRING_PROFILES_ACTIVE=prod` → seed SQL excluded from Flyway
- SQL logging disabled
- Swagger UI disabled (configurable)
- Graceful shutdown with 30-second phase timeout

---

## License

This project is released under the [MIT License](LICENSE).
