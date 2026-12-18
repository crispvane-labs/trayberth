package com.crispvanelabs.trayberth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.crispvanelabs.trayberth.ui.components.AvailabilityLegend
import com.crispvanelabs.trayberth.ui.components.FoodCourtSquareCanvas
import com.crispvanelabs.trayberth.ui.components.HelpSheet
import com.crispvanelabs.trayberth.ui.components.SettingsSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloorPlanScreen(
    viewModel: TrayberthViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    var showHelpSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Trayberth",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Alphabetically ordered menu bar row: Help, Settings
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            showHelpSheet = true
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Help")
                    }
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            showSettingsSheet = true
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Single textbox above the square + Shuffle Spot button
            OutlinedTextField(
                value = state.inputText,
                onValueChange = viewModel::onInputChanged,
                label = {
                    Text("Enter the number of available tables (between 1 to 88)")
                },
                singleLine = true,
                isError = state.validationError != null,
                supportingText = {
                    val error = state.validationError
                    if (error != null) {
                        Text(text = error)
                    } else {
                        Text(
                            text = "${state.availableCount} of 88 available (solid green) • " +
                                "${state.cluster.unavailableCount} unavailable (red diagonal lines)"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FilledTonalButton(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.onShuffleSpot()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Shuffle Spot")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2D Food Court Square (1:1) with 4 stall border labels & 88-table gel
            FoodCourtSquareCanvas(
                cluster = state.cluster,
                stallBorders = state.stallBorders,
                nearestStallsSummary = state.nearestStallsSummary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Concise colour/pattern legend + live nearest-stall readout (WCAG 2.2 AA & TalkBack)
            AvailabilityLegend(
                availableCount = state.availableCount,
                unavailableCount = state.cluster.unavailableCount,
                availabilityPercent = state.availabilityPercent,
                nearestStallsSummary = state.nearestStallsSummary,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showHelpSheet) {
        HelpSheet(
            onDismiss = { showHelpSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            themeMode = state.themeMode,
            stallBorders = state.stallBorders,
            onSelectThemeMode = viewModel::onThemeModeSelected,
            onSaveStallBorders = viewModel::onSaveStallBorders,
            onResetStallBorders = viewModel::onResetStallBorders,
            onDismiss = { showSettingsSheet = false }
        )
    }
}
