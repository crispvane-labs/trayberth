# Trayberth

**Trayberth** (`com.crispvanelabs.trayberth`) is an offline-first Android (Kotlin + Jetpack Compose, API 36+) food court table availability visualizer published by **CrispVane Labs**.

## Key Features
- **2D Food Court Square (88 Tables):** Logical `8 × 11` equal-area table grid covering 100% of a `1:1` square floor plan framed by four border stall labels.
- **Colourblind-Safe Dynamic Organic Gel:** Solid green gel (no lines) represents available tables (`1–88`); red gel with 45° diagonal hatch lines represents unavailable tables.
- **Live Input & Shuffle Spot:** Live numeric input (`1–88`) with inline validation, smooth reduced-motion-aware morphing, and one-tap Shuffle Spot randomization.
- **Accessibility (WCAG 2.2 AA):** High-contrast Light & Dark themes, `>= 48dp` touch targets, colour + pattern legend, centroid-based nearest-stall readout, and TalkBack polite live-region announcements.
- **Zero-PII Offline Architecture:** Requests zero Android permissions and stores only Light/Dark theme mode, 4 customizable local stall border names, and last entered table count on-device via Jetpack DataStore Preferences.
- **Standardized Help & Boolean Search:** Includes `Search Help` supporting `AND`, `OR`, `NOT`, `(...)`, `"exact phrase"`, `-exclude`, `prefix*`, and `section:` / `title:` / `tag:` qualifiers.

## Build & Test
```bash
./gradlew testDebugUnitTest assembleDebug
```

## Public Project Pages
- Privacy Policy: `https://crispvanelabs.com/trayberth/privacy`
- Support: `https://crispvanelabs.com/trayberth/support`
