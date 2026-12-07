package org.chordsoft.chezmoi.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.data.model.IrisStats
import org.chordsoft.chezmoi.data.model.PoiStats
import org.chordsoft.chezmoi.data.sources.SourceState
import org.chordsoft.chezmoi.data.sources.defaultStatisticsColors
import org.chordsoft.chezmoi.data.sources.populationLabels
import org.chordsoft.chezmoi.data.sources.povertyLabels
import org.chordsoft.chezmoi.data.sources.safetyLabels
import org.chordsoft.chezmoi.data.sources.safetyStatisticsColors
import org.chordsoft.chezmoi.data.sources.waterColors
import org.chordsoft.chezmoi.data.sources.waterLabels
import org.chordsoft.chezmoi.ui.components.ChartLegend
import org.chordsoft.chezmoi.ui.components.HorizontalLevelIndicator
import org.chordsoft.chezmoi.ui.components.HorizontalRangeIndicator
import org.chordsoft.chezmoi.ui.components.LineChart
import org.chordsoft.chezmoi.ui.components.LineSeries
import org.chordsoft.chezmoi.ui.components.LoadingCard
import org.chordsoft.chezmoi.ui.components.formatCompactNumber
import org.chordsoft.chezmoi.viewmodel.SearchAddressViewModel

@Composable
fun PoiInfoDialog(
    displayPoi: Boolean,
    onDismiss: () -> Unit,
    searchAddressViewModel: SearchAddressViewModel
) {
    val poiStats by searchAddressViewModel.poiStats.collectAsStateWithLifecycle()
    val irisStats by searchAddressViewModel.irisStats.collectAsStateWithLifecycle()
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (displayPoi && poiStats is SourceState.Success<PoiStats>) {
                    val poiData = (poiStats as SourceState.Success<PoiStats>).data
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.location_on_24px),
                            contentDescription = null
                        )
                        Text(
                            text = "${poiData.numero} ${poiData.rep ?: ""} ${poiData.nomVoie}, ${poiData.codePostal}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                when (irisStats) {
                    is SourceState.Loading -> LoadingCard(50.dp, 50.dp)
                    is SourceState.Success<IrisStats> -> {
                        val irisData = (irisStats as SourceState.Success<IrisStats>).data
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.location_city_24px),
                                contentDescription = null
                            )
                            Text(
                                text = "${irisData.nomCommune} - ${irisData.nomIris}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = "valeur fonciere",
                                style = MaterialTheme.typography.titleSmall
                            )
                            val chartSeries = listOf(
                                LineSeries(
                                    label = "Appartement",
                                    color = Color(0xFF1E88E5),
                                    data = listOf(
                                        2023 to (irisData.valeurFonciereAppartement2023
                                            ?: 0.toDouble()),
                                        2024 to (irisData.valeurFonciereAppartement2024
                                            ?: 0.toDouble()),
                                        2025 to (irisData.valeurFonciereAppartement2025
                                            ?: 0.toDouble()),
                                        2026 to (irisData.valeurFonciereAppartement2026
                                            ?: 0.toDouble()),
                                    )
                                ),

                                LineSeries(
                                    label = "Maison",
                                    color = Color(0xFF43A047),
                                    data = listOf(
                                        2023 to (irisData.valeurFonciereMaison2023 ?: 0.toDouble()),
                                        2024 to (irisData.valeurFonciereMaison2024 ?: 0.toDouble()),
                                        2025 to (irisData.valeurFonciereMaison2025 ?: 0.toDouble()),
                                        2026 to (irisData.valeurFonciereMaison2026 ?: 0.toDouble()),
                                    )
                                )
                            )

                            LineChart(
                                series = chartSeries,
                                xToFloat = { it.toFloat() },
                                yToFloat = { it.toFloat() },
                            )
                            ChartLegend(
                                series = chartSeries
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "loyer - appartement (€/m²)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalRangeIndicator(
                                    minValue = irisData.loyerAppartementLow?.toFloat() ?: 0f,
                                    maxValue = irisData.loyerAppartementHigh?.toFloat() ?: 0f,
                                    averageValue = irisData.loyerAppartement?.toFloat() ?: 0f,
                                    domainMin = 6f,
                                    domainMax = 38f,
                                    valueFormatter = { formatCompactNumber(it) }
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "loyer - maison (€/m²)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalRangeIndicator(
                                    minValue = irisData.loyerMaisonLow?.toFloat() ?: 0f,
                                    maxValue = irisData.loyerMaisonHigh?.toFloat() ?: 0f,
                                    averageValue = irisData.loyerMaison?.toFloat() ?: 0f,
                                    domainMin = 6f,
                                    domainMax = 30f,
                                    valueFormatter = { formatCompactNumber(it) }
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "sécurité des personnes",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalLevelIndicator(
                                    modifier = Modifier.width(200.dp).padding(bottom = 8.dp),
                                    colors = safetyStatisticsColors,
                                    startLabel = safetyLabels[0],
                                    endLabel = safetyLabels[9],
                                    currentLevel = (irisData.personalSafetyScore?.toFloat()
                                        ?: 0f) / 10f
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "sécurité des biens",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalLevelIndicator(
                                    modifier = Modifier.width(200.dp).padding(bottom = 8.dp),
                                    colors = safetyStatisticsColors,
                                    startLabel = safetyLabels[0],
                                    endLabel = safetyLabels[9],
                                    currentLevel = (irisData.propertySafetyScore?.toFloat()
                                        ?: 0f) / 10f
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "population",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalLevelIndicator(
                                    modifier = Modifier.width(200.dp).padding(bottom = 8.dp),
                                    colors = defaultStatisticsColors,
                                    startLabel = populationLabels[0],
                                    endLabel = populationLabels[9],
                                    currentLevel = (irisData.populationScore?.toFloat() ?: 0f) / 10f
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "poverte",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalLevelIndicator(
                                    modifier = Modifier.width(200.dp).padding(bottom = 8.dp),
                                    colors = defaultStatisticsColors,
                                    startLabel = povertyLabels[0],
                                    endLabel = povertyLabels[9],
                                    currentLevel = (irisData.povertyScore?.toFloat() ?: 0f) / 10f
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text(
                                text = "qualité de l'eau",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HorizontalLevelIndicator(
                                    modifier = Modifier.width(200.dp).padding(bottom = 8.dp),
                                    colors = waterColors,
                                    startLabel = waterLabels[0],
                                    endLabel = waterLabels[9],
                                    currentLevel = (irisData.waterScore?.toFloat() ?: 0f) / 10f
                                )
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }
}