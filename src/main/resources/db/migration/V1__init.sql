CREATE TABLE IF NOT EXISTS short_url (
    code VARCHAR(16) PRIMARY KEY,
    long_url TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by_key VARCHAR(64),
    custom_alias BOOLEAN NOT NULL DEFAULT FALSE,
    click_count BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_short_url_created_at ON short_url(created_at);
