/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketConstants.kt
// Kotlin / Morphe Patcher 2.7 / Independent Native 2.6.0 Locket constants & 50 feature IDs

package app.zaxor.patches.locket.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object LocketConstants {
    const val PACKAGE_LOCKET = "com.locket.Locket"
    const val EXTENSION_FILE = "extensions/locket.mpe"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/locket/LocketHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.locket.LocketSettingsActivity"
    const val QUICK_TILE_SERVICE_CLASS = "app.zaxor.extension.locket.LocketQuickTileService"
    const val APP_CLASS_TYPE = "Lcom/locket/app/LocketApplication;"
    const val ORIGINAL_RELEASE_SHA1 = "187A27D3D7364A044307F56E66230F973DCCD5B7"

    const val CATEGORY_CORE_HUB = "01 · Core & Aurora Hub"
    const val CATEGORY_CAMERA = "02 · Camera & Capture Studio"
    const val CATEGORY_CREATIVE = "03 · Creative FX & Film Lab"
    const val CATEGORY_FEED_GOLD = "04 · Feed, Captions & Gold"
    const val CATEGORY_PRIVACY = "05 · Privacy & Security"
    const val CATEGORY_APPEARANCE = "06 · Appearance & Speed"
    const val CATEGORY_WIDGET = "07 · Widget & Packaging"

    val COMPATIBILITY_LOCKET = Compatibility(
        name = "Locket Widget",
        packageName = PACKAGE_LOCKET,
        appIconColor = 0xFFB800,
        targets = listOf(
            AppTarget(version = "2.6.0", minSdk = 26),
        ),
    )
}

internal object LocketFeatureId {
    // 01 · Core & Hub (5)
    const val AURORA_HUB = "lk_kx_hub"
    const val UPDATE_BYPASS = "lk_kx_update_bypass"
    const val EMAIL_LOGIN = "lk_kx_email_login"
    const val FLAG_LAB = "lk_kx_flag_lab"
    const val MULTI_WINDOW = "lk_kx_multi_window"

    // 02 · Camera & Capture (12)
    const val FAST_SHUTTER = "lk_kx_fast_shutter"
    const val SILENT_SHUTTER = "lk_kx_silent_shutter"
    const val REAR_UNMIRROR = "lk_kx_rear_unmirror"
    const val ZOOM_BAR = "lk_kx_zoom_bar"
    const val EXPOSURE_FOCUS = "lk_kx_exposure_focus"
    const val GRID_HORIZON = "lk_kx_grid_horizon"
    const val TORCH_MIC = "lk_kx_torch_mic"
    const val SELFIE_FLASH = "lk_kx_selfie_flash"
    const val VOLUME_TIMER = "lk_kx_volume_timer"
    const val LANDSCAPE_POCKET = "lk_kx_landscape_pocket"
    const val HQ_MEDIA = "lk_kx_hq_media"
    const val GALLERY_IMPORT = "lk_kx_gallery_import"

    // 03 · Creative FX & Film Lab (7)
    const val FILM_FILTERS = "lk_kx_film_filters"
    const val LUT_GRADING = "lk_kx_lut_grading"
    const val DUAL_PHOTOBOOTH = "lk_kx_dual_photobooth"
    const val DATE_STAMP = "lk_kx_date_stamp"
    const val DOODLE_STICKER = "lk_kx_doodle_sticker"
    const val VIDEO_FX = "lk_kx_video_fx"
    const val DRAFTS_VAULT = "lk_kx_drafts_vault"

    // 04 · Feed, Captions & Gold (9)
    const val GOLD_SUITE = "lk_kx_gold_suite"
    const val AD_SHIELD = "lk_kx_ad_shield"
    const val CAPTIONS_OVERLAYS = "lk_kx_captions_overlays"
    const val CAPTION_PACKS = "lk_kx_caption_packs"
    const val TIMESTAMPS_COPY = "lk_kx_timestamps_copy"
    const val QUICK_REACTIONS = "lk_kx_quick_reactions"
    const val CLEAN_SAVE = "lk_kx_clean_save"
    const val RECALL_VAULT = "lk_kx_recall_vault"
    const val CATCHUP_REWIND = "lk_kx_catchup_rewind"

    // 05 · Privacy & Security (8)
    const val TELEMETRY_SHIELD = "lk_kx_telemetry_shield"
    const val TLS_INTEGRITY = "lk_kx_tls_integrity"
    const val GHOST_MODE = "lk_kx_ghost_mode"
    const val APP_LOCK = "lk_kx_app_lock"
    const val RECENTS_PUSH = "lk_kx_recents_push"
    const val EXIF_SCRUBBER = "lk_kx_exif_scrubber"
    const val SCREENSHOT_PII = "lk_kx_screenshot_pii"
    const val FRIEND_DND = "lk_kx_friend_dnd"

    // 06 · Appearance & Speed (5)
    const val AMOLED_THEME = "lk_kx_amoled_theme"
    const val CUSTOM_FONT = "lk_kx_custom_font"
    const val REFRESH_AWAKE = "lk_kx_refresh_awake"
    const val AUTOPLAY_STORAGE = "lk_kx_autoplay_storage"
    const val CUSTOM_LABEL = "lk_kx_custom_label"

    // 07 · Widget & Packaging (4)
    const val WIDGET_BATTERY = "lk_kx_widget_battery"
    const val WIDGET_PRIVACY = "lk_kx_widget_privacy"
    const val QUICK_TILE = "lk_kx_quick_tile"
    const val PLAY_SHIELD = "lk_kx_play_shield"
}
