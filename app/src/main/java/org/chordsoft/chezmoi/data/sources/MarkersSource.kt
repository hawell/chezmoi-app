package org.chordsoft.chezmoi.data.sources

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class MarkersSource(private val context: Context): MutableDataSetSource<Markers> {
    private val json = Json { ignoreUnknownKeys = true }
    override val flow: Flow<Markers> =
        context.dataStore.data.map { prefs ->
            val stored = prefs[SettingsKeys.MARKERS]
            if (stored != null) {
                try {
                    json.decodeFromString<Markers>(stored)
                } catch (_: Exception) {
                    Markers()
                }
            } else {
                Markers()
            }
        }

    override suspend fun set(newValue: Markers) {
        val serialized = json.encodeToString(newValue)
        context.dataStore.edit {
            it[SettingsKeys.MARKERS] = serialized
        }
    }
}


@Serializable
data class CultureMarkers(
    val library: Boolean = false,
    val cinemaTheatre: Boolean = false,
    val music: Boolean = false,
    val park: Boolean = false,
    val museum: Boolean = false,
    val center: Boolean = false,
)

@Serializable
data class EducationMarkers(
    val preschool: Boolean = false,
    val primarySchool: Boolean = false,
    val elementarySchool: Boolean = false,
    val middleSchool: Boolean = false,
    val highSchool: Boolean = false,
    val daycare: Boolean = false,
    val childCenter: Boolean = false
)

@Serializable
data class HealthMarkers(
    val practice: Boolean = false,
    val pharmacy: Boolean = false,
    val urgence: Boolean = false,
    val center: Boolean = false,
    val dentist: Boolean = false,
    val pediatrician: Boolean = false,
    val maternity: Boolean = false,
    val laboratory: Boolean = false,
    val physiotherapy: Boolean = false
)

@Serializable
data class SportsMarkers(
    val water: Boolean = false,
    val tennis: Boolean = false,
    val golf: Boolean = false,
    val ball: Boolean = false,
    val fitness: Boolean = false,
    val martial: Boolean = false,
    val ski: Boolean = false,
    val ice: Boolean = false,
    val outdoor: Boolean = false,
    val track: Boolean = false,
    val bicycle: Boolean = false,
    val skate: Boolean = false,
    val boules: Boolean = false,
    val bowling: Boolean = false,
    val group: Boolean = false,
    val other: Boolean = false
)

@Serializable
data class CommerceMarkers(
    val store: Boolean = false,
    val restaurant: Boolean = false,
    val boulangerie: Boolean = false,
    val boucherie: Boolean = false,
    val fruits: Boolean = false,
    val fish: Boolean = false,
    val other: Boolean = false
)

@Serializable
data class TransportMarkers(
    val station: Boolean = false,
    val taxi: Boolean = false,
    val gasStation: Boolean = false,
    val electricCharge: Boolean = false
)

@Serializable
data class PublicServiceMarkers(
    val police: Boolean = false,
    val admin: Boolean = false,
    val wasteDisposal: Boolean = false,
    val post: Boolean = false,
    val bank: Boolean = false
)

@Serializable
data class Markers(
    val rpls: Boolean = false,
    val permis: Boolean = false,
    val valeurFonciere: Boolean = false,
    val powerLines: Boolean = false,
    val gas: Boolean = false,
    val factories: Boolean = false,
    val pollution: Boolean = false,
    val renouvellement: Boolean = false,
    val culture: Boolean = false,
    val cultureMarkers: CultureMarkers = CultureMarkers(),
    val education:  Boolean = false,
    val educationMarkers: EducationMarkers = EducationMarkers(),
    val health: Boolean = false,
    val healthMarkers: HealthMarkers = HealthMarkers(),
    val sports: Boolean = false,
    val sportsMarkers: SportsMarkers = SportsMarkers(),
    val commerce: Boolean = false,
    val commerceMarkers: CommerceMarkers = CommerceMarkers(),
    val transport: Boolean = false,
    val transportMarkers: TransportMarkers = TransportMarkers(),
    val publicService: Boolean = false,
    val publicServiceMarkers: PublicServiceMarkers = PublicServiceMarkers()
)