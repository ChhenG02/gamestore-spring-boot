# API conventions

## Current contract

| Item | Value |
|---|---|
| Base path | `/api/v1` |
| Implemented endpoint | `GET /api/v1/users` |
| Content type | JSON response produced by Spring MVC |
| Authentication | Not implemented; current endpoint has no security enforcement |

`GET /api/v1/users` returns a JSON array of user summaries. It does not expose `passwordHash` or `updatedAt`. No ordering, pagination, filter, or authorization guarantee is currently implemented.

Example response:

```json
[
  {
    "id": "3f9251e6-6b62-4ef4-a365-d23fc1fedeb4",
    "fullName": "GameStore Admin",
    "email": "admin@gamestore.com",
    "role": "ADMIN",
    "status": "ACTIVE",
    "createdAt": "2026-11-05T09:30:00"
  }
]
```

## Standards to adopt with the next API feature

- Version endpoints under `/api/v1`.
- Use plural resource names and standard HTTP methods/status codes.
- Use request and response DTOs, not entities.
- Validate incoming DTOs with Bean Validation and document validation rules.
- Use ISO-8601 date-time strings in a declared timezone/offset policy.
- Specify deterministic ordering when returning a collection.
- Standardize pagination, filtering, success envelopes (if any), and errors before multiple endpoints depend on them.
- Once security is implemented, document the final authentication header or cookie strategy here.

See [response-format.md](response-format.md) and [error-handling.md](error-handling.md) for proposed formats.
