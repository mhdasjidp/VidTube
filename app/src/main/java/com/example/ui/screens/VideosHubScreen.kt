package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect as AndroidRect
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimationRepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.lerp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistAddCheck
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.NotInterested
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.BuildConfig
import com.example.MainActivity
import com.example.browser.ChannelTarget
import com.example.browser.CommentSortOrder
import com.example.browser.LocalPlaylist
import com.example.browser.LocalPlaylistStore
import com.example.browser.MusicMoodChip
import com.example.browser.MusicTasteStore
import com.example.browser.ReturnYouTubeDislikeRepository
import com.example.browser.SearchHistoryStore
import com.example.browser.SleepTimerManager
import com.example.browser.SubscribedChannel
import com.example.browser.VideoDescriptionData
import com.example.browser.VideoFeedCategory
import com.example.browser.VideoFeedItem
import com.example.browser.VideoFeedPage
import com.example.browser.VideoLikeStatus
import com.example.browser.WatchProgressStore
import com.example.browser.YouTubeAuthManager
import com.example.browser.YouTubeAuthState
import com.example.browser.resolveThumbnailUrl
import com.example.browser.YouTubeChannelRepository
import com.example.browser.YouTubeCommentItem
import com.example.browser.YouTubeFeedRepository
import com.example.browser.YouTubeQualityOption
import com.example.browser.YouTubeStreamExtractor
import com.example.browser.YouTubeVideoDescriptionRepository
import com.example.ui.components.BravoNativeYouTubePlayer
import com.example.ui.components.BravoPlayerSettingsBottomSheet
import com.example.ui.components.CommentRepliesUiState
import com.example.ui.components.GuestWatchLaterNoticeView
import com.example.ui.components.MyPlaylistsSectionView
import com.example.ui.components.NativeYouTubePlayerEngine
import com.example.ui.components.SaveToPlaylistOverlay
import com.example.ui.components.VidTubeAmbientModeGlow
import com.example.ui.components.VidTubeAllSubscribedChannelsOverlay
import com.example.ui.components.VidTubeChannelPageScreen
import com.example.ui.components.VidTubeCommentsPreviewCard
import com.example.ui.components.VidTubeInTreeCommentsPanel
import com.example.ui.components.VidTubeLogoMark
import com.example.ui.components.VidTubeOptionalAccountCardOverlay
import com.example.ui.components.VidTubeOptionalGoogleSignInOverlay
import com.example.ui.components.VidTubeSearchHistoryPanel
import com.example.ui.components.VidTubeSubscribedChannelsStrip
import com.example.ui.components.VidTubeTopBarAccountButton
import com.example.ui.components.VideoCommentsUiState
import com.example.ui.components.WatchLaterSegmentedHeader
import com.example.ui.components.WatchLaterSubTab
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.VidTubeBrandRed
import com.example.ui.theme.VidTubeFrostedOverlay
import com.example.ui.theme.VidTubeFrostedPill
import com.example.ui.theme.WarningAmber
import com.example.update.AppUpdateInfo
import com.example.update.UpdateChecker
import com.example.update.UpdatePopupState
import com.example.update.UpdateUiState
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val VIDEOS_HUB_VIRTUAL_TAB_ID = "__bravo_videos_hub__"

enum class RepeatMode {
    OFF,
    REPEAT_ALL,
    REPEAT_ONE
}

/**
 * Computes responsive grid column count from live container width:
 * - `< 600.dp`: 1 column (phone)
 * - `600.dp..899.dp`: 2 columns (tablet portrait / split-screen)
 * - `900.dp..1199.dp`: 3 columns (tablet landscape)
 * - `>= 1200.dp`: 4 columns (large 12.4"+ tablet landscape)
 */
internal fun resolveFeedGridColumns(maxWidth: Dp): Int = when {
    maxWidth < 600.dp -> 1
    maxWidth < 900.dp -> 2
    maxWidth < 1200.dp -> 3
    else -> 4
}

private val FALLBACK_MUSIC_MOOD_CHIPS = listOf(
    MusicMoodChip(label = "All", params = ""),
    MusicMoodChip(label = "Trending", params = "fallback:trending official audio songs"),
    MusicMoodChip(label = "Chill", params = "fallback:chill acoustic lofi songs official audio"),
    MusicMoodChip(label = "Workout", params = "fallback:workout gym upbeat songs official audio"),
    MusicMoodChip(label = "Focus", params = "fallback:focus instrumental ambient music songs")
)

