package org.chordsoft.chezmoi.ui.layers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.ui.components.createMarkerBitmap
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.spatialk.geojson.Feature.Companion.getStringProperty

@Composable
fun FactoriesLayer(
    visible: Boolean,
    sources:  Map<String, VectorTileSource>,
    mapViewModel: MapViewModel,
    settingsViewModel: SettingsViewModel,
    onMarkerClick: () -> Unit
) {
    if (!visible) return
    val style by settingsViewModel.style.collectAsStateWithLifecycle()
    val minZoom = 14f
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val factoryImage = remember {
        createMarkerBitmap(
            context = context,
            pinRes = R.drawable.ic_map_marker_factory,
            iconRes = R.drawable.factory_24px,
        ).asImageBitmap()
    }

    val factorySource = sources["installations_industrielles"]!!

    SymbolLayer(
        id = "factory-layer",
        source = factorySource,
        sourceLayer = "installations_industrielles",
        minZoom = minZoom,

        iconImage = image(factoryImage),
        iconAnchor = const(SymbolAnchor.Bottom),
        iconAllowOverlap = const(true),
        iconIgnorePlacement = const(true),
        onClick = { features ->
            val nomEts = features[0].getStringProperty("nom_ets") ?: "-"
            val adresse = features[0].getStringProperty("adresse") ?: "-"
            val cdPostal = features[0].getStringProperty("cd_postal") ?: "-"
            val commune = features[0].getStringProperty("commune") ?: "-"
            val urlFiche = features[0].getStringProperty("url_fiche") ?: "-"
            val libNaf = features[0].getStringProperty("lib_naf") ?: "-"
            val libRegime = features[0].getStringProperty("lib_regime") ?: "-"
            val libSeveso = features[0].getStringProperty("lib_seveso") ?: "-"
            val derniereI = features[0].getStringProperty("derniere_i") ?: "-"
            val values = listOf(
                "Nom d'établissement : $nomEts",
                "Addresse: $adresse, $cdPostal $commune",
                "Activité: $libNaf",
                "Régime: $libRegime",
                "Statut SEVESO : $libSeveso",
                "Dernière inspection: $derniereI"
            )
            mapViewModel.updateMarkerInfo(
                MapViewModel.MarkerInfo(
                    title = "Installations industrielles",
                    icon = R.drawable.factory_24px,
                    items = listOf(
                        MapViewModel.MarkerInfoItem(
                            id = features[0].getStringProperty("id")?: "",
                            data = values
                        )
                    )
                )
            )
            onMarkerClick()

            ClickResult.Consume
        }
    )
}