package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class LocalPlaylist(
    val id: String,
    val name: String,
    val createdAt: Long,
    val items: List<VideoItem>,
    val musicVideoIds: Set<String> = emptySet()
)

/**
 * Lightweight SharedPreferences-backed local store for custom VidTube playlists.
 *
 * - Works seamlessly in both Guest Mode and Signed-In Mode with zero network/account dependency.
 * - Persists all playlists as compact JSON in [SharedPreferences] with reads/writes on [Dispatchers.IO].
 * - Exposes reactive [playlists] `StateFlow<List<LocalPlaylist>>` for Compose UI.
 * - Preserves essential [VideoItem] fields (`videoId`, `title`, `channelName`, `thumbnailUrl`,
 *   `durationText`, `channelAvatarUrl`, plus `isMusic` metadata via `musicVideoIds`).
 */
object LocalPlaylistStore {

    private const val PREFS_NAME = "vidtube_local_playlists_prefs"
    private const val KEY_PLAYLISTS_JSON = "local_playlists_json"
    private const val MAX_PLAYLIST_NAME_LENGTH = 64

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val lock = Any()

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private val storedPlaylists = ArrayList<LocalPlaylist>()

    private val _playlists = MutableStateFlow<List<LocalPlaylist>>(emptyList())
    val playlists: StateFlow<List<LocalPlaylist>> = _playlists.asStateFlow()

    fun initialize(context: Context) {
        val prefs = ensurePrefs(context)
        if (!initialized.compareAndSet(false, true)) return
        ioScope.launch {
            val loaded = parsePlaylistsJson(prefs.getString(KEY_PLAYLISTS_JSON, null))
            val merged = synchronized(lock) {
                val existingIds = storedPlaylists.mapTo(HashSet()) { it.id }
                for (playlist in loaded) {
                    if (playlist.id !in existingIds) {
                        storedPlaylists.add(playlist)
                    }
                }
                storedPlaylists.toList()
            }
            _playlists.value = merged
        }
    }

    fun createPlaylist(name: String): LocalPlaylist? {
        val cleanName = sanitizeName(name)
        if (cleanName.isEmpty()) return null
        val created = LocalPlaylist(
            id = "pl_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            createdAt = System.currentTimeMillis(),
            items = emptyList(),
            musicVideoIds = emptySet()
        )
        val (snapshot, json) = synchronized(lock) {
            storedPlaylists.add(0, created)
            storedPlaylists.toList() to serializePlaylistsLocked()
        }
        _playlists.value = snapshot
        persistJsonAsync(json)
        return created
    }

    fun createPlaylistWithVideo(
        name: String,
        video: VideoItem,
        isMusic: Boolean = false
    ): LocalPlaylist? {
        val cleanName = sanitizeName(name)
        if (cleanName.isEmpty()) return null
        val normalizedVideo = normalizeVideoItem(video)
        val initialItems = if (normalizedVideo.videoId.isNotBlank()) {
            listOf(normalizedVideo)
        } else {
            emptyList()
        }
        val initialMusicIds = if (isMusic && normalizedVideo.videoId.isNotBlank()) {
            setOf(normalizedVideo.videoId)
        } else {
            emptySet()
        }
        val created = LocalPlaylist(
            id = "pl_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            createdAt = System.currentTimeMillis(),
            items = initialItems,
            musicVideoIds = initialMusicIds
        )
        val (snapshot, json) = synchronized(lock) {
            storedPlaylists.add(0, created)
            storedPlaylists.toList() to serializePlaylistsLocked()
        }
        _playlists.value = snapshot
        persistJsonAsync(json)
        return created
    }

    fun renamePlaylist(id: String, newName: String): Boolean {
        val cleanName = sanitizeName(newName)
        if (id.isBlank() || cleanName.isEmpty()) return false
        val result: Pair<List<LocalPlaylist>, String>? = synchronized(lock) {
            val idx = storedPlaylists.indexOfFirst { it.id == id }
            if (idx < 0) {
                null
            } else {
                storedPlaylists[idx] = storedPlaylists[idx].copy(name = cleanName)
                storedPlaylists.toList() to serializePlaylistsLocked()
            }
        }
        if (result != null) {
            _playlists.value = result.first
            persistJsonAsync(result.second)
            return true
        }
        return false
    }

