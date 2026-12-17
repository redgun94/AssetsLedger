-- Nullable because existing clients do not have them; the API requires ssn_last4 and address on every save.
ALTER TABLE clients ADD COLUMN ssn_last4 VARCHAR(4);
ALTER TABLE clients ADD COLUMN street VARCHAR(150);
ALTER TABLE clients ADD COLUMN city VARCHAR(100);
ALTER TABLE clients ADD COLUMN state VARCHAR(2);
ALTER TABLE clients ADD COLUMN zip_code VARCHAR(10);

-- Optional: the active loan and the lender working on the client's file.
ALTER TABLE clients ADD COLUMN loan_number VARCHAR(50);
ALTER TABLE clients ADD COLUMN lender VARCHAR(150);
