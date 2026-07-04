# Architecture

## Architectural Pattern

Moneyz follows **MVVM (Model-View-ViewModel)** with a **Repository pattern**.

## Layer Structure

```
UI Layer (Compose Screens + ViewModels)
    |
Domain Layer (Use Cases / Interactors) — optional
    |
Data Layer (Repositories)
    |
    +-- Local Data Sources (Room Database, DataStore)
    +-- Remote Data Sources (Firebase, Retrofit APIs)
```

## Key Dependencies

- **ViewModel** exposes `StateFlow` / `MutableStateFlow` to the UI
- **Repositories** abstract data sources and provide a single source of truth
- **Room** is used for local persistence
- **Firebase** is used for remote data and AI features
- **Retrofit** for REST API communication

## Navigation

Compose Navigation with a `NavHost` defined at the root level. Each screen has its own route definition.

## Dependency Injection

Currently using manual dependency injection (or Hilt — to be confirmed based on actual codebase).

## Testing Strategy

- Unit tests for ViewModels and Repositories
- Robolectric tests for database and data layer
- Roborazzi for screenshot-based UI regression testing
- Compose UI tests for critical user flows
