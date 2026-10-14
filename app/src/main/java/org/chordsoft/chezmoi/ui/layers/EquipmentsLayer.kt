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
        val markerType: MapViewModel.MarkerType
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Culture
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Commerce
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
            markerType = MapViewModel.MarkerType.Transport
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
            markerType = MapViewModel.MarkerType.Transport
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
            markerType = MapViewModel.MarkerType.Transport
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
            markerType = MapViewModel.MarkerType.Transport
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
            markerType = MapViewModel.MarkerType.PublicService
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
            markerType = MapViewModel.MarkerType.PublicService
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
            markerType = MapViewModel.MarkerType.PublicService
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
            markerType = MapViewModel.MarkerType.PublicService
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
            markerType = MapViewModel.MarkerType.PublicService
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Education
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Health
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
            markerType = MapViewModel.MarkerType.Sports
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
                    "Nom: ${features[0].properties?.get("name")}",
                )
                mapViewModel.updateMarkerInfo(MapViewModel.MarkerInfo(
                    type = layer.markerType,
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