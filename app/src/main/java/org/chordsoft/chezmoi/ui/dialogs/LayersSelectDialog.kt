package org.chordsoft.chezmoi.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.chordsoft.chezmoi.ui.components.ConfigItem
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel

@Composable
fun LayersSelectDialog(
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp, bottom = 16.dp)
                    .fillMaxSize().verticalScroll(state = rememberScrollState())
            ) {
                settingsViewModel.markerItems.forEach { item ->
                    ConfigItem(item)
                }
                ConfigItem(settingsViewModel.limitsItems, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
                HorizontalDivider()
                ConfigItem(settingsViewModel.equipmentsItems, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
                HorizontalDivider()
                ConfigItem(settingsViewModel.risquesItems, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
                HorizontalDivider()
                ConfigItem(settingsViewModel.statisticsItems, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
                Spacer(Modifier.weight(1f))
            }
        }
    }
}
