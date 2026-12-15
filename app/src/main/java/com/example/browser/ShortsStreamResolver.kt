package com.example.browser

import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class ShortStreamKind {
    PROGRESSIVE_MP4,
    MERGED_ADAPTIVE,
    HLS,
    DASH
}

data class ShortPlayableCandidate(
    val kind: ShortStreamKind,
    val videoUrl: String,
    val audioUrl: String? = null,
    val userAgent: String,
    val requestHeaders: Map<String, String> = emptyMap(),
    val clientLabel: String,
    val qualityHeight: Int = 0
)

data class ResolvedShortStream(
    val videoId: String,
    val candidates: List<ShortPlayableCandidate>,
    val resolvedAtMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long = System.currentTimeMillis() + DEFAULT_TTL_MS
) {
    fun isFresh(nowMs: Long = System.currentTimeMillis()): Boolean {
        return candidates.isNotEmpty() && nowMs < expiresAtMs
    }

    companion object {
        const val DEFAULT_TTL_MS: Long = 25 * 60 * 1000L
    }
}

/**
 * Direct InnerTube `/youtubei/v1/player` stream resolver strictly for VidTube Shorts.
 *
 * - Extracts direct playable video+audio URLs (progressive MP4, adaptive H.264/VP9 + AAC/Opus,
 *   HLS manifests, or DASH manifests) using matching client headers and User-Agent per client.
 * - Cascades across multiple InnerTube clients (`ANDROID_VR` -> `IOS` -> `ANDROID` -> `TVHTML5_SIMPLY_EMBEDDED_PLAYER`)
 *   so Shorts reliably resolve to native ExoPlayer streams instead of silently falling back to WebView.
 * - Coalesces concurrent requests per `videoId`, caches resolved URLs until expiry, and proactively
 *   prefetches `currentPage + 1`, `currentPage + 2`, and `currentPage + 3` in the background.
 */
object ShortsStreamResolver {

    private const val PLAYER_ENDPOINT_PRIMARY =
        "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"
    private const val PLAYER_ENDPOINT_GOOGLEAPIS =
        "https://youtubei.googleapis.com/youtubei/v1/player?prettyPrint=false"

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{10,12}$")

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val resolvedCache = ConcurrentHashMap<String, ResolvedShortStream>()
    private val inFlightRequests = ConcurrentHashMap<String, Deferred<ResolvedShortStream?>>()

    private data class ClientProfile(
        val label: String,
        val endpoint: String,
        val clientName: String,
        val clientNameId: String,
        val clientVersion: String,
        val userAgent: String,
        val deviceMake: String? = null,
        val deviceModel: String? = null,
        val osName: String? = null,
        val osVersion: String? = null,
        val androidSdkVersion: Int? = null,
        val isEmbedded: Boolean = false
    )

    private val CLIENT_PROFILES = listOf(
        ClientProfile(
            label = "ANDROID_VR",
            endpoint = PLAYER_ENDPOINT_PRIMARY,
            clientName = "ANDROID_VR",
            clientNameId = "28",
            clientVersion = "1.60.19",
            userAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
            deviceMake = "Oculus",
            deviceModel = "Quest 3",
            osName = "Android",
            osVersion = "12L",
            androidSdkVersion = 32
        ),
        ClientProfile(
            label = "IOS",
            endpoint = PLAYER_ENDPOINT_PRIMARY,
            clientName = "IOS",
            clientNameId = "5",
            clientVersion = "20.10.4",
            userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
            deviceMake = "Apple",
            deviceModel = "iPhone16,2",
            osName = "iPhone",
            osVersion = "18.3.2.22D82"
        ),
        ClientProfile(
            label = "ANDROID",
            endpoint = PLAYER_ENDPOINT_GOOGLEAPIS,
            clientName = "ANDROID",
            clientNameId = "3",
            clientVersion = "19.29.37",
            userAgent = "com.google.android.youtube/19.29.37 (Linux; U; Android 14) gzip",
            osName = "Android",
            osVersion = "14",
            androidSdkVersion = 34
        ),
        ClientProfile(
            label = "TV_EMBED",
            endpoint = PLAYER_ENDPOINT_PRIMARY,
            clientName = "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
            clientNameId = "85",
            clientVersion = "2.0",
            userAgent = "Mozilla/5.0 (ChromiumStylePlatform) Cobalt/Version",
            isEmbedded = true
        )
    )

