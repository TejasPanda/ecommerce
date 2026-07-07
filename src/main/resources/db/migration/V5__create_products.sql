CREATE TABLE products
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(255) NOT NULL,
    description TEXT,

    price DECIMAL(10,2) NOT NULL,

    sku CHAR(13) NOT NULL UNIQUE,

    stock_quantity INT NOT NULL DEFAULT 0,

    average_rating DECIMAL(2,1) NOT NULL DEFAULT 0.0,

    review_count INT NOT NULL DEFAULT 0,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_product_price
        CHECK(price > 0),

    CONSTRAINT chk_product_stock
        CHECK(stock_quantity >= 0)
);

CREATE INDEX idx_product_name
ON products(name);

CREATE INDEX idx_product_stock
ON products(stock_quantity);

CREATE INDEX idx_product_rating
ON products(average_rating);