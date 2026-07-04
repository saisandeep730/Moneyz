# Firestore Indexes

## Overview

Composite indexes are required for queries that filter on multiple fields. Indexes are defined in `firestore.indexes.json` and deployed via `firebase deploy --only firestore:indexes`.

## Current Indexes

### transactions

| Collection | Fields | Query Pattern |
|------------|--------|---------------|
| `transactions` | `userId` ASC, `date` DESC | List user transactions sorted by date |
| `transactions` | `userId` ASC, `category` ASC | Filter transactions by category |
| `transactions` | `userId` ASC, `type` ASC, `date` DESC | Filter income/expense by date |

### budgets

| Collection | Fields | Query Pattern |
|------------|--------|---------------|
| `budgets` | `userId` ASC, `month` ASC | Get user budgets for a month |

### goals

| Collection | Fields | Query Pattern |
|------------|--------|---------------|
| `goals` | `userId` ASC, `deadline` ASC | List user goals sorted by deadline |

## Index Configuration (firestore.indexes.json)

```json
{
  "indexes": [
    {
      "collectionGroup": "transactions",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "userId", "order": "ASCENDING" },
        { "fieldPath": "date", "order": "DESCENDING" }
      ]
    },
    {
      "collectionGroup": "transactions",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "userId", "order": "ASCENDING" },
        { "fieldPath": "category", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "budgets",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "userId", "order": "ASCENDING" },
        { "fieldPath": "month", "order": "ASCENDING" }
      ]
    }
  ]
}
```

## Deployment

```bash
firebase deploy --only firestore:indexes
```

## Notes

- Indexes take a few minutes to build after deployment
- Queries that don't use existing indexes will fail with a link to create them
- Monitor index usage in the Firebase Console to identify unused indexes
