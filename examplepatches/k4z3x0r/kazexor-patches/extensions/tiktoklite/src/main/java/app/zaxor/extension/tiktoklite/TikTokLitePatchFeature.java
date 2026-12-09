// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLitePatchFeature.java
package app.zaxor.extension.tiktoklite;

public enum TikTokLitePatchFeature {
    HIDE_FEED_ADS("hide_feed_ads", "feat_hide_feed_ads", "FEED", true, false,
            "Hide feed ads & sponsored videos", "Chặn quảng cáo trên feed",
            "Filters sponsored ad entries from MiniLite and main TikTok Lite feeds.",
            "Lọc bỏ video quảng cáo tài trợ khỏi bảng tin TikTok Lite."),
    CLEAN_SHARE_LINKS("clean_share_links", "feat_clean_share_links", "PRIVACY", true, false,
            "Clean share links", "Làm sạch liên kết chia sẻ",
            "Strips tracking query params and promotional text from shared TikTok links.",
            "Xóa tham số theo dõi và chữ quảng cáo khỏi liên kết chia sẻ TikTok."),
    STOP_VIDEO_LOOPING("stop_video_looping", "feat_stop_video_looping", "PLAYBACK", true, false,
            "Stop video looping", "Tắt tự động lặp lại video",
            "Stops TTVideoEngine from automatically looping finished videos.",
            "Ngăn TTVideoEngine tự phát lặp lại video sau khi chạy hết."),
    SHOW_EXACT_COUNTS("show_exact_counts", "feat_show_exact_counts", "UI", true, false,
            "Show exact counts", "Hiển thị con số chính xác",
            "Replaces abbreviated 1.2K/1.0M badges with exact formatted counters.",
            "Thay thế số rút gọn 1.2K/1.0M bằng con số chính xác đầy đủ."),
    SHOW_VIDEO_SEEKBAR("show_video_seekbar", "feat_show_video_seekbar", "PLAYBACK", true, false,
            "Show video seekbar", "Hiển thị thanh tua video",
            "Forces the interactive video progress scrubber visible on feed videos.",
            "Luôn bật thanh tua thời gian tương tác cho video trên bảng tin."),
    PREFER_CLEAN_DOWNLOAD("prefer_clean_download", "feat_prefer_clean_download", "PLAYBACK", true, false,
            "Prefer clean playback download", "Ưu tiên nguồn phát sạch khi tải",
            "Uses the cleaner playback video URL when permitted saves run.",
            "Ưu tiên nguồn URL phát gốc sạch hơn khi lưu video được phép."),
    DISABLE_SCREENSHOT_DETECTION("disable_screenshot_detection", "feat_disable_screenshot_detection", "PRIVACY", true, false,
            "Disable screenshot detection", "Tắt phát hiện chụp màn hình",
            "Strips DETECT_SCREEN_CAPTURE permission and disables capture callbacks.",
            "Gỡ quyền DETECT_SCREEN_CAPTURE và chặn thông báo chụp màn hình."),
    BLOCK_AD_TELEMETRY("block_ad_telemetry", "feat_block_ad_telemetry", "PRIVACY", true, true,
            "Strip ad ID & tracking permissions", "Gỡ quyền định danh quảng cáo",
            "Removes AD_ID, Privacy Sandbox attribution, and Play referrer permissions.",
            "Xóa quyền AD_ID, Privacy Sandbox và Play Install Referrer."),
    PAUSE_FIRST_VIDEO("pause_first_video", "feat_pause_first_video", "PLAYBACK", false, false,
            "Pause first video on launch", "Tạm dừng video đầu khi mở app",
            "Prevents loud autoplay on the first video immediately after cold launch.",
            "Ngăn video đầu tiên tự phát ồn ào ngay lúc vừa mở ứng dụng."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", "feat_privacy_recents_shield", "PRIVACY", false, false,
            "Privacy recents shield", "Khiên ẩn đa nhiệm",
            "Applies FLAG_SECURE to hide TikTok Lite thumbnails in Android Recents.",
            "Bật FLAG_SECURE để ẩn ảnh xem trước trong màn hình đa nhiệm."),
    DISPLAY_COMFORT("display_comfort", "feat_display_comfort", "SYSTEM", true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Warm OLED comfort dimmer, Keep Screen Awake, and max display refresh rate.",
            "Lọc dịu mắt OLED tùy chỉnh, giữ màn hình sáng và tần số quét tối đa."),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag", "feat_floating_pill_and_diag", "SYSTEM", true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking X0R Hub pill and redacted Safe Mode diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà và chẩn đoán CrashGuard."),
    CLONE_PACKAGE_BRANDING("clone_package_branding", "feat_clone_package_branding", "SYSTEM", false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs TikTok Lite X0R alongside stock TikTok Lite without conflicts.",
            "Cài song song TikTok Lite X0R cạnh bản gốc không xung đột.");

    public final String featureId;
    public final String prefKey;
    public final String category;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    TikTokLitePatchFeature(String featureId, String prefKey, String category, boolean defaultEnabled,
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
