package org.chordsoft.chezmoi.data.sources

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class StatisticsSource(private val context: Context): MutableDataSetSource<Statistics> {
    private val json = Json { ignoreUnknownKeys = true }
    override val flow: Flow<Statistics> =
        context.dataStore.data.map { prefs ->
            val stored = prefs[SettingsKeys.STATISTICS]
            if (stored != null) {
                try {
                    val name = json.decodeFromString<String>(stored)
                    Statistics.fromValue(name)
                } catch (_: Exception) {
                    Statistics.None
                }
            } else {
                Statistics.None
            }
        }

    override suspend fun set(newValue: Statistics) {
        val serialized = json.encodeToString(newValue.value)
        context.dataStore.edit {
            it[SettingsKeys.STATISTICS] = serialized
        }
    }
}

@Serializable
enum class Statistics(val value: String) {
    None("none"),
    Poverty("poverty"),
    Population("population"),
    ValeurFonciere("valeur_fonciere"),
    WaterQuality("water_quality"),
    Safety("safety");
    companion object {
        fun fromValue(value: String): Statistics =
            entries.firstOrNull { it.value == value } ?: None
    }
}

val waterColors = listOf(
    Color(0xFF8B0000), // 1 - Very poor
    Color(0xFFC62828), // 2 - Poor
    Color(0xFFE64A19), // 3 - Bad
    Color(0xFFF57C00), // 4 - Below average
    Color(0xFFF9A825), // 5 - Moderate
    Color(0xFFD4D700), // 6 - Acceptable
    Color(0xFF9CCC65), // 7 - Good
    Color(0xFF66BB6A), // 8 - Very good
    Color(0xFF26A69A), // 9 - Excellent
    Color(0xFF00838F)  // 10 - Outstanding
)

val waterLabels = listOf(
    "Mauvaise", "", "", "", "", "", "", "", "", "Excellente"
)

val defaultStatisticsColors = listOf(
    Color(0xFF, 0xF5, 0xF0),
    Color(0xFE, 0xE0, 0xD2),
    Color(0xFC, 0xC5, 0xC0),
    Color(0xFA, 0x9F, 0xB5),
    Color(0xF7, 0x68, 0xA1),
    Color(0xDD, 0x34, 0x97),
    Color(0xAE, 0x01, 0x7E),
    Color(0x7A, 0x01, 0x77),
    Color(0x49, 0x00, 0x6A),
    Color(0x24, 0x00, 0x3D)
)

val safetyStatisticsColors = listOf(
    Color(0xFFFF0000), // 1 - Red
    Color(0xFFFF4500), // 2 - Vermilion
    Color(0xFFFF8C00), // 3 - Orange
    Color(0xFFFFC000), // 4 - Amber
    Color(0xFFFFFF00), // 5 - Yellow
    Color(0xFFADFF2F), // 6 - Lime
    Color(0xFF90EE90), // 7 - Light Green
    Color(0xFF32CD32), // 8 - Green
    Color(0xFF00A86B), // 9 - Emerald
    Color(0xFF006400)  // 10 - Dark Green
)
val defaultLabels = listOf(
    "", "", "", "", "", "", "", "", "", ""
)

val populationLabels = listOf(
    "bas", "", "", "", "", "", "", "", "", "élevé"
)

val povertyLabels = listOf(
    "riche", "", "", "", "", "", "", "", "", "pauvre"
)

val safetyLabels = listOf(
    "dangereux", "", "", "", "", "", "", "", "", "safe"
)

val valeurFonciereLabels = listOf(
    "0-1000", "1000-2000", "2000-3000", "3000-4000", "4000-5000", "5000-6000", "6000-7000", "7000-8000", "9000-10000", "10000+"
)