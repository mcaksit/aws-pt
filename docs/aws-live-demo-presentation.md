# Home Service Platform — AWS Live Demo Presentation

The Home Service Platform is a Java 21 and Spring Boot application that follows a
home-repair request from its first draft to a concurrency-safe professional claim.
This document explains the business problem, the internal application design, the
AWS deployment, and the evidence collected from the running environment.

All customer and request data visible in the screenshots is synthetic. AWS account
identifiers, generated endpoints, ARNs, private IP addresses, and other
environment-specific values are masked.

---

## 1. What Did I Build?

The Home Service Platform is a Java 21 and Spring Boot application for managing
home-service requests such as heating, plumbing, or electrical work.

The application supports a complete request lifecycle:

```text
Create a request → Search available requests → Claim a request → Track its state
```

This project goes beyond a local CRUD application. It demonstrates:

- a documented REST API;
- persistent PostgreSQL data;
- safe concurrent request claiming;
- authentication and authorization boundaries;
- resilience when an external dependency is slow or unavailable;
- containerization and a real AWS deployment;
- centralized logs, health checks, metrics, and alarms;
- repeatable infrastructure and controlled cleanup.

### Talk track

> I built a home-service request platform to connect application-level engineering
> with cloud infrastructure. My goal was not only to make the API work locally,
> but also to answer operational questions: How is it deployed? How is it secured?
> How do we know it is healthy? What happens when dependencies fail? And how do we
> remove the environment safely after the demonstration?

---

## 2. Business Problem, Actors, and Lifecycle

The application models a deliberately familiar business process so that the
engineering decisions remain easy to explain.

### The actors

| Actor | What the actor needs to do | Important rule |
|---|---|---|
| Customer | Create, edit, submit, and view a service request | A customer may only manage their own request |
| Service professional | Search open work and claim a request | Only one professional may win a claim |
| Operations administrator | Support and inspect permitted resources | Elevated access is explicit, not accidental |
| Availability provider | Confirm whether a professional can accept work | Failure must not leave a database transaction open |

### The request lifecycle

```mermaid
stateDiagram-v2
    [*] --> DRAFT: Customer creates request
    DRAFT --> DRAFT: Customer edits request
    DRAFT --> OPEN: Customer submits request
    DRAFT --> CANCELLED: Customer cancels
    OPEN --> ASSIGNED: Professional wins claim
    OPEN --> CANCELLED: Customer cancels
    ASSIGNED --> OPEN: Assignment is released
    ASSIGNED --> SCHEDULED: Future workflow
    SCHEDULED --> IN_PROGRESS: Future workflow
    IN_PROGRESS --> COMPLETED: Future workflow
```

The currently exposed API demonstrates creation, draft editing, submission,
bounded discovery, and claiming. Later states are represented in the domain model
so that the lifecycle is explicit, but the presentation does not claim that every
future transition already has an HTTP endpoint.

### Why start with a draft?

A newly created request is `DRAFT`, so it remains private and editable. Submission
is a named business command that changes it to `OPEN`. Professionals search only
`OPEN` requests, which prevents incomplete customer drafts from becoming visible.

Submission is idempotent: repeating an already successful submission leaves the
request open and preserves its original submission time. This matters when a client
receives no response and cannot know whether the first request succeeded.

### Talk track

> The domain is intentionally simple to recognize but not technically trivial. A
> customer prepares private work, publishes it, and professionals compete to claim
> it. The difficult part is preserving ownership, lifecycle rules, and correctness
> when requests are repeated or two users act at the same time.

---

## 3. How the Application Is Structured

The codebase is a **modular monolith**. It is deployed as one Spring Boot
application, but request management, assignment, identity, and shared infrastructure
have explicit boundaries.

```mermaid
flowchart TB
    HTTP[Web / REST adapters] --> APP[Application use cases]
    APP --> DOMAIN[Domain model and business rules]
    APP --> PORTS[Repository and availability ports]
    JPA[JPA persistence adapters] --> PORTS
    AVAIL[Local or HTTP availability adapter] --> PORTS
    SECURITY[JWT and ownership authorization] --> HTTP
    DB[(PostgreSQL)] --> JPA

    subgraph Request Module
      R1[Create / update / submit / search]
    end
    subgraph Assignment Module
      A1[Availability check / atomic claim]
    end
```

