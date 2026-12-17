/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyPatchFeature.java
// Java 8 / Android API 26+ / Clean-room 40-feature catalog synced 1:1 with Kotlin SpotifyFeatureId

package app.zaxor.extension.spotify;

public enum SpotifyPatchFeature {

    // ---- SETTINGS & CORE ----
    X0R_SETTINGS_HUB(
            "x0r_settings_hub",
            "sp_floating_pill",
            false,
            Section.SETTINGS,
            false,
            "Nút nổi Spotify X0R Hub",
            "Floating Spotify X0R Pill",
            "Hiển thị nút X0R mờ trên góc màn hình để mở nhanh trung tâm điều khiển Aurora X0R v6.0 (mặc định TẮT — luôn mở được từ thẻ Spotify X0R trong Cài đặt Spotify).",
            "Shows a draggable translucent X0R pill to open the Aurora X0R v6.0 control hub anytime (default OFF — always reachable from the exclusive Spotify X0R card inside Spotify Settings)."
    ),

    // ---- ADS, UPSELLS & DECLUTTER ----
    HIDE_PREMIUM_TAB(
            "hide_premium_tab",
            "sp_hide_premium_tab",
            true,
            Section.ADS_DECLUTTER,
            true,
            "Ẩn tab Premium & nút gạ nâng cấp",
            "Hide Premium tab & upgrade entries",
            "Tắt cờ hiển thị tab Premium ở thanh đáy và các điểm quảng bá Premium.",
            "Turns off Spotify's Premium bottom-nav tab and Premium marketing entry flags."
    ),
    BLOCK_IN_APP_MESSAGES(
            "block_in_app_messages",
            "sp_block_inapp_messages",
            true,
            Section.ADS_DECLUTTER,
            false,
            "Chặn popup quảng cáo & upsell (CMP)",
            "Block in-app upsell & promo popups",
            "Báo DiscardReason chuẩn state machine Mobius để chặn Modal, BottomSheet, Banner, Tooltip upsell mà không treo app.",
            "Feeds Spotify's messaging platform its own PresentationFailed discard path to suppress upsell modals and banners cleanly."
    ),
    EMPTY_ESPERANTO_AD_QUEUE(
            "empty_esperanto_ad_queue",
            "sp_empty_esperanto_ads",
            true,
            Section.ADS_DECLUTTER,
            false,
            "Chặn toàn bộ khe quảng cáo Esperanto (GetAds + Create/Prepare/TriggerSlot)",
            "Zero-wait Esperanto ad slot interceptor",
            "Chặn toàn bộ 4 RPC Esperanto tạo/chuẩn bị/kích hoạt khe quảng cáo (GetAds, CreateSlot, PrepareSlot, TriggerSlot).",
            "Intercepts all 4 Esperanto ad-slot RPCs (GetAds, CreateSlot, PrepareSlot, TriggerSlot) with clean empty responses."
    ),
    BLOCK_PLAYLIST_ADS_TRACKERS(
            "block_playlist_ads_trackers",
            "sp_block_playlist_ads_trackers",
            true,
            Section.ADS_DECLUTTER,
            true,
            "Chặn Banner quảng cáo Playlist & Bộ theo dõi ComScore",
            "Block playlist display ads & ad telemetry",
            "Tắt 19 cờ hiển thị banner/HTML/video tài trợ trong Playlist, popup Premium, giới hạn skip upsell và tracker ComScore.",
            "Disables 19 verified flags for playlist display/HTML/sponsored-video ads, Premium upsell dialogs, and ComScore ad telemetry."
    ),
    SMART_AUDIO_AD_AUTO_MUTE(
            "smart_audio_ad_auto_mute",
            "sp_smart_audio_ad_auto_mute",
            true,
            Section.ADS_DECLUTTER,
            false,
            "Tự động tắt tiếng khi lọt quảng cáo Audio",
            "Smart audio-ad automatic volume mute",
            "Tự động mute âm lượng STREAM_MUSIC ngay khi phát hiện luồng spotify:ad:* từ server và khôi phục tiếng ngay khi vào nhạc thật.",
            "Automatically mutes STREAM_MUSIC when a server-injected audio ad (spotify:ad:*) plays and restores volume when music resumes."
    ),
    HIDE_HOME_BRAND_ADS_PROMOS(
            "hide_home_brand_ads_promos",
            "sp_hide_home_brand_ads_promos",
            true,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn Brand Ads & banner khuyến mãi Home/Browse",
            "Hide Home & Browse brand ads and promos",
            "Lọc trực tiếp ImageBrandAd, VideoBrandAd, PromotionV1/V3, Banner, CTA khỏi HomeStructure & BrowseStructure.",
            "Filters ImageBrandAd, VideoBrandAd, PromotionV1/V3, Banner and CTA sections out of Home and Browse."
    ),
    HIDE_WATCH_FEED_STORIES(
            "hide_watch_feed_stories",
            "sp_hide_watch_feed_stories",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn Watch Feed, Stories & video dọc",
            "Hide Watch Feed, Stories & video carousels",
            "Loại bỏ các kệ video kiểu TikTok (WatchFeed, VideoCarousel, TopStory) khỏi trang Home & Browse.",
            "Removes TikTok-style WatchFeed, VideoCarousel and TopStory shelves from Home and Browse."
    ),
    SUPPRESS_PLAYER_UPSELLS(
            "suppress_player_upsells",
            "sp_suppress_player_upsells",
            true,
            Section.ADS_DECLUTTER,
            true,
            "Chặn thẻ upsell trong trình phát & menu",
            "Suppress player & context upsells",
            "Tắt các cờ promo indicator, membership card, paid podcast banner và GBB/preview-ended upsells.",
            "Disables Now Playing promo indicators, membership/paid-podcast banners and contextual upsell prompts."
    ),
    BLOCK_VIDEO_AD_CACHING(
            "block_video_ad_caching",
            "sp_block_video_ad_caching",
            true,
            Section.ADS_DECLUTTER,
            true,
            "Chặn tải trước cache video quảng cáo",
            "Block video ad pre-caching",
            "Tắt cờ video_ads_caching_enabled giúp tiết kiệm dung lượng bộ nhớ đệm và dữ liệu 4G/5G.",
            "Turns off video_ads_caching_enabled to save mobile data and local cache storage."
    ),

