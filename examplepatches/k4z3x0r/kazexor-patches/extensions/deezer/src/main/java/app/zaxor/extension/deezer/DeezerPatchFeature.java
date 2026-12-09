// extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerPatchFeature.java
package app.zaxor.extension.deezer;

public enum DeezerPatchFeature {

    DISABLE_TRACKING("disable_tracking", "feat_disable_tracking", "PRIVACY", true, false,
            "Disable analytics & attribution SDKs", "Tắt toàn bộ SDK theo dõi & phân tích",
            "Disables Adjust, Braze, Firebase Analytics/Crashlytics/Perf/Sessions, and Facebook AutoLog.",
            "Chặn Adjust, Braze, Firebase Analytics/Crashlytics/Perf/Sessions và Facebook AutoLog."),
    DISABLE_GOOGLE_ADS("disable_google_ads", "feat_disable_google_ads", "PRIVACY", true, true,
            "Disable Google Ads & Privacy Sandbox", "Tắt Google Ads & Privacy Sandbox",
            "Removes AdMob metadata, AD_SERVICES_CONFIG property, and Advertising ID permissions.",
            "Gỡ cấu hình AdMob, Privacy Sandbox và quyền định danh quảng cáo AD_ID."),
    UNISON_BRIDGE("unison_bridge", "feat_unison_bridge", "INTEGRATION", false, false,
            "Unison playlist bridge (opt-in)", "Cầu nối danh sách phát Unison",
            "Off-by-default RAM-only session observer supporting signed-in Unison playlist additions.",
            "Cầu nối tùy chọn lưu phiên trong RAM hỗ trợ thêm bài hát vào danh sách phát Unison."),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection", "feat_disable_screenshot_detection", "PRIVACY", true, false,
            "Disable screenshot detection", "Tắt phát hiện chụp màn hình",
            "Removes DETECT_SCREEN_CAPTURE permission and disables screen-capture callbacks.",
            "Gỡ quyền DETECT_SCREEN_CAPTURE và chặn thông báo chụp màn hình."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Applies FLAG_SECURE to conceal Deezer screens in Android Recents.",
            "Bật FLAG_SECURE ẩn ảnh xem trước Deezer trong đa nhiệm."),
    DISPLAY_COMFORT("display_comfort", "feat_display_comfort", "SYSTEM", true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Warm OLED comfort dimmer (0–65%), Keep Screen Awake for lyrics/car use, and max refresh.",
            "Lọc dịu mắt OLED (0–65%), giữ màn hình sáng khi xem lời bài hát và tần số quét tối đa."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "feat_floating_pill_and_diag", "SYSTEM", true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R control pill and redacted CrashGuard diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà và chẩn đoán an toàn CrashGuard."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "feat_clone_package_branding", "SYSTEM", false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs Deezer X0R side-by-side alongside stock Deezer.",
            "Cài song song Deezer X0R cạnh bản gốc không xung đột.");


    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    DeezerPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
