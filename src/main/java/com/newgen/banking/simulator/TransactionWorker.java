
package com.newgen.banking.simulator;

import com.newgen.banking.service.BankingService;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TransactionWorker implements Runnable {

    private static final Logger logger =
            LoggerFactory.getLogger(TransactionWorker.class);

    private static final AtomicInteger successCount =
            new AtomicInteger(0);

    private static final AtomicInteger failureCount =
            new AtomicInteger(0);

    private final BankingService bankingService;
    private final long accountId;
    private final BigDecimal amount;

    public TransactionWorker(long accountId, BigDecimal amount) {
        this.bankingService = new BankingService();
        this.accountId = accountId;
        this.amount = amount;
    }

    @Override
    public void run() {
        try {
            bankingService.deposit(accountId, amount);
            successCount.incrementAndGet();

        } catch (Exception e) {
            failureCount.incrementAndGet();

            logger.error(
                    "Transaction failed for accountId={}",
                    accountId,
                    e
            );
        }
    }

    public static int getSuccessCount() {
        return successCount.get();
    }

    public static int getFailureCount() {
        return failureCount.get();
    }

    public static void resetCounters() {
        successCount.set(0);
        failureCount.set(0);
    }
}
