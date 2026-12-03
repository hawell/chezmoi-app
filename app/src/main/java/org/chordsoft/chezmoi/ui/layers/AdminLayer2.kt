package org.chordsoft.chezmoi.ui.layers

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.data.sources.Preferences
import org.chordsoft.chezmoi.data.sources.Statistics
import org.chordsoft.chezmoi.data.sources.defaultStatisticsColors
import org.chordsoft.chezmoi.data.sources.safetyStatisticsColors
import org.chordsoft.chezmoi.data.sources.waterColors
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.chordsoft.chezmoi.viewmodel.SearchAddressViewModel
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asNumber
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.round
import org.maplibre.compose.expressions.dsl.step
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.FeaturesClickHandler
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.MapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.GeoJsonSource
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.spatialk.geojson.Feature.Companion.getDoubleProperty
import org.maplibre.spatialk.geojson.Feature.Companion.getIntProperty
import org.maplibre.spatialk.geojson.Position

@Composable
fun AdminLayer2(
    searchAddressViewModel: SearchAddressViewModel,
    mapViewModel: MapViewModel,
    settingsViewModel: SettingsViewModel,
    sources:  Map<String, VectorTileSource>,
    mapState: MapState,
    onIrisClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val layers by settingsViewModel.layers.collectAsStateWithLifecycle()
    val statistics by settingsViewModel.statistics.collectAsStateWithLifecycle()
    val preferences by settingsViewModel.preferences.collectAsStateWithLifecycle()
    Log.d("ARASH", preferences.toString())
    if (!layers.limiteAdministrative && statistics == Statistics.None) return

    val irisTileSource by mapViewModel.irisTileFlow.collectAsStateWithLifecycle()
    val irisData = irisTileSource
    val irisGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(irisData)
    )
    val communesTileSource by mapViewModel.communesTileFlow.collectAsStateWithLifecycle()
    val communesData = communesTileSource
    val communesGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(communesData)
    )
    val arrondissementsTileSource by mapViewModel.arrondissementsTileFlow.collectAsStateWithLifecycle()
    val arrondissementsData = arrondissementsTileSource
    val arrondissementsGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(arrondissementsData)
    )
    val arrondissementsMunicipalTileSource by mapViewModel.arrondissementsMunicipalTileFlow.collectAsStateWithLifecycle()
    val arrondissementsMunicipalData = arrondissementsMunicipalTileSource
    val arrondissementsMunicipalGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(arrondissementsMunicipalData)
    )
    val departementsTileSource by mapViewModel.departementsTileFlow.collectAsStateWithLifecycle()
    val departementsData = departementsTileSource
    val departementsGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(departementsData)
    )
    val regionsTileSource by mapViewModel.regionsTileFlow.collectAsStateWithLifecycle()
    val regionsData = regionsTileSource
    val regionsGeoJsonSource = rememberGeoJsonSource(
        data = GeoJsonData.JsonString(regionsData)
    )

    val defaultOnClick: FeaturesClickHandler = { features ->
        Log.d("ARASH", features[0].properties.toString())

        val centerLat = features[0].getDoubleProperty("center_lat") ?: 0.0
        val centerLong = features[0].getDoubleProperty("center_lng") ?: 0.0
        scope.launch {
            mapState.animateCamera(
                CameraUpdate(
                    center = Position(longitude = centerLong, latitude = centerLat),
                    zoom = mapState.cameraPosition.zoom + 2.0
                )
            )
        }
        ClickResult.Consume
    }

    BorderLayer2(
        id = "admin-regions",
        borders = layers.limiteAdministrative,
        source = regionsGeoJsonSource,
        minZoom = 4f,
        maxZoom = 6f,
        statistics = statistics,
        onClick = defaultOnClick,
        preferences = preferences
    )

    BorderLayer2(
        id = "admin-departements",
        borders = layers.limiteAdministrative,
        source = departementsGeoJsonSource,
        minZoom = 6f,
        maxZoom = 10f,
        statistics = statistics,
        onClick = defaultOnClick,
        preferences = preferences
    )

    BorderLayer2(
        id = "admin-communes",
        borders = layers.limiteAdministrative,
        source = communesGeoJsonSource,
        minZoom = 10f,
        maxZoom = 15f,
        statistics = statistics,
        onClick = defaultOnClick,
        preferences = preferences
    )

    BorderLayer2(
        id = "admin-arrondissements-municipal",
        borders = layers.limiteAdministrative,
        source = arrondissementsMunicipalGeoJsonSource,
        minZoom = 10f,
        maxZoom = 13f,
        statistics = statistics,
        onClick = defaultOnClick,
        preferences = preferences
    )

    BorderLayer2(
        id = "admin-iris",
        borders = layers.limiteAdministrative,
        source = irisGeoJsonSource,
        minZoom = 13f,
        maxZoom = 16f,
        statistics = statistics,
        preferences = preferences,
        onClick = { features ->
            Log.d("ARASH", features[0].properties.toString())
            val id = features[0].getIntProperty("id") ?: 0
            searchAddressViewModel.irisStats(id)
            onIrisClick()
            ClickResult.Consume
        }
    )
    if (statistics == Statistics.WaterQuality) {
        CircleLayer(
            id = "communes-water-circle-layer",
            source = sources["communes_admin"]!!,
            sourceLayer = "communes-center",
            radius = const(7.dp),

            color = step(
                input = feature["water_score"].asNumber(),
                fallback = const(Color.White),
                1 to const(waterColors[0]),
                2 to const(waterColors[1]),
                3 to const(waterColors[2]),
                4 to const(waterColors[3]),
                5 to const(waterColors[4]),
                6 to const(waterColors[5]),
                7 to const(waterColors[6]),
                8 to const(waterColors[7]),
                9 to const(waterColors[8]),
                10 to const(waterColors[9]),
            ),

            strokeColor = const(Color.White),
            strokeWidth = const(1.dp),
            minZoom = 9f,
            maxZoom = 12f,
            onClick = { ClickResult.Consume }
        )
        ScoreLayer2(
            id = "communes-water-fill-layer",
            source = communesGeoJsonSource,
            featureName = "water_score",
            colors = waterColors,
            minZoom = 12f,
            maxZoom = 17f,
            onClick = { ClickResult.Consume }
        )
    }
    if (statistics == Statistics.Safety) {
        ScoreLayer2(
            id = "communes-safety-fill-layer",
            source = communesGeoJsonSource,
            featureName = "${preferences.safety.value}_safety_score",
            colors = safetyStatisticsColors,
            minZoom = 10f,
            maxZoom = 17f,
            onClick = { ClickResult.Consume }
        )
    }
}


