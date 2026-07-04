# Friend Ledger

## Status

Accepted

## Context

Users want to track shared expenses and IOUs between friends (e.g., splitting a meal, sharing a ride). This requires a system for tracking balances between users.

## Decision

A friend ledger system will be implemented using a `ledger` subcollection under each user document:

```
users/{userId}/ledger/{friendUserId}
  - balance: number (positive = friend owes user, negative = user owes friend)
  - lastUpdated: timestamp
```

Transactions between users will create entries in both parties' ledgers. This dual-entry approach ensures data consistency.

## Alternatives Considered

- **Single shared transaction document:** Rejected — raises privacy and security concerns.
- **External payment integration:** Deferred — out of scope for initial release.
- **Centralized ledger collection:** Rejected — makes security rules more complex.

## Consequences

- Dual-entry ledger requires careful implementation to prevent inconsistencies.
- Each user sees only their own ledger view, maintaining privacy.
- Future payment integration can use the ledger as a source of truth.
