package com.example.privacy

/**
 * Layer 2 — Bulletproof Pre-Parse YouTube Manifest Stripping & MSE-Safe Instant Fallback Ad Skipper.
 *
 * Architecture:
 * 1. Registered synchronously via `WebViewCompat.addDocumentStartJavaScript(webView, script, setOf("*"))`
 *    immediately upon `BackgroundAwareWebView` creation (before any `loadUrl`), with a fast hostname
 *    guard on line 1 (`if (!/(^|\.)youtube\.com$/i.test(location.hostname)) return;`) so Android WebView
 *    never misses `m.youtube.com` or `www.youtube.com`.
 * 2. Unregisters YouTube Service Workers (`navigator.serviceWorker.getRegistrations()`) so cached
 *    `sw.js` cannot bypass page-level `fetch`/`XHR` hooks.
 * 3. Deep targeted `stripAds(obj)` recursively removes `adPlacements`, `playerAds`, `adSlots`,
 *    `adBreakParams`, and `adBreakHeartbeatParams` on `obj`, `obj.playerResponse`, and `obj.response`
 *    (depth-limited to avoid main-thread lag).
 * 4. Rewrites `window.fetch` responses for `/youtubei/v1/player`, `/youtubei/v1/next`, and
 *    `/youtubei/v1/reel/reel_watch_sequence` with `content-encoding` and `content-length` stripped
 *    from `Headers` so Chromium never rejects the modified JSON payload.
 * 5. Tags `XMLHttpRequest.prototype.open` for `/youtubei/v1/player` and `/youtubei/v1/next`,
 *    overriding `responseText` and `response` getters on those tagged instances.
 * 6. MSE-safe event-driven fallback skipper that seeks to `video.duration - 0.1` when
 *    `Number.isFinite(video.duration) && video.duration > 0.2` and calls `video.play().catch(() => {})`.
 */
object YouTubeAdShield {

    val YOUTUBE_ORIGIN_RULES: Set<String> = setOf("*")

    fun buildEarlyPlayerStripScript(blockAdsAndVideoAds: Boolean): String {
        if (!blockAdsAndVideoAds) return ""
        return DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT
    }

    fun buildShieldScript(
        blockAdsAndVideoAds: Boolean,
        blockCookieBanners: Boolean
    ): String {
        if (!blockAdsAndVideoAds && !blockCookieBanners) return ""
        return AD_SHIELD_SCRIPT
    }

