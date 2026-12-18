package com.crispvanelabs.trayberth.domain

import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

data class GridCell(val row: Int, val col: Int)

data class StallBorders(
    val top: String = DEFAULT_TOP,
    val bottom: String = DEFAULT_BOTTOM,
    val left: String = DEFAULT_LEFT,
    val right: String = DEFAULT_RIGHT
) {
    companion object {
        const val DEFAULT_TOP = "Burger Bar"
        const val DEFAULT_BOTTOM = "Fried Chicken"
        const val DEFAULT_LEFT = "Chinese Food"
        const val DEFAULT_RIGHT = "Sandwich Shop"
    }
}

data class GelCluster(
    val availableCount: Int,
    val availableCells: Set<GridCell>,
    val seed: Long,
    val centroidX: Float,
    val centroidY: Float,
    val zoneCount: Int = if (availableCount == 0) 0 else 1
) {
    val unavailableCount: Int
        get() = OrganicGelEngine.TOTAL_TABLES - availableCount
}

/**
 * Generates an exact N-of-88 set of one or more random organic green gel zones
 * distributed across different parts of the 8x11 logical table grid (100% of square).
 * Supports N = 0 (empty input -> 0 green cells, 100% red with diagonal lines).
 */
object OrganicGelEngine {
    const val GRID_COLUMNS = 8
    const val GRID_ROWS = 11
    const val TOTAL_TABLES = GRID_COLUMNS * GRID_ROWS // 88
    const val MIN_AVAILABLE_TABLES = 1
    const val MAX_AVAILABLE_TABLES = TOTAL_TABLES

    private val directions = arrayOf(
        -1 to 0,
        1 to 0,
        0 to -1,
        0 to 1
    )

    fun emptyCluster(seed: Long = 0L): GelCluster = GelCluster(
        availableCount = 0,
        availableCells = emptySet(),
        seed = seed,
        centroidX = 0.5f,
        centroidY = 0.5f,
        zoneCount = 0
    )

    fun generate(availableCount: Int, seed: Long = System.nanoTime()): GelCluster {
        require(availableCount in 0..MAX_AVAILABLE_TABLES) {
            "availableCount must be between 0 and $MAX_AVAILABLE_TABLES, got $availableCount"
        }

        if (availableCount == 0) {
            return emptyCluster(seed = seed)
        }

        if (availableCount == TOTAL_TABLES) {
            val allCells = LinkedHashSet<GridCell>(TOTAL_TABLES)
            for (r in 0 until GRID_ROWS) {
                for (c in 0 until GRID_COLUMNS) {
                    allCells.add(GridCell(r, c))
                }
            }
            return GelCluster(
                availableCount = TOTAL_TABLES,
                availableCells = allCells,
                seed = seed,
                centroidX = 0.5f,
                centroidY = 0.5f,
                zoneCount = 1
            )
        }

        val rng = Random(seed)
        val targetZones = chooseZoneCount(availableCount, rng)
        val zoneBudgets = splitAcrossZones(availableCount, targetZones, rng)
        val seeds = pickWellSpacedSeeds(targetZones, rng)

        val zones = seeds.map { seedCell -> LinkedHashSet<GridCell>().apply { add(seedCell) } }
        val allSelected = LinkedHashSet<GridCell>(availableCount).apply { addAll(seeds) }

        // Grow each zone organically toward its budget, preferring cells that keep zones distinct
        var progressMade = true
        while (allSelected.size < availableCount && progressMade) {
            progressMade = false
            for (zIndex in zones.indices) {
                if (allSelected.size >= availableCount) break
                val zone = zones[zIndex]
                if (zone.size >= zoneBudgets[zIndex]) continue

                val nextCell = pickNextCellForZone(
                    zone = zone,
                    allSelected = allSelected,
                    preferIsolated = true,
                    rng = rng
                ) ?: pickNextCellForZone(
                    zone = zone,
                    allSelected = allSelected,
                    preferIsolated = false,
                    rng = rng
                )

                if (nextCell != null) {
                    zone.add(nextCell)
                    allSelected.add(nextCell)
                    progressMade = true
                }
            }
        }

        // Fill any remaining cells (e.g. very high counts where a zone got boxed in)
        while (allSelected.size < availableCount) {
            val fallback = pickAnyFrontierCell(allSelected, rng) ?: pickAnyUnselectedCell(allSelected, rng)
            allSelected.add(fallback)
        }

        val cx = allSelected.map { (it.col + 0.5f) / GRID_COLUMNS }.average().toFloat()
        val cy = allSelected.map { (it.row + 0.5f) / GRID_ROWS }.average().toFloat()
        val actualZoneCount = countConnectedComponents(allSelected)

        return GelCluster(
            availableCount = allSelected.size,
            availableCells = allSelected,
            seed = seed,
            centroidX = cx,
            centroidY = cy,
            zoneCount = actualZoneCount
        )
    }

