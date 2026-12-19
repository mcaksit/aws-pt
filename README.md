# Home Service Request Platform

A personal cloud-native system-design and engineering project for creating, assigning, scheduling, and tracking home repair requests.

## Purpose

I am developing a personal demo project in this repository and maintaining a structured record of my progress. The project now implements its first vertical slice: a service professional can claim an open request through a concurrency-safe transactional workflow.

- [Project scope and system design](docs/system-design/README.md)
- [Daily development log](daily-development.md)
- [Learning resources](docs/README.md)

## Requirements

- Java 21
- No local Maven installation is required; the repository includes Maven Wrapper.

## Test

```bash
./mvnw test
```

## Run

```bash
./mvnw spring-boot:run
```

The local profile uses an in-memory H2 database, so data is reset when the application stops.

## Implemented API Slice

```http
POST /v1/service-requests/{requestId}/claim
Content-Type: application/json

{
  "professionalId": "2de5f6b7-51db-45af-a323-c6c26556ed14"
}
```

The request and assignment are persisted in one transaction. Competing claims result in one successful response and one conflict response.

## API Documentation

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
