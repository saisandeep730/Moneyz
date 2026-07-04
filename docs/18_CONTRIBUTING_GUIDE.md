# Contributing Guide

## Welcome

Thank you for your interest in contributing to Moneyz! This guide will help you get started.

## Quick Start

1. **Fork** the repository on GitHub
2. **Clone** your fork: `git clone https://github.com/yourusername/moneyz.git`
3. **Set up** the development environment (see `README.md`)
4. **Create a branch**: `git checkout -b feature/my-feature`
5. **Make changes** following our coding standards
6. **Test**: `./gradlew lint test`
7. **Commit**: Use clear, descriptive commit messages
8. **Push** and **create a pull request**

## Development Workflow

### Feature Development

1. Check `docs/14_BACKLOG.md` for available tasks
2. Assign yourself to the task (if on GitHub Projects)
3. Create a feature branch from `develop`
4. Update documentation before implementing
5. Implement following MVVM + Repository pattern
6. Write/update tests
7. Run lint and tests
8. Create a pull request to `develop`

### Bug Fixes

1. Check if the bug is in `docs/15_KNOWN_ISSUES.md`
2. Create a bugfix branch from `develop`
3. Fix the issue with minimal changes
4. Add a regression test
5. Create a pull request

## Commit Message Style

```
<type>: <short description>

<optional longer description>
```

Types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `style`

Examples:
- `feat: add transaction category picker`
- `fix: crash when adding empty transaction`
- `docs: update API contract for exchange rates`

## Pull Request Guidelines

- One feature/fix per PR
- Reference the issue number: `Fixes #123`
- Ensure all CI checks pass
- Request review from at least one team member
- Update documentation if the PR changes behavior

## Code of Conduct

Be respectful, constructive, and inclusive. Harassment and discriminatory behavior will not be tolerated.

## Questions?

Open a GitHub Discussion or reach out to the maintainers.
