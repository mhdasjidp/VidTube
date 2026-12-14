package com.example.browser

import androidx.compose.runtime.Immutable
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class ChannelTarget(
    val channelId: String = "",
    val channelName: String,
    val avatarUrl: String = "",
    val fallbackVideoId: String = ""
)

enum class ChannelPageTab(val label: String) {
    VIDEOS("Videos"),
    LIVE("Live")
}

@Immutable
data class ChannelHeaderInfo(
    val channelId: String,
    val title: String,
    val handle: String = "",
    val subscriberCountText: String = "",
    val videoCountText: String = "",
    val description: String = "",
    val avatarUrl: String = "",
    val bannerUrl: String = "",
    val isVerified: Boolean = false,
    val isSubscribed: Boolean = false,
    val videosTabParams: String? = null,
    val liveTabParams: String? = null
)

@Immutable
data class ChannelPageData(
    val header: ChannelHeaderInfo,
    val videos: List<VideoFeedItem>,
    val continuationToken: String? = null,
    val hasLiveTab: Boolean = false
)

/**
 * Pure-Kotlin YouTube Channel Resolver, Header/Videos/Live Tab Fetcher, Pagination & Subscription Service.
 *
 * Uses YouTube InnerTube (`browse`, `next`, `search`, `subscription/subscribe`, `subscription/unsubscribe`)
 * on [Dispatchers.IO] without interrupting active video/audio playback.
 */
object YouTubeChannelRepository {

    private const val BROWSE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val NEXT_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val SEARCH_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val SUBSCRIBE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/subscription/subscribe?prettyPrint=false"
    private const val UNSUBSCRIBE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/subscription/unsubscribe?prettyPrint=false"

    private const val DEFAULT_CHANNEL_VIDEOS_PARAMS = "EgZ2aWRlb3PyBgQKAjoA"
    private const val DEFAULT_CHANNEL_LIVE_PARAMS = "EgdzdHJlYW1z8gYECgJ6AA%3D%3D"
    private const val CHANNEL_CACHE_TTL_MS = 3L * 60L * 1000L

    private data class CachedChannelPage(
        val data: ChannelPageData,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val videoToChannelIdCache = ConcurrentHashMap<String, String>()
    private val nameToChannelIdCache = ConcurrentHashMap<String, String>()
    private val channelPageCache = ConcurrentHashMap<String, CachedChannelPage>()

    private inline fun <T> runSuspendCatching(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (t: Throwable) {
            Result.failure(t)
        }

    fun clearCache() {
        channelPageCache.clear()
    }

    /**
     * Resolves a canonical YouTube channel ID (`UC...`) from a [ChannelTarget], falling back cleanly
     * from direct `channelId` -> in-memory cache -> `next(videoId)` uploader lookup -> channel search.
     */
    suspend fun resolveChannelId(target: ChannelTarget): String = withContext(Dispatchers.IO) {
        val directId = target.channelId.trim()
        if (isValidChannelId(directId)) {
            cacheChannelIdMapping(directId, target.fallbackVideoId, target.channelName)
            return@withContext directId
        }

        val cleanVideoId = target.fallbackVideoId.trim()
        if (cleanVideoId.isNotEmpty()) {
            videoToChannelIdCache[cleanVideoId]?.takeIf(::isValidChannelId)?.let { return@withContext it }
        }

        val nameKey = normalizeNameKey(target.channelName)
        if (nameKey.isNotEmpty()) {
            nameToChannelIdCache[nameKey]?.takeIf(::isValidChannelId)?.let { return@withContext it }
        }

        // 1. Exact uploader lookup via InnerTube next(videoId)
        if (cleanVideoId.isNotEmpty()) {
            val nextPayload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("videoId", cleanVideoId)
            }
            val nextRoot = runSuspendCatching {
                YouTubeFeedRepository.postInnerTubeJson(NEXT_ENDPOINT, nextPayload, allowAuth = false)
            }.getOrNull()
            if (nextRoot != null) {
                val resolvedFromNext = extractOwnerChannelIdFromNext(nextRoot)
                if (isValidChannelId(resolvedFromNext)) {
                    cacheChannelIdMapping(resolvedFromNext, cleanVideoId, target.channelName)
                    return@withContext resolvedFromNext
                }
            }
        }

        // 2. Fallback: InnerTube channel-filtered search by channel name
        if (nameKey.isNotEmpty()) {
            val searchPayload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("query", target.channelName.trim())
                put("params", "EgIQAg==")
            }
            val searchRoot = runSuspendCatching {
                YouTubeFeedRepository.postInnerTubeJson(SEARCH_ENDPOINT, searchPayload, allowAuth = false)
            }.getOrNull()
            if (searchRoot != null) {
                val resolvedFromSearch = extractBestChannelIdFromSearch(searchRoot, target.channelName)
                if (isValidChannelId(resolvedFromSearch)) {
                    cacheChannelIdMapping(resolvedFromSearch, cleanVideoId, target.channelName)
                    return@withContext resolvedFromSearch
                }
            }
        }

        ""
    }

