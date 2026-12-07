CREATE TABLE response_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    incident_id BIGINT NOT NULL,
    action_type VARCHAR(40) NOT NULL,
    target_reference VARCHAR(160) NOT NULL,
    justification VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    requested_by VARCHAR(190) NOT NULL,
    reviewed_by VARCHAR(190),
    review_note VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    reviewed_at TIMESTAMP(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_response_request_incident
        FOREIGN KEY (incident_id) REFERENCES incidents(id),
    INDEX idx_response_status_created (status, created_at)
);
