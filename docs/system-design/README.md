# Home Service Request Platform

> A presentation-ready system-design walkthrough for a realistic personal project. This phase defines what to build and why; it does not implement the system.

## 1. How the Design Was Started

The design follows the same order used for a new real-world service:

![Design process from problem discovery to incremental delivery](assets/design-process.svg)

1. **Understand the problem and actors.** Define who has the problem and what successful completion means before choosing technology.
2. **Write functional requirements.** Describe observable behavior without deciding classes, endpoints, or cloud services too early.
3. **Write measured non-functional requirements.** State expected latency, availability, recovery, security, and scale so design decisions have a reason.
4. **Model use cases and lifecycle.** Make valid and invalid business transitions visible.
5. **Choose the simplest suitable architecture.** Start with a modular monolith and preserve module ownership.
6. **Identify possible extraction boundaries.** Record where independent scaling or deployment may later justify a microservice.
7. **Design data and APIs.** Give every important record and endpoint a business reason.
8. **Draw critical sequences.** Explain where transactions end and asynchronous work begins.
9. **Design for failure.** Decide what happens on retries, timeouts, duplicate messages, and dependency outages.
10. **Design deployment and observability.** Make the system operable instead of treating cloud deployment as an afterthought.
11. **Plan incremental implementation.** Deliver learning evidence in small, testable phases.

### What was deliberately avoided

- Starting with many microservices only because the project needs to demonstrate microservice knowledge
- Using cloud products before defining the business and quality requirements they solve
- Creating CRUD endpoints that expose database tables directly
- Making every operation synchronous
- Adding advanced patterns without a concrete failure or consistency problem
- Using real customer, address, payment, or identity data

## 2. Problem Statement and Actors

People often need a simple way to request home maintenance, attach useful evidence, agree on a time, and see what happens next. Service professionals need a clear queue of suitable jobs without double assignment. Operations needs enough history and telemetry to resolve disputes and recover failed processing.

| Actor | Real-life goal | Why the actor matters to the design |
| --- | --- | --- |
| Customer | Request and track a repair without repeated phone calls. | Owns requests and attachments; authorization must prevent access to another customer's data. |
| Service professional | Find suitable work, claim it once, schedule it, and update progress. | Creates concurrency and scheduling problems that require atomic operations and optimistic locking. |
| Operations administrator | Investigate exceptions and safely recover stuck work. | Requires audit history, correlation identifiers, metrics, and controlled message replay. |
| Identity service | Authenticate users and provide role claims. | Keeps password and token concerns outside business modules. |
| File scanner | Validate uploaded images or files asynchronously. | Demonstrates slow or unavailable dependencies without blocking request creation. |
| Notification provider | Deliver status messages. | Demonstrates a non-critical downstream dependency that must not roll back core business data. |

## 3. Scope

### In scope

- Customer and professional roles
- Repair request creation and editing
- Category, description, approximate location, preferred times, and photo metadata
- Request submission with duplicate protection
- Professional discovery and atomic claim
- Appointment proposal, acceptance, rescheduling, and cancellation
- Work start and completion with notes
- Status history, audit records, and notifications
- Failed-message handling, operational search, and controlled replay
- Cloud deployment, monitoring, alerting, CI/CD, backup, and recovery design

### Out of scope

- Real payments, invoicing, insurance, identity verification, maps, or route optimization
- Legally binding service contracts
- Real personal information or actual home addresses
- Automatic pricing or machine-learning matching
- A production marketplace with ratings, disputes, and tax handling
- A polished frontend; REST documentation and a small test client are sufficient

### Core assumptions

- The demo uses synthetic users, locations, photos, and job descriptions.
- One region with multiple availability zones is enough for the target architecture.
- The first release is a modular monolith with one relational database instance and module-owned schemas.
- Cross-module events are initially handled inside the application, while preserving contracts that could later use a broker.
- Technology is introduced only when a requirement or failure scenario justifies it.

## 4. Use Cases and Lifecycle

![Actor and use-case map for the home service platform](assets/use-case-map.svg)

### UC-01 Create and submit a service request

- **Actor:** Customer
- **Example:** A customer reports a leaking kitchen tap, selects plumbing, adds two photos, and proposes weekday evening availability.
- **Main flow:** Create draft → add details → attach photo references → validate → submit with an idempotency key → receive a request ID and `OPEN` status.
- **Alternative:** Missing category or description returns field errors. Repeating the same idempotency key returns the original request instead of creating another job.
- **Why it matters technically:** It covers REST validation, exception mapping, local transactions, object storage, and idempotent writes.

### UC-02 Claim a request

- **Actor:** Service professional
- **Example:** Two plumbers see the same open request. Only the first successful claim owns it; the second receives a conflict response.
- **Main flow:** Search open work → view safe request details → claim → persist professional and `ASSIGNED` status atomically.
- **Alternative:** A stale screen tries to claim an already assigned request and receives `409 Conflict` with the latest state.
- **Why it matters technically:** It provides a natural concurrency exercise using an atomic conditional update or optimistic locking.

