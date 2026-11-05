# Database design

## Current schema

The schema is versioned with Flyway SQL files under `src/main/resources/db/migration/`. At present, `V1__create_users_table.sql` is the only application migration and creates `users` plus its constraints and index.

## Schema-change rules

1. Create a new versioned migration such as `V2__create_categories_table.sql`.
2. Never alter a migration already applied to a shared or existing database.
3. Express database invariants with `NOT NULL`, unique, check, foreign-key, and index definitions as appropriate.
4. Keep JPA mappings aligned with the migration; startup validation must pass.
5. Record the final structure in the relevant table document.

## Data conventions

| Topic | Current convention |
|---|---|
| Primary keys | UUIDs |
| Table names | Plural `snake_case` |
| Columns | `snake_case` |
| Enumerated values | Stored as readable uppercase strings and protected by check constraints where needed |
| Timestamps | `TIMESTAMP` columns named `created_at` and `updated_at` when audit timestamps are needed |

## Ownership

Flyway migrations are the database source of truth. Entity annotations mirror the schema for ORM validation, but they must not be used to silently generate production schema changes.

See [users.md](users.md) for the implemented table. [products.md](products.md) and [categories.md](categories.md) are planning checklists, not schema definitions.
