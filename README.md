# E-Commerce Backend (Spring Boot Microservices)

Implements the REST API specified in [`docs/API.md`](docs/API.md) as a Spring Cloud
microservices backend, per the Full Stack Developer final project guideline.

## Architecture

```
                     ┌──────────────────┐
                     │  discovery-server │  (Eureka, :8761)
                     └────────▲──────────┘
                              │ registers
   ┌──────────────┐   ┌───────┴───────┐   ┌────────────────┐
   │ config-server │   │  api-gateway  │   │  every service │
   │    (:8888)    │   │    (:8080)    │   │  registers &   │
   └───────────────┘   └───┬───┬───┬───┘   │  discovers via │
                            │   │   │       │     Eureka     │
              ┌─────────────┘   │   └─────────────┐
              ▼                 ▼                 ▼
      ┌───────────────┐ ┌────────────────┐ ┌──────────────────┐
      │ auth-service   │ │ product-service│ │ shopping-service │
      │   (:8081)      │ │    (:8082)     │ │     (:8083)      │
      │ users, JWT     │ │ products,      │ │ cart, favorites, │
      │                │ │ categories     │ │ orders           │
      └───────┬────────┘ └───────┬────────┘ └────────┬─────────┘
              │                  ▲                    │
              │                  │ OpenFeign           │
              │                  └────────────────────┘
              ▼
      Postgres: auth_service, product_service, shopping_service
      (one schema per service, migrated independently by Flyway)
```

- **discovery-server** — Eureka registry all services register with.
- **config-server** — Spring Cloud Config Server (native profile, serves
  `config-server/src/main/resources/config/*.yml`). Demonstrates centralized config
  (shared JWT secret, Eureka URL); each service also keeps a local `application.yml`
  with its own port/datasource so it can start standalone.
- **api-gateway** — Spring Cloud Gateway, single entry point on `:8080`, routes
  `/v1/**` to the three domain services by path, load-balanced via Eureka (`lb://`).
- **auth-service** — registration/login/refresh/logout/forgot-password, issues JWTs,
  backs `GET /v1/me`.
- **product-service** — product catalog + categories (public, no auth).
- **shopping-service** — cart, favorites, orders (all require a JWT). Calls
  `product-service` via **OpenFeign** to price cart/favorite/order lines and to
  validate products exist/are available.
- **common** — shared library (not a runnable service): JWT signing/parsing,
  the `JwtAuthenticationFilter` every service installs, the error-response envelope
  and `@RestControllerAdvice` used by all services (matches `docs/API.md`'s error
  format), and the 401/403 handlers.
- **admin-portal** (:8090) — static HTML/JS admin dashboard (login, users, master data,
  orders, audit log) that talks to the gateway directly from the browser. See
  [Admin Portal](#admin-portal) below.

## Admin Portal

Adds the course guideline's admin-side requirements (Authentication, User Management
with roles, Dashboard, Master Data CRUD/search/pagination, Business Module, Audit Log)
on top of the storefront API:

- **Roles**: every `User` now has a `role` (`CUSTOMER` or `ADMIN`), embedded as a `role`
  claim in the JWT so every service can authorize `/v1/admin/**` locally
  (`hasRole("ADMIN")`) without an extra call back to auth-service.
- **auth-service** owns `/v1/admin/users` (CRUD, search, pagination, role changes) and
  `/v1/admin/users/audit-logs`, plus `/v1/admin/dashboard/users-summary`.
- **product-service** owns `/v1/admin/products` (CRUD, search, pagination — the catalog
  is no longer Flyway-only) and `/v1/admin/products/audit-logs`, plus
  `/v1/admin/dashboard/products-summary`.
- **shopping-service** owns `/v1/admin/orders` (list/filter by status, status transitions)
  and `/v1/admin/orders/audit-logs`, plus `/v1/admin/dashboard/orders-summary`.
- Every mutating admin action writes a row to that service's own `audit_logs` table
  (actor id/email, action, entity, timestamp) — audit log is per-service rather than a
  shared aggregator service, matching each service's existing "own database" pattern.
- **auth-service** seeds one bootstrap ADMIN account on first startup (see
  `AdminBootstrapRunner`) since `/v1/auth/register` always creates a `CUSTOMER`:
  default `admin@ecommerce.local` / `Admin@12345` — override via
  `app.admin-bootstrap.email` / `app.admin-bootstrap.password` before any real deployment.
- **admin-portal** is a plain static site (no build step) served by a minimal Spring Boot
  app on `:8090`; it signs in through the gateway, decodes the JWT client-side to check
  for the `ADMIN` role, and calls the `/v1/admin/**` endpoints above.

All JSON is `snake_case` (`product_id`, `off_price`, `is_available`, `page_size`, ...)
via `spring.jackson.property-naming-strategy: SNAKE_CASE`, matching `docs/API.md`.

## Prerequisites

- JDK 21+
- Docker Desktop (for Postgres)

No local Gradle install is needed — use the included wrapper (`./gradlew` /
`gradlew.bat`).

## Running locally

1. Start Postgres (creates `auth_service`, `product_service`, `shopping_service`
   databases via `infra/init-databases.sh`):
   ```
   docker compose up -d
   ```
2. Start each service in its own terminal, in this order (each needs ~5-10s to
   register with Eureka before the next depends on it):
   ```
   ./gradlew.bat :discovery-server:bootRun
   ./gradlew.bat :config-server:bootRun
   ./gradlew.bat :auth-service:bootRun
   ./gradlew.bat :product-service:bootRun
   ./gradlew.bat :shopping-service:bootRun
   ./gradlew.bat :api-gateway:bootRun
   ./gradlew.bat :admin-portal:bootRun
   ```
3. Everything is reachable through the gateway at `http://localhost:8080/v1/...`
   (e.g. `GET /v1/categories`, `POST /v1/auth/register`).
4. Eureka dashboard: `http://localhost:8761`. Swagger UI per service:
   `http://localhost:8081/swagger-ui.html`, `:8082`, `:8083`.
5. Admin portal: `http://localhost:8090` — sign in with `admin@ecommerce.local` /
   `Admin@12345` (the auto-seeded bootstrap admin).

### Sample flow

```
POST /v1/auth/register   {"email":"a@b.com","password":"password123"}
POST /v1/products? / GET /v1/products/{id}   (no auth required)
POST /v1/cart/items      {"product_id":"prod_a53","quantity":2}   (Bearer token)
PUT  /v1/favorites/prod_a53
POST /v1/orders          {"shipping_address":{"line1":"...","city":"...","country":"..."}}
```

## Notes / deviations from a "pure" microservices reference setup

- Each service ships its **own** `server.port` / `spring.datasource.*` locally
  rather than depending exclusively on config-server for those, because
  `spring.config.import=configserver:` proved unreliable for binding complex/critical
  properties (datasource, Gateway route lists) in this environment — config-server
  still serves them (see `config-server/src/main/resources/config/`) as a working
  demonstration, but startup doesn't hard-depend on it.
- No API Gateway persistence/Redis/circuit-breaker — kept to routing + CORS given
  the project timeline.
- Product catalog is seeded via Flyway (`product-service` `V1__init.sql`) instead of
  a separate admin/CRUD API, since `docs/API.md` doesn't specify product mutation
  endpoints.