/**
 * Dedicated VidMate-Style Native Ad-Free YouTube Video Feed & Watch Hub (`VideosHubScreen.kt`).
 *
 * - Fetches live YouTube video feeds & search results via pure-Kotlin [YouTubeFeedRepository]
 * - Renders an adaptive 1-column (phone) or 2/3-column (tablet) dark video card feed
 * - Plays tapped videos directly inside Bravo's existing [BravoNativeYouTubePlayer] (Media3 ExoPlayer)
 *   with zero WebView overhead, zero ads, background audio playback, and a native "Up Next" feed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosHubScreen(
    coolEcoMode: Boolean,
    onBackToBrowser: () -> Unit,
    onOpenInBrowserTab: (url: String) -> Unit,
    onShowStatusNotice: (message: String) -> Unit,
    modifier: Modifier = Modifier,
    isStandaloneVideosApp: Boolean = BuildConfig.IS_STANDALONE_VIDEOS_APP,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val isPlayerFullscreen by remember {
        NativeYouTubePlayerEngine.state.map { it.isFullscreen }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = NativeYouTubePlayerEngine.state.value.isFullscreen)
    val isPlayerAudioOnly by remember {
        NativeYouTubePlayerEngine.state.map { it.isAudioOnlyMode }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = NativeYouTubePlayerEngine.state.value.isAudioOnlyMode)
    val isInPipMode by MainActivity.isInPictureInPictureModeFlow.collectAsStateWithLifecycle()
    val pendingExternalVideoId by MainActivity.pendingExternalVideoIdFlow.collectAsStateWithLifecycle()
    val isTransitioningToPip by MainActivity.isTransitioningToPipFlow.collectAsStateWithLifecycle()
    val hdThumbnailsEnabled by MainActivity.hdThumbnailsEnabledState.collectAsStateWithLifecycle()
    val watchedProgressMap by WatchProgressStore.progressFractions.collectAsStateWithLifecycle()
    val localPlaylists by LocalPlaylistStore.playlists.collectAsStateWithLifecycle()
    val updateUiState by UpdateChecker.state.collectAsStateWithLifecycle()
    val authState by YouTubeAuthManager.state.collectAsStateWithLifecycle()
    val handleOpenInBrowser: (String) -> Unit = { url ->
        if (isStandaloneVideosApp) {
            openUrlInBravoOrExternalBrowser(context, url)
        } else {
            onOpenInBrowserTab(url)
        }
    }

    var selectedCategory by remember { mutableStateOf(VideoFeedCategory.ALL) }
    var watchLaterSubTab by remember { mutableStateOf(WatchLaterSubTab.WATCH_LATER) }
    var selectedLocalPlaylistId by remember { mutableStateOf<String?>(null) }
    var saveToPlaylistTarget by remember { mutableStateOf<Pair<VideoFeedItem, Boolean>?>(null) }
    var activeVideoCardOptions by remember { mutableStateOf<VideoCardOptionsRequest?>(null) }
        var showClearHistoryConfirm by remember { mutableStateOf(false) }
    var isClearingHistory by remember { mutableStateOf(false) }
    var searchInput by remember { mutableStateOf("") }
    var activeSearchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var searchTopBarHeightPx by remember { mutableFloatStateOf(0f) }
    val searchHistory by SearchHistoryStore.history.collectAsStateWithLifecycle()
    val filteredSearchHistory by remember(searchInput, searchHistory) {
        derivedStateOf { SearchHistoryStore.filterMatches(searchInput, searchHistory) }
    }

    var feedItems by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var loadedFeedKey by remember { mutableStateOf("") }
    var continuationToken by remember { mutableStateOf<String?>(null) }
    var isLoadingInitial by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var isPullRefreshing by remember { mutableStateOf(false) }
    var feedError by remember { mutableStateOf<String?>(null) }

    // Active Watch Sheet state inside Videos Hub
    var activeWatchItem by remember { mutableStateOf<VideoFeedItem?>(null) }
    var isWatchSheetExpanded by remember { mutableStateOf(false) }
    val playerExpandFraction = remember { Animatable(1f) }
    val miniDismissFraction = remember { Animatable(0f) }
    var isExtractionFailedDrm by remember { mutableStateOf(false) }
    var extractionFailureReason by remember { mutableStateOf("") }
    var relatedVideos by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var activePlaylistUpNextPool by remember { mutableStateOf<List<VideoFeedItem>?>(null) }
    var isLoadingRelated by remember { mutableStateOf(false) }
    var isMusicSession by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableStateOf(RepeatMode.OFF) }
    var isShuffleEnabled by remember { mutableStateOf(false) }
    var playNextQueue by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
        var pendingAutoplayNextItem by remember { mutableStateOf<VideoFeedItem?>(null) }
    var autoplayCountdownSeconds by remember { mutableStateOf(5) }
    var playedVideoIdsInSession by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sessionHistoryStack by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var relatedVideosJob by remember { mutableStateOf<Job?>(null) }
    var extractionJob by remember { mutableStateOf<Job?>(null) }
    var musicAvatarResolutionJob by remember { mutableStateOf<Job?>(null) }
    var musicUpNextAvatarResolutionJob by remember { mutableStateOf<Job?>(null) }

    fun enqueuePlayNext(item: VideoFeedItem) {
        if (item.videoId.isBlank()) return
        playNextQueue = listOf(item) + playNextQueue.filterNot { it.videoId == item.videoId }
        onShowStatusNotice("Playing next")
    }

    fun removeFromPlayNext(videoId: String) {
        playNextQueue = playNextQueue.filterNot { it.videoId == videoId }
    }

    fun clearPlayNextQueue() {
        playNextQueue = emptyList()
    }

    fun cycleRepeatMode() {
        repeatMode = when (repeatMode) {
            RepeatMode.OFF -> RepeatMode.REPEAT_ALL
            RepeatMode.REPEAT_ALL -> RepeatMode.REPEAT_ONE
            RepeatMode.REPEAT_ONE -> RepeatMode.OFF
        }
    }

       fun toggleShuffleMode() {
        isShuffleEnabled = !isShuffleEnabled
    }

    fun handleNotInterested(item: VideoFeedItem) {
        YouTubeFeedRepository.markVideoNotInterested(context, item.videoId)
        feedItems = feedItems.filterNot { it.videoId == item.videoId }
        relatedVideos = relatedVideos.filterNot { it.videoId == item.videoId }
        playNextQueue = playNextQueue.filterNot { it.videoId == item.videoId }
        onShowStatusNotice("Video removed — we'll show fewer like this")
    }

    fun handleDontRecommendChannel(item: VideoFeedItem) {
        YouTubeFeedRepository.blockChannelRecommendations(context, item.channelId, item.channelName)
        feedItems = feedItems.filterNot { YouTubeFeedRepository.isItemHiddenByUser(it) }
        relatedVideos = relatedVideos.filterNot { YouTubeFeedRepository.isItemHiddenByUser(it) }
        playNextQueue = playNextQueue.filterNot { YouTubeFeedRepository.isItemHiddenByUser(it) }
        onShowStatusNotice("Won't recommend ${item.channelName.ifBlank { "this channel" }}")
    }

    // Native Video Comments state (works in both Guest Mode and Signed-In Mode)
    var commentsUiState by remember { mutableStateOf(VideoCommentsUiState()) }
    var isCommentsPanelOpen by remember { mutableStateOf(false) }
    var autoFocusCommentComposer by remember { mutableStateOf(false) }
    var commentsJob by remember { mutableStateOf<Job?>(null) }
    var commentsPaginationJob by remember { mutableStateOf<Job?>(null) }
    var feedLoadJob by remember { mutableStateOf<Job?>(null) }
    var feedPaginationJob by remember { mutableStateOf<Job?>(null) }
    var activeFeedRequestId by remember { mutableStateOf(0L) }

    // Subscribed Channels bar & filter state inside the Subscriptions tab
    var subscribedChannels by remember { mutableStateOf<List<SubscribedChannel>>(emptyList()) }
    var isLoadingSubscribedChannels by remember { mutableStateOf(false) }
    var selectedSubscribedChannel by remember { mutableStateOf<SubscribedChannel?>(null) }

    // Music section mood/genre filter chips state
    var musicMoodChips by remember { mutableStateOf<List<MusicMoodChip>>(emptyList()) }
    var selectedMusicMood by remember { mutableStateOf<MusicMoodChip?>(null) }
    var isAllChannelsOverlayOpen by remember { mutableStateOf(false) }

    // Active Channel Page state (renders smoothly beneath Watch/Mini-Player overlay)
    var activeChannelTarget by remember { mutableStateOf<ChannelTarget?>(null) }

    fun currentCommentsTargetVideoId(): String? = activeWatchItem?.videoId

    val lifecycleOwner = LocalLifecycleOwner.current

    fun animateWatchSheetTo(expanded: Boolean) {
        val target = if (expanded) 1f else 0f
        isWatchSheetExpanded = expanded
        if (!expanded) {
            isCommentsPanelOpen = false
        }
        NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
        coroutineScope.launch {
            try {
                playerExpandFraction.animateTo(
                    targetValue = target,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            } finally {
                withContext(NonCancellable) {
                    playerExpandFraction.snapTo(target)
                }
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
            }
        }
    }

    fun openChannelPage(target: ChannelTarget) {
        if (target.channelId.isBlank() &&
            target.channelName.isBlank() &&
            target.fallbackVideoId.isBlank()
        ) {
            return
        }
        focusManager.clearFocus()
        isCommentsPanelOpen = false
        isAllChannelsOverlayOpen = false
        activeChannelTarget = target
        // If watching a video in expanded Watch Sheet, smoothly spring-minimize into Mini-Player
        // without pausing or interrupting playback while revealing the Channel Page underneath.
        if (isWatchSheetExpanded || playerExpandFraction.value > 0.5f) {
            animateWatchSheetTo(false)
        }
    }

    fun dismissActivePlayerAnimated(afterClose: (() -> Unit)? = null) {
        extractionJob?.cancel()
        relatedVideosJob?.cancel()
        musicUpNextAvatarResolutionJob?.cancel()
        commentsJob?.cancel()
        commentsPaginationJob?.cancel()
        isCommentsPanelOpen = false
        isMusicSession = false
        activePlaylistUpNextPool = null
        playNextQueue = emptyList()
        pendingAutoplayNextItem = null
        playedVideoIdsInSession = emptySet()
        sessionHistoryStack = emptyList()
        coroutineScope.launch {
            if (!isWatchSheetExpanded) {
                miniDismissFraction.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
            commentsUiState = VideoCommentsUiState()
            relatedVideos = emptyList()
            NativeYouTubePlayerEngine.releaseOrHideForTab(VIDEOS_HUB_VIRTUAL_TAB_ID)
            activeWatchItem = null
            isWatchSheetExpanded = false
            miniDismissFraction.snapTo(0f)
            playerExpandFraction.snapTo(1f)
            afterClose?.invoke()
        }
    }

    LaunchedEffect(Unit) {
        WatchProgressStore.initialize(context)
        LocalPlaylistStore.initialize(context)
        MusicTasteStore.initialize(context)
        SearchHistoryStore.initialize(context)
        SleepTimerManager.initialize(context)
        YouTubeAuthManager.initialize(context)
    YouTubeFeedRepository.initializeFeedFilters(context)
        UpdateChecker.triggerSilentLaunchCheckOnce()
        withFrameNanos { }
        NativeYouTubePlayerEngine.preWarmIframeShellLazily(context)
    }

    LaunchedEffect(authState.isSignedIn) {
        if (authState.isSignedIn &&
            !selectedCategory.isPersonalSection &&
            selectedCategory != VideoFeedCategory.MUSIC
        ) {
            selectedCategory = VideoFeedCategory.HOME
        } else if (!authState.isSignedIn) {
            subscribedChannels = emptyList()
            selectedSubscribedChannel = null
            isAllChannelsOverlayOpen = false
            if (selectedCategory.isPersonalSection && selectedCategory != VideoFeedCategory.WATCH_LATER) {
                selectedCategory = VideoFeedCategory.ALL
            }
        }
    }

    LaunchedEffect(authState.isSignedIn, selectedCategory) {
        if (authState.isSignedIn && selectedCategory == VideoFeedCategory.SUBSCRIPTIONS) {
            isLoadingSubscribedChannels = true
            YouTubeFeedRepository.fetchSubscribedChannels(forceRefresh = false)
                .onSuccess { channels ->
                    subscribedChannels = withContext(Dispatchers.Default) {
                        channels.distinctBy { it.channelId }
                    }
                }
            isLoadingSubscribedChannels = false
        }
    }

    fun loadInitialCommentsForVideo(
        videoId: String,
        sortOrder: CommentSortOrder = CommentSortOrder.TOP,
        explicitSortToken: String? = null
    ) {
        commentsJob?.cancel()
        commentsPaginationJob?.cancel()
        val prevState = commentsUiState
        val keepSortTokens = prevState.videoId == videoId
        commentsUiState = VideoCommentsUiState(
            videoId = videoId,
            isLoadingInitial = true,
            sortOrder = sortOrder,
            totalCountText = if (keepSortTokens) prevState.totalCountText else "",
            topCommentsToken = if (keepSortTokens) prevState.topCommentsToken else null,
            newestCommentsToken = if (keepSortTokens) prevState.newestCommentsToken else null,
            createCommentParams = if (keepSortTokens) prevState.createCommentParams else null,
            videoLikeCountText = if (keepSortTokens) prevState.videoLikeCountText else "",
            videoLikeCountNumeric = if (keepSortTokens) prevState.videoLikeCountNumeric else 0L,
            videoLikeStatus = if (keepSortTokens) prevState.videoLikeStatus else VideoLikeStatus.INDIFFERENT
        )
        commentsJob = coroutineScope.launch {
            val result = YouTubeFeedRepository.fetchVideoComments(
                videoId = videoId,
                sortOrder = sortOrder,
                explicitContinuationToken = explicitSortToken,
                knownTotalCountText = if (keepSortTokens) prevState.totalCountText else "",
                knownTopToken = if (keepSortTokens) prevState.topCommentsToken else null,
                knownNewestToken = if (keepSortTokens) prevState.newestCommentsToken else null
            )
            if (currentCommentsTargetVideoId() != videoId) return@launch
            result.onSuccess { page ->
                val dedupedComments = withContext(Dispatchers.Default) {
                    page.comments.distinctBy { it.commentId }
                }
                if (currentCommentsTargetVideoId() != videoId) return@onSuccess
                commentsUiState = commentsUiState.copy(
                    isLoadingInitial = false,
                    comments = dedupedComments,
                    totalCountText = page.totalCountText.ifBlank { commentsUiState.totalCountText },
                    topCommentsToken = page.topCommentsToken ?: commentsUiState.topCommentsToken,
                    newestCommentsToken = page.newestCommentsToken ?: commentsUiState.newestCommentsToken,
                    nextContinuationToken = page.nextContinuationToken,
                    commentsDisabled = page.commentsDisabled,
                    createCommentParams = page.createCommentParams ?: commentsUiState.createCommentParams,
                    videoLikeCountText = page.videoLikeCountText.ifBlank { commentsUiState.videoLikeCountText },
                    videoLikeCountNumeric = if (page.videoLikeCountNumeric > 0L) page.videoLikeCountNumeric else commentsUiState.videoLikeCountNumeric,
                    videoLikeStatus = if (keepSortTokens && explicitSortToken != null) {
                        commentsUiState.videoLikeStatus
                    } else {
                        page.videoLikeStatus
                    },
                    errorMessage = null
                )
            }.onFailure {
                commentsUiState = commentsUiState.copy(
                    isLoadingInitial = false,
                    errorMessage = "Unable to load comments right now."
                )
            }
        }
    }

    fun patchItemsWithResolvedMusicAvatars(
        source: List<VideoFeedItem>,
        wave: List<YouTubeFeedRepository.ResolvedChannelAvatar>
    ): List<VideoFeedItem> {
        if (source.isEmpty() || wave.isEmpty()) return source
        val byVideoId = HashMap<String, String>(wave.size)
        wave.forEach { entry ->
            if (entry.videoId.isNotBlank() && entry.avatarUrl.isNotBlank()) {
                byVideoId[entry.videoId] = entry.avatarUrl
            }
        }
        var changed = false
        val updated = source.map { item ->
            if (item.channelAvatarUrl.isNotBlank()) {
                item
            } else {
                val resolved = YouTubeFeedRepository.getCachedChannelAvatarUrl(
                    channelId = item.channelId,
                    channelName = item.channelName
                ).ifBlank { byVideoId[item.videoId].orEmpty() }
                if (resolved.isNotBlank()) {
                    changed = true
                    item.copy(channelAvatarUrl = resolved)
                } else {
                    item
                }
            }
        }
        return if (changed) updated else source
    }

    fun applyResolvedMusicAvatarsWave(
        wave: List<YouTubeFeedRepository.ResolvedChannelAvatar>,
        expectedFeedKey: String? = null
    ) {
        if (wave.isEmpty()) return
        if (expectedFeedKey == null || loadedFeedKey == expectedFeedKey) {
            val patchedFeed = patchItemsWithResolvedMusicAvatars(feedItems, wave)
            if (patchedFeed !== feedItems) {
                feedItems = patchedFeed
            }
        }
        val patchedRelated = patchItemsWithResolvedMusicAvatars(relatedVideos, wave)
        if (patchedRelated !== relatedVideos) {
            relatedVideos = patchedRelated
        }
        val patchedQueue = patchItemsWithResolvedMusicAvatars(playNextQueue, wave)
        if (patchedQueue !== playNextQueue) {
            playNextQueue = patchedQueue
        }
        activeWatchItem?.let { current ->
            if (current.channelAvatarUrl.isBlank()) {
                val resolved = YouTubeFeedRepository.getCachedChannelAvatarUrl(
                    channelId = current.channelId,
                    channelName = current.channelName
                ).ifBlank {
                    wave.firstOrNull { it.videoId == current.videoId }?.avatarUrl.orEmpty()
                }
                if (resolved.isNotBlank()) {
                    activeWatchItem = current.copy(channelAvatarUrl = resolved)
                }
            }
        }
    }

    fun launchMusicFeedAvatarResolution(
        expectedFeedKey: String,
        itemsToResolve: List<VideoFeedItem>,
        cancelPrevious: Boolean
    ) {
        if (itemsToResolve.none { it.channelAvatarUrl.isBlank() }) return
        if (cancelPrevious) {
            musicAvatarResolutionJob?.cancel()
        }
        musicAvatarResolutionJob = coroutineScope.launch {
            YouTubeFeedRepository.resolveMissingMusicAvatars(itemsToResolve) { wave ->
                coroutineScope.launch(Dispatchers.Main.immediate) {
                    applyResolvedMusicAvatarsWave(wave = wave, expectedFeedKey = expectedFeedKey)
                }
            }
        }
    }

    fun loadUpNextForActiveVideo(
        item: VideoFeedItem,
        musicSession: Boolean
    ) {
        relatedVideosJob?.cancel()
        musicUpNextAvatarResolutionJob?.cancel()
        relatedVideosJob = coroutineScope.launch {
            isLoadingRelated = true
            val resolvedRelated = if (musicSession) {
                val fetchedMusicUpNext = YouTubeFeedRepository.fetchMusicUpNext(item.videoId)
                if (fetchedMusicUpNext.isNotEmpty()) {
                    fetchedMusicUpNext
                } else {
                    withContext(Dispatchers.Default) {
                        feedItems
                            .asSequence()
                            .filter {
                                it.videoId != item.videoId &&
                                    YouTubeFeedRepository.isStrictMusicSongItem(it)
                            }
                            .distinctBy { it.videoId }
                            .toList()
                    }
                }
            } else {
                YouTubeFeedRepository.fetchRelatedVideos(
                    videoId = item.videoId,
                    fallbackTitle = item.title,
                    fallbackChannel = item.channelName
                )
            }
            if (activeWatchItem?.videoId != item.videoId || isMusicSession != musicSession) {
                return@launch
            }
            relatedVideos = resolvedRelated
            NativeYouTubePlayerEngine.updateUpNextCandidates(
                if (musicSession) resolvedRelated else resolvedRelated.ifEmpty { feedItems }
            )
            isLoadingRelated = false
            if (musicSession) {
                val toResolve = buildList {
                    if (item.channelAvatarUrl.isBlank()) add(item)
                    addAll(resolvedRelated.filter { it.channelAvatarUrl.isBlank() })
                }
                if (toResolve.isNotEmpty()) {
                    musicUpNextAvatarResolutionJob = coroutineScope.launch {
                        YouTubeFeedRepository.resolveMissingMusicAvatars(toResolve) { wave ->
                            coroutineScope.launch(Dispatchers.Main.immediate) {
                                if (activeWatchItem?.videoId == item.videoId && isMusicSession) {
                                    applyResolvedMusicAvatarsWave(wave = wave)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        NativeYouTubePlayerEngine.onVideosHubPlaybackExhausted = { failedVideoId, reason ->
            if (activeWatchItem?.videoId == failedVideoId) {
                extractionFailureReason = reason
                isExtractionFailedDrm = true
                animateWatchSheetTo(true)
            }
        }
        NativeYouTubePlayerEngine.onActiveVideoChangedListener = { nextItem, isNewVideo ->
            val currentItem = activeWatchItem
            if (currentItem != null) {
                val mergedItem = if (currentItem.videoId == nextItem.videoId) {
                    currentItem.copy(
                        title = nextItem.title.ifBlank { currentItem.title },
                        channelName = nextItem.channelName.ifBlank { currentItem.channelName },
                        thumbnailUrl = nextItem.thumbnailUrl.ifBlank { currentItem.thumbnailUrl }
                    )
                } else {
                    relatedVideos.firstOrNull { it.videoId == nextItem.videoId }
                        ?: feedItems.firstOrNull { it.videoId == nextItem.videoId }
                        ?: nextItem
                }
                activeWatchItem = mergedItem
                if (isNewVideo) {
                    isExtractionFailedDrm = false
                    extractionFailureReason = ""
                    loadInitialCommentsForVideo(
                        videoId = mergedItem.videoId,
                        sortOrder = CommentSortOrder.TOP
                    )
                    loadUpNextForActiveVideo(
                        item = mergedItem,
                        musicSession = isMusicSession
                    )
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
                NativeYouTubePlayerEngine.recoverVideoSurfaceOnResume()
                val currentPopupState = UpdateChecker.state.value.popupState
                if (currentPopupState is UpdatePopupState.NeedInstallPermission &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    context.packageManager.canRequestPackageInstalls()
                ) {
                    UpdateChecker.installDownloadedApkOrPromptPermission(
                        context = context,
                        info = currentPopupState.info,
                        apkFile = currentPopupState.apkFile
                    )
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (NativeYouTubePlayerEngine.onVideosHubPlaybackExhausted != null) {
                NativeYouTubePlayerEngine.onVideosHubPlaybackExhausted = null
            }
            if (NativeYouTubePlayerEngine.onActiveVideoChangedListener != null) {
                NativeYouTubePlayerEngine.onActiveVideoChangedListener = null
            }
        }
    }

    fun loadFeed(
        category: VideoFeedCategory = selectedCategory,
        query: String = activeSearchQuery,
        forceRefresh: Boolean = false,
        isPullToRefresh: Boolean = false,
        channelFilter: SubscribedChannel? = if (category == VideoFeedCategory.SUBSCRIPTIONS && query.isBlank()) {
            selectedSubscribedChannel
        } else {
            null
        },
        musicMood: MusicMoodChip? = if (category == VideoFeedCategory.MUSIC && query.isBlank()) {
            selectedMusicMood
        } else {
            null
        }
    ) {
        val moodKey = musicMood?.params.orEmpty()
        val targetFeedKey = "${category.name}|${query.trim()}|${channelFilter?.channelId.orEmpty()}|$moodKey"
        feedLoadJob?.cancel()
        feedPaginationJob?.cancel()
        activeFeedRequestId += 1L
        val requestId = activeFeedRequestId

        if (category == VideoFeedCategory.WATCH_LATER && query.isBlank() && !authState.isSignedIn) {
            loadedFeedKey = targetFeedKey
            feedItems = emptyList()
            continuationToken = null
            isLoadingMore = false
            isLoadingInitial = false
            isPullRefreshing = false
            feedError = null
            return
        }

        val isSwitchingFeed = targetFeedKey != loadedFeedKey
        val shouldBypassCache = forceRefresh || isPullToRefresh
        // Always clear stale continuation tokens before reloading page 1 so infinite scroll never mixes pages
        continuationToken = null
        isLoadingMore = false
        feedError = null

        if (isSwitchingFeed) {
            feedItems = emptyList()
            isLoadingInitial = true
            isPullRefreshing = false
        } else if (isPullToRefresh) {
            // Set synchronously on the onRefresh frame so PullToRefreshBox stays reliably engaged
            isPullRefreshing = true
            isLoadingInitial = false
        } else if (feedItems.isEmpty()) {
            isLoadingInitial = true
            isPullRefreshing = false
        } else if (forceRefresh) {
            isPullRefreshing = true
        }

        feedLoadJob = coroutineScope.launch {
            try {
                if (shouldBypassCache && authState.isSignedIn && category == VideoFeedCategory.SUBSCRIPTIONS) {
                    launch {
                        isLoadingSubscribedChannels = true
                        try {
                            YouTubeFeedRepository.fetchSubscribedChannels(forceRefresh = true)
                                .onSuccess { channels ->
                                    subscribedChannels = withContext(Dispatchers.Default) {
                                        channels.distinctBy { it.channelId }
                                    }
                                }
                        } finally {
                            isLoadingSubscribedChannels = false
                        }
                    }
                }
                if (category == VideoFeedCategory.MUSIC && query.isBlank()) {
                    val isFallbackMoodQuery = moodKey.startsWith("fallback:")
                    val sessionSeeds = (sessionHistoryStack.map { it.videoId } + playedVideoIdsInSession.toList())
                        .distinct()
                    val musicResult: Result<VideoFeedPage> = if (isFallbackMoodQuery) {
                        val moodSearchQuery = moodKey.removePrefix("fallback:").trim()
                        YouTubeFeedRepository.fetchFallbackMoodMusicSongs(
                            moodKey = moodSearchQuery,
                            continuation = null,
                            forceRefresh = shouldBypassCache
                        )
                    } else {
                        YouTubeFeedRepository.fetchMusicSongs(
                            continuation = null,
                            moodParams = moodKey.takeIf { it.isNotBlank() },
                            forceRefresh = shouldBypassCache,
                            sessionSeedVideoIds = sessionSeeds
                        ).map { songsPage ->
                            if (requestId == activeFeedRequestId) {
                                if (songsPage.moodChips.isNotEmpty()) {
                                    val normalizedMoodChips = withContext(Dispatchers.Default) {
                                        val dynamic = songsPage.moodChips
                                            .filterNot { it.label.equals("All", ignoreCase = true) }
                                            .distinctBy { it.params }
                                        listOf(MusicMoodChip(label = "All", params = "")) + dynamic
                                    }
                                    musicMoodChips = normalizedMoodChips
                                } else if (musicMoodChips.isEmpty()) {
                                    musicMoodChips = FALLBACK_MUSIC_MOOD_CHIPS
                                }
                            }
                            VideoFeedPage(
                                items = songsPage.items,
                                continuationToken = songsPage.continuationToken
                            )
                        }
                    }
                    if (requestId != activeFeedRequestId) return@launch
                    musicResult.onSuccess { page ->
                        val dedupedItems = withContext(Dispatchers.Default) {
                            page.items.distinctBy { it.videoId }
                        }
                        if (requestId != activeFeedRequestId) return@onSuccess
                        loadedFeedKey = targetFeedKey
                        feedItems = dedupedItems
                        continuationToken = page.continuationToken
                        if (relatedVideos.isEmpty()) {
                            NativeYouTubePlayerEngine.updateUpNextCandidates(dedupedItems)
                        }
                        if (dedupedItems.isEmpty()) {
                            feedError = "No songs found for this mood right now."
                        } else {
                            launchMusicFeedAvatarResolution(
                                expectedFeedKey = targetFeedKey,
                                itemsToResolve = dedupedItems,
                                cancelPrevious = true
                            )
                        }
                    }.onFailure {
                        if (requestId != activeFeedRequestId) return@onFailure
                        if (feedItems.isEmpty()) {
                            feedError = "Unable to load songs. Check your connection and try again."
                        } else if (isPullToRefresh) {
                            onShowStatusNotice("Could not refresh music. Check your connection.")
                        }
                    }
                    return@launch
                }
                val result = if (category == VideoFeedCategory.SUBSCRIPTIONS && query.isBlank() && channelFilter != null) {
                    YouTubeFeedRepository.fetchChannelVideos(
                        channelId = channelFilter.channelId,
                        videosParams = channelFilter.videosParams,
                        continuationToken = null,
                        forceRefresh = shouldBypassCache
                    )
                } else {
                    YouTubeFeedRepository.fetchFeed(
                        category = category,
                        searchQuery = query,
                        continuationToken = null,
                        forceRefresh = shouldBypassCache
                    )
                }
                if (requestId != activeFeedRequestId) return@launch
                result.onSuccess { page ->
                                       val channelsSnapshot = subscribedChannels
                    val dedupedItems = withContext(Dispatchers.Default) {
                        page.items.distinctBy { it.videoId }.map { item ->
                            when {
                                channelFilter != null -> {
                                    val looksLikeViewCount = item.channelName.contains("view", ignoreCase = true) ||
                                        item.channelName.trim().firstOrNull()?.isDigit() == true
                                    item.copy(
                                        channelId = item.channelId.ifBlank { channelFilter.channelId },
                                        channelName = if (item.channelName.isBlank() || looksLikeViewCount) {
                                            channelFilter.title
                                        } else {
                                            item.channelName
                                        },
                                        channelAvatarUrl = item.channelAvatarUrl.ifBlank { channelFilter.avatarUrl },
                                        viewCountText = item.viewCountText.ifBlank {
                                            if (looksLikeViewCount) item.channelName else ""
                                        }
                                    )
                                }
                                category == VideoFeedCategory.SUBSCRIPTIONS && item.channelAvatarUrl.isBlank() -> {
                                    val matched = channelsSnapshot.firstOrNull { ch ->
                                        (item.channelId.isNotBlank() && ch.channelId == item.channelId) ||
                                            (item.channelName.isNotBlank() && ch.title.equals(item.channelName.trim(), ignoreCase = true))
                                    }
                                    if (matched != null && matched.avatarUrl.isNotBlank()) {
                                        item.copy(
                                            channelId = item.channelId.ifBlank { matched.channelId },
                                            channelAvatarUrl = matched.avatarUrl
                                        )
                                    } else {
                                        item
                                    }
                                }
                                else -> item
                            }
                        }
                    }
 
                    if (requestId != activeFeedRequestId) return@onSuccess
                    loadedFeedKey = targetFeedKey
                    feedItems = dedupedItems
                    continuationToken = page.continuationToken
                    if (relatedVideos.isEmpty() && !isMusicSession) {
                        NativeYouTubePlayerEngine.updateUpNextCandidates(dedupedItems)
                    }
                    if (dedupedItems.isEmpty()) {
                        feedError = if (channelFilter != null) {
                            "No recent uploads found for ${channelFilter.title}."
                        } else {
                            "No videos found for this filter."
                        }
                    }
                }.onFailure {
                    if (requestId != activeFeedRequestId) return@onFailure
                    if (feedItems.isEmpty()) {
                        feedError = "Unable to load videos. Check your connection and try again."
                    } else if (isPullToRefresh) {
                        onShowStatusNotice("Could not refresh feed. Check your connection.")
                    }
                }
            } finally {
                if (requestId == activeFeedRequestId) {
                    isLoadingInitial = false
                    isPullRefreshing = false
                }
            }
        }
    }

    fun loadMorePage() {
        val token = continuationToken
        if (isLoadingInitial || isLoadingMore || isPullRefreshing || token.isNullOrBlank()) return
        val channelFilter = if (selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && activeSearchQuery.isBlank()) {
            selectedSubscribedChannel
        } else {
            null
        }
        val musicMood = if (selectedCategory == VideoFeedCategory.MUSIC && activeSearchQuery.isBlank()) {
            selectedMusicMood
        } else {
            null
        }
        val expectedFeedKey = loadedFeedKey
        val requestId = activeFeedRequestId
        feedPaginationJob?.cancel()
        isLoadingMore = true
        feedPaginationJob = coroutineScope.launch {
            try {
                val result = when {
                    selectedCategory == VideoFeedCategory.MUSIC && activeSearchQuery.isBlank() -> {
                        val moodParams = musicMood?.params.orEmpty()
                        val sessionSeeds = (sessionHistoryStack.map { it.videoId } + playedVideoIdsInSession.toList())
                            .distinct()
                        if (moodParams.startsWith("fallback:")) {
                            val moodSearchQuery = moodParams.removePrefix("fallback:").trim()
                            YouTubeFeedRepository.fetchFallbackMoodMusicSongs(
                                moodKey = moodSearchQuery,
                                continuation = token,
                                forceRefresh = false
                            )
                        } else {
                            YouTubeFeedRepository.fetchMusicSongs(
                                continuation = token,
                                moodParams = moodParams.takeIf { it.isNotBlank() },
                                forceRefresh = false,
                                sessionSeedVideoIds = sessionSeeds
                            ).map { songsPage ->
                                VideoFeedPage(
                                    items = songsPage.items,
                                    continuationToken = songsPage.continuationToken
                                )
                            }
                        }
                    }

                    channelFilter != null -> {
                        YouTubeFeedRepository.fetchChannelVideos(
                            channelId = channelFilter.channelId,
                            videosParams = channelFilter.videosParams,
                            continuationToken = token,
                            forceRefresh = false
                        )
                    }

                    else -> {
                        YouTubeFeedRepository.fetchFeed(
                            category = selectedCategory,
                            searchQuery = activeSearchQuery,
                            continuationToken = token,
                            forceRefresh = false
                        )
                    }
                }
                if (requestId != activeFeedRequestId || loadedFeedKey != expectedFeedKey) return@launch
                result.onSuccess { page ->
                    if (requestId != activeFeedRequestId || loadedFeedKey != expectedFeedKey) return@onSuccess
                    if (page.items.isNotEmpty()) {
                                       val currentSnapshot = feedItems
                        val channelsSnapshot = subscribedChannels
                        val isSubscriptionsTab = selectedCategory == VideoFeedCategory.SUBSCRIPTIONS
                        val mergedItems = withContext(Dispatchers.Default) {
                            val existingIds = HashSet<String>(currentSnapshot.size + page.items.size)
                            currentSnapshot.forEach { existingIds.add(it.videoId) }
                            val appended = page.items
                                .filter { existingIds.add(it.videoId) }
                                .map { item ->
                                    when {
                                        channelFilter != null -> {
                                            val looksLikeViewCount = item.channelName.contains("view", ignoreCase = true) ||
                                                item.channelName.trim().firstOrNull()?.isDigit() == true
                                            item.copy(
                                                channelId = item.channelId.ifBlank { channelFilter.channelId },
                                                channelName = if (item.channelName.isBlank() || looksLikeViewCount) {
                                                    channelFilter.title
                                                } else {
                                                    item.channelName
                                                },
                                                channelAvatarUrl = item.channelAvatarUrl.ifBlank { channelFilter.avatarUrl },
                                                viewCountText = item.viewCountText.ifBlank {
                                                    if (looksLikeViewCount) item.channelName else ""
                                                }
                                            )
                                        }
                                        isSubscriptionsTab && item.channelAvatarUrl.isBlank() -> {
                                            val matched = channelsSnapshot.firstOrNull { ch ->
                                                (item.channelId.isNotBlank() && ch.channelId == item.channelId) ||
                                                    (item.channelName.isNotBlank() && ch.title.equals(item.channelName.trim(), ignoreCase = true))
                                            }
                                            if (matched != null && matched.avatarUrl.isNotBlank()) {
                                                item.copy(
                                                    channelId = item.channelId.ifBlank { matched.channelId },
                                                    channelAvatarUrl = matched.avatarUrl
                                                )
                                            } else {
                                                item
                                            }
                                        }
                                        else -> item
                                    }
                                }
                            if (appended.isEmpty()) currentSnapshot else currentSnapshot + appended
                        }
         if (requestId != activeFeedRequestId || loadedFeedKey != expectedFeedKey) return@onSuccess
                        feedItems = mergedItems
                        if (relatedVideos.isEmpty() && !isMusicSession) {
                            NativeYouTubePlayerEngine.updateUpNextCandidates(mergedItems)
                        }
                        if (selectedCategory == VideoFeedCategory.MUSIC) {
                            launchMusicFeedAvatarResolution(
                                expectedFeedKey = expectedFeedKey,
                                itemsToResolve = page.items,
                                cancelPrevious = false
                            )
                        }
                    }
                    continuationToken = page.continuationToken
                }
            } finally {
                if (requestId == activeFeedRequestId) {
                    isLoadingMore = false
                }
            }
        }
    }

    fun loadMoreCommentsForActiveVideo() {
        val currentState = commentsUiState
        val token = currentState.nextContinuationToken
        val targetVideoId = currentState.videoId
        if (currentState.isLoadingInitial || currentState.isLoadingMore || token.isNullOrBlank()) return
        commentsPaginationJob?.cancel()
        commentsUiState = currentState.copy(isLoadingMore = true)
        commentsPaginationJob = coroutineScope.launch {
            val result = YouTubeFeedRepository.fetchVideoComments(
                videoId = targetVideoId,
                sortOrder = currentState.sortOrder,
                explicitContinuationToken = token,
                knownTotalCountText = currentState.totalCountText,
                knownTopToken = currentState.topCommentsToken,
                knownNewestToken = currentState.newestCommentsToken
            )
            if (currentCommentsTargetVideoId() != targetVideoId) return@launch
            result.onSuccess { page ->
                val currentComments = commentsUiState.comments
                val mergedComments = withContext(Dispatchers.Default) {
                    val existingIds = HashSet<String>(currentComments.size + page.comments.size)
                    currentComments.forEach { existingIds.add(it.commentId) }
                    val appended = page.comments.filter { existingIds.add(it.commentId) }
                    if (appended.isEmpty()) currentComments else currentComments + appended
                }
                if (currentCommentsTargetVideoId() != targetVideoId) return@onSuccess
                commentsUiState = commentsUiState.copy(
                    isLoadingMore = false,
                    comments = mergedComments,
                    nextContinuationToken = page.nextContinuationToken,
                    totalCountText = page.totalCountText.ifBlank { commentsUiState.totalCountText },
                    createCommentParams = page.createCommentParams ?: commentsUiState.createCommentParams
                )
            }.onFailure {
                commentsUiState = commentsUiState.copy(isLoadingMore = false)
            }
        }
    }

    fun toggleRepliesForComment(comment: YouTubeCommentItem) {
        val targetVideoId = commentsUiState.videoId
        val existing = commentsUiState.repliesByCommentId[comment.commentId]
        if (existing != null && existing.replies.isNotEmpty()) {
            val toggled = existing.copy(isExpanded = !existing.isExpanded)
            commentsUiState = commentsUiState.copy(
                repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to toggled)
            )
            return
        }
        val token = comment.repliesContinuationToken ?: return
        val loadingState = CommentRepliesUiState(isExpanded = true, isLoading = true)
        commentsUiState = commentsUiState.copy(
            repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to loadingState)
        )
        coroutineScope.launch {
            val result = YouTubeFeedRepository.fetchCommentReplies(token)
            if (currentCommentsTargetVideoId() != targetVideoId) return@launch
            result.onSuccess { page ->
                val dedupedReplies = withContext(Dispatchers.Default) {
                    page.replies.distinctBy { it.commentId }
                }
                val loadedState = CommentRepliesUiState(
                    isExpanded = true,
                    isLoading = false,
                    replies = dedupedReplies,
                    nextContinuationToken = page.nextContinuationToken
                )
                commentsUiState = commentsUiState.copy(
                    repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to loadedState)
                )
            }.onFailure {
                val failedState = CommentRepliesUiState(
                    isExpanded = true,
                    isLoading = false,
                    errorText = "Unable to load replies."
                )
                commentsUiState = commentsUiState.copy(
                    repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to failedState)
                )
            }
        }
    }

    fun loadMoreRepliesForComment(comment: YouTubeCommentItem, nextToken: String) {
        val targetVideoId = commentsUiState.videoId
        val existing = commentsUiState.repliesByCommentId[comment.commentId] ?: return
        if (existing.isLoading || nextToken.isBlank()) return
        commentsUiState = commentsUiState.copy(
            repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to existing.copy(isLoading = true))
        )
        coroutineScope.launch {
            val result = YouTubeFeedRepository.fetchCommentReplies(nextToken)
            if (currentCommentsTargetVideoId() != targetVideoId) return@launch
            val latest = commentsUiState.repliesByCommentId[comment.commentId] ?: existing
            result.onSuccess { page ->
                val mergedReplies = withContext(Dispatchers.Default) {
                    val existingIds = HashSet<String>(latest.replies.size + page.replies.size)
                    latest.replies.forEach { existingIds.add(it.commentId) }
                    val appended = page.replies.filter { existingIds.add(it.commentId) }
                    if (appended.isEmpty()) latest.replies else latest.replies + appended
                }
                val updated = latest.copy(
                    isLoading = false,
                    replies = mergedReplies,
                    nextContinuationToken = page.nextContinuationToken
                )
                commentsUiState = commentsUiState.copy(
                    repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to updated)
                )
            }.onFailure {
                commentsUiState = commentsUiState.copy(
                    repliesByCommentId = commentsUiState.repliesByCommentId + (comment.commentId to latest.copy(isLoading = false))
                )
            }
        }
    }

    fun handleToggleVideoLike(videoId: String) {
        val prevState = commentsUiState
        if (prevState.isLikeRequestInFlight) return
        val wasLiked = prevState.videoLikeStatus == VideoLikeStatus.LIKE
        val nextLiked = !wasLiked
        val nextStatus = if (nextLiked) VideoLikeStatus.LIKE else VideoLikeStatus.INDIFFERENT
        val prevNumeric = prevState.videoLikeCountNumeric
        val nextNumeric = when {
            nextLiked && prevNumeric >= 0L -> prevNumeric + 1L
            !nextLiked && prevNumeric > 0L -> prevNumeric - 1L
            else -> prevNumeric
        }
        val nextCountText = if (nextNumeric > 0L) {
            YouTubeFeedRepository.formatCompactLikeCount(nextNumeric)
        } else {
            prevState.videoLikeCountText
        }
        commentsUiState = prevState.copy(
            videoLikeStatus = nextStatus,
            videoLikeCountNumeric = nextNumeric,
            videoLikeCountText = nextCountText,
            isLikeRequestInFlight = true
        )
        coroutineScope.launch {
            val result = YouTubeFeedRepository.setVideoLikeStatus(
                videoId = videoId,
                like = nextLiked
            )
            result.onSuccess {
                MusicTasteStore.recordLikedSong(videoId, nextLiked)
                if (currentCommentsTargetVideoId() != videoId) return@onSuccess
                commentsUiState = commentsUiState.copy(isLikeRequestInFlight = false)
                onShowStatusNotice(
                    if (nextLiked) "Added to Liked Videos" else "Removed from Liked Videos"
                )
            }.onFailure { err ->
                if (currentCommentsTargetVideoId() != videoId) return@onFailure
                commentsUiState = commentsUiState.copy(
                    videoLikeStatus = prevState.videoLikeStatus,
                    videoLikeCountNumeric = prevState.videoLikeCountNumeric,
                    videoLikeCountText = prevState.videoLikeCountText,
                    isLikeRequestInFlight = false
                )
                onShowStatusNotice(err.message ?: "Could not update like status. Reverted.")
            }
        }
    }

    fun handleSubmitNewComment(videoId: String, commentText: String) {
        val trimmed = commentText.trim()
        if (trimmed.isBlank() || commentsUiState.isPostingComment) return
        commentsUiState = commentsUiState.copy(
            isPostingComment = true,
            postErrorMessage = null,
            postSuccessMessage = null
        )
        coroutineScope.launch {
            val result = YouTubeFeedRepository.createComment(
                createCommentParams = commentsUiState.createCommentParams,
                videoId = videoId,
                commentText = trimmed
            )
            if (currentCommentsTargetVideoId() != videoId) return@launch
            result.onSuccess { createdItem ->
                val displayAuthor = if (createdItem.authorName.equals("You", ignoreCase = true) &&
                    authState.accountTitle.isNotBlank()
                ) {
                    authState.accountTitle
                } else {
                    createdItem.authorName
                }
                val finalItem = createdItem.copy(authorName = displayAuthor)
                commentsUiState = commentsUiState.copy(
                    isPostingComment = false,
                    comments = listOf(finalItem) + commentsUiState.comments.filterNot { it.commentId == finalItem.commentId },
                    postSuccessMessage = "Comment posted",
                    postErrorMessage = null
                )
            }.onFailure { err ->
                commentsUiState = commentsUiState.copy(
                    isPostingComment = false,
                    postErrorMessage = err.message ?: "Unable to post comment right now."
                )
            }
        }
    }

    fun handleSubmitCommentReply(parentComment: YouTubeCommentItem, replyText: String) {
        val targetVideoId = commentsUiState.videoId
        val trimmed = replyText.trim()
        if (trimmed.isBlank() || commentsUiState.isPostingComment) return
        commentsUiState = commentsUiState.copy(
            isPostingComment = true,
            postErrorMessage = null,
            postSuccessMessage = null
        )
        coroutineScope.launch {
            val result = YouTubeFeedRepository.createCommentReply(
                createReplyParams = parentComment.createReplyParams,
                parentCommentId = parentComment.commentId,
                commentText = trimmed
            )
            if (currentCommentsTargetVideoId() != targetVideoId) return@launch
            result.onSuccess { createdReply ->
                val displayAuthor = if (createdReply.authorName.equals("You", ignoreCase = true) &&
                    authState.accountTitle.isNotBlank()
                ) {
                    authState.accountTitle
                } else {
                    createdReply.authorName
                }
                val finalReply = createdReply.copy(authorName = displayAuthor)
                val existingThread = commentsUiState.repliesByCommentId[parentComment.commentId]
                val updatedThread = CommentRepliesUiState(
                    isExpanded = true,
                    isLoading = false,
                    replies = (existingThread?.replies ?: emptyList()).filterNot { it.commentId == finalReply.commentId } + finalReply,
                    nextContinuationToken = existingThread?.nextContinuationToken
                )
                val updatedTopComments = commentsUiState.comments.map { item ->
                    if (item.commentId == parentComment.commentId) {
                        val nextCount = item.replyCount + 1
                        item.copy(
                            replyCount = nextCount,
                            replyCountText = if (nextCount == 1) "1 reply" else "$nextCount replies"
                        )
                    } else {
                        item
                    }
                }
                commentsUiState = commentsUiState.copy(
                    isPostingComment = false,
                    comments = updatedTopComments,
                    repliesByCommentId = commentsUiState.repliesByCommentId + (parentComment.commentId to updatedThread),
                    replyTargetComment = null,
                    postSuccessMessage = "Reply posted",
                    postErrorMessage = null
                )
            }.onFailure { err ->
                commentsUiState = commentsUiState.copy(
                    isPostingComment = false,
                    postErrorMessage = err.message ?: "Unable to post reply right now."
                )
            }
        }
    }

    fun handleToggleCommentLike(
        comment: YouTubeCommentItem,
        parentCommentId: String?
    ) {
        if (!authState.isSignedIn) {
            onShowStatusNotice("Sign in via the in-app browser to like comments")
            return
        }
        val currentState = commentsUiState
        val targetVideoId = currentState.videoId
        if (comment.commentId in currentState.inFlightCommentLikeIds) return

        val nextLiked = !comment.isLiked
        val actionToken = if (nextLiked) comment.likeActionToken else comment.unlikeActionToken
        if (actionToken.isNullOrBlank()) {
            onShowStatusNotice("Unable to like this comment right now")
            return
        }

        val optimisticCountText = YouTubeFeedRepository.computeOptimisticCommentLikeCount(
            comment = comment,
            nextLiked = nextLiked
        )

        fun patchCommentLikeState(
            state: VideoCommentsUiState,
            liked: Boolean,
            countText: String,
            inFlight: Boolean
        ): VideoCommentsUiState {
            val nextInFlight = if (inFlight) {
                state.inFlightCommentLikeIds + comment.commentId
            } else {
                state.inFlightCommentLikeIds - comment.commentId
            }
            return if (parentCommentId == null) {
                state.copy(
                    comments = state.comments.map { item ->
                        if (item.commentId == comment.commentId) {
                            item.copy(isLiked = liked, likeCountText = countText)
                        } else {
                            item
                        }
                    },
                    inFlightCommentLikeIds = nextInFlight
                )
            } else {
                val existingThread = state.repliesByCommentId[parentCommentId]
                val updatedRepliesMap = if (existingThread != null) {
                    val updatedThread = existingThread.copy(
                        replies = existingThread.replies.map { reply ->
                            if (reply.commentId == comment.commentId) {
                                reply.copy(isLiked = liked, likeCountText = countText)
                            } else {
                                reply
                            }
                        }
                    )
                    state.repliesByCommentId + (parentCommentId to updatedThread)
                } else {
                    state.repliesByCommentId
                }
                state.copy(
                    repliesByCommentId = updatedRepliesMap,
                    inFlightCommentLikeIds = nextInFlight
                )
            }
        }

        commentsUiState = patchCommentLikeState(
            state = currentState,
            liked = nextLiked,
            countText = optimisticCountText,
            inFlight = true
        )

        coroutineScope.launch {
            val result = YouTubeFeedRepository.setCommentLikeStatus(actionToken)
            if (currentCommentsTargetVideoId() != targetVideoId) return@launch
            result.onSuccess {
                commentsUiState = commentsUiState.copy(
                    inFlightCommentLikeIds = commentsUiState.inFlightCommentLikeIds - comment.commentId
                )
            }.onFailure { err ->
                commentsUiState = patchCommentLikeState(
                    state = commentsUiState,
                    liked = comment.isLiked,
                    countText = comment.likeCountText,
                    inFlight = false
                )
                onShowStatusNotice(err.message ?: "Could not update comment like")
            }
        }
    }

    fun startNativeVideoPlayback(
        item: VideoFeedItem,
        audioOnly: Boolean = false,
        preserveMusicSession: Boolean = false,
        preserveMiniState: Boolean = false,
        recordPreviousInHistory: Boolean = true,
        overridePlaylistPool: List<VideoFeedItem>? = null,
        preserveActivePlaylistPool: Boolean = false,
        overrideMusicSession: Boolean? = null
    ) {
        val outgoingWatchItem = activeWatchItem
        if (recordPreviousInHistory &&
            outgoingWatchItem != null &&
            outgoingWatchItem.videoId.isNotBlank() &&
            outgoingWatchItem.videoId != item.videoId
        ) {
            sessionHistoryStack = (sessionHistoryStack.filterNot { it.videoId == outgoingWatchItem.videoId } + outgoingWatchItem)
                .takeLast(50)
        }
        val stream = YouTubeStreamExtractor.buildFromFeedItem(item)
        val isSwitchingToDifferentVideo =
            NativeYouTubePlayerEngine.state.value.videoId != item.videoId
        val desiredOverrideQuality = when {
            audioOnly -> YouTubeQualityOption.AUDIO_ONLY
            isSwitchingToDifferentVideo -> YouTubeQualityOption.Q_360P
            NativeYouTubePlayerEngine.state.value.selectedQuality == YouTubeQualityOption.AUDIO_ONLY ->
                NativeYouTubePlayerEngine.getLastNonAudioQuality()
            else -> null
        }

        val resolvedPlaylistPool = when {
            overridePlaylistPool != null -> overridePlaylistPool
            preserveActivePlaylistPool -> activePlaylistUpNextPool
            else -> null
        }
        activePlaylistUpNextPool = resolvedPlaylistPool

        val nextMusicSession = when {
            overrideMusicSession != null -> overrideMusicSession
            preserveMusicSession -> isMusicSession
            else -> selectedCategory == VideoFeedCategory.MUSIC &&
                activeSearchQuery.isBlank() &&
                selectedSubscribedChannel == null
        }
        isMusicSession = nextMusicSession
              pendingAutoplayNextItem = null
        playedVideoIdsInSession = playedVideoIdsInSession + item.videoId
        if (nextMusicSession || YouTubeFeedRepository.isStrictMusicSongItem(item)) {
            MusicTasteStore.recordPlayedSong(item.videoId)
        }

        val savedStartSeconds = if (!stream.isLive && !nextMusicSession && WatchProgressStore.isResumePlaybackEnabled(context)) {
            WatchProgressStore.getPositionSec(item.videoId)
        } else {
            0
        }

        // Synchronously update player state (increment playbackRequestId, set isVideoReadyForDisplay = false,
        // reset positionMs = 0L, durationMs = 0L, hasFatalPlaybackError = false) BEFORE any WebView load command
        NativeYouTubePlayerEngine.playExtractedStream(
            context = context,
            tabId = VIDEOS_HUB_VIRTUAL_TAB_ID,
            stream = stream,
            coolEcoMode = coolEcoMode,
            overrideQuality = desiredOverrideQuality,
            startSeconds = savedStartSeconds,
            isMusicSession = nextMusicSession
        )

        activeWatchItem = item
        if (!preserveMiniState) {
            isWatchSheetExpanded = !audioOnly
        }
        isExtractionFailedDrm = false
        extractionFailureReason = ""
        extractionJob?.cancel()
        if (!preserveMiniState) {
            coroutineScope.launch {
                miniDismissFraction.snapTo(0f)
                playerExpandFraction.snapTo(if (audioOnly) 0f else 1f)
            }
        }

        // Cancel stale comment coroutines and reset comments state when switching videos
        isCommentsPanelOpen = false
        loadInitialCommentsForVideo(videoId = item.videoId, sortOrder = CommentSortOrder.TOP)

        if (audioOnly) {
            onShowStatusNotice("Starting background audio: ${item.title}")
        }

        if (resolvedPlaylistPool != null && resolvedPlaylistPool.isNotEmpty()) {
            relatedVideosJob?.cancel()
            musicUpNextAvatarResolutionJob?.cancel()
            val currentIdx = resolvedPlaylistPool.indexOfFirst { it.videoId == item.videoId }
            val remainingPlaylistTracks = if (currentIdx >= 0) {
                resolvedPlaylistPool.drop(currentIdx + 1) + resolvedPlaylistPool.take(currentIdx)
            } else {
                resolvedPlaylistPool.filterNot { it.videoId == item.videoId }
            }
            relatedVideos = remainingPlaylistTracks
            isLoadingRelated = false
            NativeYouTubePlayerEngine.updateUpNextCandidates(
                remainingPlaylistTracks.ifEmpty { resolvedPlaylistPool }
            )
        } else {
            // Keep auto-next candidates strictly song-only during Music sessions and fetch Up Next in parallel
            val interimCandidates = if (nextMusicSession) {
                relatedVideos
                    .filter { it.videoId != item.videoId && YouTubeFeedRepository.isStrictMusicSongItem(it) }
                    .ifEmpty {
                        feedItems.filter {
                            it.videoId != item.videoId && YouTubeFeedRepository.isStrictMusicSongItem(it)
                        }
                    }
            } else {
                feedItems
            }
            NativeYouTubePlayerEngine.updateUpNextCandidates(interimCandidates)
            loadUpNextForActiveVideo(
                item = item,
                musicSession = nextMusicSession
            )
        }
    }

    fun playLocalPlaylist(
        playlist: LocalPlaylist,
        startIndex: Int = 0,
        shuffle: Boolean = false
    ) {
        if (playlist.items.isEmpty()) return
        val playlistIsMusic = LocalPlaylistStore.isPlaylistAllMusic(playlist)
        val orderedPool = if (shuffle) {
            playlist.items.shuffled()
        } else {
            val safeIdx = startIndex.coerceIn(0, playlist.items.lastIndex)
            playlist.items.drop(safeIdx) + playlist.items.take(safeIdx)
        }
        isShuffleEnabled = shuffle
        playedVideoIdsInSession = emptySet()
        playNextQueue = emptyList()
        startNativeVideoPlayback(
            item = orderedPool.first(),
            audioOnly = false,
            overridePlaylistPool = orderedPool,
            overrideMusicSession = playlistIsMusic
        )
        onShowStatusNotice(
            if (shuffle) "Shuffling \"${playlist.name}\"" else "Playing \"${playlist.name}\""
        )
    }

    fun playChannelPlaylist(
        playlistTitle: String,
        items: List<VideoFeedItem>,
        startIndex: Int = 0,
        shuffle: Boolean = false
    ) {
        if (items.isEmpty()) return
        val orderedPool = if (shuffle) {
            items.shuffled()
        } else {
            val safeIdx = startIndex.coerceIn(0, items.lastIndex)
            items.drop(safeIdx) + items.take(safeIdx)
        }
        isShuffleEnabled = shuffle
        playedVideoIdsInSession = emptySet()
        playNextQueue = emptyList()
        startNativeVideoPlayback(
            item = orderedPool.first(),
            audioOnly = false,
            overridePlaylistPool = orderedPool,
            overrideMusicSession = false
        )
        onShowStatusNotice(
            if (shuffle) "Shuffling \"$playlistTitle\"" else "Playing \"$playlistTitle\""
        )
    }
    LaunchedEffect(pendingExternalVideoId) {
        val externalVideoId = pendingExternalVideoId
        if (!externalVideoId.isNullOrBlank()) {
            MainActivity.consumeExternalVideoId()
            val matchedItem = feedItems.firstOrNull { it.videoId == externalVideoId }
                ?: relatedVideos.firstOrNull { it.videoId == externalVideoId }
                ?: VideoFeedItem(
                    videoId = externalVideoId,
                    title = "YouTube Video",
                    channelName = "YouTube",
                    channelAvatarUrl = "",
                    thumbnailUrl = "https://i.ytimg.com/vi/$externalVideoId/hqdefault.jpg",
                    durationText = "",
                    viewCountText = "",
                    publishedTimeText = ""
                )
            startNativeVideoPlayback(
                item = matchedItem,
                audioOnly = false
            )
        }
    }

    DisposableEffect(Unit) {
        NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener = { interceptedVideoId ->
            val matchedItem = feedItems.firstOrNull { it.videoId == interceptedVideoId }
                ?: relatedVideos.firstOrNull { it.videoId == interceptedVideoId }
                ?: VideoFeedItem(
                    videoId = interceptedVideoId,
                    title = "YouTube Video",
                    channelName = "YouTube",
                    channelAvatarUrl = "",
                    thumbnailUrl = "https://i.ytimg.com/vi/$interceptedVideoId/hqdefault.jpg",
                    durationText = "",
                    viewCountText = "",
                    publishedTimeText = ""
                )
            startNativeVideoPlayback(
                item = matchedItem,
                audioOnly = false,
                preserveMusicSession = isMusicSession && relatedVideos.any { it.videoId == interceptedVideoId }
            )
        }
        onDispose {
            if (NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener != null) {
                NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener = null
            }
        }
    }

    LaunchedEffect(
        activeWatchItem?.videoId,
        isWatchSheetExpanded,
        isPlayerFullscreen,
        isPlayerAudioOnly
    ) {
        val isMinimized = activeWatchItem == null || (!isPlayerFullscreen && !isWatchSheetExpanded)
        val activity = context as? MainActivity
        if (activity != null) {
            activity.updatePipPlaybackContext(
                isMinimizedToMiniPlayer = isMinimized,
                isAudioOnlyMusicSession = isPlayerAudioOnly
            )
        } else {
            MainActivity.updatePipPlaybackContext(
                isMinimizedToMiniPlayer = isMinimized,
                isAudioOnlyMusicSession = isPlayerAudioOnly
            )
        }
    }

    val currentActiveWatchItemForQueue by rememberUpdatedState(activeWatchItem)
    val currentRelatedVideosForQueue by rememberUpdatedState(relatedVideos)
    val currentPlaylistPoolForQueue by rememberUpdatedState(activePlaylistUpNextPool)
    val currentFeedItemsForQueue by rememberUpdatedState(feedItems)
    val currentIsMusicSessionForQueue by rememberUpdatedState(isMusicSession)
    val currentRepeatModeForQueue by rememberUpdatedState(repeatMode)
    val currentIsShuffleEnabledForQueue by rememberUpdatedState(isShuffleEnabled)
    val currentPlayNextQueue by rememberUpdatedState(playNextQueue)
    val currentPlayedIdsForQueue by rememberUpdatedState(playedVideoIdsInSession)
    val currentSessionHistoryForQueue by rememberUpdatedState(sessionHistoryStack)
    val currentIsPlayerAudioOnlyForQueue by rememberUpdatedState(isPlayerAudioOnly)
    val currentIsWatchSheetExpandedForQueue by rememberUpdatedState(isWatchSheetExpanded)

    fun playPreviousOrRestart(): Boolean {
        val playerSnapshot = NativeYouTubePlayerEngine.state.value
        if (playerSnapshot.stream == null) return false
        if (playerSnapshot.isLive) {
            NativeYouTubePlayerEngine.seekToMs(0L)
            return true
        }
        val currentPosMs = NativeYouTubePlayerEngine.progressState.value.positionMs
        if (currentPosMs > 3_000L) {
            NativeYouTubePlayerEngine.seekToMs(0L)
            return true
        }
        val history = currentSessionHistoryForQueue
        val previousItem = history.lastOrNull()
        if (previousItem != null) {
            sessionHistoryStack = history.dropLast(1)
            startNativeVideoPlayback(
                item = previousItem,
                audioOnly = currentIsPlayerAudioOnlyForQueue,
                preserveMusicSession = true,
                preserveMiniState = true,
                recordPreviousInHistory = false,
                preserveActivePlaylistPool = true
            )
            return true
        }
        NativeYouTubePlayerEngine.seekToMs(0L)
        return true
    }

    fun advancePlaybackQueue(isManualNext: Boolean): Boolean {
        val playerSnapshot = NativeYouTubePlayerEngine.state.value
        if (!isManualNext && playerSnapshot.isLive) return false

        val currentId = currentActiveWatchItemForQueue?.videoId ?: playerSnapshot.videoId
        val activeRepeatMode = currentRepeatModeForQueue
        val shuffleEnabled = currentIsShuffleEnabledForQueue
        val musicOnly = currentIsMusicSessionForQueue
        val preserveAudioOnly = if (isManualNext) false else currentIsPlayerAudioOnlyForQueue

        // Step 1 (Auto-end only): REPEAT_ONE replays seamlessly from 0 without reloading or losing isMusicSession
        if (!isManualNext && activeRepeatMode == RepeatMode.REPEAT_ONE) {
            return NativeYouTubePlayerEngine.replayCurrentFromStart()
        }

        // Gate automatic next-video playback on persisted Autoplay Next setting (manual Next still works)
        if (!isManualNext && !MainActivity.autoplayNextEnabledState.value) {
            return false
        }

        // Step 2: Pop the first item from Play Next queue if non-empty
        val queuedList = currentPlayNextQueue
        if (queuedList.isNotEmpty()) {
            val nextQueued = queuedList.first()
            playNextQueue = queuedList.drop(1)
            startNativeVideoPlayback(
                item = nextQueued,
                audioOnly = preserveAudioOnly,
                preserveMusicSession = true,
                preserveMiniState = true,
                preserveActivePlaylistPool = true
            )
            return true
        }

        val activePlaylistPool = currentPlaylistPoolForQueue
        val upNextPool = if (!activePlaylistPool.isNullOrEmpty()) {
            activePlaylistPool.filter { it.videoId.isNotBlank() }
        } else {
            currentRelatedVideosForQueue
                .filter { it.videoId.isNotBlank() && (!musicOnly || YouTubeFeedRepository.isStrictMusicSongItem(it)) }
                .ifEmpty {
                    currentFeedItemsForQueue.filter {
                        it.videoId.isNotBlank() && (!musicOnly || YouTubeFeedRepository.isStrictMusicSongItem(it))
                    }
                }
        }
        if (upNextPool.isEmpty()) return false

        // Step 3: Shuffle mode picks a random unplayed track from upNext (avoiding current videoId)
        if (shuffleEnabled) {
            val candidates = upNextPool.filter { it.videoId != currentId }
            if (candidates.isEmpty()) {
                if (activeRepeatMode == RepeatMode.REPEAT_ALL) {
                    return NativeYouTubePlayerEngine.replayCurrentFromStart()
                }
                return false
            }
            val unplayed = candidates.filter { it.videoId !in currentPlayedIdsForQueue }
            val picked = if (unplayed.isNotEmpty()) {
                unplayed.random()
            } else {
                playedVideoIdsInSession = setOfNotNull(currentId)
                candidates.random()
            }
            startNativeVideoPlayback(
                item = picked,
                audioOnly = preserveAudioOnly,
                preserveMusicSession = true,
                preserveMiniState = true,
                preserveActivePlaylistPool = true
            )
            return true
        }

        // Step 4: Sequential next item in upNext; wrap to first item when at end and REPEAT_ALL is active
        val currentIdx = upNextPool.indexOfFirst { it.videoId == currentId }
        val nextSequential = when {
            currentIdx >= 0 && currentIdx + 1 < upNextPool.size -> upNextPool[currentIdx + 1]
            currentIdx >= 0 && activeRepeatMode == RepeatMode.REPEAT_ALL -> upNextPool.firstOrNull()
            currentIdx >= 0 -> null
            else -> upNextPool.firstOrNull { it.videoId != currentId }
                ?: if (activeRepeatMode == RepeatMode.REPEAT_ALL) upNextPool.firstOrNull() else null
        } ?: return false

        startNativeVideoPlayback(
            item = nextSequential,
            audioOnly = preserveAudioOnly,
            preserveMusicSession = true,
            preserveMiniState = true,
            preserveActivePlaylistPool = true
        )
        return true
    }

       fun peekNextAutoplayCandidate(): VideoFeedItem? {
        val playerSnapshot = NativeYouTubePlayerEngine.state.value
        if (playerSnapshot.isLive) return null
        val currentId = currentActiveWatchItemForQueue?.videoId ?: playerSnapshot.videoId
        val activeRepeatMode = currentRepeatModeForQueue
        val musicOnly = currentIsMusicSessionForQueue

        val queuedList = currentPlayNextQueue
        if (queuedList.isNotEmpty()) return queuedList.first()

        val activePlaylistPool = currentPlaylistPoolForQueue
        val upNextPool = if (!activePlaylistPool.isNullOrEmpty()) {
            activePlaylistPool.filter { it.videoId.isNotBlank() }
        } else {
            currentRelatedVideosForQueue
                .filter { it.videoId.isNotBlank() && (!musicOnly || YouTubeFeedRepository.isStrictMusicSongItem(it)) }
                .ifEmpty {
                    currentFeedItemsForQueue.filter {
                        it.videoId.isNotBlank() && (!musicOnly || YouTubeFeedRepository.isStrictMusicSongItem(it))
                    }
                }
        }
        if (upNextPool.isEmpty()) return null

        if (currentIsShuffleEnabledForQueue) {
            val candidates = upNextPool.filter { it.videoId != currentId }
            val unplayed = candidates.filter { it.videoId !in currentPlayedIdsForQueue }
            return unplayed.firstOrNull() ?: candidates.firstOrNull()
        }

        val currentIdx = upNextPool.indexOfFirst { it.videoId == currentId }
        return when {
            currentIdx >= 0 && currentIdx + 1 < upNextPool.size -> upNextPool[currentIdx + 1]
            currentIdx >= 0 && activeRepeatMode == RepeatMode.REPEAT_ALL -> upNextPool.firstOrNull()
            currentIdx >= 0 -> null
            else -> upNextPool.firstOrNull { it.videoId != currentId }
                ?: if (activeRepeatMode == RepeatMode.REPEAT_ALL) upNextPool.firstOrNull() else null
        }
    }

    LaunchedEffect(pendingAutoplayNextItem?.videoId) {
        val target = pendingAutoplayNextItem ?: return@LaunchedEffect
        for (sec in 5 downTo 1) {
            autoplayCountdownSeconds = sec
            delay(1000L)
            if (pendingAutoplayNextItem?.videoId != target.videoId) return@LaunchedEffect
        }
        pendingAutoplayNextItem = null
        advancePlaybackQueue(isManualNext = true)
    }

    DisposableEffect(Unit) {
        NativeYouTubePlayerEngine.onVideoEndedListener = {
            when {
                SleepTimerManager.isAutoplaySuppressed() -> false
                currentRepeatModeForQueue == RepeatMode.REPEAT_ONE ->
                    NativeYouTubePlayerEngine.replayCurrentFromStart()
                !MainActivity.autoplayNextEnabledState.value -> false
                                currentIsPlayerAudioOnlyForQueue ||
                    MainActivity.isInPictureInPictureModeFlow.value ||
                    (!currentIsWatchSheetExpandedForQueue && !NativeYouTubePlayerEngine.state.value.isFullscreen) ->
                    advancePlaybackQueue(isManualNext = false)
else -> {
                    val nextCandidate = peekNextAutoplayCandidate()
                    if (nextCandidate != null) {
                        autoplayCountdownSeconds = 5
                        pendingAutoplayNextItem = nextCandidate
                    }
                    false
                }
            }
        }
     MainActivity.onPipNextVideoRequested = {
            advancePlaybackQueue(isManualNext = true)
        }
        com.example.MediaPlaybackService.onSkipNextCallback = { _ ->
            advancePlaybackQueue(isManualNext = true)
        }
                com.example.MediaPlaybackService.onSkipPreviousCallback = { _ ->
            playPreviousOrRestart()
        }
        NativeYouTubePlayerEngine.onSkipNextRequested = {
            advancePlaybackQueue(isManualNext = true)
        }
        NativeYouTubePlayerEngine.onSkipPreviousRequested = {
            playPreviousOrRestart()
        }
        onDispose {
            NativeYouTubePlayerEngine.onVideoEndedListener = null
            NativeYouTubePlayerEngine.onSkipNextRequested = null
            NativeYouTubePlayerEngine.onSkipPreviousRequested = null
            MainActivity.onPipNextVideoRequested = null
            com.example.MediaPlaybackService.onSkipNextCallback = null
            com.example.MediaPlaybackService.onSkipPreviousCallback = null
            MainActivity.updatePipPlaybackContext(
                isMinimizedToMiniPlayer = false,
                isAudioOnlyMusicSession = false
            )
        }
    }

    LaunchedEffect(
        selectedCategory,
        activeSearchQuery,
        selectedSubscribedChannel?.channelId,
        selectedMusicMood?.params
    ) {
        loadFeed(
            category = selectedCategory,
            query = activeSearchQuery,
            forceRefresh = false,
            channelFilter = if (selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && activeSearchQuery.isBlank()) {
                selectedSubscribedChannel
            } else {
                null
            },
            musicMood = if (selectedCategory == VideoFeedCategory.MUSIC && activeSearchQuery.isBlank()) {
                selectedMusicMood
            } else {
                null
            }
        )
    }

    // Handle hardware Back inside Videos Hub:
    // 0. If the in-tree Update Popup, Account Card, or All Subscribed Channels modal is open, dismiss it
    // 1. If ExoPlayer is fullscreen, BravoNativeYouTubePlayer handles exiting fullscreen
    // 2. If in-tree Comments Panel is open inside Watch Sheet, close Comments Panel first
    // 3. If Watch Sheet is expanded, smoothly spring-minimize it to Mini-Player (or close if failed)
    // 4. If a Subscribed Channel filter is active inside Subscriptions, clear it back to All Subscriptions
    // 5. If activeSearchQuery is non-empty, clear search back to category feed
    // 6. Otherwise return to Browser Mode (or let system back exit normally in standalone Videos app)
    val isPlayerMostlyExpanded by remember {
        derivedStateOf { activeWatchItem != null && playerExpandFraction.value > 0.5f }
    }
    var isFeedScrolledDown by remember { mutableStateOf(false) }
    val scrollFeedToTopRef = remember {
        object {
            var scrollToTop: () -> Unit = {}
        }
    }
    BackHandler(
        enabled = !isPlayerFullscreen && !authState.isSignInWebViewVisible
    ) {
        when {
            isSearchFocused -> {
                isSearchFocused = false
                focusManager.clearFocus()
            }
            activeVideoCardOptions != null -> {
                activeVideoCardOptions = null
            }
            updateUiState.isPopupVisible -> {
                UpdateChecker.closeUpdatePopup()
            }
            saveToPlaylistTarget != null -> {
                saveToPlaylistTarget = null
            }
            authState.isAccountCardVisible -> {
                YouTubeAuthManager.closeAccountCard()
            }
            isAllChannelsOverlayOpen -> {
                isAllChannelsOverlayOpen = false
            }
            isCommentsPanelOpen && (isWatchSheetExpanded || playerExpandFraction.value > 0.5f) -> {
                isCommentsPanelOpen = false
            }
            isWatchSheetExpanded || playerExpandFraction.value > 0.5f -> {
                if (isExtractionFailedDrm) {
                    dismissActivePlayerAnimated()
                } else {
                    animateWatchSheetTo(false)
                }
            }
            activeChannelTarget != null -> {
                activeChannelTarget = null
            }
            selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && selectedSubscribedChannel != null -> {
                selectedSubscribedChannel = null
            }
            selectedCategory == VideoFeedCategory.WATCH_LATER &&
                watchLaterSubTab == WatchLaterSubTab.MY_PLAYLISTS &&
                selectedLocalPlaylistId != null -> {
                selectedLocalPlaylistId = null
            }
            activeSearchQuery.isNotEmpty() -> {
                searchInput = ""
                activeSearchQuery = ""
            }
            isFeedScrolledDown -> {
                scrollFeedToTopRef.scrollToTop()
            }
                       else -> {
                if (!isStandaloneVideosApp) {
                    onBackToBrowser()
                } else {
                    extractionJob?.cancel()
                    relatedVideosJob?.cancel()
                    musicUpNextAvatarResolutionJob?.cancel()
                    commentsJob?.cancel()
                    commentsPaginationJob?.cancel()
                    NativeYouTubePlayerEngine.releaseOrHideForTab(VIDEOS_HUB_VIRTUAL_TAB_ID)
                    activeWatchItem = null
                    isWatchSheetExpanded = false
                                      if (MainActivity.isAutoClearCacheOnExitEnabled(context)) {
                        MainActivity.clearAppCacheSafely(context)
                    }
                    (context as? android.app.Activity)?.finishAndRemoveTask()
                }
            }
       }
    }

    val isPipFullBleed = (isInPipMode || isTransitioningToPip) && activeWatchItem != null

    // YouTube-style quick-return collapsing top header state (GPU translationY only; zero relayout during scroll)
    val feedHeaderDensity = LocalDensity.current
    var headerHeightPx by remember { mutableFloatStateOf(0f) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    var headerSnapJob by remember { mutableStateOf<Job?>(null) }
    val headerHeightDp = with(feedHeaderDensity) { headerHeightPx.toDp() }
    val activeFeedScrollCheck = remember {
        object {
            var isAtVeryTop: () -> Boolean = { true }
            var isScrolledPastHeader: () -> Boolean = { false }
        }
    }

    fun animateHeaderOffsetTo(targetPx: Float, durationMs: Int = 220) {
        val clampedTarget = if (headerHeightPx > 0f) {
            targetPx.coerceIn(-headerHeightPx, 0f)
        } else {
            0f
        }
        headerSnapJob?.cancel()
        if (kotlin.math.abs(headerOffsetPx - clampedTarget) < 0.5f) {
            headerOffsetPx = clampedTarget
            return
        }
        val startValue = headerOffsetPx
        headerSnapJob = coroutineScope.launch {
            animate(
                initialValue = startValue,
                targetValue = clampedTarget,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            ) { value, _ ->
                headerOffsetPx = value
            }
        }
    }

    fun resetHeaderToVisible() {
        animateHeaderOffsetTo(0f, durationMs = 200)
    }

    val quickReturnNestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val maxCollapse = headerHeightPx
                if (maxCollapse <= 0f) return Offset.Zero
                val deltaY = when {
                    consumed.y != 0f -> consumed.y
                    available.y > 0f && headerOffsetPx < 0f -> available.y
                    else -> 0f
                }
                if (deltaY != 0f) {
                    headerSnapJob?.cancel()
                    headerOffsetPx = (headerOffsetPx + deltaY).coerceIn(-maxCollapse, 0f)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val maxCollapse = headerHeightPx
                if (maxCollapse > 0f && headerOffsetPx < 0f && headerOffsetPx > -maxCollapse) {
                    if (activeFeedScrollCheck.isAtVeryTop()) {
                        animateHeaderOffsetTo(0f, durationMs = 180)
                    } else if (activeFeedScrollCheck.isScrolledPastHeader()) {
                        val snapTarget = if (headerOffsetPx > -maxCollapse * 0.5f) 0f else -maxCollapse
                        animateHeaderOffsetTo(snapTarget, durationMs = 180)
                    }
                }
                return Velocity.Zero
            }
        }
    }

    // Smoothly restore the top header whenever tabs, filter chips, channel filters, playlists, or search state change
    LaunchedEffect(
        selectedCategory,
        activeSearchQuery,
        selectedMusicMood,
        selectedSubscribedChannel,
        watchLaterSubTab,
        selectedLocalPlaylistId,
        authState.isSignedIn
    ) {
        isFeedScrolledDown = false
        resetHeaderToVisible()
    }

    CompositionLocalProvider(
        LocalOpenVideoCardOptions provides { request -> activeVideoCardOptions = request }
    ) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isPipFullBleed) Color.Black else MaterialTheme.colorScheme.background)
            .testTag("videos_hub_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .graphicsLayer {
                    alpha = if (isPipFullBleed) 0f else 1f
                }
        ) {
            // Feed viewport holding the scrollable list beneath + quick-return collapsing top header floating above
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
            ) {
                // 3. Main Adaptive Feed Content (1 Column on Phone, 2/3/4 Columns on Tablet)
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val screenWidthDp = maxWidth.value.toInt()
                    val gridColumns = remember(screenWidthDp) { resolveFeedGridColumns(screenWidthDp.dp) }
                    val gridCells = remember(gridColumns) { GridCells.Fixed(gridColumns) }
                    val isTabletGrid = gridColumns > 1
                    val isShowingMyPlaylists = selectedCategory == VideoFeedCategory.WATCH_LATER &&
                        activeSearchQuery.isEmpty() &&
                        watchLaterSubTab == WatchLaterSubTab.MY_PLAYLISTS
                    val isShowingGuestWatchLaterNotice = selectedCategory == VideoFeedCategory.WATCH_LATER &&
                        activeSearchQuery.isEmpty() &&
                        watchLaterSubTab == WatchLaterSubTab.WATCH_LATER &&
                        !authState.isSignedIn

                    if (isShowingMyPlaylists) {
                        MyPlaylistsSectionView(
                            playlists = localPlaylists,
                            selectedPlaylistId = selectedLocalPlaylistId,
                            gridColumns = gridColumns,
                            bottomPaddingDp = if (activeWatchItem != null && !isWatchSheetExpanded) 96 else 24,
                            watchedProgressMap = watchedProgressMap,
                            onSelectPlaylist = { plId -> selectedLocalPlaylistId = plId },
                            onCreatePlaylist = { name ->
                                val created = LocalPlaylistStore.createPlaylist(name)
                                if (created != null) {
                                    onShowStatusNotice("Created playlist \"${created.name}\"")
                                }
                            },
                            onRenamePlaylist = { plId, newName ->
                                if (LocalPlaylistStore.renamePlaylist(plId, newName)) {
                                    onShowStatusNotice("Renamed playlist to \"$newName\"")
                                }
                            },
                            onDeletePlaylist = { plId ->
                                if (LocalPlaylistStore.deletePlaylist(plId)) {
                                    if (selectedLocalPlaylistId == plId) {
                                        selectedLocalPlaylistId = null
                                    }
                                    onShowStatusNotice("Deleted playlist")
                                }
                            },
                            onRemoveVideoFromPlaylist = { plId, vid ->
                                if (LocalPlaylistStore.removeVideoFromPlaylist(plId, vid)) {
                                    onShowStatusNotice("Removed from playlist")
                                }
                            },
                            onPlayPlaylist = { playlist, startIdx, shuffle ->
                                playLocalPlaylist(playlist = playlist, startIndex = startIdx, shuffle = shuffle)
                            },
                            onEnqueuePlayNext = { nextVideo -> enqueuePlayNext(nextVideo) },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = headerHeightDp)
                        )
                    } else if (isShowingGuestWatchLaterNotice) {
                        GuestWatchLaterNoticeView(
                            onStartSignIn = { YouTubeAuthManager.startOptionalSignInFlow() },
                            onOpenMyPlaylists = { watchLaterSubTab = WatchLaterSubTab.MY_PLAYLISTS },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = headerHeightDp)
                        )
                    } else {
                        val activeFeedKey = "${selectedCategory.name}|${activeSearchQuery.trim()}|${selectedSubscribedChannel?.channelId.orEmpty()}|${selectedMusicMood?.params.orEmpty()}"
                        val showFullScreenInitialLoading = isLoadingInitial && feedItems.isEmpty()

                        AnimatedContent(
                            targetState = Triple(
                                activeFeedKey,
                                showFullScreenInitialLoading,
                                feedError != null && feedItems.isEmpty()
                            ),
                            transitionSpec = {
                                fadeIn(tween(180, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(tween(130, easing = FastOutSlowInEasing))
                            },
                            label = "vidtube_feed_section_transition",
                            modifier = Modifier.fillMaxSize()
                        ) { (_, loadingState, errorState) ->
                            when {
                                loadingState -> {
                                    VideosShimmerSkeletonList(
                                        gridColumns = gridColumns,
                                        topContentPadding = headerHeightDp
                                    )
                                }

                                errorState -> {
                                    VideosOfflineRetryState(
                                        message = feedError ?: "Unable to load videos",
                                        onRetry = { loadFeed(forceRefresh = true) },
                                        topContentPadding = headerHeightDp
                                    )
                                }

                                else -> {
                                    val currentIsLoadingInitial by rememberUpdatedState(isLoadingInitial)
                                    val currentIsLoadingMore by rememberUpdatedState(isLoadingMore)
                                    val currentIsPullRefreshing by rememberUpdatedState(isPullRefreshing)
                                    val currentContinuationToken by rememberUpdatedState(continuationToken)
                                    val currentLoadMorePage by rememberUpdatedState(::loadMorePage)
                                    val pullToRefreshState = rememberPullToRefreshState()

                                    PullToRefreshBox(
                                        isRefreshing = isPullRefreshing,
                                        onRefresh = { loadFeed(forceRefresh = true, isPullToRefresh = true) },
                                        state = pullToRefreshState,
                                        indicator = {
                                            PullToRefreshDefaults.Indicator(
                                                state = pullToRefreshState,
                                                isRefreshing = isPullRefreshing,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .padding(top = headerHeightDp)
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("videos_hub_pull_to_refresh")
                                    ) {
                                                                              val isHistoryFeedActive = selectedCategory == VideoFeedCategory.HISTORY && activeSearchQuery.isEmpty()
                                        val groupedHistorySections = remember(feedItems, isHistoryFeedActive) {
                                            if (isHistoryFeedActive) groupHistoryItemsByDate(feedItems) else emptyList()
                                        }

                                        if (isTabletGrid) {
                                            val feedGridState = rememberLazyGridState()
                                            SideEffect {
                                                activeFeedScrollCheck.isAtVeryTop = {
                                                    feedGridState.firstVisibleItemIndex == 0 &&
                                                        feedGridState.firstVisibleItemScrollOffset == 0
                                                }
                                                activeFeedScrollCheck.isScrolledPastHeader = {
                                                    feedGridState.firstVisibleItemIndex > 0 ||
                                                        feedGridState.firstVisibleItemScrollOffset >= headerHeightPx.roundToInt()
                                                }
                                                scrollFeedToTopRef.scrollToTop = {
                                                    resetHeaderToVisible()
                                                    coroutineScope.launch {
                                                        feedGridState.animateScrollToItem(0)
                                                    }
                                                }
                                            }
                                            LaunchedEffect(feedGridState) {
                                                snapshotFlow {
                                                    feedGridState.firstVisibleItemIndex > 0 ||
                                                        feedGridState.firstVisibleItemScrollOffset > 0
                                                }
                                                    .distinctUntilChanged()
                                                    .collect { scrolled ->
                                                        isFeedScrolledDown = scrolled
                                                    }
                                            }
                                            LaunchedEffect(feedGridState, gridColumns) {
                                                snapshotFlow {
                                                    val layoutInfo = feedGridState.layoutInfo
                                                    val totalItems = layoutInfo.totalItemsCount
                                                    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                                                    val nearEnd = totalItems > 0 &&
                                                        lastVisibleIndex >= totalItems - (gridColumns * 2 + 2)
                                                    nearEnd to totalItems
                                                }
                                                    .distinctUntilChanged()
                                                    .collect { (nearEnd, _) ->
                                                        if (nearEnd &&
                                                            !currentIsLoadingInitial &&
                                                            !currentIsLoadingMore &&
                                                            !currentIsPullRefreshing &&
                                                            !currentContinuationToken.isNullOrBlank()
                                                        ) {
                                                            currentLoadMorePage()
                                                        }
                                                    }
                                            }
                                            LazyVerticalGrid(
                                                state = feedGridState,
                                                columns = gridCells,
                                                contentPadding = PaddingValues(
                                                    start = 8.dp,
                                                    end = 8.dp,
                                                    top = headerHeightDp + 6.dp,
                                                    bottom = if (activeWatchItem != null && !isWatchSheetExpanded) 96.dp else 24.dp
                                                ),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .nestedScroll(quickReturnNestedScrollConnection)
                                                    .clipToBounds()
                                                    .testTag("videos_hub_tablet_grid")
                                            ) {
                                                                                                                                            if (isHistoryFeedActive) {
                                                    groupedHistorySections.forEachIndexed { groupIdx, (dateLabel, groupItems) ->
                                                        item(
                                                            key = "grid_history_date_${groupIdx}_$dateLabel",
                                                            contentType = "history_date_header",
                                                            span = { GridItemSpan(maxLineSpan) }
                                                        ) {
                                                            HistoryDateSectionHeader(dateLabel = dateLabel)
                                                        }
                                                        itemsIndexed(
                                                            items = groupItems,
                                                            key = { _, item -> "grid_video_${item.videoId}" },
                                                            contentType = { _, _ -> "history_row_card" }
                                                        ) { _, item ->
                                                            HistoryVideoRowCard(
                                                                item = item,
                                                                onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                                                onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                                                onPlayNext = if (activeWatchItem != null) {
                                                                    { enqueuePlayNext(item) }
                                                                } else {
                                                                    null
                                                                },
                                                                onSaveToPlaylist = {
                                                                    saveToPlaylistTarget = item to false
                                                                },
                                                                onCopyLink = {
                                                                    copyYouTubeLink(context, item.videoId)
                                                                    onShowStatusNotice("Copied YouTube link to clipboard")
                                                                },
                                                                onShareVideo = {
                                                                    shareYouTubeVideo(context, item)
                                                                },
                                                                onChannelClick = {
                                                                    openChannelPage(
                                                                        ChannelTarget(
                                                                            channelId = item.channelId,
                                                                            channelName = item.channelName,
                                                                            avatarUrl = item.channelAvatarUrl,
                                                                            fallbackVideoId = item.videoId
                                                                        )
                                                                    )
                                                                },
                                                                onNotInterested = { handleNotInterested(item) },
                                                                onDontRecommendChannel = { handleDontRecommendChannel(item) },
                                                                watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                                                hdThumbnailsEnabled = hdThumbnailsEnabled
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    itemsIndexed(
                                                        items = feedItems,
                                                        key = { _, item -> "grid_video_${item.videoId}" },
                                                        contentType = { _, _ -> "video_card" }
                                                    ) { _, item ->
                                                        VidMateVideoCard(
                                                            item = item,
                                                            onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                                            onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                                            onPlayNext = if (selectedCategory == VideoFeedCategory.MUSIC || activeWatchItem != null) {
                                                                { enqueuePlayNext(item) }
                                                            } else {
                                                                null
                                                            },
                                                            onSaveToPlaylist = {
                                                                saveToPlaylistTarget = item to (selectedCategory == VideoFeedCategory.MUSIC)
                                                            },
                                                            onOpenInBrowserTab = {
                                                                handleOpenInBrowser("https://m.youtube.com/watch?v=${item.videoId}")
                                                            },
                                                            onCopyLink = {
                                                                copyYouTubeLink(context, item.videoId)
                                                                onShowStatusNotice("Copied YouTube link to clipboard")
                                                            },
                                                            onShareVideo = {
                                                                shareYouTubeVideo(context, item)
                                                            },
                                                            onChannelClick = {
                                                                openChannelPage(
                                                                    ChannelTarget(
                                                                        channelId = item.channelId,
                                                                        channelName = item.channelName,
                                                                        avatarUrl = item.channelAvatarUrl,
                                                                        fallbackVideoId = item.videoId
                                                                    )
                                                                )
                                                            },
                                                            isGridCard = true,
                                                            onNotInterested = { handleNotInterested(item) },
                                                            onDontRecommendChannel = { handleDontRecommendChannel(item) },
                                                            avatarSizeDp = if (selectedCategory == VideoFeedCategory.MUSIC) 36 else 38,
                                                            watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                                            hdThumbnailsEnabled = hdThumbnailsEnabled
                                                        )
                                                    }
                                                }

                                                if (isLoadingMore) {
                                                    item(
                                                        key = "grid_loading_more_footer",
                                                        contentType = "loading_footer",
                                                        span = { GridItemSpan(maxLineSpan) }
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(64.dp)
                                                        ) {
                                                            CircularProgressIndicator(
                                                                color = IceCyan,
                                                                strokeWidth = 2.5.dp,
                                                                modifier = Modifier.size(28.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            val feedListState = rememberLazyListState()
                                            SideEffect {
                                                activeFeedScrollCheck.isAtVeryTop = {
                                                    feedListState.firstVisibleItemIndex == 0 &&
                                                        feedListState.firstVisibleItemScrollOffset == 0
                                                }
                                                activeFeedScrollCheck.isScrolledPastHeader = {
                                                    feedListState.firstVisibleItemIndex > 0 ||
                                                        feedListState.firstVisibleItemScrollOffset >= headerHeightPx.roundToInt()
                                                }
                                                scrollFeedToTopRef.scrollToTop = {
                                                    resetHeaderToVisible()
                                                    coroutineScope.launch {
                                                        feedListState.animateScrollToItem(0)
                                                    }
                                                }
                                            }
                                            LaunchedEffect(feedListState) {
                                                snapshotFlow {
                                                    feedListState.firstVisibleItemIndex > 0 ||
                                                        feedListState.firstVisibleItemScrollOffset > 0
                                                }
                                                    .distinctUntilChanged()
                                                    .collect { scrolled ->
                                                        isFeedScrolledDown = scrolled
                                                    }
                                            }
                                            LaunchedEffect(feedListState) {
                                                snapshotFlow {
                                                    val layoutInfo = feedListState.layoutInfo
                                                    val totalItems = layoutInfo.totalItemsCount
                                                    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                                                    val nearEnd = totalItems > 0 && lastVisibleIndex >= totalItems - 4
                                                    nearEnd to totalItems
                                                }
                                                    .distinctUntilChanged()
                                                    .collect { (nearEnd, _) ->
                                                        if (nearEnd &&
                                                            !currentIsLoadingInitial &&
                                                            !currentIsLoadingMore &&
                                                            !currentIsPullRefreshing &&
                                                            !currentContinuationToken.isNullOrBlank()
                                                        ) {
                                                            currentLoadMorePage()
                                                        }
                                                    }
                                            }
                                                                                       LazyColumn(
                                                state = feedListState,
                                                contentPadding = PaddingValues(
                                                    start = 6.dp,
                                                    end = 6.dp,
                                                    top = headerHeightDp + 4.dp,
                                                    bottom = if (activeWatchItem != null && !isWatchSheetExpanded) 96.dp else 24.dp
                                                ),
                                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .nestedScroll(quickReturnNestedScrollConnection)
                                                    .clipToBounds()
                                                    .testTag("videos_hub_phone_list")
                                            ) {
                                                                                                                                                if (isHistoryFeedActive) {
                                                    groupedHistorySections.forEachIndexed { groupIdx, (dateLabel, groupItems) ->
                                                        item(
                                                            key = "phone_history_date_${groupIdx}_$dateLabel",
                                                            contentType = "history_date_header"
                                                        ) {
                                                            HistoryDateSectionHeader(dateLabel = dateLabel)
                                                        }
                                                        itemsIndexed(
                                                            items = groupItems,
                                                            key = { _, item -> "phone_video_${item.videoId}" },
                                                            contentType = { _, _ -> "history_row_card" }
                                                        ) { _, item ->
                                                            HistoryVideoRowCard(
                                                                item = item,
                                                                onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                                                onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                                                onPlayNext = if (activeWatchItem != null) {
                                                                    { enqueuePlayNext(item) }
                                                                } else {
                                                                    null
                                                                },
                                                                onSaveToPlaylist = {
                                                                    saveToPlaylistTarget = item to false
                                                                },
                                                                onCopyLink = {
                                                                    copyYouTubeLink(context, item.videoId)
                                                                    onShowStatusNotice("Copied YouTube link to clipboard")
                                                                },
                                                                onShareVideo = {
                                                                    shareYouTubeVideo(context, item)
                                                                },
                                                                onChannelClick = {
                                                                    openChannelPage(
                                                                        ChannelTarget(
                                                                            channelId = item.channelId,
                                                                            channelName = item.channelName,
                                                                            avatarUrl = item.channelAvatarUrl,
                                                                            fallbackVideoId = item.videoId
                                                                        )
                                                                    )
                                                                },
                                                                onNotInterested = { handleNotInterested(item) },
                                                                onDontRecommendChannel = { handleDontRecommendChannel(item) },
                                                                watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                                                hdThumbnailsEnabled = hdThumbnailsEnabled
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    itemsIndexed(
                                                        items = feedItems,
                                                        key = { _, item -> "phone_video_${item.videoId}" },
                                                        contentType = { _, _ -> "video_card" }
                                                    ) { _, item ->
                                                        VidMateVideoCard(
                                                            item = item,
                                                            onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                                            onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                                            onPlayNext = if (selectedCategory == VideoFeedCategory.MUSIC || activeWatchItem != null) {
                                                                { enqueuePlayNext(item) }
                                                            } else {
                                                                null
                                                            },
                                                            onSaveToPlaylist = {
                                                                saveToPlaylistTarget = item to (selectedCategory == VideoFeedCategory.MUSIC)
                                                            },
                                                            onOpenInBrowserTab = {
                                                                handleOpenInBrowser("https://m.youtube.com/watch?v=${item.videoId}")
                                                            },
                                                            onCopyLink = {
                                                                copyYouTubeLink(context, item.videoId)
                                                                onShowStatusNotice("Copied YouTube link to clipboard")
                                                            },
                                                            onShareVideo = {
                                                                shareYouTubeVideo(context, item)
                                                            },
                                                            onChannelClick = {
                                                                openChannelPage(
                                                                    ChannelTarget(
                                                                        channelId = item.channelId,
                                                                        channelName = item.channelName,
                                                                        avatarUrl = item.channelAvatarUrl,
                                                                        fallbackVideoId = item.videoId
                                                                    )
                                                                )
                                                            },
                                                            onNotInterested = { handleNotInterested(item) },
                                                            onDontRecommendChannel = { handleDontRecommendChannel(item) },
                                                            avatarSizeDp = if (selectedCategory == VideoFeedCategory.MUSIC) 36 else 38,
                                                            watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                                            hdThumbnailsEnabled = hdThumbnailsEnabled
                                                        )
                                                    }
                                                }

                                                if (isLoadingMore) {
                                                    item(
                                                        key = "phone_loading_more_footer",
                                                        contentType = "loading_footer"
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 16.dp)
                                                        ) {
                                                            CircularProgressIndicator(
                                                                color = IceCyan,
                                                                strokeWidth = 2.5.dp,
                                                                modifier = Modifier.size(26.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1 & 2. Collapsible Quick-Return Top Header Container (Logo bar, Search, Action icons, Filter chips & contextual headers)
                val headerBackdropInteraction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            val measured = size.height.toFloat()
                            if (measured > 0f && measured != headerHeightPx) {
                                headerHeightPx = measured
                                headerOffsetPx = headerOffsetPx.coerceIn(-measured, 0f)
                            }
                        }
                        .graphicsLayer {
                            translationY = headerOffsetPx
                        }
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable(
                            interactionSource = headerBackdropInteraction,
                            indication = null,
                            onClick = {}
                        )
                        .testTag("vidtube_collapsible_top_header")
                ) {
                    // 1. Top Search & Navigation Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { size ->
                                val measuredTop = size.height.toFloat()
                                if (measuredTop > 0f && measuredTop != searchTopBarHeightPx) {
                                    searchTopBarHeightPx = measuredTop
                                }
                            }
                    ) {
                        VideosHubTopBar(
                            searchInput = searchInput,
                            onSearchInputChanged = {
                                searchInput = it
                                resetHeaderToVisible()
                            },
                            onSearchFocusChanged = { focused ->
                                isSearchFocused = focused
                                if (focused) {
                                    resetHeaderToVisible()
                                }
                            },
                            onSubmitSearch = {
                                val trimmed = searchInput.trim()
                                isSearchFocused = false
                                focusManager.clearFocus()
                                resetHeaderToVisible()
                                searchInput = trimmed
                                activeSearchQuery = trimmed
                                if (trimmed.isNotEmpty()) {
                                    SearchHistoryStore.addQuery(trimmed, context)
                                }
                            },
                            onClearSearch = {
                                searchInput = ""
                                resetHeaderToVisible()
                                if (activeSearchQuery.isNotEmpty()) {
                                    activeSearchQuery = ""
                                }
                            },
                            onBackToBrowser = onBackToBrowser,
                            isStandaloneVideosApp = isStandaloneVideosApp,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onToggleTheme,
                            isUpdateAvailable = updateUiState.isUpdateAvailable,
                            onOpenUpdatePopup = {
                                isSearchFocused = false
                                focusManager.clearFocus()
                                UpdateChecker.openUpdatePopup()
                            },
                            authState = authState,
                            onOpenAccountCard = {
                                isSearchFocused = false
                                focusManager.clearFocus()
                                YouTubeAuthManager.openAccountCard()
                            }
                        )
                    }

                    // 2. Horizontal Category Chips Row (Preserves strict 5 personal tabs)
                    VideosCategoryChipsRow(
                        selectedCategory = selectedCategory,
                        isSignedIn = authState.isSignedIn,
                        hasCustomSearch = activeSearchQuery.isNotEmpty(),
                        onSelectCategory = { category ->
                            focusManager.clearFocus()
                            resetHeaderToVisible()
                            if (activeSearchQuery.isNotEmpty()) {
                                searchInput = ""
                                activeSearchQuery = ""
                            }
                            if (category != VideoFeedCategory.SUBSCRIPTIONS) {
                                selectedSubscribedChannel = null
                            }
                            if (category != VideoFeedCategory.MUSIC) {
                                selectedMusicMood = null
                            }
                            if (category == VideoFeedCategory.WATCH_LATER) {
                                selectedLocalPlaylistId = null
                                watchLaterSubTab = if (authState.isSignedIn) {
                                    WatchLaterSubTab.WATCH_LATER
                                } else {
                                    WatchLaterSubTab.MY_PLAYLISTS
                                }
                            } else {
                                selectedLocalPlaylistId = null
                            }
                            selectedCategory = category
                        }
                    )

             
                    // 2b. YouTube-Style Horizontal Subscribed Channels Avatar Bar inside Subscriptions tab
                    val isTabletScreen = LocalConfiguration.current.smallestScreenWidthDp >= 600
                    if (authState.isSignedIn &&
                        selectedCategory == VideoFeedCategory.SUBSCRIPTIONS &&
                        activeSearchQuery.isEmpty()
                    ) {
                        VidTubeSubscribedChannelsStrip(
                            channels = subscribedChannels,
                            selectedChannel = selectedSubscribedChannel,
                            isTablet = isTabletScreen,
                            onSelectChannel = { channel ->
                                resetHeaderToVisible()
                                selectedSubscribedChannel = channel
                            },
                            onOpenAllChannelsOverlay = {
                                isAllChannelsOverlayOpen = true
                            }
                        )

                        // Active channel filter banner with one-tap "All Subscriptions" clear chip
                        selectedSubscribedChannel?.let { activeChannel ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag("subscriptions_selected_channel_banner")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                openChannelPage(
                                                    ChannelTarget(
                                                        channelId = activeChannel.channelId,
                                                        channelName = activeChannel.title,
                                                        avatarUrl = activeChannel.avatarUrl
                                                    )
                                                )
                                            }
                                            .testTag("subscriptions_banner_open_channel_${activeChannel.channelId}")
                                    ) {
                                        ChannelAvatarBadge(
                                            avatarUrl = activeChannel.avatarUrl,
                                            channelName = activeChannel.title,
                                            sizeDp = 28
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activeChannel.title,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Tap to open channel page",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                resetHeaderToVisible()
                                                selectedSubscribedChannel = null
                                            }
                                            .testTag("subscriptions_clear_channel_filter_chip")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear channel filter",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "All Subscriptions",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // 2b-bis. History section header with "Clear all" button
                    if (authState.isSignedIn &&
                        selectedCategory == VideoFeedCategory.HISTORY &&
                        activeSearchQuery.isEmpty()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("history_section_header_row")
                        ) {
                            Text(
                                text = "Watch History",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = !isClearingHistory && feedItems.isNotEmpty()) {
                                        showClearHistoryConfirm = true
                                    }
                                    .testTag("history_clear_all_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    if (isClearingHistory) {
                                        CircularProgressIndicator(
                                            strokeWidth = 1.8.dp,
                                            color = VidTubeBrandRed,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Clear all watch history",
                                            tint = if (feedItems.isNotEmpty()) VidTubeBrandRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isClearingHistory) "Clearing..." else "Clear all",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (feedItems.isNotEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }


                    // 2c. Clean 2-pill segmented header at the top of the Watch Later tab (`Watch Later` | `My Playlists`)
                    if (selectedCategory == VideoFeedCategory.WATCH_LATER && activeSearchQuery.isEmpty()) {
                        WatchLaterSegmentedHeader(
                            selectedTab = watchLaterSubTab,
                            playlistsCount = localPlaylists.size,
                            onSelectTab = { nextTab ->
                                resetHeaderToVisible()
                                watchLaterSubTab = nextTab
                                if (nextTab == WatchLaterSubTab.WATCH_LATER) {
                                    selectedLocalPlaylistId = null
                                }
                            }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        thickness = 0.5.dp
                    )
                }

                // 2d. In-Tree Recent Searches Panel directly beneath the Search Bar (NEVER DropdownMenu or Popup)
                val showSearchHistoryPanel = isSearchFocused &&
                    filteredSearchHistory.isNotEmpty() &&
                    !isPlayerFullscreen &&
                    !isWatchSheetExpanded &&
                    !isPlayerMostlyExpanded &&
                    activeChannelTarget == null &&
                    !authState.isAccountCardVisible &&
                    !updateUiState.isPopupVisible &&
                    activeVideoCardOptions == null &&
                    saveToPlaylistTarget == null
                val searchHistoryTopOffsetDp = with(LocalDensity.current) {
                    (searchTopBarHeightPx + headerOffsetPx).coerceAtLeast(0f).toDp()
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = showSearchHistoryPanel,
                    enter = fadeIn(tween(140, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(110, easing = FastOutSlowInEasing)),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = searchHistoryTopOffsetDp)
                ) {
                    VidTubeSearchHistoryPanel(
                        historyItems = filteredSearchHistory,
                        searchInput = searchInput,
                        onSelectQuery = { selectedQuery ->
                            val trimmed = selectedQuery.trim()
                            isSearchFocused = false
                            focusManager.clearFocus()
                            resetHeaderToVisible()
                            searchInput = trimmed
                            activeSearchQuery = trimmed
                            if (trimmed.isNotEmpty()) {
                                SearchHistoryStore.addQuery(trimmed, context)
                            }
                        },
                        onFillQuery = { fillQuery ->
                            searchInput = fillQuery
                            resetHeaderToVisible()
                        },
                        onRemoveQuery = { removeQuery ->
                            SearchHistoryStore.removeQuery(removeQuery, context)
                        },
                        onClearAll = {
                            SearchHistoryStore.clearAll(context)
                        },
                        onDismiss = {
                            isSearchFocused = false
                            focusManager.clearFocus()
                        }
                    )
                }
            }
        }

        // 3b. Native YouTube-Style Channel Page (layered cleanly beneath Watch/Mini-Player overlay
        //     so minimizing a playing video reveals the channel page seamlessly without interrupting audio/video!)
        AnimatedVisibility(
            visible = !isPipFullBleed && activeChannelTarget != null,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 },
            exit = fadeOut(tween(140)) +
                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 6 },
            modifier = Modifier.fillMaxSize()
        ) {
            activeChannelTarget?.let { channelTarget ->
                VidTubeChannelPageScreen(
                    target = channelTarget,
                    authState = authState,
                    isMiniPlayerVisible = activeWatchItem != null && !isWatchSheetExpanded,
                    watchedProgressMap = watchedProgressMap,
                    onBack = { activeChannelTarget = null },
                    onPlayVideo = { channelVideo ->
                        startNativeVideoPlayback(channelVideo, audioOnly = false)
                    },
                    onPlayAudioBackground = { channelVideo ->
                        startNativeVideoPlayback(channelVideo, audioOnly = true)
                    },
                    onPlayNext = if (activeWatchItem != null) {
                        { channelVideo -> enqueuePlayNext(channelVideo) }
                    } else {
                        null
                    },
                    onSaveToPlaylist = { channelVideo ->
                        saveToPlaylistTarget = channelVideo to false
                    },
                    onOpenInBrowserTab = { url -> handleOpenInBrowser(url) },
                    onCopyLink = { vid ->
                        copyYouTubeLink(context, vid)
                        onShowStatusNotice("Copied YouTube link to clipboard")
                    },
                    onShareVideo = { channelVideo -> shareYouTubeVideo(context, channelVideo) },
                    onStartSignIn = { YouTubeAuthManager.startOptionalSignInFlow() },
                    onShowStatusNotice = onShowStatusNotice,
                    onSubscriptionChanged = {
                        if (authState.isSignedIn) {
                            coroutineScope.launch {
                                YouTubeFeedRepository.fetchSubscribedChannels(forceRefresh = true)
                                    .onSuccess { channels ->
                                        subscribedChannels = withContext(Dispatchers.Default) {
                                            channels.distinctBy { it.channelId }
                                        }
                                    }
                            }
                        }
                    },
                    isBlockedByUpperOverlay = isPlayerFullscreen ||
                        authState.isSignInWebViewVisible ||
                        activeVideoCardOptions != null ||
                        updateUiState.isPopupVisible ||
                        saveToPlaylistTarget != null ||
                        authState.isAccountCardVisible ||
                        isAllChannelsOverlayOpen ||
                        isCommentsPanelOpen ||
                        isWatchSheetExpanded ||
                        isPlayerMostlyExpanded,
                    onPlayPlaylist = { plTitle, plVideos, startIdx, shuffle ->
                        playChannelPlaylist(
                            playlistTitle = plTitle,
                            items = plVideos,
                            startIndex = startIdx,
                            shuffle = shuffle
                        )
                    }
                )
            }
        }

        // 4. Zero-Detach Permanent Watch View & Morphing Mini-Player Sheet
        //    (Single BackgroundAwareWebView / AndroidView stays mounted across Fullscreen, Expanded Watch, Minimized Mini-Player, and PiP!)
        activeWatchItem?.let { currentVideo ->
            NativeVideoWatchOverlay(
                item = currentVideo,
                isExpanded = isWatchSheetExpanded,
                isInPipMode = isPipFullBleed,
                playerExpandFraction = playerExpandFraction,
                miniDismissFraction = miniDismissFraction,
                coolEcoMode = coolEcoMode,
                isExtractionFailedDrm = isExtractionFailedDrm,
                extractionFailureReason = extractionFailureReason,
                relatedVideos = relatedVideos,
                watchedProgressMap = watchedProgressMap,
                playNextQueue = playNextQueue,
                repeatMode = repeatMode,
                isShuffleEnabled = isShuffleEnabled,
                onToggleShuffle = { toggleShuffleMode() },
                onCycleRepeatMode = { cycleRepeatMode() },
                onEnqueuePlayNext = { nextItem -> enqueuePlayNext(nextItem) },
                onPlayQueuedNextNow = { queuedItem ->
                    removeFromPlayNext(queuedItem.videoId)
                    startNativeVideoPlayback(
                        queuedItem,
                        audioOnly = false,
                        preserveMusicSession = true,
                        preserveActivePlaylistPool = true
                    )
                },
                onRemoveFromPlayNext = { vid -> removeFromPlayNext(vid) },
                onClearPlayNextQueue = { clearPlayNextQueue() },
                isSavedInLocalPlaylist = remember(localPlaylists, currentVideo.videoId) {
                    localPlaylists.any { pl -> pl.items.any { it.videoId == currentVideo.videoId } }
                },
                onSaveToPlaylist = { targetVideo ->
                    saveToPlaylistTarget = targetVideo to isMusicSession
                },
                isLoadingRelated = isLoadingRelated,
                authState = authState,
                commentsState = commentsUiState,
                isCommentsPanelOpen = isCommentsPanelOpen,
                autoFocusCommentComposer = autoFocusCommentComposer,
                onConsumeAutoFocusCommentComposer = {
                    autoFocusCommentComposer = false
                },
                onOpenCommentsPanel = {
                    isCommentsPanelOpen = true
                    if (commentsUiState.comments.isEmpty() && !commentsUiState.isLoadingInitial && !commentsUiState.commentsDisabled) {
                        loadInitialCommentsForVideo(currentVideo.videoId, commentsUiState.sortOrder)
                    }
                },
                onOpenCommentsPanelWithComposer = {
                    autoFocusCommentComposer = true
                    isCommentsPanelOpen = true
                    if (commentsUiState.comments.isEmpty() && !commentsUiState.isLoadingInitial && !commentsUiState.commentsDisabled) {
                        loadInitialCommentsForVideo(currentVideo.videoId, commentsUiState.sortOrder)
                    }
                },
                onCloseCommentsPanel = {
                    isCommentsPanelOpen = false
                    autoFocusCommentComposer = false
                },
                onSelectCommentSort = { nextSort ->
                    val explicitToken = when (nextSort) {
                        CommentSortOrder.TOP -> commentsUiState.topCommentsToken
                        CommentSortOrder.NEWEST -> commentsUiState.newestCommentsToken
                    }
                    loadInitialCommentsForVideo(
                        videoId = currentVideo.videoId,
                        sortOrder = nextSort,
                        explicitSortToken = explicitToken
                    )
                },
                onLoadMoreComments = {
                    loadMoreCommentsForActiveVideo()
                },
                onToggleCommentReplies = { comment ->
                    toggleRepliesForComment(comment)
                },
                onLoadMoreCommentReplies = { comment, nextToken ->
                    loadMoreRepliesForComment(comment, nextToken)
                },
                onRetryLoadComments = {
                    loadInitialCommentsForVideo(currentVideo.videoId, commentsUiState.sortOrder)
                },
                onToggleVideoLike = {
                    handleToggleVideoLike(currentVideo.videoId)
                },
                onStartSignIn = {
                    YouTubeAuthManager.startOptionalSignInFlow()
                },
                onSubmitNewComment = { commentText ->
                    handleSubmitNewComment(currentVideo.videoId, commentText)
                },
                onSelectCommentReplyTarget = { targetComment ->
                    commentsUiState = commentsUiState.copy(
                        replyTargetComment = targetComment,
                        postErrorMessage = null,
                        postSuccessMessage = null
                    )
                },
                onSubmitCommentReply = { parentComment, replyText ->
                    handleSubmitCommentReply(parentComment, replyText)
                },
                onToggleCommentLike = { targetComment, parentCommentId ->
                    handleToggleCommentLike(targetComment, parentCommentId)
                },
                onClearCommentPostNotice = {
                    if (commentsUiState.postErrorMessage != null || commentsUiState.postSuccessMessage != null) {
                        commentsUiState = commentsUiState.copy(
                            postErrorMessage = null,
                            postSuccessMessage = null
                        )
                    }
                },
                onMinimizeToMiniPlayer = {
                    animateWatchSheetTo(false)
                },
                onExpandFromMiniPlayer = {
                    animateWatchSheetTo(true)
                },
                onClosePlayer = {
                    dismissActivePlayerAnimated()
                },
                onSelectRelatedVideo = { nextItem ->
                    val inActivePlaylist = activePlaylistUpNextPool?.any { it.videoId == nextItem.videoId } == true
                    startNativeVideoPlayback(
                        nextItem,
                        audioOnly = false,
                        preserveMusicSession = true,
                        preserveActivePlaylistPool = inActivePlaylist
                    )
                },
                onPlayRelatedAudioOnly = { nextItem ->
                    val inActivePlaylist = activePlaylistUpNextPool?.any { it.videoId == nextItem.videoId } == true
                    startNativeVideoPlayback(
                        nextItem,
                        audioOnly = true,
                        preserveMusicSession = true,
                        preserveActivePlaylistPool = inActivePlaylist
                    )
                },
                onOpenInBrowserTab = { vid ->
                    dismissActivePlayerAnimated {
                        handleOpenInBrowser("https://m.youtube.com/watch?v=$vid")
                    }
                },
                onCopyLink = { vid ->
                    copyYouTubeLink(context, vid)
                    onShowStatusNotice("Copied YouTube link to clipboard")
                },
                onShareVideo = { videoItem ->
                    shareYouTubeVideo(context, videoItem)
                },
                              pendingAutoplayNextItem = pendingAutoplayNextItem,
                autoplayCountdownSeconds = autoplayCountdownSeconds,
                onCancelAutoplayCountdown = { pendingAutoplayNextItem = null },
                onPlayAutoplayNextNow = {
                    pendingAutoplayNextItem = null
                    advancePlaybackQueue(isManualNext = true)
                },
                onOpenChannel = { target ->
                    openChannelPage(target)
                }
            )
        }

        // 4a. In-Tree Dark Frosted "Save to Playlist" Overlay (floats cleanly over Feed & Watch Screen)
        AnimatedVisibility(
            visible = !isPipFullBleed && saveToPlaylistTarget != null,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140)) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(140)
                ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(50f)
        ) {
            saveToPlaylistTarget?.let { (targetVideo, targetIsMusic) ->
                SaveToPlaylistOverlay(
                    targetVideo = targetVideo,
                    playlists = localPlaylists,
                    onTogglePlaylist = { playlist ->
                        val added = LocalPlaylistStore.toggleVideoInPlaylist(
                            playlistId = playlist.id,
                            video = targetVideo,
                            isMusic = targetIsMusic
                        )
                        onShowStatusNotice(
                            if (added) "Saved to \"${playlist.name}\""
                            else "Removed from \"${playlist.name}\""
                        )
                    },
                    onCreatePlaylistAndAdd = { name ->
                        val created = LocalPlaylistStore.createPlaylistWithVideo(
                            name = name,
                            video = targetVideo,
                            isMusic = targetIsMusic
                        )
                        if (created != null) {
                            onShowStatusNotice("Saved to \"${created.name}\"")
                        }
                    },
                    onDismiss = { saveToPlaylistTarget = null }
                )
            }
        }

        // 4a-bis. In-Tree Dark Frosted Video Card Options Overlay (replaces PopupWindow DropdownMenu)
        AnimatedVisibility(
            visible = !isPipFullBleed && activeVideoCardOptions != null,
            enter = fadeIn(tween(160, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.86f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(130)) +
                scaleOut(
                    targetScale = 0.96f,
                    animationSpec = tween(130)
                ),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(55f)
        ) {
            activeVideoCardOptions?.let { optionsRequest ->
                VideoCardOptionsOverlay(
                    request = optionsRequest,
                    onDismiss = { activeVideoCardOptions = null }
                )
            }
        }
        // 4a-ter. In-Tree Clear All Watch History Confirmation Overlay
        AnimatedVisibility(
            visible = !isPipFullBleed && showClearHistoryConfirm,
            enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.94f),
            exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.95f),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(58f)
        ) {
            val backdropInteraction = remember { MutableInteractionSource() }
            val cardInteraction = remember { MutableInteractionSource() }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable(
                        interactionSource = backdropInteraction,
                        indication = null,
                        onClick = { if (!isClearingHistory) showClearHistoryConfirm = false }
                    )
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VidTubeFrostedOverlay,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 360.dp)
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Clear all watch history?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This will remove all videos from your YouTube watch history across your signed-in account.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { showClearHistoryConfirm = false },
                                enabled = !isClearingHistory,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    isClearingHistory = true
                                    coroutineScope.launch {
                                        val res = YouTubeFeedRepository.clearAllWatchHistory()
                                        isClearingHistory = false
                                        showClearHistoryConfirm = false
                                        res.onSuccess {
                                            feedItems = emptyList()
                                            continuationToken = null
                                            feedError = "Your watch history is empty."
                                            onShowStatusNotice("Watch history cleared")
                                        }.onFailure { err ->
                                            onShowStatusNotice(err.message ?: "Failed to clear watch history")
                                        }
                                    }
                                },
                                enabled = !isClearingHistory,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VidTubeBrandRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Clear all", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }


        // 4b. In-Tree "All Subscribed Channels" Modal Overlay
        AnimatedVisibility(
            visible = !isPipFullBleed && isAllChannelsOverlayOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140)) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(140)
                ),
            modifier = Modifier.fillMaxSize()
        ) {
            VidTubeAllSubscribedChannelsOverlay(
                channels = subscribedChannels,
                selectedChannel = selectedSubscribedChannel,
                onSelectChannel = { channel ->
                    selectedSubscribedChannel = channel
                    isAllChannelsOverlayOpen = false
                },
                onDismiss = {
                    isAllChannelsOverlayOpen = false
                }
            )
        }

        // 5. In-Tree Optional Guest-First Account Card Overlay (GPU fadeIn + scaleIn spring animation)
        AnimatedVisibility(
            visible = !isPipFullBleed && authState.isAccountCardVisible,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140)) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(140)
                ),
            modifier = Modifier.fillMaxSize()
        ) {
            VidTubeOptionalAccountCardOverlay(
                authState = authState,
                onDismiss = { YouTubeAuthManager.closeAccountCard() },
                onStartSignIn = { YouTubeAuthManager.startOptionalSignInFlow() },
                onSelectPersonalCategory = { category ->
                    YouTubeAuthManager.closeAccountCard()
                    activeChannelTarget = null
                    if (isWatchSheetExpanded || playerExpandFraction.value > 0.5f) {
                        animateWatchSheetTo(false)
                    }
                    if (activeSearchQuery.isNotEmpty()) {
                        searchInput = ""
                        activeSearchQuery = ""
                    }
                    if (category != VideoFeedCategory.SUBSCRIPTIONS) {
                        selectedSubscribedChannel = null
                    }
                    selectedLocalPlaylistId = null
                    if (category == VideoFeedCategory.WATCH_LATER) {
                        watchLaterSubTab = WatchLaterSubTab.WATCH_LATER
                    }
                    selectedCategory = category
                    loadFeed(category = category, query = "", forceRefresh = true)
                },
                onSignOut = {
                    YouTubeAuthManager.signOut {
                        val fallbackCat = VideoFeedCategory.ALL
                        YouTubeChannelRepository.clearCache()
                        activeChannelTarget = null
                        subscribedChannels = emptyList()
                        selectedSubscribedChannel = null
                        isAllChannelsOverlayOpen = false
                        selectedCategory = fallbackCat
                        loadFeed(category = fallbackCat, query = activeSearchQuery, forceRefresh = true)
                        onShowStatusNotice("Signed out — Browsing in Guest Mode")
                    }
                },
                                onShowStatusNotice = onShowStatusNotice,
                onAddAnotherAccount = {
                    YouTubeAuthManager.startAddAnotherAccountFlow()
                },
                onSwitchAccount = { accountId ->
                    YouTubeAuthManager.switchToAccount(accountId) { profile ->
                        activeChannelTarget = null
                        subscribedChannels = emptyList()
                        selectedSubscribedChannel = null
                        isAllChannelsOverlayOpen = false
                        if (activeSearchQuery.isNotEmpty()) {
                            searchInput = ""
                            activeSearchQuery = ""
                        }
                        selectedCategory = VideoFeedCategory.HOME
                        loadFeed(category = VideoFeedCategory.HOME, query = "", forceRefresh = true)
                        activeWatchItem?.let { currentVid ->
                            loadInitialCommentsForVideo(currentVid.videoId, commentsUiState.sortOrder)
                        }
                        onShowStatusNotice("Switched to ${profile.displayName}")
                    }
                },
                onRemoveSavedAccount = { accountId ->
                    YouTubeAuthManager.removeSavedAccount(accountId) {
                        val fallbackCat = VideoFeedCategory.ALL
                        activeChannelTarget = null
                        subscribedChannels = emptyList()
                        selectedSubscribedChannel = null
                        isAllChannelsOverlayOpen = false
                        selectedCategory = fallbackCat
                        loadFeed(category = fallbackCat, query = activeSearchQuery, forceRefresh = true)
                        onShowStatusNotice("Removed account — Browsing in Guest Mode")
                    }
                }
            )
        }

        // 6. Isolated Temporary In-Tree Google Sign-In WebView Overlay (separate from BackgroundAwareWebView)
        AnimatedVisibility(
            visible = !isPipFullBleed && authState.isSignInWebViewVisible,
            enter = fadeIn(tween(180)) + slideInVertically(tween(200, easing = FastOutSlowInEasing)) { it / 6 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { it / 6 },
            modifier = Modifier.fillMaxSize()
        ) {
            VidTubeOptionalGoogleSignInOverlay(
                onCancelStayGuest = {
                    YouTubeAuthManager.cancelOptionalSignInFlow()
                },
                onSignInCompleted = {
                                        YouTubeAuthManager.onSignInSuccessDetected {
                        activeChannelTarget = null
                        subscribedChannels = emptyList()
                        selectedSubscribedChannel = null
                        isAllChannelsOverlayOpen = false
                        selectedCategory = VideoFeedCategory.HOME
                        loadFeed(category = VideoFeedCategory.HOME, query = "", forceRefresh = true)
                        activeWatchItem?.let { currentVid ->
                            loadInitialCommentsForVideo(currentVid.videoId, commentsUiState.sortOrder)
                        }
                        onShowStatusNotice("Signed in — Personalized YouTube feed active")
                    }
                }
            )
        }

        // 6b. Compact Floating Update Ready / Failed Banner (only when popup is hidden and not in fullscreen/PiP)
        val bannerPopupState = updateUiState.popupState
        val showUpdateStatusBanner = !isPipFullBleed &&
            !isPlayerFullscreen &&
            !updateUiState.isPopupVisible &&
            !updateUiState.isStatusBannerDismissed &&
            (bannerPopupState is UpdatePopupState.ReadyToInstall || bannerPopupState is UpdatePopupState.DownloadError)

        AnimatedVisibility(
            visible = showUpdateStatusBanner,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 14.dp, end = 14.dp)
        ) {
            val colorScheme = MaterialTheme.colorScheme
            when (bannerPopupState) {
                is UpdatePopupState.ReadyToInstall -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, ShieldEmerald.copy(alpha = 0.55f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .testTag("vidtube_update_ready_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ShieldEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Update Ready (v${bannerPopupState.info.versionName})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap Install to launch the Android installer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    UpdateChecker.installDownloadedApkOrPromptPermission(
                                        context,
                                        bannerPopupState.info,
                                        bannerPopupState.apkFile
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VidTubeBrandRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("vidtube_update_banner_install_button")
                            ) {
                                Text(
                                    text = "Install",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            IconButton(
                                onClick = { UpdateChecker.dismissStatusBanner() },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("vidtube_update_banner_dismiss_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss update banner",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                is UpdatePopupState.DownloadError -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.6f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .testTag("vidtube_update_failed_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Update Download Failed",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap Retry to resume downloading v${bannerPopupState.info.versionName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = {
                                    UpdateChecker.downloadAndInstallUpdate(context, bannerPopupState.info)
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VidTubeBrandRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("vidtube_update_banner_retry_button")
                            ) {
                                Text(
                                    text = "Retry",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            IconButton(
                                onClick = { UpdateChecker.dismissStatusBanner() },
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("vidtube_update_failed_banner_dismiss_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss download error banner",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                else -> Unit
            }
        }

        // 7. In-Tree Self-Update Modal Overlay Popup (GPU fadeIn + scaleIn spring animation)
        AnimatedVisibility(
            visible = !isPipFullBleed && updateUiState.isPopupVisible,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            exit = fadeOut(tween(140)) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(140)
                ),
            modifier = Modifier.fillMaxSize()
        ) {
            VidTubeUpdatePopupOverlay(
                updateUiState = updateUiState,
                onDismiss = { UpdateChecker.closeUpdatePopup() },
                onRetryCheck = { UpdateChecker.checkForUpdates() },
                onStartUpdate = { info ->
                    UpdateChecker.downloadAndInstallUpdate(context, info)
                },
                onCancelDownload = {
                    UpdateChecker.cancelDownload(context)
                },
                onOpenUnknownSourcesSettings = {
                    UpdateChecker.openUnknownSourcesSettings(context)
                },
                onInstallDownloadedApk = { info, apkFile ->
                    UpdateChecker.installDownloadedApkOrPromptPermission(context, info, apkFile)
                }
            )
        }
    }
    }
}

@Composable
private fun VideosHubTopBar(
    searchInput: String,
    onSearchInputChanged: (String) -> Unit,
    onSearchFocusChanged: (Boolean) -> Unit = {},
    onSubmitSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onBackToBrowser: () -> Unit,
    isStandaloneVideosApp: Boolean = false,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    isUpdateAvailable: Boolean = false,
    onOpenUpdatePopup: () -> Unit = {},
    authState: YouTubeAuthState = YouTubeAuthState(),
    onOpenAccountCard: () -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme
    val configuration = LocalConfiguration.current
    val isWideScreenTopBar = isStandaloneVideosApp && configuration.screenWidthDp >= 700
    val searchPlaceholderText = if (isStandaloneVideosApp) "Search VidTube..." else "Search videos..."
    var searchFieldValue by remember {
        mutableStateOf(TextFieldValue(text = searchInput, selection = TextRange(searchInput.length)))
    }
    if (searchFieldValue.text != searchInput) {
        searchFieldValue = TextFieldValue(text = searchInput, selection = TextRange(searchInput.length))
    }

    @Composable
    fun SearchFieldPill(modifier: Modifier = Modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .widthIn(max = 520.dp)
                .height(44.dp)
                .clip(CircleShape)
                .background(colorScheme.surfaceContainerHigh)
                .border(1.dp, colorScheme.outlineVariant, CircleShape)
                .padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = searchPlaceholderText,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.weight(1f)
            ) {
                if (searchInput.isEmpty()) {
                    Text(
                        text = searchPlaceholderText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchFieldValue,
                    onValueChange = { updated ->
                        searchFieldValue = updated
                        if (updated.text != searchInput) {
                            onSearchInputChanged(updated.text)
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 15.sp,
                        color = colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            onSearchFocusChanged(focusState.isFocused)
                        }
                        .testTag("videos_search_input")
                )
            }
            if (searchInput.isNotEmpty()) {
                IconButton(
                    onClick = onClearSearch,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("videos_search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }

    @Composable
     fun StandaloneBrandLogoAndTitle(modifier: Modifier = Modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier
        ) {
            // Reversed VidTube emblem: transparent-interior crimson-red super-rounded rectangle outline + centered rounded play triangle
            VidTubeLogoMark(
                modifier = Modifier
                    .size(width = 34.dp, height = 24.dp)
                    .testTag("vidtube_header_logo_mark")
            )
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = "VidTube",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        lineHeight = 20.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("vidtube_header_title")
                )
                Text(
                    text = "PLAY • STREAM • AD-FREE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("vidtube_header_sublabel")
                )
            }
        }
    }

    @Composable
    fun StandaloneTopBarActionButtons() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
       ) {
            // Compact Theme Toggle (Dark / Light) Pill Button
            Surface(
                shape = CircleShape,
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleTheme)
                    .testTag("videos_standalone_theme_toggle_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isDarkTheme) "Dark" else "Light",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }
            }

            // Unobtrusive Guest-First Optional Account Icon Button beside Dark Mode and Update buttons (34.dp)
            VidTubeTopBarAccountButton(
                authState = authState,
                onClick = onOpenAccountCard
            )

            // Update Action Button directly beside Dark Mode & Account toggle with Crimson notification dot (34.dp)
            Box(contentAlignment = Alignment.TopEnd) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isUpdateAvailable) Color(0xFFFF0000) else colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenUpdatePopup)
                        .testTag("videos_top_update_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = if (isUpdateAvailable) {
                                "Update available — Check for updates"
                            } else {
                                "Check for app updates"
                            },
                            tint = if (isUpdateAvailable) Color(0xFFFF0000) else colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (isUpdateAvailable) {
                    Box(
                        modifier = Modifier
                            .offset(x = 1.dp, y = (-1).dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF0000))
                            .border(1.5.dp, colorScheme.surface, CircleShape)
                            .testTag("videos_top_update_badge_dot")
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        if (isWideScreenTopBar) {
            // Balanced Tablet Single-Row Header: Brand on Left, Constrained Search Pill (max 520.dp) in Center, Actions on Right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vidtube_home_header")
            ) {
                StandaloneBrandLogoAndTitle()
                Spacer(modifier = Modifier.width(16.dp))
                SearchFieldPill(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(min = 260.dp, max = 520.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                StandaloneTopBarActionButtons()
            }
        } else {
            if (isStandaloneVideosApp) {
                // Standalone VidTube Home Feed Header Row: Branded Crimson Play Badge + "VidTube" Title + "PLAY • STREAM • AD-FREE" Sub-label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("vidtube_home_header")
                ) {
                                        StandaloneBrandLogoAndTitle(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    StandaloneTopBarActionButtons()
 }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isStandaloneVideosApp) {
                    // Back to Browser Pill Button (Browser flavor only)
                    Surface(
                        shape = CircleShape,
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onBackToBrowser)
                            .testTag("videos_back_to_browser_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Browser",
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Rounded Search Pill constrained to max 520.dp
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.weight(1f)
                ) {
                    SearchFieldPill(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun VideosCategoryChipsRow(
    selectedCategory: VideoFeedCategory,
    isSignedIn: Boolean,
    hasCustomSearch: Boolean,
    onSelectCategory: (VideoFeedCategory) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val visibleCategories = remember(isSignedIn) {
        val base = VideoFeedCategory.visibleCategories(isSignedIn = isSignedIn)
        if (isSignedIn || base.contains(VideoFeedCategory.WATCH_LATER)) {
            base
        } else {
            val musicIdx = base.indexOf(VideoFeedCategory.MUSIC)
            if (musicIdx >= 0) {
                base.toMutableList().apply { add(musicIdx + 1, VideoFeedCategory.WATCH_LATER) }
            } else {
                base + VideoFeedCategory.WATCH_LATER
            }
        }
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clipToBounds()
            .background(colorScheme.surface)
            .testTag("videos_category_chips_row")
    ) {
        itemsIndexed(
            items = visibleCategories,
            key = { _, it -> "category_chip_${it.name}" },
            contentType = { _, _ -> "category_chip" }
        ) { _, category ->
            val isSelected = !hasCustomSearch && category == selectedCategory
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.primary else colorScheme.surfaceVariant,
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                label = "category_chip_bg_${category.name}"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                label = "category_chip_fg_${category.name}"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) colorScheme.primary else colorScheme.outlineVariant,
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                label = "category_chip_border_${category.name}"
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                border = BorderStroke(
                    width = 1.dp,
                    color = borderColor
                ),
                tonalElevation = 0.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectCategory(category) }
                    .testTag("videos_chip_${category.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    if (category == VideoFeedCategory.MUSIC) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Music",
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = contentColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun VidTubeMusicMoodChipsStrip(
    chips: List<MusicMoodChip>,
    selectedMood: MusicMoodChip?,
    onSelectMood: (MusicMoodChip) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds()
                .testTag("music_mood_chips_row")
        ) {
            items(
                items = chips,
                key = { "music_mood_${it.label}_${it.params}" },
                contentType = { "music_mood_chip" }
            ) { chip ->
                val isSelected = if (selectedMood == null) {
                    chip.params.isBlank()
                } else {
                    selectedMood.params == chip.params
                }
                val bgColor = if (isSelected) {
                    colorScheme.primary.copy(alpha = 0.16f)
                } else {
                    colorScheme.surfaceContainerHigh
                }
                val borderColor = if (isSelected) {
                    colorScheme.primary
                } else {
                    colorScheme.outlineVariant
                }
                val textColor = if (isSelected) {
                    colorScheme.primary
                } else {
                    colorScheme.onSurfaceVariant
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelectMood(chip) }
                        .testTag("music_mood_chip_${chip.label.lowercase()}")
                ) {
                    Text(
                        text = chip.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.5.sp
                        ),
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = colorScheme.outlineVariant.copy(alpha = 0.45f)
        )
    }
}

/**
 * VidMate-style video card matching modern native video feeds in both Dark Mode and Light Mode:
 * - Rounded (16.dp on feed, 12.dp in tablet Up Next) 16:9 thumbnail with unobstructed artwork
 * - Bottom-left semi-transparent badge showing view count (e.g., "14K views")
 * - Bottom-right dark pill badge showing video duration (e.g., "16:38")
 * - Below thumbnail: circular channel avatar, 2-line Unicode title, muted subtitle
 *   ("Channel Name • 6d ago"), Audio/Background Play icon, and More (⋮) menu.
 */
