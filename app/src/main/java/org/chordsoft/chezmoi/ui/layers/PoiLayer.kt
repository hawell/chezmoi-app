package org.chordsoft.chezmoi.ui.layers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.chordsoft.chezmoi.viewmodel.SearchAddressViewModel
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

@Composable
fun PoiLayer(
    mapViewModel: MapViewModel,
    searchAddressViewModel: SearchAddressViewModel,
    onClick: () -> Unit = {}
) {
    val address by searchAddressViewModel.poi.collectAsStateWithLifecycle()
    val geoJson = """
    {
      "type": "Feature",
      "geometry": ${address?.parcelGeom ?: ""},
      "properties": {}
    }
    """
    val polygonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(geoJson)
    )
    FillLayer(
        id = "poi-fill",
        source = polygonSource,
        color = const(Color.Red),
        opacity = const(0.4f),
        onClick = { features ->
            if (address != null) {
                onClick()
            }
            ClickResult.Consume
        }
    )

    LineLayer(
        id = "poi-outline",
        source = polygonSource,
        color = const(Color.Blue),
        width = const(2.dp)
    )
}