ALTER TABLE verifications
    ALTER COLUMN email DROP NOT NULL;

UPDATE verifications
SET email = phone_number
WHERE email IS NULL
  AND phone_number IS NOT NULL;