### UC-03 Schedule and complete work

- **Actors:** Customer and service professional
- **Example:** The professional proposes Tuesday at 18:00, the customer accepts, the professional starts the visit, then records completion notes.
- **Main flow:** Propose time → customer accepts → mark in progress → complete → notify participants.
- **Alternative:** The customer requests another time; a completion attempt before work starts is rejected as an invalid transition.
- **Why it matters technically:** It demonstrates state machines, authorization, version conflicts, notifications, and auditability.

### UC-04 Recover a stuck workflow

- **Actor:** Operations administrator
- **Example:** A completed job was saved, but the notification provider was unavailable and the message reached a dead-letter queue.
- **Main flow:** Search by correlation ID → inspect state, logs, trace, and delivery attempts → verify the cause → replay once → confirm delivery.
- **Alternative:** Invalid data is quarantined instead of repeatedly replayed.
- **Why it matters technically:** It demonstrates production troubleshooting, observability, retry limits, dead-letter handling, and safe operational tooling.

### Lifecycle

![Service request lifecycle and delivery roadmap](assets/lifecycle-roadmap.svg)

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> OPEN: submit
    OPEN --> ASSIGNED: professional claims
    ASSIGNED --> SCHEDULED: customer accepts time
    SCHEDULED --> IN_PROGRESS: professional starts work
    IN_PROGRESS --> COMPLETED: professional completes work
    DRAFT --> CANCELLED: customer cancels
    OPEN --> CANCELLED: customer cancels
    ASSIGNED --> OPEN: professional releases
    ASSIGNED --> CANCELLED: customer cancels
    SCHEDULED --> CANCELLED: cancellation policy allows
    COMPLETED --> [*]
    CANCELLED --> [*]
