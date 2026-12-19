# Home Service Request Platform

> A focused, presentation-ready system design for a realistic Spring Boot project. The implementation demonstrates the identified development gaps through one complete business journey instead of expanding into unrelated product features.

## 1. Problem Statement and Design Starting Point

A customer needs a simple way to describe a home repair problem. A service professional needs to find open requests and claim one without another professional claiming the same request at the same time.

The main example is intentionally familiar: a leaking tap, a broken heater, or an electrical problem. It creates useful engineering problems without requiring specialist property-industry knowledge.

The design starts in this order:

```mermaid
flowchart LR
    A[Problem and actors] --> B[Functional requirements]
    B --> C[Measured quality goals]
    C --> D[Use cases and lifecycle]
    D --> E[Modular monolith]
    E --> F[Data and API design]
    F --> G[Critical sequences]
    G --> H[Failure handling]
    H --> I[AWS deployment and monitoring]
    I --> J[Incremental implementation]
```

This order matters because technology should solve a named problem. For example, optimistic locking exists because two users can update the same data, and a circuit breaker exists because a remote service can fail repeatedly.

## 2. Actors and Real-Life Journey

| Actor | Real-life goal | Technical effect |
| --- | --- | --- |
| Customer | Create, correct, and submit a repair request. | Requires validation, draft editing, transactions, and clear API errors. |
| Service professional | Search open work and claim one request. | Requires pagination, query design, concurrency control, and conflict handling. |
| Availability service | Confirm that a professional is available before a claim. | Provides one controlled example of service communication, timeout, retry, circuit breaker, and fallback behavior. |
| Developer/operator | Deploy, observe, and troubleshoot the application. | Requires health checks, logs, metrics, correlation IDs, and an AWS deployment path. |

```mermaid
flowchart LR
    Customer -->|create and edit| Draft[DRAFT request]
    Draft -->|submit| Open[OPEN request]
    Professional -->|search| Open
    Professional -->|claim| Assigned[ASSIGNED request]
    Professional -. availability check .-> Availability[Availability service]
    Operator -->|health, logs, metrics| Platform[Running platform]
```

## 3. Project Scope

### Core business scope

- Create a draft service request.
- Read one request by its identifier.
- Edit a draft using a version number so stale data cannot overwrite a newer change.
- Submit a valid draft and make it visible as open work.
- Search open requests by category with bounded pagination and stable sorting.
- Claim an open request exactly once, even when professionals act concurrently.
- Check professional availability through a small external-service contract.
- Expose API documentation, health, metrics, and useful structured logs.
- Package and deploy the application using a small set of core AWS services.

### Project boundary

- Synthetic identifiers and example data are used; no real personal information is stored.
- The deliverable is a backend API and Swagger UI, not a polished frontend.
- Payments, pricing, maps, routing, file uploads, appointments, ratings, and marketplace administration are outside the business problem being demonstrated.
- The first deployment is one modular Spring Boot application and one relational database.

The boundary keeps the project finishable while still producing evidence for Core Java, Spring Boot, database work, service communication, resilience, AWS, DevOps, system design, problem solving, and AI-assisted development.

## 4. Functional Requirements With Real-Life Examples

| ID | Requirement and real-life example | Why it exists | Verification example |
| --- | --- | --- | --- |
| FR-01 | Create a draft. A customer starts a plumbing request and receives a generated request ID. | A server-owned ID gives the resource one stable address and lets the customer save work before publishing it. | A valid `POST` returns `201`; invalid category or blank description returns `400` and stores nothing. |
| FR-02 | Read a request. The customer or demo user opens the saved request using its ID. | A separate read use case keeps HTTP mapping away from persistence entities and supports a clear not-found response. | Existing ID returns the DTO; unknown ID returns `404 REQUEST_NOT_FOUND`. |
| FR-03 | Edit only a draft. The customer corrects the description before submitting it. | `@Version` prevents an older browser tab from silently overwriting a newer change. | Current version succeeds; stale version returns `409 STALE_VERSION`; an open request cannot be edited. |
| FR-04 | Submit a complete draft. The finished plumbing request changes from `DRAFT` to `OPEN`. | Submission is a business command with validation, not an unrestricted status update. | Complete draft becomes `OPEN` in one transaction; incomplete draft returns a validation error; repeating submission is safe. |
| FR-05 | Search open work. A plumber requests the first 20 open plumbing jobs. | Pagination bounds memory and response size; category filtering and indexes avoid scanning unrelated rows. | Repository/API tests verify category, status, stable order, maximum page size, and generated query count. |
| FR-06 | Claim exactly once. Two professionals click claim for the same job. | The database, not timing assumptions in Java, must protect the one-active-assignment rule. | A coordinated concurrency test produces one success, one conflict, and one active assignment. |
| FR-07 | Verify availability before claim. An unavailable professional cannot accept another job. | One small remote contract demonstrates service communication without splitting the whole application into microservices. | A mock service verifies the request contract; timeout and `5xx` tests verify bounded retry and circuit-breaker behavior. |
| FR-08 | Expose operational evidence. A developer can determine why an API call failed. | A deployed system is incomplete if it cannot be observed and diagnosed. | Smoke tests verify health/readiness; logs contain a correlation ID; metrics expose request duration and claim conflicts. |

