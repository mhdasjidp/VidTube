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
data class SavedYouTubeAccount(
    val id: String,
    val profile: YouTubeAccountProfile,
    val youtubeCookies: String,
    val mobileYoutubeCookies: String = "",
    val musicYoutubeCookies: String = "",
    val googleCookies: String = "",
    val lastUsedMs: Long = System.currentTimeMillis()
)

@Immutable
data class YouTubeAuthState(
    val isSignedIn: Boolean = false,
    val profile: YouTubeAccountProfile? = null,
    val isFetchingProfile: Boolean = false,
    val isAccountCardVisible: Boolean = false,
    val isSignInWebViewVisible: Boolean = false,
    val savedAccounts: List<SavedYouTubeAccount> = emptyList(),
    val activeAccountId: String? = null,
    val isAddingAnotherAccount: Boolean = false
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
    private const val KEY_SAVED_ACCOUNTS_JSON = "saved_accounts_json_v1"
    private const val KEY_ACTIVE_ACCOUNT_ID = "active_account_id_v1"

    private var previousAccountIdBeforeAdd: String? = null

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val httpClient: OkHttpClient = VidTubeNetworkShared.baseHttpClient.newBuilder()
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
        val saved = loadSavedAccounts()
        val savedActiveId = prefs?.getString(KEY_ACTIVE_ACCOUNT_ID, null)?.takeIf { id ->
            saved.any { it.id == id }
        }
        _state.value = _state.value.copy(
            savedAccounts = saved,
            activeAccountId = savedActiveId
        )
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
        previousAccountIdBeforeAdd = null
        _state.value = _state.value.copy(
            isAccountCardVisible = false,
            isSignInWebViewVisible = true,
            isAddingAnotherAccount = false
        )
    }

    /**
     * Saves the active account's current cookies, clears the active WebView cookie jar,
     * and opens Google Sign-In so the user can add another Google account without losing the first one.
     */
    fun startAddAnotherAccountFlow() {
        if (isSignedIn()) {
            persistCurrentSessionAsSavedAccount(
                profileOverride = _state.value.profile ?: loadCachedProfile(),
                preferredId = _state.value.activeAccountId
            )
            previousAccountIdBeforeAdd = _state.value.activeAccountId
            clearYouTubeAuthCookiesInternal()
            clearCachedProfileOnly()
        } else {
            previousAccountIdBeforeAdd = null
        }
        _state.value = _state.value.copy(
            isAccountCardVisible = false,
            isSignInWebViewVisible = true,
            isAddingAnotherAccount = true
        )
    }

    fun cancelOptionalSignInFlow() {
        val restoreId = if (_state.value.isAddingAnotherAccount) previousAccountIdBeforeAdd else null
        previousAccountIdBeforeAdd = null
        if (!restoreId.isNullOrBlank()) {
            val prevAccount = _state.value.savedAccounts.firstOrNull { it.id == restoreId }
            if (prevAccount != null) {
                restoreSavedAccountCookiesInternal(prevAccount)
                _state.value = _state.value.copy(
                    isSignedIn = true,
                    profile = prevAccount.profile,
                    activeAccountId = prevAccount.id,
                    isSignInWebViewVisible = false,
                    isAddingAnotherAccount = false
                )
                return
            }
        }
        _state.value = _state.value.copy(
            isSignInWebViewVisible = false,
            isAddingAnotherAccount = false
        )
        refreshAuthState(fetchProfileIfSignedIn = false)
    }

    fun onSignInSuccessDetected(onComplete: () -> Unit = {}) {
        runCatching { CookieManager.getInstance().flush() }
        val wasAddingAnother = _state.value.isAddingAnotherAccount
        previousAccountIdBeforeAdd = null
        val newAccountId = if (wasAddingAnother) {
            "acct_${System.currentTimeMillis()}"
        } else {
            _state.value.activeAccountId ?: "acct_${System.currentTimeMillis()}"
        }
        _state.value = _state.value.copy(
            isSignInWebViewVisible = false,
            isAccountCardVisible = false,
            isAddingAnotherAccount = false,
            profile = if (wasAddingAnother) null else _state.value.profile,
            activeAccountId = newAccountId
        )
        persistCurrentSessionAsSavedAccount(
            profileOverride = if (wasAddingAnother) {
                YouTubeAccountProfile(
                    displayName = "YouTube Account",
                    handle = "Signed in",
                    avatarUrl = ""
                )
            } else {
                _state.value.profile ?: loadCachedProfile()
            },
            preferredId = newAccountId
        )
        refreshAuthState(fetchProfileIfSignedIn = true)
        YouTubeFeedRepository.clearCache()
        YouTubeChannelRepository.clearCache()
        onComplete()
    }

    /**
     * Instantly switches the active YouTube session to a previously saved Google account.
     */
    fun switchToAccount(
        accountId: String,
        onSwitched: (YouTubeAccountProfile) -> Unit = {}
    ) {
        val current = _state.value
        val target = current.savedAccounts.firstOrNull { it.id == accountId } ?: return
        if (current.isSignedIn && current.activeAccountId == accountId) {
            closeAccountCard()
            return
        }
        // Snapshot the outgoing account's latest cookies before swapping jars
        if (isSignedIn() && !current.activeAccountId.isNullOrBlank()) {
            persistCurrentSessionAsSavedAccount(
                profileOverride = current.profile,
                preferredId = current.activeAccountId
            )
        }
        restoreSavedAccountCookiesInternal(target)
        saveCachedProfile(target.profile)
        val updatedList = _state.value.savedAccounts.map {
            if (it.id == target.id) it.copy(lastUsedMs = System.currentTimeMillis()) else it
        }
        saveSavedAccounts(updatedList, activeId = target.id)
        _state.value = _state.value.copy(
            isSignedIn = true,
            profile = target.profile,
            activeAccountId = target.id,
            savedAccounts = updatedList,
            isAccountCardVisible = false,
            isSignInWebViewVisible = false,
            isAddingAnotherAccount = false
        )
        YouTubeFeedRepository.clearCache()
        YouTubeChannelRepository.clearCache()
        refreshAuthState(fetchProfileIfSignedIn = true)
        onSwitched(target.profile)
    }

    fun removeSavedAccount(
        accountId: String,
        onActiveAccountRemoved: () -> Unit = {}
    ) {
        val wasActive = _state.value.activeAccountId == accountId
        val remaining = _state.value.savedAccounts.filterNot { it.id == accountId }
        if (wasActive) {
            clearYouTubeAuthCookiesInternal()
            clearCachedProfileOnly()
            saveSavedAccounts(remaining, activeId = null)
            _state.value = _state.value.copy(
                isSignedIn = false,
                profile = null,
                activeAccountId = null,
                savedAccounts = remaining,
                isFetchingProfile = false,
                isAccountCardVisible = false,
                isSignInWebViewVisible = false
            )
            YouTubeFeedRepository.clearCache()
            YouTubeChannelRepository.clearCache()
            onActiveAccountRemoved()
        } else {
            saveSavedAccounts(remaining, activeId = _state.value.activeAccountId)
            _state.value = _state.value.copy(savedAccounts = remaining)
        }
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
        val activeId = _state.value.activeAccountId
        val remaining = if (!activeId.isNullOrBlank()) {
            _state.value.savedAccounts.filterNot { it.id == activeId }
        } else {
            _state.value.savedAccounts
        }
        clearYouTubeAuthCookiesInternal()
        clearCachedProfileOnly()
        saveSavedAccounts(remaining, activeId = null)
        _state.value = YouTubeAuthState(
            isSignedIn = false,
            profile = null,
            isFetchingProfile = false,
            isAccountCardVisible = false,
            isSignInWebViewVisible = false,
            savedAccounts = remaining,
            activeAccountId = null
        )
        YouTubeFeedRepository.clearCache()
        YouTubeChannelRepository.clearCache()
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
        persistCurrentSessionAsSavedAccount(
            profileOverride = resolvedProfile,
            preferredId = _state.value.activeAccountId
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
                            displayName = VidTubeNetworkShared.extractSimpleOrRunsText(header.optJSONObject("accountName"))
                        }
                        if (handle.isBlank()) {
                            handle = VidTubeNetworkShared.extractSimpleOrRunsText(header.optJSONObject("channelHandle"))
                                .ifBlank { VidTubeNetworkShared.extractSimpleOrRunsText(header.optJSONObject("email")) }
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
                            displayName = VidTubeNetworkShared.extractSimpleOrRunsText(item.optJSONObject("accountName"))
                        }
                        if (handle.isBlank()) {
                            handle = VidTubeNetworkShared.extractSimpleOrRunsText(item.optJSONObject("channelHandle"))
                                .ifBlank { VidTubeNetworkShared.extractSimpleOrRunsText(item.optJSONObject("accountByline")) }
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
    private fun clearCachedProfileOnly() {
        prefs?.edit()
            ?.remove(KEY_DISPLAY_NAME)
            ?.remove(KEY_HANDLE)
            ?.remove(KEY_AVATAR_URL)
            ?.apply()
    }

    private fun persistCurrentSessionAsSavedAccount(
        profileOverride: YouTubeAccountProfile?,
        preferredId: String?
    ) {
        val cm = runCatching { CookieManager.getInstance() }.getOrNull() ?: return
        val ytCookies = runCatching { cm.getCookie("https://www.youtube.com").orEmpty() }.getOrDefault("")
        val mYtCookies = runCatching { cm.getCookie("https://m.youtube.com").orEmpty() }.getOrDefault("")
        val musicCookies = runCatching { cm.getCookie("https://music.youtube.com").orEmpty() }.getOrDefault("")
        val googleCookies = runCatching { cm.getCookie("https://accounts.google.com").orEmpty() }.getOrDefault("")
        if (ytCookies.isBlank() && mYtCookies.isBlank()) return

        val resolvedProfile = profileOverride
            ?: _state.value.profile
            ?: loadCachedProfile()
            ?: YouTubeAccountProfile(
                displayName = "YouTube Account",
                handle = "Signed in",
                avatarUrl = ""
            )

        val normalizedHandle = resolvedProfile.handle.trim().lowercase(Locale.US)
        val hasRealHandle = normalizedHandle.isNotBlank() &&
            normalizedHandle != "signed in" &&
            normalizedHandle != "youtube member"

        val existingList = _state.value.savedAccounts.ifEmpty { loadSavedAccounts() }.toMutableList()

        val matchedIndex = existingList.indexOfFirst { acct ->
            (hasRealHandle && acct.profile.handle.trim().lowercase(Locale.US) == normalizedHandle) ||
                (!preferredId.isNullOrBlank() && acct.id == preferredId)
        }

        val finalId = if (matchedIndex >= 0) {
            existingList[matchedIndex].id
        } else {
            preferredId?.takeIf { it.isNotBlank() } ?: "acct_${System.currentTimeMillis()}"
        }

        val updatedAccount = SavedYouTubeAccount(
            id = finalId,
            profile = resolvedProfile,
            youtubeCookies = ytCookies,
            mobileYoutubeCookies = mYtCookies,
            musicYoutubeCookies = musicCookies,
            googleCookies = googleCookies,
            lastUsedMs = System.currentTimeMillis()
        )

        if (matchedIndex >= 0) {
            existingList[matchedIndex] = updatedAccount
        } else {
            existingList.add(0, updatedAccount)
        }

        // Deduplicate by real handle if an earlier temp entry matched after profile fetch
        val deduped = existingList
            .filterNot { it.id != finalId && hasRealHandle && it.profile.handle.trim().lowercase(Locale.US) == normalizedHandle }
            .sortedByDescending { it.lastUsedMs }

        saveSavedAccounts(deduped, activeId = finalId)
        _state.value = _state.value.copy(
            savedAccounts = deduped,
            activeAccountId = finalId
        )
    }

    private fun restoreSavedAccountCookiesInternal(account: SavedYouTubeAccount) {
        runCatching {
            val cm = CookieManager.getInstance()
            clearYouTubeAuthCookiesInternal()
            restoreCookieString(cm, "https://www.youtube.com", ".youtube.com", account.youtubeCookies)
            restoreCookieString(cm, "https://m.youtube.com", ".youtube.com", account.mobileYoutubeCookies.ifBlank { account.youtubeCookies })
            restoreCookieString(cm, "https://music.youtube.com", ".youtube.com", account.musicYoutubeCookies.ifBlank { account.youtubeCookies })
            if (account.googleCookies.isNotBlank()) {
                restoreCookieString(cm, "https://accounts.google.com", ".google.com", account.googleCookies)
            }
            cm.flush()
        }
    }

    private fun restoreCookieString(
        cm: CookieManager,
        url: String,
        domain: String,
        rawCookies: String
    ) {
        if (rawCookies.isBlank()) return
        rawCookies.split(';').forEach { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) return@forEach
            val name = pair.substring(0, idx).trim()
            val value = pair.substring(idx + 1).trim()
            if (name.isEmpty() || value.isEmpty()) return@forEach
            val cookieLine = when {
                name.startsWith("__Host-") -> "$name=$value; Path=/; Secure"
                name.startsWith("__Secure-") -> "$name=$value; Path=/; Domain=$domain; Secure"
                else -> "$name=$value; Path=/; Domain=$domain"
            }
            cm.setCookie(url, cookieLine)
        }
    }

    private fun loadSavedAccounts(): List<SavedYouTubeAccount> {
        val raw = prefs?.getString(KEY_SAVED_ACCOUNTS_JSON, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val list = ArrayList<SavedYouTubeAccount>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val yt = obj.optString("youtubeCookies")
                if (id.isEmpty() || yt.isBlank()) continue
                list.add(
                    SavedYouTubeAccount(
                        id = id,
                        profile = YouTubeAccountProfile(
                            displayName = obj.optString("displayName").ifBlank { "YouTube Account" },
                            handle = obj.optString("handle").ifBlank { "Signed in" },
                            avatarUrl = obj.optString("avatarUrl")
                        ),
                        youtubeCookies = yt,
                        mobileYoutubeCookies = obj.optString("mobileYoutubeCookies"),
                        musicYoutubeCookies = obj.optString("musicYoutubeCookies"),
                        googleCookies = obj.optString("googleCookies"),
                        lastUsedMs = obj.optLong("lastUsedMs", 0L)
                    )
                )
            }
            list.sortedByDescending { it.lastUsedMs }
        }.getOrDefault(emptyList())
    }

    private fun saveSavedAccounts(accounts: List<SavedYouTubeAccount>, activeId: String?) {
        val arr = JSONArray()
        accounts.forEach { acct ->
            arr.put(
                JSONObject().apply {
                    put("id", acct.id)
                    put("displayName", acct.profile.displayName)
                    put("handle", acct.profile.handle)
                    put("avatarUrl", acct.profile.avatarUrl)
                    put("youtubeCookies", acct.youtubeCookies)
                    put("mobileYoutubeCookies", acct.mobileYoutubeCookies)
                    put("musicYoutubeCookies", acct.musicYoutubeCookies)
                    put("googleCookies", acct.googleCookies)
                    put("lastUsedMs", acct.lastUsedMs)
                }
            )
        }
        prefs?.edit()
            ?.putString(KEY_SAVED_ACCOUNTS_JSON, arr.toString())
            ?.apply {
                if (activeId.isNullOrBlank()) remove(KEY_ACTIVE_ACCOUNT_ID)
                else putString(KEY_ACTIVE_ACCOUNT_ID, activeId)
            }
            ?.apply()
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
