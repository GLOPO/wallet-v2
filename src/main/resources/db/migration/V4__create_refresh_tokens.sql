CREATE TABLE refresh_tokens(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT ,
    token_hash VARCHAR(64) NOT NULL UNIQUE ,
    expires_at TIMESTAMPTZ NOT NULL ,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_refresh_tokens_hash
        CHECK (token_hash ~ '^[a-f0-9]{64}$')
);

CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens(user_id);