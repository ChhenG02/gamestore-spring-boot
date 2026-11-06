# Authentication API Standard

**Version:** 1.0  
**Purpose:** Establish a consistent authentication API design and response contract across all projects and backend frameworks.

---

## 1. Purpose and Design Philosophy

Authentication should follow the same design principles across projects.

Whether the backend is built with Spring Boot, NestJS, Express, Laravel, or another framework, the frontend should interact with authentication endpoints in the same predictable way.

### Core principles

1. **Consistency** — Use the same endpoint names, HTTP methods, and response structures.
2. **Simplicity** — Keep authentication responsibilities focused.
3. **Security** — Never expose passwords, password hashes, or sensitive authentication data.
4. **Separation of concerns** — Authentication, authorization, and user management are separate responsibilities.
5. **Predictability** — Frontend applications should know what to expect from every authentication endpoint.

### Standard authentication flow

```text
Login
  |
  v
Receive Access Token + User Profile
  |
  v
Store Access Token
  |
  v
Check Current User (/me)
  |
  v
Access Protected Resources
  |
  v
Logout
  |
  v
Clear Local Authentication State
```

---

## 2. Standard API Endpoints

Every project should follow this endpoint convention.

| Method | Endpoint | Access | Responsibility |
|---|---|---|---|
| POST | `/api/v1/auth/login` | Public | Authenticate user and issue access token |
| GET | `/api/v1/auth/me` | Protected | Retrieve the currently authenticated user |
| POST | `/api/v1/auth/logout` | Protected | End the client's authenticated session |

### 2.1 Login

**Endpoint**

```http
POST /api/v1/auth/login
```

**Request body**

```json
{
  "email": "admin@example.com",
  "password": "your-password"
}
```

**Successful response — 200 OK**

```json
{
  "accessToken": "eyJhbGciOiJSUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "user": {
    "id": "69381e64-2455-46be-9a69-9a6648ad08d0",
    "fullName": "System Administrator",
    "email": "admin@example.com",
    "role": "ADMIN"
  }
}
```

**Field definitions**

| Field | Type | Description |
|---|---|---|
| accessToken | string | Signed access token |
| tokenType | string | Authentication scheme, normally `Bearer` |
| expiresIn | number | Token lifetime in seconds |
| user.id | UUID/string | Unique user identifier |
| user.fullName | string | User's display name |
| user.email | string | User's email |
| user.role | string | Primary application role |

**Design rules**

- Return the access token and basic user profile together.
- Do not return the user's password or password hash.
- Do not return unnecessary user information.
- Use the same generic authentication error for an incorrect email or password.
- Normalize email addresses consistently before authentication.

### 2.2 Check Current User (Me)

**Endpoint**

```http
GET /api/v1/auth/me
```

**Headers**

```http
Authorization: Bearer <accessToken>
```

**Successful response — 200 OK**

```json
{
  "id": "69381e64-2455-46be-9a69-9a6648ad08d0",
  "fullName": "System Administrator",
  "email": "admin@example.com",
  "role": "ADMIN",
  "status": "ACTIVE"
}
```

**Purpose**

The `/me` endpoint returns the identity of the currently authenticated user.

It should be used when:

- The application initializes.
- The user refreshes the browser.
- The frontend needs to restore the authenticated user profile.
- The application needs to confirm that the current access token is valid.
- The frontend needs the latest user information.

**Design rules**

- Obtain the user identity from the validated access token.
- Never trust a user ID supplied by the frontend to identify the current user.
- Return the latest relevant user information from the backend.
- Do not issue another access token from this endpoint.
- Return `401 Unauthorized` if the token is missing, invalid, or expired.

The `/me` endpoint is not another login endpoint. Its responsibility is to identify the authenticated user.

### 2.3 Logout

**Endpoint**

```http
POST /api/v1/auth/logout
```

**Headers**

```http
Authorization: Bearer <accessToken>
```

**Successful response**

```http
204 No Content
```

**Purpose**

The frontend clears its authentication state and removes its locally stored access token.

For a stateless JWT implementation without token revocation:

