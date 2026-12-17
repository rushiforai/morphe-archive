/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java
// Java / Android API 26+ / 250-feature registry synced 1:1 with Kotlin InstagramFeatureId

package app.zaxor.extension.instagram;

public enum InstagramPatchFeature {
    SETTINGS_HUB("ig_settings_hub", "Settings", "Instagram X0R Aurora Hub", "Trung tâm cài đặt Instagram X0R", true),
    GHOST_STORY_VIEWER("ig_ghost_story_viewer", "Privacy", "Ghost Story Viewer", "Xem Story ẩn danh (chặn đã xem)", false),
    GHOST_DM_READ_RECEIPT("ig_ghost_dm_read_receipt", "Privacy", "Ghost DM Read-Receipt", "Chặn báo Đã Xem tin nhắn DM", false),
    STEALTH_DM_TYPING("ig_stealth_dm_typing", "Privacy", "Stealth DM Typing", "Ẩn trạng thái đang gõ tin nhắn", false),
    EPHEMERAL_SCREENSHOT_SHIELD("ig_ephemeral_screenshot_shield", "Privacy", "Screenshot Alert Shield", "Chặn báo chụp màn hình tin nhắn tự hủy", false),
    SPONSORED_FEED_REELS("ig_sponsored_feed_reels", "Ads & Feed", "Sponsored Feed & Reels Stripper", "Lọc bài quảng cáo Feed & Reels", true),
    META_AI_PURGE("ig_meta_ai_purge", "Ads & Feed", "Meta AI Surface Purge", "Ẩn Meta AI, nút nổi & gợi ý AI", true),
    THREADS_SUPPRESSOR("ig_threads_suppressor", "Ads & Feed", "Threads Cross-Promo Suppressor", "Ẩn gợi ý & quảng cáo chéo Threads", true),
    SUGGESTED_FOLLOW_HIDER("ig_suggested_follow_hider", "Ads & Feed", "Suggested Posts & Follow Hider", "Ẩn bài gợi ý & nút Theo dõi thừa", false),
    REELS_TAB_DECLUTTER("ig_reels_tab_declutter", "Ads & Feed", "Reels Tab Declutter", "Ẩn tab Reels & giảm xao nhãng", false),
    CLEAN_SHARE_URLS("ig_clean_share_urls", "Privacy", "Clean Share Tracking URLs", "Tẩy tham số igsh/utm khỏi link chia sẻ", true),
    ZERO_AD_ID_TELEMETRY("ig_zero_ad_id_telemetry", "Privacy", "Zero Ad ID & Telemetry", "Chặn Advertising ID & telemetry", true),
    TRUE_BLACK_OLED("ig_true_black_oled", "Appearance", "True Black OLED Surface", "Nền đen tuyệt đối #000000 OLED", false),
    OLED_BEDTIME_VEIL("ig_oled_bedtime_veil", "Appearance", "OLED Bedtime Veil", "Lớp phủ dịu mắt ban đêm OLED", false),
    REFRESH_120HZ("ig_refresh_120hz", "Appearance", "120Hz Smooth Scroll Lock", "Khóa tần số quét 120Hz mượt mà", true),
    CUSTOM_FONT_SCALE("ig_custom_font_scale", "Appearance", "Custom Font Scale Studio", "Tùy chỉnh cỡ chữ & tỷ lệ hiển thị", false),
    KEEP_SCREEN_AWAKE("ig_keep_screen_awake", "Playback", "Keep Screen Awake", "Giữ sáng màn hình khi xem Reels/Story", false),
    DOUBLE_BACK_EXIT("ig_double_back_exit", "Playback", "Double-Back Exit Guard", "Chống thoát nhầm (nhấn Back 2 lần)", false),
    MUTE_UI_HAPTICS("ig_mute_ui_haptics", "Playback", "Mute Heart & UI Haptics", "Tắt rung phản hồi khi thả tim/chạm", false),
    REELS_TOUCH_LOCK_VOL("ig_reels_touch_lock_vol", "Playback", "Reels Touch Lock & Vol Controls", "Khóa cảm ứng Reels & nút âm lượng", false),
    AUDIO_CLARITY_EQ("ig_audio_clarity_eq", "Audio & Focus", "Audio Clarity 5-Band EQ", "Cân bằng âm thanh 5 băng tần & tăng âm", false),
    EAR_HEALTH_CEILING("ig_ear_health_ceiling", "Audio & Focus", "Ear Health Volume Ceiling", "Giới hạn âm lượng bảo vệ thính giác", false),
    NOISY_AUTO_PAUSE("ig_noisy_auto_pause", "Audio & Focus", "Noisy Disconnect Auto-Pause", "Tự dừng phát khi rút tai nghe/Bluetooth", false),
    DOOMSCROLL_CURFEW("ig_doomscroll_curfew", "Audio & Focus", "Doomscroll Timer & Curfew", "Nhắc nghỉ cuộn Reels & giới nghiêm đêm", false),
    CAPTION_HASHTAG_VAULT("ig_caption_hashtag_vault", "Studios", "Offline Caption & Hashtag Vault", "Kho lưu Caption & Hashtag ngoại tuyến", true),
    BIOMETRIC_PIN_LOCK("ig_biometric_pin_lock", "Security", "Biometric & PBKDF2 PIN Lock", "Khóa ứng dụng bằng mã PIN PBKDF2", false),
    RECENTS_PRIVACY_SHIELD("ig_recents_privacy_shield", "Security", "Recents Thumbnail Shield", "Ẩn nội dung màn hình đa nhiệm", false),
    PROXY_ROUTER("ig_proxy_router", "Security", "Per-App HTTP & SOCKS5 Proxy", "Định tuyến Proxy HTTP/SOCKS5 riêng", false),
    CLONE_PACKAGE("ig_clone_package", "Setup", "Side-by-Side Clone Package", "Cài song song (com.instagram.android.x0r)", false),
    CUSTOM_APP_NAME("ig_custom_app_name", "Setup", "Custom Instagram App Name", "Đổi tên hiển thị ứng dụng Instagram", false),
    PLAY_STORE_UPDATE_SHIELD("ig_play_store_update_shield", "Setup", "Play Store Update Shield", "Chặn Google Play tự ghi đè bản vá", false),
    MOBILECONFIG_DEV_LAB("ig_mobileconfig_dev_lab", "Settings", "MobileConfig & Internal Dev Lab", "Phòng Lab MobileConfig & Cờ Ẩn Dev", false),
    HD_MEDIA_AVATAR_SAVER("ig_hd_media_avatar_saver", "Studios", "HD Media, Reels, Story & Avatar Saver", "Tải Ảnh, Reels, Story & Avatar HD", false),
    REELS_SPEED_STORY_FREEZE("ig_reels_speed_story_freeze", "Playback", "Reels Speed (0.5x–2.5x) & Story Freeze", "Tốc độ Reels & Đóng băng Story", false),
    ACCIDENTAL_ACTION_GUARD("ig_accidental_action_guard", "Privacy", "Accidental Like, Follow & Call Guard", "Khiên chống bấm nhầm Tim/Follow/Gọi", false),
    COPY_TRANSLATE_STUDIO("ig_copy_translate_studio", "Studios", "Bio, Comment Copy & Inline Translator", "Sao chép Bio/Comment & Dịch nhanh", false),
    RECALLED_DM_VIEWONCE_VAULT("ig_recalled_dm_viewonce_vault", "Privacy", "Recalled DM Vault & View-Once Archive", "Kho DM Thu hồi & Lưu View-Once", false),
    REELS_AUTO_MUTE("ig_reels_auto_mute", "Playback", "Reels Auto-Mute & Volume Guard", "Tự tắt tiếng Reels khi mới mở", false),
    HIGH_RES_UPLOAD_BOOST("ig_high_res_upload_boost", "Studios", "High-Res Media Upload Enabler", "Bật tải lên Reels/Story độ nét cao", false),
    CLIPBOARD_LINK_SANITIZER("ig_clipboard_link_sanitizer", "Privacy", "Clipboard Link Auto-Sanitizer", "Tự tẩy tracking khi copy link IG", false),
    EXPLORE_SEARCH_PURGE("ig_explore_search_purge", "Ads & Feed", "Explore & Search History Purge", "Dọn rác Explore & chặn lịch sử tìm kiếm", false),
    HARDWARE_AV1_DECODE("ig_hardware_av1_decode", "Playback", "Hardware AV1/HEVC Reels Decode", "Ưu tiên giải mã phần cứng AV1/HEVC", false),
    ANONYMOUS_LIVE_INSTANTS("ig_anonymous_live_instants", "Privacy", "Anonymous Live & Instants Shield", "Xem Live & Instants ẩn danh", false),
    STEALTH_ACTIVE_STATUS("ig_stealth_active_status", "Privacy", "Stealth Active Status & Online Ledger", "Ẩn trạng thái Online & nhật ký hoạt động", false),
    WATCH_FEED_HISTORY_BLOCKER("ig_watch_feed_history_blocker", "Privacy", "Watch & Feed History Blocker", "Chặn gửi lịch sử xem Reels/Feed/Blend", false),
    MANUAL_POST_REPLY_SEEN("ig_manual_post_reply_seen", "Privacy", "Manual & Post-Reply Read Receipts", "Chỉ báo đã xem sau khi trả lời/thủ công", false),
    GHOST_MODE_ACTION_LOCK("ig_ghost_mode_action_lock", "Privacy", "Ghost Mode Accidental Action Lock", "Khóa bấm nhầm Tim/Reply khi bật Ghost", false),
    ALLOW_SCREENSHOTS_UNLOCK("ig_allow_screenshots_unlock", "Security", "Screenshot & Flag-Secure Unlocker", "Gỡ chặn chụp màn hình (FLAG_SECURE)", false),
    INBOX_LOCK_HIDDEN_THREADS("ig_inbox_lock_hidden_threads", "Security", "Inbox-Only Lock & Hidden Threads", "Khóa riêng hộp thư DM & ẩn đoạn chat", false),
    DM_VOICE_AND_MEDIA_SAVER("ig_dm_voice_and_media_saver", "Studios", "DM Voice Speed & Media Saver", "Tốc độ Voice DM & tải Voice/Ảnh/Video DM", false),
    DM_MACROS_AND_BOOKMARKS("ig_dm_macros_and_bookmarks", "Studios", "DM Quick-Reply Macros & Bookmarks", "Lệnh tắt /macro, ghim chat & lưu tin DM", false),
    DM_ANTIPHISH_CALL_BLOCKER("ig_dm_antiphish_call_blocker", "Security", "DM Anti-Phishing & Call Blocker", "Chống link lừa đảo, chặn gọi & Vanish", false),
    FORCE_SDR_ANTI_HDR("ig_force_sdr_anti_hdr", "Appearance", "Force SDR & Anti-HDR Brightness Guard", "Ép SDR & chặn tự đẩy max sáng HDR", false),
    PINCH_ZOOM_FULLRES_VIEWER("ig_pinch_zoom_fullres_viewer", "Studios", "Pinch-to-Zoom & Full-Res Viewer", "Zoom ảnh/Reels/Avatar & xem nét gốc", false),
    SMART_NAMING_BATCH_SAVER("ig_smart_naming_batch_saver", "Studios", "Smart Naming & Batch Carousel Saver", "Tải hàng loạt Carousel & đặt tên @user", false),
    REELS_SEEK_FEED_2X_HOLD("ig_reels_seek_feed_2x_hold", "Playback", "Reels Double-Tap Seek & Feed 2x Hold", "Chạm đúp tua Reels & nhấn giữ 2x Feed", false),
    REELS_SCROLL_LOCK_QUOTA("ig_reels_scroll_lock_quota", "Audio & Focus", "Reels Scroll Lock & Session Quota", "Khóa cuộn Reels, hạn mức & Conscious Gate", false),
    BACKGROUND_AUDIO_LIVE_PIP("ig_background_audio_live_pip", "Playback", "Background Audio & Clean Live PiP", "Phát tiếng chạy nền, Clean Live & PiP", false),
    START_WITH_SOUND_AUTOSCROLL("ig_start_with_sound_autoscroll", "Playback", "Start With Sound & Auto-Scroll", "Mặc định bật tiếng, tắt lặp & tự cuộn", false),
    REELS_AUDIO_CAPTION_EXTRACTOR("ig_reels_audio_caption_extractor", "Studios", "Reels Audio & Caption Extractor", "Tách nhạc Reels & sao chép phụ đề", false),
    STORY_LOOP_MENTIONS_LEDGER("ig_story_loop_mentions_ledger", "Playback", "Story Loop, Mentions & Viewer Ledger", "Lặp Story, soi tag ẩn & nhật ký người xem", false),
    UPLOAD_EXIF_STRIPPER_HDR("ig_upload_exif_stripper_hdr", "Studios", "Upload EXIF Stripper & HDR Studio", "Tẩy GPS/EXIF trước khi up & xem lưới 3x3", false),
    FOLLOWING_FIRST_STARTUP_TAB("ig_following_first_startup_tab", "Ads & Feed", "Following-First & Custom Startup Tab", "Mở thẳng tab Đang theo dõi hoặc DM", false),
    KEYWORD_BOT_COMMENT_FILTER("ig_keyword_bot_comment_filter", "Ads & Feed", "Smart Keyword & Bot Comment Filter", "Lọc bài/Reels theo từ khóa & chặn bot spam", false),
    EXACT_TIMESTAMPS_HIDDEN_LIKES("ig_exact_timestamps_hidden_likes", "Ads & Feed", "Exact Timestamps & Hidden Likes", "Hiện ngày giờ đăng chuẩn & số like bị ẩn", false),
    PASSIVE_FRIENDSHIP_SNAPSHOT("ig_passive_friendship_snapshot", "Studios", "Passive Friendship & Unfollower Diff", "Huy hiệu follow lại & soi unfollow offline", false),
    GESTURE_GUARDS_NO_DOUBLETAP("ig_gesture_guards_no_doubletap", "Privacy", "Gesture Guards & Double-Tap Blocker", "Tắt chạm đúp tim, vuốt camera & reply nhầm", false),
    EXTERNAL_BROWSER_SHARE_DOMAIN("ig_external_browser_share_domain", "Privacy", "External Browser & Share Domain", "Mở trình duyệt ngoài & đổi domain vxinsta", false),
    NAVBAR_NOTES_CUSTOMIZER("ig_navbar_notes_customizer", "Appearance", "Nav Bar & Notes Tray Customizer", "Ẩn Notes/Instants & tùy biến thanh tab", false),
    LIQUID_GLASS_M3_THEME("ig_liquid_glass_m3_theme", "Appearance", "Liquid Glass & Material 3 Theme", "Kính mờ Liquid Glass, M3 & nền xám OLED", false),
    CLOSE_FRIENDS_GUARD_QUIET_ALERTS("ig_close_friends_guard_quiet_alerts", "Security", "Close-Friends Guard & Quiet Alerts", "Cảnh báo đăng Story công khai & che TB", false),
    AUTO_ECO_CACHE_PRO_HUD("ig_auto_eco_cache_pro_hud", "Studios", "Auto Eco, Cache Cleaner & Pro HUD", "Tiết kiệm 4G/pin, dọn cache, lắc mở Hub", false),
    STRIP_UNUSED_PERMISSIONS("ig_strip_unused_permissions", "Setup", "Strip Unused Manifest Permissions", "Gỡ quyền quảng cáo & cảm biến thừa", false),
    CUSTOM_VERSION_CODE("ig_custom_version_code", "Setup", "Custom Version Code Override", "Tùy chỉnh mã versionCode chống ghi đè", false),
    NOTIFICATION_CHANNEL_CUSTOMIZER("ig_notification_channel_customizer", "Setup", "Notification Channel Customizer", "Tùy biến kênh & gom nhóm thông báo", false),
    VIRTUAL_GPS_SPOOFER("ig_virtual_gps_spoofer", "Privacy", "Virtual GPS Location Spoofer", "Giả lập tọa độ GPS không cần Root", false),
    CUSTOM_FONT_APPLE_EMOJI("ig_custom_font_apple_emoji", "Appearance", "Custom Typeface & Apple Emoji Pack", "Font chữ tùy chỉnh & bộ Emoji Apple iOS", false),
    MICROG_SIGNATURE_TRUST_BRIDGE("ig_microg_signature_trust_bridge", "Security", "MicroG & Signature Trust Bridge", "Hỗ trợ MicroG/GmsCore & tin cậy chữ ký", false),
    AR_EFFECTS_ASSET_SLIMMER("ig_ar_effects_asset_slimmer", "Setup", "AR Effects & Asset Slimmer", "Chặn tải rác AR Effects & đánh thức nền", false),
    CHAT_ONLY_MINIMALIST("ig_chat_only_minimalist", "Privacy", "Chat-Only Minimalist Mode", "Chế độ chỉ nhắn tin DM, ẩn MXH", false),
    LONG_PRESS_CHAT_PREVIEWER("ig_long_press_chat_previewer", "Privacy", "Long-Press Chat Previewer", "Xem trước phòng chat không báo đã xem", false),
    LOCAL_VOICE_CALL_RECORDER("ig_local_voice_call_recorder", "Studios", "Local Voice Call Recorder", "Ghi âm cuộc gọi Instagram ngoại tuyến", false),
    KEYBOARD_GIFS_PRIMARY_GENERAL("ig_keyboard_gifs_primary_general", "Studios", "Keyboard GIFs & Primary-General Inbox", "Gửi GIF bàn phím & tách hộp thư Chính/Chung", false),
    DM_SCROLL_ANCHOR_GALLERY("ig_dm_scroll_anchor_gallery", "Studios", "DM Scroll Anchor & Media Gallery", "Giữ vị trí cuộn DM & vuốt album chat", false),
    CHAT_BUBBLES_COMPOSER_UI("ig_chat_bubbles_composer_ui", "Appearance", "Chat Bubbles & Composer Customizer", "Tùy biến bong bóng chat & thanh nhập DM", false),
    PROFILE_REELS_SORT_DATE_JUMP("ig_profile_reels_sort_date_jump", "Studios", "Profile Reels Sorter & Date Jumper", "Sắp xếp Reels, nhảy bài theo ngày & list", false),
    CAROUSEL_ARROWS_QUICK_SAVE("ig_carousel_arrows_quick_save", "Ads & Feed", "Carousel Arrows & Quick Save", "Mũi tên Carousel & lưu thẳng bỏ qua bảng", false),
    COMMENT_SEARCH_EXPAND_QUIET("ig_comment_search_expand_quiet", "Ads & Feed", "Comment Search & Quiet Keyboard", "Tìm comment, mở rộng caption, tắt bàn phím", false),
    SEARCH_MAP_RECENTS_ACTIVITY("ig_search_map_recents_activity", "Studios", "Search Map, Recents & Select-All", "Nút Bản đồ, đủ lịch sử & chọn tất cả", false),
    PROFILE_MENU_SWIPE_NAV("ig_profile_menu_swipe_nav", "Ads & Feed", "Profile 3-Dot & Swipe Navigation", "Mở rộng menu 3 chấm & vuốt mở trang cá nhân", false),
    INSTANTS_GALLERY_SAVER_UPLOADER("ig_instants_gallery_saver_uploader", "Studios", "Instants Gallery Saver & Uploader", "Lưu & tải lên Instants từ thư viện ảnh", false),
    VP9_CODEC_QUALITY_LOCK("ig_vp9_codec_quality_lock", "Playback", "VP9 Codec & Playback Quality Lock", "Ưu tiên VP9, khóa độ nét & Data Saver", false),
    REELS_MINIPLAYER_RESUME_SLEEP("ig_reels_miniplayer_resume_sleep", "Playback", "Reels Mini-Player, Resume & Sleep", "Điều khiển mini Reels, nhớ vị trí & tắt màn", false),
    STORY_BAR_RING_LAYOUT_STUDIO("ig_story_bar_ring_layout_studio", "Appearance", "Story Bar, Ring Size & Layout Studio", "Thanh Story dày, vòng Story & nút dưới đáy", false),
    STORY_PRIORITY_ZOOM_PLAYBACK("ig_story_priority_zoom_playback", "Playback", "Story Priority Queue & Zoom Playback", "Ghim Story VIP lên đầu & chạy khi zoom", false),
    REELS_AMBIENT_GLOW_BLUR("ig_reels_ambient_glow_blur", "Appearance", "Reels Ambient Glow & Blur Borders", "Ánh sáng viền Ambient & làm mờ viền Reels", false),
    TABLET_LAYOUT_PERSISTENT_BARS("ig_tablet_layout_persistent_bars", "Appearance", "Tablet Phone-Layout & Persistent Bars", "Bố cục điện thoại & giữ thanh Top/Tab Bar", false),
    CUSTOM_BRANDING_LIKE_FX_IOS("ig_custom_branding_like_fx_ios", "Appearance", "Custom Branding, Like FX & iOS Share", "Đổi chữ Home, hiệu ứng tim & kiểu share iOS", false),
    GRANULAR_SURFACE_HIDER("ig_granular_surface_hider", "Ads & Feed", "Granular Feed, Story & Profile Hider", "Ẩn lẻ Story, Feed, Explore, Highlights, Count", false),
    GRANULAR_BUTTON_SETTINGS_HIDER("ig_granular_button_settings_hider", "Ads & Feed", "Granular Button & Settings Row Hider", "Ẩn lẻ nút Tim/Lưu/Share/Repost & mục Cài đặt", false),
    FLIP_TO_HIDE_PANIC("ig_flip_to_hide_panic", "Security", "Flip-to-Hide Panic Shield", "Úp máy xuống bàn tắt tiếng + che đen + khóa PIN", false),
    DM_CONTACT_CRM_NOTES("ig_dm_contact_crm_notes", "Studios", "Offline DM Contact Notes & Tags", "Ghi chú & gắn nhãn riêng cho từng @username", false),
    CREATOR_SAFE_ZONE_GUIDE("ig_creator_safe_zone_guide", "Studios", "Creator 9:16 Safe-Zone Guide", "Lưới căn khung 9:16 Story/Reels không bị che chữ", false),
    CIRCADIAN_WARM_BURN_IN_GUARD("ig_circadian_warm_burn_in_guard", "Appearance", "Circadian Eye Shield & OLED Shift", "Tự dịu mắt theo giờ đêm & chống ám màn OLED", false),
    MEDIA_FORENSIC_QUOTE_INSPECTOR("ig_media_forensic_quote_inspector", "Studios", "Media Forensic & Quote Inspector", "Soi CDN/URL gốc sạch & lưu trích dẫn 1 chạm", false),
    HIDE_LIVE_VIEWER_PRESENCE("ig_hide_live_viewer_presence", "Privacy", "Hide Live Viewer Presence", "Hide Live Viewer Presence", false),
    HIDE_INSTANTS_READ_RECEIPTS("ig_hide_instants_read_receipts", "Privacy", "Hide Instants Read Receipts", "Hide Instants Read Receipts", false),
    HIDE_DM_MEDIA_SEEN_RECEIPTS("ig_hide_dm_media_seen_receipts", "Privacy", "Hide DM Media Seen Receipts", "Hide DM Media Seen Receipts", false),
    LOCAL_ONLINE_ACTIVITY_LEDGER("ig_local_online_activity_ledger", "Privacy", "Local Online Activity Ledger", "Local Online Activity Ledger", false),
    SHOW_CONTACT_LAST_ACTIVE("ig_show_contact_last_active", "Privacy", "Show Contact Last Active Time", "Show Contact Last Active Time", false),
    BLOCK_REELS_WATCH_HISTORY("ig_block_reels_watch_history", "Privacy", "Block Reels Watch History Pings", "Block Reels Watch History Pings", false),
    BLOCK_FEED_VIEW_HISTORY("ig_block_feed_view_history", "Privacy", "Block Feed View History Pings", "Block Feed View History Pings", false),
    BLOCK_BLEND_VISIT_REPORTING("ig_block_blend_visit_reporting", "Privacy", "Block Blend Visit Reporting", "Block Blend Visit Reporting", false),
    MARK_DM_READ_AFTER_REPLY("ig_mark_dm_read_after_reply", "Privacy", "Mark DM Read Only After Reply", "Mark DM Read Only After Reply", false),
    MANUAL_DM_READ_BUTTON("ig_manual_dm_read_button", "Privacy", "Manual DM Read Button Mode", "Manual DM Read Button Mode", false),
    GHOST_MODE_LIKE_BLOCKER("ig_ghost_mode_like_blocker", "Privacy", "Ghost Mode Like Blocker", "Ghost Mode Like Blocker", false),
    GHOST_MODE_REPLY_BLOCKER("ig_ghost_mode_reply_blocker", "Privacy", "Ghost Mode Reply Blocker", "Ghost Mode Reply Blocker", false),
    GHOST_MODE_POST_BLOCKER("ig_ghost_mode_post_blocker", "Privacy", "Ghost Mode Post Blocker", "Ghost Mode Post Blocker", false),
    SUPPRESS_BUILD_EXPIRED_NAG("ig_suppress_build_expired_nag", "Security", "Suppress Build Expired Nag", "Suppress Build Expired Nag", false),
    SUPPRESS_SNOOZE_WARNING("ig_suppress_snooze_warning", "Security", "Suppress Snooze Warning Banner", "Suppress Snooze Warning Banner", false),
    BLOCK_CRASH_DIAGNOSTICS("ig_block_crash_diagnostics", "Security", "Block Crash & Diagnostics Uploads", "Block Crash & Diagnostics Uploads", false),
    SUPPRESS_BG_WAKEUP_SYNCS("ig_suppress_bg_wakeup_syncs", "Security", "Suppress Background Wake-Up Syncs", "Suppress Background Wake-Up Syncs", false),
    SKIP_CONTACTS_LOCATION_PROMPTS("ig_skip_contacts_location_prompts", "Privacy", "Skip Contacts & Location Prompts", "Skip Contacts & Location Prompts", false),
    SKIP_AD_DATA_REMINDER("ig_skip_ad_data_reminder", "Privacy", "Skip Ad Data Consent Reminder", "Skip Ad Data Consent Reminder", false),
    HIDE_COMMUNITY_STANDARDS_BANNER("ig_hide_community_standards_banner", "Privacy", "Hide Community Standards Banner", "Hide Community Standards Banner", false),
    HIDE_APP_RATING_PROMPT("ig_hide_app_rating_prompt", "Privacy", "Hide App Store Rating Prompt", "Hide App Store Rating Prompt", false),
    HIDE_NOTIFICATION_PROMPTS("ig_hide_notification_prompts", "Privacy", "Hide Push Notification Prompts", "Hide Push Notification Prompts", false),
    HIDE_INSTAGRAM_PLUS_UPSELLS("ig_hide_instagram_plus_upsells", "Privacy", "Hide Instagram Plus Upsells", "Hide Instagram Plus Upsells", false),
    BLOCK_INCOMING_VOIP_CALLS("ig_block_incoming_voip_calls", "Security", "Block Incoming VoIP Calls", "Block Incoming VoIP Calls", false),
    BLOCK_VANISH_MODE_SWIPE("ig_block_vanish_mode_swipe", "Security", "Block Vanish Mode Swipe-Up", "Block Vanish Mode Swipe-Up", false),
    DM_PHISHING_LINK_GUARD("ig_dm_phishing_link_guard", "Security", "DM Phishing Link Warning Guard", "DM Phishing Link Warning Guard", false),
    MASK_NOTIFICATION_PREVIEW("ig_mask_notification_preview", "Security", "Mask Notification Preview Text", "Mask Notification Preview Text", false),
    SMART_QUIET_NOTIFICATION_HOURS("ig_smart_quiet_notification_hours", "Security", "Smart Quiet Notification Hours", "Smart Quiet Notification Hours", false),
    FORCE_GROUPED_NOTIFICATIONS("ig_force_grouped_notifications", "Security", "Force Grouped Android Notifications", "Force Grouped Android Notifications", false),
    SAVE_DM_VOICE_NOTES("ig_save_dm_voice_notes", "Studios", "Save DM Voice Notes", "Save DM Voice Notes", false),
    BOOST_DM_VOICE_SPEED("ig_boost_dm_voice_speed", "Studios", "Boost DM Voice Playback Speed", "Boost DM Voice Playback Speed", false),
    SAVE_DM_PHOTOS_VIDEOS("ig_save_dm_photos_videos", "Studios", "Save DM Photos & Videos", "Save DM Photos & Videos", false),
    SAVE_COMMENT_PHOTOS_GIFS("ig_save_comment_photos_gifs", "Studios", "Save Comment Photos & GIFs", "Save Comment Photos & GIFs", false),
    ZOOM_COMMENT_PHOTOS_FULL("ig_zoom_comment_photos_full", "Studios", "Zoom Comment Photos Fullscreen", "Zoom Comment Photos Fullscreen", false),
    OPEN_COMMENT_GIFS_FULL("ig_open_comment_gifs_full", "Studios", "Open Comment GIFs Fullscreen", "Open Comment GIFs Fullscreen", false),
    BACK_CLOSES_COMMENT_MEDIA("ig_back_closes_comment_media", "Studios", "Back Closes Comment Media", "Back Closes Comment Media", false),
    LONG_PRESS_MEDIA_ZOOM("ig_long_press_media_zoom", "Studios", "Long-Press Media Zoom Viewer", "Long-Press Media Zoom Viewer", false),
    FULLSCREEN_AVATAR_VIEWER("ig_fullscreen_avatar_viewer", "Studios", "Full-Screen Profile Avatar Viewer", "Full-Screen Profile Avatar Viewer", false),
    HIGHEST_RES_PHOTO_LOADER("ig_highest_res_photo_loader", "Studios", "Highest-Resolution Photo Loader", "Highest-Resolution Photo Loader", false),
    EXTERNAL_DOWNLOADER_HANDOFF("ig_external_downloader_handoff", "Studios", "External Media Downloader Handoff", "External Media Downloader Handoff", false),
    PRESERVE_EXIF_ON_DOWNLOAD("ig_preserve_exif_on_download", "Studios", "Preserve EXIF GPS on Downloads", "Preserve EXIF GPS on Downloads", false),
    BATCH_CAROUSEL_MEDIA_SAVER("ig_batch_carousel_media_saver", "Studios", "Batch Carousel Media Saver", "Batch Carousel Media Saver", false),
    FULL_HIGHLIGHT_ARCHIVER("ig_full_highlight_archiver", "Studios", "Full Story Highlight Archiver", "Full Story Highlight Archiver", false),
    SAVE_INSTANTS_TO_GALLERY("ig_save_instants_to_gallery", "Studios", "Save Instants to Device Gallery", "Save Instants to Device Gallery", false),
    UPLOAD_INSTANTS_FROM_GALLERY("ig_upload_instants_from_gallery", "Studios", "Upload Instants From Gallery", "Upload Instants From Gallery", false),
    KEEP_HDR_PHOTO_UPLOADS("ig_keep_hdr_photo_uploads", "Studios", "Keep HDR on Photo Uploads", "Keep HDR on Photo Uploads", false),
    KEEP_HDR_VIDEO_UPLOADS("ig_keep_hdr_video_uploads", "Studios", "Keep HDR on Video Uploads", "Keep HDR on Video Uploads", false),
    OFFLINE_GRID_PLANNER_3X3("ig_offline_grid_planner_3x3", "Studios", "Offline 3x3 Profile Grid Planner", "Offline 3x3 Profile Grid Planner", false),
    EXTRACT_REELS_AUDIO_M4A("ig_extract_reels_audio_m4a", "Studios", "Extract Reels Audio to M4A", "Extract Reels Audio to M4A", false),
    COPY_REELS_CLOSED_CAPTIONS("ig_copy_reels_closed_captions", "Studios", "Copy Reels Closed Captions", "Copy Reels Closed Captions", false),
    UNLIMITED_LOCAL_DM_PINNING("ig_unlimited_local_dm_pinning", "Studios", "Unlimited Local DM Chat Pinning", "Unlimited Local DM Chat Pinning", false),
    DM_MESSAGE_BOOKMARK_VAULT("ig_dm_message_bookmark_vault", "Studios", "DM Message Bookmark Vault", "DM Message Bookmark Vault", false),
    LOCAL_DM_REMINDERS_SCHEDULER("ig_local_dm_reminders_scheduler", "Studios", "Local DM Reminders Scheduler", "Local DM Reminders Scheduler", false),
    EXPORT_SAVED_POSTS_MD("ig_export_saved_posts_md", "Studios", "Export Saved Posts to Markdown", "Export Saved Posts to Markdown", false),
    CENTER_CHAT_HEADER_NAMES("ig_center_chat_header_names", "Appearance", "Center Contact Names in Chats", "Center Contact Names in Chats", false),
    COMPACT_ACTIVE_NOW_STRIP("ig_compact_active_now_strip", "Appearance", "Compact Active Now Strip", "Compact Active Now Strip", false),
    MARK_VIEW_ONCE_BADGES("ig_mark_view_once_badges", "Appearance", "Mark View-Once Media Badges", "Mark View-Once Media Badges", false),
    COPY_LINKS_FROM_CHAT_BUTTONS("ig_copy_links_from_chat_buttons", "Studios", "Copy Direct Links From Chat Buttons", "Copy Direct Links From Chat Buttons", false),
    SINGLE_REEL_SCROLL_LOCK("ig_single_reel_scroll_lock", "Audio & Focus", "Single-Reel Vertical Scroll Lock", "Single-Reel Vertical Scroll Lock", false),
    SESSION_REELS_QUOTA_LIMITER("ig_session_reels_quota_limiter", "Audio & Focus", "Per-Session Reels Quota Limiter", "Per-Session Reels Quota Limiter", false),
    MINDFUL_CONSCIOUS_GATE("ig_mindful_conscious_gate", "Audio & Focus", "Mindful 5-Second Conscious Gate", "Mindful 5-Second Conscious Gate", false),
    DISABLE_FEED_VIDEO_AUTOPLAY("ig_disable_feed_video_autoplay", "Playback", "Disable Feed Video Autoplay", "Disable Feed Video Autoplay", false),
    TAP_FEED_VIDEO_TO_PAUSE("ig_tap_feed_video_to_pause", "Playback", "Tap Feed Video to Pause", "Tap Feed Video to Pause", false),
    DISABLE_VIDEO_LOOPING("ig_disable_video_looping", "Playback", "Disable Automatic Video Looping", "Disable Automatic Video Looping", false),
    START_FEED_VIDEOS_SOUND("ig_start_feed_videos_sound", "Playback", "Start Feed Videos With Sound", "Start Feed Videos With Sound", false),
    START_REELS_WITH_SOUND("ig_start_reels_with_sound", "Playback", "Start Reels With Sound", "Start Reels With Sound", false),
    START_STORIES_WITH_SOUND("ig_start_stories_with_sound", "Playback", "Start Stories With Sound", "Start Stories With Sound", false),
    HOLD_2X_FEED_VIDEO_SPEED("ig_hold_2x_feed_video_speed", "Playback", "Press-and-Hold 2x Feed Speed", "Press-and-Hold 2x Feed Speed", false),
    AUTOSCROLL_REELS_FEED("ig_autoscroll_reels_feed", "Playback", "Auto-Scroll Reels Feed", "Auto-Scroll Reels Feed", false),
    AUTOSCROLL_HOME_FEED("ig_autoscroll_home_feed", "Playback", "Auto-Scroll Home Feed", "Auto-Scroll Home Feed", false),
    AUTOSCROLL_PHOTO_CAROUSELS("ig_autoscroll_photo_carousels", "Playback", "Auto-Scroll Photo Carousels", "Auto-Scroll Photo Carousels", false),
    FEED_VIDEO_SCRUB_SEEKBAR("ig_feed_video_scrub_seekbar", "Playback", "Feed Video Scrub Seekbar", "Feed Video Scrub Seekbar", false),
    STORY_PLAYBACK_SEEKBAR("ig_story_playback_seekbar", "Playback", "Story Playback Scrub Seekbar", "Story Playback Scrub Seekbar", false),
    STORY_PLAYBACK_SPEED_CTRL("ig_story_playback_speed_ctrl", "Playback", "Story Playback Speed Control", "Story Playback Speed Control", false),
    RESUME_LONG_VIDEO_POS("ig_resume_long_video_pos", "Playback", "Resume Long Video Position", "Resume Long Video Position", false),
    RESUME_REELS_AFTER_SCROLL("ig_resume_reels_after_scroll", "Playback", "Resume Reels After Scrolling", "Resume Reels After Scrolling", false),
    KEEP_HOME_SCROLL_POSITION("ig_keep_home_scroll_position", "Playback", "Keep Scroll Position in Home", "Keep Scroll Position in Home", false),
    REMEMBER_REEL_SPEED("ig_remember_reel_speed", "Playback", "Remember Preferred Reel Speed", "Remember Preferred Reel Speed", false),
    SLEEP_SCREEN_WHEN_PAUSED("ig_sleep_screen_when_paused", "Playback", "Allow Screen Sleep When Paused", "Allow Screen Sleep When Paused", false),
    CONTROL_MINI_REEL_COMMENTS("ig_control_mini_reel_comments", "Playback", "Control Mini Reel Above Comments", "Control Mini Reel Above Comments", false),
    OPEN_REEL_LINKS_DIRECTLY("ig_open_reel_links_directly", "Playback", "Open Reel Links Directly on Reel", "Open Reel Links Directly on Reel", false),
    SWIPE_SAVED_REELS_FEED("ig_swipe_saved_reels_feed", "Playback", "Swipe Through Saved Reels Feed", "Swipe Through Saved Reels Feed", false),
    SHOW_WATCH_AGAIN_FEED("ig_show_watch_again_feed", "Playback", "Show Watch Again in Feed", "Show Watch Again in Feed", false),
    REVEAL_HIDDEN_STORY_MENTIONS("ig_reveal_hidden_story_mentions", "Playback", "Reveal Hidden Story Mentions", "Reveal Hidden Story Mentions", false),
    STORY_VIEWER_CHANGE_ALERTS("ig_story_viewer_change_alerts", "Playback", "Story Viewer Change Alerts", "Story Viewer Change Alerts", false),
    STORY_LIKE_ACTIVITY_HISTORY("ig_story_like_activity_history", "Playback", "Story Like Activity History", "Story Like Activity History", false),
    QUICK_ARCHIVE_ACTIVE_STORY("ig_quick_archive_active_story", "Playback", "Quick Archive Active Story", "Quick Archive Active Story", false),
    LAUNCH_ON_FOLLOWING_FEED("ig_launch_on_following_feed", "Ads & Feed", "Launch Directly on Following Feed", "Launch Directly on Following Feed", false),
    LAUNCH_ON_DM_INBOX("ig_launch_on_dm_inbox", "Ads & Feed", "Launch Directly on DM Inbox", "Launch Directly on DM Inbox", false),
    FILTER_REELS_CAPTION_KEYWORDS("ig_filter_reels_caption_keywords", "Ads & Feed", "Filter Reels by Caption Keywords", "Filter Reels by Caption Keywords", false),
    HIDE_LOW_VIEW_REELS("ig_hide_low_view_reels", "Ads & Feed", "Hide Low-View Reels", "Hide Low-View Reels", false),
    HIDE_ALREADY_WATCHED_REELS("ig_hide_already_watched_reels", "Ads & Feed", "Hide Already-Watched Reels", "Hide Already-Watched Reels", false),
    HIDE_AI_LABELED_REELS("ig_hide_ai_labeled_reels", "Ads & Feed", "Hide AI-Labeled Reels", "Hide AI-Labeled Reels", false),
    HIDE_PAID_PARTNERSHIP_REELS("ig_hide_paid_partnership_reels", "Ads & Feed", "Hide Paid Partnership Reels", "Hide Paid Partnership Reels", false),
    HIDE_LIVES_IN_REELS("ig_hide_lives_in_reels", "Ads & Feed", "Hide Live Broadcasts in Reels", "Hide Live Broadcasts in Reels", false),
    HIDE_MADE_WITH_EDITS_BADGE("ig_hide_made_with_edits_badge", "Ads & Feed", "Hide Made-With-Edits Badges", "Hide Made-With-Edits Badges", false),
    FILTER_SPAM_BOT_COMMENTS("ig_filter_spam_bot_comments", "Ads & Feed", "Filter Spam & Bot Comments", "Filter Spam & Bot Comments", false),
    SHOW_EXACT_POST_TIME("ig_show_exact_post_time", "Ads & Feed", "Show Exact Post Timestamps", "Show Exact Post Timestamps", false),
    SHOW_EXACT_REEL_TIME("ig_show_exact_reel_time", "Ads & Feed", "Show Exact Reel Timestamps", "Show Exact Reel Timestamps", false),
    SHOW_EXACT_STORY_TIME("ig_show_exact_story_time", "Ads & Feed", "Show Exact Story Timestamps", "Show Exact Story Timestamps", false),
    REVEAL_HIDDEN_LIKE_COUNTS("ig_reveal_hidden_like_counts", "Ads & Feed", "Reveal Hidden Like Counts", "Reveal Hidden Like Counts", false),
    SHOW_MUTUAL_FOLLOW_BADGE("ig_show_mutual_follow_badge", "Studios", "Show Mutual Follow Indicator", "Show Mutual Follow Indicator", false),
    VIEW_SENT_FOLLOW_REQUESTS("ig_view_sent_follow_requests", "Studios", "View Sent Follow Requests", "View Sent Follow Requests", false),
    JUMP_PROFILE_GRID_TO_DATE("ig_jump_profile_grid_to_date", "Studios", "Jump Profile Grid to Date", "Jump Profile Grid to Date", false),
    DISPLAY_PROFILE_AS_LIST("ig_display_profile_as_list", "Ads & Feed", "Display Profile Posts as List", "Display Profile Posts as List", false),
    AUTO_EXPAND_LONG_CAPTIONS("ig_auto_expand_long_captions", "Ads & Feed", "Auto-Expand Long Captions", "Auto-Expand Long Captions", false),
    PRESERVE_POST_CAPTIONS("ig_preserve_post_captions", "Ads & Feed", "Preserve Copied Post Captions", "Preserve Copied Post Captions", false),
    INLINE_COMMENT_SEARCH("ig_inline_comment_search", "Ads & Feed", "Inline Comment Keyword Search", "Inline Comment Keyword Search", false),
    OPEN_COMMENTS_NO_KEYBOARD("ig_open_comments_no_keyboard", "Ads & Feed", "Open Comments Without Keyboard", "Open Comments Without Keyboard", false),
    PREVENT_COMMENT_TAP_REPLY("ig_prevent_comment_tap_reply", "Privacy", "Prevent Reply on Comment Tap", "Prevent Reply on Comment Tap", false),
    DISABLE_DOUBLETAP_LIKE("ig_disable_doubletap_like", "Privacy", "Disable Double-Tap Like Gesture", "Disable Double-Tap Like Gesture", false),
    DISABLE_SWIPE_TO_CAMERA("ig_disable_swipe_to_camera", "Privacy", "Disable Swipe-to-Camera Gesture", "Disable Swipe-to-Camera Gesture", false),
    DISABLE_TAB_SWIPING("ig_disable_tab_swiping", "Privacy", "Disable Horizontal Tab Swiping", "Disable Horizontal Tab Swiping", false),
    SWIPE_LEFT_OPEN_PROFILE("ig_swipe_left_open_profile", "Ads & Feed", "Swipe Left to Open Profile", "Swipe Left to Open Profile", false),
    CONFIRM_PULL_TO_REFRESH("ig_confirm_pull_to_refresh", "Privacy", "Confirm Before Pull-to-Refresh", "Confirm Before Pull-to-Refresh", false),
    SKIP_SAVE_COLLECTIONS_PICKER("ig_skip_save_collections_picker", "Ads & Feed", "Skip Save Collections Picker", "Skip Save Collections Picker", false),
    HIDE_NOTES_TRAY_INBOX("ig_hide_notes_tray_inbox", "Appearance", "Hide Notes Tray in Inbox", "Hide Notes Tray in Inbox", false),
    HIDE_NOTES_ON_AVATARS("ig_hide_notes_on_avatars", "Appearance", "Hide Notes on Profile Avatars", "Hide Notes on Profile Avatars", false),
    SPLIT_NOTES_TRAY_ROWS("ig_split_notes_tray_rows", "Appearance", "Split Notes Tray Into Rows", "Split Notes Tray Into Rows", false),
    HIDE_INSTANTS_SHELF("ig_hide_instants_shelf", "Ads & Feed", "Hide Instants Shelf", "Hide Instants Shelf", false),
    HIDE_HIDDEN_DM_REQUESTS("ig_hide_hidden_dm_requests", "Ads & Feed", "Hide Hidden DM Requests", "Hide Hidden DM Requests", false),
    HIDE_NEW_MSG_SUGGESTIONS("ig_hide_new_msg_suggestions", "Ads & Feed", "Hide New Message Suggestions", "Hide New Message Suggestions", false),
    HIDE_STORIES_TRAY_HOME("ig_hide_stories_tray_home", "Ads & Feed", "Hide Stories Tray on Home", "Hide Stories Tray on Home", false),
    HIDE_HOME_FEED_POSTS("ig_hide_home_feed_posts", "Ads & Feed", "Hide Home Feed Posts", "Hide Home Feed Posts", false),
    HIDE_EXPLORE_MEDIA_GRID("ig_hide_explore_media_grid", "Ads & Feed", "Hide Explore Media Grid", "Hide Explore Media Grid", false),
    HIDE_PROFILE_HIGHLIGHTS("ig_hide_profile_highlights", "Ads & Feed", "Hide Profile Highlights Tray", "Hide Profile Highlights Tray", false),
    HIDE_POST_COMMENTS_SECTION("ig_hide_post_comments_section", "Ads & Feed", "Hide Post Comments Section", "Hide Post Comments Section", false),
    HIDE_POST_CAPTIONS_OVERLAY("ig_hide_post_captions_overlay", "Ads & Feed", "Hide Post Captions Overlay", "Hide Post Captions Overlay", false),
    HIDE_PROFILE_FOLLOWER_COUNTS("ig_hide_profile_follower_counts", "Ads & Feed", "Hide Profile Follower Counts", "Hide Profile Follower Counts", false),
    HIDE_PROFILE_BANNERS_TABS("ig_hide_profile_banners_tabs", "Ads & Feed", "Hide Profile Banners & Tabs", "Hide Profile Banners & Tabs", false),
    HIDE_SUBTITLE_UNDER_NAMES("ig_hide_subtitle_under_names", "Appearance", "Hide Subtitle Line Under Names", "Hide Subtitle Line Under Names", false),
    HIDE_ACTIVITY_BUBBLES("ig_hide_activity_bubbles", "Ads & Feed", "Hide Floating Activity Bubbles", "Hide Floating Activity Bubbles", false),
    HIDE_FEED_LIKE_BUTTONS("ig_hide_feed_like_buttons", "Ads & Feed", "Hide Feed Like Buttons", "Hide Feed Like Buttons", false),
    HIDE_FEED_SAVE_BUTTONS("ig_hide_feed_save_buttons", "Ads & Feed", "Hide Feed Save Buttons", "Hide Feed Save Buttons", false),
    HIDE_REELS_SAVE_BUTTON("ig_hide_reels_save_button", "Ads & Feed", "Hide Reels Save Button", "Hide Reels Save Button", false),
    HIDE_POST_SHARE_BUTTON("ig_hide_post_share_button", "Ads & Feed", "Hide Post Share Button", "Hide Post Share Button", false),
    HIDE_POST_REPOST_BUTTON("ig_hide_post_repost_button", "Ads & Feed", "Hide Post Repost Button", "Hide Post Repost Button", false),
    HIDE_SHARESHEET_GROUP_BTN("ig_hide_sharesheet_group_btn", "Ads & Feed", "Hide Group Button on Sharesheet", "Hide Group Button on Sharesheet", false),
    HIDE_POST_AUDIO_ICON("ig_hide_post_audio_icon", "Appearance", "Hide Audio Icon on Posts", "Hide Audio Icon on Posts", false),
    HIDE_REELS_2X_POPUP("ig_hide_reels_2x_popup", "Appearance", "Hide Reels 2x Speed Popup", "Hide Reels 2x Speed Popup", false),
    HIDE_COMMENT_GIFS_EMOJI_ROW("ig_hide_comment_gifs_emoji_row", "Ads & Feed", "Hide Comment GIFs & Emoji Row", "Hide Comment GIFs & Emoji Row", false),
    HIDE_REELS_COMMENT_BAR("ig_hide_reels_comment_bar", "Ads & Feed", "Hide Reels Comment Input Bar", "Hide Reels Comment Input Bar", false),
    HIDE_STORY_REPLY_COMPOSER("ig_hide_story_reply_composer", "Ads & Feed", "Hide Story Reply Composer", "Hide Story Reply Composer", false),
    HIDE_DM_INBOX_SEARCH_BAR("ig_hide_dm_inbox_search_bar", "Ads & Feed", "Hide DM Inbox Search Bar", "Hide DM Inbox Search Bar", false),
    CUSTOM_LAUNCHER_ICON("ig_custom_launcher_icon", "Setup", "Custom Launcher Icon", "Đổi Logo ứng dụng (PNG / 13 biểu tượng sẵn)", false);

