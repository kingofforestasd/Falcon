package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLanguage
import com.example.data.SocialPlatform
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val searchSocialPlaceholder: String,
    val searchMediaPlaceholder: String,
    val navSocial: String,
    val navMedia: String,
    val navSettings: String,
    val actionShare: String,
    val actionDelete: String,
    val actionCancel: String,
    val actionSave: String,
    val actionAddLink: String,
    val actionImportMedia: String,
    val actionOpenExternal: String,
    val actionClose: String,
    val actionBack: String,
    val actionClearSearch: String,
    val moreOptionsDesc: String,
    val deleteConfirmTitle: String,
    val deleteConfirmMessage: String,
    val deletedSuccess: String,
    val savedSocialToast: (Int) -> String,
    val savedMediaToast: (Int) -> String,
    val invalidLinkError: String,
    val unsupportedShareError: String,
    val saveMediaError: String,
    val openLinkError: String,
    val openFileError: String,
    val addLinkDialogTitle: String,
    val addLinkDialogSubtitle: String,
    val linkUrlLabel: String,
    val linkUrlPlaceholder: String,
    val linkTitleLabel: String,
    val linkTitlePlaceholder: String,
    val linkBadgeNote: String,
    val emptySocialTitle: String,
    val emptySocialDesc: String,
    val emptyMediaTitle: String,
    val emptyMediaDesc: String,
    val emptySearchTitle: String,
    val emptySearchDesc: String,
    val badgeLink: String,
    val badgeVideo: String,
    val badgeImage: String,
    val badgeAudio: String,
    val badgeOffline: String,
    val settingsTitle: String,
    val settingsLanguageTitle: String,
    val settingsLanguageSubtitle: String,
    val languageEnglish: String,
    val languageBangla: String,
    val settingsAppearanceTitle: String,
    val settingsAppearanceSubtitle: String,
    val themeDark: String,
    val themeLight: String,
    val themeSystem: String,
    val settingsAboutTitle: String,
    val settingsAboutSubtitle: String,
    val aboutScreenTitle: String,
    val aboutAppName: String,
    val aboutDeveloperLabel: String,
    val aboutDeveloperValue: String,
    val aboutFounderLabel: String,
    val aboutFounderValue: String,
    val aboutPurposeTitle: String,
    val aboutPurposeBody: String,
    val aboutVersionLabel: String,
    val aboutCopyright: String,
    val videoPlayError: String,
    val audioPlayError: String,
    val fileMissingError: String,
    val platformName: (SocialPlatform) -> String,
) {
    fun formatDate(timestampMillis: Long): String {
        val locale = if (language == AppLanguage.BN) Locale.forLanguageTag("bn-BD") else Locale.ENGLISH
        val pattern = "dd MMM yyyy"
        return runCatching {
            SimpleDateFormat(pattern, locale).format(Date(timestampMillis))
        }.getOrElse {
            SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(timestampMillis))
        }
    }
}

