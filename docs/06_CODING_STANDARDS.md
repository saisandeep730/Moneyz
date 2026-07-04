# Coding Standards

## Language

All code is written in **Kotlin**.

## Naming Conventions

- **Classes/Interfaces:** PascalCase (`TransactionRepository`)
- **Functions/Properties:** camelCase (`getTransactions()`)
- **Constants:** UPPER_SNAKE_CASE (`MAX_BUDGET_LIMIT`)
- **Composables:** PascalCase (`TransactionCard`)
- **Files:** Match the primary class/function name

## Code Style

- 4-space indentation
- Maximum line length: 120 characters
- Explicit visibility modifiers required
- Use `val` over `var` wherever possible
- Prefer `when` over chained `if-else`
- Use `sealed class` / `sealed interface` for state representation
- Compose state hoisting pattern

## Package Structure

```
com.moneyz.app/
  ui/          — Screens, ViewModels, Composables
  data/        — Repositories, Data Sources, Models
  domain/      — Use Cases, Domain Models (optional)
  di/          — Dependency Injection
  util/        — Extensions, Helpers
  navigation/  — Route definitions
```

## Testing

- Test files mirror source file locations
- Naming: `{Class}Test` or `{Feature}ScreenTest`
- Use descriptive test function names
- Follow Given-When-Then pattern in test comments
