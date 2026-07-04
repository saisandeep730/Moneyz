# Business Logic Context

## Core Domain

- **Transactions:** Income/expense entries with categories, amounts, dates
- **Budgets:** Monthly spending limits per category with progress tracking
- **Goals:** Savings targets with deadlines and progress percentages
- **Ledger:** IOU balances between friends (dual-entry system)

## Key Rules

- 80% budget threshold triggers warnings, 100% triggers over-limit state
- Offline transactions are queued and synced when online
- Recurring transactions follow defined schedules (daily/weekly/monthly)
- Analytics calculate category breakdowns and monthly trends

See `docs/03_BUSINESS_LOGIC.md` for full details.
