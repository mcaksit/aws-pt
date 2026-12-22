# AWS From-Zero Guide for the Home Service Platform

This is the main AWS learning and operating guide for the project. It starts at
the first CLI sign-in attempt and ends with a running, verified, and completely
deleted demonstration environment.

It is intentionally written for a developer who has not used AWS before. The
commands use placeholders and the named `home-service` profile. Never copy a real
account ID, email address, portal URL, public IP, password, session token, database
endpoint, or full ARN into this repository.

Related documents:

- [Beginner AWS vocabulary and screenshot guide](../docs/aws-basics-and-demo-guide.md)
- [CloudFormation architecture and validation runbook](cloudformation/README.md)
- [Registry template](cloudformation/registry.yaml)
- [Application template](cloudformation/application.yaml)
- [Daily development record](../daily-development.md)

## 1. The Architecture in One Minute

```text
Developer
   | builds and pushes a Docker image
   v
ECR private repository
   | ECS pulls the selected immutable image
   v
ECS service -> Fargate task -> Spring Boot application
                   |                    |
                   | logs               | SQL
                   v                    v
               CloudWatch          RDS PostgreSQL
                   ^
                   |
Presenter -> ALB -> ECS task

Secrets Manager -> database credentials injected when the ECS task starts
CloudFormation -> creates, updates, and deletes the infrastructure
IAM Identity Center + SSO + MFA -> authenticates the human operator
```

## 2. Beginner Vocabulary

- **Docker image:** A closed, versioned package containing the application and
  the runtime needed to start it.
- **ECR — Elastic Container Registry:** The private AWS repository that stores
  Docker images. Git stores source code; ECR stores deployable container images.
- **ECS — Elastic Container Service:** The manager that decides which container
  image should run and how many copies should remain running.
- **Fargate:** The compute capacity rented by ECS without creating or maintaining
  an EC2 server. A running task can create time-based charges.
- **Task definition:** The container launch recipe: image, CPU, memory, platform,
  ports, environment, secrets, health check, and log destination.
- **Task:** One running container created from a task definition.
- **ECS service:** Keeps the requested number of tasks running and replaces an
  unhealthy task.
- **RDS — Relational Database Service:** The AWS-managed PostgreSQL database.
- **ALB — Application Load Balancer:** The public HTTP entry point that forwards
  requests only to healthy ECS targets.
- **CloudWatch:** The AWS location for application logs, metrics, dashboards, and
  alarms.
- **CloudFormation:** Infrastructure as Code. YAML files declare which AWS
  resources should exist and how they depend on one another.
- **SSO — Single Sign-On:** Browser-based authentication that supplies temporary
  AWS credentials instead of a permanent access key stored on the laptop.
- **MFA — Multi-Factor Authentication:** A second verification step in addition
  to the password, such as a time-based code from an authenticator application.
- **IAM Identity Center:** The AWS service used to create the workforce user,
  permission set, account assignment, SSO portal, and CLI login path.
- **Permission set:** A reusable definition of what an Identity Center user may
  do in an AWS account.
- **Secrets Manager:** The encrypted store used for generated database credentials.
- **VPC — Virtual Private Cloud:** The isolated AWS network for the project.
- **Subnet:** A smaller network range inside a VPC. The demo separates public
  application entry points from non-public database subnets.
- **Security group:** A stateful virtual firewall attached to an AWS resource.
- **Region:** The geographic AWS area where resources are created. This project
  consistently uses `us-west-2`, which means US West (Oregon).
- **ARN — Amazon Resource Name:** AWS's globally structured identifier for a
  resource. ARNs frequently contain the account ID and should be masked in public
  screenshots.
- **Stack:** The group of resources CloudFormation manages from one template.

## 3. Why the Project Needed AWS

The learning gaps included AWS services, system design, deployment, DevOps,
production troubleshooting, security, and observability. Running only a local
Spring Boot process would not exercise the following boundaries:

- building and versioning a deployable image;
- separating public, application, and database network access;
- injecting a secret without putting it in Git;
- running a managed container and managed database;
- routing traffic through a health-aware load balancer;
- collecting centralized logs and operational metrics;
- expressing the entire environment as reviewable Infrastructure as Code;
- proving that the environment can be deleted and recreated consistently.

