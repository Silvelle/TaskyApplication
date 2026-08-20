CREATE TABLE credentials (
    user_id UUID PRIMARY KEY
        REFERENCES users(id) ON DELETE CASCADE,
    password_hash TEXT NOT NULL,
    algorithm TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT credentials_algorithm_supported
        CHECK (algorithm IN ('argon2id'))
);

CREATE TABLE oauth_attempts (
    id UUID PRIMARY KEY,
    state_hash BYTEA NOT NULL UNIQUE,
    nonce_hash BYTEA NOT NULL,
    pkce_verifier_ciphertext BYTEA NOT NULL,
    redirect_uri TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,

    CONSTRAINT oauth_attempts_state_hash_sha256_length
        CHECK (octet_length(state_hash) = 32),
    CONSTRAINT oauth_attempts_nonce_hash_sha256_length
        CHECK (octet_length(nonce_hash) = 32),
    CONSTRAINT oauth_attempts_valid_lifetime
        CHECK (expires_at > created_at)
);

CREATE INDEX oauth_attempts_expires_at_idx
    ON oauth_attempts(expires_at);

CREATE TABLE oauth_completions (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL UNIQUE
        REFERENCES oauth_attempts(id) ON DELETE CASCADE,
    user_id UUID NOT NULL
        REFERENCES users(id) ON DELETE CASCADE,
    completion_code_hash BYTEA NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,

    CONSTRAINT oauth_completions_code_sha256_length
        CHECK (octet_length(completion_code_hash) = 32),
    CONSTRAINT oauth_completions_valid_lifetime
        CHECK (expires_at > created_at)
);

CREATE INDEX oauth_completions_expires_at_idx
    ON oauth_completions(expires_at);