    /** Chỉ đăng ký công tắc khi đã có mã xử lý. Giữ nguyên tùy chọn cũ khi nâng cấp. */
    boolean hasRuntimeControl() {
        switch (this) {
            case AUTOSCROLL_HOME_FEED:
            case AUTOSCROLL_PHOTO_CAROUSELS:
            case AUTOSCROLL_REELS_FEED:
            case AUTO_EXPAND_LONG_CAPTIONS:
            case BACKGROUND_AUDIO_LIVE_PIP:
            case BACK_CLOSES_COMMENT_MEDIA:
            case BLOCK_VANISH_MODE_SWIPE:
            case BOOST_DM_VOICE_SPEED:
            case CAPTION_HASHTAG_VAULT:
            case CAROUSEL_ARROWS_QUICK_SAVE:
            case CENTER_CHAT_HEADER_NAMES:
            case CHAT_BUBBLES_COMPOSER_UI:
            case CLOSE_FRIENDS_GUARD_QUIET_ALERTS:
            case COMMENT_SEARCH_EXPAND_QUIET:
            case COMPACT_ACTIVE_NOW_STRIP:
            case CONFIRM_PULL_TO_REFRESH:
            case CONTROL_MINI_REEL_COMMENTS:
            case COPY_LINKS_FROM_CHAT_BUTTONS:
            case COPY_REELS_CLOSED_CAPTIONS:
            case COPY_TRANSLATE_STUDIO:
            case CUSTOM_FONT_APPLE_EMOJI:
            case CUSTOM_FONT_SCALE:
            case DISABLE_FEED_VIDEO_AUTOPLAY:
            case DISABLE_TAB_SWIPING:
            case DISABLE_VIDEO_LOOPING:
            case DISPLAY_PROFILE_AS_LIST:
            case DM_CONTACT_CRM_NOTES:
            case DM_MESSAGE_BOOKMARK_VAULT:
            case DM_PHISHING_LINK_GUARD:
            case DM_SCROLL_ANCHOR_GALLERY:
            case DM_VOICE_AND_MEDIA_SAVER:
            case EXACT_TIMESTAMPS_HIDDEN_LIKES:
            case EXPORT_SAVED_POSTS_MD:
            case EXTERNAL_DOWNLOADER_HANDOFF:
            case EXTRACT_REELS_AUDIO_M4A:
            case FEED_VIDEO_SCRUB_SEEKBAR:
            case FILTER_REELS_CAPTION_KEYWORDS:
            case FILTER_SPAM_BOT_COMMENTS:
            case FOLLOWING_FIRST_STARTUP_TAB:
            case FORCE_GROUPED_NOTIFICATIONS:
            case FULLSCREEN_AVATAR_VIEWER:
            case HARDWARE_AV1_DECODE:
            case HIDE_ACTIVITY_BUBBLES:
            case HIDE_AI_LABELED_REELS:
            case HIDE_ALREADY_WATCHED_REELS:
            case HIDE_COMMENT_GIFS_EMOJI_ROW:
            case HIDE_COMMUNITY_STANDARDS_BANNER:
            case HIDE_EXPLORE_MEDIA_GRID:
            case HIDE_HIDDEN_DM_REQUESTS:
            case HIDE_HOME_FEED_POSTS:
            case HIDE_LIVES_IN_REELS:
            case HIDE_LOW_VIEW_REELS:
            case HIDE_MADE_WITH_EDITS_BADGE:
            case HIDE_NEW_MSG_SUGGESTIONS:
            case HIDE_NOTIFICATION_PROMPTS:
            case HIDE_PAID_PARTNERSHIP_REELS:
            case HIDE_POST_AUDIO_ICON:
            case HIDE_POST_CAPTIONS_OVERLAY:
            case HIDE_POST_COMMENTS_SECTION:
            case HIDE_PROFILE_BANNERS_TABS:
            case HIDE_REELS_2X_POPUP:
            case HIDE_SHARESHEET_GROUP_BTN:
            case HIDE_SUBTITLE_UNDER_NAMES:
            case HIGHEST_RES_PHOTO_LOADER:
            case HIGH_RES_UPLOAD_BOOST:
            case HOLD_2X_FEED_VIDEO_SPEED:
            case INBOX_LOCK_HIDDEN_THREADS:
            case INLINE_COMMENT_SEARCH:
            case INSTANTS_GALLERY_SAVER_UPLOADER:
            case JUMP_PROFILE_GRID_TO_DATE:
            case KEEP_HDR_PHOTO_UPLOADS:
            case KEEP_HDR_VIDEO_UPLOADS:
            case KEEP_HOME_SCROLL_POSITION:
            case KEYBOARD_GIFS_PRIMARY_GENERAL:
            case LAUNCH_ON_DM_INBOX:
            case LAUNCH_ON_FOLLOWING_FEED:
            case LOCAL_DM_REMINDERS_SCHEDULER:
            case LOCAL_ONLINE_ACTIVITY_LEDGER:
            case LOCAL_VOICE_CALL_RECORDER:
            case LONG_PRESS_CHAT_PREVIEWER:
            case LONG_PRESS_MEDIA_ZOOM:
            case MARK_VIEW_ONCE_BADGES:
            case MASK_NOTIFICATION_PREVIEW:
            case MINDFUL_CONSCIOUS_GATE:
            case OFFLINE_GRID_PLANNER_3X3:
            case OPEN_COMMENTS_NO_KEYBOARD:
            case OPEN_COMMENT_GIFS_FULL:
            case OPEN_REEL_LINKS_DIRECTLY:
            case PASSIVE_FRIENDSHIP_SNAPSHOT:
            case PRESERVE_EXIF_ON_DOWNLOAD:
            case PRESERVE_POST_CAPTIONS:
            case PREVENT_COMMENT_TAP_REPLY:
            case PROFILE_MENU_SWIPE_NAV:
            case PROFILE_REELS_SORT_DATE_JUMP:
            case QUICK_ARCHIVE_ACTIVE_STORY:
            case REELS_AMBIENT_GLOW_BLUR:
            case REELS_AUDIO_CAPTION_EXTRACTOR:
            case REELS_MINIPLAYER_RESUME_SLEEP:
            case REELS_SEEK_FEED_2X_HOLD:
            case REMEMBER_REEL_SPEED:
            case RESUME_LONG_VIDEO_POS:
            case RESUME_REELS_AFTER_SCROLL:
            case REVEAL_HIDDEN_LIKE_COUNTS:
            case REVEAL_HIDDEN_STORY_MENTIONS:
            case SEARCH_MAP_RECENTS_ACTIVITY:
            case SHOW_CONTACT_LAST_ACTIVE:
            case SHOW_EXACT_POST_TIME:
            case SHOW_EXACT_REEL_TIME:
            case SHOW_EXACT_STORY_TIME:
            case SHOW_MUTUAL_FOLLOW_BADGE:
            case SHOW_WATCH_AGAIN_FEED:
            case SKIP_AD_DATA_REMINDER:
            case SKIP_CONTACTS_LOCATION_PROMPTS:
            case SKIP_SAVE_COLLECTIONS_PICKER:
            case SLEEP_SCREEN_WHEN_PAUSED:
            case SMART_QUIET_NOTIFICATION_HOURS:
            case SPLIT_NOTES_TRAY_ROWS:
            case START_FEED_VIDEOS_SOUND:
            case START_REELS_WITH_SOUND:
            case START_STORIES_WITH_SOUND:
            case START_WITH_SOUND_AUTOSCROLL:
            case STORY_BAR_RING_LAYOUT_STUDIO:
            case STORY_LIKE_ACTIVITY_HISTORY:
            case STORY_LOOP_MENTIONS_LEDGER:
            case STORY_PLAYBACK_SEEKBAR:
            case STORY_PLAYBACK_SPEED_CTRL:
            case STORY_VIEWER_CHANGE_ALERTS:
            case SUPPRESS_SNOOZE_WARNING:
            case SWIPE_LEFT_OPEN_PROFILE:
            case SWIPE_SAVED_REELS_FEED:
            case TABLET_LAYOUT_PERSISTENT_BARS:
            case TAP_FEED_VIDEO_TO_PAUSE:
            case UNLIMITED_LOCAL_DM_PINNING:
            case UPLOAD_EXIF_STRIPPER_HDR:
            case VIEW_SENT_FOLLOW_REQUESTS:
            case ZOOM_COMMENT_PHOTOS_FULL:
                return false;
            default:
                return true;
        }
    }

    public final String id;
    public final String category;
    public final String titleEn;
    public final String titleVi;
    public final boolean defaultEnabled;

    InstagramPatchFeature(String id, String category, String titleEn, String titleVi, boolean defaultEnabled) {
        this.id = id;
        this.category = category;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.defaultEnabled = defaultEnabled;
    }

    public String title(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                titleEn, titleVi);
    }

    private static final java.util.Map<String, InstagramPatchFeature> BY_ID = new java.util.HashMap<>();
    static {
        for (InstagramPatchFeature feature : values()) BY_ID.put(feature.id, feature);
    }

    public static InstagramPatchFeature byId(String id) {
        return BY_ID.get(id);
    }
}