### Layer responsibilities

| Layer | Project examples | Responsibility |
|---|---|---|
| Web adapter | `ServiceRequestController`, `AssignmentController` | HTTP mapping, validation, status codes, DTO conversion |
| Application layer | Create, update, search, submit, and claim services | Coordinates a use case and transaction boundary |
| Domain layer | `ServiceRequest`, `Assignment` | Owns lifecycle transitions and invariants |
| Ports | `ServiceRequestRepository`, `ProfessionalAvailabilityPort` | Describes what the core needs without choosing technology |
| Adapters | JPA repositories, local/HTTP availability clients | Implements ports using PostgreSQL or HTTP |
| Shared infrastructure | Security, correlation filter, error handler | Applies cross-cutting technical behavior consistently |

### Why a modular monolith?

The request and assignment modules need strong consistency during a claim. Keeping
them in one deployment allows the request update and assignment insert to commit in
one local database transaction. The package and port boundaries still make the
responsibilities visible and allow the availability provider to behave like an
external service boundary.

This avoids introducing messaging, distributed transactions, network failure, and
eventual consistency before the business scope requires them.

### Talk track

> I chose a modular monolith deliberately. It gives me clean domain and adapter
> boundaries without paying the operational cost of multiple services too early.
> The design can evolve, but the initial implementation keeps the critical claim
> operation strongly consistent and explainable.

---

## 4. The Most Important Correctness Problem: Concurrent Claims

Two professionals can read the same `OPEN` request and attempt to claim it at almost
the same time. A simple “check and then update” in application memory would allow
both callers to believe they succeeded.

```mermaid
sequenceDiagram
    participant P1 as Professional A
    participant P2 as Professional B
    participant API as Claim API
    participant DB as PostgreSQL

    par Concurrent attempt
      P1->>API: POST /requests/{id}/claim
    and Concurrent attempt
      P2->>API: POST /requests/{id}/claim
    end
    API->>DB: Update OPEN request + insert active assignment
    DB-->>API: First transaction commits
    API->>DB: Competing version/unique constraint
    DB-->>API: Second transaction is rejected
    API-->>P1: 200 OK — one winner
    API-->>P2: 409 Conflict — request unavailable
```

The protection has multiple layers:

1. `@Version` optimistic locking detects a stale update to the request row.
2. A database uniqueness rule allows only one active assignment for a request.
3. The request update and assignment insert run in one `@Transactional` method.
4. Persistence exceptions are translated into the business-level `409 Conflict` response.
5. A real concurrent integration test starts two threads and verifies one success
   and one conflict.

The assignment is stored separately instead of overwriting a professional ID on the
request. When an assignment is released, its history remains available while the
active uniqueness key is cleared.

### Talk track

> This is the central correctness feature of the project. The database, not process
> timing, decides the winner. Even if two requests arrive together or the application
> later runs with multiple ECS tasks, one transaction succeeds and the other receives
> a predictable conflict.

---

## 5. External Dependency and Resilience Design

Before a professional can claim work, the application checks an availability port.
Local development uses an in-process adapter; the production profile can use an HTTP
adapter with explicit resilience rules.

```mermaid
sequenceDiagram
    participant Client
    participant API as Claim Service
    participant Availability as Availability Provider
    participant DB as Local Transaction

    Client->>API: Claim request
    API->>Availability: Is professional available?
    alt Provider responds successfully
      Availability-->>API: Available
      API->>DB: Begin short transaction
      DB-->>API: Request assigned atomically
      API-->>Client: 200 OK
    else Provider unavailable after bounded retry
      Availability-->>API: Timeout / failure
      API-->>Client: 503 Service Unavailable
      Note over API,DB: No database transaction was opened
    end
```

### Resilience terms

- **Timeout:** Limits how long the application waits for a dependency.
- **Retry:** Repeats a transiently failed operation a bounded number of times.
- **Circuit breaker:** Temporarily stops calls after repeated failures so the
  dependency and caller can recover.
- **Fallback:** Converts exhausted dependency failures into a controlled application result.
- **Idempotent read:** A repeated availability check has no business side effect.

Retry and circuit breaker are applied only to the idempotent availability read. The
claim transaction is never automatically retried because repeating a write without
careful idempotency can duplicate or corrupt business state. The remote call also
finishes before the transaction begins, preventing a slow network dependency from
holding database locks.

