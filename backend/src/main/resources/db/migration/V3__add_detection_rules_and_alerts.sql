CREATE TABLE detection_rules (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rule_code VARCHAR(80) NOT NULL,
    name VARCHAR(160) NOT NULL,
    event_type VARCHAR(60) NOT NULL,
    match_field VARCHAR(20) NOT NULL,
    threshold_count INT NOT NULL,
    window_seconds INT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_detection_rules_code UNIQUE (rule_code),
    CONSTRAINT chk_detection_rules_match_field CHECK (match_field IN ('SOURCE_IP', 'ACTOR_ID')),
    CONSTRAINT chk_detection_rules_threshold CHECK (threshold_count > 0 AND window_seconds > 0)
);

INSERT INTO detection_rules
    (rule_code, name, event_type, match_field, threshold_count, window_seconds, severity, enabled)
VALUES
    ('LOGIN_FAILURE_BURST', 'Repeated failed logins from one source',
     'LOGIN_FAILED', 'SOURCE_IP', 5, 300, 'HIGH', TRUE);

CREATE TABLE detection_matches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rule_id BIGINT NOT NULL,
    application_id BIGINT NOT NULL,
    trigger_event_id BIGINT NOT NULL,
    dedup_key CHAR(64) NOT NULL,
    subject_key VARCHAR(160) NOT NULL,
    observed_count INT NOT NULL,
    window_started_at TIMESTAMP(6) NOT NULL,
    detected_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    summary VARCHAR(500) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_detection_matches_dedup UNIQUE (dedup_key),
    CONSTRAINT fk_detection_matches_rule FOREIGN KEY (rule_id) REFERENCES detection_rules(id),
    CONSTRAINT fk_detection_matches_application FOREIGN KEY (application_id) REFERENCES monitored_applications(id),
    CONSTRAINT fk_detection_matches_event FOREIGN KEY (trigger_event_id) REFERENCES security_events(id),
    INDEX idx_detection_matches_status_time (status, detected_at),
    INDEX idx_detection_matches_app_time (application_id, detected_at)
);