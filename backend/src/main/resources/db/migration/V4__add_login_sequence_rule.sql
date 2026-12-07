ALTER TABLE detection_rules
    ADD COLUMN correlation_event_type VARCHAR(60) NULL AFTER event_type;

INSERT INTO detection_rules
    (rule_code, name, event_type, correlation_event_type, match_field,
     threshold_count, window_seconds, severity, enabled)
VALUES
    ('LOGIN_SUCCESS_AFTER_FAILURES',
     'Successful login after repeated failures',
     'LOGIN_SUCCESS', 'LOGIN_FAILED', 'ACTOR_ID', 3, 600, 'CRITICAL', TRUE);