## 5. Measured Non-Functional Requirements

These are moderate targets for a demonstrable personal project, not claims of internet-scale traffic.

| ID | Target | Reason | Verification |
| --- | --- | --- | --- |
| NFR-01 Integrity | A stale edit never overwrites a newer edit, and only one active assignment exists per request. | Concurrency is the most important correctness risk in the workflow. | Optimistic-lock and simultaneous-claim integration tests. |
| NFR-02 API latency | With a representative demo dataset, local p95 read/search latency stays below 300 ms. | It is measurable without inventing unrealistic scale. | Repeatable load-test script reports p50, p95, and p99. |
| NFR-03 Resilience | The availability call has a short timeout; only transient read failures receive a bounded retry; repeated failures open a circuit. | Threads must not wait forever or create a retry storm. | Mocked latency and error tests assert timeout, attempt count, open circuit, and recovery. |
| NFR-04 Maintainability | Domain and application code do not depend on controllers, JPA implementations, or HTTP clients. | Dependency direction makes the code explainable and testable. | Package/architecture tests and code review. |
| NFR-05 Observability | Every request has a correlation ID, structured outcome log, health status, and basic API/JVM/database metrics. | Production troubleshooting needs evidence across the request path. | Actuator smoke tests and one documented troubleshooting exercise. |
| NFR-06 Delivery | Build, tests, container creation, and deployment checks are repeatable. | DevOps evidence should be reproducible rather than a one-time manual success. | CI result, container smoke test, and deployment health check. |
| NFR-07 Cost | The AWS demo uses one region, bounded resources, short log retention, tags, and a budget alert. | Learning infrastructure must not create uncontrolled cost. | AWS configuration review and budget notification test. |

## 6. Use Cases and Lifecycle

### UC-01 Create and revise a draft

- **Actor:** Customer
- **Flow:** create → read → edit with the current version
- **Alternative:** invalid data returns field errors; stale data returns a conflict
- **Why it is valuable:** demonstrates REST, validation, DTO mapping, exceptions, JPA, and optimistic locking

### UC-02 Submit and discover work

- **Actors:** Customer and professional
- **Flow:** submit valid draft → request becomes open → professional searches by category
- **Alternative:** incomplete draft remains a draft; invalid pagination returns a validation error
- **Why it is valuable:** demonstrates domain rules, transactions, Streams/collections where appropriate, projections, pagination, indexes, and query analysis

### UC-03 Claim safely

- **Actor:** Professional
- **Flow:** request availability → verify the request is open → create assignment → return assigned state
- **Alternative:** availability service is unavailable, professional is unavailable, or another professional wins the race
- **Why it is valuable:** demonstrates service communication, resilience, concurrency, uniqueness, transaction boundaries, and clear error contracts

### Lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT: customer creates
    DRAFT --> DRAFT: customer edits with current version
    DRAFT --> OPEN: customer submits valid request
    OPEN --> ASSIGNED: available professional claims
    ASSIGNED --> [*]: demonstrated project outcome
