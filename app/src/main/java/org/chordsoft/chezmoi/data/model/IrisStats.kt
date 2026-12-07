package org.chordsoft.chezmoi.data.model

import com.google.gson.annotations.SerializedName

data class IrisStats(
    @SerializedName("nom_iris")
    val nomIris: String,
    @SerializedName("poverty")
    val poverty: Double?,
    @SerializedName("population")
    val population: Long,
    @SerializedName("poverty_score")
    val povertyScore: Double?,
    @SerializedName("population_score")
    val populationScore: Double?,
    @SerializedName("valeur_fonciere_appartement_2023")
    val valeurFonciereAppartement2023: Double?,
    @SerializedName("valeur_fonciere_appartement_2023_score")
    val valeurFonciereAppartement2023Score: Double?,
    @SerializedName("valeur_fonciere_maison_2023")
    val valeurFonciereMaison2023: Double?,
    @SerializedName("valeur_fonciere_maison_2023_score")
    val valeurFonciereMaison2023Score: Double?,
    @SerializedName("valeur_fonciere_appartement_2024")
    val valeurFonciereAppartement2024: Double?,
    @SerializedName("valeur_fonciere_appartement_2024_score")
    val valeurFonciereAppartement2024Score: Double?,
    @SerializedName("valeur_fonciere_maison_2024")
    val valeurFonciereMaison2024: Double?,
    @SerializedName("valeur_fonciere_maison_2024_score")
    val valeurFonciereMaison2024Score: Double?,
    @SerializedName("valeur_fonciere_appartement_2025")
    val valeurFonciereAppartement2025: Double?,
    @SerializedName("valeur_fonciere_appartement_2025_score")
    val valeurFonciereAppartement2025Score: Double?,
    @SerializedName("valeur_fonciere_maison_2025")
    val valeurFonciereMaison2025: Double?,
    @SerializedName("valeur_fonciere_maison_2025_score")
    val valeurFonciereMaison2025Score: Double?,
    @SerializedName("valeur_fonciere_appartement_2026")
    val valeurFonciereAppartement2026: Double?,
    @SerializedName("valeur_fonciere_appartement_2026_score")
    val valeurFonciereAppartement2026Score: Double?,
    @SerializedName("valeur_fonciere_maison_2026")
    val valeurFonciereMaison2026: Double?,
    @SerializedName("valeur_fonciere_maison_2026_score")
    val valeurFonciereMaison2026Score: Double?,
    @SerializedName("nom_commune")
    val nomCommune: String,
    @SerializedName("water_score")
    val waterScore: Double? = null,
    @SerializedName("personal_safety_score")
    val personalSafetyScore: Double? = null,
    @SerializedName("property_safety_score")
    val propertySafetyScore: Double? = null,
    @SerializedName("loyer_appartement")
    val loyerAppartement: Double? = null,
    @SerializedName("loyer_appartement_hi")
    val loyerAppartementHigh: Double? = null,
    @SerializedName("loyer_appartement_lo")
    val loyerAppartementLow: Double? = null,
    @SerializedName("loyer_maison")
    val loyerMaison: Double? = null,
    @SerializedName("loyer_maison_hi")
    val loyerMaisonHigh: Double? = null,
    @SerializedName("loyer_maison_lo")
    val loyerMaisonLow: Double? = null,
)
