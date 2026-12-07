package org.chordsoft.chezmoi.ui.layers

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.ui.components.createMarkerBitmap
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel
import org.maplibre.compose.expressions.dsl.all
import org.maplibre.compose.expressions.dsl.collator
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.substring
import org.maplibre.compose.expressions.value.StringValue
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.FillLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.spatialk.geojson.Feature.Companion.getIntProperty
import org.maplibre.spatialk.geojson.Feature.Companion.getStringProperty

@Composable
fun ValeurFonciereLayer(
    visible: Boolean,
    sources:  Map<String, VectorTileSource>,
    mapViewModel: MapViewModel,
    settingsViewModel: SettingsViewModel,
    onMarkerClick: () -> Unit
) {
    if (!visible) return
    val style by settingsViewModel.style.collectAsStateWithLifecycle()
    val preferences by settingsViewModel.preferences.collectAsStateWithLifecycle()
    Log.d("ARASH", preferences.typeLogement.value)
    val minZoom = 14f
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val sellImage = remember {
        createMarkerBitmap(
            context = context,
            pinRes = R.drawable.ic_map_marker_valeur_fonciere,
            iconRes = R.drawable.euro_symbol_24px,
        ).asImageBitmap()
    }

    val valeurFonciereSource = sources["valeur_fonciere"]!!

    FillLayer(
        id = "cadastre-parcelles-fill",
        filter = all(
            eq(feature["type_local"].cast(), const(preferences.typeLogement.value), collator()),
            eq(feature["date_mutation"].cast<StringValue>().substring(0, 4), const(preferences.referenceYear), collator()),
        ),
        source = valeurFonciereSource,
        sourceLayer = "parcelle",
        minZoom = minZoom,
        color = const(Color.Green),
        opacity = const(0.5f),
    )
    LineLayer(
        id = "cadastre-parcelles-line",
        filter = all(
            eq(feature["type_local"].cast(), const(preferences.typeLogement.value), collator()),
            eq(feature["date_mutation"].cast<StringValue>().substring(0, 4), const(preferences.referenceYear), collator()),
        ),
        source = valeurFonciereSource,
        sourceLayer = "parcelle",
        width = const(1.dp),
        color = const(Color.Gray),
        minZoom = minZoom,
        //maxZoom = 16f
    )


    SymbolLayer(
        id = "valeur-fonciere-symbols",
        filter = all(
            eq(feature["type_local"].cast(), const(preferences.typeLogement.value), collator()),
            eq(feature["date_mutation"].cast<StringValue>().substring(0, 4), const(preferences.referenceYear), collator()),
        ),
        source = valeurFonciereSource,
        sourceLayer = "valeur_fonciere",
        minZoom = minZoom,

        iconImage = image(sellImage),
        iconAnchor = const(SymbolAnchor.Bottom),
        iconAllowOverlap = const(true),
        iconIgnorePlacement = const(true),

        onClick = { features ->
            Log.d("ARASH", features.toString())
            val items = features.map { feature ->
                val idMutation = feature.getStringProperty("id_mutation") ?: "-"
                val dateMutation = feature.getStringProperty("date_mutation") ?: "-"
                val numeroDisposition = feature.getStringProperty("numero_disposition") ?: "-"
                val natureMutation = feature.getStringProperty("nature_mutation") ?: "-"
                val valeurFonciere = feature.getStringProperty("valeur_fonciere") ?: "-"
                val adresseNumero = feature.getIntProperty("adresse_numero") ?: 0
                val adresseSuffixe = feature.getStringProperty("adresse_suffixe") ?: "-"
                val adresseNomVoie = feature.getStringProperty("adresse_nom_voie") ?: "-"
                val adresseCodeVoie = feature.getStringProperty("adresse_code_voie") ?: "-"
                val codePostal = feature.getStringProperty("code_postal") ?: "-"
                val nomCommune = feature.getStringProperty("nom_commune") ?: "-"
                val idParcelle = feature.getStringProperty("id_parcelle") ?: "-"
                val typeLocal = feature.getStringProperty("type_local") ?: "-"
                val surfaceReelleBati = feature.getStringProperty("surface_reelle_bati") ?: "-"
                val nombrePiecesPrincipales = feature.getIntProperty("nombre_pieces_principales") ?: 1
                val surfaceTerrain = feature.getIntProperty("surface_terrain") ?: 0
                MapViewModel.MarkerInfoItem(
                    id = idMutation,
                    title = "${(valeurFonciere.toDouble() / surfaceReelleBati.toDouble()).toInt()} €/m²",
                    data = listOf(
                        "$adresseNumero $adresseSuffixe $adresseNomVoie",
                        "$codePostal $nomCommune",
                        "Type local: $typeLocal",
                        "Date: $dateMutation",
                        "Valeur fonciere: $valeurFonciere",
                        "Surface batiment: $surfaceReelleBati",
                        "Nbr piece: $nombrePiecesPrincipales",
                        "Surface terrain: $surfaceTerrain",
                        "Id parcelle: $idParcelle",
                    )
                )
            }
            scope.launch {
                mapViewModel.updateMarkerInfo(
                    MapViewModel.MarkerInfo(
                        title = "Valeur Fonciere",
                        subtitle = "",
                        icon = R.drawable.euro_symbol_24px,
                        items = items
                    )
                )
                onMarkerClick()
            }

            ClickResult.Consume
        }
    )
}