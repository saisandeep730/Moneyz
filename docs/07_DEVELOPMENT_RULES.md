# Development Rules

## Git Workflow

### Branch Naming

- `feature/<description>` — New features
- `bugfix/<description>` — Bug fixes
- `chore/<description>` — Tooling, build, CI
- `refactor/<description>` — Code refactoring
- `docs/<description>` — Documentation only
- `release/v<version>` — Release preparation

### Commit Messages

Use conventional commits: `<type>: <short description>`

Types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `style`, `perf`

Examples:
- `feat: add transaction category picker`
- `fix: crash when adding empty transaction`
- `docs: update API contract for exchange rates`

### Workflow

```
Sprint Planning
      │
      ▼
Update Documentation
      │
      ▼
Create Feature Branch
      │
      ▼
Implement Feature
      │
      ▼
Run Tests
      │
      ▼
Run Lint
      │
      ▼
Code Review
      │
      ▼
Update Documentation
      │
      ▼
Commit
      │
      ▼
Push
      │
      ▼
Merge to develop/main
      │
      ▼
Tag Release
```

- Squash commits before merging to main
- Pull requests require at least one review

## Code Review

- All changes go through a pull request
- Automated checks must pass (lint, tests, build)
- Reviewers check for:
  - Correctness
  - Test coverage
  - Adherence to coding standards
  - Performance considerations
  - Security implications

## Build System

- Use Gradle with Kotlin DSL
- Version catalog (`gradle/libs.versions.toml`) for dependency management
- Never commit local.properties or IDE-specific files

## Environment Configuration

- Secrets managed via `.env` files and `secrets-gradle-plugin`
- `.env.example` checked in with placeholder values
- Firebase configuration via `google-services.json` (not checked in)

## Pre-commit Checklist

- [ ] Code compiles without errors
- [ ] Lint passes (`./gradlew lint`)
- [ ] Unit tests pass (`./gradlew test`)
- [ ] UI tests pass (`./gradlew connectedCheck`)
- [ ] No hardcoded strings (use string resources)
- [ ] No Log statements in production code

## Definition of Done

No feature is considered complete until all of the following are satisfied:

- [ ] Code is implemented
- [ ] Tests pass
- [ ] Documentation is updated (CHANGELOG.md, relevant docs/)
- [ ] AI context (`docs/context/`) is updated
- [ ] Feature is committed
- [ ] Feature is pushed to GitHub

This is the team's binding Definition of Done. A PR cannot be merged unless all items are checked.
