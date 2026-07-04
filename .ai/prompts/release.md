# Release Prompt

You are preparing a release for Moneyz. Follow the release checklist:

1. **Version Bump**: Update version in `app/build.gradle.kts` and `docs/17_VERSIONING.md`.
2. **Changelog**: Move [Unreleased] entries to the new version in `CHANGELOG.md`.
3. **Release Notes**: Write release notes in `RELEASE_NOTES.md` with highlights and known issues.
4. **Tag**: Create a git tag: `git tag v<version>` and push.
5. **Build**: Run `./gradlew assembleRelease` to verify the build.
6. **Test**: Run full test suite: `./gradlew lint test connectedCheck`.
7. **Assets**: Ensure screenshots in `assets/screenshots/` are up to date.
8. **CI**: Verify CI pipeline passes on the release branch.

Branch naming: `release/v<version>`
