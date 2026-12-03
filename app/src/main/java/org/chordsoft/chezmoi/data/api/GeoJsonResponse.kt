package org.chordsoft.chezmoi.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoJsonResponse(
    val type: String,
    val features: List<GeoJsonFeature>
)

@Serializable
data class GeoJsonFeature(
    val type: String,
    val geometry: Geometry,
    val properties: AddressProperties
)

@Serializable
data class Geometry(
    val type: String,
    val coordinates: List<Double>
)

@Serializable
data class AddressProperties(
    val label: String,
    val score: Double,
    val housenumber: String,
    val id: String,
    val banId: String? = null,
    val name: String,
    val postcode: String,
    val citycode: String? = null,
    val x: Double? = null,
    val y: Double? = null,
    val city: String,
    val district: String? = null,
    val context: String? = null,
    val type: String,
    val importance: Double? = null,
    val depcode: String? = null,
    val street: String? = null,
    @SerialName("_type")
    val featureType: String? = null
)