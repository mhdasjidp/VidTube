package com.example.ui.components

import android.os.SystemClock
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.example.R
import com.example.browser.ChannelTarget
import com.example.browser.CommentSortOrder
import com.example.browser.ReturnYouTubeDislikeRepository
import com.example.browser.ShortFeedItem
import com.example.browser.ShortsStreamResolver
import com.example.browser.VideoLikeStatus
import com.example.browser.YouTubeAuthState
import com.example.browser.YouTubeCommentItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.hypot

private val ShortsFrostedPillBg = Color(0xCC11161F)
private val ShortsFrostedBorder = Color.White.copy(alpha = 0.22f)
private val ShortsCrimsonAccent = Color(0xFFE60000)

/**
 * Full-screen native Compose [VerticalPager] Shorts Viewer backed strictly by a scoped
 * 2-instance native Media3 `ExoPlayer` pool ([ShortsExoPlayerPool]) for true 0ms swaps.
 *
 * - Completely isolated from the regular video player's `BackgroundAwareWebView`.
 * - Pre-resolves direct playable stream URLs for `currentPage + 1`, `+ 2`, and `+ 3` via
 *   [ShortsStreamResolver], while `nextPlayer` pre-decodes Short `N + 1` onto its own live
 *   `TextureView` surface in the background (`volume = 0f`, `playWhenReady = false`).
 * - Both `ExoPlayer` instances are immediately released the instant the user exits Shorts.
 * - Strictly in-tree Compose overlays (never `ModalBottomSheet`, `DropdownMenu`, or `Popup`)
 *   with dark frosted glass controls (`Color(0xCC11161F)` + `Color.White`).
 */
