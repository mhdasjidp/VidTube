package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.Subscriptions
import com.example.MainActivity
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.VidTubeBrandRed
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.browser.CommentSortOrder
import com.example.browser.SubscribedChannel
import com.example.browser.SavedYouTubeAccount
import com.example.browser.VideoFeedCategory
import com.example.browser.VideoLikeStatus
import com.example.browser.WatchProgressStore
import com.example.browser.YouTubeAuthManager
import com.example.browser.YouTubeAuthState
import com.example.browser.YouTubeCommentItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ShieldEmerald
import com.example.update.VidTubeMessagingService

@Immutable
data class CommentRepliesUiState(
    val isExpanded: Boolean = false,
    val isLoading: Boolean = false,
    val replies: List<YouTubeCommentItem> = emptyList(),
    val nextContinuationToken: String? = null,
    val errorText: String? = null
)

@Immutable
data class VideoCommentsUiState(
    val videoId: String = "",
    val isLoadingInitial: Boolean = false,
    val isLoadingMore: Boolean = false,
    val comments: List<YouTubeCommentItem> = emptyList(),
    val totalCountText: String = "",
    val sortOrder: CommentSortOrder = CommentSortOrder.TOP,
    val topCommentsToken: String? = null,
    val newestCommentsToken: String? = null,
    val nextContinuationToken: String? = null,
    val commentsDisabled: Boolean = false,
    val errorMessage: String? = null,
    val repliesByCommentId: Map<String, CommentRepliesUiState> = emptyMap(),
    val createCommentParams: String? = null,
    val isPostingComment: Boolean = false,
    val postErrorMessage: String? = null,
    val postSuccessMessage: String? = null,
    val replyTargetComment: YouTubeCommentItem? = null,
    val videoLikeCountText: String = "",
    val videoLikeCountNumeric: Long = 0L,
    val videoLikeStatus: VideoLikeStatus = VideoLikeStatus.INDIFFERENT,
    val isLikeRequestInFlight: Boolean = false,
    val inFlightCommentLikeIds: Set<String> = emptySet()
)

/**
 * Reusable VidTube reversed minimalist emblem:
 * - Clean horizontal super-rounded squircle rectangle outline with 100% transparent interior
 * - Drawn with a bold, uniform crimson-red stroke (#E60000, crisp rounded joins)
 * - Optically centered solid crimson-red (#E60000) right-pointing play triangle with gently rounded corners
 */