```

Only domain methods may perform these transitions. Controllers ask an application use case to act; they do not set status fields directly.

## 7. Architecture Decision: Modular Monolith First

The project begins as a modular monolith, not as several independently deployed microservices.

This is the appropriate starting point because:

- one developer can build, test, debug, and deploy it by the presentation deadline;
- request and assignment changes can use short local database transactions;
- module boundaries still demonstrate service responsibility and dependency direction;
- one real HTTP integration is enough to practise timeout, retry, circuit breaker, and fault handling;
- a module can be extracted later when measurements or team ownership justify the operational cost.

```mermaid
flowchart TB
    Client[Swagger UI / API client] --> API[REST adapters]

    subgraph App[Modular Spring Boot application]
        API --> RequestApp[Request application use cases]
        API --> AssignmentApp[Assignment application use cases]
        RequestApp --> RequestDomain[Request domain]
        AssignmentApp --> AssignmentDomain[Assignment domain]
        AssignmentApp --> AvailabilityPort[Availability port]
        RequestApp --> RequestPort[Request repository port]
        AssignmentApp --> AssignmentPort[Assignment repository port]
    end

    RequestJpa[JPA request adapter] --> RequestPort
    AssignmentJpa[JPA assignment adapter] --> AssignmentPort
    AvailabilityHttp[HTTP availability adapter] --> AvailabilityPort
    RequestJpa --> DB[(PostgreSQL / H2 locally)]
    AssignmentJpa --> DB
    AvailabilityHttp --> External[Availability service stub]
    App --> Ops[Actuator + structured logs + metrics]
```

### Why each component exists

| Component | Responsibility | Design reason |
| --- | --- | --- |
| Request domain/module | Draft rules, validation, editing, submission, and lifecycle. | Centralizes business rules instead of spreading status changes across controllers. |
| Assignment domain/module | Search and one-winner claim rules. | Claiming has different queries and concurrency rules from draft editing. |
| Availability port and adapter | A small contract for a remote availability check. | The domain depends on an interface; HTTP and resilience configuration stay replaceable infrastructure details. |
| JPA adapters | Map domain persistence needs to Hibernate/JPA. | Keeps persistence annotations and queries from determining application flow. |
| REST adapters | Validate HTTP input and translate results/errors. | HTTP status and JSON are delivery concerns, not domain rules. |
| Actuator and telemetry | Health, metrics, and troubleshooting evidence. | Deployment and production support are part of the project outcome. |

### When extraction would be justified

A module becomes a microservice only if it needs independent scaling, release cadence, fault isolation, or team ownership. Extraction would then require an explicit API contract, authentication, distributed tracing, versioning, and failure handling. Until such evidence exists, the local module boundary is simpler and safer.

## 8. Key Data Model

```mermaid
erDiagram
    SERVICE_REQUEST ||--o| ASSIGNMENT : "has active assignment"

    SERVICE_REQUEST {
        uuid id PK
        uuid customer_id
        string category
        string description
        string service_area
        string status
        long version
        timestamp created_at
        timestamp updated_at
    }

    ASSIGNMENT {
        uuid id PK
        uuid service_request_id FK
        uuid professional_id
        string status
        long version
        timestamp claimed_at
        timestamp released_at
    }
