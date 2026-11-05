# Users table

**Status:** Implemented by `V1__create_users_table.sql`.

The `users` table stores application accounts. It supports the current development administrator and the planned authentication and authorization features.

| Column | PostgreSQL type | Required | Default | Purpose |
|---|---|---:|---|---|
| `id` | `UUID` | Yes | `gen_random_uuid()` | Primary key |
| `full_name` | `VARCHAR(150)` | Yes | — | Display name |
| `email` | `VARCHAR(255)` | Yes | — | Unique login identifier |
| `password_hash` | `VARCHAR(255)` | Yes | — | BCrypt password hash; never return it in an API response |
| `role` | `VARCHAR(30)` | Yes | `CASHIER` | `ADMIN` or `CASHIER` |
| `status` | `VARCHAR(30)` | Yes | `ACTIVE` | `ACTIVE` or `INACTIVE` |
| `created_at` | `TIMESTAMP` | Yes | `CURRENT_TIMESTAMP` | Creation time |
| `updated_at` | `TIMESTAMP` | Yes | `CURRENT_TIMESTAMP` | Last update time |

## Constraints and indexes

- Primary key: `id`
- Unique constraint: `uk_users_email` on `email`
- Check constraints: `chk_users_role` limits `role` to `ADMIN` or `CASHIER`; `chk_users_status` limits `status` to `ACTIVE` or `INACTIVE`
- Index: `idx_users_status` on `status`
- Foreign keys: none at present

## Entity behaviour

The `User` JPA entity sets both audit fields in `@PrePersist` and changes `updated_at` in `@PreUpdate`. The database defaults protect direct inserts, but there is currently no database trigger to update `updated_at` for direct SQL updates.

## Migration history

| Version | Migration | Effect |
|---:|---|---|
| 1 | `V1__create_users_table.sql` | Creates `users`, its constraints, and `idx_users_status` |

## Development seed account

With the `dev` Spring profile, `DevDataSeeder` creates `admin@gamestore.com` only if it does not already exist. It uses `SEED_ADMIN_PASSWORD`, BCrypt, role `ADMIN`, and status `ACTIVE`. This is development setup, not an authentication endpoint.
