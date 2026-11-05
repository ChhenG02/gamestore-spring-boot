# Project overview

GameStore is a Spring Boot backend for a video game store management system. It is developed alongside the GameStore Angular frontend.

## Current scope

The application currently provides a persisted `users` module:

- PostgreSQL schema management with Flyway
- `users` table with roles and account status
- Development-only initial administrator seeding
- `GET /api/v1/users` to return user summaries

## Planned scope

Products, categories, inventory, POS, sales, authentication, JWT security, and authorization are planned. Their presence in this documentation is not evidence of an implemented endpoint or database table.

## Technology

| Concern | Technology |
|---|---|
| Language/runtime | Java 21 |
| Application framework | Spring Boot 4.1.2 |
| Persistence | Spring Data JPA and Hibernate |
| Database | PostgreSQL 17 (local Docker image) |
| Schema migrations | Flyway |
| Password hashing | BCrypt (`spring-security-crypto`) |
| HTTP API | Spring Web MVC |

## Local development

Follow the root [README](../../README.md) to configure environment variables, start PostgreSQL, run the `dev` profile, and execute Maven commands.
