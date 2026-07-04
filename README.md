# Moneyz

Personal finance app for students and teenagers — money management for Gen Z.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material3
- **Architecture:** MVVM + Repository
- **Local DB:** Room
- **Backend:** Firebase (Firestore, Firebase AI)
- **Networking:** Retrofit + OkHttp + Moshi
- **Testing:** JUnit, Robolectric, Roborazzi, Compose UI Tests

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2.1) or later
- JDK 17+
- Android SDK 35

### Setup

1. Clone the repository
2. Copy `.env.example` to `local.properties` or configure secrets via the secrets plugin
3. Sync project with Gradle files
4. Run on emulator or device

### Build

```bash
./gradlew assembleDebug
```

### Test

```bash
./gradlew test
./gradlew connectedCheck  # requires emulator/device
```

### Lint

```bash
./gradlew lint
```

## Documentation

Comprehensive documentation is available in the `docs/` directory:

| File | Description |
|------|-------------|
| `docs/00_PROJECT_OVERVIEW.md` | Project overview and goals |
| `docs/01_PRODUCT_REQUIREMENTS.md` | Product requirements and features |
| `docs/02_ARCHITECTURE.md` | Architecture and design decisions |
| `docs/03_BUSINESS_LOGIC.md` | Core business logic |
| `docs/04_FIRESTORE_SCHEMA.md` | Firestore database schema |
| `docs/05_UI_GUIDELINES.md` | UI/UX design guidelines |
| `docs/06_CODING_STANDARDS.md` | Coding standards and conventions |
| `docs/07_DEVELOPMENT_RULES.md` | Development workflow rules |
| `docs/08_OPENCODE.md` | OpenCode configuration |
| `docs/09_AI_CONTEXT.md` | AI assistant context |
| `docs/10_ROADMAP.md` | Project roadmap |

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.
