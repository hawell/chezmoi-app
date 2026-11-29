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
import org.chordsoft.chezmoi.data.sources.ZoomLevel

class MapViewModel: ViewModel() {

    data class MarkerInfoItem(
        val id: String = "",
        val data: List<String> = emptyList()
    )

    data class MarkerInfo(
        val title: String = "",
        val icon: Int = 0,
        val items: List<MarkerInfoItem> = emptyList()
    )
    private val _markerInfo = MutableStateFlow(MarkerInfo())
    val markerInfo: StateFlow<MarkerInfo> = _markerInfo
    fun updateMarkerInfo(markerInfo: MarkerInfo) {
        _markerInfo.value = markerInfo
    }

    private val rplsSource = GeoJsonDataSource(
        apiCall = { viewPort ->
            api.getRpls(viewPort.south, viewPort.west, viewPort.north, viewPort.east, viewPort.zoom)
        },
        scope = viewModelScope
    )
    val rplsFlow = rplsSource.flow

    private val _zoomLevel = MutableStateFlow(ZoomLevel.Tele)
    private val api = RetrofitInstance.api

    fun onCameraChange(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        zoom: Float,
        layers: Layers,
        markers: Markers
    ) {
        _zoomLevel.value = when {
            zoom >= 15.0 -> ZoomLevel.Tele
            zoom >= 13.0 -> ZoomLevel.Wide
            else -> ZoomLevel.City
        }
        if (markers.rpls) {
            rplsSource.updateViewPort(south, west, north, east, zoom)
        }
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
