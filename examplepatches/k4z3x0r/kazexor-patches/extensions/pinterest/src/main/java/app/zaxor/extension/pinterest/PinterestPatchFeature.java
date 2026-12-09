// extensions/pinterest/src/main/java/app/zaxor/extension/pinterest/PinterestPatchFeature.java
package app.zaxor.extension.pinterest;

public enum PinterestPatchFeature {
    HIDE_PROMOTED_PINS("hide_promoted_pins", "feat_hide_promoted_pins", "ADS", true, false,
            "Hide promoted pins & ad data", "Ẩn ghim quảng cáo & dữ liệu ad",
            "Neutralizes promoted, sponsored, shopping-carousel, and native-ad pin flags live.",
            "Triệt tiêu mọi cờ ghim tài trợ, quảng cáo gốc và băng chuyền mua sắm."),
    HIDE_AD_VIEWS("hide_ad_views", "feat_hide_ad_views", "ADS", true, false,
            "Hide ad views & CTA chrome", "Ẩn khung giao diện quảng cáo",
            "Collapses Pinterest ad views, sponsored headers, and ad action bars to zero size.",
            "Thu gọn hoàn toàn các khung quảng cáo và nút mua hàng tài trợ."),
    HIDE_SHOPPING_PINS("hide_shopping_pins", "feat_hide_shopping_pins", "FEED", true, false,
            "Hide shopping & product pins", "Ẩn ghim mua sắm & sản phẩm",
            "Neutralizes shopping, catalog, and buyable-product indicators across feeds.",
            "Lọc bỏ cờ ghim sản phẩm và gian hàng mua sắm khỏi bảng tin."),
    DISABLE_GMA_AND_SANDBOX("disable_gma_and_sandbox", "feat_disable_gma_and_sandbox", "PRIVACY", true, true,
            "Disable Google Ads & Privacy Sandbox", "Tắt Google Ads & Privacy Sandbox",
            "Removes AdMob init metadata, AD_SERVICES_CONFIG property, and AD_ID permissions.",
            "Gỡ cấu hình AdMob, Privacy Sandbox và quyền định danh quảng cáo AD_ID."),
    DISABLE_APPSFLYER("disable_appsflyer", "feat_disable_appsflyer", "PRIVACY", true, false,
            "Disable AppsFlyer tracking", "Chặn theo dõi AppsFlyer",
            "Neutralizes AppsFlyerLib init() and reports stopped state so no attribution uploads.",
            "Vô hiệu hóa AppsFlyerLib để ngăn gửi dữ liệu phân bổ cài đặt."),
    DISABLE_BUGSNAG("disable_bugsnag", "feat_disable_bugsnag", "PRIVACY", true, true,
            "Disable Bugsnag crash tracking", "Tắt báo cáo Bugsnag",
            "Removes Bugsnag API key metadata so telemetry SDK never initializes.",
            "Xóa khóa API Bugsnag khỏi manifest để SDK không khởi chạy."),
    DISABLE_FIREBASE_ANALYTICS("disable_firebase_analytics", "feat_disable_firebase_analytics", "PRIVACY", true, true,
            "Disable Firebase & Google Analytics", "Tắt Firebase & Google Analytics",
            "Deactivates Firebase Analytics/Crashlytics/Perf and sets all consent flags to false.",
            "Vô hiệu hóa Firebase Analytics/Crashlytics/Perf và từ chối mọi quyền đo lường."),
    DISABLE_GOOGLE_ENGAGE("disable_google_engage", "feat_disable_google_engage", "PRIVACY", true, false,
            "Disable Google Engage integration", "Tắt tích hợp Google Engage",
            "Removes GoogleEngageBroadcastReceiver and neutralizes GoogleEngageWorker.",
            "Gỡ bộ nhận Google Engage và ngăn worker gửi gợi ý nội dung về Google."),
    SANITIZE_COPY_LINKS("sanitize_copy_links", "feat_sanitize_copy_links", "PRIVACY", true, false,
            "Sanitize copied links", "Làm sạch liên kết sao chép",
            "Strips tracking query params and resolves pin.it short URLs before clipboard write.",
            "Xóa tham số theo dõi và giải mã link rút gọn pin.it khi sao chép."),
    SANITIZE_SHARING_LINKS("sanitize_sharing_links", "feat_sanitize_sharing_links", "PRIVACY", true, false,
            "Sanitize sharing links", "Làm sạch liên kết chia sẻ",
            "Strips UTM, sfo, epik, and sender parameters from Android share sheet intents.",
            "Lọc sạch tham số UTM, sfo, epik, sender khỏi hộp thoại chia sẻ."),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection", "feat_disable_screenshot_detection", "PRIVACY", true, false,
            "Disable screenshot detection", "Tắt phát hiện chụp màn hình",
            "Removes DETECT_SCREEN_CAPTURE permission and blocks screen-capture callbacks.",
            "Gỡ quyền DETECT_SCREEN_CAPTURE và chặn phản hồi chụp màn hình."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Applies FLAG_SECURE to conceal Pinterest screens in Android Recents.",
            "Bật FLAG_SECURE ẩn ảnh xem trước Pinterest trong đa nhiệm."),
    DISPLAY_COMFORT("display_comfort", "feat_display_comfort", "SYSTEM", true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Warm OLED comfort dimmer (0–65%), Keep Screen Awake, and max display refresh rate.",
            "Lọc dịu mắt OLED (0–65%), giữ sáng màn hình và tần số quét tối đa."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "feat_floating_pill_and_diag", "SYSTEM", true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R control pill and redacted CrashGuard diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà và chẩn đoán an toàn CrashGuard."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "feat_clone_package_branding", "SYSTEM", false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs Pinterest X0R side-by-side alongside stock Pinterest.",
            "Cài song song Pinterest X0R cạnh bản gốc không xung đột.");

    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    PinterestPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
                          boolean buildTimeOnly, String titleEn, String titleVi, String descEn, String descVi) {
        this.featureId = featureId;
        this.prefKey = prefKey;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.buildTimeOnly = buildTimeOnly;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }
}
