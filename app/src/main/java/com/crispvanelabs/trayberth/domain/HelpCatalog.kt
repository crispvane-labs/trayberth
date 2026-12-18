package com.crispvanelabs.trayberth.domain

import com.crispvanelabs.trayberth.BuildConfig

data class HelpTopic(
    val id: String,
    val title: String,
    val summary: String,
    val body: String
)

/**
 * Standardized Help catalog sorted strictly alphabetically.
 */
object HelpCatalog {
    const val PRIVACY_URL = "https://crispvanelabs.com/trayberth/privacy"
    const val SUPPORT_URL = "https://crispvanelabs.com/trayberth/support"

    val topics: List<HelpTopic> = listOf(
        HelpTopic(
            id = "about",
            title = "About",
            summary = "Trayberth v${BuildConfig.VERSION_NAME} — Food Court Available Table Finder.",
            body = "Trayberth (${BuildConfig.APPLICATION_ID}, version ${BuildConfig.VERSION_NAME}) is an offline-first Food Court Available Table Finder published by CrispVane Labs. It maps 1 to 88 available tables onto a 2D square floor plan using solid green gel for available seating and red diagonal-lined gel for unavailable seating."
        ),
        HelpTopic(
            id = "features_usage",
            title = "Features and Usage guide",
            summary = "How to enter 1-88 tables, read solid green vs. red diagonal gel, and customize stall borders.",
            body = "1. Tap the textbox above the square to open the number pad and enter a whole number from 1 to 88.\n" +
                "2. Solid green gel (no lines) shows available tables across one or more random zones; red gel with 45-degree diagonal lines shows unavailable tables across all 88 tables.\n" +
                "3. Clear the textbox to display 0 available tables (100% red with diagonal lines).\n" +
                "4. Tap Shuffle Spot to re-randomize the green gel zones and shapes for the same table count.\n" +
                "5. Open Settings to Switch Light/Dark modes or customize the 4 local border stall names."
        ),
        HelpTopic(
            id = "legal_licenses",
            title = "Legal & Licenses",
            summary = "Trademark notice, copyright, and consumer-law compliance information.",
            body = "Trayberth and CrispVane Labs names, icons, and store presentation assets are reserved trademarks of CrispVane Labs. Default border stall labels use generic food-court categories so no third-party restaurant trademarks are embedded in the application."
        ),
        HelpTopic(
            id = "privacy_security",
            title = "Privacy & Security",
            summary = "100% offline, zero user-granted permissions, local-only preferences.",
            body = "Trayberth requests zero user-granted, dangerous, or network permissions, runs 100% offline, and transmits zero data off-device. No automated decision-making (ADM) affecting legal or significant rights is performed. Only your Light/Dark mode, optional user-entered border stall labels (please avoid entering sensitive personal data), and last valid table count are saved locally on-device and excluded from cloud backup and device-to-device transfer. Full policy: $PRIVACY_URL"
        ),
        HelpTopic(
            id = "report_concern",
            title = "Report a Concern",
            summary = "How to report bugs, accessibility issues, or security vulnerabilities.",
            body = "To report a bug, accessibility barrier, or security concern, visit our support page at $SUPPORT_URL. Security reports are handled under our 24h acknowledgement / 72h triage coordinated vulnerability disclosure (CVD) policy documented in SECURITY.md."
        ),
        HelpTopic(
            id = "third_party_notices",
            title = "Third Party Notices & Consent",
            summary = "Open-source library attributions (Apache-2.0 and BSD-3-Clause) and zero-tracking notice.",
            body = "Trayberth uses open-source libraries under Apache License 2.0 (Kotlin Standard Library, kotlinx.coroutines, AndroidX Core, Jetpack Compose, Material 3, AndroidX Lifecycle, Jetpack DataStore, Okio, JSpecify) and BSD-3-Clause (androidx.datastore:datastore-preferences-external-protobuf, repackaged Protocol Buffers — Copyright Google Inc., all rights reserved). See THIRD_PARTY_NOTICES.md for full licence text. No third-party analytics, ad SDKs, or cloud AI endpoints are integrated."
        )
    ).sortedBy { it.title.lowercase() }
}
