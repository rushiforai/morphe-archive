/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/DexHookEngine.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Register-safe DEX hook helpers & feature ID constants

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val LOCKET_PATCHES_SETTINGS_CLASS =
    "Lapp/zaxor/extension/locket/LocketPatchesSettings;"
internal const val LOCKET_PATCHES_ENTRY_CLASS =
    "Lapp/zaxor/extension/locket/LocketPatchesEntry;"
internal const val LOCKET_PATCHES_RUNTIME_CLASS =
    "Lapp/zaxor/extension/locket/LocketPatchesRuntime;"
internal const val LOCKET_VIDEO_HELPER_CLASS =
    "Lapp/zaxor/extension/locket/LocketVideoHelper;"
internal const val LOCKET_GRID_DRAWABLE_CLASS =
    "Lapp/zaxor/extension/locket/LocketGridDrawable;"
internal const val LOCKET_REMOTE_CONFIG_STORE_CLASS =
    "Lapp/zaxor/extension/locket/LocketRemoteConfigStore;"
internal const val LOCKET_WIDGET_CONTROLLER_CLASS =
    "Lapp/zaxor/extension/locket/LocketWidgetController;"
internal const val LOCKET_BRIDGE_DISPATCHER_CLASS =
    "Lapp/zaxor/extension/locket/LocketBridgeDispatcher;"
internal const val LOCKET_NUDGE_SILENCER_CLASS =
    "Lapp/zaxor/extension/locket/LocketNudgeSilencer;"
internal const val LOCKET_FRIEND_MUTE_STORE_CLASS =
    "Lapp/zaxor/extension/locket/LocketFriendMuteStore;"
internal const val LOCKET_RESULT_ACTIVITY_NAME =
    "app.zaxor.extension.locket.LocketResultActivity"
internal const val LOCKET_QUICK_SNAP_TILE_SERVICE_NAME =
    "app.zaxor.extension.locket.LocketQuickSnapTileService"
internal const val LOCKET_SCHEDULE_RECEIVER_NAME =
    "app.zaxor.extension.locket.LocketScheduleReceiver"
internal const val LOCKET_WIDGET_ACTION_RECEIVER_NAME =
    "app.zaxor.extension.locket.LocketWidgetActionReceiver"
internal const val LOCKET_WIDGET_PRIVACY_TILE_SERVICE_NAME =
    "app.zaxor.extension.locket.LocketWidgetPrivacyTileService"
internal const val LOCKET_MICROPHONE_CLASS =
    "Lapp/zaxor/extension/locket/LocketMicrophone;"
internal const val LOCKET_UPLOAD_DEBUG_CLASS =
    "Lapp/zaxor/extension/locket/LocketUploadDebug;"
internal const val LOCKET_AUTO_SAVE_SENT_CLASS =
    "Lapp/zaxor/extension/locket/LocketAutoSaveSent;"
internal const val LOCKET_PHOTO_PROCESSOR_CLASS =
    "Lapp/zaxor/extension/locket/LocketPhotoProcessor;"
internal const val LOCKET_CAMERA_PRO_CLASS =
    "Lapp/zaxor/extension/locket/LocketCameraProController;"
internal const val LOCKET_CAPTION_PRESETS_CLASS =
    "Lapp/zaxor/extension/locket/LocketCaptionPresets;"
internal const val LOCKET_NOTIFICATION_PRIVACY_CLASS =
    "Lapp/zaxor/extension/locket/LocketNotificationPrivacy;"
internal const val LOCKET_CLEAN_WIDGET_CLASS =
    "Lapp/zaxor/extension/locket/LocketCleanWidget;"
internal const val LOCKET_BACKDROP_THEME_CLASS =
    "Lapp/zaxor/extension/locket/LocketBackdropTheme;"
internal const val LOCKET_COMPOSE_THEME_ENGINE_CLASS =
    "Lapp/zaxor/extension/locket/LocketComposeThemeEngine;"
internal const val LOCKET_NATIVE_223_CONFIG_BRIDGE_CLASS =
    "Lapp/zaxor/extension/locket/LocketNative223ConfigBridge;"
internal const val LOCKET_NATIVE_CAMERAX_BRIDGE_CLASS =
    "Lapp/zaxor/extension/locket/LocketNativeCameraXBridge;"
internal const val LOCKET_APP_ICON_MANAGER_CLASS =
    "Lapp/zaxor/extension/locket/LocketAppIconManager;"
internal const val LOCKET_CAMERA_PRO_CONTROLLER_CLASS =
    "Lapp/zaxor/extension/locket/LocketCameraProController;"
internal const val LOCKET_USERNAME_LOOKUP_CLASS =
    "Lapp/zaxor/extension/locket/LocketUsernameLookup;"
internal const val LOCKET_CUSTOM_FONT_MANAGER_CLASS =
    "Lapp/zaxor/extension/locket/LocketCustomFontManager;"
internal const val LOCKET_EXIF_SCRUBBER_CLASS =
    "Lapp/zaxor/extension/locket/LocketExifScrubber;"
internal const val LOCKET_VERSION_SPOOF_CLASS =
    "Lapp/zaxor/extension/locket/LocketVersionSpoof;"
internal const val VOLUME_BUTTON_MODULE_CLASS =
    "Lcom/locket/Locket/Volume/VolumeButtonModule;"
internal const val PREVIEW_VIEW_MANAGER_CLASS =
    "Lcom/margelo/nitro/camera/views/HybridPreviewViewManager;"
internal const val MAIN_ACTIVITY_CLASS =
    "Lcom/locket/app/MainActivity;"
internal const val LEGACY_MAIN_ACTIVITY_CLASS =
    "Lcom/locket/Locket/MainActivity;"
internal const val LEGACY_MAIN_APPLICATION_CLASS =
    "Lcom/locket/Locket/MainApplication;"
internal const val RN_INTENT_MODULE_CLASS =
    "Lcom/facebook/react/modules/intent/IntentModule;"

private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

