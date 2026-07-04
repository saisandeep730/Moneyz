# Firestore Security Rules

## Overview

Firestore security rules control read and write access to the database. Rules are deployed via `firebase deploy --only firestore:rules`.

## Current Rules (Firestore)

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {

    // User profiles — only the owner can read/write
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }

    // Transactions — users can only access their own
    match /transactions/{docId} {
      allow read, write: if request.auth != null
        && request.auth.uid == resource.data.userId;
      allow create: if request.auth != null
        && request.auth.uid == request.resource.data.userId;
    }

    // Budgets — users can only access their own
    match /budgets/{docId} {
      allow read, write: if request.auth != null
        && request.auth.uid == resource.data.userId;
      allow create: if request.auth != null
        && request.auth.uid == request.resource.data.userId;
    }

    // Goals — users can only access their own
    match /goals/{docId} {
      allow read, write: if request.auth != null
        && request.auth.uid == resource.data.userId;
      allow create: if request.auth != null
        && request.auth.uid == request.resource.data.userId;
    }

    // Friend ledger — users can only see their side
    match /users/{userId}/ledger/{friendId} {
      allow read, write: if request.auth != null
        && request.auth.uid == userId;
    }
  }
}
```

## Validation Rules

- `transaction.amount` must be a positive number
- `transaction.type` must be `"income"` or `"expense"`
- `budget.limit` must be a positive number
- `goal.targetAmount` must be a positive number

## Deployment

```bash
firebase deploy --only firestore:rules
```

## Testing

Test rules using the Firebase Console Rules Playground or the Firebase Emulator Suite.
