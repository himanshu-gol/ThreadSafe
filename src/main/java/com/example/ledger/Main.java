package com.example.ledger;

import com.example.ledger.application.CreditCommand;
import com.example.ledger.application.DebitCommand;
import com.example.ledger.application.LedgerResult;
import com.example.ledger.application.LedgerService;
import com.example.ledger.domain.LedgerRepository;
import com.example.ledger.domain.TransactionFactory;
import com.example.ledger.domain.TransactionIdGenerator;
import com.example.ledger.domain.TransactionType;
import com.example.ledger.infrastructure.AccountLockManager;
import com.example.ledger.infrastructure.InMemoryLedgerRepository;
import com.example.ledger.infrastructure.UuidTransactionIdGenerator;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// DESIGN CHOICE: Simple demo wiring objects manually; in a real app, use DI (e.g. Spring) to assemble.
public class Main {

    public static void main(String[] args) {
        TransactionIdGenerator idGenerator = new UuidTransactionIdGenerator();
        TransactionFactory factory = new TransactionFactory(idGenerator, Clock.systemUTC());
        LedgerRepository repository = new InMemoryLedgerRepository();
        AccountLockManager lockManager = new AccountLockManager();
        LedgerService ledgerService = new LedgerService(repository, factory, lockManager);

        runBasicScenario(ledgerService);
        runInsufficientFundsScenario(ledgerService);
        runMultipleAccountsScenario(ledgerService);
        runConcurrentScenario(ledgerService);
    }

    // DESIGN CHOICE: Simple "test-like" scenarios instead of a full test framework,
    // to keep the example self-contained in the Main class.
    private static void runBasicScenario(LedgerService ledgerService) {
        System.out.println("=== Basic credit/debit scenario ===");
        String accountId = "ACC-001";

        LedgerResult creditResult = ledgerService.record(
                new CreditCommand(accountId, new BigDecimal("100.00")),
                TransactionType.CREDIT
        );

        if (!creditResult.isSuccess()) {
            System.err.println("Credit failed: " + creditResult.getErrorMessage());
            return;
        }

        LedgerResult debitResult = ledgerService.record(
                new DebitCommand(accountId, new BigDecimal("30.00")),
                TransactionType.DEBIT
        );

        if (debitResult.isSuccess()) {
            System.out.println("Final balance (expected 70.00): " +
                    debitResult.getSnapshot().getCurrentBalance());
        } else {
            System.err.println("Debit failed: " + debitResult.getErrorMessage());
        }
    }

    private static void runInsufficientFundsScenario(LedgerService ledgerService) {
        System.out.println("\n=== Insufficient funds scenario ===");
        String accountId = "ACC-002";

        // Credit a small amount.
        ledgerService.record(
                new CreditCommand(accountId, new BigDecimal("20.00")),
                TransactionType.CREDIT
        );

        // Attempt to debit more than balance.
        LedgerResult debitResult = ledgerService.record(
                new DebitCommand(accountId, new BigDecimal("50.00")),
                TransactionType.DEBIT
        );

        if (!debitResult.isSuccess()) {
            System.out.println("Expected failure: " + debitResult.getErrorMessage());
        } else {
            System.err.println("Unexpected success for insufficient funds scenario.");
        }
    }

    private static void runMultipleAccountsScenario(LedgerService ledgerService) {
        System.out.println("\n=== Multiple accounts scenario ===");
        String accountA = "ACC-A";
        String accountB = "ACC-B";

        ledgerService.record(
                new CreditCommand(accountA, new BigDecimal("100.00")),
                TransactionType.CREDIT
        );
        ledgerService.record(
                new CreditCommand(accountB, new BigDecimal("200.00")),
                TransactionType.CREDIT
        );

        LedgerResult debitA = ledgerService.record(
                new DebitCommand(accountA, new BigDecimal("40.00")),
                TransactionType.DEBIT
        );
        LedgerResult debitB = ledgerService.record(
                new DebitCommand(accountB, new BigDecimal("50.00")),
                TransactionType.DEBIT
        );

        System.out.println("Account A final balance (expected 60.00): " +
                (debitA.isSuccess() ? debitA.getSnapshot().getCurrentBalance() : "ERROR"));
        System.out.println("Account B final balance (expected 150.00): " +
                (debitB.isSuccess() ? debitB.getSnapshot().getCurrentBalance() : "ERROR"));
    }

    private static void runConcurrentScenario(LedgerService ledgerService) {
        System.out.println("\n=== Concurrent updates scenario ===");
        String accountId = "ACC-CONCURRENT";

        // Start with some base credit.
        ledgerService.record(
                new CreditCommand(accountId, new BigDecimal("100.00")),
                TransactionType.CREDIT
        );

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Exception> exceptions = new ArrayList<>();

        // DESIGN CHOICE: Use multiple threads performing small debits to exercise per-account locking.
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    ledgerService.record(
                            new DebitCommand(accountId, new BigDecimal("5.00")),
                            TransactionType.DEBIT
                    );
                } catch (Exception e) {
                    synchronized (exceptions) {
                        exceptions.add(e);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await();
            executor.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Concurrent scenario interrupted: " + e.getMessage());
            return;
        }

        LedgerResult finalResult = ledgerService.record(
                new CreditCommand(accountId, BigDecimal.ZERO), // no-op to fetch snapshot via repository
                TransactionType.CREDIT
        );

        if (!exceptions.isEmpty()) {
            System.err.println("Exceptions during concurrent scenario: " + exceptions);
        }

        if (finalResult.isSuccess()) {
            System.out.println("Concurrent scenario final balance (expected 50.00 if all debits succeeded): " +
                    finalResult.getSnapshot().getCurrentBalance());
        } else {
            System.err.println("Failed to fetch final snapshot: " + finalResult.getErrorMessage());
        }
    }
}
