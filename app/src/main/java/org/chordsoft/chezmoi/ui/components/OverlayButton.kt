package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun OverlayButton(
    modifier: Modifier = Modifier,
    icon: Int,
    onClick: () -> Unit
) {
    val size = 48.dp
    val interactionSource = remember { MutableInteractionSource() }
    OverlayBox(
        shape = CircleShape,
        modifier = modifier
            .requiredSize(size)
            .aspectRatio(1f)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
            ) {
                onClick()
            }
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(icon),
            contentDescription = null
        )
    }
}