### Talk track

> I separated the unreliable network call from the short local transaction. This is
> important because database consistency and remote-service resilience are different
> problems. A failed availability provider returns a controlled 503 and does not
> leave a long-running database transaction behind.

---

## 6. The End-to-End AWS Story

```mermaid
flowchart LR
    Client[Presenter / API Client] -->|HTTP request| ALB[Application Load Balancer]
    ALB -->|healthy targets only| TG[Target Group]
    TG --> ECS[ECS Service]
    ECS --> Task[Fargate Task<br/>Spring Boot API]
    Task -->|JDBC / TLS| RDS[(Private RDS<br/>PostgreSQL)]
    Task -->|application logs| CW[CloudWatch]
    ECR[ECR<br/>Immutable Image] -->|image pull| Task
    Secrets[Secrets Manager] -->|DB credentials| Task
```

### The request path in plain English

1. A presenter or API client sends an HTTP request.
2. The Application Load Balancer is the controlled public entry point.
3. The load balancer forwards traffic only to a healthy ECS target.
4. ECS keeps the Spring Boot container running as a Fargate task.
5. The application reads and writes data in a private PostgreSQL database.
6. Application logs are sent to CloudWatch for centralized investigation.
7. The container image comes from ECR and database credentials come from Secrets Manager.

### Why this separation matters

| Concern | AWS component | Responsibility |
|---|---|---|
| Public traffic | ALB | Accepts and routes HTTP requests |
| Container lifecycle | ECS Fargate | Starts, replaces, and monitors application tasks |
| Image storage | ECR | Stores versioned container images |
| Persistent data | RDS PostgreSQL | Stores transactional application data |
| Credentials | Secrets Manager | Keeps database secrets outside source code |
| Operations | CloudWatch | Centralizes logs, metrics, dashboards, and alarms |
| Repeatability | CloudFormation | Creates and deletes the environment from code |

### Talk track

> The client never needs to know the private address of a container. It talks to
> the load balancer. The load balancer knows which ECS task is healthy. The task
> connects to a private database, while logs leave the short-lived container and
> are stored centrally in CloudWatch. Each component has one clear responsibility.

---

## 7. The Product Surface: A Usable and Documented API

<table>
  <tr>
    <td width="50%">
      <img src="demo-assets/redacted/01-swagger-api-redacted.png" alt="Swagger UI showing the API operations">
      <br><strong>API operations published through Swagger UI</strong>
    </td>
    <td width="50%">
      <img src="demo-assets/redacted/02-search-success.png" alt="Successful bounded search response">
      <br><strong>A successful bounded search with synthetic data</strong>
    </td>
  </tr>
</table>

### Reading the Swagger screenshot

The first screenshot is the interactive API catalog generated from the OpenAPI
contract. Operations are grouped by business responsibility rather than database
table. The visible endpoints cover the main lifecycle:

| Operation | Business meaning | Expected result |
|---|---|---|
| `POST /v1/service-requests` | Create a private customer draft | `201 Created` plus a `Location` header |
| `GET /v1/service-requests/{id}` | Read one owned request | `200 OK` or a controlled error |
| `PATCH /v1/service-requests/{id}` | Edit the latest draft version | `200 OK`; stale version becomes `409` |
| `POST /v1/service-requests/{id}/submission` | Publish draft as open work | Idempotent `200 OK` |
| `GET /v1/service-requests` | Search open work by category | Bounded, paginated summaries |
| `POST /v1/service-requests/{id}/claim` | Claim one open request | One winner; competing claim becomes `409` |

Key terms visible behind this screen:

- **REST API:** A resource-oriented HTTP interface.
- **OpenAPI:** The machine-readable contract describing paths, inputs, outputs,
  security, and possible response codes.
- **Swagger UI:** A browser interface generated from that contract.
- **DTO:** A request or response model designed for the API boundary; it prevents
  persistence entities from becoming the public contract.
- **Validation:** Rules such as required text and maximum length that reject invalid
  input before it reaches business logic.

### Reading the search-result screenshot

The second screenshot shows a successful `GET` call from the deployed environment.
The selected category is `HEATING`; the response contains a synthetic open request,
page metadata, and an HTTP `200` status.

