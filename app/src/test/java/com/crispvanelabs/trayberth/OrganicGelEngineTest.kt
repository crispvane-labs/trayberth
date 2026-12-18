package com.crispvanelabs.trayberth

import com.crispvanelabs.trayberth.domain.GelCluster
import com.crispvanelabs.trayberth.domain.GridCell
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.domain.StallBorders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrganicGelEngineTest {

    @Test
    fun totalGridEquals88Tables() {
        assertEquals(88, OrganicGelEngine.TOTAL_TABLES)
        assertEquals(88, OrganicGelEngine.GRID_COLUMNS * OrganicGelEngine.GRID_ROWS)
    }

    @Test
    fun everyValidCountFrom1To88ProducesExactContiguousInBoundsCluster() {
        for (n in 1..88) {
            val cluster = OrganicGelEngine.generate(availableCount = n, seed = 1000L + n)
            assertEquals("Expected exact availableCount for n=$n", n, cluster.availableCount)
            assertEquals("Expected exact cell count for n=$n", n, cluster.availableCells.size)
            assertEquals("Expected sum == 88 for n=$n", 88, cluster.availableCount + cluster.unavailableCount)
            assertTrue("Expected contiguous cluster for n=$n", OrganicGelEngine.isContiguous(cluster.availableCells))
            assertTrue("Expected centroidX in [0,1]", cluster.centroidX in 0f..1f)
            assertTrue("Expected centroidY in [0,1]", cluster.centroidY in 0f..1f)

            for (cell in cluster.availableCells) {
                assertTrue("Row out of bounds", cell.row in 0 until OrganicGelEngine.GRID_ROWS)
                assertTrue("Col out of bounds", cell.col in 0 until OrganicGelEngine.GRID_COLUMNS)
            }
        }
    }

    @Test
    fun full88TablesCovers100PercentOfSquare() {
        val cluster = OrganicGelEngine.generate(availableCount = 88, seed = 42L)
        assertEquals(88, cluster.availableCells.size)
        assertEquals(0, cluster.unavailableCount)
        assertEquals(0.5f, cluster.centroidX, 0.001f)
        assertEquals(0.5f, cluster.centroidY, 0.001f)
    }

    @Test
    fun sameSeedIsDeterministicAndDifferentSeedsRandomizeLocation() {
        val first = OrganicGelEngine.generate(availableCount = 15, seed = 777L)
        val repeat = OrganicGelEngine.generate(availableCount = 15, seed = 777L)
        val other = OrganicGelEngine.generate(availableCount = 15, seed = 99999L)

        assertEquals(first.availableCells, repeat.availableCells)
        assertNotEquals(first.availableCells, other.availableCells)
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroAvailableTablesThrows() {
        OrganicGelEngine.generate(availableCount = 0, seed = 1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun moreThan88AvailableTablesThrows() {
        OrganicGelEngine.generate(availableCount = 89, seed = 1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeAvailableTablesThrows() {
        OrganicGelEngine.generate(availableCount = -3, seed = 1L)
    }

    @Test
    fun describeNearestStallsCoversAllEdgesCornersCenterAndFullCourt() {
        val borders = StallBorders(
            top = "Burger Bar",
            bottom = "Fried Chicken",
            left = "Chinese Food",
            right = "Sandwich Shop"
        )
        val dummyCells = setOf(GridCell(0, 0))

        assertEquals(
            "Burger Bar & Chinese Food",
            OrganicGelEngine.describeNearestStalls(
                GelCluster(10, dummyCells, 1L, centroidX = 0.2f, centroidY = 0.2f),
                borders
            )
        )
        assertEquals(
            "Fried Chicken & Sandwich Shop",
            OrganicGelEngine.describeNearestStalls(
                GelCluster(10, dummyCells, 1L, centroidX = 0.8f, centroidY = 0.8f),
                borders
            )
        )
        assertEquals(
            "Burger Bar",
            OrganicGelEngine.describeNearestStalls(
                GelCluster(10, dummyCells, 1L, centroidX = 0.5f, centroidY = 0.15f),
                borders
            )
        )
        assertEquals(
            "Center of food court",
            OrganicGelEngine.describeNearestStalls(
                GelCluster(10, dummyCells, 1L, centroidX = 0.5f, centroidY = 0.5f),
                borders
            )
        )
        assertEquals(
            "All areas open (100% of food court)",
            OrganicGelEngine.describeNearestStalls(
                OrganicGelEngine.generate(88, seed = 5L),
                borders
            )
        )
    }
}
