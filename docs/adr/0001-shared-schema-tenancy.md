# ADR 0001: Use a shared PostgreSQL schema with tenant-scoped rows

- **Status:** Accepted
- **Date:** 2026-07-14

## Context

Stockroom serves multiple organizations. The portfolio needs to demonstrate genuine isolation concerns without making development, migrations, and reporting needlessly complex.

## Decision

Use one PostgreSQL database and shared tables. Every tenant-owned table carries a non-null `organization_id`. Application services obtain the organization only from verified authentication context; repositories require it as a query parameter. Database unique constraints include `organization_id` where a value is only unique within a tenant.

## Consequences

This makes cross-tenant reporting and migrations straightforward, keeps local development inexpensive, and surfaces isolation as a behavior that integration tests can verify. It also means every new query must be correctly scoped, so code review and test coverage are security controls.

PostgreSQL row-level security is intentionally deferred. It would provide defense in depth, but requires a careful connection/role strategy that could obscure the primary demo. An ADR and migration will be added if the project introduces untrusted query paths, reporting users, or a compliance requirement that warrants it.

## Alternatives considered

- **Schema per tenant:** stronger physical separation but complicates migrations and tenant provisioning.
- **Database per tenant:** strongest isolation but operationally disproportionate for this scope.
- **Shared schema with row-level security now:** valuable defense in depth, but more complexity than the first vertical slices need.