```

### Why there are two entities

- `ServiceRequest` owns the customer problem and its lifecycle. Its `version` supports optimistic locking during draft edits and state changes.
- `Assignment` records who claimed the work. Keeping it separate makes the one-active-assignment database constraint explicit and preserves room for future assignment history without bloating the request row.

### Important database decisions

- Store enums as readable strings so rows are understandable during troubleshooting.
- Use `@Version` to detect stale writes; never silently apply the last write.
- Enforce one active assignment using both domain checks and a database uniqueness rule.
- Index the actual search path: request status + category + creation time.
- Use a DTO projection and bounded `Pageable` query for the open-work list.
- Inspect generated SQL and an `EXPLAIN` plan before calling a query optimized.
- Keep transactions short and never hold one open during the remote availability call.

## 9. API Outline and Endpoint Reasons

| Method and path | Purpose | Why this shape | Expected evidence |
| --- | --- | --- | --- |
| `POST /v1/service-requests` | Create a draft. | `POST` on the collection creates a server-identified resource. | `201 Created`, `Location` header, validation tests. |
| `GET /v1/service-requests/{requestId}` | Read one request. | The ID identifies one stable resource. | DTO mapping and `404` handling. |
| `PATCH /v1/service-requests/{requestId}` | Edit selected draft fields. | `PATCH` matches partial form correction; version is required to protect against stale updates. | Success with current version; `409` with stale version. |
| `POST /v1/service-requests/{requestId}/submission` | Submit a draft. | Submission is a named business command with rules; clients must not freely patch status. | Valid lifecycle transition, transaction, safe repetition. |
| `GET /v1/service-requests?category=PLUMBING&page=0&size=20` | Search open work. | The use case always restricts results to `OPEN`; category and bounded pagination belong to the collection query. | Stable sorting, capped size, redacted projection, and query-plan evidence. |
| `POST /v1/service-requests/{requestId}/claim` | Claim an open request. | Claim is a command with availability, authorization, and concurrency rules. | One concurrent winner and clear conflict response. |
| `GET /actuator/health` | Check application readiness. | Deployment infrastructure needs a machine-readable health signal. | Container and AWS health checks. |
| `/swagger-ui.html` | Explore the API. | A demonstrable project needs readable, executable API documentation. | Endpoint descriptions, examples, and response codes. |

### Why command endpoints are used

A generic `PATCH` containing `{ "status": "ASSIGNED" }` would allow a client to bypass availability and concurrency rules. `/submission` and `/claim` state the business intention, let one use case enforce all rules, and make tests easier to read.

### Standard error response

Every failure returns a consistent problem-details response with HTTP status, stable application code, safe message, field violations when relevant, timestamp, and correlation ID.

- `400 VALIDATION_FAILED`
- `404 REQUEST_NOT_FOUND`
- `409 STALE_VERSION`
- `409 REQUEST_ALREADY_CLAIMED`
- `422 INVALID_STATE_TRANSITION`
- `503 AVAILABILITY_SERVICE_UNAVAILABLE`

## 10. Critical Sequences and Transaction Boundaries

### Draft editing with optimistic locking

```mermaid
sequenceDiagram
    actor Customer
    participant API as Request API
    participant App as Update use case
    participant DB as Database
    Customer->>API: PATCH request + version 2
    API->>App: validated command
    App->>DB: load request
    App->>App: require DRAFT and version 2
    App->>DB: update where version = 2
    DB-->>App: saved as version 3
    App-->>Customer: 200 request + version 3
    Note over App,DB: A second update using version 2 receives 409
```

### Concurrent claim with remote availability

```mermaid
sequenceDiagram
    actor Professional
    participant API as Claim API
    participant Availability as Availability service
    participant App as Claim use case
    participant DB as Database
    Professional->>API: POST claim
    API->>Availability: GET availability (timeout + breaker)
    Availability-->>API: available
    API->>App: claim command
    App->>DB: begin short transaction
    App->>DB: verify OPEN and insert active assignment
    alt first professional
        DB-->>App: commit
        App-->>Professional: 200 ASSIGNED
    else another professional already claimed
        DB-->>App: uniqueness/version conflict
        App-->>Professional: 409 REQUEST_ALREADY_CLAIMED
    end
