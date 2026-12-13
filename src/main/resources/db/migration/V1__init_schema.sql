CREATE SEQUENCE IF NOT EXISTS incident_ticket_seq START WITH 1001 INCREMENT BY 1;

CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    roles VARCHAR(100) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE incidents (
    id BIGSERIAL PRIMARY KEY,
    recorded_date DATE NOT NULL,
    detection_source VARCHAR(30) NOT NULL,
    category VARCHAR(30) NOT NULL,
    impact_level VARCHAR(30) NOT NULL,
    affected_system VARCHAR(255) NOT NULL,
    impact_scope VARCHAR(255) NOT NULL,
    started_at TIMESTAMP,
    recovered_at TIMESTAMP,
    downtime_minutes BIGINT,
    symptom VARCHAR(1000) NOT NULL,
    root_cause VARCHAR(500),
    temporary_fix VARCHAR(1000),
    resolution_result VARCHAR(500),
    responsible_unit VARCHAR(30) NOT NULL,
    status VARCHAR(25) NOT NULL,
    preventive_action VARCHAR(1000),
    ticket_code VARCHAR(40) NOT NULL UNIQUE,
    backup_activated BOOLEAN NOT NULL DEFAULT FALSE,
    reporter_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_inc_status_date ON incidents (status, recorded_date);
CREATE INDEX idx_inc_impact_cat ON incidents (impact_level, category);

CREATE TABLE incident_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL,
    actor_username VARCHAR(60) NOT NULL,
    from_status VARCHAR(25),
    to_status VARCHAR(25) NOT NULL,
    note VARCHAR(500),
    logged_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_audit_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE
);
