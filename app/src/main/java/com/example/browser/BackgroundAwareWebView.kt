package com.example.browser

import android.annotation.SuppressLint
import android.content.Context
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
 * - Enforces [View.LAYER_TYPE_HARDWARE] so Chromium's MediaCodec video surface switches cleanly
 *   between streams without frame tearing or GPU glitches.
 * - Tracks [isPlayerSessionActive] and [userExplicitlyPaused] for the dedicated Videos player WebView:
 *   while [isPlayerSessionActive] is true, [onPause] is blocked and [onWindowVisibilityChanged] keeps
 *   Chromium in [View.VISIBLE] state unless [userExplicitlyPaused] is true.
 * - Provides [ensureAwakeAndVisible] to synchronously restore [View.VISIBLE], [onResume], and
 *   [resumeTimers] across `ON_RESUME`, `onWindowFocusChanged(true)`, fullscreen transitions, and Play taps.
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
     * Immediately restores Chromium's window visibility to [View.VISIBLE], aggregated visibility to `true`,
     * window focus to `true`, calls [onResume], [resumeTimers], [invalidate], and [requestLayout]
     * so Chromium's `AwContents` never remains in a hidden or suspended state.
     */
    fun ensureAwakeAndVisible() {
        val wakeRunnable = Runnable {
            runCatching {
                super.onWindowVisibilityChanged(View.VISIBLE)
                super.onVisibilityAggregated(true)
                super.onWindowFocusChanged(true)
                super.onResume()
                resumeTimers()
                invalidate()
                requestLayout()
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            wakeRunnable.run()
        } else {
            post(wakeRunnable)
        }
    }

    override fun onPause() {
        if (isPlayerSessionActive) {
            // Never allow Chromium to enter the paused state while a Videos player session is active
            return
        }
        super.onPause()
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
                if (isPlayerSessionActive && !userExplicitlyPaused) {
                    super.onWindowVisibilityChanged(View.VISIBLE)
                    super.onVisibilityAggregated(true)
                    super.onWindowFocusChanged(true)
                } else if (!isMediaPlaying && (actualWindowVisibility != View.VISIBLE || isAppInBackground)) {
                    // Media stopped while backgrounded: immediately tell Chromium the window is GONE to save battery
                    super.onWindowVisibilityChanged(View.GONE)
                } else if (isMediaPlaying && backgroundPlaybackEnabled &&
                    (actualWindowVisibility != View.VISIBLE || isAppInBackground)
                ) {
                    // Media started/resumed while backgrounded: keep Chromium window visibility VISIBLE
                    super.onWindowVisibilityChanged(View.VISIBLE)
                    super.onVisibilityAggregated(true)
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
        isAppInBackground = backgrounded
        notifyJsBackgroundState(inBackground = backgrounded)
        if (backgrounded) {
            if ((isPlayerSessionActive && !userExplicitlyPaused) ||
                (isMediaPlaying && backgroundPlaybackEnabled)
            ) {
                super.onWindowVisibilityChanged(View.VISIBLE)
                super.onVisibilityAggregated(true)
                super.onWindowFocusChanged(true)
            }
        } else {
            if (isPlayerSessionActive || actualWindowVisibility == View.VISIBLE) {
                super.onWindowVisibilityChanged(View.VISIBLE)
                super.onVisibilityAggregated(true)
            }
        }
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        val effectiveVisible = if (isPlayerSessionActive && !userExplicitlyPaused) {
            true
        } else if (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled) {
            true
        } else {
            isVisible
        }
        super.onVisibilityAggregated(effectiveVisible)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        actualWindowVisibility = visibility
        val effectiveVisibility = if (isPlayerSessionActive && !userExplicitlyPaused) {
            View.VISIBLE
        } else if (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled) {
            View.VISIBLE
        } else {
            visibility
        }
        super.onWindowVisibilityChanged(effectiveVisibility)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        val effectiveFocus = if (isPlayerSessionActive && !userExplicitlyPaused) {
            true
        } else if (isAppInBackground && isMediaPlaying && backgroundPlaybackEnabled) {
            true
        } else {
            hasWindowFocus
        }
        super.onWindowFocusChanged(effectiveFocus)
    }

    private fun notifyJsBackgroundState(inBackground: Boolean) {
        val script =
            "try { window.__isAppInBackground = $inBackground; if (window.__aegisOnFocusLoss) window.__aegisOnFocusLoss($inBackground); } catch(_) {}"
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
