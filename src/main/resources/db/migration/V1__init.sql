CREATE TABLE bank_stocks (
    name     VARCHAR PRIMARY KEY,
    quantity BIGINT  NOT NULL CHECK (quantity >= 0)
);

CREATE TABLE wallet_stocks (
    wallet_id  VARCHAR NOT NULL,
    stock_name VARCHAR NOT NULL,
    quantity   BIGINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (wallet_id, stock_name),
    FOREIGN KEY (stock_name) REFERENCES bank_stocks (name)
);

CREATE TABLE audit_log (
    id         BIGSERIAL PRIMARY KEY,
    type       VARCHAR   NOT NULL,
    wallet_id  VARCHAR   NOT NULL,
    stock_name VARCHAR   NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);
