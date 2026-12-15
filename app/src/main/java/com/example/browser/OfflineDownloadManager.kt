package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.compose.runtime.Immutable
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

enum class OfflineDownloadQuality(
    val label: String,
    val badge: String,
    val subtitle: String,
    val targetHeight: Int
) {
    HD_720P(
        label = "720p (HD)",
        badge = "720p",
        subtitle = "Sharp HD MP4 with AAC audio",
        targetHeight = 720
    ),
    SD_360P(
        label = "360p (Data Saver)",
        badge = "360p",
        subtitle = "Compact file size, fast download",
        targetHeight = 360
    );

    companion object {
        fun fromStored(raw: String?): OfflineDownloadQuality {
            return entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.badge.equals(raw, ignoreCase = true)
            } ?: SD_360P
        }
    }
}

enum class OfflineDownloadPhase {
    RESOLVING,
    DOWNLOADING,
    MUXING
}

@Immutable
data class OfflineVideoItem(
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val durationText: String,
    val quality: OfflineDownloadQuality,
    val filePath: String,
    val fileSizeBytes: Long,
    val downloadedAtMs: Long
)

@Immutable
data class ActiveOfflineDownload(
    val videoId: String,
    val title: String,
    val channelName: String,
    val thumbnailUrl: String,
    val quality: OfflineDownloadQuality,
    val progress: Float,
    val phase: OfflineDownloadPhase,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L
)

@Immutable
data class OfflineQualityOptionInfo(
    val quality: OfflineDownloadQuality,
    val estimatedSizeBytes: Long?,
    val isAdaptiveMuxed: Boolean,
    val available: Boolean
)

@Immutable
data class OfflineDownloadOptionsResult(
    val videoId: String,
    val options: List<OfflineQualityOptionInfo>,
    val errorMessage: String? = null
)

@Immutable
data class OfflineDownloadsUiState(
    val savedVideos: List<OfflineVideoItem> = emptyList(),
    val activeDownloads: Map<String, ActiveOfflineDownload> = emptyMap(),
    val lastErrorByVideo: Map<String, String> = emptyMap()
)

/**
 * Private-storage offline video downloader supporting both 720p HD and 360p Data Saver downloads
 * with ZERO external libraries (pure OkHttp + Android's built-in [MediaExtractor] & [MediaMuxer]).
 *
 * Resolution pipeline via InnerTube `/youtubei/v1/player`:
 * 1. **720p (HD)**: Prefers progressive `itag 22` (video+audio combined) for single-file download;
 *    automatically falls back to adaptive 720p H.264 MP4 (`avc1`, `itag 136` or height ~720) +
 *    AAC M4A audio (`mp4a`, `itag 140`), downloading both tracks to temporary `.tmp` files inside
 *    `context.filesDir/offline_videos`, merging them natively via [MediaExtractor] + [MediaMuxer]
 *    (`MUXER_OUTPUT_MPEG_4`), and immediately deleting all `.tmp` files.
 * 2. **360p (Data Saver)**: Prefers progressive `itag 18` MP4 (with adaptive `itag 134` + `itag 140`
 *    fallback if progressive 360p is unavailable).
 */
object OfflineDownloadManager {

    private const val PREFS_NAME = "vidtube_offline_downloads_prefs"
    private const val KEY_SAVED_VIDEOS_JSON = "offline_saved_videos_json"
    private const val OFFLINE_DIR_NAME = "offline_videos"
    private const val INNERTUBE_PLAYER_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"
    private const val PLAN_CACHE_TTL_MS = 5 * 60 * 1000L
    private const val RANGE_CHUNK_BYTES = 2L * 1024L * 1024L // 2 MB chunks avoid YouTube single-stream throttling

    private data class InnerTubeClientProfile(
        val clientName: String,
        val clientVersion: String,
        val userAgent: String,
        val clientIdHeader: String,
        val androidSdkVersion: Int? = null,
        val deviceMake: String? = null,
        val deviceModel: String? = null,
        val osName: String? = null,
        val osVersion: String? = null
    )

    private val CLIENT_PROFILES = listOf(
        InnerTubeClientProfile(
            clientName = "ANDROID_VR",
            clientVersion = "1.60.19",
            userAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
            clientIdHeader = "28",
            androidSdkVersion = 32,
            deviceMake = "Oculus",
            deviceModel = "Quest 3",
            osName = "Android",
            osVersion = "12L"
        ),
        InnerTubeClientProfile(
            clientName = "ANDROID",
            clientVersion = "20.10.38",
            userAgent = "com.google.android.youtube/20.10.38 (Linux; U; Android 14) gzip",
            clientIdHeader = "3",
            androidSdkVersion = 34,
            deviceMake = "Google",
            deviceModel = "Pixel 8 Pro",
            osName = "Android",
            osVersion = "14"
        ),
        InnerTubeClientProfile(
            clientName = "IOS",
            clientVersion = "20.10.4",
            userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
            clientIdHeader = "5",
            deviceMake = "Apple",
            deviceModel = "iPhone16,2",
            osName = "iPhone",
            osVersion = "18.3.2.22D82"
        ),
        InnerTubeClientProfile(
            clientName = "ANDROID_TESTSUITE",
            clientVersion = "1.9",
            userAgent = "com.google.android.youtube/1.9 (Linux; U; Android 11) gzip",
            clientIdHeader = "30",
            androidSdkVersion = 30,
            osName = "Android",
            osVersion = "11"
        )
    )

