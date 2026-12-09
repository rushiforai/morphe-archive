// patches/src/main/kotlin/app/zaxor/patches/whatsapp/shared/WhatsAppConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical WhatsApp X0R constants & 35 Feature IDs

package app.zaxor.patches.whatsapp.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object WhatsAppConstants {
    const val PACKAGE_NAME = "com.whatsapp"
    const val EXTENSION_FILE = "extensions/whatsapp.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/whatsapp/"

    /**
     * Verified official WhatsApp LLC signing certificates for stock com.whatsapp 2.26.47.82 (vc 264708200, minSdk 23):
     * primary v3 rotated certificate + legacy lineage certificate.
     */
    const val WHATSAPP_SIGNATURE_SHA256 =
        "fb920d381bee1b2093f27dc8f13d994da629dc91887d0529b35c9a2dc4f4a6c2"
    const val WHATSAPP_SIGNATURE_LEGACY_SHA256 =
        "3987d043d10aefaf5a8710b3671418fe57e0e19b653c9df82558feb5ffce5d44"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/whatsapp/WhatsAppRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/whatsapp/WhatsAppSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/whatsapp/WhatsAppHooks;"
    const val WAVE_V_HELPERS_CLASS = "Lapp/zaxor/extension/whatsapp/WhatsAppWaveVHelpers;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/whatsapp/WhatsAppWindowController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.whatsapp.WhatsAppSettingsActivity"
    const val HOME_ACTIVITY_NAME = "com.whatsapp.home.ui.HomeActivity"
    const val MAIN_ACTIVITY_NAME = "com.whatsapp.Main"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Stealth"
    const val CATEGORY_MEDIA_UI = "Media & Clean UI"
    const val CATEGORY_SYSTEM = "Display & System"

    val COMPATIBILITY_WHATSAPP = Compatibility(
        name = "WhatsApp",
        packageName = PACKAGE_NAME,
        description = "Customize WhatsApp with WhatsApp X0R: Live-toggleable Anti-Revoke (Keep Deleted Messages), Hide Read Receipts (Blue Ticks), Hide Typing Indicator, Freeze Last Seen, Remove Meta AI Entry Points, HD Media Quality, Block Falco Telemetry, MicroG Compatibility, Local Backup Friendliness, Software Expired Dialog Suppression, Link Sanitizer, Private Contact Notes, Quick Replies, AMOLED/120Hz/OLED Dimmer, Double-Back Exit, and Side-by-Side Clone (100% non-root, preserves sender View-Once privacy).",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x25D366,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(WHATSAPP_SIGNATURE_SHA256, WHATSAPP_SIGNATURE_LEGACY_SHA256),
        targets = listOf(
            AppTarget(
                version = "2.26.48.75",
                versionCode = 264807549,
                minSdk = 23,
            ),
            AppTarget(
                version = "2.26.47.82",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 264708200),
                minSdk = 23,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 23,
            ),
        ),
    )
}

internal object WhatsAppFeatureId {
    // Privacy & Stealth (7)
    const val HIDE_READ_RECEIPTS = "hide_read_receipts"
    const val HIDE_TYPING_INDICATOR = "hide_typing_indicator"
    const val FREEZE_LAST_SEEN = "freeze_last_seen"
    const val KEEP_DELETED_MESSAGES = "keep_deleted_messages"
    const val BLOCK_FALCO_TELEMETRY = "block_falco_telemetry"
    const val SANITIZE_SHARING_LINKS = "sanitize_sharing_links"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"

    // Media & Clean UI (5)
    const val REMOVE_META_AI = "remove_meta_ai"
    const val HD_MEDIA_QUALITY = "hd_media_quality"
    const val SUPPRESS_SOFTWARE_EXPIRED = "suppress_software_expired"
    const val QUICK_REPLY_TEMPLATES = "quick_reply_templates"
    const val CONTACT_NOTES_VAULT = "contact_notes_vault"

    // Appearance & Display (4)
    const val AMOLED_THEME = "amoled_theme"
    const val SCREEN_COMFORT_DIMMER = "screen_comfort_dimmer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_ON = "keep_screen_on"

    // System, Compatibility & Cloning (7)
    const val MICROG_COMPATIBILITY = "microg_compatibility"
    const val ENABLE_LOCAL_BACKUP = "enable_local_backup"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    // Wave V UX, Safety Guards, Privacy Hygiene & Accessibility (12)
    const val CONFIRM_VOICE_VIDEO_CALL = "confirm_voice_video_call"
    const val CONFIRM_STATUS_POST = "confirm_status_post"
    const val HIDE_CHANNELS_CLUTTER = "hide_channels_clutter"
    const val HIDE_META_AI_ENTRY = "hide_meta_ai_entry"
    const val CLEAN_SHARED_URLS = "clean_shared_urls"
    const val HIGH_CONTRAST_TIMESTAMPS = "high_contrast_timestamps"
    const val KEEP_SCREEN_ON_CALLS = "keep_screen_on_calls"
    const val HEADPHONE_UNPLUG_AUTOPAUSE = "headphone_unplug_autopause"
    const val STRIP_UPLOAD_EXIF = "strip_upload_exif"
    const val LOCAL_QUICK_REPLY_TEMPLATES = "local_quick_reply_templates"
    const val DOUBLE_BACK_EXIT_GUARD = "double_back_exit_guard"
    const val THERMAL_SCROLL_GOVERNOR = "thermal_scroll_governor"
}
