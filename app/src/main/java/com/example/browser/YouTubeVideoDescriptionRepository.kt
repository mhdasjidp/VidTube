package com.example.browser

import android.net.Uri
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

data class VideoDescriptionLink(
    val startIndex: Int,
    val endIndex: Int,
    val url: String
)

data class VideoDescriptionTimestamp(
    val startIndex: Int,
    val endIndex: Int,
    val seconds: Long
)

data class VideoDescriptionData(
    val videoId: String,
    val fullText: String,
    val links: List<VideoDescriptionLink> = emptyList(),
    val timestamps: List<VideoDescriptionTimestamp> = emptyList(),
    val publishDateText: String = "",
    val viewCountText: String = ""
)

/**
 * Lightweight, non-blocking fetcher for full YouTube video descriptions (including structured
 * links, clickable timestamps, upload date, and exact view counts) via YouTube Innertube API.
 * Uses short timeouts, cancellation on video switch, and bounded in-memory caching so video
 * playback is never affected.
 */
object YouTubeVideoDescriptionRepository {

    private const val NEXT_ENDPOINT = "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val PLAYER_ENDPOINT = "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"
    private const val WEB_CLIENT_VERSION = "2.20250214.01.00"
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
    private const val CACHE_TTL_MS = 15L * 60L * 1000L
    private const val MAX_CACHE_ENTRIES = 150

    private val VALID_VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")
    private val URL_REGEX = Regex("""https?://[^\s<>"'\[\]{}|\\^`]+""", RegexOption.IGNORE_CASE)
    private val TIMESTAMP_REGEX = Regex("""(?<![:\d])(?:(\d{1,2}):)?([0-5]?\d):([0-5]\d)(?![:\d])""")
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private data class CacheEntry(
        val data: VideoDescriptionData,
        val fetchedAtMs: Long
    ) {
        fun isFresh(nowMs: Long): Boolean = (nowMs - fetchedAtMs) < CACHE_TTL_MS
    }

