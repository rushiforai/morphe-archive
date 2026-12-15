/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutPatchFeature.java
// Java / Android API 26+ / Clean-Room CapCut 20.5.0 feature catalog (22 modular patches)

package app.zaxor.extension.capcut;

public enum CapCutPatchFeature {
    SETTINGS_HUB("cc_settings_hub", "cc_settings_hub", true, Section.SETUP,
            "Trung tâm điều khiển Aurora", "Aurora Control Hub",
            "Gắn mục cài đặt CapCut X0R độc quyền trong Cài đặt CapCut và phím tắt màn hình chính.",
            "Installs the exclusive CapCut X0R entry inside CapCut Settings and a launcher shortcut."),
    SPLASH_AD_SKIPPER("cc_splash_ad_skipper", "cc_splash_ad_skipper", true, Section.DECLUTTER,
            "Bỏ qua quảng cáo khởi động nóng", "Skip hot-start splash ads",
            "Tự động đóng màn hình quảng cáo khởi động nóng (HotStartSplashAdActivity) để vào thẳng trình dựng.",
            "Immediately finishes HotStartSplashAdActivity so CapCut opens straight to your projects."),
    CLEAN_ENDING_GUARD("cc_clean_ending_guard", "cc_clean_ending_guard", true, Section.DECLUTTER,
            "Gỡ kiểm tra watermark & đoạn kết mặc định", "Clean ending & watermark guard",
            "Giảm phiền nhiễu kiểm tra watermark khi xuất video và giữ khung dựng gọn gàng.",
            "Bypasses intrusive watermark export/use checks for a cleaner editing workflow."),
    UPSELL_DECLUTTER("cc_upsell_declutter", "cc_upsell_declutter", false, Section.DECLUTTER,
            "Ẩn biểu ngữ quảng bá & popup mẫu", "Hide upsell banners & promo popups",
            "Ẩn các thẻ khuyến mãi, biểu ngữ nhắc đăng ký và popup làm gián đoạn màn hình chính.",
            "Hides intrusive promotional banners and upsell popups on the main studio workspace."),
    TELEMETRY_FIREWALL("cc_telemetry_firewall", "cc_telemetry_firewall", false, Section.DECLUTTER,
            "Tường lửa chặn đo lường nền", "Telemetry & analytics firewall",
            "Giảm gửi tín hiệu đo lường hành vi nền và gỡ mã theo dõi khỏi liên kết chia sẻ.",
            "Suppresses background analytics telemetry and strips tracking tokens from shared links."),
    LINK_PHISHING_GUARD("cc_link_phishing_guard", "cc_link_phishing_guard", true, Section.DECLUTTER,
            "Làm sạch link & chống giả mạo", "Clean links & phishing guard",
            "Xóa tham số utm_*/tt_*/share_id và cảnh báo tên miền Punycode/IP giả mạo.",
            "Strips utm_*/tt_*/share_id tracking params and flags Punycode/raw-IP links offline."),
    STORAGE_CACHE_CLEANER("cc_storage_cache_cleaner", "cc_storage_cache_cleaner", false, Section.DECLUTTER,
            "Dọn bộ nhớ đệm tạm an toàn", "Safe temp cache cleaner",
            "Xóa tệp cache tạm khi khởi động mà tuyệt đối không chạm vào thư mục dự án nháp (Drafts).",
            "Cleans temporary caches safely without touching your saved video project drafts."),
    REFRESH_120HZ("cc_refresh_120hz", "cc_refresh_120hz", false, Section.STUDIO,
            "Timeline siêu mượt 90/120Hz", "High refresh rate timeline (90/120Hz)",
            "Yêu cầu tần số quét cao nhất giúp kéo thả timeline và xem trước video mượt mà.",
            "Requests the highest display refresh rate for buttery-smooth timeline scrubbing."),
    KEEP_AWAKE_EXPORT("cc_keep_awake_export", "cc_keep_awake_export", true, Section.STUDIO,
            "Giữ sáng màn hình khi xuất video", "Keep screen awake during export",
            "Ngăn màn hình tự tắt khi render 4K/60fps dài giúp quá trình xuất không bị gián đoạn.",
            "Prevents the screen from sleeping during long 4K/60fps renders so exports never stall."),
    OLED_STUDIO("cc_oled_studio", "cc_oled_studio", false, Section.STUDIO,
            "Phòng dựng đen thuần OLED (#000000)", "OLED pure black studio canvas",
            "Đặt nền và thanh hệ thống sang đen tuyệt đối #000000 giúp tiết kiệm pin khi dựng lâu.",
            "Applies a pure #000000 OLED canvas and system bars to reduce battery drain."),
    NIGHT_DIMMER("cc_night_dimmer", "cc_night_dimmer", false, Section.STUDIO,
            "Màng lọc ấm dịu mắt dựng đêm", "Night editor warm screen dimmer",
            "Phủ lớp lọc ánh sáng xanh dịu mắt có thể chỉnh cường độ khi dựng video ban đêm.",
            "Applies an adjustable warm night-editing filter overlay to reduce eye strain."),
    AUDIO_VOLUME_CEILING("cc_audio_volume_ceiling", "cc_audio_volume_ceiling", false, Section.STUDIO,
            "Trần âm lượng bảo vệ tai", "Audio preview volume ceiling",
            "Giới hạn mức âm lượng tối đa khi nghe thử hiệu ứng âm thanh trên timeline.",
            "Caps sudden timeline audio preview spikes to protect your hearing."),
    EXPORT_HAPTIC_ALERT("cc_export_haptic_alert", "cc_export_haptic_alert", false, Section.STUDIO,
            "Rung nhẹ báo hoàn tất phiên dựng", "Export session haptic alert",
            "Phản hồi rung nhẹ khi quay lại màn hình dự án sau phiên dựng dài.",
            "Provides subtle haptic feedback when returning from long render sessions."),
    SAFE_ZONE_OVERLAY("cc_safe_zone_overlay", "cc_safe_zone_overlay", false, Section.STUDIO,
            "Lưới căn khung an toàn 9:16 (Reels/TikTok)", "9:16 safe-zone framing grid overlay",
            "Hiển thị lưới 1/3 và vùng an toàn TikTok/Reels mờ nhẹ để căn chữ không bị che nút.",
            "Displays a subtle rule-of-thirds and TikTok/Reels safe-zone overlay inside the editor."),
    FOCUS_TIMER("cc_focus_timer", "cc_focus_timer", false, Section.STUDIO,
            "Nhắc nghỉ mắt phiên dựng dài", "Editing focus session timer",
            "Nhắc nghỉ ngơi nhẹ nhàng sau thời gian dựng video liên tục đặt trước.",
            "Displays a gentle break reminder during long editing marathons."),
    DOUBLE_BACK_EXIT("cc_double_back_exit", "cc_double_back_exit", false, Section.STUDIO,
            "Bấm Quay lại 2 lần để thoát", "Double-back exit protection",
            "Chống bấm nhầm nút Quay lại làm thoát đột ngột khi đang chỉnh sửa dự án.",
            "Requires pressing Back twice within 2 seconds to prevent accidental exits."),
    BIOMETRIC_VAULT_LOCK("cc_biometric_vault_lock", "cc_biometric_vault_lock", false, Section.PRIVACY,
            "Khóa sinh trắc học bảo vệ dự án", "Biometric project vault lock",
            "Khóa CapCut bằng vân tay, khuôn mặt hoặc mã PIN kèm màn chắn FLAG_SECURE tự khóa khi rời app.",
            "Protects confidential projects behind an API 29+ BiometricPrompt / PIN curtain."),
    RECENTS_CAPTURE_SHIELD("cc_recents_capture_shield", "cc_recents_capture_shield", false, Section.PRIVACY,
            "Che đa nhiệm & chống chụp lén dự án", "Recents & screen capture shield",
            "Gắn cờ FLAG_SECURE để ẩn bản xem trước dự án khách hàng trong màn hình đa nhiệm.",
            "Applies FLAG_SECURE to blank unreleased video edits in Android Recents."),
    FLIP_TO_HIDE_CURTAIN("cc_flip_to_hide_curtain", "cc_flip_to_hide_curtain", false, Section.PRIVACY,
            "Úp máy che nhanh bản nháp", "Flip-to-hide privacy curtain",
            "Úp điện thoại xuống bàn để bật ngay màn đen che dự án đang dựng.",
            "Placing your phone face-down immediately covers active edits with a black curtain."),
    CLONE_PACKAGE("cc_clone_package", "cc_clone_package", false, Section.SETUP,
            "Cài song song (Nhân bản gói)", "Side-by-side clone package",
            "Đổi gói cài đặt sang com.lemon.lvoverseas.x0r để dùng song song với CapCut gốc.",
            "Renames package to com.lemon.lvoverseas.x0r for side-by-side installation."),
    CUSTOM_APP_NAME("cc_custom_app_name", "cc_custom_app_name", false, Section.SETUP,
            "Đổi tên ứng dụng tùy chỉnh", "Custom launcher label",
            "Đổi tên hiển thị của CapCut ngoài màn hình chính.",
            "Changes CapCut's launcher display name."),
    PLAY_STORE_SHIELD("cc_play_store_shield", "cc_play_store_shield", false, Section.SETUP,
            "Chặn tự cập nhật từ CH Play", "Play Store update shield",
            "Đặt mã phiên bản tối đa để CH Play không tự ghi đè bản CapCut đã vá.",
            "Sets max versionCode so Google Play Store does not overwrite your patched CapCut."),
    WATERMARK_FILTER_SUPPRESSOR("cc_watermark_filter_suppressor", "cc_watermark_filter_suppressor_on", true, Section.DECLUTTER,
            "Chặn lớp lọc Watermark toàn màn hình", "CapCut Fullscreen Watermark Filter Suppressor",
            "Hook cấu trúc lớp PainterLayerImpl để chặn áp bộ lọc watermark khi chỉnh sửa.",
            "Structurally hooks PainterLayerImpl WaterMarkConfig application to suppress intrusive watermark filters."),
    ENDING_CLIP_AUTO_SKIP("cc_ending_clip_auto_skip", "cc_ending_clip_auto_skip_on", true, Section.STUDIO,
            "Bỏ qua đoạn Ending Clip mặc định", "CapCut Default Ending Clip Auto-Skip",
            "Tắt nhắc nhở chèn đoạn video kết thúc logo CapCut mặc định.",
            "Suppresses default outro ending clip reminders inside new project timelines."),
    TEMPLATE_PREVIEW_MUTE("cc_template_preview_mute", "cc_template_preview_mute_on", false, Section.STUDIO,
            "Tự tắt tiếng khi lướt kho Mẫu", "CapCut Template Preview Auto-Mute",
            "Giữ âm lượng êm ái khi lướt xem trước các mẫu Template.",
            "Keeps template browser previews quiet so loud music does not blast unexpectedly."),
    CLOUD_SYNC_NAG_SILENCER("cc_cloud_sync_nag_silencer", "cc_cloud_sync_nag_silencer_on", true, Section.DECLUTTER,
            "Tắt nhắc đồng bộ Cloud bộ nhớ", "CapCut Cloud Draft Upload Nag Silencer",
            "Ẩn thông báo đầy dung lượng Cloud và mời đồng bộ bản nháp.",
            "Hides repetitive cloud storage full and draft upload upsell banners."),
    RENDER_CACHE_PRUNER("cc_render_cache_pruner", "cc_render_cache_pruner_on", false, Section.STUDIO,
            "Tự dọn rác render sau xuất video", "CapCut Render Cache Auto-Pruner",
            "Dọn sạch bộ đệm render tạm sau khi xuất video mà vẫn giữ nguyên bản nháp.",
            "Prunes temporary render cache files on exit while keeping every project draft intact."),
    DRAFT_LOCAL_BACKUP("cc_draft_local_backup", "cc_draft_local_backup_on", true, Section.STUDIO,
            "Sao lưu bản nháp sang thư mục cục bộ", "CapCut Local Project Draft Backup Utility",
            "Hỗ trợ sao lưu nhanh thư mục dự án nháp sang Download/CapCutBackup.",
            "Provides safe local project draft backup & export helpers to Download/CapCutBackup."),
    TIMELINE_LANDSCAPE_PRECISION("cc_timeline_landscape_precision", "cc_timeline_landscape_precision_on", false, Section.STUDIO,
            "Khóa xoay ngang & zoom timeline siêu mượt", "CapCut Timeline Precision & Landscape Lock",
            "Tối ưu dựng timeline dài với khóa xoay ngang và độ mượt 120Hz.",
            "Enhances long timeline editing with high-refresh landscape stability."),
    CUSTOM_BRAND_LOGO_OVERLAY("cc_custom_brand_logo_overlay", "cc_custom_brand_logo_overlay_on", false, Section.STUDIO,
            "Khung căn lề chữ ký kênh cá nhân", "CapCut Custom Channel Watermark Guide",
            "Hiển thị khung căn góc nhất quán khi chèn logo/chữ ký kênh cá nhân.",
            "Displays an opt-in corner placement guide for consistent personal channel branding."),
    ASPECT_RATIO_MULTI_GUIDE("cc_aspect_ratio_multi_guide", "cc_aspect_ratio_multi_guide_on", false, Section.STUDIO,
            "Khung lưới tỷ lệ 16:9 / 9:16 / 4:5 / 1:1", "CapCut Multi-Aspect Ratio Framing Guide",
            "Hiển thị khung căn bố cục chuẩn cho YouTube, TikTok và Instagram.",
            "Adds a clean framing guide reference for YouTube, TikTok, and Instagram exports."),
    TUTORIAL_TOOLTIP_SILENCER("cc_tutorial_tooltip_silencer", "cc_tutorial_tooltip_silencer_on", true, Section.DECLUTTER,
            "Tắt bong bóng hướng dẫn lặp lại", "CapCut Keyframe & Onboarding Tooltip Silencer",
            "Tắt các bong bóng hướng dẫn người mới hiện đi hiện lại.",
            "Hides repetitive keyframe and beat-sync tutorial bubbles after updates."),
    AUDIO_PEAK_CLIPPING_GUARD("cc_audio_peak_clipping_guard", "cc_audio_peak_clipping_guard_on", false, Section.STUDIO,
            "Chống vỡ tiếng khi ghép nhiều track âm", "CapCut Audio Preview Peak & Clipping Guard",
            "Giữ âm lượng preview ổn định tránh vỡ tiếng khi ghép nhiều lớp âm.",
            "Maintains balanced timeline preview loudness when layering multiple audio tracks."),
    AI_CHIP_DECLUTTER("cc_ai_chip_declutter", "cc_ai_chip_declutter_on", true, Section.DECLUTTER,
            "Ẩn nút gợi ý AI nổi che timeline", "CapCut Floating AI Effect & Auto-Cut Chip Hider",
            "Ẩn các thẻ gợi ý hiệu ứng AI nổi gây che khuất vùng dựng.",
            "Clears floating Try AI Effect and Auto-Cut prompt chips from the editing workspace."),
    EXPORT_THERMAL_GUARD("cc_export_thermal_guard", "cc_export_thermal_guard_on", true, Section.STUDIO,
            "Cảnh báo quá nhiệt khi render 4K", "CapCut 4K Export Battery & Thermal Monitor",
            "Theo dõi nhiệt độ máy thụ động khi xuất video 4K dài.",
            "Passively monitors device temperature during long 4K renders to prevent thermal drops."),
    HIDE_COMMERCE_STORE_UPSELLS("cc_hide_commerce_upsells", "cc_hide_commerce_upsells_on", true, Section.DECLUTTER,
            "Ẩn quảng bá gói Doanh nghiệp & Stock", "CapCut Commerce & Stock Store Upsell Hider",
            "Xóa sạch mục quảng bá gói doanh nghiệp và kho tài nguyên trả phí.",
            "Removes CapCut Commerce, Business, and paid stock store banners from the workspace."),
    AUTODIM_PREVIEW_CONTROLS("cc_autodim_preview_controls", "cc_autodim_preview_controls_on", true, Section.STUDIO,
            "Tự ẩn nút điều khiển khi xem toàn màn", "CapCut Clean Fullscreen Preview Auto-Dim",
            "Giữ khung xem trước toàn màn hình sạch thoáng không bị nút che.",
            "Keeps fullscreen timeline playback unobstructed for distraction-free review."),
    EXPORT_BITRATE_REFERENCE("cc_export_bitrate_reference", "cc_export_bitrate_reference_on", true, Section.STUDIO,
            "Gợi ý thông số Bitrate/FPS chống bóp nét", "CapCut Platform Bitrate & FPS Reference Guard",
            "Giữ chuẩn thông số FPS/Bitrate tối ưu cho TikTok, Reels và Shorts.",
            "Preserves crisp high-framerate timeline playback and export readiness for social platforms."),
    DISABLE_SCRUB_HAPTIC_SPAM("cc_disable_scrub_haptic", "cc_disable_scrub_haptic_on", false, Section.STUDIO,
            "Tắt rung liên hồi khi kéo timeline", "CapCut Timeline Scrubbing Haptic Spam Guard",
            "Giảm rung liên tục gây mỏi tay và tốn pin khi kéo timeline dài.",
            "Prevents repetitive haptic ticks during long timeline scrubbing to save battery."),
    DISABLE_VIRAL_SOUND_SUGGEST("cc_disable_viral_sound_suggest", "cc_disable_viral_sound_suggest_on", true, Section.DECLUTTER,
            "Tắt gợi ý nhạc/hiệu ứng tự nhảy", "CapCut Auto Viral Sound Suggestion Hider",
            "Tắt khung gợi ý nhạc và hiệu ứng tự bật khi thêm clip mới.",
            "Stops viral sound and effect recommendation popups when importing new clips."),
    EXPORT_COMPLETE_SCREEN_SAVER("cc_export_complete_screen_saver", "cc_export_complete_screen_saver_on", false, Section.STUDIO,
            "Tắt giữ sáng sau khi xuất video xong", "CapCut Post-Export Screen-Off Battery Saver",
            "Tránh nóng máy và hao pin sau khi đã hoàn tất xuất video.",
            "Releases keep-awake comfort once you leave the export screen to save overnight battery."),
    COMPACT_PROJECT_LIST_VIEW("cc_compact_project_list", "cc_compact_project_list_on", false, Section.STUDIO,
            "Danh sách dự án gọn dễ tìm kiếm", "CapCut Clean Compact Project List Focus",
            "Giữ danh sách bản nháp gọn gàng dễ tìm khi có nhiều video.",
            "Keeps the local project list tidy when managing dozens of active edits."),
    HIDE_CAPTION_PAID_LABELS("cc_hide_caption_paid_labels", "cc_hide_caption_paid_labels_on", true, Section.DECLUTTER,
            "Ẩn nhãn mời mua phông chữ phụ đề", "CapCut Caption Style Upsell Label Hider",
            "Dọn gọn thanh chọn kiểu phụ đề khỏi các nhãn quảng bá trả phí.",
            "Declutters the caption styling bar by hiding paid template upsell badges."),
    CLEAN_AUDIO_EXPORT_HELPER("cc_clean_audio_export_helper", "cc_clean_audio_export_helper_on", false, Section.STUDIO,
            "Giữ ổn định khi tách âm thanh dài", "CapCut Long Audio Extraction Stability Guard",
            "Giữ màn hình ổn định khi tách âm thanh từ video thời lượng dài.",
            "Maintains steady screen-awake focus during long audio-only extractions."),
    LARGE_DRAFT_THUMBNAILS("cc_large_draft_thumbnails", "cc_large_draft_thumbnails_on", false, Section.STUDIO,
            "Hiển thị ảnh dự án rõ tránh bấm nhầm", "CapCut Clear Draft Thumbnail Focus",
            "Tăng độ rõ nét khu vực danh sách dự án tránh chọn nhầm bản nháp.",
            "Improves visual clarity across the draft gallery so similar edits stand out.");

    public enum Section {
        DECLUTTER("Chặn quảng cáo & Gọn sạch", "Ad-Free & Declutter"),
        STUDIO("Phòng dựng & Phần cứng", "Studio & Hardware"),
        PRIVACY("Bảo mật & Dự án kín", "Privacy & Vault"),
        SETUP("Cài đặt & Đóng gói", "Setup & Packaging");

        public final String vi;
        public final String en;

        Section(String vi, String en) {
            this.vi = vi;
            this.en = en;
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    CapCutPatchFeature(String id, String prefKey, boolean defaultEnabled, Section section,
                       String titleVi, String titleEn, String descVi, String descEn) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public String title(boolean vi) {
        return vi ? titleVi : titleEn;
    }

    public String description(boolean vi) {
        return vi ? descVi : descEn;
    }
}
