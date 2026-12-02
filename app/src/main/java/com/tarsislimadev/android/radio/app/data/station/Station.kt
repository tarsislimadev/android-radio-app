package com.tarsislimadev.android.radio.app.data.station

import kotlinx.serialization.Serializable

@Serializable
data class Station(
    val id: String,
    val name: String,
    val callSign: String?,
    val frequency: Double,
    val band: Band,
    val genre: String?,
    val location: String?,
    val country: String?,
) : Comparable<Station> {

    val frequencyDisplay: String
        get() = buildString {
            val intValue = frequency.toInt()
            append(if (frequency == intValue.toDouble()) intValue else frequency)
            append(' ')
            append(band.label)
        }

    override fun compareTo(other: Station): Int = frequency.compareTo(other.frequency)
}
