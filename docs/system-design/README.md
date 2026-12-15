# Residential Lending Workflow Platform

> Status: project scope and system design baseline. No implementation is included in this phase.

## 1. Purpose

This personal demo project defines a cloud-native platform that accepts residential lending applications, validates submitted information, coordinates automated and manual reviews, records decisions, and notifies applicants. The project is intentionally designed as a realistic system-design exercise rather than a production lending product.

The scope creates hands-on opportunities in:

- Java collections, streams, exception handling, multithreading, and concurrency
- Spring Boot dependency injection, bean lifecycle, REST APIs, and centralized error handling
- Microservice boundaries, synchronous and asynchronous communication, retries, timeouts, circuit breakers, and fault isolation
- JPA/Hibernate persistence, transaction boundaries, optimistic locking, indexing, pagination, and query optimization
- Cloud deployment, security, monitoring, alerting, scaling, and production troubleshooting
- CI/CD, infrastructure as code, automated testing, and safe delivery practices
- Responsible use of AI-assisted development with human review and validation

## 2. Problem Statement

Residential lending workflows combine user-facing requests, document processing, rules, long-running reviews, sensitive data, and auditable decisions. A single synchronous application can become difficult to scale and troubleshoot when document processing or an external dependency slows down. This project explores how explicit service boundaries, event-driven processing, idempotency, resilience patterns, observability, and controlled cloud delivery address those concerns.

## 3. Goals and Success Criteria

### Goals

- Define a traceable path from business requirements to APIs, services, data, events, and operational controls.
- Support an application from draft creation through submission, review, decision, and notification.
- Separate latency-sensitive APIs from long-running document and assessment work.
- Make duplicate requests, partial failures, retries, and concurrent updates safe and observable.
- Provide a portfolio-quality design that can later be implemented incrementally.

### Success criteria for the completed demo

- A user can create, update, submit, and track an application through a documented REST API.
- Automated assessment and manual review can produce a final, auditable decision.
- Repeated submission with the same idempotency key does not create duplicate workflows.
- A simulated downstream outage demonstrates timeout, bounded retry, circuit breaker, dead-letter handling, and recovery behavior.
- Concurrent updates cannot silently overwrite newer application data.
- Dashboards, structured logs, traces, alerts, and runbooks explain a failed request end to end.
- Infrastructure and application delivery are repeatable through version-controlled automation.

## 4. Scope

![System overview showing secured entry, business capabilities, data, events, and operations](assets/system-overview.svg)

### In scope

- Applicant registration and role-based access
- Draft application management
- Applicant, income, property, and requested-loan data capture
- Document metadata upload and asynchronous validation
- Configurable eligibility and risk-rule evaluation
- Manual review queues and reviewer decisions
- Application status history and an immutable audit trail
- Applicant notifications
- Operational dashboards, alerts, health checks, and trace correlation
- Cloud architecture, CI/CD, infrastructure as code, backup, and recovery design

### Out of scope

- Real credit bureau, identity-provider, banking, title, appraisal, or payment integrations
- Legally binding underwriting or financial advice
- Real personal, financial, or identity data
- Machine-learning model training or automated decisions without explainable rules
- Production multi-region active-active deployment
- A polished end-user frontend; API documentation and a minimal test client are sufficient

### Assumptions and constraints

- All records are synthetic and generated for learning purposes.
- One cloud region and multiple availability zones are sufficient for the demo.
- The first implementation may begin as a modular monolith, preserving boundaries that can be extracted into independently deployable services.
- Relational consistency is required within a service; cross-service workflows use events and eventual consistency.
- Every state-changing public request must be authenticated, authorized, validated, and auditable.

## 5. Actors

| Actor | Responsibility |
| --- | --- |
| Applicant | Creates, submits, and tracks an application and supplies requested documents. |
| Reviewer | Investigates flagged applications, requests more information, and records a recommendation. |
| Operations administrator | Manages rules, replays failed messages, monitors health, and handles incidents. |
| Identity provider | Authenticates users and supplies identity and role claims. |
| Document scanner | Performs asynchronous file safety and format checks. |
| Notification provider | Delivers email or simulated notifications. |

