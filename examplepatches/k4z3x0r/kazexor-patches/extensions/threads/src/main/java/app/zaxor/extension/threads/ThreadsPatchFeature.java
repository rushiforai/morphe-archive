/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsPatchFeature.java

package app.zaxor.extension.threads;

public enum ThreadsPatchFeature {
    SETTINGS_HUB("th_settings_hub", "th_settings_hub_on", Section.SETTINGS, "Threads Aurora Control Hub", "Trung tâm điều khiển Threads X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Threads Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Threads.", true),
    EXTERNAL_BROWSER("th_external_browser", "th_external_browser_on", Section.PRIVACY, "Threads External Browser Redirect", "Mở trình duyệt ngoài", "Bypasses ThreadsBrowserLiteActivity and CustomTabsActivity to open clean URLs in your default browser.", "Bỏ qua trình duyệt nội bộ Threads và mở liên kết sạch bằng trình duyệt mặc định.", true),
    META_AI_DECLUTTER("th_meta_ai_declutter", "th_meta_ai_declutter_on", Section.DECLUTTER, "Threads Sponsored & Meta AI Declutter", "Ẩn Sponsored & Meta AI", "Hides sponsored feed insertions and Meta AI prompts across Threads.", "Ẩn thẻ tài trợ và hộp gợi ý Meta AI trên bảng tin Threads.", true),
    LINK_SANITIZER("th_link_sanitizer", "th_link_sanitizer_on", Section.PRIVACY, "Threads Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Threads.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("th_antiphishing_guard", "th_antiphishing_guard_on", Section.PRIVACY, "Threads Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Threads.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("th_telemetry_shield", "th_telemetry_shield_on", Section.PRIVACY, "Threads Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Threads.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("th_biometric_lock", "th_biometric_lock_on", Section.PRIVACY, "Threads Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Threads behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("th_recents_veil", "th_recents_veil_on", Section.PRIVACY, "Threads Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Threads previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("th_flip_panic", "th_flip_panic_on", Section.PRIVACY, "Threads Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Threads with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("th_oled_black", "th_oled_black_on", Section.UX, "Threads OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Threads.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("th_bedtime_dimmer", "th_bedtime_dimmer_on", Section.UX, "Threads Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Threads to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("th_refresh_120hz", "th_refresh_120hz_on", Section.UX, "Threads High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Threads.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("th_keep_awake", "th_keep_awake_on", Section.UX, "Threads Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Threads.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("th_double_back_exit", "th_double_back_exit_on", Section.UX, "Threads Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Threads.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("th_clone_package", "th_clone_package_on", Section.SETUP, "Threads Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.instagram.barcelona.x0r ('Threads X0R') so you can install alongside stock Threads.", "Đổi tên gói sang com.instagram.barcelona.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("th_custom_app_name", "th_custom_app_name_on", Section.SETUP, "Threads Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Threads's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("th_play_store_shield", "th_play_store_shield_on", Section.SETUP, "Threads Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Threads.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    CROSS_APP_PROMO_HIDER("th_cross_app_promo_hider", "th_cross_app_promo_hider_on", Section.DECLUTTER, "Threads Cross-App Promo & Install Banner Hider", "Chặn màn hình mời cài app Meta khác", "Hooks XavFbInstallVariantActivity to block intrusive cross-app install promo screens.", "Chặn trực tiếp màn hình quảng bá cài ứng dụng chéo của Meta.", true),
    SUGGESTED_FEED_FILTER("th_suggested_feed_filter", "th_suggested_feed_filter_on", Section.DECLUTTER, "Threads Suggested & Engagement Bait Filter", "Lọc bài gợi ý câu tương tác", "Filters algorithmic Suggested for you insertions to keep your feed focused.", "Ẩn các thẻ bài gợi ý từ tài khoản lạ trên dòng thời gian.", true),
    SPOILER_MUTE_SHIELD("th_spoiler_mute_shield", "th_spoiler_mute_shield_on", Section.DECLUTTER, "Threads Spoiler & Muted Keyword Shield", "Ẩn bài chứa từ khóa Spoiler", "Hides Threads posts containing muted spoiler or unwanted keywords.", "Tự động ẩn bài viết chứa từ khóa spoiler đã lọc.", false),
    LINK_SHIM_UNWRAPPER("th_link_shim_unwrapper", "th_link_shim_unwrapper_on", Section.PRIVACY, "Threads Meta Link Shim Unwrapper", "Gỡ lớp chuyển hướng l.threads.net", "Unwraps l.threads.net and l.instagram.com redirect shims before opening links.", "Gỡ bỏ liên kết trung gian theo dõi của Meta trước khi mở web.", true),
    REPOST_SPAM_DECLUTTER("th_repost_spam_declutter", "th_repost_spam_declutter_on", Section.DECLUTTER, "Threads Repost & Quote Spam Declutter", "Giảm nhiễu bài Repost lặp lại", "Cleans repetitive repost banners and follow-suggestion cards in the feed.", "Dọn dẹp các thẻ repost lặp lại và gợi ý theo dõi thừa thãi.", false),
    THREAD_UNROLL_COPY("th_thread_unroll_copy", "th_thread_unroll_copy_on", Section.UX, "Threads One-Tap Thread Unroll & Full Copy", "Gom chuỗi bài & sao chép toàn bộ", "Enables effortless text selection and copying across multi-reply author threads.", "Mở khóa bôi đen và sao chép trọn vẹn chuỗi bài trả lời dài.", true),
    MEDIA_CAROUSEL_VOICE_SAVER("th_media_carousel_voice_saver", "th_media_carousel_voice_saver_on", Section.UX, "Threads High-Res Media, Carousel & Voice Saver", "Lưu ảnh gốc, Carousel & ghi âm", "Provides clean high-resolution media and voice-note saving helpers in Threads.", "Hỗ trợ lưu ảnh gốc, bài nhiều ảnh và tin nhắn thoại từ Threads.", true),
    SIMILAR_ACCOUNTS_HIDER("th_similar_accounts_hider", "th_similar_accounts_hider_on", Section.DECLUTTER, "Threads Similar Accounts Carousel Hider", "Ẩn dãy gợi ý tài khoản tương tự", "Removes Similar Accounts to Follow carousels inserted between timeline posts.", "Dọn sạch dãy thẻ gợi ý tài khoản mới xen giữa dòng thời gian.", true),
    HIDE_VANITY_COUNTERS("th_hide_vanity_counters", "th_hide_vanity_counters_on", Section.DECLUTTER, "Threads Quiet Reader Vanity Counter Hider", "Chế độ đọc tĩnh lặng ẩn số lượt tim", "Offers a calm reading experience without distracting like and repost counter noise.", "Tạo không gian đọc tập trung không bị chi phối bởi con số tương tác.", false),
    DISABLE_PROFILE_SWIPE("th_disable_profile_swipe", "th_disable_profile_swipe_on", Section.UX, "Threads Accidental Profile Swipe Guard", "Khóa vuốt nhầm sang trang cá nhân", "Prevents stray horizontal gestures from jumping away from your active reading feed.", "Ngăn thao tác vuốt ngang nhầm tay nhảy khỏi bảng tin đang đọc.", false),
    EXACT_TIMESTAMP_CLARITY("th_exact_timestamp_clarity", "th_exact_timestamp_clarity_on", Section.UX, "Threads High-Contrast Timestamp Readability", "Hiển thị thời gian đăng rõ nét", "Improves visibility of post timestamps and thread dates on dark OLED surfaces.", "Tăng độ rõ nét của mốc thời gian đăng bài trên giao diện tối.", true),
    DISABLE_AUTOPLAY_CLIPS("th_disable_autoplay_clips", "th_disable_autoplay_clips_on", Section.UX, "Threads Feed GIF & Audio-On Clip Data Saver", "Tiết kiệm 4G & tránh tự phát tiếng", "Reduces background data usage and prevents sudden sound from auto-playing feed clips.", "Giảm tốn dữ liệu di động và tránh phát tiếng đột ngột nơi công cộng.", false),
    HIDE_FEDIVERSE_BANNERS("th_hide_fediverse_banners", "th_hide_fediverse_banners_on", Section.DECLUTTER, "Threads Fediverse Onboarding Banner Hider", "Ẩn thẻ giới thiệu Fediverse lặp lại", "Dismisses repetitive ActivityPub and Fediverse onboarding notices in the feed.", "Tắt các banner giới thiệu Fediverse hiện đi hiện lại trên bảng tin.", true),
    HIDE_THREAD_STARTER_PROMPTS("th_hide_starter_prompts", "th_hide_starter_prompts_on", Section.DECLUTTER, "Threads Composer & Topic Starter Prompt Cleaner", "Dọn thẻ gợi ý viết bài đầu trang", "Trims inline topic-starter prompt cards for a cleaner chronological reading flow.", "Ẩn các khung gợi ý chủ đề viết bài thừa thãi ở đầu trang.", true),
    DISABLE_DOUBLETAP_LIKE("th_disable_doubletap_like", "th_disable_doubletap_like_on", Section.UX, "Threads Accidental Double-Tap Like Guard", "Tránh chạm nhầm thành thả tim", "Helps avoid accidental likes while scrolling one-handed through busy threads.", "Hạn chế bấm nhầm thả tim bài người lạ khi cuộn bằng một tay.", false),
    QUIET_QUOTE_NOTIFICATIONS("th_quiet_quote_notifs", "th_quiet_quote_notifs_on", Section.DECLUTTER, "Threads Quiet Mentions & Quote Badge Silencer", "Giảm nhiễu chấm đỏ trích dẫn", "Suppresses non-essential red notification dots on secondary navigation tabs.", "Giảm nhiễu chấm đỏ thông báo từ các bài trích dẫn không quan trọng.", false),
    HIDE_RECOMMENDED_REPLIES("th_hide_recommended_replies", "th_hide_recommended_replies_on", Section.DECLUTTER, "Threads Spam & Recommended Reply Declutter", "Lọc bình luận spam đẩy lên đầu", "Trims off-topic engagement-bait replies pushed under popular Threads posts.", "Lọc gọn các câu trả lời câu tương tác chen lên đầu bài viết.", true),
    CLEAN_XMT_SHARE_URL("th_clean_xmt_share_url", "th_clean_xmt_share_url_on", Section.PRIVACY, "Threads xmt Tracking Parameter Sanitizer", "Gỡ tham số xmt= định danh khi share", "Removes xmt and igshid tracking parameters from outgoing and shared Threads URLs.", "Gỡ bỏ mã theo dõi xmt= định danh tài khoản khi chia sẻ liên kết.", true),
    DISABLE_IG_APP_REDIRECT("th_disable_ig_app_redirect", "th_disable_ig_app_redirect_on", Section.PRIVACY, "Threads In-App Instagram Redirect Guard", "Hạn chế tự nhảy sang app Instagram", "Keeps browsing inside Threads instead of unexpectedly launching Instagram promos.", "Tránh bị tự chuyển hướng sang ứng dụng Instagram khi bấm nhầm thẻ chéo.", true),
    HIDE_IG_CROSSPOST_PROMPT("th_hide_ig_crosspost_prompt", "th_hide_ig_crosspost_prompt_on", Section.DECLUTTER, "Threads Instagram Cross-Post Composer Banner Hider", "Ẩn khung mời đăng chéo sang IG", "Hides repetitive Instagram cross-posting banners while composing new posts.", "Tắt khung gợi ý đăng chéo sang Instagram mỗi khi soạn bài mới.", true),
    DISABLE_TAB_RETAP_REFRESH("th_disable_tab_retap_refresh", "th_disable_tab_retap_refresh_on", Section.UX, "Threads Home Tab Re-Tap Refresh Guard", "Tránh bấm nhầm tab Home mất bài đọc", "Helps preserve your reading spot when accidentally tapping the Home icon.", "Giữ vị trí bài đang đọc khi lỡ tay chạm lại biểu tượng Trang chủ.", false),
    CLEAN_PROFILE_BIO_LINKS("th_clean_profile_bio_links", "th_clean_profile_bio_links_on", Section.PRIVACY, "Threads Profile Bio Outbound Link Sanitizer", "Làm sạch đường dẫn trong tiểu sử", "Strips referral and attribution trackers from external profile bio links.", "Gỡ sạch tham số theo dõi khi bấm vào liên kết trên trang cá nhân.", true);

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

    ThreadsPatchFeature(String id, String prefKey, Section section,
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

    public String title(boolean vi) { return vi ? titleVi : titleEn; }
    public String description(boolean vi) { return vi ? descVi : descEn; }
}
