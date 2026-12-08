// patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Photos X0R constants & 29 Feature IDs

package app.zaxor.patches.photos.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object PhotosConstants {
    const val PACKAGE_NAME = "com.google.android.apps.photos"
    const val EXTENSION_FILE = "extensions/photos.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/photos/"

    /**
     * Verified official Google Photos signing certificates (cryptographically verified against stock 8.3.0.1035852144):
     * - API 33+ signer: CN=Android, O=Google Inc.
     * - API 24-32 lineage signer: O=Google, Inc
     */
    const val GOOGLE_PHOTOS_CERT_SHA256_V3 =
        "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6"
    const val GOOGLE_PHOTOS_CERT_SHA256_LEGACY =
        "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"
    const val GOOGLE_PHOTOS_LEGACY_SHA1 =
        "24bb24c05e47e0aefa68a58a766179d9b613a600"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/photos/PhotosRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/photos/PhotosSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/photos/PhotosHooks;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/photos/PhotosWindowController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.photos.PhotosSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_CLEAN_AI = "Clean, AI & Promos"
    const val CATEGORY_MEDIA_DCIM = "Camera & Local Media"
    const val CATEGORY_VIEWER = "Viewer & Display"
    const val CATEGORY_PRIVACY = "Privacy & Security"
    const val CATEGORY_SYSTEM = "MicroG & System"

    val COMPATIBILITY_PHOTOS = Compatibility(
        name = "Google Photos",
        packageName = PACKAGE_NAME,
        description = "Customize Google Photos with Photos X0R (Aurora X0R v2): Hide AI/Gemini/Ask Photos, Hide Google One/Storage/Memories/Print promos, Remove Telemetry (Firebase/Clearcut/Primes/Surveys/GrowthKit), Only DCIM/Camera counts as Camera, DCIM Backup Control, Independent Media Scanner, AMOLED Pure Black, Viewer Brightness Boost, 120Hz, OLED Night Dimmer, Lossless EXIF/GPS Scrubber, Share Link Sanitizer, Biometric/PIN App Lock, Recents Shield, MicroG-RE Support, and Side-by-Side Clone (100% non-root, zero paid-storage spoofing).",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(GOOGLE_PHOTOS_CERT_SHA256_V3, GOOGLE_PHOTOS_CERT_SHA256_LEGACY),
        targets = listOf(
            AppTarget(
                version = "8.3.0.1035852144",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 52801740,
                    SupportedAbi.X86_64 to 52801740,
                ),
                minSdk = 26,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 26,
            ),
        ),
    )
}

internal object PhotosFeatureId {
    // Clean, AI & Promos (5)
    const val HIDE_AI_TOOLS = "hide_ai_tools"
    const val HIDE_STORAGE_PROMOS = "hide_storage_promos"
    const val HIDE_MEMORIES_NAGS = "hide_memories_nags"
    const val HIDE_PRINT_SHOP_OFFERS = "hide_print_shop_offers"
    const val REMOVE_TELEMETRY = "remove_telemetry"

    // Camera & Local Media (5)
    const val ONLY_REAL_CAMERA_DCIM = "only_real_camera_dcim"
    const val ENABLE_DCIM_BACKUP_CONTROL = "enable_dcim_backup_control"
    const val FIX_DCIM_CLASSIFICATION = "fix_dcim_classification"
    const val INDEPENDENT_MEDIA_SCANNER = "independent_media_scanner"
    const val LIFT_200MB_MEDIA_CAP = "lift_200mb_media_cap"

    // Viewer & Display (6)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val VIEWER_MAX_BRIGHTNESS = "viewer_max_brightness"
    const val KEEP_SCREEN_ON_VIEWER = "keep_screen_on_viewer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val DISABLE_HAPTICS = "disable_haptics"

    // Privacy & Security (6)
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val EXIF_PRIVACY_SCRUBBER = "exif_privacy_scrubber"
    const val SANITIZE_SHARED_LINKS = "sanitize_shared_links"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val CACHE_DIAGNOSTICS_CLEANER = "cache_diagnostics_cleaner"

    // MicroG & System (7)
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val FIX_SELECTED_ACCOUNT = "fix_selected_account"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
}
