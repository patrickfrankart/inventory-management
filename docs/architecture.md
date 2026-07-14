# Architecture overview

## Goals and constraints

Stockroom is a modular monolith. That is deliberate: the domain is cohesive, a single deployable keeps the demo approachable, and module boundaries can be exercised without paying a distributed-systems tax. The codebase will be organized by feature and layer within each feature rather than as one global `controller` / `service` / `repository` hierarchy.

The primary correctness property is tenant isolation: a request authenticated for organization A must never retrieve or mutate organization B's data, even if it supplies B's identifier.

## Request flow

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Spring Security
    participant T as TenantContext
    participant A as Application service
    participant R as Repository
    participant P as PostgreSQL

    C->>S: Bearer JWT
    S->>S: Validate signature, expiry, issuer
    S->>T: Extract organization_id + roles
    T->>A: Tenant-scoped request
    A->>R: Query scoped by organization_id
    R->>P: Parameterized SQL
    P-->>R: Tenant-owned records only
    R-->>A: Domain data
    A-->>C: Response
```

Authentication establishes identity; the organization identifier comes from a verified token claim, never from a request header or path parameter. Application services receive the current organization through a small tenant-context abstraction. Repository methods make the tenant scope explicit.

## Modules

| Module | Owns | Depends on |
| --- | --- | --- |
| `identity` | users, organizations, memberships, roles | `shared` |
| `inventory` | products, locations, balances, stock movements | `identity`, `shared` |
| `reporting` | read-optimized inventory views and low-stock queries | `inventory`, `shared` |
| `shared` | security context, errors, time, auditing primitives | Spring framework only |

Dependencies point inward toward the domain/application code. Web and persistence adapters remain replaceable details; controllers do not contain business rules and entities are not returned directly from the API.

## Security model

Every access token represents exactly one active organization. The `memberships` table permits a user to belong to more than one organization, but the token's verified `organization_id` establishes one unambiguous scope for each request. A future organization-switching workflow can issue a fresh token without a destructive data migration.

| Role | Capabilities |
| --- | --- |
| `ORG_ADMIN` | Manage organization members, roles, and all inventory operations. |
| `INVENTORY_MANAGER` | Manage products, locations, and stock movements. |
| `INVENTORY_VIEWER` | Read inventory data only. |

Authorization happens twice when appropriate: route-level rules reject obviously unauthorized calls and method-level checks protect application use cases from future entry points.

## Data integrity and auditability

Stock is derived from immutable stock movements. A materialized/current balance may be maintained for query performance, but it is an optimization—not the authoritative audit trail. Inventory-changing operations will be transactional and record actor, timestamp, reason, and correlation ID.

PostgreSQL remains the final integrity boundary. Foreign keys, `NOT NULL` constraints, checks, and tenant-inclusive unique constraints complement validation in the API.

## Non-goals for the first release

- Per-tenant schemas or databases
- A user interface
- Full OAuth authorization-server implementation
- Distributed services or event streaming
- Multi-currency valuation and accounting integration

These omissions keep the initial scope focused while leaving documented extension points.
