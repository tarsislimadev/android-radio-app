package com.tarsislimadev.android.radio.app.data.favorites

import com.tarsislimadev.android.radio.app.data.station.Station
import kotlinx.coroutines.flow.Flow

class FavoritesRepositoryImpl(
    private val favoritesDao: FavoritesDao,
) : FavoritesRepository {

    override fun getAllFavorites(): Flow<List<FavoriteStation>> =
        favoritesDao.getAll()

    override fun isFavorite(stationId: String): Flow<Boolean> =
        favoritesDao.isFavorite(stationId)

    override suspend fun addFavorite(station: Station) {
        favoritesDao.insert(
            FavoriteStation(
                stationId = station.id,
                name = station.name,
                callSign = station.callSign,
                frequency = station.frequency,
                band = station.band.label,
                genre = station.genre,
                location = station.location,
                country = station.country,
                addedTimestamp = System.currentTimeMillis(),
            )
        )
    }

    override suspend fun removeFavorite(stationId: String) {
        favoritesDao.delete(stationId)
    }
}
