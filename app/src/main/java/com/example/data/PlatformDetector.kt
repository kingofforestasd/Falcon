package com.example.data

import android.net.Uri

data class ExtractedShareText(
    val url: String,
    val titleHint: String,
)

object PlatformDetector {

    private val URL_REGEX = Regex(
        pattern = """(https?://[^\s<>"'()\[\]{}]+)""",
        option = RegexOption.IGNORE_CASE,
    )

    fun extractUrlAndTitle(rawText: String, subjectHint: String? = null): ExtractedShareText? {
        val trimmed = rawText.trim()
        val match = URL_REGEX.find(trimmed) ?: return null
        val url = match.value.trimEnd('.', ',', ';', '!', '?')
        if (!isSafeWebUrl(url)) return null

        val cleanedAround = trimmed
            .replace(match.value, "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trim('-', '|', ':', '•')
            .trim()

        val title = when {
            !subjectHint.isNullOrBlank() && !subjectHint.startsWith("http", ignoreCase = true) ->
                subjectHint.trim()
            cleanedAround.isNotBlank() -> cleanedAround
            else -> ""
        }
        return ExtractedShareText(url = url, titleHint = title)
    }

    fun isSafeWebUrl(url: String): Boolean {
        val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull()
        return scheme == "http" || scheme == "https"
    }

    fun detectPlatform(url: String): SocialPlatform {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull().orEmpty()
            .removePrefix("www.")
            .removePrefix("m.")
            .removePrefix("mobile.")
            .removePrefix("web.")

        return when {
            host == "facebook.com" || host.endsWith(".facebook.com") ||
                host == "fb.watch" || host == "fb.com" || host == "fb.me" -> SocialPlatform.FACEBOOK

            host == "instagram.com" || host.endsWith(".instagram.com") ||
                host == "instagr.am" -> SocialPlatform.INSTAGRAM

            host == "youtube.com" || host.endsWith(".youtube.com") ||
                host == "youtu.be" || host == "music.youtube.com" -> SocialPlatform.YOUTUBE

            host == "messenger.com" || host.endsWith(".messenger.com") ||
                host == "m.me" -> SocialPlatform.MESSENGER

            host == "whatsapp.com" || host.endsWith(".whatsapp.com") ||
                host == "wa.me" -> SocialPlatform.WHATSAPP

            host == "x.com" || host.endsWith(".x.com") ||
                host == "twitter.com" || host.endsWith(".twitter.com") ||
                host == "t.co" -> SocialPlatform.X

            host == "tiktok.com" || host.endsWith(".tiktok.com") ||
                host == "vt.tiktok.com" || host == "vm.tiktok.com" -> SocialPlatform.TIKTOK

            else -> SocialPlatform.OTHER
        }
    }

    fun extractYouTubeVideoId(url: String): String? {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return null
        val host = uri.host?.lowercase()?.removePrefix("www.")?.removePrefix("m.") ?: return null
        return when {
            host == "youtu.be" -> uri.lastPathSegment?.takeIf { it.length >= 6 }
            host.endsWith("youtube.com") -> {
                val queryId = uri.getQueryParameter("v")
                if (!queryId.isNullOrBlank()) return queryId
                val segments = uri.pathSegments
                if (segments.size >= 2 && (segments[0] == "shorts" || segments[0] == "embed" || segments[0] == "live")) {
                    segments[1]
                } else {
                    null
                }
            }
            else -> null
        }
    }

    fun isShortVideoUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("/shorts/") || lower.contains("/reel/") ||
            lower.contains("/reels/") || lower.contains("fb.watch") ||
            lower.contains("tiktok.com")
    }

    fun fallbackTitle(url: String, platform: SocialPlatform): String {
        val isShort = isShortVideoUrl(url)
        val platformName = when (platform) {
            SocialPlatform.FACEBOOK -> if (isShort) "Facebook Reel" else "Facebook Video"
            SocialPlatform.INSTAGRAM -> if (isShort) "Instagram Reel" else "Instagram Post"
            SocialPlatform.YOUTUBE -> if (url.lowercase().contains("/shorts/")) "YouTube Short" else "YouTube Video"
            SocialPlatform.MESSENGER -> "Messenger Link"
            SocialPlatform.WHATSAPP -> "WhatsApp Link"
            SocialPlatform.X -> "X Post"
            SocialPlatform.TIKTOK -> "TikTok Video"
            SocialPlatform.GALLERY -> "Saved Media"
            SocialPlatform.AUDIO_FILE -> "Saved Audio"
            SocialPlatform.OTHER -> runCatching {
                Uri.parse(url).host?.removePrefix("www.")?.ifBlank { null }
            }.getOrNull() ?: "Saved Link"
        }
        return platformName
    }
}
