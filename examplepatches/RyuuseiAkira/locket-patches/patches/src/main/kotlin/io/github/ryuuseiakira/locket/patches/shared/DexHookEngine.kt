// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexHookEngine.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Register-safe DEX hook helpers & feature ID constants

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val LOCKET_PATCHES_SETTINGS_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesSettings;"
internal const val LOCKET_PATCHES_ENTRY_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesEntry;"
internal const val LOCKET_PATCHES_RUNTIME_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesRuntime;"
internal const val LOCKET_FONTS_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketFonts;"
internal const val LOCKET_VIDEO_HELPER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketVideoHelper;"
internal const val LOCKET_GRID_DRAWABLE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketGridDrawable;"
internal const val LOCKET_REMOTE_CONFIG_STORE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketRemoteConfigStore;"
internal const val LOCKET_CAPTION_PRESETS_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketCaptionPresets;"
internal const val LOCKET_WIDGET_CONTROLLER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketWidgetController;"
internal const val LOCKET_BRIDGE_DISPATCHER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketBridgeDispatcher;"
internal const val LOCKET_NUDGE_SILENCER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketNudgeSilencer;"
internal const val LOCKET_FRIEND_MUTE_STORE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketFriendMuteStore;"
internal const val LOCKET_MICROPHONE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketMicrophone;"
internal const val LOCKET_OVERLAY_FALLBACK_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketOverlayFallback;"
internal const val LOCKET_AUTO_SAVE_SENT_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketAutoSaveSent;"
internal const val LOCKET_NOTIFICATION_PRIVACY_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketNotificationPrivacy;"
internal const val LOCKET_CLEAN_WIDGET_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketCleanWidget;"
internal const val LOCKET_DISPLAY_REFRESH_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketDisplayRefresh;"
internal const val LOCKET_BACKDROP_THEME_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketBackdropTheme;"
internal const val LOCKET_CAMERA_PRO_CONTROLLER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketCameraProController;"
internal const val LOCKET_PHOTO_PROCESSOR_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPhotoProcessor;"
internal const val LOCKET_USERNAME_LOOKUP_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketUsernameLookup;"
internal const val LOCKET_EXIF_SCRUBBER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketExifScrubber;"
internal const val LOCKET_VERSION_SPOOF_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketVersionSpoof;"
internal const val LOCKET_PERFORMANCE_BOOST_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPerformanceBoost;"
internal const val LOCKET_DRAFT_STORE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketDraftStore;"
internal const val LOCKET_SHORTCUTS_MANAGER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketShortcutsManager;"
internal const val LOCKET_QUICK_SNAP_TILE_SERVICE_NAME =
    "io.github.ryuuseiakira.locket.extension.LocketQuickSnapTileService"
internal const val LOCKET_WIDGET_BLUR_TILE_SERVICE_NAME =
    "io.github.ryuuseiakira.locket.extension.LocketWidgetBlurTileService"
internal const val LOCKET_MEDIA_LISTENER_SERVICE_NAME =
    "io.github.ryuuseiakira.locket.extension.LocketMediaListenerService"
internal const val LOCKET_RESULT_ACTIVITY_NAME =
    "io.github.ryuuseiakira.locket.extension.LocketResultActivity"
internal const val VOLUME_BUTTON_MODULE_CLASS =
    "Lcom/locket/Locket/Volume/VolumeButtonModule;"
internal const val PREVIEW_VIEW_MANAGER_CLASS =
    "Lcom/margelo/nitro/camera/views/HybridPreviewViewManager;"
internal const val MAIN_ACTIVITY_CLASS =
    "Lcom/locket/Locket/MainActivity;"

private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val MAP_TYPE = "Ljava/util/Map;"

