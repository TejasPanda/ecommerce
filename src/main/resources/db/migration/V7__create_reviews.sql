CREATE TABLE reviews
(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    rating TINYINT NOT NULL,

    comment TEXT,

    product_id BIGINT NOT NULL,

    user_id BIGINT NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_review_rating
        CHECK(rating BETWEEN 1 AND 5),

    CONSTRAINT fk_review_product
        FOREIGN KEY(product_id)
        REFERENCES products(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_review_user
        FOREIGN KEY(user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT uk_review
        UNIQUE(user_id, product_id)
);

CREATE INDEX idx_review_product
ON reviews(product_id);

CREATE INDEX idx_review_user
ON reviews(user_id);