package com.example.browser

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class VideoFeedCategory(
    val label: String,
    val browseId: String? = null,
    val defaultQuery: String,
    val isShortsOnly: Boolean = false
) {
    SHORTS(
        label = "Shorts",
        browseId = null,
        defaultQuery = "trending viral shorts #shorts",
        isShortsOnly = true
    ),
    ALL(
        label = "All",
        browseId = "FEtrending",
        defaultQuery = "trending popular videos today"
    ),
    TRENDING(
        label = "Trending",
        browseId = "FEtrending",
        defaultQuery = "top trending videos worldwide"
    ),
    MUSIC(
        label = "Music",
        browseId = null,
        defaultQuery = "official music video trending hits"
    ),
    GAMING(
        label = "Gaming",
        browseId = null,
        defaultQuery = "gaming gameplay highlights trailers"
    ),
    NEWS(
        label = "News",
        browseId = null,
        defaultQuery = "breaking news headlines today"
    ),
    TECH(
        label = "Tech",
        browseId = null,
        defaultQuery = "technology smartphone review gadgets"
    ),
    EDUCATION(
        label = "Education",
        browseId = null,
        defaultQuery = "science documentary history explained"
    )
}

data class VideoFeedItem(
    val videoId: String,
    val title: String,
    val channelName: String,
    val channelAvatarUrl: String,
    val thumbnailUrl: String,
    val durationText: String,
    val viewCountText: String,
    val publishedTimeText: String,
    val isShort: Boolean = false
)

data class VideoFeedPage(
    val items: List<VideoFeedItem>,
    val continuationToken: String? = null
)

/**
 * Pure-Kotlin InnerTube Feed, Search & Related-Videos Service (`YouTubeFeedRepository.kt`).
 *
 * Queries `youtubei/v1/browse`, `youtubei/v1/search`, and `youtubei/v1/next` asynchronously on
 * [Dispatchers.IO] using [OkHttpClient] and [JSONObject] without any third-party wrapper library.
 */
object YouTubeFeedRepository {

    private const val BROWSE_ENDPOINT =
        "https://youtubei.googleapis.com/youtubei/v1/browse?prettyPrint=false"
    private const val SEARCH_ENDPOINT =
        "https://youtubei.googleapis.com/youtubei/v1/search?prettyPrint=false"
    private const val NEXT_ENDPOINT =
        "https://youtubei.googleapis.com/youtubei/v1/next?prettyPrint=false"

    private const val WEB_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    private const val WEB_CLIENT_VERSION = "2.20241126.01.00"

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private data class CachedPage(
        val page: VideoFeedPage,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val feedCache = ConcurrentHashMap<String, CachedPage>()
    private val relatedCache = ConcurrentHashMap<String, List<VideoFeedItem>>()
    private const val CACHE_TTL_MS = 8 * 60 * 1000L

    /**
     * Fetches the feed for [category] or custom [searchQuery].
     *
     * - For `ALL` / `TRENDING` with no custom search query, attempts `youtubei/v1/browse` (`FEtrending`)
     *   first and automatically falls back to `youtubei/v1/search` if YouTube returns an empty
     *   unauthenticated browse payload—guaranteeing the Videos feed never renders a blank screen.
     * - Supports infinite-scroll pagination via [continuationToken] and cache bypass via [forceRefresh].
     */
    suspend fun fetchFeed(
        category: VideoFeedCategory,
        searchQuery: String = "",
        continuationToken: String? = null,
        forceRefresh: Boolean = false
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanQuery = searchQuery.trim()
            val cacheKey = if (cleanQuery.isNotEmpty()) {
                "search:${cleanQuery.lowercase()}"
            } else {
                "cat:${category.name}"
            }

            if (!forceRefresh && continuationToken == null) {
                feedCache[cacheKey]?.let { cached ->
                    if (System.currentTimeMillis() - cached.timestampMs < CACHE_TTL_MS &&
                        cached.page.items.isNotEmpty()
                    ) {
                        return@runCatching cached.page
                    }
                }
            }

            val page: VideoFeedPage = when {
                // 1. Continuation pagination request
                !continuationToken.isNullOrBlank() -> {
                    val searchContPage = executeSearchRequest(
                        query = null,
                        continuationToken = continuationToken,
                        isShortsFilter = category.isShortsOnly && cleanQuery.isEmpty()
                    )
                    if (searchContPage.items.isNotEmpty()) {
                        searchContPage
                    } else {
                        executeBrowseRequest(
                            browseId = null,
                            continuationToken = continuationToken
                        )
                    }
                }

                // 2. Explicit user search query
                cleanQuery.isNotEmpty() -> {
                    executeSearchRequest(
                        query = cleanQuery,
                        continuationToken = null,
                        isShortsFilter = false
                    )
                }

                // 3. Home / "All" or "Trending" browse with automatic search fallback
                category.browseId != null -> {
                    val browsePage = runCatching {
                        executeBrowseRequest(browseId = category.browseId, continuationToken = null)
                    }.getOrNull()

                    if (browsePage != null && browsePage.items.size >= 4) {
                        browsePage
                    } else {
                        executeSearchRequest(
                            query = category.defaultQuery,
                            continuationToken = null,
                            isShortsFilter = false
                        )
                    }
                }

                // 4. Category chip filter (Shorts, Music, Gaming, News, Tech, Education)
                else -> {
                    executeSearchRequest(
                        query = category.defaultQuery,
                        continuationToken = null,
                        isShortsFilter = category.isShortsOnly
                    )
                }
            }

            if (continuationToken == null && page.items.isNotEmpty()) {
                feedCache[cacheKey] = CachedPage(page)
            }
            page
        }
    }

