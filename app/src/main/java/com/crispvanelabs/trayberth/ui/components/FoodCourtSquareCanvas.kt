package com.crispvanelabs.trayberth.ui.components

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crispvanelabs.trayberth.domain.GelCluster
import com.crispvanelabs.trayberth.domain.GridCell
import com.crispvanelabs.trayberth.domain.OrganicGelEngine
import com.crispvanelabs.trayberth.domain.StallBorders
import com.crispvanelabs.trayberth.ui.theme.LocalTrayberthDarkTheme
import com.crispvanelabs.trayberth.ui.theme.TrayberthColors
import kotlin.math.min

@Composable
fun FoodCourtSquareCanvas(
    cluster: GelCluster,
    stallBorders: StallBorders,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalTrayberthDarkTheme.current
    val redFill = if (isDark) TrayberthColors.GelRedDarkFill else TrayberthColors.GelRedFill
    val redStripe = if (isDark) TrayberthColors.GelRedDarkStripe else TrayberthColors.GelRedStripe
    val greenFill = if (isDark) TrayberthColors.GelGreenDarkFill else TrayberthColors.GelGreenFill
    val borderStroke = if (isDark) TrayberthColors.SquareDarkBorder else TrayberthColors.SquareBorder

    var previousCells by remember { mutableStateOf(cluster.availableCells) }
    var targetCells by remember { mutableStateOf(cluster.availableCells) }
    val morphProgress = remember { Animatable(1f) }

    LaunchedEffect(cluster.seed, cluster.availableCount) {
        if (cluster.availableCells != targetCells) {
            previousCells = targetCells
            targetCells = cluster.availableCells
            val reduceMotion = isReducedMotionEnabled(context)
            if (reduceMotion) {
                morphProgress.snapTo(1f)
            } else {
                morphProgress.snapTo(0f)
                morphProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val zoneLabel = if (cluster.zoneCount == 1) "1 green zone" else "${cluster.zoneCount} green zones"
    val mapDescription = "Food court 2D floor plan square. " +
        "Top border: ${stallBorders.top}. Bottom border: ${stallBorders.bottom}. " +
        "Left border: ${stallBorders.left}. Right border: ${stallBorders.right}. " +
        "${cluster.availableCount} of ${OrganicGelEngine.TOTAL_TABLES} tables available in solid green ($zoneLabel); " +
        "${cluster.unavailableCount} tables unavailable in red with diagonal lines."

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top stall border label
        StallBorderLabel(
            text = stallBorders.top,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Left stall border label (vertical)
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .padding(end = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                VerticalStallLabel(
                    text = stallBorders.left,
                    rotateClockwise = false
                )
            }

            // 1:1 Food Court Square
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clipToBounds()
                    .semantics { contentDescription = mapDescription }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val progress = morphProgress.value

                    // 1. Fill 100% of square with unavailable Red gel + 45-degree diagonal lines
                    drawUnavailableRedGel(
                        redFill = redFill,
                        stripeColor = redStripe
                    )

                    // 2. Draw organic solid Green gel (zero lines) for available tables
                    drawAvailableGreenGel(
                        previousCells = previousCells,
                        targetCells = targetCells,
                        progress = progress,
                        greenFill = greenFill,
                        greenGloss = TrayberthColors.GelGreenGloss,
                        greenRim = TrayberthColors.GelGreenRim
                    )

                    // 3. Outer square boundary frame
                    val frameStrokePx = 3.dp.toPx()
                    drawRect(
                        color = borderStroke,
                        topLeft = Offset(frameStrokePx / 2f, frameStrokePx / 2f),
                        size = Size(
                            width = size.width - frameStrokePx,
                            height = size.height - frameStrokePx
                        ),
                        style = Stroke(width = frameStrokePx)
                    )
                }
            }

            // Right stall border label (vertical)
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .padding(start = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                VerticalStallLabel(
                    text = stallBorders.right,
                    rotateClockwise = true
                )
            }
        }

        // Bottom stall border label
        StallBorderLabel(
            text = stallBorders.bottom,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun StallBorderLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun VerticalStallLabel(
    text: String,
    rotateClockwise: Boolean
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        softWrap = false,
        modifier = Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(
                    constraints.copy(
                        minWidth = 0,
                        maxWidth = constraints.maxHeight.coerceAtLeast(constraints.maxWidth)
                    )
                )
                layout(placeable.height, placeable.width) {
                    placeable.placeWithLayer(
                        x = (placeable.height - placeable.width) / 2,
                        y = (placeable.width - placeable.height) / 2
                    ) {
                        rotationZ = if (rotateClockwise) 90f else -90f
                    }
                }
            }
    )
}

private fun DrawScope.drawUnavailableRedGel(
    redFill: Color,
    stripeColor: Color
) {
    drawRect(color = redFill, size = size)

    val stripeSpacing = 12.dp.toPx()
    val stripeWidth = 2.5.dp.toPx()
    val maxSpan = size.width + size.height

    var offset = -size.height
    while (offset <= maxSpan) {
        drawLine(
            color = stripeColor,
            start = Offset(offset, 0f),
            end = Offset(offset + size.height, size.height),
            strokeWidth = stripeWidth
        )
        offset += stripeSpacing
    }
}

private fun DrawScope.drawAvailableGreenGel(
    previousCells: Set<GridCell>,
    targetCells: Set<GridCell>,
    progress: Float,
    greenFill: Color,
    greenGloss: Color,
    greenRim: Color
) {
    val cellW = size.width / OrganicGelEngine.GRID_COLUMNS
    val cellH = size.height / OrganicGelEngine.GRID_ROWS
    val cornerRadius = min(cellW, cellH) * 0.42f

    // Empty state (no number entered): draw zero green gel so 100% of square is red with diagonal lines
    if (previousCells.isEmpty() && targetCells.isEmpty()) {
        return
    }
    if (targetCells.isEmpty() && progress >= 0.99f) {
        return
    }

    // Full 88-table availability covers 100% of the square seamlessly
    if (targetCells.size == OrganicGelEngine.TOTAL_TABLES && progress >= 0.99f) {
        drawRect(color = greenFill, size = size)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(greenGloss, Color.Transparent),
                start = Offset.Zero,
                end = Offset(size.width * 0.65f, size.height * 0.65f)
            ),
            size = size
        )
        return
    }

    val unionCells = HashSet<GridCell>(previousCells.size + targetCells.size).apply {
        addAll(previousCells)
        addAll(targetCells)
    }

    val gelPath = Path()
    val activeWeight = HashMap<GridCell, Float>(unionCells.size)

    for (cell in unionCells) {
        val inPrev = cell in previousCells
        val inTarget = cell in targetCells
        val weight = when {
            inPrev && inTarget -> 1f
            inTarget -> progress
            else -> 1f - progress
        }
        if (weight > 0.04f) {
            activeWeight[cell] = weight
        }
    }

    for ((cell, weight) in activeWeight) {
        val centerX = (cell.col + 0.5f) * cellW
        val centerY = (cell.row + 0.5f) * cellH
        // Slight overlap (1.03x) prevents hairline seams between adjacent cells
        val halfW = (cellW * 0.515f) * weight
        val halfH = (cellH * 0.515f) * weight
        val r = cornerRadius * weight

        val rect = Rect(
            left = centerX - halfW,
            top = centerY - halfH,
            right = centerX + halfW,
            bottom = centerY + halfH
        )
        gelPath.addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                rect = rect,
                cornerRadius = CornerRadius(r, r)
            )
        )

        // Bridge adjacent active cells smoothly to eliminate notches inside the organic blob
        val rightNeighbor = GridCell(cell.row, cell.col + 1)
        val rightWeight = activeWeight[rightNeighbor]
        if (rightWeight != null) {
            val bridge = min(weight, rightWeight)
            gelPath.addRect(
                Rect(
                    left = centerX,
                    top = centerY - (cellH * 0.515f * bridge),
                    right = centerX + cellW,
                    bottom = centerY + (cellH * 0.515f * bridge)
                )
            )
        }

        val bottomNeighbor = GridCell(cell.row + 1, cell.col)
        val bottomWeight = activeWeight[bottomNeighbor]
        if (bottomWeight != null) {
            val bridge = min(weight, bottomWeight)
            gelPath.addRect(
                Rect(
                    left = centerX - (cellW * 0.515f * bridge),
                    top = centerY,
                    right = centerX + (cellW * 0.515f * bridge),
                    bottom = centerY + cellH
                )
            )
        }
    }

    // Draw outer white rim FIRST at double width so the opaque green fill covers all interior
    // cell/bridge contours completely (true zero lines inside green + 2 dp crisp outer separator)
    drawPath(
        path = gelPath,
        color = greenRim,
        style = Stroke(width = 4.dp.toPx())
    )

    // Solid green gel fill (strictly zero lines inside)
    drawPath(path = gelPath, color = greenFill)

    // Subtle liquid-gel gloss gradient clipped cleanly inside the green blob
    clipPath(gelPath) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(greenGloss, Color.Transparent),
                start = Offset.Zero,
                end = Offset(size.width * 0.75f, size.height * 0.75f)
            ),
            size = size
        )
    }
}

private fun isReducedMotionEnabled(context: android.content.Context): Boolean {
    return try {
        val animatorScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        val transitionScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1f
        )
        animatorScale == 0f || transitionScale == 0f
    } catch (_: Exception) {
        false
    }
}
