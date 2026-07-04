# Firestore Schema

## Collections

### `users`

```
users/{userId}
  - displayName: string
  - email: string
  - photoUrl: string
  - createdAt: timestamp
  - updatedAt: timestamp
```

### `transactions`

```
transactions/{transactionId}
  - userId: string (reference)
  - amount: number
  - category: string
  - type: "income" | "expense"
  - description: string
  - date: timestamp
  - isRecurring: boolean
  - recurringInterval: string | null
  - createdAt: timestamp
  - updatedAt: timestamp
```

### `budgets`

```
budgets/{budgetId}
  - userId: string (reference)
  - category: string
  - limit: number
  - spent: number
  - month: string (YYYY-MM format)
  - createdAt: timestamp
  - updatedAt: timestamp
```

### `goals`

```
goals/{goalId}
  - userId: string (reference)
  - name: string
  - targetAmount: number
  - savedAmount: number
  - deadline: timestamp
  - createdAt: timestamp
  - updatedAt: timestamp
```

## Security Rules

Firestore security rules enforce that users can only read/write their own data. All document IDs are generated client-side or by Firestore auto-ID.

> **Note:** Schema is subject to change as features evolve. This document should be kept in sync with actual Firestore rules and indexes.
