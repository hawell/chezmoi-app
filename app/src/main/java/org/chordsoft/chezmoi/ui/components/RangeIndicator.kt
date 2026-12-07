package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun HorizontalRangeIndicator(
    minValue: Float,
    maxValue: Float,
    averageValue: Float,
    modifier: Modifier = Modifier,
    domainMin: Float = minOf(minValue, averageValue),
    domainMax: Float = maxOf(maxValue, averageValue),
    trackHeight: Dp = 8.dp,
    rangeBarHeight: Dp = 14.dp,
    averageMarkerRadius: Dp = 7.dp,
    trackColor: Color = MaterialTheme.colorScheme.tertiaryFixedDim,
    rangeColor: Color = MaterialTheme.colorScheme.inversePrimary,
    averageColor: Color = MaterialTheme.colorScheme.primary,
    showLabels: Boolean = true,
    valueFormatter: (Float) -> String = { formatCompactNumber(it) }
) {
    val safeDomainMin = minOf(domainMin, domainMax)
    val safeDomainMax = maxOf(domainMin, domainMax)
    val span = (safeDomainMax - safeDomainMin).takeIf { it > 0f } ?: 1f

    val orderedMin = minOf(minValue, maxValue)
    val orderedMax = maxOf(minValue, maxValue)

    val normMin = ((orderedMin - safeDomainMin) / span).coerceIn(0f, 1f)
    val normMax = ((orderedMax - safeDomainMin) / span).coerceIn(0f, 1f)
    val normAvg = ((averageValue - safeDomainMin) / span).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        if (showLabels) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dminStr = valueFormatter(safeDomainMin)
                val dmaxStr = valueFormatter(safeDomainMax)
                val minStr = valueFormatter(orderedMin)
                val maxStr = valueFormatter(orderedMax)
                val avgStr = valueFormatter(averageValue)
                Text(
                    text = dminStr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$avgStr ($minStr - $maxStr)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = averageColor
                )
                Text(
                    text = dmaxStr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val canvasHeight = maxOf(trackHeight, rangeBarHeight, averageMarkerRadius * 2)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasHeight)
        ) {
            val radiusPx = averageMarkerRadius.toPx()
            // Inset horizontally so circle/cap edges never clip at the bounds
            val horizontalInset = radiusPx
            val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f

            val trackPx = trackHeight.toPx()
            val rangePx = rangeBarHeight.toPx()

            // 1. Background horizontal track
            val trackTop = centerY - trackPx / 2f
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(horizontalInset, trackTop),
                size = Size(usableWidth, trackPx),
                cornerRadius = CornerRadius(trackPx / 2f, trackPx / 2f)
            )

            // 2. Min-to-Max range bar
            val xMin = horizontalInset + normMin * usableWidth
            val xMax = horizontalInset + normMax * usableWidth
            val rangeWidth = (xMax - xMin).coerceAtLeast(rangePx) // Keep pill visible even if min == max
            val rangeTop = centerY - rangePx / 2f

            drawRoundRect(
                color = rangeColor,
                topLeft = Offset(xMin, rangeTop),
                size = Size(rangeWidth, rangePx),
                cornerRadius = CornerRadius(rangePx / 2f, rangePx / 2f)
            )

            // 3. Average marker (vertical stem + circular indicator)
            val xAvg = horizontalInset + normAvg * usableWidth
            drawLine(
                color = averageColor,
                start = Offset(xAvg, centerY - rangePx * 0.75f),
                end = Offset(xAvg, centerY + rangePx * 0.75f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = averageColor,
                radius = radiusPx,
                center = Offset(xAvg, centerY)
            )
        }
    }
}

fun formatCompactNumber(value: Float): String {
    return if (value % 1f == 0f) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

@Preview(showBackground = true)
@Composable
private fun HorizontalRangeIndicatorPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Bounded to a fixed scale (e.g., 0°C to 50°C)
            HorizontalRangeIndicator(
                minValue = 12f,
                maxValue = 34f,
                averageValue = 23.5f,
                domainMin = 0f,
                domainMax = 50f,
                valueFormatter = { "${formatCompactNumber(it)}°C" }
            )

            // Auto-scaled domain from the input values
            HorizontalRangeIndicator(
                minValue = 120f,
                maxValue = 480f,
                averageValue = 290f
            )
        }
    }
}