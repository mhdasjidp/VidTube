package com.example.browser

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

@Immutable
data class ShortFeedItem(
    val videoId: String,
    val title: String,
    val channelName: String,
    val channelId: String = "",
    val channelAvatarUrl: String = "",
    val thumbnailUrl: String = "",
    val likeCountText: String = "",
    val commentCountText: String = "",
    val viewCountText: String = "",
    val reelWatchParams: String = ""
) {
    val resolvedThumbnailUrl: String
        get() = thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/$videoId/hq720.jpg" }

    val needsMetadataHydration: Boolean
        get() = title.isBlank() ||
            title.equals("YouTube Short", ignoreCase = true) ||
            channelName.isBlank() ||
            channelName.equals("Creator", ignoreCase = true) ||
            channelId.isBlank() ||
            channelAvatarUrl.isBlank() ||
            likeCountText.isBlank()

    fun toVideoFeedItem(): VideoFeedItem = VideoFeedItem(
        videoId = videoId,
        title = title.ifBlank { "YouTube Short" },
        channelName = channelName.ifBlank { "Creator" },
        channelAvatarUrl = channelAvatarUrl,
        thumbnailUrl = resolvedThumbnailUrl,
        durationText = "SHORTS",
        viewCountText = viewCountText,
        publishedTimeText = "",
        isLive = false,
        channelId = channelId
    )
}

@Immutable
data class ShortsFeedPage(
    val items: List<ShortFeedItem>,
    val continuationToken: String? = null
)

/**
 * Native YouTube InnerTube Shorts Repository.
 *
 * - Fetches Shorts streams natively via `reel/reel_watch_sequence` (reusing the signed-in
 *   session cookies/SAPISIDHASH headers when available, or Guest Mode seamlessly).
 * - Falls back automatically to Home/Trending Shorts shelves (`shortsLockupViewModel` /
 *   `reelItemRenderer`) and rotated `#shorts` search discovery so the feed is never empty.
 * - Hydrates lightweight sequence entries on-demand via `reel/reel_item_watch` (with
 *   `disablePlayerResponse = true`) and caches them in memory for zero-lag swiping.
 */
object YouTubeShortsRepository {

    private const val REEL_WATCH_SEQUENCE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/reel/reel_watch_sequence?prettyPrint=false"
    private const val REEL_ITEM_WATCH_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/reel/reel_item_watch?prettyPrint=false"
    private const val BROWSE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val SEARCH_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val NEXT_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"

    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")

    private val FALLBACK_SHORTS_QUERIES = listOf(
        "#shorts",
        "#shorts trending",
        "#shorts viral",
        "#shorts comedy",
        "#shorts music",
        "#shorts tech",
        "#shorts nature",
        "#shorts sports"
    )

    private val queryRotationCounter = AtomicInteger(0)
    private val hydratedMetadataCache = ConcurrentHashMap<String, ShortFeedItem>()

    fun getCachedShortMetadata(videoId: String): ShortFeedItem? {
        if (videoId.isBlank()) return null
        return hydratedMetadataCache[videoId]
    }