    /**
     * Fetches a full YouTube Channel Page (banner, avatar, handle, subscriber count, description,
     * subscription status, and videos/live tab content).
     */
    suspend fun fetchChannelPage(
        target: ChannelTarget,
        tab: ChannelPageTab = ChannelPageTab.VIDEOS,
        explicitTabParams: String? = null,
        forceRefresh: Boolean = false
    ): Result<ChannelPageData> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val resolvedId = resolveChannelId(target)
            require(resolvedId.isNotEmpty()) {
                "Couldn't locate channel \"${target.channelName.ifBlank { "Channel" }}\"."
            }

            val authPrefix = if (YouTubeAuthManager.state.value.isSignedIn) "auth" else "guest"
            val cacheKey = "$authPrefix:$resolvedId:${tab.name}"

            if (!forceRefresh) {
                channelPageCache[cacheKey]?.let { cached ->
                    if (System.currentTimeMillis() - cached.timestampMs < CHANNEL_CACHE_TTL_MS &&
                        cached.data.videos.isNotEmpty()
                    ) {
                        return@runSuspendCatching cached.data
                    }
                }
            }

            val tabParams = explicitTabParams?.takeIf { it.isNotBlank() } ?: when (tab) {
                ChannelPageTab.VIDEOS -> DEFAULT_CHANNEL_VIDEOS_PARAMS
                ChannelPageTab.LIVE -> DEFAULT_CHANNEL_LIVE_PARAMS
            }

