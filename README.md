# Multi-Threaded Banking Transaction Processing System

## Overview
A Java-based banking application supporting concurrent deposits, withdrawals, and fund transfers with transaction integrity.

## Technologies
- Java 17
- Maven
- MySQL
- JDBC
- HikariCP
- SLF4J and Logback
- JUnit 5

## Features
- Deposit, withdrawal, and transfer operations
- Multithreaded transaction processing
- JDBC transaction management
- Account locking
- Idempotency protection
- Transaction audit logging
- Failed transaction logging
- Database connection pooling

## Database Setup
1. Open MySQL Workbench.
2. Execute database/schema.sql.
3. Execute database/seed.sql.
4. Use the banking_system database.

## Database Configuration
Set the MySQL password in PowerShell:

    $env:DB_PASSWORD = Read-Host "Enter MySQL password"

## Build

    mvn compile

## Run Tests

    mvn test

## Run Application

    mvn exec:java -Dexec.mainClass="com.newgen.banking.Main"

## Automated Tests
1. ConcurrentWithdrawalTest
2. IdempotencyTest
3. TransferAuditTest

All three tests have passed.

## Performance Testing
The simulator supports 1, 5, 10, and 20 worker threads with 50,000 transactions per configuration.

Record actual benchmark results after successful runs.

## Database Tables
- CUSTOMER
- ACCOUNT
- BANK_TRANSACTION
- TRANSACTION_AUDIT
- FAILED_TRANSACTION

## GitHub
https://github.com/ANSHIKA-git-29/multithreaded-banking-transaction-system

## Performance Benchmark Results

The application was tested with 50,000 simulated deposit transactions
using different numbers of worker threads.

| Worker Threads | Total Transactions | Successful | Failed | Execution Time (seconds) | TPS |
|---:|---:|---:|---:|---:|---:|
| 1 | 50000 | 50000 | 0 | 180.041 | 277.71 |
| 5 | 50000 | 50000 | 0 | 159.675 | 313.14 |
| 10 | 50000 | 50000 | 0 | 79.617 | 628.01 |
| 20 | 50000 | 50000 | 0 | 105.548 | 473.72 |

### Performance Analysis

- All four configurations processed 50,000 transactions successfully.
- No transaction failures were recorded in these benchmark runs.
- The 10-thread configuration achieved the highest throughput at approximately 628 TPS.
- Increasing the worker count to 20 did not improve performance. Throughput decreased to approximately 474 TPS.
- This suggests that excessive concurrency can introduce database contention and connection-management overhead.

The benchmark uses a dedicated performance account (account ID 3).

## Database Performance Analysis

### Indexing

The BANK_TRANSACTION table uses a PRIMARY KEY index on transaction_id.

This provides:
- Unique transaction ID enforcement.
- Efficient transaction lookup by transaction_id.
- Indexed access for duplicate transaction checks.

The EXPLAIN plan should be used to verify actual index usage for transaction lookup queries.

### Transaction Distribution

| Transaction Type | Status | Count |
|---|---|---:|
| DEPOSIT | SUCCESS | 582270 |
| WITHDRAW | SUCCESS | 6 |
| TRANSFER | SUCCESS | 3 |

### Account Balance Verification

| Account ID | Account Number | Balance |
|---:|---|---:|
| 1 | ACC1001 | 8500.00 |
| 2 | ACC1002 | 7000.00 |
| 3 | ACC-PERF-001 | 203000.00 |
| 4 | ACC-TEST-001 | 10500.00 |

All four accounts had non-negative balances during verification.

### Database Performance Observation

The transaction ID primary key supports indexed lookups and duplicate transaction prevention. The benchmark achieved its highest throughput with 10 worker threads (approximately 628 TPS). Throughput decreased with 20 threads (approximately 474 TPS), indicating that additional concurrency did not improve performance in this test environment.
