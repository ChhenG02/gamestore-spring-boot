-- ==========================================
-- Sales & Sale Items (POS)
-- ==========================================

CREATE SEQUENCE IF NOT EXISTS sale_number_seq START WITH 1001 INCREMENT BY 1;

CREATE TABLE sales (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_number VARCHAR(30) NOT NULL UNIQUE,

    cashier_id UUID NOT NULL,
    cashier_name VARCHAR(180) NOT NULL,

    item_count INTEGER NOT NULL,
    subtotal NUMERIC(12, 2) NOT NULL,
    total NUMERIC(12, 2) NOT NULL,

    payment_method VARCHAR(30) NOT NULL DEFAULT 'Cash',
    amount_received NUMERIC(12, 2) NOT NULL,
    change_due NUMERIC(12, 2) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'Completed',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_sales_cashier
        FOREIGN KEY (cashier_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_sales_item_count
        CHECK (item_count > 0),

    CONSTRAINT chk_sales_amounts
        CHECK (subtotal >= 0 AND total >= 0 AND amount_received >= total AND change_due >= 0),

    CONSTRAINT chk_sales_status
        CHECK (status IN ('Completed', 'Refunded', 'Cancelled'))
);

CREATE INDEX idx_sales_cashier_id ON sales(cashier_id);
CREATE INDEX idx_sales_created_at ON sales(created_at DESC);

CREATE TABLE sale_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sale_id UUID NOT NULL,
    product_id UUID NOT NULL,

    product_name VARCHAR(200) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL,
    quantity INTEGER NOT NULL,
    subtotal NUMERIC(12, 2) NOT NULL,

    CONSTRAINT fk_sale_items_sale
        FOREIGN KEY (sale_id)
        REFERENCES sales(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_sale_items_product
        FOREIGN KEY (product_id)
        REFERENCES products(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_sale_items_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_sale_items_prices
        CHECK (unit_price >= 0 AND subtotal >= 0)
);

CREATE INDEX idx_sale_items_sale_id ON sale_items(sale_id);
CREATE INDEX idx_sale_items_product_id ON sale_items(product_id);
