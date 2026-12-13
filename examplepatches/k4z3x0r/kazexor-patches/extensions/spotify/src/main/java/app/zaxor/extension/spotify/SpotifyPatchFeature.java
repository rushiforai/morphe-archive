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
            "Hiển thị nút X0R mờ trên góc màn hình để mở nhanh trung tâm điều khiển Aurora X0R v5.1 (mặc định TẮT — luôn mở được từ thẻ Spotify X0R trong Cài đặt Spotify).",
            "Shows a draggable translucent X0R pill to open the Aurora X0R v5.1 control hub anytime (default OFF — always reachable from the exclusive Spotify X0R card inside Spotify Settings)."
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
            false,
            Section.ADS_DECLUTTER,
            false,
            "Làm rỗng hàng đợi Esperanto GetAds (Thử nghiệm)",
            "Empty Esperanto ad queue (Experimental)",
            "Trả phản hồi GetAdsResponse rỗng cho truy vấn Esperanto (opt-in; không cam kết chặn audio ad phía server).",
            "Returns an empty GetAdsResponse for Esperanto GetAds queries (opt-in; does not claim to block server audio ads)."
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
            Section.SETTINGS,
            false,
            "Quét & ghi đè cờ Remote Config (Flag Lab)",
            "Remote Config & Hidden Flag Explorer",
            "Quét động toàn bộ cờ thí nghiệm Remote Config trong Spotify, bật cờ ẩn đề xuất và mở Dev Activities nếu có.",
            "Live privacy-guarded Remote Config flag scanner, override studio, and internal Activity launcher."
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

    public static SpotifyPatchFeature byId(String id) {
        if (id == null) return null;
        for (SpotifyPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