## 6. Use-Case Diagram

![Visual use-case map connecting applicants, reviewers, and operators to platform capabilities](assets/use-case-map.svg)

<details>
<summary>View the diagram as editable Mermaid source</summary>

```mermaid
flowchart LR
    applicant[Applicant]
    reviewer[Reviewer]
    operator[Operations Administrator]
    identity[Identity Provider]
    scanner[Document Scanner]
    notifier[Notification Provider]

    subgraph platform[Residential Lending Workflow Platform]
        uc1((Authenticate user))
        uc2((Manage draft application))
        uc3((Upload documents))
        uc4((Submit application))
        uc5((Track status))
        uc6((Run automated assessment))
        uc7((Review flagged application))
        uc8((Record final decision))
        uc9((Send notification))
        uc10((Manage rules))
        uc11((Monitor and recover workflows))
        uc12((View audit history))
    end

    applicant --> uc1
    applicant --> uc2
    applicant --> uc3
    applicant --> uc4
    applicant --> uc5
    reviewer --> uc1
    reviewer --> uc7
    reviewer --> uc8
    reviewer --> uc12
    operator --> uc10
    operator --> uc11
    operator --> uc12
    identity --> uc1
    scanner --> uc3
    notifier --> uc9
    uc4 -. includes .-> uc6
    uc6 -. may trigger .-> uc7
    uc8 -. includes .-> uc9
```

</details>

## 7. Primary Use Cases

### UC-01 — Create and submit an application

- **Primary actor:** Applicant
- **Preconditions:** The applicant is authenticated and has no conflicting submission in progress.
- **Main flow:** Create draft; enter applicant, income, property, and loan details; attach required documents; validate; submit with an idempotency key; receive an application identifier and `SUBMITTED` status.
- **Alternate flows:** Validation errors return field-level details; a repeated idempotency key returns the original result; unsafe or invalid documents keep the application in `ACTION_REQUIRED`.
- **Postconditions:** The submitted snapshot and status transition are persisted atomically, an assessment event is recorded in the outbox, and an audit record is available.

### UC-02 — Run automated assessment

- **Primary actor:** Platform
- **Trigger:** An `ApplicationSubmitted` event is received.
- **Main flow:** Load the submitted snapshot; evaluate versioned rules; persist rule results and reason codes; route the application to automatic decision or manual review; publish the resulting event.
- **Alternate flows:** Transient failures are retried with backoff; permanent validation failures go to an exception queue; duplicate events are ignored by an idempotent consumer.
- **Postconditions:** The assessment is traceable to rule and application versions.

### UC-03 — Complete manual review

- **Primary actor:** Reviewer
- **Preconditions:** The application is assigned to the reviewer and is in `MANUAL_REVIEW`.
- **Main flow:** Claim work item; inspect application, documents, and rule explanations; add notes; request information or record a recommendation; submit the review.
- **Alternate flows:** A concurrent update produces a version conflict; an expired claim returns the item to the queue; unauthorized access is denied and audited.
- **Postconditions:** The decision workflow advances and the review action is immutable in the audit history.

### UC-04 — Recover a failed workflow

- **Primary actor:** Operations administrator
- **Preconditions:** An alert or dead-letter message identifies a failed workflow.
- **Main flow:** Locate the workflow using correlation identifiers; inspect logs, traces, metrics, and message history; correct a recoverable cause; replay the message; confirm state convergence.
- **Alternate flows:** A non-recoverable payload is quarantined; repeated failures open an incident and prevent uncontrolled replay.
- **Postconditions:** Recovery actions and outcomes are audited.

## 8. Functional Requirements

![Visual requirements landscape grouping functional and quality requirements](assets/requirements-overview.svg)

