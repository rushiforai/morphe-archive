/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java
// Java / Android API 26+ / 31-feature registry synced 1:1 with Kotlin InstagramFeatureId

package app.zaxor.extension.instagram;

public enum InstagramPatchFeature {
    SETTINGS_HUB("ig_settings_hub", "Settings", "Instagram X0R Aurora Hub", "Trung tâm cài đặt Instagram X0R", true),
    GHOST_STORY_VIEWER("ig_ghost_story_viewer", "Privacy", "Ghost Story Viewer", "Xem Story ẩn danh (chặn đã xem)", false),
    GHOST_DM_READ_RECEIPT("ig_ghost_dm_read_receipt", "Privacy", "Ghost DM Read-Receipt", "Chặn báo Đã Xem tin nhắn DM", false),
    STEALTH_DM_TYPING("ig_stealth_dm_typing", "Privacy", "Stealth DM Typing", "Ẩn trạng thái đang gõ tin nhắn", false),
    EPHEMERAL_SCREENSHOT_SHIELD("ig_ephemeral_screenshot_shield", "Privacy", "Screenshot Alert Shield", "Chặn báo chụp màn hình tin nhắn tự hủy", false),
    SPONSORED_FEED_REELS("ig_sponsored_feed_reels", "Ads & Feed", "Sponsored Feed & Reels Stripper", "Lọc bài quảng cáo Feed & Reels", true),
    META_AI_PURGE("ig_meta_ai_purge", "Ads & Feed", "Meta AI Surface Purge", "Ẩn Meta AI, nút nổi & gợi ý AI", true),
    THREADS_SUPPRESSOR("ig_threads_suppressor", "Ads & Feed", "Threads Cross-Promo Suppressor", "Ẩn gợi ý & quảng cáo chéo Threads", true),
    SUGGESTED_FOLLOW_HIDER("ig_suggested_follow_hider", "Ads & Feed", "Suggested Posts & Follow Hider", "Ẩn bài gợi ý & nút Theo dõi thừa", false),
    REELS_TAB_DECLUTTER("ig_reels_tab_declutter", "Ads & Feed", "Reels Tab Declutter", "Ẩn tab Reels & giảm xao nhãng", false),
    CLEAN_SHARE_URLS("ig_clean_share_urls", "Privacy", "Clean Share Tracking URLs", "Tẩy tham số igsh/utm khỏi link chia sẻ", true),
    ZERO_AD_ID_TELEMETRY("ig_zero_ad_id_telemetry", "Privacy", "Zero Ad ID & Telemetry", "Chặn Advertising ID & telemetry", true),
    TRUE_BLACK_OLED("ig_true_black_oled", "Appearance", "True Black OLED Surface", "Nền đen tuyệt đối #000000 OLED", false),
    OLED_BEDTIME_VEIL("ig_oled_bedtime_veil", "Appearance", "OLED Bedtime Veil", "Lớp phủ dịu mắt ban đêm OLED", false),
    REFRESH_120HZ("ig_refresh_120hz", "Appearance", "120Hz Smooth Scroll Lock", "Khóa tần số quét 120Hz mượt mà", true),
    CUSTOM_FONT_SCALE("ig_custom_font_scale", "Appearance", "Custom Font Scale Studio", "Tùy chỉnh cỡ chữ & tỷ lệ hiển thị", false),
    KEEP_SCREEN_AWAKE("ig_keep_screen_awake", "Playback", "Keep Screen Awake", "Giữ sáng màn hình khi xem Reels/Story", false),
    DOUBLE_BACK_EXIT("ig_double_back_exit", "Playback", "Double-Back Exit Guard", "Chống thoát nhầm (nhấn Back 2 lần)", false),
    MUTE_UI_HAPTICS("ig_mute_ui_haptics", "Playback", "Mute Heart & UI Haptics", "Tắt rung phản hồi khi thả tim/chạm", false),
    REELS_TOUCH_LOCK_VOL("ig_reels_touch_lock_vol", "Playback", "Reels Touch Lock & Vol Controls", "Khóa cảm ứng Reels & nút âm lượng", false),
    AUDIO_CLARITY_EQ("ig_audio_clarity_eq", "Audio & Focus", "Audio Clarity 5-Band EQ", "Cân bằng âm thanh 5 băng tần & tăng âm", false),
    EAR_HEALTH_CEILING("ig_ear_health_ceiling", "Audio & Focus", "Ear Health Volume Ceiling", "Giới hạn âm lượng bảo vệ thính giác", false),
    NOISY_AUTO_PAUSE("ig_noisy_auto_pause", "Audio & Focus", "Noisy Disconnect Auto-Pause", "Tự dừng phát khi rút tai nghe/Bluetooth", false),
    DOOMSCROLL_CURFEW("ig_doomscroll_curfew", "Audio & Focus", "Doomscroll Timer & Curfew", "Nhắc nghỉ cuộn Reels & giới nghiêm đêm", false),
    CAPTION_HASHTAG_VAULT("ig_caption_hashtag_vault", "Studios", "Offline Caption & Hashtag Vault", "Kho lưu Caption & Hashtag ngoại tuyến", true),
    BIOMETRIC_PIN_LOCK("ig_biometric_pin_lock", "Security", "Biometric & PBKDF2 PIN Lock", "Khóa ứng dụng bằng mã PIN PBKDF2", false),
    RECENTS_PRIVACY_SHIELD("ig_recents_privacy_shield", "Security", "Recents Thumbnail Shield", "Ẩn nội dung màn hình đa nhiệm", false),
    PROXY_ROUTER("ig_proxy_router", "Security", "Per-App HTTP & SOCKS5 Proxy", "Định tuyến Proxy HTTP/SOCKS5 riêng", false),
    CLONE_PACKAGE("ig_clone_package", "Setup", "Side-by-Side Clone Package", "Cài song song (com.instagram.android.x0r)", false),
    CUSTOM_APP_NAME("ig_custom_app_name", "Setup", "Custom Instagram App Name", "Đổi tên hiển thị ứng dụng Instagram", false),
    PLAY_STORE_UPDATE_SHIELD("ig_play_store_update_shield", "Setup", "Play Store Update Shield", "Chặn Google Play tự ghi đè bản vá", false),
    MOBILECONFIG_DEV_LAB("ig_mobileconfig_dev_lab", "Settings", "MobileConfig & Internal Dev Lab", "Phòng Lab MobileConfig & Cờ Ẩn Dev", false),
    HD_MEDIA_AVATAR_SAVER("ig_hd_media_avatar_saver", "Studios", "HD Media, Reels, Story & Avatar Saver", "Tải Ảnh, Reels, Story & Avatar HD", false),
    REELS_SPEED_STORY_FREEZE("ig_reels_speed_story_freeze", "Playback", "Reels Speed (0.5x–2.5x) & Story Freeze", "Tốc độ Reels & Đóng băng Story", false),
    ACCIDENTAL_ACTION_GUARD("ig_accidental_action_guard", "Privacy", "Accidental Like, Follow & Call Guard", "Khiên chống bấm nhầm Tim/Follow/Gọi", false),
    COPY_TRANSLATE_STUDIO("ig_copy_translate_studio", "Studios", "Bio, Comment Copy & Inline Translator", "Sao chép Bio/Comment & Dịch nhanh", false),
    RECALLED_DM_VIEWONCE_VAULT("ig_recalled_dm_viewonce_vault", "Privacy", "Recalled DM Vault & View-Once Archive", "Kho DM Thu hồi & Lưu View-Once", false);

    public final String id;
    public final String category;
    public final String titleEn;
    public final String titleVi;
    public final boolean defaultEnabled;

    InstagramPatchFeature(String id, String category, String titleEn, String titleVi, boolean defaultEnabled) {
        this.id = id;
        this.category = category;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.defaultEnabled = defaultEnabled;
    }

    public static InstagramPatchFeature byId(String id) {
        if (id == null) return null;
        for (InstagramPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
