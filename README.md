# order-system-service

Backend service for managing customers and orders, running on port 8083.

## Requirements

- Java 21
- Maven
- MySQL running on port `3309`

## Setup & Run

The database `order_system_db` and required tables are created automatically on startup using `src/main/resources/schema.sql`. Check `src/main/resources/application.yml` if you need to change the database username or password.

Run the service:
```bash
mvn spring-boot:run
Run tests:

Bash
mvn test
Endpoints
POST /internal/customers - create a customer

POST /internal/orders - create a new order (PENDING)

GET /internal/customers/{customerId}/orders - get customer orders

PUT /internal/orders/{orderId}/status - update order status (PENDING -> CONFIRMED -> DELIVERED, or CANCELLED before delivery)