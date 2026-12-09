// extensions/brave/src/main/java/app/zaxor/extension/brave/BravePatchFeature.java
// Java / Android API 26+ / Canonical 25 toggleable/build-time Brave X0R features

package app.zaxor.extension.brave;

@SuppressWarnings("unused")
public enum BravePatchFeature {
    // Privacy & Telemetry (8)
    BLOCK_TELEMETRY("block_telemetry", "brave_block_telemetry", "PRIVACY", true, false, false,
            "Block telemetry & crash uploads", "Chặn telemetry & tải crash",
            "Disables P3A/stats reporting, crash minidump uploaders, and Play install referrer.",
            "Tắt báo cáo P3A/thống kê, dịch vụ gửi crash minidump và Play install referrer."),
    STRIP_TRACKING_PARAMS("strip_tracking_params", "brave_strip_tracking_params", "PRIVACY", true, false, false,
            "Strip tracking parameters", "Lọc tham số theo dõi URL",
            "Removes UTM, fbclid, gclid, igsh, and ad trackers from copied & shared URLs while preserving auth links.",
            "Xóa UTM, fbclid, gclid, igsh khỏi link sao chép/chia sẻ mà vẫn giữ nguyên link đăng nhập."),
    BLOCK_MOTION_SENSORS("block_motion_sensors", "brave_block_motion_sensors", "PRIVACY", true, false, false,
            "Block motion sensors", "Chặn cảm biến chuyển động",
            "Stops web pages from reading accelerometer/gyroscope sensors for browser fingerprinting.",
            "Ngăn trang web đọc gia tốc kế/con quay hồi chuyển để tạo dấu vân tay trình duyệt."),
    STOP_CONTENT_CAPTURE("stop_content_capture", "brave_stop_content_capture", "PRIVACY", true, false, false,
            "Stop text sharing with system", "Chặn chia sẻ nội dung trang với hệ thống",
            "Prevents page text from being streamed to Android's ContentCapture service.",
            "Ngăn gửi nội dung trang web tới dịch vụ ContentCapture của hệ thống Android."),
    PRIVACY_PERMISSIONS("privacy_permissions", "brave_privacy_permissions", "PRIVACY", true, true, false,
            "Brave privacy permissions", "Gỡ quyền theo dõi & phần cứng thừa",
            "Build-time manifest cleanup of ad attribution, promoted notifications, and unused XR permissions.",
            "Gỡ quyền quảng cáo, thông báo quảng bá và quyền XR không dùng ngay từ Manifest."),
    ALLOW_INCOGNITO_SCREENSHOTS("allow_incognito_screenshots", "brave_allow_incognito_screenshots", "PRIVACY", false, true, false,
            "Allow incognito screenshots", "Cho phép chụp ảnh tab Ẩn danh",
            "Opt-in build-time removal of FLAG_SECURE restrictions inside Incognito tabs.",
            "Tùy chọn gỡ chặn chụp màn hình (FLAG_SECURE) trong chế độ Ẩn danh."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "brave_privacy_recents_shield", "PRIVACY", false, false, true,
            "Privacy recents shield", "Che màn hình ở Ứng dụng gần đây",
            "Hides Brave preview thumbnails from the Android Recents switcher.",
            "Ẩn ảnh xem trước của Brave trong trình chuyển đổi Ứng dụng gần đây."),
    STOP_PROMO_NOTIFICATIONS("stop_promo_notifications", "brave_stop_promo_notifications", "PRIVACY", true, false, false,
            "Stop promo notifications", "Chặn thông báo quảng cáo & mẹo",
            "Blocks Chromium tips scheduler, Brave Rewards onboarding reminders, and retention promos.",
            "Chặn lịch thông báo mẹo Chromium, nhắc nhở Rewards và chiến dịch giữ chân."),

    // Ads, Clean UI & NTP (8)
    DISABLE_ADS("disable_ads", "brave_disable_ads", "UI", true, false, false,
            "Disable sponsored NTP & Rewards ads", "Tắt quảng cáo NTP & Brave Rewards",
            "Suppresses sponsored new-tab takeover images and Brave Rewards ad signup popups.",
            "Ẩn ảnh nền tài trợ trên Tab mới và hộp thoại đăng ký Brave Rewards."),
    CLEAN_NEW_TAB("clean_new_tab", "brave_clean_new_tab", "UI", true, false, false,
            "Clean New Tab Page", "Làm sạch trang Tab mới (NTP)",
            "Filters sponsored wallpapers, Brave Stats clutter, and sponsored tiles on New Tab.",
            "Lọc ảnh nền quảng cáo, thống kê thừa và ô tài trợ trên trang Tab mới."),
    TURN_OFF_BRAVE_NEWS("turn_off_brave_news", "brave_turn_off_brave_news", "UI", true, false, false,
            "Turn off Brave News", "Tắt hoàn toàn Brave News",
            "Forces Brave News disabled by policy across New Tab, settings, and feed startup.",
            "Tắt triệt để nguồn tin Brave News trên Tab mới, cài đặt và nền."),
    STRIP_MENU_BLOAT("strip_menu_bloat", "brave_strip_menu_bloat", "UI", true, false, false,
            "Strip menu & settings bloat", "Gỡ Wallet/Leo/News/VPN khỏi menu",
            "Hides Brave Wallet, Leo AI, Rewards, News, and VPN rows from the 3-dot menu and settings.",
            "Ẩn Brave Wallet, Leo AI, Rewards, News và VPN khỏi menu 3 chấm và cài đặt."),
    BLOCK_POPUPS_RATINGS("block_popups_ratings", "brave_block_popups_ratings", "UI", true, false, false,
            "Block popups & rating dialogs", "Chặn hộp thoại đánh giá & quảng bá",
            "Suppresses Rate Brave surveys, ad-free callouts, and Open-in-Brave nag dialogs.",
            "Chặn khảo sát đánh giá Brave, lời nhắc quảng bá và popup làm phiền."),
    SKIP_FIRST_RUN("skip_first_run", "brave_skip_first_run", "UI", true, false, false,
            "Skip welcome & onboarding screens", "Bỏ qua màn hình chào mừng",
            "Skips first-run welcome, search engine choice, and onboarding prompts on fresh installs.",
            "Bỏ qua màn hình chào mừng và thiết lập ban đầu khi cài mới."),
    NTP_FOUR_COLUMN_TILES("ntp_four_column_tiles", "brave_ntp_four_column_tiles", "UI", false, true, false,
            "Brave NTP four-column tiles", "Lưới 4 cột cho ô Tab mới",
            "Keeps pinned & most-visited tiles in a 4-column grid even when a background image is enabled.",
            "Giữ lưới 4 cột cho trang hay truy cập ngay cả khi bật hình nền Tab mới."),
    AUTO_HIDE_TOOLBAR_A11Y("auto_hide_toolbar_a11y", "brave_auto_hide_toolbar_a11y", "UI", false, true, false,
            "Auto-hide toolbar with accessibility", "Tự ẩn thanh địa chỉ khi bật Trợ năng",
            "Allows the address bar to auto-hide while scrolling even when accessibility services are enabled.",
            "Cho phép thanh địa chỉ tự ẩn khi cuộn kể cả khi bật dịch vụ Trợ năng."),

