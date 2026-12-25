package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MediaSection {
    SOCIAL,
    MEDIA,
}

enum class MediaType {
    LINK,
    VIDEO,
    IMAGE,
    AUDIO,
}

enum class SocialPlatform {
    FACEBOOK,
    INSTAGRAM,
    YOUTUBE,
    MESSENGER,
    WHATSAPP,
    X,
    TIKTOK,
    GALLERY,
    AUDIO_FILE,
    OTHER,
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM,
}

enum class AppLanguage {
    EN,
    BN,
}

enum class MainTab {
    SOCIAL,
    MEDIA,
    SETTINGS,
}

@Entity(tableName = "saved_items")
data class SavedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val section: String,
    val mediaType: String,
    val title: String,
    val description: String = "",
    val sourceUrl: String? = null,
    val localFilePath: String? = null,
    val thumbnailPath: String? = null,
    val mimeType: String? = null,
    val fileSizeBytes: Long = 0L,
    val durationMs: Long = 0L,
    val platform: String = SocialPlatform.OTHER.name,
    val savedAtMillis: Long = System.currentTimeMillis(),
) {
    val sectionEnum: MediaSection
        get() = runCatching { MediaSection.valueOf(section) }.getOrDefault(MediaSection.SOCIAL)

    val mediaTypeEnum: MediaType
        get() = runCatching { MediaType.valueOf(mediaType) }.getOrDefault(MediaType.LINK)

    val platformEnum: SocialPlatform
        get() = runCatching { SocialPlatform.valueOf(platform) }.getOrDefault(SocialPlatform.OTHER)
}
