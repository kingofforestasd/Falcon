package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SocialPlatform
import com.example.ui.theme.BrandAudio
import com.example.ui.theme.BrandFacebook
import com.example.ui.theme.BrandGallery
import com.example.ui.theme.BrandInstagramEnd
import com.example.ui.theme.BrandInstagramStart
import com.example.ui.theme.BrandMessenger
import com.example.ui.theme.BrandWhatsApp
import com.example.ui.theme.BrandXDark
import com.example.ui.theme.BrandXLight
import com.example.ui.theme.BrandYouTube
import com.example.ui.theme.FalconBlue

fun platformAccentColor(platform: SocialPlatform): Color = when (platform) {
    SocialPlatform.FACEBOOK -> BrandFacebook
    SocialPlatform.INSTAGRAM -> BrandInstagramStart
    SocialPlatform.YOUTUBE -> BrandYouTube
    SocialPlatform.MESSENGER -> BrandMessenger
    SocialPlatform.WHATSAPP -> BrandWhatsApp
    SocialPlatform.X -> BrandXLight
    SocialPlatform.TIKTOK -> Color(0xFF00C2CB)
    SocialPlatform.GALLERY -> BrandGallery
    SocialPlatform.AUDIO_FILE -> BrandAudio
    SocialPlatform.OTHER -> FalconBlue
}

@Composable
fun PlatformBadgeIcon(
    platform: SocialPlatform,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val shape = CircleShape

    when (platform) {
        SocialPlatform.FACEBOOK -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(BrandFacebook),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "f",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.66f).sp,
                )
            }
        }

        SocialPlatform.INSTAGRAM -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(BrandInstagramStart, BrandInstagramEnd),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.62f),
                )
            }
        }

        SocialPlatform.YOUTUBE -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(BrandYouTube),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.72f),
                )
            }
        }

        SocialPlatform.MESSENGER -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00C6FF), BrandMessenger),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.56f),
                )
            }
        }

        SocialPlatform.WHATSAPP -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(BrandWhatsApp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "W",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.54f).sp,
                )
            }
        }

        SocialPlatform.X -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(if (isDark) Color(0xFF283548) else BrandXDark),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "𝕏",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.56f).sp,
                )
            }
        }

        SocialPlatform.TIKTOK -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFF00F2EA),
                    modifier = Modifier.size(size * 0.62f),
                )
            }
        }

        SocialPlatform.GALLERY -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(BrandGallery),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PermMedia,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.58f),
                )
            }
        }

        SocialPlatform.AUDIO_FILE -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(BrandAudio),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.62f),
                )
            }
        }

        SocialPlatform.OTHER -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(shape)
                    .background(FalconBlue),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.62f),
                )
            }
        }
    }
}
