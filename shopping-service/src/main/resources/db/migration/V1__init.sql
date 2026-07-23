CREATE TABLE cart_items (
    user_id       VARCHAR(36)  NOT NULL,
    product_id    VARCHAR(36)  NOT NULL,
    quantity      INTEGER      NOT NULL,
    selected_size VARCHAR(64),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, product_id)
);

CREATE TABLE favorite_items (
    user_id    VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, product_id)
);

CREATE TABLE orders (
    id                VARCHAR(36)  PRIMARY KEY,
    user_id           VARCHAR(36)  NOT NULL,
    status            VARCHAR(32)  NOT NULL,
    total_price       INTEGER      NOT NULL,
    shipping_line1    VARCHAR(255),
    shipping_city     VARCHAR(255),
    shipping_country  VARCHAR(255),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE order_items (
    id          VARCHAR(36)  PRIMARY KEY,
    order_id    VARCHAR(36)  NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id  VARCHAR(36)  NOT NULL,
    quantity    INTEGER      NOT NULL,
    unit_price  INTEGER      NOT NULL
);

CREATE INDEX idx_orders_user_id ON orders (user_id);
CREATE INDEX idx_order_items_order_id ON order_items (order_id);
