// patches/src/main/kotlin/app/zaxor/patches/discord/shared/DiscordConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Discord X0R constants & 218 Feature IDs (Wave V)

package app.zaxor.patches.discord.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object DiscordConstants {
    const val PACKAGE_NAME = "com.discord"
    const val EXTENSION_FILE = "extensions/discord.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/discord/"

    /**
     * Verified official Discord signing certificate SHA-256 (verified against stock 356.11 - Stable).
     */
    const val DISCORD_CERT_SHA256 =
        "3c39d23ccaa9f0c2014c81cf065c8791df18e5890f15f6a66270e5e4f8bfa113"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/discord/DiscordRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/discord/DiscordSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/discord/DiscordHooks;"
    const val NATIVE_WAVE_O_CLASS = "Lapp/zaxor/extension/discord/DiscordNativeWaveO;"
    const val GIF_PAUSE_CLASS = "Lapp/zaxor/extension/discord/DiscordGifGridPause;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.discord.DiscordSettingsActivity"

    const val MAIN_APPLICATION_DESC = "Lcom/discord/MainApplication;"
    const val MAIN_ACTIVITY_DESC = "Lcom/discord/main/MainActivity;"
    const val FILE_MODULE_DESC = "Lcom/discord/file_manager/FileModule;"
    const val SECURITY_KEY_MODULE_DESC = "Lcom/discord/security_key/SecurityKeyManagerModule;"
    const val AUDIO_PLAYER_MODULE_DESC = "Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerModule;"
    const val FAST_IMAGE_MANAGER_DESC = "Lcom/discord/image/fast_image/react/FastImageViewManager;"
    const val MEDIA_VIEW_DESC = "Lcom/discord/chat/presentation/message/view/MediaView;"
    const val PROMISE_DESC = "Lcom/facebook/react/bridge/Promise;"
    const val CALLBACK_DESC = "Lcom/facebook/react/bridge/Callback;"
    const val READABLE_ARRAY_DESC = "Lcom/facebook/react/bridge/ReadableArray;"
    const val READABLE_MAP_DESC = "Lcom/facebook/react/bridge/ReadableMap;"
    const val WRITABLE_MAP_DESC = "Lcom/facebook/react/bridge/WritableMap;"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Telemetry"
    const val CATEGORY_CLEAN_UI = "Clean UI & Anti-Upsell"
    const val CATEGORY_CHAT = "Chat & Productivity"
    const val CATEGORY_VOICE_MEDIA = "Voice, Media & Performance"
    const val CATEGORY_SYSTEM = "Display, Security & System"

    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = PACKAGE_NAME,
        description = "Customize Discord with Discord X0R Wave V Superset (219 patches, Aurora X0R Global Hub): Native & JS Privacy/Telemetry/Sentry/JankStats/TTI/Ads/AppsFlyer blocking & Token Leak Shield, Clean UI & Custom Theming (Material You, Custom JSON Themes, System Font/Emoji, Highlight Gutter, Remove Anything, Wallpapers, Icon Packs, Dyslexia Bionic Mode, Focus Workspaces, Mute Keywords & Long Messages, Compact Thread/Forum Cards, Zero-Clutter Member Sidebar), Chat & Navigation Productivity (Read All, Pin DMs, Favorites, MRU Switcher, Ctrl+K Omni-Switcher, Offline Digest, Offline Cached Exporter, Scrollable Expandable Bar, Typing Bar Avatars Cap, Crash-Safe Drafts IO, Markdown Table CSV Copy, Channel Mute Presets, Per-Channel Quiet Filter, Detailed Reactors Sheet, Role Quick Copy, Quick Pin/Thread Jump Bar, Offline Channel Notes, Char Counter, Translate, Code/Embed Copy, Reminders, Staff/Timeout/Device/Pronoun/Timezone tags), Voice & Media (Bluetooth A2DP Call Clarity, Voice RTT Health HUD, Muted Voice Join/Speak Reminder, Pre-Join Voice Participant Count Badge, Cumulative Local Voice Time Tracker, Post-Call Summary Card, Voice Audio Clipping Guard, Video PiP, Android 14-17 Screenshare FGS Fix, Auto-Compress, Audio-to-Voice-Message, Volume Boost, Krisp Fullband, Call Wellness, Voice Mono/Spike Guard, Volume-Key Push-to-Mute, Metered Data Saver, Thermal Governor), and System (AMOLED Pure Black, OLED Burn-In Guard, Biometric/PIN App Lock, Encrypted Local Vault, Built-in Hermes Bundle Pinning, Passkey Re-sign Hint, Side-by-Side Clone). 100% non-root, zero paid-Nitro bypasses, zero Account-Risk ToS exploits.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5865F2,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(DISCORD_CERT_SHA256),
        targets = listOf(
            AppTarget(
                version = "356.11 - Stable",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 356011,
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

internal object DiscordFeatureId {
    // 1. Privacy & Telemetry (Baseline 13 + Wave O 11 = 24)
    const val BLOCK_ANALYTICS = "block_analytics"
    const val BLOCK_CRASH_REPORTING = "block_crash_reporting"
    const val BLOCK_JANK_TTI_TELEMETRY = "block_jank_tti_telemetry"
    const val BLOCK_ADS_ATTRIBUTION = "block_ads_attribution"
    const val CLEAN_TRACKING_LINKS = "clean_tracking_links"
    const val REVEAL_MASKED_LINKS = "reveal_masked_links"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val ANONYMOUS_FILE_NAMES = "anonymous_file_names"
    const val INVITE_GUARD = "invite_guard"
    const val MENTION_GUARD = "mention_guard"
    const val DUPLICATE_SEND_GUARD = "duplicate_send_guard"
    const val CAPS_LOCK_GUARD = "caps_lock_guard"
    const val CLEAN_COPIED_LINKS = "clean_copied_links"
    // Wave O Privacy & Guards (+11)
    const val INVITE_LINK_INSPECTOR = "invite_link_inspector"
    const val REMOVED_CONNECTION_ALERTS = "removed_connection_alerts"
    const val SAFE_SCREENSHOTS_REDACTOR = "safe_screenshots_redactor"
    const val CONFIRM_LEAVE_GROUP_DM = "confirm_leave_group_dm"
    const val UNFRIEND_REQUEST_GUARD = "unfriend_request_guard"
    const val PII_SEND_GUARD_RAIL = "pii_send_guard_rail"
    const val LONG_MESSAGE_GUARD = "long_message_guard"
    const val AUTO_SPOILER_UPLOADS = "auto_spoiler_uploads"
    const val ALWAYS_TRUST_LINKS_FILES = "always_trust_links_files"
    const val QUICK_PRIVACY_PANEL = "quick_privacy_panel"
    const val CLIPBOARD_SMART_PASTE = "clipboard_smart_paste"

    // 2. Clean UI & Anti-Upsell (Baseline 15 + Wave O 19 = 34)
    const val HIDE_NITRO_UPSELLS = "hide_nitro_upsells"
    const val HIDE_GIFT_BUTTON = "hide_gift_button"
    const val HIDE_QUEST_BANNER = "hide_quest_banner"
    const val HIDE_COSMETICS_FLAIR = "hide_cosmetics_flair"
    const val HIDE_BLOCKED_MESSAGES = "hide_blocked_messages"
    const val HIDE_SYSTEM_MESSAGES = "hide_system_messages"
    const val CLEAN_CHANNEL_NAMES = "clean_channel_names"
    const val ALWAYS_EXPAND_BIOS = "always_expand_bios"
    const val COLLAPSE_FOLDERS_ON_LAUNCH = "collapse_folders_on_launch"
    const val REDUCE_CHAT_ANIMATIONS = "reduce_chat_animations"
    const val FREEZE_ANIMATED_STICKERS = "freeze_animated_stickers"
    const val SUPPRESS_LINK_EMBEDS = "suppress_link_embeds"
    const val HIDE_SERVER_ONBOARDING = "hide_server_onboarding"
    const val SKIP_PIN_CONFIRMATION = "skip_pin_confirmation"
    const val HIDE_TYPING_CLUTTER = "hide_typing_clutter"
    // Wave O Clean UI, Layout & Accessibility (+20)
    const val MESSAGE_HIGHLIGHT_GUTTER = "message_highlight_gutter"
    const val CLEAN_COMPOSER_BUTTONS = "clean_composer_buttons"
    const val REMOVE_ANYTHING_EDITOR = "remove_anything_editor"
    const val LANDSCAPE_FULLSCREEN_CHAT = "landscape_fullscreen_chat"
    const val CUSTOM_CHAT_WALLPAPERS = "custom_chat_wallpapers"
    const val CUSTOM_ICON_PACKS = "custom_icon_packs"
    const val CLEAN_USERNAME_FLAIR = "clean_username_flair"
    const val SHOW_ME_YOUR_NAME = "show_me_your_name"
    const val HEADER_SERVER_CLOCK = "header_server_clock"
    const val BETTER_YOU_BAR = "better_you_bar"
    const val BETTER_FRIEND_LIST_COUNTER = "better_friend_list_counter"
    const val BANNERS_IN_DND = "banners_in_dnd"
    const val ACCORDION_SERVER_FOLDERS = "accordion_server_folders"
    const val EDIT_SERVERS_LOCALLY = "edit_servers_locally"
    const val HIDE_SINGLE_MESSAGE_LOCAL = "hide_single_message_local"
    const val SKIP_BLOCK_IGNORE_CONFIRM = "skip_block_ignore_confirm"
    const val DYSLEXIA_READING_MODE = "dyslexia_reading_mode"
    const val FOCUS_WORKSPACE_MODE = "focus_workspace_mode"
    const val PER_CHANNEL_DENSITY = "per_channel_density"
    const val MUTE_KEYWORDS_LONG_MESSAGES = "mute_keywords_long_messages"

    // 3. Chat & Productivity (Baseline 19 + Wave O 55 = 74)
    const val FIX_SOCIAL_EMBEDS = "fix_social_embeds"
    const val SPLIT_LONG_MESSAGES = "split_long_messages"
    const val SEND_SAFETY_GUARD = "send_safety_guard"
    const val CONFIRM_CALLS_REACTIONS = "confirm_calls_reactions"
    const val QUICK_DELETE_MESSAGES = "quick_delete_messages"
    const val QUIET_REPLIES_DEFAULT = "quiet_replies_default"
    const val SNOWFLAKE_CREATION_DATES = "snowflake_creation_dates"
    const val PERSISTENT_DRAFTS = "persistent_drafts"
    const val LOCAL_BOOKMARKS_FILTER = "local_bookmarks_filter"
    const val TIMESTAMP_SHORTCUTS = "timestamp_shortcuts"
    const val CAPITALIZE_FIRST_LETTER = "capitalize_first_letter"
    const val EMOTICONS_TO_EMOJI = "emoticons_to_emoji"
    const val TIDY_OUTGOING_TEXT = "tidy_outgoing_text"
    const val CLAMP_REPEATED_CHARS = "clamp_repeated_chars"
    const val DICE_AND_COIN_SHORTCUTS = "dice_and_coin_shortcuts"
    const val SPOILER_WRAP_SHORTCUT = "spoiler_wrap_shortcut"
    const val QUICK_REPLY_SNIPPETS = "quick_reply_snippets"
    const val SILENT_MESSAGES_DEFAULT = "silent_messages_default"
    const val COPY_WITH_METADATA = "copy_with_metadata"
    // Wave O Navigation, Presentation, Composer, Actions & Innovations (+55)
    const val CUSTOM_STATUS_PRESETS = "custom_status_presets"
    const val READ_ALL_BUTTON = "read_all_button"
    const val JUMP_TO_FIRST_MESSAGE = "jump_to_first_message"
    const val PIN_DMS_TO_TOP = "pin_dms_to_top"
    const val PINNED_FAVORITE_CHANNELS = "pinned_favorite_channels"
    const val RECENT_CHANNELS_SWITCHER = "recent_channels_switcher"
    const val UNREAD_MENTIONS_INBOX = "unread_mentions_inbox"
    const val LOCAL_USER_NICKNAMES = "local_user_nicknames"
    const val EXACT_MESSAGE_TIMESTAMPS = "exact_message_timestamps"
    const val SHOW_STAFF_TAGS = "show_staff_tags"
    const val SHOW_TIMEOUT_DURATION = "show_timeout_duration"
    const val SHOW_DEVICE_INDICATORS = "show_device_indicators"
    const val SHOW_USER_PRONOUNS = "show_user_pronouns"
    const val PERSONAL_NOTE_BADGES = "personal_note_badges"
    const val USER_LOCAL_TIMEZONES = "user_local_timezones"
    const val FULL_TYPING_USERNAMES = "full_typing_usernames"
    const val TYPING_BAR_AVATARS = "typing_bar_avatars"
    const val FIX_UNKNOWN_MENTIONS = "fix_unknown_mentions"
    const val EXPAND_MESSAGE_BAR = "expand_message_bar"
    const val LIVE_CHAR_COUNTER = "live_char_counter"
    const val DOUBLE_TAP_GESTURES = "double_tap_gestures"
    const val CLICKABLE_COMPOSER_MENTIONS = "clickable_composer_mentions"
    const val CUSTOM_TEXT_MACROS = "custom_text_macros"
    const val QUICK_TEXT_TRANSFORMS = "quick_text_transforms"
    const val TIMESTAMP_BUILDER_SHEET = "timestamp_builder_sheet"
    const val TRANSLATE_INCOMING_MESSAGES = "translate_incoming_messages"
    const val TRANSLATE_OUTGOING_MESSAGES = "translate_outgoing_messages"
    const val CUSTOM_WAVE_MESSAGE = "custom_wave_message"
    const val COPY_CODE_BLOCKS = "copy_code_blocks"
    const val COPY_MESSAGE_EMBEDS = "copy_message_embeds"
    const val SELECTIVE_COPY_QUOTE = "selective_copy_quote"
    const val SHARE_MESSAGE_QUOTE = "share_message_quote"
    const val MESSAGE_LINKS_LIST = "message_links_list"
    const val SEARCH_MESSAGE_WEB = "search_message_web"
    const val PREVIEW_MESSAGE_LINKS = "preview_message_links"
    const val EDIT_MESSAGE_LOCAL = "edit_message_local"
    const val MESSAGE_REMINDERS = "message_reminders"
    const val OFFLINE_CHAT_EXPORTER = "offline_chat_exporter"
    const val COPY_PROFILE_BIOS = "copy_profile_bios"
    const val COPY_PROFILE_DETAILS = "copy_profile_details"
    const val MUTUAL_GROUP_DMS = "mutual_group_dms"
    const val PERMISSIONS_VIEWER = "permissions_viewer"
    const val ROLE_INFO_MEMBERS = "role_info_members"
    const val SERVER_INFO_MEMBER_COUNT = "server_info_member_count"
    const val VIEW_RAW_JSON_DATA = "view_raw_json_data"
    const val KEYWORD_HIGHLIGHT_ALERTS = "keyword_highlight_alerts"
    const val USER_ACTIVITY_NOTIFS = "user_activity_notifs"
    const val MOD_PAUSE_INVITES = "mod_pause_invites"
    const val LOCAL_ACTIVITY_TRACKERS = "local_activity_trackers"
    const val DIRECT_FRIEND_INVITES = "direct_friend_invites"
    const val LOCAL_MILESTONES_SOCIAL = "local_milestones_social"
    const val LOCAL_CHANNEL_DIGEST = "local_channel_digest"
    const val MOBILE_QUICK_SWITCHER = "mobile_quick_switcher"
    const val COMPOSER_MARKDOWN_PREVIEW = "composer_markdown_preview"
    const val ONE_HANDED_ERGONOMICS = "one_handed_ergonomics"

    // 4. Voice, Media & Performance (Baseline 15 + Wave O 30 = 45)
    const val PAUSE_GIF_PICKER = "pause_gif_picker"
    const val KEEP_MEDIA_PLAYING = "keep_media_playing"
    const val FULL_RES_IMAGES = "full_res_images"
    const val AUTO_MUTE_VOICE_JOIN = "auto_mute_voice_join"
    const val VOICE_CALL_TIMER_ALERT = "voice_call_timer_alert"
    const val PREVENT_AFK_DISCONNECT = "prevent_afk_disconnect"
    const val ANIMATION_SPEED_BOOST = "animation_speed_boost"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val AUTO_MUTE_NEW_SERVERS = "auto_mute_new_servers"
    const val LEAVE_EMPTY_VOICE = "leave_empty_voice"
    const val LEAVE_WHEN_DEAFENED = "leave_when_deafened"
    const val QUIET_CALL_NOTIFICATIONS = "quiet_call_notifications"
    const val OPEN_SPOTIFY_IN_APP = "open_spotify_in_app"
    const val PASTEL_ROLE_COLORS = "pastel_role_colors"
    // Wave O Voice, Media, Performance & Governors (+30)
    const val BLUETOOTH_A2DP_CLARITY = "bluetooth_a2dp_clarity"
    const val BACKGROUND_MEDIA_PIP = "background_media_pip"
    const val COMPRESS_LARGE_UPLOADS = "compress_large_uploads"
    const val AUDIO_TO_VOICE_MESSAGE = "audio_to_voice_message"
    const val SCREENSHARE_FGS_COMPAT_FIX = "screenshare_fgs_compat_fix"
    const val REANIMATED_SMOOTH_ENGINE = "reanimated_smooth_engine"
    const val SAVE_MESSAGE_ATTACHMENTS = "save_message_attachments"
    const val DOWNLOAD_VOICE_MESSAGES = "download_voice_messages"
    const val SAVE_PROFILE_SERVER_MEDIA = "save_profile_server_media"
    const val BROWSE_SAVE_EXPRESSIONS = "browse_save_expressions"
    const val REVERSE_IMAGE_SEARCH = "reverse_image_search"
    const val FAVOURITE_ANY_MEDIA = "favourite_any_media"
    const val BRING_BACK_TENOR_GIFS = "bring_back_tenor_gifs"
    const val PICKER_FILE_SIZES = "picker_file_sizes"
    const val COPY_SPOTIFY_TRACK_ART = "copy_spotify_track_art"
    const val VOICE_VOLUME_BOOST = "voice_volume_boost"
    const val VOICE_CHANNEL_OPTIONS = "voice_channel_options"
    const val PREVENT_VOICE_NOTE_CANCEL = "prevent_voice_note_cancel"
    const val VOICE_SLEEP_TIMER = "voice_sleep_timer"
    const val CALL_HAPTIC_VIBRATION = "call_haptic_vibration"
    const val VOICE_JOIN_LEAVE_ALERTS = "voice_join_leave_alerts"
    const val VOICE_CALL_WELLNESS = "voice_call_wellness"
    const val FORCE_KRISP_FULLBAND = "force_krisp_fullband"
    const val VOICE_CHANNEL_STATUS_EDITOR = "voice_channel_status_editor"
    const val LIVE_VOICE_CALL_TIMER = "live_voice_call_timer"
    const val PERFORMANCE_SPEED_BOOSTER = "performance_speed_booster"
    const val METERED_DATA_SAVER = "metered_data_saver"
    const val THERMAL_BATTERY_GOVERNOR = "thermal_battery_governor"
    const val VOICE_ACCESSIBILITY_AUDIO = "voice_accessibility_audio"
    const val HARDWARE_KEY_VOICE_MUTE = "hardware_key_voice_mute"

    // 5. Display, Security & System (Baseline 11 + Wave O 10 = 21)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val PIN_BUILTIN_BUNDLE = "pin_builtin_bundle"
    const val PASSKEY_RESIGN_HINT = "passkey_resign_hint"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val CUSTOM_BRANDING = "custom_branding"
    const val CRASH_GUARD_CLEANER = "crash_guard_cleaner"
    // Wave O Native Appearance, Diagnostics & Security (+10)
    const val CUSTOM_FONT_OVERRIDE = "custom_font_override"
    const val SYSTEM_EMOJI_OVERRIDE = "system_emoji_override"
    const val MATERIAL_YOU_COLORS = "material_you_colors"
    const val CUSTOM_JSON_THEMES = "custom_json_themes"
    const val SCHEDULED_QUIET_HOURS = "scheduled_quiet_hours"
    const val CUSTOM_IDLE_TIMEOUT = "custom_idle_timeout"
    const val STARTUP_MEMORY_UPLOAD_PROFILER = "startup_memory_upload_profiler"
    const val ENHANCED_DEV_MODE = "enhanced_dev_mode"
    const val OLED_BURNIN_GUARD = "oled_burnin_guard"
    const val LOCAL_ENCRYPTED_VAULT = "local_encrypted_vault"

    // 6. Wave P Fresh fifix 0.1.17 Upstream Sync & Original Innovations (+7)
    const val SCROLLABLE_EXPANDED_BAR = "scrollable_expanded_bar"
    const val TYPING_AVATARS_CLDR_CAP = "typing_avatars_cldr_cap"
    const val PERSISTENT_DRAFTS_SAFE_IO = "persistent_drafts_safe_io"
    const val CHANNEL_MUTE_TIMER_PRESETS = "channel_mute_timer_presets"
    const val VOICE_BITRATE_HEALTH_HUD = "voice_bitrate_health_hud"
    const val MARKDOWN_TABLE_COPY_EXPORT = "markdown_table_copy_export"
    const val CLIPBOARD_TOKEN_LEAK_SHIELD = "clipboard_token_leak_shield"

    // 7. Wave V Bettercord/Fifix/JaPatch Parity & Original Innovations (+12)
    const val DETAILED_MESSAGE_REACTORS = "detailed_message_reactors"
    const val MUTED_VOICE_JOIN_REMINDER = "muted_voice_join_reminder"
    const val VOICE_PARTICIPANT_COUNT_BADGE = "voice_participant_count_badge"
    const val CUMULATIVE_VOICE_TIME_LEDGER = "cumulative_voice_time_ledger"
    const val POST_CALL_VOICE_SUMMARY = "post_call_voice_summary"
    const val ROLE_OPTIONS_QUICK_COPY = "role_options_quick_copy"
    const val PER_CHANNEL_QUIET_FILTER = "per_channel_quiet_filter"
    const val COMPACT_THREAD_FORUM_CARDS = "compact_thread_forum_cards"
    const val QUICK_PIN_THREAD_JUMP_BAR = "quick_pin_thread_jump_bar"
    const val VOICE_AUDIO_CLIPPING_GUARD = "voice_audio_clipping_guard"
    const val OFFLINE_CHANNEL_NOTES = "offline_channel_notes"
    const val COMPACT_MEMBER_SIDEBAR = "compact_member_sidebar"
}
