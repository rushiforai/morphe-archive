/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt
// Kotlin / Morphe Patcher / Clean-Room Instagram Aurora constants & 250-feature IDs

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object InstagramConstants {
    const val PACKAGE_INSTAGRAM = "com.instagram.android"
    const val CLONE_PACKAGE_INSTAGRAM = "com.instagram.android.x0r"
    const val EXTENSION_FILE = "extensions/instagram.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/instagram/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}InstagramHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.instagram.InstagramSettingsActivity"
    const val APP_SHELL_TYPE = "Lcom/instagram/app/InstagramAppShell;"

    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"
    const val CATEGORY_PRIVACY = "01 · Privacy & Ghost Mode"
    const val CATEGORY_ADS_FEED = "02 · Ads & Feed Declutter"
    const val CATEGORY_PLAYBACK = "03 · Media & Playback"
    const val CATEGORY_APPEARANCE = "04 · Appearance & Layout"
    const val CATEGORY_AUDIO_FOCUS = "05 · Audio & Focus"
    const val CATEGORY_STUDIOS = "06 · Creative Studios"
    const val CATEGORY_SECURITY = "07 · Security & Vault"
    const val CATEGORY_SETUP = "08 · Setup & Coexistence"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = PACKAGE_INSTAGRAM,
        appIconColor = 0xE1306C,
        targets = listOf(
            AppTarget(version = "458.0.0.58.163", minSdk = 28),
        ),
    )
}

