# Scalable E-Commerce Platform — Full Project Documentation

## 1) Project Overview

This repository is a Spring Boot + Spring Cloud microservices system for a basic e-commerce backend split into independent services.

The workspace currently contains:

- `service-registry` (Eureka server)
- `config-server` (Spring Cloud Config server)
- `API-gateway` (entry point / route gateway)
- `Product Catalog Service` (product domain)
- `User Service` (user domain + inter-service product lookup)

It uses service discovery, centralized configuration, API gateway routing, and resilience patterns (circuit breaker + retry) for service-to-service communication.

---

## 2) High-Level Architecture

### Core runtime roles

1. **Service Registry (`SERVICE-REGISTRY`)**
   - Runs Eureka server.
   - Other services register here and discover each other.

2. **Config Server (`CONFIG-SERVER`)**
   - Pulls configuration from external Git repository:
     `https://github.com/RajithaUBandara21/configuration-server`.
   - Business services import config from this server at startup.

3. **API Gateway (`api-gateway`)**
   - Single external entry point.
   - Routes incoming requests to internal services using Eureka logical names.

4. **Product Catalog Service (`PRODUCT-CATALOG-SERVICE`)**
   - CRUD-like operations for product records (add/get in current implementation).

5. **User Service (`USER-SERVICE`)**
   - Manages users.
   - Calls Product Catalog Service to aggregate user + product details.
   - Applies Retry and Circuit Breaker with fallback defaults.

### Request flow example

- Client calls gateway endpoint `/api/users/getUserWithProduct/{userId}`.
- Gateway forwards to `USER-SERVICE`.
- `USER-SERVICE` loads user from MySQL.
- `USER-SERVICE` calls product service endpoint `/api/product/getProduct/{productCode}`.
- Result is composed into `UserProductDTO` and returned.
- If product call fails repeatedly, fallback returns default product payload.

---

## 3) Service-by-Service Documentation

## A) service-registry

### Purpose
- Service discovery and registration hub (Eureka Server).

### Main class
- `ServiceRegistryApplication` with `@EnableEurekaServer`.

### Configuration
- `spring.application.name=SERVICE-REGISTRY`
- `server.port=8761`
- `eureka.client.register-with-eureka=false`
- `eureka.client.fetch-registry=false`

### Dependencies (key)
- `spring-cloud-starter-netflix-eureka-server`
- `spring-boot-starter-test`

### Package structure
- `com.Scalable.E_Commerce.Platform.service_registry`
  - `ServiceRegistryApplication`

---

## B) config-server

### Purpose
- Centralized externalized configuration source for other services.

### Main class
- `ConfigServerApplication`
  - `@EnableConfigServer`
  - `@EnableDiscoveryClient`

### Configuration
- `spring.application.name=CONFIG-SERVER`
- `server.port=8888`
- Eureka client points to `http://localhost:8761/eureka/`
- Git-backed config source:
  - `spring.cloud.config.server.git.uri=.../configuration-server`
  - `clone-on-start=true`
  - `default-label=main`

### Dependencies (key)
- `spring-cloud-config-server`
- `spring-cloud-starter-netflix-eureka-client`
- Actuator + tests

### Package structure
- `com.Scalable.E_Commerce.Platform.config_server`
  - `ConfigServerApplication`

---

## C) API-gateway

### Purpose
- Edge service for request routing.
- Central point for exposing microservice APIs.

### Main class
- `ApiGatewayApplication`
  - `@EnableDiscoveryClient`

### Routes (manual config in properties)
- Route 1:
  - `id=PRODUCT-CATALOG-SERVICE`
  - `uri=lb://PRODUCT-CATALOG-SERVICE`
  - `Path=/api/product/**`
- Route 2:
  - `id=USER-SERVICE`
  - `uri=lb://USER-SERVICE`
  - `Path=/api/users/**`

### Configuration
- `spring.application.name=api-gateway`
- `server.port=9191`
- Eureka client enabled (`defaultZone=http://localhost:8761/eureka/`)
- Log pattern includes `traceId` and `spanId`

### Dependencies (key)
- `spring-cloud-starter-gateway-server-webmvc`
- `spring-cloud-starter-netflix-eureka-client`
- Actuator
- Micrometer tracing + OTLP exporter

### Package structure
- `com.Scalable.E_Commerce.Platform.API_gateway`
  - `ApiGatewayApplication`

