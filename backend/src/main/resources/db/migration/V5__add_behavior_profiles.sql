CREATE TABLE behavior_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    actor_id VARCHAR(120) NOT NULL,
    sample_count BIGINT NOT NULL DEFAULT 0,
    mean_requests DOUBLE NOT NULL DEFAULT 0,
    sum_squared_deviations DOUBLE NOT NULL DEFAULT 0,
    current_bucket_start TIMESTAMP(6) NOT NULL,
    current_bucket_count INT NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_behavior_profile_application
        FOREIGN KEY (application_id) REFERENCES monitored_applications(id),
    CONSTRAINT uk_behavior_profile_actor UNIQUE (application_id, actor_id)
);

CREATE TABLE behavior_anomalies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    actor_id VARCHAR(120) NOT NULL,
    bucket_start TIMESTAMP(6) NOT NULL,
    observed_count INT NOT NULL,
    baseline_samples BIGINT NOT NULL,
    baseline_mean DOUBLE NOT NULL,
    baseline_stddev DOUBLE NOT NULL,
    z_score DOUBLE NOT NULL,
    severity VARCHAR(20) NOT NULL,
    detected_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_behavior_anomaly_application
        FOREIGN KEY (application_id) REFERENCES monitored_applications(id),
    CONSTRAINT uk_behavior_anomaly_bucket
        UNIQUE (application_id, actor_id, bucket_start),
    INDEX idx_behavior_anomaly_detected (detected_at)
);
