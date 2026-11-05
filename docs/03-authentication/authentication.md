# Authentication

**Status:** Planned — no login endpoint or Spring Security request protection is implemented yet.

## Proposed login flow

1. The client submits email and password to the future login endpoint.
2. The backend finds the user by email.
3. The backend verifies the supplied password against `password_hash` using BCrypt.
4. The backend rejects an account whose status is not `ACTIVE`.
5. The backend issues access credentials according to [jwt-standard.md](jwt-standard.md).
6. The client uses the credential on protected requests according to the final API security strategy.

## Decisions required before coding

- Login URL and exact request/response DTOs
- Whether refresh tokens are required, and where/how they are stored and revoked
- Access-token and refresh-token lifetimes
- Password length, complexity, reset, and change rules
- Rate limiting or lockout behaviour after failed attempts
- Logout semantics: client-side credential removal only, or server-side token revocation
- Whether inactive accounts receive a generic authentication error or a status-specific response

Do not publish this flow as an implemented contract until the endpoints, security configuration, and tests exist.
