
USE banking_system;

-- 1. TOP 10 ACCOUNTS BY TRANSACTION VOLUME
SELECT
    a.account_id,
    a.account_number,
    COUNT(*) AS total_transactions
FROM (
    SELECT from_account AS account_id
    FROM BANK_TRANSACTION
    WHERE from_account IS NOT NULL

    UNION ALL

    SELECT to_account AS account_id
    FROM BANK_TRANSACTION
    WHERE to_account IS NOT NULL
) t
JOIN ACCOUNT a ON a.account_id = t.account_id
GROUP BY a.account_id, a.account_number
ORDER BY total_transactions DESC
LIMIT 10;


-- 2. FAILED TRANSACTIONS GROUPED BY REASON
SELECT
    error_message AS failure_reason,
    COUNT(*) AS total_failures
FROM FAILED_TRANSACTION
GROUP BY error_message
ORDER BY total_failures DESC;


-- 3. DAILY TRANSACTION AMOUNT BY TYPE
SELECT
    DATE(created_at) AS transaction_date,
    transaction_type,
    COUNT(*) AS total_transactions,
    SUM(amount) AS total_amount
FROM BANK_TRANSACTION
WHERE status = 'SUCCESS'
GROUP BY DATE(created_at), transaction_type
ORDER BY transaction_date DESC;


-- 4. ACCOUNTS WITH MORE THAN 10 TRANSACTIONS
SELECT
    a.account_id,
    a.account_number,
    COUNT(*) AS total_transactions
FROM (
    SELECT from_account AS account_id
    FROM BANK_TRANSACTION
    WHERE from_account IS NOT NULL

    UNION ALL

    SELECT to_account AS account_id
    FROM BANK_TRANSACTION
    WHERE to_account IS NOT NULL
) t
JOIN ACCOUNT a ON a.account_id = t.account_id
GROUP BY a.account_id, a.account_number
HAVING COUNT(*) > 10
ORDER BY total_transactions DESC;


-- 5. COMPLETE TRANSACTION HISTORY FOR CUSTOMER ID 1
SELECT
    bt.transaction_id,
    bt.transaction_type,
    bt.amount,
    bt.status,
    bt.created_at,
    bt.from_account,
    fa.account_number AS from_account_number,
    bt.to_account,
    ta.account_number AS to_account_number
FROM BANK_TRANSACTION bt
LEFT JOIN ACCOUNT fa
    ON bt.from_account = fa.account_id
LEFT JOIN ACCOUNT ta
    ON bt.to_account = ta.account_id
WHERE fa.customer_id = 1
   OR ta.customer_id = 1
ORDER BY bt.created_at DESC;


-- ADDITIONAL USEFUL QUERIES

-- Transactions by type
SELECT transaction_type, COUNT(*) AS total_transactions
FROM BANK_TRANSACTION
GROUP BY transaction_type;

-- Transactions by status
SELECT status, COUNT(*) AS total
FROM BANK_TRANSACTION
GROUP BY status;

-- Recent 20 transactions
SELECT *
FROM BANK_TRANSACTION
ORDER BY created_at DESC
LIMIT 20;

-- Audit summary
SELECT action, COUNT(*) AS total
FROM TRANSACTION_AUDIT
GROUP BY action;

-- Failed transaction history
SELECT *
FROM FAILED_TRANSACTION
ORDER BY failed_at DESC;

-- Account balances
SELECT account_id, account_number, balance
FROM ACCOUNT
ORDER BY account_id;

-- Index inspection
SHOW INDEX FROM BANK_TRANSACTION;


-- THREE QUERY EXECUTION PLANS

-- 1. Transaction lookup by primary key
EXPLAIN
SELECT *
FROM BANK_TRANSACTION
WHERE transaction_id = 'sample-id';

-- 2. Account transaction lookup
EXPLAIN
SELECT *
FROM BANK_TRANSACTION
WHERE from_account = 1 OR to_account = 1;

-- 3. Daily transaction summary
EXPLAIN
SELECT
    DATE(created_at),
    transaction_type,
    SUM(amount)
FROM BANK_TRANSACTION
WHERE status = 'SUCCESS'
GROUP BY DATE(created_at), transaction_type;
