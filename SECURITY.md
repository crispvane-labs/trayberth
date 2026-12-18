# Security Policy — Trayberth

**Publisher:** CrispVane Labs  
**Package ID:** `com.crispvanelabs.trayberth`

## Supported Versions
Security updates are provided for the latest released version of Trayberth on Google Play.

## Coordinated Vulnerability Disclosure (CVD) & Regulatory Reporting
Please report suspected security vulnerabilities privately via the Trayberth Support page (`https://crispvanelabs.com/trayberth/support`). Do not disclose unpatched vulnerabilities in public forums.

- **Publisher CVD Intake Targets:**
  - **Initial Acknowledgement:** Within **24 hours** of receipt.
  - **Triage & Severity Assessment:** Within **72 hours** of receipt.
  - **Remediation:** Critical and High vulnerabilities are prioritized for immediate hotfix release and phased rollout.
- **EU Cyber Resilience Act (CRA) Art. 14 Note:** Where applicable, manufacturer reporting of actively exploited vulnerabilities or severe incidents to CSIRT/ENISA follows statutory 24-hour early-warning and 72-hour notification timelines separately from inbound researcher triage.

## Security Architecture Highlights
- **Permissions:** The source `AndroidManifest.xml` declares zero `<uses-permission>` entries, and the shipped release build requests **zero user-granted, dangerous, or network permissions** (AndroidX Core injects one internal, app-scoped `signature`-level `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` self-permission).
- **Offline-Only:** Zero network endpoints, zero WebViews, zero remote code execution.
- **Data Extraction Protection:** `android:allowBackup="false"` plus Android 12+ `data_extraction_rules.xml` exclude both cloud backup and device-to-device transfer.
- **Strict Input Sanitization:** Numeric inputs accept ASCII digits `0–9` only (`1..88`, empty = `0`); custom border stall labels strip ISO control and Unicode bidi-override characters and cap safely at 28 Unicode code points.
