package com.example

import android.Manifest
import android.app.KeyguardManager
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.PictureInPictureUiState
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.util.Rational
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.browser.YouTubeStreamExtractor
import com.example.ui.components.NativePlayerUiState
import com.example.ui.components.NativeYouTubePlayerEngine
import com.example.ui.screens.VideosHubScreen
import com.example.ui.screens.openUrlInBravoOrExternalBrowser
import com.example.ui.theme.BravoTheme
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.update.UpdateChecker
import com.example.update.UpdateDownloadService
import com.example.update.VidTubeMessagingService
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val backgroundMediaObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            NativeYouTubePlayerEngine.notifyAppBackgrounded(
                inBackground = false,
                allowBackgroundPlayback = true
            )
        }

        override fun onStop(owner: LifecycleOwner) {
            val allowBackgroundAudio = isBackgroundAudioEnabled(applicationContext)
            if (!allowBackgroundAudio) {
                NativeYouTubePlayerEngine.pauseIfBackgroundPlaybackDisabled()
                return
            }
            NativeYouTubePlayerEngine.notifyAppBackgrounded(
                inBackground = true,
                allowBackgroundPlayback = true
            )
            val nativeState = NativeYouTubePlayerEngine.state.value
            if (nativeState.stream != null) {
                val activelyPlaying = NativeYouTubePlayerEngine.isActivelyPlaying() ||
                    (NativeYouTubePlayerEngine.isInPipExitResumeGuard() &&
                        !NativeYouTubePlayerEngine.isUserExplicitlyPaused())
                MediaPlaybackService.startOrUpdate(
                    context = applicationContext,
                    tabId = nativeState.activeTabId.orEmpty(),
                    title = nativeState.stream.title,
                    isPlaying = activelyPlaying,
                    author = nativeState.stream.author,
                    thumbnailUrl = nativeState.stream.thumbnailUrl.ifBlank {
                        "https://i.ytimg.com/vi/${nativeState.stream.videoId}/hqdefault.jpg"
                    },
                    isLive = nativeState.isLive || nativeState.stream.isLive
                )
            } else {
                MediaPlaybackService.stop(applicationContext)
            }
        }
    }

    private fun isScreenOffOrLocked(): Boolean {
        val powerManager = runCatching {
            getSystemService(Context.POWER_SERVICE) as? PowerManager
        }.getOrNull()
        val keyguardManager = runCatching {
            getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        }.getOrNull()
        val screenOff = powerManager?.isInteractive == false
        val keyguardLocked = keyguardManager?.isKeyguardLocked == true
        return screenOff || keyguardLocked
    }

    private val screenUnlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    NativeYouTubePlayerEngine.onScreenLocked()
                }
                Intent.ACTION_USER_PRESENT -> {
                    NativeYouTubePlayerEngine.onScreenUnlocked()
                    NativeYouTubePlayerEngine.recoverVideoSurfaceOnResume(forceResize = true)
                }
            }
        }
    }

    private val pipSourceRectHint = Rect()
    private var isPipReceiverRegistered = false
    private var isCurrentlyInPipMode = false
    private var wasInPipModeBeforeStop = false
    private var exitingFromPip = false
    private var wasPlayingBeforePipExit = false

    private val pipActionsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_PIP_TOGGLE_PLAY_PAUSE -> {
                    if (NativeYouTubePlayerEngine.state.value.stream != null) {
                        NativeYouTubePlayerEngine.togglePlayPause()
                        syncPipParams()
                    }
                }
                ACTION_PIP_NEXT -> {
                    onPipNextVideoRequested?.invoke()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureVidTubeCoilImageLoader(applicationContext)
        VidTubeMessagingService.syncTopicSubscriptionOnStartup(applicationContext)
        _pipEnabledState.value = isPipEnabled(applicationContext)
        _hdThumbnailsEnabledState.value = isHdThumbnailsEnabled(applicationContext)
        _autoplayNextEnabledState.value = isAutoplayNextEnabled(applicationContext)
                _autoClearCacheOnExitState.value = isAutoClearCacheOnExitEnabled(applicationContext)
                handleUpdateNotificationIntent(intent)
        handleExternalYouTubeIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        // Bind MediaPlaybackService notification action callbacks directly to NativeYouTubePlayerEngine
        MediaPlaybackService.onTogglePlayPauseCallback = { _ ->
            if (NativeYouTubePlayerEngine.state.value.stream != null) {
                NativeYouTubePlayerEngine.togglePlayPause()
            }
        }
        MediaPlaybackService.onPlayCallback = { _ ->
            val current = NativeYouTubePlayerEngine.state.value
            if (current.stream != null && !current.isPlaying) {
                NativeYouTubePlayerEngine.togglePlayPause()
            }
        }
        MediaPlaybackService.onPauseCallback = { _ ->
            val current = NativeYouTubePlayerEngine.state.value
            if (current.stream != null && current.isPlaying) {
                NativeYouTubePlayerEngine.togglePlayPause()
            }
        }
        MediaPlaybackService.onStopMediaCallback = { _ ->
            if (NativeYouTubePlayerEngine.state.value.stream != null) {
                NativeYouTubePlayerEngine.pauseIfBackgroundPlaybackDisabled()
            }
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(backgroundMediaObserver)
        runCatching {
            val screenFilter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            ContextCompat.registerReceiver(
                this,
                screenUnlockReceiver,
                screenFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialDarkTheme = prefs.getBoolean(KEY_IS_DARK_THEME, true)

        setContent {
            val nativePlayerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
            val pipEnabled by pipEnabledState.collectAsStateWithLifecycle()
            val isMinimizedToMiniPlayer by isMinimizedToMiniPlayerFlow.collectAsStateWithLifecycle()
            val isAudioOnlyMusicSession by isAudioOnlyMusicSessionFlow.collectAsStateWithLifecycle()
            val coroutineScope = rememberCoroutineScope()
            var isDarkTheme by remember { mutableStateOf(initialDarkTheme) }
            var statusBanner by remember { mutableStateOf<String?>(null) }
            var bannerJob by remember { mutableStateOf<Job?>(null) }

            LaunchedEffect(
                nativePlayerState.stream?.videoId,
                nativePlayerState.isPlaying,
                nativePlayerState.isAudioOnlyMode,
                pipEnabled,
                isMinimizedToMiniPlayer,
                isAudioOnlyMusicSession
            ) {
                syncPipParams(
                    nativeState = nativePlayerState,
                    pipEnabled = pipEnabled,
                    isMinimizedToMiniPlayer = isMinimizedToMiniPlayer,
                    isAudioOnlyMusicSession = isAudioOnlyMusicSession
                )
            }

            fun showTransientStatus(message: String) {
                statusBanner = message
                bannerJob?.cancel()
                bannerJob = coroutineScope.launch {
                    delay(3200L)
                    if (statusBanner == message) {
                        statusBanner = null
                    }
                }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { /* notification permission handled gracefully */ }
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        runCatching {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }.onFailure {
                            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
                        }
                    }
                }
            }

            // Sync edge-to-edge system bar icon contrast and immersive fullscreen system bars
            LaunchedEffect(isDarkTheme, nativePlayerState.isFullscreen) {
                val darkBars = isDarkTheme || nativePlayerState.isFullscreen
                val barColor = when {
                    nativePlayerState.isFullscreen -> android.graphics.Color.BLACK
                    isDarkTheme -> android.graphics.Color.parseColor("#0B0E14")
                    else -> android.graphics.Color.parseColor("#F8FAFC")
                }
                val barStyle = if (darkBars) {
                    SystemBarStyle.dark(barColor)
                } else {
                    SystemBarStyle.light(barColor, barColor)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                WindowCompat.setDecorFitsSystemWindows(window, false)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkBars
                controller.isAppearanceLightNavigationBars = !darkBars
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (nativePlayerState.isFullscreen) {
                    controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
                }
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            }

            BravoTheme(
                darkTheme = isDarkTheme,
                isFullscreenVideo = nativePlayerState.isFullscreen
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .let {
                            if (!nativePlayerState.isFullscreen) {
                                it.statusBarsPadding().displayCutoutPadding()
                            } else {
                                it
                            }
                        }
                        .imePadding()
                ) {
                    VideosHubScreen(
                        coolEcoMode = true,
                        onBackToBrowser = {},
                        onOpenInBrowserTab = { url ->
                            openUrlInBravoOrExternalBrowser(this@MainActivity, url)
                        },
                        onShowStatusNotice = { msg -> showTransientStatus(msg) },
                        isStandaloneVideosApp = true,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val nextDark = !isDarkTheme
                            isDarkTheme = nextDark
                            prefs.edit().putBoolean(KEY_IS_DARK_THEME, nextDark).apply()
                        }
                    )

                    var lastBannerText by remember { mutableStateOf("") }
                    if (statusBanner != null) {
                        lastBannerText = statusBanner.orEmpty()
                    }
                    AnimatedVisibility(
                        visible = statusBanner != null,
                        enter = fadeIn(tween(160)) + slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { it / 2 },
                        exit = fadeOut(tween(180)) + slideOutVertically(tween(160)) { it / 3 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                    ) {
                        if (lastBannerText.isNotEmpty()) {
                            FloatingStatusBanner(message = lastBannerText)
                        }
                    }
                }
            }
        }
    }

       override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateNotificationIntent(intent)
        handleExternalYouTubeIntent(intent)
    }

    private fun handleExternalYouTubeIntent(intent: Intent?) {
        if (intent == null) return
        val rawUrl = when (intent.action) {
            Intent.ACTION_VIEW -> intent.dataString
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            else -> null
        }?.trim().orEmpty()
        if (rawUrl.isBlank()) return
        val videoId = YouTubeStreamExtractor.extractVideoId(rawUrl)
        if (!videoId.isNullOrBlank()) {
            _pendingExternalVideoIdFlow.value = videoId
            intent.data = null
            intent.removeExtra(Intent.EXTRA_TEXT)
        }
    }

    private fun handleUpdateNotificationIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(UpdateDownloadService.EXTRA_INSTALL_READY_UPDATE, false)) {
            intent.removeExtra(UpdateDownloadService.EXTRA_INSTALL_READY_UPDATE)
            UpdateChecker.installReadyUpdateIfAvailable(this)
            return
        }
        if (intent.getBooleanExtra(UpdateDownloadService.EXTRA_OPEN_UPDATE_PROGRESS, false)) {
            intent.removeExtra(UpdateDownloadService.EXTRA_OPEN_UPDATE_PROGRESS)
            UpdateChecker.openUpdatePopup()
            return
        }
        if (intent.getBooleanExtra(VidTubeMessagingService.EXTRA_OPEN_UPDATE_DIALOG, false)) {
            intent.removeExtra(VidTubeMessagingService.EXTRA_OPEN_UPDATE_DIALOG)
            UpdateChecker.openUpdatePopup()
        }
    }

    private fun supportsSystemPip(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    private fun shouldEnterPip(
        nativeState: NativePlayerUiState = NativeYouTubePlayerEngine.state.value,
        pipEnabled: Boolean = _pipEnabledState.value,
        isMinimizedToMiniPlayer: Boolean = _isMinimizedToMiniPlayerFlow.value,
        isAudioOnlyMusicSession: Boolean = _isAudioOnlyMusicSessionFlow.value
    ): Boolean {
        if (!supportsSystemPip()) return false
        if (!pipEnabled) return false
        if (isMinimizedToMiniPlayer) return false
        if (nativeState.isAudioOnlyMode || isAudioOnlyMusicSession) return false
        return nativeState.stream != null && nativeState.isPlaying
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildPipParams(
        nativeState: NativePlayerUiState = NativeYouTubePlayerEngine.state.value,
        shouldAutoEnter: Boolean = shouldEnterPip(nativeState = nativeState)
    ): PictureInPictureParams {
        val isPlaying = nativeState.stream != null && nativeState.isPlaying
        val playPauseIntent = Intent(ACTION_PIP_TOGGLE_PLAY_PAUSE).setPackage(packageName)
        val playPausePendingIntent = PendingIntent.getBroadcast(
            this,
            REQUEST_CODE_PIP_PLAY_PAUSE,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val playPauseIcon = Icon.createWithResource(
            this,
            if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        )
        val playPauseLabel = if (isPlaying) "Pause" else "Play"
        val playPauseAction = RemoteAction(
            playPauseIcon,
            playPauseLabel,
            playPauseLabel,
            playPausePendingIntent
        )

        val nextIntent = Intent(ACTION_PIP_NEXT).setPackage(packageName)
        val nextPendingIntent = PendingIntent.getBroadcast(
            this,
            REQUEST_CODE_PIP_NEXT,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextIcon = Icon.createWithResource(this, android.R.drawable.ic_media_next)
        val nextAction = RemoteAction(
            nextIcon,
            "Next",
            "Play next video",
            nextPendingIntent
        )

        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(listOf(playPauseAction, nextAction))

        if (!pipSourceRectHint.isEmpty) {
            builder.setSourceRectHint(Rect(pipSourceRectHint))
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(shouldAutoEnter)
            builder.setSeamlessResizeEnabled(true)
        }

        return builder.build()
    }

    private fun syncPipParams(
        nativeState: NativePlayerUiState = NativeYouTubePlayerEngine.state.value,
        pipEnabled: Boolean = _pipEnabledState.value,
        isMinimizedToMiniPlayer: Boolean = _isMinimizedToMiniPlayerFlow.value,
        isAudioOnlyMusicSession: Boolean = _isAudioOnlyMusicSessionFlow.value
    ) {
        if (!supportsSystemPip()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val autoEnter = shouldEnterPip(
                nativeState = nativeState,
                pipEnabled = pipEnabled,
                isMinimizedToMiniPlayer = isMinimizedToMiniPlayer,
                isAudioOnlyMusicSession = isAudioOnlyMusicSession
            )
            runCatching {
                setPictureInPictureParams(
                    buildPipParams(
                        nativeState = nativeState,
                        shouldAutoEnter = autoEnter
                    )
                )
            }
        }
    }

    fun updatePipSourceRect(rect: Rect) {
        if (pipSourceRectHint == rect) return
        pipSourceRectHint.set(rect)
        syncPipParams()
    }

    fun updatePipPlaybackContext(
        isMinimizedToMiniPlayer: Boolean,
        isAudioOnlyMusicSession: Boolean
    ) {
        Companion.updatePipPlaybackContext(
            isMinimizedToMiniPlayer = isMinimizedToMiniPlayer,
            isAudioOnlyMusicSession = isAudioOnlyMusicSession
        )
        syncPipParams(
            isMinimizedToMiniPlayer = isMinimizedToMiniPlayer,
            isAudioOnlyMusicSession = isAudioOnlyMusicSession
        )
    }

    fun enterVidTubePip(): Boolean {
        if (!supportsSystemPip()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (isInPictureInPictureMode) return true
        val nativeState = NativeYouTubePlayerEngine.state.value
        if (nativeState.stream == null) return false
        if (_isMinimizedToMiniPlayerFlow.value) return false
        if (nativeState.isAudioOnlyMode || _isAudioOnlyMusicSessionFlow.value) return false
        return runCatching {
            enterPictureInPictureMode(
                buildPipParams(
                    nativeState = nativeState,
                    shouldAutoEnter = shouldEnterPip(nativeState = nativeState)
                )
            )
        }.getOrDefault(false)
    }

    private fun registerPipActionsReceiver() {
        if (isPipReceiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(ACTION_PIP_TOGGLE_PLAY_PAUSE)
            addAction(ACTION_PIP_NEXT)
        }
        runCatching {
            ContextCompat.registerReceiver(
                this,
                pipActionsReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            isPipReceiverRegistered = true
        }
    }

    private fun unregisterPipActionsReceiver() {
        if (!isPipReceiverRegistered) return
        runCatching { unregisterReceiver(pipActionsReceiver) }
        isPipReceiverRegistered = false
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT in Build.VERSION_CODES.O..Build.VERSION_CODES.R &&
            !isInPictureInPictureMode &&
            shouldEnterPip()
        ) {
            runCatching {
                enterPictureInPictureMode(buildPipParams())
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val pipExitQualityLocked = exitingFromPip || NativeYouTubePlayerEngine.isExitingFromPipQualityLocked()
        val screenLockQualityLocked = NativeYouTubePlayerEngine.isScreenLockQualityLocked()
        if (!pipExitQualityLocked && !screenLockQualityLocked) {
            exitingFromPip = false
            NativeYouTubePlayerEngine.notifyTrueBackgroundStateChanged(inTrueBackground = false)
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        val wasInPip = isCurrentlyInPipMode
        isCurrentlyInPipMode = isInPictureInPictureMode
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        _isInPictureInPictureModeFlow.value = isInPictureInPictureMode
        _isTransitioningToPipFlow.value = false
        if (isInPictureInPictureMode) {
            UpdateChecker.setHostForeground(inForeground = false)
            wasInPipModeBeforeStop = true
            exitingFromPip = false
            wasPlayingBeforePipExit = false
            registerPipActionsReceiver()
            syncPipParams()
            NativeYouTubePlayerEngine.setInPipMode(true)
            NativeYouTubePlayerEngine.notifyTrueBackgroundStateChanged(inTrueBackground = false)
            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
        } else {
            NativeYouTubePlayerEngine.setInPipMode(false)
            if (wasInPip || wasInPipModeBeforeStop) {
                exitingFromPip = true
                wasPlayingBeforePipExit = NativeYouTubePlayerEngine.isActivelyPlaying() &&
                    !NativeYouTubePlayerEngine.isUserExplicitlyPaused()
                NativeYouTubePlayerEngine.onPipExited(wasPlayingBeforeExit = wasPlayingBeforePipExit)
            }
            unregisterPipActionsReceiver()
            syncPipParams()
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onPictureInPictureUiStateChanged(pipState: PictureInPictureUiState) {
        super.onPictureInPictureUiStateChanged(pipState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            _isTransitioningToPipFlow.value = pipState.isTransitioningToPip
        }
    }

    override fun onResume() {
        super.onResume()
        wasInPipModeBeforeStop = false
        wasPlayingBeforePipExit = false
        _isTransitioningToPipFlow.value = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !isInPictureInPictureMode) {
            isCurrentlyInPipMode = false
            _isInPictureInPictureModeFlow.value = false
            NativeYouTubePlayerEngine.setInPipMode(false)
        }
        val isResumedFullApp = !(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode)
        UpdateChecker.setHostForeground(inForeground = isResumedFullApp)
        syncPipParams()
        val pipExitQualityLocked = exitingFromPip || NativeYouTubePlayerEngine.isExitingFromPipQualityLocked()
        val screenLockQualityLocked = NativeYouTubePlayerEngine.isScreenLockQualityLocked()
        if (!pipExitQualityLocked && !screenLockQualityLocked) {
            exitingFromPip = false
            NativeYouTubePlayerEngine.notifyTrueBackgroundStateChanged(inTrueBackground = false)
            if (!NativeYouTubePlayerEngine.isActivelyPlaying()) {
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            }
        } else if (screenLockQualityLocked && !isScreenOffOrLocked()) {
            NativeYouTubePlayerEngine.onScreenUnlocked()
        }
    }

    override fun onStop() {
        super.onStop()
        UpdateChecker.setHostForeground(inForeground = false)
        val currentlyInPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode
        // Detect exiting PiP to background EVEN when Android invokes onStop() before onPictureInPictureModeChanged(false).
        // Never step down to 144p Background Data Saver when exiting PiP for background playback.
        val isExitingPipNow = !currentlyInPip && (
            wasInPipModeBeforeStop ||
                isCurrentlyInPipMode ||
                exitingFromPip ||
                NativeYouTubePlayerEngine.isExitingFromPipQualityLocked()
        )
        val isScreenLockedNow = isScreenOffOrLocked() || NativeYouTubePlayerEngine.isScreenLocked()
        if (isExitingPipNow) {
            exitingFromPip = true
            val shouldKeepPlayingFromPip = (wasPlayingBeforePipExit || NativeYouTubePlayerEngine.isActivelyPlaying()) &&
                !NativeYouTubePlayerEngine.isUserExplicitlyPaused()
            NativeYouTubePlayerEngine.onPipExited(wasPlayingBeforeExit = shouldKeepPlayingFromPip)
        } else if (isScreenLockedNow) {
            // Screen locked while playing: NEVER step down to 144p Data Saver and never restore on unlock
            exitingFromPip = false
            NativeYouTubePlayerEngine.onScreenLocked()
        } else if (!currentlyInPip && !isChangingConfigurations) {
            exitingFromPip = false
            NativeYouTubePlayerEngine.notifyTrueBackgroundStateChanged(inTrueBackground = true)
        }
        if ((wasInPipModeBeforeStop || isCurrentlyInPipMode) && !currentlyInPip) {
            wasInPipModeBeforeStop = false
            isCurrentlyInPipMode = false
            _isInPictureInPictureModeFlow.value = false
            val shouldKeepPlayingFromPip = (wasPlayingBeforePipExit || NativeYouTubePlayerEngine.isActivelyPlaying()) &&
                !NativeYouTubePlayerEngine.isUserExplicitlyPaused()
            wasPlayingBeforePipExit = false
            unregisterPipActionsReceiver()
            val allowBackgroundAudio = isBackgroundAudioEnabled(applicationContext)
            if (allowBackgroundAudio) {
                NativeYouTubePlayerEngine.notifyAppBackgrounded(
                    inBackground = true,
                    allowBackgroundPlayback = true
                )
                if (shouldKeepPlayingFromPip) {
                    NativeYouTubePlayerEngine.ensurePipExitPlaybackContinuity("[150, 450, 900]")
                }
                val nativeState = NativeYouTubePlayerEngine.state.value
                if (nativeState.stream != null) {
                    val activelyPlaying = NativeYouTubePlayerEngine.isActivelyPlaying() ||
                        shouldKeepPlayingFromPip
                    MediaPlaybackService.startOrUpdate(
                        context = applicationContext,
                        tabId = nativeState.activeTabId.orEmpty(),
                        title = nativeState.stream.title,
                        isPlaying = activelyPlaying,
                        author = nativeState.stream.author,
                        thumbnailUrl = nativeState.stream.thumbnailUrl.ifBlank {
                            "https://i.ytimg.com/vi/${nativeState.stream.videoId}/hqdefault.jpg"
                        },
                        isLive = nativeState.isLive || nativeState.stream.isLive
                    )
                }
            } else {
                NativeYouTubePlayerEngine.pauseIfBackgroundPlaybackDisabled()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            if (!NativeYouTubePlayerEngine.isActivelyPlaying() &&
                !NativeYouTubePlayerEngine.isExitingFromPipQualityLocked()
            ) {
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            }
            if (NativeYouTubePlayerEngine.state.value.isFullscreen) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
            }
        }
    }

    override fun onDestroy() {
        unregisterPipActionsReceiver()
        _isInPictureInPictureModeFlow.value = false
        _isTransitioningToPipFlow.value = false
        runCatching { unregisterReceiver(screenUnlockReceiver) }
        ProcessLifecycleOwner.get().lifecycle.removeObserver(backgroundMediaObserver)
        super.onDestroy()
    }

    companion object {
        private const val PREFS_NAME = "vidtube_standalone_prefs"
        private const val KEY_IS_DARK_THEME = "is_dark_theme"
        private const val KEY_PIP_ENABLED = "pip_enabled"
        private const val KEY_HD_THUMBNAILS_ENABLED = "hd_thumbnails_enabled"
        private const val KEY_AUTOPLAY_NEXT_ENABLED = "autoplay_next_enabled"
        private const val KEY_BACKGROUND_AUDIO_ENABLED = "background_audio_enabled"
        private const val KEY_AUTO_CLEAR_CACHE_ON_EXIT = "auto_clear_cache_on_exit"

        const val ACTION_PIP_TOGGLE_PLAY_PAUSE = "com.example.vidtube.action.PIP_TOGGLE_PLAY_PAUSE"
        const val ACTION_PIP_NEXT = "com.example.vidtube.action.PIP_NEXT"
        private const val REQUEST_CODE_PIP_PLAY_PAUSE = 4101
        private const val REQUEST_CODE_PIP_NEXT = 4102

        private val coilInitialized = AtomicBoolean(false)

        private val _pipEnabledState = MutableStateFlow(true)
        val pipEnabledState: StateFlow<Boolean> = _pipEnabledState.asStateFlow()

        private val _hdThumbnailsEnabledState = MutableStateFlow(false)
        val hdThumbnailsEnabledState: StateFlow<Boolean> = _hdThumbnailsEnabledState.asStateFlow()

        private val _autoplayNextEnabledState = MutableStateFlow(true)
        val autoplayNextEnabledState: StateFlow<Boolean> = _autoplayNextEnabledState.asStateFlow()

        private val _autoClearCacheOnExitState = MutableStateFlow(false)
        val autoClearCacheOnExitState: StateFlow<Boolean> = _autoClearCacheOnExitState.asStateFlow()

        private val _isInPictureInPictureModeFlow = MutableStateFlow(false)
        val isInPictureInPictureModeFlow: StateFlow<Boolean> = _isInPictureInPictureModeFlow.asStateFlow()

        private val _isTransitioningToPipFlow = MutableStateFlow(false)
        val isTransitioningToPipFlow: StateFlow<Boolean> = _isTransitioningToPipFlow.asStateFlow()

        private val _isMinimizedToMiniPlayerFlow = MutableStateFlow(false)
        val isMinimizedToMiniPlayerFlow: StateFlow<Boolean> = _isMinimizedToMiniPlayerFlow.asStateFlow()

        private val _isAudioOnlyMusicSessionFlow = MutableStateFlow(false)
        val isAudioOnlyMusicSessionFlow: StateFlow<Boolean> = _isAudioOnlyMusicSessionFlow.asStateFlow()

               private val _pendingExternalVideoIdFlow = MutableStateFlow<String?>(null)
        val pendingExternalVideoIdFlow: StateFlow<String?> = _pendingExternalVideoIdFlow.asStateFlow()

        fun consumeExternalVideoId() {
            _pendingExternalVideoIdFlow.value = null
        }

        @Volatile
        var onPipNextVideoRequested: (() -> Unit)? = null

        fun isPipEnabled(context: Context): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_PIP_ENABLED, true)
            _pipEnabledState.value = enabled
            return enabled
        }

        fun setPipEnabled(context: Context, enabled: Boolean) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_PIP_ENABLED, enabled).apply()
            _pipEnabledState.value = enabled
        }

        fun isHdThumbnailsEnabled(context: Context): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_HD_THUMBNAILS_ENABLED, false)
            _hdThumbnailsEnabledState.value = enabled
            return enabled
        }

        fun setHdThumbnailsEnabled(context: Context, enabled: Boolean) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_HD_THUMBNAILS_ENABLED, enabled).apply()
            _hdThumbnailsEnabledState.value = enabled
        }

        fun isAutoplayNextEnabled(context: Context): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_AUTOPLAY_NEXT_ENABLED, true)
            _autoplayNextEnabledState.value = enabled
            return enabled
        }

        fun setAutoplayNextEnabled(context: Context, enabled: Boolean) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_AUTOPLAY_NEXT_ENABLED, enabled).apply()
            _autoplayNextEnabledState.value = enabled
        }
        fun isAutoClearCacheOnExitEnabled(context: Context): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_AUTO_CLEAR_CACHE_ON_EXIT, false)
            _autoClearCacheOnExitState.value = enabled
            return enabled
        }

        fun setAutoClearCacheOnExitEnabled(context: Context, enabled: Boolean) {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_AUTO_CLEAR_CACHE_ON_EXIT, enabled).apply()
            _autoClearCacheOnExitState.value = enabled
        }

        fun clearAppCacheSafely(context: Context) {
            val appContext = context.applicationContext
            runCatching { Coil.imageLoader(appContext).memoryCache?.clear() }
            Thread {
                runCatching {
                    appContext.cacheDir?.listFiles()?.forEach { file ->
                        file.deleteRecursively()
                    }
                }
                runCatching {
                    appContext.externalCacheDir?.listFiles()?.forEach { file ->
                        file.deleteRecursively()
                    }
                }
            }.start()
        }


        fun isBackgroundAudioEnabled(context: Context): Boolean {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_BACKGROUND_AUDIO_ENABLED, true)
        }

        fun updatePipPlaybackContext(
            isMinimizedToMiniPlayer: Boolean,
            isAudioOnlyMusicSession: Boolean
        ) {
            _isMinimizedToMiniPlayerFlow.value = isMinimizedToMiniPlayer
            _isAudioOnlyMusicSessionFlow.value = isAudioOnlyMusicSession
        }

        private fun ensureVidTubeCoilImageLoader(appContext: Context) {
            if (!coilInitialized.compareAndSet(false, true)) return
            val imageLoader = ImageLoader.Builder(appContext)
                .allowRgb565(true)
                .crossfade(false)
                .memoryCache {
                    MemoryCache.Builder(appContext)
                        .maxSizePercent(0.25)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(appContext.cacheDir.resolve("vidtube_coil_disk_cache"))
                        .maxSizeBytes(100L * 1024L * 1024L)
                        .build()
                }
                .respectCacheHeaders(false)
                .build()
            Coil.setImageLoader(imageLoader)
        }
    }
}

@Composable
private fun FloatingStatusBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    val bannerGreen = Color(0xFF10B981)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, bannerGreen.copy(alpha = 0.55f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = bannerGreen,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
