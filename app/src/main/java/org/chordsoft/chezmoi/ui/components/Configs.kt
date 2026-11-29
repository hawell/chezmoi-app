package org.chordsoft.chezmoi.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.data.model.SelectItem

@Composable
fun ConfigItem(item: SelectItem, modifier: Modifier = Modifier) {
    val selected by item.get.collectAsStateWithLifecycle(false)
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        val expandable = !item.childItems.isEmpty()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (expandable) {
                        item.expanded.value = !item.expanded.value
                    } else {
                        item.set()
                    }
                },
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (expandable) {
                Icon(
                    imageVector = ImageVector.vectorResource(
                        if (item.expanded.value) {
                            R.drawable.arrow_drop_up_24px
                        } else {
                            R.drawable.arrow_drop_down_24px
                        }
                    ),
                    contentDescription = if (item.expanded.value) {
                        "Collapse ${item.name}"
                    } else {
                        "Expand ${item.name}"
                    },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            when (item.type) {
                SelectItem.Type.Check -> Checkbox(
                    checked = selected,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    onCheckedChange = {
                        item.set()
                    }
                )
                SelectItem.Type.Radio -> RadioButton(
                    selected = selected,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    onClick = {
                        item.set()
                    }
                )
                else -> {}
            }
            if (item.icon > 0) {
                Icon(
                    modifier = Modifier.padding(
                        end = 8.dp,
                    ),
                    imageVector = ImageVector.vectorResource(item.icon),
                    contentDescription = item.name
                )
            }
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
        }
        if (expandable) {
            AnimatedVisibility(
                visible = item.expanded.value,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp)
                ) {
                    item.childItems.forEach { childItem ->
                        ConfigItem(childItem)
                    }
                }
            }
        }
    }
}
