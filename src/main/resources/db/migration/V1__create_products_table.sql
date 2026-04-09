CREATE TABLE products (
                          id           UUID            PRIMARY KEY,
                          name         VARCHAR(255)    NOT NULL UNIQUE,
                          description  VARCHAR(1000),
                          price        NUMERIC(19, 2)  NOT NULL CHECK (price > 0),
                          quantity     INTEGER         NOT NULL CHECK (quantity >= 0),
                          created_at   TIMESTAMPTZ     NOT NULL,
                          updated_at   TIMESTAMPTZ     NOT NULL,
                          version      BIGINT          NOT NULL DEFAULT 0
);

CREATE INDEX idx_products_name ON products (name);
CREATE INDEX idx_products_created_at ON products (created_at DESC);