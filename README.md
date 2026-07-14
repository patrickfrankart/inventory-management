# Stockroom

> A multi-tenant inventory management API designed to demonstrate pragmatic backend architecture with Java and Spring Boot.

Stockroom models the operational core of an inventory platform used by independent companies. Each company manages its own users, locations, products, and stock movements while sharing a single deployed application and PostgreSQL database. The project intentionally favors explicit boundaries, auditable state changes, and documentation that explains *why* a choice was made.

## Why this project exists

This is a portfolio project, not a generic CRUD exercise. It explores the decisions that matter in a real business system:

- How do we prevent one tenant from reading or changing another tenant's records?
- How do we represent inventory as an auditable sequence of movements rather than a mutable number?
- How should role-based access map to business capabilities?
- Which constraints belong in the database as well as the application?

## Planned capabilities

- Organization (tenant) onboarding and membership management
- Role-based access for organization administrators, inventory managers, and viewers
- Products, warehouse locations, stock levels, and stock movement history
- Low-stock alerts and a simple inventory dashboard
- JSON API with validation, problem-detail errors, and OpenAPI documentation

## Architecture at a glance

```mermaid
flowchart LR
    Client["API client"] --> API["Spring Boot API"]
    API --> Security["Spring Security\nJWT authentication + roles"]
    Security --> Tenant["Tenant context\nfrom verified token claim"]
    Tenant --> App["Application services"]
    App --> DB[("PostgreSQL\nshared schema")]
    Flyway["Flyway migrations"] --> DB
```

Tenancy is enforced in the application layer and reflected in the database design: tenant-owned tables include an `organization_id`, and unique constraints include that column. The initial version does not use PostgreSQL row-level security; the rationale and the upgrade path are documented in [ADR 0001](docs/adr/0001-shared-schema-tenancy.md).

## Tech stack

| Concern | Choice | Rationale |
| --- | --- | --- |
| Runtime | Java 21 | Current LTS baseline with modern language features. |
| Application | Spring Boot | Mature web, security, validation, and observability integrations. |
| Persistence | Spring Data JPA + PostgreSQL | Productive relational mapping with robust database constraints. |
| Migrations | Flyway | Versioned, reviewable schema evolution. |
| Security | Spring Security | Stateless JWT authentication and method-level authorization. |
| Testing | JUnit 5, Spring Boot Test, Testcontainers | Fast unit tests plus realistic PostgreSQL integration tests. |

## Documentation

- [Architecture overview](docs/architecture.md)
- [Data model](docs/data-model.md)
- [Development roadmap](docs/roadmap.md)
- [Architecture decision records](docs/adr/README.md)

## Run locally

Prerequisites: Java 21+ and Docker Compose.

```bash
cp .env.example .env
set -a
. ./.env
set +a
docker compose up -d
./mvnw verify
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`. Its public readiness check is available at `GET /actuator/health`; all `/api/**` routes require a signed JWT. `GET /api/v1/me` demonstrates the tenant boundary by returning the user, organization, and roles drawn from verified token claims.

Local database settings in `.env.example` match `compose.yaml`. The application requires `JWT_HMAC_SECRET` to start; source the copied `.env` file as shown above for local use. Its checked-in value is intentionally public and must never be used outside local development.

To reset local database state during early development:

```bash
docker compose down -v
```

## Project status

**Foundation in progress.** The first milestone establishes the build, local PostgreSQL environment, identity schema, health endpoint, and tenant-aware security boundary. Product workflows follow in small, independently reviewable increments.

## License

Distributed under the [MIT License](LICENSE).
