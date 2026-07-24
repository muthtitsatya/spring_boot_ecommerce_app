ALTER TABLE users ADD COLUMN role VARCHAR(32) NOT NULL DEFAULT 'CUSTOMER';

CREATE TABLE audit_logs (
    id          VARCHAR(36)  PRIMARY KEY,
    actor_id    VARCHAR(36),
    actor_email VARCHAR(255),
    action      VARCHAR(64)  NOT NULL,
    entity_type VARCHAR(64)  NOT NULL,
    entity_id   VARCHAR(64),
    details     TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at DESC);