- **Pagination** divides a large result into controlled pages.
- **Projection** returns only the fields needed by the search screen instead of the
  full customer-owned entity.
- **Deterministic sorting** keeps results stable between page requests.
- **Correlation ID** identifies this request in both the response and CloudWatch logs.

The OpenAPI contract makes the REST endpoints visible and testable. The search
response demonstrates:

- HTTP `200` success;
- bounded pagination instead of an unlimited result set;
- deterministic sorting for stable pages;
- DTO-based API responses rather than exposed database entities;
- a correlation ID for request-level traceability.

### Why this was needed

An API is not complete when only its author knows how to call it. OpenAPI provides
a shared contract, while Swagger UI makes that contract easy to inspect and test.
Pagination protects both the database and the client as the number of requests grows.

### What these screenshots prove—and what they do not

They prove that the contract was published and that the deployed read path returned
a real response through the AWS environment. They do not alone prove every negative
authorization case, concurrency case, or performance target; those require automated
tests and load/security verification.

### Talk track

> On the left is the discoverable API surface. On the right is a real response from
> the temporary AWS environment. The result is synthetic, but the request travelled
> through the deployed infrastructure and reached the application and data layers.

---

## 8. Health and Repeatable Infrastructure

<table>
  <tr>
    <td width="50%">
      <img src="demo-assets/redacted/03-health-check.png" alt="Actuator health response">
      <br><strong>Actuator reports liveness and readiness</strong>
    </td>
    <td width="50%">
      <img src="demo-assets/redacted/04-cloudformation-stacks.png" alt="Successful CloudFormation stacks">
      <br><strong>Registry and application stacks completed successfully</strong>
    </td>
  </tr>
</table>

### Reading the health screenshot

The health response reports overall status `UP` and exposes the `liveness` and
`readiness` groups used by the platform. This endpoint is intentionally operational:
it reports health without returning credentials or business data.

### Liveness and readiness

- **Liveness** asks: “Is the process alive?” A failed process can be replaced.
- **Readiness** asks: “Can the application safely receive traffic now?” An unready
  task can remain alive without receiving requests.

This distinction prevents traffic from reaching a container before application
startup and dependency initialization have completed.

- **Spring Boot Actuator** supplies production-oriented endpoints such as health and metrics.
- A **health check** is an automated probe, not a human manually refreshing the page.
- A successful health response is necessary for traffic, but it is not a replacement
  for business-level smoke tests.

### Infrastructure as Code

CloudFormation defines the AWS environment in version-controlled YAML. Two stacks
separate the container registry lifecycle from the application infrastructure:

- the registry stack creates ECR;
- the application stack creates networking, ALB, ECS, RDS, Secrets Manager,
  CloudWatch resources, IAM roles, and security groups.

### Reading the CloudFormation screenshot

The stack list shows both demo stacks in a successful completion state. A
CloudFormation **template** is the YAML source definition; a **stack** is the set of
real AWS resources created from it. **Parameters** provide environment-specific
inputs such as an image tag, while **outputs** expose values such as the generated
load-balancer address.

The screenshot proves that AWS accepted and created the declared resources. It does
not by itself prove that the application inside those resources works; that is why
the API, health, target, database, and log evidence is shown separately.

### Talk track

> A running Java process is not automatically ready to serve traffic. Actuator gives
> the platform explicit health signals. CloudFormation makes the environment
> repeatable: instead of relying on manual console steps, the infrastructure can be
> reviewed, recreated, and removed from the same definitions.

---

## 9. Container Runtime and Image Supply Chain

<table>
  <tr>
    <td width="50%">
      <img src="demo-assets/redacted/05-ecs-service-redacted.png" alt="ECS service with one running task">
      <br><strong>ECS service reached its desired state</strong>
    </td>
    <td width="50%">
      <img src="demo-assets/redacted/06-ecr-scan-redacted.png" alt="ECR image and vulnerability scan">
      <br><strong>Immutable ECR image and vulnerability evidence</strong>
    </td>
  </tr>
</table>

### Reading the ECS screenshot

The cluster is `Active`, the service has desired count `1`, one task is `Running`,
zero tasks are `Pending`, and the deployment is marked successful. In other words,
the scheduler reached the state requested by the service definition.

### ECS in simple terms

- A **task definition** is the runtime blueprint: image, CPU, memory, port, logs,
  environment, and secret references.
