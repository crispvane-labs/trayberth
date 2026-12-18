package com.crispvanelabs.trayberth.domain

import com.crispvanelabs.trayberth.BuildConfig

data class HelpTopic(
    val id: String,
    val title: String,
    val section: String,
    val summary: String,
    val body: String,
    val tags: List<String>
)

/**
 * Standardized Help catalog sorted strictly alphabetically below the fixed "Search Help" box.
 */
object HelpCatalog {
    const val PRIVACY_URL = "https://crispvanelabs.com/trayberth/privacy"
    const val SUPPORT_URL = "https://crispvanelabs.com/trayberth/support"

    val quickInsertOperators: List<Pair<String, String>> = listOf(
        "AND" to " AND ",
        "OR" to " OR ",
        "NOT" to " NOT ",
        "\"phrase\"" to "\"\"",
        "(group)" to "()",
        "-exclude" to " -",
        "section:" to "section:"
    )

    val topics: List<HelpTopic> = listOf(
        HelpTopic(
            id = "about",
            title = "About",
            section = "about",
            summary = "Trayberth v${BuildConfig.VERSION_NAME} — 2D food court 88-table availability visualizer.",
            body = "Trayberth (${BuildConfig.APPLICATION_ID}, version ${BuildConfig.VERSION_NAME}) is an offline-first food court table availability visualizer published by CrispVane Labs. It maps 1 to 88 available tables onto a 2D square floor plan using solid green gel for available seating and red diagonal-lined gel for unavailable seating.",
            tags = listOf("about", "version", "trayberth", "crispvane")
        ),
        HelpTopic(
            id = "features_usage",
            title = "Features and Usage guide",
            section = "usage",
            summary = "How to enter 1-88 tables, read solid green vs. red diagonal gel, and customize stall borders.",
            body = "1. Enter a whole number from 1 to 88 in the textbox above the square.\n" +
                "2. Solid green gel (no lines) shows available tables; red gel with 45-degree diagonal lines shows unavailable tables across all 88 table cells.\n" +
                "3. Tap Shuffle Spot to re-randomize the organic green gel shape and location for the same table count.\n" +
                "4. Check the legend card below the square for exact counts, percentage, and nearest border stall(s).\n" +
                "5. Open Settings to Switch Light/Dark modes or customize the 4 local border stall names.",
            tags = listOf("usage", "guide", "gel", "tables", "shuffle", "stalls", "colorblind")
        ),
        HelpTopic(
            id = "insert_operator",
            title = "Insert Search Operator",
            section = "search",
            summary = "Tap operator chips to build Boolean and field-scoped Search Help queries.",
            body = "Use the operator chips below to insert AND, OR, NOT, exact phrase quotes, grouping parentheses, exclusions (-), or section: filters directly into the Search Help box.",
            tags = listOf("search", "operator", "boolean", "insert", "filter")
        ),
        HelpTopic(
            id = "legal_licenses",
            title = "Legal & Licenses",
            section = "legal",
            summary = "Trademark notice, copyright, and consumer-law compliance information.",
            body = "Trayberth and CrispVane Labs names, icons, and store presentation assets are reserved trademarks of CrispVane Labs. Default border stall labels use generic food-court categories so no third-party restaurant trademarks are embedded in the application.",
            tags = listOf("legal", "license", "trademark", "copyright", "compliance")
        ),
        HelpTopic(
            id = "privacy_security",
            title = "Privacy & Security",
            section = "privacy",
            summary = "100% offline, zero-PII, zero-permission architecture with local-only preferences.",
            body = "Trayberth requests zero Android permissions, runs 100% offline, and collects, stores, or transmits zero personal information (PII). No automated decision-making (ADM) affecting legal or significant rights is performed. Only your Light/Dark mode, custom border stall names, and last table count are saved locally on-device. Full policy: $PRIVACY_URL",
            tags = listOf("privacy", "security", "offline", "zero-pii", "permissions", "datastore")
        ),
        HelpTopic(
            id = "report_concern",
            title = "Report a Concern",
            section = "support",
            summary = "How to report bugs, accessibility issues, or security vulnerabilities.",
            body = "To report a bug, accessibility barrier, or security concern, visit our support page at $SUPPORT_URL. Security vulnerabilities are triaged under our 24h/72h disclosure policy documented in SECURITY.md.",
            tags = listOf("report", "support", "bug", "vulnerability", "accessibility", "concern")
        ),
        HelpTopic(
            id = "search_reference",
            title = "Search Operator & Command Reference",
            section = "search",
            summary = "Full syntax reference for Boolean AND/OR/NOT, phrases, wildcards, and field qualifiers.",
            body = "Supported Search Help operators:\n" +
                "- AND / OR / NOT: Combine or negate terms (e.g. privacy AND offline, gel OR shuffle, stall NOT dark).\n" +
                "- Parentheses (...): Group expressions (e.g. (green OR red) AND gel).\n" +
                "- Exact phrase \"...\": Match exact wording (e.g. \"diagonal lines\").\n" +
                "- Exclusion -term: Exclude topics containing a term (e.g. tables -privacy).\n" +
                "- Wildcard term*: Match prefixes (e.g. priv* matches privacy).\n" +
                "- Field qualifiers: section:<name>, title:<term>, tag:<term> (e.g. section:privacy).",
            tags = listOf("search", "reference", "boolean", "syntax", "wildcard", "commands")
        ),
        HelpTopic(
            id = "third_party_notices",
            title = "Third Party Notices & Consent",
            section = "notices",
            summary = "Open-source library attributions (Kotlin, Jetpack Compose, AndroidX, Material 3) and zero-tracking notice.",
            body = "Trayberth uses open-source libraries licensed under the Apache License 2.0, including Kotlin Standard Library, AndroidX Core, Jetpack Compose, Material 3, AndroidX Lifecycle, and Jetpack DataStore. No third-party analytics, ad SDKs, or external AI endpoints are integrated, so no third-party data-sharing consent is required.",
            tags = listOf("third-party", "notices", "consent", "apache", "kotlin", "compose", "opensource")
        )
    ).sortedBy { it.title.lowercase() }
}
