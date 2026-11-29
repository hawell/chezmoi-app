package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun OutlinedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    outlineColor: Color = Color.White,
    fontSize: TextUnit = 12.sp,
    outlineWidth: Float = 2f,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Canvas(modifier = modifier) {
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            textSize = fontSize.toPx()
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.DEFAULT,
                android.graphics.Typeface.NORMAL
            )
            textAlign = android.graphics.Paint.Align.CENTER
            strokeWidth = outlineWidth
            strokeJoin = android.graphics.Paint.Join.ROUND
            style = android.graphics.Paint.Style.STROKE
            this.color = outlineColor.toArgb()
        }

        val x = size.width / 2
        val y = size.height / 2 -
                (paint.ascent() + paint.descent()) / 2

        drawContext.canvas.nativeCanvas.drawText(
            text, x, y, paint
        )

        paint.style = android.graphics.Paint.Style.FILL
        paint.color = color.toArgb()

        drawContext.canvas.nativeCanvas.drawText(
            text, x, y, paint
        )
    }
}

@Preview
@Composable
fun TestOutlinedText() {
    OutlinedText(
        text = "the outlined text",
        modifier = Modifier,
        color = Color.Black,
        outlineColor = Color.White,
        fontSize = 20.sp,
        outlineWidth = 2f
    )
}