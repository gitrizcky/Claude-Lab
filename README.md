# Order Processing Service

A Spring Boot microservice for asynchronous order processing with backend provisioning capabilities.

## Overview

This service provides a REST API for receiving orders, immediately responding to clients, and asynchronously processing orders to provision them across multiple backend systems while updating the internal C2P database.

## Features

- **Synchronous Order Reception**: Immediate response to clients with order confirmation
- **Asynchronous Processing**: Non-blocking order processing using Spring's `@Async`
- **Multiple Backend Provisioning**: Simultaneous provisioning to multiple backend systems
- **C2P Database Integration**: Persistent order tracking with status updates
- **RESTful API**: Clean REST endpoints with comprehensive validation
- **Error Handling**: Robust exception handling and error responses
- **API Documentation**: Built-in Swagger/OpenAPI documentation
- **Health Monitoring**: Actuator endpoints for service health checks

## Technology Stack

- **Spring Boot**: 3.2.1
- **Java**: 17
- **Database**: H2 (development), PostgreSQL/MySQL (production ready)
- **Build Tool**: Maven
- **API Documentation**: SpringDoc OpenAPI
- **Testing**: JUnit 5, Spring Boot Test

## Architecture

```
Client Request → REST Controller → Order Service → Database (immediate save)
                                        ↓
                                   Async Processing
                                        ↓
                    ┌───────────────────┴───────────────────┐
                    ↓                                       ↓
            Backend System 1                        Backend System N
                    ↓                                       ↓
                    └───────────────────┬───────────────────┘
                                        ↓
                            Update Order Status in C2P DB
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd order-processing-service
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The service will start on `http://localhost:8080/api`

### Configuration

The application can be configured via `application.yml`:

```yaml
app:
  backend:
    systems:
      - name: provisioning-system-1
        url: http://localhost:8081/provision
        enabled: true
      - name: provisioning-system-2
        url: http://localhost:8082/provision
        enabled: true
```

For production, use `application-prod.yml` with environment variables:

```bash
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password
export BACKEND_SYSTEM_1_URL=https://backend1.example.com/provision

mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## API Endpoints

### Create Order

**POST** `/api/orders`

Request:
```json
{
  "customerId": "CUST-001",
  "productCode": "PROD-001",
  "quantity": 5,
  "totalAmount": 500.0,
  "orderDetails": "Sample order details"
}
```

Response (201 Created):
```json
{
  "orderId": "ORD-12345678",
  "customerId": "CUST-001",
  "productCode": "PROD-001",
  "quantity": 5,
  "totalAmount": 500.0,
  "status": "RECEIVED",
  "message": "Order received and is being processed asynchronously",
  "createdAt": "2024-01-15T10:30:00"
}
```

### Get Order Status

**GET** `/api/orders/{orderId}`

Response (200 OK):
```json
{
  "orderId": "ORD-12345678",
  "customerId": "CUST-001",
  "productCode": "PROD-001",
  "quantity": 5,
  "totalAmount": 500.0,
  "status": "COMPLETED",
  "provisioningStatus": "provisioning-system-1: SUCCESS, provisioning-system-2: SUCCESS",
  "errorMessage": null,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:05",
  "processedAt": "2024-01-15T10:30:05"
}
```

### Get All Orders

**GET** `/api/orders`

Response (200 OK):
```json
[
  {
    "orderId": "ORD-12345678",
    "status": "COMPLETED",
    ...
  },
  {
    "orderId": "ORD-87654321",
    "status": "PROCESSING",
    ...
  }
]
```

### Health Check

**GET** `/api/health`

Response:
```json
{
  "status": "UP",
  "service": "order-processing-service",
  "timestamp": "2024-01-15T10:30:00"
}
```

## Order Statuses

- **RECEIVED**: Order received and saved to database
- **PROCESSING**: Order is being processed
- **PROVISIONING**: Order is being provisioned to backend systems
- **COMPLETED**: All backend systems provisioned successfully
- **PARTIALLY_COMPLETED**: Some backend systems succeeded, others failed
- **FAILED**: All backend systems failed or processing error occurred

## API Documentation

Access the interactive API documentation at:

- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api/api-docs`

## Database

### H2 Console (Development)

Access the H2 console at: `http://localhost:8080/api/h2-console`

- JDBC URL: `jdbc:h2:mem:c2pdb`
- Username: `sa`
- Password: (empty)

### Production Database

For production, configure PostgreSQL or MySQL in `application-prod.yml`.

## Testing

Run tests:
```bash
mvn test
```

Run with coverage:
```bash
mvn clean verify
```

## Monitoring

Spring Boot Actuator endpoints are available at:

- Health: `http://localhost:8080/api/actuator/health`
- Info: `http://localhost:8080/api/actuator/info`
- Metrics: `http://localhost:8080/api/actuator/metrics`

## Error Handling

The service provides standardized error responses:

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request parameters",
  "path": "/api/orders",
  "validationErrors": [
    "customerId: Customer ID is required",
    "quantity: Quantity must be at least 1"
  ]
}
```

## Async Configuration

The service uses Spring's async capabilities with configurable thread pools:

- Core Pool Size: 5
- Max Pool Size: 10
- Queue Capacity: 100

Configure in `application.yml`:

```yaml
spring:
  task:
    execution:
      pool:
        core-size: 5
        max-size: 10
        queue-capacity: 100
```

## Project Structure

```
src/
├── main/
│   ├── java/com/orderservice/
│   │   ├── client/              # Backend system integration
│   │   ├── config/              # Configuration classes
│   │   ├── controller/          # REST controllers
│   │   ├── dto/                 # Data transfer objects
│   │   ├── entity/              # JPA entities
│   │   ├── exception/           # Custom exceptions
│   │   ├── repository/          # JPA repositories
│   │   ├── service/             # Business logic
│   │   └── OrderProcessingServiceApplication.java
│   └── resources/
│       ├── application.yml
│       ├── application-prod.yml
│       └── banner.txt
└── test/
    └── java/com/orderservice/
        └── controller/          # Controller tests
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## Support

For issues and questions, please create an issue in the repository.
