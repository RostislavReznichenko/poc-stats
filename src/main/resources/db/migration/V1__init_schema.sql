CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    operation VARCHAR(50) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    credit_account VARCHAR(50),
    debit_account VARCHAR(50),
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
);

CREATE TABLE account_stats_total (
    account_id VARCHAR(50) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL DEFAULT 0,
    count BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (account_id, operation)
);

CREATE TABLE account_stats_daily (
    account_id VARCHAR(50) NOT NULL,
    date DATE NOT NULL,
    total_income NUMERIC(19, 2) NOT NULL DEFAULT 0,
    total_outcome NUMERIC(19, 2) NOT NULL DEFAULT 0,
    PRIMARY KEY (account_id, date)
);
