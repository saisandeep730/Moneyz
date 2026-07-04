# Versioning

## Scheme

Moneyz follows **Semantic Versioning** (SemVer): `MAJOR.MINOR.PATCH`

- **MAJOR:** Incompatible API changes or major redesigns
- **MINOR:** New features, non-breaking changes
- **PATCH:** Bug fixes, performance improvements

## Pre-release Tags

- `-alpha.<N>` — Early, unstable internal builds
- `-beta.<N>` — Feature-complete, testing phase
- `-rc.<N>` — Release candidate
- `-dev` — Development build

## Current Version

**v0.1.0-foundation** — Sprint 0.5 complete. Engineering infrastructure in place.

## Version Location

The canonical version is defined in `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 1
    versionName = "0.1.0"
}
```

## Version Bump Process

1. Determine the new version based on the changes (MAJOR/MINOR/PATCH)
2. Update `versionCode` (increment by 1) and `versionName` in `app/build.gradle.kts`
3. Update `CHANGELOG.md` — move [Unreleased] items to the new version
4. Update `RELEASE_NOTES.md` with the new version's notes
5. Commit with message: `chore: bump version to v<new-version>`
6. Tag the commit: `git tag v<new-version>`
