package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class WatchProgressEntry(
    val positionSec: Int,
    val durationSec: Int,
    val updatedAt: Long
)

/**
 * Lightweight SharedPreferences-backed local store for partially watched video positions.
 *
 * - Persists a compact JSON map capped at the 200 most recently updated `videoId`s.
 * - Exposes an in-memory [progressFractions] `StateFlow<Map<String, Float>>` (`0f..1f`)
 *   so Compose thumbnail cards read watched progress with zero main-thread disk I/O.
 * - Persists writes asynchronously on [Dispatchers.IO].
 */
object WatchProgressStore {

    private const val PREFS_NAME = "vidtube_watch_progress_prefs"
    private const val KEY_PROGRESS_JSON = "watch_progress_entries_json"
    private const val KEY_RESUME_ENABLED = "resume_playback_enabled"

    private const val MAX_STORED_ENTRIES = 200
    private const val MIN_DURATION_SEC = 90
    private const val MIN_POSITION_SEC = 10
    private const val COMPLETION_FRACTION = 0.92f
    private const val COMPLETION_TAIL_SEC = 15

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val lock = Any()

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private val entries = LinkedHashMap<String, WatchProgressEntry>()

    private val _progressFractions = MutableStateFlow<Map<String, Float>>(emptyMap())
    val progressFractions: StateFlow<Map<String, Float>> = _progressFractions.asStateFlow()

    private val _resumeEnabled = MutableStateFlow(true)
    val resumeEnabled: StateFlow<Boolean> = _resumeEnabled.asStateFlow()

    fun initialize(context: Context) {
        val prefs = ensurePrefs(context)
        if (!initialized.compareAndSet(false, true)) return
        _resumeEnabled.value = prefs.getBoolean(KEY_RESUME_ENABLED, true)
        ioScope.launch {
            val loaded = parseEntriesJson(prefs.getString(KEY_PROGRESS_JSON, null))
            val fractions = synchronized(lock) {
                for ((vid, entry) in loaded) {
                    if (!entries.containsKey(vid)) {
                        entries[vid] = entry
                    }
                }
                trimLocked()
                snapshotFractionsLocked()
            }
            _progressFractions.value = fractions
        }
    }

    fun isResumePlaybackEnabled(context: Context): Boolean {
        val prefs = ensurePrefs(context)
        val enabled = prefs.getBoolean(KEY_RESUME_ENABLED, true)
        _resumeEnabled.value = enabled
        return enabled
    }

    fun setResumePlaybackEnabled(context: Context, enabled: Boolean) {
        val prefs = ensurePrefs(context)
        _resumeEnabled.value = enabled
        ioScope.launch {
            prefs.edit().putBoolean(KEY_RESUME_ENABLED, enabled).apply()
        }
    }

    fun getPositionSec(videoId: String): Int {
        if (videoId.isBlank() || !_resumeEnabled.value) return 0
        val entry = synchronized(lock) { entries[videoId] } ?: return 0
        if (entry.durationSec < MIN_DURATION_SEC || entry.positionSec < MIN_POSITION_SEC) {
            return 0
        }
        if (isCompleted(entry.positionSec, entry.durationSec)) {
            return 0
        }
        return entry.positionSec
    }

    fun saveProgress(
        videoId: String,
        positionSec: Int,
        durationSec: Int,
        isLive: Boolean,
        isMusicSession: Boolean
    ) {
        if (videoId.isBlank() || isLive || isMusicSession) return
        if (durationSec < MIN_DURATION_SEC) return

        if (isCompleted(positionSec, durationSec)) {
            removeProgress(videoId)
            return
        }
        if (positionSec < MIN_POSITION_SEC) return

        val clampedPos = positionSec.coerceIn(MIN_POSITION_SEC, durationSec - 1)
        val now = System.currentTimeMillis()
        val snapshotToPersist: Pair<Map<String, Float>, String> = synchronized(lock) {
            entries[videoId] = WatchProgressEntry(
                positionSec = clampedPos,
                durationSec = durationSec,
                updatedAt = now
            )
            trimLocked()
            snapshotFractionsLocked() to serializeEntriesLocked()
        }
        _progressFractions.value = snapshotToPersist.first
        persistJsonAsync(snapshotToPersist.second)
    }

    fun removeProgress(videoId: String) {
        if (videoId.isBlank()) return
        val result: Pair<Map<String, Float>, String>? = synchronized(lock) {
            if (entries.remove(videoId) == null) {
                null
            } else {
                snapshotFractionsLocked() to serializeEntriesLocked()
            }
        }
        if (result != null) {
            _progressFractions.value = result.first
            persistJsonAsync(result.second)
        }
    }

    private fun isCompleted(positionSec: Int, durationSec: Int): Boolean {
        if (durationSec <= 0) return false
        return positionSec >= (durationSec * COMPLETION_FRACTION).toInt() ||
            (durationSec - positionSec) <= COMPLETION_TAIL_SEC
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        val existing = appPrefs
        if (existing != null) return existing
        val created = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = created
        return created
    }

    private fun trimLocked() {
        if (entries.size <= MAX_STORED_ENTRIES) return
        val sortedByNewest = entries.entries
            .sortedByDescending { it.value.updatedAt }
            .take(MAX_STORED_ENTRIES)
        entries.clear()
        for ((vid, entry) in sortedByNewest) {
            entries[vid] = entry
        }
    }

    private fun snapshotFractionsLocked(): Map<String, Float> {
        if (entries.isEmpty()) return emptyMap()
        val map = HashMap<String, Float>(entries.size)
        for ((vid, entry) in entries) {
            if (entry.durationSec >= MIN_DURATION_SEC &&
                entry.positionSec >= MIN_POSITION_SEC &&
                !isCompleted(entry.positionSec, entry.durationSec)
            ) {
                map[vid] = (entry.positionSec.toFloat() / entry.durationSec.toFloat()).coerceIn(0.01f, 0.99f)
            }
        }
        return map
    }

    private fun serializeEntriesLocked(): String {
        val root = JSONObject()
        for ((vid, entry) in entries) {
            val obj = JSONObject()
            obj.put("p", entry.positionSec)
            obj.put("d", entry.durationSec)
            obj.put("u", entry.updatedAt)
            root.put(vid, obj)
        }
        return root.toString()
    }

    private fun parseEntriesJson(raw: String?): Map<String, WatchProgressEntry> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val parsed = LinkedHashMap<String, WatchProgressEntry>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val vid = keys.next()
                val obj = root.optJSONObject(vid) ?: continue
                val pos = obj.optInt("p", 0)
                val dur = obj.optInt("d", 0)
                val updatedAt = obj.optLong("u", 0L)
                if (vid.isNotBlank() &&
                    dur >= MIN_DURATION_SEC &&
                    pos >= MIN_POSITION_SEC &&
                    !isCompleted(pos, dur)
                ) {
                    parsed[vid] = WatchProgressEntry(
                        positionSec = pos,
                        durationSec = dur,
                        updatedAt = updatedAt
                    )
                }
            }
            parsed
        }.getOrDefault(emptyMap())
    }

    private fun persistJsonAsync(json: String) {
        val prefs = appPrefs ?: return
        ioScope.launch {
            runCatching {
                prefs.edit().putString(KEY_PROGRESS_JSON, json).apply()
            }
        }
    }
}