    private data class ParsedFormat(
        val itag: Int,
        val url: String,
        val mimeType: String,
        val height: Int,
        val bitrate: Int,
        val contentLength: Long?
    ) {
        val isMp4VideoAvc1: Boolean
            get() {
                val lower = mimeType.lowercase(Locale.US)
                return lower.startsWith("video/mp4") && (lower.contains("avc1") || itag in setOf(18, 22, 134, 135, 136))
            }

        val isMp4AudioAac: Boolean
            get() {
                val lower = mimeType.lowercase(Locale.US)
                return lower.startsWith("audio/mp4") && (lower.contains("mp4a") || itag == 140 || itag == 139)
            }
    }

    private data class ResolvedDownloadPlan(
        val quality: OfflineDownloadQuality,
        val videoUrl: String,
        val audioUrl: String?,
        val userAgent: String,
        val videoContentLength: Long?,
        val audioContentLength: Long?,
        val isAdaptiveMuxed: Boolean
    ) {
        val totalEstimatedBytes: Long?
            get() = if (audioUrl == null) {
                videoContentLength?.takeIf { it > 0L }
            } else {
                val v = videoContentLength?.takeIf { it > 0L }
                val a = audioContentLength?.takeIf { it > 0L }
                if (v != null && a != null) v + a else v ?: a
            }
    }

    private data class CachedVideoPlans(
        val videoId: String,
        val plans: Map<OfflineDownloadQuality, ResolvedDownloadPlan>,
        val fetchedAtMs: Long
    )

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val lock = Any()

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private val storedVideos = ArrayList<OfflineVideoItem>()
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val planCache = ConcurrentHashMap<String, CachedVideoPlans>()

