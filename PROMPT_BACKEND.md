# Need a Hero — Backend Implementation

You are building the backend for "Need a Hero", a freelancer marketplace web app. The API contract is at `docs/openapi.yaml` — implement it exactly.

## Project

- **Repo**: `needahero-backend` (this repo)
- **Tech**: Java 21, Spring Boot 3.4, Hibernate/JPA, Gradle (Kotlin DSL), PostgreSQL 17, Flyway, Keycloak 26, Stripe Connect
- **Group/package**: `it.needahero`

## Architecture

### Package Structure (feature-based, single module)

```
it.needahero
  NeedAHeroApplication.java
  config/          SecurityConfig, KeycloakJwtConfig, StripeConfig, JpaAuditingConfig, WebConfig
  common/
    exception/     GlobalExceptionHandler, ResourceNotFoundException, BusinessRuleException
    model/         BaseEntity (UUID id, Instant createdAt, Instant updatedAt — @MappedSuperclass)
    dto/           PagedResponse
    util/          SecurityUtils (extract keycloakId/JWT from SecurityContext)
  user/            User, HeroProfile, UserSyncService, UserController
  category/        Category, Skill, CategoryController (public, read-only, seeded)
  job/             JobRequest, JobStatus enum, JobService, JobController
  proposal/        Proposal, ProposalStatus enum, ProposalService, ProposalController
  payment/         Payment, PaymentStatus enum, StripeService (thin SDK wrapper), PaymentService, PaymentController, StripeWebhookController
  chat/            Conversation, Message, ChatService, ChatController
  review/          Review, ReviewService (recalculates hero averageRating), ReviewController
  admin/           AdminService, AdminController
```

### Key Dependencies (build.gradle.kts)

- Spring Boot starters: web, data-jpa, validation, oauth2-resource-server, actuator
- `org.postgresql:postgresql` (runtime)
- `org.flyway:flyway-core` + `flyway-database-postgresql`
- `com.stripe:stripe-java:29.2.0`
- `org.mapstruct:mapstruct:1.6.3` + annotation processor
- `org.projectlombok:lombok` + `lombok-mapstruct-binding`
- `org.springframework.boot:spring-boot-docker-compose` (dev only)
- Test: spring-boot-starter-test, spring-security-test, testcontainers (postgresql, junit-jupiter)

### Entities & Relationships

| Entity | Key Fields | Relationships |
|--------|-----------|---------------|
| User | keycloakId (unique), email, firstName, lastName, phone, avatarUrl, role (CUSTOMER/HERO/ADMIN), stripeCustomerId | 1:1 HeroProfile (lazy) |
| HeroProfile | bio, headline, city, province, hourlyRate, stripeAccountId, stripeOnboardingComplete, averageRating, totalReviews, completedJobs | M:M Skill, 1:1 User |
| Category | name (unique), description, iconUrl, sortOrder | 1:M Skill |
| Skill | name | M:1 Category |
| JobRequest | title, description, city, province, remote, budgetMin, budgetMax, status (JobStatus) | M:1 Customer (User), M:1 Category, M:M Skill, 1:M Proposal, 1:1 acceptedProposal |
| Proposal | coverLetter, proposedPrice, estimatedDays, status (ProposalStatus) | M:1 JobRequest, M:1 Hero (User). Unique constraint: (job_request_id, hero_id) |
| Payment | amount, platformFee, heroAmount, currency, stripePaymentIntentId, stripeTransferId, status (PaymentStatus) | 1:1 JobRequest, M:1 Customer, M:1 Hero |
| Conversation | — | M:1 JobRequest, M:1 Customer, M:1 Hero. Unique: (job_request_id, customer_id, hero_id) |
| Message | content, readBySender, readByRecipient | M:1 Conversation, M:1 Sender (User) |
| Review | rating (1-5), comment | M:1 JobRequest, M:1 Reviewer (User), M:1 Hero (User). Unique: (job_request_id, reviewer_id) |

**Enums:**
- JobStatus: DRAFT, OPEN, IN_PROGRESS, COMPLETED, CANCELLED, DISPUTED
- ProposalStatus: PENDING, ACCEPTED, REJECTED, WITHDRAWN
- PaymentStatus: PENDING, ESCROW_HELD, RELEASED, REFUNDED, FAILED

### Spring Security (Keycloak JWT)

