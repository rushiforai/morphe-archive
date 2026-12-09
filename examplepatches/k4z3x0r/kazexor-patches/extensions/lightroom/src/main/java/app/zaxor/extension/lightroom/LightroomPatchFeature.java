// extensions/lightroom/src/main/java/app/zaxor/extension/lightroom/LightroomPatchFeature.java
package app.zaxor.extension.lightroom;

public enum LightroomPatchFeature {
    DISABLE_ADS_MEDIATION("disable_ads_mediation", "feat_disable_ads_mediation", "PRIVACY", true, false,
            "Disable ads & mediation SDKs", "Chặn quảng cáo & SDK trung gian",
            "Strips Advertising ID / Privacy Sandbox permissions and guards AdMob, AppLovin, and IronSource SDK calls.",
            "Gỡ quyền AD_ID / Privacy Sandbox và chặn khởi tạo SDK quảng cáo AdMob, AppLovin, IronSource."),
    DISABLE_TELEMETRY("disable_telemetry", "feat_disable_telemetry", "PRIVACY", true, false,
            "Disable analytics & telemetry", "Tắt phân tích & theo dõi từ xa",
            "Opts out of Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly.",
            "Tắt thu thập dữ liệu Firebase Analytics, Crashlytics, Adjust và AppsFlyer."),
    DISABLE_ADOBE_ANALYTICS("disable_adobe_analytics", "feat_disable_adobe_analytics", "PRIVACY", true, false,
            "Disable Adobe Experience analytics", "Tắt phân tích Adobe Experience",
            "Live-toggleable guard blocking Adobe Marketing / Experience Analytics hit dispatches without affecting editing or login.",
            "Chặn gửi sự kiện theo dõi Adobe Marketing / Experience mà không ảnh hưởng đăng nhập hay chỉnh ảnh."),
    CLEAN_PROMO_CLUTTER("clean_promo_clutter", "feat_clean_promo_clutter", "UI", true, false,
            "Clean workspace & promo clutter", "Dọn gọn giao diện & thẻ quảng bá",
            "Hides distracting tutorial and promotional nag cards without bypassing any paid tier or license check.",
            "Ẩn thẻ hướng dẫn và băng rôn quảng bá gây rối mắt (tuyệt đối không can thiệp bản quyền/trả phí)."),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection", "feat_disable_screenshot_detection", "PRIVACY", true, false,
            "Disable screenshot detection", "Tắt phát hiện chụp màn hình",
            "Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and guards screen-capture callbacks.",
            "Gỡ quyền DETECT_SCREEN_CAPTURE và vô hiệu hóa callback báo chụp màn hình."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Opt-in FLAG_SECURE protection concealing private media projects in Android Recents.",
            "Bật FLAG_SECURE tùy chọn để ẩn dự án ảnh/video cá nhân trong trình đa nhiệm."),
    DISPLAY_COMFORT("display_comfort", "feat_display_comfort", "SYSTEM", true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and max display refresh rate.",
            "Lọc dịu mắt OLED (0–65%), giữ màn hình sáng khi xuất file và tần số quét tối đa."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "feat_floating_pill_and_diag", "SYSTEM", true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R control pill and redacted CrashGuard diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà và chẩn đoán an toàn CrashGuard."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "feat_clone_package_branding", "SYSTEM", false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs Lightroom X0R side-by-side alongside stock Lightroom Mobile.",
            "Cài song song Lightroom X0R cạnh bản Lightroom Mobile gốc không xung đột.");

    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    LightroomPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