The AWS stage therefore exists to demonstrate these decisions, not merely to put
a public URL on the internet.

## 4. Install and Check the AWS CLI

Check that AWS CLI v2 is available:

```bash
aws --version
```

Do not create a long-lived IAM access key for this project. The final local setup
uses IAM Identity Center and the `home-service` SSO profile.

## 5. The First `aws login` Attempt and Region Choice

The first browser sign-in was started with:

```bash
aws login
```

The CLI asked for a Region because no default Region existed. We selected:

```text
us-west-2
```

`us-west-2` is **US West (Oregon)**. It was selected because the development
location is Phoenix, Arizona, Oregon is a practical nearby AWS Region, and every
demo resource can remain in one place.

Why not Multi-Region?

- this is a one-account personal learning project;
- the demo does not require disaster recovery across Regions;
- duplicated resources are harder to find and remove;
- cross-Region designs add operational and possible transfer/KMS costs;
- one Region makes screenshots, CLI commands, cleanup, and cost review clearer.

Confirm the Region at any time:

```bash
aws configure get region --profile home-service
```

Expected result:

```text
us-west-2
```

## 6. Cost Safety Before Provisioning

AWS Budgets was opened from:

```text
AWS Console -> Billing and Cost Management -> Budgets
```

The existing **My Zero-Spend Budget** was retained, and the duplicate budget was
deleted. One budget is easier to understand and prevents contradictory alerts.

Why choose a zero-spend budget?

- this is a personal learning account;
- an accidental long-running RDS, Fargate task, or ALB can create charges;
- the budget provides an early warning while learning which services are billable;
- the normal workflow can validate architecture without provisioning resources.

Important: a budget is an alert, not an automatic emergency stop. It does not
guarantee zero cost and does not delete resources. Safe templates, a time limit,
and explicit cleanup are still required.

The project has two operating modes:

1. **Zero-spend validation mode — default:** lint and validate the templates, but
   do not create stacks or push an image.
2. **Approved live-demo mode — exception:** accept possible small charges for a
   recorded time window, restrict access, collect evidence, and delete everything.

## 7. Why Root Was Not Used for Daily Development

The first account bootstrap was performed from the account owner context because
IAM Identity Center did not yet exist. Root has unrestricted account power and is
not suitable for normal CLI or deployment activity.

Root was limited to bootstrap and safety checks:

- verify the account;
- verify billing and budget state;
- enable IAM Identity Center;
- verify root MFA;
- then stop using root for normal development.

No root password, cookie, token, or account-specific identifier belongs in Git.

## 8. IAM Identity Center Setup

Console path:

```text
AWS Console -> All services -> IAM Identity Center
```

The following choices were made:

1. Enable an **organization instance** of IAM Identity Center.
2. Select a **Single-Region instance**.
3. Keep the primary Region as **US West (Oregon)**.
4. Keep encryption on an **AWS-owned key**.
5. Keep the built-in **Identity Center directory** as the identity source.
6. Leave **Additional Region** as `None`.

Why IAM Identity Center and SSO were needed:

- normal work no longer requires the root identity;
- the CLI receives temporary credentials that expire;
- no permanent access key and secret key are stored on the laptop;
- users, account assignments, and permission sets are visible in one place;
- MFA can be enforced for the workforce user;
- access can later be changed centrally without changing application code.

Why use the built-in directory?

This personal account has no external company identity provider such as Microsoft
Entra ID, Okta, or Google Workspace. Connecting one would add complexity without
improving this learning demonstration.

## 9. User, Permission Set, and Account Assignment

Console flow:

```text
IAM Identity Center -> Users -> Add user
IAM Identity Center -> Permission sets -> Create permission set
IAM Identity Center -> AWS accounts -> select account -> Assign users or groups
```

One personal workforce user was created. No group was required for a one-person
account; a team should normally assign permission sets to groups instead.

The predefined `AdministratorAccess` permission set was selected temporarily for
bootstrap and learning deployment work. It is intentionally broad and should later
be replaced with a narrower deployment role.

This human permission set is not the same as an ECS role:

- the human SSO identity creates and inspects infrastructure;
- the ECS execution role only pulls ECR images, reads the named secret, and writes
  CloudWatch logs;
- the application task role has no AWS permissions because the current Java code
  does not call AWS APIs.

## 10. Access Portal and AWS Management Console

