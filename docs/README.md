# GameStore documentation

This directory separates implemented behaviour from planned design. A document marked **Planned** is a design aid, not an API or database contract.

## Reading order

1. [Project overview](01-overview/project-overview.md) and [architecture](01-overview/architecture.md)
2. [Database design](02-database/database-design.md), then the implemented [users table](02-database/users.md)
3. [API conventions](04-api/api-conventions.md) before adding an endpoint
4. The feature document for the module being built

## Documentation status

| Area | Status | Source of truth |
|---|---|---|
| Users schema and list endpoint | Implemented | `V1__create_users_table.sql` and source code |
| Authentication, JWT, authorization | Planned | Documents in `03-authentication/` until implementation and tests exist |
| Products, categories, POS, sales | Planned | Feature documents in `05-features/` |
| Database changes | Implemented process | Flyway migrations in `src/main/resources/db/migration/` |

When code and documentation disagree, treat the Flyway migration as the current database schema and the running API plus tests as the current behaviour. Update these documents in the same change that alters either.
