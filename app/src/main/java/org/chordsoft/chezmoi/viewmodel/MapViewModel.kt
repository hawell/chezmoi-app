package org.chordsoft.chezmoi.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.chordsoft.chezmoi.data.api.RetrofitInstance
import org.chordsoft.chezmoi.data.model.Rpls
import org.chordsoft.chezmoi.data.sources.GeoJsonDataSource
import org.chordsoft.chezmoi.data.sources.Layers
import org.chordsoft.chezmoi.data.sources.Markers
import org.chordsoft.chezmoi.data.sources.Statistics
import org.chordsoft.chezmoi.data.sources.ZoomLevel

class MapViewModel: ViewModel() {

    data class MarkerInfoItem(
        val id: String = "",
        val title: String = "",
        val data: List<String> = emptyList()
    )

    data class MarkerInfo(
        val title: String = "",
        val subtitle: String = "",
        val icon: Int = 0,
        val items: List<MarkerInfoItem> = emptyList()
    )
    private val _markerInfo = MutableStateFlow(MarkerInfo())
    val markerInfo: StateFlow<MarkerInfo> = _markerInfo
    fun updateMarkerInfo(markerInfo: MarkerInfo) {
        _markerInfo.value = markerInfo
    }

    private val irisTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "iris", viewPort.zoom)
        },
        minZoom = 13f,
        maxZoom = 16f,
        scope = viewModelScope
    )
    val irisTileFlow = irisTileSource.flow
    private val communesTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "communes", viewPort.zoom)
        },
        minZoom = 10f,
        maxZoom = 15f,
        scope = viewModelScope
    )
    val communesTileFlow = communesTileSource.flow
    private val arrondissementsTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "arrondissements", viewPort.zoom)
        },
        minZoom = 13f,
        maxZoom = 16f,
        scope = viewModelScope
    )
    val arrondissementsTileFlow = arrondissementsTileSource.flow
    private val arrondissementsMunicipalTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "arrondissements_municipal", viewPort.zoom)
        },
        minZoom = 10f,
        maxZoom = 13f,
        scope = viewModelScope
    )
    val arrondissementsMunicipalTileFlow = arrondissementsMunicipalTileSource.flow
    private val departementsTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "departements", viewPort.zoom)
        },
        minZoom = 6f,
        maxZoom = 10f,
        scope = viewModelScope
    )
    val departementsTileFlow = departementsTileSource.flow
    private val regionsTileSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getAdminTile2(viewPort.south, viewPort.west, viewPort.north, viewPort.east, "regions", viewPort.zoom)
        },
        minZoom = 4f,
        maxZoom = 6f,
        scope = viewModelScope
    )
    val regionsTileFlow = regionsTileSource.flow

    private val _zoomLevel = MutableStateFlow(ZoomLevel.Commune)
    private val api = RetrofitInstance.api

    fun onCameraChange(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        zoom: Float,
        layers: Layers,
        markers: Markers,
        statistics: Statistics,
        ) {
        _zoomLevel.value = when {
            zoom > 16.0 -> ZoomLevel.Parcell
            zoom >= 13.0 -> ZoomLevel.Iris
            zoom >= 10.0 -> ZoomLevel.Commune
            zoom >= 6.0 -> ZoomLevel.Department
            else -> ZoomLevel.Region
        }
        if (layers.limiteAdministrative || statistics != Statistics.None) {
            updateViewPort(south, west, north, east, zoom)
        }
    }

    fun updateViewPort(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        zoom: Float,
    ) {
        irisTileSource.updateViewPort(south, west, north, east, zoom)
        communesTileSource.updateViewPort(south, west, north, east, zoom)
        arrondissementsTileSource.updateViewPort(south, west, north, east, zoom)
        arrondissementsMunicipalTileSource.updateViewPort(south, west, north, east, zoom)
        departementsTileSource.updateViewPort(south, west, north, east, zoom)
        regionsTileSource.updateViewPort(south, west, north, east, zoom)
    }

    suspend fun getRplsDetails(id: Int): Rpls? {
        try {
            val res = api.getRplsDetails(id)
            return res.data
        } catch (e: Exception) {
            Log.e("APICALL", e.message ?: e.stackTraceToString())
        }
        return null
    }

    companion object {
        fun factory() = viewModelFactory {
            initializer {
                MapViewModel()
            }
        }
    }
}
