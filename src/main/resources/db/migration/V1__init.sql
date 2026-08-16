CREATE TABLE restaurants (
    id          UUID PRIMARY KEY,
    name        VARCHAR(255)     NOT NULL,
    address     VARCHAR(500),
    phone       VARCHAR(50),
    email       VARCHAR(255),
    qr_token    UUID             NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ      NOT NULL,
    updated_at  TIMESTAMPTZ      NOT NULL
);

CREATE TABLE admin_users (
    id             UUID PRIMARY KEY,
    username       VARCHAR(100)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255)  NOT NULL,
    role           VARCHAR(30)   NOT NULL,
    restaurant_id  UUID          REFERENCES restaurants(id) ON DELETE CASCADE,
    created_at     TIMESTAMPTZ   NOT NULL
);

CREATE TABLE menu_categories (
    id             UUID PRIMARY KEY,
    restaurant_id  UUID          NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    name           VARCHAR(255)  NOT NULL,
    display_order  INTEGER       NOT NULL DEFAULT 0
);

CREATE TABLE menu_items (
    id             UUID PRIMARY KEY,
    restaurant_id  UUID           NOT NULL REFERENCES restaurants(id) ON DELETE CASCADE,
    category_id    UUID           NOT NULL REFERENCES menu_categories(id) ON DELETE CASCADE,
    name           VARCHAR(255)   NOT NULL,
    description    VARCHAR(1000),
    price          NUMERIC(10,2)  NOT NULL,
    image_url      VARCHAR(500),
    active         BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_admin_users_restaurant_id ON admin_users(restaurant_id);
CREATE INDEX idx_menu_categories_restaurant_id ON menu_categories(restaurant_id);
CREATE INDEX idx_menu_items_restaurant_id ON menu_items(restaurant_id);
CREATE INDEX idx_menu_items_category_id ON menu_items(category_id);
