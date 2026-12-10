package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.lerp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.BuildConfig
import com.example.browser.CommentSortOrder
import com.example.browser.SubscribedChannel
import com.example.browser.VideoFeedCategory
import com.example.browser.VideoFeedItem
import com.example.browser.VideoLikeStatus
import com.example.browser.YouTubeAuthManager
import com.example.browser.YouTubeAuthState
import com.example.browser.YouTubeCommentItem
import com.example.browser.YouTubeFeedRepository
import com.example.browser.YouTubeQualityOption
import com.example.browser.YouTubeStreamExtractor
import com.example.ui.components.BravoNativeYouTubePlayer
import com.example.ui.components.CommentRepliesUiState
import com.example.ui.components.InTreePlayerMenu
import com.example.ui.components.NativeYouTubePlayerEngine
import com.example.ui.components.PlayerMode
import com.example.ui.components.VidTubeAllSubscribedChannelsOverlay
import com.example.ui.components.VidTubeCommentsPreviewCard
import com.example.ui.components.VidTubeInTreeCommentsPanel
import com.example.ui.components.VidTubeLogoMark
import com.example.ui.components.VidTubeOptionalAccountCardOverlay
import com.example.ui.components.VidTubeOptionalGoogleSignInOverlay
import com.example.ui.components.VidTubeSubscribedChannelsStrip
import com.example.ui.components.VidTubeTopBarAccountButton
import com.example.ui.components.VideoCommentsUiState
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassPillBg
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.update.AppUpdateInfo
import com.example.update.UpdateChecker
import com.example.update.UpdatePopupState
import com.example.update.UpdateUiState
import android.os.SystemClock
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val VIDEOS_HUB_VIRTUAL_TAB_ID = "__bravo_videos_hub__"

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

