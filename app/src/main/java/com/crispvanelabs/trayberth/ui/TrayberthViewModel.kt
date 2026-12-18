package com.crispvanelabs.trayberth.ui

import androidx.lifecycle.ViewModel
import com.crispvanelabs.trayberth.domain.GelCluster
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.domain.StallBorders
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

data class TrayberthUiState(
    val inputText: String = DEFAULT_AVAILABLE_TABLES.toString(),
    val availableCount: Int = DEFAULT_AVAILABLE_TABLES,
    val validationError: String? = null,
    val cluster: GelCluster = OrganicGelEngine.generate(DEFAULT_AVAILABLE_TABLES, seed = 8801L),
    val stallBorders: StallBorders = StallBorders()
) {
    val nearestStallsSummary: String
        get() = OrganicGelEngine.describeNearestStalls(cluster, stallBorders)

    val availabilityPercent: Int
        get() = ((availableCount * 100f) / OrganicGelEngine.TOTAL_TABLES).toInt().coerceIn(1, 100)

    companion object {
        const val DEFAULT_AVAILABLE_TABLES = 22
    }
}

class TrayberthViewModel(
    private val seedSupplier: () -> Long = defaultSeedSupplier()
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

    fun onInputChanged(rawInput: String) {
        val bounded = rawInput.take(MAX_INPUT_LENGTH)
        val trimmed = bounded.trim()

        if (trimmed.isEmpty()) {
            _uiState.update {
                it.copy(
                    inputText = bounded,
                    validationError = "Enter a number between 1 and 88."
                )
            }
            return
        }

        val parsed = trimmed.toIntOrNull()
        if (parsed == null) {
            _uiState.update {
                it.copy(
                    inputText = bounded,
                    validationError = "Digits only — enter a whole number from 1 to 88."
                )
            }
            return
        }

        if (parsed !in OrganicGelEngine.MIN_AVAILABLE_TABLES..OrganicGelEngine.MAX_AVAILABLE_TABLES) {
            _uiState.update {
                it.copy(
                    inputText = bounded,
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
                inputText = bounded,
                availableCount = parsed,
                validationError = null,
                cluster = nextCluster
            )
        }
    }

    fun onShuffleSpot() {
        val current = _uiState.value
        val nextCluster = generateDistinctCluster(
            count = current.availableCount,
            previous = current.cluster
        )
        _uiState.update {
            it.copy(cluster = nextCluster)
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

    companion object {
        private const val MAX_INPUT_LENGTH = 4

        private fun defaultSeedSupplier(): () -> Long {
            val counter = AtomicLong(System.nanoTime())
            return { counter.addAndGet(0x9E3779B97F4A7C15UL.toLong()) }
        }
    }
}
