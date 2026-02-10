package com.example.ledger.application;

import com.example.ledger.domain.AccountSnapshot;

// DESIGN CHOICE: Simple DTO to return either success with snapshot or failure with error message.
public final class LedgerResult {

    private final boolean success;
    private final String errorMessage;
    private final AccountSnapshot snapshot;

    private LedgerResult(boolean success, String errorMessage, AccountSnapshot snapshot) {
        this.success = success;
        this.errorMessage = errorMessage;
        this.snapshot = snapshot;
    }

    public static LedgerResult success(AccountSnapshot snapshot) {
        if (snapshot == null) {
            throw new IllegalArgumentException("snapshot must not be null");
        }
        return new LedgerResult(true, null, snapshot);
    }

    public static LedgerResult failure(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            throw new IllegalArgumentException("errorMessage must not be empty");
        }
        return new LedgerResult(false, errorMessage, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public AccountSnapshot getSnapshot() {
        return snapshot;
    }
}