internal object InstagramFeatureId {
    const val SETTINGS_HUB = "ig_settings_hub"
    const val GHOST_STORY_VIEWER = "ig_ghost_story_viewer"
    const val GHOST_DM_READ_RECEIPT = "ig_ghost_dm_read_receipt"
    const val STEALTH_DM_TYPING = "ig_stealth_dm_typing"
    const val EPHEMERAL_SCREENSHOT_SHIELD = "ig_ephemeral_screenshot_shield"
    const val SPONSORED_FEED_REELS = "ig_sponsored_feed_reels"
    const val META_AI_PURGE = "ig_meta_ai_purge"
    const val THREADS_SUPPRESSOR = "ig_threads_suppressor"
    const val SUGGESTED_FOLLOW_HIDER = "ig_suggested_follow_hider"
    const val REELS_TAB_DECLUTTER = "ig_reels_tab_declutter"
    const val CLEAN_SHARE_URLS = "ig_clean_share_urls"
    const val ZERO_AD_ID_TELEMETRY = "ig_zero_ad_id_telemetry"
    const val TRUE_BLACK_OLED = "ig_true_black_oled"
    const val OLED_BEDTIME_VEIL = "ig_oled_bedtime_veil"
    const val REFRESH_120HZ = "ig_refresh_120hz"
    const val CUSTOM_FONT_SCALE = "ig_custom_font_scale"
    const val KEEP_SCREEN_AWAKE = "ig_keep_screen_awake"
    const val DOUBLE_BACK_EXIT = "ig_double_back_exit"
    const val MUTE_UI_HAPTICS = "ig_mute_ui_haptics"
    const val REELS_TOUCH_LOCK_VOL = "ig_reels_touch_lock_vol"
    const val AUDIO_CLARITY_EQ = "ig_audio_clarity_eq"
    const val EAR_HEALTH_CEILING = "ig_ear_health_ceiling"
    const val NOISY_AUTO_PAUSE = "ig_noisy_auto_pause"
    const val DOOMSCROLL_CURFEW = "ig_doomscroll_curfew"
    const val CAPTION_HASHTAG_VAULT = "ig_caption_hashtag_vault"
    const val BIOMETRIC_PIN_LOCK = "ig_biometric_pin_lock"
    const val RECENTS_PRIVACY_SHIELD = "ig_recents_privacy_shield"
    const val PROXY_ROUTER = "ig_proxy_router"
    const val CLONE_PACKAGE = "ig_clone_package"
    const val CUSTOM_APP_NAME = "ig_custom_app_name"
    const val PLAY_STORE_UPDATE_SHIELD = "ig_play_store_update_shield"
    const val MOBILECONFIG_DEV_LAB = "ig_mobileconfig_dev_lab"
    const val HD_MEDIA_AVATAR_SAVER = "ig_hd_media_avatar_saver"
    const val REELS_SPEED_STORY_FREEZE = "ig_reels_speed_story_freeze"
    const val ACCIDENTAL_ACTION_GUARD = "ig_accidental_action_guard"
    const val COPY_TRANSLATE_STUDIO = "ig_copy_translate_studio"
    const val RECALLED_DM_VIEWONCE_VAULT = "ig_recalled_dm_viewonce_vault"
    const val REELS_AUTO_MUTE = "ig_reels_auto_mute"
    const val HIGH_RES_UPLOAD_BOOST = "ig_high_res_upload_boost"
    const val CLIPBOARD_LINK_SANITIZER = "ig_clipboard_link_sanitizer"
    const val EXPLORE_SEARCH_PURGE = "ig_explore_search_purge"
    const val HARDWARE_AV1_DECODE = "ig_hardware_av1_decode"
    // Wave 3 & Wave 4 Apex Clean-Room Suite (30 modular patches -> 72 total)
    const val ANONYMOUS_LIVE_INSTANTS = "ig_anonymous_live_instants"
    const val STEALTH_ACTIVE_STATUS = "ig_stealth_active_status"
    const val WATCH_FEED_HISTORY_BLOCKER = "ig_watch_feed_history_blocker"
    const val MANUAL_POST_REPLY_SEEN = "ig_manual_post_reply_seen"
    const val GHOST_MODE_ACTION_LOCK = "ig_ghost_mode_action_lock"
    const val ALLOW_SCREENSHOTS_UNLOCK = "ig_allow_screenshots_unlock"
    const val INBOX_LOCK_HIDDEN_THREADS = "ig_inbox_lock_hidden_threads"
    const val DM_VOICE_AND_MEDIA_SAVER = "ig_dm_voice_and_media_saver"
    const val DM_MACROS_AND_BOOKMARKS = "ig_dm_macros_and_bookmarks"
    const val DM_ANTIPHISH_CALL_BLOCKER = "ig_dm_antiphish_call_blocker"
    const val FORCE_SDR_ANTI_HDR = "ig_force_sdr_anti_hdr"
    const val PINCH_ZOOM_FULLRES_VIEWER = "ig_pinch_zoom_fullres_viewer"
    const val SMART_NAMING_BATCH_SAVER = "ig_smart_naming_batch_saver"
    const val REELS_SEEK_FEED_2X_HOLD = "ig_reels_seek_feed_2x_hold"
    const val REELS_SCROLL_LOCK_QUOTA = "ig_reels_scroll_lock_quota"
    const val BACKGROUND_AUDIO_LIVE_PIP = "ig_background_audio_live_pip"
    const val START_WITH_SOUND_AUTOSCROLL = "ig_start_with_sound_autoscroll"
    const val REELS_AUDIO_CAPTION_EXTRACTOR = "ig_reels_audio_caption_extractor"
    const val STORY_LOOP_MENTIONS_LEDGER = "ig_story_loop_mentions_ledger"
    const val UPLOAD_EXIF_STRIPPER_HDR = "ig_upload_exif_stripper_hdr"
    const val FOLLOWING_FIRST_STARTUP_TAB = "ig_following_first_startup_tab"
    const val KEYWORD_BOT_COMMENT_FILTER = "ig_keyword_bot_comment_filter"
    const val EXACT_TIMESTAMPS_HIDDEN_LIKES = "ig_exact_timestamps_hidden_likes"
    const val PASSIVE_FRIENDSHIP_SNAPSHOT = "ig_passive_friendship_snapshot"
    const val GESTURE_GUARDS_NO_DOUBLETAP = "ig_gesture_guards_no_doubletap"
    const val EXTERNAL_BROWSER_SHARE_DOMAIN = "ig_external_browser_share_domain"
    const val NAVBAR_NOTES_CUSTOMIZER = "ig_navbar_notes_customizer"
    const val LIQUID_GLASS_M3_THEME = "ig_liquid_glass_m3_theme"
    const val CLOSE_FRIENDS_GUARD_QUIET_ALERTS = "ig_close_friends_guard_quiet_alerts"
    const val AUTO_ECO_CACHE_PRO_HUD = "ig_auto_eco_cache_pro_hud"
    // Wave 4 Complete Parity Apex Suite (28 modular patches -> 100 total)
    const val STRIP_UNUSED_PERMISSIONS = "ig_strip_unused_permissions"
    const val CUSTOM_VERSION_CODE = "ig_custom_version_code"
    const val NOTIFICATION_CHANNEL_CUSTOMIZER = "ig_notification_channel_customizer"
    const val VIRTUAL_GPS_SPOOFER = "ig_virtual_gps_spoofer"
    const val CUSTOM_FONT_APPLE_EMOJI = "ig_custom_font_apple_emoji"
    const val MICROG_SIGNATURE_TRUST_BRIDGE = "ig_microg_signature_trust_bridge"
    const val AR_EFFECTS_ASSET_SLIMMER = "ig_ar_effects_asset_slimmer"
    const val CHAT_ONLY_MINIMALIST = "ig_chat_only_minimalist"
    const val LONG_PRESS_CHAT_PREVIEWER = "ig_long_press_chat_previewer"
    const val LOCAL_VOICE_CALL_RECORDER = "ig_local_voice_call_recorder"
    const val KEYBOARD_GIFS_PRIMARY_GENERAL = "ig_keyboard_gifs_primary_general"
    const val DM_SCROLL_ANCHOR_GALLERY = "ig_dm_scroll_anchor_gallery"
    const val CHAT_BUBBLES_COMPOSER_UI = "ig_chat_bubbles_composer_ui"
    const val PROFILE_REELS_SORT_DATE_JUMP = "ig_profile_reels_sort_date_jump"
    const val CAROUSEL_ARROWS_QUICK_SAVE = "ig_carousel_arrows_quick_save"
    const val COMMENT_SEARCH_EXPAND_QUIET = "ig_comment_search_expand_quiet"
    const val SEARCH_MAP_RECENTS_ACTIVITY = "ig_search_map_recents_activity"
    const val PROFILE_MENU_SWIPE_NAV = "ig_profile_menu_swipe_nav"
    const val INSTANTS_GALLERY_SAVER_UPLOADER = "ig_instants_gallery_saver_uploader"
    const val VP9_CODEC_QUALITY_LOCK = "ig_vp9_codec_quality_lock"
    const val REELS_MINIPLAYER_RESUME_SLEEP = "ig_reels_miniplayer_resume_sleep"
    const val STORY_BAR_RING_LAYOUT_STUDIO = "ig_story_bar_ring_layout_studio"
    const val STORY_PRIORITY_ZOOM_PLAYBACK = "ig_story_priority_zoom_playback"
    const val REELS_AMBIENT_GLOW_BLUR = "ig_reels_ambient_glow_blur"
    const val TABLET_LAYOUT_PERSISTENT_BARS = "ig_tablet_layout_persistent_bars"
    const val CUSTOM_BRANDING_LIKE_FX_IOS = "ig_custom_branding_like_fx_ios"
    const val GRANULAR_SURFACE_HIDER = "ig_granular_surface_hider"
    const val GRANULAR_BUTTON_SETTINGS_HIDER = "ig_granular_button_settings_hider"
    // Wave 5 Signature KazeXor Exclusive Suite (5 real-hardware original patches -> 105 total)
    const val FLIP_TO_HIDE_PANIC = "ig_flip_to_hide_panic"
    const val DM_CONTACT_CRM_NOTES = "ig_dm_contact_crm_notes"
    const val CREATOR_SAFE_ZONE_GUIDE = "ig_creator_safe_zone_guide"
    const val CIRCADIAN_WARM_BURN_IN_GUARD = "ig_circadian_warm_burn_in_guard"
    const val MEDIA_FORENSIC_QUOTE_INSPECTOR = "ig_media_forensic_quote_inspector"
    // Atomic Granular Expansion (145 modular patches -> 250 total)
    const val HIDE_LIVE_VIEWER_PRESENCE = "ig_hide_live_viewer_presence"
    const val HIDE_INSTANTS_READ_RECEIPTS = "ig_hide_instants_read_receipts"
    const val HIDE_DM_MEDIA_SEEN_RECEIPTS = "ig_hide_dm_media_seen_receipts"
    const val LOCAL_ONLINE_ACTIVITY_LEDGER = "ig_local_online_activity_ledger"
    const val SHOW_CONTACT_LAST_ACTIVE = "ig_show_contact_last_active"
    const val BLOCK_REELS_WATCH_HISTORY = "ig_block_reels_watch_history"
    const val BLOCK_FEED_VIEW_HISTORY = "ig_block_feed_view_history"
    const val BLOCK_BLEND_VISIT_REPORTING = "ig_block_blend_visit_reporting"
    const val MARK_DM_READ_AFTER_REPLY = "ig_mark_dm_read_after_reply"
    const val MANUAL_DM_READ_BUTTON = "ig_manual_dm_read_button"
    const val GHOST_MODE_LIKE_BLOCKER = "ig_ghost_mode_like_blocker"
    const val GHOST_MODE_REPLY_BLOCKER = "ig_ghost_mode_reply_blocker"
    const val GHOST_MODE_POST_BLOCKER = "ig_ghost_mode_post_blocker"
    const val SUPPRESS_BUILD_EXPIRED_NAG = "ig_suppress_build_expired_nag"
    const val SUPPRESS_SNOOZE_WARNING = "ig_suppress_snooze_warning"
    const val BLOCK_CRASH_DIAGNOSTICS = "ig_block_crash_diagnostics"
    const val SUPPRESS_BG_WAKEUP_SYNCS = "ig_suppress_bg_wakeup_syncs"
    const val SKIP_CONTACTS_LOCATION_PROMPTS = "ig_skip_contacts_location_prompts"
    const val SKIP_AD_DATA_REMINDER = "ig_skip_ad_data_reminder"
    const val HIDE_COMMUNITY_STANDARDS_BANNER = "ig_hide_community_standards_banner"
    const val HIDE_APP_RATING_PROMPT = "ig_hide_app_rating_prompt"
    const val HIDE_NOTIFICATION_PROMPTS = "ig_hide_notification_prompts"
    const val HIDE_INSTAGRAM_PLUS_UPSELLS = "ig_hide_instagram_plus_upsells"
    const val BLOCK_INCOMING_VOIP_CALLS = "ig_block_incoming_voip_calls"
    const val BLOCK_VANISH_MODE_SWIPE = "ig_block_vanish_mode_swipe"
    const val DM_PHISHING_LINK_GUARD = "ig_dm_phishing_link_guard"
    const val MASK_NOTIFICATION_PREVIEW = "ig_mask_notification_preview"
    const val SMART_QUIET_NOTIFICATION_HOURS = "ig_smart_quiet_notification_hours"
    const val FORCE_GROUPED_NOTIFICATIONS = "ig_force_grouped_notifications"
    const val SAVE_DM_VOICE_NOTES = "ig_save_dm_voice_notes"
    const val BOOST_DM_VOICE_SPEED = "ig_boost_dm_voice_speed"
    const val SAVE_DM_PHOTOS_VIDEOS = "ig_save_dm_photos_videos"
    const val SAVE_COMMENT_PHOTOS_GIFS = "ig_save_comment_photos_gifs"
    const val ZOOM_COMMENT_PHOTOS_FULL = "ig_zoom_comment_photos_full"
    const val OPEN_COMMENT_GIFS_FULL = "ig_open_comment_gifs_full"
    const val BACK_CLOSES_COMMENT_MEDIA = "ig_back_closes_comment_media"
    const val LONG_PRESS_MEDIA_ZOOM = "ig_long_press_media_zoom"
    const val FULLSCREEN_AVATAR_VIEWER = "ig_fullscreen_avatar_viewer"
    const val HIGHEST_RES_PHOTO_LOADER = "ig_highest_res_photo_loader"
    const val EXTERNAL_DOWNLOADER_HANDOFF = "ig_external_downloader_handoff"
    const val PRESERVE_EXIF_ON_DOWNLOAD = "ig_preserve_exif_on_download"
    const val BATCH_CAROUSEL_MEDIA_SAVER = "ig_batch_carousel_media_saver"
    const val FULL_HIGHLIGHT_ARCHIVER = "ig_full_highlight_archiver"
    const val SAVE_INSTANTS_TO_GALLERY = "ig_save_instants_to_gallery"
    const val UPLOAD_INSTANTS_FROM_GALLERY = "ig_upload_instants_from_gallery"
    const val KEEP_HDR_PHOTO_UPLOADS = "ig_keep_hdr_photo_uploads"
    const val KEEP_HDR_VIDEO_UPLOADS = "ig_keep_hdr_video_uploads"
    const val OFFLINE_GRID_PLANNER_3X3 = "ig_offline_grid_planner_3x3"
    const val EXTRACT_REELS_AUDIO_M4A = "ig_extract_reels_audio_m4a"
    const val COPY_REELS_CLOSED_CAPTIONS = "ig_copy_reels_closed_captions"
    const val UNLIMITED_LOCAL_DM_PINNING = "ig_unlimited_local_dm_pinning"
    const val DM_MESSAGE_BOOKMARK_VAULT = "ig_dm_message_bookmark_vault"
    const val LOCAL_DM_REMINDERS_SCHEDULER = "ig_local_dm_reminders_scheduler"
    const val EXPORT_SAVED_POSTS_MD = "ig_export_saved_posts_md"
    const val CENTER_CHAT_HEADER_NAMES = "ig_center_chat_header_names"
    const val COMPACT_ACTIVE_NOW_STRIP = "ig_compact_active_now_strip"
    const val MARK_VIEW_ONCE_BADGES = "ig_mark_view_once_badges"
    const val COPY_LINKS_FROM_CHAT_BUTTONS = "ig_copy_links_from_chat_buttons"
    const val SINGLE_REEL_SCROLL_LOCK = "ig_single_reel_scroll_lock"
    const val SESSION_REELS_QUOTA_LIMITER = "ig_session_reels_quota_limiter"
    const val MINDFUL_CONSCIOUS_GATE = "ig_mindful_conscious_gate"
    const val DISABLE_FEED_VIDEO_AUTOPLAY = "ig_disable_feed_video_autoplay"
    const val TAP_FEED_VIDEO_TO_PAUSE = "ig_tap_feed_video_to_pause"
    const val DISABLE_VIDEO_LOOPING = "ig_disable_video_looping"
    const val START_FEED_VIDEOS_SOUND = "ig_start_feed_videos_sound"
    const val START_REELS_WITH_SOUND = "ig_start_reels_with_sound"
    const val START_STORIES_WITH_SOUND = "ig_start_stories_with_sound"
    const val HOLD_2X_FEED_VIDEO_SPEED = "ig_hold_2x_feed_video_speed"
    const val AUTOSCROLL_REELS_FEED = "ig_autoscroll_reels_feed"
    const val AUTOSCROLL_HOME_FEED = "ig_autoscroll_home_feed"
    const val AUTOSCROLL_PHOTO_CAROUSELS = "ig_autoscroll_photo_carousels"
    const val FEED_VIDEO_SCRUB_SEEKBAR = "ig_feed_video_scrub_seekbar"
    const val STORY_PLAYBACK_SEEKBAR = "ig_story_playback_seekbar"
    const val STORY_PLAYBACK_SPEED_CTRL = "ig_story_playback_speed_ctrl"
    const val RESUME_LONG_VIDEO_POS = "ig_resume_long_video_pos"
    const val RESUME_REELS_AFTER_SCROLL = "ig_resume_reels_after_scroll"
    const val KEEP_HOME_SCROLL_POSITION = "ig_keep_home_scroll_position"
    const val REMEMBER_REEL_SPEED = "ig_remember_reel_speed"
    const val SLEEP_SCREEN_WHEN_PAUSED = "ig_sleep_screen_when_paused"
    const val CONTROL_MINI_REEL_COMMENTS = "ig_control_mini_reel_comments"
    const val OPEN_REEL_LINKS_DIRECTLY = "ig_open_reel_links_directly"
    const val SWIPE_SAVED_REELS_FEED = "ig_swipe_saved_reels_feed"
    const val SHOW_WATCH_AGAIN_FEED = "ig_show_watch_again_feed"
    const val REVEAL_HIDDEN_STORY_MENTIONS = "ig_reveal_hidden_story_mentions"
    const val STORY_VIEWER_CHANGE_ALERTS = "ig_story_viewer_change_alerts"
    const val STORY_LIKE_ACTIVITY_HISTORY = "ig_story_like_activity_history"
    const val QUICK_ARCHIVE_ACTIVE_STORY = "ig_quick_archive_active_story"
    const val LAUNCH_ON_FOLLOWING_FEED = "ig_launch_on_following_feed"
    const val LAUNCH_ON_DM_INBOX = "ig_launch_on_dm_inbox"
    const val FILTER_REELS_CAPTION_KEYWORDS = "ig_filter_reels_caption_keywords"
    const val HIDE_LOW_VIEW_REELS = "ig_hide_low_view_reels"
    const val HIDE_ALREADY_WATCHED_REELS = "ig_hide_already_watched_reels"
    const val HIDE_AI_LABELED_REELS = "ig_hide_ai_labeled_reels"
    const val HIDE_PAID_PARTNERSHIP_REELS = "ig_hide_paid_partnership_reels"
    const val HIDE_LIVES_IN_REELS = "ig_hide_lives_in_reels"
    const val HIDE_MADE_WITH_EDITS_BADGE = "ig_hide_made_with_edits_badge"
    const val FILTER_SPAM_BOT_COMMENTS = "ig_filter_spam_bot_comments"
    const val SHOW_EXACT_POST_TIME = "ig_show_exact_post_time"
    const val SHOW_EXACT_REEL_TIME = "ig_show_exact_reel_time"
    const val SHOW_EXACT_STORY_TIME = "ig_show_exact_story_time"
    const val REVEAL_HIDDEN_LIKE_COUNTS = "ig_reveal_hidden_like_counts"
    const val SHOW_MUTUAL_FOLLOW_BADGE = "ig_show_mutual_follow_badge"
    const val VIEW_SENT_FOLLOW_REQUESTS = "ig_view_sent_follow_requests"
    const val JUMP_PROFILE_GRID_TO_DATE = "ig_jump_profile_grid_to_date"
    const val DISPLAY_PROFILE_AS_LIST = "ig_display_profile_as_list"
    const val AUTO_EXPAND_LONG_CAPTIONS = "ig_auto_expand_long_captions"
    const val PRESERVE_POST_CAPTIONS = "ig_preserve_post_captions"
    const val INLINE_COMMENT_SEARCH = "ig_inline_comment_search"
    const val OPEN_COMMENTS_NO_KEYBOARD = "ig_open_comments_no_keyboard"
    const val PREVENT_COMMENT_TAP_REPLY = "ig_prevent_comment_tap_reply"
    const val DISABLE_DOUBLETAP_LIKE = "ig_disable_doubletap_like"
    const val DISABLE_SWIPE_TO_CAMERA = "ig_disable_swipe_to_camera"
    const val DISABLE_TAB_SWIPING = "ig_disable_tab_swiping"
    const val SWIPE_LEFT_OPEN_PROFILE = "ig_swipe_left_open_profile"
    const val CONFIRM_PULL_TO_REFRESH = "ig_confirm_pull_to_refresh"
    const val SKIP_SAVE_COLLECTIONS_PICKER = "ig_skip_save_collections_picker"
    const val HIDE_NOTES_TRAY_INBOX = "ig_hide_notes_tray_inbox"
    const val HIDE_NOTES_ON_AVATARS = "ig_hide_notes_on_avatars"
    const val SPLIT_NOTES_TRAY_ROWS = "ig_split_notes_tray_rows"
    const val HIDE_INSTANTS_SHELF = "ig_hide_instants_shelf"
    const val HIDE_HIDDEN_DM_REQUESTS = "ig_hide_hidden_dm_requests"
    const val HIDE_NEW_MSG_SUGGESTIONS = "ig_hide_new_msg_suggestions"
    const val HIDE_STORIES_TRAY_HOME = "ig_hide_stories_tray_home"
    const val HIDE_HOME_FEED_POSTS = "ig_hide_home_feed_posts"
    const val HIDE_EXPLORE_MEDIA_GRID = "ig_hide_explore_media_grid"
    const val HIDE_PROFILE_HIGHLIGHTS = "ig_hide_profile_highlights"
    const val HIDE_POST_COMMENTS_SECTION = "ig_hide_post_comments_section"
    const val HIDE_POST_CAPTIONS_OVERLAY = "ig_hide_post_captions_overlay"
    const val HIDE_PROFILE_FOLLOWER_COUNTS = "ig_hide_profile_follower_counts"
    const val HIDE_PROFILE_BANNERS_TABS = "ig_hide_profile_banners_tabs"
    const val HIDE_SUBTITLE_UNDER_NAMES = "ig_hide_subtitle_under_names"
    const val HIDE_ACTIVITY_BUBBLES = "ig_hide_activity_bubbles"
    const val HIDE_FEED_LIKE_BUTTONS = "ig_hide_feed_like_buttons"
    const val HIDE_FEED_SAVE_BUTTONS = "ig_hide_feed_save_buttons"
    const val HIDE_REELS_SAVE_BUTTON = "ig_hide_reels_save_button"
    const val HIDE_POST_SHARE_BUTTON = "ig_hide_post_share_button"
    const val HIDE_POST_REPOST_BUTTON = "ig_hide_post_repost_button"
    const val HIDE_SHARESHEET_GROUP_BTN = "ig_hide_sharesheet_group_btn"
    const val HIDE_POST_AUDIO_ICON = "ig_hide_post_audio_icon"
    const val HIDE_REELS_2X_POPUP = "ig_hide_reels_2x_popup"
    const val HIDE_COMMENT_GIFS_EMOJI_ROW = "ig_hide_comment_gifs_emoji_row"
    const val HIDE_REELS_COMMENT_BAR = "ig_hide_reels_comment_bar"
    const val HIDE_STORY_REPLY_COMPOSER = "ig_hide_story_reply_composer"
    const val HIDE_DM_INBOX_SEARCH_BAR = "ig_hide_dm_inbox_search_bar"
    const val CUSTOM_LAUNCHER_ICON = "ig_custom_launcher_icon"