    // Performance, Tabs & Display (6)
    STARTUP_PERF_OPT("startup_perf_opt", "brave_startup_perf_opt", "PERF", true, false, false,
            "Startup performance optimization", "Tối ưu tốc độ khởi động Brave",
            "Eliminates unused OEM/carrier partner I/O, ThreadPool waits, and 10s startup timeouts.",
            "Loại bỏ đọc cấu hình nhà mạng OEM thừa giúp Brave khởi động nhanh hơn."),
    STOP_BACKGROUND_WAKEUPS("stop_background_wakeups", "brave_stop_background_wakeups", "PERF", true, false, false,
            "Stop background sync wakeups", "Chặn đánh thức đồng bộ nền",
            "Stops background sync jobs from waking the device when Brave is idle.",
            "Ngăn tác vụ đồng bộ nền đánh thức thiết bị khi Brave không dùng."),
    KEEP_TABS_LOADED("keep_tabs_loaded", "brave_keep_tabs_loaded", "PERF", true, false, false,
            "Keep all tabs loaded", "Giữ nguyên tab đang mở",
            "Stops Brave from overriding your active tab with a New Tab Page after inactivity.",
            "Ngăn Brave tự đẩy tab đang đọc ra nền để mở Tab mới sau thời gian chờ."),
    CLOSE_TAB_GROUP_ORDER("close_tab_group_order", "brave_close_tab_group_order", "PERF", true, false, false,
            "Close tab in group order", "Chuyển về tab trước trong nhóm",
            "Pre-selects the previous tab inside the same tab group when closing the active tab.",
            "Tự chọn tab liền trước trong cùng nhóm khi đóng tab hiện tại."),
    AMOLED_BLACK_THEME("amoled_black_theme", "brave_amoled_black_theme", "PERF", true, false, false,
            "AMOLED black theme", "Giao diện đen thuần AMOLED",
            "Remaps dark theme charcoal chrome surfaces to true #000000 black while keeping light mode intact.",
            "Chuyển nền xám tối của trình duyệt sang đen tuyền #000000 tiết kiệm pin OLED."),
    FORCE_MAX_REFRESH_RATE("force_max_refresh_rate", "brave_force_max_refresh_rate", "PERF", true, false, false,
            "Force max refresh rate", "Ép tần số quét tối đa (120Hz+)",
            "Picks your display's highest refresh rate mode at native resolution for ultra-smooth scrolling.",
            "Chọn tần số quét cao nhất của màn hình giúp cuộn trang siêu mượt."),

    // Display Comfort, System & Cloning (3)
    DISPLAY_COMFORT("display_comfort", "brave_display_comfort", "SYSTEM", false, false, false,
            "OLED comfort dimmer & Keep awake", "Lọc dịu mắt OLED & Giữ sáng màn hình",
            "Applies an adjustable warm eye-comfort dimmer (0–65%) and optional Keep Screen On.",
            "Bật lớp lọc dịu mắt chống chói (0–65%) và tùy chọn giữ sáng màn hình khi đọc."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "brave_floating_pill_and_diag", "SYSTEM", true, false, true,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & Bảo vệ CrashGuard",
            "Draggable non-blocking quick hub pill plus redacted CrashGuard diagnostics.",
            "Nút nổi di chuyển nhanh mở Hub điều khiển cùng chẩn đoán CrashGuard ẩn danh."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "brave_clone_package_branding", "SYSTEM", false, true, false,
            "Clone package & custom app name", "Cài song song (Clone) & Đổi tên app",
            "Installs Brave X0R side-by-side alongside stock Brave with isolated authorities & permissions.",
            "Cài Brave X0R song song với bản gốc mà không xung đột dữ liệu hay quyền.");

    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    private final boolean buildTimeOnly;
    private final boolean securityCritical;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    BravePatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
                      boolean buildTimeOnly, boolean securityCritical,
                      String titleEn, String titleVi, String descEn, String descVi) {
        this.featureId = featureId;
        this.prefKey = prefKey;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.buildTimeOnly = buildTimeOnly;
        this.securityCritical = securityCritical;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }

    public boolean isBuildTimeOnly() {
        return buildTimeOnly;
    }

    public boolean isSecurityCritical() {
        return securityCritical;
    }
}
