-- Logout sets this to now(): access tokens issued up to that moment are rejected.
-- NULL means the user never logged out, so every unexpired token is valid.
ALTER TABLE users ADD COLUMN tokens_valid_from TIMESTAMPTZ;