@OptIn(UnstableApi::class)
@Composable
fun VidTubeShortsOverlay(
    shorts: List<ShortFeedItem>,
    isLoadingInitial: Boolean,
    isLoadingMore: Boolean,
    errorMessage: String?,
    authState: YouTubeAuthState,
    commentsState: VideoCommentsUiState,
    isCommentsPanelOpen: Boolean,
    onRetryInitial: () -> Unit,
    onLoadMoreShorts: () -> Unit,
    onSettledShortChanged: (index: Int, item: ShortFeedItem) -> Unit,
    onHydrateShort: (ShortFeedItem) -> Unit,
    onCloseShorts: () -> Unit,
    onToggleVideoLike: (videoId: String) -> Unit,
    onOpenComments: (videoId: String) -> Unit,
    onCloseComments: () -> Unit,
    onSelectCommentSort: (CommentSortOrder) -> Unit,
    onLoadMoreComments: () -> Unit,
    onToggleCommentReplies: (YouTubeCommentItem) -> Unit,
    onLoadMoreCommentReplies: (YouTubeCommentItem, String) -> Unit,
    onRetryLoadComments: () -> Unit,
    onStartSignIn: () -> Unit,
    onSubmitNewComment: (String) -> Unit,
    onSelectCommentReplyTarget: (YouTubeCommentItem?) -> Unit,
    onSubmitCommentReply: (YouTubeCommentItem, String) -> Unit,
    onToggleCommentLike: (YouTubeCommentItem, String?) -> Unit,
    onClearCommentPostNotice: () -> Unit,
    onShareShort: (ShortFeedItem) -> Unit,
    onOpenChannel: (ChannelTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val shortsPool = remember(context) { ShortsExoPlayerPool(context, coroutineScope) }
    val poolState by shortsPool.uiState.collectAsStateWithLifecycle()

    var isHold2xActive by remember { mutableStateOf(false) }
    var tapFeedbackPlaying by remember { mutableStateOf<Boolean?>(null) }
    var tapFeedbackTick by remember { mutableLongStateOf(0L) }

    // Immediately stop and release BOTH native ExoPlayer instances when exiting Shorts
    DisposableEffect(shortsPool) {
        onDispose {
            shortsPool.release()
        }
    }

    LaunchedEffect(tapFeedbackTick) {
        if (tapFeedbackTick > 0L) {
            delay(650L)
            tapFeedbackPlaying = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("vidtube_shorts_overlay")
    ) {
        // Base Layer: 2 Live TextureView-Backed Media3 PlayerViews (Active + Pre-Decoded Next Slot)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .zIndex(0f)
        ) {
            val isSlotAActive = poolState.activeSlot == ShortsPoolSlot.SLOT_A

            AndroidView(
                factory = { ctx ->
                    (LayoutInflater.from(ctx).inflate(R.layout.view_shorts_texture_player, null, false) as PlayerView).apply {
                        player = shortsPool.slotAPlayer
                        useController = false
                        isClickable = false
                        isFocusable = false
                    }
                },
                update = { playerView ->
                    if (playerView.player !== shortsPool.slotAPlayer) {
                        playerView.player = shortsPool.slotAPlayer
                    }
                    playerView.alpha = if (isSlotAActive) 1f else 0f
                },
                onRelease = { playerView ->
                    playerView.player = null
                },
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (isSlotAActive) 0.2f else 0f)
            )

            AndroidView(
                factory = { ctx ->
                    (LayoutInflater.from(ctx).inflate(R.layout.view_shorts_texture_player, null, false) as PlayerView).apply {
                        player = shortsPool.slotBPlayer
                        useController = false
                        isClickable = false
                        isFocusable = false
                    }
                },
                update = { playerView ->
                    if (playerView.player !== shortsPool.slotBPlayer) {
                        playerView.player = shortsPool.slotBPlayer
                    }
                    playerView.alpha = if (!isSlotAActive) 1f else 0f
                },
                onRelease = { playerView ->
                    playerView.player = null
                },
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (!isSlotAActive) 0.2f else 0f)
            )
        }

        when {
            shorts.isEmpty() && isLoadingInitial -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B0E14))
                        .zIndex(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ShortsCrimsonAccent,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Loading Shorts…",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            shorts.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B0E14))
                        .padding(horizontal = 24.dp)
                        .zIndex(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ShortsFrostedPillBg,
                        border = BorderStroke(1.dp, ShortsFrostedBorder),
                        modifier = Modifier.widthIn(max = 360.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = ShortsCrimsonAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = errorMessage ?: "Couldn't load Shorts right now.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetryInitial,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ShortsCrimsonAccent,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("shorts_retry_feed_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Try Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            else -> {
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { shorts.size }
                )

                val currentShorts by rememberUpdatedState(shorts)
                val currentOnSettled by rememberUpdatedState(onSettledShortChanged)
                val currentOnLoadMore by rememberUpdatedState(onLoadMoreShorts)
                val currentOnHydrate by rememberUpdatedState(onHydrateShort)

                // Swap active native ExoPlayer slot (0ms if pre-decoded) + prefetch +1, +2, +3
                LaunchedEffect(pagerState.settledPage, shorts.getOrNull(pagerState.settledPage)?.videoId) {
                    val idx = pagerState.settledPage
                    val settledItem = currentShorts.getOrNull(idx) ?: return@LaunchedEffect
                    val nextShortId = currentShorts.getOrNull(idx + 1)?.videoId
                    isHold2xActive = false
                    tapFeedbackPlaying = null
                    shortsPool.restoreNormalSpeed()
                    shortsPool.activateShort(
                        videoId = settledItem.videoId,
                        nextVideoId = nextShortId
                    )
                    ShortsStreamResolver.prefetchAhead(
                        shorts = currentShorts,
                        currentIndex = idx,
                        scope = coroutineScope
                    )
                    currentOnSettled(idx, settledItem)

                    // Pre-hydrate current + next 2 items and warm Return YouTube Dislike for current + next Short
                    for (offset in 0..2) {
                        val candidate = currentShorts.getOrNull(idx + offset) ?: continue
                        if (candidate.needsMetadataHydration) {
                            currentOnHydrate(candidate)
                        }
                        if (offset <= 1 && ReturnYouTubeDislikeRepository.getCachedFormattedDislikes(candidate.videoId) == null) {
                            coroutineScope.launch {
                                ReturnYouTubeDislikeRepository.fetchFormattedDislikes(candidate.videoId)
                            }
                        }
                    }
                }

                // Whenever the feed grows (initial seed expansion or pagination), immediately
                // pre-prepare N + 1 in nextPlayer and pre-resolve URLs for +1, +2, +3
                LaunchedEffect(shorts.size, pagerState.settledPage) {
                    val idx = pagerState.settledPage
                    if (shorts.isNotEmpty() && idx in shorts.indices) {
                        val nextShortId = shorts.getOrNull(idx + 1)?.videoId
                        if (!nextShortId.isNullOrBlank()) {
                            shortsPool.preloadNextShort(nextShortId)
                        }
                        ShortsStreamResolver.prefetchAhead(
                            shorts = shorts,
                            currentIndex = idx,
                            scope = coroutineScope
                        )
                    }
                }

                // Pre-fetch next batch when 3–4 items from the end
                LaunchedEffect(pagerState.currentPage, shorts.size, isLoadingMore) {
                    if (!isLoadingMore && shorts.isNotEmpty() && pagerState.currentPage >= shorts.size - 4) {
                        currentOnLoadMore()
                    }
                }

                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    userScrollEnabled = !isCommentsPanelOpen,
                    key = { index -> shorts.getOrNull(index)?.videoId ?: "short_$index" },
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(1f)
                        .testTag("shorts_vertical_pager")
                ) { pageIndex ->
                    val short = shorts.getOrNull(pageIndex) ?: return@VerticalPager
                    val isSettledActivePage = (pageIndex == pagerState.settledPage) && !pagerState.isScrollInProgress
                    val isVideoReadyForThisPage = isSettledActivePage &&
                        poolState.activeVideoId == short.videoId &&
                        poolState.isFirstFrameReady &&
                        !poolState.hasError
                    val hasFatalErrorForThisPage = isSettledActivePage &&
                        poolState.activeVideoId == short.videoId &&
                        poolState.hasError

                    ShortPagerPage(
                        short = short,
                        isSettledActivePage = isSettledActivePage,
                        isVideoReadyForThisPage = isVideoReadyForThisPage,
                        hasFatalErrorForThisPage = hasFatalErrorForThisPage,
                        isPlaying = poolState.isPlaying,
                        commentsState = if (commentsState.videoId == short.videoId) commentsState else null,
                        authState = authState,
                        onSingleTapPlayPause = {
                            val currentPoolState = shortsPool.uiState.value
                            if (currentPoolState.activeVideoId == short.videoId && !currentPoolState.hasError) {
                                val willBePlaying = shortsPool.togglePlayPause()
                                tapFeedbackPlaying = willBePlaying
                                tapFeedbackTick = SystemClock.uptimeMillis()
                            }
                        },
                        onHold2xChanged = { active ->
                            if (active) {
                                val currentPoolState = shortsPool.uiState.value
                                if (currentPoolState.activeVideoId == short.videoId &&
                                    shortsPool.startTemporarySpeedBoost(2.0f)
                                ) {
                                    isHold2xActive = true
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            } else if (isHold2xActive) {
                                isHold2xActive = false
                                shortsPool.restoreNormalSpeed()
                            }
                        },
                        onToggleVideoLike = { onToggleVideoLike(short.videoId) },
                        onOpenComments = { onOpenComments(short.videoId) },
                        onShareShort = { onShareShort(short) },
                        onOpenChannel = {
                            onOpenChannel(
                                ChannelTarget(
                                    channelId = short.channelId,
                                    channelName = short.channelName,
                                    avatarUrl = short.channelAvatarUrl,
                                    fallbackVideoId = short.videoId
                                )
                            )
                        },
                        onRetryPlayback = {
                            val nextId = currentShorts.getOrNull(pageIndex + 1)?.videoId
                            ShortsStreamResolver.invalidate(short.videoId)
                            shortsPool.activateShort(
                                videoId = short.videoId,
                                nextVideoId = nextId,
                                forceReload = true
                            )
                        },
                        onSkipToNext = {
                            if (pageIndex + 1 < shorts.size) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pageIndex + 1)
                                }
                            }
                        }
                    )
                }

                // Isolated 2.5.dp bottom playback progress bar (never recomposes VerticalPager on ticks)
                ShortsPlaybackProgressBar(
                    progressStateFlow = shortsPool.progressState,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .zIndex(2f)
                )
            }
        }

        // Top Bar: Dark frosted Back button + Shorts badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .zIndex(3f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ShortsFrostedPillBg,
                    border = BorderStroke(1.dp, ShortsFrostedBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCloseShorts)
                        .testTag("shorts_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit Shorts",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ShortsFrostedPillBg,
                    border = BorderStroke(1.dp, ShortsFrostedBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = ShortsCrimsonAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Shorts",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC10B981),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
            ) {
                Text(
                    text = "AD-FREE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Top-Center Dark Frosted Hold-for-2x Speed Pill
        AnimatedVisibility(
            visible = isHold2xActive,
            enter = fadeIn(tween(100)) + scaleIn(tween(100), initialScale = 0.92f),
            exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 66.dp)
                .zIndex(4f)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = ShortsFrostedPillBg,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                shadowElevation = 6.dp,
                modifier = Modifier.testTag("shorts_2x_speed_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "2x speed active",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "2x Speed",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Centered transient Play/Pause tap feedback indicator
        AnimatedVisibility(
            visible = tapFeedbackPlaying != null && !isCommentsPanelOpen,
            enter = fadeIn(tween(100)) + scaleIn(tween(110), initialScale = 0.86f),
            exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 1.06f),
            modifier = Modifier
                .align(Alignment.Center)
                .zIndex(4f)
        ) {
            val showingPlay = tapFeedbackPlaying == true
            Surface(
                shape = CircleShape,
                color = ShortsFrostedPillBg,
                border = BorderStroke(1.dp, ShortsFrostedBorder),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (showingPlay) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (showingPlay) "Playing" else "Paused",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // Strictly In-Tree Comments Bottom Panel (NEVER ModalBottomSheet / Popup / Dialog)
        AnimatedVisibility(
            visible = isCommentsPanelOpen,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(160)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(5f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCloseComments
                    )
            )
        }

        AnimatedVisibility(
            visible = isCommentsPanelOpen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(180, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.66f)
                .zIndex(6f)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .testTag("shorts_comments_in_tree_panel")
            ) {
                VidTubeInTreeCommentsPanel(
                    commentsState = commentsState,
                    authState = authState,
                    onClosePanel = onCloseComments,
                    onSelectSortOrder = onSelectCommentSort,
                    onLoadMoreComments = onLoadMoreComments,
                    onToggleReplies = onToggleCommentReplies,
                    onLoadMoreReplies = onLoadMoreCommentReplies,
                    onRetryInitial = onRetryLoadComments,
                    onStartSignIn = onStartSignIn,
                    onSubmitComment = onSubmitNewComment,
                    onSelectReplyTarget = onSelectCommentReplyTarget,
                    onSubmitReply = onSubmitCommentReply,
                    onToggleCommentLike = onToggleCommentLike,
                    onClearPostNotice = onClearCommentPostNotice,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ShortPagerPage(
    short: ShortFeedItem,
    isSettledActivePage: Boolean,
    isVideoReadyForThisPage: Boolean,
    hasFatalErrorForThisPage: Boolean,
    isPlaying: Boolean,
    commentsState: VideoCommentsUiState?,
    authState: YouTubeAuthState,
    onSingleTapPlayPause: () -> Unit,
    onHold2xChanged: (Boolean) -> Unit,
    onToggleVideoLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShareShort: () -> Unit,
    onOpenChannel: () -> Unit,
    onRetryPlayback: () -> Unit,
    onSkipToNext: () -> Unit
) {
    val context = LocalContext.current

    var dislikeCountText by remember(short.videoId) {
        mutableStateOf(ReturnYouTubeDislikeRepository.getCachedFormattedDislikes(short.videoId))
    }

    LaunchedEffect(short.videoId, isSettledActivePage) {
        if (isSettledActivePage && dislikeCountText == null) {
            dislikeCountText = ReturnYouTubeDislikeRepository.fetchFormattedDislikes(short.videoId)
        }
    }

    val currentOnSingleTap by rememberUpdatedState(onSingleTapPlayPause)
    val currentOnHold2x by rememberUpdatedState(onHold2xChanged)
    val currentIsSettled by rememberUpdatedState(isSettledActivePage)

    val thumbnailRequest = remember(short.videoId, short.resolvedThumbnailUrl) {
        ImageRequest.Builder(context)
            .data(short.resolvedThumbnailUrl)
            .size(Size(720, 1280))
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Transparent when live frame is rendered so Layer 1's hardware <video> shines straight through!
            .background(if (isVideoReadyForThisPage) Color.Transparent else Color(0xFF0B0E14))
    ) {
        // 1. 0ms-Snap Full-Screen Coil Thumbnail Loading Curtain
        //    Visible immediately on adjacent/dragging pages and while the Short initializes;
        //    snaps off in 0ms the instant isVideoReadyForDisplay == true for this Short.
        if (!isVideoReadyForThisPage) {
            AsyncImage(
                model = thumbnailRequest,
                contentDescription = short.title.ifBlank { "Short thumbnail" },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("shorts_thumbnail_curtain_${short.videoId}")
            )
        }

        // 2. Cooperative Tap (Play/Pause) + Hold (2x Speed) Gesture Layer
        //    Never consumes vertical drag gestures so VerticalPager scrolling stays 60fps silky.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(short.videoId) {
                    val touchSlop = viewConfiguration.touchSlop
                    val holdDelayMs = 280L
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        val downPos = down.position
                        val downStartMs = SystemClock.uptimeMillis()
                        var holding2x = false
                        var movedPastSlop = false

                        try {
                            while (true) {
                                val event = if (!holding2x && !movedPastSlop && currentIsSettled) {
                                    val elapsed = SystemClock.uptimeMillis() - downStartMs
                                    val remaining = (holdDelayMs - elapsed).coerceAtLeast(1L)
                                    withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                } else {
                                    awaitPointerEvent()
                                }

                                if (event == null) {
                                    if (!movedPastSlop && currentIsSettled) {
                                        holding2x = true
                                        currentOnHold2x(true)
                                    }
                                    continue
                                }

                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (!holding2x && !movedPastSlop && !change.isConsumed && currentIsSettled) {
                                        currentOnSingleTap()
                                    }
                                    break
                                }

                                val dist = hypot(
                                    (change.position.x - downPos.x).toDouble(),
                                    (change.position.y - downPos.y).toDouble()
                                ).toFloat()
                                if (dist > touchSlop) {
                                    movedPastSlop = true
                                    if (!holding2x) {
                                        // Release control to VerticalPager immediately
                                        break
                                    }
                                }
                            }
                        } finally {
                            if (holding2x) {
                                currentOnHold2x(false)
                            }
                        }
                    }
                }
        )

        // 3. Subtle Bottom Readability Gradient Scrim (strictly behind lower metadata, never opaque over video)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x66000000),
                            Color(0xCC000000)
                        )
                    )
                )
        )

        // 4. Persistent subtle Pause emblem when user intentionally paused an active Short
        if (isVideoReadyForThisPage && !isPlaying) {
            Surface(
                shape = CircleShape,
                color = ShortsFrostedPillBg,
                border = BorderStroke(1.dp, ShortsFrostedBorder),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Paused — tap to resume",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // 5. Compact Retry Card only if playback hits a fatal error on this Short
        if (hasFatalErrorForThisPage) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ShortsFrostedPillBg,
                border = BorderStroke(1.dp, ShortsFrostedBorder),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Couldn't play this Short",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ShortsCrimsonAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onRetryPlayback)
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x33FFFFFF),
                            border = BorderStroke(1.dp, ShortsFrostedBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onSkipToNext)
                        ) {
                            Text(
                                text = "Next Short",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Right-Side Vertical Action Rail (Like, RYD Dislike, Comments, Share)
        val isLiked = commentsState?.videoLikeStatus == VideoLikeStatus.LIKE
        val likeLabel = commentsState?.videoLikeCountText
            ?.takeIf { it.isNotBlank() }
            ?: short.likeCountText.takeIf { it.isNotBlank() }
            ?: if (isLiked) "Liked" else "Like"
        val dislikeLabel = dislikeCountText?.takeIf { it.isNotBlank() } ?: "Dislike"
        val commentsLabel = commentsState?.totalCountText
            ?.takeIf { it.isNotBlank() }
            ?: short.commentCountText.takeIf { it.isNotBlank() }
            ?: "Comments"

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 12.dp, bottom = 26.dp)
        ) {
            ShortActionPillButton(
                icon = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                label = likeLabel,
                contentDescription = if (isLiked) "Unlike Short" else "Like Short",
                iconTint = if (isLiked) ShortsCrimsonAccent else Color.White,
                borderColor = if (isLiked) ShortsCrimsonAccent.copy(alpha = 0.7f) else ShortsFrostedBorder,
                onClick = onToggleVideoLike,
                testTag = "shorts_like_button"
            )

            ShortActionPillButton(
                icon = Icons.Outlined.ThumbDown,
                label = dislikeLabel,
                contentDescription = "Dislike count $dislikeLabel",
                iconTint = Color.White,
                borderColor = ShortsFrostedBorder,
                onClick = {},
                enabled = false,
                testTag = "shorts_dislike_button"
            )

            ShortActionPillButton(
                icon = Icons.AutoMirrored.Rounded.Comment,
                label = commentsLabel,
                contentDescription = "Open comments",
                iconTint = Color.White,
                borderColor = ShortsFrostedBorder,
                onClick = onOpenComments,
                testTag = "shorts_comments_button"
            )

            ShortActionPillButton(
                icon = Icons.Rounded.Share,
                label = "Share",
                contentDescription = "Share Short",
                iconTint = Color.White,
                borderColor = ShortsFrostedBorder,
                onClick = onShareShort,
                testTag = "shorts_share_button"
            )
        }

        // 7. Bottom-Left Clickable Channel Identity + Short Title
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 14.dp, end = 82.dp, bottom = 24.dp)
        ) {
            val resolvedChannelName = short.channelName.ifBlank { "Creator" }
            val avatarRequest = remember(short.channelAvatarUrl) {
                if (short.channelAvatarUrl.isNotBlank()) {
                    ImageRequest.Builder(context)
                        .data(short.channelAvatarUrl)
                        .size(Size(128, 128))
                        .crossfade(true)
                        .build()
                } else {
                    null
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ShortsFrostedPillBg)
                    .border(1.dp, ShortsFrostedBorder, RoundedCornerShape(999.dp))
                    .clickable(onClick = onOpenChannel)
                    .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("shorts_channel_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E2636))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                ) {
                    if (avatarRequest != null) {
                        AsyncImage(
                            model = avatarRequest,
                            contentDescription = resolvedChannelName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = resolvedChannelName.firstOrNull()?.uppercaseChar()?.toString() ?: "C",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = resolvedChannelName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 210.dp)
                )
            }

            if (short.title.isNotBlank()) {
                Text(
                    text = short.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (short.viewCountText.isNotBlank()) {
                Text(
                    text = short.viewCountText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }

        // 8. Slim Indeterminate Loading Strip at bottom while the settled Short's first frame buffers
        if (isSettledActivePage && !isVideoReadyForThisPage && !hasFatalErrorForThisPage) {
            LinearProgressIndicator(
                color = ShortsCrimsonAccent,
                trackColor = Color.White.copy(alpha = 0.18f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(2.5.dp)
            )
        }
    }
}

@Composable
private fun ShortActionPillButton(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    iconTint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = ShortsFrostedPillBg,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .then(
                    if (enabled) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    }
                )
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = iconTint,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ShortsPlaybackProgressBar(
    progressStateFlow: StateFlow<ShortsProgressState>,
    modifier: Modifier = Modifier
) {
    val progressState by progressStateFlow.collectAsStateWithLifecycle()
    val fraction = if (progressState.durationMs > 0L) {
        (progressState.positionMs.toFloat() / progressState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Box(
        modifier = modifier
            .height(2.5.dp)
            .background(Color.White.copy(alpha = 0.20f))
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .background(ShortsCrimsonAccent)
            )
        }
    }
}
