# Known Issues (Context)

## Active Issues

- Firestore offline persistence may serve stale data after sync failure — retry logic needed
- Roborazzi screenshot tests are sensitive to rendering environment differences
- CameraX preview has frame drops on devices with less than 4GB RAM
- Currency formatting is US-centric (hardcoded USD symbol position)

## Mitigations

- Manual refresh button available on transaction list screen
- Roborazzi tests run with verified golden files; CI uses consistent environment
- Camera quality can be reduced in settings for low-end devices
- Currency will be parameterized when multi-currency support is implemented

See `docs/15_KNOWN_ISSUES.md` for the full list.