- A **task** is one running instance of that blueprint.
- An **ECS service** keeps the desired number of tasks running and replaces failed tasks.
- **Fargate** runs the containers without requiring the team to manage EC2 hosts.
- A **cluster** is the logical boundary in which services and tasks are managed.
- **Desired count** is the number of task copies the service should maintain.
- **Pending** means a task has been requested but is not yet ready to run.

The screenshot shows desired count `1`, running count `1`, and pending count `0`.
That proves successful deployment, while also honestly showing that this temporary
demo was not configured as a multi-task high-availability environment.

### ECR and vulnerability scanning

ECR stores the ARM64 Docker image with a unique tag and content digest. Immutability
prevents a deployed tag from silently changing.

The ECR screenshot shows the image tag, push time, image size, digest, and completed
scan. A **tag** is a readable release label; a **digest** is a content-derived,
immutable identifier. A **CVE** is a catalogued vulnerability, and severity levels
such as critical, high, medium, and low help prioritize remediation.

The screenshot also captures an important engineering lesson: a scan status of
`Complete` does not mean “no vulnerabilities.” The initial scan reported findings.
The base image and dependencies were subsequently updated and re-scanned locally;
critical/high Alpine findings and high Java findings were removed, with the remaining
context-dependent Spring MVC findings documented for review.

The pair of screenshots proves that a concrete image was stored, inspected, pulled,
and executed by ECS. It does not prove high availability because the demo service
intentionally ran one task.

### Talk track

> ECS answers where and how the container runs; ECR answers which exact image is
> deployed. I intentionally retained the original scan evidence because security
> engineering is not about hiding findings. It is about identifying, prioritizing,
> remediating, and verifying them.

---

## 10. Private Data and Controlled Traffic

<table>
  <tr>
    <td width="50%">
      <img src="demo-assets/redacted/08-rds-private-redacted.png" alt="Private RDS PostgreSQL instance">
      <br><strong>Private PostgreSQL database</strong>
    </td>
    <td width="50%">
      <img src="demo-assets/redacted/09-target-health-redacted.png" alt="Healthy ALB target">
      <br><strong>ALB target registered as healthy</strong>
    </td>
  </tr>
</table>

### Reading the RDS screenshot

The database engine is PostgreSQL, the instance status is `Available`, the demo
class is `db.t4g.micro`, and the instance is located in `us-west-2b`. Internet access
is disabled. The application reaches it through the VPC rather than a public database endpoint.

- **RDS** is AWS's managed relational-database service.
- A **DB instance class** defines the CPU and memory shape.
- An **Availability Zone** is an isolated location within an AWS Region.
- **Single-AZ** means this demo has one database instance location; it is not a
  Multi-AZ failover configuration.
- **Flyway** applies ordered, versioned SQL migrations when the application is deployed.

### Reading the target-group screenshot

The target group uses IP targets on HTTP port `8080`. It contains one healthy
target and zero unhealthy, initial, draining, or unused targets.

- An **ALB listener** accepts incoming traffic on a configured protocol and port.
- A **target group** contains the backend destinations eligible to receive traffic.
- A **target** is the private IP and port of the running Fargate task.
- **Healthy** means the configured ALB health probes have passed.
- **Draining** means a target is being removed while existing requests are allowed
  to finish.

### Network access model

```mermaid
flowchart TD
    Internet[Allowed Client] --> ALBSG[ALB Security Group]
    ALBSG -->|Application port only| ECSSG[ECS Security Group]
    ECSSG -->|PostgreSQL 5432 only| RDSSG[RDS Security Group]
    RDSSG --> DB[(Private PostgreSQL)]
```

The database has no direct internet route. Its security group accepts PostgreSQL
traffic only from the application security group. The database password is generated
and stored in Secrets Manager instead of being committed to the repository.

The target group screenshot proves that the ALB found the private Fargate task and
that its health check passed on port `8080`.

Together, these screenshots show that the public traffic layer could reach the
private application task and that the application had a private persistent data
service. They do not prove Multi-AZ recovery or HTTPS; both remain explicit roadmap items.

### Talk track

> The load balancer is the entry point, but the database is not public. Access is
> expressed as a chain of identities: the ALB may reach ECS on the application port,
> and ECS may reach RDS on port 5432. This is narrower and safer than opening broad
> IP ranges throughout the network.

