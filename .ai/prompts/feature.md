# Feature Implementation Prompt

You are implementing a new feature for Moneyz. Follow these steps:

1. **Plan**: Read `docs/14_BACKLOG.md` and `docs/10_ROADMAP.md` to understand the feature context.
2. **Document**: Update relevant docs (API contract, architecture, schema) before coding.
3. **Branch**: Create a feature branch (`feature/<description>`).
4. **Implement**: Follow MVVM pattern — Data layer (Repository/DataSource) → ViewModel → Compose UI.
5. **Test**: Add unit tests for ViewModels, UI tests for screens.
6. **Verify**: Run `./gradlew lint test` to ensure no regressions.
7. **Changelog**: Add entry to `CHANGELOG.md` under [Unreleased].
8. **Commit**: Use clear commit messages in present tense.

Refer to `docs/06_CODING_STANDARDS.md` for code style and `docs/07_DEVELOPMENT_RULES.md` for process.
