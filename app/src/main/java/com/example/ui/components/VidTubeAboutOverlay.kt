package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.VidTubeBrandRed
import com.example.ui.theme.VidTubeFrostedPill

private const val VIDTUBE_DEVELOPER_NAME = "Muhammad Asjid p"
private const val VIDTUBE_DEVELOPER_EMAIL = "mhdasjidp@gmail.com"
private val AboutFrostedCardSurface = VidTubeFrostedPill
private val AboutObsidianSectionSurface = Color(0xD90B0E14)
private val AboutCrimsonAccent = VidTubeBrandRed

/**
 * In-tree Compose dark frosted About VidTube overlay card matching `BravoTheme`.
 * Strictly rendered inside the existing Compose hierarchy (never `ModalBottomSheet`, `DropdownMenu`, or `Popup`)
 * so active `BackgroundAwareWebView` video/audio playback is never disturbed.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VidTubeAboutOverlay(
    onDismiss: () -> Unit,
    onShowStatusNotice: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val versionLabel = "v${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}"
    val featureHighlights = remember {
        listOf(
            "Ad-Free Streaming",
            "Background & Lock Audio",
            "Picture-in-Picture",
            "Shorts & Live",
            "Local Playlists",
            "Return YouTube Dislike",
            "In-App Updates"
        )
    }

    BackHandler(onBack = onDismiss)

    fun openDeveloperEmail() {
        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$VIDTUBE_DEVELOPER_EMAIL")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(VIDTUBE_DEVELOPER_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, "VidTube v${BuildConfig.VERSION_NAME} Feedback")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(mailIntent)
            true
        }.getOrDefault(false)

        if (!launched) {
            runCatching {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(
                    ClipData.newPlainText("VidTube Developer Email", VIDTUBE_DEVELOPER_EMAIL)
                )
            }
            val notice = "No email app found — copied $VIDTUBE_DEVELOPER_EMAIL"
            onShowStatusNotice(notice)
            Toast.makeText(context, notice, Toast.LENGTH_SHORT).show()
        }
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB805070B))
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("vidtube_about_overlay_backdrop")
    ) {
        val maxCardHeight = (maxHeight * 0.84f).coerceAtLeast(260.dp)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = AboutFrostedCardSurface,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .heightIn(max = maxCardHeight)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
                .testTag("vidtube_about_overlay_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AboutCrimsonAccent.copy(alpha = 0.11f),
                                Color.Transparent,
                                Color(0xFF0B0E14).copy(alpha = 0.45f)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // Header: Brand emblem, title, tagline & close button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 52.dp, height = 40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AboutObsidianSectionSurface)
                                    .border(1.dp, AboutCrimsonAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            ) {
                                VidTubeLogoMark(
                                    modifier = Modifier.size(width = 36.dp, height = 26.dp),
                                    tint = AboutCrimsonAccent
                                )
                            }
                            Column {
                                Text(
                                    text = "VidTube",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        lineHeight = 22.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.testTag("vidtube_about_app_name")
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "PLAY - STREAM - AD-FREE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.9.sp
                                    ),
                                    color = AboutCrimsonAccent,
                                    modifier = Modifier.testTag("vidtube_about_tagline")
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss)
                                .testTag("vidtube_about_close_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.09f))
                                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close About VidTube",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Version Pill + "Free for everyone" Badge
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = AboutObsidianSectionSurface,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                        ) {
                            Text(
                                text = versionLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp
                                ),
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                                    .testTag("vidtube_about_version_badge")
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ShieldEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ShieldEmerald.copy(alpha = 0.45f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                                    .testTag("vidtube_about_free_badge")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = ShieldEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Free for everyone",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = ShieldEmerald
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // App Details Summary Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AboutObsidianSectionSurface,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "APP DETAILS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.9.sp
                                ),
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "VidTube is a lightweight, ad-free video & music player built for smooth playback with background and screen-lock audio, Picture-in-Picture, Shorts & Live support, local playlists, Return YouTube Dislike counts, and seamless in-app updates.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.8.sp,
                                    lineHeight = 19.sp
                                ),
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                featureHighlights.forEach { feature ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                                    ) {
                                        Text(
                                            text = feature,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 10.5.sp
                                            ),
                                            color = Color.White.copy(alpha = 0.84f),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Developer Info Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AboutObsidianSectionSurface,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "DEVELOPER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.9.sp
                                ),
                                color = Color.White.copy(alpha = 0.6f)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(AboutCrimsonAccent.copy(alpha = 0.16f))
                                        .border(1.dp, AboutCrimsonAccent.copy(alpha = 0.35f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Developer",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = Color.White.copy(alpha = 0.62f)
                                    )
                                    Text(
                                        text = VIDTUBE_DEVELOPER_NAME,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.testTag("vidtube_about_developer_name")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Tappable Contact Email Row (48.dp+ touch target)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { openDeveloperEmail() }
                                    .testTag("vidtube_about_contact_email_button")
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
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Email,
                                            contentDescription = "Email developer",
                                            tint = AboutCrimsonAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Contact",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = Color.White.copy(alpha = 0.62f)
                                            )
                                            Text(
                                                text = VIDTUBE_DEVELOPER_EMAIL,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = "Open email app",
                                        tint = Color.White.copy(alpha = 0.72f),
                                        modifier = Modifier.size(16.dp)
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
