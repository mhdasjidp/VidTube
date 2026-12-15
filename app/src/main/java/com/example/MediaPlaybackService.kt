package com.example

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.media.app.NotificationCompat as MediaNotificationCompat
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.browser.VidTubeNetworkShared
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Foreground Media Playback Service (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`) that keeps
 * background WebView video/audio playback alive when the user switches apps or turns off the screen.
 *
 * - Never calls `AudioManager.requestAudioFocus` or `abandonAudioFocus` so Chromium's internal
 *   WebView media session owns Android AudioFocus exclusively and never receives a focus-steal pause.
 * - Holds a cleanly managed `PowerManager.PARTIAL_WAKE_LOCK` (`"VidTube:BackgroundAudioLock"`)
 *   ONLY while playback state is `PLAYING` (releasing immediately when `PAUSED`, `STOPPED`, or `onDestroy()`)
 *   so OEM background CPU throttling never starves Chromium's audio ring buffer during app switches.
 * - Never dispatches `onPause()` back into the WebView when updating notification state, rebinding
 *   on `ON_RESUME`, or toggling fullscreen; play/pause/stop callbacks fire ONLY when the user
 *   physically taps the notification action buttons (`EXTRA_EXPLICIT_USER_ACTION == true`) or
 *   system `MediaSession` transport controls.
 * - Safely syncs system `MediaSession` metadata (`MediaMetadata`) and notification large-icon
 *   artwork on background video transitions with full null and exception guards.
 */
open class MediaPlaybackService : Service() {

    private var isForegroundStarted: Boolean = false
    private var mediaSession: MediaSessionCompat? = null
    private var audioWakeLock: PowerManager.WakeLock? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var artworkFetchJob: Job? = null
    private var currentArtworkUrl: String = ""
    private var currentArtworkBitmap: Bitmap? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
        ensureMediaSession()
        ensureWakeLockInitialized()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PREVIOUS -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onSkipPreviousCallback?.invoke(tabId)
                }
            }
            ACTION_TOGGLE_PLAY_PAUSE -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onTogglePlayPauseCallback?.invoke(tabId)
                }
            }
            ACTION_NEXT -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onSkipNextCallback?.invoke(tabId)
                }
            }
            ACTION_STOP_SERVICE -> {
                val explicitUserTap = intent.getBooleanExtra(EXTRA_EXPLICIT_USER_ACTION, false)
                if (explicitUserTap) {
                    val tabId = intent.getStringExtra(EXTRA_TAB_ID).orEmpty()
                    onStopMediaCallback?.invoke(tabId)
                }
                updateWakeLockState(isPlaying = false)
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
                val author = intent?.getStringExtra(EXTRA_MEDIA_AUTHOR)
                    ?.trim()
                    .orEmpty()
                val thumbnailUrl = intent?.getStringExtra(EXTRA_THUMBNAIL_URL)
                    ?.trim()
                    .orEmpty()
                val isPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, true) ?: true
                val isLive = intent?.getBooleanExtra(EXTRA_IS_LIVE, false) ?: false

                if (thumbnailUrl.isEmpty() || thumbnailUrl != currentArtworkUrl) {
                    if (thumbnailUrl.isEmpty()) {
                        currentArtworkUrl = ""
                        currentArtworkBitmap = null
                    }
                }

                updateWakeLockState(isPlaying = isPlaying)

                updateMediaSessionMetadataAndState(
                    tabId = tabId,
                    title = title,
                    author = author,
                    isPlaying = isPlaying,
                    isLive = isLive,
                    artwork = currentArtworkBitmap
                )

                val notification = buildMediaNotification(
                    tabId = tabId,
                    title = title,
                    author = author,
                    isPlaying = isPlaying,
                    isLive = isLive,
                    artwork = currentArtworkBitmap
                )
                postOrUpdateForegroundNotification(notification)

                if (thumbnailUrl.isNotBlank() && (thumbnailUrl != currentArtworkUrl || currentArtworkBitmap == null)) {
                    fetchArtworkAsync(
                        tabId = tabId,
                        title = title,
                        author = author,
                        isPlaying = isPlaying,
                        isLive = isLive,
                        thumbnailUrl = thumbnailUrl
                    )
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isForegroundStarted = false
        updateWakeLockState(isPlaying = false)
        audioWakeLock = null
        artworkFetchJob?.cancel()
        serviceScope.cancel()
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
        currentArtworkBitmap = null
        currentArtworkUrl = ""
        resetStaticState()
        super.onDestroy()
    }

    private fun ensureWakeLockInitialized() {
        if (audioWakeLock != null) return
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            audioWakeLock = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "VidTube:BackgroundAudioLock"
            ).apply {
                setReferenceCounted(false)
            }
        }
    }

    private fun updateWakeLockState(isPlaying: Boolean) {
        runCatching {
            ensureWakeLockInitialized()
            val wl = audioWakeLock ?: return@runCatching
            if (isPlaying) {
                if (!wl.isHeld) {
                    wl.acquire(4 * 60 * 60 * 1000L)
                }
            } else {
                if (wl.isHeld) {
                    wl.release()
                }
            }
        }
    }

    private fun ensureMediaSession() {
        if (mediaSession != null) return
        runCatching {
            val session = MediaSessionCompat(this, "VidTubeMediaSession")
            session.setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() {
                    val playCb = onPlayCallback
                    if (playCb != null) {
                        playCb.invoke(lastTabId)
                    } else if (!lastPlayingState) {
                        onTogglePlayPauseCallback?.invoke(lastTabId)
                    }
                }

                override fun onPause() {
                    val pauseCb = onPauseCallback
                    if (pauseCb != null) {
                        pauseCb.invoke(lastTabId)
                    } else if (lastPlayingState) {
                        onTogglePlayPauseCallback?.invoke(lastTabId)
                    }
                }

                override fun onSkipToPrevious() {
                    onSkipPreviousCallback?.invoke(lastTabId)
                }

                override fun onSkipToNext() {
                    onSkipNextCallback?.invoke(lastTabId)
                }

                override fun onStop() {
                    onStopMediaCallback?.invoke(lastTabId)
                    updateWakeLockState(isPlaying = false)
                    stopForegroundCompat()
                    stopSelf()
                    resetStaticState()
                }
            })
            session.isActive = true
            mediaSession = session
        }
    }

    private fun updateMediaSessionMetadataAndState(
        tabId: String,
        title: String,
        author: String,
        isPlaying: Boolean,
        isLive: Boolean,
        artwork: Bitmap?
    ) {
        runCatching {
            ensureMediaSession()
            val session = mediaSession ?: return@runCatching
            val brandLabel = if (BuildConfig.IS_STANDALONE_VIDEOS_APP) "VidTube" else "Bravo"
            val resolvedArtist = author.ifBlank { brandLabel }

            val metadataBuilder = MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, resolvedArtist)
                .putString(
                    MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE,
                    if (isLive) "$resolvedArtist • LIVE" else resolvedArtist
                )
            if (isLive) {
                metadataBuilder.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, -1L)
            }

            val safeBitmap = artwork?.takeIf { !it.isRecycled }
            if (safeBitmap != null) {
                metadataBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ART, safeBitmap)
                metadataBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, safeBitmap)
            }
            session.setMetadata(metadataBuilder.build())

            val supportedActions = PlaybackStateCompat.ACTION_PLAY or
                PlaybackStateCompat.ACTION_PAUSE or
                PlaybackStateCompat.ACTION_PLAY_PAUSE or
                PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
                PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                PlaybackStateCompat.ACTION_STOP

            val playbackState = PlaybackStateCompat.Builder()
                .setActions(supportedActions)
                .setState(
                    if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED,
                    PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN,
                    if (isPlaying) 1.0f else 0.0f
                )
                .build()
            session.setPlaybackState(playbackState)
            session.isActive = true
        }
    }

    private fun fetchArtworkAsync(
        tabId: String,
        title: String,
        author: String,
        isPlaying: Boolean,
        isLive: Boolean,
        thumbnailUrl: String
    ) {
        currentArtworkUrl = thumbnailUrl
        artworkFetchJob?.cancel()
        artworkFetchJob = serviceScope.launch {
            val loadedBitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val request = Request.Builder()
                        .url(thumbnailUrl)
                        .get()
                        .build()
                    artworkHttpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@use null
                        val bytes = response.body?.bytes() ?: return@use null
                        if (bytes.isEmpty()) return@use null
                        val options = BitmapFactory.Options().apply {
                            inPreferredConfig = Bitmap.Config.ARGB_8888
                        }
                        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                            ?: return@use null
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                            decoded.config == Bitmap.Config.HARDWARE
                        ) {
                            decoded.copy(Bitmap.Config.ARGB_8888, false)
                        } else {
                            decoded
                        }
                    }
                }.getOrNull()
            }

            if (loadedBitmap != null && !loadedBitmap.isRecycled && currentArtworkUrl == thumbnailUrl) {
                currentArtworkBitmap = loadedBitmap
                val activeTitle = lastTitle.ifBlank { title }
                val activeAuthor = lastAuthor.ifBlank { author }
                val activePlaying = lastPlayingState
                val activeLive = lastLiveState || isLive
                updateMediaSessionMetadataAndState(
                    tabId = tabId,
                    title = activeTitle,
                    author = activeAuthor,
                    isPlaying = activePlaying,
                    isLive = activeLive,
                    artwork = loadedBitmap
                )
                val updatedNotification = buildMediaNotification(
                    tabId = tabId,
                    title = activeTitle,
                    author = activeAuthor,
                    isPlaying = activePlaying,
                    isLive = activeLive,
                    artwork = loadedBitmap
                )
                runCatching {
                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    manager?.notify(NOTIFICATION_ID, updatedNotification)
                }
            }
        }
    }

    private fun postOrUpdateForegroundNotification(notification: Notification) {
        if (!isForegroundStarted) {
            val started = startForegroundCompat(notification)
            if (started) {
                isForegroundStarted = true
                return
            }
        }
        runCatching {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun startForegroundCompat(notification: Notification): Boolean {
        return runCatching {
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
            true
        }.getOrDefault(false)
    }

    private fun stopForegroundCompat() {
        runCatching {
            stopForeground(STOP_FOREGROUND_REMOVE)
        }
    }

    private fun buildMediaNotification(
        tabId: String,
        title: String,
        author: String,
        isPlaying: Boolean,
        isLive: Boolean,
        artwork: Bitmap?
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

        val previousIntent = Intent(this, MediaPlaybackService::class.java).apply {
            setPackage(packageName)
            action = ACTION_PREVIOUS
            putExtra(EXTRA_TAB_ID, tabId)
            putExtra(EXTRA_EXPLICIT_USER_ACTION, true)
        }
        val previousPendingIntent = PendingIntent.getService(
            this,
            3,
            previousIntent,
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

        val nextIntent = Intent(this, MediaPlaybackService::class.java).apply {
            setPackage(packageName)
            action = ACTION_NEXT
            putExtra(EXTRA_TAB_ID, tabId)
            putExtra(EXTRA_EXPLICIT_USER_ACTION, true)
        }
        val nextPendingIntent = PendingIntent.getService(
            this,
            4,
            nextIntent,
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
        val statusText = when {
            isLive && isPlaying -> if (author.isNotBlank()) "$author • LIVE" else "LIVE • Playing in background"
            isLive -> if (author.isNotBlank()) "$author • LIVE (Paused)" else "LIVE • Paused"
            author.isNotBlank() -> author
            isPlaying -> "Playing in background • $brandLabel"
            else -> "Paused • $brandLabel"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_vidtube)
            .setSubText(if (isLive) "$brandLabel • LIVE" else brandLabel)
            .setContentTitle(title)
            .setContentText(statusText)
            .setContentIntent(contentPendingIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "Previous", previousPendingIntent)
            .addAction(playPauseIcon, playPauseLabel, togglePendingIntent)
            .addAction(android.R.drawable.ic_media_next, "Next", nextPendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)

        ensureMediaSession()
        mediaSession?.sessionToken?.let { token ->
            builder.setStyle(
                MediaNotificationCompat.MediaStyle()
                    .setMediaSession(token)
                    .setShowActionsInCompactView(0, 1, 2)
            )
        }

        val safeArtwork = artwork?.takeIf { !it.isRecycled }
        if (safeArtwork != null) {
            runCatching { builder.setLargeIcon(safeArtwork) }
        }

        return builder.build()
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
        const val ACTION_PREVIOUS = "com.example.browser.action.SKIP_PREVIOUS"
        const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.browser.action.TOGGLE_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.browser.action.SKIP_NEXT"
        const val ACTION_STOP_SERVICE = "com.example.browser.action.STOP_MEDIA_SERVICE"

        private const val EXTRA_TAB_ID = "extra_tab_id"
        private const val EXTRA_MEDIA_TITLE = "extra_media_title"
        private const val EXTRA_MEDIA_AUTHOR = "extra_media_author"
        private const val EXTRA_THUMBNAIL_URL = "extra_thumbnail_url"
        private const val EXTRA_IS_PLAYING = "extra_is_playing"
        private const val EXTRA_IS_LIVE = "extra_is_live"
        private const val EXTRA_EXPLICIT_USER_ACTION = "extra_explicit_user_action"

        private val artworkHttpClient: OkHttpClient by lazy {
            VidTubeNetworkShared.baseHttpClient.newBuilder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }

        @Volatile
        var onTogglePlayPauseCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onPlayCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onPauseCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onSkipPreviousCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onSkipNextCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        var onStopMediaCallback: ((tabId: String) -> Unit)? = null

        @Volatile
        private var isServiceRunning: Boolean = false

        @Volatile
        private var lastTabId: String = ""

        @Volatile
        private var lastTitle: String = ""

        @Volatile
        private var lastAuthor: String = ""

        @Volatile
        private var lastThumbnailUrl: String = ""

        @Volatile
        private var lastPlayingState: Boolean = false

        @Volatile
        private var lastLiveState: Boolean = false

        private fun resetStaticState() {
            isServiceRunning = false
            lastTabId = ""
            lastTitle = ""
            lastAuthor = ""
            lastThumbnailUrl = ""
            lastPlayingState = false
            lastLiveState = false
        }

        fun startOrUpdate(
            context: Context,
            tabId: String,
            title: String,
            isPlaying: Boolean,
            author: String = "",
            thumbnailUrl: String = "",
            isLive: Boolean = false
        ) {
            val cleanTitle = title.trim().ifBlank { "Background Media" }
            val cleanAuthor = author.trim()
            val cleanThumb = thumbnailUrl.trim()

            if (isServiceRunning &&
                lastTabId == tabId &&
                lastTitle == cleanTitle &&
                lastAuthor == cleanAuthor &&
                lastThumbnailUrl == cleanThumb &&
                lastPlayingState == isPlaying &&
                lastLiveState == isLive
            ) {
                return
            }
            runCatching {
                val appContext = context.applicationContext
                val intent = Intent(appContext, MediaPlaybackService::class.java).apply {
                    action = ACTION_START_OR_UPDATE
                    putExtra(EXTRA_TAB_ID, tabId)
                    putExtra(EXTRA_MEDIA_TITLE, cleanTitle)
                    putExtra(EXTRA_MEDIA_AUTHOR, cleanAuthor)
                    putExtra(EXTRA_THUMBNAIL_URL, cleanThumb)
                    putExtra(EXTRA_IS_PLAYING, isPlaying)
                    putExtra(EXTRA_IS_LIVE, isLive)
                }
                if (!isServiceRunning) {
                    runCatching {
                        ContextCompat.startForegroundService(appContext, intent)
                        isServiceRunning = true
                    }.onFailure {
                        // Fallback if Android 12+ blocks foreground start while already backgrounded
                        runCatching {
                            appContext.startService(intent)
                            isServiceRunning = true
                        }
                    }
                } else {
                    runCatching {
                        appContext.startService(intent)
                    }.onFailure {
                        runCatching {
                            ContextCompat.startForegroundService(appContext, intent)
                        }
                    }
                }
                lastTabId = tabId
                lastTitle = cleanTitle
                lastAuthor = cleanAuthor
                lastThumbnailUrl = cleanThumb
                lastPlayingState = isPlaying
                lastLiveState = isLive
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
