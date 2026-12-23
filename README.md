# Home Service Request Platform

A focused Java 21 and Spring Boot project that demonstrates how a familiar business problem can be designed, implemented, tested, observed, and prepared for AWS deployment.

A customer creates and edits a home-repair request, publishes it, and a professional searches and claims the work. The scope intentionally concentrates on the identified learning areas: Spring Boot layering, REST API design, JPA transactions, concurrency, service communication, fault tolerance, testing, production configuration, and AWS readiness.

- [System design and decision explanations](docs/system-design/README.md)
- [Daily development log](daily-development.md)
- [Learning resources](docs/README.md)
- [Beginner AWS vocabulary and safe demo evidence guide](docs/aws-basics-and-demo-guide.md)
- [AWS from-zero setup, deployment, and cleanup guide](infra/README.md)
- [Redacted temporary AWS live-demo evidence](docs/aws-live-demo-evidence.md)
- [English project and AWS live-demo presentation](docs/aws-live-demo-presentation.md)

## Architecture

The application starts as a modular monolith. Request and assignment responsibilities have explicit package and port boundaries, but they share one deployment and one relational transaction where consistency is important. This keeps the first version explainable and avoids distributed-system complexity that the current scope does not need.

The professional-availability check is the deliberate external boundary. Local mode uses a self-contained adapter for demonstrations. HTTP mode uses timeouts, retry for the idempotent availability read, and a circuit breaker. The claim write itself is never retried.

## Technology

- Java 21 and Spring Boot 3
- Spring Web, Validation, Data JPA, and Actuator
- H2 for self-contained local development
- PostgreSQL and Flyway for production persistence
- Resilience4j for the HTTP integration boundary
- Spring Security OAuth2 Resource Server with JWT role and ownership checks
- springdoc-openapi and Swagger UI
- JUnit, Spring Boot Test, MockMvc, and real concurrent integration tests
- Docker and GitHub Actions

## Run Locally

Requirements: Java 21. Maven does not need to be installed because the repository includes Maven Wrapper.

```bash
./mvnw spring-boot:run
```