---

## 11. CloudWatch: How Do We Know What the System Is Doing?

![CloudWatch Logs Analytics showing correlated application records](demo-assets/redacted/07-cloudwatch-logs-redacted.png)

**CloudWatch** is the central AWS observability service used to understand the
application after deployment.

### Reading the CloudWatch screenshot

The selected log group is `/ecs/home-service-platform`. Two task-specific log
streams are visible, which reflects container executions over time. The one-hour
query completed successfully and returned application records. An expanded event
shows its timestamp, log stream, message, correlation ID, HTTP method, path, status,
and duration.

- A **log event** is one timestamped record.
- A **log stream** is the ordered output from one task/container execution.
- A **log group** collects related streams under one retention and access policy.
- **Logs Insights / Log Analytics** searches and aggregates events across streams.
- **Metric** is a numeric time series such as CPU utilization.
- **Dashboard** presents selected operational metrics together.
- **Alarm** evaluates a metric against a rule and changes state; notification still
  requires an action such as an SNS topic.
- **Retention** controls how long logs are stored and therefore affects cost and data lifetime.

| Capability | Question it answers |
|---|---|
| Logs | What exactly happened inside the application? |
| Metrics | How is a value such as CPU or request count changing over time? |
| Dashboard | Can the important operational signals be viewed together? |
| Alarm | Has a metric crossed a defined threshold? |
| Logs Insights | Can we search and aggregate many log records quickly? |
| Retention | How long should logs remain available? |

The application writes structured request-completion records such as:

```text
http_request_completed method=GET path=/actuator/health status=200 durationMs=3
```

Each request also carries a correlation ID. This allows related log records to be
searched as one request journey, even when many requests are processed concurrently.
The demo used one-day log retention to reduce both data lifetime and cost.

### Talk track

> Containers are replaceable, so their local filesystem is not a reliable place for
> operational history. CloudWatch moves logs outside the task. In this screenshot,
> I can query the log group, inspect the task-specific stream, and follow a request
> using its correlation ID. That turns “the API failed” into an investigable event.

---

## 12. Engineering Depth Behind the Screenshots

The screenshots prove the deployed path, while the implementation also addresses
application-level failure and correctness concerns.

| Engineering concern | Applied approach | Why it matters |
|---|---|---|
| Concurrent claims | Transaction and locking strategy | Prevents two providers from claiming the same request |
| Duplicate operations | Idempotent behavior | Makes retries safer |
| Slow dependency | Timeouts | Prevents threads from waiting indefinitely |
| Temporary failure | Bounded retry | Recovers without creating an uncontrolled retry storm |
| Repeated failure | Circuit breaker | Stops repeatedly calling an unhealthy dependency |
| API safety | Validation and consistent error responses | Produces predictable client behavior |
| Authorization | JWT roles and resource ownership | Separates authentication from permitted actions |
| Schema evolution | Flyway migrations | Versions database changes with the application |
| Regression safety | 76 verified automated tests | Protects business and technical behavior during change |

### Talk track

> The cloud deployment is only one half of the project. Inside the application, I
> focused on correctness under concurrency, predictable failures, authorization,
> and repeatable schema changes. These are the issues that usually appear after a
> simple CRUD prototype meets real traffic and operational failure.

---

## 13. Security Model: Identity, Ownership, Network, and Secrets

Security is applied in layers rather than delegated to one component.

```mermaid
flowchart LR
    Token[Signed JWT] --> AuthN[Authentication<br/>Who are you?]
    AuthN --> Role[Role authorization<br/>What type of actor are you?]
    Role --> Owner[Ownership check<br/>Is this your resource?]
    Owner --> API[Business operation]

    SG[Security groups] --> Network[Network reachability]
    Secret[Secrets Manager] --> Runtime[Runtime credentials]
```

### Application security

The production profile configures the application as a stateless OAuth2 resource
server. It validates a signed JWT and maps the token's `roles` claim to three
business roles:

| Role | Permitted responsibility |
|---|---|
| `CUSTOMER` | Create, read, edit, and submit owned requests |
| `SERVICE_PROFESSIONAL` | Search open requests and attempt a claim |
| `OPERATIONS_ADMIN` | Perform explicitly permitted support and investigation operations |