/** Feature IDs matching `LocketPatchFeature.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchFeatureId {
    const val UNLOCK_GOLD = "unlock_gold"
    const val GOLD_RING = "gold_ring"
    const val GOLD_BADGE = "gold_badge"
    const val BACKGROUND_BLUR = "background_blur"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val DEFAULT_START_TAB = "default_start_tab"
    const val FAST_CAMERA = "fast_camera"
    const val REMOVE_WATERMARKS = "remove_watermarks"
    const val VIDEO_UPLOAD = "video_upload"
    const val DEFAULT_BACK_CAMERA = "default_back_camera"
    const val HIGH_QUALITY_MEDIA = "high_quality_media"
    const val UNLOCK_OVERLAYS = "unlock_overlays"
    const val SAVE_MOMENTS = "save_moments"
    const val UNLIMITED_CAPTIONS = "unlimited_captions"
    const val UNMIRROR_SELFIE = "unmirror_selfie"
    const val UNLOCK_QR_CODE = "unlock_qr_code"
    const val VIDEO_PASSTHROUGH = "video_passthrough"
    const val SMOOTH_CAMERA_RENDER = "smooth_camera_render"
    const val PREVENT_DOUBLE_SHUTTER = "prevent_double_shutter"
    const val CAMERA_GRID_OVERLAY = "camera_grid_overlay"
    const val ZOOM_TAP_STOPS = "zoom_tap_stops"
    const val VOLUME_ZOOM_AND_TIMER = "volume_zoom_and_timer"
    const val FORCE_SILENT_SHUTTER = "force_silent_shutter"
    const val SELFIE_SCREEN_FLASH = "selfie_screen_flash"
    const val ALWAYS_ON_TORCH = "always_on_torch"
    const val GHOST_MODE = "ghost_mode"
    const val UNSEND_DELETE = "unsend_delete"
    const val ANTI_UNSEND = "anti_unsend"
    const val COPY_TEXT = "copy_text"
    const val FULL_RES_AVATAR_SAVE = "full_res_avatar_save"
    const val UNLOCK_CATCH_UP = "unlock_catch_up"
    const val CUSTOM_QUICK_REACTIONS = "custom_quick_reactions"
    const val ACCOUNT_EXPORT_LINK = "account_export_link"
    const val SCREENSHOT_PRIVACY = "screenshot_privacy"
    const val REMOVE_ADS = "remove_ads"
    const val HIDE_UPSELLS = "hide_upsells"
    const val BYPASS_UPDATES = "bypass_updates"
    const val DISABLE_TRACKING = "disable_tracking"
    const val FIX_HISTORY_REACTIONS = "fix_history_reactions"
    const val EXACT_TIMESTAMPS = "exact_timestamps"
    const val APP_CHAT_LOCK = "app_chat_lock"
    const val REMOTE_CONFIG_EXPLORER = "remote_config_explorer"
    const val WIDGET_CONTROL = "widget_control"
    const val STREAK_NUDGE_SILENCER = "streak_nudge_silencer"
    const val LOCAL_FRIEND_MUTE = "local_friend_mute"
    const val FRIEND_NOTIF_MUTE = "friend_notif_mute"
    const val BULK_SAVE_MOMENTS = "bulk_save_moments"
    const val CHAT_EXPORT = "chat_export"
    const val VIDEO_PLAYBACK_CONTROL = "video_playback_control"
    const val MICROPHONE_AUDIO = "microphone_audio"
    const val FIX_WEATHER_LOCATION_OVERLAYS = "fix_weather_location_overlays"
    const val BYPASS_RECAPTCHA_GATES = "bypass_recaptcha_gates"
    const val AUTO_SAVE_SENT_MOMENTS = "auto_save_sent_moments"
    const val NOTIFICATION_PRIVACY_SHIELD = "notification_privacy_shield"
    const val RECENTS_PRIVACY_SHIELD = "recents_privacy_shield"
    const val CLEAN_MINIMAL_WIDGET = "clean_minimal_widget"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val MONTHLY_REWIND_247 = "monthly_rewind_247"
    const val USERNAME_IN_FRIEND_LISTS = "username_in_friend_lists"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val AMOLED_BACKDROP_THEME = "amoled_backdrop_theme"
    const val CAMERA_EXPOSURE_FOCUS = "camera_exposure_focus"
    const val WEATHER_LOCATION_SPOOFER = "weather_location_spoofer"
    const val CAP_CAMERA_PHOTO_RESOLUTION = "cap_camera_photo_resolution"
    const val FASTER_PHOTO_FALLBACK = "faster_photo_fallback"
    const val FORCE_JPEG_UPLOADS = "force_jpeg_uploads"
    const val CAMERA_ORIENTATION_ROTATION = "camera_orientation_rotation"
    const val CAMERA_ROLL_HOME_PREVIEW = "camera_roll_home_preview"
    const val HIDE_ROLLCALL_BANNERS = "hide_rollcall_banners"
    const val HIDE_HISTORY_FRIEND_CARD = "hide_history_friend_card"
    const val NO_CROP_GALLERY_FIT = "no_crop_gallery_fit"
    const val KEEP_HOLIDAY_CAPTIONS = "keep_holiday_captions"
    const val MUSIC_CAPTION = "music_caption"
    const val GOLD_COLOR = "gold_color"
    const val CUSTOM_FONT = "custom_font"
    const val USERNAME_LOOKUP_BYPASS = "username_lookup_bypass"
    const val SHOW_EMAIL_LOGIN = "show_email_login"
    const val ALWAYS_SHOW_ZOOM_BUTTON = "always_show_zoom_button"
    const val PRIVACY_EXIF_SCRUBBER = "privacy_exif_scrubber"
    const val DISABLE_PLAY_STORE_UPDATES = "disable_play_store_updates"
    const val MUSIC_CAPTION_SPOOFER = "music_caption_spoofer"
    const val POLL_STREAK_ZODIAC_CAPTIONS = "poll_streak_zodiac_captions"
    const val HISTORY_SPEED_BOOST = "history_speed_boost"
    const val VIDEO_SPEED_AND_MUTE = "video_speed_and_mute"
    const val QUICK_TILE_SHORTCUTS = "quick_tile_shortcuts"
    const val MOMENT_DRAFTS = "moment_drafts"
    const val COVER_SCREEN_LAYOUT = "cover_screen_layout"
    const val UNLOCK_GROUPS_ROLLCALL = "unlock_groups_rollcall"
}

/** Option IDs matching `LocketPatchOption.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchOptionId {
    const val HQ_IMAGE_SIZE_PX = "hq_image_size_px"
    const val HQ_IMAGE_QUALITY_PCT = "hq_image_quality_pct"
    const val HQ_VIDEO_RESOLUTION_PX = "hq_video_resolution_px"
    const val HQ_MAX_RECORDING_SEC = "hq_max_recording_sec"
    const val VIDEO_MAX_SIZE_MIB = "video_max_size_mib"
    const val CAPTIONS_MAX_LINES = "captions_max_lines"
    const val CAPTIONS_MAX_MULTILINE_CHARS = "captions_max_multiline_chars"
    const val CAPTIONS_MAX_SINGLE_LINE_CHARS = "captions_max_single_line_chars"
    const val CAPTIONS_UNCAP_HISTORY = "captions_uncap_history"
    const val QUICK_REACTIONS_EMOJIS = "quick_reactions_emojis"
    const val QUICK_REACTIONS_PIN_ORDER = "quick_reactions_pin_order"
    const val CATCH_UP_ALWAYS_OPEN = "catch_up_always_open"
    const val UNSEND_SKIP_CONFIRMATION = "unsend_skip_confirmation"
    const val GRID_STYLE = "grid_style"
    const val GRID_OPACITY_PCT = "grid_opacity_pct"
    const val GRID_QUICK_TOGGLE = "grid_quick_toggle"
    const val ZOOM_TAP_STOPS_LIST = "zoom_tap_stops_list"
    const val TIMESTAMPS_24_HOUR = "timestamps_24_hour"
    const val TIMESTAMPS_ALWAYS_IN_CHAT = "timestamps_always_in_chat"
    const val WIDGET_REFRESH_MINUTES = "widget_refresh_minutes"
    const val ANTI_UNSEND_MODE = "anti_unsend_mode"
    const val ANTI_UNSEND_RETENTION_HOURS = "anti_unsend_retention_hours"
    const val ANTI_UNSEND_SHOW_BADGE = "anti_unsend_show_badge"
    const val VOLUME_KEY_ACTION = "volume_key_action"
    const val CAMERA_SELF_TIMER_SEC = "camera_self_timer_sec"
    const val TIMER_QUICK_TOGGLE = "timer_quick_toggle"
    const val SILENCE_DAILY_STREAK_REMINDERS = "silence_daily_streak_reminders"
    const val SILENCE_ROLLCALL_PROMPTS = "silence_rollcall_prompts"
    const val HIDE_STREAK_COUNTERS_UI = "hide_streak_counters_ui"
    const val WIDGET_STEALTH_OPEN = "widget_stealth_open"
    const val APP_LOCK_SCOPE = "app_lock_scope"
    const val APP_LOCK_TIMEOUT_SEC = "app_lock_timeout_sec"
    const val DEFAULT_START_TAB_TARGET = "default_start_tab_target"
    const val SELFIE_FLASH_TONE = "selfie_flash_tone"
    const val SELFIE_FLASH_PEAK_BRIGHTNESS = "selfie_flash_peak_brightness"
    const val SELFIE_FLASH_SETTLE_MS = "selfie_flash_settle_ms"
    const val TORCH_HOLD_DELAY_MS = "torch_hold_delay_ms"
    const val TORCH_AUTO_OFF_AFTER_CAPTURE = "torch_auto_off_after_capture"
    const val FRIEND_MUTE_ALLOW_DMS = "friend_mute_allow_dms"
    const val CHAT_EXPORT_FORMAT = "chat_export_format"
    const val VIDEO_AUTOPLAY_MODE = "video_autoplay_mode"
    const val VIDEO_START_MUTED = "video_start_muted"
    const val AUTO_SAVE_SENT_SCOPE = "auto_save_sent_scope"
    const val NOTIF_PRIVACY_MODE = "notif_privacy_mode"
    const val NOTIF_PRIVACY_TEXT = "notif_privacy_text"
    const val WIDGET_HIDE_CAPTIONS = "widget_hide_captions"
    const val WIDGET_HIDE_SENDER_AVATAR = "widget_hide_sender_avatar"
    const val WIDGET_HIDE_BADGES = "widget_hide_badges"
    const val WIDGET_HIDE_FRAME = "widget_hide_frame"
    const val HIGH_REFRESH_RATE_MODE = "high_refresh_rate_mode"
    const val BACKDROP_THEME_PRESET = "backdrop_theme_preset"
    const val CAMERA_EXPOSURE_EV_TENTHS = "camera_exposure_ev_tenths"
    const val EXPOSURE_QUICK_TOGGLE = "exposure_quick_toggle"
    const val FOCUS_RING_HUD = "focus_ring_hud"
    const val VIP_AUTO_SAVE_ENABLED = "vip_auto_save_enabled"
    const val VIP_AUTO_SAVE_SUBFOLDER = "vip_auto_save_subfolder"
    const val SPOOF_WEATHER_ENABLED = "spoof_weather_enabled"
    const val SPOOF_WEATHER_TEMP_C = "spoof_weather_temp_c"
    const val SPOOF_WEATHER_CONDITION = "spoof_weather_condition"
    const val SPOOF_WEATHER_DAYLIGHT = "spoof_weather_daylight"
    const val SPOOF_LOCATION_ENABLED = "spoof_location_enabled"
    const val CAMERA_JPEG_QUALITY_PCT = "camera_jpeg_quality_pct"
    const val CUSTOM_CAPTION_PRESETS = "custom_caption_presets"
    const val NO_CROP_PHOTO_FIT = "no_crop_photo_fit"
    const val NO_CROP_FIT_STYLE = "no_crop_fit_style"
    const val VIDEO_NO_CROP_FIT = "video_no_crop_fit"
    const val GHOST_MOMENTS = "ghost_moments"
    const val GHOST_CHAT = "ghost_chat"
    const val GHOST_REACT_UNSEEN = "ghost_react_unseen"
    const val CUSTOM_FONT_FAMILY = "custom_font_family"
    const val FLASHLIST_FAST_GALLERY = "flashlist_fast_gallery"
    const val ANTI_UNSEND_CHAT_ENABLED = "anti_unsend_chat_enabled"
    const val ANTI_UNSEND_KEEP_LOCKETS = "anti_unsend_keep_lockets"
    const val ANTI_UNSEND_SHOW_LOCKET_BADGE = "anti_unsend_show_locket_badge"
    const val TORCH_FRONT_BRIGHTNESS_BOOST = "torch_front_brightness_boost"
    const val MIC_QUICK_TOGGLE = "mic_quick_toggle"
    const val EXIF_STRIP_CAMERA_MODEL = "exif_strip_camera_model"
    const val MUSIC_SPOOF_PROVIDER = "music_spoof_provider"
    const val INCLUDE_POLL_CAPTION = "include_poll_caption"
    const val INCLUDE_STREAK_CAPTION = "include_streak_caption"
    const val INCLUDE_STAR_SIGN_CAPTION = "include_star_sign_caption"
    const val ZODIAC_OVERRIDE_SIGN = "zodiac_override_sign"
    const val JOURNAL_CACHED_MONTHS = "journal_cached_months"
    const val VIDEO_EXPORT_SPEED = "video_export_speed"
    const val VIDEO_MUTE_EXPORT = "video_mute_export"
    const val CAMERA_LOW_LIGHT_BOOST = "camera_low_light_boost"
    const val CAMERA_SMOOTH_AUTO_FOCUS = "camera_smooth_auto_focus"
    const val CAMERA_DISTORTION_CORRECTION = "camera_distortion_correction"
    const val CAMERA_TORCH_STRENGTH_PCT = "camera_torch_strength_pct"
    const val DRAFTS_RETURN_TO_CAMERA = "drafts_return_to_camera"
    const val DRAFTS_AUTO_DELETE_ON_SEND = "drafts_auto_delete_on_send"
    const val DRAFTS_QUICK_TOGGLE = "drafts_quick_toggle"
    const val COVER_SCREEN_MODE = "cover_screen_mode"
    const val COVER_SCREEN_LAYOUT = "cover_screen_layout"
    const val COVER_SCREEN_NAV_BAR = "cover_screen_nav_bar"
    const val COVER_SCREEN_SWIPE_DOWN_HEADER = "cover_screen_swipe_down_header"
    const val MUSIC_AUTO_SYNC_LIVE = "music_auto_sync_live"
    const val WIDGET_PRIVACY_BLUR = "widget_privacy_blur"
    const val WIDGET_BLUR_STRENGTH = "widget_blur_strength"
    const val GROUPS_USER_LIMIT_CAP = "groups_user_limit_cap"
    const val CLIENT_MAX_FRIENDS_CAP = "client_max_friends_cap"
    const val UNLOCK_BIRTHDAY_CONFIG = "unlock_birthday_config"
}

internal val mainApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal val mainActivityOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal val rnfbConfigGetConstantsFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/config/ReactNativeFirebaseConfigModule;",
    name = "getConstants",
    parameters = emptyList(),
    returnType = "Ljava/util/Map;",
)

internal fun MutableMethod.parameterWordCount(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    var paramWords = 0
    for (p in parameterTypes) {
        val s = p.toString()
        paramWords += if (s == "J" || s == "D") 2 else 1
    }
    return thisSlot + paramWords
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterWordCount()).coerceAtLeast(0)
}

/** Formats a raw Dalvik register index (`0 until registerCount`) into its exact smali name (`vN` or `pN`). */
internal fun MutableMethod.smaliRegisterName(rawReg: Int): String {
    val locals = localRegisterCount()
    return if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
}

