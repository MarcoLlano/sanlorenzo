# San Lorenzo — Sausage inventory & sales (LAN desktop)

Maven multi-module project: a **Spring Boot** backend (REST + JWT + H2 file database) and a **JavaFX** desktop client. Run one **server** on a shop PC or small server; other PCs on the same LAN run the **client** and point it at `http://<server-ip>:8080`.

## Roles

| Role | Typical use |
|------|-------------|
| `ADMIN` | Users, catalog, stock, sales, all reports |
| `INVENTORY_MANAGER` | Catalog, stock adjustments, inventory reports |
| `SALES_CLERK` | Catalog (read), register sales, sales history, sales summary report |
| `REPORT_VIEWER` | Catalog (read), sales history, all reports (including inventory) |

## First-time demo users (seeded when the DB is empty)

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | ADMIN |
| `inventory` | `inventory123` | INVENTORY_MANAGER |
| `sales` | `sales123` | SALES_CLERK |
| `reports` | `reports123` | REPORT_VIEWER |

Change passwords and JWT secret before production (`JWT_SECRET` env var and user management in the app).

## Run the server

```text
cd server
mvn spring-boot:run
```

Listens on **all interfaces** (`0.0.0.0:8080`). Data file: `server/data/sausage-erp.*` (created on first run). H2 console: `http://<host>:8080/h2-console` (JDBC URL from `application.properties`).

## Run the desktop client

```text
cd client
mvn javafx:run
```

Set **API server** to `http://<LAN-ip-of-server>:8080` and click **Save server URL** (stored under `%USERPROFILE%\.sanlorenzo-erp\client.properties` on Windows).

## Build fat JARs

```text
mvn -q clean package
```

Server JAR: `server/target/sausage-erp-server-1.0.0-SNAPSHOT.jar` — run with `java -jar ...`.  
Client: use `mvn javafx:run` or package with a JavaFX runtime / jlink image for distribution.

## API overview

- `POST /api/auth/login` — JSON `{ "username", "password" }` → JWT + profile  
- `GET/POST /api/products`, `POST /api/products/{id}/stock` — catalog & stock  
- `GET/POST /api/sales` — list and create sales (stock decremented on sale)  
- `GET /api/reports/sales-summary?from=&to=` — ISO-8601 instants  
- `GET /api/reports/inventory-valuation`, `GET /api/reports/low-stock`  
- `GET/POST /api/users` — **ADMIN** only  

All authenticated routes use header: `Authorization: Bearer <token>`.
