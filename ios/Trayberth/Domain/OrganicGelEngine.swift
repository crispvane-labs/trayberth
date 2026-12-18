import Foundation

public struct GridCell: Hashable, Sendable {
    public let row: Int
    public let col: Int

    public init(row: Int, col: Int) {
        self.row = row
        self.col = col
    }
}

public struct StallBorders: Equatable, Sendable {
    public static let defaultTop = "Burger Bar"
    public static let defaultBottom = "Fried Chicken"
    public static let defaultLeft = "Chinese Food"
    public static let defaultRight = "Sandwich Shop"

    public let top: String
    public let bottom: String
    public let left: String
    public let right: String

    public init(
        top: String = StallBorders.defaultTop,
        bottom: String = StallBorders.defaultBottom,
        left: String = StallBorders.defaultLeft,
        right: String = StallBorders.defaultRight
    ) {
        self.top = top
        self.bottom = bottom
        self.left = left
        self.right = right
    }
}

public struct GelCluster: Equatable, Sendable {
    public let availableCount: Int
    public let availableCells: Set<GridCell>
    public let seed: UInt64
    public let zoneCount: Int

    public var unavailableCount: Int {
        OrganicGelEngine.totalTables - availableCount
    }

    public init(
        availableCount: Int,
        availableCells: Set<GridCell>,
        seed: UInt64,
        zoneCount: Int
    ) {
        self.availableCount = availableCount
        self.availableCells = availableCells
        self.seed = seed
        self.zoneCount = zoneCount
    }
}

/// Deterministic SplitMix64 PRNG so unit tests and seeded generations are 100% reproducible.
public struct SeededGenerator: RandomNumberGenerator, Sendable {
    private var state: UInt64

    public init(seed: UInt64) {
        self.state = seed == 0 ? 0x9E37_79B9_7F4A_7C15 : seed
    }

    public mutating func next() -> UInt64 {
        state &+= 0x9E37_79B9_7F4A_7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58_476D_1CE4_E5B9
        z = (z ^ (z >> 27)) &* 0x94D0_49BB_1331_11EB
        return z ^ (z >> 31)
    }
}

/// Generates an exact N-of-88 set of one or more random organic green gel zones
/// distributed across different parts of the 8x11 logical table grid (100% of square).
public enum OrganicGelEngine {
    public static let gridColumns = 8
    public static let gridRows = 11
    public static let totalTables = gridColumns * gridRows // 88
    public static let minAvailableTables = 1
    public static let maxAvailableTables = totalTables

    private static let directions: [(Int, Int)] = [(-1, 0), (1, 0), (0, -1), (0, 1)]

    public static func emptyCluster(seed: UInt64 = 0) -> GelCluster {
        GelCluster(availableCount: 0, availableCells: [], seed: seed, zoneCount: 0)
    }

    public static func generate(availableCount: Int, seed: UInt64 = UInt64.random(in: 1...UInt64.max)) -> GelCluster {
        precondition((0...maxAvailableTables).contains(availableCount), "availableCount must be 0..88")

        if availableCount == 0 {
            return emptyCluster(seed: seed)
        }

        if availableCount == totalTables {
            var all = Set<GridCell>()
            all.reserveCapacity(totalTables)
            for r in 0..<gridRows {
                for c in 0..<gridColumns {
                    all.insert(GridCell(row: r, col: c))
                }
            }
            return GelCluster(availableCount: totalTables, availableCells: all, seed: seed, zoneCount: 1)
        }

        var rng = SeededGenerator(seed: seed)
        let targetZones = chooseZoneCount(availableCount: availableCount, rng: &rng)
        let budgets = splitAcrossZones(total: availableCount, zoneCount: targetZones, rng: &rng)
        let seeds = pickWellSpacedSeeds(zoneCount: targetZones, rng: &rng)

        var zones: [Set<GridCell>] = seeds.map { [$0] }
        var allSelected = Set<GridCell>(seeds)

        var progressMade = true
        while allSelected.count < availableCount && progressMade {
            progressMade = false
            for idx in zones.indices {
                if allSelected.count >= availableCount { break }
                if zones[idx].count >= budgets[idx] { continue }

                let nextCell = pickNextCellForZone(
                    zone: zones[idx],
                    allSelected: allSelected,
                    preferIsolated: true,
                    rng: &rng
                ) ?? pickNextCellForZone(
                    zone: zones[idx],
                    allSelected: allSelected,
                    preferIsolated: false,
                    rng: &rng
                )

                if let chosen = nextCell {
                    zones[idx].insert(chosen)
                    allSelected.insert(chosen)
                    progressMade = true
                }
            }
        }

        while allSelected.count < availableCount {
            let fallback = pickAnyFrontierCell(allSelected: allSelected, rng: &rng)
                ?? pickAnyUnselectedCell(allSelected: allSelected, rng: &rng)
            allSelected.insert(fallback)
        }

        return GelCluster(
            availableCount: allSelected.count,
            availableCells: allSelected,
            seed: seed,
            zoneCount: countConnectedComponents(allSelected)
        )
    }

    public static func countConnectedComponents(_ cells: Set<GridCell>) -> Int {
        if cells.isEmpty { return 0 }
        var visited = Set<GridCell>()
        var components = 0

        for cell in cells where !visited.contains(cell) {
            components += 1
            var queue: [GridCell] = [cell]
            visited.insert(cell)
            var head = 0
            while head < queue.count {
                let current = queue[head]
                head += 1
                for (dr, dc) in directions {
                    let neighbor = GridCell(row: current.row + dr, col: current.col + dc)
                    if cells.contains(neighbor) && !visited.contains(neighbor) {
                        visited.insert(neighbor)
                        queue.append(neighbor)
                    }
                }
            }
        }
        return components
    }

