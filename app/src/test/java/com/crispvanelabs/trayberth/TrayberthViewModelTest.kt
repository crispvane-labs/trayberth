package com.crispvanelabs.trayberth

import com.crispvanelabs.trayberth.data.InMemoryPreferencesStore
import com.crispvanelabs.trayberth.data.ThemeMode
import com.crispvanelabs.trayberth.data.TrayberthPreferences
import com.crispvanelabs.trayberth.domain.StallBorders
import com.crispvanelabs.trayberth.ui.TrayberthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TrayberthViewModelTest {

    private fun createDeterministicViewModel(
        store: InMemoryPreferencesStore = InMemoryPreferencesStore()
    ): TrayberthViewModel {
        var seed = 100L
        return TrayberthViewModel(
            preferencesStore = store,
            seedSupplier = {
                seed += 7919L
                seed
            },
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @Test
    fun initialStateUsesTrademarkFreeDefaultsAndValid22TableCluster() {
        val vm = createDeterministicViewModel()
        val state = vm.uiState.value

        assertEquals("22", state.inputText)
        assertEquals(22, state.availableCount)
        assertEquals(22, state.cluster.availableCells.size)
        assertNull(state.validationError)
        assertEquals(ThemeMode.SYSTEM, state.themeMode)
        assertEquals(StallBorders.DEFAULT_TOP, state.stallBorders.top)
        assertEquals(StallBorders.DEFAULT_BOTTOM, state.stallBorders.bottom)
        assertEquals(StallBorders.DEFAULT_LEFT, state.stallBorders.left)
        assertEquals(StallBorders.DEFAULT_RIGHT, state.stallBorders.right)
    }

    @Test
    fun validInputsUpdateAvailableCountAndClearValidationError() {
        val vm = createDeterministicViewModel()

        vm.onInputChanged("1")
        assertEquals(1, vm.uiState.value.availableCount)
        assertEquals(1, vm.uiState.value.cluster.availableCells.size)
        assertNull(vm.uiState.value.validationError)

        vm.onInputChanged("88")
        assertEquals(88, vm.uiState.value.availableCount)
        assertEquals(88, vm.uiState.value.cluster.availableCells.size)
        assertNull(vm.uiState.value.validationError)
    }

    @Test
    fun emptyInputClearsGreenAreaTo100PercentUnavailableRed() {
        val vm = createDeterministicViewModel()
        vm.onInputChanged("")

        assertEquals("", vm.uiState.value.inputText)
        assertEquals(0, vm.uiState.value.availableCount)
        assertEquals(0, vm.uiState.value.availabilityPercent)
        assertEquals(88, vm.uiState.value.cluster.unavailableCount)
        assertEquals(emptySet<Any>(), vm.uiState.value.cluster.availableCells)
        assertNull(vm.uiState.value.validationError)
    }

    @Test
    fun nonDigitsAreStrippedAndOutOfRangeValuesShowValidationError() {
        val vm = createDeterministicViewModel()
        vm.onInputChanged("30")
        val lastValidCells = vm.uiState.value.cluster.availableCells

        // Non-digit characters are stripped; "abc" becomes "" (0 tables, 100% red)
        vm.onInputChanged("abc")
        assertEquals("", vm.uiState.value.inputText)
        assertEquals(0, vm.uiState.value.availableCount)

        // Restore valid state then test numeric out-of-range values
        vm.onInputChanged("30")
        val validCells = vm.uiState.value.cluster.availableCells
        for (bad in listOf("0", "89")) {
            vm.onInputChanged(bad)
            assertNotNull("Expected error for input '$bad'", vm.uiState.value.validationError)
            assertEquals("Expected preserved count for input '$bad'", 30, vm.uiState.value.availableCount)
            assertEquals("Expected preserved cluster for input '$bad'", validCells, vm.uiState.value.cluster.availableCells)
        }
        assertNotEquals(emptySet<Any>(), lastValidCells)
    }

    @Test
    fun shuffleSpotPreservesCountAndRandomizesClusterShape() {
        val vm = createDeterministicViewModel()
        vm.onInputChanged("18")
        val before = vm.uiState.value.cluster.availableCells

        vm.onShuffleSpot()
        val after = vm.uiState.value.cluster.availableCells

        assertEquals(18, vm.uiState.value.availableCount)
        assertEquals(18, after.size)
        assertNotEquals(before, after)
    }

    @Test
    fun availabilityPercentStaysAccurate() {
        val vm = createDeterministicViewModel()
        vm.onInputChanged("44")
        assertEquals(50, vm.uiState.value.availabilityPercent)

        vm.onInputChanged("88")
        assertEquals(100, vm.uiState.value.availabilityPercent)
    }

    @Test
    fun settingsPersistThemeCustomStallsAndLastCountAcrossRestarts() {
        val sharedStore = InMemoryPreferencesStore()
        val vm1 = createDeterministicViewModel(store = sharedStore)

        vm1.onThemeModeSelected(ThemeMode.DARK)
        vm1.onSaveStallBorders(
            top = "  Ramen House \n",
            bottom = "",
            left = "Sushi Express",
            right = "A Very Long Stall Name Exceeding Twenty Eight Characters"
        )
        vm1.onInputChanged("55")

        // Simulate app restart with a fresh ViewModel reading the same store
        val vm2 = createDeterministicViewModel(store = sharedStore)
        val restored = vm2.uiState.value

        assertEquals(ThemeMode.DARK, restored.themeMode)
        assertEquals("Ramen House", restored.stallBorders.top)
        assertEquals(StallBorders.DEFAULT_BOTTOM, restored.stallBorders.bottom)
        assertEquals("Sushi Express", restored.stallBorders.left)
        assertEquals(
            TrayberthPreferences.MAX_STALL_NAME_LENGTH,
            restored.stallBorders.right.length
        )
        assertEquals(55, restored.availableCount)
        assertEquals("55", restored.inputText)

        vm2.onResetStallBorders()
        assertEquals(StallBorders(), vm2.uiState.value.stallBorders)
    }
}
