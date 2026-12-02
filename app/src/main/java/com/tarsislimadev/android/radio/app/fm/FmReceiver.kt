package com.tarsislimadev.android.radio.app.fm

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class FmReceiverState {
    Unsupported,
    Disabled,
    Enabled,
    Scanning,
    Tuning
}

interface FmReceiver {
    val isSupported: Boolean
    val isEnabled: StateFlow<Boolean>
    val currentFrequency: StateFlow<Double?>
    val signalStrength: StateFlow<Int>
    val state: StateFlow<FmReceiverState>

    fun enable()
    fun disable()
    fun tuneTo(frequency: Double)
    fun seekUp()
    fun seekDown()
    fun scan(): Flow<List<Double>>
}
