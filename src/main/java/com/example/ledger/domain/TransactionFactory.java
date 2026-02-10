package com.example.ledger.domain;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

// DESIGN CHOICE: Factory centralizes transaction creation logic (SRP: one place for construction rules).
public class TransactionFactory {

    private final TransactionIdGenerator idGenerator;
    private final Clock clock;

    public TransactionFactory(TransactionIdGenerator idGenerator, Clock clock) {
        if (idGenerator == null) {
            throw new IllegalArgumentException("idGenerator must not be null");
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    public Transaction create(
            String accountId,
            TransactionType type,
            BigDecimal amount,
            BigDecimal newBalance
    ) {
        String id = idGenerator.nextId();
        Instant now = clock.instant();
        return new Transaction(id, accountId, type, amount, now, newBalance);
    }
}

