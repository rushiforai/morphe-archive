/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/shared/MessengerConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Messenger curated 82-patch flagship metadata & feature IDs

package app.zaxor.patches.messenger.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object MessengerConstants {
    const val PACKAGE_NAME = "com.facebook.orca"
    const val EXTENSION_FILE = "extensions/messenger.mpe"

    const val CATEGORY_PRIVACY = "01 · Privacy & Ghost Mode"
    const val CATEGORY_MEDIA = "02 · Media, 4K & Stories"
    const val CATEGORY_CONVERSATIONS = "03 · Conversations & Smart Tools"
    const val CATEGORY_APPEARANCE = "04 · Liquid Glass & Appearance"
    const val CATEGORY_ADS_AI = "05 · Ads & Meta AI"
    const val CATEGORY_DECLUTTER = "06 · Inbox & Tab Declutter"
    const val CATEGORY_TRACKING = "07 · Firewall, Cache & Diagnostics"
    const val CATEGORY_SETUP = "08 · Setup, Clone & Disguise"
    const val CATEGORY_SETTINGS = "00 · Core Settings Hub"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/messenger/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}MessengerRuntime;"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}MessengerSettings;"
    const val SIGNATURE_CLASS = "${EXTENSION_PREFIX}MessengerSignature;"
    const val MEDIA_CLASS = "${EXTENSION_PREFIX}MessengerMediaHelpers;"
    const val CLONE_COMPAT_CLASS = "${EXTENSION_PREFIX}MessengerCloneCompat;"
    const val VOICE_STORY_CLASS = "${EXTENSION_PREFIX}MessengerVoiceAndStoryHelpers;"
    const val PRIVACY_SAFETY_CLASS = "${EXTENSION_PREFIX}MessengerPrivacySafetyHelpers;"
    const val APPEARANCE_NAV_CLASS = "${EXTENSION_PREFIX}MessengerAppearanceNavHelpers;"
    const val SYSTEM_CALLS_CLASS = "${EXTENSION_PREFIX}MessengerSystemAndCallsHelpers;"
    const val PRIVACY_CONTACTS_CLASS = "${EXTENSION_PREFIX}MessengerPrivacyAndContactsHelpers;"
    const val INBOX_CHAT_CLASS = "${EXTENSION_PREFIX}MessengerInboxAndChatHelpers;"
    const val MEDIA_MENUS_CLASS = "${EXTENSION_PREFIX}MessengerMediaAndMenusHelpers;"
    const val APPEARANCE_W3_CLASS = "${EXTENSION_PREFIX}MessengerAppearanceWave3Helpers;"
    const val LINK_CLEANER_CLASS = "${EXTENSION_PREFIX}MessengerLinkCleaner;"
    const val APP_LOCK_CLASS = "${EXTENSION_PREFIX}MessengerAppLock;"
    const val WAVE_V_CLASS = "${EXTENSION_PREFIX}MessengerWaveVHelpers;"
    const val RECALLED_KEEPER_CLASS = "${EXTENSION_PREFIX}MessengerRecalledMessageKeeper;"
    const val PHISHING_GUARD_CLASS = "${EXTENSION_PREFIX}MessengerPhishingGuard;"
    const val TRANSLATOR_CLASS = "${EXTENSION_PREFIX}MessengerTranslatorEngine;"
    const val MEDIA_HD_SAVER_CLASS = "${EXTENSION_PREFIX}MessengerMediaHdSaver;"
    const val AUTO_REPLY_CLASS = "${EXTENSION_PREFIX}MessengerAutoReplyEngine;"
    const val WAVE6_CLASS = "${EXTENSION_PREFIX}MessengerWave6Helpers;"
    const val WAVE7_CLASS = "${EXTENSION_PREFIX}MessengerWave7Helpers;"
    const val WAVE8_CLASS = "${EXTENSION_PREFIX}MessengerWave8Helpers;"
    const val WAVE9_CLASS = "${EXTENSION_PREFIX}MessengerWave9Helpers;"
    const val WAVE10_CLASS = "${EXTENSION_PREFIX}MessengerWave10Helpers;"
    const val WAVE11_CLASS = "${EXTENSION_PREFIX}MessengerWave11Helpers;"
    const val WAVE13_CLASS = "${EXTENSION_PREFIX}MessengerWave13Helpers;"
    const val WAVE14_CLASS = "${EXTENSION_PREFIX}MessengerWave14Helpers;"
    const val WAVE15_CLASS = "${EXTENSION_PREFIX}MessengerWave15Helpers;"
    const val WAVE16_CLASS = "${EXTENSION_PREFIX}MessengerWave16Helpers;"
    const val QUICKSNAP_VAULT_CLASS = "${EXTENSION_PREFIX}MessengerQuicksnapVault;"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.messenger.MessengerSettingsActivity"

    const val APP_CLASS = "Lcom/facebook/messenger/app/MessengerApplication;"
    const val COMPONENT_FACTORY_CLASS = "Lcom/facebook/common/appcomponentfactory/m4a/M4aAppComponentFactory;"
    const val MAIN_ACTIVITY_CLASS = "Lcom/facebook/messenger/neue/MainActivity;"
    const val SETTINGS_HOST_ACTIVITY_CLASS = "Lcom/facebook/messaging/settings/mesettings/surface/MessengerMePreferenceActivity;"
    const val MEDIA_VIEW_FRAGMENT_CLASS = "Lcom/facebook/messaging/media/viewer/fragment/mediaview/MediaViewFragment;"
    const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
    const val THREAD_KEY_TYPE = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
    const val THREAD_SUMMARY_TYPE = "Lcom/facebook/messaging/model/threads/ThreadSummary;"
    const val MESSAGE_TYPE = "Lcom/facebook/messaging/model/messages/Message;"
    const val SECRET_STRING_TYPE = "Lcom/facebook/secure/secrettypes/SecretString;"
    const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"
    const val MEDIA_TRANSCODER = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"

    const val META_CERT_SHA256_API33 =
        "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    const val META_CERT_SHA256_LEGACY =
        "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"
    const val META_CERT_SHA256_PLAY_LINEAGE =
        "3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d"

    val COMPATIBILITY_MESSENGER = Compatibility(
        name = "Messenger",
        packageName = PACKAGE_NAME,
        description = "Meta Messenger 590.0.0.61.199 with KazeXor 200-patch curated flagship suite (238 live Hub controls): Recalled & Edit History Vault, Exact Message Timestamps (HH:mm:ss & timezone), Ephemeral Capture & Stealth Screenshot, Per-Chat Biometric Lock, Scheduled Dispatch, Time-Machine Jump, E2EE Pinned Banner, Floating Video Player, Keyword Shield, VIP Radar, Clean Inbox Anti-Spinner, Inline Translator, Phishing Guard, MediaView HD Saver, Smart Auto-Reply, GPU AGSL iOS 27.3 RC Liquid Glass, Dynamic Call Island, and Aurora Control Hub.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0A66FF,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(META_CERT_SHA256_API33, META_CERT_SHA256_LEGACY, META_CERT_SHA256_PLAY_LINEAGE),
        targets = listOf(
            // Matches official Meta Messenger 590.0.0.61.199 APK minSdkVersion = 28 (Android 9.0+)
            // across all OEMs (Samsung, Xiaomi, Pixel, Oppo, Vivo, etc.)
            AppTarget(version = "590.0.0.61.199", minSdk = 28),
        ),
    )
}

