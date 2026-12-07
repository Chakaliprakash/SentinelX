CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(190) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_users_email UNIQUE (email),
    CONSTRAINT chk_app_users_status CHECK (status IN ('ACTIVE', 'DISABLED'))
);

CREATE TABLE app_roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_roles_name UNIQUE (name)
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES app_users(id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES app_roles(id)
);

INSERT INTO app_roles (name) VALUES ('ADMIN'), ('ANALYST'), ('VIEWER');

CREATE TABLE monitored_applications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    api_key_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_monitored_app_status CHECK (status IN ('ACTIVE', 'DISABLED'))
);

CREATE TABLE security_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    event_type VARCHAR(60) NOT NULL,
    actor_id VARCHAR(120),
    source_ip VARCHAR(45),
    endpoint VARCHAR(255),
    http_method VARCHAR(10),
    status_code INT,
    session_reference VARCHAR(120),
    occurred_at TIMESTAMP(6) NOT NULL,
    received_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    metadata JSON,
    PRIMARY KEY (id),
    CONSTRAINT fk_security_events_application FOREIGN KEY (application_id) REFERENCES monitored_applications(id),
    INDEX idx_event_actor_time (actor_id, occurred_at),
    INDEX idx_event_type_time (event_type, occurred_at),
    INDEX idx_event_ip_time (source_ip, occurred_at)
);