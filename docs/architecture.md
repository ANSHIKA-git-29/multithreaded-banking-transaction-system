
# System Architecture

## Overview

The Multi-Threaded Banking Transaction Processing System follows a layered architecture. It supports concurrent banking operations through a Java transaction-processing engine and exposes banking functionalities through Spring Boot REST APIs and a web-based dashboard.

The system uses Java 17, Spring Boot, JDBC, MySQL, SLF4J, Logback and JUnit 5 to provide reliable transaction processing, concurrency control, structured logging and testing.

## Architecture Diagram

```mermaid
flowchart TD
    A[Web Dashboard - HTML CSS JavaScript] --> B[Spring Boot REST Controllers]

    B --> C[Banking Service]
    B --> D[Account Controller]
    B --> E[Transaction Controller]

    B --> F[Global Exception Handler]

    G[Performance Simulator] --> H[Bounded Thread Pool]
    H --> I[Transaction Workers]
    I --> C

    C --> J[Account DAO]
    C --> K[Transaction DAO]

    J --> L[(MySQL Database)]
    K --> L

    L --> M[CUSTOMER]
    L --> N[ACCOUNT]
    L --> O[BANK_TRANSACTION]
    L --> P[TRANSACTION_AUDIT]
    L --> Q[FAILED_TRANSACTION]

    C --> R[SLF4J / Logback]
    B --> R

    S[JUnit 5 Tests] --> C
```

## Architecture Components

### 1. Presentation Layer

- Built using HTML, CSS, JavaScript and Bootstrap 5.
- Displays account balances and transaction history.
- Provides forms for deposits, withdrawals and transfers.
- Communicates with the backend through REST APIs.

### 2. REST API Layer

- Built using Spring Boot.
- `AccountController` handles account-related requests.
- `BankingController` handles deposit, withdrawal and transfer operations.
- `TransactionController` handles transaction history requests.
- `GlobalExceptionHandler` converts application exceptions into structured HTTP error responses.

### 3. Service Layer

- `BankingService` contains the core banking business logic.
- Validates transaction amounts and account information.
- Handles deposits, withdrawals and transfers.
- Checks transaction uniqueness to support idempotency.
- Manages database transaction boundaries.
- Uses database row-level locking to prevent concurrent balance inconsistencies.
- Acquires account locks in ascending account ID order during transfers to reduce deadlock risk.

### 4. Data Access Layer

- `AccountDAO` manages account-related database operations.
- `TransactionDAO` manages transaction records, transaction history and audit-related operations.
- JDBC is used to communicate with MySQL.
- HikariCP manages database connections through a connection pool.

### 5. Database Layer

MySQL stores customer, account, transaction, audit and failure records.

The database contains five main tables:

- `CUSTOMER` – stores customer information.
- `ACCOUNT` – stores account details, balances and account status.
- `BANK_TRANSACTION` – stores banking transaction records.
- `TRANSACTION_AUDIT` – stores transaction audit information.
- `FAILED_TRANSACTION` – stores failed transaction details.

Database constraints and indexes help maintain data integrity and improve query performance.

### 6. Performance Simulator

- Uses a bounded thread pool to execute concurrent transactions.
- Uses multiple transaction workers.
- Supports 1, 5, 10 and 20 worker-thread configurations.
- Measures execution time, successful transactions, failed transactions and transactions per second (TPS).
- Uses backpressure through `CallerRunsPolicy` when the task queue is full.

### 7. Logging and Testing

**Logging:**
- SLF4J and Logback provide application logging.
- Records transaction-related information, operation results and errors.
- Supports debugging and transaction monitoring.

**Testing:**
- JUnit 5 validates core banking functionality.
- `ConcurrentWithdrawalTest` checks concurrent withdrawal safety.
- `IdempotencyTest` verifies duplicate transaction handling.
- `TransferAuditTest` validates transfer auditing.

## Transaction Processing Flow

1. A request is received from the web dashboard or performance simulator.
2. The request reaches the appropriate Spring Boot REST controller or transaction worker.
3. The request is passed to `BankingService`.
4. Input and account validations are performed.
5. The service checks transaction uniqueness.
6. A database transaction begins.
7. Relevant account records are locked to prevent concurrent balance inconsistencies.
8. The account balance is updated.
9. Transaction and audit records are stored.
10. The database transaction is committed.
11. The result is returned to the caller.

If an operation fails, the database transaction is rolled back. Failure information is recorded through the failure-handling mechanism, and the appropriate error response is returned.

## Concurrency and Data Consistency

- Database transactions ensure atomicity of banking operations.
- Row-level locking prevents conflicting concurrent balance updates.
- Account locks are acquired in ascending account ID order during transfers.
- Idempotency checks prevent duplicate transaction processing.
- A bounded thread pool controls concurrent task execution and provides backpressure.
- Database constraints help prevent invalid account balances and transaction amounts.
