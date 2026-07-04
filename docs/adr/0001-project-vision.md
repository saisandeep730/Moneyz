# Project Vision

## Status

Accepted

## Context

Moneyz aims to be a personal finance application targeting Gen Z users (students and teenagers). The app needs to be simple, engaging, and educational while providing core finance tracking features.

## Decision

Moneyz will be built as a native Android application using Kotlin and Jetpack Compose. The initial focus is on:
- Transaction tracking (income/expense)
- Budget management
- Spending analytics
- Firebase-backed cloud sync

The app will follow Material3 design principles for a modern, accessible UI.

## Alternatives Considered

- **Cross-platform (Flutter/React Native):** Rejected due to performance and native API access requirements, especially for CameraX and background sync.
- **Web-first approach:** Rejected because the target audience primarily uses mobile devices.
- **iOS-only:** Rejected due to broader Android market reach among the target demographic.

## Consequences

- Kotlin + Compose ensures modern, concise code but requires team expertise in Android development.
- Firebase provides rapid backend setup but introduces vendor lock-in for cloud services.
- Native development allows full access to device APIs (camera, notifications, biometrics).
