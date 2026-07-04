# Testing Strategy

## Testing Pyramid

```
    ┌──────────┐
    │   E2E    │  ← Manual + Instrumented tests (few)
    ├──────────┤
    │  UI/Int  │  ← Compose UI Tests, Roborazzi (some)
    ├──────────┤
    │  Unit    │  ← ViewModel, Repository, Domain tests (many)
    └──────────┘
```

## Test Types

### Unit Tests

- **Location:** `app/src/test/java/`
- **Framework:** JUnit 4, Mockito/MockK
- **Scope:** ViewModels, Repositories, Utils
- **Runner:** Robolectric (for Android-dependent code)
- **Command:** `./gradlew test`

### UI / Integration Tests

- **Location:** `app/src/test/java/` (Roborazzi), `app/src/androidTest/java/` (Compose)
- **Framework:** Compose UI Test, Roborazzi
- **Scope:** Screen composables, navigation flows
- **Command:** `./gradlew connectedCheck` (instrumented) or `./gradlew test` (Roborazzi)

### Visual Regression Tests

- **Framework:** Roborazzi
- **Scope:** Screenshot comparison to detect unintended UI changes
- **Golden files:** `app/src/test/screenshots/`
- **Command:** `./gradlew verifyRoborazziDebug` (verify), `./gradlew recordRoborazziDebug` (record)

### Manual Testing

- Exploratory testing before each release
- Device matrix: Pixel 7 (physical), emulators for various API levels
- Edge cases: offline mode, empty states, error states, large datasets

## Coverage Goals

- ViewModel logic: 90%+ line coverage
- Repository layer: 85%+ line coverage
- Composables: Critical user flows covered
- Overall: 75%+ line coverage

## CI Integration

Tests run automatically on every PR via GitHub Actions (`./gradlew lint test`).

## Test Naming Convention

```
fun `feature_scenario_expectedResult`() {
    // Given
    // When
    // Then
}
```
