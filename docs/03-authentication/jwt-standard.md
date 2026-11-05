# JWT standard

**Status:** Planned — no JWT library, token endpoint, or validation filter is present in the project.

This document is intentionally a checklist rather than a fictional final token specification. Decide these details before implementation:

| Topic | Required decision |
|---|---|
| Signing algorithm and key management | Approved algorithm; environment-specific secret/key storage and rotation |
| Required claims | Subject/user ID, role(s), issued-at, expiry, issuer, audience, and token ID if revocation is used |
| Access-token lifetime | Short duration appropriate for the frontend threat model |
| Refresh tokens | Whether used; lifetime, rotation, storage, and revocation policy |
| Transport | `Authorization: Bearer <access-token>` or an intentionally designed cookie strategy |
| Validation | Signature, expiry, issuer, audience, and account-status checks |
| Failure response | Standard 401 response without leaking credential details |

Never store signing secrets in Git, return password hashes in claims, or treat a decoded but unverified token as trusted.
