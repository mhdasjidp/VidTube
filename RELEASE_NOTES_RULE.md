# VidTube Automated Release Notes Rule

Before every `./gradlew assembleDebug` build, overwrite `changelog.txt` with 2–5 concise bullet points describing ONLY the new features or bug fixes made in the current turn so `exportVidTubeApk` embeds fresh What's New notes into `exported_apk/apk-version.json` automatically.

## How the Zero-Manual-Edit Pipeline Works

1. **`changelog.txt` (Root):** Updated in AI Studio on each turn with ONLY the latest release notes bullets.
2. **`exportVidTubeApk` (`app/build.gradle.kts`):** Runs automatically after `assembleDebug`, reads `changelog.txt`, and writes `versionCode`, `versionName`, `publishedAt`, and the JSON `"changelog"` array directly into `exported_apk/apk-version.json` before incrementing `version.properties` for the next build.
3. **GitHub Pages Publisher (`.github/workflows/publish-vidtube-update.yml`):** Reads `exported_apk/apk-version.json` as the primary single source of truth and copies `versionCode`, `versionName`, and `changelog` directly into `_site/update.json` and `_site/index.html`.