The private access portal URL was found here:

```text
IAM Identity Center -> Settings -> Identity source -> AWS access portal URLs
```

The Dual-stack URL was copied because it supports IPv4 and IPv6 networks. Its real
value is private and must not be committed or shown in a public screenshot.

After signing in to the portal:

```text
Accounts -> expand the assigned account -> AdministratorAccess
```

Selecting `AdministratorAccess` opens the normal AWS Management Console using the
temporary SSO role instead of root.

## 11. MFA Configuration

Console path:

```text
IAM Identity Center -> Settings -> Authentication
-> Multi-factor authentication -> Configure
```

The selected policy was:

- prompt **Every time they sign in (always-on)**;
- allow security keys/built-in authenticators;
- allow authenticator applications;
- require registration when no MFA device exists;
- allow the single user to manage their own MFA devices.

Always-on was selected because the temporary bootstrap permission set is powerful.
The authenticator QR code, seed, and one-time code must never be recorded.

## 12. Configure the Named SSO CLI Profile

Run:

```bash
aws configure sso
```

The prompts were answered conceptually as follows:

```text
SSO session name: home-service-sso
SSO start URL: <private Dual-stack portal URL>
SSO Region: us-west-2
SSO registration scopes: sso:account:access
AWS account: <assigned account>
Role: AdministratorAccess
Default client Region: us-west-2
CLI default output format: json
Profile name: home-service
Configure AWS skills/MCP for coding agents: n
```

Agent access was postponed because human access should work and be understood
before another identity path is introduced.

Start or refresh the temporary SSO session:

```bash
aws sso login --profile home-service
```

Verify the identity without printing the account ID or full ARN:

```bash
aws sts get-caller-identity \
  --profile home-service \
  --query "contains(Arn, 'AWSReservedSSO')" \
  --output text
```

Expected result:

```text
True
```

The earlier generic root browser session was removed with:

```bash
aws logout
```

This does not delete the named `home-service` configuration. The SSO session can
expire safely and be refreshed with `aws sso login --profile home-service`.

## 13. Understand the Security Boundaries

The temporary demo follows this inbound path:

```text
Presenter public IP /32
        |
        v
ALB security group: port 80 from that one IP only
        |
        v
Application security group: port 8080 from the ALB only
        |
        v
Database security group: port 5432 from the application only
```

`/32` means exactly one IPv4 address. The real presenter address is passed as a
deployment parameter and is never stored in Git.

RDS uses `PubliclyAccessible: false`. The database does not accept direct internet
connections. Secrets Manager generates the database password; ECS resolves it when
the task starts. The value is never written in YAML or application properties.

## 14. Local Verification Before AWS

Run the complete Java verification:

```bash
./mvnw verify
```

Build the local ARM64 image used by the current Apple Silicon development machine:

```bash
docker build --pull --platform linux/arm64 \
  -t home-service-platform:local .
```

Run it locally:

```bash
docker run --rm -p 8080:8080 home-service-platform:local
```

Check health:

```bash
curl -fsS http://localhost:8080/actuator/health
```

Local success proves application packaging and startup. It does not prove that IAM,
ECR pull, RDS, ALB, security groups, or ECS networking work in AWS.

## 15. Default Zero-Spend Template Validation

Lint both templates locally:

```bash
cfn-lint -r us-west-2 \
  -t infra/cloudformation/registry.yaml \
     infra/cloudformation/application.yaml
```

Validate the registry template with AWS:

```bash
aws cloudformation validate-template \
  --template-body file://infra/cloudformation/registry.yaml \
  --profile home-service \
  --region us-west-2
```

Validate the application template:

```bash
aws cloudformation validate-template \
  --template-body file://infra/cloudformation/application.yaml \
  --profile home-service \
  --region us-west-2
```

Validation checks template structure and references. It does not create a stack,
does not run the application, and does not start service charges.

In zero-spend mode, stop here. Do not run `cloudformation deploy`, push to ECR, or
press a console Create button for ECS, RDS, ALB, Secrets Manager, or CloudWatch.

## 16. Approved Live-Demo Deployment

Only continue after documenting possible charges, Region, start time, shutdown
deadline, cleanup responsibility, and the presenter's current IP.

### 16.1 Create the ECR registry stack

