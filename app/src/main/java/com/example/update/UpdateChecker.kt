package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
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
import okhttp3.Call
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
    data class ReadyToInstall(
        val info: AppUpdateInfo,
        val apkFile: File
    ) : UpdatePopupState()
    data class NeedInstallPermission(
        val info: AppUpdateInfo,
        val apkFile: File
    ) : UpdatePopupState()
    data class DownloadError(
        val info: AppUpdateInfo,
        val message: String
    ) : UpdatePopupState()
    data class Error(val message: String) : UpdatePopupState()
}

data class UpdateUiState(
    val isPopupVisible: Boolean = false,
    val isUpdateAvailable: Boolean = false,
    val remoteUpdateInfo: AppUpdateInfo? = null,
    val popupState: UpdatePopupState = UpdatePopupState.Checking,
    val isStatusBannerDismissed: Boolean = false
)

object UpdateChecker {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var checkJob: Job? = null
    private var downloadJob: Job? = null

    @Volatile
    private var activeDownloadCall: Call? = null

    @Volatile
    private var isHostForeground: Boolean = false

    private var hasRunSilentLaunchCheck: Boolean = false

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    fun setHostForeground(inForeground: Boolean) {
        isHostForeground = inForeground
    }

    fun isDownloadInProgress(): Boolean {
        return downloadJob?.isActive == true || _state.value.popupState is UpdatePopupState.Downloading
    }

