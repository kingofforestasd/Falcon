package com.example.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed class ShareHandleResult {
    data class SavedSocial(val count: Int, val firstId: Long) : ShareHandleResult()
    data class SavedMedia(val count: Int, val firstId: Long) : ShareHandleResult()
    data class Failed(val reason: String) : ShareHandleResult()
    data object Ignored : ShareHandleResult()
}

class MediaRepository(
    private val context: Context,
    private val dao: SavedItemDao,
    private val metadataFetcher: LinkMetadataFetcher = LinkMetadataFetcher(),
) {
    private val mediaRootDir: File
        get() = File(context.filesDir, "saved_media").apply { mkdirs() }

    private val thumbsDir: File
        get() = File(mediaRootDir, "thumbnails").apply { mkdirs() }

    val socialItems: Flow<List<SavedItemEntity>> = dao.observeBySection(MediaSection.SOCIAL.name)
    val mediaItems: Flow<List<SavedItemEntity>> = dao.observeBySection(MediaSection.MEDIA.name)
    val socialCount: Flow<Int> = dao.observeCountBySection(MediaSection.SOCIAL.name)
    val mediaCount: Flow<Int> = dao.observeCountBySection(MediaSection.MEDIA.name)

    suspend fun handleIncomingIntent(intent: Intent?): ShareHandleResult {
        if (intent == null) return ShareHandleResult.Ignored
        val action = intent.action ?: return ShareHandleResult.Ignored

        return when (action) {
            Intent.ACTION_SEND -> handleSingleSend(intent)
            Intent.ACTION_SEND_MULTIPLE -> handleMultipleSend(intent)
            else -> ShareHandleResult.Ignored
        }
    }

    private suspend fun handleSingleSend(intent: Intent): ShareHandleResult {
        val streamUri = getParcelableUri(intent, Intent.EXTRA_STREAM)
        val mimeType = intent.type.orEmpty()

        if (streamUri != null && (mimeType.startsWith("image/") || mimeType.startsWith("video/") || mimeType.startsWith("audio/"))) {
            return saveLocalMediaUris(listOf(streamUri), fallbackMime = mimeType)
        }

        if (streamUri != null) {
            val resolvedMime = context.contentResolver.getType(streamUri).orEmpty()
            if (resolvedMime.startsWith("image/") || resolvedMime.startsWith("video/") || resolvedMime.startsWith("audio/")) {
                return saveLocalMediaUris(listOf(streamUri), fallbackMime = resolvedMime)
            }
        }

        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)

        if (!sharedText.isNullOrBlank()) {
            val extracted = PlatformDetector.extractUrlAndTitle(sharedText, subject)
            if (extracted != null) {
                val id = saveSocialLink(rawUrl = extracted.url, customTitle = extracted.titleHint)
                return if (id != null) {
                    ShareHandleResult.SavedSocial(count = 1, firstId = id)
                } else {
                    ShareHandleResult.Failed("invalid_link")
                }
            }
        }

        // Fallback if URI was passed via ClipData
        val clipUri = intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
        if (clipUri != null) {
            return saveLocalMediaUris(listOf(clipUri), fallbackMime = mimeType)
        }

        return ShareHandleResult.Failed("unsupported")
    }

    private suspend fun handleMultipleSend(intent: Intent): ShareHandleResult {
        val uris = getParcelableUriList(intent, Intent.EXTRA_STREAM)
        val fallbackMime = intent.type.orEmpty()
        if (uris.isEmpty()) {
            return ShareHandleResult.Failed("unsupported")
        }
        return saveLocalMediaUris(uris, fallbackMime = fallbackMime)
    }

    suspend fun saveSocialLink(rawUrl: String, customTitle: String = ""): Long? = withContext(Dispatchers.IO) {
        val normalized = normalizeUrl(rawUrl) ?: return@withContext null
        val platform = PlatformDetector.detectPlatform(normalized)
        val initialTitle = customTitle.trim().ifBlank { PlatformDetector.fallbackTitle(normalized, platform) }

        val entity = SavedItemEntity(
            section = MediaSection.SOCIAL.name,
            mediaType = MediaType.LINK.name,
            title = initialTitle,
            description = normalized,
            sourceUrl = normalized,
            platform = platform.name,
            savedAtMillis = System.currentTimeMillis(),
        )
        val id = dao.insert(entity)

        // Immediately set reliable YouTube thumbnail if available, then enrich via network
        if (platform == SocialPlatform.YOUTUBE) {
            PlatformDetector.extractYouTubeVideoId(normalized)?.let { vid ->
                dao.updateMetadata(
                    id = id,
                    title = initialTitle,
                    description = normalized,
                    thumbnailPath = "https://img.youtube.com/vi/$vid/hqdefault.jpg",
                )
            }
        }

        // Best-effort OpenGraph / oEmbed enrichment
        runCatching {
            val meta = metadataFetcher.fetch(normalized, platform)
            val finalTitle = when {
                customTitle.isNotBlank() -> customTitle.trim()
                !meta.title.isNullOrBlank() -> meta.title
                else -> initialTitle
            }
            val finalDesc = meta.description?.takeIf { it.isNotBlank() } ?: normalized
            if (finalTitle != initialTitle || finalDesc != normalized || meta.thumbnailUrl != null) {
                dao.updateMetadata(
                    id = id,
                    title = finalTitle,
                    description = finalDesc,
                    thumbnailPath = meta.thumbnailUrl,
                )
            }
        }

        id
    }

    suspend fun saveLocalMediaUris(uris: List<Uri>, fallbackMime: String = ""): ShareHandleResult = withContext(Dispatchers.IO) {
        var savedCount = 0
        var firstId = -1L

        for (uri in uris) {
            val savedId = copyAndInsertSingleUri(uri, fallbackMime)
            if (savedId != null) {
                if (firstId == -1L) firstId = savedId
                savedCount++
            }
        }

        if (savedCount > 0) {
            ShareHandleResult.SavedMedia(count = savedCount, firstId = firstId)
        } else {
            ShareHandleResult.Failed("save_error")
        }
    }

    private suspend fun copyAndInsertSingleUri(uri: Uri, fallbackMime: String): Long? {
        return runCatching {
            val resolver = context.contentResolver
            val detectedMime = resolver.getType(uri)?.takeIf { it.isNotBlank() }
                ?: fallbackMime.takeIf { it.isNotBlank() && it != "*/*" }
                ?: guessMimeFromUri(uri)

            val mediaType = when {
                detectedMime.startsWith("video/") -> MediaType.VIDEO
                detectedMime.startsWith("audio/") -> MediaType.AUDIO
                detectedMime.startsWith("image/") -> MediaType.IMAGE
                else -> return@runCatching null
            }

            val displayName = queryDisplayName(uri)
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(detectedMime)
                ?: displayName?.substringAfterLast('.', "")?.takeIf { it.length in 2..5 }
                ?: when (mediaType) {
                    MediaType.VIDEO -> "mp4"
                    MediaType.AUDIO -> "mp3"
                    MediaType.IMAGE -> "jpg"
                    MediaType.LINK -> "txt"
                }

            val subFolder = File(mediaRootDir, mediaType.name.lowercase()).apply { mkdirs() }
            val safeFileName = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$ext"
            val destFile = File(subFolder, safeFileName)

            val inputStream = resolver.openInputStream(uri) ?: return@runCatching null
            var bytesCopied = 0L
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    bytesCopied = input.copyTo(output)
                }
            }

            if (bytesCopied <= 0L) {
                destFile.delete()
                return@runCatching null
            }

            var thumbnailPath: String? = null
            var durationMs = 0L
            var metaTitle: String? = null
            var metaArtist: String? = null

            if (mediaType == MediaType.VIDEO) {
                val (thumb, duration) = extractVideoThumbnailAndDuration(destFile)
                thumbnailPath = thumb
                durationMs = duration
            } else if (mediaType == MediaType.AUDIO) {
                val (duration, title, artist) = extractAudioMetadata(destFile)
                durationMs = duration
                metaTitle = title
                metaArtist = artist
            } else if (mediaType == MediaType.IMAGE) {
                thumbnailPath = destFile.absolutePath
            }

            val cleanTitle = metaTitle?.takeIf { it.isNotBlank() }
                ?: displayName?.substringBeforeLast('.')?.replace('_', ' ')?.trim()?.takeIf { it.isNotBlank() }
                ?: when (mediaType) {
                    MediaType.VIDEO -> "Saved Video"
                    MediaType.AUDIO -> "Saved Audio"
                    MediaType.IMAGE -> "Saved Image"
                    MediaType.LINK -> "Saved Link"
                }

            val platform = when (mediaType) {
                MediaType.AUDIO -> SocialPlatform.AUDIO_FILE
                else -> SocialPlatform.GALLERY
            }

            val description = when {
                !metaArtist.isNullOrBlank() -> metaArtist
                else -> ""
            }

            dao.insert(
                SavedItemEntity(
                    section = MediaSection.MEDIA.name,
                    mediaType = mediaType.name,
                    title = cleanTitle,
                    description = description,
                    localFilePath = destFile.absolutePath,
                    thumbnailPath = thumbnailPath,
                    mimeType = detectedMime,
                    fileSizeBytes = bytesCopied,
                    durationMs = durationMs,
                    platform = platform.name,
                    savedAtMillis = System.currentTimeMillis(),
                )
            )
        }.getOrNull()
    }

    suspend fun deleteItem(item: SavedItemEntity) = withContext(Dispatchers.IO) {
        item.localFilePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.canonicalPath.startsWith(mediaRootDir.canonicalPath) && file.exists()) {
                    file.delete()
                }
            }
        }
        item.thumbnailPath?.let { path ->
            if (!path.startsWith("http", ignoreCase = true)) {
                runCatching {
                    val file = File(path)
                    if (file.canonicalPath.startsWith(thumbsDir.canonicalPath) && file.exists()) {
                        file.delete()
                    }
                }
            }
        }
        dao.deleteById(item.id)
    }

    fun buildShareIntent(item: SavedItemEntity): Intent? {
        return when (item.sectionEnum) {
            MediaSection.SOCIAL -> {
                val url = item.sourceUrl ?: return null
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                    putExtra(Intent.EXTRA_TEXT, url)
                }
            }
            MediaSection.MEDIA -> {
                val path = item.localFilePath ?: return null
                val file = File(path)
                if (!file.exists()) return null
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val mime = item.mimeType ?: "*/*"
                Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri(item.title, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
        }
    }

    fun buildExternalOpenIntent(item: SavedItemEntity): Intent? {
        return when (item.sectionEnum) {
            MediaSection.SOCIAL -> {
                val url = item.sourceUrl ?: return null
                if (!PlatformDetector.isSafeWebUrl(url)) return null
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            MediaSection.MEDIA -> {
                val path = item.localFilePath ?: return null
                val file = File(path)
                if (!file.exists()) return null
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, item.mimeType ?: "*/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
        }
    }

    private fun normalizeUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val candidate = if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = runCatching { Uri.parse(candidate) }.getOrNull() ?: return null
        val host = uri.host ?: return null
        if (!host.contains('.')) return null
        return candidate
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun guessMimeFromUri(uri: Uri): String {
        val ext = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase()).orEmpty()
    }

    private fun extractVideoThumbnailAndDuration(file: File): Pair<String?, Long> {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val frame = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
            val thumbPath = if (frame != null) {
                val out = File(thumbsDir, "thumb_${file.nameWithoutExtension}.jpg")
                FileOutputStream(out).use { stream ->
                    frame.compress(Bitmap.CompressFormat.JPEG, 82, stream)
                }
                frame.recycle()
                out.absolutePath
            } else {
                null
            }
            thumbPath to duration
        } catch (_: Exception) {
            null to 0L
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractAudioMetadata(file: File): Triple<Long, String?, String?> {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() }
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.takeIf { it.isNotBlank() }
            Triple(duration, title, artist)
        } catch (_: Exception) {
            Triple(0L, null, null)
        } finally {
            runCatching { retriever.release() }
        }
    }

    @Suppress("DEPRECATION")
    private fun getParcelableUri(intent: Intent, key: String): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(key, Uri::class.java)
        } else {
            intent.getParcelableExtra(key)
        }
    }

    @Suppress("DEPRECATION")
    private fun getParcelableUriList(intent: Intent, key: String): List<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra(key, Uri::class.java).orEmpty()
        } else {
            intent.getParcelableArrayListExtra<Uri>(key).orEmpty()
        }
    }
}
