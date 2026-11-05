# Response format

**Status:** Partly implemented. Current endpoints return DTOs directly; there is no global success envelope or pagination type.

## Current example

The users endpoint returns an array of `UserResponse` records directly. This is the only established success-response shape.

## Proposed standard for new collection endpoints

Choose one pagination contract before adding a paginated endpoint. A practical candidate is:

```json
{
  "items": [],
  "page": 0,
  "size": 20,
  "totalItems": 0,
  "totalPages": 0
}
```

Document whether page numbering starts at zero or one, maximum page size, default sort, and allowed filters. Do not retrofit an envelope around existing responses without deliberately versioning or coordinating the API change.