    fun dismissStatusBanner() {
        _state.value = _state.value.copy(isStatusBannerDismissed = true)
    }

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
                // Never overwrite an active download, ready-to-install APK, or permission prompt
                val preservePopupState = current.popupState is UpdatePopupState.Downloading ||
                    current.popupState is UpdatePopupState.ReadyToInstall ||
                    current.popupState is UpdatePopupState.NeedInstallPermission
                _state.value = current.copy(
                    isUpdateAvailable = updateAvailable,
                    remoteUpdateInfo = info,
                    popupState = if (preservePopupState) {
                        current.popupState
                    } else if (updateAvailable) {
                        UpdatePopupState.UpdateAvailable(info)
                    } else {
                        UpdatePopupState.UpToDate
                    }
                )
            }
        }
    }

    /**
     * Opens the in-tree Update popup.
     * - If an update download is currently running, shows live download progress without starting a second download.
     * - If an APK is already downloaded and ready (or waiting for install permission / retry), displays it directly.
     * - Otherwise performs a fresh cache-busted `checkForUpdates()`.
     */
    fun openUpdatePopup() {
        val current = _state.value
        val activeState = current.popupState
        if (downloadJob?.isActive == true ||
            activeState is UpdatePopupState.Downloading ||
            activeState is UpdatePopupState.NeedInstallPermission ||
            activeState is UpdatePopupState.DownloadError
        ) {
            _state.value = current.copy(isPopupVisible = true)
            return
        }
        if (activeState is UpdatePopupState.ReadyToInstall &&
            activeState.apkFile.exists() &&
            activeState.apkFile.length() > 0L
        ) {
            _state.value = current.copy(isPopupVisible = true)
            return
        }
        _state.value = current.copy(isPopupVisible = true)
        checkForUpdates()
    }

    /**
     * Hides the Update popup WITHOUT cancelling any active background download.
     * Only [cancelDownload] explicitly stops an in-progress update download.
     */
    fun closeUpdatePopup() {
        _state.value = _state.value.copy(isPopupVisible = false)
    }

    /**
     * Manual or popup-triggered update check against `UPDATE_JSON_URL` with cache-busting query
     * parameter (`?t=...`) and `Cache-Control: no-cache, no-store` header on `Dispatchers.IO`.
     * Never cancels an active APK download.
     */
    fun checkForUpdates() {
        if (isDownloadInProgress()) {
            return
        }
        checkJob?.cancel()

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
                if (isDownloadInProgress()) return@onSuccess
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
                if (err is CancellationException || isDownloadInProgress()) return@onFailure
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
     * Downloads `info.apkUrl` reliably in the background backed by [UpdateDownloadService] (`dataSync` FGS),
     * streaming live progress to both Compose UI and Android's notification bar.
     * - Deduplicated: calling while a download is already running never starts a second download.
     * - Closing the popup lets the download continue uninterrupted until completion or explicit [cancelDownload].
     */
    fun downloadAndInstallUpdate(context: Context, info: AppUpdateInfo) {
        val appContext = context.applicationContext
        if (downloadJob?.isActive == true) {
            // Already downloading — simply surface the existing live progress state
            _state.value = _state.value.copy(isPopupVisible = true)
            return
        }

        UpdateDownloadService.cancelResultNotification(appContext)
        UpdateDownloadService.startForegroundDownload(appContext, info.versionName)

        _state.value = _state.value.copy(
            isUpdateAvailable = true,
            remoteUpdateInfo = info,
            isStatusBannerDismissed = false,
            popupState = UpdatePopupState.Downloading(
                info = info,
                progressPercent = 0,
                downloadedMb = 0f,
                totalMb = 0f
            )
        )

        downloadJob = scope.launch {
            var tempFileRef: File? = null
            runCatching {
                val targetFile = withContext(Dispatchers.IO) {
                    val updatesDir = File(appContext.cacheDir, "updates")
                    if (!updatesDir.exists()) {
                        updatesDir.mkdirs()
                    }
                    val tempFile = File(updatesDir, "VidTube-update.apk.part")
                    tempFileRef = tempFile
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
                        .readTimeout(90, TimeUnit.SECONDS)
                        .build()

                    val call = downloadClient.newCall(request)
                    activeDownloadCall = call
                    try {
                        call.execute().use { response ->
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
                                    var lastNotifEmitMs = 0L
                                    var lastNotifPct = -1

                                    while (true) {
                                        if (!isActive) {
                                            throw CancellationException("Download cancelled")
                                        }
                                        val read = input.read(buffer)
                                        if (read == -1) break
                                        output.write(buffer, 0, read)
                                        downloadedBytes += read

                                        val now = System.currentTimeMillis()
                                        val downloadedMb = downloadedBytes.toFloat() / (1024f * 1024f)
                                        val pct = if (totalBytes > 0L) {
                                            ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                        } else {
                                            0
                                        }
                                        val isComplete = totalBytes > 0L && downloadedBytes >= totalBytes

                                        if (now - lastUiEmitMs >= 100L || isComplete) {
                                            lastUiEmitMs = now
                                            _state.value = _state.value.copy(
                                                popupState = UpdatePopupState.Downloading(
                                                    info = info,
                                                    progressPercent = pct,
                                                    downloadedMb = downloadedMb,
                                                    totalMb = totalMb
                                                )
                                            )
                                        }

                                        val pctJumped = totalBytes > 0L && (pct - lastNotifPct >= 2)
                                        if (now - lastNotifEmitMs >= 450L || pctJumped || isComplete) {
                                            lastNotifEmitMs = now
                                            lastNotifPct = pct
                                            UpdateDownloadService.updateProgressNotification(
                                                context = appContext,
                                                versionName = info.versionName,
                                                progressPercent = pct,
                                                downloadedMb = downloadedMb,
                                                totalMb = totalMb
                                            )
                                        }
                                    }
                                    output.flush()
                                }
                            }
                        }
                    } finally {
                        if (activeDownloadCall === call) {
                            activeDownloadCall = null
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

                UpdateDownloadService.stopForegroundDownload(appContext)
                downloadJob = null

                _state.value = _state.value.copy(
                    isStatusBannerDismissed = false,
                    popupState = UpdatePopupState.ReadyToInstall(
                        info = info,
                        apkFile = targetFile
                    )
                )

                val appIsInForegroundNow = isHostForeground &&
                    ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)

                if (appIsInForegroundNow) {
                    installDownloadedApkOrPromptPermission(appContext, info, targetFile)
                } else {
                    UpdateDownloadService.postUpdateReadyNotification(appContext, info.versionName)
                }
            }.onFailure { err ->
                UpdateDownloadService.stopForegroundDownload(appContext)
                downloadJob = null
                runCatching { tempFileRef?.delete() }

                if (err is CancellationException) {
                    _state.value = _state.value.copy(
                        popupState = UpdatePopupState.UpdateAvailable(info)
                    )
                    return@onFailure
                }

                val friendlyMessage = "Failed to download VidTube v${info.versionName}. Check your internet connection and tap Retry."
                _state.value = _state.value.copy(
                    isStatusBannerDismissed = false,
                    popupState = UpdatePopupState.DownloadError(
                        info = info,
                        message = friendlyMessage
                    )
                )

                val appIsInForegroundNow = isHostForeground &&
                    ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                if (!appIsInForegroundNow) {
                    UpdateDownloadService.postDownloadFailedNotification(
                        context = appContext,
                        versionName = info.versionName,
                        reason = friendlyMessage
                    )
                }
            }
        }
    }

    /**
     * Explicitly cancels an in-progress update download (only called from the "Cancel Download"
     * button in the Update popup or the "Cancel" action on the download notification).
     */
    fun cancelDownload(context: Context? = null) {
        val currentPopup = _state.value.popupState
        runCatching { activeDownloadCall?.cancel() }
        activeDownloadCall = null
        downloadJob?.cancel()
        downloadJob = null
        if (context != null) {
            UpdateDownloadService.stopForegroundDownload(context)
            UpdateDownloadService.cancelResultNotification(context)
            runCatching {
                File(File(context.applicationContext.cacheDir, "updates"), "VidTube-update.apk.part").delete()
            }
        }
        if (currentPopup is UpdatePopupState.Downloading) {
            _state.value = _state.value.copy(
                popupState = UpdatePopupState.UpdateAvailable(currentPopup.info)
            )
        }
    }

    /**
     * Invoked when the user taps the "Update Ready — Tap to Install" notification.
     * Launches the Android installer directly if the downloaded APK is ready, otherwise opens the popup.
     */
    fun installReadyUpdateIfAvailable(context: Context) {
        val appContext = context.applicationContext
        UpdateDownloadService.cancelResultNotification(appContext)
        val currentState = _state.value.popupState
        when (currentState) {
            is UpdatePopupState.ReadyToInstall -> {
                installDownloadedApkOrPromptPermission(appContext, currentState.info, currentState.apkFile)
            }
            is UpdatePopupState.NeedInstallPermission -> {
                installDownloadedApkOrPromptPermission(appContext, currentState.info, currentState.apkFile)
            }
            else -> {
                val cachedApk = File(File(appContext.cacheDir, "updates"), "VidTube-update.apk")
                val cachedInfo = _state.value.remoteUpdateInfo
                if (cachedInfo != null && cachedApk.exists() && cachedApk.length() > 0L) {
                    installDownloadedApkOrPromptPermission(appContext, cachedInfo, cachedApk)
                } else {
                    openUpdatePopup()
                }
            }
        }
    }

    fun installDownloadedApkOrPromptPermission(
        context: Context,
        info: AppUpdateInfo,
        apkFile: File
    ) {
        val appContext = context.applicationContext
        UpdateDownloadService.cancelResultNotification(appContext)

        if (!apkFile.exists() || apkFile.length() <= 0L) {
            _state.value = _state.value.copy(
                isStatusBannerDismissed = false,
                popupState = UpdatePopupState.DownloadError(
                    info = info,
                    message = "Downloaded APK file was not found. Tap Retry Download to fetch it again."
                )
            )
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !appContext.packageManager.canRequestPackageInstalls()
        ) {
            _state.value = _state.value.copy(
                isPopupVisible = true,
                isStatusBannerDismissed = false,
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
            // Keep ReadyToInstall available (with banner hidden) in case user backs out of installer
            _state.value = _state.value.copy(
                isPopupVisible = false,
                isStatusBannerDismissed = true,
                popupState = UpdatePopupState.ReadyToInstall(info = info, apkFile = apkFile)
            )
        }.onFailure {
            _state.value = _state.value.copy(
                isPopupVisible = true,
                isStatusBannerDismissed = false,
                popupState = UpdatePopupState.DownloadError(
                    info = info,
                    message = "Unable to launch Android package installer. Tap Retry or Install again."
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
