package com.crispvanelabs.trayberth

import com.crispvanelabs.trayberth.domain.OrganicGelEngine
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
    fun zeroAvailableTablesProducesEmptyGreenClusterAnd88Unavailable() {
        val cluster = OrganicGelEngine.generate(availableCount = 0, seed = 1L)
        assertEquals(0, cluster.availableCount)
        assertTrue(cluster.availableCells.isEmpty())
        assertEquals(88, cluster.unavailableCount)
        assertEquals(0, cluster.zoneCount)
    }

    @Test
    fun everyValidCountFrom1To88ProducesExactInBoundsCellsAndValidZoneCount() {
        for (n in 1..88) {
            val cluster = OrganicGelEngine.generate(availableCount = n, seed = 1000L + n)
            assertEquals("Expected exact availableCount for n=$n", n, cluster.availableCount)
            assertEquals("Expected exact cell count for n=$n", n, cluster.availableCells.size)
            assertEquals("Expected sum == 88 for n=$n", 88, cluster.availableCount + cluster.unavailableCount)
            assertEquals(
                "Expected zoneCount to match connected components for n=$n",
                OrganicGelEngine.countConnectedComponents(cluster.availableCells),
                cluster.zoneCount
            )
            assertTrue("Expected at least 1 zone for n=$n", cluster.zoneCount >= 1)
            assertTrue("Expected centroidX in [0,1]", cluster.centroidX in 0f..1f)
            assertTrue("Expected centroidY in [0,1]", cluster.centroidY in 0f..1f)

            for (cell in cluster.availableCells) {
                assertTrue("Row out of bounds", cell.row in 0 until OrganicGelEngine.GRID_ROWS)
                assertTrue("Col out of bounds", cell.col in 0 until OrganicGelEngine.GRID_COLUMNS)
            }
        }
    }

    @Test
    fun multipleRandomZonesAreGeneratedAcrossDifferentPartsOfTheSquare() {
        var sawMultiZone = false
        for (seed in 1L..25L) {
            val cluster = OrganicGelEngine.generate(availableCount = 24, seed = seed * 31L)
            assertEquals(24, cluster.availableCells.size)
            if (cluster.zoneCount >= 2) {
                sawMultiZone = true
                break
            }
        }
        assertTrue("Expected multiple disconnected green zones across random generations", sawMultiZone)
    }

    @Test
    fun full88TablesCovers100PercentOfSquare() {
        val cluster = OrganicGelEngine.generate(availableCount = 88, seed = 42L)
        assertEquals(88, cluster.availableCells.size)
        assertEquals(0, cluster.unavailableCount)
        assertEquals(1, cluster.zoneCount)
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
    fun moreThan88AvailableTablesThrows() {
        OrganicGelEngine.generate(availableCount = 89, seed = 1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeAvailableTablesThrows() {
        OrganicGelEngine.generate(availableCount = -3, seed = 1L)
    }
}
