
USE banking_system;

-- Insert sample customers
INSERT INTO CUSTOMER (customer_name, email, phone)
VALUES
('Amit Sharma', 'seed.amit@example.com', '9876500001'),
('Neha Verma', 'seed.neha@example.com', '9876500002')
ON DUPLICATE KEY UPDATE email = email;

-- Insert sample accounts for Amit
INSERT INTO ACCOUNT (customer_id, account_number, balance, account_type, status)
SELECT customer_id, 'SEED1001', 25000.00, 'SAVINGS', 'ACTIVE'
FROM CUSTOMER
WHERE email = 'seed.amit@example.com'
ON DUPLICATE KEY UPDATE account_number = account_number;

INSERT INTO ACCOUNT (customer_id, account_number, balance, account_type, status)
SELECT customer_id, 'SEED1002', 15000.00, 'CURRENT', 'ACTIVE'
FROM CUSTOMER
WHERE email = 'seed.amit@example.com'
ON DUPLICATE KEY UPDATE account_number = account_number;

-- Insert sample account for Neha
INSERT INTO ACCOUNT (customer_id, account_number, balance, account_type, status)
SELECT customer_id, 'SEED1003', 30000.00, 'SAVINGS', 'ACTIVE'
FROM CUSTOMER
WHERE email = 'seed.neha@example.com'
ON DUPLICATE KEY UPDATE account_number = account_number;
