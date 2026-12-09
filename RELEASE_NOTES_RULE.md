# VidTube Automated Release Notes Rule

OVERWRITE-ONLY RULE: Before every build, DELETE every existing line in `changelog.txt` and write ONLY 1–4 short bullets describing what changed in the current prompt/turn. NEVER keep, copy, or append bullets from previous updates or older versions.

Before every `./gradlew assembleDebug` build, overwrite `changelog.txt` with 2–5 concise bullet points describing ONLY the new features or bug fixes made in the current turn so `exportVidTubeApk` embeds fresh What's New notes into `exported_apk/apk-version.json` automatically.

## How the Zero-Manual-Edit Pipeline Works

1. **`changelog.txt` (Root — Overwrite-Only):** Overwritten in AI Studio on each turn with ONLY the latest release notes bullets for that specific build. Older bullets are deleted completely.
2. **`exportVidTubeApk` (`app/build.gradle.kts` — Top-Section-Only Parser):** Runs automatically after `assembleDebug`, reads only the first/newest section of `changelog.txt` (stopping immediately if a second `##` header is ever encountered), and writes `versionCode`, `versionName`, `publishedAt`, and the JSON `"changelog"` array directly into `exported_apk/apk-version.json` before incrementing `version.properties` for the next build.
3. **GitHub Pages Publisher (`.github/workflows/publish-vidtube-update.yml` — Recycled-Changelog Guard):** Reads `exported_apk/apk-version.json` as the primary single source of truth, compares against `HEAD~1:exported_apk/apk-version.json` to ensure stale release notes from a previous version are never repeated when `versionCode` increases, and publishes strictly the current release's bullets to `_site/update.json` and `_site/index.html`.