@Composable
fun VidTubeLogoMark(
    modifier: Modifier = Modifier.size(width = 36.dp, height = 26.dp),
    tint: Color = VidTubeBrandRed
) {
    Canvas(modifier = modifier) {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        fun mapX(vx: Float): Float = (w / 2f) + ((vx - 54f) / 56f) * (w * 0.90f)
        fun mapY(vy: Float): Float = (h / 2f) + ((vy - 54f) / 40f) * (h * 0.88f)

        val outlinePath = Path().apply {
            moveTo(mapX(38.5f), mapY(35.4f))
            quadraticTo(mapX(54.0f), mapY(34.5f), mapX(69.5f), mapY(35.4f))
            quadraticTo(mapX(80.6f), mapY(36.1f), mapX(81.2f), mapY(46.5f))
            quadraticTo(mapX(81.6f), mapY(54.0f), mapX(81.2f), mapY(61.5f))
            quadraticTo(mapX(80.6f), mapY(71.9f), mapX(69.5f), mapY(72.6f))
            quadraticTo(mapX(54.0f), mapY(73.5f), mapX(38.5f), mapY(72.6f))
            quadraticTo(mapX(27.4f), mapY(71.9f), mapX(26.8f), mapY(61.5f))
            quadraticTo(mapX(26.4f), mapY(54.0f), mapX(26.8f), mapY(46.5f))
            quadraticTo(mapX(27.4f), mapY(36.1f), mapX(38.5f), mapY(35.4f))
            close()
        }
        val strokePx = (minOf(w / 56f, h / 40f) * 3.5f).coerceAtLeast(1.8.dp.toPx())
        drawPath(
            path = outlinePath,
            color = tint,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val playPath = Path().apply {
            moveTo(mapX(47.5f), mapY(46.2f))
            quadraticTo(mapX(47.5f), mapY(43.8f), mapX(49.6f), mapY(45.0f))
            lineTo(mapX(62.3f), mapY(52.6f))
            quadraticTo(mapX(64.5f), mapY(54.0f), mapX(62.3f), mapY(55.4f))
            lineTo(mapX(49.6f), mapY(63.0f))
            quadraticTo(mapX(47.5f), mapY(64.2f), mapX(47.5f), mapY(61.8f))
            close()
        }
        drawPath(
            path = playPath,
            color = tint,
            style = Fill
        )
    }
}

/**
 * Unobtrusive Account Icon Button placed in the top bar beside Dark Mode and Update buttons.
 * - Signed Out (Guest Mode): minimal outline user icon.
 * - Signed In: circular user avatar (or initial badge).
 */
@Composable
fun VidTubeTopBarAccountButton(
    authState: YouTubeAuthState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val profile = authState.profile

    Surface(
        shape = CircleShape,
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (authState.isSignedIn) colorScheme.primary.copy(alpha = 0.7f) else colorScheme.outlineVariant
        ),
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("videos_top_account_button")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (authState.isSignedIn) {
                val initial = profile?.displayName?.trim()?.firstOrNull()?.uppercaseChar()?.toString() ?: "Y"
                Text(
                    text = initial,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = colorScheme.primary
                )
                if (!profile?.avatarUrl.isNullOrBlank()) {
                    val accountAvatarRequest = remember(profile.avatarUrl) {
                        ImageRequest.Builder(context)
                            .data(profile.avatarUrl)
                            .size(128, 128)
                            .precision(Precision.INEXACT)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = accountAvatarRequest,
                        contentDescription = profile.displayName.ifBlank { "Signed in account" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = "Guest Mode Account (Login is optional)",
                    tint = colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

/**
 * In-Tree Account Card Overlay (never uses ModalBottomSheet, DropdownMenu, or Popup).
 * - Signed Out (Guest Mode): shows `"Browsing in Guest Mode (Login is optional)"` with
 *   **"Sign in with Google"** and **"Continue as Guest"** / Close buttons.
 * - Signed In: shows avatar, display name, handle, quick jumps (**My Feed**, **Subscriptions**,
 *   **History**, **Watch Later**, **Liked**), and a **Sign Out** button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VidTubeOptionalAccountCardOverlay(
    authState: YouTubeAuthState,
    onDismiss: () -> Unit,
    onStartSignIn: () -> Unit,
    onSelectPersonalCategory: (VideoFeedCategory) -> Unit,
       onSignOut: () -> Unit,
    onShowStatusNotice: (String) -> Unit = {},
    onAddAnotherAccount: () -> Unit = {},
    onSwitchAccount: (String) -> Unit = {},
    onRemoveSavedAccount: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colorScheme = MaterialTheme.colorScheme
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val playerUiState by NativeYouTubePlayerEngine.state.collectAsStateWithLifecycle()
    val pipEnabled by MainActivity.pipEnabledState.collectAsStateWithLifecycle()
    val hdThumbnailsEnabled by MainActivity.hdThumbnailsEnabledState.collectAsStateWithLifecycle()
    val autoplayNextEnabled by MainActivity.autoplayNextEnabledState.collectAsStateWithLifecycle()
        val autoClearCacheOnExit by MainActivity.autoClearCacheOnExitState.collectAsStateWithLifecycle()
    val resumePlaybackEnabled by WatchProgressStore.resumeEnabled.collectAsStateWithLifecycle()

    LaunchedEffect(context) {
        NativeYouTubePlayerEngine.ensurePreferencesInitialized(context)
        MainActivity.isPipEnabled(context)
        MainActivity.isHdThumbnailsEnabled(context)
        MainActivity.isAutoplayNextEnabled(context)
    MainActivity.isAutoClearCacheOnExitEnabled(context)
        WatchProgressStore.initialize(context)
        WatchProgressStore.isResumePlaybackEnabled(context)
    }

    fun checkIsBatteryUnrestricted(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return true
        return runCatching {
            val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
            pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
        }.getOrDefault(false)
    }

    var isBatteryUnrestricted by remember(context) {
        mutableStateOf(checkIsBatteryUnrestricted(context))
    }
    var instantUpdateAlertsEnabled by remember(context) {
        mutableStateOf(VidTubeMessagingService.isInstantUpdateAlertsEnabled(context))
    }
    var isAboutVidTubeVisible by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isBatteryUnrestricted = checkIsBatteryUnrestricted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun openBatteryOptimizationSettings(ctx: Context) {
        val openedIgnoreList = runCatching {
            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!openedIgnoreList) {
            runCatching {
                val appDetailsIntent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${ctx.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                ctx.startActivity(appDetailsIntent)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("vidtube_account_card_overlay")
    ) {
        val maxCardHeight = (maxHeight * 0.78f).coerceAtLeast(220.dp)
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
                .testTag("vidtube_account_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header Row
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
                                text = if (authState.isSignedIn) "YouTube Account" else "Guest Mode",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = if (authState.isSignedIn) {
                                    "SIGNED IN • PERSONALIZED FEED"
                                } else {
                                    "100% OPTIONAL SIGN-IN"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = colorScheme.primary
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHigh)
                            .testTag("vidtube_account_card_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close account card",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(14.dp))

                if (!authState.isSignedIn) {
                    // Guest Mode View
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Browsing in Guest Mode (Login is optional)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                color = colorScheme.onSurface,
                                modifier = Modifier.testTag("vidtube_guest_mode_status_text")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ad-free video streaming, search, background audio, and reading video comments & replies work completely without signing in. Sign in only if you want your personal Subscriptions, History, Watch Later, Liked playlists, or to post likes & comments.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                ),
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    if (authState.savedAccounts.isNotEmpty()) {
                        VidTubeSavedAccountsSection(
                            savedAccounts = authState.savedAccounts,
                            activeAccountId = authState.activeAccountId,
                            isSignedIn = false,
                            onSwitchAccount = onSwitchAccount,
                            onRemoveSavedAccount = onRemoveSavedAccount,
                            onAddAnotherAccount = null
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }


                    Button(
                        onClick = onStartSignIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("vidtube_sign_in_with_google_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("vidtube_continue_as_guest_button")
                    ) {
                        Text(
                            text = "Continue as Guest",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = colorScheme.onSurface
                        )
                    }
                } else {
                    // Signed-In View
                    val profile = authState.profile
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceVariant)
                                    .border(1.dp, colorScheme.primary, CircleShape)
                            ) {
                                val initial = profile?.displayName?.trim()?.firstOrNull()?.uppercaseChar()?.toString() ?: "Y"
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary
                                )
                                if (!profile?.avatarUrl.isNullOrBlank()) {
                                    val profileAvatarRequest = remember(profile.avatarUrl) {
                                        ImageRequest.Builder(context)
                                            .data(profile.avatarUrl)
                                            .size(128, 128)
                                            .precision(Precision.INEXACT)
                                            .crossfade(false)
                                            .build()
                                    }
                                    AsyncImage(
                                        model = profileAvatarRequest,
                                        contentDescription = profile.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName ?: "YouTube Account",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = profile?.handle?.ifBlank { "Signed in with Google" } ?: "Signed in with Google",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (authState.isFetchingProfile) {
                                CircularProgressIndicator(
                                    color = colorScheme.primary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    VidTubeSavedAccountsSection(
                        savedAccounts = authState.savedAccounts,
                        activeAccountId = authState.activeAccountId,
                        isSignedIn = true,
                        onSwitchAccount = onSwitchAccount,
                        onRemoveSavedAccount = onRemoveSavedAccount,
                        onAddAnotherAccount = onAddAnotherAccount
                    )

                    Spacer(modifier = Modifier.height(14.dp))


                    Text(
                        text = "YOUR YOUTUBE LIBRARY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp
                        ),
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val quickJumps = listOf(
                        Triple(VideoFeedCategory.HOME, "My Feed", Icons.Rounded.Home),
                        Triple(VideoFeedCategory.SUBSCRIPTIONS, "Subscriptions", Icons.Rounded.Subscriptions),
                        Triple(VideoFeedCategory.MUSIC, "Music", Icons.Rounded.MusicNote),
                        Triple(VideoFeedCategory.HISTORY, "History", Icons.Rounded.History),
                        Triple(VideoFeedCategory.WATCH_LATER, "Watch Later", Icons.Rounded.BookmarkBorder),
                        Triple(VideoFeedCategory.LIKED, "Liked", Icons.Rounded.FavoriteBorder)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickJumps.forEach { (category, title, icon) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSelectPersonalCategory(category)
                                    }
                                    .testTag("vidtube_quick_jump_${category.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("vidtube_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sign Out (Return to Guest Mode)",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                // Smooth Audio Fade toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (playerUiState.audioFadeEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            NativeYouTubePlayerEngine.setAudioFadeEnabled(
                                context,
                                !playerUiState.audioFadeEnabled
                            )
                        }
                        .testTag("vidtube_smooth_audio_fade_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = if (playerUiState.audioFadeEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Smooth Audio Fade",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Gently fade audio when pausing or switching videos",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = playerUiState.audioFadeEnabled,
                            onCheckedChange = { enabled ->
                                NativeYouTubePlayerEngine.setAudioFadeEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_smooth_audio_fade_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Instant Update Alerts (FCM topic subscription) toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (instantUpdateAlertsEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val nextEnabled = !instantUpdateAlertsEnabled
                            instantUpdateAlertsEnabled = nextEnabled
                            VidTubeMessagingService.setInstantUpdateAlertsEnabled(context, nextEnabled)
                        }
                        .testTag("vidtube_instant_update_alerts_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (instantUpdateAlertsEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Instant Update Alerts",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Get notified immediately when a new VidTube build is live",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = instantUpdateAlertsEnabled,
                            onCheckedChange = { enabled ->
                                instantUpdateAlertsEnabled = enabled
                                VidTubeMessagingService.setInstantUpdateAlertsEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_instant_update_alerts_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Picture-in-Picture toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (pipEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            MainActivity.setPipEnabled(context, !pipEnabled)
                        }
                        .testTag("vidtube_pip_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureInPictureAlt,
                                contentDescription = null,
                                tint = if (pipEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Picture-in-Picture",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Float playing videos in a small window when switching apps",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = pipEnabled,
                            onCheckedChange = { enabled ->
                                MainActivity.setPipEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_pip_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Resume Playback toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (resumePlaybackEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            WatchProgressStore.setResumePlaybackEnabled(context, !resumePlaybackEnabled)
                        }
                        .testTag("vidtube_resume_playback_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = if (resumePlaybackEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Resume Playback",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Pick up partially watched videos where you left off",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = resumePlaybackEnabled,
                            onCheckedChange = { enabled ->
                                WatchProgressStore.setResumePlaybackEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_resume_playback_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Background Data Saver (144p) toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (playerUiState.backgroundDataSaverEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            NativeYouTubePlayerEngine.setBackgroundDataSaverEnabled(
                                context,
                                !playerUiState.backgroundDataSaverEnabled
                            )
                        }
                        .testTag("vidtube_background_data_saver_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DataSaverOn,
                                contentDescription = null,
                                tint = if (playerUiState.backgroundDataSaverEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Background Data Saver (144p)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Drop video to 144p in background and Music mode while keeping full audio quality",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = playerUiState.backgroundDataSaverEnabled,
                            onCheckedChange = { enabled ->
                                NativeYouTubePlayerEngine.setBackgroundDataSaverEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_background_data_saver_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // HD Thumbnails (720p) toggle inside the Account / Settings sheet (default OFF)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (hdThumbnailsEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            MainActivity.setHdThumbnailsEnabled(
                                context,
                                !hdThumbnailsEnabled
                            )
                        }
                        .testTag("vidtube_hd_thumbnails_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = null,
                                tint = if (hdThumbnailsEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "HD Thumbnails",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Load crisp 720p thumbnails (uses more data)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = hdThumbnailsEnabled,
                            onCheckedChange = { enabled ->
                                MainActivity.setHdThumbnailsEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_hd_thumbnails_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Autoplay Next toggle inside the Account / Settings sheet (default ON)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (autoplayNextEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            MainActivity.setAutoplayNextEnabled(
                                context,
                                !autoplayNextEnabled
                            )
                        }
                        .testTag("vidtube_autoplay_next_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = if (autoplayNextEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Autoplay Next",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Automatically play the next video when the current one ends",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = autoplayNextEnabled,
                            onCheckedChange = { enabled ->
                                MainActivity.setAutoplayNextEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_autoplay_next_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Player Swipe & 2x Gestures toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (playerUiState.playerGesturesEnabled) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            NativeYouTubePlayerEngine.setPlayerGesturesEnabled(
                                context,
                                !playerUiState.playerGesturesEnabled
                            )
                        }
                        .testTag("vidtube_player_gestures_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = if (playerUiState.playerGesturesEnabled) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Player Swipe & 2x Gestures",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Swipe left for brightness, right for volume, or hold for 2x speed",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = playerUiState.playerGesturesEnabled,
                            onCheckedChange = { enabled ->
                                NativeYouTubePlayerEngine.setPlayerGesturesEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_player_gestures_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                // Auto-Clear Cache on Exit toggle inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (autoClearCacheOnExit) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            MainActivity.setAutoClearCacheOnExitEnabled(
                                context,
                                !autoClearCacheOnExit
                            )
                        }
                        .testTag("vidtube_auto_clear_cache_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = if (autoClearCacheOnExit) ShieldEmerald else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-Clear Cache on Exit",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "Automatically clear thumbnail & temporary cache when exiting with Back key",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = autoClearCacheOnExit,
                            onCheckedChange = { enabled ->
                                MainActivity.setAutoClearCacheOnExitEnabled(context, enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ShieldEmerald
                            ),
                            modifier = Modifier.testTag("vidtube_auto_clear_cache_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))


                // Compact "Background Audio Stability" status row inside the Account / Settings sheet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (isBatteryUnrestricted) {
                            ShieldEmerald.copy(alpha = 0.45f)
                        } else {
                            colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            openBatteryOptimizationSettings(context)
                        }
                        .testTag("vidtube_background_audio_stability_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isBatteryUnrestricted) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.BatterySaver
                                },
                                contentDescription = null,
                                tint = if (isBatteryUnrestricted) ShieldEmerald else colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Background Audio Stability",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBatteryUnrestricted) {
                                        "Unrestricted (Optimal)"
                                    } else {
                                        "Tap to disable battery throttling"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isBatteryUnrestricted) {
                                        ShieldEmerald
                                    } else {
                                        colorScheme.primary
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // "About VidTube" row at the very bottom of Settings
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isAboutVidTubeVisible = true }
                        .testTag("vidtube_settings_about_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "About VidTube",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open About VidTube",
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = isAboutVidTubeVisible,
        enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        exit = fadeOut(tween(140)) +
            scaleOut(
                targetScale = 0.96f,
                animationSpec = tween(140)
            ),
        modifier = Modifier.fillMaxSize()
    ) {
        VidTubeAboutOverlay(
            onDismiss = { isAboutVidTubeVisible = false },
            onShowStatusNotice = onShowStatusNotice
        )
    }
    }
}

/**
 * Isolated, temporary in-tree Google Sign-In WebView overlay (completely separate from [BackgroundAwareWebView]
 * so active video/audio playback is never disturbed).
 *
 * - Strips `; wv` and `Version/4.0` from User-Agent (`403 disallowed_useragent` fix).
 * - Automatically detects YouTube session cookies (`SAPISID` + `SID`) upon redirect to `m.youtube.com` / `www.youtube.com`,
 *   flushes `CookieManager`, destroys the temporary sign-in WebView cleanly, and refreshes the personalized Home feed.
 */
 @Composable
private fun VidTubeSavedAccountsSection(
    savedAccounts: List<SavedYouTubeAccount>,
    activeAccountId: String?,
    isSignedIn: Boolean,
    onSwitchAccount: (String) -> Unit,
    onRemoveSavedAccount: (String) -> Unit,
    onAddAnotherAccount: (() -> Unit)?
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isSignedIn) "ACCOUNTS" else "SAVED ACCOUNTS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            ),
            color = colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            savedAccounts.forEach { account ->
                val isActive = isSignedIn && account.id == activeAccountId
                val initial = account.profile.displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Y"

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isActive) {
                        colorScheme.primary.copy(alpha = 0.12f)
                    } else {
                        colorScheme.surfaceContainerHigh
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isActive) colorScheme.primary.copy(alpha = 0.65f) else colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (!isActive) {
                                onSwitchAccount(account.id)
                            }
                        }
                        .testTag("vidtube_saved_account_row_${account.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 9.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceVariant)
                                .border(
                                    1.dp,
                                    if (isActive) colorScheme.primary else colorScheme.outlineVariant,
                                    CircleShape
                                )
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.primary
                            )
                            if (account.profile.avatarUrl.isNotBlank()) {
                                val avatarReq = remember(account.profile.avatarUrl) {
                                    ImageRequest.Builder(context)
                                        .data(account.profile.avatarUrl)
                                        .size(96, 96)
                                        .precision(Precision.INEXACT)
                                        .crossfade(false)
                                        .build()
                                }
                                AsyncImage(
                                    model = avatarReq,
                                    contentDescription = account.profile.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = account.profile.displayName,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (account.profile.handle.isNotBlank()) {
                                Text(
                                    text = account.profile.handle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active account",
                                tint = ShieldEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            IconButton(
                                onClick = { onRemoveSavedAccount(account.id) },
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("vidtube_remove_saved_account_${account.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove saved account",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (onAddAnotherAccount != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAddAnotherAccount)
                        .testTag("vidtube_add_another_account_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add another Google account",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            color = colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VidTubeOptionalGoogleSignInOverlay(
    onCancelStayGuest: () -> Unit,
    onSignInCompleted: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var pageProgress by remember { mutableFloatStateOf(0.1f) }
    var isLoadingPage by remember { mutableStateOf(true) }
    var hasCompletedSignIn by remember { mutableStateOf(false) }

    val loginWebView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = true
                loadsImagesAutomatically = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                // CRITICAL (`403 disallowed_useragent` fix): clean Android Chrome UA without `; wv` or `Version/4.0`
                userAgentString = YouTubeAuthManager.sanitizeUserAgentForGoogleLogin(userAgentString)
            }
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(this, true)
        }
    }

    fun checkIfYouTubeSessionEstablished(url: String?): Boolean {
        if (hasCompletedSignIn) return true
        val cleanUrl = url.orEmpty().lowercase()
        val isOnYouTubeHost = cleanUrl.startsWith("https://m.youtube.com") ||
            cleanUrl.startsWith("https://www.youtube.com") ||
            cleanUrl.startsWith("https://youtube.com")
        if (isOnYouTubeHost && YouTubeAuthManager.isSignedIn()) {
            hasCompletedSignIn = true
            runCatching {
                CookieManager.getInstance().flush()
                loginWebView.stopLoading()
                loginWebView.onPause()
                loginWebView.loadUrl("about:blank")
            }
            onSignInCompleted()
            return true
        }
        return false
    }

    DisposableEffect(loginWebView) {
        loginWebView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                pageProgress = (newProgress / 100f).coerceIn(0.05f, 1f)
                isLoadingPage = newProgress < 95
            }
        }
        loginWebView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val targetUrl = request?.url?.toString()
                if (checkIfYouTubeSessionEstablished(targetUrl)) {
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                isLoadingPage = true
                checkIfYouTubeSessionEstablished(url)
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                super.doUpdateVisitedHistory(view, url, isReload)
                checkIfYouTubeSessionEstablished(url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                isLoadingPage = false
                runCatching { CookieManager.getInstance().flush() }
                checkIfYouTubeSessionEstablished(url)
            }
        }

        loginWebView.loadUrl(YouTubeAuthManager.GOOGLE_YOUTUBE_SIGN_IN_URL)

        onDispose {
            runCatching {
                loginWebView.stopLoading()
                loginWebView.onPause()
                loginWebView.loadUrl("about:blank")
                loginWebView.clearHistory()
                loginWebView.removeAllViews()
                (loginWebView.parent as? ViewGroup)?.removeView(loginWebView)
                loginWebView.destroy()
            }
        }
    }

    BackHandler {
        if (loginWebView.canGoBack()) {
            loginWebView.goBack()
        } else {
            onCancelStayGuest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .testTag("vidtube_google_signin_webview_overlay")
    ) {
        // Top Header with Back/Close to abort sign-in anytime and stay in Guest Mode
        Surface(
            color = colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onCancelStayGuest,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceContainerHigh)
                                .testTag("vidtube_signin_cancel_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Cancel sign-in and stay in Guest Mode",
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Optional Google Sign-In",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "accounts.google.com • Close anytime to stay in Guest Mode",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCancelStayGuest)
                            .testTag("vidtube_signin_stay_guest_pill")
                    ) {
                        Text(
                            text = "Stay Guest",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }

                if (isLoadingPage) {
                    LinearProgressIndicator(
                        progress = { pageProgress },
                        color = colorScheme.primary,
                        trackColor = colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                    )
                } else {
                    HorizontalDivider(color = colorScheme.outlineVariant)
                }
            }
        }

        AndroidView(
            factory = { loginWebView },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

/**
 * Sleek Comments Preview Card rendered below the video title/channel info (and above "Up Next").
 * - Shows `"Comments • <count>"` and the top comment snippet, or `"Comments are turned off"` / `"No comments yet"`.
 * - Includes a YouTube-style `"Add a comment..."` bar with the signed-in user's avatar/initial (or Guest icon)
 *   so users can tap to compose a comment directly.
 */
@Composable
fun VidTubeCommentsPreviewCard(
    commentsState: VideoCommentsUiState,
    authState: YouTubeAuthState,
    onOpenCommentsPanel: () -> Unit,
    onOpenComposerInPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val topComment = commentsState.comments.firstOrNull()

    val countBadgeText = when {
        commentsState.totalCountText.isNotBlank() -> {
            val cleaned = commentsState.totalCountText
                .replace("Comments", "", ignoreCase = true)
                .replace("Comment", "", ignoreCase = true)
                .trim()
            if (cleaned.isNotBlank()) "Comments • $cleaned" else "Comments"
        }
        commentsState.comments.isNotEmpty() -> "Comments • ${commentsState.comments.size}+"
        else -> "Comments"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !commentsState.commentsDisabled) {
                onOpenCommentsPanel()
            }
            .testTag("watch_comments_preview_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Comment,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = countBadgeText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }

                if (!commentsState.commentsDisabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View all",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Open comments panel",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                commentsState.isLoadingInitial -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colorScheme.primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Loading comments...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                commentsState.commentsDisabled -> {
                    Text(
                        text = "Comments are turned off",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }

                topComment != null -> {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CommentAvatarBadge(
                            avatarUrl = topComment.authorAvatarUrl,
                            authorName = topComment.authorName,
                            sizeDp = 26
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = buildString {
                                    append(topComment.authorName)
                                    if (topComment.publishedTimeText.isNotBlank()) {
                                        append(" • ")
                                        append(topComment.publishedTimeText)
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp
                                ),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = topComment.contentText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                commentsState.errorMessage != null -> {
                    Text(
                        text = "Tap to load comments",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }

                else -> {
                    Text(
                        text = "No comments yet",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!commentsState.commentsDisabled) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenComposerInPanel() }
                        .testTag("watch_preview_add_comment_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        if (authState.isSignedIn) {
                            CommentAvatarBadge(
                                avatarUrl = authState.avatarUrl,
                                authorName = authState.accountName.ifBlank { "Y" },
                                sizeDp = 24
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.surfaceVariant)
                                    .border(1.dp, colorScheme.outlineVariant, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonOutline,
                                    contentDescription = null,
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = "Add a comment...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * In-Tree Compose Comments Panel anchored directly below the active 16:9 video player (or in the right pane on tablets).
 * NEVER uses ModalBottomSheet, DropdownMenu, or Popup so video playback and fullscreen remain 100% undisturbed.
 *
 * Includes:
 * - YouTube-style `"Add a comment..."` bar at the top of the panel with the signed-in user's avatar/initial (or Guest icon).
 * - Multi-line inline comment & reply composer that rises above the soft keyboard (`Modifier.imePadding()`) without
 *   detaching or shrinking [BackgroundAwareWebView].
 * - Compact **Reply** button on each comment card that targets the composer (`Replying to @author`).
 * - Friendly non-blocking Guest sign-in prompt with a one-tap **Sign In** button when in Guest mode.
 */
@Composable
fun VidTubeInTreeCommentsPanel(
    commentsState: VideoCommentsUiState,
    authState: YouTubeAuthState,
    autoFocusComposer: Boolean = false,
    onConsumeAutoFocusComposer: () -> Unit = {},
    onClosePanel: () -> Unit,
    onSelectSortOrder: (CommentSortOrder) -> Unit,
    onLoadMoreComments: () -> Unit,
    onToggleReplies: (YouTubeCommentItem) -> Unit,
    onLoadMoreReplies: (YouTubeCommentItem, String) -> Unit,
    onRetryInitial: () -> Unit,
    onStartSignIn: () -> Unit = {},
    onSubmitComment: (String) -> Unit = {},
    onSelectReplyTarget: (YouTubeCommentItem?) -> Unit = {},
    onSubmitReply: (YouTubeCommentItem, String) -> Unit = { _, _ -> },
    onClearPostNotice: () -> Unit = {},
    onToggleCommentLike: (YouTubeCommentItem, String?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    var isComposerExpanded by rememberSaveable(commentsState.videoId) { mutableStateOf(false) }
    var draftCommentText by rememberSaveable(commentsState.videoId) { mutableStateOf("") }
    var showGuestCommentSignInPrompt by rememberSaveable(commentsState.videoId) { mutableStateOf(false) }
    var guestPromptMessage by rememberSaveable(commentsState.videoId) {
        mutableStateOf("Sign in to post comments and replies")
    }
    val composerFocusRequester = remember { FocusRequester() }

    LaunchedEffect(autoFocusComposer, authState.isSignedIn) {
        if (autoFocusComposer) {
            onConsumeAutoFocusComposer()
            if (authState.isSignedIn) {
                isComposerExpanded = true
            } else {
                guestPromptMessage = "Sign in to post comments and replies"
                showGuestCommentSignInPrompt = true
            }
        }
    }

    LaunchedEffect(commentsState.replyTargetComment, authState.isSignedIn) {
        if (commentsState.replyTargetComment != null) {
            if (authState.isSignedIn) {
                isComposerExpanded = true
            } else {
                showGuestCommentSignInPrompt = true
            }
        }
    }

    LaunchedEffect(isComposerExpanded) {
        if (isComposerExpanded && authState.isSignedIn) {
            runCatching { composerFocusRequester.requestFocus() }
        }
    }

    // Clear draft text automatically when a post succeeds
    LaunchedEffect(commentsState.postSuccessMessage) {
        if (!commentsState.postSuccessMessage.isNullOrBlank()) {
            draftCommentText = ""
            isComposerExpanded = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .imePadding()
            .testTag("watch_in_tree_comments_panel")
    ) {
        // Panel Header Bar: Title + Count, Top / Newest Sort Pills, and Close Button
        Surface(
            color = colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Comment,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Comments",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = colorScheme.onSurface
                        )
                        if (commentsState.totalCountText.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = commentsState.totalCountText
                                        .replace("Comments", "", ignoreCase = true)
                                        .replace("Comment", "", ignoreCase = true)
                                        .trim()
                                        .ifBlank { commentsState.totalCountText },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    // Top / Newest Sort Pills + Compact 32.dp Close Button with 8.dp separation
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CommentSortOrder.entries.forEach { order ->
                            val isSelected = commentsState.sortOrder == order
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) colorScheme.primary else colorScheme.surfaceContainerHigh,
                                animationSpec = tween(170, easing = FastOutSlowInEasing),
                                label = "comment_sort_pill_bg"
                            )
                            val pillContent by animateColorAsState(
                                targetValue = if (isSelected) colorScheme.onPrimary else colorScheme.onSurface,
                                animationSpec = tween(170, easing = FastOutSlowInEasing),
                                label = "comment_sort_pill_fg"
                            )
                            val pillBorder by animateColorAsState(
                                targetValue = if (isSelected) colorScheme.primary else colorScheme.outlineVariant,
                                animationSpec = tween(170, easing = FastOutSlowInEasing),
                                label = "comment_sort_pill_border"
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = pillBg,
                                border = BorderStroke(1.dp, pillBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (!isSelected) {
                                            onSelectSortOrder(order)
                                        }
                                    }
                                    .testTag("comments_sort_pill_${order.name.lowercase()}")
                            ) {
                                Text(
                                    text = order.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    color = pillContent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colorScheme.surfaceContainerHigh)
                                .border(1.dp, colorScheme.outlineVariant, CircleShape)
                                .clickable(onClick = onClosePanel)
                                .testTag("comments_panel_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close comments",
                                tint = colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // YouTube-style "Add a comment..." bar & inline multi-line composer at the top of the Comments section
                if (!commentsState.commentsDisabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        if (showGuestCommentSignInPrompt && !authState.isSignedIn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .testTag("comments_guest_signin_prompt")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = guestPromptMessage,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colorScheme.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                showGuestCommentSignInPrompt = false
                                                onStartSignIn()
                                            }
                                            .testTag("comments_guest_signin_action_button")
                                    ) {
                                        Text(
                                            text = "Sign In",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            ),
                                            color = colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = {
                                            showGuestCommentSignInPrompt = false
                                            onSelectReplyTarget(null)
                                        },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss sign-in prompt",
                                            tint = colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!commentsState.postErrorMessage.isNullOrBlank() || !commentsState.postSuccessMessage.isNullOrBlank()) {
                            val isError = !commentsState.postErrorMessage.isNullOrBlank()
                            val noticeText = commentsState.postErrorMessage ?: commentsState.postSuccessMessage.orEmpty()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isError) {
                                    colorScheme.primary.copy(alpha = 0.12f)
                                } else {
                                    ShieldEmerald.copy(alpha = 0.14f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isError) colorScheme.primary.copy(alpha = 0.4f) else ShieldEmerald.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clickable { onClearPostNotice() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = noticeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = if (isError) colorScheme.primary else ShieldEmerald,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss notice",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        if (!isComposerExpanded || !authState.isSignedIn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onClearPostNotice()
                                        if (authState.isSignedIn) {
                                            isComposerExpanded = true
                                        } else {
                                            guestPromptMessage = "Sign in to post comments and replies"
                                            showGuestCommentSignInPrompt = true
                                        }
                                    }
                                    .testTag("comments_panel_add_comment_bar")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    if (authState.isSignedIn) {
                                        CommentAvatarBadge(
                                            avatarUrl = authState.avatarUrl,
                                            authorName = authState.accountName.ifBlank { "Y" },
                                            sizeDp = 28
                                        )
                                    } else {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(colorScheme.surfaceVariant)
                                                .border(1.dp, colorScheme.outlineVariant, CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PersonOutline,
                                                contentDescription = null,
                                                tint = colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (commentsState.replyTargetComment != null) {
                                            "Replying to ${commentsState.replyTargetComment.authorName}..."
                                        } else {
                                            "Add a comment..."
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            // Expanded Inline Comment / Reply Composer (Signed-In)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("comments_inline_composer_box")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp)
                                ) {
                                    val replyTarget = commentsState.replyTargetComment
                                    if (replyTarget != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                                                    contentDescription = null,
                                                    tint = colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Replying to ${replyTarget.authorName}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp
                                                    ),
                                                    color = colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { onSelectReplyTarget(null) },
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Cancel reply target",
                                                    tint = colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CommentAvatarBadge(
                                            avatarUrl = authState.avatarUrl,
                                            authorName = authState.accountName.ifBlank { "Y" },
                                            sizeDp = 30
                                        )
                                        Spacer(modifier = Modifier.width(9.dp))
                                        OutlinedTextField(
                                            value = draftCommentText,
                                            onValueChange = { draftCommentText = it },
                                            placeholder = {
                                                Text(
                                                    text = if (replyTarget != null) {
                                                        "Add a reply..."
                                                    } else {
                                                        "Add a comment..."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp)
                                                )
                                            },
                                            minLines = 1,
                                            maxLines = 4,
                                            enabled = !commentsState.isPostingComment,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = colorScheme.primary,
                                                unfocusedBorderColor = colorScheme.outlineVariant,
                                                focusedContainerColor = colorScheme.surface,
                                                unfocusedContainerColor = colorScheme.surface
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .focusRequester(composerFocusRequester)
                                                .testTag("comments_composer_text_field")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.End,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(enabled = !commentsState.isPostingComment) {
                                                    isComposerExpanded = false
                                                    onSelectReplyTarget(null)
                                                }
                                        ) {
                                            Text(
                                                text = "Cancel",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        val canSend = draftCommentText.trim().isNotEmpty() && !commentsState.isPostingComment
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (canSend) colorScheme.primary else colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(9.dp))
                                                .clickable(enabled = canSend) {
                                                    val textToSend = draftCommentText.trim()
                                                    if (textToSend.isNotEmpty()) {
                                                        if (replyTarget != null) {
                                                            onSubmitReply(replyTarget, textToSend)
                                                        } else {
                                                            onSubmitComment(textToSend)
                                                        }
                                                    }
                                                }
                                                .testTag("comments_composer_send_button")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            ) {
                                                if (commentsState.isPostingComment) {
                                                    CircularProgressIndicator(
                                                        color = colorScheme.onPrimary,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Posting...",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = colorScheme.onPrimary
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                                        contentDescription = "Post comment",
                                                        tint = if (canSend) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = if (replyTarget != null) "Reply" else "Post",
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp
                                                        ),
                                                        color = if (canSend) colorScheme.onPrimary else colorScheme.onSurfaceVariant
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

                HorizontalDivider(color = colorScheme.outlineVariant)
            }
        }

        // Body Content
        when {
            commentsState.isLoadingInitial -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = colorScheme.primary,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Loading comments...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            commentsState.commentsDisabled -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Comments are turned off for this video.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            commentsState.errorMessage != null && commentsState.comments.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = commentsState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = onRetryInitial) {
                            Text("Retry")
                        }
                    }
                }
            }

            commentsState.comments.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "No comments yet. Be the first to comment!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                val commentsListState = rememberLazyListState()
                val currentCommentsState by rememberUpdatedState(commentsState)
                val currentOnLoadMoreComments by rememberUpdatedState(onLoadMoreComments)
                LaunchedEffect(commentsListState) {
                    snapshotFlow {
                        val layoutInfo = commentsListState.layoutInfo
                        val totalItems = layoutInfo.totalItemsCount
                        val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                        val nearEnd = totalItems > 0 && lastVisibleIndex >= totalItems - 3
                        nearEnd to totalItems
                    }
                        .distinctUntilChanged()
                        .collect { (nearEnd, _) ->
                            val state = currentCommentsState
                            if (nearEnd &&
                                !state.isLoadingInitial &&
                                !state.isLoadingMore &&
                                !state.nextContinuationToken.isNullOrBlank()
                            ) {
                                currentOnLoadMoreComments()
                            }
                        }
                }
                               LazyColumn(
                    state = commentsListState,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
       modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .testTag("watch_comments_lazy_list")
                ) {
                    items(
                        items = commentsState.comments,
                        key = { "comment_${it.commentId}" },
                        contentType = { "comment_thread" }
                    ) { comment ->
                        val repliesState = commentsState.repliesByCommentId[comment.commentId]
                            ?: CommentRepliesUiState()
                        VidTubeCommentThreadCard(
                            comment = comment,
                            repliesState = repliesState,
                            inFlightCommentLikeIds = commentsState.inFlightCommentLikeIds,
                            onToggleReplies = { onToggleReplies(comment) },
                            onToggleLike = { targetComment, parentId ->
                                if (!authState.isSignedIn) {
                                    guestPromptMessage = "Sign in to like comments and replies"
                                    showGuestCommentSignInPrompt = true
                                }
                                onToggleCommentLike(targetComment, parentId)
                            },
                            onReplyClick = {
                                onClearPostNotice()
                                if (authState.isSignedIn) {
                                    onSelectReplyTarget(comment)
                                    isComposerExpanded = true
                                } else {
                                    onSelectReplyTarget(comment)
                                    guestPromptMessage = "Sign in to post comments and replies"
                                    showGuestCommentSignInPrompt = true
                                }
                            },
                            onLoadMoreReplies = { nextToken ->
                                onLoadMoreReplies(comment, nextToken)
                            }
                        )
                    }

                    if (!commentsState.nextContinuationToken.isNullOrBlank()) {
                        item(
                            key = "load_more_comments_footer",
                            contentType = "loading_footer"
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                if (commentsState.isLoadingMore) {
                                    CircularProgressIndicator(
                                        color = colorScheme.primary,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(26.dp)
                                    )
                                } else {
                                    OutlinedButton(
                                        onClick = onLoadMoreComments,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, colorScheme.outline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("comments_load_more_button")
                                    ) {
                                        Text(
                                            text = "Load more comments",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colorScheme.primary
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

@Composable
private fun VidTubeCommentThreadCard(
    comment: YouTubeCommentItem,
    repliesState: CommentRepliesUiState,
    inFlightCommentLikeIds: Set<String>,
    onToggleReplies: () -> Unit,
    onToggleLike: (YouTubeCommentItem, String?) -> Unit,
    onReplyClick: () -> Unit,
    onLoadMoreReplies: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var isTextExpanded by remember(comment.commentId) { mutableStateOf(false) }
    val isLongComment = comment.contentText.length > 220 || comment.contentText.count { it == '\n' } >= 4

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            if (comment.isPinned) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned comment",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Pinned comment",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = colorScheme.primary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                CommentAvatarBadge(
                    avatarUrl = comment.authorAvatarUrl,
                    authorName = comment.authorName,
                    sizeDp = 34
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = comment.authorName,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (comment.publishedTimeText.isNotBlank()) {
                            Text(
                                text = "• ${comment.publishedTimeText}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = comment.contentText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        ),
                        color = colorScheme.onSurface,
                        maxLines = if (isTextExpanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (isLongComment) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTextExpanded) "Show less" else "Read more",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { isTextExpanded = !isTextExpanded }
                                .padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Like Count, Creator Heart, Compact Reply Button & Expand Replies Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val isCommentLikeInFlight = comment.commentId in inFlightCommentLikeIds
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (comment.isLiked) {
                                colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                Color.Transparent
                            },
                            border = if (comment.isLiked) {
                                BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isCommentLikeInFlight) {
                                    onToggleLike(comment, null)
                                }
                                .testTag("comment_like_button_${comment.commentId}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (comment.isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = if (comment.isLiked) "Unlike comment" else "Like comment",
                                    tint = if (comment.isLiked) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                if (comment.likeCountText.isNotBlank()) {
                                    Text(
                                        text = comment.likeCountText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = if (comment.isLiked) colorScheme.primary else colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (comment.hasCreatorHeart) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Hearted by creator",
                                    tint = VidTubeBrandRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Creator ♥",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Compact Reply button on every comment card
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onReplyClick)
                                .testTag("comment_reply_button_${comment.commentId}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                                    contentDescription = "Reply to ${comment.authorName}",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Reply",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                            }
                        }

                        val hasReplies = !comment.repliesContinuationToken.isNullOrBlank() ||
                            comment.replyCount > 0 ||
                            comment.replyCountText.isNotBlank() ||
                            repliesState.replies.isNotEmpty()

                        if (hasReplies && (!comment.repliesContinuationToken.isNullOrBlank() || repliesState.replies.isNotEmpty())) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onToggleReplies)
                                    .testTag("comment_view_replies_${comment.commentId}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (repliesState.isExpanded) {
                                            Icons.Rounded.ExpandLess
                                        } else {
                                            Icons.Rounded.SubdirectoryArrowRight
                                        },
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    val buttonText = when {
                                        repliesState.isExpanded -> "Hide replies"
                                        comment.replyCountText.isNotBlank() -> {
                                            if (comment.replyCountText.startsWith("View", ignoreCase = true)) {
                                                comment.replyCountText
                                            } else {
                                                "View ${comment.replyCountText}"
                                            }
                                        }
                                        comment.replyCount == 1 -> "View 1 reply"
                                        comment.replyCount > 1 -> "View ${comment.replyCount} replies"
                                        else -> "View replies"
                                    }
                                    Text(
                                        text = buttonText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Expanded Replies List
                    if (repliesState.isExpanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                                .padding(10.dp)
                        ) {
                            repliesState.replies.forEach { reply ->
                                VidTubeReplyItemRow(
                                    reply = reply,
                                    isLikeInFlight = reply.commentId in inFlightCommentLikeIds,
                                    onToggleLike = { onToggleLike(reply, comment.commentId) }
                                )
                            }

                            if (repliesState.isLoading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = colorScheme.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Loading replies...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }
                            } else if (!repliesState.nextContinuationToken.isNullOrBlank()) {
                                Text(
                                    text = "Load more replies",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            onLoadMoreReplies(repliesState.nextContinuationToken)
                                        }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                )
                            } else if (repliesState.errorText != null && repliesState.replies.isEmpty()) {
                                Text(
                                    text = repliesState.errorText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VidTubeReplyItemRow(
    reply: YouTubeCommentItem,
    isLikeInFlight: Boolean,
    onToggleLike: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var isExpanded by remember(reply.commentId) { mutableStateOf(false) }
    val isLong = reply.contentText.length > 180 || reply.contentText.count { it == '\n' } >= 3

    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        CommentAvatarBadge(
            avatarUrl = reply.authorAvatarUrl,
            authorName = reply.authorName,
            sizeDp = 26
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = reply.authorName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (reply.publishedTimeText.isNotBlank()) {
                    Text(
                        text = "• ${reply.publishedTimeText}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = reply.contentText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 17.5.sp
                ),
                color = colorScheme.onSurface,
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis
            )
            if (isLong) {
                Text(
                    text = if (isExpanded) "Show less" else "Read more",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = colorScheme.primary,
                    modifier = Modifier
                        .clickable { isExpanded = !isExpanded }
                        .padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (reply.isLiked) {
                    colorScheme.primary.copy(alpha = 0.14f)
                } else {
                    Color.Transparent
                },
                border = if (reply.isLiked) {
                    BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
                } else {
                    null
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .clickable(enabled = !isLikeInFlight, onClick = onToggleLike)
                    .testTag("reply_like_button_${reply.commentId}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = if (reply.isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = if (reply.isLiked) "Unlike reply" else "Like reply",
                        tint = if (reply.isLiked) colorScheme.primary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    if (reply.likeCountText.isNotBlank()) {
                        Text(
                            text = reply.likeCountText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = if (reply.isLiked) colorScheme.primary else colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentAvatarBadge(
    avatarUrl: String,
    authorName: String,
    sizeDp: Int
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val initial = authorName.trim().removePrefix("@").firstOrNull()?.uppercaseChar()?.toString() ?: "U"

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
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp * 0.42f).sp
            ),
            color = colorScheme.primary
        )
        if (avatarUrl.isNotBlank()) {
            val commentAvatarRequest = remember(avatarUrl) {
                ImageRequest.Builder(context)
                    .data(avatarUrl)
                    .size(128, 128)
                    .precision(Precision.INEXACT)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = commentAvatarRequest,
                contentDescription = authorName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

/**
 * YouTube-style horizontal Subscribed Channels row pinned above the Subscriptions video feed.
 * - First item: **"All"** avatar/pill to view all subscribed channels combined (selected by default).
 * - Next items: circular channel avatars (`56.dp` on phones, `64.dp` on tablets) with `ContentScale.Crop`,
 *   selection ring when active, optional tiny unread indicator dot when `hasNewContent == true`,
 *   and 1-line ellipsized channel name (`maxLines = 1`) centered underneath.
 * - Trailing **"All"** text button on the right edge that opens the in-tree [VidTubeAllSubscribedChannelsOverlay].
 */
@Composable
fun VidTubeSubscribedChannelsStrip(
    channels: List<SubscribedChannel>,
    selectedChannel: SubscribedChannel?,
    isTablet: Boolean,
    onSelectChannel: (SubscribedChannel?) -> Unit,
    onOpenAllChannelsOverlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val avatarSize = if (isTablet) 64.dp else 56.dp
    val itemWidth = if (isTablet) 76.dp else 68.dp

    Surface(
        color = colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("subscriptions_channels_strip")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(start = 14.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clipToBounds()
                ) {
                    // 1. "All" combined Subscriptions item
                    item(
                        key = "subscribed_channel_all_pill",
                        contentType = "channel_all_pill"
                    ) {
                        val isAllSelected = selectedChannel == null
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(itemWidth)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectChannel(null) }
                                .padding(vertical = 4.dp)
                                .testTag("subscribed_channel_item_all")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(avatarSize)
                                    .clip(CircleShape)
                                    .background(
                                        if (isAllSelected) {
                                            colorScheme.primary.copy(alpha = 0.16f)
                                        } else {
                                            colorScheme.surfaceContainerHigh
                                        }
                                    )
                                    .border(
                                        width = if (isAllSelected) 2.dp else 1.dp,
                                        color = if (isAllSelected) colorScheme.primary else colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Subscriptions,
                                    contentDescription = "All Subscriptions",
                                    tint = if (isAllSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(if (isTablet) 26.dp else 22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "All",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = if (isAllSelected) colorScheme.primary else colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 2. Subscribed channel avatars
                    items(
                        items = channels,
                        key = { "subscribed_channel_${it.channelId}" },
                        contentType = { "subscribed_channel_pill" }
                    ) { channel ->
                        val isSelected = selectedChannel?.channelId == channel.channelId
                        val initial = channel.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "C"

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(itemWidth)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isSelected) {
                                        onSelectChannel(null)
                                    } else {
                                        onSelectChannel(channel)
                                    }
                                }
                                .padding(vertical = 4.dp)
                                .testTag("subscribed_channel_item_${channel.channelId}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(avatarSize)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(colorScheme.surfaceContainerHigh)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant,
                                            shape = CircleShape
                                        )
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.primary
                                    )
                                    if (channel.avatarUrl.isNotBlank()) {
                                        val channelAvatarRequest = remember(channel.avatarUrl) {
                                            ImageRequest.Builder(context)
                                                .data(channel.avatarUrl)
                                                .size(128, 128)
                                                .precision(Precision.INEXACT)
                                                .crossfade(false)
                                                .build()
                                        }
                                        AsyncImage(
                                            model = channelAvatarRequest,
                                            contentDescription = channel.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                }

                                // Tiny unread / new-content indicator dot on bottom-end
                                if (channel.hasNewContent && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(2.dp)
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primary)
                                            .border(1.5.dp, colorScheme.surface, CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = channel.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Trailing "All" text button on the right edge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .padding(end = 12.dp, start = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenAllChannelsOverlay)
                        .testTag("subscribed_channels_trailing_all_button")
                ) {
                    Text(
                        text = "All",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
        }
    }
}

/**
 * In-tree scrollable/searchable **All Subscribed Channels** overlay (`widthIn(max = 440.dp)` on tablets)
 * showing every subscribed channel alphabetically when the user taps the trailing **"All"** button.
 */
@Composable
fun VidTubeAllSubscribedChannelsOverlay(
    channels: List<SubscribedChannel>,
    selectedChannel: SubscribedChannel?,
    onSelectChannel: (SubscribedChannel?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    var searchFilter by rememberSaveable { mutableStateOf("") }
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    val sortedFilteredChannels = remember(channels, searchFilter) {
        val sorted = channels.sortedBy { it.title.lowercase() }
        val q = searchFilter.trim().lowercase()
        if (q.isEmpty()) {
            sorted
        } else {
            sorted.filter { it.title.lowercase().contains(q) }
        }
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("all_subscribed_channels_overlay")
    ) {
        val maxCardHeight = (maxHeight * 0.80f).coerceAtLeast(260.dp)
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
                .testTag("all_subscribed_channels_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "All Subscribed Channels",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            ),
                            color = colorScheme.onSurface
                        )
                        Text(
                            text = "${channels.size} CHANNELS • ALPHABETICAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceContainerHigh)
                            .testTag("all_subscribed_channels_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close all subscribed channels",
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    placeholder = {
                        Text(
                            text = "Filter channels...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchFilter.isNotEmpty()) {
                            IconButton(
                                onClick = { searchFilter = "" },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear channel filter",
                                    tint = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("all_subscribed_channels_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    item(
                        key = "all_channels_combined_row",
                        contentType = "channel_all_row"
                    ) {
                        val isAllSelected = selectedChannel == null
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAllSelected) {
                                colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isAllSelected) colorScheme.primary else colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectChannel(null)
                                    onDismiss()
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Subscriptions,
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "All Subscriptions (Combined Feed)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    items(
                        items = sortedFilteredChannels,
                        key = { "all_channel_${it.channelId}" },
                        contentType = { "subscribed_channel_row" }
                    ) { channel ->
                        val isSelected = selectedChannel?.channelId == channel.channelId
                        val initial = channel.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "C"

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) {
                                colorScheme.primary.copy(alpha = 0.14f)
                            } else {
                                colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) colorScheme.primary else colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectChannel(channel)
                                    onDismiss()
                                }
                                .testTag("all_channels_overlay_row_${channel.channelId}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.surfaceVariant)
                                        .border(1.dp, colorScheme.outlineVariant, CircleShape)
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = colorScheme.primary
                                    )
                                    if (channel.avatarUrl.isNotBlank()) {
                                        val listChannelAvatarRequest = remember(channel.avatarUrl) {
                                            ImageRequest.Builder(context)
                                                .data(channel.avatarUrl)
                                                .size(128, 128)
                                                .precision(Precision.INEXACT)
                                                .crossfade(false)
                                                .build()
                                        }
                                        AsyncImage(
                                            model = listChannelAvatarRequest,
                                            contentDescription = channel.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = channel.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                if (channel.hasNewContent) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(colorScheme.primary)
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
