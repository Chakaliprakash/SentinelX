CREATE TABLE incidents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    subject_key VARCHAR(160) NOT NULL,
    title VARCHAR(180) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
    first_seen TIMESTAMP(6) NOT NULL,
    last_seen TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_incident_application
        FOREIGN KEY (application_id) REFERENCES monitored_applications(id),
    INDEX idx_incident_app_last_seen (application_id, last_seen),
    INDEX idx_incident_subject_status (application_id, subject_key, status)
);

CREATE TABLE incident_detection_matches (
    incident_id BIGINT NOT NULL,
    detection_match_id BIGINT NOT NULL,
    PRIMARY KEY (incident_id, detection_match_id),
    CONSTRAINT fk_incident_match_incident
        FOREIGN KEY (incident_id) REFERENCES incidents(id),
    CONSTRAINT fk_incident_match_detection
        FOREIGN KEY (detection_match_id) REFERENCES detection_matches(id)
);

CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_email VARCHAR(190) NOT NULL,
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id BIGINT NOT NULL,
    details VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_audit_entity_time (entity_type, entity_id, created_at)
);