/**
 * All 238 curated flagship Feature IDs synced 1:1 with Java {@code MessengerPatchFeature}
 * (enforced strictly by {@code MessengerExtensionSyncTest}).
 */
internal object MessengerFeatureId {
    // 1. Setup & Coexistence (8)
    const val INSTALL_BESIDE_META_APPS = "install_beside_meta_apps"
    const val RESTORE_TRUST = "restore_trust"
    const val SKIP_PASSKEY_LOGIN = "skip_passkey_login"
    const val KEEP_CHAT_POPUPS = "keep_chat_popups"
    const val CLONE_COMPAT = "clone_compat"
    const val CLONE_INSTALL = "clone_install"
    const val OPEN_SETTINGS_FROM_MENU = "open_settings_from_menu"
    const val SPOOF_PACKAGE_VERSION = "spoof_package_version"

    // 2. Privacy, Ghost Mode & Security (16)
    const val HIDE_READ_RECEIPTS = "hide_read_receipts"
    const val LOCAL_READ_STATE = "local_read_state"
    const val MARK_CHATS_READ_LOCALLY = "mark_chats_read_locally"
    const val MARK_READ_BUTTON = "mark_read_button"
    const val HIDE_TYPING_INDICATOR = "hide_typing_indicator"
    const val HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts"
    const val APPEAR_OFFLINE = "appear_offline"
    const val ANONYMOUS_STORIES = "anonymous_stories"
    const val MESSENGER_APP_LOCK = "messenger_app_lock"
    const val SECURE_CHAT = "secure_chat"
    const val CONFIRM_BEFORE_CALL = "confirm_before_call"
    const val RECORD_CALLS = "record_calls"
    const val CLEAN_TRACKING_URLS = "clean_tracking_urls"
    const val BLOCK_META_AI_CHATS = "block_meta_ai_chats"
    const val SHOW_RECOVERY_CODE = "show_recovery_code"
    const val PRE_SEND_EXIF_SCRUBBER = "pre_send_exif_scrubber"
    const val RECALLED_MESSAGE_VAULT = "recalled_message_vault"
    const val PHISHING_LINK_GUARD = "phishing_link_guard"

