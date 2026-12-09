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
    val isShortsOnly: Boolean = false,
    val isPersonalSection: Boolean = false
) {
    HOME(
        label = "Home",
        browseId = "FEwhat_to_watch",
        defaultQuery = "trending popular videos today",
        isPersonalSection = true
    ),
    SUBSCRIPTIONS(
        label = "Subscriptions",
        browseId = "FEsubscriptions",
        defaultQuery = "latest channel uploads today",
        isPersonalSection = true
    ),
    HISTORY(
        label = "History",
        browseId = "FEhistory",
        defaultQuery = "recently watched videos",
        isPersonalSection = true
    ),
    WATCH_LATER(
        label = "Watch Later",
        browseId = "VLWL",
        defaultQuery = "watch later videos",
        isPersonalSection = true
    ),
    LIKED(
        label = "Liked",
        browseId = "VLLL",
        defaultQuery = "liked videos playlist",
        isPersonalSection = true
    ),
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
    );

    companion object {
        /**
         * Strict Guest-First & Signed-In Tab Filter:
         * - When signed out (`isSignedIn == false`), returns ONLY public guest categories (zero locked tabs or login nags).
         * - When signed in (`isSignedIn == true`), returns STRICTLY the 5 personal sections in order:
         *   1. Home (`FEwhat_to_watch`), 2. Subscriptions (`FEsubscriptions`), 3. History (`FEhistory`),
         *   4. Watch Later (`VLWL`), 5. Liked (`VLLL`).
         */
        fun visibleCategories(isSignedIn: Boolean): List<VideoFeedCategory> {
            return if (isSignedIn) {
                listOf(
                    HOME,
                    SUBSCRIPTIONS,
                    HISTORY,
                    WATCH_LATER,
                    LIKED
                )
            } else {
                entries.filter { !it.isPersonalSection }
            }
        }
    }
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

enum class CommentSortOrder(val label: String) {
    TOP("Top"),
    NEWEST("Newest")
}

data class YouTubeCommentItem(
    val commentId: String,
    val authorName: String,
    val authorAvatarUrl: String,
    val publishedTimeText: String,
    val contentText: String,
    val likeCountText: String,
    val replyCount: Int = 0,
    val replyCountText: String = "",
    val repliesContinuationToken: String? = null,
    val isPinned: Boolean = false,
    val hasCreatorHeart: Boolean = false
)

data class VideoCommentsPage(
    val comments: List<YouTubeCommentItem>,
    val nextContinuationToken: String? = null,
    val totalCountText: String = "",
    val topCommentsToken: String? = null,
    val newestCommentsToken: String? = null,
    val commentsDisabled: Boolean = false
)

data class VideoCommentRepliesPage(
    val replies: List<YouTubeCommentItem>,
    val nextContinuationToken: String? = null
)

/**
 * Pure-Kotlin InnerTube Feed, Search, Personal Library, Related-Videos & Native Comments Service (`YouTubeFeedRepository.kt`).
 *
 * Queries `youtubei/v1/browse`, `youtubei/v1/search`, and `youtubei/v1/next` asynchronously on
 * [Dispatchers.IO] using [OkHttpClient] and [JSONObject] without any third-party wrapper library.
 */
object YouTubeFeedRepository {

    private const val BROWSE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val SEARCH_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val NEXT_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"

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

    fun clearCache() {
        feedCache.clear()
    }