/**
 * Returns the raw Dalvik register indices occupied by 64-bit wide (`J`/`D`) parameter register
 * pairs derived from [parameterTypes] (both low and high halves of each wide parameter).
 */
internal fun MutableMethod.wideParameterRegisters(): Set<Int> {
    var slot = localRegisterCount() + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val wideRegs = mutableSetOf<Int>()
    for (paramType in parameterTypes) {
        val typeStr = paramType.toString()
        if (typeStr == "J" || typeStr == "D") {
            wideRegs.add(slot)
            wideRegs.add(slot + 1)
            slot += 2
        } else {
            slot += 1
        }
    }
    return wideRegs
}

/**
 * Wide-pair (`J`/`D`) and backward-edge-aware register liveness check: returns `true` if raw
 * Dalvik register [reg] (`0 until registerCount`) belongs to a wide parameter pair or may be read
 * at or after [startIndex] (scanning from `0` whenever any branch, `packed-switch`/`sparse-switch`
 * target, or `try`/`catch` handler reachable from `[startIndex, end)` transfers control before
 * [startIndex]).
 */
internal fun MutableMethod.isRegisterReadFrom(startIndex: Int, reg: Int): Boolean {
    if (reg in wideParameterRegisters()) return true
    val insns = instructions
    if (insns.isEmpty() || startIndex >= insns.size) return false

    val safeStart = startIndex.coerceAtLeast(0)
    val unitOffsets = IntArray(insns.size)
    val unitToIndex = HashMap<Int, Int>(insns.size * 2)
    var unitPos = 0
    for (idx in insns.indices) {
        unitOffsets[idx] = unitPos
        unitToIndex[unitPos] = idx
        unitPos += insns[idx].codeUnits
    }
    val startUnit = unitOffsets[safeStart]

    var hasBackwardEdgeBeforeStart = false
    var hasBackwardEdgeToOrBeforeStart = false
    for (idx in safeStart until insns.size) {
        val insn = insns[idx]
        val offInsn = insn as? OffsetInstruction ?: continue
        val op = insn.opcode
        if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
            val payloadUnit = unitOffsets[idx] + offInsn.codeOffset
            val payloadIdx = unitToIndex[payloadUnit]
            val payload = if (payloadIdx != null) insns[payloadIdx] as? SwitchPayload else null
            payload?.switchElements?.forEach { elem ->
                val targetUnit = unitOffsets[idx] + elem.offset
                if (targetUnit < startUnit) hasBackwardEdgeBeforeStart = true
                if (targetUnit <= startUnit) hasBackwardEdgeToOrBeforeStart = true
            }
        } else if (offInsn.codeOffset < 0) {
            val targetUnit = unitOffsets[idx] + offInsn.codeOffset
            if (targetUnit < startUnit) hasBackwardEdgeBeforeStart = true
            if (targetUnit <= startUnit) hasBackwardEdgeToOrBeforeStart = true
        }
    }

    val tryBlocks = implementation?.tryBlocks.orEmpty()
    for (tryBlock in tryBlocks) {
        val tryEndUnit = tryBlock.startCodeAddress + tryBlock.codeUnitCount
        if (tryEndUnit > startUnit) {
            for (handler in tryBlock.exceptionHandlers) {
                if (handler.handlerCodeAddress < startUnit) hasBackwardEdgeBeforeStart = true
                if (handler.handlerCodeAddress <= startUnit) hasBackwardEdgeToOrBeforeStart = true
            }
        }
    }

    // A local register that has never been written in `0 until safeStart` and cannot be reached
    // via any backward branch/switch/catch-handler targeting `<= startUnit` is provably
    // uninitialized (dead) at `safeStart` by Dalvik's definite-assignment rules.
    if (!hasBackwardEdgeToOrBeforeStart && reg < localRegisterCount()) {
        val writtenBeforeStart = (0 until safeStart).any { idx ->
            val insn = insns[idx] as? OneRegisterInstruction ?: return@any false
            val op = insn.opcode
            (op.setsRegister() && insn.registerA == reg) ||
                (op.setsWideRegister() && (insn.registerA == reg || insn.registerA + 1 == reg))
        }
        if (!writtenBeforeStart) {
            return false
        }
    }

    val scanFrom = if (hasBackwardEdgeBeforeStart) 0 else safeStart

    fun matchesSlot(baseReg: Int, wide: Boolean): Boolean =
        reg == baseReg || (wide && reg == baseReg + 1)

    for (i in scanFrom until insns.size) {
        val insn = insns[i]
        val op = insn.opcode
        val opName = op.name.uppercase().replace('-', '_').replace('/', '_')
        when (insn) {
            is FiveRegisterInstruction -> {
                val c = insn.registerCount
                if ((c >= 1 && insn.registerC == reg) ||
                    (c >= 2 && insn.registerD == reg) ||
                    (c >= 3 && insn.registerE == reg) ||
                    (c >= 4 && insn.registerF == reg) ||
                    (c >= 5 && insn.registerG == reg)
                ) {
                    return true
                }
            }
            is RegisterRangeInstruction -> {
                if (reg in insn.startRegister until (insn.startRegister + insn.registerCount)) {
                    return true
                }
            }
            is ThreeRegisterInstruction -> {
                if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = op == Opcode.APUT_WIDE
                    if (matchesSlot(insn.registerA, aWide) || insn.registerB == reg || insn.registerC == reg) {
                        return true
                    }
                } else {
                    val bWide = op == Opcode.CMP_LONG ||
                        op == Opcode.CMPL_DOUBLE ||
                        op == Opcode.CMPG_DOUBLE ||
                        opName.endsWith("_LONG") ||
                        opName.endsWith("_DOUBLE")
                    val cWide = bWide &&
                        op != Opcode.SHL_LONG &&
                        op != Opcode.SHR_LONG &&
                        op != Opcode.USHR_LONG
                    if (matchesSlot(insn.registerB, bWide) || matchesSlot(insn.registerC, cWide)) {
                        return true
                    }
                }
            }
            is TwoRegisterInstruction -> {
                if (opName.endsWith("_2ADDR")) {
                    val aWide = op.setsWideRegister()
                    val bWide = aWide &&
                        op != Opcode.SHL_LONG_2ADDR &&
                        op != Opcode.SHR_LONG_2ADDR &&
                        op != Opcode.USHR_LONG_2ADDR
                    if (matchesSlot(insn.registerA, aWide) || matchesSlot(insn.registerB, bWide)) {
                        return true
                    }
                } else if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = opName.startsWith("IPUT_WIDE")
                    if (matchesSlot(insn.registerA, aWide) || insn.registerB == reg) {
                        return true
                    }
                } else {
                    val bWide = op == Opcode.MOVE_WIDE ||
                        op == Opcode.MOVE_WIDE_FROM16 ||
                        op == Opcode.MOVE_WIDE_16 ||
                        op == Opcode.NEG_LONG ||
                        op == Opcode.NOT_LONG ||
                        op == Opcode.NEG_DOUBLE ||
                        opName.startsWith("LONG_TO_") ||
                        opName.startsWith("DOUBLE_TO_")
                    if (matchesSlot(insn.registerB, bWide)) {
                        return true
                    }
                }
            }
            is OneRegisterInstruction -> {
                if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = op == Opcode.RETURN_WIDE || opName.startsWith("SPUT_WIDE")
                    if (matchesSlot(insn.registerA, aWide)) {
                        return true
                    }
                }
            }
        }
    }
    return false
}

