package com.example.ledger.infrastructure;

import com.example.ledger.domain.AccountSnapshot;
import com.example.ledger.domain.LedgerRepository;
import com.example.ledger.domain.Transaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

// DESIGN CHOICE: Simple in-memory repository using thread-safe collections; still relies on external locking for atomicity.
public class InMemoryLedgerRepository implements LedgerRepository {

    private static final class AccountState {
        // DESIGN CHOICE: Mutable internal state, but shielded by external locks in the service.
        BigDecimal balance;
        final List<Transaction> transactions = new ArrayList<>();

        AccountState() {
            this.balance = BigDecimal.ZERO;
        }
    }

    private final ConcurrentMap<String, AccountState> accounts = new ConcurrentHashMap<>();

    @Override
    public Optional<AccountSnapshot> findByAccountId(String accountId) {
        AccountState state = accounts.get(accountId);
        if (state == null) {
            return Optional.empty();
        }
        return Optional.of(toSnapshot(accountId, state));
    }

    @Override
    public AccountSnapshot appendTransaction(Transaction transaction) {
        AccountState state = accounts.computeIfAbsent(transaction.getAccountId(), id -> new AccountState());
        // DESIGN CHOICE: Repository assumes caller already holds the proper lock per account.
        state.balance = transaction.getBalanceAfter();
        state.transactions.add(transaction);
        return toSnapshot(transaction.getAccountId(), state);
    }

    private AccountSnapshot toSnapshot(String accountId, AccountState state) {
        return new AccountSnapshot(accountId, state.balance, state.transactions);
    }
}

