/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111PatchFeature.java

package app.zaxor.extension.warp1111;

public enum Warp1111PatchFeature {
    SETTINGS_HUB("wp_settings_hub", "wp_settings_hub_on", Section.SETTINGS, "1.1.1.1 WARP Aurora Control Hub", "Trung tâm điều khiển 1.1.1.1 X0R", "Installs the exclusive Aurora v6.0 Control Hub inside 1.1.1.1 Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF).", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho 1.1.1.1 WARP.", true),
    FAST_SPLASH_BYPASS("wp_fast_splash", "wp_fast_splash_on", Section.DECLUTTER, "1.1.1.1 WARP Fast Splash Trim", "Tăng tốc màn hình khởi động", "Hooks SplashActivity.onCreate to remove splash transition animations on launch.", "Hook trực tiếp SplashActivity.onCreate để rút gọn màn hình chờ khởi động.", true),
    UNLIMITED_UI_PREVIEW("wp_unlimited_ui_preview", "wp_unlimited_ui_preview_on", Section.DECLUTTER, "1.1.1.1 WARP Unlimited UI Preview Mode", "Chế độ giao diện WARP+ Unlimited (Local UI)", "Hooks AccountData state locally to display the clean WARP+ Unlimited UI without upsell prompts (local UI only; server bandwidth unchanged).", "Hiển thị giao diện WARP+ Unlimited gọn sạch không có thẻ mời nâng cấp (chỉ tác dụng giao diện máy).", false),
    REFERRAL_UPSELL_HIDER("wp_referral_upsell_hider", "wp_referral_upsell_hider_on", Section.DECLUTTER, "1.1.1.1 WARP Referral & Upsell Banner Hider", "Ẩn banner giới thiệu & WARP+", "Hides WARP+ upgrade cards, Zero Trust prompts, and friend referral banners on the home screen.", "Ẩn các thẻ mời mua WARP+, Zero Trust và giới thiệu bạn bè.", true),
    SSL_PINNING_BYPASS("wp_ssl_pinning_bypass", "wp_ssl_pinning_bypass_on", Section.PRIVACY, "1.1.1.1 WARP Network Certificate Pinning Guard", "Tắt SSL Pinning (Chế độ kiểm tra mạng)", "Hooks OkHttp CertificatePinner checks so developers can inspect HTTPS traffic via local debugging proxies.", "Hook OkHttp CertificatePinner hỗ trợ kiểm tra kết nối HTTPS qua proxy nội bộ.", false),
    TELEMETRY_SHIELD("wp_telemetry_shield", "wp_telemetry_shield_on", Section.PRIVACY, "1.1.1.1 WARP Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Hooks FirebaseAnalytics and CrashlyticsCore to suppress background analytics and telemetry uploads.", "Hook trực tiếp FirebaseAnalytics và CrashlyticsCore để chặn gửi dữ liệu theo dõi nền.", true),
    LINK_SANITIZER("wp_link_sanitizer", "wp_link_sanitizer_on", Section.PRIVACY, "1.1.1.1 WARP Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("wp_antiphishing_guard", "wp_antiphishing_guard_on", Section.PRIVACY, "1.1.1.1 WARP Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    BIOMETRIC_APP_LOCK("wp_biometric_lock", "wp_biometric_lock_on", Section.PRIVACY, "1.1.1.1 WARP Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects 1.1.1.1 WARP behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("wp_recents_veil", "wp_recents_veil_on", Section.PRIVACY, "1.1.1.1 WARP Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank 1.1.1.1 WARP previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("wp_flip_panic", "wp_flip_panic_on", Section.PRIVACY, "1.1.1.1 WARP Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers 1.1.1.1 WARP with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("wp_oled_black", "wp_oled_black_on", Section.UX, "1.1.1.1 WARP OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("wp_bedtime_dimmer", "wp_bedtime_dimmer_on", Section.UX, "1.1.1.1 WARP Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("wp_refresh_120hz", "wp_refresh_120hz_on", Section.UX, "1.1.1.1 WARP High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz).", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("wp_keep_awake", "wp_keep_awake_on", Section.UX, "1.1.1.1 WARP Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively configuring 1.1.1.1 WARP.", "Ngăn màn hình tự tắt khi đang kiểm tra kết nối và cấu hình DNS.", false),
    CLONE_PACKAGE("wp_clone_package", "wp_clone_package_on", Section.SETUP, "1.1.1.1 WARP Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.cloudflare.onedotonedotonedotone.x0r ('1.1.1.1 X0R').", "Đổi tên gói sang com.cloudflare.onedotonedotonedotone.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("wp_custom_app_name", "wp_custom_app_name_on", Section.SETUP, "1.1.1.1 WARP Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes 1.1.1.1 WARP's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("wp_play_store_shield", "wp_play_store_shield_on", Section.SETUP, "1.1.1.1 WARP Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched 1.1.1.1 WARP.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false);

    public enum Section {
        SETTINGS("Core Control Hub", "Trung tâm điều khiển"),
        DECLUTTER("UI & Declutter", "Giao diện & Gọn sạch"),
        PRIVACY("Network, Privacy & Security", "Mạng, Quyền riêng tư & Bảo mật"),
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

    Warp1111PatchFeature(String id, String prefKey, Section section,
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
