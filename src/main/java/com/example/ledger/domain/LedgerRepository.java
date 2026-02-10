package com.example.ledger.domain;

import java.util.Optional;

// DESIGN CHOICE: Repository abstracts persistence (DIP) so domain/service don't depend on storage details.
public interface LedgerRepository {

    Optional<AccountSnapshot> findByAccountId(String accountId);

    AccountSnapshot appendTransaction(Transaction transaction);
}