    fun getCached(videoId: String): ResolvedShortStream? {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return null
        val cached = resolvedCache[cleanId] ?: return null
        if (cached.isFresh()) return cached
        resolvedCache.remove(cleanId, cached)
        return null
    }

    fun invalidate(videoId: String) {
        val cleanId = videoId.trim()
        if (cleanId.isNotEmpty()) {
            resolvedCache.remove(cleanId)
        }
    }

    /**
     * Proactively resolves direct streams for `currentIndex + 1`, `currentIndex + 2`,
     * and `currentIndex + 3` in parallel in the background so upcoming swipes have warm URLs.
     */
    fun prefetchAhead(
        shorts: List<ShortFeedItem>,
        currentIndex: Int,
        scope: CoroutineScope
    ) {
        if (shorts.isEmpty() || currentIndex < 0) return
        for (offset in 1..3) {
            val target = shorts.getOrNull(currentIndex + offset) ?: continue
            val vid = target.videoId.trim()
            if (!VIDEO_ID_REGEX.matches(vid)) continue
            if (getCached(vid) != null || inFlightRequests.containsKey(vid)) continue
            scope.launch(Dispatchers.IO) {
                resolve(vid, forceRefresh = false)
            }
        }
    }

    /**
     * Resolves a direct playable [ResolvedShortStream] for [videoId] using InnerTube `/youtubei/v1/player`.
     * Returns `null` only if every client fails to return a playable direct stream.
     */
    suspend fun resolve(
        videoId: String,
        forceRefresh: Boolean = false
    ): ResolvedShortStream? {
        val cleanId = videoId.trim()
        if (!VIDEO_ID_REGEX.matches(cleanId)) return null

        if (!forceRefresh) {
            getCached(cleanId)?.let { return it }
            inFlightRequests[cleanId]?.let { existing ->
                if (existing.isActive) {
                    return runCatching { existing.await() }.getOrNull()
                }
            }
        } else {
            resolvedCache.remove(cleanId)
        }

        return withContext(Dispatchers.IO) {
            val deferred = async {
                fetchAcrossClients(cleanId)
            }
            val prev = inFlightRequests.putIfAbsent(cleanId, deferred)
            val activeDeferred = if (prev != null && prev.isActive && !forceRefresh) {
                deferred.cancel()
                prev
            } else {
                if (prev != null && forceRefresh) {
                    inFlightRequests[cleanId] = deferred
                }
                deferred
            }

            try {
                val result = activeDeferred.await()
                if (result != null && result.candidates.isNotEmpty()) {
                    resolvedCache[cleanId] = result
                }
                result
            } finally {
                inFlightRequests.remove(cleanId, activeDeferred)
            }
        }
    }

