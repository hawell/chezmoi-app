package org.chordsoft.chezmoi.ui.layers

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.spatialk.geojson.Feature.Companion.getStringProperty

@Composable
fun CadastreLayer(
    visible: Boolean,
    sources:  Map<String, VectorTileSource>,
    mapViewModel: MapViewModel,
    onMarkerClick: () -> Unit
) {
    if (!visible) return
    val source = sources["cadastre"]!!
    LineLayer(
        id = "cadastre-batiments-line",
        source = source,
        sourceLayer = "batiments",
        width = const(1.dp),
        color = const(Color.Gray),
        minZoom = 14f,
        //maxZoom = 16f
    )

    LineLayer(
        id = "cadastre-parcelles-line",
        source = source,
        sourceLayer = "parcelles",
        width = const(1.dp),
        color = const(Color.Gray),
        minZoom = 13f,
        //maxZoom = 16f
    )

    FillLayer(
        id = "cadastre-parcelles-fill",
        source = source,
        sourceLayer = "parcelles",
        minZoom = 13f,
        opacity = const(0f),
        onClick = { features ->
            val value = listOf(
                "contenance: ${features[0].getStringProperty("contenance") ?: "-"}",
                "id: ${features[0].getStringProperty("id") ?: "-"}",
                "commune: ${features[0].getStringProperty("commune") ?: "-"}",
                "prefix: ${features[0].getStringProperty("prefix") ?: "-"}",
                "section: ${features[0].getStringProperty("section") ?: "-"}",
                "numero: ${features[0].getStringProperty("numero") ?: "-"}",
                "updated: ${features[0].getStringProperty("updated") ?: "-"}",
                "created: ${features[0].getStringProperty("created") ?: "-"}",
            )
            mapViewModel.updateMarkerInfo(MapViewModel.MarkerInfo(
                title = "Cadastre",
                icon = R.drawable.domain_24px,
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

    LineLayer(
        id = "cadastre-sections-line",
        source = source,
        sourceLayer = "sections",
        width = const(1.dp),
        color = const(Color.Gray),
        minZoom = 11f,
        //maxZoom = 16f,
    )
}