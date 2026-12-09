// patches/src/main/kotlin/app/zaxor/patches/tiktoklite/shared/TikTokLiteConstants.kt
// Kotlin / Morphe Patcher 2.7 / Shared constants & compatibility targets for TikTok Lite X0R
// Portions inspired by KyVexo/tiktok-lite-patches (GPL-3.0).

package app.zaxor.patches.tiktoklite.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object TikTokLiteConstants {
    const val PACKAGE_NAME = "com.zhiliaoapp.musically.go"
    const val EXTENSION_MPE = "extensions/tiktoklite.mpe"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/tiktoklite/TikTokLiteRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/tiktoklite/TikTokLiteSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/tiktoklite/TikTokLiteHooks;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.tiktoklite.TikTokLiteSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_FEED = "Feed"
    const val CATEGORY_PLAYBACK = "Playback"
    const val CATEGORY_PRIVACY = "Privacy"
    const val CATEGORY_UI = "Interface"
    const val CATEGORY_SYSTEM = "System"

    val COMPATIBILITY_TIKTOK_LITE = Compatibility(
        name = "TikTok Lite",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFE2C55,
        targets = listOf(
            AppTarget(version = "48.1.2", minSdk = 21),
            AppTarget(version = "47.8.2", minSdk = 21),
        ),
    )
}

internal enum class TikTokLiteFeatureId(val id: String) {
    HIDE_FEED_ADS("hide_feed_ads"),
    CLEAN_SHARE_LINKS("clean_share_links"),
    STOP_VIDEO_LOOPING("stop_video_looping"),
    SHOW_EXACT_COUNTS("show_exact_counts"),
    SHOW_VIDEO_SEEKBAR("show_video_seekbar"),
    PREFER_CLEAN_DOWNLOAD("prefer_clean_download"),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection"),
    BLOCK_AD_TELEMETRY("block_ad_telemetry"),
    PAUSE_FIRST_VIDEO("pause_first_video"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
    CLONE_PACKAGE_BRANDING("clone_package_branding"),
}
