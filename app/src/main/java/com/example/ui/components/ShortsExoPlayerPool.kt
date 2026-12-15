package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.dash.DashMediaSource
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.example.browser.ResolvedShortStream
import com.example.browser.ShortPlayableCandidate
import com.example.browser.ShortStreamKind
import com.example.browser.ShortsStreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ShortsPoolSlot {
    SLOT_A,
    SLOT_B
}

@Immutable
data class ShortsPoolUiState(
    val activeVideoId: String = "",
    val activeSlot: ShortsPoolSlot = ShortsPoolSlot.SLOT_A,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isFirstFrameReady: Boolean = false,
    val hasError: Boolean = false,
    val errorMessage: String? = null
)

@Immutable
data class ShortsProgressState(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

/**
 * 2-Instance Native Media3 `ExoPlayer` Pool strictly scoped to the VidTube Shorts viewer.
 *
 * - Maintains exactly two `ExoPlayer` instances (`slotAPlayer` and `slotBPlayer`) sharing a
 *   fast-startup `DefaultLoadControl` (`bufferForPlaybackMs = 500`, `bufferForPlaybackAfterRebufferMs = 1000`).
 * - While `activePlayer` plays Short `N` (`volume = 1f`, `playWhenReady = true`, `REPEAT_MODE_ONE`),
 *   `nextPlayer` pre-prepares Short `N + 1` (`volume = 0f`, `playWhenReady = false`, `prepare()`)
 *   onto its own live `TextureView` surface so it reaches `Player.STATE_READY` and pre-decodes
 *   its first frame in the background.
 * - Swiping to `N + 1` swaps `nextPlayer` -> `activePlayer` in 0ms, stops/resets the old slot,
 *   and immediately pre-prepares `N + 2` in the background slot.
 * - Enforces strict audio mutual exclusion so only the visible foreground player is ever unmuted,
 *   and immediately calls `release()` on BOTH players upon exiting Shorts.
 * - Completely isolated from `BravoNativeYouTubePlayer` / `BackgroundAwareWebView`.
 */
@OptIn(UnstableApi::class)
class ShortsExoPlayerPool(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val sharedLoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            /* minBufferMs = */ 2_500,
            /* maxBufferMs = */ 12_000,
            /* bufferForPlaybackMs = */ 500,
            /* bufferForPlaybackAfterRebufferMs = */ 1_000
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    val slotAPlayer: ExoPlayer = buildConfiguredPlayer()
    val slotBPlayer: ExoPlayer = buildConfiguredPlayer()

    private data class SlotMeta(
        var videoId: String = "",
        var resolvedStream: ResolvedShortStream? = null,
        var candidateIndex: Int = 0,
        var didForceRefresh: Boolean = false,
        var isReady: Boolean = false,
        var hasRenderedFirstFrame: Boolean = false,
        var loadJob: Job? = null
    )

    private val slotAMeta = SlotMeta()
    private val slotBMeta = SlotMeta()

    private var activeSlot: ShortsPoolSlot = ShortsPoolSlot.SLOT_A
    private var isReleased: Boolean = false
    private var isTemp2xActive: Boolean = false
    private var userExplicitlyPausedActive: Boolean = false

    private val _uiState = MutableStateFlow(ShortsPoolUiState())
    val uiState: StateFlow<ShortsPoolUiState> = _uiState.asStateFlow()

    private val _progressState = MutableStateFlow(ShortsProgressState())
    val progressState: StateFlow<ShortsProgressState> = _progressState.asStateFlow()

    private val slotAListener = createSlotListener(ShortsPoolSlot.SLOT_A)
    private val slotBListener = createSlotListener(ShortsPoolSlot.SLOT_B)

    private val progressPollRunnable = object : Runnable {
        override fun run() {
            if (isReleased) return
            val player = playerFor(activeSlot)
            val meta = metaFor(activeSlot)
            if (meta.videoId.isNotBlank()) {
                val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
                val pos = player.currentPosition.coerceAtLeast(0L)
                _progressState.value = ShortsProgressState(
                    positionMs = if (dur > 0L) pos.coerceIn(0L, dur) else pos,
                    durationMs = dur
                )
            }
            mainHandler.postDelayed(this, 180L)
        }
    }

    init {
        slotAPlayer.addListener(slotAListener)
        slotBPlayer.addListener(slotBListener)
        enforceStrictSingleSlotAudio()
        mainHandler.post(progressPollRunnable)
    }

    private fun buildConfiguredPlayer(): ExoPlayer {
        return ExoPlayer.Builder(appContext)
            .setLoadControl(sharedLoadControl)
            .build()
            .apply {
                setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
                repeatMode = Player.REPEAT_MODE_ONE
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                volume = 0f
                playWhenReady = false
            }
    }

    private fun playerFor(slot: ShortsPoolSlot): ExoPlayer =
        if (slot == ShortsPoolSlot.SLOT_A) slotAPlayer else slotBPlayer

    private fun metaFor(slot: ShortsPoolSlot): SlotMeta =
        if (slot == ShortsPoolSlot.SLOT_A) slotAMeta else slotBMeta

    private fun otherSlot(slot: ShortsPoolSlot): ShortsPoolSlot =
        if (slot == ShortsPoolSlot.SLOT_A) ShortsPoolSlot.SLOT_B else ShortsPoolSlot.SLOT_A

    /**
     * Enforces strict audio mutual exclusion: only the active foreground slot may be unmuted.
     * The inactive preload slot is ALWAYS muted (`volume = 0f`) and paused (`playWhenReady = false`).
     */
    private fun enforceStrictSingleSlotAudio() {
        if (isReleased) return
        val active = playerFor(activeSlot)
        val inactive = playerFor(otherSlot(activeSlot))
        inactive.volume = 0f
        if (inactive.playWhenReady) {
            inactive.playWhenReady = false
        }
        active.volume = 1f
    }

    /**
     * Activates [videoId] in the foreground and pre-prepares [nextVideoId] (`N + 1`) in `nextPlayer`.
     * If `nextPlayer` already prepared [videoId], performs a true 0ms ping-pong swap.
     */
    fun activateShort(
        videoId: String,
        nextVideoId: String?,
        forceReload: Boolean = false
    ) {
        if (isReleased) return
        val targetId = videoId.trim()
        if (targetId.isBlank()) return
        val nextId = nextVideoId?.trim()?.takeIf { it.isNotBlank() && it != targetId }

        restoreNormalSpeed()
        userExplicitlyPausedActive = false

        val currentActiveSlot = activeSlot
        val currentInactiveSlot = otherSlot(currentActiveSlot)
        val activeMeta = metaFor(currentActiveSlot)
        val inactiveMeta = metaFor(currentInactiveSlot)

        // Case 1: Active slot ALREADY holds this exact Short cleanly
        if (!forceReload && activeMeta.videoId == targetId && !_uiState.value.hasError) {
            val activePlayer = playerFor(currentActiveSlot)
            activePlayer.repeatMode = Player.REPEAT_MODE_ONE
            activePlayer.playbackParameters = PlaybackParameters(1.0f)
            activePlayer.volume = 1f
            activePlayer.playWhenReady = true
            enforceStrictSingleSlotAudio()
            val frameReady = activeMeta.hasRenderedFirstFrame || activePlayer.playbackState == Player.STATE_READY
            _uiState.value = ShortsPoolUiState(
                activeVideoId = targetId,
                activeSlot = currentActiveSlot,
                isPlaying = true,
                isBuffering = !frameReady,
                isFirstFrameReady = frameReady,
                hasError = false
            )
            preloadInInactiveSlot(nextId)
            return
        }

        // Case 2: Inactive slot (`nextPlayer`) ALREADY pre-prepared (or is preparing) targetId -> 0ms Swap!
        if (!forceReload && inactiveMeta.videoId == targetId) {
            val outgoingPlayer = playerFor(currentActiveSlot)
            val incomingPlayer = playerFor(currentInactiveSlot)

            // Immediately silence, stop, and reset the outgoing player (strict audio exclusion)
            resetSlot(currentActiveSlot)

            // Promote incoming slot to active foreground slot
            activeSlot = currentInactiveSlot
            incomingPlayer.repeatMode = Player.REPEAT_MODE_ONE
            incomingPlayer.playbackParameters = PlaybackParameters(1.0f)
            incomingPlayer.volume = 1f
            incomingPlayer.playWhenReady = true
            enforceStrictSingleSlotAudio()

            val frameReadyNow = inactiveMeta.hasRenderedFirstFrame ||
                incomingPlayer.playbackState == Player.STATE_READY
            _progressState.value = ShortsProgressState()
            _uiState.value = ShortsPoolUiState(
                activeVideoId = targetId,
                activeSlot = currentInactiveSlot,
                isPlaying = true,
                isBuffering = !frameReadyNow,
                isFirstFrameReady = frameReadyNow,
                hasError = false
            )

            // Immediately pre-prepare N + 2 in the recycled outgoing slot
            preloadInInactiveSlot(nextId)
            return
        }

        // Case 3: Cache miss (first Short, rapid multi-skip, or backward swipe N - 1)
        // Silence & stop inactive slot first so zero lingering audio can ever bleed through
        resetSlot(currentInactiveSlot)
        resetSlot(currentActiveSlot)

        _progressState.value = ShortsProgressState()
        _uiState.value = ShortsPoolUiState(
            activeVideoId = targetId,
            activeSlot = currentActiveSlot,
            isPlaying = false,
            isBuffering = true,
            isFirstFrameReady = false,
            hasError = false
        )

        loadIntoSlot(
            slot = currentActiveSlot,
            videoId = targetId,
            isForeground = true,
            forceRefreshStream = forceReload
        )

        // Immediately pre-prepare N + 1 in the inactive slot
        preloadInInactiveSlot(nextId)
    }

    /**
     * Triggers silent background pre-preparation of [nextVideoId] (`N + 1`) in the inactive slot
     * (`volume = 0f`, `playWhenReady = false`, `prepare()`) when the Shorts feed updates/paginates.
     */
    fun preloadNextShort(nextVideoId: String?) {
        if (isReleased) return
        val nextId = nextVideoId?.trim()?.takeIf { it.isNotBlank() } ?: return
        if (nextId == metaFor(activeSlot).videoId) return
        preloadInInactiveSlot(nextId)
    }

    private fun preloadInInactiveSlot(nextVideoId: String?) {
        if (isReleased) return
        val inactiveSlot = otherSlot(activeSlot)
        val inactiveMeta = metaFor(inactiveSlot)
        if (nextVideoId.isNullOrBlank()) {
            resetSlot(inactiveSlot)
            return
        }
        if (inactiveMeta.videoId == nextVideoId && (inactiveMeta.isReady || inactiveMeta.loadJob?.isActive == true)) {
            enforceStrictSingleSlotAudio()
            return
        }
        resetSlot(inactiveSlot)
        loadIntoSlot(
            slot = inactiveSlot,
            videoId = nextVideoId,
            isForeground = false,
            forceRefreshStream = false
        )
    }

    private fun resetSlot(slot: ShortsPoolSlot) {
        val meta = metaFor(slot)
        meta.loadJob?.cancel()
        meta.loadJob = null
        meta.videoId = ""
        meta.resolvedStream = null
        meta.candidateIndex = 0
        meta.didForceRefresh = false
        meta.isReady = false
        meta.hasRenderedFirstFrame = false

        val player = playerFor(slot)
        player.volume = 0f
        player.playWhenReady = false
        player.stop()
        player.clearMediaItems()
    }

    private fun loadIntoSlot(
        slot: ShortsPoolSlot,
        videoId: String,
        isForeground: Boolean,
        forceRefreshStream: Boolean
    ) {
        if (isReleased) return
        val meta = metaFor(slot)
        meta.loadJob?.cancel()
        meta.videoId = videoId
        meta.resolvedStream = null
        meta.candidateIndex = 0
        meta.didForceRefresh = forceRefreshStream
        meta.isReady = false
        meta.hasRenderedFirstFrame = false

        val cached = if (!forceRefreshStream) ShortsStreamResolver.getCached(videoId) else null
        if (cached != null && cached.candidates.isNotEmpty()) {
            meta.resolvedStream = cached
            prepareCandidateInSlot(slot, videoId, cached, candidateIndex = 0)
            return
        }

        meta.loadJob = scope.launch {
            val resolved = ShortsStreamResolver.resolve(videoId, forceRefresh = forceRefreshStream)
            mainHandler.post {
                if (isReleased) return@post
                if (meta.videoId != videoId) return@post
                if (resolved == null || resolved.candidates.isEmpty()) {
                    if (slot == activeSlot) {
                        _uiState.value = _uiState.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                            isFirstFrameReady = false,
                            hasError = true,
                            errorMessage = "Couldn't resolve playable stream for this Short."
                        )
                    } else {
                        resetSlot(slot)
                    }
                    return@post
                }
                meta.resolvedStream = resolved
                meta.candidateIndex = 0
                prepareCandidateInSlot(slot, videoId, resolved, candidateIndex = 0)
            }
        }
    }

    private fun prepareCandidateInSlot(
        slot: ShortsPoolSlot,
        videoId: String,
        resolved: ResolvedShortStream,
        candidateIndex: Int
    ) {
        if (isReleased) return
        val meta = metaFor(slot)
        if (meta.videoId != videoId) return
        val candidate = resolved.candidates.getOrNull(candidateIndex) ?: return
        val player = playerFor(slot)
        val isNowForeground = (slot == activeSlot)

        val mediaSource = buildMediaSource(candidate)
        player.stop()
        player.clearMediaItems()
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.playbackParameters = PlaybackParameters(if (isNowForeground && isTemp2xActive) 2.0f else 1.0f)
        player.volume = if (isNowForeground) 1f else 0f
        player.playWhenReady = isNowForeground && !userExplicitlyPausedActive
        player.setMediaSource(mediaSource)
        player.prepare()
        enforceStrictSingleSlotAudio()
    }

    private fun buildMediaSource(candidate: ShortPlayableCandidate): MediaSource {
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(candidate.userAgent)
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(10_000)
            .setAllowCrossProtocolRedirects(true)
            .apply {
                if (candidate.requestHeaders.isNotEmpty()) {
                    setDefaultRequestProperties(candidate.requestHeaders)
                }
            }

        return when (candidate.kind) {
            ShortStreamKind.HLS -> {
                HlsMediaSource.Factory(dataSourceFactory)
                    .setAllowChunklessPreparation(true)
                    .createMediaSource(MediaItem.fromUri(Uri.parse(candidate.videoUrl)))
            }
            ShortStreamKind.DASH -> {
                DashMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(Uri.parse(candidate.videoUrl)))
            }
            ShortStreamKind.MERGED_ADAPTIVE -> {
                val videoSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(Uri.parse(candidate.videoUrl)))
                val audioUrl = candidate.audioUrl
                if (!audioUrl.isNullOrBlank()) {
                    val audioSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(Uri.parse(audioUrl)))
                    MergingMediaSource(videoSource, audioSource)
                } else {
                    videoSource
                }
            }
            ShortStreamKind.PROGRESSIVE_MP4 -> {
                ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(Uri.parse(candidate.videoUrl)))
            }
        }
    }

    private fun createSlotListener(slot: ShortsPoolSlot): Player.Listener {
        return object : Player.Listener {
            override fun onRenderedFirstFrame() {
                if (isReleased) return
                val meta = metaFor(slot)
                if (meta.videoId.isBlank()) return
                meta.hasRenderedFirstFrame = true
                meta.isReady = true
                if (slot == activeSlot) {
                    val player = playerFor(slot)
                    _uiState.value = _uiState.value.copy(
                        activeVideoId = meta.videoId,
                        activeSlot = slot,
                        isPlaying = player.playWhenReady && !userExplicitlyPausedActive,
                        isBuffering = false,
                        isFirstFrameReady = true,
                        hasError = false,
                        errorMessage = null
                    )
                } else {
                    // Background slot pre-decoded frame 0 -> keep strictly muted & paused until swapped!
                    enforceStrictSingleSlotAudio()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (isReleased) return
                val meta = metaFor(slot)
                if (meta.videoId.isBlank()) return
                if (playbackState == Player.STATE_READY) {
                    meta.isReady = true
                }
                if (slot != activeSlot) {
                    enforceStrictSingleSlotAudio()
                    return
                }
                val player = playerFor(slot)
                val readyFrame = meta.hasRenderedFirstFrame || playbackState == Player.STATE_READY
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        _uiState.value = _uiState.value.copy(
                            isBuffering = true,
                            isPlaying = player.playWhenReady && !userExplicitlyPausedActive
                        )
                    }
                    Player.STATE_READY -> {
                        _uiState.value = _uiState.value.copy(
                            activeVideoId = meta.videoId,
                            activeSlot = slot,
                            isBuffering = false,
                            isPlaying = player.playWhenReady && !userExplicitlyPausedActive,
                            isFirstFrameReady = readyFrame,
                            hasError = false,
                            errorMessage = null
                        )
                    }
                    Player.STATE_ENDED -> {
                        // REPEAT_MODE_ONE handles native seamless looping; safety seek-to-0 fallback
                        if (!userExplicitlyPausedActive) {
                            player.seekTo(0L)
                            player.playWhenReady = true
                        }
                    }
                    else -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isReleased || slot != activeSlot) {
                    enforceStrictSingleSlotAudio()
                    return
                }
                val current = _uiState.value
                if (current.activeVideoId == metaFor(slot).videoId) {
                    _uiState.value = current.copy(
                        isPlaying = isPlaying || (playerFor(slot).playWhenReady && !userExplicitlyPausedActive && !current.hasError)
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isReleased) return
                val meta = metaFor(slot)
                val failedVid = meta.videoId
                if (failedVid.isBlank()) return
                val resolved = meta.resolvedStream
                val nextCandidateIdx = meta.candidateIndex + 1

                // 1. Try next direct candidate (e.g., adaptive -> HLS -> progressive MP4)
                if (resolved != null && nextCandidateIdx < resolved.candidates.size) {
                    meta.candidateIndex = nextCandidateIdx
                    prepareCandidateInSlot(slot, failedVid, resolved, nextCandidateIdx)
                    return
                }

                // 2. Force-refresh stream URLs once in case of stale/expired googlevideo token
                if (!meta.didForceRefresh) {
                    ShortsStreamResolver.invalidate(failedVid)
                    loadIntoSlot(
                        slot = slot,
                        videoId = failedVid,
                        isForeground = (slot == activeSlot),
                        forceRefreshStream = true
                    )
                    return
                }

                // 3. All direct candidates exhausted for this Short
                if (slot == activeSlot) {
                    _uiState.value = _uiState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        isFirstFrameReady = false,
                        hasError = true,
                        errorMessage = error.errorCodeName
                    )
                } else {
                    resetSlot(slot)
                }
            }
        }
    }

    /**
     * Single-tap Play/Pause targeting strictly the currently active foreground `ExoPlayer`.
     */
    fun togglePlayPause(): Boolean {
        if (isReleased) return false
        val player = playerFor(activeSlot)
        val willPlay = !player.playWhenReady
        if (!willPlay) {
            restoreNormalSpeed()
        }
        userExplicitlyPausedActive = !willPlay
        player.volume = 1f
        player.playWhenReady = willPlay
        enforceStrictSingleSlotAudio()
        _uiState.value = _uiState.value.copy(isPlaying = willPlay)
        return willPlay
    }

    /**
     * Long-press Hold-for-2x speed targeting strictly the currently active foreground `ExoPlayer`.
     */
    fun startTemporarySpeedBoost(boostRate: Float = 2.0f): Boolean {
        if (isReleased) return false
        val player = playerFor(activeSlot)
        if (!player.playWhenReady || userExplicitlyPausedActive) return false
        isTemp2xActive = true
        player.playbackParameters = PlaybackParameters(boostRate)
        return true
    }

    /**
     * Restores 1.0x speed on the active foreground `ExoPlayer` when long-press ends or page changes.
     */
    fun restoreNormalSpeed() {
        if (isReleased) return
        if (!isTemp2xActive) return
        isTemp2xActive = false
        playerFor(activeSlot).playbackParameters = PlaybackParameters(1.0f)
    }

    /**
     * Immediately stops and releases BOTH `ExoPlayer` instances when exiting Shorts so zero RAM,
     * decoders, or background audio ever linger.
     */
    fun release() {
        if (isReleased) return
        isReleased = true
        isTemp2xActive = false
        mainHandler.removeCallbacks(progressPollRunnable)
        slotAMeta.loadJob?.cancel()
        slotBMeta.loadJob?.cancel()
        slotAMeta.loadJob = null
        slotBMeta.loadJob = null

        runCatching {
            slotAPlayer.removeListener(slotAListener)
            slotAPlayer.volume = 0f
            slotAPlayer.playWhenReady = false
            slotAPlayer.stop()
            slotAPlayer.clearMediaItems()
            slotAPlayer.release()
        }
        runCatching {
            slotBPlayer.removeListener(slotBListener)
            slotBPlayer.volume = 0f
            slotBPlayer.playWhenReady = false
            slotBPlayer.stop()
            slotBPlayer.clearMediaItems()
            slotBPlayer.release()
        }
    }
}
