CREATE SCHEMA IF NOT EXISTS educational;

CREATE TABLE IF NOT EXISTS educational.document (
    id          UUID PRIMARY KEY,
    filename    VARCHAR(255) NOT NULL,
    folder_path VARCHAR(500) NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_document_created_at
    ON educational.document (created_at);