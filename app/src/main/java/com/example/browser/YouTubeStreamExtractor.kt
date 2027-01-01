package com.example.browser

import android.net.Uri
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

enum class YouTubeQualityOption(
    val label: String,
    val targetHeight: Int,
    val shortBadge: String = label,
    val ytLevel: String = "medium"
) {
    MAX_AVAILABLE("Max Available", 4320, "Max", "max_available"),
    AUTO("Auto", 2160, "Auto", "default"),
    Q_2160P_PLUS("4K+ (Max)", 4320, "2160p+", "highres"),
    Q_2160P("2160p (4K)", 2160, "2160p", "hd2160"),
    Q_1440P("1440p (2K)", 1440, "1440p", "hd1440"),
    Q_1080P("1080p", 1080, "1080p", "hd1080"),
    Q_720P("720p", 720, "720p", "hd720"),
    Q_480P("480p", 480, "480p", "large"),
    Q_360P("360p", 360, "360p", "medium"),
    Q_240P("240p", 240, "240p", "small"),
    Q_144P("144p", 144, "144p", "tiny"),
    AUDIO_ONLY("Audio Only", 0, "Audio", "tiny");

    companion object {
        val fallbackResolutionChoices: List<YouTubeQualityOption> = listOf(
            Q_2160P,
            Q_1440P,
            Q_1080P,
            Q_720P,
            Q_480P,
            Q_360P,
            Q_240P,
            Q_144P
        )

        fun fromYtLevel(rawLevel: String?): YouTubeQualityOption? {
            return when (rawLevel?.trim()?.lowercase()) {
                "highres" -> Q_2160P_PLUS
                "hd2160" -> Q_2160P
                "hd1440" -> Q_1440P
                "hd1080" -> Q_1080P
                "hd720" -> Q_720P
                "large" -> Q_480P
                "medium" -> Q_360P
                "small" -> Q_240P
                "tiny" -> Q_144P
                else -> null
            }
        }

        fun resolveHighestReportedOption(reportedYtLevels: List<String>): YouTubeQualityOption? {
            for (level in reportedYtLevels) {
                val mapped = fromYtLevel(level)
                if (mapped != null) return mapped
            }
            return null
        }

        fun resolveDynamicMenuOptions(reportedYtLevels: List<String>): List<YouTubeQualityOption> {
            val dynamicResolutions = reportedYtLevels
                .mapNotNull { fromYtLevel(it) }
                .distinct()
            val resolutionsToShow = if (dynamicResolutions.isNotEmpty()) {
                dynamicResolutions
            } else {
                fallbackResolutionChoices
            }
            return buildList {
                add(MAX_AVAILABLE)
                add(AUTO)
                addAll(resolutionsToShow)
                add(AUDIO_ONLY)
            }
        }

        fun displayLabelForMenu(
            option: YouTubeQualityOption,
            reportedYtLevels: List<String>
        ): String {
            if (option == MAX_AVAILABLE) {
                val highest = resolveHighestReportedOption(reportedYtLevels)
                return if (highest != null) {
                    "Max (${highest.shortBadge})"
                } else {
                    "Max Available"
                }
            }
            return option.label
        }

        fun fromStoredName(raw: String?): YouTubeQualityOption {
            if (raw.isNullOrBlank()) return Q_360P
            return entries.firstOrNull {
                it.name == raw ||
                    it.ytLevel.equals(raw, ignoreCase = true) ||
                    it.label.equals(raw, ignoreCase = true) ||
                    it.shortBadge.equals(raw, ignoreCase = true)
            } ?: Q_360P
        }
    }
}

