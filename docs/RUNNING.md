# Running the E-Commerce Backend

This is the deployment/run guide for the Spring Boot microservices backend described
in [`../README.md`](../README.md) and specified by [`API.md`](API.md).

## 1. Prerequisites

| Tool | Version | Check |
|---|---|---|
| JDK | 21+ | `java -version` |
| Docker Desktop | any recent | `docker -v` |

You do **not** need Gradle installed — this repo includes the Gradle wrapper
(`gradlew` / `gradlew.bat`), which downloads the right Gradle version automatically
on first use.

Make sure Docker Desktop is actually **running** (not just installed) before step 2 —
on Windows, start it from the Start menu and wait for the whale icon in the system
tray to stop animating.

## 2. Start the database

From the project root:

```
docker compose up -d
```

This starts a single Postgres 16 container and creates three databases the first
time it runs (`auth_service`, `product_service`, `shopping_service` — one per
microservice), via `infra/init-databases.sh`.

Verify it's up:

```
docker ps
docker exec spring_boot_ecommerce_app-postgres-1 psql -U ecommerce -d ecommerce -c "\l"
```

You should see all three databases listed. If you ever want a totally clean slate
(wipes all data): `docker compose down -v` then `docker compose up -d` again.

## 3. Start the services

Each service is a separate long-running process — open **6 terminals** (or run each
with `run_in_background` / `nohup` if you're scripting it) and start them **in this
order**, waiting a few seconds between each so later services can find earlier ones
in Eureka:

```
./gradlew.bat :discovery-server:bootRun     # wait ~10s
./gradlew.bat :config-server:bootRun        # wait ~10s
./gradlew.bat :auth-service:bootRun
./gradlew.bat :product-service:bootRun
./gradlew.bat :shopping-service:bootRun
./gradlew.bat :api-gateway:bootRun
./gradlew.bat :admin-portal:bootRun
```

(On macOS/Linux use `./gradlew` instead of `./gradlew.bat`.)

Each service takes 5-10 seconds to boot. You'll know a service is ready when its
terminal prints a line like:

```
Started AuthServiceApplication in 6.7 seconds
```

### How to tell everything is healthy

```
curl http://localhost:8761                        # Eureka dashboard (HTML)
curl http://localhost:8081/actuator/health         # auth-service
curl http://localhost:8082/actuator/health         # product-service
curl http://localhost:8083/actuator/health         # shopping-service
curl http://localhost:8080/actuator/health         # api-gateway
```

Each should return `{"status":"UP"}`. Or open `http://localhost:8761` in a browser —
you should see `AUTH-SERVICE`, `PRODUCT-SERVICE`, `SHOPPING-SERVICE`, and
`API-GATEWAY` all registered.

## 4. Talk to the API

Everything is reached through the gateway on **port 8080**, base path `/v1`:

```
# Browse products (no auth required)
curl http://localhost:8080/v1/categories
curl "http://localhost:8080/v1/products?type=tablet"
curl http://localhost:8080/v1/products/prod_a53

# Register + capture the token
curl -X POST http://localhost:8080/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"password123","name":"You"}'
# -> {"user_id":"...","token":"...","refresh_token":"..."}

TOKEN=<paste the token value here>

# Add to cart
curl -X POST http://localhost:8080/v1/cart/items \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"product_id":"prod_a53","quantity":2}'

curl http://localhost:8080/v1/cart -H "Authorization: Bearer $TOKEN"

# Favorite a product
curl -X PUT http://localhost:8080/v1/favorites/prod_a53 -H "Authorization: Bearer $TOKEN"

# Checkout
curl -X POST http://localhost:8080/v1/orders \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"shipping_address":{"line1":"123 St","city":"Phnom Penh","country":"Cambodia"}}'
```

Full endpoint reference: [`API.md`](API.md).

### Admin portal

Open `http://localhost:8090` and sign in with the auto-seeded bootstrap admin account:
`admin@ecommerce.local` / `Admin@12345` (override via `app.admin-bootstrap.email` /
`app.admin-bootstrap.password` in `auth-service`'s config before any real deployment).
It covers user management (roles), product master data (CRUD/search/pagination), order
status management, a summary dashboard, and per-service audit logs — all `/v1/admin/**`
endpoints, gated to the `ADMIN` role via the JWT `role` claim.

## 5. API documentation (Swagger)

Each domain service exposes its own OpenAPI/Swagger UI directly (not through the
gateway):

- Auth: http://localhost:8081/swagger-ui.html
- Products: http://localhost:8082/swagger-ui.html
- Shopping (cart/favorites/orders): http://localhost:8083/swagger-ui.html

## 6. Stopping everything

Stop each `bootRun` process with `Ctrl+C` in its terminal (or kill the process
listening on its port), then stop Postgres:

```
docker compose down
```

Add `-v` to also delete the database volume (wipes all data):
`docker compose down -v`.

## 7. Troubleshooting

| Symptom | Likely cause / fix |
|---|---|
| `Failed to configure a DataSource` on startup | Postgres isn't running — run `docker compose up -d` first. |
| Service starts but 404s through the gateway | The gateway (`api-gateway`) came up before the service it's routing to had registered with Eureka — restart `api-gateway` last, after the other four are confirmed `UP`. |
| `401 UNAUTHORIZED` on `/v1/cart`, `/v1/favorites`, `/v1/orders`, `/v1/me` | Expected — these require `Authorization: Bearer <token>` from `/v1/auth/login` or `/v1/auth/register`. |
| `400 SIZE_REQUIRED` adding a product to cart | That product has `sizes` (see `GET /v1/products/{id}`) — include `selected_size` in the request body. |
| Port already in use (8080/8081/8082/8083/8888/8761) | A previous run is still up. Find and stop it: <br>PowerShell: `Get-NetTCPConnection -LocalPort 8080 \| Select OwningProcess` then `Stop-Process -Id <pid> -Force`. |
| Want to reset all data | `docker compose down -v && docker compose up -d`, then restart the services (Flyway re-applies migrations + seed data automatically). |

## 8. Running everything as background processes (optional, for scripting)

If you're driving this from a script/agent rather than interactive terminals:

```
nohup ./gradlew.bat :discovery-server:bootRun > discovery.log 2>&1 &
# wait for it to be healthy, then:
nohup ./gradlew.bat :config-server:bootRun > config-server.log 2>&1 &
# wait, then:
nohup ./gradlew.bat :auth-service:bootRun > auth-service.log 2>&1 &
nohup ./gradlew.bat :product-service:bootRun > product-service.log 2>&1 &
nohup ./gradlew.bat :shopping-service:bootRun > shopping-service.log 2>&1 &
nohup ./gradlew.bat :api-gateway:bootRun > api-gateway.log 2>&1 &
```

Poll `http://localhost:<port>/actuator/health` on each port until it returns `UP`
rather than sleeping a fixed amount of time.
