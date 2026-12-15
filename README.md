# Order Analytics & Product Catalog Service

A Spring Boot service that exposes a product catalog, order summaries, sales analytics,
dashboard statistics, per-product market data and a CSV export of order lines.

- **Java 17+**, **Spring Boot 3.3**, Spring Web, Spring Data JPA
- **H2** in-memory database, seeded on startup with sample data
  (800 customers, 1,000 products, 4,000 orders, roughly 16,000 order items)
- **JUnit 5 + MockMvc** tests

## Prerequisites

- JDK 17 or newer (`java -version`)
- Maven 3.9+ (`mvn -version`)

## Run

```bash
mvn spring-boot:run
```

The server starts on http://localhost:8080 and seeds the database before accepting requests
(this takes a few seconds).

## Test

```bash
mvn test
```

## API

| Method | Path                              | Description                                      |
|--------|-----------------------------------|--------------------------------------------------|
| GET    | `/api/products`                   | Product catalog                                  |
| GET    | `/api/products/{id}`              | One product (404 if unknown)                     |
| GET    | `/api/products/{id}/market-data`  | Regional prices, warehouse stock and review stats |
| GET    | `/api/orders/summary`             | One summary line per order (customer, items, total) |
| GET    | `/api/analytics/product-sales`    | Units sold and order lines per product           |
| GET    | `/api/dashboard/stats`            | Totals, revenue by category, order status counts |
| GET    | `/api/reports/orders.csv`         | CSV export, one row per order line               |

## Benchmark

With the server running, in a second terminal:

```bash
bash benchmark.sh                       # Linux / macOS / Git Bash
```

```powershell
powershell -ExecutionPolicy Bypass -File .\benchmark.ps1     # Windows
```

Both scripts call each endpoint several times with `curl` and print `time_total` per request.
Options: `BASE_URL` and `RUNS` environment variables (bash) or `-BaseUrl` and `-Runs` parameters (PowerShell).
The first request after startup includes JVM warm-up, so compare the later runs.

## Project layout

```
src/main/java/com/example/analytics/
  config/       data seeding on startup
  controller/   REST controllers
  service/      business logic
  repository/   Spring Data JPA repositories
  model/        JPA entities
  dto/          response objects
src/test/java/com/example/analytics/HappyPathTests.java
```

## Configuration

`src/main/resources/application.properties` holds the server port and H2 datasource settings.
