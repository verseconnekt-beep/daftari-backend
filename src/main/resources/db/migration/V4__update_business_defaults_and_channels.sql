ALTER TABLE businesses ADD COLUMN IF NOT EXISTS mpesa_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE businesses ADD COLUMN IF NOT EXISTS bank_sms_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE businesses ADD COLUMN IF NOT EXISTS cash_enabled BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE businesses ALTER COLUMN tax_rate SET DEFAULT 16.00;
ALTER TABLE businesses ALTER COLUMN backup_enabled SET DEFAULT TRUE;

UPDATE businesses
SET mpesa_enabled = TRUE
WHERE mpesa_enabled IS NULL;

UPDATE businesses
SET bank_sms_enabled = TRUE
WHERE bank_sms_enabled IS NULL;

UPDATE businesses
SET cash_enabled = TRUE
WHERE cash_enabled IS NULL;

UPDATE businesses
SET backup_enabled = TRUE
WHERE backup_enabled IS NULL OR backup_enabled = FALSE;

UPDATE businesses
SET tax_rate = 16.00
WHERE tax_rate IS NULL OR tax_rate = 0.00;
