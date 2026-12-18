import Foundation

public struct HelpTopic: Identifiable, Equatable, Sendable {
    public let id: String
    public let title: String
    public let summary: String
    public let body: String

    public init(id: String, title: String, summary: String, body: String) {
        self.id = id
        self.title = title
        self.summary = summary
        self.body = body
    }
}

/// Standardized Help catalog sorted strictly alphabetically (6 topics, zero search code).
public enum HelpCatalog {
    public static let privacyURL = "https://crispvanelabs.com/trayberth/privacy"
    public static let supportURL = "https://crispvanelabs.com/trayberth/support"

    public static var appVersion: String {
        (Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String) ?? "0.6.0"
    }

    public static var topics: [HelpTopic] {
        [
            HelpTopic(
                id: "about",
                title: "About",
                summary: "Trayberth v\(appVersion) — Food Court Available Table Finder.",
                body: "Trayberth (com.crispvanelabs.trayberth, version \(appVersion)) is an offline-first Food Court Available Table Finder published by CrispVane Labs. It maps 1 to 88 available tables onto a 2D square floor plan using solid green gel for available seating and red diagonal-lined gel for unavailable seating."
            ),
            HelpTopic(
                id: "features_usage",
                title: "Features and Usage guide",
                summary: "How to enter 1-88 tables, read solid green vs. red diagonal gel, and customize stall borders.",
                body: "1. Tap the textbox above the square to open the number pad and enter a whole number from 1 to 88.\n" +
                    "2. Solid green gel (no lines) shows available tables across one or more random zones; red gel with 45-degree diagonal lines shows unavailable tables across all 88 tables.\n" +
                    "3. Clear the textbox to display 0 available tables (100% red with diagonal lines).\n" +
                    "4. Tap Shuffle Spot to re-randomize the green gel zones and shapes for the same table count.\n" +
                    "5. Open Settings to Switch Light/Dark modes or customize the 4 local border stall names."
            ),
            HelpTopic(
                id: "legal_licenses",
                title: "Legal & Licenses",
                summary: "Trademark notice, copyright, and consumer-law compliance information.",
                body: "Trayberth and CrispVane Labs names, icons, and store presentation assets are reserved trademarks of CrispVane Labs. Default border stall labels use generic food-court categories so no third-party restaurant trademarks are embedded in the application."
            ),
            HelpTopic(
                id: "privacy_security",
                title: "Privacy & Security",
                summary: "100% offline, zero tracking, zero user-granted permissions, local-only preferences.",
                body: "Trayberth requests zero user-granted, sensitive, or network permissions, runs 100% offline, and transmits zero data off-device. No automated decision-making (ADM) affecting legal or significant rights is performed. Only your Light/Dark mode, optional user-entered border stall labels (please avoid entering sensitive personal data), and last valid table count are saved locally on-device via UserDefaults (PrivacyInfo.xcprivacy CA92.1). Full policy: \(privacyURL)"
            ),
            HelpTopic(
                id: "report_concern",
                title: "Report a Concern",
                summary: "How to report bugs, accessibility issues, or security vulnerabilities.",
                body: "To report a bug, accessibility barrier, or security concern, visit our support page at \(supportURL). Security reports are handled under our 24h acknowledgement / 72h triage coordinated vulnerability disclosure (CVD) policy documented in SECURITY.md."
            ),
            HelpTopic(
                id: "third_party_notices",
                title: "Third Party Notices & Consent",
                summary: "Built exclusively with Apple system frameworks — zero third-party SDKs or tracking.",
                body: "Trayberth for iPhone is built exclusively with Apple system frameworks (Swift, SwiftUI, Foundation, Observation) and bundles zero third-party SDKs, analytics libraries, ad networks, or external AI endpoints, so no third-party data-sharing consent is required."
            )
        ].sorted { $0.title.localizedCaseInsensitiveCompare($1.title) == .orderedAscending }
    }
}
