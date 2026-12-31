CREATE TABLE wallets (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    user_id BIGINT REFERENCES users(id) ON DELETE RESTRICT UNIQUE ,
    account_number VARCHAR(10) NOT NULL UNIQUE ,
    balance BIGINT NOT NULL DEFAULT 0,
    tier SMALLINT NOT NULL DEFAULT 1,
    type VARCHAR(30) NOT NULL ,
    status VARCHAR(30) NOT NULL ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_wallet_type
                     CHECK ( type IN ('USER', 'SYSTEM')),

    CONSTRAINT chk_wallet_status
                     CHECK ( status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

    CONSTRAINT chk_wallet_account_number
                     CHECK ( account_number ~ '^[0-9]{10}$'),

    CONSTRAINT chk_wallet_balance
                    CHECK (type = 'SYSTEM' OR balance >= 0),

    CONSTRAINT chk_wallet_tier
                    CHECK (tier IN (1, 2, 3)),

    CONSTRAINT chk_wallet_owner_type
                    CHECk (
                        (type = 'USER' AND user_id IS NOT NULL)
                        OR
                        (type = 'SYSTEM' AND user_id IS NULL)
                    )

)