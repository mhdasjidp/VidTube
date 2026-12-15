package com.example.browser

import java.util.Locale
import okhttp3.OkHttpClient
import org.json.JSONObject

/**
 * Shared network & lightweight parsing utilities for VidTube repositories.
 * Holds a single base [OkHttpClient] so all derived per-caller clients reuse one
 * shared connection pool and dispatcher thread pool without duplicating sockets.
 */
object VidTubeNetworkShared {

    val baseHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder().build()
    }

    /**
     * Extracts plain text from a YouTube InnerTube JSON object supporting both
     * `simpleText` and `runs[].text`.
     */
    fun extractSimpleOrRunsText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText", "").trim()
        if (simple.isNotEmpty()) return simple
        val runs = obj.optJSONArray("runs") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text", "").orEmpty())
        }
        return sb.toString().trim()
    }

    /**
     * Formats large counts compactly (e.g., `1.2K`, `3.4M`, `1B`).
     */
    fun formatCompactCount(count: Long, zeroFallback: String = "0"): String {
        if (count <= 0L) return zeroFallback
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
}

/**
 * Resolves a video card thumbnail URL based on the user's HD Thumbnails preference.
 *
 * - When [hdEnabled] is `false` (default), preserves the lightweight standard thumbnail URL
 *   (falling back to `hqdefault.jpg` if [rawUrl] is blank) for fast loading and low data usage.
 * - When [hdEnabled] is `true`, resolves to `hq720.jpg` (1280x720, borderless 16:9) whenever
 *   a valid [videoId] is available. Callers should fall back to `hqdefault.jpg` if an older
 *   video lacks `hq720.jpg`.
 */
fun resolveThumbnailUrl(videoId: String, rawUrl: String, hdEnabled: Boolean): String {
    val cleanId = videoId.trim()
    val cleanRaw = rawUrl.trim()
    if (hdEnabled && cleanId.isNotEmpty()) {
        return "https://i.ytimg.com/vi/$cleanId/hq720.jpg"
    }
    return cleanRaw.ifBlank {
        if (cleanId.isNotEmpty()) "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg" else ""
    }
}

