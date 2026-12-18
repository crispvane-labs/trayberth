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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

data class TrayberthUiState(
    val inputText: String = DEFAULT_AVAILABLE_TABLES.toString(),
    val availableCount: Int = DEFAULT_AVAILABLE_TABLES,
    val validationError: String? = null,
    val cluster: GelCluster = OrganicGelEngine.generate(DEFAULT_AVAILABLE_TABLES, seed = 8801L),
    val stallBorders: StallBorders = StallBorders(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val availabilityPercent: Int
        get() = when {
            availableCount <= 0 -> 0
            availableCount >= OrganicGelEngine.TOTAL_TABLES -> 100
            else -> ((availableCount * 100.0) / OrganicGelEngine.TOTAL_TABLES)
                .roundToInt()
                .coerceIn(1, 99)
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

    // Prevent an asynchronous initial DataStore load from overwriting in-session edits
    private val userEditedAvailability = AtomicBoolean(false)
    private val userEditedTheme = AtomicBoolean(false)
    private val userEditedStalls = AtomicBoolean(false)

    // Conflated single-writer channel ensures rapid keystrokes persist strictly in order
    private val pendingCountWrites = Channel<Int>(Channel.CONFLATED)

    init {
        viewModelScope.launch(ioDispatcher) {
            for (count in pendingCountWrites) {
                runCatching { preferencesStore.setLastAvailableCount(count) }
            }
        }
        viewModelScope.launch(ioDispatcher) {
            runCatching { preferencesStore.preferencesFlow.first() }
                .onSuccess { saved -> applyLoadedPreferences(saved) }
        }
    }

    private fun applyLoadedPreferences(prefs: TrayberthPreferences) {
        val count = prefs.lastAvailableCount.coerceIn(
            OrganicGelEngine.MIN_AVAILABLE_TABLES,
            OrganicGelEngine.MAX_AVAILABLE_TABLES
        )
        _uiState.update { current ->
            val applyCount = !userEditedAvailability.get()
            val updatedCluster = if (applyCount && count != current.availableCount) {
                OrganicGelEngine.generate(count, seed = seedSupplier())
            } else {
                current.cluster
            }
            current.copy(
                inputText = if (applyCount) count.toString() else current.inputText,
                availableCount = if (applyCount) count else current.availableCount,
                validationError = if (applyCount) null else current.validationError,
                cluster = updatedCluster,
                stallBorders = if (!userEditedStalls.get()) prefs.stallBorders else current.stallBorders,
                themeMode = if (!userEditedTheme.get()) prefs.themeMode else current.themeMode
            )
        }
    }

    fun onInputChanged(rawInput: String) {
        userEditedAvailability.set(true)
        // Strictly accept ASCII digits 0-9 only; strip all other characters immediately
        val digitsOnly = rawInput.filter { it in '0'..'9' }.take(MAX_INPUT_LENGTH)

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
        pendingCountWrites.trySend(parsed)
    }

    fun onShuffleSpot() {
        val current = _uiState.value
        if (current.availableCount <= 0) return
        userEditedAvailability.set(true)
        val nextCluster = generateDistinctCluster(
            count = current.availableCount,
            previous = current.cluster
        )
        _uiState.update {
            it.copy(cluster = nextCluster)
        }
    }

    fun onThemeModeSelected(mode: ThemeMode) {
        userEditedTheme.set(true)
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch(ioDispatcher) {
            runCatching { preferencesStore.setThemeMode(mode) }
        }
    }

    fun onSaveStallBorders(top: String, bottom: String, left: String, right: String) {
        userEditedStalls.set(true)
        val sanitized = StallBorders(
            top = TrayberthPreferences.sanitizeStallName(top, StallBorders.DEFAULT_TOP),
            bottom = TrayberthPreferences.sanitizeStallName(bottom, StallBorders.DEFAULT_BOTTOM),
            left = TrayberthPreferences.sanitizeStallName(left, StallBorders.DEFAULT_LEFT),
            right = TrayberthPreferences.sanitizeStallName(right, StallBorders.DEFAULT_RIGHT)
        )
        _uiState.update { it.copy(stallBorders = sanitized) }
        viewModelScope.launch(ioDispatcher) {
            runCatching { preferencesStore.setStallBorders(sanitized) }
        }
    }

    fun onResetStallBorders() {
        userEditedStalls.set(true)
        val defaults = StallBorders()
        _uiState.update { it.copy(stallBorders = defaults) }
        viewModelScope.launch(ioDispatcher) {
            runCatching { preferencesStore.setStallBorders(defaults) }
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
