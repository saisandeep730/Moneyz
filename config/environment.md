# Build Environments

## Overview

Moneyz supports multiple build environments for development, testing, and production.

## Environments

| Environment | Purpose | Firebase Project | Signing |
|-------------|---------|------------------|---------|
| `debug` | Local development | moneyz-dev | Debug keystore |
| `staging` | QA / internal testing | moneyz-staging | Debug keystore |
| `release` | Production | moneyz-prod | Release keystore |

## Configuration by Environment

### Debug

- Build type: `debug`
- Minify: Disabled
- Signing: `debug.keystore`
- Firebase: `google-services.json` (dev)
- Analytics: Enabled (debug view)

### Staging

- Build type: `release` with `debuggable=true`
- Minify: Enabled
- Signing: Debug or CI keystore
- Firebase: `google-services.json` (staging)
- Analytics: Enabled (test data)

### Release

- Build type: `release`
- Minify: Enabled (R8/ProGuard)
- Signing: Release keystore (from env vars or CI secrets)
- Firebase: `google-services.json` (prod)
- Analytics: Enabled (production)

## Environment Variables

| Variable | Purpose | Example |
|----------|---------|---------|
| `GEMINI_API_KEY` | Firebase AI API key | `AIza...` |
| `KEYSTORE_PATH` | Release keystore path | `/path/to/release.jks` |
| `STORE_PASSWORD` | Keystore password | (set via CI secrets) |
| `KEY_PASSWORD` | Key password | (set via CI secrets) |

## Secrets Management

- Local development: `.env` file (via secrets-gradle-plugin)
- CI/CD: GitHub Actions secrets
- Production: CI secrets or secure deployment pipeline

See also: `docs/13_SECURITY.md`