    /**
     * Loads an initial or continuation page of Shorts.
     */
    suspend fun fetchShortsFeed(
        seedShort: ShortFeedItem? = null,
        continuationToken: String? = null,
        excludeVideoIds: Set<String> = emptySet(),
        fallbackSeedVideoId: String? = null
    ): Result<ShortsFeedPage> = withContext(Dispatchers.IO) {
        runCatching {
            val collected = LinkedHashMap<String, ShortFeedItem>()
            var nextContinuation: String? = null

            fun addItem(rawItem: ShortFeedItem, allowExcluded: Boolean = false) {
                val vid = rawItem.videoId.trim()
                if (!VIDEO_ID_REGEX.matches(vid)) return
                if (!allowExcluded && vid in excludeVideoIds) return
                val cached = hydratedMetadataCache[vid]
                val merged = mergeShortMetadata(cached ?: rawItem, rawItem)
                val existing = collected[vid]
                val finalItem = if (existing != null) mergeShortMetadata(existing, merged) else merged
                collected[vid] = finalItem
                if (!finalItem.needsMetadataHydration) {
                    hydratedMetadataCache[vid] = finalItem
                }
            }

            if (seedShort != null && VIDEO_ID_REGEX.matches(seedShort.videoId.trim())) {
                addItem(seedShort, allowExcluded = true)
            }

            // 1. Primary path: InnerTube reel/reel_watch_sequence
            val primaryPage = when {
                !continuationToken.isNullOrBlank() -> {
                    executeReelWatchSequence(continuation = continuationToken)
                }
                seedShort != null && VIDEO_ID_REGEX.matches(seedShort.videoId.trim()) -> {
                    executeReelWatchSequence(
                        seedVideoId = seedShort.videoId.trim(),
                        sequenceParams = seedShort.reelWatchParams.takeIf { it.isNotBlank() }
                    )
                }
                !fallbackSeedVideoId.isNullOrBlank() && VIDEO_ID_REGEX.matches(fallbackSeedVideoId.trim()) -> {
                    executeReelWatchSequence(seedVideoId = fallbackSeedVideoId.trim())
                }
                else -> {
                    executeReelWatchSequence(seedless = true)
                }
            }

            primaryPage.items.forEach { addItem(it) }
            nextContinuation = primaryPage.continuationToken

            // 2. Fallback A: Discover Shorts from Home (`FEwhat_to_watch`) shelves, then seed sequence
            if (collected.size < 4) {
                val homeShorts = fetchShortsFromBrowse("FEwhat_to_watch")
                homeShorts.forEach { addItem(it) }

                if (nextContinuation.isNullOrBlank() && homeShorts.isNotEmpty()) {
                    val firstSeed = homeShorts.firstOrNull { it.videoId !in excludeVideoIds }
                        ?: homeShorts.first()
                    val seededSeq = executeReelWatchSequence(
                        seedVideoId = firstSeed.videoId,
                        sequenceParams = firstSeed.reelWatchParams.takeIf { it.isNotBlank() }
                    )
                    seededSeq.items.forEach { addItem(it) }
                    if (!seededSeq.continuationToken.isNullOrBlank()) {
                        nextContinuation = seededSeq.continuationToken
                    }
                }
            }

            // 3. Fallback B: Search rotated `#shorts` queries if still sparse
            if (collected.size < 6) {
                val queryIndex = Math.floorMod(
                    queryRotationCounter.getAndIncrement(),
                    FALLBACK_SHORTS_QUERIES.size
                )
                val query = FALLBACK_SHORTS_QUERIES[queryIndex]
                val searchedShorts = fetchShortsFromSearch(query)
                searchedShorts.forEach { addItem(it) }

                if (nextContinuation.isNullOrBlank() && searchedShorts.isNotEmpty()) {
                    val firstSeed = searchedShorts.firstOrNull { it.videoId !in excludeVideoIds }
                        ?: searchedShorts.first()
                    val seededSeq = executeReelWatchSequence(
                        seedVideoId = firstSeed.videoId,
                        sequenceParams = firstSeed.reelWatchParams.takeIf { it.isNotBlank() }
                    )
                    seededSeq.items.forEach { addItem(it) }
                    if (!seededSeq.continuationToken.isNullOrBlank()) {
                        nextContinuation = seededSeq.continuationToken
                    }
                }
            }

            // Hydrate the first item synchronously so initial Shorts screen displays rich title/channel immediately
            val resultList = collected.values.toMutableList()
            if (resultList.isNotEmpty() && resultList[0].needsMetadataHydration) {
                val hydratedFirst = hydrateShortMetadataBlocking(resultList[0])
                resultList[0] = hydratedFirst
            }

            ShortsFeedPage(
                items = resultList,
                continuationToken = nextContinuation
            )
        }
    }

    /**
     * Hydrates title, channel name/id/avatar, like count, and comment count for a single Short
     * via `reel/reel_item_watch` (with `disablePlayerResponse = true`) and falls back to `next`.
     */
    suspend fun hydrateShortMetadata(item: ShortFeedItem): ShortFeedItem = withContext(Dispatchers.IO) {
        hydrateShortMetadataBlocking(item)
    }

