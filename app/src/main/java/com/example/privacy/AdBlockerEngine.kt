package com.example.privacy

import android.net.Uri
import android.webkit.WebResourceResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicInteger

/**
 * Layer 1 — Fast, thread-safe network request interception engine for universal ad,
 * tracker, analytics, telemetry, pop-up/redirect, and YouTube ad-endpoint blocking.
 *
 * Includes a zero-allocation fast-path bypass for `data:`, `blob:`, and static image/font/CSS
 * extensions (`.png`, `.jpg`, `.webp`, `.woff2`, `.css`, etc.) before running `Uri.parse`
 * or domain/substring matching.
 */
object AdBlockerEngine {

    private val adDomains: HashSet<String> = hashSetOf(
        // Core ad, tracker, telemetry & pop-up domains
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "criteo.net",
        "pubmatic.com",
        "rubiconproject.com",
        "adnxs.com",
        "scorecardresearch.com",
        "moatads.com",
        // Analytics, telemetry & attribution trackers
        "google-analytics.com",
        "ssl.google-analytics.com",
        "analytics.google.com",
        "googletagmanager.com",
        "googletagservices.com",
        "connect.facebook.net",
        "pixel.facebook.com",
        "an.facebook.com",
        "hotjar.com",
        "hotjar.io",
        "mixpanel.com",
        "amplitude.com",
        "segment.io",
        "segment.com",
        " branch.io".trim(),
        "appsflyer.com",
        "adjust.com",
        "flurry.com",
        "clarity.ms",
        "bat.bing.com",
        "quantserve.com",
        "chartbeat.net",
        "chartbeat.com",
        "fullstory.com",
        "mouseflow.com",
        "crazyegg.com",
        "luckyorange.com",
        "logrocket.io",
        "newrelic.com",
        "nr-data.net",
        "omtrdc.net",
        "demdex.net",
        "krxd.net",
        "bluekai.com",
        "crwdcntrl.net",
        "lotame.com",
        // Major ad networks, SSPs, DSPs & malicious pop-up/redirect domains
        "ads.youtube.com",
        "ad.doubleclick.net",
        "securepubads.g.doubleclick.net",
        "tpc.googlesyndication.com",
        "fundingchoicesmessages.google.com",
        "amazon-adsystem.com",
        "aax.amazon-adsystem.com",
        "casalemedia.com",
        "openx.net",
        "adsrvr.org",
        "bidswitch.net",
        "sharethrough.com",
        "indexww.com",
        "smartadserver.com",
        "yieldmo.com",
        "teads.tv",
        "spotxchange.com",
        "33across.com",
        "triplelift.com",
        "gumgum.com",
        "media.net",
        "mediavine.com",
        "adthrive.com",
        "revcontent.com",
        "mgid.com",
        "zedo.com",
        "adroll.com",
        "adcolony.com",
        "applovin.com",
        "inmobi.com",
        "vungle.com",
        "tapjoy.com",
        "unityads.unity3d.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "clickadu.com",
        "adsterra.com",
        "hilltopads.net",
        "trafficjunky.net",
        "juicyads.com",
        "popunder.net",
        "popmyads.com",
        "ero-advertising.com",
        "plugrush.com",
        "trafficfactory.biz",
        "bidvertiser.com",
        "adcash.com",
        "yllix.com",
        "revenuehits.com",
        "adf.ly",
        "shorte.st",
        "ouo.io",
        "bc.vc",
        "pushame.com",
        "pushengage.com",
        "richpush.co",
        "megapush.com",
        "evadav.com",
        "galaksion.com",
        "rollerads.com"
    )

