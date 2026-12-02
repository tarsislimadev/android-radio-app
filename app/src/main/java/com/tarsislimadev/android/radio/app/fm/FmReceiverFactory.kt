package com.tarsislimadev.android.radio.app.fm

import android.content.Context

object FmReceiverFactory {

    fun create(context: Context): FmReceiver {
        return FmReceiverImpl.create(context)
    }
}
