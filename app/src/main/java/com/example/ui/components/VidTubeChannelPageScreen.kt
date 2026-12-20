package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.MainActivity
import com.example.browser.ChannelHeaderInfo
import com.example.browser.ChannelPageTab
import com.example.browser.ChannelPlaylistItem
import com.example.browser.ChannelSortOption
import com.example.browser.ChannelTarget
import com.example.browser.VideoFeedItem
import com.example.browser.YouTubeAuthState
import com.example.browser.YouTubeChannelRepository
import com.example.ui.screens.VidMateVideoCard
import com.example.ui.screens.resolveFeedGridColumns
import com.example.ui.theme.IceCyan
import com.example.ui.theme.VidTubeBrandRed
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val ChannelAccentRed = VidTubeBrandRed

/**
 * Full YouTube-Style Native Channel Page rendered smoothly inside VidTube's hub layer
 * underneath [NativeVideoWatchOverlay] so an active video can stay docked in the floating
 * Mini-Player without ever interrupting playback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VidTubeChannelPageScreen(
    target: ChannelTarget,
    authState: YouTubeAuthState,
    isMiniPlayerVisible: Boolean,
    watchedProgressMap: Map<String, Float>,
    onBack: () -> Unit,
    onPlayVideo: (VideoFeedItem) -> Unit,
    onPlayAudioBackground: (VideoFeedItem) -> Unit,
    onPlayNext: ((VideoFeedItem) -> Unit)?,
    onSaveToPlaylist: (VideoFeedItem) -> Unit,
    onOpenInBrowserTab: (String) -> Unit,
    onCopyLink: (String) -> Unit,
    onShareVideo: (VideoFeedItem) -> Unit,
    onStartSignIn: () -> Unit,
    onShowStatusNotice: (String) -> Unit,
    onSubscriptionChanged: () -> Unit = {},
    isBlockedByUpperOverlay: Boolean = false,
    onPlayPlaylist: (playlistTitle: String, videos: List<VideoFeedItem>, startIndex: Int, shuffle: Boolean) -> Unit = { _, videos, startIdx, _ ->
        videos.getOrNull(startIdx)?.let(onPlayVideo)
    },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()
    val hdThumbnailsEnabled by MainActivity.hdThumbnailsEnabledState.collectAsStateWithLifecycle()

    var selectedTab by remember(target) { mutableStateOf(ChannelPageTab.VIDEOS) }
    var headerInfo by remember(target) {
        mutableStateOf(
            ChannelHeaderInfo(
                channelId = target.channelId,
                title = target.channelName.ifBlank { "Channel" },
                avatarUrl = target.avatarUrl
            )
        )
    }
    var videos by remember(target) { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var playlists by remember(target) { mutableStateOf<List<ChannelPlaylistItem>>(emptyList()) }
    var selectedPlaylist by remember(target) { mutableStateOf<ChannelPlaylistItem?>(null) }
    var continuationToken by remember(target) { mutableStateOf<String?>(null) }
        var hasLiveTab by remember(target) { mutableStateOf(false) }
    var hasPodcastsTab by remember(target) { mutableStateOf(false) }
    var sortOptions by remember(target) { mutableStateOf<List<ChannelSortOption>>(emptyList()) }
    var isLoadingInitial by remember(target) { mutableStateOf(true) }
    var isPullRefreshing by remember(target) { mutableStateOf(false) }
    var isLoadingMore by remember(target) { mutableStateOf(false) }
    var errorMessage by remember(target) { mutableStateOf<String?>(null) }
    var isDescriptionExpanded by remember(target) { mutableStateOf(false) }
    var isTogglingSubscribe by remember(target) { mutableStateOf(false) }
    var showGuestSubscribePrompt by remember(target, authState.isSignedIn) { mutableStateOf(false) }
    var loadJob by remember { mutableStateOf<Job?>(null) }
    var paginationJob by remember { mutableStateOf<Job?>(null) }
    var activeLoadRequestId by remember(target) { mutableStateOf(0L) }

    fun loadChannel(
        tab: ChannelPageTab = selectedTab,
        forceRefresh: Boolean = false,
        isPullToRefresh: Boolean = false
    ) {
        loadJob?.cancel()
        paginationJob?.cancel()
        activeLoadRequestId += 1L
        val requestId = activeLoadRequestId
        val shouldBypassCache = forceRefresh || isPullToRefresh
        val isPlaylistLikeTab = tab == ChannelPageTab.PLAYLISTS || tab == ChannelPageTab.PODCASTS
        val currentTabHasItems = if (isPlaylistLikeTab) playlists.isNotEmpty() else videos.isNotEmpty()

        // Always clear stale continuation token before reloading page 1
        continuationToken = null
        isLoadingMore = false
        errorMessage = null

        if (isPullToRefresh) {
            isPullRefreshing = true
            isLoadingInitial = false
        } else if (currentTabHasItems && forceRefresh) {
            isPullRefreshing = true
            isLoadingInitial = false
        } else {
            isLoadingInitial = true
            isPullRefreshing = false
        }

        val explicitParams = when (tab) {
            ChannelPageTab.VIDEOS -> headerInfo.videosTabParams
            ChannelPageTab.LIVE -> headerInfo.liveTabParams
            ChannelPageTab.PODCASTS -> headerInfo.podcastsTabParams
            ChannelPageTab.PLAYLISTS -> headerInfo.playlistsTabParams
        }

        loadJob = coroutineScope.launch {
            try {
                val effectiveTarget = target.copy(
                    channelId = headerInfo.channelId.ifBlank { target.channelId }
                )
                YouTubeChannelRepository.fetchChannelPage(
                    target = effectiveTarget,
                    tab = tab,
                    explicitTabParams = explicitParams,
                    forceRefresh = shouldBypassCache
                ).onSuccess { pageData ->
                    if (requestId != activeLoadRequestId) return@onSuccess
                    headerInfo = pageData.header
                    if (isPlaylistLikeTab) {
                        playlists = pageData.playlists
                    } else {
                        videos = pageData.videos
                    }
                    sortOptions = pageData.sortOptions
                    continuationToken = pageData.continuationToken
                    if (pageData.hasLiveTab) {
                        hasLiveTab = true
                    }
                    if (pageData.hasPodcastsTab) {
                        hasPodcastsTab = true
                    }
                    errorMessage = null
                }.onFailure { err ->
                    if (requestId != activeLoadRequestId) return@onFailure
                    val msg = err.message?.takeIf { it.isNotBlank() } ?: "Unable to load channel"
                    if (!currentTabHasItems) {
                        errorMessage = msg
                    } else if (isPullToRefresh) {
                        onShowStatusNotice("Could not refresh channel. Check your connection.")
                    }
                }
            } finally {
                if (requestId == activeLoadRequestId) {
                    isLoadingInitial = false
                    isPullRefreshing = false
                }
            }
        }
    }

    fun selectSortOption(option: ChannelSortOption) {
        if (option.isSelected) return
        val tabSnapshot = selectedTab
        val isPlaylistLikeTab = tabSnapshot == ChannelPageTab.PLAYLISTS || tabSnapshot == ChannelPageTab.PODCASTS
        loadJob?.cancel()
        paginationJob?.cancel()
        activeLoadRequestId += 1L
        val requestId = activeLoadRequestId

        val currentOptions = sortOptions.map {
            it.copy(isSelected = it.label.equals(option.label, ignoreCase = true))
        }
        sortOptions = currentOptions
        continuationToken = null
        isLoadingMore = false
        isLoadingInitial = true
        errorMessage = null
        if (isPlaylistLikeTab) {
            playlists = emptyList()
        } else {
            videos = emptyList()
        }

        loadJob = coroutineScope.launch {
            try {
                YouTubeChannelRepository.fetchChannelSortedContent(
                    header = headerInfo,
                    tab = tabSnapshot,
                    sortOption = option,
                    currentSortOptions = currentOptions
                ).onSuccess { pageData ->
                    if (requestId != activeLoadRequestId) return@onSuccess
                    if (isPlaylistLikeTab) {
                        playlists = pageData.playlists
                    } else {
                        videos = pageData.videos
                    }
                    sortOptions = pageData.sortOptions
                    continuationToken = pageData.continuationToken
                    errorMessage = null
                }.onFailure { err ->
                    if (requestId != activeLoadRequestId) return@onFailure
                    errorMessage = err.message?.takeIf { it.isNotBlank() } ?: "Unable to sort channel content"
                }
            } finally {
                if (requestId == activeLoadRequestId) {
                    isLoadingInitial = false
                }
            }
        }
    }

    fun loadMoreItems() {
        val token = continuationToken ?: return
        if (isLoadingInitial || isLoadingMore || isPullRefreshing) return
        val tabSnapshot = selectedTab
        val isPlaylistLikeTab = tabSnapshot == ChannelPageTab.PLAYLISTS || tabSnapshot == ChannelPageTab.PODCASTS
        val requestId = activeLoadRequestId
        paginationJob?.cancel()
        isLoadingMore = true
        paginationJob = coroutineScope.launch {
            try {
                if (isPlaylistLikeTab) {
                    YouTubeChannelRepository.fetchChannelPlaylistsContinuation(
                        continuationToken = token,
                        header = headerInfo
                    ).onSuccess { nextPage ->
                        if (requestId != activeLoadRequestId || selectedTab != tabSnapshot) return@onSuccess
                        if (nextPage.items.isNotEmpty()) {
                            val existingIds = playlists.mapTo(HashSet()) { it.playlistId }
                            val appended = nextPage.items.filter { existingIds.add(it.playlistId) }
                            playlists = playlists + appended
                        }
                        continuationToken = nextPage.continuationToken
                    }
                } else {
                    YouTubeChannelRepository.fetchChannelContinuation(
                        continuationToken = token,
                        header = headerInfo
                    ).onSuccess { nextPage ->
                        if (requestId != activeLoadRequestId || selectedTab != tabSnapshot) return@onSuccess
                        if (nextPage.items.isNotEmpty()) {
                            val existingIds = videos.mapTo(HashSet()) { it.videoId }
                            val appended = nextPage.items.filter { existingIds.add(it.videoId) }
                            videos = videos + appended
                        }
                        continuationToken = nextPage.continuationToken
                    }
                }
            } finally {
                if (requestId == activeLoadRequestId) {
                    isLoadingMore = false
                }
            }
        }
    }

    fun handleSubscribeToggle() {
        if (!authState.isSignedIn) {
            showGuestSubscribePrompt = !showGuestSubscribePrompt
            return
        }
        val cid = headerInfo.channelId
        if (cid.isBlank() || isTogglingSubscribe) return
        val nextSubscribed = !headerInfo.isSubscribed
        val previousSubscribed = headerInfo.isSubscribed
        headerInfo = headerInfo.copy(isSubscribed = nextSubscribed)
        isTogglingSubscribe = true
        coroutineScope.launch {
            YouTubeChannelRepository.setChannelSubscribed(
                channelId = cid,
                subscribe = nextSubscribed
            ).onSuccess {
                isTogglingSubscribe = false
                onShowStatusNotice(
                    if (nextSubscribed) "Subscribed to ${headerInfo.title}"
                    else "Unsubscribed from ${headerInfo.title}"
                )
                onSubscriptionChanged()
            }.onFailure { err ->
                headerInfo = headerInfo.copy(isSubscribed = previousSubscribed)
                isTogglingSubscribe = false
                onShowStatusNotice(err.message ?: "Could not update subscription")
            }
        }
    }

    fun shareChannel() {
        val cid = headerInfo.channelId
        val url = if (cid.isNotBlank()) {
            "https://www.youtube.com/channel/$cid"
        } else {
            "https://www.youtube.com/results?search_query=${android.net.Uri.encode(headerInfo.title)}"
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, headerInfo.title)
                putExtra(Intent.EXTRA_TEXT, "${headerInfo.title}\n$url")
            }
            context.startActivity(Intent.createChooser(intent, "Share Channel"))
        }
    }

    LaunchedEffect(target.channelId, target.channelName, target.fallbackVideoId, authState.isSignedIn) {
        selectedTab = ChannelPageTab.VIDEOS
        selectedPlaylist = null
        playlists = emptyList()
        sortOptions = emptyList()
        hasLiveTab = false
        hasPodcastsTab = false
        loadChannel(tab = ChannelPageTab.VIDEOS, forceRefresh = false)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("vidtube_channel_page_screen")
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        // 1. Sticky Top Bar (Status bar safe, Back + Title + Share)
        Surface(
            color = colorScheme.background,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("channel_page_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back from channel page",
                        tint = colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = headerInfo.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { shareChannel() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("channel_page_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share channel",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f), thickness = 1.dp)

        // 2. Adaptive Scrollable Channel Body (Header + Tabs + Videos Feed/Grid)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            val screenWidthDp = maxWidth.value.toInt()
            val gridColumns = remember(screenWidthDp) { resolveFeedGridColumns(screenWidthDp.dp) }
            val isTabletGrid = gridColumns > 1
            val bottomClearance = if (isMiniPlayerVisible) 96.dp else 28.dp

            val currentIsLoadingInitial by rememberUpdatedState(isLoadingInitial)
            val currentIsLoadingMore by rememberUpdatedState(isLoadingMore)
            val currentIsPullRefreshing by rememberUpdatedState(isPullRefreshing)
            val currentContinuationToken by rememberUpdatedState(continuationToken)
            val currentLoadMore by rememberUpdatedState(::loadMoreItems)

                       val headerSection: @Composable () -> Unit = {
                ChannelHeroHeaderSection(
                    header = headerInfo,
                    isSignedIn = authState.isSignedIn,
                    isTogglingSubscribe = isTogglingSubscribe,
                    showGuestSubscribePrompt = showGuestSubscribePrompt,
                    isDescriptionExpanded = isDescriptionExpanded,
                    hasLiveTab = hasLiveTab,
                    hasPodcastsTab = hasPodcastsTab,
                    selectedTab = selectedTab,
                    sortOptions = sortOptions,
                    onToggleDescription = { isDescriptionExpanded = !isDescriptionExpanded },
                    onToggleSubscribe = { handleSubscribeToggle() },
                    onStartSignIn = {
                        showGuestSubscribePrompt = false
                        onStartSignIn()
                    },
                    onSelectTab = { nextTab ->
                        if (nextTab != selectedTab) {
                            selectedTab = nextTab
                            sortOptions = emptyList()
                            if (nextTab == ChannelPageTab.PLAYLISTS || nextTab == ChannelPageTab.PODCASTS) {
                                playlists = emptyList()
                            } else {
                                videos = emptyList()
                            }
                            continuationToken = null
                            loadChannel(tab = nextTab, forceRefresh = false)
                        }
                    },
                    onSelectSortOption = { option -> selectSortOption(option) }
                )
            }

            PullToRefreshBox(
                isRefreshing = isPullRefreshing,
                onRefresh = {
                    loadChannel(
                        tab = selectedTab,
                        forceRefresh = true,
                        isPullToRefresh = true
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("channel_page_pull_to_refresh")
            ) {
            if (isTabletGrid) {
                val gridState = rememberLazyGridState()
                LaunchedEffect(gridState, gridColumns) {
                    snapshotFlow {
                        val layoutInfo = gridState.layoutInfo
                        val totalItems = layoutInfo.totalItemsCount
                        val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                        val nearEnd = totalItems > 1 && lastVisibleIndex >= totalItems - (gridColumns * 2 + 1)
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
                                currentLoadMore()
                            }
                        }
                }

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(gridColumns),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = bottomClearance
                    ),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .testTag("channel_page_tablet_grid")
                ) {
                    item(
                        key = "channel_hero_header",
                        contentType = "channel_header",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        headerSection()
                    }

                                      val isPlaylistsTab = selectedTab == ChannelPageTab.PLAYLISTS || selectedTab == ChannelPageTab.PODCASTS
                    val currentTabEmpty = if (isPlaylistsTab) playlists.isEmpty() else videos.isEmpty()

                    when {
                        isLoadingInitial && currentTabEmpty -> {
                            items(
                                count = gridColumns * 2,
                                key = { "channel_grid_shimmer_${selectedTab.name}_$it" },
                                contentType = { "shimmer" }
                            ) {
                                if (isPlaylistsTab) {
                                    CompactChannelPlaylistShimmerRow()
                                } else {
                                    ChannelVideoShimmerCard()
                                }
                            }
                        }

                        errorMessage != null && currentTabEmpty -> {
                            item(
                                key = "channel_grid_error",
                                contentType = "error",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                ChannelErrorRetryBlock(
                                    message = errorMessage ?: "Unable to load channel",
                                    onRetry = { loadChannel(tab = selectedTab, forceRefresh = true) }
                                )
                            }
                        }

                        currentTabEmpty -> {
                            item(
                                key = "channel_grid_empty",
                                contentType = "empty",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                ChannelEmptyTabBlock(tab = selectedTab)
                            }
                        }

                        isPlaylistsTab -> {
                            itemsIndexed(
                                items = playlists,
                                key = { _, pl -> "channel_grid_playlist_${selectedTab.name}_${pl.playlistId}" },
                                contentType = { _, _ -> "playlist_card" }
                            ) { _, playlist ->
                                CompactChannelPlaylistRow(
                                    playlist = playlist,
                                    isPodcast = selectedTab == ChannelPageTab.PODCASTS,
                                    onClick = { selectedPlaylist = playlist }
                                )
                            }

                            if (isLoadingMore) {
                                item(
                                    key = "channel_grid_playlists_loading_more",
                                    contentType = "loading_more",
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
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            itemsIndexed(
                                items = videos,
                                key = { _, item -> "channel_grid_video_${item.videoId}" },
                                contentType = { _, _ -> "video_card" }
                            ) { _, item ->
                                VidMateVideoCard(
                                    item = item,
                                    onPlayVideo = { onPlayVideo(item) },
                                    onPlayAudioBackground = { onPlayAudioBackground(item) },
                                    onPlayNext = onPlayNext?.let { cb -> { cb(item) } },
                                    onSaveToPlaylist = { onSaveToPlaylist(item) },
                                    onOpenInBrowserTab = {
                                        onOpenInBrowserTab("https://m.youtube.com/watch?v=${item.videoId}")
                                    },
                                    onCopyLink = { onCopyLink(item.videoId) },
                                    onShareVideo = { onShareVideo(item) },
                                    isGridCard = true,
                                    watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                    hdThumbnailsEnabled = hdThumbnailsEnabled
                                )
                            }

                            if (isLoadingMore) {
                                item(
                                    key = "channel_grid_loading_more",
                                    contentType = "loading_more",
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
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                val listState = rememberLazyListState()
                LaunchedEffect(listState) {
                    snapshotFlow {
                        val layoutInfo = listState.layoutInfo
                        val totalItems = layoutInfo.totalItemsCount
                        val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                        val nearEnd = totalItems > 1 && lastVisibleIndex >= totalItems - 4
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
                                currentLoadMore()
                            }
                        }
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 10.dp,
                        bottom = bottomClearance
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .testTag("channel_page_phone_list")
                ) {
                    item(
                        key = "channel_hero_header",
                        contentType = "channel_header"
                    ) {
                        headerSection()
                    }

                                        val isPlaylistsTab = selectedTab == ChannelPageTab.PLAYLISTS || selectedTab == ChannelPageTab.PODCASTS
                    val currentTabEmpty = if (isPlaylistsTab) playlists.isEmpty() else videos.isEmpty()

                    when {
                        isLoadingInitial && currentTabEmpty -> {
                            items(
                                count = 4,
                                key = { "channel_list_shimmer_${selectedTab.name}_$it" },
                                contentType = { "shimmer" }
                            ) {
                                if (isPlaylistsTab) {
                                    CompactChannelPlaylistShimmerRow()
                                } else {
                                    ChannelVideoShimmerCard()
                                }
                            }
                        }

                        errorMessage != null && currentTabEmpty -> {
                            item(
                                key = "channel_list_error",
                                contentType = "error"
                            ) {
                                ChannelErrorRetryBlock(
                                    message = errorMessage ?: "Unable to load channel",
                                    onRetry = { loadChannel(tab = selectedTab, forceRefresh = true) }
                                )
                            }
                        }

                        currentTabEmpty -> {
                            item(
                                key = "channel_list_empty",
                                contentType = "empty"
                            ) {
                                ChannelEmptyTabBlock(tab = selectedTab)
                            }
                        }

                        isPlaylistsTab -> {
                            itemsIndexed(
                                items = playlists,
                                key = { _, pl -> "channel_list_playlist_${selectedTab.name}_${pl.playlistId}" },
                                contentType = { _, _ -> "playlist_card" }
                            ) { _, playlist ->
                                CompactChannelPlaylistRow(
                                    playlist = playlist,
                                    isPodcast = selectedTab == ChannelPageTab.PODCASTS,
                                    onClick = { selectedPlaylist = playlist }
                                )
                            }

                            if (isLoadingMore) {
                                item(
                                    key = "channel_list_playlists_loading_more",
                                    contentType = "loading_more"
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

                        else -> {
                            itemsIndexed(
                                items = videos,
                                key = { _, item -> "channel_list_video_${item.videoId}" },
                                contentType = { _, _ -> "video_card" }
                            ) { _, item ->
                                VidMateVideoCard(
                                    item = item,
                                    onPlayVideo = { onPlayVideo(item) },
                                    onPlayAudioBackground = { onPlayAudioBackground(item) },
                                    onPlayNext = onPlayNext?.let { cb -> { cb(item) } },
                                    onSaveToPlaylist = { onSaveToPlaylist(item) },
                                    onOpenInBrowserTab = {
                                        onOpenInBrowserTab("https://m.youtube.com/watch?v=${item.videoId}")
                                    },
                                    onCopyLink = { onCopyLink(item.videoId) },
                                    onShareVideo = { onShareVideo(item) },
                                    watchedProgress = watchedProgressMap[item.videoId] ?: 0f,
                                    hdThumbnailsEnabled = hdThumbnailsEnabled
                                )
                            }

                            if (isLoadingMore) {
                                item(
                                    key = "channel_list_loading_more",
                                    contentType = "loading_more"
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

    // 3. In-Tree Channel Playlist Detail Overlay (layered cleanly inside Channel Page, beneath Watch/Mini-Player)
    AnimatedVisibility(
        visible = selectedPlaylist != null,
        enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
            slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 },
        exit = fadeOut(tween(140)) +
            slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 6 },
        modifier = Modifier.fillMaxSize()
    ) {
        selectedPlaylist?.let { activePlaylist ->
            ChannelPlaylistDetailOverlay(
                playlist = activePlaylist,
                channelHeader = headerInfo,
                isMiniPlayerVisible = isMiniPlayerVisible,
                isBlockedByUpperOverlay = isBlockedByUpperOverlay,
                watchedProgressMap = watchedProgressMap,
                onBack = { selectedPlaylist = null },
                onPlayPlaylist = onPlayPlaylist,
                onPlayNext = onPlayNext,
                onSaveToPlaylist = onSaveToPlaylist
            )
        }
    }
    }
}

@Composable
private fun ChannelHeroHeaderSection(
    header: ChannelHeaderInfo,
    isSignedIn: Boolean,
    isTogglingSubscribe: Boolean,
    showGuestSubscribePrompt: Boolean,
    isDescriptionExpanded: Boolean,
    hasLiveTab: Boolean,
    hasPodcastsTab: Boolean,
    selectedTab: ChannelPageTab,
    sortOptions: List<ChannelSortOption>,
    onToggleDescription: () -> Unit,
    onToggleSubscribe: () -> Unit,
    onStartSignIn: () -> Unit,
    onSelectTab: (ChannelPageTab) -> Unit,
    onSelectSortOption: (ChannelSortOption) -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val initial = header.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Y"
    var isAvatarLoaded by remember(header.avatarUrl) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220, easing = FastOutSlowInEasing))
    ) {
        // Banner Artwork (only when channel provides a banner)
        if (header.bannerUrl.isNotBlank()) {
            val bannerRequest = remember(header.bannerUrl) {
                ImageRequest.Builder(context)
                    .data(header.bannerUrl)
                    .size(1280, 360)
                    .precision(Precision.INEXACT)
                    .crossfade(true)
                    .build()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 4.2f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorScheme.surfaceVariant)
                    .border(
                        1.dp,
                        colorScheme.outlineVariant.copy(alpha = 0.5f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                AsyncImage(
                    model = bannerRequest,
                    contentDescription = "${header.title} banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x55000000))
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Channel Avatar + Title + Verified Badge + Handle / Subscribers / Videos
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant)
                    .border(2.dp, colorScheme.outlineVariant, CircleShape)
            ) {
                if (header.avatarUrl.isBlank() || !isAvatarLoaded) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorScheme.primary
                    )
                }
                if (header.avatarUrl.isNotBlank()) {
                    val avatarRequest = remember(header.avatarUrl) {
                        ImageRequest.Builder(context)
                            .data(header.avatarUrl)
                            .size(200, 200)
                            .precision(Precision.INEXACT)
                            .crossfade(true)
                            .build()
                    }
                    AsyncImage(
                        model = avatarRequest,
                        contentDescription = header.title,
                        contentScale = ContentScale.Crop,
                        onSuccess = { isAvatarLoaded = true },
                        onError = { isAvatarLoaded = false },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = header.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (header.isVerified) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Verified channel",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                if (header.handle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = header.handle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val statsText = remember(header.subscriberCountText, header.videoCountText) {
                    listOf(header.subscriberCountText, header.videoCountText)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  ")
                }
                if (statsText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = statsText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Expandable Channel Description ("About")
        if (header.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleDescription)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
                    .testTag("channel_page_description_toggle")
            ) {
                Text(
                    text = header.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = if (isDescriptionExpanded) 20 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!isDescriptionExpanded) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Expand channel description",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Subscribe / Subscribed Action Button
        if (header.channelId.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            val isSub = header.isSubscribed && isSignedIn
            Button(
                onClick = onToggleSubscribe,
                enabled = !isTogglingSubscribe,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSub) colorScheme.surfaceContainerHigh else colorScheme.onSurface,
                    contentColor = if (isSub) colorScheme.onSurface else colorScheme.surface
                ),
                border = if (isSub) BorderStroke(1.dp, colorScheme.outlineVariant) else null,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .height(44.dp)
                    .testTag("channel_page_subscribe_button")
            ) {
                if (isSub) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Subscribed",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Text(
                        text = "Subscribe",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            AnimatedVisibility(
                visible = showGuestSubscribePrompt && !isSignedIn,
                enter = fadeIn(tween(160)) + expandVertically(tween(200)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Sign in with Google to subscribe to channels.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = ChannelAccentRed,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onStartSignIn)
                                .testTag("channel_page_guest_sign_in_button")
                        ) {
                            Text(
                                text = "Sign In",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

                // Channel Tabs Strip (Videos | Live* | Podcasts* | Playlists — no Shorts or Posts)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            val tabs = buildList {
                add(ChannelPageTab.VIDEOS)
                if (hasLiveTab) add(ChannelPageTab.LIVE)
                if (hasPodcastsTab) add(ChannelPageTab.PODCASTS)
                add(ChannelPageTab.PLAYLISTS)
            }
            tabs.forEach { tab ->
                val active = tab == selectedTab
                Surface(
                    shape = CircleShape,
                    color = if (active) colorScheme.onSurface else colorScheme.surfaceContainerHigh,
                    border = if (active) null else BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectTab(tab) }
                        .testTag("channel_page_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (active) colorScheme.surface else colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 1.dp)

        // Sort Chips Row (Videos: Latest / Popular / Oldest; Playlists: Latest / Recently updated)
        if (sortOptions.isNotEmpty() && (selectedTab == ChannelPageTab.VIDEOS || selectedTab == ChannelPageTab.PLAYLISTS)) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("channel_page_sort_chips_row")
            ) {
                                sortOptions.forEach { option ->
                    val active = option.isSelected
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) colorScheme.primary else colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (active) colorScheme.primary else colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectSortOption(option) }
                            .testTag("channel_sort_chip_${option.label.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = if (active) colorScheme.onPrimary else colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelVideoShimmerCard() {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
private fun ChannelErrorRetryBlock(
    message: String,
    onRetry: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = ChannelAccentRed,
                contentColor = Color.White
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("channel_page_retry_button")
        ) {
            Text(
                text = "Retry",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun CompactChannelPlaylistRow(
    playlist: ChannelPlaylistItem,
    isPodcast: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val compactCountBadge = remember(playlist.videoCountText) {
        val raw = playlist.videoCountText.trim()
        val firstToken = raw.substringBefore(' ').trim()
        if (firstToken.isNotEmpty() && firstToken.any { it.isDigit() }) firstToken else raw
    }
    val thumbRequest = remember(playlist.thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(playlist.thumbnailUrl)
            .size(480, 270)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }

    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("channel_compact_playlist_${playlist.playlistId}")
    ) {
        // Smaller YouTube-style 16:9 thumbnail with bottom-right count badge
        Box(
            modifier = Modifier
                .width(152.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            if (playlist.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = playlist.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (compactCountBadge.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.74f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = compactCountBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right-side playlist details (Title, Channel • Playlist/Podcast, Updated time)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        ) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    lineHeight = 19.sp
                ),
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            val typeLabel = if (isPodcast) "Podcast" else "Playlist"
            val subtitleLine = remember(playlist.channelName, typeLabel) {
                listOf(playlist.channelName.takeIf { it.isNotBlank() }, typeLabel)
                    .filterNotNull()
                    .joinToString(" • ")
            }
            Text(
                text = subtitleLine,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (playlist.updatedText.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = playlist.updatedText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactChannelPlaylistShimmerRow() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(152.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun ChannelEmptyTabBlock(tab: ChannelPageTab) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp)
    ) {
        Icon(
            imageVector = if (tab == ChannelPageTab.PLAYLISTS || tab == ChannelPageTab.PODCASTS) {
                Icons.AutoMirrored.Rounded.PlaylistPlay
            } else {
                Icons.Rounded.VideoLibrary
            },
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(38.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = when (tab) {
                ChannelPageTab.LIVE -> "No live streams found on this channel."
                ChannelPageTab.PODCASTS -> "No podcasts available on this channel."
                ChannelPageTab.PLAYLISTS -> "No public playlists available on this channel."
                ChannelPageTab.VIDEOS -> "No videos available on this channel yet."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = colorScheme.onSurfaceVariant
        )
    }
}
