package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class LinkMetadata(
    val title: String?,
    val description: String?,
    val thumbnailUrl: String?,
)

class LinkMetadataFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetch(url: String, platform: SocialPlatform): LinkMetadata = withContext(Dispatchers.IO) {
        if (!PlatformDetector.isSafeWebUrl(url)) {
            return@withContext LinkMetadata(null, null, null)
        }

        // Fast, reliable path for YouTube & Shorts thumbnails + title via oEmbed
        val ytId = if (platform == SocialPlatform.YOUTUBE) PlatformDetector.extractYouTubeVideoId(url) else null
        val ytThumb = ytId?.let { "https://img.youtube.com/vi/$it/hqdefault.jpg" }

        if (platform == SocialPlatform.YOUTUBE) {
            val oEmbed = fetchYouTubeOEmbed(url)
            if (oEmbed != null) {
                return@withContext oEmbed.copy(thumbnailUrl = oEmbed.thumbnailUrl ?: ytThumb)
            }
            if (ytThumb != null) {
                return@withContext LinkMetadata(null, null, ytThumb)
            }
        }

        // Generic OpenGraph scraper for Facebook, Instagram, X, TikTok, and web links
        runCatching {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36",
                )
                .header("Accept", "text/html,application/xhtml+xml")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching LinkMetadata(null, null, ytThumb)
                val contentType = response.header("Content-Type").orEmpty()
                if (!contentType.contains("text/html", ignoreCase = true) && contentType.isNotBlank()) {
                    return@runCatching LinkMetadata(null, null, ytThumb)
                }

                val body = response.body?.string()?.take(200_000).orEmpty()
                val ogTitle = extractMetaContent(body, "og:title")
                    ?: extractMetaContent(body, "twitter:title")
                    ?: extractHtmlTitle(body)
                val ogDesc = extractMetaContent(body, "og:description")
                    ?: extractMetaContent(body, "twitter:description")
                    ?: extractMetaContent(body, "description")
                val ogImage = extractMetaContent(body, "og:image")
                    ?: extractMetaContent(body, "twitter:image")
                    ?: ytThumb

                val cleanImage = ogImage?.takeIf { PlatformDetector.isSafeWebUrl(it) }
                LinkMetadata(
                    title = ogTitle?.let(::decodeHtmlEntities)?.takeIf { it.isNotBlank() && !isGenericWallTitle(it) },
                    description = ogDesc?.let(::decodeHtmlEntities)?.takeIf { it.isNotBlank() },
                    thumbnailUrl = cleanImage?.let(::decodeHtmlEntities),
                )
            }
        }.getOrElse {
            LinkMetadata(null, null, ytThumb)
        }
    }

    private fun fetchYouTubeOEmbed(url: String): LinkMetadata? = runCatching {
        val encoded = URLEncoder.encode(url, "UTF-8")
        val request = Request.Builder()
            .url("https://www.youtube.com/oembed?url=$encoded&format=json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@runCatching null
            val json = JSONObject(response.body?.string() ?: return@runCatching null)
            val title = json.optString("title").takeIf { it.isNotBlank() }
            val author = json.optString("author_name").takeIf { it.isNotBlank() }
            val thumb = json.optString("thumbnail_url").takeIf { PlatformDetector.isSafeWebUrl(it) }
            LinkMetadata(title = title, description = author, thumbnailUrl = thumb)
        }
    }.getOrNull()

    private fun extractMetaContent(html: String, key: String): String? {
        val escaped = Regex.escape(key)
        val patterns = listOf(
            Regex("""<meta[^>]+(?:property|name)\s*=\s*["']$escaped["'][^>]+content\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE),
            Regex("""<meta[^>]+content\s*=\s*["']([^"']+)["'][^>]+(?:property|name)\s*=\s*["']$escaped["']""", RegexOption.IGNORE_CASE),
        )
        for (regex in patterns) {
            val found = regex.find(html)?.groupValues?.getOrNull(1)?.trim()
            if (!found.isNullOrBlank()) return found
        }
        return null
    }

    private fun extractHtmlTitle(html: String): String? {
        val match = Regex("""<title[^>]*>([^<]+)</title>""", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun isGenericWallTitle(title: String): Boolean {
        val lower = title.lowercase().trim()
        return lower == "log in or sign up to view" ||
            lower == "login • instagram" ||
            lower == "instagram" ||
            lower == "facebook" ||
            lower == "x" ||
            lower == "just a moment..."
    }

    private fun decodeHtmlEntities(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#x27;", "'")
            .replace("&#x2F;", "/")
            .replace("&nbsp;", " ")
            .replace(Regex("""&#(\d+);""")) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
            }
            .trim()
    }
}
