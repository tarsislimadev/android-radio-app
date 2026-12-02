package com.tarsislimadev.android.radio.app.data.favorites

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteStation)

    @Query("DELETE FROM favorite_stations WHERE stationId = :stationId")
    suspend fun delete(stationId: String)

    @Query("SELECT * FROM favorite_stations ORDER BY addedTimestamp DESC")
    fun getAll(): Flow<List<FavoriteStation>>

    @Query("SELECT * FROM favorite_stations WHERE stationId = :stationId")
    fun getById(stationId: String): Flow<FavoriteStation?>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_stations WHERE stationId = :stationId)")
    fun isFavorite(stationId: String): Flow<Boolean>
}
