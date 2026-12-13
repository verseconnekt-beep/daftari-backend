UPDATE users
SET email = phone_number
WHERE email IS NULL OR email = '';
