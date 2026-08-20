CREATE TABLE google_login_challenges (
    id UUID PRIMARY KEY,
    nonce_hash BYTEA NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,

    CONSTRAINT google_login_challenges_nonce_sha256_length
        CHECK (octet_length(nonce_hash) = 32),
    CONSTRAINT google_login_challenges_valid_lifetime
        CHECK (expires_at > created_at)
);

CREATE INDEX google_login_challenges_expires_at_idx
    ON google_login_challenges(expires_at);

CREATE INDEX google_login_challenges_active_idx
    ON google_login_challenges(expires_at)
    WHERE consumed_at IS NULL;
