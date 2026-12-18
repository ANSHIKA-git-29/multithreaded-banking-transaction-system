
package com.newgen.banking.service;

import com.newgen.banking.config.DBConnection;
import com.newgen.banking.dao.AccountDAO;
import com.newgen.banking.dao.TransactionDAO;
import com.newgen.banking.exception.AccountNotFoundException;
import com.newgen.banking.exception.AccountInactiveException;
import com.newgen.banking.exception.DuplicateTransactionException;
import com.newgen.banking.exception.InsufficientBalanceException;
import com.newgen.banking.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BankingService {

    private static final Logger logger =
            LoggerFactory.getLogger(BankingService.class);

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // Deposit with automatically generated transaction ID
    public boolean deposit(long accountId, BigDecimal amount)
            throws SQLException {

        return deposit(accountId, amount, UUID.randomUUID().toString());
    }

    // Deposit with idempotency protection
    public boolean deposit(long accountId, BigDecimal amount,
                           String transactionId) throws SQLException {

        long startTime = System.nanoTime();

        validateAmount(amount);
        validateTransactionId(transactionId);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                checkDuplicateTransaction(connection, transactionId);

                // Lock account and check its status
                LockedAccount account = lockAccount(connection, accountId);

                if (account == null) {
                    throw new AccountNotFoundException(
                            "Account not found: " + accountId
                    );
                }

                if (!isActive(account)) {
                    throw new AccountInactiveException(
                            "Account is inactive: " + accountId
                    );
                }

                boolean success =
                        accountDAO.deposit(connection, accountId, amount);

                if (!success) {
                    throw new AccountInactiveException(
                            "Deposit not allowed for account: " + accountId
                    );
                }

                transactionDAO.saveTransaction(
                        connection, transactionId, null, accountId,
                        "DEPOSIT", amount, "SUCCESS"
                );

                transactionDAO.saveAudit(
                        connection, transactionId,
                        "DEPOSIT",
                        "Deposit of " + amount +
                                " to account " + accountId
                );

                connection.commit();

                logSuccess(
                        transactionId, accountId, null,
                        "DEPOSIT", amount, startTime
                );

                return true;

            } catch (SQLException | RuntimeException e) {
                rollbackAndLogFailure(
                        connection, transactionId,
                        accountId, null, "DEPOSIT",
                        amount, startTime, e
                );
                throw e;
            }
        }
    }

    // Withdraw with automatically generated transaction ID
    public boolean withdraw(long accountId, BigDecimal amount)
            throws SQLException {

        return withdraw(accountId, amount, UUID.randomUUID().toString());
    }

    // Withdraw with idempotency protection
    public boolean withdraw(long accountId, BigDecimal amount,
                            String transactionId) throws SQLException {

        long startTime = System.nanoTime();

        validateAmount(amount);
        validateTransactionId(transactionId);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                checkDuplicateTransaction(connection, transactionId);

                // Lock account and check its status
                LockedAccount account = lockAccount(connection, accountId);

                if (account == null) {
                    throw new AccountNotFoundException(
                            "Account not found: " + accountId
                    );
                }

                if (!isActive(account)) {
                    throw new AccountInactiveException(
                            "Account is inactive: " + accountId
                    );
                }

                boolean success =
                        accountDAO.withdraw(connection, accountId, amount);

                if (!success) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance in account: " + accountId
                    );
                }

                transactionDAO.saveTransaction(
                        connection, transactionId, accountId, null,
                        "WITHDRAW", amount, "SUCCESS"
                );

                transactionDAO.saveAudit(
                        connection, transactionId,
                        "WITHDRAW",
                        "Withdrawal of " + amount +
                                " from account " + accountId
                );

                connection.commit();

                logSuccess(
                        transactionId, accountId, null,
                        "WITHDRAW", amount, startTime
                );

                return true;

            } catch (SQLException | RuntimeException e) {
                rollbackAndLogFailure(
                        connection, transactionId,
                        accountId, null, "WITHDRAW",
                        amount, startTime, e
                );
                throw e;
            }
        }
    }

    // Transfer with automatically generated transaction ID
    public boolean transfer(long fromAccountId,
                            long toAccountId,
                            BigDecimal amount) throws SQLException {

        return transfer(
                fromAccountId,
                toAccountId,
                amount,
                UUID.randomUUID().toString()
        );
    }

    // Transfer with idempotency protection
    public boolean transfer(long fromAccountId,
                             long toAccountId,
                             BigDecimal amount,
                             String transactionId) throws SQLException {

        long startTime = System.nanoTime();

        validateAmount(amount);
        validateTransactionId(transactionId);

        if (fromAccountId == toAccountId) {
            throw new InvalidTransactionException(
                    "Source and destination accounts must be different."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                checkDuplicateTransaction(connection, transactionId);

                // Lock accounts in ascending ID order
                long firstId = Math.min(fromAccountId, toAccountId);
                long secondId = Math.max(fromAccountId, toAccountId);

                LockedAccount firstAccount =
                        lockAccount(connection, firstId);

                LockedAccount secondAccount =
                        lockAccount(connection, secondId);

                if (firstAccount == null || secondAccount == null) {
                    throw new AccountNotFoundException(
                            "Source or destination account not found."
                    );
                }

                // Check both account statuses
                if (!isActive(firstAccount)) {
                    throw new AccountInactiveException(
                            "Account is inactive: " + firstId
                    );
                }

                if (!isActive(secondAccount)) {
                    throw new AccountInactiveException(
                            "Account is inactive: " + secondId
                    );
                }

                BigDecimal sourceBalance =
                        fromAccountId == firstId
                                ? firstAccount.balance()
                                : secondAccount.balance();

                if (sourceBalance.compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance in source account: "
                                    + fromAccountId
                    );
                }

                boolean withdrawn = accountDAO.withdraw(
                        connection, fromAccountId, amount
                );

                if (!withdrawn) {
                    throw new InsufficientBalanceException(
                            "Withdrawal failed for account: " + fromAccountId
                    );
                }

                boolean deposited = accountDAO.deposit(
                        connection, toAccountId, amount
                );

                if (!deposited) {
                    throw new AccountInactiveException(
                            "Deposit not allowed for destination account: "
                                    + toAccountId
                    );
                }

                transactionDAO.saveTransaction(
                        connection, transactionId,
                        fromAccountId, toAccountId,
                        "TRANSFER", amount, "SUCCESS"
                );

                transactionDAO.saveAudit(
                        connection, transactionId,
                        "TRANSFER",
                        "Transferred " + amount +
                                " from account " + fromAccountId +
                                " to account " + toAccountId
                );

                connection.commit();

                logSuccess(
                        transactionId, fromAccountId, toAccountId,
                        "TRANSFER", amount, startTime
                );

                return true;

            } catch (SQLException | RuntimeException e) {
                rollbackAndLogFailure(
                        connection, transactionId,
                        fromAccountId, toAccountId, "TRANSFER",
                        amount, startTime, e
                );
                throw e;
            }
        }
    }

    // Account information returned after locking the database row
    private record LockedAccount(BigDecimal balance, String status) {
    }

    // Check whether account is active
    private boolean isActive(LockedAccount account) {
        return account.status() != null &&
                account.status().equalsIgnoreCase("ACTIVE");
    }

    // Lock an account during a transaction
    private LockedAccount lockAccount(
            Connection connection, long accountId)
            throws SQLException {

        String sql = "SELECT balance, status FROM ACCOUNT " +
                     "WHERE account_id = ? FOR UPDATE";

        try (java.sql.PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setLong(1, accountId);

            try (java.sql.ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new LockedAccount(
                            rs.getBigDecimal("balance"),
                            rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

    // Log successful transaction
    private void logSuccess(
            String transactionId,
            Long accountId,
            Long toAccountId,
            String operation,
            BigDecimal amount,
            long startTime) {

        long durationMs =
                (System.nanoTime() - startTime) / 1_000_000;

        logger.info(
                "timestamp={} transactionId={} accountId={} toAccountId={} operation={} result={} thread={} amount={} durationMs={}",
                Instant.now(),
                transactionId,
                accountId,
                toAccountId,
                operation,
                "SUCCESS",
                Thread.currentThread().getName(),
                amount,
                durationMs
        );
    }

    // Roll back original transaction and record failure separately
    private void rollbackAndLogFailure(
            Connection connection,
            String transactionId,
            Long accountId,
            Long toAccountId,
            String operation,
            BigDecimal amount,
            long startTime,
            Exception originalException) {

        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }

        long durationMs =
                (System.nanoTime() - startTime) / 1_000_000;

        logger.error(
                "timestamp={} transactionId={} accountId={} toAccountId={} operation={} result={} thread={} amount={} durationMs={} errorCategory={} errorMessage={}",
                Instant.now(),
                transactionId,
                accountId,
                toAccountId,
                operation,
                "FAILED",
                Thread.currentThread().getName(),
                amount,
                durationMs,
                originalException.getClass().getSimpleName(),
                originalException.getMessage(),
                originalException
        );

        // Separate connection for failure logging
        try (Connection failureConnection =
                     DBConnection.getConnection()) {

            transactionDAO.saveFailedTransaction(
                    failureConnection,
                    transactionId,
                    originalException.getMessage()
            );

        } catch (SQLException loggingException) {
            originalException.addSuppressed(loggingException);

            logger.error(
                    "Failed to save transaction failure record. transactionId={}",
                    transactionId,
                    loggingException
            );
        }
    }

    // Check for an existing transaction ID
    private void checkDuplicateTransaction(
            Connection connection, String transactionId)
            throws SQLException {

        if (transactionDAO.transactionExists(
                connection, transactionId)) {

            throw new DuplicateTransactionException(
                    "Duplicate transaction ID: " + transactionId
            );
        }
    }

    // Validate transaction amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidTransactionException(
                    "Transaction amount must be greater than zero."
            );
        }
    }

    // Validate transaction ID
    private void validateTransactionId(String transactionId) {

        if (transactionId == null || transactionId.isBlank()) {

            throw new InvalidTransactionException(
                    "Transaction ID cannot be empty."
            );
        }
    }
}
