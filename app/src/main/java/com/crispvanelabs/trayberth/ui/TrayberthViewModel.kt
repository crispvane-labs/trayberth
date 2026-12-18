package com.crispvanelabs.trayberth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.crispvanelabs.trayberth.data.InMemoryPreferencesStore
import com.crispvanelabs.trayberth.data.PreferencesStore
import com.crispvanelabs.trayberth.data.ThemeMode
import com.crispvanelabs.trayberth.data.TrayberthPreferences
import com.crispvanelabs.trayberth.domain.GelCluster
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.domain.StallBorders
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class TrayberthUiState(
    val inputText: String = DEFAULT_AVAILABLE_TABLES.toString(),
    val availableCount: Int = DEFAULT_AVAILABLE_TABLES,
    val validationError: String? = null,
    val cluster: GelCluster = OrganicGelEngine.generate(DEFAULT_AVAILABLE_TABLES, seed = 8801L),
    val stallBorders: StallBorders = StallBorders(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val availabilityPercent: Int
        get() = if (availableCount == 0) {
            0
        } else {
            ((availableCount * 100f) / OrganicGelEngine.TOTAL_TABLES).toInt().coerceIn(1, 100)
        }

    companion object {
        const val DEFAULT_AVAILABLE_TABLES = 22
    }
}

class TrayberthViewModel(
    private val preferencesStore: PreferencesStore = InMemoryPreferencesStore(),
    private val seedSupplier: () -> Long = defaultSeedSupplier(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TrayberthUiState(
            cluster = OrganicGelEngine.generate(
                availableCount = TrayberthUiState.DEFAULT_AVAILABLE_TABLES,
                seed = seedSupplier()
            )
        )
    )
    val uiState: StateFlow<TrayberthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(ioDispatcher) {
            val saved = preferencesStore.preferencesFlow.first()
            applyLoadedPreferences(saved)
        }
    }

    private fun applyLoadedPreferences(prefs: TrayberthPreferences) {
        val count = prefs.lastAvailableCount.coerceIn(
            OrganicGelEngine.MIN_AVAILABLE_TABLES,
            OrganicGelEngine.MAX_AVAILABLE_TABLES
        )
        _uiState.update { current ->
            val updatedCluster = if (count != current.availableCount) {
                OrganicGelEngine.generate(count, seed = seedSupplier())
            } else {
                current.cluster
            }
            current.copy(
                inputText = count.toString(),
                availableCount = count,
                validationError = null,
                cluster = updatedCluster,
                stallBorders = prefs.stallBorders,
                themeMode = prefs.themeMode
            )
        }
    }

    fun onInputChanged(rawInput: String) {
        // Strictly accept digits only; strip any non-numeric characters immediately
        val digitsOnly = rawInput.filter { it.isDigit() }.take(MAX_INPUT_LENGTH)

        if (digitsOnly.isEmpty()) {
            _uiState.update {
                it.copy(
                    inputText = "",
                    availableCount = 0,
                    validationError = null,
                    cluster = OrganicGelEngine.emptyCluster(seed = seedSupplier())
                )
            }
            return
        }

        val parsed = digitsOnly.toIntOrNull()
        if (parsed == null || parsed !in OrganicGelEngine.MIN_AVAILABLE_TABLES..OrganicGelEngine.MAX_AVAILABLE_TABLES) {
            _uiState.update {
                it.copy(
                    inputText = digitsOnly,
                    validationError = "Enter a number between 1 and 88 (total tables: 88)."
                )
            }
            return
        }

        val nextCluster = generateDistinctCluster(
            count = parsed,
            previous = _uiState.value.cluster
        )
        _uiState.update {
            it.copy(
                inputText = digitsOnly,
                availableCount = parsed,
                validationError = null,
                cluster = nextCluster
            )
        }
        viewModelScope.launch(ioDispatcher) {
            preferencesStore.setLastAvailableCount(parsed)
        }
    }

    fun onShuffleSpot() {
        val current = _uiState.value
        if (current.availableCount <= 0) return
        val nextCluster = generateDistinctCluster(
            count = current.availableCount,
            previous = current.cluster
        )
        _uiState.update {
            it.copy(cluster = nextCluster)
        }
    }

    fun onThemeModeSelected(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch(ioDispatcher) {
            preferencesStore.setThemeMode(mode)
        }
    }

    fun onSaveStallBorders(top: String, bottom: String, left: String, right: String) {
        val sanitized = StallBorders(
            top = TrayberthPreferences.sanitizeStallName(top, StallBorders.DEFAULT_TOP),
            bottom = TrayberthPreferences.sanitizeStallName(bottom, StallBorders.DEFAULT_BOTTOM),
            left = TrayberthPreferences.sanitizeStallName(left, StallBorders.DEFAULT_LEFT),
            right = TrayberthPreferences.sanitizeStallName(right, StallBorders.DEFAULT_RIGHT)
        )
        _uiState.update { it.copy(stallBorders = sanitized) }
        viewModelScope.launch(ioDispatcher) {
            preferencesStore.setStallBorders(sanitized)
        }
    }

    fun onResetStallBorders() {
        val defaults = StallBorders()
        _uiState.update { it.copy(stallBorders = defaults) }
        viewModelScope.launch(ioDispatcher) {
            preferencesStore.setStallBorders(defaults)
        }
    }

    private fun generateDistinctCluster(count: Int, previous: GelCluster): GelCluster {
        var candidate = OrganicGelEngine.generate(count, seed = seedSupplier())
        if (count == OrganicGelEngine.TOTAL_TABLES) {
            return candidate
        }
        var attempts = 0
        while (candidate.availableCells == previous.availableCells && attempts < 5) {
            candidate = OrganicGelEngine.generate(count, seed = seedSupplier())
            attempts++
        }
        return candidate
    }

    class Factory(
        private val preferencesStore: PreferencesStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(TrayberthViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return TrayberthViewModel(preferencesStore = preferencesStore) as T
        }
    }

    companion object {
        private const val MAX_INPUT_LENGTH = 4

        private fun defaultSeedSupplier(): () -> Long {
            val counter = AtomicLong(System.nanoTime())
            return { counter.addAndGet(0x9E3779B97F4A7C15UL.toLong()) }
        }
    }
}
