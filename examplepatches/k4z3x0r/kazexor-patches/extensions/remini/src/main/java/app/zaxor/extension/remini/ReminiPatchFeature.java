// extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiPatchFeature.java
package app.zaxor.extension.remini;

public enum ReminiPatchFeature {
    DISABLE_ADS_MEDIATION("disable_ads_mediation", "feat_disable_ads_mediation", "PRIVACY", true, false,
            "Disable ads & mediation SDKs", "Chặn quảng cáo & SDK trung gian",
            "Strips Advertising ID / Privacy Sandbox permissions and guards AdMob, AppLovin, and IronSource SDK calls.",
            "Gỡ quyền AD_ID / Privacy Sandbox và chặn khởi tạo SDK quảng cáo AdMob, AppLovin, IronSource."),
    DISABLE_TELEMETRY("disable_telemetry", "feat_disable_telemetry", "PRIVACY", true, false,
            "Disable analytics & telemetry", "Tắt phân tích & theo dõi từ xa",
            "Opts out of Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly.",
            "Tắt thu thập dữ liệu Firebase Analytics, Crashlytics, Adjust và AppsFlyer."),
    REMOVE_MEDIA_LOCATION("remove_media_location", "feat_remove_media_location", "PRIVACY", true, true,
            "Remove media location permission", "Gỡ quyền đọc tọa độ EXIF ảnh",
            "Removes ACCESS_MEDIA_LOCATION from AndroidManifest so photo GPS EXIF coordinates stay private.",
            "Gỡ quyền ACCESS_MEDIA_LOCATION để bảo vệ tọa độ GPS trong ảnh cá nhân."),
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
            "Installs Remini X0R side-by-side alongside stock Remini.",
            "Cài song song Remini X0R cạnh bản Remini gốc không xung đột.");

    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    ReminiPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
