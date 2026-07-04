# Offline Strategy

## Status

Accepted

## Context

The app must function reliably in offline or low-connectivity scenarios, which are common for the target audience (students on campus, commuting).

## Decision

Moneyz will use an **offline-first** approach:

1. **Room database** is the single source of truth for local data
2. **Firestore** syncs data when connectivity is available
3. **Pending operations** (created offline) are queued and applied when online
4. **Conflict resolution** uses "last write wins" for simplicity, with timestamps
5. **DataStore Preferences** for lightweight settings (theme, onboarding state)

On app startup, data is loaded from Room immediately, then fresh data is fetched from Firestore in the background.

## Alternatives Considered

- **Online-only:** Rejected — unacceptable UX for users with intermittent connectivity.
- **Firestore offline persistence only:** Rejected — Room provides better local query capabilities and data integrity guarantees.
- **Custom sync engine:** Rejected — over-engineering for current needs; Room + Firestore handles most scenarios.

## Consequences

- Room schema must mirror Firestore schema closely to simplify sync logic.
- Offline queue requires robust error handling and retry logic.
- Users always see locally-cached data first, ensuring fast UI rendering.
- Sync conflicts are rare but must be handled gracefully (last-write-wins).