```

The remote call occurs before the local transaction begins. A slow dependency therefore does not hold a database connection or lock while waiting.

## 11. Failure Scenarios and Resilience Decisions

| Scenario | User-visible result | Design response | Test |
| --- | --- | --- | --- |
| Old browser tab edits a draft | Clear stale-version conflict. | `@Version`, domain version check, and `409`. | Two updates use the same original version; only one succeeds. |
| Two professionals claim together | One succeeds and one receives a conflict. | Short transaction, optimistic locking, and uniqueness constraint. | Threads start at a barrier; assert one active assignment. |
| Availability call is slow | Claim fails within a known time. | Client timeout; no database transaction is open while waiting. | Mock response delay exceeds the configured timeout. |
| Availability service returns transient `5xx` | A small number of attempts occur, then a safe failure. | Retry only the idempotent availability read, using bounded backoff. | Assert exact attempt count and total duration bound. |
| Availability service keeps failing | New calls fail quickly until recovery is tested. | Circuit breaker protects threads and the dependency. | Drive the breaker open, assert fast failure, then verify half-open recovery. |
| Search query becomes slow | Dashboard/logs reveal the endpoint and query. | Bounded pagination, index, query metric, slow-query logging, and plan inspection. | Representative dataset plus latency and SQL-plan check. |
| Application instance stops | Health check fails and traffic is moved/restarted. | Stateless container and load-balancer health check. | Stop one task and observe replacement without data loss. |

### Pattern meanings in this project

- **Timeout:** limits how long the availability HTTP call may occupy a thread.
- **Retry:** repeats only a transient, idempotent availability read; it never repeats a database claim command.
- **Circuit breaker:** temporarily stops calls after repeated failures, then probes recovery.
- **Optimistic locking:** detects stale changes without holding long database locks.
- **Database constraint:** provides the final guarantee that two active assignments cannot exist.
- **Fallback:** returns a clear service-unavailable result; it never invents that an unknown professional is available.

## 12. Verification Strategy

| Test type | What it proves | Project example |
| --- | --- | --- |
| Unit test | Pure Java rules and typed exceptions are correct. | Draft validation and allowed lifecycle transitions. |
| Repository test | JPA mapping, query, version, constraint, and pagination work against a real database. | Open-request projection and one-active-assignment rule. |
| API integration test | Validation, controller mapping, transaction behavior, and error responses work together. | Create/read/edit/submit/search/claim journey. |
| Concurrency test | Correctness survives simultaneous access. | Multiple claim attempts create exactly one winner. |
| Resilience test | HTTP client timeout, retry, and circuit breaker use the intended policy. | Mock availability service delays and `5xx` responses. |
| Architecture test | Modules follow dependency direction. | Domain packages cannot import web or persistence adapters. |
| Load/query test | Measured latency and query behavior meet the modest target. | Paginated open-work search on representative data. |
| Deployment smoke test | The packaged application starts and serves required endpoints. | Container health, Swagger, create, search, and claim checks. |

### Claim verification example

1. Store one `OPEN` request in the integration database.
2. Configure the availability stub to return available for each professional.
3. Start several claim requests from a synchronization barrier.
4. Verify exactly one success and conflicts for the other callers.
5. Verify the database contains one active assignment and the request is `ASSIGNED`.
6. Read the request again and verify the winning professional is returned.

This test proves the API, use case, transaction, JPA mapping, optimistic lock, and database constraint together.

## 13. AWS Deployment and Observability

```mermaid
flowchart TB
    User[Swagger / API client] --> ALB[Application Load Balancer]
    ALB --> ECS[ECS Fargate task<br/>Spring Boot container]
    ECS --> RDS[(RDS PostgreSQL)]
    ECS --> Availability[Availability service stub/API]
    ECR[ECR container registry] --> ECS
    Secrets[Secrets Manager] --> ECS
    ECS --> CW[CloudWatch logs and metrics]
    ALB --> CW
    RDS --> CW
    CW --> Alarm[Dashboard and alarms]
    CI[CI pipeline] --> ECR
    CI --> ECS
```

### Why these AWS components

- **ECR:** stores one versioned application image.
- **ECS Fargate:** runs the container without managing EC2 hosts and supports health-based replacement.
- **Application Load Balancer:** provides one controlled entry point and checks application health.
- **RDS PostgreSQL:** provides managed relational storage for transactions, constraints, indexes, and backups.
- **Secrets Manager:** keeps database credentials outside source code and container images.
- **CloudWatch:** centralizes logs, metrics, dashboards, and alarms for troubleshooting.

### Operational signals

- HTTP request count, duration, and error rate by endpoint
- JVM memory, garbage collection, and thread use
- database connection-pool use and query latency
- optimistic-lock and claim-conflict counts
- availability-client timeout, retry, and circuit state
- application readiness and deployment health
- correlation ID in each request outcome log

### Small troubleshooting exercise

If claim requests begin returning `503`, follow one correlation ID, check the availability-client timeout metric and circuit state, confirm whether the database transaction began, inspect dependency logs, and verify recovery after the circuit moves to half-open. This turns monitoring into an explainable production-support scenario.

## 14. Incremental Implementation Plan

```mermaid
flowchart LR
    P1[1. Foundation<br/>domain + exceptions] --> P2[2. Draft API<br/>create + read + edit]
    P2 --> P3[3. Workflow<br/>submit + search]
    P3 --> P4[4. Safe claim<br/>concurrency + availability]
    P4 --> P5[5. Operations<br/>Actuator + logs + tests]
    P5 --> P6[6. Delivery<br/>container + AWS]