| ID | Requirement | Priority | Verification |
| --- | --- | --- | --- |
| FR-01 | The system shall authenticate users and authorize actions by applicant, reviewer, and administrator roles. | Must | Security integration tests |
| FR-02 | The system shall create and update draft applications while enforcing ownership and input validation. | Must | API and authorization tests |
| FR-03 | The system shall maintain an explicit application state machine and reject invalid transitions. | Must | State-transition tests |
| FR-04 | The system shall accept document metadata and object references without storing file bytes in the relational database. | Must | API and persistence tests |
| FR-05 | The system shall validate document type, size, checksum, malware-scan status, and application ownership. | Must | Asynchronous workflow tests |
| FR-06 | The system shall submit an application exactly once from the user's perspective by requiring an idempotency key. | Must | Duplicate-request tests |
| FR-07 | The system shall record the application snapshot and an assessment event atomically using a transactional outbox. | Must | Transaction rollback tests |
| FR-08 | The system shall evaluate versioned eligibility and risk rules and retain explainable reason codes. | Must | Rule unit and contract tests |
| FR-09 | The system shall route exceptions and configurable rule outcomes to a manual review queue. | Must | Workflow tests |
| FR-10 | The system shall allow a reviewer to claim, release, and complete a review item without double assignment. | Must | Concurrency tests |
| FR-11 | The system shall support requests for additional information and applicant resubmission. | Should | End-to-end tests |
| FR-12 | The system shall persist final decisions, decision reasons, actor, rule version, and timestamp. | Must | Persistence and audit tests |
| FR-13 | The system shall notify applicants of status changes without rolling back the business transaction if delivery fails. | Must | Failure-injection tests |
| FR-14 | The system shall expose application status and a user-safe status history. | Must | API tests |
| FR-15 | The system shall preserve an append-only audit history for state-changing and privileged operations. | Must | Audit integrity tests |
| FR-16 | The system shall reject duplicate consumed events and permit controlled replay of dead-letter messages. | Must | Messaging tests |
| FR-17 | The system shall allow administrators to activate a new rule version without modifying historic decisions. | Should | Versioning tests |
| FR-18 | The system shall expose health, readiness, metrics, and trace correlation data to operations tooling. | Must | Operational acceptance tests |

### Application lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SUBMITTED: submit
    SUBMITTED --> VALIDATING: workflow started
    VALIDATING --> ACTION_REQUIRED: missing or invalid information
    ACTION_REQUIRED --> SUBMITTED: applicant resubmits
    VALIDATING --> ASSESSING: validation passed
    ASSESSING --> MANUAL_REVIEW: rule or exception requires review
    ASSESSING --> APPROVED: eligible
    ASSESSING --> DECLINED: ineligible
    MANUAL_REVIEW --> ACTION_REQUIRED: request information
    MANUAL_REVIEW --> APPROVED: approve
    MANUAL_REVIEW --> DECLINED: decline
    APPROVED --> [*]
    DECLINED --> [*]
