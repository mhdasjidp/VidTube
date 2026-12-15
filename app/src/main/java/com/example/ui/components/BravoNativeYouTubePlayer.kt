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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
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
import com.example.browser.VideoFeedItem
import com.example.browser.WatchProgressStore
import com.example.browser.YouTubeQualityOption
import com.example.browser.YouTubeStreamExtractor
import com.example.privacy.AdBlockerEngine
import com.example.privacy.YouTubeAdShield
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassPillBg
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
    SUBTITLES,
    QUALITY,
    SPEED,
    AUDIO_TRACK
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
    val isBackgroundDataSaverActive: Boolean = false,
    val isMusicSessionActive: Boolean = false,
    val activeAudioTierBadge: String = "Opus 48kHz • Max",
    val isDirectWatchFallbackMode: Boolean = false,
    val isLive: Boolean = false,
    val isDvrEnabled: Boolean = false,
    val isAtLiveEdge: Boolean = true,
    val isLiveStreamEnded: Boolean = false,
    val showReconnectLivePill: Boolean = false,
    val requestedInTreeMenu: InTreePlayerMenu = InTreePlayerMenu.NONE,
    val isInTreeMenuOpen: Boolean = false
) {
    val activeAudioTrackLabel: String
        get() = availableAudioTracks.firstOrNull { it.isActive }?.name
            ?: availableAudioTracks.firstOrNull()?.name
            ?: ""
}

enum class ShortsPlaybackSlot {
    SLOT_A,
    SLOT_B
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
    private const val MAX_LIVE_DVR_WINDOW_SEC: Double = 43_200.0

    // --- Scoped 2-Slot Shorts Preloader State (strictly active while Shorts viewer is open) ---
    private val _activeShortsSlot = MutableStateFlow(ShortsPlaybackSlot.SLOT_A)
    val activeShortsSlot: StateFlow<ShortsPlaybackSlot> = _activeShortsSlot.asStateFlow()

    private var isShortsDualSlotActive: Boolean = false
    private var shortsSlotBWebView: BackgroundAwareWebView? = null
    private var shortsSlotBHolderFrame: FrameLayout? = null
    private var shortsSlotBReady: Boolean = false
    private var shortsSlotBVideoId: String = ""
    private var shortsSlotBRequestId: Long = 0L
    private var shortsSlotBPreloadedReady: Boolean = false
    private var shortsSlotBIsPreloading: Boolean = false
    private var shortsSlotBPendingVideoId: String? = null
    private var lastShortsAutoLoopAtMs: Long = 0L
    private var shortsSlotBPendingRequestId: Long = 0L
    private var shortsSlotBPendingPreloadMode: Boolean = false

    private var shortsSlotAIsPreloading: Boolean = false
    private var shortsSlotAPreloadedVideoId: String = ""
    private var shortsSlotAPreloadedRequestId: Long = 0L
    private var shortsSlotAPreloadedReady: Boolean = false
    private var shortsSlotAPendingPreloadVideoId: String? = null
    private var shortsSlotAPendingPreloadRequestId: Long = 0L
    private var shortsRequestSeq: Long = 100_000L