    // ---- HOME, LIBRARY & NAVIGATION ----
    HOME_PULL_TO_REFRESH(
            "home_pull_to_refresh",
            "sp_home_pull_to_refresh",
            true,
            Section.HOME_NAV,
            true,
            "Kéo xuống để làm mới trang Home",
            "Home pull-to-refresh",
            "Mở khóa cử chỉ SwipeRefreshLayout có sẵn của Spotify bị cờ máy chủ tắt.",
            "Enables Spotify's built-in SwipeRefreshLayout pull-to-refresh gesture on Home."
    ),
    HIDE_CONCERTS_MERCH(
            "hide_concerts_merch",
            "sp_hide_concerts_merch",
            false,
            Section.HOME_NAV,
            false,
            "Ẩn kệ Concert, Live Events & bán hàng Merch",
            "Hide concerts, merch & live events",
            "Ẩn mục sự kiện trực tiếp, vé concert và quảng cáo merch trên Home & menu nghệ sĩ.",
            "Hides live event carousels, concert campaigns and merch prompts on Home and artist menus."
    ),
    HIDE_CREATE_TAB(
            "hide_create_tab",
            "sp_hide_create_tab",
            false,
            Section.HOME_NAV,
            true,
            "Ẩn nút (+) Create trên thanh điều hướng",
            "Hide Create (+) navigation entry",
            "Tắt cờ hiển thị nút Create (+) thừa trên thanh đáy để thanh điều hướng gọn gàng hơn.",
            "Turns off Spotify's Create (+) navigation entry flags for a cleaner bottom bar."
    ),
    DISABLE_SMART_SHUFFLE(
            "disable_smart_shuffle",
            "sp_disable_smart_shuffle",
            false,
            Section.HOME_NAV,
            true,
            "Tắt mặc định Smart Shuffle & gạ bật trộn thông minh",
            "Disable Smart Shuffle defaults & upsells",
            "Ngăn Spotify tự ép Smart Shuffle làm mặc định cho Liked Songs/Playlist và tắt lời mời Smart Shuffle.",
            "Prevents Smart Shuffle from being forced as default on playlists/Liked Songs and suppresses shuffle upsells."
    ),
    HIDE_AUDIOBOOKS_PODCAST_HERO(
            "hide_audiobooks_podcast_hero",
            "sp_hide_audiobooks_podcast_hero",
            false,
            Section.HOME_NAV,
            false,
            "Ẩn nhãn sách nói khóa & kệ Podcast Hero",
            "Hide audiobooks upsell & podcast hero shelves",
            "Ẩn chuỗi sách nói bị khóa và kệ Podcast Hero khổng lồ trên trang Home.",
            "Hides locked audiobook indicator strings and oversized Podcast Hero carousels on Home."
    ),
    RAISE_PIN_LIMIT(
            "raise_pin_limit",
            "sp_raise_pin_limit",
            true,
            Section.HOME_NAV,
            false,
            "Nâng trần ghim Thư viện (Tùy chỉnh 8–99)",
            "Raise Your Library pin limit",
            "Nâng giới hạn ghim phía ứng dụng từ 4 lên tới 50 (tùy chỉnh được trong Hub; máy chủ có thể vẫn giới hạn).",
            "Raises the client-side Library pin cap above 4 (configurable in Hub; server may still cap)."
    ),
    LOCAL_QUICK_PINS_DOCK(
            "local_quick_pins_dock",
            "sp_local_quick_pins",
            false,
            Section.HOME_NAV,
            false,
            "Thanh Ghim Nhanh cục bộ (Quick-Pins Dock)",
            "Local Quick-Pins launcher dock",
            "Ghim danh sách Playlist/Album/Podcast yêu thích cục bộ trên máy và mở thẳng 1 chạm bằng URI Spotify.",
            "Pin favorite Spotify playlist, album or podcast URIs locally on-device for 1-tap launch."
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "sp_double_back_exit",
            false,
            Section.HOME_NAV,
            false,
            "Nhấn Back 2 lần để thoát ứng dụng",
            "Double-Back exit guard",
            "Yêu cầu bấm Back 2 lần trong 2 giây để tránh lỡ tay thoát mất trang đang duyệt nhạc.",
            "Requires pressing Back twice within 2 seconds to prevent accidental app exits."
    ),

    // ---- APPEARANCE & VISUAL COMFORT ----
    DISABLE_CANVAS_LOOPS(
            "disable_canvas_loops",
            "sp_disable_canvas_loops",
            false,
            Section.APPEARANCE,
            true,
            "Tắt vòng lặp video nền Canvas",
            "Disable Canvas video loops",
            "Tắt cờ Canvas để giữ bìa album tĩnh sắc nét, giảm nóng máy, tiết kiệm pin và 4G.",
            "Disables Canvas background video loops to preserve album art, battery life and mobile data."
    ),
    OLED_BLACK_THEME(
            "oled_black_theme",
            null,
            true,
            Section.APPEARANCE,
            false,
            "Giao diện đen tuyền OLED (#000000)",
            "Spotify OLED black theme",
            "Đã viết lại tài nguyên màu tối #121212 thành đen chuẩn #000000 lúc vá APK (tĩnh).",
            "Static resource rewrite replacing #121212 dark surfaces with #000000 true black."
    ),
    OLED_NIGHT_VEIL(
            "oled_night_veil",
            "sp_oled_night_veil",
            false,
            Section.APPEARANCE,
            false,
            "Màn lọc đêm OLED & hạ sáng sâu",
            "OLED bedtime comfort veil & extra-dim",
            "Phủ lớp lọc ánh sáng xanh ấm dịu mắt và hạ độ sáng sâu hơn mức tối thiểu hệ thống khi nghe nhạc đêm.",
            "Applies a non-touchable warm blue-light comfort tint and extra-dim veil for nighttime listening."
    ),
    HIGH_REFRESH_120HZ(
            "high_refresh_120hz",
            "sp_high_refresh_120hz",
            false,
            Section.APPEARANCE,
            false,
            "Khóa tần số quét mượt 90/120Hz",
            "120Hz smooth scroll refresh lock",
            "Yêu cầu chế độ hiển thị tần số quét cao nhất trên cửa sổ Spotify để cuộn thư viện siêu mượt.",
            "Requests the display's highest refresh mode on Spotify windows for silky scrolling."
    ),
    MUTE_UI_HAPTICS(
            "mute_ui_haptics",
            "sp_mute_ui_haptics",
            false,
            Section.APPEARANCE,
            false,
            "Tắt rung phản hồi (Heart & UI Haptics)",
            "Mute heart & UI touch haptics",
            "Tắt cờ rung khi thả tim bài hát và giảm rung phản hồi giao diện.",
            "Disables heart-button haptic feedback flag and suppresses UI haptic triggers."
    ),

