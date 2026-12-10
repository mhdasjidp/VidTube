package com.example.browser

import android.webkit.CookieManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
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
    val isShort: Boolean = false,
    val isLive: Boolean = false
)

typealias VideoItem = VideoFeedItem

data class VideoFeedPage(
    val items: List<VideoFeedItem>,
    val continuationToken: String? = null
)

enum class VideoLikeStatus {
    LIKE,
    DISLIKE,
    INDIFFERENT
}

data class SubscribedChannel(
    val channelId: String,
    val title: String,
    val avatarUrl: String,
    val hasNewContent: Boolean = false,
    val videosParams: String? = null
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
    val createReplyParams: String? = null,
    val isPinned: Boolean = false,
    val hasCreatorHeart: Boolean = false
)

data class VideoCommentsPage(
    val comments: List<YouTubeCommentItem>,
    val nextContinuationToken: String? = null,
    val totalCountText: String = "",
    val topCommentsToken: String? = null,
    val newestCommentsToken: String? = null,
    val commentsDisabled: Boolean = false,
    val createCommentParams: String? = null,
    val videoLikeCountText: String = "",
    val videoLikeCountNumeric: Long = 0L,
    val videoLikeStatus: VideoLikeStatus = VideoLikeStatus.INDIFFERENT
)

data class VideoCommentRepliesPage(
    val replies: List<YouTubeCommentItem>,
    val nextContinuationToken: String? = null
)

/**
 * Pure-Kotlin InnerTube Feed, Search, Personal Library, Related-Videos, Likes, Subscriptions & Native Comments Service (`YouTubeFeedRepository.kt`).
 *
 * Queries `youtubei/v1/browse`, `youtubei/v1/search`, `youtubei/v1/next`, `youtubei/v1/like/like`, and `youtubei/v1/comment/create_comment`
 * asynchronously on [Dispatchers.IO] using [OkHttpClient] and [JSONObject] without any third-party wrapper library.
 */
object YouTubeFeedRepository {

    private const val YOUTUBE_ORIGIN = "https://www.youtube.com"
    private const val BROWSE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val SEARCH_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false"
    private const val NEXT_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val LIKE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/like/like?prettyPrint=false"
    private const val REMOVE_LIKE_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/like/removelike?prettyPrint=false"
    private const val CREATE_COMMENT_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/comment/create_comment?prettyPrint=false"
    private const val CREATE_COMMENT_REPLY_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/comment/create_comment_reply?prettyPrint=false"

    private const val DEFAULT_CHANNEL_VIDEOS_PARAMS = "EgZ2aWRlb3PyBgQKAjoA"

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
    private val channelVideosCache = ConcurrentHashMap<String, CachedPage>()
    @Volatile
    private var cachedSubscribedChannels: List<SubscribedChannel> = emptyList()
    @Volatile
    private var cachedSubscribedChannelsTimestampMs: Long = 0L
    private const val CACHE_TTL_MS = 8 * 60 * 1000L

    fun clearCache() {
        feedCache.clear()
        channelVideosCache.clear()
        cachedSubscribedChannels = emptyList()
        cachedSubscribedChannelsTimestampMs = 0L
    }

    /**
     * Shared Authenticated InnerTube Write Helper (`SAPISIDHASH` using existing cookies in [CookieManager]).
     * Extracts `SAPISID` (or fallback `__Secure-3PAPISID` / `__Secure-1PAPISID`) from
     * `CookieManager.getInstance().getCookie("https://www.youtube.com")`, computes
     * `SAPISIDHASH <epochSeconds>_<sha1("$epochSeconds $sapisid https://www.youtube.com")>`,
     * and returns `Authorization`, `Cookie`, `Origin`, `X-Origin`, and `X-Goog-AuthUser` headers.
     */
    fun buildAuthenticatedWriteHeaders(): Map<String, String> {
        val rawCookies = runCatching {
            CookieManager.getInstance().getCookie(YOUTUBE_ORIGIN).orEmpty()
        }.getOrDefault("")
        if (rawCookies.isBlank()) return emptyMap()

        val cookieMap = LinkedHashMap<String, String>()
        rawCookies.split(';').forEach { pair ->
            val eqIdx = pair.indexOf('=')
            if (eqIdx > 0) {
                val k = pair.substring(0, eqIdx).trim()
                val v = pair.substring(eqIdx + 1).trim()
                if (k.isNotEmpty() && v.isNotEmpty()) {
                    cookieMap[k] = v
                }
            }
        }

        val sapisid = cookieMap["SAPISID"]
            ?: cookieMap["__Secure-3PAPISID"]
            ?: cookieMap["__Secure-1PAPISID"]
            ?: return emptyMap()

        val epochSeconds = System.currentTimeMillis() / 1000L
        val digestInput = "$epochSeconds $sapisid $YOUTUBE_ORIGIN"
        val sha1Hex = runCatching {
            val md = MessageDigest.getInstance("SHA-1")
            val bytes = md.digest(digestInput.toByteArray(Charsets.UTF_8))
            buildString(bytes.size * 2) {
                for (b in bytes) {
                    append(String.format(Locale.US, "%02x", b.toInt() and 0xFF))
                }
            }
        }.getOrDefault("")
        if (sha1Hex.isBlank()) return emptyMap()

        val sapisidHash = "SAPISIDHASH ${epochSeconds}_$sha1Hex"
        return mapOf(
            "Cookie" to rawCookies,
            "Authorization" to sapisidHash,
            "Origin" to YOUTUBE_ORIGIN,
            "X-Origin" to YOUTUBE_ORIGIN,
            "X-Goog-AuthUser" to "0"
        )
    }

    /**
     * Executes an authenticated InnerTube POST write (`like`, `removelike`, `create_comment`, `create_comment_reply`)
     * on [Dispatchers.IO] using [buildAuthenticatedWriteHeaders].
     */
    private fun postAuthenticatedInnerTubeWrite(
        endpoint: String,
        payload: JSONObject
    ): Result<JSONObject> {
        val authHeaders = buildAuthenticatedWriteHeaders()
            .ifEmpty { YouTubeAuthManager.buildAuthHeaders() }
        if (authHeaders.isEmpty()) {
            return Result.failure(IllegalStateException("Please sign in to YouTube to perform this action."))
        }

        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("User-Agent", WEB_USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("X-YouTube-Client-Name", "1")
            .header("X-YouTube-Client-Version", WEB_CLIENT_VERSION)
            .header("Referer", "$YOUTUBE_ORIGIN/")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))

        authHeaders.forEach { (k, v) ->
            requestBuilder.header(k, v)
        }

