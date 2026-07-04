# Business Logic

## Core Domain Rules

This document describes the core business logic and domain rules implemented in Moneyz.

### Transaction Management

- Each transaction belongs to a category.
- Transactions can be income or expense.
- Recurring transactions repeat on a defined schedule.
- Transactions cannot be deleted — they can only be soft-deleted or edited.

### Budget Rules

- Budgets are set per category per month.
- Spending against a budget is calculated from the sum of expense transactions in that category for the current month.
- When spending exceeds 80% of the budget, a warning is shown.
- When spending exceeds 100%, the budget is marked as exceeded.

### Savings Goals

- Goals have a target amount and a deadline.
- Progress is tracked as a percentage of saved amount toward the target.
- Automatic transfers from income can be configured.

### Analytics

- Spending breakdown by category (pie/bar charts).
- Monthly comparison of income vs. expenses.
- Top spending categories.

> **Note:** Detailed business logic implementation can be found in the respective ViewModels and Repository classes.
