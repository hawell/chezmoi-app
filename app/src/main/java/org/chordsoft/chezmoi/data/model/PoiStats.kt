package org.chordsoft.chezmoi.data.model

import com.google.gson.annotations.SerializedName

data class PoiStats(
    @SerializedName("parcelle_id")
    val parcelleId: String,
    @SerializedName("parcelle_geom")
    val parcelleGeom: String,
    @SerializedName("numero")
    val numero: String,
    @SerializedName("rep")
    val rep: String? = null,
    @SerializedName("nom_voie")
    val nomVoie: String,
    @SerializedName("code_postal")
    val codePostal: String,
    @SerializedName("nom_commune")
    val nomCommune: String,
    @SerializedName("lat")
    val lat: Double,
    @SerializedName("lng")
    val lng: Double,
)
