package com.tarsislimadev.android.radio.app.data.station

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class StationRepositoryImpl(private val context: Context) : StationRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val stationsCache by lazy { loadStations() }

    private fun loadStations(): List<Station> =
        context.assets.open("stations.json").bufferedReader().use { reader ->
            json.decodeFromString(reader.readText())
        }

    override fun getAllStations(): Flow<List<Station>> = flow {
        withContext(Dispatchers.IO) {
            emit(stationsCache)
        }
    }

    override fun searchStations(query: String): Flow<List<Station>> = flow {
        val q = query.lowercase()
        withContext(Dispatchers.IO) {
            emit(
                stationsCache.filter { station ->
                    station.name.lowercase().contains(q) ||
                        station.callSign?.lowercase()?.contains(q) == true ||
                        station.frequency.toString().contains(q) ||
                        station.genre?.lowercase()?.contains(q) == true ||
                        station.location?.lowercase()?.contains(q) == true ||
                        station.country?.lowercase()?.contains(q) == true
                }
            )
        }
    }

    override fun getStationById(id: String): Station? =
        stationsCache.find { it.id == id }

    override fun getStationsByBand(band: Band): Flow<List<Station>> = flow {
        withContext(Dispatchers.IO) {
            emit(stationsCache.filter { it.band == band })
        }
    }
}