/**
 * Finds the lowest local register in `0 until min(localRegisterCount(), maxRegisterExclusive)`
 * that is not in [excludedRegs] and is verified dead at [startIndex] via [isRegisterReadFrom].
 */
internal fun MutableMethod.findDeadLocalRegister(
    startIndex: Int,
    excludedRegs: Set<Int> = emptySet(),
    maxRegisterExclusive: Int = 16,
): Int? {
    val upperBound = localRegisterCount().coerceAtMost(maxRegisterExclusive)
    return (0 until upperBound).firstOrNull { r ->
        r !in excludedRegs && !isRegisterReadFrom(startIndex, r)
    }
}

/**
 * Finds the instruction index immediately after `invoke-super ... -> <superMethodName>`,
 * falling back to `1` if the method body is minimal or already normalized.
 */
internal fun MutableMethod.indexAfterSuperCall(superMethodName: String): Int {
    val superIdx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == superMethodName
    }
    return if (superIdx >= 0) superIdx + 1 else 1.coerceAtMost(instructions.size)
}

/**
 * Finds the instruction index immediately after `LocketPatchesSettings.init(Context)V` when
 * already injected into `MainApplication.onCreate`, falling back to `indexAfterSuperCall("onCreate")`
 * so `setDefaultLogMode` + `LocketPatchesSettings.init(p0)` always execute first right after `super.onCreate()`.
 */
internal fun MutableMethod.indexAfterSettingsInitOrSuper(): Int {
    val initIdx = instructions.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == LOCKET_PATCHES_SETTINGS_CLASS &&
            ref.name == "init" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            ref.returnType == "V"
    }
    return if (initIdx >= 0) initIdx + 1 else indexAfterSuperCall("onCreate")
}

/** Registers [featureId] as applied in `MainApplication.onCreate` using the unified `markApplied(String)` hook. */
internal fun markFeatureAppliedInMainApplication(featureId: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for markApplied(\"$featureId\").")
    }
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records a Morphe patch-time option default in `MainApplication.onCreate` via
 * `LocketPatchesSettings.applyPatchDefault("optionId=value")`, reusing `v0`.
 */
internal fun applyPatchDefaultInMainApplication(optionId: String, value: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for applyPatchDefault(\"$optionId\").")
    }
    val escaped = escapeSmaliString("$optionId=$value")
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records user-configured Morphe custom caption preset cards in `MainApplication.onCreate` via
 * `LocketPatchesSettings.setPatchCustomPresets(String)`, reusing `v0`.
 * Adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches.
 */
