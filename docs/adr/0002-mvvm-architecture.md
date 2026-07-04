# MVVM Architecture

## Status

Accepted

## Context

The app requires a clean separation of concerns to remain maintainable as features grow. The UI layer needs to reactively display data from local and remote sources.

## Decision

Moneyz will use the MVVM (Model-View-ViewModel) pattern with Repository abstraction:

- **View:** Jetpack Compose screens that observe StateFlow from ViewModels
- **ViewModel:** Holds UI state and business logic coordination, exposes StateFlow
- **Repository:** Abstracts data sources (Room, Firestore, Retrofit)
- **Data Sources:** Room (local), Firestore (remote), Retrofit (REST APIs)

Navigation is handled by Jetpack Compose Navigation with a centralized NavHost.

## Alternatives Considered

- **MVI (Model-View-Intent):** Rejected for now — adds complexity that isn't yet justified. May be adopted later for complex screens.
- **MVC:** Rejected due to tight coupling between View and Controller in Android.
- **Clean Architecture (3-layer):** Deferred — the current project size doesn't warrant the boilerplate. Can be introduced in future phases.

## Consequences

- ViewModels are easier to unit test than direct View-layer code.
- Repository pattern allows swapping data sources without affecting ViewModels.
- StateFlow integration with Compose is natural and reduces boilerplate.
