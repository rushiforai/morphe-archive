/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Photos X0R constants & 38 Feature IDs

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
    const val CLEAN_SHARE_PROVIDER_NAME = "app.zaxor.extension.photos.PhotosCleanShareProvider"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_MEDIA_DCIM = "01 · Camera & Local Media"
    const val CATEGORY_VIEWER = "02 · Viewer & Display"
    const val CATEGORY_CLEAN_AI = "03 · Clean, AI & Promos"
    const val CATEGORY_PRIVACY = "04 · Privacy & Security"
    const val CATEGORY_SYSTEM = "05 · MicroG & System"

    val COMPATIBILITY_PHOTOS = Compatibility(
        name = "Google Photos",
        packageName = PACKAGE_NAME,
        description = "Customize Google Photos with Photos Aurora (35 consolidated Studio & Feature non-root patches, 56 live in-app controls, 32+ Flagship Studios, Aurora v5.1 · 222 languages + 26 variants, 17 RTL): Auto Pixel XL 4K Unlimited Original Device Profile Engine (with Media3/ExoPlayer/CameraX/WorkManager isolation) + 3-Layer Play Protect Guard, Smart Backup Grace Window, Quick Share Privacy & Watermark Profiles, Filename-to-EXIF Date & GPS Restorer, Immich & WebDAV Local NAS Bridge, Smart Screenshot Auto-Expiry, Restore Creations & Made-for-You Archive, Proactive On-Device AI & MDD Prefetcher, Floating Pill Dock & Story Typography, External SD & USB OTG Gallery Bridge, Pro AI Video Boost & Relighting, Local Face Clustering & Private Album Filters, RAW Retention & Locked Folder Readiness, 10 GiB 4K Cap & Smart Video Backup Filter, Auto-Scrub EXIF/GPS on Share, Storage Hygiene & Android 11+ System Trash, Portable AES-256-GCM Encrypted Vault (.kxv), Timeline Filter v2, MX Viewer Gestures, Live EXIF Camera HUD, Bottom Nav Customizer, 6 Real Adaptive Vector Launcher Icons, Hide AI/Gemini & Promos, DCIM Control, Dynamic AMOLED Pure Black, Biometric/PIN App Lock, MicroG-RE Support, and Side-by-Side Clone.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(
            GOOGLE_PHOTOS_CERT_SHA256_V3,
            GOOGLE_PHOTOS_CERT_SHA256_LEGACY,
            "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d",
        ),
        targets = listOf(
            AppTarget(
                version = "8.3.0.1035852144",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 52801743,
                    SupportedAbi.X86_64 to 52801725,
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
    // Clean, AI, Promos & Navigation (7)
    const val HIDE_AI_TOOLS = "hide_ai_tools"
    const val HIDE_STORAGE_PROMOS = "hide_storage_promos"
    const val HIDE_MEMORIES_NAGS = "hide_memories_nags"
    const val HIDE_MEMORIES_CAROUSEL = "hide_memories_carousel"
    const val HIDE_PRINT_SHOP_OFFERS = "hide_print_shop_offers"
    const val CUSTOMIZE_BOTTOM_NAV = "customize_bottom_nav"
    const val REMOVE_TELEMETRY = "remove_telemetry"

    // Camera, DCIM & Local Media (9)
    const val ONLY_REAL_CAMERA_DCIM = "only_real_camera_dcim"
    const val ENABLE_DCIM_BACKUP_CONTROL = "enable_dcim_backup_control"
    const val FIX_DCIM_CLASSIFICATION = "fix_dcim_classification"
    const val INDEPENDENT_MEDIA_SCANNER = "independent_media_scanner"
    const val LIFT_200MB_MEDIA_CAP = "lift_200mb_media_cap"
    const val SMART_VIDEO_BACKUP_CAP = "smart_video_backup_cap"
    const val SMART_POWER_NETWORK_BACKUP = "smart_power_network_backup"
    const val TIMELINE_FOLDER_FILTER = "timeline_folder_filter"
    const val STORAGE_HYGIENE_CLEANER = "storage_hygiene_cleaner"

    // Viewer, Display, Gestures & Video (12)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_ON_VIEWER = "keep_screen_on_viewer"
    const val VIEWER_MAX_BRIGHTNESS = "viewer_max_brightness"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val DISABLE_ULTRA_HDR_BOOST = "disable_ultra_hdr_boost"
    const val HIDE_CONFIRM_CAST_BUTTON = "hide_confirm_cast_button"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val VIEWER_SWIPE_GESTURES = "viewer_swipe_gestures"
    const val LIVE_EXIF_HUD = "live_exif_hud"
    const val VIDEO_PLAYBACK_CONTROLS = "video_playback_controls"
    const val DISABLE_GRID_VIDEO_AUTOPLAY = "disable_grid_video_autoplay"

    // Privacy, Security & Clean Share (7)
    const val AUTO_SCRUB_EXIF_ON_SHARE = "auto_scrub_exif_on_share"
    const val EXIF_PRIVACY_SCRUBBER = "exif_privacy_scrubber"
    const val SANITIZE_SHARED_LINKS = "sanitize_shared_links"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val SAFE_DELETE_CLOUD_GUARD = "safe_delete_cloud_guard"
    const val CACHE_DIAGNOSTICS_CLEANER = "cache_diagnostics_cleaner"

    // MicroG & System (8)
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val DEVICE_PROFILE_SPOOF = "device_profile_spoof"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val FIX_SELECTED_ACCOUNT = "fix_selected_account"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val PHENOTYPE_FLAG_LAB = "phenotype_flag_lab"
    const val RESTORE_MADE_FOR_YOU_CREATIONS = "restore_made_for_you_creations"
    const val PROACTIVE_AI_MODEL_PREFETCH = "proactive_ai_model_prefetch"
    const val FLOATING_DOCK_STORY_TYPOGRAPHY = "floating_dock_story_typography"
    const val EXTERNAL_USB_OTG_BRIDGE = "external_usb_otg_bridge"
    const val PRO_VIDEO_BOOST_RELIGHTING = "pro_video_boost_relighting"
    const val LOCAL_FACE_CLUSTERING_FILTERS = "local_face_clustering_filters"
    const val RAW_RETENTION_LOCKED_FOLDER_GUARD = "raw_retention_locked_folder_guard"
    const val SMART_BACKUP_GRACE_WINDOW = "smart_backup_grace_window"
    const val QUICK_SHARE_PROFILES = "quick_share_profiles"
    const val FILENAME_EXIF_DATE_GPS_RESTORER = "filename_exif_date_gps_restorer"
    const val IMMICH_WEBDAV_NAS_BRIDGE = "immich_webdav_nas_bridge"
    const val SMART_SCREENSHOT_AUTO_EXPIRY = "smart_screenshot_auto_expiry"
}
