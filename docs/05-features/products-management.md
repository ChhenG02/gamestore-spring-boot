# Products management

**Status:** Planned — no implementation exists.

## Feature goal

Administrators should be able to manage the catalogue of sellable games or editions. The precise product model must be agreed before schema work begins.

## Design checklist

- Product fields and SKU/edition model
- Category relationship
- Price, currency, tax, discount, and cost rules
- Active/discontinued and deletion policy
- Stock/inventory ownership and low-stock rules
- Search, filtering, sorting, and pagination
- ADMIN and CASHIER permissions
- Endpoints, validation errors, and authorization tests

Begin with [products.md](../02-database/products.md), then create a Flyway migration, API contract, implementation, and tests.
