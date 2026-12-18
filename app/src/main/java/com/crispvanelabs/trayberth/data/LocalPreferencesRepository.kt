package com.crispvanelabs.trayberth.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.domain.StallBorders
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private val Context.trayberthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "trayberth_local_prefs"
)

enum class ThemeMode(val storageKey: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStorageKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

data class TrayberthPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val stallBorders: StallBorders = StallBorders(),
    val lastAvailableCount: Int = DEFAULT_COUNT
) {
    companion object {
        const val DEFAULT_COUNT = 22
        const val MAX_STALL_NAME_LENGTH = 28

        fun sanitizeStallName(raw: String?, fallback: String): String {
            if (raw == null) return fallback
            val cleaned = raw
                .filter { !it.isISOControl() }
                .trim()
                .take(MAX_STALL_NAME_LENGTH)
            return cleaned.ifEmpty { fallback }
        }
    }
}

interface PreferencesStore {
    val preferencesFlow: Flow<TrayberthPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setStallBorders(borders: StallBorders)
    suspend fun setLastAvailableCount(count: Int)
}

class InMemoryPreferencesStore(
    initial: TrayberthPreferences = TrayberthPreferences()
) : PreferencesStore {
    private val state = MutableStateFlow(initial)
    override val preferencesFlow: Flow<TrayberthPreferences> = state.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setStallBorders(borders: StallBorders) {
        val sanitized = StallBorders(
            top = TrayberthPreferences.sanitizeStallName(borders.top, StallBorders.DEFAULT_TOP),
            bottom = TrayberthPreferences.sanitizeStallName(borders.bottom, StallBorders.DEFAULT_BOTTOM),
            left = TrayberthPreferences.sanitizeStallName(borders.left, StallBorders.DEFAULT_LEFT),
            right = TrayberthPreferences.sanitizeStallName(borders.right, StallBorders.DEFAULT_RIGHT)
        )
        state.update { it.copy(stallBorders = sanitized) }
    }

    override suspend fun setLastAvailableCount(count: Int) {
        val clamped = count.coerceIn(
            OrganicGelEngine.MIN_AVAILABLE_TABLES,
            OrganicGelEngine.MAX_AVAILABLE_TABLES
        )
        state.update { it.copy(lastAvailableCount = clamped) }
    }
}

/**
 * 100% local, zero-PII Jetpack DataStore Preferences repository.
 * Stores only UI theme preference, custom 4 border stall names, and last table count.
 */
class LocalPreferencesRepository(
    private val context: Context
) : PreferencesStore {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STALL_TOP = stringPreferencesKey("stall_top")
        val STALL_BOTTOM = stringPreferencesKey("stall_bottom")
        val STALL_LEFT = stringPreferencesKey("stall_left")
        val STALL_RIGHT = stringPreferencesKey("stall_right")
        val LAST_AVAILABLE_COUNT = intPreferencesKey("last_available_count")
    }

    override val preferencesFlow: Flow<TrayberthPreferences> =
        context.trayberthDataStore.data.map { prefs ->
            val rawCount = prefs[Keys.LAST_AVAILABLE_COUNT] ?: TrayberthPreferences.DEFAULT_COUNT
            TrayberthPreferences(
                themeMode = ThemeMode.fromStorageKey(prefs[Keys.THEME_MODE]),
                stallBorders = StallBorders(
                    top = TrayberthPreferences.sanitizeStallName(
                        prefs[Keys.STALL_TOP],
                        StallBorders.DEFAULT_TOP
                    ),
                    bottom = TrayberthPreferences.sanitizeStallName(
                        prefs[Keys.STALL_BOTTOM],
                        StallBorders.DEFAULT_BOTTOM
                    ),
                    left = TrayberthPreferences.sanitizeStallName(
                        prefs[Keys.STALL_LEFT],
                        StallBorders.DEFAULT_LEFT
                    ),
                    right = TrayberthPreferences.sanitizeStallName(
                        prefs[Keys.STALL_RIGHT],
                        StallBorders.DEFAULT_RIGHT
                    )
                ),
                lastAvailableCount = rawCount.coerceIn(
                    OrganicGelEngine.MIN_AVAILABLE_TABLES,
                    OrganicGelEngine.MAX_AVAILABLE_TABLES
                )
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.trayberthDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.storageKey
        }
    }

    override suspend fun setStallBorders(borders: StallBorders) {
        val top = TrayberthPreferences.sanitizeStallName(borders.top, StallBorders.DEFAULT_TOP)
        val bottom = TrayberthPreferences.sanitizeStallName(borders.bottom, StallBorders.DEFAULT_BOTTOM)
        val left = TrayberthPreferences.sanitizeStallName(borders.left, StallBorders.DEFAULT_LEFT)
        val right = TrayberthPreferences.sanitizeStallName(borders.right, StallBorders.DEFAULT_RIGHT)
        context.trayberthDataStore.edit { prefs ->
            prefs[Keys.STALL_TOP] = top
            prefs[Keys.STALL_BOTTOM] = bottom
            prefs[Keys.STALL_LEFT] = left
            prefs[Keys.STALL_RIGHT] = right
        }
    }

    override suspend fun setLastAvailableCount(count: Int) {
        val clamped = count.coerceIn(
            OrganicGelEngine.MIN_AVAILABLE_TABLES,
            OrganicGelEngine.MAX_AVAILABLE_TABLES
        )
        context.trayberthDataStore.edit { prefs ->
            prefs[Keys.LAST_AVAILABLE_COUNT] = clamped
        }
    }
}