    private val youtubeHosts: HashSet<String> = hashSetOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtube-nocookie.com",
        "www.youtube-nocookie.com"
    )

    private val youtubeAdPathSegments: List<String> = listOf(
        "/youtubei/v1/player/ad_break",
        "/get_midroll_info",
        "/pagead/interaction",
        "/api/stats/ads",
        "/pagead/",
        "/ptracking"
    )

    private val blockedCountAtomic = AtomicInteger(0)
    private val _blockedAdsCount = MutableStateFlow(0)
    val blockedAdsCount: StateFlow<Int> = _blockedAdsCount.asStateFlow()

    val ruleCount: Int
        get() = adDomains.size

    /**
     * Zero-allocation fast-path check for non-network schemes (`data:`, `blob:`, `about:`)
     * and static visual/font/style asset extensions (`.png`, `.jpg`, `.webp`, `.woff2`, `.css`, etc.)
     * so `shouldInterceptRequest` exits immediately.
     */
    fun isFastPathStaticOrDataAsset(url: String): Boolean {
        if (url.isEmpty()) return true
        if (url.startsWith("data:", ignoreCase = true) ||
            url.startsWith("blob:", ignoreCase = true) ||
            url.startsWith("about:", ignoreCase = true)
        ) {
            return true
        }

        // Locate end of path before any query '?' or fragment '#'
        val qIdx = url.indexOf('?')
        val hIdx = url.indexOf('#')
        val pathEnd = when {
            qIdx != -1 && hIdx != -1 -> minOf(qIdx, hIdx)
            qIdx != -1 -> qIdx
            hIdx != -1 -> hIdx
            else -> url.length
        }
        if (pathEnd < 5) return false

        // Compare common static extensions in-place using regionMatches (zero substring allocation)
        return hasExtensionAt(url, pathEnd, ".png") ||
            hasExtensionAt(url, pathEnd, ".jpg") ||
            hasExtensionAt(url, pathEnd, ".jpeg") ||
            hasExtensionAt(url, pathEnd, ".webp") ||
            hasExtensionAt(url, pathEnd, ".woff2") ||
            hasExtensionAt(url, pathEnd, ".woff") ||
            hasExtensionAt(url, pathEnd, ".ttf") ||
            hasExtensionAt(url, pathEnd, ".otf") ||
            hasExtensionAt(url, pathEnd, ".css") ||
            hasExtensionAt(url, pathEnd, ".svg") ||
            hasExtensionAt(url, pathEnd, ".ico")
    }

    private fun hasExtensionAt(url: String, pathEnd: Int, ext: String): Boolean {
        val len = ext.length
        if (pathEnd < len) return false
        return url.regionMatches(pathEnd - len, ext, 0, len, ignoreCase = true)
    }

    /**
     * Checks whether a request belongs to a high-priority YouTube stream, thumbnail, or player script
     * (`googlevideo.com`, `ytimg.com`, `ggpht.com`, `youtube.com/iframe_api`, `youtube.com/s/player/`,
     * or `youtube-nocookie.com/embed/`) that must never be blocked or delayed.
     */
    fun isYouTubeCriticalMediaOrPlayerAsset(requestUrl: String, host: String? = null): Boolean {
        val cleanHost = host?.lowercase()?.trimEnd('.')
        if (cleanHost != null) {
            if (cleanHost.endsWith("googlevideo.com") ||
                cleanHost.endsWith("ytimg.com") ||
                cleanHost.endsWith("ggpht.com")
            ) {
                return true
            }
        }
        return requestUrl.contains("googlevideo.com", ignoreCase = true) ||
            requestUrl.contains("ytimg.com", ignoreCase = true) ||
            requestUrl.contains("youtube.com/iframe_api", ignoreCase = true) ||
            requestUrl.contains("youtube.com/s/player/", ignoreCase = true) ||
            requestUrl.contains("youtube-nocookie.com/embed/", ignoreCase = true) ||
            requestUrl.contains("youtube.com/embed/", ignoreCase = true)
    }

    /**
     * Evaluates whether a WebView subresource request should be blocked.
     *
     * @return a short blocked label (host or `youtube:...` endpoint) when blocked, or `null` to allow.
     */
    fun shouldBlockRequest(
        requestUrl: String,
        isForMainFrame: Boolean
    ): String? {
        if (isForMainFrame) return null

        // Never block or delay YouTube player scripts, video chunks, or image/avatar CDNs
        if (isYouTubeCriticalMediaOrPlayerAsset(requestUrl)) {
            return null
        }

        // Fast-path return for data:, blob:, and static image/font/CSS assets
        if (isFastPathStaticOrDataAsset(requestUrl)) {
            return null
        }

        val uri = runCatching { Uri.parse(requestUrl) }.getOrNull() ?: return null
        val rawHost = uri.host?.lowercase()?.trimEnd('.') ?: return null
        if (rawHost.isEmpty()) return null

        if (isYouTubeCriticalMediaOrPlayerAsset(requestUrl, rawHost)) {
            return null
        }

        // Fast domain & subdomain lookup against the ad/tracker HashSet
        val matchedDomain = matchBlockedHost(rawHost)
        if (matchedDomain != null) {
            return matchedDomain
        }

        // Block Facebook tracking pixel path (`facebook.net/tr` or `facebook.com/tr`)
        if (rawHost == "facebook.net" || rawHost.endsWith(".facebook.net") ||
            rawHost == "facebook.com" || rawHost.endsWith(".facebook.com")
        ) {
            val path = uri.encodedPath?.lowercase().orEmpty()
            if (path == "/tr" || path.startsWith("/tr/")) {
                return "facebook.net/tr"
            }
        }

        // Block pure YouTube ad-telemetry/ping API paths on first-party YouTube hosts
        if (isYouTubeHost(rawHost)) {
            val path = uri.encodedPath?.lowercase().orEmpty()
            for (segment in youtubeAdPathSegments) {
                if (path.contains(segment)) {
                    val isJs = path.endsWith(".js") || requestUrl.contains(".js?", ignoreCase = true)
                    return if (isJs) "youtube:js:$segment" else "youtube:json:$segment"
                }
            }
        }

        return null
    }

    /**
     * Evaluates whether a candidate popup/window target URL belongs to a known ad or redirect host.
     */
    fun isBlockedPopupUrl(targetUrl: String?): Boolean {
        if (targetUrl.isNullOrBlank()) return true
        val uri = runCatching { Uri.parse(targetUrl) }.getOrNull() ?: return true
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return true
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return true
        return matchBlockedHost(host) != null
    }

    /**
     * Increments the thread-safe blocked ads counter and returns the new total.
     */
    fun recordBlockedAd(): Int {
        val updated = blockedCountAtomic.incrementAndGet()
        _blockedAdsCount.value = updated
        return updated
    }

    /**
     * Resets the session blocked-ads counter (e.g., on Shred Session).
     */
    fun resetSessionCounter() {
        blockedCountAtomic.set(0)
        _blockedAdsCount.value = 0
    }

    /**
     * Creates an immediate HTTP 200 OK response matching the expected type for intercepted ad requests:
     * - For YouTube `.js` ad URLs (`youtube:js:*`), returns `application/javascript` with `""`.
     * - For YouTube API ad ping endpoints (`youtube:json:*` or `youtube:*`), returns `application/json` with `"{}"`.
     * - For generic ad domains, returns an empty `text/plain` response.
     */
    fun createBlockedAdResponse(blockedLabel: String = ""): WebResourceResponse {
        if (blockedLabel.startsWith("youtube:js:")) {
            return createFastFailJsAdResponse()
        }
        if (blockedLabel.startsWith("youtube:")) {
            return createFastFailJsonAdResponse()
        }
        return createEmptyAdResponse()
    }

    fun createFastFailJsAdResponse(): WebResourceResponse {
        return WebResourceResponse(
            "application/javascript",
            "utf-8",
            200,
            "OK",
            emptyMap(),
            ByteArrayInputStream("".toByteArray())
        )
    }

    fun createFastFailJsonAdResponse(): WebResourceResponse {
        return WebResourceResponse(
            "application/json",
            "utf-8",
            200,
            "OK",
            emptyMap(),
            ByteArrayInputStream("{}".toByteArray())
        )
    }

    /**
     * Creates an empty HTTP 200 text/plain response for intercepted generic ad requests.
     */
    fun createEmptyAdResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            ByteArrayInputStream(ByteArray(0))
        )
    }

    private fun matchBlockedHost(host: String): String? {
        if (adDomains.contains(host)) return host
        var dotIdx = host.indexOf('.')
        while (dotIdx != -1 && dotIdx + 1 < host.length) {
            val parent = host.substring(dotIdx + 1)
            if (adDomains.contains(parent)) return parent
            dotIdx = host.indexOf('.', dotIdx + 1)
        }
        return null
    }

    private fun isYouTubeHost(host: String): Boolean {
        return youtubeHosts.contains(host) ||
            host.endsWith(".youtube.com") ||
            host.endsWith(".youtube-nocookie.com")
    }
}
