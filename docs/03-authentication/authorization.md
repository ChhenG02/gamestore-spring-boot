# Authorization

**Status:** Planned. `UserRole` currently defines `ADMIN` and `CASHIER`, but no endpoint is protected by role-based authorization yet.

## Current role values

| Role | Meaning |
|---|---|
| `ADMIN` | Store administrator |
| `CASHIER` | Sales/POS user |

## Proposed permission matrix

| Capability | ADMIN | CASHIER | Decision state |
|---|---:|---:|---|
| View dashboard | Yes | Yes | Proposed |
| Manage users | Yes | No | Proposed |
| Manage products | Yes | No | Proposed |
| Manage categories | Yes | No | Proposed |
| Process POS sales | Yes | Yes | Proposed |
| View sales | Yes | To define | Open |
| Manage inventory | Yes | To define | Open |

## Implementation rule

When the matrix is approved, enforce it server-side with Spring Security. Frontend visibility controls improve usability but are never authorization. Add endpoint-level authorization tests for every protected use case.
