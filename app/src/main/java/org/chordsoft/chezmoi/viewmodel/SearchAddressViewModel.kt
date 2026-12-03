package org.chordsoft.chezmoi.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.data.api.RetrofitInstance
import org.chordsoft.chezmoi.data.model.Address
import org.chordsoft.chezmoi.data.model.IrisStats
import org.chordsoft.chezmoi.data.model.PoiStats
import org.chordsoft.chezmoi.data.sources.SourceState
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
class SearchAddressViewModel: ViewModel() {
    private val api = RetrofitInstance.api

    val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<SourceState<List<Address>>> =
        query
            .debounce(1000.milliseconds)
            .distinctUntilChanged()
            .flatMapLatest { q ->
                flow {
                    if (q.isEmpty()) {
                        emit(SourceState.Empty)
                    } else {
                        emit(SourceState.Loading)
                        emit(search(q))
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SourceState.Empty
            )

    suspend fun search(q: String):  SourceState<List<Address>> {
        return try {
            val res = api.searchAddress2(
                url = "https://data.geopf.fr/geocodage/search",
                query = q
            )
            SourceState.Success(res.features.map { feature ->
                    Address(
                        lat = feature.geometry.coordinates[1],
                        lng = feature.geometry.coordinates[0],
                        number = feature.properties.housenumber,
                        address = feature.properties.label,
                        city = feature.properties.city,
                        postalCode = feature.properties.postcode
                    )
                }
            )
        } catch (e: Exception) {
            Log.e("ARASH", e.message ?: e.stackTraceToString())
            SourceState.Error(e.message ?: e.stackTraceToString())
        }
    }

    private val _irisStats = MutableStateFlow<SourceState<IrisStats>>(SourceState.Empty)
    val irisStats: StateFlow<SourceState<IrisStats>> = _irisStats.asStateFlow()

    fun irisStats(lat: Double, lng: Double) {
        Log.d("ARASH", "get irisStats")
        _irisStats.value = SourceState.Loading
        viewModelScope.launch {
            try {
                poiStats(lat, lng)
                val res = api.irisStats(lat, lng)
                if (res.data == null) {
                    _irisStats.value = SourceState.Empty
                } else {
                    _irisStats.value = SourceState.Success(res.data)
                    Log.d("ARASH", res.data.toString())
                }
            } catch (e: Exception) {
                _irisStats.value = SourceState.Error(e.message ?: e.stackTraceToString())
                Log.d("ARASH", e.message.toString())
            }
        }
    }

    fun irisStats(id: Int) {
        Log.d("ARASH", "get irisStats")
        _irisStats.value = SourceState.Loading
        viewModelScope.launch {
            try {
                val res = api.getIris(id)
                if (res.data == null) {
                    _irisStats.value = SourceState.Empty
                } else {
                    _irisStats.value = SourceState.Success(res.data)
                    Log.d("ARASH", res.data.toString())
                }
            } catch (e: Exception) {
                _irisStats.value = SourceState.Error(e.message ?: e.stackTraceToString())
                Log.d("ARASH", e.message.toString())
            }
        }
    }

    private val _poiStats = MutableStateFlow<SourceState<PoiStats>>(SourceState.Empty)
    val poiStats: StateFlow<SourceState<PoiStats>> = _poiStats.asStateFlow()

    fun poiStats(lat: Double, lng: Double) {
        Log.d("ARASH", "get poiStats")
        _poiStats.value = SourceState.Loading
        viewModelScope.launch {
            try {
                val res = api.poiStats(lat, lng)
                if (res.data == null) {
                    _poiStats.value = SourceState.Empty
                } else {
                    _poiStats.value = SourceState.Success(res.data)
                    Log.d("ARASH", res.data.toString())
                }
            } catch (e: Exception) {
                _poiStats.value = SourceState.Error(e.message ?: e.stackTraceToString())
                Log.d("ARASH", e.message.toString())
            }
        }
    }

    companion object {
        fun factory() = viewModelFactory {
            initializer {
                SearchAddressViewModel()
            }
        }
    }
}