    private static func chooseZoneCount(availableCount: Int, rng: inout SeededGenerator) -> Int {
        if availableCount <= 1 { return 1 }
        if availableCount <= 3 { return Int.random(in: 1...availableCount, using: &rng) }
        if availableCount >= 76 { return Int.random(in: 1...2, using: &rng) }

        let maxZones = min(5, availableCount / 2)
        if Int.random(in: 0..<100, using: &rng) < 20 {
            return 1
        }
        return Int.random(in: 2...maxZones, using: &rng)
    }

    private static func splitAcrossZones(total: Int, zoneCount: Int, rng: inout SeededGenerator) -> [Int] {
        var budgets = Array(repeating: 1, count: zoneCount)
        var remaining = total - zoneCount
        while remaining > 0 {
            let idx = Int.random(in: 0..<zoneCount, using: &rng)
            budgets[idx] += 1
            remaining -= 1
        }
        return budgets
    }

    private static func pickWellSpacedSeeds(zoneCount: Int, rng: inout SeededGenerator) -> [GridCell] {
        var allCells: [GridCell] = []
        allCells.reserveCapacity(totalTables)
        for r in 0..<gridRows {
            for c in 0..<gridColumns {
                allCells.append(GridCell(row: r, col: c))
            }
        }
        allCells.shuffle(using: &rng)

        var chosen: [GridCell] = []
        var minDist = 4
        while chosen.count < zoneCount && minDist >= 1 {
            for candidate in allCells {
                if chosen.count >= zoneCount { break }
                if chosen.contains(candidate) { continue }
                let farEnough = chosen.allSatisfy { existing in
                    abs(existing.row - candidate.row) + abs(existing.col - candidate.col) >= minDist
                }
                if farEnough {
                    chosen.append(candidate)
                }
            }
            minDist -= 1
        }
        return chosen
    }

    private static func pickNextCellForZone(
        zone: Set<GridCell>,
        allSelected: Set<GridCell>,
        preferIsolated: Bool,
        rng: inout SeededGenerator
    ) -> GridCell? {
        var frontier = Set<GridCell>()
        for cell in zone {
            for (dr, dc) in directions {
                let nr = cell.row + dr
                let nc = cell.col + dc
                guard nr >= 0, nr < gridRows, nc >= 0, nc < gridColumns else { continue }
                let neighbor = GridCell(row: nr, col: nc)
                guard !allSelected.contains(neighbor) else { continue }
                if !preferIsolated || !touchesOtherZone(candidate: neighbor, ownZone: zone, allSelected: allSelected) {
                    frontier.insert(neighbor)
                }
            }
        }
        guard !frontier.isEmpty else { return nil }

        let candidates = frontier.sorted { ($0.row, $0.col) < ($1.row, $1.col) }
        var weights: [Int] = []
        weights.reserveCapacity(candidates.count)
        var totalWeight = 0
        for candidate in candidates {
            let ownNeighbors = countNeighbors(of: candidate, in: zone)
            let w = (ownNeighbors * ownNeighbors * 2) + 1
            weights.append(w)
            totalWeight += w
        }

        var pick = Int.random(in: 0..<totalWeight, using: &rng)
        for (i, candidate) in candidates.enumerated() {
            pick -= weights[i]
            if pick < 0 { return candidate }
        }
        return candidates.last
    }

    private static func touchesOtherZone(
        candidate: GridCell,
        ownZone: Set<GridCell>,
        allSelected: Set<GridCell>
    ) -> Bool {
        for (dr, dc) in directions {
            let neighbor = GridCell(row: candidate.row + dr, col: candidate.col + dc)
            if allSelected.contains(neighbor) && !ownZone.contains(neighbor) {
                return true
            }
        }
        return false
    }

    private static func countNeighbors(of cell: GridCell, in set: Set<GridCell>) -> Int {
        var count = 0
        for (dr, dc) in directions {
            if set.contains(GridCell(row: cell.row + dr, col: cell.col + dc)) {
                count += 1
            }
        }
        return count
    }

    private static func pickAnyFrontierCell(allSelected: Set<GridCell>, rng: inout SeededGenerator) -> GridCell? {
        var frontier = Set<GridCell>()
        for cell in allSelected {
            for (dr, dc) in directions {
                let nr = cell.row + dr
                let nc = cell.col + dc
                guard nr >= 0, nr < gridRows, nc >= 0, nc < gridColumns else { continue }
                let neighbor = GridCell(row: nr, col: nc)
                if !allSelected.contains(neighbor) {
                    frontier.insert(neighbor)
                }
            }
        }
        guard !frontier.isEmpty else { return nil }
        let sorted = frontier.sorted { ($0.row, $0.col) < ($1.row, $1.col) }
        return sorted[Int.random(in: 0..<sorted.count, using: &rng)]
    }

    private static func pickAnyUnselectedCell(allSelected: Set<GridCell>, rng: inout SeededGenerator) -> GridCell {
        var remaining: [GridCell] = []
        for r in 0..<gridRows {
            for c in 0..<gridColumns {
                let cell = GridCell(row: r, col: c)
                if !allSelected.contains(cell) {
                    remaining.append(cell)
                }
            }
        }
        return remaining[Int.random(in: 0..<remaining.count, using: &rng)]
    }
}
