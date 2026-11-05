# Architecture

GameStore uses a feature-oriented package structure. A feature owns its web layer, application service, persistence mapping, DTOs, and repository.

```text
HTTP request
  -> controller              maps HTTP to application calls
  -> service                 contains use-case/business logic
  -> repository              loads and persists entities
  -> PostgreSQL

Flyway migrations ----------> PostgreSQL schema
```

## Current users feature

```text
com.gamestore.users/
├── controller/UserController.java
├── dto/UserResponse.java
├── entity/User.java
├── entity/UserRole.java
├── entity/UserStatus.java
├── repository/UserRepository.java
└── service/UserService.java
```

`UserController` exposes `GET /api/v1/users`. `UserService` maps `User` entities to `UserResponse`, which deliberately excludes `passwordHash`. `UserRepository` uses Spring Data JPA. `DevDataSeeder`, in the separate `config` package, creates a development administrator only when the `dev` profile is active.

## Rules for new features

- Keep controllers thin: HTTP mapping, request validation, and response status only.
- Put feature business rules and transaction boundaries in services.
- Do not expose entities or password hashes directly as API responses.
- Make schema changes with a new Flyway migration; Hibernate runs with `ddl-auto: validate`.
- Add tests for validation, business rules, authorization, and database constraints as each module is built.
