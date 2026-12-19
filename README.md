# Home Service Request Platform

A personal cloud-native system-design and engineering project for creating, assigning, scheduling, and tracking home repair requests.

## Purpose

I am developing a personal demo project in this repository and maintaining a structured record of my progress. The project now supports creating a customer-owned draft and claiming an open request through a concurrency-safe transactional workflow.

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

Create an editable draft. Creating and submitting are deliberately separate so a customer can review a request before professionals can see it.

```http
POST /v1/service-requests
Content-Type: application/json

{
  "customerId": "6ee7a26b-5c42-47ea-a770-373449fe7c01",
  "category": "PLUMBING",
  "description": "The kitchen tap is leaking under the sink.",
  "area": "North Phoenix"
}
```

The API returns `201 Created`, a `Location` header, and a request in `DRAFT` status.

Read the current representation of a request:

```http
GET /v1/service-requests/{requestId}
```

The endpoint returns `200 OK` for an existing request, `404 Not Found` for an unknown request, and the shared error contract for malformed identifiers. Authentication-based ownership and field redaction are planned for the security increment.

Edit a draft using the version returned by the latest read:

```http
PATCH /v1/service-requests/{requestId}
Content-Type: application/json

{
  "version": 0,
  "category": "HEATING",
  "description": "The heater stops after five minutes.",
  "area": "Mesa"
}
```

Only `DRAFT` requests can be edited. An outdated version returns `409 STALE_VERSION`, preventing one browser session from silently overwriting a newer change.

Claim an open request:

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