```

## 9. Non-Functional Requirements

The initial targets are explicit design inputs, not claims about an unimplemented system. Load and resilience testing will validate or revise them.

| ID | Quality attribute | Target |
| --- | --- | --- |
| NFR-01 | Availability | Public status and submission APIs target 99.9% monthly availability for the demo environment, excluding planned maintenance. |
| NFR-02 | API latency | At 100 requests/second sustained and 250 requests/second burst, p95 latency shall be under 300 ms for reads and under 500 ms for draft writes, excluding file transfer and asynchronous processing. |
| NFR-03 | Workflow timeliness | 95% of valid submissions shall enter assessment within 30 seconds; 99% shall enter within 2 minutes under normal load. |
| NFR-04 | Durability | Committed business records shall use managed relational storage with automated backups; object versions shall be retained for the configured demo period. |
| NFR-05 | Recovery | Target RPO is 5 minutes and target RTO is 60 minutes; restoration shall be exercised and documented. |
| NFR-06 | Consistency | Writes within a service use ACID transactions. Cross-service state is eventually consistent, with convergence targeted within 2 minutes under normal operation. |
| NFR-07 | Resilience | Remote calls require explicit timeouts. Only transient, idempotent operations may use bounded exponential backoff with jitter; repeated failures open a circuit breaker. |
| NFR-08 | Data integrity | Public write APIs and event consumers shall be idempotent. Concurrent edits shall use optimistic version checks and return a conflict instead of losing updates. |
| NFR-09 | Scalability | Stateless API and worker processes shall scale independently; queue depth, oldest-message age, CPU, and latency shall inform scaling. |
| NFR-10 | Security | TLS in transit, encryption at rest, least-privilege access, secret rotation, role-based authorization, input validation, dependency scanning, and private data stores are required. |
| NFR-11 | Privacy | Production personal data is prohibited. Logs and traces shall redact tokens, documents, and sensitive financial fields. |
| NFR-12 | Auditability | All state transitions and privileged actions shall include actor, UTC timestamp, correlation ID, previous state, new state, and reason. Audit events are append-only. |
| NFR-13 | Observability | Every request and event shall carry correlation and trace identifiers. Logs are structured; metrics cover RED signals, JVM, database pools, queues, and business workflow outcomes. |
| NFR-14 | Maintainability | Service boundaries, API/event contracts, architecture decisions, database migrations, automated tests, and runbooks shall be version controlled. |
| NFR-15 | Delivery | Every change shall pass compile, unit, integration, contract, security, and infrastructure validation before promotion; rollback must be documented and testable. |
| NFR-16 | Cost control | The demo shall use budgets, resource tags, retention limits, autoscaling bounds, and environment shutdown policies where practical. |
| NFR-17 | Accessibility | Any future user interface should target WCAG 2.2 AA and support keyboard operation and meaningful error messages. |

## 10. Logical Architecture

The system overview above is the primary presentation diagram. The editable Mermaid model below preserves the component relationships for future architecture changes.

<details>
<summary>View the logical architecture as editable Mermaid source</summary>

```mermaid
flowchart TB
    user[Applicant / Reviewer / Administrator]
    dns[DNS and CDN]
    waf[Web Application Firewall]
    gateway[API Gateway / Load Balancer]
    idp[Managed Identity]

    subgraph compute[Private Application Network]
        app[Application Service]
        docs[Document Service]
        assess[Assessment Worker]
        review[Review Service]
        notify[Notification Worker]
    end

    queue[(Event Queues + Dead-Letter Queues)]
    db[(Managed PostgreSQL)]
    objects[(Encrypted Object Storage)]
    cache[(Optional Distributed Cache)]
    observe[Logs / Metrics / Traces / Alerts]

    user --> dns --> waf --> gateway
    gateway --> app
    gateway --> review
    idp -. tokens .-> gateway
    app --> db
    app --> queue
    docs --> objects
    docs --> db
    queue --> assess
    assess --> db
    assess --> queue
    queue --> notify
    review --> db
    review --> queue
    app -. hot reads .-> cache
    app & docs & assess & review & notify --> observe
