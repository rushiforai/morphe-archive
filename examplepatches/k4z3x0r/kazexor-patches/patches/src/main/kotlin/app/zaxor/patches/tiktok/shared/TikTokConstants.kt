// patches/src/main/kotlin/app/zaxor/patches/tiktok/shared/TikTokConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Constants & Feature IDs for TikTok X0R

package app.zaxor.patches.tiktok.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object TikTokConstants {
    const val PACKAGE_NAME = "com.zhiliaoapp.musically"
    const val EXTENSION_FILE = "extensions/tiktok.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/tiktok/"
    const val CORE_CLASS = "${EXTENSION_PREFIX}TikTokCore;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.tiktok.TikTokSettingsActivity"

    const val CATEGORY_SETTINGS = "TikTok X0R · Settings"
    const val CATEGORY_ADS = "TikTok X0R · Ads & Privacy"
    const val CATEGORY_FEED = "TikTok X0R · Feed & Playback"
    const val CATEGORY_SYSTEM = "TikTok X0R · System"

    val COMPATIBILITY_TIKTOK = Compatibility(
        name = "TikTok",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFE2C55,
        targets = listOf(
            AppTarget(version = "48.1.3", minSdk = 24),
            AppTarget(version = "47.9.3", minSdk = 24),
            AppTarget(version = "47.4.3", minSdk = 24),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}

object TikTokFeatureId {
    const val BLOCK_FEED_ADS = "block_feed_ads"
    const val SKIP_SPLASH_ADS = "skip_splash_ads"
    const val DISABLE_TELEMETRY = "disable_telemetry"
    const val SANITIZE_LINKS = "sanitize_links"
    const val DISABLE_PITAYA_AI = "disable_pitaya_ai"
    const val FORCE_SDR = "force_sdr"
    const val STOP_LOOPING = "stop_looping"
    const val ORIGINAL_AUDIO = "original_audio"
    const val BLOCK_POPUPS = "block_popups"
    const val HIDE_POI_OVERLAYS = "hide_poi_overlays"
    const val HIDE_SHOP_LIVE = "hide_shop_live"
    const val HIDE_AI_CONTENT = "hide_ai_content"
    const val EXACT_COUNTS = "exact_counts"
    const val PIP_SUPPORT = "pip_support"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val AMOLED_NIGHT_COMFORT = "amoled_night_comfort"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL_IDS: Set<String> = setOf(
        BLOCK_FEED_ADS, SKIP_SPLASH_ADS, DISABLE_TELEMETRY, SANITIZE_LINKS,
        DISABLE_PITAYA_AI, FORCE_SDR, STOP_LOOPING, ORIGINAL_AUDIO, BLOCK_POPUPS,
        HIDE_POI_OVERLAYS, HIDE_SHOP_LIVE, HIDE_AI_CONTENT, EXACT_COUNTS,
        PIP_SUPPORT, HIGH_REFRESH_RATE,
        AMOLED_NIGHT_COMFORT, KEEP_SCREEN_AWAKE, CUSTOM_APP_NAME, CHANGE_PACKAGE_NAME,
    )
}
