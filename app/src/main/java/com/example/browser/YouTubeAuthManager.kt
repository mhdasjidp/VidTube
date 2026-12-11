package com.example.browser

import android.content.Context
import android.content.SharedPreferences
import android.webkit.CookieManager
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

@Immutable
data class YouTubeAccountProfile(
    val displayName: String,
    val handle: String,
    val avatarUrl: String
)

@Immutable
data class YouTubeAuthState(
    val isSignedIn: Boolean = false,
    val profile: YouTubeAccountProfile? = null,
    val isFetchingProfile: Boolean = false,
    val isAccountCardVisible: Boolean = false,
    val isSignInWebViewVisible: Boolean = false
) {
    val avatarUrl: String
        get() = profile?.avatarUrl.orEmpty()
    val accountName: String
        get() = profile?.displayName.orEmpty()
    val accountTitle: String
        get() = profile?.displayName.orEmpty()
}

/**
 * 100% Optional Guest-First YouTube Account & `SAPISIDHASH` InnerTube Authentication Manager.
 *
 * - Never prompts or requires login on launch, browsing, search, playback, or reading comments.
 * - When signed out (Guest Mode), [buildAuthHeaders] returns an empty map (`emptyMap()`).
 * - When signed in via optional Google Sign-In, computes `SAPISIDHASH` from `CookieManager` cookies
 *   and fetches the user's YouTube profile asynchronously on [Dispatchers.IO].
 */
object YouTubeAuthManager {

    const val GOOGLE_YOUTUBE_SIGN_IN_URL =
        "https://accounts.google.com/ServiceLogin?service=youtube&uilel=3&passive=true&continue=https%3A%2F%2Fm.youtube.com%2F"

    /**
     * Clean modern Android Chrome User-Agent with `; wv` and `Version/4.0` removed so Google OAuth / ServiceLogin
     * never rejects the embedded sign-in WebView with `403 disallowed_useragent`.
     */
    const val CLEAN_CHROME_ANDROID_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    private const val ACCOUNT_MENU_ENDPOINT =
        "https://www.youtube.com/youtubei/v1/account/account_menu?prettyPrint=false"
    private const val YOUTUBE_ORIGIN = "https://www.youtube.com"
    private const val WEB_CLIENT_VERSION = "2.20241126.01.00"

    private const val PREFS_NAME = "vidtube_optional_auth_prefs"
    private const val KEY_DISPLAY_NAME = "profile_display_name"
    private const val KEY_HANDLE = "profile_handle"
    private const val KEY_AVATAR_URL = "profile_avatar_url"

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(YouTubeAuthState())
    val state: StateFlow<YouTubeAuthState> = _state.asStateFlow()

    fun sanitizeUserAgentForGoogleLogin(rawUserAgent: String?): String {
        if (rawUserAgent.isNullOrBlank()) return CLEAN_CHROME_ANDROID_USER_AGENT
        val cleaned = rawUserAgent
            .replace("; wv", "")
            .replace(" wv)", ")")
            .replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
            .trim()
        return if (cleaned.contains("Chrome/") && !cleaned.contains("wv")) {
            cleaned
        } else {
            CLEAN_CHROME_ANDROID_USER_AGENT
        }
    }

    fun initialize(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        refreshAuthState(fetchProfileIfSignedIn = true)
    }

    fun isSignedIn(): Boolean {
        return extractSessionTokens() != null
    }

    fun openAccountCard() {
        refreshAuthState(fetchProfileIfSignedIn = true)
        _state.value = _state.value.copy(isAccountCardVisible = true)
    }

    fun closeAccountCard() {
        _state.value = _state.value.copy(isAccountCardVisible = false)
    }

    fun startOptionalSignInFlow() {
        _state.value = _state.value.copy(
            isAccountCardVisible = false,
            isSignInWebViewVisible = true
        )
    }

    fun cancelOptionalSignInFlow() {
        _state.value = _state.value.copy(isSignInWebViewVisible = false)
        refreshAuthState(fetchProfileIfSignedIn = false)
    }