    fun countConnectedComponents(cells: Set<GridCell>): Int {
        if (cells.isEmpty()) return 0
        val visited = HashSet<GridCell>(cells.size)
        var components = 0

        for (cell in cells) {
            if (cell in visited) continue
            components++
            val queue = ArrayDeque<GridCell>()
            visited.add(cell)
            queue.add(cell)
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                for ((dr, dc) in directions) {
                    val neighbor = GridCell(current.row + dr, current.col + dc)
                    if (neighbor in cells && visited.add(neighbor)) {
                        queue.add(neighbor)
                    }
                }
            }
        }
        return components
    }

    private fun chooseZoneCount(availableCount: Int, rng: Random): Int {
        if (availableCount <= 1) return 1
        if (availableCount <= 3) return rng.nextInt(1, availableCount + 1)
        if (availableCount >= 76) return rng.nextInt(1, 3) // High fill naturally merges into 1-2 zones

        val maxZones = min(5, availableCount / 2)
        // Weighted random: 1 zone (~20%), 2-5 zones (~80%) so it varies naturally and isn't always 1 block
        return if (rng.nextInt(100) < 20) {
            1
        } else {
            rng.nextInt(2, maxZones + 1)
        }
    }

    private fun splitAcrossZones(total: Int, zoneCount: Int, rng: Random): IntArray {
        val budgets = IntArray(zoneCount) { 1 }
        var remaining = total - zoneCount
        while (remaining > 0) {
            val idx = rng.nextInt(zoneCount)
            budgets[idx]++
            remaining--
        }
        return budgets
    }

    private fun pickWellSpacedSeeds(zoneCount: Int, rng: Random): List<GridCell> {
        val allCells = ArrayList<GridCell>(TOTAL_TABLES)
        for (r in 0 until GRID_ROWS) {
            for (c in 0 until GRID_COLUMNS) {
                allCells.add(GridCell(r, c))
            }
        }
        allCells.shuffle(rng)

        val chosen = ArrayList<GridCell>(zoneCount)
        var minDistance = 4
        while (chosen.size < zoneCount && minDistance >= 1) {
            for (candidate in allCells) {
                if (chosen.size >= zoneCount) break
                if (candidate in chosen) continue
                val farEnough = chosen.all { existing ->
                    abs(existing.row - candidate.row) + abs(existing.col - candidate.col) >= minDistance
                }
                if (farEnough) {
                    chosen.add(candidate)
                }
            }
            minDistance--
        }
        return chosen
    }

    private fun pickNextCellForZone(
        zone: Set<GridCell>,
        allSelected: Set<GridCell>,
        preferIsolated: Boolean,
        rng: Random
    ): GridCell? {
        val frontier = LinkedHashSet<GridCell>()
        for (cell in zone) {
            for ((dr, dc) in directions) {
                val nr = cell.row + dr
                val nc = cell.col + dc
                if (nr in 0 until GRID_ROWS && nc in 0 until GRID_COLUMNS) {
                    val neighbor = GridCell(nr, nc)
                    if (neighbor !in allSelected) {
                        if (!preferIsolated || !touchesOtherZone(neighbor, zone, allSelected)) {
                            frontier.add(neighbor)
                        }
                    }
                }
            }
        }
        if (frontier.isEmpty()) return null

        val candidates = frontier.toList()
        val weights = IntArray(candidates.size)
        var totalWeight = 0
        for (i in candidates.indices) {
            val ownNeighbors = countNeighborsIn(candidates[i], zone)
            val w = (ownNeighbors * ownNeighbors * 2) + 1
            weights[i] = w
            totalWeight += w
        }

        var pick = rng.nextInt(totalWeight)
        for (i in candidates.indices) {
            pick -= weights[i]
            if (pick < 0) return candidates[i]
        }
        return candidates.last()
    }

    private fun touchesOtherZone(
        candidate: GridCell,
        ownZone: Set<GridCell>,
        allSelected: Set<GridCell>
    ): Boolean {
        for ((dr, dc) in directions) {
            val neighbor = GridCell(candidate.row + dr, candidate.col + dc)
            if (neighbor in allSelected && neighbor !in ownZone) {
                return true
            }
        }
        return false
    }

    private fun countNeighborsIn(cell: GridCell, set: Set<GridCell>): Int {
        var count = 0
        for ((dr, dc) in directions) {
            if (GridCell(cell.row + dr, cell.col + dc) in set) count++
        }
        return count
    }

    private fun pickAnyFrontierCell(allSelected: Set<GridCell>, rng: Random): GridCell? {
        val frontier = LinkedHashSet<GridCell>()
        for (cell in allSelected) {
            for ((dr, dc) in directions) {
                val nr = cell.row + dr
                val nc = cell.col + dc
                if (nr in 0 until GRID_ROWS && nc in 0 until GRID_COLUMNS) {
                    val neighbor = GridCell(nr, nc)
                    if (neighbor !in allSelected) frontier.add(neighbor)
                }
            }
        }
        return if (frontier.isEmpty()) null else frontier.elementAt(rng.nextInt(frontier.size))
    }

    private fun pickAnyUnselectedCell(allSelected: Set<GridCell>, rng: Random): GridCell {
        val remaining = ArrayList<GridCell>()
        for (r in 0 until GRID_ROWS) {
            for (c in 0 until GRID_COLUMNS) {
                val cell = GridCell(r, c)
                if (cell !in allSelected) remaining.add(cell)
            }
        }
        return remaining[rng.nextInt(remaining.size)]
    }
}
