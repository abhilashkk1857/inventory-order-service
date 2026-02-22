CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE products (
    product_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    price NUMERIC(10, 2) NOT NULL
);

CREATE TABLE inventory (
    product_id UUID PRIMARY KEY,
    stock_available INTEGER NOT NULL CHECK ( stock_available >= 0 ),

    CONSTRAINT fk_inventory_product
                       FOREIGN KEY (product_id)
                       REFERENCES products(product_id)
);

CREATE TABLE orders (
    order_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_order_product
                    FOREIGN KEY (product_id)
                    REFERENCES products(product_id),

    CONSTRAINT chk_order_expiry
                    CHECK ( expires_at > created_at ),

    CONSTRAINT chk_order_status
                    CHECK ( status IN ('CREATED', 'CONFIRMED', 'CANCELLED') )
);