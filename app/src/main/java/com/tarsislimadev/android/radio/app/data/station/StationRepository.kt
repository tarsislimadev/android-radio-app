package com.tarsislimadev.android.radio.app.data.station

import kotlinx.coroutines.flow.Flow

interface StationRepository {
    fun getAllStations(): Flow<List<Station>>
    fun searchStations(query: String): Flow<List<Station>>
    fun getStationById(id: String): Station?
    fun getStationsByBand(band: Band): Flow<List<Station>>
}