Endpoint roles are the coarse first check. Resource ownership is the second check:
the signed token subject must match the customer or professional identifier supplied
to the operation. This prevents a valid customer token from impersonating another
customer by changing a UUID in the request body.

Local mode intentionally permits the self-contained Swagger training flow. Secure
mode is enabled by configuration and requires issuer and audience values. The AWS
demo validates the deployment shape, but integration with a real identity provider
remains a stated next step rather than an unsupported claim.

### Infrastructure security

- RDS is private and accepts port `5432` only from the ECS security group.
- ECS accepts application traffic only from the ALB security group.
- Database credentials are injected from Secrets Manager, not committed to Git.
- The container runs as a non-root user.
- ECR scans the image for known vulnerabilities.
- IAM roles separate image-pull/startup permissions from application runtime permissions.
- Screenshots are redacted and their unmasked originals are excluded from Git.

### Authentication versus authorization

- **Authentication** proves the caller's identity.
- **Role authorization** decides whether that kind of actor may call an endpoint.
- **Ownership authorization** decides whether the actor may access this specific record.
- **Network authorization** decides which AWS component can reach another component.

### Talk track

> Security is not only a login screen. The application validates identity, role, and
> resource ownership. The infrastructure restricts network paths, injects secrets at
> runtime, runs the container without root, and scans the deployable image. I also
> distinguish what is implemented from the remaining real-identity-provider and HTTPS work.

---

## 14. From Source Code to a Verified and Removed AWS Environment

```mermaid
flowchart LR
    Code[Java source] --> Test[Maven verify<br/>76 tests]
    Test --> Image[Multi-stage<br/>Docker build]
    Image --> Registry[ECR push<br/>unique tag]
    Registry --> Deploy[CloudFormation<br/>application stack]
    Deploy --> Verify[API + health + target<br/>logs + database evidence]
    Verify --> Cleanup[Delete stacks<br/>zero-count inventory]
```

### Build

Maven compiles the Java 21 application and executes domain, application, web, JPA,
concurrency, resilience, logging, health, and migration tests. A multi-stage Docker
build keeps build tooling out of the runtime image, which runs as a non-root user.

### Publish

The ARM64 image is pushed to the private ECR repository with a unique tag. The tag
is supplied to CloudFormation so that the ECS task definition references an explicit
application version rather than an ambiguous mutable `latest` image.

### Deploy

The application stack creates the network path, load balancer, ECS service, private
database, secret, logs, dashboard, alarm, IAM roles, and security groups. ECS pulls
the selected image and registers the new task with the target group.

### Verify

Verification crosses multiple layers: CloudFormation completion, ECS desired state,
ALB target health, Actuator health, an API smoke test, RDS availability, CloudWatch
log delivery, and image security evidence. This prevents one green console status
from being treated as proof of the whole system.

### Clean up

The application stack is removed before the registry stack. A post-cleanup inventory
checks that matching CloudFormation stacks, ECR repositories, ECS clusters, RDS
instances, load balancers, target groups, VPCs, log groups, dashboards, alarms, and
secrets no longer remain in the demo region.

### Talk track

> Deployment was treated as a controlled lifecycle, not only a create operation.
> I built, versioned, deployed, tested, observed, and then removed the environment.
> The final inventory check is important because a successful delete command does
> not automatically prove that every billable resource has disappeared.

---

## 15. What Was Verified?

| Evidence | Verified result |
|---|---|
| API smoke test | Deployed endpoint returned a successful bounded search |
| Runtime health | Actuator reported `UP` with liveness/readiness groups |
| Infrastructure | Both CloudFormation stacks completed successfully |
| ECS deployment | Desired `1`, running `1`, pending `0` |
| Load balancing | One registered target was healthy |
| Database | Private PostgreSQL instance was available |
| Observability | ECS logs reached CloudWatch with correlation IDs |
| Image supply chain | Image was stored immutably and scanned |
| Automated tests | 76 tests passed with zero failures and errors |
| Cleanup | Project-related AWS runtime resources were removed and re-inventoried |

Verification was treated as evidence, not assumption. The project distinguishes
between what the screenshots prove and what still requires a future test.

---

## 16. Learning-Gap Coverage

This project is a strong focused capstone because it connects multiple training
areas in one working system.

### Strongly demonstrated

