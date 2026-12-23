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

### Afternoon Training Curriculum — Verbatim Source

# Advanced Java, Microservices Reliability & AWS Scalability

## 1. Database Query Optimization & SQL Performance Tuning
*SQL Indexing, Composite Indexes, Execution Plans, EXPLAIN ANALYZE, Query Optimization, Join Strategies, N+1 Query Problem.*

- [Use The Index, Luke – SQL Indexing & Performance Tuning Guide](https://use-the-index-luke.com/)
- [PostgreSQL – Understanding Query Execution Plans with EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html)
- [Vlad Mihalcea – N+1 Query Problem with JPA and Hibernate](https://vladmihalcea.com/n-plus-1-query-problem/)

## 2. Idempotency, Distributed Transactions & Payment Reliability
*Idempotency Key Generation, Key Uniqueness & Scope, Duplicate Transaction Prevention, Safe Retries, Exactly-Once Processing, Unknown Transaction Status, Payment Reconciliation.*

- [AWS Builders' Library – Making Retries Safe with Idempotent APIs](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/)
- [AWS – Making Mutating Operations Idempotent](https://docs.aws.amazon.com/wellarchitected/latest/framework/rel04-bp04.html)
- [AWS Builder Center – Idempotency in Production Systems](https://builder.aws.com/content/3JTS8Vw9Psr9V08BRr9LSruTtev/backend-engineer-must-know-interview-concepts-for-production-series-part-1-idempotency-on-aws)
- [Cybersource – Payment Transaction Timeout & Recovery Guide](https://developer.cybersource.com/docs/cybs/en-us/payments/developer/gpn/rest/payments/payments-intro/timeouts-intro.html)

## 3. JVM Internals & Memory Management
*Heap, Stack, Metaspace, Native Memory, Object Allocation, Garbage Collection, GC Roots, G1GC, ZGC, Memory Leaks, OutOfMemoryError.*

- [Baeldung – JVM Run-Time Data Areas](https://www.baeldung.com/java-jvm-run-time-data-areas)
- [Baeldung – Java Memory Beyond the Heap](https://www.baeldung.com/java-memory-beyond-heap)
- [Oracle – Java 21 Garbage Collection Tuning Guide](https://docs.oracle.com/en/java/javase/21/gctuning/)
- [Oracle – Troubleshooting Java Memory Leaks](https://docs.oracle.com/en/java/javase/21/troubleshoot/troubleshooting-memory-leaks.html)

## 4. Java 21 Features & Virtual Thread Internals
*Project Loom, Virtual vs. Platform Threads, Carrier Threads, Thread Scheduling, Mounting & Unmounting, Pinning, Stack Memory, Record Patterns, Pattern Matching for Switch, Sequenced Collections, Generational ZGC, Structured Concurrency (Preview).*

- [Oracle – Inside Java 21: New Features Explained](https://blogs.oracle.com/javamagazine/java-inside-21-features/)
- [Oracle – Virtual Threads: An Adoption Guide](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html)
- [Oracle – Significant Changes in Java 21](https://docs.oracle.com/en/java/javase/21/migrate/significant-changes-jdk-release.html)
- [OpenJDK – JEP 444: Virtual Threads (Implementation & Memory Internals)](https://openjdk.org/jeps/444)

## 5. Circuit Breaker Pattern & Microservices Resilience
*Closed, Open & Half-Open States, Sliding Window, Failure Rate Threshold, Slow Call Threshold, Circuit Breaker Placement, Fallback, Retry, Timeout, Bulkhead.*

- [AWS – Circuit Breaker Design Pattern](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/circuit-breaker.html)
- [Resilience4j – Circuit Breaker Internal Mechanism](https://resilience4j.readme.io/docs/circuitbreaker)
- [Baeldung – Guide to Resilience4j with Spring Boot](https://www.baeldung.com/spring-boot-resilience4j)
- [Spring – Circuit Breaker Implementation Tutorial](https://spring.io/guides/gs/cloud-circuit-breaker/)

## 6. AWS Scalability, Sudden Traffic Spikes & Overload Protection
*Horizontal & Vertical Scaling, ECS Auto Scaling, Load Balancing, Rate Limiting, Throttling, Load Shedding, CloudFront, Caching, SQS Buffering, Backpressure, Graceful Degradation.*

- [AWS – Optimizing Amazon ECS Service Auto Scaling](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/capacity-autoscaling-best-practice.html)
- [AWS Builders' Library – Using Load Shedding to Avoid Overload](https://aws.amazon.com/builders-library/using-load-shedding-to-avoid-overload/)
- [AWS – Request Throttling & Traffic Spike Management](https://docs.aws.amazon.com/wellarchitected/2025-02-25/framework/rel_mitigate_interaction_failure_throttle_requests.html)
- [AWS – Fail Fast and Limit Queues](https://docs.aws.amazon.com/wellarchitected/latest/framework/rel05-bp04.html)
- [AWS – Flatten Demand Peaks with Caching, Buffering and Scaling](https://docs.aws.amazon.com/wellarchitected/latest/framework/sus03-bp02.html)

## 7. AWS Scheduled Events & Task Automation
*Amazon EventBridge Scheduler, Cron Expressions, Rate Expressions, One-Time Schedules, Scheduled ECS Tasks, Lambda, IAM Execution Roles, Retry Policies, Dead Letter Queues.*

- [AWS – Getting Started with EventBridge Scheduler](https://docs.aws.amazon.com/scheduler/latest/UserGuide/getting-started.html)
- [AWS – Scheduling Amazon ECS Tasks with EventBridge](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/tasks-scheduled-eventbridge-scheduler.html)
- [AWS – Scheduling Lambda Functions with EventBridge](https://docs.aws.amazon.com/lambda/latest/dg/with-eventbridge-scheduler.html)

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

### Before Afternoon Training — Production Readiness and Cost-Safe AWS Preparation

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
- Installed AWS CLI v2 and initially completed a read-only deployment preflight before configuring authentication; at that checkpoint no AWS profile, region, or account session existed, so cloud resource creation correctly remained blocked.
- Initially kept the ECR push pending until an authenticated AWS account and target region were confirmed, then deliberately left it unperformed after selecting the zero-spend validation path.
- Kept observability, PostgreSQL migration, container packaging, CI, documentation, and daily-development work in separate explanatory commits.

### AWS Account Safety, Region and IAM Identity Center Setup

The first AWS session was used only to establish a safe human-access path and confirm cost controls. No application infrastructure was provisioned during this setup. Account IDs, email addresses, Identity Center instance IDs, and the private access-portal URL are intentionally omitted from this repository.

#### 1. Region Selection and Initial CLI Sign-In

- Started the AWS CLI sign-in flow with `aws login` and selected `us-west-2`, which is the AWS code for **US West (Oregon)**.
- Selected Oregon because the development location is Phoenix, Arizona, and Oregon is a practical nearby AWS Region for this single-region demonstration.
- Kept the project in one Region to reduce configuration complexity, avoid cross-region data transfer and duplication, and make every later ECR, ECS, RDS, load-balancer, secret, and log resource easy to find and remove.
- Confirmed the configured Region with `aws configure get region`, which returned `us-west-2`.
- Used the initial root session only for account-level bootstrap checks. Root is not the normal development identity and will not be used by the application or ECS tasks.

#### 2. Cost-Control and Empty-Account Preflight

- Opened **AWS Console → Billing and Cost Management → Budgets** and retained the existing **My Zero-Spend Budget** rather than keeping a duplicate budget.
- Removed the newly created duplicate budget after noticing that it displayed an unexpected forecast. This kept one clear source for billing alerts.
- Confirmed that the retained budget showed no current actual spend at the time of the check.
- Noted that an AWS Budget sends alerts but does **not** automatically stop resources or guarantee zero cost. Resource creation, Region selection, and cleanup must still be controlled manually.
- Performed read-only checks in `us-west-2` and `us-east-1` for common chargeable resources. No EC2 instances, NAT gateways, RDS databases, Application Load Balancers, ECS resources, or ECR repositories were found at that checkpoint.
- Confirmed that root multi-factor authentication was enabled before moving daily work to IAM Identity Center.

Useful console entry points:

- [AWS Management Console in US West Oregon](https://us-west-2.console.aws.amazon.com/console/home?region=us-west-2)
- [AWS Billing and Cost Management Budgets](https://console.aws.amazon.com/costmanagement/home#/budgets/overview)
- [AWS Budgets documentation](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-managing-costs.html)

#### 3. Enabling IAM Identity Center

- Opened **AWS Console → All services**, searched for **IAM Identity Center**, and selected **Enable IAM Identity Center**.
- Chose an organization instance so account access, users, and permission sets can be managed centrally through IAM Identity Center instead of using the root user for daily work.
- On **Instance configuration**, selected **Single-Region instance**.
- Kept the primary Region as **US West (Oregon)**, which corresponds to `us-west-2`.
- Did not select **Multi-Region instance** because this is a single-account learning project and does not require cross-region identity failover. Multi-Region would add operational complexity and could introduce customer-managed multi-region KMS key charges without improving the demonstration goal.
- Kept **Encryption at rest** on the AWS-owned key. A customer-managed KMS key was unnecessary for this small learning environment and would introduce another billable and administratively sensitive resource.
- Kept **Permission set** support enabled and left **Additional Region** as `None`.
- Enabled the instance and confirmed that the IAM Identity Center organization instance was created successfully.

Console and documentation:

- [IAM Identity Center console in US West Oregon](https://us-west-2.console.aws.amazon.com/singlesignon/home?region=us-west-2)
- [Enable IAM Identity Center](https://docs.aws.amazon.com/singlesignon/latest/userguide/enable-identity-center.html)
- [Considerations for choosing an IAM Identity Center Region](https://docs.aws.amazon.com/singlesignon/latest/userguide/identity-center-region-considerations.html)

#### 4. Identity Source, Portal URL and User

- Opened **IAM Identity Center → Settings** and confirmed that the identity source was the built-in **Identity Center directory**.
- Kept the default directory because no external corporate identity provider exists for this personal learning account. Connecting Microsoft Entra ID, Okta, or another external provider would add setup that the project does not need.
- In **Settings → Identity source → AWS access portal URLs**, copied the **Dual-stack** access-portal URL using its copy button.
- Chose the Dual-stack URL instead of the IPv4-only URL so the portal can work with both IPv4 and IPv6-capable networks.
- The private URL follows the pattern `https://ssoins-<instance-id>.portal.us-west-2.app.aws`. The real instance identifier and full URL are intentionally not stored in Git.
- Opened **IAM Identity Center → Users → Add user**, created the personal workforce user, and completed the review step.
- Did not create or assign a group because the account currently has one user. In a team environment, groups such as administrators, developers, and read-only users would be preferable to direct user assignments.
- Accepted the invitation sent by AWS, created the user's password, and signed in to the AWS access portal.

#### 5. Permission Set and Account Assignment

- Opened **IAM Identity Center → Permission sets → Create permission set**.
- Selected the predefined `AdministratorAccess` permission set for the temporary bootstrap and deployment-learning identity.
- Kept the default session duration so the access remains temporary and must be renewed instead of creating permanent access keys.
- This administrator permission is only for the authenticated human setup identity. It will not be placed in the application, Docker image, Git repository, or ECS runtime configuration.
- Opened **IAM Identity Center → AWS accounts**, selected the single AWS account, and chose **Assign users or groups**.
- Selected the new IAM Identity Center user, selected `AdministratorAccess`, reviewed the assignment, and confirmed it.
- Verified that the account page displayed one assigned user and the `AdministratorAccess` permission set.
- Signed in to the AWS access portal, expanded the account, and selected `AdministratorAccess` to open the normal AWS Management Console without using the root user.

Reference:

- [Create a permission set](https://docs.aws.amazon.com/singlesignon/latest/userguide/howtocreatepermissionset.html)
- [Assign user or group access to AWS accounts](https://docs.aws.amazon.com/singlesignon/latest/userguide/assignusers.html)

#### 6. Configuring the Local AWS CLI with SSO

- Ran `aws configure sso` to connect the terminal to IAM Identity Center with temporary SSO credentials rather than permanent access keys.
- Entered `home-service-sso` as the SSO session name so the purpose of the cached browser session is recognizable.
- Pasted the private Dual-stack URL copied from **IAM Identity Center → Settings → AWS access portal URLs** into the `SSO start URL` prompt.
- Entered `us-west-2` as the **SSO Region** because the IAM Identity Center instance was created in Oregon.
- Accepted the default registration scope `sso:account:access`; this permits the CLI to discover the AWS accounts and permission sets assigned to the signed-in user.
- Approved the CLI authorization in the browser, selected the assigned account and `AdministratorAccess` role, and kept `us-west-2` as the default client Region.
- Selected `json` as the CLI output format so command responses are structured and easy to inspect or query.
- Named the profile `home-service`, producing an explicit project profile rather than relying on an ambiguous default profile.
- Answered `n` when asked whether to configure AWS skills and the AWS MCP server for coding agents. Agent access was postponed until its permissions and guardrails can be reviewed separately.
- Verified the authenticated identity with `aws sts get-caller-identity --profile home-service`. The returned ARN represented an assumed `AWSReservedSSO_AdministratorAccess` role, confirming that the CLI was no longer operating as root.
- Verified the project Region with `aws configure get region --profile home-service`, which returned `us-west-2`.
- Selected `aws logout` as the cleanup command for the earlier default `aws login` session. The `home-service` IAM Identity Center profile remains the named profile for subsequent commands.
- Future AWS CLI commands will include `--profile home-service --region us-west-2` until a deliberately scoped deployment role replaces the broad bootstrap permission.

CLI references:

- [Configure the AWS CLI to use IAM Identity Center](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sso.html)
- [AWS CLI browser sign-in and logout](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sign-in.html)
- [AWS root user security recommendations](https://docs.aws.amazon.com/IAM/latest/UserGuide/root-user-best-practices.html)

#### 7. Security Decisions Carried Forward

- Do not store root credentials, SSO tokens, account IDs, personal email addresses, access-portal URLs, database passwords, or generated access keys in Git.
- Do not create long-lived IAM access keys for this deployment; use the `home-service` SSO profile for local administrative work.
- Do not reuse the human `AdministratorAccess` permission set as the ECS task role. ECS will receive a separate least-privilege runtime role containing only the permissions required by the application.
- Mask account IDs, email addresses, role-session identifiers, and private portal details in screenshots shared outside the private setup session.
- Keep all initial resources in `us-west-2`, tag them consistently, monitor the existing budget, and remove learning resources immediately after the final demonstration.

#### 8. IAM Identity Center MFA Completion

- Returned to **IAM Identity Center → Settings → Authentication → Multi-factor authentication → Configure** after the SSO CLI profile was verified.
- Changed **Prompt users for MFA** from context-aware prompting to **Every time they sign in (always-on)** because the learning identity currently holds the broad `AdministratorAccess` bootstrap permission.
- Kept both supported authentication families enabled: **Security keys and built-in authenticators** and **Authenticator apps**.
- Kept **Require them to register an MFA device at sign in** so a user cannot continue with only a password when no device exists.
- Kept **Users can add and manage their own MFA devices** because this is a one-user learning account with no separate help-desk administrator.
- Saved the policy and confirmed that IAM Identity Center reported the MFA settings as updated.
- Opened **IAM Identity Center → Users → the workforce user**, completed the email-verification flow, and navigated to the hidden **MFA devices** tab using the tab-row arrow.
- Confirmed that one authenticator application was registered for the user.
- Verified through safe CLI queries that the named `home-service` profile uses an `AWSReservedSSO` assumed role and that the earlier default root login cache had been removed with `aws logout`.

References:

- [Configure MFA in IAM Identity Center](https://docs.aws.amazon.com/singlesignon/latest/userguide/mfa-configure.html)
- [Register an MFA device](https://docs.aws.amazon.com/singlesignon/latest/userguide/user-device-registration.html)

#### 9. Zero-Spend AWS Implementation Decision

- Reviewed whether ECR was mandatory before creating the first application resource.
- Confirmed that ECS requires access to a container registry but does not strictly require ECR; however, using another registry would not remove the possible ECS Fargate, Application Load Balancer, RDS, logging, secret, and data-transfer charges.
- Reviewed the official ECR pricing model and noted that stored private images can incur storage charges. Free-tier eligibility was not treated as a guarantee.
- Chose not to create an ECR repository, push an image, create a CloudFormation stack, or provision ECS, ALB, RDS, Secrets Manager, or CloudWatch application resources.
- Kept the AWS production target architecture because it directly demonstrates the identified AWS, system-design, DevOps, integration, security, and troubleshooting gaps.
- Split the project outcome into two explicit modes: a default **zero-spend validation mode** and an optional **approved deployment mode**.
- Updated the system design so live deployment is no longer required for project completion; a future live deployment requires a pricing estimate, explicit approval, a cleanup deadline, and a post-cleanup inventory check.
- Added `infra/cloudformation/registry.yaml` for the private immutable ECR design and `infra/cloudformation/application.yaml` for the VPC, security groups, ALB, ECS Fargate, RDS PostgreSQL, Secrets Manager, IAM roles, health check, log group, dashboard, and alarm design.
- Added a detailed English runbook explaining every resource responsibility, security boundary, cost trade-off, validation command, stop point, and limitation.
- Ran AWS `validate-template` against the registry template using the SSO profile in `us-west-2`; it passed without creating a stack or repository.
- The first application-template validation detected a quoted-secret-reference YAML error at line 348. Corrected the two Secrets Manager value references and reran validation successfully.
- Installed `cfn-lint` version `1.64.0` only in a temporary local environment and validated both templates against the `us-west-2` resource schemas with zero findings.
- Added the same pinned `cfn-lint` step to GitHub Actions so pull requests and main-branch changes validate the AWS templates alongside the Java 21 Maven suite.
- Updated the root README with the zero-spend evidence, validation commands, explicit non-provisioning warning, and links to the runbook and system design.
- Confirmed that no application AWS resource was created during this work; the practical cloud evidence consists of identity security, CLI configuration, cost controls, architecture decisions, versioned IaC, AWS API validation, local linting, and CI enforcement.
- Clarified that the application is deployment-ready but is not yet running on AWS because the zero-spend path intentionally stopped before billable resource creation.
- Hardened the optional live-demo template so the ALB fails closed to `127.0.0.1/32`, requires an explicit presenter IP `/32` for access, and keeps Swagger/OpenAPI disabled unless deliberately enabled for the restricted demo window.
- Kept the real presenter IP out of Git and documented that the current application has no end-user authentication, so a live demo must use synthetic data, temporary IP restriction, a short runtime window, and immediate cleanup.
- Scanned the repository for the actual AWS account, email, Identity Center, access-portal, and workforce-user identifiers shared during setup; none of those personal markers were present in tracked project content.

References:

- [Amazon ECR pricing](https://aws.amazon.com/ecr/pricing/)
- [Create an Amazon ECR private repository](https://docs.aws.amazon.com/AmazonECR/latest/userguide/repository-create.html)
- [AWS CloudFormation validate-template](https://docs.aws.amazon.com/cli/latest/reference/cloudformation/validate-template.html)
- [CloudFormation validation best practices](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/best-practices.html#validating-templates)
- [CloudFormation pricing FAQ](https://aws.amazon.com/cloudformation/faqs/)

#### 10. Approved Temporary Live AWS Demonstration

After the zero-spend design and validation work was complete, a separate temporary
deployment was explicitly approved for live demonstration evidence. The approval
accepted the possibility of small AWS charges, limited the first run to a maximum
of two hours, and required complete resource deletion after screenshots and smoke
tests. The same infrastructure can be recreated for the Wednesday, December 23,
2026 4:00 PM America/Phoenix presentation and removed immediately afterward.

- Created the `home-service-registry-demo` CloudFormation stack in `us-west-2`.
- Provisioned one private ECR repository with immutable tags, AES-256 encryption,
  scan-on-push, and a lifecycle rule retaining only the three newest images.
- Built the Java 21 Docker image, pushed the immutable `demo-c7f4ad2` tag, and kept
  credentials and the account-specific repository URI out of Git and documentation.
- Matched the Fargate runtime to the Apple Silicon build by declaring Linux ARM64
  explicitly in the task definition.
- Created the `home-service-application-demo` stack containing one VPC, two public
  subnets, two database subnets, narrowly chained security groups, one ALB, one
  ECS Fargate service, one private RDS PostgreSQL instance, one generated database
  secret, short-retention CloudWatch logs, one dashboard, and one CPU alarm.
- Passed the presenter's current public IPv4 address only as a deployment parameter
  with a `/32` mask. The address was not committed, and the ALB did not accept
  traffic from the rest of the internet.
- Enabled Swagger/OpenAPI only for this temporary IP-restricted window. The template
  still defaults to a fail-closed CIDR and disabled interactive documentation.
- Kept RDS non-public, encrypted at rest, and reachable only from the application
  security group on PostgreSQL port 5432.
- Generated database credentials in Secrets Manager and injected them into ECS at
  task startup. No password, access key, SSO token, or secret value entered source
  control or an application log.
- Verified the deployed application through the ALB: Actuator returned `UP`, the
  OpenAPI document returned HTTP 200, and ECS reported desired/running/pending task
  counts of `1/1/0`.
- Exercised the live API using synthetic identifiers and non-sensitive Phoenix-area
  examples: created a `DRAFT v0`, edited it to `DRAFT v1`, submitted it as `OPEN v2`,
  claimed it with an active assignment, and confirmed the final request state as
  `ASSIGNED v3`.
- Created a second synthetic `HEATING` request in `Tempe`, submitted it, and left it
  in `OPEN` state so the bounded professional search can show one safe demonstration
  result without exposing a real person or address.
- Confirmed that CloudWatch receives container logs and limits the demo log group to
  one-day retention. Container Insights remained disabled to avoid unnecessary cost.
- Reviewed the ECR basic scan instead of treating `Scan complete` as `no findings`.
  The scan reported one critical record, `CVE-2026-4738`, against Alpine `zlib`
  `1.3.2-r1`; ECR did not report a fixed package version at this checkpoint. This is
  recorded as an open image-supply-chain finding to recheck after a fresh base-image
  rebuild, not concealed as a successful security result.
- Added beginner-oriented comments to both CloudFormation templates and Spring
  property files explaining parameters, networking, security groups, ECR, ECS roles,
  task definitions, Fargate, RDS, Secrets Manager, ALB, CloudWatch, local H2, Flyway,
  runtime environment variables, and correlation-aware logging.
- Added a beginner AWS vocabulary, architecture flow, screenshot/redaction checklist,
  and deterministic cleanup order in `docs/aws-basics-and-demo-guide.md`.
- Added `infra/README.md` as the end-to-end English AWS beginner runbook. It records
  the journey from the first `aws login` Region prompt through budget safety, root
  bootstrap boundaries, IAM Identity Center, SSO, MFA, the named CLI profile,
  service vocabulary, zero-spend validation, approved deployment commands, evidence
  capture, ordered deletion, inventory verification, and Wednesday redeployment.
- Made ECR cleanup repeatable with `EmptyOnDelete: true`, allowing registry-stack
  deletion to remove remaining demo images rather than failing on a non-empty repository.
- Kept account IDs, personal email, public IP, Identity Center identifiers, private
  portal URL, full ARNs, database endpoint, and secret values out of committed evidence.

#### 11. Screenshot Evidence and Confirmed AWS Cleanup

- Captured the agreed live-demo evidence: CloudFormation stacks, an active ECS service
  with one healthy running task, the immutable ECR image and scan summary, CloudWatch
  query and live-tail correlation logs, the private available RDS instance, the healthy
  ALB target, Swagger, the `UP` health response, and the successful bounded search.
- Kept the ECR findings visible in the evidence (one critical, fourteen high, twelve
  medium, and one low) instead of presenting a completed scan as a clean scan.
- Marked screenshots for redaction before external sharing because the AWS console can
  display account IDs, ARNs, repository URIs, database endpoints, resource IDs, VPC IDs,
  task/private IP addresses, and temporary application URLs.
- After screenshot completion was confirmed, deleted `home-service-application-demo`
  first so ECS, ALB, RDS, Secrets Manager, CloudWatch, IAM, and VPC resources could be
  removed in dependency order.
- Deleted `home-service-registry-demo` second. `EmptyOnDelete: true` removed the demo
  image with its private ECR repository.
- Waited for both CloudFormation deletions to complete successfully; no delete failure
  was reported.
- Performed a post-cleanup inventory in `us-west-2`. Matching active CloudFormation
  stacks, ECR repositories, ECS clusters, RDS instances, load balancers, target groups,
  project-tagged VPCs, log groups, dashboards, alarms, and Secrets Manager secrets all
  returned a count of zero.
- The local source, CloudFormation templates, documentation, and optional Docker image
  remain available for a deliberate future redeployment; they do not keep AWS resources
  running or incur AWS runtime charges by themselves.

### Afternoon Training Curriculum — Verbatim Source

# Mortgage Loan Batch Processing – Scenario-Based Coding Question

Develop a Java application that processes a batch of mortgage loan records received from multiple lenders. Each record contains a loan ID, borrower name, loan amount, and loan status.

The application must validate records according to predefined business rules, detect duplicate loan IDs, and retain only the first valid occurrence of each loan. Validation must be performed before duplicate detection. Invalid and duplicate records must be tracked separately with their specific error reasons.

Valid and unique loan records must be grouped by status, and the number of loans in each group must be calculated. For approved loans, the application must calculate the total, average, highest, and lowest loan amounts using `BigDecimal` to ensure monetary precision.

Approved loans must be sorted by loan amount in descending order and alphabetically by borrower name when amounts are equal.

Finally, the application must determine the overall batch processing status (COMPLETED, COMPLETED_WITH_EXCEPTIONS, or FAILED) and dynamically generate a structured report containing processing statistics, approved loan details, validation errors, and monetary values formatted with two decimal places and thousands separators.

**The main sub-problems involve** data modeling, input validation, duplicate detection, data filtering, grouping, aggregation, financial calculations, multi-field sorting, error classification, conditional logic, and report generation.

### Plan for Tuesday — Final Zero-Spend Verification and Presentation

1. Run the full Java 21 Maven verification suite and record the final test count.
2. Run `cfn-lint` and AWS `validate-template` for both CloudFormation files and retain the successful command evidence.
3. Rebuild the local non-root Docker image and repeat the health and OpenAPI smoke checks.
4. Run the complete create, read, edit, submit, search, and claim flow through Swagger locally.
5. Demonstrate the simultaneous-claim test, stale-version response, availability timeout/retry/circuit behavior, correlation ID, and health endpoint.
6. Walk through the AWS target diagram and explain ECR, ECS Fargate, ALB, RDS, Secrets Manager, CloudWatch, IAM roles, and security-group relationships without claiming that they were provisioned.
7. Explain the difference between `validate-template` and stack deployment, including why validation was selected for zero-spend mode.
8. Confirm once more that no unexpected billable resources exist in the selected Region and that the budget remains healthy.
9. Rehearse the short project presentation using the gap-to-project traceability table and the evidence committed in each focused change.

## 2026-12-22

### Before Training — Documentation, AWS Architecture, and Security Review

- Added the missing December 18 advanced Java, microservices reliability, JVM,
  Java 21, circuit-breaker, AWS scalability, and scheduled-events curriculum to
  the December 18 daily record without rewriting its source text.
- Added the December 21 mortgage-loan batch-processing scenario to the December 21
  daily record without rewriting its source text.
- Verified programmatically that both supplied curriculum files appear byte for
  byte inside the daily-development record.
- Rechecked the public AWS demo evidence before publication. Confirmed that Git
  tracks only the nine redacted derivatives and does not track the unredacted
  `docs/demo-assets/raw/` path.
- Confirmed that the raw screenshot path remains ignored so a future local source
  image cannot be staged accidentally through a normal `git add` operation.
- Re-ran OCR-oriented checks across the redacted screenshots for a 12-digit AWS
  account ID, a complete ARN, an ECR repository URI, a private task IP, and a real
  RDS endpoint. No publishable secret or complete account-specific identifier was
  found. The remaining matches were a truncated ARN label and AWS's public RDS
  certificate-download hostname.
- Corrected the live-demo evidence text so it no longer claims that unredacted
  screenshots are stored inside the repository.
- Reviewed the current project boundary and separated “training/demo complete”
  from “public production ready.” Recorded authentication and authorization, TLS,
  image-vulnerability remediation, ECS scaling, database high availability and
  backups, private-task networking, rate limiting, WAF, and actionable alert
  delivery as deliberate future production work.
- Located the Homebrew JDK 21 installation, configured the verification command to
  use it explicitly, and completed a clean Maven verification with 70 tests, zero
  failures, and zero errors.
- Expanded `infra/README.md` with a beginner-friendly Turkish architecture chapter
  while keeping the operational AWS CLI and CloudFormation terminology in English.
- Explained `Presenter -> ALB -> target group -> ECS task -> RDS` through the
  project's real `POST /v1/service-requests` flow, including health checks, ports,
  persistence, safe response logging, and correlation IDs.
- Added six Mermaid diagrams covering request routing, ECS service and Fargate
  responsibilities, task replacement with persistent RDS data, the CloudWatch log
  pipeline, VPC and security-group boundaries, and the Docker-to-ECR-to-ECS
  deployment flow.
- Added a detailed CloudWatch explanation distinguishing logs, metrics, dashboards,
  and alarms. Connected it to the `/ecs/home-service-platform` log group, Logs
  Insights queries, one-day demo retention, the ECS CPU and memory dashboard, and
  the existing ten-minute high-CPU alarm behavior.
- Documented why ALB, ECR, ECS, Fargate, RDS, Secrets Manager, CloudWatch,
  CloudFormation, and IAM Identity Center are each needed, and what responsibility
  would be missing if each service were removed.
- Clarified that presenter IP restriction is a network control rather than user
  authentication, and that a real public deployment still requires token-based
  identity and resource-level authorization.
- Validated the updated Markdown structure, local links, code fences, and whitespace,
  and checked the documented ports, health path, retention period, and alarm values
  against the current CloudFormation template.
- Updated Spring Boot from 3.5.7 to the final 3.5.x OSS release, 3.5.16, and updated
  the PostgreSQL driver to 42.7.12.
- Applied explicit Tomcat 10.1.62 and Jackson 2.21.7 security patch levels because
  their fixes were released after the Spring Boot 3.5 dependency baseline.
- Updated the runtime image build to install current Alpine security patches before
  starting the service as the unprivileged `app` user.
- Rebuilt and rescanned the local container image with Trivy. The Alpine result
  improved from 19 high-severity findings to zero critical and zero high findings;
  the Java result improved from eight critical and six high findings to two
  scanner findings and zero high findings.
- Reviewed the two remaining Spring MVC findings against the official advisories.
  Their required XSLT view rendering and SSE view-fragment conditions are not used
  by this REST API, so they are recorded as dependency-presence findings rather than
  exploitable application paths. Moving to Spring Framework 7 remains the future
  upgrade path instead of forcing an unplanned major migration into this review.
- Re-ran the complete JDK 21 test suite after the dependency overrides, confirmed
  the image runs as `uid=101(app)`, and verified that the container health endpoint
  returns `UP` with liveness and readiness groups.
- Added a production-only OAuth2 Resource Server boundary using signed JWT bearer
  tokens while preserving the token-free local Swagger training workflow.
- Added role rules for customers, service professionals, and operations admins;
  added JWT subject checks that reject body identity spoofing; and added ownership
  checks so customers can access only their own service requests.
- Added issuer and audience inputs to the ECS production configuration and
  CloudFormation template without provisioning an identity provider or any AWS
  resource.
- Added six focused security integration tests covering anonymous health access,
  API authentication, role authorization, actor-ID matching, and customer resource
  ownership. The complete JDK 21 suite now contains 76 passing tests.
- Added the public-safe Swagger, search, health, ECS, CloudWatch, and target-health
  screenshots to the main project README. Kept the outdated ECR vulnerability
  screenshot out of the overview so it does not imply the pre-remediation scan is
  the current security result.
