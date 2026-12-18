import Foundation

public enum ThemeMode: String, CaseIterable, Sendable {
    case system
    case light
    case dark

    public var label: String {
        switch self {
        case .system: return "System"
        case .light: return "Light"
        case .dark: return "Dark"
        }
    }
}

public struct TrayberthPreferences: Equatable, Sendable {
    public static let defaultCount = 22
    public static let maxStallNameLength = 28

    public let themeMode: ThemeMode
    public let stallBorders: StallBorders
    public let lastAvailableCount: Int

    public init(
        themeMode: ThemeMode = .system,
        stallBorders: StallBorders = StallBorders(),
        lastAvailableCount: Int = TrayberthPreferences.defaultCount
    ) {
        self.themeMode = themeMode
        self.stallBorders = stallBorders
        self.lastAvailableCount = min(
            OrganicGelEngine.maxAvailableTables,
            max(OrganicGelEngine.minAvailableTables, lastAvailableCount)
        )
    }

    private static func isForbiddenScalar(_ scalar: UnicodeScalar) -> Bool {
        let v = scalar.value
        if v < 0x20 || (v >= 0x7F && v <= 0x9F) { return true } // ISO control chars
        if (0x202A...0x202E).contains(v) || (0x2066...0x2069).contains(v) { return true } // Bidi overrides
        if v == 0x200E || v == 0x200F || v == 0x061C { return true }
        return false
    }

    /// Live-edit sanitizer: strips ISO/bidi controls and caps at 28 Unicode scalars without trimming mid-edit spaces.
    public static func sanitizeLiveStallInput(_ raw: String) -> String {
        var scalars = String.UnicodeScalarView()
        var count = 0
        for scalar in raw.unicodeScalars {
            if !isForbiddenScalar(scalar) {
                if count >= maxStallNameLength { break }
                scalars.append(scalar)
                count += 1
            }
        }
        return String(scalars)
    }

    public static func sanitizeStallName(_ raw: String?, fallback: String) -> String {
        guard let raw else { return fallback }
        let cleaned = sanitizeLiveStallInput(raw).trimmingCharacters(in: .whitespacesAndNewlines)
        return cleaned.isEmpty ? fallback : cleaned
    }
}

public protocol PreferencesStore: Sendable {
    func load() -> TrayberthPreferences
    func saveThemeMode(_ mode: ThemeMode)
    func saveStallBorders(_ borders: StallBorders)
    func saveLastAvailableCount(_ count: Int)
}

public final class InMemoryPreferencesStore: PreferencesStore, @unchecked Sendable {
    private let lock = NSLock()
    private var prefs: TrayberthPreferences

    public init(initial: TrayberthPreferences = TrayberthPreferences()) {
        self.prefs = initial
    }

    public func load() -> TrayberthPreferences {
        lock.withLock { prefs }
    }

    public func saveThemeMode(_ mode: ThemeMode) {
        lock.withLock {
            prefs = TrayberthPreferences(
                themeMode: mode,
                stallBorders: prefs.stallBorders,
                lastAvailableCount: prefs.lastAvailableCount
            )
        }
    }

    public func saveStallBorders(_ borders: StallBorders) {
        let sanitized = StallBorders(
            top: TrayberthPreferences.sanitizeStallName(borders.top, fallback: StallBorders.defaultTop),
            bottom: TrayberthPreferences.sanitizeStallName(borders.bottom, fallback: StallBorders.defaultBottom),
            left: TrayberthPreferences.sanitizeStallName(borders.left, fallback: StallBorders.defaultLeft),
            right: TrayberthPreferences.sanitizeStallName(borders.right, fallback: StallBorders.defaultRight)
        )
        lock.withLock {
            prefs = TrayberthPreferences(
                themeMode: prefs.themeMode,
                stallBorders: sanitized,
                lastAvailableCount: prefs.lastAvailableCount
            )
        }
    }

    public func saveLastAvailableCount(_ count: Int) {
        lock.withLock {
            prefs = TrayberthPreferences(
                themeMode: prefs.themeMode,
                stallBorders: prefs.stallBorders,
                lastAvailableCount: count
            )
        }
    }
}

/// Local-only UserDefaults preferences store (CA92.1 in PrivacyInfo.xcprivacy).
public final class UserDefaultsPreferencesStore: PreferencesStore, @unchecked Sendable {
    private enum Keys {
        static let themeMode = "trayberth.theme_mode"
        static let stallTop = "trayberth.stall_top"
        static let stallBottom = "trayberth.stall_bottom"
        static let stallLeft = "trayberth.stall_left"
        static let stallRight = "trayberth.stall_right"
        static let lastAvailableCount = "trayberth.last_available_count"
    }

    private let defaults: UserDefaults

    public init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
    }

    public func load() -> TrayberthPreferences {
        let theme = ThemeMode(rawValue: defaults.string(forKey: Keys.themeMode) ?? "") ?? .system
        let borders = StallBorders(
            top: TrayberthPreferences.sanitizeStallName(defaults.string(forKey: Keys.stallTop), fallback: StallBorders.defaultTop),
            bottom: TrayberthPreferences.sanitizeStallName(defaults.string(forKey: Keys.stallBottom), fallback: StallBorders.defaultBottom),
            left: TrayberthPreferences.sanitizeStallName(defaults.string(forKey: Keys.stallLeft), fallback: StallBorders.defaultLeft),
            right: TrayberthPreferences.sanitizeStallName(defaults.string(forKey: Keys.stallRight), fallback: StallBorders.defaultRight)
        )
        let storedCount = defaults.object(forKey: Keys.lastAvailableCount) as? Int ?? TrayberthPreferences.defaultCount
        return TrayberthPreferences(
            themeMode: theme,
            stallBorders: borders,
            lastAvailableCount: storedCount
        )
    }

    public func saveThemeMode(_ mode: ThemeMode) {
        defaults.set(mode.rawValue, forKey: Keys.themeMode)
    }

    public func saveStallBorders(_ borders: StallBorders) {
        defaults.set(TrayberthPreferences.sanitizeStallName(borders.top, fallback: StallBorders.defaultTop), forKey: Keys.stallTop)
        defaults.set(TrayberthPreferences.sanitizeStallName(borders.bottom, fallback: StallBorders.defaultBottom), forKey: Keys.stallBottom)
        defaults.set(TrayberthPreferences.sanitizeStallName(borders.left, fallback: StallBorders.defaultLeft), forKey: Keys.stallLeft)
        defaults.set(TrayberthPreferences.sanitizeStallName(borders.right, fallback: StallBorders.defaultRight), forKey: Keys.stallRight)
    }

    public func saveLastAvailableCount(_ count: Int) {
        let clamped = min(OrganicGelEngine.maxAvailableTables, max(OrganicGelEngine.minAvailableTables, count))
        defaults.set(clamped, forKey: Keys.lastAvailableCount)
    }
}
