// patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical CapCut X0R constants & 80 Feature IDs (81 patches)

package app.zaxor.patches.capcut.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object CapCutConstants {
    const val PACKAGE_NAME = "com.lemon.lvoverseas"
    const val EXTENSION_FILE = "extensions/capcut.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/capcut/"

    /**
     * Verified official CapCut signing certificate SHA-256 (CN=lemon, O=bytedance).
     * Cryptographically verified against official com.lemon.lvoverseas 20.5.0 (vc 20501600) & 20.3.0.
     */
    const val CAPCUT_SIGNATURE_SHA256 =
        "6f33fd446f6e83a767d4fff9c19cecf76059814ea6a7ea71df1d0def2d75db31"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/capcut/CapCutRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/capcut/CapCutSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/capcut/CapCutHooks;"
    const val SIGNATURE_CLASS = "Lapp/zaxor/extension/capcut/CapCutSignature;"
    const val PRIVACY_BRIDGE_CLASS = "Lapp/zaxor/extension/capcut/CapCutPrivacyBridge;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/capcut/CapCutWindowController;"
    const val WAVE_V_ENGINE_CLASS = "Lapp/zaxor/extension/capcut/CapCutWaveVEngine;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.capcut.CapCutSettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_EDITOR = "Timeline & Editing"
    const val CATEGORY_DRAFTS = "Drafts & Storage"
    const val CATEGORY_AUDIO = "Audio & Playback"
    const val CATEGORY_PRIVACY = "Privacy & Network"
    const val CATEGORY_SYSTEM = "System & Coexistence"

    val COMPATIBILITY_CAPCUT = Compatibility(
        name = "CapCut",
        packageName = PACKAGE_NAME,
        description = "Customize CapCut with CapCut X0R (79 policy-clean non-root patches): Aurora X0R v4.0 Control Hub (96 languages + 9 RTL), clone deeplink scoping, 120Hz timeline, precision scrub multiplier, compact multi-track density, preview speed presets (0.25x-4x), preview A-B loop region, Okabe-Ito color-blind waveform palette, WCAG AAA high-contrast timeline, hardware keyboard/stylus shortcuts, AMOLED black canvas, B&W luminance contrast check, custom UI font scale, color-grading-safe OLED dimmer, cinema matte & Golden Ratio guides, framing/9:16 safe-zone grid, workspace quick presets, offline editing badge, accidental-exit back guard, offline Script/Shot-List Vault, local project folder/tag organizer, media bin duplicate-clip detector, thumbnail cache budget limiter, low-memory render OOM shield, on-device export bitrate calculator, pre-export auto checkpoint, symlink-safe Draft Inspector, Draft Health Verifier, Auto-Snapshot ZIPs, Render Session Ledger, Storage Breakdown, Export History Log, Pre-Export Checklist, Pinned Projects Ledger & ZIP Backup, Projects-protected Cache Cleaner & Auto-Trim, .nomedia guard, pre-export Storage, Thermal & Battery monitors, headphone auto-pause, preview audio peak headroom meter, ear-health & loudness monitor, sensitive clipboard guard, per-app proxy router, Telemetry blocker, functional host allowlist, VPN compatibility, Biometric/PIN App Lock, CrashGuard, and Side-by-Side Clone. Preserves all platform integrity checks, security warnings, server-side access controls, paid tiers, watermarks, and Play Billing.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00E5FF,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(CAPCUT_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = "20.5.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 20501600),
                minSdk = 26,
            ),
            AppTarget(
                version = "20.3.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 20300002),
                minSdk = 26,
            ),
            AppTarget(
                version = "20.0.0",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 20001600),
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

internal object CapCutFeatureId {
    // Timeline & Editing Ergonomics (14)
    const val KEEP_SCREEN_ON_EDITOR = "keep_screen_on_editor"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val EDITOR_BACK_GUARD = "editor_back_guard"
    const val EXPORT_WAKELOCK_CHIME = "export_wakelock_chime"
    const val EDITOR_ORIENTATION_LOCK = "editor_orientation_lock"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val AMOLED_EDITOR_CANVAS = "amoled_editor_canvas"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val OUTDOOR_BRIGHTNESS_BOOST = "outdoor_brightness_boost"
    const val FRAMING_SAFE_ZONE_GRID = "framing_safe_zone_grid"
    const val DEFAULT_STARTUP_EDIT_TAB = "default_startup_edit_tab"
    const val CLEAN_HOME_BADGES = "clean_home_badges"
    const val ASPECT_RATIO_CINEMA_MATTE = "aspect_ratio_cinema_matte"
    const val WHITE_BALANCE_REF_PILL = "white_balance_ref_pill"
    const val CINEMA_MATTE_GUIDES = "cinema_matte_guides"
    const val GOLDEN_RATIO_OVERLAY = "golden_ratio_overlay"
    const val WORKSPACE_QUICK_PRESETS = "workspace_quick_presets"
    const val OFFLINE_EDITING_BANNER = "offline_editing_banner"
    const val MONOCHROME_LUMA_CHECK = "monochrome_luma_check"
    const val CUSTOM_UI_FONT_SCALE = "custom_ui_font_scale"
    const val TIMELINE_PRECISION_SCRUB = "timeline_precision_scrub"
    const val COMPACT_MULTITRACK_DENSITY = "compact_multitrack_density"
    const val PREVIEW_SPEED_PRESETS = "preview_speed_presets"
    const val PREVIEW_AB_LOOP_REGION = "preview_ab_loop_region"
    const val COLORBLIND_WAVEFORM_PALETTE = "colorblind_waveform_palette"
    const val HIGH_CONTRAST_TIMELINE_A11Y = "high_contrast_timeline_a11y"
    const val KEYBOARD_STYLUS_SHORTCUTS = "keyboard_stylus_shortcuts"

