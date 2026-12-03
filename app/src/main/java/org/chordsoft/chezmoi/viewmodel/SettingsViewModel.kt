package org.chordsoft.chezmoi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.R
import org.chordsoft.chezmoi.data.model.SelectItem
import org.chordsoft.chezmoi.data.sources.Layers
import org.chordsoft.chezmoi.data.sources.LayersSource
import org.chordsoft.chezmoi.data.sources.Markers
import org.chordsoft.chezmoi.data.sources.MarkersSource
import org.chordsoft.chezmoi.data.sources.MutableDataSetSource
import org.chordsoft.chezmoi.data.sources.Preferences
import org.chordsoft.chezmoi.data.sources.PreferencesSource
import org.chordsoft.chezmoi.data.sources.Statistics
import org.chordsoft.chezmoi.data.sources.StatisticsSource
import org.chordsoft.chezmoi.data.sources.Style
import org.chordsoft.chezmoi.data.sources.StyleSource
import org.chordsoft.chezmoi.data.sources.basicMapStyles

class SettingsViewModel(context: Context): ViewModel() {
    private val _layers: MutableDataSetSource<Layers> = LayersSource(context)
    val layers: StateFlow<Layers> =
        _layers.flow.map { it }
            .onStart { Layers() }
            .catch { Layers() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Layers()
            )

    suspend fun setLayers(layers: Layers) {
        _layers.set(layers)
    }

    private val _markers: MutableDataSetSource<Markers> = MarkersSource(context)
    val markers: StateFlow<Markers> =
        _markers.flow.map { it }
            .onStart { Markers() }
            .catch { Markers() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Markers()
            )

    suspend fun setMarkers(markers: Markers) {
        _markers.set(markers)
    }

    private val _style: MutableDataSetSource<Style> = StyleSource(context)
    val style: StateFlow<Style> =
        _style.flow.map { it }
            .onStart { Layers() }
            .catch { Layers() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Style()
            )
    suspend fun setStyle(newStyle: Style) {
        _style.set(newStyle)
    }

