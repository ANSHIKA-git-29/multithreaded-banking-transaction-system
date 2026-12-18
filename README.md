# Multi-Threaded Banking Transaction Processing System

## Overview

A Java-based banking transaction processing system designed to handle concurrent deposits, withdrawals, and fund transfers while maintaining data consistency, transaction integrity, and auditability.

The project uses Java, JDBC, MySQL, and multithreading for transaction processing, with Spring Boot REST APIs and a web-based dashboard for interacting with banking operations.

## Technologies Used

- Java 17
- Maven
- Spring Boot 3.5.7
- MySQL
- JDBC
- HikariCP
- SLF4J and Logback
- JUnit 5
- HTML, CSS, JavaScript
- Bootstrap 5

## Features

- Deposit, withdrawal, and fund transfer operations
- Multithreaded transaction processing
- Database transaction management
- Account locking using `SELECT FOR UPDATE`
- Idempotency protection against duplicate transactions
- Transaction audit logging
- Failed transaction recording
- Database connection pooling
- REST APIs using Spring Boot
- Web-based banking dashboard
- Transaction history and account balance retrieval
- Performance benchmarking with different thread counts
- Custom exception handling for banking errors
- Global REST API exception handling with appropriate HTTP status codes
- Structured transaction logging with transaction IDs, thread names, operation status, and execution duration

## Project Structure

```text
BankingTransactionSystem/
│
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── reports.sql
│
├── docs/
│   ├── architecture.md
│   └── er-diagram.md
│
├── src/
│   ├── main/
│   │   ├── java/com/newgen/banking/
│   │   │   ├── config/
│   │   │   ├── dao/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   ├── simulator/
│   │   │   ├── controller/
│   │   │   └── BankingApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/style.css
│   │           └── js/app.js
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## Database Setup

1. Open MySQL Workbench.
2. Execute `database/schema.sql`.
3. Execute `database/seed.sql`.
4. Ensure the `banking_system` database is created successfully.

## Database Configuration

The application reads the MySQL password from the `DB_PASSWORD` environment variable.

Set it in PowerShell:

```powershell
$env:DB_PASSWORD = Read-Host "Enter MySQL password"
```

Enter your MySQL password when prompted.

Do not commit database passwords or other credentials to GitHub.

## Build the Project

```powershell
mvn compile
```

To create the packaged application:

```powershell
mvn package
```

## Run Automated Tests

```powershell
mvn test
```

### Test Scenarios

1. `ConcurrentWithdrawalTest` – verifies that concurrent withdrawals do not cause an invalid account balance.
2. `IdempotencyTest` – verifies that duplicate transaction requests do not result in duplicate financial operations.
3. `TransferAuditTest` – verifies transaction auditing for fund transfers.

**Concurrency Test Details:**

The concurrent withdrawal test starts with an account balance of ₹10,000 and executes two simultaneous withdrawal requests of ₹7,000 and ₹5,000.

Since the combined withdrawal amount exceeds the available balance, the system ensures that only one withdrawal succeeds. This prevents the account balance from becoming negative.

**Test Results:**

All three automated tests passed in the recorded test run, with zero failures and zero errors.

## Run the Banking Application

Run the original transaction simulator, if required:

```powershell
mvn exec:java -Dexec.mainClass="com.newgen.banking.Main"
```

## Run the Spring Boot REST API and Web Dashboard

Start the Spring Boot application:

```powershell
mvn spring-boot:run
```

The application runs on port `8081`.

Open the dashboard in your browser:

**http://localhost:8081/**

Keep the terminal running while using the dashboard.

To stop the application, press `Ctrl + C` in the terminal.

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/accounts/{accountId}` | Retrieve account details and balance |
| GET | `/api/transactions/account/{accountId}` | Retrieve account transaction history |
| POST | `/api/banking/deposit` | Deposit money |
| POST | `/api/banking/withdraw` | Withdraw money |
| POST | `/api/banking/transfer` | Transfer money between accounts |

