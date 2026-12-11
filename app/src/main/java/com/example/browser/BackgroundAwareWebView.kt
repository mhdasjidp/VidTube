package com.example.browser

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebView

/**
 * Custom [WebView] subclass that prevents Chromium from suspending HTML5 video and audio decoding
 * when the user switches apps, presses Home, turns off the screen, pulls down the notification shade,
 * or transitions between portrait and fullscreen.
 *
 * - Pins Chromium renderer priority to [WebView.RENDERER_PRIORITY_IMPORTANT] with `waivedWhenNotVisible = false`
 *   on API 26+ so Android never demotes the audio decoding renderer process when VidTube moves behind another app.
 * - Enforces a stable [View.LAYER_TYPE_HARDWARE] without switching layer types at runtime.
 * - Tracks [isPlayerSessionActive] and [userExplicitlyPaused] for the dedicated Videos player WebView:
 *   while [isPlayerSessionActive] is true, [onPause] is blocked and [onWindowVisibilityChanged] keeps
 *   Chromium in [View.VISIBLE] state unless [userExplicitlyPaused] is true.
 * - Provides idempotent [ensureAwakeAndVisible] that only calls [onResume] when previously paused,
 *   avoiding redundant Chromium renderer/audio buffer resets during app switches.
 */
@SuppressLint("ViewConstructor")
class BackgroundAwareWebView(
    context: Context
) : WebView(context) {

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var isMediaPlaying: Boolean = false
        private set

    @Volatile
    var backgroundPlaybackEnabled: Boolean = true

    @Volatile
    var isPlayerSessionActive: Boolean = false

    @Volatile
    var userExplicitlyPaused: Boolean = false

    @Volatile
    private var actualWindowVisibility: Int = View.VISIBLE

    @Volatile
    var isAppInBackground: Boolean = false
        private set

    @Volatile
    private var isWebViewPaused: Boolean = false

    @Volatile
    private var isSpoofedVisibleAndFocused: Boolean = true

    @Volatile
    private var latestMediaTitle: String = ""

    private var mediaStateListener: ((playing: Boolean, title: String) -> Unit)? = null

    private val pendingPauseRunnable = Runnable {
        updateMediaPlayingState(false)
        mediaStateListener?.invoke(false, latestMediaTitle)
    }

    val androidMediaBridge = AndroidMediaBridge()

    init {
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        settings.mediaPlaybackRequiresUserGesture = false
        pinImportantRendererPriority()
    }

    fun pinImportantRendererPriority() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                setRendererPriorityPolicy(RENDERER_PRIORITY_IMPORTANT, false)
            }
        }
    }

    inner class AndroidMediaBridge {
        @JavascriptInterface
        fun onMediaStateChanged(playing: Boolean, title: String?) {
            val safeTitle = title?.trim().orEmpty()
            if (safeTitle.isNotEmpty()) {
                latestMediaTitle = safeTitle
            }
            if (playing) {
                // Cancel any pending 800ms stop so video-to-video switches never drop audio focus or service state
                mainHandler.removeCallbacks(pendingPauseRunnable)
                updateMediaPlayingState(true)
                mediaStateListener?.invoke(true, safeTitle)
            } else {
                // Debounce playing=false by 800ms before resetting isMediaPlaying or stopping MediaPlaybackService
                mainHandler.removeCallbacks(pendingPauseRunnable)
                mainHandler.postDelayed(pendingPauseRunnable, MEDIA_STOP_DEBOUNCE_MS)
            }
        }
    }

    @SuppressLint("JavascriptInterface")
    fun attachMediaBridge(onStateChanged: (playing: Boolean, title: String) -> Unit) {
        mediaStateListener = onStateChanged
        addJavascriptInterface(androidMediaBridge, "AndroidMediaBridge")
        addJavascriptInterface(androidMediaBridge, "AegisMediaBridge")
    }

    fun cancelPendingMediaCallbacks() {
        mainHandler.removeCallbacks(pendingPauseRunnable)
    }

    /**
     * Idempotently ensures Chromium's window visibility is [View.VISIBLE], aggregated visibility is `true`,
     * and renderer priority is pinned to [WebView.RENDERER_PRIORITY_IMPORTANT] (`waivedWhenNotVisible = false`).
     *
     * CRITICAL: Only calls [super.onResume] and [resumeTimers] if [isWebViewPaused] was actually `true`,
     * and only triggers [invalidate]/[requestLayout] when [forceLayoutRefresh] is `true`, preventing
     * redundant Chromium surface/audio buffer resets during app switches.
     */
    fun ensureAwakeAndVisible(forceLayoutRefresh: Boolean = false) {
        val wakeRunnable = Runnable {
            runCatching {
                pinImportantRendererPriority()
                if (!isSpoofedVisibleAndFocused || forceLayoutRefresh) {
                    isSpoofedVisibleAndFocused = true
                    super.onWindowVisibilityChanged(View.VISIBLE)
                    super.onVisibilityAggregated(true)
                    super.onWindowFocusChanged(true)
                }
                if (isWebViewPaused) {
                    isWebViewPaused = false
                    super.onResume()
                    resumeTimers()
                }
                if (forceLayoutRefresh) {
                    invalidate()
                    requestLayout()
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            wakeRunnable.run()
        } else {
            post(wakeRunnable)
        }
    }

    override fun onPause() {
        if (isPlayerSessionActive || (isMediaPlaying && backgroundPlaybackEnabled)) {
            // Never allow Chromium to enter the paused state while a Videos player session or background audio is active
            pinImportantRendererPriority()
            return
        }
        isWebViewPaused = true
        isSpoofedVisibleAndFocused = false
        super.onPause()
    }

    override fun onResume() {
        pinImportantRendererPriority()
        if (isWebViewPaused) {
            isWebViewPaused = false
            super.onResume()
        }
    }

    fun updateMediaPlayingState(playing: Boolean) {
        if (!playing) {
            mainHandler.removeCallbacks(pendingPauseRunnable)
        }
        val previous = isMediaPlaying
        isMediaPlaying = playing
        if (previous == playing) return

        val applyVisibilityUpdate = Runnable {
            runCatching {
                pinImportantRendererPriority()
                if (isPlayerSessionActive && !userExplicitlyPaused) {
                    if (!isSpoofedVisibleAndFocused) {
                        isSpoofedVisibleAndFocused = true
                        super.onWindowVisibilityChanged(View.VISIBLE)
                        super.onVisibilityAggregated(true)
                        super.onWindowFocusChanged(true)
                    }
                } else if (!isMediaPlaying && (actualWindowVisibility != View.VISIBLE || isAppInBackground)) {
                    // Media stopped while backgrounded: immediately tell Chromium the window is GONE to save battery
                    isSpoofedVisibleAndFocused = false
                    super.onWindowVisibilityChanged(View.GONE)
                } else if (isMediaPlaying && backgroundPlaybackEnabled &&
                    (actualWindowVisibility != View.VISIBLE || isAppInBackground)
                ) {
                    // Media started/resumed while backgrounded: keep Chromium window visibility VISIBLE
                    if (!isSpoofedVisibleAndFocused) {
                        isSpoofedVisibleAndFocused = true
                        super.onWindowVisibilityChanged(View.VISIBLE)
                        super.onVisibilityAggregated(true)
                    }
                }
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            applyVisibilityUpdate.run()
        } else {
            post(applyVisibilityUpdate)
        }
    }

    fun notifyAppBackgrounded(backgrounded: Boolean) {
        val changed = isAppInBackground != backgrounded
        isAppInBackground = backgrounded
        pinImportantRendererPriority()
        if (changed) {
            notifyJsBackgroundState(inBackground = backgrounded)
        }
        if (backgrounded) {
            if ((isPlayerSessionActive && !userExplicitlyPaused) ||
                (isMediaPlaying && backgroundPlaybackEnabled)
            ) {
                if (!isSpoofedVisibleAndFocused) {
                    isSpoofedVisibleAndFocused = true
                    super.onWindowVisibilityChanged(View.VISIBLE)
                    super.onVisibilityAggregated(true)
                    super.onWindowFocusChanged(true)
                }
            }
        } else {
            if (isPlayerSessionActive || actualWindowVisibility == View.VISIBLE) {
                if (!isSpoofedVisibleAndFocused) {
                    isSpoofedVisibleAndFocused = true
                    super.onWindowVisibilityChanged(View.VISIBLE)
                    super.onVisibilityAggregated(true)
                }
            }
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        val keepVisible = (isPlayerSessionActive && !userExplicitlyPaused) ||
            (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled)
        if (keepVisible) {
            val wasSpoofedVisible = isSpoofedVisibleAndFocused
            isSpoofedVisibleAndFocused = true
            if (!wasSpoofedVisible || isVisible) {
                super.onVisibilityAggregated(true)
            }
        } else {
            isSpoofedVisibleAndFocused = isVisible
            super.onVisibilityAggregated(isVisible)
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        val previousActual = actualWindowVisibility
        actualWindowVisibility = visibility
        val keepVisible = (isPlayerSessionActive && !userExplicitlyPaused) ||
            (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled)
        if (keepVisible) {
            val wasSpoofedVisible = isSpoofedVisibleAndFocused
            isSpoofedVisibleAndFocused = true
            if (!wasSpoofedVisible || (visibility == View.VISIBLE && previousActual != View.VISIBLE)) {
                super.onWindowVisibilityChanged(View.VISIBLE)
            }
        } else {
            isSpoofedVisibleAndFocused = (visibility == View.VISIBLE)
            super.onWindowVisibilityChanged(visibility)
        }
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        val keepFocused = (isPlayerSessionActive && !userExplicitlyPaused) ||
            (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled)
        if (keepFocused) {
            val wasSpoofedFocused = isSpoofedVisibleAndFocused
            isSpoofedVisibleAndFocused = true
            if (!wasSpoofedFocused) {
                super.onWindowFocusChanged(true)
            }
        } else {
            super.onWindowFocusChanged(hasWindowFocus)
        }
    }

    private fun notifyJsBackgroundState(inBackground: Boolean) {
        val script =
            "try { window.__isAppInBackground = $inBackground; window.__bravoAppInBackground = $inBackground; if (window.__aegisOnFocusLoss) window.__aegisOnFocusLoss($inBackground); } catch(_) {}"
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runCatching { evaluateJavascript(script, null) }
        } else {
            post { runCatching { evaluateJavascript(script, null) } }
        }
    }

    companion object {
        private const val MEDIA_STOP_DEBOUNCE_MS = 800L
    }
}
