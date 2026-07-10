-- V3: Create audit_events table
-- Purpose: Immutable event log entry. Written once by Kafka consumer.

CREATE TABLE audit_events (
    id VARCHAR(36) PRIMARY KEY,
    event_id VARCHAR(36) NOT NULL UNIQUE,
    topic VARCHAR(50) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    authorization_code VARCHAR(20),
    pan_last_four VARCHAR(4),
    amount DECIMAL(19, 2),
    currency VARCHAR(3),
    response_code VARCHAR(2),
    payload TEXT NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_ae_event_id ON audit_events(event_id);
CREATE INDEX idx_ae_topic ON audit_events(topic);
CREATE INDEX idx_ae_auth_code ON audit_events(authorization_code);
CREATE INDEX idx_ae_occurred_at ON audit_events(occurred_at);

-- Comments
COMMENT ON TABLE audit_events IS 'Immutable event log for audit and compliance';
COMMENT ON COLUMN audit_events.payload IS 'Full JSON event payload';