    /**
     * Fetches the feed for [category] or custom [searchQuery].
     *
     * - When signed in, attaches `SAPISIDHASH` headers via [YouTubeAuthManager.buildAuthHeaders] and supports
     *   `FEwhat_to_watch` (`Home`), `FEsubscriptions` (`Subscriptions`), `FEhistory` (`History`), `VLWL` (`Watch Later`),
     *   and `VLLL` (`Liked`).
     * - When signed out (Guest Mode), `buildAuthHeaders()` returns an empty map and VidTube operates as a clean
     *   anonymous client.
     */
    suspend fun fetchFeed(
        category: VideoFeedCategory,
        searchQuery: String = "",
        continuationToken: String? = null,
        forceRefresh: Boolean = false
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runCatching {
            val signedIn = YouTubeAuthManager.isSignedIn()
            val effectiveCategory = if (!signedIn && category.isPersonalSection) {
                VideoFeedCategory.ALL
            } else {
                category
            }

            val cleanQuery = searchQuery.trim()
            val authPrefix = if (signedIn) "auth" else "guest"
            val cacheKey = if (cleanQuery.isNotEmpty()) {
                "$authPrefix:search:${cleanQuery.lowercase()}"
            } else {
                "$authPrefix:cat:${effectiveCategory.name}"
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
                    if (effectiveCategory.browseId != null && cleanQuery.isEmpty()) {
                        val browseContPage = executeBrowseRequest(
                            browseId = null,
                            continuationToken = continuationToken
                        )
                        if (browseContPage.items.isNotEmpty()) {
                            browseContPage
                        } else {
                            executeSearchRequest(
                                query = null,
                                continuationToken = continuationToken,
                                isShortsFilter = effectiveCategory.isShortsOnly
                            )
                        }
                    } else {
                        val searchContPage = executeSearchRequest(
                            query = null,
                            continuationToken = continuationToken,
                            isShortsFilter = effectiveCategory.isShortsOnly && cleanQuery.isEmpty()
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
                }

                // 2. Explicit user search query
                cleanQuery.isNotEmpty() -> {
                    executeSearchRequest(
                        query = cleanQuery,
                        continuationToken = null,
                        isShortsFilter = false
                    )
                }

                // 3. Personal Signed-In Sections (Home, Subscriptions, History, Watch Later, Liked)
                effectiveCategory.isPersonalSection && effectiveCategory.browseId != null -> {
                    val personalPage = runCatching {
                        executeBrowseRequest(
                            browseId = effectiveCategory.browseId,
                            continuationToken = null
                        )
                    }.getOrNull()

                    if (personalPage != null && (personalPage.items.isNotEmpty() || effectiveCategory != VideoFeedCategory.HOME)) {
                        personalPage
                    } else {
                        // Only fall back for HOME if FEwhat_to_watch returned empty on a brand-new account
                        val trendingFallback = runCatching {
                            executeBrowseRequest(browseId = "FEtrending", continuationToken = null)
                        }.getOrNull()
                        if (trendingFallback != null && trendingFallback.items.isNotEmpty()) {
                            trendingFallback
                        } else {
                            executeSearchRequest(
                                query = effectiveCategory.defaultQuery,
                                continuationToken = null,
                                isShortsFilter = false
                            )
                        }
                    }
                }

                // 4. "All" or "Trending" browse with automatic search fallback
                effectiveCategory.browseId != null -> {
                    val primaryBrowseId = if (signedIn && effectiveCategory == VideoFeedCategory.ALL) {
                        "FEwhat_to_watch"
                    } else {
                        effectiveCategory.browseId
                    }
                    val browsePage = runCatching {
                        executeBrowseRequest(browseId = primaryBrowseId, continuationToken = null)
                    }.getOrNull()

                    if (browsePage != null && browsePage.items.size >= 4) {
                        browsePage
                    } else {
                        val secondTry = if (primaryBrowseId != effectiveCategory.browseId) {
                            runCatching {
                                executeBrowseRequest(browseId = effectiveCategory.browseId, continuationToken = null)
                            }.getOrNull()
                        } else {
                            null
                        }
                        if (secondTry != null && secondTry.items.size >= 4) {
                            secondTry
                        } else {
                            executeSearchRequest(
                                query = effectiveCategory.defaultQuery,
                                continuationToken = null,
                                isShortsFilter = false
                            )
                        }
                    }
                }

                // 5. Category chip filter (Shorts, Music, Gaming, News, Tech, Education)
                else -> {
                    executeSearchRequest(
                        query = effectiveCategory.defaultQuery,
                        continuationToken = null,
                        isShortsFilter = effectiveCategory.isShortsOnly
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

    /**
     * Pure-Kotlin Native Video Comments fetcher on [Dispatchers.IO].
     * Works in BOTH Guest Mode (zero auth headers) and Signed-In Mode.
     *
     * - When [explicitContinuationToken] is null, calls `POST https://www.youtube.com/youtubei/v1/next` with [videoId]
     *   to extract the comments continuation token (`comment-item-section` / `comments-section` / `engagement-panel-comments-section`),
     *   comment count label, and **Top comments** / **Newest first** sort tokens, then fetches the first page of comments.
     * - When [explicitContinuationToken] is provided (for sort switching or **"Load more comments"** pagination),
     *   directly fetches that continuation token from `youtubei/v1/next`.
     */
    suspend fun fetchVideoComments(
        videoId: String,
        sortOrder: CommentSortOrder = CommentSortOrder.TOP,
        explicitContinuationToken: String? = null,
        knownTotalCountText: String = "",
        knownTopToken: String? = null,
        knownNewestToken: String? = null
    ): Result<VideoCommentsPage> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanId = videoId.trim()
            if (cleanId.isEmpty() && explicitContinuationToken.isNullOrBlank()) {
                return@runCatching VideoCommentsPage(comments = emptyList())
            }

            if (!explicitContinuationToken.isNullOrBlank()) {
                val page = executeCommentsContinuationRequest(
                    continuationToken = explicitContinuationToken,
                    fallbackCountText = knownTotalCountText,
                    fallbackTopToken = knownTopToken,
                    fallbackNewestToken = knownNewestToken
                )
                return@runCatching page
            }

            // Step 1: Call /youtubei/v1/next with videoId to discover comments continuation tokens & header metadata
            val nextPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("videoId", cleanId)
            }
            val nextRoot = postInnerTubeJson(NEXT_ENDPOINT, nextPayload)
                ?: return@runCatching VideoCommentsPage(comments = emptyList())

            val extractedMeta = extractCommentsEntryMetadataFromNext(nextRoot)
            if (extractedMeta.commentsDisabled) {
                return@runCatching VideoCommentsPage(
                    comments = emptyList(),
                    totalCountText = extractedMeta.commentCountText,
                    commentsDisabled = true
                )
            }

            val initialToken = when (sortOrder) {
                CommentSortOrder.NEWEST -> extractedMeta.newestToken ?: extractedMeta.defaultToken ?: extractedMeta.topToken
                CommentSortOrder.TOP -> extractedMeta.topToken ?: extractedMeta.defaultToken ?: extractedMeta.newestToken
            }

            if (initialToken.isNullOrBlank()) {
                return@runCatching VideoCommentsPage(
                    comments = emptyList(),
                    totalCountText = extractedMeta.commentCountText,
                    commentsDisabled = true
                )
            }

            // Step 2: Fetch the comments continuation payload
            val firstPage = executeCommentsContinuationRequest(
                continuationToken = initialToken,
                fallbackCountText = extractedMeta.commentCountText,
                fallbackTopToken = extractedMeta.topToken,
                fallbackNewestToken = extractedMeta.newestToken
            )

            // If user requested NEWEST and the newest token was only discovered in the commentsHeaderRenderer
            // of the first continuation response, immediately load the newest token
            if (sortOrder == CommentSortOrder.NEWEST &&
                extractedMeta.newestToken.isNullOrBlank() &&
                !firstPage.newestCommentsToken.isNullOrBlank() &&
                firstPage.newestCommentsToken != initialToken
            ) {
                return@runCatching executeCommentsContinuationRequest(
                    continuationToken = firstPage.newestCommentsToken,
                    fallbackCountText = firstPage.totalCountText.ifBlank { extractedMeta.commentCountText },
                    fallbackTopToken = firstPage.topCommentsToken ?: extractedMeta.topToken,
                    fallbackNewestToken = firstPage.newestCommentsToken
                )
            }

            firstPage
        }
    }

    /**
     * Expands replies for a comment thread (`"View X replies"`) or loads more replies via [continuationToken].
     */
    suspend fun fetchCommentReplies(
        continuationToken: String
    ): Result<VideoCommentRepliesPage> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanToken = continuationToken.trim()
            if (cleanToken.isEmpty()) {
                return@runCatching VideoCommentRepliesPage(emptyList(), null)
            }
            val page = executeCommentsContinuationRequest(
                continuationToken = cleanToken,
                fallbackCountText = "",
                fallbackTopToken = null,
                fallbackNewestToken = null
            )
            VideoCommentRepliesPage(
                replies = page.comments,
                nextContinuationToken = page.nextContinuationToken
            )
        }
    }

    private data class CommentsEntryMeta(
        val defaultToken: String? = null,
        val topToken: String? = null,
        val newestToken: String? = null,
        val commentCountText: String = "",
        val commentsDisabled: Boolean = false
    )

    private fun extractCommentsEntryMetadataFromNext(root: JSONObject): CommentsEntryMeta {
        var defaultToken: String? = null
        var topToken: String? = null
        var newestToken: String? = null
        var commentCountText = ""
        var commentsDisabled = false

        // 1. Check engagementPanels for `engagement-panel-comments-section`
        val panels = root.optJSONArray("engagementPanels")
        if (panels != null) {
            for (i in 0 until panels.length()) {
                val panel = panels.optJSONObject(i)
                    ?.optJSONObject("engagementPanelSectionListRenderer")
                    ?: continue
                val panelId = panel.optString("panelIdentifier")
                    .ifBlank { panel.optString("targetId") }
                if (!panelId.contains("comment", ignoreCase = true)) continue

                val header = panel.optJSONObject("header")
                    ?.optJSONObject("engagementPanelTitleHeaderRenderer")
                if (header != null) {
                    val countCandidate = extractText(header.optJSONObject("contextualInfo")).trim()
                    if (countCandidate.isNotBlank()) {
                        commentCountText = countCandidate
                    }
                    val subMenuItems = header.optJSONObject("menu")
                        ?.optJSONObject("sortFilterSubMenuRenderer")
                        ?.optJSONArray("subMenuItems")
                    if (subMenuItems != null) {
                        for (j in 0 until subMenuItems.length()) {
                            val subItem = subMenuItems.optJSONObject(j) ?: continue
                            val title = subItem.optString("title").trim()
                            val token = subItem.optJSONObject("serviceEndpoint")
                                ?.optJSONObject("continuationCommand")
                                ?.optString("token")
                                ?.takeIf { it.isNotBlank() }
                                ?: subItem.optJSONObject("continuation")
                                    ?.optJSONObject("reloadContinuationData")
                                    ?.optString("continuation")
                                    ?.takeIf { it.isNotBlank() }
                                ?: continue
                            when {
                                title.contains("new", ignoreCase = true) || j == 1 -> newestToken = token
                                title.contains("top", ignoreCase = true) || j == 0 -> topToken = token
                            }
                        }
                    }
                }

                val tokenInPanel = findFirstContinuationToken(panel.optJSONObject("content"))
                if (!tokenInPanel.isNullOrBlank()) {
                    defaultToken = tokenInPanel
                }
            }
        }

        // 2. Walk contents for `itemSectionRenderer` with `sectionIdentifier == "comment-item-section"`
        //    or `targetId == "comments-section"`, or `commentsEntryPointHeaderRenderer`
        fun walkForCommentSection(node: Any?, depth: Int) {
            if (node == null || depth > 26) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("commentsEntryPointHeaderRenderer")?.let { entryHeader ->
                        if (commentCountText.isBlank()) {
                            commentCountText = extractText(entryHeader.optJSONObject("commentCount")).trim()
                        }
                    }

                    node.optJSONObject("itemSectionRenderer")?.let { isr ->
                        val sectionId = isr.optString("sectionIdentifier")
                        val targetId = isr.optString("targetId")
                        if (sectionId == "comment-item-section" ||
                            targetId == "comments-section" ||
                            sectionId.contains("comment", ignoreCase = true)
                        ) {
                            val tok = findFirstContinuationToken(isr)
                            if (!tok.isNullOrBlank() && defaultToken.isNullOrBlank()) {
                                defaultToken = tok
                            }
                            val rawIsr = isr.toString()
                            if (rawIsr.contains("Comments are turned off", ignoreCase = true)) {
                                commentsDisabled = true
                            }
                        }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        walkForCommentSection(node.opt(k), depth + 1)
                    }
                }

                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walkForCommentSection(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walkForCommentSection(root.optJSONObject("contents"), 0)

        return CommentsEntryMeta(
            defaultToken = defaultToken ?: topToken ?: newestToken,
            topToken = topToken,
            newestToken = newestToken,
            commentCountText = commentCountText,
            commentsDisabled = commentsDisabled && defaultToken == null && topToken == null
        )
    }

    private fun executeCommentsContinuationRequest(
        continuationToken: String,
        fallbackCountText: String,
        fallbackTopToken: String?,
        fallbackNewestToken: String?
    ): VideoCommentsPage {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("continuation", continuationToken)
        }
        val root = postInnerTubeJson(NEXT_ENDPOINT, payload)
            ?: return VideoCommentsPage(
                comments = emptyList(),
                totalCountText = fallbackCountText,
                topCommentsToken = fallbackTopToken,
                newestCommentsToken = fallbackNewestToken
            )
        return parseCommentsContinuationResponse(
            root = root,
            fallbackCountText = fallbackCountText,
            fallbackTopToken = fallbackTopToken,
            fallbackNewestToken = fallbackNewestToken
        )
    }

    /**
     * Parses BOTH:
     * 1. Modern `frameworkUpdates.entityBatchUpdate.mutations[*].payload.commentEntityPayload`
     *    (matched with `commentKey` from `commentThreadRenderer.commentViewModel.commentViewModel.commentKey`
     *    or `commentViewModel.commentKey` inside `onResponseReceivedEndpoints`), AND
     * 2. Legacy `commentThreadRenderer.comment.commentRenderer` / `commentRenderer`.
     */
    internal fun parseCommentsContinuationResponse(
        root: JSONObject,
        fallbackCountText: String = "",
        fallbackTopToken: String? = null,
        fallbackNewestToken: String? = null
    ): VideoCommentsPage {
        // 1. Index all modern `commentEntityPayload` and `engagementToolbarStateEntityPayload` mutations
        val entityByKey = LinkedHashMap<String, JSONObject>()
        val entityByCommentId = LinkedHashMap<String, JSONObject>()
        val heartedStateKeys = HashSet<String>()

        val mutations = root.optJSONObject("frameworkUpdates")
            ?.optJSONObject("entityBatchUpdate")
            ?.optJSONArray("mutations")

        if (mutations != null) {
            for (i in 0 until mutations.length()) {
                val mutation = mutations.optJSONObject(i) ?: continue
                val entityKey = mutation.optString("entityKey").trim()
                val payload = mutation.optJSONObject("payload") ?: continue

                payload.optJSONObject("engagementToolbarStateEntityPayload")?.let { toolbarState ->
                    if (toolbarState.optString("heartState")
                            .equals("TOOLBAR_HEART_STATE_HEARTED", ignoreCase = true)
                    ) {
                        if (entityKey.isNotEmpty()) heartedStateKeys.add(entityKey)
                    }
                }

                payload.optJSONObject("commentEntityPayload")?.let { cep ->
                    val cepKey = cep.optString("key").trim().ifEmpty { entityKey }
                    val commentId = cep.optJSONObject("properties")?.optString("commentId").orEmpty().trim()
                    if (entityKey.isNotEmpty()) {
                        entityByKey[entityKey] = cep
                    }
                    if (cepKey.isNotEmpty()) {
                        entityByKey[cepKey] = cep
                    }
                    if (commentId.isNotEmpty()) {
                        entityByCommentId[commentId] = cep
                    }
                }
            }
        }

        var totalCountText = fallbackCountText
        var topToken: String? = fallbackTopToken
        var newestToken: String? = fallbackNewestToken
        var nextContinuationToken: String? = null
        val collectedComments = LinkedHashMap<String, YouTubeCommentItem>()

        fun processContinuationItemsArray(itemsArray: JSONArray?) {
            if (itemsArray == null) return
            for (i in 0 until itemsArray.length()) {
                val itemObj = itemsArray.optJSONObject(i) ?: continue

                // A. Header with total comment count and Top / Newest sort tokens
                itemObj.optJSONObject("commentsHeaderRenderer")?.let { header ->
                    val countStr = extractText(header.optJSONObject("countText"))
                        .ifBlank { extractText(header.optJSONObject("commentsCount")) }
                        .trim()
                    if (countStr.isNotBlank()) {
                        totalCountText = countStr
                    }
                    val subMenuItems = header.optJSONObject("sortMenu")
                        ?.optJSONObject("sortFilterSubMenuRenderer")
                        ?.optJSONArray("subMenuItems")
                    if (subMenuItems != null) {
                        for (j in 0 until subMenuItems.length()) {
                            val sub = subMenuItems.optJSONObject(j) ?: continue
                            val title = sub.optString("title").trim()
                            val tok = sub.optJSONObject("serviceEndpoint")
                                ?.optJSONObject("continuationCommand")
                                ?.optString("token")
                                ?.takeIf { it.isNotBlank() }
                                ?: sub.optJSONObject("continuation")
                                    ?.optJSONObject("reloadContinuationData")
                                    ?.optString("continuation")
                                    ?.takeIf { it.isNotBlank() }
                                ?: continue
                            when {
                                title.contains("new", ignoreCase = true) || j == 1 -> newestToken = tok
                                title.contains("top", ignoreCase = true) || j == 0 -> topToken = tok
                            }
                        }
                    }
                }

                // B. Top-level commentThreadRenderer (modern commentViewModel OR legacy commentRenderer)
                itemObj.optJSONObject("commentThreadRenderer")?.let { thread ->
                    val repliesRenderer = thread.optJSONObject("replies")
                        ?.optJSONObject("commentRepliesRenderer")
                    val repliesToken = findFirstContinuationToken(repliesRenderer)
                    val repliesButtonLabel = extractText(
                        repliesRenderer?.optJSONObject("viewReplies")
                            ?.optJSONObject("buttonRenderer")
                            ?.optJSONObject("text")
                    ).ifBlank {
                        repliesRenderer?.optJSONObject("viewRepliesCreator")
                            ?.optJSONObject("buttonRenderer")
                            ?.optJSONObject("text")
                            ?.let { extractText(it) }
                            .orEmpty()
                    }.trim()

                    val threadHasPin = thread.toString().contains("pinnedCommentBadge", ignoreCase = true)

                    // 1) Modern commentViewModel inside commentThreadRenderer
                    val rawVm = thread.optJSONObject("commentViewModel")
                    val cvm = rawVm?.optJSONObject("commentViewModel") ?: rawVm
                    var parsedComment: YouTubeCommentItem? = null

                    if (cvm != null) {
                        val commentKey = cvm.optString("commentKey").trim()
                        val commentId = cvm.optString("commentId").trim()
                        val toolbarStateKey = cvm.optString("toolbarStateKey").trim()
                        val pinnedText = cvm.optString("pinnedText").trim()
                        val cep = entityByKey[commentKey]
                            ?: entityByCommentId[commentId]
                        if (cep != null) {
                            parsedComment = buildCommentFromEntityPayload(
                                cep = cep,
                                fallbackId = commentId.ifEmpty { commentKey },
                                repliesToken = repliesToken,
                                overrideReplyText = repliesButtonLabel,
                                isPinned = threadHasPin || pinnedText.isNotEmpty(),
                                isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys)
                            )
                        }
                    }

                    // 2) Legacy commentThreadRenderer.comment.commentRenderer fallback
                    if (parsedComment == null) {
                        val legacyRenderer = thread.optJSONObject("comment")
                            ?.optJSONObject("commentRenderer")
                        if (legacyRenderer != null) {
                            parsedComment = parseLegacyCommentRenderer(
                                renderer = legacyRenderer,
                                repliesToken = repliesToken,
                                overrideReplyText = repliesButtonLabel,
                                forcePinned = threadHasPin
                            )
                        }
                    }

                    if (parsedComment != null) {
                        collectedComments.putIfAbsent(parsedComment.commentId, parsedComment)
                    }
                }

                // C. Direct commentViewModel (used in expanded replies inside appendContinuationItemsAction)
                itemObj.optJSONObject("commentViewModel")?.let { directVmWrapper ->
                    val cvm = directVmWrapper.optJSONObject("commentViewModel") ?: directVmWrapper
                    val commentKey = cvm.optString("commentKey").trim()
                    val commentId = cvm.optString("commentId").trim()
                    val toolbarStateKey = cvm.optString("toolbarStateKey").trim()
                    val pinnedText = cvm.optString("pinnedText").trim()
                    val cep = entityByKey[commentKey] ?: entityByCommentId[commentId]
                    if (cep != null) {
                        val parsedReply = buildCommentFromEntityPayload(
                            cep = cep,
                            fallbackId = commentId.ifEmpty { commentKey },
                            repliesToken = null,
                            overrideReplyText = "",
                            isPinned = pinnedText.isNotEmpty(),
                            isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys)
                        )
                        if (parsedReply != null) {
                            collectedComments.putIfAbsent(parsedReply.commentId, parsedReply)
                        }
                    }
                }

                // D. Direct legacy commentRenderer (used in legacy expanded replies)
                itemObj.optJSONObject("commentRenderer")?.let { directLegacy ->
                    parseLegacyCommentRenderer(
                        renderer = directLegacy,
                        repliesToken = null,
                        overrideReplyText = "",
                        forcePinned = false
                    )?.let { parsedReply ->
                        collectedComments.putIfAbsent(parsedReply.commentId, parsedReply)
                    }
                }

                // E. Next page / Load more comments or replies continuation token
                itemObj.optJSONObject("continuationItemRenderer")?.let { cir ->
                    val token = extractContinuationTokenFromRenderer(cir)
                    if (!token.isNullOrBlank()) {
                        nextContinuationToken = token
                    }
                }
            }
        }