    // 3. Ads, Meta AI & Telemetry (11)
    const val HIDE_INBOX_ADS = "hide_inbox_ads"
    const val REMOVE_META_AI = "remove_meta_ai"
    const val HIDE_AI_SUMMARIES = "hide_ai_summaries"
    const val HIDE_AI_STICKERS = "hide_ai_stickers"
    const val HIDE_INBOX_PROMOTIONS = "hide_inbox_promotions"
    const val HIDE_CHAT_PROMOTIONS = "hide_chat_promotions"
    const val HIDE_GROWTH_PROMPTS = "hide_growth_prompts"
    const val DISABLE_AUDIENCE_NETWORK = "disable_audience_network"
    const val BLOCK_ANALYTICS = "block_analytics"
    const val STOP_MQTT_TELEMETRY = "stop_mqtt_telemetry"
    const val STOP_PHONEID_SYNC = "stop_phoneid_sync"

    // 4. Appearance, Liquid Glass iOS 27.3 RC & Chat Heads (19)
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val TRANSLUCENT_CHAT_BARS = "translucent_chat_bars"
    const val FLOATING_TAB_BAR = "floating_tab_bar"
    const val SEE_THROUGH_TAB_BAR = "see_through_tab_bar"
    const val BLUR_BEHIND_MENUS = "blur_behind_menus"
    const val ENABLE_CHAT_HEADS_SPLIT = "enable_chat_heads_split"
    const val MINICHAT_BOUNDS_ROTATION_GUARD = "minichat_bounds_rotation_guard"
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val MATERIAL_YOU_THEME = "material_you_theme"
    const val SCREEN_REFRESH_RATE = "screen_refresh_rate"
    const val SLIDE_CHAT_TRANSITIONS = "slide_chat_transitions"
    const val SWIPE_BETWEEN_TABS = "swipe_between_tabs"
    const val HIDE_TAB_BAR_SCROLLING = "hide_tab_bar_scrolling"
    const val HIDE_TAB_LABELS = "hide_tab_labels"
    const val HIDE_TAB_BADGES = "hide_tab_badges"
    const val HIDE_STORIES_TAB = "hide_stories_tab"
    const val CUSTOM_HOME_HEADER = "custom_home_header"
    const val USE_SYSTEM_EMOJI = "use_system_emoji"
    const val USE_OWN_FONT = "use_own_font"

    // 5. Inbox & Search Declutter (10)
    const val HIDE_FACEBOOK_BUTTONS = "hide_facebook_buttons"
    const val HIDE_PYMK = "hide_pymk"
    const val HIDE_FRIEND_REQUESTS = "hide_friend_requests"
    const val HIDE_STORIES_TRAY = "hide_stories_tray"
    const val HIDE_CREATE_STORY_TILE = "hide_create_story_tile"
    const val HIDE_INSTANTS_BUTTON = "hide_instants_button"
    const val HIDE_CHOSEN_CHATS = "hide_chosen_chats"
    const val HIDE_SEARCH_SUGGESTED = "hide_search_suggested"
    const val HIDE_SEARCH_STRANGERS = "hide_search_strangers"
    const val KEEP_SEARCH_BAR = "keep_search_bar"

