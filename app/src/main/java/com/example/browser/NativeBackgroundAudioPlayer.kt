package com.example.browser

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory

/**
 * Optional native AndroidX Media3 (ExoPlayer) audio-only engine for crisp, hardware-offloaded
 * background playback with automatic fallback to Chromium on YouTube 403 / PO-Token errors.
 */
object NativeBackgroundAudioPlayer {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var exoPlayer: ExoPlayer? = null

    @Volatile
    var isActive: Boolean = false
        private set

    @Volatile
    var activeVideoId: String? = null
        private set

    @Volatile
    var activeTierLabel: String = "ExoPlayer • Opus 48kHz"
        private set

    private var activeFallbackCallback: ((resumePositionMs: Long, noticeMessage: String) -> Unit)? = null
    private var activeEndedCallback: (() -> Unit)? = null
    private var activeStateCallback: ((isPlaying: Boolean, isBuffering: Boolean) -> Unit)? = null

    @OptIn(UnstableApi::class)
    fun start(
        context: Context,
        videoId: String,
        stream: YouTubeStreamExtractor.ExtractedAudioStream,
        startPositionMs: Long,
        playbackSpeed: Float,
        isMuted: Boolean,
        onStateChanged: (isPlaying: Boolean, isBuffering: Boolean) -> Unit,
        onEnded: () -> Unit,
        onFallbackToChromium: (resumePositionMs: Long, noticeMessage: String) -> Unit
    ) {
        mainHandler.post {
            stopInternal()
            val app = context.applicationContext
            activeVideoId = videoId
            activeTierLabel = stream.label
            activeFallbackCallback = onFallbackToChromium
            activeEndedCallback = onEnded
            activeStateCallback = onStateChanged

            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent(stream.userAgent)
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(10_000)
                .setReadTimeoutMs(15_000)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            val player = ExoPlayer.Builder(app)
                .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .build()

            runCatching {
                val offloadPrefs = TrackSelectionParameters.AudioOffloadPreferences.Builder()
                    .setAudioOffloadMode(TrackSelectionParameters.AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_ENABLED)
                    .setIsGaplessSupportRequired(false)
                    .setIsSpeedChangeSupportRequired(false)
                    .build()
                player.trackSelectionParameters = player.trackSelectionParameters
                    .buildUpon()
                    .setAudioOffloadPreferences(offloadPrefs)
                    .build()
            }

            player.addListener(
                object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (exoPlayer !== player) return
                        when (playbackState) {
                            Player.STATE_BUFFERING -> activeStateCallback?.invoke(player.playWhenReady, true)
                            Player.STATE_READY -> activeStateCallback?.invoke(player.isPlaying, false)
                            Player.STATE_ENDED -> {
                                activeStateCallback?.invoke(false, false)
                                activeEndedCallback?.invoke()
                            }
                            else -> Unit
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (exoPlayer !== player) return
                        val buffering = player.playbackState == Player.STATE_BUFFERING
                        activeStateCallback?.invoke(isPlaying, buffering)
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        if (exoPlayer !== player) return
                        val resumePos = player.currentPosition.coerceAtLeast(startPositionMs)
                        val httpCode = extractHttpResponseCode(error)
                        val notice = when (httpCode) {
                            403, 401, 410 ->
                                "YouTube $httpCode / PO-Token block — switched back to Chromium player"
                            else ->
                                "Native audio interrupted — switched back to Chromium player"
                        }
                        val cb = activeFallbackCallback
                        stopInternal()
                        cb?.invoke(resumePos, notice)
                    }
                }
            )

            player.setMediaItem(MediaItem.fromUri(stream.url))
            player.playbackParameters = PlaybackParameters(playbackSpeed.coerceIn(0.25f, 3.0f))
            player.volume = if (isMuted) 0f else 1f
            if (startPositionMs > 0L) {
                player.seekTo(startPositionMs)
            }
            player.playWhenReady = true
            player.prepare()

            exoPlayer = player
            isActive = true
        }
    }
    @OptIn(UnstableApi::class)
    private fun extractHttpResponseCode(error: Throwable?): Int? {
        var cur: Throwable? = error
        var depth = 0
        while (cur != null && depth < 6) {
            if (cur is HttpDataSource.InvalidResponseCodeException) {
                return cur.responseCode
            }
            cur = cur.cause
            depth++
        }
        return null
    }

    fun play() {
        mainHandler.post { exoPlayer?.play() }
    }

    fun pause() {
        mainHandler.post { exoPlayer?.pause() }
    }

    fun seekTo(positionMs: Long) {
        mainHandler.post { exoPlayer?.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    fun setPlaybackSpeed(speed: Float) {
        mainHandler.post {
            exoPlayer?.playbackParameters = PlaybackParameters(speed.coerceIn(0.25f, 3.0f))
        }
    }

    fun setVolume(volume: Float) {
        mainHandler.post {
            exoPlayer?.volume = volume.coerceIn(0f, 1f)
        }
    }

    fun getCurrentPositionMs(): Long {
        return exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
    }

    fun getDurationMs(): Long {
        val dur = exoPlayer?.duration ?: C.TIME_UNSET
        return if (dur > 0L && dur != C.TIME_UNSET) dur else 0L
    }

    fun getBufferedPositionMs(): Long {
        return exoPlayer?.bufferedPosition?.coerceAtLeast(0L) ?: 0L
    }

    fun isPlayingNow(): Boolean {
        return exoPlayer?.isPlaying == true
    }

    fun stopAndRelease(): Long {
        val lastPos = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
        if (Looper.myLooper() == Looper.getMainLooper()) {
            stopInternal()
        } else {
            mainHandler.post { stopInternal() }
        }
        return lastPos
    }

    private fun stopInternal() {
        isActive = false
        activeVideoId = null
        activeFallbackCallback = null
        activeEndedCallback = null
        activeStateCallback = null
        runCatching {
            exoPlayer?.stop()
            exoPlayer?.release()
        }
        exoPlayer = null
    }
}
