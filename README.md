# Microservices Demo — an event-driven Orders platform

A small but production-shaped **Spring Boot microservices** system that demonstrates the
full cloud-native toolkit: **service discovery, an API gateway, synchronous inter-service
calls with a circuit breaker, event-driven messaging, distributed tracing, centralized
per-service configuration, containerization, and CI**.

It models a simple *Orders* platform: a client places an order through the gateway; the
order service validates and prices each line by calling the product service (resiliently),
persists the order, and publishes an `OrderPlacedEvent` to Kafka; a notification service
reacts to that event asynchronously.

> Clean-room, original project intended as a portfolio piece. No proprietary code, no
> secrets. Built with Maven (multi-module), Java 21, Spring Boot 3.4.3 and Spring Cloud
> 2024.0.1.

---

## Table of contents

- [Architecture](#architecture)
- [Placing an order — sequence](#placing-an-order--sequence)
- [Tech stack](#tech-stack)
- [Modules & ports](#modules--ports)
- [How to run (Docker Compose)](#how-to-run-docker-compose)
- [Walkthrough with curl](#walkthrough-with-curl)
- [How the pieces work](#how-the-pieces-work)
- [Project structure](#project-structure)
- [Building & testing](#building--testing)
- [Possible extensions](#possible-extensions)

---

## Architecture

```mermaid
flowchart LR
    Client([Client / curl])

    subgraph Platform
        GW["API Gateway<br/>(Spring Cloud Gateway)<br/>:8080"]
        EUREKA["Discovery Server<br/>(Eureka)<br/>:8761"]
        PROD["product-service<br/>:8081"]
        ORDER["order-service<br/>:8082"]
        NOTIF["notification-service<br/>:8083"]
        PG[("PostgreSQL")]
        KAFKA[["Kafka topic<br/>order-placed"]]
        ZIPKIN["Zipkin<br/>:9411"]
    end

    Client -->|HTTP| GW
    GW -->|"lb:// route"| PROD
    GW -->|"lb:// route"| ORDER
    GW -->|"lb:// route"| NOTIF

    ORDER -->|"OpenFeign + Resilience4j<br/>(validate & price)"| PROD
    ORDER -->|"publish OrderPlacedEvent"| KAFKA
    KAFKA -->|"consume"| NOTIF

    PROD -. register/discover .-> EUREKA
    ORDER -. register/discover .-> EUREKA
    NOTIF -. register/discover .-> EUREKA
    GW -. discover .-> EUREKA

    PROD --> PG
    ORDER --> PG

    GW -. traces .-> ZIPKIN
    PROD -. traces .-> ZIPKIN
    ORDER -. traces .-> ZIPKIN
    NOTIF -. traces .-> ZIPKIN
```

Every service registers with **Eureka** and exposes **Actuator** endpoints (health, info,
Prometheus metrics). A correlation id is generated at the gateway and propagated through
HTTP headers and Kafka message headers, complementing the trace/span ids added by
**Micrometer Tracing (Brave)** and reported to **Zipkin**.

## Placing an order — sequence

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant G as API Gateway
    participant O as order-service
    participant P as product-service
    participant K as Kafka (order-placed)
    participant N as notification-service

    C->>G: POST /api/orders
    Note over G: generate/propagate X-Correlation-Id
    G->>O: route via lb://order-service
    loop for each line item
        O->>P: GET /api/products/{id} (Feign + circuit breaker)
        alt product-service healthy
            P-->>O: ProductDTO (name, price, stock)
        else unavailable / circuit open
            P-->>O: fallback -> null  => 503 Product unavailable
        end
    end
    O->>O: compute total, persist Order
    O-)K: publish OrderPlacedEvent (+correlation id header)
    O-->>G: 201 Created (OrderResponse)
    G-->>C: 201 Created
    K-)N: deliver OrderPlacedEvent
    N->>N: store Notification, log
```

The Feign call is **synchronous** (the order needs prices before it can be saved), while
notification is **asynchronous** — the order flow never waits on, or knows about, the
notification service.

## Tech stack

| Concern | Technology |
|---|---|
| Language / build | Java 21, Maven (multi-module reactor) |
| Framework | Spring Boot 3.4.3 |
| Cloud toolkit | Spring Cloud 2024.0.1 |
| Service discovery | Netflix Eureka |
| API gateway | Spring Cloud Gateway (reactive) |
| Sync inter-service calls | Spring Cloud OpenFeign |
| Resilience | Resilience4j circuit breaker + time limiter + fallback |
| Messaging | Apache Kafka (Spring Kafka), KRaft single-node |
| Persistence | Spring Data JPA, PostgreSQL (H2 for tests) |
| API docs | springdoc-openapi (Swagger UI) |
| Observability | Spring Boot Actuator, Micrometer + Prometheus, Micrometer Tracing (Brave) → Zipkin |
| Containerization | Docker (multi-stage, non-root), Docker Compose |
| CI | GitHub Actions (JDK 21, `./mvnw verify`) |
| Testing | JUnit 5, Mockito, Spring MockMvc, Testcontainers (opt-in) |

## Modules & ports

| Module | Type | Port | Responsibility |
|---|---|---|---|
| `common` | Library JAR | – | Shared DTOs/events (`ProductDTO`, `OrderPlacedEvent`) and correlation-id constants. Not an executable jar. |
| `discovery-server` | Boot app | 8761 | Eureka service registry (`@EnableEurekaServer`). |
| `api-gateway` | Boot app | 8080 | Single entry point. Routes `lb://` to services via Eureka; global filters for logging + correlation id. |
| `product-service` | Boot app | 8081 | Product catalog CRUD. PostgreSQL. Registers with Eureka. OpenAPI. |
| `order-service` | Boot app | 8082 | Places orders; calls product-service via Feign+Resilience4j; persists; publishes `OrderPlacedEvent`. PostgreSQL. OpenAPI. |
| `notification-service` | Boot app | 8083 | Kafka consumer of `OrderPlacedEvent`; stores/logs a notification (H2 in-memory). |

Supporting infrastructure (Docker Compose): PostgreSQL `:5432`, Kafka `:9092`,
Zipkin `:9411`, Kafka-UI `:8090`.

## How to run (Docker Compose)

Prerequisites: Docker + Docker Compose, and a JDK 21 to build the jars.

```bash
# 1. Build all module jars (tests run without any external infrastructure)
./mvnw -B -DskipTests package

# 2. Build images and start the whole platform
docker compose up --build
```

Wait for the services to register (watch the Eureka dashboard at http://localhost:8761).
Useful UIs once up:

- Eureka dashboard: http://localhost:8761
- Product API docs (Swagger): http://localhost:8081/swagger-ui.html
- Order API docs (Swagger): http://localhost:8082/swagger-ui.html
- Zipkin (traces): http://localhost:9411
- Kafka-UI: http://localhost:8090
- Gateway routes actuator: http://localhost:8080/actuator/gateway/routes

## Walkthrough with curl

All calls go through the **gateway** on `:8080`.

**1. Create a couple of products**

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mechanical Keyboard","description":"Blue switches","price":89.99,"stockQuantity":50}'

curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Wireless Mouse","description":"Ergonomic","price":39.50,"stockQuantity":120}'
```

**2. List products**

```bash
curl -s http://localhost:8080/api/products
```

**3. Place an order** (order-service calls product-service to validate & price)

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{
        "customerName":"Ada Lovelace",
        "customerEmail":"ada@example.com",
        "items":[{"productId":1,"quantity":2},{"productId":2,"quantity":1}]
      }'
```

Response (201) includes the generated `orderNumber`, priced line items and `totalAmount`.

**4. Observe the notification** produced from the Kafka event

```bash
# The notification-service consumed OrderPlacedEvent asynchronously:
curl -s http://localhost:8080/api/notifications
# ...and its container logs show: "Notification stored for order ORD-XXXXXXXX -> ..."
docker compose logs notification-service | grep "Notification stored"
```

**5. See resilience in action** — stop product-service and place another order:

```bash
docker compose stop product-service
curl -i -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Grace","customerEmail":"grace@example.com","items":[{"productId":1,"quantity":1}]}'
# -> HTTP 503: the Feign circuit-breaker fallback fires and the order fails cleanly
docker compose start product-service
```

## How the pieces work

### Service discovery (Eureka)
Every service declares `spring-cloud-starter-netflix-eureka-client` and registers with the
discovery server. Services never hardcode each other's host/port — they refer to logical
service ids (`product-service`, `order-service`, …).

### API gateway
`api-gateway` uses Spring Cloud Gateway with route predicates that forward to `lb://<service-id>`
URIs; the load balancer resolves instances from Eureka. `CorrelationIdGlobalFilter`
(order `HIGHEST_PRECEDENCE`) ensures every request has an `X-Correlation-Id`, forwards it
downstream, echoes it on the response, and logs request/response.

### Circuit breaker (order → product)
`ProductClient` is an OpenFeign interface targeting `product-service`. With
`spring.cloud.openfeign.circuitbreaker.enabled=true`, every call is wrapped in a
Resilience4j circuit breaker + time limiter (config in `order-service/application.yml`).
If product-service is down/slow or the circuit is open, `ProductClientFallback` runs and
returns `null`, which `OrderService` translates into a clean `503` instead of a hard
failure. The breaker state is visible at `/actuator/health` and `/actuator/circuitbreakers`.

### Event-driven messaging (order → Kafka → notification)
On order creation, `OrderEventPublisher` sends an `OrderPlacedEvent` (JSON) to the
`order-placed` topic, attaching the correlation id as a message header.
`notification-service` consumes it with a `@KafkaListener`, decoupled from the order flow.

### Observability
All services expose Actuator with a Prometheus endpoint (`/actuator/prometheus`) and use
Micrometer Tracing (Brave) to emit trace/span ids — propagated across HTTP and Kafka — to
Zipkin. Log lines include `[service, traceId, spanId]`.

### Configuration
Kept intentionally simple: each service owns its `application.yml` with a `docker` Spring
profile that rewires hostnames (Eureka, Postgres, Kafka, Zipkin) for Compose. A full Spring
Cloud Config Server is deliberately omitted to keep the build focused and green (see
[Possible extensions](#possible-extensions)).

## Project structure

```
microservices-demo/
├── pom.xml                     # parent (BOM imports, plugin mgmt, modules)
├── mvnw, mvnw.cmd, .mvn/       # committed Maven wrapper (3.9.9)
├── docker-compose.yml          # full local stack
├── docker/postgres/init.sql    # creates productdb + orderdb
├── .github/workflows/ci.yml    # JDK 21, ./mvnw verify
├── common/                     # shared DTOs/events + constants (library jar)
├── discovery-server/           # Eureka
├── api-gateway/                # Spring Cloud Gateway + global filter
├── product-service/            # CRUD + JPA + OpenAPI  (+ Dockerfile)
├── order-service/              # Feign + Resilience4j + Kafka producer (+ Dockerfile)
└── notification-service/       # Kafka consumer (+ Dockerfile)
```

Each boot module has a multi-stage `Dockerfile` (build with the Maven wrapper on
`eclipse-temurin:21-jdk`, run on `eclipse-temurin:21-jre` as a non-root user).

## Building & testing

```bash
# Full reactor build + all unit tests (NO Docker / Kafka / Eureka needed)
./mvnw -B verify
```

Test strategy:

- **Context-load tests** on every boot app (Eureka disabled, H2, Kafka listener stopped).
- **Web-layer tests** with `@WebMvcTest` + MockMvc + Mockito (product & order controllers).
- **Service unit tests** with Mockito.
- **Resilience test**: `OrderServiceTest` mocks the Feign client returning `null`
  (simulating an open circuit / fallback) and asserts the order fails and **no event is
  published**; `ProductClientFallbackTest` covers the fallback itself.
- **Kafka listener test**: `OrderEventListenerTest` invokes the handler directly (no broker).
- **Optional integration test**: `OrderEventPublisherIT` publishes to a real Kafka via
  **Testcontainers**. It requires Docker and is **excluded** from the default build; run it
  explicitly:

  ```bash
  ./mvnw -B -Pit verify        # requires Docker
  ```

## Possible extensions

- **Spring Cloud Config Server** for truly centralized configuration (left out on purpose
  to keep the default build green and infra-free).
- Gateway rate limiting / auth (e.g. JWT), API composition.
- Outbox pattern for reliable event publishing.
- Kubernetes manifests / Helm chart as an alternative to Compose.

---

Licensed under the [MIT License](LICENSE).