    private fun hydrateShortMetadataBlocking(item: ShortFeedItem): ShortFeedItem {
        val vid = item.videoId.trim()
        if (!VIDEO_ID_REGEX.matches(vid)) return item
        val cached = hydratedMetadataCache[vid]
        if (cached != null && !cached.needsMetadataHydration) {
            return mergeShortMetadata(item, cached)
        }

        var enriched = if (cached != null) mergeShortMetadata(item, cached) else item

        // Step 1: Lightweight `reel/reel_item_watch`
        runCatching {
            val payload = JSONObject().apply {
                put("context", YouTubeFeedRepository.buildWebContextJson())
                put(
                    "playerRequest",
                    JSONObject().apply {
                        put("videoId", vid)
                    }
                )
                put("disablePlayerResponse", true)
                if (enriched.reelWatchParams.isNotBlank()) {
                    put("params", enriched.reelWatchParams)
                }
            }
            val root = YouTubeFeedRepository.postInnerTubeJson(REEL_ITEM_WATCH_ENDPOINT, payload)
            if (root != null) {
                val parsed = parseShortFromReelItemWatch(vid, root, enriched.reelWatchParams)
                if (parsed != null) {
                    enriched = mergeShortMetadata(enriched, parsed)
                }
            }
        }

        // Step 2: If title/channel/likes still incomplete, fallback to standard `next` endpoint
        if (enriched.title.isBlank() ||
            enriched.title.equals("YouTube Short", ignoreCase = true) ||
            enriched.channelName.isBlank() ||
            enriched.channelName.equals("Creator", ignoreCase = true) ||
            enriched.channelId.isBlank()
        ) {
            runCatching {
                val payload = JSONObject().apply {
                    put("context", YouTubeFeedRepository.buildWebContextJson())
                    put("videoId", vid)
                }
                val root = YouTubeFeedRepository.postInnerTubeJson(NEXT_ENDPOINT, payload)
                if (root != null) {
                    val parsedFromNext = parseShortMetadataFromNext(vid, root)
                    if (parsedFromNext != null) {
                        enriched = mergeShortMetadata(enriched, parsedFromNext)
                    }
                }
            }
        }

        hydratedMetadataCache[vid] = enriched
        return enriched
    }

    private fun executeReelWatchSequence(
        seedVideoId: String? = null,
        sequenceParams: String? = null,
        continuation: String? = null,
        seedless: Boolean = false
    ): ShortsFeedPage {
        val payload = JSONObject().apply {
            put("context", YouTubeFeedRepository.buildWebContextJson())
            if (!continuation.isNullOrBlank()) {
                put("continuation", continuation)
            } else if (!seedVideoId.isNullOrBlank()) {
                put("videoId", seedVideoId)
                if (!sequenceParams.isNullOrBlank()) {
                    put("sequenceParams", sequenceParams)
                }
            } else if (seedless) {
                put("inputType", "REEL_WATCH_INPUT_TYPE_SEEDLESS")
            }
        }
        val root = YouTubeFeedRepository.postInnerTubeJson(REEL_WATCH_SEQUENCE_ENDPOINT, payload)
            ?: return ShortsFeedPage(emptyList(), null)

        val collected = LinkedHashMap<String, ShortFeedItem>()
        val entries = root.optJSONArray("entries")
        if (entries != null) {
            for (i in 0 until entries.length()) {
                val entry = entries.optJSONObject(i) ?: continue
                val cmd = entry.optJSONObject("command") ?: entry
                val endpoint = cmd.optJSONObject("reelWatchEndpoint") ?: continue
                val parsed = parseReelWatchEndpoint(endpoint) ?: continue
                val existing = collected[parsed.videoId]
                collected[parsed.videoId] = if (existing != null) mergeShortMetadata(existing, parsed) else parsed
            }
        }

        // Also walk root defensively in case InnerTube nests endpoints differently
        if (collected.isEmpty()) {
            walkJsonForShorts(root, collected)
        }

        val nextToken = extractSequenceContinuation(root)
        return ShortsFeedPage(
            items = collected.values.toList(),
            continuationToken = nextToken
        )
    }

    private fun fetchShortsFromBrowse(browseId: String): List<ShortFeedItem> {
        val payload = JSONObject().apply {
            put("context", YouTubeFeedRepository.buildWebContextJson())
            put("browseId", browseId)
        }
        val root = YouTubeFeedRepository.postInnerTubeJson(BROWSE_ENDPOINT, payload)
            ?: return emptyList()
        val collected = LinkedHashMap<String, ShortFeedItem>()
        walkJsonForShorts(root, collected)
        return collected.values.toList()
    }

