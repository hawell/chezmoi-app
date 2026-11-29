package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@Composable
fun OverlayBox(
    modifier: Modifier = Modifier,
    shape: Shape,
    contentPadding: PaddingValues = PaddingValues(8.dp),
    content: @Composable () -> Unit
) {
    val color = Color.White.copy(alpha = 0.9f)
    val shape = shape
    val shadowElevation = 0.dp
    Box(
        modifier = modifier
            .shadow(shadowElevation, shape, clip = false)
            .background(color, shape)
            .clip(shape)
            .border(width = 1.dp, color = Color.Black, shape = shape)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}