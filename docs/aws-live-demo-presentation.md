# Home Service Platform — AWS Live Demo Presentation

> A presentation-ready walkthrough of the application, its engineering decisions,
> and its verified AWS deployment.

**Suggested duration:** 12–15 minutes  
**Format:** Follow the sections in order and use the text under **Talk track** as
speaker notes. All values and customer records shown in the screenshots are synthetic.
Environment-specific AWS identifiers have been masked.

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

## 2. The End-to-End AWS Story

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

## 3. The Product Surface: A Usable and Documented API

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

### Talk track

> On the left is the discoverable API surface. On the right is a real response from
> the temporary AWS environment. The result is synthetic, but the request travelled
> through the deployed infrastructure and reached the application and data layers.

---

## 4. Health and Repeatable Infrastructure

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

### Liveness and readiness

- **Liveness** asks: “Is the process alive?” A failed process can be replaced.
- **Readiness** asks: “Can the application safely receive traffic now?” An unready
  task can remain alive without receiving requests.

This distinction prevents traffic from reaching a container before application
startup and dependency initialization have completed.

### Infrastructure as Code

CloudFormation defines the AWS environment in version-controlled YAML. Two stacks
separate the container registry lifecycle from the application infrastructure:

- the registry stack creates ECR;
- the application stack creates networking, ALB, ECS, RDS, Secrets Manager,
  CloudWatch resources, IAM roles, and security groups.

### Talk track

> A running Java process is not automatically ready to serve traffic. Actuator gives
> the platform explicit health signals. CloudFormation makes the environment
> repeatable: instead of relying on manual console steps, the infrastructure can be
> reviewed, recreated, and removed from the same definitions.

---

## 5. Container Runtime and Image Supply Chain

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

### ECS in simple terms

- A **task definition** is the runtime blueprint: image, CPU, memory, port, logs,
  environment, and secret references.
- A **task** is one running instance of that blueprint.
- An **ECS service** keeps the desired number of tasks running and replaces failed tasks.
- **Fargate** runs the containers without requiring the team to manage EC2 hosts.

The screenshot shows desired count `1`, running count `1`, and pending count `0`.
That proves successful deployment, while also honestly showing that this temporary
demo was not configured as a multi-task high-availability environment.

### ECR and vulnerability scanning

ECR stores the ARM64 Docker image with a unique tag and content digest. Immutability
prevents a deployed tag from silently changing.

The screenshot also captures an important engineering lesson: a scan status of
`Complete` does not mean “no vulnerabilities.” The initial scan reported findings.
The base image and dependencies were subsequently updated and re-scanned locally;
critical/high Alpine findings and high Java findings were removed, with the remaining
context-dependent Spring MVC findings documented for review.

### Talk track

> ECS answers where and how the container runs; ECR answers which exact image is
> deployed. I intentionally retained the original scan evidence because security
> engineering is not about hiding findings. It is about identifying, prioritizing,
> remediating, and verifying them.

---

## 6. Private Data and Controlled Traffic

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

### Talk track

> The load balancer is the entry point, but the database is not public. Access is
> expressed as a chain of identities: the ALB may reach ECS on the application port,
> and ECS may reach RDS on port 5432. This is narrower and safer than opening broad
> IP ranges throughout the network.

---

## 7. CloudWatch: How Do We Know What the System Is Doing?

![CloudWatch Logs Analytics showing correlated application records](demo-assets/redacted/07-cloudwatch-logs-redacted.png)

**CloudWatch** is the central AWS observability service used to understand the
application after deployment.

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

## 8. Engineering Depth Behind the Screenshots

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

## 9. What Was Verified?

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

## 10. Learning-Gap Coverage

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

## 11. Next Steps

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

## 12. Closing Summary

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
