package com.tarsislimadev.android.radio.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarsislimadev.android.radio.app.data.station.Station
import com.tarsislimadev.android.radio.app.data.station.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class HomeViewModel(
    private val stationRepository: StationRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val stations: StateFlow<List<Station>> = stationRepository.getAllStations().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        emptyList<Station>()
    )

    val filteredStations: StateFlow<List<Station>> = combine(stations, searchQuery) { stationsList, query ->
        if (query.isBlank()) {
            stationsList
        } else {
            val q = query.lowercase()
            stationsList.filter { station ->
                station.name.lowercase().contains(q) ||
                    station.callSign?.lowercase()?.contains(q) == true ||
                    station.frequency.toString().contains(q) ||
                    station.genre?.lowercase()?.contains(q) == true ||
                    station.location?.lowercase()?.contains(q) == true ||
                    station.country?.lowercase()?.contains(q) == true
            }
        }
    }
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            emptyList<Station>()
        )

    fun searchStations(query: String) {
        _searchQuery.value = query
    }
}
