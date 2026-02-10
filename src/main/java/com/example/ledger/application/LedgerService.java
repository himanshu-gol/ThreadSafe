package com.example.ledger.application;

import com.example.ledger.domain.AccountSnapshot;
import com.example.ledger.domain.LedgerRepository;
import com.example.ledger.domain.Transaction;
import com.example.ledger.domain.TransactionFactory;
import com.example.ledger.domain.TransactionType;
import com.example.ledger.infrastructure.AccountLockManager;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

// DESIGN CHOICE: Application service as façade coordinating validation, locking, repository, and factory.
// Depends on abstractions (LedgerRepository, TransactionFactory, AccountLockManager) – DIP.
public class LedgerService {

    private final LedgerRepository repository;
    private final TransactionFactory transactionFactory;
    private final AccountLockManager lockManager;

    public LedgerService(
            LedgerRepository repository,
            TransactionFactory transactionFactory,
            AccountLockManager lockManager
    ) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        if (transactionFactory == null) {
            throw new IllegalArgumentException("transactionFactory must not be null");
        }
        if (lockManager == null) {
            throw new IllegalArgumentException("lockManager must not be null");
        }
        this.repository = repository;
        this.transactionFactory = transactionFactory;
        this.lockManager = lockManager;
    }

    public com.example.ledger.application.LedgerResult record(com.example.ledger.application.TransactionCommand command, TransactionType type) {
        if (command == null) {
            return com.example.ledger.application.LedgerResult.failure("command must not be null");
        }
        if (type == null) {
            return com.example.ledger.application.LedgerResult.failure("type must not be null");
        }

        String accountId = command.accountId();
        if (accountId == null || accountId.isBlank()) {
            return com.example.ledger.application.LedgerResult.failure("accountId must not be empty");
        }

        ReentrantLock lock = lockManager.acquireLock(accountId);
        try {
            // DESIGN CHOICE: Critical section for this account – read-modify-write is atomic per account.
            Optional<AccountSnapshot> maybeSnapshot = repository.findByAccountId(accountId);
            BigDecimal currentBalance = maybeSnapshot
                    .map(AccountSnapshot::getCurrentBalance)
                    .orElse(BigDecimal.ZERO);

            BigDecimal newBalance = command.applyTo(currentBalance);

            Transaction transaction = transactionFactory.create(
                    accountId,
                    type,
                    command.amount(),
                    newBalance
            );

            AccountSnapshot updatedSnapshot = repository.appendTransaction(transaction);
            return LedgerResult.success(updatedSnapshot);

        } catch (IllegalArgumentException ex) {
            return LedgerResult.failure(ex.getMessage());
        } finally {
            lockManager.releaseLock(accountId, lock);
        }
    }
}

