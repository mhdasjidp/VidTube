package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class SleepTimerMode {
    OFF,
    COUNTDOWN,
    END_OF_VIDEO
}

data class SleepTimerState(
    val isActive: Boolean = false,
    val remainingMillis: Long = 0L,
    val mode: SleepTimerMode = SleepTimerMode.OFF,
    val fadeOutAudio: Boolean = true,
    val finishCurrentVideo: Boolean = false,
    val waitingForVideoEnd: Boolean = false,
    val isFadingOut: Boolean = false,
    val customDurationMinutes: Int = 25
) {
    fun formatCompactLabel(): String {
        if (!isActive) return ""
        if (mode == SleepTimerMode.END_OF_VIDEO || waitingForVideoEnd) {
            return "End of video"
        }
        val totalSeconds = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}

/**
 * Application-level Sleep Timer engine backed by [SystemClock.elapsedRealtime] so countdowns
 * stay accurate even when the screen is off or VidTube is playing in background audio mode.
 *
 * - Supports standard presets (`10m`, `15m`, `20m`, `30m`, `45m`, `60m`, `End of video`) and
 *   custom durations (`5 min` .. `180 min`).
 * - Supports smooth 10-second audio fade-out (`1.0 -> 0.0`) before pausing, restoring volume to
 *   `1.0` once paused so the next manual play starts at full normal volume.
 * - Supports `Finish current video` (waits until video completion when timer hits `00:00`).
 * - Temporarily suppresses Autoplay Next whenever the sleep timer triggers a pause or End of Video.
 */
object SleepTimerManager {

    private const val PREFS_NAME = "vidtube_sleep_timer_prefs"
    private const val KEY_FADE_OUT_AUDIO = "sleep_timer_fade_out_audio"
    private const val KEY_FINISH_CURRENT_VIDEO = "sleep_timer_finish_current_video"
    private const val KEY_CUSTOM_DURATION_MINUTES = "sleep_timer_custom_duration_minutes"

    const val MIN_CUSTOM_MINUTES = 5
    const val MAX_CUSTOM_MINUTES = 180
    private const val FADE_WINDOW_MS = 10_000L

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val initialized = AtomicBoolean(false)

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private var timerJob: Job? = null
    private var endElapsedRealtimeMs: Long = 0L
    private var hasAppliedVolumeFade: Boolean = false

    @Volatile
    private var autoplaySuppressedBySleepTimer: Boolean = false

    // Playback hooks registered by NativeYouTubePlayerEngine (decoupled from Compose lifecycle)
    @Volatile
    var onApplyAudioVolume: ((Float) -> Unit)? = null

    @Volatile
    var onRestoreAudioVolume: (() -> Unit)? = null

    @Volatile
    var onPausePlaybackForSleepTimer: (() -> Unit)? = null

    @Volatile
    var onSleepTimerFeedback: ((String) -> Unit)? = null

    private val _state = MutableStateFlow(SleepTimerState())
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()

    fun initialize(context: Context) {
        val prefs = ensurePrefs(context)
        if (!initialized.compareAndSet(false, true)) return
        val fadeOut = prefs.getBoolean(KEY_FADE_OUT_AUDIO, true)
        val finishVideo = prefs.getBoolean(KEY_FINISH_CURRENT_VIDEO, false)
        val customMins = prefs.getInt(KEY_CUSTOM_DURATION_MINUTES, 25)
            .coerceIn(MIN_CUSTOM_MINUTES, MAX_CUSTOM_MINUTES)
        _state.value = _state.value.copy(
            fadeOutAudio = fadeOut,
            finishCurrentVideo = finishVideo,
            customDurationMinutes = customMins
        )
    }

    fun startCountdown(minutes: Int, context: Context? = null) {
        if (context != null) ensurePrefs(context)
        val safeMinutes = minutes.coerceIn(1, MAX_CUSTOM_MINUTES)
        val durationMs = safeMinutes * 60_000L
        autoplaySuppressedBySleepTimer = false
        restoreVolumeIfFaded()
        endElapsedRealtimeMs = SystemClock.elapsedRealtime() + durationMs
        val current = _state.value
        _state.value = current.copy(
            isActive = true,
            remainingMillis = durationMs,
            mode = SleepTimerMode.COUNTDOWN,
            waitingForVideoEnd = false,
            isFadingOut = false
        )
        startTickerLoop()
        onSleepTimerFeedback?.invoke("Sleep timer set for $safeMinutes min")
    }

    fun startEndOfVideo(context: Context? = null) {
        if (context != null) ensurePrefs(context)
        autoplaySuppressedBySleepTimer = false
        cancelTickerJob()
        restoreVolumeIfFaded()
        endElapsedRealtimeMs = 0L
        val current = _state.value
        _state.value = current.copy(
            isActive = true,
            remainingMillis = 0L,
            mode = SleepTimerMode.END_OF_VIDEO,
            waitingForVideoEnd = true,
            isFadingOut = false
        )
        onSleepTimerFeedback?.invoke("Sleep timer: End of video")
    }

    fun extendByMinutes(extraMinutes: Int) {
        if (extraMinutes <= 0) return
        val addMs = extraMinutes * 60_000L
        val current = _state.value
        if (!current.isActive) {
            startCountdown(extraMinutes)
            return
        }
        autoplaySuppressedBySleepTimer = false
        restoreVolumeIfFaded()
        val now = SystemClock.elapsedRealtime()
        endElapsedRealtimeMs = if (current.mode == SleepTimerMode.COUNTDOWN && !current.waitingForVideoEnd && endElapsedRealtimeMs > now) {
            endElapsedRealtimeMs + addMs
        } else {
            now + addMs
        }
        val nextRemaining = (endElapsedRealtimeMs - now).coerceAtLeast(0L)
        _state.value = current.copy(
            isActive = true,
            remainingMillis = nextRemaining,
            mode = SleepTimerMode.COUNTDOWN,
            waitingForVideoEnd = false,
            isFadingOut = false
        )
        startTickerLoop()
        onSleepTimerFeedback?.invoke("Sleep timer +$extraMinutes min")
    }

    fun cancel(showFeedback: Boolean = false) {
        val wasActive = _state.value.isActive
        cancelTickerJob()
        endElapsedRealtimeMs = 0L
        autoplaySuppressedBySleepTimer = false
        restoreVolumeIfFaded()
        val current = _state.value
        _state.value = current.copy(
            isActive = false,
            remainingMillis = 0L,
            mode = SleepTimerMode.OFF,
            waitingForVideoEnd = false,
            isFadingOut = false
        )
        if (showFeedback && wasActive) {
            onSleepTimerFeedback?.invoke("Sleep timer turned off")
        }
    }

    fun setFadeOutAudio(enabled: Boolean, context: Context? = null) {
        val prefs = context?.let { ensurePrefs(it) } ?: appPrefs
        if (!enabled) {
            restoreVolumeIfFaded()
        }
        _state.value = _state.value.copy(
            fadeOutAudio = enabled,
            isFadingOut = if (!enabled) false else _state.value.isFadingOut
        )
        prefs?.edit()?.putBoolean(KEY_FADE_OUT_AUDIO, enabled)?.apply()
    }

    fun setFinishCurrentVideo(enabled: Boolean, context: Context? = null) {
        val prefs = context?.let { ensurePrefs(it) } ?: appPrefs
        if (enabled) {
            // Do not keep an active pre-cutoff fade if user just enabled Finish Current Video
            restoreVolumeIfFaded()
        }
        _state.value = _state.value.copy(
            finishCurrentVideo = enabled,
            isFadingOut = if (enabled) false else _state.value.isFadingOut
        )
        prefs?.edit()?.putBoolean(KEY_FINISH_CURRENT_VIDEO, enabled)?.apply()
    }

    fun setCustomDurationMinutes(minutes: Int, context: Context? = null) {
        val clamped = minutes.coerceIn(MIN_CUSTOM_MINUTES, MAX_CUSTOM_MINUTES)
        val prefs = context?.let { ensurePrefs(it) } ?: appPrefs
        _state.value = _state.value.copy(customDurationMinutes = clamped)
        prefs?.edit()?.putInt(KEY_CUSTOM_DURATION_MINUTES, clamped)?.apply()
    }

    /**
     * Called when the user manually plays/resumes or opens a new video so temporary Autoplay Next
     * suppression from a prior sleep-timer pause is cleanly lifted.
     */
    fun onUserManualPlaybackResumed() {
        autoplaySuppressedBySleepTimer = false
        if (hasAppliedVolumeFade && !_state.value.isFadingOut) {
            restoreVolumeIfFaded()
        }
    }

    fun isAutoplaySuppressed(): Boolean = autoplaySuppressedBySleepTimer

    /**
     * Invoked by [NativeYouTubePlayerEngine] right when the current video reaches state `0` (ENDED).
     * Returns `true` if the Sleep Timer handled the video end and Autoplay Next MUST be suppressed.
     */
    fun onVideoEndedReached(): Boolean {
        val current = _state.value
        val shouldStopAtEnd = current.isActive &&
            (current.mode == SleepTimerMode.END_OF_VIDEO || current.waitingForVideoEnd)
        if (!shouldStopAtEnd) {
            return autoplaySuppressedBySleepTimer
        }

        cancelTickerJob()
        endElapsedRealtimeMs = 0L
        autoplaySuppressedBySleepTimer = true
        restoreVolumeIfFaded()
        _state.value = current.copy(
            isActive = false,
            remainingMillis = 0L,
            mode = SleepTimerMode.OFF,
            waitingForVideoEnd = false,
            isFadingOut = false
        )
        onSleepTimerFeedback?.invoke("Sleep timer paused playback")
        return true
    }

    private fun startTickerLoop() {
        cancelTickerJob()
        timerJob = engineScope.launch {
            while (isActive) {
                val current = _state.value
                if (!current.isActive || current.mode != SleepTimerMode.COUNTDOWN || current.waitingForVideoEnd) {
                    break
                }
                val now = SystemClock.elapsedRealtime()
                val remaining = (endElapsedRealtimeMs - now).coerceAtLeast(0L)

                if (remaining <= 0L) {
                    handleCountdownExpired()
                    break
                }

                val shouldFade = current.fadeOutAudio && !current.finishCurrentVideo && remaining <= FADE_WINDOW_MS
                if (shouldFade) {
                    val linear = (remaining.toFloat() / FADE_WINDOW_MS.toFloat()).coerceIn(0f, 1f)
                    // Gentle perceptual curve for smooth fade-out from 1.0 -> 0.0 over final 10s
                    val smoothGain = (linear * linear * (3f - 2f * linear)).coerceIn(0f, 1f)
                    hasAppliedVolumeFade = true
                    onApplyAudioVolume?.invoke(smoothGain)
                } else if (hasAppliedVolumeFade) {
                    restoreVolumeIfFaded()
                }

                _state.value = current.copy(
                    remainingMillis = remaining,
                    isFadingOut = shouldFade
                )

                val nextDelayMs = if (shouldFade || remaining <= FADE_WINDOW_MS + 1_000L) {
                    200L
                } else {
                    1_000L
                }
                delay(nextDelayMs)
            }
        }
    }

    private fun handleCountdownExpired() {
        val current = _state.value
        cancelTickerJob()
        endElapsedRealtimeMs = 0L

        if (current.finishCurrentVideo) {
            // Wait cleanly until the current video ends, then pause & suppress autoplay
            restoreVolumeIfFaded()
            _state.value = current.copy(
                isActive = true,
                remainingMillis = 0L,
                waitingForVideoEnd = true,
                isFadingOut = false
            )
            onSleepTimerFeedback?.invoke("Will pause at end of video")
            return
        }

        autoplaySuppressedBySleepTimer = true
        if (current.fadeOutAudio) {
            hasAppliedVolumeFade = true
            onApplyAudioVolume?.invoke(0f)
        }
        _state.value = current.copy(
            isActive = false,
            remainingMillis = 0L,
            mode = SleepTimerMode.OFF,
            waitingForVideoEnd = false,
            isFadingOut = false
        )
        onPausePlaybackForSleepTimer?.invoke()
        hasAppliedVolumeFade = false
        onSleepTimerFeedback?.invoke("Sleep timer paused playback")
    }

    private fun restoreVolumeIfFaded() {
        if (hasAppliedVolumeFade) {
            hasAppliedVolumeFade = false
            onRestoreAudioVolume?.invoke()
        }
    }

    private fun cancelTickerJob() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        val existing = appPrefs
        if (existing != null) return existing
        val created = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = created
        return created
    }
}