    // Drafts, Projects & Storage (20)
    const val PROJECT_NOTES_VAULT = "project_notes_vault"
    const val DRAFT_METADATA_INSPECTOR = "draft_metadata_inspector"
    const val SAFE_DRAFT_BACKUP_EXPORT = "safe_draft_backup_export"
    const val GRANULAR_STORAGE_CLEANER = "granular_storage_cleaner"
    const val NOMEDIA_CACHE_GUARD = "nomedia_cache_guard"
    const val PRE_EXPORT_STORAGE_GUARD = "pre_export_storage_guard"
    const val EXPORT_THERMAL_MONITOR = "export_thermal_monitor"
    const val EDIT_SESSION_TIMER = "edit_session_timer"
    const val REMOVE_EXTRA_LANGUAGE_ASSETS = "remove_extra_language_assets"
    const val REMOVE_UNUSED_AD_NATIVE_LIB = "remove_unused_ad_native_lib"
    const val EXPORT_BATTERY_GUARD = "export_battery_guard"
    const val AUTO_TRIM_CACHE_ON_BG = "auto_trim_cache_on_bg"
    const val PINNED_PROJECTS_LEDGER = "pinned_projects_ledger"
    const val DRAFT_HEALTH_VERIFIER = "draft_health_verifier"
    const val AUTO_SNAPSHOT_DRAFTS = "auto_snapshot_drafts"
    const val PROJECT_STORAGE_BREAKDOWN = "project_storage_breakdown"
    const val PRE_EXPORT_CHECKLIST = "pre_export_checklist"
    const val EXPORT_HISTORY_LOG = "export_history_log"
    const val LOW_BATTERY_EXPORT_WARNING = "low_battery_export_warning"
    const val RENDER_SESSION_LEDGER = "render_session_ledger"
    const val PROJECT_FOLDER_TAGS = "project_folder_tags"
    const val DUPLICATE_CLIP_DETECTOR = "duplicate_clip_detector"
    const val THUMBNAIL_CACHE_BUDGET = "thumbnail_cache_budget"
    const val LOW_MEM_RENDER_OOM_SHIELD = "low_mem_render_oom_shield"
    const val EXPORT_BITRATE_CALCULATOR = "export_bitrate_calculator"
    const val PRE_EXPORT_AUTO_CHECKPOINT = "pre_export_auto_checkpoint"

    // Audio, Playback & Monitoring (5)
    const val HEADPHONE_DISCONNECT_AUTOPAUSE = "headphone_disconnect_autopause"
    const val EAR_HEALTH_VOLUME_GUARD = "ear_health_volume_guard"
    const val PREVIEW_LOUDNESS_MONITOR = "preview_loudness_monitor"
    const val BLUETOOTH_A2DP_LATENCY_BADGE = "bluetooth_a2dp_latency_badge"
    const val BACKGROUND_PREVIEW_AUTOPAUSE = "background_preview_autopause"
    const val AUDIO_PEAK_HEADROOM_METER = "audio_peak_headroom_meter"

    // Privacy, Network & Anti-Clutter (11)
    const val BLOCK_TELEMETRY_TRACKERS = "block_telemetry_trackers"
    const val ALLOW_FUNCTIONAL_HOSTS = "allow_functional_hosts"
    const val USE_ALTERNATE_API_ENDPOINTS = "use_alternate_api_endpoints"
    const val VPN_PROXY_COMPATIBILITY = "vpn_proxy_compatibility"
    const val SUPPRESS_LOGIN_NAGS = "suppress_login_nags"
    const val HIDE_STARTUP_SPLASH_ADS = "hide_startup_splash_ads"
    const val SANITIZE_SHARED_LINKS = "sanitize_shared_links"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val STRICT_PRIVACY_CLIPBOARD = "strict_privacy_clipboard"
    const val PER_APP_PROXY_ROUTER = "per_app_proxy_router"