/** Feature IDs matching `LocketPatchFeature.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchFeatureId {
    const val BACKGROUND_BLUR = "background_blur"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val FAST_CAMERA = "fast_camera"
    const val REMOVE_WATERMARKS = "remove_watermarks"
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
    const val GHOST_MODE = "ghost_mode"
    const val CHAT_GHOST_MODE = "chat_ghost_mode"
    const val UNSEND_DELETE = "unsend_delete"
    const val COPY_TEXT = "copy_text"
    const val FULL_RES_AVATAR_SAVE = "full_res_avatar_save"
    const val UNLOCK_CATCH_UP = "unlock_catch_up"
    const val CUSTOM_QUICK_REACTIONS = "custom_quick_reactions"
    const val ACCOUNT_EXPORT_LINK = "account_export_link"
    const val REMOVE_ADS = "remove_ads"
    const val HIDE_UPSELLS = "hide_upsells"
    const val BYPASS_UPDATES = "bypass_updates"
    const val DISABLE_TRACKING = "disable_tracking"
    const val FIX_HISTORY_REACTIONS = "fix_history_reactions"
    const val EXACT_TIMESTAMPS = "exact_timestamps"
    const val REMOTE_CONFIG_EXPLORER = "remote_config_explorer"
    const val WIDGET_CONTROL = "widget_control"
    const val STREAK_NUDGE_SILENCER = "streak_nudge_silencer"
    const val MICROPHONE_AUDIO = "microphone_audio"
    const val SHOW_USERNAMES = "show_usernames"
    const val EXTRA_CAPTION_PRESETS = "extra_caption_presets"
    const val UPLOAD_SIZE_DEBUG = "upload_size_debug"
    const val CAMERA_ROLL_HOME_PREVIEW = "camera_roll_home_preview"
    const val FLASHLIST_GALLERY = "flashlist_gallery"
    const val HIDE_HISTORY_FRIEND_CARD = "hide_history_friend_card"
    const val HIDE_ROLLCALL_BANNERS = "hide_rollcall_banners"
    const val CAMERA_ORIENTATION_ROTATION = "camera_orientation_rotation"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val CAMERA_BRIGHTNESS_BOOST = "camera_brightness_boost"
    const val CUSTOM_APP_NAME = "custom_app_name"
    const val FIX_WEATHER_LOCATION_OVERLAYS = "fix_weather_location_overlays"
    const val IOS_SMOOTH_HISTORY_BOOST = "ios_smooth_history_boost"
    const val LIVE_CAMERA_FILTERS = "live_camera_filters"
    const val RETRO_DATE_STAMP = "retro_date_stamp"
    const val NO_CROP_GALLERY_FIT = "no_crop_gallery_fit"
    const val MONTHLY_REWIND_247 = "monthly_rewind_247"
    const val VIETNAMESE_CAPTION_PRESETS = "vietnamese_caption_presets"
    const val DEFAULT_START_TAB = "default_start_tab"
    const val SELFIE_SCREEN_FLASH = "selfie_screen_flash"
    const val ALWAYS_ON_TORCH = "always_on_torch"
    const val BULK_SAVE_MOMENTS = "bulk_save_moments"
    const val VIDEO_PLAYBACK_CONTROL = "video_playback_control"
    const val APP_CHAT_LOCK = "app_chat_lock"
    const val LOCAL_FRIEND_MUTE = "local_friend_mute"
    const val FRIEND_NOTIF_MUTE = "friend_notif_mute"
    const val CHAT_EXPORT = "chat_export"
    const val CAP_CAMERA_PHOTO_RESOLUTION = "cap_camera_photo_resolution"
    const val FASTER_PHOTO_FALLBACK = "faster_photo_fallback"
    const val AUTO_SAVE_SENT_MOMENTS = "auto_save_sent_moments"
    const val FORCE_JPEG_UPLOADS = "force_jpeg_uploads"
    const val NOTIFICATION_PRIVACY_SHIELD = "notification_privacy_shield"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val RECENTS_PRIVACY_SHIELD = "recents_privacy_shield"
    const val CLEAN_MINIMAL_WIDGET = "clean_minimal_widget"
    const val VIDEO_FILTERS_AND_STAMP = "video_filters_and_stamp"
    const val APP_ICON_STUDIO = "app_icon_studio"
    const val AMOLED_BACKDROP_THEME = "amoled_backdrop_theme"
    const val WEATHER_LOCATION_SPOOFER = "weather_location_spoofer"
    const val CAMERA_EXPOSURE_FOCUS = "camera_exposure_focus"
    const val PRO_CAMERA_STUDIO = "pro_camera_studio"
    const val AUTO_SAVE_VIP_MOMENTS = "auto_save_vip_moments"
    const val LOCKET_WRAPPED_STATS = "locket_wrapped_stats"
    const val CUSTOM_LUT_3D_STUDIO = "custom_lut_3d_studio"
    const val EXIF_WATERMARK_SIGNATURE = "exif_watermark_signature"
    const val LOCAL_DRAFTS_VAULT = "local_drafts_vault"
    const val DOODLE_BLUR_EDITOR = "doodle_blur_editor"
    const val MEMORIES_CALENDAR_FAVORITES = "memories_calendar_favorites"
    const val VIP_WIDGET_STUDIO = "vip_widget_studio"
    const val CAMERA_GESTURES_REMOTE = "camera_gestures_remote"
    const val USERNAME_LOOKUP_BYPASS = "username_lookup_bypass"
    const val SHOW_EMAIL_LOGIN = "show_email_login"
    const val CUSTOM_APP_FONT = "custom_app_font"
    const val CUSTOM_GOLD_COLOR = "custom_gold_color"
    const val PRIVACY_EXIF_SCRUBBER = "privacy_exif_scrubber"
    const val ALWAYS_SHOW_ZOOM_BUTTON = "always_show_zoom_button"
    const val DISABLE_PLAY_STORE_UPDATES = "disable_play_store_updates"
    const val INTERACTIVE_ZOOM_PICKER = "interactive_zoom_picker"
    const val NIGHT_BOOST_OPTICAL_PRO = "night_boost_optical_pro"
    const val VIRTUAL_HORIZON_HUD = "virtual_horizon_hud"
    const val POLL_STREAK_ZODIAC_CAPTIONS = "poll_streak_zodiac_captions"
    const val DUAL_CAMERA_PIP = "dual_camera_pip"
    const val STORY_CARD_STUDIO = "story_card_studio"
    const val QUICK_TILE_SHORTCUTS = "quick_tile_shortcuts"
    const val CAPTION_TEMPLATES_STUDIO = "caption_templates_studio"
    const val UNLOCK_GROUPS_ROLLCALL = "unlock_groups_rollcall"
    const val GRANULAR_CAPTION_FILTERS = "granular_caption_filters"
    const val MUSIC_CAPTION_SPOOFER = "music_caption_spoofer"
    const val ZODIAC_SEASON_SPOOFER = "zodiac_season_spoofer"
    const val CELEBRITY_STAR_BADGE = "celebrity_star_badge"
    const val HISTORY_CACHE_AND_EVENTS = "history_cache_and_events"
    const val LIVE_DYNAMIC_BADGES = "live_dynamic_badges"
    const val HALF_FRAME_DIPTYCH = "half_frame_diptych"
    const val CINEMA_FILM_FX = "cinema_film_fx"
    const val MECHANICAL_SHUTTER_SOUND = "mechanical_shutter_sound"
    const val GHOST_FRIENDS_RADAR = "ghost_friends_radar"
    const val PANIC_PRIVACY_SHIELD = "panic_privacy_shield"
    const val VIDEO_SPEED_AND_MUTE = "video_speed_and_mute"
    const val BURST_PHOTOBOOTH_LIVE = "burst_photobooth_live"
    const val NATIVE_UX_POLISH_PACK = "native_ux_polish_pack"
    const val PRO_COLOR_TONE_STUDIO = "pro_color_tone_studio"
    const val TEXT_STATUS_STUDIO = "text_status_studio"
    const val OPTICAL_LENS_FX = "optical_lens_fx"
    const val STICKER_OVERLAY_EDITOR = "sticker_overlay_editor"
    const val BOOMERANG_SLIDESHOW = "boomerang_slideshow"
    const val VIDEO_BGM_VOICE_FX = "video_bgm_voice_fx"
    const val SCHEDULED_LOCKET_QUEUE = "scheduled_locket_queue"
    const val MOMENT_SEARCH_VAULT = "moment_search_vault"
    const val WIDGET_PRO_ENCRYPTED_BACKUP = "widget_pro_encrypted_backup"
    const val KEEP_REACTION_ANIMATIONS = "keep_reaction_animations"
    const val KEEP_HOLIDAY_CAPTIONS = "keep_holiday_captions"
    const val WIDGET_BATTERY_THROTTLE = "widget_battery_throttle"
    const val OFFLINE_CAPTION_MUSIC_HISTORY = "offline_caption_music_history"
    const val HIGH_CONTRAST_CAMERA_HUD = "high_contrast_camera_hud"
    const val GALLERY_PHOTO_UPLOAD = "gallery_photo_upload"
    const val UNLOCK_LOCKET_GOLD = "unlock_locket_gold"
    const val KEEP_DELETED_LOCKETS = "keep_deleted_lockets"
    const val KEEP_UNSENT_MESSAGES = "keep_unsent_messages"
    const val UNSEND_ANY_MESSAGE = "unsend_any_message"
    const val SCREENSHOT_PRIVACY_UNBLOCK = "screenshot_privacy_unblock"
    const val BYPASS_PLAY_INTEGRITY = "bypass_play_integrity"
    const val BYPASS_SSL_PINNING = "bypass_ssl_pinning"
    const val SYNCED_LYRICS_PHOTO_CARD = "synced_lyrics_photo_card"
    const val GALLERY_VIDEO_COMPRESSOR = "gallery_video_compressor"
    const val AUTO_APPLY_APEX_FX = "auto_apply_apex_fx"
    const val LIVE_FOCUS_PEAKING = "live_focus_peaking"
    const val CINEMA_ASPECT_MASKS = "cinema_aspect_masks"
    const val KELVIN_WHITE_BALANCE = "kelvin_white_balance"
    const val ORGANIC_FILM_GRAIN = "organic_film_grain"
    const val OPTICAL_VIGNETTE_GLOW = "optical_vignette_glow"
    const val WARM_RING_LIGHT_FILL = "warm_ring_light_fill"
    const val ONE_HANDED_SHUTTER_SHIFT = "one_handed_shutter_shift"
    const val VIP_QUICK_REACT_MACROS = "vip_quick_react_macros"
    const val CLOSE_FRIENDS_FEED_FILTER = "close_friends_feed_filter"
    const val BIRTHDAY_COUNTDOWN_RIBBON = "birthday_countdown_ribbon"
    const val FRIEND_NICKNAME_ALIASES = "friend_nickname_aliases"
    const val CAPTION_BILINGUAL_TRANSLATOR = "caption_bilingual_translator"
    const val MOOD_AURA_RING_OVERLAYS = "mood_aura_ring_overlays"
    const val DAILY_PHOTO_PROMPT_SPARK = "daily_photo_prompt_spark"
    const val SOCIAL_STORY_CROSS_SHARE = "social_story_cross_share"
    const val WIDGET_CLOCK_WEATHER_HUD = "widget_clock_weather_hud"
    const val WIDGET_CUSTOM_CORNER_RADIUS = "widget_custom_corner_radius"
    const val WIDGET_AMOLED_NIGHT_DIMMER = "widget_amoled_night_dimmer"
    const val WIDGET_CUSTOM_FRAME_UPLOADER = "widget_custom_frame_uploader"
    const val WIDGET_NIGHT_BATTERY_GUARD = "widget_night_battery_guard"
    const val WIDGET_FRIEND_BORDER_PALETTE = "widget_friend_border_palette"
    const val PRIVATE_ONLY_ME_POSTING = "private_only_me_posting"
    const val QUIET_HOURS_DND_SCHEDULER = "quiet_hours_dnd_scheduler"
    const val CUSTOM_EXIF_MODEL_SIGNATURE = "custom_exif_model_signature"
    const val WIFI_ONLY_HD_UPLOAD_GUARD = "wifi_only_hd_upload_guard"
    const val THERMAL_VIDEO_BITRATE_SHIELD = "thermal_video_bitrate_shield"
    const val POCKET_SHUTTER_TOUCH_LOCK = "pocket_shutter_touch_lock"
    const val PIN_FAVORITE_MOMENTS_TOP = "pin_favorite_moments_top"
    const val HISTORY_INSTANT_DATE_JUMPER = "history_instant_date_jumper"
    const val PER_FRIEND_FOLDER_ORGANIZER = "per_friend_folder_organizer"
    const val MONTHLY_ARCHIVE_EXPORTER = "monthly_archive_exporter"
    const val SMART_STORAGE_AUTO_CLEANER = "smart_storage_auto_cleaner"
    const val MULTI_WINDOW_SUPPORT = "multi_window_support"
    const val MOTION_PHOTO_VIDEO_EXTRACTOR = "motion_photo_video_extractor"
    const val CAMERA_ROLL_VIDEO_UPLOAD = "camera_roll_video_upload"
    const val SETTINGS_PRIVACY_MASKER = "settings_privacy_masker"
    const val CAMERA_FILM_STYLES = "camera_film_styles"
    const val STREAK_COUNTER_SPOOFER = "streak_counter_spoofer"
    const val MOMENT_TIME_SPOOFER = "moment_time_spoofer"
    const val COVER_SCREEN_COMPACT_LAYOUT = "cover_screen_compact_layout"
    const val PORTRAIT_SKIN_GLOW = "portrait_skin_glow"
    const val GRADIENT_CAPTION_STUDIO = "gradient_caption_studio"
    const val SEND_CIRCLES_PRESETS = "send_circles_presets"
    const val SMART_CAPTION_CHIPS = "smart_caption_chips"
    const val ON_THIS_DAY_MEMORIES = "on_this_day_memories"
}

/** Option IDs matching `LocketPatchOption.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchOptionId {
    const val HQ_IMAGE_SIZE_PX = "hq_image_size_px"
    const val HQ_IMAGE_QUALITY_PCT = "hq_image_quality_pct"
    const val HQ_VIDEO_RESOLUTION_PX = "hq_video_resolution_px"
    const val HQ_MAX_RECORDING_SEC = "hq_max_recording_sec"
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
    const val VOLUME_KEY_ACTION = "volume_key_action"
    const val CAMERA_SELF_TIMER_SEC = "camera_self_timer_sec"
    const val TIMER_QUICK_TOGGLE = "timer_quick_toggle"
    const val SILENCE_DAILY_STREAK_REMINDERS = "silence_daily_streak_reminders"
    const val SILENCE_ROLLCALL_PROMPTS = "silence_rollcall_prompts"
    const val HIDE_STREAK_COUNTERS_UI = "hide_streak_counters_ui"
    const val WIDGET_STEALTH_OPEN = "widget_stealth_open"
    const val CAMERA_FILTER_PRESET = "camera_filter_preset"
    const val FILTER_QUICK_TOGGLE = "filter_quick_toggle"
    const val DATE_STAMP_STYLE = "date_stamp_style"
    const val NO_CROP_FIT_STYLE = "no_crop_fit_style"
    const val APP_LOCK_SCOPE = "app_lock_scope"
    const val APP_LOCK_TIMEOUT_SEC = "app_lock_timeout_sec"
    const val DEFAULT_START_TAB_TARGET = "default_start_tab_target"
    const val SELFIE_FLASH_TONE = "selfie_flash_tone"
    const val SELFIE_FLASH_BRIGHTNESS_PCT = "selfie_flash_brightness_pct"
    const val SELFIE_FLASH_PEAK_BRIGHTNESS = "selfie_flash_peak_brightness"
    const val SELFIE_FLASH_SETTLE_MS = "selfie_flash_settle_ms"
    const val TORCH_HOLD_DELAY_MS = "torch_hold_delay_ms"
    const val TORCH_AUTO_OFF_AFTER_CAPTURE = "torch_auto_off_after_capture"
    const val FRIEND_MUTE_ALLOW_DMS = "friend_mute_allow_dms"
    const val CHAT_EXPORT_FORMAT = "chat_export_format"
    const val VIDEO_AUTOPLAY_MODE = "video_autoplay_mode"
    const val VIDEO_START_MUTED = "video_start_muted"
    const val CAMERA_JPEG_QUALITY_PCT = "camera_jpeg_quality_pct"
    const val AUTO_SAVE_SENT_SCOPE = "auto_save_sent_scope"
    const val HQ_VIDEO_BITRATE_KBPS = "hq_video_bitrate_kbps"
    const val CAMERA_FILTER_INTENSITY_PCT = "camera_filter_intensity_pct"
    const val CAMERA_FILM_EFFECT = "camera_film_effect"
    const val DATE_STAMP_POSITION = "date_stamp_position"
    const val DATE_STAMP_COLOR = "date_stamp_color"
    const val NOTIF_PRIVACY_MODE = "notif_privacy_mode"
    const val NOTIF_PRIVACY_TEXT = "notif_privacy_text"
    const val DISPLAY_REFRESH_MODE = "display_refresh_mode"
    const val WIDGET_HIDE_CAPTIONS = "widget_hide_captions"
    const val WIDGET_HIDE_SENDER_AVATAR = "widget_hide_sender_avatar"
    const val WIDGET_HIDE_BADGES = "widget_hide_badges"
    const val WIDGET_HIDE_FRAME = "widget_hide_frame"
    const val VIDEO_FILTER_SYNC = "video_filter_sync"
    const val VIDEO_DATE_STAMP_SYNC = "video_date_stamp_sync"
    const val VIDEO_NO_CROP_FIT = "video_no_crop_fit"
    const val BACKDROP_THEME_PRESET = "backdrop_theme_preset"
    const val BACKDROP_SURFACE_STYLE = "backdrop_surface_style"
    const val SPOOF_WEATHER_ENABLED = "spoof_weather_enabled"
    const val SPOOF_WEATHER_TEMP_C = "spoof_weather_temp_c"
    const val SPOOF_WEATHER_CONDITION = "spoof_weather_condition"
    const val SPOOF_WEATHER_DAYLIGHT = "spoof_weather_daylight"
    const val SPOOF_LOCATION_ENABLED = "spoof_location_enabled"
    const val CAMERA_EXPOSURE_EV_TENTHS = "camera_exposure_ev_tenths"
    const val EXPOSURE_QUICK_TOGGLE = "exposure_quick_toggle"
    const val FOCUS_RING_HUD = "focus_ring_hud"
    const val FRONT_CAMERA_FILTER_PRESET = "front_camera_filter_preset"
    const val PRO_MIST_BLOOM = "pro_mist_bloom"
    const val ARCHIVAL_CAMERA_FRAME = "archival_camera_frame"
    const val VIP_AUTO_SAVE_SUBFOLDER = "vip_auto_save_subfolder"
    const val LUT_3D_PRESET = "lut_3d_preset"
    const val LUT_3D_INTENSITY_PCT = "lut_3d_intensity_pct"
    const val EXIF_REAL_DEVICE_META = "exif_real_device_meta"
    const val PHOTO_SIGNATURE_STYLE = "photo_signature_style"
    const val PHOTO_SIGNATURE_POSITION = "photo_signature_position"
    const val DRAFTS_AUTO_ARCHIVE = "drafts_auto_archive"
    const val DRAFTS_MAX_ITEMS = "drafts_max_items"
    const val EDITOR_MOSAIC_BLOCK_PX = "editor_mosaic_block_px"
    const val STREAK_GUARD_ENABLED = "streak_guard_enabled"
    const val STREAK_GUARD_HOUR = "streak_guard_hour"
    const val VIP_WIDGET_MODE = "vip_widget_mode"
    const val VIP_WIDGET_FRAME = "vip_widget_frame"
    const val HEADSET_REMOTE_SHUTTER = "headset_remote_shutter"
    const val SHAKE_GESTURE_ACTION = "shake_gesture_action"
    const val SHAKE_SENSITIVITY = "shake_sensitivity"
    const val CUSTOM_FONT_PRESET = "custom_font_preset"
    const val CUSTOM_FONT_WEIGHT_BOLD = "custom_font_weight_bold"
    const val CUSTOM_FONT_SCALE_PCT = "custom_font_scale_pct"
    const val GOLD_ACCENT_COLOR = "gold_accent_color"
    const val SCRUB_EXIF_CAMERA_MODEL = "scrub_exif_camera_model"
    const val ZOOM_PICKER_STOPS = "zoom_picker_stops"
    const val ZOOM_PICKER_SMOOTH_ANIM = "zoom_picker_smooth_anim"
    const val ZOOM_PICKER_QUICK_TOGGLE = "zoom_picker_quick_toggle"
    const val OPTICAL_LOW_LIGHT_BOOST = "optical_low_light_boost"
    const val OPTICAL_SMOOTH_AUTOFOCUS = "optical_smooth_autofocus"
    const val OPTICAL_DISTORTION_CORRECTION = "optical_distortion_correction"
    const val OPTICAL_TORCH_STRENGTH_PCT = "optical_torch_strength_pct"
    const val HORIZON_LEVEL_VISIBLE = "horizon_level_visible"
    const val HORIZON_LEVEL_HAPTIC = "horizon_level_haptic"
    const val SENSOR_TELEMETRY_HUD = "sensor_telemetry_hud"
    const val CAMERA_DEBUG_OVERLAY_HUD = "camera_debug_overlay_hud"
    const val CAPTION_INCLUDE_POLL = "caption_include_poll"
    const val CAPTION_INCLUDE_STREAK = "caption_include_streak"
    const val CAPTION_INCLUDE_STAR_SIGN = "caption_include_star_sign"
    const val DUAL_CAM_CORNER = "dual_cam_corner"
    const val DUAL_CAM_BORDER_STYLE = "dual_cam_border_style"
    const val DUAL_CAM_PIP_SCALE_PCT = "dual_cam_pip_scale_pct"
    const val DUAL_CAM_SWAP_MAIN_PIP = "dual_cam_swap_main_pip"
    const val STORY_CARD_THEME = "story_card_theme"
    const val GROUPS_USER_LIMIT_CAP = "groups_user_limit_cap"
    const val CAPTION_SHOW_MUSIC = "caption_show_music"
    const val CAPTION_SHOW_WEATHER = "caption_show_weather"
    const val CAPTION_SHOW_LOCATION = "caption_show_location"
    const val CAPTION_SHOW_REVIEW = "caption_show_review"
    const val CAPTION_SHOW_TIME = "caption_show_time"
    const val CAPTION_SHOW_DECORATIVE = "caption_show_decorative"
    const val MUSIC_SPOOF_PROVIDER = "music_spoof_provider"
    const val ZODIAC_OVERRIDE_SIGN = "zodiac_override_sign"
    const val JOURNAL_CACHED_MONTHS = "journal_cached_months"
    const val CLIENT_MAX_FRIENDS_CAP = "client_max_friends_cap"
    const val BADGE_SHOW_BATTERY = "badge_show_battery"
    const val BADGE_SHOW_LOVE_DAYS = "badge_show_love_days"
    const val BADGE_SHOW_MINI_MUSIC = "badge_show_mini_music"
    const val BADGE_POSITION = "badge_position"
    const val HALF_FRAME_STYLE = "half_frame_style"
    const val HALF_FRAME_SWAP_SIDES = "half_frame_swap_sides"
    const val CINEMA_FX_PRESET = "cinema_fx_preset"
    const val CINEMA_FX_INTENSITY_PCT = "cinema_fx_intensity_pct"
    const val SHUTTER_SOUND_PROFILE = "shutter_sound_profile"
    const val SHUTTER_SOUND_VOLUME_PCT = "shutter_sound_volume_pct"
    const val GHOST_RADAR_INACTIVE_DAYS = "ghost_radar_inactive_days"
    const val PANIC_SHIELD_STYLE = "panic_shield_style"
    const val PANIC_SHAKE_TRIGGER = "panic_shake_trigger"
    const val PANIC_REQUIRE_BIOMETRIC = "panic_require_biometric"
    const val VIDEO_PLAYBACK_SPEED = "video_playback_speed"
    const val VIDEO_MUTE_EXPORT_AUDIO = "video_mute_export_audio"
    const val BURST_PHOTOBOOTH_LAYOUT = "burst_photobooth_layout"
    const val BURST_PHOTOBOOTH_THEME = "burst_photobooth_theme"
    const val UX_HIDE_QR_TOOLTIPS = "ux_hide_qr_tooltips"
    const val UX_USERNAME_SUGGESTIONS = "ux_username_suggestions"
    const val UX_FESTIVE_HORSE_ICON = "ux_festive_horse_icon"
    const val TONE_TEMP_SHIFT = "tone_temp_shift"
    const val TONE_CONTRAST_SHIFT = "tone_contrast_shift"
    const val TONE_SATURATION_SHIFT = "tone_saturation_shift"
    const val TONE_FADE_PCT = "tone_fade_pct"
    const val TONE_LIVE_LUT_PREVIEW = "tone_live_lut_preview"
    const val TEXT_STATUS_THEME = "text_status_theme"
    const val TEXT_STATUS_STAMP_CLOCK = "text_status_stamp_clock"
    const val LENS_FX_MODE = "lens_fx_mode"
    const val LENS_FX_STRENGTH_PCT = "lens_fx_strength_pct"
    const val REEL_MOTION_STYLE = "reel_motion_style"
    const val REEL_CLIP_DURATION_SEC = "reel_clip_duration_sec"
    const val VIDEO_VOICE_FX_PRESET = "video_voice_fx_preset"
    const val NOW_PLAYING_AUTO_SYNC = "now_playing_auto_sync"
    const val NOW_PLAYING_SYNC_BADGE = "now_playing_sync_badge"
    const val SCHEDULE_AUTO_COPY_CAPTION = "schedule_auto_copy_caption"
    const val WIDGET_TAP_SHUFFLE = "widget_tap_shuffle"
    const val WIDGET_PRIVACY_BLUR = "widget_privacy_blur"
    const val WIDGET_BLUR_STRENGTH = "widget_blur_strength"
    const val SWAP_FLASH_TO_GALLERY = "swap_flash_to_gallery"
    const val GALLERY_UPLOAD_AUTO_SHUTTER = "gallery_upload_auto_shutter"
}

internal val mainApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/app/LocketApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal val legacyMainApplicationOnCreateFingerprint = Fingerprint(
    definingClass = LEGACY_MAIN_APPLICATION_CLASS,
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnCreateFingerprint = Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal val legacyMainActivityOnCreateFingerprint = Fingerprint(
    definingClass = LEGACY_MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal val mainActivityOnResumeFingerprint = Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal val legacyMainActivityOnResumeFingerprint = Fingerprint(
    definingClass = LEGACY_MAIN_ACTIVITY_CLASS,
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal val legacyMainActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = LEGACY_MAIN_ACTIVITY_CLASS,
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

/** Resolves `Application.onCreate()` across Native 2.2.3+ (`LocketApplication`) and legacy RN (`MainApplication`). */
internal fun resolveMainApplicationOnCreateMethod(): MutableMethod =
    mainApplicationOnCreateFingerprint.methodOrNull
        ?: legacyMainApplicationOnCreateFingerprint.method

