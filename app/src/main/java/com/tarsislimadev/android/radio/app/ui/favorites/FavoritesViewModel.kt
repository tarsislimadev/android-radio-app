package com.tarsislimadev.android.radio.app.ui.favorites

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tarsislimadev.android.radio.app.data.favorites.FavoriteStation
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesDatabase
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesRepository
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesRepositoryImpl
import com.tarsislimadev.android.radio.app.data.station.Station
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    val favorites: StateFlow<List<FavoriteStation>> =
        favoritesRepository.getAllFavorites().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            emptyList<FavoriteStation>()
        )

    fun toggleFavorite(station: Station) {
        viewModelScope.launch {
            val isFavorite = favorites.value.any { it.stationId == station.id }
            if (isFavorite) {
                favoritesRepository.removeFavorite(station.id)
            } else {
                favoritesRepository.addFavorite(station)
            }
        }
    }
}

class FavoritesViewModelFactory(
    private val context: Context,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = FavoritesDatabase.getInstance(context)
        val repository = FavoritesRepositoryImpl(database.favoritesDao())
        return FavoritesViewModel(repository) as T
    }
}
