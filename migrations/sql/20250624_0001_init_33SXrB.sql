CREATE SCHEMA IF NOT EXISTS educational;


CREATE TABLE IF NOT EXISTS educational.classifications (
    id          UUID                      PRIMARY KEY,
    created_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    name        VARCHAR(255)                  NOT NULL,
    short_name  VARCHAR(50)                   NOT NULL,
    description TEXT                              NULL,
    type        VARCHAR(255)                  NOT NULL,
    status      VARCHAR(50)                   NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_classification_type
  ON educational.classifications (type);