```

**Why use an explicit lifecycle?** Without one, controller methods can update status strings in inconsistent ways. A lifecycle makes business rules testable: a request cannot move from `OPEN` directly to `COMPLETED`, and a completed request cannot be claimed again.

## 5. Functional Requirements With Real-Life Examples

![Functional and quality requirement groups](assets/requirements-overview.svg)

Each requirement describes user-visible behavior. The verification column says how the future implementation proves the requirement, not merely which test library will be used.

| ID | Requirement and real-life example | Why it exists | Verification and technical example |
| --- | --- | --- | --- |
| FR-01 | Authenticate users and authorize customer, professional, and administrator actions. A professional must not edit a customer's request details. | Authentication identifies a user; authorization still has to protect each business action and resource. | Security integration tests call the same endpoint with no token, the wrong role, a different owner, and the correct owner; expect `401`, `403`, or success as appropriate. |
| FR-02 | Create and edit a draft repair request with category, description, approximate location, and preferred time windows. | Drafts prevent users from losing incomplete work and separate editing from publishing. | API tests submit valid and invalid JSON; repository tests confirm a valid draft is stored while validation failures make no database change. |
| FR-03 | Register photo or document metadata using time-limited object-storage access. | Large files should not consume application memory or be stored as relational database blobs. | Integration tests request an upload instruction, verify ownership and expiry, then confirm only metadata and an object key are stored. |
| FR-04 | Submit a request once from the user's perspective even if the client retries. | Mobile networks and timeouts can cause a user to press submit again. Duplicate jobs would confuse professionals and customers. | Send two concurrent submissions with one idempotency key; both return the same request ID and only one outbox event exists. |
| FR-05 | Validate every status transition through one domain policy. | Scattered status updates produce impossible states and hard-to-debug behavior. | Parameterized unit tests cover every allowed and rejected transition, including `OPEN → COMPLETED` rejection. |
| FR-06 | List open requests using category, broad service area, availability, and pagination. | Professionals need relevant work without loading every row or revealing exact customer details too early. | Repository tests verify filters, stable sorting, page boundaries, and projections; query tests check no N+1 entity loading. |
| FR-07 | Allow exactly one professional to claim an open request. | Two users can act on the same screen simultaneously. The system must choose one winner without double assignment. | A concurrency test releases multiple threads against one request and verifies one success, remaining conflicts, one assignee, and one history event. |
| FR-08 | Allow an assigned professional to release a request before work begins. | Real schedules change; a job must safely return to the open queue. | State and authorization tests verify only the assignee can release and that scheduled/in-progress work cannot be silently released. |
| FR-09 | Support appointment proposal, acceptance, rejection, and rescheduling. | Scheduling requires agreement rather than allowing one party to overwrite the other's time. | API and optimistic-lock tests simulate both parties updating an old version; one update succeeds and the stale update receives `409 Conflict`. |
| FR-10 | Allow the assigned professional to mark work in progress and completed with notes. | Progress gives customers visibility and completion creates a clear terminal business outcome. | End-to-end tests exercise the valid path and verify invalid actors, missing notes, or invalid states are rejected. |
| FR-11 | Allow customers to cancel according to lifecycle rules. | A real service must handle changed plans while protecting already-started work. | State tests cover cancellation from draft, open, assigned, scheduled, in-progress, and completed states with expected outcomes. |
| FR-12 | Record append-only status and audit history with actor, time, reason, correlation ID, and before/after state. | Support staff must explain what happened without relying on mutable application rows or raw logs. | Integration tests perform several actions and verify ordered history entries; application code exposes no update/delete operation for audit records. |
| FR-13 | Publish business events atomically with state changes through an outbox. | Saving a request and sending a message are two writes; one must not succeed while the other is silently lost. | Transaction tests force a failure before commit and verify neither state nor event remains; successful commit creates both exactly once locally. |
| FR-14 | Process events idempotently and tolerate broker redelivery. | Most practical message systems deliver at least once, so duplicate delivery is normal rather than exceptional. | Deliver the same event ID repeatedly; verify one business effect, one processed-event record, and safe acknowledgements. |
| FR-15 | Send notifications after important status changes without rolling back the business action when delivery fails. | A completed repair must remain completed even when email or push delivery is unavailable. | Failure-injection tests make the provider timeout; status remains committed, retries are bounded, and the failed notification reaches the dead-letter path. |
| FR-16 | Expose safe application health and workflow telemetry. | Operations needs early warning of slow APIs, queue buildup, or database exhaustion. | Operational acceptance tests check liveness, readiness, metrics, trace propagation, and alerts using simulated dependency failures. |
| FR-17 | Allow administrators to inspect a workflow and replay eligible failed messages. | Automatic retries cannot solve malformed data or long outages; recovery needs a controlled human path. | Authorization tests restrict the endpoint; replay tests require a reason, preserve the payload, prevent duplicate effects, and create an audit record. |
| FR-18 | Protect exact location and contact details until business rules permit access. | Open request discovery should not leak sensitive customer data to every professional. | Serialization and authorization tests compare public/open, assigned, owner, and administrator views and assert sensitive fields are absent. |

## 6. Measured Non-Functional Requirements

These targets are deliberately moderate. They are design inputs for a portfolio demo, not claims that an unimplemented system already achieves production scale.

| ID | Target | Why this level | How it will be verified |
| --- | --- | --- | --- |
| NFR-01 Availability | Core create, claim, schedule, and status APIs target 99.9% monthly availability in the production-like environment. | High enough to require resilience thinking without pretending the demo needs a costly multi-region design. | Synthetic checks and service-level indicator dashboards calculate successful eligible requests over time. |
| NFR-02 Read latency | At 50 requests/second, p95 request-list and status latency is below 300 ms. | A user-facing list should feel responsive, while 50 RPS is a realistic demo load. | Load tests warm the system, run a fixed dataset and request mix, and report p50/p95/p99 rather than only averages. |
| NFR-03 Write latency | At 25 writes/second, p95 draft and scheduling writes are below 500 ms, excluding upload and notification delivery. | File and notification work are intentionally outside the synchronous response budget. | Load tests separate API latency from asynchronous completion and measure database pool saturation. |
| NFR-04 Workflow timeliness | 95% of committed events begin processing within 30 seconds under normal load. | Users need timely notifications, but the core action does not need to wait synchronously. | Tests record outbox creation and consumer start times; dashboards alert on oldest-message age. |
| NFR-05 Recovery | RPO is 5 minutes and RTO is 60 minutes for the production-like environment. | Managed backups support practical learning targets without multi-region active-active cost. | Restore into a clean environment and record actual data-loss window and restoration time. |
| NFR-06 Integrity | Public writes and event consumers are idempotent; stale updates never silently overwrite newer data. | Retry and concurrency are expected in the real workflow. | Duplicate-request, duplicate-event, and optimistic-lock tests verify stable results and `409 Conflict`. |
| NFR-07 Resilience | Every remote call has a timeout; only transient idempotent calls receive bounded retry with backoff and jitter. | Unbounded waiting and retry storms can exhaust all threads during an outage. | Failure tests inject latency/errors and verify timeout budgets, retry counts, circuit state, and recovery. |
| NFR-08 Security | TLS, encryption at rest, least privilege, secret management, ownership checks, rate limits, and redaction are required. | Even synthetic systems should demonstrate correct security boundaries. | Security tests, dependency/image scanning, configuration checks, and log-redaction tests run in CI. |
| NFR-09 Observability | Every request and event carries correlation and trace IDs; APIs, JVM, database, queues, and transitions expose metrics. | An asynchronous failure cannot be reconstructed from controller logs alone. | Follow one correlation ID through request, transaction, event, consumer, and provider spans. |
| NFR-10 Maintainability | Modules expose contracts and do not read another module's tables or internal packages directly. | Strong boundaries preserve the option to extract services later. | Architecture tests fail on forbidden package dependencies; schema access is reviewed in migrations. |
| NFR-11 Delivery | Each change passes compile, unit, integration, architecture, security, and infrastructure checks before promotion. | Repeatable evidence is safer than a manual deployment. | CI stores results, artifact identity, migration validation, smoke tests, and rollback outcome. |
| NFR-12 Cost control | Demo resources use tags, budgets, retention limits, scaling bounds, and automatic shutdown where practical. | A learning environment should not create uncontrolled cloud cost. | Infrastructure policy tests and a budget alert verify controls before deployment. |

## 7. Architecture Decision: Modular Monolith First

### Is this a microservice project?

**Initially, no.** It is a modular monolith designed with service-ready boundaries.

That decision is intentional:

- One developer can build, test, debug, and deploy it without operating five distributed applications.
- One local transaction can protect request state and the outbox.
- Local development remains fast and inexpensive.
- Clear module APIs still teach separation of concerns, dependency direction, and bounded contexts.
- Events, idempotency, timeouts, and fault tests can be implemented before physical service extraction.

The project still covers microservice concepts because it models contracts, asynchronous events, independent ownership, resilience, and extraction criteria. It avoids claiming that physical distribution is automatically better.

### When would a module become a microservice?

Extract only when evidence shows at least one of these conditions:

- **Independent scaling:** image scanning needs far more compute than request APIs.
- **Independent release:** notification changes frequently and should deploy without the core application.
- **Fault isolation:** provider failures or heavy work threaten the main request path.
- **Clear ownership:** a separate team owns a capability and contract.
- **Different runtime needs:** a worker requires a distinct scaling or security model.

Do not extract when the only reason is “microservices are modern.” Every extraction adds network failure, deployment, tracing, versioning, security, and eventual-consistency costs.

## 8. Logical Architecture and Component Reasons

![Logical architecture with module responsibilities and infrastructure](assets/system-overview.svg)

### Why this shape?

The edge protects and authenticates traffic before it reaches business code. The application contains cohesive business modules. Slow or failure-prone work crosses an event boundary. Relational data protects transactional workflow state; object storage holds large files. Shared telemetry observes every path.

| Component | Responsibility | Why it is separate | Why it is not a microservice yet |
| --- | --- | --- | --- |
| Request module | Drafts, submission, ownership, lifecycle, status, outbox | It owns the central aggregate and business invariants. Mixing notification or scanning into it would make the critical path fragile. | It benefits from the same transaction and deployment as scheduling during early development. |
| Assignment module | Professional search and atomic claim/release | Claiming has distinct authorization, query, and concurrency rules. | Load is initially small and the data relationship with requests is strong. |
| Scheduling module | Proposals, acceptance, rescheduling, cancellation rules | Scheduling has its own lifecycle and version conflicts; keeping it explicit prevents status logic from spreading. | A local module call is simpler until independent scaling or ownership exists. |
| Attachment module | Upload instructions, metadata, scan status, safe access | Large files and scanning have different storage and failure behavior from JSON requests. | Metadata coordination remains local while file scanning can run as a worker. |
| Notification module | Templates, delivery requests, attempts, provider adapter | Delivery is non-critical and failure-prone; it must not roll back request state. | It begins as an async internal module with a replaceable provider port. |
| Operations module | Workflow search, replay authorization, incident evidence | Privileged recovery needs stricter authorization and complete audit records. | It is small and shares operational data; separation is logical and security-focused first. |
| Outbox relay/worker | Publish committed events and run asynchronous handlers | It bridges ACID state changes to at-least-once processing without unsafe dual writes. | It may run as a separate process from the same codebase before becoming a service. |

### Dependency direction

```mermaid
flowchart LR
    api[REST adapters] --> application[Application use cases]
    worker[Event adapters] --> application
    application --> domain[Domain model and policies]
    application --> ports[Repository and provider ports]
    database[Database adapters] --> ports
    storage[Object storage adapter] --> ports
    notification[Notification adapter] --> ports
