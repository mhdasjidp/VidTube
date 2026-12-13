package com.example.browser

import java.io.IOException
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject

/**
 * Lightweight, non-blocking client for the free public Return YouTube Dislike API.
 * Fetches dislike counts in the background with short timeouts, cancellation support,
 * and bounded in-memory caching so video playback is never delayed.
 */
object ReturnYouTubeDislikeRepository {

    private const val ENDPOINT_PREFIX = "https://returnyoutubedislikeapi.com/votes?videoId="
    private const val SUCCESS_CACHE_TTL_MS = 15L * 60L * 1000L
    private const val UNAVAILABLE_CACHE_TTL_MS = 2L * 60L * 1000L
    private const val MAX_CACHE_ENTRIES = 200
    private val VALID_VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")

    private data class CacheEntry(
        val formattedCount: String?,
        val fetchedAtMs: Long,
        val ttlMs: Long
    ) {
        fun isFresh(nowMs: Long): Boolean = (nowMs - fetchedAtMs) < ttlMs
    }

    private val cache = ConcurrentHashMap<String, CacheEntry>()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
    }

    /**
     * Returns a fresh cached formatted dislike count (e.g., "1.2K" or "450") immediately,
     * or null if not cached, expired, or known unavailable.
     */
    fun getCachedFormattedDislikes(videoId: String): String? {
        val cleanId = videoId.trim()
        if (cleanId.isBlank()) return null
        val entry = cache[cleanId] ?: return null
        return if (entry.isFresh(System.currentTimeMillis())) entry.formattedCount else null
    }

    /**
     * Fetches the formatted dislike count asynchronously on Dispatchers.IO.
     * Returns null when unavailable, deleted, invalid, or on network/server errors.
     */
    suspend fun fetchFormattedDislikes(videoId: String): String? {
        val cleanId = videoId.trim()
        if (!VALID_VIDEO_ID_REGEX.matches(cleanId)) return null

        val nowMs = System.currentTimeMillis()
        cache[cleanId]?.takeIf { it.isFresh(nowMs) }?.let { cached ->
            return cached.formattedCount
        }

        return withContext(Dispatchers.IO) {
            try {
                val encodedId = URLEncoder.encode(cleanId, "UTF-8")
                val request = Request.Builder()
                    .url(ENDPOINT_PREFIX + encodedId)
                    .header("Accept", "application/json")
                    .header("User-Agent", "VidTube/1.0 (Android)")
                    .get()
                    .build()

                val call = httpClient.newCall(request)
                executeCancellable(call)?.use { response ->
                    val code = response.code
                    if (code == 404 || code == 400) {
                        putCache(cleanId, null, UNAVAILABLE_CACHE_TTL_MS)
                        return@withContext null
                    }
                    if (!response.isSuccessful) {
                        return@withContext null
                    }
                    val body = response.body?.string().orEmpty().trim()
                    if (body.isEmpty()) return@withContext null

                    val json = JSONObject(body)
                    if (json.optBoolean("deleted", false)) {
                        putCache(cleanId, null, UNAVAILABLE_CACHE_TTL_MS)
                        return@withContext null
                    }
                    if (!json.has("dislikes") || json.isNull("dislikes")) {
                        putCache(cleanId, null, UNAVAILABLE_CACHE_TTL_MS)
                        return@withContext null
                    }

                    val dislikes = json.optLong("dislikes", -1L)
                    if (dislikes < 0L) {
                        putCache(cleanId, null, UNAVAILABLE_CACHE_TTL_MS)
                        return@withContext null
                    }

                    val formatted = formatCompactDislikeCount(dislikes)
                    putCache(cleanId, formatted, SUCCESS_CACHE_TTL_MS)
                    formatted
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                null
            }
        }
    }

    internal fun formatCompactDislikeCount(count: Long): String {
        if (count < 0L) return ""
        return when {
            count >= 999_950_000L -> {
                val formatted = String.format(Locale.US, "%.1f", count / 1_000_000_000.0)
                    .removeSuffix(".0")
                "${formatted}B"
            }
            count >= 999_950L -> {
                val formatted = String.format(Locale.US, "%.1f", count / 1_000_000.0)
                    .removeSuffix(".0")
                "${formatted}M"
            }
            count >= 1_000L -> {
                val formatted = String.format(Locale.US, "%.1f", count / 1_000.0)
                    .removeSuffix(".0")
                "${formatted}K"
            }
            else -> count.toString()
        }
    }

    private fun putCache(videoId: String, formatted: String?, ttlMs: Long) {
        if (cache.size >= MAX_CACHE_ENTRIES) {
            val nowMs = System.currentTimeMillis()
            val iterator = cache.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (!entry.value.isFresh(nowMs)) {
                    iterator.remove()
                }
            }
            if (cache.size >= MAX_CACHE_ENTRIES) {
                cache.clear()
            }
        }
        cache[videoId] = CacheEntry(
            formattedCount = formatted,
            fetchedAtMs = System.currentTimeMillis(),
            ttlMs = ttlMs
        )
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
