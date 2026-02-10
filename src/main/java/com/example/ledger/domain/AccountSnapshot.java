package com.example.ledger.domain;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

// DESIGN CHOICE: Immutable snapshot representing account state at a point in time.
public final class AccountSnapshot {

    private final String accountId;
    private final BigDecimal currentBalance;
    private final List<Transaction> transactions;

    public AccountSnapshot(String accountId, BigDecimal currentBalance, List<Transaction> transactions) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be empty");
        }
        if (currentBalance == null) {
            throw new IllegalArgumentException("currentBalance must not be null");
        }
        if (transactions == null) {
            throw new IllegalArgumentException("transactions must not be null");
        }
        this.accountId = accountId;
        this.currentBalance = currentBalance;
        // DESIGN CHOICE: Defensive copy to keep immutability.
        this.transactions = List.copyOf(transactions);
    }

    public String getAccountId() {
        return accountId;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}

