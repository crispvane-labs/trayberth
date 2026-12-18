# Security Policy — Trayberth

**Publisher:** CrispVane Labs  
**Package ID:** `com.crispvanelabs.trayberth`

## Supported Versions
Security updates are provided for the latest released version of Trayberth on Google Play.

## Reporting a Vulnerability (EU CRA Art. 14 Aligned)
Please report suspected security vulnerabilities privately via GitHub Private Vulnerability Reporting or via `https://crispvanelabs.com/trayberth/support`. Do not disclose unpatched vulnerabilities in public issue trackers.

- **Initial Acknowledgement:** Within **24 hours** of receipt.
- **Triage & Severity Assessment:** Within **72 hours** of receipt.
- **Remediation:** Critical and High vulnerabilities are prioritized for immediate hotfix release and phased rollout.

## Security Architecture Highlights
- **Zero Permissions:** `AndroidManifest.xml` declares zero `<uses-permission>` entries.
- **Offline-Only:** Zero network endpoints, zero WebViews, zero remote code execution.
- **Strict Input Sanitization:** Numeric inputs constrained to `1..88`; custom border stall labels strip ISO control characters and cap at 28 characters.