@Composable
fun BorderLayer2(
    id: String,
    borders: Boolean,
    source: GeoJsonSource,
    minZoom: Float,
    maxZoom: Float,
    statistics: Statistics,
    preferences: Preferences,
    onClick: FeaturesClickHandler? = null,
) {
    when (statistics) {
        Statistics.None -> FillLayer(
            id = "$id-fill",
            source = source,
            minZoom = minZoom,
            maxZoom = maxZoom,
            opacity = const(0f),
            onClick = onClick
        )
        Statistics.Poverty -> ScoreLayer2(
            id = "$id-fill",
            source = source,
            featureName = "poverty_score",
            minZoom = minZoom,
            maxZoom = maxZoom,
            onClick = onClick
        )
        Statistics.Population -> ScoreLayer2(
            id = "$id-fill",
            source = source,
            featureName = "population_score",
            minZoom = minZoom,
            maxZoom = maxZoom,
            onClick = onClick
        )
        Statistics.ValeurFonciere -> ScoreLayer2(
            id = "$id-fill",
            source = source,
            featureName = "valeur_fonciere_${preferences.typeLogement.value}_${preferences.referenceYear}_score",
            minZoom = minZoom,
            maxZoom = maxZoom,
            onClick = onClick
        )
        Statistics.WaterQuality -> {}
        Statistics.Safety -> {}
    }

    if (borders) {
        LineLayer(
            id = "$id-border",
            source = source,
            width = const(2.dp),
            color = const(Color.Black),
            minZoom = minZoom,
            maxZoom = maxZoom
        )
    }
}

@Composable
fun ScoreLayer2(
    id: String,
    source: GeoJsonSource,
    featureName: String,
    minZoom: Float,
    maxZoom: Float,
    colors: List<Color> = defaultStatisticsColors,
    onClick: FeaturesClickHandler? = null,
) {
    FillLayer(
        id = "$id-fill",
        source = source,
        minZoom = minZoom,
        maxZoom = maxZoom,
        color = step(
            input = round(feature[featureName].asNumber()),
            fallback = const(Color.White),
            1 to const(colors[0]),
            2 to const(colors[1]),
            3 to const(colors[2]),
            4 to const(colors[3]),
            5 to const(colors[4]),
            6 to const(colors[5]),
            7 to const(colors[6]),
            8 to const(colors[7]),
            9 to const(colors[8]),
            10 to const(colors[9]),
        ),
        opacity = const(0.7f),
        onClick = onClick
    )
}