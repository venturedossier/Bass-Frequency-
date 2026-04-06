package com.bassfrequency.haptic.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bassfrequency.haptic.domain.model.FrequencyBand
import com.bassfrequency.haptic.ui.theme.*

/** Maps each band to its glow color. */
private val bandColors = listOf(
    SubBassColor,
    BassColor,
    LowMidColor,
    HighMidColor,
    PresenceColor,
    BrillianceColor,
)

/**
 * Animated real-time frequency visualizer.
 *
 * Renders 6 vertical bars — one per equalizer band — that react to the
 * current [bands] magnitudes. Bars animate smoothly between frames.
 */
@Composable
fun FrequencyVisualizer(
    bands: List<FrequencyBand>,
    modifier: Modifier = Modifier,
    barWidthDp: Dp = 32.dp,
    cornerRadiusDp: Dp = 8.dp,
    minHeightFraction: Float = 0.04f,
) {
    val animatedMagnitudes = bands.map { band ->
        animateFloatAsState(
            targetValue = band.effectiveMagnitude.coerceAtLeast(minHeightFraction),
            animationSpec = tween(durationMillis = 80),
            label = "band_${band.id}",
        ).value
    }

    Canvas(modifier = modifier) {
        val totalBars = animatedMagnitudes.size
        if (totalBars == 0) return@Canvas

        val spacing = (size.width - totalBars * barWidthDp.toPx()) / (totalBars + 1)
        val cornerRadius = CornerRadius(cornerRadiusDp.toPx())
        val maxHeight = size.height

        animatedMagnitudes.forEachIndexed { index, magnitude ->
            val barHeight = (maxHeight * magnitude).coerceAtLeast(cornerRadiusDp.toPx() * 2)
            val x = spacing + index * (barWidthDp.toPx() + spacing)
            val y = maxHeight - barHeight
            val color = bandColors.getOrElse(index) { CyanAccent }

            // Gradient fill: bottom = full color, top = lighter
            val brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), color),
                startY = y,
                endY = maxHeight,
            )

            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barWidthDp.toPx(), barHeight),
                cornerRadius = cornerRadius,
            )

            // Glow effect — soft wider rectangle behind the bar
            drawRoundRect(
                color = color.copy(alpha = 0.15f),
                topLeft = Offset(x - 6f, y - 6f),
                size = Size(barWidthDp.toPx() + 12f, barHeight + 12f),
                cornerRadius = CornerRadius((cornerRadiusDp.toPx() + 6f)),
            )
        }
    }
}
