package com.example.browser

import android.content.Context
import android.webkit.CookieManager
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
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
import java.util.concurrent.atomic.AtomicInteger

enum class VideoFeedCategory(
    val label: String,
    val browseId: String? = null,
    val defaultQuery: String,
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
         * - When signed out (`isSignedIn == false`), returns public guest categories with `Music` accessible
         *   right alongside `All` (Home) without requiring Google Sign-In.
         * - When signed in (`isSignedIn == true`), returns the 6 sections in exact order:
         *   1. Home (`FEwhat_to_watch`), 2. Subscriptions (`FEsubscriptions`), 3. Music (`FEmusic_home`),
         *   4. History (`FEhistory`), 5. Watch Later (`VLWL`), 6. Liked (`VLLL`).
         */
        fun visibleCategories(isSignedIn: Boolean): List<VideoFeedCategory> {
            return if (isSignedIn) {
                listOf(
                    HOME,
                    SUBSCRIPTIONS,
                    MUSIC,
                    HISTORY,
                    WATCH_LATER,
                    LIKED
                )
            } else {
                listOf(
                    ALL,
                    MUSIC,
                    TRENDING,
                    GAMING,
                    NEWS,
                    TECH,
                    EDUCATION
                )
            }
        }
    }
}

@Immutable
data class VideoFeedItem(
    val videoId: String,
    val title: String,
    val channelName: String,
    val channelAvatarUrl: String,
    val thumbnailUrl: String,
    val durationText: String,
    val viewCountText: String,
    val publishedTimeText: String,
    val isLive: Boolean = false,
        val channelId: String = "",
    val historyDateLabel: String = ""
) {
    val duration: String
        get() = durationText
}

typealias VideoItem = VideoFeedItem

@Immutable
data class VideoFeedPage(
    val items: List<VideoFeedItem>,
    val continuationToken: String? = null
)

@Immutable
data class MusicMoodChip(
    val label: String,
    val params: String,
    val isSelected: Boolean = false
)

@Immutable
data class MusicSongsPage(
    val items: List<VideoItem>,
    val moodChips: List<MusicMoodChip> = emptyList(),
    val continuationToken: String? = null
)

enum class VideoLikeStatus {
    LIKE,
    DISLIKE,
    INDIFFERENT
}

@Immutable
data class SubscribedChannel(
    val channelId: String,
    val title: String,
    val avatarUrl: String,
    val hasNewContent: Boolean = false,
    val videosParams: String? = null
)
enum class SearchSortBy(val label: String, val protoValue: Int) {
    RELEVANCE("Relevance", 0),
    UPLOAD_DATE("Latest", 2),
    VIEW_COUNT("Most Viewed", 3)
}

enum class SearchUploadDate(val label: String, val protoValue: Int) {
    ANY("Any time", 0),
    TODAY("Today", 2),
    THIS_WEEK("This week", 3),
    THIS_MONTH("This month", 4)
}

enum class SearchDuration(val label: String, val protoValue: Int) {
    ANY("Any length", 0),
    SHORT("< 4 min", 1),
    MEDIUM("4–20 min", 3),
    LONG("> 20 min", 2)
}

@Immutable
data class SearchFilterState(
    val sortBy: SearchSortBy = SearchSortBy.RELEVANCE,
    val uploadDate: SearchUploadDate = SearchUploadDate.ANY,
    val duration: SearchDuration = SearchDuration.ANY
) {
    val isDefault: Boolean
        get() = sortBy == SearchSortBy.RELEVANCE &&
            uploadDate == SearchUploadDate.ANY &&
            duration == SearchDuration.ANY

    fun cacheKeySuffix(): String =
        if (isDefault) "" else "${sortBy.name}:${uploadDate.name}:${duration.name}"

    fun toInnerTubeParams(): String? {
        if (isDefault) return null
        val outer = java.io.ByteArrayOutputStream()
        if (sortBy != SearchSortBy.RELEVANCE) {
            outer.write(0x08)
            outer.write(sortBy.protoValue)
        }
        val inner = java.io.ByteArrayOutputStream()
        if (uploadDate != SearchUploadDate.ANY) {
            inner.write(0x08)
            inner.write(uploadDate.protoValue)
        }
        if (duration != SearchDuration.ANY) {
            inner.write(0x18)
            inner.write(duration.protoValue)
        }
        val innerBytes = inner.toByteArray()
        if (innerBytes.isNotEmpty()) {
            outer.write(0x12)
            outer.write(innerBytes.size)
            outer.write(innerBytes)
        }
        val bytes = outer.toByteArray()
        return if (bytes.isEmpty()) {
            null
        } else {
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }
    }
}



enum class CommentSortOrder(val label: String) {
    TOP("Top"),
    NEWEST("Newest")
}

@Immutable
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
    val hasCreatorHeart: Boolean = false,
    val isLiked: Boolean = false,
    val likeCountLikedText: String = "",
    val likeCountNotLikedText: String = "",
    val likeActionToken: String? = null,
    val unlikeActionToken: String? = null
)

typealias CommentItem = YouTubeCommentItem

@Immutable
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