```

Business rules do not depend directly on HTTP, a database driver, or a provider SDK. This makes rules fast to test and allows infrastructure adapters to change without rewriting the domain.

## 9. Key Data Model and Why Each Entity Exists

![Entity relationship diagram for requests, assignments, appointments, attachments, events, and audit history](assets/data-model.svg)

The earlier document had an editable ER block but no immediately rendered visual in some IDE views. This version includes a repository-native SVG above, so the model remains visible even when Mermaid rendering is unavailable.

| Entity | Important fields | Why it exists separately |
| --- | --- | --- |
| `User` | ID, role, display name, active status | Holds local profile and role references; authentication credentials remain outside the business database. |
| `ServiceRequest` | customer ID, category, description, area, status, version, timestamps | The aggregate root controls lifecycle and ownership. The version prevents lost updates. |
| `Attachment` | request ID, object key, media type, checksum, scan status | File bytes belong in object storage, while searchable ownership and validation state belong in relational data. |
| `Assignment` | request ID, professional ID, claimed/released times, status | Preserves assignment history instead of overwriting one assignee field. A uniqueness rule allows one active assignment. |
| `Appointment` | request ID, proposed by, start/end, status, version | Scheduling changes need their own agreement state and concurrency protection. |
| `StatusHistory` | request ID, from/to states, actor, reason, timestamp | Provides a safe timeline and operational explanation independent of mutable current state. |
| `AuditEvent` | actor, action, resource, correlation ID, before/after summary | Records privileged and security-relevant activity; it is append-only and broader than status history. |
| `OutboxEvent` | event ID, aggregate ID/version, type, payload, publish state | Makes state and event creation atomic, avoiding a lost-message dual-write problem. |
| `ProcessedEvent` | consumer, event ID, processed time | Makes at-least-once event redelivery safe. |
| `NotificationAttempt` | event ID, channel, provider reference, attempt, result | Separates business success from delivery success and supports troubleshooting history. |

### Data rules that matter

- `ServiceRequest.version` and `Appointment.version` use optimistic locking.
- Only one active `Assignment` may exist per request; enforce this in the database and domain code.
- Exact location is not returned in open-request projections.
- Audit and status histories are append-only.
- Outbox and business state are written in one local transaction.
- List endpoints use projections, stable sorting, and bounded pagination.
- Indexes begin with measured access paths: customer/status/update time, open category/area/creation time, active assignment, appointment time, and unpublished outbox state.
- Remote calls never occur while holding a database transaction or row lock.

## 10. API Design and Why These Endpoints Exist

![API and event flow from user action through transaction, outbox, worker, and notification](assets/api-event-flow.svg)

The API is organized around business actions and resources, not database tables. A path should tell a reviewer what the user is trying to do.

| Method and path | Real-world action | Why this endpoint shape | Important behavior and test example |
| --- | --- | --- | --- |
| `POST /v1/service-requests` | Start a draft repair request. | Collection `POST` creates a new resource and lets the server assign its ID. | Validate ownership; return `201` with `Location`. A test verifies a customer can create but a professional cannot impersonate one. |
| `GET /v1/service-requests/{id}` | View one request. | The request is a stable addressable resource. Representation varies by authorization. | Owner sees full details; an unassigned professional sees a redacted view. |
| `PATCH /v1/service-requests/{id}` | Edit part of a draft. | Partial update matches a form where users save one section at a time. | Require version/ETag and reject edits after submission. A stale version returns `409`. |
| `POST /v1/service-requests/{id}/attachments` | Ask for a safe upload instruction. | Attachment is a child resource; the API registers metadata rather than proxying large bytes. | Test expiry, media type, size, checksum, and owner access. |
| `POST /v1/service-requests/{id}/submission` | Submit the draft. | Submission is a business command with validation and side effects, not a generic status patch. | Require `Idempotency-Key`; persist `OPEN` and an outbox event atomically. |
| `GET /v1/service-requests?status=OPEN&category=PLUMBING&page=0&size=20` | Search available work. | Filters and pagination belong on a collection query; a redacted projection prevents over-fetching. | Cap page size, use stable ordering, validate filters, and test query count. |
| `POST /v1/service-requests/{id}/claim` | Claim a job. | Claim is an action with a concurrency rule; a generic update hides that invariant. | Two concurrent calls produce one `200` and one `409`. |
| `POST /v1/service-requests/{id}/release` | Return an assigned job to the open queue. | Release has authorization and lifecycle rules distinct from delete or patch. | Only the active assignee can release before work starts; record a reason. |
| `POST /v1/service-requests/{id}/appointment-proposals` | Propose a time. | Proposals have identity and history; resources support accept/reject and audit. | Reject past dates and stale request versions. |
| `POST /v1/appointment-proposals/{id}/acceptance` | Accept a proposed time. | Acceptance is a command whose meaning is clearer than changing a client-owned status field. | Atomically accept the proposal and schedule the request. |
| `POST /v1/service-requests/{id}/start` | Mark work in progress. | A named command expresses lifecycle intent and authorization. | Only the assignee can start a scheduled request. |
| `POST /v1/service-requests/{id}/completion` | Complete work with notes. | Completion has required data and downstream effects, so it deserves an explicit contract. | Save completion and event together; notification failure cannot undo completion. |
| `GET /v1/service-requests/{id}/history` | View a safe timeline. | History is a subordinate read model separate from current state. | Paginate, redact internal audit details, and verify chronological ordering. |
| `GET /v1/operations/workflows/{correlationId}` | Investigate one workflow. | The correlation ID connects API, database, events, and provider calls. | Administrator only; sensitive values are masked and access is audited. |
| `POST /v1/operations/dead-letters/{messageId}/replay` | Retry a verified failed message. | Replay is a privileged command, not a public broker operation. | Require a reason, limit replay, remain idempotent, and audit the operator. |

### Why not use only CRUD endpoints?

`PATCH /service-requests/{id}` with `{ "status": "COMPLETED" }` would let clients bypass rules. Explicit commands such as `/claim`, `/start`, and `/completion` communicate intent, centralize authorization and transition rules, and make API tests readable.

### Error contract

All errors use one problem-details structure containing HTTP status, stable application code, user-safe message, field violations, UTC timestamp, correlation ID, and trace ID. Stack traces and provider details are never returned.

- `400 VALIDATION_FAILED` — missing category or invalid appointment time
- `401 AUTHENTICATION_REQUIRED` — missing or expired token
- `403 ACTION_NOT_ALLOWED` — wrong role or ownership
- `404 REQUEST_NOT_FOUND` — absent or intentionally hidden resource
- `409 REQUEST_ALREADY_CLAIMED` — concurrency conflict
- `409 STALE_VERSION` — optimistic-lock conflict
- `422 INVALID_STATE_TRANSITION` — attempting completion from `OPEN`
- `503 DEPENDENCY_UNAVAILABLE` — required synchronous dependency unavailable

## 11. Event Design and Transaction Boundaries

### Events

- `ServiceRequestOpened`
- `ServiceRequestClaimed`
- `ServiceRequestReleased`
- `AppointmentScheduled`
- `WorkStarted`
- `WorkCompleted`
- `ServiceRequestCancelled`
- `AttachmentScanRequested`
- `AttachmentAccepted` / `AttachmentRejected`
- `NotificationRequested` / `NotificationDeliveryFailed`

Every event includes event ID, aggregate ID, aggregate version, schema version, UTC timestamp, correlation ID, causation ID, and the minimum required payload.

### Why events are used selectively

Use a direct local call when the caller needs an immediate result and both modules are in one process. Use an event when the primary action has succeeded and secondary work can happen later, or when buffering and independent retry improve resilience.

**Synchronous:** validate draft, claim request, accept appointment. The user needs immediate success or conflict.

**Asynchronous:** scan attachment, send notification, update analytics. These operations may be slow and should not keep a request open.

### Critical completion sequence

```mermaid
sequenceDiagram
    actor Professional
    participant API as Request API
    participant DB as Relational Database
    participant Relay as Outbox Relay
    participant Queue as Event Queue
    participant Worker as Notification Worker
    participant Provider as Notification Provider
    Professional->>API: POST completion + request version
    API->>DB: Begin transaction
    API->>DB: Verify assignee and IN_PROGRESS state
    API->>DB: Save COMPLETED + history + outbox event
    API->>DB: Commit
    API-->>Professional: 200 Completed
    Relay->>DB: Read unpublished events
    Relay->>Queue: Publish WorkCompleted
    Queue-->>Worker: Deliver at least once
    Worker->>DB: Check processed event ID
    Worker->>Provider: Send notification with timeout
    Provider-->>Worker: Success or transient failure
    Worker->>DB: Save attempt and processed state