    /**
     * Synchronous pre-parse script registered via `WebViewCompat.addDocumentStartJavaScript(webView, script, setOf("*"))`
     * before any `loadUrl` call (with `onPageStarted` fallback only if `DOCUMENT_START_JAVASCRIPT` is unsupported).
     */
    val DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT: String = """
        (function() {
            if (!/(^|\.)(youtube\.com|youtube-nocookie\.com)$/i.test(location.hostname)) return;
            try {
                if (typeof window.__bravoUserPaused !== 'boolean') {
                    window.__bravoUserPaused = false;
                }
                if (typeof window.__vidtubeUserPaused !== 'boolean') {
                    window.__vidtubeUserPaused = false;
                }
                if (typeof window.__bravoInternalAllowPause !== 'boolean') {
                    window.__bravoInternalAllowPause = false;
                }
                if (!Array.isArray(window.__bravoRecoveryHits)) {
                    window.__bravoRecoveryHits = [];
                }
                if (!Array.isArray(window.__vidtubeResumeTimers)) {
                    window.__vidtubeResumeTimers = [];
                }
                if (typeof window.__vidtubeResumeGuardUntil !== 'number') {
                    window.__vidtubeResumeGuardUntil = 0;
                }
                if (typeof window.__vidtubeMaxAudioEnabled !== 'boolean') {
                    window.__vidtubeMaxAudioEnabled = true;
                }
                if (typeof window.__vidtubeCaptionsEnabled !== 'boolean') {
                    window.__vidtubeCaptionsEnabled = false;
                }
                if (typeof window.__vidtubeSelectedTrack === 'undefined') {
                    window.__vidtubeSelectedTrack = null;
                }
                if (!Array.isArray(window.__vidtubeCaptionTracks)) {
                    window.__vidtubeCaptionTracks = [];
                }
                if (!Array.isArray(window.__vidtubeCaptionRetryTimers)) {
                    window.__vidtubeCaptionRetryTimers = [];
                }
                if (typeof window.__vidtubePendingCaptionApply !== 'boolean') {
                    window.__vidtubePendingCaptionApply = false;
                }
                if (typeof window.__vidtubeFirstPlayingCaptionEnforced !== 'boolean') {
                    window.__vidtubeFirstPlayingCaptionEnforced = false;
                }
                if (typeof window.__vidtubePreferredQuality !== 'string' || !window.__vidtubePreferredQuality || window.__vidtubePreferredQuality === 'null') {
                    window.__vidtubePreferredQuality = 'medium';
                }
                if (typeof window.__vidtubeTargetQuality !== 'string' || !window.__vidtubeTargetQuality || window.__vidtubeTargetQuality === 'null') {
                    window.__vidtubeTargetQuality = window.__vidtubePreferredQuality;
                }
                if (typeof window.__bravoPreferredQuality !== 'string' || !window.__bravoPreferredQuality || window.__bravoPreferredQuality === 'null') {
                    window.__bravoPreferredQuality = window.__vidtubePreferredQuality;
                }
                if (typeof window.__vidtubeInnerQualityEnforceVid !== 'string') {
                    window.__vidtubeInnerQualityEnforceVid = '';
                }
                if (typeof window.__vidtubeInnerQualityEnforceCount !== 'number') {
                    window.__vidtubeInnerQualityEnforceCount = 0;
                }
                try {
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.isMaxAudioQualityEnabled === 'function') {
                        window.__vidtubeMaxAudioEnabled = !!window.BravoPlayerBridge.isMaxAudioQualityEnabled();
                    }
                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.getPreferredYtQuality === 'function') {
                        var bridgePrefQ = String(window.BravoPlayerBridge.getPreferredYtQuality() || '').trim();
                        if (bridgePrefQ && bridgePrefQ !== 'null') {
                            window.__vidtubePreferredQuality = bridgePrefQ;
                            window.__vidtubeTargetQuality = bridgePrefQ;
                            window.__bravoPreferredQuality = bridgePrefQ;
                        }
                    }
                } catch (_) {}

                var VIDTUBE_YT_QUALITY_ORDER = ['highres', 'hd2160', 'hd1440', 'hd1080', 'hd720', 'large', 'medium', 'small', 'tiny'];

                function mapVidtubeYtLevelToHeight(level) {
                    switch (String(level || '').trim()) {
                        case 'highres':
                        case 'max_available':
                            return 4320;
                        case 'hd2160': return 2160;
                        case 'hd1440': return 1440;
                        case 'hd1080': return 1080;
                        case 'hd720': return 720;
                        case 'large': return 480;
                        case 'medium': return 360;
                        case 'small': return 240;
                        case 'tiny': return 144;
                        default: return 0;
                    }
                }

                window.__vidtubeSyncYtPlayerQualityStorage = function(level) {
                    var norm = String(level || window.__vidtubePreferredQuality || 'medium').trim();
                    if (norm === 'default' || norm === 'auto') {
                        try { localStorage.removeItem('yt-player-quality'); } catch (_) {}
                        try { sessionStorage.removeItem('yt-player-quality'); } catch (_) {}
                        return;
                    }
                    var targetH = mapVidtubeYtLevelToHeight(norm) || 360;
                    var nowMs = Date.now();
                    var expMs = nowMs + 2592000000;
                    var entryJson = JSON.stringify({
                        data: JSON.stringify({ quality: targetH, previousQuality: targetH }),
                        quality: targetH,
                        previousQuality: targetH,
                        value: String(targetH),
                        expiration: expMs,
                        creation: nowMs
                    });
                    try { localStorage.setItem('yt-player-quality', entryJson); } catch (_) {}
                    try { sessionStorage.setItem('yt-player-quality', entryJson); } catch (_) {}
                };

                window.__vidtubeSyncYtPlayerQualityStorage(window.__vidtubePreferredQuality);

                function resolveVidtubeInnerMoviePlayerLevel(mp, prefLevel) {
                    var pref = String(prefLevel || window.__vidtubePreferredQuality || 'medium').trim();
                    if (pref === 'default' || pref === 'auto') return 'default';
                    var avail = [];
                    if (mp && typeof mp.getAvailableQualityLevels === 'function') {
                        try {
                            var raw = mp.getAvailableQualityLevels();
                            if (Array.isArray(raw)) {
                                for (var i = 0; i < raw.length; i++) {
                                    var lv = String(raw[i] || '').trim();
                                    if (lv && lv !== 'auto' && lv !== 'default' && avail.indexOf(lv) === -1) {
                                        avail.push(lv);
                                    }
                                }
                            }
                        } catch (_) {}
                    }
                    if (pref === 'max_available') {
                        return avail.length > 0 ? avail[0] : 'highres';
                    }
                    if (avail.length === 0 || avail.indexOf(pref) !== -1) {
                        return pref;
                    }
                    var prefIdx = VIDTUBE_YT_QUALITY_ORDER.indexOf(pref);
                    if (prefIdx !== -1) {
                        for (var j = prefIdx; j < VIDTUBE_YT_QUALITY_ORDER.length; j++) {
                            if (avail.indexOf(VIDTUBE_YT_QUALITY_ORDER[j]) !== -1) {
                                return VIDTUBE_YT_QUALITY_ORDER[j];
                            }
                        }
                        for (var k = prefIdx - 1; k >= 0; k--) {
                            if (avail.indexOf(VIDTUBE_YT_QUALITY_ORDER[k]) !== -1) {
                                return VIDTUBE_YT_QUALITY_ORDER[k];
                            }
                        }
                    }
                    return avail[0] || pref;
                }

                window.__vidtubeApplyInnerMoviePlayerQuality = function(level, allowSeekFlush) {
                    if (typeof isBravoBrowserDuplicateSuppressed === 'function' && isBravoBrowserDuplicateSuppressed()) return;
                    if (window.__vidtubePipExitQualityLocked === true) return;
                    var pref = String(level || window.__vidtubePreferredQuality || 'medium').trim();
                    if (!pref || pref === 'null') pref = 'medium';
                    window.__vidtubePreferredQuality = pref;
                    window.__vidtubeTargetQuality = pref;
                    window.__bravoPreferredQuality = pref;
                    window.__vidtubeSyncYtPlayerQualityStorage(pref);

                    var mp = (typeof document !== 'undefined' && document.getElementById) ? document.getElementById('movie_player') : null;
                    if (!mp) return;
                    bindVidtubeInnerQualityListener(mp);
                    var resolved = resolveVidtubeInnerMoviePlayerLevel(mp, pref);
                    var avail = [];
                    try {
                        if (typeof mp.getAvailableQualityLevels === 'function') {
                            var raw = mp.getAvailableQualityLevels();
                            if (Array.isArray(raw)) {
                                for (var i = 0; i < raw.length; i++) {
                                    var lv = String(raw[i] || '').trim();
                                    if (lv && lv !== 'auto' && lv !== 'default' && avail.indexOf(lv) === -1) {
                                        avail.push(lv);
                                    }
                                }
                            }
                        }
                    } catch (_) {}
                    var highestLevel = avail.length > 0 ? avail[0] : 'highres';
                    var curInnerQ = '';
                    try {
                        if (typeof mp.getPlaybackQuality === 'function') {
                            curInnerQ = String(mp.getPlaybackQuality() || '').trim();
                        }
                    } catch (_) {}

                    try {
                        if (resolved === 'default') {
                            if (typeof mp.setPlaybackQualityRange === 'function') {
                                mp.setPlaybackQualityRange('tiny', highestLevel);
                            }
                            if (typeof mp.setPlaybackQuality === 'function') {
                                mp.setPlaybackQuality('default');
                            }
                        } else if (curInnerQ !== resolved) {
                            if (typeof mp.setPlaybackQualityRange === 'function') {
                                mp.setPlaybackQualityRange(resolved, resolved);
                            }
                            if (typeof mp.setPlaybackQuality === 'function') {
                                mp.setPlaybackQuality(resolved);
                            }
                        }
                    } catch (_) {}
                };

                function bindVidtubeInnerQualityListener(mp) {
                    if (!mp || mp.__vidtubeInnerQualityListenerBound) return;
                    if (typeof mp.addEventListener !== 'function') return;
                    mp.__vidtubeInnerQualityListenerBound = true;
                    try {
                        mp.addEventListener('onPlaybackQualityChange', function(reportedLevel) {
                            try {
                                if (window.__vidtubePipExitQualityLocked === true) return;
                                var pref = String(window.__vidtubePreferredQuality || 'medium').trim();
                                if (!pref || pref === 'auto' || pref === 'default' || window.__bravoQualityMode === 'auto') return;
                                var curQ = String(reportedLevel || (typeof mp.getPlaybackQuality === 'function' ? mp.getPlaybackQuality() : '') || '').trim();
                                if (!curQ || curQ === 'unknown') return;
                                var vd = (typeof mp.getVideoData === 'function') ? mp.getVideoData() : null;
                                var vid = String((vd && vd.video_id) || location.href || '');
                                if (vid && window.__vidtubeInnerQualityEnforceVid !== vid) {
                                    window.__vidtubeInnerQualityEnforceVid = vid;
                                    window.__vidtubeInnerQualityEnforceCount = 0;
                                }
                                var resolved = resolveVidtubeInnerMoviePlayerLevel(mp, pref);
                                if (resolved !== 'default' && curQ !== resolved && window.__vidtubeInnerQualityEnforceCount < 6) {
                                    window.__vidtubeInnerQualityEnforceCount += 1;
                                    if (typeof mp.setPlaybackQualityRange === 'function') {
                                        mp.setPlaybackQualityRange(resolved, resolved);
                                    }
                                    if (typeof mp.setPlaybackQuality === 'function') {
                                        mp.setPlaybackQuality(resolved);
                                    }
                                }
                            } catch (_) {}
                        });
                    } catch (_) {}
                }

                function ensureVidtubeCcStyleAndClass() {
                    try {
                        var root = document.documentElement;
                        if (!root) return;
                        if (window.__vidtubeCaptionsEnabled === true) {
                            root.classList.remove('vidtube-cc-off');
                        } else {
                            root.classList.add('vidtube-cc-off');
                        }
                        if (!document.getElementById('vidtube-cc-off-style')) {
                            var ccStyle = document.createElement('style');
                            ccStyle.id = 'vidtube-cc-off-style';
                            ccStyle.textContent = 'html.vidtube-cc-off .ytp-caption-window-container, html.vidtube-cc-off .caption-window { display: none !important; visibility: hidden !important; opacity: 0 !important; }';
                            (document.head || root).appendChild(ccStyle);
                        }
                    } catch (_) {}
                }

                ensureVidtubeCcStyleAndClass();
                window.addEventListener('DOMContentLoaded', ensureVidtubeCcStyleAndClass, { passive: true });

                function clearVidtubeCaptionRetryTimers() {
                    try {
                        if (Array.isArray(window.__vidtubeCaptionRetryTimers)) {
                            for (var i = 0; i < window.__vidtubeCaptionRetryTimers.length; i++) {
                                clearTimeout(window.__vidtubeCaptionRetryTimers[i]);
                            }
                        }
                    } catch (_) {}
                    window.__vidtubeCaptionRetryTimers = [];
                }

                function refreshVidtubeCaptionTracks(playerCandidate) {
                    var target = playerCandidate || window.bravoPlayer || (typeof document !== 'undefined' && document.getElementById ? document.getElementById('movie_player') : null);
                    var rawList = null;
                    if (target && typeof target.getOption === 'function') {
                        try {
                            rawList = target.getOption('captions', 'tracklist');
                        } catch (_) {}
                        if (!Array.isArray(rawList) || rawList.length === 0) {
                            try {
                                rawList = target.getOption('cc', 'tracklist');
                            } catch (_) {}
                        }
                    }
                    if ((!Array.isArray(rawList) || rawList.length === 0) && target && typeof target.getPlayerResponse === 'function') {
                        try {
                            var pr = target.getPlayerResponse();
                            var renderer = pr && pr.captions && pr.captions.playerCaptionsTracklistRenderer;
                            var cTracks = renderer && renderer.captionTracks;
                            if (Array.isArray(cTracks) && cTracks.length > 0) {
                                rawList = [];
                                for (var i = 0; i < cTracks.length; i++) {
                                    var ct = cTracks[i];
                                    if (!ct || !ct.languageCode) continue;
                                    var nameTxt = (ct.name && ct.name.simpleText) ||
                                        (ct.name && Array.isArray(ct.name.runs) && ct.name.runs[0] && ct.name.runs[0].text) ||
                                        ct.languageCode;
                                    rawList.push({
                                        languageCode: String(ct.languageCode),
                                        languageName: String(nameTxt),
                                        displayName: String(nameTxt),
                                        kind: String(ct.kind || ''),
                                        vss_id: String(ct.vssId || ''),
                                        is_default: (i === 0)
                                    });
                                }
                            }
                        } catch (_) {}
                    }
                    if ((!Array.isArray(rawList) || rawList.length === 0) && Array.isArray(window.__vidtubeManifestCaptionTracks) && window.__vidtubeManifestCaptionTracks.length > 0) {
                        rawList = window.__vidtubeManifestCaptionTracks;
                    }
                    if (Array.isArray(rawList) && rawList.length > 0) {
                        var normalized = [];
                        var seen = Object.create(null);
                        for (var j = 0; j < rawList.length; j++) {
                            var t = rawList[j];
                            if (!t || typeof t !== 'object') continue;
                            var code = String(t.languageCode || t.language_code || '').trim();
                            if (!code) continue;
                            var vss = String(t.vss_id || t.vssId || '').trim();
                            var kind = String(t.kind || '').trim();
                            var key = vss || (code + ':' + kind);
                            if (seen[key]) continue;
                            seen[key] = true;
                            normalized.push(t);
                        }
                        if (normalized.length > 0) {
                            window.__vidtubeCaptionTracks = normalized;
                        }
                    }
                    return window.__vidtubeCaptionTracks || [];
                }

                function resolveVidtubeTargetTrack(tracks, optionalLanguageCode) {
                    var list = Array.isArray(tracks) ? tracks : [];
                    if (list.length === 0) return null;
                    var reqCode = (typeof optionalLanguageCode === 'string') ? optionalLanguageCode.trim() : '';
                    if (reqCode) {
                        for (var i = 0; i < list.length; i++) {
                            var t = list[i];
                            if (t && (t.languageCode === reqCode || t.vss_id === reqCode || t.vssId === reqCode)) {
                                return t;
                            }
                        }
                        var reqLower = reqCode.toLowerCase();
                        for (var j = 0; j < list.length; j++) {
                            var t2 = list[j];
                            if (t2 && String(t2.languageCode || '').toLowerCase().indexOf(reqLower) === 0) {
                                return t2;
                            }
                        }
                    }
                    if (window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode) {
                        var prevCode = window.__vidtubeSelectedTrack.languageCode;
                        var prevVss = window.__vidtubeSelectedTrack.vss_id || window.__vidtubeSelectedTrack.vssId;
                        for (var k = 0; k < list.length; k++) {
                            var tk = list[k];
                            if (tk && ((prevVss && (tk.vss_id === prevVss || tk.vssId === prevVss)) || tk.languageCode === prevCode)) {
                                return tk;
                            }
                        }
                    }
                    for (var d = 0; d < list.length; d++) {
                        var td = list[d];
                        if (td && (td.is_default === true || td.isDefault === true)) {
                            return td;
                        }
                    }
                    for (var e = 0; e < list.length; e++) {
                        var te = list[e];
                        var lc = String((te && te.languageCode) || '').toLowerCase();
                        if (lc === 'en' || lc.indexOf('en-') === 0 || lc.indexOf('en_') === 0) {
                            return te;
                        }
                    }
                    return list[0];
                }

                function serializeVidtubeCaptionTracksJson(tracks) {
                    var list = Array.isArray(tracks) ? tracks : [];
                    var out = [];
                    for (var i = 0; i < list.length; i++) {
                        var t = list[i];
                        if (!t || typeof t !== 'object') continue;
                        var code = String(t.languageCode || t.language_code || '').trim();
                        if (!code) continue;
                        var langName = String(t.languageName || t.language_name || t.displayName || code).trim();
                        var dispName = String(t.displayName || t.languageName || code).trim();
                        out.push({
                            languageCode: code,
                            languageName: langName,
                            displayName: dispName,
                            kind: String(t.kind || ''),
                            vssId: String(t.vss_id || t.vssId || ''),
                            isDefault: !!(t.is_default || t.isDefault)
                        });
                    }
                    return JSON.stringify(out);
                }

                window.__vidtubeNotifyCaptionState = function() {
                    var tracksJson = serializeVidtubeCaptionTracksJson(window.__vidtubeCaptionTracks);
                    var activeCode = (window.__vidtubeCaptionsEnabled && window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode)
                        ? String(window.__vidtubeSelectedTrack.languageCode)
                        : null;
                    try {
                        if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onCaptionStateChanged === 'function') {
                            window.BravoPlayerBridge.onCaptionStateChanged(
                                !!window.__vidtubeCaptionsEnabled,
                                tracksJson,
                                activeCode
                            );
                        }
                    } catch (_) {}
                    try {
                        if (window.parent && window.parent !== window) {
                            window.parent.postMessage(JSON.stringify({
                                __vidtubeCaptionStateReported: true,
                                enabled: !!window.__vidtubeCaptionsEnabled,
                                tracksJson: tracksJson,
                                activeLanguageCode: activeCode
                            }), '*');
                        }
                    } catch (_) {}
                };

                window.__vidtubeSetCaptions = function(enabled, optionalLanguageCode) {
                    var wantEnabled = !!enabled;
                    clearVidtubeCaptionRetryTimers();
                    window.__vidtubeCaptionsEnabled = wantEnabled;
                    window.__bravoCaptionsEnabled = wantEnabled;
                    if (typeof optionalLanguageCode === 'string' && optionalLanguageCode.trim().length > 0) {
                        window.__vidtubeRequestedLanguageCode = optionalLanguageCode.trim();
                    }

                    var player = (typeof document !== 'undefined' && document.getElementById ? document.getElementById('movie_player') : null) || window.bravoPlayer;

                    if (!wantEnabled) {
                        window.__vidtubePendingCaptionApply = false;
                        ensureVidtubeCcStyleAndClass();
                        try {
                            if (document.documentElement) {
                                document.documentElement.classList.add('vidtube-cc-off');
                            }
                        } catch (_) {}
                        if (player && typeof player.setOption === 'function') {
                            try { player.setOption('captions', 'track', {}); } catch (_) {}
                            try { player.setOption('cc', 'track', {}); } catch (_) {}
                        }
                        if (window.bravoPlayer && window.bravoPlayer !== player && typeof window.bravoPlayer.setOption === 'function') {
                            try { window.bravoPlayer.setOption('captions', 'track', {}); } catch (_) {}
                            try { window.bravoPlayer.setOption('cc', 'track', {}); } catch (_) {}
                        }
                        try {
                            var vidsOff = document.querySelectorAll('video');
                            for (var vo = 0; vo < vidsOff.length; vo++) {
                                var ttOff = vidsOff[vo].textTracks;
                                if (ttOff && ttOff.length > 0) {
                                    for (var to = 0; to < ttOff.length; to++) {
                                        ttOff[to].mode = 'disabled';
                                    }
                                }
                            }
                        } catch (_) {}
                        try {
                            var subBtnOff = document.querySelector('.ytp-subtitles-button');
                            if (subBtnOff && subBtnOff.getAttribute('aria-pressed') === 'true') {
                                subBtnOff.click();
                            }
                        } catch (_) {}
                        refreshVidtubeCaptionTracks(player);
                        window.__vidtubeNotifyCaptionState();
                        return;
                    }

                    // enabled === true:
                    ensureVidtubeCcStyleAndClass();
                    try {
                        if (document.documentElement) {
                            document.documentElement.classList.remove('vidtube-cc-off');
                        }
                    } catch (_) {}

                    var options = [];
                    if (player && typeof player.getOptions === 'function') {
                        try { options = player.getOptions() || []; } catch (_) {}
                    }
                    var hasCaptionsModule = Array.isArray(options) && (options.indexOf('captions') !== -1 || options.indexOf('cc') !== -1);
                    if (!hasCaptionsModule && player && typeof player.loadModule === 'function') {
                        window.__vidtubePendingCaptionApply = true;
                        try { player.loadModule('captions'); } catch (_) {}
                        try { player.loadModule('cc'); } catch (_) {}
                    }

                    function attemptApplyCaptionTrack(isFinalAttempt) {
                        if (!window.__vidtubeCaptionsEnabled) return;
                        var activePlayer = (typeof document !== 'undefined' && document.getElementById ? document.getElementById('movie_player') : null) || window.bravoPlayer;
                        var tracks = refreshVidtubeCaptionTracks(activePlayer);
                        var desiredCode = (typeof optionalLanguageCode === 'string' && optionalLanguageCode.trim())
                            ? optionalLanguageCode.trim()
                            : (window.__vidtubeRequestedLanguageCode || '');
                        var targetTrack = resolveVidtubeTargetTrack(tracks, desiredCode);
                        var subBtnOn = null;
                        try {
                            subBtnOn = document.querySelector('.ytp-subtitles-button');
                        } catch (_) {}
                        var canClickSubBtn = !!(subBtnOn &&
                            subBtnOn.style && subBtnOn.style.display !== 'none' &&
                            subBtnOn.getAttribute('aria-disabled') !== 'true');

                        if (canClickSubBtn && subBtnOn.getAttribute('aria-pressed') !== 'true') {
                            try { subBtnOn.click(); } catch (_) {}
                        }

                        if (targetTrack) {
                            window.__vidtubeSelectedTrack = targetTrack;
                            window.__vidtubePendingCaptionApply = false;
                            if (activePlayer && typeof activePlayer.setOption === 'function') {
                                try { activePlayer.setOption('captions', 'track', targetTrack); } catch (_) {}
                                try { activePlayer.setOption('cc', 'track', targetTrack); } catch (_) {}
                                try { activePlayer.setOption('captions', 'reload', true); } catch (_) {}
                            }
                            if (window.bravoPlayer && window.bravoPlayer !== activePlayer && typeof window.bravoPlayer.setOption === 'function') {
                                try { window.bravoPlayer.setOption('captions', 'track', targetTrack); } catch (_) {}
                                try { window.bravoPlayer.setOption('cc', 'track', targetTrack); } catch (_) {}
                                try { window.bravoPlayer.setOption('captions', 'reload', true); } catch (_) {}
                            }
                            try {
                                var vidsOn = document.querySelectorAll('video');
                                for (var vi = 0; vi < vidsOn.length; vi++) {
                                    var ttOn = vidsOn[vi].textTracks;
                                    if (ttOn && ttOn.length > 0) {
                                        for (var ti = 0; ti < ttOn.length; ti++) {
                                            var matchLang = !targetTrack.languageCode || !ttOn[ti].language || ttOn[ti].language === targetTrack.languageCode;
                                            ttOn[ti].mode = matchLang ? 'showing' : 'disabled';
                                        }
                                    }
                                }
                            } catch (_) {}
                            window.__vidtubeNotifyCaptionState();
                            return true;
                        }

                        if (canClickSubBtn && subBtnOn.getAttribute('aria-pressed') === 'true') {
                            window.__vidtubePendingCaptionApply = false;
                            window.__vidtubeNotifyCaptionState();
                            return true;
                        }

                        var playerHasVideoLoaded = false;
                        try {
                            if (activePlayer && typeof activePlayer.getPlayerState === 'function') {
                                var pst = activePlayer.getPlayerState();
                                playerHasVideoLoaded = (pst === 1 || pst === 2 || pst === 3);
                            }
                        } catch (_) {}
                        if (isFinalAttempt && playerHasVideoLoaded && (!tracks || tracks.length === 0) && !canClickSubBtn) {
                            window.__vidtubeCaptionsEnabled = false;
                            window.__bravoCaptionsEnabled = false;
                            window.__vidtubePendingCaptionApply = false;
                            ensureVidtubeCcStyleAndClass();
                            window.__vidtubeNotifyCaptionState();
                        }
                        return false;
                    }

                    var appliedImmediately = attemptApplyCaptionTrack(false);
                    if (!appliedImmediately || window.__vidtubePendingCaptionApply) {
                        var t1 = setTimeout(function() {
                            attemptApplyCaptionTrack(false);
                        }, 250);
                        var t2 = setTimeout(function() {
                            attemptApplyCaptionTrack(true);
                        }, 650);
                        window.__vidtubeCaptionRetryTimers.push(t1, t2);
                    } else {
                        window.__vidtubeNotifyCaptionState();
                    }
                };

                window.bravoSetCaptions = window.__vidtubeSetCaptions;

                function isBravoBrowserDuplicateSuppressed() {
                    try {
                        return !!window.__bravoNativeYtActive ||
                            !!(typeof document !== 'undefined' && document.getElementById && document.getElementById('bravo-hide-duplicate-yt-player'));
                    } catch (_) {
                        return false;
                    }
                }

                function clearVidtubeResumeTimers() {
                    try {
                        if (Array.isArray(window.__vidtubeResumeTimers)) {
                            for (var i = 0; i < window.__vidtubeResumeTimers.length; i++) {
                                clearTimeout(window.__vidtubeResumeTimers[i]);
                            }
                        }
                    } catch (_) {}
                    window.__vidtubeResumeTimers = [];
                }

                function executeVidtubeResumeIfPaused() {
                    if (isBravoBrowserDuplicateSuppressed()) return;
                    if (window.BravoPlayerBridge) {
                        try {
                            if (typeof window.BravoPlayerBridge.isUserExplicitlyPaused === 'function') {
                                var bridgePaused = !!window.BravoPlayerBridge.isUserExplicitlyPaused();
                                window.__bravoUserPaused = bridgePaused;
                                window.__vidtubeUserPaused = bridgePaused;
                            }
                        } catch (_) {}
                    }
                    if (window.__vidtubeUserPaused || window.__bravoUserPaused) return;
                    try {
                        var v = document.querySelector('video');
                        if (v && (!v.paused || v.ended)) {
                            return;
                        }
                        var mp = document.getElementById('movie_player');
                        var isPausedNow = v ? (v.paused && !v.ended) : true;
                        if (isPausedNow) {
                            if (mp && typeof mp.playVideo === 'function') {
                                try { mp.playVideo(); } catch (_) {}
                            }
                            if (v && v.paused && !v.ended) {
                                try {
                                    var pr = v.play();
                                    if (pr && typeof pr.catch === 'function') pr.catch(function() {});
                                } catch (_) {}
                            }
                        }
                    } catch (_) {}
                }

                window.__vidtubeArmAutoResume = function(delaysMs, guardDurationMs) {
                    if (isBravoBrowserDuplicateSuppressed()) return;
                    window.__vidtubeUserPaused = false;
                    window.__bravoUserPaused = false;
                    window.__bravoInternalAllowPause = false;
                    window.__vidtubeInternalSwitch = false;
                    clearVidtubeResumeTimers();
                    var dur = (typeof guardDurationMs === 'number' && guardDurationMs > 0) ? guardDurationMs : 2200;
                    window.__vidtubeResumeGuardUntil = Date.now() + dur;
                    var delays = Array.isArray(delaysMs) ? delaysMs : [250, 700, 1500];
                    for (var i = 0; i < delays.length; i++) {
                        (function(delayVal) {
                            var tid = setTimeout(function() {
                                if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                    executeVidtubeResumeIfPaused();
                                }
                            }, delayVal);
                            window.__vidtubeResumeTimers.push(tid);
                        })(delays[i]);
                    }
                };

                if (!window.__bravoYtPauseLockdownInstalled) {
                    window.__bravoYtPauseLockdownInstalled = true;

                    if (typeof HTMLMediaElement !== 'undefined' && HTMLMediaElement.prototype) {
                        const __origPause = HTMLMediaElement.prototype.pause;
                        const __origPlay = HTMLMediaElement.prototype.play;
                        window.__bravoOrigMediaPause = __origPause;
                        window.__bravoOrigMediaPlay = __origPlay;
                        HTMLMediaElement.prototype.pause = function() {
                            if (isBravoBrowserDuplicateSuppressed()) {
                                return __origPause.apply(this, arguments);
                            }
                            if (window.BravoPlayerBridge) {
                                try {
                                    if (typeof window.BravoPlayerBridge.isUserExplicitlyPaused === 'function') {
                                        var pausedByUser = !!window.BravoPlayerBridge.isUserExplicitlyPaused();
                                        window.__bravoUserPaused = pausedByUser;
                                        window.__vidtubeUserPaused = pausedByUser;
                                    }
                                    if (typeof window.BravoPlayerBridge.isInternalAllowPause === 'function') {
                                        var internalSw = !!window.BravoPlayerBridge.isInternalAllowPause();
                                        window.__bravoInternalAllowPause = internalSw;
                                        window.__vidtubeInternalSwitch = internalSw;
                                    }
                                } catch (_) {}
                            }
                            if (window.__vidtubeUserPaused || window.__bravoUserPaused || window.__bravoInternalAllowPause || window.__vidtubeInternalSwitch) {
                                return __origPause.apply(this, arguments);
                            }
                            // Block JavaScript-triggered auto-pauses when !window.__vidtubeUserPaused && !window.__vidtubeInternalSwitch
                        };

                        if (typeof __origPlay === 'function') {
                            HTMLMediaElement.prototype.play = function() {
                                if (isBravoBrowserDuplicateSuppressed() && this && this.tagName === 'VIDEO') {
                                    try {
                                        __origPause.call(this);
                                        this.muted = true;
                                        this.removeAttribute('src');
                                        this.load();
                                    } catch (_) {}
                                    return Promise.resolve();
                                }
                                return __origPlay.apply(this, arguments);
                            };
                        }
                    }

                    // Synchronize pause flags, max audio lock, and bounded resume guards from parent wrapper frame into youtube-nocookie.com iframe in capture phase
                    window.addEventListener('message', function(ev) {
                        try {
                            if (!ev || !ev.data) return;
                            var payload = typeof ev.data === 'string' ? JSON.parse(ev.data) : ev.data;
                            if (!payload || typeof payload !== 'object') return;
                            if (payload.__bravoSyncPauseFlags === true) {
                                window.__bravoUserPaused = !!payload.userPaused;
                                window.__vidtubeUserPaused = !!payload.userPaused;
                                window.__bravoInternalAllowPause = !!payload.internalAllowPause;
                                window.__vidtubeInternalSwitch = !!payload.internalAllowPause;
                                if (payload.userPaused) {
                                    window.__vidtubeResumeGuardUntil = 0;
                                    clearVidtubeResumeTimers();
                                }
                            } else if (payload.__vidtubeSyncMaxAudio === true) {
                                window.__vidtubeMaxAudioEnabled = payload.maxAudioEnabled !== false;
                            } else if (payload.__vidtubeAudioTierDetected === true && typeof payload.label === 'string') {
                                window.__vidtubeActiveAudioTier = payload.label;
                                try {
                                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAudioTierChanged === 'function') {
                                        window.BravoPlayerBridge.onAudioTierChanged(payload.label);
                                    }
                                } catch (_) {}
                            } else if (payload.__vidtubeArmAutoResume === true) {
                                if (typeof window.__vidtubeArmAutoResume === 'function') {
                                    window.__vidtubeArmAutoResume(payload.delays || [250, 700, 1500], payload.guardDurationMs || 2200);
                                }
                            } else if (payload.__vidtubeResetCaptions === true) {
                                clearVidtubeCaptionRetryTimers();
                                window.__vidtubeCaptionsEnabled = false;
                                window.__bravoCaptionsEnabled = false;
                                window.__vidtubeSelectedTrack = null;
                                window.__vidtubeRequestedLanguageCode = null;
                                window.__vidtubeCaptionTracks = [];
                                window.__vidtubeManifestCaptionTracks = [];
                                window.__vidtubePendingCaptionApply = false;
                                window.__vidtubeFirstPlayingCaptionEnforced = false;
                                ensureVidtubeCcStyleAndClass();
                                if (typeof window.__vidtubeSetCaptions === 'function') {
                                    window.__vidtubeSetCaptions(false);
                                }
                            } else if (payload.__vidtubeCaptionCommand === true) {
                                if (typeof window.__vidtubeSetCaptions === 'function') {
                                    window.__vidtubeSetCaptions(!!payload.enabled, payload.languageCode || null);
                                }
                            } else if (payload.__vidtubeSetPipExitQualityLock === true || payload.__vidtubeSetPipExitQualityLock === false) {
                                window.__vidtubePipExitQualityLocked = !!payload.__vidtubeSetPipExitQualityLock;
                            } else if (payload.__vidtubeSyncQualityStorage === true) {
                                if (typeof payload.level === 'string' && payload.level) {
                                    var syncQ = String(payload.level).trim();
                                    var isSyncAuto = (syncQ === 'auto' || syncQ === 'default');
                                    window.__bravoQualityMode = isSyncAuto ? 'auto' : 'manual';
                                    window.__vidtubePreferredQuality = isSyncAuto ? 'default' : syncQ;
                                    window.__vidtubeTargetQuality = window.__vidtubePreferredQuality;
                                    window.__bravoPreferredQuality = window.__vidtubePreferredQuality;
                                    window.__vidtubeInnerQualityEnforceCount = 0;
                                    window.__vidtubeSyncYtPlayerQualityStorage(window.__vidtubePreferredQuality);
                                }
                            } else if (payload.__vidtubeResetFirstFrameKey === true) {
                                if (typeof payload.videoId === 'string') {
                                    window.__vidtubeExpectedVideoId = String(payload.videoId || '').trim();
                                }
                                if (typeof payload.requestId === 'number' && payload.requestId > 0) {
                                    window.__vidtubeExpectedRequestId = payload.requestId;
                                }
                            } else if (payload.__vidtubeQueryLiveProgress === true) {
                                if (typeof window.__vidtubeReportInnerLiveProgress === 'function') {
                                    window.__vidtubeReportInnerLiveProgress(payload.requestId || 0, payload.videoId || '');
                                }
                            } else if (payload.__vidtubeLiveSeekCommand === true) {
                                if (typeof window.__vidtubeExecuteLiveSeek === 'function') {
                                    window.__vidtubeExecuteLiveSeek(payload);
                                }
                            } else if (payload.__vidtubeApplyQualityLock === true) {
                                if (window.__vidtubePipExitQualityLocked === true && payload.forceUnlockPip !== true) {
                                    return;
                                }
                                if (payload.forceUnlockPip === true) {
                                    window.__vidtubePipExitQualityLocked = false;
                                }
                                if (typeof payload.level === 'string' && payload.level) {
                                    var nextLvl = String(payload.level).trim();
                                    var isNextAutoLvl = (nextLvl === 'auto' || nextLvl === 'default');
                                    window.__bravoQualityMode = isNextAutoLvl ? 'auto' : 'manual';
                                    window.__vidtubePreferredQuality = isNextAutoLvl ? 'default' : nextLvl;
                                    window.__vidtubeTargetQuality = window.__vidtubePreferredQuality;
                                    window.__bravoPreferredQuality = window.__vidtubePreferredQuality;
                                }
                                if (payload.resetEnforceCount === true) {
                                    window.__vidtubeInnerQualityEnforceCount = 0;
                                }
                                if (typeof window.__vidtubeApplyInnerMoviePlayerQuality === 'function') {
                                    window.__vidtubeApplyInnerMoviePlayerQuality(
                                        window.__vidtubePreferredQuality,
                                        false
                                    );
                                }
                            } else if (payload.event === 'command' && typeof payload.func === 'string') {
                                if (payload.func === 'playVideo') {
                                    window.__bravoUserPaused = false;
                                    window.__vidtubeUserPaused = false;
                                    window.__bravoInternalAllowPause = false;
                                    window.__vidtubeInternalSwitch = false;
                                } else if (payload.func === 'setPlaybackQuality' || payload.func === 'setPlaybackQualityRange') {
                                    if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                        window.__bravoInternalAllowPause = false;
                                        window.__vidtubeInternalSwitch = false;
                                    }
                                } else if (payload.func === 'pauseVideo') {
                                    if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.isUserExplicitlyPaused === 'function') {
                                        var up = !!window.BravoPlayerBridge.isUserExplicitlyPaused();
                                        window.__bravoUserPaused = up;
                                        window.__vidtubeUserPaused = up;
                                    }
                                } else if (payload.func === 'stopVideo' || payload.func === 'loadVideoById' || payload.func === 'cueVideoById') {
                                    window.__bravoInternalAllowPause = true;
                                    window.__vidtubeInternalSwitch = true;
                                    if (payload.func === 'loadVideoById' || payload.func === 'cueVideoById') {
                                        window.__vidtubeInnerQualityEnforceCount = 0;
                                        clearVidtubeCaptionRetryTimers();
                                        window.__vidtubeCaptionsEnabled = false;
                                        window.__bravoCaptionsEnabled = false;
                                        window.__vidtubeSelectedTrack = null;
                                        window.__vidtubeRequestedLanguageCode = null;
                                        window.__vidtubeCaptionTracks = [];
                                        window.__vidtubeManifestCaptionTracks = [];
                                        window.__vidtubePendingCaptionApply = false;
                                        window.__vidtubeFirstPlayingCaptionEnforced = false;
                                        ensureVidtubeCcStyleAndClass();
                                    }
                                    setTimeout(function() {
                                        window.__bravoInternalAllowPause = false;
                                        window.__vidtubeInternalSwitch = false;
                                    }, 350);
                                }
                            }
                        } catch (_) {}
                    }, true);

                    function readVidtubeLiveProgressSnapshot() {
                        var mp = (typeof document !== 'undefined' && document.getElementById) ? document.getElementById('movie_player') : null;
                        var v = (typeof document !== 'undefined' && document.querySelector) ? document.querySelector('video') : null;
                        var cur = 0;
                        var dur = 0;
                        var seekStart = -1;
                        var seekEnd = -1;
                        var isLive = false;
                        var isDvr = false;
                        var isAtLiveHead = null;
                        var actualVid = '';

                        if (mp && typeof mp.getVideoData === 'function') {
                            try {
                                var vd = mp.getVideoData();
                                if (vd) {
                                    if (vd.video_id) actualVid = String(vd.video_id).trim();
                                    if (vd.isLive === true || vd.isLiveNow === true || vd.isLiveHeadPlayable === true) isLive = true;
                                    if (vd.isLiveDvrEnabled === true) isDvr = true;
                                }
                            } catch (_) {}
                        }

                        // Ignore stale outgoing live video data while switching to a new video
                        var expVid = String(window.__vidtubeExpectedVideoId || '').trim();
                        if (expVid && actualVid && actualVid !== expVid) {
                            return null;
                        }

                        if (mp && typeof mp.getProgressState === 'function') {
                            try {
                                var ps = mp.getProgressState();
                                if (ps && typeof ps === 'object') {
                                    if (typeof ps.current === 'number' && isFinite(ps.current) && ps.current >= 0) cur = ps.current;
                                    if (typeof ps.duration === 'number' && isFinite(ps.duration) && ps.duration > 0) dur = ps.duration;
                                    if (typeof ps.seekableStart === 'number' && isFinite(ps.seekableStart) && ps.seekableStart >= 0) seekStart = ps.seekableStart;
                                    if (typeof ps.seekableEnd === 'number' && isFinite(ps.seekableEnd) && ps.seekableEnd > 0) seekEnd = ps.seekableEnd;
                                    if (typeof ps.isAtLiveHead === 'boolean') isAtLiveHead = ps.isAtLiveHead;
                                    if (ps.isLivePlayback === true || ps.isLive === true) isLive = true;
                                }
                            } catch (_) {}
                        }

                        if (cur <= 0 && mp && typeof mp.getCurrentTime === 'function') {
                            try {
                                var mc = mp.getCurrentTime();
                                if (typeof mc === 'number' && isFinite(mc) && mc > 0) cur = mc;
                            } catch (_) {}
                        }
                        if (dur <= 0 && mp && typeof mp.getDuration === 'function') {
                            try {
                                var md = mp.getDuration();
                                if (typeof md === 'number' && isFinite(md) && md > 0) dur = md;
                            } catch (_) {}
                        }

                        if (seekEnd <= seekStart) {
                            try {
                                var pb = document.querySelector('.ytp-progress-bar');
                                if (pb) {
                                    var aMin = parseFloat(pb.getAttribute('aria-valuemin'));
                                    var aMax = parseFloat(pb.getAttribute('aria-valuemax'));
                                    var aNow = parseFloat(pb.getAttribute('aria-valuenow'));
                                    if (isFinite(aMin) && isFinite(aMax) && aMax > aMin) {
                                        seekStart = aMin;
                                        seekEnd = aMax;
                                        if (isFinite(aNow) && aNow >= aMin) cur = aNow;
                                    }
                                }
                            } catch (_) {}
                        }

                        if (seekEnd <= seekStart && v && v.seekable && v.seekable.length > 0) {
                            try {
                                var vs = v.seekable.start(0);
                                var ve = v.seekable.end(v.seekable.length - 1);
                                if (isFinite(vs) && isFinite(ve) && ve > vs) {
                                    seekStart = vs;
                                    seekEnd = ve;
                                    if (cur <= 0 && typeof v.currentTime === 'number' && isFinite(v.currentTime)) {
                                        cur = v.currentTime;
                                    }
                                }
                            } catch (_) {}
                        }

                        try {
                            var badge = document.querySelector('.ytp-live-badge');
                            if (badge) {
                                var badgeCs = (typeof window.getComputedStyle === 'function') ? window.getComputedStyle(badge) : null;
                                var badgeVisible = badge.offsetWidth > 0 &&
                                    badge.offsetHeight > 0 &&
                                    (!badgeCs || (badgeCs.display !== 'none' && badgeCs.visibility !== 'hidden'));
                                if (badgeVisible) {
                                    isLive = true;
                                    if (isAtLiveHead === null && typeof badge.disabled === 'boolean') {
                                        isAtLiveHead = !!badge.disabled;
                                    }
                                }
                            }
                        } catch (_) {}

                        if (v && v.duration === Infinity) {
                            isLive = true;
                        }

                        // If seekEnd wasn't found via getProgressState/ARIA/seekable, fall back cleanly when dur is close to cur
                        if (seekEnd <= seekStart && dur > 0 && cur > 0 && dur >= cur && (dur - cur) <= 43200) {
                            seekEnd = dur;
                            seekStart = Math.max(0, dur - 43200);
                        }

                        var rawSpan = (seekEnd > seekStart && seekStart >= 0) ? (seekEnd - seekStart) : 0;
                        if (isLive && rawSpan > 30) {
                            isDvr = true;
                        }
                        if (seekEnd > seekStart && rawSpan > 43200) {
                            seekStart = seekEnd - 43200;
                        }
                        if (isAtLiveHead === null && seekEnd > 0 && cur > 0) {
                            isAtLiveHead = (seekEnd - cur) <= 15;
                        }

                        var playing = false;
                        if (mp && typeof mp.getPlayerState === 'function') {
                            try { playing = (mp.getPlayerState() === 1); } catch (_) {}
                        } else if (v) {
                            playing = !v.paused && !v.ended;
                        }

                        return {
                            videoId: actualVid,
                            isLive: isLive,
                            isDvr: isDvr,
                            cur: cur,
                            dur: dur,
                            seekStart: seekStart,
                            seekEnd: seekEnd,
                            isAtLiveHead: isAtLiveHead,
                            playing: playing
                        };
                    }

                    window.__vidtubeReportInnerLiveProgress = function(reqId, expectedVideoId) {
                        if (isBravoBrowserDuplicateSuppressed()) return;
                        try {
                            if (typeof expectedVideoId === 'string' && expectedVideoId) {
                                window.__vidtubeExpectedVideoId = String(expectedVideoId).trim();
                            }
                            if (typeof reqId === 'number' && reqId > 0) {
                                window.__vidtubeExpectedRequestId = reqId;
                            }
                            var snap = readVidtubeLiveProgressSnapshot();
                            // Strictly report live DVR progress ONLY when the active video is genuinely LIVE
                            if (!snap || !snap.isLive) return;
                            var effReqId = (typeof reqId === 'number' && reqId > 0)
                                ? reqId
                                : (Number(window.__vidtubeExpectedRequestId) || 0);
                            if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onLiveDvrProgress === 'function') {
                                var atLiveFlag = (snap.isAtLiveHead === true) ? 1 : ((snap.isAtLiveHead === false) ? 0 : -1);
                                window.BravoPlayerBridge.onLiveDvrProgress(
                                    true,
                                    !!snap.isDvr,
                                    Number(snap.cur) || 0,
                                    Number(snap.seekStart) >= 0 ? Number(snap.seekStart) : -1,
                                    Number(snap.seekEnd) > 0 ? Number(snap.seekEnd) : -1,
                                    atLiveFlag,
                                    !!snap.playing,
                                    String(snap.videoId || ''),
                                    effReqId
                                );
                            }
                        } catch (_) {}
                    };

                    window.__vidtubeExecuteLiveSeek = function(cmd) {
                        if (isBravoBrowserDuplicateSuppressed() || !cmd) return;
                        try {
                            var mp = document.getElementById('movie_player');
                            var v = document.querySelector('video');
                            var snap = readVidtubeLiveProgressSnapshot();
                            if (!snap) return;
                            if (cmd.toLiveEdge === true) {
                                window.__bravoUserPaused = false;
                                window.__vidtubeUserPaused = false;
                                var didJump = false;
                                if (mp && typeof mp.seekToLiveHead === 'function') {
                                    try { mp.seekToLiveHead(); didJump = true; } catch (_) {}
                                }
                                if (!didJump) {
                                    try {
                                        var badge = document.querySelector('.ytp-live-badge');
                                        if (badge && !badge.disabled && typeof badge.click === 'function') {
                                            badge.click();
                                            didJump = true;
                                        }
                                    } catch (_) {}
                                }
                                if (!didJump) {
                                    var edgeTarget = (snap.seekEnd > 0) ? snap.seekEnd : (snap.dur > 0 ? snap.dur : 0);
                                    if (edgeTarget > 0) {
                                        if (mp && typeof mp.seekTo === 'function') {
                                            try { mp.seekTo(edgeTarget, true); } catch (_) {}
                                        } else if (v) {
                                            try { v.currentTime = edgeTarget; } catch (_) {}
                                        }
                                    }
                                }
                                if (mp && typeof mp.playVideo === 'function') {
                                    try { mp.playVideo(); } catch (_) {}
                                } else if (v && v.paused) {
                                    try { var prL = v.play(); if (prL && prL.catch) prL.catch(function(){}); } catch (_) {}
                                }
                            } else {
                                var targetSec = -1;
                                var hasValidRange = (snap.seekStart >= 0 && snap.seekEnd > snap.seekStart);
                                if (typeof cmd.fraction === 'number' && isFinite(cmd.fraction) && hasValidRange) {
                                    var clampedF = Math.max(0, Math.min(1, cmd.fraction));
                                    targetSec = snap.seekStart + clampedF * (snap.seekEnd - snap.seekStart);
                                } else if (typeof cmd.deltaSeconds === 'number' && isFinite(cmd.deltaSeconds)) {
                                    var baseCur = (snap.cur > 0) ? snap.cur : (hasValidRange ? snap.seekEnd : 0);
                                    targetSec = baseCur + cmd.deltaSeconds;
                                } else if (typeof cmd.targetSeconds === 'number' && isFinite(cmd.targetSeconds) && cmd.targetSeconds >= 0) {
                                    targetSec = cmd.targetSeconds;
                                }
                                if (targetSec >= 0) {
                                    if (hasValidRange) {
                                        var minSafe = snap.seekStart + 1;
                                        var maxSafe = Math.max(minSafe, snap.seekEnd - 1);
                                        targetSec = Math.max(minSafe, Math.min(maxSafe, targetSec));
                                    }
                                    if (mp && typeof mp.seekTo === 'function') {
                                        try { mp.seekTo(targetSec, true); } catch (_) {}
                                    } else if (v) {
                                        try { v.currentTime = targetSec; } catch (_) {}
                                    }
                                    if (!window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                        if (mp && typeof mp.playVideo === 'function') {
                                            try { mp.playVideo(); } catch (_) {}
                                        } else if (v && v.paused) {
                                            try { var prS = v.play(); if (prS && prS.catch) prS.catch(function(){}); } catch (_) {}
                                        }
                                    }
                                }
                            }
                            setTimeout(function() {
                                if (typeof window.__vidtubeReportInnerLiveProgress === 'function') {
                                    window.__vidtubeReportInnerLiveProgress(cmd.requestId || 0);
                                }
                            }, 350);
                        } catch (_) {}
                    };

                    if (typeof window.bravoPlay !== 'function') {
                        window.bravoPlay = function() {
                            if (isBravoBrowserDuplicateSuppressed()) return;
                            window.__bravoUserPaused = false;
                            window.__vidtubeUserPaused = false;
                            var v = document.querySelector('video');
                            if (v && !v.paused && !v.ended) {
                                return;
                            }
                            if (window.bravoPlayer && typeof window.bravoPlayer.playVideo === 'function') {
                                try { window.bravoPlayer.playVideo(); } catch (_) {}
                            } else {
                                var mp = document.getElementById('movie_player');
                                if (mp && typeof mp.playVideo === 'function') {
                                    try { mp.playVideo(); } catch (_) {}
                                }
                                if (v && v.paused) {
                                    try {
                                        var p = v.play();
                                        if (p && typeof p.catch === 'function') p.catch(function() {});
                                    } catch (_) {}
                                }
                            }
                        };
                    }

                    if (typeof window.bravoPause !== 'function') {
                        window.bravoPause = function() {
                            window.__bravoUserPaused = true;
                            window.__vidtubeUserPaused = true;
                            window.__vidtubeResumeGuardUntil = 0;
                            clearVidtubeResumeTimers();
                            if (window.bravoPlayer && typeof window.bravoPlayer.pauseVideo === 'function') {
                                try { window.bravoPlayer.pauseVideo(); } catch (_) {}
                            } else {
                                var mp = document.getElementById('movie_player');
                                if (mp && typeof mp.pauseVideo === 'function') {
                                    try { mp.pauseVideo(); } catch (_) {}
                                } else {
                                    var v = document.querySelector('video');
                                    if (v) {
                                        try { v.pause(); } catch (_) {}
                                    }
                                }
                            }
                        };
                    }

                    window.__bravoHandleUnexpectedVideoPause = function(video) {
                        if (!video || video.tagName !== 'VIDEO') return;
                        if (isBravoBrowserDuplicateSuppressed()) return;
                        if (window.BravoPlayerBridge) {
                            try {
                                if (typeof window.BravoPlayerBridge.isUserExplicitlyPaused === 'function') {
                                    var up = !!window.BravoPlayerBridge.isUserExplicitlyPaused();
                                    window.__bravoUserPaused = up;
                                    window.__vidtubeUserPaused = up;
                                }
                                if (typeof window.BravoPlayerBridge.isInternalAllowPause === 'function') {
                                    var internalSw = !!window.BravoPlayerBridge.isInternalAllowPause();
                                    window.__bravoInternalAllowPause = internalSw;
                                    window.__vidtubeInternalSwitch = internalSw;
                                }
                            } catch (_) {}
                        }
                        if (!window.__vidtubeUserPaused && !window.__bravoUserPaused && !window.__bravoInternalAllowPause && !window.__vidtubeInternalSwitch && !video.ended) {
                            var now = Date.now();
                            // Only auto-resume during an active quality/mode switch guard window.
                            // Never hammer video.play() via timers when Chromium natively pauses due to Android AudioFocus loss to another app!
                            if (now < window.__vidtubeResumeGuardUntil) {
                                executeVidtubeResumeIfPaused();
                            }
                        }
                    };

                    document.addEventListener('pause', function(e) {
                        var t = e && e.target;
                        if (t && t.tagName === 'VIDEO') {
                            window.__bravoHandleUnexpectedVideoPause(t);
                        }
                    }, true);

                    document.addEventListener('canplay', function(e) {
                        var t = e && e.target;
                        if (t && t.tagName === 'VIDEO' && !isBravoBrowserDuplicateSuppressed()) {
                            window.__bravoInternalAllowPause = false;
                            if (Date.now() < window.__vidtubeResumeGuardUntil && t.paused && !window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                executeVidtubeResumeIfPaused();
                            }
                        }
                    }, true);

                    document.addEventListener('loadeddata', function(e) {
                        var t = e && e.target;
                        if (t && t.tagName === 'VIDEO' && !isBravoBrowserDuplicateSuppressed()) {
                            window.__bravoInternalAllowPause = false;
                            if (Date.now() < window.__vidtubeResumeGuardUntil && t.paused && !window.__vidtubeUserPaused && !window.__bravoUserPaused) {
                                executeVidtubeResumeIfPaused();
                            }
                        }
                    }, true);

                    document.addEventListener('loadedmetadata', function(e) {
                        var t = e && e.target;
                        if (t && t.tagName === 'VIDEO' && !isBravoBrowserDuplicateSuppressed()) {
                            window.__bravoInternalAllowPause = false;
                            if (window.__vidtubePipExitQualityLocked !== true &&
                                window.__bravoQualityMode !== 'auto' &&
                                window.__vidtubePreferredQuality &&
                                window.__vidtubePreferredQuality !== 'auto' &&
                                window.__vidtubePreferredQuality !== 'default'
                            ) {
                                if (typeof window.__vidtubeApplyInnerMoviePlayerQuality === 'function') {
                                    window.__vidtubeApplyInnerMoviePlayerQuality(window.__vidtubePreferredQuality, false);
                                }
                            }
                            if (typeof window.__vidtubeReportInnerLiveProgress === 'function') {
                                window.__vidtubeReportInnerLiveProgress(0);
                            }
                        }
                    }, true);

                    document.addEventListener('playing', function(e) {
                        var t = e && e.target;
                        if (t && t.tagName === 'VIDEO' && !isBravoBrowserDuplicateSuppressed()) {
                            window.__bravoInternalAllowPause = false;
                            ensureVidtubeCcStyleAndClass();
                            refreshVidtubeCaptionTracks(null);
                            if (typeof window.__vidtubeReportInnerLiveProgress === 'function') {
                                window.__vidtubeReportInnerLiveProgress(0);
                            }
                            if (window.__vidtubePipExitQualityLocked !== true &&
                                window.__bravoQualityMode !== 'auto' &&
                                window.__vidtubePreferredQuality &&
                                window.__vidtubePreferredQuality !== 'auto' &&
                                window.__vidtubePreferredQuality !== 'default'
                            ) {
                                try {
                                    var mpInner = document.getElementById('movie_player');
                                    if (mpInner) {
                                        bindVidtubeInnerQualityListener(mpInner);
                                        var vdInner = (typeof mpInner.getVideoData === 'function') ? mpInner.getVideoData() : null;
                                        var vidInner = String((vdInner && vdInner.video_id) || location.href || '');
                                        if (vidInner && window.__vidtubeInnerQualityEnforceVid !== vidInner) {
                                            window.__vidtubeInnerQualityEnforceVid = vidInner;
                                            window.__vidtubeInnerQualityEnforceCount = 0;
                                        }
                                        var targetInner = resolveVidtubeInnerMoviePlayerLevel(mpInner, window.__vidtubePreferredQuality);
                                        var curInnerQ = (typeof mpInner.getPlaybackQuality === 'function') ? String(mpInner.getPlaybackQuality() || '').trim() : '';
                                        if (targetInner !== 'default' && curInnerQ && curInnerQ !== 'unknown' && curInnerQ !== targetInner && window.__vidtubeInnerQualityEnforceCount < 6) {
                                            window.__vidtubeInnerQualityEnforceCount += 1;
                                            window.__vidtubeApplyInnerMoviePlayerQuality(window.__vidtubePreferredQuality, false);
                                        }
                                    }
                                } catch (_) {}
                            }
                            if (!window.__vidtubeFirstPlayingCaptionEnforced) {
                                window.__vidtubeFirstPlayingCaptionEnforced = true;
                                if (typeof window.__vidtubeSetCaptions === 'function') {
                                    window.__vidtubeSetCaptions(
                                        window.__vidtubeCaptionsEnabled,
                                        window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                    );
                                }
                                if (window.__vidtubeFirstPlayingOneShotTimer) {
                                    clearTimeout(window.__vidtubeFirstPlayingOneShotTimer);
                                }
                                window.__vidtubeFirstPlayingOneShotTimer = setTimeout(function() {
                                    window.__vidtubeFirstPlayingOneShotTimer = null;
                                    refreshVidtubeCaptionTracks(null);
                                    if (typeof window.__vidtubeSetCaptions === 'function') {
                                        window.__vidtubeSetCaptions(
                                            window.__vidtubeCaptionsEnabled,
                                            window.__vidtubeSelectedTrack && window.__vidtubeSelectedTrack.languageCode
                                        );
                                    }
                                }, 600);
                            } else {
                                window.__vidtubeNotifyCaptionState();
                            }
                        }
                    }, true);
                }

                if (!window.__bravoYtVisibilityGuardInstalled) {
                    window.__bravoYtVisibilityGuardInstalled = true;

                    function defineVisOverrides(target) {
                        if (!target) return;
                        try {
                            Object.defineProperty(target, 'hidden', {
                                get: function() { return false; },
                                configurable: true
                            });
                        } catch (_) {}
                        try {
                            Object.defineProperty(target, 'visibilityState', {
                                get: function() { return 'visible'; },
                                configurable: true
                            });
                        } catch (_) {}
                        try {
                            Object.defineProperty(target, 'webkitHidden', {
                                get: function() { return false; },
                                configurable: true
                            });
                        } catch (_) {}
                        try {
                            Object.defineProperty(target, 'webkitVisibilityState', {
                                get: function() { return 'visible'; },
                                configurable: true
                            });
                        } catch (_) {}
                    }

                    defineVisOverrides(document);
                    if (typeof Document !== 'undefined' && Document.prototype) {
                        defineVisOverrides(Document.prototype);
                    }

                    try {
                        document.hasFocus = function() { return true; };
                        if (typeof Document !== 'undefined' && Document.prototype) {
                            Document.prototype.hasFocus = function() { return true; };
                        }
                    } catch (_) {}

                    var blockedLifecycleEvents = [
                        'visibilitychange',
                        'webkitvisibilitychange',
                        'pagehide',
                        'freeze',
                        'blur'
                    ];
                    var stopLifecycleEvent = function(e) {
                        try {
                            e.stopImmediatePropagation();
                            e.stopPropagation();
                        } catch (_) {}
                    };
                    for (var evIdx = 0; evIdx < blockedLifecycleEvents.length; evIdx++) {
                        var evt = blockedLifecycleEvents[evIdx];
                        try { document.addEventListener(evt, stopLifecycleEvent, true); } catch (_) {}
                        try { window.addEventListener(evt, stopLifecycleEvent, true); } catch (_) {}
                    }
                }

                if (!window.__bravoDocStartYtSanitizerInstalled) {
                    window.__bravoDocStartYtSanitizerInstalled = true;

                    // 1. Unregister YouTube Service Workers so cached sw.js cannot bypass page-level fetch/XHR hooks
                    try {
                        if (navigator.serviceWorker && typeof navigator.serviceWorker.getRegistrations === 'function') {
                            navigator.serviceWorker.getRegistrations().then(function(list) {
                                if (Array.isArray(list)) {
                                    list.forEach(function(r) {
                                        if (r && typeof r.unregister === 'function') {
                                            r.unregister();
                                        }
                                    });
                                }
                            }).catch(function() {});
                        }
                    } catch (_) {}

                    function isHighBitrateAudioItag(itag) {
                        return itag === 251 || itag === 140 || itag === 141 || itag === 256 || itag === 258 || itag === 774;
                    }

                    function isLowBitrateAudioItag(itag) {
                        return itag === 249 || itag === 250 || itag === 599 || itag === 600;
                    }

                    function notifyDetectedAudioTier(label) {
                        if (!label || typeof label !== 'string') return;
                        window.__vidtubeActiveAudioTier = label;
                        try {
                            if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.onAudioTierChanged === 'function') {
                                window.BravoPlayerBridge.onAudioTierChanged(label);
                            }
                        } catch (_) {}
                        try {
                            if (window.parent && window.parent !== window) {
                                window.parent.postMessage(JSON.stringify({
                                    __vidtubeAudioTierDetected: true,
                                    label: label
                                }), '*');
                            }
                        } catch (_) {}
                    }

                    function formatAudioTierBadge(fmt, maxAudioLocked) {
                        if (!fmt || typeof fmt !== 'object') {
                            return maxAudioLocked ? 'Opus 48kHz • Max' : 'Standard Audio';
                        }
                        var mime = typeof fmt.mimeType === 'string' ? fmt.mimeType.toLowerCase() : '';
                        var itag = Number(fmt.itag || 0);
                        var br = Number(fmt.averageBitrate || fmt.bitrate || 0);
                        var srRaw = String(fmt.audioSampleRate || '');
                        var isOpus = itag === 251 || itag === 774 || itag === 250 || itag === 249 || mime.indexOf('opus') !== -1;
                        var isHigh = !isLowBitrateAudioItag(itag) && (isHighBitrateAudioItag(itag) || br >= 110000);
                        if (isOpus) {
                            var opusSr = (srRaw === '44100') ? '44.1kHz' : '48kHz';
                            return (maxAudioLocked && isHigh) ? ('Opus ' + opusSr + ' • Max') : ('Opus ' + opusSr);
                        }
                        var aacSr = (srRaw === '48000') ? '48kHz' : '44.1kHz';
                        return (maxAudioLocked && isHigh) ? ('AAC ' + aacSr + ' • Max') : ('AAC ' + aacSr);
                    }

                    function filterMaxAudioAdaptiveFormats(streamingData) {
                        if (!streamingData || typeof streamingData !== 'object' || !Array.isArray(streamingData.adaptiveFormats)) {
                            return;
                        }
                        try {
                            if (window.BravoPlayerBridge && typeof window.BravoPlayerBridge.isMaxAudioQualityEnabled === 'function') {
                                window.__vidtubeMaxAudioEnabled = !!window.BravoPlayerBridge.isMaxAudioQualityEnabled();
                            }
                        } catch (_) {}

                        var formats = streamingData.adaptiveFormats;
                        if (formats.length === 0) return;

                        var maxAudioEnabled = window.__vidtubeMaxAudioEnabled !== false;
                        var trackGroups = Object.create(null);
                        var hasAnyAudio = false;

                        for (var i = 0; i < formats.length; i++) {
                            var fmt = formats[i];
                            if (!fmt || typeof fmt !== 'object') continue;
                            var mime = typeof fmt.mimeType === 'string' ? fmt.mimeType : '';
                            if (mime.indexOf('audio/') === 0) {
                                hasAnyAudio = true;
                                var trackId = (fmt.audioTrack && fmt.audioTrack.id) ? String(fmt.audioTrack.id) : 'default';
                                if (!trackGroups[trackId]) {
                                    trackGroups[trackId] = [];
                                }
                                trackGroups[trackId].push(fmt);
                            }
                        }

                        if (!hasAnyAudio) return;

                        if (maxAudioEnabled) {
                            var allowedAudioSet = [];
                            var trackIds = Object.keys(trackGroups);
                            for (var t = 0; t < trackIds.length; t++) {
                                var tid = trackIds[t];
                                var group = trackGroups[tid];
                                var highTierList = [];
                                var hasOpus48High = false;

                                for (var j = 0; j < group.length; j++) {
                                    var af = group[j];
                                    var itag = Number(af.itag || 0);
                                    var br = Number(af.averageBitrate || af.bitrate || 0);
                                    var afMime = typeof af.mimeType === 'string' ? af.mimeType.toLowerCase() : '';
                                    var isHigh = !isLowBitrateAudioItag(itag) && (isHighBitrateAudioItag(itag) || br >= 110000);
                                    if (isHigh) {
                                        highTierList.push(af);
                                        if (itag === 251 || itag === 774 || (afMime.indexOf('opus') !== -1 && br >= 110000)) {
                                            hasOpus48High = true;
                                        }
                                    }
                                }

                                if (highTierList.length > 0) {
                                    if (hasOpus48High) {
                                        var opusAndAacHigh = [];
                                        for (var k = 0; k < highTierList.length; k++) {
                                            var hf = highTierList[k];
                                            var hItag = Number(hf.itag || 0);
                                            var hBr = Number(hf.averageBitrate || hf.bitrate || 0);
                                            var hMime = typeof hf.mimeType === 'string' ? hf.mimeType.toLowerCase() : '';
                                            var keepTop = (hItag === 251 || hItag === 774 || hItag === 140 || hItag === 141 || hItag === 256 || hItag === 258) ||
                                                ((hMime.indexOf('opus') !== -1 || hMime.indexOf('mp4a') !== -1) && hBr >= 110000);
                                            if (keepTop) {
                                                opusAndAacHigh.push(hf);
                                            }
                                        }
                                        var chosenGroup = opusAndAacHigh.length > 0 ? opusAndAacHigh : highTierList;
                                        for (var m = 0; m < chosenGroup.length; m++) {
                                            allowedAudioSet.push(chosenGroup[m]);
                                        }
                                    } else {
                                        for (var n = 0; n < highTierList.length; n++) {
                                            allowedAudioSet.push(highTierList[n]);
                                        }
                                    }
                                } else {
                                    // Never strip all audio formats from any track group (fallback safety for rare/legacy videos)
                                    for (var p = 0; p < group.length; p++) {
                                        allowedAudioSet.push(group[p]);
                                    }
                                }
                            }

                            var filteredFormats = [];
                            for (var q = 0; q < formats.length; q++) {
                                var f = formats[q];
                                if (!f || typeof f !== 'object') {
                                    filteredFormats.push(f);
                                    continue;
                                }
                                var fMime = typeof f.mimeType === 'string' ? f.mimeType : '';
                                if (fMime.indexOf('audio/') === 0) {
                                    if (allowedAudioSet.indexOf(f) !== -1) {
                                        filteredFormats.push(f);
                                    }
                                } else {
                                    // Preserve all video formats untouched
                                    filteredFormats.push(f);
                                }
                            }
                            streamingData.adaptiveFormats = filteredFormats;
                        }

                        var activeFormats = streamingData.adaptiveFormats;
                        var bestAudioFmt = null;
                        var bestScore = -1;
                        for (var idx = 0; idx < activeFormats.length; idx++) {
                            var cand = activeFormats[idx];
                            if (!cand || typeof cand !== 'object') continue;
                            var cMime = typeof cand.mimeType === 'string' ? cand.mimeType.toLowerCase() : '';
                            if (cMime.indexOf('audio/') !== 0) continue;
                            var cItag = Number(cand.itag || 0);
                            var cBr = Number(cand.averageBitrate || cand.bitrate || 0);
                            var isOpusCand = (cItag === 251 || cItag === 774 || cMime.indexOf('opus') !== -1);
                            var score = cBr + (isOpusCand ? 500000 : 0) + (cItag === 774 ? 200000 : (cItag === 251 ? 100000 : 0));
                            if (score > bestScore) {
                                bestScore = score;
                                bestAudioFmt = cand;
                            }
                        }
                        if (bestAudioFmt) {
                            notifyDetectedAudioTier(formatAudioTierBadge(bestAudioFmt, maxAudioEnabled));
                        }
                    }

                    function captureCaptionTracksFromPlayerResponse(obj) {
                        if (!obj || typeof obj !== 'object') return;
                        try {
                            var renderer = obj.captions && obj.captions.playerCaptionsTracklistRenderer;
                            var cTracks = renderer && renderer.captionTracks;
                            if (Array.isArray(cTracks)) {
                                var parsed = [];
                                var seen = Object.create(null);
                                for (var i = 0; i < cTracks.length; i++) {
                                    var ct = cTracks[i];
                                    if (!ct || !ct.languageCode) continue;
                                    var code = String(ct.languageCode).trim();
                                    var vss = String(ct.vssId || '').trim();
                                    var kind = String(ct.kind || '').trim();
                                    var key = vss || (code + ':' + kind);
                                    if (seen[key]) continue;
                                    seen[key] = true;
                                    var nameTxt = (ct.name && ct.name.simpleText) ||
                                        (ct.name && Array.isArray(ct.name.runs) && ct.name.runs[0] && ct.name.runs[0].text) ||
                                        code;
                                    parsed.push({
                                        languageCode: code,
                                        languageName: String(nameTxt),
                                        displayName: String(nameTxt),
                                        kind: kind,
                                        vss_id: vss,
                                        is_default: (i === 0)
                                    });
                                }
                                window.__vidtubeManifestCaptionTracks = parsed;
                                if (!Array.isArray(window.__vidtubeCaptionTracks) || window.__vidtubeCaptionTracks.length === 0) {
                                    window.__vidtubeCaptionTracks = parsed;
                                }
                                if (typeof window.__vidtubeNotifyCaptionState === 'function') {
                                    window.__vidtubeNotifyCaptionState();
                                }
                            }
                        } catch (_) {}
                    }

                    // 2. Deep targeted stripAds(obj) (depth-limited to avoid main-thread lag)
                    function stripAds(obj, depth) {
                        if (!obj || typeof obj !== 'object') return obj;
                        var d = typeof depth === 'number' ? depth : 0;
                        if (d > 4) return obj;
                        try {
                            delete obj.adPlacements;
                            delete obj.playerAds;
                            delete obj.adSlots;
                            delete obj.adBreakParams;
                            delete obj.adBreakHeartbeatParams;

                            if (obj.captions && typeof obj.captions === 'object') {
                                captureCaptionTracksFromPlayerResponse(obj);
                            }
                            if (obj.streamingData && typeof obj.streamingData === 'object') {
                                filterMaxAudioAdaptiveFormats(obj.streamingData);
                            }
                            if (obj.playerResponse && typeof obj.playerResponse === 'object') {
                                stripAds(obj.playerResponse, d + 1);
                            }
                            if (obj.response && typeof obj.response === 'object') {
                                stripAds(obj.response, d + 1);
                            }
                            if (Array.isArray(obj.onResponseReceivedEndpoints) && d < 2) {
                                for (var i = 0; i < obj.onResponseReceivedEndpoints.length; i++) {
                                    stripAds(obj.onResponseReceivedEndpoints[i], d + 1);
                                }
                            }
                            if (obj.contents && typeof obj.contents === 'object' && d < 2) {
                                stripAds(obj.contents, d + 1);
                            }
                        } catch (_) {}
                        return obj;
                    }

                    window.__bravoStripYtAds = stripAds;

                    // 2b. Fast-path JSON.parse indexOf check + Response.prototype.json pruning for IFrame & embedded player configs
                    try {
                        var origJsonParse = JSON.parse;
                        if (typeof origJsonParse === 'function' && !origJsonParse.__bravoHooked) {
                            var wrappedJsonParse = function(text, reviver) {
                                var parsed = origJsonParse.apply(this, arguments);
                                if (typeof text === 'string' && (
                                    text.indexOf('adPlacements') !== -1 ||
                                    text.indexOf('playerAds') !== -1 ||
                                    text.indexOf('adSlots') !== -1 ||
                                    text.indexOf('adBreakParams') !== -1 ||
                                    text.indexOf('adaptiveFormats') !== -1 ||
                                    text.indexOf('captionTracks') !== -1
                                )) {
                                    return stripAds(parsed, 0);
                                }
                                return parsed;
                            };
                            wrappedJsonParse.__bravoHooked = true;
                            JSON.parse = wrappedJsonParse;
                        }
                    } catch (_) {}

                    try {
                        if (typeof Response !== 'undefined' && Response.prototype && typeof Response.prototype.json === 'function' && !Response.prototype.json.__bravoHooked) {
                            var origRespJson = Response.prototype.json;
                            var wrappedRespJson = function() {
                                return origRespJson.apply(this, arguments).then(function(data) {
                                    return stripAds(data, 0);
                                });
                            };
                            wrappedRespJson.__bravoHooked = true;
                            Response.prototype.json = wrappedRespJson;
                        }
                    } catch (_) {}

                    // 3. Hook window.ytInitialPlayerResponse with configurable: true getter/setter
                    try {
                        var _ytInitialPlayerResponse = stripAds(window.ytInitialPlayerResponse, 0);
                        Object.defineProperty(window, 'ytInitialPlayerResponse', {
                            configurable: true,
                            enumerable: true,
                            get: function() {
                                return _ytInitialPlayerResponse;
                            },
                            set: function(val) {
                                _ytInitialPlayerResponse = stripAds(val, 0);
                            }
                        });
                    } catch (_) {}

                    // 4. Hook window.fetch for both string URLs and Request objects, cleaning content-encoding & content-length headers
                    try {
                        var origFetch = window.fetch;
                        if (typeof origFetch === 'function' && !origFetch.__bravoHooked) {
                            var wrappedFetch = async function(input, init) {
                                var url = typeof input === 'string' ? input : (input && input.url ? input.url : '');
                                var shouldStrip = url && (
                                    url.indexOf('/youtubei/v1/player') !== -1 ||
                                    url.indexOf('/youtubei/v1/next') !== -1 ||
                                    url.indexOf('/youtubei/v1/reel/reel_watch_sequence') !== -1
                                );
                                var response = await origFetch.apply(this, arguments);
                                if (!shouldStrip) return response;
                                try {
                                    var cloned = response.clone();
                                    var data = await cloned.json();
                                    stripAds(data, 0);
                                    var cleanHeaders = new Headers(response.headers);
                                    cleanHeaders.delete('content-encoding');
                                    cleanHeaders.delete('content-length');
                                    return new Response(JSON.stringify(data), {
                                        status: response.status,
                                        statusText: response.statusText,
                                        headers: cleanHeaders
                                    });
                                } catch (_) {
                                    return response;
                                }
                            };
                            wrappedFetch.__bravoHooked = true;
                            window.fetch = wrappedFetch;
                        }
                    } catch (_) {}

                    // 5. Hook XMLHttpRequest.prototype.open for /youtubei/v1/player and /youtubei/v1/next
                    try {
                        if (typeof XMLHttpRequest !== 'undefined' && XMLHttpRequest.prototype && !XMLHttpRequest.prototype.__bravoHooked) {
                            XMLHttpRequest.prototype.__bravoHooked = true;
                            var origOpen = XMLHttpRequest.prototype.open;
                            var protoRespTextDesc = Object.getOwnPropertyDescriptor(XMLHttpRequest.prototype, 'responseText');
                            var protoRespDesc = Object.getOwnPropertyDescriptor(XMLHttpRequest.prototype, 'response');

                            XMLHttpRequest.prototype.open = function(method, url) {
                                try {
                                    var urlStr = typeof url === 'string' ? url : (url ? String(url) : '');
                                    var isTargetXhr = urlStr.indexOf('/youtubei/v1/player') !== -1 ||
                                        urlStr.indexOf('/youtubei/v1/next') !== -1;
                                    this.__bravoIsYtTargetXhr = isTargetXhr;
                                    this.__bravoRawCache = null;
                                    this.__bravoCleanCache = null;

                                    if (isTargetXhr && !this.__bravoInstanceGettersDefined) {
                                        this.__bravoInstanceGettersDefined = true;
                                        var self = this;
                                        if (protoRespTextDesc && typeof protoRespTextDesc.get === 'function') {
                                            Object.defineProperty(self, 'responseText', {
                                                configurable: true,
                                                enumerable: true,
                                                get: function() {
                                                    var raw = protoRespTextDesc.get.call(self);
                                                    if (!self.__bravoIsYtTargetXhr || !raw || typeof raw !== 'string') {
                                                        return raw;
                                                    }
                                                    if (self.__bravoRawCache === raw && self.__bravoCleanCache !== null) {
                                                        return self.__bravoCleanCache;
                                                    }
                                                    try {
                                                        var parsed = JSON.parse(raw);
                                                        stripAds(parsed, 0);
                                                        var cleaned = JSON.stringify(parsed);
                                                        self.__bravoRawCache = raw;
                                                        self.__bravoCleanCache = cleaned;
                                                        return cleaned;
                                                    } catch (_) {
                                                        return raw;
                                                    }
                                                }
                                            });
                                        }
                                        if (protoRespDesc && typeof protoRespDesc.get === 'function') {
                                            Object.defineProperty(self, 'response', {
                                                configurable: true,
                                                enumerable: true,
                                                get: function() {
                                                    var raw = protoRespDesc.get.call(self);
                                                    if (!self.__bravoIsYtTargetXhr || !raw) {
                                                        return raw;
                                                    }
                                                    if (typeof raw === 'string') {
                                                        if (self.__bravoRawCache === raw && self.__bravoCleanCache !== null) {
                                                            return self.__bravoCleanCache;
                                                        }
                                                        try {
                                                            var parsed = JSON.parse(raw);
                                                            stripAds(parsed, 0);
                                                            var cleaned = JSON.stringify(parsed);
                                                            self.__bravoRawCache = raw;
                                                            self.__bravoCleanCache = cleaned;
                                                            return cleaned;
                                                        } catch (_) {
                                                            return raw;
                                                        }
                                                    } else if (typeof raw === 'object') {
                                                        return stripAds(raw, 0);
                                                    }
                                                    return raw;
                                                }
                                            });
                                        }
                                    }
                                } catch (_) {
                                    this.__bravoIsYtTargetXhr = false;
                                }
                                return origOpen.apply(this, arguments);
                            };
                        }
                    } catch (_) {}
                }

                // 6. MSE-Safe Instant Fallback Ad Skipper (Zero Waiting)
                if (window.__bravoYtZeroWaitSkipperInstalled) {
                    if (typeof window.__bravoYtBindPlayerAndVideo === 'function') {
                        window.__bravoYtBindPlayerAndVideo();
                    }
                    if (typeof window.__bravoYtEvaluateAdState === 'function') {
                        window.__bravoYtEvaluateAdState();
                    }
                    return;
                }
                window.__bravoYtZeroWaitSkipperInstalled = true;

                var wasAdShowing = false;
                var savedUserMutedState = null;
                var observedMoviePlayer = null;
                var boundVideoElement = null;
                var classObserverScheduled = false;

                var skipButtonSelector = [
                    '.ytp-skip-ad-button',
                    '.ytp-ad-skip-button',
                    '.ytp-ad-skip-button-modern',
                    'button[class*="skip-ad"]'
                ].join(', ');

                function clickVisibleSkipButtons(rootNode) {
                    var scope = rootNode || document;
                    var buttons = scope.querySelectorAll(skipButtonSelector);
                    for (var i = 0; i < buttons.length; i++) {
                        var btn = buttons[i];
                        if (btn && typeof btn.click === 'function') {
                            try { btn.click(); } catch (_) {}
                        }
                    }
                }

                function evaluateAdState() {
                    if (isBravoBrowserDuplicateSuppressed()) return;
                    var player = document.getElementById('movie_player');
                    if (!player) return;

                    if (observedMoviePlayer !== player) {
                        bindPlayerAndVideo();
                    }

                    var video = player.querySelector('video') || document.querySelector('video');
                    if (video && boundVideoElement !== video) {
                        bindVideoListeners(video);
                    }

                    var isAdActive = player.classList.contains('ad-showing') ||
                        player.classList.contains('ad-interrupting');

                    if (isAdActive) {
                        if (video) {
                            // 1. Save prior mute state once per ad, then mute <video>
                            if (!wasAdShowing) {
                                savedUserMutedState = Boolean(video.muted);
                            }
                            wasAdShowing = true;
                            try { video.muted = true; } catch (_) {}

                            // 2. Set playbackRate = 16 and seek to duration - 0.1 (MSE-safe) when duration > 0.2
                            try { video.playbackRate = 16; } catch (_) {}
                            var dur = video.duration;
                            if (Number.isFinite(dur) && dur > 0.2) {
                                try {
                                    video.currentTime = dur - 0.1;
                                } catch (_) {}
                            }
                            try {
                                var p = video.play();
                                if (p && typeof p.catch === 'function') {
                                    p.catch(function() {});
                                }
                            } catch (_) {}
                        } else {
                            wasAdShowing = true;
                        }

                        // 3. Click any visible skip button
                        clickVisibleSkipButtons(player);
                    } else if (wasAdShowing) {
                        // The instant .ad-showing / .ad-interrupting clears:
                        wasAdShowing = false;
                        if (video) {
                            try { video.playbackRate = 1.0; } catch (_) {}
                            if (savedUserMutedState !== null) {
                                try { video.muted = savedUserMutedState; } catch (_) {}
                                savedUserMutedState = null;
                            }
                            if (video.paused && !video.ended) {
                                try {
                                    var playPromise = video.play();
                                    if (playPromise && typeof playPromise.catch === 'function') {
                                        playPromise.catch(function() {});
                                    }
                                } catch (_) {}
                            }
                        }
                    }
                }

                function onDebouncedPlayerClassMutation() {
                    if (classObserverScheduled) return;
                    classObserverScheduled = true;
                    window.requestAnimationFrame(function() {
                        classObserverScheduled = false;
                        evaluateAdState();
                    });
                }

                var moviePlayerClassObserver = new MutationObserver(onDebouncedPlayerClassMutation);

                function onBoundVideoPause(e) {
                    var v = (e && e.target) || boundVideoElement;
                    if (v && typeof window.__bravoHandleUnexpectedVideoPause === 'function') {
                        window.__bravoHandleUnexpectedVideoPause(v);
                    }
                }

                function bindVideoListeners(video) {
                    if (!video || boundVideoElement === video) return;
                    if (boundVideoElement) {
                        try {
                            boundVideoElement.removeEventListener('loadedmetadata', evaluateAdState);
                            boundVideoElement.removeEventListener('durationchange', evaluateAdState);
                            boundVideoElement.removeEventListener('playing', evaluateAdState);
                            boundVideoElement.removeEventListener('pause', onBoundVideoPause);
                        } catch (_) {}
                    }
                    boundVideoElement = video;
                    try {
                        video.addEventListener('loadedmetadata', evaluateAdState, { passive: true });
                        video.addEventListener('durationchange', evaluateAdState, { passive: true });
                        video.addEventListener('playing', evaluateAdState, { passive: true });
                        video.addEventListener('pause', onBoundVideoPause, { passive: true });
                    } catch (_) {}
                }

                function bindPlayerAndVideo() {
                    var player = document.getElementById('movie_player');
                    if (player && observedMoviePlayer !== player) {
                        try {
                            moviePlayerClassObserver.disconnect();
                            observedMoviePlayer = player;
                            moviePlayerClassObserver.observe(player, {
                                attributes: true,
                                attributeFilter: ['class']
                            });
                        } catch (_) {}
                    }
                    var video = (player && player.querySelector('video')) || document.querySelector('video');
                    if (video) {
                        bindVideoListeners(video);
                    }
                }

                function onCapturedMediaEvent(e) {
                    var t = e && e.target;
                    if (t && t.tagName === 'VIDEO') {
                        if (boundVideoElement !== t) {
                            bindVideoListeners(t);
                        }
                        if (!observedMoviePlayer) {
                            bindPlayerAndVideo();
                        }
                        evaluateAdState();
                    }
                }

                document.addEventListener('loadedmetadata', onCapturedMediaEvent, true);
                document.addEventListener('durationchange', onCapturedMediaEvent, true);
                document.addEventListener('playing', onCapturedMediaEvent, true);

                window.addEventListener('yt-navigate-finish', function() {
                    bindPlayerAndVideo();
                    evaluateAdState();
                }, { passive: true });

                window.addEventListener('DOMContentLoaded', function() {
                    bindPlayerAndVideo();
                    evaluateAdState();
                }, { passive: true });

                window.__bravoYtBindPlayerAndVideo = bindPlayerAndVideo;
                window.__bravoYtEvaluateAdState = evaluateAdState;

                bindPlayerAndVideo();
                evaluateAdState();
            } catch (_) {}
        })();
    """.trimIndent()

