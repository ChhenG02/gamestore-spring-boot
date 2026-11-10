# Users management

**Status:** Partly implemented.

## Implemented behaviour

| Use case | Status | Notes |
|---|---|---|
| Persist users | Implemented | `users` table and JPA entity |
| List all users | Implemented | `GET /api/v1/users` returns `id`, `fullName`, `email`, `role`, `status`, and `createdAt` |
| Deactivate user | Implemented | `DELETE /api/v1/users/{id}` returns HTTP 200 with a success message |
| Find by email / test existence | Implemented internally | Repository methods used by future use cases and development seeding |
| Seed first administrator | Implemented for `dev` only | Idempotent by email; password is BCrypt-hashed |

## Not implemented

- Create, update, reactivate, or permanently delete users
- Authentication and password changes/reset
- Pagination, filtering, sorting, and deterministic list ordering
- Authentication and role enforcement for the list endpoint
- HTTP exception mapping and input-validation DTOs

## Requirements to define before expanding the module

1. Who can create or change a user and whether an administrator may change their own role/status.
2. Email normalization and case-sensitivity policy. The current database uniqueness constraint follows PostgreSQL's normal `VARCHAR` comparison and does not itself normalize email.
3. Deactivation rules for a cashier who has historical sales.
4. Password lifecycle and audit requirements.
5. List filtering, ordering, pagination, and what user information each role may view.

The data model is documented in [users.md](../02-database/users.md).
