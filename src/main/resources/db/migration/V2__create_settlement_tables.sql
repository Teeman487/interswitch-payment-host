-- V2: Create settlement_batches and settlement_records tables

-- Settlement batches table
CREATE TABLE settlement_batches (
    id VARCHAR(36) PRIMARY KEY,
    batch_id VARCHAR(50) NOT NULL UNIQUE,
    batch_date DATE NOT NULL,
    status VARCHAR(15) NOT NULL DEFAULT 'RECEIVED',
    total_records INTEGER NOT NULL DEFAULT 0,
    settled INTEGER NOT NULL DEFAULT 0,
    failed INTEGER NOT NULL DEFAULT 0,
    voided INTEGER NOT NULL DEFAULT 0,
    accepted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Settlement records table
CREATE TABLE settlement_records (
    id VARCHAR(36) PRIMARY KEY,
    batch_id VARCHAR(50) NOT NULL REFERENCES settlement_batches(batch_id),
    settlement_id VARCHAR(36) NOT NULL UNIQUE,
    authorization_code VARCHAR(20) NOT NULL,
    settlement_amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    failure_reason VARCHAR(255),
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_sb_batch_id ON settlement_batches(batch_id);
CREATE INDEX idx_sb_status ON settlement_batches(status);
CREATE INDEX idx_sr_batch_id ON settlement_records(batch_id);
CREATE INDEX idx_sr_settlement_id ON settlement_records(settlement_id);
CREATE INDEX idx_sr_auth_code ON settlement_records(authorization_code);
CREATE INDEX idx_sr_status ON settlement_records(status);

-- Comments
COMMENT ON TABLE settlement_batches IS 'End-of-day settlement batch files';
COMMENT ON TABLE settlement_records IS 'Individual records within a settlement batch';
