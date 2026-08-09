# Event-Driven E-Commerce Platform
A scalable e-commerce platform built with Spring Boot and a microservices architecture, using an event-driven approach with Apache Kafka.

## Tech Stack & Capabilities

- **Framework**: Java, Spring Boot, Spring Cloud (Gateway, Config, Eureka)
- **Databases**: PostgreSQL + MongoDB
- **Messaging**: Apache Kafka (KRaft mode) + Kafka UI
- **Security**: Keycloak
- **Observability**: Zipkin (distributed tracing)
- **Containerization**: Docker Compose

## Architecture
- **`product-service`**: Manages product catalog and inventory.
- **`customer-service`**: Handles customer profiles and data.
- **`order-service`**: Manages the order lifecycle (creation, validation).
- **`payment-service`**: Processes payments for orders.
- **`notification-service`**: Sends email notifications to users via MailDev.
- **`api-gateway`**: Single entry point for all client requests.
- **`discovery-service`**: Service discovery and load balancing via Eureka.
- **`config-server`**: Centralized configuration management.

## Getting Started

### Prerequisites
- Docker and Docker Compose

### Setup
1. **Clone the repository:**
   ```sh
   git clone <repo-url>
   cd event-driven-ecommerce
   ```

2. **Configure Environment Variables:**
   ```sh
   cp .env.example .env
   ```

3. **Run the Stack:**
   ```sh
   docker compose up -d --build
   ```

## Endpoints

- **API Gateway**: `http://localhost:8222`
- **Swagger UI**: `http://localhost:8222/swagger-ui.html`
- **Keycloak**: `http://localhost:8180` (admin/admin)
- **Eureka**: `http://localhost:8761`
- **Zipkin**: `http://localhost:9411`
- **MailDev**: `http://localhost:1080`
- **Kafka UI**: `http://localhost:8085`

## License
MIT License