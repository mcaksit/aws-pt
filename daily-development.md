# Daily Development

## 2026-12-15

### Before Afternoon Training — Personal Development Project Preparation

- Refined the personal demo into a domain-friendly home service request platform that can be explained without specialist industry terminology.
- Documented project goals, success criteria, assumptions, constraints, in-scope capabilities, and explicit exclusions.
- Identified six system actors and described four primary use cases with preconditions, main flows, alternate flows, and postconditions.
- Added repository-native visual diagrams for the design process, actor/use-case relationships, request lifecycle and roadmap, logical architecture, core data model, requirements landscape, and API/event flow.
- Defined 18 prioritized functional requirements with planned verification methods.
- Defined 12 measured non-functional requirements covering availability, latency, workflow timeliness, integrity, resilience, recovery, security, observability, maintainability, delivery, and cost.
- Selected a modular-monolith-first architecture and documented evidence-based criteria for extracting a module into a microservice.
- Explained the responsibility, separation reason, and current deployment choice for request, assignment, scheduling, attachment, notification, operations, and worker components.
- Outlined REST resources, versioned domain events, an application state machine, transactional outbox usage, idempotent consumers, and optimistic concurrency control.
- Documented timeout, retry with backoff and jitter, circuit breaker, bulkhead, dead-letter, graceful-degradation, and compensation strategies.
- Defined persistence, indexing, pagination, query-analysis, transaction-boundary, cloud deployment, CI/CD, security, telemetry, alerting, and runbook expectations.
- Created an incremental seven-phase delivery roadmap from scope definition through production-readiness exercises.
- Mapped each identified development area to concrete future evidence in the project, including Java, Spring Boot, distributed systems, persistence, cloud, DevOps, troubleshooting, and responsible AI-assisted development.
- Recorded project risks, design trade-offs, open architecture decisions, and the definition of done for the scope phase.
- Added a dated learning-resource catalog based on primary standards and official technical documentation.
- Performed documentation checks for whitespace errors, balanced diagram blocks, and restricted names; no issues were found.
- Added a real-life example, design reason, and detailed verification approach to every functional requirement.
- Explained why each entity exists separately and documented the data constraints that defend concurrency, privacy, history, and event integrity.
- Explained why each REST endpoint is modeled as a resource or explicit business command, including authorization, idempotency, concurrency, and error behavior.
- Expanded the verification section with the purpose, limits, and concrete examples of unit, architecture, repository, API, contract, end-to-end, concurrency, load, failure, recovery, and security tests.
- Documented the starting thought process, avoided design traps, failure scenarios, cloud-component reasons, design principles, trade-offs, and presentation-ready project summary.

### Afternoon Scenario-Based Training

- Attended the scheduled afternoon technical training session.
- Worked through scenario-based questions covering microservice migration, distributed transactions, reliable messaging, event ordering, resilience, security, concurrency control, observability, and production troubleshooting.
- Discussed how to decide between a modular monolith and microservices rather than treating service decomposition as a default starting point.
- Reviewed failure scenarios involving duplicate delivery, lost events, cascading failures, unavailable dependencies, retry storms, and out-of-order processing.
- Examined transaction and messaging patterns including transactional outbox, idempotent consumers, sagas, change data capture, and delivery semantics.
- Reviewed circuit breakers, bulkheads, timeouts, retries with exponential backoff and jitter, and non-blocking retry strategies.
- Discussed partitioning, ordering guarantees, parallel consumers, message sequencing, resequencing, and logical clocks.
- Reviewed broken access control, object-level authorization, method security, security-filter architecture, API rate limiting, suspicious-activity logging, and monitoring.
- Compared optimistic and pessimistic database locking and connected the trade-offs to concurrent request-claim and scheduling scenarios.
- Reviewed distributed tracing, context propagation, application metrics, structured logging, and correlation across synchronous and asynchronous flows.

### Afternoon Training Resources

#### 1. Monolith to Microservices Migration

