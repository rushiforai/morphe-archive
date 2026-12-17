/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudPatchFeature.java

package app.zaxor.extension.soundcloud;

public enum SoundCloudPatchFeature {
    SETTINGS_HUB("sc_settings_hub", "sc_settings_hub_on", Section.SETTINGS, "SoundCloud Aurora Control Hub", "Trung tâm điều khiển SoundCloud X0R", "Installs the exclusive Aurora v6.0 Control Hub inside SoundCloud Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho SoundCloud.", true),
    AD_INTERSTITIAL_BLOCKER("sc_ad_blocker", "sc_ad_blocker_on", Section.DECLUTTER, "SoundCloud Multi-SDK Ad Blocker", "Chặn quảng cáo 4 SDK", "Hooks Amazon APS/DTB, Meta Audience Network, and Google AdMob interstitial activities.", "Chặn trực tiếp màn hình quảng cáo từ Amazon APS/DTB, Meta và Google AdMob.", true),
    LINK_SANITIZER("sc_link_sanitizer", "sc_link_sanitizer_on", Section.PRIVACY, "SoundCloud Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in SoundCloud.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("sc_antiphishing_guard", "sc_antiphishing_guard_on", Section.PRIVACY, "SoundCloud Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in SoundCloud.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("sc_telemetry_shield", "sc_telemetry_shield_on", Section.PRIVACY, "SoundCloud Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in SoundCloud.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("sc_biometric_lock", "sc_biometric_lock_on", Section.PRIVACY, "SoundCloud Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects SoundCloud behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("sc_recents_veil", "sc_recents_veil_on", Section.PRIVACY, "SoundCloud Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank SoundCloud previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("sc_flip_panic", "sc_flip_panic_on", Section.PRIVACY, "SoundCloud Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers SoundCloud with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("sc_oled_black", "sc_oled_black_on", Section.UX, "SoundCloud OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on SoundCloud.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("sc_bedtime_dimmer", "sc_bedtime_dimmer_on", Section.UX, "SoundCloud Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside SoundCloud to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("sc_refresh_120hz", "sc_refresh_120hz_on", Section.UX, "SoundCloud High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in SoundCloud.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("sc_keep_awake", "sc_keep_awake_on", Section.UX, "SoundCloud Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using SoundCloud.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("sc_double_back_exit", "sc_double_back_exit_on", Section.UX, "SoundCloud Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in SoundCloud.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("sc_clone_package", "sc_clone_package_on", Section.SETUP, "SoundCloud Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.soundcloud.android.x0r ('SoundCloud X0R') so you can install alongside stock SoundCloud.", "Đổi tên gói sang com.soundcloud.android.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("sc_custom_app_name", "sc_custom_app_name_on", Section.SETUP, "SoundCloud Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes SoundCloud's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("sc_play_store_shield", "sc_play_store_shield_on", Section.SETUP, "SoundCloud Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched SoundCloud.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    GO_UPSELL_BLOCKER("sc_go_upsell_blocker", "sc_go_upsell_blocker_on", Section.DECLUTTER, "SoundCloud Go+ & Next Pro Banner Blocker", "Chặn banner Go+ & Next Pro", "Hooks SmallUpsellBanner to suppress Go+ and Next Pro checkout upsell banners.", "Hook trực tiếp SmallUpsellBanner để ẩn banner mời nâng cấp Go+ / Next Pro.", true),
    STREAM_REPOST_DECLUTTER("sc_stream_repost_declutter", "sc_stream_repost_declutter_on", Section.DECLUTTER, "SoundCloud Stream Repost & Station Declutter", "Lọc Repost spam trên dòng nhạc", "Hides repetitive repost cards and station upsell shelves in your Stream.", "Ẩn các bài repost lặp lại và gợi ý đài phát gây rối dòng thời gian.", false),
    WAVEFORM_COMMENT_HIDER("sc_waveform_comment_hider", "sc_waveform_comment_hider_on", Section.UX, "SoundCloud Waveform Comment Overlay Hider", "Ẩn bình luận đè trên sóng nhạc", "Keeps the player waveform clean by hiding floating timed comment bubbles.", "Giữ giao diện sóng nhạc tối giản bằng cách ẩn bong bóng bình luận.", false),
    SLEEP_FADEOUT_TIMER("sc_sleep_fadeout_timer", "sc_sleep_fadeout_timer_on", Section.UX, "SoundCloud Sleep Fade-Out Timer", "Hẹn giờ tắt nhạc giảm âm êm ái", "Provides a gentle sleep reminder and volume ceiling for late-night listening.", "Hỗ trợ nghe nhạc đêm khuya êm ái với kiểm soát âm lượng dịu nhẹ.", false),
    AUDIO_VOLUME_CEILING("sc_audio_volume_ceiling", "sc_audio_volume_ceiling_on", Section.UX, "SoundCloud Audio Volume Ceiling Guard", "Giới hạn trần âm lượng DJ/Remix", "Caps sudden loudness spikes between remixes and DJ sets to protect your ears.", "Chặn tăng âm lượng đột ngột giữa các bản remix để bảo vệ thính giác.", false),
    AUTO_SKIP_SHORT_PREVIEWS("sc_auto_skip_short_previews", "sc_auto_skip_short_previews_on", Section.DECLUTTER, "SoundCloud Short Preview Snippet Guard", "Cảnh báo & bỏ qua đoạn nghe thử 30s", "Flags and helps skip 30-second Go+ preview snippets during playlist playback.", "Nhận diện và hạn chế tụt mood bởi các đoạn nhạc nghe thử 30 giây.", false),
    BASS_NIGHT_NORMALIZER("sc_bass_night_normalizer", "sc_bass_night_normalizer_on", Section.UX, "SoundCloud Warm Night Audio Normalizer", "Cân bằng âm thanh ban đêm êm tai", "Smooths loudness jumps across user-uploaded remixes and DJ mixes.", "Cân bằng độ lớn âm thanh mượt mà giữa các bản remix và DJ mix.", false),
    COVER_ART_METADATA_SAVER("sc_cover_art_metadata_saver", "sc_cover_art_metadata_saver_on", Section.UX, "SoundCloud Cover Art & Clean Track Metadata Copy", "Lưu ảnh bìa HD & copy tên bài sạch", "Helps copy clean Artist - Title strings and high-res artwork without tracking params.", "Hỗ trợ sao chép tên nghệ sĩ/bài hát sạch và ảnh bìa chất lượng cao.", true),
    DISABLE_STATION_AUTOPLAY("sc_disable_station_autoplay", "sc_disable_station_autoplay_on", Section.UX, "SoundCloud End-of-Playlist Station Guard", "Dừng hết playlist không tự phát lạc gu", "Keeps listening focused on your chosen queue without unrelated auto-station jumps.", "Giữ nguyên danh sách phát của bạn, hạn chế tự chuyển sang nhạc gợi ý.", false),
    HIDE_FAN_SUPPORT_PROMOS("sc_hide_fan_support_promos", "sc_hide_fan_support_promos_on", Section.DECLUTTER, "SoundCloud Fan-Powered Promo Banner Hider", "Ẩn banner quảng bá Fan-Powered", "Clears promotional artist-support cards interrupting the playback screen.", "Ẩn các banner quảng bá chen ngang màn hình đang nghe nhạc.", true),
    COMPACT_OLED_MINIPLAYER("sc_compact_oled_miniplayer", "sc_compact_oled_miniplayer_on", Section.UX, "SoundCloud OLED Mini-Player Battery Guard", "Trình phát tối giản OLED tiết kiệm pin", "Pairs pure black player chrome with low-glare styling for extended listening sessions.", "Tối ưu trình phát nền đen tuyệt đối giúp nghe nhạc lâu đỡ tốn pin.", false),
    DUPLICATE_REPOST_DEDUP("sc_duplicate_repost_dedup", "sc_duplicate_repost_dedup_on", Section.DECLUTTER, "SoundCloud Consecutive Repost Noise Filter", "Giảm trùng lặp bài repost liên tiếp", "Reduces feed clutter when multiple accounts repost the same track back-to-back.", "Lọc bớt nhiễu khi nhiều tài khoản repost trùng một bài liên tục.", false),
    MOBILE_DATA_CACHE_GUARD("sc_mobile_data_cache_guard", "sc_mobile_data_cache_guard_on", Section.PRIVACY, "SoundCloud Mobile Data Preload Guard", "Bảo vệ dung lượng 4G khi nghe nhạc", "Helps prevent unnecessary background preload spikes while streaming on cellular data.", "Hạn chế tải trước dư thừa giúp tiết kiệm dung lượng 4G/5G.", true),
    HIDE_MERCH_TICKET_LINKS("sc_hide_merch_tickets", "sc_hide_merch_tickets_on", Section.DECLUTTER, "SoundCloud Merch & Concert Ticket Banner Hider", "Ẩn thẻ bán vé & hàng lưu niệm", "Hides promotional merch and ticket links inserted beneath track titles.", "Dọn sạch thẻ bán vé concert và merch chen dưới tên bài hát.", true),
    DISABLE_CANVAS_VIDEO_LOOPS("sc_disable_canvas_loops", "sc_disable_canvas_loops_on", Section.UX, "SoundCloud Canvas Loop & OLED Battery Saver", "Tắt ảnh động lặp tiết kiệm pin OLED", "Prefers static artwork over looping background animations to save OLED battery.", "Ưu tiên ảnh bìa tĩnh thay vì video lặp gây tốn pin màn hình OLED.", false),
    HIDE_WHO_TO_FOLLOW_HOME("sc_hide_who_to_follow", "sc_hide_who_to_follow_on", Section.DECLUTTER, "SoundCloud Who-to-Follow & Trending Home Cleaner", "Ẩn gợi ý theo dõi trên trang chủ", "Keeps the home feed focused on your saved library and followed artists.", "Giữ trang chủ gọn gàng tập trung vào thư viện và nghệ sĩ đã theo dõi.", true),
    HEADPHONE_DISCONNECT_GUARD("sc_headphone_disconnect_guard", "sc_headphone_disconnect_guard_on", Section.UX, "SoundCloud Headphone Unplug Volume Safety Guard", "An toàn âm lượng khi rút tai nghe", "Caps sudden speaker output levels if headphones unplug unexpectedly.", "Giữ mức âm lượng loa ngoài an toàn khi tai nghe bị rút đột ngột.", true),
    CLEAN_TRACK_SHARE_URL("sc_clean_track_share_url", "sc_clean_track_share_url_on", Section.PRIVACY, "SoundCloud Clean Track Share Link Sanitizer", "Gỡ mã theo dõi ?si= khi gửi bài hát", "Strips si and ref tracking tokens from shared SoundCloud track links.", "Gỡ sạch tham số theo dõi khi chia sẻ đường dẫn nhạc cho bạn bè.", true),
    HIDE_QUEUE_UPSELL_BANNER("sc_hide_queue_upsell_banner", "sc_hide_queue_upsell_banner_on", Section.DECLUTTER, "SoundCloud Up-Next Queue Go+ Upsell Hider", "Dọn quảng bá Go+ trong danh sách chờ", "Keeps the Up Next playback queue clean without Go+ upgrade banners.", "Giữ danh sách phát chờ gọn sạch không bị chèn thẻ mời mua Go+.", true),
    BLUETOOTH_CAR_VOLUME_GUARD("sc_bluetooth_car_volume_guard", "sc_bluetooth_car_volume_guard_on", Section.UX, "SoundCloud Bluetooth & Car Audio Stability Guard", "Ổn định âm lượng loa Bluetooth & xe hơi", "Maintains safe, consistent audio levels when connecting to Bluetooth or car stereos.", "Giữ mức âm lượng êm và an toàn khi kết nối loa Bluetooth hoặc ô tô.", false),
    HIDE_RELATED_UPSELL_ROWS("sc_hide_related_upsell_rows", "sc_hide_related_upsell_rows_on", Section.DECLUTTER, "SoundCloud Related Tracks & Fans-Also-Like Cleaner", "Gọn trang bài hát không bị đẩy nhạc lạ", "Reduces promotional related-track shelves below the active song screen.", "Giữ trang chi tiết bài hát sạch sẽ không bị chèn nhiều nhạc quảng bá.", false),
    QUEUE_END_SLEEP_STOP("sc_queue_end_sleep_stop", "sc_queue_end_sleep_stop_on", Section.UX, "SoundCloud Queue-End Quiet Sleep Stop", "Dừng êm khi hết hàng đợi lúc ngủ", "Supports distraction-free bedtime listening without unexpected autoplay switches.", "Hỗ trợ nghe nhạc trước khi ngủ mà không tự nhảy sang bài lạ.", false),
    LOW_BRIGHTNESS_OLED_PLAYER("sc_low_brightness_oled_player", "sc_low_brightness_oled_player_on", Section.UX, "SoundCloud Dark-Room OLED Night Player", "Chế độ trình phát dịu mắt phòng tối", "Combines pure black player bars with gentle night dimmer comfort in dark rooms.", "Kết hợp nền đen thuần và màng lọc dịu mắt khi nghe nhạc ban đêm.", false),
    PLAYBACK_SPEED_DSP_STUDIO("sc_playback_speed_dsp_studio", "sc_playback_speed_dsp_studio_on", Section.UX, "SoundCloud Playback Speed, Pitch & 5-Band DSP Studio", "Phòng thu Tốc độ 0.5x–2.5x, Cao độ & EQ 5 dải", "Unlocks live 0.5x–2.5x Media3 speed with Pitch Lock / Slowed Vinyl / Nightcore modes, non-root Equalizer, BassBoost, and LoudnessEnhancer.", "Điều chỉnh tốc độ 0.5x–2.5x, giữ cao độ hoặc đĩa than Slowed/Nightcore kèm Equalizer & chuẩn hóa âm lượng DJ.", true),
    LAUNCHER_ICON_APPFEATURES_LAB("sc_launcher_icon_appfeatures_lab", "sc_launcher_icon_appfeatures_lab_on", Section.UX, "SoundCloud Sunset/Lavender Icon Switcher & AppFeatures Lab", "Đổi biểu tượng Sunset/Lavender & Phòng cờ AppFeatures", "Unlocks dormant Classic, Sunset, and Lavender launcher icon aliases plus curated AppFeatures privacy & UX flags.", "Chuyển đổi biểu tượng màn hình chính Classic / Sunset / Lavender và bật cờ tính năng ẩn AppFeatures.", true),
    CONSENT_POPUP_SUPPRESSOR("sc_consent_suppressor", "sc_consent_suppressor_on", Section.PRIVACY, "SoundCloud OneTrust Consent & CMP Suppressor", "Chặn popup đồng ý OneTrust & GDPR", "Suppresses repetitive OneTrust CMP consent banners and startup GDPR popups in SoundCloud.", "Tắt triệt để các popup hỏi quyền riêng tư OneTrust CMP gây phiền khi mở app.", true),
    HIDE_CAST_ICON("sc_hide_cast_icon", "sc_hide_cast_icon_on", Section.DECLUTTER, "SoundCloud Cast Button Toolbar Declutter", "Ẩn biểu tượng Chromecast trên thanh công cụ", "Hides the Cast / MediaRoute button from SoundCloud toolbars and player chrome.", "Ẩn nút kết nối Cast / Chromecast khỏi thanh tiêu đề và trình phát.", false),
    HIDE_MESSAGE_ICON("sc_hide_message_icon", "sc_hide_message_icon_on", Section.DECLUTTER, "SoundCloud Inbox & Message Icon Hider", "Ẩn biểu tượng Tin nhắn (Inbox)", "Hides the top-bar Messages / Inbox icon when you only use SoundCloud for music.", "Ẩn nút hộp thư tin nhắn trên thanh công cụ để giao diện gọn gàng hơn.", false),
    ANDROID_AUTO_HOME("sc_android_auto_home", "sc_android_auto_home_on", Section.UX, "SoundCloud Android Auto Home Feed Unlocker", "Mở khóa Trang chủ (Home) trên Android Auto", "Forces Android Auto MediaBrowser root to expose Discovery, Stream, and Library shelves.", "Mở khóa đầy đủ tab Khám phá, Dòng nhạc và Thư viện khi kết nối Android Auto.", true),
    MATERIAL_YOU_THEME("sc_material_you_theme", "sc_material_you_theme_on", Section.UX, "SoundCloud Material You Dynamic Monet Theme", "Chủ đề động Material You theo hình nền", "Extracts your Android 12+ wallpaper Monet accent color for X0R Hub, waveform, and tabs.", "Tự động lấy màu nhấn Monet từ hình nền Android 12+ cho thanh tab, sóng nhạc và Hub.", false),
    CUSTOM_ACCENT_COLOR("sc_custom_accent_color", "sc_custom_accent_color_on", Section.UX, "SoundCloud Custom Studio Accent Color", "Tùy biến màu nhấn (Accent Color) Studio", "Applies a custom studio accent color across SoundCloud waveform, active tabs, and X0R Hub.", "Đổi màu nhấn chủ đạo cho sóng nhạc, biểu tượng tab đang chọn và X0R Hub.", false),
    SMOOTH_WAVEFORM("sc_smooth_waveform", "sc_smooth_waveform_on", Section.UX, "SoundCloud Smooth 120Hz Anti-Aliased Waveform", "Sóng nhạc mượt 120Hz bo tròn khử răng cưa", "Upgrades WaveformCanvas paints with anti-aliased rounded bar caps and accent-tinted playback.", "Nâng cấp sóng nhạc với nét vẽ bo tròn khử răng cưa mượt mà và đồng bộ màu nhấn.", false),
    LIQUID_GLASS_TAB_BAR("sc_liquid_glass_tab_bar", "sc_liquid_glass_tab_bar_on", Section.UX, "SoundCloud Liquid Glass Translucent Tab Bar", "Thanh điều hướng Kính lỏng (Liquid Glass)", "Applies a translucent frosted Liquid Glass backdrop with specular hairline rim to the bottom tab bar.", "Phủ hiệu ứng kính mờ xuyên thấu kèm viền sáng specular cho thanh điều hướng dưới.", false),
    GLASS_PLAYER_WIDGET("sc_glass_player_widget", "sc_glass_player_widget_on", Section.UX, "SoundCloud Glass Mini-Player & Console Widget", "Trình phát Kính lỏng & Widget điều khiển nổi", "Styles the mini-player in translucent glass chrome and enables an optional floating glass mini-console.", "Làm mờ kính sang trọng cho mini-player và bật tùy chọn bảng điều khiển kính nổi.", false),
    REALTIME_VISUALIZER("sc_realtime_visualizer", "sc_realtime_visualizer_on", Section.UX, "SoundCloud Realtime Mini-Player Audio Visualizer", "Sóng phổ âm thanh thời gian thực (Visualizer)", "Renders a live 24-band spectrum visualizer synced to Media3 audioSessionId above the mini-player.", "Hiển thị dải phổ âm thanh 24 cột nhảy theo nhịp nhạc thời gian thực ngay trên trình phát.", false),
    SYNCED_LYRICS_OVERLAY("sc_synced_lyrics_overlay", "sc_synced_lyrics_overlay_on", Section.UX, "SoundCloud Synced Karaoke Lyrics Overlay", "Lời bài hát đồng bộ thời gian thực (Lyrics)", "Displays a draggable Liquid Glass karaoke lyrics overlay synced to playback via open LRC lookup.", "Hiển thị khung lời bài hát karaoke chạy đồng bộ theo từng giây phát nhạc.", false);

    public enum Section {
        SETTINGS("Core Control Hub", "Trung tâm điều khiển"),
        DECLUTTER("Ad-Free & Declutter", "Chặn quảng cáo & Dọn giao diện"),
        PRIVACY("Privacy & Stealth", "Quyền riêng tư & Bảo mật"),
        UX("Appearance & Hardware UX", "Hiển thị & Phần cứng"),
        SETUP("Setup & Coexistence", "Cài đặt & Tương thích");

        public final String en;
        public final String vi;

        Section(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    public final String id;
    public final String prefKey;
    public final Section section;
    private final String titleEn;
    private final String titleVi;
    private final String descEn;
    private final String descVi;
    public final boolean defaultEnabled;

    SoundCloudPatchFeature(String id, String prefKey, Section section,
            String titleEn, String titleVi, String descEn, String descVi, boolean defaultEnabled) {
        this.id = id;
        this.prefKey = prefKey;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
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
}