    private val _state = MutableStateFlow(OfflineDownloadsUiState())
    val state: StateFlow<OfflineDownloadsUiState> = _state.asStateFlow()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun initialize(context: Context) {
        val app = context.applicationContext
        appContext = app
        val prefs = ensurePrefs(app)
        if (!initialized.compareAndSet(false, true)) return
        ioScope.launch {
            val offlineDir = getOfflineDir(app)
            // Clean up any orphaned .tmp files left behind if the app was killed mid-download
            runCatching {
                offlineDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.endsWith(".tmp", ignoreCase = true)) {
                        file.delete()
                    }
                }
            }
            val loaded = parseSavedVideosJson(prefs.getString(KEY_SAVED_VIDEOS_JSON, null))
                .filter { item ->
                    val file = File(item.filePath)
                    file.exists() && file.isFile && file.length() > 1024L
                }
            val snapshot = synchronized(lock) {
                storedVideos.clear()
                storedVideos.addAll(loaded)
                storedVideos.toList()
            }
            _state.value = _state.value.copy(savedVideos = snapshot)
            persistJsonAsync(serializeSavedVideos(snapshot))
        }
    }

    fun getSavedVideo(videoId: String): OfflineVideoItem? {
        if (videoId.isBlank()) return null
        return _state.value.savedVideos.firstOrNull { it.videoId == videoId }
    }

    fun getOfflineDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, OFFLINE_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Resolves available 720p (HD) and 360p (Data Saver) download streams + estimated file sizes
     * for the in-tree quality picker dialog.
     */
    suspend fun fetchQualityOptions(videoId: String): OfflineDownloadOptionsResult = withContext(Dispatchers.IO) {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) {
            return@withContext OfflineDownloadOptionsResult(
                videoId = cleanId,
                options = defaultUnavailableOptions(),
                errorMessage = "Invalid video ID"
            )
        }

        val resolved = resolvePlansForVideo(cleanId, forceRefresh = false)
        if (resolved.isEmpty()) {
            return@withContext OfflineDownloadOptionsResult(
                videoId = cleanId,
                options = defaultUnavailableOptions(),
                errorMessage = "Offline download streams are unavailable for this video."
            )
        }

        val options = listOf(OfflineDownloadQuality.HD_720P, OfflineDownloadQuality.SD_360P).map { quality ->
            val plan = resolved[quality]
            OfflineQualityOptionInfo(
                quality = quality,
                estimatedSizeBytes = plan?.totalEstimatedBytes,
                isAdaptiveMuxed = plan?.isAdaptiveMuxed == true,
                available = plan != null
            )
        }
        OfflineDownloadOptionsResult(
            videoId = cleanId,
            options = options,
            errorMessage = null
        )
    }

    fun startDownload(
        context: Context,
        video: VideoFeedItem,
        quality: OfflineDownloadQuality,
        onCompleted: ((Boolean, String) -> Unit)? = null
    ) {
        val app = context.applicationContext
        initialize(app)
        val cleanId = video.videoId.trim()
        if (cleanId.isBlank()) {
            onCompleted?.invoke(false, "Cannot download video without a valid ID")
            return
        }

        // Cancel any existing job for this same videoId before starting a fresh one
        activeJobs.remove(cleanId)?.cancel()

        val initialActive = ActiveOfflineDownload(
            videoId = cleanId,
            title = video.title.ifBlank { "Video" },
            channelName = video.channelName,
            thumbnailUrl = video.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg" },
            quality = quality,
            progress = 0f,
            phase = OfflineDownloadPhase.RESOLVING
        )
        updateActiveDownload(cleanId, initialActive, clearError = true)

        val job = ioScope.launch {
            val offlineDir = getOfflineDir(app)
            val videoTmpFile = File(offlineDir, "${cleanId}_video.tmp")
            val audioTmpFile = File(offlineDir, "${cleanId}_audio.tmp")
            val muxTmpFile = File(offlineDir, "${cleanId}_mux.tmp")
            val finalFile = File(offlineDir, "${cleanId}.mp4")

            fun cleanupTempFiles() {
                runCatching { if (videoTmpFile.exists()) videoTmpFile.delete() }
                runCatching { if (audioTmpFile.exists()) audioTmpFile.delete() }
                runCatching { if (muxTmpFile.exists()) muxTmpFile.delete() }
            }

            try {
                cleanupTempFiles()

                var plans = resolvePlansForVideo(cleanId, forceRefresh = false)
                var plan = plans[quality] ?: plans.values.firstOrNull()
                if (plan == null) {
                    plans = resolvePlansForVideo(cleanId, forceRefresh = true)
                    plan = plans[quality] ?: plans.values.firstOrNull()
                }
                if (plan == null) {
                    throw IllegalStateException("No downloadable MP4 stream available for this video.")
                }

                ensureActive()

                val effectiveQuality = plan.quality
                val totalExpectedBytes = plan.totalEstimatedBytes ?: 0L
                updateActiveDownload(
                    cleanId,
                    initialActive.copy(
                        quality = effectiveQuality,
                        phase = OfflineDownloadPhase.DOWNLOADING,
                        progress = 0.01f,
                        totalBytes = totalExpectedBytes
                    )
                )

                if (plan.audioUrl == null) {
                    // Single-file progressive download (itag 22 for 720p or itag 18 for 360p)
                    downloadTrackToFile(
                        url = plan.videoUrl,
                        userAgent = plan.userAgent,
                        knownContentLength = plan.videoContentLength,
                        targetFile = muxTmpFile,
                        onBytesProgress = { readBytes, trackTotal ->
                            val effectiveTotal = trackTotal.takeIf { it > 0L } ?: totalExpectedBytes
                            val frac = if (effectiveTotal > 0L) {
                                (readBytes.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 0.98f)
                            } else {
                                0.5f
                            }
                            updateActiveDownload(
                                cleanId,
                                initialActive.copy(
                                    quality = effectiveQuality,
                                    phase = OfflineDownloadPhase.DOWNLOADING,
                                    progress = frac,
                                    downloadedBytes = readBytes,
                                    totalBytes = effectiveTotal
                                )
                            )
                        }
                    )
                } else {
                    // Adaptive 2-track download (0f..0.95f) + native MediaExtractor/MediaMuxer merge (0.95f..1.0f)
                    val knownVideoTotal = plan.videoContentLength?.takeIf { it > 0L } ?: 0L
                    val knownAudioTotal = plan.audioContentLength?.takeIf { it > 0L } ?: 0L
                    var reportedVideoTotal = knownVideoTotal
                    var reportedAudioTotal = knownAudioTotal
                    var downloadedVideoBytes = 0L
                    var downloadedAudioBytes = 0L

                    fun publishCombinedProgress() {
                        val combinedRead = downloadedVideoBytes + downloadedAudioBytes
                        val combinedTotal = when {
                            reportedVideoTotal > 0L && reportedAudioTotal > 0L -> reportedVideoTotal + reportedAudioTotal
                            reportedVideoTotal > 0L -> (reportedVideoTotal * 1.15f).toLong()
                            else -> totalExpectedBytes
                        }
                        val fraction = if (combinedTotal > 0L) {
                            ((combinedRead.toFloat() / combinedTotal.toFloat()) * 0.95f).coerceIn(0.01f, 0.95f)
                        } else {
                            0.45f
                        }
                        updateActiveDownload(
                            cleanId,
                            initialActive.copy(
                                quality = effectiveQuality,
                                phase = OfflineDownloadPhase.DOWNLOADING,
                                progress = fraction,
                                downloadedBytes = combinedRead,
                                totalBytes = combinedTotal
                            )
                        )
                    }

                    // Step A: Download H.264 720p video track to .tmp
                    downloadTrackToFile(
                        url = plan.videoUrl,
                        userAgent = plan.userAgent,
                        knownContentLength = plan.videoContentLength,
                        targetFile = videoTmpFile,
                        onBytesProgress = { readBytes, trackTotal ->
                            downloadedVideoBytes = readBytes
                            if (trackTotal > 0L) reportedVideoTotal = trackTotal
                            publishCombinedProgress()
                        }
                    )

                    ensureActive()

                    // Step B: Download AAC M4A audio track to .tmp
                    downloadTrackToFile(
                        url = plan.audioUrl,
                        userAgent = plan.userAgent,
                        knownContentLength = plan.audioContentLength,
                        targetFile = audioTmpFile,
                        onBytesProgress = { readBytes, trackTotal ->
                            downloadedAudioBytes = readBytes
                            if (trackTotal > 0L) reportedAudioTotal = trackTotal
                            publishCombinedProgress()
                        }
                    )

                    ensureActive()

                    // Step C: Native Android MediaExtractor + MediaMuxer merge (0.95f..1.0f)
                    updateActiveDownload(
                        cleanId,
                        initialActive.copy(
                            quality = effectiveQuality,
                            phase = OfflineDownloadPhase.MUXING,
                            progress = 0.95f,
                            downloadedBytes = downloadedVideoBytes + downloadedAudioBytes,
                            totalBytes = (reportedVideoTotal + reportedAudioTotal).coerceAtLeast(
                                downloadedVideoBytes + downloadedAudioBytes
                            )
                        )
                    )

                    muxVideoAndAudioToMp4(
                        videoFile = videoTmpFile,
                        audioFile = audioTmpFile,
                        outputFile = muxTmpFile,
                        onMuxProgress = { muxFraction ->
                            val overall = (0.95f + (muxFraction.coerceIn(0f, 1f) * 0.045f)).coerceIn(0.95f, 0.995f)
                            updateActiveDownload(
                                cleanId,
                                initialActive.copy(
                                    quality = effectiveQuality,
                                    phase = OfflineDownloadPhase.MUXING,
                                    progress = overall,
                                    downloadedBytes = downloadedVideoBytes + downloadedAudioBytes,
                                    totalBytes = (reportedVideoTotal + reportedAudioTotal).coerceAtLeast(
                                        downloadedVideoBytes + downloadedAudioBytes
                                    )
                                )
                            )
                        }
                    )
                }

                ensureActive()

                if (!muxTmpFile.exists() || muxTmpFile.length() < 4096L) {
                    throw IllegalStateException("Downloaded video file is empty or incomplete.")
                }

                if (finalFile.exists()) {
                    finalFile.delete()
                }
                val moved = muxTmpFile.renameTo(finalFile)
                if (!moved) {
                    muxTmpFile.copyTo(finalFile, overwrite = true)
                    muxTmpFile.delete()
                }

                val savedItem = OfflineVideoItem(
                    videoId = cleanId,
                    title = video.title.ifBlank { "Saved Video" },
                    channelName = video.channelName,
                    thumbnailUrl = video.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg" },
                    durationText = video.durationText,
                    quality = effectiveQuality,
                    filePath = finalFile.absolutePath,
                    fileSizeBytes = finalFile.length(),
                    downloadedAtMs = System.currentTimeMillis()
                )
                saveCompletedVideo(savedItem)
                removeActiveDownload(cleanId, errorMessage = null)
                onCompleted?.invoke(true, "Saved offline (${effectiveQuality.badge})")
            } catch (ce: CancellationException) {
                removeActiveDownload(cleanId, errorMessage = null)
                throw ce
            } catch (t: Throwable) {
                val msg = t.message?.takeIf { it.isNotBlank() } ?: "Offline download failed"
                removeActiveDownload(cleanId, errorMessage = msg)
                onCompleted?.invoke(false, msg)
            } finally {
                cleanupTempFiles()
                activeJobs.remove(cleanId)
            }
        }

        activeJobs[cleanId] = job
    }

    fun cancelDownload(videoId: String) {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return
        activeJobs.remove(cleanId)?.cancel()
        removeActiveDownload(cleanId, errorMessage = null)
        appContext?.let { ctx ->
            ioScope.launch {
                val dir = getOfflineDir(ctx)
                listOf("${cleanId}_video.tmp", "${cleanId}_audio.tmp", "${cleanId}_mux.tmp").forEach { name ->
                    runCatching { File(dir, name).delete() }
                }
            }
        }
    }

    fun deleteDownloadedVideo(videoId: String): Boolean {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return false
        var removedItem: OfflineVideoItem? = null
        val snapshot = synchronized(lock) {
            val idx = storedVideos.indexOfFirst { it.videoId == cleanId }
            if (idx >= 0) {
                removedItem = storedVideos.removeAt(idx)
            }
            storedVideos.toList()
        }
        val target = removedItem ?: return false
        _state.value = _state.value.copy(savedVideos = snapshot)
        ioScope.launch {
            runCatching { File(target.filePath).delete() }
            persistJsonSync(serializeSavedVideos(snapshot))
        }
        return true
    }

    fun formatFileSize(bytes: Long?): String {
        if (bytes == null || bytes <= 0L) return "Size unknown"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 10.0 -> String.format(Locale.US, "%.0f MB", mb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }

    private fun resolvePlansForVideo(
        videoId: String,
        forceRefresh: Boolean
    ): Map<OfflineDownloadQuality, ResolvedDownloadPlan> {
        if (!forceRefresh) {
            val cached = planCache[videoId]
            if (cached != null && (System.currentTimeMillis() - cached.fetchedAtMs) < PLAN_CACHE_TTL_MS) {
                return cached.plans
            }
        }

        val bestPlans = LinkedHashMap<OfflineDownloadQuality, ResolvedDownloadPlan>()
        for (profile in CLIENT_PROFILES) {
            val responseJson = runCatching { fetchInnerTubePlayerJson(videoId, profile) }.getOrNull() ?: continue
            val playabilityStatus = responseJson.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
            if (playabilityStatus.isNotBlank() && !playabilityStatus.equals("OK", ignoreCase = true)) {
                continue
            }
            val streamingData = responseJson.optJSONObject("streamingData") ?: continue
            val progressiveFormats = parseFormatsArray(streamingData.optJSONArray("formats"))
            val adaptiveFormats = parseFormatsArray(streamingData.optJSONArray("adaptiveFormats"))
            if (progressiveFormats.isEmpty() && adaptiveFormats.isEmpty()) continue

            // 1. Resolve 720p (HD):
            //    a) Prefer 720p Progressive (itag 22) for instant single-file download
            //    b) Fallback to adaptive 720p H.264 MP4 (avc1, itag 136 or ~720p) + AAC M4A audio (mp4a, itag 140)
            if (!bestPlans.containsKey(OfflineDownloadQuality.HD_720P)) {
                val progressive720 = progressiveFormats.firstOrNull { it.itag == 22 }
                    ?: progressiveFormats
                        .filter { it.isMp4VideoAvc1 && it.height in 680..760 }
                        .maxByOrNull { it.bitrate }

                if (progressive720 != null) {
                    bestPlans[OfflineDownloadQuality.HD_720P] = ResolvedDownloadPlan(
                        quality = OfflineDownloadQuality.HD_720P,
                        videoUrl = progressive720.url,
                        audioUrl = null,
                        userAgent = profile.userAgent,
                        videoContentLength = progressive720.contentLength,
                        audioContentLength = null,
                        isAdaptiveMuxed = false
                    )
                } else {
                    val adaptiveVideo720 = adaptiveFormats.firstOrNull { it.itag == 136 && it.isMp4VideoAvc1 }
                        ?: adaptiveFormats
                            .filter { it.isMp4VideoAvc1 && it.height in 680..760 }
                            .maxByOrNull { it.bitrate }
                        ?: adaptiveFormats
                            .filter { it.isMp4VideoAvc1 && it.height in 480..760 }
                            .maxByOrNull { it.height * 10_000 + it.bitrate / 1000 }
                    val adaptiveAudioAac = adaptiveFormats.firstOrNull { it.itag == 140 && it.isMp4AudioAac }
                        ?: adaptiveFormats
                            .filter { it.isMp4AudioAac }
                            .maxByOrNull { it.bitrate }

                    if (adaptiveVideo720 != null && adaptiveAudioAac != null) {
                        bestPlans[OfflineDownloadQuality.HD_720P] = ResolvedDownloadPlan(
                            quality = OfflineDownloadQuality.HD_720P,
                            videoUrl = adaptiveVideo720.url,
                            audioUrl = adaptiveAudioAac.url,
                            userAgent = profile.userAgent,
                            videoContentLength = adaptiveVideo720.contentLength,
                            audioContentLength = adaptiveAudioAac.contentLength,
                            isAdaptiveMuxed = true
                        )
                    }
                }
            }

            // 2. Resolve 360p (Data Saver):
            //    a) Prefer 360p Progressive (itag 18)
            //    b) Fallback to adaptive 360p H.264 (itag 134) + AAC M4A (itag 140)
            if (!bestPlans.containsKey(OfflineDownloadQuality.SD_360P)) {
                val progressive360 = progressiveFormats.firstOrNull { it.itag == 18 }
                    ?: progressiveFormats
                        .filter { it.isMp4VideoAvc1 && it.height in 300..420 }
                        .minByOrNull { kotlin.math.abs(it.height - 360) }

                if (progressive360 != null) {
                    bestPlans[OfflineDownloadQuality.SD_360P] = ResolvedDownloadPlan(
                        quality = OfflineDownloadQuality.SD_360P,
                        videoUrl = progressive360.url,
                        audioUrl = null,
                        userAgent = profile.userAgent,
                        videoContentLength = progressive360.contentLength,
                        audioContentLength = null,
                        isAdaptiveMuxed = false
                    )
                } else {
                    val adaptiveVideo360 = adaptiveFormats.firstOrNull { it.itag == 134 && it.isMp4VideoAvc1 }
                        ?: adaptiveFormats
                            .filter { it.isMp4VideoAvc1 && it.height in 240..420 }
                            .minByOrNull { kotlin.math.abs(it.height - 360) }
                    val adaptiveAudioAac = adaptiveFormats.firstOrNull { it.itag == 140 && it.isMp4AudioAac }
                        ?: adaptiveFormats
                            .filter { it.isMp4AudioAac }
                            .maxByOrNull { it.bitrate }

                    if (adaptiveVideo360 != null && adaptiveAudioAac != null) {
                        bestPlans[OfflineDownloadQuality.SD_360P] = ResolvedDownloadPlan(
                            quality = OfflineDownloadQuality.SD_360P,
                            videoUrl = adaptiveVideo360.url,
                            audioUrl = adaptiveAudioAac.url,
                            userAgent = profile.userAgent,
                            videoContentLength = adaptiveVideo360.contentLength,
                            audioContentLength = adaptiveAudioAac.contentLength,
                            isAdaptiveMuxed = true
                        )
                    }
                }
            }

            // Stop as soon as both 720p and 360p are resolved cleanly
            if (bestPlans.containsKey(OfflineDownloadQuality.HD_720P) &&
                bestPlans.containsKey(OfflineDownloadQuality.SD_360P)
            ) {
                break
            }
        }

        if (bestPlans.isNotEmpty()) {
            planCache[videoId] = CachedVideoPlans(
                videoId = videoId,
                plans = bestPlans,
                fetchedAtMs = System.currentTimeMillis()
            )
        }
        return bestPlans
    }

    private fun fetchInnerTubePlayerJson(
        videoId: String,
        profile: InnerTubeClientProfile
    ): JSONObject? {
        val clientObj = JSONObject().apply {
            put("clientName", profile.clientName)
            put("clientVersion", profile.clientVersion)
            put("hl", "en")
            put("gl", "US")
            profile.androidSdkVersion?.let { put("androidSdkVersion", it) }
            profile.deviceMake?.let { put("deviceMake", it) }
            profile.deviceModel?.let { put("deviceModel", it) }
            profile.osName?.let { put("osName", it) }
            profile.osVersion?.let { put("osVersion", it) }
        }
        val payload = JSONObject().apply {
            put("videoId", videoId)
            put("contentCheckOk", true)
            put("racyCheckOk", true)
            put("context", JSONObject().apply {
                put("client", clientObj)
            })
        }

        val request = Request.Builder()
            .url(INNERTUBE_PLAYER_ENDPOINT)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .header("User-Agent", profile.userAgent)
            .header("X-YouTube-Client-Name", profile.clientIdHeader)
            .header("X-YouTube-Client-Version", profile.clientVersion)
            .header("Origin", "https://www.youtube.com")
            .header("Accept", "application/json")
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return null
            return runCatching { JSONObject(body) }.getOrNull()
        }
    }

    private fun parseFormatsArray(array: JSONArray?): List<ParsedFormat> {
        if (array == null) return emptyList()
        val list = ArrayList<ParsedFormat>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val directUrl = obj.optString("url").trim()
            if (directUrl.isBlank()) continue
            val itag = obj.optInt("itag", -1)
            val mimeType = obj.optString("mimeType").trim()
            val height = obj.optInt("height", 0)
            val bitrate = obj.optInt("bitrate", 0)
            val contentLength = obj.optString("contentLength").trim().toLongOrNull()
                ?: obj.optLong("contentLength", -1L).takeIf { it > 0L }
            list.add(
                ParsedFormat(
                    itag = itag,
                    url = directUrl,
                    mimeType = mimeType,
                    height = height,
                    bitrate = bitrate,
                    contentLength = contentLength
                )
            )
        }
        return list
    }

    /**
     * Downloads a media track to [targetFile] using Range chunking when contentLength is known
     * (preventing single-connection YouTube CDN throttling) with seamless single-GET fallback.
     */
    private suspend fun downloadTrackToFile(
        url: String,
        userAgent: String,
        knownContentLength: Long?,
        targetFile: File,
        onBytesProgress: (bytesRead: Long, totalBytes: Long) -> Unit
    ) = withContext(Dispatchers.IO) {
        val totalLen = knownContentLength?.takeIf { it > 0L } ?: probeContentLength(url, userAgent)
        FileOutputStream(targetFile).use { output ->
            val buffer = ByteArray(32 * 1024)
            var downloaded = 0L
            var lastReportedBytes = -1L

            if (totalLen != null && totalLen > RANGE_CHUNK_BYTES) {
                // Range-chunked download in 2 MB segments
                var offset = 0L
                while (offset < totalLen) {
                    ensureActive()
                    val chunkEnd = (offset + RANGE_CHUNK_BYTES - 1L).coerceAtMost(totalLen - 1L)
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", userAgent)
                        .header("Range", "bytes=$offset-$chunkEnd")
                        .header("Accept", "*/*")
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            throw IllegalStateException("Download failed (HTTP ${response.code})")
                        }
                        val body = response.body ?: throw IllegalStateException("Empty download response")
                        val isFullResponse = response.code == 200
                        body.byteStream().use { input ->
                            while (true) {
                                ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (downloaded - lastReportedBytes >= 65_536L || downloaded >= totalLen) {
                                    lastReportedBytes = downloaded
                                    onBytesProgress(downloaded, totalLen)
                                }
                            }
                        }
                        if (isFullResponse) {
                            // Server ignored Range and sent full file
                            offset = totalLen
                        } else {
                            offset = chunkEnd + 1L
                        }
                    }
                }
            } else {
                // Single-stream download
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .header("Accept", "*/*")
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("Download failed (HTTP ${response.code})")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty download response")
                    val resolvedTotal = body.contentLength().takeIf { it > 0L } ?: totalLen ?: 0L
                    body.byteStream().use { input ->
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (downloaded - lastReportedBytes >= 65_536L ||
                                (resolvedTotal > 0L && downloaded >= resolvedTotal)
                            ) {
                                lastReportedBytes = downloaded
                                onBytesProgress(downloaded, resolvedTotal)
                            }
                        }
                    }
                }
            }
            output.flush()
            onBytesProgress(downloaded, totalLen ?: downloaded)
        }
    }

    private fun probeContentLength(url: String, userAgent: String): Long? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .head()
                .header("User-Agent", userAgent)
                .header("Accept", "*/*")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.header("Content-Length")?.toLongOrNull()?.takeIf { it > 0L }
            }
        }.getOrNull()
    }

    /**
     * Natively merges an H.264 MP4 video track and an AAC M4A audio track into a single standard
     * MP4 file using Android's built-in [MediaExtractor] and [MediaMuxer] (`MUXER_OUTPUT_MPEG_4`),
     * with ZERO FFmpeg or external dependencies.
     */
    private suspend fun muxVideoAndAudioToMp4(
        videoFile: File,
        audioFile: File,
        outputFile: File,
        onMuxProgress: (Float) -> Unit
    ) = withContext(Dispatchers.IO) {
        val videoExtractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        var muxerStarted = false

        try {
            videoExtractor.setDataSource(videoFile.absolutePath)
            val videoTrackIndex = findTrackIndexByMimePrefix(videoExtractor, "video/")
                ?: throw IllegalStateException("No compatible video track found for muxing.")
            videoExtractor.selectTrack(videoTrackIndex)
            val videoFormat = videoExtractor.getTrackFormat(videoTrackIndex)

            audioExtractor.setDataSource(audioFile.absolutePath)
            val audioTrackIndex = findTrackIndexByMimePrefix(audioExtractor, "audio/")
                ?: throw IllegalStateException("No compatible audio track found for muxing.")
            audioExtractor.selectTrack(audioTrackIndex)
            val audioFormat = audioExtractor.getTrackFormat(audioTrackIndex)

            val videoDurationUs = if (videoFormat.containsKey(MediaFormat.KEY_DURATION)) {
                videoFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
            } else {
                1L
            }
            val audioDurationUs = if (audioFormat.containsKey(MediaFormat.KEY_DURATION)) {
                audioFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
            } else {
                videoDurationUs
            }

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            if (videoFormat.containsKey(MediaFormat.KEY_ROTATION)) {
                val rotation = runCatching { videoFormat.getInteger(MediaFormat.KEY_ROTATION) }.getOrDefault(0)
                if (rotation == 0 || rotation == 90 || rotation == 180 || rotation == 270) {
                    muxer.setOrientationHint(rotation)
                }
            }

            val muxVideoTrack = muxer.addTrack(videoFormat)
            val muxAudioTrack = muxer.addTrack(audioFormat)
            muxer.start()
            muxerStarted = true

            val maxVideoInput = if (videoFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                runCatching { videoFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) }.getOrDefault(0)
            } else {
                0
            }
            val maxAudioInput = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                runCatching { audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE) }.getOrDefault(0)
            } else {
                0
            }
            val bufferCapacity = maxOf(maxVideoInput, maxAudioInput, 1024 * 1024).coerceAtMost(8 * 1024 * 1024)
            val sampleBuffer = ByteBuffer.allocateDirect(bufferCapacity)
            val bufferInfo = MediaCodec.BufferInfo()

            // Copy video samples (0.0f..0.75f of mux phase)
            var lastVideoPtsUs = -1L
            var sampleCount = 0
            while (true) {
                ensureActive()
                sampleBuffer.clear()
                val sampleSize = videoExtractor.readSampleData(sampleBuffer, 0)
                if (sampleSize < 0) break

                val rawPts = videoExtractor.sampleTime.coerceAtLeast(0L)
                val safePts = if (lastVideoPtsUs >= 0L && rawPts < lastVideoPtsUs) lastVideoPtsUs else rawPts
                lastVideoPtsUs = safePts

                bufferInfo.offset = 0
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = safePts
                bufferInfo.flags = translateExtractorFlags(videoExtractor.sampleFlags)

                muxer.writeSampleData(muxVideoTrack, sampleBuffer, bufferInfo)
                videoExtractor.advance()

                sampleCount++
                if (sampleCount % 120 == 0 && videoDurationUs > 1L) {
                    onMuxProgress(((safePts.toFloat() / videoDurationUs.toFloat()) * 0.75f).coerceIn(0f, 0.75f))
                }
            }

            onMuxProgress(0.75f)

            // Copy audio samples (0.75f..1.0f of mux phase)
            var lastAudioPtsUs = -1L
            sampleCount = 0
            while (true) {
                ensureActive()
                sampleBuffer.clear()
                val sampleSize = audioExtractor.readSampleData(sampleBuffer, 0)
                if (sampleSize < 0) break

                val rawPts = audioExtractor.sampleTime.coerceAtLeast(0L)
                val safePts = if (lastAudioPtsUs >= 0L && rawPts < lastAudioPtsUs) lastAudioPtsUs else rawPts
                lastAudioPtsUs = safePts

                bufferInfo.offset = 0
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = safePts
                bufferInfo.flags = translateExtractorFlags(audioExtractor.sampleFlags)

                muxer.writeSampleData(muxAudioTrack, sampleBuffer, bufferInfo)
                audioExtractor.advance()

                sampleCount++
                if (sampleCount % 150 == 0 && audioDurationUs > 1L) {
                    onMuxProgress((0.75f + (safePts.toFloat() / audioDurationUs.toFloat()) * 0.25f).coerceIn(0.75f, 1f))
                }
            }

            onMuxProgress(1f)
        } finally {
            runCatching { videoExtractor.release() }
            runCatching { audioExtractor.release() }
            if (muxer != null) {
                if (muxerStarted) {
                    runCatching { muxer.stop() }
                }
                runCatching { muxer.release() }
            }
        }
    }

    private fun findTrackIndexByMimePrefix(extractor: MediaExtractor, mimePrefix: String): Int? {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty().lowercase(Locale.US)
            if (mime.startsWith(mimePrefix)) {
                return i
            }
        }
        return null
    }

    private fun translateExtractorFlags(extractorFlags: Int): Int {
        var codecFlags = 0
        if ((extractorFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_KEY_FRAME
        }
        if ((extractorFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
            codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
        }
        return codecFlags
    }

    private fun defaultUnavailableOptions(): List<OfflineQualityOptionInfo> {
        return listOf(
            OfflineQualityOptionInfo(
                quality = OfflineDownloadQuality.HD_720P,
                estimatedSizeBytes = null,
                isAdaptiveMuxed = false,
                available = false
            ),
            OfflineQualityOptionInfo(
                quality = OfflineDownloadQuality.SD_360P,
                estimatedSizeBytes = null,
                isAdaptiveMuxed = false,
                available = false
            )
        )
    }

    private fun updateActiveDownload(
        videoId: String,
        active: ActiveOfflineDownload,
        clearError: Boolean = false
    ) {
        val current = _state.value
        val nextActive = LinkedHashMap(current.activeDownloads)
        nextActive[videoId] = active
        val nextErrors = if (clearError && current.lastErrorByVideo.containsKey(videoId)) {
            LinkedHashMap(current.lastErrorByVideo).apply { remove(videoId) }
        } else {
            current.lastErrorByVideo
        }
        _state.value = current.copy(
            activeDownloads = nextActive,
            lastErrorByVideo = nextErrors
        )
    }

    private fun removeActiveDownload(videoId: String, errorMessage: String?) {
        val current = _state.value
        val nextActive = LinkedHashMap(current.activeDownloads)
        nextActive.remove(videoId)
        val nextErrors = LinkedHashMap(current.lastErrorByVideo)
        if (errorMessage.isNullOrBlank()) {
            nextErrors.remove(videoId)
        } else {
            nextErrors[videoId] = errorMessage
        }
        _state.value = current.copy(
            activeDownloads = nextActive,
            lastErrorByVideo = nextErrors
        )
    }

    private fun saveCompletedVideo(item: OfflineVideoItem) {
        val snapshot = synchronized(lock) {
            storedVideos.removeAll { it.videoId == item.videoId }
            storedVideos.add(0, item)
            storedVideos.toList()
        }
        _state.value = _state.value.copy(savedVideos = snapshot)
        persistJsonAsync(serializeSavedVideos(snapshot))
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        return appPrefs ?: synchronized(lock) {
            appPrefs ?: context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .also { appPrefs = it }
        }
    }

    private fun persistJsonAsync(json: String) {
        ioScope.launch {
            persistJsonSync(json)
        }
    }

    private fun persistJsonSync(json: String) {
        runCatching {
            appPrefs?.edit()?.putString(KEY_SAVED_VIDEOS_JSON, json)?.apply()
        }
    }

    private fun serializeSavedVideos(items: List<OfflineVideoItem>): String {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject().apply {
                    put("videoId", item.videoId)
                    put("title", item.title)
                    put("channelName", item.channelName)
                    put("thumbnailUrl", item.thumbnailUrl)
                    put("durationText", item.durationText)
                    put("quality", item.quality.name)
                    put("filePath", item.filePath)
                    put("fileSizeBytes", item.fileSizeBytes)
                    put("downloadedAtMs", item.downloadedAtMs)
                }
            )
        }
        return array.toString()
    }

    private fun parseSavedVideosJson(raw: String?): List<OfflineVideoItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val videoId = obj.optString("videoId").trim()
                    val filePath = obj.optString("filePath").trim()
                    if (videoId.isBlank() || filePath.isBlank()) continue
                    add(
                        OfflineVideoItem(
                            videoId = videoId,
                            title = obj.optString("title", "Saved Video"),
                            channelName = obj.optString("channelName", ""),
                            thumbnailUrl = obj.optString("thumbnailUrl", ""),
                            durationText = obj.optString("durationText", ""),
                            quality = OfflineDownloadQuality.fromStored(obj.optString("quality")),
                            filePath = filePath,
                            fileSizeBytes = obj.optLong("fileSizeBytes", 0L),
                            downloadedAtMs = obj.optLong("downloadedAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
