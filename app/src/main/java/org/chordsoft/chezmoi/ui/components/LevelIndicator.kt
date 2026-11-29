package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HorizontalLevelIndicator(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    segmentHeight: Dp = 12.dp,
    startLabel: String,
    endLabel: String,
    showLabels: Boolean = true,
    currentLevel: Float = 0f, // Range: 0f to 1f
) {
    Column(modifier = modifier) {

        Canvas (
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val position = size.width * currentLevel.coerceIn(0f, 1f)

            val arrowSize = 10.dp.toPx()

            val path = Path().apply {
                moveTo(position, size.height)
                lineTo(position - arrowSize / 2, size.height - arrowSize)
                lineTo(position + arrowSize / 2, size.height - arrowSize)
                close()
            }

            drawPath(
                path = path,
                color = Color.Black
            )
        }
        Box {
            // Current level arrow

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color.White,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .padding(1.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                colors.forEachIndexed { index, color ->
                    val clip = when (index) {
                        0 -> RoundedCornerShape(
                            topStart = 4.dp,
                            bottomStart = 4.dp
                        )
                        colors.size - 1 -> RoundedCornerShape(
                            topEnd = 4.dp,
                            bottomEnd = 4.dp
                        )
                        else -> RectangleShape
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(segmentHeight)
                            .clip(clip)
                            .background(color)
                    )
                }
            }

        }

        if (showLabels) {
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(1.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedText(
                    text = startLabel,
                    color = Color.Black,
                    outlineColor = Color.White,
                    fontSize = 12.sp,
                    outlineWidth = 2f
                )

                Spacer(Modifier.weight(1f))

                OutlinedText(
                    text = endLabel,
                    color = Color.Black,
                    outlineColor = Color.White,
                    fontSize = 12.sp,
                    outlineWidth = 2f
                )
            }
        }
    }
}

@Composable
fun VerticalLevelIndicator(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    segmentHeight: Dp = 8.dp,
    labels: List<String>
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        colors.forEachIndexed { index, color ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(segmentHeight)
                        .width(40.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                )
                Text(
                    text = labels[index],
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Preview
@Composable
fun TestVIndicator() {
    val colors = listOf(
        Color(0xFF4CAF50),
        Color(0xFFFFC107),
        Color(0xFFFF9800),
        Color(0xFFF44336)
    )
    val labels = listOf(
        "1", "2", "3", "4"
    )

    VerticalLevelIndicator(
        colors = colors,
        labels = labels,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}

@Preview
@Composable
fun TestHIndicator() {
    val colors = listOf(
        Color(0xFF4CAF50),
        Color(0xFFFFC107),
        Color(0xFFFF9800),
        Color(0xFFF44336)
    )
    val labels = listOf(
        "1", "2", "3", "4"
    )

    HorizontalLevelIndicator(
        colors = listOf(
            Color.Green,
            Color.Yellow,
            Color.Red
        ),
        startLabel = "Low",
        endLabel = "High",
        currentLevel = 0.65f
    )
}