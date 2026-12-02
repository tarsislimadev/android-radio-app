package com.tarsislimadev.android.radio.app.player

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.ui.PlayerNotificationManager

@UnstableApi
class MediaNotificationProvider(
    private val context: Context,
    private val mediaSession: MediaSession
) : PlayerNotificationManager.NotificationListener {

    private val notificationManager: PlayerNotificationManager = PlayerNotificationManager.Builder(
        context,
        NOTIFICATION_ID,
        RadioMediaSessionService.NOTIFICATION_CHANNEL_ID
    )
        .setMediaDescriptionAdapter(object : PlayerNotificationManager.MediaDescriptionAdapter {
            override fun getCurrentContentTitle(player: androidx.media3.common.Player): CharSequence =
                player.mediaMetadata.title ?: "Radio"

            override fun getCurrentContentText(player: androidx.media3.common.Player): CharSequence? = null

            override fun getCurrentLargeIcon(
                player: androidx.media3.common.Player,
                callback: PlayerNotificationManager.BitmapCallback
            ): Bitmap? = null

            override fun createCurrentContentIntent(player: androidx.media3.common.Player): PendingIntent? = null
        })
        .setNotificationListener(this)
        .build()

    init {
        notificationManager.setPlayer(mediaSession.player)
    }

    override fun onNotificationPosted(
        notificationId: Int,
        notification: android.app.Notification,
        ongoing: Boolean
    ) { }

    override fun onNotificationCancelled(notificationId: Int, dismissedByUser: Boolean) { }

    companion object {
        const val NOTIFICATION_ID = 1001
    }
}