- [Decomposing Monoliths into Microservices](https://docs.aws.amazon.com/prescriptive-guidance/latest/modernization-decomposing-monoliths/)
- [Strangler Fig Pattern](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/strangler-fig.html)
- [Database per Service Pattern](https://microservices.io/patterns/data/database-per-service.html)

#### 2. Reliable Messaging and Distributed Transactions

- [Apache Kafka Documentation and Delivery Semantics](https://kafka.apache.org/documentation/)
- [Transactional Outbox Pattern](https://microservices.io/patterns/data/transactional-outbox.html)
- [Idempotent Consumer Pattern](https://microservices.io/patterns/communication-style/idempotent-consumer.html)
- [Saga Pattern](https://microservices.io/patterns/data/saga.html)
- [Debezium Outbox Event Router](https://debezium.io/documentation/reference/stable/transformations/outbox-event-router.html)
- [Spring Kafka Sending Messages and Request Reply](https://docs.spring.io/spring-kafka/reference/kafka/sending-messages.html)

#### 3. Resilience Fault Tolerance and Cascading Failures

- [Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/)
- [Resilience4j Circuit Breaker Bulkhead Retry and Timeout](https://resilience4j.readme.io/docs/getting-started)
- [Resilience4j Spring Boot Integration](https://resilience4j.readme.io/docs/getting-started-3)
- [Timeouts Retries and Backoff with Jitter](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/)

#### 4. Event Ordering and Parallel Event Processing

- [Apache Kafka Partitioning and Ordering](https://kafka.apache.org/documentation/)
- [Message Sequence Pattern](https://www.enterpriseintegrationpatterns.com/patterns/messaging/MessageSequence.html)
- [Resequencer Pattern](https://www.enterpriseintegrationpatterns.com/patterns/messaging/Resequencer.html)
- [Spring Kafka Non-Blocking Retries](https://docs.spring.io/spring-kafka/reference/retrytopic.html)
- [Logical Clocks Lamport Clock and Vector Clock](https://people.cs.rutgers.edu/pxk/classes/417/notes/logical-clocks.html)

#### 5. Microservices Security and Broken Access Control

- [OWASP Broken Access Control](https://top10.owasp.org/2025/A01_2025-Broken_Access_Control/)
- [OWASP Broken Object Level Authorization](https://api-security.owasp.org/editions/2023/en/0xa1-broken-object-level-authorization/)
- [OWASP Authorization Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html)
- [Spring Security Method Security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)

#### 6. API Security Rate Limiting and Suspicious Activity Detection

- [OWASP Unrestricted Resource Consumption](https://api-security.owasp.org/editions/2023/en/0xa4-unrestricted-resource-consumption/)
- [Spring Cloud Gateway RequestRateLimiter](https://docs.spring.io/spring-cloud-gateway/reference/spring-cloud-gateway-server-webflux/gatewayfilter-factories/requestratelimiter-factory.html)
- [OWASP Logging Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Logging_Cheat_Sheet.html)
- [OWASP Security Logging and Monitoring](https://devguide.owasp.org/en/04-design/02-web-app-checklist/09-logging-monitoring/)

#### 7. Database Concurrency Control and Optimistic Locking

- [Optimistic Locking in JPA](https://www.baeldung.com/jpa-optimistic-locking)
- [Pessimistic Locking in JPA](https://www.baeldung.com/jpa-pessimistic-locking)
- [Hibernate Official Documentation](https://docs.hibernate.org/stable/core/userguide/html_single/)

#### 8. Spring Security Architecture and Custom Security Filters

- [Spring Security Filter Chain Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Spring Security Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html)
- [Custom Security Filter](https://www.baeldung.com/spring-security-custom-filter)
- [OncePerRequestFilter](https://www.baeldung.com/spring-onceperrequestfilter)

#### 9. Observability Distributed Tracing and Performance Monitoring

- [Spring Boot Observability](https://docs.spring.io/spring-boot/reference/actuator/observability.html)
- [Spring Boot Distributed Tracing](https://docs.spring.io/spring-boot/reference/actuator/tracing.html)
- [Spring Boot Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html)
- [OpenTelemetry Traces](https://opentelemetry.io/docs/concepts/signals/traces/)
- [OpenTelemetry Context Propagation](https://opentelemetry.io/docs/concepts/context-propagation/)

### Next Steps

- Continue recording daily training attendance, scenario topics, takeaways, and supporting resources separately from personal project development.
- Review and accept or revise the scope, measurable targets, and service boundaries before implementation.
- Create architecture decision records for the modular deployment model, messaging topology, workflow coordination, identity, and observability stack.
- Convert the functional requirements and primary use cases into a prioritized implementation backlog with acceptance criteria.
- Begin Phase 1 with domain modeling, application-state transitions, validation, exception handling, and focused unit tests.

## 2026-12-16

### Before Afternoon Training — System Design Study

- Continued studying the system-design README prepared on the previous day for the Home Service Request Platform.
- Reviewed the problem statement, actors, functional and non-functional requirements, use cases, request lifecycle, logical architecture, and key data model.
- Revisited why the project starts as a modular monolith, how its module boundaries are defined, and when a future microservice extraction could be justified.
- Studied the reasoning behind the REST endpoints, domain events, transaction boundaries, failure-handling decisions, cloud deployment model, observability plan, and verification strategy.
- Focused on being able to explain the design decisions and their real-life examples before beginning implementation.
- No application source code, configuration, or system-design files were modified during this study period.

### Afternoon Training — AWS Cloud, Deployment and Production Best Practices

- Attended the scheduled afternoon technical training session and worked through scenario-based AWS and production-readiness topics.
- Reviewed AWS pricing models, pay-as-you-go costs, provisioned capacity, idle-resource costs, and practical cost-optimization decisions.
- Studied VPC networking, public and private subnets, EC2-to-RDS connectivity, security groups, network ACLs, and service-to-service network security.
- Reviewed application configuration and secret management with environment variables, Parameter Store, Secrets Manager, and ECS task and execution roles.
- Examined database-credential rotation, encryption-key rotation, HikariCP pool sizing, soft eviction, connection leaks, and pool-exhaustion scenarios.
- Reviewed container delivery pipelines using source control, build automation, image registries, deployment services, ECS, and workflow orchestration.
- Studied database schema versioning, migration validation, backward-compatible changes, the expand-and-contract pattern, blue/green deployment, and zero-downtime releases.
- Reviewed distributed caching with cache-aside, fallback behavior, replication, Multi-AZ deployment, and automatic failover.
- Worked through production-troubleshooting scenarios involving failed deployments, incorrect configuration, IAM permissions, network reachability, health checks, logs, audit trails, and resource exhaustion.
- No application source code, configuration, or system-design files were changed; this entry only records the day's study and training activities.

### Afternoon Training Resources

#### 1. AWS Pricing Models and Cost Optimization

- [How AWS Pricing Works](https://docs.aws.amazon.com/whitepapers/latest/how-aws-pricing-works/welcome.html)
- [AWS Pricing Calculator](https://calculator.aws/)
- [AWS Cost Optimization Pillar](https://docs.aws.amazon.com/wellarchitected/latest/cost-optimization-pillar/welcome.html)

#### 2. AWS Networking, Service Communication and Network Security

- [Connect EC2 to an RDS Database](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/tutorial-connect-ec2-instance-to-rds-database.html)
- [Configure Security Groups for EC2 and RDS](https://docs.aws.amazon.com/AWSEC2/latest/UserGuide/tutorial-ec2-rds-option3.html)
- [Control Subnet Traffic with Network ACLs](https://docs.aws.amazon.com/vpc/latest/userguide/vpc-network-acls.html)

#### 3. Application Configuration, Secrets Management and ECS IAM Roles

- [ECS Secrets Management Best Practices](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/security-secrets-management.html)
- [Injecting Secrets into ECS Tasks](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/specifying-sensitive-data-tutorial.html)
- [Best Practices for IAM Roles in ECS](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/security-iam-roles.html)
- [Integrate AWS Secrets Manager in Spring Boot](https://www.baeldung.com/spring-boot-integrate-aws-secrets-manager)

#### 4. Credential Rotation and HikariCP Connection Pool Management

- [Automatic Database Credential Rotation](https://docs.aws.amazon.com/secretsmanager/latest/userguide/rotate-secrets_turn-on-for-db.html)
- [AWS KMS Key Rotation](https://docs.aws.amazon.com/kms/latest/developerguide/rotate-keys.html)
- [HikariCP JMX Monitoring and Soft Eviction](https://github.com/brettwooldridge/HikariCP/wiki/MBean-(JMX)-Monitoring-and-Management)
- [HikariCP Pool Sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing)
- [Spring Boot Actuator Connection Pool Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html#actuator.metrics.supported.jdbc)

#### 5. AWS CI/CD Pipelines and Workflow Orchestration

- [End-to-End ECS Deployment Pipeline](https://docs.aws.amazon.com/codepipeline/latest/userguide/ecs-cd-pipeline.html)
- [Continuous Delivery for Containers with CodePipeline and ECS](https://aws.amazon.com/blogs/compute/set-up-a-continuous-delivery-pipeline-for-containers-using-aws-codepipeline-and-amazon-ecs/)
- [AWS Step Functions Getting Started](https://docs.aws.amazon.com/step-functions/latest/dg/getting-started.html)

#### 6. Database Schema Versioning and Zero-Downtime Deployment

- [Getting Started with Flyway](https://documentation.red-gate.com/flyway/getting-started-with-flyway)
- [Flyway Validate Command](https://www.red-gate.com/hub/product-learning/flyway/flyways-validate-command-explained-simply/)
- [Parallel Change](https://martinfowler.com/bliki/ParallelChange.html)
- [Spring Boot Database Migration with Flyway and Liquibase](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
- [Amazon RDS Blue/Green Deployments](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/blue-green-deployments.html)

#### 7. Distributed Caching, Replication and Fault Tolerance

- [Caching Challenges and Strategies](https://aws.amazon.com/builders-library/caching-challenges-and-strategies/)
- [ElastiCache Multi-AZ and Automatic Failover](https://docs.aws.amazon.com/AmazonElastiCache/latest/dg/AutoFailover.html)
- [Cache-Aside Pattern](https://learn.microsoft.com/en-us/azure/architecture/patterns/cache-aside)

#### 8. AWS Deployment and Production Troubleshooting

- [Troubleshoot Failed ECS Deployments](https://repost.aws/knowledge-center/ecs-troubleshoot-failed-deployments)
- [Troubleshoot ECS Environment Variable Issues](https://repost.aws/knowledge-center/ecs-task-environment-variables)
- [Monitor ECS with CloudWatch Logs](https://repost.aws/knowledge-center/ecs-cloudwatch-logs-monitor)
- [VPC Reachability Analyzer](https://docs.aws.amazon.com/vpc/latest/reachability/what-is-reachability-analyzer.html)
- [Analyze CloudTrail Logs with CloudWatch Logs Insights](https://repost.aws/knowledge-center/cloudwatch-logs-analyze)

### Next Steps

- Record the 2026-12-17 training activities as a separate daily entry.
- Convert the approved system design into a prioritized development backlog with acceptance criteria.
- Begin implementation from the domain model and lifecycle rules after the backlog is reviewed.

## 2026-12-17

### Before Afternoon Training — Initial Project Implementation

- Started implementation from the approved system design while keeping the modular-monolith-first approach.
- Added the Spring Data JPA and Bean Validation foundations and configured an in-memory H2 database for local development only.
- Established a consistent code-documentation standard using class descriptions, `@author Mehmet Aksit`, `@since 2026-12-17`, and comments that explain design reasons rather than restating the code.
- Created the initial identity model with `User` and `UserRole`, keeping authentication credentials outside the business database.
- Created the `ServiceRequest` aggregate with service categories, an explicit lifecycle, controlled state transitions, technical timestamps, and optimistic locking.
- Documented why JPA lifecycle callbacks such as `@PrePersist` and `@PreUpdate` are used and explained the real-life meaning of enum values.
- Created the `Assignment` domain model so claim and release history is preserved instead of overwriting one professional field on the request.
- Added a database-level safeguard that permits only one active assignment for a service request while retaining released assignment history.
- Introduced repository ports and JPA adapters so application logic depends on abstractions rather than directly on Spring Data infrastructure.
- Implemented the transactional request-claim use case: an open request becomes assigned and its assignment record is stored in the same transaction.
- Added explicit not-found and not-available failures, including the concurrent case where two professionals attempt to claim the same request.
- Added domain, application, and persistence tests covering lifecycle rules, assignment behavior, orchestration, and the single-active-assignment constraint.
- Kept each infrastructure, domain, documentation, refactoring, and use-case change in a separate focused commit.
- Tests were written but could not be executed in the current environment because neither Maven nor Maven Wrapper was available.
- REST controllers, Swagger/OpenAPI, scheduling, notifications, and other modules were intentionally left outside today's implementation scope.

### Afternoon Training — Java Backend Engineering, Spring Boot Internals and Production System Design

- Attended the scheduled afternoon training session and worked through scenario-based Java backend and production-system topics.
- Reviewed live-coding problem-solving patterns including arrays, hash maps, two pointers, sliding windows, binary search, stacks, queues, trees, graphs, dynamic programming, and Big O analysis.
- Studied Spring internals including the IoC container, dependency injection, bean lifecycle, `ApplicationContext`, component scanning, auto-configuration, AOP proxies, and application startup.
- Reviewed production troubleshooting through root-cause analysis, distributed tracing, centralized logging, metrics, thread dumps, latency investigation, memory leaks, CPU utilization, and cascading failures.
- Examined race conditions, lost updates, deadlocks, transaction isolation and propagation, optimistic and pessimistic locking, distributed coordination, sagas, and idempotency.
- Studied Spring Security internals including the security filter chain, authentication manager and providers, user details, security context, authorization, JWT, OAuth 2.0, and role-based access control.
- Reviewed large-scale and batch-processing options using chunking, partitioning, parallel processing, backpressure, AWS Batch, object storage, serverless functions, workflow orchestration, and managed ETL services.
- Examined connection-pool sizing, pool exhaustion, connection leaks, timeout configuration, slow queries, database connection limits, metrics, and managed database proxy options.
- Connected the concurrency and transaction topics to the morning implementation of optimistic locking, a single active assignment, and the transactional request-claim use case.

### Afternoon Training Resources

#### 1. Live Coding, Data Structures and Algorithms

- [NeetCode 150](https://neetcode.io/practice/practice/neetcode-150)
- [LeetCode Top Interview 150](https://leetcode.com/studyplan/top-interview-150/)
- [Tech Interview Handbook Coding Interview Study Plan](https://www.techinterviewhandbook.org/coding-interview-study-plan/)

#### 2. Spring Boot Internals and Spring Framework Architecture

- [SpringApplication and Startup Lifecycle](https://docs.spring.io/spring-boot/reference/features/spring-application.html)
- [Custom Auto-Configuration in Spring Boot](https://www.baeldung.com/spring-boot-custom-auto-configuration)
- [Introduction to the Spring IoC Container](https://www.baeldung.com/inversion-control-and-dependency-injection-in-spring)
- [Spring Bean Lifecycle](https://www.baeldung.com/spring-bean-lifecycle)

#### 3. Microservices Production Troubleshooting and Observability

- [Google SRE Effective Troubleshooting](https://sre.google/sre-book/effective-troubleshooting/)
- [OpenTelemetry Java Getting Started](https://opentelemetry.io/docs/languages/java/getting-started/)
- [Spring Boot Production-Ready Actuator Features](https://docs.spring.io/spring-boot/reference/actuator/index.html)
- [Google SRE Addressing Cascading Failures](https://sre.google/sre-book/addressing-cascading-failures/)

#### 4. Concurrency Control and Distributed Transactions

- [Spring Transaction Propagation and Isolation](https://www.baeldung.com/spring-transactional-propagation-isolation)
- [Optimistic Locking in JPA](https://www.baeldung.com/jpa-optimistic-locking)
- [Pessimistic Locking in JPA](https://www.baeldung.com/jpa-pessimistic-locking)
- [AWS Saga Orchestration and Semantic Locking](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/saga-orchestration.html)
- [Idempotent Consumer Pattern](https://microservices.io/patterns/communication-style/idempotent-consumer.html)

#### 5. Spring Security Internals, Authentication and Authorization

- [Spring Security Filter Chain Architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Spring Security Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html)
- [Spring Security Request Authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html)
- [JWT Authentication and Authority Mapping](https://www.baeldung.com/spring-security-map-authorities-jwt)

#### 6. Large-Scale Data Processing and Batch Processing on AWS

- [Processing Large-Scale CSV Data with Step Functions](https://docs.aws.amazon.com/step-functions/latest/dg/tutorial-map-distributed.html)
- [Large-Scale Processing with Limited Downstream Capacity](https://aws.amazon.com/blogs/publicsector/efficient-large-scale-serverless-data-processing-for-slow-downstream-systems/)
- [AWS Batch and Fargate Getting Started](https://docs.aws.amazon.com/batch/latest/userguide/getting-started-fargate.html)
- [ETL Pipelines with Step Functions and AWS Glue](https://aws.amazon.com/blogs/big-data/build-efficient-etl-pipelines-with-aws-step-functions-distributed-map-and-redrive-feature/)
- [Spring Batch Scaling and Parallel Processing](https://docs.spring.io/spring-batch/reference/scalability.html)

#### 7. Database Connection Pool Management and Troubleshooting

- [Troubleshooting Connection Pool Exhaustion in Spring Boot](https://builder.aws.com/content/3KJgaElEHQNfjNyolZ9ZDwr8XaR/the-database-was-healthy-the-application-ran-out-of-connections)
- [HikariCP Pool Sizing](https://github.com/brettwooldridge/HikariCP/wiki/About-Pool-Sizing)
- [HikariCP FAQ and Troubleshooting](https://github.com/brettwooldridge/HikariCP/wiki/FAQ)
- [Spring Boot DataSource and HikariCP Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html#actuator.metrics.supported.jdbc)
- [Troubleshooting Amazon RDS Connection Issues](https://repost.aws/knowledge-center/rds-cannot-connect)

### Plan for 2026-12-18

- Add Maven Wrapper or provide a usable Maven runtime, then execute the complete test suite before extending the application.
- Fix any compilation, mapping, or test issues discovered by the first full build.
- Add the first REST adapter for claiming a service request without exposing JPA entities directly.
- Define request and response DTOs with input validation and clear API examples.
- Map application failures to consistent HTTP responses, including `404 Not Found`, `409 Conflict`, and validation errors.
- Add OpenAPI documentation and Swagger UI after the first endpoint exists, so the generated documentation demonstrates a real workflow.
- Add controller and integration tests for the successful claim, unknown request, invalid state, and concurrent-claim responses.
- Keep the next implementation increment limited to the claim API; scheduling, attachment processing, and notifications remain later phases.

## 2026-12-18

### Before Afternoon Training — First Claim API Vertical Slice

- Installed a Java 21 and Maven-capable local toolchain without lowering the project's Java target.
- Added Maven Wrapper so contributors and CI can use the same Maven version through `./mvnw` without requiring a separate Maven installation.
- Ran the previously written domain, application, persistence, and application-context tests for the first time on Java 21; all 18 existing tests passed.
- Added `POST /v1/service-requests/{requestId}/claim` as the first REST adapter, matching the explicit business-command endpoint defined in the system design.
- Added validated request and response DTOs so the HTTP contract does not expose JPA entities or persistence-only fields.
- Kept the professional identifier explicit for the initial API exercise and documented that a later security phase will obtain it from the authenticated principal.
- Added a consistent, user-safe API error contract with UTC timestamp, HTTP status, stable error code, request path, correlation ID, optional trace ID, and field violations.
- Mapped unknown requests to `404 REQUEST_NOT_FOUND`, unavailable or concurrently claimed requests to `409 REQUEST_ALREADY_CLAIMED`, and invalid input to structured `400` responses.
- Added Springdoc OpenAPI and Swagger UI using a Spring Boot 3.5-compatible release and documented the claim operation, validation, schemas, and expected responses.
- Exposed interactive documentation at `/swagger-ui.html` and machine-readable OpenAPI JSON at `/v3/api-docs`.
- Added five web-layer tests for successful claims, not-found responses, conflicts, field validation, and malformed identifiers.
- Added a full integration test that exercises HTTP, application orchestration, transaction handling, JPA adapters, and H2 persistence in one workflow.
- Added an integration assertion that verifies the claim endpoint is present in the generated OpenAPI document.
- Ran the complete Java 21 test suite after all changes: 25 tests passed with zero failures and zero errors.
- Updated the root README with Maven Wrapper commands, the implemented API slice, local database behavior, and Swagger/OpenAPI links.
- Kept build tooling, REST adapter, error contract, OpenAPI documentation, tests, and README updates in separate focused commits.

### Additional Implementation After the Training Session

- Used the remaining development time after the training session ended earlier than planned to implement one additional, bounded system-design requirement.
- Added `POST /v1/service-requests` so a customer can start a repair request as an editable draft.
- Kept creation separate from submission: a newly created request remains `DRAFT` and is not yet available for professionals to claim.
- Added an application command and transactional use case so the web layer remains independent from domain orchestration and persistence details.
- Added validated HTTP request and response DTOs rather than exposing the JPA entity directly.
- Returned `201 Created` with a `Location` header pointing to the new request resource, following the API contract documented in the system design.
- Kept `customerId` as temporary request input and documented that authentication will later supply it from the signed-in principal.
- Added Swagger descriptions and realistic examples for the request category, problem description, and general service area.
- Added application, controller, integration, validation, malformed-enum, persistence-flow, and OpenAPI tests for the new endpoint.
- Ran the complete Java 21 test suite: 31 tests passed with zero failures and zero errors.
- Kept the feature implementation and its tests in separate focused commits.

> The detailed afternoon training topics and learning resources will be appended separately when the training notes are available.

## 2026-12-19

### Weekend Personal Development

December 19 was a weekend day with no scheduled training. I do not normally plan implementation work for weekends, but I wanted to complete the current service-request API increment and leave the repository at a clear stopping point before the next development phase.

- Closed the completed December 18 development record in its own documentation commit before starting new work.
- Reviewed the system-design API sequence and selected `GET /v1/service-requests/{requestId}` as the next bounded vertical slice.
- Moved `ServiceRequestNotFoundException` from the assignment module to the request module because request lookup failures are shared by claim and read use cases.
- Added a read-only application service for retrieving one request by its stable identifier.
- Added `GET /v1/service-requests/{requestId}` with documented `200`, `400`, and `404` responses.
- Reused the existing response DTO and shared error contract instead of exposing the JPA entity or creating inconsistent error shapes.
- Documented that authentication-based ownership checks and professional-view field redaction belong to the later security increment.
- Added application tests for successful and missing lookups.
- Added controller tests for successful reads, unknown requests, and malformed UUID values.
- Added an H2 integration test for reading a persisted request and an OpenAPI assertion for the new operation.
- Ran the complete Java 21 test suite: 37 tests passed with zero failures and zero errors.
- Kept module refactoring, feature implementation, and test coverage in separate focused commits.

### Additional Morning Implementation — Versioned Draft Editing

- Continued with `PATCH /v1/service-requests/{requestId}`, the next bounded endpoint in the system-design API sequence.
- Added a domain method that changes only customer-editable draft fields and prevents generic updates from changing ownership or lifecycle status.
- Added a dedicated domain exception for attempts to edit a request after it leaves `DRAFT` state.
- Added an application command carrying the request ID, editable fields, and the version last observed by the client.
- Added a transactional update use case that compares the client version with the current entity version before applying changes.
- Kept JPA `@Version` as the final database-level safeguard for updates that race after the application-level version check.
- Added `PATCH /v1/service-requests/{requestId}` with validation and Swagger examples.
- Added `409 STALE_VERSION` for outdated edits and `422 INVALID_STATE_TRANSITION` for edits after submission.
- Added domain, application, controller, validation, H2 integration, stale-update, and OpenAPI tests.
- Verified with a real persistence flow that the first update increments the version and a repeated request using the old version is rejected.
- Ran the complete Java 21 test suite: 47 tests passed with zero failures and zero errors.
- Kept domain/application behavior, REST exposure, and tests in separate focused commits.

### Additional Weekend Implementation — Focused Workflow Completion

- Rechecked the system design against the identified development gaps and reduced the implementation target to one explainable journey: create, read or edit, submit, search, and claim.
- Kept the architecture as a modular monolith and represented service-communication knowledge through one focused availability boundary instead of introducing multiple deployable services.
- Updated the system-design visuals, requirements, data model, API outline, failure scenarios, AWS deployment view, verification plan, and gap traceability around the focused scope.
- Implemented `POST /v1/service-requests/{requestId}/submission` as an explicit business command rather than allowing clients to set lifecycle status directly.
- Made repeated submission safe: an already-open request stays open and preserves its original submission timestamp.
- Added `submittedAt` to the response model and mapped invalid lifecycle transitions to the shared `422 INVALID_STATE_TRANSITION` error contract.
- Added `GET /v1/service-requests?category=PLUMBING&page=0&size=20` for professional discovery of open work.
- Used a Spring Data projection so the search selects only request ID, category, broad area, and creation time instead of loading or exposing the complete entity.
- Added bounded pagination, stable sorting, and a database index covering status, category, and creation time.
- Added application, repository, controller, integration, OpenAPI, pagination, redaction, and query-behavior tests for submission and search.
- Introduced `ProfessionalAvailabilityPort` so claim orchestration depends on an application-owned contract rather than a concrete HTTP client.
- Split claim orchestration from `ClaimServiceRequestTransaction`, ensuring a remote-capable availability check completes before the local database transaction starts.
- Added a local availability adapter so Swagger demonstrations remain self-contained while preserving the same port for a later HTTP adapter.
- Added a clear `409 PROFESSIONAL_NOT_AVAILABLE` response and verified that an unavailable professional never reaches persistence.
- Ran the complete Java 21 test suite after the availability-boundary change: 61 tests passed with zero failures and zero errors.
- Kept system-design alignment, submission, search, API-documentation alignment, and transaction-boundary work in separate focused commits.

### Next Development Steps After Saturday

1. Add the HTTP availability adapter with explicit connect and read timeouts.
2. Apply bounded retry only to the idempotent availability read and protect repeated failures with a circuit breaker.
3. Add a real simultaneous-claim integration test to prove one winner at the HTTP/application/database boundary.
4. Add correlation propagation, structured request-outcome logging, Actuator health, and focused metrics.
5. Prepare versioned PostgreSQL migrations and a production database profile while keeping H2 for fast local tests.
6. Package the application as a container, add repeatable CI verification, and document the complete Swagger demo flow.
7. Leave AWS resource connection, environment-specific secrets, deployment, dashboards, alarms, and final smoke testing as the final infrastructure stage.

## 2026-12-21

### Monday Personal Project Development — Production Readiness

- Continued from the focused Saturday implementation and completed the remaining application-side production-readiness work before the AWS deployment stage.
- Added an HTTP implementation of the professional-availability boundary while preserving local mode for a self-contained Swagger demonstration.
- Configured explicit connect and read timeouts so an unavailable dependency cannot hold application threads indefinitely.
- Applied bounded retry only to the idempotent availability read; the claim write is deliberately never retried.
- Added a circuit breaker that stops repeated calls to a failing availability provider and returns the existing `503 AVAILABILITY_SERVICE_UNAVAILABLE` contract.
- Verified the HTTP boundary with integration scenarios for a successful response, temporary failures followed by recovery, timeout, and an open circuit that rejects calls without contacting the provider.
- Added a real concurrent-claim integration test using two threads and separate Spring transactions.
- Verified that simultaneous professionals produce exactly one successful assignment and one conflict, while the database contains one active assignment and the request ends in `ASSIGNED` state.
- Added `X-Correlation-ID` generation and propagation for all HTTP requests and reused the same identifier in error responses and request-outcome logs.
- Kept operational logs safe by recording method, path, status, duration, and correlation context without request bodies, query values, passwords, or authorization data.
- Exposed focused Actuator health, info, and metrics endpoints, including readiness and liveness probes suitable for container health checks.
- Added PostgreSQL and Flyway support without removing the fast in-memory H2 local workflow.
- Created the first versioned migration for users, service requests, assignments, lifecycle constraints, uniqueness protection, and query indexes.
- Added a production profile that receives database and external-service values from the runtime environment, uses Flyway for schema ownership, and makes Hibernate validate rather than generate the schema.
- Added an integration test that runs the versioned migration in PostgreSQL compatibility mode and verifies that Hibernate entities match the migrated schema.
- Added a multi-stage Java 21 Dockerfile and a minimal non-root runtime image definition for the later ECS Fargate deployment.
- Added a GitHub Actions workflow that runs the Java 21 Maven verification process on main-branch pushes and pull requests.
- Reworked the root README into an end-to-end project guide covering architecture decisions, local startup, Swagger demonstration order, concurrency behavior, production configuration, container commands, and the remaining AWS stage.
- Ran the complete Java 21 verification and packaging process: 70 tests passed with zero failures and zero errors, and the executable application JAR was created successfully.
- Started Docker Desktop and successfully built the multi-stage `home-service-platform:local` image from a clean Java 21 container environment.
- Ran the image as a temporary container and verified that `/actuator/health` returned `UP`, the OpenAPI contract was reachable, and the runtime process used the non-root `app` user.
- Installed AWS CLI v2 and completed a read-only deployment preflight; no AWS profile, region, or account session was configured yet, so cloud resource creation remains blocked until authentication is selected.
- Kept the ECR push pending until an authenticated AWS account and target region are confirmed.
- Kept observability, PostgreSQL migration, container packaging, CI, documentation, and daily-development work in separate explanatory commits.

### Plan for Tuesday — Final AWS Connection and Deployment

1. Provision or confirm the minimum AWS resources: ECR, RDS PostgreSQL, ECS Fargate, Application Load Balancer, Secrets Manager, and CloudWatch.
2. Build the prepared Docker image, tag it, authenticate to ECR, and push the immutable image version.
3. Store the RDS credential in Secrets Manager and configure the ECS task with the `prod` profile, database URL, secret references, and availability-provider URL.
4. Configure security groups so only the load balancer reaches the application and only the ECS service reaches RDS.
5. Deploy the ECS service and use `/actuator/health` for load-balancer health checks and deployment verification.
6. Confirm that Flyway applies the V1 schema to RDS and that Hibernate validation succeeds at application startup.
7. Route container logs to CloudWatch, confirm correlation IDs are searchable, and add a small health/error dashboard and alarm.
8. Run the complete create, edit, submit, search, and claim smoke test against the deployed URL.
9. Rehearse the short project explanation using the system-design decisions, Swagger flow, concurrency proof, failure behavior, and AWS deployment evidence.
