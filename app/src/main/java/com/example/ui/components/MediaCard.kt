package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.MediaSection
import com.example.data.MediaType
import com.example.data.SavedItemEntity
import com.example.data.SocialPlatform
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.FalconBlue
import com.example.ui.theme.FalconBlueDeep
import com.example.ui.theme.FalconCyan
import java.io.File
import java.util.Locale

@Composable
fun FalconMediaCard(
    item: SavedItemEntity,
    onCardClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("media_card_${item.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Reels-style tall visual thumbnail area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.84f)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                MediaCardThumbnail(item = item)

                // Subtle bottom dark scrim so overlays stay legible on bright thumbnails
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f)),
                            ),
                        ),
                )

                // Top-left type pill (Link vs Offline Video/Photo/Audio)
                val pillLabel = when (item.mediaTypeEnum) {
                    MediaType.LINK -> strings.badgeLink
                    MediaType.VIDEO -> strings.badgeVideo
                    MediaType.IMAGE -> strings.badgeImage
                    MediaType.AUDIO -> strings.badgeAudio
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.58f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (item.sectionEnum == MediaSection.SOCIAL) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = FalconCyan,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Text(
                            text = pillLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Center play glyph for video files and social video links
                if (item.mediaTypeEnum == MediaType.VIDEO || item.mediaTypeEnum == MediaType.LINK) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.Center),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.50f),
                        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.72f)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }

                // Duration pill at bottom-left for local video/audio
                if (item.durationMs > 0L) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                    ) {
                        Text(
                            text = formatDuration(item.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // Card details below thumbnail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 6.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp),
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            PlatformBadgeIcon(
                                platform = item.platformEnum,
                                size = 16.dp,
                            )
                            Text(
                                text = strings.platformName(item.platformEnum),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = strings.formatDate(item.savedAtMillis),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }

                    // Three-dot menu at bottom-right with EXACTLY Share and Delete
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("card_menu_button_${item.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = strings.moreOptionsDesc,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            shape = RoundedCornerShape(14.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = strings.actionShare,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onShareClick()
                                },
                                modifier = Modifier.testTag("menu_share_${item.id}"),
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = strings.actionDelete,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                },
                                modifier = Modifier.testTag("menu_delete_${item.id}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaCardThumbnail(item: SavedItemEntity) {
    val context = LocalContext.current

    if (item.mediaTypeEnum == MediaType.AUDIO) {
        AudioCoverArt(platform = item.platformEnum)
        return
    }

    val model: Any? = when {
        !item.thumbnailPath.isNullOrBlank() && item.thumbnailPath.startsWith("http", ignoreCase = true) ->
            item.thumbnailPath
        !item.thumbnailPath.isNullOrBlank() -> File(item.thumbnailPath)
        item.mediaTypeEnum == MediaType.IMAGE && !item.localFilePath.isNullOrBlank() ->
            File(item.localFilePath)
        else -> null
    }

    // Background placeholder gradient matching the platform brand
    PlatformPlaceholderCover(platform = item.platformEnum)

    if (model != null) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(model)
                .crossfade(true)
                .build(),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun AudioCoverArt(platform: SocialPlatform) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF061B49), FalconBlueDeep, FalconCyan),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
        // Subtle waveform decorative bars along bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            val heights = listOf(10.dp, 20.dp, 14.dp, 26.dp, 16.dp, 22.dp, 11.dp)
            heights.forEach { h ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(h)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.55f)),
                )
            }
        }
    }
}

@Composable
private fun PlatformPlaceholderCover(platform: SocialPlatform) {
    val accent = platformAccentColor(platform)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A1633),
                        accent.copy(alpha = 0.85f),
                        FalconBlue.copy(alpha = 0.7f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        PlatformBadgeIcon(
            platform = platform,
            size = 46.dp,
            modifier = Modifier.padding(bottom = 6.dp),
        )
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSec = durationMs / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val hours = mins / 60L
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, mins % 60L, secs)
    } else {
        String.format(Locale.US, "%d:%02d", mins, secs)
    }
}
