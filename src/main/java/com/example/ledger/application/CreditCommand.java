package com.example.ledger.application;

import java.math.BigDecimal;

// DESIGN CHOICE: Concrete Command for credits; easy to add more command types later.
public class CreditCommand implements TransactionCommand {

    private final String accountId;
    private final BigDecimal amount;

    public CreditCommand(String accountId, BigDecimal amount) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        this.accountId = accountId;
        this.amount = amount;
    }

    @Override
    public String accountId() {
        return accountId;
    }

    @Override
    public BigDecimal amount() {
        return amount;
    }

    @Override
    public BigDecimal applyTo(BigDecimal currentBalance) {
        if (currentBalance == null) {
            throw new IllegalArgumentException("currentBalance must not be null");
        }
        return currentBalance.add(amount);
    }
}

