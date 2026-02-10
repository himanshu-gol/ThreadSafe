package com.example.ledger.domain;

// DESIGN CHOICE: Simple enum for transaction semantics (SRP - one responsibility: represent the type only).
public enum TransactionType {
    CREDIT,
    DEBIT
}

