# Security

## Overview

This document outlines security practices and considerations for the Moneyz application.

## Data Protection

### Local Data

- Room database is stored in the app's private internal storage
- DataStore Preferences for non-sensitive settings only
- No sensitive data (passwords, PII) is stored unencrypted on device
- SQLCipher or EncryptedSharedPreferences considered for future encrypted storage

### Network Data

- All network communication uses HTTPS/TLS
- Firebase Firestore data is encrypted in transit and at rest
- Retrofit endpoints use certificate pinning (to be configured)

## Authentication

- Firebase Authentication manages user identity
- No passwords stored locally — authentication is token-based
- Firebase tokens expire and are refreshed automatically
- Biometric authentication can be used for app unlock (future feature)

## Authorization

- Firestore security rules enforce user-level data isolation
- Users can only read/write their own data
- Server-side validation for sensitive operations (future)

## Secure Configuration

- API keys stored via `secrets-gradle-plugin` and `.env` files
- `google-services.json` is NOT committed to version control
- ProGuard/R8 obfuscation enabled for release builds

## Dependency Security

- Dependencies are managed via Gradle Version Catalog (`libs.versions.toml`)
- Dependabot configured for automated security update PRs
- Regular dependency audits recommended

## Incident Response

- Report security issues to the project maintainers
- Critical vulnerabilities are prioritized for immediate fixes
- Release notes document security-related changes

> **Note:** This document should be reviewed and updated regularly as the security landscape evolves.