    fun onSignInSuccessDetected(onComplete: () -> Unit = {}) {
        runCatching { CookieManager.getInstance().flush() }
        _state.value = _state.value.copy(
            isSignInWebViewVisible = false,
            isAccountCardVisible = false
        )
        refreshAuthState(fetchProfileIfSignedIn = true)
        YouTubeFeedRepository.clearCache()
        onComplete()
    }

    /**
     * Checks `CookieManager` for valid YouTube session cookies (`SAPISID` / `__Secure-3PAPISID` / `__Secure-1PAPISID`
     * alongside `SID` / `__Secure-3PSID` / `__Secure-1PSID`).
     * When signed out (Guest Mode), returns `emptyMap()`.
     */
    fun buildAuthHeaders(): Map<String, String> {
        val tokens = extractSessionTokens() ?: return emptyMap()
        val epochSeconds = System.currentTimeMillis() / 1000L
        val hashInput = "$epochSeconds ${tokens.sapisid} $YOUTUBE_ORIGIN"
        val sha1Hex = sha1LowerHex(hashInput)
        if (sha1Hex.isEmpty()) return emptyMap()

        return mapOf(
            "Cookie" to tokens.fullCookieHeader,
            "Authorization" to "SAPISIDHASH ${epochSeconds}_$sha1Hex",
            "Origin" to YOUTUBE_ORIGIN,
            "X-Origin" to YOUTUBE_ORIGIN,
            "X-Goog-AuthUser" to "0",
            "X-Youtube-Client-Name" to "1"
        )
    }

    fun refreshAuthState(fetchProfileIfSignedIn: Boolean = true) {
        val signedIn = isSignedIn()
        if (!signedIn) {
            _state.value = _state.value.copy(
                isSignedIn = false,
                profile = null,
                isFetchingProfile = false
            )
            return
        }

        val cachedProfile = loadCachedProfile()
        _state.value = _state.value.copy(
            isSignedIn = true,
            profile = _state.value.profile ?: cachedProfile
        )

        if (fetchProfileIfSignedIn && !_state.value.isFetchingProfile) {
            scope.launch {
                fetchAccountProfileAsync()
            }
        }
    }

    /**
     * If an authenticated InnerTube request fails due to an expired or revoked cookie,
     * gracefully falls back to Guest Mode without crashing or looping.
     */
    fun handleExpiredSessionFallbackToGuest() {
        clearYouTubeAuthCookiesInternal()
        _state.value = _state.value.copy(
            isSignedIn = false,
            profile = null,
            isFetchingProfile = false
        )
    }

    fun signOut(onSignedOut: () -> Unit = {}) {
        clearYouTubeAuthCookiesInternal()
        prefs?.edit()?.clear()?.apply()
        _state.value = YouTubeAuthState(
            isSignedIn = false,
            profile = null,
            isFetchingProfile = false,
            isAccountCardVisible = false,
            isSignInWebViewVisible = false
        )
        YouTubeFeedRepository.clearCache()
        onSignedOut()
    }

