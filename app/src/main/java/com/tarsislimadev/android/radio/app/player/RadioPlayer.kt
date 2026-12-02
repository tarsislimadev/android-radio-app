package com.tarsislimadev.android.radio.app.player

import com.tarsislimadev.android.radio.app.data.station.Station
import kotlinx.coroutines.flow.StateFlow

enum class PlaybackState {
    Playing,
    Paused,
    Stopped,
    Buffering,
    Error
}

interface RadioPlayer {
    val currentStation: StateFlow<Station?>
    val playbackState: StateFlow<PlaybackState>

    fun play(station: Station)
    fun pause()
    fun stop()
    fun seekTo(position: Long)
}
