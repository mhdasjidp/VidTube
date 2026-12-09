package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelog: List<String>,
    val publishedAt: String
)

sealed class UpdatePopupState {
    data object Checking : UpdatePopupState()
    data object UpToDate : UpdatePopupState()
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdatePopupState()
    data class Downloading(
        val info: AppUpdateInfo,
        val progressPercent: Int,
        val downloadedMb: Float,
        val totalMb: Float
    ) : UpdatePopupState()
    data class NeedInstallPermission(
        val info: AppUpdateInfo,
        val apkFile: File
    ) : UpdatePopupState()
    data class Error(val message: String) : UpdatePopupState()
}

data class UpdateUiState(
    val isPopupVisible: Boolean = false,
    val isUpdateAvailable: Boolean = false,
    val remoteUpdateInfo: AppUpdateInfo? = null,
    val popupState: UpdatePopupState = UpdatePopupState.Checking
)

object UpdateChecker {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var checkJob: Job? = null
    private var downloadJob: Job? = null
    private var hasRunSilentLaunchCheck: Boolean = false

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    /**
     * Runs once on app launch off the main thread (`Dispatchers.IO`).
     * Swallows all network/configuration exceptions quietly so offline users never see error banners.
     */
    fun triggerSilentLaunchCheckOnce() {
        if (hasRunSilentLaunchCheck) return
        hasRunSilentLaunchCheck = true
        if (UpdateConfig.isPlaceholderRepository()) return

        scope.launch {
            runCatching {
                val info = fetchRemoteUpdateInfoIo()
                val updateAvailable = info.versionCode > BuildConfig.VERSION_CODE
                val current = _state.value
                _state.value = current.copy(
                    isUpdateAvailable = updateAvailable,
                    remoteUpdateInfo = info,
                    popupState = if (updateAvailable) {
                        UpdatePopupState.UpdateAvailable(info)
                    } else {
                        UpdatePopupState.UpToDate
                    }
                )
            }
        }
    }

    /**
     * Opens the in-tree Update popup and always triggers a fresh `checkForUpdates()` so the
     * latest live `changelog` array and version metadata from `UPDATE_JSON_URL` replace any
     * previously cached in-memory `AppUpdateInfo`.
     */
    fun openUpdatePopup() {
        _state.value = _state.value.copy(isPopupVisible = true)
        checkForUpdates()
    }

    fun closeUpdatePopup() {
        cancelDownload()
        _state.value = _state.value.copy(isPopupVisible = false)
    }

    /**
     * Manual or popup-triggered update check against `UPDATE_JSON_URL` with cache-busting query
     * parameter (`?t=...`) and `Cache-Control: no-cache, no-store` header on `Dispatchers.IO`.
     * Replaces the in-memory `AppUpdateInfo` cleanly on every check.
     */
    fun checkForUpdates() {
        checkJob?.cancel()
        downloadJob?.cancel()

        if (UpdateConfig.isPlaceholderRepository()) {
            _state.value = _state.value.copy(
                isUpdateAvailable = false,
                remoteUpdateInfo = null,
                popupState = UpdatePopupState.Error(
                    "Update repository is not configured yet. Set GITHUB_OWNER and GITHUB_REPO in UpdateConfig.kt."
                )
            )
            return
        }

        _state.value = _state.value.copy(
            remoteUpdateInfo = null,
            popupState = UpdatePopupState.Checking
        )

        checkJob = scope.launch {
            runCatching {
                fetchRemoteUpdateInfoIo()
            }.onSuccess { info ->
                val updateAvailable = info.versionCode > BuildConfig.VERSION_CODE
                _state.value = _state.value.copy(
                    isUpdateAvailable = updateAvailable,
                    remoteUpdateInfo = info,
                    popupState = if (updateAvailable) {
                        UpdatePopupState.UpdateAvailable(info)
                    } else {
                        UpdatePopupState.UpToDate
                    }
                )
            }.onFailure { err ->
                if (err is CancellationException) return@onFailure
                _state.value = _state.value.copy(
                    popupState = UpdatePopupState.Error(
                        "Could not reach the update server. Check your internet connection."
                    )
                )
            }
        }
    }