@Immutable
data class ExtractedYouTubeStream(
    val videoId: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val durationSeconds: Long = 0L,
    val userAgent: String = WEB_EMBED_USER_AGENT,
    val extractedAtMs: Long = System.currentTimeMillis(),
    val isLive: Boolean = false
) {
    companion object {
        const val WEB_EMBED_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}

/**
 * Lightweight metadata & videoId resolver for Bravo's Zero-403 Embedded YouTube IFrame Player.
 */
object YouTubeStreamExtractor {

    /**
     * Returns true if [rawUrl] is a YouTube Shorts URL (`/shorts/<ID>`).
     */
    fun isShortsUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        val isYouTubeHost = host == "youtube.com" ||
            host == "m.youtube.com" ||
            host == "www.youtube.com" ||
            host == "music.youtube.com" ||
            host.endsWith(".youtube.com") ||
            host == "youtube-nocookie.com" ||
            host.endsWith(".youtube-nocookie.com")
        return isYouTubeHost && uri.path.orEmpty().startsWith("/shorts/")
    }

    /**
     * Detects whether a URL is a YouTube watch page (`youtube.com/watch?v=<ID>`,
     * `m.youtube.com/watch?v=<ID>`, `youtu.be/<ID>`, or `/shorts/<ID>`) and extracts
     * the 11-character `videoId`, or returns `null` if the URL is not a watch page.
     */
    fun extractVideoId(rawUrl: String?): String? {
        if (rawUrl.isNullOrBlank()) return null
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return null
        val path = uri.path.orEmpty()

        // 1. youtu.be/<ID>
        if (host == "youtu.be" || host.endsWith(".youtu.be")) {
            val slug = path.trim('/').substringBefore('/')
            return sanitizeVideoId(slug)
        }

        val isYouTubeHost = host == "youtube.com" ||
            host == "m.youtube.com" ||
            host == "www.youtube.com" ||
            host == "music.youtube.com" ||
            host.endsWith(".youtube.com") ||
            host == "youtube-nocookie.com" ||
            host.endsWith(".youtube-nocookie.com")
        if (!isYouTubeHost) return null

        // 2. /watch?v=<ID>
        if (path == "/watch" || path.startsWith("/watch/")) {
            val vParam = uri.getQueryParameter("v")
            return sanitizeVideoId(vParam)
        }

        // 3. /shorts/<ID>
        if (path.startsWith("/shorts/")) {
            val slug = path.removePrefix("/shorts/").substringBefore('/')
            return sanitizeVideoId(slug)
        }

        // 4. /live/<ID> or /embed/<ID>
        if (path.startsWith("/live/")) {
            val slug = path.removePrefix("/live/").substringBefore('/')
            return sanitizeVideoId(slug)
        }
        if (path.startsWith("/embed/")) {
            val slug = path.removePrefix("/embed/").substringBefore('/')
            return sanitizeVideoId(slug)
        }

        return null
    }

    private fun sanitizeVideoId(candidate: String?): String? {
        val clean = candidate?.trim().orEmpty()
        if (clean.length !in 10..12) return null
        val valid = clean.all { it.isLetterOrDigit() || it == '-' || it == '_' }
        return if (valid) clean else null
    }

    /**
     * Builds an instant [ExtractedYouTubeStream] directly from a [VideoFeedItem] in the Videos Hub
     * with zero network delay.
     */
    fun buildFromFeedItem(item: VideoFeedItem): ExtractedYouTubeStream {
        val isLiveStream = item.isLive || item.durationText.equals("LIVE", ignoreCase = true)
        return ExtractedYouTubeStream(
            videoId = item.videoId,
            title = item.title.ifBlank { "YouTube Video" },
            author = item.channelName.ifBlank { "YouTube" },
            thumbnailUrl = item.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${item.videoId}/hqdefault.jpg" },
            durationSeconds = parseDurationTextToSeconds(item.durationText),
            isLive = isLiveStream
        )
    }
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private const val PLAYER_ENDPOINT = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"

    @Immutable
    data class ExtractedAudioStream(
        val url: String,
        val mimeType: String,
        val bitrate: Int,
        val userAgent: String,
        val label: String
    )

    sealed class AudioStreamExtractionResult {
        data class Success(val stream: ExtractedAudioStream) : AudioStreamExtractionResult()
        data class Blocked(val reason: String) : AudioStreamExtractionResult()
        data class Unavailable(val reason: String) : AudioStreamExtractionResult()
    }

    /**
     * Extracts the highest-bitrate direct audio-only stream (Opus 48kHz / AAC M4A) for native
     * ExoPlayer background playback. Returns [AudioStreamExtractionResult.Blocked] cleanly if
     * YouTube rejects direct extraction with a 403 / PO-Token / bot check.
     */
    suspend fun extractBestAudioStream(videoId: String): AudioStreamExtractionResult =
        withContext(Dispatchers.IO) {
            val cleanId = videoId.trim()
            if (cleanId.isEmpty()) {
                return@withContext AudioStreamExtractionResult.Unavailable("Invalid video ID")
            }

            data class ClientSpec(
                val clientName: String,
                val clientVersion: String,
                val clientIdHeader: String,
                val userAgent: String,
                val deviceMake: String? = null,
                val deviceModel: String? = null,
                val osName: String? = null,
                val osVersion: String? = null
            )

            val clients = listOf(
                ClientSpec(
                    clientName = "ANDROID_VR",
                    clientVersion = "1.60.19",
                    clientIdHeader = "28",
                    userAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
                    deviceMake = "Oculus",
                    deviceModel = "Quest 3",
                    osName = "Android",
                    osVersion = "12L"
                ),
                ClientSpec(
                    clientName = "IOS",
                    clientVersion = "20.10.4",
                    clientIdHeader = "5",
                    userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
                    deviceMake = "Apple",
                    deviceModel = "iPhone16,2",
                    osName = "iPhone",
                    osVersion = "18.3.2.22D82"
                )
            )

            var sawBlockOrTokenError = false
            var lastReason = ""

            for (spec in clients) {
                val clientJson = JSONObject().apply {
                    put("clientName", spec.clientName)
                    put("clientVersion", spec.clientVersion)
                    put("hl", "en")
                    put("gl", "US")
                    spec.deviceMake?.let { put("deviceMake", it) }
                    spec.deviceModel?.let { put("deviceModel", it) }
                    spec.osName?.let { put("osName", it) }
                    spec.osVersion?.let { put("osVersion", it) }
                }
                val payload = JSONObject().apply {
                    put("videoId", cleanId)
                    put("contentCheckOk", true)
                    put("racyCheckOk", true)
                    put("context", JSONObject().put("client", clientJson))
                }

                val request = Request.Builder()
                    .url(PLAYER_ENDPOINT)
                    .header("User-Agent", spec.userAgent)
                    .header("Content-Type", "application/json")
                    .header("X-YouTube-Client-Name", spec.clientIdHeader)
                    .header("X-YouTube-Client-Version", spec.clientVersion)
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                    .build()

                val root = runCatching {
                    VidTubeNetworkShared.baseHttpClient.newCall(request).execute().use { resp ->
                        if (resp.code == 403 || resp.code == 401 || resp.code == 429) {
                            sawBlockOrTokenError = true
                            lastReason = "HTTP ${resp.code}"
                            return@use null
                        }
                        if (!resp.isSuccessful) return@use null
                        val body = resp.body?.string().orEmpty()
                        if (body.isBlank()) null else JSONObject(body)
                    }
                }.getOrNull() ?: continue

                val playability = root.optJSONObject("playabilityStatus")
                val status = playability?.optString("status").orEmpty()
                val reason = playability?.optString("reason").orEmpty()
                if (!status.equals("OK", ignoreCase = true) && status.isNotBlank()) {
                    if (status.equals("LOGIN_REQUIRED", ignoreCase = true) ||
                        reason.contains("bot", ignoreCase = true) ||
                        reason.contains("sign in", ignoreCase = true) ||
                        reason.contains("po", ignoreCase = true)
                    ) {
                        sawBlockOrTokenError = true
                        lastReason = reason.ifBlank { status }
                    }
                }

                val adaptive = root.optJSONObject("streamingData")?.optJSONArray("adaptiveFormats")
                    ?: continue

                var bestOpus: ExtractedAudioStream? = null
                var bestAac: ExtractedAudioStream? = null

                for (i in 0 until adaptive.length()) {
                    val fmt = adaptive.optJSONObject(i) ?: continue
                    val mime = fmt.optString("mimeType").lowercase()
                    if (!mime.startsWith("audio/")) continue
                    val url = fmt.optString("url").trim()
                    if (url.isBlank()) continue
                    val bitrate = fmt.optInt("bitrate", fmt.optInt("averageBitrate", 0))
                    val candidate = ExtractedAudioStream(
                        url = url,
                        mimeType = mime,
                        bitrate = bitrate,
                        userAgent = spec.userAgent,
                        label = if (mime.contains("opus") || mime.contains("webm")) {
                            "ExoPlayer • Opus 48kHz"
                        } else {
                            "ExoPlayer • AAC"
                        }
                    )
                    if (mime.contains("opus") || mime.contains("webm")) {
                        if (bestOpus == null || candidate.bitrate > bestOpus.bitrate) {
                            bestOpus = candidate
                        }
                    } else if (mime.contains("mp4")) {
                        if (bestAac == null || candidate.bitrate > bestAac.bitrate) {
                            bestAac = candidate
                        }
                    }
                }

                val chosen = bestOpus ?: bestAac
                if (chosen != null) {
                    return@withContext AudioStreamExtractionResult.Success(chosen)
                }
            }

            if (sawBlockOrTokenError) {
                AudioStreamExtractionResult.Blocked(
                    "YouTube 403 / PO-Token block ($lastReason) — switched back to Chromium player"
                )
            } else {
                AudioStreamExtractionResult.Unavailable(
                    "Direct audio stream unavailable — switched back to Chromium player"
                )
            }
        }


    private fun parseDurationTextToSeconds(durationText: String): Long {
        val clean = durationText.trim()
        if (clean.isEmpty() || clean.equals("LIVE", ignoreCase = true)) return 0L
        val parts = clean.split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            2 -> parts[0] * 60L + parts[1]
            1 -> parts[0]
            else -> 0L
        }
    }
}
