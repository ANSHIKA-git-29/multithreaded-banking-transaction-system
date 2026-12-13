# System Architecture

## Overview

The Multi-Threaded Banking Transaction Processing System follows a layered architecture. It supports concurrent banking operations through a Java transaction-processing engine and exposes banking functionalities through Spring Boot REST APIs and a web-based dashboard.

## Architecture Diagram

```mermaid
flowchart TD
    A[Web Dashboard - HTML CSS JavaScript] --> B[Spring Boot REST Controllers]

    B --> C[Banking Service]
    B --> D[Account DAO]
    B --> E[Transaction DAO]

    F[Main Application] --> G[Performance Simulator]
    G --> H[Transaction Workers]
    H --> C

    C --> D
    C --> E

    D --> I[(MySQL Database)]
    E --> I

    I --> J[CUSTOMER]
    I --> K[ACCOUNT]
    I --> L[BANK_TRANSACTION]
    I --> M[TRANSACTION_AUDIT]
    I --> N[FAILED_TRANSACTION]

    C --> O[SLF4J / Logback]
    B --> O

    P[JUnit 5 Tests] --> C
```

## Architecture Components

### 1. Presentation Layer
- HTML, CSS, JavaScript and Bootstrap 5.
- Displays account balances and transaction history.
- Provides forms for deposits, withdrawals and transfers.

### 2. REST API Layer
- Built using Spring Boot.
- `AccountController` handles account-related requests.
- `BankingController` handles banking operations.
- `TransactionController` handles transaction history requests.

### 3. Service Layer
- `BankingService` contains core banking business logic.
- Validates transaction amounts and account information.
- Handles deposits, withdrawals and transfers.
- Manages database transaction boundaries and account locking.

### 4. Data Access Layer
- `AccountDAO` manages account data.
- `TransactionDAO` manages transaction records, history and audit-related operations.
- JDBC is used to communicate with MySQL.

### 5. Database Layer
MySQL stores customer, account, transaction, audit and failure records.

### 6. Performance Simulator
- Uses multiple worker threads.
- Executes concurrent banking transactions.
- Measures execution time and transactions per second (TPS).
- Supports 1, 5, 10 and 20 worker-thread configurations.

### 7. Logging and Testing
- SLF4J and Logback provide application logging.
- JUnit 5 validates concurrency, idempotency and transaction auditing.

## Transaction Processing Flow

1. A request is received from the dashboard or performance simulator.
2. The request reaches the Banking Service.
3. Input and account validations are performed.
4. The service checks transaction uniqueness.
5. A database transaction begins and relevant account records are locked.
6. The account balance is updated.
7. Transaction and audit records are stored.
8. The database transaction is committed.
9. The result is returned to the caller.

If an operation fails, the transaction is rolled back and failure information is recorded according to the failure-handling logic.