    val AD_SHIELD_SCRIPT: String = """
        (function() {
            try {
                // Ensure pre-parse manifest stripping hooks & MSE-safe instant skipper are active on YouTube
                ${DOCUMENT_START_YOUTUBE_SANITIZER_SCRIPT}

                // Cosmetic CSS injection: NEVER hide #movie_player or <video>.
                // Only hide feed/banner ad cards and intrusive Cookie/GDPR consent overlays.
                var styleId = '__bravo_ad_shield_css';
                if (!document.getElementById(styleId)) {
                    var style = document.createElement('style');
                    style.id = styleId;
                    style.type = 'text/css';
                    var adSelectors = [
                        'ytm-promoted-sparkles-web-renderer',
                        'ytd-ad-slot-renderer',
                        'ad-slot-renderer',
                        '#player-ads',
                        '.ytp-ad-overlay-container',
                        '[id*="google_ads"]',
                        '.adsbygoogle',
                        'ytd-promoted-sparkles-web-renderer',
                        'ytd-in-feed-ad-layout-renderer',
                        'ytd-display-ad-renderer',
                        'ytd-banner-promo-renderer',
                        'ytd-companion-slot-renderer',
                        'ytm-promoted-video-renderer',
                        'ytm-companion-ad-renderer'
                    ];
                    var cookieSelectors = [
                        '#onetrust-consent-sdk',
                        '#onetrust-banner-sdk',
                        '.onetrust-pc-dark-filter',
                        '#CybotCookiebotDialog',
                        '#CybotCookiebotDialogBodyUnderlay',
                        '[id*="onetrust"]',
                        '[id*="CybotCookiebot"]',
                        '.cc-window',
                        '.cc-banner',
                        '.cc-revoke',
                        '[class*="cookie-banner"]',
                        '[class*="cookie-consent"]',
                        '[class*="cookie-notice"]',
                        '[id*="cookie-banner"]',
                        '[id*="cookie-consent"]',
                        '[id*="cookie-notice"]',
                        'div[id*="cookie"][class*="banner"]',
                        'div[id*="cookie"][class*="modal"]',
                        'div[id*="cookie"][class*="overlay"]',
                        '[aria-label*="cookie" i][role="dialog"]',
                        '[aria-label*="cookie" i][role="region"]',
                        '[aria-label*="cookie" i][class*="banner"]',
                        '.fc-consent-root',
                        '.qc-cmp2-container'
                    ];
                    style.textContent = adSelectors.concat(cookieSelectors).join(', ') +
                        ' { display: none !important; visibility: hidden !important; height: 0 !important; min-height: 0 !important; opacity: 0 !important; pointer-events: none !important; } ' +
                        'html, body { overflow: auto !important; }';
                    var target = document.head || document.documentElement;
                    if (target) {
                        target.appendChild(style);
                    }
                }

                // One-shot non-blocking cookie banner & scroll-lock cleanup
                if (!window.__bravoCookieCleanupDone) {
                    window.__bravoCookieCleanupDone = true;
                    try {
                        var body = document.body;
                        var html = document.documentElement;
                        if (body) {
                            body.classList.remove('modal-open', 'no-scroll', 'overflow-hidden', 'cookie-modal-open');
                            body.style.setProperty('overflow', 'auto', 'important');
                        }
                        if (html) {
                            html.style.setProperty('overflow', 'auto', 'important');
                        }
                    } catch (_) {}
                }
            } catch (_) {}
        })();
    """.trimIndent()
}
