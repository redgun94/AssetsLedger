-- Store client phones as 10 digits: strip formatting and the leading US country code 1.
-- Rows that do not reduce to 10 digits are left untouched for manual review:
--   SELECT id, phone FROM clients WHERE phone !~ '^[0-9]{10}$';
UPDATE clients
SET phone = CASE
                WHEN regexp_replace(phone, '\D', '', 'g') ~ '^1[0-9]{10}$'
                    THEN substring(regexp_replace(phone, '\D', '', 'g') FROM 2)
                ELSE regexp_replace(phone, '\D', '', 'g')
            END
WHERE phone !~ '^[0-9]{10}$'
  AND regexp_replace(phone, '\D', '', 'g') ~ '^1?[0-9]{10}$';
