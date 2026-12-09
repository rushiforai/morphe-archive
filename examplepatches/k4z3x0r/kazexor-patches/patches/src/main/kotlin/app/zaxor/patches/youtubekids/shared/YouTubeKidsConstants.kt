// patches/src/main/kotlin/app/zaxor/patches/youtubekids/shared/YouTubeKidsConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for YouTube Kids X0R

package app.zaxor.patches.youtubekids.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object YouTubeKidsConstants {
    const val PACKAGE_NAME = "com.google.android.apps.youtube.kids"
    const val EXTENSION_FILE = "extensions/youtubekids.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/youtubekids/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}YouTubeKidsCore;"
    const val WAVE_V_HELPERS_CLASS = "${EXTENSION_PREFIX}YouTubeKidsWaveVHelpers;"
    const val DROPPING_LIST_CLASS = "${EXTENSION_PREFIX}YouTubeKidsCore\$DroppingList;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.youtubekids.YouTubeKidsSettingsActivity"

    const val SIGNATURE_SHA1 = "24bb24c05e47e0aefa68a58a766179d9b613a600"

    const val CATEGORY_SETTINGS = "YouTube Kids X0R · Settings"
    const val CATEGORY_ADS = "YouTube Kids X0R · Ads & Privacy"
    const val CATEGORY_EXPERIENCE = "YouTube Kids X0R · Parent & UI"
    const val CATEGORY_SYSTEM = "YouTube Kids X0R · System"

    val COMPATIBILITY_YOUTUBE_KIDS = Compatibility(
        name = "YouTube Kids",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget(version = "11.47.542", minSdk = 24),
            AppTarget(version = "11.47.541", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object YouTubeKidsFeatureId {
    const val HIDE_VIDEO_ADS = "hide_video_ads"
    const val BLOCK_TRACKING = "block_tracking"
    const val HIDE_REVIEW_PROMPT = "hide_review_prompt"
    const val SKIP_PARENT_TOUR = "skip_parent_tour"
    const val HIDE_SIGNIN_TAB = "hide_signin_tab"
    const val REMOVE_PERMISSIONS = "remove_permissions"
    const val CHANNEL_ALLOWLIST = "channel_allowlist"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val NIGHT_DIMMER_BEDTIME = "night_dimmer_bedtime"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    // Wave V Child Safety, Wellness & Accessibility (6)
    const val BEDTIME_GENTLE_DIMMER = "bedtime_gentle_dimmer"
    const val SESSION_BREAK_REMINDER = "session_break_reminder"
    const val SAFE_VOLUME_CEILING = "safe_volume_ceiling"
    const val HIGH_CONTRAST_CAPTIONS = "high_contrast_captions"
    const val ACCIDENTAL_BACK_LOCK = "accidental_back_lock"
    const val LOCAL_WATCH_TIME_SUMMARY = "local_watch_time_summary"

    val ALL_IDS: Set<String> = setOf(
        HIDE_VIDEO_ADS,
        BLOCK_TRACKING,
        HIDE_REVIEW_PROMPT,
        SKIP_PARENT_TOUR,
        HIDE_SIGNIN_TAB,
        REMOVE_PERMISSIONS,
        CHANNEL_ALLOWLIST,
        GMSCORE_SUPPORT,
        NIGHT_DIMMER_BEDTIME,
        CUSTOM_APP_NAME,
        CHANGE_PACKAGE_NAME,
        BEDTIME_GENTLE_DIMMER,
        SESSION_BREAK_REMINDER,
        SAFE_VOLUME_CEILING,
        HIGH_CONTRAST_CAPTIONS,
        ACCIDENTAL_BACK_LOCK,
        LOCAL_WATCH_TIME_SUMMARY,
    )
}
