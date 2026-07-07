-- ==========================================================
-- Vxx__seed_initial_data.sql
--
-- Seeds:
-- 1. ADMIN user
-- 2. Categories
-- 3. Sample product
-- ==========================================================

-- ----------------------------------------------------------
-- Get ADMIN role id
-- ----------------------------------------------------------

SET @admin_role_id = (
    SELECT id
    FROM roles
    WHERE name = 'ADMIN'
);

-- ----------------------------------------------------------
-- Seed Admin User
--
-- Email    : admin@meckeys.com
-- Password : Admin@123
--
-- Replace the password hash below with one generated
-- by BCryptPasswordEncoder.
-- ----------------------------------------------------------

INSERT INTO users (
    first_name,
    last_name,
    email,
    phone,
    password,
    role_id,
    billing_address_id,
    shipping_address_id
)
VALUES (
    'Admin',
    'User',
    'admin@meckeys.com',
    '9999999909',

    '$2a$12$b1LnDLkXtpICv6vH2cLuEO6pZRICqj5rDFQn4tGCWtbv3WkLgO2LC',

    @admin_role_id,

    NULL,
    NULL
);

-- ----------------------------------------------------------
-- Seed Categories
-- ----------------------------------------------------------

INSERT INTO categories (name)
VALUES
    ('Keyboard'),
    ('Mouse'),
    ('Switch'),
    ('Keycap');

-- ----------------------------------------------------------
-- Get Keyboard category id
-- ----------------------------------------------------------

SET @keyboard_category_id = (
    SELECT id
    FROM categories
    WHERE name = 'Keyboard'
);

-- ----------------------------------------------------------
-- Seed Sample Product
-- ----------------------------------------------------------

INSERT INTO products (
    name,
    description,
    price,
    sku,
    stock_quantity,
    average_rating,
    review_count
)
VALUES (
    'Keychron K2 V2',
    '75% Wireless Mechanical Keyboard',
    7999.00,
    '8901234567890',
    25,
    0.0,
    0
);

SET @product_id = LAST_INSERT_ID();

-- ----------------------------------------------------------
-- Product -> Category Mapping
-- ----------------------------------------------------------

INSERT INTO product_categories (
    product_id,
    category_id
)
VALUES (
    @product_id,
    @keyboard_category_id
);