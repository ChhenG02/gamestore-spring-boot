# Error handling

**Status:** Planned — a project-wide exception handler and error schema have not been implemented.

Before adding create/update/authentication endpoints, adopt a single error body. A recommended shape is:

```json
{
  "timestamp": "2026-11-05T09:30:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "One or more fields are invalid.",
  "fieldErrors": [
    { "field": "email", "message": "must be a valid email address" }
  ]
}
```

Use stable, documented codes and avoid returning stack traces, SQL messages, password details, or token-validation internals. Define mappings for at least validation failures (400), unauthenticated requests (401), forbidden actions (403), missing resources (404), conflicts such as duplicate emails (409), and unexpected errors (500).