private val EnglishStrings = AppStrings(
    language = AppLanguage.EN,
    appName = "FALCON VIDEO SAVER",
    searchSocialPlaceholder = "Search social links...",
    searchMediaPlaceholder = "Search saved media...",
    navSocial = "Social",
    navMedia = "Media",
    navSettings = "Settings",
    actionShare = "Share",
    actionDelete = "Delete",
    actionCancel = "Cancel",
    actionSave = "Save Link",
    actionAddLink = "Add Link",
    actionImportMedia = "Import Media",
    actionOpenExternal = "Open with app",
    actionClose = "Close",
    actionBack = "Back",
    actionClearSearch = "Clear search",
    moreOptionsDesc = "More options",
    deleteConfirmTitle = "Delete item?",
    deleteConfirmMessage = "This item will be permanently removed from Falcon Video Saver.",
    deletedSuccess = "Deleted successfully",
    savedSocialToast = { count -> if (count > 1) "$count links saved to Social" else "Saved to Social" },
    savedMediaToast = { count -> if (count > 1) "$count files saved offline to Media" else "Saved offline to Media" },
    invalidLinkError = "Please enter a valid web link (http/https).",
    unsupportedShareError = "Unsupported shared content.",
    saveMediaError = "Could not save this media file.",
    openLinkError = "No app found to open this link.",
    openFileError = "No app found to open this file.",
    addLinkDialogTitle = "Save Social Link",
    addLinkDialogSubtitle = "Paste a video, reel, or audio link from Facebook, Instagram, YouTube, X, or any platform.",
    linkUrlLabel = "Link URL",
    linkUrlPlaceholder = "https://...",
    linkTitleLabel = "Title (optional)",
    linkTitlePlaceholder = "Enter a short title",
    linkBadgeNote = "Links open their original platform — they are not downloaded video files.",
    emptySocialTitle = "No social links saved yet",
    emptySocialDesc = "Share a video, reel, or post from Facebook, Instagram, YouTube, Messenger, WhatsApp, or X and pick Falcon Video Saver.",
    emptyMediaTitle = "No saved media files yet",
    emptyMediaDesc = "Share images, videos, or audio files from your Gallery or other apps to keep them saved offline here.",
    emptySearchTitle = "No matching items",
    emptySearchDesc = "Try a different keyword or clear the search bar.",
    badgeLink = "Link",
    badgeVideo = "Video",
    badgeImage = "Photo",
    badgeAudio = "Audio",
    badgeOffline = "Offline",
    settingsTitle = "Settings",
    settingsLanguageTitle = "Language",
    settingsLanguageSubtitle = "Choose your preferred display language",
    languageEnglish = "English",
    languageBangla = "বাংলা",
    settingsAppearanceTitle = "Appearance / Theme",
    settingsAppearanceSubtitle = "Customize how Falcon Video Saver looks",
    themeDark = "Dark Theme",
    themeLight = "Light Theme",
    themeSystem = "System Default",
    settingsAboutTitle = "About",
    settingsAboutSubtitle = "App details, developer & version",
    aboutScreenTitle = "About",
    aboutAppName = "FALCON VIDEO SAVER",
    aboutDeveloperLabel = "Developer",
    aboutDeveloperValue = "MD Asaduzzaman",
    aboutFounderLabel = "Founder of",
    aboutFounderValue = "Asad Tech Solution",
    aboutPurposeTitle = "About the Application",
    aboutPurposeBody = "Falcon Video Saver is a personal media management application designed to help users save, organize, and access their favorite social media links, videos, images, and audio files in one convenient place.\n\nUsers can save shared content directly from supported applications using Android's Share feature, organize their saved media, and access their favorite resources whenever needed.",
    aboutVersionLabel = "Version",
    aboutCopyright = "© 2026 Asad Tech Solution. All rights reserved.",
    videoPlayError = "Unable to play this video inside the app.",
    audioPlayError = "Unable to play this audio file.",
    fileMissingError = "The saved file could not be found on this device.",
    platformName = { platform ->
        when (platform) {
            SocialPlatform.FACEBOOK -> "Facebook"
            SocialPlatform.INSTAGRAM -> "Instagram"
            SocialPlatform.YOUTUBE -> "YouTube"
            SocialPlatform.MESSENGER -> "Messenger"
            SocialPlatform.WHATSAPP -> "WhatsApp"
            SocialPlatform.X -> "X"
            SocialPlatform.TIKTOK -> "TikTok"
            SocialPlatform.GALLERY -> "Gallery"
            SocialPlatform.AUDIO_FILE -> "Audio"
            SocialPlatform.OTHER -> "Other"
        }
    },
)