```

**Why this sequence?** The business transaction finishes before contacting the provider. If the provider is down, the job remains completed and notification retries independently. The outbox prevents a crash between commit and publication from losing the event.

## 12. Failure Scenarios and Resilience Decisions

| Failure scenario | User-visible behavior | Design response | Verification example |
| --- | --- | --- | --- |
| Customer retries submission after timeout | The same request ID is returned. | Persist idempotency key and result with a unique constraint. | Fire concurrent identical requests and assert one aggregate/event. |
| Two professionals claim one request | One wins; the other sees a clear conflict. | Conditional update or optimistic lock plus database constraint. | Coordinate threads with a barrier and verify exactly one success. |
| File scanner is unavailable | Request remains open but attachment shows `SCAN_PENDING`; access is blocked. | Queue scan work, retry transient failures, dead-letter exhausted work. | Stop the scanner and verify no API thread waits indefinitely. |
| Notification provider times out | Core action succeeds; delivery retries later. | Timeout, bounded backoff with jitter, circuit breaker, DLQ. | Inject latency and verify attempt count and circuit metrics. |
| Database is slow | Requests fail within a bound instead of exhausting every thread. | Query timeouts, connection limits, slow-query metrics, load shedding. | Delay a query and observe timeout, pool use, and alert. |
| Event is delivered twice | Only one notification or projection update is created. | Processed-event uniqueness and idempotent handler. | Deliver one event ID repeatedly and compare effects. |
| Worker crashes after provider success but before acknowledgement | Redelivery does not corrupt core state. | Provider idempotency key where supported; attempt history otherwise. | Kill the worker at the boundary and verify controlled behavior. |
| Bad message repeatedly fails | Message is quarantined and visible to operations. | Retry classification, attempt limit, DLQ, replay guard. | Send invalid schema and verify it is not retried forever. |

### Pattern explanations

- **Timeout:** Bounds how long a thread waits. A retry without a timeout can still wait forever.
- **Retry:** Handles transient failure only. Use few attempts, exponential backoff, and jitter; never retry validation or authorization errors.
- **Circuit breaker:** Stops calls when a dependency repeatedly fails, protecting threads and preventing retry storms.
- **Bulkhead:** Separates worker, thread, or connection capacity so slow notifications cannot consume all API resources.
- **Idempotency:** Makes repetition safe. It is required before retrying state-changing work.
- **Dead-letter queue:** Holds messages that exceeded retries so investigation does not block healthy work.
- **Optimistic locking:** Detects a stale update without long database locks; it fits low-contention scheduling.

## 13. Verification Strategy Explained

| Test type | What it proves here | Concrete example | What it does not replace |
| --- | --- | --- | --- |
| Unit test | Pure domain rules behave correctly. | Every lifecycle transition and scheduling overlap rule. | Database constraints or HTTP serialization. |
| Architecture test | Module dependencies follow intended direction. | Scheduling cannot import an internal Request repository. | Runtime integration behavior. |
| Repository test | Mappings, queries, locks, constraints, and pagination work with a real database. | Active-assignment constraint and open-request projection. | Full API authorization. |
| API integration test | Routing, validation, security, transactions, and errors work together. | Wrong owner gets `403`; stale ETag gets `409`. | Provider behavior under load. |
| Contract test | Producer and consumer agree on schemas. | Notification consumer accepts `WorkCompleted`. | End-to-end workflow correctness. |
| End-to-end test | A representative journey works across components. | Create → submit → claim → schedule → start → complete → notify. | Exhaustive edge cases. |
| Concurrency test | Invariants survive simultaneous operations. | Twenty claim attempts produce one assignee. | Sustained performance capacity. |
| Load test | Latency, throughput, pools, and queues meet targets. | Mixed 50 read/25 write RPS with p95 report. | Business-rule correctness. |
| Failure-injection test | The system degrades and recovers as designed. | Provider timeout opens a circuit while completion remains successful. | Disaster recovery. |
| Recovery exercise | Backup, restore, RPO, and RTO are achievable. | Restore into a clean environment and verify counts/checksums. | Normal rollback. |
| Security test | Ownership, roles, secrets, uploads, and outputs are protected. | Unassigned professional never receives exact location. | Human threat modeling. |

### Example: how FR-07 is verified

1. Store one `OPEN` request in the real test database.
2. Start multiple threads at a barrier so they claim at nearly the same time.
3. Let each request use a different authenticated professional.
4. Verify exactly one HTTP success and all other responses are conflicts.
5. Verify one active assignment, one `ASSIGNED` transition, and one outbox event.
6. Verify the winning professional is returned by later reads.

This proves the API, authorization, transaction, locking, uniqueness constraint, and event creation together—not just one Java method.

## 14. Cloud Deployment and Observability

```mermaid
flowchart TB
    user[Customer / Professional / Operator] --> edge[DNS + TLS + web filtering]
    edge --> lb[Load balancer / API entry]
    lb --> app1[Application instance A]
    lb --> app2[Application instance B]
    app1 & app2 --> db[(Managed relational database)]
    app1 & app2 --> objects[(Encrypted object storage)]
    app1 & app2 --> queue[(Managed queues + DLQ)]
    queue --> worker1[Worker instance A]
    queue --> worker2[Worker instance B]
    app1 & app2 & worker1 & worker2 --> telemetry[Logs + metrics + traces]
    telemetry --> alerts[Dashboards + alerts]
