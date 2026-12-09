// extensions/vsco/src/main/java/app/zaxor/extension/vsco/VscoPatchFeature.java
package app.zaxor.extension.vsco;

public enum VscoPatchFeature {

    DOWNLOAD_POSTS("download_posts", "feat_download_posts", "MEDIA", true, false,
            "Original-quality post downloads", "Tải bài viết chất lượng gốc",
            "Hooks MediaDetailView to capture the active post URL for original-quality download.",
            "Gắn hook vào MediaDetailView để lưu ảnh/video VSCO độ phân giải gốc."),
    DOWNLOAD_PROFILE_PHOTOS("download_profile_photos", "feat_download_profile_photos", "MEDIA", true, false,
            "Full-size profile photo tools", "Tải ảnh đại diện nguyên gốc",
            "Hooks VSCO profile headers to save full-resolution creator avatars.",
            "Gắn hook vào khung hồ sơ để tải ảnh đại diện độ phân giải cao."),
    HIDE_UPSELLS_SUGGESTIONS("hide_upsells_suggestions", "feat_hide_upsells_suggestions", "UI", true, false,
            "Hide upsell banners & suggestions", "Ẩn banner nâng cấp & gợi ý",
            "Collapses VSCO membership upsell banners, trial dialogs, and suggested carousels.",
            "Ẩn biểu ngữ mời nâng cấp gói, hộp thoại dùng thử và dải gợi ý."),
    DISABLE_ADS_TELEMETRY("disable_ads_telemetry", "feat_disable_ads_telemetry", "PRIVACY", true, true,
            "Disable Google Ads & tracking", "Tắt quảng cáo & phân tích Google",
            "Removes AD_ID, Privacy Sandbox permissions, AdMob metadata, and Firebase analytics.",
            "Gỡ quyền AD_ID, Privacy Sandbox, cấu hình AdMob và phân tích Firebase."),
    DISABLE_LOCATION("disable_location", "feat_disable_location", "PRIVACY", false, true,
            "Remove location permissions", "Gỡ quyền truy cập vị trí",
            "Strips ACCESS_COARSE_LOCATION and ACCESS_MEDIA_LOCATION from VSCO.",
            "Gỡ bỏ quyền ACCESS_COARSE_LOCATION và ACCESS_MEDIA_LOCATION."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Applies FLAG_SECURE to conceal VSCO previews in Android Recents.",
            "Bật FLAG_SECURE ẩn ảnh xem trước VSCO trong đa nhiệm."),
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
            "Installs VSCO X0R side-by-side alongside stock VSCO.",
            "Cài song song VSCO X0R cạnh bản gốc không xung đột.");


    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    VscoPatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