    private suspend fun fetchRemoteUpdateInfoIo(): AppUpdateInfo = withContext(Dispatchers.IO) {
        val baseUrl = UpdateConfig.updateJsonUrl
        val separator = if (baseUrl.contains("?")) "&" else "?"
        val cacheBustedUrl = "$baseUrl${separator}t=${System.currentTimeMillis()}"

        val connection = (java.net.URL(cacheBustedUrl).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "GET"
            useCaches = false
            defaultUseCaches = false
            connectTimeout = 10_000
            readTimeout = 10_000
            instanceFollowRedirects = true
            setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
            setRequestProperty("Pragma", "no-cache")
            setRequestProperty("Expires", "0")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw IllegalStateException("HTTP $responseCode")
            }
            val bodyText = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }.trim()
            if (bodyText.isEmpty()) {
                throw IllegalStateException("Empty update.json payload")
            }
            parseUpdateJson(bodyText)
        } finally {
            connection.disconnect()
        }
    }

    internal fun parseUpdateJson(rawJson: String): AppUpdateInfo {
        val obj = JSONObject(rawJson)
        val versionCode = obj.optInt("versionCode", 0)
        val versionName = obj.optString("versionName", "").trim()
        val apkUrl = obj.optString("apkUrl", "").trim()
        val publishedAt = obj.optString("publishedAt", "").trim()

        val changelogList = mutableListOf<String>()
        val changelogArray = obj.optJSONArray("changelog")
        if (changelogArray != null) {
            for (i in 0 until changelogArray.length()) {
                val line = changelogArray.optString(i, "").trim()
                if (line.isNotEmpty()) {
                    changelogList.add(line)
                }
            }
        }

        if (versionCode <= 0 || versionName.isEmpty() || apkUrl.isEmpty()) {
            throw IllegalArgumentException("Invalid update.json fields")
        }

        return AppUpdateInfo(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = apkUrl,
            changelog = if (changelogList.isNotEmpty()) {
                changelogList
            } else {
                listOf("Bug fixes and stability improvements in v$versionName")
            },
            publishedAt = publishedAt
        )
    }

    /**
     * Downloads `info.apkUrl` with cache-busting timestamp and redirect following on `Dispatchers.IO`
     * into `File(context.cacheDir, "updates/VidTube-update.apk")`, updating live progress on UI,
     * then verifies permission and launches the package installer.
     */
    fun downloadAndInstallUpdate(context: Context, info: AppUpdateInfo) {
        val appContext = context.applicationContext
        downloadJob?.cancel()

        _state.value = _state.value.copy(
            popupState = UpdatePopupState.Downloading(
                info = info,
                progressPercent = 0,
                downloadedMb = 0f,
                totalMb = 0f
            )
        )

        downloadJob = scope.launch {
            runCatching {
                val targetFile = withContext(Dispatchers.IO) {
                    val updatesDir = File(appContext.cacheDir, "updates")
                    if (!updatesDir.exists()) {
                        updatesDir.mkdirs()
                    }
                    val tempFile = File(updatesDir, "VidTube-update.apk.part")
                    val finalApkFile = File(updatesDir, "VidTube-update.apk")
                    if (tempFile.exists()) tempFile.delete()

                    val separator = if (info.apkUrl.contains("?")) "&" else "?"
                    val downloadUrl = "${info.apkUrl}${separator}t=${System.currentTimeMillis()}"

                    val request = Request.Builder()
                        .url(downloadUrl)
                        .cacheControl(CacheControl.FORCE_NETWORK)
                        .header("Cache-Control", "no-cache, no-store, must-revalidate")
                        .header("Pragma", "no-cache")
                        .build()

                    val downloadClient = httpClient.newBuilder()
                        .readTimeout(60, TimeUnit.SECONDS)
                        .build()

                    downloadClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            throw IllegalStateException("Download failed (HTTP ${response.code})")
                        }
                        val body = response.body
                            ?: throw IllegalStateException("Empty APK response")
                        val totalBytes = body.contentLength()
                        val totalMb = if (totalBytes > 0L) {
                            totalBytes.toFloat() / (1024f * 1024f)
                        } else {
                            0f
                        }

                        body.byteStream().use { input ->
                            FileOutputStream(tempFile).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                var downloadedBytes = 0L
                                var lastUiEmitMs = 0L

                                while (true) {
                                    if (!isActive) {
                                        throw CancellationException("Download cancelled")
                                    }
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    downloadedBytes += read

                                    val now = System.currentTimeMillis()
                                    if (now - lastUiEmitMs >= 75L || (totalBytes > 0L && downloadedBytes == totalBytes)) {
                                        lastUiEmitMs = now
                                        val downloadedMb = downloadedBytes.toFloat() / (1024f * 1024f)
                                        val pct = if (totalBytes > 0L) {
                                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                        } else {
                                            0
                                        }
                                        _state.value = _state.value.copy(
                                            popupState = UpdatePopupState.Downloading(
                                                info = info,
                                                progressPercent = pct,
                                                downloadedMb = downloadedMb,
                                                totalMb = totalMb
                                            )
                                        )
                                    }
                                }
                                output.flush()
                            }
                        }
                    }

                    if (!tempFile.exists() || tempFile.length() <= 0L) {
                        throw IllegalStateException("Downloaded APK file is empty")
                    }
                    if (finalApkFile.exists()) {
                        finalApkFile.delete()
                    }
                    if (!tempFile.renameTo(finalApkFile)) {
                        tempFile.copyTo(finalApkFile, overwrite = true)
                        tempFile.delete()
                    }
                    if (!finalApkFile.exists() || finalApkFile.length() <= 0L) {
                        throw IllegalStateException("Unable to save downloaded APK")
                    }
                    finalApkFile
                }

                installDownloadedApkOrPromptPermission(appContext, info, targetFile)
            }.onFailure { err ->
                if (err is CancellationException) {
                    _state.value = _state.value.copy(
                        popupState = UpdatePopupState.UpdateAvailable(info)
                    )
                    return@onFailure
                }
                _state.value = _state.value.copy(
                    popupState = UpdatePopupState.Error(
                        "Failed to download update APK. Check your connection and try again."
                    )
                )
            }
        }
    }

    fun cancelDownload() {
        val currentPopup = _state.value.popupState
        downloadJob?.cancel()
        downloadJob = null
        if (currentPopup is UpdatePopupState.Downloading) {
            _state.value = _state.value.copy(
                popupState = UpdatePopupState.UpdateAvailable(currentPopup.info)
            )
        }
    }

    fun installDownloadedApkOrPromptPermission(
        context: Context,
        info: AppUpdateInfo,
        apkFile: File
    ) {
        val appContext = context.applicationContext
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            _state.value = _state.value.copy(
                popupState = UpdatePopupState.Error("Downloaded APK file was not found. Please retry.")
            )
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            _state.value = _state.value.copy(
                isPopupVisible = true,
                popupState = UpdatePopupState.NeedInstallPermission(
                    info = info,
                    apkFile = apkFile
                )
            )
            openUnknownSourcesSettings(appContext)
            return
        }

        runCatching {
            val authority = "${appContext.packageName}.fileprovider"
            val apkUri = FileProvider.getUriForFile(appContext, authority, apkFile)
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(installIntent)
            _state.value = _state.value.copy(
                isPopupVisible = false,
                popupState = UpdatePopupState.UpdateAvailable(info)
            )
        }.onFailure {
            _state.value = _state.value.copy(
                popupState = UpdatePopupState.Error(
                    "Unable to launch Android package installer."
                )
            )
        }
    }

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }
}
