package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.browser.ChannelHeaderInfo
import com.example.browser.ChannelPlaylistItem
import com.example.browser.VideoFeedItem
import com.example.browser.YouTubeChannelRepository
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VidTubeBrandRed
import com.example.ui.theme.VidTubeFrostedPill
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val ChannelPlaylistRed = VidTubeBrandRed
private val ChannelFrostedBadgeBg = VidTubeFrostedPill

/**
 * Stacked-artwork playlist card rendered inside the Channel Page's Playlists tab
 * (supports both 1-column phone list and 2/3/4-column tablet grid).
 */
@Composable
fun ChannelPlaylistCard(
    playlist: ChannelPlaylistItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(bottom = 4.dp)
            .testTag("channel_playlist_card_${playlist.playlistId}")
    ) {
        // Subtle layered top stack bars to visually denote a playlist collection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(colorScheme.outlineVariant.copy(alpha = 0.45f))
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.85f))
        )
        Spacer(modifier = Modifier.height(2.dp))

        // Main 16:9 Playlist Cover Thumbnail + Dark Frosted Video Count Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(colorScheme.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            if (playlist.thumbnailUrl.isNotBlank()) {
                val thumbRequest = remember(playlist.thumbnailUrl) {
                    ImageRequest.Builder(context)
                        .data(playlist.thumbnailUrl)
                        .size(640, 360)
                        .precision(Precision.INEXACT)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = playlist.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, Color(0x66000000))
                        )
                    )
            )

            // Bottom-right dark frosted playlist count pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ChannelFrostedBadgeBg,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = playlist.videoCountText.ifBlank { "Playlist" },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Playlist Title & Metadata Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                ),
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val subtitleText = remember(playlist.channelName, playlist.updatedText, playlist.videoCountText) {
                listOf(
                    playlist.channelName,
                    playlist.updatedText.ifBlank { "View full playlist" }
                ).filter { it.isNotBlank() }.joinToString("  •  ")
            }
            if (subtitleText.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChannelPlaylistShimmerCard(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.45f))
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(14.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.46f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
        )
    }
}

