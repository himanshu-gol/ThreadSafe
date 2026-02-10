## Thread-Safe Transaction Ledger

This project implements a **thread-safe transaction ledger** in Java using SOLID principles and several classic design patterns.

- **Domain model**: Immutable value objects (`Transaction`, `AccountSnapshot`) for easier reasoning and inherent thread safety.
- **Command pattern**: Each transaction operation is a `TransactionCommand` (`CreditCommand`, `DebitCommand`, etc.), making it easy to add new behaviors without changing existing core logic (**Open/Closed Principle**).
- **Service façade**: `LedgerService` coordinates validation, locking, persistence, and object creation, while depending only on abstractions (**Dependency Inversion Principle**).
- **Repository pattern**: `LedgerRepository` hides storage details; `InMemoryLedgerRepository` is a concrete in-memory implementation.
- **Strategy pattern**: `TransactionIdGenerator` abstraction with `UuidTransactionIdGenerator` as one implementation for generating transaction IDs.
- **Per-account locking**: `AccountLockManager` uses one `ReentrantLock` per account to guarantee atomic read-modify-write operations per account while allowing parallelism across accounts.
- **Factory**: `TransactionFactory` centralizes transaction creation rules (ID, timestamp, validation).

### Flow of operations

The following Mermaid sequence diagram shows the main flow when recording a transaction (credit or debit):

```mermaid
sequenceDiagram
    actor Client
    participant LedgerService
    participant AccountLockManager
    participant LedgerRepository
    participant TransactionFactory

    Client->>LedgerService: record(TransactionCommand)
    LedgerService->>LedgerService: validate command input
    LedgerService->>AccountLockManager: acquireLock(accountId)
    AccountLockManager-->>LedgerService: ReentrantLock

    LedgerService->>LedgerRepository: loadAccountSnapshot(accountId)
    LedgerRepository-->>LedgerService: AccountSnapshot (or empty)

    LedgerService->>LedgerService: apply command to current balance
    LedgerService->>TransactionFactory: createTransaction(accountId, type, amount, newBalance)
    TransactionFactory-->>LedgerService: Transaction

    LedgerService->>LedgerRepository: appendTransaction(transaction)
    LedgerRepository-->>LedgerService: updated AccountSnapshot

    LedgerService->>AccountLockManager: releaseLock(accountId)

    LedgerService-->>Client: LedgerResult (success/failure + snapshot)
```

### Design choices (mirrored in code comments)

- **Immutable domain objects**
  - **Comment in code**: `// DESIGN CHOICE: Immutable value object for thread safety and easier reasoning.`
  - **Reason**: Immutability (`Transaction`, `AccountSnapshot`) avoids shared mutable state and makes objects safely shareable across threads.

- **Command pattern for operations**
  - **Comment in code**: `// DESIGN CHOICE: Command pattern to encapsulate transaction intent and support Open/Closed for new operations.`
  - **Reason**: `TransactionCommand` (`CreditCommand`, `DebitCommand`, etc.) allows adding new operations (e.g., transfer, fees) without modifying `LedgerService`.

- **Application service façade**
  - **Comment in code**: `// DESIGN CHOICE: Application service as façade coordinating validation, locking, repository, and factory.`
  - **Reason**: `LedgerService` provides a single entry point for transaction processing, keeps orchestration logic in one place, and exposes a simple API to clients.

- **Repository abstraction**
  - **Comment in code**: `// DESIGN CHOICE: Repository abstracts persistence (DIP) so domain/service don't depend on storage details.`
  - **Reason**: `LedgerRepository` defines the persistence contract so the implementation (`InMemoryLedgerRepository` now, a DB-backed repo later) can change without affecting higher layers.

- **In-memory repository implementation**
  - **Comment in code**: `// DESIGN CHOICE: Simple in-memory repository using thread-safe collections; still relies on external locking for atomicity.`
  - **Reason**: Uses `ConcurrentHashMap` internally for thread safety but delegates per-account atomicity to `LedgerService` via explicit locking.

- **Per-account lock manager**
  - **Comment in code**: `// DESIGN CHOICE: Flyweight-style lock manager providing one lock per accountId to reduce contention.`
  - **Reason**: `AccountLockManager` ensures that updates to a single account are serialized, while different accounts can be updated concurrently.

- **ID generation strategy**
  - **Comment in code**: `// DESIGN CHOICE: Strategy pattern to decouple ID generation from business logic.`
  - **Reason**: `TransactionIdGenerator` can be implemented with UUIDs, database sequences, or any other scheme without changing the business layer.

- **Factory for transactions**
  - **Comment in code**: `// DESIGN CHOICE: Factory centralizes transaction creation logic (SRP: one place for construction rules).`
  - **Reason**: `TransactionFactory` encapsulates ID + timestamp + validation logic for `Transaction` creation, easing maintenance and testing.

