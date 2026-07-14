# Architecture decision records

Architecture decision records (ADRs) preserve the context behind choices that would otherwise become invisible in source code. They are lightweight and immutable: a decision that changes is superseded by a new ADR rather than edited to rewrite history.

| ADR | Decision | Status |
| --- | --- | --- |
| [0001](0001-shared-schema-tenancy.md) | Use a shared PostgreSQL schema with tenant-scoped rows | Accepted |
| [0002](0002-role-based-authorization.md) | Use membership roles with method-level authorization | Accepted |
