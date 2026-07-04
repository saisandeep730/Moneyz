# Releases

This directory contains release artifacts organized by version.

## Structure

```
release/
  v0.1.0/
    notes.md          — Release notes for this version
    apk/              — Release APK/AAB files
    screenshots/      — Release screenshots and assets
  v0.2.0/
    ...
```

## Process

1. Follow the release checklist in `docs/16_RELEASE_CHECKLIST.md`
2. Create a version directory: `release/v<major>.<minor>.<patch>/`
3. Write `notes.md` with release highlights
4. Place build artifacts in `apk/`
5. Place updated screenshots in `screenshots/`
6. Tag the release in git: `git tag v<version>`
