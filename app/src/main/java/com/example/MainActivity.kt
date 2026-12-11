package com.example

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.ui.components.NativeYouTubePlayerEngine
import com.example.ui.screens.VideosHubScreen
import com.example.ui.screens.openUrlInBravoOrExternalBrowser
import com.example.ui.theme.BravoTheme
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.update.UpdateChecker
import com.example.update.VidTubeMessagingService
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {

    private val backgroundMediaObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            NativeYouTubePlayerEngine.notifyAppBackgrounded(
                inBackground = false,
                allowBackgroundPlayback = true
            )
        }

        override fun onStop(owner: LifecycleOwner) {
            NativeYouTubePlayerEngine.notifyAppBackgrounded(
                inBackground = true,
                allowBackgroundPlayback = true
            )
            val nativeState = NativeYouTubePlayerEngine.state.value
            if (nativeState.stream != null) {
                val activelyPlaying = NativeYouTubePlayerEngine.isActivelyPlaying()
                MediaPlaybackService.startOrUpdate(
                    context = applicationContext,
                    tabId = nativeState.activeTabId.orEmpty(),
                    title = nativeState.stream.title,
                    isPlaying = activelyPlaying,
                    author = nativeState.stream.author,
                    thumbnailUrl = nativeState.stream.thumbnailUrl.ifBlank {
                        "https://i.ytimg.com/vi/${nativeState.stream.videoId}/hqdefault.jpg"
                    },
                    isLive = nativeState.isLive || nativeState.stream.isLive
                )
            } else {
                MediaPlaybackService.stop(applicationContext)
            }
        }
    }

    private val screenUnlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_USER_PRESENT) {
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
                NativeYouTubePlayerEngine.recoverVideoSurfaceOnResume()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensureVidTubeCoilImageLoader(applicationContext)
        VidTubeMessagingService.syncTopicSubscriptionOnStartup(applicationContext)
        handleUpdateNotificationIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        // Bind MediaPlaybackService notification action callbacks directly to NativeYouTubePlayerEngine
        MediaPlaybackService.onTogglePlayPauseCallback = { _ ->
            if (NativeYouTubePlayerEngine.state.value.stream != null) {
                NativeYouTubePlayerEngine.togglePlayPause()
            }
        }
        MediaPlaybackService.onStopMediaCallback = { tabId ->
            if (NativeYouTubePlayerEngine.state.value.stream != null) {
                NativeYouTubePlayerEngine.releaseOrHideForTab(tabId.ifBlank { null })
            }
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(backgroundMediaObserver)
        runCatching {
            ContextCompat.registerReceiver(
                this,
                screenUnlockReceiver,
                IntentFilter(Intent.ACTION_USER_PRESENT),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialDarkTheme = prefs.getBoolean(KEY_IS_DARK_THEME, true)

        setContent {
            val nativePlayerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
            val coroutineScope = rememberCoroutineScope()
            var isDarkTheme by remember { mutableStateOf(initialDarkTheme) }
            var statusBanner by remember { mutableStateOf<String?>(null) }
            var bannerJob by remember { mutableStateOf<Job?>(null) }

            fun showTransientStatus(message: String) {
                statusBanner = message
                bannerJob?.cancel()
                bannerJob = coroutineScope.launch {
                    delay(3200L)
                    if (statusBanner == message) {
                        statusBanner = null
                    }
                }
            }

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { /* notification permission handled gracefully */ }
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        runCatching {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }.onFailure {
                            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
                        }
                    }
                }
            }

            // Sync edge-to-edge system bar icon contrast and immersive fullscreen system bars
            LaunchedEffect(isDarkTheme, nativePlayerState.isFullscreen) {
                val darkBars = isDarkTheme || nativePlayerState.isFullscreen
                val barColor = when {
                    nativePlayerState.isFullscreen -> android.graphics.Color.BLACK
                    isDarkTheme -> android.graphics.Color.parseColor("#0B0E14")
                    else -> android.graphics.Color.parseColor("#F8FAFC")
                }
                val barStyle = if (darkBars) {
                    SystemBarStyle.dark(barColor)
                } else {
                    SystemBarStyle.light(barColor, barColor)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                WindowCompat.setDecorFitsSystemWindows(window, false)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    window.attributes = window.attributes.apply {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkBars
                controller.isAppearanceLightNavigationBars = !darkBars
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (nativePlayerState.isFullscreen) {
                    controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
                }
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            }

            BravoTheme(
                darkTheme = isDarkTheme,
                isFullscreenVideo = nativePlayerState.isFullscreen
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .let {
                            if (!nativePlayerState.isFullscreen) {
                                it.statusBarsPadding().displayCutoutPadding()
                            } else {
                                it
                            }
                        }
                        .imePadding()
                ) {
                    VideosHubScreen(
                        coolEcoMode = true,
                        onBackToBrowser = {},
                        onOpenInBrowserTab = { url ->
                            openUrlInBravoOrExternalBrowser(this@MainActivity, url)
                        },
                        onShowStatusNotice = { msg -> showTransientStatus(msg) },
                        isStandaloneVideosApp = true,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val nextDark = !isDarkTheme
                            isDarkTheme = nextDark
                            prefs.edit().putBoolean(KEY_IS_DARK_THEME, nextDark).apply()
                        }
                    )

                    var lastBannerText by remember { mutableStateOf("") }
                    if (statusBanner != null) {
                        lastBannerText = statusBanner.orEmpty()
                    }
                    AnimatedVisibility(
                        visible = statusBanner != null,
                        enter = fadeIn(tween(160)) + slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { it / 2 },
                        exit = fadeOut(tween(180)) + slideOutVertically(tween(160)) { it / 3 },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                    ) {
                        if (lastBannerText.isNotEmpty()) {
                            FloatingStatusBanner(message = lastBannerText)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleUpdateNotificationIntent(intent)
    }

    private fun handleUpdateNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(VidTubeMessagingService.EXTRA_OPEN_UPDATE_DIALOG, false) == true) {
            intent.removeExtra(VidTubeMessagingService.EXTRA_OPEN_UPDATE_DIALOG)
            UpdateChecker.openUpdatePopup()
        }
    }

    override fun onResume() {
        super.onResume()
        NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            if (NativeYouTubePlayerEngine.state.value.isFullscreen) {
                WindowCompat.setDecorFitsSystemWindows(window, false)
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
            }
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenUnlockReceiver) }
        ProcessLifecycleOwner.get().lifecycle.removeObserver(backgroundMediaObserver)
        super.onDestroy()
    }

    companion object {
        private const val PREFS_NAME = "vidtube_standalone_prefs"
        private const val KEY_IS_DARK_THEME = "is_dark_theme"
        private val coilInitialized = AtomicBoolean(false)

        private fun ensureVidTubeCoilImageLoader(appContext: Context) {
            if (!coilInitialized.compareAndSet(false, true)) return
            val imageLoader = ImageLoader.Builder(appContext)
                .allowRgb565(true)
                .crossfade(false)
                .memoryCache {
                    MemoryCache.Builder(appContext)
                        .maxSizePercent(0.25)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(appContext.cacheDir.resolve("vidtube_coil_disk_cache"))
                        .maxSizeBytes(100L * 1024L * 1024L)
                        .build()
                }
                .respectCacheHeaders(false)
                .build()
            Coil.setImageLoader(imageLoader)
        }
    }
}

@Composable
private fun FloatingStatusBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.55f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = IceCyan,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