@Composable
fun VidMateVideoCard(
    item: VideoFeedItem,
    onPlayVideo: () -> Unit,
    onPlayAudioBackground: () -> Unit,
    onOpenInBrowserTab: () -> Unit,
    onCopyLink: () -> Unit,
    onShareVideo: () -> Unit,
    modifier: Modifier = Modifier,
    thumbnailCornerRadius: Dp = 16.dp,
    isGridCard: Boolean = false,
    avatarSizeDp: Int = 38,
    onPlayNext: (() -> Unit)? = null,
    onSaveToPlaylist: (() -> Unit)? = null,
    onChannelClick: (() -> Unit)? = null,
    onNotInterested: (() -> Unit)? = null,
    onDontRecommendChannel: (() -> Unit)? = null,
    watchedProgress: Float = 0f,
    hdThumbnailsEnabled: Boolean = false
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val openVideoCardOptions = LocalOpenVideoCardOptions.current
    var hdFallbackToStandard by remember(item.videoId, hdThumbnailsEnabled) {
        mutableStateOf(false)
    }
    val useHdThumbnail = hdThumbnailsEnabled && !hdFallbackToStandard
    val resolvedThumbnailUrl = remember(item.videoId, item.thumbnailUrl, useHdThumbnail, hdFallbackToStandard) {
        if (hdFallbackToStandard && item.videoId.isNotBlank()) {
            "https://i.ytimg.com/vi/${item.videoId.trim()}/hqdefault.jpg"
        } else {
            resolveThumbnailUrl(
                videoId = item.videoId,
                rawUrl = item.thumbnailUrl,
                hdEnabled = useHdThumbnail
            )
        }
    }
    val thumbnailRequest = remember(resolvedThumbnailUrl, useHdThumbnail) {
        ImageRequest.Builder(context)
            .data(resolvedThumbnailUrl)
            .apply {
                if (useHdThumbnail) {
                    crossfade(true)
                } else {
                    size(480, 270)
                    precision(Precision.INEXACT)
                    crossfade(false)
                }
            }
            .build()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(thumbnailCornerRadius))
            .clickable(onClick = onPlayVideo)
            .testTag("video_feed_card_${item.videoId}")
    ) {
        // 16:9 Rounded Thumbnail with flat surface + 1.dp hairline border, Views & Duration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(thumbnailCornerRadius))
                .background(colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(thumbnailCornerRadius)
                )
        ) {
            AsyncImage(
                model = thumbnailRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                onError = {
                    if (hdThumbnailsEnabled && !hdFallbackToStandard) {
                        hdFallbackToStandard = true
                    }
                },
                onSuccess = { success ->
                    if (hdThumbnailsEnabled && !hdFallbackToStandard) {
                        val drawable = success.result.drawable
                        if (drawable.intrinsicWidth in 1..120 && drawable.intrinsicHeight in 1..90) {
                            hdFallbackToStandard = true
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Subtle bottom gradient vignette so badges are always legible on bright thumbnails
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )

            val thumbnailBadgeShadow = Shadow(
                color = Color.Black.copy(alpha = 0.75f),
                offset = Offset(0f, 1f),
                blurRadius = 3f
            )

                  // Bottom-left lighter translucent badge showing view count (e.g., "14K views")
            val displayViewCount = item.viewCountText.trim().takeUnless {
                it.equals("Trending", ignoreCase = true)
            }.orEmpty()
            if (displayViewCount.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 9.dp)
                                             .background(Color(0x75000000), RoundedCornerShape(6.dp))
   .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = displayViewCount,
                  style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            shadow = thumbnailBadgeShadow
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Bottom-right lighter translucent pill badge showing actual video/song duration or LIVE status
            val isLiveCard = item.isLive || item.duration.equals("LIVE", ignoreCase = true)
            val cleanDurationLabel = item.duration.trim().takeIf {
                it.isNotBlank() &&
                    !it.equals("VIDEO", ignoreCase = true) &&
                    !it.equals("LIVE", ignoreCase = true) &&
                    !it.equals("SHORTS", ignoreCase = true) &&
                    !it.equals("SHORT", ignoreCase = true)
            }.orEmpty()
            val badgeLabel = when {
                isLiveCard -> "LIVE"
                cleanDurationLabel.isNotBlank() -> cleanDurationLabel
                else -> ""
            }
            if (badgeLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isLiveCard) VidTubeBrandRed else Color.Black.copy(alpha = 0.46f),
                    border = if (isLiveCard) {
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                    } else {
                        null
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 9.dp)
                        .testTag(
                            if (isLiveCard) {
                                "video_live_badge_${item.videoId}"
                            } else {
                                "video_duration_badge_${item.videoId}"
                            }
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        if (isLiveCard) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (isLiveCard) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                fontFeatureSettings = "tnum",
                                shadow = thumbnailBadgeShadow
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Thin 3.dp crimson watched progress bar flush along the bottom edge of non-Live thumbnails
            if (!isLiveCard && watchedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color(0x66000000))
                        .testTag("video_watched_progress_${item.videoId}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(watchedProgress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(VidTubeBrandRed)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Below Thumbnail: Channel Avatar, 2-Line Title, Muted Subtitle, Audio Play Icon & More Menu
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isGridCard) Modifier.height(64.dp) else Modifier)
                .padding(horizontal = 2.dp)
        ) {
            // Circular Channel Avatar (clickable to open Channel Page without starting video)
            ChannelAvatarBadge(
                avatarUrl = item.channelAvatarUrl,
                channelName = item.channelName,
                sizeDp = avatarSizeDp,
                onClick = onChannelClick,
                testTag = "video_card_channel_avatar_${item.videoId}"
            )

            Spacer(modifier = Modifier.width(11.dp))

            // 2-Line Title + Muted Subtitle ("Channel Name • 6d ago")
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    ),
                    color = colorScheme.onSurface,
                    minLines = if (isGridCard) 2 else 1,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                val subtitleText = buildString {
                    append(item.channelName)
                    if (item.publishedTimeText.isNotBlank()) {
                        append("  •  ")
                        append(item.publishedTimeText)
                    }
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 16.sp
                    ),
                    color = colorScheme.onSurfaceVariant,
                    minLines = 1,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Audio / Background Play Icon Button
            IconButton(
                onClick = onPlayAudioBackground,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("video_audio_play_${item.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = "Play audio in background",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            // More (⋮) Menu Button -> opens in-tree dark frosted options overlay (no PopupWindow DropdownMenu)
            IconButton(
                onClick = {
                    openVideoCardOptions?.invoke(
                        VideoCardOptionsRequest(
                            item = item,
                            onPlayVideo = onPlayVideo,
                            onPlayAudioBackground = onPlayAudioBackground,
                            onPlayNext = onPlayNext,
                            onSaveToPlaylist = onSaveToPlaylist,
                                  onChannelClick = onChannelClick,
                            onNotInterested = onNotInterested,
                            onDontRecommendChannel = onDontRecommendChannel,
                      onCopyLink = onCopyLink,
                            onShareVideo = onShareVideo
                        )
                    )
                },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("video_more_menu_${item.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More video options",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
private fun groupHistoryItemsByDate(
    items: List<VideoFeedItem>
): List<Pair<String, List<VideoFeedItem>>> {
    if (items.isEmpty()) return emptyList()
    val groups = mutableListOf<Pair<String, MutableList<VideoFeedItem>>>()
    var lastLabel = ""
    for (item in items) {
        val label = item.historyDateLabel.trim().ifBlank {
            lastLabel.ifBlank { "Recent" }
        }
        if (groups.isEmpty() || groups.last().first != label) {
            groups.add(label to mutableListOf(item))
        } else {
            groups.last().second.add(item)
        }
        lastLabel = label
    }
    return groups
}

@Composable
private fun HistoryDateSectionHeader(
    dateLabel: String,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp)
            .testTag("history_date_header_$dateLabel")
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            ),
            color = colorScheme.primary,
            maxLines = 1
        )
        HorizontalDivider(
            color = colorScheme.outlineVariant.copy(alpha = 0.55f),
            thickness = 1.dp,
            modifier = Modifier.weight(1f)
        )
    }
}


@Composable
private fun HistoryVideoRowCard(
    item: VideoFeedItem,
    onPlayVideo: () -> Unit,
    onPlayAudioBackground: () -> Unit,
    onCopyLink: () -> Unit,
    onShareVideo: () -> Unit,
    modifier: Modifier = Modifier,
    onPlayNext: (() -> Unit)? = null,
    onSaveToPlaylist: (() -> Unit)? = null,
    onChannelClick: (() -> Unit)? = null,
    onNotInterested: (() -> Unit)? = null,
    onDontRecommendChannel: (() -> Unit)? = null,
    watchedProgress: Float = 0f,
    hdThumbnailsEnabled: Boolean = false
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val openVideoCardOptions = LocalOpenVideoCardOptions.current
    val resolvedThumbnailUrl = remember(item.videoId, item.thumbnailUrl, hdThumbnailsEnabled) {
        resolveThumbnailUrl(
            videoId = item.videoId,
            rawUrl = item.thumbnailUrl,
            hdEnabled = hdThumbnailsEnabled
        )
    }
    val thumbnailRequest = remember(resolvedThumbnailUrl) {
        ImageRequest.Builder(context)
            .data(resolvedThumbnailUrl)
            .size(320, 180)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }
    val isLiveCard = item.isLive || item.duration.equals("LIVE", ignoreCase = true)
    val cleanDuration = item.duration.trim().takeIf {
        it.isNotBlank() &&
            !it.equals("VIDEO", ignoreCase = true) &&
            !it.equals("LIVE", ignoreCase = true) &&
            !it.equals("SHORTS", ignoreCase = true)
    }.orEmpty()
    val badgeLabel = if (isLiveCard) "LIVE" else cleanDuration

    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPlayVideo)
            .padding(vertical = 2.dp)
            .testTag("history_video_row_${item.videoId}")
    ) {
        // Left: Compact 16:9 Thumbnail
        Box(
            modifier = Modifier
                .size(width = 148.dp, height = 84.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            AsyncImage(
                model = thumbnailRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (badgeLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (isLiveCard) VidTubeBrandRed else Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 5.dp, bottom = if (!isLiveCard && watchedProgress > 0f) 6.dp else 5.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                    )
                }
            }
            if (!isLiveCard && watchedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter)
                        .background(Color(0x66000000))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(watchedProgress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(VidTubeBrandRed)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(11.dp))

        // Right: Video Title, Channel & Views
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 1.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.8.sp,
                    lineHeight = 18.sp
                ),
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.channelName,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val metaLine = listOf(item.viewCountText, item.publishedTimeText)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            if (metaLine.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = metaLine,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Compact More (⋮) Menu Button
        IconButton(
            onClick = {
                openVideoCardOptions?.invoke(
                    VideoCardOptionsRequest(
                        item = item,
                        onPlayVideo = onPlayVideo,
                        onPlayAudioBackground = onPlayAudioBackground,
                        onPlayNext = onPlayNext,
                        onSaveToPlaylist = onSaveToPlaylist,
                        onChannelClick = onChannelClick,
                        onNotInterested = onNotInterested,
                        onDontRecommendChannel = onDontRecommendChannel,
                        onCopyLink = onCopyLink,
                        onShareVideo = onShareVideo
                    )
                )
            },
            modifier = Modifier
                .size(32.dp)
                .testTag("history_more_menu_${item.videoId}")
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More video options",
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}


private data class VideoCardOptionsRequest(
    val item: VideoFeedItem,
    val onPlayVideo: () -> Unit,
    val onPlayAudioBackground: () -> Unit,
    val onPlayNext: (() -> Unit)?,
    val onSaveToPlaylist: (() -> Unit)?,
    val onChannelClick: (() -> Unit)?,
    val onNotInterested: (() -> Unit)? = null,
    val onDontRecommendChannel: (() -> Unit)? = null,
    val onCopyLink: () -> Unit,
    val onShareVideo: () -> Unit
)

private val LocalOpenVideoCardOptions =
    staticCompositionLocalOf<((VideoCardOptionsRequest) -> Unit)?> { null }

@Composable
private fun VideoCardOptionsOverlay(
    request: VideoCardOptionsRequest,
    onDismiss: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("video_card_options_overlay_${request.item.videoId}")
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = VidTubeFrostedOverlay,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = request.item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (request.item.channelName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = request.item.channelName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("video_card_options_close_${request.item.videoId}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close options",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                VideoCardOptionActionRow(
                    icon = Icons.Rounded.PlayArrow,
                    iconTint = colorScheme.primary,
                    label = "Play Video (Ad-Free)",
                    onClick = {
                        onDismiss()
                        request.onPlayVideo()
                    }
                )
                VideoCardOptionActionRow(
                    icon = Icons.Rounded.Headphones,
                    iconTint = colorScheme.secondary,
                    label = "Play Audio in Background",
                    onClick = {
                        onDismiss()
                        request.onPlayAudioBackground()
                    }
                )
                request.onPlayNext?.let { playNext ->
                    VideoCardOptionActionRow(
                        icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        iconTint = VidTubeBrandRed,
                        label = "Play Next",
                        testTag = "video_play_next_menu_item_${request.item.videoId}",
                        onClick = {
                            onDismiss()
                            playNext()
                        }
                    )
                }
                request.onSaveToPlaylist?.let { saveToPlaylist ->
                    VideoCardOptionActionRow(
                        icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        iconTint = colorScheme.primary,
                        label = "Save to Playlist",
                        testTag = "video_save_to_playlist_menu_item_${request.item.videoId}",
                        onClick = {
                            onDismiss()
                            saveToPlaylist()
                        }
                    )
                }
                              request.onChannelClick?.let { openChannel ->
                    VideoCardOptionActionRow(
                        icon = Icons.Rounded.Person,
                        iconTint = Color.White.copy(alpha = 0.85f),
                        label = "Go to Channel",
                        testTag = "video_go_to_channel_menu_item_${request.item.videoId}",
                        onClick = {
                            onDismiss()
                            openChannel()
                        }
                    )
                }
                request.onNotInterested?.let { notInterested ->
                    VideoCardOptionActionRow(
                        icon = Icons.Rounded.NotInterested,
                        iconTint = Color.White.copy(alpha = 0.85f),
                        label = "Not interested",
                        testTag = "video_not_interested_menu_item_${request.item.videoId}",
                        onClick = {
                            onDismiss()
                            notInterested()
                        }
                    )
                }
                request.onDontRecommendChannel?.let { dontRecommend ->
                    VideoCardOptionActionRow(
                        icon = Icons.Rounded.Block,
                        iconTint = Color.White.copy(alpha = 0.85f),
                        label = "Don't recommend channel",
                        testTag = "video_dont_recommend_channel_menu_item_${request.item.videoId}",
                        onClick = {
                            onDismiss()
                            dontRecommend()
                        }
                    )
                }
  VideoCardOptionActionRow(
                    icon = Icons.Rounded.ContentCopy,
                    iconTint = Color.White.copy(alpha = 0.85f),
                    label = "Copy YouTube Link",
                    onClick = {
                        onDismiss()
                        request.onCopyLink()
                    }
                )
                VideoCardOptionActionRow(
                    icon = Icons.Rounded.Share,
                    iconTint = Color.White.copy(alpha = 0.85f),
                    label = "Share Video",
                    onClick = {
                        onDismiss()
                        request.onShareVideo()
                    }
                )
            }
        }
    }
}

@Composable
private fun VideoCardOptionActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChannelAvatarBadge(
    avatarUrl: String,
    channelName: String,
    sizeDp: Int,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val initial = channelName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Y"
    var isAvatarLoaded by remember(avatarUrl) { mutableStateOf(false) }

    val visualAvatar: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(colorScheme.surfaceVariant)
                .border(1.dp, colorScheme.outlineVariant, CircleShape)
        ) {
            if (avatarUrl.isBlank() || !isAvatarLoaded) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = colorScheme.primary
                )
            }
            if (avatarUrl.isNotBlank()) {
                val avatarRequest = remember(avatarUrl) {
                    ImageRequest.Builder(context)
                        .data(avatarUrl)
                        .size(96, 96)
                        .precision(Precision.INEXACT)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = avatarRequest,
                    contentDescription = if (onClick != null) "Open $channelName channel" else channelName,
                    contentScale = ContentScale.Crop,
                    onSuccess = { isAvatarLoaded = true },
                    onError = { isAvatarLoaded = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }

    if (onClick != null) {
        val touchSize = (sizeDp + 6).coerceAtLeast(44).dp
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(touchSize)
                .clip(CircleShape)
                .clickable(
                    onClickLabel = "Open $channelName channel",
                    onClick = onClick
                )
                .then(if (!testTag.isNullOrBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            visualAvatar()
        }
    } else {
        Box(
            modifier = Modifier.then(if (!testTag.isNullOrBlank()) Modifier.testTag(testTag) else Modifier)
        ) {
            visualAvatar()
        }
    }
}

/**
 * Full Native Watch Sheet & Interactive Spring-Morphing Mini-Player Overlay.
 *
 * CRITICAL ZERO-DETACH INVARIANT:
 * - Keeps the single [BravoNativeYouTubePlayer] (`BackgroundAwareWebView` / `AndroidView`) permanently
 *   mounted inside the same Layer 2 `Box` across Fullscreen, Expanded Watch (`playerExpandFraction == 1f`),
 *   Interactive Vertical Drag (`0f..1f`), and Docked Floating Mini-Player (`playerExpandFraction == 0f`).
 * - Never destroys, recreates, or moves the `AndroidView` between two Composable branches, and never pauses playback.
 */
@Composable
private fun NativeVideoWatchOverlay(
    item: VideoFeedItem,
    isExpanded: Boolean,
    isInPipMode: Boolean,
    playerExpandFraction: Animatable<Float, *>,
    miniDismissFraction: Animatable<Float, *>,
    coolEcoMode: Boolean,
    isExtractionFailedDrm: Boolean,
    extractionFailureReason: String,
    relatedVideos: List<VideoFeedItem>,
    watchedProgressMap: Map<String, Float>,
    playNextQueue: List<VideoFeedItem>,
    repeatMode: RepeatMode,
    isShuffleEnabled: Boolean,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onEnqueuePlayNext: (VideoFeedItem) -> Unit,
    onPlayQueuedNextNow: (VideoFeedItem) -> Unit,
    onRemoveFromPlayNext: (videoId: String) -> Unit,
    onClearPlayNextQueue: () -> Unit,
    isSavedInLocalPlaylist: Boolean,
    onSaveToPlaylist: (VideoFeedItem) -> Unit,
    isLoadingRelated: Boolean,
    authState: YouTubeAuthState,
    commentsState: VideoCommentsUiState,
    isCommentsPanelOpen: Boolean,
    autoFocusCommentComposer: Boolean,
    onConsumeAutoFocusCommentComposer: () -> Unit,
    onOpenCommentsPanel: () -> Unit,
    onOpenCommentsPanelWithComposer: () -> Unit,
    onCloseCommentsPanel: () -> Unit,
    onSelectCommentSort: (CommentSortOrder) -> Unit,
    onLoadMoreComments: () -> Unit,
    onToggleCommentReplies: (YouTubeCommentItem) -> Unit,
    onLoadMoreCommentReplies: (YouTubeCommentItem, String) -> Unit,
    onRetryLoadComments: () -> Unit,
    onToggleVideoLike: () -> Unit,
    onStartSignIn: () -> Unit,
    onSubmitNewComment: (String) -> Unit,
    onSelectCommentReplyTarget: (YouTubeCommentItem?) -> Unit,
    onSubmitCommentReply: (YouTubeCommentItem, String) -> Unit,
    onToggleCommentLike: (YouTubeCommentItem, String?) -> Unit,
    onClearCommentPostNotice: () -> Unit,
    onMinimizeToMiniPlayer: () -> Unit,
    onExpandFromMiniPlayer: () -> Unit,
    onClosePlayer: () -> Unit,
    onSelectRelatedVideo: (VideoFeedItem) -> Unit,
    onPlayRelatedAudioOnly: (VideoFeedItem) -> Unit,
    onOpenInBrowserTab: (videoId: String) -> Unit,
    onCopyLink: (videoId: String) -> Unit,
    onShareVideo: (VideoFeedItem) -> Unit,
    pendingAutoplayNextItem: VideoFeedItem? = null,
    autoplayCountdownSeconds: Int = 5,
    onCancelAutoplayCountdown: () -> Unit = {},
    onPlayAutoplayNextNow: () -> Unit = {},
    onOpenChannel: (ChannelTarget) -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= 600
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val playerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
    val pipEnabled by MainActivity.pipEnabledState.collectAsStateWithLifecycle()
    val hdThumbnailsEnabled by MainActivity.hdThumbnailsEnabledState.collectAsStateWithLifecycle()
    val isPipSupported = remember(context) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }
    val lastReportedPipSourceRect = remember { AndroidRect() }
    var showGuestLikePrompt by remember(item.videoId, authState.isSignedIn) { mutableStateOf(false) }
    var dislikeCountText by remember(item.videoId) {
        mutableStateOf(ReturnYouTubeDislikeRepository.getCachedFormattedDislikes(item.videoId))
    }
    var isDescriptionExpanded by remember(item.videoId) { mutableStateOf(false) }
    var videoDescription by remember(item.videoId) {
        mutableStateOf(YouTubeVideoDescriptionRepository.getCachedDescription(item.videoId))
    }
    var isLoadingDescription by remember(item.videoId) {
        mutableStateOf(YouTubeVideoDescriptionRepository.getCachedDescription(item.videoId) == null)
    }
    var channelSubscriberCountText by remember(item.videoId, item.channelId) {
        mutableStateOf(
            YouTubeFeedRepository.getCachedChannelSubscriberCount(
                videoId = item.videoId,
                channelId = item.channelId
            )
        )
    }

    LaunchedEffect(item.videoId) {
        if (item.videoId.isBlank()) return@LaunchedEffect
        val fetchedDislikes = ReturnYouTubeDislikeRepository.fetchFormattedDislikes(item.videoId)
        dislikeCountText = fetchedDislikes
    }

    LaunchedEffect(item.videoId, item.channelId) {
        if (item.videoId.isBlank() && item.channelId.isBlank()) return@LaunchedEffect
        val fetchedSubs = YouTubeFeedRepository.fetchChannelSubscriberCount(
            videoId = item.videoId,
            channelId = item.channelId
        )
        if (fetchedSubs.isNotBlank()) {
            channelSubscriberCountText = fetchedSubs
        }
    }

    LaunchedEffect(item.videoId) {
        if (item.videoId.isBlank()) return@LaunchedEffect
        val cachedDesc = YouTubeVideoDescriptionRepository.getCachedDescription(item.videoId)
        if (cachedDesc != null) {
            videoDescription = cachedDesc
            isLoadingDescription = false
        } else {
            isLoadingDescription = true
            val fetchedDesc = YouTubeVideoDescriptionRepository.fetchDescription(item.videoId)
            videoDescription = fetchedDesc
            isLoadingDescription = false
        }
    }

    BackHandler(enabled = !isInPipMode && playerState.isFullscreen) {
        NativeYouTubePlayerEngine.setFullscreen(false)
    }
        val detailsPullDownFraction = remember { Animatable(0f) }

    LaunchedEffect(item.videoId) {
        if (detailsPullDownFraction.value > 0f) {
            detailsPullDownFraction.snapTo(0f)
        }
    }
val isDetailsPulledDown = detailsPullDownFraction.value > 0.5f

    LaunchedEffect(playerState.isFullscreen, isExpanded, isCommentsPanelOpen, isInPipMode) {
        if (playerState.isFullscreen || !isExpanded || isCommentsPanelOpen || isInPipMode) {
            if (detailsPullDownFraction.value > 0f) {
                detailsPullDownFraction.snapTo(0f)
            }
        }
    }

    BackHandler(enabled = !isInPipMode && !playerState.isFullscreen && isDetailsPulledDown) {
        coroutineScope.launch {
            detailsPullDownFraction.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }
    val expandFraction = playerExpandFraction.value.coerceIn(0f, 1f)
    val dismissProgress = miniDismissFraction.value.coerceIn(0f, 1f)
    val isFullyMinimized = !isInPipMode && !playerState.isFullscreen && expandFraction <= 0.02f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (playerState.isFullscreen || expandFraction > 0.05f) {
                    Modifier.testTag("videos_watch_overlay")
                } else {
                    Modifier
                }
            )
    ) {
        val containerWidth = maxWidth
        val containerHeight = maxHeight
        val isTabletTwoColumnWatch = isTablet &&
            containerWidth >= 840.dp &&
            containerWidth > containerHeight &&
            !playerState.isFullscreen
        val isTabletPortraitWatch = isTablet &&
            !isTabletTwoColumnWatch &&
            !playerState.isFullscreen

        val leftColumnWidth = if (isTabletTwoColumnWatch) {
            containerWidth * 0.65f
        } else {
            containerWidth
        }
        val playerResizeSpringSpec = remember {
            spring<Dp>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        }
        val expandedPlayerWidth = leftColumnWidth
        val targetExpandedPlayerHeight = if (playerState.isPortraitVideo) {
            val clampedPortraitAspect = playerState.videoAspectRatio.coerceIn(0.72f, 0.95f)
            when {
                isTabletTwoColumnWatch -> minOf(leftColumnWidth / clampedPortraitAspect, containerHeight * 0.68f)
                isTabletPortraitWatch -> minOf(containerWidth / clampedPortraitAspect, containerHeight * 0.56f)
                else -> minOf(containerWidth / clampedPortraitAspect, containerHeight * 0.68f)
            }
        } else {
            when {
                isTabletTwoColumnWatch -> minOf(leftColumnWidth * (9f / 16f), containerHeight * 0.68f)
                isTabletPortraitWatch -> minOf(containerWidth * (9f / 16f), containerHeight * 0.42f)
                else -> containerWidth * (9f / 16f)
            }
        }
        val expandedPlayerHeight by animateDpAsState(
            targetValue = targetExpandedPlayerHeight,
            animationSpec = playerResizeSpringSpec,
            label = "watch_adaptive_expanded_player_height"
        )
        val targetPlayerStageWidth = if (isInPipMode || playerState.isFullscreen) {
            containerWidth
        } else {
            expandedPlayerWidth
        }
        val targetPlayerStageHeight = if (isInPipMode || playerState.isFullscreen) {
            containerHeight
        } else {
            targetExpandedPlayerHeight
        }
        val animatedPlayerStageWidth by animateDpAsState(
            targetValue = targetPlayerStageWidth,
            animationSpec = if (isInPipMode) snap() else playerResizeSpringSpec,
            label = "watch_player_stage_width"
        )
        val animatedPlayerStageHeight by animateDpAsState(
            targetValue = targetPlayerStageHeight,
            animationSpec = if (isInPipMode) snap() else playerResizeSpringSpec,
            label = "watch_player_stage_height"
        )
        var isLiveFullscreenSwiping by remember { mutableStateOf(false) }
        var isLiveSwipingToEnterFullscreen by remember { mutableStateOf(false) }
        val liveFullscreenSwipeOffsetPx = remember { Animatable(0f) }
        val maxFullscreenSwipePreviewPx = with(density) { 120.dp.toPx().coerceAtLeast(1f) }
        LaunchedEffect(isInPipMode) {
            if (isInPipMode) {
                isLiveFullscreenSwiping = false
                liveFullscreenSwipeOffsetPx.snapTo(0f)
            }
        }
        val liveSwipePx = if (isInPipMode) 0f else liveFullscreenSwipeOffsetPx.value
        val livePreviewExpandDp = if (isLiveSwipingToEnterFullscreen && liveSwipePx < -0.5f) {
            with(density) { (-liveSwipePx).toDp() }
        } else {
            0.dp
        }
        val liveExitShrinkDp = if (!isLiveSwipingToEnterFullscreen && liveSwipePx > 0.5f && playerState.isFullscreen) {
            with(density) { (liveSwipePx * 0.22f).toDp() }
        } else {
            0.dp
        }
        val activeStageWidth = animatedPlayerStageWidth.coerceIn(1.dp, containerWidth.coerceAtLeast(1.dp))
        val activeStageHeight = (animatedPlayerStageHeight + livePreviewExpandDp - liveExitShrinkDp)
            .coerceIn(1.dp, containerHeight.coerceAtLeast(1.dp))
        val isFullscreenTransitionSettled = playerState.isFullscreen &&
            !isLiveFullscreenSwiping &&
            kotlin.math.abs(liveSwipePx) <= 0.5f &&
            (containerWidth - activeStageWidth) <= 1.dp &&
            (containerHeight - activeStageHeight) <= 1.dp
        val expandedPlayerLeftX = 0.dp
        val expandedPlayerTopY = 0.dp

        // Tablet docked mini-player anchors in the bottom-end (bottom-right) corner with widthIn(max = 400.dp) and 16.dp margin
                     val miniBarBottomMargin = if (isTablet) 16.dp else 14.dp
                val expandedAspect = (expandedPlayerWidth.value / expandedPlayerHeight.value.coerceAtLeast(1f))
            .coerceIn(0.56f, 2.2f)
        val miniBarWidth = if (playerState.isPortraitVideo) {
            val portraitHeight = if (isTablet) 210.dp else 168.dp
            (portraitHeight * expandedAspect).coerceIn(96.dp, if (isTablet) 180.dp else 148.dp)
        } else {
            if (isTablet) 240.dp else 184.dp
        }
        val miniBarHeight = if (playerState.isPortraitVideo) {
            (miniBarWidth / expandedAspect).coerceAtLeast(112.dp)
        } else {
            if (isTablet) 135.dp else 104.dp
        }
        val miniPlayerVideoWidth = miniBarWidth
        val miniPlayerVideoHeight = miniBarHeight
        val miniBarLeftX = (containerWidth - miniBarWidth - 12.dp).coerceAtLeast(12.dp)
        val miniBarTopY = (containerHeight - miniBarHeight - miniBarBottomMargin).coerceAtLeast(0.dp)
        val maxVerticalDragPx = with(density) { miniBarTopY.toPx().coerceAtLeast(1f) }
        val dismissSlidePx = with(density) { 72.dp.toPx() }

        val currentIsFullscreen by rememberUpdatedState(playerState.isFullscreen)
        val currentIsExpanded by rememberUpdatedState(isExpanded)
        val currentMaxVerticalDragPx by rememberUpdatedState(maxVerticalDragPx.coerceAtLeast(1f))
        val currentOnMinimize by rememberUpdatedState(onMinimizeToMiniPlayer)
        val currentOnExpand by rememberUpdatedState(onExpandFromMiniPlayer)

        fun handleVerticalDragDelta(deltaPx: Float) {
            if (currentIsFullscreen) return
            val safeRangePx = currentMaxVerticalDragPx.coerceAtLeast(1f)
            val deltaFraction = -deltaPx / safeRangePx
            if (!deltaFraction.isFinite()) return
            val nextFraction = (playerExpandFraction.value + deltaFraction).coerceIn(0f, 1f)
            coroutineScope.launch {
                playerExpandFraction.snapTo(nextFraction)
            }
            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
        }

        fun handleVerticalDragEnd(velocityPxPerSec: Float) {
            if (currentIsFullscreen) return
            val safeVelocity = if (velocityPxPerSec.isFinite()) velocityPxPerSec else 0f
            val currentFraction = playerExpandFraction.value.coerceIn(0f, 1f)
            val shouldMinimize = if (currentIsExpanded) {
                safeVelocity > 480f || currentFraction < 0.72f
            } else {
                !(safeVelocity < -420f || currentFraction > 0.28f)
            }
            if (shouldMinimize) {
                currentOnMinimize()
            } else {
                currentOnExpand()
            }
        }

        val leftDetailsListState = rememberLazyListState()
        val tabletUpNextListState = rememberLazyListState()
        val singleColumnWatchListState = rememberLazyListState()
                val maxDetailsPullPx = with(density) { 220.dp.toPx().coerceAtLeast(1f) }
        val detailsPullDownNestedScroll = remember(maxDetailsPullPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (currentIsFullscreen || isCommentsPanelOpen) return Offset.Zero
                    val cur = detailsPullDownFraction.value
                    if (cur > 0f && available.y < 0f) {
                        val next = (cur + available.y / maxDetailsPullPx).coerceIn(0f, 1f)
                        coroutineScope.launch { detailsPullDownFraction.snapTo(next) }
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (currentIsFullscreen || isCommentsPanelOpen || playerExpandFraction.value < 0.95f) {
                        return Offset.Zero
                    }
                                       val isAtListTop = singleColumnWatchListState.firstVisibleItemIndex == 0 &&
                        singleColumnWatchListState.firstVisibleItemScrollOffset == 0
                    if (source == NestedScrollSource.UserInput &&
                        isAtListTop &&
                        consumed.y == 0f &&
                        available.y > 0f
                    ) {
                        val next = (detailsPullDownFraction.value + available.y / maxDetailsPullPx).coerceIn(0f, 1f)
                        coroutineScope.launch { detailsPullDownFraction.snapTo(next) }
                        return Offset(0f, available.y)
                    }
 return Offset.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    val cur = detailsPullDownFraction.value
                    if (cur > 0f && cur < 1f) {
                        val target = if (cur > 0.25f || available.y > 450f) 1f else 0f
                        detailsPullDownFraction.animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.86f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                    return Velocity.Zero
                }
            }
        }
        val playerTargetBoundsState = remember(isTabletTwoColumnWatch, containerWidth, containerHeight) {
            mutableStateOf(IntRect.Zero)
        }
        val updatePlayerTargetBounds: (LayoutCoordinates) -> Unit = remember(playerTargetBoundsState) {
            { coordinates ->
                val roundedBounds = coordinates.boundsInParent().roundToIntRect()
                if (roundedBounds.width > 0 &&
                    roundedBounds.height > 0 &&
                    roundedBounds != playerTargetBoundsState.value
                ) {
                    playerTargetBoundsState.value = roundedBounds
                }
            }
        }

        val miniPlayerSwipeModifier = Modifier.pointerInput(Unit) {
            val velocityTracker = VelocityTracker()
            var isDragging = false
            var lastVelocityY = 0f
            try {
                detectVerticalDragGestures(
                    onDragStart = {
                        if (!currentIsFullscreen) {
                            velocityTracker.resetTracking()
                            isDragging = true
                            lastVelocityY = 0f
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        if (!currentIsFullscreen && isDragging) {
                            change.consume()
                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                            handleVerticalDragDelta(dragAmount)
                        }
                    },
                    onDragEnd = {
                        if (isDragging) {
                            isDragging = false
                            lastVelocityY = velocityTracker.calculateVelocity().y
                            handleVerticalDragEnd(lastVelocityY)
                        }
                    },
                    onDragCancel = {
                        if (isDragging) {
                            isDragging = false
                            handleVerticalDragEnd(0f)
                        }
                    }
                )
            } finally {
                if (isDragging) {
                    isDragging = false
                    handleVerticalDragEnd(lastVelocityY)
                }
            }
        }

        @Composable
        fun WatchMetadataAndActionsCard() {
            val isLiked = commentsState.videoLikeStatus == VideoLikeStatus.LIKE
            val likeCountDisplay = commentsState.videoLikeCountText
            val likePillLabel = when {
                likeCountDisplay.isNotBlank() && isLiked -> "Liked • $likeCountDisplay"
                likeCountDisplay.isNotBlank() -> likeCountDisplay
                isLiked -> "Liked"
                else -> "Like"
            }
            val commentsPillLabel = if (commentsState.totalCountText.isNotBlank()) {
                "Comments • ${commentsState.totalCountText}"
            } else {
                "Comments"
            }

                       Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorScheme.surface)
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                if (playerState.ambientModeEnabled && !isInPipMode && !playerState.isFullscreen) {
                    VidTubeAmbientModeGlow(
                        videoId = item.videoId,
                        thumbnailUrl = item.thumbnailUrl,
                        isDarkTheme = colorScheme.background.red < 0.5f,
                        modifier = Modifier.matchParentSize()
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
     Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { isDescriptionExpanded = !isDescriptionExpanded }
                            .padding(end = 4.dp, bottom = 2.dp)
                            .testTag("watch_title_expand_description")
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                lineHeight = 22.sp
                            ),
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val metaLine = buildString {
                            if (item.viewCountText.isNotBlank()) append(item.viewCountText)
                            if (item.publishedTimeText.isNotBlank()) {
                                if (isNotEmpty()) append("  •  ")
                                append(item.publishedTimeText)
                            }
                            val subLabel = if (BuildConfig.IS_STANDALONE_VIDEOS_APP) {
                                "PLAY • STREAM • AD-FREE"
                            } else {
                                "RAW AD-FREE"
                            }
                            if (isNotEmpty()) append("  •  ")
                            append(subLabel)
                        }
                        Text(
                            text = metaLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val collapsedSnippet = remember(videoDescription?.fullText) {
                            videoDescription?.fullText
                                ?.lineSequence()
                                ?.map { it.trim() }
                                ?.firstOrNull { it.isNotEmpty() }
                                .orEmpty()
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("watch_description_more_button")
                        ) {
                            if (!isDescriptionExpanded && collapsedSnippet.isNotBlank()) {
                                Text(
                                    text = collapsedSnippet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (isDescriptionExpanded) "Show less" else "...more",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = if (isDescriptionExpanded) {
                                    Icons.Rounded.KeyboardArrowUp
                                } else {
                                    Icons.Rounded.KeyboardArrowDown
                                },
                                contentDescription = if (isDescriptionExpanded) {
                                    "Collapse video description"
                                } else {
                                    "Expand video description"
                                },
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Compact 32.dp Circular Minimize Button (close button kept strictly on minimized mini-player bar)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant)
                            .border(1.dp, colorScheme.outline, CircleShape)
                            .clickable(onClick = onMinimizeToMiniPlayer)
                            .testTag("watch_minimize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Minimize to mini-player",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Smoothly Expandable Full Video Description Panel (links + timestamps, zero playback interruption)
                AnimatedVisibility(
                    visible = isDescriptionExpanded,
                    enter = fadeIn(animationSpec = tween(190)) +
                        expandVertically(animationSpec = tween(240, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(150)) +
                        shrinkVertically(animationSpec = tween(200, easing = FastOutSlowInEasing))
                ) {
                    WatchVideoDescriptionExpandedPanel(
                        description = videoDescription,
                        isLoading = isLoadingDescription,
                        fallbackViewCount = item.viewCountText,
                        fallbackPublishDate = item.publishedTimeText,
                        onOpenLink = { url -> openUrlInBravoOrExternalBrowser(context, url) },
                        onSeekTimestamp = { seconds ->
                            NativeYouTubePlayerEngine.seekToMs(seconds * 1000L)
                        },
                        onCollapse = { isDescriptionExpanded = false }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Channel Row (tapping channel profile avatar or name smoothly minimizes into Mini-Player & opens Channel Page)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            onClickLabel = "Open ${item.channelName} channel",
                            onClick = {
                                onOpenChannel(
                                    ChannelTarget(
                                        channelId = item.channelId,
                                        channelName = item.channelName,
                                        avatarUrl = item.channelAvatarUrl,
                                        fallbackVideoId = item.videoId
                                    )
                                )
                            }
                        )
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                        .testTag("watch_channel_profile_button")
                ) {
                    ChannelAvatarBadge(
                        avatarUrl = item.channelAvatarUrl,
                        channelName = item.channelName,
                        sizeDp = 36
                    )
                                        Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = item.channelName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (channelSubscriberCountText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = channelSubscriberCountText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp
                                ),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("watch_channel_subscriber_count")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Horizontal Quick Action Pills (Like, Comments, Background Audio, Share, Copy Link, Open in Browser Tab)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("watch_quick_actions_row")
                ) {
                    // 1. Native Video Like Button Pill
                    WatchActionPill(
                        icon = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        label = likePillLabel,
                        active = isLiked,
                        testTag = "watch_like_action_pill",
                        onClick = {
                            if (authState.isSignedIn) {
                                showGuestLikePrompt = false
                                onToggleVideoLike()
                            } else {
                                showGuestLikePrompt = !showGuestLikePrompt
                            }
                        }
                    )

                    // 1b. Return YouTube Dislike Count Pill (hidden automatically when unavailable)
                    AnimatedVisibility(
                        visible = !dislikeCountText.isNullOrBlank(),
                        enter = fadeIn(animationSpec = tween(180)) + expandHorizontally(animationSpec = tween(180)),
                        exit = fadeOut(animationSpec = tween(140)) + shrinkHorizontally(animationSpec = tween(140))
                    ) {
                        val displayDislikes = dislikeCountText.orEmpty()
                        if (displayDislikes.isNotBlank()) {
                            WatchDislikeCountPill(
                                label = displayDislikes,
                                testTag = "watch_dislike_count_pill"
                            )
                        }
                    }

                    // 2. Native Comments Action Pill
                    WatchActionPill(
                        icon = Icons.AutoMirrored.Rounded.Comment,
                        label = commentsPillLabel,
                        active = isCommentsPanelOpen,
                        testTag = "watch_comments_action_pill",
                        onClick = onOpenCommentsPanel
                    )

                    // 3. Background Audio Mode Pill
                    val isAudioMode = playerState.isAudioOnlyMode
                    WatchActionPill(
                        icon = Icons.Rounded.Headphones,
                        label = if (isAudioMode) "Audio Only: ON" else "Background Audio",
                        active = isAudioMode,
                        testTag = "watch_audio_mode_pill",
                        onClick = {
                            val nextOpt = if (isAudioMode) {
                                NativeYouTubePlayerEngine.getLastNonAudioQuality()
                            } else {
                                YouTubeQualityOption.AUDIO_ONLY
                            }
                            NativeYouTubePlayerEngine.selectQuality(
                                context = context,
                                option = nextOpt,
                                coolEcoMode = coolEcoMode
                            )
                            NativeYouTubePlayerEngine.ensurePlayerAwakeAndVisible()
                            NativeYouTubePlayerEngine.triggerBoundedResumeCheck("[200, 600]")
                        }
                    )

                    // 3b. Save to Local Playlist Pill
                    WatchActionPill(
                        icon = if (isSavedInLocalPlaylist) {
                            Icons.AutoMirrored.Rounded.PlaylistAddCheck
                        } else {
                            Icons.AutoMirrored.Rounded.PlaylistAdd
                        },
                        label = if (isSavedInLocalPlaylist) "Saved" else "Save",
                        active = isSavedInLocalPlaylist,
                        testTag = "watch_save_to_playlist_pill",
                        onClick = { onSaveToPlaylist(item) }
                    )

                    // 4. Share Pill
                    WatchActionPill(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        testTag = "watch_share_pill",
                        onClick = { onShareVideo(item) }
                    )

                    // 5. Copy Link Pill
                    WatchActionPill(
                        icon = Icons.Rounded.ContentCopy,
                        label = "Copy Link",
                        testTag = "watch_copy_link_pill",
                        onClick = { onCopyLink(item.videoId) }
                    )

                    // 6. Open in Browser Tab Pill
                    WatchActionPill(
                        icon = Icons.Rounded.OpenInBrowser,
                        label = "Open in Browser Tab",
                        testTag = "watch_open_browser_pill",
                        onClick = { onOpenInBrowserTab(item.videoId) }
                    )
                }

                // Inline non-blocking Guest Sign-In prompt when Guest taps Like
                AnimatedVisibility(
                    visible = showGuestLikePrompt && !authState.isSignedIn
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("watch_like_guest_signin_prompt")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sign in to like videos and sync with your YouTube account.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = colorScheme.primary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        showGuestLikePrompt = false
                                        onStartSignIn()
                                    }
                                    .testTag("watch_like_guest_signin_button")
                            ) {
                                Text(
                                    text = "Sign In",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        // Layer 0 (Watch Backdrop + Watch Content Below / Beside Player):
        // Smoothly fades and translates on the GPU via graphicsLayer as playerExpandFraction moves between 1f and 0f.
        // Stays mounted while fullscreen height animates or live swipe-down is active so the feed never flashes behind the player.
        val fullscreenBackdropContentAlpha by animateFloatAsState(
            targetValue = if (playerState.isFullscreen && liveSwipePx <= 0.5f) 0f else 1f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
            label = "watch_fullscreen_layer0_alpha"
        )
        if (!isInPipMode && (!playerState.isFullscreen || !isFullscreenTransitionSettled) && expandFraction > 0.01f) {
            val contentAlpha = (((expandFraction - 0.14f) / 0.86f).coerceIn(0f, 1f) * fullscreenBackdropContentAlpha)
                .coerceIn(0f, 1f)
            val contentTranslationYPx = (1f - expandFraction) * maxVerticalDragPx

            // Subtle backdrop reveal of the home feed behind the watch sheet during swipe-down
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = expandFraction }
                                        .background(
                        if (playerState.isFullscreen || detailsPullDownFraction.value > 0.05f) {
                            Color.Black
                        } else {
                            colorScheme.background
                        }
                    )
.clickable(
                        enabled = !playerState.isFullscreen && expandFraction > 0.5f,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* consume background taps while expanded */ }
            )

            if (isTabletTwoColumnWatch) {
                // YouTube-Style Two-Column Tablet Landscape Watch Layout (Zero-Detach Single AndroidView)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = contentAlpha
                            translationY = contentTranslationYPx
                        }
                        .testTag("videos_watch_tablet_two_column_row")
                ) {
                    // Left Primary Column (weight 0.65f, ~65% width):
                    // Top 16:9 Video Player Slot strictly pinned & clipped + Dedicated LazyColumn below
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .fillMaxHeight()
                            .clipToBounds()
                    ) {
                        // Top Video Player Slot strictly pinned at the top and clipped with RectangleShape + clipToBounds
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(expandedPlayerHeight)
                                .clip(RectangleShape)
                                .clipToBounds()
                                .onGloballyPositioned(updatePlayerTargetBounds)
                        )

                        if (isCommentsPanelOpen) {
                            VidTubeInTreeCommentsPanel(
                                commentsState = commentsState,
                                authState = authState,
                                autoFocusComposer = autoFocusCommentComposer,
                                onConsumeAutoFocusComposer = onConsumeAutoFocusCommentComposer,
                                onClosePanel = onCloseCommentsPanel,
                                onSelectSortOrder = onSelectCommentSort,
                                onLoadMoreComments = onLoadMoreComments,
                                onToggleReplies = onToggleCommentReplies,
                                onLoadMoreReplies = onLoadMoreCommentReplies,
                                onRetryInitial = onRetryLoadComments,
                                onStartSignIn = onStartSignIn,
                                onSubmitComment = onSubmitNewComment,
                                onSelectReplyTarget = onSelectCommentReplyTarget,
                                onSubmitReply = onSubmitCommentReply,
                                onClearPostNotice = onClearCommentPostNotice,
                                onToggleCommentLike = onToggleCommentLike,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clipToBounds()
                            )
                        } else {
                                                        LazyColumn(
                                state = leftDetailsListState,
                                contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clipToBounds()
                            ) {
                                item(
                                    key = "tablet_watch_metadata_${item.videoId}",
                                    contentType = "watch_metadata"
                                ) {
                                    WatchMetadataAndActionsCard()
                                }
                                item(
                                    key = "tablet_watch_comments_preview_${item.videoId}",
                                    contentType = "comments_preview"
                                ) {
                                    VidTubeCommentsPreviewCard(
                                        commentsState = commentsState,
                                        authState = authState,
                                        onOpenCommentsPanel = onOpenCommentsPanel,
                                        onOpenComposerInPanel = onOpenCommentsPanelWithComposer
                                    )
                                }
                            }
                        }
                    }

                    // Subtle 1.dp vertical hairline divider between Left Primary Column and Right Up Next Column
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(colorScheme.outlineVariant.copy(alpha = 0.7f))
                    )

                    // Right "Up Next" Column (weight 0.35f, ~35% width, independently scrollable LazyColumn)
                                        LazyColumn(
                        state = tabletUpNextListState,
                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(0.35f)
                            .fillMaxHeight()
                            .clipToBounds()
                            .testTag("videos_watch_tablet_up_next_column")
                    ) {
                        item(
                            key = "tablet_up_next_header",
                            contentType = "section_header"
                        ) {
                            WatchUpNextHeaderRow(
                                isShuffleEnabled = isShuffleEnabled,
                                repeatMode = repeatMode,
                                queuedCount = playNextQueue.size,
                                onToggleShuffle = onToggleShuffle,
                                onCycleRepeatMode = onCycleRepeatMode,
                                onClearPlayNextQueue = onClearPlayNextQueue
                            )
                        }

                        if (playNextQueue.isNotEmpty()) {
                            items(
                                items = playNextQueue,
                                key = { "tablet_play_next_${it.videoId}" },
                                contentType = { "play_next_queue_card" }
                            ) { queuedItem ->
                                QueuedPlayNextCardRow(
                                    item = queuedItem,
                                    onPlayNow = { onPlayQueuedNextNow(queuedItem) },
                                    onRemove = { onRemoveFromPlayNext(queuedItem.videoId) }
                                )
                            }
                        }

                        if (isLoadingRelated && relatedVideos.isEmpty()) {
                            items(
                                count = 4,
                                key = { "tablet_up_next_shimmer_$it" },
                                contentType = { "shimmer_card" }
                            ) {
                                VideoCardShimmerItem()
                            }
                        } else {
                            items(
                                items = relatedVideos,
                                key = { "tablet_related_${it.videoId}" },
                                contentType = { "video_card" }
                            ) { nextVideo ->
                                VidMateVideoCard(
                                    item = nextVideo,
                                    onPlayVideo = { onSelectRelatedVideo(nextVideo) },
                                    onPlayAudioBackground = { onPlayRelatedAudioOnly(nextVideo) },
                                    onPlayNext = { onEnqueuePlayNext(nextVideo) },
                                    onSaveToPlaylist = { onSaveToPlaylist(nextVideo) },
                                    onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                    onCopyLink = { onCopyLink(nextVideo.videoId) },
                                    onShareVideo = { onShareVideo(nextVideo) },
                                    onChannelClick = {
                                        onOpenChannel(
                                            ChannelTarget(
                                                channelId = nextVideo.channelId,
                                                channelName = nextVideo.channelName,
                                                avatarUrl = nextVideo.channelAvatarUrl,
                                                fallbackVideoId = nextVideo.videoId
                                            )
                                        )
                                    },
                                    thumbnailCornerRadius = 12.dp,
                                    watchedProgress = watchedProgressMap[nextVideo.videoId] ?: 0f,
                                    hdThumbnailsEnabled = hdThumbnailsEnabled
                                )
                            }
                        }
                    }
                }
            } else {
                // Single-Column Top-Player Watch Layout (Phone & Tablet Portrait)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = contentAlpha
                            translationY = contentTranslationYPx
                        }
                ) {
                    // Top Spacer reserving exact space for Layer 1's permanent player container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(expandedPlayerHeight)
                            .onGloballyPositioned(updatePlayerTargetBounds)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds()
                    ) {
                        // Scrollable Watch Metadata, Comments Preview & "Up Next" List (2-column grid on Tablet Portrait, 1-column on Phone)
                        val relatedPairs = remember(relatedVideos) { relatedVideos.chunked(2) }
                                LazyColumn(
                            state = singleColumnWatchListState,
                            contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                                      modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .nestedScroll(detailsPullDownNestedScroll)
                                .graphicsLayer {
                                    val pull = detailsPullDownFraction.value.coerceIn(0f, 1f)
                                    translationY = pull * (size.height * 0.55f)
                                    alpha = if (isCommentsPanelOpen) 0f else (1f - pull * 1.35f).coerceIn(0f, 1f)
                                }
 ) {
                            item(
                                key = "portrait_watch_header_${item.videoId}",
                                contentType = "watch_header"
                            ) {
                                                                WatchMetadataAndActionsCard()

                                Spacer(modifier = Modifier.height(6.dp))

                                // Sleek Comments Preview Card below video title/channel info (above "Up Next")
                                VidTubeCommentsPreviewCard(
                                    commentsState = commentsState,
                                    authState = authState,
                                    onOpenCommentsPanel = onOpenCommentsPanel,
                                    onOpenComposerInPanel = onOpenCommentsPanelWithComposer
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                WatchUpNextHeaderRow(
                                    isShuffleEnabled = isShuffleEnabled,
                                    repeatMode = repeatMode,
                                    queuedCount = playNextQueue.size,
                                    onToggleShuffle = onToggleShuffle,
                                    onCycleRepeatMode = onCycleRepeatMode,
                                    onClearPlayNextQueue = onClearPlayNextQueue
                                )
                            }

                            if (playNextQueue.isNotEmpty()) {
                                items(
                                    items = playNextQueue,
                                    key = { "portrait_play_next_${it.videoId}" },
                                    contentType = { "play_next_queue_card" }
                                ) { queuedItem ->
                                    QueuedPlayNextCardRow(
                                        item = queuedItem,
                                        onPlayNow = { onPlayQueuedNextNow(queuedItem) },
                                        onRemove = { onRemoveFromPlayNext(queuedItem.videoId) }
                                    )
                                }
                            }

                            if (isLoadingRelated && relatedVideos.isEmpty()) {
                                if (isTabletPortraitWatch) {
                                    items(
                                        count = 2,
                                        key = { "portrait_tablet_shimmer_row_$it" },
                                        contentType = { "shimmer_row" }
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                VideoCardShimmerItem()
                                            }
                                            Box(modifier = Modifier.weight(1f)) {
                                                VideoCardShimmerItem()
                                            }
                                        }
                                    }
                                } else {
                                    items(
                                        count = 3,
                                        key = { "portrait_phone_shimmer_$it" },
                                        contentType = { "shimmer_card" }
                                    ) {
                                        VideoCardShimmerItem()
                                    }
                                }
                            } else if (isTabletPortraitWatch) {
                                itemsIndexed(
                                    items = relatedPairs,
                                    key = { idx, pair -> "tablet_portrait_related_row_${idx}_${pair.first().videoId}" },
                                    contentType = { _, _ -> "video_card_pair" }
                                ) { _, pair ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        pair.forEach { nextVideo ->
                                            Box(modifier = Modifier.weight(1f)) {
                                                VidMateVideoCard(
                                                    item = nextVideo,
                                                    onPlayVideo = { onSelectRelatedVideo(nextVideo) },
                                                    onPlayAudioBackground = { onPlayRelatedAudioOnly(nextVideo) },
                                                    onPlayNext = { onEnqueuePlayNext(nextVideo) },
                                                    onSaveToPlaylist = { onSaveToPlaylist(nextVideo) },
                                                    onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                                    onCopyLink = { onCopyLink(nextVideo.videoId) },
                                                    onShareVideo = { onShareVideo(nextVideo) },
                                                    onChannelClick = {
                                                        onOpenChannel(
                                                            ChannelTarget(
                                                                channelId = nextVideo.channelId,
                                                                channelName = nextVideo.channelName,
                                                                avatarUrl = nextVideo.channelAvatarUrl,
                                                                fallbackVideoId = nextVideo.videoId
                                                            )
                                                        )
                                                    },
                                                    thumbnailCornerRadius = 12.dp,
                                                    isGridCard = true,
                                                    watchedProgress = watchedProgressMap[nextVideo.videoId] ?: 0f,
                                                    hdThumbnailsEnabled = hdThumbnailsEnabled
                                                )
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = relatedVideos,
                                    key = { "related_${it.videoId}" },
                                    contentType = { "video_card" }
                                ) { nextVideo ->
                                    VidMateVideoCard(
                                        item = nextVideo,
                                        onPlayVideo = { onSelectRelatedVideo(nextVideo) },
                                        onPlayAudioBackground = { onPlayRelatedAudioOnly(nextVideo) },
                                        onPlayNext = { onEnqueuePlayNext(nextVideo) },
                                        onSaveToPlaylist = { onSaveToPlaylist(nextVideo) },
                                        onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                        onCopyLink = { onCopyLink(nextVideo.videoId) },
                                        onShareVideo = { onShareVideo(nextVideo) },
                                        onChannelClick = {
                                            onOpenChannel(
                                                ChannelTarget(
                                                    channelId = nextVideo.channelId,
                                                    channelName = nextVideo.channelName,
                                                    avatarUrl = nextVideo.channelAvatarUrl,
                                                    fallbackVideoId = nextVideo.videoId
                                                )
                                            )
                                        },
                                        watchedProgress = watchedProgressMap[nextVideo.videoId] ?: 0f,
                                        hdThumbnailsEnabled = hdThumbnailsEnabled
                                    )
                                }
                            }
                        }

                        // In-Tree Compose Comments Panel anchored directly below the active player
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isCommentsPanelOpen,
                            enter = slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = 0.86f,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                initialOffsetY = { it / 5 }
                            ) + fadeIn(tween(180, easing = FastOutSlowInEasing)),
                            exit = slideOutVertically(
                                animationSpec = tween(150, easing = FastOutSlowInEasing),
                                targetOffsetY = { it / 5 }
                            ) + fadeOut(tween(140)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            VidTubeInTreeCommentsPanel(
                                commentsState = commentsState,
                                authState = authState,
                                autoFocusComposer = autoFocusCommentComposer,
                                onConsumeAutoFocusComposer = onConsumeAutoFocusCommentComposer,
                                onClosePanel = onCloseCommentsPanel,
                                onSelectSortOrder = onSelectCommentSort,
                                onLoadMoreComments = onLoadMoreComments,
                                onToggleReplies = onToggleCommentReplies,
                                onLoadMoreReplies = onLoadMoreCommentReplies,
                                onRetryInitial = onRetryLoadComments,
                                onStartSignIn = onStartSignIn,
                                onSubmitComment = onSubmitNewComment,
                                onSelectReplyTarget = onSelectCommentReplyTarget,
                                onSubmitReply = onSubmitCommentReply,
                                onClearPostNotice = onClearCommentPostNotice,
                                onToggleCommentLike = onToggleCommentLike,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Layer 1 (Permanent Player Container): Direct child of the root BoxWithConstraints — never detaches,
        // NEVER resizes its layout bounds on drag frames (eliminating WebView onSizeChanged/surface churn and stutter),
        // and smoothly transforms on the GPU via graphicsLayer with TransformOrigin(0f, 0f).
        // When minimized (expandFraction <= 0.02f), Layer 1's alpha is 0f and scale is 0.01f (while WebView remains
        // View.VISIBLE with webView.alpha = 0f), guaranteeing ZERO live video pixels bleed behind the mini-player's
        // rounded corners while Chromium continues decoding audio at 100% reliability.
        val miniProgress = (1f - expandFraction).coerceIn(0f, 1f)
        val trackedPlayerBounds = playerTargetBoundsState.value
        val resolvedExpandedWidth = expandedPlayerWidth.coerceAtLeast(1.dp)
        val resolvedExpandedHeight = expandedPlayerHeight.coerceAtLeast(1.dp)
        val expandedPlayerWidthPx = with(density) { resolvedExpandedWidth.toPx().coerceAtLeast(1f) }
        val expandedPlayerHeightPx = with(density) { resolvedExpandedHeight.toPx().coerceAtLeast(1f) }
        val miniVideoWidthPx = with(density) { miniPlayerVideoWidth.toPx().coerceAtLeast(1f) }
        val miniVideoHeightPx = with(density) { miniPlayerVideoHeight.toPx().coerceAtLeast(1f) }
                val miniOffsetXPx = with(density) { miniBarLeftX.toPx() }
        val miniOffsetYPx = with(density) { miniBarTopY.toPx() }
val expandedLeftXPx = if (trackedPlayerBounds.width > 0 && !playerState.isFullscreen) {
            trackedPlayerBounds.left.toFloat()
        } else {
            with(density) { expandedPlayerLeftX.toPx() }
        }
            val baseExpandedTopYPx = if (trackedPlayerBounds.height > 0 && !playerState.isFullscreen) {
            trackedPlayerBounds.top.toFloat()
        } else {
            with(density) { expandedPlayerTopY.toPx() }
        }
        val containerHeightPx = with(density) { containerHeight.toPx().coerceAtLeast(1f) }
        val centeredTopYPx = ((containerHeightPx - expandedPlayerHeightPx) / 2f).coerceAtLeast(baseExpandedTopYPx)
        val pullFrac = if (!isTabletTwoColumnWatch && !playerState.isFullscreen && !isInPipMode) {
            detailsPullDownFraction.value.coerceIn(0f, 1f)
        } else {
            0f
        }
        val expandedTopYPx = baseExpandedTopYPx + (centeredTopYPx - baseExpandedTopYPx) * pullFrac

        val targetScaleX = (miniVideoWidthPx / expandedPlayerWidthPx).coerceIn(0.05f, 1f)
        val targetScaleY = (miniVideoHeightPx / expandedPlayerHeightPx).coerceIn(0.05f, 1f)
              val currentScaleX = 1f + (targetScaleX - 1f) * miniProgress
        val currentScaleY = 1f + (targetScaleY - 1f) * miniProgress
        val currentTranslationX = expandedLeftXPx + (miniOffsetXPx - expandedLeftXPx) * miniProgress
        val currentTranslationY = expandedTopYPx + ((miniOffsetYPx - expandedTopYPx) * miniProgress) + (dismissProgress * dismissSlidePx)
        val expandedCorner = 0.dp
        val playerCornerRadius = lerp(expandedCorner, 14.dp, miniProgress)
        val isRestingExpanded = !isFullyMinimized && miniProgress <= 0.001f && dismissProgress <= 0.001f
        val liveVideoAlpha = (1f - dismissProgress).coerceIn(0f, 1f)

        val isCompactMiniModeForPlayer = isInPipMode || (!playerState.isFullscreen && expandFraction < 0.72f)
        val liveFullscreenTranslationYPx = when {
            isLiveSwipingToEnterFullscreen && liveSwipePx < -0.5f -> liveSwipePx * 0.10f
            !isLiveSwipingToEnterFullscreen && liveSwipePx > 0.5f -> liveSwipePx
            else -> 0f
        }
        val hasLiveFullscreenTranslation = kotlin.math.abs(liveFullscreenTranslationYPx) > 0.5f
        val playerBoxModifier = when {
            isInPipMode || isFullscreenTransitionSettled -> {
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            }
            playerState.isFullscreen || isRestingExpanded -> {
                // Smoothly spring-animated player stage across standard 16:9 inline, tall portrait inline,
                // and fullscreen without EVER detaching or recreating BackgroundAwareWebView.
                // NEVER apply graphicsLayer alpha/clip or 0.dp sizing over the AndroidView hardware surface.
                Modifier
                    .offset {
                        IntOffset(
                            if (playerState.isFullscreen) 0 else expandedLeftXPx.roundToInt(),
                            if (playerState.isFullscreen) 0 else expandedTopYPx.roundToInt()
                        )
                    }
                    .size(width = activeStageWidth, height = activeStageHeight)
                    .then(
                        if (hasLiveFullscreenTranslation) {
                            Modifier.graphicsLayer {
                                translationY = liveFullscreenTranslationYPx
                            }
                        } else {
                            Modifier
                        }
                    )
                    .background(Color.Black)
            }
            else -> {
                val clipShape = RoundedCornerShape(playerCornerRadius)
                Modifier
                    .size(width = resolvedExpandedWidth, height = resolvedExpandedHeight)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = currentScaleX
                        scaleY = currentScaleY
                        translationX = currentTranslationX
                        translationY = currentTranslationY
                        alpha = liveVideoAlpha
                        shape = clipShape
                        clip = true
                    }
                    .clip(clipShape)
                    .clipToBounds()
                    .background(Color(0xFF0B0E14))
            }
        }

        val currentIsInPipMode by rememberUpdatedState(isInPipMode)
        val currentIsFullyMinimizedForPip by rememberUpdatedState(isFullyMinimized)

        val pipBoundsObserverModifier = Modifier.onGloballyPositioned { coordinates ->
            if (currentIsInPipMode || currentIsFullyMinimizedForPip || !coordinates.isAttached) return@onGloballyPositioned
            val windowBounds = coordinates.boundsInWindow()
            val left = windowBounds.left.roundToInt()
            val top = windowBounds.top.roundToInt()
            val right = windowBounds.right.roundToInt()
            val bottom = windowBounds.bottom.roundToInt()
            if (right > left && bottom > top &&
                (lastReportedPipSourceRect.left != left ||
                    lastReportedPipSourceRect.top != top ||
                    lastReportedPipSourceRect.right != right ||
                    lastReportedPipSourceRect.bottom != bottom)
            ) {
                lastReportedPipSourceRect.set(left, top, right, bottom)
                (context as? MainActivity)?.updatePipSourceRect(AndroidRect(lastReportedPipSourceRect))
            }
        }
 
        Box(
            contentAlignment = Alignment.Center,
            modifier = playerBoxModifier.then(pipBoundsObserverModifier)
        ) {
            BravoNativeYouTubePlayer(
                tabId = VIDEOS_HUB_VIRTUAL_TAB_ID,
                coolEcoMode = coolEcoMode,
                onSwitchToWebPlayer = { vid ->
                    onOpenInBrowserTab(vid)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                isCompactMiniMode = isCompactMiniModeForPlayer,
                              isFullyMinimized = false,
  onPortraitVerticalDragDelta = { deltaPx ->
                    if (!isInPipMode) {
                        handleVerticalDragDelta(deltaPx)
                    }
                },
                onPortraitVerticalDragEnd = { velocityY ->
                    if (!isInPipMode) {
                        handleVerticalDragEnd(velocityY)
                    }
                },
                onFullscreenSwipeDragDelta = { isEntering, totalDyPx ->
                    if (!isInPipMode && totalDyPx.isFinite()) {
                        isLiveFullscreenSwiping = true
                        isLiveSwipingToEnterFullscreen = isEntering
                        val damped = if (isEntering) {
                            (totalDyPx * 0.45f).coerceIn(-maxFullscreenSwipePreviewPx, 0f)
                        } else {
                            (totalDyPx * 0.40f).coerceIn(0f, maxFullscreenSwipePreviewPx)
                        }
                        coroutineScope.launch {
                            liveFullscreenSwipeOffsetPx.snapTo(damped)
                        }
                    }
                },
                onFullscreenSwipeDragEnd = { _, _ ->
                    isLiveFullscreenSwiping = false
                    coroutineScope.launch {
                        liveFullscreenSwipeOffsetPx.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                },
                onCompactMiniPlayerTap = {
                    if (!isInPipMode) {
                        onExpandFromMiniPlayer()
                    }
                },
                                showManualPipButton = isPipSupported && pipEnabled,
                onEnterPip = {
                    (context as? MainActivity)?.enterVidTubePip()
                },
                renderSettingsSheetLocally = false
            )
        
                    LaunchedEffect(playerState.isPlaying) {
                if (playerState.isPlaying && pendingAutoplayNextItem != null) {
                    onCancelAutoplayCountdown()
                }
            }

            if (!isInPipMode && !isCompactMiniModeForPlayer && pendingAutoplayNextItem != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .padding(16.dp)
                        .zIndex(35f)
                        .testTag("watch_autoplay_countdown_overlay")
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xEE181C24),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.widthIn(max = 360.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = "Up next in ${autoplayCountdownSeconds}s",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color(0xFF34D399)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pendingAutoplayNextItem.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            if (pendingAutoplayNextItem.channelName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pendingAutoplayNextItem.channelName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onCancelAutoplayCountdown,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("watch_autoplay_cancel_button")
                                ) {
                                    Text("Cancel", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = onPlayAutoplayNextNow,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VidTubeBrandRed,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("watch_autoplay_play_now_button")
                                ) {
                                    Text("Play Now", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom swipe-up / tap pill to restore video details when player is centered
        if (!isInPipMode && !playerState.isFullscreen && !isTabletTwoColumnWatch && pullFrac > 0.35f) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(110.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { change, dragAmount ->
                                if (dragAmount < 0f) {
                                    change.consume()
                                    val next = (detailsPullDownFraction.value + dragAmount / maxDetailsPullPx).coerceIn(0f, 1f)
                                    coroutineScope.launch { detailsPullDownFraction.snapTo(next) }
                                }
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    val target = if (detailsPullDownFraction.value < 0.75f) 0f else 1f
                                    detailsPullDownFraction.animateTo(
                                        targetValue = target,
                                        animationSpec = spring(
                                            dampingRatio = 0.86f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        )
                    }
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
                    .zIndex(20f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC181C24),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .graphicsLayer { alpha = ((pullFrac - 0.35f) / 0.65f).coerceIn(0f, 1f) }
                        .clip(CircleShape)
                        .clickable {
                            coroutineScope.launch {
                                detailsPullDownFraction.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.86f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        .testTag("watch_restore_details_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Show video details",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Show details",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Layer 2 (Thumbnail-Only Rounded Mini-Player Card — Zero Live Video Behind Mini-Player):
        // Renders as a single cleanly clipped elevated card (RoundedCornerShape(16.dp), Modifier.clip(RoundedCornerShape(16.dp))).
        // Inside the left slot (Modifier.padding(6.dp)), renders ONLY the current video's 16:9 thumbnail (96.dp x 54.dp)
        // clipped with Modifier.clip(RoundedCornerShape(11.dp)) over an obsidian #0B0E14 placeholder.
        // Includes an inset 2.dp playback progress bar strictly inside the bottom edge of the clipped card.
               if (!isInPipMode && !playerState.isFullscreen && expandFraction < 0.98f) {
            val miniOverlayAlpha = (((miniProgress - 0.25f) / 0.75f) * (1f - dismissProgress)).coerceIn(0f, 1f)
            val currentCardX = lerp(expandedPlayerLeftX, miniBarLeftX, miniProgress)
            val currentCardY = lerp(expandedPlayerTopY, miniBarTopY, miniProgress)
            val currentCardWidth = lerp(expandedPlayerWidth, miniBarWidth, miniProgress)
            val currentCardHeight = lerp(expandedPlayerHeight, miniBarHeight, miniProgress)
            val currentCardCorner = lerp(expandedCorner, 14.dp, miniProgress)
            val isLiveInMiniPlayer = playerState.isLive || item.isLive || item.durationText.equals("LIVE", ignoreCase = true)

            Box(
                modifier = Modifier
                    .offset(x = currentCardX, y = currentCardY)
                    .size(width = currentCardWidth, height = currentCardHeight)
                    .graphicsLayer {
                        alpha = miniOverlayAlpha
                        translationY = dismissProgress * dismissSlidePx
                    }
                    .clip(RoundedCornerShape(currentCardCorner))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(currentCardCorner))
                    .then(miniPlayerSwipeModifier)
                    .clickable(enabled = expandFraction < 0.5f) {
                        onExpandFromMiniPlayer()
                    }
                    .testTag("videos_mini_player_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                            )
                        )
                )

                val isBuffering = playerState.isBuffering || playerState.isExtracting
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable(enabled = !isBuffering) {
                            NativeYouTubePlayerEngine.togglePlayPause()
                        }
                        .testTag("mini_player_play_pause_button")
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable(onClick = onClosePlayer)
                        .testTag("mini_player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close mini-player",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                MiniPlayerProgressBar(
                    isLive = isLiveInMiniPlayer,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }

        if (!isInPipMode) {
            BravoPlayerSettingsBottomSheet(
                coolEcoMode = coolEcoMode,
                isCompactMiniMode = isCompactMiniModeForPlayer,
                showManualPipButton = isPipSupported && pipEnabled,
                onEnterPip = {
                    (context as? MainActivity)?.enterVidTubePip()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(40f)
            )
        }
    }
}

@Composable
private fun MiniPlayerProgressBar(
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val progressState by NativeYouTubePlayerEngine.progressState.collectAsStateWithLifecycle()
    val playbackProgressFraction = if (isLive) {
        1f
    } else if (progressState.durationMs > 0L) {
        (progressState.positionMs.toFloat() / progressState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        if (playbackProgressFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(playbackProgressFraction)
                    .background(if (isLive) VidTubeBrandRed else colorScheme.primary)
            )
        }
    }
}

@Composable
private fun WatchActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillBg by animateColorAsState(
        targetValue = if (active) colorScheme.primary else colorScheme.surfaceVariant,
        animationSpec = tween(170, easing = FastOutSlowInEasing),
        label = "watch_action_pill_bg"
    )
    val pillFg by animateColorAsState(
        targetValue = if (active) colorScheme.onPrimary else colorScheme.onSurface,
        animationSpec = tween(170, easing = FastOutSlowInEasing),
        label = "watch_action_pill_fg"
    )
    Surface(
        shape = CircleShape,
        color = pillBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) colorScheme.primary else colorScheme.outlineVariant
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = pillFg,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = pillFg
            )
        }
    }
}

@Composable
private fun WatchDislikeCountPill(
    label: String,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = colorScheme.outlineVariant
        ),
        modifier = Modifier
            .clip(CircleShape)
            .semantics(mergeDescendants = true) {
                contentDescription = "$label dislikes"
            }
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ThumbDown,
                contentDescription = null,
                tint = colorScheme.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WatchVideoDescriptionExpandedPanel(
    description: VideoDescriptionData?,
    isLoading: Boolean,
    fallbackViewCount: String,
    fallbackPublishDate: String,
    onOpenLink: (String) -> Unit,
    onSeekTimestamp: (Long) -> Unit,
    onCollapse: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val latestOnOpenLink by rememberUpdatedState(onOpenLink)
    val latestOnSeekTimestamp by rememberUpdatedState(onSeekTimestamp)

    val displayViews = description?.viewCountText?.takeIf { it.isNotBlank() } ?: fallbackViewCount
    val displayDate = description?.publishDateText?.takeIf { it.isNotBlank() } ?: fallbackPublishDate
    val statsLine = remember(displayViews, displayDate) {
        listOf(displayViews, displayDate)
            .filter { it.isNotBlank() }
            .joinToString("  •  ")
    }

    val fullText = description?.fullText.orEmpty()
    val annotatedBody = remember(description, colorScheme.primary) {
        buildAnnotatedString {
            append(fullText)
            if (description != null && fullText.isNotEmpty()) {
                val linkStyle = TextLinkStyles(
                    style = SpanStyle(
                        color = colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium
                    )
                )
                val timestampStyle = TextLinkStyles(
                    style = SpanStyle(
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                description.links.forEach { link ->
                    if (link.startIndex >= 0 && link.endIndex > link.startIndex && link.endIndex <= fullText.length) {
                        addLink(
                            clickable = LinkAnnotation.Clickable(
                                tag = "desc_url_${link.startIndex}",
                                styles = linkStyle,
                                linkInteractionListener = { latestOnOpenLink(link.url) }
                            ),
                            start = link.startIndex,
                            end = link.endIndex
                        )
                    }
                }
                description.timestamps.forEach { ts ->
                    if (ts.startIndex >= 0 && ts.endIndex > ts.startIndex && ts.endIndex <= fullText.length) {
                        addLink(
                            clickable = LinkAnnotation.Clickable(
                                tag = "desc_ts_${ts.startIndex}",
                                styles = timestampStyle,
                                linkInteractionListener = { latestOnSeekTimestamp(ts.seconds) }
                            ),
                            start = ts.startIndex,
                            end = ts.endIndex
                        )
                    }
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .testTag("watch_description_expanded_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.onSurface
                    )
                    if (statsLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = statsLine,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("watch_description_collapse_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Collapse description",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            when {
                isLoading && description == null -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Loading description…",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
                fullText.isBlank() -> {
                    Text(
                        text = "No description provided for this video.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    Text(
                        text = annotatedBody,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        ),
                        color = colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surface,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onCollapse)
                        .testTag("watch_description_show_less_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Show less",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Collapse video description",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideosShimmerSkeletonList(
    gridColumns: Int,
    topContentPadding: Dp = 0.dp
) {
    if (gridColumns > 1) {
        val shimmerGridCells = remember(gridColumns) { GridCells.Fixed(gridColumns) }
        LazyVerticalGrid(
            columns = shimmerGridCells,
            contentPadding = PaddingValues(
                start = 8.dp,
                end = 8.dp,
                top = topContentPadding + 6.dp,
                bottom = 16.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            items(
                count = gridColumns * 3,
                key = { "grid_shimmer_$it" },
                contentType = { "shimmer_card" }
            ) {
                VideoCardShimmerItem()
            }
        }
    } else {
         LazyColumn(
            contentPadding = PaddingValues(
                start = 6.dp,
                end = 6.dp,
                top = topContentPadding + 4.dp,
                bottom = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            items(
                count = 4,
                key = { "phone_shimmer_$it" },
                contentType = { "shimmer_card" }
            ) {
                VideoCardShimmerItem()
            }
        }
    }
}

@Composable
private fun VideoCardShimmerItem() {
    val colorScheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "video_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = AnimationRepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )
    val placeholderColor = colorScheme.surfaceVariant.copy(alpha = alpha)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(placeholderColor)
                .border(
                    width = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp)
                )
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(placeholderColor)
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(15.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(placeholderColor)
                )
                Spacer(modifier = Modifier.height(7.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.54f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(placeholderColor)
                )
            }
        }
    }
}

@Composable
private fun VideosOfflineRetryState(
    message: String,
    onRetry: () -> Unit,
    topContentPadding: Dp = 0.dp
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(top = topContentPadding)
            .padding(24.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            modifier = Modifier.width(340.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                VidTubeLogoMark(
                    modifier = Modifier.size(width = 48.dp, height = 34.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Videos Feed Unavailable",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("videos_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun copyYouTubeLink(context: Context, videoId: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    val url = "https://youtu.be/$videoId"
    clipboard.setPrimaryClip(ClipData.newPlainText("YouTube Video Link", url))
}

private fun shareYouTubeVideo(context: Context, item: VideoFeedItem) {
    val url = "https://youtu.be/${item.videoId}"
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, item.title)
        putExtra(Intent.EXTRA_TEXT, "${item.title}\n$url")
    }
    runCatching {
        context.startActivity(Intent.createChooser(shareIntent, "Share video"))
    }
}

@Composable
private fun VidTubeUpdatePopupOverlay(
    updateUiState: UpdateUiState,
    onDismiss: () -> Unit,
    onRetryCheck: () -> Unit,
    onStartUpdate: (AppUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onOpenUnknownSourcesSettings: () -> Unit,
    onInstallDownloadedApk: (AppUpdateInfo, java.io.File) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val crimsonPrimary = VidTubeBrandRed
    val crimsonAccent = Color(0xFFFF0000)

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("vidtube_update_popup_overlay")
    ) {
        val maxCardHeight = (maxHeight * 0.78f).coerceAtLeast(240.dp)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.outlineVariant),
            tonalElevation = 8.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .heightIn(max = maxCardHeight)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
                .testTag("vidtube_update_popup_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VidTubeLogoMark(
                            modifier = Modifier.size(width = 36.dp, height = 26.dp)
                        )
                        Column {
                            Text(
                                text = "VidTube Update",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Installed: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHigh)
                            .testTag("vidtube_update_popup_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close update dialog",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.65f))
                Spacer(modifier = Modifier.height(16.dp))

                when (val popupState = updateUiState.popupState) {
                    is UpdatePopupState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("vidtube_update_state_checking")
                        ) {
                            CircularProgressIndicator(
                                color = crimsonAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "Checking for updates...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp
                                ),
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    is UpdatePopupState.UpToDate -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_uptodate")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ShieldEmerald,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "You're on the latest version (v${BuildConfig.VERSION_NAME})",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "VidTube is up to date with the latest ad-free player and audio improvements.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onRetryCheck,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_recheck_button")
                                ) {
                                    Text(
                                        text = "Check Again",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_close_button")
                                ) {
                                    Text(
                                        text = "Close",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    is UpdatePopupState.UpdateAvailable -> {
                        val remote = popupState.info
                        val changelogScroll = rememberScrollState()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_available")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = crimsonPrimary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, crimsonPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("vidtube_update_version_pill")
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} -> v${remote.versionName}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = crimsonAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            if (remote.publishedAt.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Published: ${remote.publishedAt}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.5.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "What's New",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                ),
                                color = colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colorScheme.surfaceContainerHigh)
                                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                    .heightIn(max = 200.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                                    .testTag("vidtube_update_changelog_list")
                            ) {
                                remote.changelog.forEach { bullet ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = crimsonAccent
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            ),
                                            color = colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_later_button")
                                ) {
                                    Text(
                                        text = "Later",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = { onStartUpdate(remote) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("vidtube_update_now_button")
                                ) {
                                    Text(
                                        text = "Update Now",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    is UpdatePopupState.Downloading -> {
                        val pct = popupState.progressPercent.coerceIn(0, 100)
                        val progressFraction = pct / 100f
                        val sizeLabel = if (popupState.totalMb > 0f) {
                            String.format(
                                Locale.US,
                                "%.1f MB / %.1f MB",
                                popupState.downloadedMb,
                                popupState.totalMb
                            )
                        } else {
                            String.format(Locale.US, "%.1f MB downloaded", popupState.downloadedMb)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_downloading")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Downloading v${popupState.info.versionName}...",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    ),
                                    color = crimsonAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                color = crimsonAccent,
                                trackColor = colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = sizeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Continues safely in the background with a live progress notification while you watch or browse.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = crimsonPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vidtube_update_background_button")
                            ) {
                                Text(
                                    text = "Download in Background",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = onCancelDownload,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vidtube_update_cancel_download_button")
                            ) {
                                Text(
                                    text = "Cancel Download",
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    is UpdatePopupState.ReadyToInstall -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_ready")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ShieldEmerald,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Update Ready (v${popupState.info.versionName})",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Download complete. Tap Install Update to launch the Android installer.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_ready_later_button")
                                ) {
                                    Text(
                                        text = "Later",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = {
                                        onInstallDownloadedApk(popupState.info, popupState.apkFile)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("vidtube_update_install_ready_button")
                                ) {
                                    Text(
                                        text = "Install Update",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    is UpdatePopupState.NeedInstallPermission -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_permission")
                        ) {
                            Text(
                                text = "Allow App Updates",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                ),
                                color = colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enable \"Allow from this source\" for VidTube in Android settings so the downloaded v${popupState.info.versionName} update can be installed.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onOpenUnknownSourcesSettings,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_open_settings_button")
                                ) {
                                    Text(
                                        text = "Open Settings",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = {
                                        onInstallDownloadedApk(popupState.info, popupState.apkFile)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_install_after_perm_button")
                                ) {
                                    Text(
                                        text = "Install Now",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    is UpdatePopupState.DownloadError -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_download_error")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Update Download Failed",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = popupState.message,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_download_error_close_button")
                                ) {
                                    Text(
                                        text = "Close",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = { onStartUpdate(popupState.info) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .testTag("vidtube_update_retry_download_button")
                                ) {
                                    Text(
                                        text = "Retry Download",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    is UpdatePopupState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vidtube_update_state_error")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Update Check Unavailable",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = popupState.message,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_error_close_button")
                                ) {
                                    Text(
                                        text = "Close",
                                        color = colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Button(
                                    onClick = onRetryCheck,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = crimsonPrimary,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("vidtube_update_error_retry_button")
                                ) {
                                    Text(
                                        text = "Retry",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchUpNextHeaderRow(
    isShuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    queuedCount: Int,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onClearPlayNextQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val vidTubeRed = VidTubeBrandRed
    val frostedOffBg = VidTubeFrostedPill
    val frostedOffBorder = Color.White.copy(alpha = 0.16f)
    val repeatActive = repeatMode != RepeatMode.OFF

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .testTag("watch_up_next_header_row")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "UP NEXT (AD-FREE)",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (queuedCount > 1) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = frostedOffBg,
                    border = BorderStroke(1.dp, frostedOffBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onClearPlayNextQueue)
                        .testTag("watch_play_next_clear_button")
                ) {
                    Text(
                        text = "Clear ($queuedCount)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Shuffle toggle pill (highlights in VidTube red #E60000 when ON)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isShuffleEnabled) vidTubeRed else frostedOffBg,
                border = BorderStroke(
                    1.dp,
                    if (isShuffleEnabled) Color.White.copy(alpha = 0.28f) else frostedOffBorder
                ),
                modifier = Modifier
                    .size(width = 36.dp, height = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleShuffle)
                    .testTag("watch_up_next_shuffle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = if (isShuffleEnabled) "Shuffle On" else "Shuffle Off",
                        tint = if (isShuffleEnabled) Color.White else Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Repeat 3-state cycle pill (OFF -> REPEAT_ALL -> REPEAT_ONE with 1 badge)
            val repeatDescription = when (repeatMode) {
                RepeatMode.OFF -> "Repeat Off"
                RepeatMode.REPEAT_ALL -> "Repeat All"
                RepeatMode.REPEAT_ONE -> "Repeat One"
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (repeatActive) vidTubeRed else frostedOffBg,
                border = BorderStroke(
                    1.dp,
                    if (repeatActive) Color.White.copy(alpha = 0.28f) else frostedOffBorder
                ),
                modifier = Modifier
                    .size(width = 36.dp, height = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCycleRepeatMode)
                    .testTag("watch_up_next_repeat_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (repeatMode == RepeatMode.REPEAT_ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = repeatDescription,
                        tint = if (repeatActive) Color.White else Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QueuedPlayNextCardRow(
    item: VideoFeedItem,
    onPlayNow: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val vidTubeRed = VidTubeBrandRed
    val thumbRequest = remember(item.thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(item.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${item.videoId}/hqdefault.jpg" })
            .size(320, 180)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, vidTubeRed.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPlayNow)
            .testTag("play_next_queued_card_${item.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 84.dp, height = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0B0E14))
            ) {
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = vidTubeRed,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                ) {
                    Text(
                        text = "NEXT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.4.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 17.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val metaText = buildString {
                    append(item.channelName)
                    val dur = item.duration.trim()
                    if (dur.isNotBlank() && !dur.equals("VIDEO", ignoreCase = true)) {
                        if (isNotEmpty()) append(" • ")
                        append(dur)
                    }
                }
                if (metaText.isNotBlank()) {
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("play_next_remove_${item.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove from Play Next queue",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

fun openUrlInBravoOrExternalBrowser(context: Context, rawUrl: String) {
    val normalizedUrl = if (rawUrl.startsWith("http://", ignoreCase = true) ||
        rawUrl.startsWith("https://", ignoreCase = true)
    ) {
        rawUrl
    } else {
        "https://m.youtube.com/watch?v=$rawUrl"
    }
    val uri = Uri.parse(normalizedUrl)
    val bravoBrowserPackage = context.packageName.removeSuffix(".videos")
    val launchedInBravo = if (bravoBrowserPackage != context.packageName) {
        runCatching {
            val bravoIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(bravoBrowserPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(bravoIntent)
            true
        }.getOrDefault(false)
    } else {
        false
    }
    if (!launchedInBravo) {
        runCatching {
            val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(browserIntent, "Open video in browser"))
        }
    }
}
