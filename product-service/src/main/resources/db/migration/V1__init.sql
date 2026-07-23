CREATE TABLE products (
    id                  VARCHAR(36)   PRIMARY KEY,
    name                VARCHAR(255)  NOT NULL,
    type                VARCHAR(32)   NOT NULL,
    price               INTEGER       NOT NULL,
    off_price           INTEGER,
    is_available        BOOLEAN       NOT NULL DEFAULT true,
    rating              DOUBLE PRECISION NOT NULL DEFAULT 0,
    about               TEXT,
    images              TEXT          NOT NULL DEFAULT '[]',
    sizes_numerical     TEXT,
    sizes_categorical   TEXT,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_products_type ON products (type);

--INSERT INTO products (id, name, type, price, off_price, is_available, rating, about, images, sizes_numerical, sizes_categorical) VALUES
--('prod_a53', 'Samsung Galaxy A53 5G', 'mobile', 460, 300, true, 4.5, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/a53_1.png"]', NULL, NULL),
--('prod_tab_s7', 'Samsung Galaxy Tab S7 FE', 'tablet', 620, NULL, true, 4.2, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/tab_s7_1.png"]', '["8.7 inch"]', NULL),
--('prod_tab_mini', 'iPad Mini', 'tablet', 500, 450, true, 4.7, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/ipad_mini_1.png"]', '["8.3 inch"]', NULL),
--('prod_watch_1', 'Apple Watch Series 8', 'watch', 400, NULL, true, 4.8, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/watch1_1.png"]', '["41", "45"]', NULL),
--('prod_watch_2', 'Samsung Galaxy Watch 5', 'watch', 280, 250, true, 4.3, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/watch2_1.png"]', NULL, '["small", "medium", "large"]'),
--('prod_headphone_1', 'Sony WH-1000XM5', 'headphone', 350, 300, true, 4.9, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/headphone1_1.png"]', NULL, NULL),
--('prod_tv_1', 'LG OLED 55 inch', 'tv', 1200, 999, true, 4.6, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/tv1_1.png"]', '["55"]', NULL),
--('prod_tv_2', 'Samsung QLED 65 inch', 'tv', 1500, NULL, false, 4.4, 'Lorem Ipsum is simply dummy text of the printing and typesetting industry.', '["https://cdn.example.com/products/tv2_1.png"]', '["65"]', NULL);
INSERT INTO products (
    id,
    name,
    type,
    price,
    off_price,
    is_available,
    rating,
    about,
    images,
    sizes_numerical,
    sizes_categorical
) VALUES

(
    'prod_a53',
    'Samsung Galaxy A53 5G',
    'mobile',
    460,
    300,
    true,
    4.5,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/SamsungGalaxyA535G.png?width=1000"]',
    NULL,
    NULL
),

(
    'prod_tab_s7',
    'Samsung Galaxy Tab S7 FE',
    'tablet',
    620,
    NULL,
    true,
    4.2,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/Galaxytabs7fe.jpg?width=1000"]',
    '["8.7 inch"]',
    NULL
),

(
    'prod_tab_mini',
    'iPad Mini',
    'tablet',
    500,
    450,
    true,
    4.7,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/IPad_mini.png?width=1000"]',
    '["8.3 inch"]',
    NULL
),

(
    'prod_watch_1',
    'Apple Watch Series 8',
    'watch',
    400,
    NULL,
    true,
    4.8,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/Apple_Watch_Series_8.jpg?width=1000"]',
    '["41", "45"]',
    NULL
),

(
    'prod_watch_2',
    'Samsung Galaxy Watch 5',
    'watch',
    280,
    250,
    true,
    4.3,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/SAMSUNG_Galaxy_Watch_%285%29.jpg?width=1000"]',
    NULL,
    '["small", "medium", "large"]'
),

(
    'prod_headphone_1',
    'Sony WH-1000XM5',
    'headphone',
    350,
    300,
    true,
    4.9,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://d1ncau8tqf99kp.cloudfront.net/converted/103364_original_local_1200x1050_v3_converted.webp"]',
    NULL,
    NULL
),

(
    'prod_tv_1',
    'LG OLED 55 inch',
    'tv',
    1200,
    999,
    true,
    4.6,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/LG_OLED_TV.jpg?width=1200"]',
    '["55"]',
    NULL
),

(
    'prod_tv_2',
    'Samsung QLED 65 inch',
    'tv',
    1500,
    NULL,
    false,
    4.4,
    'Lorem Ipsum is simply dummy text of the printing and typesetting industry.',
    '["https://commons.wikimedia.org/wiki/Special:FilePath/Samsung_QLED_TV_8K_-_75_inches_-_2018-11-02.jpg?width=1200"]',
    '["65"]',
    NULL
);