    // System, Diagnostics & Coexistence (8)
    const val SCOPE_CLONE_DEEPLINKS = "scope_clone_deeplinks"
    const val SUPPRESS_FORCED_UPDATE_POPUPS = "suppress_forced_update_popups"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val DRAFT_CRASH_RECOVERY_NOTICE = "draft_crash_recovery_notice"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val CUSTOM_LAUNCHER_APP_NAME = "custom_launcher_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    val ALL: List<String> = listOf(
        KEEP_SCREEN_ON_EDITOR,
        HIGH_REFRESH_RATE,
        EDITOR_BACK_GUARD,
        EXPORT_WAKELOCK_CHIME,
        EDITOR_ORIENTATION_LOCK,
        DISABLE_HAPTICS,
        AMOLED_EDITOR_CANVAS,
        OLED_NIGHT_DIMMER,
        OUTDOOR_BRIGHTNESS_BOOST,
        FRAMING_SAFE_ZONE_GRID,
        DEFAULT_STARTUP_EDIT_TAB,
        CLEAN_HOME_BADGES,
        ASPECT_RATIO_CINEMA_MATTE,
        WHITE_BALANCE_REF_PILL,
        CINEMA_MATTE_GUIDES,
        GOLDEN_RATIO_OVERLAY,
        WORKSPACE_QUICK_PRESETS,
        OFFLINE_EDITING_BANNER,
        PROJECT_NOTES_VAULT,
        DRAFT_METADATA_INSPECTOR,
        SAFE_DRAFT_BACKUP_EXPORT,
        GRANULAR_STORAGE_CLEANER,
        NOMEDIA_CACHE_GUARD,
        PRE_EXPORT_STORAGE_GUARD,
        EXPORT_THERMAL_MONITOR,
        EDIT_SESSION_TIMER,
        REMOVE_EXTRA_LANGUAGE_ASSETS,
        REMOVE_UNUSED_AD_NATIVE_LIB,
        EXPORT_BATTERY_GUARD,
        AUTO_TRIM_CACHE_ON_BG,
        PINNED_PROJECTS_LEDGER,
        DRAFT_HEALTH_VERIFIER,
        AUTO_SNAPSHOT_DRAFTS,
        PROJECT_STORAGE_BREAKDOWN,
        PRE_EXPORT_CHECKLIST,
        EXPORT_HISTORY_LOG,
        LOW_BATTERY_EXPORT_WARNING,
        HEADPHONE_DISCONNECT_AUTOPAUSE,
        EAR_HEALTH_VOLUME_GUARD,
        PREVIEW_LOUDNESS_MONITOR,
        BLUETOOTH_A2DP_LATENCY_BADGE,
        BACKGROUND_PREVIEW_AUTOPAUSE,
        BLOCK_TELEMETRY_TRACKERS,
        ALLOW_FUNCTIONAL_HOSTS,
        USE_ALTERNATE_API_ENDPOINTS,
        VPN_PROXY_COMPATIBILITY,
        SUPPRESS_LOGIN_NAGS,
        HIDE_STARTUP_SPLASH_ADS,
        SANITIZE_SHARED_LINKS,
        BIOMETRIC_APP_LOCK,
        PRIVACY_RECENTS_SHIELD,
        STRICT_PRIVACY_CLIPBOARD,
        SCOPE_CLONE_DEEPLINKS,
        SUPPRESS_FORCED_UPDATE_POPUPS,
        FLOATING_SETTINGS_PILL,
        CRASH_HANDLER_LOGS,
        DRAFT_CRASH_RECOVERY_NOTICE,
        DISABLE_PLAY_AUTO_UPDATES,
        CUSTOM_LAUNCHER_APP_NAME,
        CHANGE_PACKAGE_NAME,
        MONOCHROME_LUMA_CHECK,
        CUSTOM_UI_FONT_SCALE,
        RENDER_SESSION_LEDGER,
        PER_APP_PROXY_ROUTER,
        TIMELINE_PRECISION_SCRUB,
        COMPACT_MULTITRACK_DENSITY,
        PREVIEW_SPEED_PRESETS,
        PREVIEW_AB_LOOP_REGION,
        COLORBLIND_WAVEFORM_PALETTE,
        HIGH_CONTRAST_TIMELINE_A11Y,
        KEYBOARD_STYLUS_SHORTCUTS,
        PROJECT_FOLDER_TAGS,
        DUPLICATE_CLIP_DETECTOR,
        THUMBNAIL_CACHE_BUDGET,
        LOW_MEM_RENDER_OOM_SHIELD,
        EXPORT_BITRATE_CALCULATOR,
        AUDIO_PEAK_HEADROOM_METER,
        PRE_EXPORT_AUTO_CHECKPOINT,
    )
}
