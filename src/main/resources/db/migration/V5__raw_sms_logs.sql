CREATE TABLE IF NOT EXISTS raw_sms_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    business_id BIGINT NOT NULL REFERENCES businesses(id) ON DELETE CASCADE,
    sender VARCHAR(50) NOT NULL DEFAULT 'MPESA',
    raw_text TEXT NOT NULL,
    unique_hash VARCHAR(64) UNIQUE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'PARSED', 'FAILED')),
    error_message TEXT,
    sms_timestamp TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_raw_sms_logs_business_id ON raw_sms_logs(business_id);
CREATE INDEX IF NOT EXISTS idx_raw_sms_logs_status ON raw_sms_logs(status);
CREATE INDEX IF NOT EXISTS idx_raw_sms_logs_sms_timestamp ON raw_sms_logs(sms_timestamp);

-- Optional: Link the parsed transaction back to the exact SMS that created it
ALTER TABLE transactions
    ADD COLUMN IF NOT EXISTS raw_sms_log_id BIGINT REFERENCES raw_sms_logs(id) ON DELETE SET NULL;