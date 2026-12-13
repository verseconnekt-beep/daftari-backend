ALTER TABLE verifications
    ADD COLUMN IF NOT EXISTS phone_number VARCHAR(20);

DELETE FROM verifications;

ALTER TABLE verifications
    ALTER COLUMN phone_number SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_verifications_phone_type_created
    ON verifications(phone_number, type, created_at DESC);