        httpClient.newCall(requestBuilder.build()).execute().use { response ->
            if (response.code == 401 || response.code == 403) {
                return Result.failure(IllegalStateException("Your YouTube session expired. Please sign in again."))
            }
            if (!response.isSuccessful) {
                return Result.failure(IllegalStateException("Action failed (HTTP ${response.code})."))
            }
            val raw = response.body?.string().orEmpty()
            val json = if (raw.isNotBlank()) {
                runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
            } else {
                JSONObject()
            }
            return Result.success(json)
        }
    }

    /**
     * Likes (`like = true`) or removes like (`like = false`) for [videoId] via InnerTube
     * `youtubei/v1/like/like` or `youtubei/v1/like/removelike`.
     */
    suspend fun setVideoLikeStatus(
        videoId: String,
        like: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanId = videoId.trim()
            require(cleanId.isNotEmpty()) { "Invalid video ID" }
            val endpoint = if (like) LIKE_ENDPOINT else REMOVE_LIKE_ENDPOINT
            val payload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("target", JSONObject().apply {
                    put("videoId", cleanId)
                })
            }
            postAuthenticatedInnerTubeWrite(endpoint, payload).getOrThrow()
            // Invalidate Liked videos cache so Liked tab reflects the update immediately
            feedCache.remove("auth:cat:${VideoFeedCategory.LIKED.name}")
            Unit
        }
    }

    /**
     * Submits a new top-level comment on [videoId] via `youtubei/v1/comment/create_comment`.
     * Immediately parses the returned comment renderer / entity (or constructs an optimistic signed-in
     * [YouTubeCommentItem] when YouTube returns an action-only acknowledgment) so the UI can prepend it at once.
     */
    suspend fun createComment(
        createCommentParams: String?,
        videoId: String,
        commentText: String
    ): Result<YouTubeCommentItem> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmedText = commentText.trim()
            require(trimmedText.isNotEmpty()) { "Comment cannot be empty." }
            val resolvedParams = createCommentParams?.trim()?.takeIf { it.isNotEmpty() }
                ?: fetchFreshCreateCommentParams(videoId)
            require(!resolvedParams.isNullOrBlank()) { "Comments are unavailable for this video." }

            val payload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("commentText", trimmedText)
                put("createCommentParams", resolvedParams)
            }
            val responseRoot = postAuthenticatedInnerTubeWrite(CREATE_COMMENT_ENDPOINT, payload).getOrThrow()
            parseCreatedCommentFromResponse(
                root = responseRoot,
                fallbackCommentText = trimmedText
            )
        }
    }

    /**
     * Submits a reply to an existing comment via `youtubei/v1/comment/create_comment_reply`.
     */
    suspend fun createCommentReply(
        createReplyParams: String?,
        parentCommentId: String,
        commentText: String
    ): Result<YouTubeCommentItem> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmedText = commentText.trim()
            require(trimmedText.isNotEmpty()) { "Reply cannot be empty." }
            val resolvedParams = createReplyParams?.trim()?.takeIf { it.isNotEmpty() }
            require(!resolvedParams.isNullOrBlank()) {
                "Replies are not supported on this comment thread."
            }

            val payload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("commentText", trimmedText)
                put("createReplyParams", resolvedParams)
            }
            val responseRoot = postAuthenticatedInnerTubeWrite(CREATE_COMMENT_REPLY_ENDPOINT, payload).getOrThrow()
            parseCreatedCommentFromResponse(
                root = responseRoot,
                fallbackCommentText = trimmedText,
                fallbackIdPrefix = "${parentCommentId}_reply"
            )
        }
    }

    private fun fetchFreshCreateCommentParams(videoId: String): String? {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return null
        val nextPayload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("videoId", cleanId)
        }
        val nextRoot = postInnerTubeJson(NEXT_ENDPOINT, nextPayload) ?: return null
        val meta = extractCommentsEntryMetadataFromNext(nextRoot)
        if (!meta.createCommentParams.isNullOrBlank()) return meta.createCommentParams
        val initialToken = meta.topToken ?: meta.defaultToken ?: meta.newestToken ?: return null
        val contPage = executeCommentsContinuationRequest(
            continuationToken = initialToken,
            fallbackCountText = meta.commentCountText,
            fallbackTopToken = meta.topToken,
            fallbackNewestToken = meta.newestToken
        )
        return contPage.createCommentParams
    }

    private fun parseCreatedCommentFromResponse(
        root: JSONObject,
        fallbackCommentText: String,
        fallbackIdPrefix: String = "local_comment"
    ): YouTubeCommentItem {
        val parsedPage = parseCommentsContinuationResponse(root)
        parsedPage.comments.firstOrNull()?.let { return it }

        // Also walk any `createCommentAction` / `createCommentReplyAction` node in `actions`
        var extractedItem: YouTubeCommentItem? = null
        fun walkActions(node: Any?, depth: Int) {
            if (node == null || depth > 18 || extractedItem != null) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("commentRenderer")?.let { cr ->
                        extractedItem = parseLegacyCommentRenderer(
                            renderer = cr,
                            repliesToken = null,
                            overrideReplyText = "",
                            forcePinned = false
                        )
                        if (extractedItem != null) return
                    }
                    node.optJSONObject("commentEntityPayload")?.let { cep ->
                        extractedItem = buildCommentFromEntityPayload(
                            cep = cep,
                            fallbackId = cep.optString("key"),
                            repliesToken = null,
                            overrideReplyText = "",
                            isPinned = false,
                            isHeartedFromState = false,
                            fallbackReplyParams = null
                        )
                        if (extractedItem != null) return
                    }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        walkActions(node.opt(keys.next()), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walkActions(node.opt(i), depth + 1)
                    }
                }
            }
        }
        walkActions(root, 0)
        extractedItem?.let { return it }

        val authState = YouTubeAuthManager.state.value
        val displayAuthor = authState.accountName.ifBlank { "You" }
        return YouTubeCommentItem(
            commentId = "${fallbackIdPrefix}_${System.currentTimeMillis()}",
            authorName = displayAuthor,
            authorAvatarUrl = authState.avatarUrl,
            publishedTimeText = "Just now",
            contentText = fallbackCommentText,
            likeCountText = "",
            replyCount = 0,
            replyCountText = "",
            repliesContinuationToken = null,
            createReplyParams = null,
            isPinned = false,
            hasCreatorHeart = false
        )
    }

    /**
     * Fetches the signed-in user's subscribed channels for the YouTube-style horizontal Subscribed Channels row
     * inside the **Subscriptions** tab.
     *
     * Queries `browseId = "FEchannels"` (and supplements with channel metadata parsed from `FEsubscriptions`
     * channel/shelf/video renderers so the strip is populated even when YouTube serves a combined shelf).
     */
    suspend fun fetchSubscribedChannels(
        forceRefresh: Boolean = false
    ): Result<List<SubscribedChannel>> = withContext(Dispatchers.IO) {
        runCatching {
            if (!YouTubeAuthManager.isSignedIn()) {
                return@runCatching emptyList()
            }
            val now = System.currentTimeMillis()
            if (!forceRefresh &&
                cachedSubscribedChannels.isNotEmpty() &&
                now - cachedSubscribedChannelsTimestampMs < CACHE_TTL_MS
            ) {
                return@runCatching cachedSubscribedChannels
            }

            val collected = LinkedHashMap<String, SubscribedChannel>()

            // 1. Query `FEchannels` (dedicated subscribed channels list)
            val channelsPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", "FEchannels")
            }
            postInnerTubeJson(BROWSE_ENDPOINT, channelsPayload)?.let { root ->
                parseSubscribedChannelsFromJson(root, collected)
            }

            // 2. Also query or inspect `FEsubscriptions` to capture channels with recent uploads & channel Guide/Shelf entries
            val subsPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", "FEsubscriptions")
            }
            postInnerTubeJson(BROWSE_ENDPOINT, subsPayload)?.let { subsRoot ->
                parseSubscribedChannelsFromJson(subsRoot, collected)
            }

            val resultList = collected.values.toList()
            if (resultList.isNotEmpty()) {
                cachedSubscribedChannels = resultList
                cachedSubscribedChannelsTimestampMs = now
            }
            resultList
        }
    }

    /**
     * Fetches videos uploaded by a specific subscribed channel ([channelId]) when the user taps
     * a channel avatar in the Subscriptions tab's Subscribed Channels strip.
     */
    suspend fun fetchChannelVideos(
        channelId: String,
        videosParams: String? = null,
        continuationToken: String? = null,
        forceRefresh: Boolean = false
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanChannelId = channelId.trim()
            require(cleanChannelId.isNotEmpty()) { "Invalid channel ID" }
            val cacheKey = "channel:$cleanChannelId"

            if (!forceRefresh && continuationToken.isNullOrBlank()) {
                channelVideosCache[cacheKey]?.let { cached ->
                    if (System.currentTimeMillis() - cached.timestampMs < CACHE_TTL_MS &&
                        cached.page.items.isNotEmpty()
                    ) {
                        return@runCatching cached.page
                    }
                }
            }

            if (!continuationToken.isNullOrBlank()) {
                val contPayload = JSONObject().apply {
                    put("context", buildWebContextJson())
                    put("continuation", continuationToken)
                }
                val contRoot = postInnerTubeJson(BROWSE_ENDPOINT, contPayload)
                    ?: return@runCatching VideoFeedPage(emptyList(), null)
                return@runCatching parseVideoFeedPageFromJson(contRoot)
            }

            // First try with Videos tab params (`EgZ2aWRlb3PyBgQKAjoA` or channel-provided params)
            val primaryPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", cleanChannelId)
                put("params", videosParams?.takeIf { it.isNotBlank() } ?: DEFAULT_CHANNEL_VIDEOS_PARAMS)
            }
            val primaryRoot = postInnerTubeJson(BROWSE_ENDPOINT, primaryPayload)
            var page = primaryRoot?.let { parseVideoFeedPageFromJson(it) } ?: VideoFeedPage(emptyList(), null)

            // Fallback to default channel browse (Home tab) if Videos tab params returned empty
            if (page.items.isEmpty()) {
                val fallbackPayload = JSONObject().apply {
                    put("context", buildWebContextJson())
                    put("browseId", cleanChannelId)
                }
                val fallbackRoot = postInnerTubeJson(BROWSE_ENDPOINT, fallbackPayload)
                if (fallbackRoot != null) {
                    page = parseVideoFeedPageFromJson(fallbackRoot)
                }
            }

            if (page.items.isNotEmpty()) {
                channelVideosCache[cacheKey] = CachedPage(page)
            }
            page
        }
    }

    private fun parseSubscribedChannelsFromJson(
        root: JSONObject,
        outMap: LinkedHashMap<String, SubscribedChannel>
    ) {
        fun addChannelCandidate(
            rawChannelId: String,
            rawTitle: String,
            rawAvatarUrl: String,
            hasNew: Boolean = false
        ) {
            val cleanId = rawChannelId.trim()
            val cleanTitle = rawTitle.trim()
            if (!cleanId.startsWith("UC") || cleanId.length < 16 || cleanTitle.isBlank()) return
            val cleanAvatar = normalizeImageUrl(rawAvatarUrl)
            val existing = outMap[cleanId]
            if (existing == null) {
                outMap[cleanId] = SubscribedChannel(
                    channelId = cleanId,
                    title = cleanTitle,
                    avatarUrl = cleanAvatar,
                    hasNewContent = hasNew
                )
            } else {
                outMap[cleanId] = existing.copy(
                    avatarUrl = existing.avatarUrl.ifBlank { cleanAvatar },
                    hasNewContent = existing.hasNewContent || hasNew
                )
            }
        }

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 28 || outMap.size >= 150) return
            when (node) {
                is JSONObject -> {
                    // 1. Standard channelRenderer / gridChannelRenderer / compactChannelRenderer
                    val channelNode = node.optJSONObject("channelRenderer")
                        ?: node.optJSONObject("gridChannelRenderer")
                        ?: node.optJSONObject("compactChannelRenderer")
                    if (channelNode != null) {
                        val cid = channelNode.optString("channelId").trim().ifEmpty {
                            channelNode.optJSONObject("navigationEndpoint")
                                ?.optJSONObject("browseEndpoint")
                                ?.optString("browseId")
                                .orEmpty()
                        }
                        val title = extractText(channelNode.optJSONObject("title"))
                            .ifBlank { extractText(channelNode.optJSONObject("displayName")) }
                        val thumbs = channelNode.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                        val avatar = if (thumbs != null && thumbs.length() > 0) {
                            thumbs.optJSONObject(thumbs.length() - 1)?.optString("url").orEmpty()
                        } else {
                            ""
                        }
                        addChannelCandidate(cid, title, avatar, hasNew = false)
                    }

                    // 2. channelListItemRenderer / guideEntryRenderer (subscription bar items)
                    val guideNode = node.optJSONObject("channelListItemRenderer")
                        ?: node.optJSONObject("guideEntryRenderer")
                    if (guideNode != null) {
                        val cid = guideNode.optString("channelId").trim().ifEmpty {
                            guideNode.optJSONObject("navigationEndpoint")
                                ?.optJSONObject("browseEndpoint")
                                ?.optString("browseId")
                                .orEmpty()
                        }
                        val title = extractText(guideNode.optJSONObject("title"))
                            .ifBlank { guideNode.optString("formattedTitle") }
                        val thumbs = guideNode.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                        val avatar = if (thumbs != null && thumbs.length() > 0) {
                            thumbs.optJSONObject(thumbs.length() - 1)?.optString("url").orEmpty()
                        } else {
                            ""
                        }
                        val presentationStyle = guideNode.optString("presentationStyle")
                        val hasNew = presentationStyle.contains("NEW_CONTENT", ignoreCase = true) ||
                            guideNode.optJSONObject("entryData")?.toString()?.contains("NEW", ignoreCase = true) == true
                        addChannelCandidate(cid, title, avatar, hasNew = hasNew)
                    }

                    // 3. Extract channel owners from `videoRenderer` inside `FEsubscriptions` so active channels appear immediately
                    node.optJSONObject("videoRenderer")?.let { vr ->
                        val ownerRuns = vr.optJSONObject("ownerText")?.optJSONArray("runs")
                            ?: vr.optJSONObject("longBylineText")?.optJSONArray("runs")
                            ?: vr.optJSONObject("shortBylineText")?.optJSONArray("runs")
                        val firstRun = ownerRuns?.optJSONObject(0)
                        val title = firstRun?.optString("text").orEmpty().trim()
                        val cid = firstRun?.optJSONObject("navigationEndpoint")
                            ?.optJSONObject("browseEndpoint")
                            ?.optString("browseId")
                            .orEmpty()
                        val avatar = extractChannelAvatarUrl(vr)
                        val pubTime = extractText(vr.optJSONObject("publishedTimeText")).lowercase(Locale.US)
                        val isRecent = pubTime.contains("hour") || pubTime.contains("minute") || pubTime.contains("day")
                        addChannelCandidate(cid, title, avatar, hasNew = isRecent)
                    }

                    // 4. Modern lockupViewModel with channel avatar & browseEndpoint inside FEsubscriptions
                    node.optJSONObject("lockupMetadataViewModel")?.let { metaVm ->
                        val avatarVm = metaVm.optJSONObject("image")
                            ?.optJSONObject("decoratedAvatarViewModel")
                        val cid = avatarVm?.optJSONObject("rendererContext")
                            ?.optJSONObject("commandContext")
                            ?.optJSONObject("onTap")
                            ?.optJSONObject("innertubeCommand")
                            ?.optJSONObject("browseEndpoint")
                            ?.optString("browseId")
                            .orEmpty()
                        val avatar = avatarVm?.optJSONObject("avatar")
                            ?.optJSONObject("avatarViewModel")
                            ?.optJSONObject("image")
                            ?.optJSONArray("sources")
                            ?.optJSONObject(0)
                            ?.optString("url")
                            .orEmpty()
                        val rowsArray = metaVm.optJSONObject("metadata")
                            ?.optJSONObject("contentMetadataViewModel")
                            ?.optJSONArray("metadataRows")
                        val channelTitle = rowsArray?.optJSONObject(0)
                            ?.optJSONArray("metadataParts")
                            ?.optJSONObject(0)
                            ?.optJSONObject("text")
                            ?.optString("content")
                            .orEmpty()
                        addChannelCandidate(cid, channelTitle, avatar, hasNew = true)
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        walk(node.opt(keys.next()), depth + 1)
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
     * Pure-Kotlin Native Video Comments & Engagement Metadata fetcher on [Dispatchers.IO].
     * Works in BOTH Guest Mode (zero auth headers) and Signed-In Mode.
     *
     * - When [explicitContinuationToken] is null, calls `POST https://www.youtube.com/youtubei/v1/next` with [videoId]
     *   to extract the comments continuation token (`comment-item-section` / `comments-section` / `engagement-panel-comments-section`),
     *   comment count label, **Top comments** / **Newest first** sort tokens, `createCommentParams`, and the video's
     *   initial like count + user like status (`LIKE`, `DISLIKE`, `INDIFFERENT`), then fetches the first page of comments.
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

            // Step 1: Call /youtubei/v1/next with videoId to discover comments continuation tokens, like metadata & header metadata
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
                    commentsDisabled = true,
                    createCommentParams = extractedMeta.createCommentParams,
                    videoLikeCountText = extractedMeta.videoLikeCountText,
                    videoLikeCountNumeric = extractedMeta.videoLikeCountNumeric,
                    videoLikeStatus = extractedMeta.videoLikeStatus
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
                    commentsDisabled = true,
                    createCommentParams = extractedMeta.createCommentParams,
                    videoLikeCountText = extractedMeta.videoLikeCountText,
                    videoLikeCountNumeric = extractedMeta.videoLikeCountNumeric,
                    videoLikeStatus = extractedMeta.videoLikeStatus
                )
            }

            // Step 2: Fetch the comments continuation payload
            val firstPage = executeCommentsContinuationRequest(
                continuationToken = initialToken,
                fallbackCountText = extractedMeta.commentCountText,
                fallbackTopToken = extractedMeta.topToken,
                fallbackNewestToken = extractedMeta.newestToken
            )

            val enrichedFirstPage = firstPage.copy(
                createCommentParams = firstPage.createCommentParams ?: extractedMeta.createCommentParams,
                videoLikeCountText = extractedMeta.videoLikeCountText,
                videoLikeCountNumeric = extractedMeta.videoLikeCountNumeric,
                videoLikeStatus = extractedMeta.videoLikeStatus
            )

            // If user requested NEWEST and the newest token was only discovered in the commentsHeaderRenderer
            // of the first continuation response, immediately load the newest token
            if (sortOrder == CommentSortOrder.NEWEST &&
                extractedMeta.newestToken.isNullOrBlank() &&
                !enrichedFirstPage.newestCommentsToken.isNullOrBlank() &&
                enrichedFirstPage.newestCommentsToken != initialToken
            ) {
                val newestPage = executeCommentsContinuationRequest(
                    continuationToken = enrichedFirstPage.newestCommentsToken,
                    fallbackCountText = enrichedFirstPage.totalCountText.ifBlank { extractedMeta.commentCountText },
                    fallbackTopToken = enrichedFirstPage.topCommentsToken ?: extractedMeta.topToken,
                    fallbackNewestToken = enrichedFirstPage.newestCommentsToken
                )
                return@runCatching newestPage.copy(
                    createCommentParams = newestPage.createCommentParams ?: enrichedFirstPage.createCommentParams,
                    videoLikeCountText = extractedMeta.videoLikeCountText,
                    videoLikeCountNumeric = extractedMeta.videoLikeCountNumeric,
                    videoLikeStatus = extractedMeta.videoLikeStatus
                )
            }

            enrichedFirstPage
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
        val commentsDisabled: Boolean = false,
        val createCommentParams: String? = null,
        val videoLikeCountText: String = "",
        val videoLikeCountNumeric: Long = 0L,
        val videoLikeStatus: VideoLikeStatus = VideoLikeStatus.INDIFFERENT
    )

    private fun extractCommentsEntryMetadataFromNext(root: JSONObject): CommentsEntryMeta {
        var defaultToken: String? = null
        var topToken: String? = null
        var newestToken: String? = null
        var commentCountText = ""
        var commentsDisabled = false
        var createCommentParams: String? = null
        var videoLikeCountText = ""
        var videoLikeCountNumeric = 0L
        var videoLikeStatus = VideoLikeStatus.INDIFFERENT

        // 0. Check frameworkUpdates for `likeStatusEntity`
        val mutations = root.optJSONObject("frameworkUpdates")
            ?.optJSONObject("entityBatchUpdate")
            ?.optJSONArray("mutations")
        if (mutations != null) {
            for (i in 0 until mutations.length()) {
                val payload = mutations.optJSONObject(i)?.optJSONObject("payload") ?: continue
                val statusStr = payload.optJSONObject("likeStatusEntity")
                    ?.optString("likeStatus")
                    .orEmpty()
                    .trim()
                if (statusStr.equals("LIKE", ignoreCase = true)) {
                    videoLikeStatus = VideoLikeStatus.LIKE
                } else if (statusStr.equals("DISLIKE", ignoreCase = true)) {
                    videoLikeStatus = VideoLikeStatus.DISLIKE
                }
            }
        }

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

        // 2. Walk contents for comment section, `createCommentParams`, and video like button metadata
        fun walkForCommentAndLikeSection(node: Any?, depth: Int) {
            if (node == null || depth > 28) return
            when (node) {
                is JSONObject -> {
                    // Extract `createCommentParams` if present
                    node.optJSONObject("createCommentEndpoint")?.let { ep ->
                        val p = ep.optString("createCommentParams").trim()
                        if (p.isNotEmpty() && createCommentParams.isNullOrBlank()) {
                            createCommentParams = p
                        }
                    }

                    // Extract video like status & count from `likeButtonViewModel` / `segmentedLikeDislikeButtonViewModel`
                    node.optJSONObject("likeButtonViewModel")?.let { lbvm ->
                        val statusStr = lbvm.optJSONObject("likeStatusEntity")
                            ?.optString("likeStatus")
                            .orEmpty()
                            .ifBlank { lbvm.optString("likeStatus") }
                            .trim()
                        if (statusStr.equals("LIKE", ignoreCase = true)) {
                            videoLikeStatus = VideoLikeStatus.LIKE
                        } else if (statusStr.equals("DISLIKE", ignoreCase = true)) {
                            videoLikeStatus = VideoLikeStatus.DISLIKE
                        }

                        val toggleVm = lbvm.optJSONObject("toggleButtonViewModel")
                            ?.optJSONObject("toggleButtonViewModel")
                        val defaultBtnVm = toggleVm?.optJSONObject("defaultButtonViewModel")
                            ?.optJSONObject("buttonViewModel")
                        val toggledBtnVm = toggleVm?.optJSONObject("toggledButtonViewModel")
                            ?.optJSONObject("buttonViewModel")
                        if (toggleVm?.optBoolean("isToggled", false) == true) {
                            videoLikeStatus = VideoLikeStatus.LIKE
                        }
                        val activeVm = if (videoLikeStatus == VideoLikeStatus.LIKE) {
                            toggledBtnVm ?: defaultBtnVm
                        } else {
                            defaultBtnVm ?: toggledBtnVm
                        }
                        val titleStr = activeVm?.optString("title").orEmpty().trim()
                        val a11yStr = activeVm?.optString("accessibilityText").orEmpty().trim()
                        if (titleStr.isNotEmpty() && !titleStr.equals("Like", ignoreCase = true) && videoLikeCountText.isBlank()) {
                            videoLikeCountText = titleStr
                        }
                        if (videoLikeCountNumeric == 0L) {
                            videoLikeCountNumeric = parseCompactCountLong(a11yStr.ifBlank { titleStr })
                        }
                    }

                    // Legacy `segmentedLikeDislikeButtonRenderer` / `toggleButtonRenderer` / `likeButtonRenderer`
                    node.optJSONObject("segmentedLikeDislikeButtonRenderer")?.let { seg ->
                        val likeToggle = seg.optJSONObject("likeButton")?.optJSONObject("toggleButtonRenderer")
                        if (likeToggle != null) {
                            if (likeToggle.optBoolean("isToggled", false)) {
                                videoLikeStatus = VideoLikeStatus.LIKE
                            }
                            val countLabel = extractText(
                                if (likeToggle.optBoolean("isToggled", false)) {
                                    likeToggle.optJSONObject("toggledText") ?: likeToggle.optJSONObject("defaultText")
                                } else {
                                    likeToggle.optJSONObject("defaultText")
                                }
                            ).trim()
                            if (countLabel.isNotBlank() && !countLabel.equals("Like", ignoreCase = true) && videoLikeCountText.isBlank()) {
                                videoLikeCountText = countLabel
                            }
                            if (videoLikeCountNumeric == 0L) {
                                videoLikeCountNumeric = parseCompactCountLong(countLabel)
                            }
                        }
                    }

                    node.optJSONObject("likeButtonRenderer")?.let { lbr ->
                        val status = lbr.optString("likeStatus").trim()
                        if (status.equals("LIKE", ignoreCase = true)) {
                            videoLikeStatus = VideoLikeStatus.LIKE
                        } else if (status.equals("DISLIKE", ignoreCase = true)) {
                            videoLikeStatus = VideoLikeStatus.DISLIKE
                        }
                        val countInt = lbr.optLong("likeCount", 0L)
                        if (countInt > 0L && videoLikeCountNumeric == 0L) {
                            videoLikeCountNumeric = countInt
                            if (videoLikeCountText.isBlank()) {
                                videoLikeCountText = formatCompactLikeCount(countInt)
                            }
                        }
                    }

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
                        walkForCommentAndLikeSection(node.opt(k), depth + 1)
                    }
                }

                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walkForCommentAndLikeSection(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walkForCommentAndLikeSection(root.optJSONObject("contents"), 0)

        if (videoLikeCountText.isBlank() && videoLikeCountNumeric > 0L) {
            videoLikeCountText = formatCompactLikeCount(videoLikeCountNumeric)
        } else if (videoLikeCountNumeric == 0L && videoLikeCountText.isNotBlank()) {
            videoLikeCountNumeric = parseCompactCountLong(videoLikeCountText)
        }

        return CommentsEntryMeta(
            defaultToken = defaultToken ?: topToken ?: newestToken,
            topToken = topToken,
            newestToken = newestToken,
            commentCountText = commentCountText,
            commentsDisabled = commentsDisabled && defaultToken == null && topToken == null,
            createCommentParams = createCommentParams,
            videoLikeCountText = videoLikeCountText,
            videoLikeCountNumeric = videoLikeCountNumeric,
            videoLikeStatus = videoLikeStatus
        )
    }

    fun formatCompactLikeCount(count: Long): String {
        if (count <= 0L) return "Like"
        return when {
            count >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", count / 1_000_000_000.0).removeSuffix(".0B") + if (String.format(Locale.US, "%.1fB", count / 1_000_000_000.0).endsWith(".0B")) "B" else ""
            count >= 1_000_000L -> {
                val formatted = String.format(Locale.US, "%.1f", count / 1_000_000.0).removeSuffix(".0")
                "${formatted}M"
            }
            count >= 1_000L -> {
                val formatted = String.format(Locale.US, "%.1f", count / 1_000.0).removeSuffix(".0")
                "${formatted}K"
            }
            else -> count.toString()
        }
    }

    private fun parseCompactCountLong(raw: String): Long {
        if (raw.isBlank()) return 0L
        val cleaned = raw.lowercase(Locale.US)
            .replace("likes", "")
            .replace("like", "")
            .replace(",", "")
            .trim()
        val token = cleaned.split(" ").firstOrNull { it.any { ch -> ch.isDigit() } } ?: return 0L
        return runCatching {
            when {
                token.endsWith("b") -> (token.removeSuffix("b").toDouble() * 1_000_000_000L).toLong()
                token.endsWith("m") -> (token.removeSuffix("m").toDouble() * 1_000_000L).toLong()
                token.endsWith("k") -> (token.removeSuffix("k").toDouble() * 1_000L).toLong()
                else -> token.filter { it.isDigit() }.toLongOrNull() ?: 0L
            }
        }.getOrDefault(0L)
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
     * 2. Legacy `commentThreadRenderer.comment.commentRenderer` / `commentRenderer`,
     * as well as `createCommentParams` (for posting top-level comments) and per-comment `createReplyParams`.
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
        val replyParamsByEntityKey = LinkedHashMap<String, String>()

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

                payload.optJSONObject("engagementToolbarSurfaceEntityPayload")?.let { surface ->
                    val rp = findCreateReplyParams(surface)
                    if (!rp.isNullOrBlank() && entityKey.isNotEmpty()) {
                        replyParamsByEntityKey[entityKey] = rp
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
                    val rp = findCreateReplyParams(cep)
                    if (!rp.isNullOrBlank()) {
                        if (cepKey.isNotEmpty()) replyParamsByEntityKey[cepKey] = rp
                        if (commentId.isNotEmpty()) replyParamsByEntityKey[commentId] = rp
                    }
                }
            }
        }

        var totalCountText = fallbackCountText
        var topToken: String? = fallbackTopToken
        var newestToken: String? = fallbackNewestToken
        var nextContinuationToken: String? = null
        var createCommentParams: String? = null
        val collectedComments = LinkedHashMap<String, YouTubeCommentItem>()

        fun processContinuationItemsArray(itemsArray: JSONArray?) {
            if (itemsArray == null) return
            for (i in 0 until itemsArray.length()) {
                val itemObj = itemsArray.optJSONObject(i) ?: continue

                // A. Header with total comment count, Top / Newest sort tokens, and createCommentParams
                itemObj.optJSONObject("commentsHeaderRenderer")?.let { header ->
                    val countStr = extractText(header.optJSONObject("countText"))
                        .ifBlank { extractText(header.optJSONObject("commentsCount")) }
                        .trim()
                    if (countStr.isNotBlank()) {
                        totalCountText = countStr
                    }
                    if (createCommentParams.isNullOrBlank()) {
                        createCommentParams = findCreateCommentParams(header)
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
                    val threadReplyParams = findCreateReplyParams(thread)

                    // 1) Modern commentViewModel inside commentThreadRenderer
                    val rawVm = thread.optJSONObject("commentViewModel")
                    val cvm = rawVm?.optJSONObject("commentViewModel") ?: rawVm
                    var parsedComment: YouTubeCommentItem? = null

                    if (cvm != null) {
                        val commentKey = cvm.optString("commentKey").trim()
                        val commentId = cvm.optString("commentId").trim()
                        val toolbarStateKey = cvm.optString("toolbarStateKey").trim()
                        val toolbarSurfaceKey = cvm.optString("toolbarSurfaceKey").trim()
                        val pinnedText = cvm.optString("pinnedText").trim()
                        val cep = entityByKey[commentKey]
                            ?: entityByCommentId[commentId]
                        val resolvedReplyParams = threadReplyParams
                            ?: replyParamsByEntityKey[toolbarSurfaceKey]
                            ?: replyParamsByEntityKey[commentKey]
                            ?: replyParamsByEntityKey[commentId]
                        if (cep != null) {
                            parsedComment = buildCommentFromEntityPayload(
                                cep = cep,
                                fallbackId = commentId.ifEmpty { commentKey },
                                repliesToken = repliesToken,
                                overrideReplyText = repliesButtonLabel,
                                isPinned = threadHasPin || pinnedText.isNotEmpty(),
                                isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys),
                                fallbackReplyParams = resolvedReplyParams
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
                                forcePinned = threadHasPin,
                                fallbackReplyParams = threadReplyParams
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
                    val toolbarSurfaceKey = cvm.optString("toolbarSurfaceKey").trim()
                    val pinnedText = cvm.optString("pinnedText").trim()
                    val cep = entityByKey[commentKey] ?: entityByCommentId[commentId]
                    val resolvedReplyParams = replyParamsByEntityKey[toolbarSurfaceKey]
                        ?: replyParamsByEntityKey[commentKey]
                        ?: replyParamsByEntityKey[commentId]
                    if (cep != null) {
                        val parsedReply = buildCommentFromEntityPayload(
                            cep = cep,
                            fallbackId = commentId.ifEmpty { commentKey },
                            repliesToken = null,
                            overrideReplyText = "",
                            isPinned = pinnedText.isNotEmpty(),
                            isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys),
                            fallbackReplyParams = resolvedReplyParams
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

        if (createCommentParams.isNullOrBlank()) {
            createCommentParams = findCreateCommentParams(root)
        }

        // Fallback: if `onResponseReceivedEndpoints` used an alternate wrapper, consume any remaining
        // `commentEntityPayload` mutations in order so comments never fail to render.
        if (collectedComments.isEmpty() && entityByKey.isNotEmpty()) {
            for (cep in entityByKey.values) {
                val cepKey = cep.optString("key")
                val item = buildCommentFromEntityPayload(
                    cep = cep,
                    fallbackId = cepKey,
                    repliesToken = null,
                    overrideReplyText = "",
                    isPinned = false,
                    isHeartedFromState = false,
                    fallbackReplyParams = replyParamsByEntityKey[cepKey]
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
            commentsDisabled = false,
            createCommentParams = createCommentParams
        )
    }

    private fun findCreateCommentParams(node: Any?, depth: Int = 0): String? {
        if (node == null || depth > 16) return null
        when (node) {
            is JSONObject -> {
                val direct = node.optString("createCommentParams").trim()
                if (direct.isNotEmpty()) return direct
                node.optJSONObject("createCommentEndpoint")
                    ?.optString("createCommentParams")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findCreateCommentParams(node.opt(keys.next()), depth + 1)?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findCreateCommentParams(node.opt(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun findCreateReplyParams(node: Any?, depth: Int = 0): String? {
        if (node == null || depth > 16) return null
        when (node) {
            is JSONObject -> {
                val direct = node.optString("createReplyParams").trim()
                if (direct.isNotEmpty()) return direct
                node.optJSONObject("createCommentReplyEndpoint")
                    ?.optString("createReplyParams")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
                node.optJSONObject("createCommentReplyDialogEndpoint")
                    ?.optJSONObject("dialog")
                    ?.optJSONObject("commentReplyDialogRenderer")
                    ?.optJSONObject("replyButton")
                    ?.optJSONObject("buttonRenderer")
                    ?.optJSONObject("serviceEndpoint")
                    ?.optJSONObject("createCommentReplyEndpoint")
                    ?.optString("createReplyParams")
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
                val keys = node.keys()
                while (keys.hasNext()) {
                    findCreateReplyParams(node.opt(keys.next()), depth + 1)?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    findCreateReplyParams(node.opt(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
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
        isHeartedFromState: Boolean,
        fallbackReplyParams: String? = null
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

        val createReplyParams = fallbackReplyParams ?: findCreateReplyParams(cep)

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
            createReplyParams = createReplyParams,
            isPinned = isPinned,
            hasCreatorHeart = hasHeart
        )
    }

    private fun parseLegacyCommentRenderer(
        renderer: JSONObject,
        repliesToken: String?,
        overrideReplyText: String,
        forcePinned: Boolean,
        fallbackReplyParams: String? = null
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

        val createReplyParams = fallbackReplyParams ?: findCreateReplyParams(renderer)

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
            createReplyParams = createReplyParams,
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
                    // 2. Shorts / Reel item renderer & modern shortsLockupViewModel
                    node.optJSONObject("reelItemRenderer")?.let { rir ->
                        parseReelItemRenderer(rir)?.let { item ->
                            collected.putIfAbsent(item.videoId, item)
                        }
                    }
                    node.optJSONObject("shortsLockupViewModel")?.let { slvm ->
                        parseShortsLockupViewModel(slvm)?.let { item ->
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
                            key == "shortsLockupViewModel" ||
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

    /**
     * Fetches a dedicated vertical queue of YouTube Shorts starting after [seedVideoId].
     * Combines `youtubei/v1/reel/reel_watch_sequence`, related Shorts from `/next`, and
     * a Shorts search query so vertical swipe navigation always has a deep ad-free queue.
     */
    suspend fun fetchShortsQueue(seedVideoId: String): List<VideoFeedItem> = withContext(Dispatchers.IO) {
        val cleanSeed = seedVideoId.trim()
        val collected = LinkedHashMap<String, VideoFeedItem>()

        // 1. Try InnerTube reel_watch_sequence endpoint
        runCatching {
            val payload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("sequenceParams", cleanSeed)
                put("videoId", cleanSeed)
            }
            val root = postInnerTubeJson(
                "https://www.youtube.com/youtubei/v1/reel/reel_watch_sequence?prettyPrint=false",
                payload
            )
            if (root != null) {
                harvestReelSequenceItems(root, collected)
            }
        }

        // 2. Harvest Shorts from related `/next` results for seedVideoId
        if (cleanSeed.length in 10..12) {
            runCatching {
                val related = executeNextRequest(cleanSeed)
                for (item in related) {
                    if (item.videoId != cleanSeed && item.isShort) {
                        collected.putIfAbsent(item.videoId, item.copy(isShort = true))
                    }
                }
            }
        }

        // 3. Top up queue with Shorts search if fewer than 10 items were returned
        if (collected.size < 10) {
            runCatching {
                val shortsPage = executeSearchRequest(
                    query = "trending shorts #shorts",
                    continuationToken = null,
                    isShortsFilter = true
                )
                for (item in shortsPage.items) {
                    if (item.videoId != cleanSeed) {
                        collected.putIfAbsent(
                            item.videoId,
                            item.copy(
                                isShort = true,
                                durationText = if (item.durationText.isBlank() || item.durationText == "VIDEO") "SHORTS" else item.durationText
                            )
                        )
                    }
                }
            }
        }

        collected.values.toList()
    }

    private fun harvestReelSequenceItems(node: Any?, out: LinkedHashMap<String, VideoFeedItem>, depth: Int = 0) {
        if (node == null || depth > 24) return
        when (node) {
            is JSONObject -> {
                node.optJSONObject("reelItemRenderer")?.let { reel ->
                    parseReelItemRenderer(reel)?.let { out.putIfAbsent(it.videoId, it) }
                }
                node.optJSONObject("shortsLockupViewModel")?.let { lockup ->
                    parseShortsLockupViewModel(lockup)?.let { out.putIfAbsent(it.videoId, it) }
                }
                node.optJSONObject("reelWatchEndpoint")?.let { rwe ->
                    val vid = extractValidVideoIdFromCandidate(rwe.optString("videoId"))
                    if (vid.isNotEmpty() && !out.containsKey(vid)) {
                        val thumb = extractBestThumbnailUrl(rwe.optJSONObject("thumbnail"), vid)
                        out[vid] = VideoFeedItem(
                            videoId = vid,
                            title = "YouTube Short",
                            channelName = "YouTube Shorts",
                            channelAvatarUrl = "",
                            thumbnailUrl = thumb,
                            durationText = "SHORTS",
                            viewCountText = "Shorts",
                            publishedTimeText = "Shorts",
                            isShort = true,
                            isLive = false
                        )
                    }
                }
                val keys = node.keys()
                while (keys.hasNext()) {
                    harvestReelSequenceItems(node.opt(keys.next()), out, depth + 1)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    harvestReelSequenceItems(node.opt(i), out, depth + 1)
                }
            }
        }
    }

    private fun extractValidVideoIdFromCandidate(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.length in 10..12 && trimmed.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
            return trimmed
        }
        val shortsMatch = Regex("""/shorts/([A-Za-z0-9_-]{11})""").find(trimmed)
        if (shortsMatch != null) return shortsMatch.groupValues[1]
        val watchMatch = Regex("""[?&]v=([A-Za-z0-9_-]{11})""").find(trimmed)
        if (watchMatch != null) return watchMatch.groupValues[1]
        return ""
    }

    private fun parseStandardVideoRenderer(
        renderer: JSONObject,
        isShortDefault: Boolean
    ): VideoFeedItem? {
        val rawId = renderer.optString("videoId").trim().ifEmpty {
            renderer.optJSONObject("navigationEndpoint")
                ?.optJSONObject("reelWatchEndpoint")
                ?.optString("videoId")
                .orEmpty()
                .ifEmpty {
                    renderer.optJSONObject("navigationEndpoint")
                        ?.optJSONObject("commandMetadata")
                        ?.optJSONObject("webCommandMetadata")
                        ?.optString("url")
                        .orEmpty()
                }
        }
        val videoId = extractValidVideoIdFromCandidate(rawId)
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

        var isShort = isShortDefault ||
            renderer.optJSONObject("navigationEndpoint")?.optJSONObject("reelWatchEndpoint") != null
        val navUrl = renderer.optJSONObject("navigationEndpoint")
            ?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()
        if (navUrl.contains("/shorts/", ignoreCase = true)) {
            isShort = true
        }

        var isLive = renderer.optBoolean("isLive", false) ||
            renderer.optBoolean("isLiveNow", false) ||
            renderer.optJSONObject("liveBroadcastDetails")?.optBoolean("isLiveNow", false) == true

        var durationText = extractText(renderer.optJSONObject("lengthText")).trim()
        if (durationText.isBlank()) {
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
            if (lengthSec != null && lengthSec > 0L) {
                val mins = lengthSec / 60L
                val secs = lengthSec % 60L
                durationText = String.format(Locale.US, "%d:%02d", mins, secs)
            }
        }
        val overlays = renderer.optJSONArray("thumbnailOverlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val timeOverlay = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                if (timeOverlay != null) {
                    val style = timeOverlay.optString("style")
                    val t = extractText(timeOverlay.optJSONObject("text")).trim()
                    if (style.equals("SHORTS", ignoreCase = true) || t.equals("SHORTS", ignoreCase = true)) {
                        isShort = true
                    }
                    if (style.equals("LIVE", ignoreCase = true) || t.equals("LIVE", ignoreCase = true)) {
                        isLive = true
                    }
                    if (durationText.isBlank() && t.isNotBlank()) {
                        durationText = t
                    }
                }
            }
        }
        val badges = renderer.optJSONArray("badges")
        if (badges != null) {
            for (i in 0 until badges.length()) {
                val br = badges.optJSONObject(i)?.optJSONObject("metadataBadgeRenderer") ?: continue
                val style = br.optString("style")
                val label = br.optString("label")
                if (style.contains("LIVE", ignoreCase = true) || label.equals("LIVE", ignoreCase = true)) {
                    isLive = true
                }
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
            .ifBlank { videoInfoParts.firstOrNull { it.contains("view", ignoreCase = true) || it.contains("watching", ignoreCase = true) }.orEmpty() }
            .trim()
        if (rawViews.contains("watching now", ignoreCase = true) ||
            (rawViews.contains("watching", ignoreCase = true) && durationText.isBlank())
        ) {
            isLive = true
        }
        if (isShort) {
            isLive = false
        }

        if (isLive) {
            durationText = "LIVE"
        } else if (durationText.isBlank()) {
            durationText = if (isShort) "SHORTS" else "VIDEO"
        }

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
            isShort = isShort,
            isLive = isLive
        )
    }

    private fun parseReelItemRenderer(renderer: JSONObject): VideoFeedItem? {
        val rawId = renderer.optString("videoId").trim().ifEmpty {
            renderer.optJSONObject("navigationEndpoint")
                ?.optJSONObject("reelWatchEndpoint")
                ?.optString("videoId")
                .orEmpty()
                .ifEmpty {
                    renderer.optJSONObject("navigationEndpoint")
                        ?.optJSONObject("commandMetadata")
                        ?.optJSONObject("webCommandMetadata")
                        ?.optString("url")
                        .orEmpty()
                }
        }
        val videoId = extractValidVideoIdFromCandidate(rawId)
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
            durationText = "SHORTS",
            viewCountText = viewCountText,
            publishedTimeText = "Shorts",
            isShort = true,
            isLive = false
        )
    }

    private fun parseShortsLockupViewModel(shortsLockup: JSONObject): VideoFeedItem? {
        val tapCommand = shortsLockup.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")
        val rawId = tapCommand?.optJSONObject("reelWatchEndpoint")?.optString("videoId").orEmpty()
            .ifBlank {
                tapCommand?.optJSONObject("commandMetadata")
                    ?.optJSONObject("webCommandMetadata")
                    ?.optString("url")
                    .orEmpty()
            }
            .ifBlank {
                shortsLockup.optString("entityId").removePrefix("shorts-shelf-item-")
            }
        val videoId = extractValidVideoIdFromCandidate(rawId)
        if (videoId.length !in 10..12) return null

        val overlayMetadata = shortsLockup.optJSONObject("overlayMetadata")
        val title = overlayMetadata?.optJSONObject("primaryText")?.optString("content").orEmpty()
            .ifBlank {
                shortsLockup.optJSONObject("accessibilityText")?.optString("content").orEmpty()
            }
            .ifBlank {
                shortsLockup.optString("accessibilityText")
            }
            .trim()
        if (title.isBlank()) return null

        val rawViews = overlayMetadata?.optJSONObject("secondaryText")?.optString("content").orEmpty().trim()
        val viewCountText = normalizeViewCount(rawViews)

        val thumbSources = shortsLockup.optJSONObject("thumbnail")
            ?.optJSONArray("sources")
            ?: shortsLockup.optJSONObject("thumbnailViewModel")
                ?.optJSONObject("thumbnailViewModel")
                ?.optJSONObject("image")
                ?.optJSONArray("sources")
        val thumbUrl = if (thumbSources != null && thumbSources.length() > 0) {
            normalizeImageUrl(thumbSources.optJSONObject(thumbSources.length() - 1)?.optString("url").orEmpty())
        } else {
            "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        }

        return VideoFeedItem(
            videoId = videoId,
            title = title,
            channelName = "YouTube Shorts",
            channelAvatarUrl = "",
            thumbnailUrl = thumbUrl.ifBlank { "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" },
            durationText = "SHORTS",
            viewCountText = viewCountText,
            publishedTimeText = "Shorts",
            isShort = true,
            isLive = false
        )
    }

    private fun parseLockupViewModel(lockup: JSONObject): VideoFeedItem? {
        val tapCommand = lockup.optJSONObject("rendererContext")
            ?.optJSONObject("commandContext")
            ?.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")
        val reelVideoId = tapCommand?.optJSONObject("reelWatchEndpoint")?.optString("videoId").orEmpty()
        val navUrl = tapCommand?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()

        val rawContentId = lockup.optString("contentId").trim()
            .ifEmpty { reelVideoId }
            .ifEmpty { navUrl }
        val contentId = extractValidVideoIdFromCandidate(rawContentId)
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
        var isLive = false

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
                    if (partText.contains("watching now", ignoreCase = true)) {
                        isLive = true
                    }
                    when {
                        i == 0 && j == 0 -> channelName = partText
                        partText.contains("view", ignoreCase = true) ||
                            partText.contains("watching", ignoreCase = true) -> viewCountText = normalizeViewCount(partText)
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

        val contentType = lockup.optString("contentType", "")
        var isShort = reelVideoId.isNotEmpty() ||
            navUrl.contains("/shorts/", ignoreCase = true) ||
            contentType.contains("SHORT", ignoreCase = true) ||
            contentType.contains("REEL", ignoreCase = true)

        var durationText = "VIDEO"
        val overlays = lockup.optJSONObject("contentImage")
            ?.optJSONObject("thumbnailViewModel")
            ?.optJSONArray("overlays")
        if (overlays != null) {
            for (i in 0 until overlays.length()) {
                val badges = overlays.optJSONObject(i)
                    ?.optJSONObject("thumbnailOverlayBadgeViewModel")
                    ?.optJSONArray("thumbnailBadges")
                if (badges != null) {
                    for (b in 0 until badges.length()) {
                        val badgeVm = badges.optJSONObject(b)?.optJSONObject("thumbnailBadgeViewModel") ?: continue
                        val badgeText = badgeVm.optString("text").trim()
                        val badgeStyle = badgeVm.optString("badgeStyle").trim()
                        if (badgeStyle.contains("LIVE", ignoreCase = true) || badgeText.equals("LIVE", ignoreCase = true)) {
                            isLive = true
                        }
                        if (badgeStyle.contains("SHORTS", ignoreCase = true) || badgeText.equals("SHORTS", ignoreCase = true)) {
                            isShort = true
                        }
                        if (badgeText.isNotBlank() && durationText == "VIDEO") {
                            durationText = badgeText
                        }
                    }
                }
            }
        }
        if (isShort) {
            isLive = false
            if (durationText == "VIDEO") durationText = "SHORTS"
        } else if (isLive) {
            durationText = "LIVE"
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
            isShort = isShort,
            isLive = isLive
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
