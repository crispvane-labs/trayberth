import Foundation
import Observation

@MainActor
@Observable
public final class TrayberthViewModel {
    public static let defaultAvailableTables = 22
    private static let maxInputLength = 4

    public private(set) var inputText: String
    public private(set) var availableCount: Int
    public private(set) var validationError: String?
    public private(set) var cluster: GelCluster
    public private(set) var stallBorders: StallBorders
    public private(set) var themeMode: ThemeMode

    private let preferencesStore: PreferencesStore
    private let seedSupplier: () -> UInt64

    public var availabilityPercent: Int {
        if availableCount <= 0 { return 0 }
        if availableCount >= OrganicGelEngine.totalTables { return 100 }
        let rounded = Int((Double(availableCount) * 100.0 / Double(OrganicGelEngine.totalTables)).rounded())
        return min(99, max(1, rounded))
    }

    public init(
        preferencesStore: PreferencesStore = UserDefaultsPreferencesStore(),
        seedSupplier: @escaping () -> UInt64 = TrayberthViewModel.defaultSeedSupplier()
    ) {
        self.preferencesStore = preferencesStore
        self.seedSupplier = seedSupplier
        let saved = preferencesStore.load()
        self.inputText = String(saved.lastAvailableCount)
        self.availableCount = saved.lastAvailableCount
        self.validationError = nil
        self.stallBorders = saved.stallBorders
        self.themeMode = saved.themeMode
        self.cluster = OrganicGelEngine.generate(
            availableCount: saved.lastAvailableCount,
            seed: seedSupplier()
        )
    }

    public func onInputChanged(_ rawInput: String) {
        // Strictly accept ASCII digits 0-9 only
        let digitsOnly = String(rawInput.filter { $0.isASCII && $0 >= "0" && $0 <= "9" }.prefix(Self.maxInputLength))

        if digitsOnly.isEmpty {
            inputText = ""
            availableCount = 0
            validationError = nil
            cluster = OrganicGelEngine.emptyCluster(seed: seedSupplier())
            return
        }

        guard let parsed = Int(digitsOnly),
              (OrganicGelEngine.minAvailableTables...OrganicGelEngine.maxAvailableTables).contains(parsed) else {
            inputText = digitsOnly
            validationError = "Enter a number between 1 and 88 (total tables: 88)."
            return
        }

        let nextCluster = generateDistinctCluster(count: parsed, previous: cluster)
        inputText = digitsOnly
        availableCount = parsed
        validationError = nil
        cluster = nextCluster
        preferencesStore.saveLastAvailableCount(parsed)
    }

    public func onShuffleSpot() {
        guard availableCount > 0 else { return }
        cluster = generateDistinctCluster(count: availableCount, previous: cluster)
    }

    public func onThemeModeSelected(_ mode: ThemeMode) {
        themeMode = mode
        preferencesStore.saveThemeMode(mode)
    }

    public func onSaveStallBorders(top: String, bottom: String, left: String, right: String) {
        let sanitized = StallBorders(
            top: TrayberthPreferences.sanitizeStallName(top, fallback: StallBorders.defaultTop),
            bottom: TrayberthPreferences.sanitizeStallName(bottom, fallback: StallBorders.defaultBottom),
            left: TrayberthPreferences.sanitizeStallName(left, fallback: StallBorders.defaultLeft),
            right: TrayberthPreferences.sanitizeStallName(right, fallback: StallBorders.defaultRight)
        )
        stallBorders = sanitized
        preferencesStore.saveStallBorders(sanitized)
    }

    public func onResetStallBorders() {
        let defaults = StallBorders()
        stallBorders = defaults
        preferencesStore.saveStallBorders(defaults)
    }

    private func generateDistinctCluster(count: Int, previous: GelCluster) -> GelCluster {
        var candidate = OrganicGelEngine.generate(availableCount: count, seed: seedSupplier())
        if count == OrganicGelEngine.totalTables { return candidate }
        var attempts = 0
        while candidate.availableCells == previous.availableCells && attempts < 5 {
            candidate = OrganicGelEngine.generate(availableCount: count, seed: seedSupplier())
            attempts += 1
        }
        return candidate
    }

    public static func defaultSeedSupplier() -> () -> UInt64 {
        var counter = UInt64(Date().timeIntervalSince1970 * 1_000_000)
        return {
            counter &+= 0x9E37_79B9_7F4A_7C15
            return counter
        }
    }
}
