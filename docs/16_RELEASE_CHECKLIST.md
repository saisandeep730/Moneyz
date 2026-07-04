# Release Checklist

## Pre-Release

- [ ] All Sprint tasks are complete
- [ ] All P0 and P1 bugs are fixed
- [ ] No known critical issues in `docs/15_KNOWN_ISSUES.md`
- [ ] CHANGELOG.md is updated for the release
- [ ] RELEASE_NOTES.md is written

## Build

- [ ] Version bumped in `app/build.gradle.kts` (versionCode, versionName)
- [ ] Release signing configuration is correct
- [ ] ProGuard/R8 mapping file is saved
- [ ] Build succeeds: `./gradlew assembleRelease`
- [ ] Lint passes: `./gradlew lint`

## Testing

- [ ] Full test suite passes: `./gradlew test connectedCheck`
- [ ] Manual smoke test on physical device
- [ ] Roborazzi screenshots are up to date
- [ ] Test on multiple API levels (API 26, 33, 35)
- [ ] Test offline mode
- [ ] Test with slow network (3G throttling)

## Documentation

- [ ] `docs/` is up to date
- [ ] API contracts are current
- [ ] Screenshots in `assets/screenshots/` are updated
- [ ] README.md reflects latest features

## Deployment

- [ ] Release branch created: `release/v<version>`
- [ ] Git tag created: `git tag v<version>`
- [ ] APK/AAB uploaded to Play Store (if applicable)
- [ ] Release notes published

## Post-Release

- [ ] Merge release branch to main
- [ ] Merge main back to develop
- [ ] Update version to next dev version (e.g., 0.2.0-dev)
- [ ] Announce release to team
