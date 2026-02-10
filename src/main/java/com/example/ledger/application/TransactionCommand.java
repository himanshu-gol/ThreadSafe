package com.example.ledger.application;

import java.math.BigDecimal;

// DESIGN CHOICE: Command pattern to encapsulate transaction intent and support Open/Closed for new operations.
public interface TransactionCommand {

    String accountId();

    BigDecimal amount();

    // DESIGN CHOICE: Each command knows how it affects the balance.
    BigDecimal applyTo(BigDecimal currentBalance);
}

