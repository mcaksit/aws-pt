# Learning Resources

This page records the material used to shape the project. Sources are grouped by the date on which they informed the work; access dates are included so later design revisions can be traced.

## 2026-12-15 — Scope and System Design

### Architecture and reliability

- [Cloud Design Patterns — AWS Prescriptive Guidance](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/) — Pattern catalog used to evaluate boundaries, asynchronous communication, and distributed-system failure handling. Accessed 2026-12-15.
- [Circuit Breaker Pattern — AWS Prescriptive Guidance](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/circuit-breaker.html) — Basis for fail-fast dependency protection, breaker observability, and recovery probes. Accessed 2026-12-15.
- [Retry with Backoff Pattern — AWS Prescriptive Guidance](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/retry-backoff.html) — Basis for bounded retry, exponential backoff, idempotency, and fail-fast decisions. Accessed 2026-12-15.
- [Transactional Outbox Pattern — AWS Prescriptive Guidance](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/transactional-outbox.html) — Basis for atomic business-state and event persistence and idempotent consumers. Accessed 2026-12-15.
- [Saga Patterns — AWS Prescriptive Guidance](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/saga-patterns.html) — Reference for long-running workflows, local transactions, continuation, and compensation. Accessed 2026-12-15.
- [Reliability Pillar — AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/) — Basis for resilience, recovery objectives, failure isolation, monitoring, and change management. Accessed 2026-12-15.
- [Security Pillar — AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/security-pillar/) — Basis for identity, least privilege, data protection, detection, and incident preparation requirements. Accessed 2026-12-15.
- [Operational Excellence Pillar — AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/operational-excellence-pillar/) — Basis for observability, runbooks, safe change, and continuous operational improvement. Accessed 2026-12-15.

### Application and data design

- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/reference/) — Reference for application configuration, dependency injection, testing, production-ready features, observability, and deployment. Accessed 2026-12-15.
- [Spring Data JPA Reference Documentation](https://docs.spring.io/spring-data/jpa/reference/) — Reference for repositories, locking, transactions, projections, and query methods. Accessed 2026-12-15.
- [Jakarta Persistence Specification](https://jakarta.ee/specifications/persistence/) — Primary specification for persistence contexts, entity mapping, transactions, and optimistic locking. Accessed 2026-12-15.
- [PostgreSQL Documentation: Performance Tips](https://www.postgresql.org/docs/current/performance-tips.html) — Reference for query plans, statistics, and evidence-based query optimization. Accessed 2026-12-15.

### API, security, and observability standards

- [RFC 9457 — Problem Details for HTTP APIs](https://www.rfc-editor.org/rfc/rfc9457) — Basis for a consistent, machine-readable API error model. Accessed 2026-12-15.
- [OpenAPI Specification](https://spec.openapis.org/oas/latest.html) — Basis for versioned REST API contracts and generated documentation. Accessed 2026-12-15.
- [OWASP Application Security Verification Standard](https://owasp.org/www-project-application-security-verification-standard/) — Security verification checklist for authentication, authorization, validation, files, data protection, and logging. Accessed 2026-12-15.
- [OpenTelemetry Documentation](https://opentelemetry.io/docs/) — Basis for vendor-neutral logs, metrics, traces, context propagation, and asynchronous correlation. Accessed 2026-12-15.
- [Mermaid Diagram Syntax](https://mermaid.js.org/intro/syntax-reference.html) — Reference for version-controlled architecture, lifecycle, sequence, and data diagrams. Accessed 2026-12-15.

### Requirement and quality framing

- [ISO/IEC 25010 Product Quality Model](https://www.iso.org/standard/78176.html) — Quality-model reference used to make non-functional requirements explicit and testable. Accessed 2026-12-15.
- [Web Content Accessibility Guidelines 2.2](https://www.w3.org/TR/WCAG22/) — Accessibility target for any future user interface. Accessed 2026-12-15.
