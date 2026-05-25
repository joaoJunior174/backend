CREATE TABLE seller_account (
    id              BIGSERIAL PRIMARY KEY,
    seller_id       BIGINT       NOT NULL UNIQUE,
    username        VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE catalog (
    id          BIGSERIAL PRIMARY KEY,
    seller_id   BIGINT       NOT NULL,
    name        VARCHAR(255) NOT NULL,
    status      VARCHAR(32)  NOT NULL DEFAULT 'ENABLED',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_catalog_seller_id ON catalog (seller_id);

CREATE TABLE product (
    id          BIGSERIAL PRIMARY KEY,
    seller_id   BIGINT         NOT NULL,
    sku         VARCHAR(64)    NOT NULL,
    name        VARCHAR(255)   NOT NULL,
    description TEXT,
    price       NUMERIC(12, 4) NOT NULL,
    status      VARCHAR(32)    NOT NULL DEFAULT 'ENABLED',
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_product_seller_sku UNIQUE (seller_id, sku)
);

CREATE INDEX idx_product_seller_id ON product (seller_id);

CREATE TABLE catalog_product (
    catalog_id BIGINT NOT NULL REFERENCES catalog (id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES product (id) ON DELETE CASCADE,
    PRIMARY KEY (catalog_id, product_id)
);

CREATE INDEX idx_catalog_product_product_id ON catalog_product (product_id);

CREATE TABLE sales_order (
    entity_id           BIGSERIAL PRIMARY KEY,
    increment_id        VARCHAR(32)    NOT NULL UNIQUE,
    seller_id           BIGINT         NOT NULL,
    customer_email      VARCHAR(255)   NOT NULL,
    customer_firstname  VARCHAR(255)   NOT NULL,
    customer_lastname   VARCHAR(255),
    state               VARCHAR(32)    NOT NULL,
    status              VARCHAR(32)    NOT NULL,
    grand_total         NUMERIC(12, 4) NOT NULL,
    created_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sales_order_seller_id ON sales_order (seller_id);
CREATE INDEX idx_sales_order_status ON sales_order (status);
CREATE INDEX idx_sales_order_created_at ON sales_order (created_at);

CREATE TABLE sales_order_item (
    item_id     BIGSERIAL PRIMARY KEY,
    order_id    BIGINT         NOT NULL REFERENCES sales_order (entity_id) ON DELETE CASCADE,
    product_id  BIGINT         NOT NULL,
    sku         VARCHAR(64)    NOT NULL,
    name        VARCHAR(255)   NOT NULL,
    qty_ordered NUMERIC(12, 4) NOT NULL,
    price       NUMERIC(12, 4) NOT NULL,
    row_total   NUMERIC(12, 4) NOT NULL
);

CREATE INDEX idx_sales_order_item_order_id ON sales_order_item (order_id);

CREATE TABLE buyer_question (
    id            BIGSERIAL PRIMARY KEY,
    order_id      BIGINT       NOT NULL REFERENCES sales_order (entity_id),
    product_id    BIGINT,
    buyer_id      VARCHAR(64)  NOT NULL,
    text          TEXT         NOT NULL,
    problem_type  VARCHAR(32)  NOT NULL,
    status        VARCHAR(16)  NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    answered_at   TIMESTAMP
);

CREATE INDEX idx_question_order_id ON buyer_question (order_id);
CREATE INDEX idx_question_status ON buyer_question (status);
CREATE INDEX idx_question_problem_type ON buyer_question (problem_type);
CREATE INDEX idx_question_created_at ON buyer_question (created_at);

CREATE TABLE seller_answer (
    id          BIGSERIAL PRIMARY KEY,
    question_id BIGINT       NOT NULL REFERENCES buyer_question (id),
    seller_id   BIGINT       NOT NULL,
    text        TEXT         NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE api_client (
    id                  BIGSERIAL PRIMARY KEY,
    seller_id           BIGINT       NOT NULL,
    name                VARCHAR(255) NOT NULL,
    client_key          VARCHAR(64)  NOT NULL UNIQUE,
    client_secret_hash  VARCHAR(255) NOT NULL,
    scopes              VARCHAR(255) NOT NULL,
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_api_client_seller_id ON api_client (seller_id);
