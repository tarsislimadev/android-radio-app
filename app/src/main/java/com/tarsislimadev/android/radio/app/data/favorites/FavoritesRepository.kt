package com.tarsislimadev.android.radio.app.data.favorites

import com.tarsislimadev.android.radio.app.data.station.Station
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getAllFavorites(): Flow<List<FavoriteStation>>
    fun isFavorite(stationId: String): Flow<Boolean>
    suspend fun addFavorite(station: Station)
    suspend fun removeFavorite(stationId: String)
}
