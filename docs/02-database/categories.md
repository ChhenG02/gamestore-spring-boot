# Categories table

**Status:** Planned — no `categories` migration, entity, or API exists yet.

Before implementation, decide and record:

- Whether categories are a single flat list or support parent/child hierarchy.
- Required fields, such as UUID, name, description, status, and audit timestamps.
- Whether the name must be unique globally or unique only within a parent.
- The product relationship cardinality: one category per product or many-to-many.
- Rules for deleting or deactivating a category that has products.
- Query indexes required by product browsing and reporting.

Create this document from the final Flyway migration when the design is approved.
