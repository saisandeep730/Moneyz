# API Contract

## Overview

This document describes the API contracts used by Moneyz for communication with external services.

## Firebase Firestore

### Authentication

Firestore access is authenticated via Firebase Authentication. All requests include the user's ID token.

### Endpoints (Collections)

| Collection | Access Pattern | Description |
|------------|---------------|-------------|
| `users/{uid}` | Read/Write own document | User profile |
| `transactions/{id}` | Read own, Create/Update own | Financial transactions |
| `budgets/{id}` | Read own, Create/Update own | Monthly budgets |
| `goals/{id}` | Read own, Create/Update own | Savings goals |

### Security Rules

All Firestore access is governed by security rules that verify `request.auth.uid == resource.data.userId`.

## Retrofit REST APIs

### Base URL

```
https://api.example.com/v1/
```

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/exchange-rates` | Get current exchange rates |
| POST | `/feedback` | Submit user feedback |
| GET | `/insights` | Get AI-powered spending insights |

### Request/Response Format

All requests and responses use JSON with Content-Type `application/json`.

### Error Handling

Standard HTTP status codes are used:
- `200` — Success
- `400` — Bad request
- `401` — Unauthorized
- `404` — Not found
- `429` — Rate limited
- `500` — Server error

## Authentication

Firebase Authentication provides JWT tokens. These are attached as `Authorization: Bearer <token>` headers for Retrofit requests.

> **Note:** This document should be updated whenever API endpoints, request/response schemas, or authentication methods change.
