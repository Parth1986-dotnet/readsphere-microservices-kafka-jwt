# ReadSphere Microservices — Kafka + JWT Cookies

Modules:
- discovery-service (Eureka) — http://localhost:8761
- product-service (H2 + Kafka consumer)
- order-service (H2 + Feign + Kafka producer)
- api-gateway (Spring Cloud Gateway + JWT cookie auth)

## Run order
1. discovery-service
2. product-service
3. order-service
4. api-gateway

## Requirements
- Java 17
- Maven
- Kafka running locally on **localhost:9092** (e.g., via Docker or local install)

### Quick Kafka with Docker
```
docker run -p 2181:2181 -p 9092:9092 -e ALLOW_PLAINTEXT_LISTENER=yes   -e KAFKA_LISTENERS=PLAINTEXT://:9092 -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092   -e KAFKA_ZOOKEEPER_CONNECT=localhost:2181 bitnami/kafka:latest
```

## Auth (cookie-based JWT at the gateway)
- Login: `POST http://localhost:8080/auth/login` with JSON `{ "username": "user@readsphere.com", "password": "password" }`
- A cookie named `ACCESS_TOKEN` is set (HttpOnly). Use HTTPS + `JWT_SAMESITE=None` and `JWT_SECURE=true` for cross-site frontends.
- Logout: `POST /auth/logout`

## Route protection
- GET `/api/products/**` — public
- POST `/api/orders` — requires cookie JWT

## Quick test
```
# 1) Login and capture cookie
curl -i -X POST http://localhost:8080/auth/login -H "Content-Type: application/json"   -d "{"username":"user@readsphere.com","password":"password"}"

# 2) Create a product (public)
curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json"   -d "{"name":"Book A","sku":"BOOK-A","stock":10,"price":12.99}"

# 3) Place an order (requires cookie)
curl -i -X POST http://localhost:8080/api/orders -H "Content-Type: application/json"   -H "Cookie: ACCESS_TOKEN=<paste-from-login-set-cookie>"   -d "{"sku":"BOOK-A","qty":2}"
```