    val ALL: List<String> = listOf(
        SETTINGS_HUB,
        GHOST_STORY_VIEWER,
        GHOST_DM_READ_RECEIPT,
        STEALTH_DM_TYPING,
        EPHEMERAL_SCREENSHOT_SHIELD,
        SPONSORED_FEED_REELS,
        META_AI_PURGE,
        THREADS_SUPPRESSOR,
        SUGGESTED_FOLLOW_HIDER,
        REELS_TAB_DECLUTTER,
        CLEAN_SHARE_URLS,
        ZERO_AD_ID_TELEMETRY,
        TRUE_BLACK_OLED,
        OLED_BEDTIME_VEIL,
        REFRESH_120HZ,
        CUSTOM_FONT_SCALE,
        KEEP_SCREEN_AWAKE,
        DOUBLE_BACK_EXIT,
        MUTE_UI_HAPTICS,
        REELS_TOUCH_LOCK_VOL,
        AUDIO_CLARITY_EQ,
        EAR_HEALTH_CEILING,
        NOISY_AUTO_PAUSE,
        DOOMSCROLL_CURFEW,
        CAPTION_HASHTAG_VAULT,
        BIOMETRIC_PIN_LOCK,
        RECENTS_PRIVACY_SHIELD,
        PROXY_ROUTER,
        CLONE_PACKAGE,
        CUSTOM_APP_NAME,
        PLAY_STORE_UPDATE_SHIELD,
        MOBILECONFIG_DEV_LAB,
        HD_MEDIA_AVATAR_SAVER,
        REELS_SPEED_STORY_FREEZE,
        ACCIDENTAL_ACTION_GUARD,
        COPY_TRANSLATE_STUDIO,
        RECALLED_DM_VIEWONCE_VAULT,
        REELS_AUTO_MUTE,
        HIGH_RES_UPLOAD_BOOST,
        CLIPBOARD_LINK_SANITIZER,
        EXPLORE_SEARCH_PURGE,
        HARDWARE_AV1_DECODE,
        ANONYMOUS_LIVE_INSTANTS,
        STEALTH_ACTIVE_STATUS,
        WATCH_FEED_HISTORY_BLOCKER,
        MANUAL_POST_REPLY_SEEN,
        GHOST_MODE_ACTION_LOCK,
        ALLOW_SCREENSHOTS_UNLOCK,
        INBOX_LOCK_HIDDEN_THREADS,
        DM_VOICE_AND_MEDIA_SAVER,
        DM_MACROS_AND_BOOKMARKS,
        DM_ANTIPHISH_CALL_BLOCKER,
        FORCE_SDR_ANTI_HDR,
        PINCH_ZOOM_FULLRES_VIEWER,
        SMART_NAMING_BATCH_SAVER,
        REELS_SEEK_FEED_2X_HOLD,
        REELS_SCROLL_LOCK_QUOTA,
        BACKGROUND_AUDIO_LIVE_PIP,
        START_WITH_SOUND_AUTOSCROLL,
        REELS_AUDIO_CAPTION_EXTRACTOR,
        STORY_LOOP_MENTIONS_LEDGER,
        UPLOAD_EXIF_STRIPPER_HDR,
        FOLLOWING_FIRST_STARTUP_TAB,
        KEYWORD_BOT_COMMENT_FILTER,
        EXACT_TIMESTAMPS_HIDDEN_LIKES,
        PASSIVE_FRIENDSHIP_SNAPSHOT,
        GESTURE_GUARDS_NO_DOUBLETAP,
        EXTERNAL_BROWSER_SHARE_DOMAIN,
        NAVBAR_NOTES_CUSTOMIZER,
        LIQUID_GLASS_M3_THEME,
        CLOSE_FRIENDS_GUARD_QUIET_ALERTS,
        AUTO_ECO_CACHE_PRO_HUD,
        STRIP_UNUSED_PERMISSIONS,
        CUSTOM_VERSION_CODE,
        NOTIFICATION_CHANNEL_CUSTOMIZER,
        VIRTUAL_GPS_SPOOFER,
        CUSTOM_FONT_APPLE_EMOJI,
        MICROG_SIGNATURE_TRUST_BRIDGE,
        AR_EFFECTS_ASSET_SLIMMER,
        CHAT_ONLY_MINIMALIST,
        LONG_PRESS_CHAT_PREVIEWER,
        LOCAL_VOICE_CALL_RECORDER,
        KEYBOARD_GIFS_PRIMARY_GENERAL,
        DM_SCROLL_ANCHOR_GALLERY,
        CHAT_BUBBLES_COMPOSER_UI,
        PROFILE_REELS_SORT_DATE_JUMP,
        CAROUSEL_ARROWS_QUICK_SAVE,
        COMMENT_SEARCH_EXPAND_QUIET,
        SEARCH_MAP_RECENTS_ACTIVITY,
        PROFILE_MENU_SWIPE_NAV,
        INSTANTS_GALLERY_SAVER_UPLOADER,
        VP9_CODEC_QUALITY_LOCK,
        REELS_MINIPLAYER_RESUME_SLEEP,
        STORY_BAR_RING_LAYOUT_STUDIO,
        STORY_PRIORITY_ZOOM_PLAYBACK,
        REELS_AMBIENT_GLOW_BLUR,
        TABLET_LAYOUT_PERSISTENT_BARS,
        CUSTOM_BRANDING_LIKE_FX_IOS,
        GRANULAR_SURFACE_HIDER,
        GRANULAR_BUTTON_SETTINGS_HIDER,
        FLIP_TO_HIDE_PANIC,
        DM_CONTACT_CRM_NOTES,
        CREATOR_SAFE_ZONE_GUIDE,
        CIRCADIAN_WARM_BURN_IN_GUARD,
        MEDIA_FORENSIC_QUOTE_INSPECTOR,
        HIDE_LIVE_VIEWER_PRESENCE,
        HIDE_INSTANTS_READ_RECEIPTS,
        HIDE_DM_MEDIA_SEEN_RECEIPTS,
        LOCAL_ONLINE_ACTIVITY_LEDGER,
        SHOW_CONTACT_LAST_ACTIVE,
        BLOCK_REELS_WATCH_HISTORY,
        BLOCK_FEED_VIEW_HISTORY,
        BLOCK_BLEND_VISIT_REPORTING,
        MARK_DM_READ_AFTER_REPLY,
        MANUAL_DM_READ_BUTTON,
        GHOST_MODE_LIKE_BLOCKER,
        GHOST_MODE_REPLY_BLOCKER,
        GHOST_MODE_POST_BLOCKER,
        SUPPRESS_BUILD_EXPIRED_NAG,
        SUPPRESS_SNOOZE_WARNING,
        BLOCK_CRASH_DIAGNOSTICS,
        SUPPRESS_BG_WAKEUP_SYNCS,
        SKIP_CONTACTS_LOCATION_PROMPTS,
        SKIP_AD_DATA_REMINDER,
        HIDE_COMMUNITY_STANDARDS_BANNER,
        HIDE_APP_RATING_PROMPT,
        HIDE_NOTIFICATION_PROMPTS,
        HIDE_INSTAGRAM_PLUS_UPSELLS,
        BLOCK_INCOMING_VOIP_CALLS,
        BLOCK_VANISH_MODE_SWIPE,
        DM_PHISHING_LINK_GUARD,
        MASK_NOTIFICATION_PREVIEW,
        SMART_QUIET_NOTIFICATION_HOURS,
        FORCE_GROUPED_NOTIFICATIONS,
        SAVE_DM_VOICE_NOTES,
        BOOST_DM_VOICE_SPEED,
        SAVE_DM_PHOTOS_VIDEOS,
        SAVE_COMMENT_PHOTOS_GIFS,
        ZOOM_COMMENT_PHOTOS_FULL,
        OPEN_COMMENT_GIFS_FULL,
        BACK_CLOSES_COMMENT_MEDIA,
        LONG_PRESS_MEDIA_ZOOM,
        FULLSCREEN_AVATAR_VIEWER,
        HIGHEST_RES_PHOTO_LOADER,
        EXTERNAL_DOWNLOADER_HANDOFF,
        PRESERVE_EXIF_ON_DOWNLOAD,
        BATCH_CAROUSEL_MEDIA_SAVER,
        FULL_HIGHLIGHT_ARCHIVER,
        SAVE_INSTANTS_TO_GALLERY,
        UPLOAD_INSTANTS_FROM_GALLERY,
        KEEP_HDR_PHOTO_UPLOADS,
        KEEP_HDR_VIDEO_UPLOADS,
        OFFLINE_GRID_PLANNER_3X3,
        EXTRACT_REELS_AUDIO_M4A,
        COPY_REELS_CLOSED_CAPTIONS,
        UNLIMITED_LOCAL_DM_PINNING,
        DM_MESSAGE_BOOKMARK_VAULT,
        LOCAL_DM_REMINDERS_SCHEDULER,
        EXPORT_SAVED_POSTS_MD,
        CENTER_CHAT_HEADER_NAMES,
        COMPACT_ACTIVE_NOW_STRIP,
        MARK_VIEW_ONCE_BADGES,
        COPY_LINKS_FROM_CHAT_BUTTONS,
        SINGLE_REEL_SCROLL_LOCK,
        SESSION_REELS_QUOTA_LIMITER,
        MINDFUL_CONSCIOUS_GATE,
        DISABLE_FEED_VIDEO_AUTOPLAY,
        TAP_FEED_VIDEO_TO_PAUSE,
        DISABLE_VIDEO_LOOPING,
        START_FEED_VIDEOS_SOUND,
        START_REELS_WITH_SOUND,
        START_STORIES_WITH_SOUND,
        HOLD_2X_FEED_VIDEO_SPEED,
        AUTOSCROLL_REELS_FEED,
        AUTOSCROLL_HOME_FEED,
        AUTOSCROLL_PHOTO_CAROUSELS,
        FEED_VIDEO_SCRUB_SEEKBAR,
        STORY_PLAYBACK_SEEKBAR,
        STORY_PLAYBACK_SPEED_CTRL,
        RESUME_LONG_VIDEO_POS,
        RESUME_REELS_AFTER_SCROLL,
        KEEP_HOME_SCROLL_POSITION,
        REMEMBER_REEL_SPEED,
        SLEEP_SCREEN_WHEN_PAUSED,
        CONTROL_MINI_REEL_COMMENTS,
        OPEN_REEL_LINKS_DIRECTLY,
        SWIPE_SAVED_REELS_FEED,
        SHOW_WATCH_AGAIN_FEED,
        REVEAL_HIDDEN_STORY_MENTIONS,
        STORY_VIEWER_CHANGE_ALERTS,
        STORY_LIKE_ACTIVITY_HISTORY,
        QUICK_ARCHIVE_ACTIVE_STORY,
        LAUNCH_ON_FOLLOWING_FEED,
        LAUNCH_ON_DM_INBOX,
        FILTER_REELS_CAPTION_KEYWORDS,
        HIDE_LOW_VIEW_REELS,
        HIDE_ALREADY_WATCHED_REELS,
        HIDE_AI_LABELED_REELS,
        HIDE_PAID_PARTNERSHIP_REELS,
        HIDE_LIVES_IN_REELS,
        HIDE_MADE_WITH_EDITS_BADGE,
        FILTER_SPAM_BOT_COMMENTS,
        SHOW_EXACT_POST_TIME,
        SHOW_EXACT_REEL_TIME,
        SHOW_EXACT_STORY_TIME,
        REVEAL_HIDDEN_LIKE_COUNTS,
        SHOW_MUTUAL_FOLLOW_BADGE,
        VIEW_SENT_FOLLOW_REQUESTS,
        JUMP_PROFILE_GRID_TO_DATE,
        DISPLAY_PROFILE_AS_LIST,
        AUTO_EXPAND_LONG_CAPTIONS,
        PRESERVE_POST_CAPTIONS,
        INLINE_COMMENT_SEARCH,
        OPEN_COMMENTS_NO_KEYBOARD,
        PREVENT_COMMENT_TAP_REPLY,
        DISABLE_DOUBLETAP_LIKE,
        DISABLE_SWIPE_TO_CAMERA,
        DISABLE_TAB_SWIPING,
        SWIPE_LEFT_OPEN_PROFILE,
        CONFIRM_PULL_TO_REFRESH,
        SKIP_SAVE_COLLECTIONS_PICKER,
        HIDE_NOTES_TRAY_INBOX,
        HIDE_NOTES_ON_AVATARS,
        SPLIT_NOTES_TRAY_ROWS,
        HIDE_INSTANTS_SHELF,
        HIDE_HIDDEN_DM_REQUESTS,
        HIDE_NEW_MSG_SUGGESTIONS,
        HIDE_STORIES_TRAY_HOME,
        HIDE_HOME_FEED_POSTS,
        HIDE_EXPLORE_MEDIA_GRID,
        HIDE_PROFILE_HIGHLIGHTS,
        HIDE_POST_COMMENTS_SECTION,
        HIDE_POST_CAPTIONS_OVERLAY,
        HIDE_PROFILE_FOLLOWER_COUNTS,
        HIDE_PROFILE_BANNERS_TABS,
        HIDE_SUBTITLE_UNDER_NAMES,
        HIDE_ACTIVITY_BUBBLES,
        HIDE_FEED_LIKE_BUTTONS,
        HIDE_FEED_SAVE_BUTTONS,
        HIDE_REELS_SAVE_BUTTON,
        HIDE_POST_SHARE_BUTTON,
        HIDE_POST_REPOST_BUTTON,
        HIDE_SHARESHEET_GROUP_BTN,
        HIDE_POST_AUDIO_ICON,
        HIDE_REELS_2X_POPUP,
        HIDE_COMMENT_GIFS_EMOJI_ROW,
        HIDE_REELS_COMMENT_BAR,
        HIDE_STORY_REPLY_COMPOSER,
        HIDE_DM_INBOX_SEARCH_BAR,
        CUSTOM_LAUNCHER_ICON,
    )
}
