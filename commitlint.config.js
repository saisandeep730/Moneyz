// Commitlint configuration for Moneyz
// See: https://commitlint.js.org/

const Configuration = {
  extends: ["@commitlint/config-conventional"],
  rules: {
    "header-max-length": [2, "always", 72],
    "scope-case": [2, "always", "lower-case"],
    "subject-case": [2, "always", "lower-case"],
    "subject-empty": [2, "never"],
    "type-case": [2, "always", "lower-case"],
    "type-empty": [2, "never"],
    "type-enum": [
      2,
      "always",
      ["feat", "fix", "docs", "refactor", "test", "chore", "style", "perf"]
    ]
  },
  help: `
    Commit message format: <type>: <subject>

    Types:
      feat    — New feature
      fix     — Bug fix
      docs    — Documentation changes
      refactor— Code refactoring (no feature/fix)
      test    — Test changes
      chore   — Build, CI, tooling
      style   — Formatting, missing semicolons (no code change)
      perf    — Performance improvement

    Examples:
      feat: add transaction category picker
      fix: crash when adding empty transaction
      docs: update API contract for exchange rates
      refactor: extract budget calculation logic
      test: add unit tests for FinanceViewModel
      chore: update Gradle to 8.5
      style: format code with ktlint
  `
};

module.exports = Configuration;
