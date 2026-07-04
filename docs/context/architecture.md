# Architecture Context

## Pattern

MVVM + Repository

## Layer Map

```
Compose UI  ←observes→  ViewModel (StateFlow)  ←calls→  Repository  ←reads/writes→  Room / Firestore / Retrofit
```

## Navigation

Single `NavHost` in `MainActivity` with route-per-screen.

## Key Dependencies

- **Room:** Local data persistence and single source of truth
- **Firestore:** Cloud data sync and sharing
- **DataStore:** Preferences and lightweight settings
- **Retrofit + Moshi:** REST API communication
- **Coil:** Image loading
- **CameraX:** Photo capture for receipts

## DI Approach

Manual dependency injection (confirm if Hilt is adopted).

See `docs/02_ARCHITECTURE.md` for full details.