/** Resolves host `MainActivity` across Native 2.2.3+ (`com.locket.app.MainActivity`) and legacy RN (`com.locket.Locket.MainActivity`). */
internal fun resolveMainActivityClass(): MutableClass =
    runCatching { mutableClassDefBy(MAIN_ACTIVITY_CLASS) }.getOrNull()
        ?: mutableClassDefBy(LEGACY_MAIN_ACTIVITY_CLASS)

/** Resolves `MainActivity.onCreate(Bundle)` across Native 2.2.3+ and legacy RN builds. */
internal fun resolveMainActivityOnCreateMethod(): MutableMethod =
    mainActivityOnCreateFingerprint.methodOrNull
        ?: legacyMainActivityOnCreateFingerprint.method

/** Resolves `MainActivity.onResume()` across Native 2.2.3+ and legacy RN builds. */
internal fun resolveMainActivityOnResumeMethod(): MutableMethod =
    mainActivityOnResumeFingerprint.methodOrNull
        ?: legacyMainActivityOnResumeFingerprint.method

/** Resolves `MainActivity.onNewIntent(Intent)` when declared on Native 2.2.3+ or legacy RN builds. */
internal fun resolveMainActivityOnNewIntentMethodOrNull(): MutableMethod? =
    mainActivityOnNewIntentFingerprint.methodOrNull
        ?: legacyMainActivityOnNewIntentFingerprint.methodOrNull

internal val rnfbConfigGetConstantsFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/config/ReactNativeFirebaseConfigModule;",
    name = "getConstants",
    parameters = emptyList(),
    returnType = "Ljava/util/Map;",
)

internal fun MutableMethod.parameterWordCount(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p ->
        val s = p.toString()
        if (s == "J" || s == "D") 2 else 1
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
 * Replaces the instruction at [index] with [singleSmaliInstruction] (preserving all incoming
 * branch labels and try-block boundaries attached to `instructions[index]`) and re-inserts
 * [displacedSmali] immediately afterward at `index + 1`.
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

private val RN_ONLY_FEATURES_REQUIRING_BUNDLE = setOf(
    PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW,
    PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION,
    PatchFeatureId.DEFAULT_BACK_CAMERA,
    PatchFeatureId.FASTER_PHOTO_FALLBACK,
    PatchFeatureId.FIX_HISTORY_REACTIONS,
    PatchFeatureId.FLASHLIST_GALLERY,
    PatchFeatureId.NATIVE_UX_POLISH_PACK,
    PatchFeatureId.PREVENT_DOUBLE_SHUTTER,
    PatchFeatureId.SMOOTH_CAMERA_RENDER,
    PatchFeatureId.EXACT_TIMESTAMPS,
)

/** Registers [featureId] as applied in `MainApplication.onCreate` using the unified `markApplied(String)` hook. */
internal fun markFeatureAppliedInMainApplication(featureId: String) {
    if (featureId in RN_ONLY_FEATURES_REQUIRING_BUNDLE && !LocketBundleSession.hasBundle()) {
        return
    }
    val method = resolveMainApplicationOnCreateMethod()
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for markApplied(\"$featureId\").")
    }
    method.addInstructions(
        method.indexAfterSuperCall("onCreate"),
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
    val method = resolveMainApplicationOnCreateMethod()
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for applyPatchDefault(\"$optionId\").")
    }
    val escaped = escapeSmaliString("$optionId=$value")
    method.addInstructions(
        method.indexAfterSuperCall("onCreate"),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records a public Morphe suite option override immediately before `LocketPatchesSettings.init(Context)`
 * in `MainApplication.onCreate`, guaranteeing it overrides defaults set by internal `dependsOn(...)` patches.
 */
internal fun applySuitePatchDefaultInMainApplication(optionId: String, value: String) {
    val method = resolveMainApplicationOnCreateMethod()
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for applySuitePatchDefault(\"$optionId\").")
    }
    val initIdx = method.instructions.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PATCHES_SETTINGS_CLASS && ref.name == "init"
    }
    val insertIdx = if (initIdx >= 0) initIdx else method.indexAfterSuperCall("onCreate")
    val escaped = escapeSmaliString("$optionId=$value")
    method.addInstructions(
        insertIdx,
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/** Records user-configured Morphe custom Vietnamese caption cards into `LocketCaptionPresets`. */
internal fun setPatchCustomPresetsInMainApplication(spec: String) {
    if (spec.isBlank()) return
    val method = resolveMainApplicationOnCreateMethod()
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for setPatchCustomPresets.")
    }
    val escaped = escapeSmaliString(spec.trim())
    method.addInstructions(
        method.indexAfterSuperCall("onCreate"),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_CAPTION_PRESETS_CLASS->setPatchCustomPresets(Ljava/lang/String;)V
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
 * Guards a void Dalvik method behind `LocketPatchesSettings.isActive(featureId)` when a spare
 * local register `v0` is available, falling back to unconditional early return otherwise.
 */
internal fun MutableMethod.guardVoidEarly(featureId: String) {
    if (localRegisterCount() < 1) {
        returnEarly()
        return
    }
    addInstructions(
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
    if (localRegisterCount() < 1) {
        returnEarly(returnValue)
        return
    }
    val literal = if (returnValue) "0x1" else "0x0"
    addInstructions(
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

/** Guards an object-returning Dalvik method behind `LocketPatchesSettings.isActive(featureId)`, returning a static field or `Collections.emptyList()`. */
internal fun MutableMethod.guardObjectReturnStaticOrEmptyList(
    featureId: String,
    staticFieldDescriptor: String?,
) {
    if (localRegisterCount() < 1) {
        return
    }
    val loadExpr = if (staticFieldDescriptor != null) {
        "sget-object v0, $staticFieldDescriptor"
    } else {
        "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\nmove-result-object v0"
    }
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock_obj
            $loadExpr
            return-object v0
            :cond_stock_obj
        """.trimIndent(),
    )
}

/**
 * Guards every site consuming [needle] inside an object-returning Dalvik method behind
 * `LocketPatchesSettings.isActive(featureId)`, returning [staticFieldDescriptor] or
 * `Collections.emptyList()` without touching sibling `switch` branches in R8-merged lambdas.
 *
 * Handles both:
 * 1. Inline `const-string` inside a `switch` case (e.g. `mo1.invoke` case 5): guards right before
 *    the `const-string` using its destination register as scratch.
 * 2. D8/R8-hoisted `const-string` placed BEFORE `packed-switch`/`sparse-switch` when two cases
 *    share the same SQL literal (e.g. `ig6.invoke` cases 15 & 16): resolves every post-switch
 *    1-arg `(Ljava/lang/String;)` invoke consuming that register and guards right before each call,
 *    reloading `const-string` on the fallthrough path so sibling switch cases stay 100% untouched.
 */
internal fun MutableMethod.guardObjectReturnAtStringMatch(
    featureId: String,
    needle: String,
    staticFieldDescriptor: String?,
): Int {
    val insns = implementation?.instructions?.toList() ?: return 0
    val firstSwitchIdx = insns.indexOfFirst {
        it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH
    }
    val stringIndices = insns.indices.filter { idx ->
        val insn = insns[idx]
        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == needle
    }
    if (stringIndices.isEmpty()) {
        return 0
    }

    // Pairs of (insertIndex, scratchRegister, reloadNeedleOnFallthrough)
    val sites = mutableListOf<Triple<Int, Int, Boolean>>()
    for (strIdx in stringIndices) {
        val strReg = (insns[strIdx] as? OneRegisterInstruction)?.registerA ?: continue
        if (strReg !in 0..255) {
            continue
        }
        if (firstSwitchIdx >= 0 && strIdx < firstSwitchIdx) {
            // D8/R8 hoisted the shared SQL string before the switch dispatcher: guard each post-switch
            // call site that passes `strReg` as its single String argument (e.g. SQLiteConnection.prepare(String)).
            var regReassignedInCase = false
            for (i in (firstSwitchIdx + 1) until insns.size) {
                val insn = insns[i]
                if (insn.opcode == Opcode.RETURN_OBJECT ||
                    insn.opcode == Opcode.RETURN_VOID ||
                    insn.opcode == Opcode.RETURN ||
                    insn.opcode == Opcode.RETURN_WIDE ||
                    insn.opcode == Opcode.THROW ||
                    insn.opcode == Opcode.GOTO ||
                    insn.opcode == Opcode.GOTO_16 ||
                    insn.opcode == Opcode.GOTO_32
                ) {
                    regReassignedInCase = false
                    continue
                }
                val isInvoke = insn.opcode == Opcode.INVOKE_INTERFACE ||
                    insn.opcode == Opcode.INVOKE_VIRTUAL ||
                    insn.opcode == Opcode.INVOKE_INTERFACE_RANGE ||
                    insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                if (isInvoke && !regReassignedInCase) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/String;"
                    ) {
                        val argReg = when (insn) {
                            is FiveRegisterInstruction -> if (insn.registerCount >= 2) insn.registerD else -1
                            is RegisterRangeInstruction -> if (insn.registerCount >= 2) insn.startRegister + 1 else -1
                            else -> -1
                        }
                        if (argReg == strReg) {
                            sites.add(Triple(i, strReg, true))
                            continue
                        }
                    }
                }
                if (insn is OneRegisterInstruction && insn.registerA == strReg && insn.opcode.setsRegister()) {
                    regReassignedInCase = true
                }
            }
        } else {
            sites.add(Triple(strIdx, strReg, false))
        }
    }

    if (sites.isEmpty()) {
        return 0
    }

    var guarded = 0
    for ((idx, reg, reloadNeedle) in sites.sortedByDescending { it.first }) {
        val regName = smaliRegisterName(reg)
        val label = ":cond_stock_str_$idx"
        val loadExpr = if (staticFieldDescriptor != null) {
            "sget-object $regName, $staticFieldDescriptor"
        } else {
            "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\nmove-result-object $regName"
        }
        val escapedNeedle = needle.replace("\\", "\\\\").replace("\"", "\\\"")
        val reloadExpr = if (reloadNeedle) "\nconst-string $regName, \"$escapedNeedle\"" else ""
        addInstructions(
            idx,
            """
                const-string $regName, "$featureId"
                invoke-static/range {$regName .. $regName}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                move-result $regName
                if-eqz $regName, $label
                $loadExpr
                return-object $regName
                $label$reloadExpr
            """.trimIndent(),
        )
        guarded++
    }
    return guarded
}

/** Guards an array-returning Dalvik method to return a zero-length [arrayType] when [featureId] is active. */
internal fun MutableMethod.guardEmptyArrayReturnEarly(featureId: String, arrayType: String) {
    if (localRegisterCount() < 1) {
        throw PatchException(
            "Method $definingClass->$name needs >= 1 local register for guardEmptyArrayReturnEarly.",
        )
    }
    addInstructions(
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
    val impl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val totalRegs = impl.registerCount
    val inWords = parameterWordCount()
    require(inWords >= 1) { "Method $definingClass->$name has no trailing Promise parameter." }
    val localRegs = (totalRegs - inWords).coerceAtLeast(0)
    val promiseParamIdx = inWords - 1
    val promiseRawReg = totalRegs - 1
    val booleanField = if (resolvedValue) "TRUE" else "FALSE"

    val smali = when {
        localRegs >= 2 -> """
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
        localRegs == 1 && promiseRawReg <= 15 -> """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            sget-object v0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, v0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
        promiseParamIdx > 0 && promiseRawReg <= 15 -> """
            sget-object p0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, p0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
        """.trimIndent()
        else -> throw PatchException(
            "Method $definingClass->$name needs >= 2 locals or promiseReg <= 15 " +
                "(totalRegs=$totalRegs, inWords=$inWords).",
        )
    }
    addInstructions(0, smali)
}

/** Guards an object-returning Dalvik method to return `null` when [featureId] is active. */
internal fun MutableMethod.guardNullReturnEarly(featureId: String) {
    if (localRegisterCount() < 1) {
        returnEarly(null)
        return
    }
    addInstructions(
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
    if (localRegisterCount() < 1) {
        addInstructions(0, "return-object $argReg")
        return
    }
    addInstructions(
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
 * Safe to invoke from both `cameraGridOverlayPatch` and `volumeZoomAndTimerPatch`.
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
        val returnIndices = createMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .reversed()
        if (returnIndices.isEmpty()) {
            throw PatchException("Expected return-object in $PREVIEW_VIEW_MANAGER_CLASS->createViewInstance.")
        }
        for (retIdx in returnIndices) {
            val reg = (createMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in createViewInstance.")
            val regName = createMethod.smaliRegisterName(reg)
            createMethod.addInstructions(
                retIdx,
                "invoke-static {$regName}, $LOCKET_GRID_DRAWABLE_CLASS->attach($androidViewType)V",
            )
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
            "invoke-static {p1}, $LOCKET_GRID_DRAWABLE_CLASS->detach($androidViewType)V",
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
            throw PatchException("${mainActivity.type}->dispatchTouchEvent needs >= 1 local register.")
        }
        existing.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
                invoke-static {p0, p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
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
        mainActivity.type,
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

private val hybridPreviewViewInitFingerprint = Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("context", "getMeteringPointFactory(...)"),
)

/**
 * Idempotently hooks Locket's native photo save & gallery crop pipeline:
 * 1. Nitro Image `saveToFile(Bitmap, String, ImageFormat, int)` -> bakes Live Camera Filter & Retro
 *    Date Stamp on camera snapshots and records the temp filename so downstream `ImageManipulator`
 *    never double-applies them.
 * 2. `ImageManipulatorModule` `(Uri) -> ImageManipulatorContext` -> tracks whether the incoming URI
 *    is an already-processed camera snapshot or a fresh Gallery import.
 * 3. `ImageManipulator` `CropTransformer.transform(Bitmap)` -> intercepts non-square gallery square-
 *    crops for No-Crop Blur Fit / Polaroid, and applies Live Camera Filter & Retro Date Stamp once
 *    to cropped gallery Moments (never touching Profile Pics, Group Photos, or Rollcall).
 */
internal fun ensurePhotoPipelineHooked() {
    // 1. Nitro Image saveToFile (RN builds); fall back structurally to Native 2.4.1+ JPEG Bitmap.compress sites.
    val saveMethod = nitroImageSaveToFileFingerprint.methodOrNull
    if (saveMethod == null) {
        ensureNative241PhotoPipelineHooked()
        return
    }
    if (!AccessFlags.STATIC.isSet(saveMethod.accessFlags)) {
        throw PatchException(
            "Expected static Nitro Image saveToFile method, got ${saveMethod.definingClass}->${saveMethod.name}.",
        )
    }
    val saveHooked = saveMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "processCameraSnapshot"
    }
    if (!saveHooked) {
        saveMethod.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $LOCKET_PHOTO_PROCESSOR_CLASS->processCameraSnapshot(Landroid/graphics/Bitmap;Ljava/lang/String;)Landroid/graphics/Bitmap;
                move-result-object p0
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
        loadUriMethod.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $LOCKET_PHOTO_PROCESSOR_CLASS->recordManipulatorSourceUri(Landroid/net/Uri;)V",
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

        // Tail hook first (before return-object) so instruction indices stay aligned.
        val returnIndices = cropMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .reversed()
        if (returnIndices.isEmpty()) {
            throw PatchException("Expected return-object in ${cropClass.type}->${cropMethod.name}.")
        }
        for (retIdx in returnIndices) {
            val retReg = (cropMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in CropTransformer.")
            val regName = cropMethod.smaliRegisterName(retReg)
            cropMethod.addInstructions(
                retIdx,
                """
                    invoke-static {$regName}, $LOCKET_PHOTO_PROCESSOR_CLASS->postProcessCroppedMoment(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
                    move-result-object $regName
                """.trimIndent(),
            )
        }

        // Entry hook: read CropRect width/height and allow No-Crop Blur Fit / Polaroid to short-circuit.
        if (cropMethod.localRegisterCount() < 5) {
            throw PatchException("${cropClass.type}->${cropMethod.name} requires >= 5 local registers.")
        }
        cropMethod.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, ${cropClass.type}->${cropRectField.name}:Lexpo/modules/imagemanipulator/CropRect;
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getWidth()D
                move-result-wide v1
                invoke-virtual {v0}, Lexpo/modules/imagemanipulator/CropRect;->getHeight()D
                move-result-wide v3
                invoke-static {p1, v1, v2, v3, v4}, $LOCKET_PHOTO_PROCESSOR_CLASS->interceptCropAndProcess(Landroid/graphics/Bitmap;DD)Landroid/graphics/Bitmap;
                move-result-object v0
                if-eqz v0, :zaxor_stock_crop
                return-object v0
                :zaxor_stock_crop
            """.trimIndent(),
        )
    }
    // Ensure Native 2.4.1+ JPEG Bitmap.compress sites are also structurally hooked when present.
    ensureNative241PhotoPipelineHooked()
}

/**
 * Structural Native 2.4.1+ photo capture hook (zero hardcoded obfuscated names):
 * rewrites app-owned {@code Bitmap.compress(CompressFormat, int, OutputStream)} invocations inside
 * methods referencing {@code Bitmap$CompressFormat;->JPEG} to route through
 * {@code LocketPhotoProcessor.compressNative241CapturedPhoto(...)}, enabling all live photo filters,
 * 3D LUTs, Wave 14 Kelvin WB / 35mm Grain / Vignette / Synced Lyrics / EXIF Signature, and Retro Stamps
 * on Native Jetpack Compose + CameraX builds.
 */
private fun ensureNative241PhotoPipelineHooked() {
    // Also structurally hook Native 2.4.1+ draft image.jpg writer (method referencing "image.jpg" with Function1 param)
    // right before return-object so every captured photo is graded BEFORE the Review screen loads image.jpg!
    val draftClasses = mutableListOf<String>()
    classDefForEach { classDef ->
        val t = classDef.type
        if (t.startsWith("Landroidx/") || t.startsWith("Lcom/google/") || t.startsWith("Lapp/zaxor/")) {
            return@classDefForEach
        }
        val hits = classDef.methods.any { m ->
            val impl = m.implementation ?: return@any false
            impl.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                ref is StringReference && ref.string == "image.jpg"
            }
        }
        if (hits) draftClasses.add(t)
    }
    for (classType in draftClasses) {
        val mutableClass = mutableClassDefBy(classType)
        for (method in mutableClass.methods) {
            val impl = method.implementation ?: continue
            val hasImageJpg = impl.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                ref is StringReference && ref.string == "image.jpg"
            }
            if (!hasImageJpg) continue
            val alreadyHooked = impl.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "gradeLatestNative241DraftImage"
            }
            if (alreadyHooked) continue
            val retIndices = impl.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT || it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .reversed()
            for (retIdx in retIndices) {
                method.addInstructions(
                    retIdx,
                    "invoke-static {}, $LOCKET_PHOTO_PROCESSOR_CLASS->gradeLatestNative241DraftImage()V",
                )
            }
        }
    }

    val candidateClasses = mutableListOf<String>()
    classDefForEach { classDef ->
        val t = classDef.type
        if (t.startsWith("Landroidx/") ||
            t.startsWith("Lcom/google/") ||
            t.startsWith("Lcom/bumptech/") ||
            t.startsWith("Lcoil") ||
            t.startsWith("Lio/coil") ||
            t.startsWith("Lio/sentry/") ||
            t.startsWith("Lapp/zaxor/")
        ) {
            return@classDefForEach
        }
        val matches = classDef.methods.any { m ->
            val impl = m.implementation ?: return@any false
            impl.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference
                ref is MethodReference &&
                    ref.definingClass == "Landroid/graphics/Bitmap;" &&
                    ((ref.name == "compress" && ref.returnType == "Z" && ref.parameterTypes.size == 3) ||
                        (ref.name == "createBitmap" && ref.returnType == "Landroid/graphics/Bitmap;" &&
                            ref.parameterTypes.size == 7 &&
                            ref.parameterTypes[0] == "Landroid/graphics/Bitmap;" &&
                            ref.parameterTypes[5] == "Landroid/graphics/Matrix;"))
            }
        }
        if (matches) {
            candidateClasses.add(t)
        }
    }

    for (classType in candidateClasses) {
        val mutableClass = mutableClassDefBy(classType)
        for (method in mutableClass.methods) {
            val impl = method.implementation ?: continue
            val compressIndices = mutableListOf<Int>()
            val createBitmapIndices = mutableListOf<Int>()
            for ((idx, insn) in impl.instructions.withIndex()) {
                val ref = (insn as? ReferenceInstruction)?.reference
                if (ref is MethodReference && ref.definingClass == "Landroid/graphics/Bitmap;") {
                    if (ref.name == "compress" && ref.returnType == "Z" && ref.parameterTypes.size == 3) {
                        compressIndices.add(idx)
                    } else if (ref.name == "createBitmap" &&
                        ref.returnType == "Landroid/graphics/Bitmap;" &&
                        ref.parameterTypes.size == 7 &&
                        ref.parameterTypes[0] == "Landroid/graphics/Bitmap;" &&
                        ref.parameterTypes[5] == "Landroid/graphics/Matrix;"
                    ) {
                        createBitmapIndices.add(idx)
                    }
                }
            }
            // Rewrite createBitmap(Bitmap, int, int, int, int, Matrix, boolean) -> LocketPhotoProcessor.createNative241CapturedBitmap(...)
            for (idx in createBitmapIndices.asReversed()) {
                val insn = method.instructions[idx]
                if (insn.opcode == Opcode.INVOKE_STATIC_RANGE) {
                    val range = insn as? RegisterRangeInstruction ?: continue
                    if (range.registerCount != 7) continue
                    val start = method.smaliRegisterName(range.startRegister)
                    val end = method.smaliRegisterName(range.startRegister + 6)
                    method.replaceInstruction(
                        idx,
                        "invoke-static/range {$start .. $end}, $LOCKET_PHOTO_PROCESSOR_CLASS->createNative241CapturedBitmap(Landroid/graphics/Bitmap;IIIILandroid/graphics/Matrix;Z)Landroid/graphics/Bitmap;",
                    )
                }
            }
            if (compressIndices.isEmpty()) continue
            for (idx in compressIndices.asReversed()) {
                val insn = method.instructions[idx]
                when (insn.opcode) {
                    Opcode.INVOKE_VIRTUAL -> {
                        val five = insn as? FiveRegisterInstruction ?: continue
                        if (five.registerCount != 4) continue
                        val r0 = method.smaliRegisterName(five.registerC)
                        val r1 = method.smaliRegisterName(five.registerD)
                        val r2 = method.smaliRegisterName(five.registerE)
                        val r3 = method.smaliRegisterName(five.registerF)
                        method.replaceInstruction(
                            idx,
                            "invoke-static {$r0, $r1, $r2, $r3}, $LOCKET_PHOTO_PROCESSOR_CLASS->compressNative241CapturedPhoto(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                        )
                    }
                    Opcode.INVOKE_VIRTUAL_RANGE -> {
                        val range = insn as? RegisterRangeInstruction ?: continue
                        if (range.registerCount != 4) continue
                        val start = method.smaliRegisterName(range.startRegister)
                        val end = method.smaliRegisterName(range.startRegister + 3)
                        method.replaceInstruction(
                            idx,
                            "invoke-static/range {$start .. $end}, $LOCKET_PHOTO_PROCESSOR_CLASS->compressNative241CapturedPhoto(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                        )
                    }
                    else -> continue
                }
            }
        }
    }
}

/**
 * Idempotently configures CameraX `PreviewView` to use `COMPATIBLE` (`TextureView`) mode on Android
 * 12+ when Live Camera Filters is active, enabling zero-flicker 120 fps GPU `RenderEffect` filters
 * while resolving R8-shrunk `PreviewView$ImplementationMode` dynamically.
 */
internal fun ensureHybridPreviewViewTracked() {
    val initMethod = hybridPreviewViewInitFingerprint.methodOrNull ?: return
    val alreadyTracked = initMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_CAMERA_PRO_CLASS && ref.name == "onPreviewViewCreated"
    }
    if (alreadyTracked || !initMethod.isParamIntact(0)) {
        return
    }
    app.zaxor.patches.shared.insertSafeReturnVoidHook(
        initMethod,
        "invoke-static/range { p0 .. p0 }, $LOCKET_CAMERA_PRO_CLASS->onPreviewViewCreated(Ljava/lang/Object;)V",
        "Locket/HybridPreviewViewCtor",
        0,
    )
}

internal fun ensureCompatiblePreviewModeHooked() {
    val initMethod = hybridPreviewViewInitFingerprint.methodOrNull ?: return
    ensureHybridPreviewViewTracked()
    val alreadyHooked = initMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_PHOTO_PROCESSOR_CLASS && ref.name == "shouldUseCompatiblePreviewMode"
    }
    if (alreadyHooked) return

    val hybridPreviewClass = mutableClassDefBy(hybridPreviewViewInitFingerprint.classDef.type)
    val previewField = hybridPreviewClass.fields.firstOrNull {
        it.type == "Landroidx/camera/view/PreviewView;"
    } ?: throw PatchException("Could not locate PreviewView field on ${hybridPreviewClass.type}.")
    val modeField = hybridPreviewClass.fields.firstOrNull {
        it.type == "Lcom/margelo/nitro/camera/PreviewImplementationMode;"
    } ?: throw PatchException("Could not locate PreviewImplementationMode field on ${hybridPreviewClass.type}.")

    // Dynamically resolve R8-shrunk PreviewView$ImplementationMode enum type & its COMPATIBLE field.
    val previewViewClass = mutableClassDefBy("Landroidx/camera/view/PreviewView;")
    val setImplMethod = previewViewClass.methods.firstOrNull {
        it.name == "setImplementationMode" && it.parameterTypes.size == 1 && it.returnType == "V"
    } ?: throw PatchException("Could not locate PreviewView.setImplementationMode.")
    val previewModeEnumType = setImplMethod.parameterTypes[0].toString()

    val enumClass = mutableClassDefBy(previewModeEnumType)
    val clinit = enumClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Missing <clinit> on $previewModeEnumType.")
    val clinitInsns = clinit.instructions.toList()
    val compatStrIdx = clinitInsns.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "COMPATIBLE"
    }
    if (compatStrIdx < 0) {
        throw PatchException("Could not locate COMPATIBLE enum constant in $previewModeEnumType.")
    }
    val compatFieldRef = clinitInsns.drop(compatStrIdx + 1)
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: throw PatchException("Could not locate SPUT_OBJECT for COMPATIBLE in $previewModeEnumType.")

    // 1. Switch PreviewView to COMPATIBLE right before HybridPreviewView.<init> returns.
    if (initMethod.localRegisterCount() !in 2..15) {
        throw PatchException(
            "${hybridPreviewClass.type}-><init> requires 2..15 local registers (found ${initMethod.localRegisterCount()}).",
        )
    }
    val retIdx = initMethod.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (retIdx < 0) {
        throw PatchException("Expected return-void in ${hybridPreviewClass.type}-><init>.")
    }
    initMethod.addInstructionsWithLabels(
        retIdx,
        """
            invoke-static {}, $LOCKET_PHOTO_PROCESSOR_CLASS->shouldUseCompatiblePreviewMode()Z
            move-result v0
            if-eqz v0, :zaxor_stock_preview_mode
            iget-object v0, p0, ${hybridPreviewClass.type}->${previewField.name}:Landroidx/camera/view/PreviewView;
            sget-object v1, $previewModeEnumType->${compatFieldRef.name}:$previewModeEnumType
            invoke-virtual {v0, v1}, Landroidx/camera/view/PreviewView;->setImplementationMode($previewModeEnumType)V
            sget-object v1, Lcom/margelo/nitro/camera/PreviewImplementationMode;->COMPATIBLE:Lcom/margelo/nitro/camera/PreviewImplementationMode;
            iput-object v1, p0, ${hybridPreviewClass.type}->${modeField.name}:Lcom/margelo/nitro/camera/PreviewImplementationMode;
            :zaxor_stock_preview_mode
        """.trimIndent(),
    )

    // 2. Prevent JS prop updates from reverting PreviewView back to PERFORMANCE while filters are active.
    val setModeMethod = hybridPreviewClass.methods.firstOrNull {
        it.name == "setImplementationMode" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Lcom/margelo/nitro/camera/PreviewImplementationMode;" &&
            it.returnType == "V"
    }
    if (setModeMethod != null && setModeMethod.localRegisterCount() >= 1) {
        setModeMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $LOCKET_PHOTO_PROCESSOR_CLASS->shouldUseCompatiblePreviewMode()Z
                move-result v0
                if-eqz v0, :zaxor_allow_impl_mode
                sget-object p1, Lcom/margelo/nitro/camera/PreviewImplementationMode;->COMPATIBLE:Lcom/margelo/nitro/camera/PreviewImplementationMode;
                :zaxor_allow_impl_mode
            """.trimIndent(),
        )
    }
}

/**
 * Clean-room structural Jetpack Compose color interceptor (zero hardcoded R8 names, idempotent):
 * matches Compose's `AndroidPaint.setColor-8_81llA(J)V` and `AndroidTextPaint.setColor-8_81llA(J)V`
 * (`parameters == ["J"]`, `returnType == "V"`, invokes `Landroid/graphics/Paint;->setColor(I)V`)
 * and performs a 1-for-1 zero-extra-register redirect to `LocketComposeThemeEngine.applyPaintColor`.
 */
internal fun ensureComposePaintColorHookInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val candidateMethods = cls.methods.filter { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "J" &&
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            (ref.definingClass == "Landroid/graphics/Paint;" || ref.definingClass == "Landroid/text/TextPaint;") &&
                                ref.name == "setColor" &&
                                ref.parameterTypes.size == 1 &&
                                ref.parameterTypes[0].toString() == "I" &&
                                ref.returnType == "V"
                        } == true
                } == true
        }
        if (candidateMethods.isEmpty()) return@classDefForEach
        val mutClass = mutableClassDefBy(cls.type)
        for (orig in candidateMethods) {
            val mutMethod = mutClass.methods.firstOrNull {
                it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
            } ?: continue
            val insns = mutMethod.instructions.toList()
            for (idx in insns.indices) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if ((ref.definingClass != "Landroid/graphics/Paint;" && ref.definingClass != "Landroid/text/TextPaint;") ||
                    ref.name != "setColor" ||
                    ref.parameterTypes.size != 1 ||
                    ref.parameterTypes[0].toString() != "I" ||
                    ref.returnType != "V"
                ) continue
                val replacement = when (insn) {
                    is FiveRegisterInstruction -> {
                        val rPaint = mutMethod.smaliRegisterName(insn.registerC)
                        val rColor = mutMethod.smaliRegisterName(insn.registerD)
                        "invoke-static {$rPaint, $rColor}, $LOCKET_COMPOSE_THEME_ENGINE_CLASS->applyPaintColor(Landroid/graphics/Paint;I)V"
                    }
                    is RegisterRangeInstruction -> {
                        val rStart = mutMethod.smaliRegisterName(insn.startRegister)
                        val rEnd = mutMethod.smaliRegisterName(insn.startRegister + 1)
                        "invoke-static/range {$rStart .. $rEnd}, $LOCKET_COMPOSE_THEME_ENGINE_CLASS->applyPaintColor(Landroid/graphics/Paint;I)V"
                    }
                    else -> continue
                }
                mutMethod.replaceInstruction(idx, replacement)
                patched++
            }
        }
    }
    return patched
}

/**
 * Clean-room structural Jetpack Compose & Widget Canvas font + text-scale interceptor (idempotent):
 * 1. Redirects `Paint.setTypeface(Typeface)` across non-extension classes to
 *    `LocketCustomFontManager.applyTypefaceToPaint(Paint, Typeface)`.
 * 2. Inside methods that configure typography via `Paint.setTypeface` (such as Compose
 *    `AndroidParagraphIntrinsics.<init>` and Home Widget Canvas renderers) or `TextPaint`
 *    subclasses, redirects `Paint.setTextSize(F)V` to
 *    `LocketCustomFontManager.applyTextSizeToPaint(Paint, float)` for live 85%–125% UI scaling.
 */
internal fun ensureNative223FontAndScaleHookInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val isTextPaintSub = cls.superclass == "Landroid/text/TextPaint;"
        val allowTextScaleInClass = !cls.type.startsWith("Landroid/") &&
            !cls.type.startsWith("Landroidx/") &&
            !cls.type.startsWith("Lcom/google/") &&
            !cls.type.startsWith("Lcom/canhub/")
        val candidateMethods = cls.methods.filter { m ->
            val insns = m.implementation?.instructions ?: return@filter false
            var hasSetTypeface = false
            var hasSetTextSize = false
            for (insn in insns) {
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val paintOwner = ref.definingClass == "Landroid/graphics/Paint;" || ref.definingClass == "Landroid/text/TextPaint;"
                if (!paintOwner || ref.parameterTypes.size != 1) continue
                if (ref.name == "setTypeface" &&
                    ref.parameterTypes[0].toString() == "Landroid/graphics/Typeface;" &&
                    ref.returnType == "Landroid/graphics/Typeface;"
                ) {
                    hasSetTypeface = true
                } else if (ref.name == "setTextSize" &&
                    ref.parameterTypes[0].toString() == "F" &&
                    ref.returnType == "V"
                ) {
                    hasSetTextSize = true
                }
            }
            hasSetTypeface || (isTextPaintSub && allowTextScaleInClass && hasSetTextSize)
        }
        if (candidateMethods.isEmpty()) return@classDefForEach
        val mutClass = mutableClassDefBy(cls.type)
        for (orig in candidateMethods) {
            val mutMethod = mutClass.methods.firstOrNull {
                it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
            } ?: continue
            val insns = mutMethod.instructions.toList()
            val methodHasSetTypeface = insns.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        (ref.definingClass == "Landroid/graphics/Paint;" || ref.definingClass == "Landroid/text/TextPaint;") &&
                            ref.name == "setTypeface" &&
                            ref.parameterTypes.size == 1 &&
                            ref.parameterTypes[0].toString() == "Landroid/graphics/Typeface;" &&
                            ref.returnType == "Landroid/graphics/Typeface;"
                    } == true
            }
            val hookTextSizeHere = allowTextScaleInClass && (isTextPaintSub || methodHasSetTypeface)
            for (idx in insns.indices) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/graphics/Paint;" && ref.definingClass != "Landroid/text/TextPaint;") continue
                if (ref.parameterTypes.size != 1) continue
                val targetSig = when {
                    ref.name == "setTypeface" &&
                        ref.parameterTypes[0].toString() == "Landroid/graphics/Typeface;" &&
                        ref.returnType == "Landroid/graphics/Typeface;" ->
                        "$LOCKET_CUSTOM_FONT_MANAGER_CLASS->applyTypefaceToPaint(Landroid/graphics/Paint;Landroid/graphics/Typeface;)Landroid/graphics/Typeface;"
                    hookTextSizeHere &&
                        ref.name == "setTextSize" &&
                        ref.parameterTypes[0].toString() == "F" &&
                        ref.returnType == "V" ->
                        "$LOCKET_CUSTOM_FONT_MANAGER_CLASS->applyTextSizeToPaint(Landroid/graphics/Paint;F)V"
                    else -> continue
                }
                val replacement = when (insn) {
                    is FiveRegisterInstruction -> {
                        val r0 = mutMethod.smaliRegisterName(insn.registerC)
                        val r1 = mutMethod.smaliRegisterName(insn.registerD)
                        "invoke-static {$r0, $r1}, $targetSig"
                    }
                    is RegisterRangeInstruction -> {
                        val rStart = mutMethod.smaliRegisterName(insn.startRegister)
                        val rEnd = mutMethod.smaliRegisterName(insn.startRegister + 1)
                        "invoke-static/range {$rStart .. $rEnd}, $targetSig"
                    }
                    else -> continue
                }
                mutMethod.replaceInstruction(idx, replacement)
                patched++
            }
        }
    }
    return patched
}

/**
 * Clean-room structural Native 2.2.3 App Icon anti-reset guard (idempotent):
 * routes `PackageManager.setComponentEnabledSetting(ComponentName, int, int)` calls outside
 * `Lapp/zaxor/` and `Landroidx/` through `LocketAppIconManager.guardedSetComponentEnabledSetting`.
 */
internal fun ensureNative223AppIconGuardInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/") || cls.type.startsWith("Landroidx/")) return@classDefForEach
        val candidateMethods = cls.methods.filter { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/content/pm/PackageManager;" &&
                            ref.name == "setComponentEnabledSetting" &&
                            ref.parameterTypes.size == 3 &&
                            ref.returnType == "V"
                    } == true
            } == true
        }
        if (candidateMethods.isEmpty()) return@classDefForEach
        val mutClass = mutableClassDefBy(cls.type)
        for (orig in candidateMethods) {
            val mutMethod = mutClass.methods.firstOrNull {
                it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
            } ?: continue
            val insns = mutMethod.instructions.toList()
            for (idx in insns.indices) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/content/pm/PackageManager;" ||
                    ref.name != "setComponentEnabledSetting" ||
                    ref.parameterTypes.size != 3 ||
                    ref.returnType != "V"
                ) continue
                val targetSig =
                    "$LOCKET_APP_ICON_MANAGER_CLASS->guardedSetComponentEnabledSetting(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;II)V"
                val replacement = when (insn) {
                    is FiveRegisterInstruction -> {
                        val r0 = mutMethod.smaliRegisterName(insn.registerC)
                        val r1 = mutMethod.smaliRegisterName(insn.registerD)
                        val r2 = mutMethod.smaliRegisterName(insn.registerE)
                        val r3 = mutMethod.smaliRegisterName(insn.registerF)
                        "invoke-static {$r0, $r1, $r2, $r3}, $targetSig"
                    }
                    is RegisterRangeInstruction -> {
                        val rStart = mutMethod.smaliRegisterName(insn.startRegister)
                        val rEnd = mutMethod.smaliRegisterName(insn.startRegister + 3)
                        "invoke-static/range {$rStart .. $rEnd}, $targetSig"
                    }
                    else -> continue
                }
                mutMethod.replaceInstruction(idx, replacement)
                patched++
            }
        }
    }
    return patched
}

/**
 * Clean-room structural Native 2.2.3 animator-enabled override (idempotent):
 * redirects `ValueAnimator.areAnimatorsEnabled()Z` calls outside `Lapp/zaxor/` to
 * `LocketNative223ConfigBridge.resolveAnimatorsEnabled()Z` so reaction animations stay fluid
 * even under Android Reduced Motion.
 */
internal fun ensureNative223AnimatorsEnabledHookInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val candidateMethods = cls.methods.filter { m ->
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INVOKE_STATIC &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/animation/ValueAnimator;" &&
                            ref.name == "areAnimatorsEnabled" &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "Z"
                    } == true
            } == true
        }
        if (candidateMethods.isEmpty()) return@classDefForEach
        val mutClass = mutableClassDefBy(cls.type)
        for (orig in candidateMethods) {
            val mutMethod = mutClass.methods.firstOrNull {
                it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
            } ?: continue
            val insns = mutMethod.instructions.toList()
            for (idx in insns.indices) {
                val insn = insns[idx]
                if (insn.opcode != Opcode.INVOKE_STATIC) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == "Landroid/animation/ValueAnimator;" &&
                    ref.name == "areAnimatorsEnabled" &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
                ) {
                    mutMethod.replaceInstruction(
                        idx,
                        "invoke-static {}, $LOCKET_NATIVE_223_CONFIG_BRIDGE_CLASS->resolveAnimatorsEnabled()Z",
                    )
                    patched++
                }
            }
        }
    }
    return patched
}

private const val LOCKET_WAVE15_NATIVE_ENGINE_CLASS =
    "Lapp/zaxor/extension/locket/LocketWave15NativeEngine;"

/**
 * Structural Wave 15 hook: intercepts Kotlin `System::currentTimeMillis` callable-reference clocks
 * (`<clinit>` references `"currentTimeMillis()J"`, sibling `invoke()J` calls `System.currentTimeMillis()`).
 */
internal fun ensureWave15ClockSpoofHookInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val hasClinitMarker = cls.methods.any { m ->
            m.name == "<clinit>" && m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "currentTimeMillis()J"
            } == true
        }
        if (!hasClinitMarker) return@classDefForEach

        val invokeMethod = cls.methods.firstOrNull { m ->
            m.name == "invoke" && m.parameterTypes.isEmpty() && m.returnType == "J"
        } ?: return@classDefForEach

        val insns = invokeMethod.implementation?.instructions?.toList() ?: return@classDefForEach
        val alreadyHooked = insns.any { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass == LOCKET_WAVE15_NATIVE_ENGINE_CLASS && ref.name == "resolveNowMillis"
            } == true
        }
        if (alreadyHooked) return@classDefForEach

        val sysIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Ljava/lang/System;" && ref.name == "currentTimeMillis" && ref.returnType == "J"
                } == true
        }
        if (sysIdx < 0) return@classDefForEach

        val moveIdx = (sysIdx + 1..minOf(insns.lastIndex, sysIdx + 3))
            .firstOrNull { insns[it].opcode == Opcode.MOVE_RESULT_WIDE } ?: return@classDefForEach
        val reg = (insns[moveIdx] as OneRegisterInstruction).registerA

        val mut = mutableClassDefBy(cls.type).methods.first {
            it.name == invokeMethod.name && it.parameterTypes == invokeMethod.parameterTypes && it.returnType == invokeMethod.returnType
        }
        mut.addInstructions(
            moveIdx + 1,
            """
                invoke-static/range { v$reg .. v${reg + 1} }, $LOCKET_WAVE15_NATIVE_ENGINE_CLASS->resolveNowMillis(J)J
                move-result-wide v$reg
            """.trimIndent(),
        )
        patched++
    }
    return patched
}

/**
 * Structural Wave 15 hook: intercepts `PastMomentStreak` deserialization (`"last_updated_yyyymmdd"` +
 * `<init>(IDD)V` range invoke) and routes the streak `double` count through [LocketWave15NativeEngine].
 */
internal fun ensureWave15StreakSpoofHookInstalled(): Int {
    var patched = 0
    classDefForEach { cls ->
        if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (method in cls.methods) {
            val insns = method.implementation?.instructions?.toList() ?: continue
            val hasMarker = insns.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "last_updated_yyyymmdd"
            }
            if (!hasMarker) continue
            val alreadyHooked = insns.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == LOCKET_WAVE15_NATIVE_ENGINE_CLASS && ref.name == "resolveSpoofedStreakDouble"
                } == true
            }
            if (alreadyHooked) continue

            val ctorIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.name == "<init>" && ref.parameterTypes == listOf("I", "D", "D") && ref.returnType == "V"
                    } == true
            }
            if (ctorIdx < 0) continue

            val rangeInsn = insns[ctorIdx] as? RegisterRangeInstruction ?: continue
            val countReg = rangeInsn.startRegister + 2
            val mut = mutableClassDefBy(cls.type).methods.first {
                it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
            }
            mut.addInstructions(
                ctorIdx,
                """
                    invoke-static/range { v$countReg .. v${countReg + 1} }, $LOCKET_WAVE15_NATIVE_ENGINE_CLASS->resolveSpoofedStreakDouble(D)D
                    move-result-wide v$countReg
                """.trimIndent(),
            )
            patched++
        }
    }
    return patched
}

/**
 * Structural Native 2.5.1+ CameraX bridge installer (zero hardcoded obfuscated names):
 * 1. Anchors CameraX's {@code CameraControl.setZoomRatio(F)} via strings
 *    {@code "Requested zoomRatio "} and {@code " is not within valid range ["}, hooks its
 *    constructor via {@code insertSafeReturnVoidHook} (0 extra registers) to register live
 *    CameraControl instances in {@link LocketNativeCameraXBridge}, and passes dynamically
 *    discovered method/field names in {@code MainApplication.onCreate}.
 * 2. Anchors CameraX {@code PreviewView.setImplementationMode(<enum>)V} where the enum's
 *    {@code <clinit>} defines {@code "COMPATIBLE"}, overriding {@code p1} to {@code COMPATIBLE}
 *    (0 extra registers) so {@code TextureView.setLayerPaint(Paint)} renders live 120fps GPU
 *    color filters without Adreno Vulkan {@code RenderEffect} black-screen bugs.
 */
internal fun ensureNative251CameraXHooked() {
    // Hook A: CameraX CameraControl (setZoomRatio(F))
    var zoomControlClassType: String? = null
    var setZoomMethodName: String? = null
    var zoomFieldName = ""
    var minFieldName = ""
    var maxFieldName = ""

    classDefForEach { cls ->
        if (zoomControlClassType != null || cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (method in cls.methods) {
            if (method.parameterTypes != listOf("F")) continue
            val insns = method.implementation?.instructions?.toList() ?: continue
            var hasReq = false
            var hasRange = false
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference as? StringReference ?: continue
                if (ref.string == "Requested zoomRatio ") hasReq = true
                if (ref.string == " is not within valid range [") hasRange = true
            }
            if (!hasReq || !hasRange) continue

            zoomControlClassType = cls.type
            setZoomMethodName = method.name
            var firstIgetObj: FieldReference? = null
            val floatIgets = mutableListOf<FieldReference>()
            for (insn in insns) {
                if (insn.opcode == Opcode.IGET_OBJECT && firstIgetObj == null) {
                    firstIgetObj = (insn as? ReferenceInstruction)?.reference as? FieldReference
                } else if (insn.opcode == Opcode.IGET && floatIgets.size < 2) {
                    val fref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                    if (fref != null && fref.type == "F") {
                        floatIgets.add(fref)
                    }
                }
            }
            if (firstIgetObj != null) {
                zoomFieldName = firstIgetObj.name
            }
            if (floatIgets.size >= 2) {
                // CameraX checks `if (zoomRatio > maxZoom || zoomRatio < minZoom)` -> first IGET is max, second is min.
                maxFieldName = floatIgets[0].name
                minFieldName = floatIgets[1].name
            }
            return@classDefForEach
        }
    }

    val ctrlType = zoomControlClassType
    val zoomMethod = setZoomMethodName
    if (ctrlType != null && zoomMethod != null) {
        val mutCtrl = mutableClassDefBy(ctrlType)
        for (ctor in mutCtrl.methods) {
            if (ctor.name != "<init>" || ctor.implementation == null) continue
            val alreadyHooked = ctor.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.definingClass == LOCKET_NATIVE_CAMERAX_BRIDGE_CLASS && ref.name == "onCameraControlCreated"
            }
            if (!alreadyHooked && ctor.isParamIntact(0)) {
                app.zaxor.patches.shared.insertSafeReturnVoidHook(
                    ctor,
                    "invoke-static/range { p0 .. p0 }, $LOCKET_NATIVE_CAMERAX_BRIDGE_CLASS->onCameraControlCreated(Ljava/lang/Object;)V",
                    "Locket/NativeCameraXControlCtor",
                    0,
                )
            }
        }
        val appOnCreate = resolveMainApplicationOnCreateMethod()
        val alreadyConfigured = appOnCreate.instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == LOCKET_NATIVE_CAMERAX_BRIDGE_CLASS && ref.name == "configure"
        }
        if (!alreadyConfigured && appOnCreate.localRegisterCount() >= 1) {
            val spec = escapeSmaliString("$zoomMethod|$zoomFieldName|$minFieldName|$maxFieldName")
            appOnCreate.addInstructions(
                appOnCreate.indexAfterSuperCall("onCreate"),
                """
                    const-string v0, "$spec"
                    invoke-static {v0}, $LOCKET_NATIVE_CAMERAX_BRIDGE_CLASS->configure(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
    }

    // Hook B: Native CameraX PreviewView.setImplementationMode -> COMPATIBLE (TextureView)
    var previewViewType: String? = null
    var modeEnumType: String? = null
    classDefForEach { cls ->
        if (previewViewType != null || cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        val m = cls.methods.firstOrNull {
            it.name == "setImplementationMode" &&
                it.parameterTypes.size == 1 &&
                it.returnType == "V" &&
                it.implementation != null
        } ?: return@classDefForEach
        val paramType = m.parameterTypes[0].toString()
        if (paramType.startsWith("L") && paramType.endsWith(";")) {
            previewViewType = cls.type
            modeEnumType = paramType
        }
    }

    val pvType = previewViewType ?: return
    val enumType = modeEnumType ?: return
    val enumClass = runCatching { mutableClassDefBy(enumType) }.getOrNull() ?: return
    val clinit = enumClass.methods.firstOrNull { it.name == "<clinit>" } ?: return
    val clinitInsns = clinit.instructions.toList()
    val compatStrIdx = clinitInsns.indexOfFirst { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "COMPATIBLE"
    }
    if (compatStrIdx < 0) return
    val compatFieldRef = clinitInsns.drop(compatStrIdx + 1)
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: return

    val pvClass = mutableClassDefBy(pvType)
    val setImplMethod = pvClass.methods.firstOrNull {
        it.name == "setImplementationMode" &&
            it.parameterTypes.size == 1 &&
            it.returnType == "V" &&
            it.implementation != null
    } ?: return
    val firstInsn = setImplMethod.instructions.firstOrNull()
    val alreadySwitched = firstInsn?.opcode == Opcode.SGET_OBJECT &&
        ((firstInsn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
            it.definingClass == compatFieldRef.definingClass && it.name == compatFieldRef.name
        } == true
    if (!alreadySwitched) {
        setImplMethod.addInstructions(
            0,
            "sget-object p1, ${compatFieldRef.definingClass}->${compatFieldRef.name}:${compatFieldRef.type}",
        )
    }
}
