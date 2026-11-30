CREATE TABLE "user".profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    full_name VARCHAR(100),
    phone_number VARCHAR(20) UNIQUE,
    status VARCHAR(20),
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE "user".settings (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    notifications_enabled BOOLEAN,
    language VARCHAR(10),
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE "user".verifications (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    type VARCHAR(30),
    status VARCHAR(20),
    verified_at TIMESTAMPTZ,
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.credentials (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallet.accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    account_num VARCHAR(20) NOT NULL UNIQUE,
    balance NUMERIC(20,2) NOT NULL,
    currency CHAR(3) NOT NULL,
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wallet.transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    account_id BIGINT NOT NULL,
    reference_num VARCHAR(50) NOT NULL UNIQUE,
    type VARCHAR(20),
    amount NUMERIC(20,2),
    status VARCHAR(20),
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id) REFERENCES wallet.accounts(id)
);

CREATE TABLE wallet.topups (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    account_id BIGINT NOT NULL,
    transaction_id BIGINT NOT NULL UNIQUE,
    amount NUMERIC(20,2) NOT NULL,
    payment_method VARCHAR(30),
    status VARCHAR(20),
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_topups_account
        FOREIGN KEY (account_id) REFERENCES wallet.accounts(id),
    CONSTRAINT fk_topups_transaction
        FOREIGN KEY (transaction_id) REFERENCES wallet.transactions(id)
);

CREATE TABLE wallet.transfers (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    source_account_id BIGINT NOT NULL,
    destination_account_num VARCHAR(20) NOT NULL,
    transaction_id BIGINT NOT NULL UNIQUE,
    amount NUMERIC(20,2) NOT NULL,
    status VARCHAR(20),
    dtime_created TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dtime_updated TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transfers_source_account
        FOREIGN KEY (source_account_id) REFERENCES wallet.accounts(id),
    CONSTRAINT fk_transfers_transaction
        FOREIGN KEY (transaction_id) REFERENCES wallet.transactions(id)
);
