CREATE TABLE users (
    id UUID PRIMARY KEY,
    display_name TEXT,
    email TEXT,
    avatar_url TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT users_email_not_blank
        CHECK (email IS NULL OR length(trim(email)) > 0)
);

CREATE TABLE identities (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL
        REFERENCES users(id) ON DELETE CASCADE,
    provider TEXT NOT NULL,
    provider_subject TEXT NOT NULL,
    email TEXT,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT identities_provider_not_blank
        CHECK (length(trim(provider)) > 0),
    CONSTRAINT identities_subject_not_blank
        CHECK (length(trim(provider_subject)) > 0),
    CONSTRAINT identities_provider_subject_unique
        UNIQUE (provider, provider_subject)
);

CREATE INDEX identities_user_id_idx
    ON identities(user_id);

CREATE TABLE sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL
        REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL,
    last_seen_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    reuse_detected_at TIMESTAMPTZ,

    CONSTRAINT sessions_valid_lifetime
        CHECK (expires_at > created_at)
);

CREATE INDEX sessions_user_id_idx
    ON sessions(user_id);

CREATE INDEX sessions_active_user_idx
    ON sessions(user_id)
    WHERE revoked_at IS NULL;

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL
        REFERENCES sessions(id) ON DELETE CASCADE,
    token_hash BYTEA NOT NULL UNIQUE,
    issued_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    revoked_at TIMESTAMPTZ,
    replaced_by_token_id UUID
        REFERENCES refresh_tokens(id),

    CONSTRAINT refresh_tokens_sha256_length
        CHECK (octet_length(token_hash) = 32),
    CONSTRAINT refresh_tokens_valid_lifetime
        CHECK (expires_at > issued_at)
);

CREATE INDEX refresh_tokens_session_id_idx
    ON refresh_tokens(session_id);

CREATE INDEX refresh_tokens_active_session_idx
    ON refresh_tokens(session_id)
    WHERE consumed_at IS NULL AND revoked_at IS NULL;
