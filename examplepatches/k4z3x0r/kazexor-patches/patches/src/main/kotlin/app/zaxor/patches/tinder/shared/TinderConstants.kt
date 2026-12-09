// patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Tinder X0R constants & 56 Feature IDs

package app.zaxor.patches.tinder.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object TinderConstants {
    const val PACKAGE_NAME = "com.tinder"
    const val EXTENSION_FILE = "extensions/tinder.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/tinder/"

    /**
     * Verified official Tinder signing certificate SHA-256 (O=Tinder).
     * Verified cryptographically against stock com.tinder 17.46.1 (vc 17460123) & 17.45.0 (vc 17450019).
     */
    const val TINDER_SIGNATURE_SHA256 =
        "8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b"
    const val TINDER_SIGNATURE_SHA1 =
        "609823baed399d9a97138d636550ebe82014cf2e"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/tinder/TinderRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/tinder/TinderSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/tinder/TinderHooks;"
    const val SIGNATURE_CLASS = "Lapp/zaxor/extension/tinder/TinderSignature;"
    const val DISTANCE_CLASS = "Lapp/zaxor/extension/tinder/TinderDistanceOrder;"
    const val BLOCK_BUTTON_CLASS = "Lapp/zaxor/extension/tinder/TinderBlockButton;"
    const val PRIVACY_BRIDGE_CLASS = "Lapp/zaxor/extension/tinder/TinderPrivacyBridge;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/tinder/TinderWindowController;"
    const val WAVE_V_CONTROLLER_CLASS = "Lapp/zaxor/extension/tinder/TinderWaveVController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.tinder.TinderSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_SWIPE = "Swipe & Discovery"
    const val CATEGORY_ADS = "Ads & Upsells"
    const val CATEGORY_PRIVACY = "Privacy & Stealth"
    const val CATEGORY_SYSTEM = "Interface & System"

    val COMPATIBILITY_TINDER = Compatibility(
        name = "Tinder",
        packageName = PACKAGE_NAME,
        description = "Customize Tinder with Tinder X0R (57 non-root patches): Unlimited Rewind, Distance First on swipe cards, Block User Button, Swipe Stats, Accidental Super Like / Swipe-Up Guard, Conscious Swipe Session Budget, High-Contrast Profile Bio Scrim, Pre-Upload EXIF & GPS Stripper, Offline Date Safety Checklist, Pass Confirm Guard, Mindful Session Break Timer, Profile Bio Copy, GmsCore/MicroG-RE Google Sign-In & Login Compatibility Guide, comprehensive Ads/Sponsored/Banners/Upsells/Rewarded-Video removal, Anti-Screenshot & Anti-Recording Detection, Ghost Typing Indicator, Tracker & Link Sanitizer, Biometric/PIN App Lock, AMOLED/120Hz/OLED Dimmer, Headphone Auto-Pause, Thermal/Battery Governor, WebView Preconnect Fix, Push Notification Signature Spoof, and Side-by-Side Clone.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFE3C72,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(TINDER_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "17.46.1",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 17460123),
                minSdk = 32,
            ),
            AppTarget(
                version = "17.45.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 17450019),
                minSdk = 32,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 32,
            ),
        ),
    )
}

internal object TinderFeatureId {
    // Swipe & Discovery (12)
    const val UNLIMITED_REWIND = "unlimited_rewind"
    const val DISTANCE_FIRST = "distance_first"
    const val BLOCK_USER_BUTTON = "block_user_button"
    const val SWIPE_STATS = "swipe_stats"
    const val CONFIRM_SUPER_LIKE = "confirm_super_like"
    const val VERSION_WATERMARK = "version_watermark"
    const val DAILY_SWIPE_GUARD = "daily_swipe_guard"
    const val MATCH_NOTES_VAULT = "match_notes_vault"
    const val ICEBREAKER_TEMPLATES = "icebreaker_templates"
    const val PASS_UNMATCH_CONFIRM_GUARD = "pass_unmatch_confirm_guard"
    const val SWIPE_SESSION_BREAK_TIMER = "swipe_session_break_timer"
    const val PROFILE_BIO_COPY_SHORTCUT = "profile_bio_copy_shortcut"

    // Ads & Upsells (10)
    const val REMOVE_SWIPE_ADS = "remove_swipe_ads"
    const val REMOVE_SPONSORED_MESSAGES = "remove_sponsored_messages"
    const val REMOVE_OFFER_PILL = "remove_offer_pill"
    const val REMOVE_PLAN_BANNERS = "remove_plan_banners"
    const val REMOVE_UPSELL_DIALOGS = "remove_upsell_dialogs"
    const val DISABLE_LIKES_YOU_UPSELL = "disable_likes_you_upsell"
    const val DISABLE_REWARDED_VIDEO_SHEETS = "disable_rewarded_video_sheets"
    const val DISABLE_PAYWALL_FLOW = "disable_paywall_flow"
    const val DISABLE_DYNAMIC_PAYWALL = "disable_dynamic_paywall"
    const val DISABLE_CONSENT_PROMPT = "disable_consent_prompt"

    // Privacy & Stealth (7)
    const val BLOCK_SCREENSHOT_DETECTION = "block_screenshot_detection"
    const val GHOST_TYPING_INDICATOR = "ghost_typing_indicator"
    const val BLOCK_TRACKERS = "block_trackers"
    const val SANITIZE_SHARING_LINKS = "sanitize_sharing_links"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val PER_APP_PROXY_ROUTER = "per_app_proxy_router"

    // Interface & System (21)
    const val FIX_WEBVIEW_PRECONNECT = "fix_webview_preconnect"
    const val SPOOF_SIGNATURE = "spoof_signature"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val LOGIN_COMPATIBILITY_HELPER = "login_compatibility_helper"
    const val HEADPHONE_AUTOPAUSE = "headphone_autopause"
    const val THERMAL_BATTERY_GOVERNOR = "thermal_battery_governor"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val AMOLED_THEME = "amoled_theme"
    const val SCREEN_COMFORT_DIMMER = "screen_comfort_dimmer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val KEEP_SCREEN_ON = "keep_screen_on"
    const val ORIENTATION_LOCK = "orientation_lock"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val GRAYSCALE_MINDFUL_MODE = "grayscale_mindful_mode"
    const val OUTDOOR_CARD_BRIGHTNESS = "outdoor_card_brightness"
    const val CUSTOM_UI_FONT_SCALE = "custom_ui_font_scale"
    const val STORAGE_CACHE_CLEANER = "storage_cache_cleaner"

    // Wave V Original Non-Root Innovations (5)
    const val TINDER_ACCIDENTAL_SUPERLIKE_GUARD = "tinder_accidental_superlike_guard"
    const val TINDER_SESSION_SWIPE_BUDGET = "tinder_session_swipe_budget"
    const val TINDER_HIGH_CONTRAST_BIO_TEXT = "tinder_high_contrast_bio_text"
    const val TINDER_PRE_UPLOAD_EXIF_STRIP = "tinder_pre_upload_exif_strip"
    const val TINDER_OFFLINE_SAFETY_CHECKLIST = "tinder_offline_safety_checklist"
}
