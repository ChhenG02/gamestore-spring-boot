# Categories management

**Status:** Planned — no implementation exists.

## Feature goal

Administrators should be able to organize products into categories used for browsing, reporting, and management.

## Design checklist

- Flat versus hierarchical taxonomy
- Category name and uniqueness rules
- Product assignment cardinality
- Active/deletion behaviour for categories with products
- List ordering and pagination needs
- ADMIN and CASHIER permissions
- Endpoints, validation errors, and authorization tests

Begin with [categories.md](../02-database/categories.md), then create a Flyway migration, API contract, implementation, and tests.