---

## D) Product Catalog Service

### Purpose
- Product domain service, currently supporting add + fetch by id.

### Main class
- `ProductCatalogServiceApplication`
  - `@EnableDiscoveryClient`

### Packages and classes

- `...Product.Catalog.Service.controller`
  - `ProductController`
    - `POST /api/product/addProduct`
    - `GET /api/product/getProduct/{id}`
  - `MessageConroller`
    - `GET /api/product/message`
    - Uses `@RefreshScope` and `${spring.boot.message}` from config server

- `...Product.Catalog.Service.service`
  - `ProductService` interface
  - `impl/ProductServiceImpl` implementation
    - Maps DTO <-> Entity
    - Persists and reads via repository

- `...Product.Catalog.Service.repository`
  - `ProductRepository extends JpaRepository<Product, Integer>`

- `...Product.Catalog.Service.entity`
  - `Product`
    - JPA entity mapped to table `product`
    - fields: `id`, `productName`

- `...Product.Catalog.Service.dto`
  - `ProductDTO`

### Configuration
- `spring.application.name=PRODUCT-CATALOG-SERVICE`
- `spring.config.import=optional:configserver:http://localhost:8888`
- RabbitMQ configured (host/port/guest)
- Tracing Zipkin enabled and sampling probability set
- Log pattern includes trace/span IDs

### Dependencies (key)
- Spring Data JPA + Web MVC
- MySQL connector
- Spring Cloud Config client
- Eureka client
- Spring Cloud Bus AMQP
- Actuator
- Tracing dependencies (Brave + OTel bridge/exporter)
- Lombok

---

## E) User Service

### Purpose
- User domain service.
- Aggregates user with product details by calling Product Catalog Service.

### Main class
- `UserServiceApplication`
  - `@EnableFeignClients`
  - `@EnableDiscoveryClient`
  - Defines `WebClient` bean
  - Contains commented RestTemplate bean option

### Packages and classes

- `...User.Service.controller`
  - `UserController`
    - `POST /api/users/addUsers`
    - `GET /api/users/getUserWithProduct/{userId}`
  - `MessageConroller`
    - `GET /api/users/message`
    - `@RefreshScope` + `${spring.boot.message}`

- `...User.Service.service`
  - `UserService` interface
    - `addUser(...)`
    - `getUserProduct(...)`
  - `APIClient` Feign client
    - `@FeignClient(name = "PRODUCT-CATALOG-SERVICE")`
    - method for product lookup endpoint
    - currently available but not used in implementation

- `...User.Service.service.impl`
  - `UserServiceImpl`
    - Uses `UserRepository` + `WebClient`
    - `addUser`: persist user via JPA
    - `getUserProduct`:
      - fetch user
      - call product service using WebClient
      - combine into `UserProductDTO`
    - Resilience:
      - `@Retry(name="PRODUCT-CATALOG-SERVICE", fallbackMethod="getDefaultProduct")`
      - `@CircuitBreaker(name="PRODUCT-CATALOG-SERVICE", fallbackMethod="getDefaultProduct")`
    - Fallback `getDefaultProduct(...)` returns synthetic default product

- `...User.Service.repository`
  - `UserRepository extends JpaRepository<Users, Integer>`

- `...User.Service.entity`
  - `Users`
    - table `users`
    - fields: `id`, `userName`, `productCode`

- `...User.Service.dto`
  - `UsersDTO`
  - `ProductDTO`
  - `UserProductDTO` (contains user + product)

### Configuration
- `spring.application.name=USER-SERVICE`
- `spring.config.import=optional:configserver:http://localhost:8888`
- RabbitMQ configured (host/port/guest)
- Actuator endpoints mostly exposed
- Circuit breaker and retry configuration for `PRODUCT-CATALOG-SERVICE`
- Log pattern includes trace/span IDs

### Dependencies (key)
- Spring Data JPA + Web MVC + WebFlux (for WebClient)
- MySQL connector
- OpenFeign
- Spring Cloud Config client
- Eureka client
- Spring Cloud Bus AMQP
- Resilience4j circuit breaker
- AOP (for resilience annotations)
- Actuator
- Micrometer tracing + OTLP exporter
- Lombok

---

## 4) API Summary (Current Endpoints)