    private val _statistics: MutableDataSetSource<Statistics> = StatisticsSource(context)
    val statistics: StateFlow<Statistics> =
        _statistics.flow.map { it }
            .onStart { Statistics.None }
            .catch { Statistics.None }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Statistics.None
            )
    suspend fun setStatistics(newStatistics: Statistics) {
        _statistics.set(newStatistics)
    }

    private val _preferences: MutableDataSetSource<Preferences> = PreferencesSource(context)
    val preferences: StateFlow<Preferences> =
        _preferences.flow.map{ it }
            .onStart { Preferences() }
            .catch { Preferences() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = Preferences()
            )
    suspend fun setPreferences(newPreferences: Preferences) {
        _preferences.set(newPreferences)
    }

    val markerItems = listOf(
        SelectItem(
            name = "Rpls",
            icon = R.drawable.shield_with_house_24px,
            type = SelectItem.Type.Check,
            get = markers.map { it.rpls },
            set = { viewModelScope.launch { setMarkers(markers.value.copy(rpls = !markers.value.rpls))} }
        ),
        SelectItem(
            name = "Valeur Fonciere",
            icon = R.drawable.euro_symbol_24px,
            type = SelectItem.Type.Check,
            get = markers.map { it.valeurFonciere },
            set = { viewModelScope.launch { setMarkers(markers.value.copy(valeurFonciere = !markers.value.valeurFonciere))} }
        ),
    )

    val limitsItems = SelectItem(
        name = "Limites territoriales",
        icon = R.drawable.outdoor_garden_24px,
        childItems = listOf(
            SelectItem(
                name = "Limite Administrative",
                icon = R.drawable.location_city_24px,
                type = SelectItem.Type.Check,
                get = layers.map { it.limiteAdministrative },
                set = { viewModelScope.launch { setLayers(layers.value.copy(limiteAdministrative = !layers.value.limiteAdministrative))} },
            ),
            SelectItem(
                name = "Cadastre",
                icon = R.drawable.domain_24px,
                type = SelectItem.Type.Check,
                get = layers.map { it.cadastre },
                set = { viewModelScope.launch { setLayers(layers.value.copy(cadastre = !layers.value.cadastre))} },
            ),
        )
    )

    val risquesItems = SelectItem(
        name = "Risques et désagréments",
        icon = R.drawable.warning_24px,
        childItems = listOf(
            SelectItem(
                name = "Permis de construction",
                icon = R.drawable.approval_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.permis },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(permis = !markers.value.permis))} },
            ),
            SelectItem(
                name = "Lignes électriques haute tension",
                icon = R.drawable.bolt_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.powerLines },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(powerLines = !markers.value.powerLines))} },
            ),
            SelectItem(
                name = "Gazoduc",
                icon = R.drawable.valve_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.gas },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(gas = !markers.value.gas))} },
            ),
            SelectItem(
                name = "Installations industrielles",
                icon = R.drawable.factory_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.factories },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(factories = !markers.value.factories))} },
            ),
            SelectItem(
                name = "Sites pollués",
                icon = R.drawable.dangerous_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.pollution },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(pollution = !markers.value.pollution))} },
            ),
            SelectItem(
                name = "Quartiers prioritaires de la politique de la ville",
                icon = R.drawable.dangerous_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.renouvellement },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(renouvellement = !markers.value.renouvellement))} },
            ),
        )
    )

    val equipmentsItems = SelectItem(
        name = "Équipements",
        icon = R.drawable.flag_24px,
        childItems = listOf(
            SelectItem(
                name = "Éducation",
                icon = R.drawable.school_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.education },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(education = !markers.value.education))} },
                childItems = listOf(
                    SelectItem(
                        name = "École maternelle",
                        icon = R.drawable.school_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.preschool },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(preschool = !markers.value.educationMarkers.preschool))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "École primaire",
                        icon = R.drawable.school_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.primarySchool },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(primarySchool = !markers.value.educationMarkers.primarySchool))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "École élémentaire",
                        icon = R.drawable.school_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.elementarySchool },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(elementarySchool = !markers.value.educationMarkers.elementarySchool))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Collège",
                        icon = R.drawable.school_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.middleSchool },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(middleSchool = !markers.value.educationMarkers.middleSchool))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Lycée",
                        icon = R.drawable.school_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.highSchool },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(highSchool = !markers.value.educationMarkers.highSchool))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Crèche",
                        icon = R.drawable.child_care_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.daycare },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(daycare = !markers.value.educationMarkers.daycare))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Centre sociaux",
                        icon = R.drawable.child_hat_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.educationMarkers.childCenter },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(educationMarkers = markers.value.educationMarkers.copy(childCenter = !markers.value.educationMarkers.childCenter))
                                )
                            }
                        },
                    ),
                )
            ),
            SelectItem(
                name = "Lieux culturels",
                icon = R.drawable.account_balance_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.culture },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(culture = !markers.value.culture))} },
                childItems = listOf(
                    SelectItem(
                        name = "Bibliothèque et Librairie",
                        icon = R.drawable.book_ribbon_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.library },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(library = !markers.value.cultureMarkers.library))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Cinéma et Théâtre",
                        icon = R.drawable.theater_comedy_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.cinemaTheatre },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(cinemaTheatre = !markers.value.cultureMarkers.cinemaTheatre))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Musique",
                        icon = R.drawable.music_note_2_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.music },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(music = !markers.value.cultureMarkers.music))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Parc et jardin",
                        icon = R.drawable.park_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.park },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(park = !markers.value.cultureMarkers.park))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Musée",
                        icon = R.drawable.wall_art_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.museum },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(museum = !markers.value.cultureMarkers.museum))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Autre Centres",
                        icon = R.drawable.account_balance_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.cultureMarkers.center },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(cultureMarkers = markers.value.cultureMarkers.copy(center = !markers.value.cultureMarkers.center))
                                )
                            }
                        },
                    )
                )
            ),
            SelectItem(
                name = "Santé",
                icon = R.drawable.health_cross_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.health },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(health = !markers.value.health))} },
                childItems = listOf(
                    SelectItem(
                        name = "cabinet médical",
                        icon = R.drawable.stethoscope_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.practice },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(practice = !markers.value.healthMarkers.practice))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Pharmacie",
                        icon = R.drawable.local_pharmacy_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.pharmacy },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(pharmacy = !markers.value.healthMarkers.pharmacy))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Urgence",
                        icon = R.drawable.emergency_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.urgence },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(urgence = !markers.value.healthMarkers.urgence))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Centre médical",
                        icon = R.drawable.home_health_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.center },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(center = !markers.value.healthMarkers.center))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Dentiste",
                        icon = R.drawable.dentistry_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.dentist },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(dentist = !markers.value.healthMarkers.dentist))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "pédiatre",
                        icon = R.drawable.pediatrics_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.pediatrician },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(pediatrician = !markers.value.healthMarkers.pediatrician))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Maternité",
                        icon = R.drawable.pregnancy_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.maternity },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(maternity = !markers.value.healthMarkers.maternity))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Laboratoire",
                        icon = R.drawable.bloodtype_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.laboratory },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(laboratory = !markers.value.healthMarkers.laboratory))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Physiothérapie",
                        icon = R.drawable.physical_therapy_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.healthMarkers.physiotherapy },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(healthMarkers = markers.value.healthMarkers.copy(physiotherapy = !markers.value.healthMarkers.physiotherapy))
                                )
                            }
                        },
                    ),
                )
            ),
            SelectItem(
                name = "Sports",
                icon = R.drawable.directions_run_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.sports },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(sports = !markers.value.sports))} },
                childItems = listOf(
                    SelectItem(
                        name = "Sports nautiques",
                        icon = R.drawable.pool_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.water },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(water = !markers.value.sportsMarkers.water))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "tennis",
                        icon = R.drawable.sports_tennis_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.tennis },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(tennis = !markers.value.sportsMarkers.tennis))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Golf",
                        icon = R.drawable.golf_course_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.golf },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(golf = !markers.value.sportsMarkers.golf))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Sports de groupe",
                        icon = R.drawable.group_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.group },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(group = !markers.value.sportsMarkers.group))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Fitness",
                        icon = R.drawable.fitness_center_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.fitness },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(fitness = !markers.value.sportsMarkers.fitness))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Arts martiaux",
                        icon = R.drawable.sports_martial_arts_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.martial },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(martial = !markers.value.sportsMarkers.martial))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "ski",
                        icon = R.drawable.downhill_skiing_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.ski },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(ski = !markers.value.sportsMarkers.ski))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Sports sur glace",
                        icon = R.drawable.ice_skating_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.ice },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(ice = !markers.value.sportsMarkers.ice))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Activités de plein air",
                        icon = R.drawable.outdoor_garden_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.outdoor },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(outdoor = !markers.value.sportsMarkers.outdoor))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Race",
                        icon = R.drawable.sports_motorsports_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.track },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(track = !markers.value.sportsMarkers.track))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Velo",
                        icon = R.drawable.directions_bike_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.bicycle },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(bicycle = !markers.value.sportsMarkers.bicycle))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Skate",
                        icon = R.drawable.roller_skating_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.skate },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(skate = !markers.value.sportsMarkers.skate))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Boulodrome",
                        icon = R.drawable.circle_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.boules },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(boules = !markers.value.sportsMarkers.boules))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Bowling",
                        icon = R.drawable.sports_golf_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.bowling },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(bowling = !markers.value.sportsMarkers.bowling))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Autre Sports",
                        icon = R.drawable.directions_run_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.sportsMarkers.other },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(sportsMarkers = markers.value.sportsMarkers.copy(other = !markers.value.sportsMarkers.other))
                                )
                            }
                        },
                    ),
                )
            ),
            SelectItem(
                name = "Commerce",
                icon = R.drawable.shopping_bag_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.commerce },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(commerce = !markers.value.commerce))} },
                childItems = listOf(
                    SelectItem(
                        name = "Supermarché",
                        icon = R.drawable.shopping_cart_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.store },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(store = !markers.value.commerceMarkers.store))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Restaurant",
                        icon = R.drawable.restaurant_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.restaurant },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(restaurant = !markers.value.commerceMarkers.restaurant))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Boulangerie",
                        icon = R.drawable.bakery_dining_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.boulangerie },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(boulangerie = !markers.value.commerceMarkers.boulangerie))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Boucherie",
                        icon = R.drawable.yakitori_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.boucherie },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(boucherie = !markers.value.commerceMarkers.boucherie))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Fruits",
                        icon = R.drawable.nutrition_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.fruits },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(fruits = !markers.value.commerceMarkers.fruits))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Poissons",
                        icon = R.drawable.set_meal_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.fish },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(fish = !markers.value.commerceMarkers.fish))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Autres aliments",
                        icon = R.drawable.grocery_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.commerceMarkers.other },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(commerceMarkers = markers.value.commerceMarkers.copy(other = !markers.value.commerceMarkers.other))
                                )
                            }
                        },
                    ),
                )
            ),
            SelectItem(
                name = "Transport",
                icon = R.drawable.directions_car_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.transport },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(transport = !markers.value.transport))} },
                childItems = listOf(
                    SelectItem(
                        name = "Gare",
                        icon = R.drawable.train_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.transportMarkers.station },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(transportMarkers = markers.value.transportMarkers.copy(station = !markers.value.transportMarkers.station))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Taxi",
                        icon = R.drawable.local_taxi_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.transportMarkers.taxi },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(transportMarkers = markers.value.transportMarkers.copy(taxi = !markers.value.transportMarkers.taxi))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Station électrique",
                        icon = R.drawable.ev_station_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.transportMarkers.electricCharge },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(transportMarkers = markers.value.transportMarkers.copy(electricCharge = !markers.value.transportMarkers.electricCharge))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Station-service",
                        icon = R.drawable.local_gas_station_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.transportMarkers.gasStation },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(transportMarkers = markers.value.transportMarkers.copy(gasStation = !markers.value.transportMarkers.gasStation))
                                )
                            }
                        },
                    ),
                )
            ),
            SelectItem(
                name = "Services publics",
                icon = R.drawable.business_center_24px,
                type = SelectItem.Type.Check,
                get = markers.map { it.publicService },
                set = { viewModelScope.launch { setMarkers(markers.value.copy(publicService = !markers.value.publicService))} },
                childItems = listOf(
                    SelectItem(
                        name = "Police",
                        icon = R.drawable.local_police_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.publicServiceMarkers.police },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(publicServiceMarkers = markers.value.publicServiceMarkers.copy(police = !markers.value.publicServiceMarkers.police))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Administration",
                        icon = R.drawable.corporate_fare_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.publicServiceMarkers.admin },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(publicServiceMarkers = markers.value.publicServiceMarkers.copy(admin = !markers.value.publicServiceMarkers.admin))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Poste",
                        icon = R.drawable.local_post_office_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.publicServiceMarkers.post },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(publicServiceMarkers = markers.value.publicServiceMarkers.copy(post = !markers.value.publicServiceMarkers.post))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "Banque",
                        icon = R.drawable.savings_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.publicServiceMarkers.bank },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(publicServiceMarkers = markers.value.publicServiceMarkers.copy(bank = !markers.value.publicServiceMarkers.bank))
                                )
                            }
                        },
                    ),
                    SelectItem(
                        name = "déchèterie",
                        icon = R.drawable.recycling_24px,
                        type = SelectItem.Type.Check,
                        get = markers.map { it.publicServiceMarkers.wasteDisposal },
                        set = {
                            viewModelScope.launch {
                                setMarkers(
                                    markers.value.copy(publicServiceMarkers = markers.value.publicServiceMarkers.copy(wasteDisposal = !markers.value.publicServiceMarkers.wasteDisposal))
                                )
                            }
                        },
                    ),
                )
            ),
        )
    )

    val statisticsItems = SelectItem(
        name = "Statistiques",
        icon = R.drawable.area_chart_24px,
        childItems = listOf(
            SelectItem(
                name = "aucun",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.None },
                set = { viewModelScope.launch { setStatistics(Statistics.None) }}
            ),
            SelectItem(
                name = "sécurité",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.Safety },
                set = { viewModelScope.launch { setStatistics(Statistics.Safety) }}
            ),
            SelectItem(
                name = "pauvreté",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.Poverty },
                set = { viewModelScope.launch { setStatistics(Statistics.Poverty) }}
            ),
            SelectItem(
                name = "population",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.Population },
                set = { viewModelScope.launch { setStatistics(Statistics.Population) }}
            ),
            SelectItem(
                name = "valeur fonciere",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.ValeurFonciere },
                set = { viewModelScope.launch { setStatistics(Statistics.ValeurFonciere) }}
            ),
            SelectItem(
                name = "qualité de l'eau",
                icon = 0,
                type = SelectItem.Type.Radio,
                get = statistics.map{ it == Statistics.WaterQuality },
                set = { viewModelScope.launch { setStatistics(Statistics.WaterQuality) }}
            )
        )
    )

    val mapStyles = basicMapStyles.map { (name, basicStyle) ->
        SelectItem(
            name = name,
            icon = when (name) {
                "liberty" -> R.drawable.liberty
                "ign" -> R.drawable.ign
                "osm" -> R.drawable.osm
                "aerienne" -> R.drawable.aerial
                else -> R.drawable.osm
            },
            set = { viewModelScope.launch { setStyle(basicStyle) }},
            get = style.map{ basicStyle.name == it.name }
        )
    }

    companion object {
        fun factory(context: Context) = viewModelFactory {
            initializer {
                SettingsViewModel(context)
            }
        }
    }
}