        // Walk `onResponseReceivedEndpoints` (`reloadContinuationItemsCommand` & `appendContinuationItemsAction`)
        val endpoints = root.optJSONArray("onResponseReceivedEndpoints")
        if (endpoints != null) {
            for (i in 0 until endpoints.length()) {
                val ep = endpoints.optJSONObject(i) ?: continue
                ep.optJSONObject("reloadContinuationItemsCommand")?.let { reloadCmd ->
                    processContinuationItemsArray(reloadCmd.optJSONArray("continuationItems"))
                }
                ep.optJSONObject("appendContinuationItemsAction")?.let { appendCmd ->
                    processContinuationItemsArray(appendCmd.optJSONArray("continuationItems"))
                }
            }
        }

        // Fallback: if `onResponseReceivedEndpoints` used an alternate wrapper, consume any remaining
        // `commentEntityPayload` mutations in order so comments never fail to render.
        if (collectedComments.isEmpty() && entityByKey.isNotEmpty()) {
            for (cep in entityByKey.values) {
                val item = buildCommentFromEntityPayload(
                    cep = cep,
                    fallbackId = cep.optString("key"),
                    repliesToken = null,
                    overrideReplyText = "",
                    isPinned = false,
                    isHeartedFromState = false
                )
                if (item != null) {
                    collectedComments.putIfAbsent(item.commentId, item)
                }
            }
        }