## Gateway base
- Port: `9191`
- Routed prefixes:
  - `/api/product/**` -> Product Catalog Service
  - `/api/users/**` -> User Service

## Product Catalog Service
- `POST /api/product/addProduct`
  - body: `{ "id": number, "productName": string }`
- `GET /api/product/getProduct/{id}`
- `GET /api/product/message`

## User Service
- `POST /api/users/addUsers`
  - body: `{ "id": number, "userName": string, "productCode": string }`
- `GET /api/users/getUserWithProduct/{userId}`
- `GET /api/users/message`

---

## 5) Data and Persistence

- MySQL is the relational datastore for both business services.
- JPA entities:
  - Product service -> `product` table
  - User service -> `users` table
- `spring.jpa.hibernate.ddl-auto=update` and datasource URL/credentials are commented out in local service properties, indicating these are likely provided from config server Git repo.

---

## 6) Observability and Operations

- Actuator is enabled in gateway/config/user/product services.
- Distributed tracing artifacts present:
  - Micrometer tracing bridge
  - OpenTelemetry exporter
  - Zipkin config entries (active in product service; partly commented in user service)
- Log pattern includes trace/span IDs in gateway, user, and product.

---

## 7) Messaging and Dynamic Config

- RabbitMQ properties are set in User and Product services.
- Spring Cloud Bus AMQP dependency included in both.
- `@RefreshScope` message endpoints suggest runtime config refresh strategy (typically via `/actuator/refresh` or bus refresh event).

---

## 8) Build and Packaging

- Each service is an independent Maven Spring Boot app.
- Java version: 21.
- Spring Boot parent: `4.0.0`.
- Spring Cloud BOM: `2025.1.0`.
- Business services include Lombok annotation processing via Maven compiler plugin.
- `Product Catalog Service` and `User Service` include Dockerfile files, but root `docker-compose.yml` is currently empty.

---

## 9) Recommended Startup Order (Local)

1. Start `service-registry` (Eureka, 8761)
2. Start `config-server` (8888) and verify it connects to config Git repo
3. Start `Product Catalog Service`
4. Start `User Service`
5. Start `API-gateway` (9191)

Then call APIs via gateway:
- `http://localhost:9191/api/product/...`
- `http://localhost:9191/api/users/...`

---

## 10) Important Implementation Notes

1. In `UserServiceImpl`, product calls currently use direct URL `http://localhost:8081/...` with `WebClient`, not service-name load-balanced URI.
2. Feign client (`APIClient`) is implemented but currently commented/not used inside `UserServiceImpl`.
3. Repository methods `getById` / `getOne` can create lazy-reference behavior; this is acceptable but should be used carefully depending on transaction boundaries.
4. `docker-compose.yml` is empty, so containerized multi-service orchestration is not yet defined at root.
5. Several local DB/Eureka properties are commented in service property files, implying environment values are expected from Config Server repository.

---

## 11) Package Map (Quick Reference)

### User Service package map
- `controller`: REST endpoints (`UserController`, `MessageConroller`)
- `service`: business contracts + Feign client (`UserService`, `APIClient`)
- `service.impl`: business implementation (`UserServiceImpl`)
- `repository`: JPA data access (`UserRepository`)
- `entity`: database models (`Users`)
- `dto`: API payload models (`UsersDTO`, `ProductDTO`, `UserProductDTO`)

### Product Catalog Service package map
- `controller`: REST endpoints (`ProductController`, `MessageConroller`)
- `service`: business contracts (`ProductService`)
- `service.impl`: business implementation (`ProductServiceImpl`)
- `repository`: JPA data access (`ProductRepository`)
- `entity`: database model (`Product`)
- `dto`: API payload model (`ProductDTO`)

### Platform infra package map
- `service_registry`: Eureka server bootstrap class
- `config_server`: Config server bootstrap class
- `API_gateway`: Gateway bootstrap class

---

## 12) Current State Summary

You have already set up a strong microservice foundation:
- Discovery (Eureka)
- Central config (Config Server + Git)
- Routing (Gateway)
- Two domain services (User/Product)
- Observability components (Actuator/Tracing)
- Resilience patterns (Retry/Circuit Breaker)

The main missing piece for smoother local/dev deployment is finishing `docker-compose.yml` with all services + dependencies (MySQL, RabbitMQ, optional Zipkin/OTel collector).