```

### Why these infrastructure components?

- **Load balancer/API entry:** distributes traffic and creates one controlled public entry.
- **Stateless application instances:** survive an instance failure and scale horizontally; sessions do not live in memory.
- **Managed relational database:** fits transactional workflow and relational queries better than choosing NoSQL only for cloud familiarity.
- **Object storage:** fits large, durable attachments and time-limited direct upload.
- **Managed queue:** buffers slow work, scales workers independently, and supports retry and dead-letter handling.
- **Secret and key management:** avoids credentials in source code or container images.
- **Central telemetry:** connects customer impact to API, database, queue, worker, and provider evidence.

### Telemetry

- Request rate, error rate, and duration per endpoint
- JVM memory, garbage collection, thread pools, and executors
- Database pool use, query latency, conflicts, locks, and slow queries
- Outbox backlog, queue depth, oldest message age, retries, and dead letters
- Circuit state and dependency timeout rate
- Requests created, claim conflicts, time-to-assignment, cancellations, completions, and notification outcomes
- Correlation and trace IDs from HTTP through event consumer and provider

### Initial alerts and runbooks

- API p95 latency or error-rate increase
- Database pool saturation or slow-query growth
- Oldest queue message exceeds target
- Outbox relay stops publishing
- Dead-letter message appears
- Circuit remains open
- Deployment health check fails
- Backup or restore verification fails

## 15. Incremental Implementation Roadmap

| Phase | Deliverable | Why this order | Gap evidence |
| --- | --- | --- | --- |
| 0 Scope and design | Requirements, diagrams, trade-offs, and backlog | Prevents technology-first implementation. | System-design reasoning and communication |
| 1 Domain foundation | Modules, lifecycle, validation, exceptions, unit/architecture tests | Business rules should be correct before infrastructure. | Core Java, streams, exceptions, Spring DI |
| 2 Persistence and REST | Migrations, JPA, repositories, locks, projections, APIs | Creates a usable vertical slice and real transaction behavior. | JPA/Hibernate, transactions, query optimization |
| 3 Async workflow | Outbox, worker, scanning, notifications, idempotent consumers | Adds async behavior after core state is stable. | Messaging, multithreading, concurrency |
| 4 Resilience | Timeouts, retry, breaker, bulkheads, DLQ, failure tests | Patterns solve observable failure cases. | Microservice resilience and troubleshooting |
| 5 Cloud and delivery | Containers, IaC, CI/CD, managed data/queue/storage, security | Deployment follows requirements instead of guessing resources. | Cloud services, DevOps, integrations |
| 6 Operations | Dashboards, alerts, runbooks, load, restore, rollback, game day | Readiness is demonstrated with evidence. | Monitoring and advanced problem solving |

## 16. Gap-to-Project Traceability

| Development area | Concrete evidence the project will produce |
| --- | --- |
| Core Java | Domain collections/streams, immutable values, typed exceptions, concurrent claim tests, bounded executors |
| Spring Boot | Constructor injection, configuration properties, validation, REST, problem handling, lifecycle-aware workers |
| Microservice concepts | Boundaries, contracts, outbox, idempotent consumers, sync/async choice, retry, timeout, breaker, DLQ |
| Database | JPA, migrations, ACID boundaries, optimistic locking, constraints, projections, pagination, query plans |
| Cloud | Private tiers, managed compute, database, object storage, queues, identity, secrets, monitoring |
| DevOps | Immutable build, CI, IaC, safe migration, health-based deployment, rollback, drift and cost controls |
| Problem solving | ADRs, NFRs, trade-offs, failure injection, correlation-based investigation, runbooks |
| AI-assisted development | Source-backed design, recorded changes, human review, compilation/tests, accepted-output explanation |

## 17. Design Principles Followed

- **Start from user outcomes, not services.** Components exist because responsibilities and failure modes differ.
- **Keep the first architecture simple.** A modular monolith is easier to deliver and still teaches boundaries.
- **Make invalid states difficult to represent.** Lifecycle rules live in domain code, not scattered assignments.
- **Keep transactions local and short.** No remote calls while a database transaction is open.
- **Prefer explicit contracts.** APIs and events express business intent and are versioned.
- **Expect duplication and failure.** Idempotency, timeouts, retry limits, and observability are designed in.
- **Protect data at every representation.** Ownership and redaction apply to APIs, logs, events, and operations views.
- **Measure before optimizing or splitting.** Load, latency, queue age, conflicts, and deployment needs justify change.
- **Test the reason for each choice.** Concurrency, resilience, security, and recovery need integration evidence.
- **Preserve explainability.** Every major decision states the problem, choice, trade-off, and verification path.

## 18. Risks and Trade-offs

| Decision | Benefit | Cost or risk | Mitigation |
| --- | --- | --- | --- |
| Modular monolith first | Fast development, simple transactions, easy debugging | Boundaries may erode | Architecture tests, module APIs, schema ownership, ADR reviews |
| Relational database | Strong transactions and workflow queries | Scaling writes needs care | Measured indexes, short transactions, connection limits |
| Async secondary work | Fast responses and failure isolation | Eventual consistency and duplicates | Pending states, idempotency, outbox, reconciliation, telemetry |
| Optimistic locking | Efficient for low contention | Users may see conflicts | Clear refresh/retry path and conflict metrics |
| Explicit command endpoints | Clear intent and authorization | More endpoints than CRUD | Consistent naming and generated documentation |
| Synthetic data only | Safe personal repository | Less realistic integrations | Scenario fixtures and provider simulators |

## 19. Open Architecture Decisions

- ADR-001 Module packaging and dependency enforcement
- ADR-002 Database schema ownership inside the modular monolith
- ADR-003 Queue topology, ordering, visibility timeout, and dead-letter policy
- ADR-004 Identity provider and local test authentication
- ADR-005 Object upload, scan, and safe-download lifecycle
- ADR-006 Outbox relay and event schema evolution
- ADR-007 Observability stack and asynchronous trace propagation
- ADR-008 Evidence threshold for extracting the first microservice

## 20. Definition of Done for the Design Phase

- A non-specialist can explain the problem, actors, and workflow.
- Each functional requirement has a real-life example, reason, and verification approach.
- Non-functional requirements are measurable and intentionally modest.
- Lifecycle, architecture, data, API/event flow, deployment, and roadmap are visible.
- Every component, entity, endpoint, event boundary, and resilience pattern answers “why?”
- The modular-monolith decision and microservice extraction criteria are explicit.
- Failure scenarios include user impact, response, and test evidence.
- Cloud and observability choices trace back to requirements.
- Technical development gaps map to future implementation evidence.
- No production implementation or real personal data is included.
