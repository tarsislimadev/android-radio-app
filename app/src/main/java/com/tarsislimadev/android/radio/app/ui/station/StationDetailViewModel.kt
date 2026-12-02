package com.tarsislimadev.android.radio.app.ui.station

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesDatabase
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesRepository
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesRepositoryImpl
import com.tarsislimadev.android.radio.app.data.station.Station
import com.tarsislimadev.android.radio.app.data.station.StationRepository
import com.tarsislimadev.android.radio.app.data.station.StationRepositoryImpl
import com.tarsislimadev.android.radio.app.player.PlaybackState
import com.tarsislimadev.android.radio.app.player.RadioPlayer
import com.tarsislimadev.android.radio.app.player.RadioPlayerImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StationDetailViewModel(
    private val stationRepository: StationRepository,
    private val radioPlayer: RadioPlayer,
    private val favoritesRepository: FavoritesRepository,
    private val stationId: String,
) : ViewModel() {

    val station: StateFlow<Station?> = stationRepository.getAllStations()
        .map { stations -> stations.find { it.id == stationId } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            null
        )

    val isFavorite: StateFlow<Boolean> = favoritesRepository.isFavorite(stationId)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            false
        )

    val playbackState: StateFlow<PlaybackState> = radioPlayer.playbackState

    fun play() {
        station.value?.let { radioPlayer.play(it) }
    }

    fun pause() {
        radioPlayer.pause()
    }

    fun stop() {
        radioPlayer.stop()
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val station = station.value ?: return@launch
            if (isFavorite.value) {
                favoritesRepository.removeFavorite(station.id)
            } else {
                favoritesRepository.addFavorite(station)
            }
        }
    }

    class Factory(
        private val context: Context,
        private val stationId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val stationRepository = StationRepositoryImpl(context)
            val radioPlayer = RadioPlayerImpl(context)
            val database = FavoritesDatabase.getInstance(context)
            val favoritesRepository = FavoritesRepositoryImpl(database.favoritesDao())
            return StationDetailViewModel(
                stationRepository = stationRepository,
                radioPlayer = radioPlayer,
                favoritesRepository = favoritesRepository,
                stationId = stationId,
            ) as T
        }
    }
}
