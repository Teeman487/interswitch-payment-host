-- V1: Create auth_records table
-- Purpose: Master authorization record. One per auth attempt.

CREATE TABLE auth_records (
    id VARCHAR(36) PRIMARY KEY,
    idempotency_key VARCHAR(36) NOT NULL UNIQUE,
    authorization_code VARCHAR(20) UNIQUE,
    pan_last_four VARCHAR(4),
    pan_hash VARCHAR(64) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    channel VARCHAR(10) NOT NULL,
    merchant_name VARCHAR(40),
    merchant_category_code VARCHAR(4),
    terminal_id VARCHAR(8),
    acquirer_id VARCHAR(20) NOT NULL,
    retrieval_reference_number VARCHAR(12),
    system_trace_audit_number VARCHAR(6),
    card_id VARCHAR(36),
    account_id VARCHAR(36),
    hold_id VARCHAR(36),
    response_code VARCHAR(2),
    response_message VARCHAR(255),
    status VARCHAR(15) NOT NULL DEFAULT 'PROCESSING',
    saga_step VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    idempotent_replay BOOLEAN NOT NULL DEFAULT FALSE,
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_auth_idempotency_key ON auth_records(idempotency_key);
CREATE INDEX idx_auth_auth_code ON auth_records(authorization_code);
CREATE INDEX idx_auth_status ON auth_records(status);
CREATE INDEX idx_auth_created_at ON auth_records(created_at);

-- Comments
COMMENT ON TABLE auth_records IS 'Master authorization record - one per auth attempt';
COMMENT ON COLUMN auth_records.idempotency_key IS 'Required header for idempotency';
COMMENT ON COLUMN auth_records.status IS 'PROCESSING, APPROVED, DECLINED, VOIDED, FAILED';