internal fun setPatchCustomPresetsInMainApplication(spec: String) {
    if (spec.isBlank()) return
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for setPatchCustomPresets.")
    }
    val escaped = escapeSmaliString(spec.trim())
    method.addInstructions(
        method.indexAfterSettingsInitOrSuper(),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->setPatchCustomPresets(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun escapeSmaliString(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) {
                append("\\u%04x".format(ch.code))
            } else {
                append(ch)
            }
        }
    }
}

/**
 * Clones this method's original implementation into a private synthetic helper on its defining
 * class and replaces this method in `hostClass.methods` with a delegating wrapper having
 * [newLocalCount] local registers, preserving all original annotations (such as `@ReactMethod`)
 * exclusively on the wrapper so `0`-local methods keep 100% live toggle & Master-Pause support.
 */
internal fun MutableMethod.delegateOriginalBodyToSyntheticHelper(newLocalCount: Int): MutableMethod {
    require(name != "<init>" && name != "<clinit>") {
        "Cannot delegate constructor or static initializer $definingClass->$name to a synthetic helper."
    }
    val origImpl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val hostClass = mutableClassDefBy(definingClass)
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    val inWords = parameterWordCount()
    val minReturnLocals = when (returnType) {
        "V" -> 0
        "J", "D" -> 2
        else -> 1
    }
    val effectiveLocals = maxOf(newLocalCount, minReturnLocals)

    val paramTypeStrings = parameterTypes.map { it.toString() }
    val paramSignature = paramTypeStrings.joinToString("")
    val sanitizedName = name.replace('<', '_').replace('>', '_')
    val helperName = "lp\$orig\$$sanitizedName\$${hostClass.methods.size}"
    val helperFlags = AccessFlags.PRIVATE.value or
        AccessFlags.SYNTHETIC.value or
        (if (isStatic) AccessFlags.STATIC.value else 0)

    val helperParams = parameters.map { param ->
        ImmutableMethodParameter(param.type, emptySet<Annotation>(), param.name)
    }
    val clonedParams = parameters.map { param ->
        ImmutableMethodParameter(param.type, param.annotations, param.name)
    }

    val syntheticHelper = ImmutableMethod(
        definingClass,
        helperName,
        helperParams,
        returnType,
        helperFlags,
        null,
        hiddenApiRestrictions,
        MutableMethodImplementation(origImpl),
    ).toMutable()

    val wrapperMethod = ImmutableMethod(
        definingClass,
        name,
        clonedParams,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(inWords + effectiveLocals),
    ).toMutable()

    val invokeLine = if (inWords == 0) {
        "invoke-static {}, $definingClass->$helperName($paramSignature)$returnType"
    } else {
        val invokeOp = if (isStatic) "invoke-static/range" else "invoke-direct/range"
        val lastParam = inWords - 1
        "$invokeOp {p0 .. p$lastParam}, $definingClass->$helperName($paramSignature)$returnType"
    }
    val returnLines = when (returnType) {
        "V" -> "return-void"
        "J", "D" -> "move-result-wide v0\nreturn-wide v0"
        "Z", "B", "S", "C", "I", "F" -> "move-result v0\nreturn v0"
        else -> "move-result-object v0\nreturn-object v0"
    }
    wrapperMethod.addInstructions(0, "$invokeLine\n$returnLines")

    val targetInHost = hostClass.methods.firstOrNull { candidate ->
        candidate === this || (
            candidate.name == name &&
                candidate.returnType == returnType &&
                candidate.parameterTypes.size == paramTypeStrings.size &&
                candidate.parameterTypes.map { it.toString() } == paramTypeStrings
            )
    } ?: throw PatchException("Could not locate $definingClass->$name in ${hostClass.type}.methods.")

    hostClass.methods.remove(targetInHost)
    hostClass.methods.add(syntheticHelper)
    hostClass.methods.add(wrapperMethod)
    return wrapperMethod
}

/**
 * Guards a void Dalvik method behind `LocketPatchesSettings.isActive(featureId)`, synthesizing
 * a 1-local wrapper delegating to the original body when the method has `0` local registers.
 */
internal fun MutableMethod.guardVoidEarly(featureId: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_allow
            return-void
            :cond_allow
        """.trimIndent(),
    )
}

/** Guards a boolean-returning Dalvik method behind `LocketPatchesSettings.isActive(featureId)`. */
internal fun MutableMethod.guardBooleanReturnEarly(featureId: String, returnValue: Boolean) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    val literal = if (returnValue) "0x1" else "0x0"
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, $literal
            return v0
            :cond_stock
        """.trimIndent(),
    )
}

