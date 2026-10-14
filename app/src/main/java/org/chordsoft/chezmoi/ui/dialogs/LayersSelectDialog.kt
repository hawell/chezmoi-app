package org.chordsoft.chezmoi.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.data.sources.Statistics
import org.chordsoft.chezmoi.data.sources.basicMapStyles
import org.chordsoft.chezmoi.viewmodel.SettingsViewModel

data class SelectItem(
    val name: String,
    val icon: Int,
    val get: () -> Boolean = { false },
    val set: () -> Unit = {},
    val selectable: Boolean = true,
    val childItems: List<SelectItem> = emptyList()
)

@Composable
fun LayersSelectDialog(
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentStyle by settingsViewModel.style.collectAsStateWithLifecycle()
    val activeStatistics by settingsViewModel.statistics.collectAsStateWithLifecycle()
    val layers by settingsViewModel.layers.collectAsStateWithLifecycle()
    val markers by settingsViewModel.markers.collectAsStateWithLifecycle()

    val contours = listOf(
        SelectItem(
            name = "Limite Administrative",
            icon = R.drawable.location_city_24px,
            get = { layers.limiteAdministrative },
            set = { scope.launch { settingsViewModel.setLayers(layers.copy(limiteAdministrative = !layers.limiteAdministrative))} },
        ),
        SelectItem(
            name = "Cadastre",
            icon = R.drawable.domain_24px,
            get = { layers.cadastre },
            set = { scope.launch { settingsViewModel.setLayers(layers.copy(cadastre = !layers.cadastre))} },
        ),
    )
    val risques = listOf(
        SelectItem(
            name = "Permis de construction",
            icon = R.drawable.approval_24px,
            get = { markers.permis },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(permis = !markers.permis))} },
        ),
        SelectItem(
            name = "Lignes électriques haute tension",
            icon = R.drawable.bolt_24px,
            get = { markers.powerLines },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(powerLines = !markers.powerLines))} },
        ),
        SelectItem(
            name = "Gazoduc",
            icon = R.drawable.valve_24px,
            get = { markers.gas },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(gas = !markers.gas))} },
        ),
        SelectItem(
            name = "Installations industrielles",
            icon = R.drawable.factory_24px,
            get = { markers.factories },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(factories = !markers.factories))} },
        ),
        SelectItem(
            name = "Sites pollués",
            icon = R.drawable.dangerous_24px,
            get = { markers.pollution },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(pollution = !markers.pollution))} },
        ),
    )

    val equipments = listOf(
        SelectItem(
            name = "Éducation",
            icon = R.drawable.school_24px,
            get = { markers.education },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(education = !markers.education))} },
            childItems = listOf(
                SelectItem(
                    name = "École maternelle",
                    icon = R.drawable.school_24px,
                    get = { markers.educationMarkers.preschool },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(preschool = !markers.educationMarkers.preschool))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "École primaire",
                    icon = R.drawable.school_24px,
                    get = { markers.educationMarkers.primarySchool },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(primarySchool = !markers.educationMarkers.primarySchool))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "École élémentaire",
                    icon = R.drawable.school_24px,
                    get = { markers.educationMarkers.elementarySchool },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(elementarySchool = !markers.educationMarkers.elementarySchool))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Collège",
                    icon = R.drawable.school_24px,
                    get = { markers.educationMarkers.middleSchool },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(middleSchool = !markers.educationMarkers.middleSchool))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Lycée",
                    icon = R.drawable.school_24px,
                    get = { markers.educationMarkers.highSchool },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(highSchool = !markers.educationMarkers.highSchool))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Crèche",
                    icon = R.drawable.child_care_24px,
                    get = { markers.educationMarkers.daycare },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(daycare = !markers.educationMarkers.daycare))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Centre sociaux",
                    icon = R.drawable.child_hat_24px,
                    get = { markers.educationMarkers.childCenter },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(educationMarkers = markers.educationMarkers.copy(childCenter = !markers.educationMarkers.childCenter))
                            )
                        }
                    },
                ),
            )
        ),
        SelectItem(
            name = "Lieux culturels",
            icon = R.drawable.account_balance_24px,
            get = { markers.culture },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(culture = !markers.culture))} },
            childItems = listOf(
                SelectItem(
                    name = "Bibliothèque et Librairie",
                    icon = R.drawable.book_ribbon_24px,
                    get = { markers.cultureMarkers.library },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(library = !markers.cultureMarkers.library))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Cinéma et Théâtre",
                    icon = R.drawable.theater_comedy_24px,
                    get = { markers.cultureMarkers.cinemaTheatre },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(cinemaTheatre = !markers.cultureMarkers.cinemaTheatre))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Musique",
                    icon = R.drawable.music_note_2_24px,
                    get = { markers.cultureMarkers.music },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(music = !markers.cultureMarkers.music))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Parc et jardin",
                    icon = R.drawable.park_24px,
                    get = { markers.cultureMarkers.park },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(park = !markers.cultureMarkers.park))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Musée",
                    icon = R.drawable.wall_art_24px,
                    get = { markers.cultureMarkers.museum },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(museum = !markers.cultureMarkers.museum))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Autre Centres",
                    icon = R.drawable.account_balance_24px,
                    get = { markers.cultureMarkers.center },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(cultureMarkers = markers.cultureMarkers.copy(center = !markers.cultureMarkers.center))
                            )
                        }
                    },
                )
            )
        ),
        SelectItem(
            name = "Santé",
            icon = R.drawable.health_cross_24px,
            get = { markers.health },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(health = !markers.health))} },
            childItems = listOf(
                SelectItem(
                    name = "cabinet médical",
                    icon = R.drawable.stethoscope_24px,
                    get = { markers.healthMarkers.practice },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(practice = !markers.healthMarkers.practice))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Pharmacie",
                    icon = R.drawable.local_pharmacy_24px,
                    get = { markers.healthMarkers.pharmacy },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(pharmacy = !markers.healthMarkers.pharmacy))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Urgence",
                    icon = R.drawable.emergency_24px,
                    get = { markers.healthMarkers.urgence },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(urgence = !markers.healthMarkers.urgence))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Centre médical",
                    icon = R.drawable.home_health_24px,
                    get = { markers.healthMarkers.center },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(center = !markers.healthMarkers.center))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Dentiste",
                    icon = R.drawable.dentistry_24px,
                    get = { markers.healthMarkers.dentist },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(dentist = !markers.healthMarkers.dentist))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "pédiatre",
                    icon = R.drawable.pediatrics_24px,
                    get = { markers.healthMarkers.pediatrician },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(pediatrician = !markers.healthMarkers.pediatrician))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Maternité",
                    icon = R.drawable.pregnancy_24px,
                    get = { markers.healthMarkers.maternity },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(maternity = !markers.healthMarkers.maternity))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Laboratoire",
                    icon = R.drawable.bloodtype_24px,
                    get = { markers.healthMarkers.laboratory },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(laboratory = !markers.healthMarkers.laboratory))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Physiothérapie",
                    icon = R.drawable.physical_therapy_24px,
                    get = { markers.healthMarkers.physiotherapy },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(healthMarkers = markers.healthMarkers.copy(physiotherapy = !markers.healthMarkers.physiotherapy))
                            )
                        }
                    },
                ),
            )
        ),
        SelectItem(
            name = "Sports",
            icon = R.drawable.directions_run_24px,
            get = { markers.sports },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(sports = !markers.sports))} },
            childItems = listOf(
                SelectItem(
                    name = "Sports nautiques",
                    icon = R.drawable.pool_24px,
                    get = { markers.sportsMarkers.water },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(water = !markers.sportsMarkers.water))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "tennis",
                    icon = R.drawable.sports_tennis_24px,
                    get = { markers.sportsMarkers.tennis },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(tennis = !markers.sportsMarkers.tennis))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Golf",
                    icon = R.drawable.golf_course_24px,
                    get = { markers.sportsMarkers.golf },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(golf = !markers.sportsMarkers.golf))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Sports de groupe",
                    icon = R.drawable.group_24px,
                    get = { markers.sportsMarkers.group },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(group = !markers.sportsMarkers.group))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Fitness",
                    icon = R.drawable.fitness_center_24px,
                    get = { markers.sportsMarkers.fitness },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(fitness = !markers.sportsMarkers.fitness))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Arts martiaux",
                    icon = R.drawable.sports_martial_arts_24px,
                    get = { markers.sportsMarkers.martial },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(martial = !markers.sportsMarkers.martial))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "ski",
                    icon = R.drawable.downhill_skiing_24px,
                    get = { markers.sportsMarkers.ski },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(ski = !markers.sportsMarkers.ski))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Sports sur glace",
                    icon = R.drawable.ice_skating_24px,
                    get = { markers.sportsMarkers.ice },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(ice = !markers.sportsMarkers.ice))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Activités de plein air",
                    icon = R.drawable.outdoor_garden_24px,
                    get = { markers.sportsMarkers.outdoor },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(outdoor = !markers.sportsMarkers.outdoor))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Race",
                    icon = R.drawable.sports_motorsports_24px,
                    get = { markers.sportsMarkers.track },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(track = !markers.sportsMarkers.track))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Velo",
                    icon = R.drawable.directions_bike_24px,
                    get = { markers.sportsMarkers.bicycle },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(bicycle = !markers.sportsMarkers.bicycle))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Skate",
                    icon = R.drawable.roller_skating_24px,
                    get = { markers.sportsMarkers.skate },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(skate = !markers.sportsMarkers.skate))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Boulodrome",
                    icon = R.drawable.circle_24px,
                    get = { markers.sportsMarkers.boules },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(boules = !markers.sportsMarkers.boules))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Bowling",
                    icon = R.drawable.sports_golf_24px,
                    get = { markers.sportsMarkers.bowling },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(bowling = !markers.sportsMarkers.bowling))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Autre Sports",
                    icon = R.drawable.directions_run_24px,
                    get = { markers.sportsMarkers.other },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(sportsMarkers = markers.sportsMarkers.copy(other = !markers.sportsMarkers.other))
                            )
                        }
                    },
                ),
            )
        ),
        SelectItem(
            name = "Commerce",
            icon = R.drawable.shopping_bag_24px,
            get = { markers.commerce },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(commerce = !markers.commerce))} },
            childItems = listOf(
                SelectItem(
                    name = "Supermarché",
                    icon = R.drawable.shopping_cart_24px,
                    get = { markers.commerceMarkers.store },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(store = !markers.commerceMarkers.store))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Restaurant",
                    icon = R.drawable.restaurant_24px,
                    get = { markers.commerceMarkers.restaurant },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(restaurant = !markers.commerceMarkers.restaurant))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Boulangerie",
                    icon = R.drawable.bakery_dining_24px,
                    get = { markers.commerceMarkers.boulangerie },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(boulangerie = !markers.commerceMarkers.boulangerie))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Boucherie",
                    icon = R.drawable.yakitori_24px,
                    get = { markers.commerceMarkers.boucherie },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(boucherie = !markers.commerceMarkers.boucherie))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Fruits",
                    icon = R.drawable.nutrition_24px,
                    get = { markers.commerceMarkers.fruits },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(fruits = !markers.commerceMarkers.fruits))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Poissons",
                    icon = R.drawable.set_meal_24px,
                    get = { markers.commerceMarkers.fish },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(fish = !markers.commerceMarkers.fish))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Autres aliments",
                    icon = R.drawable.grocery_24px,
                    get = { markers.commerceMarkers.other },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(commerceMarkers = markers.commerceMarkers.copy(other = !markers.commerceMarkers.other))
                            )
                        }
                    },
                ),
            )
        ),
        SelectItem(
            name = "Transport",
            icon = R.drawable.directions_car_24px,
            get = { markers.transport },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(transport = !markers.transport))} },
            childItems = listOf(
                SelectItem(
                    name = "Gare",
                    icon = R.drawable.train_24px,
                    get = { markers.transportMarkers.station },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(transportMarkers = markers.transportMarkers.copy(station = !markers.transportMarkers.station))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Taxi",
                    icon = R.drawable.local_taxi_24px,
                    get = { markers.transportMarkers.taxi },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(transportMarkers = markers.transportMarkers.copy(taxi = !markers.transportMarkers.taxi))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Station électrique",
                    icon = R.drawable.ev_station_24px,
                    get = { markers.transportMarkers.electricCharge },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(transportMarkers = markers.transportMarkers.copy(electricCharge = !markers.transportMarkers.electricCharge))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Station-service",
                    icon = R.drawable.local_gas_station_24px,
                    get = { markers.transportMarkers.gasStation },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(transportMarkers = markers.transportMarkers.copy(gasStation = !markers.transportMarkers.gasStation))
                            )
                        }
                    },
                ),
            )
        ),
        SelectItem(
            name = "Services publics",
            icon = R.drawable.business_center_24px,
            get = { markers.publicService },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(publicService = !markers.publicService))} },
            childItems = listOf(
                SelectItem(
                    name = "Police",
                    icon = R.drawable.local_police_24px,
                    get = { markers.publicServiceMarkers.police },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(publicServiceMarkers = markers.publicServiceMarkers.copy(police = !markers.publicServiceMarkers.police))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Administration",
                    icon = R.drawable.corporate_fare_24px,
                    get = { markers.publicServiceMarkers.admin },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(publicServiceMarkers = markers.publicServiceMarkers.copy(admin = !markers.publicServiceMarkers.admin))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Poste",
                    icon = R.drawable.local_post_office_24px,
                    get = { markers.publicServiceMarkers.post },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(publicServiceMarkers = markers.publicServiceMarkers.copy(post = !markers.publicServiceMarkers.post))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "Banque",
                    icon = R.drawable.savings_24px,
                    get = { markers.publicServiceMarkers.bank },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(publicServiceMarkers = markers.publicServiceMarkers.copy(bank = !markers.publicServiceMarkers.bank))
                            )
                        }
                    },
                ),
                SelectItem(
                    name = "déchèterie",
                    icon = R.drawable.recycling_24px,
                    get = { markers.publicServiceMarkers.wasteDisposal },
                    set = {
                        scope.launch {
                            settingsViewModel.setMarkers(
                                markers.copy(publicServiceMarkers = markers.publicServiceMarkers.copy(wasteDisposal = !markers.publicServiceMarkers.wasteDisposal))
                            )
                        }
                    },
                ),
            )
        ),
    )

    val markerItems = listOf(
        SelectItem(
            name = "Rpls",
            icon = R.drawable.shield_with_house_24px,
            get = { markers.rpls },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(rpls = !markers.rpls))} }
        ),
        SelectItem(
            name = "Valeur Fonciere",
            icon = R.drawable.euro_symbol_24px,
            get = { markers.valeurFonciere },
            set = { scope.launch { settingsViewModel.setMarkers(markers.copy(valeurFonciere = !markers.valeurFonciere))} }
        ),
    )
    val mapStyles = basicMapStyles.map { (name, style) ->
        SelectItem(
            name = name,
            icon = when (name) {
                "liberty" -> R.drawable.liberty
                "ign" -> R.drawable.ign
                "osm" -> R.drawable.osm
                "aerienne" -> R.drawable.aerial
                else -> R.drawable.osm
            },
            set = { scope.launch { settingsViewModel.setStyle(style) }},
            get = { style.name == currentStyle.name }
        )
    }
    val statistics = listOf(
        SelectItem(
            name = "aucun",
            icon = 0,
            get = { activeStatistics == Statistics.None },
            set = { scope.launch { settingsViewModel.setStatistics(Statistics.None) }}
        ),
        SelectItem(
            name = "pauvreté",
            icon = 0,
            get = { activeStatistics == Statistics.Poverty },
            set = { scope.launch { settingsViewModel.setStatistics(Statistics.Poverty) }}
        ),
        SelectItem(
            name = "population",
            icon = 0,
            get = { activeStatistics == Statistics.Population },
            set = { scope.launch { settingsViewModel.setStatistics(Statistics.Population) }}
        )
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().verticalScroll(state = rememberScrollState())
            ) {
                SelectableImageRow(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    items = mapStyles
                )
                markerItems.forEach { item ->
                    MarkerToggle(item)
                }
                ToggleGroup(
                    title = "limites territoriales",
                    icon = R.drawable.outdoor_garden_24px,
                    items = contours
                )
                ToggleGroup(
                    "Équipements",
                    icon = R.drawable.flag_24px,
                    items = equipments
                )
                ToggleGroup(
                    title = "Risques et désagréments",
                    icon = R.drawable.warning_24px,
                    items = risques
                )
                SelectGroup(
                    title = "Statistiques",
                    icon = R.drawable.area_chart_24px,
                    items = statistics
                )
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MarkerToggle(item: SelectItem) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = item.get(),
                modifier = Modifier.align(Alignment.CenterVertically),
                onCheckedChange = {
                    item.set()
                }
            )
            Icon(
                imageVector = ImageVector.vectorResource(item.icon),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            Spacer(Modifier.weight(1f))
            if (item.childItems.isNotEmpty()){
                IconButton(
                    modifier = Modifier.padding(end = 8.dp).align(Alignment.CenterVertically),
                    onClick = { expanded = !expanded}) {
                    Icon(
                        imageVector = ImageVector.vectorResource(
                            if (expanded) {
                                R.drawable.arrow_drop_up_24px
                            } else {
                                R.drawable.arrow_drop_down_24px
                            }
                        ),
                        contentDescription = if (expanded) {
                            "Collapse ${item.name}"
                        } else {
                            "Expand ${item.name}"
                        },
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp)
            ) {
                item.childItems.forEach { item ->
                    MarkerToggle(item)
                }
            }
        }
    }
}

