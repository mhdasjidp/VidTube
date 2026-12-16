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
import org.json.JSONArray

/**
 * Lightweight SharedPreferences-backed local Search History store for VidTube.
 *
 * - Stores submitted search queries as a deduplicated JSON array ordered most-recent-first
 *   (capped at [MAX_STORED_QUERIES] entries, trimming whitespace and ignoring blanks).
 * - Exposes a reactive [history] `StateFlow<List<String>>` for zero-I/O Compose reads.
 * - Persists writes asynchronously on [Dispatchers.IO].
 */
object SearchHistoryStore {

    private const val PREFS_NAME = "vidtube_search_history_prefs"
    private const val KEY_SEARCH_HISTORY_JSON = "search_history_entries_json"
    private const val MAX_STORED_QUERIES = 30

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initialized = AtomicBoolean(false)
    private val lock = Any()

    @Volatile
    private var appPrefs: SharedPreferences? = null

    private val entries = ArrayList<String>()

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history: StateFlow<List<String>> = _history.asStateFlow()

    fun initialize(context: Context) {
        val prefs = ensurePrefs(context)
        if (!initialized.compareAndSet(false, true)) return
        ioScope.launch {
            val loaded = parseJsonArray(prefs.getString(KEY_SEARCH_HISTORY_JSON, null))
            val snapshot = synchronized(lock) {
                val merged = ArrayList<String>(MAX_STORED_QUERIES)
                val seen = HashSet<String>(MAX_STORED_QUERIES * 2)
                for (existing in entries) {
                    val key = existing.lowercase()
                    if (seen.add(key) && merged.size < MAX_STORED_QUERIES) {
                        merged.add(existing)
                    }
                }
                for (persisted in loaded) {
                    val key = persisted.lowercase()
                    if (seen.add(key) && merged.size < MAX_STORED_QUERIES) {
                        merged.add(persisted)
                    }
                }
                entries.clear()
                entries.addAll(merged)
                entries.toList()
            }
            _history.value = snapshot
        }
    }

    fun addQuery(query: String, context: Context? = null) {
        if (context != null) {
            ensurePrefs(context)
        }
        val normalized = query.trim()
        if (normalized.isEmpty()) return

        val (snapshot, serialized) = synchronized(lock) {
            entries.removeAll { it.equals(normalized, ignoreCase = true) }
            entries.add(0, normalized)
            while (entries.size > MAX_STORED_QUERIES) {
                entries.removeAt(entries.lastIndex)
            }
            entries.toList() to serializeEntriesLocked()
        }
        _history.value = snapshot
        persistJsonAsync(serialized)
    }

    fun removeQuery(query: String, context: Context? = null) {
        if (context != null) {
            ensurePrefs(context)
        }
        val normalized = query.trim()
        if (normalized.isEmpty()) return

        val result: Pair<List<String>, String>? = synchronized(lock) {
            val removed = entries.removeAll { it == normalized || it.equals(normalized, ignoreCase = true) }
            if (!removed) {
                null
            } else {
                entries.toList() to serializeEntriesLocked()
            }
        }
        if (result != null) {
            _history.value = result.first
            persistJsonAsync(result.second)
        }
    }

    fun clearAll(context: Context? = null) {
        if (context != null) {
            ensurePrefs(context)
        }
        synchronized(lock) {
            entries.clear()
        }
        _history.value = emptyList()
        persistJsonAsync("[]")
    }

    /**
     * Filters [currentHistory] against [input], ranking prefix matches first and
     * substring matches second while preserving most-recent-first order.
     */
    fun filterMatches(input: String, currentHistory: List<String> = _history.value): List<String> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return currentHistory
        val prefixMatches = ArrayList<String>()
        val containsMatches = ArrayList<String>()
        for (item in currentHistory) {
            if (item.startsWith(trimmed, ignoreCase = true)) {
                prefixMatches.add(item)
            } else if (item.contains(trimmed, ignoreCase = true)) {
                containsMatches.add(item)
            }
        }
        return prefixMatches + containsMatches
    }

    private fun ensurePrefs(context: Context): SharedPreferences {
        val existing = appPrefs
        if (existing != null) return existing
        val created = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = created
        return created
    }

    private fun serializeEntriesLocked(): String {
        val array = JSONArray()
        for (item in entries) {
            array.put(item)
        }
        return array.toString()
    }

    private fun parseJsonArray(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val parsed = ArrayList<String>(array.length().coerceAtMost(MAX_STORED_QUERIES))
            val seen = HashSet<String>()
            for (i in 0 until array.length()) {
                val item = array.optString(i, "").trim()
                if (item.isNotEmpty() && seen.add(item.lowercase())) {
                    parsed.add(item)
                    if (parsed.size >= MAX_STORED_QUERIES) break
                }
            }
            parsed
        }.getOrDefault(emptyList())
    }

    private fun persistJsonAsync(json: String) {
        val prefs = appPrefs ?: return
        ioScope.launch {
            runCatching {
                prefs.edit().putString(KEY_SEARCH_HISTORY_JSON, json).apply()
            }
        }
    }
}
