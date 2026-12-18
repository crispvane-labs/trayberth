# Trayberth — Food Court Available Table Finder

**Trayberth** (`com.crispvanelabs.trayberth`) is an offline-first, zero-PII **Food Court Available Table Finder** for **Android**, **iPhone**, and **macOS**, published by **CrispVane Labs**.

## Supported Platforms (`v0.6.0`)
- **Android (`app/`):** Native Kotlin + Jetpack Compose (Material 3, `compileSdk 36` / `targetSdk 36`, `minSdk 26`, R8 shrunk, 16 KB ELF page-size aligned).
- **iPhone (`ios/`):** Native Swift 6 + SwiftUI (`Xcode 27`, iOS 17.0+, signed `PrivacyInfo.xcprivacy`, zero-alpha `1024×1024` AppIcon).
- **macOS (`macos/`):** Native Apple Silicon (`arm64`) Swift 6 + SwiftUI (`macOS 14.0+`, App Sandbox enabled, Hardened Runtime, Apple-Notarised & Stapled Developer ID CA G2).

## Key Features
- **2D Food Court Square (88 Tables):** Logical `8 × 11` equal-area table grid covering 100% of a `1:1` square floor plan framed by four trademark-free default border stall labels (`Burger Bar`, `Fried Chicken`, `Chinese Food`, `Sandwich Shop`), customizable locally on-device.
- **Colourblind-Safe Multi-Zone Organic Gel (WCAG 2.2 SC 1.4.11):** Solid green gel zones with a crisp white outer separator (zero interior lines) represent available tables (`1–88`); red gel with opaque 45° diagonal hatch lines represents unavailable tables. Empty input displays `0 / 88 (0%)` (100% red with diagonal lines).
- **Digits-Only Input & Shuffle Spot:** Strict ASCII `0–9` number pad input (`1–88`), smooth reduced-motion-aware morphing, and one-tap **Shuffle Spot** randomization across multiple random zones.
- **High-Contrast Monochrome Buttons & Accessibility:** Four-rounded-corner buttons with pure black background / white text in Light mode and pure white background / black text in Dark mode, `>= 48dp/pt` touch targets, TalkBack & VoiceOver support.
- **100% Offline, Local-Only Storage:** Requests zero user-granted, dangerous, or network permissions and stores only Light/Dark mode, optional custom border stall names, and last valid table count locally on-device.

## Releases & Public Project Pages
- **GitHub Releases (macOS Notarised ZIP, Signed Android APK, CycloneDX SBOM):** `https://github.com/crispvane-labs/trayberth/releases`
- **Privacy Policy:** `https://crispvanelabs.com/trayberth/privacy`
- **Support:** `https://crispvanelabs.com/trayberth/support`