/**
 * Full in-tree Channel Playlist Viewer rendered cleanly inside [VidTubeChannelPageScreen]
 * (underneath the Watch Sheet / Mini-Player) so playback stays inside the single permanent
 * `BackgroundAwareWebView` and loads the playlist into the active playback queue.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelPlaylistDetailOverlay(
    playlist: ChannelPlaylistItem,
    channelHeader: ChannelHeaderInfo,
    isMiniPlayerVisible: Boolean,
    isBlockedByUpperOverlay: Boolean,
    watchedProgressMap: Map<String, Float>,
    onBack: () -> Unit,
    onPlayPlaylist: (playlistTitle: String, videos: List<VideoFeedItem>, startIndex: Int, shuffle: Boolean) -> Unit,
    onPlayNext: ((VideoFeedItem) -> Unit)?,
    onSaveToPlaylist: (VideoFeedItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coroutineScope = rememberCoroutineScope()

    var title by remember(playlist.playlistId) { mutableStateOf(playlist.title) }
    var subtitle by remember(playlist.playlistId) {
        mutableStateOf(
            listOf(
                playlist.channelName.ifBlank { channelHeader.title },
                playlist.videoCountText
            ).filter { it.isNotBlank() }.joinToString("  •  ")
        )
    }
    var coverThumbUrl by remember(playlist.playlistId) { mutableStateOf(playlist.thumbnailUrl) }
    var videos by remember(playlist.playlistId) { mutableStateOf<List<VideoFeedItem>>(emptyList()) }
    var continuationToken by remember(playlist.playlistId) { mutableStateOf<String?>(null) }
    var isLoadingInitial by remember(playlist.playlistId) { mutableStateOf(true) }
    var isPullRefreshing by remember(playlist.playlistId) { mutableStateOf(false) }
    var isLoadingMore by remember(playlist.playlistId) { mutableStateOf(false) }
    var errorMessage by remember(playlist.playlistId) { mutableStateOf<String?>(null) }
    var loadJob by remember { mutableStateOf<Job?>(null) }
    var paginationJob by remember { mutableStateOf<Job?>(null) }
    var activeLoadRequestId by remember(playlist.playlistId) { mutableStateOf(0L) }

    BackHandler(enabled = !isBlockedByUpperOverlay) {
        onBack()
    }

    fun loadPlaylist(
        forceRefresh: Boolean = false,
        isPullToRefresh: Boolean = false
    ) {
        loadJob?.cancel()
        paginationJob?.cancel()
        activeLoadRequestId += 1L
        val requestId = activeLoadRequestId
        val shouldBypassCache = forceRefresh || isPullToRefresh
        val hasExistingVideos = videos.isNotEmpty()

        continuationToken = null
        isLoadingMore = false
        errorMessage = null

        if (isPullToRefresh) {
            isPullRefreshing = true
            isLoadingInitial = false
        } else if (hasExistingVideos && forceRefresh) {
            isPullRefreshing = true
            isLoadingInitial = false
        } else {
            isLoadingInitial = true
            isPullRefreshing = false
        }

        loadJob = coroutineScope.launch {
            try {
                YouTubeChannelRepository.fetchPlaylistVideos(
                    playlist = playlist,
                    continuationToken = null,
                    fallbackChannelHeader = channelHeader,
                    forceRefresh = shouldBypassCache
                ).onSuccess { detail ->
                    if (requestId != activeLoadRequestId) return@onSuccess
                    if (detail.title.isNotBlank()) title = detail.title
                    if (detail.subtitle.isNotBlank()) subtitle = detail.subtitle
                    if (detail.thumbnailUrl.isNotBlank()) coverThumbUrl = detail.thumbnailUrl
                    videos = detail.videos
                    continuationToken = detail.continuationToken
                    errorMessage = null
                }.onFailure { err ->
                    if (requestId != activeLoadRequestId) return@onFailure
                    if (!hasExistingVideos) {
                        errorMessage = err.message?.takeIf { it.isNotBlank() } ?: "Unable to load playlist"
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

    fun loadMorePlaylistVideos() {
        val token = continuationToken ?: return
        if (isLoadingInitial || isLoadingMore || isPullRefreshing) return
        val requestId = activeLoadRequestId
        paginationJob?.cancel()
        isLoadingMore = true
        paginationJob = coroutineScope.launch {
            try {
                YouTubeChannelRepository.fetchPlaylistVideos(
                    playlist = playlist,
                    continuationToken = token,
                    fallbackChannelHeader = channelHeader,
                    forceRefresh = false
                ).onSuccess { nextPage ->
                    if (requestId != activeLoadRequestId) return@onSuccess
                    if (nextPage.videos.isNotEmpty()) {
                        val existing = videos.mapTo(HashSet()) { it.videoId }
                        val appended = nextPage.videos.filter { existing.add(it.videoId) }
                        videos = videos + appended
                    }
                    continuationToken = nextPage.continuationToken
                }
            } finally {
                if (requestId == activeLoadRequestId) {
                    isLoadingMore = false
                }
            }
        }
    }

    fun sharePlaylist() {
        val url = "https://www.youtube.com/playlist?list=${playlist.playlistId}"
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n$url")
            }
            context.startActivity(Intent.createChooser(intent, "Share Playlist"))
        }
    }

    LaunchedEffect(playlist.playlistId) {
        loadPlaylist(forceRefresh = false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("channel_playlist_detail_overlay")
    ) {
        // 1. Sticky Top Bar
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
                        .testTag("channel_playlist_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to channel playlists",
                        tint = colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.5.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { sharePlaylist() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("channel_playlist_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share playlist",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f), thickness = 1.dp)

        // 2. Scrollable Playlist Hero + Numbered Video List
        val listState = rememberLazyListState()
        val currentIsLoadingInitial by rememberUpdatedState(isLoadingInitial)
        val currentIsLoadingMore by rememberUpdatedState(isLoadingMore)
        val currentIsPullRefreshing by rememberUpdatedState(isPullRefreshing)
        val currentContinuation by rememberUpdatedState(continuationToken)
        val currentLoadMore by rememberUpdatedState(::loadMorePlaylistVideos)

        LaunchedEffect(listState) {
            snapshotFlow {
                val layoutInfo = listState.layoutInfo
                val totalItems = layoutInfo.totalItemsCount
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val nearEnd = totalItems > 1 && lastVisibleIndex >= totalItems - 5
                nearEnd to totalItems
            }
                .distinctUntilChanged()
                .collect { (nearEnd, _) ->
                    if (nearEnd &&
                        !currentIsLoadingInitial &&
                        !currentIsLoadingMore &&
                        !currentIsPullRefreshing &&
                        !currentContinuation.isNullOrBlank()
                    ) {
                        currentLoadMore()
                    }
                }
        }

        val bottomClearance = if (isMiniPlayerVisible) 96.dp else 28.dp

        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = { loadPlaylist(forceRefresh = true, isPullToRefresh = true) },
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("channel_playlist_pull_to_refresh")
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 12.dp,
                    bottom = bottomClearance
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .clipToBounds()
                    .testTag("channel_playlist_videos_list")
            ) {
                // Playlist Hero Card with Play All & Shuffle Actions
                item(key = "playlist_detail_hero", contentType = "hero") {
                    ChannelPlaylistHeroBanner(
                        title = title,
                        subtitle = subtitle.ifBlank {
                            if (videos.isNotEmpty()) "${videos.size} videos" else ""
                        },
                        thumbnailUrl = coverThumbUrl,
                        hasPlayableVideos = videos.isNotEmpty(),
                        onPlayAll = {
                            if (videos.isNotEmpty()) {
                                onPlayPlaylist(title, videos, 0, false)
                            }
                        },
                        onShuffle = {
                            if (videos.isNotEmpty()) {
                                onPlayPlaylist(title, videos, 0, true)
                            }
                        }
                    )
                }

                when {
                    isLoadingInitial && videos.isEmpty() -> {
                        items(count = 6, key = { "pl_vid_shimmer_$it" }, contentType = { "shimmer" }) {
                            PlaylistVideoRowShimmer()
                        }
                    }

                    errorMessage != null && videos.isEmpty() -> {
                        item(key = "pl_vid_error", contentType = "error") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 44.dp, horizontal = 24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WifiOff,
                                    contentDescription = null,
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = errorMessage ?: "Unable to load playlist",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { loadPlaylist(forceRefresh = true) },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChannelPlaylistRed,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("channel_playlist_retry_button")
                                ) {
                                    Text(
                                        text = "Retry",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }

                    videos.isEmpty() -> {
                        item(key = "pl_vid_empty", contentType = "empty") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 44.dp, horizontal = 24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                    contentDescription = null,
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No playable videos in this playlist.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    else -> {
                        itemsIndexed(
                            items = videos,
                            key = { idx, item -> "pl_video_${item.videoId}_$idx" },
                            contentType = { _, _ -> "playlist_video_row" }
                        ) { index, video ->
                            ChannelPlaylistVideoRow(
                                index = index + 1,
                                item = video,
                                watchedProgress = watchedProgressMap[video.videoId] ?: 0f,
                                onPlay = {
                                    onPlayPlaylist(title, videos, index, false)
                                },
                                onPlayNext = onPlayNext?.let { cb -> { cb(video) } },
                                onSaveToPlaylist = { onSaveToPlaylist(video) }
                            )
                        }

                        if (isLoadingMore) {
                            item(key = "pl_loading_more", contentType = "loading_more") {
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

@Composable
private fun ChannelPlaylistHeroBanner(
    title: String,
    subtitle: String,
    thumbnailUrl: String,
    hasPlayableVideos: Boolean,
    onPlayAll: () -> Unit,
    onShuffle: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            if (thumbnailUrl.isNotBlank()) {
                val heroRequest = remember(thumbnailUrl) {
                    ImageRequest.Builder(context)
                        .data(thumbnailUrl)
                        .size(720, 405)
                        .precision(Precision.INEXACT)
                        .crossfade(true)
                        .build()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = heroRequest,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0x66000000))
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 24.sp
                ),
                color = colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onPlayAll,
                    enabled = hasPlayableVideos,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChannelPlaylistRed,
                        contentColor = Color.White,
                        disabledContainerColor = colorScheme.surfaceVariant,
                        disabledContentColor = colorScheme.onSurfaceVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("channel_playlist_play_all_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Play All",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onShuffle,
                    enabled = hasPlayableVideos,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorScheme.surface,
                        contentColor = colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("channel_playlist_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Shuffle",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelPlaylistVideoRow(
    index: Int,
    item: VideoFeedItem,
    watchedProgress: Float,
    onPlay: () -> Unit,
    onPlayNext: (() -> Unit)?,
    onSaveToPlaylist: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPlay)
            .testTag("channel_playlist_video_row_${item.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Compact 16:9 Thumbnail with Duration Badge & Watched Progress Bar
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorScheme.surfaceVariant)
            ) {
                val thumbRequest = remember(item.thumbnailUrl) {
                    ImageRequest.Builder(context)
                        .data(item.thumbnailUrl)
                        .size(320, 180)
                        .precision(Precision.INEXACT)
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (item.durationText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.46f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.durationText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.75f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 3f
                                )
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                if (watchedProgress > 0.02f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(watchedProgress.coerceIn(0f, 1f))
                                .height(3.dp)
                                .background(ChannelPlaylistRed)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                val metaText = remember(item.channelName, item.viewCountText) {
                    listOf(item.channelName, item.viewCountText)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  ")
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

            if (onPlayNext != null) {
                IconButton(
                    onClick = onPlayNext,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("channel_playlist_row_play_next_${item.videoId}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = "Play next",
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onSaveToPlaylist,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("channel_playlist_row_save_${item.videoId}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    contentDescription = "Save to playlist",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PlaylistVideoRowShimmer() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(126.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(13.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
            )
        }
    }
}
