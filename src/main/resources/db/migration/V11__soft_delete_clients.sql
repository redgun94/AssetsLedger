-- Deactivated clients keep their row; deleted_at hides them from the API.
ALTER TABLE clients ADD COLUMN deleted_at TIMESTAMP;

-- Only active clients need a unique email, so a deactivated client's email can be used again.
ALTER TABLE clients DROP CONSTRAINT uq_clients_loan_officer_email;
CREATE UNIQUE INDEX uq_clients_loan_officer_email_active ON clients (loan_officer_id, email) WHERE deleted_at IS NULL;
