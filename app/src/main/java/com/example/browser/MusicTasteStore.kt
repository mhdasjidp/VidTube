package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lightweight SharedPreferences-backed local taste store for VidTube's Music section.
 *
 * - Records recently played music tracks and locally liked tracks across app restarts
 *   with zero main-thread disk I/O.
 * - Tracks recently used seed IDs in memory so each load/refresh rotates across different
 *   seed songs from the user's History & Liked lists rather than repeating the same seed.
 */
object MusicTasteStore {

    private const val PREFS_NAME = "vidtube_music_taste_prefs"
    private const val KEY_RECENT_PLAYED_IDS = "recent_music_played_ids"
    private const val KEY_LIKED_IDS = "recent_music_liked_ids"
    private const val MAX_STORED_IDS = 45

    private val VALID_VIDEO_ID_REGEX = Regex("""^[A-Za-z0-9_-]{11}$""")
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val lock = Any()

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private val recentPlayedIds = ArrayDeque<String>()
    private val likedTrackIds = ArrayDeque<String>()
    private val recentlyUsedSeedIds = LinkedHashSet<String>()

    fun initialize(context: Context) {
        val prefs = ensurePrefs(context)
        if (!initialized.compareAndSet(false, true)) return
        ioScope.launch {
            val loadedPlayed = parseIdArray(prefs.getString(KEY_RECENT_PLAYED_IDS, null))
            val loadedLiked = parseIdArray(prefs.getString(KEY_LIKED_IDS, null))
            synchronized(lock) {
                for (id in loadedPlayed) {
                    if (id !in recentPlayedIds && recentPlayedIds.size < MAX_STORED_IDS) {
                        recentPlayedIds.addLast(id)
                    }
                }
                for (id in loadedLiked) {
                    if (id !in likedTrackIds && likedTrackIds.size < MAX_STORED_IDS) {
                        likedTrackIds.addLast(id)
                    }
                }
            }
        }
    }

    fun recordPlayedSong(videoId: String) {
        val clean = videoId.trim()
        if (!VALID_VIDEO_ID_REGEX.matches(clean)) return
        val serialized = synchronized(lock) {
            recentPlayedIds.remove(clean)
            recentPlayedIds.addFirst(clean)
            while (recentPlayedIds.size > MAX_STORED_IDS) {
                recentPlayedIds.removeLast()
            }
            serializeIds(recentPlayedIds)
        }
        persistKeyAsync(KEY_RECENT_PLAYED_IDS, serialized)
    }

    fun recordLikedSong(videoId: String, liked: Boolean) {
        val clean = videoId.trim()
        if (!VALID_VIDEO_ID_REGEX.matches(clean)) return
        val serialized = synchronized(lock) {
            likedTrackIds.remove(clean)
            if (liked) {
                likedTrackIds.addFirst(clean)
                while (likedTrackIds.size > MAX_STORED_IDS) {
                    likedTrackIds.removeLast()
                }
            }
            serializeIds(likedTrackIds)
        }
        persistKeyAsync(KEY_LIKED_IDS, serialized)
    }

    fun getAllLocalSeedIds(): List<String> = synchronized(lock) {
        val merged = LinkedHashSet<String>(recentPlayedIds.size + likedTrackIds.size)
        // Interleave recent played and liked tracks so both influence seed diversity
        val maxLen = maxOf(recentPlayedIds.size, likedTrackIds.size)
        val playedList = recentPlayedIds.toList()
        val likedList = likedTrackIds.toList()
        for (i in 0 until maxLen) {
            if (i < playedList.size) merged.add(playedList[i])
            if (i < likedList.size) merged.add(likedList[i])
        }
        merged.toList()
    }

    /**
     * Picks up to [count] valid 11-char seed video IDs from local History, Liked tracks, and
     * [extraSeedIds] (session history, local playlists, cached YouTube History/Liked),
     * rotating away from seeds picked in recent refreshes.
     */
    fun pickRotatedSeeds(
        extraSeedIds: List<String> = emptyList(),
        count: Int = 2
    ): List<String> {
        if (count <= 0) return emptyList()
        return synchronized(lock) {
            val pool = LinkedHashSet<String>()
            val localSeeds = getAllLocalSeedIds()
            localSeeds.forEach { if (VALID_VIDEO_ID_REGEX.matches(it)) pool.add(it) }
            extraSeedIds.forEach { raw ->
                val clean = raw.trim()
                if (VALID_VIDEO_ID_REGEX.matches(clean)) pool.add(clean)
            }
            if (pool.isEmpty()) return@synchronized emptyList()

            val allCandidates = pool.toList()
            var unused = allCandidates.filter { it !in recentlyUsedSeedIds }
            if (unused.size < count && allCandidates.size > recentlyUsedSeedIds.size.coerceAtMost(count)) {
                // Keep only the very last batch excluded if possible, otherwise reset rotation cycle
                val lastUsedOnly = recentlyUsedSeedIds.toList().takeLast(count).toSet()
                recentlyUsedSeedIds.clear()
                if (allCandidates.size > lastUsedOnly.size) {
                    recentlyUsedSeedIds.addAll(lastUsedOnly)
                }
                unused = allCandidates.filter { it !in recentlyUsedSeedIds }
            }
            if (unused.isEmpty()) {
                recentlyUsedSeedIds.clear()
                unused = allCandidates
            }

            // Pick randomly from the freshest/unseen candidates with slight bias toward recent items
            val picked = unused.shuffled().take(count)
            recentlyUsedSeedIds.addAll(picked)
            if (recentlyUsedSeedIds.size > MAX_STORED_IDS) {
                val trimmed = recentlyUsedSeedIds.toList().takeLast(MAX_STORED_IDS / 2)
                recentlyUsedSeedIds.clear()
                recentlyUsedSeedIds.addAll(trimmed)
            }
            picked
        }
    }

    fun resetRotationMemory() {
        synchronized(lock) {
            recentlyUsedSeedIds.clear()
        }
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        val existing = appPrefs
        if (existing != null) return existing
        val created = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = created
        return created
    }

    private fun serializeIds(ids: Iterable<String>): String {
        val arr = JSONArray()
        for (id in ids) {
            arr.put(id)
        }
        return arr.toString()
    }

    private fun parseIdArray(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val result = ArrayList<String>(arr.length())
            for (i in 0 until arr.length()) {
                val id = arr.optString(i).trim()
                if (VALID_VIDEO_ID_REGEX.matches(id)) {
                    result.add(id)
                }
            }
            result
        }.getOrDefault(emptyList())
    }

    private fun persistKeyAsync(key: String, value: String) {
        val prefs = appPrefs ?: return
        ioScope.launch {
            runCatching {
                prefs.edit().putString(key, value).apply()
            }
        }
    }
}