    private fun fetchAcrossClients(videoId: String): ResolvedShortStream? {
        val aggregatedCandidates = ArrayList<ShortPlayableCandidate>(6)
        var earliestExpiryMs = System.currentTimeMillis() + ResolvedShortStream.DEFAULT_TTL_MS

        for (profile in CLIENT_PROFILES) {
            val parsed = runCatching { querySingleClient(videoId, profile) }.getOrNull()
            if (parsed != null && parsed.candidates.isNotEmpty()) {
                for (candidate in parsed.candidates) {
                    if (aggregatedCandidates.none {
                            it.kind == candidate.kind &&
                                it.videoUrl == candidate.videoUrl &&
                                it.audioUrl == candidate.audioUrl
                        }
                    ) {
                        aggregatedCandidates.add(candidate)
                    }
                }
                if (parsed.expiresAtMs < earliestExpiryMs) {
                    earliestExpiryMs = parsed.expiresAtMs
                }
                // Stop cascading as soon as we have at least one direct high-confidence stream
                // plus a backup candidate (or an HLS manifest) to keep resolution ultra-fast.
                val hasStrongPrimary = aggregatedCandidates.any {
                    it.kind == ShortStreamKind.PROGRESSIVE_MP4 ||
                        it.kind == ShortStreamKind.MERGED_ADAPTIVE ||
                        it.kind == ShortStreamKind.HLS
                }
                if (hasStrongPrimary && (aggregatedCandidates.size >= 2 || profile.label == "ANDROID_VR" || profile.label == "IOS")) {
                    break
                }
            }
        }

        if (aggregatedCandidates.isEmpty()) return null
        return ResolvedShortStream(
            videoId = videoId,
            candidates = aggregatedCandidates,
            resolvedAtMs = System.currentTimeMillis(),
            expiresAtMs = earliestExpiryMs
        )
    }

