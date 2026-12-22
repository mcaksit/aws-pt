# Temporary AWS Live Demo Evidence

This page records a short, explicitly approved AWS deployment of the Home Service
Request API in `us-west-2`. The environment was used only for synthetic demo data,
screenshots, and smoke tests. It was deleted immediately after evidence capture.

The screenshots below are publication-safe derivatives. Account identifiers, ARNs,
repository URIs, generated database and load-balancer identifiers, endpoints, VPC
identifiers, and private IP addresses are covered with opaque redaction bars.
Unredacted source screenshots are not stored in this repository. The
`docs/demo-assets/raw/` path remains Git-ignored to prevent accidental publication.

## 1. API surface

![Redacted Swagger UI showing the Home Service Request API operations](demo-assets/redacted/01-swagger-api-redacted.png)

The temporary, IP-restricted Swagger UI exposed the request lifecycle and
concurrency-safe claim operations. The generated ALB hostname is redacted.

## 2. Successful bounded search

![Swagger response showing HTTP 200 and a synthetic open HEATING request](demo-assets/redacted/02-search-success.png)

The deployed API returned HTTP `200` for the bounded search endpoint. The result is
synthetic: category `HEATING`, area `Tempe`, one result, and stable pagination data.
The UUIDs and correlation ID shown here identify synthetic demo traffic rather than
a real person or address.

## 3. Runtime health

![Actuator health endpoint returning UP with liveness and readiness groups](demo-assets/redacted/03-health-check.png)

Spring Boot Actuator reported `UP`, with both `liveness` and `readiness` health
groups available to the platform health checks.

## 4. Infrastructure deployment

![CloudFormation showing the application and registry stacks completed](demo-assets/redacted/04-cloudformation-stacks.png)

CloudFormation managed two temporary stacks:

- `home-service-registry-demo` for the private ECR repository.
- `home-service-application-demo` for networking, ALB, ECS Fargate, RDS,
  Secrets Manager, CloudWatch, IAM roles, and security groups.

Both stacks reached a successful completion state before the smoke tests.

## 5. ECS Fargate service

![Redacted ECS cluster showing one active service and one running task](demo-assets/redacted/05-ecs-service-redacted.png)

The ECS cluster was active with one service and one running task. The service had
no pending tasks, and its deployment showed one of one tasks running. The cluster
ARN and account selector are redacted.

## 6. Immutable image and vulnerability evidence

![Redacted ECR image details and vulnerability scan summary](demo-assets/redacted/06-ecr-scan-redacted.png)

The ARM64 application image used an immutable demo tag and was scanned on push.
The scan completed, but completion did **not** mean the image was vulnerability-free:
it reported 1 critical, 14 high, 12 medium, and 1 low finding. The critical result
was traced to Alpine `zlib` `1.3.2-r1`; ECR did not report a fixed version at capture
time. The account-specific repository URI is redacted.

## 7. Centralized, correlation-aware logs

![Redacted CloudWatch Logs Analytics query showing correlated request records](demo-assets/redacted/07-cloudwatch-logs-redacted.png)

CloudWatch received the ECS container logs. The one-hour query returned correlated
request records, including health-check traffic, and demonstrated that the
application's correlation IDs survive the container-to-CloudWatch path. The demo
log group used one-day retention to limit cost and data lifetime.

## 8. Private PostgreSQL database

![Redacted RDS PostgreSQL summary showing Available status and disabled internet access](demo-assets/redacted/08-rds-private-redacted.png)

The PostgreSQL instance was available as `db.t4g.micro` in `us-west-2b`. Internet
access was disabled, so the database was reachable only from the application
security group inside the VPC. The generated identifier and endpoint are redacted;
credentials were generated in Secrets Manager rather than committed to source.

## 9. Healthy ALB target

![Redacted target group showing one healthy target on HTTP port 8080](demo-assets/redacted/09-target-health-redacted.png)

The Application Load Balancer target group registered one IP target on HTTP port
`8080`. The target was `Healthy`, with zero unhealthy, initial, draining, or unused
targets. The target-group ARN, VPC, load-balancer identifier, account selector, and
private target IP are redacted.

## Cleanup verification

After these screenshots were captured, the application stack was deleted first and
the registry stack second. A post-cleanup inventory returned zero matching active
CloudFormation stacks, ECR repositories, ECS clusters, RDS instances, load
balancers, target groups, project-tagged VPCs, CloudWatch log groups, dashboards,
alarms, and Secrets Manager secrets in `us-west-2`.

The repository retains only the infrastructure definitions, documentation, and the
redacted evidence needed to explain the demo. No AWS runtime resource remains active.