@Immutable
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
      private const val FEEDBACK_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/feedback?prettyPrint=false"
    private const val PERFORM_COMMENT_ACTION_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/comment/perform_comment_action?prettyPrint=false"

    private const val DEFAULT_CHANNEL_VIDEOS_PARAMS = "EgZ2aWRlb3PyBgQKAjoA"

    private const val WEB_USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    private const val WEB_CLIENT_VERSION = "2.20241126.01.00"

    private const val MUSIC_ORIGIN = "https://music.youtube.com"
    private const val MUSIC_MOBILE_ORIGIN = "https://m.youtube.com"
    private const val MUSIC_BROWSE_ENDPOINT =
        "https://music.youtube.com/youtubei/v1/browse?prettyPrint=false"
    private const val MUSIC_NEXT_ENDPOINT =
        "https://music.youtube.com/youtubei/v1/next?prettyPrint=false"
    private const val WEB_REMIX_CLIENT_NAME = "WEB_REMIX"
    private const val WEB_REMIX_CLIENT_ID = "67"
    private const val WEB_REMIX_CLIENT_VERSION = "1.20250501.01.00"
    private const val MUSIC_HOME_BROWSE_ID = "FEmusic_home"
    private const val MUSIC_EXPLORE_BROWSE_ID = "FEmusic_explore"
    private const val MUSIC_NEW_RELEASES_BROWSE_ID = "FEmusic_new_releases"
    private const val MUSIC_CHARTS_BROWSE_ID = "FEmusic_charts"
    private const val MUSIC_HUB_FALLBACK_BROWSE_ID = "UC-9-kyTW8ZkZNDHQJ6FgpwQ"
    private const val MUSIC_CONT_PREFIX_BROWSE = "yt_music_browse:"
    private const val MUSIC_CONT_PREFIX_SEARCH = "yt_music_search:"
    private const val MUSIC_CONT_PREFIX_ROTATE = "yt_music_rotate:"
    private const val MUSIC_CONT_PREFIX_FALLBACK_MOOD = "yt_music_mood:"
    private const val MAX_MUSIC_ROTATE_PAGES = 25
    private const val MIN_MUSIC_PRIMARY_TRACKS = 6
    private const val MIN_MUSIC_UP_NEXT_TRACKS = 4
    private const val MIN_SONG_DURATION_SECONDS = 45
    private const val MAX_SONG_DURATION_SECONDS = 600

    private val MUSIC_EXPLORE_ROTATION_BROWSE_IDS = listOf(
        MUSIC_EXPLORE_BROWSE_ID,
        MUSIC_NEW_RELEASES_BROWSE_ID,
        MUSIC_CHARTS_BROWSE_ID
    )

    private val MUSIC_DISCOVERY_QUERIES = listOf(
        "new music releases official audio",
        "trending songs official audio",
        "indie pop songs official audio",
        "chill r&b soul songs official audio",
        "hip hop rap songs official audio",
        "electronic dance melodic songs official audio",
        "acoustic guitar indie songs official audio",
        "bollywood hindi new songs official audio",
        "alternative rock songs official audio",
        "lofi chill beats songs official audio",
        "global top hits songs official audio",
        "late night drive synthpop songs official audio",
        "afrobeats amapiano songs official audio",
        "pop hits official music video",
        "dream pop bedroom indie songs official audio",
        "classic hits remastered official audio",
        "soul funk groove songs official audio",
        "kpop new releases official audio",
        "latin pop reggaeton songs official audio",
        "feel good upbeat songs official audio"
    )

    private val MUSIC_FALLBACK_MOOD_QUERY_POOLS: Map<String, List<String>> = mapOf(
        "trending" to listOf(
            "trending official audio songs",
            "new music friday official audio",
            "global top songs official audio",
            "viral hits songs official audio",
            "chart topping pop songs official audio"
        ),
        "chill" to listOf(
            "chill acoustic lofi songs official audio",
            "mellow indie folk songs official audio",
            "soft r&b chill songs official audio",
            "ambient downtempo chill songs official audio",
            "coffeehouse acoustic songs official audio"
        ),
        "workout" to listOf(
            "workout gym upbeat songs official audio",
            "high energy hip hop workout official audio",
            "electronic workout dance songs official audio",
            "running cardio motivation songs official audio",
            "rock gym pump up songs official audio"
        ),
        "focus" to listOf(
            "focus instrumental ambient music songs",
            "deep focus piano study tracks official audio",
            "lofi study beats instrumental songs",
            "cinematic ambient instrumental tracks",
            "minimal electronic focus music songs"
        )
    )

    private val STRICT_VIDEO_ID_REGEX = Regex("""^[A-Za-z0-9_-]{11}$""")
    private val DURATION_TOKEN_REGEX = Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")
    private val NON_MUSIC_TITLE_REGEX = Regex(
        """(?i)(?:\b(?:podcast|podcasts|interview|interviews|trailer|trailers|full\s+movie|vlog|vlogs|reaction|reactions|episode|episodes|gameplay|news)\b|#shorts\b)"""
    )
    private val GENERIC_MUSIC_TYPE_LABELS = setOf(
        "song", "video", "single", "ep", "album", "playlist", "artist", "radio"
    )

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val httpClient: OkHttpClient = VidTubeNetworkShared.baseHttpClient.newBuilder()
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
    private val musicUpNextCache = ConcurrentHashMap<String, List<VideoItem>>()
    private val channelVideosCache = ConcurrentHashMap<String, CachedPage>()
       private val channelAvatarCache = ConcurrentHashMap<String, String>()
    private val channelSubscriberCache = ConcurrentHashMap<String, String>()
    private val channelAvatarNegativeCache = ConcurrentHashMap<String, Long>()
    private const val FEED_FILTER_PREFS = "vidtube_feed_filter_prefs"
    private const val KEY_NOT_INTERESTED_VIDEOS = "not_interested_videos"
    private const val KEY_BLOCKED_CHANNELS = "blocked_channels"
    private val notInterestedVideoIds = ConcurrentHashMap.newKeySet<String>()
    private val blockedChannelKeys = ConcurrentHashMap.newKeySet<String>()
    private val inFlightChannelAvatarRequests = ConcurrentHashMap<String, CompletableDeferred<String>>()
    private val channelAvatarLookupSemaphore = Semaphore(4)
    @Volatile
    private var cachedSubscribedChannels: List<SubscribedChannel> = emptyList()
    @Volatile
    private var cachedSubscribedChannelsTimestampMs: Long = 0L
    private const val CACHE_TTL_MS = 8 * 60 * 1000L
    private const val AVATAR_NEGATIVE_CACHE_TTL_MS = 5 * 60 * 1000L

    private inline fun <T> runSuspendCatching(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }

    private val musicRotationCounter = AtomicInteger(0)
    private val musicHistoryLock = Any()
    private val lastShownMusicFeedIds = HashSet<String>()
    private val shownInCurrentMusicSessionIds = HashSet<String>()
    fun initializeFeedFilters(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(FEED_FILTER_PREFS, Context.MODE_PRIVATE)
        prefs.getStringSet(KEY_NOT_INTERESTED_VIDEOS, emptySet())?.forEach { id ->
            if (id.isNotBlank()) notInterestedVideoIds.add(id)
        }
        prefs.getStringSet(KEY_BLOCKED_CHANNELS, emptySet())?.forEach { key ->
            if (key.isNotBlank()) blockedChannelKeys.add(key)
        }
    }

    private fun pruneHiddenItemsFromCaches() {
        feedCache.entries.forEach { (key, cached) ->
            val filtered = cached.page.items.filterNot(::isItemHiddenByUser)
            if (filtered.size != cached.page.items.size) {
                feedCache[key] = cached.copy(page = cached.page.copy(items = filtered))
            }
        }
        relatedCache.entries.forEach { (key, items) ->
            val filtered = items.filterNot(::isItemHiddenByUser)
            if (filtered.size != items.size) {
                relatedCache[key] = filtered
            }
        }
        musicUpNextCache.entries.forEach { (key, items) ->
            val filtered = items.filterNot(::isItemHiddenByUser)
            if (filtered.size != items.size) {
                musicUpNextCache[key] = filtered
            }
        }
    }

    fun markVideoNotInterested(context: Context, videoId: String) {
        val cleanId = videoId.trim()
        if (cleanId.isEmpty()) return
        notInterestedVideoIds.add(cleanId)
        context.applicationContext
            .getSharedPreferences(FEED_FILTER_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_NOT_INTERESTED_VIDEOS, HashSet(notInterestedVideoIds))
            .apply()
        pruneHiddenItemsFromCaches()
    }

    fun blockChannelRecommendations(context: Context, channelId: String, channelName: String) {
        val cleanId = channelId.trim()
        val cleanName = channelName.trim().lowercase(Locale.US)
        var changed = false
        if (cleanId.isNotEmpty()) {
            changed = blockedChannelKeys.add("cid:$cleanId") || changed
        }
        if (cleanName.isNotEmpty() &&
            cleanName != "youtube" &&
            cleanName != "youtube music" &&
            cleanName != "youtube channel"
        ) {
            changed = blockedChannelKeys.add("name:$cleanName") || changed
        }
        if (changed) {
            context.applicationContext
                .getSharedPreferences(FEED_FILTER_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY_BLOCKED_CHANNELS, HashSet(blockedChannelKeys))
                .apply()
            pruneHiddenItemsFromCaches()
        }
    }


    fun isItemHiddenByUser(item: VideoFeedItem): Boolean {
        val vid = item.videoId.trim()
        if (vid.isNotEmpty() && vid in notInterestedVideoIds) return true
        val cid = item.channelId.trim()
        if (cid.isNotEmpty() && "cid:$cid" in blockedChannelKeys) return true
        val cname = item.channelName.trim().lowercase(Locale.US)
        if (cname.isNotEmpty() && "name:$cname" in blockedChannelKeys) return true
        return false
    }
    /**
     * Clears the signed-in user's YouTube watch history via InnerTube `youtubei/v1/feedback`
     * by extracting the account's live `CLEAR_WATCH_HISTORY` feedback token from `FEhistory`.
     */
    suspend fun clearAllWatchHistory(): Result<Unit> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            if (!YouTubeAuthManager.isSignedIn()) {
                throw IllegalStateException("Please sign in to clear YouTube watch history.")
            }
            val browsePayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", VideoFeedCategory.HISTORY.browseId ?: "FEhistory")
            }
            val root = postInnerTubeJson(BROWSE_ENDPOINT, browsePayload)
                ?: throw IllegalStateException("Could not reach YouTube history.")

            val feedbackToken = extractClearAllHistoryFeedbackToken(root)
                ?: throw IllegalStateException("Clear history option is unavailable or history is already empty.")

            val feedbackPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("feedbackTokens", JSONArray().put(feedbackToken))
                put("isFeedbackTokenUnencrypted", false)
                put("shouldMerge", false)
            }
            postAuthenticatedInnerTubeWrite(FEEDBACK_ENDPOINT, feedbackPayload).getOrThrow()
            feedCache.remove("auth:cat:${VideoFeedCategory.HISTORY.name}")
            feedCache.remove("signed|${VideoFeedCategory.HISTORY.name}|")
            Unit
        }
    }

    private fun extractClearAllHistoryFeedbackToken(root: JSONObject): String? {
        var foundToken: String? = null

        fun findFeedbackTokenInNode(node: Any?, depth: Int = 0): String? {
            if (node == null || depth > 14) return null
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("feedbackEndpoint")
                        ?.optString("feedbackToken")
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { return it }
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        findFeedbackTokenInNode(node.opt(keys.next()), depth + 1)?.let { return it }
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        findFeedbackTokenInNode(node.opt(i), depth + 1)?.let { return it }
                    }
                }
            }
            return null
        }

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || foundToken != null) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("buttonRenderer")?.let { btn ->
                        val label = extractText(btn.optJSONObject("text")).lowercase(Locale.US)
                        val iconType = btn.optJSONObject("icon")?.optString("iconType").orEmpty()
                        if ((label.contains("clear") && label.contains("history")) ||
                            iconType.contains("DELETE", ignoreCase = true) ||
                            iconType.contains("TRASH", ignoreCase = true)
                        ) {
                            findFeedbackTokenInNode(btn)?.let { token ->
                                foundToken = token
                                return
                            }
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && foundToken == null) {
                        walk(node.opt(keys.next()), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (foundToken != null) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root, 0)
        return foundToken
    }



    fun clearCache() {
        feedCache.clear()
        relatedCache.clear()
        musicUpNextCache.clear()
        channelVideosCache.clear()
        channelAvatarCache.clear()
        channelSubscriberCache.clear()
        channelAvatarNegativeCache.clear()
        cachedSubscribedChannels = emptyList()
        cachedSubscribedChannelsTimestampMs = 0L
        synchronized(musicHistoryLock) {
            lastShownMusicFeedIds.clear()
            shownInCurrentMusicSessionIds.clear()
        }
        MusicTasteStore.resetRotationMemory()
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
    internal fun postAuthenticatedInnerTubeWrite(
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
        runSuspendCatching {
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
        runSuspendCatching {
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
        runSuspendCatching {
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

    /**
     * Likes or unlikes a top-level comment or reply via `youtubei/v1/comment/perform_comment_action`
     * using the signed-in user's session cookies and `SAPISIDHASH` authorization header.
     */
    suspend fun setCommentLikeStatus(
        actionToken: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val cleanToken = actionToken?.trim().orEmpty()
            require(cleanToken.isNotEmpty()) { "Unable to update like on this comment right now." }
            val payload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("actions", JSONArray().put(cleanToken))
            }
            val responseRoot = postAuthenticatedInnerTubeWrite(PERFORM_COMMENT_ACTION_ENDPOINT, payload).getOrThrow()
            val actionResults = responseRoot.optJSONArray("actionResults")
            if (actionResults != null && actionResults.length() > 0) {
                val firstStatus = actionResults.optJSONObject(0)?.optString("status").orEmpty()
                if (firstStatus.contains("FAILED", ignoreCase = true) ||
                    firstStatus.contains("ERROR", ignoreCase = true)
                ) {
                    throw IllegalStateException("Could not update comment like.")
                }
            }
            Unit
        }
    }

    /**
     * Computes the optimistic like-count label for a comment or reply when toggling like state.
     * Prefers YouTube's pre-formatted `likeCountLiked` / `likeCountNotliked` labels when available.
     */
    fun computeOptimisticCommentLikeCount(
        comment: YouTubeCommentItem,
        nextLiked: Boolean
    ): String {
        if (nextLiked && comment.likeCountLikedText.isNotBlank()) {
            return comment.likeCountLikedText
        }
        if (!nextLiked) {
            if (comment.likeCountNotLikedText.isNotBlank()) {
                return comment.likeCountNotLikedText
            }
            // If YouTube explicitly gave us liked="1" and notLiked="", unliking returns to empty (0)
            if (comment.likeCountLikedText == "1" && comment.likeCountNotLikedText.isEmpty()) {
                return ""
            }
        }
        val currentNumeric = parseCompactCountLong(comment.likeCountText)
        val nextNumeric = if (nextLiked) {
            currentNumeric + 1L
        } else {
            (currentNumeric - 1L).coerceAtLeast(0L)
        }
        return if (nextNumeric <= 0L) "" else formatCompactLikeCount(nextNumeric)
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
        runSuspendCatching {
            if (!YouTubeAuthManager.isSignedIn()) {
                return@runSuspendCatching emptyList()
            }
            val now = System.currentTimeMillis()
            if (!forceRefresh &&
                cachedSubscribedChannels.isNotEmpty() &&
                now - cachedSubscribedChannelsTimestampMs < CACHE_TTL_MS
            ) {
                return@runSuspendCatching cachedSubscribedChannels
            }

            val collected = LinkedHashMap<String, SubscribedChannel>()
            var lastError: Throwable? = null

            // 1. Query `FEchannels` (dedicated subscribed channels list)
            val channelsPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", "FEchannels")
            }
            runSuspendCatching {
                postInnerTubeJson(BROWSE_ENDPOINT, channelsPayload)
            }.onSuccess { root ->
                root?.let { parseSubscribedChannelsFromJson(it, collected) }
            }.onFailure { err ->
                lastError = err
            }

            // 2. Also query or inspect `FEsubscriptions` to capture channels with recent uploads & channel Guide/Shelf entries
            val subsPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", "FEsubscriptions")
            }
            runSuspendCatching {
                postInnerTubeJson(BROWSE_ENDPOINT, subsPayload)
            }.onSuccess { subsRoot ->
                subsRoot?.let { parseSubscribedChannelsFromJson(it, collected) }
            }.onFailure { err ->
                lastError = err
            }

            val resultList = collected.values.toList()
            if (resultList.isEmpty()) {
                lastError?.let { throw it }
            }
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
        runSuspendCatching {
            val cleanChannelId = channelId.trim()
            require(cleanChannelId.isNotEmpty()) { "Invalid channel ID" }
            val cacheKey = "channel:$cleanChannelId"

            if (forceRefresh && continuationToken.isNullOrBlank()) {
                channelVideosCache.remove(cacheKey)
            } else if (!forceRefresh && continuationToken.isNullOrBlank()) {
                channelVideosCache[cacheKey]?.let { cached ->
                    if (System.currentTimeMillis() - cached.timestampMs < CACHE_TTL_MS &&
                        cached.page.items.isNotEmpty()
                    ) {
                        return@runSuspendCatching cached.page
                    }
                }
            }

            if (!continuationToken.isNullOrBlank()) {
                val contPayload = JSONObject().apply {
                    put("context", buildWebContextJson())
                    put("continuation", continuationToken)
                }
                val contRoot = postInnerTubeJson(BROWSE_ENDPOINT, contPayload)
                    ?: return@runSuspendCatching VideoFeedPage(emptyList(), null)
                return@runSuspendCatching parseVideoFeedPageFromJson(contRoot)
            }

            // First try with Videos tab params (`EgZ2aWRlb3PyBgQKAjoA` or channel-provided params)
            val primaryPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", cleanChannelId)
                put("params", videosParams?.takeIf { it.isNotBlank() } ?: DEFAULT_CHANNEL_VIDEOS_PARAMS)
            }
            val primaryAttempt = runSuspendCatching {
                postInnerTubeJson(BROWSE_ENDPOINT, primaryPayload)
            }
            var page = primaryAttempt.getOrNull()?.let { parseVideoFeedPageFromJson(it) }
                ?: VideoFeedPage(emptyList(), null)

            // Fallback to default channel browse (Home tab) if Videos tab params returned empty or failed
            if (page.items.isEmpty()) {
                val fallbackPayload = JSONObject().apply {
                    put("context", buildWebContextJson())
                    put("browseId", cleanChannelId)
                }
                val fallbackRoot = postInnerTubeJson(BROWSE_ENDPOINT, fallbackPayload)
                if (fallbackRoot != null) {
                    page = parseVideoFeedPageFromJson(fallbackRoot)
                } else {
                    primaryAttempt.exceptionOrNull()?.let { throw it }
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
        forceRefresh: Boolean = false,
        searchFilter: SearchFilterState = SearchFilterState()
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val signedIn = YouTubeAuthManager.isSignedIn()
            val effectiveCategory = if (!signedIn && category.isPersonalSection) {
                VideoFeedCategory.ALL
            } else {
                category
            }

            val cleanQuery = searchQuery.trim()
            val authPrefix = if (signedIn) "auth" else "guest"
            val filterSuffix = searchFilter.cacheKeySuffix()
            val cacheKey = if (cleanQuery.isNotEmpty()) {
                "$authPrefix:search:${cleanQuery.lowercase()}:$filterSuffix"
            } else {
                "$authPrefix:cat:${effectiveCategory.name}"
            }

                       val isDiscoveryFeed = cleanQuery.isEmpty() &&
                (!effectiveCategory.isPersonalSection || effectiveCategory == VideoFeedCategory.HOME)

                       val previousRefreshToken = if (forceRefresh && continuationToken == null) {
                feedCache.remove(cacheKey)?.page?.continuationToken?.takeIf {
                    (isDiscoveryFeed || cleanQuery.isNotEmpty()) && it.isNotBlank()
                }
            } else {
                                if (!forceRefresh && continuationToken == null && cleanQuery.isEmpty()) {
                    feedCache[cacheKey]?.let { cached ->
                        if (System.currentTimeMillis() - cached.timestampMs < CACHE_TTL_MS &&
                            cached.page.items.isNotEmpty()
                        ) {
                            val items = if (isDiscoveryFeed) {
                                cached.page.items.filterNot(::isItemHiddenByUser)
                            } else {
                                cached.page.items
                            }
                            if (items.isNotEmpty()) {
                                return@runSuspendCatching cached.page.copy(items = items)
                            }
                        }
                    }
                }
     null
            }

            val effectiveContinuation = continuationToken?.takeIf { it.isNotBlank() } ?: previousRefreshToken

                    val rawPage: VideoFeedPage = when {
                              // 1. Continuation pagination or pull-to-refresh next-batch request
                !effectiveContinuation.isNullOrBlank() -> {
                    val isPersonalFeed = signedIn && effectiveCategory.isPersonalSection
                    if (effectiveCategory.browseId != null && cleanQuery.isEmpty()) {
                        val browseAttempt = runSuspendCatching {
                            executeBrowseRequest(
                                browseId = null,
                                continuationToken = effectiveContinuation,
                                requireAuth = isPersonalFeed
                            )
                        }
                        val browseContPage = browseAttempt.getOrNull()
                        if (browseContPage != null && browseContPage.items.isNotEmpty()) {
                            browseContPage
                        } else if (isPersonalFeed) {
                            if (continuationToken == null) {
                                executeBrowseRequest(
                                    browseId = effectiveCategory.browseId,
                                    continuationToken = null,
                                    requireAuth = true
                                )
                            } else {
                                browseAttempt.exceptionOrNull()?.let { throw it }
                                VideoFeedPage(emptyList(), null)
                            }
                        } else {
                            val searchFallback = executeSearchRequest(
                                query = null,
                                continuationToken = effectiveContinuation
                            )
                            if (searchFallback.items.isEmpty()) {
                                browseAttempt.exceptionOrNull()?.let { throw it }
                            }
                            searchFallback
                        }
                    } else {
                        val searchAttempt = runSuspendCatching {
                            executeSearchRequest(
                                query = null,
                                continuationToken = effectiveContinuation
                            )
                        }
                        val searchContPage = searchAttempt.getOrNull()
                        if (searchContPage != null && searchContPage.items.isNotEmpty()) {
                            searchContPage
                        } else {
                            val browseFallback = executeBrowseRequest(
                                browseId = null,
                                continuationToken = effectiveContinuation
                            )
                            if (browseFallback.items.isEmpty()) {
                                searchAttempt.exceptionOrNull()?.let { throw it }
                            }
                            browseFallback
                        }
                    }
                }

                // 2. Explicit user search query
                cleanQuery.isNotEmpty() -> {
                    executeSearchRequest(
                        query = cleanQuery,
                        continuationToken = null,
                        params = searchFilter.toInnerTubeParams()
                    )
                }

                // 3. Personal Signed-In Sections (Home, Subscriptions, History, Watch Later, Liked)
                // Strictly authenticated — never fall back to FEtrending or generic search
                effectiveCategory.isPersonalSection && effectiveCategory.browseId != null -> {
                    val personalPage = executeBrowseRequest(
                        browseId = effectiveCategory.browseId,
                        continuationToken = null,
                        requireAuth = true
                    )
                    if (personalPage.items.isEmpty() && effectiveCategory == VideoFeedCategory.HOME) {
                        throw IllegalStateException("Could not load your personalized Home feed. Pull to refresh or sign in again.")
                    }
                    personalPage
                }

                // 4. "All" or "Trending" browse (signed-in ALL routes strictly to authenticated Home)
                effectiveCategory.browseId != null -> {
                    if (signedIn && effectiveCategory == VideoFeedCategory.ALL) {
                        val homePage = executeBrowseRequest(
                            browseId = "FEwhat_to_watch",
                            continuationToken = null,
                            requireAuth = true
                        )
                        if (homePage.items.isEmpty()) {
                            throw IllegalStateException("Could not load your personalized Home feed. Pull to refresh or sign in again.")
                        }
                        homePage
                    } else {
                        val browsePage = runSuspendCatching {
                            executeBrowseRequest(browseId = effectiveCategory.browseId, continuationToken = null)
                        }.getOrNull()

                        if (browsePage != null && browsePage.items.size >= 4) {
                            browsePage
                        } else {
                            executeSearchRequest(
                                query = effectiveCategory.defaultQuery,
                                continuationToken = null
                            )
                        }
                    }
                }


                // 5. Category chip filter (Music, Gaming, News, Tech, Education)
                else -> {
                    executeSearchRequest(
                        query = effectiveCategory.defaultQuery,
                        continuationToken = null
                    )
                }
            }

            val filteredItems = if (isDiscoveryFeed) {
                rawPage.items.filterNot(::isItemHiddenByUser)
            } else {
                rawPage.items
            }
            val page = if (continuationToken == null && isDiscoveryFeed && filteredItems.size > 1) {
                rawPage.copy(items = filteredItems.shuffled())
            } else {
                rawPage.copy(items = filteredItems)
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
            val filteredCached = cached.filterNot(::isItemHiddenByUser)
            if (filteredCached.isNotEmpty()) return@withContext filteredCached
        }

        val fromNext = runSuspendCatching {
            executeNextRequest(cleanId)
        }.getOrDefault(emptyList())
            .filter { it.videoId != cleanId }
            .distinctBy { it.videoId }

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

        val fromSearch = runSuspendCatching {
            executeSearchRequest(
                query = fallbackQuery,
                continuationToken = null
            ).items
        }.getOrDefault(emptyList())
            .filter { it.videoId != cleanId }

               val combined = (fromNext + fromSearch)
            .distinctBy { it.videoId }
            .filterNot(::isItemHiddenByUser)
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
        runSuspendCatching {
            val cleanId = videoId.trim()
            if (cleanId.isEmpty() && explicitContinuationToken.isNullOrBlank()) {
                return@runSuspendCatching VideoCommentsPage(comments = emptyList())
            }

            if (!explicitContinuationToken.isNullOrBlank()) {
                val page = executeCommentsContinuationRequest(
                    continuationToken = explicitContinuationToken,
                    fallbackCountText = knownTotalCountText,
                    fallbackTopToken = knownTopToken,
                    fallbackNewestToken = knownNewestToken
                )
                return@runSuspendCatching page
            }

            // Step 1: Call /youtubei/v1/next with videoId to discover comments continuation tokens, like metadata & header metadata
            val nextPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("videoId", cleanId)
            }
            val nextRoot = postInnerTubeJson(NEXT_ENDPOINT, nextPayload)
                ?: return@runSuspendCatching VideoCommentsPage(comments = emptyList())

            val extractedMeta = extractCommentsEntryMetadataFromNext(nextRoot)
            if (extractedMeta.commentsDisabled) {
                return@runSuspendCatching VideoCommentsPage(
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
                return@runSuspendCatching VideoCommentsPage(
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
                return@runSuspendCatching newestPage.copy(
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
        runSuspendCatching {
            val cleanToken = continuationToken.trim()
            if (cleanToken.isEmpty()) {
                return@runSuspendCatching VideoCommentRepliesPage(emptyList(), null)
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
        return VidTubeNetworkShared.formatCompactCount(count, zeroFallback = "Like")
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
        // 1. Index all modern `commentEntityPayload`, `engagementToolbarStateEntityPayload`, and
        // `engagementToolbarSurfaceEntityPayload` mutations
        val entityByKey = LinkedHashMap<String, JSONObject>()
        val entityByCommentId = LinkedHashMap<String, JSONObject>()
        val heartedStateKeys = HashSet<String>()
        val likedStateKeys = HashSet<String>()
        val likeActionTokenByEntityKey = LinkedHashMap<String, String>()
        val unlikeActionTokenByEntityKey = LinkedHashMap<String, String>()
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
                    val stateKey = toolbarState.optString("key").trim().ifEmpty { entityKey }
                    if (toolbarState.optString("heartState")
                            .equals("TOOLBAR_HEART_STATE_HEARTED", ignoreCase = true)
                    ) {
                        if (entityKey.isNotEmpty()) heartedStateKeys.add(entityKey)
                        if (stateKey.isNotEmpty()) heartedStateKeys.add(stateKey)
                    }
                    if (toolbarState.optString("likeState")
                            .equals("TOOLBAR_LIKE_STATE_LIKED", ignoreCase = true)
                    ) {
                        if (entityKey.isNotEmpty()) likedStateKeys.add(entityKey)
                        if (stateKey.isNotEmpty()) likedStateKeys.add(stateKey)
                    }
                }

                payload.optJSONObject("engagementToolbarSurfaceEntityPayload")?.let { surface ->
                    val surfaceKey = surface.optString("key").trim().ifEmpty { entityKey }
                    val rp = findCreateReplyParams(surface)
                    if (!rp.isNullOrBlank()) {
                        if (entityKey.isNotEmpty()) replyParamsByEntityKey[entityKey] = rp
                        if (surfaceKey.isNotEmpty()) replyParamsByEntityKey[surfaceKey] = rp
                    }
                    val likeTok = extractPerformCommentActionToken(surface.optJSONObject("likeCommand"))
                    if (!likeTok.isNullOrBlank()) {
                        if (entityKey.isNotEmpty()) likeActionTokenByEntityKey[entityKey] = likeTok
                        if (surfaceKey.isNotEmpty()) likeActionTokenByEntityKey[surfaceKey] = likeTok
                    }
                    val unlikeTok = extractPerformCommentActionToken(surface.optJSONObject("unlikeCommand"))
                    if (!unlikeTok.isNullOrBlank()) {
                        if (entityKey.isNotEmpty()) unlikeActionTokenByEntityKey[entityKey] = unlikeTok
                        if (surfaceKey.isNotEmpty()) unlikeActionTokenByEntityKey[surfaceKey] = unlikeTok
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
                        val resolvedLikeToken = likeActionTokenByEntityKey[toolbarSurfaceKey]
                            ?: likeActionTokenByEntityKey[commentKey]
                            ?: likeActionTokenByEntityKey[commentId]
                        val resolvedUnlikeToken = unlikeActionTokenByEntityKey[toolbarSurfaceKey]
                            ?: unlikeActionTokenByEntityKey[commentKey]
                            ?: unlikeActionTokenByEntityKey[commentId]
                        if (cep != null) {
                            parsedComment = buildCommentFromEntityPayload(
                                cep = cep,
                                fallbackId = commentId.ifEmpty { commentKey },
                                repliesToken = repliesToken,
                                overrideReplyText = repliesButtonLabel,
                                isPinned = threadHasPin || pinnedText.isNotEmpty(),
                                isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys),
                                isLikedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, likedStateKeys),
                                likeActionToken = resolvedLikeToken,
                                unlikeActionToken = resolvedUnlikeToken,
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
                    val resolvedLikeToken = likeActionTokenByEntityKey[toolbarSurfaceKey]
                        ?: likeActionTokenByEntityKey[commentKey]
                        ?: likeActionTokenByEntityKey[commentId]
                    val resolvedUnlikeToken = unlikeActionTokenByEntityKey[toolbarSurfaceKey]
                        ?: unlikeActionTokenByEntityKey[commentKey]
                        ?: unlikeActionTokenByEntityKey[commentId]
                    if (cep != null) {
                        val parsedReply = buildCommentFromEntityPayload(
                            cep = cep,
                            fallbackId = commentId.ifEmpty { commentKey },
                            repliesToken = null,
                            overrideReplyText = "",
                            isPinned = pinnedText.isNotEmpty(),
                            isHeartedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, heartedStateKeys),
                            isLikedFromState = toolbarStateKey.isNotEmpty() && toolbarStateKeysMatch(toolbarStateKey, likedStateKeys),
                            likeActionToken = resolvedLikeToken,
                            unlikeActionToken = resolvedUnlikeToken,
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

    private fun extractPerformCommentActionToken(node: Any?, depth: Int = 0): String? {
        if (node == null || depth > 10) return null
        when (node) {
            is JSONObject -> {
                node.optJSONObject("performCommentActionEndpoint")
                    ?.optString("action")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { return it }
                val keys = node.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key == "prepareAccountCommand") continue
                    extractPerformCommentActionToken(node.opt(key), depth + 1)?.let { return it }
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    extractPerformCommentActionToken(node.opt(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun toolbarStateKeysMatch(key: String, stateKeys: Set<String>): Boolean {
        return key in stateKeys
    }

    private fun buildCommentFromEntityPayload(
        cep: JSONObject,
        fallbackId: String,
        repliesToken: String?,
        overrideReplyText: String,
        isPinned: Boolean,
        isHeartedFromState: Boolean,
        isLikedFromState: Boolean = false,
        likeActionToken: String? = null,
        unlikeActionToken: String? = null,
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

        val likeCountNotLiked = toolbar?.optString("likeCountNotliked").orEmpty().trim()
        val likeCountLiked = toolbar?.optString("likeCountLiked").orEmpty().trim()
        val a11yLikesFallback = toolbar?.optString("likeCountA11y").orEmpty().trim()
            .takeIf { parseCompactCountLong(it) > 0L }
            .orEmpty()
        val likeCountText = if (isLikedFromState) {
            likeCountLiked.ifBlank { likeCountNotLiked }.ifBlank { a11yLikesFallback }
        } else {
            likeCountNotLiked.ifBlank {
                if (likeCountLiked == "1") "" else a11yLikesFallback
            }
        }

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
            hasCreatorHeart = hasHeart,
            isLiked = isLikedFromState,
            likeCountLikedText = likeCountLiked,
            likeCountNotLikedText = likeCountNotLiked,
            likeActionToken = likeActionToken,
            unlikeActionToken = unlikeActionToken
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
        val actionButtons = renderer.optJSONObject("actionButtons")
            ?.optJSONObject("commentActionButtonsRenderer")
        val hasCreatorHeart = actionButtons?.optJSONObject("creatorHeart") != null
        val likeToggle = actionButtons?.optJSONObject("likeButton")?.optJSONObject("toggleButtonRenderer")
        val isLiked = likeToggle?.optBoolean("isToggled", false) == true
        val likeActionToken = extractPerformCommentActionToken(likeToggle?.optJSONObject("defaultServiceEndpoint"))
        val unlikeActionToken = extractPerformCommentActionToken(likeToggle?.optJSONObject("toggledServiceEndpoint"))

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
            hasCreatorHeart = hasCreatorHeart,
            isLiked = isLiked,
            likeActionToken = likeActionToken,
            unlikeActionToken = unlikeActionToken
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

    internal fun buildWebContextJson(): JSONObject {
        val country = Locale.getDefault().country.takeIf { it.length == 2 } ?: "IN"
        val clientJson = JSONObject().apply {
            put("clientName", "WEB")
            put("clientVersion", WEB_CLIENT_VERSION)
            put("hl", "en")
            put("gl", country)
            put("utcOffsetMinutes", 0)
        }
        val userJson = JSONObject().apply {
            put("lockedSafetyMode", false)
            put("enableSafetyMode", false)
        }
        return JSONObject().apply {
            put("client", clientJson)
            put("user", userJson)
        }
    }

    private fun executeBrowseRequest(
        browseId: String?,
        continuationToken: String?,
        requireAuth: Boolean = false
    ): VideoFeedPage {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("racyCheckOk", true)
            put("contentCheckOk", true)
            if (!browseId.isNullOrBlank()) {
                put("browseId", browseId)
            }
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            }
        }
        val root = postInnerTubeJson(
            endpoint = BROWSE_ENDPOINT,
            payload = payload,
            allowAuth = true,
            requireAuth = requireAuth
        ) ?: return VideoFeedPage(emptyList(), null)
        return parseVideoFeedPageFromJson(root)
    }

    private fun buildAndroidSearchContextJson(): JSONObject {
        val country = Locale.getDefault().country.takeIf { it.length == 2 } ?: "IN"
        val clientJson = JSONObject().apply {
            put("clientName", "ANDROID")
            put("clientVersion", "19.45.38")
            put("androidSdkVersion", 34)
            put("hl", "en")
            put("gl", country)
            put("utcOffsetMinutes", 0)
        }
        val userJson = JSONObject().apply {
            put("lockedSafetyMode", false)
            put("enableSafetyMode", false)
        }
        return JSONObject().apply {
            put("client", clientJson)
            put("user", userJson)
        }
    }

    private fun postAndroidInnerTubeSearch(
        query: String?,
        continuationToken: String? = null,
        params: String? = null,
        allowAuth: Boolean = true
    ): JSONObject? {
        val payload = JSONObject().apply {
            put("context", buildAndroidSearchContextJson())
            if (!query.isNullOrBlank()) {
                put("query", query)
            }
            if (!params.isNullOrBlank() && continuationToken.isNullOrBlank()) {
                put("params", params)
            }
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            }
        }
        val authHeaders = if (allowAuth) YouTubeAuthManager.buildAuthHeaders() else emptyMap()
        val requestBuilder = Request.Builder()
            .url(SEARCH_ENDPOINT)
            .header("User-Agent", "com.google.android.youtube/19.45.38 (Linux; U; Android 14) gzip")
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("X-YouTube-Client-Name", "3")
            .header("X-YouTube-Client-Version", "19.45.38")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
        authHeaders.forEach { (k, v) ->
            requestBuilder.header(k, v)
        }
        return runCatching {
            httpClient.newCall(requestBuilder.build()).execute().use { response ->
                if ((response.code == 401 || response.code == 403) && authHeaders.isNotEmpty() && allowAuth) {
                    return postAndroidInnerTubeSearch(query, continuationToken, params, allowAuth = false)
                }
                if (!response.isSuccessful) return@use null
                val raw = response.body?.string().orEmpty()
                if (raw.isBlank()) null else JSONObject(raw)
            }
        }.getOrNull()
    }

    private fun executeSearchRequest(
        query: String?,
        continuationToken: String?,
        params: String? = null
    ): VideoFeedPage {
        val androidContPrefix = "yt_android_search:"
        if (!continuationToken.isNullOrBlank() && continuationToken.startsWith(androidContPrefix)) {
            val rawToken = continuationToken.removePrefix(androidContPrefix)
            val androidContRoot = postAndroidInnerTubeSearch(query = null, continuationToken = rawToken)
                ?: return VideoFeedPage(emptyList(), null)
            val page = parseVideoFeedPageFromJson(androidContRoot)
            return page.copy(
                continuationToken = page.continuationToken?.takeIf { it.isNotBlank() }?.let { "$androidContPrefix$it" }
            )
        }

        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            if (!query.isNullOrBlank()) {
                put("query", query)
            }
            if (!params.isNullOrBlank() && continuationToken.isNullOrBlank()) {
                put("params", params)
            }
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            }
        }
        val webRoot = postInnerTubeJson(SEARCH_ENDPOINT, payload)
        val webPage = webRoot?.let { parseVideoFeedPageFromJson(it) } ?: VideoFeedPage(emptyList(), null)
        if (webPage.items.size >= 12 || query.isNullOrBlank()) {
            return webPage
        }

        // Merge ANDROID client results whenever WEB search returns empty or sparse results (< 12)
        val androidRoot = postAndroidInnerTubeSearch(query = query, params = params) ?: return webPage
        val androidPage = parseVideoFeedPageFromJson(androidRoot)
        val mergedItems = (webPage.items + androidPage.items).distinctBy { it.videoId }
        val nextToken = androidPage.continuationToken
            ?.takeIf { it.isNotBlank() }
            ?.let { "$androidContPrefix$it" }
            ?: webPage.continuationToken
        return VideoFeedPage(
            items = mergedItems,
            continuationToken = nextToken
        )
    }

    private fun executeNextRequest(videoId: String): List<VideoFeedItem> {
        val payload = JSONObject().apply {
            put("context", buildWebContextJson())
            put("videoId", videoId)
            put("racyCheckOk", true)
            put("contentCheckOk", true)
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
    internal fun postInnerTubeJson(
        endpoint: String,
        payload: JSONObject,
        allowAuth: Boolean = true,
        requireAuth: Boolean = false,
        useFreshCookieHeaders: Boolean = false
    ): JSONObject? {
        val authHeaders = when {
            !allowAuth -> emptyMap()
            useFreshCookieHeaders -> buildAuthenticatedWriteHeaders().ifEmpty { YouTubeAuthManager.buildAuthHeaders() }
            else -> YouTubeAuthManager.buildAuthHeaders().ifEmpty {
                if (YouTubeAuthManager.isSignedIn() || requireAuth) buildAuthenticatedWriteHeaders() else emptyMap()
            }
        }
        if (requireAuth && authHeaders.isEmpty()) {
            throw IllegalStateException("YouTube account session unavailable. Please sign in again.")
        }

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
                if (requireAuth) {
                    if (!useFreshCookieHeaders) {
                        return postInnerTubeJson(
                            endpoint = endpoint,
                            payload = payload,
                            allowAuth = true,
                            requireAuth = true,
                            useFreshCookieHeaders = true
                        )
                    }
                    throw IllegalStateException("Your YouTube session expired. Please sign in again.")
                }
                YouTubeAuthManager.handleExpiredSessionFallbackToGuest()
                return postInnerTubeJson(endpoint, payload, allowAuth = false, requireAuth = false)
            }
            if (!response.isSuccessful) return null
            val raw = response.body?.string().orEmpty()
            if (raw.isBlank()) return null
            val json = runCatching { JSONObject(raw) }.getOrNull() ?: return null
            val isLoggedOutResponse = json.optJSONObject("responseContext")
                ?.optJSONObject("mainAppWebResponseContext")
                ?.optBoolean("loggedOut", false) == true
            if (requireAuth && isLoggedOutResponse) {
                if (!useFreshCookieHeaders) {
                    return postInnerTubeJson(
                        endpoint = endpoint,
                        payload = payload,
                        allowAuth = true,
                        requireAuth = true,
                        useFreshCookieHeaders = true
                    )
                }
                throw IllegalStateException("YouTube returned a logged-out feed. Please tap Retry or sign in again.")
            }
            return json
        }
    }

    /**
     * Walks the InnerTube response tree to extract long-form and live `richItemRenderer`,
     * `videoRenderer`, `compactVideoRenderer`, `gridVideoRenderer`, `playlistVideoRenderer`
     * (for `VLWL` and `VLLL`), and `lockupViewModel` nodes along with the next continuation token,
     * while stripping all Shorts shelves and vertical clips.
     */
    internal fun parseVideoFeedPageFromJson(root: JSONObject): VideoFeedPage {
        val collected = LinkedHashMap<String, VideoFeedItem>()
        var continuationToken: String? = null

        fun isShortsShelf(shelf: JSONObject): Boolean {
            val title = extractText(shelf.optJSONObject("title")).trim()
            if (title.equals("Shorts", ignoreCase = true) || title.contains("Shorts", ignoreCase = true)) {
                return true
            }
            val iconType = shelf.optJSONObject("icon")?.optString("iconType").orEmpty()
            if (iconType.contains("SHORT", ignoreCase = true) || iconType.contains("REEL", ignoreCase = true)) {
                return true
            }
            val endpointUrl = shelf.optJSONObject("endpoint")
                ?.optJSONObject("commandMetadata")
                ?.optJSONObject("webCommandMetadata")
                ?.optString("url")
                .orEmpty()
            if (endpointUrl.contains("/shorts", ignoreCase = true)) {
                return true
            }
            val header = shelf.optJSONObject("header")
            if (header != null) {
                val headerTitle = extractText(
                    header.optJSONObject("sectionHeaderViewModel")?.optJSONObject("headline")
                        ?: header.optJSONObject("shelfHeaderViewModel")?.optJSONObject("title")
                        ?: header.optJSONObject("title")
                ).trim()
                if (headerTitle.equals("Shorts", ignoreCase = true) || headerTitle.contains("Shorts", ignoreCase = true)) {
                    return true
                }
                val headerIcon = header.optJSONObject("icon")?.optString("iconType").orEmpty()
                if (headerIcon.contains("SHORT", ignoreCase = true) || headerIcon.contains("REEL", ignoreCase = true)) {
                    return true
                }
            }
            val badges = shelf.optJSONArray("badges")
            if (badges != null) {
                for (i in 0 until badges.length()) {
                    val br = badges.optJSONObject(i)?.optJSONObject("metadataBadgeRenderer") ?: continue
                    val style = br.optString("style")
                    val label = br.optString("label")
                    if (style.contains("SHORTS", ignoreCase = true) || label.contains("SHORTS", ignoreCase = true)) {
                        return true
                    }
                }
            }
            val contents = shelf.optJSONArray("contents")
            if (contents != null) {
                for (i in 0 until contents.length()) {
                    val entry = contents.optJSONObject(i) ?: continue
                    val inner = entry.optJSONObject("richItemRenderer")?.optJSONObject("content") ?: entry
                    if (inner.has("shortsLockupViewModel") || inner.has("reelItemRenderer")) {
                        return true
                    }
                }
            }
            return false
        }

               fun putItem(item: VideoFeedItem, sectionDateLabel: String) {
            val tagged = if (sectionDateLabel.isNotBlank() && item.historyDateLabel.isBlank()) {
                item.copy(historyDateLabel = sectionDateLabel)
            } else {
                item
            }
            collected.putIfAbsent(tagged.videoId, tagged)
        }

        fun walk(node: Any?, depth: Int, sectionDateLabel: String = "") {
            if (node == null || depth > 28 || collected.size >= 80) return
            when (node) {
                is JSONObject -> {
                    // 0. richItemRenderer wrapper (Home, Subscriptions, etc.)
                    node.optJSONObject("richItemRenderer")?.optJSONObject("content")?.let { content ->
                        if (!content.has("reelItemRenderer") && !content.has("shortsLockupViewModel")) {
                            walk(content, depth + 1, sectionDateLabel)
                        }
                    }

                    // 1. Standard & Playlist video renderers (Shorts dropped inside parser)
                    node.optJSONObject("videoRenderer")?.let { vr ->
                        parseStandardVideoRenderer(vr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("compactVideoRenderer")?.let { cvr ->
                        parseStandardVideoRenderer(cvr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("gridVideoRenderer")?.let { gvr ->
                        parseStandardVideoRenderer(gvr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("playlistVideoRenderer")?.let { pvr ->
                        parseStandardVideoRenderer(pvr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("playlistPanelVideoRenderer")?.let { ppvr ->
                        parseStandardVideoRenderer(ppvr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("movieRenderer")?.let { mr ->
                        parseStandardVideoRenderer(mr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("videoWithContextRenderer")?.let { vwcr ->
                        parseStandardVideoRenderer(vwcr)?.let { putItem(it, sectionDateLabel) }
                    }
                    node.optJSONObject("videoWithContextData")?.let { vwcd ->
                        val vid = extractValidVideoIdFromCandidate(
                            vwcd.optJSONObject("onTap")
                                ?.optJSONObject("innertubeCommand")
                                ?.optJSONObject("watchEndpoint")
                                ?.optString("videoId")
                        )
                        val vData = vwcd.optJSONObject("videoData")
                        val meta = vData?.optJSONObject("metadata")
                        val title = meta?.optString("title").orEmpty().trim()
                        if (vid.length in 10..12 && title.isNotBlank()) {
                            val byline = meta?.optString("byline").orEmpty()
                            val parts = byline.split("•", "·").map { it.trim() }.filter { it.isNotBlank() }
                            val channelName = parts.firstOrNull().orEmpty().ifBlank { "YouTube" }
                            val views = parts.firstOrNull { it.contains("view", ignoreCase = true) }.orEmpty()
                            val published = parts.firstOrNull { it.contains("ago", ignoreCase = true) }.orEmpty()
                            val thumbObj = vData?.optJSONObject("thumbnail")
                            val dur = extractCleanDurationToken(thumbObj?.optString("timestampText"))
                            val thumbSources = thumbObj?.optJSONObject("image")?.optJSONArray("sources")
                            val thumbUrl = if (thumbSources != null && thumbSources.length() > 0) {
                                normalizeImageUrl(thumbSources.optJSONObject(thumbSources.length() - 1)?.optString("url").orEmpty())
                            } else {
                                "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                            }
                            val avatarSources = vData?.optJSONObject("avatar")
                                ?.optJSONObject("avatarImage")
                                ?.optJSONArray("sources")
                            val avatarUrl = if (avatarSources != null && avatarSources.length() > 0) {
                                normalizeImageUrl(avatarSources.optJSONObject(0)?.optString("url").orEmpty())
                            } else {
                                ""
                            }
                            putItem(
                                VideoFeedItem(
                                    videoId = vid,
                                    title = title,
                                    channelName = channelName,
                                    channelAvatarUrl = avatarUrl,
                                    thumbnailUrl = thumbUrl.ifBlank { "https://i.ytimg.com/vi/$vid/hqdefault.jpg" },
                                    durationText = dur,
                                    viewCountText = normalizeViewCount(views),
                                    publishedTimeText = published,
                                    historyDateLabel = sectionDateLabel
                                ),
                                sectionDateLabel
                            )
                        }
                    }

                    // 2. Modern YouTube lockupViewModel (Shorts dropped inside parser)
                    node.optJSONObject("lockupViewModel")?.let { lvm ->
                        parseLockupViewModel(lvm)?.let { putItem(it, sectionDateLabel) }
                    }

                    // 3. Continuation token extraction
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
                            key == "playlistPanelVideoRenderer" ||
                            key == "reelShelfRenderer" ||
                            key == "reelItemRenderer" ||
                            key == "shortsLockupViewModel" ||
                            key == "lockupViewModel"
                        ) {
                            continue
                        }
                        val child = node.opt(key)
                        if ((key == "richShelfRenderer" || key == "shelfRenderer" || key == "gridShelfViewModel") &&
                            child is JSONObject &&
                            isShortsShelf(child)
                        ) {
                            continue
                        }
                        val nextSectionLabel = if (key == "itemSectionRenderer" && child is JSONObject) {
                            val headerObj = child.optJSONObject("header")
                            extractText(headerObj?.optJSONObject("itemSectionHeaderRenderer")?.optJSONObject("title"))
                                .ifBlank { extractText(headerObj?.optJSONObject("sectionHeaderViewModel")?.optJSONObject("headline")) }
                                .ifBlank { extractText(headerObj?.optJSONObject("shelfHeaderViewModel")?.optJSONObject("title")) }
                                .trim()
                                .ifBlank { sectionDateLabel }
                        } else {
                            sectionDateLabel
                        }
                        walk(child, depth + 1, nextSectionLabel)
                    }
                }

                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        walk(node.opt(i), depth + 1, sectionDateLabel)
                    }
                }
            }
        }

        walk(root, 0, "")
 return VideoFeedPage(
            items = collected.values.toList(),
            continuationToken = continuationToken
        )
    }

    private fun extractValidVideoIdFromCandidate(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.length in 10..12 && trimmed.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
            return trimmed
        }
        val watchMatch = Regex("""[?&]v=([A-Za-z0-9_-]{11})""").find(trimmed)
        if (watchMatch != null) return watchMatch.groupValues[1]
        return ""
    }

    private fun parseStandardVideoRenderer(
        renderer: JSONObject
    ): VideoFeedItem? {
        val navEndpoint = renderer.optJSONObject("navigationEndpoint")
        if (navEndpoint?.optJSONObject("reelWatchEndpoint") != null) return null

        val navUrl = navEndpoint
            ?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()
        if (navUrl.contains("/shorts/", ignoreCase = true)) return null

        val rawId = renderer.optString("videoId").trim().ifEmpty { navUrl }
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
        val channelId = extractStandardChannelId(renderer)
        val thumbnailUrl = extractBestThumbnailUrl(renderer.optJSONObject("thumbnail"), videoId)

        var isLive = renderer.optBoolean("isLive", false) ||
            renderer.optBoolean("isLiveNow", false) ||
            renderer.optJSONObject("liveBroadcastDetails")?.optBoolean("isLiveNow", false) == true

        var isShortsDetected = false
        val lengthTextObj = renderer.optJSONObject("lengthText")
        val rawLengthText = extractDirectTextOnly(lengthTextObj).trim()
        if (isShortsLabel(rawLengthText)) {
            return null
        }
        if (rawLengthText.equals("LIVE", ignoreCase = true)) {
            isLive = true
        }
        var durationText = extractCleanDurationToken(rawLengthText)

        val overlayDuration = extractDurationFromThumbnailOverlays(
            overlays = renderer.optJSONArray("thumbnailOverlays"),
            onShortsDetected = { isShortsDetected = true },
            onLiveDetected = { isLive = true }
        )
        if (isShortsDetected) return null
        if (durationText.isBlank() && overlayDuration.isNotBlank()) {
            durationText = overlayDuration
        }

        if (durationText.isBlank()) {
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
                ?: renderer.optLong("lengthSeconds", 0L).takeIf { it > 0L }
            if (lengthSec != null && lengthSec > 0L) {
                durationText = formatDurationSeconds(lengthSec)
            }
        }
        if (durationText.isBlank() && !isLive) {
            val lengthAccLabel = lengthTextObj
                ?.optJSONObject("accessibility")
                ?.optJSONObject("accessibilityData")
                ?.optString("label")
            durationText = extractDurationFromAccessibilityLabel(lengthAccLabel)
        }

        val badges = renderer.optJSONArray("badges")
        if (badges != null) {
            for (i in 0 until badges.length()) {
                val br = badges.optJSONObject(i)?.optJSONObject("metadataBadgeRenderer") ?: continue
                val style = br.optString("style")
                val label = br.optString("label")
                if (style.contains("SHORTS", ignoreCase = true) || isShortsLabel(label)) {
                    return null
                }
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

        if (isLive) {
            durationText = ""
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
            isLive = isLive,
            channelId = channelId
        )
    }

    private fun extractStandardChannelId(renderer: JSONObject): String {
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("ownerText"))
            .takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("longBylineText"))
            .takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("shortBylineText"))
            .takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromEndpoint(
            renderer.optJSONObject("channelThumbnailSupportedRenderers")
                ?.optJSONObject("channelThumbnailWithLinkRenderer")
                ?.optJSONObject("navigationEndpoint")
        ).takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromEndpoint(
            renderer.optJSONObject("owner")?.optJSONObject("navigationEndpoint")
        ).takeIf { it.isNotEmpty() }?.let { return it }
        return ""
    }

    private fun parseLockupViewModel(lockup: JSONObject): VideoFeedItem? {
        val tapCommand = lockup.optJSONObject("rendererContext")
            ?.optJSONObject("commandContext")
            ?.optJSONObject("onTap")
            ?.optJSONObject("innertubeCommand")
        if (tapCommand?.optJSONObject("reelWatchEndpoint") != null) return null

        val navUrl = tapCommand?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()
        if (navUrl.contains("/shorts/", ignoreCase = true)) return null

        val contentType = lockup.optString("contentType", "")
        if (contentType.contains("SHORT", ignoreCase = true) ||
            contentType.contains("REEL", ignoreCase = true)
        ) {
            return null
        }

        val rawContentId = lockup.optString("contentId").trim()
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

        val avatarImageContainer = metadataRows?.optJSONObject("image")
        val decoratedAvatarVm = avatarImageContainer?.optJSONObject("decoratedAvatarViewModel")
        val avatarUrl = extractAvatarFromViewModelContainer(avatarImageContainer)
        val channelId = extractArtistBrowseIdFromEndpoint(
            decoratedAvatarVm
                ?.optJSONObject("rendererContext")
                ?.optJSONObject("commandContext")
                ?.optJSONObject("onTap")
                ?.optJSONObject("innertubeCommand")
        )

        var isShortsDetected = false
        val contentImage = lockup.optJSONObject("contentImage")
        val primaryThumbVm = contentImage?.optJSONObject("thumbnailViewModel")
            ?: contentImage?.optJSONObject("collectionThumbnailViewModel")
                ?.optJSONObject("primaryThumbnail")
                ?.optJSONObject("thumbnailViewModel")

        var durationText = extractDurationFromThumbnailOverlays(
            overlays = primaryThumbVm?.optJSONArray("overlays"),
            onShortsDetected = { isShortsDetected = true },
            onLiveDetected = { isLive = true }
        )
        if (isShortsDetected) return null

        if (durationText.isBlank()) {
            val legacyOverlayDur = extractDurationFromThumbnailOverlays(
                overlays = lockup.optJSONArray("thumbnailOverlays"),
                onShortsDetected = { isShortsDetected = true },
                onLiveDetected = { isLive = true }
            )
            if (isShortsDetected) return null
            if (legacyOverlayDur.isNotBlank()) {
                durationText = legacyOverlayDur
            }
        }
        if (durationText.isBlank()) {
            val rawLength = extractDirectTextOnly(lockup.optJSONObject("lengthText")).trim()
            if (isShortsLabel(rawLength)) return null
            if (rawLength.equals("LIVE", ignoreCase = true)) isLive = true
            durationText = extractCleanDurationToken(rawLength)
        }
        if (durationText.isBlank()) {
            val lengthSec = lockup.optString("lengthSeconds").toLongOrNull()
                ?: lockup.optLong("lengthSeconds", 0L).takeIf { it > 0L }
            if (lengthSec != null && lengthSec > 0L) {
                durationText = formatDurationSeconds(lengthSec)
            }
        }
        if (isLive) {
            durationText = ""
        }

        val thumbSources = primaryThumbVm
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
            viewCountText = viewCountText,
            publishedTimeText = publishedTimeText,
            isLive = isLive,
            channelId = channelId
        )
    }

    private fun isShortsLabel(raw: String?): Boolean {
        val trimmed = raw?.trim().orEmpty()
        return trimmed.equals("SHORTS", ignoreCase = true) || trimmed.equals("SHORT", ignoreCase = true)
    }

    private fun extractDirectTextOnly(obj: JSONObject?): String {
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
        return ""
    }

    private fun extractCleanDurationToken(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        if (trimmed.equals("LIVE", ignoreCase = true) ||
            trimmed.equals("SHORTS", ignoreCase = true) ||
            trimmed.equals("SHORT", ignoreCase = true) ||
            trimmed.equals("VIDEO", ignoreCase = true) ||
            trimmed.equals("UPCOMING", ignoreCase = true) ||
            trimmed.equals("PREMIERE", ignoreCase = true)
        ) {
            return ""
        }
        if (DURATION_TOKEN_REGEX.matches(trimmed)) return trimmed
        // Support compound strings like "Artist • 3:42" by checking trailing separated segments
        val parts = trimmed.split('•', '·', '|', '\n')
        for (i in parts.indices.reversed()) {
            val part = parts[i].trim()
            if (DURATION_TOKEN_REGEX.matches(part)) return part
        }
        return ""
    }

    private fun formatDurationSeconds(totalSeconds: Long): String {
        if (totalSeconds <= 0L) return ""
        val hours = totalSeconds / 3600L
        val mins = (totalSeconds % 3600L) / 60L
        val secs = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%d:%02d", mins, secs)
        }
    }

    private fun extractDurationFromAccessibilityLabel(label: String?): String {
        val trimmed = label?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        val direct = extractCleanDurationToken(trimmed)
        if (direct.isNotBlank()) return direct
        val hours = Regex("""(\d+)\s+hours?""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val minutes = Regex("""(\d+)\s+minutes?""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val seconds = Regex("""(\d+)\s+seconds?""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val total = hours * 3600L + minutes * 60L + seconds
        return if (total > 0L) formatDurationSeconds(total) else ""
    }

    private fun extractDurationFromThumbnailOverlays(
        overlays: JSONArray?,
        onShortsDetected: () -> Unit,
        onLiveDetected: () -> Unit
    ): String {
        if (overlays == null) return ""
        var foundDuration = ""
        var accessibilityFallback = ""

        fun inspectThumbnailBadges(badges: JSONArray?) {
            if (badges == null) return
            for (b in 0 until badges.length()) {
                val badgeVm = badges.optJSONObject(b)?.optJSONObject("thumbnailBadgeViewModel") ?: continue
                val badgeStyle = badgeVm.optString("badgeStyle").trim()
                val rawText = badgeVm.optString("text").trim()
                    .ifBlank { extractDirectTextOnly(badgeVm.optJSONObject("text")).trim() }
                if (badgeStyle.contains("SHORTS", ignoreCase = true) || isShortsLabel(rawText)) {
                    onShortsDetected()
                    return
                }
                if (badgeStyle.contains("LIVE", ignoreCase = true) || rawText.equals("LIVE", ignoreCase = true)) {
                    onLiveDetected()
                    continue
                }
                if (foundDuration.isBlank()) {
                    val clean = extractCleanDurationToken(rawText)
                    if (clean.isNotBlank()) {
                        foundDuration = clean
                    } else if (accessibilityFallback.isBlank()) {
                        val acc = extractDurationFromAccessibilityLabel(badgeVm.optString("accessibilityText"))
                        if (acc.isNotBlank()) accessibilityFallback = acc
                    }
                }
            }
        }

        for (i in 0 until overlays.length()) {
            val entry = overlays.optJSONObject(i) ?: continue
            entry.optJSONObject("thumbnailOverlayTimeStatusRenderer")?.let { timeOverlay ->
                val style = timeOverlay.optString("style").trim()
                val textObj = timeOverlay.optJSONObject("text")
                val rawText = extractDirectTextOnly(textObj).trim()
                if (style.contains("SHORTS", ignoreCase = true) || isShortsLabel(rawText)) {
                    onShortsDetected()
                    return ""
                }
                if (style.equals("LIVE", ignoreCase = true) || rawText.equals("LIVE", ignoreCase = true)) {
                    onLiveDetected()
                } else if (foundDuration.isBlank()) {
                    val clean = extractCleanDurationToken(rawText)
                    if (clean.isNotBlank()) {
                        foundDuration = clean
                    } else if (accessibilityFallback.isBlank()) {
                        val accLabel = textObj?.optJSONObject("accessibility")
                            ?.optJSONObject("accessibilityData")
                            ?.optString("label")
                        val acc = extractDurationFromAccessibilityLabel(accLabel)
                        if (acc.isNotBlank()) accessibilityFallback = acc
                    }
                }
            }
            inspectThumbnailBadges(
                entry.optJSONObject("thumbnailOverlayBadgeViewModel")?.optJSONArray("thumbnailBadges")
            )
            inspectThumbnailBadges(
                entry.optJSONObject("thumbnailBottomOverlayViewModel")?.optJSONArray("badges")
            )
        }
        return foundDuration.ifBlank { accessibilityFallback }
    }

    internal fun extractText(obj: JSONObject?): String {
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
        val supportedRenderer = renderer.optJSONObject("channelThumbnailSupportedRenderers")
        val supported = supportedRenderer
            ?.optJSONObject("channelThumbnailWithLinkRenderer")
            ?.optJSONObject("thumbnail")
            ?.optJSONArray("thumbnails")
        if (supported != null && supported.length() > 0) {
            val raw = supported.optJSONObject(0)?.optString("url").orEmpty()
            if (raw.isNotBlank()) return normalizeImageUrl(raw)
        }

        extractAvatarFromViewModelContainer(renderer.optJSONObject("avatar"))
            .takeIf { it.isNotBlank() }?.let { return it }

        extractAvatarFromViewModelContainer(supportedRenderer)
            .takeIf { it.isNotBlank() }?.let { return it }

        extractCompactAvatarUrlFromArray(
            renderer.optJSONObject("channelThumbnail")?.optJSONArray("thumbnails")
        ).takeIf { it.isNotBlank() }?.let { return it }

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

    internal fun normalizeImageUrl(raw: String): String {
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

    /**
     * Pure-Kotlin Song-Only Music Feed Parser (`WEB_REMIX` primary + YouTube Music hub / song search fallback).
     *
     * - Primary source (signed-in personalization first): `https://music.youtube.com/youtubei/v1/browse`
     *   with InnerTube `WEB_REMIX` context (`FEmusic_home` + rotating `FEmusic_explore` / `FEmusic_new_releases` /
     *   `FEmusic_charts`), attaching merged session cookies & `SAPISIDHASH` when signed in.
     * - Local History & Liked seeding: rotates across recent songs from [MusicTasteStore], current session
     *   history, [LocalPlaylistStore], and cached/fetched signed-in History (`FEhistory`) & Liked (`VLLL`)
     *   tracks, pulling YouTube Music Mix (`RDAMVM<videoId>`) / standard Mix (`RD<videoId>`) recommendations.
     * - Rotating discovery & deduplication: mixes in rotated discovery queries across varied genres/moods,
     *   shuffles candidate pools, filters out duplicates and tracks shown in the immediately previous refresh,
     *   and emits seamless continuation tokens so scrolling down loads fresh music indefinitely.
     */
    suspend fun fetchMusicSongs(
        continuation: String? = null,
        moodParams: String? = null,
        forceRefresh: Boolean = false,
        sessionSeedVideoIds: List<String> = emptyList()
    ): Result<MusicSongsPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val trimmedCont = continuation?.trim().orEmpty()
            val trimmedMood = moodParams?.trim().orEmpty()

            if (trimmedCont.isNotEmpty()) {
                return@runSuspendCatching fetchMusicSongsContinuationPage(
                    trimmedCont = trimmedCont,
                    sessionSeedVideoIds = sessionSeedVideoIds
                )
            }

            val rotationStep = musicRotationCounter.incrementAndGet()
            val previousRefreshIds = synchronized(musicHistoryLock) {
                shownInCurrentMusicSessionIds.clear()
                HashSet(lastShownMusicFeedIds)
            }
            val isSignedIn = YouTubeAuthManager.isSignedIn()
            val candidateSeeds = collectCandidateMusicSeedIds(
                sessionSeedVideoIds = sessionSeedVideoIds,
                allowNetworkSeedBootstrap = isSignedIn
            )
            val pickedSeeds = if (trimmedMood.isBlank()) {
                MusicTasteStore.pickRotatedSeeds(extraSeedIds = candidateSeeds, count = 2)
            } else {
                emptyList()
            }

            val secondaryBrowseId = MUSIC_EXPLORE_ROTATION_BROWSE_IDS[
                Math.floorMod(rotationStep - 1, MUSIC_EXPLORE_ROTATION_BROWSE_IDS.size)
            ]
            val discoveryQueryCount = when {
                trimmedMood.isNotBlank() -> 0
                pickedSeeds.isEmpty() -> 2
                else -> 1
            }
            val discoveryQueries = pickRotatedDiscoveryQueries(
                rotationStep = rotationStep,
                count = discoveryQueryCount
            )

            var moodChips: List<MusicMoodChip> = emptyList()
            var primaryContinuation: String? = null
            var fallbackError: Throwable? = null

            val primarySongs = mutableListOf<VideoItem>()
            val seededSongs = mutableListOf<VideoItem>()
            val discoverySongs = mutableListOf<VideoItem>()

            coroutineScope {
                val primaryDeferred = async {
                    runSuspendCatching {
                        executeMusicWebRemixBrowseRequest(
                            browseId = MUSIC_HOME_BROWSE_ID,
                            moodParams = trimmedMood.takeIf { it.isNotBlank() },
                            continuationToken = null
                        )
                    }
                }
                val secondaryDeferred = if (trimmedMood.isBlank()) {
                    async {
                        runSuspendCatching {
                            executeMusicWebRemixBrowseRequest(
                                browseId = secondaryBrowseId,
                                moodParams = null,
                                continuationToken = null
                            )
                        }
                    }
                } else {
                    null
                }
                val seedMixDeferreds = pickedSeeds.map { seedId ->
                    async {
                        runSuspendCatching {
                            fetchMusicSeedMix(seedId)
                        }.getOrDefault(emptyList())
                    }
                }
                val discoveryDeferreds = discoveryQueries.map { query ->
                    async {
                        runSuspendCatching {
                            executeSearchRequest(query = query, continuationToken = null)
                                .items
                                .map(::normalizeFallbackMusicTrack)
                        }.getOrDefault(emptyList())
                    }
                }

                primaryDeferred.await()
                    .onSuccess { page ->
                        primarySongs.addAll(page.items)
                        moodChips = page.moodChips
                        primaryContinuation = page.continuationToken
                    }
                    .onFailure { err ->
                        fallbackError = err
                    }

                secondaryDeferred?.await()?.onSuccess { secPage ->
                    discoverySongs.addAll(secPage.items)
                }

                seedMixDeferreds.awaitAll().forEach { mixItems ->
                    seededSongs.addAll(mixItems)
                }

                discoveryDeferreds.awaitAll().forEach { queryItems ->
                    discoverySongs.addAll(queryItems)
                }
            }

            // If a specific mood or sparse network yielded very few tracks, fall back cleanly
            val preliminaryCount = (primarySongs.size + seededSongs.size + discoverySongs.size)
            if (preliminaryCount < MIN_MUSIC_PRIMARY_TRACKS) {
                runSuspendCatching {
                    executeBrowseRequest(
                        browseId = MUSIC_HUB_FALLBACK_BROWSE_ID,
                        continuationToken = null
                    )
                }.onSuccess { hubPage ->
                    discoverySongs.addAll(hubPage.items.map(::normalizeFallbackMusicTrack))
                    if (primaryContinuation.isNullOrBlank() && !hubPage.continuationToken.isNullOrBlank()) {
                        primaryContinuation = "$MUSIC_CONT_PREFIX_BROWSE${hubPage.continuationToken}"
                    }
                }.onFailure { err ->
                    fallbackError = err
                }
            }

            if (primarySongs.isEmpty() && seededSongs.isEmpty() && discoverySongs.isEmpty()) {
                val emergencyQuery = pickRotatedDiscoveryQueries(rotationStep + 7, 1).first()
                runSuspendCatching {
                    executeSearchRequest(query = emergencyQuery, continuationToken = null)
                }.onSuccess { searchPage ->
                    discoverySongs.addAll(searchPage.items.map(::normalizeFallbackMusicTrack))
                    if (primaryContinuation.isNullOrBlank() && !searchPage.continuationToken.isNullOrBlank()) {
                        primaryContinuation = "$MUSIC_CONT_PREFIX_SEARCH${searchPage.continuationToken}"
                    }
                }.onFailure { err ->
                    fallbackError = err
                }
            }

            if (primarySongs.isEmpty() && seededSongs.isEmpty() && discoverySongs.isEmpty()) {
                fallbackError?.let { throw it }
            }

            withContext(Dispatchers.Default) {
                val filteredPrimary = primarySongs
                    .asSequence()
                    .filter { isStrictMusicSongItem(it) }
                    .distinctBy { it.videoId }
                    .toList()
                val filteredSeeded = seededSongs
                    .asSequence()
                    .filter { isStrictMusicSongItem(it) }
                    .distinctBy { it.videoId }
                    .toList()
                val filteredDiscovery = discoverySongs
                    .asSequence()
                    .filter { isStrictMusicSongItem(it) }
                    .distinctBy { it.videoId }
                    .toList()

                // Combine personalized (signed-in home + History/Liked Mixes) with rotated discovery
                val personalizedPool = LinkedHashMap<String, VideoItem>()
                val shouldShufflePrimary = forceRefresh || rotationStep > 1 || !isSignedIn
                val primaryOrdered = if (shouldShufflePrimary) filteredPrimary.shuffled() else filteredPrimary
                val seededOrdered = filteredSeeded.shuffled()

                // Interleave signed-in home & History/Liked Mix tracks so both shine near the top
                val maxPers = maxOf(primaryOrdered.size, seededOrdered.size)
                for (i in 0 until maxPers) {
                    if (i < primaryOrdered.size) {
                        val item = primaryOrdered[i]
                        personalizedPool.putIfAbsent(item.videoId, item)
                    }
                    if (i < seededOrdered.size) {
                        val item = seededOrdered[i]
                        personalizedPool.putIfAbsent(item.videoId, item)
                    }
                }

                val discoveryPool = filteredDiscovery
                    .filter { it.videoId !in personalizedPool }
                    .shuffled()

                val mergedInterleaved = interleaveMusicPools(
                    primary = personalizedPool.values.toList(),
                    secondary = discoveryPool
                )

                // Prioritize tracks not shown in the immediately previous refresh
                val unseenTracks = if (previousRefreshIds.isNotEmpty()) {
                    mergedInterleaved.filter { it.videoId !in previousRefreshIds }
                } else {
                    mergedInterleaved
                }
                val finalSongs = if (unseenTracks.size >= 12 || previousRefreshIds.isEmpty()) {
                    unseenTracks
                } else {
                    val unseenIds = unseenTracks.mapTo(HashSet()) { it.videoId }
                    val recycledTail = mergedInterleaved
                        .filter { it.videoId !in unseenIds }
                        .shuffled()
                    unseenTracks + recycledTail
                }

                synchronized(musicHistoryLock) {
                    lastShownMusicFeedIds.clear()
                    finalSongs.forEach { song ->
                        lastShownMusicFeedIds.add(song.videoId)
                        shownInCurrentMusicSessionIds.add(song.videoId)
                    }
                }

                val uniqueMoodChips = moodChips
                    .asSequence()
                    .filter { it.label.isNotBlank() && it.params.isNotBlank() }
                    .distinctBy { it.params }
                    .toList()

                val resolvedContinuation = primaryContinuation
                    ?.takeIf { it.isNotBlank() }
                    ?: "$MUSIC_CONT_PREFIX_ROTATE$rotationStep"

                MusicSongsPage(
                    items = finalSongs,
                    moodChips = uniqueMoodChips,
                    continuationToken = resolvedContinuation
                )
            }
        }
    }

    /**
     * Rotated, deduplicated fetcher for fallback Music mood chips (`Trending`, `Chill`, `Workout`, `Focus`)
     * when YouTube Music `WEB_REMIX` dynamic mood chips are unavailable.
     */
    suspend fun fetchFallbackMoodMusicSongs(
        moodKey: String,
        continuation: String? = null,
        forceRefresh: Boolean = false
    ): Result<VideoFeedPage> = withContext(Dispatchers.IO) {
        runSuspendCatching {
            val normalizedKey = resolveFallbackMoodPoolKey(moodKey)
            val queryPool = MUSIC_FALLBACK_MOOD_QUERY_POOLS[normalizedKey]
                ?: listOf(moodKey.trim().ifBlank { MUSIC_DISCOVERY_QUERIES.first() })
            val trimmedCont = continuation?.trim().orEmpty()

            val rawItems = mutableListOf<VideoItem>()
            var nextContinuation: String? = null

            if (trimmedCont.startsWith(MUSIC_CONT_PREFIX_FALLBACK_MOOD)) {
                val step = trimmedCont.removePrefix(MUSIC_CONT_PREFIX_FALLBACK_MOOD)
                    .substringAfter(':')
                    .toIntOrNull()
                    ?: musicRotationCounter.incrementAndGet()
                val query = queryPool[Math.floorMod(step, queryPool.size)]
                val searchPage = executeSearchRequest(query = query, continuationToken = null)
                rawItems.addAll(searchPage.items.map(::normalizeFallbackMusicTrack))
                nextContinuation = if (step < MAX_MUSIC_ROTATE_PAGES) {
                    "$MUSIC_CONT_PREFIX_FALLBACK_MOOD$normalizedKey:${step + 1}"
                } else {
                    null
                }
            } else if (trimmedCont.isNotEmpty()) {
                val searchPage = executeSearchRequest(query = null, continuationToken = trimmedCont)
                rawItems.addAll(searchPage.items.map(::normalizeFallbackMusicTrack))
                nextContinuation = searchPage.continuationToken?.takeIf { it.isNotBlank() }
                    ?: "$MUSIC_CONT_PREFIX_FALLBACK_MOOD$normalizedKey:${musicRotationCounter.incrementAndGet()}"
            } else {
                val rotationStep = musicRotationCounter.incrementAndGet()
                val previousRefreshIds = synchronized(musicHistoryLock) {
                    shownInCurrentMusicSessionIds.clear()
                    HashSet(lastShownMusicFeedIds)
                }
                val firstQuery = queryPool[Math.floorMod(rotationStep - 1, queryPool.size)]
                val secondQuery = queryPool[Math.floorMod(rotationStep, queryPool.size)]

                coroutineScope {
                    val firstDeferred = async {
                        runSuspendCatching {
                            executeSearchRequest(query = firstQuery, continuationToken = null)
                        }.getOrNull()
                    }
                    val secondDeferred = if (secondQuery != firstQuery) {
                        async {
                            runSuspendCatching {
                                executeSearchRequest(query = secondQuery, continuationToken = null)
                            }.getOrNull()
                        }
                    } else {
                        null
                    }
                    val firstPage = firstDeferred.await()
                    val secondPage = secondDeferred?.await()
                    firstPage?.items?.let { rawItems.addAll(it.map(::normalizeFallbackMusicTrack)) }
                    secondPage?.items?.let { rawItems.addAll(it.map(::normalizeFallbackMusicTrack)) }
                    nextContinuation = firstPage?.continuationToken?.takeIf { it.isNotBlank() }
                        ?: "$MUSIC_CONT_PREFIX_FALLBACK_MOOD$normalizedKey:${rotationStep + 1}"
                }

                return@runSuspendCatching withContext(Dispatchers.Default) {
                    val strictSongs = rawItems
                        .asSequence()
                        .filter { isStrictMusicSongItem(it) }
                        .distinctBy { it.videoId }
                        .toList()
                        .let { if (forceRefresh || rotationStep > 1) it.shuffled() else it }

                    val unseen = if (previousRefreshIds.isNotEmpty()) {
                        strictSongs.filter { it.videoId !in previousRefreshIds }
                    } else {
                        strictSongs
                    }
                    val finalSongs = if (unseen.size >= 10 || previousRefreshIds.isEmpty()) {
                        unseen
                    } else {
                        val unseenIds = unseen.mapTo(HashSet()) { it.videoId }
                        unseen + strictSongs.filter { it.videoId !in unseenIds }.shuffled()
                    }

                    synchronized(musicHistoryLock) {
                        lastShownMusicFeedIds.clear()
                        finalSongs.forEach {
                            lastShownMusicFeedIds.add(it.videoId)
                            shownInCurrentMusicSessionIds.add(it.videoId)
                        }
                    }

                    VideoFeedPage(items = finalSongs, continuationToken = nextContinuation)
                }
            }

            withContext(Dispatchers.Default) {
                val alreadyShown = synchronized(musicHistoryLock) {
                    HashSet(shownInCurrentMusicSessionIds)
                }
                val filtered = rawItems
                    .asSequence()
                    .filter { isStrictMusicSongItem(it) && it.videoId !in alreadyShown }
                    .distinctBy { it.videoId }
                    .toList()
                    .shuffled()
                synchronized(musicHistoryLock) {
                    filtered.forEach { shownInCurrentMusicSessionIds.add(it.videoId) }
                }
                VideoFeedPage(items = filtered, continuationToken = nextContinuation)
            }
        }
    }

    private suspend fun fetchMusicSongsContinuationPage(
        trimmedCont: String,
        sessionSeedVideoIds: List<String>
    ): MusicSongsPage {
        val rawItems = mutableListOf<VideoItem>()
        var moodChips: List<MusicMoodChip> = emptyList()
        var nextContinuation: String? = null

        when {
            trimmedCont.startsWith(MUSIC_CONT_PREFIX_ROTATE) -> {
                val step = trimmedCont.removePrefix(MUSIC_CONT_PREFIX_ROTATE)
                    .toIntOrNull()
                    ?: musicRotationCounter.incrementAndGet()
                val nextStep = step + 1
                val candidateSeeds = collectCandidateMusicSeedIds(
                    sessionSeedVideoIds = sessionSeedVideoIds,
                    allowNetworkSeedBootstrap = false
                )
                val seedForPage = MusicTasteStore.pickRotatedSeeds(
                    extraSeedIds = candidateSeeds,
                    count = 1
                ).firstOrNull()
                val queryForPage = pickRotatedDiscoveryQueries(rotationStep = nextStep, count = 1).first()
                val extraBrowseId = if (nextStep % 3 == 0) {
                    MUSIC_EXPLORE_ROTATION_BROWSE_IDS[
                        Math.floorMod(nextStep / 3, MUSIC_EXPLORE_ROTATION_BROWSE_IDS.size)
                    ]
                } else {
                    null
                }

                coroutineScope {
                    val seedDeferred = seedForPage?.let { seedId ->
                        async {
                            runSuspendCatching { fetchMusicSeedMix(seedId) }.getOrDefault(emptyList())
                        }
                    }
                    val searchDeferred = async {
                        runSuspendCatching {
                            executeSearchRequest(query = queryForPage, continuationToken = null)
                                .items
                                .map(::normalizeFallbackMusicTrack)
                        }.getOrDefault(emptyList())
                    }
                    val browseDeferred = extraBrowseId?.let { browseId ->
                        async {
                            runSuspendCatching {
                                executeMusicWebRemixBrowseRequest(
                                    browseId = browseId,
                                    moodParams = null,
                                    continuationToken = null
                                ).items
                            }.getOrDefault(emptyList())
                        }
                    }

                    seedDeferred?.await()?.let { rawItems.addAll(it) }
                    rawItems.addAll(searchDeferred.await())
                    browseDeferred?.await()?.let { rawItems.addAll(it) }
                }
                nextContinuation = if (nextStep < MAX_MUSIC_ROTATE_PAGES) {
                    "$MUSIC_CONT_PREFIX_ROTATE$nextStep"
                } else {
                    null
                }
            }

            trimmedCont.startsWith(MUSIC_CONT_PREFIX_BROWSE) -> {
                val rawToken = trimmedCont.removePrefix(MUSIC_CONT_PREFIX_BROWSE)
                val browsePage = executeBrowseRequest(browseId = null, continuationToken = rawToken)
                rawItems.addAll(browsePage.items.map(::normalizeFallbackMusicTrack))
                nextContinuation = browsePage.continuationToken
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "$MUSIC_CONT_PREFIX_BROWSE$it" }
            }

            trimmedCont.startsWith(MUSIC_CONT_PREFIX_SEARCH) -> {
                val rawToken = trimmedCont.removePrefix(MUSIC_CONT_PREFIX_SEARCH)
                val searchPage = executeSearchRequest(query = null, continuationToken = rawToken)
                rawItems.addAll(searchPage.items.map(::normalizeFallbackMusicTrack))
                nextContinuation = searchPage.continuationToken
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "$MUSIC_CONT_PREFIX_SEARCH$it" }
            }

            else -> {
                val primaryContPage = executeMusicWebRemixBrowseRequest(
                    browseId = MUSIC_HOME_BROWSE_ID,
                    moodParams = null,
                    continuationToken = trimmedCont
                )
                rawItems.addAll(primaryContPage.items)
                moodChips = primaryContPage.moodChips
                nextContinuation = primaryContPage.continuationToken
            }
        }

        val alreadyShown = synchronized(musicHistoryLock) {
            HashSet(shownInCurrentMusicSessionIds)
        }
        var filteredSongs = withContext(Dispatchers.Default) {
            rawItems
                .asSequence()
                .filter { isStrictMusicSongItem(it) && it.videoId !in alreadyShown }
                .distinctBy { it.videoId }
                .toList()
        }

        // If native continuation ran dry or returned only duplicates, seamlessly bridge into rotated discovery/mix
        if (filteredSongs.size < 4 && !trimmedCont.startsWith(MUSIC_CONT_PREFIX_ROTATE)) {
            val bridgeStep = musicRotationCounter.incrementAndGet()
            val candidateSeeds = collectCandidateMusicSeedIds(
                sessionSeedVideoIds = sessionSeedVideoIds,
                allowNetworkSeedBootstrap = false
            )
            val bridgeSeed = MusicTasteStore.pickRotatedSeeds(extraSeedIds = candidateSeeds, count = 1).firstOrNull()
            val bridgeQuery = pickRotatedDiscoveryQueries(rotationStep = bridgeStep + 3, count = 1).first()
            val extraRaw = mutableListOf<VideoItem>()
            coroutineScope {
                val mixDef = bridgeSeed?.let { id ->
                    async { runSuspendCatching { fetchMusicSeedMix(id) }.getOrDefault(emptyList()) }
                }
                val queryDef = async {
                    runSuspendCatching {
                        executeSearchRequest(query = bridgeQuery, continuationToken = null)
                            .items
                            .map(::normalizeFallbackMusicTrack)
                    }.getOrDefault(emptyList())
                }
                mixDef?.await()?.let { extraRaw.addAll(it) }
                extraRaw.addAll(queryDef.await())
            }
            val extraFiltered = withContext(Dispatchers.Default) {
                val existing = filteredSongs.mapTo(HashSet()) { it.videoId }
                extraRaw
                    .asSequence()
                    .filter { isStrictMusicSongItem(it) && it.videoId !in alreadyShown && it.videoId !in existing }
                    .distinctBy { it.videoId }
                    .toList()
                    .shuffled()
            }
            filteredSongs = filteredSongs + extraFiltered
            if (nextContinuation.isNullOrBlank()) {
                nextContinuation = "$MUSIC_CONT_PREFIX_ROTATE$bridgeStep"
            }
        } else if (trimmedCont.startsWith(MUSIC_CONT_PREFIX_ROTATE)) {
            filteredSongs = filteredSongs.shuffled()
        }

        if (nextContinuation.isNullOrBlank() && filteredSongs.isNotEmpty()) {
            nextContinuation = "$MUSIC_CONT_PREFIX_ROTATE${musicRotationCounter.incrementAndGet()}"
        }

        synchronized(musicHistoryLock) {
            filteredSongs.forEach { shownInCurrentMusicSessionIds.add(it.videoId) }
        }

        val uniqueMoodChips = moodChips
            .asSequence()
            .filter { it.label.isNotBlank() && it.params.isNotBlank() }
            .distinctBy { it.params }
            .toList()

        return MusicSongsPage(
            items = filteredSongs,
            moodChips = uniqueMoodChips,
            continuationToken = nextContinuation
        )
    }

    private suspend fun collectCandidateMusicSeedIds(
        sessionSeedVideoIds: List<String>,
        allowNetworkSeedBootstrap: Boolean
    ): List<String> {
        val pool = LinkedHashSet<String>()

        // 1. Local persisted Music taste (played songs + locally liked songs)
        MusicTasteStore.getAllLocalSeedIds().forEach { id ->
            if (STRICT_VIDEO_ID_REGEX.matches(id)) pool.add(id)
        }

        // 2. Current in-memory playback session history
        sessionSeedVideoIds.forEach { raw ->
            val clean = raw.trim()
            if (STRICT_VIDEO_ID_REGEX.matches(clean)) pool.add(clean)
        }

        // 3. User's Local Playlists (explicitly marked music tracks first, then song-like items)
        val localPlaylists = LocalPlaylistStore.playlists.value
        for (playlist in localPlaylists) {
            playlist.musicVideoIds.forEach { id ->
                if (STRICT_VIDEO_ID_REGEX.matches(id)) pool.add(id)
            }
            playlist.items.forEach { item ->
                if (STRICT_VIDEO_ID_REGEX.matches(item.videoId) && isStrictMusicSongItem(item)) {
                    pool.add(item.videoId)
                }
            }
        }

        // 4. Cached signed-in YouTube Liked (VLLL) and History (FEhistory) music tracks
        val likedCacheKey = "signed|${VideoFeedCategory.LIKED.name}|"
        val historyCacheKey = "signed|${VideoFeedCategory.HISTORY.name}|"
        listOf(likedCacheKey, historyCacheKey).forEach { key ->
            feedCache[key]?.page?.items.orEmpty().forEach { item ->
                if (STRICT_VIDEO_ID_REGEX.matches(item.videoId) && isStrictMusicSongItem(item)) {
                    pool.add(item.videoId)
                }
            }
        }

        // 5. If signed in and we still have very few seeds, lightly bootstrap from VLLL / FEhistory
        if (allowNetworkSeedBootstrap && pool.size < 4 && YouTubeAuthManager.isSignedIn()) {
            coroutineScope {
                val likedDeferred = async {
                    runSuspendCatching {
                        executeBrowseRequest(browseId = VideoFeedCategory.LIKED.browseId, continuationToken = null)
                    }.getOrNull()
                }
                val historyDeferred = async {
                    runSuspendCatching {
                        executeBrowseRequest(browseId = VideoFeedCategory.HISTORY.browseId, continuationToken = null)
                    }.getOrNull()
                }
                val likedPage = likedDeferred.await()
                val historyPage = historyDeferred.await()
                if (likedPage != null && likedPage.items.isNotEmpty()) {
                    feedCache.putIfAbsent(likedCacheKey, CachedPage(likedPage))
                    likedPage.items.forEach { item ->
                        if (STRICT_VIDEO_ID_REGEX.matches(item.videoId) && isStrictMusicSongItem(item)) {
                            pool.add(item.videoId)
                        }
                    }
                }
                if (historyPage != null && historyPage.items.isNotEmpty()) {
                    feedCache.putIfAbsent(historyCacheKey, CachedPage(historyPage))
                    historyPage.items.forEach { item ->
                        if (STRICT_VIDEO_ID_REGEX.matches(item.videoId) && isStrictMusicSongItem(item)) {
                            pool.add(item.videoId)
                        }
                    }
                }
            }
        }

        return pool.toList()
    }

    private suspend fun fetchMusicSeedMix(seedVideoId: String): List<VideoItem> {
        val cleanId = seedVideoId.trim()
        if (!STRICT_VIDEO_ID_REGEX.matches(cleanId)) return emptyList()

        val collected = mutableListOf<VideoItem>()

        // 1. Primary: YouTube Music WEB_REMIX song radio Mix (RDAMVM<videoId>)
        val webRemixPayload = JSONObject().apply {
            put("context", buildWebRemixContextJson())
            put("videoId", cleanId)
            put("playlistId", "RDAMVM$cleanId")
            put("isAudioOnly", true)
            put("enablePersistentPlaylistPanel", true)
        }
        val webRemixRoot = postMusicInnerTubeJson(
            payload = webRemixPayload,
            endpoint = MUSIC_NEXT_ENDPOINT
        )
        if (webRemixRoot != null) {
            collected.addAll(
                parseMusicUpNextFromWebRemixJson(
                    root = webRemixRoot,
                    excludeVideoId = cleanId
                )
            )
        }

        // 2. Fallback: Standard YouTube Mix (RD<videoId>) via /youtubei/v1/next
        if (collected.size < MIN_MUSIC_UP_NEXT_TRACKS) {
            val standardMixPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("videoId", cleanId)
                put("playlistId", "RD$cleanId")
            }
            val mixRoot = runSuspendCatching {
                postInnerTubeJson(NEXT_ENDPOINT, standardMixPayload)
            }.getOrNull()
            if (mixRoot != null) {
                collected.addAll(
                    parseMusicUpNextFromWebRemixJson(
                        root = mixRoot,
                        excludeVideoId = cleanId
                    )
                )
                collected.addAll(
                    parseVideoFeedPageFromJson(mixRoot).items
                        .map(::normalizeFallbackMusicTrack)
                )
            }
        }

        // 3. Secondary fallback: Standard related/Up-Next endpoint filtered to songs
        if (collected.size < MIN_MUSIC_UP_NEXT_TRACKS) {
            val related = runSuspendCatching {
                executeNextRequest(cleanId)
            }.getOrDefault(emptyList())
            collected.addAll(related.map(::normalizeFallbackMusicTrack))
        }

        return withContext(Dispatchers.Default) {
            collected
                .asSequence()
                .filter { it.videoId != cleanId && isStrictMusicSongItem(it) }
                .distinctBy { it.videoId }
                .toList()
        }
    }

    private fun pickRotatedDiscoveryQueries(rotationStep: Int, count: Int): List<String> {
        if (count <= 0 || MUSIC_DISCOVERY_QUERIES.isEmpty()) return emptyList()
        val size = MUSIC_DISCOVERY_QUERIES.size
        // Stride by a coprime step (7) against size 20 so consecutive refreshes span completely different genres
        val startIndex = Math.floorMod((rotationStep - 1) * 7, size)
        val picked = ArrayList<String>(count)
        for (i in 0 until count.coerceAtMost(size)) {
            val idx = Math.floorMod(startIndex + i * 3, size)
            picked.add(MUSIC_DISCOVERY_QUERIES[idx])
        }
        return picked
    }

    private fun resolveFallbackMoodPoolKey(moodKey: String): String {
        val lower = moodKey.lowercase(Locale.US)
        return when {
            lower.contains("trend") -> "trending"
            lower.contains("chill") || lower.contains("lofi") || lower.contains("acoustic") -> "chill"
            lower.contains("workout") || lower.contains("gym") -> "workout"
            lower.contains("focus") || lower.contains("ambient") || lower.contains("study") -> "focus"
            else -> lower.trim()
        }
    }

    private fun interleaveMusicPools(
        primary: List<VideoItem>,
        secondary: List<VideoItem>
    ): List<VideoItem> {
        if (primary.isEmpty()) return secondary
        if (secondary.isEmpty()) return primary
        val merged = ArrayList<VideoItem>(primary.size + secondary.size)
        val seen = HashSet<String>(primary.size + secondary.size)
        var pIdx = 0
        var sIdx = 0
        while (pIdx < primary.size || sIdx < secondary.size) {
            repeat(2) {
                while (pIdx < primary.size) {
                    val item = primary[pIdx++]
                    if (seen.add(item.videoId)) {
                        merged.add(item)
                        break
                    }
                }
            }
            while (sIdx < secondary.size) {
                val item = secondary[sIdx++]
                if (seen.add(item.videoId)) {
                    merged.add(item)
                    break
                }
            }
        }
        return merged
    }

    private fun buildWebRemixContextJson(): JSONObject {
        val country = Locale.getDefault().country.takeIf { it.length == 2 } ?: "IN"
        val clientJson = JSONObject().apply {
            put("clientName", WEB_REMIX_CLIENT_NAME)
            put("clientVersion", WEB_REMIX_CLIENT_VERSION)
            put("hl", "en")
            put("gl", country)
            put("utcOffsetMinutes", 0)
        }
        val userJson = JSONObject().apply {
            put("lockedSafetyMode", false)
            put("enableSafetyMode", false)
        }
        return JSONObject().apply {
            put("client", clientJson)
            put("user", userJson)
        }
    }

    private fun buildMusicAuthHeaders(): Map<String, String> {
        val cookieManager = runCatching { CookieManager.getInstance() }.getOrNull() ?: return emptyMap()

        // Merge cookies from www.youtube.com, m.youtube.com, and music.youtube.com so a partial
        // music.youtube.com cookie jar (e.g. only VISITOR_INFO1_LIVE) never hides SAPISID/SID auth cookies.
        val cookieMap = LinkedHashMap<String, String>()
        listOf(YOUTUBE_ORIGIN, MUSIC_MOBILE_ORIGIN, MUSIC_ORIGIN).forEach { origin ->
            val raw = runCatching { cookieManager.getCookie(origin).orEmpty() }.getOrDefault("")
            if (raw.isNotBlank()) {
                raw.split(';').forEach { pair ->
                    val eqIdx = pair.indexOf('=')
                    if (eqIdx > 0) {
                        val k = pair.substring(0, eqIdx).trim()
                        val v = pair.substring(eqIdx + 1).trim()
                        if (k.isNotEmpty() && v.isNotEmpty()) {
                            cookieMap[k] = v
                        }
                    }
                }
            }
        }

        val sapisid = cookieMap["SAPISID"]
            ?: cookieMap["__Secure-3PAPISID"]
            ?: cookieMap["__Secure-1PAPISID"]

        if (!YouTubeAuthManager.isSignedIn() && sapisid == null) return emptyMap()
        if (cookieMap.isEmpty()) return emptyMap()

        val mergedCookieHeader = cookieMap.entries.joinToString("; ") { "${it.key}=${it.value}" }
        if (sapisid == null) return mapOf("Cookie" to mergedCookieHeader)

        val epochSeconds = System.currentTimeMillis() / 1000L
        val digestInput = "$epochSeconds $sapisid $MUSIC_ORIGIN"
        val sha1Hex = runCatching {
            val md = MessageDigest.getInstance("SHA-1")
            val bytes = md.digest(digestInput.toByteArray(Charsets.UTF_8))
            buildString(bytes.size * 2) {
                for (b in bytes) {
                    append(String.format(Locale.US, "%02x", b.toInt() and 0xFF))
                }
            }
        }.getOrDefault("")
        if (sha1Hex.isBlank()) return mapOf("Cookie" to mergedCookieHeader)

        return mapOf(
            "Cookie" to mergedCookieHeader,
            "Authorization" to "SAPISIDHASH ${epochSeconds}_$sha1Hex",
            "Origin" to MUSIC_ORIGIN,
            "X-Origin" to MUSIC_ORIGIN,
            "X-Goog-AuthUser" to "0"
        )
    }

    private fun postMusicInnerTubeJson(
        payload: JSONObject,
        allowAuth: Boolean = true,
        endpoint: String = MUSIC_BROWSE_ENDPOINT
    ): JSONObject? {
        val authHeaders = if (allowAuth) buildMusicAuthHeaders() else emptyMap()
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("User-Agent", WEB_USER_AGENT)
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("X-YouTube-Client-Name", WEB_REMIX_CLIENT_ID)
            .header("X-YouTube-Client-Version", WEB_REMIX_CLIENT_VERSION)
            .header("Origin", MUSIC_ORIGIN)
            .header("Referer", "$MUSIC_ORIGIN/")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))

        authHeaders.forEach { (k, v) ->
            requestBuilder.header(k, v)
        }

        return runSuspendCatching {
            httpClient.newCall(requestBuilder.build()).execute().use { response ->
                if ((response.code == 401 || response.code == 403) && authHeaders.isNotEmpty() && allowAuth) {
                    return postMusicInnerTubeJson(payload, allowAuth = false, endpoint = endpoint)
                }
                if (!response.isSuccessful) return null
                val raw = response.body?.string().orEmpty()
                if (raw.isBlank()) return null
                JSONObject(raw)
            }
        }.getOrNull()
    }

    /**
     * Pure-Kotlin song-only "Up Next" radio queue fetcher for the Music section.
     *
     * - Primary source: YouTube Music InnerTube `next` (`WEB_REMIX`) with `playlistId = "RDAMVM<videoId>"`
     *   and `videoId = <videoId>`, passing existing session cookies if signed in.
     * - Parses `playlistPanelVideoRenderer` items, excludes the currently playing track, and enforces
     *   [isStrictMusicSongItem] (no Shorts, no live streams, duration 45s–10:00, no podcasts/trailers/vlogs/etc.).
     * - Fallback: if fewer than 4 songs are returned, filters standard [fetchRelatedVideos] through
     *   [isStrictMusicSongItem] and, if still below 4, appends tracks from [fetchMusicSongs].
     * - Deduplicates by `videoId` on [Dispatchers.Default] and returns immutable [VideoItem] objects.
     */
    suspend fun fetchMusicUpNext(videoId: String): List<VideoItem> = withContext(Dispatchers.IO) {
        val cleanId = videoId.trim()
        if (!STRICT_VIDEO_ID_REGEX.matches(cleanId)) return@withContext emptyList()

        musicUpNextCache[cleanId]?.let { cached ->
            if (cached.isNotEmpty()) return@withContext cached
        }

        val combined = mutableListOf<VideoItem>()

        // 1. Primary source: YouTube Music WEB_REMIX /youtubei/v1/next song radio ("RDAMVM<videoId>")
        val payload = JSONObject().apply {
            put("context", buildWebRemixContextJson())
            put("videoId", cleanId)
            put("playlistId", "RDAMVM$cleanId")
            put("isAudioOnly", true)
            put("enablePersistentPlaylistPanel", true)
        }
        val musicNextRoot = postMusicInnerTubeJson(
            payload = payload,
            endpoint = MUSIC_NEXT_ENDPOINT
        )
        if (musicNextRoot != null) {
            combined.addAll(
                parseMusicUpNextFromWebRemixJson(
                    root = musicNextRoot,
                    excludeVideoId = cleanId
                )
            )
        }

        var filtered = withContext(Dispatchers.Default) {
            combined
                .asSequence()
                .filter { it.videoId != cleanId && isStrictMusicSongItem(it) }
                .distinctBy { it.videoId }
                .toList()
        }

        // 2. Fallback A: Filter standard Up Next related videos through the strict song-only filter
        if (filtered.size < MIN_MUSIC_UP_NEXT_TRACKS) {
            val standardRelated = runSuspendCatching {
                fetchRelatedVideos(videoId = cleanId)
            }.getOrDefault(emptyList())
            if (standardRelated.isNotEmpty()) {
                val fallbackRelatedSongs = withContext(Dispatchers.Default) {
                    standardRelated
                        .asSequence()
                        .map(::normalizeFallbackMusicTrack)
                        .filter { it.videoId != cleanId && isStrictMusicSongItem(it) }
                        .toList()
                }
                if (fallbackRelatedSongs.isNotEmpty()) {
                    filtered = withContext(Dispatchers.Default) {
                        (filtered + fallbackRelatedSongs)
                            .distinctBy { it.videoId }
                    }
                }
            }
        }

        // 3. Fallback B: Append songs from the Music home feed so Music Up Next is never empty
        if (filtered.size < MIN_MUSIC_UP_NEXT_TRACKS) {
            val musicFeedSongs = runSuspendCatching {
                fetchMusicSongs().getOrNull()?.items.orEmpty()
            }.getOrDefault(emptyList())
            if (musicFeedSongs.isNotEmpty()) {
                filtered = withContext(Dispatchers.Default) {
                    (filtered + musicFeedSongs.filter { it.videoId != cleanId && isStrictMusicSongItem(it) })
                        .distinctBy { it.videoId }
                }
            }
        }

        if (filtered.isNotEmpty()) {
            musicUpNextCache[cleanId] = filtered
        }
        filtered
    }

    internal fun parseMusicUpNextFromWebRemixJson(
        root: JSONObject,
        excludeVideoId: String
    ): List<VideoItem> {
        val collected = LinkedHashMap<String, VideoItem>()

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 32 || collected.size >= 40) return
            when (node) {
                is JSONObject -> {
                    // Handle wrapper renderers by preferring primaryRenderer (skip duplicate counterpart)
                    val wrapper = node.optJSONObject("playlistPanelVideoWrapperRenderer")
                    if (wrapper != null) {
                        wrapper.optJSONObject("primaryRenderer")
                            ?.optJSONObject("playlistPanelVideoRenderer")
                            ?.let { renderer ->
                                parsePlaylistPanelVideoRenderer(renderer, excludeVideoId)?.let { song ->
                                    collected.putIfAbsent(song.videoId, song)
                                }
                            }
                        return
                    }

                    node.optJSONObject("playlistPanelVideoRenderer")?.let { renderer ->
                        parsePlaylistPanelVideoRenderer(renderer, excludeVideoId)?.let { song ->
                            collected.putIfAbsent(song.videoId, song)
                        }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key == "playlistPanelVideoRenderer" ||
                            key == "playlistPanelVideoWrapperRenderer" ||
                            key == "counterpart"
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
        return collected.values.toList()
    }

    private fun parsePlaylistPanelVideoRenderer(
        renderer: JSONObject,
        excludeVideoId: String
    ): VideoItem? {
        if (renderer.optBoolean("unplayable", false) || renderer.optJSONObject("unplayableText") != null) {
            return null
        }
        if (containsShortOrReelEndpoint(renderer)) return null

        val directVideoId = extractDirectStrictVideoId(renderer.optString("videoId"))
            .ifEmpty {
                extractDirectStrictVideoId(
                    renderer.optJSONObject("navigationEndpoint")
                        ?.optJSONObject("watchEndpoint")
                        ?.optString("videoId")
                )
            }
        if (directVideoId.isEmpty() || directVideoId == excludeVideoId) return null

        val title = extractText(renderer.optJSONObject("title")).trim()
        if (title.isBlank()) return null

        var isShortsDetected = false
        val lengthTextObj = renderer.optJSONObject("lengthText")
        val rawLengthText = extractDirectTextOnly(lengthTextObj).trim()
        if (isShortsLabel(rawLengthText)) return null
        var isLive = rawLengthText.equals("LIVE", ignoreCase = true) ||
            hasLiveBadge(renderer.optJSONArray("badges"))
        var durationText = extractCleanDurationToken(rawLengthText)

        if (durationText.isBlank()) {
            val overlayDur = extractDurationFromThumbnailOverlays(
                overlays = renderer.optJSONArray("thumbnailOverlays"),
                onShortsDetected = { isShortsDetected = true },
                onLiveDetected = { isLive = true }
            )
            if (isShortsDetected) return null
            if (overlayDur.isNotBlank()) durationText = overlayDur
        }
        if (durationText.isBlank()) {
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
                ?: renderer.optLong("lengthSeconds", 0L).takeIf { it > 0L }
            if (lengthSec != null && lengthSec > 0L) {
                durationText = formatDurationSeconds(lengthSec)
            }
        }
        if (durationText.isBlank() && !isLive) {
            val lengthAccLabel = lengthTextObj
                ?.optJSONObject("accessibility")
                ?.optJSONObject("accessibilityData")
                ?.optString("label")
            durationText = extractDurationFromAccessibilityLabel(lengthAccLabel)
        }

        val artistName = extractMusicPanelArtistName(
            bylineObj = renderer.optJSONObject("shortBylineText")
                ?: renderer.optJSONObject("longBylineText"),
            onLiveDetected = { isLive = true }
        )
        val channelId = extractMusicChannelId(renderer)
        val directAvatarUrl = extractMusicChannelAvatarUrl(renderer)
        if (directAvatarUrl.isNotBlank()) {
            cacheChannelAvatar(channelId, artistName, directAvatarUrl)
        }
        val resolvedAvatarUrl = directAvatarUrl.ifBlank {
            getCachedChannelAvatarUrl(channelId, artistName)
        }

        if (isLive) {
            durationText = ""
        }

        return VideoItem(
            videoId = directVideoId,
            title = title,
            channelName = artistName.ifBlank { "YouTube Music" },
            channelAvatarUrl = resolvedAvatarUrl,
            thumbnailUrl = "https://i.ytimg.com/vi/$directVideoId/hqdefault.jpg",
            durationText = durationText,
            viewCountText = "",
            publishedTimeText = "",
            isLive = isLive,
            channelId = channelId
        )
    }

    private fun extractMusicPanelArtistName(
        bylineObj: JSONObject?,
        onLiveDetected: () -> Unit
    ): String {
        if (bylineObj == null) return ""
        val runs = bylineObj.optJSONArray("runs")
        if (runs != null && runs.length() > 0) {
            val builder = StringBuilder()
            for (i in 0 until runs.length()) {
                val rawToken = runs.optJSONObject(i)?.optString("text").orEmpty()
                val token = rawToken.trim()
                if (token.isBlank()) continue
                if (token == "•" || token == "·") {
                    if (builder.isNotEmpty()) break else continue
                }
                if (token.equals("LIVE", ignoreCase = true) ||
                    token.contains("watching", ignoreCase = true)
                ) {
                    onLiveDetected()
                    continue
                }
                if (DURATION_TOKEN_REGEX.matches(token) ||
                    token.contains("play", ignoreCase = true) ||
                    token.contains("view", ignoreCase = true) ||
                    token.lowercase(Locale.US) in GENERIC_MUSIC_TYPE_LABELS
                ) {
                    continue
                }
                builder.append(rawToken)
            }
            val cleaned = builder.toString().trim().trimEnd(',', '&', '-', '•', '·').trim()
            if (cleaned.isNotBlank()) return cleaned
        }
        val plain = extractText(bylineObj).trim()
        val beforeDot = plain.substringBefore("•").substringBefore("·").trim()
        return if (beforeDot.lowercase(Locale.US) in GENERIC_MUSIC_TYPE_LABELS) "" else beforeDot
    }

    private fun executeMusicWebRemixBrowseRequest(
        browseId: String = MUSIC_HOME_BROWSE_ID,
        moodParams: String?,
        continuationToken: String?
    ): MusicSongsPage {
        val payload = JSONObject().apply {
            put("context", buildWebRemixContextJson())
            if (!continuationToken.isNullOrBlank()) {
                put("continuation", continuationToken)
            } else {
                put("browseId", browseId)
                if (!moodParams.isNullOrBlank()) {
                    put("params", moodParams)
                }
            }
        }
        val root = postMusicInnerTubeJson(payload) ?: return MusicSongsPage(emptyList())
        return parseMusicSongsPageFromWebRemixJson(root)
    }

    internal fun parseMusicSongsPageFromWebRemixJson(root: JSONObject): MusicSongsPage {
        val collected = LinkedHashMap<String, VideoItem>()
        val moodChips = mutableListOf<MusicMoodChip>()
        val seenMoodParams = HashSet<String>()
        var continuationToken: String? = null

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 30) return
            when (node) {
                is JSONObject -> {
                    // 1. Mood filter chips (chipCloudChipRenderer)
                    node.optJSONObject("chipCloudChipRenderer")?.let { chip ->
                        val label = extractText(chip.optJSONObject("text")).trim()
                        val browseEndpoint = chip.optJSONObject("navigationEndpoint")
                            ?.optJSONObject("browseEndpoint")
                        val params = browseEndpoint?.optString("params")?.trim().orEmpty()
                        val isSelected = chip.optBoolean("isSelected", false)
                        if (label.isNotBlank() && params.isNotBlank() && seenMoodParams.add(params)) {
                            moodChips.add(
                                MusicMoodChip(
                                    label = label,
                                    params = params,
                                    isSelected = isSelected
                                )
                            )
                        }
                    }

                    // 2. Playable list songs (musicResponsiveListItemRenderer) or artist/channel rows
                    node.optJSONObject("musicResponsiveListItemRenderer")?.let { itemJson ->
                        harvestMusicArtistOrChannelAvatar(itemJson)
                        if (collected.size < 90) {
                            parseMusicResponsiveListItem(itemJson)?.let { song ->
                                collected.putIfAbsent(song.videoId, song)
                            }
                        }
                    }

                    // 3. Playable two-row song cards (musicTwoRowItemRenderer) or artist/channel rows
                    node.optJSONObject("musicTwoRowItemRenderer")?.let { cardJson ->
                        harvestMusicArtistOrChannelAvatar(cardJson)
                        if (collected.size < 90) {
                            parseMusicTwoRowItem(cardJson)?.let { song ->
                                collected.putIfAbsent(song.videoId, song)
                            }
                        }
                    }

                    // 4. Continuation token extraction
                    if (continuationToken == null) {
                        node.optJSONObject("nextContinuationData")
                            ?.optString("continuation")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { continuationToken = it }

                        node.optJSONObject("continuationItemRenderer")
                            ?.optJSONObject("continuationEndpoint")
                            ?.optJSONObject("continuationCommand")
                            ?.optString("token")
                            ?.takeIf { it.isNotBlank() }
                            ?.let { continuationToken = it }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key == "musicResponsiveListItemRenderer" ||
                            key == "musicTwoRowItemRenderer" ||
                            key == "chipCloudChipRenderer" ||
                            key == "reelShelfRenderer" ||
                            key == "reelItemRenderer" ||
                            key == "shortsLockupViewModel"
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
        val enrichedItems = collected.values.map { song ->
            if (song.channelAvatarUrl.isNotBlank()) {
                song
            } else {
                val cached = getCachedChannelAvatarUrl(song.channelId, song.channelName)
                if (cached.isNotBlank()) song.copy(channelAvatarUrl = cached) else song
            }
        }
        return MusicSongsPage(
            items = enrichedItems,
            moodChips = moodChips,
            continuationToken = continuationToken
        )
    }

    private fun extractDirectStrictVideoId(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        return if (STRICT_VIDEO_ID_REGEX.matches(trimmed)) trimmed else ""
    }

    private fun parseMusicResponsiveListItem(renderer: JSONObject): VideoItem? {
        if (containsShortOrReelEndpoint(renderer)) return null

        val directVideoId = extractDirectStrictVideoId(
            renderer.optJSONObject("playlistItemData")?.optString("videoId")
        ).ifEmpty {
            extractDirectStrictVideoId(
                renderer.optJSONObject("overlay")
                    ?.optJSONObject("musicItemThumbnailOverlayRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("musicPlayButtonRenderer")
                    ?.optJSONObject("playNavigationEndpoint")
                    ?.optJSONObject("watchEndpoint")
                    ?.optString("videoId")
            )
        }.ifEmpty {
            extractDirectStrictVideoId(
                renderer.optJSONObject("navigationEndpoint")
                    ?.optJSONObject("watchEndpoint")
                    ?.optString("videoId")
            )
        }.ifEmpty {
            extractWatchVideoIdFromFlexColumns(renderer.optJSONArray("flexColumns"))
        }
        if (directVideoId.isEmpty()) return null

        val flexColumns = renderer.optJSONArray("flexColumns")
        val title = extractFlexColumnText(flexColumns, 0)
            .ifBlank { extractText(renderer.optJSONObject("title")) }
            .trim()
        if (title.isBlank()) return null

        var artistName = ""
        var durationText = ""
        var viewCountText = ""
        var isLive = false
        var isShortsDetected = false

        // Inspect secondary flex columns (artist, album, plays, duration)
        if (flexColumns != null) {
            for (colIdx in 1 until flexColumns.length()) {
                val textObj = flexColumns.optJSONObject(colIdx)
                    ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                    ?.optJSONObject("text") ?: continue
                val runs = textObj.optJSONArray("runs")
                if (runs != null) {
                    for (r in 0 until runs.length()) {
                        val run = runs.optJSONObject(r) ?: continue
                        val token = run.optString("text").trim()
                        if (token.isBlank() || token == "•" || token == "·" || token == "-") continue
                        if (isShortsLabel(token)) return null
                        val extractedDur = extractCleanDurationToken(token)
                        when {
                            token.equals("LIVE", ignoreCase = true) ||
                                token.contains("watching", ignoreCase = true) -> {
                                isLive = true
                            }
                            extractedDur.isNotBlank() -> {
                                durationText = extractedDur
                            }
                            token.contains("play", ignoreCase = true) ||
                                token.contains("view", ignoreCase = true) -> {
                                if (viewCountText.isBlank()) viewCountText = token
                            }
                            token.lowercase(Locale.US) in GENERIC_MUSIC_TYPE_LABELS -> Unit
                            else -> {
                                val hasBrowseEndpoint = run.optJSONObject("navigationEndpoint")
                                    ?.optJSONObject("browseEndpoint") != null
                                if (artistName.isBlank() || (hasBrowseEndpoint && artistName.isBlank())) {
                                    artistName = token
                                }
                            }
                        }
                    }
                } else {
                    val plain = extractDirectTextOnly(textObj).trim()
                    if (isShortsLabel(plain)) return null
                    val extractedDur = extractCleanDurationToken(plain)
                    if (extractedDur.isNotBlank()) {
                        durationText = extractedDur
                    } else if (artistName.isBlank() && plain.isNotBlank() &&
                        plain.lowercase(Locale.US) !in GENERIC_MUSIC_TYPE_LABELS
                    ) {
                        artistName = plain
                    }
                }
            }
        }

        // Inspect fixedColumns (often holds exact song duration like "3:42")
        val fixedColumns = renderer.optJSONArray("fixedColumns")
        if (fixedColumns != null) {
            for (i in 0 until fixedColumns.length()) {
                val fixedTextObj = fixedColumns.optJSONObject(i)
                    ?.optJSONObject("musicResponsiveListItemFixedColumnRenderer")
                    ?.optJSONObject("text")
                val fixedText = extractDirectTextOnly(fixedTextObj).trim()
                if (isShortsLabel(fixedText)) return null
                if (fixedText.equals("LIVE", ignoreCase = true)) {
                    isLive = true
                } else {
                    val cleanDur = extractCleanDurationToken(fixedText)
                    if (cleanDur.isNotBlank()) {
                        durationText = cleanDur
                    }
                }
            }
        }

        if (durationText.isBlank()) {
            val rawLength = extractDirectTextOnly(renderer.optJSONObject("lengthText")).trim()
            if (isShortsLabel(rawLength)) return null
            if (rawLength.equals("LIVE", ignoreCase = true)) isLive = true
            durationText = extractCleanDurationToken(rawLength)
        }
        if (durationText.isBlank()) {
            val overlayDur = extractDurationFromThumbnailOverlays(
                overlays = renderer.optJSONArray("thumbnailOverlays"),
                onShortsDetected = { isShortsDetected = true },
                onLiveDetected = { isLive = true }
            )
            if (isShortsDetected) return null
            if (overlayDur.isNotBlank()) durationText = overlayDur
        }
        if (durationText.isBlank()) {
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
                ?: renderer.optLong("lengthSeconds", 0L).takeIf { it > 0L }
            if (lengthSec != null && lengthSec > 0L) {
                durationText = formatDurationSeconds(lengthSec)
            }
        }

        if (hasLiveBadge(renderer.optJSONArray("badges"))) {
            isLive = true
        }
        if (isLive) {
            durationText = ""
        }

        val channelId = extractMusicChannelId(renderer)
        val directAvatarUrl = extractMusicChannelAvatarUrl(renderer)
        if (directAvatarUrl.isNotBlank()) {
            cacheChannelAvatar(channelId, artistName, directAvatarUrl)
        }
        val resolvedAvatarUrl = directAvatarUrl.ifBlank {
            getCachedChannelAvatarUrl(channelId, artistName)
        }

        return VideoItem(
            videoId = directVideoId,
            title = title,
            channelName = artistName.ifBlank { "YouTube Music" },
            channelAvatarUrl = resolvedAvatarUrl,
            thumbnailUrl = "https://i.ytimg.com/vi/$directVideoId/hqdefault.jpg",
            durationText = durationText,
            viewCountText = viewCountText,
            publishedTimeText = "",
            isLive = isLive,
            channelId = channelId
        )
    }

    private fun parseMusicTwoRowItem(renderer: JSONObject): VideoItem? {
        if (containsShortOrReelEndpoint(renderer)) return null

        // Only accept playable songs/tracks with a direct 11-char videoId (skip albums/playlists/artists)
        val navWatchEndpoint = renderer.optJSONObject("navigationEndpoint")
            ?.optJSONObject("watchEndpoint")
        val overlayWatchEndpoint = renderer.optJSONObject("thumbnailOverlay")
            ?.optJSONObject("musicItemThumbnailOverlayRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("musicPlayButtonRenderer")
            ?.optJSONObject("playNavigationEndpoint")
            ?.optJSONObject("watchEndpoint")

        val directVideoId = extractDirectStrictVideoId(navWatchEndpoint?.optString("videoId"))
            .ifEmpty { extractDirectStrictVideoId(overlayWatchEndpoint?.optString("videoId")) }
        if (directVideoId.isEmpty()) return null

        val title = extractText(renderer.optJSONObject("title")).trim()
        if (title.isBlank()) return null

        var artistName = ""
        var durationText = ""
        var viewCountText = ""
        var isLive = false
        var isShortsDetected = false

        val subtitleObj = renderer.optJSONObject("subtitle")
        val runs = subtitleObj?.optJSONArray("runs")
        if (runs != null) {
            for (i in 0 until runs.length()) {
                val run = runs.optJSONObject(i) ?: continue
                val token = run.optString("text").trim()
                if (token.isBlank() || token == "•" || token == "·" || token == "-") continue
                if (isShortsLabel(token)) return null
                val extractedDur = extractCleanDurationToken(token)
                when {
                    token.equals("LIVE", ignoreCase = true) ||
                        token.contains("watching", ignoreCase = true) -> {
                        isLive = true
                    }
                    extractedDur.isNotBlank() -> {
                        durationText = extractedDur
                    }
                    token.contains("play", ignoreCase = true) ||
                        token.contains("view", ignoreCase = true) -> {
                        if (viewCountText.isBlank()) viewCountText = token
                    }
                    token.lowercase(Locale.US) in GENERIC_MUSIC_TYPE_LABELS -> Unit
                    else -> {
                        if (artistName.isBlank()) {
                            artistName = token
                        }
                    }
                }
            }
        } else {
            val plainSubtitle = extractDirectTextOnly(subtitleObj).trim()
            if (isShortsLabel(plainSubtitle)) return null
            val extractedDur = extractCleanDurationToken(plainSubtitle)
            if (extractedDur.isNotBlank()) {
                durationText = extractedDur
            }
            if (plainSubtitle.isNotBlank()) {
                val candidateArtist = plainSubtitle.substringBefore("•").substringBefore("·").trim()
                if (candidateArtist.isNotBlank() &&
                    !DURATION_TOKEN_REGEX.matches(candidateArtist) &&
                    candidateArtist.lowercase(Locale.US) !in GENERIC_MUSIC_TYPE_LABELS
                ) {
                    artistName = candidateArtist
                }
            }
        }

        // Also check flexColumns / fixedColumns / lengthText / thumbnailOverlays if present on two-row items
        if (durationText.isBlank()) {
            val fixedColumns = renderer.optJSONArray("fixedColumns")
            if (fixedColumns != null) {
                for (i in 0 until fixedColumns.length()) {
                    val fixedText = extractDirectTextOnly(
                        fixedColumns.optJSONObject(i)
                            ?.optJSONObject("musicResponsiveListItemFixedColumnRenderer")
                            ?.optJSONObject("text")
                    ).trim()
                    val cleanDur = extractCleanDurationToken(fixedText)
                    if (cleanDur.isNotBlank()) durationText = cleanDur
                }
            }
        }
        if (durationText.isBlank()) {
            val flexColumns = renderer.optJSONArray("flexColumns")
            if (flexColumns != null) {
                for (i in 0 until flexColumns.length()) {
                    val textObj = flexColumns.optJSONObject(i)
                        ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                        ?.optJSONObject("text")
                    val cleanDur = extractCleanDurationToken(extractDirectTextOnly(textObj))
                    if (cleanDur.isNotBlank()) durationText = cleanDur
                }
            }
        }
        if (durationText.isBlank()) {
            val rawLength = extractDirectTextOnly(renderer.optJSONObject("lengthText")).trim()
            if (isShortsLabel(rawLength)) return null
            if (rawLength.equals("LIVE", ignoreCase = true)) isLive = true
            durationText = extractCleanDurationToken(rawLength)
        }
        if (durationText.isBlank()) {
            val overlayDur = extractDurationFromThumbnailOverlays(
                overlays = renderer.optJSONArray("thumbnailOverlays"),
                onShortsDetected = { isShortsDetected = true },
                onLiveDetected = { isLive = true }
            )
            if (isShortsDetected) return null
            if (overlayDur.isNotBlank()) durationText = overlayDur
        }
        if (durationText.isBlank()) {
            val lengthSec = renderer.optString("lengthSeconds").toLongOrNull()
                ?: renderer.optLong("lengthSeconds", 0L).takeIf { it > 0L }
            if (lengthSec != null && lengthSec > 0L) {
                durationText = formatDurationSeconds(lengthSec)
            }
        }

        if (hasLiveBadge(renderer.optJSONArray("subtitleBadges"))) {
            isLive = true
        }
        if (isLive) {
            durationText = ""
        }

        val channelId = extractMusicChannelId(renderer)
        val directAvatarUrl = extractMusicChannelAvatarUrl(renderer)
        if (directAvatarUrl.isNotBlank()) {
            cacheChannelAvatar(channelId, artistName, directAvatarUrl)
        }
        val resolvedAvatarUrl = directAvatarUrl.ifBlank {
            getCachedChannelAvatarUrl(channelId, artistName)
        }

        return VideoItem(
            videoId = directVideoId,
            title = title,
            channelName = artistName.ifBlank { "YouTube Music" },
            channelAvatarUrl = resolvedAvatarUrl,
            thumbnailUrl = "https://i.ytimg.com/vi/$directVideoId/hqdefault.jpg",
            durationText = durationText,
            viewCountText = viewCountText,
            publishedTimeText = "",
            isLive = isLive,
            channelId = channelId
        )
    }

    private fun extractWatchVideoIdFromFlexColumns(flexColumns: JSONArray?): String {
        if (flexColumns == null) return ""
        for (i in 0 until flexColumns.length()) {
            val runs = flexColumns.optJSONObject(i)
                ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                ?.optJSONObject("text")
                ?.optJSONArray("runs") ?: continue
            for (r in 0 until runs.length()) {
                val candidate = runs.optJSONObject(r)
                    ?.optJSONObject("navigationEndpoint")
                    ?.optJSONObject("watchEndpoint")
                    ?.optString("videoId")
                val valid = extractDirectStrictVideoId(candidate)
                if (valid.isNotEmpty()) return valid
            }
        }
        return ""
    }

    private fun extractFlexColumnText(flexColumns: JSONArray?, index: Int): String {
        if (flexColumns == null || index >= flexColumns.length()) return ""
        return extractText(
            flexColumns.optJSONObject(index)
                ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                ?.optJSONObject("text")
        )
    }

    private fun containsShortOrReelEndpoint(renderer: JSONObject): Boolean {
        val nav = renderer.optJSONObject("navigationEndpoint")
        if (nav?.optJSONObject("reelWatchEndpoint") != null) return true
        val navUrl = nav?.optJSONObject("commandMetadata")
            ?.optJSONObject("webCommandMetadata")
            ?.optString("url")
            .orEmpty()
        if (navUrl.contains("/shorts", ignoreCase = true)) return true
        return false
    }

    private fun hasLiveBadge(badges: JSONArray?): Boolean {
        if (badges == null) return false
        for (i in 0 until badges.length()) {
            val entry = badges.optJSONObject(i) ?: continue
            val iconType = entry.optJSONObject("musicInlineBadgeRenderer")
                ?.optJSONObject("icon")
                ?.optString("iconType")
                .orEmpty()
            val label = entry.optJSONObject("metadataBadgeRenderer")
                ?.optString("label")
                .orEmpty()
            if (iconType.contains("LIVE", ignoreCase = true) || label.equals("LIVE", ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    private fun normalizeFallbackMusicTrack(item: VideoItem): VideoItem {
        val cleanId = item.videoId.trim()
        val normalizedAvatar = normalizeMusicAvatarUrl(item.channelAvatarUrl)
        if (normalizedAvatar.isNotBlank()) {
            cacheChannelAvatar(item.channelId, item.channelName, normalizedAvatar)
        }
        val resolvedAvatar = normalizedAvatar.ifBlank {
            getCachedChannelAvatarUrl(item.channelId, item.channelName)
        }
        return item.copy(
            videoId = cleanId,
            channelAvatarUrl = resolvedAvatar,
            thumbnailUrl = "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg"
        )
    }

    private fun normalizeChannelAvatarNameKey(channelName: String): String {
        val clean = channelName.trim().lowercase(Locale.US)
        if (clean.isBlank() ||
            clean == "youtube" ||
            clean == "youtube music" ||
            clean == "youtube channel" ||
            clean == "unknown" ||
            clean == "various artists"
        ) {
            return ""
        }
        return "name:$clean"
    }

    private fun normalizeMusicAvatarUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
            else -> trimmed
        }
    }

    private fun extractCompactAvatarUrlFromArray(array: JSONArray?): String {
        if (array == null || array.length() == 0) return ""
        var bestAtLeast68Url = ""
        var bestAtLeast68Width = Int.MAX_VALUE
        var largestBelow68Url = ""
        var largestBelow68Width = -1
        var firstValidUrl = ""

        for (i in 0 until array.length()) {
            val entry = array.optJSONObject(i) ?: continue
            val url = normalizeMusicAvatarUrl(entry.optString("url"))
            if (url.isBlank()) continue
            if (firstValidUrl.isEmpty()) firstValidUrl = url
            val width = entry.optInt("width", 0).takeIf { it > 0 }
                ?: entry.optInt("height", 0).takeIf { it > 0 }
                ?: 0
            if (width >= 68) {
                if (width < bestAtLeast68Width) {
                    bestAtLeast68Width = width
                    bestAtLeast68Url = url
                }
            } else if (width > largestBelow68Width) {
                largestBelow68Width = width
                largestBelow68Url = url
            }
        }

        return when {
            bestAtLeast68Url.isNotEmpty() -> bestAtLeast68Url
            largestBelow68Url.isNotEmpty() -> largestBelow68Url
            else -> firstValidUrl
        }
    }

    private fun extractAvatarFromViewModelContainer(container: JSONObject?): String {
        if (container == null) return ""
        extractCompactAvatarUrlFromArray(
            container.optJSONObject("decoratedAvatarViewModel")
                ?.optJSONObject("avatar")
                ?.optJSONObject("avatarViewModel")
                ?.optJSONObject("image")
                ?.optJSONArray("sources")
        ).takeIf { it.isNotBlank() }?.let { return it }

        val stackedAvatars = container.optJSONObject("avatarStackViewModel")?.optJSONArray("avatars")
        if (stackedAvatars != null) {
            for (i in 0 until stackedAvatars.length()) {
                val entry = stackedAvatars.optJSONObject(i) ?: continue
                extractCompactAvatarUrlFromArray(
                    entry.optJSONObject("avatarViewModel")
                        ?.optJSONObject("image")
                        ?.optJSONArray("sources")
                ).takeIf { it.isNotBlank() }?.let { return it }

                extractCompactAvatarUrlFromArray(
                    entry.optJSONObject("decoratedAvatarViewModel")
                        ?.optJSONObject("avatar")
                        ?.optJSONObject("avatarViewModel")
                        ?.optJSONObject("image")
                        ?.optJSONArray("sources")
                ).takeIf { it.isNotBlank() }?.let { return it }

                extractCompactAvatarUrlFromArray(
                    entry.optJSONObject("avatar")
                        ?.optJSONObject("avatarViewModel")
                        ?.optJSONObject("image")
                        ?.optJSONArray("sources")
                ).takeIf { it.isNotBlank() }?.let { return it }

                extractCompactAvatarUrlFromArray(
                    entry.optJSONObject("image")?.optJSONArray("sources")
                ).takeIf { it.isNotBlank() }?.let { return it }
            }
        }

        extractCompactAvatarUrlFromArray(
            container.optJSONObject("avatarViewModel")
                ?.optJSONObject("image")
                ?.optJSONArray("sources")
        ).takeIf { it.isNotBlank() }?.let { return it }

        extractCompactAvatarUrlFromArray(
            container.optJSONObject("image")
                ?.optJSONArray("sources")
        ).takeIf { it.isNotBlank() }?.let { return it }

        extractCompactAvatarUrlFromArray(container.optJSONArray("sources"))
            .takeIf { it.isNotBlank() }?.let { return it }

        extractCompactAvatarUrlFromArray(container.optJSONArray("thumbnails"))
            .takeIf { it.isNotBlank() }?.let { return it }

        return ""
    }

    private fun isArtistOrChannelPageType(pageType: String?): Boolean {
        val normalized = pageType?.trim().orEmpty()
        return normalized.equals("MUSIC_PAGE_TYPE_ARTIST", ignoreCase = true) ||
            normalized.equals("MUSIC_PAGE_TYPE_USER_CHANNEL", ignoreCase = true) ||
            normalized.equals("MUSIC_PAGE_TYPE_CHANNEL", ignoreCase = true)
    }

    private fun extractArtistBrowseIdFromEndpoint(endpoint: JSONObject?): String {
        val browseEndpoint = endpoint?.optJSONObject("browseEndpoint") ?: return ""
        val browseId = browseEndpoint.optString("browseId").trim()
        if (browseId.isBlank()) return ""
        val pageType = browseEndpoint
            .optJSONObject("browseEndpointContextSupportedConfigs")
            ?.optJSONObject("browseEndpointContextMusicConfig")
            ?.optString("pageType")
            .orEmpty()
        if (isArtistOrChannelPageType(pageType)) {
            return browseId
        }
        if (browseId.startsWith("UC") && browseId.length >= 16) {
            return browseId
        }
        return ""
    }

    private fun isMusicArtistOrChannelRenderer(renderer: JSONObject): Boolean {
        // Never treat playable song/video rows as artist/channel rows
        if (extractDirectStrictVideoId(renderer.optJSONObject("playlistItemData")?.optString("videoId")).isNotEmpty()) {
            return false
        }
        if (extractDirectStrictVideoId(
                renderer.optJSONObject("navigationEndpoint")?.optJSONObject("watchEndpoint")?.optString("videoId")
            ).isNotEmpty()
        ) {
            return false
        }
        val crop = renderer.optString("thumbnailCrop").trim()
        if (crop.equals("MUSIC_THUMBNAIL_CROP_CIRCLE", ignoreCase = true)) {
            return true
        }
        val browseId = extractArtistBrowseIdFromEndpoint(renderer.optJSONObject("navigationEndpoint"))
        return browseId.isNotEmpty()
    }

    private fun extractMusicChannelAvatarUrl(
        renderer: JSONObject,
        isArtistOrChannelRow: Boolean = false
    ): String {
        // 1. channelThumbnailSupportedRenderers.channelThumbnailWithLinkRenderer.thumbnail.thumbnails
        extractCompactAvatarUrlFromArray(
            renderer.optJSONObject("channelThumbnailSupportedRenderers")
                ?.optJSONObject("channelThumbnailWithLinkRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        ).takeIf { it.isNotBlank() }?.let { return it }

        // 2. channelThumbnail.thumbnails
        extractCompactAvatarUrlFromArray(
            renderer.optJSONObject("channelThumbnail")
                ?.optJSONArray("thumbnails")
        ).takeIf { it.isNotBlank() }?.let { return it }

        // 3. avatar.decoratedAvatarViewModel.avatar.avatarViewModel.image.sources (and variants)
        extractAvatarFromViewModelContainer(renderer.optJSONObject("avatar"))
            .takeIf { it.isNotBlank() }?.let { return it }

        // 4. metadata.lockupMetadataViewModel.image...
        extractAvatarFromViewModelContainer(
            renderer.optJSONObject("metadata")
                ?.optJSONObject("lockupMetadataViewModel")
                ?.optJSONObject("image")
        ).takeIf { it.isNotBlank() }?.let { return it }

        // 5. owner.thumbnail.thumbnails / owner.videoOwnerRenderer.thumbnail.thumbnails
        val ownerObj = renderer.optJSONObject("owner")
        if (ownerObj != null) {
            extractCompactAvatarUrlFromArray(
                ownerObj.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }
            extractCompactAvatarUrlFromArray(
                ownerObj.optJSONObject("videoOwnerRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }
        }

        // 6. thumbnailRenderer.musicThumbnailRenderer.thumbnail.thumbnails on artist/channel rows
        if (isArtistOrChannelRow || isMusicArtistOrChannelRenderer(renderer)) {
            extractCompactAvatarUrlFromArray(
                renderer.optJSONObject("thumbnailRenderer")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }
            extractCompactAvatarUrlFromArray(
                renderer.optJSONObject("thumbnail")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }
        }

        return ""
    }

    private fun harvestMusicArtistOrChannelAvatar(renderer: JSONObject) {
        if (!isMusicArtistOrChannelRenderer(renderer)) return
        val browseId = extractArtistBrowseIdFromEndpoint(renderer.optJSONObject("navigationEndpoint"))
        val artistName = extractText(renderer.optJSONObject("title"))
            .ifBlank { extractFlexColumnText(renderer.optJSONArray("flexColumns"), 0) }
            .trim()
        val avatarUrl = extractMusicChannelAvatarUrl(renderer, isArtistOrChannelRow = true)
        if (avatarUrl.isNotBlank()) {
            cacheChannelAvatar(browseId, artistName, avatarUrl)
        }
    }

    private fun extractArtistBrowseIdFromRuns(textObj: JSONObject?): String {
        val runs = textObj?.optJSONArray("runs") ?: return ""
        for (i in 0 until runs.length()) {
            val run = runs.optJSONObject(i) ?: continue
            val browseId = extractArtistBrowseIdFromEndpoint(run.optJSONObject("navigationEndpoint"))
            if (browseId.isNotEmpty()) return browseId
        }
        return ""
    }

    private fun extractMusicChannelId(renderer: JSONObject): String {
        // 1. Secondary flexColumns runs (musicResponsiveListItemRenderer)
        val flexColumns = renderer.optJSONArray("flexColumns")
        if (flexColumns != null) {
            for (i in 1 until flexColumns.length()) {
                val textObj = flexColumns.optJSONObject(i)
                    ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                    ?.optJSONObject("text")
                val id = extractArtistBrowseIdFromRuns(textObj)
                if (id.isNotEmpty()) return id
            }
        }

        // 2. subtitle runs (musicTwoRowItemRenderer)
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("subtitle"))
            .takeIf { it.isNotEmpty() }?.let { return it }

        // 3. ownerText / longBylineText / shortBylineText runs
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("ownerText"))
            .takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("longBylineText"))
            .takeIf { it.isNotEmpty() }?.let { return it }
        extractArtistBrowseIdFromRuns(renderer.optJSONObject("shortBylineText"))
            .takeIf { it.isNotEmpty() }?.let { return it }

        // 4. channelThumbnailWithLinkRenderer navigationEndpoint
        extractArtistBrowseIdFromEndpoint(
            renderer.optJSONObject("channelThumbnailSupportedRenderers")
                ?.optJSONObject("channelThumbnailWithLinkRenderer")
                ?.optJSONObject("navigationEndpoint")
        ).takeIf { it.isNotEmpty() }?.let { return it }

        // 5. Overflow menu "Go to artist" navigationEndpoint (present on most YTMusic song items)
        val menuItems = renderer.optJSONObject("menu")
            ?.optJSONObject("menuRenderer")
            ?.optJSONArray("items")
        if (menuItems != null) {
            for (i in 0 until menuItems.length()) {
                val navItem = menuItems.optJSONObject(i)?.optJSONObject("menuNavigationItemRenderer")
                    ?: continue
                val id = extractArtistBrowseIdFromEndpoint(navItem.optJSONObject("navigationEndpoint"))
                if (id.isNotEmpty()) return id
            }
        }

        // 6. Direct navigationEndpoint if it points to a channel/artist
        return extractArtistBrowseIdFromEndpoint(renderer.optJSONObject("navigationEndpoint"))
    }

    fun getCachedChannelAvatarUrl(channelId: String, channelName: String = ""): String {
        val cleanId = channelId.trim()
        if (cleanId.isNotEmpty()) {
            channelAvatarCache[cleanId]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val nameKey = normalizeChannelAvatarNameKey(channelName)
        if (nameKey.isNotEmpty()) {
            channelAvatarCache[nameKey]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return ""
    }

    private fun cacheChannelAvatar(channelId: String, channelName: String, avatarUrl: String) {
        val normalized = normalizeMusicAvatarUrl(avatarUrl)
        if (normalized.isBlank()) return
        val cleanId = channelId.trim()
        if (cleanId.isNotEmpty()) {
            channelAvatarCache[cleanId] = normalized
            channelAvatarNegativeCache.remove(cleanId)
        }
        val nameKey = normalizeChannelAvatarNameKey(channelName)
        if (nameKey.isNotEmpty()) {
            channelAvatarCache[nameKey] = normalized
            channelAvatarNegativeCache.remove(nameKey)
        }
    }

    @Immutable
    data class ResolvedChannelAvatar(
        val channelId: String,
        val channelName: String,
        val videoId: String,
        val avatarUrl: String
    )

    /**
     * Resolves missing channel/artist avatars lazily on [Dispatchers.IO], deduplicated per `channelId`
     * (or normalized channel name) and backed by the in-memory [channelAvatarCache].
     * Emits resolved waves via [onWaveResolved] so the UI can update matching Music cards smoothly.
     */
    suspend fun resolveMissingMusicAvatars(
        items: List<VideoItem>,
        onWaveResolved: (List<ResolvedChannelAvatar>) -> Unit
    ) = withContext(Dispatchers.IO) {
        val missingUnique = LinkedHashMap<String, VideoItem>()
        for (item in items) {
            if (item.channelAvatarUrl.isNotBlank()) {
                cacheChannelAvatar(item.channelId, item.channelName, item.channelAvatarUrl)
                continue
            }
            val dedupeKey = item.channelId.trim().ifBlank {
                normalizeChannelAvatarNameKey(item.channelName).ifBlank {
                    extractDirectStrictVideoId(item.videoId).takeIf { it.isNotEmpty() }?.let { "vid:$it" }.orEmpty()
                }
            }
            if (dedupeKey.isNotEmpty() && !missingUnique.containsKey(dedupeKey)) {
                missingUnique[dedupeKey] = item
                if (missingUnique.size >= 24) break
            }
        }
        if (missingUnique.isEmpty()) return@withContext

        val waveList = missingUnique.values.toList().chunked(4)
        for (wave in waveList) {
            val resolvedWave = coroutineScope {
                wave.map { item ->
                    async(Dispatchers.IO) {
                        val url = resolveMusicChannelAvatar(
                            channelId = item.channelId,
                            channelName = item.channelName,
                            videoId = item.videoId
                        )
                        if (url.isNotBlank()) {
                            ResolvedChannelAvatar(
                                channelId = item.channelId,
                                channelName = item.channelName,
                                videoId = item.videoId,
                                avatarUrl = url
                            )
                        } else {
                            null
                        }
                    }
                }.awaitAll().filterNotNull()
            }
            if (resolvedWave.isNotEmpty()) {
                onWaveResolved(resolvedWave)
            }
        }
    }

    suspend fun resolveMusicChannelAvatar(
        channelId: String,
        channelName: String,
        videoId: String = ""
    ): String = withContext(Dispatchers.IO) {
        val cleanChannelId = channelId.trim()
        val cleanChannelName = channelName.trim()
        val cleanVideoId = extractDirectStrictVideoId(videoId)

        getCachedChannelAvatarUrl(cleanChannelId, cleanChannelName)
            .takeIf { it.isNotBlank() }?.let { return@withContext it }

        val dedupeKey = cleanChannelId.ifBlank {
            normalizeChannelAvatarNameKey(cleanChannelName).ifBlank {
                if (cleanVideoId.isNotEmpty()) "vid:$cleanVideoId" else ""
            }
        }
        if (dedupeKey.isEmpty()) return@withContext ""

        val failedAt = channelAvatarNegativeCache[dedupeKey]
        if (failedAt != null && System.currentTimeMillis() - failedAt < AVATAR_NEGATIVE_CACHE_TTL_MS) {
            return@withContext ""
        }

        val newDeferred = CompletableDeferred<String>()
        val existingDeferred = inFlightChannelAvatarRequests.putIfAbsent(dedupeKey, newDeferred)
        if (existingDeferred != null) {
            return@withContext existingDeferred.await()
        }

        try {
            val resolvedUrl = channelAvatarLookupSemaphore.withPermit {
                getCachedChannelAvatarUrl(cleanChannelId, cleanChannelName).ifBlank {
                    fetchChannelAvatarFromInnerTube(
                        channelId = cleanChannelId,
                        channelName = cleanChannelName,
                        videoId = cleanVideoId
                    )
                }
            }
            if (resolvedUrl.isNotBlank()) {
                cacheChannelAvatar(cleanChannelId, cleanChannelName, resolvedUrl)
                channelAvatarNegativeCache.remove(dedupeKey)
            } else {
                channelAvatarNegativeCache[dedupeKey] = System.currentTimeMillis()
            }
            newDeferred.complete(resolvedUrl)
            resolvedUrl
        } catch (ce: CancellationException) {
            newDeferred.complete("")
            throw ce
        } catch (_: Throwable) {
            channelAvatarNegativeCache[dedupeKey] = System.currentTimeMillis()
            newDeferred.complete("")
            ""
        } finally {
            inFlightChannelAvatarRequests.remove(dedupeKey, newDeferred)
        }
    }

    private fun fetchChannelAvatarFromInnerTube(
        channelId: String,
        channelName: String,
        videoId: String
    ): String {
        // 1. Primary: lightweight InnerTube browse(browseId = channelId) on www.youtube.com
        if (channelId.isNotBlank()) {
            val webBrowsePayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", channelId)
            }
            val webBrowseRoot = runSuspendCatching {
                postInnerTubeJson(BROWSE_ENDPOINT, webBrowsePayload, allowAuth = false)
            }.getOrNull()
            if (webBrowseRoot != null) {
                val url = extractChannelAvatarFromBrowseResponse(webBrowseRoot)
                if (url.isNotBlank()) return url
            }

            // 1b. Secondary for YTMusic-specific artist pages: WEB_REMIX browse(browseId = channelId)
            val musicBrowsePayload = JSONObject().apply {
                put("context", buildWebRemixContextJson())
                put("browseId", channelId)
            }
            val musicBrowseRoot = postMusicInnerTubeJson(
                payload = musicBrowsePayload,
                allowAuth = false,
                endpoint = MUSIC_BROWSE_ENDPOINT
            )
            if (musicBrowseRoot != null) {
                val url = extractChannelAvatarFromBrowseResponse(musicBrowseRoot)
                if (url.isNotBlank()) return url
            }
        }

        // 2. Fallback: lightweight InnerTube next(videoId) -> videoOwnerRenderer.thumbnail (exact uploader avatar)
        if (videoId.isNotBlank()) {
            val nextPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("videoId", videoId)
            }
            val nextRoot = runSuspendCatching {
                postInnerTubeJson(NEXT_ENDPOINT, nextPayload, allowAuth = false)
            }.getOrNull()
            if (nextRoot != null) {
                val (ownerBrowseId, ownerAvatar) = extractChannelAvatarFromNextResponse(nextRoot)
                if (ownerAvatar.isNotBlank()) {
                    if (ownerBrowseId.isNotBlank()) {
                        cacheChannelAvatar(ownerBrowseId, channelName, ownerAvatar)
                    }
                    return ownerAvatar
                }
            }
        }

        // 3. Fallback: lightweight InnerTube channel search by artist/channel name
        val nameKey = normalizeChannelAvatarNameKey(channelName)
        if (nameKey.isNotEmpty()) {
            val searchPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("query", channelName)
                put("params", "EgIQAg==")
            }
            val searchRoot = runSuspendCatching {
                postInnerTubeJson(SEARCH_ENDPOINT, searchPayload, allowAuth = false)
            }.getOrNull()
            if (searchRoot != null) {
                val (foundChannelId, foundAvatar) = extractChannelAvatarFromSearchResponse(searchRoot)
                if (foundAvatar.isNotBlank()) {
                    if (foundChannelId.isNotBlank()) {
                        cacheChannelAvatar(foundChannelId, channelName, foundAvatar)
                    }
                    return foundAvatar
                }
            }
        }

        return ""
    }

    private fun extractChannelAvatarFromBrowseResponse(root: JSONObject): String {
        // 1. metadata.channelMetadataRenderer.avatar.thumbnails (fast & universal on WEB channel/Topic pages)
        extractCompactAvatarUrlFromArray(
            root.optJSONObject("metadata")
                ?.optJSONObject("channelMetadataRenderer")
                ?.optJSONObject("avatar")
                ?.optJSONArray("thumbnails")
        ).takeIf { it.isNotBlank() }?.let { return it }

        // 2. header variants (pageHeaderRenderer, c4TabbedHeaderRenderer, musicImmersiveHeaderRenderer, musicVisualHeaderRenderer)
        val header = root.optJSONObject("header")
        if (header != null) {
            extractAvatarFromViewModelContainer(
                header.optJSONObject("pageHeaderRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("pageHeaderViewModel")
                    ?.optJSONObject("image")
            ).takeIf { it.isNotBlank() }?.let { return it }

            extractCompactAvatarUrlFromArray(
                header.optJSONObject("c4TabbedHeaderRenderer")
                    ?.optJSONObject("avatar")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }

            extractCompactAvatarUrlFromArray(
                header.optJSONObject("musicVisualHeaderRenderer")
                    ?.optJSONObject("foregroundThumbnail")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }

            extractCompactAvatarUrlFromArray(
                header.optJSONObject("musicImmersiveHeaderRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }

            extractCompactAvatarUrlFromArray(
                header.optJSONObject("musicVisualHeaderRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONObject("musicThumbnailRenderer")
                    ?.optJSONObject("thumbnail")
                    ?.optJSONArray("thumbnails")
            ).takeIf { it.isNotBlank() }?.let { return it }
        }

        // 3. microformat.microformatDataRenderer.thumbnail.thumbnails
        extractCompactAvatarUrlFromArray(
            root.optJSONObject("microformat")
                ?.optJSONObject("microformatDataRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
        ).takeIf { it.isNotBlank() }?.let { return it }

        return ""
    }
    fun getCachedChannelSubscriberCount(videoId: String, channelId: String = ""): String {
        val cleanCid = channelId.trim()
        if (cleanCid.isNotEmpty()) {
            channelSubscriberCache["cid:$cleanCid"]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        val cleanVid = extractDirectStrictVideoId(videoId)
        if (cleanVid.isNotEmpty()) {
            channelSubscriberCache["vid:$cleanVid"]?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return ""
    }

    suspend fun fetchChannelSubscriberCount(
        videoId: String,
        channelId: String = ""
    ): String = withContext(Dispatchers.IO) {
        val cleanVid = extractDirectStrictVideoId(videoId)
        val cleanCid = channelId.trim()

        getCachedChannelSubscriberCount(cleanVid, cleanCid)
            .takeIf { it.isNotBlank() }?.let { return@withContext it }

        if (cleanVid.isNotEmpty()) {
            val nextPayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("videoId", cleanVid)
            }
            val nextRoot = runSuspendCatching {
                postInnerTubeJson(NEXT_ENDPOINT, nextPayload, allowAuth = false)
            }.getOrNull()
            if (nextRoot != null) {
                val (ownerBrowseId, subText) = extractSubscriberCountFromNextResponse(nextRoot)
                if (subText.isNotBlank()) {
                    channelSubscriberCache["vid:$cleanVid"] = subText
                    val resolvedCid = ownerBrowseId.ifBlank { cleanCid }
                    if (resolvedCid.isNotBlank()) {
                        channelSubscriberCache["cid:$resolvedCid"] = subText
                    }
                    return@withContext subText
                }
            }
        }

        if (cleanCid.isNotEmpty()) {
            val browsePayload = JSONObject().apply {
                put("context", buildWebContextJson())
                put("browseId", cleanCid)
            }
            val browseRoot = runSuspendCatching {
                postInnerTubeJson(BROWSE_ENDPOINT, browsePayload, allowAuth = false)
            }.getOrNull()
            if (browseRoot != null) {
                val subText = extractSubscriberCountFromBrowseResponse(browseRoot)
                if (subText.isNotBlank()) {
                    channelSubscriberCache["cid:$cleanCid"] = subText
                    if (cleanVid.isNotEmpty()) {
                        channelSubscriberCache["vid:$cleanVid"] = subText
                    }
                    return@withContext subText
                }
            }
        }

        ""
    }

    private fun extractSubscriberCountFromNextResponse(root: JSONObject): Pair<String, String> {
        var foundBrowseId = ""
        var foundSubs = ""

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || foundSubs.isNotEmpty()) return
            when (node) {
                is JSONObject -> {
                    val ownerRenderer = node.optJSONObject("videoOwnerRenderer")
                    if (ownerRenderer != null) {
                        val subs = extractText(ownerRenderer.optJSONObject("subscriberCountText")).trim()
                        if (subs.isNotBlank()) {
                            foundSubs = subs
                            foundBrowseId = extractArtistBrowseIdFromEndpoint(
                                ownerRenderer.optJSONObject("navigationEndpoint")
                            )
                            return
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && foundSubs.isEmpty()) {
                        val key = keys.next()
                        if (key == "secondaryResults" || key == "engagementPanels") continue
                        walk(node.opt(key), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (foundSubs.isNotEmpty()) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root.optJSONObject("contents") ?: root, 0)
        return foundBrowseId to foundSubs
    }

    private fun extractSubscriberCountFromBrowseResponse(root: JSONObject): String {
        val header = root.optJSONObject("header") ?: return ""
        extractText(
            header.optJSONObject("c4TabbedHeaderRenderer")?.optJSONObject("subscriberCountText")
        ).trim().takeIf { it.isNotBlank() }?.let { return it }

        val rows = header.optJSONObject("pageHeaderRenderer")
            ?.optJSONObject("content")
            ?.optJSONObject("pageHeaderViewModel")
            ?.optJSONObject("metadata")
            ?.optJSONObject("contentMetadataViewModel")
            ?.optJSONArray("metadataRows")
        if (rows != null) {
            for (i in 0 until rows.length()) {
                val parts = rows.optJSONObject(i)?.optJSONArray("metadataParts") ?: continue
                for (j in 0 until parts.length()) {
                    val text = parts.optJSONObject(j)
                        ?.optJSONObject("text")
                        ?.optString("content")
                        .orEmpty()
                        .trim()
                    if (text.contains("subscriber", ignoreCase = true)) {
                        return text
                    }
                }
            }
        }
        return ""
    }


    private fun extractChannelAvatarFromNextResponse(root: JSONObject): Pair<String, String> {
        var foundBrowseId = ""
        var foundAvatar = ""

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || foundAvatar.isNotEmpty()) return
            when (node) {
                is JSONObject -> {
                    val ownerRenderer = node.optJSONObject("videoOwnerRenderer")
                    if (ownerRenderer != null) {
                        val avatar = extractCompactAvatarUrlFromArray(
                            ownerRenderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                        )
                        if (avatar.isNotBlank()) {
                            foundAvatar = avatar
                            foundBrowseId = extractArtistBrowseIdFromEndpoint(
                                ownerRenderer.optJSONObject("navigationEndpoint")
                            )
                            return
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && foundAvatar.isEmpty()) {
                        val key = keys.next()
                        if (key == "secondaryResults" || key == "engagementPanels") continue
                        walk(node.opt(key), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (foundAvatar.isNotEmpty()) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root.optJSONObject("contents") ?: root, 0)
        return foundBrowseId to foundAvatar
    }

    private fun extractChannelAvatarFromSearchResponse(root: JSONObject): Pair<String, String> {
        var foundChannelId = ""
        var foundAvatar = ""

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 24 || foundAvatar.isNotEmpty()) return
            when (node) {
                is JSONObject -> {
                    val channelRenderer = node.optJSONObject("channelRenderer")
                    if (channelRenderer != null) {
                        val avatar = extractCompactAvatarUrlFromArray(
                            channelRenderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                        )
                        if (avatar.isNotBlank()) {
                            foundAvatar = avatar
                            foundChannelId = channelRenderer.optString("channelId").trim()
                            return
                        }
                    }
                    val keys = node.keys()
                    while (keys.hasNext() && foundAvatar.isEmpty()) {
                        walk(node.opt(keys.next()), depth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        if (foundAvatar.isNotEmpty()) break
                        walk(node.opt(i), depth + 1)
                    }
                }
            }
        }

        walk(root.optJSONObject("contents") ?: root, 0)
        return foundChannelId to foundAvatar
    }

    internal fun parseDurationSeconds(raw: String): Int? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || !DURATION_TOKEN_REGEX.matches(trimmed)) return null
        val parts = trimmed.split(':')
        return when (parts.size) {
            2 -> {
                val mins = parts[0].toIntOrNull() ?: return null
                val secs = parts[1].toIntOrNull() ?: return null
                mins * 60 + secs
            }
            3 -> {
                val hrs = parts[0].toIntOrNull() ?: return null
                val mins = parts[1].toIntOrNull() ?: return null
                val secs = parts[2].toIntOrNull() ?: return null
                hrs * 3600 + mins * 60 + secs
            }
            else -> null
        }
    }

    internal fun isStrictMusicSongItem(item: VideoItem): Boolean {
              if (isItemHiddenByUser(item)) return false
        if (!STRICT_VIDEO_ID_REGEX.matches(item.videoId)) return false
        if (item.isLive) return false
        val title = item.title.trim()
        if (title.isBlank()) return false
        if (NON_MUSIC_TITLE_REGEX.containsMatchIn(title)) return false

        val dur = item.durationText.trim()
        if (dur.isNotEmpty()) {
            val lowerDur = dur.lowercase(Locale.US)
            if (lowerDur.contains("live") ||
                lowerDur.contains("shorts") ||
                lowerDur.contains("upcoming") ||
                lowerDur.contains("premiere")
            ) {
                return false
            }
            val parsedSeconds = parseDurationSeconds(dur)
            if (parsedSeconds != null &&
                (parsedSeconds < MIN_SONG_DURATION_SECONDS || parsedSeconds > MAX_SONG_DURATION_SECONDS)
            ) {
                return false
            }
        }
        return true
    }
}