- Core Java and Spring Boot application design
- REST, validation, DTOs, error handling, OpenAPI, and pagination
- JPA, PostgreSQL, Flyway, transactions, concurrency, and idempotency
- timeout, retry, circuit breaker, and failure-boundary design
- Docker, ECR, ECS Fargate, ALB, RDS, Secrets Manager, and CloudWatch
- CloudFormation, deployment verification, cost awareness, and cleanup
- JWT role/ownership controls and container vulnerability review
- system-design trade-offs and evidence-based troubleshooting

### Partially demonstrated

- **Scalability:** ALB and ECS provide the foundation, but autoscaling and load testing
  have not yet been demonstrated.
- **High availability:** Managed services and health replacement are present, but the
  temporary demo used one task and a Single-AZ database.
- **Production security:** Private networking, secrets, authorization, and scanning
  are present; HTTPS and a real identity provider remain future work.
- **Observability:** Logs, health, metrics, a dashboard, and an alarm are defined;
  distributed tracing and an alarm notification channel remain future work.

### Not yet implemented in this application

- EventBridge or Scheduler-based workloads
- the mortgage scenario as a restartable Spring Batch job
- Multi-AZ failover and backup/restore rehearsal

### Talk track

> My conclusion is that the project addresses the majority of the identified gaps,
> especially backend engineering, AWS, DevOps, resilience, security, and observability.
> I also documented the boundaries honestly. It is a production-aware working demo,
> not a claim that every production capability has already been completed.

---

## 17. Next Steps

```mermaid
flowchart LR
    A[Current<br/>Production-aware demo] --> B[HTTPS + ACM<br/>Real identity provider]
    B --> C[2+ ECS tasks<br/>Autoscaling + load test]
    C --> D[Multi-AZ RDS<br/>Backup/restore drill]
    D --> E[OpenTelemetry<br/>Alert notifications]
    E --> F[EventBridge<br/>Spring Batch scenario]
```

1. Add HTTPS with ACM and integrate a real identity provider.
2. Run at least two ECS tasks, configure service autoscaling, and perform load tests.
3. Enable Multi-AZ RDS and verify backup restoration and failure recovery.
4. Add OpenTelemetry traces and connect alarms to an actionable notification channel.
5. Implement a scheduled workload and the mortgage scenario as a restartable Spring Batch job.

These are maturity steps, not corrections to a failed demo. The current system has
a verified end-to-end baseline on which these capabilities can be added.

---

## 18. Closing Summary

> I designed and implemented a Java 21 Spring Boot service, packaged it as a
> non-root ARM64 container, and deployed it to AWS using repeatable CloudFormation
> infrastructure. Requests entered through an ALB, reached a healthy ECS Fargate
> task, used a private PostgreSQL database, and produced correlated CloudWatch logs.
> I verified the application, infrastructure, image security, and cleanup with
> explicit evidence. The result is a production-aware demo that connects backend
> correctness with cloud operations, while clearly documenting the remaining steps
> toward higher availability and production maturity.

### One-sentence version

**This project demonstrates that I can take a non-trivial Java backend from domain
logic and concurrency concerns to a secure, observable, repeatable AWS deployment.**

---

## Quick Glossary for Questions

| Term | Short answer |
|---|---|
| ALB | The HTTP entry point that routes traffic to healthy application targets |
| ECS | The AWS service that orchestrates containers |
| Fargate | The compute mode that runs ECS containers without managing servers |
| Task definition | The versioned runtime blueprint for a container |
| Task | A running container workload created from a task definition |
| ECR | The private registry that stores Docker images |
| RDS | The managed relational database service |
| Secrets Manager | The service that stores and supplies credentials securely |
| CloudWatch | The AWS service for logs, metrics, dashboards, and alarms |
| CloudFormation | Infrastructure as Code for creating AWS resources repeatably |
| Target group | The healthy backends to which a load balancer may route requests |
| Correlation ID | An identifier used to find all logs associated with one request |
| Liveness | Whether the process is alive |
| Readiness | Whether the process is ready to receive traffic |
| Circuit breaker | A protection that temporarily stops calls to a failing dependency |

## Supporting Detail

For the Turkish technical deep dive and evidence limitations, see
[Temporary AWS Live Demo Evidence](aws-live-demo-evidence.md).