private val BanglaStrings = AppStrings(
    language = AppLanguage.BN,
    appName = "FALCON VIDEO SAVER",
    searchSocialPlaceholder = "সোশ্যাল লিংক খুঁজুন...",
    searchMediaPlaceholder = "সংরক্ষিত মিডিয়া খুঁজুন...",
    navSocial = "সোশ্যাল",
    navMedia = "মিডিয়া",
    navSettings = "সেটিংস",
    actionShare = "শেয়ার করুন",
    actionDelete = "মুছে ফেলুন",
    actionCancel = "বাতিল",
    actionSave = "লিংক সেভ করুন",
    actionAddLink = "লিংক যোগ করুন",
    actionImportMedia = "মিডিয়া যোগ করুন",
    actionOpenExternal = "অন্য অ্যাপে খুলুন",
    actionClose = "বন্ধ করুন",
    actionBack = "পেছনে",
    actionClearSearch = "সার্চ মুছুন",
    moreOptionsDesc = "আরও অপশন",
    deleteConfirmTitle = "আইটেমটি মুছে ফেলবেন?",
    deleteConfirmMessage = "এই আইটেমটি Falcon Video Saver থেকে স্থায়ীভাবে মুছে যাবে।",
    deletedSuccess = "সফলভাবে মুছে ফেলা হয়েছে",
    savedSocialToast = { count -> if (count > 1) "$count টি লিংক সোশ্যালে সেভ হয়েছে" else "সোশ্যালে সেভ হয়েছে" },
    savedMediaToast = { count -> if (count > 1) "$count টি ফাইল অফলাইনে সেভ হয়েছে" else "মিডিয়াতে অফলাইনে সেভ হয়েছে" },
    invalidLinkError = "অনুগ্রহ করে একটি সঠিক ওয়েব লিংক (http/https) দিন।",
    unsupportedShareError = "এই ধরনের শেয়ার করা কনটেন্ট সমর্থিত নয়।",
    saveMediaError = "মিডিয়া ফাইলটি সেভ করা যায়নি।",
    openLinkError = "এই লিংক খোলার মতো কোনো অ্যাপ পাওয়া যায়নি।",
    openFileError = "এই ফাইল খোলার মতো কোনো অ্যাপ পাওয়া যায়নি।",
    addLinkDialogTitle = "সোশ্যাল লিংক সেভ করুন",
    addLinkDialogSubtitle = "Facebook, Instagram, YouTube, X বা যেকোনো প্ল্যাটফর্মের ভিডিও, রিল বা অডিও লিংক পেস্ট করুন।",
    linkUrlLabel = "লিংক URL",
    linkUrlPlaceholder = "https://...",
    linkTitleLabel = "শিরোনাম (ঐচ্ছিক)",
    linkTitlePlaceholder = "সংক্ষিপ্ত শিরোনাম লিখুন",
    linkBadgeNote = "লিংকগুলো মূল প্ল্যাটফর্মে খোলে — এগুলো ডাউনলোড করা ভিডিও ফাইল নয়।",
    emptySocialTitle = "এখনো কোনো সোশ্যাল লিংক সেভ করা হয়নি",
    emptySocialDesc = "Facebook, Instagram, YouTube, Messenger, WhatsApp বা X থেকে শেয়ার বাটনে চাপ দিয়ে Falcon Video Saver নির্বাচন করুন।",
    emptyMediaTitle = "এখনো কোনো মিডিয়া ফাইল সেভ করা হয়নি",
    emptyMediaDesc = "আপনার গ্যালারি বা অন্য অ্যাপ থেকে ছবি, ভিডিও বা অডিও শেয়ার করে অফলাইনে এখানে সেভ করে রাখুন।",
    emptySearchTitle = "কোনো মিল পাওয়া যায়নি",
    emptySearchDesc = "অন্য কোনো শব্দ দিয়ে খুঁজুন অথবা সার্চ বক্স খালি করুন।",
    badgeLink = "লিংক",
    badgeVideo = "ভিডিও",
    badgeImage = "ছবি",
    badgeAudio = "অডিও",
    badgeOffline = "অফলাইন",
    settingsTitle = "সেটিংস",
    settingsLanguageTitle = "ভাষা",
    settingsLanguageSubtitle = "অ্যাপের ভাষা নির্বাচন করুন",
    languageEnglish = "English",
    languageBangla = "বাংলা",
    settingsAppearanceTitle = "অ্যাপিয়ারেন্স / থিম",
    settingsAppearanceSubtitle = "অ্যাপের থিম পছন্দ করুন",
    themeDark = "ডার্ক থিম",
    themeLight = "লাইট থিম",
    themeSystem = "সিস্টেম ডিফল্ট",
    settingsAboutTitle = "সম্পর্কে",
    settingsAboutSubtitle = "অ্যাপের তথ্য, ডেভেলপার ও ভার্সন",
    aboutScreenTitle = "অ্যাপ সম্পর্কে",
    aboutAppName = "FALCON VIDEO SAVER",
    aboutDeveloperLabel = "ডেভেলপার",
    aboutDeveloperValue = "MD Asaduzzaman",
    aboutFounderLabel = "প্রতিষ্ঠাতা",
    aboutFounderValue = "Asad Tech Solution",
    aboutPurposeTitle = "অ্যাপ্লিকেশন সম্পর্কে",
    aboutPurposeBody = "Falcon Video Saver হলো একটি ব্যক্তিগত মিডিয়া ম্যানেজমেন্ট অ্যাপ্লিকেশন, যা ব্যবহারকারীদের প্রিয় সোশ্যাল মিডিয়া লিংক, ভিডিও, ছবি এবং অডিও ফাইল একটি সুবিধাজনক স্থানে সেভ, সাজানো এবং সহজে অ্যাক্সেস করতে সাহায্য করে।\n\nব্যবহারকারীরা অ্যান্ড্রয়েডের শেয়ার ফিচার ব্যবহার করে সমর্থিত অ্যাপগুলো থেকে সরাসরি কনটেন্ট সেভ করতে, নিজেদের সংরক্ষিত মিডিয়া গুছিয়ে রাখতে এবং প্রয়োজনের সময় যেকোনো সময় দেখতে পারবেন।",
    aboutVersionLabel = "ভার্সন",
    aboutCopyright = "© ২০২৬ Asad Tech Solution। সর্বস্বত্ব সংরক্ষিত।",
    videoPlayError = "এই ভিডিওটি অ্যাপের ভেতর চালানো যায়নি।",
    audioPlayError = "এই অডিও ফাইলটি চালানো যায়নি।",
    fileMissingError = "সেভ করা ফাইলটি ফোনে খুঁজে পাওয়া যায়নি।",
    platformName = { platform ->
        when (platform) {
            SocialPlatform.FACEBOOK -> "Facebook"
            SocialPlatform.INSTAGRAM -> "Instagram"
            SocialPlatform.YOUTUBE -> "YouTube"
            SocialPlatform.MESSENGER -> "Messenger"
            SocialPlatform.WHATSAPP -> "WhatsApp"
            SocialPlatform.X -> "X"
            SocialPlatform.TIKTOK -> "TikTok"
            SocialPlatform.GALLERY -> "গ্যালারি"
            SocialPlatform.AUDIO_FILE -> "অডিও"
            SocialPlatform.OTHER -> "অন্যান্য"
        }
    },
)

fun stringsFor(language: AppLanguage): AppStrings {
    return when (language) {
        AppLanguage.EN -> EnglishStrings
        AppLanguage.BN -> BanglaStrings
    }
}

val LocalAppStrings = staticCompositionLocalOf { EnglishStrings }
