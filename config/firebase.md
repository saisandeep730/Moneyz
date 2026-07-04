# Firebase Configuration

## Overview

Moneyz uses Firebase for authentication, cloud database (Firestore), and AI features.

## Services

| Service | Purpose | Status |
|---------|---------|--------|
| Firebase Authentication | User login (email/password, Google) | Active |
| Cloud Firestore | Cloud data storage and sync | Active |
| Firebase AI (Gemini) | AI-powered spending insights | Configured (inactive) |
| Firebase Crashlytics | Crash reporting | Planned |

## Project Configuration

- **Firebase Project:** moneyz-XXXXX (placeholder)
- **Android Package Name:** `com.aistudio.moneyz.xjvsqh`
- **Configuration File:** `google-services.json` (not checked into version control)

## Authentication Providers

- Email/Password: Enabled
- Google Sign-In: Planned
- Apple Sign-In: Planned (future iOS support)

## Setup

1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an Android app with the package name above
3. Download `google-services.json` and place it in `app/`
4. Enable Authentication providers in the Firebase Console
5. Create Firestore database in the desired region

## Security

- All Firestore access is gated by security rules (see `config/security_rules.md`)
- Authentication tokens expire and are refreshed automatically
- API keys are managed via `.env` and the secrets-gradle-plugin

See also: `docs/13_SECURITY.md`
