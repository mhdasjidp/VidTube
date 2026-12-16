package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.browser.LocalPlaylist
import com.example.browser.VideoFeedItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.VidTubeBrandRed
import com.example.ui.theme.VidTubeFrostedOverlay
import com.example.ui.theme.VidTubeFrostedPill

enum class WatchLaterSubTab {
    WATCH_LATER,
    MY_PLAYLISTS
}

private val VidTubeRedAccent = VidTubeBrandRed
private val DarkFrostedOverlaySurface = VidTubeFrostedOverlay
private val DarkFrostedControlPill = VidTubeFrostedPill

private fun formatTrackCount(count: Int): String {
    return if (count == 1) "1 video" else "$count videos"
}

/**
 * Clean 2-pill segmented header at the top of the Watch Later tab:
 * `Watch Later` | `My Playlists` (defaults to `Watch Later` so existing signed-in behavior is untouched).
 */
@Composable
fun WatchLaterSegmentedHeader(
    selectedTab: WatchLaterSubTab,
    playlistsCount: Int,
    onSelectTab: (WatchLaterSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("watch_later_segmented_header")
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            SegmentedPillOption(
                label = "Watch Later",
                selected = selectedTab == WatchLaterSubTab.WATCH_LATER,
                badgeText = null,
                testTag = "watch_later_subtab_watch_later",
                onClick = { onSelectTab(WatchLaterSubTab.WATCH_LATER) },
                modifier = Modifier.weight(1f)
            )
            SegmentedPillOption(
                label = "My Playlists",
                selected = selectedTab == WatchLaterSubTab.MY_PLAYLISTS,
                badgeText = if (playlistsCount > 0) playlistsCount.toString() else null,
                testTag = "watch_later_subtab_my_playlists",
                onClick = { onSelectTab(WatchLaterSubTab.MY_PLAYLISTS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SegmentedPillOption(
    label: String,
    selected: Boolean,
    badgeText: String?,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor by animateColorAsState(
        targetValue = if (selected) VidTubeRedAccent else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "wl_seg_bg_$label"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else colorScheme.onSurfaceVariant,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "wl_seg_fg_$label"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 13.5.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!badgeText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (selected) Color.White.copy(alpha = 0.22f)
                            else colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (selected) Color.White else colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/**
 * Clean Guest-mode state for the `Watch Later` sub-tab when signed out, avoiding network error
 * screens and offering instant access to Google Sign-In or offline `My Playlists`.
 */
@Composable
fun GuestWatchLaterNoticeView(
    onStartSignIn: () -> Unit,
    onOpenMyPlaylists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("guest_watch_later_notice")
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(VidTubeRedAccent.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        tint = VidTubeRedAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "YouTube Watch Later",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sign in to sync your YouTube Watch Later list, or use My Playlists for local offline playlists in Guest Mode.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onOpenMyPlaylists,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VidTubeRedAccent,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("guest_watch_later_open_playlists_btn")
                    ) {
                        Text("My Playlists", fontWeight = FontWeight.Bold)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkFrostedControlPill,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onStartSignIn)
                            .testTag("guest_watch_later_sign_in_btn")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sign In",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Sleek in-tree dark frosted overlay (`Color(0xEE11161F)`) for "Save to Playlist".
 * Supports creating a new playlist inline (automatically adding the target video) and toggling
 * membership across all existing local playlists with checkboxes and track counts.
 */
@Composable
fun SaveToPlaylistOverlay(
    targetVideo: VideoFeedItem,
    playlists: List<LocalPlaylist>,
    onTogglePlaylist: (playlist: LocalPlaylist) -> Unit,
    onCreatePlaylistAndAdd: (name: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreateInput by remember(targetVideo.videoId) { mutableStateOf(false) }
    var newPlaylistName by remember(targetVideo.videoId) { mutableStateOf("") }

    fun submitNewPlaylist() {
        val trimmed = newPlaylistName.trim()
        if (trimmed.isNotEmpty()) {
            onCreatePlaylistAndAdd(trimmed)
            newPlaylistName = ""
            showCreateInput = false
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .testTag("save_to_playlist_overlay")
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DarkFrostedOverlaySurface,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .heightIn(max = 560.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* consume backdrop click inside modal */ }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header row with title and close button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VidTubeRedAccent.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Save to Playlist",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = targetVideo.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("save_to_playlist_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Save to Playlist",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // "+ New Playlist" expandable trigger row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.07f),
                    border = BorderStroke(
                        1.dp,
                        if (showCreateInput) VidTubeRedAccent.copy(alpha = 0.75f)
                        else Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { showCreateInput = !showCreateInput }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("save_to_playlist_new_playlist_row")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(VidTubeRedAccent)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "+ New Playlist",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                ),
                                color = Color.White
                            )
                        }

                        AnimatedVisibility(
                            visible = showCreateInput,
                            enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                            exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                            ) {
                                OutlinedTextField(
                                    value = newPlaylistName,
                                    onValueChange = { if (it.length <= 64) newPlaylistName = it },
                                    placeholder = {
                                        Text(
                                            text = "Playlist name",
                                            color = Color.White.copy(alpha = 0.5f),
                                            maxLines = 1
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { submitNewPlaylist() }),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = VidTubeRedAccent,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                        cursorColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_to_playlist_new_name_input")
                                )
                                Button(
                                    onClick = { submitNewPlaylist() },
                                    enabled = newPlaylistName.trim().isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VidTubeRedAccent,
                                        contentColor = Color.White,
                                        disabledContainerColor = Color.White.copy(alpha = 0.14f),
                                        disabledContentColor = Color.White.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("save_to_playlist_create_btn")
                                ) {
                                    Text("Create", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(8.dp))

                if (playlists.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No playlists yet",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap + New Playlist above to create one and save this video right away.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .testTag("save_to_playlist_list")
                    ) {
                        items(
                            items = playlists,
                            key = { "save_pl_${it.id}" }
                        ) { playlist ->
                            val isChecked = remember(playlist.items, targetVideo.videoId) {
                                playlist.items.any { it.videoId == targetVideo.videoId }
                            }
                            val coverUrl = playlist.items.firstOrNull()?.thumbnailUrl.orEmpty()
                            val coverRequest = remember(coverUrl) {
                                if (coverUrl.isNotBlank()) {
                                    ImageRequest.Builder(context)
                                        .data(coverUrl)
                                        .size(160, 90)
                                        .precision(Precision.INEXACT)
                                        .crossfade(false)
                                        .build()
                                } else {
                                    null
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isChecked) {
                                    VidTubeRedAccent.copy(alpha = 0.16f)
                                } else {
                                    Color.White.copy(alpha = 0.04f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isChecked) VidTubeRedAccent.copy(alpha = 0.55f)
                                    else Color.White.copy(alpha = 0.09f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onTogglePlaylist(playlist) }
                                    .testTag("save_to_playlist_row_${playlist.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    // Custom Checkbox
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isChecked) VidTubeRedAccent else Color.Transparent
                                            )
                                            .border(
                                                width = 1.5.dp,
                                                color = if (isChecked) VidTubeRedAccent else Color.White.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                    ) {
                                        if (isChecked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Saved in ${playlist.name}",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Mini Cover Art
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .width(56.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                    ) {
                                        if (coverRequest != null) {
                                            AsyncImage(
                                                model = coverRequest,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.6f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Playlist name + track count
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = playlist.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatTrackCount(playlist.items.size),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.65f),
                                            maxLines = 1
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

private enum class PlaylistActionModalMode {
    NONE,
    CREATE,
    OPTIONS,
    RENAME,
    DELETE_CONFIRM
}

/**
 * Full "My Playlists" experience rendered inside the Watch Later tab:
 * - Overview mode: "+ New Playlist" action + responsive grid/list of playlist cards with cover art,
 *   track counts, and in-tree `⋮` Rename/Delete menu.
 * - Detail mode: Playlist header with Back arrow, Play All & Shuffle buttons, and saved items list
 *   with quick play & remove (`×`) actions.
 */
@Composable
fun MyPlaylistsSectionView(
    playlists: List<LocalPlaylist>,
    selectedPlaylistId: String?,
    gridColumns: Int,
    bottomPaddingDp: Int,
    watchedProgressMap: Map<String, Float>,
    onSelectPlaylist: (String?) -> Unit,
    onCreatePlaylist: (name: String) -> Unit,
    onRenamePlaylist: (playlistId: String, newName: String) -> Unit,
    onDeletePlaylist: (playlistId: String) -> Unit,
    onRemoveVideoFromPlaylist: (playlistId: String, videoId: String) -> Unit,
    onPlayPlaylist: (playlist: LocalPlaylist, startIndex: Int, shuffle: Boolean) -> Unit,
    onEnqueuePlayNext: (VideoFeedItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlaylist = remember(playlists, selectedPlaylistId) {
        if (selectedPlaylistId.isNullOrBlank()) null
        else playlists.firstOrNull { it.id == selectedPlaylistId }
    }

    var modalMode by remember { mutableStateOf(PlaylistActionModalMode.NONE) }
    var modalTargetPlaylist by remember { mutableStateOf<LocalPlaylist?>(null) }
    var inputName by remember { mutableStateOf("") }

    fun openCreateModal() {
        modalTargetPlaylist = null
        inputName = ""
        modalMode = PlaylistActionModalMode.CREATE
    }

    fun openOptionsModal(playlist: LocalPlaylist) {
        modalTargetPlaylist = playlist
        modalMode = PlaylistActionModalMode.OPTIONS
    }

    fun openRenameModal(playlist: LocalPlaylist) {
        modalTargetPlaylist = playlist
        inputName = playlist.name
        modalMode = PlaylistActionModalMode.RENAME
    }

    fun openDeleteModal(playlist: LocalPlaylist) {
        modalTargetPlaylist = playlist
        modalMode = PlaylistActionModalMode.DELETE_CONFIRM
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (activePlaylist != null) {
            LocalPlaylistDetailContent(
                playlist = activePlaylist,
                bottomPaddingDp = bottomPaddingDp,
                watchedProgressMap = watchedProgressMap,
                onBack = { onSelectPlaylist(null) },
                onOpenMenu = { openOptionsModal(activePlaylist) },
                onPlayAll = { onPlayPlaylist(activePlaylist, 0, false) },
                onShufflePlay = { onPlayPlaylist(activePlaylist, 0, true) },
                onPlayTrackAt = { index -> onPlayPlaylist(activePlaylist, index, false) },
                onEnqueuePlayNext = onEnqueuePlayNext,
                onRemoveTrack = { videoId ->
                    onRemoveVideoFromPlaylist(activePlaylist.id, videoId)
                }
            )
        } else {
            MyPlaylistsOverviewContent(
                playlists = playlists,
                gridColumns = gridColumns,
                bottomPaddingDp = bottomPaddingDp,
                onCreateClick = { openCreateModal() },
                onOpenPlaylist = { playlist -> onSelectPlaylist(playlist.id) },
                onOpenPlaylistMenu = { playlist -> openOptionsModal(playlist) }
            )
        }

        // Sleek In-Tree Dark Frosted Overlays for Create / Options / Rename / Delete (never DropdownMenu/Popup)
        AnimatedVisibility(
            visible = modalMode != PlaylistActionModalMode.NONE,
            enter = fadeIn(tween(160)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.95f, animationSpec = tween(130)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { modalMode = PlaylistActionModalMode.NONE }
                    )
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .testTag("local_playlist_action_overlay")
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkFrostedOverlaySurface,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    when (modalMode) {
                        PlaylistActionModalMode.CREATE -> {
                            PlaylistNameEditorDialogContent(
                                title = "New Playlist",
                                actionLabel = "Create",
                                nameValue = inputName,
                                onNameChange = { if (it.length <= 64) inputName = it },
                                onCancel = { modalMode = PlaylistActionModalMode.NONE },
                                onConfirm = {
                                    val trimmed = inputName.trim()
                                    if (trimmed.isNotEmpty()) {
                                        onCreatePlaylist(trimmed)
                                        modalMode = PlaylistActionModalMode.NONE
                                    }
                                }
                            )
                        }

                        PlaylistActionModalMode.RENAME -> {
                            val target = modalTargetPlaylist
                            PlaylistNameEditorDialogContent(
                                title = "Rename Playlist",
                                actionLabel = "Save",
                                nameValue = inputName,
                                onNameChange = { if (it.length <= 64) inputName = it },
                                onCancel = { modalMode = PlaylistActionModalMode.NONE },
                                onConfirm = {
                                    val trimmed = inputName.trim()
                                    if (target != null && trimmed.isNotEmpty()) {
                                        onRenamePlaylist(target.id, trimmed)
                                        modalMode = PlaylistActionModalMode.NONE
                                    }
                                }
                            )
                        }

                        PlaylistActionModalMode.OPTIONS -> {
                            val target = modalTargetPlaylist
                            if (target != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = target.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = formatTrackCount(target.items.size),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.65f)
                                            )
                                        }
                                        IconButton(
                                            onClick = { modalMode = PlaylistActionModalMode.NONE },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Close options",
                                                tint = Color.White.copy(alpha = 0.8f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (target.items.isNotEmpty()) {
                                        InTreePlaylistOptionRow(
                                            icon = Icons.Rounded.PlayArrow,
                                            label = "Play All",
                                            tint = Color.White,
                                            testTag = "playlist_option_play_all",
                                            onClick = {
                                                modalMode = PlaylistActionModalMode.NONE
                                                onPlayPlaylist(target, 0, false)
                                            }
                                        )
                                        InTreePlaylistOptionRow(
                                            icon = Icons.Rounded.Shuffle,
                                            label = "Shuffle Play",
                                            tint = Color.White,
                                            testTag = "playlist_option_shuffle",
                                            onClick = {
                                                modalMode = PlaylistActionModalMode.NONE
                                                onPlayPlaylist(target, 0, true)
                                            }
                                        )
                                    }

                                    InTreePlaylistOptionRow(
                                        icon = Icons.Rounded.Edit,
                                        label = "Rename Playlist",
                                        tint = Color.White,
                                        testTag = "playlist_option_rename",
                                        onClick = { openRenameModal(target) }
                                    )

                                    InTreePlaylistOptionRow(
                                        icon = Icons.Rounded.DeleteOutline,
                                        label = "Delete Playlist",
                                        tint = Color(0xFFFF6B6B),
                                        testTag = "playlist_option_delete",
                                        onClick = { openDeleteModal(target) }
                                    )
                                }
                            }
                        }

                        PlaylistActionModalMode.DELETE_CONFIRM -> {
                            val target = modalTargetPlaylist
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = "Delete Playlist?",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Remove \"${target?.name.orEmpty()}\" and its ${formatTrackCount(target?.items?.size ?: 0)} from your local playlists?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.1f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { modalMode = PlaylistActionModalMode.NONE }
                                            .testTag("playlist_delete_cancel_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Cancel",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (target != null) {
                                                if (selectedPlaylistId == target.id) {
                                                    onSelectPlaylist(null)
                                                }
                                                onDeletePlaylist(target.id)
                                            }
                                            modalMode = PlaylistActionModalMode.NONE
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VidTubeRedAccent,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("playlist_delete_confirm_btn")
                                    ) {
                                        Text("Delete", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        PlaylistActionModalMode.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistNameEditorDialogContent(
    title: String,
    actionLabel: String,
    nameValue: String,
    onNameChange: (String) -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = nameValue,
            onValueChange = onNameChange,
            placeholder = {
                Text(
                    text = "Enter playlist name",
                    color = Color.White.copy(alpha = 0.5f)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onConfirm() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = VidTubeRedAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                cursorColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("playlist_name_editor_input")
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.1f),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCancel)
                    .testTag("playlist_name_editor_cancel_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }
            Button(
                onClick = onConfirm,
                enabled = nameValue.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VidTubeRedAccent,
                    contentColor = Color.White,
                    disabledContainerColor = Color.White.copy(alpha = 0.14f),
                    disabledContentColor = Color.White.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("playlist_name_editor_confirm_btn")
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InTreePlaylistOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = tint
        )
    }
}

@Composable
private fun MyPlaylistsOverviewContent(
    playlists: List<LocalPlaylist>,
    gridColumns: Int,
    bottomPaddingDp: Int,
    onCreateClick: () -> Unit,
    onOpenPlaylist: (LocalPlaylist) -> Unit,
    onOpenPlaylistMenu: (LocalPlaylist) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("my_playlists_overview")
    ) {
        // Header row with summary + "+ New Playlist" button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (playlists.size == 1) "1 Playlist" else "${playlists.size} Playlists",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colorScheme.onSurfaceVariant
            )

            Surface(
                shape = CircleShape,
                color = VidTubeRedAccent,
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCreateClick)
                    .testTag("my_playlists_new_playlist_btn")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "New Playlist",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        if (playlists.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                    modifier = Modifier.widthIn(max = 400.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(VidTubeRedAccent.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                contentDescription = null,
                                tint = VidTubeRedAccent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Create your first playlist",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Save videos and songs locally for instant Play All & Shuffle—works in both Guest and Signed-In modes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onCreateClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VidTubeRedAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("my_playlists_empty_create_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Playlist", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (gridColumns > 1) {
            val cells = remember(gridColumns) { GridCells.Fixed(gridColumns.coerceAtMost(3)) }
            LazyVerticalGrid(
                columns = cells,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = bottomPaddingDp.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .testTag("my_playlists_grid")
            ) {
                items(
                    items = playlists,
                    key = { "local_pl_grid_${it.id}" }
                ) { playlist ->
                    LocalPlaylistGridCard(
                        playlist = playlist,
                        onOpen = { onOpenPlaylist(playlist) },
                        onOpenMenu = { onOpenPlaylistMenu(playlist) }
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 6.dp,
                    bottom = bottomPaddingDp.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .testTag("my_playlists_list")
            ) {
                items(
                    items = playlists,
                    key = { "local_pl_list_${it.id}" }
                ) { playlist ->
                    LocalPlaylistPhoneRowCard(
                        playlist = playlist,
                        onOpen = { onOpenPlaylist(playlist) },
                        onOpenMenu = { onOpenPlaylistMenu(playlist) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalPlaylistGridCard(
    playlist: LocalPlaylist,
    onOpen: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coverUrl = playlist.items.firstOrNull()?.thumbnailUrl.orEmpty()
    val coverRequest = remember(coverUrl) {
        if (coverUrl.isNotBlank()) {
            ImageRequest.Builder(context)
                .data(coverUrl)
                .size(480, 270)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .testTag("local_playlist_card_${playlist.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A2232), Color(0xFF0E131D))
                        )
                    )
            ) {
                if (coverRequest != null) {
                    AsyncImage(
                        model = coverRequest,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Bottom-right dark frosted count pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DarkFrostedControlPill,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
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
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = playlist.items.size.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatTrackCount(playlist.items.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("local_playlist_menu_btn_${playlist.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Playlist options for ${playlist.name}",
                        tint = colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalPlaylistPhoneRowCard(
    playlist: LocalPlaylist,
    onOpen: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coverUrl = playlist.items.firstOrNull()?.thumbnailUrl.orEmpty()
    val coverRequest = remember(coverUrl) {
        if (coverUrl.isNotBlank()) {
            ImageRequest.Builder(context)
                .data(coverUrl)
                .size(320, 180)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
        } else {
            null
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .testTag("local_playlist_card_${playlist.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
        ) {
            // 16:9 Cover thumbnail
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(126.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A2232), Color(0xFF0E131D))
                        )
                    )
            ) {
                if (coverRequest != null) {
                    AsyncImage(
                        model = coverRequest,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Right-side count overlay badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DarkFrostedControlPill,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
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
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = playlist.items.size.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatTrackCount(playlist.items.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                    if (playlist.musicVideoIds.isNotEmpty() && playlist.musicVideoIds.size == playlist.items.size) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Music playlist",
                            tint = VidTubeRedAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("local_playlist_menu_btn_${playlist.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Playlist options for ${playlist.name}",
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LocalPlaylistDetailContent(
    playlist: LocalPlaylist,
    bottomPaddingDp: Int,
    watchedProgressMap: Map<String, Float>,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onPlayAll: () -> Unit,
    onShufflePlay: () -> Unit,
    onPlayTrackAt: (Int) -> Unit,
    onEnqueuePlayNext: (VideoFeedItem) -> Unit,
    onRemoveTrack: (videoId: String) -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val coverUrl = playlist.items.firstOrNull()?.thumbnailUrl.orEmpty()
    val coverRequest = remember(coverUrl) {
        if (coverUrl.isNotBlank()) {
            ImageRequest.Builder(context)
                .data(coverUrl)
                .size(640, 360)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .build()
        } else {
            null
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 6.dp,
            bottom = bottomPaddingDp.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .testTag("local_playlist_detail_view")
    ) {
        // Playlist Detail Hero Card
        item(key = "playlist_detail_header_${playlist.id}") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Top bar with Back + Title + Menu
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("local_playlist_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to My Playlists",
                                tint = colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatTrackCount(playlist.items.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("local_playlist_detail_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Playlist options",
                                tint = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Cover art banner (when playlist has items)
                    if (coverRequest != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = coverRequest,
                                contentDescription = playlist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )
                            Text(
                                text = playlist.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Play All & Shuffle Buttons Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    ) {
                        Button(
                            onClick = onPlayAll,
                            enabled = playlist.items.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VidTubeRedAccent,
                                contentColor = Color.White,
                                disabledContainerColor = colorScheme.surfaceVariant,
                                disabledContentColor = colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("local_playlist_play_all_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Play All", fontWeight = FontWeight.Bold)
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (playlist.items.isNotEmpty()) DarkFrostedControlPill else colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (playlist.items.isNotEmpty()) Color.White.copy(alpha = 0.18f)
                                else colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = playlist.items.isNotEmpty(), onClick = onShufflePlay)
                                .testTag("local_playlist_shuffle_btn")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = if (playlist.items.isNotEmpty()) Color.White else colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Shuffle",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (playlist.items.isNotEmpty()) Color.White else colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (playlist.items.isEmpty()) {
            item(key = "playlist_detail_empty_${playlist.id}") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This playlist is empty",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap Save on any video or use the ⋮ menu on any card to add items here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = playlist.items,
                key = { _, video -> "pl_item_${playlist.id}_${video.videoId}" }
            ) { index, video ->
                LocalPlaylistTrackRow(
                    index = index,
                    video = video,
                    watchedProgress = watchedProgressMap[video.videoId] ?: 0f,
                    onPlay = { onPlayTrackAt(index) },
                    onPlayNext = { onEnqueuePlayNext(video) },
                    onRemove = { onRemoveTrack(video.videoId) }
                )
            }
        }
    }
}

@Composable
private fun LocalPlaylistTrackRow(
    index: Int,
    video: VideoFeedItem,
    watchedProgress: Float,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val thumbRequest = remember(video.thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(video.thumbnailUrl)
            .size(320, 180)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .build()
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPlay)
            .testTag("local_playlist_track_${video.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
        ) {
            // Thumbnail with duration badge and watched progress bar
            Box(
                modifier = Modifier
                    .width(114.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = thumbRequest,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (video.durationText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.46f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = video.durationText,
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
                            color = Color.White
                        )
                    }
                }
                if (watchedProgress > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(watchedProgress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(VidTubeRedAccent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${index + 1}. ${video.channelName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onPlayNext,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("local_playlist_track_play_next_${video.videoId}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = "Play Next",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("local_playlist_track_remove_${video.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove from playlist",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