    // 6. Conversations & UX (10)
    const val CHAT_PREVIEW_LONG_PRESS = "chat_preview_long_press"
    const val BIGGER_CHAT_PREVIEW = "bigger_chat_preview"
    const val KEEP_TAPS_IN_CHAT_PREVIEW = "keep_taps_in_chat_preview"
    const val PIN_MORE_CHATS = "pin_more_chats"
    const val TYPING_IN_CHAT_LIST = "typing_in_chat_list"
    const val UNSEND_SEVERAL_MESSAGES = "unsend_several_messages"
    const val WRITE_LONGER_NOTES = "write_longer_notes"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val DISABLE_DISAPPEARING_SWIPE = "disable_disappearing_swipe"
    const val BOLD_ITALIC_TEXT = "bold_italic_text"
    const val CONFIRM_BEFORE_LIKE = "confirm_before_like"
    const val INLINE_TRANSLATE = "inline_translate"
    const val SMART_AUTO_REPLY = "smart_auto_reply"
    const val EXACT_MESSAGE_TIMESTAMPS = "exact_message_timestamps"
    const val X0R_EPHEMERAL_CAPTURE = "x0r_ephemeral_capture"
    const val X0R_BLOCK_UPDATE_NAGS = "x0r_block_update_nags"
    const val X0R_FREE_LANDSCAPE = "x0r_free_landscape"
    const val X0R_STORY_FREEZE_END = "x0r_story_freeze_end"
    const val X0R_SILENT_INCOMING_CALLS = "x0r_silent_incoming_calls"
    const val X0R_DEEP_PRIVACY_FIREWALL = "x0r_deep_privacy_firewall"
    const val X0R_PER_CHAT_LOCK = "x0r_per_chat_lock"
    const val X0R_SCHEDULED_DISPATCH = "x0r_scheduled_dispatch"
    const val X0R_THREAD_TIME_JUMP = "x0r_thread_time_jump"
    const val X0R_E2EE_PINNED_BANNER = "x0r_e2ee_pinned_banner"
    const val X0R_UNIVERSAL_VIEW_ONCE = "x0r_universal_view_once"
    const val X0R_INLINE_VIDEO_PIP = "x0r_inline_video_pip"
    const val X0R_CLIPBOARD_IMAGE_PASTE = "x0r_clipboard_image_paste"
    const val X0R_NATIVE_CAMERA_STORY = "x0r_native_camera_story"
    const val X0R_CLEAN_INBOX_SUBTABS = "x0r_clean_inbox_subtabs"
    const val X0R_KEYWORD_SHIELD = "x0r_keyword_shield"
    const val X0R_STRANGER_SEND_GUARD = "x0r_stranger_send_guard"
    const val X0R_VIP_PRESENCE_RADAR = "x0r_vip_presence_radar"
    const val X0R_CUSTOM_CHAT_AUDIO = "x0r_custom_chat_audio"
    const val X0R_ACTION_MENU_EDITOR = "x0r_action_menu_editor"
    const val X0R_BATCH_SELECT_RESTRICTED = "x0r_batch_select_restricted"
    const val X0R_CALL_CAPTIONS_BRIDGE = "x0r_call_captions_bridge"
    const val X0R_SEND_ANY_FILE = "x0r_send_any_file"
    const val X0R_QUICK_MACROS = "x0r_quick_macros"
    const val X0R_VOICE_SPEED_STUDIO = "x0r_voice_speed_studio"
    const val X0R_PRIVACY_BLUR_MODE = "x0r_privacy_blur_mode"
    const val X0R_CUSTOM_WALLPAPER = "x0r_custom_wallpaper"
    const val X0R_AVATAR_HD_VIEWER = "x0r_avatar_hd_viewer"
    const val X0R_DOUBLE_TAP_ACTION = "x0r_double_tap_action"
    const val X0R_SMART_CACHE_CLEANER = "x0r_smart_cache_cleaner"
    const val X0R_CONTACT_NOTES = "x0r_contact_notes"
    const val X0R_MESSAGE_REMINDER = "x0r_message_reminder"
    const val X0R_VAULT_ENCRYPTED_BACKUP = "x0r_vault_encrypted_backup"
    const val X0R_CHAT_FONT_SCALE = "x0r_chat_font_scale"
    const val X0R_AUTO_MUTE_VIDEOS = "x0r_auto_mute_videos"
    const val X0R_CHAT_QUICK_DOCK = "x0r_chat_quick_dock"
    const val X0R_PHOTO_WATERMARK = "x0r_photo_watermark"
    const val X0R_SENSITIVE_LEAK_GUARD = "x0r_sensitive_leak_guard"
    const val X0R_VAULT_HTML_EXPORTER = "x0r_vault_html_exporter"
    // Wave G (10) & Wave H (12) -> 151 total curated patches
    const val X0R_CUSTOM_APP_ICON = "x0r_custom_app_icon"
    const val X0R_META_ONE_APP_ICONS = "x0r_meta_one_app_icons"
    const val X0R_UNLOCK_HIDDEN_FEATURES = "x0r_unlock_hidden_features"
    const val X0R_QUICKSNAP_DAILY_VAULT = "x0r_quicksnap_daily_vault"
    const val X0R_CUSTOM_APP_NAME = "x0r_custom_app_name"
    const val X0R_CUSTOM_ACCENT_COLOR = "x0r_custom_accent_color"
    const val X0R_HIDE_REELS_TAB_BADGE = "x0r_hide_reels_tab_badge"
    const val X0R_COMPACT_INBOX_DENSITY = "x0r_compact_inbox_density"
    const val X0R_HIDE_CHAT_AVATARS_PRIVACY = "x0r_hide_chat_avatars_privacy"
    const val X0R_OLED_STATUS_NAV_BARS = "x0r_oled_status_nav_bars"
    const val X0R_HIDE_ACTIVE_NOW_BAR = "x0r_hide_active_now_bar"
    const val X0R_HIDE_CHANNEL_SUGGESTIONS = "x0r_hide_channel_suggestions"
    const val X0R_HIDE_MARKETPLACE_THREADS = "x0r_hide_marketplace_threads"
    const val X0R_DISABLE_LINK_PREVIEWS = "x0r_disable_link_previews"
    const val X0R_DISABLE_AUTO_PLAY_GIFS = "x0r_disable_auto_play_gifs"
    const val X0R_COPY_WITHOUT_FORMATTING = "x0r_copy_without_formatting"
    const val X0R_INCOGNITO_KEYBOARD = "x0r_incognito_keyboard"
    const val X0R_PREVENT_ACCIDENTAL_VOICE_RECORD = "x0r_prevent_accidental_voice_record"
    const val X0R_KEEP_SCREEN_ON_IN_CHAT = "x0r_keep_screen_on_in_chat"
    const val X0R_BLOCK_AD_ATTRIBUTION_LINKS = "x0r_block_ad_attribution_links"
    const val X0R_VAULT_AUTO_PRUNE_POLICY = "x0r_vault_auto_prune_policy"
    const val X0R_SESSION_DIAGNOSTICS_DASHBOARD = "x0r_session_diagnostics_dashboard"

