package com.crispvanelabs.trayberth.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.ui.theme.LocalTrayberthDarkTheme
import com.crispvanelabs.trayberth.ui.theme.TrayberthColors

@Composable
fun AvailabilityLegend(
    availableCount: Int,
    unavailableCount: Int,
    availabilityPercent: Int,
    nearestStallsSummary: String,
    modifier: Modifier = Modifier
) {
    val isDark = LocalTrayberthDarkTheme.current
    val greenFill = if (isDark) TrayberthColors.GelGreenDarkFill else TrayberthColors.GelGreenFill
    val redFill = if (isDark) TrayberthColors.GelRedDarkFill else TrayberthColors.GelRedFill
    val redStripe = if (isDark) TrayberthColors.GelRedDarkStripe else TrayberthColors.GelRedStripe

    val liveAnnouncement = "$availableCount of ${OrganicGelEngine.TOTAL_TABLES} tables available " +
        "($availabilityPercent percent). $unavailableCount tables unavailable. " +
        "Nearest to: $nearestStallsSummary."

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = liveAnnouncement
                }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendSwatchItem(
                    label = "Available: $availableCount / ${OrganicGelEngine.TOTAL_TABLES} ($availabilityPercent%)",
                    fillColor = greenFill,
                    stripeColor = null,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                LegendSwatchItem(
                    label = "Unavailable: $unavailableCount / ${OrganicGelEngine.TOTAL_TABLES}",
                    fillColor = redFill,
                    stripeColor = redStripe,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nearest to: ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = nearestStallsSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun LegendSwatchItem(
    label: String,
    fillColor: Color,
    stripeColor: Color?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
        ) {
            drawRect(color = fillColor, size = size)
            if (stripeColor != null) {
                val spacing = 6.dp.toPx()
                val stroke = 1.8.dp.toPx()
                var offset = -size.height
                while (offset <= size.width + size.height) {
                    drawLine(
                        color = stripeColor,
                        start = Offset(offset, 0f),
                        end = Offset(offset + size.height, size.height),
                        strokeWidth = stroke
                    )
                    offset += spacing
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