/** Guards an array-returning Dalvik method to return a zero-length [arrayType] when [featureId] is active. */
internal fun MutableMethod.guardEmptyArrayReturnEarly(featureId: String, arrayType: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            new-array v0, v0, $arrayType
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards a React Native native-module method ending in a `Promise` parameter behind
 * `LocketPatchesSettings.isActive(featureId)`, resolving the Promise immediately with
 * [resolvedValue] when active and falling through to stock code when OFF/Paused.
 */
internal fun MutableMethod.guardPromiseBooleanEarly(
    featureId: String,
    resolvedValue: Boolean,
) {
    val origImpl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val inWords = parameterWordCount()
    require(inWords >= 1) { "Method $definingClass->$name has no trailing Promise parameter." }
    val initialLocals = localRegisterCount()
    val initialPromiseRaw = origImpl.registerCount - 1
    val target = if (initialLocals < 1 || (initialLocals == 1 && initialPromiseRaw > 15)) {
        delegateOriginalBodyToSyntheticHelper(2)
    } else {
        this
    }
    val localRegs = target.localRegisterCount()
    val promiseParamIdx = inWords - 1
    val booleanField = if (resolvedValue) "TRUE" else "FALSE"

    val smali = if (localRegs >= 2) {
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            move-object/from16 v0, p$promiseParamIdx
            sget-object v1, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {v0, v1}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
    } else {
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            sget-object v0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, v0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
    }
    target.addInstructions(0, smali)
}

/** Guards an object-returning Dalvik method to return `null` when [featureId] is active. */
internal fun MutableMethod.guardNullReturnEarly(featureId: String) {
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards an object-transforming Dalvik method (such as `EventProcessor.process(event, hint)`) to
 * return its first parameter (`p1` on instance methods, `p0` on static methods) untouched when
 * [featureId] is active.
 */
internal fun MutableMethod.guardReturnFirstObjectArgEarly(featureId: String) {
    val argReg = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    val target = if (localRegisterCount() < 1) {
        delegateOriginalBodyToSyntheticHelper(1)
    } else {
        this
    }
    target.addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            return-object $argReg
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Idempotently hooks `HybridPreviewViewManager.createViewInstance(...)View` and
 * `onDropViewInstance(View)V` to attach/detach `LocketGridDrawable` on `PreviewView.getOverlay()`.
 * Safe to invoke from `CameraGridOverlayPatch`, `VolumeZoomAndTimerPatch`,
 * `CameraExposureAndFocusPatch`, `MicrophoneTogglePatch`, and `NoCropGalleryFitPatch`.
 */
internal fun ensurePreviewGridDrawableHooked(managerClass: MutableClass) {
    val androidViewType = "Landroid/view/View;"
    val createMethod = managerClass.methods.firstOrNull { method ->
        method.name == "createViewInstance" &&
            method.returnType == androidViewType &&
            method.parameterTypes.size == 1 &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate createViewInstance(...)View on $PREVIEW_VIEW_MANAGER_CLASS.",
    )

    val alreadyAttached = createMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "attach"
    }
    if (!alreadyAttached) {
        createMethod.hookBeforeAllReturns(Opcode.RETURN_OBJECT) { _, retInsn ->
            val reg = (retInsn as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in createViewInstance.")
            val regName = createMethod.smaliRegisterName(reg)
            "invoke-static/range {$regName .. $regName}, $LOCKET_GRID_DRAWABLE_CLASS->attach($androidViewType)V"
        }
    }

    val dropMethod = managerClass.methods.firstOrNull { method ->
        method.name == "onDropViewInstance" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == androidViewType &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate onDropViewInstance(View)V on $PREVIEW_VIEW_MANAGER_CLASS.",
    )
    val alreadyDetached = dropMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "detach"
    }
    if (!alreadyDetached) {
        dropMethod.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $LOCKET_GRID_DRAWABLE_CLASS->detach($androidViewType)V",
        )
    }
}

/**
 * Idempotently hooks `MainActivity.dispatchTouchEvent(MotionEvent)Z` so:
 * 1. `LocketBridgeDispatcher.onActivityTouch(Activity, MotionEvent)` passively tracks finger up/move/cancel
 *    for passive avatar `onTouchStart` long-press without ever stealing taps.
 * 2. `LocketGridDrawable.dispatchActivityTouch(Activity, MotionEvent)` intercepts taps/holds on the
 *    viewfinder quick-grid toggle button before `RNGestureHandlerRootView`.
 */
internal fun ensureMainActivityTouchHooked(mainActivity: MutableClass) {
    val motionEventType = "Landroid/view/MotionEvent;"
    val existing = mainActivity.methods.firstOrNull { method ->
        method.name == "dispatchTouchEvent" &&
            method.returnType == "Z" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == motionEventType &&
            method.implementation != null
    }
    if (existing != null) {
        val alreadyHooked = existing.instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == LOCKET_BRIDGE_DISPATCHER_CLASS && ref.name == "onActivityTouch"
        }
        if (alreadyHooked) return
        if (existing.localRegisterCount() < 1) {
            throw PatchException("$MAIN_ACTIVITY_CLASS->dispatchTouchEvent needs >= 1 local register.")
        }
        existing.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
                invoke-static/range {p0 .. p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
                move-result v0
                if-eqz v0, :cond_grid_touch_stock
                const/4 v0, 0x1
                return v0
                :cond_grid_touch_stock
            """.trimIndent(),
        )
        return
    }

    val superClass = mainActivity.superclass ?: "Landroid/app/Activity;"
    val overrideDispatch = ImmutableMethod(
        MAIN_ACTIVITY_CLASS,
        "dispatchTouchEvent",
        listOf(ImmutableMethodParameter(motionEventType, null, null)),
        "Z",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    overrideDispatch.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
            invoke-static {p0, p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
            move-result v0
            if-eqz v0, :cond_grid_touch_stock
            const/4 v0, 0x1
            return v0
            :cond_grid_touch_stock
            invoke-super {p0, p1}, $superClass->dispatchTouchEvent($motionEventType)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    mainActivity.methods.add(overrideDispatch)
}

private val nitroImageSaveToFileFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroid/graphics/Bitmap;",
        "Ljava/lang/String;",
        "Lcom/margelo/nitro/image/ImageFormat;",
        "I",
    ),
    strings = listOf("Failed to compress "),
)

private val imageManipulatorLoadUriFingerprint = Fingerprint(
    returnType = "Lexpo/modules/imagemanipulator/ImageManipulatorContext;",
    parameters = listOf("Landroid/net/Uri;"),
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        methodCall(
            definingClass = "Lexpo/modules/imagemanipulator/ImageManipulatorContext;",
            name = "<init>",
        ),
    ),
)

private val imageManipulatorCropTransformFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Bitmap;",
    parameters = listOf("Landroid/graphics/Bitmap;"),
    filters = listOf(
        methodCall(
            definingClass = "Lexpo/modules/imagemanipulator/CropRect;",
            name = "getOriginX",
        ),
    ),
)

/**
 * Idempotently hooks Locket's native photo save & gallery crop pipeline
 * (adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches):
 * 1. Nitro Image `saveToFile(Bitmap, String, ImageFormat, int)` -> records camera snapshot temp
 *    filenames via `processCameraSnapshot` (returning `src` untouched) so downstream
 *    `ImageManipulator` distinguishes camera captures from gallery imports.
 * 2. `ImageManipulatorModule` `(Uri) -> ImageManipulatorContext` -> tracks whether the incoming URI
 *    is a camera snapshot or a gallery import.
 * 3. `ImageManipulator` `CropTransformer.transform(Bitmap)` -> intercepts non-square gallery
 *    square-crops for No-Crop Blur Fit / Polaroid / Cinema Matte (never touching Profile Pics,
 *    Group Photos, or Rollcall).
 */
internal fun ensurePhotoPipelineHooked() {
    // 1. Nitro Image saveToFile
    val saveMethod = nitroImageSaveToFileFingerprint.method
    val saveHooked = saveMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "processCameraSnapshot"
    }
    if (!saveHooked) {
        val isStatic = AccessFlags.STATIC.isSet(saveMethod.accessFlags)
        val bmpReg = if (isStatic) "p0" else "p1"
        val pathReg = if (isStatic) "p1" else "p2"
        saveMethod.addInstructions(
            0,
            """
                invoke-static/range {$bmpReg .. $pathReg}, $LOCKET_PHOTO_PROCESSOR_CLASS->processCameraSnapshot(Landroid/graphics/Bitmap;Ljava/lang/String;)Landroid/graphics/Bitmap;
                move-result-object $bmpReg
            """.trimIndent(),
        )
    }

    // 2. ImageManipulator URI loader
    val loadUriMethod = imageManipulatorLoadUriFingerprint.method
    val uriHooked = loadUriMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "recordManipulatorSourceUri"
    }
    if (!uriHooked) {
        val uriReg = if (AccessFlags.STATIC.isSet(loadUriMethod.accessFlags)) "p0" else "p1"
        loadUriMethod.addInstructions(
            0,
            "invoke-static/range {$uriReg .. $uriReg}, $LOCKET_PHOTO_PROCESSOR_CLASS->recordManipulatorSourceUri(Landroid/net/Uri;)V",
        )
    }

    // 3. ImageManipulator CropTransformer.transform(Bitmap)
    val cropMethod = imageManipulatorCropTransformFingerprint.method
    val cropHooked = cropMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "interceptCropAndProcess"
    }
    if (!cropHooked) {
        val cropClass = mutableClassDefBy(imageManipulatorCropTransformFingerprint.classDef.type)
        val cropRectField = cropClass.fields.firstOrNull {
            it.type == "Lexpo/modules/imagemanipulator/CropRect;"
        } ?: throw PatchException(
            "Could not locate CropRect field on ${cropClass.type}.",
        )
        if (cropMethod.localRegisterCount() < 5) {
            throw PatchException("${cropClass.type}->${cropMethod.name} requires >= 5 local registers.")
        }

        // Entry hook: read CropRect width/height (16-bit register safe) and allow No-Crop Blur Fit / Polaroid to short-circuit.
        cropMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${cropClass.type}->${cropRectField.name}:Lexpo/modules/imagemanipulator/CropRect;
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getWidth()D
                move-result-wide v1
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getHeight()D
                move-result-wide v3
                move-object/from16 v0, p1
                invoke-static/range {v0 .. v4}, $LOCKET_PHOTO_PROCESSOR_CLASS->interceptCropAndProcess(Landroid/graphics/Bitmap;DD)Landroid/graphics/Bitmap;
                move-result-object v0
                if-eqz v0, :cond_stock_crop
                return-object v0
                :cond_stock_crop
            """.trimIndent(),
        )
    }
}