    // Wave I: Tab Navigation & Layout Studio (14)
    const val X0R_HIDE_NOTIFICATIONS_TAB = "x0r_hide_notifications_tab"
    const val X0R_HIDE_PEOPLE_TAB = "x0r_hide_people_tab"
    const val X0R_SHOW_INSTANTS_TAB = "x0r_show_instants_tab"
    const val X0R_SHOW_MENU_TAB = "x0r_show_menu_tab"
    const val X0R_SHOW_PEOPLE_TAB = "x0r_show_people_tab"
    const val X0R_SHOW_SETTINGS_TAB = "x0r_show_settings_tab"
    const val X0R_THIN_STORY_RINGS = "x0r_thin_story_rings"
    const val X0R_SMALLER_STORIES_ROW = "x0r_smaller_stories_row"
    const val X0R_SQUARE_PROFILE_AVATARS = "x0r_square_profile_avatars"
    const val X0R_INVISIBLE_BUTTONS = "x0r_invisible_buttons"
    const val X0R_CUSTOM_TAB_ICONS = "x0r_custom_tab_icons"
    const val X0R_CAPTION_ABOVE_PHOTO = "x0r_caption_above_photo"
    const val X0R_CLASSIC_EMOJI_DRAWER = "x0r_classic_emoji_drawer"
    const val X0R_KEEP_EMOJI_SEARCH_TAB = "x0r_keep_emoji_search_tab"

