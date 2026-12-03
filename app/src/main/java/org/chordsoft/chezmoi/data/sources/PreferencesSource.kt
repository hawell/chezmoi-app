package org.chordsoft.chezmoi.data.sources

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class PreferencesSource(private val context: Context): MutableDataSetSource<Preferences> {
    private val json = Json { ignoreUnknownKeys = true }
    override val flow: Flow<Preferences> =
        context.dataStore.data.map { prefs ->
            val stored = prefs[SettingsKeys.PREFERENCES]
            if (stored != null) {
                try {
                    Json.decodeFromString<Preferences>(stored)
                } catch (_: Exception) {
                    Preferences()
                }
            } else {
                Preferences()
            }
        }

    override suspend fun set(newValue: Preferences) {
        val serialized = json.encodeToString(newValue)
        context.dataStore.edit {
            it[SettingsKeys.PREFERENCES] = serialized
        }
    }
}


@Serializable
enum class TypeLogement(val value: String) {
    @SerialName("appartement")
    Appartement("appartement"),
    @SerialName("maison")
    Maison("maison");
    companion object{
        fun fromString(value: String): TypeLogement =
            entries.firstOrNull { it.value == value } ?: Appartement
    }

}

@Serializable
enum class NatureTransaction(val value: String) {
    @SerialName("vendre")
    Vendre("vendre"),
    @SerialName("loyer")
    Loyer("loyer");
}

enum class SafetyCategory(val value: String) {
    @SerialName("personal")
    Personal("personal"),
    @SerialName("property")
    Property("property")
}

@Serializable
data class Preferences(
    val referenceYear: String = "2025",
    val typeLogement: TypeLogement = TypeLogement.Appartement,
    val natureTransaction: NatureTransaction = NatureTransaction.Vendre,
    val safety: SafetyCategory = SafetyCategory.Personal
)
