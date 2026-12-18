package com.crispvanelabs.trayberth.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crispvanelabs.trayberth.data.ThemeMode
import com.crispvanelabs.trayberth.data.TrayberthPreferences
import com.crispvanelabs.trayberth.domain.StallBorders
import com.crispvanelabs.trayberth.ui.theme.trayberthButtonColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    themeMode: ThemeMode,
    stallBorders: StallBorders,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSaveStallBorders: (top: String, bottom: String, left: String, right: String) -> Unit,
    onResetStallBorders: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val buttonColors = trayberthButtonColors()

    var topInput by remember(stallBorders.top) { mutableStateOf(stallBorders.top) }
    var bottomInput by remember(stallBorders.bottom) { mutableStateOf(stallBorders.bottom) }
    var leftInput by remember(stallBorders.left) { mutableStateOf(stallBorders.left) }
    var rightInput by remember(stallBorders.right) { mutableStateOf(stallBorders.right) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mandatory Settings -> Switch Light/Dark modes
            Text(
                text = "Switch Light/Dark modes",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val isSelected = themeMode == mode
                    val label = if (isSelected) "✓ ${mode.label}" else mode.label
                    Button(
                        onClick = { onSelectThemeMode(mode) },
                        colors = buttonColors,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .semantics { selected = isSelected }
                    ) {
                        Text(label)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Local on-device custom border stall names
            Text(
                text = "Food Court Border Stall Names",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Customize the 4 border stall labels for your local mall. Saved strictly on this device (blank restores default).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            StallNameField(
                label = "Top Border Stall",
                value = topInput,
                onValueChange = { topInput = TrayberthPreferences.sanitizeLiveStallInput(it) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StallNameField(
                label = "Bottom Border Stall",
                value = bottomInput,
                onValueChange = { bottomInput = TrayberthPreferences.sanitizeLiveStallInput(it) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StallNameField(
                label = "Left Border Stall",
                value = leftInput,
                onValueChange = { leftInput = TrayberthPreferences.sanitizeLiveStallInput(it) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            StallNameField(
                label = "Right Border Stall",
                value = rightInput,
                onValueChange = { rightInput = TrayberthPreferences.sanitizeLiveStallInput(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onResetStallBorders()
                        topInput = StallBorders.DEFAULT_TOP
                        bottomInput = StallBorders.DEFAULT_BOTTOM
                        leftInput = StallBorders.DEFAULT_LEFT
                        rightInput = StallBorders.DEFAULT_RIGHT
                    },
                    colors = buttonColors,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Reset Defaults")
                }
                Button(
                    onClick = {
                        onSaveStallBorders(topInput, bottomInput, leftInput, rightInput)
                        onDismiss()
                    },
                    colors = buttonColors,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text("Save Names")
                }
            }
        }
    }
}

@Composable
private fun StallNameField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
