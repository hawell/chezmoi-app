package org.chordsoft.chezmoi.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.chordsoft.chezmoi.data.api.RetrofitInstance
import org.chordsoft.chezmoi.data.model.Address
import org.chordsoft.chezmoi.data.model.IrisStats
import org.chordsoft.chezmoi.data.model.PoiStats
import org.chordsoft.chezmoi.data.sources.SourceState

class SearchAddressViewModel: ViewModel() {
    private val api = RetrofitInstance.api

    private val _poi = MutableStateFlow<Address?>(null)
    val poi = _poi.asStateFlow()
    fun updatePoi(address: Address?) {
        _poi.value = address
    }

    val query = MutableStateFlow("")

    private val _searchResults = MutableStateFlow<SourceState<List<Address>>>(SourceState.Empty)
    val searchResults: StateFlow<SourceState<List<Address>>> = _searchResults.asStateFlow()

    fun search() {
        _searchResults.value = SourceState.Loading
        viewModelScope.launch {
            try {
                val res = api.searchAddress(query.value)
                _searchResults.value = SourceState.Success(res.data)
            } catch (e: Exception) {
                _searchResults.value = SourceState.Error(e.message ?: e.stackTraceToString())
            }
        }
    }

    private val _irisStats = MutableStateFlow<SourceState<IrisStats>>(SourceState.Empty)
    val irisStats: StateFlow<SourceState<IrisStats>> = _irisStats.asStateFlow()

    fun irisStats(lat: Double, lng: Double) {
        Log.d("ARASH", "get irisStats")
        _irisStats.value = SourceState.Loading
        viewModelScope.launch {
            try {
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
                    _poi.value = Address(
                        lat = res.data.lat,
                        lng = res.data.lng,
                        number = res.data.numero,
                        address = res.data.nomVoie,
                        city = res.data.nomCommune,
                        postalCode = res.data.codePostal,
                        parcelId = res.data.parcelleId,
                        parcelGeom = res.data.parcelleGeom
                    )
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