    fun deletePlaylist(id: String): Boolean {
        if (id.isBlank()) return false
        val result: Pair<List<LocalPlaylist>, String>? = synchronized(lock) {
            val removed = storedPlaylists.removeAll { it.id == id }
            if (!removed) {
                null
            } else {
                storedPlaylists.toList() to serializePlaylistsLocked()
            }
        }
        if (result != null) {
            _playlists.value = result.first
            persistJsonAsync(result.second)
            return true
        }
        return false
    }

    /**
     * Toggles [video] inside the target playlist (deduplicated strictly by `videoId`).
     * Returns `true` if the video was added, or `false` if it was removed (or playlist not found).
     */
    fun toggleVideoInPlaylist(
        playlistId: String,
        video: VideoItem,
        isMusic: Boolean = false
    ): Boolean {
        if (playlistId.isBlank() || video.videoId.isBlank()) return false
        val normalized = normalizeVideoItem(video)
        var added = false
        val result: Pair<List<LocalPlaylist>, String>? = synchronized(lock) {
            val idx = storedPlaylists.indexOfFirst { it.id == playlistId }
            if (idx < 0) {
                null
            } else {
                val target = storedPlaylists[idx]
                val alreadyIn = target.items.any { it.videoId == normalized.videoId }
                val updated = if (alreadyIn) {
                    added = false
                    target.copy(
                        items = target.items.filterNot { it.videoId == normalized.videoId },
                        musicVideoIds = target.musicVideoIds - normalized.videoId
                    )
                } else {
                    added = true
                    target.copy(
                        items = target.items + normalized,
                        musicVideoIds = if (isMusic) {
                            target.musicVideoIds + normalized.videoId
                        } else {
                            target.musicVideoIds
                        }
                    )
                }
                storedPlaylists[idx] = updated
                storedPlaylists.toList() to serializePlaylistsLocked()
            }
        }
        if (result != null) {
            _playlists.value = result.first
            persistJsonAsync(result.second)
        }
        return added
    }

    fun removeVideoFromPlaylist(playlistId: String, videoId: String): Boolean {
        if (playlistId.isBlank() || videoId.isBlank()) return false
        val result: Pair<List<LocalPlaylist>, String>? = synchronized(lock) {
            val idx = storedPlaylists.indexOfFirst { it.id == playlistId }
            if (idx < 0) {
                null
            } else {
                val target = storedPlaylists[idx]
                val nextItems = target.items.filterNot { it.videoId == videoId }
                if (nextItems.size == target.items.size) {
                    null
                } else {
                    storedPlaylists[idx] = target.copy(
                        items = nextItems,
                        musicVideoIds = target.musicVideoIds - videoId
                    )
                    storedPlaylists.toList() to serializePlaylistsLocked()
                }
            }
        }
        if (result != null) {
            _playlists.value = result.first
            persistJsonAsync(result.second)
            return true
        }
        return false
    }

    fun isPlaylistAllMusic(playlist: LocalPlaylist): Boolean {
        if (playlist.items.isEmpty()) return false
        return playlist.items.all { item ->
            item.videoId in playlist.musicVideoIds || YouTubeFeedRepository.isStrictMusicSongItem(item)
        }
    }

    private fun sanitizeName(raw: String): String {
        return raw.trim().replace(Regex("\\s+"), " ").take(MAX_PLAYLIST_NAME_LENGTH)
    }

