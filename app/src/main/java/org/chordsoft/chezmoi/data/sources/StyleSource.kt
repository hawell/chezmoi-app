package org.chordsoft.chezmoi.data.sources

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.String

val basicMapStyles = mapOf(
    "liberty" to Style("liberty", "asset://openfreemap-liberty.json", "Noto Sans Regular"),
    "ign" to Style("ign", "asset://plan-ign-standard.json", "Open Sans Regular"),
    "osm" to Style("osm", "asset://simple.json", "Open Sans Semibold"),
    "aerienne" to Style("aerienne", "asset://aerienne.json", "Open Sans Semibold")
)

class StyleSource(private val context: Context): MutableDataSetSource<Style> {
    private val json = Json { ignoreUnknownKeys = true }
    override val flow: Flow<Style> =
        context.dataStore.data.map { prefs ->
            val stored = prefs[SettingsKeys.STYLE]
            if (stored != null) {
                try {
                    val name = json.decodeFromString<String>(stored)
                    basicMapStyles[name] ?: Style()
                } catch (_: Exception) {
                    Style()
                }
            } else {
                Style()
            }
        }

    override suspend fun set(newValue: Style) {
        val serialized = json.encodeToString(newValue.name)
        context.dataStore.edit {
            it[SettingsKeys.STYLE] = serialized
        }
    }
}

@Serializable
data class Style(
    val name: String = "osm",
    val file: String = "asset://simple.json",
    val textFont: String = "Open Sans Regular"
)