/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Photos X0R constants & 39 Feature IDs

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
        description = "Customize Google Photos with Photos X0R (59 non-root patches, Aurora X0R v4.0 · 222 languages + 26 variants, 17 RTL): Hide AI/Gemini/Ask Photos, Hide Google One/Storage/Memories/Print promos, Remove Telemetry, Only DCIM/Camera counts as Camera, DCIM Backup Control, Independent Media Scanner, Local Duplicate Hash Inspector, AMOLED Pure Black, Grayscale Monochrome Viewing, Custom UI Font Scale, Viewer Brightness Boost, Viewer Orientation Lock, Viewer Double-Back Guard, EXIF HUD, Pre-Share EXIF Privacy Audit Badge, Video Loudness Normalizer, Viewing Session Timer & Eye-Rest Guard, 120Hz with Thermal/Battery Governor, OLED Night & Viewer Comfort Dimmer, WCAG AA High-Contrast Date Headers, Low-Memory Thumbnail Trim Guard, Lossless EXIF/GPS Scrubber, Offline Photo Notes & Journal Vaults, .nomedia Cache Shield, Per-App Proxy Router, Headphone Auto-Pause, Metered Backup Reminder, Share Link Sanitizer, Biometric/PIN App Lock, Recents Shield, MicroG-RE Support, and Side-by-Side Clone.",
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
    const val AUTO_DOWNLOAD_AI_MODELS = "auto_download_ai_models"
    const val RESTORE_MADE_FOR_YOU = "restore_made_for_you"

    // Camera & Local Media (7)
    const val ONLY_REAL_CAMERA_DCIM = "only_real_camera_dcim"
    const val ENABLE_DCIM_BACKUP_CONTROL = "enable_dcim_backup_control"
    const val FIX_DCIM_CLASSIFICATION = "fix_dcim_classification"
    const val INDEPENDENT_MEDIA_SCANNER = "independent_media_scanner"
    const val LIFT_200MB_MEDIA_CAP = "lift_200mb_media_cap"
    const val UPLOAD_PHOTOS_ONLY = "upload_photos_only"
    const val TIMELINE_FOLDER_FILTER = "timeline_folder_filter"

    // Viewer & Display (17)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val VIEWER_MAX_BRIGHTNESS = "viewer_max_brightness"
    const val KEEP_SCREEN_ON_VIEWER = "keep_screen_on_viewer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val FLOATING_TAB_BAR = "floating_tab_bar"
    const val STORY_FONTS_MEMORY_CAROUSEL = "story_fonts_memory_carousel"
    const val EXYNOS_VIDEO_COMPAT = "exynos_video_compat"
    const val VIEWER_DOUBLE_BACK_GUARD = "viewer_double_back_guard"
    const val MONOCHROME_VIEWING_MODE = "monochrome_viewing_mode"
    const val VIEWER_ORIENTATION_LOCK = "viewer_orientation_lock"
    const val EXIF_HUD_INSPECTOR = "exif_hud_inspector"
    const val VIDEO_LOUDNESS_NORMALIZER = "video_loudness_normalizer"
    const val CUSTOM_UI_FONT_SCALE = "custom_ui_font_scale"
    const val VIEWING_SESSION_TIMER = "viewing_session_timer"
    const val VIEWER_SESSION_TIMER = "viewer_session_timer"

    // Privacy & Security (9)
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val EXIF_PRIVACY_SCRUBBER = "exif_privacy_scrubber"
    const val SANITIZE_SHARED_LINKS = "sanitize_shared_links"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val CACHE_DIAGNOSTICS_CLEANER = "cache_diagnostics_cleaner"
    const val LOCAL_PHOTO_NOTES_VAULT = "local_photo_notes_vault"
    const val NOMEDIA_FOLDER_SHIELD = "nomedia_folder_shield"
    const val PHOTO_JOURNAL_VAULT = "photo_journal_vault"

    // MicroG & System (14)
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val FIX_SELECTED_ACCOUNT = "fix_selected_account"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val PHOTOS_TOOLKIT = "photos_toolkit"
    const val PHENOTYPE_FLAG_MANAGER = "phenotype_flag_manager"
    const val HEADPHONE_AUTOPAUSE = "headphone_autopause"
    const val METERED_BACKUP_REMINDER = "metered_backup_reminder"
    const val THERMAL_BATTERY_GOVERNOR = "thermal_battery_governor"
    const val PER_APP_PROXY_ROUTER = "per_app_proxy_router"

    // Wave V Original Non-Root Innovations (5)
    const val PHOTOS_DUPLICATE_HASH_SCANNER = "photos_duplicate_hash_scanner"
    const val PHOTOS_EXIF_PRIVACY_PREVIEW = "photos_exif_privacy_preview"
    const val PHOTOS_OLED_VIEWER_DIMMER = "photos_oled_viewer_dimmer"
    const val PHOTOS_HIGH_CONTRAST_DATES = "photos_high_contrast_dates"
    const val PHOTOS_THUMBNAIL_MEM_GUARD = "photos_thumbnail_mem_guard"
}