Local mode uses an in-memory H2 database and a local availability adapter. Data is reset when the application stops.

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- Health: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- Metrics: [http://localhost:8080/actuator/metrics](http://localhost:8080/actuator/metrics)

Every HTTP response includes `X-Correlation-ID`. Supplying the same header in a request preserves it in both the response and structured outcome log, making one request easier to trace without logging bodies or credentials.

## Demonstration Flow

The easiest demonstration uses Swagger UI and follows one controlled lifecycle.

### 1. Create a private draft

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

The API returns `201 Created`, a stable `Location` header, and `DRAFT`. Draft status exists so a customer can review or edit the request before professionals see it.

### 2. Read or edit the latest version

```http
GET /v1/service-requests/{requestId}
```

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

The version is an optimistic-lock value. An outdated version returns `409 STALE_VERSION` instead of silently overwriting a newer edit.

### 3. Publish the request

```http
POST /v1/service-requests/{requestId}/submission
```

Submission moves `DRAFT` to `OPEN`. Repeating an already successful submission is idempotent, which makes client retry after a lost response safe.

### 4. Search bounded open work

```http
GET /v1/service-requests?category=HEATING&page=0&size=20
```

The response is paginated, consistently sorted, and uses a summary projection. It does not expose unnecessary customer detail to the professional search screen.

### 5. Claim the request

```http
POST /v1/service-requests/{requestId}/claim
Content-Type: application/json

{
  "professionalId": "2de5f6b7-51db-45af-a323-c6c26556ed14"
}
```

Availability is checked before the short database transaction begins. The request update and assignment insert then commit together. A database uniqueness rule and optimistic locking guarantee that two concurrent professionals cannot both win; the integration test starts two real threads and verifies one success and one conflict.

## Test and Package

```bash
./mvnw verify
```

The suite covers domain rules, application services, API validation and errors, JPA behavior, concurrent claims, HTTP retry/timeout/circuit-breaker behavior, correlation logging, health, and the Flyway schema.
The current verified suite contains 76 tests with zero failures and zero errors.

Create the deployable JAR:

```bash
./mvnw clean package
```

Build and run the same container shape intended for ECS:

```bash
docker build -t home-service-platform:local .
docker run --rm -p 8080:8080 home-service-platform:local
```

The runtime image uses Java 21, contains only the packaged application, and runs as a non-root user.

## Production Profile

Activate the production profile with `SPRING_PROFILES_ACTIVE=prod`. The profile enables PostgreSQL/Flyway, validates the migrated schema against JPA entities, enables the HTTP availability adapter, requires signed OAuth2 bearer tokens, and disables interactive API documentation unless explicitly requested.

Required runtime values:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL for RDS |
| `DB_USERNAME` | Database user |
| `DB_PASSWORD` | Secret-injected database password |
| `AVAILABILITY_BASE_URL` | URL of the availability provider |
| `JWT_ISSUER_URI` | HTTPS issuer URI used to validate token origin and signature keys |
| `JWT_AUDIENCE` | Audience required in access tokens issued for this API |

Optional values include `DB_MAX_POOL_SIZE`, `DB_MIN_IDLE`, `DB_CONNECTION_TIMEOUT_MS`, `OPENAPI_ENABLED`, and `SWAGGER_UI_ENABLED`.

No production credential belongs in Git. On AWS, non-secret configuration belongs in the ECS task environment and credentials should be injected from Secrets Manager.

## AWS Infrastructure Stage

The project uses a zero-spend validation mode by default. The production target uses ECR, ECS Fargate, an Application Load Balancer, RDS PostgreSQL, Secrets Manager, and CloudWatch. On December 21, 2026, these resources were also created for one explicitly approved, IP-restricted, time-boxed demonstration. That temporary deployment was deleted after evidence capture; the same templates remain independently valid without deployment.

Completed AWS and DevOps evidence includes:

1. one-region selection in `us-west-2` with an existing budget and empty-resource preflight;
2. IAM Identity Center, an SSO CLI profile, always-on MFA, and removal of the initial root CLI session;
3. a non-root Java 21 container build and local health/OpenAPI smoke test;
4. separate CloudFormation templates for the image registry and application infrastructure;
5. successful local `cfn-lint` and AWS `validate-template` checks, plus the same pinned lint step in CI;
6. explicit network, secret, IAM, health-check, logging, alarm, retention, and cleanup decisions;
7. redacted live evidence followed by zero-count inventory verification across the deployed AWS services.

Validate the target templates without provisioning resources:

```bash
aws cloudformation validate-template \
  --template-body file://infra/cloudformation/registry.yaml \
  --profile home-service \
  --region us-west-2

aws cloudformation validate-template \
  --template-body file://infra/cloudformation/application.yaml \
  --profile home-service \
  --region us-west-2
```

These commands validate templates; they do not create stacks. Do not run `create-stack`, `deploy`, ECR image push, or console resource creation without an explicit price review, approval, cleanup deadline, and post-cleanup inventory check.

The detailed decisions, step-by-step validation flow, limitations, and future approval gate are documented in the [AWS infrastructure validation runbook](infra/cloudformation/README.md). The broader trade-offs and gap mapping are documented in the [system design](docs/system-design/README.md).

## Project Screenshots

These images show the temporary end-to-end demonstration. Account-specific URLs,
account identifiers, ARNs, private endpoints, task IPs, and resource identifiers
were redacted before the images were committed. The original raw captures are not
tracked by Git.

### REST API and workflow

Swagger exposes the service-request lifecycle and the concurrency-safe claim command.

![Redacted Swagger UI showing the Home Service Request API](docs/demo-assets/redacted/01-swagger-api-redacted.png)

The open-work query returns a bounded summary projection and preserves a correlation
ID for troubleshooting.

![Swagger response for a successful open service-request search](docs/demo-assets/redacted/02-search-success.png)

The same application health contract is used locally, by the container, and by the
Application Load Balancer.

![Application health response with liveness and readiness groups](docs/demo-assets/redacted/03-health-check.png)

### AWS runtime evidence

The ECS service maintained one healthy Fargate task during the approved time-boxed
demo.

![Redacted ECS service with one running task](docs/demo-assets/redacted/05-ecs-service-redacted.png)

CloudWatch received correlated application logs from the ECS task and made them
queryable without exposing request bodies or credentials.

![Redacted CloudWatch Logs query for the application log group](docs/demo-assets/redacted/07-cloudwatch-logs-redacted.png)

The target group confirmed that the ALB could reach the application on port 8080
and that the health check passed.

![Redacted ALB target group showing one healthy application target](docs/demo-assets/redacted/09-target-health-redacted.png)

The full evidence index, including CloudFormation, ECR, and private RDS validation,
is available in [AWS live-demo evidence](docs/aws-live-demo-evidence.md).
For a presentation-focused English explanation of the business flow, application
design, AWS terminology, screenshots, and verified outcomes, see the
[AWS live-demo presentation](docs/aws-live-demo-presentation.md).
