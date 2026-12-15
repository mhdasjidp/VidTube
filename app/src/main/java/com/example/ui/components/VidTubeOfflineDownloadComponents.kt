package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.browser.ActiveOfflineDownload
import com.example.browser.OfflineDownloadManager
import com.example.browser.OfflineDownloadOptionsResult
import com.example.browser.OfflineDownloadPhase
import com.example.browser.OfflineDownloadQuality
import com.example.browser.OfflineDownloadsUiState
import com.example.browser.OfflineVideoItem
import com.example.browser.VideoFeedItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val OfflineOverlayPanelColor = Color(0xF211161F)
private val OfflineCardSurfaceColor = Color(0xCC18202D)
private val OfflineHdAccent = Color(0xFF10B981)
private val OfflineSdAccent = Color(0xFF60A5FA)
private val OfflineDangerRed = Color(0xFFEF4444)

/**
 * Compact dark-frosted in-tree Compose overlay letting the user choose between
 * **720p (HD)** and **360p (Data Saver)** offline downloads with live estimated file sizes.
 * Strictly in-tree (zero ModalBottomSheet, DropdownMenu, or Popup).
 */
@Composable
fun OfflineDownloadQualityPickerOverlay(
    video: VideoFeedItem,
    savedItem: OfflineVideoItem?,
    activeDownload: ActiveOfflineDownload?,
    lastError: String?,
    onSelectQuality: (OfflineDownloadQuality) -> Unit,
    onCancelDownload: () -> Unit,
    onPlayOffline: (OfflineVideoItem) -> Unit,
    onDeleteOffline: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isLoadingOptions by remember(video.videoId) { mutableStateOf(true) }
    var optionsResult by remember(video.videoId) { mutableStateOf<OfflineDownloadOptionsResult?>(null) }

    LaunchedEffect(video.videoId) {
        isLoadingOptions = true
        optionsResult = OfflineDownloadManager.fetchQualityOptions(video.videoId)
        isLoadingOptions = false
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("offline_download_quality_picker_scrim")
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = OfflineOverlayPanelColor,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("offline_download_quality_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = OfflineHdAccent.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, OfflineHdAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = OfflineHdAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Download Offline",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("offline_quality_picker_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Active Download Progress Card (if currently downloading this video)
                if (activeDownload != null) {
                    val pct = (activeDownload.progress * 100f).roundToInt().coerceIn(0, 100)
                    val phaseLabel = when (activeDownload.phase) {
                        OfflineDownloadPhase.RESOLVING -> "Resolving streams…"
                        OfflineDownloadPhase.DOWNLOADING -> "Downloading ${activeDownload.quality.badge}… $pct%"
                        OfflineDownloadPhase.MUXING -> "Merging HD video & audio… $pct%"
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = OfflineCardSurfaceColor,
                        border = BorderStroke(1.dp, OfflineHdAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_picker_active_progress")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = phaseLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                OfflineQualityBadge(quality = activeDownload.quality)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { activeDownload.progress.coerceIn(0f, 1f) },
                                color = OfflineHdAccent,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val bytesText = if (activeDownload.totalBytes > 0L) {
                                    "${OfflineDownloadManager.formatFileSize(activeDownload.downloadedBytes)} / ${OfflineDownloadManager.formatFileSize(activeDownload.totalBytes)}"
                                } else {
                                    "Saved privately in VidTube"
                                }
                                Text(
                                    text = bytesText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = Color(0xFF94A3B8)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = OfflineDangerRed.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, OfflineDangerRed.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(onClick = onCancelDownload)
                                        .testTag("offline_picker_cancel_button")
                                ) {
                                    Text(
                                        text = "Cancel",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFCA5A5),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                } else {
                    // Already Saved Banner (if downloaded previously)
                    if (savedItem != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OfflineHdAccent.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, OfflineHdAccent.copy(alpha = 0.40f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("offline_picker_saved_banner")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    tint = OfflineHdAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Saved Offline · ${savedItem.quality.badge}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = OfflineDownloadManager.formatFileSize(savedItem.fileSizeBytes),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = OfflineHdAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            onDismiss()
                                            onPlayOffline(savedItem)
                                        }
                                        .testTag("offline_picker_play_saved_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play Offline",
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Play",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.Black
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { onDeleteOffline(savedItem.videoId) },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("offline_picker_delete_saved_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Offline Video",
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Quality Option Cards: 720p (HD) & 360p (Data Saver)
                    val options = optionsResult?.options
                    val hdInfo = options?.firstOrNull { it.quality == OfflineDownloadQuality.HD_720P }
                    val sdInfo = options?.firstOrNull { it.quality == OfflineDownloadQuality.SD_360P }

                    QualityChoiceRow(
                        quality = OfflineDownloadQuality.HD_720P,
                        estimatedBytes = hdInfo?.estimatedSizeBytes,
                        isLoadingSize = isLoadingOptions,
                        isAvailable = isLoadingOptions || (hdInfo?.available != false),
                        isCurrentlySaved = savedItem?.quality == OfflineDownloadQuality.HD_720P,
                        accentColor = OfflineHdAccent,
                        testTag = "offline_quality_option_720p",
                        onClick = {
                            onSelectQuality(OfflineDownloadQuality.HD_720P)
                            onDismiss()
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    QualityChoiceRow(
                        quality = OfflineDownloadQuality.SD_360P,
                        estimatedBytes = sdInfo?.estimatedSizeBytes,
                        isLoadingSize = isLoadingOptions,
                        isAvailable = isLoadingOptions || (sdInfo?.available != false),
                        isCurrentlySaved = savedItem?.quality == OfflineDownloadQuality.SD_360P,
                        accentColor = OfflineSdAccent,
                        testTag = "offline_quality_option_360p",
                        onClick = {
                            onSelectQuality(OfflineDownloadQuality.SD_360P)
                            onDismiss()
                        }
                    )

                    val errorText = lastError ?: optionsResult?.errorMessage
                    if (!errorText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Stored privately inside VidTube · Watch anytime without internet",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QualityChoiceRow(
    quality: OfflineDownloadQuality,
    estimatedBytes: Long?,
    isLoadingSize: Boolean,
    isAvailable: Boolean,
    isCurrentlySaved: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val sizeText = when {
        isLoadingSize -> "Checking size…"
        !isAvailable -> "Unavailable"
        estimatedBytes != null && estimatedBytes > 0L -> "~${OfflineDownloadManager.formatFileSize(estimatedBytes)}"
        else -> "Ready to download"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = OfflineCardSurfaceColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCurrentlySaved) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = isAvailable, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (quality == OfflineDownloadQuality.HD_720P) {
                            Icons.Rounded.HighQuality
                        } else {
                            Icons.Rounded.Speed
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = quality.label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isAvailable) Color.White else Color.White.copy(alpha = 0.45f)
                    )
                    if (isCurrentlySaved) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Already downloaded",
                            tint = accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = quality.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (isLoadingSize) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = sizeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = if (isAvailable) Color.White else Color(0xFF94A3B8),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact quality pill (`720p` / `360p`) displayed next to saved videos in Library → Offline Downloads.
 */
@Composable
fun OfflineQualityBadge(
    quality: OfflineDownloadQuality,
    modifier: Modifier = Modifier
) {
    val isHd = quality == OfflineDownloadQuality.HD_720P
    val accent = if (isHd) OfflineHdAccent else OfflineSdAccent
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.testTag("offline_quality_badge_${quality.badge}")
    ) {
        Text(
            text = quality.badge,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = accent,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

/**
 * Library → Offline Downloads view rendered inside the Watch Later tab's segmented header
 * (keeping strictly 5 bottom navigation tabs).
 */
@Composable
fun OfflineDownloadsSectionView(
    state: OfflineDownloadsUiState,
    gridColumns: Int,
    bottomPaddingDp: Int,
    onPlayOffline: (OfflineVideoItem) -> Unit,
    onDeleteOffline: (String) -> Unit,
    onCancelDownload: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val activeList = state.activeDownloads.values.toList()
    val savedList = state.savedVideos
    val totalStorageBytes = remember(savedList) { savedList.sumOf { it.fileSizeBytes } }

    if (activeList.isEmpty() && savedList.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .testTag("offline_downloads_empty_state")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 360.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = OfflineHdAccent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "No Offline Downloads Yet",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap Download below any video to save it privately in 720p HD or 360p Data Saver for instant offline playback.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    if (gridColumns > 1) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = bottomPaddingDp.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = modifier
                .fillMaxSize()
                .testTag("offline_downloads_grid")
        ) {
            item(span = { GridItemSpan(gridColumns) }, key = "offline_storage_summary") {
                OfflineStorageSummaryBar(
                    savedCount = savedList.size,
                    activeCount = activeList.size,
                    totalBytes = totalStorageBytes
                )
            }
            items(activeList, key = { "active_${it.videoId}" }, span = { GridItemSpan(gridColumns) }) { active ->
                ActiveOfflineDownloadRow(
                    download = active,
                    onCancel = { onCancelDownload(active.videoId) }
                )
            }
            items(savedList, key = { "saved_${it.videoId}" }) { saved ->
                SavedOfflineVideoCard(
                    item = saved,
                    onPlay = { onPlayOffline(saved) },
                    onDelete = { onDeleteOffline(saved.videoId) }
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 8.dp,
                bottom = bottomPaddingDp.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier
                .fillMaxSize()
                .testTag("offline_downloads_list")
        ) {
            item(key = "offline_storage_summary") {
                OfflineStorageSummaryBar(
                    savedCount = savedList.size,
                    activeCount = activeList.size,
                    totalBytes = totalStorageBytes
                )
            }
            items(activeList, key = { "active_${it.videoId}" }) { active ->
                ActiveOfflineDownloadRow(
                    download = active,
                    onCancel = { onCancelDownload(active.videoId) }
                )
            }
            items(savedList, key = { "saved_${it.videoId}" }) { saved ->
                SavedOfflineVideoCard(
                    item = saved,
                    onPlay = { onPlayOffline(saved) },
                    onDelete = { onDeleteOffline(saved.videoId) }
                )
            }
        }
    }
}

@Composable
private fun OfflineStorageSummaryBar(
    savedCount: Int,
    activeCount: Int,
    totalBytes: Long
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_storage_summary_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SdStorage,
                contentDescription = null,
                tint = OfflineHdAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            val countText = buildString {
                append(if (savedCount == 1) "1 offline video" else "$savedCount offline videos")
                if (activeCount > 0) {
                    append(" · $activeCount downloading")
                }
            }
            Text(
                text = countText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (totalBytes > 0L) {
                Text(
                    text = OfflineDownloadManager.formatFileSize(totalBytes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActiveOfflineDownloadRow(
    download: ActiveOfflineDownload,
    onCancel: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val pct = (download.progress * 100f).roundToInt().coerceIn(0, 100)
    val statusText = when (download.phase) {
        OfflineDownloadPhase.RESOLVING -> "Resolving streams…"
        OfflineDownloadPhase.DOWNLOADING -> "Downloading… $pct%"
        OfflineDownloadPhase.MUXING -> "Merging HD MP4… $pct%"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, OfflineHdAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offline_active_row_${download.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(download.thumbnailUrl)
                    .size(280, 158)
                    .precision(Precision.INEXACT)
                    .crossfade(true)
                    .build(),
                contentDescription = download.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B0E14))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = download.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OfflineQualityBadge(quality = download.quality)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = OfflineHdAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { download.progress.coerceIn(0f, 1f) },
                    color = OfflineHdAccent,
                    trackColor = colorScheme.outlineVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("offline_cancel_${download.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cancel download",
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SavedOfflineVideoCard(
    item: OfflineVideoItem,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onPlay)
            .testTag("offline_saved_card_${item.videoId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0B0E14))
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.thumbnailUrl)
                        .size(320, 180)
                        .precision(Precision.INEXACT)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.durationText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xCC0B0E14),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        Text(
                            text = item.durationText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.channelName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.channelName,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OfflineQualityBadge(quality = item.quality)
                    Text(
                        text = OfflineDownloadManager.formatFileSize(item.fileSizeBytes),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp
                        ),
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("offline_delete_${item.videoId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete offline video",
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Isolated in-tree local MP4 player for playing private offline downloads without internet
 * and without touching `BravoNativeYouTubePlayer.kt`.
 */
@Composable
fun OfflineLocalVideoPlayerOverlay(
    item: OfflineVideoItem,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPlaying by remember { mutableStateOf(true) }
    var durationMs by remember { mutableIntStateOf(0) }
    var positionMs by remember { mutableIntStateOf(0) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(videoViewRef, isSeeking) {
        while (true) {
            val vv = videoViewRef
            if (vv != null && !isSeeking) {
                val dur = runCatching { vv.duration }.getOrDefault(0).coerceAtLeast(0)
                val pos = runCatching { vv.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                if (dur > 0) durationMs = dur
                positionMs = pos
                isPlaying = runCatching { vv.isPlaying }.getOrDefault(false)
            }
            delay(350L)
        }
    }

    LaunchedEffect(controlsVisible, interactionTick, isSeeking) {
        if (controlsVisible && !isSeeking) {
            delay(3000L)
            controlsVisible = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                controlsVisible = !controlsVisible
                interactionTick = System.currentTimeMillis()
            }
            .testTag("offline_local_video_player_overlay")
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(Uri.fromFile(File(item.filePath)))
                    setOnPreparedListener { mp ->
                        durationMs = mp.duration.coerceAtLeast(0)
                        mp.isLooping = false
                        start()
                        isPlaying = true
                    }
                    setOnCompletionListener {
                        isPlaying = false
                        controlsVisible = true
                    }
                    videoViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xAA000000),
                                Color(0x33000000),
                                Color(0xBB000000)
                            )
                        )
                    )
            ) {
                // Top Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("offline_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Close offline player",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.channelName.isNotBlank()) {
                            Text(
                                text = item.channelName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OfflineQualityBadge(quality = item.quality)
                    Spacer(modifier = Modifier.width(8.dp))
                }

                // Center Playback Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC11161F),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                interactionTick = System.currentTimeMillis()
                                val target = (positionMs - 10_000).coerceAtLeast(0)
                                videoViewRef?.seekTo(target)
                                positionMs = target
                            }
                            .testTag("offline_player_rewind_10s")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10 seconds",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC11161F),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .clickable {
                                interactionTick = System.currentTimeMillis()
                                val vv = videoViewRef
                                if (vv != null) {
                                    if (vv.isPlaying) {
                                        vv.pause()
                                        isPlaying = false
                                    } else {
                                        vv.start()
                                        isPlaying = true
                                    }
                                }
                            }
                            .testTag("offline_player_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC11161F),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                interactionTick = System.currentTimeMillis()
                                val maxDur = durationMs.coerceAtLeast(positionMs)
                                val target = (positionMs + 10_000).coerceAtMost(maxDur)
                                videoViewRef?.seekTo(target)
                                positionMs = target
                            }
                            .testTag("offline_player_forward_10s")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10 seconds",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Bottom Seekbar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    val effectiveFraction = if (isSeeking) {
                        seekFraction
                    } else if (durationMs > 0) {
                        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val displayPosMs = if (isSeeking) (seekFraction * durationMs).toInt() else positionMs
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formatOfflineTimeMs(displayPosMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White
                        )
                        Text(
                            text = formatOfflineTimeMs(durationMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                    Slider(
                        value = effectiveFraction,
                        onValueChange = { next ->
                            isSeeking = true
                            seekFraction = next
                            interactionTick = System.currentTimeMillis()
                        },
                        onValueChangeFinished = {
                            val targetMs = (seekFraction * durationMs).toInt().coerceIn(0, durationMs.coerceAtLeast(0))
                            videoViewRef?.seekTo(targetMs)
                            positionMs = targetMs
                            isSeeking = false
                            interactionTick = System.currentTimeMillis()
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = OfflineHdAccent,
                            activeTrackColor = OfflineHdAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun formatOfflineTimeMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) {
        String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}