    // Wave J: Deep Declutter & KillSwitch Surgeon (19)
    const val X0R_COMPOSER_TOOLS_IN_PLUS = "x0r_composer_tools_in_plus"
    const val X0R_HIDE_AVATAR_STICKERS = "x0r_hide_avatar_stickers"
    const val X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS = "x0r_hide_business_reply_suggestions"
    const val X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS = "x0r_hide_business_typing_suggestions"
    const val X0R_HIDE_CALL_BUTTONS = "x0r_hide_call_buttons"
    const val X0R_HIDE_CHAT_MENU_ITEMS = "x0r_hide_chat_menu_items"
    const val X0R_HIDE_CHAT_MOMENTS = "x0r_hide_chat_moments"
    const val X0R_HIDE_CUSTOMIZE_SHORTCUTS = "x0r_hide_customize_shortcuts"
    const val X0R_HIDE_EVENT_PROMPTS = "x0r_hide_event_prompts"
    const val X0R_HIDE_GAMES_IN_CALLS = "x0r_hide_games_in_calls"
    const val X0R_HIDE_JOINED_COMMUNITIES = "x0r_hide_joined_communities"
    const val X0R_HIDE_MARK_AS_READ_ACTION = "x0r_hide_mark_as_read_action"
    const val X0R_HIDE_BLOCKED_LIST_AVATARS = "x0r_hide_blocked_list_avatars"
    const val X0R_HIDE_PROFILE_MENU_ITEMS = "x0r_hide_profile_menu_items"
    const val X0R_HIDE_RECENT_REELS_SEARCH = "x0r_hide_recent_reels_search"
    const val X0R_HIDE_NEW_MESSAGE_BUTTON = "x0r_hide_new_message_button"
    const val X0R_HIDE_RECENT_PHOTO_CARD = "x0r_hide_recent_photo_card"
    const val X0R_HIDE_YOUR_STORY_SHARE = "x0r_hide_your_story_share"
    const val X0R_DISABLE_QUICKSNAP_SURFACES = "x0r_disable_quicksnap_surfaces"

    // Wave K: Power Utilities, Contacts & Deep Telemetry Firewall (9)
    const val X0R_SEND_INSTANTS_FROM_GALLERY = "x0r_send_instants_from_gallery"
    const val X0R_SHOW_REMOVE_CONTACT = "x0r_show_remove_contact"
    const val X0R_UNLOCK_SECURE_STORAGE_DELETE = "x0r_unlock_secure_storage_delete"
    const val X0R_PATCH_UPDATE_CHECKER = "x0r_patch_update_checker"
    const val X0R_CUSTOM_PHOTOS_PICKER_PKG = "x0r_custom_photos_picker_pkg"
    const val X0R_BLOCK_ATTENTION_LOGGING = "x0r_block_attention_logging"
    const val X0R_BLOCK_INBOX_AD_LOGGING = "x0r_block_inbox_ad_logging"
    const val X0R_BLOCK_LIVE_CONN_LOGGING = "x0r_block_live_conn_logging"
    const val X0R_BLOCK_APPLIST_DEVICE_ID = "x0r_block_applist_device_id"

    // Wave L: Smart Productivity & Media Powerhouse (11)
    const val X0R_VOICE_NOTE_TRANSCRIBER = "x0r_voice_note_transcriber"
    const val X0R_SMART_24MB_VIDEO_COMPRESSOR = "x0r_smart_24mb_video_compressor"
    const val X0R_BANK_PARCEL_EXTRACTOR = "x0r_bank_parcel_extractor"
    const val X0R_DECOY_PIN_PANIC_MODE = "x0r_decoy_pin_panic_mode"
    const val X0R_SMART_INBOX_FILTER = "x0r_smart_inbox_filter"
    const val X0R_STICKER_FLOOD_COLLAPSER = "x0r_sticker_flood_collapser"
    const val X0R_LATE_NIGHT_SEND_GUARD = "x0r_late_night_send_guard"
    const val X0R_CELLULAR_MEDIA_SAVER = "x0r_cellular_media_saver"
    const val X0R_LIVE_COMPOSER_TRANSLATOR = "x0r_live_composer_translator"
    const val X0R_WRONG_CHAT_SEND_GUARD = "x0r_wrong_chat_send_guard"
    const val X0R_VOICE_AUDIO_ROUTE_LOCK = "x0r_voice_audio_route_lock"

