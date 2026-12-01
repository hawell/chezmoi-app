package org.chordsoft.chezmoi.data.sources

import android.util.Log
import com.google.gson.JsonElement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.data.api.ApiResponse
import org.chordsoft.chezmoi.data.model.ViewPort
import org.maplibre.spatialk.geojson.GeoJsonObject
import kotlin.time.Duration.Companion.milliseconds

enum class ZoomLevel(val value: Int) {
    Region(0),
    Department(1),
    Arrondissement(2),
    Commune(3),
    Iris(4),
    Parcell(5)
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class GeoJsonDataSource(
    val minZoom: Float,
    val maxZoom: Float,
    private val apiCall: suspend (viewPort: ViewPort) -> ApiResponse<JsonElement>,
    scope: CoroutineScope
) {
    private val viewPortFlow = MutableSharedFlow<ViewPort>(
        extraBufferCapacity = 1,
        replay = 1,
    )

    private val EMPTY_GEOJSON =
        """{"type":"FeatureCollection","features":[]}"""

    private val _flow = MutableStateFlow<String>(EMPTY_GEOJSON)
    val flow: StateFlow<String> = _flow.asStateFlow()

    init {
        scope.launch {
            viewPortFlow
                .debounce(500.milliseconds).also { Log.d("ARASH", "viewPortFlow:debounce") }
                .collectLatest { viewPort ->
                    try {
                        if (viewPort.zoom > maxZoom || viewPort.zoom < minZoom) {
                            _flow.value = EMPTY_GEOJSON
                        } else {
                            //_flow.value = SourceState.Loading
                            val result = apiCall(viewPort)
                            Log.d("APICALL", result.data.toString())
                            _flow.value = result.data.toString()
                            Log.d(
                                "APICALL",
                                GeoJsonObject.fromJson(result.data.toString()).toString()
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("APICALL", "cannot set data from geojson flow: ${e.message}")
                        _flow.value = EMPTY_GEOJSON
                        //_flow.value = SourceState.Error("${e.message} ${e.stackTraceToString()} ${e.cause?.message}")
                    }
                }
        }
    }

    fun updateViewPort(south: Double, west: Double, north: Double, east: Double, zoom: Float) {
        Log.d("ARASH", "update viewPort")
        val res = viewPortFlow.tryEmit(ViewPort(south, west, north, east, zoom))
        Log.d("ARASH", "tryEmit: $res")
    }
}
