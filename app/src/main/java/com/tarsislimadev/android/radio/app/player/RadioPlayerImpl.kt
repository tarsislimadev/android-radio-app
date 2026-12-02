package com.tarsislimadev.android.radio.app.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.tarsislimadev.android.radio.app.data.station.Station
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch

class RadioPlayerImpl(
    private val context: Context
) : RadioPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _currentStation = MutableStateFlow<Station?>(null)
    override val currentStation: StateFlow<Station?> = _currentStation.asStateFlow()

    private val _playbackState = MutableStateFlow(PlaybackState.Stopped)
    override val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null

    init {
        connect()
    }

    private fun connect() {
        val token = SessionToken(context, ComponentName(context, RadioMediaSessionService::class.java))
        controllerFuture = MediaController.Builder(context, token).buildAsync()
        controllerFuture?.addListener({
            controller = controllerFuture?.get()
            controller?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    _playbackState.value = when (state) {
                        Player.STATE_BUFFERING -> PlaybackState.Buffering
                        Player.STATE_READY -> if (controller?.isPlaying == true) PlaybackState.Playing else PlaybackState.Paused
                        Player.STATE_ENDED -> PlaybackState.Stopped
                        Player.STATE_IDLE -> PlaybackState.Stopped
                        else -> PlaybackState.Stopped
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) _playbackState.value = PlaybackState.Playing
                    else if (_playbackState.value == PlaybackState.Playing) _playbackState.value = PlaybackState.Paused
                }
            })
        }, context.mainExecutor)
    }

    override fun play(station: Station) {
        _currentStation.value = station
        _playbackState.value = PlaybackState.Buffering
        scope.launch {
            val ctrl = controllerFuture?.await()
            val mediaItem = MediaItem.Builder()
                .setUri("https://example.com/dummy.mp3")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(station.name)
                        .build()
                )
                .build()
            ctrl?.setMediaItem(mediaItem)
            ctrl?.prepare()
            ctrl?.play()
        }
    }

    override fun pause() {
        controller?.pause()
        _playbackState.value = PlaybackState.Paused
    }

    override fun stop() {
        controller?.stop()
        _playbackState.value = PlaybackState.Stopped
        _currentStation.value = null
    }

    override fun seekTo(position: Long) {
        controller?.seekTo(position)
    }
}
