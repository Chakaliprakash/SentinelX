ALTER TABLE monitored_applications
    ADD CONSTRAINT uk_monitored_applications_api_key_hash UNIQUE (api_key_hash);

CREATE INDEX idx_monitored_applications_status
    ON monitored_applications (status);