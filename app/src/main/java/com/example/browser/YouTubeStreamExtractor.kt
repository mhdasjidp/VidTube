package com.example.browser

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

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

        val videoQualityChoices: List<YouTubeQualityOption> =
            listOf(MAX_AVAILABLE, AUTO) + fallbackResolutionChoices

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

data class YouTubeVideoVariant(
    val height: Int,
    val qualityLabel: String,
    val videoUrl: String,
    val audioUrl: String?,
    val isMuxedProgressive: Boolean,
    val bitrate: Int,
    val isAvc1: Boolean
)

data class ResolvedPlaybackSource(
    val qualityOption: YouTubeQualityOption,
    val resolvedBadge: String,
    val primaryUrl: String,
    val secondaryAudioUrl: String? = null,
    val isAudioOnly: Boolean = false,
    val isHlsManifest: Boolean = false
)

data class ExtractedYouTubeStream(
    val videoId: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val durationSeconds: Long = 0L,
    val videoVariants: List<YouTubeVideoVariant> = emptyList(),
    val bestAudioUrl: String? = null,
    val hlsManifestUrl: String? = null,
    val userAgent: String = WEB_EMBED_USER_AGENT,
    val cookieHeader: String? = null,
    val clientName: String = "IFRAME_NOCOOOKIE",
    val preferHlsOverProgressiveMuxed: Boolean = true,
    val fallbackStreams: List<ExtractedYouTubeStream> = emptyList(),
    val extractedAtMs: Long = System.currentTimeMillis(),
    val isShort: Boolean = false,
    val isLive: Boolean = false
) {
    fun availableQualities(): List<YouTubeQualityOption> = YouTubeQualityOption.entries

    companion object {
        const val WEB_EMBED_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    }
}

/**
 * Lightweight metadata & videoId resolver for Bravo's Zero-403 Embedded YouTube IFrame Player.
 *
 * Raw InnerTube `googlevideo.com` HTTP stream fetching and `HeadlessStreamResolver` have been
 * replaced by the official YouTube IFrame Player API (`youtube-nocookie.com`) inside
 * `BackgroundAwareWebView` with synchronous pre-parse ad stripping and automatic Error 101/150/153
 * direct-watch recovery.
 */
object YouTubeStreamExtractor {

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val streamCache = ConcurrentHashMap<String, ExtractedYouTubeStream>()
    private val failureReasonsByVideo = ConcurrentHashMap<String, String>()
    private const val CACHE_TTL_MS = 30 * 60 * 1000L

    fun getLastFailureReason(videoId: String?): String {
        if (videoId.isNullOrBlank()) return "NONE"
        return failureReasonsByVideo[videoId] ?: "NONE"
    }

    fun recordPlaybackFailureReason(videoId: String, reason: String) {
        val prev = failureReasonsByVideo[videoId]
        failureReasonsByVideo[videoId] = if (prev.isNullOrBlank()) reason else "$prev / $reason"
    }

    fun invalidateCache(videoId: String) {
        streamCache.remove(videoId)
    }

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
        val isShortVideo = item.isShort ||
            item.durationText.equals("SHORT", ignoreCase = true) ||
            item.durationText.equals("SHORTS", ignoreCase = true)
        val isLiveStream = !isShortVideo && (item.isLive || item.durationText.equals("LIVE", ignoreCase = true))
        val stream = ExtractedYouTubeStream(
            videoId = item.videoId,
            title = item.title.ifBlank { "YouTube Video" },
            author = item.channelName.ifBlank { "YouTube" },
            thumbnailUrl = item.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${item.videoId}/hqdefault.jpg" },
            durationSeconds = parseDurationTextToSeconds(item.durationText),
            isShort = isShortVideo,
            isLive = isLiveStream
        )
        streamCache[item.videoId] = stream
        return stream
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

    /**
     * Resolves an [ExtractedYouTubeStream] for [videoId] without raw InnerTube stream calls.
     * Uses cached metadata if available, or queries YouTube's lightweight public oEmbed JSON
     * for title/author metadata and returns immediately.
     */
    suspend fun extractStream(
        videoId: String,
        appContext: Context? = null,
        bypassCache: Boolean = false
    ): ExtractedYouTubeStream? = withContext(Dispatchers.IO) {
        val cleanId = sanitizeVideoId(videoId) ?: return@withContext null

        if (!bypassCache) {
            val cached = streamCache[cleanId]
            if (cached != null && (System.currentTimeMillis() - cached.extractedAtMs) < CACHE_TTL_MS) {
                return@withContext cached
            }
        }

        val defaultThumb = "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg"
        var title = "YouTube Video"
        var author = "YouTube"

        runCatching {
            val oembedUrl = "https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$cleanId&format=json"
            val req = Request.Builder()
                .url(oembedUrl)
                .header("User-Agent", ExtractedYouTubeStream.WEB_EMBED_USER_AGENT)
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    if (body.isNotBlank()) {
                        val json = JSONObject(body)
                        title = json.optString("title").takeIf { it.isNotBlank() } ?: title
                        author = json.optString("author_name").takeIf { it.isNotBlank() } ?: author
                    }
                }
            }
        }

        val stream = ExtractedYouTubeStream(
            videoId = cleanId,
            title = title,
            author = author,
            thumbnailUrl = defaultThumb,
            durationSeconds = 0L
        )
        streamCache[cleanId] = stream
        stream
    }
}