internal data class RNFBGetAllValuesMatch(
    val universalModuleClass: MutableClass,
    val valuesMapMethod: MutableMethod,
    val firebaseRcType: String,
    val getAllMethodName: String,
    val captureInstIndex: Int,
    val captureInstRawReg: Int,
)

/**
 * Dynamically resolves `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` (`o(String)`)
 * via `ReactNativeFirebaseConfigModule.module` (with zero hardcoded R8 names), along with the
 * underlying `FirebaseRemoteConfig` class, its `getAll()Map` method name, and the instruction site
 * that produces the `FirebaseRemoteConfig` singleton register.
 */
internal fun findRNFBGetAllValuesForAppMethod(): RNFBGetAllValuesMatch {
    val rnfbConfigClass = rnfbConfigGetConstantsFingerprint.classDef
    val universalModuleType = rnfbConfigClass.fields.firstOrNull { field ->
        field.name == "module"
    }?.type ?: throw PatchException(
        "Could not locate 'module' field on ${rnfbConfigClass.type}.",
    )
    val universalModuleClass = mutableClassDefBy(universalModuleType)

    var valuesMapMethod: MutableMethod? = null
    var firebaseRcType: String? = null
    var getAllMethodName: String? = null
    var captureInstIndex = -1
    var captureInstRawReg = -1

    for (method in universalModuleClass.methods) {
        if (method.implementation == null) continue
        if (method.returnType != MAP_TYPE) continue
        if (method.parameterTypes.size != 1 || method.parameterTypes[0].toString() != STRING_TYPE) continue
        val insns = method.instructions
        val hasLastFetchTime = insns.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "lastFetchTime"
        }
        if (hasLastFetchTime) continue

        // Find the `invoke-virtual[/range] {rc}, LFirebaseRC;->getAll()Map` call.
        for (i in insns.indices) {
            val insn = insns[i]
            val op = insn.opcode
            if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE) continue
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.returnType == MAP_TYPE &&
                ref.parameterTypes.isEmpty() &&
                !ref.definingClass.startsWith("Ljava/") &&
                !ref.definingClass.startsWith("Landroid/")
            ) {
                val receiverReg = when (insn) {
                    is FiveRegisterInstruction -> if (insn.registerCount >= 1) insn.registerC else -1
                    is RegisterRangeInstruction -> if (insn.registerCount >= 1) insn.startRegister else -1
                    else -> -1
                }
                valuesMapMethod = method
                firebaseRcType = ref.definingClass
                getAllMethodName = ref.name
                if (receiverReg >= 0) {
                    captureInstIndex = i
                    captureInstRawReg = receiverReg
                }
                break
            }
        }
        if (valuesMapMethod != null) break
    }

    val targetValuesMethod = valuesMapMethod ?: throw PatchException(
        "Could not locate values-map builder (String)Map on $universalModuleType.",
    )
    val rcClassType = firebaseRcType ?: throw PatchException(
        "Could not resolve FirebaseRemoteConfig class from $universalModuleType.",
    )
    val resolvedGetAll = getAllMethodName ?: throw PatchException(
        "Could not resolve FirebaseRemoteConfig.getAll() name from $universalModuleType.",
    )

    return RNFBGetAllValuesMatch(
        universalModuleClass = universalModuleClass,
        valuesMapMethod = targetValuesMethod,
        firebaseRcType = rcClassType,
        getAllMethodName = resolvedGetAll,
        captureInstIndex = captureInstIndex,
        captureInstRawReg = captureInstRawReg,
    )
}

/**
 * Replaces the instruction at [index] with [singleSmaliInstruction] (preserving all incoming
 * branch `Label`s and try-block boundaries attached to `instructions[index]`) and re-inserts
 * [displacedSmali] immediately afterward at `index + 1`.
 *
 * `dexlib2`'s `MutableMethodImplementation.addInstruction(index, insn)` inserts before `index`
 * without moving labels from the old `MethodLocation`, which turns code inserted before a
 * branch-targeted `return-object` (such as `UniversalFirebaseConfigModule.getAllValuesForApp`'s
 * loop exit after an unconditional `goto`) into unreachable dead code.
 */
internal fun MutableMethod.replaceAndShiftPreservingLabels(
    index: Int,
    singleSmaliInstruction: String,
    displacedSmali: String,
) {
    val trimmed = singleSmaliInstruction.trim()
    require(trimmed.isNotEmpty() && !trimmed.contains('\n') && !trimmed.contains('\r')) {
        "replaceAndShiftPreservingLabels requires exactly one Dalvik instruction: '$singleSmaliInstruction'"
    }
    replaceInstruction(index, trimmed)
    addInstructions(index + 1, displacedSmali)
}

/**
 * Inserts one or more smali instructions (including internal or trailing labels) immediately BEFORE
 * `instructions[index]` while migrating all pre-existing incoming `Label`s (branches, switch cases,
 * try-block boundaries, and catch handlers) from `instructions[index]` onto the first inserted
 * instruction. Any trailing label declared inside [smali] remains attached to the original
 * instruction so internal skip-branches jump cleanly over the hook directly to the displaced op.
 */
internal fun MutableMethod.hookBeforeInstructionPreservingLabels(
    index: Int,
    smali: String,
) {
    val impl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val beforeSize = impl.instructions.size
    if (index !in 0 until beforeSize) {
        throw PatchException("Invalid hook index $index for $definingClass->$name (size=$beforeSize).")
    }
    val preExistingLabels = impl.instructions[index].location.labels.toList()
    addInstructions(index, smali)
    val insertedCount = impl.instructions.size - beforeSize
    if (insertedCount <= 0 || preExistingLabels.isEmpty()) {
        return
    }
    val newFirstLoc = impl.instructions[index].location
    val shiftedOrigLoc = impl.instructions[index + insertedCount].location
    val movedLabels = ArrayList<Label>(preExistingLabels.size)
    val iter = shiftedOrigLoc.labels.iterator()
    while (iter.hasNext()) {
        val label = iter.next()
        if (preExistingLabels.any { it === label }) {
            iter.remove()
            movedLabels.add(label)
        }
    }
    for (label in movedLabels) {
        newFirstLoc.labels.add(label)
    }
}

/**
 * Inserts the smali returned by [smaliProvider] before EVERY instruction matching [returnOpcode]
 * in descending index order while preserving all incoming branch and try/catch labels via
 * [hookBeforeInstructionPreservingLabels]. Returns the original matching indices (descending).
 */
internal fun MutableMethod.hookBeforeAllReturns(
    returnOpcode: Opcode = Opcode.RETURN_VOID,
    smaliProvider: (retIdx: Int, returnInsn: Instruction) -> String,
): List<Int> {
    val returnIndices = instructions.withIndex()
        .filter { it.value.opcode == returnOpcode }
        .map { it.index }
        .sortedDescending()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected ${returnOpcode.name} in $definingClass->$name.")
    }
    for (retIdx in returnIndices) {
        val retInsn = instructions[retIdx]
        val smali = smaliProvider(retIdx, retInsn)
        hookBeforeInstructionPreservingLabels(retIdx, smali)
    }
    return returnIndices
}

