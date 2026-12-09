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
import app.zaxor.patches.shared.isParamIntact
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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
internal const val LOCKET_NOW_PLAYING_LISTENER_SERVICE_NAME =
    "app.zaxor.extension.locket.LocketNowPlayingListenerService"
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
    "Lcom/locket/Locket/MainActivity;"

private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

/** Feature IDs matching `LocketPatchFeature.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchFeatureId {
    const val UNLOCK_GOLD = "unlock_gold"
    const val GOLD_RING = "gold_ring"
    const val GOLD_BADGE = "gold_badge"
    const val BACKGROUND_BLUR = "background_blur"
    const val DISABLE_HAPTICS = "disable_haptics"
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
    const val GHOST_MODE = "ghost_mode"
    const val CHAT_GHOST_MODE = "chat_ghost_mode"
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
    const val REMOTE_CONFIG_EXPLORER = "remote_config_explorer"
    const val WIDGET_CONTROL = "widget_control"
    const val STREAK_NUDGE_SILENCER = "streak_nudge_silencer"
    const val MICROPHONE_AUDIO = "microphone_audio"
    const val SHOW_USERNAMES = "show_usernames"
    const val EXTRA_CAPTION_PRESETS = "extra_caption_presets"
    const val BYPASS_SSL_PINNING = "bypass_ssl_pinning"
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
    const val BYPASS_RECAPTCHA_GATES = "bypass_recaptcha_gates"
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
    const val KEEP_DELETED_MOMENTS = "keep_deleted_moments"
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
    const val LIVE_NOW_PLAYING_SYNC = "live_now_playing_sync"
    const val SCHEDULED_LOCKET_QUEUE = "scheduled_locket_queue"
    const val MOMENT_SEARCH_VAULT = "moment_search_vault"
    const val WIDGET_PRO_ENCRYPTED_BACKUP = "widget_pro_encrypted_backup"
    const val KEEP_REACTION_ANIMATIONS = "keep_reaction_animations"
    const val KEEP_HOLIDAY_CAPTIONS = "keep_holiday_captions"
    const val WIDGET_BATTERY_THROTTLE = "widget_battery_throttle"
    const val OFFLINE_CAPTION_MUSIC_HISTORY = "offline_caption_music_history"
    const val HIGH_CONTRAST_CAMERA_HUD = "high_contrast_camera_hud"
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

/** Registers [featureId] as applied in `MainApplication.onCreate` using the unified `markApplied(String)` hook. */
internal fun markFeatureAppliedInMainApplication(featureId: String) {
    val method = mainApplicationOnCreateFingerprint.method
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
    val method = mainApplicationOnCreateFingerprint.method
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

/** Records user-configured Morphe custom Vietnamese caption cards into `LocketCaptionPresets`. */
internal fun setPatchCustomPresetsInMainApplication(spec: String) {
    if (spec.isBlank()) return
    val method = mainApplicationOnCreateFingerprint.method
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
            throw PatchException("$MAIN_ACTIVITY_CLASS->dispatchTouchEvent needs >= 1 local register.")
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
    // 1. Nitro Image saveToFile
    val saveMethod = nitroImageSaveToFileFingerprint.method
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
}

/**
 * Idempotently configures CameraX `PreviewView` to use `COMPATIBLE` (`TextureView`) mode on Android
 * 12+ when Live Camera Filters is active, enabling zero-flicker 120 fps GPU `RenderEffect` filters
 * while resolving R8-shrunk `PreviewView$ImplementationMode` dynamically.
 */
internal fun ensureHybridPreviewViewTracked() {
    val initMethod = hybridPreviewViewInitFingerprint.method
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
    ensureHybridPreviewViewTracked()
    val initMethod = hybridPreviewViewInitFingerprint.method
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