    private fun fetchShortsFromSearch(query: String): List<ShortFeedItem> {
        val payload = JSONObject().apply {
            put("context", YouTubeFeedRepository.buildWebContextJson())
            put("query", query)
        }
        val root = YouTubeFeedRepository.postInnerTubeJson(SEARCH_ENDPOINT, payload)
            ?: return emptyList()
        val collected = LinkedHashMap<String, ShortFeedItem>()
        walkJsonForShorts(root, collected)
        return collected.values.toList()
    }

    private fun extractSequenceContinuation(root: JSONObject): String? {
        root.optString("continuation").trim().takeIf { it.isNotBlank() }?.let { return it }
        root.optJSONObject("continuationEndpoint")
            ?.optJSONObject("reelWatchSequenceEndpoint")
            ?.optString("continuation")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
        root.optJSONObject("continuationEndpoint")
            ?.optJSONObject("continuationCommand")
            ?.optString("token")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
        return null
    }

    private fun walkJsonForShorts(
        node: Any?,
        out: LinkedHashMap<String, ShortFeedItem>
    ) {
        when (node) {
            is JSONObject -> {
                node.optJSONObject("shortsLockupViewModel")?.let { lockup ->
                    parseShortsLockupViewModel(lockup)?.let { item ->
                        val prev = out[item.videoId]
                        out[item.videoId] = if (prev != null) mergeShortMetadata(prev, item) else item
                    }
                }
                node.optJSONObject("reelItemRenderer")?.let { reelItem ->
                    parseReelItemRenderer(reelItem)?.let { item ->
                        val prev = out[item.videoId]
                        out[item.videoId] = if (prev != null) mergeShortMetadata(prev, item) else item
                    }
                }
                node.optJSONObject("reelWatchEndpoint")?.let { ep ->
                    parseReelWatchEndpoint(ep)?.let { item ->
                        val prev = out[item.videoId]
                        out[item.videoId] = if (prev != null) mergeShortMetadata(prev, item) else item
                    }
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key == "shortsLockupViewModel" || key == "reelItemRenderer" || key == "reelWatchEndpoint") {
                        continue
                    }
                    walkJsonForShorts(node.opt(key), out)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    walkJsonForShorts(node.opt(i), out)
                }
            }
        }
    }

    private fun parseShortsLockupViewModel(lockup: JSONObject): ShortFeedItem? {
        val reelEndpoint = lockup.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")
            ?.optJSONObject("reelWatchEndpoint")
            ?: lockup.optJSONObject("navigationEndpoint")?.optJSONObject("reelWatchEndpoint")
        val videoId = reelEndpoint?.optString("videoId")?.trim()
            ?.takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: lockup.optString("entityId").removePrefix("shorts-shelf-item-").trim()
                .takeIf { VIDEO_ID_REGEX.matches(it) }
            ?: return null

        val overlayMetadata = lockup.optJSONObject("overlayMetadata")
        val title = overlayMetadata?.optJSONObject("primaryText")?.optString("content").orEmpty().trim()
            .ifBlank { YouTubeFeedRepository.extractText(overlayMetadata?.optJSONObject("primaryText")) }
            .ifBlank { lockup.optString("accessibilityText").substringBefore(",").trim() }
        val viewCountText = overlayMetadata?.optJSONObject("secondaryText")?.optString("content").orEmpty().trim()
            .ifBlank { YouTubeFeedRepository.extractText(overlayMetadata?.optJSONObject("secondaryText")) }

        val thumbUrl = extractBestThumbnailUrl(
            lockup.optJSONObject("thumbnailViewModel")?.optJSONObject("image")?.optJSONArray("sources")
                ?: lockup.optJSONObject("thumbnail")?.optJSONArray("sources")
                ?: reelEndpoint?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        )
        val params = reelEndpoint?.optString("params").orEmpty().trim()

        return ShortFeedItem(
            videoId = videoId,
            title = title,
            channelName = "",
            thumbnailUrl = thumbUrl,
            viewCountText = viewCountText,
            reelWatchParams = params
        )
    }

    private fun parseReelItemRenderer(reelItem: JSONObject): ShortFeedItem? {
        val ep = reelItem.optJSONObject("navigationEndpoint")?.optJSONObject("reelWatchEndpoint")
        val videoId = reelItem.optString("videoId").trim()
            .ifBlank { ep?.optString("videoId").orEmpty().trim() }
        if (!VIDEO_ID_REGEX.matches(videoId)) return null

        val title = YouTubeFeedRepository.extractText(reelItem.optJSONObject("headline")).trim()
        val viewCountText = YouTubeFeedRepository.extractText(reelItem.optJSONObject("viewCountText")).trim()
        val thumbUrl = extractBestThumbnailUrl(
            reelItem.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                ?: ep?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        )
        val params = ep?.optString("params").orEmpty().trim()

        return ShortFeedItem(
            videoId = videoId,
            title = title,
            channelName = "",
            thumbnailUrl = thumbUrl,
            viewCountText = viewCountText,
            reelWatchParams = params
        )
    }

    private fun parseReelWatchEndpoint(endpoint: JSONObject): ShortFeedItem? {
        val videoId = endpoint.optString("videoId").trim()
        if (!VIDEO_ID_REGEX.matches(videoId)) return null

        val params = endpoint.optString("params").orEmpty().trim()
        val thumbUrl = extractBestThumbnailUrl(
            endpoint.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        )
        val overlay = endpoint.optJSONObject("overlay")?.optJSONObject("reelPlayerOverlayRenderer")
        val parsedOverlay = if (overlay != null) {
            parseReelPlayerOverlayRenderer(videoId, overlay, thumbUrl, params)
        } else {
            null
        }
        return parsedOverlay ?: ShortFeedItem(
            videoId = videoId,
            title = "",
            channelName = "",
            thumbnailUrl = thumbUrl,
            reelWatchParams = params
        )
    }

    private fun parseShortFromReelItemWatch(
        videoId: String,
        root: JSONObject,
        params: String
    ): ShortFeedItem? {
        val overlay = root.optJSONObject("overlay")?.optJSONObject("reelPlayerOverlayRenderer")
        val fromOverlay = if (overlay != null) {
            parseReelPlayerOverlayRenderer(videoId, overlay, "", params)
        } else {
            null
        }
        val replacement = root.optJSONObject("replacementEndpoint")?.optJSONObject("reelWatchEndpoint")
        val thumbFromReplacement = extractBestThumbnailUrl(
            replacement?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        )
        val base = fromOverlay ?: ShortFeedItem(
            videoId = videoId,
            title = "",
            channelName = "",
            thumbnailUrl = thumbFromReplacement,
            reelWatchParams = params
        )
        return if (base.thumbnailUrl.isBlank() && thumbFromReplacement.isNotBlank()) {
            base.copy(thumbnailUrl = thumbFromReplacement)
        } else {
            base
        }
    }

    private fun parseReelPlayerOverlayRenderer(
        videoId: String,
        overlay: JSONObject,
        fallbackThumbUrl: String,
        params: String
    ): ShortFeedItem {
        var title = ""
        var channelName = ""
        var channelId = ""
        var channelAvatarUrl = ""
        var likeCountText = ""
        var commentCountText = ""
        var viewCountText = ""

        // Legacy header renderer
        val header = overlay.optJSONObject("reelPlayerHeaderSupportedRenderers")
            ?.optJSONObject("reelPlayerHeaderRenderer")
        if (header != null) {
            title = YouTubeFeedRepository.extractText(header.optJSONObject("reelTitleText")).trim()
            channelName = YouTubeFeedRepository.extractText(header.optJSONObject("channelTitleText")).trim()
            channelId = header.optJSONObject("channelNavigationEndpoint")
                ?.optJSONObject("browseEndpoint")
                ?.optString("browseId")
                .orEmpty()
                .trim()
            channelAvatarUrl = extractBestThumbnailUrl(
                header.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")
            )
            viewCountText = YouTubeFeedRepository.extractText(header.optJSONObject("timestampText")).trim()
        }

        // Modern metapanel (`reelMetapanelViewModel`)
        val metapanelItems = overlay.optJSONObject("metapanel")
            ?.optJSONObject("reelMetapanelViewModel")
            ?.optJSONArray("metadataItems")
        if (metapanelItems != null) {
            for (i in 0 until metapanelItems.length()) {
                val itemObj = metapanelItems.optJSONObject(i) ?: continue
                itemObj.optJSONObject("shortsVideoTitleViewModel")?.let { titleVm ->
                    val candidate = titleVm.optJSONObject("text")?.optString("content").orEmpty().trim()
                    if (candidate.isNotBlank()) title = candidate
                }
                itemObj.optJSONObject("reelChannelBarViewModel")?.let { chVm ->
                    val chName = chVm.optJSONObject("channelName")?.optString("content").orEmpty().trim()
                        .removePrefix("@")
                    if (chName.isNotBlank()) channelName = chName
                    val chId = chVm.optJSONObject("channelName")
                        ?.optJSONArray("commandRuns")
                        ?.optJSONObject(0)
                        ?.optJSONObject("onTap")
                        ?.optJSONObject("innertubeCommand")
                        ?.optJSONObject("browseEndpoint")
                        ?.optString("browseId")
                        .orEmpty()
                        .trim()
                        .ifBlank {
                            chVm.optJSONObject("channelBarEndpoint")
                                ?.optJSONObject("browseEndpoint")
                                ?.optString("browseId")
                                .orEmpty()
                                .trim()
                        }
                    if (chId.isNotBlank()) channelId = chId
                    val avatar = extractBestThumbnailUrl(
                        chVm.optJSONObject("avatarViewModel")
                            ?.optJSONObject("image")
                            ?.optJSONArray("sources")
                            ?: chVm.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")
                    )
                    if (avatar.isNotBlank()) channelAvatarUrl = avatar
                }
            }
        }

        // Like count (legacy + ViewModel)
        val likeButton = overlay.optJSONObject("likeButton")
        if (likeButton != null) {
            likeCountText = extractLikeCountFromNode(likeButton)
        }

        // Comment count (legacy + ViewModel)
        val commentsButton = overlay.optJSONObject("viewCommentsButton")
        if (commentsButton != null) {
            commentCountText = YouTubeFeedRepository.extractText(
                commentsButton.optJSONObject("buttonRenderer")?.optJSONObject("text")
            ).trim().ifBlank {
                commentsButton.optJSONObject("buttonViewModel")?.optString("title").orEmpty().trim()
            }
        }

        return ShortFeedItem(
            videoId = videoId,
            title = title,
            channelName = channelName,
            channelId = channelId,
            channelAvatarUrl = channelAvatarUrl,
            thumbnailUrl = fallbackThumbUrl,
            likeCountText = likeCountText,
            commentCountText = commentCountText,
            viewCountText = viewCountText,
            reelWatchParams = params
        )
    }

    private fun extractLikeCountFromNode(node: JSONObject): String {
        node.optJSONObject("likeButtonRenderer")?.let { renderer ->
            val direct = YouTubeFeedRepository.extractText(renderer.optJSONObject("likeCountText")).trim()
            if (direct.isNotBlank()) return direct
            val tooltip = renderer.optString("likeCountTooltip").trim()
            if (tooltip.isNotBlank()) return tooltip
        }
        // Newer likeButtonViewModel -> toggleButtonViewModel -> defaultButtonViewModel -> buttonViewModel.title
        val vmTitle = node.optJSONObject("likeButtonViewModel")
            ?.optJSONObject("toggleButtonViewModel")
            ?.optJSONObject("toggleButtonViewModel")
            ?.optJSONObject("defaultButtonViewModel")
            ?.optJSONObject("buttonViewModel")
            ?.optString("title")
            .orEmpty()
            .trim()
        if (vmTitle.isNotBlank() && !vmTitle.equals("Like", ignoreCase = true)) {
            return vmTitle
        }
        val factoid = node.optJSONObject("likeButtonViewModel")
            ?.optJSONObject("likeStatusEntity")
            ?.optString("likeCount")
            .orEmpty()
            .trim()
        return factoid
    }

    private fun parseShortMetadataFromNext(videoId: String, root: JSONObject): ShortFeedItem? {
        var title = ""
        var channelName = ""
        var channelId = ""
        var channelAvatarUrl = ""
        var likeCountText = ""
        var viewCountText = ""

        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("videoPrimaryInfoRenderer")?.let { primary ->
                        if (title.isBlank()) {
                            title = YouTubeFeedRepository.extractText(primary.optJSONObject("title")).trim()
                        }
                        if (viewCountText.isBlank()) {
                            viewCountText = YouTubeFeedRepository.extractText(
                                primary.optJSONObject("viewCount")
                                    ?.optJSONObject("videoViewCountRenderer")
                                    ?.optJSONObject("shortViewCount")
                            ).trim()
                        }
                    }
                    node.optJSONObject("videoSecondaryInfoRenderer")?.let { secondary ->
                        val owner = secondary.optJSONObject("owner")?.optJSONObject("videoOwnerRenderer")
                        if (owner != null) {
                            if (channelName.isBlank()) {
                                channelName = YouTubeFeedRepository.extractText(owner.optJSONObject("title")).trim()
                            }
                            if (channelId.isBlank()) {
                                channelId = owner.optJSONObject("navigationEndpoint")
                                    ?.optJSONObject("browseEndpoint")
                                    ?.optString("browseId")
                                    .orEmpty()
                                    .trim()
                            }
                            if (channelAvatarUrl.isBlank()) {
                                channelAvatarUrl = extractBestThumbnailUrl(
                                    owner.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                                )
                            }
                        }
                    }
                    if (likeCountText.isBlank()) {
                        node.optJSONObject("segmentedLikeDislikeButtonViewModel")
                            ?.optJSONObject("likeButtonViewModel")
                            ?.optJSONObject("likeButtonViewModel")
                            ?.optJSONObject("toggleButtonViewModel")
                            ?.optJSONObject("toggleButtonViewModel")
                            ?.optJSONObject("defaultButtonViewModel")
                            ?.optJSONObject("buttonViewModel")
                            ?.optString("title")
                            ?.trim()
                            ?.takeIf { it.isNotBlank() && !it.equals("Like", ignoreCase = true) }
                            ?.let { likeCountText = it }
                    }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        walk(node.opt(keys.next()))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walk(node.opt(i))
                    }
                }
            }
        }

        walk(root)
        if (title.isBlank() && channelName.isBlank() && channelId.isBlank()) return null
        return ShortFeedItem(
            videoId = videoId,
            title = title,
            channelName = channelName,
            channelId = channelId,
            channelAvatarUrl = channelAvatarUrl,
            likeCountText = likeCountText,
            viewCountText = viewCountText
        )
    }

    private fun extractBestThumbnailUrl(array: JSONArray?): String {
        if (array == null || array.length() == 0) return ""
        var bestUrl = ""
        var bestScore = -1
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawUrl = obj.optString("url").trim()
            if (rawUrl.isBlank()) continue
            val w = obj.optInt("width", 0)
            val h = obj.optInt("height", 0)
            val score = (w * h).coerceAtLeast(i)
            if (score >= bestScore) {
                bestScore = score
                bestUrl = rawUrl
            }
        }
        return if (bestUrl.isNotBlank()) YouTubeFeedRepository.normalizeImageUrl(bestUrl) else ""
    }

    private fun mergeShortMetadata(base: ShortFeedItem, incoming: ShortFeedItem): ShortFeedItem {
        return ShortFeedItem(
            videoId = base.videoId.ifBlank { incoming.videoId },
            title = incoming.title.takeIf { it.isNotBlank() && !it.equals("YouTube Short", ignoreCase = true) }
                ?: base.title,
            channelName = incoming.channelName.takeIf { it.isNotBlank() && !it.equals("Creator", ignoreCase = true) }
                ?: base.channelName,
            channelId = incoming.channelId.ifBlank { base.channelId },
            channelAvatarUrl = incoming.channelAvatarUrl.ifBlank { base.channelAvatarUrl },
            thumbnailUrl = incoming.thumbnailUrl.ifBlank { base.thumbnailUrl },
            likeCountText = incoming.likeCountText.ifBlank { base.likeCountText },
            commentCountText = incoming.commentCountText.ifBlank { base.commentCountText },
            viewCountText = incoming.viewCountText.ifBlank { base.viewCountText },
            reelWatchParams = incoming.reelWatchParams.ifBlank { base.reelWatchParams }
        )
    }
}
