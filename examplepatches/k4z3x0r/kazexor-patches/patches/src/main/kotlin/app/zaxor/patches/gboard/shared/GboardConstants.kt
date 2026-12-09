// patches/src/main/kotlin/app/zaxor/patches/gboard/shared/GboardConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Gboard X0R constants & 47 Feature IDs

package app.zaxor.patches.gboard.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object GboardConstants {
    const val PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val EXTENSION_FILE = "extensions/gboard.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/gboard/"

    /**
     * Verified official Google LLC signing certificates for stock Gboard 18.8.3.1022711984-release-arm64-v8a
     * (vc 176125038, minSdk 26): primary rotated v3 signer + legacy API 24-32 lineage signer.
     */
    const val GBOARD_SIGNATURE_SHA256 =
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"
    const val GBOARD_SIGNATURE_LEGACY_SHA256 =
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/gboard/GboardRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/gboard/GboardSettings;"
    const val FLAG_ENGINE_CLASS = "Lapp/zaxor/extension/gboard/GboardFlagEngine;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/gboard/GboardHooks;"
    const val WAVE_V_HELPERS_CLASS = "Lapp/zaxor/extension/gboard/GboardWaveVHelpers;"
    const val WINDOW_CONTROLLER_CLASS = "Lapp/zaxor/extension/gboard/GboardWindowController;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.gboard.GboardSettingsActivity"
    const val LAUNCHER_ACTIVITY_NAME = "com.google.android.libraries.inputmethod.launcher.LauncherActivity"
    const val SETTINGS_HOST_ACTIVITY_NAME = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_TYPING = "Typing & Smart Input"
    const val CATEGORY_TOOLBAR = "Toolbar & Layout"
    const val CATEGORY_CLIPBOARD = "Clipboard Power"
    const val CATEGORY_HAPTICS = "Haptics & Themes"
    const val CATEGORY_PRIVACY = "Privacy & Offline"
    const val CATEGORY_SYSTEM = "System & Cloning"

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = PACKAGE_NAME,
        description = "Supercharge Gboard with Gboard X0R: Zero-R8 Dynamic Phenotype Flag Engine (Grammar Checker, 2D Cursor Trackpad, Proactive Close X, Device Intelligence, Bluetooth Mic, Redesigned Toolbar, Pill Keys, Expressive UI, Opt-In AI Writing Tools / OCR / Rambler / Super Insert), Super Clipboard (168h TTL, 200 items, 1–3 columns, 100k chars, Incognito Paste), Zero Bottom Inset, Inline Translate Unlimited, Pure AMOLED Black Theme, Modern & Independent Haptics, Force Incognito, Telemetry/Phenotype/Brella/Cloud-Backup Hardening, Offline Snippet Vault, and Side-by-Side Clone (100% non-root).",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(GBOARD_SIGNATURE_SHA256, GBOARD_SIGNATURE_LEGACY_SHA256),
        targets = listOf(
            AppTarget(
                version = "18.8.3.1022711984-release-arm64-v8a",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 176125038),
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

internal object GboardFeatureId {
    // Typing, Grammar & Smart Input (10)
    const val GRAMMAR_CHECKER = "grammar_checker"
    const val CURSOR_TRACKPAD = "cursor_trackpad"
    const val CLOSE_PROACTIVE_SUGGESTIONS = "close_proactive_suggestions"
    const val QUICK_SUPER_INSERT = "quick_super_insert"
    const val DEVICE_INTELLIGENCE = "device_intelligence"
    const val REMOVE_TRANSLATE_LIMIT = "remove_translate_limit"
    const val AI_WRITING_TOOLS = "ai_writing_tools"
    const val OCR_SCAN_TEXT = "ocr_scan_text"
    const val RAMBLER_AGENTIC_DICTATION = "rambler_agentic_dictation"
    const val ADVANCED_VOICE_BLUETOOTH = "advanced_voice_bluetooth"

    // Toolbar, Keys & Layout (6)
    const val ACCESS_POINTS_REDESIGN = "access_points_redesign"
    const val CUSTOM_TOOLBAR_ITEM_COUNT = "custom_toolbar_item_count"
    const val KEY_BORDER_SHAPES = "key_border_shapes"
    const val ZERO_BOTTOM_INSET = "zero_bottom_inset"
    const val EXPRESSIVE_UI_LAYOUT = "expressive_ui_layout"
    const val VOICE_TYPING_INCOGNITO = "voice_typing_incognito"

    // Clipboard Power Suite (5)
    const val CLIPBOARD_EXTENDED_RETENTION = "clipboard_extended_retention"
    const val CLIPBOARD_RAISE_LIMIT = "clipboard_raise_limit"
    const val CLIPBOARD_GRID_COLUMNS = "clipboard_grid_columns"
    const val CLIPBOARD_CHAR_LIMIT = "clipboard_char_limit"
    const val CLIPBOARD_QUICK_PASTE_INCOGNITO = "clipboard_quick_paste_incognito"

    // Haptics & Themes (5)
    const val AMOLED_BLACK_THEME = "amoled_black_theme"
    const val MODERN_KEYPRESS_HAPTICS = "modern_keypress_haptics"
    const val INDEPENDENT_VIBRATION = "independent_vibration"
    const val SCREEN_COMFORT_DIMMER = "screen_comfort_dimmer"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"

    // Privacy, Telemetry & Offline (6)
    const val FORCE_INCOGNITO = "force_incognito"
    const val BLOCK_TELEMETRY = "block_telemetry"
    const val DISABLE_PHENOTYPE_SYNC = "disable_phenotype_sync"
    const val DISABLE_CLOUD_BACKUP = "disable_cloud_backup"
    const val HARDEN_COMPONENTS_BRELLA = "harden_components_brella"
    const val STRIP_PERMISSIONS_OFFLINE = "strip_permissions_offline"

    // System, Hub & Personalization (5)
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val CRASH_HANDLER_LOGS = "crash_handler_logs"
    const val LOCAL_SNIPPET_VAULT = "local_snippet_vault"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val CHANGE_PACKAGE_NAME = "change_package_name"

    // Wave V UX, Accessibility, Clipboard Hygiene & Storage Guards (10)
    const val DISABLE_AI_PROOFREAD_NAGS = "disable_ai_proofread_nags"
    const val COMPACT_SUGGESTION_STRIP = "compact_suggestion_strip"
    const val HIGH_CONTRAST_LONGPRESS_HINTS = "high_contrast_longpress_hints"
    const val SENSITIVE_CLIPBOARD_AUTO_EXPIRE = "sensitive_clipboard_auto_expire"
    const val HIDE_STICKER_EMOJI_PROMOS = "hide_sticker_emoji_promos"
    const val CUSTOM_HAPTIC_DURATION_CAP = "custom_haptic_duration_cap"
    const val BLOCK_VOICE_FEEDBACK_TELEMETRY = "block_voice_feedback_telemetry"
    const val LANDSCAPE_SPLIT_PREF_GUARD = "landscape_split_pref_guard"
    const val LOCAL_SHORTCUT_BACKUP_JSON = "local_shortcut_backup_json"
    const val GIF_STICKER_CACHE_CAP = "gif_sticker_cache_cap"
}