- OAuth2 Resource Server with custom `KeycloakRoleConverter` extracting roles from `realm_access.roles` JWT claim
- Roles in Keycloak are prefixed: `ROLE_CUSTOMER`, `ROLE_HERO`, `ROLE_ADMIN`
- Public endpoints: GET categories, GET jobs, GET heroes, GET hero reviews, POST stripe webhook, GET actuator/health
- Admin endpoints: `/api/v1/admin/**` requires ROLE_ADMIN
- Everything else: authenticated
- Ownership checks in service layer (e.g., only job owner can update/cancel/complete)
- `open-in-view: false` always

### Payment Flow (Stripe Connect — Separate Charges + Manual Transfers)

1. Hero onboards: `stripe.accounts.create(type: "express")` → store stripeAccountId → `stripe.accountLinks.create()` → return onboarding URL
2. Customer pays: Create `PaymentIntent` with `transferGroup("job_" + jobId)` → return clientSecret → frontend confirms → webhook `payment_intent.succeeded` → status = ESCROW_HELD
3. Job completed: Calculate commission (12%), create `Transfer` to hero's Connect account → status = RELEASED
4. Dispute/cancel: `stripe.refunds.create()` → status = REFUNDED

### Flyway Migrations

```
V1__create_users.sql
V2__create_categories_and_skills.sql
V3__create_job_requests.sql
V4__create_proposals.sql
V5__create_payments.sql
V6__create_conversations_and_messages.sql
V7__create_reviews.sql
V8__seed_categories_and_skills.sql
```

Key indexes: users(keycloak_id), job_requests(status), job_requests(customer_id), proposals(job_request_id, hero_id), proposals(hero_id), messages(conversation_id, created_at), reviews(hero_id).

### Application Config

- Profiles: `dev` (ddl-auto: update, flyway disabled, show-sql: true), `prod` (ddl-auto: validate, flyway enabled)
- `spring.jpa.open-in-view: false`
- Stripe config via env vars: `STRIPE_API_KEY`, `STRIPE_WEBHOOK_SECRET`
- Keycloak issuer: `spring.security.oauth2.resourceserver.jwt.issuer-uri`
- Commission rate: `stripe.platform-commission-rate: 0.12`

### Dev Infrastructure

`deploy/docker-compose.local.yml` with:
- **postgres**: port 5432, db=needahero, user=needahero, pw=needahero
- **keycloak**: port 9090, start-dev --import-realm, admin/admin
- **keycloak-db**: separate postgres for keycloak
- Keycloak realm JSON at `keycloak/needahero-realm.json` with realm `needahero`, roles (ROLE_CUSTOMER, ROLE_HERO, ROLE_ADMIN), clients (needahero-app: public SPA, needahero-backend: confidential)

### Production Deployment Config (in this repo under deploy/)

- `Dockerfile`: multi-stage (eclipse-temurin:21-jdk build, eclipse-temurin:21-jre runtime, non-root user)
- `docker-compose.prod.yml`: caddy, postgres, keycloak, keycloak-db, backend, frontend (from GHCR), dozzle
- `Caddyfile`: www.needahero.it → frontend + /api/* → backend, auth.needahero.it → keycloak, logs.needahero.it → dozzle
- `.github/workflows/build-and-deploy.yml`: on push to main OR repository_dispatch → build Docker image, push to GHCR, SCP + SSH deploy

## Implementation Order

1. **Scaffold**: Gradle project, dependencies, .gitignore, Spring Boot app class
2. **Dev infra**: docker-compose.local.yml, keycloak realm JSON, init-keycloak-schema.sql
3. **Config**: application.yml, application-dev.yml, application-prod.yml
4. **Auth**: SecurityConfig, KeycloakRoleConverter, SecurityUtils, BaseEntity, User entity, Flyway V1, UserSyncService, UserController
5. **Categories**: Category, Skill entities, Flyway V2, V8 (seed), CategoryController
6. **Jobs**: JobRequest entity, Flyway V3, JobService, JobController (full lifecycle: create, list, search, get, publish, cancel, complete, my jobs)
7. **Proposals**: Proposal entity, Flyway V4, ProposalService (accept state machine), ProposalController
8. **Heroes**: HeroProfile entity, service, controller, Stripe onboarding endpoints
9. **Payments**: Payment entity, Flyway V5, StripeService, PaymentService, WebhookController (intent creation, webhook handling, escrow release)
10. **Chat**: Conversation, Message entities, Flyway V6, ChatService, ChatController
11. **Reviews**: Review entity, Flyway V7, ReviewService (rating recalc), ReviewController
12. **Admin**: AdminService, AdminController
13. **Deployment**: Dockerfile, docker-compose.prod.yml, Caddyfile, GitHub Actions workflow

## API Contract

The complete API spec is at `docs/openapi.yaml`. Implement all endpoints exactly as specified. All response DTOs, request validation, enums, pagination format, and error format must match the contract.
