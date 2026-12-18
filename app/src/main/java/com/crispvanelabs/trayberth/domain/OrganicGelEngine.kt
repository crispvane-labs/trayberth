package com.crispvanelabs.trayberth.domain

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
    val centroidY: Float
) {
    val unavailableCount: Int
        get() = OrganicGelEngine.TOTAL_TABLES - availableCount
}

/**
 * Generates an exact N-of-88 contiguous organic table cluster on an 8x11 logical grid
 * mapped to 100% of the 2D food court square.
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

    fun generate(availableCount: Int, seed: Long = System.nanoTime()): GelCluster {
        require(availableCount in MIN_AVAILABLE_TABLES..MAX_AVAILABLE_TABLES) {
            "availableCount must be between $MIN_AVAILABLE_TABLES and $MAX_AVAILABLE_TABLES, got $availableCount"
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
                centroidY = 0.5f
            )
        }

        val rng = Random(seed)
        val start = GridCell(
            row = rng.nextInt(GRID_ROWS),
            col = rng.nextInt(GRID_COLUMNS)
        )

        val selected = LinkedHashSet<GridCell>(availableCount)
        val frontier = LinkedHashSet<GridCell>()
        selected.add(start)
        addUnselectedNeighbors(start, selected, frontier)

        while (selected.size < availableCount && frontier.isNotEmpty()) {
            val candidates = frontier.toList()
            val weights = IntArray(candidates.size)
            var totalWeight = 0
            for (i in candidates.indices) {
                val neighborCount = countSelectedNeighbors(candidates[i], selected)
                // Quadratic neighbor bonus encourages natural, cohesive liquid-gel blobs
                // while retaining organic random variation on every generation.
                val w = (neighborCount * neighborCount * 2) + 1
                weights[i] = w
                totalWeight += w
            }

            var pick = rng.nextInt(totalWeight)
            var chosen = candidates.last()
            for (i in candidates.indices) {
                pick -= weights[i]
                if (pick < 0) {
                    chosen = candidates[i]
                    break
                }
            }

            frontier.remove(chosen)
            selected.add(chosen)
            addUnselectedNeighbors(chosen, selected, frontier)
        }

        val cx = selected.map { (it.col + 0.5f) / GRID_COLUMNS }.average().toFloat()
        val cy = selected.map { (it.row + 0.5f) / GRID_ROWS }.average().toFloat()

        return GelCluster(
            availableCount = selected.size,
            availableCells = selected,
            seed = seed,
            centroidX = cx,
            centroidY = cy
        )
    }

    fun isContiguous(cells: Set<GridCell>): Boolean {
        if (cells.isEmpty()) return false
        val visited = HashSet<GridCell>(cells.size)
        val queue = ArrayDeque<GridCell>()
        val first = cells.first()
        visited.add(first)
        queue.add(first)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for ((dr, dc) in directions) {
                val neighbor = GridCell(current.row + dr, current.col + dc)
                if (neighbor in cells && visited.add(neighbor)) {
                    queue.add(neighbor)
                }
            }
        }
        return visited.size == cells.size
    }

    /**
     * Computes a human- and TalkBack-friendly summary of which border stall(s)
     * the available green gel cluster is closest to, based on its normalized centroid.
     */
    fun describeNearestStalls(cluster: GelCluster, stallBorders: StallBorders): String {
        if (cluster.availableCount >= TOTAL_TABLES) {
            return "All areas open (100% of food court)"
        }

        val vertical = when {
            cluster.centroidY < 0.36f -> stallBorders.top
            cluster.centroidY > 0.64f -> stallBorders.bottom
            else -> null
        }
        val horizontal = when {
            cluster.centroidX < 0.36f -> stallBorders.left
            cluster.centroidX > 0.64f -> stallBorders.right
            else -> null
        }

        return when {
            vertical != null && horizontal != null -> "$vertical & $horizontal"
            vertical != null -> vertical
            horizontal != null -> horizontal
            else -> "Center of food court"
        }
    }

    private fun addUnselectedNeighbors(
        cell: GridCell,
        selected: Set<GridCell>,
        frontier: MutableSet<GridCell>
    ) {
        for ((dr, dc) in directions) {
            val nr = cell.row + dr
            val nc = cell.col + dc
            if (nr in 0 until GRID_ROWS && nc in 0 until GRID_COLUMNS) {
                val neighbor = GridCell(nr, nc)
                if (neighbor !in selected) {
                    frontier.add(neighbor)
                }
            }
        }
    }

    private fun countSelectedNeighbors(cell: GridCell, selected: Set<GridCell>): Int {
        var count = 0
        for ((dr, dc) in directions) {
            val neighbor = GridCell(cell.row + dr, cell.col + dc)
            if (neighbor in selected) {
                count++
            }
        }
        return count
    }
}
