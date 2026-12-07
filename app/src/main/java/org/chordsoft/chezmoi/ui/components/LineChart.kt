package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LineSeries<T, R : Comparable<R>>(
    val label: String,
    val data: List<Pair<T, R>>,
    val color: Color
)

@Composable
fun <T, R : Comparable<R>> LineChart(
    series: List<LineSeries<T, R>>,
    xToFloat: (T) -> Float,
    yToFloat: (R) -> Float,
    modifier: Modifier = Modifier
) {
    val validSeries = series.filter { it.data.size >= 2 }

    if (validSeries.isEmpty()) return

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        val leftPadding = 55.dp.toPx()
        val rightPadding = 20.dp.toPx()
        val topPadding = 20.dp.toPx()
        val bottomPadding = 40.dp.toPx()

        val chartWidth = size.width - leftPadding - rightPadding
        val chartHeight = size.height - topPadding - bottomPadding

        if (chartWidth <= 0f || chartHeight <= 0f) {
            return@Canvas
        }

        // Convert all values to Float for plotting.
        val allPoints = validSeries.flatMap { line ->
            line.data.map { (x, y) ->
                xToFloat(x) to yToFloat(y)
            }
        }

        if (allPoints.any { !it.first.isFinite() || !it.second.isFinite() }) {
            return@Canvas
        }

        val minX = allPoints.minOf { it.first }
        val maxX = allPoints.maxOf { it.first }

        val minY = allPoints.minOf { it.second }
        val maxY = allPoints.maxOf { it.second }

        // Add a little padding when all values are identical.
        val xRange = (maxX - minX).let {
            if (it > 0f) it else 1f
        }

        val yRange = (maxY - minY).let {
            if (it > 0f) it else 1f
        }

        val ySteps = 5

        val paint = android.graphics.Paint(
            android.graphics.Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = android.graphics.Color.DKGRAY
            textSize = 11.sp.toPx()
        }

        // Y-axis labels and horizontal grid lines.
        for (i in 0..ySteps) {
            val value = minY + yRange * i / ySteps

            val y = topPadding +
                    chartHeight -
                    (i.toFloat() / ySteps) * chartHeight

            drawLine(
                color = Color.LightGray,
                start = Offset(leftPadding, y),
                end = Offset(leftPadding + chartWidth, y),
                strokeWidth = 1.dp.toPx()
            )

            paint.textAlign = android.graphics.Paint.Align.RIGHT

            drawContext.canvas.nativeCanvas.drawText(
                "%.0f".format(value),
                leftPadding - 8.dp.toPx(),
                y + 4.dp.toPx(),
                paint
            )
        }

        val xValues = series
            .flatMap { it.data.map { point -> point.first } }
            .distinct()
            .sortedBy { xToFloat(it) }

        val xPositions = xValues
            .mapIndexed { index, value ->
                value to (index.toFloat() / (xValues.size - 1).coerceAtLeast(1))
            }
            .toMap()
        // X-axis labels.
        xPositions.forEach { (value, position) ->

            paint.textAlign = android.graphics.Paint.Align.CENTER

            drawContext.canvas.nativeCanvas.drawText(
                "%.0f".format(xToFloat(value)),
                leftPadding + position * chartWidth,
                topPadding + chartHeight + 20.dp.toPx(),
                paint
            )
        }

        // Draw Y-axis.
        drawLine(
            color = Color.DarkGray,
            start = Offset(leftPadding, topPadding),
            end = Offset(leftPadding, topPadding + chartHeight),
            strokeWidth = 1.5.dp.toPx()
        )

        // Draw X-axis.
        drawLine(
            color = Color.DarkGray,
            start = Offset(leftPadding, topPadding + chartHeight),
            end = Offset(leftPadding + chartWidth, topPadding + chartHeight),
            strokeWidth = 1.5.dp.toPx()
        )

        // Draw all data series.
        validSeries.forEach { lineSeries ->

            val sortedData = lineSeries.data
                .filter { (x, y) ->
                    yToFloat(y) != 0f
                }
                .map { (x, y) ->
                    Triple(xToFloat(x), yToFloat(y), x to y)
                }
                .sortedBy { it.first }

            if (sortedData.isEmpty()) {
                return@forEach
            }

            val points = sortedData.map { (xValue, yValue, _) ->

                val x = leftPadding +
                        ((xValue - minX) / xRange) * chartWidth

                val y = topPadding +
                        chartHeight -
                        ((yValue - minY) / yRange) * chartHeight

                Offset(x, y)
            }

            // Draw line.
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)

                points.drop(1).forEach { point ->
                    lineTo(point.x, point.y)
                }
            }

            drawPath(
                path = path,
                color = lineSeries.color,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Draw data points.
            points.forEach { point ->
                drawCircle(
                    color = lineSeries.color,
                    radius = 5.dp.toPx(),
                    center = point
                )

                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = point
                )
            }
        }
    }
}

@Composable
fun <T, R : Comparable<R>> ChartLegend(
    series: List<LineSeries<T, R>>
) {
    Column(
        modifier = Modifier.padding(top = 0.dp)
    ) {
        series.chunked(2).forEach { rowItems ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                rowItems.forEach { item ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(
                            modifier = Modifier.size(12.dp)
                        ) {
                            drawCircle(
                                color = item.color,
                                radius = size.minDimension / 2
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = item.label,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChartScreen() {

    val chartSeries = listOf(

        LineSeries(
            label = "Temperature",
            color = Color(0xFFE53935),
            data = listOf(
                1 to 20,
                2 to 25,
                3 to 22,
                4 to 30,
                5 to 35,
                6 to 32
            )
        ),

        LineSeries(
            label = "Humidity",
            color = Color(0xFF1E88E5),
            data = listOf(
                1 to 40,
                2 to 35,
                3 to 45,
                4 to 0,
                5 to 50,
                6 to 48
            )
        ),

        LineSeries(
            label = "Pressure",
            color = Color(0xFF43A047),
            data = listOf(
                1 to 60,
                2 to 55,
                3 to 65,
                4 to 58,
                5 to 70,
                6 to 0
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Environmental Statistics",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        LineChart(
            series = chartSeries,
            xToFloat = { it.toFloat() },
            yToFloat = { it.toFloat() }
        )

        ChartLegend(
            series = chartSeries
        )
    }
}
