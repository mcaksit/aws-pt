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