    /**
     * Fetches related / "Up Next" videos for [videoId] via `youtubei/v1/next`,
     * with an automatic fallback to `youtubei/v1/search` using [fallbackTitle]
     * so the native Watch View always has a rich "Up Next" list underneath the player.
     */
    suspend fun fetchRelatedVideos(
        videoId: String,
        fallbackTitle: String = "",
        fallbackChannel: String = ""
    ): List<VideoFeedItem> = withContext(Dispatchers.IO) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return@withContext emptyList()

        relatedCache[cleanId]?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }

        val fromNext = runCatching {
            executeNextRequest(cleanId)
        }.getOrDefault(emptyList())
            .filter { it.videoId != cleanId }

        if (fromNext.size >= 3) {
            relatedCache[cleanId] = fromNext
            return@withContext fromNext
        }

        val fallbackQuery = buildString {
            if (fallbackTitle.isNotBlank()) append(fallbackTitle.take(48))
            if (fallbackChannel.isNotBlank()) {
                if (isNotEmpty()) append(' ')
                append(fallbackChannel.take(24))
            }
        }.ifBlank { "trending videos" }

        val fromSearch = runCatching {
            executeSearchRequest(
                query = fallbackQuery,
                continuationToken = null,
                isShortsFilter = false
            ).items
        }.getOrDefault(emptyList())
            .filter { it.videoId != cleanId }

        val combined = (fromNext + fromSearch).distinctBy { it.videoId }
        if (combined.isNotEmpty()) {
            relatedCache[cleanId] = combined
        }
        combined
    }

    private fun buildWebContextJson(): JSONObject {
        val country = Locale.getDefault().country.takeIf { it.length == 2 } ?: "IN"
        val clientJson = JSONObject().apply {
            put("clientName", "WEB")
            put("clientVersion", WEB_CLIENT_VERSION)
            put("hl", "en")
            put("gl", country)
            put("utcOffsetMinutes", 0)
        }
        return JSONObject().apply {
            put("client", clientJson)
        }
    }

    private fun executeBrowseRequest(
        browseId: String?,
        continuationToken: String?
    ): VideoFeedPage {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            if (!browseId.isNullOrBlank()) {
                put("browseId", browseId)
            }
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            }
        }
        val root = postInnerTubeJson(BROWSE_ENDPOINT, payload) ?: return VideoFeedPage(emptyList(), null)
        return parseVideoFeedPageFromJson(root)
    }

    private fun executeSearchRequest(
        query: String?,
        continuationToken: String?,
        isShortsFilter: Boolean
    ): VideoFeedPage {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            if (!query.isNullOrBlank()) {
                put("query", query)
            }
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            }
        }
        val root = postInnerTubeJson(SEARCH_ENDPOINT, payload) ?: return VideoFeedPage(emptyList(), null)
        val parsed = parseVideoFeedPageFromJson(root)
        if (!isShortsFilter) return parsed

        val markedItems = parsed.items.map { item ->
            if (item.durationText.length <= 5 && item.durationText.startsWith("0:")) {
                item.copy(isShort = true)
            } else {
                item
            }
        }
        return parsed.copy(items = markedItems)
    }

    private fun executeNextRequest(videoId: String): List<VideoFeedItem> {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("videoId", videoId)
        }
        val root = postInnerTubeJson(NEXT_ENDPOINT, payload) ?: return emptyList()
        return parseVideoFeedPageFromJson(root).items
    }

    private fun postInnerTubeJson(endpoint: String, payload: JSONObject): JSONObject? {
        val request = Request.Builder()
            .url(endpoint)
            .header("User-Agent", WEB_USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("X-YouTube-Client-Name", "1")
            .header("X-YouTube-Client-Version", WEB_CLIENT_VERSION)
            .header("Origin", "https://www.youtube.com")
            .header("Referer", "https://www.youtube.com/")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val raw = response.body?.string().orEmpty()
            if (raw.isBlank()) return null
            return runCatching { JSONObject(raw) }.getOrNull()
        }
    }

    /**
     * Walks the InnerTube response tree to extract all `videoRenderer`, `compactVideoRenderer`,
     * `gridVideoRenderer`, `reelItemRenderer`, and `lockupViewModel` nodes along with the next
     * continuation token.
     */
    internal fun parseVideoFeedPageFromJson(root: JSONObject): VideoFeedPage {
        val collected = LinkedHashMap<String, VideoFeedItem>()
        var continuationToken: String? = null

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 28 || collected.size >= 80) return
            when (node) {
                is JSONObject -> {
                    // 1. Standard video renderers
                    node.optJSONObject("videoRenderer")?.let { vr ->
                        parseStandardVideoRenderer(vr, isShortDefault = false)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }
                    node.optJSONObject("compactVideoRenderer")?.let { cvr ->
                        parseStandardVideoRenderer(cvr, isShortDefault = false)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }
                    node.optJSONObject("gridVideoRenderer")?.let { gvr ->
                        parseStandardVideoRenderer(gvr, isShortDefault = false)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }
                    // 2. Shorts / Reel item renderer
                    node.optJSONObject("reelItemRenderer")?.let { rir ->
                        parseReelItemRenderer(rir)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }
                    // 3. Modern YouTube lockupViewModel (used in newer browse/next responses)
                    node.optJSONObject("lockupViewModel")?.let { lvm ->
                        parseLockupViewModel(lvm)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }

                    // 4. Continuation token extraction
                    if (continuationToken == null) {
                        node.optJSONObject("continuationItemRenderer")
                            ?.optJSONObject("continuationEndpoint")
                            ?.optJSONObject("continuationCommand")
                            ?.optString("token")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { continuationToken = it }

                        node.optJSONObject("nextContinuationData")
                            ?.optString("continuation")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { continuationToken = it }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key == "videoRenderer" ||
                            key == "compactVideoRenderer" ||
                            key == "gridVideoRenderer" ||
                            key == "reelItemRenderer" ||
                            key == "lockupViewModel"
                        ) {
                            continue
                        }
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
        return VideoFeedPage(
            items = collected.values.toList(),
            continuationToken = continuationToken
        )
    }

    private fun parseStandardVideoRenderer(
        renderer: JSONObject,
        isShortDefault: Boolean
    ): VideoFeedItem? {
        val videoId = renderer.optString("videoId").trim()
        if (videoId.length !in 10..12) return null

        val title = extractText(renderer.optJSONObject("title"))
            .ifBlank { extractText(renderer.optJSONObject("headline")) }
            .trim()
        if (title.isBlank()) return null

        val channelName = extractText(renderer.optJSONObject("ownerText"))
            .ifBlank { extractText(renderer.optJSONObject("longBylineText")) }
            .ifBlank { extractText(renderer.optJSONObject("shortBylineText")) }
            .ifBlank { "YouTube Channel" }

        val channelAvatarUrl = extractChannelAvatarUrl(renderer)
        val thumbnailUrl = extractBestThumbnailUrl(renderer.optJSONObject("thumbnail"), videoId)

        var isShort = isShortDefault
        val navUrl = renderer.optJSONObject("navigationEndpoint")
            ?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()
        if (navUrl.startsWith("/shorts/")) {
            isShort = true
        }

        var durationText = extractText(renderer.optJSONObject("lengthText")).trim()
        if (durationText.isBlank()) {
            val overlays = renderer.optJSONArray("thumbnailOverlays")
            if (overlays != null) {
                for (i in 0 until overlays.length()) {
                    val timeOverlay = overlays.optJSONObject(i)
                        ?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                    if (timeOverlay != null) {
                        val style = timeOverlay.optString("style")
                        if (style.equals("SHORTS", ignoreCase = true)) {
                            isShort = true
                        }
                        val t = extractText(timeOverlay.optJSONObject("text")).trim()
                        if (t.isNotBlank()) {
                            durationText = t
                            break
                        }
                    }
                }
            }
        }
        if (durationText.isBlank()) {
            val badges = renderer.optJSONArray("badges")
            val isLive = badges?.toString()?.contains("LIVE", ignoreCase = true) == true
            durationText = when {
                isLive -> "LIVE"
                isShort -> "SHORT"
                else -> "VIDEO"
            }
        }

        val rawViews = extractText(renderer.optJSONObject("shortViewCountText"))
            .ifBlank { extractText(renderer.optJSONObject("viewCountText")) }
            .trim()
        val viewCountText = normalizeViewCount(rawViews)

        val publishedTimeText = extractText(renderer.optJSONObject("publishedTimeText")).trim()

        return VideoFeedItem(
            videoId = videoId,
            title = title,
            channelName = channelName,
            channelAvatarUrl = channelAvatarUrl,
            thumbnailUrl = thumbnailUrl,
            durationText = durationText,
            viewCountText = viewCountText,
            publishedTimeText = publishedTimeText,
            isShort = isShort
        )
    }

    private fun parseReelItemRenderer(renderer: JSONObject): VideoFeedItem? {
        val videoId = renderer.optString("videoId").trim()
        if (videoId.length !in 10..12) return null

        val title = extractText(renderer.optJSONObject("headline"))
            .ifBlank { extractText(renderer.optJSONObject("title")) }
            .trim()
        if (title.isBlank()) return null

        val rawViews = extractText(renderer.optJSONObject("viewCountText")).trim()
        val viewCountText = normalizeViewCount(rawViews)
        val thumbnailUrl = extractBestThumbnailUrl(renderer.optJSONObject("thumbnail"), videoId)

        return VideoFeedItem(
            videoId = videoId,
            title = title,
            channelName = "YouTube Shorts",
            channelAvatarUrl = "",
            thumbnailUrl = thumbnailUrl,
            durationText = "SHORT",
            viewCountText = viewCountText,
            publishedTimeText = "Shorts",
            isShort = true
        )
    }

    private fun parseLockupViewModel(lockup: JSONObject): VideoFeedItem? {
        val contentId = lockup.optString("contentId").trim()
        if (contentId.length !in 10..12) return null

        val metadataRows = lockup.optJSONObject("metadata")
            ?.optJSONObject("lockupMetadataViewModel")
        val title = metadataRows
            ?.optJSONObject("title")
            ?.optString("content")
            .orEmpty()
            .trim()
        if (title.isBlank()) return null

        var channelName = "YouTube"
        var viewCountText = ""
        var publishedTimeText = ""

        val rowsArray = metadataRows
            ?.optJSONObject("metadata")
            ?.optJSONObject("contentMetadataViewModel")
            ?.optJSONArray("metadataRows")
        if (rowsArray != null) {
            for (i in 0 until rowsArray.length()) {
                val parts = rowsArray.optJSONObject(i)?.optJSONArray("metadataParts") ?: continue
                for (j in 0 until parts.length()) {
                    val partText = parts.optJSONObject(j)
                        ?.optJSONObject("text")
                        ?.optString("content")
                        .orEmpty()
                        .trim()
                    if (partText.isBlank()) continue
                    when {
                        i == 0 && j == 0 -> channelName = partText
                        partText.contains("view", ignoreCase = true) -> viewCountText = normalizeViewCount(partText)
                        partText.contains("ago", ignoreCase = true) ||
                            partText.contains("streamed", ignoreCase = true) -> publishedTimeText = partText
                    }
                }
            }
        }

        val avatarUrl = metadataRows
            ?.optJSONObject("image")
            ?.optJSONObject("decoratedAvatarViewModel")
            ?.optJSONObject("avatar")
            ?.optJSONObject("avatarViewModel")
            ?.optJSONObject("image")
            ?.optJSONArray("sources")
            ?.optJSONObject(0)
            ?.optString("url")
            .orEmpty()

        var durationText = "VIDEO"
        val overlays = lockup.optJSONObject("contentImage")
            ?.optJSONObject("thumbnailViewModel")
            ?.optJSONArray("overlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val badges = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayBadgeViewModel")
                    ?.optJSONArray("thumbnailBadges")
                val badgeText = badges?.optJSONObject(0)
                    ?.optJSONObject("thumbnailBadgeViewModel")
                    ?.optString("text")
                    .orEmpty()
                    .trim()
                if (badgeText.isNotBlank()) {
                    durationText = badgeText
                    break
                }
            }
        }

        val thumbSources = lockup.optJSONObject("contentImage")
            ?.optJSONObject("thumbnailViewModel")
            ?.optJSONObject("image")
            ?.optJSONArray("sources")
        val thumbUrl = if (thumbSources != null && thumbSources.length() > 0) {
            normalizeImageUrl(thumbSources.optJSONObject(thumbSources.length() - 1)?.optString("url").orEmpty())
        } else {
            "https://i.ytimg.com/vi/$contentId/hqdefault.jpg"
        }

        return VideoFeedItem(
            videoId = contentId,
            title = title,
            channelName = channelName,
            channelAvatarUrl = normalizeImageUrl(avatarUrl),
            thumbnailUrl = thumbUrl.ifBlank { "https://i.ytimg.com/vi/$contentId/hqdefault.jpg" },
            durationText = durationText,
            viewCountText = viewCountText.ifBlank { "Trending" },
            publishedTimeText = publishedTimeText,
            isShort = false
        )
    }

    private fun extractText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText")
        if (simple.isNotBlank()) return simple
        val runs = obj.optJSONArray("runs")
        if (runs != null && runs.length() > 0) {
            val sb = StringBuilder()
            for (i in 0 until runs.length()) {
                sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
            }
            if (sb.isNotEmpty()) return sb.toString()
        }
        return obj.optJSONObject("accessibility")
            ?.optJSONObject("accessibilityData")
            ?.optString("label")
            .orEmpty()
    }

    private fun extractChannelAvatarUrl(renderer: JSONObject): String {
        val supported = renderer.optJSONObject("channelThumbnailSupportedRenderers")
            ?.optJSONObject("channelThumbnailWithLinkRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        if (supported != null && supported.length() > 0) {
            val raw = supported.optJSONObject(0)?.optString("url").orEmpty()
            if (raw.isNotBlank()) return normalizeImageUrl(raw)
        }

        val ownerThumbs = renderer.optJSONObject("owner")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        if (ownerThumbs != null && ownerThumbs.length() > 0) {
            val raw = ownerThumbs.optJSONObject(0)?.optString("url").orEmpty()
            if (raw.isNotBlank()) return normalizeImageUrl(raw)
        }
        return ""
    }

    private fun extractBestThumbnailUrl(thumbnailObj: JSONObject?, videoId: String): String {
        val array = thumbnailObj?.optJSONArray("thumbnails")
        if (array != null && array.length() > 0) {
            // Prefer medium-high resolution (around 480-720px wide) for crisp cards and fast scrolling
            var bestUrl = ""
            var bestWidth = 0
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val url = item.optString("url")
                val width = item.optInt("width", 0)
                if (url.isNotBlank() && width >= bestWidth && width <= 1280) {
                    bestWidth = width
                    bestUrl = url
                }
            }
            if (bestUrl.isNotBlank()) {
                return normalizeImageUrl(bestUrl)
            }
            val lastUrl = array.optJSONObject(array.length() - 1)?.optString("url").orEmpty()
            if (lastUrl.isNotBlank()) {
                return normalizeImageUrl(lastUrl)
            }
        }
        return "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
    }

    private fun normalizeImageUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> trimmed
        }
    }

    private fun normalizeViewCount(raw: String): String {
        if (raw.isBlank()) return "Popular"
        val clean = raw.replace("views", "views", ignoreCase = true).trim()
        // If it's a long comma-formatted number like "14,293 views", compact it to "14K views"
        val digitsOnly = clean.substringBefore(' ').replace(",", "").toLongOrNull()
        if (digitsOnly != null) {
            return when {
                digitsOnly >= 1_000_000_000L -> String.format(Locale.US, "%.1fB views", digitsOnly / 1_000_000_000.0)
                digitsOnly >= 1_000_000L -> String.format(Locale.US, "%.1fM views", digitsOnly / 1_000_000.0)
                digitsOnly >= 1_000L -> "${digitsOnly / 1_000L}K views"
                else -> "$digitsOnly views"
            }
        }
        return clean
    }
}