    // Wave M: Everyday Power Utilities & Anti-Scam (10)
    const val X0R_SENDER_FOLDER_ORGANIZER = "x0r_sender_folder_organizer"
    const val X0R_UNREAD_DIGEST_STUDIO = "x0r_unread_digest_studio"
    const val X0R_MULTI_PHOTO_PDF_BUNDLER = "x0r_multi_photo_pdf_bundler"
    const val X0R_AUTO_CACHE_HYGIENE = "x0r_auto_cache_hygiene"
    const val X0R_CUSTOM_LOCATION_PIN = "x0r_custom_location_pin"
    const val X0R_ANTI_SCAM_DETECTOR = "x0r_anti_scam_detector"
    const val X0R_DRIVE_TTS_READER = "x0r_drive_tts_reader"
    const val X0R_CALL_DURATION_LEDGER = "x0r_call_duration_ledger"
    const val X0R_SMART_TEXT_FORMATTER = "x0r_smart_text_formatter"
    const val X0R_SCROLL_ANCHOR_LOCK = "x0r_scroll_anchor_lock"
    const val X0R_GMSCORE_PUSH_ROUTING = "x0r_gmscore_push_routing"
    const val X0R_GALLERY_TO_COMPOSER_BRIDGE = "x0r_gallery_to_composer_bridge"

    // Wave N: Cross-Platform Flagship Finale (8 -> 224 total)
    const val X0R_CHROME_CUSTOM_TABS_BRIDGE = "x0r_chrome_custom_tabs_bridge"
    const val X0R_SHOULDER_SURF_NAME_MASK = "x0r_shoulder_surf_name_mask"
    const val X0R_GHOST_EYE_QUICK_SWITCH = "x0r_ghost_eye_quick_switch"
    const val X0R_STORY_AUTO_LOOP_REPLAY = "x0r_story_auto_loop_replay"
    const val X0R_TASKER_AUTOMATION_BRIDGE = "x0r_tasker_automation_bridge"
    const val X0R_SHAKE_TO_LOCK_SHIELD = "x0r_shake_to_lock_shield"
    const val X0R_CHAT_QR_VIETQR_BRIDGE = "x0r_chat_qr_vietqr_bridge"
    const val X0R_DISGUISED_CHAT_SHORTCUT = "x0r_disguised_chat_shortcut"
    const val X0R_IOS_CALL_ISLAND = "x0r_ios_call_island"

    // Wave O: FULL APEX iOS 27.3 RC + Daily Utility Suite (12 -> 237 total)
    const val X0R_IOS_ONGOING_CALL_PILL = "x0r_ios_ongoing_call_pill"
    const val X0R_LIQUID_GLASS_CHAT_BUBBLES = "x0r_liquid_glass_chat_bubbles"
    const val X0R_LIQUID_GLASS_REACTION_PILL = "x0r_liquid_glass_reaction_pill"
    const val X0R_IOS_GLASS_PIN_LOCK = "x0r_ios_glass_pin_lock"
    const val X0R_AURORA_STORY_RINGS = "x0r_aurora_story_rings"
    const val X0R_IOS_MESSAGE_ISLAND = "x0r_ios_message_island"
    const val X0R_VIP_GROUP_KEYWORD_FILTER = "x0r_vip_group_keyword_filter"
    const val X0R_STRANGER_CALL_SHIELD = "x0r_stranger_call_shield"
    const val X0R_DRIVING_GAMING_RESPONDER = "x0r_driving_gaming_responder"
    const val X0R_CROSS_APP_REF_PIN = "x0r_cross_app_ref_pin"
    const val X0R_SENSITIVE_RECALL_TIMER = "x0r_sensitive_recall_timer"
    const val X0R_STORAGE_CHAT_INSIGHTS = "x0r_storage_chat_insights"
    const val X0R_IOS_TAPTIC_HAPTICS = "x0r_ios_taptic_haptics"

    // 7. Media & Voice (9)
    const val ORIGINAL_PHOTO_QUALITY = "original_photo_quality"
    const val ORIGINAL_VIDEO_PASSTHROUGH = "original_video_passthrough"
    const val FIX_XHE_AUDIO_VIDEO = "fix_xhe_audio_video"
    const val FIX_CHAT_HEAD_VIDEO = "fix_chat_head_video"
    const val FIX_PHOTOS_PICKER = "fix_photos_picker"
    const val SAVE_ANY_STORY = "save_any_story"
    const val SAVE_VOICE_BUTTON = "save_voice_button"
    const val SAVE_VOICE_MESSAGES = "save_voice_messages"
    const val MEDIA_VIEW_HD_SAVER = "media_view_hd_saver"
    const val MOBILECONFIG_DEV_LAB = "mobileconfig_dev_lab"
}
