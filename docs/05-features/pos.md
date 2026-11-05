# Point of sale (POS)

**Status:** Planned — no implementation exists.

## Feature goal

Allow an authorized cashier or administrator to build and complete a sale safely.

## Design questions

- Sale lifecycle: draft, completed, cancelled, refunded, and their allowed transitions
- Product price snapshotting: the completed sale must retain the actual line price even if a product price later changes
- Stock validation and atomic inventory reduction
- Discounts, taxes, payment methods, change, and rounding rules
- Cashier identity and audit trail
- Receipt numbering and printable/exportable receipt requirements
- Concurrent checkout protection and transaction boundaries
- Cancellation/refund effects on stock and financial reporting

Define these rules before adding sale tables or endpoints; POS mistakes are costly because they affect money and inventory.
