CREATE TABLE orders (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    org_id            BIGINT        NOT NULL,
    external_order_id VARCHAR(64)   NOT NULL,
    product           VARCHAR(200)  NOT NULL,
    amount            NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    status            VARCHAR(20)   NOT NULL
                      CHECK (status IN ('PAID', 'PENDING', 'CANCELLED', 'REFUNDED')),
    order_date        DATE          NOT NULL,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_orders_org_external UNIQUE (org_id, external_order_id)
);

CREATE INDEX idx_orders_org_date ON orders (org_id, order_date);
