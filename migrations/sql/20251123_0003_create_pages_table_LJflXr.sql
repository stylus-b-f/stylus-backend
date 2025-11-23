CREATE TABLE IF NOT EXISTS educational.pages (
    id               UUID PRIMARY KEY,
    document_id      UUID NOT NULL,
    page_number      INT NOT NULL,
    text_generate_ai TEXT NULL,
    user_text        TEXT NULL,
    rating           INT NULL,
    created_at       TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_pages_document
        FOREIGN KEY (document_id) REFERENCES educational.document (id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_pages_document_id
    ON educational.pages (document_id);

CREATE INDEX IF NOT EXISTS idx_pages_page_number
    ON educational.pages (page_number);