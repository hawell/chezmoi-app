package org.chordsoft.chezmoi.ui.layers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.ui.components.createCircleBitmap
import org.chordsoft.chezmoi.viewmodel.MapViewModel
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel
import org.maplibre.compose.expressions.dsl.and
import org.maplibre.compose.expressions.dsl.collator
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.format
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.expressions.dsl.span
import org.maplibre.compose.expressions.dsl.textOffset
import org.maplibre.compose.expressions.value.SymbolAnchor
import org.maplibre.compose.expressions.value.TextJustify
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MapState
import org.maplibre.compose.sources.VectorTileSource
import org.maplibre.spatialk.geojson.Feature.Companion.getStringProperty

@Composable
fun EquipmentsLayer(
    visible: Boolean,
    mapState: MapState,
    sources:  Map<String, VectorTileSource>,
    mapViewModel: MapViewModel,
    settingsViewModel: SettingsViewModel,
    onMarkerClick: () -> Unit
) {
    if (!visible) return
    val style by settingsViewModel.style.collectAsStateWithLifecycle()
    val markers by settingsViewModel.markers.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val equipmentsSource = sources["equipments"]!!
    val cultureSource = sources["culture"]!!

    data class EquipmentLayer(
        val category: String,
        val subCategory: String,
        val image: ImageBitmap,
        val source: VectorTileSource,
        val layer: String,
        val enabled: Boolean,
        val title: String,
        val icon: Int
    )
    val equipmentLayers = listOf(
        EquipmentLayer(
            category = "culture",
            subCategory = "library",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.book_ribbon_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.library,
            title = "Bibliothèque",
            icon = R.drawable.book_ribbon_24px,
        ),
        EquipmentLayer(
            category = "culture",
            subCategory = "cinema",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.theater_comedy_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.cinemaTheatre,
            title = "Cinéma",
            icon = R.drawable.theater_comedy_24px
        ),
        EquipmentLayer(
            category = "culture",
            subCategory = "music",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.music_note_2_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.music,
            title = "Musique",
            icon = R.drawable.music_note_2_24px,
        ),
        EquipmentLayer(
            category = "culture",
            subCategory = "park",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.park_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.park,
            title = "Parc",
            icon = R.drawable.park_24px,
        ),
        EquipmentLayer(
            category = "culture",
            subCategory = "museum",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.wall_art_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.museum,
            title = "Musée",
            icon = R.drawable.wall_art_24px,
        ),
        EquipmentLayer(
            category = "culture",
            subCategory = "center",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_pink,
                    iconRes = R.drawable.account_balance_24px,
                ).asImageBitmap()
            },
            source = cultureSource,
            layer = "equipements_culturels",
            enabled = markers.culture && markers.cultureMarkers.center,
            title = "Centre",
            icon = R.drawable.account_balance_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "store",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.shopping_cart_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.store,
            title = "Marché",
            icon = R.drawable.shopping_cart_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "restaurant",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.restaurant_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.restaurant,
            title = "Restaurant",
            icon = R.drawable.restaurant_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "boulangerie",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.bakery_dining_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.boulangerie,
            title = "Boulangerie",
            icon = R.drawable.bakery_dining_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "boucherie",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.yakitori_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.boucherie,
            title = "Boucherie",
            icon = R.drawable.yakitori_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "fruits",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.set_meal_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.fish,
            title = "Fruits",
            icon = R.drawable.set_meal_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "fish",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.set_meal_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.fish,
            title = "Poissons",
            icon = R.drawable.set_meal_24px,
        ),
        EquipmentLayer(
            category = "commerce",
            subCategory = "other food",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_orange,
                    iconRes = R.drawable.grocery_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.commerce && markers.commerceMarkers.other,
            title = "Aliments",
            icon = R.drawable.grocery_24px,
        ),
        EquipmentLayer(
            category = "transport",
            subCategory = "station",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_purple,
                    iconRes = R.drawable.train_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.transport && markers.transportMarkers.station,
            title = "Gare",
            icon = R.drawable.train_24px,
        ),
        EquipmentLayer(
            category = "transport",
            subCategory = "taxi",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_purple,
                    iconRes = R.drawable.local_taxi_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.transport && markers.transportMarkers.taxi,
            title = "Taxi",
            icon = R.drawable.local_taxi_24px,
        ),
        EquipmentLayer(
            category = "transport",
            subCategory = "electric charge",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_purple,
                    iconRes = R.drawable.ev_station_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.transport && markers.transportMarkers.electricCharge,
            title = "Station électriaue",
            icon = R.drawable.ev_station_24px,
        ),
        EquipmentLayer(
            category = "transport",
            subCategory = "gas station",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_purple,
                    iconRes = R.drawable.local_gas_station_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.transport && markers.transportMarkers.gasStation,
            title = "Station-service",
            icon = R.drawable.local_gas_station_24px,
        ),
        EquipmentLayer(
            category = "public service",
            subCategory = "police",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_teal,
                    iconRes = R.drawable.local_police_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.publicService && markers.publicServiceMarkers.police,
            title = "Police",
            icon = R.drawable.local_police_24px,
        ),
        EquipmentLayer(
            category = "public service",
            subCategory = "admin",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_teal,
                    iconRes = R.drawable.corporate_fare_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.publicService && markers.publicServiceMarkers.admin,
            title = "Administration",
            icon = R.drawable.corporate_fare_24px,
        ),
        EquipmentLayer(
            category = "public service",
            subCategory = "waste disposal",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_teal,
                    iconRes = R.drawable.recycling_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.publicService && markers.publicServiceMarkers.wasteDisposal,
            title = "Déchèterie",
            icon = R.drawable.recycling_24px,
        ),
        EquipmentLayer(
            category = "public service",
            subCategory = "post",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_teal,
                    iconRes = R.drawable.local_post_office_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.publicService && markers.publicServiceMarkers.post,
            title = "Post",
            icon = R.drawable.local_post_office_24px,
        ),
        EquipmentLayer(
            category = "public service",
            subCategory = "bank",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_teal,
                    iconRes = R.drawable.savings_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.publicService && markers.publicServiceMarkers.bank,
            title = "Banque",
            icon = R.drawable.savings_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "preschool",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.school_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.preschool,
            title = "École maternelle",
            icon = R.drawable.school_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "primary school",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.school_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.primarySchool,
            title = "École primaire",
            icon = R.drawable.school_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "elementary school",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.school_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.elementarySchool,
            title = "École élémentaire",
            icon = R.drawable.school_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "middle school",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.school_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.middleSchool,
            title = "Collège",
            icon = R.drawable.school_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "high school",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.school_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.highSchool,
            title = "Lycée",
            icon = R.drawable.school_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "care",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.child_care_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.daycare,
            title = "Crèche",
            icon = R.drawable.child_care_24px,
        ),
        EquipmentLayer(
            category = "education",
            subCategory = "child center",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_blue,
                    iconRes = R.drawable.child_hat_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.education && markers.educationMarkers.childCenter,
            title = "Centre socieux",
            icon = R.drawable.child_hat_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "practice",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.stethoscope_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.practice,
            title = "Cabinet médical",
            icon = R.drawable.stethoscope_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "pharmacy",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.local_pharmacy_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.pharmacy,
            title = "Pharmacie",
            icon = R.drawable.local_pharmacy_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "urgence",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.emergency_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.urgence,
            title = "Urgence",
            icon = R.drawable.emergency_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "center",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.home_health_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.center,
            title = "Centre médical",
            icon = R.drawable.home_health_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "dentist",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.dentistry_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.dentist,
            title = "Dentiste",
            icon = R.drawable.dentistry_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "pediatrician",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.pediatrics_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.pediatrician,
            title = "pédiatre",
            icon = R.drawable.pediatrics_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "maternity",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.pregnancy_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.maternity,
            title = "Maternité",
            icon = R.drawable.pregnancy_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "laboratory",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.bloodtype_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.laboratory,
            title = "Laboratoire",
            icon = R.drawable.bloodtype_24px,
        ),
        EquipmentLayer(
            category = "health",
            subCategory = "physiotherapy",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_red,
                    iconRes = R.drawable.physical_therapy_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.health && markers.healthMarkers.physiotherapy,
            title = "Physiothérapie",
            icon = R.drawable.physical_therapy_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "water",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.pool_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.water,
            title = "Sports nautiques",
            icon = R.drawable.pool_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "tennis",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.sports_tennis_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.tennis,
            title = "Tennis",
            icon = R.drawable.sports_tennis_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "golf",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.golf_course_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.golf,
            title = "Golf",
            icon = R.drawable.golf_course_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "ball",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.group_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.group,
            title = "Sports de groupe",
            icon = R.drawable.group_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "fitness",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.fitness_center_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.fitness,
            title = "Fitness",
            icon = R.drawable.fitness_center_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "martial arts",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.sports_martial_arts_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.martial,
            title = "Arts martiaux",
            icon = R.drawable.sports_martial_arts_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "ski",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.downhill_skiing_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.ski,
            title = "ski",
            icon = R.drawable.downhill_skiing_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "ice",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.ice_skating_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.ice,
            title = "Sports sur glace",
            icon = R.drawable.ice_skating_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "outdoor",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.nature_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.outdoor,
            title = "Activités de plein air",
            icon = R.drawable.outdoor_garden_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "track",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.sports_motorsports_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.track,
            title = "Race",
            icon = R.drawable.sports_motorsports_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "bicycle",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.directions_bike_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.bicycle,
            title = "Velo",
            icon = R.drawable.directions_bike_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "skate",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.roller_skating_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.skate,
            title = "Skate",
            icon = R.drawable.roller_skating_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "boules",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.circle_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.boules,
            title = "Boulodrome",
            icon = R.drawable.circle_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "bowling",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.sports_golf_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.bowling,
            title = "Bowling",
            icon = R.drawable.sports_golf_24px,
        ),
        EquipmentLayer(
            category = "sports",
            subCategory = "other sports",
            image = remember {
                createCircleBitmap(
                    context = context,
                    pinRes = R.drawable.ic_circle_green,
                    iconRes = R.drawable.directions_run_24px,
                ).asImageBitmap()
            },
            source = equipmentsSource,
            layer = "equipments",
            enabled = markers.sports && markers.sportsMarkers.other,
            title = "Autre Sports",
            icon = R.drawable.directions_run_24px,
        ),
    )

    equipmentLayers.forEach { layer ->
        SymbolLayer(
            id = "equipments-${layer.category}-${layer.subCategory}",
            visible = layer.enabled,
            source = layer.source,
            sourceLayer = layer.layer,
            minZoom = 13f,
            filter = eq(feature["category"].cast(), const(layer.category), collator())
                .and(eq(feature["sub_category"].cast(), const(layer.subCategory), collator())),
            iconImage = image(layer.image),
            iconAllowOverlap = const(true),
            iconIgnorePlacement = const(true),

            textField = format(span(feature["name"].cast())),
            textFont = const(
                listOf(style.textFont)
            ),
            textColor = const(Color.Black),
            textSize = const(10.sp),
            textJustify = const(TextJustify.Center),
            textAnchor = const(SymbolAnchor.Top),
            textOffset = textOffset(0.em, 1.5.em),
            textAllowOverlap = const(false),
            textIgnorePlacement = const(false),
            textOptional = const(true),
            textOpacity = const(1f),
            onClick = { features ->
                val value = listOf(
                    "Nom: ${features[0].getStringProperty("name") ?: "-"}",
                )
                mapViewModel.updateMarkerInfo(MapViewModel.MarkerInfo(
                    title = layer.title,
                    icon = layer.icon,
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
}