    private suspend fun fetchAccountProfileAsync() {
        if (!isSignedIn()) return
        _state.value = _state.value.copy(isFetchingProfile = true)

        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val authHeaders = buildAuthHeaders()
                if (authHeaders.isEmpty()) return@runCatching null

                val country = Locale.getDefault().country.takeIf { it.length == 2 } ?: "US"
                val payload = JSONObject().apply {
                    put(
                        "context",
                        JSONObject().apply {
                            put(
                                "client",
                                JSONObject().apply {
                                    put("clientName", "WEB")
                                    put("clientVersion", WEB_CLIENT_VERSION)
                                    put("hl", "en")
                                    put("gl", country)
                                }
                            )
                        }
                    )
                }

                val requestBuilder = Request.Builder()
                    .url(ACCOUNT_MENU_ENDPOINT)
                    .header(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                    )
                    .header("Content-Type", "application/json")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .header("X-YouTube-Client-Version", WEB_CLIENT_VERSION)
                    .header("Referer", "https://www.youtube.com/")
                    .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))

                authHeaders.forEach { (k, v) ->
                    requestBuilder.header(k, v)
                }

                httpClient.newCall(requestBuilder.build()).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val raw = response.body?.string().orEmpty()
                    if (raw.isBlank()) return@use null
                    parseAccountProfileFromJson(JSONObject(raw))
                }
            }.getOrNull()
        }

        val currentSignedIn = isSignedIn()
        if (!currentSignedIn) {
            _state.value = _state.value.copy(
                isSignedIn = false,
                profile = null,
                isFetchingProfile = false
            )
            return
        }

        val resolvedProfile = fetched
            ?: _state.value.profile
            ?: loadCachedProfile()
            ?: YouTubeAccountProfile(
                displayName = "YouTube Account",
                handle = "Signed in",
                avatarUrl = ""
            )

        if (fetched != null) {
            saveCachedProfile(fetched)
        }

        _state.value = _state.value.copy(
            isSignedIn = true,
            profile = resolvedProfile,
            isFetchingProfile = false
        )
    }

    private fun parseAccountProfileFromJson(root: JSONObject): YouTubeAccountProfile? {
        var displayName = ""
        var handle = ""
        var avatarUrl = ""

        fun walk(node: Any?, depth: Int) {
            if (node == null || depth > 22 || (displayName.isNotBlank() && avatarUrl.isNotBlank())) return
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("activeAccountHeaderRenderer")?.let { header ->
                        if (displayName.isBlank()) {
                            displayName = extractSimpleOrRunsText(header.optJSONObject("accountName")).trim()
                        }
                        if (handle.isBlank()) {
                            handle = extractSimpleOrRunsText(header.optJSONObject("channelHandle"))
                                .ifBlank { extractSimpleOrRunsText(header.optJSONObject("email")) }
                                .trim()
                        }
                        if (avatarUrl.isBlank()) {
                            val thumbs = header.optJSONObject("accountPhoto")?.optJSONArray("thumbnails")
                            if (thumbs != null && thumbs.length() > 0) {
                                avatarUrl = thumbs.optJSONObject(thumbs.length() - 1)?.optString("url").orEmpty()
                            }
                        }
                    }

                    node.optJSONObject("accountItemRenderer")?.let { item ->
                        if (displayName.isBlank()) {
                            displayName = extractSimpleOrRunsText(item.optJSONObject("accountName")).trim()
                        }
                        if (handle.isBlank()) {
                            handle = extractSimpleOrRunsText(item.optJSONObject("channelHandle"))
                                .ifBlank { extractSimpleOrRunsText(item.optJSONObject("accountByline")) }
                                .trim()
                        }
                        if (avatarUrl.isBlank()) {
                            val thumbs = item.optJSONObject("accountPhoto")?.optJSONArray("thumbnails")
                            if (thumbs != null && thumbs.length() > 0) {
                                avatarUrl = thumbs.optJSONObject(thumbs.length() - 1)?.optString("url").orEmpty()
                            }
                        }
                    }

                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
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
        if (displayName.isBlank()) return null
        val cleanAvatar = if (avatarUrl.startsWith("//")) "https:$avatarUrl" else avatarUrl
        return YouTubeAccountProfile(
            displayName = displayName,
            handle = handle.ifBlank { "YouTube Member" },
            avatarUrl = cleanAvatar
        )
    }

    private fun extractSimpleOrRunsText(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText")
        if (simple.isNotBlank()) return simple
        val runs = obj.optJSONArray("runs")
        if (runs != null && runs.length() > 0) {
            val sb = StringBuilder()
            for (i in 0 until runs.length()) {
                sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
            }
            return sb.toString()
        }
        return ""
    }

    private data class SessionTokens(
        val sapisid: String,
        val fullCookieHeader: String
    )

    private fun extractSessionTokens(): SessionTokens? {
        return runCatching {
            val cm = CookieManager.getInstance()
            val primaryCookies = cm.getCookie("https://www.youtube.com").orEmpty()
            val mobileCookies = cm.getCookie("https://m.youtube.com").orEmpty()
            val rawCookieString = when {
                primaryCookies.isNotBlank() && mobileCookies.isNotBlank() && primaryCookies != mobileCookies ->
                    "$primaryCookies; $mobileCookies"
                primaryCookies.isNotBlank() -> primaryCookies
                else -> mobileCookies
            }.trim()

            if (rawCookieString.isBlank()) return null

            val map = LinkedHashMap<String, String>()
            rawCookieString.split(";").forEach { pair ->
                val idx = pair.indexOf('=')
                if (idx > 0) {
                    val key = pair.substring(0, idx).trim()
                    val value = pair.substring(idx + 1).trim()
                    if (key.isNotEmpty() && value.isNotEmpty()) {
                        map[key] = value
                    }
                }
            }

            val sapisid = map["SAPISID"]
                ?: map["__Secure-3PAPISID"]
                ?: map["__Secure-1PAPISID"]
            val sid = map["SID"]
                ?: map["__Secure-3PSID"]
                ?: map["__Secure-1PSID"]

            if (sapisid.isNullOrBlank() || sid.isNullOrBlank()) {
                return null
            }

            val mergedCookieHeader = map.entries.joinToString("; ") { "${it.key}=${it.value}" }
            SessionTokens(
                sapisid = sapisid,
                fullCookieHeader = mergedCookieHeader
            )
        }.getOrNull()
    }

    private fun clearYouTubeAuthCookiesInternal() {
        runCatching {
            val cm = CookieManager.getInstance()
            val authCookieNames = listOf(
                "SAPISID",
                "__Secure-3PAPISID",
                "__Secure-1PAPISID",
                "APISID",
                "SID",
                "__Secure-3PSID",
                "__Secure-1PSID",
                "HSID",
                "SSID",
                "LOGIN_INFO",
                "SIDCC",
                "__Secure-1PSIDCC",
                "__Secure-3PSIDCC"
            )
            val urlsAndDomains = listOf(
                "https://www.youtube.com" to ".youtube.com",
                "https://www.youtube.com" to "www.youtube.com",
                "https://m.youtube.com" to ".youtube.com",
                "https://m.youtube.com" to "m.youtube.com",
                "https://accounts.google.com" to ".google.com",
                "https://accounts.google.com" to "accounts.google.com",
                "https://www.google.com" to ".google.com"
            )
            for ((url, domain) in urlsAndDomains) {
                for (cookieName in authCookieNames) {
                    cm.setCookie(
                        url,
                        "$cookieName=; Path=/; Domain=$domain; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT"
                    )
                    cm.setCookie(
                        url,
                        "$cookieName=; Path=/; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT"
                    )
                }
            }
            if (extractSessionTokens() != null) {
                cm.removeAllCookies(null)
            }
            cm.flush()
        }
    }

    private fun loadCachedProfile(): YouTubeAccountProfile? {
        val sp = prefs ?: return null
        val name = sp.getString(KEY_DISPLAY_NAME, null).orEmpty().trim()
        if (name.isBlank()) return null
        val handle = sp.getString(KEY_HANDLE, null).orEmpty().trim()
        val avatar = sp.getString(KEY_AVATAR_URL, null).orEmpty().trim()
        return YouTubeAccountProfile(
            displayName = name,
            handle = handle,
            avatarUrl = avatar
        )
    }

    private fun saveCachedProfile(profile: YouTubeAccountProfile) {
        prefs?.edit()
            ?.putString(KEY_DISPLAY_NAME, profile.displayName)
            ?.putString(KEY_HANDLE, profile.handle)
            ?.putString(KEY_AVATAR_URL, profile.avatarUrl)
            ?.apply()
    }

    private fun sha1LowerHex(input: String): String {
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-1")
            val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                sb.append(String.format(Locale.US, "%02x", b))
            }
            sb.toString()
        }.getOrDefault("")
    }
}
