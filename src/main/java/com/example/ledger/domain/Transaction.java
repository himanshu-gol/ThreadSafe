package com.example.ledger.domain;

import java.math.BigDecimal;
import java.time.Instant;

// DESIGN CHOICE: Immutable value object for thread safety and easier reasoning.
public final class Transaction {

    private final String id;
    private final String accountId;
    private final TransactionType type;
    private final BigDecimal amount;
    private final Instant timestamp;
    private final BigDecimal balanceAfter;

    public Transaction(
            String id,
            String accountId,
            TransactionType type,
            BigDecimal amount,
            Instant timestamp,
            BigDecimal balanceAfter
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be empty");
        }
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp must not be null");
        }
        if (balanceAfter == null) {
            throw new IllegalArgumentException("balanceAfter must not be null");
        }

        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.balanceAfter = balanceAfter;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
}