    private fun resetLiveAnchorState() {
        liveStreamAnchored = false
        liveHeadAtAnchorSec = 0.0
        liveAnchorWallClockMs = 0L
        liveSeekToEdgeGraceUntilMs = 0L
        liveDvrSeekPendingUntilMs = 0L
        lastAuthoritativeLiveDvrAtMs = 0L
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
        if (!current.isVideoReadyForDisplay && current.stream != null) {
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

            bindDirectVideoListeners();
            if (!window.__bravoDirectObserver) {
                window.__bravoDirectObserver = new MutationObserver(function() {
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

            function checkAndReportFirstDecodedFrame(v, explicitVid) {
                try {
                    var target = v || getActiveVideo();
                    if (!target) return;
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
                scheduleAudioTrackPolling(false);
            }

            document.addEventListener('playing', onVideoPlaying, true);
            document.addEventListener('timeupdate', onVideoFrameCandidate, true);
            document.addEventListener('loadedmetadata', onVideoLoadedMetadata, true);

            window.addEventListener('message', function(ev) {
                if (!ev || !ev.data) return;
                try {
                    var data = (typeof ev.data === 'string' && ev.data.charAt(0) === '{')
                        ? JSON.parse(ev.data)
                        : ev.data;
                    if (data && data.__vidtubeResetFirstFrameKey === true) {
                        expectedVideoId = data.videoId ? String(data.videoId).trim() : '';
                        firstFrameReportedKey = '';
                        scheduleAudioTrackPolling(true);
                        return;
                    }
                    if (data && data.__vidtubeTriggerDecoderWatchdog === true) {
                        if (data.videoId && /^[A-Za-z0-9_-]{11}$/.test(String(data.videoId).trim())) {
                            expectedVideoId = String(data.videoId).trim();
                        }
                        var v = getActiveVideo();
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
                    if (data && data.__vidtubeSetAudioTrackCommand === true) {
                        if (typeof window.__vidtubeSetAudioTrack === 'function') {
                            window.__vidtubeSetAudioTrack(data.index);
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
                    if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
                val clean = audioTierLabel.trim()
                if (clean.isNotEmpty()) {
                    _state.value = _state.value.copy(activeAudioTierBadge = clean)
                }
            }
        }

        @JavascriptInterface
        fun onUnexpectedPause() {
            mainHandler.post {
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    val pendingPreloadVid = shortsSlotAPendingPreloadVideoId
                    val pendingPreloadReq = shortsSlotAPendingPreloadRequestId
                    if (!pendingPreloadVid.isNullOrBlank() && pendingPreloadReq == shortsSlotAPreloadedRequestId) {
                        shortsSlotAPendingPreloadVideoId = null
                        dispatchSlotAMutedPreloadJs(pendingPreloadVid, pendingPreloadReq)
                    } else {
                        silenceAndPauseSlotA()
                    }
                    return@post
                }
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    handleSlotAPreloadFirstFrameOnMain(requestId)
                    return@post
                }
                commitFirstFrameRenderedOnMain(requestId)
            }
        }

        @JavascriptInterface
        fun onFirstFramePlaying(requestId: Long) {
            mainHandler.post {
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    handleSlotAPreloadFirstFrameOnMain(requestId)
                    return@post
                }
                commitFirstFrameRenderedOnMain(requestId)
            }
        }

        @JavascriptInterface
        fun onFirstVideoFrameDecoded(videoWidth: Int, videoHeight: Int) {
            onFirstVideoFrameDecodedForVideo(videoWidth, videoHeight, "")
        }

        @JavascriptInterface
        fun onFirstVideoFrameDecodedForVideo(videoWidth: Int, videoHeight: Int, reportedVideoId: String) {
            mainHandler.post {
                if (videoWidth <= 0) return@post
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    val clean = reportedVideoId.trim()
                    if (clean.isEmpty() || clean == shortsSlotAPreloadedVideoId) {
                        handleSlotAPreloadFirstFrameOnMain(shortsSlotAPreloadedRequestId)
                    }
                    return@post
                }
                val current = _state.value
                if (current.stream == null) return@post
                val cleanReported = reportedVideoId.trim()
                if (cleanReported.isNotEmpty() && current.videoId != null && cleanReported != current.videoId) {
                    return@post
                }
                commitFirstFrameRenderedOnMain(currentPlaybackRequestId)
            }
        }

        @JavascriptInterface
        fun onRequestWebViewInvalidate() {
            mainHandler.post {
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    // Slot A is strictly the inactive background preload slot while Slot B is active.
                    if (ytState == 1) {
                        if (shortsSlotAIsPreloading && shortsSlotAPreloadedVideoId.isNotBlank()) {
                            handleSlotAPreloadFirstFrameOnMain(shortsSlotAPreloadedRequestId)
                        } else {
                            silenceAndPauseSlotA()
                        }
                    }
                    return@post
                }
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
                            val didAdvance = if (isShortsDualSlotActive) {
                                triggerActiveShortAutoLoop()
                            } else {
                                onVideoEndedListener?.invoke() ?: tryAutoPlayNextCandidateOnMain()
                            }
                            if (!didAdvance) {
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
                handleActiveVideoChangedOnMain(
                    rawVideoId = videoId,
                    rawTitle = title,
                    rawAuthor = author
                )
            }
        }

        @JavascriptInterface
        fun onProgress(positionSec: Double, durationSec: Double) {
            mainHandler.post {
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    if (shortsSlotAIsPreloading && positionSec > 0.02) {
                        handleSlotAPreloadFirstFrameOnMain(shortsSlotAPreloadedRequestId)
                    }
                    return@post
                }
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
                    } else if (effectiveDurMs > 0L) {
                        (posMs + (effectiveDurMs * 0.14).toLong()).coerceIn(posMs, effectiveDurMs)
                    } else {
                        0L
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    if (isActuallyPlaying) {
                        handleSlotAPreloadFirstFrameOnMain(requestId)
                    }
                    return@post
                }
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
                if (isActuallyPlaying) {
                    clearMidPlaybackBufferingOnMain()
                    internalAllowPause = false
                    webView?.userExplicitlyPaused = false
                }
                val isEnded = !current.isLive &&
                    durationSec.isFinite() &&
                    durationSec > 0.0 &&
                    positionSec >= durationSec - 0.4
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
                    } else if (effectiveDurMs > 0L) {
                        (posMs + (effectiveDurMs * 0.14).toLong()).coerceIn(posMs, effectiveDurMs)
                    } else {
                        0L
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) return@post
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
                if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
                    // Never disrupt foreground Slot B if a background preload in Slot A fails
                    shortsSlotAIsPreloading = false
                    shortsSlotAPreloadedVideoId = ""
                    shortsSlotAPreloadedReady = false
                    silenceAndPauseSlotA()
                    return@post
                }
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
        if (current.isLive) {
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
            "https://m.youtube.com/watch?v=$videoId",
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

    fun isActiveForTab(tabId: String?): Boolean {
        if (tabId.isNullOrBlank()) return false
        val s = _state.value
        return s.activeTabId == tabId && (s.isExtracting || s.stream != null)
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

    fun markExtracting(
        tabId: String,
        videoId: String,
        isLive: Boolean = false
    ) {
        val prev = _state.value
        val sameVideo = prev.activeTabId == tabId && prev.videoId == videoId && prev.stream != null
        if (sameVideo) return
        currentPlaybackRequestId += 1L
        val reqId = currentPlaybackRequestId
        internalAllowPause = true
        playerWebView?.apply {
            isPlayerSessionActive = true
            userExplicitlyPaused = false
            ensureAwakeAndVisible()
        }
        resetLiveAnchorState()
        _progressState.value = PlaybackProgressState()
        _state.value = prev.copy(
            activeTabId = tabId,
            videoId = videoId,
            playbackRequestId = reqId,
            isExtracting = true,
            isPlaying = false,
            isBuffering = true,
            isVideoReadyForDisplay = false,
            hasFatalPlaybackError = false,
            captionsEnabled = false,
            availableCaptionTracks = emptyList(),
            activeCaptionLanguageCode = null,
            availableAudioTracks = emptyList(),
            isLive = isLive,
            isDvrEnabled = false,
            isAtLiveEdge = true,
            isLiveStreamEnded = false,
            showReconnectLivePill = false
        )
        scheduleFatalPlaybackTimeout()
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
        flushWatchProgress(force = true)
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
            showReconnectLivePill = false,
            requestedInTreeMenu = InTreePlayerMenu.NONE,
            isInTreeMenuOpen = false
        )
        scheduleFatalPlaybackTimeout()

        // Zero artificial startup delay: commit the WebView load immediately on the main thread
        // (Compose paints the opaque #0A0C10 curtain synchronously from isVideoReadyForDisplay = false).
        commitPendingWebViewLoad(context.applicationContext, reqId, coolEcoMode)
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
                            var activeCode = (window.__vidtubeCaptionsEnabled && window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode)
                                ? String(window.__vidtubeSelectedTrack.languageCode)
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
                                    try { activeP.setOption('captions', 'track', targetTrack); } catch (e) {}
                                    try { activeP.setOption('cc', 'track', targetTrack); } catch (e2) {}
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
                if (isAudioOnly) {
                    triggerBoundedResumeCheck("[200, 600]")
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
        if (isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) {
            shortsSlotBWebView?.evaluateJavascript(
                "if (window.shortsSlotSetRate) window.shortsSlotSetRate($rate);",
                null
            )
            return
        }
        playerWebView?.evaluateJavascript(
            """
            (function() {
                try {
                    window.__bravoPlaybackRate = $rate;
                    var applied = false;
                    if (window.bravoPlayer && typeof window.bravoPlayer.setPlaybackRate === 'function') {
                        window.bravoPlayer.setPlaybackRate($rate);
                        applied = true;
                    }
                    var mp = document.getElementById('movie_player');
                    if (mp && typeof mp.setPlaybackRate === 'function') {
                        mp.setPlaybackRate($rate);
                        applied = true;
                    }
                    if (!applied) {
                        var v = document.querySelector('video');
                        if (v) v.playbackRate = $rate;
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
            savedRateBeforeTempBoost = if (isShortsDualSlotActive) 1.0f else current.playbackSpeed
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
        val restoreRate = if (isShortsDualSlotActive) {
            1.0f
        } else {
            savedRateBeforeTempBoost ?: _state.value.playbackSpeed
        }
        isTempSpeedBoostActive = false
        savedRateBeforeTempBoost = null
        applyPlaybackRateInWebView(restoreRate)
    }

    fun cycleOrSelectPlaybackSpeed(speed: Float? = null) {
        isTempSpeedBoostActive = false
        savedRateBeforeTempBoost = null
        val currentSpeed = _state.value.playbackSpeed
        val nextSpeed = speed ?: run {
            val idx = playbackSpeeds.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.05f }
            playbackSpeeds[(idx + 1) % playbackSpeeds.size]
        }
        _state.value = _state.value.copy(playbackSpeed = nextSpeed)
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
        if (isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) {
            val slotB = shortsSlotBWebView ?: return
            val nextPlaying = !currentlyPlaying
            slotB.userExplicitlyPaused = !nextPlaying
            if (nextPlaying) {
                slotB.isPlayerSessionActive = true
                slotB.ensureAwakeAndVisible()
            } else {
                clearMidPlaybackBufferingOnMain()
            }
            _state.value = _state.value.copy(isPlaying = nextPlaying)
            slotB.evaluateJavascript(
                "if (window.shortsSlotTogglePlayPause) window.shortsSlotTogglePlayPause($nextPlaying);",
                null
            )
            syncForegroundService(isPlaying = nextPlaying)
            return
        }
        val webView = playerWebView ?: return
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
            internalAllowPause = false
            webView.isPlayerSessionActive = true
            webView.userExplicitlyPaused = false
            webView.ensureAwakeAndVisible()
            _state.value = _state.value.copy(isPlaying = true)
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
        val targetRate = when {
            isTempSpeedBoostActive -> 2.0f
            isShortsDualSlotActive -> 1.0f
            else -> current.playbackSpeed
        }
        if (isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) {
            val slotB = shortsSlotBWebView ?: return false
            slotB.isPlayerSessionActive = true
            slotB.userExplicitlyPaused = false
            slotB.ensureAwakeAndVisible()
            _progressState.value = _progressState.value.copy(positionMs = 0L)
            _state.value = _state.value.copy(isPlaying = true)
            slotB.evaluateJavascript(
                "if (window.shortsSlotReplayFromStart) window.shortsSlotReplayFromStart($targetRate);",
                null
            )
            syncForegroundService(isPlaying = true, overrideTitle = current.stream.title)
            return true
        }
        val webView = playerWebView ?: return false
        pendingStartSecondsForRequest = 0
        pendingKioskSeekSeconds = 0
        internalAllowPause = false
        webView.isPlayerSessionActive = true
        webView.userExplicitlyPaused = false
        webView.ensureAwakeAndVisible()
        _progressState.value = _progressState.value.copy(positionMs = 0L)
        _state.value = _state.value.copy(isPlaying = true)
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
     * Debounced active-slot-only auto-loop for Shorts (`ended` -> seek to 0 and play).
     * Never double-triggers when both `onStateChange(0)` and near-end progress polling fire.
     */
    private fun triggerActiveShortAutoLoop(): Boolean {
        if (!isShortsDualSlotActive) return false
        val nowMs = SystemClock.elapsedRealtime()
        if ((nowMs - lastShortsAutoLoopAtMs) < 600L) return true
        lastShortsAutoLoopAtMs = nowMs
        return onVideoEndedListener?.invoke() ?: replayCurrentFromStart()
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
        if (isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) {
            val reqId = shortsSlotBRequestId
            shortsSlotBWebView?.evaluateJavascript(
                "if (window.shortsSlotPollProgress) window.shortsSlotPollProgress($reqId);",
                null
            )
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
                }
                if (matchesTarget && window.BravoPlayerBridge) {
                    window.BravoPlayerBridge.onProgressWithState(cur, dur, playing, activeReqId);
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
        val activeSlotB = isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B
        if (activeSlotB) {
            shortsSlotBWebView?.let { slotB ->
                slotB.backgroundPlaybackEnabled = allowBackgroundPlayback
                slotB.notifyAppBackgrounded(inBackground)
                if (inBackground && allowBackgroundPlayback && (slotB.isPlayerSessionActive || isActivelyPlaying())) {
                    if (!slotB.userExplicitlyPaused) {
                        slotB.ensureAwakeAndVisible(forceLayoutRefresh = false)
                        if (_state.value.isPlaying) {
                            syncForegroundService(isPlaying = true)
                        }
                    }
                } else if (!inBackground) {
                    slotB.ensureAwakeAndVisible(forceLayoutRefresh = false)
                }
            }
            return
        }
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
        if (isShortsDualSlotActive) {
            exitShortsDualSlotSession()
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
        val targetAlpha = when {
            isMinimized -> 0f
            isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A -> 0f
            else -> 1f
        }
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
        if (isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A) {
            applyShortsSlotVisibilityAlpha()
            return
        }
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

    // ============================================================================================
    // SCOPED 2-SLOT SHORTS BACKGROUND PRELOADER (SLOT A + TEMPORARY SLOT B)
    // Strictly active while the Shorts viewer is open; Slot B is destroyed immediately on exit.
    // ============================================================================================

    private class ShortsSlotBBridge {
        @JavascriptInterface
        fun onSlotBReady() {
            mainHandler.post {
                if (!isShortsDualSlotActive) return@post
                shortsSlotBReady = true
                val pendingVid = shortsSlotBPendingVideoId
                val pendingReq = shortsSlotBPendingRequestId
                val pendingPreload = shortsSlotBPendingPreloadMode
                if (!pendingVid.isNullOrBlank() && pendingReq == shortsSlotBRequestId) {
                    shortsSlotBPendingVideoId = null
                    dispatchSlotBLoadJs(pendingVid, pendingReq, pendingPreload)
                } else if (_activeShortsSlot.value != ShortsPlaybackSlot.SLOT_B) {
                    silenceAndPauseSlotB()
                }
            }
        }

        @JavascriptInterface
        fun onSlotBPreloaded(videoId: String, requestId: Long) {
            mainHandler.post {
                if (!isShortsDualSlotActive) return@post
                if (requestId != shortsSlotBRequestId || videoId != shortsSlotBVideoId) return@post
                shortsSlotBPreloadedReady = true
                if (_activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) {
                    // User swiped into Slot B right as preload completed -> promote & lift curtain in 0ms!
                    shortsSlotBIsPreloading = false
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                    cancelFirstFrameSafetyTimeout()
                    clearMidPlaybackBufferingOnMain()
                    val current = _state.value
                    _state.value = current.copy(
                        isExtracting = false,
                        isPlayerReady = true,
                        isBuffering = false,
                        isPlaying = true,
                        isVideoReadyForDisplay = true,
                        hasFatalPlaybackError = false
                    )
                    applyShortsSlotVisibilityAlpha()
                    promoteSlotBToForegroundOnMain(requestId)
                    val streamTitle = current.stream?.let { "${it.title} • ${it.author}" } ?: "VidTube Shorts"
                    syncForegroundService(isPlaying = true, overrideTitle = streamTitle)
                } else {
                    shortsSlotBIsPreloading = false
                    silenceAndPauseSlotB()
                }
            }
        }

        @JavascriptInterface
        fun onSlotBFirstFrame(videoId: String, requestId: Long) {
            mainHandler.post {
                if (!isShortsDualSlotActive) return@post
                if (_activeShortsSlot.value != ShortsPlaybackSlot.SLOT_B) {
                    // Strict audio mutual exclusion: Slot B is inactive!
                    if (requestId == shortsSlotBRequestId && videoId == shortsSlotBVideoId) {
                        shortsSlotBPreloadedReady = true
                        shortsSlotBIsPreloading = false
                    }
                    silenceAndPauseSlotB()
                    return@post
                }
                if (requestId != shortsSlotBRequestId || videoId != shortsSlotBVideoId) return@post
                shortsSlotBPreloadedReady = true
                shortsSlotBIsPreloading = false
                mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                cancelFirstFrameSafetyTimeout()
                clearMidPlaybackBufferingOnMain()
                val current = _state.value
                _state.value = current.copy(
                    isExtracting = false,
                    isPlayerReady = true,
                    isBuffering = false,
                    isPlaying = true,
                    isVideoReadyForDisplay = true,
                    hasFatalPlaybackError = false
                )
                applyShortsSlotVisibilityAlpha()
                val streamTitle = current.stream?.let { "${it.title} • ${it.author}" } ?: "VidTube Shorts"
                syncForegroundService(isPlaying = true, overrideTitle = streamTitle)
            }
        }

        @JavascriptInterface
        fun onSlotBStateChanged(ytState: Int, videoId: String, requestId: Long) {
            mainHandler.post {
                if (!isShortsDualSlotActive) return@post
                if (_activeShortsSlot.value != ShortsPlaybackSlot.SLOT_B) {
                    // Enforce strict silence/pause whenever Slot B is inactive
                    if (ytState == 1) {
                        if (shortsSlotBIsPreloading && videoId == shortsSlotBVideoId && requestId == shortsSlotBRequestId) {
                            shortsSlotBPreloadedReady = true
                            shortsSlotBIsPreloading = false
                        }
                        silenceAndPauseSlotB()
                    }
                    return@post
                }
                if (requestId != shortsSlotBRequestId) return@post
                val userPaused = shortsSlotBWebView?.userExplicitlyPaused == true
                when (ytState) {
                    3 -> if (!userPaused) scheduleMidPlaybackBufferingOnMain() else clearMidPlaybackBufferingOnMain()
                    1, 2, 0 -> clearMidPlaybackBufferingOnMain()
                }
                val current = _state.value
                val playing = when (ytState) {
                    1 -> true
                    3 -> current.isVideoReadyForDisplay && !userPaused
                    2, 0 -> false
                    else -> current.isPlaying
                }
                val buffering = (ytState == 3 || ytState == -1) && ytState != 1
                if (ytState == 1) {
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                }
                _state.value = current.copy(
                    isExtracting = false,
                    isPlaying = playing,
                    isBuffering = buffering,
                    hasFatalPlaybackError = if (current.isVideoReadyForDisplay) false else current.hasFatalPlaybackError
                )
                if (ytState == 0) {
                    // Auto-loop active Short cleanly on Slot B without touching hidden Slot A
                    triggerActiveShortAutoLoop()
                } else if (ytState == 1 || ytState == 2) {
                    syncForegroundService(isPlaying = (ytState == 1))
                }
            }
        }

        @JavascriptInterface
        fun onSlotBProgress(
            positionSec: Double,
            durationSec: Double,
            isActuallyPlaying: Boolean,
            requestId: Long
        ) {
            mainHandler.post {
                if (!isShortsDualSlotActive || _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_B) return@post
                if (requestId != shortsSlotBRequestId) return@post
                val posMs = (positionSec * 1000.0).toLong().coerceAtLeast(0L)
                val durMs = if (durationSec.isFinite() && durationSec > 0.0) {
                    (durationSec * 1000.0).toLong()
                } else {
                    _progressState.value.durationMs
                }
                val bufferedMs = if (durMs > 0L) (posMs + (durMs * 0.15).toLong()).coerceIn(posMs, durMs) else 0L
                _progressState.value = PlaybackProgressState(
                    positionMs = posMs,
                    durationMs = durMs,
                    bufferedMs = bufferedMs
                )
                val current = _state.value
                val readyNow = current.isVideoReadyForDisplay || (isActuallyPlaying && positionSec > 0.02)
                if (readyNow && !current.isVideoReadyForDisplay) {
                    mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                    shortsSlotBPreloadedReady = true
                    _state.value = current.copy(
                        isVideoReadyForDisplay = true,
                        isPlaying = true,
                        isBuffering = false,
                        hasFatalPlaybackError = false
                    )
                    applyShortsSlotVisibilityAlpha()
                }
                val userPaused = shortsSlotBWebView?.userExplicitlyPaused == true
                if (!userPaused && durMs > 1_500L && posMs >= durMs - 150L && !isActuallyPlaying) {
                    triggerActiveShortAutoLoop()
                }
            }
        }

        @JavascriptInterface
        fun onSlotBEmbedError(videoId: String, requestId: Long, errorCode: Int) {
            mainHandler.post {
                if (!isShortsDualSlotActive) return@post
                if (_activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B && requestId == shortsSlotBRequestId) {
                    // Embed restricted (101/150/153) on active Slot B: seamlessly fall back to Slot A kiosk mode
                    silenceAndPauseSlotB()
                    shortsSlotBVideoId = ""
                    shortsSlotBPreloadedReady = false
                    _activeShortsSlot.value = ShortsPlaybackSlot.SLOT_A
                    shortsSlotAIsPreloading = false
                    shortsSlotAPreloadedVideoId = ""
                    shortsSlotAPreloadedReady = false
                    applyShortsSlotVisibilityAlpha()
                    val fallbackVid = videoId.ifBlank { _state.value.videoId.orEmpty() }
                    if (fallbackVid.isNotBlank()) {
                        currentLoadedVideoId = fallbackVid
                        activateDirectWatchFallback(fallbackVid)
                    }
                } else if (requestId == shortsSlotBRequestId) {
                    shortsSlotBVideoId = ""
                    shortsSlotBPreloadedReady = false
                    shortsSlotBIsPreloading = false
                    silenceAndPauseSlotB()
                }
            }
        }
    }

    /**
     * Initializes the temporary secondary `BackgroundAwareWebView` (Slot B) strictly while
     * the Shorts viewer is open. Reuses the exact same `youtube-nocookie.com/embed`,
     * `LAYER_TYPE_NONE`, hardware acceleration, and document-start JSON pruning +
     * `shouldInterceptRequest` Ad Shield setup as Slot A.
     */
    @SuppressLint("SetJavaScriptEnabled")
    fun enterShortsDualSlotSession(context: Context) {
        appContext = context.applicationContext
        if (!isShortsDualSlotActive) {
            isShortsDualSlotActive = true
            _activeShortsSlot.value = ShortsPlaybackSlot.SLOT_A
            shortsSlotAIsPreloading = false
            shortsSlotAPreloadedVideoId = ""
            shortsSlotAPreloadedReady = false
            shortsSlotAPendingPreloadVideoId = null
        }
        getOrCreateShortsSlotBHolder(context)
        applyShortsSlotVisibilityAlpha()
    }

    /**
     * Returns the temporary Slot B [FrameLayout] holder while Shorts is open.
     * Creates Slot B on demand with identical Ad Shield, cookies, and `LAYER_TYPE_NONE` settings.
     */
    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreateShortsSlotBHolder(context: Context): FrameLayout {
        val app = context.applicationContext
        appContext = app
        val existingHolder = shortsSlotBHolderFrame
        val existingWv = shortsSlotBWebView
        if (existingHolder != null && existingWv != null) {
            ensureWebViewAttachedToHolder(existingHolder, existingWv)
            return existingHolder
        }

        val slotBWv = BackgroundAwareWebView(app).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setLayerType(View.LAYER_TYPE_NONE, null)
            setBackgroundColor(android.graphics.Color.BLACK)
            visibility = View.VISIBLE
            alpha = 0f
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

            addJavascriptInterface(ShortsSlotBBridge(), "ShortsSlotBBridge")

            // Exact same synchronous document-start Ad Shield & player scripts as Slot A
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
                    val rawUrl = request?.url?.toString().orEmpty().lowercase()
                    if (rawUrl.startsWith("intent:") ||
                        rawUrl.startsWith("vnd.youtube:") ||
                        rawUrl.startsWith("youtube:") ||
                        rawUrl.startsWith("market:") ||
                        rawUrl.contains("/shorts/")
                    ) {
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
                    if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                        view?.evaluateJavascript(YouTubeAdShield.DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT, null)
                        view?.evaluateJavascript(AUDIO_FADE_DOCUMENT_START_SCRIPT, null)
                        view?.evaluateJavascript(VIDEO_VIEWPORT_CENTER_CSS_SCRIPT, null)
                        view?.evaluateJavascript(QUALITY_AUTO_UNLOCK_DOCUMENT_START_SCRIPT, null)
                    }
                }
            }
        }

        val frame = FrameLayout(app).apply {
            setLayerType(View.LAYER_TYPE_NONE, null)
            setBackgroundColor(android.graphics.Color.BLACK)
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            clipChildren = true
            clipToPadding = true
            clipToOutline = true
            visibility = View.VISIBLE
            alpha = 0f
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            ensureWebViewAttachedToHolder(this, slotBWv)
        }

        shortsSlotBWebView = slotBWv
        shortsSlotBHolderFrame = frame
        shortsSlotBReady = false
        shortsSlotBVideoId = ""
        shortsSlotBPreloadedReady = false
        shortsSlotBIsPreloading = false

        // Warm the youtube-nocookie.com/embed IFrame shell immediately inside Slot B
        slotBWv.loadDataWithBaseURL(
            "https://www.youtube.com",
            buildShortsSlotBIframeHtml(),
            "text/html",
            "UTF-8",
            null
        )
        return frame
    }

    /**
     * Immediately stops, clears, and destroys the temporary secondary Shorts WebView (Slot B)
     * when exiting Shorts so zero extra RAM or background audio ever lingers.
     */
    fun exitShortsDualSlotSession() {
        val wasDualSlotActive = isShortsDualSlotActive || shortsSlotBWebView != null || shortsSlotBHolderFrame != null
        endTemporarySpeedBoost()
        mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
        cancelFirstFrameSafetyTimeout()
        cancelPendingWarmStartLoad()
        clearMidPlaybackBufferingOnMain()
        pendingDirectSwitchRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingDirectSwitchRunnable = null

        // Silence & pause Slot A FIRST so any in-flight Slot A background preload can never leak audio on exit
        if (wasDualSlotActive) {
            silenceAndPauseSlotA()
        }

        isShortsDualSlotActive = false
        _activeShortsSlot.value = ShortsPlaybackSlot.SLOT_A
        shortsSlotAIsPreloading = false
        shortsSlotAPreloadedVideoId = ""
        shortsSlotAPreloadedReady = false
        shortsSlotAPendingPreloadVideoId = null
        shortsSlotBReady = false
        shortsSlotBVideoId = ""
        shortsSlotBRequestId = 0L
        shortsSlotBPreloadedReady = false
        shortsSlotBIsPreloading = false
        shortsSlotBPendingVideoId = null
        lastShortsAutoLoopAtMs = 0L

        shortsSlotBWebView?.let { wv ->
            runCatching { wv.userExplicitlyPaused = true }
            runCatching { wv.isPlayerSessionActive = false }
            runCatching { wv.evaluateJavascript("if (window.shortsSlotSilenceAndPause) window.shortsSlotSilenceAndPause();", null) }
            runCatching { wv.onPause() }
            runCatching { wv.stopLoading() }
            runCatching { wv.removeJavascriptInterface("ShortsSlotBBridge") }
            runCatching { wv.loadUrl("about:blank") }
            runCatching { wv.clearHistory() }
            runCatching { (wv.parent as? ViewGroup)?.removeView(wv) }
            runCatching { wv.removeAllViews() }
            runCatching { wv.destroy() }
        }
        shortsSlotBWebView = null
        shortsSlotBHolderFrame?.let { frame ->
            runCatching { (frame.parent as? ViewGroup)?.removeView(frame) }
            runCatching { frame.removeAllViews() }
        }
        shortsSlotBHolderFrame = null

        // Clear Slot A preload flag and restore normal visibility/alpha without detaching Slot A
        if (wasDualSlotActive) {
            playerWebView?.evaluateJavascript(
                "window.__vidtubeShortsSlotAPreloadActive = false;",
                null
            )
            setMinimizedSurfaceAlpha(isSurfaceMinimized)
        }
    }

    /**
     * Activates [stream] as the foreground Short using 2-slot ping-pong swapping (Slot A <-> Slot B)
     * and silently pre-buffers [nextShortVideoId] in the inactive slot (`alpha = 0f`, muted, paused at `0s`).
     * Enforces strict audio mutual exclusion so only the active foreground slot can ever be unmuted/playing.
     */
    fun activateShortWithDualSlot(
        context: Context,
        tabId: String,
        stream: ExtractedYouTubeStream,
        nextShortVideoId: String?,
        coolEcoMode: Boolean,
        forceReload: Boolean = false
    ) {
        ensurePrefsLoaded(context)
        lastCoolEcoMode = coolEcoMode
        enterShortsDualSlotSession(context)
        endTemporarySpeedBoost()
        cancelPendingForegroundQualityRestore()

        val targetId = stream.videoId.trim()
        if (targetId.isBlank()) return
        val nextId = nextShortVideoId?.trim()?.takeIf { it.isNotBlank() && it != targetId }
        val currentSlot = _activeShortsSlot.value

        // Case 1: Active slot ALREADY holds this exact Short (unless forceReload)
        if (!forceReload) {
            val activeHasTarget = when (currentSlot) {
                ShortsPlaybackSlot.SLOT_A -> currentLoadedVideoId == targetId &&
                    _state.value.videoId == targetId &&
                    !_state.value.hasFatalPlaybackError
                ShortsPlaybackSlot.SLOT_B -> shortsSlotBVideoId == targetId &&
                    _state.value.videoId == targetId &&
                    !_state.value.hasFatalPlaybackError
            }
            if (activeHasTarget) {
                // Ensure the other slot is strictly silent and preloading N + 1
                if (currentSlot == ShortsPlaybackSlot.SLOT_A) {
                    preloadShortInSlotB(context, nextId)
                } else {
                    preloadShortInSlotA(context, nextId)
                }
                applyShortsSlotVisibilityAlpha()
                return
            }
        }

        // Case 2: Inactive slot ALREADY pre-buffered (or is pre-buffering) targetId -> Instant Ping-Pong Swap!
        val inactiveMatchesTarget = !forceReload && when (currentSlot) {
            ShortsPlaybackSlot.SLOT_A -> shortsSlotBVideoId == targetId && shortsSlotBWebView != null
            ShortsPlaybackSlot.SLOT_B -> shortsSlotAPreloadedVideoId == targetId && playerWebView != null && isIframeShellLoaded
        }

        if (inactiveMatchesTarget) {
            if (currentSlot == ShortsPlaybackSlot.SLOT_A) {
                // Swap A -> B: silence/pause old Slot A first, then promote Slot B to foreground!
                silenceAndPauseSlotA()
                shortsSlotAIsPreloading = false
                shortsSlotAPreloadedVideoId = ""
                shortsSlotAPreloadedReady = false

                _activeShortsSlot.value = ShortsPlaybackSlot.SLOT_B
                shortsSlotBIsPreloading = false
                val reqId = shortsSlotBRequestId
                val alreadyReady = shortsSlotBPreloadedReady
                mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                cancelFirstFrameSafetyTimeout()
                clearMidPlaybackBufferingOnMain()
                _progressState.value = PlaybackProgressState()
                _state.value = _state.value.copy(
                    activeTabId = tabId,
                    videoId = targetId,
                    playbackRequestId = reqId,
                    isExtracting = false,
                    stream = stream,
                    selectedQuality = YouTubeQualityOption.Q_360P,
                    resolvedQualityBadge = YouTubeQualityOption.Q_360P.shortBadge,
                    isAudioOnlyMode = false,
                    isMusicSessionActive = false,
                    isMuted = false,
                    captionsEnabled = false,
                    availableCaptionTracks = emptyList(),
                    activeCaptionLanguageCode = null,
                    isPlaying = true,
                    isBuffering = !alreadyReady,
                    isVideoReadyForDisplay = alreadyReady,
                    hasFatalPlaybackError = false,
                    isDirectWatchFallbackMode = false,
                    isLive = false,
                    isDvrEnabled = false,
                    isAtLiveEdge = true,
                    isLiveStreamEnded = false,
                    showReconnectLivePill = false
                )
                applyShortsSlotVisibilityAlpha()
                promoteSlotBToForegroundOnMain(reqId)
                if (!alreadyReady) {
                    scheduleFatalPlaybackTimeout()
                }
                syncForegroundService(isPlaying = true, overrideTitle = "${stream.title} • ${stream.author}")

                // Immediately pre-buffer N + 2 silently in old Slot A
                preloadShortInSlotA(context, nextId)
                return
            } else {
                // Swap B -> A: silence/pause old Slot B first, then promote Slot A to foreground!
                silenceAndPauseSlotB()
                shortsSlotBIsPreloading = false
                shortsSlotBVideoId = ""
                shortsSlotBPreloadedReady = false

                _activeShortsSlot.value = ShortsPlaybackSlot.SLOT_A
                shortsSlotAIsPreloading = false
                val reqId = shortsSlotAPreloadedRequestId.takeIf { it > 0L } ?: (++currentPlaybackRequestId)
                currentPlaybackRequestId = reqId
                committedWebViewRequestId = reqId
                currentLoadedVideoId = targetId
                val alreadyReady = shortsSlotAPreloadedReady
                mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
                cancelFirstFrameSafetyTimeout()
                clearMidPlaybackBufferingOnMain()
                _progressState.value = PlaybackProgressState()
                _state.value = _state.value.copy(
                    activeTabId = tabId,
                    videoId = targetId,
                    playbackRequestId = reqId,
                    isExtracting = false,
                    stream = stream,
                    selectedQuality = YouTubeQualityOption.Q_360P,
                    resolvedQualityBadge = YouTubeQualityOption.Q_360P.shortBadge,
                    isAudioOnlyMode = false,
                    isMusicSessionActive = false,
                    isMuted = false,
                    captionsEnabled = false,
                    availableCaptionTracks = emptyList(),
                    activeCaptionLanguageCode = null,
                    isPlaying = true,
                    isBuffering = !alreadyReady,
                    isVideoReadyForDisplay = alreadyReady,
                    hasFatalPlaybackError = false,
                    isDirectWatchFallbackMode = false,
                    isLive = false,
                    isDvrEnabled = false,
                    isAtLiveEdge = true,
                    isLiveStreamEnded = false,
                    showReconnectLivePill = false
                )
                applyShortsSlotVisibilityAlpha()
                promoteSlotAToForegroundOnMain()
                if (!alreadyReady) {
                    scheduleFatalPlaybackTimeout()
                }
                syncForegroundService(isPlaying = true, overrideTitle = "${stream.title} • ${stream.author}")

                // Immediately pre-buffer N + 2 silently in old Slot B
                preloadShortInSlotB(context, nextId)
                return
            }
        }

        // Case 3: Cache Miss (initial Short, rapid multi-skip, or backward swipe to N - 1)
        // Always enforce strict audio mutual exclusion by silencing the inactive slot FIRST.
        if (currentSlot == ShortsPlaybackSlot.SLOT_A) {
            silenceAndPauseSlotB()
            shortsSlotBIsPreloading = false
            shortsSlotAIsPreloading = false
            shortsSlotAPreloadedVideoId = ""
            shortsSlotAPreloadedReady = false
            applyShortsSlotVisibilityAlpha()
            playExtractedStream(
                context = context,
                tabId = tabId,
                stream = stream,
                coolEcoMode = coolEcoMode,
                overrideQuality = YouTubeQualityOption.Q_360P,
                startSeconds = 0,
                isMusicSession = false
            )
            // Silently pre-buffer N + 1 in Slot B
            preloadShortInSlotB(context, nextId)
        } else {
            silenceAndPauseSlotA()
            shortsSlotAIsPreloading = false
            shortsSlotBIsPreloading = false
            shortsSlotBPreloadedReady = false
            val reqId = ++shortsRequestSeq
            shortsSlotBRequestId = reqId
            shortsSlotBVideoId = targetId
            mainHandler.removeCallbacks(fatalPlaybackTimeoutRunnable)
            cancelFirstFrameSafetyTimeout()
            clearMidPlaybackBufferingOnMain()
            _progressState.value = PlaybackProgressState()
            _state.value = _state.value.copy(
                activeTabId = tabId,
                videoId = targetId,
                playbackRequestId = reqId,
                isExtracting = false,
                stream = stream,
                selectedQuality = YouTubeQualityOption.Q_360P,
                resolvedQualityBadge = YouTubeQualityOption.Q_360P.shortBadge,
                isAudioOnlyMode = false,
                isMusicSessionActive = false,
                isMuted = false,
                captionsEnabled = false,
                availableCaptionTracks = emptyList(),
                activeCaptionLanguageCode = null,
                isPlaying = false,
                isBuffering = true,
                isVideoReadyForDisplay = false,
                hasFatalPlaybackError = false,
                isDirectWatchFallbackMode = false,
                isLive = false,
                isDvrEnabled = false,
                isAtLiveEdge = true,
                isLiveStreamEnded = false,
                showReconnectLivePill = false
            )
            applyShortsSlotVisibilityAlpha()
            scheduleFatalPlaybackTimeout()
            loadVideoInSlotB(context, targetId, reqId, preloadMode = false)
            // Silently pre-buffer N + 1 in Slot A
            preloadShortInSlotA(context, nextId)
        }
    }

    /**
     * Triggers silent background pre-buffering of [nextShortVideoId] in whichever slot is
     * currently inactive (useful once the Shorts feed finishes fetching additional items).
     */
    fun preloadNextShortInBackground(context: Context, nextShortVideoId: String?) {
        if (!isShortsDualSlotActive) return
        val nextId = nextShortVideoId?.trim()?.takeIf { it.isNotBlank() } ?: return
        if (nextId == _state.value.videoId) return
        when (_activeShortsSlot.value) {
            ShortsPlaybackSlot.SLOT_A -> {
                if (shortsSlotBVideoId != nextId) {
                    preloadShortInSlotB(context, nextId)
                }
            }
            ShortsPlaybackSlot.SLOT_B -> {
                if (shortsSlotAPreloadedVideoId != nextId) {
                    preloadShortInSlotA(context, nextId)
                }
            }
        }
    }

    private fun preloadShortInSlotB(context: Context, nextVideoId: String?) {
        if (!isShortsDualSlotActive) return
        if (nextVideoId.isNullOrBlank()) {
            shortsSlotBIsPreloading = false
            shortsSlotBVideoId = ""
            shortsSlotBPreloadedReady = false
            silenceAndPauseSlotB()
            return
        }
        if (_activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B) return
        if (shortsSlotBVideoId == nextVideoId && (shortsSlotBPreloadedReady || shortsSlotBIsPreloading)) {
            return
        }
        val reqId = ++shortsRequestSeq
        shortsSlotBRequestId = reqId
        shortsSlotBVideoId = nextVideoId
        shortsSlotBPreloadedReady = false
        shortsSlotBIsPreloading = true
        applyShortsSlotVisibilityAlpha()
        loadVideoInSlotB(context, nextVideoId, reqId, preloadMode = true)
    }

    private fun preloadShortInSlotA(context: Context, nextVideoId: String?) {
        if (!isShortsDualSlotActive) return
        if (nextVideoId.isNullOrBlank()) {
            shortsSlotAIsPreloading = false
            shortsSlotAPreloadedVideoId = ""
            shortsSlotAPreloadedReady = false
            silenceAndPauseSlotA()
            return
        }
        if (_activeShortsSlot.value == ShortsPlaybackSlot.SLOT_A) return
        if (shortsSlotAPreloadedVideoId == nextVideoId && (shortsSlotAPreloadedReady || shortsSlotAIsPreloading)) {
            return
        }
        val reqId = ++currentPlaybackRequestId
        shortsSlotAPreloadedRequestId = reqId
        shortsSlotAPreloadedVideoId = nextVideoId
        shortsSlotAPreloadedReady = false
        shortsSlotAIsPreloading = true
        internalAllowPause = true
        applyShortsSlotVisibilityAlpha()
        val wv = getOrCreatePlayerWebView(context)
        wv.userExplicitlyPaused = false
        if (isIframeShellLoaded && !isDirectWatchFallbackActive) {
            shortsSlotAPendingPreloadVideoId = null
            dispatchSlotAMutedPreloadJs(nextVideoId, reqId)
        } else {
            shortsSlotAPendingPreloadVideoId = nextVideoId
            shortsSlotAPendingPreloadRequestId = reqId
            if (!isIframeShellWarming) {
                isIframeShellWarming = true
                isDirectWatchFallbackActive = false
                wv.loadDataWithBaseURL(
                    "https://www.youtube.com",
                    buildIframeWrapperHtml(
                        initialVideoId = nextVideoId,
                        initialRequestId = reqId,
                        preferredQuality = "medium",
                        initialPlaybackRate = 1.0f,
                        initialCaptionsEnabled = false,
                        initialMaxAudioEnabled = _state.value.maxAudioQualityEnabled,
                        initialAudioFadeEnabled = false,
                        initialIsLiveMode = false,
                        initialStartSeconds = 0
                    ),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    }

    private fun dispatchSlotAMutedPreloadJs(videoId: String, requestId: Long) {
        val wv = playerWebView ?: return
        val safeVidJs = JSONObject.quote(videoId)
        currentLoadedVideoId = videoId
        internalAllowPause = true
        wv.evaluateJavascript(
            """
            (function() {
                window.__vidtubeShortsSlotAPreloadActive = true;
                window.__bravoUserMuted = true;
                window.__bravoUserPaused = false;
                window.__vidtubeUserPaused = false;
                window.__bravoInternalAllowPause = true;
                window.__vidtubeIsLive = false;
                if (window.bravoSetMuted) window.bravoSetMuted(true);
                try {
                    if (window.bravoPlayer && typeof window.bravoPlayer.mute === 'function') window.bravoPlayer.mute();
                    var v = document.querySelector('video');
                    if (v) { v.muted = true; v.volume = 0; }
                } catch (_) {}
                if (window.bravoLoadVideo) {
                    window.bravoLoadVideo($safeVidJs, $requestId, 'medium', 0);
                } else if (window.bravoLoadVideoById) {
                    window.bravoLoadVideoById($safeVidJs, 'medium', $requestId, 0);
                }
                window.__vidtubeShortsSlotAPreloadActive = true;
                window.__bravoUserMuted = true;
                if (window.bravoSetMuted) window.bravoSetMuted(true);
                try {
                    if (window.bravoPlayer && typeof window.bravoPlayer.mute === 'function') window.bravoPlayer.mute();
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }

    private fun handleSlotAPreloadFirstFrameOnMain(requestId: Long) {
        if (!isShortsDualSlotActive || _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_B) return
        if (requestId > 0L && requestId != shortsSlotAPreloadedRequestId) return
        shortsSlotAPreloadedReady = true
        shortsSlotAIsPreloading = false
        silenceAndPauseSlotA(seekToZero = true)
    }

    private fun promoteSlotAToForegroundOnMain() {
        val wv = playerWebView ?: return
        internalAllowPause = false
        wv.isPlayerSessionActive = true
        wv.userExplicitlyPaused = false
        wv.ensureAwakeAndVisible()
        wv.evaluateJavascript(
            """
            (function() {
                window.__vidtubeShortsSlotAPreloadActive = false;
                window.__bravoUserMuted = false;
                window.__bravoUserPaused = false;
                window.__vidtubeUserPaused = false;
                window.__bravoInternalAllowPause = false;
                window.__vidtubeInternalSwitch = false;
                window.__bravoPlaybackRate = 1.0;
                if (window.bravoSetMuted) window.bravoSetMuted(false);
                try {
                    if (window.bravoPlayer) {
                        if (typeof window.bravoPlayer.unMute === 'function') window.bravoPlayer.unMute();
                        if (typeof window.bravoPlayer.setVolume === 'function') window.bravoPlayer.setVolume(100);
                        if (typeof window.bravoPlayer.setPlaybackRate === 'function') window.bravoPlayer.setPlaybackRate(1.0);
                    }
                    var v = document.querySelector('video');
                    if (v) { v.muted = false; v.volume = 1.0; v.playbackRate = 1.0; }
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
    }

    private fun silenceAndPauseSlotA(seekToZero: Boolean = false) {
        val wv = playerWebView ?: return
        internalAllowPause = true
        wv.userExplicitlyPaused = true
        val seekJs = if (seekToZero) "if (window.bravoSeekTo) window.bravoSeekTo(0);" else ""
        wv.evaluateJavascript(
            """
            (function() {
                window.__bravoUserMuted = true;
                window.__bravoInternalAllowPause = true;
                window.__bravoUserPaused = true;
                window.__vidtubeUserPaused = true;
                if (window.bravoSetMuted) window.bravoSetMuted(true);
                if (window.bravoPause) window.bravoPause();
                $seekJs
                try {
                    if (window.bravoPlayer) {
                        if (typeof window.bravoPlayer.mute === 'function') window.bravoPlayer.mute();
                        if (typeof window.bravoPlayer.pauseVideo === 'function') window.bravoPlayer.pauseVideo();
                    }
                    var v = document.querySelector('video');
                    if (v) { v.muted = true; v.volume = 0; v.pause(); }
                } catch (_) {}
            })();
            """.trimIndent(),
            null
        )
    }

    private fun loadVideoInSlotB(
        context: Context,
        videoId: String,
        requestId: Long,
        preloadMode: Boolean
    ) {
        getOrCreateShortsSlotBHolder(context)
        if (shortsSlotBReady) {
            shortsSlotBPendingVideoId = null
            dispatchSlotBLoadJs(videoId, requestId, preloadMode)
        } else {
            shortsSlotBPendingVideoId = videoId
            shortsSlotBPendingRequestId = requestId
            shortsSlotBPendingPreloadMode = preloadMode
        }
    }

    private fun dispatchSlotBLoadJs(
        videoId: String,
        requestId: Long,
        preloadMode: Boolean
    ) {
        val wv = shortsSlotBWebView ?: return
        val safeVidJs = JSONObject.quote(videoId)
        wv.isPlayerSessionActive = !preloadMode
        wv.userExplicitlyPaused = false
        wv.evaluateJavascript(
            "if (window.shortsSlotLoad) window.shortsSlotLoad($safeVidJs, $requestId, $preloadMode);",
            null
        )
    }

    private fun promoteSlotBToForegroundOnMain(requestId: Long) {
        val wv = shortsSlotBWebView ?: return
        wv.isPlayerSessionActive = true
        wv.userExplicitlyPaused = false
        wv.ensureAwakeAndVisible()
        wv.evaluateJavascript(
            "if (window.shortsSlotPromoteToForeground) window.shortsSlotPromoteToForeground($requestId);",
            null
        )
    }

    private fun silenceAndPauseSlotB() {
        val wv = shortsSlotBWebView ?: return
        wv.userExplicitlyPaused = true
        wv.isPlayerSessionActive = false
        wv.evaluateJavascript(
            "if (window.shortsSlotSilenceAndPause) window.shortsSlotSilenceAndPause();",
            null
        )
    }

    private fun applyShortsSlotVisibilityAlpha() {
        val slotAAlpha = when {
            isSurfaceMinimized -> 0f
            isShortsDualSlotActive && _activeShortsSlot.value != ShortsPlaybackSlot.SLOT_A -> 0f
            else -> 1f
        }
        val slotBAlpha = when {
            isSurfaceMinimized -> 0f
            isShortsDualSlotActive && _activeShortsSlot.value == ShortsPlaybackSlot.SLOT_B -> 1f
            else -> 0f
        }

        playerWebView?.let { wv ->
            if (wv.layerType != View.LAYER_TYPE_NONE) wv.setLayerType(View.LAYER_TYPE_NONE, null)
            if (wv.visibility != View.VISIBLE) wv.visibility = View.VISIBLE
            if (wv.alpha != slotAAlpha) wv.alpha = slotAAlpha
        }
        persistentHolderFrame?.let { frame ->
            if (frame.layerType != View.LAYER_TYPE_NONE) frame.setLayerType(View.LAYER_TYPE_NONE, null)
            if (frame.visibility != View.VISIBLE) frame.visibility = View.VISIBLE
            if (frame.alpha != slotAAlpha) frame.alpha = slotAAlpha
        }
        shortsSlotBWebView?.let { wv ->
            if (wv.layerType != View.LAYER_TYPE_NONE) wv.setLayerType(View.LAYER_TYPE_NONE, null)
            if (wv.visibility != View.VISIBLE) wv.visibility = View.VISIBLE
            if (wv.alpha != slotBAlpha) wv.alpha = slotBAlpha
        }
        shortsSlotBHolderFrame?.let { frame ->
            if (frame.layerType != View.LAYER_TYPE_NONE) frame.setLayerType(View.LAYER_TYPE_NONE, null)
            if (frame.visibility != View.VISIBLE) frame.visibility = View.VISIBLE
            if (frame.alpha != slotBAlpha) frame.alpha = slotBAlpha
        }
    }

    private fun buildShortsSlotBIframeHtml(): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8" />
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                <style>
                    html, body {
                        margin: 0 !important;
                        padding: 0 !important;
                        width: 100% !important;
                        height: 100% !important;
                        background: #000 !important;
                        overflow: hidden !important;
                    }
                    #shorts-slot-b-player, iframe {
                        position: fixed !important;
                        inset: 0 !important;
                        width: 100% !important;
                        height: 100% !important;
                        border: 0 !important;
                        background: #000 !important;
                    }
                </style>
            </head>
            <body>
                <div id="shorts-slot-b-player"></div>
                <script>
                    window.__shortsSlotPlayer = null;
                    window.__shortsSlotReady = false;
                    window.__shortsPreloadMode = true;
                    window.__shortsActiveReqId = 0;
                    window.__shortsTargetVid = '';
                    window.__shortsFirstFrameFired = false;
                    window.__shortsPreloadDone = false;
                    window.__shortsWatcherTimer = null;
                    window.__bravoUserPaused = false;
                    window.__vidtubeUserPaused = false;
                    window.__bravoInternalAllowPause = true;
                    window.__bravoUserMuted = true;

                    function stopShortsWatcher() {
                        if (window.__shortsWatcherTimer !== null) {
                            clearInterval(window.__shortsWatcherTimer);
                            window.__shortsWatcherTimer = null;
                        }
                    }

                    function forceMuteElements(muted) {
                        try {
                            var v = document.querySelector('video');
                            if (v) {
                                v.muted = !!muted;
                                v.volume = muted ? 0 : 1.0;
                            }
                        } catch (_) {}
                    }

                    function startShortsWatcher(videoId, requestId) {
                        stopShortsWatcher();
                        var ticks = 0;
                        window.__shortsWatcherTimer = setInterval(function() {
                            ticks++;
                            if (ticks > 200 || window.__shortsActiveReqId !== requestId) {
                                stopShortsWatcher();
                                return;
                            }
                            var p = window.__shortsSlotPlayer;
                            if (!p || typeof p.getPlayerState !== 'function') return;
                            try {
                                var st = p.getPlayerState();
                                var cur = (typeof p.getCurrentTime === 'function') ? (p.getCurrentTime() || 0) : 0;
                                var d = (typeof p.getVideoData === 'function') ? p.getVideoData() : null;
                                var loadedVid = (d && d.video_id) ? String(d.video_id) : '';
                                if (loadedVid && loadedVid !== String(videoId)) return;

                                if (window.__shortsPreloadMode) {
                                    if (typeof p.mute === 'function') p.mute();
                                    forceMuteElements(true);
                                    if (st === 1 && (cur > 0.02 || ticks >= 5)) {
                                        window.__shortsPreloadDone = true;
                                        window.__bravoInternalAllowPause = true;
                                        if (typeof p.seekTo === 'function') p.seekTo(0, true);
                                        if (typeof p.pauseVideo === 'function') p.pauseVideo();
                                        stopShortsWatcher();
                                        if (window.ShortsSlotBBridge) {
                                            window.ShortsSlotBBridge.onSlotBPreloaded(String(videoId), requestId);
                                        }
                                    }
                                } else {
                                    if (st === 1 && (cur > 0.02 || ticks >= 6)) {
                                        if (!window.__shortsFirstFrameFired) {
                                            window.__shortsFirstFrameFired = true;
                                            stopShortsWatcher();
                                            if (window.ShortsSlotBBridge) {
                                                window.ShortsSlotBBridge.onSlotBFirstFrame(String(videoId), requestId);
                                            }
                                        }
                                    }
                                }
                            } catch (_) {}
                        }, 60);
                    }

                    window.shortsSlotLoad = function(videoId, requestId, preloadMode) {
                        window.__shortsTargetVid = String(videoId || '');
                        window.__shortsActiveReqId = Number(requestId || 0);
                        window.__shortsPreloadMode = !!preloadMode;
                        window.__shortsFirstFrameFired = false;
                        window.__shortsPreloadDone = false;
                        window.__bravoUserPaused = false;
                        window.__vidtubeUserPaused = false;
                        window.__bravoInternalAllowPause = !!preloadMode;
                        window.__bravoUserMuted = !!preloadMode;

                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        try {
                            if (preloadMode) {
                                if (typeof p.mute === 'function') p.mute();
                                forceMuteElements(true);
                            } else {
                                if (typeof p.unMute === 'function') p.unMute();
                                if (typeof p.setVolume === 'function') p.setVolume(100);
                                forceMuteElements(false);
                            }
                            if (typeof p.setPlaybackRate === 'function') p.setPlaybackRate(1.0);
                            p.loadVideoById({
                                videoId: window.__shortsTargetVid,
                                startSeconds: 0,
                                suggestedQuality: 'medium'
                            });
                            startShortsWatcher(window.__shortsTargetVid, window.__shortsActiveReqId);
                        } catch (_) {}
                    };

                    window.shortsSlotPromoteToForeground = function(requestId) {
                        window.__shortsPreloadMode = false;
                        window.__bravoInternalAllowPause = false;
                        window.__bravoUserPaused = false;
                        window.__vidtubeUserPaused = false;
                        window.__bravoUserMuted = false;
                        if (requestId) window.__shortsActiveReqId = Number(requestId);
                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        try {
                            if (typeof p.unMute === 'function') p.unMute();
                            if (typeof p.setVolume === 'function') p.setVolume(100);
                            if (typeof p.setPlaybackRate === 'function') p.setPlaybackRate(1.0);
                            forceMuteElements(false);
                            if (typeof p.playVideo === 'function') p.playVideo();
                            if (!window.__shortsPreloadDone && !window.__shortsFirstFrameFired) {
                                startShortsWatcher(window.__shortsTargetVid, window.__shortsActiveReqId);
                            }
                        } catch (_) {}
                    };

                    window.shortsSlotSilenceAndPause = function() {
                        stopShortsWatcher();
                        window.__shortsPreloadMode = true;
                        window.__bravoInternalAllowPause = true;
                        window.__bravoUserPaused = true;
                        window.__vidtubeUserPaused = true;
                        window.__bravoUserMuted = true;
                        var p = window.__shortsSlotPlayer;
                        if (p && window.__shortsSlotReady) {
                            try {
                                if (typeof p.mute === 'function') p.mute();
                                if (typeof p.pauseVideo === 'function') p.pauseVideo();
                            } catch (_) {}
                        }
                        forceMuteElements(true);
                        try {
                            var v = document.querySelector('video');
                            if (v) v.pause();
                        } catch (_) {}
                    };

                    window.shortsSlotTogglePlayPause = function(shouldPlay) {
                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        try {
                            if (shouldPlay) {
                                window.__shortsPreloadMode = false;
                                window.__bravoInternalAllowPause = false;
                                window.__bravoUserPaused = false;
                                window.__vidtubeUserPaused = false;
                                window.__bravoUserMuted = false;
                                if (typeof p.unMute === 'function') p.unMute();
                                if (typeof p.setVolume === 'function') p.setVolume(100);
                                forceMuteElements(false);
                                if (typeof p.playVideo === 'function') p.playVideo();
                            } else {
                                window.__bravoInternalAllowPause = true;
                                window.__bravoUserPaused = true;
                                window.__vidtubeUserPaused = true;
                                if (typeof p.pauseVideo === 'function') p.pauseVideo();
                            }
                        } catch (_) {}
                    };

                    window.shortsSlotReplayFromStart = function(targetRate) {
                        if (window.__shortsPreloadMode) return;
                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        var rate = Number(targetRate || 1.0);
                        try {
                            window.__shortsPreloadMode = false;
                            window.__bravoInternalAllowPause = false;
                            window.__bravoUserPaused = false;
                            window.__vidtubeUserPaused = false;
                            window.__bravoUserMuted = false;
                            if (typeof p.unMute === 'function') p.unMute();
                            if (typeof p.setVolume === 'function') p.setVolume(100);
                            if (typeof p.setPlaybackRate === 'function') p.setPlaybackRate(rate);
                            forceMuteElements(false);
                            var v = document.querySelector('video');
                            if (v) v.playbackRate = rate;
                            if (typeof p.seekTo === 'function') p.seekTo(0, true);
                            if (typeof p.playVideo === 'function') p.playVideo();
                        } catch (_) {}
                    };

                    window.shortsSlotSetRate = function(rate) {
                        if (window.__shortsPreloadMode) return;
                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        var r = Number(rate || 1.0);
                        try {
                            if (typeof p.setPlaybackRate === 'function') p.setPlaybackRate(r);
                            var v = document.querySelector('video');
                            if (v) v.playbackRate = r;
                        } catch (_) {}
                    };

                    window.shortsSlotPollProgress = function(requestId) {
                        if (window.__shortsPreloadMode || window.__shortsActiveReqId !== Number(requestId)) return;
                        var p = window.__shortsSlotPlayer;
                        if (!p || !window.__shortsSlotReady) return;
                        try {
                            var cur = (typeof p.getCurrentTime === 'function') ? (p.getCurrentTime() || 0) : 0;
                            var dur = (typeof p.getDuration === 'function') ? (p.getDuration() || 0) : 0;
                            var st = (typeof p.getPlayerState === 'function') ? p.getPlayerState() : -1;
                            var playing = (st === 1) && !window.__bravoUserPaused && !window.__vidtubeUserPaused;
                            if (window.ShortsSlotBBridge) {
                                window.ShortsSlotBBridge.onSlotBProgress(cur, dur, playing, Number(requestId));
                            }
                        } catch (_) {}
                    };

                    function onYouTubeIframeAPIReady() {
                        window.__shortsSlotPlayer = new YT.Player('shorts-slot-b-player', {
                            host: 'https://www.youtube-nocookie.com',
                            width: '100%',
                            height: '100%',
                            playerVars: {
                                autoplay: 1,
                                mute: 1,
                                playsinline: 1,
                                controls: 0,
                                disablekb: 1,
                                enablejsapi: 1,
                                fs: 0,
                                iv_load_policy: 3,
                                modestbranding: 1,
                                rel: 0,
                                origin: 'https://www.youtube.com'
                            },
                            events: {
                                onReady: function(ev) {
                                    window.__shortsSlotReady = true;
                                    try { ev.target.mute(); } catch (_) {}
                                    if (window.ShortsSlotBBridge) {
                                        window.ShortsSlotBBridge.onSlotBReady();
                                    }
                                },
                                onStateChange: function(ev) {
                                    var st = ev.data;
                                    if (window.__shortsPreloadMode) {
                                        try { ev.target.mute(); } catch (_) {}
                                        forceMuteElements(true);
                                        if (st === 1 && window.__shortsPreloadDone) {
                                            try { ev.target.pauseVideo(); } catch (_) {}
                                        }
                                    }
                                    if (window.ShortsSlotBBridge) {
                                        window.ShortsSlotBBridge.onSlotBStateChanged(
                                            st,
                                            String(window.__shortsTargetVid || ''),
                                            Number(window.__shortsActiveReqId || 0)
                                        );
                                    }
                                },
                                onError: function(ev) {
                                    stopShortsWatcher();
                                    if (window.ShortsSlotBBridge) {
                                        window.ShortsSlotBBridge.onSlotBEmbedError(
                                            String(window.__shortsTargetVid || ''),
                                            Number(window.__shortsActiveReqId || 0),
                                            Number(ev.data || 0)
                                        );
                                    }
                                }
                            }
                        });
                    }
                </script>
                <script src="https://www.youtube.com/iframe_api" async></script>
            </body>
            </html>
        """.trimIndent()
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
    isShortsMode: Boolean = false,
    onPortraitVerticalDragDelta: ((deltaPx: Float) -> Unit)? = null,
    onPortraitVerticalDragEnd: ((velocityPxPerSec: Float) -> Unit)? = null,
    onCompactMiniPlayerTap: (() -> Unit)? = null,
    showManualPipButton: Boolean = false,
    onEnterPip: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val playerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
    val activeShortsSlot by NativeYouTubePlayerEngine.activeShortsSlot.collectAsStateWithLifecycle()

    if (playerState.activeTabId != tabId || (playerState.stream == null && !playerState.isExtracting)) {
        return
    }

    val persistentHolder = remember(context) { NativeYouTubePlayerEngine.getOrCreatePersistentHolder(context) }

    LaunchedEffect(
        isFullyMinimized,
        isShortsMode,
        activeShortsSlot,
        playerState.videoId,
        playerState.isAudioOnlyMode,
        playerState.isPlaying
    ) {
        NativeYouTubePlayerEngine.setMinimizedSurfaceAlpha(isFullyMinimized)
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var activeInTreeMenu by remember { mutableStateOf(InTreePlayerMenu.NONE) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var lastInteractionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastControlInteractionMs by remember { mutableLongStateOf(0L) }
    var wasFullscreen by remember { mutableStateOf(playerState.isFullscreen) }

    val markControlInteraction = {
        lastControlInteractionMs = SystemClock.uptimeMillis()
        lastInteractionTick = System.currentTimeMillis()
    }

    LaunchedEffect(activeInTreeMenu) {
        lastControlInteractionMs = SystemClock.uptimeMillis()
        lastInteractionTick = System.currentTimeMillis()
        NativeYouTubePlayerEngine.setInTreeMenuOpen(activeInTreeMenu != InTreePlayerMenu.NONE)
        if (activeInTreeMenu == InTreePlayerMenu.QUALITY || activeInTreeMenu == InTreePlayerMenu.AUDIO_TRACK) {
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
            activity?.requestedOrientation = if (isTablet) {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            } else {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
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

    // BackHandler in fullscreen closes in-tree menu first, or exits fullscreen without pausing
    BackHandler(enabled = !isShortsMode && (playerState.isFullscreen || activeInTreeMenu != InTreePlayerMenu.NONE)) {
        markControlInteraction()
        if (activeInTreeMenu != InTreePlayerMenu.NONE) {
            activeInTreeMenu = InTreePlayerMenu.NONE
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

    // Poll progress & live play/pause state every 500ms ONLY while Activity lifecycle is at least STARTED (foreground).
    // Automatically pauses all JS bridge polling when backgrounded to eliminate main-thread/IPC storms.
    LaunchedEffect(playerState.stream?.videoId, playerState.playbackRequestId, isLifecycleStarted) {
        if (!isLifecycleStarted) return@LaunchedEffect
        while (isLifecycleStarted) {
            NativeYouTubePlayerEngine.refreshProgressIfPlayingInForeground()
            delay(500L)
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
                val videoAspect = 16f / 9f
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
        val slotAIsForeground = !isShortsMode || activeShortsSlot == ShortsPlaybackSlot.SLOT_A

        // 1. Single never-detached AndroidView hosting BackgroundAwareWebView (Slot A) with native LAYER_TYPE_NONE compositing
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
                // webView.alpha = 0f is strictly scoped to minimized mini-player OR inactive Shorts preload slot.
                NativeYouTubePlayerEngine.ensureWebViewAttachedToHolder(holder)
                NativeYouTubePlayerEngine.setMinimizedSurfaceAlpha(isFullyMinimized)
                val targetSlotAAlpha = if (!isFullyMinimized && !playerState.isAudioOnlyMode && slotAIsForeground) 1f else 0f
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
                .zIndex(if (isShortsMode && slotAIsForeground) 0.2f else 0f)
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

        // 1b. Scoped Secondary Shorts Preload WebView (Slot B) — mounted STRICTLY while Shorts is open,
        //     and immediately destroyed via exitShortsDualSlotSession() on Shorts exit.
        if (isShortsMode) {
            val slotBIsForeground = activeShortsSlot == ShortsPlaybackSlot.SLOT_B
            val slotBHolder = remember(context, isShortsMode) {
                NativeYouTubePlayerEngine.getOrCreateShortsSlotBHolder(context)
            }
            AndroidView(
                factory = {
                    (slotBHolder.parent as? ViewGroup)?.removeView(slotBHolder)
                    slotBHolder
                },
                update = { holder ->
                    val targetSlotBAlpha = if (!isFullyMinimized && slotBIsForeground) 1f else 0f
                    if (holder.layerType != View.LAYER_TYPE_NONE) {
                        holder.setLayerType(View.LAYER_TYPE_NONE, null)
                    }
                    if (holder.visibility != View.VISIBLE) holder.visibility = View.VISIBLE
                    if (holder.alpha != targetSlotBAlpha) holder.alpha = targetSlotBAlpha
                    for (i in 0 until holder.childCount) {
                        val child = holder.getChildAt(i)
                        if (child.layerType != View.LAYER_TYPE_NONE) {
                            child.setLayerType(View.LAYER_TYPE_NONE, null)
                        }
                        if (child.visibility != View.VISIBLE) child.visibility = View.VISIBLE
                        if (child.alpha != targetSlotBAlpha) child.alpha = targetSlotBAlpha
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .zIndex(if (slotBIsForeground) 0.2f else 0f)
            )
        }

        // Shared controls visibility & smooth cross-fade alpha (auto-hides in Audio-Only mode too)
        val shouldShowFullControls = !isShortsMode &&
            !isCompactMiniMode &&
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

        // Keep fullscreen pinch-to-zoom & pan eligibility synced without touching existing 1-finger gesture state
        pinchCanActivateRef.value = playerState.isFullscreen &&
            !isShortsMode &&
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
        val currentMiniTapCallback by rememberUpdatedState(onCompactMiniPlayerTap)

        fun buildPlayerGestureModifier(isControlsOverlayLayer: Boolean): Modifier = Modifier.pointerInput(isControlsOverlayLayer) {
            val velocityTracker = VelocityTracker()
            val edgeGuardPx = 24.dp.toPx()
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
                    else -> 0 // Wide center 50% (0.25f..0.75f): Portrait minimize / Hold-for-2x / Tap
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

                // mode: 0 = UNDECIDED, 1 = BRIGHTNESS, 2 = VOLUME, 3 = PORTRAIT_MINIMIZE, 4 = HOLD_2X, 5 = ABORTED
                var mode = 0
                var lastVelocityY = 0f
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
                                // Quick single tap
                                change.consume()
                                if (currentIsCompactMiniMode) {
                                    currentMiniTapCallback?.invoke()
                                } else if (currentActiveInTreeMenu != InTreePlayerMenu.NONE) {
                                    markControlInteraction()
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                } else if (isControlsOverlayLayer) {
                                    controlsVisible = false
                                } else {
                                    controlsVisible = !controlsVisible
                                }
                                lastInteractionTick = System.currentTimeMillis()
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
                                } else if (canPortraitMinimize && verticalDominates) {
                                    mode = 3
                                    velocityTracker.resetTracking()
                                    lastVelocityY = 0f
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, pos)
                                    if (stepDy.isFinite()) {
                                        currentDragDeltaCallback?.invoke(stepDy)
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
                    }
                }
            }
        }

        // 3. Transparent Tap-Anywhere, Brightness/Volume Swipe, Hold-for-2x & Portrait Minimize Gesture Catcher
        if (!isFullyMinimized && !isShortsMode) {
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
        if (controlsOverlayAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(3f)
                    .graphicsLayer { alpha = controlsOverlayAlpha }
                    .background(if (shouldShowFullControls) Color(0x55000000) else Color.Transparent)
                    .then(
                        if (shouldShowFullControls) {
                            buildPlayerGestureModifier(isControlsOverlayLayer = true)
                        } else {
                            Modifier
                        }
                    )
            ) {
                // Top Control Row:
                // Left: Compact AD-FREE pill + single-line ellipsized video title ONLY in Landscape Fullscreen
                // Right: CC (Subtitles), Quality (360p / 1080p / Max), Speed (1x), and compact Web Player pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = if (playerState.isFullscreen) {
                            Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        } else {
                            Modifier.padding(end = 6.dp)
                        }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = playerPillActiveEmerald,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "AD-FREE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        if (playerState.isFullscreen) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = playerState.stream?.title ?: "Loading video…",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // CC (Subtitles) Toggle Pill — OFF by default
                        val subtitlesMenuOpen = activeInTreeMenu == InTreePlayerMenu.SUBTITLES
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (playerState.captionsEnabled || subtitlesMenuOpen) playerPillActiveEmerald else playerPillFill,
                            border = BorderStroke(
                                1.dp,
                                if (playerState.captionsEnabled || subtitlesMenuOpen) Color.White.copy(alpha = 0.45f) else playerPillBorder
                            ),
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    markControlInteraction()
                                    if (!playerState.captionsEnabled &&
                                        playerState.isVideoReadyForDisplay &&
                                        playerState.availableCaptionTracks.isEmpty()
                                    ) {
                                        activeInTreeMenu = if (subtitlesMenuOpen) {
                                            InTreePlayerMenu.NONE
                                        } else {
                                            InTreePlayerMenu.SUBTITLES
                                        }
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
                                    modifier = Modifier.size(15.dp)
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
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        // Multi-Language Audio Track Selector Pill (shown alongside CC, Quality & Speed when > 1 track)
                        if (playerState.availableAudioTracks.size > 1) {
                            val audioTrackMenuOpen = activeInTreeMenu == InTreePlayerMenu.AUDIO_TRACK
                            val audioTrackPillLabel = if (playerState.isFullscreen && playerState.activeAudioTrackLabel.isNotBlank()) {
                                playerState.activeAudioTrackLabel.split(" ").firstOrNull().orEmpty().take(10).ifBlank { "Audio" }
                            } else {
                                "Audio"
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (audioTrackMenuOpen) playerPillActiveEmerald else playerPillFill,
                                border = BorderStroke(
                                    1.dp,
                                    if (audioTrackMenuOpen) Color.White.copy(alpha = 0.45f) else playerPillBorder
                                ),
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        markControlInteraction()
                                        activeInTreeMenu = if (audioTrackMenuOpen) {
                                            InTreePlayerMenu.NONE
                                        } else {
                                            InTreePlayerMenu.AUDIO_TRACK
                                        }
                                    }
                                    .testTag("native_yt_audio_track_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = "Audio Track",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = audioTrackPillLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Quality Selector Pill (opens in-tree overlay panel — zero PopupWindow!)
                        val qualityMenuOpen = activeInTreeMenu == InTreePlayerMenu.QUALITY
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (qualityMenuOpen) playerPillActiveEmerald else playerPillFill,
                            border = BorderStroke(
                                1.dp,
                                if (qualityMenuOpen) Color.White.copy(alpha = 0.45f) else playerPillBorder
                            ),
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    markControlInteraction()
                                    activeInTreeMenu = if (qualityMenuOpen) {
                                        InTreePlayerMenu.NONE
                                    } else {
                                        InTreePlayerMenu.QUALITY
                                    }
                                }
                                .testTag("native_yt_quality_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HighQuality,
                                    contentDescription = "Stream Quality",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (playerState.isBackgroundDataSaverActive && playerState.isMusicSessionActive) {
                                        "144p (Data Saver)"
                                    } else {
                                        playerState.resolvedQualityBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        // Playback Speed Selector Pill (locked to 1x when at live edge on a live stream)
                        val isLiveSpeedLocked = playerState.isLive && (playerState.isAtLiveEdge || !playerState.isDvrEnabled)
                        val speedMenuOpen = activeInTreeMenu == InTreePlayerMenu.SPEED
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (speedMenuOpen) playerPillActiveBlue else playerPillFill,
                            border = BorderStroke(
                                1.dp,
                                if (speedMenuOpen) Color.White.copy(alpha = 0.45f) else playerPillBorder
                            ),
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isLiveSpeedLocked) {
                                    markControlInteraction()
                                    activeInTreeMenu = if (speedMenuOpen) {
                                        InTreePlayerMenu.NONE
                                    } else {
                                        InTreePlayerMenu.SPEED
                                    }
                                }
                                .testTag("native_yt_speed_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = "Playback Speed",
                                    tint = if (isLiveSpeedLocked) Color.White.copy(alpha = 0.55f) else Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val speedLabel = if (isLiveSpeedLocked) {
                                    "1x"
                                } else if (playerState.playbackSpeed % 1f == 0f) {
                                    "${playerState.playbackSpeed.toInt()}x"
                                } else {
                                    "${playerState.playbackSpeed}x"
                                }
                                Text(
                                    text = speedLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = if (isLiveSpeedLocked) Color.White.copy(alpha = 0.55f) else Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        // Compact "Web Player" fallback pill
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    markControlInteraction()
                                    val vid = playerState.videoId.orEmpty()
                                    NativeYouTubePlayerEngine.setFullscreen(false)
                                    NativeYouTubePlayerEngine.releaseOrHideForTab(tabId)
                                    if (vid.isNotBlank()) {
                                        onSwitchToWebPlayer(vid)
                                    }
                                }
                                .testTag("native_yt_web_fallback_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Switch to Web Player",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (playerState.isFullscreen) "Web Player" else "Web",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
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
                        if (!playerState.isLive || playerState.isDvrEnabled) {
                            Surface(
                                shape = CircleShape,
                                color = playerPillFill,
                                border = BorderStroke(1.dp, playerPillBorder),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        markControlInteraction()
                                        NativeYouTubePlayerEngine.seekByDeltaMs(-10_000L)
                                    }
                                    .testTag("native_yt_rewind_10")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay10,
                                        contentDescription = "Rewind 10 seconds",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        BravoCenterPlayPauseButton(
                            isPlaying = playerState.isPlaying,
                            isLive = playerState.isLive,
                            playerLiveCrimson = playerLiveCrimson,
                            playerPillActiveEmerald = playerPillActiveEmerald,
                            onTogglePlayPause = {
                                markControlInteraction()
                                NativeYouTubePlayerEngine.togglePlayPause()
                            }
                        )

                        if (!playerState.isLive || (playerState.isDvrEnabled && !playerState.isAtLiveEdge)) {
                            Surface(
                                shape = CircleShape,
                                color = playerPillFill,
                                border = BorderStroke(1.dp, playerPillBorder),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        markControlInteraction()
                                        NativeYouTubePlayerEngine.seekByDeltaMs(10_000L)
                                    }
                                    .testTag("native_yt_forward_10")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Forward10,
                                        contentDescription = "Forward 10 seconds",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Bar isolated in a tiny leaf composable so playback progress ticks & scrub drag offsets
                // NEVER recompose the outer player, Watch sheet, Up Next list, Comments, or feed grids.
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 12.dp, end = 12.dp, bottom = 4.dp)
                )

                // Floating Picture-in-Picture (PiP) button inside the same controls overlay so it fades
                // in/out in exact lockstep with all other player controls (both while playing and paused)
                if (showManualPipButton &&
                    onEnterPip != null &&
                    !isInPipMode &&
                    !playerState.isAudioOnlyMode &&
                    activeInTreeMenu == InTreePlayerMenu.NONE &&
                    playerState.isVideoReadyForDisplay
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 38.dp, end = 2.dp)
                            .size(48.dp)
                            .clickable(
                                enabled = shouldShowFullControls,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                markControlInteraction()
                                onEnterPip()
                            }
                            .testTag("watch_pip_button")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "Picture-in-Picture",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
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

        // 5. In-Tree Compose Box Overlay Panel for Video Quality, Subtitles & Playback Speed
        //    (Zero separate Android PopupWindow/Dialog — status bar NEVER pops out and video alignment NEVER shifts!)
        AnimatedVisibility(
            visible = !isShortsMode &&
                !isCompactMiniMode &&
                activeInTreeMenu != InTreePlayerMenu.NONE &&
                (playerState.isVideoReadyForDisplay || playerState.stream != null),
            enter = fadeIn(tween(170, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140)) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(140)
                ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(8f)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        markControlInteraction()
                        activeInTreeMenu = InTreePlayerMenu.NONE
                    }
            ) {
                val panelAlignment = if (playerState.isFullscreen) {
                    Alignment.CenterEnd
                } else {
                    Alignment.Center
                }
                val maxPickerHeight = (maxHeight * 0.78f).coerceAtLeast(180.dp)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = playerPanelSurface,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .align(panelAlignment)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .widthIn(min = 230.dp, max = if (isTablet) 420.dp else 330.dp)
                        .heightIn(max = maxPickerHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume click inside panel */ }
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (activeInTreeMenu == InTreePlayerMenu.AUDIO_TRACK) {
                                    IconButton(
                                        onClick = {
                                            markControlInteraction()
                                            activeInTreeMenu = InTreePlayerMenu.QUALITY
                                        },
                                        modifier = Modifier
                                            .size(24.dp)
                                            .testTag("native_yt_audio_track_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back to settings",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = when (activeInTreeMenu) {
                                        InTreePlayerMenu.SUBTITLES -> "Subtitles (CC)"
                                        InTreePlayerMenu.QUALITY -> "Video Quality"
                                        InTreePlayerMenu.SPEED -> "Playback Speed"
                                        InTreePlayerMenu.AUDIO_TRACK -> "Audio Track"
                                        InTreePlayerMenu.NONE -> ""
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = Color.White
                                )
                                if (activeInTreeMenu == InTreePlayerMenu.QUALITY && playerState.activeAudioTierBadge.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (playerState.maxAudioQualityEnabled) {
                                            playerPillActiveEmerald.copy(alpha = 0.24f)
                                        } else {
                                            playerPillFill
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (playerState.maxAudioQualityEnabled) {
                                                Color(0xFF34D399).copy(alpha = 0.65f)
                                            } else {
                                                Color.White.copy(alpha = 0.20f)
                                            }
                                        ),
                                        modifier = Modifier.testTag("native_yt_active_audio_tier_badge")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = if (playerState.maxAudioQualityEnabled) Color(0xFF34D399) else Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = playerState.activeAudioTierBadge,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.5.sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            IconButton(
                                onClick = {
                                    markControlInteraction()
                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close menu",
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        // In-Tree Tab Switcher: Subtitles | Quality | [Audio] | Speed
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val menuTabs = buildList {
                                add(InTreePlayerMenu.SUBTITLES to "Subtitles")
                                add(InTreePlayerMenu.QUALITY to "Quality")
                                if (playerState.availableAudioTracks.size > 1) {
                                    add(InTreePlayerMenu.AUDIO_TRACK to "Audio")
                                }
                                add(InTreePlayerMenu.SPEED to "Speed")
                            }
                            menuTabs.forEach { (menuTab, tabTitle) ->
                                val isTabSelected = activeInTreeMenu == menuTab
                                val tabBgColor by animateColorAsState(
                                    targetValue = if (isTabSelected) Color(0xCC11161F) else playerPanelChipUnselected,
                                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                                    label = "player_menu_tab_bg"
                                )
                                val tabBorderColor by animateColorAsState(
                                    targetValue = if (isTabSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f),
                                    animationSpec = tween(160, easing = FastOutSlowInEasing),
                                    label = "player_menu_tab_border"
                                )
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = tabBgColor,
                                    border = BorderStroke(1.dp, tabBorderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .clickable {
                                            markControlInteraction()
                                            activeInTreeMenu = menuTab
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = tabTitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 10.sp
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Spacer(modifier = Modifier.height(6.dp))

                        when (activeInTreeMenu) {
                            InTreePlayerMenu.SUBTITLES -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xCC11161F), RoundedCornerShape(10.dp))
                                        .padding(6.dp)
                                ) {
                                    val isOffSelected = !playerState.captionsEnabled
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isOffSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isOffSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                markControlInteraction()
                                                NativeYouTubePlayerEngine.setCaptionsEnabled(false)
                                            }
                                            .testTag("native_yt_subtitle_off_option")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = "Off",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = if (isOffSelected) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 11.sp
                                                ),
                                                color = Color.White
                                            )
                                            if (isOffSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (playerState.availableCaptionTracks.isEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xCC11161F),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("native_yt_no_subtitles_notice")
                                        ) {
                                            Text(
                                                text = "No subtitles available for this video",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                            )
                                        }
                                    } else {
                                        playerState.availableCaptionTracks.forEach { track ->
                                            val isTrackSelected = playerState.captionsEnabled &&
                                                (playerState.activeCaptionLanguageCode.equals(track.languageCode, ignoreCase = true) ||
                                                    (playerState.activeCaptionLanguageCode == null && track == playerState.availableCaptionTracks.first()))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isTrackSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isTrackSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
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
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                ) {
                                                    Text(
                                                        text = track.menuLabel,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Medium,
                                                            fontSize = 11.sp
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
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            InTreePlayerMenu.QUALITY -> {
                                // Dynamic 2-column chip grid: Max Available (showing highest tier), Auto, and all levels from getAvailableQualityLevels()
                                val allOptions = YouTubeQualityOption.resolveDynamicMenuOptions(
                                    playerState.availableYtQualityLevels
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (selected) {
                                                        playerPillActiveEmerald
                                                    } else {
                                                        playerPanelChipUnselected
                                                    },
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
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
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                                    ) {
                                                        Text(
                                                            text = optionDisplayLabel,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                                fontSize = 11.sp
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
                                                                modifier = Modifier.size(13.dp)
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

                                    Spacer(modifier = Modifier.height(3.dp))
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                                    Spacer(modifier = Modifier.height(2.dp))

                                    // Multi-Language Audio Track row (shown ONLY when the video has > 1 available audio track)
                                    if (playerState.availableAudioTracks.size > 1) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = playerPillFill,
                                            border = BorderStroke(
                                                1.dp,
                                                Color(0xFF38BDF8).copy(alpha = 0.55f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    markControlInteraction()
                                                    activeInTreeMenu = InTreePlayerMenu.AUDIO_TRACK
                                                }
                                                .testTag("native_yt_audio_track_row")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Language,
                                                        contentDescription = "Audio Track",
                                                        tint = Color(0xFF38BDF8),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Audio Track",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 11.sp
                                                        ),
                                                        color = Color.White,
                                                        maxLines = 1
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = playerState.activeAudioTrackLabel.ifBlank { "Default" },
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 10.sp
                                                        ),
                                                        color = Color(0xFFCBD5E1),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.widthIn(max = 135.dp)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ChevronRight,
                                                        contentDescription = null,
                                                        tint = Color(0xFFCBD5E1),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    // Persisted High-Quality Audio (Max Bitrate) setting (default ON) inside in-tree dark frosted overlay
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
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "High-Quality Audio (Max Bitrate)",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (playerState.maxAudioQualityEnabled) {
                                                        playerPillActiveEmerald
                                                    } else {
                                                        playerPanelChipUnselected
                                                    },
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (playerState.maxAudioQualityEnabled) {
                                                            Color.White.copy(alpha = 0.45f)
                                                        } else {
                                                            Color.White.copy(alpha = 0.18f)
                                                        }
                                                    )
                                                ) {
                                                    Text(
                                                        text = if (playerState.maxAudioQualityEnabled) "ON" else "OFF",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp
                                                        ),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "Locks YouTube's highest available 48 kHz Opus audio (~160 kbps) even in background or low video quality.",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 9.5.sp,
                                                    lineHeight = 12.5.sp
                                                ),
                                                color = Color.White.copy(alpha = 0.80f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (playerState.audioFadeEnabled) {
                                            Color(0xFF0E2A22)
                                        } else {
                                            playerPanelChipUnselected
                                        },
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
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Smooth Audio Fade",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (playerState.audioFadeEnabled) {
                                                        playerPillActiveEmerald
                                                    } else {
                                                        playerPanelChipUnselected
                                                    },
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (playerState.audioFadeEnabled) {
                                                            Color.White.copy(alpha = 0.45f)
                                                        } else {
                                                            Color.White.copy(alpha = 0.18f)
                                                        }
                                                    )
                                                ) {
                                                    Text(
                                                        text = if (playerState.audioFadeEnabled) "ON" else "OFF",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.5.sp
                                                        ),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "Gently fade audio when pausing or switching videos",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 9.5.sp,
                                                    lineHeight = 12.5.sp
                                                ),
                                                color = Color.White.copy(alpha = 0.80f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "VidTube v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 9.5.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp)
                                            .testTag("native_yt_settings_version_footer")
                                    )
                                }
                            }

                            InTreePlayerMenu.SPEED -> {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    NativeYouTubePlayerEngine.playbackSpeeds.forEach { spd ->
                                        val selected = kotlin.math.abs(playerState.playbackSpeed - spd) < 0.05f
                                        val label = if (spd % 1f == 0f) "${spd.toInt()}x" else "${spd}x"
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selected) {
                                                playerPillActiveBlue
                                            } else {
                                                playerPanelChipUnselected
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    markControlInteraction()
                                                    activeInTreeMenu = InTreePlayerMenu.NONE
                                                    NativeYouTubePlayerEngine.cycleOrSelectPlaybackSpeed(spd)
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            InTreePlayerMenu.AUDIO_TRACK -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xCC11161F), RoundedCornerShape(10.dp))
                                        .padding(6.dp)
                                        .testTag("native_yt_audio_track_list")
                                ) {
                                    playerState.availableAudioTracks.forEach { track ->
                                        val isSelected = track.isActive
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSelected) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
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
                                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = track.name,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 11.sp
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
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            InTreePlayerMenu.NONE -> Unit
                        }
                    }
                }
            }
        }

        // 6. Opaque Bravo Loading / Error Curtain at zIndex(10f)
        //    Isolated in a leaf composable so 500ms progress polling never recomposes the root player,
        //    and hard-guarded to force-dismiss whenever `isVideoReadyForDisplay`, `isPlaying`, or
        //    `currentTimeSeconds > 0.3f` (`positionMs > 300L`).
        //    Skipped in Shorts mode where VidTubeShortsOverlay renders the 0ms-snap full-screen Coil thumbnail curtain.
        if (!isShortsMode) {
            BravoVideoLoadingCurtainOverlay(
                playerState = playerState,
                isCompactMiniMode = isCompactMiniMode,
                coolEcoMode = coolEcoMode,
                tabId = tabId,
                playerPillActiveEmerald = playerPillActiveEmerald,
                playerPanelChipUnselected = playerPanelChipUnselected,
                onSwitchToWebPlayer = onSwitchToWebPlayer
            )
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
                shape = RoundedCornerShape(16.dp),
                color = playerPillFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                shadowElevation = 8.dp,
                modifier = Modifier.testTag("native_yt_gesture_hud_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = hudIcon,
                        contentDescription = if (isBrightnessHud) "Brightness" else "Volume",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clampedFraction)
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${gestureHudPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(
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
                !isInPipMode &&
                !isShortsMode,
            enter = fadeIn(tween(110)) + scaleIn(tween(110), initialScale = 0.92f),
            exit = fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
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
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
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
            sliderFraction + 0.14f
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

                // Compact 32.dp Mute / Audio Pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isMuted) playerPillActiveBlue else playerPillFill,
                    border = BorderStroke(
                        1.dp,
                        if (isMuted) Color.White.copy(alpha = 0.45f) else playerPillBorder
                    ),
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onMarkControlInteraction()
                            NativeYouTubePlayerEngine.toggleMute()
                        }
                        .testTag("native_yt_mute_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = if (isMuted) "Unmute" else "Mute",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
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
