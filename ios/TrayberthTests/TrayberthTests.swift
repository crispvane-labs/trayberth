import XCTest
@testable import TrayberthCore

final class OrganicGelEngineTests: XCTestCase {

    func testTotalGridEquals88Tables() {
        XCTAssertEqual(OrganicGelEngine.totalTables, 88)
        XCTAssertEqual(OrganicGelEngine.gridColumns * OrganicGelEngine.gridRows, 88)
    }

    func testZeroProducesEmptyGreenClusterAnd88Unavailable() {
        let cluster = OrganicGelEngine.generate(availableCount: 0, seed: 1)
        XCTAssertEqual(cluster.availableCount, 0)
        XCTAssertTrue(cluster.availableCells.isEmpty)
        XCTAssertEqual(cluster.unavailableCount, 88)
        XCTAssertEqual(cluster.zoneCount, 0)
    }

    func testEveryValidCountFrom1To88ProducesExactInBoundsCells() {
        for n in 1...88 {
            let cluster = OrganicGelEngine.generate(availableCount: n, seed: UInt64(1000 + n))
            XCTAssertEqual(cluster.availableCount, n)
            XCTAssertEqual(cluster.availableCells.count, n)
            XCTAssertEqual(cluster.availableCount + cluster.unavailableCount, 88)
            XCTAssertEqual(
                OrganicGelEngine.countConnectedComponents(cluster.availableCells),
                cluster.zoneCount
            )
            XCTAssertGreaterThanOrEqual(cluster.zoneCount, 1)

            for cell in cluster.availableCells {
                XCTAssertTrue((0..<OrganicGelEngine.gridRows).contains(cell.row))
                XCTAssertTrue((0..<OrganicGelEngine.gridColumns).contains(cell.col))
            }
        }
    }

    func testMultipleRandomZonesGeneratedAcrossSeeds() {
        var sawMultiZone = false
        for seed in 1...25 {
            let cluster = OrganicGelEngine.generate(availableCount: 24, seed: UInt64(seed * 31))
            XCTAssertEqual(cluster.availableCells.count, 24)
            if cluster.zoneCount >= 2 {
                sawMultiZone = true
                break
            }
        }
        XCTAssertTrue(sawMultiZone, "Expected multiple disconnected green zones across random generations")
    }

    func testFull88Covers100PercentOfSquare() {
        let cluster = OrganicGelEngine.generate(availableCount: 88, seed: 42)
        XCTAssertEqual(cluster.availableCells.count, 88)
        XCTAssertEqual(cluster.unavailableCount, 0)
        XCTAssertEqual(cluster.zoneCount, 1)
    }
}

@MainActor
final class TrayberthViewModelTests: XCTestCase {

    private func makeViewModel(store: InMemoryPreferencesStore = InMemoryPreferencesStore()) -> TrayberthViewModel {
        var seed: UInt64 = 100
        return TrayberthViewModel(
            preferencesStore: store,
            seedSupplier: {
                seed &+= 7919
                return seed
            }
        )
    }

    func testInitialStateUsesTrademarkFreeDefaultsAnd22Tables() {
        let vm = makeViewModel()
        XCTAssertEqual(vm.inputText, "22")
        XCTAssertEqual(vm.availableCount, 22)
        XCTAssertEqual(vm.cluster.availableCells.count, 22)
        XCTAssertNil(vm.validationError)
        XCTAssertEqual(vm.stallBorders.top, "Burger Bar")
        XCTAssertEqual(vm.stallBorders.bottom, "Fried Chicken")
        XCTAssertEqual(vm.stallBorders.left, "Chinese Food")
        XCTAssertEqual(vm.stallBorders.right, "Sandwich Shop")
    }

    func testEmptyInputClearsGreenAreaTo100PercentRed() {
        let vm = makeViewModel()
        vm.onInputChanged("")
        XCTAssertEqual(vm.inputText, "")
        XCTAssertEqual(vm.availableCount, 0)
        XCTAssertEqual(vm.availabilityPercent, 0)
        XCTAssertEqual(vm.cluster.unavailableCount, 88)
        XCTAssertTrue(vm.cluster.availableCells.isEmpty)
        XCTAssertNil(vm.validationError)
    }

    func testAsciiOnlyDigitsRejectUnicodeAndNonDigits() {
        let vm = makeViewModel()
        vm.onInputChanged("١٢")
        XCTAssertEqual(vm.inputText, "")
        XCTAssertEqual(vm.availableCount, 0)

        vm.onInputChanged("abc")
        XCTAssertEqual(vm.inputText, "")
        XCTAssertEqual(vm.availableCount, 0)
    }

    func testOutOfRangeValuesShowErrorAndPreserveLastValidCluster() {
        let vm = makeViewModel()
        vm.onInputChanged("30")
        let validCells = vm.cluster.availableCells

        for bad in ["0", "89"] {
            vm.onInputChanged(bad)
            XCTAssertNotNil(vm.validationError)
            XCTAssertEqual(vm.availableCount, 30)
            XCTAssertEqual(vm.cluster.availableCells, validCells)
        }
    }

    func testRoundingAndShuffleSpot() {
        let vm = makeViewModel()
        vm.onInputChanged("87")
        XCTAssertEqual(vm.availabilityPercent, 99)

        vm.onInputChanged("88")
        XCTAssertEqual(vm.availabilityPercent, 100)

        vm.onInputChanged("18")
        let before = vm.cluster.availableCells
        vm.onShuffleSpot()
        XCTAssertEqual(vm.availableCount, 18)
        XCTAssertEqual(vm.cluster.availableCells.count, 18)
        XCTAssertNotEqual(before, vm.cluster.availableCells)
    }

    func testSettingsPersistThemeCustomStallsAndCountAcrossRestarts() {
        let sharedStore = InMemoryPreferencesStore()
        let vm1 = makeViewModel(store: sharedStore)

        vm1.onThemeModeSelected(.dark)
        vm1.onSaveStallBorders(
            top: "  Ramen House \n",
            bottom: "",
            left: "Cafe\u{202E}Reversed",
            right: String(repeating: "🍜", count: 35)
        )
        vm1.onInputChanged("55")

        // Simulate cold restart reading from the same store
        let vm2 = makeViewModel(store: sharedStore)
        XCTAssertEqual(vm2.themeMode, .dark)
        XCTAssertEqual(vm2.stallBorders.top, "Ramen House")
        XCTAssertEqual(vm2.stallBorders.bottom, StallBorders.defaultBottom)
        XCTAssertEqual(vm2.stallBorders.left, "CafeReversed")
        XCTAssertEqual(vm2.stallBorders.right.unicodeScalars.count, 28)
        XCTAssertEqual(vm2.availableCount, 55)
        XCTAssertEqual(vm2.inputText, "55")

        vm2.onResetStallBorders()
        XCTAssertEqual(vm2.stallBorders, StallBorders())
    }

    func testHelpCatalogHasSixAlphabeticalTopicsWithoutSearchOperators() {
        let titles = HelpCatalog.topics.map(\.title)
        XCTAssertEqual(titles.count, 6)
        XCTAssertEqual(titles, titles.sorted { $0.localizedCaseInsensitiveCompare($1) == .orderedAscending })
        XCTAssertFalse(titles.contains("Insert Search Operator"))
        XCTAssertFalse(titles.contains("Search Operator & Command Reference"))
    }
}
