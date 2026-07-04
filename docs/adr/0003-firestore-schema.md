# Firestore Schema

## Status

Accepted

## Context

The app needs a flexible, scalable backend to store user data, transactions, budgets, and goals. Firestore was selected as the primary cloud database.

## Decision

Firestore collections will be structured as follows:

- **users/{userId}** — User profile and preferences
- **transactions/{transactionId}** — Individual financial transactions
- **budgets/{budgetId}** — Monthly budget limits per category
- **goals/{goalId}** — Savings goals with target amounts and deadlines

All documents reference the owning user via a `userId` field. Security rules enforce user-level data isolation. Timestamps (`createdAt`, `updatedAt`) are stored on all documents for audit trails.

## Alternatives Considered

- **Realtime Database:** Rejected — Firestore offers better querying, scaling, and data modeling for this use case.
- **Supabase:** Rejected — Firebase provides tighter integration with Firebase AI and other Google services.
- **Custom backend (Node.js + PostgreSQL):** Rejected — adds DevOps overhead that isn't justified for the initial scope.

## Consequences

- Firestore's document model maps well to the app's data structures.
- Security rules must be maintained to prevent unauthorized access.
- Offline persistence requires careful conflict resolution strategy.
- Firestore costs scale with reads/writes — optimization needed for high-traffic scenarios.
