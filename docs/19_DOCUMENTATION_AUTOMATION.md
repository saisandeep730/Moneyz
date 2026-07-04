# Documentation Automation

## Rule

No feature is considered complete until all related documentation is updated.

## Automation Trigger

Whenever a feature branch is merged to `develop` or `main`, the following files MUST be updated:

| File | When to Update |
|------|----------------|
| `CHANGELOG.md` | Every feature, fix, or notable change |
| `docs/context/current.md` | After sprint task completion |
| `docs/context/todo.md` | When tasks are started, blocked, or completed |
| `README.md` | When user-visible features change (new screens, UI) |

## Checklist Integration

This rule is codified in the Definition of Done in `docs/07_DEVELOPMENT_RULES.md` and enforced via the PR template checklist in `.github/PULL_REQUEST_TEMPLATE.md`.

## Manual Process

For each completed feature:

1. Add a changelog entry under `[Unreleased]` in `CHANGELOG.md`
2. Update `docs/context/current.md` with the new sprint progress
3. Move completed tasks from "In Progress" to "Completed" in `docs/context/todo.md`
4. If the feature adds user-visible UI, update `README.md` with screenshots or descriptions
5. If the feature changes public API, update `docs/11_API_CONTRACT.md`
6. If the feature adds new dependencies, update `gradle/libs.versions.toml`

## Future Automation

Consider adding a Git hook or CI step that verifies documentation changes are included in PRs that modify source code.