```

</details>

### Initial deployable boundaries

| Component | Responsibility | Communication and data ownership |
| --- | --- | --- |
| Application service | Drafts, submission, lifecycle, status, idempotency | REST; owns application and outbox tables |
| Document service | Upload authorization, metadata, validation workflow | REST/events; owns document metadata, object storage references |
| Assessment worker | Versioned rule evaluation and explainable results | Events; owns assessments and rule-result records |
| Review service | Work queues, assignment, notes, recommendations | REST/events; owns review records |
| Notification worker | Templates, delivery attempts, delivery status | Events; owns notification attempts |

For the first implementation, these boundaries may live in one codebase and one database instance with separate schemas. Modules must not read another module's tables directly. Extraction into independent services is justified only after measurements or change cadence demonstrate a need.

## 11. Key Data Model

```mermaid
erDiagram
    USER ||--o{ APPLICATION : owns
    APPLICATION ||--o{ DOCUMENT : contains
    APPLICATION ||--o{ APPLICATION_VERSION : snapshots
    APPLICATION ||--o{ STATUS_HISTORY : records
    APPLICATION ||--o{ ASSESSMENT : receives
    ASSESSMENT ||--o{ RULE_RESULT : contains
    APPLICATION ||--o{ REVIEW : requires
    APPLICATION ||--o{ DECISION : produces
    APPLICATION ||--o{ AUDIT_EVENT : generates
    APPLICATION ||--o{ OUTBOX_EVENT : publishes
    APPLICATION {
        uuid id PK
        uuid applicant_id FK
        string status
        integer version
        timestamp created_at
        timestamp updated_at
    }
    ASSESSMENT {
        uuid id PK
        uuid application_id FK
        string rule_set_version
        string outcome
    }
    REVIEW {
        uuid id PK
        uuid application_id FK
        uuid assignee_id FK
        string status
        integer version
    }
    OUTBOX_EVENT {
        uuid event_id PK
        uuid aggregate_id
        string event_type
        json payload
        timestamp published_at
    }
```

### Persistence and query design

- Use database migrations and never rely on automatic schema mutation outside local development.
- Use `@Version`-style optimistic locking for applicant and reviewer concurrency conflicts.
- Keep transactions short; do not perform remote calls while holding database locks.
- Index application owner/status/update time, review status/assignee/created time, outbox publication state, and event-deduplication keys.
- Use projections and pagination for queues and histories; avoid unbounded entity graphs and N+1 queries.
- Measure query plans before adding indexes; track slow-query rate and connection-pool saturation.

## 12. API and Event Outline

### REST resources

| Method and path | Purpose | Notes |
| --- | --- | --- |
| `POST /v1/applications` | Create a draft | Authenticated applicant |
| `GET /v1/applications/{id}` | Read application | Owner or authorized reviewer |
| `PATCH /v1/applications/{id}` | Update a draft | Requires version/ETag |
| `POST /v1/applications/{id}/documents` | Register an upload | Returns a time-limited upload instruction |
| `POST /v1/applications/{id}/submissions` | Submit application | Requires `Idempotency-Key` |
| `GET /v1/applications/{id}/status` | Read current and safe history | Eventual workflow progress |
| `GET /v1/reviews` | Query review queue | Paginated and role restricted |
| `POST /v1/reviews/{id}/claims` | Claim work | Atomic assignment |
| `POST /v1/reviews/{id}/recommendations` | Complete review | Requires version/ETag |
| `GET /v1/operations/workflows/{correlationId}` | Inspect workflow | Administrator only |

Errors use a consistent problem-details representation with a stable code, user-safe message, field violations, timestamp, correlation ID, and trace ID. Internal stack traces are never returned.

### Domain events

- `ApplicationSubmitted`
- `DocumentValidated` / `DocumentRejected`
- `AssessmentCompleted` / `AssessmentFailed`
- `ManualReviewRequested`
- `AdditionalInformationRequested`
- `DecisionRecorded`
- `NotificationRequested` / `NotificationDeliveryFailed`

Events include an event ID, aggregate ID, aggregate version, event type, schema version, UTC timestamp, correlation ID, causation ID, and minimal payload. Consumers store processed event IDs to make redelivery safe.

## 13. Critical Submission Sequence

```mermaid
sequenceDiagram
    actor Applicant
    participant API as Application API
    participant DB as Relational Database
    participant Relay as Outbox Relay
    participant Queue as Event Queue
    participant Worker as Assessment Worker

    Applicant->>API: POST submission + idempotency key
    API->>DB: Begin transaction
    API->>DB: Validate state and lock/version
    API->>DB: Save submitted snapshot
    API->>DB: Insert ApplicationSubmitted outbox event
    API->>DB: Commit transaction
    API-->>Applicant: 202 Accepted + application ID
    Relay->>DB: Read unpublished outbox events
    Relay->>Queue: Publish event
    Queue-->>Worker: Deliver event (at least once)
    Worker->>DB: Check processed event ID
    Worker->>DB: Save assessment and next event
    Worker-->>Queue: Acknowledge
```

## 14. Resilience and Concurrency Strategy

- **Timeouts:** Every network and database operation has a deadline derived from the caller's budget.
- **Retries:** Retry only transient failures and idempotent operations; use a small attempt limit, exponential backoff, and jitter.
- **Circuit breakers:** Protect synchronous dependencies and expose breaker state as metrics. Open breakers fail fast or degrade safely.
- **Bulkheads:** Separate API, document, assessment, and notification thread/connection pools so one slow workload cannot exhaust all capacity.
- **Queues:** Buffer long-running work, set visibility timeouts deliberately, monitor age/depth, and route poison messages to a dead-letter queue.
- **Idempotency:** Persist public idempotency keys and consumer event IDs with uniqueness constraints.
- **Concurrency:** Prefer immutable snapshots and optimistic locks. Use a short atomic update for reviewer claims.
- **Transactions:** Use local ACID transactions and an outbox. Do not attempt a distributed database transaction.
- **Compensation:** Model long-running workflow corrections as explicit state transitions; never delete history to simulate rollback.
- **Graceful degradation:** Status reads remain available if notifications or document scanning are degraded; submission reports pending work rather than waiting synchronously.

## 15. Security and Privacy Design

- Use short-lived tokens from a managed identity service and enforce authorization both at API and domain layers.
- Place application processes and data stores in private networks; expose only the edge endpoint.
- Encrypt databases, backups, object storage, queues, and logs with managed keys.
- Store secrets in a managed secret store and rotate them; never commit credentials or embed them in images.
- Use signed, time-limited object upload and download access; validate content independently of file extensions.
- Apply web filtering, request-size limits, rate limits, schema validation, dependency scanning, image scanning, and audit alerts.
- Classify fields and redact sensitive values from exceptions, logs, traces, metrics, and event payloads.
- Use synthetic records only, with documented retention and automated cleanup for the demo environment.

## 16. Cloud Deployment Scope

The target design uses managed building blocks for DNS, edge filtering, identity, container execution, queues, relational storage, object storage, secrets, encryption keys, monitoring, and audit logs. Exact services are implementation decisions and will be captured in architecture decision records.

### Environment and delivery model

- Separate local, development, and test configuration; a production-like environment is optional and short-lived.
- Provision network, security, compute, data, monitoring, and budgets through infrastructure as code.
- Build once, publish an immutable artifact, and promote the same artifact between environments.
- Use rolling or blue/green delivery with health checks, migration compatibility, smoke tests, and documented rollback.
- Prevent direct manual resource changes except controlled incident response; detect configuration drift.

## 17. Observability and Troubleshooting

### Required telemetry

- **Logs:** JSON structure, UTC timestamps, severity, service, environment, request/event ID, correlation ID, trace ID, safe error code, and duration.
- **Metrics:** Request rate/errors/duration, JVM and thread pools, connection pools, query latency, queue depth/age, dead-letter count, retry count, circuit state, workflow transitions, and decision outcomes.
- **Traces:** Edge-to-service spans plus asynchronous producer/consumer links with database and remote-call timing.
- **Alerts:** SLO burn, elevated error/latency, queue-age growth, dead-letter messages, failed outbox relay, database saturation, backup failure, and unusual authorization failures.

### Initial runbooks

- API latency or error-rate increase
- Database connection-pool exhaustion or slow query
- Queue backlog and stuck workflow
- Dead-letter message investigation and controlled replay
- Circuit breaker open for a dependency
- Failed deployment rollback
- Backup restoration and recovery verification

## 18. Testing and Quality Strategy

- Unit tests for rules, state transitions, collections/streams, exception mapping, and pure domain logic
- Concurrency tests for optimistic updates, idempotent submission, reviewer claims, and duplicate event delivery
- Repository tests for mappings, constraints, migrations, indexes, pagination, and generated query behavior
- API, schema, and consumer-driven contract tests
- Integration tests with real disposable database and queue-compatible dependencies
- End-to-end tests for happy path, additional information, decline, manual review, and recovery
- Load tests against NFR latency and throughput targets
- Failure-injection tests for timeouts, partial writes, duplicate messages, unavailable dependencies, and worker termination
- Security tests for object ownership, broken authorization, unsafe uploads, dependency vulnerabilities, and secret leakage
- Restore, rollback, and operational game-day exercises

AI assistance may accelerate drafts, tests, and debugging, but generated changes require human review, source verification, compilation, automated tests, and an explanation of why the solution is correct.

## 19. Incremental Delivery Roadmap

![Visual combining the application lifecycle with the seven-phase delivery roadmap](assets/lifecycle-roadmap.svg)

| Phase | Outcome | Primary learning focus |
| --- | --- | --- |
| 0 — Scope and architecture | Requirements, diagrams, risks, references, and backlog | System design and requirement reasoning |
| 1 — Domain foundation | Modular Spring Boot application, state machine, validation, exception handling | Core Java and Spring lifecycle |
| 2 — Persistence and APIs | Application REST APIs, JPA mappings, migrations, transactions, pagination | JPA/Hibernate and query behavior |
| 3 — Async workflow | Outbox, queues, document/assessment workers, idempotent consumers | Service communication and concurrency |
| 4 — Resilience | Timeouts, retries, circuit breakers, dead-letter recovery, fault tests | Distributed-system failure handling |
| 5 — Cloud and delivery | Infrastructure as code, containers, CI/CD, identity, managed data services | Cloud services and DevOps |
| 6 — Operations | Metrics, logs, traces, dashboards, alerts, runbooks, load and recovery tests | Troubleshooting and production readiness |

## 20. Gap-to-Scope Traceability

| Development area | Planned evidence in this project |
| --- | --- |
| Core Java | Rule collections and streams, typed exceptions, bounded executors, race-condition and idempotency tests |
| Spring Boot | Constructor injection, explicit bean configuration, REST validation, lifecycle-aware workers, global problem handling |
| Microservices | Bounded contexts, REST/events, outbox, idempotent consumers, retry/backoff, timeout, breaker, bulkhead, dead-letter recovery |
| Database | JPA mappings, migrations, ACID boundaries, optimistic locking, indexes, pagination, query-plan analysis |
| Cloud | Private networking, managed containers, relational database, object storage, messaging, identity, secrets, encryption, monitoring |
| DevOps | Infrastructure as code, immutable builds, automated checks, safe deployments, rollback, drift and cost controls |
| Problem solving | ADRs, measurable NFRs, trade-off records, failure injection, runbooks, and incident reconstruction |
| AI-assisted development | Prompt/change log, human review checklist, cited sources, generated-code tests, and explanation of accepted changes |

## 21. Risks and Trade-offs

| Risk or trade-off | Response |
| --- | --- |
| Too many services create operational overhead | Start as a modular monolith and extract only when evidence supports it. |
| Eventual consistency surprises users | Expose explicit pending states and workflow timestamps; reconcile stalled workflows. |
| Retry storms amplify outages | Bound attempts, add jitter, honor budgets, use circuit breakers, and monitor retry volume. |
| Duplicate delivery corrupts state | Use unique event IDs, idempotent handlers, version checks, and transactional persistence. |
| Sensitive values leak through telemetry | Use synthetic data, field classification, redaction tests, and restricted log access. |
| Rules become opaque or historically unstable | Version rule sets and retain inputs, outputs, and reason codes for every assessment. |
| Demo cloud cost grows unexpectedly | Apply budgets, tags, retention limits, scaling caps, and teardown automation. |

## 22. Open Design Decisions

- ADR-001: modular monolith deployment versus early service extraction
- ADR-002: container orchestration choice and local development parity
- ADR-003: queue topology, ordering requirements, and retry/dead-letter policy
- ADR-004: rule representation and safe rule-version activation
- ADR-005: identity model and local test authentication
- ADR-006: workflow orchestration versus event choreography
- ADR-007: observability stack and trace propagation across events

## 23. Definition of Done for This Scope Phase

- Functional and non-functional requirements are identifiable and testable.
- Actors, primary use cases, lifecycle, logical architecture, data model, and critical sequence are diagrammed.
- Service boundaries, APIs, events, consistency, resilience, security, delivery, and operations are explicitly scoped.
- Skill-development gaps map to future project evidence.
- Assumptions, exclusions, risks, open decisions, roadmap, and dated sources are recorded.
- No production implementation or real personal data is included.