private val storagePutFileFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/storage/ReactNativeFirebaseStorageModule;",
    name = "putFile",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "I",
        "Lcom/facebook/react/bridge/Promise;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Idempotently hooks `ReactNativeFirebaseStorageModule.putFile(...)` once with deterministic
 * execution order:
 * 1. `LocketAutoSaveSent.onPutFile(appName, storageUrl, localPath)` runs FIRST and synchronously
 *    snapshots the user's original local upload file before dispatching gallery persistence.
 * 2. `LocketExifScrubber.scrubBeforeUpload(localPath)` runs SECOND so in-place EXIF/GPS scrubbing
 *    never races `AutoSaveSent`'s file read while keeping uploaded media stripped of metadata.
 *
 * Both extension entry points check `LocketPatchesSettings.isApplied(...) && isActive(...)` at
 * runtime, so enabling either patch independently or both together is completely safe.
 */
internal fun ensureStoragePutFileHooked() {
    val putFile = storagePutFileFingerprint.method
    val hasAutoSave = putFile.containsCallToMethod(LOCKET_AUTO_SAVE_SENT_CLASS, "onPutFile")
    val hasExifScrub = putFile.containsCallToMethod(LOCKET_EXIF_SCRUBBER_CLASS, "scrubBeforeUpload")
    if (hasAutoSave && hasExifScrub) {
        return
    }
    putFile.addInstructions(
        0,
        """
            invoke-static/range {p1 .. p3}, $LOCKET_AUTO_SAVE_SENT_CLASS->onPutFile(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            invoke-static/range {p3 .. p3}, $LOCKET_EXIF_SCRUBBER_CLASS->scrubBeforeUpload(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Idempotently hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` to invoke
 * `LocketRemoteConfigStore.applyOverridesToRNFBValuesMap(Map)V` before every `return-object`.
 *
 * When `UnlockOverlaysPatch` has already injected `applyCustomCaptionsToRNFBValuesMap(Map)V`
 * immediately before `return-object`, inserts right BEFORE it so runtime execution order is
 * always `applyOverridesToRNFBValuesMap` -> `applyCustomCaptionsToRNFBValuesMap` -> `return-object`.
 */
internal fun hookRNFBGetAllValuesForRemoteConfigOverrides(
    valuesMapMethod: MutableMethod = findRNFBGetAllValuesForAppMethod().valuesMapMethod,
) {
    if (valuesMapMethod.containsCallToMethod(LOCKET_REMOTE_CONFIG_STORE_CLASS, "applyOverridesToRNFBValuesMap")) {
        return
    }
    val returnIndices = valuesMapMethod.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .reversed()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected return-object in ${valuesMapMethod.definingClass}->${valuesMapMethod.name}.")
    }
    for (retIdx in returnIndices) {
        val reg = (valuesMapMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unable to inspect return register in ${valuesMapMethod.name}.")
        val regName = valuesMapMethod.smaliRegisterName(reg)
        var insertIdx = retIdx
        if (insertIdx > 0) {
            val prevRef = (valuesMapMethod.instructions[insertIdx - 1] as? ReferenceInstruction)?.reference as? MethodReference
            if (prevRef != null &&
                prevRef.definingClass == LOCKET_CAPTION_PRESETS_CLASS &&
                prevRef.name == "applyCustomCaptionsToRNFBValuesMap"
            ) {
                insertIdx -= 1
            }
        }
        val displacedSmali = if (insertIdx < retIdx) {
            "invoke-static/range {$regName .. $regName}, $LOCKET_CAPTION_PRESETS_CLASS->applyCustomCaptionsToRNFBValuesMap($MAP_TYPE)V"
        } else {
            "return-object $regName"
        }
        valuesMapMethod.replaceAndShiftPreservingLabels(
            insertIdx,
            "invoke-static/range {$regName .. $regName}, $LOCKET_REMOTE_CONFIG_STORE_CLASS->applyOverridesToRNFBValuesMap($MAP_TYPE)V",
            displacedSmali,
        )
    }
}

/**
 * Idempotently hooks `UniversalFirebaseConfigModule.getAllValuesForApp(String)Map` to invoke
 * `LocketCaptionPresets.applyCustomCaptionsToRNFBValuesMap(Map)V` right before every
 * `return-object`, so custom caption presets always merge on top of live Firebase Remote Config
 * values and any `RemoteConfigExplorerPatch` overrides across cold start and `fetchAndActivate()`.
 */
internal fun hookRNFBGetAllValuesForCustomCaptions(
    valuesMapMethod: MutableMethod = findRNFBGetAllValuesForAppMethod().valuesMapMethod,
) {
    if (valuesMapMethod.containsCallToMethod(LOCKET_CAPTION_PRESETS_CLASS, "applyCustomCaptionsToRNFBValuesMap")) {
        return
    }
    val returnIndices = valuesMapMethod.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index }
        .reversed()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected return-object in ${valuesMapMethod.definingClass}->${valuesMapMethod.name}.")
    }
    for (retIdx in returnIndices) {
        val reg = (valuesMapMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unable to inspect return register in ${valuesMapMethod.name}.")
        val regName = valuesMapMethod.smaliRegisterName(reg)
        valuesMapMethod.replaceAndShiftPreservingLabels(
            retIdx,
            "invoke-static/range {$regName .. $regName}, $LOCKET_CAPTION_PRESETS_CLASS->applyCustomCaptionsToRNFBValuesMap($MAP_TYPE)V",
            "return-object $regName",
        )
    }
}

private const val RNFB_FUNCTIONS_MODULE_CLASS =
    "Lio/invertase/firebase/functions/ReactNativeFirebaseFunctionsModule;"

private val RNFB_FUNCTIONS_CALLABLE_PARAMS = listOf(
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/String;",
    "Ljava/lang/Integer;",
    "Ljava/lang/String;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/ReadableMap;",
    "Lcom/facebook/react/bridge/Promise;",
)

private val rnfbHttpsCallableFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallable",
    parameters = RNFB_FUNCTIONS_CALLABLE_PARAMS,
    returnType = "V",
)

private val rnfbHttpsCallableFromUrlFingerprint = Fingerprint(
    definingClass = RNFB_FUNCTIONS_MODULE_CLASS,
    name = "httpsCallableFromUrl",
    parameters = RNFB_FUNCTIONS_CALLABLE_PARAMS,
    returnType = "V",
)

/**
 * Idempotently hooks `ReactNativeFirebaseFunctionsModule.httpsCallable` and `httpsCallableFromUrl`
 * into `LocketOverlayFallback.tryHandleCallable(String, Object, Object)Z` so Weather, Location,
 * and live Now-Playing Music requests work independently whether either or both patches are enabled.
 */
internal fun installOverlayFallbackCallableHook() {
    val interceptSmali = """
        move-object/from16 v0, p5
        move-object/from16 v1, p6
        move-object/from16 v2, p8
        invoke-static {v0, v1, v2}, $LOCKET_OVERLAY_FALLBACK_CLASS->tryHandleCallable(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :cond_overlay_stock_callable
        return-void
        :cond_overlay_stock_callable
    """.trimIndent()

    for (fp in listOf(rnfbHttpsCallableFingerprint, rnfbHttpsCallableFromUrlFingerprint)) {
        val method = fp.method
        if (method.containsCallToMethod(LOCKET_OVERLAY_FALLBACK_CLASS, "tryHandleCallable")) {
            continue
        }
        if (method.localRegisterCount() < 3) {
            throw PatchException(
                "${method.definingClass}->${method.name} needs >= 3 local registers for LocketOverlayFallback.",
            )
        }
        method.addInstructions(0, interceptSmali)
    }
}