- The backend does not automatically invalidate the JWT.
- The token remains valid until its expiration.
- Clearing the token prevents the current client from using it again.
- A server-side revocation mechanism can be introduced later if required.

---

## 3. Standard Error Response

All projects should return a consistent JSON error structure.

**Recommended format**

```json
{
  "status": 401,
  "error": "UNAUTHORIZED",
  "message": "Invalid email or password.",
  "timestamp": "2026-11-06T08:30:00Z"
}
```

### Authentication error cases

| Scenario | HTTP status | Error | Message |
|---|---:|---|---|
| Incorrect credentials | 401 | UNAUTHORIZED | Invalid email or password. |
| Missing access token | 401 | UNAUTHORIZED | Authentication required. Please log in. |
| Invalid access token | 401 | UNAUTHORIZED | Invalid or expired access token. |
| Expired access token | 401 | UNAUTHORIZED | Invalid or expired access token. |
| Insufficient permission | 403 | FORBIDDEN | You do not have permission to perform this action. |
| Invalid request body | 400 | VALIDATION_ERROR | Request validation failed. |

**Important:** Do not reveal whether an email address exists during login. Incorrect email and incorrect password should produce the same public error response.

---

## 4. Access Token Standard

Use access-token-based authentication for protected API requests.

### Recommended initial configuration

| Setting | Standard |
|---|---|
| Token type | JWT |
| Token format | Bearer |
| Signing algorithm | RS256 |
| Access token lifetime | 15 minutes |
| Refresh token | Not required initially |
| Token issuer | Application API |
| Subject | User ID |
| User identity | JWT subject (`sub`) |
| Roles | JWT claim |

### Standard JWT claims

```json
{
  "iss": "gamestore-api",
  "sub": "69381e64-2455-46be-9a69-9a6648ad08d0",
  "email": "admin@example.com",
  "roles": ["ADMIN"],
  "iat": 1793953800,
  "exp": 1793954700
}
```

The example illustrates the intended claim structure. Actual signing and validation must be handled by the backend security implementation.

### Token handling rules

- Sign tokens using a secure signing key.
- Validate the signature, expiration, issuer, and other required claims.
- Never accept an unsigned or unverified token.
- Never expose private signing keys to the frontend.
- Never put passwords or sensitive personal information inside JWT claims.
- Use HTTPS in production.

For the initial implementation, a short-lived access token without a refresh token is sufficient. Introduce refresh-token functionality only when the product requires longer-lived sessions.

---

## 5. Frontend Authentication Standard

The frontend should use the same authentication lifecycle regardless of the backend framework.

### Application initialization

```text
Application starts
       |
       v
Check for access token
       |
       v
Token exists?
   /       \
 No         Yes
 |           |
 v           v
Login     Call GET /auth/me
              |
          +---+---+
          |       |
          v       v
        200      401
          |       |
          v       v
    Set current  Clear token
       user      Redirect login
```

### Login behavior

1. User submits email and password.
2. Frontend sends `POST /api/v1/auth/login`.
3. Backend validates credentials.
4. Backend returns access token and user profile.
5. Frontend stores the access token according to the application's security policy.
6. Frontend updates the authenticated user state.
7. Frontend redirects the user to the application.

### Check current user behavior

1. Application initializes.
2. Frontend checks whether an access token exists.
3. If a token exists, call `/api/v1/auth/me`.
4. If successful, restore the user profile.
5. If unauthorized, clear authentication state and redirect to login.

### Logout behavior

1. Frontend calls `POST /api/v1/auth/logout`.
2. Frontend clears the access token.
3. Frontend clears the current user state.
4. Frontend redirects to the login page.

**Security note:** Prefer secure, HttpOnly cookies when the application architecture supports them. If using bearer tokens in browser storage, assess XSS risks and apply appropriate protections. The token transport and storage strategy should be documented separately from the API response contract.

---

## 6. Authentication vs Authorization

These concepts must remain separate.

| Concept | Responsibility | Example |
|---|---|---|
| Authentication | Identifies who the user is | Login and `/me` |
| Authorization | Determines what the user can access | ADMIN and CASHIER permissions |
| User management | Manages user accounts | Create, update, deactivate users |

### Example

An authenticated user may have the role:

