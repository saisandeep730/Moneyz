# UI Guidelines

## Design System

Moneyz uses **Material3 (Material You)** theming with a custom color scheme.

### Typography

- Primary font: System default (Roboto on most devices)
- Headlines: `MaterialTheme.typography.headlineLarge/Medium/Small`
- Body: `MaterialTheme.typography.bodyLarge/Medium/Small`
- Labels: `MaterialTheme.typography.labelLarge/Medium/Small`

### Colors

Colors are defined in `Theme.kt` using `MaterialTheme.colorScheme`. Dark mode and dynamic colors (Android 12+) are supported.

### Components

- **Bottom Navigation** for primary app sections
- **Cards** for transaction and budget items
- **Charts** for spending analytics
- **Dialogs** for confirmations and input
- **Snackbars** for brief notifications

## Screen Layout

Each screen follows this structure:
1. TopAppBar with screen title and optional actions
2. Scrollable content area
3. FloatingActionButton for primary actions (where applicable)

## Accessibility

- All interactive elements have content descriptions
- Sufficient color contrast ratios
- Touch targets are at least 48dp
- Text scaling is supported

## Testing

UI components are tested using Compose UI Test framework and Roborazzi for visual regression.
