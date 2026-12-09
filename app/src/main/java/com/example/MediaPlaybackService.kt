package com.example

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Foreground Media Playback Service (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) that keeps
 * background WebView video/audio playback alive when the user switches apps or turns off the screen.
 *
 * - Never calls `AudioManager.requestAudioFocus` or `abandonAudioFocus` so Chromium's internal
 *   WebView media session owns Android AudioFocus exclusively and never receives a focus-steal pause.
 * - Never dispatches `onPause()` back into the WebView when updating notification state, rebinding
 *   on `ON_RESUME`, or toggling fullscreen; play/pause/stop callbacks fire ONLY when the user
 *   physically taps the notification action buttons (`EXTRA_EXPLICIT_USER_ACTION == true`).
 */
open class MediaPlaybackService : Service() {

    private var isForegroundStarted: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PLAY_PAUSE -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onTogglePlayPauseCallback?.invoke(tabId)
                }
            }
            ACTION_STOP_SERVICE -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onStopMediaCallback?.invoke(tabId)
                }
                stopForegroundCompat()
                stopSelf()
                resetStaticState()
                return START_NOT_STICKY
            }
            else -> {
                val tabId = intent?.getStringExtra(EXTRA_TAB_ID).orEmpty()
                val title = intent?.getStringExtra(EXTRA_MEDIA_TITLE)
                    ?.takeIf { it.isNotBlank() }
                    ?: "Background Media"
                val isPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, true) ?: true
                val notification = buildMediaNotification(tabId, title, isPlaying)
                if (!isForegroundStarted) {
                    startForegroundCompat(notification)
                    isForegroundStarted = true
                } else {
                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    manager?.notify(NOTIFICATION_ID, notification)
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isForegroundStarted = false
        resetStaticState()
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: Notification) {
        runCatching {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                fgsType
            )
        }
    }

    private fun stopForegroundCompat() {
        runCatching {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    private fun buildMediaNotification(
        tabId: String,
        title: String,
        isPlaying: Boolean
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            setPackage(packageName)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(this, MediaPlaybackService::class.java).apply {
            setPackage(packageName)
            action = ACTION_TOGGLE_PLAY_PAUSE
            putExtra(EXTRA_TAB_ID, tabId)
            putExtra(EXTRA_EXPLICIT_USER_ACTION, true)
        }
        val togglePendingIntent = PendingIntent.getService(
            this,
            1,
            toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MediaPlaybackService::class.java).apply {
            setPackage(packageName)
            action = ACTION_STOP_SERVICE
            putExtra(EXTRA_TAB_ID, tabId)
            putExtra(EXTRA_EXPLICIT_USER_ACTION, true)
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseLabel = if (isPlaying) "Pause" else "Play"
        val playPauseIcon = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val brandLabel = if (BuildConfig.IS_STANDALONE_VIDEOS_APP) "VidTube" else "Bravo"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setSubText(brandLabel)
            .setContentTitle(title)
            .setContentText(if (isPlaying) "Playing in background • $brandLabel" else "Paused • $brandLabel")
            .setContentIntent(contentPendingIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(playPauseIcon, playPauseLabel, togglePendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)
            .build()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val isStandaloneVidTube = BuildConfig.IS_STANDALONE_VIDEOS_APP
            val channelName = if (isStandaloneVidTube) "VidTube" else "Background Media Playback"
            val brandLabel = if (isStandaloneVidTube) "VidTube" else "Bravo"
            val channel = NotificationChannel(
                CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps video and audio playing while $brandLabel is in the background"
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "aegis_background_media_channel"
        private const val NOTIFICATION_ID = 4201

        const val ACTION_START_OR_UPDATE = "com.example.browser.action.START_OR_UPDATE_MEDIA"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.browser.action.TOGGLE_PLAY_PAUSE"
        const val ACTION_STOP_SERVICE = "com.example.browser.action.STOP_MEDIA_SERVICE"

        private const val EXTRA_TAB_ID = "extra_tab_id"
        private const val EXTRA_MEDIA_TITLE = "extra_media_title"
        private const val EXTRA_IS_PLAYING = "extra_is_playing"
        private const val EXTRA_EXPLICIT_USER_ACTION = "extra_explicit_user_action"

        @Volatile
        var onTogglePlayPauseCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onStopMediaCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        private var isServiceRunning: Boolean = false

        @Volatile
        private var lastTabId: String = ""

        @Volatile
        private var lastTitle: String = ""

        @Volatile
        private var lastPlayingState: Boolean = false

        private fun resetStaticState() {
            isServiceRunning = false
            lastTabId = ""
            lastTitle = ""
            lastPlayingState = false
        }

        fun startOrUpdate(
            context: Context,
            tabId: String,
            title: String,
            isPlaying: Boolean
        ) {
            if (isServiceRunning &&
                lastTabId == tabId &&
                lastTitle == title &&
                lastPlayingState == isPlaying
            ) {
                return
            }
            runCatching {
                val appContext = context.applicationContext
                val intent = Intent(appContext, MediaPlaybackService::class.java).apply {
                    action = ACTION_START_OR_UPDATE
                    putExtra(EXTRA_TAB_ID, tabId)
                    putExtra(EXTRA_MEDIA_TITLE, title)
                    putExtra(EXTRA_IS_PLAYING, isPlaying)
                }
                if (!isServiceRunning) {
                    ContextCompat.startForegroundService(appContext, intent)
                } else {
                    appContext.startService(intent)
                }
                isServiceRunning = true
                lastTabId = tabId
                lastTitle = title
                lastPlayingState = isPlaying
            }
        }

        fun stop(context: Context) {
            if (!isServiceRunning) return
            runCatching {
                val appContext = context.applicationContext
                appContext.stopService(Intent(appContext, MediaPlaybackService::class.java))
                resetStaticState()
            }
        }
    }
}
