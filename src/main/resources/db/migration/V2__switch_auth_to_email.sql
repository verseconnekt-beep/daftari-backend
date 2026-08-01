ALTER TABLE users RENAME COLUMN phone_number TO email;
ALTER TABLE users ALTER COLUMN email TYPE VARCHAR(255);

ALTER TABLE verifications RENAME COLUMN phone_number TO email;
ALTER TABLE verifications ALTER COLUMN email TYPE VARCHAR(255);

DROP INDEX IF EXISTS idx_verifications_phone_type;
CREATE INDEX IF NOT EXISTS idx_verifications_email_type
    ON verifications(email, type, created_at DESC);
