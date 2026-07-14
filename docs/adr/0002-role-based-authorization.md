# ADR 0002: Use membership roles with method-level authorization

- **Status:** Accepted
- **Date:** 2026-07-14

## Context

Users need different abilities inside an organization, and access rules should remain readable as the API grows.

## Decision

Model a user's role on their organization membership. The first release provides `ORG_ADMIN`, `INVENTORY_MANAGER`, and `INVENTORY_VIEWER`. JWTs carry the authenticated user's organization and role claims. Spring Security checks coarse route access and application services use method-level authorization for business capabilities.

## Consequences

The authorization model is easy to explain and test. It is less flexible than a permission matrix, but avoids prematurely inventing a permission-management UI. Future granular permissions can be introduced behind named authorities while preserving the membership relationship.

## Alternatives considered

- **Global user roles:** cannot represent different responsibilities across organizations.
- **Fine-grained permissions from day one:** flexible, but introduces more administration and policy surface than this demo requires.
- **Controller-only authorization:** insufficient protection for scheduled jobs, message consumers, or future API entry points.