```

| Phase | Deliverable | Gap evidence |
| --- | --- | --- |
| 1 Foundation | Domain objects, enums, collections, validation, typed exceptions, Spring DI. | Core Java and Spring Boot fundamentals. |
| 2 Draft API | Create, read, versioned edit, JPA repositories, standardized errors, Swagger. | REST, exception handling, JPA/Hibernate, transactions. |
| 3 Workflow | Submission, paginated category search, indexes, SQL/query-plan review. | Business implementation and query optimization. |
| 4 Safe claim | Concurrent claim test and availability HTTP adapter with timeout, retry, and circuit breaker. | Multithreading/concurrency, service communication, fault tolerance. |
| 5 Operations | Actuator, correlation IDs, structured logs, metrics, test evidence, troubleshooting note. | Monitoring, debugging, validation, problem solving. |
| 6 Delivery | Container, CI checks, AWS deployment, dashboard, alarm, and smoke test. | AWS, DevOps, integration, and production troubleshooting. |

Each phase ends with compiling code and focused tests. This makes commits small, explanations clear, and failures easy to isolate.

## 15. Gap-to-Project Traceability

| Development gap | Concrete evidence in this project |
| --- | --- |
| Core Java | Enums and value rules, collections/Streams in focused transformations, typed exceptions, thread-coordinated concurrency test. |
| Spring Boot | Constructor injection, bean configuration, validation, REST controllers, centralized exception handling, Actuator. |
| Microservice concepts | Clear module/service boundary, one HTTP contract, timeout, bounded retry, circuit breaker, and explicit failure response. |
| Database | JPA/Hibernate mapping, local transactions, optimistic locking, uniqueness, pagination, indexes, generated SQL and query-plan review. |
| AWS | ECR, ECS Fargate, ALB, RDS, Secrets Manager, CloudWatch, health checks, dashboard, and alarm. |
| DevOps and integrations | Repeatable build/test, container image, CI deployment path, smoke test, configuration, and rollback-ready image versions. |
| System design | Requirements, lifecycle, component reasons, API reasons, data model, sequences, trade-offs, and measurable quality goals. |
| Advanced problem solving | Concurrent-claim invariant, stale-update behavior, dependency failure tests, and correlation-based troubleshooting. |
| Hands-on coding | Small commits that implement named requirements and tests, followed by a clear explanation of the approach. |
| AI-assisted development | AI may help generate or review code, but every change is inspected, compiled, tested, and explained by the developer. |

## 16. Design Principles and Trade-offs

- **Start with the user problem.** Every class, endpoint, and AWS service must support a named requirement.
- **Keep the first architecture simple.** A modular monolith is sufficient until measurement justifies distribution.
- **Make invalid transitions difficult.** Domain methods own lifecycle changes.
- **Keep transactions short.** Never wait for an HTTP dependency while holding a database transaction.
- **Use the database for final integrity.** Java checks improve messages; constraints protect against races.
- **Retry selectively.** Retry an idempotent availability read, never the claim write itself.
- **Measure before optimizing.** Use SQL, query plans, latency percentiles, and metrics rather than assumptions.
- **Keep adapters replaceable.** Business code depends on repository and availability interfaces.
- **Prefer explainable evidence.** Each design choice has a reason, failure scenario, and verification method.

| Decision | Benefit | Trade-off and control |
| --- | --- | --- |
| Modular monolith | Fast delivery, local transactions, simple debugging. | Boundaries could erode; package rules and architecture tests protect them. |
| Relational database | Strong transactions, constraints, and useful workflow queries. | Queries require indexes and measurement; repository tests and plans provide evidence. |
| Optimistic locking | Prevents lost updates without long locks. | Users may receive conflicts; API returns a clear refresh/retry response. |
| One remote integration | Demonstrates realistic resilience without many deployments. | The stub is intentionally small; its contract and failure tests are explicit. |
| Explicit command endpoints | Business intention and rules are visible. | Adds a few paths beyond CRUD; consistent naming and Swagger make them understandable. |

## 17. Definition of Done

- The create → read/edit → submit → search → claim journey works through Swagger.
- Invalid input, missing data, stale versions, invalid states, and claim conflicts return consistent errors.
- JPA mappings, transactions, optimistic locking, uniqueness, pagination, and search indexes have tests.
- A concurrency test proves one professional wins a contested claim.
- The availability adapter demonstrates timeout, bounded retry, circuit breaker, and recovery tests.
- Health, correlation logs, metrics, and a troubleshooting example are available.
- The application builds as a container and has a documented AWS deployment path using the selected core services.
- CI or a repeatable command runs the full verification suite.
- The developer can explain why each module, entity, endpoint, resilience rule, and AWS component exists.
