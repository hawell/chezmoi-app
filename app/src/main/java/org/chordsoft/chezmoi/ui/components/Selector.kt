package org.chordsoft.chezmoi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import org.chordsoft.chezmoi.R

@Composable
fun <T: Any> Selector(
    items: List<T>,
    selectedItem: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    require(!items.isEmpty()) {
        "range cannot be empty"
    }
    val selectedIndex = items.indexOf(selectedItem)

    require(selectedIndex >= 0 && selectedIndex < items.size) {
        "Selected item must be within the items"
    }
    val color = Color.White.copy(alpha = 0.9f)
    val shape = CircleShape
    val shadowElevation = 0.dp

    Box(
        modifier = modifier
            .shadow(shadowElevation, shape, clip = false)
            .background(color, shape)
            .clip(shape)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            Icon(
                modifier = Modifier.padding(4.dp).clickable(onClick = {
                    val newIndex = (selectedIndex - 1 + items.size) % items.size
                    onSelectionChange(items[newIndex])
                }),
                imageVector = ImageVector.vectorResource(R.drawable.arrow_left),
                contentDescription = "Previous item"
            )

            Text(
                text = items[selectedIndex].toString(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 0.dp)
            )

            Icon(
                modifier = Modifier.padding(4.dp).clickable(onClick = {
                    val newIndex = (selectedIndex + 1) % items.size
                    onSelectionChange(items[newIndex])
                }),
                imageVector = ImageVector.vectorResource(R.drawable.arrow_right),
                contentDescription = "Next item"
            )
        }
    }
}