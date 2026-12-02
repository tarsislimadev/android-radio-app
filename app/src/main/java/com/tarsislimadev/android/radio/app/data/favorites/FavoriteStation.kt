package com.tarsislimadev.android.radio.app.data.favorites

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_stations")
data class FavoriteStation(
    @PrimaryKey val stationId: String,
    val name: String,
    val callSign: String?,
    val frequency: Double,
    val band: String,
    val genre: String?,
    val location: String?,
    val country: String?,
    val addedTimestamp: Long,
)
