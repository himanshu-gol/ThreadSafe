package com.example.ledger.infrastructure;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

// DESIGN CHOICE: Flyweight-style lock manager providing one lock per accountId to reduce contention.
public class AccountLockManager {

    private final ConcurrentMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public ReentrantLock acquireLock(String accountId) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId must not be empty");
        }
        // DESIGN CHOICE: computeIfAbsent ensures one canonical lock instance per account.
        ReentrantLock lock = locks.computeIfAbsent(accountId, id -> new ReentrantLock());
        lock.lock();
        return lock;
    }

    public void releaseLock(String accountId, ReentrantLock lock) {
        if (lock == null) {
            return;
        }
        try {
            lock.unlock();
        } finally {
            // DESIGN CHOICE: We might later implement lock cleanup; for simplicity we keep locks forever.
        }
    }
}