```json
{
  "role": "CASHIER"
}
```

The user is authenticated, but may not have permission to access administrator-only endpoints.

Expected behavior:

- No valid token → `401 Unauthorized`
- Valid token but insufficient permission → `403 Forbidden`
- Valid token with required permission → Continue request

---

## 7. Recommended Backend Architecture

Different frameworks should use their native architecture while maintaining the same API contract.

| Responsibility | Spring Boot | NestJS | Express |
|---|---|---|---|
| Authentication controller | `AuthController` | `AuthController` | Auth routes |
| Authentication business logic | `AuthService` | `AuthService` | Auth service |
| User lookup | `UserRepository` | User repository/service | User repository/service |
| Password verification | `PasswordEncoder` | Password hashing service | Password hashing service |
| JWT creation | `JwtEncoder` | JWT service | JWT library/service |
| JWT validation | Resource Server | JWT Guard/Strategy | JWT middleware |
| Request validation | Jakarta Validation | DTO + ValidationPipe | Validation middleware |
| Error handling | `RestControllerAdvice` | Exception filters | Error middleware |

The framework-specific implementation may differ, but the endpoint behavior and response contract should not.

---

## 8. Standard Authentication Folder Structure

A suggested logical structure:

```text
src/
├── auth/
│   ├── controller/
│   │   └── auth.controller
│   ├── dto/
│   │   ├── login-request
│   │   ├── login-response
│   │   └── current-user-response
│   ├── service/
│   │   └── auth.service
│   ├── guards/
│   │   └── jwt-auth.guard
│   └── strategies/
│       └── jwt.strategy
│
├── users/
│   ├── entity/
│   ├── repository/
│   └── service/
│
├── config/
│   └── security configuration
│
└── common/
    └── exception/
        └── global exception handler
```

This is a logical reference, not a requirement to copy the exact directory structure into every framework.

---

## 9. API Testing Checklist

Every project should test the same authentication scenarios.

### Login

- [ ] Correct email and password → 200
- [ ] Incorrect password → 401
- [ ] Non-existent email → 401
- [ ] Missing email → 400
- [ ] Missing password → 400
- [ ] Inactive account cannot authenticate

### Current user

- [ ] Valid access token → 200
- [ ] Missing access token → 401
- [ ] Invalid access token → 401
- [ ] Expired access token → 401
- [ ] User no longer exists → 401 or another documented authentication failure
- [ ] Inactive user cannot access protected resources

### Logout

- [ ] Valid access token → 204
- [ ] Frontend clears the token
- [ ] Frontend clears the current user state
- [ ] Subsequent requests without a token → 401

### Authorization

- [ ] ADMIN can access administrator-only resources.
- [ ] CASHIER cannot access administrator-only resources.
- [ ] Authenticated users can access permitted resources.

---

## 10. Implementation Standards Across Projects

Use this checklist whenever starting authentication in a new project.

- [ ] Use `/api/v1/auth/login`.
- [ ] Use `/api/v1/auth/me`.
- [ ] Use `/api/v1/auth/logout`.
- [ ] Use the same login request fields.
- [ ] Use the same login response structure.
- [ ] Use the same current-user response structure.
- [ ] Use a consistent JSON error structure.
- [ ] Use Bearer access-token authentication unless the project specifies another transport strategy.
- [ ] Validate tokens on protected routes.
- [ ] Separate authentication from authorization.
- [ ] Never return password hashes.
- [ ] Test the same authentication scenarios.

## 11. Final Design Decision

The authentication API should be treated as a shared architectural standard across personal and business projects.

**The framework is an implementation choice, not a reason to redesign the API contract.**

```text
Same API Contract
       |
       +-- Spring Boot
       |
       +-- NestJS
       |
       +-- Express
       |
       +-- Laravel
       |
       +-- Other Frameworks
```

The objective is to make frontend integration predictable, reduce repeated design decisions, simplify testing, and make future projects easier to develop and maintain.

**Standard authentication contract:**

```text
POST   /api/v1/auth/login
GET    /api/v1/auth/me
POST   /api/v1/auth/logout
```

Build once as a documented standard. Implement according to each framework's best practices.