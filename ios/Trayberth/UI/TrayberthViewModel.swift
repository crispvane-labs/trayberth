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

    private let seedSupplier: () -> UInt64

    public var availabilityPercent: Int {
        if availableCount <= 0 { return 0 }
        if availableCount >= OrganicGelEngine.totalTables { return 100 }
        let rounded = Int((Double(availableCount) * 100.0 / Double(OrganicGelEngine.totalTables)).rounded())
        return min(99, max(1, rounded))
    }

    public init(seedSupplier: @escaping () -> UInt64 = TrayberthViewModel.defaultSeedSupplier()) {
        self.seedSupplier = seedSupplier
        self.inputText = String(Self.defaultAvailableTables)
        self.availableCount = Self.defaultAvailableTables
        self.validationError = nil
        self.stallBorders = StallBorders()
        self.cluster = OrganicGelEngine.generate(
            availableCount: Self.defaultAvailableTables,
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
    }

    public func onShuffleSpot() {
        guard availableCount > 0 else { return }
        cluster = generateDistinctCluster(count: availableCount, previous: cluster)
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
