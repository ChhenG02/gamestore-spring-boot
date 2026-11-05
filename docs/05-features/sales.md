# Sales and reporting

**Status:** Planned — no implementation exists.

## Feature goal

Provide authorized users with historical sales information and operational reports derived from completed sale records.

## Design questions

- Which statuses count toward revenue and inventory reporting
- Whether cashiers can view only their own sales or all sales
- Date/timezone boundaries for daily, monthly, and shift reports
- Revenue, discount, tax, payment-method, and refund calculations
- Required filters, sorting, pagination, and export formats
- Retention and audit requirements
- Read-model/index strategy after real reporting queries are known

Treat completed sale records as historical facts. Reports should read price and discount snapshots from sale lines, not recalculate old totals from current product values.
