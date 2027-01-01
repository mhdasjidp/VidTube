package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.MainActivity
import com.example.MediaPlaybackService
import com.example.browser.BackgroundAwareWebView
import com.example.browser.ExtractedYouTubeStream
import com.example.browser.SleepTimerManager
import com.example.browser.VideoFeedItem
import com.example.browser.WatchProgressStore
import com.example.browser.YouTubeQualityOption
import com.example.browser.YouTubeStreamExtractor
import com.example.browser.NativeBackgroundAudioPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.privacy.AdBlockerEngine
import com.example.privacy.YouTubeAdShield
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class YouTubeCaptionTrack(
    val languageCode: String,
    val languageName: String,
    val displayName: String,
    val kind: String = "",
    val vssId: String = "",
    val isDefault: Boolean = false
) {
    val menuLabel: String
        get() {
            val base = displayName.ifBlank { languageName.ifBlank { languageCode } }
            val isAuto = kind.equals("asr", ignoreCase = true) ||
                vssId.startsWith("a.", ignoreCase = true)
            return if (isAuto && !base.contains("auto", ignoreCase = true)) {
                "$base (Auto)"
            } else {
                base
            }
        }
}

@Immutable
data class YouTubeAudioTrack(
    val index: Int,
    val name: String,
    val id: String = "",
    val isActive: Boolean = false
)

enum class InTreePlayerMenu {
    NONE,
    SETTINGS,
    SUBTITLES,
    QUALITY,
    SPEED,
    AUDIO_TRACK,
    SLEEP_TIMER
}

@Immutable
data class PlaybackProgressState(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val liveEdgeSeconds: Double = 0.0,
    val liveDvrStartSeconds: Double = 0.0
)

@Immutable
data class NativePlayerUiState(
    val activeTabId: String? = null,
    val videoId: String? = null,
    val playbackRequestId: Long = 0L,
    val isExtracting: Boolean = false,
    val isPlayerReady: Boolean = false,
    val stream: ExtractedYouTubeStream? = null,
    val selectedQuality: YouTubeQualityOption = YouTubeQualityOption.Q_360P,
    val resolvedQualityBadge: String = "360p",
    val availableYtQualityLevels: List<String> = emptyList(),
    val playbackSpeed: Float = 1.0f,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isVideoReadyForDisplay: Boolean = false,
    val hasFatalPlaybackError: Boolean = false,
    val isAudioOnlyMode: Boolean = false,
    val isFullscreen: Boolean = false,
    val isMuted: Boolean = false,
    val captionsEnabled: Boolean = false,
    val availableCaptionTracks: List<YouTubeCaptionTrack> = emptyList(),
    val activeCaptionLanguageCode: String? = null,
    val availableAudioTracks: List<YouTubeAudioTrack> = emptyList(),
    val maxAudioQualityEnabled: Boolean = true,
    val audioFadeEnabled: Boolean = true,
    val backgroundDataSaverEnabled: Boolean = true,
    val playerGesturesEnabled: Boolean = true,
    val ambientModeEnabled: Boolean = true,
    val nativeBackgroundAudioEnabled: Boolean = false,
    val isNativeBackgroundAudioActive: Boolean = false,
    val isBackgroundDataSaverActive: Boolean = false,
    val isMusicSessionActive: Boolean = false,
    val activeAudioTierBadge: String = "Opus 48kHz • Max",
    val isDirectWatchFallbackMode: Boolean = false,
    val isLive: Boolean = false,
    val isDvrEnabled: Boolean = false,
    val isAtLiveEdge: Boolean = true,
    val isLiveStreamEnded: Boolean = false,
    val isVideoEnded: Boolean = false,
    val videoAspectRatio: Float = 16f / 9f,
    val isPortraitVideo: Boolean = false,
    val showReconnectLivePill: Boolean = false,
    val requestedInTreeMenu: InTreePlayerMenu = InTreePlayerMenu.NONE,
    val isInTreeMenuOpen: Boolean = false
) {
    val activeAudioTrackLabel: String
        get() = availableAudioTracks.firstOrNull { it.isActive }?.name
            ?: availableAudioTracks.firstOrNull()?.name
            ?: ""
}

/**
 * Zero-403 Embedded YouTube IFrame Player Engine inside a single never-detached
 * [BackgroundAwareWebView] (`NativeYouTubePlayerEngine`).
 */
@SuppressLint("StaticFieldLeak")
object NativeYouTubePlayerEngine {

    private const val PREFS_NAME = "bravo_native_youtube_player_prefs"
    private const val KEY_PREFERRED_QUALITY = "preferred_video_quality"
    private const val KEY_CAPTIONS_ENABLED = "captions_enabled_default_off"
    private const val KEY_MAX_AUDIO_QUALITY = "max_audio_quality_lock_enabled"
    private const val KEY_AUDIO_FADE_ENABLED = "audio_fade_enabled"
    private const val KEY_BACKGROUND_DATA_SAVER_ENABLED = "background_data_saver_enabled"
    private const val KEY_PLAYER_GESTURES_ENABLED = "player_gestures_enabled"
    private const val KEY_AMBIENT_MODE_ENABLED = "ambient_mode_enabled"
    private const val KEY_NATIVE_BG_AUDIO_ENABLED = "native_background_audio_enabled"
    private const val FATAL_PLAYBACK_TIMEOUT_MS = 12_000L
    private const val FIRST_FRAME_SAFETY_TIMEOUT_MS = 2_500L
    private const val WARM_SHELL_READY_FALLBACK_MS = 900L
    private const val FULLSCREEN_TRANSITION_GUARD_MS = 1_000L
    private const val BUFFERING_DEBOUNCE_MS = 300L
    private const val FOREGROUND_QUALITY_RESTORE_DELAY_MS = 600L
    private const val RESUME_SURFACE_RESIZE_DELAY_MS = 350L

    private data class PendingWarmStartLoad(
        val requestId: Long,
        val videoId: String,
        val targetYtLevel: String,
        val startSeconds: Int,
        val captionsEnabled: Boolean,
        val maxAudioEnabled: Boolean,
        val audioFadeEnabled: Boolean,
        val isLiveMode: Boolean,
        val playbackSpeed: Float
    )

    private val mainHandler = Handler(Looper.getMainLooper())
    private var playerWebView: BackgroundAwareWebView? = null
    private var persistentHolderFrame: FrameLayout? = null
    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null

    private var isIframeShellLoaded: Boolean = false
    private var isIframeShellWarming: Boolean = false
    private var isDirectWatchFallbackActive: Boolean = false
    private var pendingWarmStartLoad: PendingWarmStartLoad? = null
    private var pendingWarmStartFallbackRunnable: Runnable? = null
    private var firstFrameSafetyArmedForRequestId: Long = -1L
    private var currentLoadedVideoId: String = ""
    private var lastCoolEcoMode: Boolean = true
    private var isHostInBackground: Boolean = false
    private var isTrueBackgroundForDataSaver: Boolean = false
    private var isScreenLockedState: Boolean = false
    private var isScreenLockQualityLocked: Boolean = false
    private var isDataSaverStepDownActive: Boolean = false
    private var pendingInitialDataSaverRequestId: Long = -1L
    private var isSurfaceMinimized: Boolean = false
    private var savedForegroundMode: String? = null
    private var savedForegroundQuality: String? = null
    private var savedForegroundOption: YouTubeQualityOption? = null
    private var pendingForegroundQualityRestoreRunnable: Runnable? = null
    private var pendingResumeSurfaceResizeRunnable: Runnable? = null
    private var isTempSpeedBoostActive: Boolean = false
    private var savedRateBeforeTempBoost: Float? = null
    private var wasPlayingBeforePendingSwitch: Boolean = false
    private var pendingDirectSwitchRunnable: Runnable? = null
    private var activeSessionIsMusic: Boolean = false
    private var pendingStartSecondsForRequest: Int = 0
    private var pendingKioskSeekSeconds: Int = 0
    private var lastProgressSaveAtMs: Long = 0L
    private var lastSavedVideoId: String = ""
    private var liveStreamAnchored: Boolean = false
    private var liveHeadAtAnchorSec: Double = 0.0
    private var liveAnchorWallClockMs: Long = 0L
    private var liveSeekToEdgeGraceUntilMs: Long = 0L
    private var liveDvrSeekPendingUntilMs: Long = 0L
    private var lastAuthoritativeLiveDvrAtMs: Long = 0L
    private var lastObservedPositionMs: Long = -1L
    private var lastPositionAdvancedAtMs: Long = 0L
    private var lastRealBufferedFraction: Double = -1.0
    private const val MAX_LIVE_DVR_WINDOW_SEC: Double = 43_200.0

    private fun resetLiveAnchorState() {
        liveStreamAnchored = false
        liveHeadAtAnchorSec = 0.0
        liveAnchorWallClockMs = 0L
        liveSeekToEdgeGraceUntilMs = 0L
        liveDvrSeekPendingUntilMs = 0L
        lastAuthoritativeLiveDvrAtMs = 0L
        lastObservedPositionMs = -1L
        lastPositionAdvancedAtMs = 0L
        lastRealBufferedFraction = -1.0
        _ambientColors.value = null
    }

    /**
     * Computes `(liveEdgeSec, liveDvrStartSec, isAtLiveEdge)` for a live stream without trusting
     * mismatched 24/7 broadcast `getDuration()` values (which can report 6,000+ hours of stream
     * uptime while `getCurrentTime()` is in a session/DVR coordinate space).
     */
    private fun resolveLiveHeadMetrics(
        positionSec: Double,
        reportedDurationSec: Double,
        isDvrEnabled: Boolean
    ): Triple<Double, Double, Boolean> {
        val nowWallMs = SystemClock.elapsedRealtime()
        val safePos = if (positionSec.isFinite() && positionSec >= 0.0) positionSec else 0.0
        val safeDur = if (reportedDurationSec.isFinite() && reportedDurationSec > 0.0) reportedDurationSec else 0.0

        if (liveSeekToEdgeGraceUntilMs > 0L && nowWallMs < liveSeekToEdgeGraceUntilMs) {
            if (safePos > 0.0) {
                liveHeadAtAnchorSec = kotlin.math.max(liveHeadAtAnchorSec, safePos)
                liveAnchorWallClockMs = nowWallMs
                liveStreamAnchored = true
            }
            val edge = kotlin.math.max(liveHeadAtAnchorSec, safePos)
            val dvrStart = (edge - MAX_LIVE_DVR_WINDOW_SEC).coerceAtLeast(0.0)
            return Triple(edge, dvrStart, true)
        }

        if (!liveStreamAnchored) {
            if (safePos > 0.0) {
                // On initial join, YouTube starts at the live head. Only trust reportedDurationSec
                // when it is in the same coordinate space (within 20s of safePos).
                val initialEdge = if (safeDur >= safePos && (safeDur - safePos) <= 20.0) {
                    safeDur
                } else {
                    safePos
                }
                liveHeadAtAnchorSec = initialEdge
                liveAnchorWallClockMs = nowWallMs
                liveStreamAnchored = true
                val dvrStart = (initialEdge - MAX_LIVE_DVR_WINDOW_SEC).coerceAtLeast(0.0)
                return Triple(initialEdge, dvrStart, true)
            }
            return Triple(0.0, 0.0, true)
        }

        val elapsedSinceAnchorSec = ((nowWallMs - liveAnchorWallClockMs).coerceAtLeast(0L)) / 1000.0
        var projectedEdge = liveHeadAtAnchorSec + elapsedSinceAnchorSec

        if (safePos >= projectedEdge - 2.0) {
            projectedEdge = kotlin.math.max(projectedEdge, safePos)
            liveHeadAtAnchorSec = projectedEdge
            liveAnchorWallClockMs = nowWallMs
        }

        if (safeDur >= safePos && kotlin.math.abs(safeDur - projectedEdge) <= 30.0) {
            if (safeDur > projectedEdge) {
                projectedEdge = safeDur
                liveHeadAtAnchorSec = projectedEdge
                liveAnchorWallClockMs = nowWallMs
            }
        }

        val dvrStart = (projectedEdge - MAX_LIVE_DVR_WINDOW_SEC).coerceAtLeast(0.0)
        val behindSec = (projectedEdge - safePos).coerceAtLeast(0.0)
        val atLiveEdge = !isDvrEnabled || projectedEdge <= 0.0 || behindSec <= 15.0
        return Triple(projectedEdge, dvrStart, atLiveEdge)
    }

    @Volatile
    private var currentPlaybackRequestId: Long = 0L

    @Volatile
    private var committedWebViewRequestId: Long = 0L

    @Volatile
    var isTransitioningFullscreen: Boolean = false
        private set

    @Volatile
    private var internalAllowPause: Boolean = false

    @Volatile
    private var qualitySwitchResumeGuardUntilMs: Long = 0L

    @Volatile
    private var isCurrentlyInPipMode: Boolean = false

    @Volatile
    private var exitingFromPip: Boolean = false

    @Volatile
    private var lastPipExitedAtMs: Long = 0L

    @Volatile
    private var pipExitResumeGuardUntilMs: Long = 0L

    private val clearFullscreenGuardRunnable = Runnable {
        isTransitioningFullscreen = false
        playerWebView?.let { wv ->
            if (wv.isPlayerSessionActive) {
                wv.ensureAwakeAndVisible()
            }
        }
    }

    private val postTransitionWakeRunnable = Runnable {
        playerWebView?.let { wv ->
            if (wv.isPlayerSessionActive && !wv.userExplicitlyPaused) {
                wv.ensureAwakeAndVisible()
            }
        }
    }

    private val fatalPlaybackTimeoutRunnable = Runnable {
        clearMidPlaybackBufferingOnMain()
        cancelFirstFrameSafetyTimeout()
        val current = _state.value
        val vid = current.videoId ?: currentLoadedVideoId
        if (!current.isVideoReadyForDisplay && current.stream != null) {
            if (!isDirectWatchFallbackActive && vid.isNotBlank()) {
                activateDirectWatchFallback(vid)
                return@Runnable
            }
            _state.value = current.copy(
                isExtracting = false,
                isBuffering = false,
                hasFatalPlaybackError = true
            )
        }
    }

    private val firstFrameSafetyTimeoutRunnable = Runnable {
        val current = _state.value
        if (!current.isVideoReadyForDisplay &&
            current.stream != null &&
            current.isPlaying &&
            firstFrameSafetyArmedForRequestId == currentPlaybackRequestId
        ) {
            firstFrameSafetyArmedForRequestId = -1L
            mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
            _state.value = current.copy(
                isVideoReadyForDisplay = true,
                isBuffering = false,
                hasFatalPlaybackError = false
            )
            enforceExpandedWebViewVisibleAndOpaque()
        }
    }

    private fun scheduleFirstFrameSafetyTimeout(requestId: Long) {
        if (requestId <= 0L || requestId != currentPlaybackRequestId) return
        if (_state.value.isVideoReadyForDisplay) return
        if (firstFrameSafetyArmedForRequestId == requestId) return
        firstFrameSafetyArmedForRequestId = requestId
        mainHandler.removeCallbacks(firstFrameSafetyTimeoutRunnable)
        mainHandler.postDelayed(firstFrameSafetyTimeoutRunnable, FIRST_FRAME_SAFETY_TIMEOUT_MS)
    }

    private fun cancelFirstFrameSafetyTimeout() {
        firstFrameSafetyArmedForRequestId = -1L
        mainHandler.removeCallbacks(firstFrameSafetyTimeoutRunnable)
    }

    private fun cancelPendingWarmStartLoad() {
        pendingWarmStartFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingWarmStartFallbackRunnable = null
        pendingWarmStartLoad = null
    }

    var onPlaybackFailureFallbackToWeb: ((tabId: String, videoId: String) -> Unit)? = null
    var onVideosHubPlaybackExhausted: ((videoId: String, reason: String) -> Unit)? = null
    var onActiveVideoChangedListener: ((item: VideoFeedItem, isNewVideo: Boolean) -> Unit)? = null
    var onInterceptedYouTubeUrlListener: ((videoId: String) -> Unit)? = null
    var onVideoEndedListener: (() -> Boolean)? = null
    var onSkipNextRequested: (() -> Boolean)? = null
    var onSkipPreviousRequested: (() -> Boolean)? = null
    var onStatusNoticeListener: ((String) -> Unit)? = null
    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var nativeBgAudioJob: Job? = null
    @Volatile
    private var upNextCandidates: List<VideoFeedItem> = emptyList()

    fun updateUpNextCandidates(items: List<VideoFeedItem>) {
        upNextCandidates = items
    }

    private val _state = MutableStateFlow(NativePlayerUiState())
    val state: StateFlow<NativePlayerUiState> = _state.asStateFlow()

    private val _progressState = MutableStateFlow(PlaybackProgressState())
    val progressState: StateFlow<PlaybackProgressState> = _progressState.asStateFlow()

    /**
     * Dedicated leaf StateFlow for debounced mid-playback buffering/network stalls
     * (distinct from the 0ms-snap initial video-load curtain `!isVideoReadyForDisplay`).
     * Collected strictly inside leaf Watch-player composables so feeds never recompose.
     */
    private val _isMidPlaybackBuffering = MutableStateFlow(false)
       val isMidPlaybackBuffering: StateFlow<Boolean> = _isMidPlaybackBuffering.asStateFlow()
    private val _ambientColors = MutableStateFlow<Pair<Color, Color>?>(null)
    val ambientColors: StateFlow<Pair<Color, Color>?> = _ambientColors.asStateFlow()
    val activeInTreeMenuState = mutableStateOf(InTreePlayerMenu.NONE)

    private val bufferingDebounceRunnable = Runnable {
        val current = _state.value
        val webView = playerWebView
        if (current.stream != null &&
            current.isVideoReadyForDisplay &&
            !current.hasFatalPlaybackError &&
            webView?.userExplicitlyPaused != true
        ) {
            _isMidPlaybackBuffering.value = true
        }
    }

    private fun scheduleMidPlaybackBufferingOnMain() {
        val current = _state.value
        val webView = playerWebView
        if (current.stream == null ||
            !current.isVideoReadyForDisplay ||
            current.hasFatalPlaybackError ||
            webView?.userExplicitlyPaused == true
        ) {
            clearMidPlaybackBufferingOnMain()
            return
        }
        if (_isMidPlaybackBuffering.value) return
        mainHandler.removeCallbacks(bufferingDebounceRunnable)
        mainHandler.postDelayed(bufferingDebounceRunnable, BUFFERING_DEBOUNCE_MS)
    }

    private fun clearMidPlaybackBufferingOnMain() {
        mainHandler.removeCallbacks(bufferingDebounceRunnable)
        if (_isMidPlaybackBuffering.value) {
            _isMidPlaybackBuffering.value = false
        }
    }

    val playbackSpeeds = listOf(1.0f, 1.25f, 1.5f, 2.0f)

    private val transparentPosterBitmap: Bitmap by lazy {
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.parseColor("#0B0E14"))
        }
    }

    private var lastNonAudioQuality: YouTubeQualityOption = YouTubeQualityOption.Q_360P

    private fun ensurePrefsLoaded(context: Context) {
        if (prefs != null) return
        val app = context.applicationContext
        appContext = app
        val sp = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        // Always start every new session/video fresh at 360p by default (manual changes are per-video only)
        val initialQuality = YouTubeQualityOption.Q_360P
        lastNonAudioQuality = initialQuality
        val savedMaxAudio = sp.getBoolean(KEY_MAX_AUDIO_QUALITY, true)
        val savedAudioFade = sp.getBoolean(KEY_AUDIO_FADE_ENABLED, true)
        val savedBackgroundDataSaver = sp.getBoolean(KEY_BACKGROUND_DATA_SAVER_ENABLED, true)
              val savedPlayerGestures = sp.getBoolean(KEY_PLAYER_GESTURES_ENABLED, true)
        val savedAmbientMode = sp.getBoolean(KEY_AMBIENT_MODE_ENABLED, true)
                val savedNativeBgAudio = sp.getBoolean(KEY_NATIVE_BG_AUDIO_ENABLED, false)
        val initialAudioBadge = if (savedMaxAudio) "Opus 48kHz • Max" else "Standard Audio"
        _state.value = _state.value.copy(
            selectedQuality = initialQuality,
            resolvedQualityBadge = initialQuality.shortBadge,
            captionsEnabled = false,
            availableCaptionTracks = emptyList(),
            activeCaptionLanguageCode = null,
            availableAudioTracks = emptyList(),
            maxAudioQualityEnabled = savedMaxAudio,
            audioFadeEnabled = savedAudioFade,
            backgroundDataSaverEnabled = savedBackgroundDataSaver,
            playerGesturesEnabled = savedPlayerGestures,
            ambientModeEnabled = savedAmbientMode,
            activeAudioTierBadge = initialAudioBadge
        )
    }

    fun ensurePreferencesInitialized(context: Context) {
        ensurePrefsLoaded(context)
    }

    /**
     * Lazily pre-warms the empty YouTube IFrame API shell on cold app start after the first UI frame settles,
     * so the very first video tap starts immediately via `player.loadVideoById(...)` without full-page reload delay.
     */
    fun preWarmIframeShellLazily(context: Context) {
        val app = context.applicationContext
        ensurePrefsLoaded(app)
        if (isIframeShellLoaded || isIframeShellWarming || isDirectWatchFallbackActive) return
        if (_state.value.stream != null || currentPlaybackRequestId > 0L) return
        isIframeShellWarming = true
        val webView = getOrCreatePlayerWebView(app).apply {
            isPlayerSessionActive = false
            userExplicitlyPaused = false
        }
        val current = _state.value
        val preferredYt = mapOptionToYtQuality(current.selectedQuality)
        val html = buildIframeWrapperHtml(
            initialVideoId = "",
            initialRequestId = 0L,
            preferredQuality = preferredYt,
            initialPlaybackRate = current.playbackSpeed,
            initialCaptionsEnabled = false,
            initialMaxAudioEnabled = current.maxAudioQualityEnabled,
            initialAudioFadeEnabled = current.audioFadeEnabled,
            initialIsLiveMode = false,
            initialStartSeconds = 0
        )
        webView.loadDataWithBaseURL(
            "https://www.youtube.com",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    fun getLastNonAudioQuality(): YouTubeQualityOption = lastNonAudioQuality

    private fun scheduleFatalPlaybackTimeout() {
        mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
        mainHandler.postDelayed(fatalPlaybackTimeoutRunnable, FATAL_PLAYBACK_TIMEOUT_MS)
    }

    /**
     * Immediately wakes the dedicated Videos player [BackgroundAwareWebView] (`super.onWindowVisibilityChanged(View.VISIBLE)`,
     * `super.onVisibilityAggregated(true)`, `super.onWindowFocusChanged(true)`, `onResume()`, and `resumeTimers()`)
     * whenever a player session is active.
     */
    fun ensurePlayerAwakeAndVisible() {
        val webView = playerWebView ?: return
        if (webView.isPlayerSessionActive || _state.value.stream != null || _state.value.isExtracting) {
            webView.isPlayerSessionActive = true
            webView.ensureAwakeAndVisible()
        }
    }

    private fun schedulePostFullscreenTransitionWakes() {
        mainHandler.removeCallbacks(postTransitionWakeRunnable)
        mainHandler.postDelayed(postTransitionWakeRunnable, 80L)
        mainHandler.postDelayed(postTransitionWakeRunnable, 220L)
        mainHandler.postDelayed(postTransitionWakeRunnable, 450L)
    }

    /**
     * Race-safe HTML5 `<video>` / IFrame audio fade helper injected at document-start into
     * every frame (wrapper, `youtube-nocookie.com/embed` iframe, and `m.youtube.com/watch`).
     * - Uses `requestAnimationFrame` with a `setTimeout` fallback so fades complete smoothly
     *   even when the screen is off or the app is backgrounded.
     * - Uses a monotonically increasing `window.__vidtubeFadeToken` so any new play, pause,
     *   or video switch immediately cancels any in-flight fade.
     * - Includes error, seek, pause, and timeupdate watchdogs so `video.volume` is never stuck at `0.0`.
     */
    private const val AUDIO_FADE_DOCUMENT_START_SCRIPT = """
        (function() {
            if (window.__vidtubeAudioFadeInstalled) return;
            window.__vidtubeAudioFadeInstalled = true;

            if (typeof window.__vidtubeAudioFadeEnabled !== 'boolean') {
                window.__vidtubeAudioFadeEnabled = true;
            }
            if (typeof window.__vidtubeFadeToken !== 'number') {
                window.__vidtubeFadeToken = 0;
            }
            window.__vidtubeFadeActive = false;
            window.__vidtubeFadingOutToPause = false;
            window.__vidtubePendingSwitchFadeIn = false;
            window.__vidtubePendingSwitchFadeInMs = 250;
            window.__vidtubeIframeFadeReady = false;

            var activeRafId = null;
            var activeStepTimerId = null;
            var activeSafetyTimerId = null;
            var pendingFadeInGuardTimerId = null;

            function clearStepTimers() {
                if (activeRafId !== null) {
                    try { cancelAnimationFrame(activeRafId); } catch (_) {}
                    activeRafId = null;
                }
                if (activeStepTimerId !== null) {
                    clearTimeout(activeStepTimerId);
                    activeStepTimerId = null;
                }
            }

            function clearAllFadeTimers() {
                clearStepTimers();
                if (activeSafetyTimerId !== null) {
                    clearTimeout(activeSafetyTimerId);
                    activeSafetyTimerId = null;
                }
            }

            function clearPendingFadeInGuard() {
                if (pendingFadeInGuardTimerId !== null) {
                    clearTimeout(pendingFadeInGuardTimerId);
                    pendingFadeInGuardTimerId = null;
                }
            }

            function postToChildIframes(payload) {
                try {
                    var frames = document.querySelectorAll('iframe');
                    if (!frames || frames.length === 0) return false;
                    var msg = JSON.stringify(payload);
                    var sent = false;
                    for (var i = 0; i < frames.length; i++) {
                        if (frames[i] && frames[i].contentWindow) {
                            frames[i].contentWindow.postMessage(msg, '*');
                            sent = true;
                        }
                    }
                    return sent;
                } catch (_) {
                    return false;
                }
            }

            function setLocalVideoVolume(vol) {
                var clamped = Math.max(0, Math.min(1, Number(vol)));
                if (!isFinite(clamped)) clamped = 1.0;
                try {
                    var vids = document.querySelectorAll('video');
                    for (var i = 0; i < vids.length; i++) {
                        vids[i].volume = clamped;
                    }
                    return vids.length > 0;
                } catch (_) {
                    return false;
                }
            }

            function getPrimaryLocalVideo() {
                try {
                    return document.querySelector('video');
                } catch (_) {
                    return null;
                }
            }

            function nowHighRes() {
                return (typeof performance !== 'undefined' && performance && typeof performance.now === 'function')
                    ? performance.now()
                    : Date.now();
            }

            window.__vidtubeCancelFade = function(restoreVolume, skipIframeNotify) {
                window.__vidtubeFadeToken += 1;
                clearAllFadeTimers();
                clearPendingFadeInGuard();
                window.__vidtubeFadeActive = false;
                window.__vidtubeFadingOutToPause = false;
                if (restoreVolume) {
                    window.__vidtubePendingSwitchFadeIn = false;
                    setLocalVideoVolume(1.0);
                    try {
                        if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function' && !window.__bravoUserMuted) {
                            window.bravoPlayer.setVolume(100);
                        }
                    } catch (_) {}
                }
                if (!skipIframeNotify && window.self === window.top) {
                    postToChildIframes({
                        __vidtubeFadeCmd: 'cancel',
                        restoreVolume: !!restoreVolume
                    });
                }
                return window.__vidtubeFadeToken;
            };

            window.__vidtubeFadeTo = function(targetVol, durationMs, onDone) {
                var target = Math.max(0, Math.min(1, Number(targetVol)));
                if (!isFinite(target)) target = 1.0;
                var dur = Math.max(0, Number(durationMs) || 0);
                var token = ++window.__vidtubeFadeToken;
                clearAllFadeTimers();

                var callbackFired = false;
                function invokeDone() {
                    if (callbackFired) return;
                    callbackFired = true;
                    if (typeof onDone === 'function' && token === window.__vidtubeFadeToken) {
                        try { onDone(); } catch (_) {}
                    }
                }

                if (!window.__vidtubeAudioFadeEnabled || dur <= 0) {
                    window.__vidtubeFadeActive = false;
                    var hasLocalNow = setLocalVideoVolume(target);
                    if (!hasLocalNow && window.self === window.top) {
                        postToChildIframes({ __vidtubeFadeCmd: 'snapVolume', volume: target });
                        try {
                            if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                window.bravoPlayer.setVolume(Math.round(target * 100));
                            }
                        } catch (_) {}
                    }
                    invokeDone();
                    return token;
                }

                var v = getPrimaryLocalVideo();
                if (v) {
                    var startVol = (typeof v.volume === 'number' && isFinite(v.volume))
                        ? Math.max(0, Math.min(1, v.volume))
                        : (target > 0 ? 0.0 : 1.0);
                    if (Math.abs(target - startVol) < 0.005) {
                        window.__vidtubeFadeActive = false;
                        setLocalVideoVolume(target);
                        invokeDone();
                        return token;
                    }
                    var startMs = nowHighRes();
                    var finished = false;
                    window.__vidtubeFadeActive = true;

                    function finishLocal() {
                        if (finished || token !== window.__vidtubeFadeToken) return;
                        finished = true;
                        clearAllFadeTimers();
                        window.__vidtubeFadeActive = false;
                        setLocalVideoVolume(target);
                        invokeDone();
                    }

                    function scheduleNextLocal() {
                        if (finished || token !== window.__vidtubeFadeToken) return;
                        if (typeof requestAnimationFrame === 'function') {
                            activeRafId = requestAnimationFrame(stepLocal);
                        }
                        // Dual-clock fallback: rAF pauses when screen is off/backgrounded
                        activeStepTimerId = setTimeout(stepLocal, 24);
                    }

                    function stepLocal() {
                        if (finished || token !== window.__vidtubeFadeToken) {
                            clearAllFadeTimers();
                            return;
                        }
                        clearStepTimers();
                        var elapsed = Math.max(0, nowHighRes() - startMs);
                        var progress = Math.min(1, elapsed / dur);
                        var nextVol = Math.max(0, Math.min(1, startVol + (target - startVol) * progress));
                        setLocalVideoVolume(nextVol);
                        if (progress >= 1) {
                            finishLocal();
                            return;
                        }
                        scheduleNextLocal();
                    }

                    activeSafetyTimerId = setTimeout(finishLocal, dur + 40);
                    scheduleNextLocal();
                    return token;
                }

                // Wrapper frame delegating smooth fade to embedded iframe (or YT.Player fallback)
                window.__vidtubeFadeActive = true;
                var sentToFrame = postToChildIframes({
                    __vidtubeFadeCmd: 'fadeTo',
                    targetVol: target,
                    durationMs: dur,
                    enabled: !!window.__vidtubeAudioFadeEnabled
                });

                if ((!sentToFrame || !window.__vidtubeIframeFadeReady) &&
                    window.bravoPlayer &&
                    typeof window.bravoPlayer.setVolume === 'function'
                ) {
                    var startYtVol = (typeof window.bravoPlayer.getVolume === 'function')
                        ? Math.max(0, Math.min(100, Number(window.bravoPlayer.getVolume()))) / 100.0
                        : (target > 0 ? 0.0 : 1.0);
                    var startWrapperMs = nowHighRes();
                    var wrapperDone = false;

                    function finishWrapperFallback() {
                        if (wrapperDone || token !== window.__vidtubeFadeToken) return;
                        wrapperDone = true;
                        clearAllFadeTimers();
                        window.__vidtubeFadeActive = false;
                        try { window.bravoPlayer.setVolume(Math.round(target * 100)); } catch (_) {}
                        invokeDone();
                    }

                    function scheduleWrapperFallback() {
                        if (wrapperDone || token !== window.__vidtubeFadeToken) return;
                        if (typeof requestAnimationFrame === 'function') {
                            activeRafId = requestAnimationFrame(stepWrapperFallback);
                        }
                        activeStepTimerId = setTimeout(stepWrapperFallback, 24);
                    }

                    function stepWrapperFallback() {
                        if (wrapperDone || token !== window.__vidtubeFadeToken) {
                            clearAllFadeTimers();
                            return;
                        }
                        clearStepTimers();
                        var elapsed = Math.max(0, nowHighRes() - startWrapperMs);
                        var progress = Math.min(1, elapsed / dur);
                        var nextVol = Math.max(0, Math.min(1, startYtVol + (target - startYtVol) * progress));
                        try { window.bravoPlayer.setVolume(Math.round(nextVol * 100)); } catch (_) {}
                        if (progress >= 1) {
                            finishWrapperFallback();
                            return;
                        }
                        scheduleWrapperFallback();
                    }

                    activeSafetyTimerId = setTimeout(finishWrapperFallback, dur + 40);
                    scheduleWrapperFallback();
                } else {
                    activeSafetyTimerId = setTimeout(function() {
                        if (token !== window.__vidtubeFadeToken) return;
                        clearAllFadeTimers();
                        window.__vidtubeFadeActive = false;
                        invokeDone();
                    }, dur);
                }
                return token;
            };

            var pendingFadeInArmedAtMs = 0;

            function armPendingSwitchFadeInLocal(fadeInMs) {
                clearAllFadeTimers();
                clearPendingFadeInGuard();
                window.__vidtubeFadeToken += 1;
                window.__vidtubeFadeActive = false;
                window.__vidtubeFadingOutToPause = false;
                if (!window.__vidtubeAudioFadeEnabled || window.__bravoUserMuted) {
                    window.__vidtubePendingSwitchFadeIn = false;
                    setLocalVideoVolume(1.0);
                    return;
                }
                window.__vidtubePendingSwitchFadeIn = true;
                window.__vidtubePendingSwitchFadeInMs = Math.max(50, Number(fadeInMs) || 250);
                pendingFadeInArmedAtMs = Date.now();
                setLocalVideoVolume(0.0);
                // Hard safety watchdog: never leave volume stuck at 0.0 if playing already fired
                pendingFadeInGuardTimerId = setTimeout(function() {
                    pendingFadeInGuardTimerId = null;
                    if (!window.__vidtubePendingSwitchFadeIn) return;
                    window.__vidtubePendingSwitchFadeIn = false;
                    var lv = getPrimaryLocalVideo();
                    if (lv && !lv.paused && !lv.ended && !window.__bravoUserMuted && !window.__vidtubeFadingOutToPause) {
                        window.__vidtubeFadeTo(1.0, window.__vidtubePendingSwitchFadeInMs || 250);
                    } else if (!window.__vidtubeFadeActive) {
                        setLocalVideoVolume(1.0);
                    }
                }, 1500);
            }

            window.__vidtubeArmSwitchFadeIn = function(fadeInMs) {
                var dur = Math.max(50, Number(fadeInMs) || 250);
                if (!window.__vidtubeAudioFadeEnabled) {
                    window.__vidtubePendingSwitchFadeIn = false;
                    window.__vidtubeCancelFade(true);
                    return;
                }
                if (getPrimaryLocalVideo()) {
                    armPendingSwitchFadeInLocal(dur);
                } else {
                    window.__vidtubePendingSwitchFadeIn = true;
                    window.__vidtubePendingSwitchFadeInMs = dur;
                    if (window.self === window.top) {
                        postToChildIframes({
                            __vidtubeFadeCmd: 'armSwitchFadeIn',
                            durationMs: dur,
                            enabled: true
                        });
                    }
                }
            };

            function hookVideoForAudioFade(v) {
                if (!v || v.__vidtubeAudioFadeHooked) return;
                v.__vidtubeAudioFadeHooked = true;

                if (window.__vidtubeAudioFadeEnabled && window.__vidtubePendingSwitchFadeIn && !window.__bravoUserMuted) {
                    try { v.volume = 0.0; } catch (_) {}
                }

                v.addEventListener('playing', function() {
                    window.__vidtubeFadingOutToPause = false;
                    if (window.__bravoUserMuted) return;
                    if (window.__vidtubeAudioFadeEnabled && window.__vidtubePendingSwitchFadeIn) {
                        window.__vidtubePendingSwitchFadeIn = false;
                        clearPendingFadeInGuard();
                        try { v.volume = 0.0; } catch (_) {}
                        window.__vidtubeFadeTo(1.0, window.__vidtubePendingSwitchFadeInMs || 250);
                    } else if (!window.__vidtubeFadeActive && v.volume < 0.99) {
                        try { v.volume = 1.0; } catch (_) {}
                    }
                });

                v.addEventListener('error', function() {
                    window.__vidtubePendingSwitchFadeIn = false;
                    window.__vidtubeCancelFade(true);
                });

                v.addEventListener('seeked', function() {
                    if (!v.paused && !window.__vidtubeFadeActive && !window.__vidtubeFadingOutToPause && !window.__vidtubePendingSwitchFadeIn && !window.__bravoUserMuted && v.volume < 0.99) {
                        try { v.volume = 1.0; } catch (_) {}
                    }
                });

                v.addEventListener('pause', function() {
                    if (!window.__vidtubeFadeActive && !window.__vidtubeFadingOutToPause && !window.__vidtubePendingSwitchFadeIn) {
                        setTimeout(function() {
                            try {
                                if (v.paused && !window.__vidtubeFadeActive && !window.__vidtubePendingSwitchFadeIn && v.volume < 0.99) {
                                    v.volume = 1.0;
                                }
                            } catch (_) {}
                        }, 30);
                    }
                });

                v.addEventListener('timeupdate', function() {
                    if (v.paused || v.ended || window.__bravoUserMuted || window.__vidtubeFadingOutToPause) return;
                    if (window.__vidtubePendingSwitchFadeIn && (Date.now() - pendingFadeInArmedAtMs) > 250) {
                        window.__vidtubePendingSwitchFadeIn = false;
                        clearPendingFadeInGuard();
                        if (window.__vidtubeAudioFadeEnabled) {
                            window.__vidtubeFadeTo(1.0, window.__vidtubePendingSwitchFadeInMs || 250);
                        } else {
                            try { v.volume = 1.0; } catch (_) {}
                        }
                        return;
                    }
                    if (!window.__vidtubeFadeActive && !window.__vidtubePendingSwitchFadeIn && v.volume < 0.99) {
                        try { v.volume = 1.0; } catch (_) {}
                    }
                });
            }

            function scanVideosForAudioFade() {
                try {
                    var vids = document.querySelectorAll('video');
                    for (var i = 0; i < vids.length; i++) {
                        hookVideoForAudioFade(vids[i]);
                    }
                } catch (_) {}
            }

            scanVideosForAudioFade();
            try {
                var obs = new MutationObserver(function() {
                    scanVideosForAudioFade();
                });
                var observeTarget = document.documentElement || document;
                obs.observe(observeTarget, { childList: true, subtree: true });
            } catch (_) {}

            if (window.self !== window.top) {
                function announceIframeReady() {
                    try {
                        window.parent.postMessage(JSON.stringify({ __vidtubeIframeFadeReady: true }), '*');
                    } catch (_) {}
                }
                announceIframeReady();
                try { document.addEventListener('DOMContentLoaded', announceIframeReady); } catch (_) {}
                try { window.addEventListener('load', announceIframeReady); } catch (_) {}
            }

            window.addEventListener('message', function(ev) {
                if (!ev || !ev.data) return;
                var data = null;
                try {
                    data = (typeof ev.data === 'string' && ev.data.charAt(0) === '{')
                        ? JSON.parse(ev.data)
                        : ev.data;
                } catch (_) {
                    return;
                }
                if (!data || typeof data !== 'object') return;

                if (window.self === window.top && data.__vidtubeIframeFadeReady === true) {
                    var wasIframeReady = window.__vidtubeIframeFadeReady === true;
                    window.__vidtubeIframeFadeReady = true;
                    // Hand off volume control cleanly to the iframe's <video> element so YT.Player.setVolume(0) can never stay silent
                    if (!wasIframeReady && !window.__bravoUserMuted) {
                        if (window.__vidtubeFadeActive && !window.__vidtubeFadingOutToPause) {
                            window.__vidtubeCancelFade(false, true);
                        }
                        try {
                            if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                window.bravoPlayer.setVolume(100);
                            }
                        } catch (_) {}
                    }
                    postToChildIframes({
                        __vidtubeSyncAudioFade: true,
                        enabled: !!window.__vidtubeAudioFadeEnabled
                    });
                    if (window.__vidtubeAudioFadeEnabled && window.__vidtubePendingSwitchFadeIn) {
                        postToChildIframes({
                            __vidtubeFadeCmd: 'armSwitchFadeIn',
                            durationMs: window.__vidtubePendingSwitchFadeInMs || 250,
                            enabled: true
                        });
                    }
                    return;
                }

                if (data.__vidtubeSyncAudioFade === true) {
                    window.__vidtubeAudioFadeEnabled = !!data.enabled;
                    if (!window.__vidtubeAudioFadeEnabled) {
                        window.__vidtubePendingSwitchFadeIn = false;
                        window.__vidtubeCancelFade(true);
                    }
                    return;
                }

                if (typeof data.__vidtubeFadeCmd === 'string') {
                    if (typeof data.enabled === 'boolean') {
                        window.__vidtubeAudioFadeEnabled = data.enabled;
                    }
                    var cmd = data.__vidtubeFadeCmd;
                    if (cmd === 'cancel') {
                        window.__vidtubeCancelFade(!!data.restoreVolume);
                    } else if (cmd === 'snapVolume') {
                        window.__vidtubeCancelFade(false);
                        setLocalVideoVolume(typeof data.volume === 'number' ? data.volume : 1.0);
                    } else if (cmd === 'resetVolume') {
                        window.__vidtubePendingSwitchFadeIn = false;
                        window.__vidtubeCancelFade(true);
                    } else if (cmd === 'fadeTo') {
                        window.__vidtubeFadingOutToPause = false;
                        window.__vidtubeFadeTo(data.targetVol, data.durationMs);
                    } else if (cmd === 'fadeOutAndPause') {
                        window.__bravoUserPaused = true;
                        window.__vidtubeUserPaused = true;
                        var lvPause = getPrimaryLocalVideo();
                        if (!window.__vidtubeAudioFadeEnabled || !lvPause || lvPause.paused || lvPause.ended) {
                            window.__vidtubeFadingOutToPause = false;
                            window.__vidtubeCancelFade(false);
                            if (lvPause) {
                                try { lvPause.pause(); } catch (_) {}
                                try { lvPause.volume = 1.0; } catch (_) {}
                            }
                        } else {
                            window.__vidtubePendingSwitchFadeIn = false;
                            window.__vidtubeFadingOutToPause = true;
                            window.__vidtubeFadeTo(0.0, data.durationMs || 250, function() {
                                window.__vidtubeFadingOutToPause = false;
                                if (!window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                                    window.__vidtubeFadeTo(1.0, 200);
                                    return;
                                }
                                var curV = getPrimaryLocalVideo();
                                if (curV) {
                                    try { curV.pause(); } catch (_) {}
                                    setTimeout(function() {
                                        try {
                                            if (curV.paused && !window.__vidtubeFadeActive && !window.__vidtubePendingSwitchFadeIn) {
                                                curV.volume = 1.0;
                                            }
                                        } catch (_) {}
                                    }, 35);
                                }
                            });
                        }
                    } else if (cmd === 'prepareResumeFadeIn') {
                        window.__bravoUserPaused = false;
                        window.__vidtubeUserPaused = false;
                        window.__vidtubeFadingOutToPause = false;
                        window.__vidtubePendingSwitchFadeIn = false;
                        clearPendingFadeInGuard();
                        var lvPlay = getPrimaryLocalVideo();
                        if (!window.__vidtubeAudioFadeEnabled || window.__bravoUserMuted) {
                            window.__vidtubeCancelFade(true);
                            if (lvPlay && lvPlay.paused) {
                                try {
                                    var pr0 = lvPlay.play();
                                    if (pr0 && pr0.catch) pr0.catch(function(){});
                                } catch (_) {}
                            }
                        } else if (lvPlay) {
                            if (lvPlay.paused) {
                                window.__vidtubeCancelFade(false);
                                try { lvPlay.volume = 0.0; } catch (_) {}
                                try {
                                    var pr1 = lvPlay.play();
                                    if (pr1 && pr1.catch) {
                                        pr1.catch(function() {
                                            if (lvPlay.paused && !window.__vidtubeFadingOutToPause) {
                                                window.__vidtubeCancelFade(true);
                                            }
                                        });
                                    }
                                } catch (_) {}
                                window.__vidtubeFadeTo(1.0, data.durationMs || 250);
                            } else {
                                // Rapid Pause -> Play during fade-out: ramp smoothly back from current volume to 1.0
                                window.__vidtubeFadeTo(1.0, data.durationMs || 250);
                            }
                        }
                    } else if (cmd === 'armSwitchFadeIn') {
                        armPendingSwitchFadeInLocal(data.durationMs || 250);
                    }
                }
            });
        })();
    """

    /**
     * CSS & JS injected when a video has third-party embedding disabled (Error 101 / 150 / 153 / 5)
     * and the player silently recovers inside `https://m.youtube.com/watch?v=<videoId>`.
     */
    private const val DIRECT_WATCH_ISOLATION_SCRIPT = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
            if (typeof window.__bravoUserMuted !== 'boolean') {
                window.__bravoUserMuted = false;
            }
            if (typeof window.__bravoUserPaused !== 'boolean') {
                window.__bravoUserPaused = false;
            }
            if (typeof window.__vidtubeUserPaused !== 'boolean') {
                window.__vidtubeUserPaused = false;
            }
            if (typeof window.__bravoInternalAllowPause !== 'boolean') {
                window.__bravoInternalAllowPause = false;
            }
            if (typeof window.__vidtubeInternalSwitch !== 'boolean') {
                window.__vidtubeInternalSwitch = false;
            }
            if (!Array.isArray(window.__bravoRecoveryHits)) {
                window.__bravoRecoveryHits = [];
            }
            if (!Array.isArray(window.__vidtubeQualityResumeTimers)) {
                window.__vidtubeQualityResumeTimers = [];
            }
            if (typeof window.__vidtubeQualityResumeGuardUntil !== 'number') {
                window.__vidtubeQualityResumeGuardUntil = 0;
            }
            if (typeof window.__isAppInBackground !== 'boolean') {
                window.__isAppInBackground = false;
            }
            if (typeof window.__bravoLastPlayTapMs !== 'number') {
                window.__bravoLastPlayTapMs = 0;
            }
            if (typeof window.__bravoPlayTapRetry !== 'number') {
                window.__bravoPlayTapRetry = 0;
            }
            if (typeof window.__vidtubePreferredQuality !== 'string' || !window.__vidtubePreferredQuality || window.__vidtubePreferredQuality === 'null') {
                window.__vidtubePreferredQuality = 'medium';
            }
            if (typeof window.__vidtubeTargetQuality !== 'string' || !window.__vidtubeTargetQuality || window.__vidtubeTargetQuality === 'null') {
                window.__vidtubeTargetQuality = window.__vidtubePreferredQuality;
            }
            if (typeof window.__bravoPreferredQuality !== 'string' || !window.__bravoPreferredQuality || window.__bravoPreferredQuality === 'null') {
                window.__bravoPreferredQuality = window.__vidtubePreferredQuality;
            }
            if (typeof window.__vidtubeDirectQualityEnforceVid !== 'string') {
                window.__vidtubeDirectQualityEnforceVid = '';
            }
            if (typeof window.__vidtubeDirectQualityEnforceCount !== 'number') {
                window.__vidtubeDirectQualityEnforceCount = 0;
            }
            try {
                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.getPreferredYtQuality === 'function') {
                    var directBridgeQ = String(window.BravoPlayerBridge.getPreferredYtQuality() || '').trim();
                    if (directBridgeQ && directBridgeQ !== 'null') {
                        window.__vidtubePreferredQuality = directBridgeQ;
                        window.__vidtubeTargetQuality = directBridgeQ;
                        window.__bravoPreferredQuality = directBridgeQ;
                    }
                }
            } catch (e) {}
            if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                window.__vidtubeSyncYtPlayerQualityStorage(window.__vidtubePreferredQuality);
            }

            if (!window.__bravoYtPauseLockdownInstalled && typeof HTMLMediaElement !== 'undefined' && HTMLMediaElement.prototype) {
                window.__bravoYtPauseLockdownInstalled = true;
                const __origPause = HTMLMediaElement.prototype.pause;
                window.__bravoOrigMediaPause = __origPause;
                HTMLMediaElement.prototype.pause = function() {
                    if (window.BravoPlayerBridge) {
                        try {
                            if (typeof window.BravoPlayerBridge.isUserExplicitlyPaused === 'function') {
                                var up = !!window.BravoPlayerBridge.isUserExplicitlyPaused();
                                window.__bravoUserPaused = up;
                                window.__vidtubeUserPaused = up;
                            }
                            if (typeof window.BravoPlayerBridge.isInternalAllowPause === 'function') {
                                var internalSw = !!window.BravoPlayerBridge.isInternalAllowPause();
                                window.__bravoInternalAllowPause = internalSw;
                                window.__vidtubeInternalSwitch = internalSw;
                            }
                        } catch (_) {}
                    }
                    if (window.__vidtubeUserPaused || window.__bravoUserPaused || window.__bravoInternalAllowPause || window.__vidtubeInternalSwitch) {
                        return __origPause.apply(this, arguments);
                    }
                    // Block JavaScript-triggered auto-pauses when !window.__vidtubeUserPaused && !window.__vidtubeInternalSwitch
                };
            }

            if (!window.__bravoYtVisibilityGuardInstalled) {
                window.__bravoYtVisibilityGuardInstalled = true;
                function defineVisOverrides(target) {
                    if (!target) return;
                    try { Object.defineProperty(target, 'hidden', { get: function() { return false; }, configurable: true }); } catch (_) {}
                    try { Object.defineProperty(target, 'visibilityState', { get: function() { return 'visible'; }, configurable: true }); } catch (_) {}
                    try { Object.defineProperty(target, 'webkitHidden', { get: function() { return false; }, configurable: true }); } catch (_) {}
                    try { Object.defineProperty(target, 'webkitVisibilityState', { get: function() { return 'visible'; }, configurable: true }); } catch (_) {}
                }
                defineVisOverrides(document);
                if (typeof Document !== 'undefined' && Document.prototype) {
                    defineVisOverrides(Document.prototype);
                }
                try {
                    document.hasFocus = function() { return true; };
                    if (typeof Document !== 'undefined' && Document.prototype) {
                        Document.prototype.hasFocus = function() { return true; };
                    }
                } catch (_) {}
                var blockedEvents = ['visibilitychange', 'webkitvisibilitychange', 'pagehide', 'freeze', 'blur'];
                var blockEvt = function(e) {
                    try {
                        e.stopImmediatePropagation();
                        e.stopPropagation();
                    } catch (_) {}
                };
                for (var idx = 0; idx < blockedEvents.length; idx++) {
                    var ev = blockedEvents[idx];
                    try { document.addEventListener(ev, blockEvt, true); } catch (_) {}
                    try { window.addEventListener(ev, blockEvt, true); } catch (_) {}
                }
            }

            if (typeof window.__vidtubeCaptionsEnabled !== 'boolean') {
                window.__vidtubeCaptionsEnabled = false;
            }
            if (typeof window.__vidtubeSelectedTrack === 'undefined') {
                window.__vidtubeSelectedTrack = null;
            }
            if (!Array.isArray(window.__vidtubeCaptionTracks)) {
                window.__vidtubeCaptionTracks = [];
            }
            if (!window.__vidtubeCaptionsEnabled && document.documentElement) {
                try { document.documentElement.classList.add('vidtube-cc-off'); } catch (_) {}
            }

            if (typeof window.__vidtubeApplyKioskCss === 'function') {
                window.__vidtubeApplyKioskCss();
            }
            window.__bravoDirectWatchIsolated = true;

            function detectAndReportDirectLiveStatus(v) {
                try {
                    var mp = document.getElementById('movie_player');
                    var isLiveNow = !!window.__vidtubeIsLive;
                    if (mp && typeof mp.getVideoData === 'function') {
                        var vd = mp.getVideoData();
                        if (vd && (vd.isLive === true || vd.isLiveContent === true || vd.isLiveHeadPlayable === true)) {
                            isLiveNow = true;
                        }
                    }
                    if (!isLiveNow) {
                        var liveBadge = document.querySelector('.ytp-live-badge, .ytm-live-badge, [class*="live-badge" i]');
                        if (liveBadge && liveBadge.offsetParent !== null) {
                            isLiveNow = true;
                        }
                    }
                    if (!isLiveNow && v && (v.duration === Infinity || v.duration > 43200)) {
                        isLiveNow = true;
                    }
                    var liveEdgeSec = 0;
                    var curSec = 0;
                    if (mp && typeof mp.getCurrentTime === 'function') {
                        var mpCur = mp.getCurrentTime();
                        if (typeof mpCur === 'number' && isFinite(mpCur) && mpCur > 0) {
                            curSec = mpCur;
                        }
                    } else if (v && typeof v.currentTime === 'number' && isFinite(v.currentTime) && v.currentTime > 0) {
                        curSec = v.currentTime;
                    }
                    if (v && v.seekable && v.seekable.length > 0) {
                        var seekEnd = v.seekable.end(v.seekable.length - 1);
                        if (typeof seekEnd === 'number' && isFinite(seekEnd) && seekEnd > 0) {
                            liveEdgeSec = seekEnd;
                        }
                    }
                    if (liveEdgeSec <= 0 && mp && typeof mp.getDuration === 'function') {
                        var mpDur = mp.getDuration();
                        if (typeof mpDur === 'number' && isFinite(mpDur) && mpDur > 0 && Math.abs(mpDur - curSec) <= 43200) {
                            liveEdgeSec = mpDur;
                        }
                    }
                    var isDvr = isLiveNow && (curSec > 45 || (liveEdgeSec > 45 && Math.abs(liveEdgeSec - curSec) <= 43200));
                    window.__vidtubeIsLive = isLiveNow;
                    var directVid = '';
                    try {
                        if (mp && typeof mp.getVideoData === 'function') {
                            var dv = mp.getVideoData();
                            if (dv && dv.video_id) directVid = String(dv.video_id).trim();
                        }
                    } catch (_) {}
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onLiveStatusChanged === 'function') {
                        window.BravoPlayerBridge.onLiveStatusChanged(
                            !!isLiveNow,
                            !!isDvr,
                            liveEdgeSec || curSec || 0,
                            directVid,
                            Number(window.__bravoActiveRequestId) || 0
                        );
                    }
                } catch (e) {}
            }

            window.bravoSeekToLiveEdge = function() {
                try {
                    var mp = document.getElementById('movie_player');
                    var v = document.querySelector('video');
                    var targetEdge = 0;
                    if (mp && typeof mp.getDuration === 'function') {
                        var d = mp.getDuration();
                        if (typeof d === 'number' && isFinite(d) && d > 0) targetEdge = d;
                    }
                    if (v && v.seekable && v.seekable.length > 0) {
                        var se = v.seekable.end(v.seekable.length - 1);
                        if (typeof se === 'number' && isFinite(se) && se > targetEdge) targetEdge = se;
                    }
                    if (targetEdge > 0) {
                        if (mp && typeof mp.seekTo === 'function') {
                            mp.seekTo(targetEdge, true);
                        } else if (v) {
                            v.currentTime = targetEdge;
                        }
                    }
                    window.bravoPlay();
                    window.enforceBravoUnmute();
                } catch (e) {}
            };

            window.enforceBravoUnmute = function() {
                if (window.__bravoUserMuted) return;
                var skipVolRestore = !!(window.__vidtubeFadeActive || window.__vidtubeFadingOutToPause || window.__vidtubePendingSwitchFadeIn);
                try {
                    var mp = document.getElementById('movie_player');
                    if (mp && typeof mp.unMute === 'function') {
                        mp.unMute();
                        if (!skipVolRestore && typeof mp.setVolume === 'function') mp.setVolume(100);
                    }
                } catch (e) {}
                try {
                    var unmuteBtns = document.querySelectorAll('.ytp-unmute, .ytp-unmute-inner, .ytm-unmute-button, button[aria-label*="Unmute" i]');
                    for (var i = 0; i < unmuteBtns.length; i++) {
                        var btn = unmuteBtns[i];
                        if (btn && typeof btn.click === 'function' && !btn.__bravoClicked) {
                            btn.__bravoClicked = true;
                            try { btn.click(); } catch (e2) {}
                        }
                    }
                } catch (e) {}
                try {
                    var vids = document.querySelectorAll('video');
                    for (var j = 0; j < vids.length; j++) {
                        var v = vids[j];
                        if (v.muted) v.muted = false;
                        if (!skipVolRestore && v.volume < 1.0) v.volume = 1.0;
                    }
                } catch (e) {}
            };

            window.bravoPlay = function() {
                window.__bravoUserPaused = false;
                window.__vidtubeUserPaused = false;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                window.__vidtubeFadingOutToPause = false;
                var v = document.querySelector('video');
                var fadeEnabled = (window.__vidtubeAudioFadeEnabled !== false) && !window.__bravoUserMuted;
                if (v && !v.paused && !v.ended) {
                    if (fadeEnabled && (window.__vidtubeFadeActive || v.volume < 0.99) && typeof window.__vidtubeFadeTo === 'function') {
                        window.__vidtubeFadeTo(1.0, 250);
                    } else if (!fadeEnabled && typeof window.__vidtubeCancelFade === 'function') {
                        window.__vidtubeCancelFade(true);
                    }
                    window.enforceBravoUnmute();
                    return;
                }
                if (fadeEnabled && v && typeof window.__vidtubeFadeTo === 'function') {
                    if (typeof window.__vidtubeCancelFade === 'function') window.__vidtubeCancelFade(false);
                    try { v.volume = 0.0; } catch (e) {}
                    window.__vidtubeFadeActive = true;
                } else {
                    if (typeof window.__vidtubeCancelFade === 'function') window.__vidtubeCancelFade(true);
                }
                window.enforceBravoUnmute();
                var mp = document.getElementById('movie_player');
                if (mp && typeof mp.playVideo === 'function') {
                    try { mp.playVideo(); } catch (e) {}
                }
                try {
                    if (v && v.paused) {
                        var p = v.play();
                        if (p && p.catch) p.catch(function(){});
                    }
                } catch (e) {}
                if (fadeEnabled && v && typeof window.__vidtubeFadeTo === 'function') {
                    window.__vidtubeFadeTo(1.0, 250);
                }
            };

            window.bravoUserTapPlay = function() {
                window.__bravoUserPaused = false;
                window.__vidtubeUserPaused = false;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeFadingOutToPause = false;
                window.__bravoLastPlayTapMs = Date.now();
                window.__bravoPlayTapRetry = 0;
                window.bravoPlay();
            };

            window.bravoPause = function(immediate) {
                window.__bravoUserPaused = true;
                window.__vidtubeUserPaused = true;
                window.__vidtubeQualityResumeGuardUntil = 0;
                window.__bravoLastPlayTapMs = 0;
                var mp = document.getElementById('movie_player');
                var v = document.querySelector('video');
                var fadeEnabled = !immediate && (window.__vidtubeAudioFadeEnabled !== false) && !window.__bravoUserMuted;
                function commitDirectPause() {
                    window.__vidtubeFadingOutToPause = false;
                    if (!window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                        if (typeof window.__vidtubeFadeTo === 'function') window.__vidtubeFadeTo(1.0, 200);
                        return;
                    }
                    if (mp && typeof mp.pauseVideo === 'function') {
                        try { mp.pauseVideo(); } catch (e) {}
                    } else {
                        try {
                            if (v) v.pause();
                        } catch (e) {}
                    }
                    if (immediate) {
                        try {
                            var curVNow = document.querySelector('video');
                            if (curVNow && curVNow.paused) curVNow.volume = 1.0;
                        } catch (e) {}
                    } else {
                        setTimeout(function() {
                            try {
                                var curV = document.querySelector('video');
                                if (curV && curV.paused && !window.__vidtubeFadeActive && !window.__vidtubePendingSwitchFadeIn) {
                                    curV.volume = 1.0;
                                }
                            } catch (e) {}
                        }, 35);
                    }
                }
                if (fadeEnabled && v && !v.paused && !v.ended && typeof window.__vidtubeFadeTo === 'function') {
                    window.__vidtubePendingSwitchFadeIn = false;
                    window.__vidtubeFadingOutToPause = true;
                    window.__vidtubeFadeTo(0.0, 250, commitDirectPause);
                } else {
                    if (typeof window.__vidtubeCancelFade === 'function') window.__vidtubeCancelFade(true);
                    commitDirectPause();
                }
            };

            window.bravoSeekTo = function(sec) {
                var mp = document.getElementById('movie_player');
                if (mp && typeof mp.seekTo === 'function') {
                    try { mp.seekTo(sec, true); } catch (e) {}
                } else {
                    var v = document.querySelector('video');
                    if (v) v.currentTime = sec;
                }
            };

            window.bravoSetMuted = function(muted) {
                window.__bravoUserMuted = !!muted;
                var vids = document.querySelectorAll('video');
                for (var i = 0; i < vids.length; i++) {
                    vids[i].muted = !!muted;
                    if (!muted) vids[i].volume = 1.0;
                }
                if (!muted) window.enforceBravoUnmute();
            };

            function reportDirectWatchQualities() {
                try {
                    var mp = document.getElementById('movie_player');
                    if (!mp || typeof mp.getAvailableQualityLevels !== 'function') return [];
                    var raw = mp.getAvailableQualityLevels();
                    if (!Array.isArray(raw)) return [];
                    var filtered = [];
                    for (var i = 0; i < raw.length; i++) {
                        var lv = String(raw[i] || '').trim();
                        if (lv && lv !== 'auto' && lv !== 'default' && filtered.indexOf(lv) === -1) {
                            filtered.push(lv);
                        }
                    }
                    if (filtered.length > 0 && window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAvailableQualitiesChanged === 'function') {
                        window.BravoPlayerBridge.onAvailableQualitiesChanged(filtered.join(','));
                    }
                    return filtered;
                } catch (e) {
                    return [];
                }
            }

            function reportDirectWatchActiveVideo() {
                try {
                    var mp = document.getElementById('movie_player');
                    var vid = '';
                    var title = '';
                    var author = '';
                    if (mp && typeof mp.getVideoData === 'function') {
                        var vd = mp.getVideoData();
                        if (vd) {
                            vid = String(vd.video_id || '').trim();
                            title = String(vd.title || '').trim();
                            author = String(vd.author || '').trim();
                        }
                    }
                    if (!vid) {
                        var m = String(location.search || '').match(/[?&]v=([a-zA-Z0-9_-]{10,12})/);
                        if (m && m[1]) vid = m[1];
                    }
                    if (!vid) return;
                    if (!title && document.title) {
                        title = String(document.title).replace(/\s*-\s*YouTube$/i, '').trim();
                    }
                    var sig = vid + '|' + title + '|' + author;
                    if (window.__bravoLastDirectVideoSig === sig) return;
                    window.__bravoLastDirectVideoSig = sig;
                    window.__bravoExpectedVideoId = vid;
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onActiveVideoChanged === 'function') {
                        window.BravoPlayerBridge.onActiveVideoChanged(vid, title, author);
                    }
                } catch (e) {}
            }

            window.bravoTriggerBoundedResume = function(delaysMs) {
                if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                var delays = Array.isArray(delaysMs) ? delaysMs : [200, 600];
                if (Array.isArray(window.__vidtubeQualityResumeTimers)) {
                    for (var i = 0; i < window.__vidtubeQualityResumeTimers.length; i++) {
                        clearTimeout(window.__vidtubeQualityResumeTimers[i]);
                    }
                }
                window.__vidtubeQualityResumeTimers = [];
                window.__vidtubeQualityResumeGuardUntil = Date.now() + 2000;
                for (var j = 0; j < delays.length; j++) {
                    (function(d) {
                        var tid = setTimeout(function() {
                            if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                            var v = document.querySelector('video');
                            if (v && !v.paused && !v.ended) return;
                            var mp = document.getElementById('movie_player');
                            var st = (mp && typeof mp.getPlayerState === 'function') ? mp.getPlayerState() : -1;
                            if ((v && v.paused && !v.ended) || st === 2 || st === 5) {
                                if (mp && typeof mp.playVideo === 'function') {
                                    try { mp.playVideo(); } catch (e) {}
                                }
                                if (v && v.paused && !v.ended) {
                                    try {
                                        var p = v.play();
                                        if (p && p.catch) p.catch(function(){});
                                    } catch (e) {}
                                }
                            }
                        }, d);
                        window.__vidtubeQualityResumeTimers.push(tid);
                    })(delays[j]);
                }
            };

            var DIRECT_YT_QUALITY_ORDER = ['highres', 'hd2160', 'hd1440', 'hd1080', 'hd720', 'large', 'medium', 'small', 'tiny'];

            function mapDirectYtQualityBadge(q) {
                switch (String(q || '').trim()) {
                    case 'highres': return '2160p+';
                    case 'hd2160': return '2160p';
                    case 'hd1440': return '1440p';
                    case 'hd1080': return '1080p';
                    case 'hd720': return '720p';
                    case 'large': return '480p';
                    case 'medium': return '360p';
                    case 'small': return '240p';
                    case 'tiny': return '144p';
                    default: return 'Auto';
                }
            }

            function bindDirectWatchQualityChangeListener(mp) {
                try {
                    if (!mp || mp.__vidtubeQualityEvtBound || typeof mp.addEventListener !== 'function') return;
                    mp.__vidtubeQualityEvtBound = true;
                    mp.addEventListener('onPlaybackQualityChange', function(evt) {
                        try {
                            var rawQ = (typeof evt === 'string') ? evt : (evt && evt.data ? evt.data : (typeof mp.getPlaybackQuality === 'function' ? mp.getPlaybackQuality() : ''));
                            var q = String(rawQ || '').trim();
                            if (q && q !== 'unknown' && window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onQualityChanged === 'function') {
                                window.BravoPlayerBridge.onQualityChanged(mapDirectYtQualityBadge(q));
                            }
                        } catch (_) {}
                    });
                } catch (_) {}
            }

            function resolveDirectWatchQualityLevel(avail, prefLevel) {
                var pref = String(prefLevel || window.__vidtubePreferredQuality || 'medium').trim();
                if (pref === 'default' || pref === 'auto') return 'default';
                var list = Array.isArray(avail) ? avail : [];
                if (pref === 'max_available') {
                    return list.length > 0 ? list[0] : 'highres';
                }
                if (list.length === 0 || list.indexOf(pref) !== -1) {
                    return pref;
                }
                var targetIdx = DIRECT_YT_QUALITY_ORDER.indexOf(pref);
                if (targetIdx !== -1) {
                    for (var i = targetIdx; i < DIRECT_YT_QUALITY_ORDER.length; i++) {
                        if (list.indexOf(DIRECT_YT_QUALITY_ORDER[i]) !== -1) {
                            return DIRECT_YT_QUALITY_ORDER[i];
                        }
                    }
                    for (var j = targetIdx - 1; j >= 0; j--) {
                        if (list.indexOf(DIRECT_YT_QUALITY_ORDER[j]) !== -1) {
                            return DIRECT_YT_QUALITY_ORDER[j];
                        }
                    }
                }
                return list[0] || pref;
            }

            window.bravoSetQuality = function(level, skipSeekFlush) {
                try {
                    var pref = String(level || window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium').trim();
                    if (!pref || pref === 'null') pref = 'medium';
                    var isAuto = (pref === 'auto' || pref === 'default');
                    var storedPref = isAuto ? 'default' : pref;
                    window.__bravoQualityMode = isAuto ? 'auto' : 'manual';
                    window.__vidtubePreferredQuality = storedPref;
                    window.__vidtubeTargetQuality = storedPref;
                    window.__bravoPreferredQuality = storedPref;
                    if (isAuto) {
                        window.__vidtubeDirectQualityEnforceCount = 0;
                    }
                    if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                        window.__vidtubeSyncYtPlayerQualityStorage(storedPref);
                    }
                    var mp = document.getElementById('movie_player');
                    if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                        window.__bravoInternalAllowPause = false;
                    }
                    var avail = reportDirectWatchQualities();
                    var lowestLevel = (avail && avail.length > 0) ? avail[avail.length - 1] : 'tiny';
                    var highestLevel = (avail && avail.length > 0) ? avail[0] : 'highres';
                    var resolvedLevel = isAuto ? 'default' : resolveDirectWatchQualityLevel(avail, storedPref);
                    if (mp) {
                        bindDirectWatchQualityChangeListener(mp);
                        if (isAuto || resolvedLevel === 'default') {
                            // Silent Auto unlock: release range clamp and return to 'default' with zero seekTo()
                            if (typeof mp.setPlaybackQualityRange === 'function') {
                                mp.setPlaybackQualityRange(lowestLevel, highestLevel);
                            }
                            if (typeof mp.setPlaybackQuality === 'function') {
                                mp.setPlaybackQuality('default');
                            }
                        } else {
                            // Silent manual switch: update range + quality so YouTube switches smoothly at next keyframe
                            if (typeof mp.setPlaybackQualityRange === 'function') {
                                mp.setPlaybackQualityRange(resolvedLevel, resolvedLevel);
                            }
                            if (typeof mp.setPlaybackQuality === 'function') {
                                mp.setPlaybackQuality(resolvedLevel);
                            }
                        }
                    }
                } catch (e) {}
            };

            if (typeof window.__vidtubeSetCaptions !== 'function') {
                window.__vidtubeSetCaptions = function(enabled, optionalLanguageCode) {
                    var wantEnabled = !!enabled;
                    window.__vidtubeCaptionsEnabled = wantEnabled;
                    window.__bravoCaptionsEnabled = wantEnabled;
                    var mp = document.getElementById('movie_player');
                    if (!wantEnabled) {
                        try {
                            if (document.documentElement) {
                                document.documentElement.classList.add('vidtube-cc-off');
                            }
                        } catch (e) {}
                        if (mp && typeof mp.setOption === 'function') {
                            try { mp.setOption('captions', 'track', {}); } catch (e) {}
                            try { mp.setOption('cc', 'track', {}); } catch (e) {}
                        }
                        try {
                            var vids = document.querySelectorAll('video');
                            for (var i = 0; i < vids.length; i++) {
                                var tt = vids[i].textTracks;
                                if (tt) {
                                    for (var j = 0; j < tt.length; j++) {
                                        tt[j].mode = 'disabled';
                                    }
                                }
                            }
                        } catch (e) {}
                        try {
                            var btnOff = document.querySelector('.ytp-subtitles-button');
                            if (btnOff && btnOff.getAttribute('aria-pressed') === 'true') {
                                btnOff.click();
                            }
                        } catch (e) {}
                    } else {
                        try {
                            if (document.documentElement) {
                                document.documentElement.classList.remove('vidtube-cc-off');
                            }
                        } catch (e) {}
                        if (mp && typeof mp.loadModule === 'function') {
                            try { mp.loadModule('captions'); } catch (e) {}
                        }
                        try {
                            var btnOn = document.querySelector('.ytp-subtitles-button');
                            if (btnOn && btnOn.getAttribute('aria-pressed') !== 'true') {
                                btnOn.click();
                            }
                        } catch (e) {}
                    }
                };
            }
            window.bravoSetCaptions = function(enabled, optionalLanguageCode) {
                if (typeof window.__vidtubeSetCaptions === 'function') {
                    window.__vidtubeSetCaptions(enabled, optionalLanguageCode);
                }
            };

            window.bravoRecoverVideoSurface = function() {
                try {
                    window.dispatchEvent(new Event('resize'));
                } catch (e) {}
            };

            function isExpectedFallbackVideoLoaded() {
                var expectedVid = window.__bravoExpectedVideoId || '';
                if (!expectedVid) return true;
                var s = String(location.search || '');
                return s.indexOf('v=' + expectedVid) !== -1 || String(location.href || '').indexOf(expectedVid) !== -1;
            }

            function checkFallbackFirstFrame(v) {
                var activeReqId = (typeof window.__bravoActiveRequestId === 'number') ? window.__bravoActiveRequestId : 0;
                if (window.__bravoFirstFrameSentForId === activeReqId || !v) return;
                if (!window.__bravoDirectWatchIsolated) return;
                if (!isExpectedFallbackVideoLoaded()) return;
                var mp = document.getElementById('movie_player');
                var isAd = mp && (mp.classList.contains('ad-showing') || mp.classList.contains('ad-interrupting'));
                if (!isAd && !v.paused && v.readyState >= 2 && v.videoWidth > 0 && v.currentTime > 0.02) {
                    window.__bravoFirstFrameFired = true;
                    window.__bravoFirstFrameSentForId = activeReqId;
                    if (window.BravoPlayerBridge) {
                        if (typeof window.BravoPlayerBridge.onFirstFrameRendered === 'function') {
                            window.BravoPlayerBridge.onFirstFrameRendered(activeReqId);
                        } else {
                            window.BravoPlayerBridge.onFirstFramePlaying(activeReqId);
                        }
                    }
                }
            }

            function bindDirectVideoListeners() {
                var v = document.querySelector('video');
                if (!v || v.__bravoDirectHooked) return;
                v.__bravoDirectHooked = true;
                window.__bravoInternalAllowPause = false;
                window.enforceBravoUnmute();
                if (!window.__bravoInitialAutoplayRequested && v.paused && !window.__bravoUserPaused) {
                    window.__bravoInitialAutoplayRequested = true;
                    var p = v.play();
                    if (p && p.catch) p.catch(function(){});
                }
                v.addEventListener('loadedmetadata', function() {
                    window.__bravoInternalAllowPause = false;
                    window.enforceBravoUnmute();
                    detectAndReportDirectLiveStatus(v);
                    reportDirectWatchQualities();
                    if (window.__vidtubePipExitQualityLocked !== true &&
                        window.__bravoQualityMode !== 'auto' &&
                        window.__vidtubePreferredQuality &&
                        window.__vidtubePreferredQuality !== 'auto' &&
                        window.__vidtubePreferredQuality !== 'default'
                    ) {
                        window.bravoSetQuality(window.__vidtubePreferredQuality, true);
                    }
                    if (!window.__bravoInitialAutoplayRequested && v.paused && !window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                        window.__bravoInitialAutoplayRequested = true;
                        var p2 = v.play();
                        if (p2 && p2.catch) p2.catch(function(){});
                    }
                });
                v.addEventListener('waiting', function() {
                    if (!v.paused && !v.ended && !window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                        if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                            window.BravoPlayerBridge.onVideoBufferingEvent(true);
                        }
                    }
                });
                v.addEventListener('stalled', function() {
                    if (!v.paused && !v.ended && !window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                        if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                            window.BravoPlayerBridge.onVideoBufferingEvent(true);
                        }
                    }
                });
                v.addEventListener('canplay', function() {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(false);
                    }
                    if (Date.now() < window.__vidtubeQualityResumeGuardUntil && v.paused && !window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                        window.bravoPlay();
                    }
                });
                v.addEventListener('loadeddata', function() {
                    if (Date.now() < window.__vidtubeQualityResumeGuardUntil && v.paused && !window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                        window.bravoPlay();
                    }
                });
                v.addEventListener('play', function() {
                    window.__bravoInternalAllowPause = false;
                    window.enforceBravoUnmute();
                    if (window.BravoPlayerBridge) window.BravoPlayerBridge.onStateChanged(1);
                });
                v.addEventListener('playing', function() {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(false);
                    }
                    window.__bravoInternalAllowPause = false;
                    window.enforceBravoUnmute();
                    detectAndReportDirectLiveStatus(v);
                    var availDirect = reportDirectWatchQualities();
                    reportDirectWatchActiveVideo();
                    var mpDirect = document.getElementById('movie_player');
                    bindDirectWatchQualityChangeListener(mpDirect);
                    var curDirectQ = (mpDirect && typeof mpDirect.getPlaybackQuality === 'function')
                        ? String(mpDirect.getPlaybackQuality() || '').trim()
                        : '';
                    if (window.__vidtubePipExitQualityLocked !== true &&
                        window.__bravoQualityMode !== 'auto' &&
                        window.__vidtubePreferredQuality &&
                        window.__vidtubePreferredQuality !== 'auto' &&
                        window.__vidtubePreferredQuality !== 'default'
                    ) {
                        var resolvedDirect = resolveDirectWatchQualityLevel(availDirect, window.__vidtubePreferredQuality);
                        var expectedVid = String(window.__bravoExpectedVideoId || location.search || '');
                        if (window.__vidtubeDirectQualityEnforceVid !== expectedVid) {
                            window.__vidtubeDirectQualityEnforceVid = expectedVid;
                            window.__vidtubeDirectQualityEnforceCount = 0;
                        }
                        if (!v.__vidtubeInitialDirectQualityLocked) {
                            v.__vidtubeInitialDirectQualityLocked = true;
                            window.__vidtubeDirectQualityEnforceCount += 1;
                            window.bravoSetQuality(window.__vidtubePreferredQuality, true);
                        } else if (resolvedDirect !== 'default' && curDirectQ && curDirectQ !== 'unknown' && curDirectQ !== resolvedDirect && window.__vidtubeDirectQualityEnforceCount < 2) {
                            window.__vidtubeDirectQualityEnforceCount += 1;
                            window.bravoSetQuality(window.__vidtubePreferredQuality, true);
                        } else {
                            window.bravoSetQuality(window.__vidtubePreferredQuality, true);
                        }
                    } else if (curDirectQ && curDirectQ !== 'unknown' && window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onQualityChanged === 'function') {
                        window.BravoPlayerBridge.onQualityChanged(mapDirectYtQualityBadge(curDirectQ));
                    }
                    if (!v.__vidtubeFirstPlayingCaptionEnforced) {
                        v.__vidtubeFirstPlayingCaptionEnforced = true;
                        if (typeof window.__vidtubeSetCaptions === 'function') {
                            window.__vidtubeSetCaptions(
                                !!window.__vidtubeCaptionsEnabled,
                                window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                            );
                        }
                        setTimeout(function() {
                            if (typeof window.__vidtubeSetCaptions === 'function') {
                                window.__vidtubeSetCaptions(
                                    !!window.__vidtubeCaptionsEnabled,
                                    window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                );
                            }
                        }, 600);
                    }
                    checkFallbackFirstFrame(v);
                    if (typeof window.__vidtubeScheduleAudioTrackPoll === 'function') {
                        window.__vidtubeScheduleAudioTrackPoll(false);
                    }
                    if (window.BravoPlayerBridge) {
                        window.BravoPlayerBridge.onStateChanged(1);
                    }
                });
                v.addEventListener('volumechange', function() {
                    if (!window.__bravoUserMuted &&
                        !window.__vidtubeFadeActive &&
                        !window.__vidtubeFadingOutToPause &&
                        !window.__vidtubePendingSwitchFadeIn &&
                        (v.muted || v.volume < 0.99)
                    ) {
                        window.enforceBravoUnmute();
                    }
                });
                v.addEventListener('timeupdate', function() {
                    if (!window.__bravoUserMuted && v.muted) {
                        window.enforceBravoUnmute();
                    }
                    detectAndReportDirectLiveStatus(v);
                    checkFallbackFirstFrame(v);
                    if (!window.__isAppInBackground && isExpectedFallbackVideoLoaded() && window.BravoPlayerBridge) {
                        var activeReqId = (typeof window.__bravoActiveRequestId === 'number') ? window.__bravoActiveRequestId : 0;
                        var mp = document.getElementById('movie_player');
                        var reportedDur = (mp && typeof mp.getDuration === 'function') ? (mp.getDuration() || 0) : (v.duration || 0);
                        if (!isFinite(reportedDur) && v.seekable && v.seekable.length > 0) {
                            reportedDur = v.seekable.end(v.seekable.length - 1);
                        }
                        window.BravoPlayerBridge.onProgressWithState(
                            v.currentTime || 0,
                            isFinite(reportedDur) ? reportedDur : 0,
                            !v.paused && !v.ended && !window.__bravoUserPaused && !window.__vidtubeUserPaused && !window.__vidtubeFadingOutToPause,
                            activeReqId
                        );
                    }
                });
                v.addEventListener('pause', function() {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(false);
                    }
                    if (!window.__bravoUserPaused && !window.__vidtubeUserPaused && !window.__bravoInternalAllowPause && !window.__vidtubeInternalSwitch && !v.ended) {
                        if (Date.now() < window.__vidtubeQualityResumeGuardUntil) {
                            setTimeout(function() {
                                if (!window.__bravoUserPaused && !window.__vidtubeUserPaused && !window.__bravoInternalAllowPause && window.bravoPlay) {
                                    window.bravoPlay();
                                }
                            }, 120);
                            return;
                        }
                    }
                    if (window.BravoPlayerBridge) window.BravoPlayerBridge.onStateChanged(2);
                });
                v.addEventListener('ended', function() {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(false);
                    }
                    if (window.BravoPlayerBridge) window.BravoPlayerBridge.onStateChanged(0);
                });
                v.addEventListener('error', function() {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(false);
                    }
                });
            }

            function autoConfirmContentWarningGate() {
                try {
                    var selectors = [
                        'ytm-player-error-message-renderer button',
                        '.ytp-error button',
                        '.player-error-message button',
                        'ytm-button-renderer button',
                        'button[aria-label*="proceed" i]',
                        'button[aria-label*="understand" i]'
                    ];
                    var buttons = document.querySelectorAll(selectors.join(','));
                    for (var i = 0; i < buttons.length; i++) {
                        var btn = buttons[i];
                        if (!btn || btn.__vidtubeGateClicked) continue;
                        var label = ((btn.innerText || btn.textContent || '') + ' ' + (btn.getAttribute('aria-label') || '')).toLowerCase();
                        if (label.indexOf('understand and wish to proceed') !== -1 ||
                            label.indexOf('wish to proceed') !== -1 ||
                            label.indexOf('i understand') !== -1 ||
                            label.indexOf('watch video') !== -1
                        ) {
                            btn.__vidtubeGateClicked = true;
                            try { btn.click(); } catch (_) {}
                            setTimeout(function() {
                                if (window.bravoPlay) window.bravoPlay();
                            }, 350);
                        }
                    }
                } catch (_) {}
            }

            autoConfirmContentWarningGate();
            bindDirectVideoListeners();
            if (!window.__bravoDirectObserver) {
                window.__bravoDirectObserver = new MutationObserver(function() {
                    autoConfirmContentWarningGate();
                    bindDirectVideoListeners();
                });
                window.__bravoDirectObserver.observe(document.documentElement, {
                    childList: true,
                    subtree: true
                });
            }
        })();
    """

    /**
     * Persistent, idempotent full-viewport Kiosk CSS/JS injector for `m.youtube.com/watch` fallback.
     * - Strictly scoped to `m.youtube.com/watch` (never touches `youtube-nocookie.com/embed`).
     * - Maintains a single `<style id="vidtube-kiosk-css">` hiding YouTube's mobile header, banners,
     *   below-player white title/metadata/comments/related lists, and built-in mobile player HUD overlays
     *   (unless the user explicitly activated Web Player controls).
     * - Pins `#player-container-id` to `100vw x 100vh` (`z-index: 9999`) and sizes `#movie_player`,
     *   `.html5-video-player`, and `video.html5-main-video` to `100%` with `object-fit: contain`
     *   without ever setting `display: none`, `visibility: hidden`, or opaque `background: #000`
     *   on inner `<video>` wrappers that could mask Chromium's hardware video plane.
     * - Re-asserts `<style id="vidtube-kiosk-css">` once on `yt-navigate-finish` for SPA navigations.
     */
    private const val MOBILE_WATCH_KIOSK_CSS_SCRIPT = """
        (function() {
            function isMobileWatchUrl() {
                try {
                    return /(^|\.)m\.youtube\.com$/i.test(location.hostname) && /^\/watch/i.test(location.pathname);
                } catch (_) {
                    return false;
                }
            }

            function buildKioskCss() {
                var hideBuiltInControls = window.__vidtubeWebPlayerMode !== true;
                var css =
                    'html, body { ' +
                    'overflow: hidden !important; margin: 0 !important; padding: 0 !important; ' +
                    'width: 100vw !important; height: 100vh !important; background: transparent !important; } ' +
                    'ytm-app { ' +
                    'overflow: hidden !important; margin: 0 !important; padding: 0 !important; ' +
                    'width: 100vw !important; height: 100vh !important; background: transparent !important; } ' +
                    'html.vidtube-cc-off .ytp-caption-window-container, html.vidtube-cc-off .caption-window { ' +
                    'display: none !important; visibility: hidden !important; opacity: 0 !important; } ' +
                    'ytm-mobile-topbar-renderer, .mobile-topbar-header, .mobile-topbar-header-background, ' +
                    'header, ytm-pivot-bar-renderer, ytm-promoted-sparkles-web-renderer, ' +
                    'ytm-app-banner-renderer, .ytm-autonav-bar { ' +
                    'display: none !important; } ' +
                    'ytm-watch-metadata, ytm-slim-video-metadata-section-renderer, ytm-item-section-renderer, ' +
                    'ytm-single-column-watch-next-results-renderer, ytm-watch-next-secondary-results-renderer, ' +
                    'ytm-engagement-panel-section-list-renderer, #below, ytm-mealbar-promo-renderer, ' +
                    'tp-yt-paper-dialog, ytm-comment-section-renderer, ytm-companion-ad-renderer, ' +
                    '.related-chips-slot-wrapper, #header-bar, .watch-below-the-player { ' +
                    'display: none !important; } ' +
                    '.ytp-unmute, .ytp-unmute-icon, .ytp-unmute-inner, .ytm-unmute-button, ' +
                    'button[class*="unmute"], button[aria-label*="Unmute" i], .ytp-error, ytm-player-error-message-renderer { ' +
                    'display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; } ' +
                    'html, body, #player, #player-container-id, #movie_player, .html5-video-player, .html5-video-container { ' +
                    'width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; ' +
                    'margin: 0 !important; padding: 0 !important; overflow: hidden !important; direction: ltr !important; } ' +
                    '#player-container-id { ' +
                    'position: fixed !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; ' +
                    'z-index: 9999 !important; background: transparent !important; opacity: 1 !important; visibility: visible !important; } ' +
                    '#player, #movie_player, .html5-video-player, .html5-video-container, iframe { ' +
                    'background: transparent !important; opacity: 1 !important; visibility: visible !important; } ' +
                    'video, video.html5-main-video { ' +
                    'position: fixed !important; inset: 0 !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; ' +
                    'width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; ' +
                    'margin: 0 !important; object-fit: contain !important; object-position: center center !important; ' +
                    'transform: none !important; background: transparent !important; visibility: visible !important; opacity: 1 !important; } ';
                if (hideBuiltInControls) {
                    css +=
                        '.player-controls-overlay, .player-controls-content, #player-control-overlay, ' +
                        '.ytp-chrome-top, .ytp-chrome-bottom, .ytp-watermark, .ytp-Watermark, ' +
                        '.ytp-youtube-button, .ytp-pause-overlay { ' +
                        'display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; } ';
                }
                return css;
            }

            function ensureVidTubeKioskCss() {
                try {
                    if (!isMobileWatchUrl()) return;
                    var host = document.head || document.documentElement;
                    if (!host) return;
                    var existing = document.getElementById('vidtube-kiosk-css');
                    var cssText = buildKioskCss();
                    if (existing) {
                        if (existing.textContent !== cssText) {
                            existing.textContent = cssText;
                        }
                        if (!existing.parentNode) {
                            host.appendChild(existing);
                        }
                        return;
                    }
                    var style = document.createElement('style');
                    style.id = 'vidtube-kiosk-css';
                    style.type = 'text/css';
                    style.textContent = cssText;
                    host.appendChild(style);
                } catch (_) {}
            }

            window.__vidtubeApplyKioskCss = ensureVidTubeKioskCss;
            ensureVidTubeKioskCss();

            if (!window.__vidtubeKioskNavBound) {
                window.__vidtubeKioskNavBound = true;
                try {
                    window.addEventListener('yt-navigate-finish', function() {
                        ensureVidTubeKioskCss();
                    }, false);
                } catch (_) {}
                try {
                    document.addEventListener('yt-navigate-finish', function() {
                        ensureVidTubeKioskCss();
                    }, false);
                } catch (_) {}
                try {
                    if (document.readyState === 'loading') {
                        document.addEventListener('DOMContentLoaded', function() {
                            ensureVidTubeKioskCss();
                        }, { once: true });
                    }
                } catch (_) {}
            }
        })();
    """

    /**
     * Document-start video viewport centering CSS injected into BOTH `youtube-nocookie.com/embed`
     * iframes and `m.youtube.com/watch` pages so 1:1 Music album art and square/vertical videos
     * stay strictly centered inside the 16:9 viewport regardless of YouTube's inline `left`/`top`
     * offsets or RTL page direction. Never sets `display: none`, `visibility: hidden`, or opaque
     * `background: #000` on inner `<video>` wrappers.
     */
    private const val VIDEO_VIEWPORT_CENTER_CSS_SCRIPT = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;

            var CENTER_CSS =
                'html, body, #player, #player-container-id, #movie_player, .html5-video-player, .html5-video-container { ' +
                'width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; ' +
                'margin: 0 !important; padding: 0 !important; overflow: hidden !important; direction: ltr !important; } ' +
                '#player-container-id, .html5-video-player { text-align: left !important; } ' +
                'html, body, #player, #player-container-id, #movie_player, .html5-video-player, .html5-video-container, iframe { ' +
                'background: transparent !important; opacity: 1 !important; visibility: visible !important; } ' +
                'video, video.html5-main-video { ' +
                'position: fixed !important; inset: 0 !important; top: 0 !important; left: 0 !important; right: 0 !important; bottom: 0 !important; ' +
                'width: 100vw !important; height: 100vh !important; max-width: 100vw !important; max-height: 100vh !important; ' +
                'margin: 0 !important; object-fit: contain !important; object-position: center center !important; ' +
                'transform: none !important; background: transparent !important; visibility: visible !important; opacity: 1 !important; }';

            function applyLtrToPlayerContainers() {
                try {
                    var els = document.querySelectorAll('#player-container-id, .html5-video-player');
                    for (var i = 0; i < els.length; i++) {
                        if (els[i] && els[i].getAttribute('dir') !== 'ltr') {
                            els[i].setAttribute('dir', 'ltr');
                        }
                    }
                } catch (_) {}
            }

            function ensureVideoCenterCss() {
                try {
                    var host = document.head || document.documentElement;
                    if (!host) return;
                    var existing = document.getElementById('vidtube-video-center-css');
                    if (existing) {
                        if (existing.textContent !== CENTER_CSS) {
                            existing.textContent = CENTER_CSS;
                        }
                        if (!existing.parentNode) {
                            host.appendChild(existing);
                        }
                    } else {
                        var style = document.createElement('style');
                        style.id = 'vidtube-video-center-css';
                        style.type = 'text/css';
                        style.textContent = CENTER_CSS;
                        host.appendChild(style);
                    }
                    applyLtrToPlayerContainers();
                } catch (_) {}
            }

            ensureVideoCenterCss();
            if (!window.__vidtubeVideoCenterBound) {
                window.__vidtubeVideoCenterBound = true;
                try {
                    if (document.readyState === 'loading') {
                        document.addEventListener('DOMContentLoaded', ensureVideoCenterCss, { once: true });
                    }
                    window.addEventListener('load', ensureVideoCenterCss, false);
                    window.addEventListener('yt-navigate-finish', ensureVideoCenterCss, false);
                    document.addEventListener('yt-navigate-finish', ensureVideoCenterCss, false);
                } catch (_) {}
            }
        })();
    """

    /**
     * Document-start Auto quality unlock wrapper injected into both `youtube-nocookie.com/embed`
     * iframes and `m.youtube.com/watch` pages right after `YouTubeAdShield`.
     * Ensures selecting Auto explicitly releases `#movie_player`'s min/max quality clamp via
     * `setPlaybackQualityRange(lowest, highest)` + `setPlaybackQuality('default')`, skips any
     * manual re-enforcement when `window.__bravoQualityMode === 'auto'`, and never seek-flushes Live streams.
     */
    private const val QUALITY_AUTO_UNLOCK_DOCUMENT_START_SCRIPT = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
            if (window.__vidtubeAutoQualityUnlockWrapped) return;
            window.__vidtubeAutoQualityUnlockWrapped = true;

            try {
                var initPref = '';
                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.getPreferredYtQuality === 'function') {
                    initPref = String(window.BravoPlayerBridge.getPreferredYtQuality() || '').trim();
                } else if (typeof window.__vidtubePreferredQuality === 'string') {
                    initPref = String(window.__vidtubePreferredQuality || '').trim();
                }
                if (initPref === 'auto' || initPref === 'default') {
                    window.__bravoQualityMode = 'auto';
                    window.__vidtubePreferredQuality = 'default';
                    window.__vidtubeTargetQuality = 'default';
                    window.__bravoPreferredQuality = 'default';
                } else if (!window.__bravoQualityMode) {
                    window.__bravoQualityMode = 'manual';
                }
            } catch (_) {}

            if (!window.__vidtubeSilentQualityMsgBound) {
                window.__vidtubeSilentQualityMsgBound = true;
                window.addEventListener('message', function(ev) {
                    try {
                        var raw = ev && ev.data;
                        var payload = (typeof raw === 'string') ? JSON.parse(raw) : raw;
                        if (!payload || typeof payload !== 'object') return;
                        if (payload.__vidtubeApplyQualityLock === true) {
                            var windowMs = (typeof payload.silentRestoreMs === 'number' && payload.silentRestoreMs > 0)
                                ? payload.silentRestoreMs
                                : 4000;
                            window.__vidtubeSilentQualityRestoreUntilMs = Date.now() + windowMs;
                        }
                    } catch (_) {}
                }, true);
            }

            var origApplyInner = window.__vidtubeApplyInnerMoviePlayerQuality;
            window.__vidtubeApplyInnerMoviePlayerQuality = function(level, allowSeekFlush) {
                var pref = String(level || window.__vidtubePreferredQuality || 'medium').trim();
                if (!pref || pref === 'null') pref = 'medium';
                var isAuto = (pref === 'auto' || pref === 'default');
                var mp = (typeof document !== 'undefined' && document.getElementById) ? document.getElementById('movie_player') : null;

                // All quality switches are silent and zero-cut (never seekTo-flush audio/video buffers)
                if (!isAuto) {
                    window.__bravoQualityMode = 'manual';
                    if (typeof origApplyInner === 'function') {
                        return origApplyInner(pref, false);
                    }
                    return;
                }

                window.__bravoQualityMode = 'auto';
                window.__vidtubePreferredQuality = 'default';
                window.__vidtubeTargetQuality = 'default';
                window.__bravoPreferredQuality = 'default';
                window.__vidtubeInnerQualityEnforceCount = 0;
                if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                    try { window.__vidtubeSyncYtPlayerQualityStorage('default'); } catch (_) {}
                } else {
                    try { localStorage.removeItem('yt-player-quality'); } catch (_) {}
                    try { sessionStorage.removeItem('yt-player-quality'); } catch (_) {}
                }
                if (!mp) return;

                var levels = [];
                try {
                    if (typeof mp.getAvailableQualityLevels === 'function') {
                        var raw = mp.getAvailableQualityLevels();
                        if (Array.isArray(raw)) {
                            for (var i = 0; i < raw.length; i++) {
                                var lv = String(raw[i] || '').trim();
                                if (lv && lv !== 'auto' && lv !== 'default' && levels.indexOf(lv) === -1) {
                                    levels.push(lv);
                                }
                            }
                        }
                    }
                } catch (_) {}
                var lowest = levels.length > 0 ? levels[levels.length - 1] : 'tiny';
                var highest = levels.length > 0 ? levels[0] : 'highres';

                try {
                    if (typeof mp.setPlaybackQualityRange === 'function') {
                        mp.setPlaybackQualityRange(lowest, highest);
                    }
                    if (typeof mp.setPlaybackQuality === 'function') {
                        mp.setPlaybackQuality('default');
                    }
                } catch (_) {}
            };
        })();
    """

    /**
     * Document-start HTML5 `<video>` buffering/stall listener injected into both
     * `youtube-nocookie.com/embed` iframes and `m.youtube.com/watch` pages.
     * Reports mid-playback stalls on `waiting`/`stalled` (while `!video.paused && !video.ended`)
     * and immediately clears buffering on `playing`, `canplay`, `pause`, `ended`, and `error`.
     */
    private const val VIDEO_BUFFERING_MONITOR_DOCUMENT_START_SCRIPT = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
            if (window.__vidtubeBufferingMonitorBound) return;
            window.__vidtubeBufferingMonitorBound = true;

            function reportBuffering(isBuffering) {
                try {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                        window.BravoPlayerBridge.onVideoBufferingEvent(!!isBuffering);
                    }
                } catch (_) {}
            }

            function handleStallEvent(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                if (!t.paused && !t.ended && !window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                    reportBuffering(true);
                }
            }

            function handleClearEvent(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                reportBuffering(false);
            }

            document.addEventListener('waiting', handleStallEvent, true);
            document.addEventListener('stalled', handleStallEvent, true);
            document.addEventListener('playing', handleClearEvent, true);
            document.addEventListener('canplay', handleClearEvent, true);
            document.addEventListener('pause', handleClearEvent, true);
            document.addEventListener('ended', handleClearEvent, true);
            document.addEventListener('error', handleClearEvent, true);
        })();
    """

    /**
     * Document-start hardware video-decoder watchdog & first-frame decoder reporter injected into
     * BOTH `youtube-nocookie.com/embed` iframes and `m.youtube.com/watch` pages:
     * 1. Reports when the active `<video>` element has decoded its first real frame
     *    (`video.videoWidth > 0 && video.readyState >= 2`) so `144p (Data Saver)` only clamps
     *    AFTER hardware video decoding initializes cleanly.
     * 2. After playback starts (`playing` event or `YT.PlayerState.PLAYING`), runs a single
     *    1200ms check guarded per `videoId` (never loops): if `!video.paused && video.currentTime > 0.5`,
     *    enforces `visibility: visible`, `opacity: 1`, and `transform: none` (never applying 3D
     *    transforms that detach Android WebView's hardware video plane), requests `webView.invalidate()`,
     *    and if `video.videoWidth === 0` (stalled hardware decoder) on non-live videos, triggers a single
     *    automatic `seekTo(video.currentTime, true)` recovery (max 1 retry per video).
     */
    private const val VIDEO_DECODER_WATCHDOG_DOCUMENT_START_SCRIPT = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
            if (window.__vidtubeDecoderWatchdogInstalled) return;
            window.__vidtubeDecoderWatchdogInstalled = true;

            var scheduledWatchdogKey = '';
            var completedWatchdogKey = '';
            var seekRecoveryRetriedKey = '';
            var firstFrameReportedKey = '';
            var lastReportedAspectKey = '';
            var expectedVideoId = '';
            var watchdogTimerId = null;

            function getActiveVideo() {
                return document.querySelector('video.html5-main-video') || document.querySelector('video');
            }

            function extractVideoKey(v, explicitVid) {
                try {
                    if (explicitVid && typeof explicitVid === 'string' && explicitVid.trim()) {
                        return explicitVid.trim();
                    }
                    var mp = document.getElementById('movie_player') || window.bravoPlayer;
                    if (mp && typeof mp.getVideoData === 'function') {
                        var vd = mp.getVideoData();
                        if (vd && vd.video_id) return String(vd.video_id).trim();
                    }
                    if (window.__bravoCurrentVideoId) {
                        return String(window.__bravoCurrentVideoId).trim();
                    }
                    var embedMatch = location.pathname.match(/\/embed\/([A-Za-z0-9_-]{6,})/);
                    if (embedMatch && embedMatch[1]) return embedMatch[1];
                    var qMatch = location.search.match(/[?&]v=([A-Za-z0-9_-]{6,})/);
                    if (qMatch && qMatch[1]) return qMatch[1];
                    if (v && v.currentSrc) return String(v.currentSrc).slice(0, 80);
                } catch (_) {}
                return 'default_video';
            }

            function isLiveStreamNow(v) {
                try {
                    if (window.__vidtubeIsLive === true) return true;
                    if (v && v.duration === Infinity) return true;
                    var mp = document.getElementById('movie_player') || window.bravoPlayer;
                    if (mp && typeof mp.getVideoData === 'function') {
                        var vd = mp.getVideoData();
                        if (vd && (vd.isLive === true || vd.isLiveNow === true || vd.isLiveHeadPlayable === true)) {
                            return true;
                        }
                    }
                    var badge = document.querySelector('.ytp-live-badge, .ytp-live');
                    if (badge && badge.offsetParent !== null) return true;
                } catch (_) {}
                return false;
            }

            function reportVideoDimensions(v, explicitVid) {
                try {
                    var target = v || getActiveVideo();
                    if (!target) return;
                    var vw = target.videoWidth | 0;
                    var vh = target.videoHeight | 0;
                    if (vw <= 0 || vh <= 0) return;
                    var key = extractVideoKey(target, explicitVid);
                    if (expectedVideoId && key && key !== expectedVideoId) {
                        return;
                    }
                    var dimKey = key + ':' + vw + 'x' + vh;
                    if (lastReportedAspectKey === dimKey) return;
                    lastReportedAspectKey = dimKey;
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoDimensionsChanged === 'function') {
                        window.BravoPlayerBridge.onVideoDimensionsChanged(vw, vh, String(key || ''));
                    } else if (window.self !== window.top && window.parent) {
                        try {
                            window.parent.postMessage(JSON.stringify({
                                __vidtubeVideoDimensionsReported: true,
                                videoWidth: vw,
                                videoHeight: vh,
                                videoId: String(key || '')
                            }), '*');
                        } catch (_) {}
                    }
                } catch (_) {}
            }

            function checkAndReportFirstDecodedFrame(v, explicitVid) {
                try {
                    var target = v || getActiveVideo();
                    if (!target) return;
                    reportVideoDimensions(target, explicitVid);
                    if (target.videoWidth > 0 && target.readyState >= 2 && !target.paused && target.currentTime > 0.02) {
                        var key = extractVideoKey(target, explicitVid);
                        if (expectedVideoId && key && key !== expectedVideoId) {
                            return;
                        }
                        if (firstFrameReportedKey !== key) {
                            firstFrameReportedKey = key;
                            if (window.BravoPlayerBridge) {
                                if (typeof window.BravoPlayerBridge.onFirstVideoFrameDecodedForVideo === 'function') {
                                    window.BravoPlayerBridge.onFirstVideoFrameDecodedForVideo(
                                        target.videoWidth | 0,
                                        target.videoHeight | 0,
                                        String(key || '')
                                    );
                                } else if (typeof window.BravoPlayerBridge.onFirstVideoFrameDecoded === 'function') {
                                    window.BravoPlayerBridge.onFirstVideoFrameDecoded(
                                        target.videoWidth | 0,
                                        target.videoHeight | 0
                                    );
                                }
                            }
                        }
                    }
                } catch (_) {}
            }

            function runOneShotDecoderCheck(vidKey) {
                watchdogTimerId = null;
                completedWatchdogKey = vidKey;
                try {
                    var v = getActiveVideo();
                    if (!v) return;
                    checkAndReportFirstDecodedFrame(v, vidKey);
                    if (v.paused || v.ended || !(v.currentTime > 0.5)) return;

                    // Enforce visible, untransformed <video> surface (never apply 3D transforms that detach Chromium's hardware video plane)
                    try {
                        v.style.setProperty('visibility', 'visible', 'important');
                        v.style.setProperty('opacity', '1', 'important');
                        v.style.setProperty('transform', 'none', 'important');
                    } catch (_) {}

                    try {
                        if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onRequestWebViewInvalidate === 'function') {
                            window.BravoPlayerBridge.onRequestWebViewInvalidate();
                        }
                    } catch (_) {}

                    // If hardware video decoder stalled while audio plays (videoWidth === 0), trigger max 1 seekTo recovery
                    if (v.videoWidth === 0 && !isLiveStreamNow(v) && seekRecoveryRetriedKey !== vidKey) {
                        seekRecoveryRetriedKey = vidKey;
                        var curTime = v.currentTime;
                        var didSeek = false;
                        try {
                            var mp = document.getElementById('movie_player') || window.bravoPlayer;
                            if (mp && typeof mp.seekTo === 'function') {
                                mp.seekTo(curTime, true);
                                didSeek = true;
                            }
                        } catch (_) {}
                        if (!didSeek) {
                            try {
                                if (window.parent && window.parent !== window) {
                                    window.parent.postMessage(JSON.stringify({
                                        __vidtubeRequestDecoderSeekRecovery: true,
                                        videoId: vidKey,
                                        seekSec: curTime
                                    }), '*');
                                    didSeek = true;
                                }
                            } catch (_) {}
                        }
                        if (!didSeek) {
                            try { v.currentTime = curTime; } catch (_) {}
                        }
                    }
                } catch (_) {}
            }

            function scheduleDecoderWatchdog(explicitVid) {
                try {
                    var v = getActiveVideo();
                    var vidKey = extractVideoKey(v, explicitVid);
                    if (!vidKey) return;
                    if (completedWatchdogKey === vidKey || scheduledWatchdogKey === vidKey) {
                        return;
                    }
                    if (watchdogTimerId !== null) {
                        clearTimeout(watchdogTimerId);
                        watchdogTimerId = null;
                    }
                    scheduledWatchdogKey = vidKey;
                    watchdogTimerId = setTimeout(function() {
                        runOneShotDecoderCheck(vidKey);
                    }, 1200);
                } catch (_) {}
            }

            window.__vidtubeScheduleDecoderWatchdog = scheduleDecoderWatchdog;

            window.__vidtubeAudioTracks = [];
            var lastAudioTracksReportSig = '';
            var audioTrackRetryTimers = [];

            function clearAudioTrackRetryTimers() {
                for (var i = 0; i < audioTrackRetryTimers.length; i++) {
                    try { clearTimeout(audioTrackRetryTimers[i]); } catch (_) {}
                }
                audioTrackRetryTimers = [];
            }

            function resolveAudioTrackPlayer() {
                var candidates = [];
                try {
                    var mp = document.getElementById('movie_player');
                    if (mp) candidates.push(mp);
                } catch (_) {}
                try {
                    var h5 = document.querySelector('.html5-video-player');
                    if (h5 && candidates.indexOf(h5) === -1) candidates.push(h5);
                } catch (_) {}
                try {
                    if (window.bravoPlayer && candidates.indexOf(window.bravoPlayer) === -1) {
                        candidates.push(window.bravoPlayer);
                    }
                } catch (_) {}
                for (var i = 0; i < candidates.length; i++) {
                    var p = candidates[i];
                    if (p && typeof p.getAvailableAudioTracks === 'function') {
                        return p;
                    }
                }
                return candidates.length > 0 ? candidates[0] : null;
            }

            function extractAudioTrackVideoId(player) {
                try {
                    if (player && typeof player.getVideoData === 'function') {
                        var vd = player.getVideoData();
                        if (vd && typeof vd.video_id === 'string' && /^[A-Za-z0-9_-]{11}$/.test(vd.video_id.trim())) {
                            return vd.video_id.trim();
                        }
                    }
                } catch (_) {}
                try {
                    if (expectedVideoId && /^[A-Za-z0-9_-]{11}$/.test(expectedVideoId)) {
                        return expectedVideoId;
                    }
                    if (window.__bravoCurrentVideoId && /^[A-Za-z0-9_-]{11}$/.test(String(window.__bravoCurrentVideoId).trim())) {
                        return String(window.__bravoCurrentVideoId).trim();
                    }
                    var embedMatch = location.pathname.match(/\/embed\/([A-Za-z0-9_-]{11})/);
                    if (embedMatch && embedMatch[1]) return embedMatch[1];
                    var qMatch = location.search.match(/[?&]v=([A-Za-z0-9_-]{11})/);
                    if (qMatch && qMatch[1]) return qMatch[1];
                } catch (_) {}
                return '';
            }

            function extractAudioTextValue(val) {
                if (!val) return '';
                if (typeof val === 'string') return val.trim();
                if (typeof val === 'object') {
                    if (typeof val.simpleText === 'string' && val.simpleText.trim()) {
                        return val.simpleText.trim();
                    }
                    if (Array.isArray(val.runs) && val.runs.length > 0) {
                        var joined = '';
                        for (var r = 0; r < val.runs.length; r++) {
                            if (val.runs[r] && typeof val.runs[r].text === 'string') {
                                joined += val.runs[r].text;
                            }
                        }
                        if (joined.trim()) return joined.trim();
                    }
                }
                return '';
            }

            function extractAudioTrackInfo(track, fallbackIdx) {
                var name = '';
                var id = '';
                var isDefault = false;
                if (!track || typeof track !== 'object') return { name: '', id: '', isDefault: false };
                try {
                    if (typeof track.getLanguageInfo === 'function') {
                        var langInfo = track.getLanguageInfo();
                        if (langInfo && typeof langInfo === 'object') {
                            name = extractAudioTextValue(langInfo.name) || extractAudioTextValue(langInfo.displayName) || name;
                            id = extractAudioTextValue(langInfo.id) || extractAudioTextValue(langInfo.languageCode) || id;
                            if (langInfo.isDefault === true) isDefault = true;
                        }
                    }
                } catch (_) {}
                try {
                    if (!name) {
                        name = extractAudioTextValue(track.displayName) ||
                            extractAudioTextValue(track.name) ||
                            extractAudioTextValue(track.languageName) || '';
                    }
                    if (track.isDefault === true || track.audioIsDefault === true) {
                        isDefault = true;
                    }
                } catch (_) {}
                // Inspect Object.values(track) (up to depth 2) for YouTube's minified/obfuscated AudioTrackInfo descriptor
                function scanNestedTrackObject(obj, depth) {
                    if (!obj || typeof obj !== 'object' || depth > 2) return;
                    var vals = [];
                    try {
                        vals = Object.values(obj);
                    } catch (_) {
                        try {
                            var ks = Object.keys(obj);
                            for (var ki = 0; ki < ks.length; ki++) vals.push(obj[ks[ki]]);
                        } catch (__) {}
                    }
                    // Pass A: Prefer any nested object exposing BOTH .name/.displayName AND .id/.languageCode
                    for (var i = 0; i < vals.length; i++) {
                        var cand = vals[i];
                        if (cand && typeof cand === 'object' && !Array.isArray(cand)) {
                            var cName = extractAudioTextValue(cand.name) ||
                                extractAudioTextValue(cand.displayName) ||
                                extractAudioTextValue(cand.languageName);
                            var cId = extractAudioTextValue(cand.id) || extractAudioTextValue(cand.languageCode);
                            if (cName && cId) {
                                if (!name) name = cName;
                                if (!id) id = cId;
                                if (cand.isDefault === true || cand.audioIsDefault === true) isDefault = true;
                                return;
                            }
                        }
                    }
                    // Pass B: Accept single field match or descend one level deeper
                    for (var j = 0; j < vals.length; j++) {
                        var cand2 = vals[j];
                        if (cand2 && typeof cand2 === 'object' && !Array.isArray(cand2)) {
                            if (!name) {
                                var lName = extractAudioTextValue(cand2.name) ||
                                    extractAudioTextValue(cand2.displayName) ||
                                    extractAudioTextValue(cand2.languageName);
                                if (lName) name = lName;
                            }
                            if (!id) {
                                var lId = extractAudioTextValue(cand2.id) || extractAudioTextValue(cand2.languageCode);
                                if (lId) id = lId;
                            }
                            if (cand2.isDefault === true || cand2.audioIsDefault === true) isDefault = true;
                            if ((!name || !id) && depth < 2) {
                                scanNestedTrackObject(cand2, depth + 1);
                            }
                        }
                    }
                }
                if (!name || !id) {
                    try { scanNestedTrackObject(track, 1); } catch (_) {}
                }
                try {
                    if (!id) {
                        id = extractAudioTextValue(track.id) || extractAudioTextValue(track.languageCode) || '';
                    }
                } catch (_) {}
                if (!name) {
                    name = id || ('Track ' + (fallbackIdx + 1));
                }
                return { name: name, id: id, isDefault: isDefault };
            }

            function emitAudioTracksReport(vid, json) {
                try {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAudioTracksUpdated === 'function') {
                        window.BravoPlayerBridge.onAudioTracksUpdated(String(vid || ''), json);
                    }
                } catch (_) {}
                try {
                    if (window.parent && window.parent !== window) {
                        window.parent.postMessage(JSON.stringify({
                            __vidtubeAudioTracksReported: true,
                            videoId: String(vid || ''),
                            tracksJson: json
                        }), '*');
                    }
                } catch (_) {}
            }

            function pollAndReportAudioTracks(forceReport) {
                try {
                    var player = resolveAudioTrackPlayer();
                    if (!player || typeof player.getAvailableAudioTracks !== 'function') {
                        return 0;
                    }
                    var vid = extractAudioTrackVideoId(player);
                    if (expectedVideoId && vid && vid !== expectedVideoId) {
                        return 0;
                    }
                    var tracks = player.getAvailableAudioTracks();
                    if (!Array.isArray(tracks) || tracks.length === 0) {
                        window.__vidtubeAudioTracks = [];
                        if (forceReport) {
                            var emptySig = vid + '|0';
                            if (emptySig !== lastAudioTracksReportSig) {
                                lastAudioTracksReportSig = emptySig;
                                emitAudioTracksReport(vid, '[]');
                            }
                        }
                        return 0;
                    }

                    // Preserve exact internal JS track object references required by player.setAudioTrack(track)
                    window.__vidtubeAudioTracks = tracks;

                    var activeTrack = null;
                    try {
                        if (typeof player.getAudioTrack === 'function') {
                            activeTrack = player.getAudioTrack();
                        }
                    } catch (_) {}
                    var activeMeta = extractAudioTrackInfo(activeTrack, -1);
                    var activeRawId = (activeTrack && activeTrack.id !== undefined && activeTrack.id !== null)
                        ? String(activeTrack.id).trim()
                        : '';

                    var payload = [];
                    var matchedActive = false;
                    for (var i = 0; i < tracks.length; i++) {
                        var t = tracks[i];
                        var meta = extractAudioTrackInfo(t, i);
                        var rawId = (t && t.id !== undefined && t.id !== null) ? String(t.id).trim() : '';
                        var isActive = false;
                        if (activeTrack && t === activeTrack) {
                            isActive = true;
                        } else if (activeMeta.id && meta.id && activeMeta.id === meta.id) {
                            isActive = true;
                        } else if (activeRawId && rawId && activeRawId === rawId) {
                            isActive = true;
                        } else if (activeMeta.name && meta.name && activeMeta.name === meta.name) {
                            isActive = true;
                        }
                        if (isActive) matchedActive = true;
                        payload.push({
                            index: i,
                            name: meta.name,
                            id: meta.id,
                            isActive: isActive
                        });
                    }
                    if (!matchedActive && payload.length > 0) {
                        var defIdx = 0;
                        for (var j = 0; j < tracks.length; j++) {
                            if (extractAudioTrackInfo(tracks[j], j).isDefault) {
                                defIdx = j;
                                break;
                            }
                        }
                        payload[defIdx].isActive = true;
                    }

                    var json = JSON.stringify(payload);
                    var sig = vid + '|' + json;
                    if (forceReport || sig !== lastAudioTracksReportSig) {
                        lastAudioTracksReportSig = sig;
                        emitAudioTracksReport(vid, json);
                    }
                    return tracks.length;
                } catch (_) {}
                return 0;
            }

            function scheduleAudioTrackPolling(resetTracks) {
                if (resetTracks) {
                    window.__vidtubeAudioTracks = [];
                    lastAudioTracksReportSig = '';
                }
                clearAudioTrackRetryTimers();
                // Poll immediately and every 1s for up to 5s until tracks populate
                var delays = [0, 1000, 2000, 3000, 4000, 5000];
                var foundMultiple = false;
                for (var i = 0; i < delays.length; i++) {
                    (function(delayMs, isLast) {
                        var tid = setTimeout(function() {
                            if (foundMultiple) return;
                            var count = pollAndReportAudioTracks(isLast);
                            if (count > 1) {
                                foundMultiple = true;
                                clearAudioTrackRetryTimers();
                                // One confirmation check 1s later in case active track settles after initial load
                                var confirmId = setTimeout(function() {
                                    pollAndReportAudioTracks(false);
                                }, 1000);
                                audioTrackRetryTimers.push(confirmId);
                            }
                        }, delayMs);
                        audioTrackRetryTimers.push(tid);
                    })(delays[i], i === delays.length - 1);
                }
            }

            window.__vidtubeScheduleAudioTrackPoll = scheduleAudioTrackPolling;

            window.__vidtubePollAudioTracks = function() {
                pollAndReportAudioTracks(true);
            };

            window.__vidtubeSetAudioTrack = function(index) {
                var idx = Number(index);
                if (!isFinite(idx) || idx < 0) return false;
                idx = Math.floor(idx);
                var player = resolveAudioTrackPlayer();
                var tracks = window.__vidtubeAudioTracks;
                if (!player || typeof player.setAudioTrack !== 'function') return false;
                if (!Array.isArray(tracks) || idx >= tracks.length) {
                    pollAndReportAudioTracks(false);
                    tracks = window.__vidtubeAudioTracks;
                }
                if (!Array.isArray(tracks) || idx >= tracks.length || !tracks[idx]) return false;

                var v = getActiveVideo();
                var wasPlaying = false;
                var savedTime = 0;
                try {
                    var pst = (typeof player.getPlayerState === 'function') ? player.getPlayerState() : -1;
                    wasPlaying = (pst === 1 || pst === 3) || (v ? (!v.paused && !v.ended) : false);
                    if (typeof player.getCurrentTime === 'function') {
                        savedTime = Number(player.getCurrentTime()) || 0;
                    } else if (v) {
                        savedTime = Number(v.currentTime) || 0;
                    }
                } catch (_) {}

                try {
                    player.setAudioTrack(tracks[idx]);
                } catch (_) {
                    return false;
                }

                // Preserve playback position and playing state seamlessly after switching audio track
                setTimeout(function() {
                    try {
                        var p2 = resolveAudioTrackPlayer();
                        var v2 = getActiveVideo();
                        if (savedTime > 0.5 && p2 && typeof p2.getCurrentTime === 'function') {
                            var nowTime = Number(p2.getCurrentTime()) || 0;
                            if (nowTime < 0.25 && Math.abs(nowTime - savedTime) > 1.5 && typeof p2.seekTo === 'function') {
                                p2.seekTo(savedTime, true);
                            }
                        }
                        if (wasPlaying) {
                            if (p2 && typeof p2.playVideo === 'function') {
                                var st2 = (typeof p2.getPlayerState === 'function') ? p2.getPlayerState() : -1;
                                if (st2 !== 1 && st2 !== 3) {
                                    p2.playVideo();
                                }
                            } else if (v2 && v2.paused) {
                                var playPromise = v2.play();
                                if (playPromise && typeof playPromise.catch === 'function') {
                                    playPromise.catch(function() {});
                                }
                            }
                        }
                        pollAndReportAudioTracks(true);
                    } catch (_) {}
                }, 200);

                setTimeout(function() {
                    pollAndReportAudioTracks(true);
                }, 700);
                return true;
            };

            function onVideoPlaying(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                reportVideoDimensions(t);
                checkAndReportFirstDecodedFrame(t);
                scheduleDecoderWatchdog();
                scheduleAudioTrackPolling(false);
            }

            function onVideoFrameCandidate(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                checkAndReportFirstDecodedFrame(t);
            }

            function onVideoLoadedMetadata(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                reportVideoDimensions(t);
                scheduleAudioTrackPolling(false);
            }

            function onVideoResize(e) {
                var t = e && e.target;
                if (!t || t.tagName !== 'VIDEO') return;
                reportVideoDimensions(t);
            }

            document.addEventListener('playing', onVideoPlaying, true);
            document.addEventListener('timeupdate', onVideoFrameCandidate, true);
            document.addEventListener('loadedmetadata', onVideoLoadedMetadata, true);
            document.addEventListener('resize', onVideoResize, true);
            // Lightweight live video color sampler for dynamic YouTube-style Ambient Mode
            var ambientCanvas = null;
            var ambientCtx = null;
            var ambientBlocked = false;
            var lastAmbientC1 = 0;
            var lastAmbientC2 = 0;
            setInterval(function() {
                    if (ambientBlocked || window.__vidtubeAmbientActive !== true) return;
            var v = getActiveVideo();
                if (!v || v.paused || v.ended || v.readyState < 2 || v.videoWidth <= 0 || v.videoHeight <= 0) return;
                try {
                    if (!ambientCanvas) {
                        ambientCanvas = document.createElement('canvas');
                        ambientCanvas.width = 12;
                        ambientCanvas.height = 8;
                        ambientCtx = ambientCanvas.getContext('2d', { willReadFrequently: true });
                    }
                    if (!ambientCtx) return;
                    ambientCtx.drawImage(v, 0, 0, 12, 8);
                    var data = ambientCtx.getImageData(0, 0, 12, 8).data;
                    function avgHalf(xStart, xEnd) {
                        var rS = 0, gS = 0, bS = 0, wS = 0;
                        for (var y = 1; y < 7; y++) {
                            for (var x = xStart; x < xEnd; x++) {
                                var i = (y * 12 + x) * 4;
                                var r = data[i], g = data[i + 1], b = data[i + 2];
                                var mx = Math.max(r, g, b), mn = Math.min(r, g, b);
                                if (mx < 28 || mn > 245) continue;
                                var sat = mx > 0 ? (mx - mn) / mx : 0;
                                var w = 0.25 + sat * sat * 2.5;
                                rS += r * w; gS += g * w; bS += b * w; wS += w;
                            }
                        }
                        if (wS <= 0) return null;
                        var ar = Math.min(255, Math.max(0, Math.round(rS / wS)));
                        var ag = Math.min(255, Math.max(0, Math.round(gS / wS)));
                        var ab = Math.min(255, Math.max(0, Math.round(bS / wS)));
                        return (0xFF000000 | (ar << 16) | (ag << 8) | ab) | 0;
                    }
                    var c1 = avgHalf(0, 6);
                    var c2 = avgHalf(6, 12);
                                       if (c1 !== null && c2 !== null &&
                        (c1 !== lastAmbientC1 || c2 !== lastAmbientC2) &&
                        window.BravoPlayerBridge &&
                        typeof window.BravoPlayerBridge.onAmbientColorsSampled === 'function'
                    ) {
                        lastAmbientC1 = c1;
                        lastAmbientC2 = c2;
                        window.BravoPlayerBridge.onAmbientColorsSampled(c1, c2);
                    }
                } catch (e) {
                    if (e && e.name === 'SecurityError') {
                        ambientBlocked = true;
                    }
                }
            }, 800);

            window.addEventListener('message', function(ev) {
                if (!ev || !ev.data) return;
                try {
                    var data = (typeof ev.data === 'string' && ev.data.charAt(0) === '{')
                        ? JSON.parse(ev.data)
                        : ev.data;
                    if (data && data.__vidtubeResetFirstFrameKey === true) {
                        expectedVideoId = data.videoId ? String(data.videoId).trim() : '';
                        firstFrameReportedKey = '';
                        lastReportedAspectKey = '';
                        scheduleAudioTrackPolling(true);
                        return;
                    }
                    if (data && data.__vidtubeTriggerDecoderWatchdog === true) {
                        if (data.videoId && /^[A-Za-z0-9_-]{11}$/.test(String(data.videoId).trim())) {
                            expectedVideoId = String(data.videoId).trim();
                        }
                        var v = getActiveVideo();
                        reportVideoDimensions(v, data.videoId);
                        checkAndReportFirstDecodedFrame(v, data.videoId);
                        scheduleDecoderWatchdog(data.videoId);
                        scheduleAudioTrackPolling(false);
                        return;
                    }
                    if (data && data.__vidtubePollAudioTracks === true) {
                        if (data.videoId && /^[A-Za-z0-9_-]{11}$/.test(String(data.videoId).trim())) {
                            expectedVideoId = String(data.videoId).trim();
                        }
                        if (data.startPolling === true) {
                            scheduleAudioTrackPolling(!!data.resetTracks);
                        } else {
                            pollAndReportAudioTracks(true);
                        }
                        return;
                    }
                                        if (data && typeof data.__vidtubeSetAmbientActive === 'boolean') {
                        window.__vidtubeAmbientActive = data.__vidtubeSetAmbientActive;
                        return;
                    }

                                       if (data && data.__vidtubeSetAudioTrackCommand === true) {
                        if (typeof window.__vidtubeSetAudioTrack === 'function') {
                            window.__vidtubeSetAudioTrack(data.index);
                        }
                    }
                    if (data && data.__vidtubeSetPlaybackRate === true) {
                        var targetRate = Number(data.rate);
                        if (isFinite(targetRate) && targetRate >= 0.25 && targetRate <= 3.0) {
                            var vidEl = getActiveVideo();
                            if (vidEl) {
                                try { vidEl.playbackRate = targetRate; } catch (_) {}
                            }
                        }
                    }
               } catch (_) {}
            }, false);
        })();
    """

    private fun isMobileWatchFallbackUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("m.youtube.com/watch") ||
            (isDirectWatchFallbackActive && lower.contains("youtube.com/watch"))
    }

    private fun injectMobileWatchKioskCss(view: WebView?, url: String?) {
        val currentUrl = url.orEmpty()
        if (!isMobileWatchFallbackUrl(currentUrl)) return
        view?.evaluateJavascript(MOBILE_WATCH_KIOSK_CSS_SCRIPT, null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreatePlayerWebView(context: Context): BackgroundAwareWebView {
        ensurePrefsLoaded(context)
        val app = context.applicationContext
        appContext = app
        playerWebView?.let { return it }

        val webView = BackgroundAwareWebView(app).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setLayerType(View.LAYER_TYPE_NONE, null)
            setBackgroundColor(android.graphics.Color.BLACK)
            visibility = View.VISIBLE
            alpha = 1f
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            pinImportantRendererPriority()
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToOutline = true
            backgroundPlaybackEnabled = true
            var initialAttachResumed = false
            addOnAttachStateChangeListener(
                object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(v: View) {
                        if (!initialAttachResumed) {
                            initialAttachResumed = true
                            runCatching { onResume() }
                        }
                    }

                    override fun onViewDetachedFromWindow(v: View) = Unit
                }
            )

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadsImagesAutomatically = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                userAgentString =
                    "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            }

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            attachMediaBridge { playing, title ->
                mainHandler.post {
                    if (isTransitioningFullscreen) return@post
                    val current = _state.value
                    if (current.stream != null) {
                        syncForegroundService(isPlaying = playing, overrideTitle = title)
                    }
                }
            }

            addJavascriptInterface(BravoPlayerBridge(), "BravoPlayerBridge")

            // CRITICAL: Attach synchronous document-start YouTube ad pruner & youtube-nocookie.com visibility guard
            // BEFORE calling loadDataWithBaseURL so it runs inside BOTH the wrapper page and the youtube-nocookie.com iframe
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        YouTubeAdShield.DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT,
                        setOf("*")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        MOBILE_WATCH_KIOSK_CSS_SCRIPT,
                        setOf("https://m.youtube.com")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        AUDIO_FADE_DOCUMENT_START_SCRIPT,
                        setOf("*")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        VIDEO_VIEWPORT_CENTER_CSS_SCRIPT,
                        setOf("*")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        QUALITY_AUTO_UNLOCK_DOCUMENT_START_SCRIPT,
                        setOf("*")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        VIDEO_BUFFERING_MONITOR_DOCUMENT_START_SCRIPT,
                        setOf("*")
                    )
                }
                runCatching {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        VIDEO_DECODER_WATCHDOG_DOCUMENT_START_SCRIPT,
                        setOf("*")
                    )
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun getDefaultVideoPoster(): Bitmap = transparentPosterBitmap
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val rawUrl = request?.url?.toString().orEmpty()
                    if (rawUrl.isBlank()) return false
                    val lower = rawUrl.lowercase()
                    // Block any external app intent or vnd.youtube scheme so videos NEVER open the external YouTube app
                    if (lower.startsWith("intent:") ||
                        lower.startsWith("vnd.youtube:") ||
                        lower.startsWith("youtube:") ||
                        lower.startsWith("market:")
                    ) {
                        val extractedFromIntent = YouTubeStreamExtractor.extractVideoId(rawUrl)
                        if (!extractedFromIntent.isNullOrBlank()) {
                            mainHandler.post {
                                onInterceptedYouTubeUrlListener?.invoke(extractedFromIntent)
                            }
                        }
                        return true
                    }
                    // Allow internal embed / fallback watch loads matching currentLoadedVideoId
                    val extractedId = YouTubeStreamExtractor.extractVideoId(rawUrl)
                    if (!extractedId.isNullOrBlank()) {
                        if (YouTubeStreamExtractor.isShortsUrl(rawUrl)) {
                            if (extractedId != currentLoadedVideoId) {
                                mainHandler.post {
                                    onInterceptedYouTubeUrlListener?.invoke(extractedId)
                                }
                            }
                            // Never allow the WebView to load m.youtube.com/shorts/ web UI or launch external YouTube app
                            return true
                        }
                                                                    if (request?.isForMainFrame == true && extractedId != currentLoadedVideoId) {
                            if (_state.value.isVideoEnded && !MainActivity.autoplayNextEnabledState.value) {
                                return true
                            }
                            mainHandler.post {
                                onInterceptedYouTubeUrlListener?.invoke(extractedId)
                            }
                            return true
                        }
  } else if (lower.contains("/shorts/")) {
                        // Ignore invalid /shorts/ links cleanly without redirecting externally
                        return true
                    }
                    return false
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val req = request ?: return null
                    val url = req.url?.toString() ?: return null
                    val blockedLabel = AdBlockerEngine.shouldBlockRequest(
                        requestUrl = url,
                        isForMainFrame = req.isForMainFrame
                    ) ?: return null
                    AdBlockerEngine.recordBlockedAd()
                    return AdBlockerEngine.createBlockedAdResponse(blockedLabel)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    val currentUrl = url.orEmpty()
                    val s = _state.value
                    val maxAudioFlag = s.maxAudioQualityEnabled
                    val audioFadeFlag = s.audioFadeEnabled
                    val isLiveFlag = s.isLive
                    val preferredYtQuality = JSONObject.quote(mapOptionToYtQuality(s.selectedQuality))
                    val qualityModeJs = if (s.selectedQuality == YouTubeQualityOption.AUTO) "'auto'" else "'manual'"
                    view?.evaluateJavascript(
                        "window.__vidtubeMaxAudioEnabled = $maxAudioFlag; window.__vidtubeAudioFadeEnabled = $audioFadeFlag; window.__vidtubeIsLive = $isLiveFlag; window.__bravoQualityMode = $qualityModeJs; window.__vidtubePreferredQuality = $preferredYtQuality; window.__vidtubeTargetQuality = $preferredYtQuality; window.__bravoPreferredQuality = $preferredYtQuality;",
                        null
                    )
                    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                        view?.evaluateJavascript(
                            YouTubeAdShield.DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT,
                            null
                        )
                        view?.evaluateJavascript(
                            AUDIO_FADE_DOCUMENT_START_SCRIPT,
                            null
                        )
                        view?.evaluateJavascript(
                            VIDEO_VIEWPORT_CENTER_CSS_SCRIPT,
                            null
                        )
                        view?.evaluateJavascript(
                            QUALITY_AUTO_UNLOCK_DOCUMENT_START_SCRIPT,
                            null
                        )
                        view?.evaluateJavascript(
                            VIDEO_BUFFERING_MONITOR_DOCUMENT_START_SCRIPT,
                            null
                        )
                        view?.evaluateJavascript(
                            VIDEO_DECODER_WATCHDOG_DOCUMENT_START_SCRIPT,
                            null
                        )
                    }
                    if (isMobileWatchFallbackUrl(currentUrl)) {
                        injectMobileWatchKioskCss(view, currentUrl)
                    }
                    if (isDirectWatchFallbackActive && currentUrl.contains("youtube.com/watch")) {
                        val reqId = currentPlaybackRequestId
                        val quotedExpectedVid = JSONObject.quote(currentLoadedVideoId)
                        view?.evaluateJavascript(
                            "window.__bravoActiveRequestId = $reqId; window.__bravoExpectedVideoId = $quotedExpectedVid; window.__bravoFirstFrameSentForId = -1; window.__vidtubeMaxAudioEnabled = $maxAudioFlag; window.__vidtubeAudioFadeEnabled = $audioFadeFlag; window.__vidtubeIsLive = $isLiveFlag; window.__bravoQualityMode = $qualityModeJs; window.__vidtubePreferredQuality = $preferredYtQuality; window.__vidtubeTargetQuality = $preferredYtQuality; window.__bravoPreferredQuality = $preferredYtQuality; window.__vidtubeCaptionsEnabled = false; window.__vidtubeSelectedTrack = null; if (document.documentElement) document.documentElement.classList.add('vidtube-cc-off'); if ($audioFadeFlag && typeof window.__vidtubeArmSwitchFadeIn === 'function') { window.__vidtubeArmSwitchFadeIn(250); } else { window.__vidtubePendingSwitchFadeIn = $audioFadeFlag; }",
                            null
                        )
                        view?.evaluateJavascript(DIRECT_WATCH_ISOLATION_SCRIPT, null)
                    }
                }

                override fun onPageCommitVisible(view: WebView?, url: String?) {
                    super.onPageCommitVisible(view, url)
                    val currentUrl = url.orEmpty()
                    if (isMobileWatchFallbackUrl(currentUrl)) {
                        injectMobileWatchKioskCss(view, currentUrl)
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val currentUrl = url.orEmpty()
                    val s = _state.value
                    val maxAudioFlag = s.maxAudioQualityEnabled
                    val audioFadeFlag = s.audioFadeEnabled
                    val isLiveFlag = s.isLive
                    val preferredYtQuality = JSONObject.quote(mapOptionToYtQuality(s.selectedQuality))
                    val qualityModeJs = if (s.selectedQuality == YouTubeQualityOption.AUTO) "'auto'" else "'manual'"
                    if (isMobileWatchFallbackUrl(currentUrl)) {
                        injectMobileWatchKioskCss(view, currentUrl)
                    }
                    if (isDirectWatchFallbackActive && currentUrl.contains("youtube.com/watch")) {
                        val reqId = currentPlaybackRequestId
                        val quotedExpectedVid = JSONObject.quote(currentLoadedVideoId)
                        view?.evaluateJavascript(
                            "window.__bravoActiveRequestId = $reqId; window.__bravoExpectedVideoId = $quotedExpectedVid; window.__vidtubeMaxAudioEnabled = $maxAudioFlag; window.__vidtubeAudioFadeEnabled = $audioFadeFlag; window.__vidtubeIsLive = $isLiveFlag; window.__bravoQualityMode = $qualityModeJs; window.__vidtubePreferredQuality = $preferredYtQuality; window.__vidtubeTargetQuality = $preferredYtQuality; window.__bravoPreferredQuality = $preferredYtQuality;",
                            null
                        )
                        view?.evaluateJavascript(DIRECT_WATCH_ISOLATION_SCRIPT, null)
                    }
                }
            }
        }

        playerWebView = webView
        return webView
    }

    /**
     * Returns a persistent [FrameLayout] wrapping [playerWebView] so the WebView stays attached
     * to the same parent container across recompositions and fullscreen transitions.
     */
    fun getOrCreatePersistentHolder(context: Context): FrameLayout {
        val webView = getOrCreatePlayerWebView(context)
        val existing = persistentHolderFrame
        if (existing != null) {
            ensureWebViewAttachedToHolder(existing, webView)
            return existing
        }
        val frame = FrameLayout(context.applicationContext).apply {
            setLayerType(View.LAYER_TYPE_NONE, null)
            setBackgroundColor(android.graphics.Color.BLACK)
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            clipChildren = true
            clipToPadding = true
            clipToOutline = true
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            ensureWebViewAttachedToHolder(this, webView)
        }
        persistentHolderFrame = frame
        return frame
    }

    /**
     * Ensures [playerWebView] is attached directly to [holder] with [ViewGroup.LayoutParams.MATCH_PARENT]
     * width/height, detaching from any stale parent ONLY if its parent is not already [holder].
     */
    fun ensureWebViewAttachedToHolder(
        holder: FrameLayout,
        webView: BackgroundAwareWebView? = playerWebView
    ) {
        val wv = webView ?: return
        val holderLp = holder.layoutParams
        if (holderLp == null ||
            holderLp.width != ViewGroup.LayoutParams.MATCH_PARENT ||
            holderLp.height != ViewGroup.LayoutParams.MATCH_PARENT
        ) {
            holder.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        if (wv.parent !== holder) {
            (wv.parent as? ViewGroup)?.removeView(wv)
            holder.addView(
                wv,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.Gravity.CENTER
                )
            )
        } else {
            val wvLp = wv.layoutParams
            if (wvLp == null ||
                wvLp.width != ViewGroup.LayoutParams.MATCH_PARENT ||
                wvLp.height != ViewGroup.LayoutParams.MATCH_PARENT
            ) {
                wv.layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.Gravity.CENTER
                )
            }
        }
        if (wv.layerType != View.LAYER_TYPE_NONE) {
            wv.setLayerType(View.LAYER_TYPE_NONE, null)
        }
    }

    private class BravoPlayerBridge {
        @JavascriptInterface
        fun isUserExplicitlyPaused(): Boolean {
            return playerWebView?.userExplicitlyPaused == true
        }

        @JavascriptInterface
        fun isInternalAllowPause(): Boolean {
            return internalAllowPause
        }

        @JavascriptInterface
        fun isMaxAudioQualityEnabled(): Boolean {
            return _state.value.maxAudioQualityEnabled
        }

        @JavascriptInterface
        fun getPreferredYtQuality(): String {
            if (isDataSaverStepDownActive &&
                (isTrueBackgroundForDataSaver || activeSessionIsMusic) &&
                !isCurrentlyInPipMode &&
                !exitingFromPip &&
                !isScreenLockedState &&
                !isScreenLockQualityLocked
            ) {
                return "tiny"
            }
            return mapOptionToYtQuality(_state.value.selectedQuality)
        }

        @JavascriptInterface
        fun onAudioTierChanged(audioTierLabel: String) {
            mainHandler.post {
                val clean = audioTierLabel.trim()
                if (clean.isNotEmpty()) {
                    _state.value = _state.value.copy(activeAudioTierBadge = clean)
                }
            }
        }

        @JavascriptInterface
        fun onUnexpectedPause() {
            mainHandler.post {
                playerWebView?.let { wv ->
                    if (wv.isPlayerSessionActive && !wv.userExplicitlyPaused) {
                        wv.ensureAwakeAndVisible()
                    }
                }
            }
        }

        @JavascriptInterface
        fun onPlayerReady() {
            mainHandler.post {
                isIframeShellLoaded = true
                isIframeShellWarming = false
                internalAllowPause = false
                val pendingWarm = pendingWarmStartLoad
                if (pendingWarm != null && pendingWarm.requestId == currentPlaybackRequestId) {
                    cancelPendingWarmStartLoad()
                    _state.value = _state.value.copy(
                        isExtracting = false,
                        isPlayerReady = true
                    )
                    dispatchIframeLoadVideoById(
                        videoId = pendingWarm.videoId,
                        requestId = pendingWarm.requestId,
                        targetYtLevel = pendingWarm.targetYtLevel,
                        startSeconds = pendingWarm.startSeconds,
                        maxAudioEnabled = pendingWarm.maxAudioEnabled,
                        audioFadeEnabled = pendingWarm.audioFadeEnabled,
                        isLiveMode = pendingWarm.isLiveMode
                    )
                    return@post
                }
                if (_state.value.stream != null) {
                    _state.value = _state.value.copy(
                        isExtracting = false,
                        isPlayerReady = true
                    )
                }
            }
        }

        @JavascriptInterface
        fun onFirstFrameRendered(requestId: Long) {
            mainHandler.post {
                commitFirstFrameRenderedOnMain(requestId)
            }
        }

        @JavascriptInterface
        fun onFirstFramePlaying(requestId: Long) {
            mainHandler.post {
                commitFirstFrameRenderedOnMain(requestId)
            }
        }

        @JavascriptInterface
        fun onFirstVideoFrameDecoded(videoWidth: Int, videoHeight: Int) {
            onFirstVideoFrameDecodedForVideo(videoWidth, videoHeight, "")
        }

        private fun updateVideoDimensionsOnMain(videoWidth: Int, videoHeight: Int, reportedVideoId: String) {
            if (videoWidth <= 0 || videoHeight <= 0) return
            val current = _state.value
            if (current.stream == null) return
            val cleanReported = reportedVideoId.trim()
            if (cleanReported.isNotEmpty() && current.videoId != null && cleanReported != current.videoId) {
                return
            }
            val ratio = (videoWidth.toFloat() / videoHeight.toFloat()).coerceIn(0.4f, 3.0f)
            val portrait = ratio < 0.95f
            if (current.isPortraitVideo != portrait || kotlin.math.abs(current.videoAspectRatio - ratio) > 0.02f) {
                _state.value = current.copy(
                    videoAspectRatio = ratio,
                    isPortraitVideo = portrait
                )
            }
        }

        @JavascriptInterface
        fun onAmbientColorsSampled(primaryArgb: Int, secondaryArgb: Int) {
            mainHandler.post {
                if (_state.value.stream == null || !_state.value.ambientModeEnabled) return@post
                _ambientColors.value = Color(primaryArgb) to Color(secondaryArgb)
            }
        }


        fun onVideoDimensionsChanged(videoWidth: Int, videoHeight: Int, reportedVideoId: String) {
            mainHandler.post {
                updateVideoDimensionsOnMain(videoWidth, videoHeight, reportedVideoId)
            }
        }

        @JavascriptInterface
        fun onFirstVideoFrameDecodedForVideo(videoWidth: Int, videoHeight: Int, reportedVideoId: String) {
            mainHandler.post {
                if (videoWidth <= 0) return@post
                val current = _state.value
                if (current.stream == null) return@post
                val cleanReported = reportedVideoId.trim()
                if (cleanReported.isNotEmpty() && current.videoId != null && cleanReported != current.videoId) {
                    return@post
                }
                if (videoHeight > 0) {
                    updateVideoDimensionsOnMain(videoWidth, videoHeight, cleanReported)
                }
                commitFirstFrameRenderedOnMain(currentPlaybackRequestId)
            }
        }

        @JavascriptInterface
        fun onRequestWebViewInvalidate() {
            mainHandler.post {
                enforceExpandedWebViewVisibleAndOpaque()
                playerWebView?.invalidate()
                persistentHolderFrame?.invalidate()
            }
        }

        @JavascriptInterface
        fun onLiveStatusChanged(
            isLive: Boolean,
            isDvrEnabled: Boolean,
            liveEdgeSeconds: Double,
            videoId: String,
            requestId: Long
        ) {
            mainHandler.post {
                if (requestId > 0L && requestId != currentPlaybackRequestId) return@post
                val current = _state.value
                val cleanVid = videoId.trim()
                if (cleanVid.isNotEmpty() && current.videoId != null && cleanVid != current.videoId) {
                    return@post
                }
                val currentProgress = _progressState.value
                // Never one-way latch a stale live flag onto a non-live VOD video
                val effectiveIsLive = isLive || (current.stream?.isLive == true)
                val nowWallMs = SystemClock.elapsedRealtime()
                // If inner iframe already reported authoritative #movie_player DVR bounds recently,
                // only update isLive flag without overwriting exact DVR window / atLiveEdge state.
                if (effectiveIsLive &&
                    lastAuthoritativeLiveDvrAtMs > 0L &&
                    (nowWallMs - lastAuthoritativeLiveDvrAtMs) < 2_500L
                ) {
                    if (current.isLive != effectiveIsLive) {
                        _state.value = current.copy(isLive = effectiveIsLive)
                        endTemporarySpeedBoost()
                        reconcileBackgroundDataSaver()
                        syncForegroundService(isPlaying = _state.value.isPlaying)
                    }
                    return@post
                }
                val curSec = currentProgress.positionMs / 1000.0
                val prelimDvr = effectiveIsLive && (isDvrEnabled || current.isDvrEnabled)
                val (resolvedEdgeSec, resolvedDvrStartSec, atLiveEdge) = if (effectiveIsLive) {
                    resolveLiveHeadMetrics(
                        positionSec = curSec,
                        reportedDurationSec = liveEdgeSeconds,
                        isDvrEnabled = prelimDvr
                    )
                } else {
                    Triple(0.0, 0.0, true)
                }
                val effectiveDvr = effectiveIsLive && (
                    isDvrEnabled ||
                        current.isDvrEnabled ||
                        (resolvedEdgeSec > 45.0 && (resolvedEdgeSec - resolvedDvrStartSec) > 45.0)
                )
                val finalAtLiveEdge = !effectiveIsLive || !effectiveDvr || atLiveEdge
                val effectiveDurationMs = if (effectiveIsLive) {
                    if (resolvedEdgeSec > 0.0) (resolvedEdgeSec * 1000.0).toLong() else currentProgress.durationMs
                } else if (liveEdgeSeconds.isFinite() && liveEdgeSeconds > 0.0) {
                    (liveEdgeSeconds * 1000.0).toLong()
                } else {
                    currentProgress.durationMs
                }
                val effectiveBufferedMs = if (effectiveIsLive) {
                    effectiveDurationMs
                } else if (effectiveDurationMs > 0L) {
                    (currentProgress.positionMs + (effectiveDurationMs * 0.14).toLong())
                        .coerceIn(currentProgress.positionMs, effectiveDurationMs)
                } else {
                    0L
                }
                _progressState.value = currentProgress.copy(
                    durationMs = effectiveDurationMs,
                    bufferedMs = effectiveBufferedMs,
                    liveEdgeSeconds = resolvedEdgeSec,
                    liveDvrStartSeconds = resolvedDvrStartSec
                )
                val liveChanged = current.isLive != effectiveIsLive
                val nextState = current.copy(
                    isLive = effectiveIsLive,
                    isDvrEnabled = effectiveDvr,
                    isAtLiveEdge = finalAtLiveEdge,
                    playbackSpeed = if (effectiveIsLive && finalAtLiveEdge) 1.0f else current.playbackSpeed
                )
                if (nextState != current) {
                    _state.value = nextState
                }
                if (liveChanged && effectiveIsLive) {
                    endTemporarySpeedBoost()
                    reconcileBackgroundDataSaver()
                    syncForegroundService(isPlaying = _state.value.isPlaying)
                }
            }
        }

        @JavascriptInterface
        fun onLiveDvrProgress(
            isLive: Boolean,
            isDvr: Boolean,
            currentSec: Double,
            seekableStartSec: Double,
            seekableEndSec: Double,
            isAtLiveHeadFlag: Int,
            isActuallyPlaying: Boolean,
            videoId: String,
            requestId: Long
        ) {
            mainHandler.post {
                // Reject stale or non-live callbacks strictly by requestId and videoId
                if (!isLive) return@post
                if (requestId > 0L && requestId != currentPlaybackRequestId) return@post
                val current = _state.value
                val cleanVid = videoId.trim()
                if (current.stream == null) return@post
                if (cleanVid.isNotEmpty() && current.videoId != null && cleanVid != current.videoId) {
                    return@post
                }
                if (cleanVid.isNotEmpty() && currentLoadedVideoId.isNotBlank() && cleanVid != currentLoadedVideoId) {
                    return@post
                }
                if (requestId <= 0L && cleanVid.isEmpty() && !current.isLive && current.stream.isLive != true) {
                    return@post
                }
                val currentProgress = _progressState.value
                val effectiveIsLive = true

                val nowWallMs = SystemClock.elapsedRealtime()
                val hasAuthoritativeRange = seekableStartSec.isFinite() &&
                    seekableEndSec.isFinite() &&
                    seekableStartSec >= 0.0 &&
                    seekableEndSec > seekableStartSec
                if (!hasAuthoritativeRange) {
                    return@post
                }
                lastAuthoritativeLiveDvrAtMs = nowWallMs

                val clampedStartSec = if ((seekableEndSec - seekableStartSec) > MAX_LIVE_DVR_WINDOW_SEC) {
                    seekableEndSec - MAX_LIVE_DVR_WINDOW_SEC
                } else {
                    seekableStartSec
                }
                val dvrSpanSec = (seekableEndSec - clampedStartSec).coerceAtLeast(0.0)
                val effectiveDvr = isDvr || current.isDvrEnabled || dvrSpanSec > 30.0
                val inSeekToLiveGrace = liveSeekToEdgeGraceUntilMs > 0L && nowWallMs < liveSeekToEdgeGraceUntilMs
                val inDvrSeekPending = liveDvrSeekPendingUntilMs > 0L && nowWallMs < liveDvrSeekPendingUntilMs

                val safeCurSec = if (currentSec.isFinite() && currentSec >= clampedStartSec) {
                    currentSec.coerceIn(clampedStartSec, seekableEndSec)
                } else {
                    seekableEndSec
                }

                // Keep live anchor synchronized with the authoritative live edge
                liveHeadAtAnchorSec = seekableEndSec
                liveAnchorWallClockMs = nowWallMs
                liveStreamAnchored = true

                val behindSec = (seekableEndSec - safeCurSec).coerceAtLeast(0.0)
                val atLiveEdge = when {
                    inSeekToLiveGrace -> true
                    inDvrSeekPending -> false
                    !effectiveDvr -> true
                    isAtLiveHeadFlag == 1 && behindSec <= 25.0 -> true
                    isAtLiveHeadFlag == 0 -> behindSec <= 10.0
                    else -> behindSec <= 15.0
                }

                val edgeMs = (seekableEndSec * 1000.0).toLong().coerceAtLeast(1L)
                val startMs = (clampedStartSec * 1000.0).toLong().coerceAtLeast(0L)
                val reportedPosMs = when {
                    inSeekToLiveGrace -> edgeMs
                    inDvrSeekPending -> currentProgress.positionMs.coerceIn(startMs, edgeMs)
                    atLiveEdge -> edgeMs
                    else -> (safeCurSec * 1000.0).toLong().coerceIn(startMs, edgeMs)
                }

                // Keep wrapper aware of whether viewer is at live edge so liveStallWatcher never yanks DVR viewers back to live
                playerWebView?.evaluateJavascript(
                    "if (window.__bravoActiveRequestId === $currentPlaybackRequestId) { window.__vidtubeIsAtLiveEdge = ${atLiveEdge}; window.__vidtubeIsLive = true; }",
                    null
                )

                _progressState.value = PlaybackProgressState(
                    positionMs = reportedPosMs,
                    durationMs = edgeMs,
                    bufferedMs = edgeMs,
                    liveEdgeSeconds = seekableEndSec,
                    liveDvrStartSeconds = clampedStartSec
                )

                val webView = playerWebView
                val readyNow = current.isVideoReadyForDisplay || (isActuallyPlaying && safeCurSec > 0.02)
                if (readyNow) {
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                    cancelFirstFrameSafetyTimeout()
                }
                if (isActuallyPlaying) {
                    clearMidPlaybackBufferingOnMain()
                    internalAllowPause = false
                    webView?.userExplicitlyPaused = false
                }
                val effectivePlaying = when {
                    isActuallyPlaying -> true
                    webView?.userExplicitlyPaused == true -> false
                    else -> current.isPlaying
                }
                val liveChanged = current.isLive != effectiveIsLive
                val nextState = current.copy(
                    isLive = effectiveIsLive,
                    isDvrEnabled = effectiveDvr,
                    isAtLiveEdge = atLiveEdge,
                    playbackSpeed = if (atLiveEdge) 1.0f else current.playbackSpeed,
                    isPlaying = effectivePlaying,
                    isBuffering = if (isActuallyPlaying) false else current.isBuffering,
                    isVideoReadyForDisplay = readyNow,
                    hasFatalPlaybackError = if (readyNow) false else current.hasFatalPlaybackError,
                    showReconnectLivePill = if (isActuallyPlaying) false else current.showReconnectLivePill
                )
                if (nextState != current) {
                    _state.value = nextState
                }
                if (liveChanged) {
                    endTemporarySpeedBoost()
                    reconcileBackgroundDataSaver()
                    syncForegroundService(isPlaying = effectivePlaying)
                }
            }
        }

        @JavascriptInterface
        fun onLiveStallRecoveryExhausted() {
            mainHandler.post {
                clearMidPlaybackBufferingOnMain()
                val current = _state.value
                val vid = current.videoId ?: currentLoadedVideoId
                if (!isDirectWatchFallbackActive && vid.isNotBlank()) {
                    activateDirectWatchFallback(vid)
                } else {
                    _state.value = current.copy(
                        isBuffering = false,
                        showReconnectLivePill = true
                    )
                }
            }
        }

        @JavascriptInterface
        fun onVideoBufferingEvent(isBuffering: Boolean) {
            mainHandler.post {
                if (isBuffering) {
                    scheduleMidPlaybackBufferingOnMain()
                } else {
                    clearMidPlaybackBufferingOnMain()
                }
            }
        }

        @JavascriptInterface
        fun onStateChanged(ytState: Int) {
            mainHandler.post {
                val current = _state.value
                val webView = playerWebView
                val nowMs = System.currentTimeMillis()
                val inQualityResumeGuard = nowMs < qualitySwitchResumeGuardUntilMs
                val inPipExitGuard = nowMs < pipExitResumeGuardUntilMs
                if ((ytState == 2 || ytState == 5) &&
                    webView?.userExplicitlyPaused != true &&
                    !internalAllowPause &&
                    (isTransitioningFullscreen || inQualityResumeGuard || inPipExitGuard)
                ) {
                    // Unsolicited pause/cued event during a quality switch, mode switch, fullscreen transition,
                    // or PiP exit: keep UI play state steady while bounded auto-resume guard fires.
                    if (inPipExitGuard) {
                        ensurePipExitPlaybackContinuity("[120, 400]")
                    } else {
                        webView?.ensureAwakeAndVisible()
                    }
                    return@post
                }
                val userPaused = webView?.userExplicitlyPaused == true
                when (ytState) {
                    3 -> {
                        if (!userPaused) {
                            scheduleMidPlaybackBufferingOnMain()
                        } else {
                            clearMidPlaybackBufferingOnMain()
                        }
                    }
                    1, 2, 0 -> clearMidPlaybackBufferingOnMain()
                }
                val playing = when (ytState) {
                    1 -> true
                    3 -> current.isVideoReadyForDisplay && !userPaused
                    2, 0 -> false
                    else -> current.isPlaying
                }
                val buffering = (ytState == 3 || ytState == -1) && ytState != 1
                if (ytState == 1 || ytState == 3) {
                    internalAllowPause = false
                }
                // Never dismiss loading curtain early on UNSTARTED / BUFFERING / CUED / raw PLAYING(t=0):
                // keep isVideoReadyForDisplay synchronized strictly to first rendered frame (with 2500ms safety net).
                val readyNow = current.isVideoReadyForDisplay
                if (ytState == 1) {
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                    if (!readyNow) {
                        scheduleFirstFrameSafetyTimeout(currentPlaybackRequestId)
                    }
                } else if (ytState == 2 || ytState == 0) {
                    cancelFirstFrameSafetyTimeout()
                }
                _state.value = current.copy(
                    isExtracting = false,
                    isPlaying = playing,
                    isBuffering = buffering,
                    isVideoReadyForDisplay = readyNow,
                    hasFatalPlaybackError = if (readyNow) false else current.hasFatalPlaybackError,
                    isLiveStreamEnded = if (ytState == 1 || ytState == 3) false else current.isLiveStreamEnded,
                    isVideoEnded = if (ytState == 1 || ytState == 3) false else current.isVideoEnded,
                    showReconnectLivePill = if (ytState == 1) false else current.showReconnectLivePill
                )
                if (ytState == 1) {
                    enforceExpandedWebViewVisibleAndOpaque()
                }

                if (isTransitioningFullscreen) return@post

                val streamTitle = current.stream?.let { "${it.title} • ${it.author}" }
                    ?: "Bravo Video Player"
                when (ytState) {
                    1, 3 -> {
                        if (!userPaused) {
                            webView?.apply {
                                isPlayerSessionActive = true
                                userExplicitlyPaused = false
                                updateMediaPlayingState(true)
                                androidMediaBridge.onMediaStateChanged(true, streamTitle)
                            }
                            applyPendingKioskResumeSeekIfNeeded()
                            syncForegroundService(isPlaying = true, overrideTitle = streamTitle)
                        }
                    }
                    2 -> {
                        flushWatchProgress(force = true)
                        webView?.androidMediaBridge?.onMediaStateChanged(false, streamTitle)
                        syncForegroundService(isPlaying = false, overrideTitle = streamTitle)
                    }
                    0 -> {
                        if (current.isLive) {
                            // Never trigger false auto-next on live streams: mark live stream ended cleanly
                            _state.value = _state.value.copy(
                                isPlaying = false,
                                isBuffering = false,
                                isLiveStreamEnded = true
                            )
                            webView?.androidMediaBridge?.onMediaStateChanged(false, streamTitle)
                            syncForegroundService(isPlaying = false, overrideTitle = streamTitle)
                        } else {
                            val endedVid = current.videoId ?: currentLoadedVideoId
                            if (endedVid.isNotBlank()) {
                                WatchProgressStore.removeProgress(endedVid)
                            }
                            val handledBySleepTimer = SleepTimerManager.onVideoEndedReached()
                            val didAdvance = if (handledBySleepTimer) {
                                restoreSleepTimerVolume()
                                false
                            } else {
                                onVideoEndedListener?.invoke() ?: tryAutoPlayNextCandidateOnMain()
                            }
                                                      if (!didAdvance) {
                                webView?.userExplicitlyPaused = true
                                _state.value = _state.value.copy(
                                    isPlaying = false,
                                    isBuffering = false,
                                    isVideoEnded = true
                                )
                                webView?.evaluateJavascript(
                                    """
                                    (function() {
                                        window.__bravoUserPaused = true;
                                        window.__vidtubeUserPaused = true;
                                        if (typeof window.bravoPause === 'function') {
                                            window.bravoPause(true);
                                        }
                                        try {
                                            var mp = document.getElementById('movie_player');
                                            if (mp && typeof mp.setAutonav === 'function') {
                                                mp.setAutonav(false);
                                            }
                                            var cancelBtn = document.querySelector('.ytp-autonav-endscreen-upnext-cancel-button, .ytm-autonav-cancel-button, button[aria-label*="Cancel" i]');
                                            if (cancelBtn && typeof cancelBtn.click === 'function') {
                                                cancelBtn.click();
                                            }
                                        } catch (_) {}
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                                webView?.androidMediaBridge?.onMediaStateChanged(false, streamTitle)
                                syncForegroundService(isPlaying = false, overrideTitle = streamTitle)
                            }
                        }
                    }
                }
            }
        }

        @JavascriptInterface
        fun onActiveVideoChanged(videoId: String, title: String, author: String) {
            mainHandler.post {
                handleActiveVideoChangedOnMain(
                    rawVideoId = videoId,
                    rawTitle = title,
                    rawAuthor = author
                )
            }
        }
        @JavascriptInterface
        fun onBufferedFractionChanged(bufferedFraction: Double, requestId: Long) {
            mainHandler.post {
                if (requestId > 0L && requestId != currentPlaybackRequestId) return@post
                if (!bufferedFraction.isFinite() || bufferedFraction < 0.0) return@post
                val clamped = bufferedFraction.coerceIn(0.0, 1.0)
                lastRealBufferedFraction = clamped
                val current = _state.value
                val currentProgress = _progressState.value
                if (!current.isLive && currentProgress.durationMs > 0L) {
                    val realBufferedMs = (currentProgress.durationMs * clamped).toLong()
                        .coerceIn(currentProgress.positionMs, currentProgress.durationMs)
                    if (realBufferedMs != currentProgress.bufferedMs) {
                        _progressState.value = currentProgress.copy(bufferedMs = realBufferedMs)
                    }
                }
            }
        }


        @JavascriptInterface
        fun onProgress(positionSec: Double, durationSec: Double) {
            mainHandler.post {
                val current = _state.value
                val currentProgress = _progressState.value
                val posMs = (positionSec * 1000.0).toLong().coerceAtLeast(0L)
                val durMs = if (durationSec.isFinite() && durationSec > 0.0) {
                    (durationSec * 1000.0).toLong()
                } else {
                    currentProgress.durationMs
                }
                val nowWallMs = SystemClock.elapsedRealtime()
                val hasFreshAuthoritativeDvr = current.isLive &&
                    lastAuthoritativeLiveDvrAtMs > 0L &&
                    (nowWallMs - lastAuthoritativeLiveDvrAtMs) < 2_500L
                if (!hasFreshAuthoritativeDvr) {
                    val (liveEdge, liveDvrStart, atLiveEdge) = if (current.isLive) {
                        resolveLiveHeadMetrics(
                            positionSec = positionSec,
                            reportedDurationSec = durationSec,
                            isDvrEnabled = current.isDvrEnabled
                        )
                    } else {
                        Triple(currentProgress.liveEdgeSeconds, 0.0, true)
                    }
                    val effectiveDurMs = if (current.isLive) {
                        if (liveEdge > 0.0) (liveEdge * 1000.0).toLong() else posMs
                    } else {
                        durMs
                    }
                                      val bufferedMs = if (current.isLive) {
                        effectiveDurMs
                    } else if (effectiveDurMs > 0L && lastRealBufferedFraction >= 0.0) {
                        (effectiveDurMs * lastRealBufferedFraction).toLong()
                            .coerceIn(posMs, effectiveDurMs)
                    } else {
                        posMs
                    }
  _progressState.value = PlaybackProgressState(
                        positionMs = posMs,
                        durationMs = effectiveDurMs,
                        bufferedMs = bufferedMs,
                        liveEdgeSeconds = liveEdge,
                        liveDvrStartSeconds = liveDvrStart
                    )
                    val readyNow = current.isVideoReadyForDisplay ||
                        (isDirectWatchFallbackActive &&
                            positionSec > 0.02 &&
                            !current.isBuffering &&
                            playerWebView?.userExplicitlyPaused != true)
                    if (readyNow && !current.isVideoReadyForDisplay) {
                        mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                        cancelFirstFrameSafetyTimeout()
                    }
                    val nextProgressState = current.copy(
                        isAtLiveEdge = atLiveEdge,
                        isVideoReadyForDisplay = readyNow,
                        hasFatalPlaybackError = if (readyNow) false else current.hasFatalPlaybackError
                    )
                    if (nextProgressState != current) {
                        _state.value = nextProgressState
                    }
                    if (readyNow && !current.isVideoReadyForDisplay) {
                        enforceExpandedWebViewVisibleAndOpaque()
                    }
                }
                if (current.isPlaying) {
                    flushWatchProgress(force = false)
                }
            }
        }

        @JavascriptInterface
        fun onProgressWithState(
            positionSec: Double,
            durationSec: Double,
            isActuallyPlaying: Boolean,
            requestId: Long
        ) {
            mainHandler.post {
                if (requestId != currentPlaybackRequestId) return@post
                val current = _state.value
                val currentProgress = _progressState.value
                val posMs = (positionSec * 1000.0).toLong().coerceAtLeast(0L)
                val durMs = if (durationSec.isFinite() && durationSec > 0.0) {
                    (durationSec * 1000.0).toLong()
                } else {
                    currentProgress.durationMs
                }
                val webView = playerWebView
                val readyNow = current.isVideoReadyForDisplay ||
                    (isActuallyPlaying && positionSec > 0.02)
                if (readyNow) {
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                    cancelFirstFrameSafetyTimeout()
                } else if (isActuallyPlaying) {
                    scheduleFirstFrameSafetyTimeout(requestId)
                }
                     if (isActuallyPlaying || (readyNow && !current.isVideoReadyForDisplay)) {
                    enforceExpandedWebViewVisibleAndOpaque()
                }
                val isEnded = !current.isLive &&
                    durationSec.isFinite() &&
                    durationSec > 0.0 &&
                    positionSec >= durationSec - 0.4
                if (isActuallyPlaying) {
                    val nowElapsed = SystemClock.elapsedRealtime()
                    if (lastObservedPositionMs < 0L || posMs != lastObservedPositionMs) {
                        lastObservedPositionMs = posMs
                        lastPositionAdvancedAtMs = nowElapsed
                        clearMidPlaybackBufferingOnMain()
                    } else if (readyNow && !isEnded && lastPositionAdvancedAtMs > 0L && (nowElapsed - lastPositionAdvancedAtMs) >= 1_200L) {
                        scheduleMidPlaybackBufferingOnMain()
                    }
                    internalAllowPause = false
                    webView?.userExplicitlyPaused = false
                }
           val effectivePlaying = when {
                    isActuallyPlaying -> true
                    webView?.userExplicitlyPaused == true || isEnded -> false
                    else -> current.isPlaying
                }
                val nowWallMs = SystemClock.elapsedRealtime()
                val hasFreshAuthoritativeDvr = current.isLive &&
                    lastAuthoritativeLiveDvrAtMs > 0L &&
                    (nowWallMs - lastAuthoritativeLiveDvrAtMs) < 2_500L
                val effectiveDvr: Boolean
                val atLiveEdge: Boolean
                if (hasFreshAuthoritativeDvr) {
                    effectiveDvr = current.isDvrEnabled
                    atLiveEdge = current.isAtLiveEdge
                } else {
                    val (liveEdge, liveDvrStart, liveAtEdgeRaw) = if (current.isLive) {
                        resolveLiveHeadMetrics(
                            positionSec = positionSec,
                            reportedDurationSec = durationSec,
                            isDvrEnabled = current.isDvrEnabled
                        )
                    } else {
                        Triple(currentProgress.liveEdgeSeconds, 0.0, true)
                    }
                    val effectiveDurMs = if (current.isLive) {
                        if (liveEdge > 0.0) (liveEdge * 1000.0).toLong() else posMs
                    } else {
                        durMs
                    }
                                       val bufferedMs = if (current.isLive) {
                        effectiveDurMs
                    } else if (effectiveDurMs > 0L && lastRealBufferedFraction >= 0.0) {
                        (effectiveDurMs * lastRealBufferedFraction).toLong()
                            .coerceIn(posMs, effectiveDurMs)
                    } else {
                        posMs
                    }
 _progressState.value = PlaybackProgressState(
                        positionMs = posMs,
                        durationMs = effectiveDurMs,
                        bufferedMs = bufferedMs,
                        liveEdgeSeconds = liveEdge,
                        liveDvrStartSeconds = liveDvrStart
                    )
                    effectiveDvr = current.isLive && (
                        current.isDvrEnabled ||
                            (liveEdge > 45.0 && (liveEdge - liveDvrStart) > 45.0)
                    )
                    atLiveEdge = !current.isLive || !effectiveDvr || liveAtEdgeRaw
                }
                val stateChanged = current.isPlaying != effectivePlaying
                val nextState = current.copy(
                    isPlaying = effectivePlaying,
                    isBuffering = if (isActuallyPlaying) false else current.isBuffering,
                    isVideoReadyForDisplay = readyNow,
                    hasFatalPlaybackError = if (readyNow) false else current.hasFatalPlaybackError,
                    isDvrEnabled = effectiveDvr,
                    isAtLiveEdge = atLiveEdge,
                    showReconnectLivePill = if (isActuallyPlaying) false else current.showReconnectLivePill
                )
                if (nextState != current) {
                    _state.value = nextState
                }
                if (stateChanged && !isTransitioningFullscreen) {
                    val streamTitle = current.stream?.let { "${it.title} • ${it.author}" }
                        ?: "Bravo Video Player"
                    webView?.androidMediaBridge?.onMediaStateChanged(effectivePlaying, streamTitle)
                    syncForegroundService(isPlaying = effectivePlaying, overrideTitle = streamTitle)
                }
                if (isActuallyPlaying) {
                    applyPendingKioskResumeSeekIfNeeded()
                    flushWatchProgress(force = false)
                }
            }
        }

        @JavascriptInterface
        fun onAvailableQualitiesChanged(levelsCsv: String) {
            mainHandler.post {
                val parsed = levelsCsv
                    .split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotBlank() && it != "auto" && it != "default" }
                    .distinct()
                if (parsed.isEmpty()) return@post
                val current = _state.value
                val updatedBadge = when {
                    current.isAudioOnlyMode -> "Audio"
                    current.selectedQuality == YouTubeQualityOption.MAX_AVAILABLE -> {
                        val highest = YouTubeQualityOption.resolveHighestReportedOption(parsed)
                        if (highest != null) "Max (${highest.shortBadge})" else "Max"
                    }
                    current.selectedQuality == YouTubeQualityOption.AUTO -> {
                        if (current.resolvedQualityBadge.startsWith("Auto")) {
                            current.resolvedQualityBadge
                        } else {
                            "Auto"
                        }
                    }
                    else -> current.selectedQuality.shortBadge
                }
                _state.value = current.copy(
                    availableYtQualityLevels = parsed,
                    resolvedQualityBadge = updatedBadge
                )
            }
        }

        @JavascriptInterface
        fun onQualityChanged(qualityLabel: String) {
            mainHandler.post {
                val current = _state.value
                val normalized = qualityLabel.trim()
                if (isDataSaverStepDownActive) {
                    // Never overwrite the user's foreground quality badge (e.g. Auto / 720p) with 144p during data saver
                    return@post
                }
                if (!current.isAudioOnlyMode && normalized.isNotBlank()) {
                    val isGenericAuto = normalized.equals("Auto", ignoreCase = true) ||
                        normalized.equals("default", ignoreCase = true) ||
                        normalized.equals("unknown", ignoreCase = true)
                    val badge = when (current.selectedQuality) {
                        YouTubeQualityOption.AUTO -> {
                            if (isGenericAuto) "Auto" else "Auto ($normalized)"
                        }
                        YouTubeQualityOption.MAX_AVAILABLE -> {
                            val highest = YouTubeQualityOption.resolveHighestReportedOption(current.availableYtQualityLevels)
                            val activeLabel = highest?.shortBadge ?: if (!isGenericAuto) normalized else ""
                            if (activeLabel.isNotBlank()) "Max ($activeLabel)" else "Max"
                        }
                        else -> current.selectedQuality.shortBadge
                    }
                    _state.value = current.copy(resolvedQualityBadge = badge)
                }
            }
        }

        @JavascriptInterface
        fun onCaptionStateChanged(
            enabled: Boolean,
            tracksJson: String,
            activeLanguageCode: String?
        ) {
            mainHandler.post {
                val parsedTracks = buildList {
                    runCatching {
                        val arr = JSONArray(tracksJson.ifBlank { "[]" })
                        val seenKeys = HashSet<String>()
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val code = obj.optString("languageCode").trim()
                            if (code.isEmpty()) continue
                            val vssId = obj.optString("vssId").trim()
                            val kind = obj.optString("kind").trim()
                            val dedupeKey = if (vssId.isNotEmpty()) vssId else "$code:$kind"
                            if (!seenKeys.add(dedupeKey)) continue
                            val langName = obj.optString("languageName").trim().ifEmpty { code }
                            val dispName = obj.optString("displayName").trim().ifEmpty { langName }
                            val isDef = obj.optBoolean("isDefault", false)
                            add(
                                YouTubeCaptionTrack(
                                    languageCode = code,
                                    languageName = langName,
                                    displayName = dispName,
                                    kind = kind,
                                    vssId = vssId,
                                    isDefault = isDef
                                )
                            )
                        }
                    }
                }
                val current = _state.value
                val mergedTracks = if (parsedTracks.isNotEmpty()) {
                    parsedTracks
                } else {
                    current.availableCaptionTracks
                }
                val resolvedActiveCode = if (enabled) {
                    activeLanguageCode
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
                        ?: current.activeCaptionLanguageCode
                        ?: mergedTracks.firstOrNull { it.isDefault }?.languageCode
                        ?: mergedTracks.firstOrNull()?.languageCode
                } else {
                    null
                }
                _state.value = current.copy(
                    captionsEnabled = enabled,
                    availableCaptionTracks = mergedTracks,
                    activeCaptionLanguageCode = resolvedActiveCode
                )
            }
        }

        @JavascriptInterface
        fun onAudioTracksUpdated(reportedVideoId: String, tracksJson: String) {
            mainHandler.post {
                val current = _state.value
                val cleanVid = reportedVideoId.trim()
                if (cleanVid.length == 11 &&
                    !current.videoId.isNullOrBlank() &&
                    cleanVid != current.videoId
                ) {
                    return@post
                }
                val parsedTracks = buildList {
                    runCatching {
                        val arr = JSONArray(tracksJson.ifBlank { "[]" })
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val idx = obj.optInt("index", i)
                            val name = obj.optString("name").trim()
                            val id = obj.optString("id").trim()
                            val isActive = obj.optBoolean("isActive", false)
                            if (idx >= 0 && (name.isNotEmpty() || id.isNotEmpty())) {
                                add(
                                    YouTubeAudioTrack(
                                        index = idx,
                                        name = name.ifEmpty { id },
                                        id = id,
                                        isActive = isActive
                                    )
                                )
                            }
                        }
                    }
                }
                // Never overwrite an already-detected multi-track list for the active video with an empty report
                // (video switches clear availableAudioTracks directly in beginExtractionForVideo / playExtractedStream)
                if (parsedTracks.isEmpty() && current.availableAudioTracks.size > 1) {
                    return@post
                }
                if (parsedTracks != current.availableAudioTracks) {
                    _state.value = current.copy(availableAudioTracks = parsedTracks)
                }
            }
        }

        @JavascriptInterface
        fun onPlayerError(errorCode: Int) {
            mainHandler.post {
                clearMidPlaybackBufferingOnMain()
                // Silent Fallback: on IFrame Error 101, 150, 152, 153, or 5, keep isVideoReadyForDisplay = false
                // and silently switch to the isolated m.youtube.com fallback player
                val videoId = _state.value.videoId ?: currentLoadedVideoId
                if (videoId.isBlank()) return@post
                if (errorCode == 101 || errorCode == 150 || errorCode == 152 || errorCode == 153 || errorCode == 5 || !isDirectWatchFallbackActive) {
                    activateDirectWatchFallback(videoId)
                } else if (_state.value.isLive) {
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        showReconnectLivePill = true
                    )
                }
            }
        }
    }

    private fun commitFirstFrameRenderedOnMain(requestId: Long) {
        if (requestId != currentPlaybackRequestId) return
        mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
        cancelFirstFrameSafetyTimeout()
        clearMidPlaybackBufferingOnMain()
        internalAllowPause = false
        val current = _state.value
        if (current.stream == null) return
        val wasAlreadyReady = current.isVideoReadyForDisplay
        if (!wasAlreadyReady || !current.isPlaying || current.isBuffering || current.hasFatalPlaybackError) {
            _state.value = current.copy(
                isExtracting = false,
                isPlayerReady = true,
                isBuffering = false,
                isPlaying = true,
                isVideoReadyForDisplay = true,
                hasFatalPlaybackError = false
            )
        }
        enforceExpandedWebViewVisibleAndOpaque()
        // Apply deferred 144p (Data Saver) step-down ONLY after hardware decoder rendered frame 1
        if (pendingInitialDataSaverRequestId == currentPlaybackRequestId &&
            pendingInitialDataSaverRequestId > 0L
        ) {
            pendingInitialDataSaverRequestId = -1L
            if (shouldActivateBackgroundDataSaver(_state.value)) {
                applySilentDataSaverStepDownInWebView()
            }
        }
        val streamTitle = current.stream.let { "${it.title} • ${it.author}" }
        playerWebView?.apply {
            isPlayerSessionActive = true
            userExplicitlyPaused = false
            updateMediaPlayingState(true)
            androidMediaBridge.onMediaStateChanged(true, streamTitle)
        }
        syncForegroundService(isPlaying = true, overrideTitle = streamTitle)
    }

    private fun dispatchIframeLoadVideoById(
        videoId: String,
        requestId: Long,
        targetYtLevel: String,
        startSeconds: Int,
        maxAudioEnabled: Boolean,
        audioFadeEnabled: Boolean,
        isLiveMode: Boolean
    ) {
        val webView = playerWebView ?: return
        val safeVidJs = JSONObject.quote(videoId)
        val quotedYtQuality = JSONObject.quote(targetYtLevel)
        internalAllowPause = true
        mainHandler.postDelayed(
            {
                if (currentPlaybackRequestId == requestId) {
                    internalAllowPause = false
                }
            },
            600L
        )
        webView.evaluateJavascript(
            """
            (function() {
                window.__vidtubeShortsSlotAPreloadActive = false;
                window.__bravoUserMuted = false;
                window.__bravoUserPaused = false;
                if (typeof window.bravoSetMuted === 'function') {
                    window.bravoSetMuted(false);
                }
                window.__vidtubeMaxAudioEnabled = $maxAudioEnabled;
                window.__vidtubeAudioFadeEnabled = $audioFadeEnabled;
                window.__vidtubeIsLive = $isLiveMode;
                window.__vidtubeRequestedIsLive = $isLiveMode;
                window.__vidtubeIsAtLiveEdge = true;
                if (typeof window.bravoSetMaxAudioEnabled === 'function') {
                    window.bravoSetMaxAudioEnabled($maxAudioEnabled);
                }
                if (typeof window.bravoSetAudioFadeEnabled === 'function') {
                    window.bravoSetAudioFadeEnabled($audioFadeEnabled);
                }
                if (window.bravoLoadVideo) {
                    window.bravoLoadVideo($safeVidJs, $requestId, $quotedYtQuality, $startSeconds);
                } else if (window.bravoLoadVideoById) {
                    window.bravoLoadVideoById($safeVidJs, $quotedYtQuality, $requestId, $startSeconds);
                }
            })();
            """.trimIndent(),
            null
        )
    }

    private fun handleActiveVideoChangedOnMain(
        rawVideoId: String,
        rawTitle: String,
        rawAuthor: String
    ) {
        val cleanVideoId = rawVideoId.trim()
        if (cleanVideoId.isEmpty()) return

        val current = _state.value
        val existingStream = current.stream
        val isNewVideo = current.videoId != null && current.videoId != cleanVideoId
        val matchedCandidate = upNextCandidates.firstOrNull { it.videoId == cleanVideoId }

        val resolvedTitle = rawTitle.trim().takeIf { it.isNotBlank() }
            ?: matchedCandidate?.title?.takeIf { it.isNotBlank() }
            ?: (if (!isNewVideo) existingStream?.title else null)
            ?: "YouTube Video"
        val resolvedAuthor = rawAuthor.trim().takeIf { it.isNotBlank() }
            ?: matchedCandidate?.channelName?.takeIf { it.isNotBlank() }
            ?: (if (!isNewVideo) existingStream?.author else null)
            ?: "YouTube"
        val resolvedThumbnail = matchedCandidate?.thumbnailUrl?.takeIf { it.isNotBlank() }
            ?: (if (!isNewVideo) existingStream?.thumbnailUrl?.takeIf { it.isNotBlank() } else null)
            ?: "https://i.ytimg.com/vi/$cleanVideoId/hqdefault.jpg"

        val metadataChanged = isNewVideo ||
            existingStream == null ||
            existingStream.videoId != cleanVideoId ||
            (rawTitle.isNotBlank() && existingStream.title != resolvedTitle) ||
            (rawAuthor.isNotBlank() && existingStream.author != resolvedAuthor)

        if (!metadataChanged) return

        currentLoadedVideoId = cleanVideoId
        val updatedStream = (existingStream ?: ExtractedYouTubeStream(
            videoId = cleanVideoId,
            title = resolvedTitle,
            author = resolvedAuthor,
            thumbnailUrl = resolvedThumbnail,
            isLive = current.isLive
        )).copy(
            videoId = cleanVideoId,
            title = resolvedTitle,
            author = resolvedAuthor,
            thumbnailUrl = resolvedThumbnail
        )

        _state.value = current.copy(
            videoId = cleanVideoId,
            stream = updatedStream,
            hasFatalPlaybackError = false
        )

        val resolvedFeedItem = matchedCandidate?.copy(
            title = resolvedTitle,
            channelName = resolvedAuthor,
            thumbnailUrl = resolvedThumbnail
        ) ?: VideoFeedItem(
            videoId = cleanVideoId,
            title = resolvedTitle,
            channelName = resolvedAuthor,
            channelAvatarUrl = "",
            thumbnailUrl = resolvedThumbnail,
            durationText = if (current.isLive) "LIVE" else "",
            viewCountText = "",
            publishedTimeText = "",
            isLive = current.isLive
        )

        runCatching {
            onActiveVideoChangedListener?.invoke(resolvedFeedItem, isNewVideo)
        }

        val fullTitle = "$resolvedTitle • $resolvedAuthor"
        playerWebView?.androidMediaBridge?.onMediaStateChanged(_state.value.isPlaying, fullTitle)
        syncForegroundService(isPlaying = _state.value.isPlaying, overrideTitle = resolvedTitle)
    }

    private fun tryAutoPlayNextCandidateOnMain(): Boolean {
        val current = _state.value
        if (current.isLive ||
            !MainActivity.autoplayNextEnabledState.value ||
            SleepTimerManager.isAutoplaySuppressed()
        ) {
            return false
        }
        val currentVid = current.videoId ?: currentLoadedVideoId
        val nextItem = upNextCandidates.firstOrNull {
            it.videoId.isNotBlank() && it.videoId != currentVid
        } ?: return false
        val ctx = appContext ?: return false
        val tabId = current.activeTabId ?: return false
        val nextStream = YouTubeStreamExtractor.buildFromFeedItem(nextItem)

        playExtractedStream(
            context = ctx,
            tabId = tabId,
            stream = nextStream,
            coolEcoMode = lastCoolEcoMode,
            overrideQuality = if (current.isAudioOnlyMode) YouTubeQualityOption.AUDIO_ONLY else YouTubeQualityOption.Q_360P
        )
        commitPendingWebViewLoad(
            context = ctx,
            requestId = currentPlaybackRequestId,
            coolEcoMode = lastCoolEcoMode
        )
        runCatching {
            onActiveVideoChangedListener?.invoke(nextItem, true)
        }
        syncForegroundService(isPlaying = true, overrideTitle = nextItem.title)
        return true
    }

    /**
     * Silently switches to `https://m.youtube.com/watch?v=<videoId>` behind the opaque Bravo
     * spinning wheel curtain (`isVideoReadyForDisplay = false`) whenever IFrame embedding is disabled.
     */
    private fun activateDirectWatchFallback(videoId: String) {
        val webView = playerWebView ?: return
        clearMidPlaybackBufferingOnMain()
        cancelFirstFrameSafetyTimeout()
        cancelPendingWarmStartLoad()
        internalAllowPause = false
        webView.isPlayerSessionActive = true
        webView.userExplicitlyPaused = false
        webView.ensureAwakeAndVisible()
        isIframeShellLoaded = false
        isIframeShellWarming = false
        isDirectWatchFallbackActive = true
        currentLoadedVideoId = videoId
        _state.value = _state.value.copy(
            isExtracting = false,
            isBuffering = true,
            isVideoReadyForDisplay = false,
            hasFatalPlaybackError = false,
            isDirectWatchFallbackMode = true
        )
        scheduleFatalPlaybackTimeout()
                webView.loadUrl(
            "https://m.youtube.com/watch?v=$videoId&has_verified=1&bpctr=9999999999",
            mapOf("Referer" to "https://www.youtube.com/")
        )
    }

    fun retryCurrentVideo(context: Context, coolEcoMode: Boolean) {
        val current = _state.value
        val stream = current.stream ?: return
        val tabId = current.activeTabId ?: return
        currentLoadedVideoId = ""
        isIframeShellLoaded = false
        isIframeShellWarming = false
        cancelPendingWarmStartLoad()
        cancelFirstFrameSafetyTimeout()
        isDirectWatchFallbackActive = false
        playExtractedStream(
            context = context,
            tabId = tabId,
            stream = stream,
            coolEcoMode = coolEcoMode,
            overrideQuality = if (current.isAudioOnlyMode) YouTubeQualityOption.AUDIO_ONLY else current.selectedQuality
        )
    }

    fun reconnectLiveStream(context: Context, coolEcoMode: Boolean) {
        val current = _state.value
        val stream = current.stream ?: return
        val tabId = current.activeTabId ?: return
        _state.value = current.copy(
            showReconnectLivePill = false,
            isLiveStreamEnded = false,
            isVideoEnded = false,
            videoAspectRatio = 16f / 9f,
            isPortraitVideo = false,
            hasFatalPlaybackError = false,
            isBuffering = true
        )
        currentLoadedVideoId = ""
        isIframeShellLoaded = false
        isIframeShellWarming = false
        cancelPendingWarmStartLoad()
        cancelFirstFrameSafetyTimeout()
        isDirectWatchFallbackActive = false
        playExtractedStream(
            context = context,
            tabId = tabId,
            stream = stream,
            coolEcoMode = coolEcoMode,
            overrideQuality = if (current.isAudioOnlyMode) YouTubeQualityOption.AUDIO_ONLY else current.selectedQuality
        )
    }

    fun seekToLiveEdge() {
        val current = _state.value
        val currentProgress = _progressState.value
        val nowWallMs = SystemClock.elapsedRealtime()
        liveSeekToEdgeGraceUntilMs = nowWallMs + 2_500L
        liveDvrSeekPendingUntilMs = 0L
        val projectedSec = if (liveStreamAnchored) {
            liveHeadAtAnchorSec + ((nowWallMs - liveAnchorWallClockMs).coerceAtLeast(0L) / 1000.0)
        } else {
            currentProgress.liveEdgeSeconds
        }
        val edgeSec = kotlin.math.max(projectedSec, currentProgress.liveEdgeSeconds)
        val dvrStartSec = (edgeSec - MAX_LIVE_DVR_WINDOW_SEC).coerceAtLeast(0.0)
        val edgeMs = (edgeSec * 1000.0).toLong().coerceAtLeast(currentProgress.positionMs)
        if (edgeSec > 0.0) {
            liveHeadAtAnchorSec = edgeSec
            liveAnchorWallClockMs = nowWallMs
            liveStreamAnchored = true
        }
        _progressState.value = currentProgress.copy(
            positionMs = edgeMs,
            durationMs = edgeMs,
            bufferedMs = edgeMs,
            liveEdgeSeconds = edgeSec,
            liveDvrStartSeconds = dvrStartSec
        )
        _state.value = current.copy(
            isAtLiveEdge = true,
            playbackSpeed = 1.0f,
            isPlaying = true
        )
        val reqId = currentPlaybackRequestId
        playerWebView?.apply {
            isPlayerSessionActive = true
            userExplicitlyPaused = false
            ensureAwakeAndVisible()
            evaluateJavascript(
                """
                (function() {
                    window.__bravoUserPaused = false;
                    window.__vidtubeUserPaused = false;
                    window.__vidtubeIsAtLiveEdge = true;
                    var dispatchedToIframe = false;
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeLiveSeekCommand: true,
                            toLiveEdge: true,
                            requestId: $reqId
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                                dispatchedToIframe = true;
                            }
                        }
                    } catch (_) {}
                    if (!dispatchedToIframe) {
                        if (typeof window.__vidtubeExecuteLiveSeek === 'function') {
                            window.__vidtubeExecuteLiveSeek({ toLiveEdge: true, requestId: $reqId });
                        } else if (typeof window.bravoSeekToLiveEdge === 'function') {
                            window.bravoSeekToLiveEdge();
                        } else if (window.bravoPlayer && typeof window.bravoPlayer.getDuration === 'function') {
                            var d = window.bravoPlayer.getDuration() || 0;
                            if (d > 0) window.bravoPlayer.seekTo(d, true);
                            window.bravoPlayer.playVideo();
                        }
                    }
                    if (window.enforceBravoUnmute) window.enforceBravoUnmute();
                })();
                """.trimIndent(),
                null
            )
        }
        syncForegroundService(isPlaying = true)
    }

    /**
     * Seeks a DVR-enabled live stream to an exact fraction `[0f..1f]` of YouTube's authoritative
     * `[seekableStart, seekableEnd]` window directly inside `#movie_player`, avoiding outer-wrapper
     * coordinate mismatches on 24/7 streams.
     */
    fun seekLiveByFraction(fraction: Float) {
        val clampedFraction = fraction.coerceIn(0f, 1f)
        if (clampedFraction >= 0.98f) {
            seekToLiveEdge()
            return
        }
        val current = _state.value
        val currentProgress = _progressState.value
        val nowWallMs = SystemClock.elapsedRealtime()
        liveSeekToEdgeGraceUntilMs = 0L
        liveDvrSeekPendingUntilMs = nowWallMs + 2_200L

        val dvrStartSec = currentProgress.liveDvrStartSeconds.coerceAtLeast(0.0)
        val liveEdgeSec = currentProgress.liveEdgeSeconds.coerceAtLeast(dvrStartSec + 1.0)
        val targetSec = dvrStartSec + clampedFraction.toDouble() * (liveEdgeSec - dvrStartSec)
        val targetMs = (targetSec * 1000.0).toLong().coerceAtLeast(0L)
        _progressState.value = currentProgress.copy(positionMs = targetMs)
        _state.value = current.copy(isAtLiveEdge = false)

        val reqId = currentPlaybackRequestId
        playerWebView?.evaluateJavascript(
            """
            (function() {
                window.__vidtubeIsAtLiveEdge = false;
                var dispatchedToIframe = false;
                try {
                    var frames = document.querySelectorAll('iframe');
                    var msg = JSON.stringify({
                        __vidtubeLiveSeekCommand: true,
                        toLiveEdge: false,
                        fraction: $clampedFraction,
                        targetSeconds: $targetSec,
                        requestId: $reqId
                    });
                    for (var i = 0; i < frames.length; i++) {
                        if (frames[i] && frames[i].contentWindow) {
                            frames[i].contentWindow.postMessage(msg, '*');
                            dispatchedToIframe = true;
                        }
                    }
                } catch (_) {}
                if (!dispatchedToIframe) {
                    if (typeof window.__vidtubeExecuteLiveSeek === 'function') {
                        window.__vidtubeExecuteLiveSeek({
                            toLiveEdge: false,
                            fraction: $clampedFraction,
                            targetSeconds: $targetSec,
                            requestId: $reqId
                        });
                    } else if (typeof window.bravoSeekTo === 'function') {
                        window.bravoSeekTo($targetSec);
                    }
                }
            })();
            """.trimIndent(),
            null
        )
    }

    fun requestInTreeMenu(menu: InTreePlayerMenu) {
        _state.value = _state.value.copy(
            requestedInTreeMenu = menu,
            isInTreeMenuOpen = menu != InTreePlayerMenu.NONE
        )
    }

    fun setInTreeMenuOpen(isOpen: Boolean) {
        if (_state.value.isInTreeMenuOpen != isOpen) {
            _state.value = _state.value.copy(isInTreeMenuOpen = isOpen)
        }
    }

    fun isActivelyPlaying(): Boolean {
        val s = _state.value
        return s.stream != null && (s.isPlaying || playerWebView?.isMediaPlaying == true)
    }

    fun isUserExplicitlyPaused(): Boolean {
        return playerWebView?.userExplicitlyPaused == true
    }

    fun isExitingFromPipQualityLocked(): Boolean = exitingFromPip || isCurrentlyInPipMode

    fun isScreenLocked(): Boolean = isScreenLockedState

    fun isScreenLockQualityLocked(): Boolean = isScreenLockQualityLocked || isScreenLockedState

    fun isInPipExitResumeGuard(): Boolean = System.currentTimeMillis() < pipExitResumeGuardUntilMs

    private fun isDeviceScreenOffOrLocked(context: Context? = appContext): Boolean {
        val ctx = context ?: return false
        val powerManager = runCatching {
            ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
        }.getOrNull()
        val keyguardManager = runCatching {
            ctx.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        }.getOrNull()
        val screenOff = powerManager?.isInteractive == false
        val keyguardLocked = keyguardManager?.isKeyguardLocked == true
        return screenOff || keyguardLocked
    }

    private fun syncQualityLockToWebView() {
        syncPipExitQualityLockToWebView(locked = exitingFromPip || isScreenLockQualityLocked)
    }

    /**
     * Called when the device screen is turned off or locked (`ACTION_SCREEN_OFF` / `onStop`
     * while `!PowerManager.isInteractive || KeyguardManager.isKeyguardLocked`).
     * Never steps down to 144p Data Saver and locks quality across lock and unlock so audio
     * playback continues smoothly without stalling.
     */
    fun onScreenLocked() {
        isScreenLockedState = true
        isScreenLockQualityLocked = true
        isTrueBackgroundForDataSaver = false
        cancelPendingForegroundQualityRestore()
        cancelPendingResumeSurfaceResize()
        pendingInitialDataSaverRequestId = -1L
        syncQualityLockToWebView()
    }

    /**
     * Called when the device is unlocked (`ACTION_USER_PRESENT` / `onResume` while interactive
     * and unlocked). Never triggers a quality restore or `setPlaybackQuality` call so playback
     * remains uninterrupted.
     */
    fun onScreenUnlocked() {
        isScreenLockedState = false
        isTrueBackgroundForDataSaver = false
        cancelPendingForegroundQualityRestore()
        pendingInitialDataSaverRequestId = -1L
    }

    fun setInPipMode(inPip: Boolean) {
        isCurrentlyInPipMode = inPip
        if (inPip) {
            exitingFromPip = false
            isScreenLockQualityLocked = false
            isScreenLockedState = false
            isTrueBackgroundForDataSaver = false
            cancelPendingForegroundQualityRestore()
            pendingInitialDataSaverRequestId = -1L
            syncQualityLockToWebView()
        }
    }

    private fun syncPipExitQualityLockToWebView(locked: Boolean) {
        playerWebView?.evaluateJavascript(
            """
            (function() {
                try {
                    window.__vidtubePipExitQualityLocked = $locked;
                    var frames = document.querySelectorAll('iframe');
                    var msg = JSON.stringify({ __vidtubeSetPipExitQualityLock: $locked });
                    for (var i = 0; i < frames.length; i++) {
                        if (frames[i] && frames[i].contentWindow) {
                            frames[i].contentWindow.postMessage(msg, '*');
                        }
                    }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Called when transitioning out of Picture-in-Picture mode (`true -> false`), including
     * when exiting PiP directly into background playback.
     * - Locks current video quality (`exitingFromPip = true`) in both Kotlin and JS (wrapper + iframe)
     *   so Background Data Saver (`144p`) NEVER triggers on PiP exit and playback never pauses.
     * - Never pauses, never calls `webView.onPause()` / `onResume()`, never reloads, never seeks,
     *   and never alters playback quality.
     */
    fun onPipExited(wasPlayingBeforeExit: Boolean) {
        val nowMs = System.currentTimeMillis()
        val alreadyLockedRecently = exitingFromPip && (nowMs - lastPipExitedAtMs) < 500L
        isCurrentlyInPipMode = false
        exitingFromPip = true
        lastPipExitedAtMs = nowMs
        isTrueBackgroundForDataSaver = false
        cancelPendingForegroundQualityRestore()
        cancelPendingResumeSurfaceResize()
        pendingInitialDataSaverRequestId = -1L
        syncQualityLockToWebView()

        val webView = playerWebView ?: return
        if (_state.value.stream == null) return
        if (!wasPlayingBeforeExit || webView.userExplicitlyPaused) return

        internalAllowPause = false
        val guardUntil = nowMs + 3_000L
        pipExitResumeGuardUntilMs = guardUntil
        if (qualitySwitchResumeGuardUntilMs < guardUntil) {
            qualitySwitchResumeGuardUntilMs = guardUntil
        }
        webView.isPlayerSessionActive = true
        webView.userExplicitlyPaused = false
        if (!alreadyLockedRecently) {
            ensurePipExitPlaybackContinuity("[150, 450, 900]")
        }
    }

    /**
     * Pure-JS bounded auto-resume safeguard for PiP exit / PiP dismiss when Android's window-resize
     * or visibility transition tries to pause `<video>`. Never calls `webView.onPause()` /
     * `webView.onResume()`, never reloads, never seeks, and never touches playback quality.
     */
    fun ensurePipExitPlaybackContinuity(delaysJsArray: String = "[150, 450, 900]") {
        val webView = playerWebView ?: return
        if (_state.value.stream == null || webView.userExplicitlyPaused) return
        internalAllowPause = false
        webView.isPlayerSessionActive = true
        webView.evaluateJavascript(
            """
            (function() {
                if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                if (typeof window.bravoTriggerBoundedResume === 'function') {
                    window.bravoTriggerBoundedResume($delaysJsArray);
                } else {
                    try {
                        var p = window.bravoPlayer || document.getElementById('movie_player');
                        var st = (p && typeof p.getPlayerState === 'function') ? p.getPlayerState() : -1;
                        var v = document.querySelector('video');
                        if (st !== 1 && p && typeof p.playVideo === 'function') {
                            p.playVideo();
                        }
                        if (v && v.paused && !v.ended) {
                            var pr = v.play();
                            if (pr && pr.catch) pr.catch(function(){});
                        }
                    } catch (_) {}
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Synchronously updates [state] with an incremented [NativePlayerUiState.playbackRequestId]
     * and `isVideoReadyForDisplay = false` so the opaque `#0A0C10` spinner curtain snaps to `alpha = 1f`
     * in 0ms on the very first UI frame BEFORE [commitPendingWebViewLoad] touches the WebView.
     */
    fun flushWatchProgress(force: Boolean = false) {
        val current = _state.value
        val videoId = current.videoId ?: currentLoadedVideoId
        if (videoId.isBlank() || current.isLive || activeSessionIsMusic) return
        val progress = _progressState.value
        val durationSec = (progress.durationMs / 1000L).toInt()
        if (durationSec < 90) return
        val positionSec = (progress.positionMs / 1000L).toInt()
        val now = SystemClock.uptimeMillis()
        if (!force && lastSavedVideoId == videoId && (now - lastProgressSaveAtMs) < 5_000L) {
            return
        }
        lastProgressSaveAtMs = now
        lastSavedVideoId = videoId
        WatchProgressStore.saveProgress(
            videoId = videoId,
            positionSec = positionSec,
            durationSec = durationSec,
            isLive = false,
            isMusicSession = false
        )
    }

    private fun applyPendingKioskResumeSeekIfNeeded() {
        val targetSec = pendingKioskSeekSeconds
        if (!isDirectWatchFallbackActive || targetSec < 10) return
        val current = _state.value
        if (current.isLive || activeSessionIsMusic) {
            pendingKioskSeekSeconds = 0
            return
        }
        pendingKioskSeekSeconds = 0
        val currentSec = (_progressState.value.positionMs / 1000L).toInt()
        if (currentSec < targetSec - 3) {
            seekToMs(targetSec * 1000L)
        }
    }

    fun playExtractedStream(
        context: Context,
        tabId: String,
        stream: ExtractedYouTubeStream,
        coolEcoMode: Boolean,
        overrideQuality: YouTubeQualityOption? = null,
        startSeconds: Int = 0,
        isMusicSession: Boolean = false
    ) {
        ensurePrefsLoaded(context)
        SleepTimerManager.initialize(context)
        ensureSleepTimerHooksBound()
        SleepTimerManager.onUserManualPlaybackResumed()
        lastCoolEcoMode = coolEcoMode
        val webView = getOrCreatePlayerWebView(context).apply {
            isPlayerSessionActive = true
            userExplicitlyPaused = false
            ensureAwakeAndVisible()
        }
        val isSameVideo = currentLoadedVideoId == stream.videoId &&
            (isIframeShellLoaded || isDirectWatchFallbackActive) &&
            _state.value.isVideoReadyForDisplay &&
            !_state.value.hasFatalPlaybackError

        // Every new video starts fresh at 360p by default unless explicitly launched with an override
        // (e.g. Audio-Only mode or retrying the same stream); manual quality changes apply to the current video only.
        val desiredQuality = when {
            overrideQuality != null -> overrideQuality
            isSameVideo -> _state.value.selectedQuality
            else -> YouTubeQualityOption.Q_360P
        }
        val isAudioOnly = desiredQuality == YouTubeQualityOption.AUDIO_ONLY
        if (!isAudioOnly) {
            lastNonAudioQuality = desiredQuality
        }
        val isLiveStream = stream.isLive

        val qualityBadge = when {
            isAudioOnly -> "Audio"
            desiredQuality == YouTubeQualityOption.MAX_AVAILABLE -> {
                val highest = if (isSameVideo) {
                    YouTubeQualityOption.resolveHighestReportedOption(_state.value.availableYtQualityLevels)
                } else {
                    null
                }
                if (highest != null) "Max (${highest.shortBadge})" else "Max"
            }
            else -> desiredQuality.shortBadge
        }

        val userMutedForVideo = if (isSameVideo) _state.value.isMuted else false

        if (isSameVideo) {
            activeSessionIsMusic = isMusicSession
            val nextSameState = _state.value.copy(
                activeTabId = tabId,
                videoId = stream.videoId,
                isExtracting = false,
                stream = stream,
                selectedQuality = desiredQuality,
                resolvedQualityBadge = qualityBadge,
                isAudioOnlyMode = isAudioOnly,
                isMusicSessionActive = isMusicSession,
                isMuted = userMutedForVideo,
                hasFatalPlaybackError = false,
                isLive = isLiveStream || _state.value.isLive,
                isInTreeMenuOpen = false
            )
            _state.value = nextSameState
            val allowQualityUpdate = overrideQuality != null ||
                (!isExitingFromPipQualityLocked() && !isScreenLockQualityLocked())
            if (overrideQuality != null) {
                exitingFromPip = false
                pipExitResumeGuardUntilMs = 0L
                isScreenLockQualityLocked = false
                isScreenLockedState = false
                syncQualityLockToWebView()
            }
            val activateDataSaverNow = allowQualityUpdate && shouldActivateBackgroundDataSaver(nextSameState)
            val targetYtLevel = if (activateDataSaverNow) {
                if (!isDataSaverStepDownActive) {
                    savedForegroundOption = desiredQuality
                    savedForegroundMode = if (desiredQuality == YouTubeQualityOption.AUTO) "auto" else "manual"
                    savedForegroundQuality = mapOptionToYtQuality(desiredQuality)
                }
                isDataSaverStepDownActive = true
                pendingInitialDataSaverRequestId = -1L
                if (!nextSameState.isBackgroundDataSaverActive) {
                    _state.value = nextSameState.copy(isBackgroundDataSaverActive = true)
                }
                "tiny"
            } else if (allowQualityUpdate) {
                isDataSaverStepDownActive = false
                savedForegroundMode = null
                savedForegroundQuality = null
                savedForegroundOption = null
                if (nextSameState.isBackgroundDataSaverActive) {
                    _state.value = nextSameState.copy(isBackgroundDataSaverActive = false)
                }
                mapOptionToYtQuality(desiredQuality)
            } else {
                mapOptionToYtQuality(desiredQuality)
            }
            val quotedYtQuality = JSONObject.quote(targetYtLevel)
            val captionsEnabled = _state.value.captionsEnabled
            val activeLangJs = _state.value.activeCaptionLanguageCode?.let { JSONObject.quote(it) } ?: "null"
            internalAllowPause = false
            webView.userExplicitlyPaused = false
            if (!exitingFromPip) {
                webView.ensureAwakeAndVisible()
            }
            enforceExpandedWebViewVisibleAndOpaque()
            webView.evaluateJavascript(
                """
                (function() {
                    window.__vidtubeUserPaused = false;
                    window.__bravoUserPaused = false;
                    window.__bravoInternalAllowPause = false;
                    if ($allowQualityUpdate && window.bravoSetQuality) {
                        window.bravoSetQuality($quotedYtQuality, true);
                    }
                    if (window.bravoSetMuted) {
                        window.bravoSetMuted($userMutedForVideo);
                    }
                    if (window.__vidtubeSetCaptions) {
                        window.__vidtubeSetCaptions($captionsEnabled, $activeLangJs);
                    } else if (window.bravoSetCaptions) {
                        window.bravoSetCaptions($captionsEnabled, $activeLangJs);
                    }
                })();
                """.trimIndent(),
                null
            )
            if (isAudioOnly) {
                triggerBoundedResumeCheck()
            }
            return
        }

        // Flush outgoing video's watch progress immediately BEFORE switching streams
                nativeBgAudioJob?.cancel()
        if (NativeBackgroundAudioPlayer.isActive || _state.value.isNativeBackgroundAudioActive) {
            NativeBackgroundAudioPlayer.stopAndRelease()
            _state.value = _state.value.copy(isNativeBackgroundAudioActive = false)
        }

        flushWatchProgress(force = true)
                nativeBgAudioJob?.cancel()
        if (NativeBackgroundAudioPlayer.isActive || _state.value.isNativeBackgroundAudioActive) {
            NativeBackgroundAudioPlayer.stopAndRelease()
            _state.value = _state.value.copy(isNativeBackgroundAudioActive = false)
        }
        endTemporarySpeedBoost()
        exitingFromPip = false
        pipExitResumeGuardUntilMs = 0L
        isScreenLockQualityLocked = false
        isScreenLockedState = isDeviceScreenOffOrLocked()
        syncQualityLockToWebView()
        activeSessionIsMusic = isMusicSession
        val foregroundNonMusicLaunch = !isTrueBackgroundForDataSaver && !isMusicSession
        if (foregroundNonMusicLaunch) {
            cancelPendingForegroundQualityRestore()
            isDataSaverStepDownActive = false
            savedForegroundMode = null
            savedForegroundQuality = null
            savedForegroundOption = null
        }
        val effectiveStartSec = if (!isLiveStream && !isMusicSession && startSeconds >= 10) {
            startSeconds
        } else {
            0
        }
        pendingStartSecondsForRequest = effectiveStartSec
        pendingKioskSeekSeconds = effectiveStartSec
        pendingInitialDataSaverRequestId = -1L
        lastProgressSaveAtMs = 0L
        lastSavedVideoId = ""

        // Cancel any lingering background-resume / quality-restore / warm-start timers on fresh foreground tap
        cancelPendingForegroundQualityRestore()
        cancelPendingResumeSurfaceResize()
        cancelFirstFrameSafetyTimeout()
        cancelPendingWarmStartLoad()

        // Synchronous 0ms state update BEFORE triggering any WebView command:
        // Increment monotonic playbackRequestId, set isVideoReadyForDisplay = false,
        // update videoId/stream, and reset captionsEnabled = false, positionMs = 0L, durationMs = 0L, hasFatalPlaybackError = false.
        wasPlayingBeforePendingSwitch = _state.value.isPlaying || webView.isMediaPlaying
        currentPlaybackRequestId += 1L
        val reqId = currentPlaybackRequestId
        internalAllowPause = true
        clearMidPlaybackBufferingOnMain()
        enforceExpandedWebViewVisibleAndOpaque()

        resetLiveAnchorState()
        _progressState.value = PlaybackProgressState()
        _state.value = _state.value.copy(
            activeTabId = tabId,
            videoId = stream.videoId,
            playbackRequestId = reqId,
            isExtracting = false,
            isPlayerReady = isIframeShellLoaded || isDirectWatchFallbackActive,
            stream = stream,
            selectedQuality = desiredQuality,
            resolvedQualityBadge = qualityBadge,
            availableYtQualityLevels = emptyList(),
            isAudioOnlyMode = isAudioOnly,
            isMusicSessionActive = isMusicSession,
            isBackgroundDataSaverActive = if (foregroundNonMusicLaunch) false else _state.value.isBackgroundDataSaverActive,
            isMuted = false,
            captionsEnabled = false,
            availableCaptionTracks = emptyList(),
            activeCaptionLanguageCode = null,
            availableAudioTracks = emptyList(),
            isPlaying = false,
            isBuffering = true,
            isVideoReadyForDisplay = false,
            hasFatalPlaybackError = false,
            isDirectWatchFallbackMode = false,
            isLive = isLiveStream,
            isDvrEnabled = false,
            isAtLiveEdge = true,
            isLiveStreamEnded = false,
            isVideoEnded = false,
            videoAspectRatio = 16f / 9f,
            isPortraitVideo = false,
            showReconnectLivePill = false,
            requestedInTreeMenu = InTreePlayerMenu.NONE,
            isInTreeMenuOpen = false
        )
        scheduleFatalPlaybackTimeout()

        // Zero artificial startup delay: commit the WebView load immediately on the main thread
        // (Compose paints the opaque #0A0C10 curtain synchronously from isVideoReadyForDisplay = false).
        commitPendingWebViewLoad(context.applicationContext, reqId, coolEcoMode)
                if (_state.value.nativeBackgroundAudioEnabled &&
            !isLiveStream &&
            (isTrueBackgroundForDataSaver || isAudioOnly)
        ) {
            tryActivateNativeBackgroundAudio(context.applicationContext)
        }

    }

    /**
     * Called by [BravoNativeYouTubePlayer] AFTER waiting one full UI frame (`withFrameNanos` + `awaitFrame`)
     * so the opaque `#0A0C10` spinner curtain is guaranteed to be painted on screen before the WebView
     * unloads or switches to the new video.
     */
    fun commitPendingWebViewLoad(
        context: Context,
        requestId: Long,
        coolEcoMode: Boolean
    ) {
        if (requestId != currentPlaybackRequestId || committedWebViewRequestId == requestId) {
            return
        }
        committedWebViewRequestId = requestId
        lastCoolEcoMode = coolEcoMode

        val current = _state.value
        val stream = current.stream ?: return
        val webView = getOrCreatePlayerWebView(context).apply {
            isPlayerSessionActive = true
            userExplicitlyPaused = false
            ensureAwakeAndVisible()
        }
        enforceExpandedWebViewVisibleAndOpaque()

        currentLoadedVideoId = stream.videoId
        val safeVidJs = JSONObject.quote(stream.videoId)
        cancelPendingForegroundQualityRestore()
        val activateDataSaverForLoad = shouldActivateBackgroundDataSaver(current)
        val targetYtLevel = if (activateDataSaverForLoad) {
            if (!isDataSaverStepDownActive) {
                savedForegroundOption = current.selectedQuality
                savedForegroundMode = if (current.selectedQuality == YouTubeQualityOption.AUTO) "auto" else "manual"
                savedForegroundQuality = mapOptionToYtQuality(current.selectedQuality)
            }
            isDataSaverStepDownActive = true
            // Start Music / true-background Data Saver loads directly at 144p ('tiny') from segment 0
            // so YouTube never starts at 360p and flushes/restarts segment 0 milliseconds after playback begins.
            pendingInitialDataSaverRequestId = -1L
            if (!current.isBackgroundDataSaverActive) {
                _state.value = _state.value.copy(isBackgroundDataSaverActive = true)
            }
            "tiny"
        } else {
            pendingInitialDataSaverRequestId = -1L
            isDataSaverStepDownActive = false
            savedForegroundMode = null
            savedForegroundQuality = null
            savedForegroundOption = null
            if (current.isBackgroundDataSaverActive) {
                _state.value = _state.value.copy(isBackgroundDataSaverActive = false)
            }
            mapOptionToYtQuality(current.selectedQuality)
        }
        val quotedYtQuality = JSONObject.quote(targetYtLevel)
        val captionsEnabled = current.captionsEnabled
        val maxAudioEnabled = current.maxAudioQualityEnabled
        val audioFadeEnabled = current.audioFadeEnabled
        val isLiveMode = current.isLive
        val startSec = if (!isLiveMode && !activeSessionIsMusic && pendingStartSecondsForRequest >= 10) {
            pendingStartSecondsForRequest
        } else {
            0
        }
        pendingStartSecondsForRequest = 0
        pendingDirectSwitchRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingDirectSwitchRunnable = null

        // 1. Instant IFrame Reuse: ALWAYS reuse the warm/healthy YouTube IFrame player via loadVideoById()
        if (isIframeShellLoaded && !isDirectWatchFallbackActive) {
            dispatchIframeLoadVideoById(
                videoId = stream.videoId,
                requestId = requestId,
                targetYtLevel = targetYtLevel,
                startSeconds = startSec,
                maxAudioEnabled = maxAudioEnabled,
                audioFadeEnabled = audioFadeEnabled,
                isLiveMode = isLiveMode
            )
            return
        }

        fun loadFreshWrapperNow() {
            if (currentPlaybackRequestId != requestId) return
            cancelPendingWarmStartLoad()
            val html = buildIframeWrapperHtml(
                initialVideoId = stream.videoId,
                initialRequestId = requestId,
                preferredQuality = targetYtLevel,
                initialPlaybackRate = current.playbackSpeed,
                initialCaptionsEnabled = captionsEnabled,
                initialMaxAudioEnabled = maxAudioEnabled,
                initialAudioFadeEnabled = audioFadeEnabled,
                initialIsLiveMode = isLiveMode,
                initialStartSeconds = startSec
            )
            internalAllowPause = false
            isIframeShellLoaded = false
            isIframeShellWarming = false
            isDirectWatchFallbackActive = false
            webView.loadDataWithBaseURL(
                "https://www.youtube.com",
                html,
                "text/html",
                "UTF-8",
                null
            )
        }

        // 2. If cold-start pre-warm is currently in flight, attach this video request to fire the instant onReady completes
        if (isIframeShellWarming && !isDirectWatchFallbackActive) {
            pendingWarmStartLoad = PendingWarmStartLoad(
                requestId = requestId,
                videoId = stream.videoId,
                targetYtLevel = targetYtLevel,
                startSeconds = startSec,
                captionsEnabled = captionsEnabled,
                maxAudioEnabled = maxAudioEnabled,
                audioFadeEnabled = audioFadeEnabled,
                isLiveMode = isLiveMode,
                playbackSpeed = current.playbackSpeed
            )
            val fallbackTask = Runnable {
                pendingWarmStartFallbackRunnable = null
                if (currentPlaybackRequestId == requestId && !isIframeShellLoaded) {
                    loadFreshWrapperNow()
                }
            }
            pendingWarmStartFallbackRunnable = fallbackTask
            mainHandler.postDelayed(fallbackTask, WARM_SHELL_READY_FALLBACK_MS)
            return
        }

        // 3. Cold boot or recovery from m.youtube.com/watch fallback: load fresh IFrame wrapper immediately (0ms delay)
        loadFreshWrapperNow()
    }

    private fun mapOptionToYtQuality(option: YouTubeQualityOption): String {
        return option.ytLevel
    }

    private fun buildIframeWrapperHtml(
        initialVideoId: String,
        initialRequestId: Long,
        preferredQuality: String,
        initialPlaybackRate: Float,
        initialCaptionsEnabled: Boolean,
        initialMaxAudioEnabled: Boolean,
        initialAudioFadeEnabled: Boolean = true,
        initialIsLiveMode: Boolean = false,
        initialStartSeconds: Int = 0
    ): String {
        val quotedVideoId = JSONObject.quote(initialVideoId)
        val quotedQuality = JSONObject.quote(preferredQuality)
        val initialStartVarLine = if (!initialIsLiveMode && initialStartSeconds >= 10) {
            "start: $initialStartSeconds,"
        } else {
            ""
        }
        return """
            <!DOCTYPE html>
            <html dir="ltr" class="vidtube-cc-off">
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                <meta name="referrer" content="strict-origin-when-cross-origin">
                <style>
                    html, body {
                        margin: 0 !important;
                        padding: 0 !important;
                        width: 100vw !important;
                        height: 100vh !important;
                        max-width: 100vw !important;
                        max-height: 100vh !important;
                        overflow: hidden !important;
                        direction: ltr !important;
                        background: transparent !important;
                    }
                    html.vidtube-cc-off .ytp-caption-window-container,
                    html.vidtube-cc-off .caption-window {
                        display: none !important;
                        visibility: hidden !important;
                        opacity: 0 !important;
                    }
                    #player, #player-container-id, #movie_player, .html5-video-player, .html5-video-container, iframe {
                        position: fixed !important;
                        inset: 0 !important;
                        top: 0 !important;
                        left: 0 !important;
                        right: 0 !important;
                        bottom: 0 !important;
                        width: 100vw !important;
                        height: 100vh !important;
                        max-width: 100vw !important;
                        max-height: 100vh !important;
                        margin: 0 !important;
                        padding: 0 !important;
                        overflow: hidden !important;
                        border: 0 !important;
                        direction: ltr !important;
                        transform: none !important;
                        background: transparent !important;
                        opacity: 1 !important;
                        visibility: visible !important;
                    }
                    video, video.html5-main-video {
                        position: fixed !important;
                        inset: 0 !important;
                        top: 0 !important;
                        left: 0 !important;
                        right: 0 !important;
                        bottom: 0 !important;
                        width: 100vw !important;
                        height: 100vh !important;
                        max-width: 100vw !important;
                        max-height: 100vh !important;
                        margin: 0 !important;
                        transform: none !important;
                        object-fit: contain !important;
                        object-position: center center !important;
                        background: transparent !important;
                        display: block !important;
                        visibility: visible !important;
                        opacity: 1 !important;
                    }
                    .ytp-unmute,
                    .ytp-unmute-icon,
                    .ytp-unmute-inner,
                    .ytm-unmute-button,
                    button[class*="unmute"],
                    button[aria-label*="Unmute" i],
                    .ytp-pause-overlay,
                    .ytp-ce-element,
                    .ytp-cards-teaser,
                    .ytp-ad-overlay-container,
                    .ytp-ad-module,
                    .ytp-chrome-top,
                    .ytp-chrome-bottom,
                    .ytp-Watermark,
                    .ytp-error {
                        display: none !important;
                        opacity: 0 !important;
                        visibility: hidden !important;
                        pointer-events: none !important;
                    }
                </style>
            </head>
            <body>
                <div id="player" dir="ltr"></div>
                <script>
                    (function() {
                        if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
                        function defineVisOverrides(target) {
                            if (!target) return;
                            try { Object.defineProperty(target, 'hidden', { get: function() { return false; }, configurable: true }); } catch (_) {}
                            try { Object.defineProperty(target, 'visibilityState', { get: function() { return 'visible'; }, configurable: true }); } catch (_) {}
                            try { Object.defineProperty(target, 'webkitHidden', { get: function() { return false; }, configurable: true }); } catch (_) {}
                            try { Object.defineProperty(target, 'webkitVisibilityState', { get: function() { return 'visible'; }, configurable: true }); } catch (_) {}
                        }
                        defineVisOverrides(document);
                        if (typeof Document !== 'undefined' && Document.prototype) {
                            defineVisOverrides(Document.prototype);
                        }
                        try {
                            document.hasFocus = function() { return true; };
                            if (typeof Document !== 'undefined' && Document.prototype) {
                                Document.prototype.hasFocus = function() { return true; };
                            }
                        } catch (_) {}
                        var blockedEvents = ['visibilitychange', 'webkitvisibilitychange', 'pagehide', 'freeze', 'blur'];
                        var stopEvt = function(e) {
                            try {
                                e.stopImmediatePropagation();
                                e.stopPropagation();
                            } catch (_) {}
                        };
                        for (var i = 0; i < blockedEvents.length; i++) {
                            var evt = blockedEvents[i];
                            try { document.addEventListener(evt, stopEvt, true); } catch (_) {}
                            try { window.addEventListener(evt, stopEvt, true); } catch (_) {}
                        }
                    })();

                    var __initPreferredQ = $quotedQuality;
                    if (typeof __initPreferredQ !== 'string' || !__initPreferredQ || __initPreferredQ === 'null') {
                        __initPreferredQ = 'medium';
                    }
                    var __initIsAutoQ = (__initPreferredQ === 'auto' || __initPreferredQ === 'default');
                    if (__initIsAutoQ) {
                        __initPreferredQ = 'default';
                    }
                    window.__bravoCurrentVideoId = $quotedVideoId;
                    window.__bravoActiveRequestId = $initialRequestId;
                    window.__bravoFirstFrameSentForId = -1;
                    window.__bravoQualityMode = __initIsAutoQ ? 'auto' : 'manual';
                    window.__bravoAutoRangeUnlockedForVid = '';
                    window.__bravoPreferredQuality = __initPreferredQ;
                    window.__vidtubePreferredQuality = __initPreferredQ;
                    window.__vidtubeTargetQuality = __initPreferredQ;
                    window.__vidtubeQualityEnforceVid = $quotedVideoId;
                    window.__vidtubeQualityEnforceCount = 0;
                    window.__bravoPlaybackRate = $initialPlaybackRate;
                    window.__bravoUserMuted = false;
                    window.__bravoUserPaused = false;
                    window.__vidtubeUserPaused = false;
                    window.__bravoInternalAllowPause = false;
                    window.__bravoRecoveryHits = [];
                    window.__vidtubeAvailableLevels = [];
                    window.__vidtubeQualityResumeTimers = [];
                    window.__vidtubeQualityResumeGuardUntil = 0;
                    window.__isAppInBackground = false;
                    window.__vidtubeCaptionsEnabled = false;
                    window.__bravoCaptionsEnabled = false;
                    window.__vidtubeSelectedTrack = null;
                    window.__vidtubeCaptionTracks = [];
                    window.__vidtubePendingCaptionApply = false;
                    window.__vidtubeCaptionRetryTimers = [];
                    window.__vidtubeFirstPlayingCaptionEnforced = false;
                    window.__vidtubeMaxAudioEnabled = $initialMaxAudioEnabled;
                    window.__vidtubeAudioFadeEnabled = $initialAudioFadeEnabled;
                    window.__vidtubePendingSwitchFadeIn = $initialAudioFadeEnabled;
                    window.__vidtubePendingSwitchFadeInMs = 250;
                    window.__vidtubeIsLive = $initialIsLiveMode;
                    window.__vidtubeRequestedIsLive = $initialIsLiveMode;
                    window.__vidtubeIsAtLiveEdge = true;
                    window.__vidtubeLiveStallRetries = 0;
                    window.__bravoInitialPlayUnmutedForVideo = false;
                    window.__bravoFirstFrameFired = false;
                    window.__bravoLastPlayTapMs = 0;
                    window.__bravoPlayTapRetry = 0;
                    window.bravoPlayer = null;
                    var firstFrameCheckTimer = null;
                    var liveStallTimer = null;

                    function detectAndReportLiveStatus(p) {
                        try {
                            var targetPlayer = p || window.bravoPlayer;
                            if (!targetPlayer) return;
                            // Never inspect outgoing live video metadata while switching to a new regular video
                            if (typeof isTargetVideoCurrentlyLoaded === 'function' && !isTargetVideoCurrentlyLoaded(targetPlayer)) {
                                return;
                            }
                            var data = (typeof targetPlayer.getVideoData === 'function') ? targetPlayer.getVideoData() : null;
                            var loadedVid = (data && data.video_id) ? String(data.video_id).trim() : String(window.__bravoCurrentVideoId || '').trim();
                            var v = document.querySelector('video');
                            var dur = (typeof targetPlayer.getDuration === 'function') ? (targetPlayer.getDuration() || 0) : 0;
                            var cur = (typeof targetPlayer.getCurrentTime === 'function') ? (targetPlayer.getCurrentTime() || 0) : 0;
                            var isLiveDetected = !!(
                                window.__vidtubeRequestedIsLive ||
                                (data && (data.isLive === true || data.isLiveNow === true || data.isLiveHeadPlayable === true)) ||
                                (v && v.duration === Infinity)
                            );
                            window.__vidtubeIsLive = isLiveDetected;
                            var isDvr = isLiveDetected && (
                                (data && data.isLiveDvrEnabled === true) ||
                                (cur > 45 && isFinite(cur)) ||
                                (dur > 60 && isFinite(dur) && cur > 0 && Math.abs(dur - cur) <= 43200)
                            );
                            var liveEdgeSec = isLiveDetected
                                ? ((dur > 0 && isFinite(dur) && cur > 0 && Math.abs(dur - cur) <= 43200) ? Math.max(dur, cur) : cur)
                                : (dur > 0 && isFinite(dur) ? dur : 0);
                            var sig = String(loadedVid) + '|' + String(isLiveDetected) + '|' + String(isDvr) + '|' + Math.round(liveEdgeSec);
                            if (window.__vidtubeLastLiveStatusSig !== sig) {
                                window.__vidtubeLastLiveStatusSig = sig;
                                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onLiveStatusChanged === 'function') {
                                    window.BravoPlayerBridge.onLiveStatusChanged(
                                        isLiveDetected,
                                        isDvr,
                                        liveEdgeSec,
                                        loadedVid,
                                        Number(window.__bravoActiveRequestId) || 0
                                    );
                                }
                            }
                        } catch (e) {}
                    }

                    window.bravoSeekToLiveEdge = function() {
                        try {
                            var p = window.bravoPlayer;
                            if (p && typeof p.getDuration === 'function' && typeof p.seekTo === 'function') {
                                var dur = p.getDuration() || 0;
                                if (dur > 0 && isFinite(dur)) {
                                    p.seekTo(dur, true);
                                }
                                if (typeof p.playVideo === 'function') {
                                    p.playVideo();
                                }
                            }
                            window.enforceBravoUnmute();
                            detectAndReportLiveStatus(p);
                        } catch (e) {}
                    };

                    function clearLiveStallWatcher() {
                        if (liveStallTimer) {
                            clearTimeout(liveStallTimer);
                            liveStallTimer = null;
                        }
                    }

                    function startLiveStallWatcher() {
                        if (!window.__vidtubeIsLive || window.__vidtubeUserPaused || window.__bravoUserPaused) {
                            clearLiveStallWatcher();
                            return;
                        }
                        if (liveStallTimer) return;
                        liveStallTimer = setTimeout(function() {
                            liveStallTimer = null;
                            if (!window.__vidtubeIsLive || window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                            try {
                                var p = window.bravoPlayer;
                                var st = (p && typeof p.getPlayerState === 'function') ? p.getPlayerState() : -1;
                                if (st === 3 || st === -1) {
                                    if (window.__vidtubeLiveStallRetries < 2) {
                                        window.__vidtubeLiveStallRetries += 1;
                                        if (p) {
                                            // Only jump to live head on stall if viewer was actually AT live edge;
                                            // never kick a DVR viewer who intentionally scrubbed into past live back to live!
                                            if (window.__vidtubeIsAtLiveEdge !== false) {
                                                var dur = (typeof p.getDuration === 'function') ? (p.getDuration() || 0) : 0;
                                                if (dur > 0 && isFinite(dur) && typeof p.seekTo === 'function') {
                                                    p.seekTo(dur, true);
                                                }
                                            }
                                            if (typeof p.playVideo === 'function') {
                                                p.playVideo();
                                            }
                                        }
                                        window.enforceBravoUnmute();
                                        startLiveStallWatcher();
                                    } else {
                                        if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onLiveStallRecoveryExhausted === 'function') {
                                            window.BravoPlayerBridge.onLiveStallRecoveryExhausted();
                                        }
                                    }
                                }
                            } catch (e) {}
                        }, 8000);
                    }

                    var WRAPPER_YT_QUALITY_ORDER = ['highres', 'hd2160', 'hd1440', 'hd1080', 'hd720', 'large', 'medium', 'small', 'tiny'];

                    function mapWrapperYtLevelToHeight(level) {
                        switch (String(level || '').trim()) {
                            case 'highres':
                            case 'max_available':
                                return 4320;
                            case 'hd2160': return 2160;
                            case 'hd1440': return 1440;
                            case 'hd1080': return 1080;
                            case 'hd720': return 720;
                            case 'large': return 480;
                            case 'medium': return 360;
                            case 'small': return 240;
                            case 'tiny': return 144;
                            default: return 0;
                        }
                    }

                    window.__vidtubeSyncYtPlayerQualityStorage = function(level) {
                        var norm = String(level || window.__vidtubePreferredQuality || 'medium').trim();
                        if (norm === 'default' || norm === 'auto') {
                            try { localStorage.removeItem('yt-player-quality'); } catch (_) {}
                            try { sessionStorage.removeItem('yt-player-quality'); } catch (_) {}
                            return;
                        }
                        var targetH = mapWrapperYtLevelToHeight(norm) || 360;
                        var nowMs = Date.now();
                        var expMs = nowMs + 2592000000;
                        var entryJson = JSON.stringify({
                            data: JSON.stringify({ quality: targetH, previousQuality: targetH }),
                            quality: targetH,
                            previousQuality: targetH,
                            value: String(targetH),
                            expiration: expMs,
                            creation: nowMs
                        });
                        try { localStorage.setItem('yt-player-quality', entryJson); } catch (_) {}
                        try { sessionStorage.setItem('yt-player-quality', entryJson); } catch (_) {}
                    };

                    window.__vidtubeSyncYtPlayerQualityStorage(window.__vidtubePreferredQuality);

                    try {
                        if (document.documentElement) {
                            document.documentElement.classList.add('vidtube-cc-off');
                        }
                    } catch (_) {}

                    window.addEventListener('message', function(ev) {
                        if (!ev || !ev.data) return;
                        try {
                            var data = (typeof ev.data === 'string' && ev.data.charAt(0) === '{')
                                ? JSON.parse(ev.data)
                                : ev.data;
                            if (data && data.__vidtubeCaptionStateReported === true) {
                                if (typeof data.tracksJson === 'string' && data.tracksJson.length > 2) {
                                    try {
                                        var parsedFromIframe = JSON.parse(data.tracksJson);
                                        if (Array.isArray(parsedFromIframe) && parsedFromIframe.length > 0) {
                                            window.__vidtubeCaptionTracks = parsedFromIframe;
                                        }
                                    } catch (_) {}
                                }
                                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onCaptionStateChanged === 'function') {
                                    var mergedJson = (Array.isArray(window.__vidtubeCaptionTracks) && window.__vidtubeCaptionTracks.length > 0)
                                        ? JSON.stringify(window.__vidtubeCaptionTracks)
                                        : (data.tracksJson || '[]');
                                    var activeLang = window.__vidtubeCaptionsEnabled
                                        ? (data.activeLanguageCode || (window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode) || null)
                                        : null;
                                    window.BravoPlayerBridge.onCaptionStateChanged(
                                        !!window.__vidtubeCaptionsEnabled,
                                        mergedJson,
                                        activeLang
                                    );
                                }
                            } else if (data && data.__vidtubeAudioTracksReported === true) {
                                var reportedVid = String(data.videoId || window.__bravoCurrentVideoId || '').trim();
                                var reportedTracksJson = (typeof data.tracksJson === 'string') ? data.tracksJson : '[]';
                                if (reportedTracksJson.length > 2) {
                                    window.__vidtubeAudioTracksReceivedForVid = reportedVid || String(window.__bravoCurrentVideoId || '');
                                }
                                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAudioTracksUpdated === 'function') {
                                    window.BravoPlayerBridge.onAudioTracksUpdated(reportedVid, reportedTracksJson);
                                }
                            } else if (data && data.__vidtubeRequestDecoderSeekRecovery === true) {
                                var recVid = String(data.videoId || window.__bravoCurrentVideoId || '').trim();
                                var seekSec = Number(data.seekSec);
                                if (recVid &&
                                    window.__vidtubeWrapperSeekRecoveryVid !== recVid &&
                                    !window.__vidtubeIsLive &&
                                    isFinite(seekSec) &&
                                    seekSec > 0.2
                                ) {
                                    window.__vidtubeWrapperSeekRecoveryVid = recVid;
                                    if (window.bravoPlayer && typeof window.bravoPlayer.seekTo === 'function') {
                                        try { window.bravoPlayer.seekTo(seekSec, true); } catch (_) {}
                                    }
                                }
                            } else if (data && data.__vidtubeVideoDimensionsReported === true) {
                                var dimW = Number(data.videoWidth) | 0;
                                var dimH = Number(data.videoHeight) | 0;
                                var dimVid = String(data.videoId || window.__bravoCurrentVideoId || '').trim();
                                if (dimW > 0 && dimH > 0 && window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoDimensionsChanged === 'function') {
                                    window.BravoPlayerBridge.onVideoDimensionsChanged(dimW, dimH, dimVid);
                                }
                            }
                        } catch (_) {}
                    });

                    function syncMaxAudioToIframes(maxAudioEnabled) {
                        window.__vidtubeMaxAudioEnabled = maxAudioEnabled !== false;
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeSyncMaxAudio: true,
                                maxAudioEnabled: window.__vidtubeMaxAudioEnabled
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    window.bravoSetMaxAudioEnabled = function(enabled) {
                        syncMaxAudioToIframes(enabled);
                    };

                    function syncAudioFadeToIframes(audioFadeEnabled) {
                        window.__vidtubeAudioFadeEnabled = !!audioFadeEnabled;
                        if (!window.__vidtubeAudioFadeEnabled) {
                            window.__vidtubePendingSwitchFadeIn = false;
                            if (typeof window.__vidtubeCancelFade === 'function') {
                                window.__vidtubeCancelFade(true);
                            }
                        }
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeSyncAudioFade: true,
                                enabled: window.__vidtubeAudioFadeEnabled
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function postAudioFadeCmdToIframes(payload) {
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify(payload);
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    window.bravoSetAudioFadeEnabled = function(enabled) {
                        syncAudioFadeToIframes(enabled);
                    };

                    function syncPauseFlagsToIframes(userPaused, internalAllowPause) {
                        window.__bravoUserPaused = !!userPaused;
                        window.__vidtubeUserPaused = !!userPaused;
                        window.__bravoInternalAllowPause = !!internalAllowPause;
                        window.__vidtubeInternalSwitch = !!internalAllowPause;
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __bravoSyncPauseFlags: true,
                                userPaused: !!userPaused,
                                internalAllowPause: !!internalAllowPause
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function postAutoResumeGuardToIframes(delaysMs, guardDurationMs) {
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeArmAutoResume: true,
                                delays: delaysMs || [250, 700, 1500],
                                guardDurationMs: guardDurationMs || 2200
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function postQualityLockToIframes(level, allowSeekFlush, resetEnforceCount) {
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeApplyQualityLock: true,
                                level: level,
                                allowSeekFlush: false,
                                resetEnforceCount: !!resetEnforceCount,
                                silentRestoreMs: 4000
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function mapYtQualityBadge(q) {
                        switch (q) {
                            case 'highres': return '2160p+';
                            case 'hd2160': return '2160p';
                            case 'hd1440': return '1440p';
                            case 'hd1080': return '1080p';
                            case 'hd720': return '720p';
                            case 'large': return '480p';
                            case 'medium': return '360p';
                            case 'small': return '240p';
                            case 'tiny': return '144p';
                            default: return 'Auto';
                        }
                    }

                    function getAvailableQualityLevelsList(p) {
                        var filtered = [];
                        try {
                            var targetPlayer = p || window.bravoPlayer;
                            if (targetPlayer && typeof targetPlayer.getAvailableQualityLevels === 'function') {
                                var rawLevels = targetPlayer.getAvailableQualityLevels();
                                if (Array.isArray(rawLevels)) {
                                    for (var i = 0; i < rawLevels.length; i++) {
                                        var lv = String(rawLevels[i] || '').trim();
                                        if (lv && lv !== 'auto' && lv !== 'default' && filtered.indexOf(lv) === -1) {
                                            filtered.push(lv);
                                        }
                                    }
                                }
                            }
                        } catch (e) {}
                        if (filtered.length > 0) {
                            window.__vidtubeAvailableLevels = filtered;
                            return filtered;
                        }
                        return Array.isArray(window.__vidtubeAvailableLevels) ? window.__vidtubeAvailableLevels : [];
                    }

                    function getHighestAvailableYtLevel(p) {
                        var avail = getAvailableQualityLevelsList(p);
                        if (avail.length > 0) {
                            return avail[0];
                        }
                        return 'highres';
                    }

                    function resolveEffectiveYtQualityLevel(p, requestedLevel) {
                        var pref = String(requestedLevel || window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium').trim();
                        if (!pref || pref === 'null') pref = 'medium';
                        if (pref === 'default' || pref === 'auto') return 'default';
                        var avail = getAvailableQualityLevelsList(p);
                        if (pref === 'max_available') {
                            return avail.length > 0 ? avail[0] : 'highres';
                        }
                        if (avail.length === 0 || avail.indexOf(pref) !== -1) {
                            return pref;
                        }
                        var targetIdx = WRAPPER_YT_QUALITY_ORDER.indexOf(pref);
                        if (targetIdx !== -1) {
                            for (var i = targetIdx; i < WRAPPER_YT_QUALITY_ORDER.length; i++) {
                                if (avail.indexOf(WRAPPER_YT_QUALITY_ORDER[i]) !== -1) {
                                    return WRAPPER_YT_QUALITY_ORDER[i];
                                }
                            }
                            for (var j = targetIdx - 1; j >= 0; j--) {
                                if (avail.indexOf(WRAPPER_YT_QUALITY_ORDER[j]) !== -1) {
                                    return WRAPPER_YT_QUALITY_ORDER[j];
                                }
                            }
                        }
                        return avail[0] || pref;
                    }

                    function reportAvailableQualities(p) {
                        try {
                            var targetPlayer = p || window.bravoPlayer;
                            var filtered = getAvailableQualityLevelsList(targetPlayer);
                            if (filtered.length > 0) {
                                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAvailableQualitiesChanged === 'function') {
                                    window.BravoPlayerBridge.onAvailableQualitiesChanged(filtered.join(','));
                                }
                                if (window.__vidtubePipExitQualityLocked === true) {
                                    return;
                                }
                                var highest = filtered[0] || 'highres';
                                var lowest = filtered[filtered.length - 1] || 'tiny';
                                var pref = String(window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium').trim();
                                var isAuto = (window.__bravoQualityMode === 'auto' || pref === 'default' || pref === 'auto');
                                if (isAuto) {
                                    var activeVid = String(window.__bravoCurrentVideoId || '');
                                    if (window.__bravoAutoRangeUnlockedForVid !== activeVid) {
                                        window.__bravoAutoRangeUnlockedForVid = activeVid;
                                        if (typeof targetPlayer.setPlaybackQualityRange === 'function') {
                                            targetPlayer.setPlaybackQualityRange(lowest, highest);
                                        }
                                        if (typeof targetPlayer.setPlaybackQuality === 'function') {
                                            targetPlayer.setPlaybackQuality('default');
                                        }
                                    }
                                } else {
                                    var resolvedLevel = resolveEffectiveYtQualityLevel(targetPlayer, pref);
                                    var curQ = (typeof targetPlayer.getPlaybackQuality === 'function') ? targetPlayer.getPlaybackQuality() : '';
                                    if (curQ !== resolvedLevel) {
                                        if (typeof targetPlayer.setPlaybackQualityRange === 'function') {
                                            targetPlayer.setPlaybackQualityRange(resolvedLevel, resolvedLevel);
                                        }
                                        if (typeof targetPlayer.setPlaybackQuality === 'function') {
                                            targetPlayer.setPlaybackQuality(resolvedLevel);
                                        }
                                    }
                                }
                            }
                        } catch (e) {}
                    }

                    function isTargetVideoCurrentlyLoaded(p) {
                        if (!p) return false;
                        try {
                            if (typeof p.getVideoData === 'function') {
                                var data = p.getVideoData();
                                if (data && data.video_id) {
                                    return String(data.video_id) === String(window.__bravoCurrentVideoId || '');
                                }
                            }
                        } catch (e) {}
                        return true;
                    }

                    function reportActiveVideoMetadata(p) {
                        try {
                            var targetPlayer = p || window.bravoPlayer;
                            if (!targetPlayer || typeof targetPlayer.getVideoData !== 'function') return;
                            var d = targetPlayer.getVideoData();
                            if (!d || !d.video_id) return;
                            var vid = String(d.video_id || '').trim();
                            if (!vid) return;
                            var title = String(d.title || '').trim();
                            var author = String(d.author || '').trim();
                            var sig = vid + '|' + title + '|' + author;
                            if (window.__bravoLastReportedVideoSig === sig) return;
                            window.__bravoLastReportedVideoSig = sig;
                            if (vid !== window.__bravoCurrentVideoId) {
                                window.__bravoCurrentVideoId = vid;
                            }
                            if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onActiveVideoChanged === 'function') {
                                window.BravoPlayerBridge.onActiveVideoChanged(vid, title, author);
                            }
                        } catch (e) {}
                    }

                    function clearFirstFrameWatcher() {
                        if (firstFrameCheckTimer) {
                            clearTimeout(firstFrameCheckTimer);
                            firstFrameCheckTimer = null;
                        }
                    }

                    function startFirstFrameWatcher() {
                        clearFirstFrameWatcher();
                        if (!window.__bravoCurrentVideoId) return;
                        if (window.__bravoFirstFrameFired && window.__bravoFirstFrameSentForId === window.__bravoActiveRequestId) return;
                        var attempts = 0;
                        function pollFirstFrameOnce() {
                            firstFrameCheckTimer = null;
                            try {
                                if (!window.__bravoCurrentVideoId) return;
                                if (window.__bravoFirstFrameFired && window.__bravoFirstFrameSentForId === window.__bravoActiveRequestId) {
                                    return;
                                }
                                var p = window.bravoPlayer;
                                if (p && typeof p.getPlayerState === 'function' && typeof p.getCurrentTime === 'function') {
                                    if (isTargetVideoCurrentlyLoaded(p) && p.getPlayerState() === 1 && p.getCurrentTime() > 0.02) {
                                        window.__bravoFirstFrameFired = true;
                                        window.__bravoFirstFrameSentForId = window.__bravoActiveRequestId;
                                        window.__bravoInternalAllowPause = false;
                                        if (window.BravoPlayerBridge) {
                                            if (typeof window.BravoPlayerBridge.onFirstFrameRendered === 'function') {
                                                window.BravoPlayerBridge.onFirstFrameRendered(window.__bravoActiveRequestId);
                                            } else {
                                                window.BravoPlayerBridge.onFirstFramePlaying(window.__bravoActiveRequestId);
                                            }
                                        }
                                        return;
                                    }
                                }
                            } catch (e) {}
                            attempts++;
                            if (attempts < 350) {
                                firstFrameCheckTimer = setTimeout(pollFirstFrameOnce, 30);
                            }
                        }
                        pollFirstFrameOnce();
                    }

                    function clearQualityResumeTimers() {
                        try {
                            if (Array.isArray(window.__vidtubeQualityResumeTimers)) {
                                for (var i = 0; i < window.__vidtubeQualityResumeTimers.length; i++) {
                                    clearTimeout(window.__vidtubeQualityResumeTimers[i]);
                                }
                            }
                        } catch (e) {}
                        window.__vidtubeQualityResumeTimers = [];
                    }

                    window.bravoTriggerBoundedResume = function(delaysMs) {
                        if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                        syncPauseFlagsToIframes(false, false);
                        clearQualityResumeTimers();
                        var delays = Array.isArray(delaysMs) ? delaysMs : [200, 600];
                        window.__vidtubeQualityResumeGuardUntil = Date.now() + 2200;
                        postAutoResumeGuardToIframes(delays, 2200);
                        for (var i = 0; i < delays.length; i++) {
                            (function(delayVal) {
                                var tid = setTimeout(function() {
                                    if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                                    try {
                                        var p = window.bravoPlayer;
                                        var st = (p && typeof p.getPlayerState === 'function') ? p.getPlayerState() : -1;
                                        var v = document.querySelector('video');
                                        if (st === 1 && (!v || (!v.paused && !v.ended))) {
                                            return;
                                        }
                                        if (st !== 1 || (v && v.paused && !v.ended)) {
                                            if (p && typeof p.playVideo === 'function') {
                                                p.playVideo();
                                            }
                                            if (v && v.paused && !v.ended) {
                                                var pr = v.play();
                                                if (pr && pr.catch) pr.catch(function(){});
                                            }
                                        }
                                    } catch (e) {}
                                }, delayVal);
                                window.__vidtubeQualityResumeTimers.push(tid);
                            })(delays[i]);
                        }
                    };

                    function applyPreferredQualityToPlayer(p, level, nudgeSeek, resetEnforceCount) {
                        var pref = String(level || window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium').trim();
                        if (!pref || pref === 'null') pref = 'medium';
                        var isAuto = (pref === 'auto' || pref === 'default');
                        var storedPref = isAuto ? 'default' : pref;
                        window.__bravoQualityMode = isAuto ? 'auto' : 'manual';
                        window.__bravoPreferredQuality = storedPref;
                        window.__vidtubePreferredQuality = storedPref;
                        window.__vidtubeTargetQuality = storedPref;
                        if (isAuto) {
                            window.__vidtubeQualityEnforceCount = 0;
                        }
                        if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                            window.__vidtubeSyncYtPlayerQualityStorage(storedPref);
                        }

                        // Always apply silently in inner iframe with zero seekTo() buffer flush
                        postQualityLockToIframes(storedPref, false, !!resetEnforceCount);

                        if (!p) return;

                        if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                            syncPauseFlagsToIframes(false, false);
                        }
                        var avail = getAvailableQualityLevelsList(p);
                        var lowestLevel = (avail.length > 0) ? avail[avail.length - 1] : 'tiny';
                        var highestLevel = (avail.length > 0) ? avail[0] : 'highres';
                        var resolvedLevel = isAuto ? 'default' : resolveEffectiveYtQualityLevel(p, storedPref);

                        try {
                            if (isAuto || resolvedLevel === 'default') {
                                // Silent Auto unlock: release range clamp and return to 'default' with zero seekTo()
                                window.__bravoAutoRangeUnlockedForVid = String(window.__bravoCurrentVideoId || '');
                                if (typeof p.setPlaybackQualityRange === 'function') {
                                    p.setPlaybackQualityRange(lowestLevel, highestLevel);
                                }
                                if (typeof p.setPlaybackQuality === 'function') {
                                    p.setPlaybackQuality('default');
                                }
                            } else {
                                // Silent manual switch: YouTube transitions smoothly at the next video keyframe
                                window.__bravoAutoRangeUnlockedForVid = '';
                                if (typeof p.setPlaybackQualityRange === 'function') {
                                    p.setPlaybackQualityRange(resolvedLevel, resolvedLevel);
                                }
                                if (typeof p.setPlaybackQuality === 'function') {
                                    p.setPlaybackQuality(resolvedLevel);
                                }
                            }
                        } catch (e) {}
                    }

                    window.enforceBravoUnmute = function() {
                        if (window.__bravoUserMuted) return;
                        var skipVolRestore = !!(window.__vidtubeFadeActive || window.__vidtubeFadingOutToPause || window.__vidtubePendingSwitchFadeIn);
                        try {
                            if (window.bravoPlayer) {
                                if (typeof window.bravoPlayer.unMute === 'function') window.bravoPlayer.unMute();
                                if (!skipVolRestore && typeof window.bravoPlayer.setVolume === 'function') window.bravoPlayer.setVolume(100);
                            }
                        } catch (e) {}
                        try {
                            var vids = document.querySelectorAll('video');
                            for (var j = 0; j < vids.length; j++) {
                                var v = vids[j];
                                if (v.muted) v.muted = false;
                                if (!skipVolRestore && v.volume < 1.0) v.volume = 1.0;
                            }
                        } catch (e) {}
                    };

                    function clearWrapperCaptionRetryTimers() {
                        if (Array.isArray(window.__vidtubeCaptionRetryTimers)) {
                            for (var i = 0; i < window.__vidtubeCaptionRetryTimers.length; i++) {
                                clearTimeout(window.__vidtubeCaptionRetryTimers[i]);
                            }
                        }
                        window.__vidtubeCaptionRetryTimers = [];
                    }

                    function postCaptionCommandToIframes(payload) {
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify(payload);
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function refreshWrapperCaptionTracks(p) {
                        var targetPlayer = p || window.bravoPlayer;
                        if (targetPlayer && typeof targetPlayer.getOption === 'function') {
                            var raw = null;
                            try {
                                raw = targetPlayer.getOption('captions', 'tracklist');
                            } catch (e) {}
                            if (!Array.isArray(raw) || raw.length === 0) {
                                try {
                                    raw = targetPlayer.getOption('cc', 'tracklist');
                                } catch (e2) {}
                            }
                            if (Array.isArray(raw) && raw.length > 0) {
                                window.__vidtubeCaptionTracks = raw;
                            }
                        }
                        return Array.isArray(window.__vidtubeCaptionTracks) ? window.__vidtubeCaptionTracks : [];
                    }

                    function resolveWrapperTargetTrack(tracks, optionalLanguageCode) {
                        var list = Array.isArray(tracks) ? tracks : [];
                        if (list.length === 0) return null;
                        if (typeof optionalLanguageCode === 'string' && optionalLanguageCode.trim().length > 0) {
                            var wanted = optionalLanguageCode.trim().toLowerCase();
                            for (var i = 0; i < list.length; i++) {
                                var tr = list[i];
                                if (tr && String(tr.languageCode || '').toLowerCase() === wanted) {
                                    return tr;
                                }
                            }
                            for (var j = 0; j < list.length; j++) {
                                var tr2 = list[j];
                                if (tr2 && String(tr2.languageCode || '').toLowerCase().indexOf(wanted) === 0) {
                                    return tr2;
                                }
                            }
                        }
                        if (window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode) {
                            var prevCode = String(window.__vidtubeSelectedTrack.languageCode).toLowerCase();
                            var prevVss = String(window.__vidtubeSelectedTrack.vss_id || window.__vidtubeSelectedTrack.vssId || '');
                            for (var k = 0; k < list.length; k++) {
                                var tk = list[k];
                                if (!tk) continue;
                                var tkVss = String(tk.vss_id || tk.vssId || '');
                                if (prevVss && tkVss && prevVss === tkVss) {
                                    return tk;
                                }
                                if (String(tk.languageCode || '').toLowerCase() === prevCode) {
                                    return tk;
                                }
                            }
                        }
                        for (var d = 0; d < list.length; d++) {
                            var td = list[d];
                            if (td && (td.is_default === true || td.isDefault === true)) {
                                return td;
                            }
                        }
                        for (var e = 0; e < list.length; e++) {
                            var te = list[e];
                            var lc = String((te && te.languageCode) || '').toLowerCase();
                            if (lc === 'en' || lc.indexOf('en-') === 0 || lc.indexOf('en_') === 0) {
                                return te;
                            }
                        }
                        return list[0];
                    }

                    function serializeWrapperCaptionTracks(tracks) {
                        var list = Array.isArray(tracks) ? tracks : [];
                        var out = [];
                        for (var i = 0; i < list.length; i++) {
                            var t = list[i];
                            if (!t || typeof t !== 'object') continue;
                            var code = String(t.languageCode || t.language_code || '').trim();
                            if (!code) continue;
                            var langName = String(t.languageName || t.language_name || t.displayName || code).trim();
                            var dispName = String(t.displayName || t.languageName || code).trim();
                            out.push({
                                languageCode: code,
                                languageName: langName,
                                displayName: dispName,
                                kind: String(t.kind || ''),
                                vssId: String(t.vss_id || t.vssId || ''),
                                isDefault: !!(t.is_default || t.isDefault)
                            });
                        }
                        return JSON.stringify(out);
                    }

                                    function notifyKotlinCaptionState() {
                        if (!window.BravoPlayerBridge || typeof window.BravoPlayerBridge.onCaptionStateChanged !== 'function') return;
                        try {
                            var tracksJson = serializeWrapperCaptionTracks(window.__vidtubeCaptionTracks);
                            var actualCode = null;
                            try {
                                var p = window.bravoPlayer;
                                if (p && typeof p.getOption === 'function') {
                                    var curTrack = p.getOption('captions', 'track') || p.getOption('cc', 'track');
                                    if (curTrack && curTrack.languageCode) {
                                        actualCode = String(curTrack.languageCode).trim();
                                    }
                                }
                            } catch (_) {}
                            var activeCode = window.__vidtubeCaptionsEnabled
                                ? (actualCode || (window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode ? String(window.__vidtubeSelectedTrack.languageCode) : null))
                                : null;
                            window.BravoPlayerBridge.onCaptionStateChanged(
                                !!window.__vidtubeCaptionsEnabled,
                                tracksJson,
                                activeCode
                            );
                        } catch (e) {}
                    }

                    window.__vidtubeSetCaptions = function(enabled, optionalLanguageCode) {
                        var wantEnabled = !!enabled;
                        clearWrapperCaptionRetryTimers();
                        window.__vidtubeCaptionsEnabled = wantEnabled;
                        window.__bravoCaptionsEnabled = wantEnabled;
                        if (typeof optionalLanguageCode === 'string' && optionalLanguageCode.trim().length > 0) {
                            window.__vidtubeRequestedLanguageCode = optionalLanguageCode.trim();
                        }

                        var p = window.bravoPlayer;

                                               if (!wantEnabled) {
                            window.__vidtubePendingCaptionApply = false;
                            window.__vidtubeRequestedLanguageCode = null;
                            window.__vidtubeSelectedTrack = null;
                            try {
                                if (document.documentElement) {
                                    document.documentElement.classList.add('vidtube-cc-off');
                                }
                            } catch (e) {}
                            postCaptionCommandToIframes({
                                __vidtubeCaptionCommand: true,
                                enabled: false,
                                languageCode: null
                            });
                            if (p && typeof p.setOption === 'function') {
                                try { p.setOption('captions', 'track', {}); } catch (e) {}
                                try { p.setOption('cc', 'track', {}); } catch (e2) {}
                            }
                            try {
                                var vidsOff = document.querySelectorAll('video');
                                for (var i = 0; i < vidsOff.length; i++) {
                                    var tt = vidsOff[i].textTracks;
                                    if (tt) {
                                        for (var j = 0; j < tt.length; j++) {
                                            tt[j].mode = 'disabled';
                                        }
                                    }
                                }
                            } catch (e) {}
                            refreshWrapperCaptionTracks(p);
                            notifyKotlinCaptionState();
                            return;
                        }

                        // wantEnabled === true:
                        try {
                            if (document.documentElement) {
                                document.documentElement.classList.remove('vidtube-cc-off');
                            }
                        } catch (e) {}
                        postCaptionCommandToIframes({
                            __vidtubeCaptionCommand: true,
                            enabled: true,
                            languageCode: optionalLanguageCode || (window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode) || null
                        });

                        if (p) {
                            var opts = [];
                            if (typeof p.getOptions === 'function') {
                                try { opts = p.getOptions() || []; } catch (e) {}
                            }
                            var hasCaptionsOpt = Array.isArray(opts) && (opts.indexOf('captions') !== -1 || opts.indexOf('cc') !== -1);
                            if (!hasCaptionsOpt && typeof p.loadModule === 'function') {
                                window.__vidtubePendingCaptionApply = true;
                                try { p.loadModule('captions'); } catch (e) {}
                                try { p.loadModule('cc'); } catch (e2) {}
                            }
                        }

                        function applyTrackSelection(isFinalAttempt) {
                            if (!window.__vidtubeCaptionsEnabled) return false;
                            var activeP = window.bravoPlayer;
                            var tracks = refreshWrapperCaptionTracks(activeP);
                            var desiredCode = (typeof optionalLanguageCode === 'string' && optionalLanguageCode.trim())
                                ? optionalLanguageCode.trim()
                                : (window.__vidtubeRequestedLanguageCode || '');
                            var targetTrack = resolveWrapperTargetTrack(tracks, desiredCode);
                            if (targetTrack) {
                                window.__vidtubeSelectedTrack = targetTrack;
                                window.__vidtubePendingCaptionApply = false;
                                                                if (activeP && typeof activeP.setOption === 'function') {
                                    var ytTrackPayload = { languageCode: String(targetTrack.languageCode || desiredCode || '').trim() };
                                    var trackVssId = String(targetTrack.vss_id || targetTrack.vssId || '').trim();
                                    if (trackVssId) ytTrackPayload.vss_id = trackVssId;
                                    if (targetTrack.kind) ytTrackPayload.kind = String(targetTrack.kind);
                                    try { activeP.setOption('captions', 'track', ytTrackPayload); } catch (e) {}
                                    try { activeP.setOption('cc', 'track', ytTrackPayload); } catch (e2) {}
                                }
                                postCaptionCommandToIframes({
                                    __vidtubeCaptionCommand: true,
                                    enabled: true,
                                    languageCode: targetTrack.languageCode || desiredCode || null
                                });
                                notifyKotlinCaptionState();
                                return true;
                            }
                            if (isFinalAttempt && (!tracks || tracks.length === 0)) {
                                var pst = (activeP && typeof activeP.getPlayerState === 'function') ? activeP.getPlayerState() : -1;
                                if (pst === 1 || pst === 2 || pst === 3) {
                                    window.__vidtubeCaptionsEnabled = false;
                                    window.__bravoCaptionsEnabled = false;
                                    window.__vidtubePendingCaptionApply = false;
                                    try {
                                        if (document.documentElement) {
                                            document.documentElement.classList.add('vidtube-cc-off');
                                        }
                                    } catch (e) {}
                                    postCaptionCommandToIframes({
                                        __vidtubeCaptionCommand: true,
                                        enabled: false,
                                        languageCode: null
                                    });
                                    notifyKotlinCaptionState();
                                }
                            }
                            return false;
                        }

                        var appliedNow = applyTrackSelection(false);
                        if (!appliedNow || window.__vidtubePendingCaptionApply) {
                            var rt1 = setTimeout(function() {
                                applyTrackSelection(false);
                            }, 250);
                            var rt2 = setTimeout(function() {
                                applyTrackSelection(true);
                            }, 650);
                            window.__vidtubeCaptionRetryTimers.push(rt1, rt2);
                        } else {
                            notifyKotlinCaptionState();
                        }
                    };

                    window.bravoSetCaptions = window.__vidtubeSetCaptions;

                    window.__vidtubeOuterAudioTracks = [];
                    window.__vidtubeOuterAudioPollTimers = [];
                    window.__vidtubeAudioTracksReceivedForVid = '';

                    function clearOuterAudioPollTimers() {
                        var arr = window.__vidtubeOuterAudioPollTimers || [];
                        for (var i = 0; i < arr.length; i++) {
                            try { clearTimeout(arr[i]); } catch (_) {}
                        }
                        window.__vidtubeOuterAudioPollTimers = [];
                    }

                    function extractOuterAudioText(val) {
                        if (!val) return '';
                        if (typeof val === 'string') return val.trim();
                        if (typeof val === 'object') {
                            if (typeof val.simpleText === 'string' && val.simpleText.trim()) return val.simpleText.trim();
                            if (Array.isArray(val.runs) && val.runs.length > 0) {
                                var s = '';
                                for (var r = 0; r < val.runs.length; r++) {
                                    if (val.runs[r] && typeof val.runs[r].text === 'string') s += val.runs[r].text;
                                }
                                if (s.trim()) return s.trim();
                            }
                        }
                        return '';
                    }

                    function extractOuterAudioTrackInfo(track, fallbackIdx) {
                        var name = '';
                        var id = '';
                        var isDefault = false;
                        if (!track || typeof track !== 'object') return { name: '', id: '', isDefault: false };
                        try {
                            if (typeof track.getLanguageInfo === 'function') {
                                var li = track.getLanguageInfo();
                                if (li && typeof li === 'object') {
                                    name = extractOuterAudioText(li.name) || extractOuterAudioText(li.displayName) || name;
                                    id = extractOuterAudioText(li.id) || extractOuterAudioText(li.languageCode) || id;
                                    if (li.isDefault === true) isDefault = true;
                                }
                            }
                        } catch (_) {}
                        try {
                            if (!name) {
                                name = extractOuterAudioText(track.displayName) ||
                                    extractOuterAudioText(track.name) ||
                                    extractOuterAudioText(track.languageName) || '';
                            }
                            if (track.isDefault === true || track.audioIsDefault === true) isDefault = true;
                        } catch (_) {}
                        function scanObj(obj, depth) {
                            if (!obj || typeof obj !== 'object' || depth > 2) return;
                            var vals = [];
                            try { vals = Object.values(obj); } catch (_) {
                                try {
                                    var ks = Object.keys(obj);
                                    for (var ki = 0; ki < ks.length; ki++) vals.push(obj[ks[ki]]);
                                } catch (__) {}
                            }
                            for (var i = 0; i < vals.length; i++) {
                                var c = vals[i];
                                if (c && typeof c === 'object' && !Array.isArray(c)) {
                                    var cn = extractOuterAudioText(c.name) || extractOuterAudioText(c.displayName) || extractOuterAudioText(c.languageName);
                                    var ci = extractOuterAudioText(c.id) || extractOuterAudioText(c.languageCode);
                                    if (cn && ci) {
                                        if (!name) name = cn;
                                        if (!id) id = ci;
                                        if (c.isDefault === true || c.audioIsDefault === true) isDefault = true;
                                        return;
                                    }
                                }
                            }
                            for (var j = 0; j < vals.length; j++) {
                                var c2 = vals[j];
                                if (c2 && typeof c2 === 'object' && !Array.isArray(c2)) {
                                    if (!name) {
                                        var ln = extractOuterAudioText(c2.name) || extractOuterAudioText(c2.displayName) || extractOuterAudioText(c2.languageName);
                                        if (ln) name = ln;
                                    }
                                    if (!id) {
                                        var li2 = extractOuterAudioText(c2.id) || extractOuterAudioText(c2.languageCode);
                                        if (li2) id = li2;
                                    }
                                    if (c2.isDefault === true || c2.audioIsDefault === true) isDefault = true;
                                    if ((!name || !id) && depth < 2) scanObj(c2, depth + 1);
                                }
                            }
                        }
                        if (!name || !id) {
                            try { scanObj(track, 1); } catch (_) {}
                        }
                        try {
                            if (!id) id = extractOuterAudioText(track.id) || extractOuterAudioText(track.languageCode) || '';
                        } catch (_) {}
                        if (!name) name = id || ('Track ' + (fallbackIdx + 1));
                        return { name: name, id: id, isDefault: isDefault };
                    }

                    function pollOuterYtPlayerAudioTracks() {
                        var candidates = [];
                        if (window.bravoPlayer) candidates.push(window.bravoPlayer);
                        try {
                            var mp = document.getElementById('movie_player');
                            if (mp && candidates.indexOf(mp) === -1) candidates.push(mp);
                        } catch (_) {}
                        for (var c = 0; c < candidates.length; c++) {
                            var p = candidates[c];
                            if (!p || typeof p.getAvailableAudioTracks !== 'function') continue;
                            try {
                                var tracks = p.getAvailableAudioTracks();
                                if (!Array.isArray(tracks) || tracks.length === 0) continue;
                                window.__vidtubeOuterAudioTracks = tracks;
                                var activeTrack = (typeof p.getAudioTrack === 'function') ? p.getAudioTrack() : null;
                                var activeMeta = extractOuterAudioTrackInfo(activeTrack, -1);
                                var activeRawId = (activeTrack && activeTrack.id !== undefined && activeTrack.id !== null)
                                    ? String(activeTrack.id).trim() : '';
                                var payload = [];
                                var matchedActive = false;
                                for (var i = 0; i < tracks.length; i++) {
                                    var t = tracks[i];
                                    var meta = extractOuterAudioTrackInfo(t, i);
                                    var rawId = (t && t.id !== undefined && t.id !== null) ? String(t.id).trim() : '';
                                    var isActive = (activeTrack && t === activeTrack) ||
                                        (!!activeMeta.id && !!meta.id && activeMeta.id === meta.id) ||
                                        (!!activeRawId && !!rawId && activeRawId === rawId) ||
                                        (!!activeMeta.name && !!meta.name && activeMeta.name === meta.name);
                                    if (isActive) matchedActive = true;
                                    payload.push({ index: i, name: meta.name, id: meta.id, isActive: isActive });
                                }
                                if (!matchedActive && payload.length > 0) {
                                    var defIdx = 0;
                                    for (var j = 0; j < tracks.length; j++) {
                                        if (extractOuterAudioTrackInfo(tracks[j], j).isDefault) {
                                            defIdx = j;
                                            break;
                                        }
                                    }
                                    payload[defIdx].isActive = true;
                                }
                                var vid = String(window.__bravoCurrentVideoId || '').trim();
                                var json = JSON.stringify(payload);
                                if (tracks.length > 1) {
                                    window.__vidtubeAudioTracksReceivedForVid = vid;
                                }
                                if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAudioTracksUpdated === 'function') {
                                    window.BravoPlayerBridge.onAudioTracksUpdated(vid, json);
                                }
                                return tracks.length;
                            } catch (_) {}
                        }
                        return 0;
                    }

                    function postAudioTrackPollToIframes(startPolling, resetTracks) {
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubePollAudioTracks: true,
                                videoId: String(window.__bravoCurrentVideoId || '').trim(),
                                startPolling: !!startPolling,
                                resetTracks: !!resetTracks
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                        } catch (_) {}
                    }

                    function scheduleOuterAudioTrackPolling(resetTracks) {
                        var targetVid = String(window.__bravoCurrentVideoId || '').trim();
                        if (resetTracks) {
                            window.__vidtubeOuterAudioTracks = [];
                            window.__vidtubeAudioTracksReceivedForVid = '';
                        }
                        clearOuterAudioPollTimers();
                        postAudioTrackPollToIframes(true, !!resetTracks);
                        var delays = [0, 1000, 2000, 3000, 4000, 5000];
                        for (var i = 0; i < delays.length; i++) {
                            (function(delayMs) {
                                var tid = setTimeout(function() {
                                    if (targetVid && String(window.__bravoCurrentVideoId || '').trim() !== targetVid) return;
                                    var outerCount = pollOuterYtPlayerAudioTracks();
                                    if (outerCount > 1) {
                                        clearOuterAudioPollTimers();
                                        return;
                                    }
                                    if (window.__vidtubeAudioTracksReceivedForVid !== targetVid || !targetVid) {
                                        postAudioTrackPollToIframes(false, false);
                                    }
                                }, delayMs);
                                window.__vidtubeOuterAudioPollTimers.push(tid);
                            })(delays[i]);
                        }
                    }

                    window.__vidtubeSetAudioTrack = function(index) {
                        var idx = Number(index);
                        if (!isFinite(idx) || idx < 0) return false;
                        idx = Math.floor(idx);
                        var handledOuter = false;
                        try {
                            var outerTracks = window.__vidtubeOuterAudioTracks;
                            var p = window.bravoPlayer || document.getElementById('movie_player');
                            if (p && typeof p.setAudioTrack === 'function' && Array.isArray(outerTracks) && idx < outerTracks.length && outerTracks[idx]) {
                                p.setAudioTrack(outerTracks[idx]);
                                handledOuter = true;
                                setTimeout(function() { pollOuterYtPlayerAudioTracks(); }, 250);
                                setTimeout(function() { pollOuterYtPlayerAudioTracks(); }, 750);
                            }
                        } catch (_) {}
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeSetAudioTrackCommand: true,
                                index: idx
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                }
                            }
                            return true;
                        } catch (_) {}
                        return handledOuter;
                    };

                    window.__vidtubePollAudioTracks = function() {
                        pollOuterYtPlayerAudioTracks();
                        postAudioTrackPollToIframes(false, false);
                    };

                    window.bravoSetQuality = function(level, skipSeekFlush) {
                        var nextPref = String(level || window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium').trim();
                        if (!nextPref || nextPref === 'null') nextPref = 'medium';
                        var isAuto = (nextPref === 'auto' || nextPref === 'default');
                        var storedPref = isAuto ? 'default' : nextPref;
                        window.__bravoQualityMode = isAuto ? 'auto' : 'manual';
                        window.__bravoPreferredQuality = storedPref;
                        window.__vidtubePreferredQuality = storedPref;
                        window.__vidtubeTargetQuality = storedPref;
                        if (!skipSeekFlush || isAuto) {
                            window.__vidtubeQualityEnforceVid = String(window.__bravoCurrentVideoId || '');
                            window.__vidtubeQualityEnforceCount = 0;
                        }
                        applyPreferredQualityToPlayer(window.bravoPlayer, storedPref, false, !skipSeekFlush || isAuto);
                    };

                    window.bravoSetMuted = function(muted) {
                        window.__bravoUserMuted = !!muted;
                        var p = window.bravoPlayer;
                        if (window.__bravoUserMuted) {
                            try { if (p && typeof p.mute === 'function') p.mute(); } catch (e) {}
                        } else {
                            window.enforceBravoUnmute();
                        }
                    };

                    function clearWrapperPauseCommitTimer() {
                        if (window.__vidtubePauseCommitTimer !== null && window.__vidtubePauseCommitTimer !== undefined) {
                            clearTimeout(window.__vidtubePauseCommitTimer);
                            window.__vidtubePauseCommitTimer = null;
                        }
                    }

                    function clearWrapperSwitchSafetyTimer() {
                        if (window.__vidtubeSwitchSafetyTimer !== null && window.__vidtubeSwitchSafetyTimer !== undefined) {
                            clearTimeout(window.__vidtubeSwitchSafetyTimer);
                            window.__vidtubeSwitchSafetyTimer = null;
                        }
                    }

                    // Strict if/else: set __bravoUserPaused = false FIRST, sync to iframe, then invoke playVideo/play with optional 250ms fade-in
                    window.bravoPlay = function(forcePlay) {
                        clearWrapperPauseCommitTimer();
                        window.__vidtubeFadingOutToPause = false;
                        window.__vidtubePendingSwitchFadeIn = false;
                        syncPauseFlagsToIframes(false, false);
                        var v = document.querySelector('video');
                        var curSt = -1;
                        try {
                            curSt = (window.bravoPlayer && typeof window.bravoPlayer.getPlayerState === 'function')
                                ? window.bravoPlayer.getPlayerState()
                                : -1;
                        } catch (e) {}
                        var fadeEnabled = (window.__vidtubeAudioFadeEnabled !== false) && !window.__bravoUserMuted;
                        if (!forcePlay && curSt === 1 && (!v || (!v.paused && !v.ended)) && !window.__vidtubeFadeActive) {
                            window.enforceBravoUnmute();
                            return;
                        }
                        if (fadeEnabled) {
                            if (typeof window.__vidtubeCancelFade === 'function') {
                                window.__vidtubeCancelFade(false, true);
                            } else {
                                window.__vidtubeFadeToken = (window.__vidtubeFadeToken || 0) + 1;
                                window.__vidtubeFadeActive = false;
                            }
                            if (window.__vidtubeIframeFadeReady) {
                                // Ensure YT.Player gain is at 100 while iframe <video>.volume performs the smooth fade-in
                                try {
                                    if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                        window.bravoPlayer.setVolume(100);
                                    }
                                } catch (e) {}
                                postAudioFadeCmdToIframes({
                                    __vidtubeFadeCmd: 'prepareResumeFadeIn',
                                    durationMs: 250,
                                    enabled: true
                                });
                            } else {
                                if (curSt !== 1 && window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                    try { window.bravoPlayer.setVolume(0); } catch (e) {}
                                }
                                if (typeof window.__vidtubeFadeTo === 'function') {
                                    window.__vidtubeFadeTo(1.0, 250);
                                }
                            }
                        } else {
                            if (typeof window.__vidtubeCancelFade === 'function') {
                                window.__vidtubeCancelFade(true);
                            }
                            postAudioFadeCmdToIframes({ __vidtubeFadeCmd: 'resetVolume' });
                        }
                        window.enforceBravoUnmute();
                        if (window.bravoPlayer && typeof window.bravoPlayer.playVideo === 'function') {
                            try { window.bravoPlayer.playVideo(); } catch (e) {}
                        } else {
                            try {
                                if (v && (forcePlay || v.paused)) {
                                    var pr = v.play();
                                    if (pr && pr.catch) pr.catch(function(){});
                                }
                            } catch (e) {}
                        }
                    };

                    window.bravoUserTapPlay = function() {
                        clearWrapperPauseCommitTimer();
                        window.__vidtubeFadingOutToPause = false;
                        syncPauseFlagsToIframes(false, false);
                        window.__bravoLastPlayTapMs = Date.now();
                        window.__bravoPlayTapRetry = 0;
                        window.bravoPlay(true);
                    };

                    // Set __bravoUserPaused = true FIRST, sync to iframe, then fade out over 250ms (when enabled) and pause
                    window.bravoPause = function(immediate) {
                        clearWrapperPauseCommitTimer();
                        clearQualityResumeTimers();
                        window.__vidtubeQualityResumeGuardUntil = 0;
                        syncPauseFlagsToIframes(true, false);
                        window.__bravoLastPlayTapMs = 0;
                        var curSt = -1;
                        try {
                            curSt = (window.bravoPlayer && typeof window.bravoPlayer.getPlayerState === 'function')
                                ? window.bravoPlayer.getPlayerState()
                                : -1;
                        } catch (e) {}
                        var v = document.querySelector('video');
                        var isPlayingNow = (curSt === 1 || curSt === 3) || (v && !v.paused && !v.ended);
                        var fadeEnabled = !immediate && (window.__vidtubeAudioFadeEnabled !== false) && !window.__bravoUserMuted;

                        function commitWrapperPause(resetYtVol) {
                            clearWrapperPauseCommitTimer();
                            window.__vidtubeFadingOutToPause = false;
                            if (!window.__bravoUserPaused && !window.__vidtubeUserPaused) {
                                return;
                            }
                            if (window.bravoPlayer && typeof window.bravoPlayer.pauseVideo === 'function') {
                                try { window.bravoPlayer.pauseVideo(); } catch (e) {}
                            } else {
                                try {
                                    var lv = document.querySelector('video');
                                    if (lv) lv.pause();
                                } catch (e) {}
                            }
                            if (resetYtVol) {
                                if (immediate) {
                                    try {
                                        if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                            window.bravoPlayer.setVolume(100);
                                        }
                                    } catch (e) {}
                                } else {
                                    setTimeout(function() {
                                        if (window.__bravoUserPaused && !window.__vidtubeFadeActive && !window.__vidtubePendingSwitchFadeIn) {
                                            try {
                                                if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                                    window.bravoPlayer.setVolume(100);
                                                }
                                            } catch (e) {}
                                        }
                                    }, 40);
                                }
                            }
                        }

                        if (fadeEnabled && isPlayingNow) {
                            window.__vidtubePendingSwitchFadeIn = false;
                            if (window.__vidtubeIframeFadeReady) {
                                var pauseToken = (typeof window.__vidtubeCancelFade === 'function')
                                    ? window.__vidtubeCancelFade(false, true)
                                    : (++window.__vidtubeFadeToken);
                                window.__vidtubeFadingOutToPause = true;
                                postAudioFadeCmdToIframes({
                                    __vidtubeFadeCmd: 'fadeOutAndPause',
                                    durationMs: 250,
                                    enabled: true
                                });
                                window.__vidtubePauseCommitTimer = setTimeout(function() {
                                    window.__vidtubePauseCommitTimer = null;
                                    if (pauseToken !== window.__vidtubeFadeToken) return;
                                    commitWrapperPause(false);
                                }, 265);
                            } else if (typeof window.__vidtubeFadeTo === 'function') {
                                window.__vidtubeFadingOutToPause = true;
                                window.__vidtubeFadeTo(0.0, 250, function() {
                                    commitWrapperPause(true);
                                });
                            } else {
                                commitWrapperPause(true);
                            }
                        } else {
                            if (typeof window.__vidtubeCancelFade === 'function') {
                                window.__vidtubeCancelFade(true);
                            }
                            postAudioFadeCmdToIframes({ __vidtubeFadeCmd: 'resetVolume' });
                            commitWrapperPause(true);
                        }
                    };

                    window.bravoSeekTo = function(seconds) {
                        if (window.bravoPlayer && typeof window.bravoPlayer.seekTo === 'function') {
                            try { window.bravoPlayer.seekTo(seconds, true); } catch (e) {}
                        } else {
                            try {
                                var v = document.querySelector('video');
                                if (v) v.currentTime = seconds;
                            } catch (e) {}
                        }
                    };

                    window.bravoLoadVideo = function(nextVideoId, requestId, nextQuality, startSeconds) {
                        var safeStartSec = (typeof startSeconds === 'number' && isFinite(startSeconds) && startSeconds >= 10)
                            ? Math.floor(startSeconds)
                            : 0;
                        var reqId = (typeof requestId === 'number') ? requestId : (window.__bravoActiveRequestId + 1);
                        window.__bravoActiveRequestId = reqId;
                        window.__bravoFirstFrameSentForId = -1;
                        window.__bravoCurrentVideoId = nextVideoId;
                        window.__vidtubeQualityEnforceVid = String(nextVideoId || '');
                        window.__vidtubeQualityEnforceCount = 0;
                        window.__bravoInitialPlayUnmutedForVideo = false;
                        window.__bravoFirstFrameFired = false;
                        window.__bravoUserMuted = !!window.__vidtubeShortsSlotAPreloadActive;
                        window.__bravoLastPlayTapMs = 0;
                        window.__bravoPlayTapRetry = 0;
                        window.__vidtubeAvailableLevels = [];
                        window.__vidtubeCaptionsEnabled = false;
                        window.__bravoCaptionsEnabled = false;
                                               window.__vidtubeSelectedTrack = null;
                        window.__vidtubeRequestedLanguageCode = null;
                        window.__vidtubeCaptionTracks = [];
                        window.__vidtubePendingCaptionApply = false;
                        window.__vidtubeFirstPlayingCaptionEnforced = false;
                        window.__vidtubeLiveStallRetries = 0;
                        window.__vidtubeLastLiveStatusSig = '';
                        window.__vidtubeIsAtLiveEdge = true;
                        window.__vidtubeFadingOutToPause = false;
                        clearLiveStallWatcher();
                        clearWrapperCaptionRetryTimers();
                        try {
                            if (document.documentElement) {
                                document.documentElement.classList.add('vidtube-cc-off');
                            }
                        } catch (e) {}
                        postCaptionCommandToIframes({ __vidtubeResetCaptions: true });
                        try {
                            var rfFrames = document.querySelectorAll('iframe');
                            var rfMsg = JSON.stringify({
                                __vidtubeResetFirstFrameKey: true,
                                videoId: String(nextVideoId || ''),
                                requestId: reqId
                            });
                            for (var rfi = 0; rfi < rfFrames.length; rfi++) {
                                if (rfFrames[rfi] && rfFrames[rfi].contentWindow) {
                                    rfFrames[rfi].contentWindow.postMessage(rfMsg, '*');
                                }
                            }
                        } catch (_) {}
                        clearFirstFrameWatcher();
                        clearQualityResumeTimers();
                        window.__bravoAutoRangeUnlockedForVid = '';
                        if (nextQuality && nextQuality !== 'null') {
                            var isNextAuto = (nextQuality === 'auto' || nextQuality === 'default');
                            var storedNextQ = isNextAuto ? 'default' : nextQuality;
                            window.__bravoQualityMode = isNextAuto ? 'auto' : 'manual';
                            window.__bravoPreferredQuality = storedNextQ;
                            window.__vidtubePreferredQuality = storedNextQ;
                            window.__vidtubeTargetQuality = storedNextQ;
                        }
                        if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                            window.__vidtubeSyncYtPlayerQualityStorage(window.__vidtubePreferredQuality);
                        }
                        clearWrapperPauseCommitTimer();
                        clearWrapperSwitchSafetyTimer();
                        var p = window.bravoPlayer;
                        var outgoingState = -1;
                        try {
                            outgoingState = (p && typeof p.getPlayerState === 'function') ? p.getPlayerState() : -1;
                        } catch (e) {}
                        var fadeEnabled = (window.__vidtubeAudioFadeEnabled !== false);
                        var isOutgoingPlaying = (outgoingState === 1);
                        var didSwitch = false;

                        function executeVideoSwitch() {
                            if (didSwitch || window.__bravoActiveRequestId !== reqId) return;
                            didSwitch = true;
                            clearWrapperSwitchSafetyTimer();
                            clearWrapperPauseCommitTimer();
                            // Cancel any lingering outgoing wrapper fade timer so it can never overwrite the new video's volume
                            if (typeof window.__vidtubeCancelFade === 'function') {
                                window.__vidtubeCancelFade(false, true);
                            }
                            // Briefly set __bravoInternalAllowPause = true to silence outgoing video's audio cleanly
                            syncPauseFlagsToIframes(false, true);
                            if (p && typeof p.pauseVideo === 'function') {
                                try { p.pauseVideo(); } catch (e) {}
                            }
                            if (fadeEnabled) {
                                window.__vidtubePendingSwitchFadeIn = true;
                                window.__vidtubePendingSwitchFadeInMs = 250;
                                postAudioFadeCmdToIframes({
                                    __vidtubeFadeCmd: 'armSwitchFadeIn',
                                    durationMs: 250,
                                    enabled: true
                                });
                                if (!window.__vidtubeIframeFadeReady && p && typeof p.setVolume === 'function') {
                                    try { p.setVolume(0); } catch (e) {}
                                } else if (window.__vidtubeIframeFadeReady && p && typeof p.setVolume === 'function') {
                                    try { p.setVolume(100); } catch (e) {}
                                }
                            } else {
                                window.__vidtubePendingSwitchFadeIn = false;
                                if (typeof window.__vidtubeCancelFade === 'function') {
                                    window.__vidtubeCancelFade(true);
                                }
                                postAudioFadeCmdToIframes({ __vidtubeFadeCmd: 'resetVolume' });
                            }
                            // Reset __bravoInternalAllowPause = false right before loading the new video
                            syncPauseFlagsToIframes(false, false);
                            if (p && typeof p.loadVideoById === 'function') {
                                window.__vidtubePipExitQualityLocked = false;
                                var pref = window.__vidtubePreferredQuality || window.__bravoPreferredQuality || 'medium';
                                var isLoadAuto = (window.__bravoQualityMode === 'auto' || pref === 'default' || pref === 'auto');
                                var initialSuggested = isLoadAuto ? 'default' : ((pref === 'max_available') ? 'highres' : pref);
                                // Pre-sync yt-player-quality inside the inner iframe BEFORE loadVideoById so YouTube fetches
                                // segment 0 directly at 360p/target without starting in high-res and restarting mid-playback.
                                try {
                                    var qFrames = document.querySelectorAll('iframe');
                                    var unlockMsg = JSON.stringify({ __vidtubeSetPipExitQualityLock: false });
                                    var syncMsg = JSON.stringify({
                                        __vidtubeSyncQualityStorage: true,
                                        level: isLoadAuto ? 'default' : pref
                                    });
                                    for (var qi = 0; qi < qFrames.length; qi++) {
                                        if (qFrames[qi] && qFrames[qi].contentWindow) {
                                            qFrames[qi].contentWindow.postMessage(unlockMsg, '*');
                                            qFrames[qi].contentWindow.postMessage(syncMsg, '*');
                                        }
                                    }
                                } catch (_) {}
                                var loadOpts = {
                                    videoId: nextVideoId,
                                    suggestedQuality: initialSuggested
                                };
                                if (safeStartSec >= 10) {
                                    loadOpts.startSeconds = safeStartSec;
                                }
                                p.loadVideoById(loadOpts);
                                // Apply quality clamp cleanly ONCE (no duplicate back-to-back calls)
                                applyPreferredQualityToPlayer(p, isLoadAuto ? 'default' : pref, false, true);
                                window.__vidtubeSetCaptions(false);
                                window.enforceBravoUnmute();
                                startFirstFrameWatcher();
                                scheduleOuterAudioTrackPolling(true);
                            }
                        }

                        if (fadeEnabled && isOutgoingPlaying && typeof window.__vidtubeFadeTo === 'function') {
                            window.__vidtubeSwitchSafetyTimer = setTimeout(executeVideoSwitch, 75);
                            window.__vidtubeFadeTo(0.0, 60, executeVideoSwitch);
                        } else {
                            executeVideoSwitch();
                        }
                    };

                    window.bravoLoadVideoById = function(nextVideoId, nextQuality, requestId, startSeconds) {
                        window.bravoLoadVideo(nextVideoId, requestId, nextQuality, startSeconds);
                    };

                    window.bravoRecoverVideoSurface = function() {
                        try {
                            window.dispatchEvent(new Event('resize'));
                        } catch (e) {}
                    };

                    window.onYouTubeIframeAPIReady = function() {
                        var hasInitialVideo = !!(window.__bravoCurrentVideoId && String(window.__bravoCurrentVideoId).trim().length > 0);
                        var playerConfig = {
                            width: '100%',
                            height: '100%',
                            host: 'https://www.youtube-nocookie.com',
                            playerVars: {
                                $initialStartVarLine
                                autoplay: hasInitialVideo ? 1 : 0,
                                mute: 0,
                                controls: 0,
                                fs: 0,
                                cc_load_policy: 0,
                                iv_load_policy: 3,
                                playsinline: 1,
                                rel: 0,
                                modestbranding: 1,
                                origin: 'https://www.youtube.com'
                            },
                            events: {
                                onReady: function(event) {
                                    window.__bravoPlayerReady = true;
                                    syncPauseFlagsToIframes(false, false);
                                    syncMaxAudioToIframes(window.__vidtubeMaxAudioEnabled);
                                    syncAudioFadeToIframes(window.__vidtubeAudioFadeEnabled);
                                    if (!window.__bravoCurrentVideoId) {
                                        // Pre-warmed empty shell: report ready immediately without auto-playing
                                        if (window.BravoPlayerBridge) {
                                            window.BravoPlayerBridge.onPlayerReady();
                                        }
                                        return;
                                    }
                                    if (window.__vidtubeAudioFadeEnabled && window.__vidtubePendingSwitchFadeIn) {
                                        postAudioFadeCmdToIframes({
                                            __vidtubeFadeCmd: 'armSwitchFadeIn',
                                            durationMs: 250,
                                            enabled: true
                                        });
                                        if (!window.__vidtubeIframeFadeReady && event.target && typeof event.target.setVolume === 'function') {
                                            try { event.target.setVolume(0); } catch (e) {}
                                        }
                                    }
                                    try {
                                        window.enforceBravoUnmute();
                                        reportAvailableQualities(event.target);
                                        reportActiveVideoMetadata(event.target);
                                        detectAndReportLiveStatus(event.target);
                                        if (window.__vidtubePipExitQualityLocked !== true) {
                                            if (window.__bravoQualityMode !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'default'
                                            ) {
                                                applyPreferredQualityToPlayer(event.target, window.__vidtubePreferredQuality, false, true);
                                            } else {
                                                applyPreferredQualityToPlayer(event.target, 'default', false, true);
                                            }
                                        }
                                        if (window.__bravoPlaybackRate && window.__bravoPlaybackRate !== 1.0 && !window.__vidtubeIsLive) {
                                            event.target.setPlaybackRate(window.__bravoPlaybackRate);
                                        }
                                        window.__vidtubeSetCaptions(
                                            window.__vidtubeCaptionsEnabled,
                                            window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                        );
                                        // Avoid redundant playVideo() when autoplay:1 is already buffering/playing (prevents millisecond double-start)
                                        var readyStateNow = (typeof event.target.getPlayerState === 'function') ? event.target.getPlayerState() : -1;
                                        if (readyStateNow !== 1 && readyStateNow !== 3) {
                                            event.target.playVideo();
                                        }
                                        startFirstFrameWatcher();
                                        scheduleOuterAudioTrackPolling(true);
                                        if (window.__vidtubeIsLive) {
                                            startLiveStallWatcher();
                                        }
                                    } catch (e) {}
                                    if (window.BravoPlayerBridge) {
                                        window.BravoPlayerBridge.onPlayerReady();
                                    }
                                },
                                onApiChange: function(event) {
                                    var targetP = (event && event.target) ? event.target : window.bravoPlayer;
                                    refreshWrapperCaptionTracks(targetP);
                                    window.__vidtubeSetCaptions(
                                        window.__vidtubeCaptionsEnabled,
                                        window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                    );
                                    scheduleOuterAudioTrackPolling(false);
                                },
                                onStateChange: function(event) {
                                    if (event.data === 1 || event.data === 3 || event.data === 5) {
                                        if (event.data === 1 || event.data === 3) {
                                            syncPauseFlagsToIframes(false, false);
                                        }
                                        reportActiveVideoMetadata(event.target);
                                        detectAndReportLiveStatus(event.target);
                                        var availNow = getAvailableQualityLevelsList(event.target);
                                        if (availNow.length > 0) {
                                            reportAvailableQualities(event.target);
                                            if (window.__vidtubePipExitQualityLocked !== true &&
                                                window.__bravoQualityMode !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'default' &&
                                                (event.data === 5 || event.data === 3)
                                            ) {
                                                var targetPrePlay = resolveEffectiveYtQualityLevel(event.target, window.__vidtubePreferredQuality);
                                                var curPrePlay = (typeof event.target.getPlaybackQuality === 'function') ? String(event.target.getPlaybackQuality() || '').trim() : '';
                                                if (targetPrePlay !== 'default' && curPrePlay !== targetPrePlay) {
                                                    applyPreferredQualityToPlayer(event.target, window.__vidtubePreferredQuality, false, false);
                                                }
                                            }
                                        }
                                    }
                                    if (event.data === 1) {
                                        clearLiveStallWatcher();
                                        window.__vidtubeLiveStallRetries = 0;
                                    } else if ((event.data === 3 || event.data === -1) && window.__vidtubeIsLive && !window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                        startLiveStallWatcher();
                                    } else if (event.data === 2 || event.data === 0) {
                                        clearLiveStallWatcher();
                                    }
                                    if ((event.data === 2 || event.data === 5 || event.data === 3) &&
                                        Date.now() < window.__vidtubeQualityResumeGuardUntil &&
                                        !window.__vidtubeUserPaused && !window.__bravoUserPaused
                                    ) {
                                        if (event.data === 2 || event.data === 5) {
                                            try { event.target.playVideo(); } catch (e) {}
                                            setTimeout(function() {
                                                if (!window.__vidtubeUserPaused && !window.__bravoUserPaused && window.bravoPlay) {
                                                    window.bravoPlay();
                                                }
                                            }, 80);
                                            return;
                                        }
                                    }
                                    // Do NOT hammer playVideo() outside the quality/mode switch guard window:
                                    // JS-triggered pauses are already blocked by HTMLMediaElement.prototype.pause,
                                    // so a state 2 pause here means Chromium natively yielded Android AudioFocus to another app.
                                    if (window.BravoPlayerBridge) {
                                        window.BravoPlayerBridge.onStateChanged(event.data);
                                    }
                                    if (event.data === 1) {
                                        if (window.__vidtubeAudioFadeEnabled && window.__vidtubePendingSwitchFadeIn && !window.__bravoUserMuted) {
                                            window.__vidtubePendingSwitchFadeIn = false;
                                            if (!window.__vidtubeIframeFadeReady && typeof window.__vidtubeFadeTo === 'function') {
                                                window.__vidtubeFadeTo(1.0, 250);
                                            } else if (window.__vidtubeIframeFadeReady && event.target && typeof event.target.setVolume === 'function') {
                                                try { event.target.setVolume(100); } catch (e) {}
                                            }
                                        }
                                        window.enforceBravoUnmute();
                                        startFirstFrameWatcher();
                                        try {
                                            var wdVid = String(window.__bravoCurrentVideoId || '');
                                            if (typeof window.__vidtubeScheduleDecoderWatchdog === 'function') {
                                                window.__vidtubeScheduleDecoderWatchdog(wdVid);
                                            }
                                            var wdFrames = document.querySelectorAll('iframe');
                                            var wdMsg = JSON.stringify({
                                                __vidtubeTriggerDecoderWatchdog: true,
                                                videoId: wdVid
                                            });
                                            for (var wi = 0; wi < wdFrames.length; wi++) {
                                                if (wdFrames[wi] && wdFrames[wi].contentWindow) {
                                                    wdFrames[wi].contentWindow.postMessage(wdMsg, '*');
                                                }
                                            }
                                        } catch (_) {}
                                        scheduleOuterAudioTrackPolling(false);
                                        reportAvailableQualities(event.target);
                                        reportActiveVideoMetadata(event.target);
                                        detectAndReportLiveStatus(event.target);
                                        if (!window.__bravoInitialPlayUnmutedForVideo) {
                                            window.__bravoInitialPlayUnmutedForVideo = true;
                                            var activeVid = String(window.__bravoCurrentVideoId || '');
                                            if (window.__vidtubeQualityEnforceVid !== activeVid) {
                                                window.__vidtubeQualityEnforceVid = activeVid;
                                                window.__vidtubeQualityEnforceCount = 0;
                                            }
                                            if (window.__vidtubePipExitQualityLocked !== true &&
                                                window.__bravoQualityMode !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'auto' &&
                                                window.__vidtubePreferredQuality !== 'default'
                                            ) {
                                                var targetPlayQ = resolveEffectiveYtQualityLevel(event.target, window.__vidtubePreferredQuality);
                                                var curPlayQ = (typeof event.target.getPlaybackQuality === 'function') ? String(event.target.getPlaybackQuality() || '').trim() : '';
                                                if (targetPlayQ !== 'default' && curPlayQ && curPlayQ !== 'unknown' && curPlayQ !== targetPlayQ) {
                                                    window.__vidtubeQualityEnforceCount += 1;
                                                    applyPreferredQualityToPlayer(event.target, window.__vidtubePreferredQuality, false, false);
                                                }
                                            }
                                        }
                                        refreshWrapperCaptionTracks(event.target);
                                        if (!window.__vidtubeFirstPlayingCaptionEnforced) {
                                            window.__vidtubeFirstPlayingCaptionEnforced = true;
                                            var enforceVideoId = window.__bravoCurrentVideoId;
                                            window.__vidtubeSetCaptions(
                                                window.__vidtubeCaptionsEnabled,
                                                window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                            );
                                            setTimeout(function() {
                                                if (window.__bravoCurrentVideoId !== enforceVideoId) return;
                                                refreshWrapperCaptionTracks(event.target);
                                                window.__vidtubeSetCaptions(
                                                    window.__vidtubeCaptionsEnabled,
                                                    window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                                );
                                            }, 600);
                                        }
                                        try {
                                            var curQ = event.target.getPlaybackQuality();
                                            if (curQ && window.BravoPlayerBridge) {
                                                window.BravoPlayerBridge.onQualityChanged(mapYtQualityBadge(curQ));
                                            }
                                        } catch (e) {}
                                    }
                                },
                                onPlaybackQualityChange: function(event) {
                                    var targetP = (event && event.target) ? event.target : window.bravoPlayer;
                                    reportAvailableQualities(targetP);
                                    var reportedLevel = (event && event.data) ? String(event.data).trim() : '';
                                    if (window.__vidtubePipExitQualityLocked !== true &&
                                        window.__bravoQualityMode !== 'auto' &&
                                        reportedLevel &&
                                        window.__vidtubePreferredQuality !== 'auto' &&
                                        window.__vidtubePreferredQuality !== 'default'
                                    ) {
                                        var activeVid = String(window.__bravoCurrentVideoId || '');
                                        if (window.__vidtubeQualityEnforceVid !== activeVid) {
                                            window.__vidtubeQualityEnforceVid = activeVid;
                                            window.__vidtubeQualityEnforceCount = 0;
                                        }
                                        var resolvedTarget = resolveEffectiveYtQualityLevel(targetP, window.__vidtubePreferredQuality);
                                        if (resolvedTarget !== 'default' && reportedLevel !== resolvedTarget && window.__vidtubeQualityEnforceCount < 6) {
                                            window.__vidtubeQualityEnforceCount += 1;
                                            applyPreferredQualityToPlayer(targetP, window.__vidtubePreferredQuality, false, false);
                                        }
                                    }
                                    if (window.BravoPlayerBridge && reportedLevel) {
                                        window.BravoPlayerBridge.onQualityChanged(mapYtQualityBadge(reportedLevel));
                                    }
                                },
                                onError: function(event) {
                                    clearFirstFrameWatcher();
                                    clearLiveStallWatcher();
                                    clearWrapperPauseCommitTimer();
                                    clearWrapperSwitchSafetyTimer();
                                    window.__vidtubePendingSwitchFadeIn = false;
                                    if (typeof window.__vidtubeCancelFade === 'function') {
                                        window.__vidtubeCancelFade(true);
                                    }
                                    postAudioFadeCmdToIframes({ __vidtubeFadeCmd: 'resetVolume' });
                                    var code = (event && typeof event.data === 'number') ? event.data : -1;
                                    if (window.__bravoCurrentVideoId && window.BravoPlayerBridge) {
                                        window.BravoPlayerBridge.onPlayerError(code);
                                    }
                                }
                            }
                        };
                        if (hasInitialVideo) {
                            playerConfig.videoId = window.__bravoCurrentVideoId;
                        }
                        window.bravoPlayer = new YT.Player('player', playerConfig);
                    };
                </script>
                <script src="https://www.youtube.com/iframe_api" async></script>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Synchronizes Kotlin's active [NativePlayerUiState.selectedQuality] into the live player WebView
     * once the player is ready or whenever `selectedQuality` or `videoId` changes.
     */
    fun syncSelectedQualityToActivePlayer() {
        val webView = playerWebView ?: return
        val current = _state.value
        if (current.stream == null || (!isIframeShellLoaded && !isDirectWatchFallbackActive)) return
        // Skip redundant JS quality command while a new video is still transitioning/loading
        // (commitPendingWebViewLoad already passes the exact target quality for the new load).
        if (!current.isVideoReadyForDisplay) return
        // Preserve locked PiP / screen-lock quality until a new video or manual quality change
        if (exitingFromPip || isScreenLockQualityLocked || isScreenLockedState) {
            return
        }
        // Never overwrite an active 144p Data Saver clamp (including Music session initial load)
        if (isDataSaverStepDownActive) {
            return
        }
        val targetYtLevel = mapOptionToYtQuality(current.selectedQuality)
        val quotedLevel = JSONObject.quote(targetYtLevel)
        if (!webView.userExplicitlyPaused) {
            qualitySwitchResumeGuardUntilMs = System.currentTimeMillis() + 2_200L
        }
        webView.evaluateJavascript(
            """
            (function() {
                var targetQ = $quotedLevel;
                var isAuto = (targetQ === 'auto' || targetQ === 'default');
                var storedQ = isAuto ? 'default' : targetQ;
                var wasAlreadyAuto = (window.__bravoQualityMode === 'auto' && (window.__vidtubePreferredQuality === 'default' || window.__vidtubePreferredQuality === 'auto'));
                window.__bravoQualityMode = isAuto ? 'auto' : 'manual';
                window.__vidtubePreferredQuality = storedQ;
                window.__vidtubeTargetQuality = storedQ;
                window.__bravoPreferredQuality = storedQ;
                if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                    window.__vidtubeSyncYtPlayerQualityStorage(storedQ);
                }
                if (typeof window.bravoSetQuality === 'function') {
                    if (isAuto) {
                        if (!wasAlreadyAuto) {
                            window.bravoSetQuality('default', true);
                        }
                    } else {
                        window.bravoSetQuality(storedQ, true);
                    }
                }
            })();
            """.trimIndent(),
            null
        )
    }

    fun triggerBoundedResumeCheck(delaysJsArray: String = "[200, 600]") {
        val webView = playerWebView ?: return
        if (webView.userExplicitlyPaused) return
        internalAllowPause = false
        qualitySwitchResumeGuardUntilMs = System.currentTimeMillis() + 2_200L
        webView.isPlayerSessionActive = true
        webView.ensureAwakeAndVisible()
        webView.evaluateJavascript(
            """
            (function() {
                if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                if (typeof window.bravoTriggerBoundedResume === 'function') {
                    window.bravoTriggerBoundedResume($delaysJsArray);
                } else if (typeof window.bravoPlay === 'function') {
                    window.bravoPlay();
                }
            })();
            """.trimIndent(),
            null
        )
    }

    fun selectQuality(context: Context, option: YouTubeQualityOption, coolEcoMode: Boolean) {
        ensurePrefsLoaded(context)
        val current = _state.value
        val stream = current.stream ?: return
        val tabId = current.activeTabId ?: return
        val isAudioOnly = option == YouTubeQualityOption.AUDIO_ONLY
        val qualityBadge = when {
            isAudioOnly -> "Audio"
            option == YouTubeQualityOption.MAX_AVAILABLE -> {
                val highest = YouTubeQualityOption.resolveHighestReportedOption(current.availableYtQualityLevels)
                if (highest != null) "Max (${highest.shortBadge})" else "Max"
            }
            else -> option.shortBadge
        }

        if (!isAudioOnly) {
            // Keep manual quality selection scoped strictly to the current video (do not persist across future videos)
            lastNonAudioQuality = option
        }

        // Respect explicit user quality selection without letting a prior data-saver snapshot overwrite it
        exitingFromPip = false
        pipExitResumeGuardUntilMs = 0L
        isScreenLockQualityLocked = false
        isScreenLockedState = false
        syncQualityLockToWebView()
        cancelPendingForegroundQualityRestore()
        isDataSaverStepDownActive = false
        savedForegroundMode = null
        savedForegroundQuality = null
        savedForegroundOption = null

        val webView = playerWebView
        val wasUserPaused = webView?.userExplicitlyPaused == true
        if (!wasUserPaused) {
            internalAllowPause = false
            qualitySwitchResumeGuardUntilMs = System.currentTimeMillis() + 2_200L
            webView?.apply {
                isPlayerSessionActive = true
                userExplicitlyPaused = false
                updateMediaPlayingState(true)
                ensureAwakeAndVisible()
            }
        }

        _state.value = current.copy(
            selectedQuality = option,
            isAudioOnlyMode = isAudioOnly,
            isBackgroundDataSaverActive = false,
            resolvedQualityBadge = qualityBadge,
            isPlaying = if (!wasUserPaused) true else current.isPlaying
        )

        val levelJs = JSONObject.quote(mapOptionToYtQuality(option))
        if (currentLoadedVideoId == stream.videoId && (isIframeShellLoaded || isDirectWatchFallbackActive)) {
            webView?.evaluateJavascript(
                """
                (function() {
                    window.__vidtubeSilentQualityRestoreUntilMs = Date.now() + 4000;
                    if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                        window.__bravoInternalAllowPause = false;
                        window.__vidtubeInternalSwitch = false;
                    }
                    if (window.bravoSetQuality) {
                        window.bravoSetQuality($levelJs, true);
                    }
                })();
                """.trimIndent(),
                null
            )
            if (!wasUserPaused) {
                               if (isAudioOnly && _state.value.nativeBackgroundAudioEnabled && !current.isLive) {
                    tryActivateNativeBackgroundAudio(context)
                } else {
                    if (!isAudioOnly && (NativeBackgroundAudioPlayer.isActive || _state.value.isNativeBackgroundAudioActive)) {
                        handBackFromNativeAudioToChromium(resumePlaying = !wasUserPaused)
                    }
                    if (isAudioOnly) {
                        triggerBoundedResumeCheck("[200, 600]")
                    }
                }
 syncForegroundService(isPlaying = true)
            }
        } else {
            playExtractedStream(context, tabId, stream, coolEcoMode, overrideQuality = option)
        }
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        _state.value = _state.value.copy(isMuted = nextMuted)
                if (NativeBackgroundAudioPlayer.isActive) {
            NativeBackgroundAudioPlayer.setVolume(if (nextMuted) 0f else 1f)
            return
        }

        playerWebView?.evaluateJavascript(
            "if (window.bravoSetMuted) window.bravoSetMuted($nextMuted);",
            null
        )
    }

    fun toggleCaptions() {
        val current = _state.value
        val nextCaptions = !current.captionsEnabled
        setCaptionsEnabled(
            enabled = nextCaptions,
            languageCode = current.activeCaptionLanguageCode
        )
    }

    fun setCaptionsEnabled(enabled: Boolean, languageCode: String? = null) {
        val current = _state.value
        val resolvedLang = if (enabled) {
            languageCode?.takeIf { it.isNotBlank() }
                ?: current.activeCaptionLanguageCode
                ?: current.availableCaptionTracks.firstOrNull { it.isDefault }?.languageCode
                ?: current.availableCaptionTracks.firstOrNull()?.languageCode
        } else {
            null
        }
        _state.value = current.copy(
            captionsEnabled = enabled,
            activeCaptionLanguageCode = resolvedLang
        )
        val langJs = resolvedLang?.let { JSONObject.quote(it) } ?: "null"
        playerWebView?.evaluateJavascript(
            """
            (function() {
                if (typeof window.__vidtubeSetCaptions === 'function') {
                    window.__vidtubeSetCaptions($enabled, $langJs);
                } else if (typeof window.bravoSetCaptions === 'function') {
                    window.bravoSetCaptions($enabled, $langJs);
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Switches the active multi-language audio track inside the single `BackgroundAwareWebView`
     * via `window.__vidtubeSetAudioTrack(index)`, preserving playback state seamlessly.
     */
    fun selectAudioTrack(index: Int) {
        val current = _state.value
        if (index < 0 || current.availableAudioTracks.none { it.index == index }) return
        val updatedTracks = current.availableAudioTracks.map { track ->
            track.copy(isActive = track.index == index)
        }
        _state.value = current.copy(availableAudioTracks = updatedTracks)
        playerWebView?.evaluateJavascript(
            """
            (function() {
                if (typeof window.__vidtubeSetAudioTrack === 'function') {
                    window.__vidtubeSetAudioTrack($index);
                } else {
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({ __vidtubeSetAudioTrackCommand: true, index: $index });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Requests a fresh non-intrusive poll of `movie_player.getAvailableAudioTracks()`.
     */
    fun refreshAudioTracks() {
        playerWebView?.evaluateJavascript(
            """
            (function() {
                if (typeof window.__vidtubePollAudioTracks === 'function') {
                    window.__vidtubePollAudioTracks();
                } else {
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({ __vidtubePollAudioTracks: true });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Non-destructively toggles High-Quality Audio (Max Bitrate) and immediately syncs
     * `window.__vidtubeMaxAudioEnabled` into the player WebView and embedded iframe
     * without interrupting active playback or detaching the WebView.
     */
    fun toggleMaxAudioQuality(context: Context) {
        ensurePrefsLoaded(context)
        val current = _state.value
        val nextEnabled = !current.maxAudioQualityEnabled
        prefs?.edit()?.putBoolean(KEY_MAX_AUDIO_QUALITY, nextEnabled)?.apply()
        val baseTier = current.activeAudioTierBadge
            .removeSuffix(" • Max")
            .takeIf { it.isNotBlank() && it != "Standard Audio" }
            ?: "Opus 48kHz"
        val updatedAudioBadge = if (nextEnabled) {
            "$baseTier • Max"
        } else {
            baseTier
        }
        _state.value = current.copy(
            maxAudioQualityEnabled = nextEnabled,
            activeAudioTierBadge = updatedAudioBadge
        )
        playerWebView?.evaluateJavascript(
            """
            (function() {
                window.__vidtubeMaxAudioEnabled = $nextEnabled;
                if (typeof window.bravoSetMaxAudioEnabled === 'function') {
                    window.bravoSetMaxAudioEnabled($nextEnabled);
                } else {
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeSyncMaxAudio: true,
                            maxAudioEnabled: $nextEnabled
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Immediately updates and persists the Smooth Audio Fade preference (`audio_fade_enabled`)
     * and syncs `window.__vidtubeAudioFadeEnabled` into the active player WebView and iframe
     * without restarting or interrupting playback.
     */
    fun setAudioFadeEnabled(context: Context, enabled: Boolean) {
        ensurePrefsLoaded(context)
        prefs?.edit()?.putBoolean(KEY_AUDIO_FADE_ENABLED, enabled)?.apply()
        val current = _state.value
        if (current.audioFadeEnabled != enabled) {
            _state.value = current.copy(audioFadeEnabled = enabled)
        }
        playerWebView?.evaluateJavascript(
            """
            (function() {
                window.__vidtubeAudioFadeEnabled = $enabled;
                if (!$enabled && typeof window.__vidtubeCancelFade === 'function') {
                    window.__vidtubeCancelFade(true);
                }
                if (typeof window.bravoSetAudioFadeEnabled === 'function') {
                    window.bravoSetAudioFadeEnabled($enabled);
                } else {
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeSyncAudioFade: true,
                            enabled: $enabled
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                }
            })();
            """.trimIndent(),
            null
        )
    }

    fun toggleAudioFade(context: Context) {
        ensurePrefsLoaded(context)
        setAudioFadeEnabled(context, !_state.value.audioFadeEnabled)
    }

    /**
     * Immediately updates and persists the Background Data Saver (144p) preference
     * (`background_data_saver_enabled`) and reconciles active playback without audio glitches.
     */
    fun setBackgroundDataSaverEnabled(context: Context, enabled: Boolean) {
        ensurePrefsLoaded(context)
        prefs?.edit()?.putBoolean(KEY_BACKGROUND_DATA_SAVER_ENABLED, enabled)?.apply()
        val current = _state.value
        if (current.backgroundDataSaverEnabled != enabled) {
            _state.value = current.copy(backgroundDataSaverEnabled = enabled)
        }
        if (!isScreenLockedState && !isDeviceScreenOffOrLocked(context)) {
            isScreenLockQualityLocked = false
            syncQualityLockToWebView()
        }
        reconcileBackgroundDataSaver()
    }

    private fun cancelPendingForegroundQualityRestore() {
        pendingForegroundQualityRestoreRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingForegroundQualityRestoreRunnable = null
    }

    private fun cancelPendingResumeSurfaceResize() {
        pendingResumeSurfaceResizeRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingResumeSurfaceResizeRunnable = null
    }

    /**
     * Called by [com.example.MainActivity] on true background (`onStop()` when not in PiP and
     * not changing configurations) and foreground return (`onStart()` / `onResume()` / PiP).
     * Never triggers 144p step-down while watching in Picture-in-Picture mode, and defers
     * foreground quality restore by 600ms so it never competes with Chromium re-attaching
     * the hardware video surface during the app-open animation.
     */
    fun notifyTrueBackgroundStateChanged(inTrueBackground: Boolean) {
        if (inTrueBackground && (isScreenLockedState || isDeviceScreenOffOrLocked())) {
            // Screen locked while playing: NEVER step down to 144p Data Saver.
            onScreenLocked()
            return
        }
        if (isCurrentlyInPipMode || exitingFromPip || isScreenLockQualityLocked || isScreenLockedState) {
            // Never trigger 144p Background Data Saver or foreground quality restore when
            // entering, inside, or exiting PiP, or across screen lock/unlock.
            isTrueBackgroundForDataSaver = false
            cancelPendingForegroundQualityRestore()
            pendingInitialDataSaverRequestId = -1L
            return
        }
        if (isTrueBackgroundForDataSaver == inTrueBackground) return
        isTrueBackgroundForDataSaver = inTrueBackground
        reconcileBackgroundDataSaver(deferForegroundRestore = !inTrueBackground)
        val currentState = _state.value
        if (inTrueBackground) {
            if (currentState.nativeBackgroundAudioEnabled &&
                currentState.isPlaying &&
                !currentState.isLive &&
                !isCurrentlyInPipMode &&
                playerWebView?.userExplicitlyPaused != true
            ) {
                appContext?.let { tryActivateNativeBackgroundAudio(it) }
            }
        } else if (NativeBackgroundAudioPlayer.isActive || currentState.isNativeBackgroundAudioActive) {
            if (!currentState.isAudioOnlyMode) {
                handBackFromNativeAudioToChromium(resumePlaying = currentState.isPlaying)
            }
        }
    }
    private fun shouldActivateBackgroundDataSaver(
        stateSnapshot: NativePlayerUiState = _state.value
    ): Boolean {
        if (isCurrentlyInPipMode || exitingFromPip) return false
        if (!activeSessionIsMusic &&
            (isScreenLockedState || isScreenLockQualityLocked || isDeviceScreenOffOrLocked())
        ) {
            return false
        }
        if (!stateSnapshot.backgroundDataSaverEnabled) return false
        val stream = stateSnapshot.stream ?: return false
        if (stateSnapshot.isLive || stream.isLive) return false
        if (stateSnapshot.isAudioOnlyMode) return false
        // NEVER step down to 144p on a normal foreground non-Music video launch
        if (!isTrueBackgroundForDataSaver && !activeSessionIsMusic) return false
        return isTrueBackgroundForDataSaver || activeSessionIsMusic
    }

    private fun computeForegroundQualityBadge(stateSnapshot: NativePlayerUiState): String {
        return when {
            stateSnapshot.isAudioOnlyMode -> "Audio"
            stateSnapshot.selectedQuality == YouTubeQualityOption.MAX_AVAILABLE -> {
                val highest = YouTubeQualityOption.resolveHighestReportedOption(stateSnapshot.availableYtQualityLevels)
                if (highest != null) "Max (${highest.shortBadge})" else "Max"
            }
            stateSnapshot.selectedQuality == YouTubeQualityOption.AUTO -> {
                if (stateSnapshot.resolvedQualityBadge.startsWith("Auto") &&
                    !stateSnapshot.resolvedQualityBadge.contains("144p")
                ) {
                    stateSnapshot.resolvedQualityBadge
                } else {
                    "Auto"
                }
            }
            else -> stateSnapshot.selectedQuality.shortBadge
        }
    }

    private fun executeDeferredForegroundQualityRestore() {
        pendingForegroundQualityRestoreRunnable = null
        if (exitingFromPip || isScreenLockedState || isScreenLockQualityLocked) return
        val current = _state.value
        if (current.stream == null) return
        if (shouldActivateBackgroundDataSaver(current)) return
        if (!isDataSaverStepDownActive && !current.isBackgroundDataSaverActive) return

        val restoreMode = savedForegroundMode
            ?: if (current.selectedQuality == YouTubeQualityOption.AUTO) "auto" else "manual"
        val restoreQuality = savedForegroundQuality
            ?: mapOptionToYtQuality(savedForegroundOption ?: current.selectedQuality)
        isDataSaverStepDownActive = false
        pendingInitialDataSaverRequestId = -1L
        savedForegroundMode = null
        savedForegroundQuality = null
        savedForegroundOption = null
        _state.value = current.copy(
            isBackgroundDataSaverActive = false,
            resolvedQualityBadge = computeForegroundQualityBadge(current)
        )
        restoreForegroundQualityInWebView(
            restoreMode = restoreMode,
            restoreQuality = restoreQuality,
            flushBuffer = false
        )
    }

    private fun reconcileBackgroundDataSaver(deferForegroundRestore: Boolean = false) {
        val current = _state.value
        if (current.stream == null) {
            cancelPendingForegroundQualityRestore()
            pendingInitialDataSaverRequestId = -1L
            if (isDataSaverStepDownActive || current.isBackgroundDataSaverActive) {
                isDataSaverStepDownActive = false
                savedForegroundMode = null
                savedForegroundQuality = null
                savedForegroundOption = null
                if (current.isBackgroundDataSaverActive) {
                    _state.value = current.copy(isBackgroundDataSaverActive = false)
                }
            }
            return
        }
        if (exitingFromPip || isScreenLockedState || isScreenLockQualityLocked) {
            cancelPendingForegroundQualityRestore()
            pendingInitialDataSaverRequestId = -1L
            return
        }

        val shouldStepDown = shouldActivateBackgroundDataSaver(current)
        if (shouldStepDown) {
            cancelPendingForegroundQualityRestore()
            if (!isDataSaverStepDownActive) {
                savedForegroundOption = current.selectedQuality
                savedForegroundMode = if (current.selectedQuality == YouTubeQualityOption.AUTO) "auto" else "manual"
                savedForegroundQuality = mapOptionToYtQuality(current.selectedQuality)
                isDataSaverStepDownActive = true
                if (!current.isBackgroundDataSaverActive) {
                    _state.value = current.copy(isBackgroundDataSaverActive = true)
                }
                pendingInitialDataSaverRequestId = -1L
                applySilentDataSaverStepDownInWebView()
            } else if (!current.isBackgroundDataSaverActive) {
                _state.value = current.copy(isBackgroundDataSaverActive = true)
            }
        } else if (isDataSaverStepDownActive || current.isBackgroundDataSaverActive) {
            pendingInitialDataSaverRequestId = -1L
            cancelPendingForegroundQualityRestore()
            if (deferForegroundRestore) {
                val restoreRunnable = Runnable {
                    executeDeferredForegroundQualityRestore()
                }
                pendingForegroundQualityRestoreRunnable = restoreRunnable
                mainHandler.postDelayed(restoreRunnable, FOREGROUND_QUALITY_RESTORE_DELAY_MS)
            } else {
                executeDeferredForegroundQualityRestore()
            }
        }
    }

    /**
     * Silently steps video quality down to `144p` (`tiny`) in both embed IFrame and `#movie_player`
     * kiosk modes WITHOUT calling `seekTo(...)`, without clobbering user pause state, and without
     * touching Max Audio Quality or overwriting the user's saved foreground preference.
     */
    private fun applySilentDataSaverStepDownInWebView() {
        if (isCurrentlyInPipMode ||
            exitingFromPip ||
            isScreenLockedState ||
            isScreenLockQualityLocked ||
            isDeviceScreenOffOrLocked()
        ) return
        if (!isTrueBackgroundForDataSaver && !activeSessionIsMusic) return
        val webView = playerWebView ?: return
        if (!isIframeShellLoaded && !isDirectWatchFallbackActive) return
        if (currentLoadedVideoId.isBlank()) return
        webView.evaluateJavascript(
            """
            (function() {
                try {
                    window.__vidtubeSilentQualityRestoreUntilMs = Date.now() + 4000;
                    window.__bravoQualityMode = 'manual';
                    window.__vidtubePreferredQuality = 'tiny';
                    window.__bravoPreferredQuality = 'tiny';
                    window.__vidtubeTargetQuality = 'tiny';
                    window.__bravoAutoRangeUnlockedForVid = '';
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeApplyQualityLock: true,
                            level: 'tiny',
                            allowSeekFlush: false,
                            resetEnforceCount: false,
                            silentRestoreMs: 4000
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                    var p = window.bravoPlayer || document.getElementById('movie_player');
                    if (p) {
                        if (typeof p.setPlaybackQualityRange === 'function') {
                            p.setPlaybackQualityRange('tiny', 'tiny');
                        }
                        if (typeof p.setPlaybackQuality === 'function') {
                            p.setPlaybackQuality('tiny');
                        }
                    }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Restores the snapshotted foreground quality (`auto` full range unlock or `manual` target)
     * in both embed IFrame and `#movie_player` kiosk modes WITHOUT calling `seekTo(...)` when
     * `flushBuffer == false` and without clobbering user pause state.
     */
    private fun restoreForegroundQualityInWebView(
        restoreMode: String?,
        restoreQuality: String,
        flushBuffer: Boolean = false
    ) {
        if (exitingFromPip || isScreenLockedState || isScreenLockQualityLocked) return
        val webView = playerWebView ?: return
        if (!isIframeShellLoaded && !isDirectWatchFallbackActive) return
        if (currentLoadedVideoId.isBlank()) return
        val isAuto = restoreMode == "auto" ||
            restoreQuality.equals("default", ignoreCase = true) ||
            restoreQuality.equals("auto", ignoreCase = true)
        val targetLevel = if (isAuto) "default" else restoreQuality
        val quotedTarget = JSONObject.quote(targetLevel)
        val silentWindowMs = 4000
        webView.evaluateJavascript(
            """
            (function() {
                try {
                    var isAuto = $isAuto;
                    var targetQ = $quotedTarget;
                    window.__vidtubeSilentQualityRestoreUntilMs = Date.now() + $silentWindowMs;
                    window.__bravoQualityMode = isAuto ? 'auto' : 'manual';
                    window.__vidtubePreferredQuality = targetQ;
                    window.__bravoPreferredQuality = targetQ;
                    window.__vidtubeTargetQuality = targetQ;
                    if (typeof window.__vidtubeSyncYtPlayerQualityStorage === 'function') {
                        try { window.__vidtubeSyncYtPlayerQualityStorage(targetQ); } catch (_) {}
                    }
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeApplyQualityLock: true,
                            level: targetQ,
                            allowSeekFlush: false,
                            resetEnforceCount: false,
                            silentRestoreMs: $silentWindowMs
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                            }
                        }
                    } catch (_) {}
                    var p = window.bravoPlayer || document.getElementById('movie_player');
                    if (!p) return;
                    var avail = [];
                    try {
                        if (typeof p.getAvailableQualityLevels === 'function') {
                            var raw = p.getAvailableQualityLevels();
                            if (Array.isArray(raw)) {
                                for (var i = 0; i < raw.length; i++) {
                                    var lv = String(raw[i] || '').trim();
                                    if (lv && lv !== 'auto' && lv !== 'default' && avail.indexOf(lv) === -1) {
                                        avail.push(lv);
                                    }
                                }
                            }
                        }
                    } catch (_) {}
                    var lowest = avail.length > 0 ? avail[avail.length - 1] : 'tiny';
                    var highest = avail.length > 0 ? avail[0] : 'highres';
                    if (isAuto) {
                        window.__bravoAutoRangeUnlockedForVid = String(window.__bravoCurrentVideoId || '');
                        if (typeof p.setPlaybackQualityRange === 'function') {
                            p.setPlaybackQualityRange(lowest, highest);
                        }
                        if (typeof p.setPlaybackQuality === 'function') {
                            p.setPlaybackQuality('default');
                        }
                    } else {
                        window.__bravoAutoRangeUnlockedForVid = '';
                        var resolved = targetQ;
                        if (targetQ === 'max_available') {
                            resolved = highest;
                        } else if (typeof resolveEffectiveYtQualityLevel === 'function') {
                            resolved = resolveEffectiveYtQualityLevel(p, targetQ);
                        } else if (typeof resolveDirectWatchQualityLevel === 'function') {
                            resolved = resolveDirectWatchQualityLevel(avail, targetQ);
                        }
                        if (typeof p.setPlaybackQualityRange === 'function') {
                            p.setPlaybackQualityRange(resolved, resolved);
                        }
                        if (typeof p.setPlaybackQuality === 'function') {
                            p.setPlaybackQuality(resolved);
                        }
                    }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }
        fun setNativeBackgroundAudioEnabled(context: Context, enabled: Boolean) {
        ensurePrefsLoaded(context)
        prefs?.edit()?.putBoolean(KEY_NATIVE_BG_AUDIO_ENABLED, enabled)?.apply()
        val current = _state.value
        if (current.nativeBackgroundAudioEnabled != enabled) {
            _state.value = current.copy(nativeBackgroundAudioEnabled = enabled)
        }
        if (enabled) {
            if (current.isAudioOnlyMode && !current.isLive && current.stream != null) {
                tryActivateNativeBackgroundAudio(context)
            }
        } else if (NativeBackgroundAudioPlayer.isActive || current.isNativeBackgroundAudioActive) {
            handBackFromNativeAudioToChromium(resumePlaying = current.isPlaying, noticeMessage = null)
        }
    }

    fun toggleNativeBackgroundAudio(context: Context) {
        ensurePrefsLoaded(context)
        setNativeBackgroundAudioEnabled(context, !_state.value.nativeBackgroundAudioEnabled)
    }

    private fun tryActivateNativeBackgroundAudio(context: Context) {
        val current = _state.value
        val vid = current.videoId ?: return
        if (!current.nativeBackgroundAudioEnabled || current.isLive || current.stream == null) return
        if (NativeBackgroundAudioPlayer.isActive && NativeBackgroundAudioPlayer.activeVideoId == vid) return
        if (playerWebView?.userExplicitlyPaused == true) return

        nativeBgAudioJob?.cancel()
        val requestIdAtStart = currentPlaybackRequestId
        val startPosMs = _progressState.value.positionMs.coerceAtLeast(0L)

        nativeBgAudioJob = engineScope.launch {
            when (val result = YouTubeStreamExtractor.extractBestAudioStream(vid)) {
                is YouTubeStreamExtractor.AudioStreamExtractionResult.Success -> {
                    val latest = _state.value
                    if (requestIdAtStart != currentPlaybackRequestId || latest.videoId != vid) return@launch
                    if (!latest.nativeBackgroundAudioEnabled || latest.isLive) return@launch
                    if (!isTrueBackgroundForDataSaver && !latest.isAudioOnlyMode) return@launch
                    if (playerWebView?.userExplicitlyPaused == true) return@launch

                    val latestPosMs = _progressState.value.positionMs.coerceAtLeast(startPosMs)
                    // Silently pause Chromium WebView without marking userExplicitlyPaused
                    internalAllowPause = true
                    playerWebView?.evaluateJavascript(
                        """
                        (function() {
                            window.__bravoInternalAllowPause = true;
                            window.__vidtubeInternalSwitch = true;
                            try {
                                if (window.bravoPlayer && typeof window.bravoPlayer.pauseVideo === 'function') {
                                    window.bravoPlayer.pauseVideo();
                                } else {
                                    var v = document.querySelector('video');
                                    if (v) v.pause();
                                }
                            } catch (_) {}
                        })();
                        """.trimIndent(),
                        null
                    )

                    _state.value = latest.copy(
                        isNativeBackgroundAudioActive = true,
                        activeAudioTierBadge = result.stream.label,
                        isPlaying = true,
                        isBuffering = false
                    )
                    onStatusNoticeListener?.invoke("Native Audio Active (${result.stream.label})")

                    NativeBackgroundAudioPlayer.start(
                        context = context,
                        videoId = vid,
                        stream = result.stream,
                        startPositionMs = latestPosMs,
                        playbackSpeed = latest.playbackSpeed,
                        isMuted = latest.isMuted,
                        onStateChanged = { playing, buffering ->
                            if (requestIdAtStart != currentPlaybackRequestId) return@start
                            val st = _state.value
                            if (st.isPlaying != playing || st.isBuffering != buffering) {
                                _state.value = st.copy(isPlaying = playing, isBuffering = buffering)
                                syncForegroundService(isPlaying = playing)
                            }
                        },
                        onEnded = {
                            if (requestIdAtStart != currentPlaybackRequestId) return@start
                            NativeBackgroundAudioPlayer.stopAndRelease()
                            _state.value = _state.value.copy(
                                isNativeBackgroundAudioActive = false,
                                isPlaying = false,
                                isBuffering = false
                            )
                            val endedVid = _state.value.videoId ?: currentLoadedVideoId
                            if (endedVid.isNotBlank()) {
                                WatchProgressStore.removeProgress(endedVid)
                            }
                            val handledBySleep = SleepTimerManager.onVideoEndedReached()
                            if (!handledBySleep) {
                                val didAdvance = onVideoEndedListener?.invoke() ?: tryAutoPlayNextCandidateOnMain()
                                if (!didAdvance) {
                                    _state.value = _state.value.copy(isVideoEnded = true)
                                    syncForegroundService(isPlaying = false)
                                }
                            }
                        },
                        onFallbackToChromium = { resumePosMs, notice ->
                            if (requestIdAtStart != currentPlaybackRequestId) return@start
                            handBackFromNativeAudioToChromium(
                                resumePlaying = playerWebView?.userExplicitlyPaused != true,
                                overridePositionMs = resumePosMs,
                                noticeMessage = notice
                            )
                        }
                    )
                }

                is YouTubeStreamExtractor.AudioStreamExtractionResult.Blocked -> {
                    if (requestIdAtStart == currentPlaybackRequestId) {
                        onStatusNoticeListener?.invoke(result.reason)
                    }
                }

                is YouTubeStreamExtractor.AudioStreamExtractionResult.Unavailable -> {
                    if (requestIdAtStart == currentPlaybackRequestId) {
                        onStatusNoticeListener?.invoke(result.reason)
                    }
                }
            }
        }
    }

    private fun handBackFromNativeAudioToChromium(
        resumePlaying: Boolean,
        overridePositionMs: Long? = null,
        noticeMessage: String? = null
    ) {
        nativeBgAudioJob?.cancel()
        val lastPosMs = overridePositionMs ?: NativeBackgroundAudioPlayer.stopAndRelease()
        if (overridePositionMs != null) {
            NativeBackgroundAudioPlayer.stopAndRelease()
        }
        val current = _state.value
        val restoredBadge = if (current.maxAudioQualityEnabled) "Opus 48kHz • Max" else "Standard Audio"
        _state.value = current.copy(
            isNativeBackgroundAudioActive = false,
            activeAudioTierBadge = restoredBadge
        )
        internalAllowPause = false
        val targetSec = (lastPosMs.coerceAtLeast(0L) / 1000.0)
        playerWebView?.let { wv ->
            if (resumePlaying && !wv.userExplicitlyPaused) {
                wv.isPlayerSessionActive = true
                wv.ensureAwakeAndVisible()
                wv.evaluateJavascript(
                    """
                    (function() {
                        window.__bravoUserPaused = false;
                        window.__vidtubeUserPaused = false;
                        window.__bravoInternalAllowPause = false;
                        window.__vidtubeInternalSwitch = false;
                        if (typeof window.bravoSeekTo === 'function' && $targetSec > 0.5) {
                            window.bravoSeekTo($targetSec);
                        }
                        if (typeof window.bravoPlay === 'function') {
                            window.bravoPlay(true);
                        }
                    })();
                    """.trimIndent(),
                    null
                )
                syncForegroundService(isPlaying = true)
            } else if (targetSec > 0.5) {
                wv.evaluateJavascript(
                    "if (typeof window.bravoSeekTo === 'function') window.bravoSeekTo($targetSec);",
                    null
                )
            }
        }
        if (!noticeMessage.isNullOrBlank()) {
            onStatusNoticeListener?.invoke(noticeMessage)
        }
    }


    fun setAmbientModeEnabled(context: Context, enabled: Boolean) {
        ensurePrefsLoaded(context)
        prefs?.edit()?.putBoolean(KEY_AMBIENT_MODE_ENABLED, enabled)?.apply()
        val current = _state.value
        if (current.ambientModeEnabled != enabled) {
            _state.value = current.copy(ambientModeEnabled = enabled)
        }
    }
    fun setAmbientSamplingActive(active: Boolean) {
        playerWebView?.evaluateJavascript(
            """
            (function() {
                window.__vidtubeAmbientActive = $active;
                try {
                    var frames = document.querySelectorAll('iframe');
                    var msg = JSON.stringify({ __vidtubeSetAmbientActive: $active });
                    for (var i = 0; i < frames.length; i++) {
                        if (frames[i] && frames[i].contentWindow) {
                            frames[i].contentWindow.postMessage(msg, '*');
                        }
                    }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }


    fun toggleAmbientMode(context: Context) {
        ensurePrefsLoaded(context)
        setAmbientModeEnabled(context, !_state.value.ambientModeEnabled)
    }


    fun setPlayerGesturesEnabled(context: Context, enabled: Boolean) {
        ensurePrefsLoaded(context)
        prefs?.edit()?.putBoolean(KEY_PLAYER_GESTURES_ENABLED, enabled)?.apply()
        val current = _state.value
        if (current.playerGesturesEnabled != enabled) {
            _state.value = current.copy(playerGesturesEnabled = enabled)
        }
        if (!enabled) {
            endTemporarySpeedBoost()
        }
    }

    private fun applyPlaybackRateInWebView(rate: Float) {
        val clampedRate = ((rate.coerceIn(0.25f, 3.0f) * 20f).roundToInt() / 20f)
        playerWebView?.evaluateJavascript(
            """
            (function() {
                try {
                    var r = $clampedRate;
                    window.__bravoPlaybackRate = r;
                    if (r <= 2.0) {
                        if (window.bravoPlayer && typeof window.bravoPlayer.setPlaybackRate === 'function') {
                            window.bravoPlayer.setPlaybackRate(r);
                        }
                        var mp = document.getElementById('movie_player');
                        if (mp && typeof mp.setPlaybackRate === 'function') {
                            mp.setPlaybackRate(r);
                        }
                    }
                    var v = document.querySelector('video');
                    if (v) v.playbackRate = r;
                    var frames = document.querySelectorAll('iframe');
                    var msg = JSON.stringify({ __vidtubeSetPlaybackRate: true, rate: r });
                    for (var i = 0; i < frames.length; i++) {
                        if (frames[i] && frames[i].contentWindow) {
                            frames[i].contentWindow.postMessage(msg, '*');
                        }
                    }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Temporarily overrides playback speed (e.g., Hold-for-2x) on non-Live videos without
     * modifying the user's persisted Speed pill selection.
     */
    fun startTemporarySpeedBoost(boostRate: Float = 2.0f): Boolean {
        val current = _state.value
        if (current.stream == null || current.isLive || current.stream.isLive || !current.isPlaying) {
            return false
        }
        if (!isTempSpeedBoostActive) {
            savedRateBeforeTempBoost = current.playbackSpeed
            isTempSpeedBoostActive = true
        }
        applyPlaybackRateInWebView(boostRate)
        return true
    }

    /**
     * Immediately restores the user's saved playback speed when Hold-for-2x ends or cancels.
     */
    fun endTemporarySpeedBoost() {
        if (!isTempSpeedBoostActive) return
        val restoreRate = savedRateBeforeTempBoost ?: _state.value.playbackSpeed
        isTempSpeedBoostActive = false
        savedRateBeforeTempBoost = null
        applyPlaybackRateInWebView(restoreRate)
    }

    fun cycleOrSelectPlaybackSpeed(speed: Float? = null) {
        isTempSpeedBoostActive = false
        savedRateBeforeTempBoost = null
        val currentSpeed = _state.value.playbackSpeed
        val rawNext = speed ?: run {
            val idx = playbackSpeeds.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.05f }
            playbackSpeeds[(idx + 1) % playbackSpeeds.size]
        }
        val nextSpeed = ((rawNext.coerceIn(0.25f, 3.0f) * 20f).roundToInt() / 20f)
        _state.value = _state.value.copy(playbackSpeed = nextSpeed)
                if (NativeBackgroundAudioPlayer.isActive) {
            NativeBackgroundAudioPlayer.setPlaybackSpeed(nextSpeed)
        }
        applyPlaybackRateInWebView(nextSpeed)
    }

    /**
     * Explicit user-tap Play / Pause command (unified across portrait, fullscreen, mini-player, and notification).
     * - On Play tap: sets `internalAllowPause = false`, `userExplicitlyPaused = false`, immediately calls
     *   `playerWebView.ensureAwakeAndVisible()`, sets `window.__bravoUserPaused = false`, and invokes `window.bravoPlay()`.
     * - On Pause tap: sets `userExplicitlyPaused = true`, `window.__bravoUserPaused = true` FIRST, and invokes `window.bravoPause()`.
     */
    fun togglePlayPause() {
        val currentlyPlaying = _state.value.isPlaying
        if (currentlyPlaying) {
            endTemporarySpeedBoost()
        }
        val webView = playerWebView ?: return
              if (NativeBackgroundAudioPlayer.isActive) {
            if (currentlyPlaying) {
                flushWatchProgress(force = true)
                webView.userExplicitlyPaused = true
                NativeBackgroundAudioPlayer.pause()
                _state.value = _state.value.copy(isPlaying = false)
                syncForegroundService(isPlaying = false)
            } else {
                SleepTimerManager.onUserManualPlaybackResumed()
                webView.userExplicitlyPaused = false
                NativeBackgroundAudioPlayer.play()
                _state.value = _state.value.copy(isPlaying = true, isVideoEnded = false)
                syncForegroundService(isPlaying = true)
            }
            return
        }
        if (currentlyPlaying) {
            flushWatchProgress(force = true)
            clearMidPlaybackBufferingOnMain()
            webView.userExplicitlyPaused = true
            qualitySwitchResumeGuardUntilMs = 0L
            pipExitResumeGuardUntilMs = 0L
            _state.value = _state.value.copy(isPlaying = false)
            webView.evaluateJavascript(
                """
                (function() {
                    window.__bravoUserPaused = true;
                    window.__vidtubeUserPaused = true;
                    if (window.bravoPause) window.bravoPause();
                })();
                """.trimIndent(),
                null
            )
            syncForegroundService(isPlaying = false)
        } else {
            if (_state.value.isVideoEnded && !_state.value.isLive) {
                SleepTimerManager.onUserManualPlaybackResumed()
                replayCurrentFromStart()
                return
            }
            SleepTimerManager.onUserManualPlaybackResumed()
            internalAllowPause = false
            webView.isPlayerSessionActive = true
            webView.userExplicitlyPaused = false
            webView.ensureAwakeAndVisible()
                        lastObservedPositionMs = -1L
            lastPositionAdvancedAtMs = SystemClock.elapsedRealtime()
            _state.value = _state.value.copy(isPlaying = true, isVideoEnded = false)
            webView.evaluateJavascript(
                """
                (function() {
                    window.__bravoUserPaused = false;
                    window.__vidtubeUserPaused = false;
                    window.__bravoInternalAllowPause = false;
                    window.__vidtubeInternalSwitch = false;
                    window.__bravoLastPlayTapMs = Date.now();
                    window.__bravoPlayTapRetry = 0;
                    if (window.bravoUserTapPlay) {
                        window.bravoUserTapPlay();
                    } else if (window.bravoPlay) {
                        window.bravoPlay(true);
                    }
                })();
                """.trimIndent(),
                null
            )
            syncForegroundService(isPlaying = true)
        }
    }

    private fun ensureSleepTimerHooksBound() {
        SleepTimerManager.onApplyAudioVolume = { fraction ->
            setSleepTimerVolume(fraction)
        }
        SleepTimerManager.onRestoreAudioVolume = {
            restoreSleepTimerVolume()
        }
        SleepTimerManager.onPausePlaybackForSleepTimer = {
            pauseForSleepTimer()
        }
    }

    fun setSleepTimerVolume(fraction: Float) {
        if (_state.value.isMuted) return
        val webView = playerWebView ?: return
        val clamped = fraction.coerceIn(0f, 1f)
        val ytVol = (clamped * 100f).roundToInt().coerceIn(0, 100)
        val js = """
            (function() {
                try {
                    var iframes = document.querySelectorAll('iframe');
                    for (var i = 0; i < iframes.length; i++) {
                        try {
                            if (iframes[i].contentWindow) {
                                iframes[i].contentWindow.postMessage({ __vidtubeFadeCmd: 'snapVolume', volume: $clamped }, '*');
                            }
                        } catch (_) {}
                    }
                    var v = document.querySelector('video');
                    if (v) {
                        try { v.volume = $clamped; } catch (_) {}
                    }
                    if (!window.__vidtubeIframeFadeReady && window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                        try { window.bravoPlayer.setVolume($ytVol); } catch (_) {}
                    }
                } catch (_) {}
            })();
        """.trimIndent()
        mainHandler.post {
            runCatching { webView.evaluateJavascript(js, null) }
        }
    }

    fun restoreSleepTimerVolume() {
        if (_state.value.isMuted) return
        val webView = playerWebView ?: return
        val js = """
            (function() {
                try {
                    var iframes = document.querySelectorAll('iframe');
                    for (var i = 0; i < iframes.length; i++) {
                        try {
                            if (iframes[i].contentWindow) {
                                iframes[i].contentWindow.postMessage({ __vidtubeFadeCmd: 'resetVolume' }, '*');
                            }
                        } catch (_) {}
                    }
                    var v = document.querySelector('video');
                    if (v) {
                        try { v.volume = 1.0; } catch (_) {}
                    }
                    if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                        try { window.bravoPlayer.setVolume(100); } catch (_) {}
                    }
                } catch (_) {}
            })();
        """.trimIndent()
        mainHandler.post {
            runCatching { webView.evaluateJavascript(js, null) }
        }
    }

    fun pauseForSleepTimer() {
        mainHandler.post {
            endTemporarySpeedBoost()
            val webView = playerWebView
            flushWatchProgress(force = true)
            clearMidPlaybackBufferingOnMain()
            qualitySwitchResumeGuardUntilMs = 0L
            pipExitResumeGuardUntilMs = 0L
            webView?.userExplicitlyPaused = true
            _state.value = _state.value.copy(isPlaying = false, isBuffering = false)
            if (webView != null) {
                val restoreAfterPause = !_state.value.isMuted
                val js = """
                    (function() {
                        try {
                            window.__bravoUserPaused = true;
                            window.__vidtubeUserPaused = true;
                            if (window.bravoPause) {
                                window.bravoPause(true);
                            } else if (window.bravoPlayer && typeof window.bravoPlayer.pauseVideo === 'function') {
                                window.bravoPlayer.pauseVideo();
                            } else {
                                var v = document.querySelector('video');
                                if (v) v.pause();
                            }
                            if ($restoreAfterPause) {
                                setTimeout(function() {
                                    try {
                                        var iframes = document.querySelectorAll('iframe');
                                        for (var i = 0; i < iframes.length; i++) {
                                            try {
                                                if (iframes[i].contentWindow) {
                                                    iframes[i].contentWindow.postMessage({ __vidtubeFadeCmd: 'resetVolume' }, '*');
                                                }
                                            } catch (_) {}
                                        }
                                        var lv = document.querySelector('video');
                                        if (lv) lv.volume = 1.0;
                                        if (window.bravoPlayer && typeof window.bravoPlayer.setVolume === 'function') {
                                            window.bravoPlayer.setVolume(100);
                                        }
                                    } catch (_) {}
                                }, 90);
                            }
                        } catch (_) {}
                    })();
                """.trimIndent()
                runCatching { webView.evaluateJavascript(js, null) }
                val title = _state.value.stream?.title.orEmpty()
                webView.androidMediaBridge?.onMediaStateChanged(false, title)
            }
            syncForegroundService(isPlaying = false)
        }
    }

    fun seekByDeltaMs(deltaMs: Long) {
        val current = _state.value
        val currentProgress = _progressState.value
        val currentPos = currentProgress.positionMs
        val minMs = if (current.isLive) {
            (currentProgress.liveDvrStartSeconds * 1000.0).toLong().coerceAtLeast(0L)
        } else {
            0L
        }
        val maxMs = if (current.isLive && currentProgress.liveEdgeSeconds > 0.0) {
            (currentProgress.liveEdgeSeconds * 1000.0).toLong().coerceAtLeast(minMs)
        } else {
            currentProgress.durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE
        }
        val targetMs = (currentPos + deltaMs).coerceIn(minMs, maxMs)
        if (current.isLive) {
            if (maxMs > 0L && deltaMs > 0L && (maxMs - targetMs) <= 10_000L) {
                seekToLiveEdge()
            } else {
                val nowWallMs = SystemClock.elapsedRealtime()
                liveSeekToEdgeGraceUntilMs = 0L
                liveDvrSeekPendingUntilMs = nowWallMs + 2_000L
                _progressState.value = currentProgress.copy(positionMs = targetMs)
                if (deltaMs < 0L) {
                    _state.value = current.copy(isAtLiveEdge = false)
                }
                val deltaSec = deltaMs / 1000.0
                val targetSec = targetMs / 1000.0
                val reqId = currentPlaybackRequestId
                playerWebView?.evaluateJavascript(
                    """
                    (function() {
                        window.__vidtubeIsAtLiveEdge = false;
                        var dispatchedToIframe = false;
                        try {
                            var frames = document.querySelectorAll('iframe');
                            var msg = JSON.stringify({
                                __vidtubeLiveSeekCommand: true,
                                toLiveEdge: false,
                                deltaSeconds: $deltaSec,
                                targetSeconds: $targetSec,
                                requestId: $reqId
                            });
                            for (var i = 0; i < frames.length; i++) {
                                if (frames[i] && frames[i].contentWindow) {
                                    frames[i].contentWindow.postMessage(msg, '*');
                                    dispatchedToIframe = true;
                                }
                            }
                        } catch (_) {}
                        if (!dispatchedToIframe) {
                            if (typeof window.__vidtubeExecuteLiveSeek === 'function') {
                                window.__vidtubeExecuteLiveSeek({
                                    toLiveEdge: false,
                                    deltaSeconds: $deltaSec,
                                    targetSeconds: $targetSec,
                                    requestId: $reqId
                                });
                            } else if (typeof window.bravoSeekTo === 'function') {
                                window.bravoSeekTo($targetSec);
                            }
                        }
                    })();
                    """.trimIndent(),
                    null
                )
            }
        } else {
            seekToMs(targetMs)
        }
    }

    fun seekToMs(positionMs: Long) {
        liveSeekToEdgeGraceUntilMs = 0L
        val clampedMs = positionMs.coerceAtLeast(0L)
        val targetSec = clampedMs / 1000.0
        _progressState.value = _progressState.value.copy(positionMs = clampedMs)
        if (!_state.value.isLive && _state.value.isVideoEnded) {
            _state.value = _state.value.copy(isVideoEnded = false)
        }
                if (NativeBackgroundAudioPlayer.isActive) {
            NativeBackgroundAudioPlayer.seekTo(clampedMs)
            return
        }

        if (_state.value.isLive) {
            liveDvrSeekPendingUntilMs = SystemClock.elapsedRealtime() + 2_000L
            _state.value = _state.value.copy(isAtLiveEdge = false)
            val reqId = currentPlaybackRequestId
            playerWebView?.evaluateJavascript(
                """
                (function() {
                    window.__vidtubeIsAtLiveEdge = false;
                    var dispatchedToIframe = false;
                    try {
                        var frames = document.querySelectorAll('iframe');
                        var msg = JSON.stringify({
                            __vidtubeLiveSeekCommand: true,
                            toLiveEdge: false,
                            targetSeconds: $targetSec,
                            requestId: $reqId
                        });
                        for (var i = 0; i < frames.length; i++) {
                            if (frames[i] && frames[i].contentWindow) {
                                frames[i].contentWindow.postMessage(msg, '*');
                                dispatchedToIframe = true;
                            }
                        }
                    } catch (_) {}
                    if (!dispatchedToIframe && typeof window.bravoSeekTo === 'function') {
                        window.bravoSeekTo($targetSec);
                    }
                })();
                """.trimIndent(),
                null
            )
            return
        }
        playerWebView?.evaluateJavascript(
            "if (window.bravoSeekTo) window.bravoSeekTo($targetSec);",
            null
        )
    }

    /**
     * Seeks the currently loaded non-Live track back to 0 and resumes playback directly
     * without reloading the WebView or resetting Watch/Music session state (Repeat One).
     */
    fun replayCurrentFromStart(): Boolean {
        val current = _state.value
        if (current.stream == null || current.isLive) return false
        val targetRate = if (isTempSpeedBoostActive) 2.0f else current.playbackSpeed
        val webView = playerWebView ?: return false
        pendingStartSecondsForRequest = 0
        pendingKioskSeekSeconds = 0
        internalAllowPause = false
        webView.isPlayerSessionActive = true
        webView.userExplicitlyPaused = false
        webView.ensureAwakeAndVisible()
        _progressState.value = _progressState.value.copy(positionMs = 0L)
                    lastObservedPositionMs = -1L
            lastPositionAdvancedAtMs = SystemClock.elapsedRealtime()
        _state.value = _state.value.copy(isPlaying = true, isVideoEnded = false)
        webView.evaluateJavascript(
            """
            (function() {
                window.__vidtubeShortsSlotAPreloadActive = false;
                window.__bravoUserMuted = false;
                window.__bravoUserPaused = false;
                window.__vidtubeUserPaused = false;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                window.__bravoPlaybackRate = $targetRate;
                if (window.bravoSetMuted) window.bravoSetMuted(false);
                if (window.bravoSeekTo) window.bravoSeekTo(0);
                try {
                    if (window.bravoPlayer && typeof window.bravoPlayer.setPlaybackRate === 'function') {
                        window.bravoPlayer.setPlaybackRate($targetRate);
                    }
                    var v = document.querySelector('video');
                    if (v) v.playbackRate = $targetRate;
                } catch (_) {}
                if (window.bravoUserTapPlay) {
                    window.bravoUserTapPlay();
                } else if (window.bravoPlay) {
                    window.bravoPlay(true);
                }
            })();
            """.trimIndent(),
            null
        )
        syncForegroundService(isPlaying = true, overrideTitle = current.stream.title)
        return true
    }

    /**
     * Toggles fullscreen with a 1000ms transition guard (`isTransitioningFullscreen = true`),
     * keeps `isPlayerSessionActive = true`, and wakes the player WebView via `ensureAwakeAndVisible()`.
     */
    fun setFullscreen(fullscreen: Boolean) {
        if (_state.value.isFullscreen == fullscreen) return
        isTransitioningFullscreen = true
        mainHandler.removeCallbacks(clearFullscreenGuardRunnable)
        mainHandler.postDelayed(clearFullscreenGuardRunnable, FULLSCREEN_TRANSITION_GUARD_MS)
        playerWebView?.let { wv ->
            if (_state.value.stream != null || _state.value.isExtracting) {
                wv.isPlayerSessionActive = true
            }
            wv.ensureAwakeAndVisible()
        }
        _state.value = _state.value.copy(isFullscreen = fullscreen)
        schedulePostFullscreenTransitionWakes()
    }

    /**
     * Polls `player.getCurrentTime()`, `player.getDuration()`, and live play/pause state
     * via JS -> `BravoPlayerBridge.onProgressWithState` every 500ms while in the foreground.
     */
    fun refreshProgressIfPlayingInForeground() {
        if (isHostInBackground || _state.value.stream == null) return
                if (NativeBackgroundAudioPlayer.isActive) {
            val pos = NativeBackgroundAudioPlayer.getCurrentPositionMs()
            val dur = NativeBackgroundAudioPlayer.getDurationMs().takeIf { it > 0L }
                ?: _progressState.value.durationMs
            val buf = NativeBackgroundAudioPlayer.getBufferedPositionMs().coerceIn(pos, dur.coerceAtLeast(pos))
            _progressState.value = _progressState.value.copy(
                positionMs = pos,
                durationMs = dur,
                bufferedMs = buf
            )
            if (NativeBackgroundAudioPlayer.isPlayingNow()) {
                flushWatchProgress(force = false)
            }
            return
        }
        val expectedReqId = currentPlaybackRequestId
        playerWebView?.evaluateJavascript(
            """
            (function() {
                var activeReqId = (typeof window.__bravoActiveRequestId === 'number') ? window.__bravoActiveRequestId : $expectedReqId;
                if (activeReqId !== $expectedReqId) return;
                if (!window.__bravoUserMuted) {
                    if (window.enforceBravoUnmute) window.enforceBravoUnmute();
                }
                var cur = 0;
                var dur = 0;
                var playing = false;
                var matchesTarget = true;
                var loadedFrac = -1;
                var v = document.querySelector('video');
                if (window.bravoPlayer && typeof window.bravoPlayer.getCurrentTime === 'function') {
                    try {
                        if (typeof reportActiveVideoMetadata === 'function') {
                            reportActiveVideoMetadata(window.bravoPlayer);
                        }
                        if (typeof detectAndReportLiveStatus === 'function') {
                            detectAndReportLiveStatus(window.bravoPlayer);
                        }
                        if (typeof window.bravoPlayer.getVideoData === 'function') {
                            var d = window.bravoPlayer.getVideoData();
                            if (d && d.video_id && window.__bravoCurrentVideoId) {
                                matchesTarget = (String(d.video_id) === String(window.__bravoCurrentVideoId));
                            }
                        }
                        cur = window.bravoPlayer.getCurrentTime() || 0;
                        dur = window.bravoPlayer.getDuration() || 0;
                        var st = (typeof window.bravoPlayer.getPlayerState === 'function') ? window.bravoPlayer.getPlayerState() : -1;
                        playing = (st === 1) && !window.__bravoUserPaused && !window.__vidtubeUserPaused && !window.__vidtubeFadingOutToPause;
                                            if (st === 3 && !window.__bravoUserPaused && !window.__vidtubeUserPaused && window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onVideoBufferingEvent === 'function') {
                            window.BravoPlayerBridge.onVideoBufferingEvent(true);
                        }
                            if (typeof window.bravoPlayer.getVideoLoadedFraction === 'function') {
                            loadedFrac = window.bravoPlayer.getVideoLoadedFraction();
                        }
                    } catch (e) {}
                } else if (v) {
                    if (window.__bravoExpectedVideoId) {
                        var s = String(location.search || '');
                        var h = String(location.href || '');
                        matchesTarget = s.indexOf('v=' + window.__bravoExpectedVideoId) !== -1 || h.indexOf(window.__bravoExpectedVideoId) !== -1;
                    }
                    cur = v.currentTime || 0;
                    dur = v.duration || 0;
                    playing = !v.paused && !v.ended && !window.__bravoUserPaused && !window.__vidtubeUserPaused && !window.__vidtubeFadingOutToPause;
                                        if (v.buffered && v.buffered.length > 0 && dur > 0 && isFinite(dur)) {
                        var bufEnd = 0;
                        for (var bi = 0; bi < v.buffered.length; bi++) {
                            if (v.buffered.start(bi) <= cur + 0.5 && v.buffered.end(bi) >= bufEnd) {
                                bufEnd = v.buffered.end(bi);
                            }
                        }
                        if (bufEnd <= 0) bufEnd = v.buffered.end(v.buffered.length - 1);
                        loadedFrac = Math.max(0, Math.min(1, bufEnd / dur));
                    }
                }
                if (matchesTarget && window.BravoPlayerBridge) {
                    window.BravoPlayerBridge.onProgressWithState(cur, dur, playing, activeReqId);
                                        if (isFinite(loadedFrac) && loadedFrac >= 0 && typeof window.BravoPlayerBridge.onBufferedFractionChanged === 'function') {
                        window.BravoPlayerBridge.onBufferedFractionChanged(loadedFrac, activeReqId);
                    }
                }
                if (matchesTarget && (window.__vidtubeIsLive === true || ${_state.value.isLive || _state.value.stream?.isLive == true})) {
                    var queriedIframe = false;
                    try {
                        var lFrames = document.querySelectorAll('iframe');
                        var lMsg = JSON.stringify({
                            __vidtubeQueryLiveProgress: true,
                            requestId: activeReqId,
                            videoId: String(window.__bravoCurrentVideoId || '')
                        });
                        for (var li = 0; li < lFrames.length; li++) {
                            if (lFrames[li] && lFrames[li].contentWindow) {
                                lFrames[li].contentWindow.postMessage(lMsg, '*');
                                queriedIframe = true;
                            }
                        }
                    } catch (_) {}
                    if (!queriedIframe && typeof window.__vidtubeReportInnerLiveProgress === 'function') {
                        window.__vidtubeReportInnerLiveProgress(activeReqId, String(window.__bravoCurrentVideoId || ''));
                    }
                }
            })();
            """.trimIndent(),
            null
        )
    }

    /**
     * Notifies the underlying [BackgroundAwareWebView] when the host app enters/exits background.
     * - Never calls `playerWebView.onPause()` while `isPlayerSessionActive == true`.
     * - Never triggers forced JS `play()` / `seekTo()` loops during app switches so Chromium's
     *   audio ring buffer is never jolted and never clashes with other apps claiming Android AudioFocus.
     */
    fun notifyAppBackgrounded(inBackground: Boolean, allowBackgroundPlayback: Boolean) {
        if (isTransitioningFullscreen) return
        isHostInBackground = inBackground
        val webView = playerWebView ?: return
        webView.backgroundPlaybackEnabled = allowBackgroundPlayback
        webView.notifyAppBackgrounded(inBackground)
        if (inBackground && allowBackgroundPlayback && (webView.isPlayerSessionActive || isActivelyPlaying())) {
            cancelPendingResumeSurfaceResize()
            if (!webView.userExplicitlyPaused) {
                webView.ensureAwakeAndVisible(forceLayoutRefresh = false)
                if (_state.value.isPlaying) {
                    syncForegroundService(isPlaying = true)
                }
            }
        } else if (!inBackground) {
            recoverVideoSurfaceOnResume(forceResize = false)
        }
    }

    /**
     * Idempotently ensures [playerWebView] stays awake on `ON_RESUME` without jolting an
     * already-playing audio buffer, without calling `onResume()`/`loadUrl()`/`reload()`, and
     * without firing synchronous JS `resize` events during app-open transitions.
     */
    fun recoverVideoSurfaceOnResume(forceResize: Boolean = false) {
        isHostInBackground = false
        val webView = playerWebView ?: return
        val current = _state.value
        if (current.stream == null && !current.isExtracting && !webView.isPlayerSessionActive) return

        webView.ensureAwakeAndVisible(forceLayoutRefresh = false)
        if (isTransitioningFullscreen || !forceResize || current.isAudioOnlyMode) return

        cancelPendingResumeSurfaceResize()
        val resizeRunnable = Runnable {
            pendingResumeSurfaceResizeRunnable = null
            val activeWebView = playerWebView ?: return@Runnable
            if (isHostInBackground || isTransitioningFullscreen || _state.value.isAudioOnlyMode) return@Runnable
            activeWebView.evaluateJavascript(
                "if (window.bravoRecoverVideoSurface) window.bravoRecoverVideoSurface();",
                null
            )
        }
        pendingResumeSurfaceResizeRunnable = resizeRunnable
        mainHandler.postDelayed(resizeRunnable, RESUME_SURFACE_RESIZE_DELAY_MS)
    }

    /**
     * Stops playback, temporarily sets `window.__bravoInternalAllowPause = true` while stopping/unloading
     * the old stream, sets `isPlayerSessionActive = false`, loads `about:blank`, and calls `webView.onPause()`
     * ONLY when the user explicitly closes the Videos player completely.
     */
    fun releaseOrHideForTab(tabId: String?) {
        val current = _state.value
        if (tabId != null && current.activeTabId != null && current.activeTabId != tabId) {
            return
        }
        cancelPendingForegroundQualityRestore()
        cancelPendingResumeSurfaceResize()
        flushWatchProgress(force = true)
        exitingFromPip = false
        pipExitResumeGuardUntilMs = 0L
        isScreenLockedState = false
        isScreenLockQualityLocked = false
        pendingStartSecondsForRequest = 0
        pendingKioskSeekSeconds = 0
        activeSessionIsMusic = false
        isDataSaverStepDownActive = false
        savedForegroundMode = null
        savedForegroundQuality = null
        savedForegroundOption = null
        isTempSpeedBoostActive = false
        savedRateBeforeTempBoost = null
        lastProgressSaveAtMs = 0L
        lastSavedVideoId = ""
        mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
        mainHandler.removeCallbacks(clearFullscreenGuardRunnable)
        mainHandler.removeCallbacks(postTransitionWakeRunnable)
        cancelFirstFrameSafetyTimeout()
        cancelPendingWarmStartLoad()
        clearMidPlaybackBufferingOnMain()
        pendingDirectSwitchRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingDirectSwitchRunnable = null
        wasPlayingBeforePendingSwitch = false
        isTransitioningFullscreen = false
              nativeBgAudioJob?.cancel()
        NativeBackgroundAudioPlayer.stopAndRelease()
        val keepWarmIframeShell = isIframeShellLoaded && !isDirectWatchFallbackActive
        isIframeShellLoaded = keepWarmIframeShell
        isIframeShellWarming = false
        isDirectWatchFallbackActive = false
        currentLoadedVideoId = ""
        internalAllowPause = true

        playerWebView?.let { webView ->
            webView.isPlayerSessionActive = false
            webView.userExplicitlyPaused = true
            webView.updateMediaPlayingState(false)
            webView.evaluateJavascript(
                """
                (function() {
                    try {
                        if (typeof window.__vidtubeCancelFade === 'function') {
                            window.__vidtubeCancelFade(true);
                        }
                        window.__bravoCurrentVideoId = '';
                        window.__bravoInternalAllowPause = true;
                        window.__bravoUserPaused = true;
                        if (window.bravoPlayer && typeof window.bravoPlayer.stopVideo === 'function') {
                            window.bravoPlayer.stopVideo();
                        }
                        var v = document.querySelector('video');
                        if (v) v.pause();
                    } catch (e) {}
                })();
                """.trimIndent(),
                null
            )
            if (!keepWarmIframeShell) {
                webView.loadUrl("about:blank")
                runCatching { webView.onPause() }
            }
        }

        resetLiveAnchorState()
        lastNonAudioQuality = YouTubeQualityOption.Q_360P
        _progressState.value = PlaybackProgressState()
        _state.value = NativePlayerUiState(
            selectedQuality = YouTubeQualityOption.Q_360P,
            resolvedQualityBadge = YouTubeQualityOption.Q_360P.shortBadge,
            playbackSpeed = current.playbackSpeed,
            isMuted = false,
            captionsEnabled = false,
            availableCaptionTracks = emptyList(),
            activeCaptionLanguageCode = null,
            availableAudioTracks = emptyList(),
            maxAudioQualityEnabled = current.maxAudioQualityEnabled,
            audioFadeEnabled = current.audioFadeEnabled,
            backgroundDataSaverEnabled = current.backgroundDataSaverEnabled,
            playerGesturesEnabled = current.playerGesturesEnabled,
                        ambientModeEnabled = current.ambientModeEnabled,
                      nativeBackgroundAudioEnabled = current.nativeBackgroundAudioEnabled,
            isBackgroundDataSaverActive = false,
            isMusicSessionActive = false,
            activeAudioTierBadge = if (current.maxAudioQualityEnabled) "Opus 48kHz • Max" else "Standard Audio"
        )
        appContext?.let { MediaPlaybackService.stop(it) }
    }

    fun pauseIfBackgroundPlaybackDisabled() {
        if (isTransitioningFullscreen) return
        pipExitResumeGuardUntilMs = 0L
        flushWatchProgress(force = true)
        clearMidPlaybackBufferingOnMain()
        playerWebView?.let { webView ->
            webView.userExplicitlyPaused = true
            webView.notifyAppBackgrounded(false)
            webView.evaluateJavascript(
                "if (window.bravoPause) window.bravoPause(true);",
                null
            )
        }
        _state.value = _state.value.copy(isPlaying = false)
        appContext?.let { MediaPlaybackService.stop(it) }
    }

    private fun syncForegroundService(isPlaying: Boolean, overrideTitle: String? = null) {
        if (isTransitioningFullscreen) return
        val ctx = appContext ?: return
        val s = _state.value
        val stream = s.stream ?: return
        val tabId = s.activeTabId.orEmpty()
        val resolvedTitle = overrideTitle?.takeIf { it.isNotBlank() }
            ?: stream.title.ifBlank { "Background Media" }
        val resolvedAuthor = stream.author
        val resolvedThumbnail = stream.thumbnailUrl.ifBlank {
            "https://i.ytimg.com/vi/${stream.videoId}/hqdefault.jpg"
        }
        MediaPlaybackService.startOrUpdate(
            context = ctx,
            tabId = tabId,
            title = resolvedTitle,
            isPlaying = isPlaying,
            author = resolvedAuthor,
            thumbnailUrl = resolvedThumbnail,
            isLive = s.isLive || stream.isLive
        )
    }

    /**
     * When the player is collapsed into the bottom mini-player (`isMinimized == true`),
     * keeps [playerWebView] and [persistentHolderFrame] strictly [View.VISIBLE] and attached
     * in the View tree (so Chromium never pauses or throttles audio decoding), while setting
     * `alpha = 0f` on the Android views so zero live video pixels leak behind the rounded
     * thumbnail mini-player card. Immediately restores `alpha = 1f` when expanding.
     */
    fun setMinimizedSurfaceAlpha(isMinimized: Boolean) {
        isSurfaceMinimized = isMinimized
        val targetAlpha = if (isMinimized) 0f else 1f
        playerWebView?.let { wv ->
            if (wv.layerType != View.LAYER_TYPE_NONE) {
                wv.setLayerType(View.LAYER_TYPE_NONE, null)
            }
            if (wv.visibility != View.VISIBLE) {
                wv.visibility = View.VISIBLE
            }
            if (wv.alpha != targetAlpha) {
                wv.alpha = targetAlpha
            }
        }
        persistentHolderFrame?.let { frame ->
            if (frame.layerType != View.LAYER_TYPE_NONE) {
                frame.setLayerType(View.LAYER_TYPE_NONE, null)
            }
            if (frame.visibility != View.VISIBLE) {
                frame.visibility = View.VISIBLE
            }
            if (frame.alpha != targetAlpha) {
                frame.alpha = targetAlpha
            }
        }
    }

    /**
     * Explicitly enforces `View.VISIBLE`, `alpha = 1f`, and native [View.LAYER_TYPE_NONE]
     * on the player WebView and its persistent holder whenever expanded (not docked in
     * mini-player and not Audio-Only), preventing stale transparency or offscreen FBO states.
     */
    private fun enforceExpandedWebViewVisibleAndOpaque() {
        if (isSurfaceMinimized || _state.value.isAudioOnlyMode) return
        playerWebView?.let { wv ->
            if (wv.layerType != View.LAYER_TYPE_NONE) {
                wv.setLayerType(View.LAYER_TYPE_NONE, null)
            }
            if (wv.visibility != View.VISIBLE) {
                wv.visibility = View.VISIBLE
            }
            if (wv.alpha != 1f) {
                wv.alpha = 1f
            }
        }
        persistentHolderFrame?.let { frame ->
            if (frame.layerType != View.LAYER_TYPE_NONE) {
                frame.setLayerType(View.LAYER_TYPE_NONE, null)
            }
            if (frame.visibility != View.VISIBLE) {
                frame.visibility = View.VISIBLE
            }
            if (frame.alpha != 1f) {
                frame.alpha = 1f
            }
        }
    }



}

/**
 * Single never-detached 16:9 inline (or landscape fullscreen) Zero-403 Embedded YouTube IFrame Player
 * inside [BackgroundAwareWebView] with:
 * - In-tree Quality & Playback Speed overlay panels (no separate Android `PopupWindow` / `DropdownMenu`)
 * - True edge-to-edge display-cutout fullscreen (`LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`)
 * - Opaque Bravo spinning wheel curtain (`isVideoReadyForDisplay`) hiding all YouTube error/loading screens
 *   until `onFirstFramePlaying()` confirms real video playback.
 */
@Composable
fun BravoNativeYouTubePlayer(
    tabId: String,
    coolEcoMode: Boolean,
    onSwitchToWebPlayer: (videoId: String) -> Unit,
    modifier: Modifier = Modifier,
    isCompactMiniMode: Boolean = false,
    isFullyMinimized: Boolean = false,
    onPortraitVerticalDragDelta: ((deltaPx: Float) -> Unit)? = null,
    onPortraitVerticalDragEnd: ((velocityPxPerSec: Float) -> Unit)? = null,
    onFullscreenSwipeDragDelta: ((isEnteringFullscreen: Boolean, totalDyPx: Float) -> Unit)? = null,
    onFullscreenSwipeDragEnd: ((isEnteringFullscreen: Boolean, committed: Boolean) -> Unit)? = null,
    onCompactMiniPlayerTap: (() -> Unit)? = null,
    showManualPipButton: Boolean = false,
        onEnterPip: (() -> Unit)? = null,
    renderSettingsSheetLocally: Boolean = true
) {
    val context = LocalContext.current
    val playerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()

    if (playerState.activeTabId != tabId || (playerState.stream == null && !playerState.isExtracting)) {
        return
    }

    val persistentHolder = remember(context) { NativeYouTubePlayerEngine.getOrCreatePersistentHolder(context) }

    LaunchedEffect(
        isFullyMinimized,
        playerState.videoId,
        playerState.isAudioOnlyMode,
        playerState.isPlaying
    ) {
        NativeYouTubePlayerEngine.setMinimizedSurfaceAlpha(isFullyMinimized)
    }

    var controlsVisible by remember { mutableStateOf(true) }
        var activeInTreeMenu by NativeYouTubePlayerEngine.activeInTreeMenuState
    var isDraggingSlider by remember { mutableStateOf(false) }
    var lastInteractionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastControlInteractionMs by remember { mutableLongStateOf(0L) }
    var wasFullscreen by remember { mutableStateOf(playerState.isFullscreen) }
    val autoplayNextEnabled by MainActivity.autoplayNextEnabledState.collectAsStateWithLifecycle()
    val sleepTimerState by SleepTimerManager.state.collectAsStateWithLifecycle()
    var autoplayFeedbackText by remember { mutableStateOf<String?>(null) }
    var autoplayFeedbackTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        SleepTimerManager.initialize(context)
    }

    DisposableEffect(Unit) {
        val feedbackCallback: (String) -> Unit = { msg ->
            autoplayFeedbackText = msg
            autoplayFeedbackTick = System.currentTimeMillis()
        }
        SleepTimerManager.onSleepTimerFeedback = feedbackCallback
        onDispose {
            if (SleepTimerManager.onSleepTimerFeedback === feedbackCallback) {
                SleepTimerManager.onSleepTimerFeedback = null
            }
        }
    }

    val markControlInteraction = {
        lastControlInteractionMs = SystemClock.uptimeMillis()
        lastInteractionTick = System.currentTimeMillis()
    }

    LaunchedEffect(autoplayFeedbackTick) {
        if (autoplayFeedbackText != null) {
            delay(1800L)
            autoplayFeedbackText = null
        }
    }

    LaunchedEffect(playerState.isVideoEnded) {
        if (playerState.isVideoEnded) {
            controlsVisible = true
            markControlInteraction()
        }
    }

    LaunchedEffect(activeInTreeMenu) {
        lastControlInteractionMs = SystemClock.uptimeMillis()
        lastInteractionTick = System.currentTimeMillis()
        NativeYouTubePlayerEngine.setInTreeMenuOpen(activeInTreeMenu != InTreePlayerMenu.NONE)
                if (activeInTreeMenu == InTreePlayerMenu.SETTINGS ||
            activeInTreeMenu == InTreePlayerMenu.QUALITY ||
            activeInTreeMenu == InTreePlayerMenu.AUDIO_TRACK
        ) {
    NativeYouTubePlayerEngine.refreshAudioTracks()
        }
    }

    LaunchedEffect(playerState.videoId) {
        if (activeInTreeMenu == InTreePlayerMenu.AUDIO_TRACK) {
            activeInTreeMenu = InTreePlayerMenu.NONE
        }
    }

    LaunchedEffect(playerState.requestedInTreeMenu) {
        if (playerState.requestedInTreeMenu != InTreePlayerMenu.NONE) {
            activeInTreeMenu = playerState.requestedInTreeMenu
            NativeYouTubePlayerEngine.requestInTreeMenu(InTreePlayerMenu.NONE)
            NativeYouTubePlayerEngine.setInTreeMenuOpen(true)
        }
    }

    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= 600

    // True Immersive Fullscreen: hide status bar, navigation bar & cutout offset without pause/play side effects.
    // On tablets (isTablet == true), NEVER force requestedOrientation — keep SCREEN_ORIENTATION_UNSPECIFIED.
    DisposableEffect(playerState.isFullscreen, isTablet) {
        val activity = context as? Activity
        val window = activity?.window
        val insetsController = if (window != null) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, window.decorView)
        } else {
            null
        }
        insetsController?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        if (playerState.isFullscreen) {
            wasFullscreen = true
            if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
            activity?.requestedOrientation = when {
                isTablet -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                playerState.isPortraitVideo -> ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
            insetsController?.hide(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
            )
            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
        } else {
            if (wasFullscreen || isTablet) {
                wasFullscreen = false
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                insetsController?.show(
                    WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
                )
            }
            // Executed right after orientation/system-bar update on fullscreen exit
            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
        }
        onDispose {
            if (playerState.isFullscreen) {
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                insetsController?.show(
                    WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
                )
            }
        }
    }

    // Keep fullscreen orientation dynamically synchronized if video aspect ratio resolves mid-fullscreen
    LaunchedEffect(playerState.isFullscreen, playerState.isPortraitVideo, isTablet) {
        if (!playerState.isFullscreen) return@LaunchedEffect
        val activity = context as? Activity ?: return@LaunchedEffect
        activity.requestedOrientation = when {
            isTablet -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            playerState.isPortraitVideo -> ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    // BackHandler closes sub-menu -> Gear sheet -> fullscreen without pausing
    BackHandler(enabled = playerState.isFullscreen || activeInTreeMenu != InTreePlayerMenu.NONE) {
        markControlInteraction()
        if (activeInTreeMenu != InTreePlayerMenu.NONE) {
            activeInTreeMenu = if (activeInTreeMenu != InTreePlayerMenu.SETTINGS) {
                InTreePlayerMenu.SETTINGS
            } else {
                InTreePlayerMenu.NONE
            }
        } else {
            NativeYouTubePlayerEngine.setFullscreen(false)
        }
    }

    // Immediate WebView load safety catch-up (already committed synchronously in playExtractedStream with 0ms delay)
    LaunchedEffect(playerState.videoId, playerState.playbackRequestId) {
        val reqId = playerState.playbackRequestId
        val vid = playerState.videoId
        if (vid.isNullOrBlank() || reqId <= 0L) return@LaunchedEffect
        NativeYouTubePlayerEngine.commitPendingWebViewLoad(
            context = context,
            requestId = reqId,
            coolEcoMode = coolEcoMode
        )
    }

    // Sync selectedQuality only when the user's selected quality changes while an active player is ready
    LaunchedEffect(playerState.selectedQuality) {
        if (!playerState.isPlayerReady || playerState.videoId.isNullOrBlank()) return@LaunchedEffect
        NativeYouTubePlayerEngine.syncSelectedQualityToActivePlayer()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    val isLifecycleStarted = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    val shouldSampleAmbient = isLifecycleStarted &&
        playerState.ambientModeEnabled &&
        playerState.isPlaying &&
        !playerState.isFullscreen &&
        !playerState.isAudioOnlyMode &&
        !isCompactMiniMode &&
        !isFullyMinimized
    LaunchedEffect(shouldSampleAmbient, playerState.videoId) {
        NativeYouTubePlayerEngine.setAmbientSamplingActive(shouldSampleAmbient)
    }

    // Poll progress & live play/pause state every 500ms ONLY while Activity lifecycle is at least STARTED (foreground).
    // Automatically pauses all JS bridge polling when backgrounded to eliminate main-thread/IPC storms.
    LaunchedEffect(
        playerState.stream?.videoId,
        playerState.playbackRequestId,
        isLifecycleStarted,
        playerState.isPlaying,
        playerState.isBuffering,
        controlsVisible,
        isCompactMiniMode
    ) {
        if (!isLifecycleStarted) return@LaunchedEffect
        if (!playerState.isPlaying && !playerState.isBuffering) return@LaunchedEffect
        val pollIntervalMs = if (controlsVisible || isCompactMiniMode) 500L else 1500L
        while (isLifecycleStarted) {
            NativeYouTubePlayerEngine.refreshProgressIfPlayingInForeground()
            delay(pollIntervalMs)
        }
    }

    // Auto-hide controls after 3s in foreground (whether playing or paused, including Audio-Only mode)
    // whenever no in-tree menu or slider drag is active
    LaunchedEffect(
        controlsVisible,
        activeInTreeMenu,
        isDraggingSlider,
        lastInteractionTick,
        isLifecycleStarted
    ) {
        if (isLifecycleStarted &&
            controlsVisible &&
            activeInTreeMenu == InTreePlayerMenu.NONE &&
            !isDraggingSlider
        ) {
            delay(3000L)
            controlsVisible = false
        }
    }

    // Fullscreen-only pinch-to-zoom & pan state (1.0x Original .. 4.0x, with gentle snap to 1.0x and Zoomed to fill)
    var fullscreenZoomTarget by remember { mutableFloatStateOf(1.0f) }
    var fullscreenPanXTarget by remember { mutableFloatStateOf(0f) }
    var fullscreenPanYTarget by remember { mutableFloatStateOf(0f) }
    var isPinchZooming by remember { mutableStateOf(false) }
    var isZoomPanInteracting by remember { mutableStateOf(false) }
    var showZoomBadge by remember { mutableStateOf(false) }
    var zoomBadgeReleaseTick by remember { mutableLongStateOf(0L) }
    var fullscreenFillScale by remember { mutableFloatStateOf(1.0f) }
    var fullscreenHasFillSnap by remember { mutableStateOf(false) }
    val pinchCanActivateRef = remember { mutableStateOf(false) }
    val pinchControlsVisibleRef = remember { mutableStateOf(false) }
    val pinchHapticFeedback = LocalHapticFeedback.current
    val currentIsFullscreenForZoom by rememberUpdatedState(playerState.isFullscreen)
    val currentVideoAspectRatioForZoom by rememberUpdatedState(playerState.videoAspectRatio)
    val currentFullscreenZoomTarget by rememberUpdatedState(fullscreenZoomTarget)
    val currentFullscreenPanXTarget by rememberUpdatedState(fullscreenPanXTarget)
    val currentFullscreenPanYTarget by rememberUpdatedState(fullscreenPanYTarget)

    // Automatically reset fullscreen zoom & pan offset whenever exiting fullscreen or switching to another video
    LaunchedEffect(playerState.isFullscreen, playerState.videoId) {
        fullscreenZoomTarget = 1.0f
        fullscreenPanXTarget = 0f
        fullscreenPanYTarget = 0f
        isPinchZooming = false
        isZoomPanInteracting = false
        showZoomBadge = false
    }

    // Fade out floating zoom pill badge ~1s after releasing the pinch gesture
    LaunchedEffect(zoomBadgeReleaseTick, isPinchZooming, showZoomBadge) {
        if (showZoomBadge && !isPinchZooming) {
            delay(1000L)
            if (!isPinchZooming) {
                showZoomBadge = false
            }
        }
    }

    // Smooth GPU scale & translation: 0ms direct tracking while pinching/panning, responsive spring when snapping/re-centering
    val animatedZoomScaleState = animateFloatAsState(
        targetValue = if (playerState.isFullscreen && !isCompactMiniMode && !isFullyMinimized) {
            fullscreenZoomTarget
        } else {
            1.0f
        },
        animationSpec = if (isZoomPanInteracting || !playerState.isFullscreen) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "bravo_fullscreen_pinch_zoom_scale"
    )
    val animatedPanXState = animateFloatAsState(
        targetValue = if (playerState.isFullscreen && !isCompactMiniMode && !isFullyMinimized) {
            fullscreenPanXTarget
        } else {
            0f
        },
        animationSpec = if (isZoomPanInteracting || !playerState.isFullscreen) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "bravo_fullscreen_pan_x"
    )
    val animatedPanYState = animateFloatAsState(
        targetValue = if (playerState.isFullscreen && !isCompactMiniMode && !isFullyMinimized) {
            fullscreenPanYTarget
        } else {
            0f
        },
        animationSpec = if (isZoomPanInteracting || !playerState.isFullscreen) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "bravo_fullscreen_pan_y"
    )

    // Fullscreen-only 2-finger pinch-to-zoom + pan, and 1-finger pan strictly when zoomed (zoomScale > 1.01f).
    // NEVER consumes 1-finger taps, button clicks, seekbar scrubs, or unzoomed (<= 1.01f) brightness/volume/minimize swipes.
    val fullscreenPinchZoomModifier = Modifier.pointerInput(Unit) {
        fun clampPan(rawX: Float, rawY: Float, scale: Float, w: Float, h: Float): Pair<Float, Float> {
            val safeScale = scale.coerceAtLeast(1f)
            val maxX = ((w * (safeScale - 1f)) / 2f).coerceAtLeast(0f)
            val maxY = ((h * (safeScale - 1f)) / 2f).coerceAtLeast(0f)
            return rawX.coerceIn(-maxX, maxX) to rawY.coerceIn(-maxY, maxY)
        }

        val seekbarGuardPx = 44.dp.toPx()

        awaitEachGesture {
            val firstDown = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            var event = currentEvent
            val touchSlop = viewConfiguration.touchSlop
            val downPos = firstDown.position
            var lastSinglePos = downPos
            var pinchStarted = false
            var panStarted = false
            var workingZoom = currentFullscreenZoomTarget
            var workingPanX = currentFullscreenPanXTarget
            var workingPanY = currentFullscreenPanYTarget
            var fillScale = 1.0f
            var hasFillSnap = false

            val w = size.width.toFloat().coerceAtLeast(1f)
            val h = size.height.toFloat().coerceAtLeast(1f)
            val startedInBottomSeekbarZone =
                pinchControlsVisibleRef.value && downPos.y >= (h - seekbarGuardPx)

            fun initFillSnapMetrics() {
                val viewAspect = w / h
                val videoAspect = currentVideoAspectRatioForZoom.coerceIn(0.4f, 3.0f)
                val computedFill = if (viewAspect >= videoAspect) {
                    viewAspect / videoAspect
                } else {
                    videoAspect / viewAspect
                }
                hasFillSnap = computedFill in 1.10f..1.65f
                fillScale = if (hasFillSnap) computedFill else 1.0f
                fullscreenFillScale = fillScale
                fullscreenHasFillSnap = hasFillSnap
            }

            try {
                while (true) {
                    val pressedCount = event.changes.count { it.pressed }
                    if (pressedCount == 0) {
                        if (pinchStarted || panStarted) {
                            event.changes.forEach { it.consume() }
                        }
                        break
                    }

                    if (!pinchStarted) {
                        if (pressedCount >= 2 && pinchCanActivateRef.value) {
                            pinchStarted = true
                            panStarted = false
                            isPinchZooming = true
                            isZoomPanInteracting = true
                            showZoomBadge = true
                            workingZoom = currentFullscreenZoomTarget
                            workingPanX = currentFullscreenPanXTarget
                            workingPanY = currentFullscreenPanYTarget
                            initFillSnapMetrics()
                            event.changes.forEach { it.consume() }
                        } else if (pressedCount == 1) {
                            val singleChange = event.changes.firstOrNull { it.pressed }
                            if (singleChange != null) {
                                if (!panStarted) {
                                    // Activate 1-finger panning ONLY when already zoomed in (> 1.01f) and dragged past touchSlop
                                    if (workingZoom > 1.01f &&
                                        !startedInBottomSeekbarZone &&
                                        pinchCanActivateRef.value
                                    ) {
                                        val totalDx = singleChange.position.x - downPos.x
                                        val totalDy = singleChange.position.y - downPos.y
                                        if (kotlin.math.abs(totalDx) > touchSlop * 0.85f ||
                                            kotlin.math.abs(totalDy) > touchSlop * 0.85f
                                        ) {
                                            panStarted = true
                                            isZoomPanInteracting = true
                                            workingZoom = currentFullscreenZoomTarget
                                            workingPanX = currentFullscreenPanXTarget
                                            workingPanY = currentFullscreenPanYTarget
                                            val stepDx = singleChange.position.x - lastSinglePos.x
                                            val stepDy = singleChange.position.y - lastSinglePos.y
                                            val (clampedX, clampedY) = clampPan(
                                                rawX = workingPanX + stepDx,
                                                rawY = workingPanY + stepDy,
                                                scale = workingZoom,
                                                w = w,
                                                h = h
                                            )
                                            workingPanX = clampedX
                                            workingPanY = clampedY
                                            fullscreenPanXTarget = workingPanX
                                            fullscreenPanYTarget = workingPanY
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                    lastSinglePos = singleChange.position
                                } else {
                                    // Actively panning zoomed video with 1 finger
                                    val stepDx = singleChange.position.x - lastSinglePos.x
                                    val stepDy = singleChange.position.y - lastSinglePos.y
                                    lastSinglePos = singleChange.position
                                    if (stepDx.isFinite() && stepDy.isFinite()) {
                                        val (clampedX, clampedY) = clampPan(
                                            rawX = workingPanX + stepDx,
                                            rawY = workingPanY + stepDy,
                                            scale = workingZoom,
                                            w = w,
                                            h = h
                                        )
                                        workingPanX = clampedX
                                        workingPanY = clampedY
                                        fullscreenPanXTarget = workingPanX
                                        fullscreenPanYTarget = workingPanY
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    } else {
                        if (pressedCount >= 2) {
                            val zoomFactor = event.calculateZoom()
                            val panDelta = event.calculatePan()
                            val newZoom = if (zoomFactor.isFinite() && zoomFactor > 0f) {
                                (workingZoom * zoomFactor).coerceIn(1.0f, 4.0f)
                            } else {
                                workingZoom
                            }
                            val panDx = if (panDelta.x.isFinite()) panDelta.x else 0f
                            val panDy = if (panDelta.y.isFinite()) panDelta.y else 0f
                            val zoomRatio = if (workingZoom > 0f) (newZoom / workingZoom) else 1f
                            val (clampedX, clampedY) = clampPan(
                                rawX = workingPanX * zoomRatio + panDx,
                                rawY = workingPanY * zoomRatio + panDy,
                                scale = newZoom,
                                w = w,
                                h = h
                            )
                            workingZoom = newZoom
                            workingPanX = clampedX
                            workingPanY = clampedY
                            fullscreenZoomTarget = workingZoom
                            fullscreenPanXTarget = workingPanX
                            fullscreenPanYTarget = workingPanY
                            showZoomBadge = true
                        }
                        event.changes.forEach { it.consume() }
                    }

                    event = awaitPointerEvent(pass = PointerEventPass.Initial)
                }
            } finally {
                if (pinchStarted) {
                    if (currentIsFullscreenForZoom) {
                        val snappedZoom = when {
                            workingZoom < 1.06f -> {
                                pinchHapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                1.0f
                            }
                            hasFillSnap && kotlin.math.abs(workingZoom - fillScale) <= 0.08f -> {
                                pinchHapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                fillScale
                            }
                            else -> workingZoom.coerceIn(1.06f, 4.0f)
                        }
                        val (snappedPanX, snappedPanY) = clampPan(
                            rawX = workingPanX,
                            rawY = workingPanY,
                            scale = snappedZoom,
                            w = w,
                            h = h
                        )
                        fullscreenZoomTarget = snappedZoom
                        fullscreenPanXTarget = snappedPanX
                        fullscreenPanYTarget = snappedPanY
                        isPinchZooming = false
                        isZoomPanInteracting = false
                        zoomBadgeReleaseTick = SystemClock.uptimeMillis()
                    } else {
                        fullscreenZoomTarget = 1.0f
                        fullscreenPanXTarget = 0f
                        fullscreenPanYTarget = 0f
                        isPinchZooming = false
                        isZoomPanInteracting = false
                        showZoomBadge = false
                    }
                } else if (panStarted) {
                    isZoomPanInteracting = false
                    if (!currentIsFullscreenForZoom) {
                        fullscreenZoomTarget = 1.0f
                        fullscreenPanXTarget = 0f
                        fullscreenPanYTarget = 0f
                    }
                }
            }
        }
    }

    val containerModifier = if (playerState.isFullscreen) {
        modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            .then(fullscreenPinchZoomModifier)
            .testTag("bravo_native_youtube_player_fullscreen")
    } else {
        modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            .testTag("bravo_native_youtube_player_docked")
    }

    // ONE permanent top-level Box with zero statusBarsPadding/navigationBarsPadding/displayCutoutPadding
    // and contentAlignment = Alignment.Center
    Box(
        contentAlignment = Alignment.Center,
        modifier = containerModifier
    ) {
        // 1. Single never-detached AndroidView hosting BackgroundAwareWebView with native LAYER_TYPE_NONE compositing
        AndroidView(
            factory = {
                (persistentHolder.parent as? ViewGroup)?.removeView(persistentHolder)
                NativeYouTubePlayerEngine.ensureWebViewAttachedToHolder(persistentHolder)
                NativeYouTubePlayerEngine.setMinimizedSurfaceAlpha(isFullyMinimized)
                persistentHolder
            },
            update = { holder ->
                // Keep persistentHolder mounted in-place without detaching or removing children,
                // verifying WebView attachment, MATCH_PARENT bounds, and LAYER_TYPE_NONE.
                // webView.alpha = 0f is strictly scoped to minimized mini-player.
                NativeYouTubePlayerEngine.ensureWebViewAttachedToHolder(holder)
                NativeYouTubePlayerEngine.setMinimizedSurfaceAlpha(isFullyMinimized)
                val targetSlotAAlpha = if (!isFullyMinimized && !playerState.isAudioOnlyMode) 1f else 0f
                if (!isFullyMinimized && !playerState.isAudioOnlyMode) {
                    if (holder.layerType != View.LAYER_TYPE_NONE) {
                        holder.setLayerType(View.LAYER_TYPE_NONE, null)
                    }
                    if (holder.visibility != View.VISIBLE) holder.visibility = View.VISIBLE
                    if (holder.alpha != targetSlotAAlpha) holder.alpha = targetSlotAAlpha
                    for (i in 0 until holder.childCount) {
                        val child = holder.getChildAt(i)
                        if (child.layerType != View.LAYER_TYPE_NONE) {
                            child.setLayerType(View.LAYER_TYPE_NONE, null)
                        }
                        if (child.visibility != View.VISIBLE) child.visibility = View.VISIBLE
                        if (child.alpha != targetSlotAAlpha) child.alpha = targetSlotAAlpha
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
                .zIndex(0f)
                .graphicsLayer {
                    val zoomScale = animatedZoomScaleState.value.coerceAtLeast(1f)
                    val maxTx = ((size.width * (zoomScale - 1f)) / 2f).coerceAtLeast(0f)
                    val maxTy = ((size.height * (zoomScale - 1f)) / 2f).coerceAtLeast(0f)
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = animatedPanXState.value.coerceIn(-maxTx, maxTx)
                    translationY = animatedPanYState.value.coerceIn(-maxTy, maxTy)
                }
        )

        // Shared controls visibility & smooth cross-fade alpha (auto-hides in Audio-Only mode too)
        val shouldShowFullControls = !isCompactMiniMode &&
            !isFullyMinimized &&
            (controlsVisible || playerState.showReconnectLivePill || playerState.isLiveStreamEnded) &&
            (playerState.isVideoReadyForDisplay || playerState.isPlaying)
        val controlsOverlayAlpha by animateFloatAsState(
            targetValue = if (shouldShowFullControls) 1f else 0f,
            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            label = "bravo_controls_overlay_alpha"
        )
        val audioOnlyStatusAlpha by animateFloatAsState(
            targetValue = if (shouldShowFullControls) 0f else 1f,
            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
            label = "bravo_audio_only_status_alpha"
        )

        // 2. Audio-Only low-power visualization backdrop covering the player when Audio-Only mode is active
        if (playerState.isAudioOnlyMode && !isFullyMinimized) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF12161F), Color(0xFF0B0E14))
                        )
                    )
            ) {
                if (isCompactMiniMode) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Audio Only Mode",
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(22.dp)
                    )
                } else if (audioOnlyStatusAlpha > 0.005f) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer { alpha = audioOnlyStatusAlpha }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF10B981).copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Audio Only Mode",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Background Audio Active • Screen-Off Ready",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF34D399)
                        )
                        playerState.stream?.let { s ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = s.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Watch player gesture state (Brightness left 40%, Volume right 40%, Hold-for-2x temporary speed)
        val isInPipMode by MainActivity.isInPictureInPictureModeFlow.collectAsStateWithLifecycle()
        val hapticFeedback = LocalHapticFeedback.current
        val audioManager = remember(context) {
            context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }
        var hasOverriddenWindowBrightness by remember { mutableStateOf(false) }
        var activeGestureHudType by remember { mutableIntStateOf(0) } // 0 = NONE, 1 = BRIGHTNESS, 2 = VOLUME
        var gestureHudFraction by remember { mutableFloatStateOf(0f) }
        var gestureHudPercent by remember { mutableIntStateOf(0) }
        var isGestureHudDragging by remember { mutableStateOf(false) }
        var gestureHudReleaseTick by remember { mutableLongStateOf(0L) }
                var isHold2xActive by remember { mutableStateOf(false) }
        var doubleTapSeekSide by remember { mutableIntStateOf(0) } // 0 = NONE, -1 = REWIND, 1 = FORWARD
        var doubleTapSeekSeconds by remember { mutableIntStateOf(0) }
                var doubleTapDisplaySide by remember { mutableIntStateOf(1) }
        var doubleTapDisplaySeconds by remember { mutableIntStateOf(10) }
        var doubleTapSeekTick by remember { mutableLongStateOf(0L) }
        var doubleTapBurstTargetMs by remember { mutableLongStateOf(-1L) }
        var lastTapUptimeMs by remember { mutableLongStateOf(0L) }
        var lastTapSide by remember { mutableIntStateOf(0) }
        var pendingSingleTapTick by remember { mutableLongStateOf(0L) }
        var pendingSingleTapIsControlsLayer by remember { mutableStateOf(false) }

        LaunchedEffect(doubleTapSeekTick) {
            if (doubleTapSeekSide != 0) {
                delay(750L)
                doubleTapSeekSide = 0
                doubleTapSeekSeconds = 0
                doubleTapBurstTargetMs = -1L
            }
        }

        LaunchedEffect(pendingSingleTapTick) {
            if (pendingSingleTapTick != 0L) {
                delay(230L)
                if (pendingSingleTapIsControlsLayer) {
                    controlsVisible = false
                } else {
                    controlsVisible = !controlsVisible
                }
                lastInteractionTick = System.currentTimeMillis()
                pendingSingleTapTick = 0L
            }
        }

        LaunchedEffect(playerState.videoId, isFullyMinimized, isInPipMode) {
            doubleTapSeekSide = 0
            doubleTapSeekSeconds = 0
            doubleTapBurstTargetMs = -1L
            pendingSingleTapTick = 0L
            lastTapUptimeMs = 0L
            lastTapSide = 0
        }

        // Keep fullscreen pinch-to-zoom & pan eligibility synced without touching existing 1-finger gesture state
        pinchCanActivateRef.value = playerState.isFullscreen &&
            !isCompactMiniMode &&
            !isFullyMinimized &&
            !isInPipMode &&
            !playerState.isAudioOnlyMode &&
            !isDraggingSlider &&
            activeInTreeMenu == InTreePlayerMenu.NONE &&
            !isHold2xActive &&
            activeGestureHudType == 0
        pinchControlsVisibleRef.value = shouldShowFullControls

        LaunchedEffect(isInPipMode) {
            if (isInPipMode) {
                fullscreenZoomTarget = 1.0f
                fullscreenPanXTarget = 0f
                fullscreenPanYTarget = 0f
                isPinchZooming = false
                isZoomPanInteracting = false
                showZoomBadge = false
            }
        }

        // Keep Brightness/Volume HUD pill visible for 600ms after finger release
        LaunchedEffect(gestureHudReleaseTick, isGestureHudDragging) {
            if (!isGestureHudDragging && activeGestureHudType != 0) {
                delay(600L)
                if (!isGestureHudDragging) {
                    activeGestureHudType = 0
                }
            }
        }

        // Immediately release temporary 2x boost if player minimizes, enters PiP, goes Live, pauses, or switches video
        LaunchedEffect(
            isFullyMinimized,
            isCompactMiniMode,
            isInPipMode,
            playerState.isLive,
            playerState.isPlaying,
            playerState.videoId,
            playerState.playerGesturesEnabled
        ) {
            if (isHold2xActive && (
                    isFullyMinimized ||
                    isCompactMiniMode ||
                    isInPipMode ||
                    playerState.isLive ||
                    !playerState.isPlaying ||
                    !playerState.playerGesturesEnabled
                )
            ) {
                isHold2xActive = false
                NativeYouTubePlayerEngine.endTemporarySpeedBoost()
            }
        }

        // Reset temporary speed boost and restore system screenBrightness when the Watch player is dismissed
        DisposableEffect(Unit) {
            onDispose {
                NativeYouTubePlayerEngine.endTemporarySpeedBoost()
                if (hasOverriddenWindowBrightness) {
                    (context as? Activity)?.window?.let { win ->
                        val lp = win.attributes
                        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                        win.attributes = lp
                    }
                }
            }
        }

        val currentIsFullscreen by rememberUpdatedState(playerState.isFullscreen)
        val currentIsDraggingSlider by rememberUpdatedState(isDraggingSlider)
        val currentIsCompactMiniMode by rememberUpdatedState(isCompactMiniMode)
        val currentIsFullyMinimized by rememberUpdatedState(isFullyMinimized)
        val currentIsInPipMode by rememberUpdatedState(isInPipMode)
        val currentGesturesEnabled by rememberUpdatedState(playerState.playerGesturesEnabled)
        val currentIsLive by rememberUpdatedState(playerState.isLive)
        val currentIsPlaying by rememberUpdatedState(playerState.isPlaying)
        val currentIsVideoReady by rememberUpdatedState(playerState.isVideoReadyForDisplay)
        val currentActiveInTreeMenu by rememberUpdatedState(activeInTreeMenu)
        val currentDragDeltaCallback by rememberUpdatedState(onPortraitVerticalDragDelta)
        val currentDragEndCallback by rememberUpdatedState(onPortraitVerticalDragEnd)
        val currentFullscreenSwipeDeltaCallback by rememberUpdatedState(onFullscreenSwipeDragDelta)
        val currentFullscreenSwipeEndCallback by rememberUpdatedState(onFullscreenSwipeDragEnd)
        val currentMiniTapCallback by rememberUpdatedState(onCompactMiniPlayerTap)

        fun buildPlayerGestureModifier(isControlsOverlayLayer: Boolean): Modifier = Modifier.pointerInput(isControlsOverlayLayer) {
            val velocityTracker = VelocityTracker()
            val edgeGuardPx = 24.dp.toPx()
            val swipeFullscreenDistancePx = 48.dp.toPx()
            val swipeFullscreenMinFlickPx = 24.dp.toPx()
            val hold2xDelayMs = 300L

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = true)
                val downPos = down.position
                val downStartMs = SystemClock.uptimeMillis()
                val touchSlop = viewConfiguration.touchSlop
                val widthF = size.width.toFloat().coerceAtLeast(1f)
                val heightF = size.height.toFloat().coerceAtLeast(1f)

                val inEdgeGuard = downPos.y < edgeGuardPx || downPos.y > (heightF - edgeGuardPx)
                val gesturesActive = currentGesturesEnabled &&
                    !currentIsCompactMiniMode &&
                    !currentIsFullyMinimized &&
                    !currentIsInPipMode &&
                    !currentIsDraggingSlider &&
                    currentActiveInTreeMenu == InTreePlayerMenu.NONE &&
                    currentIsVideoReady

                val zone = when {
                    downPos.x < widthF * 0.25f -> 1 // Outer left 25%: Brightness
                    downPos.x > widthF * 0.75f -> 2 // Outer right 25%: Volume
                    else -> 0 // Wide center 50% (0.25f..0.75f): Minimize / Swipe-up fullscreen / Fullscreen exit / Hold-2x / Tap
                }

                val canSwipeBrightnessOrVolume = gesturesActive && !inEdgeGuard && (zone == 1 || zone == 2)
                val canHoldFor2x = gesturesActive && !inEdgeGuard && !currentIsLive && currentIsPlaying
                val canPortraitMinimize = !currentIsFullscreen &&
                    !currentIsFullyMinimized &&
                    !currentIsCompactMiniMode &&
                    !currentIsInPipMode &&
                    !currentIsDraggingSlider &&
                    currentDragDeltaCallback != null &&
                    !canSwipeBrightnessOrVolume
                val canSwipeUpToFullscreen = !currentIsFullscreen &&
                    zone == 0 &&
                    !currentIsFullyMinimized &&
                    !currentIsCompactMiniMode &&
                    !currentIsInPipMode &&
                    !currentIsDraggingSlider &&
                    currentActiveInTreeMenu == InTreePlayerMenu.NONE
                val canFullscreenSwipeDownExit = currentIsFullscreen &&
                    zone == 0 &&
                    currentFullscreenZoomTarget <= 1.01f &&
                    !currentIsFullyMinimized &&
                    !currentIsCompactMiniMode &&
                    !currentIsInPipMode &&
                    !currentIsDraggingSlider &&
                    currentActiveInTreeMenu == InTreePlayerMenu.NONE

                // mode: 0 = UNDECIDED, 1 = BRIGHTNESS, 2 = VOLUME, 3 = PORTRAIT_MINIMIZE,
                //       4 = HOLD_2X, 5 = ABORTED, 6 = SWIPE_UP_TO_FULLSCREEN, 7 = SWIPE_DOWN_EXIT_FULLSCREEN
                var mode = 0
                var lastVelocityY = 0f
                var lastSwipeTotalDy = 0f
                var lastY = downPos.y
                var currentBrightness = 0.5f
                var volumeAccumulator = 0.5f
                var maxStreamVolume = 15
                var lastAppliedVolumeIndex = -1

                try {
                    while (true) {
                        val event = if (mode == 0 && canHoldFor2x) {
                            val elapsed = SystemClock.uptimeMillis() - downStartMs
                            val remaining = (hold2xDelayMs - elapsed).coerceAtLeast(1L)
                            withTimeoutOrNull(remaining) { awaitPointerEvent() }
                        } else {
                            awaitPointerEvent()
                        }

                        if (event == null) {
                            // 300ms held without dragging past touch slop -> activate Hold-for-2x
                            if (mode == 0 && canHoldFor2x && !currentIsLive && currentIsPlaying) {
                                if (NativeYouTubePlayerEngine.startTemporarySpeedBoost(2.0f)) {
                                    mode = 4
                                    isHold2xActive = true
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                            continue
                        }

                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            break
                        }

                                                if (!change.pressed) {
                            if (mode == 0 && !change.isConsumed) {
                                // Quick tap / YouTube-style double-tap left or right to seek ±10s
                                change.consume()
                                val nowMs = SystemClock.uptimeMillis()
                                if (currentIsCompactMiniMode) {
                                    pendingSingleTapTick = 0L
                                    currentMiniTapCallback?.invoke()
                                    lastInteractionTick = System.currentTimeMillis()
                                } else if (currentActiveInTreeMenu != InTreePlayerMenu.NONE) {
                                    pendingSingleTapTick = 0L
                                    markControlInteraction()
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                    lastInteractionTick = System.currentTimeMillis()
                                } else {
                                    val tapSide = when {
                                        downPos.x < widthF * 0.35f -> -1
                                        downPos.x > widthF * 0.65f -> 1
                                        else -> 0
                                    }
                                    val canDoubleTapSeek = gesturesActive && !currentIsLive && tapSide != 0
                                    val isBurstContinuation = canDoubleTapSeek &&
                                        doubleTapSeekSide == tapSide &&
                                        (nowMs - doubleTapSeekTick) <= 750L
                                    val isDoubleTap = canDoubleTapSeek &&
                                        lastTapSide == tapSide &&
                                        (nowMs - lastTapUptimeMs) <= 280L

                                    if (isDoubleTap || isBurstContinuation) {
                                        pendingSingleTapTick = 0L
                                        lastTapUptimeMs = 0L
                                        lastTapSide = 0
                                        val progress = NativeYouTubePlayerEngine.progressState.value
                                        val baseMs = if (doubleTapSeekSide == tapSide && doubleTapBurstTargetMs >= 0L) {
                                            doubleTapBurstTargetMs
                                        } else {
                                            progress.positionMs
                                        }
                                        val deltaMs = if (tapSide > 0) 10_000L else -10_000L
                                        val durationMs = progress.durationMs
                                        val targetMs = (baseMs + deltaMs)
                                            .coerceAtLeast(0L)
                                            .let { if (durationMs > 0L) it.coerceAtMost(durationMs) else it }
                                        doubleTapBurstTargetMs = targetMs
                                        NativeYouTubePlayerEngine.seekToMs(targetMs)
                                                                                val nextSeekSeconds = if (doubleTapSeekSide == tapSide) {
                                            doubleTapSeekSeconds + 10
                                        } else {
                                            10
                                        }
                                        doubleTapSeekSeconds = nextSeekSeconds
                                        doubleTapSeekSide = tapSide
                                        doubleTapDisplaySeconds = nextSeekSeconds
                                        doubleTapDisplaySide = tapSide
                                        doubleTapSeekTick = nowMs
                                        lastInteractionTick = System.currentTimeMillis()
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (canDoubleTapSeek) {
                                        lastTapUptimeMs = nowMs
                                        lastTapSide = tapSide
                                        pendingSingleTapIsControlsLayer = isControlsOverlayLayer
                                        pendingSingleTapTick = nowMs
                                    } else {
                                        pendingSingleTapTick = 0L
                                        lastTapUptimeMs = 0L
                                        lastTapSide = 0
                                        if (isControlsOverlayLayer) {
                                            controlsVisible = false
                                        } else {
                                            controlsVisible = !controlsVisible
                                        }
                                        lastInteractionTick = System.currentTimeMillis()
                                    }
                                }
                            }
                            break
                        }

                        if (change.isConsumed && mode == 0) {
                            mode = 5
                            break
                        }

                        if (mode == 4) {
                            // Hold-for-2x active: keep consuming until finger lifts
                            change.consume()
                            continue
                        }

                        val pos = change.position
                        val totalDx = pos.x - downPos.x
                        val totalDy = pos.y - downPos.y
                        val absDx = kotlin.math.abs(totalDx)
                        val absDy = kotlin.math.abs(totalDy)
                        val stepDy = pos.y - lastY
                        lastY = pos.y

                        if (mode == 0) {
                            if (absDx > touchSlop || absDy > touchSlop) {
                                val verticalDominates = absDy > absDx * 1.25f
                                if (canSwipeBrightnessOrVolume && verticalDominates) {
                                    if (zone == 1) {
                                        mode = 1
                                        val win = (context as? Activity)?.window
                                        val attrBrightness = win?.attributes?.screenBrightness
                                            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                                        currentBrightness = if (attrBrightness >= 0f) {
                                            attrBrightness.coerceIn(0.01f, 1.0f)
                                        } else {
                                            val sysRaw = runCatching {
                                                Settings.System.getInt(
                                                    context.contentResolver,
                                                    Settings.System.SCREEN_BRIGHTNESS
                                                )
                                            }.getOrDefault(128)
                                            (sysRaw / 255f).coerceIn(0.01f, 1.0f)
                                        }
                                        isGestureHudDragging = true
                                        activeGestureHudType = 1
                                        gestureHudFraction = currentBrightness
                                        gestureHudPercent = (currentBrightness * 100f).roundToInt().coerceIn(0, 100)
                                        change.consume()
                                    } else {
                                        mode = 2
                                        val am = audioManager
                                        maxStreamVolume = (am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15)
                                            .coerceAtLeast(1)
                                        val curVol = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                                        lastAppliedVolumeIndex = curVol
                                        volumeAccumulator = (curVol.toFloat() / maxStreamVolume.toFloat()).coerceIn(0f, 1f)
                                        isGestureHudDragging = true
                                        activeGestureHudType = 2
                                        gestureHudFraction = volumeAccumulator
                                        gestureHudPercent = (volumeAccumulator * 100f).roundToInt().coerceIn(0, 100)
                                        change.consume()
                                    }
                                } else if (canPortraitMinimize && verticalDominates && totalDy > 0f) {
                                    mode = 3
                                    velocityTracker.resetTracking()
                                    lastVelocityY = 0f
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, pos)
                                    if (stepDy.isFinite()) {
                                        currentDragDeltaCallback?.invoke(stepDy)
                                    }
                                } else if (canSwipeUpToFullscreen && verticalDominates && totalDy < 0f) {
                                    mode = 6
                                    velocityTracker.resetTracking()
                                    lastVelocityY = 0f
                                    lastSwipeTotalDy = totalDy
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, pos)
                                    if (totalDy.isFinite()) {
                                        currentFullscreenSwipeDeltaCallback?.invoke(true, totalDy)
                                    }
                                } else if (canFullscreenSwipeDownExit && verticalDominates && totalDy > 0f) {
                                    mode = 7
                                    velocityTracker.resetTracking()
                                    lastVelocityY = 0f
                                    lastSwipeTotalDy = totalDy
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, pos)
                                    if (totalDy.isFinite()) {
                                        currentFullscreenSwipeDeltaCallback?.invoke(false, totalDy)
                                    }
                                } else {
                                    mode = 5
                                    break
                                }
                            }
                        } else if (mode == 1) {
                            change.consume()
                            val deltaFraction = -stepDy / (heightF * 0.75f).coerceAtLeast(1f)
                            currentBrightness = (currentBrightness + deltaFraction).coerceIn(0.01f, 1.0f)
                            (context as? Activity)?.window?.let { win ->
                                val lp = win.attributes
                                lp.screenBrightness = currentBrightness
                                win.attributes = lp
                            }
                            hasOverriddenWindowBrightness = true
                            gestureHudFraction = currentBrightness
                            gestureHudPercent = (currentBrightness * 100f).roundToInt().coerceIn(0, 100)
                        } else if (mode == 2) {
                            change.consume()
                            val deltaFraction = -stepDy / (heightF * 0.75f).coerceAtLeast(1f)
                            volumeAccumulator = (volumeAccumulator + deltaFraction).coerceIn(0f, 1f)
                            val targetIdx = (volumeAccumulator * maxStreamVolume).roundToInt().coerceIn(0, maxStreamVolume)
                            if (targetIdx != lastAppliedVolumeIndex) {
                                lastAppliedVolumeIndex = targetIdx
                                runCatching {
                                    audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetIdx, 0)
                                }
                            }
                            gestureHudFraction = volumeAccumulator
                            gestureHudPercent = (volumeAccumulator * 100f).roundToInt().coerceIn(0, 100)
                        } else if (mode == 3) {
                            val deltaCb = currentDragDeltaCallback
                            if (currentIsFullscreen || currentIsFullyMinimized || currentIsDraggingSlider || deltaCb == null) {
                                break
                            }
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, pos)
                            val trackedVel = velocityTracker.calculateVelocity().y
                            if (trackedVel.isFinite()) {
                                lastVelocityY = trackedVel
                            }
                            if (stepDy.isFinite()) {
                                deltaCb(stepDy)
                            }
                        } else if (mode == 6 || mode == 7) {
                            if (change.isConsumed || (mode == 7 && currentFullscreenZoomTarget > 1.01f)) {
                                currentFullscreenSwipeEndCallback?.invoke(mode == 6, false)
                                mode = 5
                                break
                            }
                            change.consume()
                            lastSwipeTotalDy = totalDy
                            velocityTracker.addPosition(change.uptimeMillis, pos)
                            val trackedVel = velocityTracker.calculateVelocity().y
                            if (trackedVel.isFinite()) {
                                lastVelocityY = trackedVel
                            }
                            if (totalDy.isFinite()) {
                                currentFullscreenSwipeDeltaCallback?.invoke(mode == 6, totalDy)
                            }
                        }
                    }
                } finally {
                    when (mode) {
                        1, 2 -> {
                            isGestureHudDragging = false
                            gestureHudReleaseTick = SystemClock.uptimeMillis()
                        }
                        3 -> {
                            val trackedVel = velocityTracker.calculateVelocity().y
                            val finalVel = if (trackedVel.isFinite() && kotlin.math.abs(trackedVel) > 1f) {
                                trackedVel
                            } else {
                                lastVelocityY
                            }
                            currentDragEndCallback?.invoke(finalVel)
                        }
                        4 -> {
                            isHold2xActive = false
                            NativeYouTubePlayerEngine.endTemporarySpeedBoost()
                        }
                        6 -> {
                            val trackedVel = velocityTracker.calculateVelocity().y
                            val finalVel = if (trackedVel.isFinite() && kotlin.math.abs(trackedVel) > 1f) {
                                trackedVel
                            } else {
                                lastVelocityY
                            }
                            val shouldEnterFullscreen = !currentIsFullscreen &&
                                (lastSwipeTotalDy <= -swipeFullscreenDistancePx ||
                                    (finalVel < -500f && lastSwipeTotalDy <= -swipeFullscreenMinFlickPx))
                            if (shouldEnterFullscreen) {
                                markControlInteraction()
                                NativeYouTubePlayerEngine.setFullscreen(true)
                            }
                            currentFullscreenSwipeEndCallback?.invoke(true, shouldEnterFullscreen)
                        }
                        7 -> {
                            val trackedVel = velocityTracker.calculateVelocity().y
                            val finalVel = if (trackedVel.isFinite() && kotlin.math.abs(trackedVel) > 1f) {
                                trackedVel
                            } else {
                                lastVelocityY
                            }
                            val shouldExitFullscreen = currentIsFullscreen &&
                                currentFullscreenZoomTarget <= 1.01f &&
                                (lastSwipeTotalDy >= swipeFullscreenDistancePx ||
                                    (finalVel > 500f && lastSwipeTotalDy >= swipeFullscreenMinFlickPx))
                            if (shouldExitFullscreen) {
                                markControlInteraction()
                                NativeYouTubePlayerEngine.setFullscreen(false)
                            }
                            currentFullscreenSwipeEndCallback?.invoke(false, shouldExitFullscreen)
                        }
                    }
                }
            }
        }

        // 3. Transparent Tap-Anywhere, Brightness/Volume Swipe, Hold-for-2x & Portrait Minimize Gesture Catcher
        if (!isFullyMinimized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
                    .background(Color.Transparent)
                    .then(buildPlayerGestureModifier(isControlsOverlayLayer = false))
                    .testTag("native_yt_tap_overlay")
            )
        }

        // Theme-independent dark glass tokens for video player overlays (always legible over bright or dark video frames)
        val playerPillFill = Color(0xCC11161F)
        val playerPillBorder = Color.White.copy(alpha = 0.20f)
        val playerPillActiveEmerald = Color(0xFF10B981)
        val playerPillActiveBlue = Color(0xFF3B82F6)
        val playerLiveCrimson = Color(0xFFFF2B2B)
        val playerTrackActive = if (playerState.isLive) playerLiveCrimson else Color(0xFF34D399)
        val playerTrackBuffered = Color.White.copy(alpha = 0.42f)
        val playerTrackInactive = Color.White.copy(alpha = 0.28f)
        val playerPanelSurface = Color(0xEE11161F)
        val playerPanelChipUnselected = Color(0xFF1E2636)

        // 4. Native Bravo Video Controls Overlay (subtle translucent scrim when tapped open, transparent when hidden)
        val isLandscapeFullscreen = playerState.isFullscreen && !playerState.isPortraitVideo
        val fullscreenTopSafeModifier = if (playerState.isFullscreen) {
            Modifier.windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
        } else {
            Modifier
        }
        val fullscreenBottomSafeModifier = if (playerState.isFullscreen) {
            Modifier.windowInsetsPadding(
                WindowInsets.navigationBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
            )
        } else {
            Modifier
        }

        if (controlsOverlayAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(3f)
                    .graphicsLayer { alpha = controlsOverlayAlpha }
                    .background(if (shouldShowFullControls) Color(0x4A000000) else Color.Transparent)
                    .then(
                        if (shouldShowFullControls) {
                            buildPlayerGestureModifier(isControlsOverlayLayer = true)
                        } else {
                            Modifier
                        }
                    )
            ) {
                // Top Control Bar anchored strictly at TopCenter with fullscreen status-bar / cutout safe-area padding
                // and a smooth top gradient scrim so uniform pills remain crisp and never crowd camera cutouts.
                val topControlPillHeight = 32.dp
                val topControlPillShape = RoundedCornerShape(10.dp)
                val topControlLabelStyle = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x99000000), Color.Transparent)
                            )
                        )
                        .then(fullscreenTopSafeModifier)
                        .padding(
                            start = 10.dp,
                            end = 10.dp,
                            top = if (playerState.isFullscreen) 12.dp else 8.dp,
                            bottom = 10.dp
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isLandscapeFullscreen) Arrangement.SpaceBetween else Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isLandscapeFullscreen) {
                            Text(
                                text = playerState.stream?.title ?: "Loading video…",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                                                        // CC (Subtitles) Toggle Pill — OFF by default
                            Surface(
                                shape = topControlPillShape,
                                color = if (playerState.captionsEnabled) playerPillActiveEmerald else playerPillFill,
                                border = BorderStroke(
                                    1.dp,
                                    if (playerState.captionsEnabled) Color.White.copy(alpha = 0.45f) else playerPillBorder
                                ),
                                modifier = Modifier
                                    .height(topControlPillHeight)
                                    .clip(topControlPillShape)
                                    .clickable {
                                        markControlInteraction()
                                        if (!playerState.captionsEnabled &&
                                            playerState.isVideoReadyForDisplay &&
                                            playerState.availableCaptionTracks.isEmpty()
                                        ) {
                                            activeInTreeMenu = InTreePlayerMenu.SUBTITLES
                                        }
                                        NativeYouTubePlayerEngine.toggleCaptions()
                                    }
                                    .testTag("native_yt_cc_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (playerState.captionsEnabled) {
                                            Icons.Rounded.ClosedCaption
                                        } else {
                                            Icons.Rounded.ClosedCaptionDisabled
                                        },
                                        contentDescription = if (playerState.captionsEnabled) "Disable Subtitles" else "Enable Subtitles",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val activeLang = playerState.activeCaptionLanguageCode
                                    val ccPillLabel = if (playerState.captionsEnabled && !activeLang.isNullOrBlank()) {
                                        "CC•${activeLang.uppercase()}"
                                    } else {
                                        "CC"
                                    }
                                    Text(
                                        text = ccPillLabel,
                                        style = topControlLabelStyle,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Gear (Settings) Icon Button -> opens smooth bottom sheet with all remaining controls
                            val settingsSheetOpen = activeInTreeMenu != InTreePlayerMenu.NONE
                            Surface(
                                shape = topControlPillShape,
                                color = if (settingsSheetOpen) playerPillActiveEmerald else playerPillFill,
                                border = BorderStroke(
                                    1.dp,
                                    if (settingsSheetOpen || sleepTimerState.isActive) {
                                        Color.White.copy(alpha = 0.45f)
                                    } else {
                                        playerPillBorder
                                    }
                                ),
                                modifier = Modifier
                                    .height(topControlPillHeight)
                                    .clip(topControlPillShape)
                                    .clickable {
                                        markControlInteraction()
                                        activeInTreeMenu = if (settingsSheetOpen) {
                                            InTreePlayerMenu.NONE
                                        } else {
                                            InTreePlayerMenu.SETTINGS
                                        }
                                    }
                                    .testTag("native_yt_settings_gear_button")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 9.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Player Settings",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
 }
                    }
                }

                // Center Control Column: Reconnect Live / Live Stream Ended pill + Rewind / Play-Pause / Forward
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    if (playerState.isLiveStreamEnded) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xEE11161F),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("native_yt_live_ended_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF94A3B8))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Live stream ended",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    } else if (playerState.showReconnectLivePill) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = playerLiveCrimson,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    markControlInteraction()
                                    NativeYouTubePlayerEngine.reconnectLiveStream(context, coolEcoMode)
                                }
                                .testTag("native_yt_reconnect_live_pill")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reconnect Live",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Reconnect Live",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                                       Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable {
                                    markControlInteraction()
                                    val handled = NativeYouTubePlayerEngine.onSkipPreviousRequested?.invoke() == true
                                    if (!handled) {
                                        NativeYouTubePlayerEngine.seekToMs(0L)
                                    }
                                }
                                .testTag("native_yt_skip_previous")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous video",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        BravoCenterPlayPauseButton(
                            isPlaying = playerState.isPlaying,
                            isLive = playerState.isLive,
                            isEnded = playerState.isVideoEnded,
                            playerLiveCrimson = playerLiveCrimson,
                            playerPillActiveEmerald = playerPillActiveEmerald,
                            onTogglePlayPause = {
                                markControlInteraction()
                                NativeYouTubePlayerEngine.togglePlayPause()
                            }
                        )

                        Surface(
                            shape = CircleShape,
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable {
                                    markControlInteraction()
                                    NativeYouTubePlayerEngine.onSkipNextRequested?.invoke()
                                }
                                .testTag("native_yt_skip_next")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next video",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
               }

                // Bottom Bar isolated in a tiny leaf composable so playback progress ticks & scrub drag offsets
                // NEVER recompose the outer player, Watch sheet, Up Next list, Comments, or feed grids.
                // Anchored strictly at BottomCenter with fullscreen navigation-bar safe-area padding & bottom scrim.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xB3000000))
                            )
                        )
                        .then(fullscreenBottomSafeModifier)
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = 14.dp,
                            bottom = if (playerState.isFullscreen) 14.dp else 4.dp
                        )
                ) {
                    BravoPlayerBottomSeekbarSection(
                        isLive = playerState.isLive,
                        isDvrEnabled = playerState.isDvrEnabled,
                        isAtLiveEdge = playerState.isAtLiveEdge,
                        isMuted = playerState.isMuted,
                        isFullscreen = playerState.isFullscreen,
                        isDraggingSlider = isDraggingSlider,
                        lastControlInteractionMs = lastControlInteractionMs,
                        playerPillFill = playerPillFill,
                        playerPillBorder = playerPillBorder,
                        playerPillActiveBlue = playerPillActiveBlue,
                        playerLiveCrimson = playerLiveCrimson,
                        playerTrackActive = playerTrackActive,
                        playerTrackBuffered = playerTrackBuffered,
                        playerTrackInactive = playerTrackInactive,
                        onDraggingSliderChanged = { dragging ->
                            isDraggingSlider = dragging
                            lastInteractionTick = System.currentTimeMillis()
                        },
                        onMarkControlInteraction = markControlInteraction,
                        onClearInTreeMenu = { activeInTreeMenu = InTreePlayerMenu.NONE },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                           
        }
        }

        // 4b. Leaf Centered Frosted Buffering Wheel (pass-through — never intercepts touches)
        BravoCenteredBufferingOverlay(
            isCompactMiniMode = isCompactMiniMode,
            isFullyMinimized = isFullyMinimized,
            isVideoReadyForDisplay = playerState.isVideoReadyForDisplay,
            isAudioOnlyMode = playerState.isAudioOnlyMode,
            hasFatalPlaybackError = playerState.hasFatalPlaybackError,
            isInTreeMenuOpen = activeInTreeMenu != InTreePlayerMenu.NONE,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(5f)
        )

               // 5. Smooth YouTube-Style In-Tree Bottom Sheet for Settings, Quality, Speed, Captions, Audio Track & Sleep Timer
               AnimatedVisibility(
            visible = renderSettingsSheetLocally &&
                !isCompactMiniMode &&
                activeInTreeMenu != InTreePlayerMenu.NONE &&
                (playerState.isVideoReadyForDisplay || playerState.stream != null),
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(150, easing = FastOutSlowInEasing)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(8f)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        markControlInteraction()
                        activeInTreeMenu = InTreePlayerMenu.NONE
                    }
            ) {
                val maxSheetHeight = if (playerState.isFullscreen) {
                    (maxHeight * 0.82f).coerceAtLeast(220.dp)
                } else {
                    (maxHeight * 0.92f).coerceAtLeast(180.dp)
                }
                val isLiveSpeedLocked = playerState.isLive && (playerState.isAtLiveEdge || !playerState.isDvrEnabled)
                val speedLabel = if (isLiveSpeedLocked) {
                    "1x"
                } else if (playerState.playbackSpeed % 1f == 0f) {
                    "${playerState.playbackSpeed.toInt()}x"
                } else {
                    "${playerState.playbackSpeed}x"
                }
                val qualitySummary = if (playerState.isBackgroundDataSaverActive && playerState.isMusicSessionActive) {
                    "Data Saver (144p)"
                } else {
                    playerState.resolvedQualityBadge
                }
                val captionsSummary = when {
                    playerState.captionsEnabled && !playerState.activeCaptionLanguageCode.isNullOrBlank() ->
                        "On (${playerState.activeCaptionLanguageCode!!.uppercase()})"
                    playerState.captionsEnabled -> "On"
                    playerState.availableCaptionTracks.isEmpty() -> "Unavailable"
                    else -> "Off"
                }

                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = Color(0xF5181C24),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .animateEnterExit(
                            enter = slideInVertically(
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) { it },
                            exit = slideOutVertically(
                                animationSpec = tween(190, easing = FastOutSlowInEasing)
                            ) { it }
                        )
                        .then(fullscreenBottomSafeModifier)
                        .padding(horizontal = if (playerState.isFullscreen || isTablet) 16.dp else 6.dp)
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .heightIn(max = maxSheetHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume click inside sheet */ }
                        .testTag("native_yt_settings_bottom_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        // Top Drag Handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(top = 2.dp, bottom = 8.dp)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f))
                        )

                        if (activeInTreeMenu != InTreePlayerMenu.SETTINGS) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    IconButton(
                                        onClick = {
                                            markControlInteraction()
                                            activeInTreeMenu = InTreePlayerMenu.SETTINGS
                                        },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .testTag("native_yt_sheet_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back to settings",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = when (activeInTreeMenu) {
                                            InTreePlayerMenu.SUBTITLES -> "Captions"
                                            InTreePlayerMenu.QUALITY -> "Quality"
                                            InTreePlayerMenu.SPEED -> "Playback speed"
                                            InTreePlayerMenu.AUDIO_TRACK -> "Audio track"
                                            InTreePlayerMenu.SLEEP_TIMER -> "Sleep timer"
                                            else -> ""
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        markControlInteraction()
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close menu",
                                        tint = Color(0xFFCBD5E1),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        when (activeInTreeMenu) {
                            InTreePlayerMenu.SETTINGS -> {
                                @Composable
                                fun SettingsSheetRow(
                                    icon: androidx.compose.ui.graphics.vector.ImageVector,
                                    title: String,
                                    valueText: String = "",
                                    enabled: Boolean = true,
                                    highlightValue: Boolean = false,
                                    showChevron: Boolean = true,
                                    testTag: String? = null,
                                    onClick: () -> Unit
                                ) {
                                    val contentAlpha = if (enabled) 1f else 0.45f
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(enabled = enabled, onClick = onClick)
                                            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                                            .padding(horizontal = 8.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = title,
                                                tint = Color.White.copy(alpha = contentAlpha),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = Color.White.copy(alpha = contentAlpha),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (valueText.isNotBlank()) {
                                                Text(
                                                    text = valueText,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (highlightValue) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    color = if (highlightValue) {
                                                        Color(0xFF34D399)
                                                    } else {
                                                        Color(0xFFCBD5E1).copy(alpha = contentAlpha)
                                                    },
                                                    maxLines = 1
                                                )
                                            }
                                            if (showChevron) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ChevronRight,
                                                    contentDescription = null,
                                                    tint = Color(0xFFCBD5E1).copy(alpha = contentAlpha),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // 1. Quality
                                SettingsSheetRow(
                                    icon = Icons.Rounded.Tune,
                                    title = "Quality",
                                    valueText = qualitySummary,
                                    testTag = "native_yt_quality_button",
                                    onClick = {
                                        markControlInteraction()
                                        activeInTreeMenu = InTreePlayerMenu.QUALITY
                                    }
                                )

                                // 2. Playback speed
                                SettingsSheetRow(
                                    icon = Icons.Rounded.Speed,
                                    title = "Playback speed",
                                    valueText = speedLabel,
                                    enabled = !isLiveSpeedLocked,
                                    testTag = "native_yt_speed_button",
                                    onClick = {
                                        markControlInteraction()
                                        activeInTreeMenu = InTreePlayerMenu.SPEED
                                    }
                                )

                                // 3. Captions
                                SettingsSheetRow(
                                    icon = Icons.Rounded.ClosedCaption,
                                    title = "Captions",
                                    valueText = captionsSummary,
                                    highlightValue = playerState.captionsEnabled,
                                    testTag = "native_yt_sheet_captions_row",
                                    onClick = {
                                        markControlInteraction()
                                        activeInTreeMenu = InTreePlayerMenu.SUBTITLES
                                    }
                                )

                                // 4. Audio track (only when video has multiple audio tracks)
                                if (playerState.availableAudioTracks.size > 1) {
                                    SettingsSheetRow(
                                        icon = Icons.Rounded.RecordVoiceOver,
                                        title = "Audio track",
                                        valueText = playerState.activeAudioTrackLabel.ifBlank { "Default" },
                                        testTag = "native_yt_audio_track_button",
                                        onClick = {
                                            markControlInteraction()
                                            activeInTreeMenu = InTreePlayerMenu.AUDIO_TRACK
                                        }
                                    )
                                }

                                // 5. Sleep timer
                                SettingsSheetRow(
                                    icon = Icons.Rounded.Bedtime,
                                    title = "Sleep timer",
                                    valueText = if (sleepTimerState.isActive) sleepTimerState.formatCompactLabel() else "Off",
                                    highlightValue = sleepTimerState.isActive,
                                    testTag = "native_yt_sleep_timer_button",
                                    onClick = {
                                        markControlInteraction()
                                        activeInTreeMenu = InTreePlayerMenu.SLEEP_TIMER
                                    }
                                )

                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )

                                // 6. Autoplay next
                                SettingsSheetRow(
                                    icon = Icons.Rounded.PlayArrow,
                                    title = "Autoplay next",
                                    valueText = if (autoplayNextEnabled) "ON" else "OFF",
                                    highlightValue = autoplayNextEnabled,
                                    showChevron = false,
                                    testTag = "native_yt_autoplay_button",
                                    onClick = {
                                        markControlInteraction()
                                        val nextEnabled = !autoplayNextEnabled
                                        MainActivity.setAutoplayNextEnabled(context, nextEnabled)
                                        autoplayFeedbackText = if (nextEnabled) "Autoplay is ON" else "Autoplay is OFF"
                                        autoplayFeedbackTick = System.currentTimeMillis()
                                    }
                                )

                                // 7. Audio-only / Background Audio mode
                                SettingsSheetRow(
                                    icon = Icons.Rounded.GraphicEq,
                                    title = "Audio-only mode",
                                    valueText = if (playerState.isAudioOnlyMode) "ON" else "OFF",
                                    highlightValue = playerState.isAudioOnlyMode,
                                    showChevron = false,
                                    testTag = "native_yt_sheet_audio_only_row",
                                    onClick = {
                                        markControlInteraction()
                                        val nextOpt = if (playerState.isAudioOnlyMode) {
                                            NativeYouTubePlayerEngine.getLastNonAudioQuality()
                                        } else {
                                            YouTubeQualityOption.AUDIO_ONLY
                                        }
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                        NativeYouTubePlayerEngine.selectQuality(
                                            context = context,
                                            option = nextOpt,
                                            coolEcoMode = coolEcoMode
                                        )
                                    }
                                )
                                                            SettingsSheetRow(
                                icon = Icons.Rounded.HighQuality,
                                title = "Native Background Audio",
                                                               valueText = when {
                                    playerState.isNativeBackgroundAudioActive -> "ACTIVE"
                                    playerState.nativeBackgroundAudioEnabled -> "ON"
                                    else -> "OFF"
                                },
 highlightValue = playerState.nativeBackgroundAudioEnabled,
                                showChevron = false,
                                testTag = "native_yt_native_bg_audio_row",
                                onClick = {
                                    markControlInteraction()
                                    NativeYouTubePlayerEngine.toggleNativeBackgroundAudio(context)
                                }
                            )

                            SettingsSheetRow(
                                icon = Icons.Rounded.Brightness6,
                                title = "Ambient mode",
                                valueText = if (playerState.ambientModeEnabled) "ON" else "OFF",
                                highlightValue = playerState.ambientModeEnabled,
                                showChevron = false,
                                testTag = "native_yt_ambient_mode_row",
                                onClick = { NativeYouTubePlayerEngine.toggleAmbientMode(context) }
                            )

                                // 8. Mute audio
                                SettingsSheetRow(
                                    icon = if (playerState.isMuted) {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    title = "Mute audio",
                                    valueText = if (playerState.isMuted) "Muted" else "Off",
                                    highlightValue = playerState.isMuted,
                                    showChevron = false,
                                    testTag = "native_yt_mute_button",
                                    onClick = {
                                        markControlInteraction()
                                        NativeYouTubePlayerEngine.toggleMute()
                                    }
                                )

                                // 9. Picture-in-Picture
                                if (showManualPipButton && onEnterPip != null && !isInPipMode && !playerState.isAudioOnlyMode) {
                                    SettingsSheetRow(
                                        icon = Icons.Rounded.PictureInPictureAlt,
                                        title = "Picture-in-Picture",
                                        valueText = "Open",
                                        showChevron = false,
                                        testTag = "watch_pip_button",
                                        onClick = {
                                            markControlInteraction()
                                            activeInTreeMenu = InTreePlayerMenu.NONE
                                            onEnterPip()
                                        }
                                    )
                                }
                            }

                            InTreePlayerMenu.SUBTITLES -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val isOffSelected = !playerState.captionsEnabled
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isOffSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isOffSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                markControlInteraction()
                                                NativeYouTubePlayerEngine.setCaptionsEnabled(false)
                                            }
                                            .testTag("native_yt_subtitle_off_option")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Text(
                                                text = "Off",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                color = Color.White
                                            )
                                            if (isOffSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (playerState.availableCaptionTracks.isEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = playerPanelChipUnselected,
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("native_yt_no_subtitles_notice")
                                        ) {
                                            Text(
                                                text = "No subtitles available for this video",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = Color(0xFFCBD5E1),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    } else {
                                        playerState.availableCaptionTracks.forEach { track ->
                                            val isTrackSelected = playerState.captionsEnabled &&
                                                (playerState.activeCaptionLanguageCode.equals(track.languageCode, ignoreCase = true) ||
                                                    (playerState.activeCaptionLanguageCode == null && track == playerState.availableCaptionTracks.first()))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isTrackSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isTrackSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        markControlInteraction()
                                                        NativeYouTubePlayerEngine.setCaptionsEnabled(
                                                            enabled = true,
                                                            languageCode = track.languageCode
                                                        )
                                                    }
                                                    .testTag("native_yt_subtitle_track_${track.languageCode}")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                ) {
                                                    Text(
                                                        text = track.menuLabel,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 12.sp
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = Color.White
                                                    )
                                                    if (isTrackSelected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            InTreePlayerMenu.QUALITY -> {
                                val allOptions = YouTubeQualityOption.resolveDynamicMenuOptions(
                                    playerState.availableYtQualityLevels
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    allOptions.chunked(2).forEach { rowItems ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            rowItems.forEach { option ->
                                                val selected = playerState.selectedQuality == option
                                                val optionDisplayLabel = YouTubeQualityOption.displayLabelForMenu(
                                                    option = option,
                                                    reportedYtLevels = playerState.availableYtQualityLevels
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (selected) playerPillActiveEmerald else playerPanelChipUnselected,
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            markControlInteraction()
                                                            activeInTreeMenu = InTreePlayerMenu.NONE
                                                            NativeYouTubePlayerEngine.selectQuality(
                                                                context = context,
                                                                option = option,
                                                                coolEcoMode = coolEcoMode
                                                            )
                                                        }
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                                    ) {
                                                        Text(
                                                            text = optionDisplayLabel,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                                fontSize = 11.5.sp
                                                            ),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            color = Color.White
                                                        )
                                                        if (selected) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Check,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (rowItems.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }

                                    HorizontalDivider(
                                        color = Color.White.copy(alpha = 0.12f),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = playerPillFill,
                                        border = BorderStroke(
                                            1.dp,
                                            if (playerState.maxAudioQualityEnabled) {
                                                Color(0xFF34D399).copy(alpha = 0.55f)
                                            } else {
                                                Color.White.copy(alpha = 0.16f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                markControlInteraction()
                                                NativeYouTubePlayerEngine.toggleMaxAudioQuality(context)
                                            }
                                            .testTag("native_yt_max_audio_toggle")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Text(
                                                text = "High-Quality Audio (Max Bitrate)",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (playerState.maxAudioQualityEnabled) "ON" else "OFF",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = if (playerState.maxAudioQualityEnabled) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = playerPillFill,
                                        border = BorderStroke(
                                            1.dp,
                                            if (playerState.audioFadeEnabled) {
                                                Color(0xFF34D399).copy(alpha = 0.55f)
                                            } else {
                                                Color.White.copy(alpha = 0.16f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                markControlInteraction()
                                                NativeYouTubePlayerEngine.toggleAudioFade(context)
                                            }
                                            .testTag("native_yt_audio_fade_toggle")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        ) {
                                            Text(
                                                text = "Smooth Audio Fade",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (playerState.audioFadeEnabled) "ON" else "OFF",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                ),
                                                color = if (playerState.audioFadeEnabled) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                            )
                                        }
                                    }
                                }
                            }

                                                       InTreePlayerMenu.SPEED -> {
                                VidTubeCustomSpeedMenuContent(
                                    currentSpeed = playerState.playbackSpeed,
                                    playerPillActiveBlue = playerPillActiveBlue,
                                    playerPanelChipUnselected = playerPanelChipUnselected,
                                    onSelectSpeed = { spd ->
                                        markControlInteraction()
                                        NativeYouTubePlayerEngine.cycleOrSelectPlaybackSpeed(spd)
                                    }
                                )
                            }

                            InTreePlayerMenu.AUDIO_TRACK -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("native_yt_audio_track_list")
                                ) {
                                    playerState.availableAudioTracks.forEach { track ->
                                        val isSelected = track.isActive
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    markControlInteraction()
                                                    NativeYouTubePlayerEngine.selectAudioTrack(track.index)
                                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                                }
                                                .testTag("native_yt_audio_track_option_${track.index}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = track.name,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = Color.White,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isSelected) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Active audio track",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            InTreePlayerMenu.SLEEP_TIMER -> {
                                VidTubeSleepTimerMenuContent(
                                    sleepState = sleepTimerState,
                                    playerPillFill = playerPillFill,
                                    playerPillBorder = playerPillBorder,
                                    playerPillActiveEmerald = playerPillActiveEmerald,
                                    playerPillActiveBlue = playerPillActiveBlue,
                                    playerPanelChipUnselected = playerPanelChipUnselected,
                                    onSelectPresetMinutes = { mins ->
                                        SleepTimerManager.startCountdown(mins, context)
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                    },
                                    onSelectEndOfVideo = {
                                        SleepTimerManager.startEndOfVideo(context)
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                    },
                                    onExtendMinutes = { extra ->
                                        SleepTimerManager.extendByMinutes(extra)
                                    },
                                    onTurnOff = {
                                        SleepTimerManager.cancel(showFeedback = true)
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                    },
                                    onCustomMinutesChanged = { customMins ->
                                        SleepTimerManager.setCustomDurationMinutes(customMins, context)
                                    },
                                    onStartCustomDuration = { customMins ->
                                        SleepTimerManager.startCountdown(customMins, context)
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                    },
                                    onToggleFadeOutAudio = { enabled ->
                                        SleepTimerManager.setFadeOutAudio(enabled, context)
                                    },
                                    onToggleFinishCurrentVideo = { enabled ->
                                        SleepTimerManager.setFinishCurrentVideo(enabled, context)
                                    },
                                    onInteraction = markControlInteraction
                                )
                            }

                            InTreePlayerMenu.NONE -> Unit
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        // 6. Opaque Bravo Loading / Error Curtain at zIndex(10f)
        //    Isolated in a leaf composable so 500ms progress polling never recomposes the root player,
        //    and hard-guarded to force-dismiss whenever `isVideoReadyForDisplay`, `isPlaying`, or
        //    `currentTimeSeconds > 0.3f` (`positionMs > 300L`).
        BravoVideoLoadingCurtainOverlay(
            playerState = playerState,
            isCompactMiniMode = isCompactMiniMode,
            coolEcoMode = coolEcoMode,
            tabId = tabId,
            playerPillActiveEmerald = playerPillActiveEmerald,
            playerPanelChipUnselected = playerPanelChipUnselected,
            onSwitchToWebPlayer = onSwitchToWebPlayer
        )
            // Left / Right Double-Tap ±10s Seek Feedback Pill
        AnimatedVisibility(
            visible = doubleTapSeekSide != 0 && !isCompactMiniMode && !isFullyMinimized && !isInPipMode,
            enter = fadeIn(tween(90)) + scaleIn(tween(90), initialScale = 0.9f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.94f),
            modifier = Modifier
                .align(if (doubleTapDisplaySide < 0) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 28.dp)
                .zIndex(28f)
        ) {
            val isForward = doubleTapDisplaySide > 0
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("native_yt_double_tap_seek_pill")
            ) {
                Text(
                    text = if (isForward) "+${doubleTapDisplaySeconds}s »" else "« -${doubleTapDisplaySeconds}s",
                style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }


        // Centered Dark Frosted Brightness / Volume Gesture HUD Pill (visible while dragging + 600ms after release)
        AnimatedVisibility(
            visible = activeGestureHudType != 0 && !isCompactMiniMode && !isFullyMinimized && !isInPipMode,
            enter = fadeIn(tween(110)) + scaleIn(tween(110), initialScale = 0.94f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.95f),
            modifier = Modifier
                .align(Alignment.Center)
                .zIndex(28f)
        ) {
            val isBrightnessHud = activeGestureHudType == 1
            val hudIcon = when {
                isBrightnessHud -> Icons.Rounded.Brightness6
                gestureHudPercent <= 0 -> Icons.AutoMirrored.Rounded.VolumeOff
                gestureHudPercent <= 50 -> Icons.AutoMirrored.Rounded.VolumeDown
                else -> Icons.AutoMirrored.Rounded.VolumeUp
            }
            val clampedFraction = gestureHudFraction.coerceIn(0f, 1f)
                        Surface(
                shape = RoundedCornerShape(12.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("native_yt_gesture_hud_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = hudIcon,
                        contentDescription = if (isBrightnessHud) "Brightness" else "Volume",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .width(78.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clampedFraction)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${gestureHudPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        // Top-Center Dark Frosted Hold-for-2x Temporary Speed Pill
        AnimatedVisibility(
            visible = isHold2xActive && !isCompactMiniMode && !isFullyMinimized && !isInPipMode,
            enter = fadeIn(tween(100)) + scaleIn(tween(100), initialScale = 0.92f),
            exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
                .zIndex(29f)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("native_yt_hold_2x_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "2x speed active",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "2x >>",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        // Top-Center Dark Frosted Fullscreen Pinch-to-Zoom Pill Badge (auto-fades ~1s after release)
        val zoomBadgeTopPadding by animateDpAsState(
            targetValue = if (shouldShowFullControls) 52.dp else 14.dp,
            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            label = "bravo_fullscreen_zoom_badge_top_padding"
        )
        AnimatedVisibility(
            visible = showZoomBadge &&
                playerState.isFullscreen &&
                !isCompactMiniMode &&
                !isFullyMinimized &&
                !isInPipMode,
            enter = fadeIn(tween(110)) + scaleIn(tween(110), initialScale = 0.92f),
            exit = fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .then(fullscreenTopSafeModifier)
                .padding(top = zoomBadgeTopPadding)
                .zIndex(30f)
        ) {
            val zoomBadgeLabel = when {
                fullscreenZoomTarget < 1.06f -> "Original"
                fullscreenHasFillSnap &&
                    kotlin.math.abs(fullscreenZoomTarget - fullscreenFillScale) <= 0.06f -> "Zoomed to fill"
                else -> String.format(java.util.Locale.US, "%.1fx", fullscreenZoomTarget)
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("native_yt_fullscreen_zoom_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = "Video zoom level",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = zoomBadgeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        // Brief lightweight feedback pill when toggling Autoplay Next ("Autoplay is ON" / "Autoplay is OFF")
        AnimatedVisibility(
            visible = autoplayFeedbackText != null &&
                !showZoomBadge &&
                !isCompactMiniMode &&
                !isFullyMinimized &&
                !isInPipMode,
            enter = fadeIn(tween(120)) + scaleIn(tween(120), initialScale = 0.94f),
            exit = fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.95f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .then(fullscreenTopSafeModifier)
                .padding(top = zoomBadgeTopPadding)
                .zIndex(30f)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = playerPillFill,
                border = BorderStroke(
                    1.dp,
                    if (autoplayNextEnabled) playerPillActiveEmerald.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.24f)
                ),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("native_yt_autoplay_feedback_pill")
            ) {
                val isSleepFeedback = autoplayFeedbackText?.contains("sleep", ignoreCase = true) == true ||
                    autoplayFeedbackText?.contains("end of video", ignoreCase = true) == true
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isSleepFeedback -> Icons.Rounded.Bedtime
                            autoplayNextEnabled -> Icons.Rounded.PlayArrow
                            else -> Icons.Rounded.Pause
                        },
                        contentDescription = null,
                        tint = if (isSleepFeedback || autoplayNextEnabled) ShieldEmerald else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = autoplayFeedbackText.orEmpty(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Leaf composable for the center Play/Pause button that collects [NativeYouTubePlayerEngine.isMidPlaybackBuffering]
 * locally so it hides its Play/Pause icon while the centered buffering wheel is spinning (preventing overlap)
 * without recomposing outer player containers or feeds.
 */
@Composable
private fun BravoCenterPlayPauseButton(
    isPlaying: Boolean,
    isLive: Boolean,
    isEnded: Boolean = false,
    playerLiveCrimson: Color,
    playerPillActiveEmerald: Color,
    onTogglePlayPause: () -> Unit
) {
    val isMidBuffering by NativeYouTubePlayerEngine.isMidPlaybackBuffering.collectAsStateWithLifecycle()
    val buttonAlpha by animateFloatAsState(
        targetValue = if (isMidBuffering) 0f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "bravo_center_play_pause_alpha"
    )
    val showReplay = !isPlaying && isEnded && !isLive
    Surface(
        shape = CircleShape,
        color = if (isLive) playerLiveCrimson else playerPillActiveEmerald,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer { alpha = buttonAlpha }
            .clip(CircleShape)
            .clickable(onClick = onTogglePlayPause)
            .testTag("native_yt_play_pause")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = when {
                    isPlaying -> Icons.Rounded.Pause
                    showReplay -> Icons.Rounded.Replay
                    else -> Icons.Rounded.PlayArrow
                },
                contentDescription = when {
                    isPlaying -> "Pause"
                    showReplay -> "Replay"
                    else -> "Play"
                },
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

/**
 * Leaf centered frosted buffering wheel overlay collected strictly inside the Watch player.
 * Pass-through (no pointer/click modifiers) so users can freely tap to toggle controls,
 * pause, seek, or switch quality while playback recovers on poor internet.
 */
@Composable
private fun BravoCenteredBufferingOverlay(
    isCompactMiniMode: Boolean,
    isFullyMinimized: Boolean,
    isVideoReadyForDisplay: Boolean,
    isAudioOnlyMode: Boolean,
    hasFatalPlaybackError: Boolean,
    isInTreeMenuOpen: Boolean,
    modifier: Modifier = Modifier
) {
    val isMidBuffering by NativeYouTubePlayerEngine.isMidPlaybackBuffering.collectAsStateWithLifecycle()
    val showSpinner = isMidBuffering &&
        !isCompactMiniMode &&
        !isFullyMinimized &&
        isVideoReadyForDisplay &&
        !isAudioOnlyMode &&
        !hasFatalPlaybackError &&
        !isInTreeMenuOpen

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        AnimatedVisibility(
            visible = showSpinner,
            enter = fadeIn(tween(durationMillis = 150)),
            exit = fadeOut(tween(durationMillis = 150))
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xAA11161F),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .size(64.dp)
                    .testTag("native_yt_buffering_spinner")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BravoPlayerBottomSeekbarSection(
    isLive: Boolean,
    isDvrEnabled: Boolean,
    isAtLiveEdge: Boolean,
    isMuted: Boolean,
    isFullscreen: Boolean,
    isDraggingSlider: Boolean,
    lastControlInteractionMs: Long,
    playerPillFill: Color,
    playerPillBorder: Color,
    playerPillActiveBlue: Color,
    playerLiveCrimson: Color,
    playerTrackActive: Color,
    playerTrackBuffered: Color,
    playerTrackInactive: Color,
    onDraggingSliderChanged: (Boolean) -> Unit,
    onMarkControlInteraction: () -> Unit,
    onClearInTreeMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressState by NativeYouTubePlayerEngine.progressState.collectAsStateWithLifecycle()
    var sliderDragPosition by remember { mutableFloatStateOf(0f) }

    val liveStartMs = if (isLive) {
        (progressState.liveDvrStartSeconds * 1000.0).toLong().coerceAtLeast(0L)
    } else {
        0L
    }
    val effectiveLiveEdgeMs = if (isLive && progressState.liveEdgeSeconds > 0.0) {
        (progressState.liveEdgeSeconds * 1000.0).toLong().coerceAtLeast(liveStartMs + 1L)
    } else {
        progressState.durationMs.coerceAtLeast(1L)
    }
    val durationMs = if (isLive) effectiveLiveEdgeMs else progressState.durationMs.coerceAtLeast(1L)
    val liveSpanMs = if (isLive) (effectiveLiveEdgeMs - liveStartMs).coerceAtLeast(1L) else durationMs
    val currentPosMs = if (isDraggingSlider) {
        if (isLive) {
            liveStartMs + (sliderDragPosition * liveSpanMs).toLong()
        } else {
            (sliderDragPosition * durationMs).toLong()
        }
    } else {
        progressState.positionMs.coerceIn(liveStartMs, durationMs)
    }
    val behindLiveMs = if (isLive && progressState.liveEdgeSeconds <= 0.0 && !isDraggingSlider) {
        0L
    } else {
        (durationMs - currentPosMs).coerceAtLeast(0L)
    }
    val isEffectivelyAtLiveEdge = !isDvrEnabled || (isAtLiveEdge && !isDraggingSlider) || behindLiveMs <= 15_000L
    val sliderFraction = if (isLive && (!isDvrEnabled || isEffectivelyAtLiveEdge)) {
        1f
    } else if (isLive) {
        ((currentPosMs - liveStartMs).toFloat() / liveSpanMs.toFloat()).coerceIn(0f, 1f)
    } else {
        (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }
    val bufferedFraction = if (isLive) {
        1f
    } else if (progressState.durationMs > 0L) {
             val rawBuffered = if (progressState.bufferedMs > 0L) {
            progressState.bufferedMs.toFloat() / progressState.durationMs.toFloat()
        } else {
            sliderFraction
        }
   rawBuffered.coerceIn(sliderFraction, 1f)
    } else {
        0f
    }

    val canScrubSeekbar = !isLive || isDvrEnabled
    val currentDurationMsState by rememberUpdatedState(durationMs)
    val currentCanScrubSeekbarState by rememberUpdatedState(canScrubSeekbar)
    val currentIsLiveState by rememberUpdatedState(isLive)
    val currentLastControlInteractionMsState by rememberUpdatedState(lastControlInteractionMs)
    val currentOnDraggingSliderChanged by rememberUpdatedState(onDraggingSliderChanged)
    val density = LocalDensity.current
    val animatedTrackHeightDp by animateDpAsState(
        targetValue = if (isDraggingSlider) 5.dp else 3.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "precision_seekbar_track_height"
    )
    val animatedThumbDiameterDp by animateDpAsState(
        targetValue = if (isDraggingSlider) 14.dp else 10.dp,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "precision_seekbar_thumb_size"
    )

    var scrubberWidthPx by remember { mutableIntStateOf(0) }
    var previewBubbleWidthPx by remember { mutableIntStateOf(0) }

    Column(modifier = modifier) {
        // Info & Screen Row (sits ABOVE the seekbar with 12.dp clear vertical buffer)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isLive) {
                    // Crisp tappable LIVE indicator pill (replaces raw current / duration timestamps)
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = playerPillFill,
                        border = BorderStroke(
                            1.dp,
                            if (isEffectivelyAtLiveEdge) playerLiveCrimson.copy(alpha = 0.70f) else playerPillBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .clickable(enabled = !isEffectivelyAtLiveEdge) {
                                onMarkControlInteraction()
                                NativeYouTubePlayerEngine.seekToLiveEdge()
                            }
                            .testTag("native_yt_live_badge_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isEffectivelyAtLiveEdge) playerLiveCrimson else Color(0xFF94A3B8)
                                    )
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            if (isEffectivelyAtLiveEdge) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White
                                )
                            } else {
                                Text(
                                    text = "-${formatDurationMs(behindLiveMs)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = Color(0xFFCBD5E1)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = playerLiveCrimson
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = playerPillFill,
                        border = BorderStroke(1.dp, playerPillBorder)
                    ) {
                        Text(
                            text = "${formatDurationMs(currentPosMs)} / ${formatDurationMs(progressState.durationMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                      }

            // Compact 32.dp Fullscreen Toggle Pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, playerPillBorder),
                modifier = Modifier
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        onMarkControlInteraction()
                        onClearInTreeMenu()
                        NativeYouTubePlayerEngine.setFullscreen(!isFullscreen)
                    }
                    .testTag("native_yt_fullscreen_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = if (isFullscreen) {
                            Icons.Rounded.FullscreenExit
                        } else {
                            Icons.Rounded.Fullscreen
                        },
                        contentDescription = if (isFullscreen) "Exit Fullscreen" else "Enter Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 12.dp clear vertical buffer separating Info & Screen Row from the Precision Seekbar
        Spacer(modifier = Modifier.height(12.dp))

        // Bounded 24.dp Custom Precision Seekbar pinned at the very bottom edge
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .onSizeChanged { scrubberWidthPx = it.width }
        ) {
            // Floating Scrub Preview Bubble directly above the thumb while actively scrubbing
            if (isDraggingSlider && scrubberWidthPx > 0) {
                val thumbX = sliderFraction * scrubberWidthPx.toFloat()
                val maxBubbleX = (scrubberWidthPx - previewBubbleWidthPx).coerceAtLeast(0)
                val clampedBubbleX = (thumbX - (previewBubbleWidthPx / 2f))
                    .toInt()
                    .coerceIn(0, maxBubbleX)
                val bubbleOffsetY = -with(density) { 28.dp.roundToPx() }
                val previewText = if (isLive) {
                    if (behindLiveMs <= 15_000L) "LIVE" else "-${formatDurationMs(behindLiveMs)}"
                } else {
                    formatDurationMs(currentPosMs)
                }

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = Color(0xF211161F),
                    border = BorderStroke(1.dp, playerTrackActive.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .onSizeChanged { previewBubbleWidthPx = it.width }
                        .offset { IntOffset(x = clampedBubbleX, y = bubbleOffsetY) }
                        .testTag("native_yt_scrub_preview_bubble")
                ) {
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            if (!currentCanScrubSeekbarState) {
                                return@awaitEachGesture
                            }
                            down.consume()
                            val trackWidth = size.width.toFloat().coerceAtLeast(1f)
                            val touchSlopPx = viewConfiguration.touchSlop
                            val downTimeMs = SystemClock.uptimeMillis()
                            val withinGraceWindow =
                                (downTimeMs - currentLastControlInteractionMsState) < 250L
                            val initialFraction = (down.position.x / trackWidth).coerceIn(0f, 1f)

                            var hasMovedPastSlop = false
                            var activeFraction = initialFraction
                            var didActivateScrub = false

                            if (!withinGraceWindow) {
                                didActivateScrub = true
                                sliderDragPosition = initialFraction
                                currentOnDraggingSliderChanged(true)
                            }

                            try {
                                var pointerId = down.id
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == pointerId }
                                        ?: event.changes.firstOrNull()
                                        ?: break
                                    pointerId = change.id
                                    change.consume()
                                    if (!change.pressed) {
                                        break
                                    }
                                    val dx = kotlin.math.abs(change.position.x - down.position.x)
                                    if (dx >= touchSlopPx) {
                                        hasMovedPastSlop = true
                                    }
                                    if (hasMovedPastSlop || !withinGraceWindow) {
                                        if (!didActivateScrub) {
                                            didActivateScrub = true
                                            currentOnDraggingSliderChanged(true)
                                        }
                                        activeFraction = (change.position.x / trackWidth).coerceIn(0f, 1f)
                                        sliderDragPosition = activeFraction
                                    }
                                }
                            } finally {
                                if (didActivateScrub) {
                                    val committedFraction = activeFraction.coerceIn(0f, 1f)
                                    currentOnDraggingSliderChanged(false)
                                    if (currentIsLiveState) {
                                        NativeYouTubePlayerEngine.seekLiveByFraction(committedFraction)
                                    } else {
                                        val targetMs = (committedFraction * currentDurationMsState).toLong()
                                        NativeYouTubePlayerEngine.seekToMs(targetMs)
                                    }
                                }
                            }
                        }
                    }
                    .testTag("native_yt_seek_slider")
            ) {
                val trackHeightPx = animatedTrackHeightDp.toPx()
                val thumbRadiusPx = animatedThumbDiameterDp.toPx() / 2f
                val centerY = size.height / 2f
                val trackTop = centerY - (trackHeightPx / 2f)
                val cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
                val totalWidth = size.width.coerceAtLeast(1f)

                // 1. Subtle translucent white background rail
                drawRoundRect(
                    color = playerTrackInactive,
                    topLeft = Offset(0f, trackTop),
                    size = Size(totalWidth, trackHeightPx),
                    cornerRadius = cornerRadius
                )

                // 2. Faint buffered segment slightly ahead of active progress
                val bufferedWidth = (totalWidth * bufferedFraction).coerceIn(0f, totalWidth)
                if (bufferedWidth > 0f) {
                    drawRoundRect(
                        color = playerTrackBuffered,
                        topLeft = Offset(0f, trackTop),
                        size = Size(bufferedWidth, trackHeightPx),
                        cornerRadius = cornerRadius
                    )
                }

                // 3. Vibrant active progress fill (crimson red for LIVE, emerald for VOD)
                val activeWidth = (totalWidth * sliderFraction).coerceIn(0f, totalWidth)
                if (activeWidth > 0f) {
                    drawRoundRect(
                        color = playerTrackActive,
                        topLeft = Offset(0f, trackTop),
                        size = Size(activeWidth, trackHeightPx),
                        cornerRadius = cornerRadius
                    )
                }

                // 4. Crisp circular thumb (10.dp at rest, 14.dp while actively scrubbing; hidden when DVR disabled on live stream)
                if (canScrubSeekbar) {
                    val thumbCenterX = activeWidth.coerceIn(
                        thumbRadiusPx,
                        (totalWidth - thumbRadiusPx).coerceAtLeast(thumbRadiusPx)
                    )
                    if (isDraggingSlider) {
                        drawCircle(
                            color = playerTrackActive.copy(alpha = 0.28f),
                            radius = thumbRadiusPx * 1.45f,
                            center = Offset(thumbCenterX, centerY)
                        )
                    }
                    drawCircle(
                        color = playerTrackActive,
                        radius = thumbRadiusPx,
                        center = Offset(thumbCenterX, centerY)
                    )
                }
            }
        }
    }
}

@Composable
private fun BravoVideoLoadingCurtainOverlay(
    playerState: NativePlayerUiState,
    isCompactMiniMode: Boolean,
    coolEcoMode: Boolean,
    tabId: String,
    playerPillActiveEmerald: Color,
    playerPanelChipUnselected: Color,
    onSwitchToWebPlayer: (videoId: String) -> Unit
) {
    val context = LocalContext.current
    // Snap curtain off in 0ms the exact instant the first video frame renders (isVideoReadyForDisplay == true).
    // Never dismiss early on UNSTARTED / BUFFERING / CUED, and never linger with a fade-out tail.
    val showCurtain = !playerState.isVideoReadyForDisplay && !playerState.isAudioOnlyMode

    if (showCurtain) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(10f)
                .background(Color(0xFF0A0C10))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* block touches to underlying WebView while loading curtain is active */ }
                .testTag("bravo_video_loading_curtain")
        ) {
            if (!playerState.hasFatalPlaybackError) {
                if (isCompactMiniMode) {
                    CircularProgressIndicator(
                        color = Color(0xFF34D399),
                        strokeWidth = 2.25.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF34D399),
                            strokeWidth = 2.75.dp,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (playerState.isLive) "Connecting live stream..." else "Starting video...",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp
                            ),
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            } else {
                // Clean Bravo-styled fallback overlay ONLY if both IFrame and fallback fail after 12 seconds
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Could not load video",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Check your connection or open this video in a browser tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                NativeYouTubePlayerEngine.retryCurrentVideo(
                                    context = context,
                                    coolEcoMode = coolEcoMode
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = playerPillActiveEmerald,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("bravo_video_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Retry", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val vid = playerState.videoId.orEmpty()
                                NativeYouTubePlayerEngine.setFullscreen(false)
                                NativeYouTubePlayerEngine.releaseOrHideForTab(tabId)
                                if (vid.isNotBlank()) {
                                    onSwitchToWebPlayer(vid)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = playerPanelChipUnselected,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                            modifier = Modifier.testTag("bravo_video_open_browser_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Open in Browser Tab", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun BravoPlayerSettingsBottomSheet(
    coolEcoMode: Boolean,
    isCompactMiniMode: Boolean = false,
    showManualPipButton: Boolean = false,
    onEnterPip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
    val sleepTimerState by SleepTimerManager.state.collectAsStateWithLifecycle()
    val autoplayNextEnabled by MainActivity.autoplayNextEnabledState.collectAsStateWithLifecycle()
    val isInPipMode by MainActivity.isInPictureInPictureModeFlow.collectAsStateWithLifecycle()
    var activeInTreeMenu by NativeYouTubePlayerEngine.activeInTreeMenuState
    val isTablet = LocalConfiguration.current.smallestScreenWidthDp >= 600

    val playerPillFill = Color(0xCC11161F)
    val playerPillBorder = Color.White.copy(alpha = 0.20f)
    val playerPillActiveEmerald = Color(0xFF10B981)
    val playerPillActiveBlue = Color(0xFF3B82F6)
    val playerPanelChipUnselected = Color(0xFF1E2636)

    AnimatedVisibility(
        visible = !isCompactMiniMode &&
            !isInPipMode &&
            activeInTreeMenu != InTreePlayerMenu.NONE &&
            (playerState.isVideoReadyForDisplay || playerState.stream != null),
        enter = fadeIn(tween(180, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(150, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    activeInTreeMenu = InTreePlayerMenu.NONE
                }
        ) {
            val maxSheetHeight = (maxHeight * 0.72f).coerceAtLeast(240.dp)
            val isLiveSpeedLocked = playerState.isLive && (playerState.isAtLiveEdge || !playerState.isDvrEnabled)
            val speedLabel = if (isLiveSpeedLocked) {
                "1x"
            } else if (playerState.playbackSpeed % 1f == 0f) {
                "${playerState.playbackSpeed.toInt()}x"
            } else {
                "${playerState.playbackSpeed}x"
            }
            val qualitySummary = if (playerState.isBackgroundDataSaverActive && playerState.isMusicSessionActive) {
                "Data Saver (144p)"
            } else {
                playerState.resolvedQualityBadge
            }
            val captionsSummary = when {
                playerState.captionsEnabled && !playerState.activeCaptionLanguageCode.isNullOrBlank() ->
                    "On (${playerState.activeCaptionLanguageCode!!.uppercase()})"
                playerState.captionsEnabled -> "On"
                playerState.availableCaptionTracks.isEmpty() -> "Unavailable"
                else -> "Off"
            }

            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = Color(0xF7181C24),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .animateEnterExit(
                        enter = slideInVertically(
                            animationSpec = tween(240, easing = FastOutSlowInEasing)
                        ) { it },
                        exit = slideOutVertically(
                            animationSpec = tween(190, easing = FastOutSlowInEasing)
                        ) { it }
                    )
                    .windowInsetsPadding(
                        WindowInsets.navigationBars
                            .union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = if (playerState.isFullscreen || isTablet) 16.dp else 8.dp)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(max = maxSheetHeight)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* consume click inside sheet */ }
                    .testTag("native_yt_settings_bottom_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 2.dp, bottom = 8.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )

                    if (activeInTreeMenu != InTreePlayerMenu.SETTINGS) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = { activeInTreeMenu = InTreePlayerMenu.SETTINGS },
                                    modifier = Modifier
                                        .size(28.dp)
                                        .testTag("native_yt_sheet_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to settings",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = when (activeInTreeMenu) {
                                        InTreePlayerMenu.SUBTITLES -> "Captions"
                                        InTreePlayerMenu.QUALITY -> "Quality"
                                        InTreePlayerMenu.SPEED -> "Playback speed"
                                        InTreePlayerMenu.AUDIO_TRACK -> "Audio track"
                                        InTreePlayerMenu.SLEEP_TIMER -> "Sleep timer"
                                        else -> ""
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = { activeInTreeMenu = InTreePlayerMenu.NONE },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close menu",
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    when (activeInTreeMenu) {
                        InTreePlayerMenu.SETTINGS -> {
                            @Composable
                            fun SettingsSheetRow(
                                icon: androidx.compose.ui.graphics.vector.ImageVector,
                                title: String,
                                valueText: String = "",
                                enabled: Boolean = true,
                                highlightValue: Boolean = false,
                                showChevron: Boolean = true,
                                testTag: String? = null,
                                onClick: () -> Unit
                            ) {
                                val contentAlpha = if (enabled) 1f else 0.45f
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = enabled, onClick = onClick)
                                        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                                        .padding(horizontal = 8.dp, vertical = 11.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = title,
                                            tint = Color.White.copy(alpha = contentAlpha),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = Color.White.copy(alpha = contentAlpha),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (valueText.isNotBlank()) {
                                            Text(
                                                text = valueText,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = if (highlightValue) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                color = if (highlightValue) {
                                                    Color(0xFF34D399)
                                                } else {
                                                    Color(0xFFCBD5E1).copy(alpha = contentAlpha)
                                                },
                                                maxLines = 1
                                            )
                                        }
                                        if (showChevron) {
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = Color(0xFFCBD5E1).copy(alpha = contentAlpha),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsSheetRow(
                                icon = Icons.Rounded.Tune,
                                title = "Quality",
                                valueText = qualitySummary,
                                testTag = "native_yt_quality_button",
                                onClick = { activeInTreeMenu = InTreePlayerMenu.QUALITY }
                            )
                            SettingsSheetRow(
                                icon = Icons.Rounded.Speed,
                                title = "Playback speed",
                                valueText = speedLabel,
                                enabled = !isLiveSpeedLocked,
                                testTag = "native_yt_speed_button",
                                onClick = { activeInTreeMenu = InTreePlayerMenu.SPEED }
                            )
                            SettingsSheetRow(
                                icon = Icons.Rounded.ClosedCaption,
                                title = "Captions",
                                valueText = captionsSummary,
                                highlightValue = playerState.captionsEnabled,
                                testTag = "native_yt_sheet_captions_row",
                                onClick = { activeInTreeMenu = InTreePlayerMenu.SUBTITLES }
                            )
                            if (playerState.availableAudioTracks.size > 1) {
                                SettingsSheetRow(
                                    icon = Icons.Rounded.RecordVoiceOver,
                                    title = "Audio track",
                                    valueText = playerState.activeAudioTrackLabel.ifBlank { "Default" },
                                    testTag = "native_yt_audio_track_button",
                                    onClick = { activeInTreeMenu = InTreePlayerMenu.AUDIO_TRACK }
                                )
                            }
                            SettingsSheetRow(
                                icon = Icons.Rounded.Bedtime,
                                title = "Sleep timer",
                                valueText = if (sleepTimerState.isActive) sleepTimerState.formatCompactLabel() else "Off",
                                highlightValue = sleepTimerState.isActive,
                                testTag = "native_yt_sleep_timer_button",
                                onClick = { activeInTreeMenu = InTreePlayerMenu.SLEEP_TIMER }
                            )

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.10f),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            SettingsSheetRow(
                                icon = Icons.Rounded.PlayArrow,
                                title = "Autoplay next",
                                valueText = if (autoplayNextEnabled) "ON" else "OFF",
                                highlightValue = autoplayNextEnabled,
                                showChevron = false,
                                testTag = "native_yt_autoplay_button",
                                onClick = {
                                    val nextEnabled = !autoplayNextEnabled
                                    MainActivity.setAutoplayNextEnabled(context, nextEnabled)
                                    SleepTimerManager.onSleepTimerFeedback?.invoke(
                                        if (nextEnabled) "Autoplay is ON" else "Autoplay is OFF"
                                    )
                                }
                            )
                            SettingsSheetRow(
                                icon = Icons.Rounded.GraphicEq,
                                title = "Audio-only mode",
                                valueText = if (playerState.isAudioOnlyMode) "ON" else "OFF",
                                highlightValue = playerState.isAudioOnlyMode,
                                showChevron = false,
                                testTag = "native_yt_sheet_audio_only_row",
                                onClick = {
                                    val nextOpt = if (playerState.isAudioOnlyMode) {
                                        NativeYouTubePlayerEngine.getLastNonAudioQuality()
                                    } else {
                                        YouTubeQualityOption.AUDIO_ONLY
                                    }
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                    NativeYouTubePlayerEngine.selectQuality(
                                        context = context,
                                        option = nextOpt,
                                        coolEcoMode = coolEcoMode
                                    )
                                }
                            )
                            SettingsSheetRow(
                                icon = if (playerState.isMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                title = "Mute audio",
                                valueText = if (playerState.isMuted) "Muted" else "Off",
                                highlightValue = playerState.isMuted,
                                showChevron = false,
                                testTag = "native_yt_mute_button",
                                onClick = { NativeYouTubePlayerEngine.toggleMute() }
                            )
                                                        SettingsSheetRow(
                                                                icon = Icons.Rounded.HighQuality,
       title = "Native Background Audio",
                                                                valueText = when {
                                    playerState.isNativeBackgroundAudioActive -> "ACTIVE"
                                    playerState.nativeBackgroundAudioEnabled -> "ON"
                                    else -> "OFF"
                                },
highlightValue = playerState.nativeBackgroundAudioEnabled,
                                showChevron = false,
                                testTag = "native_yt_native_bg_audio_row",
                                onClick = { NativeYouTubePlayerEngine.toggleNativeBackgroundAudio(context) }
                            )

                            if (showManualPipButton && onEnterPip != null && !playerState.isAudioOnlyMode) {
                                SettingsSheetRow(
                                    icon = Icons.Rounded.PictureInPictureAlt,
                                    title = "Picture-in-Picture",
                                    valueText = "Open",
                                    showChevron = false,
                                    testTag = "watch_pip_button",
                                    onClick = {
                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                        onEnterPip()
                                    }
                                )
                            }
                        }

                        InTreePlayerMenu.SUBTITLES -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val isOffSelected = !playerState.captionsEnabled
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isOffSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isOffSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { NativeYouTubePlayerEngine.setCaptionsEnabled(false) }
                                        .testTag("native_yt_subtitle_off_option")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = "Off",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.sp
                                            ),
                                            color = Color.White
                                        )
                                        if (isOffSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                                if (playerState.availableCaptionTracks.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = playerPanelChipUnselected,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "No subtitles available for this video",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = Color(0xFFCBD5E1),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                } else {
                                    playerState.availableCaptionTracks.forEach { track ->
                                        val isTrackSelected = playerState.captionsEnabled &&
                                            (playerState.activeCaptionLanguageCode.equals(track.languageCode, ignoreCase = true) ||
                                                (playerState.activeCaptionLanguageCode == null && track == playerState.availableCaptionTracks.first()))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isTrackSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isTrackSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    NativeYouTubePlayerEngine.setCaptionsEnabled(
                                                        enabled = true,
                                                        languageCode = track.languageCode
                                                    )
                                                }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                            ) {
                                                Text(
                                                    text = track.menuLabel,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 12.sp
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = Color.White
                                                )
                                                if (isTrackSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        InTreePlayerMenu.QUALITY -> {
                            val allOptions = YouTubeQualityOption.resolveDynamicMenuOptions(
                                playerState.availableYtQualityLevels
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                allOptions.chunked(2).forEach { rowItems ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowItems.forEach { option ->
                                            val selected = playerState.selectedQuality == option
                                            val optionDisplayLabel = YouTubeQualityOption.displayLabelForMenu(
                                                option = option,
                                                reportedYtLevels = playerState.availableYtQualityLevels
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) playerPillActiveEmerald else playerPanelChipUnselected,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        activeInTreeMenu = InTreePlayerMenu.NONE
                                                        NativeYouTubePlayerEngine.selectQuality(
                                                            context = context,
                                                            option = option,
                                                            coolEcoMode = coolEcoMode
                                                        )
                                                    }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                                                ) {
                                                    Text(
                                                        text = optionDisplayLabel,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 11.5.sp
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        color = Color.White
                                                    )
                                                    if (selected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = playerPillFill,
                                    border = BorderStroke(
                                        1.dp,
                                        if (playerState.maxAudioQualityEnabled) Color(0xFF34D399).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { NativeYouTubePlayerEngine.toggleMaxAudioQuality(context) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = "High-Quality Audio (Max Bitrate)",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (playerState.maxAudioQualityEnabled) "ON" else "OFF",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                            color = if (playerState.maxAudioQualityEnabled) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = playerPillFill,
                                    border = BorderStroke(
                                        1.dp,
                                        if (playerState.audioFadeEnabled) Color(0xFF34D399).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { NativeYouTubePlayerEngine.toggleAudioFade(context) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = "Smooth Audio Fade",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (playerState.audioFadeEnabled) "ON" else "OFF",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                            color = if (playerState.audioFadeEnabled) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                            }
                        }

                                              InTreePlayerMenu.SPEED -> {
                            VidTubeCustomSpeedMenuContent(
                                currentSpeed = playerState.playbackSpeed,
                                playerPillActiveBlue = playerPillActiveBlue,
                                playerPanelChipUnselected = playerPanelChipUnselected,
                                onSelectSpeed = { spd ->
                                    NativeYouTubePlayerEngine.cycleOrSelectPlaybackSpeed(spd)
                                }
                            )
                        }

                        InTreePlayerMenu.AUDIO_TRACK -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                playerState.availableAudioTracks.forEach { track ->
                                    val isSelected = track.isActive
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                NativeYouTubePlayerEngine.selectAudioTrack(track.index)
                                                activeInTreeMenu = InTreePlayerMenu.NONE
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = track.name,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = Color.White,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Active audio track",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        InTreePlayerMenu.SLEEP_TIMER -> {
                            VidTubeSleepTimerMenuContent(
                                sleepState = sleepTimerState,
                                playerPillFill = playerPillFill,
                                playerPillBorder = playerPillBorder,
                                playerPillActiveEmerald = playerPillActiveEmerald,
                                playerPillActiveBlue = playerPillActiveBlue,
                                playerPanelChipUnselected = playerPanelChipUnselected,
                                onSelectPresetMinutes = { mins ->
                                    SleepTimerManager.startCountdown(mins, context)
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                },
                                onSelectEndOfVideo = {
                                    SleepTimerManager.startEndOfVideo(context)
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                },
                                onExtendMinutes = { extra -> SleepTimerManager.extendByMinutes(extra) },
                                onTurnOff = {
                                    SleepTimerManager.cancel(showFeedback = true)
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                },
                                onCustomMinutesChanged = { customMins ->
                                    SleepTimerManager.setCustomDurationMinutes(customMins, context)
                                },
                                onStartCustomDuration = { customMins ->
                                    SleepTimerManager.startCountdown(customMins, context)
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                },
                                onToggleFadeOutAudio = { enabled ->
                                    SleepTimerManager.setFadeOutAudio(enabled, context)
                                },
                                onToggleFinishCurrentVideo = { enabled ->
                                    SleepTimerManager.setFinishCurrentVideo(enabled, context)
                                },
                                onInteraction = {}
                            )
                        }

                        InTreePlayerMenu.NONE -> Unit
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}
private object AmbientColorCache {
    val colors = java.util.concurrent.ConcurrentHashMap<String, Pair<Color, Color>>()
}

private suspend fun extractAmbientColorsFromThumbnail(
    videoId: String,
    thumbnailUrl: String
): Pair<Color, Color> {
    val cacheKey = videoId.ifBlank { thumbnailUrl }
    AmbientColorCache.colors[cacheKey]?.let { return it }
    val resolvedUrl = thumbnailUrl.ifBlank {
        if (videoId.isNotBlank()) "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" else ""
    }
    if (resolvedUrl.isBlank()) {
        return Color(0xFF1E3A5F) to Color(0xFF0F292E)
    }
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val conn = (java.net.URL(resolvedUrl).openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                doInput = true
            }
            conn.inputStream.use { stream ->
                val opts = android.graphics.BitmapFactory.Options().apply {
                    inSampleSize = 8
                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                }
                val bmp = android.graphics.BitmapFactory.decodeStream(stream, null, opts)
                    ?: return@use Color(0xFF1E3A5F) to Color(0xFF0F292E)
                try {
                    val w = bmp.width
                    val h = bmp.height
                    if (w <= 0 || h <= 0) return@use Color(0xFF1E3A5F) to Color(0xFF0F292E)
                    // Sample middle 60% vertically to skip black letterbox bars on hqdefault.jpg
                    val yStart = (h * 0.20f).toInt().coerceIn(0, h - 1)
                    val yEnd = (h * 0.80f).toInt().coerceIn(yStart + 1, h)
                    val xMid = (w / 2).coerceAtLeast(1)

                    fun sampleRegion(xFrom: Int, xTo: Int): Color {
                        var rSum = 0.0
                        var gSum = 0.0
                        var bSum = 0.0
                        var weightSum = 0.0
                        val hsv = FloatArray(3)
                        for (y in yStart until yEnd step 2) {
                            for (x in xFrom until xTo step 2) {
                                val px = bmp.getPixel(x, y)
                                val r = android.graphics.Color.red(px)
                                val g = android.graphics.Color.green(px)
                                val b = android.graphics.Color.blue(px)
                                android.graphics.Color.RGBToHSV(r, g, b, hsv)
                                val sat = hsv[1]
                                val value = hsv[2]
                                if (value < 0.12f || value > 0.96f) continue
                                val weight = 0.25 + (sat * sat * 2.5)
                                rSum += r * weight
                                gSum += g * weight
                                bSum += b * weight
                                weightSum += weight
                            }
                        }
                        if (weightSum <= 0.0) return Color(0xFF1E3A5F)
                        val avgR = (rSum / weightSum).toInt().coerceIn(0, 255)
                        val avgG = (gSum / weightSum).toInt().coerceIn(0, 255)
                        val avgB = (bSum / weightSum).toInt().coerceIn(0, 255)
                        android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)
                        // Boost saturation slightly & clamp brightness for a cinematic, never-muddy glow
                        hsv[1] = (hsv[1] * 1.28f).coerceIn(0.28f, 0.85f)
                        hsv[2] = hsv[2].coerceIn(0.38f, 0.78f)
                        return Color(android.graphics.Color.HSVToColor(hsv))
                    }

                    val primary = sampleRegion(0, xMid)
                    val secondary = sampleRegion(xMid, w)
                    val pair = primary to secondary
                    AmbientColorCache.colors[cacheKey] = pair
                    pair
                } finally {
                    bmp.recycle()
                }
            }
        }.getOrDefault(Color(0xFF1E3A5F) to Color(0xFF0F292E))
    }
}

@Composable
fun VidTubeAmbientModeGlow(
    videoId: String,
    thumbnailUrl: String,
    isDarkTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    val liveColors by NativeYouTubePlayerEngine.ambientColors.collectAsStateWithLifecycle()

    var thumbnailColors by remember(videoId, thumbnailUrl) {
        mutableStateOf(
            AmbientColorCache.colors[videoId.ifBlank { thumbnailUrl }]
                ?: (Color(0xFF1E3A5F) to Color(0xFF0F292E))
        )
    }

    LaunchedEffect(videoId, thumbnailUrl) {
        thumbnailColors = extractAmbientColorsFromThumbnail(
            videoId = videoId,
            thumbnailUrl = thumbnailUrl
        )
    }

    val targetColors = liveColors ?: thumbnailColors

            val primaryGlow by animateColorAsState(
        targetValue = targetColors.first,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "ambient_glow_primary"
    )
    val secondaryGlow by animateColorAsState(
        targetValue = targetColors.second,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "ambient_glow_secondary"
    )

    val peakAlpha = if (isDarkTheme) 0.44f else 0.16f
    val midAlpha = if (isDarkTheme) 0.18f else 0.06f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = maxOf(w * 0.72f, h * 0.95f).coerceAtLeast(1f)

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to primaryGlow.copy(alpha = peakAlpha),
                    0.52f to primaryGlow.copy(alpha = midAlpha),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.28f, h * 0.08f),
                radius = radius
            )
        )

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to secondaryGlow.copy(alpha = peakAlpha * 0.90f),
                    0.52f to secondaryGlow.copy(alpha = midAlpha * 0.85f),
                    1.0f to Color.Transparent
                ),
                center = Offset(w * 0.74f, h * 0.14f),
                radius = radius * 0.92f
            )
        )
    }
}

private fun formatPlaybackSpeedLabel(speed: Float): String {
    val snapped = ((speed.coerceIn(0.25f, 3.0f) * 20f).roundToInt() / 20f)
    return when {
        kotlin.math.abs(snapped - snapped.toInt()) < 0.001f -> "${snapped.toInt()}x"
        kotlin.math.abs(snapped * 10f - (snapped * 10f).roundToInt()) < 0.01f ->
            String.format(java.util.Locale.US, "%.1fx", snapped)
        else -> String.format(java.util.Locale.US, "%.2fx", snapped)
    }
}

@Composable
private fun VidTubeCustomSpeedMenuContent(
    currentSpeed: Float,
    playerPillActiveBlue: Color,
    playerPanelChipUnselected: Color,
    onSelectSpeed: (Float) -> Unit
) {
    val snappedSpeed = ((currentSpeed.coerceIn(0.25f, 3.0f) * 20f).roundToInt() / 20f)
    val presetSpeeds = remember { listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("native_yt_custom_speed_panel")
    ) {
        // Fine-tune row: -0.05x | Current Speed | +0.05x
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = playerPanelChipUnselected,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = snappedSpeed > 0.25f) {
                        onSelectSpeed((snappedSpeed - 0.05f).coerceAtLeast(0.25f))
                    }
                    .testTag("native_yt_speed_minus_button")
            ) {
                Text(
                    text = "-0.05",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (snappedSpeed > 0.25f) Color.White else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }

            Text(
                text = formatPlaybackSpeedLabel(snappedSpeed),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                ),
                color = Color.White,
                modifier = Modifier.testTag("native_yt_speed_value_label")
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = playerPanelChipUnselected,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = snappedSpeed < 3.0f) {
                        onSelectSpeed((snappedSpeed + 0.05f).coerceAtMost(3.0f))
                    }
                    .testTag("native_yt_speed_plus_button")
            ) {
                Text(
                    text = "+0.05",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = if (snappedSpeed < 3.0f) Color.White else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        // Smooth 0.25x - 3.0x slider in 0.05x steps
        Slider(
            value = snappedSpeed,
            onValueChange = { raw ->
                val step = ((raw.coerceIn(0.25f, 3.0f) * 20f).roundToInt() / 20f)
                if (kotlin.math.abs(step - snappedSpeed) >= 0.04f) {
                    onSelectSpeed(step)
                }
            },
            valueRange = 0.25f..3.0f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = playerPillActiveBlue,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("native_yt_speed_slider")
        )

        // Quick preset chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            presetSpeeds.forEach { preset ->
                val selected = kotlin.math.abs(snappedSpeed - preset) < 0.025f
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) playerPillActiveBlue else playerPanelChipUnselected,
                    border = BorderStroke(
                        1.dp,
                        if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectSpeed(preset) }
                ) {
                    Text(
                        text = formatPlaybackSpeedLabel(preset),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}


private fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)
    }
}