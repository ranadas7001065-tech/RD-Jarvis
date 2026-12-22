package com.rdlifechanger.rdjarvis

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class ParentalStatusService : Service() {
    companion object {
        const val ACTION_START = "com.rdlifechanger.rdjarvis.action.START_STATUS"
        const val ACTION_STOP = "com.rdlifechanger.rdjarvis.action.STOP_STATUS"
        private const val CHANNEL_ID = "rd_jarvis_safety_status"
        private const val NOTIFICATION_ID = 4101

        fun startIntent(context: android.content.Context) =
            Intent(context, ParentalStatusService::class.java).setAction(ACTION_START)

        fun stopIntent(context: android.content.Context) =
            Intent(context, ParentalStatusService::class.java).setAction(ACTION_STOP)
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForeground(NOTIFICATION_ID, buildNotification())
                return START_STICKY
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "RD Jarvis safety status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Visible status while the user has enabled the parental safety service."
                setShowBadge(true)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = launchIntent?.let {
            android.app.PendingIntent.getActivity(
                this, 0, it,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= 23) android.app.PendingIntent.FLAG_IMMUTABLE else 0)
            )
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("RD Jarvis safety service is active")
            .setContentText("Visible status only. Camera, microphone and location are not being captured.")
            .setStyle(
                Notification.BigTextStyle().bigText(
                    "RD Jarvis is running because this device's user enabled it. " +
                        "This service does not record or stream camera/microphone audio and does not track location. " +
                        "Open RD Jarvis to stop the service."
                )
            )
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)

        return builder.build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}