    // ---- PLAYBACK & AUDIO ERGONOMICS ----
    SMART_SLEEP_TIMER_PRO(
            "smart_sleep_timer_pro",
            "sp_sleep_timer_enabled",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Hẹn giờ ngủ Pro (Giảm âm mượt + Lắc gia hạn)",
            "Smart Sleep Timer Pro (Fade-out & Shake)",
            "Đếm ngược tự giảm âm lượng mượt 20 giây cuối rồi tạm dừng, hỗ trợ lắc máy gia hạn +5 phút.",
            "Countdown timer with gentle 20s volume fade-out before pause, auto-volume restore and shake-to-extend +5m."
    ),
    PER_DEVICE_AUDIO_PROFILES(
            "per_device_audio_profiles",
            "sp_per_device_audio",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Hồ sơ âm lượng riêng theo từng tai nghe/loa",
            "Per-device Bluetooth & wired volume profiles",
            "Tự ghi nhớ và khôi phục đúng mức âm lượng cho từng tai nghe Bluetooth, tai dây và loa máy.",
            "Automatically remembers and restores your preferred volume per Bluetooth device, wired headset or speaker."
    ),
    EAR_HEALTH_GUARD(
            "ear_health_guard",
            "sp_ear_health_guard",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Bảo vệ thính giác & khóa trần âm lượng",
            "Ear Health safe volume ceiling & guard",
            "Khóa trần âm lượng an toàn khi đeo tai nghe và nhắc nghỉ tai nếu nghe liên tục quá lâu.",
            "Enforces a configurable safe volume ceiling on headphones and reminds you during long sessions."
    ),
    AUDIO_CLARITY_EQ(
            "audio_clarity_eq",
            "sp_audio_clarity_eq",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Studio EQ độ nét & tăng âm lượng (Non-Root)",
            "Audio Clarity EQ & Loudness Studio",
            "Chỉnh EQ 5 băng tần, tăng Bass/Giọng hát và khuếch đại độ lớn âm thanh chuẩn Android AudioEffect.",
            "Non-root Android AudioEffect equalizer presets, vocal clarity boost and loudness enhancer."
    ),
    TOUCH_LOCK_VOL_SKIP(
            "touch_lock_vol_skip",
            "sp_touch_lock_vol_skip",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Khóa chạm Now Playing & giữ phím âm lượng chuyển bài",
            "Now Playing touch lock & volume-key track skip",
            "Khóa chạm chống vuốt nhầm khi bỏ túi/chạy bộ + nhấn giữ Vol+/Vol- để qua/lùi bài.",
            "One-tap screen touch lock overlay plus long-press Volume Up/Down to skip Next/Previous tracks."
    ),
    NOISY_AUTO_PAUSE_SHIELD(
            "noisy_auto_pause_shield",
            "sp_noisy_auto_pause",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tự dừng khi ngắt tai nghe & chặn tự phát loa xe",
            "Auto-pause on disconnect & car auto-play shield",
            "Dừng nhạc tức thì khi rút tai nghe/ngắt Bluetooth và chặn tự phát nhạc ngoài ý muốn khi nối lại loa.",
            "Instantly pauses on headphone/BT disconnect and guards against unwanted Bluetooth reconnect auto-play."
    ),
    FORCE_AUDIO_CAPTURE(
            "force_audio_capture",
            "sp_force_audio_capture",
            true,
            Section.PLAYBACK_AUDIO,
            true,
            "Mở khóa thu âm thanh nội bộ (RootlessJamesDSP / EQ)",
            "Force internal audio capture policy (DSP / EQ)",
            "Ép chính sách ALLOW_CAPTURE_BY_ALL để RootlessJamesDSP / Wavelet xử lý âm thanh Spotify không cần root.",
            "Clamps setAllowedCapturePolicy to ALLOW_CAPTURE_BY_ALL so RootlessJamesDSP and external EQ apps work non-root."
    ),

    // ---- LYRICS, DRIVING & PERSONAL VAULT ----
    KEEP_AWAKE_ENHANCED_LYRICS(
            "keep_awake_enhanced_lyrics",
            "sp_keep_awake_lyrics",
            false,
            Section.LYRICS_VAULT,
            false,
            "Giữ sáng màn hình & bật cờ Lyrics đa ngôn ngữ/xe hơi",
            "Keep screen awake & enhanced lyrics flags",
            "Giữ màn hình luôn sáng khi mở ứng dụng đọc lời bài hát + bật cờ lyrics đa ngôn ngữ và chế độ xe hơi.",
            "Keeps the screen awake for reading lyrics and enables multi-language and car-player lyrics flags."
    ),
    DRIVING_DESK_HUD(
            "driving_desk_hud",
            "sp_driving_desk_hud",
            false,
            Section.LYRICS_VAULT,
            false,
            "Chế độ lái xe / bàn làm việc nút to & xoay ngang",
            "Driving & Desk high-contrast HUD with landscape lock",
            "Mở lớp phủ điều khiển nút to tương phản cao cho giá đỡ ô tô/bàn làm việc kèm khóa xoay ngang.",
            "Floating high-contrast big-button media HUD for car/desk mounts with optional landscape orientation lock."
    ),
    PERSONAL_TRACK_NOTES_VAULT(
            "personal_track_notes_vault",
            "sp_track_notes_vault",
            false,
            Section.LYRICS_VAULT,
            false,
            "Sổ ghi chú bài hát & dấu mốc Podcast cục bộ",
            "Personal track notes & podcast timestamp vault",
            "Lưu ghi chú hợp âm, cảm xúc và mốc thời gian podcast 100% offline trên máy, hỗ trợ xuất/nhập JSON.",
            "100% offline on-device notes, mood tags and podcast timestamp bookmarks with JSON export/import."
    ),
    LISTENING_STATS_CURFEW(
            "listening_stats_curfew",
            "sp_listening_stats_curfew",
            false,
            Section.LYRICS_VAULT,
            false,
            "Thống kê giờ nghe cục bộ & nhắc giờ đi ngủ",
            "On-device listening stats & bedtime curfew",
            "Đếm thời gian nghe thực tế theo ngày/tuần hoàn toàn offline (0% telemetry) và nhắc nghỉ nếu nghe quá khuya.",
            "Privacy-first offline daily/total listening time tracker with optional bedtime curfew reminders."
    ),

    // ---- PRIVACY & NETWORK ----
    SANITIZE_SHARE_LINKS(
            "sanitize_share_links",
            "sp_sanitize_share_links",
            true,
            Section.PRIVACY_NETWORK,
            false,
            "Làm sạch tham số theo dõi trên link chia sẻ",
            "Sanitize share links",
            "Tự động cắt bỏ ?si=, utm_*, fbclid, gclid, nd, dlsi (có công tắc tùy chọn giữ tham số context).",
            "Strips tracking parameters (si, utm_*, fbclid, gclid, nd, dlsi) from shared Spotify URLs."
    ),
    ZERO_AD_ID_PRIVACY(
            "zero_ad_id_privacy",
            "sp_zero_ad_id",
            true,
            Section.PRIVACY_NETWORK,
            false,
            "Ẩn Advertising ID & bật giới hạn theo dõi quảng cáo",
            "Zero Advertising ID & telemetry hygiene",
            "Trả UUID toàn số 0 và isLimitAdTrackingEnabled=true cho Google AdvertisingIdClient$Info.",
            "Returns a zeroed UUID and limit-ad-tracking=true from AdvertisingIdClient$Info without breaking playback."
    ),
    BIOMETRIC_PIN_APP_LOCK(
            "biometric_pin_app_lock",
            "sp_biometric_pin_lock",
            false,
            Section.PRIVACY_NETWORK,
            false,
            "Khóa ứng dụng bằng Sinh trắc học & mã PIN PBKDF2",
            "Biometric & PBKDF2 PIN app lock",
            "Bảo vệ Spotify và gu nhạc cá nhân bằng vân tay/màn hình khóa hệ thống hoặc mã PIN băm PBKDF2-HMAC-SHA256.",
            "Protects Spotify with device biometric/keyguard authentication or a PBKDF2-HMAC-SHA256 hashed PIN."
    ),
    RECENTS_PRIVACY_SHIELD(
            "recents_privacy_shield",
            "sp_recents_privacy_shield",
            false,
            Section.PRIVACY_NETWORK,
            false,
            "Ẩn ảnh thu nhỏ Spotify trong màn hình Đa nhiệm",
            "Recents thumbnail privacy shield",
            "Áp dụng FLAG_SECURE động để không lộ bài hát/podcast đang nghe trong danh sách ứng dụng gần đây.",
            "Applies FLAG_SECURE dynamically so the Recents switcher hides what you are currently listening to."
    ),
    PER_APP_PROXY_ROUTER(
            "per_app_proxy_router",
            "sp_per_app_proxy",
            false,
            Section.PRIVACY_NETWORK,
            true,
            "Định tuyến Proxy HTTP/SOCKS5 riêng cho Spotify",
            "Per-app HTTP & SOCKS5 proxy router",
            "Cấu hình máy chủ HTTP hoặc SOCKS5 chỉ áp dụng bên trong Spotify mà không cần bật VPN toàn máy.",
            "Routes Spotify JVM traffic through a user-configured HTTP or SOCKS5 proxy without a system VPN."
    ),