/**
 * Dedicated VidMate-Style Native Ad-Free YouTube Video Feed & Watch Hub (`VideosHubScreen.kt`).
 *
 * - Fetches live YouTube video feeds & search results via pure-Kotlin [YouTubeFeedRepository]
 * - Renders an adaptive 1-column (phone) or 2/3-column (tablet) dark video card feed
 * - Plays tapped videos directly inside Bravo's existing [BravoNativeYouTubePlayer] (Media3 ExoPlayer)
 *   with zero WebView overhead, zero ads, background audio playback, and a native "Up Next" feed.
 */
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
    val nativePlayerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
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
    var searchInput by remember { mutableStateOf("") }
    var activeSearchQuery by remember { mutableStateOf("") }

    var feedItems by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var continuationToken by remember { mutableStateOf<String?>(null) }
    var isLoadingInitial by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var feedError by remember { mutableStateOf<String?>(null) }

    // Active Watch Sheet state inside Videos Hub
    var activeWatchItem by remember { mutableStateOf<VideoFeedItem?>(null) }
    var isWatchSheetExpanded by remember { mutableStateOf(false) }
    val playerExpandFraction = remember { Animatable(1f) }
    val miniDismissFraction = remember { Animatable(0f) }
    var isExtractionFailedDrm by remember { mutableStateOf(false) }
    var extractionFailureReason by remember { mutableStateOf("") }
    var relatedVideos by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var isLoadingRelated by remember { mutableStateOf(false) }
    var extractionJob by remember { mutableStateOf<Job?>(null) }

    // Native Video Comments state (works in both Guest Mode and Signed-In Mode)
    var commentsUiState by remember { mutableStateOf(VideoCommentsUiState()) }
    var isCommentsPanelOpen by remember { mutableStateOf(false) }
    var autoFocusCommentComposer by remember { mutableStateOf(false) }
    var commentsJob by remember { mutableStateOf<Job?>(null) }
    var commentsPaginationJob by remember { mutableStateOf<Job?>(null) }

    // Subscribed Channels bar & filter state inside the Subscriptions tab
    var subscribedChannels by remember { mutableStateOf<List<SubscribedChannel>>(emptyList()) }
    var isLoadingSubscribedChannels by remember { mutableStateOf(false) }
    var selectedSubscribedChannel by remember { mutableStateOf<SubscribedChannel?>(null) }
    var isAllChannelsOverlayOpen by remember { mutableStateOf(false) }

    // Vertical Shorts Queue state for ad-free in-app Shorts player
    var shortsQueue by remember { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var activeShortsIndex by remember { mutableIntStateOf(0) }
    var isPrefetchingShorts by remember { mutableStateOf(false) }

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

    fun dismissActivePlayerAnimated(afterClose: (() -> Unit)? = null) {
        extractionJob?.cancel()
        commentsJob?.cancel()
        commentsPaginationJob?.cancel()
        isCommentsPanelOpen = false
        coroutineScope.launch {
            if (!isWatchSheetExpanded) {
                miniDismissFraction.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }
            commentsUiState = VideoCommentsUiState()
            NativeYouTubePlayerEngine.releaseOrHideForTab(VIDEOS_HUB_VIRTUAL_TAB_ID)
            activeWatchItem = null
            isWatchSheetExpanded = false
            miniDismissFraction.snapTo(0f)
            playerExpandFraction.snapTo(1f)
            afterClose?.invoke()
        }
    }

    LaunchedEffect(Unit) {
        YouTubeAuthManager.initialize(context)
        UpdateChecker.triggerSilentLaunchCheckOnce()
    }

    LaunchedEffect(authState.isSignedIn) {
        if (authState.isSignedIn && !selectedCategory.isPersonalSection) {
            selectedCategory = VideoFeedCategory.HOME
        } else if (!authState.isSignedIn) {
            subscribedChannels = emptyList()
            selectedSubscribedChannel = null
            isAllChannelsOverlayOpen = false
            if (selectedCategory.isPersonalSection) {
                selectedCategory = VideoFeedCategory.ALL
            }
        }
    }

    LaunchedEffect(authState.isSignedIn, selectedCategory) {
        if (authState.isSignedIn && selectedCategory == VideoFeedCategory.SUBSCRIPTIONS) {
            isLoadingSubscribedChannels = true
            YouTubeFeedRepository.fetchSubscribedChannels(forceRefresh = false)
                .onSuccess { channels ->
                    subscribedChannels = channels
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
            if (activeWatchItem?.videoId != videoId) return@launch
            result.onSuccess { page ->
                commentsUiState = commentsUiState.copy(
                    isLoadingInitial = false,
                    comments = page.comments,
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
                    coroutineScope.launch {
                        isLoadingRelated = true
                        val fetchedRelated = YouTubeFeedRepository.fetchRelatedVideos(
                            videoId = mergedItem.videoId,
                            fallbackTitle = mergedItem.title,
                            fallbackChannel = mergedItem.channelName
                        )
                        relatedVideos = fetchedRelated
                        NativeYouTubePlayerEngine.updateUpNextCandidates(
                            fetchedRelated.ifEmpty { feedItems }
                        )
                        isLoadingRelated = false
                    }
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
        channelFilter: SubscribedChannel? = if (category == VideoFeedCategory.SUBSCRIPTIONS && query.isBlank()) {
            selectedSubscribedChannel
        } else {
            null
        }
    ) {
        coroutineScope.launch {
            isLoadingInitial = true
            feedError = null
            if (forceRefresh && authState.isSignedIn && category == VideoFeedCategory.SUBSCRIPTIONS) {
                launch {
                    isLoadingSubscribedChannels = true
                    YouTubeFeedRepository.fetchSubscribedChannels(forceRefresh = true)
                        .onSuccess { channels ->
                            subscribedChannels = channels
                        }
                    isLoadingSubscribedChannels = false
                }
            }
            val result = if (category == VideoFeedCategory.SUBSCRIPTIONS && query.isBlank() && channelFilter != null) {
                YouTubeFeedRepository.fetchChannelVideos(
                    channelId = channelFilter.channelId,
                    videosParams = channelFilter.videosParams,
                    continuationToken = null,
                    forceRefresh = forceRefresh
                )
            } else {
                YouTubeFeedRepository.fetchFeed(
                    category = category,
                    searchQuery = query,
                    continuationToken = null,
                    forceRefresh = forceRefresh
                )
            }
            result.onSuccess { page ->
                feedItems = page.items
                continuationToken = page.continuationToken
                if (relatedVideos.isEmpty()) {
                    NativeYouTubePlayerEngine.updateUpNextCandidates(page.items)
                }
                if (page.items.isEmpty()) {
                    feedError = if (channelFilter != null) {
                        "No recent uploads found for ${channelFilter.title}."
                    } else {
                        "No videos found for this filter."
                    }
                }
            }.onFailure {
                feedError = "Unable to load videos. Check your connection and try again."
            }
            isLoadingInitial = false
        }
    }

    fun loadMorePage() {
        val token = continuationToken
        if (isLoadingInitial || isLoadingMore || token.isNullOrBlank()) return
        val channelFilter = if (selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && activeSearchQuery.isBlank()) {
            selectedSubscribedChannel
        } else {
            null
        }
        coroutineScope.launch {
            isLoadingMore = true
            val result = if (channelFilter != null) {
                YouTubeFeedRepository.fetchChannelVideos(
                    channelId = channelFilter.channelId,
                    videosParams = channelFilter.videosParams,
                    continuationToken = token,
                    forceRefresh = false
                )
            } else {
                YouTubeFeedRepository.fetchFeed(
                    category = selectedCategory,
                    searchQuery = activeSearchQuery,
                    continuationToken = token,
                    forceRefresh = false
                )
            }
            result.onSuccess { page ->
                if (page.items.isNotEmpty()) {
                    val existingIds = feedItems.map { it.videoId }.toHashSet()
                    val appended = page.items.filter { it.videoId !in existingIds }
                    feedItems = feedItems + appended
                    if (relatedVideos.isEmpty()) {
                        NativeYouTubePlayerEngine.updateUpNextCandidates(feedItems)
                    }
                }
                continuationToken = page.continuationToken
            }
            isLoadingMore = false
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
            if (activeWatchItem?.videoId != targetVideoId) return@launch
            result.onSuccess { page ->
                val existingIds = commentsUiState.comments.map { it.commentId }.toHashSet()
                val appended = page.comments.filter { it.commentId !in existingIds }
                commentsUiState = commentsUiState.copy(
                    isLoadingMore = false,
                    comments = commentsUiState.comments + appended,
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
            if (activeWatchItem?.videoId != targetVideoId) return@launch
            result.onSuccess { page ->
                val loadedState = CommentRepliesUiState(
                    isExpanded = true,
                    isLoading = false,
                    replies = page.replies,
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
            if (activeWatchItem?.videoId != targetVideoId) return@launch
            val latest = commentsUiState.repliesByCommentId[comment.commentId] ?: existing
            result.onSuccess { page ->
                val existingIds = latest.replies.map { it.commentId }.toHashSet()
                val appended = page.replies.filter { it.commentId !in existingIds }
                val updated = latest.copy(
                    isLoading = false,
                    replies = latest.replies + appended,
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
            if (activeWatchItem?.videoId != videoId) return@launch
            result.onSuccess {
                commentsUiState = commentsUiState.copy(isLikeRequestInFlight = false)
                onShowStatusNotice(
                    if (nextLiked) "Added to Liked Videos" else "Removed from Liked Videos"
                )
            }.onFailure { err ->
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
            if (activeWatchItem?.videoId != videoId) return@launch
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
                    comments = listOf(finalItem) + commentsUiState.comments,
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
            if (activeWatchItem?.videoId != targetVideoId) return@launch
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
                    replies = (existingThread?.replies ?: emptyList()) + finalReply,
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

    fun prefetchMoreShortsIfNeeded(seedVideoId: String) {
        if (isPrefetchingShorts || seedVideoId.isBlank()) return
        isPrefetchingShorts = true
        coroutineScope.launch {
            try {
                val fetched = YouTubeFeedRepository.fetchShortsQueue(seedVideoId)
                if (fetched.isNotEmpty()) {
                    val existingIds = shortsQueue.map { it.videoId }.toHashSet()
                    val newItems = fetched.filter { it.videoId !in existingIds }
                    if (newItems.isNotEmpty()) {
                        shortsQueue = shortsQueue + newItems
                    }
                }
            } finally {
                isPrefetchingShorts = false
            }
        }
    }

    fun startNativeVideoPlayback(
        item: VideoFeedItem,
        audioOnly: Boolean = false,
        enterShortsMode: Boolean = (item.isShort || selectedCategory == VideoFeedCategory.SHORTS) && !audioOnly
    ) {
        val normalizedItem = if (enterShortsMode && !item.isShort) {
            item.copy(isShort = true, durationText = item.durationText.ifBlank { "SHORTS" })
        } else {
            item
        }
        val stream = YouTubeStreamExtractor.buildFromFeedItem(normalizedItem)
        val desiredOverrideQuality = when {
            audioOnly -> YouTubeQualityOption.AUDIO_ONLY
            NativeYouTubePlayerEngine.state.value.selectedQuality == YouTubeQualityOption.AUDIO_ONLY ->
                NativeYouTubePlayerEngine.getLastNonAudioQuality()
            else -> null
        }
        val targetMode = if (enterShortsMode) PlayerMode.SHORTS else PlayerMode.NORMAL

        if (enterShortsMode) {
            val feedShorts = feedItems.filter { it.isShort || selectedCategory == VideoFeedCategory.SHORTS }
                .map { if (it.isShort) it else it.copy(isShort = true) }
            val currentQueue = if (shortsQueue.any { it.videoId == normalizedItem.videoId }) {
                shortsQueue
            } else {
                buildList {
                    add(normalizedItem)
                    feedShorts.forEach { candidate ->
                        if (candidate.videoId != normalizedItem.videoId && none { it.videoId == candidate.videoId }) {
                            add(candidate)
                        }
                    }
                    shortsQueue.forEach { existing ->
                        if (none { it.videoId == existing.videoId }) {
                            add(existing)
                        }
                    }
                }
            }
            shortsQueue = currentQueue
            activeShortsIndex = currentQueue.indexOfFirst { it.videoId == normalizedItem.videoId }.coerceAtLeast(0)
            if (currentQueue.size - activeShortsIndex <= 3) {
                prefetchMoreShortsIfNeeded(normalizedItem.videoId)
            }
        }

        // Synchronously update player state (increment playbackRequestId, set isVideoReadyForDisplay = false,
        // reset positionMs = 0L, durationMs = 0L, hasFatalPlaybackError = false) BEFORE any WebView load command
        NativeYouTubePlayerEngine.playExtractedStream(
            context = context,
            tabId = VIDEOS_HUB_VIRTUAL_TAB_ID,
            stream = stream,
            coolEcoMode = coolEcoMode,
            overrideQuality = desiredOverrideQuality,
            playerMode = targetMode
        )

        activeWatchItem = normalizedItem
        isWatchSheetExpanded = !audioOnly
        isExtractionFailedDrm = false
        extractionFailureReason = ""
        extractionJob?.cancel()
        coroutineScope.launch {
            miniDismissFraction.snapTo(0f)
            playerExpandFraction.snapTo(if (audioOnly) 0f else 1f)
        }

        // Cancel stale comment coroutines and reset comments state when switching videos
        isCommentsPanelOpen = false
        loadInitialCommentsForVideo(videoId = normalizedItem.videoId, sortOrder = CommentSortOrder.TOP)

        if (audioOnly) {
            onShowStatusNotice("Starting background audio: ${normalizedItem.title}")
        }

        // Fetch related "Up Next" videos in parallel and keep Up Next auto-play candidates synced
        NativeYouTubePlayerEngine.updateUpNextCandidates(feedItems)
        coroutineScope.launch {
            isLoadingRelated = true
            val fetchedRelated = YouTubeFeedRepository.fetchRelatedVideos(
                videoId = normalizedItem.videoId,
                fallbackTitle = normalizedItem.title,
                fallbackChannel = normalizedItem.channelName
            )
            relatedVideos = fetchedRelated
            NativeYouTubePlayerEngine.updateUpNextCandidates(
                fetchedRelated.ifEmpty { feedItems }
            )
            isLoadingRelated = false
        }
    }

    fun navigateShortsByDelta(delta: Int) {
        if (shortsQueue.isEmpty()) return
        val nextIndex = activeShortsIndex + delta
        if (nextIndex < 0) {
            onShowStatusNotice("You're at the first Short")
            return
        }
        if (nextIndex >= shortsQueue.size) {
            activeWatchItem?.videoId?.let { prefetchMoreShortsIfNeeded(it) }
            onShowStatusNotice("Loading more Shorts...")
            return
        }
        activeShortsIndex = nextIndex
        val nextShort = shortsQueue[nextIndex]
        startNativeVideoPlayback(
            item = nextShort,
            audioOnly = false,
            enterShortsMode = true
        )
        if (shortsQueue.size - nextIndex <= 3) {
            prefetchMoreShortsIfNeeded(nextShort.videoId)
        }
    }

    DisposableEffect(Unit) {
        NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener = { interceptedVideoId, isShortLink ->
            val matchedItem = shortsQueue.firstOrNull { it.videoId == interceptedVideoId }
                ?: feedItems.firstOrNull { it.videoId == interceptedVideoId }
                ?: relatedVideos.firstOrNull { it.videoId == interceptedVideoId }
                ?: VideoFeedItem(
                    videoId = interceptedVideoId,
                    title = if (isShortLink) "YouTube Short" else "YouTube Video",
                    channelName = "YouTube",
                    channelAvatarUrl = "",
                    thumbnailUrl = "https://i.ytimg.com/vi/$interceptedVideoId/hqdefault.jpg",
                    durationText = if (isShortLink) "SHORTS" else "",
                    viewCountText = "",
                    publishedTimeText = "",
                    isShort = isShortLink
                )
            startNativeVideoPlayback(
                item = if (isShortLink) matchedItem.copy(isShort = true) else matchedItem,
                audioOnly = false,
                enterShortsMode = isShortLink
            )
        }
        onDispose {
            if (NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener != null) {
                NativeYouTubePlayerEngine.onInterceptedYouTubeUrlListener = null
            }
        }
    }

    LaunchedEffect(selectedCategory, activeSearchQuery, selectedSubscribedChannel?.channelId) {
        loadFeed(
            category = selectedCategory,
            query = activeSearchQuery,
            forceRefresh = false,
            channelFilter = if (selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && activeSearchQuery.isBlank()) {
                selectedSubscribedChannel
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
    BackHandler(
        enabled = !nativePlayerState.isFullscreen &&
            !authState.isSignInWebViewVisible &&
            (updateUiState.isPopupVisible || authState.isAccountCardVisible || isAllChannelsOverlayOpen || isCommentsPanelOpen || !isStandaloneVideosApp || isWatchSheetExpanded || playerExpandFraction.value > 0.5f || selectedSubscribedChannel != null || activeSearchQuery.isNotEmpty())
    ) {
        when {
            updateUiState.isPopupVisible -> {
                UpdateChecker.closeUpdatePopup()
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
            selectedCategory == VideoFeedCategory.SUBSCRIPTIONS && selectedSubscribedChannel != null -> {
                selectedSubscribedChannel = null
            }
            activeSearchQuery.isNotEmpty() -> {
                searchInput = ""
                activeSearchQuery = ""
            }
            else -> {
                if (!isStandaloneVideosApp) {
                    onBackToBrowser()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("videos_hub_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Search & Navigation Bar
            VideosHubTopBar(
                searchInput = searchInput,
                onSearchInputChanged = { searchInput = it },
                onSubmitSearch = {
                    focusManager.clearFocus()
                    activeSearchQuery = searchInput.trim()
                },
                onClearSearch = {
                    searchInput = ""
                    if (activeSearchQuery.isNotEmpty()) {
                        activeSearchQuery = ""
                    }
                },
                onRefresh = {
                    loadFeed(forceRefresh = true)
                },
                onBackToBrowser = onBackToBrowser,
                isStandaloneVideosApp = isStandaloneVideosApp,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                isUpdateAvailable = updateUiState.isUpdateAvailable,
                onOpenUpdatePopup = {
                    focusManager.clearFocus()
                    UpdateChecker.openUpdatePopup()
                },
                authState = authState,
                onOpenAccountCard = {
                    focusManager.clearFocus()
                    YouTubeAuthManager.openAccountCard()
                }
            )

            // 2. Horizontal Category Chips Row (Guest: public chips only; Signed In: reveals Home, Subscriptions, History, Watch Later, Liked)
            VideosCategoryChipsRow(
                selectedCategory = selectedCategory,
                isSignedIn = authState.isSignedIn,
                hasCustomSearch = activeSearchQuery.isNotEmpty(),
                onSelectCategory = { category ->
                    focusManager.clearFocus()
                    if (activeSearchQuery.isNotEmpty()) {
                        searchInput = ""
                        activeSearchQuery = ""
                    }
                    if (category != VideoFeedCategory.SUBSCRIPTIONS) {
                        selectedSubscribedChannel = null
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
                                modifier = Modifier.weight(1f)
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
                                        text = "Showing channel uploads",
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
                                    .clickable { selectedSubscribedChannel = null }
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

            // 3. Main Adaptive Feed Content (1 Column on Phone, 2/3/4 Columns on Tablet)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val gridColumns = resolveFeedGridColumns(maxWidth)
                val isTabletGrid = gridColumns > 1

                AnimatedContent(
                    targetState = Triple(
                        "${selectedCategory.name}_${selectedSubscribedChannel?.channelId.orEmpty()}",
                        isLoadingInitial,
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
                            VideosShimmerSkeletonList(gridColumns = gridColumns)
                        }

                        errorState -> {
                            VideosOfflineRetryState(
                                message = feedError ?: "Unable to load videos",
                                onRetry = { loadFeed(forceRefresh = true) }
                            )
                        }

                        else -> {
                            if (isTabletGrid) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(gridColumns),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 8.dp,
                                        bottom = if (activeWatchItem != null && !isWatchSheetExpanded) 96.dp else 24.dp
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("videos_hub_tablet_grid")
                                ) {
                                    itemsIndexed(
                                        items = feedItems,
                                        key = { _, item -> item.videoId }
                                    ) { index, item ->
                                        if (index >= feedItems.size - (gridColumns * 2) && continuationToken != null && !isLoadingMore) {
                                            LaunchedEffect(feedItems.size, continuationToken) {
                                                loadMorePage()
                                            }
                                        }
                                        VidMateVideoCard(
                                            item = item,
                                            onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                            onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                            onOpenInBrowserTab = {
                                                handleOpenInBrowser("https://m.youtube.com/watch?v=${item.videoId}")
                                            },
                                            onCopyLink = {
                                                copyYouTubeLink(context, item.videoId)
                                                onShowStatusNotice("Copied YouTube link to clipboard")
                                            },
                                            onShareVideo = {
                                                shareYouTubeVideo(context, item)
                                            }
                                        )
                                    }

                                    if (isLoadingMore) {
                                        item(span = { GridItemSpan(maxLineSpan) }) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 16.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    color = IceCyan,
                                                    strokeWidth = 2.5.dp,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }

                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        VidTubeAboutVersionFooter()
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(
                                        start = 14.dp,
                                        end = 14.dp,
                                        top = 6.dp,
                                        bottom = if (activeWatchItem != null && !isWatchSheetExpanded) 96.dp else 24.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(18.dp),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("videos_hub_phone_list")
                                ) {
                                    itemsIndexed(
                                        items = feedItems,
                                        key = { _, item -> item.videoId }
                                    ) { index, item ->
                                        if (index >= feedItems.size - 3 && continuationToken != null && !isLoadingMore) {
                                            LaunchedEffect(feedItems.size, continuationToken) {
                                                loadMorePage()
                                            }
                                        }
                                        VidMateVideoCard(
                                            item = item,
                                            onPlayVideo = { startNativeVideoPlayback(item, audioOnly = false) },
                                            onPlayAudioBackground = { startNativeVideoPlayback(item, audioOnly = true) },
                                            onOpenInBrowserTab = {
                                                handleOpenInBrowser("https://m.youtube.com/watch?v=${item.videoId}")
                                            },
                                            onCopyLink = {
                                                copyYouTubeLink(context, item.videoId)
                                                onShowStatusNotice("Copied YouTube link to clipboard")
                                            },
                                            onShareVideo = {
                                                shareYouTubeVideo(context, item)
                                            }
                                        )
                                    }

                                    if (isLoadingMore) {
                                        item {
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

                                    item {
                                        VidTubeAboutVersionFooter()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Persistent Settings / About Version Footer Bar using semantic BravoTheme colors
            VidTubeCompactVersionFooterBar()
        }

        // 4. Zero-Detach Permanent Watch View & Morphing Mini-Player Sheet
        //    (Single BackgroundAwareWebView / AndroidView stays mounted across Fullscreen, Expanded Watch, and Minimized Mini-Player!)
        activeWatchItem?.let { currentVideo ->
            NativeVideoWatchOverlay(
                item = currentVideo,
                isExpanded = isWatchSheetExpanded,
                playerExpandFraction = playerExpandFraction,
                miniDismissFraction = miniDismissFraction,
                coolEcoMode = coolEcoMode,
                isExtractionFailedDrm = isExtractionFailedDrm,
                extractionFailureReason = extractionFailureReason,
                relatedVideos = relatedVideos,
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
                    startNativeVideoPlayback(nextItem, audioOnly = false)
                },
                onPlayRelatedAudioOnly = { nextItem ->
                    startNativeVideoPlayback(nextItem, audioOnly = true)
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
                canSwipePreviousShort = activeShortsIndex > 0,
                onSwipeNextShort = {
                    navigateShortsByDelta(1)
                },
                onSwipePreviousShort = {
                    navigateShortsByDelta(-1)
                }
            )
        }

        // 4b. In-Tree "All Subscribed Channels" Modal Overlay
        AnimatedVisibility(
            visible = isAllChannelsOverlayOpen,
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
            visible = authState.isAccountCardVisible,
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
                    selectedCategory = category
                    loadFeed(category = category, query = "", forceRefresh = true)
                },
                onSignOut = {
                    YouTubeAuthManager.signOut {
                        val fallbackCat = VideoFeedCategory.ALL
                        subscribedChannels = emptyList()
                        selectedSubscribedChannel = null
                        isAllChannelsOverlayOpen = false
                        selectedCategory = fallbackCat
                        loadFeed(category = fallbackCat, query = activeSearchQuery, forceRefresh = true)
                        onShowStatusNotice("Signed out — Browsing in Guest Mode")
                    }
                }
            )
        }

        // 6. Isolated Temporary In-Tree Google Sign-In WebView Overlay (separate from BackgroundAwareWebView)
        AnimatedVisibility(
            visible = authState.isSignInWebViewVisible,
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

        // 7. In-Tree Self-Update Modal Overlay Popup (GPU fadeIn + scaleIn spring animation)
        AnimatedVisibility(
            visible = updateUiState.isPopupVisible,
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
                    UpdateChecker.cancelDownload()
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

@Composable
private fun VideosHubTopBar(
    searchInput: String,
    onSearchInputChanged: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onRefresh: () -> Unit,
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
                    value = searchInput,
                    onValueChange = onSearchInputChanged,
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
    fun StandaloneBrandLogoAndTitle() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Reversed VidTube emblem: transparent-interior crimson-red super-rounded rectangle outline + centered rounded play triangle
            VidTubeLogoMark(
                modifier = Modifier
                    .size(width = 36.dp, height = 26.dp)
                    .testTag("vidtube_header_logo_mark")
            )
            Column {
                Text(
                    text = "VidTube",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        lineHeight = 20.sp
                    ),
                    color = colorScheme.onSurface,
                    modifier = Modifier.testTag("vidtube_header_title")
                )
                Text(
                    text = "PLAY • STREAM • AD-FREE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = colorScheme.primary,
                    modifier = Modifier.testTag("vidtube_header_sublabel")
                )
            }
        }
    }

    @Composable
    fun StandaloneTopBarActionButtons() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

            // Refresh Feed Action Button (34.dp circular button with 8.dp separation)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHigh)
                    .border(1.dp, colorScheme.outlineVariant, CircleShape)
                    .clickable(onClick = onRefresh)
                    .testTag("videos_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh VidTube feed",
                    tint = colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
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
                    StandaloneBrandLogoAndTitle()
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

                if (!isStandaloneVideosApp) {
                    // Refresh Feed Action Button (Browser flavor row placement)
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHigh)
                            .border(1.dp, colorScheme.outlineVariant, CircleShape)
                            .testTag("videos_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh videos feed",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
        VideoFeedCategory.visibleCategories(isSignedIn = isSignedIn)
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .testTag("videos_category_chips_row")
    ) {
        items(
            items = visibleCategories,
            key = { it.name }
        ) { category ->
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
                tonalElevation = if (isSelected) 3.dp else 0.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectCategory(category) }
                    .testTag("videos_chip_${category.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    if (category == VideoFeedCategory.SHORTS) {
                        Icon(
                            imageVector = Icons.Rounded.SmartDisplay,
                            contentDescription = null,
                            tint = if (isSelected) colorScheme.onPrimary else colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = contentColor
                    )
                }
            }
        }
    }
}

/**
 * VidMate-style video card matching modern native video feeds in both Dark Mode and Light Mode:
 * - Rounded (16.dp on feed, 12.dp in tablet Up Next) 16:9 thumbnail with subtle centered translucent circular play icon overlay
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
    thumbnailCornerRadius: Dp = 16.dp
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var showMoreMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(thumbnailCornerRadius))
            .clickable(onClick = onPlayVideo)
            .testTag("video_feed_card_${item.videoId}")
    ) {
        // 16:9 Rounded Thumbnail with Centered Play Overlay, Bottom-Left Views & Bottom-Right Duration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(thumbnailCornerRadius))
                .background(colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(item.thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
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

            // Centered translucent circular play icon overlay
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC000000))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Bottom-left semi-transparent badge showing view count (e.g., "14K views")
            if (item.viewCountText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC000000),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 9.dp)
                ) {
                    Text(
                        text = item.viewCountText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Bottom-right dark pill badge showing video duration, LIVE status, or SHORTS badge
            val isLiveCard = item.isLive || item.durationText.equals("LIVE", ignoreCase = true)
            val badgeLabel = when {
                isLiveCard -> "LIVE"
                item.isShort && (item.durationText.isBlank() || item.durationText.equals("SHORTS", ignoreCase = true)) -> "SHORTS"
                item.isShort -> "SHORTS • ${item.durationText}"
                else -> item.durationText
            }
            if (badgeLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        isLiveCard -> Color(0xFFE60000)
                        item.isShort -> Color(0xD911161F)
                        else -> Color(0xCC000000)
                    },
                    border = if (isLiveCard || item.isShort) {
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                    } else {
                        null
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        if (isLiveCard) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        } else if (item.isShort) {
                            Icon(
                                imageVector = Icons.Rounded.SmartDisplay,
                                contentDescription = null,
                                tint = Color(0xFFFF2B2B),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Below Thumbnail: Channel Avatar, 2-Line Title, Muted Subtitle, Audio Play Icon & More Menu
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        ) {
            // Circular Channel Avatar
            ChannelAvatarBadge(
                avatarUrl = item.channelAvatarUrl,
                channelName = item.channelName,
                sizeDp = 38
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
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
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

            // More (⋮) Menu Button
            Box {
                IconButton(
                    onClick = { showMoreMenu = true },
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

                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false },
                    modifier = Modifier
                        .background(colorScheme.surfaceContainer)
                        .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text("Play Video (Ad-Free)", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colorScheme.primary)
                        },
                        onClick = {
                            showMoreMenu = false
                            onPlayVideo()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Play Audio in Background", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Headphones, contentDescription = null, tint = colorScheme.secondary)
                        },
                        onClick = {
                            showMoreMenu = false
                            onPlayAudioBackground()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Open in Browser Tab", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, tint = colorScheme.onSurfaceVariant)
                        },
                        onClick = {
                            showMoreMenu = false
                            onOpenInBrowserTab()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Copy YouTube Link", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = colorScheme.onSurfaceVariant)
                        },
                        onClick = {
                            showMoreMenu = false
                            onCopyLink()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Share Video", color = colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = colorScheme.onSurfaceVariant)
                        },
                        onClick = {
                            showMoreMenu = false
                            onShareVideo()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelAvatarBadge(
    avatarUrl: String,
    channelName: String,
    sizeDp: Int
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val initial = channelName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Y"

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(colorScheme.surfaceVariant)
            .border(1.dp, colorScheme.outlineVariant, CircleShape)
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            ),
            color = colorScheme.primary
        )
        if (avatarUrl.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = channelName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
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
    playerExpandFraction: Animatable<Float, *>,
    miniDismissFraction: Animatable<Float, *>,
    coolEcoMode: Boolean,
    isExtractionFailedDrm: Boolean,
    extractionFailureReason: String,
    relatedVideos: List<VideoFeedItem>,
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
    onClearCommentPostNotice: () -> Unit,
    onMinimizeToMiniPlayer: () -> Unit,
    onExpandFromMiniPlayer: () -> Unit,
    onClosePlayer: () -> Unit,
    onSelectRelatedVideo: (VideoFeedItem) -> Unit,
    onPlayRelatedAudioOnly: (VideoFeedItem) -> Unit,
    onOpenInBrowserTab: (videoId: String) -> Unit,
    onCopyLink: (videoId: String) -> Unit,
    onShareVideo: (VideoFeedItem) -> Unit,
    canSwipePreviousShort: Boolean = false,
    onSwipeNextShort: () -> Unit = {},
    onSwipePreviousShort: () -> Unit = {}
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isTablet = configuration.smallestScreenWidthDp >= 600
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val colorScheme = MaterialTheme.colorScheme
    val playerState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
    var showGuestLikePrompt by remember(item.videoId, authState.isSignedIn) { mutableStateOf(false) }

    BackHandler(enabled = playerState.isFullscreen) {
        NativeYouTubePlayerEngine.setFullscreen(false)
    }

    val expandFraction = playerExpandFraction.value.coerceIn(0f, 1f)
    val dismissProgress = miniDismissFraction.value.coerceIn(0f, 1f)
    val isFullyMinimized = !playerState.isFullscreen && expandFraction <= 0.02f
    val isShortsPlayerMode = (playerState.playerMode == PlayerMode.SHORTS || item.isShort) && !playerState.isAudioOnlyMode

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
            !isShortsPlayerMode &&
            containerWidth >= 840.dp &&
            containerWidth > containerHeight &&
            !playerState.isFullscreen
        val isTabletPortraitWatch = isTablet &&
            !isShortsPlayerMode &&
            !isTabletTwoColumnWatch &&
            !playerState.isFullscreen

        // Vertical 9:16 Shorts viewport dimensions:
        // - Phone: full-screen edge-to-edge 9:16 vertical viewport (containerWidth x containerHeight)
        // - Tablet: centered 9:16 vertical theater frame resting on a deep obsidian #0B0E14 backdrop
        val shortsTheaterHeight = if (isTablet) {
            (containerHeight - 24.dp).coerceAtLeast(320.dp)
        } else {
            containerHeight
        }
        val shortsTheaterWidth = if (isTablet) {
            minOf((containerWidth - 32.dp).coerceAtLeast(240.dp), shortsTheaterHeight * (9f / 16f))
        } else {
            containerWidth
        }
        val shortsTheaterLeftX = if (isTablet) {
            ((containerWidth - shortsTheaterWidth) / 2f).coerceAtLeast(0.dp)
        } else {
            0.dp
        }
        val shortsTheaterTopY = if (isTablet) {
            ((containerHeight - shortsTheaterHeight) / 2f).coerceAtLeast(0.dp)
        } else {
            0.dp
        }

        val leftColumnWidth = if (isTabletTwoColumnWatch) {
            containerWidth * 0.65f
        } else {
            containerWidth
        }
        val expandedPlayerWidth = if (isShortsPlayerMode) {
            shortsTheaterWidth
        } else {
            leftColumnWidth
        }
        val expandedPlayerHeight = when {
            isShortsPlayerMode -> shortsTheaterHeight
            isTabletTwoColumnWatch -> minOf(leftColumnWidth * (9f / 16f), containerHeight * 0.68f)
            isTabletPortraitWatch -> minOf(containerWidth * (9f / 16f), containerHeight * 0.42f)
            else -> containerWidth * (9f / 16f)
        }
        val expandedPlayerLeftX = if (isShortsPlayerMode) shortsTheaterLeftX else 0.dp
        val expandedPlayerTopY = if (isShortsPlayerMode) shortsTheaterTopY else 0.dp

        // Tablet docked mini-player anchors in the bottom-end (bottom-right) corner with widthIn(max = 400.dp) and 16.dp margin
        val miniBarBottomMargin = if (isTablet) 16.dp else 38.dp
        val miniBarHeight = 66.dp
        val miniPlayerVideoWidth = 96.dp
        val miniPlayerVideoHeight = 54.dp
        val miniBarWidth = if (isTablet) {
            minOf(400.dp, (containerWidth - 32.dp).coerceAtLeast(240.dp))
        } else {
            (containerWidth - 24.dp).coerceAtLeast(200.dp)
        }
        val miniBarLeftX = if (isTablet) {
            (containerWidth - miniBarWidth - 16.dp).coerceAtLeast(16.dp)
        } else {
            12.dp
        }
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

        val headerSwipeModifier = Modifier.pointerInput(Unit) {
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorScheme.surface)
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .then(headerSwipeModifier)
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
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
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Compact 32.dp Circular Minimize & Close Buttons with 8.dp separation (zero overlapping borders)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Minimize to Mini-Player Button (32.dp diameter, 18.dp icon)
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

                        // Close Player Button (32.dp diameter, 16.dp icon)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceVariant)
                                .border(1.dp, colorScheme.outline, CircleShape)
                                .clickable(onClick = onClosePlayer)
                                .testTag("watch_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close player",
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Channel Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ChannelAvatarBadge(
                        avatarUrl = item.channelAvatarUrl,
                        channelName = item.channelName,
                        sizeDp = 34
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.channelName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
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

        // Layer 0 (Watch Backdrop + Watch Content Below / Beside Player):
        // Smoothly fades and translates on the GPU via graphicsLayer as playerExpandFraction moves between 1f and 0f.
        if (!playerState.isFullscreen && expandFraction > 0.01f) {
            val contentAlpha = ((expandFraction - 0.14f) / 0.86f).coerceIn(0f, 1f)
            val contentTranslationYPx = (1f - expandFraction) * maxVerticalDragPx

            // Subtle backdrop reveal of the home feed behind the watch sheet during swipe-down
            // (In Shorts mode, deep obsidian #0B0E14 theater backdrop)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = expandFraction }
                    .background(if (isShortsPlayerMode) Color(0xFF0B0E14) else colorScheme.background)
                    .clickable(
                        enabled = expandFraction > 0.5f,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* consume background taps while expanded */ }
            )

            if (isShortsPlayerMode) {
                // Dedicated vertical Shorts mode uses the full-screen / 9:16 theater viewport in Layer 1
                // and VidTubeShortsHudOverlay in Layer 1b (no 16:9 Up Next metadata sheet underneath).
            } else if (isTabletTwoColumnWatch) {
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
                    // Top Video Player Slot placeholder + Independently Scrollable Details & Comments below
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .fillMaxHeight()
                    ) {
                        // Top Video Player Slot reserving exact space for Layer 1's permanent player container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(expandedPlayerHeight)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        alpha = if (isCommentsPanelOpen) 0f else 1f
                                    }
                            ) {
                                item {
                                    WatchMetadataAndActionsCard()
                                }
                                item {
                                    VidTubeCommentsPreviewCard(
                                        commentsState = commentsState,
                                        authState = authState,
                                        onOpenCommentsPanel = onOpenCommentsPanel,
                                        onOpenComposerInPanel = onOpenCommentsPanelWithComposer
                                    )
                                }
                                item {
                                    VidTubeAboutVersionFooter()
                                }
                            }

                            // In-Tree Compose Comments Panel expanding smoothly inside the left column below the player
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
                                    modifier = Modifier.fillMaxSize()
                                )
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
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .weight(0.35f)
                            .fillMaxHeight()
                            .testTag("videos_watch_tablet_up_next_column")
                    ) {
                        item {
                            Text(
                                text = "UP NEXT (AD-FREE)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                color = colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            )
                        }

                        if (isLoadingRelated && relatedVideos.isEmpty()) {
                            items(4) {
                                VideoCardShimmerItem()
                            }
                        } else {
                            items(
                                items = relatedVideos,
                                key = { "tablet_related_${it.videoId}" }
                            ) { nextVideo ->
                                VidMateVideoCard(
                                    item = nextVideo,
                                    onPlayVideo = { onSelectRelatedVideo(nextVideo) },
                                    onPlayAudioBackground = { onPlayRelatedAudioOnly(nextVideo) },
                                    onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                    onCopyLink = { onCopyLink(nextVideo.videoId) },
                                    onShareVideo = { onShareVideo(nextVideo) },
                                    thumbnailCornerRadius = 12.dp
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
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        // Scrollable Watch Metadata, Comments Preview & "Up Next" List (2-column grid on Tablet Portrait, 1-column on Phone)
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = if (isCommentsPanelOpen) 0f else 1f
                                }
                        ) {
                            item {
                                WatchMetadataAndActionsCard()

                                Spacer(modifier = Modifier.height(12.dp))

                                // Sleek Comments Preview Card below video title/channel info (above "Up Next")
                                VidTubeCommentsPreviewCard(
                                    commentsState = commentsState,
                                    authState = authState,
                                    onOpenCommentsPanel = onOpenCommentsPanel,
                                    onOpenComposerInPanel = onOpenCommentsPanelWithComposer
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "UP NEXT (AD-FREE)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }

                            if (isLoadingRelated && relatedVideos.isEmpty()) {
                                if (isTabletPortraitWatch) {
                                    items(2) {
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
                                    items(3) {
                                        VideoCardShimmerItem()
                                    }
                                }
                            } else if (isTabletPortraitWatch) {
                                val relatedPairs = relatedVideos.chunked(2)
                                itemsIndexed(
                                    items = relatedPairs,
                                    key = { idx, pair -> "tablet_portrait_related_row_${idx}_${pair.first().videoId}" }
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
                                                    onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                                    onCopyLink = { onCopyLink(nextVideo.videoId) },
                                                    onShareVideo = { onShareVideo(nextVideo) },
                                                    thumbnailCornerRadius = 12.dp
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
                                    key = { "related_${it.videoId}" }
                                ) { nextVideo ->
                                    VidMateVideoCard(
                                        item = nextVideo,
                                        onPlayVideo = { onSelectRelatedVideo(nextVideo) },
                                        onPlayAudioBackground = { onPlayRelatedAudioOnly(nextVideo) },
                                        onOpenInBrowserTab = { onOpenInBrowserTab(nextVideo.videoId) },
                                        onCopyLink = { onCopyLink(nextVideo.videoId) },
                                        onShareVideo = { onShareVideo(nextVideo) }
                                    )
                                }
                            }

                            item {
                                VidTubeAboutVersionFooter()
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
        val expandedPlayerWidthPx = with(density) { expandedPlayerWidth.toPx().coerceAtLeast(1f) }
        val expandedPlayerHeightPx = with(density) { expandedPlayerHeight.toPx().coerceAtLeast(1f) }
        val miniVideoWidthPx = with(density) { miniPlayerVideoWidth.toPx().coerceAtLeast(1f) }
        val miniVideoHeightPx = with(density) { miniPlayerVideoHeight.toPx().coerceAtLeast(1f) }
        val miniOffsetXPx = with(density) { (miniBarLeftX + 6.dp).toPx() }
        val miniOffsetYPx = with(density) { (miniBarTopY + 6.dp).toPx() }
        val expandedLeftXPx = with(density) { expandedPlayerLeftX.toPx() }
        val expandedTopYPx = with(density) { expandedPlayerTopY.toPx() }

        val targetScaleX = (miniVideoWidthPx / expandedPlayerWidthPx).coerceIn(0.05f, 1f)
        val targetScaleY = (miniVideoHeightPx / expandedPlayerHeightPx).coerceIn(0.05f, 1f)
        val currentScaleX = if (isFullyMinimized) 0.01f else 1f + (targetScaleX - 1f) * miniProgress
        val currentScaleY = if (isFullyMinimized) 0.01f else 1f + (targetScaleY - 1f) * miniProgress
        val currentTranslationX = expandedLeftXPx + (miniOffsetXPx - expandedLeftXPx) * miniProgress
        val currentTranslationY = expandedTopYPx + ((miniOffsetYPx - expandedTopYPx) * miniProgress) + (dismissProgress * dismissSlidePx)
        val expandedCorner = if (isShortsPlayerMode && isTablet) 16.dp else 0.dp
        val playerCornerRadius = lerp(expandedCorner, 11.dp, miniProgress)
        val liveVideoAlpha = if (isFullyMinimized) {
            0f
        } else {
            (((expandFraction - 0.02f) / 0.16f).coerceIn(0f, 1f) * (1f - dismissProgress)).coerceIn(0f, 1f)
        }

        val playerBoxModifier = if (playerState.isFullscreen) {
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0B0E14))
        } else {
            Modifier
                .size(width = expandedPlayerWidth, height = expandedPlayerHeight)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    scaleX = currentScaleX
                    scaleY = currentScaleY
                    translationX = currentTranslationX
                    translationY = currentTranslationY
                    alpha = liveVideoAlpha
                    shape = RoundedCornerShape(playerCornerRadius)
                    clip = true
                }
                .background(Color(0xFF0B0E14))
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = playerBoxModifier
        ) {
            BravoNativeYouTubePlayer(
                tabId = VIDEOS_HUB_VIRTUAL_TAB_ID,
                coolEcoMode = coolEcoMode,
                onSwitchToWebPlayer = { vid ->
                    onOpenInBrowserTab(vid)
                },
                modifier = Modifier.fillMaxSize(),
                isCompactMiniMode = !playerState.isFullscreen && expandFraction < 0.72f,
                isFullyMinimized = isFullyMinimized,
                onPortraitVerticalDragDelta = { deltaPx ->
                    handleVerticalDragDelta(deltaPx)
                },
                onPortraitVerticalDragEnd = { velocityY ->
                    handleVerticalDragEnd(velocityY)
                },
                onCompactMiniPlayerTap = {
                    onExpandFromMiniPlayer()
                }
            )
        }

        // Layer 1b (Dedicated Ad-Free Vertical Shorts HUD + In-Tree Comments Bottom Sheet):
        if (isShortsPlayerMode && !playerState.isFullscreen && !isFullyMinimized && expandFraction > 0.45f) {
            val shortsHudAlpha = ((expandFraction - 0.45f) / 0.55f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .offset(x = expandedPlayerLeftX, y = expandedPlayerTopY)
                    .size(width = expandedPlayerWidth, height = expandedPlayerHeight)
                    .graphicsLayer { alpha = shortsHudAlpha }
                    .clip(RoundedCornerShape(expandedCorner))
                    .testTag("vidtube_shorts_player_hud")
            ) {
                if (!playerState.isInTreeMenuOpen) {
                    VidTubeShortsHudOverlay(
                        item = item,
                        playerState = playerState,
                        authState = authState,
                        commentsState = commentsState,
                        isTablet = isTablet,
                        showGuestLikePrompt = showGuestLikePrompt,
                        onToggleGuestLikePrompt = { showGuestLikePrompt = !showGuestLikePrompt },
                        onDismissGuestLikePrompt = { showGuestLikePrompt = false },
                        onStartSignIn = onStartSignIn,
                        onToggleVideoLike = onToggleVideoLike,
                        onOpenCommentsPanel = onOpenCommentsPanel,
                        onBackOrMinimize = onMinimizeToMiniPlayer,
                        onMinimizeWithBackgroundAudio = {
                            onMinimizeToMiniPlayer()
                        },
                        canSwipePreviousShort = canSwipePreviousShort,
                        onSwipeNextShort = onSwipeNextShort,
                        onSwipePreviousShort = onSwipePreviousShort
                    )
                }

                // In-Tree Comments Bottom Sheet over the Shorts Player (constrained to max 460.dp width on tablets
                // while the Short continues playing smoothly behind it!)
                AnimatedVisibility(
                    visible = isCommentsPanelOpen,
                    enter = slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.86f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        initialOffsetY = { it }
                    ) + fadeIn(tween(180, easing = FastOutSlowInEasing)),
                    exit = slideOutVertically(
                        animationSpec = tween(150, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(tween(140)),
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(14f)
                ) {
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.52f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                onCloseCommentsPanel()
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (isTablet) 460.dp else 600.dp)
                                .fillMaxHeight(0.68f)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { /* consume inside sheet */ }
                                .testTag("shorts_in_tree_comments_sheet")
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
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // Layer 2 (Thumbnail-Only Rounded Mini-Player Card — Zero Live Video Behind Mini-Player):
        // Renders as a single cleanly clipped elevated card (RoundedCornerShape(16.dp), Modifier.clip(RoundedCornerShape(16.dp))).
        // Inside the left slot (Modifier.padding(6.dp)), renders ONLY the current video's 16:9 thumbnail (96.dp x 54.dp)
        // clipped with Modifier.clip(RoundedCornerShape(11.dp)) over an obsidian #0B0E14 placeholder.
        // Includes an inset 2.dp playback progress bar strictly inside the bottom edge of the clipped card.
        if (!playerState.isFullscreen && expandFraction < 0.98f) {
            val miniCardAlpha = (miniProgress * (1f - dismissProgress)).coerceIn(0f, 1f)
            val miniMetadataAlpha = (((miniProgress - 0.16f) / 0.84f) * (1f - dismissProgress)).coerceIn(0f, 1f)
            val currentCardX = lerp(expandedPlayerLeftX, miniBarLeftX, miniProgress)
            val currentCardY = lerp(expandedPlayerTopY, miniBarTopY, miniProgress)
            val currentCardWidth = lerp(expandedPlayerWidth, miniBarWidth, miniProgress)
            val currentCardHeight = lerp(expandedPlayerHeight, miniBarHeight, miniProgress)
            val currentCardCorner = lerp(expandedCorner, 16.dp, miniProgress)
            val resolvedMiniThumbUrl = if (item.videoId.isNotBlank()) {
                item.thumbnailUrl.ifBlank { "https://i.ytimg.com/vi/${item.videoId}/hqdefault.jpg" }
            } else {
                item.thumbnailUrl
            }
            val isLiveInMiniPlayer = playerState.isLive || item.isLive || item.durationText.equals("LIVE", ignoreCase = true)
            val playbackProgressFraction = if (isLiveInMiniPlayer) {
                1f
            } else if (playerState.durationMs > 0L) {
                (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }

            Surface(
                shape = RoundedCornerShape(currentCardCorner),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .offset(x = currentCardX, y = currentCardY)
                    .size(width = currentCardWidth, height = currentCardHeight)
                    .graphicsLayer {
                        alpha = miniCardAlpha
                        translationY = dismissProgress * dismissSlidePx
                    }
                    .clip(RoundedCornerShape(currentCardCorner))
                    .then(headerSwipeModifier)
                    .clickable(enabled = expandFraction < 0.5f) {
                        onExpandFromMiniPlayer()
                    }
                    .testTag("videos_mini_player_bar")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 6.dp, top = 6.dp, bottom = 6.dp, end = 10.dp)
                    ) {
                        // Left 16:9 Thumbnail-Only Slot (strict 96.dp x 54.dp, clipped to 11.dp rounded corners):
                        // Solid Obsidian #0B0E14 placeholder + Coil AsyncImage thumbnail with ContentScale.Crop.
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = miniPlayerVideoWidth, height = miniPlayerVideoHeight)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0xFF0B0E14))
                                .testTag("mini_player_thumbnail_slot")
                        ) {
                            VidTubeLogoMark(
                                modifier = Modifier.size(width = 28.dp, height = 20.dp)
                            )
                            if (resolvedMiniThumbUrl.isNotBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(resolvedMiniThumbUrl)
                                        .crossfade(true)
                                        .allowHardware(false)
                                        .build(),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(11.dp))
                                )
                            }
                            if (playerState.isAudioOnlyMode) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xB80B0E14))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Background Audio Active",
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer { alpha = miniMetadataAlpha }
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isLiveInMiniPlayer) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFE60000),
                                            modifier = Modifier.testTag("mini_player_live_badge")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.White)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "LIVE",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.sp
                                                    ),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (playerState.isAudioOnlyMode) {
                                            "${item.channelName} • Background Audio"
                                        } else {
                                            item.channelName
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (playerState.isAudioOnlyMode) {
                                            colorScheme.primary
                                        } else {
                                            colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Play/Pause & Close buttons with generous 36.dp tap targets
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isBuffering = playerState.isBuffering || playerState.isExtracting
                                if (isBuffering) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = colorScheme.primary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.surfaceVariant)
                                            .border(1.dp, colorScheme.outlineVariant, CircleShape)
                                            .clickable {
                                                NativeYouTubePlayerEngine.togglePlayPause()
                                            }
                                            .testTag("mini_player_play_pause_button")
                                    ) {
                                        Icon(
                                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                                            tint = colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.surfaceVariant)
                                        .border(1.dp, colorScheme.outlineVariant, CircleShape)
                                        .clickable(onClick = onClosePlayer)
                                        .testTag("mini_player_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close mini-player",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Inset 2.dp playback progress bar strictly inside the bottom edge of the clipped mini-player card
                    // (Solid subtle crimson indicator when playing a LIVE stream)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(colorScheme.outlineVariant.copy(alpha = 0.35f))
                    ) {
                        if (playbackProgressFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(playbackProgressFraction)
                                    .background(if (isLiveInMiniPlayer) Color(0xFFE60000) else colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Ad-Free Vertical Shorts HUD Overlay (`VidTubeShortsHudOverlay`):
 * - Crisp vertical swipe-up (next Short) and swipe-down (previous Short) gestures (`pointerInput(Unit)` with `rememberUpdatedState`)
 * - Single-tap Play/Pause toggle with a brief centered frosted play/pause fade indicator
 * - Top bar: Top-left Back button, compact `AD-FREE` badge, and top-right compact Quality (`360p`/manual lock) and CC (Subtitles) pills (`Color(0xCC11161F)` + `Color.White`) opening the existing in-tree pickers
 * - Right vertical action rail (Bottom-End): Like button + live count, Comments button + count, Mute/Unmute toggle, and Background Audio / Minimize button
 * - Bottom-left metadata (channel avatar + channel name + 2-line video title over a subtle bottom dark scrim gradient) + slim `2.5.dp` bottom-edge precision scrubber with scrub-preview bubble
 */
@Composable
private fun VidTubeShortsHudOverlay(
    item: VideoFeedItem,
    playerState: com.example.ui.components.NativePlayerUiState,
    authState: YouTubeAuthState,
    commentsState: VideoCommentsUiState,
    isTablet: Boolean,
    showGuestLikePrompt: Boolean,
    onToggleGuestLikePrompt: () -> Unit,
    onDismissGuestLikePrompt: () -> Unit,
    onStartSignIn: () -> Unit,
    onToggleVideoLike: () -> Unit,
    onOpenCommentsPanel: () -> Unit,
    onBackOrMinimize: () -> Unit,
    onMinimizeWithBackgroundAudio: () -> Unit,
    canSwipePreviousShort: Boolean,
    onSwipeNextShort: () -> Unit,
    onSwipePreviousShort: () -> Unit
) {
    val density = LocalDensity.current
    val frostedPillFill = Color(0xCC11161F)
    val frostedPillBorder = Color.White.copy(alpha = 0.22f)
    val activeEmerald = Color(0xFF10B981)
    val crimsonPrimary = Color(0xFFE60000)

    var showTapPlayPauseIndicator by remember { mutableStateOf(false) }
    var tapIndicatorTick by remember { mutableLongStateOf(0L) }
    var isScrubbingShort by remember { mutableStateOf(false) }
    var shortScrubFraction by remember { mutableFloatStateOf(0f) }
    var shortScrubberWidthPx by remember { mutableIntStateOf(0) }
    var shortBubbleWidthPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(tapIndicatorTick) {
        if (tapIndicatorTick > 0L) {
            showTapPlayPauseIndicator = true
            delay(550L)
            showTapPlayPauseIndicator = false
        }
    }

    val currentCanSwipePrev by rememberUpdatedState(canSwipePreviousShort)
    val currentOnSwipeNext by rememberUpdatedState(onSwipeNextShort)
    val currentOnSwipePrev by rememberUpdatedState(onSwipePreviousShort)
    val currentOnMinimize by rememberUpdatedState(onBackOrMinimize)
    val currentIsScrubbing by rememberUpdatedState(isScrubbingShort)
    val swipeThresholdPx = with(density) { 64.dp.toPx() }

    val shortsVerticalSwipeModifier = Modifier.pointerInput(Unit) {
        val velocityTracker = VelocityTracker()
        var totalDragY = 0f
        var isDragging = false
        var lastVelY = 0f
        try {
            detectVerticalDragGestures(
                onDragStart = {
                    if (currentIsScrubbing) return@detectVerticalDragGestures
                    velocityTracker.resetTracking()
                    totalDragY = 0f
                    lastVelY = 0f
                    isDragging = true
                },
                onVerticalDrag = { change, dragAmount ->
                    if (!isDragging || currentIsScrubbing) return@detectVerticalDragGestures
                    change.consume()
                    totalDragY += dragAmount
                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                    val tracked = velocityTracker.calculateVelocity().y
                    if (tracked.isFinite()) {
                        lastVelY = tracked
                    }
                },
                onDragEnd = {
                    if (isDragging) {
                        isDragging = false
                        val velY = velocityTracker.calculateVelocity().y.takeIf { it.isFinite() && kotlin.math.abs(it) > 1f } ?: lastVelY
                        when {
                            totalDragY < -swipeThresholdPx || velY < -520f -> {
                                currentOnSwipeNext()
                            }
                            totalDragY > swipeThresholdPx || velY > 520f -> {
                                if (currentCanSwipePrev) {
                                    currentOnSwipePrev()
                                } else if (totalDragY > swipeThresholdPx * 1.35f) {
                                    currentOnMinimize()
                                } else {
                                    currentOnSwipePrev()
                                }
                            }
                        }
                    }
                },
                onDragCancel = {
                    isDragging = false
                    totalDragY = 0f
                }
            )
        } finally {
            isDragging = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(shortsVerticalSwipeModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                NativeYouTubePlayerEngine.togglePlayPause()
                tapIndicatorTick = SystemClock.uptimeMillis()
            }
    ) {
        // Subtle Top & Bottom Dark Scrim Gradients so white HUD controls & metadata stay legible on bright vertical frames
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.68f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                    )
                )
        )

        // Brief Centered Frosted Play/Pause Fade Indicator on Single Tap
        AnimatedVisibility(
            visible = showTapPlayPauseIndicator || (!playerState.isPlaying && playerState.isVideoReadyForDisplay),
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.85f, animationSpec = tween(140)),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 1.08f, animationSpec = tween(180)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = frostedPillFill,
                border = BorderStroke(1.dp, frostedPillBorder),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause Short" else "Play Short",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // Top Bar: Top-Left Back Button + AD-FREE badge, Top-Right Quality & CC (Subtitles) pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .then(if (!isTablet) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = frostedPillFill,
                    border = BorderStroke(1.dp, frostedPillBorder),
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackOrMinimize)
                        .testTag("shorts_hud_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back from Shorts",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = activeEmerald,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "AD-FREE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // CC (Subtitles) pill opening in-tree Subtitles picker
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (playerState.captionsEnabled) activeEmerald else frostedPillFill,
                    border = BorderStroke(1.dp, frostedPillBorder),
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            if (!playerState.captionsEnabled &&
                                playerState.isVideoReadyForDisplay &&
                                playerState.availableCaptionTracks.isEmpty()
                            ) {
                                NativeYouTubePlayerEngine.requestInTreeMenu(InTreePlayerMenu.SUBTITLES)
                            }
                            NativeYouTubePlayerEngine.toggleCaptions()
                        }
                        .testTag("shorts_hud_cc_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Icon(
                            imageVector = if (playerState.captionsEnabled) {
                                Icons.Rounded.ClosedCaption
                            } else {
                                Icons.Rounded.ClosedCaptionDisabled
                            },
                            contentDescription = "Subtitles",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "CC",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                // Quality pill opening in-tree Quality picker
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = frostedPillFill,
                    border = BorderStroke(1.dp, frostedPillBorder),
                    modifier = Modifier
                        .height(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            NativeYouTubePlayerEngine.requestInTreeMenu(InTreePlayerMenu.QUALITY)
                        }
                        .testTag("shorts_hud_quality_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HighQuality,
                            contentDescription = "Short Quality",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = playerState.resolvedQualityBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Right Vertical Action Rail (Bottom-End): Like, Comments, Mute/Unmute, Background Audio / Minimize
        val isLiked = commentsState.videoLikeStatus == VideoLikeStatus.LIKE
        val likeLabel = commentsState.videoLikeCountText.ifBlank { if (isLiked) "Liked" else "Like" }
        val commentsLabel = commentsState.totalCountText.ifBlank { "Comments" }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .then(if (!isTablet) Modifier.navigationBarsPadding() else Modifier)
                .padding(end = 12.dp, bottom = 36.dp)
        ) {
            // 1. Like Action
            ShortsRailActionItem(
                icon = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                label = likeLabel,
                isActive = isLiked,
                activeColor = crimsonPrimary,
                testTag = "shorts_hud_like_button",
                onClick = {
                    if (authState.isSignedIn) {
                        onDismissGuestLikePrompt()
                        onToggleVideoLike()
                    } else {
                        onToggleGuestLikePrompt()
                    }
                }
            )

            // 2. Comments Action (opens in-tree bottom sheet while Short keeps playing)
            ShortsRailActionItem(
                icon = Icons.AutoMirrored.Rounded.Comment,
                label = commentsLabel,
                isActive = false,
                testTag = "shorts_hud_comments_button",
                onClick = onOpenCommentsPanel
            )

            // 3. Mute / Unmute Toggle
            ShortsRailActionItem(
                icon = if (playerState.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                label = if (playerState.isMuted) "Muted" else "Sound",
                isActive = playerState.isMuted,
                activeColor = Color(0xFF3B82F6),
                testTag = "shorts_hud_mute_button",
                onClick = {
                    NativeYouTubePlayerEngine.toggleMute()
                }
            )

            // 4. Background Audio / Minimize into docked thumbnail-only mini-player
            ShortsRailActionItem(
                icon = Icons.Rounded.Headphones,
                label = "Mini",
                isActive = false,
                testTag = "shorts_hud_minimize_audio_button",
                onClick = onMinimizeWithBackgroundAudio
            )
        }

        // Bottom-Left Metadata (Channel Avatar + Channel Name + 2-Line Video Title + Guest Like Prompt)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .then(if (!isTablet) Modifier.navigationBarsPadding() else Modifier)
                .padding(start = 14.dp, end = 78.dp, bottom = 30.dp)
        ) {
            AnimatedVisibility(visible = showGuestLikePrompt && !authState.isSignedIn) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = frostedPillFill,
                    border = BorderStroke(1.dp, crimsonPrimary.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("shorts_like_guest_signin_prompt")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Sign in to like Shorts",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White
                        )
                        Surface(
                            shape = CircleShape,
                            color = crimsonPrimary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    onDismissGuestLikePrompt()
                                    onStartSignIn()
                                }
                        ) {
                            Text(
                                text = "Sign In",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ChannelAvatarBadge(
                    avatarUrl = item.channelAvatarUrl,
                    channelName = item.channelName,
                    sizeDp = 32
                )
                Text(
                    text = item.channelName.ifBlank { "YouTube Creator" },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = crimsonPrimary.copy(alpha = 0.90f)
                ) {
                    Text(
                        text = "SHORTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Slim 2.5.dp Bottom-Edge Precision Scrubber with Floating Scrub-Preview Bubble
        val shortDurationMs = playerState.durationMs.coerceAtLeast(1L)
        val shortPosMs = if (isScrubbingShort) {
            (shortScrubFraction * shortDurationMs).toLong()
        } else {
            playerState.positionMs.coerceIn(0L, shortDurationMs)
        }
        val activeShortFraction = (shortPosMs.toFloat() / shortDurationMs.toFloat()).coerceIn(0f, 1f)
        val currentShortDurationMsState by rememberUpdatedState(shortDurationMs)

        Box(
            contentAlignment = Alignment.BottomStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .align(Alignment.BottomCenter)
                .then(if (!isTablet) Modifier.navigationBarsPadding() else Modifier)
                .onSizeChanged { shortScrubberWidthPx = it.width }
                .testTag("shorts_hud_bottom_scrubber")
        ) {
            if (isScrubbingShort && shortScrubberWidthPx > 0) {
                val thumbX = activeShortFraction * shortScrubberWidthPx.toFloat()
                val maxBubbleX = (shortScrubberWidthPx - shortBubbleWidthPx).coerceAtLeast(0)
                val clampedX = (thumbX - (shortBubbleWidthPx / 2f)).toInt().coerceIn(0, maxBubbleX)
                val bubbleOffsetY = -with(density) { 26.dp.roundToPx() }

                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = frostedPillFill,
                    border = BorderStroke(1.dp, crimsonPrimary.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .onSizeChanged { shortBubbleWidthPx = it.width }
                        .offset { IntOffset(x = clampedX, y = bubbleOffsetY) }
                        .testTag("shorts_hud_scrub_preview_bubble")
                ) {
                    Text(
                        text = "${formatShortTimeMs(shortPosMs)} / ${formatShortTimeMs(shortDurationMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            val widthPx = size.width.toFloat().coerceAtLeast(1f)
                            var fraction = (down.position.x / widthPx).coerceIn(0f, 1f)
                            isScrubbingShort = true
                            shortScrubFraction = fraction
                            try {
                                var pointerId = down.id
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == pointerId }
                                        ?: event.changes.firstOrNull()
                                        ?: break
                                    pointerId = change.id
                                    change.consume()
                                    if (!change.pressed) break
                                    fraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                                    shortScrubFraction = fraction
                                }
                            } finally {
                                isScrubbingShort = false
                                val targetMs = (fraction.coerceIn(0f, 1f) * currentShortDurationMsState).toLong()
                                NativeYouTubePlayerEngine.seekToMs(targetMs)
                            }
                        }
                    }
            ) {
                val trackH = if (isScrubbingShort) 5.dp.toPx() else 2.5.dp.toPx()
                val topY = size.height - trackH
                val totalW = size.width.coerceAtLeast(1f)
                drawRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(0f, topY),
                    size = Size(totalW, trackH)
                )
                val fillW = (totalW * activeShortFraction).coerceIn(0f, totalW)
                if (fillW > 0f) {
                    drawRect(
                        color = crimsonPrimary,
                        topLeft = Offset(0f, topY),
                        size = Size(fillW, trackH)
                    )
                }
                if (isScrubbingShort) {
                    val thumbR = 6.dp.toPx()
                    drawCircle(
                        color = Color.White,
                        radius = thumbR,
                        center = Offset(fillW.coerceIn(thumbR, (totalW - thumbR).coerceAtLeast(thumbR)), topY + trackH / 2f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortsRailActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color = Color(0xFFE60000),
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isActive) activeColor else Color(0xCC11161F),
            border = BorderStroke(
                1.dp,
                if (isActive) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f)
            ),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

private fun formatShortTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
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
private fun VideosShimmerSkeletonList(gridColumns: Int) {
    if (gridColumns > 1) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(gridColumns * 3) {
                VideoCardShimmerItem()
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(4) {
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
            repeatMode = RepeatMode.Reverse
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
    onRetry: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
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
private fun VidTubeAboutVersionFooter(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val versionLabel = "VidTube v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp)
            .testTag("vidtube_about_version_footer")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VidTubeLogoMark(
                    modifier = Modifier.size(width = 22.dp, height = 16.dp)
                )
                Text(
                    text = versionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = colorScheme.onSurface
                )
            }
            Text(
                text = "AD-FREE • MAX AUDIO",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = colorScheme.primary
            )
        }
    }
}

@Composable
private fun VidTubeCompactVersionFooterBar() {
    val colorScheme = MaterialTheme.colorScheme
    val versionLabel = "VidTube v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.surface)
            .navigationBarsPadding()
            .testTag("vidtube_compact_version_bar")
    ) {
        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = versionLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp
                ),
                color = colorScheme.onSurfaceVariant
            )
        }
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
    val crimsonPrimary = Color(0xFFE60000)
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
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = onCancelDownload,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vidtube_update_cancel_download_button")
                            ) {
                                Text(
                                    text = "Cancel",
                                    color = colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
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
