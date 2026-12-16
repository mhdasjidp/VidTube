package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.browser.SleepTimerManager
import com.example.browser.SleepTimerMode
import com.example.browser.SleepTimerState
import com.example.ui.theme.JetBrainsMonoFontFamily

private val SLEEP_PRESET_MINUTES = listOf(10, 15, 20, 30, 45, 60)

/**
 * In-tree dark frosted Sleep Timer & Advanced Sleep Timer content rendered inside the player's
 * existing in-tree Compose overlay surface (ZERO `ModalBottomSheet`, `DropdownMenu`, or `Popup`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VidTubeSleepTimerMenuContent(
    sleepState: SleepTimerState,
    playerPillFill: Color,
    playerPillBorder: Color,
    playerPillActiveEmerald: Color,
    playerPillActiveBlue: Color,
    playerPanelChipUnselected: Color,
    onSelectPresetMinutes: (Int) -> Unit,
    onSelectEndOfVideo: () -> Unit,
    onExtendMinutes: (Int) -> Unit,
    onTurnOff: () -> Unit,
    onCustomMinutesChanged: (Int) -> Unit,
    onStartCustomDuration: (Int) -> Unit,
    onToggleFadeOutAudio: (Boolean) -> Unit,
    onToggleFinishCurrentVideo: (Boolean) -> Unit,
    onInteraction: () -> Unit
) {
    var isAdvancedExpanded by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("native_yt_sleep_timer_menu")
    ) {
        // Active timer status banner + quick extend (+5m / +10m) & Turn Off controls
        if (sleepState.isActive) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = playerPillActiveEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, playerPillActiveEmerald.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    sleepState.waitingForVideoEnd && sleepState.mode == SleepTimerMode.COUNTDOWN ->
                                        "Pausing at end of video"
                                    sleepState.mode == SleepTimerMode.END_OF_VIDEO ->
                                        "End of video"
                                    else ->
                                        sleepState.formatCompactLabel()
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.testTag("sleep_timer_active_status_label")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = Color(0xCCEF4444),
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .clickable {
                                    onInteraction()
                                    onTurnOff()
                                }
                                .testTag("sleep_timer_turn_off_button")
                        ) {
                            Text(
                                text = "Turn Off",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onInteraction()
                                    onExtendMinutes(5)
                                }
                                .testTag("sleep_timer_extend_5m_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = "+5 min",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = playerPillFill,
                            border = BorderStroke(1.dp, playerPillBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onInteraction()
                                    onExtendMinutes(10)
                                }
                                .testTag("sleep_timer_extend_10m_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = "+10 min",
                                    style = MaterialTheme.typography.labelMedium.copy(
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
            }
        }

        // Quick preset chips: 10m, 15m, 20m, 30m, 45m, 60m, End of video
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SLEEP_PRESET_MINUTES.forEach { mins ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = playerPanelChipUnselected,
                    border = BorderStroke(1.dp, playerPillBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onInteraction()
                            onSelectPresetMinutes(mins)
                        }
                        .testTag("sleep_timer_preset_${mins}m")
                ) {
                    Text(
                        text = "${mins}m",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }

            val isEndSelected = sleepState.isActive && sleepState.mode == SleepTimerMode.END_OF_VIDEO
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isEndSelected) playerPillActiveEmerald else playerPanelChipUnselected,
                border = BorderStroke(
                    1.dp,
                    if (isEndSelected) Color.White.copy(alpha = 0.55f) else playerPillBorder
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        onInteraction()
                        onSelectEndOfVideo()
                    }
                    .testTag("sleep_timer_preset_end_of_video")
            ) {
                Text(
                    text = "End of video",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }
        }

        HorizontalDivider(
            color = Color.White.copy(alpha = 0.12f),
            thickness = 0.5.dp
        )

        // Expandable "Advanced" section: Custom Duration stepper, Fade out audio, Finish current video
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    onInteraction()
                    isAdvancedExpanded = !isAdvancedExpanded
                }
                .padding(horizontal = 4.dp, vertical = 5.dp)
                .testTag("sleep_timer_advanced_toggle")
        ) {
            Text(
                text = "Advanced",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                color = Color.White.copy(alpha = 0.92f)
            )
            Icon(
                imageVector = if (isAdvancedExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isAdvancedExpanded) "Collapse advanced options" else "Expand advanced options",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(
            visible = isAdvancedExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            ) {
                // Custom Duration Picker (5 min .. 3 hours)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = playerPanelChipUnselected.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Custom duration",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(playerPillFill)
                                        .clickable {
                                            onInteraction()
                                            val step = if (sleepState.customDurationMinutes > 60) 15 else 5
                                            onCustomMinutesChanged(
                                                (sleepState.customDurationMinutes - step)
                                                    .coerceAtLeast(SleepTimerManager.MIN_CUSTOM_MINUTES)
                                            )
                                        }
                                        .testTag("sleep_timer_custom_minus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Decrease custom duration",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                val customHours = sleepState.customDurationMinutes / 60
                                val customMins = sleepState.customDurationMinutes % 60
                                val customLabel = when {
                                    customHours > 0 && customMins > 0 -> "${customHours}h ${customMins}m"
                                    customHours > 0 -> "${customHours}h"
                                    else -> "${customMins} min"
                                }
                                Text(
                                    text = customLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.testTag("sleep_timer_custom_duration_label")
                                )

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(playerPillFill)
                                        .clickable {
                                            onInteraction()
                                            val step = if (sleepState.customDurationMinutes >= 60) 15 else 5
                                            onCustomMinutesChanged(
                                                (sleepState.customDurationMinutes + step)
                                                    .coerceAtMost(SleepTimerManager.MAX_CUSTOM_MINUTES)
                                            )
                                        }
                                        .testTag("sleep_timer_custom_plus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Increase custom duration",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = playerPillActiveBlue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onInteraction()
                                        onStartCustomDuration(sleepState.customDurationMinutes)
                                    }
                                    .testTag("sleep_timer_custom_start_button")
                            ) {
                                Text(
                                    text = "Start",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Smooth Audio Fade-Out toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onInteraction()
                            onToggleFadeOutAudio(!sleepState.fadeOutAudio)
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("sleep_timer_fade_audio_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "Fade out audio",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Smoothly lower volume in final 10s",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = sleepState.fadeOutAudio,
                        onCheckedChange = {
                            onInteraction()
                            onToggleFadeOutAudio(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = playerPillActiveEmerald,
                            uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                            uncheckedTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.testTag("sleep_timer_fade_audio_switch")
                    )
                }

                // Finish Current Video toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onInteraction()
                            onToggleFinishCurrentVideo(!sleepState.finishCurrentVideo)
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("sleep_timer_finish_video_row")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "Finish current video",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Wait for video to end when timer hits 00:00",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = sleepState.finishCurrentVideo,
                        onCheckedChange = {
                            onInteraction()
                            onToggleFinishCurrentVideo(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = playerPillActiveEmerald,
                            uncheckedThumbColor = Color.White.copy(alpha = 0.85f),
                            uncheckedTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.testTag("sleep_timer_finish_video_switch")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}