    private val cache = ConcurrentHashMap<String, CacheEntry>()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
    }

    fun getCachedDescription(videoId: String): VideoDescriptionData? {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return null
        val entry = cache[cleanId] ?: return null
        return if (entry.isFresh(System.currentTimeMillis())) entry.data else null
    }

    suspend fun fetchDescription(videoId: String): VideoDescriptionData? {
        val cleanId = videoId.trim()
        if (!VALID_VIDEO_ID_REGEX.matches(cleanId)) return null

        val nowMs = System.currentTimeMillis()
        cache[cleanId]?.takeIf { it.isFresh(nowMs) }?.let { cached ->
            return cached.data
        }

        return withContext(Dispatchers.IO) {
            try {
                var parsed = fetchFromNextEndpoint(cleanId)
                if (parsed == null || parsed.fullText.isBlank()) {
                    val fallbackText = fetchShortDescriptionFromPlayerEndpoint(cleanId)
                    if (!fallbackText.isNullOrBlank()) {
                        parsed = buildEnrichedDescription(
                            videoId = cleanId,
                            rawText = fallbackText,
                            structuredLinks = emptyList(),
                            structuredTimestamps = emptyList(),
                            publishDateText = parsed?.publishDateText.orEmpty(),
                            viewCountText = parsed?.viewCountText.orEmpty()
                        )
                    }
                }
                if (parsed != null) {
                    putCache(cleanId, parsed)
                }
                parsed
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                null
            }
        }
    }

    private suspend fun fetchFromNextEndpoint(videoId: String): VideoDescriptionData? {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("videoId", videoId)
        }
        val root = postJson(NEXT_ENDPOINT, payload) ?: return null

        var bestText = ""
        var bestLinks = emptyList<VideoDescriptionLink>()
        var bestTimestamps = emptyList<VideoDescriptionTimestamp>()
        var publishDateText = ""
        var viewCountText = ""

        fun applyAttributedText(attributed: JSONObject) {
            val content = attributed.optString("content", "")
            if (content.length <= bestText.length) return
            val links = mutableListOf<VideoDescriptionLink>()
            val timestamps = mutableListOf<VideoDescriptionTimestamp>()
            val commandRuns = attributed.optJSONArray("commandRuns")
            if (commandRuns != null) {
                for (i in 0 until commandRuns.length()) {
                    val run = commandRuns.optJSONObject(i) ?: continue
                    val start = run.optInt("startIndex", -1)
                    val length = run.optInt("length", 0)
                    val end = start + length
                    if (start < 0 || length <= 0 || end > content.length) continue
                    val cmd = run.optJSONObject("onTap")?.optJSONObject("innertubeCommand") ?: continue
                    extractEndpointAction(cmd, start, end, links, timestamps)
                }
            }
            bestText = content
            bestLinks = links
            bestTimestamps = timestamps
        }

        fun applyLegacyRuns(descriptionObj: JSONObject) {
            val runs = descriptionObj.optJSONArray("runs") ?: return
            val sb = StringBuilder()
            val links = mutableListOf<VideoDescriptionLink>()
            val timestamps = mutableListOf<VideoDescriptionTimestamp>()
            for (i in 0 until runs.length()) {
                val run = runs.optJSONObject(i) ?: continue
                val text = run.optString("text", "")
                if (text.isEmpty()) continue
                val start = sb.length
                sb.append(text)
                val end = sb.length
                val nav = run.optJSONObject("navigationEndpoint")
                if (nav != null) {
                    extractEndpointAction(nav, start, end, links, timestamps)
                }
            }
            val built = sb.toString()
            if (built.length > bestText.length) {
                bestText = built
                bestLinks = links
                bestTimestamps = timestamps
            }
        }

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 28) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("videoPrimaryInfoRenderer")?.let { primary ->
                        if (publishDateText.isBlank()) {
                            publishDateText = extractSimpleOrRunsText(primary.optJSONObject("dateText"))
                        }
                        if (viewCountText.isBlank()) {
                            val vcRenderer = primary.optJSONObject("viewCount")
                                ?.optJSONObject("videoViewCountRenderer")
                            viewCountText = extractSimpleOrRunsText(vcRenderer?.optJSONObject("viewCount"))
                        }
                    }

                    node.optJSONObject("videoDescriptionHeaderRenderer")?.let { header ->
                        if (publishDateText.isBlank()) {
                            publishDateText = extractSimpleOrRunsText(header.optJSONObject("publishDate"))
                        }
                        if (viewCountText.isBlank()) {
                            viewCountText = extractSimpleOrRunsText(header.optJSONObject("views"))
                        }
                    }

                    node.optJSONObject("videoSecondaryInfoRenderer")?.let { secondary ->
                        secondary.optJSONObject("attributedDescription")?.let { applyAttributedText(it) }
                        secondary.optJSONObject("description")?.let { applyLegacyRuns(it) }
                    }

                    node.optJSONObject("expandableVideoDescriptionBodyRenderer")?.let { body ->
                        body.optJSONObject("attributedDescriptionBodyText")?.let { applyAttributedText(it) }
                        body.optJSONObject("descriptionBodyText")?.let { applyLegacyRuns(it) }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        walk(node.opt(key), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root, 0)

        return buildEnrichedDescription(
            videoId = videoId,
            rawText = bestText,
            structuredLinks = bestLinks,
            structuredTimestamps = bestTimestamps,
            publishDateText = publishDateText,
            viewCountText = viewCountText
        )
    }

    private suspend fun fetchShortDescriptionFromPlayerEndpoint(videoId: String): String? {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("videoId", videoId)
        }
        val root = postJson(PLAYER_ENDPOINT, payload) ?: return null
        return root.optJSONObject("videoDetails")
            ?.optString("shortDescription", "")
            ?.takeIf { it.isNotBlank() }
    }

    private fun extractEndpointAction(
        command: JSONObject,
        start: Int,
        end: Int,
        links: MutableList<VideoDescriptionLink>,
        timestamps: MutableList<VideoDescriptionTimestamp>
    ) {
        val watchEndpoint = command.optJSONObject("watchEndpoint")
        if (watchEndpoint != null) {
            if (watchEndpoint.has("startTimeSeconds")) {
                val sec = watchEndpoint.optLong("startTimeSeconds", -1L)
                if (sec >= 0L) {
                    timestamps.add(VideoDescriptionTimestamp(start, end, sec))
                    return
                }
            }
            val linkedVideoId = watchEndpoint.optString("videoId", "").trim()
            if (linkedVideoId.isNotEmpty()) {
                val sec = watchEndpoint.optLong("startTimeSeconds", -1L)
                val url = if (sec > 0L) {
                    "https://www.youtube.com/watch?v=$linkedVideoId&t=${sec}s"
                } else {
                    "https://www.youtube.com/watch?v=$linkedVideoId"
                }
                links.add(VideoDescriptionLink(start, end, url))
                return
            }
        }

        val urlEndpoint = command.optJSONObject("urlEndpoint")
        if (urlEndpoint != null) {
            val rawUrl = urlEndpoint.optString("url", "").trim()
            val resolved = unwrapAndSanitizeUrl(rawUrl)
            if (resolved != null) {
                links.add(VideoDescriptionLink(start, end, resolved))
                return
            }
        }

        val browseEndpoint = command.optJSONObject("browseEndpoint")
        if (browseEndpoint != null) {
            val canonical = browseEndpoint.optString("canonicalBaseUrl", "").trim()
            if (canonical.startsWith("/")) {
                links.add(VideoDescriptionLink(start, end, "https://www.youtube.com$canonical"))
                return
            }
        }
    }

    private fun buildEnrichedDescription(
        videoId: String,
        rawText: String,
        structuredLinks: List<VideoDescriptionLink>,
        structuredTimestamps: List<VideoDescriptionTimestamp>,
        publishDateText: String,
        viewCountText: String
    ): VideoDescriptionData {
        val text = rawText.trimEnd()
        if (text.isEmpty()) {
            return VideoDescriptionData(
                videoId = videoId,
                fullText = "",
                publishDateText = publishDateText.trim(),
                viewCountText = viewCountText.trim()
            )
        }

        val occupied = mutableListOf<IntRange>()
        val finalLinks = mutableListOf<VideoDescriptionLink>()
        val finalTimestamps = mutableListOf<VideoDescriptionTimestamp>()

        fun overlaps(start: Int, end: Int): Boolean {
            return occupied.any { range -> start < range.last && end > range.first }
        }

        // 1. Add structured timestamps first (highest precision)
        structuredTimestamps
            .filter { it.startIndex >= 0 && it.endIndex > it.startIndex && it.endIndex <= text.length && it.seconds >= 0L }
            .sortedBy { it.startIndex }
            .forEach { ts ->
                if (!overlaps(ts.startIndex, ts.endIndex)) {
                    occupied.add(ts.startIndex..ts.endIndex)
                    finalTimestamps.add(ts)
                }
            }

        // 2. Add structured links
        structuredLinks
            .filter { it.startIndex >= 0 && it.endIndex > it.startIndex && it.endIndex <= text.length }
            .sortedBy { it.startIndex }
            .forEach { link ->
                val cleanUrl = unwrapAndSanitizeUrl(link.url) ?: return@forEach
                if (!overlaps(link.startIndex, link.endIndex)) {
                    occupied.add(link.startIndex..link.endIndex)
                    finalLinks.add(link.copy(url = cleanUrl))
                }
            }

        // 3. Regex scan for any plain-text URLs not already linked
        URL_REGEX.findAll(text).forEach { match ->
            var end = match.range.last + 1
            while (end > match.range.first && text[end - 1] in charArrayOf('.', ',', ';', '!', '?', ')', ']', ':')) {
                end--
            }
            val start = match.range.first
            if (end > start && !overlaps(start, end)) {
                val candidate = unwrapAndSanitizeUrl(text.substring(start, end))
                if (candidate != null) {
                    occupied.add(start..end)
                    finalLinks.add(VideoDescriptionLink(start, end, candidate))
                }
            }
        }

        // 4. Regex scan for any plain-text timestamps (e.g. 0:00, 1:23, 1:05:42)
        TIMESTAMP_REGEX.findAll(text).forEach { match ->
            val start = match.range.first
            val end = match.range.last + 1
            if (!overlaps(start, end)) {
                val hours = match.groupValues[1].toLongOrNull() ?: 0L
                val minutes = match.groupValues[2].toLongOrNull() ?: 0L
                val seconds = match.groupValues[3].toLongOrNull() ?: 0L
                val totalSeconds = hours * 3600L + minutes * 60L + seconds
                if (totalSeconds >= 0L) {
                    occupied.add(start..end)
                    finalTimestamps.add(VideoDescriptionTimestamp(start, end, totalSeconds))
                }
            }
        }

        return VideoDescriptionData(
            videoId = videoId,
            fullText = text,
            links = finalLinks.sortedBy { it.startIndex },
            timestamps = finalTimestamps.sortedBy { it.startIndex },
            publishDateText = publishDateText.trim(),
            viewCountText = viewCountText.trim()
        )
    }

    private fun unwrapAndSanitizeUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        val candidate = if (trimmed.startsWith("/redirect?", ignoreCase = true)) {
            "https://www.youtube.com$trimmed"
        } else if (trimmed.startsWith("/")) {
            "https://www.youtube.com$trimmed"
        } else {
            trimmed
        }
        val unwrapped = runCatching {
            val parsed = Uri.parse(candidate)
            val host = parsed.host?.lowercase().orEmpty()
            if ((host == "www.youtube.com" || host == "youtube.com" || host == "m.youtube.com") &&
                parsed.path == "/redirect"
            ) {
                parsed.getQueryParameter("q")?.trim().takeIf { !it.isNullOrBlank() } ?: candidate
            } else {
                candidate
            }
        }.getOrDefault(candidate)

        val lower = unwrapped.lowercase()
        return if (lower.startsWith("https://") || lower.startsWith("http://")) {
            unwrapped
        } else {
            null
        }
    }

    private fun extractSimpleOrRunsText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText", "").trim()
        if (simple.isNotEmpty()) return simple
        val runs = obj.optJSONArray("runs") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text", "").orEmpty())
        }
        return sb.toString().trim()
    }

    private fun buildWebContextJson(): JSONObject {
        return JSONObject().apply {
            put(
                "client",
                JSONObject().apply {
                    put("clientName", "WEB")
                    put("clientVersion", WEB_CLIENT_VERSION)
                    put("hl", "en")
                    put("gl", "US")
                }
            )
        }
    }

    private suspend fun postJson(url: String, payload: JSONObject): JSONObject? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .header("Origin", "https://www.youtube.com")
            .header("Referer", "https://www.youtube.com/")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = httpClient.newCall(request)
        return executeCancellable(call)?.use { response ->
            if (!response.isSuccessful) return@use null
            val body = response.body?.string().orEmpty().trim()
            if (body.isEmpty()) return@use null
            runCatching { JSONObject(body) }.getOrNull()
        }
    }

    private fun putCache(videoId: String, data: VideoDescriptionData) {
        if (cache.size >= MAX_CACHE_ENTRIES) {
            val nowMs = System.currentTimeMillis()
            val iterator = cache.entries.iterator()
            while (iterator.hasNext()) {
                if (!iterator.next().value.isFresh(nowMs)) {
                    iterator.remove()
                }
            }
            if (cache.size >= MAX_CACHE_ENTRIES) {
                cache.clear()
            }
        }
        cache[videoId] = CacheEntry(data = data, fetchedAtMs = System.currentTimeMillis())
    }

    private suspend fun executeCancellable(call: Call): Response? =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                runCatching { call.cancel() }
            }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) {
                        continuation.resume(null)
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isActive) {
                        continuation.resume(response)
                    } else {
                        runCatching { response.close() }
                    }
                }
            })
        }
}