The POST endpoints accept JSON request bodies.

### Example Deposit Request

```json
{
  "accountId": 1,
  "amount": 100.00,
  "transactionId": "TXN-001"
}
```

### Example Withdrawal Request

```json
{
  "accountId": 1,
  "amount": 200.00,
  "transactionId": "TXN-002"
}
```

### Example Transfer Request

```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 500.00,
  "transactionId": "TXN-003"
}
```

Use valid account IDs from your database when testing.

### API Error Handling

The application uses global exception handling to return meaningful error responses.

| HTTP Status | Error Category | Description |
|---|---|---|
| 400 | `INSUFFICIENT_BALANCE` | Insufficient account balance |
| 400 | `INVALID_TRANSACTION` | Invalid transaction details |
| 400 | `ACCOUNT_INACTIVE` | Account is inactive |
| 404 | `ACCOUNT_NOT_FOUND` | Account does not exist |
| 409 | `DUPLICATE_TRANSACTION` | Transaction ID already exists |

Example insufficient balance response:

```json
{
  "status": "FAILED",
  "message": "Insufficient balance in account: 1",
  "error": "INSUFFICIENT_BALANCE"
}
```

## Database Tables

- `CUSTOMER`
- `ACCOUNT`
- `BANK_TRANSACTION`
- `TRANSACTION_AUDIT`
- `FAILED_TRANSACTION`

## SQL Reports and Query Analysis

The `database/reports.sql` file contains SQL queries for:

1. Top 10 accounts by transaction volume.
2. Failed transactions grouped by reason.
3. Daily transaction amount by transaction type.
4. Accounts with more than a specified number of transactions.
5. Complete transaction history for a customer.

It also includes additional transaction summaries, account balance reports, index inspection, and `EXPLAIN` queries for query execution plan analysis.

## Performance Benchmark Results

The application was tested with 50,000 simulated deposit transactions using different numbers of worker threads.

| Worker Threads | Total Transactions | Successful | Failed | Execution Time (seconds) | TPS |
|---:|---:|---:|---:|---:|---:|
| 1 | 50,000 | 50,000 | 0 | 180.041 | 277.71 |
| 5 | 50,000 | 50,000 | 0 | 159.675 | 313.14 |
| 10 | 50,000 | 50,000 | 0 | 79.617 | 628.01 |
| 20 | 50,000 | 50,000 | 0 | 105.548 | 473.72 |

### Performance Analysis

- All four configurations processed 50,000 transactions successfully.
- No transaction failures were recorded in these benchmark runs.
- The 10-thread configuration achieved the highest throughput at approximately 628 TPS.
- Increasing the worker count to 20 did not improve performance. Throughput decreased to approximately 474 TPS.
- This indicates that excessive concurrency can introduce database contention and connection-management overhead.

The benchmark uses a dedicated performance account (account ID 3).

## Database Performance Analysis

### Indexing

The `BANK_TRANSACTION` table uses a primary key index on `transaction_id`.

Additional indexes are available on:

- `from_account`
- `to_account`

These indexes support transaction lookups and account-related transaction queries.

### Query Execution Plan Observations

- Transaction ID lookup uses the primary key index with `const` access.
- Account-related transaction lookup can use `index_merge` with the account indexes.
- The daily transaction summary query performs a full table scan and uses a temporary table for grouping.

These observations are based on the MySQL `EXPLAIN` output.

## Documentation

- `docs/architecture.md` – system architecture and design.
- `docs/er-diagram.md` – entity relationship diagram.
- `database/schema.sql` – database schema.
- `database/seed.sql` – sample database records.
- `database/reports.sql` – SQL reports and execution plan queries.

## GitHub Repository

[Multi-Threaded Banking Transaction Processing System](https://github.com/ANSHIKA-git-29/multithreaded-banking-transaction-system)
