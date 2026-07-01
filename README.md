# Event Driven Ecommerce

A scalable ecommerce platform built with Java, Spring Boot, and Microservices architecture.

## Tech Stack

- Java 17, Spring Boot, Maven
- PostgreSQL, MongoDB
- Kafka, Zookeeper
- Keycloak, Eureka, Zipkin, MailDev
- Docker, Docker Compose

## Features

- **API Gateway**: Routes and secures client requests.
- **Service Discovery**: Eureka for dynamic service tracking.
- **Central Config**: Unified configuration management.
- **Core Services**: Product, Order, Customer, Payment.
- **Async Messaging**: Kafka for event-driven communication.
- **Auth**: Keycloak with OAuth2/JWT.
- **Tracing**: Zipkin for distributed tracking.
- **Containerized**: Runs in Docker.

## Getting Started

1. **Clone the Repository**:

   ```sh
   git clone <repo-url>
   cd event-driven-ecommerce
   ```

2. **Start Services**:

   ```sh
   docker-compose up -d
   ```

3. **Run Individual Service**:

   ```sh
   cd <service>
   mvn clean install
   mvn spring-boot:run
   ```