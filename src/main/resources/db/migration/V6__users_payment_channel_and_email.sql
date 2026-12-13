ALTER TABLE users
    ADD COLUMN IF NOT EXISTS email VARCHAR(255);

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS payment_channel VARCHAR(50);

UPDATE users
SET payment_channel = 'MPESA'
WHERE payment_channel IS NULL;

ALTER TABLE users
    ALTER COLUMN payment_channel SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_indexes
        WHERE schemaname = current_schema()
          AND indexname = 'uk_users_email'
    ) THEN
        CREATE UNIQUE INDEX uk_users_email ON users(email);
    END IF;
END $$;