        return VideoCommentsPage(
            comments = collectedComments.values.toList(),
            nextContinuationToken = nextContinuationToken,
            totalCountText = totalCountText,
            topCommentsToken = topToken,
            newestCommentsToken = newestToken,
            commentsDisabled = false
        )
    }

    private fun toolbarStateKeysMatch(key: String, heartedKeys: Set<String>): Boolean {
        return key in heartedKeys
    }

    private fun buildCommentFromEntityPayload(
        cep: JSONObject,
        fallbackId: String,
        repliesToken: String?,
        overrideReplyText: String,
        isPinned: Boolean,
        isHeartedFromState: Boolean
    ): YouTubeCommentItem? {
        val properties = cep.optJSONObject("properties")
        val author = cep.optJSONObject("author")
        val toolbar = cep.optJSONObject("toolbar")

        val commentId = properties?.optString("commentId").orEmpty().trim()
            .ifEmpty { fallbackId.trim() }
            .ifEmpty { cep.optString("key").trim() }
        if (commentId.isEmpty()) return null

        val contentObj = properties?.optJSONObject("content")
        val contentText = contentObj?.optString("content").orEmpty()
            .ifBlank { extractText(contentObj) }
            .trim()
        if (contentText.isBlank()) return null

        val publishedTimeText = properties?.optString("publishedTime").orEmpty().trim()
        val authorName = author?.optString("displayName").orEmpty().trim()
            .ifBlank { author?.optString("channelId").orEmpty().trim() }
            .ifBlank { "YouTube User" }
        val authorAvatarUrl = normalizeImageUrl(
            author?.optString("avatarThumbnailUrl").orEmpty()
                .ifBlank {
                    cep.optJSONObject("avatar")
                        ?.optJSONObject("image")
                        ?.optJSONArray("sources")
                        ?.optJSONObject(0)
                        ?.optString("url")
                        .orEmpty()
                }
        )

        val likeCountText = toolbar?.optString("likeCountNotliked").orEmpty().trim()
            .ifBlank { toolbar?.optString("likeCountLiked").orEmpty().trim() }
            .ifBlank { toolbar?.optString("likeCountA11y").orEmpty().trim() }

        val rawReplyCountStr = toolbar?.optString("replyCount").orEmpty().trim()
        val numericReplyCount = parseCompactCount(rawReplyCountStr)
            .let { if (it == 0 && !repliesToken.isNullOrBlank()) parseCompactCount(overrideReplyText).coerceAtLeast(1) else it }

        val replyCountText = when {
            overrideReplyText.isNotBlank() -> overrideReplyText
            rawReplyCountStr.isNotBlank() && rawReplyCountStr != "0" -> {
                if (rawReplyCountStr.contains("repl", ignoreCase = true)) {
                    rawReplyCountStr
                } else if (numericReplyCount == 1) {
                    "1 reply"
                } else {
                    "$rawReplyCountStr replies"
                }
            }
            !repliesToken.isNullOrBlank() -> "View replies"
            else -> ""
        }

        val hasHeart = isHeartedFromState ||
            toolbar?.optString("heartActiveTooltip").orEmpty().isNotBlank()

        return YouTubeCommentItem(
            commentId = commentId,
            authorName = authorName,
            authorAvatarUrl = authorAvatarUrl,
            publishedTimeText = publishedTimeText,
            contentText = contentText,
            likeCountText = likeCountText,
            replyCount = numericReplyCount,
            replyCountText = replyCountText,
            repliesContinuationToken = repliesToken,
            isPinned = isPinned,
            hasCreatorHeart = hasHeart
        )
    }

    private fun parseLegacyCommentRenderer(
        renderer: JSONObject,
        repliesToken: String?,
        overrideReplyText: String,
        forcePinned: Boolean
    ): YouTubeCommentItem? {
        val commentId = renderer.optString("commentId").trim()
        if (commentId.isEmpty()) return null

        val contentText = extractText(renderer.optJSONObject("contentText")).trim()
        if (contentText.isBlank()) return null

        val authorName = extractText(renderer.optJSONObject("authorText")).trim()
            .ifBlank { "YouTube User" }
        val authorThumbs = renderer.optJSONObject("authorThumbnail")?.optJSONArray("thumbnails")
        val avatarUrl = if (authorThumbs != null && authorThumbs.length() > 0) {
            normalizeImageUrl(authorThumbs.optJSONObject(authorThumbs.length() - 1)?.optString("url").orEmpty())
        } else {
            ""
        }

        val publishedTimeText = extractText(renderer.optJSONObject("publishedTimeText")).trim()
        val likeCountText = extractText(renderer.optJSONObject("voteCount")).trim()
        val isPinned = forcePinned || renderer.optJSONObject("pinnedCommentBadge") != null
        val hasCreatorHeart = renderer.optJSONObject("actionButtons")
            ?.optJSONObject("commentActionButtonsRenderer")
            ?.optJSONObject("creatorHeart") != null

        val rawReplyCount = renderer.optInt("replyCount", 0)
            .let { if (it == 0 && !repliesToken.isNullOrBlank()) parseCompactCount(overrideReplyText).coerceAtLeast(1) else it }
        val replyCountText = when {
            overrideReplyText.isNotBlank() -> overrideReplyText
            rawReplyCount == 1 -> "1 reply"
            rawReplyCount > 1 -> "$rawReplyCount replies"
            !repliesToken.isNullOrBlank() -> "View replies"
            else -> ""
        }

        return YouTubeCommentItem(
            commentId = commentId,
            authorName = authorName,
            authorAvatarUrl = avatarUrl,
            publishedTimeText = publishedTimeText,
            contentText = contentText,
            likeCountText = likeCountText,
            replyCount = rawReplyCount,
            replyCountText = replyCountText,
            repliesContinuationToken = repliesToken,
            isPinned = isPinned,
            hasCreatorHeart = hasCreatorHeart
        )
    }

    private fun extractContinuationTokenFromRenderer(cir: JSONObject?): String? {
        if (cir == null) return null
        cir.optJSONObject("continuationEndpoint")
            ?.optJSONObject("continuationCommand")
            ?.optString("token")
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        cir.optJSONObject("button")
            ?.optJSONObject("buttonRenderer")
            ?.optJSONObject("command")
            ?.optJSONObject("continuationCommand")
            ?.optString("token")
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        return findFirstContinuationToken(cir)
    }

    private fun findFirstContinuationToken(node: Any?, depth: Int = 0): String? {
        if (node == null || depth > 14) return null
        when (node) {
            is JSONObject -> {
                node.optJSONObject("continuationCommand")
                    ?.optString("token")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }

                node.optJSONObject("nextContinuationData")
                    ?.optString("continuation")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }

                node.optJSONObject("reloadContinuationData")
                    ?.optString("continuation")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }

                val keys = node.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    findFirstContinuationToken(node.opt(key), depth + 1)?.let { return it }
                }
            }

            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findFirstContinuationToken(node.opt(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun parseCompactCount(raw: String): Int {
        if (raw.isBlank()) return 0
        val cleaned = raw.lowercase(Locale.US)
            .replace("view", "")
            .replace("replies", "")
            .replace("reply", "")
            .replace(",", "")
            .trim()
        val token = cleaned.split(" ").firstOrNull { it.any { ch -> ch.isDigit() } } ?: return 0
        return runCatching {
            when {
                token.endsWith("k") -> (token.removeSuffix("k").toDouble() * 1_000).toInt()
                token.endsWith("m") -> (token.removeSuffix("m").toDouble() * 1_000_000).toInt()
                else -> token.filter { it.isDigit() }.toIntOrNull() ?: 0
            }
        }.getOrDefault(0)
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

    /**
     * Posts to YouTube InnerTube (`browse`, `search`, `next`).
     * - When signed out (Guest Mode), [YouTubeAuthManager.buildAuthHeaders] returns `emptyMap()`.
     * - When signed in, attaches `SAPISIDHASH` headers; if the session has expired (HTTP 401/403),
     *   gracefully falls back to Guest Mode and retries once anonymously without crashing or looping.
     */
    private fun postInnerTubeJson(
        endpoint: String,
        payload: JSONObject,
        allowAuth: Boolean = true
    ): JSONObject? {
        val authHeaders = if (allowAuth) YouTubeAuthManager.buildAuthHeaders() else emptyMap()
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("User-Agent", WEB_USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("X-YouTube-Client-Name", "1")
            .header("X-YouTube-Client-Version", WEB_CLIENT_VERSION)
            .header("Origin", "https://www.youtube.com")
            .header("Referer", "https://www.youtube.com/")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))

        authHeaders.forEach { (headerName, headerValue) ->
            requestBuilder.header(headerName, headerValue)
        }

        httpClient.newCall(requestBuilder.build()).execute().use { response ->
            if ((response.code == 401 || response.code == 403) && authHeaders.isNotEmpty() && allowAuth) {
                YouTubeAuthManager.handleExpiredSessionFallbackToGuest()
                return postInnerTubeJson(endpoint, payload, allowAuth = false)
            }
            if (!response.isSuccessful) return null
            val raw = response.body?.string().orEmpty()
            if (raw.isBlank()) return null
            return runCatching { JSONObject(raw) }.getOrNull()
        }
    }

    /**
     * Walks the InnerTube response tree to extract all `richItemRenderer`, `videoRenderer`,
     * `compactVideoRenderer`, `gridVideoRenderer`, `playlistVideoRenderer` (for `VLWL` and `VLLL`),
     * `reelItemRenderer`, and `lockupViewModel` nodes along with the next continuation token.
     */
    internal fun parseVideoFeedPageFromJson(root: JSONObject): VideoFeedPage {
        val collected = LinkedHashMap<String, VideoFeedItem>()
        var continuationToken: String? = null

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 28 || collected.size >= 80) return
            when (node) {
                is JSONObject -> {
                    // 0. richItemRenderer wrapper (Home, Subscriptions, etc.)
                    node.optJSONObject("richItemRenderer")?.optJSONObject("content")?.let { content ->
                        walk(content, depth + 1)
                    }

                    // 1. Standard & Playlist video renderers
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
                    node.optJSONObject("playlistVideoRenderer")?.let { pvr ->
                        parseStandardVideoRenderer(pvr, isShortDefault = false)?.let { item ->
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
                            key == "playlistVideoRenderer" ||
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
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
            if (lengthSec != null && lengthSec > 0L) {
                val mins = lengthSec / 60L
                val secs = lengthSec % 60L
                durationText = String.format(Locale.US, "%d:%02d", mins, secs)
            }
        }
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

        // playlistVideoRenderer (`VLWL` / `VLLL`) often puts view count & published time inside `videoInfo`
        val videoInfoText = extractText(renderer.optJSONObject("videoInfo")).trim()
        val videoInfoParts = if (videoInfoText.contains("•")) {
            videoInfoText.split("•").map { it.trim() }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }

        val rawViews = extractText(renderer.optJSONObject("shortViewCountText"))
            .ifBlank { extractText(renderer.optJSONObject("viewCountText")) }
            .ifBlank { videoInfoParts.firstOrNull { it.contains("view", ignoreCase = true) }.orEmpty() }
            .trim()
        val viewCountText = normalizeViewCount(rawViews)

        val publishedTimeText = extractText(renderer.optJSONObject("publishedTimeText"))
            .ifBlank { videoInfoParts.firstOrNull { it.contains("ago", ignoreCase = true) }.orEmpty() }
            .trim()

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
        val content = obj.optString("content")
        if (content.isNotBlank()) return content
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
