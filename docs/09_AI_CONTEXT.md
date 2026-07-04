# AI Context

## Project Summary

Moneyz is a Kotlin-based Android app using Jetpack Compose, Material3, MVVM architecture, and Firebase for backend services. It is a personal finance tracker targeting Gen Z users (students and teenagers).

## Quick Reference

| Aspect | Detail |
|--------|--------|
| Language | Kotlin |
| UI | Jetpack Compose + Material3 |
| Architecture | MVVM + Repository |
| Navigation | Compose Navigation |
| Local DB | Room |
| Remote | Firebase (Firestore, Firebase AI) |
| Networking | Retrofit + OkHttp + Moshi |
| Image Loading | Coil |
| DI | Manual / Hilt (TBD) |
| Testing | JUnit, Robolectric, Roborazzi, Compose UI Tests |
| Min SDK | 26 (Android 8.0) |
| Build | Gradle KTS + Version Catalog |

## Key Files to Reference

- `app/src/main/java/com/moneyz/app/` — Main source code
- `gradle/libs.versions.toml` — Dependency versions
- `docs/` — Project documentation
- `app/build.gradle.kts` — App module build config

## Rules for AI Assistance

1. Do NOT modify business logic unless explicitly asked.
2. Do NOT change Firebase integration.
3. Preserve the current architecture.
4. Follow coding standards in `docs/06_CODING_STANDARDS.md`.
5. Follow development rules in `docs/07_DEVELOPMENT_RULES.md`.
