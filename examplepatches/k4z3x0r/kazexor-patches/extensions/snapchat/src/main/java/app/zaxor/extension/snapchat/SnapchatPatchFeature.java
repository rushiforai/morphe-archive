// extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatPatchFeature.java
package app.zaxor.extension.snapchat;

public enum SnapchatPatchFeature {

    DISABLE_ADS_BLIZZARD("disable_ads_blizzard", "feat_disable_ads_blizzard", "PRIVACY", true, false,
            "Disable ads & Blizzard analytics", "Chặn quảng cáo & phân tích Blizzard",
            "Blocks ad gates, chat feed sponsored requests, Blizzard uploads, and AD_ID permissions.",
            "Chặn quảng cáo Stories/Spotlight/Chat, tắt tải lên Blizzard và gỡ quyền AD_ID."),
    DISABLE_LOCATION("disable_location", "feat_disable_location", "PRIVACY", true, false,
            "Disable location & Loda services", "Tắt vị trí & dịch vụ nền Loda",
            "Reports no location provider, strips location permissions, and disables Loda components.",
            "Ẩn nhà cung cấp vị trí, gỡ quyền định vị và vô hiệu hóa dịch vụ nền Loda."),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection", "feat_disable_screenshot_detection", "PRIVACY", true, false,
            "Disable screenshot & recording flags", "Gỡ quyền phát hiện chụp/quay màn hình",
            "Removes Android 14/15 DETECT_SCREEN_CAPTURE & DETECT_SCREEN_RECORDING permissions.",
            "Gỡ quyền DETECT_SCREEN_CAPTURE và DETECT_SCREEN_RECORDING khỏi manifest."),
    HIDE_MY_AI_TEAM_SNAP("hide_my_ai_team_snap", "feat_hide_my_ai_team_snap", "UI", true, false,
            "Hide My AI & Team Snapchat rows", "Ẩn dòng My AI & Team Snapchat",
            "Live-toggleable chat feed filter collapsing My AI and Team Snapchat rows.",
            "Lọc trực tiếp bảng chat để ẩn dòng My AI và Team Snapchat."),
    SHOW_DISCLAIMER("show_disclaimer", "feat_show_disclaimer", "SYSTEM", true, false,
            "Show honest compatibility disclaimer", "Hiển thị cảnh báo tương thích",
            "One-time notice that signature spoofing is excluded and stock Argos may block modified login.",
            "Thông báo một lần về việc không giả mạo chữ ký Argos theo chính sách bảo mật."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Applies FLAG_SECURE to conceal Snapchat screens in Android Recents.",
            "Bật FLAG_SECURE ẩn ảnh xem trước Snapchat trong đa nhiệm."),
    DISPLAY_COMFORT("display_comfort", "feat_display_comfort", "SYSTEM", true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Warm OLED comfort dimmer (0–65%), Keep Screen Awake, and highest display refresh rate.",
            "Lọc dịu mắt OLED (0–65%), giữ sáng màn hình và tần số quét tối đa."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "feat_floating_pill_and_diag", "SYSTEM", true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R control pill and redacted CrashGuard diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà và chẩn đoán an toàn CrashGuard."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "feat_clone_package_branding", "SYSTEM", false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs Snapchat X0R side-by-side alongside stock Snapchat.",
            "Cài song song Snapchat X0R cạnh bản gốc không xung đột.");


    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    SnapchatPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
