ALTER TABLE security_events
    ADD COLUMN idempotency_key VARCHAR(100) NULL;

CREATE UNIQUE INDEX uk_security_event_idempotency
    ON security_events (application_id, idempotency_key);