```bash
aws cloudformation deploy \
  --stack-name home-service-registry-demo \
  --template-file infra/cloudformation/registry.yaml \
  --parameter-overrides RepositoryName=home-service-platform \
  --profile home-service \
  --region us-west-2
```

The repository is private, encrypted, immutable, scanned after push, limited to
three images, and configured with `EmptyOnDelete: true` for reliable cleanup.

### 16.2 Build and push an immutable image

Use an immutable Git-derived tag:

```bash
image_tag="demo-$(git rev-parse --short HEAD)"
repository_uri="$(aws cloudformation describe-stacks \
  --stack-name home-service-registry-demo \
  --profile home-service \
  --region us-west-2 \
  --query "Stacks[0].Outputs[?OutputKey=='RepositoryUri'].OutputValue" \
  --output text)"
registry_host="${repository_uri%%/*}"
```

Authenticate Docker without displaying or saving the ECR password:

```bash
aws ecr get-login-password \
  --profile home-service \
  --region us-west-2 \
  | docker login --username AWS --password-stdin "$registry_host"
```

Build, tag, and push:

```bash
docker build --pull --platform linux/arm64 \
  -t "home-service-platform:$image_tag" .

docker tag "home-service-platform:$image_tag" \
  "$repository_uri:$image_tag"

docker push "$repository_uri:$image_tag"
```

ECR scan completion means that the scan ran. It does not mean that the image has
zero vulnerabilities. Review severity, CVE, package, installed version, and fixed
version before describing the image as safe.

### 16.3 Restrict the ALB to the presenter

Obtain the current public IPv4 address without committing it:

```bash
presenter_cidr="$(curl -fsS https://checkip.amazonaws.com)/32"
```

Do not print or save this value in a committed file.

### 16.4 Create the application stack

```bash
aws cloudformation deploy \
  --stack-name home-service-application-demo \
  --template-file infra/cloudformation/application.yaml \
  --capabilities CAPABILITY_IAM \
  --parameter-overrides \
    "ImageUri=$repository_uri:$image_tag" \
    "AllowedIngressCidr=$presenter_cidr" \
    OpenApiEnabled=true \
    DesiredTaskCount=1 \
  --profile home-service \
  --region us-west-2
```

`CAPABILITY_IAM` is an explicit acknowledgement that the template creates the ECS
execution and task roles.

The short demo intentionally uses:

- one Fargate task;
- one small RDS instance;
- no NAT gateway;
- no Multi-AZ database;
- no database backups or deletion protection;
- disabled Container Insights;
- one-day log retention;
- IP-restricted HTTP and temporary Swagger access.

These are cost-conscious demo choices, not a production availability design.

## 17. Find the Application Without Publishing Its URL

Console path:

```text
CloudFormation -> Stacks -> home-service-application-demo -> Outputs
```

The outputs include `ApplicationUrl` and `HealthUrl`. Do not commit or publicly
post the real values.

For a terminal smoke test without printing the URL:

```bash
application_url="$(aws cloudformation describe-stacks \
  --stack-name home-service-application-demo \
  --profile home-service \
  --region us-west-2 \
  --query "Stacks[0].Outputs[?OutputKey=='ApplicationUrl'].OutputValue" \
  --output text)"

curl -fsS "$application_url/actuator/health"
curl -fsS -o /dev/null -w '%{http_code}\n' \
  "$application_url/v3/api-docs"
```

Expected evidence:

- Actuator status is `UP`;
- OpenAPI returns HTTP 200 during the approved Swagger window;
- ECS desired/running/pending counts are `1/1/0`;
- the target group reports a healthy target;
- RDS is available and not publicly accessible;
- CloudWatch receives application logs.

## 18. What to Capture and What to Redact

Recommended screenshots:

1. Swagger endpoint list.
2. Synthetic create/edit/submit/search/claim responses.
3. `/actuator/health` showing `UP`.
4. ECS showing one active service and one running task.
5. Target group showing a healthy target.
6. RDS showing `Available`, encrypted, and `Publicly accessible: No`.
7. CloudWatch showing safe startup or `http_request_completed` logs.
8. ECR showing the immutable image and honest scan summary.
9. CloudFormation showing both stack statuses.

