# Development roadmap

Each milestone is intended to be a reviewable vertical slice with documentation and tests—not an unbounded foundation phase.

1. **Foundation** — Maven build, local PostgreSQL, Flyway baseline, actuator health check, security/tenant context seam.
2. **Identity and access** — Organization, user, membership schema; password authentication; JWT issuance; role-based authorization tests.
3. **Inventory catalog** — Tenant-scoped products and locations with CRUD endpoints, validation, pagination, and integration tests.
4. **Stock movements** — Receive, issue, and adjust stock through immutable transactions; balance projection; concurrency strategy.
5. **Operations** — Low-stock reporting, audit log, structured logging, metrics, and deployment documentation.

## Definition of done

For a feature to be complete it should include:

- A documented API contract and an authorization decision
- Validation and user-safe error responses
- Tenant-isolation coverage at the integration-test boundary
- A Flyway migration for persistence changes
- Unit tests for rules and PostgreSQL-backed tests where database behavior matters
