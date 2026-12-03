package com.tarsislimadev.android.radio.app.auto

import android.content.ComponentName
import android.os.Bundle
import androidx.media.MediaBrowserServiceCompat
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaBrowserCompat.MediaItem
import android.support.v4.media.MediaDescriptionCompat
import androidx.media3.common.MediaItem as Media3MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesDatabase
import com.tarsislimadev.android.radio.app.data.favorites.FavoritesRepositoryImpl
import com.tarsislimadev.android.radio.app.data.station.Band
import com.tarsislimadev.android.radio.app.data.station.Station
import com.tarsislimadev.android.radio.app.data.station.StationRepositoryImpl
import com.tarsislimadev.android.radio.app.player.RadioMediaSessionService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

class AndroidAutoMediaBrowserService : MediaBrowserServiceCompat() {

    companion object {
        const val SERVICE_ACTION =
            "com.tarsislimadev.android.radio.app.auto.ANDROID_AUTO_MEDIA_BROWSER"

        private const val ROOT_ID = "root"
        private const val STATIONS_ID = "stations"
        private const val FAVORITES_ID = "favorites"
        private const val BAND_ID_PREFIX = "band:"
        private const val DEFAULT_MAX_ITEMS = 100
        private const val STATION_URI_SCHEME = "android-radio-app://station"

        private const val ROOT_HINT_MAX_ITEMS = "android.media.browse.max_items"
        private const val ROOT_HINT_SAFE_SEARCH = "android.media.browse.safe_search"
    }

    private lateinit var stationRepository: StationRepositoryImpl
    private lateinit var favoritesRepository: FavoritesRepositoryImpl

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    private var maxItems = DEFAULT_MAX_ITEMS
    private var safeSearch = false

    private var lastStation: Station? = null

    override fun onCreate() {
        super.onCreate()
        stationRepository = StationRepositoryImpl(this)
        favoritesRepository = FavoritesRepositoryImpl(
            FavoritesDatabase.getInstance(this).favoritesDao()
        )
        connectToMediaSession()
    }

    private fun connectToMediaSession() {
        val token = SessionToken(
            this,
            ComponentName(this, RadioMediaSessionService::class.java)
        )
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            controller = controllerFuture?.get()
        }, mainExecutor)
    }

    override fun onGetRoot(
        packageName: String,
        callingUid: Int,
        rootHints: Bundle?
    ): BrowserRoot? {
        val allowedPackages = setOf(
            packageName,
            "com.google.android.projection.gearhead",
            "com.android.car",
        )
        if (!allowedPackages.contains(packageName)) {
            return null
        }

        rootHints?.let { hints ->
            maxItems = hints.getInt(ROOT_HINT_MAX_ITEMS, DEFAULT_MAX_ITEMS)
                .coerceAtLeast(1).coerceAtMost(DEFAULT_MAX_ITEMS)
            safeSearch = hints.getBoolean(ROOT_HINT_SAFE_SEARCH, false)
        }

        return BrowserRoot(ROOT_ID, Bundle().apply {
            putInt(ROOT_HINT_MAX_ITEMS, maxItems)
            putBoolean(ROOT_HINT_SAFE_SEARCH, safeSearch)
        })
    }

    override fun onLoadChildren(
        parentId: String,
        result: MediaBrowserServiceCompat.Result<MutableList<MediaItem>>,
        options: Bundle
    ) {
        onLoadChildren(parentId, result)
    }

    override fun onLoadChildren(
        parentId: String,
        result: MediaBrowserServiceCompat.Result<MutableList<MediaItem>>
    ) {
        scope.launch {
            val items = buildChildren(parentId)
            result.sendResult(items.toMutableList())
        }
    }

    fun onPlayFromMediaId(mediaId: String, extras: Bundle?) {
        scope.launch {
            val ctrl = controllerFuture?.await() ?: return@launch
            val station = resolveStation(mediaId) ?: return@launch
            lastStation = station
            val mediaItem = Media3MediaItem.Builder()
                .setUri("$STATION_URI_SCHEME/${mediaId}")
                .setMediaMetadata(buildMediaMetadata(station))
                .build()
            ctrl.setMediaItem(mediaItem)
            ctrl.prepare()
            ctrl.play()
        }
    }

    fun onPlayFromSearch(query: String, extras: Bundle?) {
        if (safeSearch) return
        scope.launch {
            val ctrl = controllerFuture?.await() ?: return@launch
            val results = stationRepository.searchStations(query).first()
                .take(maxItems)
            if (results.isEmpty()) return@launch
            val station = results.first()
            lastStation = station
            val mediaItem = Media3MediaItem.Builder()
                .setUri("$STATION_URI_SCHEME/${station.id}")
                .setMediaMetadata(buildMediaMetadata(station))
                .build()
            ctrl.setMediaItem(mediaItem)
            ctrl.prepare()
            ctrl.play()
        }
    }

    override fun onDestroy() {
        controllerFuture = null
        controller = null
        super.onDestroy()
    }

    private suspend fun buildChildren(parentId: String): List<MediaItem> {
        val items = mutableListOf<MediaItem>()

        when {
            parentId == ROOT_ID -> {
                items.add(folder(STATIONS_ID, "Stations"))
                items.add(folder(FAVORITES_ID, "Favorites"))
            }
            parentId == STATIONS_ID -> {
                Band.entries.forEach { band ->
                    items.add(folder("$BAND_ID_PREFIX${band.name}", band.label))
                }
            }
            parentId.startsWith(BAND_ID_PREFIX) -> {
                val bandName = parentId.removePrefix(BAND_ID_PREFIX)
                val band = Band.entries.firstOrNull { it.name == bandName } ?: return items
                val stations = stationRepository.getAllStations().first()
                    .filter { it.band == band }
                    .take(maxItems)
                stations.forEach { items.add(stationItem(it)) }
            }
            parentId == FAVORITES_ID -> {
                val favorites = favoritesRepository.getAllFavorites().first()
                    .take(maxItems)
                favorites.forEach { favorite ->
                    stationRepository.getStationById(favorite.stationId)
                        ?.let { items.add(stationItem(it)) }
                }
            }
        }

        return items
    }

    private suspend fun resolveStation(mediaId: String): Station? {
        stationRepository.getStationById(mediaId)?.let { return it }
        return favoritesRepository.getAllFavorites().first()
            .firstOrNull { it.stationId == mediaId }
            ?.let { stationRepository.getStationById(it.stationId) }
    }

    private fun folder(id: String, title: String): MediaItem {
        val description = MediaDescriptionCompat.Builder()
            .setMediaId(id)
            .setTitle(title)
            .build()
        return MediaItem(description, MediaItem.FLAG_BROWSABLE)
    }

    private fun stationItem(station: Station): MediaItem {
        val description = MediaDescriptionCompat.Builder()
            .setMediaId(station.id)
            .setTitle(station.name)
            .setSubtitle(station.frequencyDisplay)
            .build()
        return MediaItem(description, MediaItem.FLAG_PLAYABLE)
    }

    private fun buildMediaMetadata(station: Station): MediaMetadata {
        return MediaMetadata.Builder()
            .setTitle(station.name)
            .setSubtitle(station.frequencyDisplay)
            .setStation(station.callSign ?: station.name)
            .build()
    }

    fun currentStation(): Station? = lastStation

    fun currentMediaMetadata(): MediaMetadata? =
        lastStation?.let { buildMediaMetadata(it) }
}
