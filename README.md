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
  format), and the 401 `AuthenticationEntryPoint`.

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
   ```
3. Everything is reachable through the gateway at `http://localhost:8080/v1/...`
   (e.g. `GET /v1/categories`, `POST /v1/auth/register`).
4. Eureka dashboard: `http://localhost:8761`. Swagger UI per service:
   `http://localhost:8081/swagger-ui.html`, `:8082`, `:8083`.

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