            val primaryPayload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("browseId", resolvedId)
                put("params", tabParams)
            }
            var root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, primaryPayload)
            var parsedFeed = root?.let { YouTubeFeedRepository.parseVideoFeedPageFromJson(it) }
                ?: VideoFeedPage(emptyList(), null)

            // If Videos tab returned empty (e.g., Topic/Artist/Curated channel), fall back to default channel Home tab
            if (tab == ChannelPageTab.VIDEOS && parsedFeed.items.isEmpty()) {
                val fallbackPayload = JSONObject().apply {
                    put("context", YouTubeFeedRepository.buildWebContextJson())
                    put("browseId", resolvedId)
                }
                val fallbackRoot = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, fallbackPayload)
                if (fallbackRoot != null) {
                    root = fallbackRoot
                    parsedFeed = YouTubeFeedRepository.parseVideoFeedPageFromJson(fallbackRoot)
                }
            }

            val responseRoot = root ?: throw IllegalStateException("Unable to load channel right now.")
            val header = parseChannelHeaderInfo(
                root = responseRoot,
                resolvedChannelId = resolvedId,
                fallbackName = target.channelName,
                fallbackAvatarUrl = target.avatarUrl
            )
            val enrichedVideos = enrichChannelVideos(parsedFeed.items, header)
            val pageData = ChannelPageData(
                header = header,
                videos = enrichedVideos,
                continuationToken = parsedFeed.continuationToken,
                hasLiveTab = !header.liveTabParams.isNullOrBlank()
            )
            channelPageCache[cacheKey] = CachedChannelPage(pageData)
            pageData
        }
    }

    /**
     * Fetches the next page of videos for an active channel page using its continuation token.
     */
    suspend fun fetchChannelContinuation(
        continuationToken: String,
        header: ChannelHeaderInfo
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanToken = continuationToken.trim()
            if (cleanToken.isEmpty()) return@runSuspendCatching VideoFeedPage(emptyList(), null)
            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("continuation", cleanToken)
            }
            val root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, payload)
                ?: return@runSuspendCatching VideoFeedPage(emptyList(), null)
            val parsed = YouTubeFeedRepository.parseVideoFeedPageFromJson(root)
            VideoFeedPage(
                items = enrichChannelVideos(parsed.items, header),
                continuationToken = parsed.continuationToken
            )
        }
    }

    /**
     * Subscribes (`subscribe = true`) or unsubscribes (`subscribe = false`) from [channelId]
     * for signed-in users via InnerTube `subscription/subscribe` / `subscription/unsubscribe`.
     */
    suspend fun setChannelSubscribed(
        channelId: String,
        subscribe: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanId = channelId.trim()
            require(isValidChannelId(cleanId)) { "Invalid channel ID" }
            val endpoint = if (subscribe) SUBSCRIBE_ENDPOINT else UNSUBSCRIBE_ENDPOINT
            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("channelIds", JSONArray().put(cleanId))
            }
            YouTubeFeedRepository.postAuthenticatedInnerTubeWrite(endpoint, payload).getOrThrow()

            // Update cached subscription flags for this channel
            channelPageCache.keys.forEach { key ->
                if (key.contains(":$cleanId:")) {
                    channelPageCache[key]?.let { existing ->
                        channelPageCache[key] = existing.copy(
                            data = existing.data.copy(
                                header = existing.data.header.copy(isSubscribed = subscribe)
                            )
                        )
                    }
                }
            }
            Unit
        }
    }

    private fun enrichChannelVideos(
        items: List<VideoFeedItem>,
        header: ChannelHeaderInfo
    ): List<VideoFeedItem> {
        return items.map { video ->
            val resolvedName = if (video.channelName.isBlank() ||
                video.channelName.equals("YouTube Channel", ignoreCase = true) ||
                video.channelName.equals("YouTube", ignoreCase = true)
            ) {
                header.title
            } else {
                video.channelName
            }
            video.copy(
                channelId = video.channelId.ifBlank { header.channelId },
                channelName = resolvedName,
                channelAvatarUrl = video.channelAvatarUrl.ifBlank { header.avatarUrl }
            )
        }
    }

    private fun parseChannelHeaderInfo(
        root: JSONObject,
        resolvedChannelId: String,
        fallbackName: String,
        fallbackAvatarUrl: String
    ): ChannelHeaderInfo {
        var title = ""
        var handle = ""
        var subscriberCountText = ""
        var videoCountText = ""
        var description = ""
        var avatarUrl = ""
        var bannerUrl = ""
        var isVerified = false
        var isSubscribed = false

        // 1. Metadata renderer (nearly always present and very reliable for title, description, avatar)
        val metadataRenderer = root.optJSONObject("metadata")
            ?.optJSONObject("channelMetadataRenderer")
        if (metadataRenderer != null) {
            title = metadataRenderer.optString("title").trim()
            description = metadataRenderer.optString("description").trim()
            avatarUrl = extractBestThumbnailUrl(
                metadataRenderer.optJSONObject("avatar")?.optJSONArray("thumbnails")
            )
            val vanityUrl = metadataRenderer.optString("vanityChannelUrl").trim()
            if (vanityUrl.contains("/@")) {
                handle = "@" + vanityUrl.substringAfter("/@").substringBefore("/").substringBefore("?")
            }
        }

        // 2. Modern YouTube `pageHeaderRenderer` -> `pageHeaderViewModel`
        val headerObj = root.optJSONObject("header")
        val pageHeaderVm = headerObj
            ?.optJSONObject("pageHeaderRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("pageHeaderViewModel")
        if (pageHeaderVm != null) {
            val vmTitle = pageHeaderVm.optJSONObject("title")
                ?.optJSONObject("dynamicTextViewModel")
                ?.optJSONObject("text")
                ?.optString("content")
                .orEmpty()
                .trim()
            if (vmTitle.isNotBlank()) title = vmTitle

            // Check verified badge attachment runs inside title
            val titleAttachmentRuns = pageHeaderVm.optJSONObject("title")
                ?.optJSONObject("dynamicTextViewModel")
                ?.optJSONObject("text")
                ?.optJSONArray("attachmentRuns")
            if (titleAttachmentRuns != null && titleAttachmentRuns.length() > 0) {
                isVerified = true
            }

            // Banner image
            val vmBanner = extractBestThumbnailUrl(
                pageHeaderVm.optJSONObject("banner")
                    ?.optJSONObject("imageBannerViewModel")
                    ?.optJSONObject("image")
                    ?.optJSONArray("sources")
            )
            if (vmBanner.isNotBlank()) bannerUrl = vmBanner

            // High-res avatar
            val vmAvatar = extractBestThumbnailUrl(
                pageHeaderVm.optJSONObject("image")
                    ?.optJSONObject("decoratedAvatarViewModel")
                    ?.optJSONObject("avatar")
                    ?.optJSONObject("avatarViewModel")
                    ?.optJSONObject("image")
                    ?.optJSONArray("sources")
            )
            if (vmAvatar.isNotBlank()) avatarUrl = vmAvatar

            // Metadata rows: handle (`@channel`), subscriber count (`1.2M subscribers`), video count (`420 videos`)
            val metaRows = pageHeaderVm.optJSONObject("metadata")
                ?.optJSONObject("contentMetadataViewModel")
                ?.optJSONArray("metadataRows")
            if (metaRows != null) {
                for (i in 0 until metaRows.length()) {
                    val parts = metaRows.optJSONObject(i)?.optJSONArray("metadataParts") ?: continue
                    for (j in 0 until parts.length()) {
                        val partText = parts.optJSONObject(j)
                            ?.optJSONObject("text")
                            ?.optString("content")
                            .orEmpty()
                            .trim()
                        if (partText.isBlank()) continue
                        when {
                            partText.startsWith("@") && handle.isBlank() -> handle = partText
                            partText.contains("subscriber", ignoreCase = true) && subscriberCountText.isBlank() ->
                                subscriberCountText = partText
                            partText.contains("video", ignoreCase = true) && videoCountText.isBlank() ->
                                videoCountText = partText
                        }
                    }
                }
            }

            // Description preview fallback
            if (description.isBlank()) {
                description = pageHeaderVm.optJSONObject("description")
                    ?.optJSONObject("descriptionPreviewViewModel")
                    ?.optJSONObject("description")
                    ?.optString("content")
                    .orEmpty()
                    .trim()
            }
        }

        // 3. Classic `c4TabbedHeaderRenderer` fallback
        val c4Header = headerObj?.optJSONObject("c4TabbedHeaderRenderer")
        if (c4Header != null) {
            if (title.isBlank()) title = c4Header.optString("title").trim()
            if (handle.isBlank()) {
                handle = YouTubeFeedRepository.extractText(c4Header.optJSONObject("channelHandleText")).trim()
            }
            if (subscriberCountText.isBlank()) {
                subscriberCountText = YouTubeFeedRepository.extractText(c4Header.optJSONObject("subscriberCountText")).trim()
            }
            if (videoCountText.isBlank()) {
                videoCountText = YouTubeFeedRepository.extractText(c4Header.optJSONObject("videosCountText")).trim()
            }
            if (avatarUrl.isBlank()) {
                avatarUrl = extractBestThumbnailUrl(
                    c4Header.optJSONObject("avatar")?.optJSONArray("thumbnails")
                )
            }
            if (bannerUrl.isBlank()) {
                bannerUrl = extractBestThumbnailUrl(
                    c4Header.optJSONObject("mobileBanner")?.optJSONArray("thumbnails")
                        ?: c4Header.optJSONObject("banner")?.optJSONArray("thumbnails")
                )
            }
            val badges = c4Header.optJSONArray("badges")
            if (badges != null && badges.length() > 0) {
                isVerified = true
            }
        }

        // 4. Subscription state detection (works for both subscribeButtonRenderer and subscribeButtonViewModel)
        isSubscribed = detectSubscribedState(root)

        // 5. Discover actual Videos & Live tab params from `twoColumnBrowseResultsRenderer.tabs`
        var videosTabParams: String? = null
        var liveTabParams: String? = null
        val tabs = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs")
        if (tabs != null) {
            for (i in 0 until tabs.length()) {
                val tabRenderer = tabs.optJSONObject(i)?.optJSONObject("tabRenderer") ?: continue
                val tabTitle = tabRenderer.optString("title").trim()
                val params = tabRenderer.optJSONObject("endpoint")
                    ?.optJSONObject("browseEndpoint")
                    ?.optString("params")
                    .orEmpty()
                    .trim()
                if (params.isBlank()) continue
                when {
                    tabTitle.equals("Videos", ignoreCase = true) -> videosTabParams = params
                    tabTitle.equals("Live", ignoreCase = true) || tabTitle.equals("Streams", ignoreCase = true) ->
                        liveTabParams = params
                }
            }
        }

        return ChannelHeaderInfo(
            channelId = resolvedChannelId,
            title = title.ifBlank { fallbackName.ifBlank { "YouTube Channel" } },
            handle = handle,
            subscriberCountText = subscriberCountText,
            videoCountText = videoCountText,
            description = description,
            avatarUrl = avatarUrl.ifBlank { fallbackAvatarUrl },
            bannerUrl = bannerUrl,
            isVerified = isVerified,
            isSubscribed = isSubscribed,
            videosTabParams = videosTabParams,
            liveTabParams = liveTabParams
        )
    }

    private fun detectSubscribedState(root: JSONObject): Boolean {
        var subscribed = false

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 18 || subscribed) return
            when (node) {
                is JSONObject -> {
                    val subRenderer = node.optJSONObject("subscribeButtonRenderer")
                    if (subRenderer != null && subRenderer.optBoolean("subscribed", false)) {
                        subscribed = true
                        return
                    }
                    val subVm = node.optJSONObject("subscribeButtonViewModel")
                    if (subVm != null) {
                        if (subVm.optBoolean("subscribed", false)) {
                            subscribed = true
                            return
                        }
                        val subStatus = subVm.optJSONObject("subscribeButtonContent")
                            ?.optString("buttonText")
                            .orEmpty()
                        if (subStatus.equals("Subscribed", ignoreCase = true)) {
                            subscribed = true
                            return
                        }
                    }
                    val entityState = node.optJSONObject("subscriptionStateEntity")
                    if (entityState != null && entityState.optBoolean("subscribed", false)) {
                        subscribed = true
                        return
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && !subscribed) {
                        val key = keys.next()
                        if (key == "contents" || key == "engagementPanels") continue
                        walk(node.opt(key), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (subscribed) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root.optJSONObject("header"), 0)
        if (!subscribed) {
            walk(root.optJSONObject("frameworkUpdates"), 0)
        }
        return subscribed
    }

    private fun extractOwnerChannelIdFromNext(root: JSONObject): String {
        var foundId = ""
        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || foundId.isNotEmpty()) return
            when (node) {
                is JSONObject -> {
                    val owner = node.optJSONObject("videoOwnerRenderer")
                    if (owner != null) {
                        val id = owner.optJSONObject("navigationEndpoint")
                            ?.optJSONObject("browseEndpoint")
                            ?.optString("browseId")
                            .orEmpty()
                            .trim()
                        if (isValidChannelId(id)) {
                            foundId = id
                            return
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && foundId.isEmpty()) {
                        val key = keys.next()
                        if (key == "secondaryResults" || key == "engagementPanels") continue
                        walk(node.opt(key), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (foundId.isNotEmpty()) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }
        walk(root.optJSONObject("contents") ?: root, 0)
        return foundId
    }

    private fun extractBestChannelIdFromSearch(root: JSONObject, targetName: String): String {
        val targetNorm = normalizeNameKey(targetName)
        var firstFound = ""
        var exactMatch = ""

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || exactMatch.isNotEmpty()) return
            when (node) {
                is JSONObject -> {
                    val ch = node.optJSONObject("channelRenderer")
                    if (ch != null) {
                        val id = ch.optString("channelId").trim()
                        if (isValidChannelId(id)) {
                            if (firstFound.isEmpty()) firstFound = id
                            val title = YouTubeFeedRepository.extractText(ch.optJSONObject("title")).trim()
                            if (normalizeNameKey(title) == targetNorm) {
                                exactMatch = id
                                return
                            }
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && exactMatch.isEmpty()) {
                        walk(node.opt(keys.next()), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (exactMatch.isNotEmpty()) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root.optJSONObject("contents") ?: root, 0)
        return exactMatch.ifEmpty { firstFound }
    }

    private fun extractBestThumbnailUrl(array: JSONArray?): String {
        if (array == null || array.length() == 0) return ""
        var bestUrl = ""
        var bestWidth = -1
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val url = obj.optString("url").trim()
            val width = obj.optInt("width", 0)
            if (url.isNotBlank() && width >= bestWidth) {
                bestWidth = width
                bestUrl = url
            }
        }
        return if (bestUrl.isNotBlank()) YouTubeFeedRepository.normalizeImageUrl(bestUrl) else ""
    }

    private fun isValidChannelId(id: String): Boolean {
        return id.startsWith("UC") && id.length >= 16
    }

    private fun normalizeNameKey(name: String): String {
        return name.trim().lowercase(Locale.US).replace(Regex("\\s+"), " ")
    }

    private fun cacheChannelIdMapping(channelId: String, videoId: String, channelName: String) {
        if (!isValidChannelId(channelId)) return
        val cleanVid = videoId.trim()
        if (cleanVid.isNotEmpty()) {
            videoToChannelIdCache[cleanVid] = channelId
        }
        val nameKey = normalizeNameKey(channelName)
        if (nameKey.isNotEmpty()) {
            nameToChannelIdCache[nameKey] = channelId
        }
    }
}
