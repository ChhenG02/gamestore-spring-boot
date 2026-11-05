# Products table

**Status:** Planned — no `products` migration, entity, or API exists yet.

Before implementation, decide and record:

- Whether a product represents a game title, a sellable edition/SKU, or both.
- Required identifiers (UUID primary key, SKU/barcode, and any unique external identifier).
- Name, description, category relationship, selling price, cost, stock policy, and active/discontinued status.
- Money representation: use `NUMERIC(precision, scale)` with an explicit currency rule; do not use floating-point values.
- Stock ownership: whether inventory is a product column or its own ledger/table.
- Search and reporting indexes, unique constraints, and deletion/archival policy.

Create this document from the final Flyway migration when the design is approved.
