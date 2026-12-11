package com.example.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Receives data-only Firebase Cloud Messaging broadcasts published by GitHub Actions
 * whenever a new VidTube build is deployed to GitHub Pages, compares the incoming
 * versionCode against the installed build and last notified build, and posts an
 * auto-cancel notification that opens the in-app Update dialog.
 */
class VidTubeMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        syncTopicSubscriptionOnStartup(applicationContext)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val appContext = applicationContext
        if (!isInstantUpdateAlertsEnabled(appContext)) return

        val data = message.data
        if (data.isEmpty()) return

        val remoteVersionCode = data[DATA_KEY_VERSION_CODE]?.trim()?.toIntOrNull() ?: return
        val remoteVersionName = data[DATA_KEY_VERSION_NAME]?.trim().orEmpty()
        val changelog = data[DATA_KEY_CHANGELOG]?.trim().orEmpty()

        val installedVersionCode = BuildConfig.VERSION_CODE
        val lastNotifiedVersionCode = getLastNotifiedVersionCode(appContext)
        if (remoteVersionCode <= installedVersionCode || remoteVersionCode <= lastNotifiedVersionCode) {
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureNotificationChannel(appContext)

        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATE_DIALOG, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID_UPDATE,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (remoteVersionName.isNotBlank()) {
            "VidTube Update Available (v$remoteVersionName)"
        } else {
            "VidTube Update Available"
        }
        val body = changelog.ifBlank {
            "A new VidTube build is ready to install."
        }

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_UPDATES)
            .setSmallIcon(R.drawable.ic_notification_vidtube)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val posted = runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_UPDATE, notification)
            true
        }.getOrElse { error ->
            Log.w(TAG, "Failed to post update notification", error)
            false
        }

        if (posted) {
            setLastNotifiedVersionCode(appContext, remoteVersionCode)
        }
    }

    companion object {
        private const val TAG = "VidTubeFCM"
        const val TOPIC_VIDTUBE_UPDATES = "vidtube_updates"
        const val EXTRA_OPEN_UPDATE_DIALOG = "vidtube_extra_open_update_dialog"
        const val CHANNEL_ID_UPDATES = "vidtube_updates"
        private const val CHANNEL_NAME_UPDATES = "App Updates"
        private const val CHANNEL_DESC_UPDATES = "Instant notifications when a new VidTube build goes live"
        private const val NOTIFICATION_ID_UPDATE = 4401

        private const val PREFS_NAME = "vidtube_fcm_update_prefs"
        private const val KEY_INSTANT_UPDATE_ALERTS_ENABLED = "instant_update_alerts_enabled"
        private const val KEY_LAST_NOTIFIED_VERSION_CODE = "last_notified_version_code"

        private const val DATA_KEY_VERSION_CODE = "versionCode"
        private const val DATA_KEY_VERSION_NAME = "versionName"
        private const val DATA_KEY_CHANGELOG = "changelog"

        fun isInstantUpdateAlertsEnabled(context: Context): Boolean {
            return context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_INSTANT_UPDATE_ALERTS_ENABLED, true)
        }

        fun setInstantUpdateAlertsEnabled(context: Context, enabled: Boolean) {
            val appContext = context.applicationContext
            appContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_INSTANT_UPDATE_ALERTS_ENABLED, enabled)
                .apply()
            syncTopicSubscription(enabled)
        }

        fun syncTopicSubscriptionOnStartup(context: Context) {
            val enabled = isInstantUpdateAlertsEnabled(context)
            syncTopicSubscription(enabled)
        }

        private fun syncTopicSubscription(enabled: Boolean) {
            runCatching {
                val messaging = FirebaseMessaging.getInstance()
                val task = if (enabled) {
                    messaging.subscribeToTopic(TOPIC_VIDTUBE_UPDATES)
                } else {
                    messaging.unsubscribeFromTopic(TOPIC_VIDTUBE_UPDATES)
                }
                task.addOnFailureListener { error ->
                    Log.w(
                        TAG,
                        "Topic sync (${if (enabled) "subscribe" else "unsubscribe"}) failed",
                        error
                    )
                }
            }.onFailure { error ->
                Log.w(TAG, "FirebaseMessaging unavailable during topic sync", error)
            }
        }

        private fun getLastNotifiedVersionCode(context: Context): Int {
            return context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_LAST_NOTIFIED_VERSION_CODE, 0)
        }

        private fun setLastNotifiedVersionCode(context: Context, versionCode: Int) {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_LAST_NOTIFIED_VERSION_CODE, versionCode)
                .apply()
        }

        private fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID_UPDATES)
            if (existing != null) return
            val channel = NotificationChannel(
                CHANNEL_ID_UPDATES,
                CHANNEL_NAME_UPDATES,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC_UPDATES
            }
            manager.createNotificationChannel(channel)
        }
    }
}
