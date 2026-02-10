package com.example.ledger.infrastructure;

import com.example.ledger.domain.TransactionIdGenerator;

import java.util.UUID;

// DESIGN CHOICE: Concrete Strategy using UUID; can be swapped without changing service code.
public class UuidTransactionIdGenerator implements TransactionIdGenerator {

    @Override
    public String nextId() {
        return UUID.randomUUID().toString();
    }
}