    // ---- SETUP & COEXISTENCE ----
    ENABLE_THIRD_PARTY_WIDGETS(
            "enable_third_party_widgets",
            "sp_third_party_widgets",
            true,
            Section.SETUP,
            true,
            "Mở khóa Widget cho Launcher bên thứ ba & MIUI",
            "Enable third-party & MIUI launcher widgets",
            "Bật cờ allow_widget_providers_media_provider_access & is_miui_widget_enabled để sửa lỗi widget trắng.",
            "Enables media-provider access for third-party launcher widgets and MIUI dynamic widgets."
    ),
    SPOOF_APK_SIGNATURE(
            "spoof_apk_signature",
            "sp_spoof_apk_signature",
            true,
            Section.SETUP,
            true,
            "Khôi phục chữ ký gốc Spotify (Sửa lỗi màn hình trắng)",
            "Restore Spotify APK signature trust",
            "Giả lập chữ ký chứng chỉ gốc của Spotify cho các bước kiểm tra nội bộ (AdaptiveAuth, ClientIdentity, GMS), sửa lỗi Home trắng / thử lại.",
            "Restores Spotify's official signing certificate for self-package signature checks on re-signed builds, fixing blank Home and auth errors."
    ),
    ANDROID_AUTO_CAR_BRIDGE(
            "android_auto_car_bridge",
            "sp_android_auto_car_bridge",
            true,
            Section.SETUP,
            true,
            "Tương thích Android Auto & Màn hình ô tô (DHU)",
            "Android Auto & Car Head Unit Bridge",
            "Mở khóa danh sách caller Android Auto, DHU và Headunit Reloaded trên SpotifyMediaBrowserService để hiển thị và điều khiển ngon lành trên xe hơi.",
            "Expands SpotifyMediaBrowserService caller allowlist for Android Auto, DHU, and Headunit Reloaded on patched/cloned builds."
    ),
    NOW_PLAYING_SCROLL_LOCK(
            "now_playing_scroll_lock",
            "sp_now_playing_scroll_lock",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Khóa cuộn dọc màn hình Đang phát (Now Playing)",
            "Now Playing Vertical Scroll Lock",
            "Chặn thao tác trượt dọc vô ý trên màn hình Đang phát để không bị kéo xuống Lyrics/About Artist khi đang bấm nút điều khiển.",
            "Absorbs accidental vertical scroll drags on Now Playing so taps and horizontal track swipes stay rock-solid."
    ),
    TRUE_RANDOM_SHUFFLE_PLUS(
            "true_random_shuffle_plus",
            "sp_true_random_shuffle_plus",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Trộn nhạc ngẫu nhiên chuẩn Fisher-Yates (Shuffle+)",
            "True Random Fisher-Yates Queue Shuffler",
            "Cung cấp bộ trộn ngẫu nhiên không thiên vị chuẩn Fisher-Yates (SecureRandom) cho hàng đợi và ghim nhanh, tránh lặp lại các bài quen mặt.",
            "Provides unbiased SecureRandom Fisher-Yates queue permutation to break Spotify's repetitive shuffle bias."
    ),
    CUSTOM_ACCENT_THEME_STUDIO(
            "custom_accent_theme_studio",
            "sp_custom_accent_theme",
            false,
            Section.APPEARANCE,
            false,
            "Bảng màu chủ đạo & Accent HEX tùy biến",
            "Custom Accent & Theme Color Studio",
            "Đổi màu chủ đạo trực tiếp (Cyber Cyan, Sakura Rose, Violet, Amber Gold, Catppuccin hoặc mã HEX riêng) mà không cần vá lại APK.",
            "Live-switchable accent palette presets (Cyber Cyan, Sakura Rose, Violet, Gold, Catppuccin, or custom #RRGGBB) without re-patching."
    ),
    ULTRA_LITE_IMAGE_BLOCKER(
            "ultra_lite_image_blocker",
            "sp_ultra_lite_image_blocker",
            false,
            Section.PRIVACY_NETWORK,
            false,
            "Chế độ Siêu Nhẹ tiết kiệm 4G/5G (Chặn tải ảnh)",
            "Ultra-Lite Data Saver Image Blocker",
            "Tắt hiển thị ảnh bìa album/avatar qua Coil3 ImageViewTarget giúp siêu tiết kiệm dung lượng mạng và mượt cho máy yếu.",
            "Skips remote artwork/avatar rendering in Coil3 ImageViewTarget for maximum mobile-data savings and ultra-light memory use."
    ),
    VINYL_PITCH_REVERB_DSP(
            "vinyl_pitch_reverb_dsp",
            "sp_vinyl_pitch_reverb_dsp",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Hiệu ứng Vinyl Pitch, Nightcore & Slowed+Reverb",
            "Vinyl Pitch, Nightcore & Slowed+Reverb DSP",
            "Hiệu ứng âm thanh không gian PresetReverb chuẩn Android kết hợp cấu hình Slowed+Reverb, Vaporwave, Deep Vinyl & Nightcore.",
            "Non-root Android PresetReverb DSP with Slowed+Reverb, Vaporwave, Deep Vinyl, and Nightcore speed/pitch profiles."
    ),
    LAN_SERVER_AUDIO_STREAMER(
            "lan_server_audio_streamer",
            "sp_lan_server_audio_streamer",
            false,
            Section.LYRICS_VAULT,
            false,
            "Phát nhạc từ Server LAN / NAS cá nhân",
            "LAN & Personal Server Audio Streamer",
            "Trình phát trực tiếp luồng nhạc tự host qua HTTP/HTTPS (NAS, Navidrome, Subsonic, WebDAV LAN) ngay trong Spotify Aurora Hub.",
            "Streams self-hosted HTTP/HTTPS personal audio servers (LAN NAS, Navidrome, Subsonic, WebDAV) directly inside Aurora Hub."
    ),
    STEREO_BALANCE_MONO_STUDIO(
            "stereo_balance_mono_studio",
            "sp_stereo_balance_mono",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Cân bằng Loa Trái/Phải & Mono 1 bên tai",
            "Stereo Balance & Single-Ear Mono Studio",
            "Hiệu chỉnh cân bằng âm thanh trái/phải cho tai nghe lệch loa và chế độ Mono thoải mái khi đeo 1 bên tai.",
            "Left/right stereo balance calibration and single-ear Mono downmix comfort mode inside Aurora Hub."
    ),
    CROSS_PLATFORM_SONGLINK(
            "cross_platform_songlink",
            "sp_cross_platform_songlink",
            false,
            Section.LYRICS_VAULT,
            false,
            "Chuyển link Spotify sang Songlink & YouTube Music",
            "Cross-Platform Songlink Track Converter",
            "Chuyển đổi 1 chạm link bài hát Spotify sang Songlink (odesli.co) hoặc tìm nhanh trên YouTube Music để chia sẻ đa nền tảng.",
            "1-tap conversion of Spotify track links into universal Songlink (odesli.co) or YouTube Music search URLs."
    ),
    FOCUS_POMODORO_TIMER(
            "focus_pomodoro_timer",
            "sp_focus_pomodoro_timer",
            false,
            Section.LYRICS_VAULT,
            false,
            "Hẹn giờ tập trung Focus Pomodoro (25/5 · 50/10)",
            "Focus Pomodoro Music Session Timer",
            "Bộ đếm giờ tập trung Pomodoro tự động tạm dừng nhạc khi hết phiên làm việc và phát lại khi hết giờ nghỉ.",
            "Focus Pomodoro session timer that auto-pauses Spotify at focus end and resumes music after break."
    ),
    HD_ARTWORK_METADATA_SAVER(
            "hd_artwork_metadata_saver",
            "sp_hd_artwork_metadata_saver",
            false,
            Section.LYRICS_VAULT,
            false,
            "Lưu Snapshot bài đang phát & Bìa HD (.jsonl)",
            "HD Album Artwork & Metadata Saver",
            "Ghi lại tức thì thông tin bài đang phát kèm link Songlink & bìa HD vào Documents/SpotifyX0R/track_snapshots.jsonl.",
            "Saves live playing track metadata and HD Songlink lookup snapshots to Documents/SpotifyX0R/track_snapshots.jsonl."
    ),
    AUDIOPHILE_DAC_TELEMETRY(
            "audiophile_dac_telemetry",
            "sp_audiophile_dac_telemetry",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Thông số DAC / Bluetooth Audiophile (kHz)",
            "Audiophile DAC & Output Telemetry",
            "Đọc trực tiếp ngõ ra âm thanh Android (USB DAC, Bluetooth A2DP, 3.5mm) và tần số lấy mẫu kHz tối đa.",
            "Inspects active Android audio output routes (USB DAC, Bluetooth A2DP, Wired) and max sample rate in kHz."
    ),
    SMART_TRACK_AUTO_SKIPPER(
            "smart_track_auto_skipper",
            "sp_smart_track_auto_skipper",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tự động bỏ qua bài/nghệ sĩ trong sổ đen",
            "Smart Track Auto-Skipper",
            "Tự động nhấn Next trong 0.1s khi bài đang phát khớp từ khóa/nghệ sĩ bị chặn (ví dụ Sped Up, Remix, Live).",
            "Automatically skips playing tracks matching blacklisted keywords or artists (e.g. Sped Up, Remix, Live)."
    ),
    INSTANT_BLACKLIST_BUTTON(
            "instant_blacklist_button",
            "sp_instant_blacklist_button",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Nút 1 chạm chặn vĩnh viễn bài đang phát",
            "1-Tap Never Play Again Blacklist",
            "Thêm thẳng bài/nghệ sĩ đang phát vào danh sách tự bỏ qua và chuyển bài kế ngay lập tức.",
            "Adds the currently playing track or artist to the auto-skip blacklist and skips immediately."
    ),
    TRACK_AB_LOOP_REPEATER(
            "track_ab_loop_repeater",
            "sp_track_ab_loop_repeater",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Lặp đoạn A–B học nhạc & ngoại ngữ",
            "Track A-B Section Repeater",
            "Đánh dấu mốc A và B để lặp lại đúng đoạn điệp khúc, solo hoặc câu tiếng Anh trong Podcast.",
            "Marks A and B section timestamps for focused music practice or language listening loops."
    ),
    SAFE_OFFLINE_CACHE_CLEANER(
            "safe_offline_cache_cleaner",
            "sp_safe_offline_cache_cleaner",
            false,
            Section.PRIVACY_NETWORK,
            false,
            "Dọn Cache an toàn (Giữ nguyên nhạc Offline)",
            "Safe Offline Cache Cleaner",
            "Đo dung lượng bộ nhớ đệm và dọn sạch cacheDir/externalCacheDir mà không đụng bài đã tải offline.",
            "Measures and cleans app cache directories safely without touching downloaded offline Premium tracks."
    ),
    PODCAST_EPISODE_BOOKMARKS(
            "podcast_episode_bookmarks",
            "sp_podcast_episode_bookmarks",
            false,
            Section.LYRICS_VAULT,
            false,
            "Dấu trang Podcast & Audiobook theo mốc giờ",
            "Timestamped Episode Bookmarks",
            "Lưu mốc thời gian kèm ghi chú cho từng tập Podcast hoặc chương Audiobook đang nghe dở.",
            "Saves timestamped bookmarks with notes for Podcast episodes and Audiobook chapters."
    ),
    OFFLINE_MINI_WRAPPED(
            "offline_mini_wrapped",
            "sp_offline_mini_wrapped",
            false,
            Section.LYRICS_VAULT,
            false,
            "Mini Wrapped Offline & Lịch sử Scrobble",
            "Offline Mini Wrapped & Scrobble Log",
            "Thống kê Top nghệ sĩ và tổng lượt nghe ngay trong phiên hoàn toàn offline, không cần đợi cuối năm.",
            "Tracks session scrobbles offline and shows your live Top Artists Mini Wrapped anytime."
    ),
    DEDICATED_BASS_BOOST_DSP(
            "dedicated_bass_boost_dsp",
            "sp_dedicated_bass_boost_dsp",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tăng cường Sub-Bass chuyên dụng (0–100%)",
            "Dedicated Sub-Bass Boost Studio",
            "Điều khiển trực tiếp Android BassBoost AudioEffect (0–100%) tách riêng với 5-Band EQ cho EDM/Hip-Hop.",
            "Dedicated non-root Android BassBoost AudioEffect control (0-100%) independent of 5-Band EQ."
    ),
    FADE_IN_MORNING_ALARM(
            "fade_in_morning_alarm",
            "sp_fade_in_morning_alarm",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Báo thức nhạc Spotify tăng âm êm dịu (Fade-In)",
            "Gentle Fade-In Morning Alarm",
            "Hẹn giờ tự bật nhạc và tăng dần âm lượng từ 15% lên 65% mượt mà không gây giật mình.",
            "Schedules music playback with a smooth 15%-to-65% volume fade-in wake-up ramp."
    ),
    BT_MULTIPOINT_LOOP_GUARD(
            "bt_multipoint_loop_guard",
            "sp_bt_multipoint_loop_guard",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Chống lặp Pause/Resume tai nghe BT Multipoint",
            "Bluetooth Multipoint Loop Guard",
            "Chống hiện tượng Spotify tự Pause/Resume liên tục khi tai nghe Bluetooth kết nối đồng thời nhiều thiết bị.",
            "Suppresses rapid pause/resume bounce loops on Bluetooth Multipoint headphones."
    ),
    AUDIO_FOCUS_AUTO_RESUME(
            "audio_focus_auto_resume",
            "sp_audio_focus_auto_resume",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tự phát lại nhạc sau khi bị gián đoạn âm thanh",
            "Audio-Focus Auto-Resume Guard",
            "Tự động nối lại nhạc mượt mà sau khi cuộc gọi, thông báo hoặc video ngắn tạm chiếm quyền âm thanh.",
            "Recovers playback automatically after transient audio-focus interruptions."
    ),
    DAY_NIGHT_AUDIO_SCHEDULER(
            "day_night_audio_scheduler",
            "sp_day_night_audio_scheduler",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tự động đổi cấu hình Ngày / Đêm (22h–06h)",
            "Day/Night Audio & Visual Scheduler",
            "Tự kích hoạt lớp phủ dịu mắt OLED Bedtime Veil và cấu hình nghe đêm trong khung giờ 22:00–06:00.",
            "Automatically activates bedtime visual comfort and night audio rules between 22:00 and 06:00."
    ),
    ANKI_LYRIC_FLASHCARDS(
            "anki_lyric_flashcards",
            "sp_anki_lyric_flashcards",
            false,
            Section.LYRICS_VAULT,
            false,
            "Kho Flashcard học ngoại ngữ chuẩn Anki (.CSV)",
            "Anki-Ready Lyric Flashcards (.CSV)",
            "Lưu cụm từ hay trong lời bài hát/Podcast kèm dịch nghĩa và xuất định dạng .CSV nạp thẳng vào Anki.",
            "Saves lyric/podcast study phrases with translations in Anki-ready .CSV format."
    ),
    SHAKE_TO_SKIP_GESTURE(
            "shake_to_skip_gesture",
            "sp_shake_to_skip_gesture",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Lắc máy chuyển bài thông minh (Chống nhầm túi quần)",
            "Pocket-Safe Shake-to-Skip Gesture",
            "Lắc nhẹ điện thoại để qua bài khi chạy bộ/tay ướt, kèm ngưỡng gia tốc 2.6G và cooldown 2.5s chống bấm nhầm.",
            "Shake phone to skip tracks hands-free with a 2.6G threshold and 2.5s pocket-safe cooldown."
    ),
    LOW_BATTERY_ECO_GUARD(
            "low_battery_eco_guard",
            "sp_low_battery_eco_guard",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Chế độ tiết kiệm pin siêu dài khi Pin < 15%",
            "Low-Battery Eco Playback Guard",
            "Tự kích hoạt chế độ siêu nhẹ chặn ảnh khi pin dưới 15% giúp kéo dài tối đa thời lượng nghe nhạc.",
            "Automatically enables ultra-lite image saving when device battery drops to 15% or below."
    ),
    SESSION_M3U_QUEUE_BACKUP(
            "session_m3u_queue_backup",
            "sp_session_m3u_queue_backup",
            false,
            Section.LYRICS_VAULT,
            false,
            "Sao lưu hàng đợi & phiên nghe ra file .M3U",
            "Session M3U Queue Snapshot Backup",
            "Xuất toàn bộ chuỗi bài vừa nghe trong phiên ra tệp session_queue.m3u phòng khi lỡ mất hàng đợi.",
            "Exports your recent session tracks to session_queue.m3u so lost queues can always be restored."
    ),
    COMPACT_NOW_PLAYING_TICKER(
            "compact_now_playing_ticker",
            "sp_compact_now_playing_ticker",
            false,
            Section.LYRICS_VAULT,
            false,
            "Thanh Ticker bài đang phát siêu gọn",
            "Compact Floating Now-Playing Ticker",
            "Hiển thị thông tin bài đang phát siêu mảnh gọn khi lướt thư viện (mặc định TẮT, bật sống trong Hub).",
            "Optional compact track ticker status bar while browsing Library or Search (default OFF)."
    ),
    LRCLIB_SYNCED_LYRICS_FETCHER(
            "lrclib_synced_lyrics_fetcher",
            "sp_lrclib_synced_lyrics_fetcher",
            false,
            Section.LYRICS_VAULT,
            false,
            "Tải lời đồng bộ .LRC mở từ LRCLIB.net",
            "LRCLIB Open Synced Lyrics Fetcher",
            "Lấy lời bài hát đồng bộ miễn phí từ API mở lrclib.net cho các bài Indie/nhạc Việt thiếu lời trên Spotify.",
            "Fetches open synced lyrics from lrclib.net for Indie or regional tracks missing native Spotify lyrics."
    ),
    ROUNDY_UI_SOFT_CORNERS(
            "roundy_ui_soft_corners",
            "sp_roundy_ui_soft_corners",
            false,
            Section.APPEARANCE,
            false,
            "Bo tròn mềm giao diện RoundyUI (Material 3)",
            "RoundyUI Soft-Corner Polish",
            "Áp dụng bo tròn góc mềm mại qua ViewOutlineProvider cho khung giao diện và thẻ hiển thị.",
            "Applies modern Material 3 / iOS-style soft rounded corner outlines via ViewOutlineProvider."
    ),
    UPDATE_NAG_VERSION_SHIELD(
            "update_nag_version_shield",
            "sp_update_nag_version_shield",
            true,
            Section.SETUP,
            true,
            "Chặn nhắc cập nhật & Bảo vệ phiên bản đã vá",
            "Update Nag & Version Guard Shield",
            "Giảm thiểu popup đòi cập nhật phiên bản mới giúp giữ bản Spotify đã vá hoạt động ổn định lâu dài.",
            "Suppresses update nag prompts so your patched Spotify build stays intact."
    ),
    CLONE_PACKAGE(
            "clone_package",
            null,
            true,
            Section.SETUP,
            false,
            "Cài song song với bản gốc (Clone Package)",
            "Spotify clone package",
            "Bản cài đặt song song dưới tên gói riêng (ví dụ com.spotify.music.x0r), không đụng bản gốc.",
            "Installs patched Spotify side-by-side under an isolated package name without touching stock Spotify."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            null,
            true,
            Section.SETUP,
            false,
            "Đổi tên ứng dụng Spotify ngoài màn hình chính",
            "Custom Spotify app name",
            "Đổi nhãn ứng dụng trong tài nguyên lúc vá (ví dụ Spotify X0R) để dễ phân biệt với bản gốc.",
            "Rewrites Spotify's launcher display label at patch time (e.g. Spotify X0R)."
    ),
    REMOTE_CONFIG_FLAG_LAB(
            "remote_config_flag_lab",
            "sp_remote_config_flag_lab",
            false,
            Section.HIDDEN_LAB,
            true,
            "Quét & ghi đè cờ Remote Config (Flag Lab)",
            "Remote Config & Hidden Flag Explorer",
            "Quét động toàn bộ cờ thí nghiệm Remote Config trong Spotify, bật 6 preset cờ ẩn đề xuất và mở Dev Activities nếu có.",
            "Live privacy-guarded Remote Config flag scanner, 6 curated client experiment presets, override studio, and internal Activity launcher."
    ),
    LAB_KARAOKE_VOCAL_REMOVAL(
            "lab_karaoke_vocal_removal",
            SpotifySettings.KEY_LAB_KARAOKE,
            false,
            Section.HIDDEN_LAB,
            true,
            "Tách lời hát Karaoke & Vocal Mask v2 (2 cờ ẩn)",
            "Karaoke Vocal Isolation & Mask v2 (2 flags)",
            "Bật cờ ẩn tách giọng hát Karaoke (enable_vocal_removal & mask_v2) ngay trong trình phát lời bài hát. Khởi động lại Spotify để áp dụng.",
            "Enables Spotify's hidden Karaoke vocal-removal and mask v2 client flags inside lyrics. Restart Spotify to apply."
    ),
    LAB_TRANSCRIPT_VIDEO_PIP(
            "lab_transcript_video_pip",
            SpotifySettings.KEY_LAB_TRANSCRIPT_PIP,
            false,
            Section.HIDDEN_LAB,
            true,
            "Bản chép Podcast, Dịch & Video PiP (6 cờ ẩn)",
            "Podcast Transcripts, Translation & Video PiP (6 flags)",
            "Bật cờ ẩn bản chép Podcast, dịch lời, mục chương, Video PiP và chọn độ phân giải video. Khởi động lại Spotify để áp dụng.",
            "Enables hidden podcast transcripts, translation, chapter transcripts, Video PiP and video quality picker flags. Restart Spotify to apply."
    ),
    LAB_PLAYBACK_UX_SUITE(
            "lab_playback_ux_suite",
            SpotifySettings.KEY_LAB_PLAYBACK_UX,
            false,
            Section.HIDDEN_LAB,
            true,
            "Tốc độ v2, Hẹn giờ giảm âm mượt, Queue Peek & EQ (7 cờ ẩn)",
            "Speed v2, Sleep Fade, Queue Peek & Native EQ (7 flags)",
            "Bật cụm 7 cờ ẩn điều khiển phát: trang tốc độ v2, phím tắt tốc độ, giảm âm mượt khi hẹn giờ ngủ, xem trước Queue & EQ gốc.",
            "Enables 7 hidden playback flags: Speed v2 page/shortcuts, Sleep Timer fade-out, Queue peek/badge, and native Equalizer."
    ),
    LAB_DJ_CAR_SIGNIFIERS(
            "lab_dj_car_signifiers",
            SpotifySettings.KEY_LAB_DJ_CAR,
            false,
            Section.HIDDEN_LAB,
            true,
            "AI DJ Persona v2 & Nhãn Lossless ô tô (3 cờ ẩn)",
            "AI DJ Persona v2 & Car Lossless Badge (3 flags)",
            "Bật cờ ẩn AI DJ Persona v2, tùy chọn lời bình DJ và hiển thị nhãn chất lượng Lossless khi kết nối ô tô.",
            "Enables hidden AI DJ Persona v2, DJ voice commentary setting, and Car Lossless audio signifiers."
    ),
    LAB_AUTOMIX_CROSSFADE(
            "lab_automix_crossfade",
            SpotifySettings.KEY_LAB_AUTOMIX_CROSSFADE,
            false,
            Section.HIDDEN_LAB,
            true,
            "AI AutoMix, Crossfade & EQ điều khiển từ xa (6 cờ ẩn)",
            "AI AutoMix, Crossfade & Remote EQ Lab (6 flags)",
            "Mở khóa cụm 6 cờ ẩn chuyển bài mượt AutoMix, Crossfade, Always-On Equalizer và chỉnh EQ thiết bị từ xa.",
            "Unlocks 6 hidden flags: AutoMix transitions, DJ AutoMix, Crossfade, Always-On Equalizer, and remote-device EQ control."
    ),
    LAB_MUSIC_VIDEOS_SUITE(
            "lab_music_videos_suite",
            SpotifySettings.KEY_LAB_MUSIC_VIDEOS,
            false,
            Section.HIDDEN_LAB,
            true,
            "Chuyển đổi Music Video & MV đầy đủ (7 cờ ẩn)",
            "Music Videos & Full-Length Switch Lab (7 flags)",
            "Bật cụm 7 cờ ẩn nút chuyển Audio/Music Video, hiển thị MV đầy đủ, cài đặt MV và lời bài hát trên MV.",
            "Unlocks 7 hidden Music Video flags: animated audio/video switcher, full-length MVs, settings toggle, and MV lyrics."
    ),
    LAB_LYRICS_PRO_SUITE(
            "lab_lyrics_pro_suite",
            SpotifySettings.KEY_LAB_LYRICS_PRO,
            false,
            Section.HIDDEN_LAB,
            true,
            "Lời đa ngôn ngữ, Sticker & Lyrics trên ô tô (8 cờ ẩn)",
            "Multi-Language Lyrics, Stickers & Car Lab (8 flags)",
            "Bật cụm 8 cờ ẩn dịch lời đa ngôn ngữ, mở toàn màn hình mọi nơi, lưu lời offline, sticker lời bài hát và Lyrics trên Car Player.",
            "Unlocks 8 hidden Lyrics flags: multi-language translation, fullscreen anywhere, offline cache, lyric stickers, and Car Player lyrics."
    ),
    LAB_JAM_SOCIAL_SUITE(
            "lab_jam_social_suite",
            SpotifySettings.KEY_LAB_JAM_SOCIAL,
            false,
            Section.HIDDEN_LAB,
            true,
            "Tạo phòng Jam, Nghe chung & Blend nâng cao (6 cờ ẩn)",
            "Free Jam Hosting & Listen-Along Lab (6 flags)",
            "Bật cụm 6 cờ ẩn tạo phòng nghe chung Jam cho tài khoản thường, Listen-Along, mời Jam trên ô tô và Blend nâng cao.",
            "Unlocks 6 hidden social flags: Free Jam hosting, Listen-Along lists, in-car Jam invites, Blend add-to, and advanced curation."
    ),
    LAB_DIRECT_CHAT_MINICHAT(
            "lab_direct_chat_minichat",
            SpotifySettings.KEY_LAB_DIRECT_CHAT_MINICHAT,
            false,
            Section.HIDDEN_LAB,
            true,
            "Chat nội bộ, Group Chat & AI Voice MiniChat (11 cờ ẩn)",
            "Spotify Direct Chat & AI MiniChat Lab (11 flags)",
            "Bật cụm 11 cờ ẩn nhắn tin trực tiếp, Group Chat, bong bóng chat nổi, AI MiniChat tạo playlist và giọng nói thời gian thực.",
            "Unlocks 11 hidden chat flags: Direct Chat, Group Chat, floating NPV chat, AI MiniChat playlist generation, and realtime voice."
    ),
    LAB_DJ_MIXING_AI_PLAYLIST(
            "lab_dj_mixing_ai_playlist",
            SpotifySettings.KEY_LAB_DJ_MIXING_AI_PLAYLIST,
            false,
            Section.HIDDEN_LAB,
            true,
            "Bàn DJ trộn chuyển bài & AI Prompted Playlist (10 cờ ẩn)",
            "DJ Mixing Transitions & AI Playlist Lab (10 flags)",
            "Bật cụm 10 cờ ẩn trình chỉnh chuyển bài DJ thủ công trong Playlist và tạo/sửa Playlist bằng câu lệnh AI.",
            "Unlocks 10 hidden flags: manual DJ mixing transition editor in playlists and AI Prompted Playlist creation/editing."
    ),
    LAB_SNAKE_POWER_GESTURES(
            "lab_snake_power_gestures",
            SpotifySettings.KEY_LAB_SNAKE_POWER_GESTURES,
            false,
            Section.HIDDEN_LAB,
            true,
            "Game Rắn ăn bìa nhạc & Cử chỉ nhanh (8 cờ ẩn)",
            "Cover Art Snake Game & Power Gestures Lab (8 flags)",
            "Bật game ẩn Rắn săn mồi ăn bìa đĩa (Cover Art Snake), vuốt xếp hàng đợi, chạm tắt tiếng, chạm đúp bìa để tua & lưới nhanh.",
            "Unlocks Cover Art Snake mini-game, swipe-to-queue, tap-to-mute, multitap cover seek, and quick-settings grid."
    ),
    LAB_SOCIAL_CURATOR_COMMENTS(
            "lab_social_curator_comments",
            SpotifySettings.KEY_LAB_SOCIAL_CURATOR_COMMENTS,
            false,
            Section.HIDDEN_LAB,
            true,
            "Thống kê chủ Playlist, Listening Party & Bình luận (9 cờ ẩn)",
            "Curator Stats, Listening Party & Comments Lab (9 flags)",
            "Bật thống kê lượt nghe cho chủ Playlist, follower nhảy trực tiếp, Listening Party, Social Handle, bình luận & ghi chú clip.",
            "Unlocks Playlist Curator Stats, live follower counts, Listening Party cards, Social Handles, comments, and clip notes."
    ),
    LAB_VISUAL_ICONS_COLORS(
            "lab_visual_icons_colors",
            SpotifySettings.KEY_LAB_VISUAL_ICONS_COLORS,
            false,
            Section.HIDDEN_LAB,
            true,
            "Đổi Icon chính chủ, Dynamic Colors & Widget mới (6 cờ ẩn)",
            "Custom Icons, Dynamic Colors & Widget Lab (6 flags)",
            "Bật đổi icon app Spotify chính chủ, icon động theo Daylist, màu Material You Dynamic Colors, Widget tùy biến & bìa thư mục xếp chồng.",
            "Unlocks official Custom App Icons, Dynamic Daylist icon, Material You Dynamic Colors, customizable widgets, and stacked folder artwork."
    ),
    LAB_BEAT_REPEAT_PRO_QUEUE(
            "lab_beat_repeat_pro_queue",
            SpotifySettings.KEY_LAB_BEAT_REPEAT_PRO_QUEUE,
            false,
            Section.HIDDEN_LAB,
            true,
            "Lặp nhạc khớp nhịp BPM, Play-Next & Tải từ xa (6 cờ ẩn)",
            "Beat-Matched Repeat & Pro Queue Lab (6 flags)",
            "Bật lặp bài khớp nhịp BPM (Beat-Matched Repeat), vuốt Play-Next, Queue Peek cố định, nút tua nổi, Reshuffle & tải từ xa.",
            "Unlocks Beat-Matched Repeat, swipe-to-play-next, persistent Queue Peek, floating skip-ahead, Reshuffle, and remote downloads."
    ),
    LAB_IMPORT_BLENDS_FILTERS(
            "lab_import_blends_filters",
            SpotifySettings.KEY_LAB_IMPORT_BLENDS_FILTERS,
            false,
            Section.HIDDEN_LAB,
            true,
            "Nhập nhạc Import Music, Group Blends & Bộ lọc (10 cờ ẩn)",
            "Import Music, Group Blends & Smart Filters Lab (10 flags)",
            "Bật công cụ Import Music chính chủ, Group Blends, ẩn bài khỏi Blend, chụp nhanh Daylist và bộ lọc chồng nhiều lớp.",
            "Unlocks official Import Music tool, Group Blends, hide-from-Blend, Daylist snapshots, and stacked content filters."
    ),
    LAB_SMART_GLASSES_WEAR(
            "lab_smart_glasses_wear",
            SpotifySettings.KEY_LAB_SMART_GLASSES_WEAR,
            false,
            Section.HIDDEN_LAB,
            true,
            "Chế độ Kính thông minh & WearOS (3 cờ ẩn)",
            "Smart Glasses & WearOS Companion Lab (3 flags)",
            "Bật nhận diện & giao diện chiếu cho kính thông minh Smart Glasses cùng thông báo đồng bộ đồng hồ WearOS.",
            "Unlocks Smart Glasses detection, projected glasses experience, and WearOS watch companion notifications."
    ),
    LAB_INTERNAL_DEBUG_SUITE(
            "lab_internal_debug_suite",
            SpotifySettings.KEY_LAB_INTERNAL_DEBUG_SUITE,
            false,
            Section.HIDDEN_LAB,
            true,
            "Bộ đồ nghề Developer & Debug nội bộ (7 cờ ẩn)",
            "Spotify Internal Developer & Debug Tools Lab (7 flags)",
            "Bật menu Debug nội bộ, lớp phủ Debug View, chỉ số chất lượng mạng/lưu lượng và remote debugging cho lập trình viên.",
            "Unlocks internal Spotify Debug Tools, Debug View overlay, network/traffic quality reports, and remote debugging."
    ),
    LYRICS_LRC_EXPORTER(
            "lyrics_lrc_exporter",
            "sp_lyrics_lrc_exporter",
            false,
            Section.LYRICS_VAULT,
            false,
            "Sao chép & Xuất lời bài hát (.LRC)",
            "Lyrics Copy & Timed .LRC Exporter",
            "Sao chép toàn bộ lời bài hát 1 chạm và xuất tệp .lrc có mốc thời gian vào Documents/SpotifyX0R.",
            "1-tap full lyrics copy and timed .lrc file export into Documents/SpotifyX0R."
    ),
    PODCAST_SPONSORS(
            "podcast_sponsors", "sp_podcast_sponsors", false, Section.PLAYBACK_AUDIO, false,
            "Bỏ qua đoạn tài trợ podcast", "Podcast Sponsor Chapters",
            "Tự tua khi mã tập và thời lượng khớp. Gửi 4 ký tự đầu mã băm SHA-256 của tập tới SponsorBlock. Máy chủ thấy IP.",
            "Skip sponsor sections when episode ID and duration match. Sends a 4-character SHA-256 prefix to SponsorBlock, which can see your IP."
    ),
    CUSTOM_SPEED_STUDIO(
            "custom_speed_studio",
            "sp_custom_speed_studio",
            false,
            Section.PLAYBACK_AUDIO,
            false,
            "Tốc độ phát Nhạc & Podcast (0.5x–3.0x)",
            "Custom Music & Podcast Speed Studio",
            "Tùy chỉnh nhanh tốc độ phát từ 0.5x đến 3.0x kèm tùy chọn giữ nguyên tông giọng (Pitch Lock).",
            "Live playback speed presets from 0.5x to 3.0x with vocal Pitch Lock option."
    );