    private fun querySingleClient(
        videoId: String,
        profile: ClientProfile
    ): ResolvedShortStream? {
        val clientJson = JSONObject().apply {
            put("clientName", profile.clientName)
            put("clientVersion", profile.clientVersion)
            put("hl", "en")
            put("gl", "US")
            profile.deviceMake?.let { put("deviceMake", it) }
            profile.deviceModel?.let { put("deviceModel", it) }
            profile.osName?.let { put("osName", it) }
            profile.osVersion?.let { put("osVersion", it) }
            profile.androidSdkVersion?.let { put("androidSdkVersion", it) }
        }
        val contextJson = JSONObject().apply {
            put("client", clientJson)
            if (profile.isEmbedded) {
                put(
                    "thirdParty",
                    JSONObject().apply {
                        put("embedUrl", "https://www.youtube.com/")
                    }
                )
            }
        }
        val payload = JSONObject().apply {
            put("context", contextJson)
            put("videoId", videoId)
            put("contentCheckOk", true)
            put("racyCheckOk", true)
        }

        val reqBuilder = Request.Builder()
            .url(profile.endpoint)
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .header("User-Agent", profile.userAgent)
            .header("X-YouTube-Client-Name", profile.clientNameId)
            .header("X-YouTube-Client-Version", profile.clientVersion)
            .header("Content-Type", "application/json")
            .header("Accept", "*/*")
            .header("Accept-Language", "en-US,en;q=0.9")

        if (profile.isEmbedded) {
            reqBuilder.header("Origin", "https://www.youtube.com")
            reqBuilder.header("Referer", "https://www.youtube.com/")
        }

        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val rawBody = resp.body?.string().orEmpty()
            if (rawBody.isBlank()) return null

            val root = JSONObject(rawBody)
            val playability = root.optJSONObject("playabilityStatus")
            val status = playability?.optString("status").orEmpty()
            if (!status.equals("OK", ignoreCase = true)) {
                return null
            }

            val streamingData = root.optJSONObject("streamingData") ?: return null
            val mediaHeaders = buildMap {
                put("User-Agent", profile.userAgent)
                if (profile.isEmbedded) {
                    put("Origin", "https://www.youtube.com")
                    put("Referer", "https://www.youtube.com/")
                }
            }

            val candidates = extractCandidatesFromStreamingData(
                streamingData = streamingData,
                profile = profile,
                mediaHeaders = mediaHeaders
            )
            if (candidates.isEmpty()) return null

            val nowMs = System.currentTimeMillis()
            val expiresInSec = streamingData.optString("expiresInSeconds").toLongOrNull()
            val urlExpireMs = candidates.firstNotNullOfOrNull { parseUrlExpireEpochMs(it.videoUrl) }
            val computedExpiryMs = when {
                urlExpireMs != null && urlExpireMs > nowMs + 60_000L -> urlExpireMs - 180_000L
                expiresInSec != null && expiresInSec > 300L -> nowMs + ((expiresInSec - 180L) * 1000L)
                else -> nowMs + ResolvedShortStream.DEFAULT_TTL_MS
            }.coerceAtLeast(nowMs + 120_000L)

            return ResolvedShortStream(
                videoId = videoId,
                candidates = candidates,
                resolvedAtMs = nowMs,
                expiresAtMs = computedExpiryMs
            )
        }
    }

    private data class ParsedFormat(
        val url: String,
        val mimeType: String,
        val width: Int,
        val height: Int,
        val bitrate: Int,
        val itag: Int,
        val hasAudio: Boolean,
        val hasVideo: Boolean,
        val isAvc1: Boolean,
        val isVp9: Boolean,
        val isMp4Audio: Boolean,
        val isOpusAudio: Boolean
    ) {
        val shortEdge: Int
            get() = when {
                width > 0 && height > 0 -> minOf(width, height)
                height > 0 -> height
                else -> width
            }
    }

    private fun extractCandidatesFromStreamingData(
        streamingData: JSONObject,
        profile: ClientProfile,
        mediaHeaders: Map<String, String>
    ): List<ShortPlayableCandidate> {
        val progressiveList = parseFormatArray(streamingData.optJSONArray("formats"))
            .filter { it.hasVideo && it.hasAudio }
        val adaptiveList = parseFormatArray(streamingData.optJSONArray("adaptiveFormats"))

        val videoStreams = adaptiveList.filter { it.hasVideo && !it.hasAudio }
        val audioStreams = adaptiveList.filter { it.hasAudio && !it.hasVideo }

        val hlsManifestUrl = streamingData.optString("hlsManifestUrl")
            .trim()
            .takeIf { it.startsWith("http://") || it.startsWith("https://") }
        val dashManifestUrl = streamingData.optString("dashManifestUrl")
            .trim()
            .takeIf { it.startsWith("http://") || it.startsWith("https://") }

        val result = ArrayList<ShortPlayableCandidate>(5)

        // 1. Progressive HD MP4 (>= 720 short edge, e.g., itag 22): 1-socket instant startup + crisp quality
        val hdProgressive = progressiveList
            .filter { it.shortEdge >= 720 }
            .maxByOrNull { it.shortEdge * 10_000 + it.bitrate }
        if (hdProgressive != null) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.PROGRESSIVE_MP4,
                    videoUrl = hdProgressive.url,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = hdProgressive.shortEdge
                )
            )
        }

        // 2. Crisp Adaptive H.264 (`avc1`, 480p-720p ideal for instant vertical Shorts decode) + AAC/M4A audio
        val bestAvcVideo = pickIdealAdaptiveVideo(videoStreams.filter { it.isAvc1 })
        val bestMp4Audio = audioStreams
            .filter { it.isMp4Audio }
            .maxByOrNull { it.bitrate }
            ?: audioStreams.maxByOrNull { it.bitrate }
        if (bestAvcVideo != null && bestMp4Audio != null) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.MERGED_ADAPTIVE,
                    videoUrl = bestAvcVideo.url,
                    audioUrl = bestMp4Audio.url,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = bestAvcVideo.shortEdge
                )
            )
        }

        // 3. Adaptive HLS manifest (e.g., IOS client returns muxed adaptive HLS)
        if (hlsManifestUrl != null) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.HLS,
                    videoUrl = hlsManifestUrl,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = 720
                )
            )
        }

        // 4. Universal Progressive MP4 (e.g., itag 18, 360p) — ultra-fast fallback
        val sdProgressive = progressiveList
            .filter { it != hdProgressive }
            .maxByOrNull { it.shortEdge * 10_000 + it.bitrate }
        if (sdProgressive != null) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.PROGRESSIVE_MP4,
                    videoUrl = sdProgressive.url,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = sdProgressive.shortEdge
                )
            )
        }

        // 5. Adaptive VP9 + Opus/M4A pair if H.264 wasn't available
        val bestVp9Video = pickIdealAdaptiveVideo(videoStreams.filter { it.isVp9 })
        val bestAnyAudio = audioStreams
            .filter { it.isOpusAudio || it.isMp4Audio }
            .maxByOrNull { it.bitrate }
            ?: audioStreams.maxByOrNull { it.bitrate }
        if (bestVp9Video != null && bestAnyAudio != null && bestVp9Video != bestAvcVideo) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.MERGED_ADAPTIVE,
                    videoUrl = bestVp9Video.url,
                    audioUrl = bestAnyAudio.url,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = bestVp9Video.shortEdge
                )
            )
        }

        // 6. Adaptive DASH manifest
        if (dashManifestUrl != null) {
            result.add(
                ShortPlayableCandidate(
                    kind = ShortStreamKind.DASH,
                    videoUrl = dashManifestUrl,
                    userAgent = profile.userAgent,
                    requestHeaders = mediaHeaders,
                    clientLabel = profile.label,
                    qualityHeight = 720
                )
            )
        }

        return result
    }

    /**
     * Picks the ideal vertical Shorts video stream:
     * targets 720p (short edge 480..720) for crisp visuals + fast initial segment download,
     * falling back to 1080p or 360p cleanly without picking slow 4K streams.
     */
    private fun pickIdealAdaptiveVideo(candidates: List<ParsedFormat>): ParsedFormat? {
        if (candidates.isEmpty()) return null
        val sweetSpot = candidates.filter { it.shortEdge in 480..720 }
        if (sweetSpot.isNotEmpty()) {
            return sweetSpot.maxByOrNull { it.shortEdge * 10_000 + it.bitrate }
        }
        val upTo1080 = candidates.filter { it.shortEdge in 360..1080 }
        if (upTo1080.isNotEmpty()) {
            return upTo1080.minByOrNull { kotlin.math.abs(it.shortEdge - 720) }
        }
        return candidates.minByOrNull { kotlin.math.abs(it.shortEdge - 720) }
    }

    private fun parseFormatArray(array: JSONArray?): List<ParsedFormat> {
        if (array == null || array.length() == 0) return emptyList()
        val parsed = ArrayList<ParsedFormat>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val directUrl = obj.optString("url").trim()
            if (!directUrl.startsWith("http://") && !directUrl.startsWith("https://")) {
                // Skip cipher-only entries (`signatureCipher`) that require JS deciphering
                continue
            }
            val mimeType = obj.optString("mimeType").lowercase()
            val width = obj.optInt("width", 0)
            val height = obj.optInt("height", 0)
            val bitrate = obj.optInt("bitrate", obj.optInt("averageBitrate", 0))
            val itag = obj.optInt("itag", 0)
            val hasVideo = mimeType.startsWith("video/") || (width > 0 && height > 0)
            val hasAudio = mimeType.startsWith("audio/") ||
                obj.has("audioQuality") ||
                obj.optInt("audioChannels", 0) > 0 ||
                (hasVideo && (mimeType.contains("mp4a") || mimeType.contains("opus") || itag == 18 || itag == 22))

            parsed.add(
                ParsedFormat(
                    url = directUrl,
                    mimeType = mimeType,
                    width = width,
                    height = height,
                    bitrate = bitrate,
                    itag = itag,
                    hasAudio = hasAudio,
                    hasVideo = hasVideo,
                    isAvc1 = mimeType.contains("avc1"),
                    isVp9 = mimeType.contains("vp9") || mimeType.contains("vp09"),
                    isMp4Audio = mimeType.contains("audio/mp4") || mimeType.contains("mp4a"),
                    isOpusAudio = mimeType.contains("opus")
                )
            )
        }
        return parsed
    }

    private fun parseUrlExpireEpochMs(url: String): Long? {
        return runCatching {
            val expireStr = Uri.parse(url).getQueryParameter("expire") ?: return null
            val epochSec = expireStr.toLongOrNull() ?: return null
            if (epochSec > 1_600_000_000L) epochSec * 1000L else null
        }.getOrNull()
    }
}
