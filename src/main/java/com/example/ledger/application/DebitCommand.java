package com.example.ledger.application;

import java.math.BigDecimal;

// DESIGN CHOICE: Separate command for debits (SRP, OCP); can validate overdraft rules here.
public class DebitCommand implements TransactionCommand {

    private final String accountId;
    private final BigDecimal amount;

    public DebitCommand(String accountId, BigDecimal amount) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be empty");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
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
        BigDecimal newBalance = currentBalance.subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient funds for debit");
        }
        return newBalance;
    }
}

