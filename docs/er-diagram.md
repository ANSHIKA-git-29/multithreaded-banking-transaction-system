
# Entity Relationship Diagram

## Overview

The database consists of five main entities:

1. CUSTOMER
2. ACCOUNT
3. BANK_TRANSACTION
4. TRANSACTION_AUDIT
5. FAILED_TRANSACTION

## ER Diagram

```mermaid
erDiagram
    CUSTOMER ||--o{ ACCOUNT : owns
    ACCOUNT ||--o{ BANK_TRANSACTION : sends
    ACCOUNT ||--o{ BANK_TRANSACTION : receives
    BANK_TRANSACTION ||--o{ TRANSACTION_AUDIT : generates
    BANK_TRANSACTION ||--o{ FAILED_TRANSACTION : records

    CUSTOMER {
        BIGINT customer_id PK
        VARCHAR customer_name
        VARCHAR email
        VARCHAR phone
    }

    ACCOUNT {
        BIGINT account_id PK
        BIGINT customer_id FK
        VARCHAR account_number
        DECIMAL balance
        VARCHAR account_type
        VARCHAR status
    }

    BANK_TRANSACTION {
        VARCHAR transaction_id PK
        BIGINT from_account FK
        BIGINT to_account FK
        VARCHAR transaction_type
        DECIMAL amount
        VARCHAR status
        TIMESTAMP created_at
    }

    TRANSACTION_AUDIT {
        BIGINT audit_id PK
        VARCHAR transaction_id
        VARCHAR action
        VARCHAR details
        TIMESTAMP created_at
    }

    FAILED_TRANSACTION {
        BIGINT failure_id PK
        VARCHAR transaction_id
        VARCHAR error_message
        TIMESTAMP failed_at
    }
```

## Entity Relationships

### 1. CUSTOMER and ACCOUNT
- One customer can own multiple accounts.
- Each account belongs to one customer.
- `customer_id` is the foreign key in ACCOUNT.

### 2. ACCOUNT and BANK_TRANSACTION
- An account can send multiple transactions.
- An account can receive multiple transactions.
- `from_account` identifies the sender account.
- `to_account` identifies the receiver account.

### 3. BANK_TRANSACTION and TRANSACTION_AUDIT
- A transaction can have multiple audit records.
- `transaction_id` identifies the associated transaction.

### 4. BANK_TRANSACTION and FAILED_TRANSACTION
- A transaction may have a failure record.
- `transaction_id` identifies the associated transaction.

## Primary and Foreign Keys

| Table | Primary Key | Foreign Keys |
|---|---|---|
| CUSTOMER | customer_id | None |
| ACCOUNT | account_id | customer_id |
| BANK_TRANSACTION | transaction_id | from_account, to_account |
| TRANSACTION_AUDIT | audit_id | transaction_id (logical association) |
| FAILED_TRANSACTION | failure_id | transaction_id (logical association) |
