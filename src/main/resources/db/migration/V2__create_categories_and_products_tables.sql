
-- ==========================================
-- Categories
-- ==========================================

CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(100) NOT NULL,
    description TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_categories_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

-- Prevent duplicate category names regardless of letter case
CREATE UNIQUE INDEX uk_categories_name_lower
    ON categories (LOWER(name));


-- ==========================================
-- Products
-- ==========================================

CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    category_id UUID NOT NULL,

    name VARCHAR(200) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    description TEXT,

    selling_price NUMERIC(12, 2) NOT NULL,

    image_url TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_products_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_products_selling_price
        CHECK (selling_price >= 0)
);

-- SKU must be unique regardless of letter case
CREATE UNIQUE INDEX uk_products_sku_lower
    ON products (LOWER(sku));

-- Improve category filtering and joins
CREATE INDEX idx_products_category_id
    ON products(category_id);

-- Improve product status filtering
CREATE INDEX idx_products_status
    ON products(status);