    public enum Section {
        SETTINGS("Lõi X0R", "X0R Core"),
        HIDDEN_LAB("Cờ ẩn & Phòng thí nghiệm", "Hidden Flags Lab"),
        ADS_DECLUTTER("Quảng cáo & Làm sạch", "Ads & Declutter"),
        HOME_NAV("Home & Thư viện", "Home & Library"),
        PLAYBACK_AUDIO("Âm thanh & Điều khiển", "Playback & Audio"),
        LYRICS_VAULT("Lyrics, Xe hơi & Sổ tay", "Lyrics, Car & Vault"),
        APPEARANCE("Giao diện & OLED", "Appearance & OLED"),
        PRIVACY_NETWORK("Quyền riêng tư & Mạng", "Privacy & Network"),
        SETUP("Cài đặt & Tương thích", "Setup & Coexistence");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
        }

        public String title(boolean vi) {
            return app.zaxor.aurora.AuroraI18n.localize(
                    vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                    titleEn, titleVi);
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final boolean requiresRestart;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    SpotifyPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            boolean requiresRestart,
            String titleVi,
            String titleEn,
            String descVi,
            String descEn
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.requiresRestart = requiresRestart;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public String title(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                titleEn, titleVi);
    }

    public String description(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                descEn, descVi);
    }

    public static SpotifyPatchFeature byId(String id) {
        if (id == null) return null;
        for (SpotifyPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