Mask account IDs, emails, ARNs, repository URI prefixes, public/private IPs,
Identity Center identifiers, portal URLs, resource IDs, RDS endpoints, and any
real-person data. Use an opaque rectangle rather than weak blur.

Never capture secret values, access keys, session tokens, MFA QR codes, one-time
codes, passwords, or payment information.

## 19. Complete Cleanup After the Demo

Deletion is destructive and intentionally removes the temporary database, logs,
secret, running task, image, and network. Preserve screenshots before starting.

Delete the application stack first:

```bash
aws cloudformation delete-stack \
  --stack-name home-service-application-demo \
  --profile home-service \
  --region us-west-2

aws cloudformation wait stack-delete-complete \
  --stack-name home-service-application-demo \
  --profile home-service \
  --region us-west-2
```

Then delete the registry stack:

```bash
aws cloudformation delete-stack \
  --stack-name home-service-registry-demo \
  --profile home-service \
  --region us-west-2

aws cloudformation wait stack-delete-complete \
  --stack-name home-service-registry-demo \
  --profile home-service \
  --region us-west-2
```

The order matters: the application task must stop using the ECR image before the
repository is removed.

Confirm that the project stacks are gone:

```bash
aws cloudformation list-stacks \
  --stack-status-filter CREATE_COMPLETE UPDATE_COMPLETE \
  --profile home-service \
  --region us-west-2 \
  --query "StackSummaries[?starts_with(StackName, 'home-service-')].StackName"
```

Also inspect ECR, ECS, RDS, EC2 Load Balancers, Secrets Manager, and CloudWatch log
groups in `us-west-2`. Deletion completion and an empty inventory are stronger
evidence than assuming a console tab disappeared.

Optionally remove Docker's cached registry login:

```bash
docker logout "$registry_host"
```

## 20. Wednesday Presentation Rebuild Checklist

For the Wednesday 4:00 PM America/Phoenix presentation:

1. Confirm the budget and `us-west-2` Region.
2. Run `aws sso login --profile home-service`.
3. Run the Java tests and CloudFormation lint.
4. Deploy the registry stack.
5. Build and push a fresh immutable image tag.
6. Review the ECR scan; do not hide unresolved findings.
7. Detect the current presenter IP and pass only its `/32` value.
8. Deploy the application stack with one task and temporary OpenAPI access.
9. Wait for a healthy ECS target and verify the application flow.
10. Deliver the presentation.
11. Delete application first and registry second.
12. Confirm that the Region contains no remaining project resources.

## 21. Security Rules Carried Forward

- Never use root for routine development.
- Never create a long-lived access key merely to make CLI setup easier.
- Never commit account IDs, emails, IPs, URLs, endpoints, tokens, or passwords.
- Never use the human administrator permission as the ECS task role.
- Never expose RDS publicly for this application.
- Never interpret a completed vulnerability scan as a clean scan.
- Never leave a live demo running because a budget alert is expected to stop it.
- Prefer groups and least-privilege permission sets when the account gains more users.
- Replace temporary HTTP with HTTPS, a domain, application authentication, private
  tasks, controlled egress, backups, Multi-AZ, and deletion protection before any
  long-lived production use.

## 22. Official References

- [Configure AWS CLI with IAM Identity Center](https://docs.aws.amazon.com/cli/latest/userguide/cli-configure-sso.html)
- [IAM Identity Center enablement](https://docs.aws.amazon.com/singlesignon/latest/userguide/enable-identity-center.html)
- [IAM Identity Center MFA](https://docs.aws.amazon.com/singlesignon/latest/userguide/mfa-configure.html)
- [AWS root user best practices](https://docs.aws.amazon.com/IAM/latest/UserGuide/root-user-best-practices.html)
- [AWS Budgets](https://docs.aws.amazon.com/cost-management/latest/userguide/budgets-managing-costs.html)
- [Amazon ECR image scanning](https://docs.aws.amazon.com/AmazonECR/latest/userguide/image-scanning.html)
- [Amazon ECS on Fargate](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/AWS_Fargate.html)
- [Inject Secrets Manager data into ECS](https://docs.aws.amazon.com/AmazonECS/latest/developerguide/secrets-envvar-secrets-manager.html)
- [CloudFormation template validation](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/best-practices.html#validating-templates)
- [AWS::ECR::Repository `EmptyOnDelete`](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-resource-ecr-repository.html)

