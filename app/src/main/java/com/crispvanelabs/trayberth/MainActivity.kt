package com.crispvanelabs.trayberth

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.crispvanelabs.trayberth.data.LocalPreferencesRepository
import com.crispvanelabs.trayberth.data.ThemeMode
import com.crispvanelabs.trayberth.ui.FloorPlanScreen
import com.crispvanelabs.trayberth.ui.TrayberthViewModel
import com.crispvanelabs.trayberth.ui.theme.TrayberthTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferencesStore = remember(applicationContext) {
                LocalPreferencesRepository(applicationContext)
            }
            val viewModel: TrayberthViewModel = viewModel(
                factory = TrayberthViewModel.Factory(preferencesStore)
            )
            val state by viewModel.uiState.collectAsState()
            val darkTheme = when (state.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        LIGHT_SCRIM,
                        DARK_SCRIM
                    ) { darkTheme }
                )
                onDispose {}
            }
            TrayberthTheme(darkTheme = darkTheme) {
                FloorPlanScreen(viewModel = viewModel)
            }
        }
    }

    private companion object {
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
