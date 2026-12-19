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
    LIVE("Live"),
    PODCASTS("Podcasts"),
    PLAYLISTS("Playlists")
}

@Immutable
data class ChannelSortOption(
    val label: String,
    val continuationToken: String? = null,
    val browseParams: String? = null,
    val isSelected: Boolean = false
)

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
    val liveTabParams: String? = null,
    val podcastsTabParams: String? = null,
    val playlistsTabParams: String? = null
)

@Immutable
data class ChannelPlaylistItem(
    val playlistId: String,
    val title: String,
    val thumbnailUrl: String,
    val videoCountText: String = "",
    val updatedText: String = "",
    val channelName: String = ""
)

@Immutable
data class ChannelPlaylistsPage(
    val items: List<ChannelPlaylistItem>,
    val continuationToken: String? = null
)

@Immutable
data class ChannelPlaylistDetailPage(
    val playlistId: String,
    val title: String,
    val subtitle: String = "",
    val thumbnailUrl: String = "",
    val videos: List<VideoFeedItem>,
    val continuationToken: String? = null
)

@Immutable
data class ChannelPageData(
    val header: ChannelHeaderInfo,
    val videos: List<VideoFeedItem>,
    val playlists: List<ChannelPlaylistItem> = emptyList(),
    val continuationToken: String? = null,
    val hasLiveTab: Boolean = false,
    val hasPodcastsTab: Boolean = false,
    val sortOptions: List<ChannelSortOption> = emptyList()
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
    private const val DEFAULT_CHANNEL_PODCASTS_PARAMS = "Eghwb2RjYXN0c_IGBAoCEgA%3D"
    private const val DEFAULT_CHANNEL_PLAYLISTS_PARAMS = "EglwbGF5bGlzdHPyBgQKAkIA"
    private const val CHANNEL_CACHE_TTL_MS = 3L * 60L * 1000L

    private data class CachedChannelPage(
        val data: ChannelPageData,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private data class CachedPlaylistDetail(
        val data: ChannelPlaylistDetailPage,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val videoToChannelIdCache = ConcurrentHashMap<String, String>()
    private val nameToChannelIdCache = ConcurrentHashMap<String, String>()
    private val channelPageCache = ConcurrentHashMap<String, CachedChannelPage>()
    private val playlistDetailCache = ConcurrentHashMap<String, CachedPlaylistDetail>()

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
        playlistDetailCache.clear()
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

            if (forceRefresh) {
                channelPageCache.remove(cacheKey)
            } else {
                channelPageCache[cacheKey]?.let { cached ->
                    val isFresh = System.currentTimeMillis() - cached.timestampMs < CHANNEL_CACHE_TTL_MS
                                        val isPlaylistLikeTab = tab == ChannelPageTab.PLAYLISTS || tab == ChannelPageTab.PODCASTS
                    val hasUsableContent = if (isPlaylistLikeTab) {
                        true
                    } else {
                        cached.data.videos.isNotEmpty()
                    }
                    if (isFresh && hasUsableContent) {
                        return@runSuspendCatching cached.data
                    }
                }
            }

            val tabParams = explicitTabParams?.takeIf { it.isNotBlank() } ?: when (tab) {
                ChannelPageTab.VIDEOS -> DEFAULT_CHANNEL_VIDEOS_PARAMS
                ChannelPageTab.LIVE -> DEFAULT_CHANNEL_LIVE_PARAMS
                ChannelPageTab.PODCASTS -> DEFAULT_CHANNEL_PODCASTS_PARAMS
                ChannelPageTab.PLAYLISTS -> DEFAULT_CHANNEL_PLAYLISTS_PARAMS
            }

            val primaryPayload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("browseId", resolvedId)
                put("params", tabParams)
            }
            var root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, primaryPayload)

            if (tab == ChannelPageTab.PLAYLISTS || tab == ChannelPageTab.PODCASTS) {
                val responseRoot = root ?: throw IllegalStateException(
                    if (tab == ChannelPageTab.PODCASTS) {
                        "Unable to load channel podcasts right now."
                    } else {
                        "Unable to load channel playlists right now."
                    }
                )
                val header = parseChannelHeaderInfo(
                    root = responseRoot,
                    resolvedChannelId = resolvedId,
                    fallbackName = target.channelName,
                    fallbackAvatarUrl = target.avatarUrl
                )
                val playlistsPage = parseChannelPlaylistsPageFromJson(
                    root = responseRoot,
                    fallbackChannelName = header.title
                )
                val sortOptions = if (tab == ChannelPageTab.PLAYLISTS) {
                    extractChannelSortOptions(responseRoot, tab)
                } else {
                    emptyList()
                }
                val pageData = ChannelPageData(
                    header = header,
                    videos = emptyList(),
                    playlists = playlistsPage.items,
                    continuationToken = playlistsPage.continuationToken,
                    hasLiveTab = !header.liveTabParams.isNullOrBlank(),
                    hasPodcastsTab = !header.podcastsTabParams.isNullOrBlank(),
                    sortOptions = sortOptions
                )
                channelPageCache[cacheKey] = CachedChannelPage(pageData)
                return@runSuspendCatching pageData
            }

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
            val sortOptions = if (tab == ChannelPageTab.VIDEOS) {
                extractChannelSortOptions(responseRoot, tab)
            } else {
                emptyList()
            }
            val pageData = ChannelPageData(
                header = header,
                videos = enrichedVideos,
                playlists = emptyList(),
                continuationToken = parsedFeed.continuationToken,
                hasLiveTab = !header.liveTabParams.isNullOrBlank(),
                hasPodcastsTab = !header.podcastsTabParams.isNullOrBlank(),
                sortOptions = sortOptions
            )
            channelPageCache[cacheKey] = CachedChannelPage(pageData)
            pageData
        }
    }

    /**
     * Fetches sorted content for a channel's Videos (Latest / Popular / Oldest) or
     * Playlists (Latest / Recently updated) tab using the selected [ChannelSortOption].
     */
    suspend fun fetchChannelSortedContent(
        header: ChannelHeaderInfo,
        tab: ChannelPageTab,
        sortOption: ChannelSortOption,
        currentSortOptions: List<ChannelSortOption>
    ): Result<ChannelPageData> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanToken = sortOption.continuationToken?.trim().orEmpty()
            val cleanParams = sortOption.browseParams?.trim().orEmpty()
            require(cleanToken.isNotEmpty() || cleanParams.isNotEmpty()) {
                "Sort option is unavailable for this channel."
            }

            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                if (cleanToken.isNotEmpty()) {
                    put("continuation", cleanToken)
                } else {
                    put("browseId", header.channelId)
                    put("params", cleanParams)
                }
            }

            val root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, payload)
                ?: throw IllegalStateException("Unable to sort channel content right now.")

            val freshSortOptions = extractChannelSortOptions(root, tab)
            val updatedSortOptions = if (freshSortOptions.isNotEmpty()) {
                freshSortOptions.map { opt ->
                    opt.copy(isSelected = opt.label.equals(sortOption.label, ignoreCase = true))
                }
            } else {
                currentSortOptions.map { opt ->
                    opt.copy(isSelected = opt.label.equals(sortOption.label, ignoreCase = true))
                }
            }

            if (tab == ChannelPageTab.PLAYLISTS || tab == ChannelPageTab.PODCASTS) {
                val playlistsPage = parseChannelPlaylistsPageFromJson(
                    root = root,
                    fallbackChannelName = header.title
                )
                ChannelPageData(
                    header = header,
                    videos = emptyList(),
                    playlists = playlistsPage.items,
                    continuationToken = playlistsPage.continuationToken,
                    hasLiveTab = !header.liveTabParams.isNullOrBlank(),
                    hasPodcastsTab = !header.podcastsTabParams.isNullOrBlank(),
                    sortOptions = updatedSortOptions
                )
            } else {
                val parsedFeed = YouTubeFeedRepository.parseVideoFeedPageFromJson(root)
                ChannelPageData(
                    header = header,
                    videos = enrichChannelVideos(parsedFeed.items, header),
                    playlists = emptyList(),
                    continuationToken = parsedFeed.continuationToken,
                    hasLiveTab = !header.liveTabParams.isNullOrBlank(),
                    hasPodcastsTab = !header.podcastsTabParams.isNullOrBlank(),
                    sortOptions = updatedSortOptions
                )
            }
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
     * Fetches the next page of playlists for a channel's Playlists tab using its continuation token.
     */
    suspend fun fetchChannelPlaylistsContinuation(
        continuationToken: String,
        header: ChannelHeaderInfo
    ): Result<ChannelPlaylistsPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanToken = continuationToken.trim()
            if (cleanToken.isEmpty()) return@runSuspendCatching ChannelPlaylistsPage(emptyList(), null)
            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put("continuation", cleanToken)
            }
            val root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, payload)
                ?: return@runSuspendCatching ChannelPlaylistsPage(emptyList(), null)
            parseChannelPlaylistsPageFromJson(root = root, fallbackChannelName = header.title)
        }
    }

    /**
     * Fetches the videos inside a public YouTube playlist (`VL<playlistId>`) along with pagination
     * continuation tokens for infinite scroll inside the in-tree Channel Playlist view.
     */
    suspend fun fetchPlaylistVideos(
        playlist: ChannelPlaylistItem,
        continuationToken: String? = null,
        fallbackChannelHeader: ChannelHeaderInfo? = null,
        forceRefresh: Boolean = false
    ): Result<ChannelPlaylistDetailPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanPlaylistId = playlist.playlistId.trim().removePrefix("VL")
            require(cleanPlaylistId.isNotEmpty()) { "Invalid playlist ID." }

            val cleanToken = continuationToken?.trim().orEmpty()
            val cacheKey = "pl:$cleanPlaylistId"
            if (cleanToken.isEmpty() && forceRefresh) {
                playlistDetailCache.remove(cacheKey)
            } else if (cleanToken.isEmpty() && !forceRefresh) {
                playlistDetailCache[cacheKey]?.let { cached ->
                    if (System.currentTimeMillis() - cached.timestampMs < CHANNEL_CACHE_TTL_MS &&
                        cached.data.videos.isNotEmpty()
                    ) {
                        return@runSuspendCatching cached.data
                    }
                }
            }

            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                if (cleanToken.isNotEmpty()) {
                    put("continuation", cleanToken)
                } else {
                    put("browseId", "VL$cleanPlaylistId")
                }
            }

            val root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, payload)
                ?: throw IllegalStateException("Unable to load playlist right now.")

            val parsedFeed = YouTubeFeedRepository.parseVideoFeedPageFromJson(root)
            var videos = parsedFeed.items
            var nextToken = parsedFeed.continuationToken

            // Fallback: if VL<playlistId> browse returned no videos on initial load, query InnerTube next(playlistId)
            if (cleanToken.isEmpty() && videos.isEmpty()) {
                val nextPayload = JSONObject().apply {
                    put("context", YouTubeFeedRepository.buildWebContextJson())
                    put("playlistId", cleanPlaylistId)
                }
                val nextRoot = runSuspendCatching {
                    YouTubeFeedRepository.postInnerTubeJson(NEXT_ENDPOINT, nextPayload)
                }.getOrNull()
                if (nextRoot != null) {
                    val panelVideos = YouTubeFeedRepository.parseMusicUpNextFromWebRemixJson(
                        root = nextRoot,
                        excludeVideoId = ""
                    )
                    videos = if (panelVideos.isNotEmpty()) {
                        panelVideos
                    } else {
                        YouTubeFeedRepository.parseVideoFeedPageFromJson(nextRoot).items
                    }
                }
            }

            val enrichedVideos = enrichPlaylistVideos(
                items = videos,
                fallbackChannelName = playlist.channelName.ifBlank { fallbackChannelHeader?.title.orEmpty() },
                fallbackChannelId = fallbackChannelHeader?.channelId.orEmpty(),
                fallbackChannelAvatarUrl = fallbackChannelHeader?.avatarUrl.orEmpty()
            )

            val resolvedTitle = extractPlaylistHeaderTitle(root).ifBlank { playlist.title }
            val resolvedSubtitle = extractPlaylistHeaderSubtitle(root)
                .ifBlank {
                    listOf(
                        playlist.channelName.ifBlank { fallbackChannelHeader?.title.orEmpty() },
                        playlist.videoCountText
                    ).filter { it.isNotBlank() }.joinToString("  •  ")
                }
            val resolvedThumb = playlist.thumbnailUrl.ifBlank {
                enrichedVideos.firstOrNull()?.thumbnailUrl.orEmpty()
            }

            val detail = ChannelPlaylistDetailPage(
                playlistId = cleanPlaylistId,
                title = resolvedTitle,
                subtitle = resolvedSubtitle,
                thumbnailUrl = resolvedThumb,
                videos = enrichedVideos,
                continuationToken = nextToken
            )
            if (cleanToken.isEmpty() && enrichedVideos.isNotEmpty()) {
                playlistDetailCache[cacheKey] = CachedPlaylistDetail(detail)
            }
            detail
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

        // 5. Discover actual Videos, Live & Playlists tab params from `twoColumnBrowseResultsRenderer.tabs`
        var videosTabParams: String? = null
        var liveTabParams: String? = null
        var podcastsTabParams: String? = null
        var playlistsTabParams: String? = null
        val tabs = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs")
        if (tabs != null) {
            for (i in 0 until tabs.length()) {
                val tabRenderer = tabs.optJSONObject(i)?.optJSONObject("tabRenderer") ?: continue
                val tabTitle = tabRenderer.optString("title").trim()
                val browseEndpoint = tabRenderer.optJSONObject("endpoint")
                    ?.optJSONObject("browseEndpoint")
                val params = browseEndpoint?.optString("params").orEmpty().trim()
                val canonicalUrl = browseEndpoint?.optString("canonicalBaseUrl").orEmpty().trim()
                if (params.isBlank()) continue
                when {
                    tabTitle.equals("Videos", ignoreCase = true) || canonicalUrl.endsWith("/videos", ignoreCase = true) ->
                        videosTabParams = params
                    tabTitle.equals("Live", ignoreCase = true) ||
                        tabTitle.equals("Streams", ignoreCase = true) ||
                        canonicalUrl.endsWith("/streams", ignoreCase = true) ->
                        liveTabParams = params
                    tabTitle.equals("Podcasts", ignoreCase = true) ||
                        canonicalUrl.endsWith("/podcasts", ignoreCase = true) ->
                        podcastsTabParams = params
                    tabTitle.equals("Playlists", ignoreCase = true) ||
                        canonicalUrl.endsWith("/playlists", ignoreCase = true) ->
                        playlistsTabParams = params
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
            liveTabParams = liveTabParams,
            podcastsTabParams = podcastsTabParams,
            playlistsTabParams = playlistsTabParams
        )
    }
    private fun enrichPlaylistVideos(
        items: List<VideoFeedItem>,
        fallbackChannelName: String,
        fallbackChannelId: String,
        fallbackChannelAvatarUrl: String
    ): List<VideoFeedItem> {
        return items
            .distinctBy { it.videoId }
            .map { video ->
                val resolvedName = if (video.channelName.isBlank() ||
                    video.channelName.equals("YouTube Channel", ignoreCase = true) ||
                    video.channelName.equals("YouTube", ignoreCase = true)
                ) {
                    fallbackChannelName.ifBlank { video.channelName }
                } else {
                    video.channelName
                }
                val matchesChannel = fallbackChannelName.isNotBlank() &&
                    resolvedName.equals(fallbackChannelName, ignoreCase = true)
                video.copy(
                    channelId = video.channelId.ifBlank { if (matchesChannel) fallbackChannelId else "" },
                    channelName = resolvedName,
                    channelAvatarUrl = video.channelAvatarUrl.ifBlank {
                        if (matchesChannel) fallbackChannelAvatarUrl else ""
                    }
                )
            }
    }

    private fun parseChannelPlaylistsPageFromJson(
        root: JSONObject,
        fallbackChannelName: String
    ): ChannelPlaylistsPage {
        val collected = LinkedHashMap<String, ChannelPlaylistItem>()
        var continuationToken: String? = null

        // Focus on the selected tab's content when present so other tabs' shelves don't pollute results
        val walkRoot: Any = extractSelectedChannelTabContent(root) ?: root

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 28) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("gridPlaylistRenderer")?.let { gpr ->
                        parseClassicPlaylistRenderer(gpr, fallbackChannelName)?.let { item ->
                            collected.putIfAbsent(item.playlistId, item)
                        }
                        return
                    }
                    node.optJSONObject("playlistRenderer")?.let { pr ->
                        parseClassicPlaylistRenderer(pr, fallbackChannelName)?.let { item ->
                            collected.putIfAbsent(item.playlistId, item)
                        }
                        return
                    }
                    node.optJSONObject("lockupViewModel")?.let { lvm ->
                        parsePlaylistLockupViewModel(lvm, fallbackChannelName)?.let { item ->
                            collected.putIfAbsent(item.playlistId, item)
                        }
                        return
                    }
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
                        if (key == "header" || key == "metadata" || key == "topbar" || key == "microformat") continue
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

        walk(walkRoot, 0)
        return ChannelPlaylistsPage(
            items = collected.values.toList(),
            continuationToken = continuationToken
        )
    }

    private fun extractSelectedChannelTabContent(root: JSONObject): JSONObject? {
        val tabs = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs") ?: return null
        for (i in 0 until tabs.length()) {
            val tabRenderer = tabs.optJSONObject(i)?.optJSONObject("tabRenderer") ?: continue
            if (tabRenderer.optBoolean("selected", false)) {
                val content = tabRenderer.optJSONObject("content")
                if (content != null) return content
            }
        }
        return null
    }
    private fun extractChannelSortOptions(
        root: JSONObject,
        tab: ChannelPageTab
    ): List<ChannelSortOption> {
        val collected = LinkedHashMap<String, ChannelSortOption>()
        val walkRoot: Any = extractSelectedChannelTabContent(root) ?: root

        fun normalizeSortLabel(raw: String): String {
            val trimmed = raw.trim()
            if (tab == ChannelPageTab.PLAYLISTS) {
                return when {
                    trimmed.contains("date added", ignoreCase = true) ||
                        trimmed.equals("Latest", ignoreCase = true) -> "Latest"
                    trimmed.contains("last video", ignoreCase = true) ||
                        trimmed.contains("recently updated", ignoreCase = true) -> "Recently updated"
                    else -> trimmed
                }
            }
            return trimmed
        }

        fun findContinuationTokenDeep(node: Any?, depth: Int = 0): String? {
            if (node == null || depth > 8) return null
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("continuationCommand")
                        ?.optString("token")
                        ?.takeIf { it.isNotBlank() }
                        ?.let { return it }
                    node.optJSONObject("reloadContinuationData")
                        ?.optString("continuation")
                        ?.takeIf { it.isNotBlank() }
                        ?.let { return it }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        findContinuationTokenDeep(node.opt(keys.next()), depth + 1)?.let { return it }
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        findContinuationTokenDeep(node.opt(i), depth + 1)?.let { return it }
                    }
                }
            }
            return null
        }

        fun findBrowseParamsDeep(node: Any?, depth: Int = 0): String? {
            if (node == null || depth > 8) return null
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("browseEndpoint")
                        ?.optString("params")
                        ?.takeIf { it.isNotBlank() }
                        ?.let { return it }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        findBrowseParamsDeep(node.opt(keys.next()), depth + 1)?.let { return it }
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        findBrowseParamsDeep(node.opt(i), depth + 1)?.let { return it }
                    }
                }
            }
            return null
        }

        fun defaultParamsForTab(): String = when (tab) {
            ChannelPageTab.PLAYLISTS -> DEFAULT_CHANNEL_PLAYLISTS_PARAMS
            ChannelPageTab.LIVE -> DEFAULT_CHANNEL_LIVE_PARAMS
            ChannelPageTab.PODCASTS -> DEFAULT_CHANNEL_PODCASTS_PARAMS
            ChannelPageTab.VIDEOS -> DEFAULT_CHANNEL_VIDEOS_PARAMS
        }

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 22) return
            when (node) {
                is JSONObject -> {
                    // 1. Modern chip bar (Videos: Latest / Popular / Oldest; Playlists: Latest / Recently updated)
                    node.optJSONObject("chipCloudChipRenderer")?.let { chip ->
                        val rawLabel = YouTubeFeedRepository.extractText(chip.optJSONObject("text")).trim()
                        val label = normalizeSortLabel(rawLabel)
                        val isSelected = chip.optBoolean("isSelected", false)
                        val nav = chip.optJSONObject("navigationEndpoint")
                        val contToken = findContinuationTokenDeep(nav)
                        val browseParams = findBrowseParamsDeep(nav)
                            ?: if (isSelected && contToken == null) defaultParamsForTab() else null
                        if (label.isNotBlank() && (contToken != null || browseParams != null)) {
                            collected.putIfAbsent(
                                label.lowercase(Locale.US),
                                ChannelSortOption(
                                    label = label,
                                    continuationToken = contToken,
                                    browseParams = browseParams,
                                    isSelected = isSelected
                                )
                            )
                        }
                        return
                    }

                    // 1b. Newer YouTube chipViewModel variant
                    node.optJSONObject("chipViewModel")?.let { chipVm ->
                        val rawLabel = chipVm.optString("text").trim()
                            .ifBlank { YouTubeFeedRepository.extractText(chipVm.optJSONObject("text")).trim() }
                        val label = normalizeSortLabel(rawLabel)
                        val isSelected = chipVm.optBoolean("selected", false) || chipVm.optBoolean("isSelected", false)
                        val onTap = chipVm.optJSONObject("onTap")
                        val contToken = findContinuationTokenDeep(onTap)
                        val browseParams = findBrowseParamsDeep(onTap)
                            ?: if (isSelected && contToken == null) defaultParamsForTab() else null
                        if (label.isNotBlank() && (contToken != null || browseParams != null)) {
                            collected.putIfAbsent(
                                label.lowercase(Locale.US),
                                ChannelSortOption(
                                    label = label,
                                    continuationToken = contToken,
                                    browseParams = browseParams,
                                    isSelected = isSelected
                                )
                            )
                        }
                        return
                    }

                    // 2. Classic sort dropdown (Playlists: Date added (newest) / Last video added)
                    node.optJSONObject("sortFilterSubMenuRenderer")?.let { menu ->
                        val items = menu.optJSONArray("subMenuItems")
                        if (items != null) {
                            for (i in 0 until items.length()) {
                                val sub = items.optJSONObject(i) ?: continue
                                val rawTitle = sub.optString("title").trim()
                                val label = normalizeSortLabel(rawTitle)
                                val isSelected = sub.optBoolean("selected", false)
                                val contToken = findContinuationTokenDeep(sub)
                                val browseParams = findBrowseParamsDeep(sub)
                                    ?: if (isSelected && contToken == null) defaultParamsForTab() else null
                                if (label.isNotBlank() && (contToken != null || browseParams != null)) {
                                    collected.putIfAbsent(
                                        label.lowercase(Locale.US),
                                        ChannelSortOption(
                                            label = label,
                                            continuationToken = contToken,
                                            browseParams = browseParams,
                                            isSelected = isSelected
                                        )
                                    )
                                }
                            }
                        }
                        return
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key == "metadata" || key == "topbar" || key == "microformat") continue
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

        walk(walkRoot, 0)
        val options = collected.values.toList()
        return if (options.isNotEmpty() && options.none { it.isSelected }) {
            options.mapIndexed { idx, opt -> opt.copy(isSelected = idx == 0) }
        } else {
            options
        }
    }


    private fun parseClassicPlaylistRenderer(
        obj: JSONObject,
        fallbackChannelName: String
    ): ChannelPlaylistItem? {
        val playlistId = obj.optString("playlistId").trim().removePrefix("VL")
        if (playlistId.isBlank()) return null

        val title = YouTubeFeedRepository.extractText(obj.optJSONObject("title")).trim()
        if (title.isBlank()) return null

        val thumbUrl = extractBestThumbnailUrl(
            obj.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                ?: obj.optJSONArray("thumbnails")?.optJSONObject(0)?.optJSONArray("thumbnails")
        )

        val rawCount = YouTubeFeedRepository.extractText(obj.optJSONObject("videoCountText")).trim()
            .ifBlank { YouTubeFeedRepository.extractText(obj.optJSONObject("videoCountShortText")).trim() }
            .ifBlank { obj.optString("videoCount").trim() }
        val videoCountText = normalizePlaylistVideoCount(rawCount)

        val updatedText = YouTubeFeedRepository.extractText(obj.optJSONObject("publishedTimeText")).trim()
        val channelName = YouTubeFeedRepository.extractText(obj.optJSONObject("shortBylineText")).trim()
            .ifBlank { YouTubeFeedRepository.extractText(obj.optJSONObject("longBylineText")).trim() }
            .ifBlank { fallbackChannelName }

        return ChannelPlaylistItem(
            playlistId = playlistId,
            title = title,
            thumbnailUrl = thumbUrl,
            videoCountText = videoCountText,
            updatedText = updatedText,
            channelName = channelName
        )
    }

    private fun parsePlaylistLockupViewModel(
        lvm: JSONObject,
        fallbackChannelName: String
    ): ChannelPlaylistItem? {
        val contentType = lvm.optString("contentType").trim()
        val contentId = lvm.optString("contentId").trim()
        val onTapCommand = lvm.optJSONObject("rendererContext")
            ?.optJSONObject("commandContext")
            ?.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")

        val browseId = onTapCommand?.optJSONObject("browseEndpoint")?.optString("browseId").orEmpty().trim()
        val watchPlaylistId = onTapCommand?.optJSONObject("watchEndpoint")?.optString("playlistId").orEmpty().trim()

        val isPlaylistLockup = contentType.contains("PLAYLIST", ignoreCase = true) ||
            contentType.contains("PODCAST", ignoreCase = true) ||
            browseId.startsWith("VL") ||
            watchPlaylistId.isNotBlank() ||
            contentId.startsWith("PL") ||
            contentId.startsWith("OLAK") ||
            contentId.startsWith("UU")
        if (!isPlaylistLockup) return null

        val playlistId = when {
            watchPlaylistId.isNotBlank() -> watchPlaylistId
            browseId.startsWith("VL") && browseId.length > 2 -> browseId.removePrefix("VL")
            contentId.isNotBlank() -> contentId.removePrefix("VL")
            else -> ""
        }
        if (playlistId.isBlank()) return null

        val metadataVm = lvm.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
        val title = metadataVm?.optJSONObject("title")?.optString("content").orEmpty().trim()
        if (title.isBlank()) return null

        val contentImage = lvm.optJSONObject("contentImage")
        val primaryThumbVm = contentImage
            ?.optJSONObject("collectionThumbnailViewModel")
            ?.optJSONObject("primaryThumbnail")
            ?.optJSONObject("thumbnailViewModel")
            ?: contentImage?.optJSONObject("thumbnailViewModel")

        val thumbUrl = extractBestThumbnailUrl(
            primaryThumbVm?.optJSONObject("image")?.optJSONArray("sources")
        )

        var videoCountText = ""
        val overlays = primaryThumbVm?.optJSONArray("overlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val badges = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayBadgeViewModel")
                    ?.optJSONArray("thumbnailBadges") ?: continue
                for (j in 0 until badges.length()) {
                    val badgeText = badges.optJSONObject(j)
                        ?.optJSONObject("thumbnailBadgeViewModel")
                        ?.optString("text")
                        .orEmpty()
                        .trim()
                    if (badgeText.isNotBlank()) {
                        videoCountText = normalizePlaylistVideoCount(badgeText)
                        break
                    }
                }
                if (videoCountText.isNotBlank()) break
            }
        }

        var updatedText = ""
        var channelName = ""
        val metaRows = metadataVm
            ?.optJSONObject("metadata")
            ?.optJSONObject("contentMetadataViewModel")
            ?.optJSONArray("metadataRows")
        if (metaRows != null) {
            for (i in 0 until metaRows.length()) {
                val parts = metaRows.optJSONObject(i)?.optJSONArray("metadataParts") ?: continue
                for (j in 0 until parts.length()) {
                    val text = parts.optJSONObject(j)
                        ?.optJSONObject("text")
                        ?.optString("content")
                        .orEmpty()
                        .trim()
                    if (text.isBlank() ||
                        text.equals("View full playlist", ignoreCase = true) ||
                        text.equals("Playlist", ignoreCase = true)
                    ) {
                        continue
                    }
                    when {
                        videoCountText.isBlank() &&
                            (text.contains("video", ignoreCase = true) || text.contains("episode", ignoreCase = true)) ->
                            videoCountText = normalizePlaylistVideoCount(text)
                        updatedText.isBlank() &&
                            (text.contains("updated", ignoreCase = true) || text.contains("ago", ignoreCase = true)) ->
                            updatedText = text
                        channelName.isBlank() && i == 0 && j == 0 && !text.contains("playlist", ignoreCase = true) ->
                            channelName = text
                    }
                }
            }
        }

        return ChannelPlaylistItem(
            playlistId = playlistId,
            title = title,
            thumbnailUrl = thumbUrl,
            videoCountText = videoCountText,
            updatedText = updatedText,
            channelName = channelName.ifBlank { fallbackChannelName }
        )
    }

    private fun normalizePlaylistVideoCount(raw: String): String {
        val clean = raw.trim()
        if (clean.isBlank()) return ""
        val numericOnly = clean.replace(",", "").toIntOrNull()
        return when {
            numericOnly == 1 -> "1 video"
            numericOnly != null -> "$clean videos"
            else -> clean
        }
    }

    private fun extractPlaylistHeaderTitle(root: JSONObject): String {
        val header = root.optJSONObject("header") ?: return ""
        header.optJSONObject("playlistHeaderRenderer")?.let { phr ->
            val t = YouTubeFeedRepository.extractText(phr.optJSONObject("title")).trim()
            if (t.isNotBlank()) return t
        }
        val vmTitle = header.optJSONObject("pageHeaderRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("pageHeaderViewModel")
            ?.optJSONObject("title")
            ?.optJSONObject("dynamicTextViewModel")
            ?.optJSONObject("text")
            ?.optString("content")
            .orEmpty()
            .trim()
        if (vmTitle.isNotBlank()) return vmTitle
        return root.optJSONObject("metadata")
            ?.optJSONObject("playlistMetadataRenderer")
            ?.optString("title")
            .orEmpty()
            .trim()
    }

    private fun extractPlaylistHeaderSubtitle(root: JSONObject): String {
        val header = root.optJSONObject("header") ?: return ""
        header.optJSONObject("playlistHeaderRenderer")?.let { phr ->
            val owner = YouTubeFeedRepository.extractText(phr.optJSONObject("ownerText")).trim()
            val numVideos = YouTubeFeedRepository.extractText(phr.optJSONObject("numVideosText")).trim()
            val combined = listOf(owner, numVideos).filter { it.isNotBlank() }.joinToString("  •  ")
            if (combined.isNotBlank()) return combined
        }
        val metaRows = header.optJSONObject("pageHeaderRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("pageHeaderViewModel")
            ?.optJSONObject("metadata")
            ?.optJSONObject("contentMetadataViewModel")
            ?.optJSONArray("metadataRows")
        if (metaRows != null) {
            val collected = mutableListOf<String>()
            for (i in 0 until metaRows.length()) {
                val parts = metaRows.optJSONObject(i)?.optJSONArray("metadataParts") ?: continue
                for (j in 0 until parts.length()) {
                    val part = parts.optJSONObject(j)
                        ?.optJSONObject("text")
                        ?.optString("content")
                        .orEmpty()
                        .trim()
                    if (part.isNotBlank() && collected.size < 3) {
                        collected.add(part)
                    }
                }
            }
            if (collected.isNotEmpty()) return collected.joinToString("  •  ")
        }
        return ""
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
