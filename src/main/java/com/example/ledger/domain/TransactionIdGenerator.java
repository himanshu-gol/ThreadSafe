package com.example.ledger.domain;

// DESIGN CHOICE: Strategy pattern to decouple ID generation from business logic.
public interface TransactionIdGenerator {

    String nextId();
}

