package org.chordsoft.chezmoi.ui.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.ui.theme.Orange3
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.spatialk.geojson.Feature.Companion.getStringProperty

@Composable
fun RenouvellementLayer(
    visible: Boolean,
    sources:  Map<String, VectorTileSource>,
    mapViewModel: MapViewModel,
    onMarkerClick: () -> Unit
) {
    if (!visible) return
    val source = sources["renouvellement"]!!
    LineLayer(
        id = "renouvellement-lines",
        source = source,
        sourceLayer = "renouvellement",
        width = const(1.dp),
        color = const(Color.Gray),
        minZoom = 11f,
        //maxZoom = 16f
    )

    FillLayer(
        id = "renouvellement-fill",
        source = source,
        sourceLayer = "renouvellement",
        minZoom = 11f,
        opacity = const(0.5f),
        color = const(Orange3),
        onClick = { features ->
            val name = features[0].getStringProperty("lib_qp") ?: "-"
            val code = features[0].getStringProperty("code_qp") ?: "="
            val value = listOf(
                "Nom: $name",
                "Code: $code",
            )
            mapViewModel.updateMarkerInfo(MapViewModel.MarkerInfo(
                title = "Quartiers prioritaires de la politique de la ville",
                icon = R.drawable.dangerous_24px,
                items = listOf(
                    MapViewModel.MarkerInfoItem(
                        id = features[0].getStringProperty("id")?: "",
                        data = value
                    )
                )
            ))
            onMarkerClick()
            ClickResult.Consume
        }
    )
}