    private fun normalizeVideoItem(video: VideoItem): VideoItem {
        val resolvedThumb = video.thumbnailUrl.ifBlank {
            if (video.videoId.isNotBlank()) {
                "https://i.ytimg.com/vi/${video.videoId}/hqdefault.jpg"
            } else {
                ""
            }
        }
        return video.copy(
            title = video.title.ifBlank { "YouTube Video" },
            channelName = video.channelName.ifBlank { "YouTube" },
            thumbnailUrl = resolvedThumb
        )
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        val existing = appPrefs
        if (existing != null) return existing
        val created = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = created
        return created
    }

    private fun serializePlaylistsLocked(): String {
        val rootArray = JSONArray()
        for (playlist in storedPlaylists) {
            val plObj = JSONObject()
            plObj.put("id", playlist.id)
            plObj.put("n", playlist.name)
            plObj.put("c", playlist.createdAt)
            val itemsArray = JSONArray()
            for (item in playlist.items) {
                val itemObj = JSONObject()
                itemObj.put("v", item.videoId)
                itemObj.put("t", item.title)
                itemObj.put("ch", item.channelName)
                itemObj.put("th", item.thumbnailUrl)
                itemObj.put("d", item.durationText)
                itemObj.put("av", item.channelAvatarUrl)
                if (item.viewCountText.isNotBlank()) itemObj.put("vc", item.viewCountText)
                if (item.publishedTimeText.isNotBlank()) itemObj.put("pt", item.publishedTimeText)
                if (item.isLive) itemObj.put("l", true)
                if (item.channelId.isNotBlank()) itemObj.put("cid", item.channelId)
                if (item.videoId in playlist.musicVideoIds) itemObj.put("m", true)
                itemsArray.put(itemObj)
            }
            plObj.put("items", itemsArray)
            rootArray.put(plObj)
        }
        return rootArray.toString()
    }

    private fun parsePlaylistsJson(raw: String?): List<LocalPlaylist> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val rootArray = JSONArray(raw)
            val parsed = ArrayList<LocalPlaylist>(rootArray.length())
            for (i in 0 until rootArray.length()) {
                val plObj = rootArray.optJSONObject(i) ?: continue
                val id = plObj.optString("id", "").trim()
                val name = sanitizeName(plObj.optString("n", ""))
                val createdAt = plObj.optLong("c", 0L)
                if (id.isBlank() || name.isBlank()) continue

                val itemsArray = plObj.optJSONArray("items")
                val items = ArrayList<VideoItem>()
                val seenVideoIds = HashSet<String>()
                val musicIds = HashSet<String>()
                if (itemsArray != null) {
                    for (j in 0 until itemsArray.length()) {
                        val itemObj = itemsArray.optJSONObject(j) ?: continue
                        val vid = itemObj.optString("v", "").trim()
                        if (vid.isBlank() || !seenVideoIds.add(vid)) continue
                        val thumb = itemObj.optString("th", "").ifBlank {
                            "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
                        }
                        items.add(
                            VideoItem(
                                videoId = vid,
                                title = itemObj.optString("t", "YouTube Video").ifBlank { "YouTube Video" },
                                channelName = itemObj.optString("ch", "YouTube").ifBlank { "YouTube" },
                                channelAvatarUrl = itemObj.optString("av", ""),
                                thumbnailUrl = thumb,
                                durationText = itemObj.optString("d", ""),
                                viewCountText = itemObj.optString("vc", ""),
                                publishedTimeText = itemObj.optString("pt", ""),
                                isLive = itemObj.optBoolean("l", false),
                                channelId = itemObj.optString("cid", "")
                            )
                        )
                        if (itemObj.optBoolean("m", false)) {
                            musicIds.add(vid)
                        }
                    }
                }
                parsed.add(
                    LocalPlaylist(
                        id = id,
                        name = name,
                        createdAt = createdAt,
                        items = items,
                        musicVideoIds = musicIds
                    )
                )
            }
            parsed
        }.getOrDefault(emptyList())
    }

    private fun persistJsonAsync(json: String) {
        val prefs = appPrefs ?: return
        ioScope.launch {
            runCatching {
                prefs.edit().putString(KEY_PLAYLISTS_JSON, json).apply()
            }
        }
    }
}
