# VidTube Non-Regression Rules

Strictly follow these rules on **every** task without exception.

---

## 1. Surgical Diffs Only
- **Never rewrite or refactor unrelated files.** Modify only the exact lines and files required for the user's request.
- **Isolate new features:** When adding or fixing a feature (e.g., Shorts, Music, Channel tabs, Settings), keep its UI and logic in its own isolated composable/repository file.
- **Do NOT touch regular video player internals**—including touch/gesture handlers (`buildPlayerGestureModifier`), player controls overlay (`controlsVisible` / `shouldShowFullControls`), or Compose `zIndex` stacking in `BravoNativeYouTubePlayer.kt`—unless the user explicitly asks to modify them.

---

## 2. Protected Core Features (Never Break)
- **Single Permanently Mounted `BackgroundAwareWebView`:** Keep one zero-detach `BackgroundAwareWebView` (Slot A) for regular video playback, thumbnail-only mini-player (`webView.alpha = 0f` only when minimized), portrait, tablet 2-column, fullscreen, PiP, and screen-lock / background audio (`LAYER_TYPE_NONE`, `android:hardwareAccelerated="true"`, zero `translateZ` hacks, zero opaque `#000` wrappers over `<video>`). Any temporary Shorts preload WebView (Slot B) must exist strictly while Shorts is open and be destroyed immediately on exit.
- **Tap-to-Toggle Player Controls Strictly Above WebView:** Keep WebView `AndroidView` surfaces strictly below `zIndex(1f)` (`0f`/`0.2f`) and keep the Audio-Only backdrop (`1f`), transparent tap/swipe/2x gesture layer (`2f`), and player controls overlay (`3f` — Play/Pause, Seekbar, `-10s`/`+10s`, Quality, Speed, Captions, Fullscreen, PiP) strictly above the WebView, with 3-second auto-hide while playing.
- **Strictly 5 Bottom Navigation Tabs:** `Home`, `Subscriptions`, `History`, `Watch Later` (with `My Playlists`), and `Liked`. Never add a 6th tab.
- **In-Tree Compose Overlays Only:** Never use `ModalBottomSheet`, `DropdownMenu`, or `Popup`. Use dark frosted in-tree Compose surfaces (`Color(0xCC11161F)` + `Color.White`).
- **Build, Shrinking, Signing & Single-APK Export:**
  - Preserve `applicationId` (`com.aistudio.obsidian.oknnoj.videos`), `Bravo*` symbols, `debug.keystore*`, `debugConfig` signing, `.github/workflows/`, `app/google-services.json`, `VidTubeMessagingService`, and `UpdateConfig.kt`.
  - Keep R8 shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) and all keep-rules in `app/proguard-rules.pro` protecting WebView JS bridges, JSON/API models, MediaSession, Firebase messaging, and the GitHub updater.
  - Before finishing any code change: overwrite root `changelog.txt` with only that build's concise bullet(s), build and export strictly `exported_apk/VidTube-latest.apk`, delete all intermediate APKs in `app/build/outputs/apk/`, and confirm via `find . -name "*.apk"` that only `exported_apk/VidTube-latest.apk` exists.

---

## 3. Pre-Build Self-Check
Before finishing any task:
1. Verify via diff/inspection that no protected file, `zIndex` hierarchy, WebView lifecycle invariant, or touch/visibility condition was accidentally altered.
2. Confirm all build, signing (`apksigner verify`), and single-APK checks pass whenever code was modified.
3. Explicitly list the exact files modified or created in the final summary.