@Composable
fun SelectGroup(
    title: String,
    icon: Int,
    items: List<SelectItem>
) {
    var expanded by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Clickable group header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.padding(
                    end = 8.dp,
                    start = 8.dp
                ),
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = title
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = ImageVector.vectorResource(if (expanded) {
                    R.drawable.arrow_drop_up_24px
                } else {
                    R.drawable.arrow_drop_down_24px
                }),
                contentDescription = if (expanded) {
                    "Collapse $title"
                } else {
                    "Expand $title"
                },
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Expandable list
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp)
            ) {
                items.forEach { item ->
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = item.get(),
                            onClick = {
                                item.set()
                            }
                        )

                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToggleGroup(
    title: String,
    icon: Int,
    items: List<SelectItem>
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Clickable group header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.padding(
                    end = 8.dp,
                    start = 8.dp
                ),
                imageVector = ImageVector.vectorResource(icon),
                contentDescription = title
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = ImageVector.vectorResource(if (expanded) {
                    R.drawable.arrow_drop_up_24px
                } else {
                    R.drawable.arrow_drop_down_24px
                }),
                contentDescription = if (expanded) {
                    "Collapse $title"
                } else {
                    "Expand $title"
                },
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        // Expandable toggle list
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp)
            ) {
                items.forEach { item ->
                    MarkerToggle(item)
                }
            }
        }
    }
}

@Composable
fun SelectableImageRow(
    items: List<SelectItem>,
    modifier: Modifier = Modifier,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.padding(
                    end = 8.dp,
                    start = 8.dp
                ),
                imageVector = ImageVector.vectorResource(R.drawable.map_24px),
                contentDescription = "style de carte"
            )

            Text(
                text = "Style de carte",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
        }

        LazyRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(4.dp)
        ) {
            itemsIndexed(items) { index, item ->
                val isSelected = item.get()

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = item.icon),
                        contentDescription = "Image ${index + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(
                                width = if (isSelected) 4.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(4.dp),
                            )
                            .clickable {
                                item.set()
                            }

                    )
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}