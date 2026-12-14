package com.example.update

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

/**
 * Dedicated `dataSync` foreground service that keeps VidTube APK update downloads alive
 * cleanly in the background (independent of [com.example.MediaPlaybackService]) and posts
 * live download progress, ready-to-install, and retry notifications.
 */
class UpdateDownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action.orEmpty()
        when (action) {
            ACTION_CANCEL_DOWNLOAD -> {
                UpdateChecker.cancelDownload(applicationContext)
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_STOP_SERVICE -> {
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_START_DOWNLOAD, "" -> {
                val versionName = intent?.getStringExtra(EXTRA_VERSION_NAME).orEmpty().ifBlank { "latest" }
                val progress = intent?.getIntExtra(EXTRA_PROGRESS_PERCENT, 0) ?: 0
                val downloadedMb = intent?.getFloatExtra(EXTRA_DOWNLOADED_MB, 0f) ?: 0f
                val totalMb = intent?.getFloatExtra(EXTRA_TOTAL_MB, 0f) ?: 0f
                val notification = buildProgressNotification(
                    context = applicationContext,
                    versionName = versionName,
                    progressPercent = progress,
                    downloadedMb = downloadedMb,
                    totalMb = totalMb
                )
                startForegroundCompat(notification)
                return START_NOT_STICKY
            }

            else -> {
                stopForegroundCompat()
                stopSelf()
                return START_NOT_STICKY
            }
        }
    }

    private fun startForegroundCompat(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID_DOWNLOAD_PROGRESS,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID_DOWNLOAD_PROGRESS, notification)
            }
        }
    }

    private fun stopForegroundCompat() {
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
    }

    override fun onDestroy() {
        stopForegroundCompat()
        super.onDestroy()
    }

    companion object {
        private const val ACTION_START_DOWNLOAD = "com.example.update.ACTION_START_DOWNLOAD"
        private const val ACTION_CANCEL_DOWNLOAD = "com.example.update.ACTION_CANCEL_DOWNLOAD"
        private const val ACTION_STOP_SERVICE = "com.example.update.ACTION_STOP_SERVICE"

        private const val EXTRA_VERSION_NAME = "extra_version_name"
        private const val EXTRA_PROGRESS_PERCENT = "extra_progress_percent"
        private const val EXTRA_DOWNLOADED_MB = "extra_downloaded_mb"
        private const val EXTRA_TOTAL_MB = "extra_total_mb"

        const val EXTRA_OPEN_UPDATE_PROGRESS = "vidtube_extra_open_update_progress"
        const val EXTRA_INSTALL_READY_UPDATE = "vidtube_extra_install_ready_update"

        private const val CHANNEL_ID_DOWNLOAD_PROGRESS = "vidtube_update_download_progress"
        private const val CHANNEL_NAME_DOWNLOAD_PROGRESS = "Update Downloads"
        private const val CHANNEL_DESC_DOWNLOAD_PROGRESS = "Shows live download progress for VidTube app updates"

        private const val CHANNEL_NAME_UPDATES = "App Updates"
        private const val CHANNEL_DESC_UPDATES = "Notifications when a VidTube update is ready to install"

        private const val NOTIFICATION_ID_DOWNLOAD_PROGRESS = 4402
        private const val NOTIFICATION_ID_DOWNLOAD_RESULT = 4403

        fun startForegroundDownload(context: Context, versionName: String) {
            val appContext = context.applicationContext
            ensureChannels(appContext)
            cancelResultNotification(appContext)
            val intent = Intent(appContext, UpdateDownloadService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_VERSION_NAME, versionName)
                putExtra(EXTRA_PROGRESS_PERCENT, 0)
                putExtra(EXTRA_DOWNLOADED_MB, 0f)
                putExtra(EXTRA_TOTAL_MB, 0f)
            }
            val started = runCatching {
                ContextCompat.startForegroundService(appContext, intent)
                true
            }.getOrDefault(false)
            if (!started) {
                // Graceful fallback: still post progress notification if FGS start was restricted
                updateProgressNotification(appContext, versionName, 0, 0f, 0f)
            }
        }

        fun updateProgressNotification(
            context: Context,
            versionName: String,
            progressPercent: Int,
            downloadedMb: Float,
            totalMb: Float
        ) {
            val appContext = context.applicationContext
            if (!canPostNotifications(appContext)) return
            ensureChannels(appContext)
            val notification = buildProgressNotification(
                context = appContext,
                versionName = versionName,
                progressPercent = progressPercent,
                downloadedMb = downloadedMb,
                totalMb = totalMb
            )
            runCatching {
                NotificationManagerCompat.from(appContext)
                    .notify(NOTIFICATION_ID_DOWNLOAD_PROGRESS, notification)
            }
        }

        fun stopForegroundDownload(context: Context) {
            val appContext = context.applicationContext
            runCatching {
                val stopIntent = Intent(appContext, UpdateDownloadService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                appContext.stopService(stopIntent)
            }
            runCatching {
                NotificationManagerCompat.from(appContext).cancel(NOTIFICATION_ID_DOWNLOAD_PROGRESS)
            }
        }

        fun postUpdateReadyNotification(context: Context, versionName: String) {
            val appContext = context.applicationContext
            if (!canPostNotifications(appContext)) return
            ensureChannels(appContext)

            val installLaunchIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_INSTALL_READY_UPDATE, true)
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext,
                NOTIFICATION_ID_DOWNLOAD_RESULT,
                installLaunchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(appContext, VidTubeMessagingService.CHANNEL_ID_UPDATES)
                .setSmallIcon(R.drawable.ic_notification_vidtube)
                .setContentTitle("Update Ready — Tap to Install")
                .setContentText("VidTube v$versionName finished downloading and is ready to install.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pendingIntent)
                .build()

            runCatching {
                NotificationManagerCompat.from(appContext)
                    .notify(NOTIFICATION_ID_DOWNLOAD_RESULT, notification)
            }
        }

        fun postDownloadFailedNotification(context: Context, versionName: String, reason: String) {
            val appContext = context.applicationContext
            if (!canPostNotifications(appContext)) return
            ensureChannels(appContext)

            val retryLaunchIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_UPDATE_PROGRESS, true)
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext,
                NOTIFICATION_ID_DOWNLOAD_RESULT + 1,
                retryLaunchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(appContext, VidTubeMessagingService.CHANNEL_ID_UPDATES)
                .setSmallIcon(R.drawable.ic_notification_vidtube)
                .setContentTitle("Update Download Failed")
                .setContentText("Couldn't download VidTube v$versionName. Tap to retry.")
                .setStyle(NotificationCompat.BigTextStyle().bigText(reason))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(NotificationCompat.CATEGORY_ERROR)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            runCatching {
                NotificationManagerCompat.from(appContext)
                    .notify(NOTIFICATION_ID_DOWNLOAD_RESULT, notification)
            }
        }

        fun cancelResultNotification(context: Context) {
            runCatching {
                NotificationManagerCompat.from(context.applicationContext)
                    .cancel(NOTIFICATION_ID_DOWNLOAD_RESULT)
            }
        }

        private fun buildProgressNotification(
            context: Context,
            versionName: String,
            progressPercent: Int,
            downloadedMb: Float,
            totalMb: Float
        ): Notification {
            ensureChannels(context)
            val safePct = progressPercent.coerceIn(0, 100)
            val indeterminate = totalMb <= 0f && safePct == 0

            val openPopupIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_UPDATE_PROGRESS, true)
            }
            val contentPendingIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_ID_DOWNLOAD_PROGRESS,
                openPopupIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val cancelServiceIntent = Intent(context, UpdateDownloadService::class.java).apply {
                action = ACTION_CANCEL_DOWNLOAD
            }
            val cancelPendingIntent = PendingIntent.getService(
                context,
                NOTIFICATION_ID_DOWNLOAD_PROGRESS + 10,
                cancelServiceIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val contentText = when {
                totalMb > 0f -> String.format(
                    Locale.US,
                    "%d%%  •  %.1f MB / %.1f MB",
                    safePct,
                    downloadedMb,
                    totalMb
                )
                downloadedMb > 0f -> String.format(
                    Locale.US,
                    "%.1f MB downloaded",
                    downloadedMb
                )
                else -> "Starting download..."
            }

            return NotificationCompat.Builder(context, CHANNEL_ID_DOWNLOAD_PROGRESS)
                .setSmallIcon(R.drawable.ic_notification_vidtube)
                .setContentTitle("Downloading VidTube v$versionName")
                .setContentText(contentText)
                .setProgress(100, safePct, indeterminate)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setContentIntent(contentPendingIntent)
                .addAction(0, "Cancel", cancelPendingIntent)
                .build()
        }

        private fun canPostNotifications(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }

        private fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            if (manager.getNotificationChannel(CHANNEL_ID_DOWNLOAD_PROGRESS) == null) {
                val progressChannel = NotificationChannel(
                    CHANNEL_ID_DOWNLOAD_PROGRESS,
                    CHANNEL_NAME_DOWNLOAD_PROGRESS,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = CHANNEL_DESC_DOWNLOAD_PROGRESS
                    setShowBadge(false)
                    setSound(null, null)
                    enableVibration(false)
                }
                manager.createNotificationChannel(progressChannel)
            }

            if (manager.getNotificationChannel(VidTubeMessagingService.CHANNEL_ID_UPDATES) == null) {
                val updatesChannel = NotificationChannel(
                    VidTubeMessagingService.CHANNEL_ID_UPDATES,
                    CHANNEL_NAME_UPDATES,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = CHANNEL_DESC_UPDATES
                }
                manager.createNotificationChannel(updatesChannel)
            }
        }
    }
}
