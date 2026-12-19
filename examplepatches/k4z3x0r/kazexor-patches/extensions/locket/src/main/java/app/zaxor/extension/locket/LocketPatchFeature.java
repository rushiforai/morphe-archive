/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java
// Java / Android API 26+ / 50 Independent Native 2.6.0 Locket feature descriptors & 55+ AuroraI18n localization

package app.zaxor.extension.locket;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraI18n;

public enum LocketPatchFeature {

    // 01 · Settings & Core Hub (5)
    AURORA_HUB(
            "lk_kx_hub",
            Section.CORE_HUB,
            "Aurora Control Hub",
            "Trung tâm điều khiển Aurora",
            "Firebase signature bridge, exclusive native Settings entry, dynamic shortcut, Safe Mode, and opt-in floating pill (default OFF).",
            "Cầu tương thích chữ ký Firebase, nút cài đặt riêng, phím tắt Launcher, Safe Mode và nút nổi X0R (mặc định TẮT).",
            true
    ),
    UPDATE_BYPASS(
            "lk_kx_update_bypass",
            Section.CORE_HUB,
            "Forced-Update Bypass",
            "Bỏ qua ép cập nhật",
            "Dismisses mandatory update walls on patched builds so Locket keeps launching smoothly.",
            "Bỏ qua màn hình bắt buộc cập nhật trên bản đã vá để Locket mở mượt mà.",
            true
    ),
    EMAIL_LOGIN(
            "lk_kx_email_login",
            Section.CORE_HUB,
            "Email Sign-In Unlocker",
            "Mở khóa đăng nhập Email",
            "Always exposes direct Email sign-in alongside phone authentication.",
            "Luôn hiển thị tùy chọn đăng nhập trực tiếp bằng Email song song với số điện thoại.",
            true
    ),
    FLAG_LAB(
            "lk_kx_flag_lab",
            Section.CORE_HUB,
            "Live Flag Lab",
            "Phòng thí nghiệm cờ cấu hình",
            "Inspects and overrides local Remote Config booleans and strings live without re-patching.",
            "Xem và ghi đè trực tiếp các cờ Remote Config cục bộ mà không cần vá lại APK.",
            false
    ),
    MULTI_WINDOW(
            "lk_kx_multi_window",
            Section.CORE_HUB,
            "Multi-Window & Foldable Mode",
            "Đa cửa sổ & màn hình gập",
            "Enables split-screen, freeform windows, and compact foldable layouts across Locket activities.",
            "Bật chia đôi màn hình, cửa sổ tự do và bố cục màn hình gập trên toàn bộ Locket.",
            true
    ),

    // 02 · Camera & Capture Studio (12)
    FAST_SHUTTER(
            "lk_kx_fast_shutter",
            Section.CAMERA_CAPTURE,
            "Instant Zero-Lag Shutter",
            "Màn trập tức thì không độ trễ",
            "Reduces shutter latency and prevents accidental double-captures during fast taps.",
            "Giảm độ trễ màn trập và chống chụp đúp khi bấm liên tiếp.",
            false
    ),
    SILENT_SHUTTER(
            "lk_kx_silent_shutter",
            Section.CAMERA_CAPTURE,
            "Silent Capture & Shutter Sounds",
            "Chụp im lặng & âm màn trập cơ",
            "Mutes camera capture sound or plays a subtle mechanical shutter click.",
            "Tắt tiếng chụp ảnh hoặc phát âm thanh màn trập cơ học nhẹ nhàng.",
            false
    ),
    REAR_UNMIRROR(
            "lk_kx_rear_unmirror",
            Section.CAMERA_CAPTURE,
            "Rear Lens Default & True Selfie",
            "Mặc định camera sau & bỏ lật selfie",
            "Opens on the rear lens by default and preserves true unmirrored orientation for selfies.",
            "Mở mặc định bằng camera sau và giữ đúng chiều thật không lật gương cho ảnh selfie.",
            false
    ),
    ZOOM_BAR(
            "lk_kx_zoom_bar",
            Section.CAMERA_CAPTURE,
            "CameraX Zoom Stops & Bar",
            "Thanh zoom nhanh CameraX",
            "Adds quick 0.5x–5x tap stops and smooth CameraX zoom transitions.",
            "Thêm các mốc phóng đại nhanh 0.5x–5x và chuyển zoom CameraX mượt mà.",
            false
    ),
    EXPOSURE_FOCUS(
            "lk_kx_exposure_focus",
            Section.CAMERA_CAPTURE,
            "Exposure EV & Focus Ring HUD",
            "Bù sáng EV & vòng lấy nét",
            "Displays live exposure compensation controls, focus reticle, and low-light boost.",
            "Hiển thị thanh bù sáng EV, vòng lấy nét trực tiếp và chế độ tăng sáng thiếu sáng.",
            false
    ),
    GRID_HORIZON(
            "lk_kx_grid_horizon",
            Section.CAMERA_CAPTURE,
            "Viewfinder Grid & Horizon Level",
            "Lưới bố cục & đường chân trời",
            "Overlays rule-of-thirds / golden-ratio guides and a real-time tilt horizon bar.",
            "Hiển thị lưới bố cục 3x3 / tỷ lệ vàng và thanh cân bằng đường chân trời theo thời gian thực.",
            false
    ),
    TORCH_MIC(
            "lk_kx_torch_mic",
            Section.CAMERA_CAPTURE,
            "Torch Hold & Viewfinder Mic Mute",
            "Giữ đèn pin & tắt mic khung ngắm",
            "Keeps rear LED torch active while composing and adds a quick mic mute toggle for video.",
            "Giữ sáng đèn LED khi căn khung và thêm nút tắt mic nhanh khi quay video.",
            false
    ),
    SELFIE_FLASH(
            "lk_kx_selfie_flash",
            Section.CAMERA_CAPTURE,
            "Selfie Screen Fill Light",
            "Đèn màn hình trợ sáng selfie",
            "Illuminates the front screen with warm fill tones and boosts viewfinder brightness outdoors.",
            "Chiếu sáng màn hình tông ấm cho camera trước và tăng độ sáng khung ngắm ngoài trời.",
            false
    ),
    VOLUME_TIMER(
            "lk_kx_volume_timer",
            Section.CAMERA_CAPTURE,
            "Volume Shutter & Self-Timer",
            "Chụp bằng phím âm lượng & hẹn giờ",
            "Maps hardware volume keys to shutter/zoom and adds 3s/5s/10s self-timer countdowns.",
            "Gán phím âm lượng để chụp hoặc zoom và thêm hẹn giờ đếm ngược 3s/5s/10s.",
            false
    ),
    LANDSCAPE_POCKET(
            "lk_kx_landscape_pocket",
            Section.CAMERA_CAPTURE,
            "Landscape Capture & Pocket Lock",
            "Chụp ngang & khóa chạm trong túi",
            "Allows landscape viewfinder rotation and guards against accidental pocket shutter presses.",
            "Hỗ trợ xoay ngang khung ngắm và chống chạm nhầm màn trập khi bỏ túi.",
            false
    ),
    HQ_MEDIA(
            "lk_kx_hq_media",
            Section.CAMERA_CAPTURE,
            "High-Clarity 92% JPEG Pipeline",
            "Ảnh chất lượng cao JPEG 92%",
            "Raises capture output resolution and preserves crisp 92% JPEG encoding on upload.",
            "Nâng độ phân giải ảnh đầu ra và giữ chất lượng nén JPEG 92% sắc nét khi tải lên.",
            true
    ),
    GALLERY_IMPORT(
            "lk_kx_gallery_import",
            Section.CAMERA_CAPTURE,
            "Gallery Photo & Video Importer",
            "Nhập ảnh/video & Motion Photo",
            "Imports photos, videos, and Motion Photo MP4 streams from gallery with no-crop fit.",
            "Nhập ảnh, video và tách clip từ Motion Photo trong thư viện không bị cắt khung.",
            false
    ),

    // 03 · Creative FX & Film Lab (7)
    FILM_FILTERS(
            "lk_kx_film_filters",
            Section.CREATIVE_LAB,
            "Analog Film Filters & Grain Lab",
            "Bộ lọc màu phim & hạt phim 35mm",
            "Applies curated film color curves (Classic, CineStill, Pastel, Noir) and subtle 35mm grain.",
            "Áp dụng các bộ lọc màu phim chọn lọc (Classic, CineStill, Pastel, Noir) và hạt phim 35mm.",
            false
    ),
    LUT_GRADING(
            "lk_kx_lut_grading",
            Section.CREATIVE_LAB,
            "Custom 3D LUT Color Grading",
            "Chỉnh màu 3D LUT & cân bằng trắng",
            "Loads local .cube 3D LUT profiles with manual Kelvin warmth, fade, and contrast tuning.",
            "Nhập hồ sơ màu .cube 3D LUT cục bộ kèm chỉnh nhiệt độ màu Kelvin, độ mờ và tương phản.",
            false
    ),
    DUAL_PHOTOBOOTH(
            "lk_kx_dual_photobooth",
            Section.CREATIVE_LAB,
            "Dual-Lens PiP & Photobooth Mode",
            "Chụp 2 camera PiP & Photobooth",
            "Combines front/rear PiP frames, 35mm half-frame diptychs, and 4-shot photobooth strips.",
            "Kết hợp khung ảnh 2 camera PiP, ghép đôi 35mm và dải ảnh 4 khung Photobooth.",
            false
    ),
    DATE_STAMP(
            "lk_kx_date_stamp",
            Section.CREATIVE_LAB,
            "Retro Date Stamp & EXIF Badge",
            "Dấu ngày phim cổ điển & chữ ký EXIF",
            "Burns classic 90s quartz date stamps and custom camera model badges onto moments.",
            "In dấu ngày kiểu máy phim thập niên 90 và chữ ký thông số máy ảnh lên khoảnh khắc.",
            false
    ),
    DOODLE_STICKER(
            "lk_kx_doodle_sticker",
            Section.CREATIVE_LAB,
            "Doodle Mosaic & Sticker Studio",
            "Vẽ tay, làm mờ & dán nhãn PNG",
            "Provides freehand drawing, privacy mosaic blur brushes, and PNG sticker overlays.",
            "Hỗ trợ vẽ tay, bút làm mờ vùng nhạy cảm và chèn nhãn dán PNG trước khi gửi.",
            false
    ),
    VIDEO_FX(
            "lk_kx_video_fx",
            Section.CREATIVE_LAB,
            "Video Passthrough & Audio FX",
            "Giữ nguyên video vuông & hiệu ứng tiếng",
            "Preserves square video streams without re-crop and adds slow-mo, 2x speed, and mute.",
            "Giữ nguyên luồng video vuông không cắt lại và thêm tua chậm, 2x và tắt tiếng.",
            false
    ),
    DRAFTS_VAULT(
            "lk_kx_drafts_vault",
            Section.CREATIVE_LAB,
            "Offline Camera Drafts Vault",
            "Kho bản nháp cục bộ & hẹn giờ gửi",
            "Saves unfinished moments offline and queues scheduled sends without losing edits.",
            "Lưu bản nháp khoảnh khắc ngoại tuyến và xếp hàng gửi hẹn giờ an toàn.",
            false
    ),

    // 04 · Feed, Captions & Gold Suite (9)
    GOLD_SUITE(
            "lk_kx_gold_suite",
            Section.FEED_GOLD,
            "Local Gold & Upsell Blocker",
            "Mở khóa Gold cục bộ & ẩn mời nâng cấp",
            "Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts.",
            "Bật tiện ích giao diện Gold cục bộ cùng huy hiệu sao và ẩn biểu ngữ mời mua gói.",
            true
    ),
    AD_SHIELD(
            "lk_kx_ad_shield",
            Section.FEED_GOLD,
            "Ad-Free History & Nimbus Shield",
            "Chặn quảng cáo Nimbus & lịch sử sạch",
            "Suppresses Nimbus ad SDK initialization and keeps history and friend feeds ad-free.",
            "Ngăn khởi tạo SDK quảng cáo Nimbus giúp lịch sử và bảng tin bạn bè hoàn toàn sạch.",
            true
    ),
    CAPTIONS_OVERLAYS(
            "lk_kx_captions_overlays",
            Section.FEED_GOLD,
            "Endless Captions & 24/7 Overlays",
            "Chú thích không giới hạn & overlay 24/7",
            "Lifts caption length caps and unlocks weather, location, music, and mood overlays anytime.",
            "Gỡ giới hạn ký tự chú thích và mở khóa overlay thời tiết, vị trí, nhạc mọi lúc.",
            false
    ),
    CAPTION_PACKS(
            "lk_kx_caption_packs",
            Section.FEED_GOLD,
            "Seasonal & Viral Caption Packs",
            "Kho chú thích lễ hội & tiếng Việt",
            "Adds quick-fill seasonal, holiday, and Vietnamese viral caption presets plus story cards.",
            "Bổ sung bộ mẫu chú thích lễ hội, tiếng Việt bắt trend và thẻ trạng thái đẹp mắt.",
            false
    ),
    TIMESTAMPS_COPY(
            "lk_kx_timestamps_copy",
            Section.FEED_GOLD,
            "Exact Timestamps & Text Copy",
            "Giờ chụp chính xác & sao chép chữ",
            "Displays exact HH:mm:ss timestamps on moments and lets you copy any caption or bio.",
            "Hiển thị thời gian chụp chính xác đến giây và cho phép sao chép mọi chú thích.",
            false
    ),
    QUICK_REACTIONS(
            "lk_kx_quick_reactions",
            Section.FEED_GOLD,
            "Custom Quick Emoji Reactions",
            "Thanh biểu cảm nhanh tùy chỉnh",
            "Customizes your quick-reaction emoji bar and preserves animated reaction bursts.",
            "Tùy chỉnh danh sách biểu cảm thả nhanh và giữ nguyên hiệu ứng động.",
            false
    ),
    CLEAN_SAVE(
            "lk_kx_clean_save",
            Section.FEED_GOLD,
            "Watermark-Free Clean Downloader",
            "Tải ảnh/video sạch không logo",
            "Saves full-resolution moments, avatars, and VIP posts cleanly with zero watermarks.",
            "Tải ảnh, video, ảnh đại diện gốc và tự lưu bài VIP hoàn toàn không dính logo.",
            true
    ),
    RECALL_VAULT(
            "lk_kx_recall_vault",
            Section.FEED_GOLD,
            "Moment Recall & Deleted Vault",
            "Kho chống thu hồi khoảnh khắc",
            "Archives deleted lockets and unsent chat messages locally so nothing vanishes unexpectedly.",
            "Lưu trữ cục bộ các khoảnh khắc đã xóa và tin nhắn bị thu hồi.",
            false
    ),
    CATCHUP_REWIND(
            "lk_kx_catchup_rewind",
            Section.FEED_GOLD,
            "Catch-Up Deck & Annual Rewind",
            "Tổng kết Catch-Up & nhìn lại năm",
            "Unlocks Catch-Up recap decks, On This Day memory cards, and monthly/annual rewind stats.",
            "Mở khóa thẻ tổng kết Catch-Up, kỷ niệm ngày này năm xưa và thống kê hàng tháng.",
            false
    ),

    // 05 · Privacy & Security Shields (8)
    TELEMETRY_SHIELD(
            "lk_kx_telemetry_shield",
            Section.PRIVACY_SECURITY,
            "Zero-Telemetry & Sentry Blocker",
            "Chặn AppsFlyer, Sentry & Telemetry",
            "Blocks AppsFlyer attribution, Sentry crash uploads, and background analytics beacons.",
            "Chặn theo dõi AppsFlyer, gửi báo cáo Sentry và các tín hiệu phân tích chạy ngầm.",
            true
    ),
    TLS_INTEGRITY(
            "lk_kx_tls_integrity",
            Section.PRIVACY_SECURITY,
            "TLS Pinning & Integrity Guard",
            "Bỏ qua TLS Pinning & Play Integrity",
            "Optionally bypasses OkHttp CertificatePinner and Play Integrity checks for local diagnostics.",
            "Tùy chọn bỏ qua CertificatePinner của OkHttp và kiểm tra Play Integrity khi phân tích.",
            false
    ),
    GHOST_MODE(
            "lk_kx_ghost_mode",
            Section.PRIVACY_SECURITY,
            "Stealth Moment & Chat Ghost",
            "Chế độ ẩn thân & đăng chỉ mình tôi",
            "Suppresses view/typing telemetry in moments and chats and adds private Only-Me journal posting.",
            "Ẩn trạng thái đã xem/đang nhập và hỗ trợ đăng nhật ký chế độ chỉ mình tôi.",
            false
    ),
    APP_LOCK(
            "lk_kx_app_lock",
            Section.PRIVACY_SECURITY,
            "Biometric & PIN Vault Lock",
            "Khóa ứng dụng PIN & màn che khẩn cấp",
            "Protects Locket with a local PIN/biometric gate and shake-to-blur panic privacy curtain.",
            "Bảo vệ Locket bằng mã PIN cục bộ và màn che làm mờ khẩn cấp khi lắc máy.",
            false
    ),
    RECENTS_PUSH(
            "lk_kx_recents_push",
            Section.PRIVACY_SECURITY,
            "Recents Veil & Push Privacy",
            "Ẩn Đa nhiệm & che thông báo khóa",
            "Sets FLAG_SECURE in Recent Apps and masks sender text on lockscreen push notifications.",
            "Gắn FLAG_SECURE ẩn xem trước trong Đa nhiệm và che nội dung thông báo ngoài màn hình khóa.",
            false
    ),
    EXIF_SCRUBBER(
            "lk_kx_exif_scrubber",
            Section.PRIVACY_SECURITY,
            "EXIF & GPS Metadata Scrubber",
            "Xóa tọa độ GPS & EXIF ảnh",
            "Strips GPS coordinates, device serial hints, and camera metadata before photo upload.",
            "Xóa sạch tọa độ GPS và thông tin thiết bị khỏi tệp ảnh trước khi tải lên.",
            true
    ),
    SCREENSHOT_PII(
            "lk_kx_screenshot_pii",
            Section.PRIVACY_SECURITY,
            "Screenshot Unblock & PII Masker",
            "Gỡ chặn chụp màn hình & che PII",
            "Allows screenshots cleanly and masks personal email/phone rows inside Settings.",
            "Cho phép chụp màn hình thoải mái và tự động che email/SĐT cá nhân trong Cài đặt.",
            false
    ),
    FRIEND_DND(
            "lk_kx_friend_dnd",
            Section.PRIVACY_SECURITY,
            "Friend Mute, Lookup & Quiet DND",
            "Tắt tiếng bạn bè, tra cứu & DND đêm",
            "Silences per-friend streak nudges, adds quiet-hours DND scheduling, and improves @handle lookup.",
            "Tắt nhắc nhở từng bạn bè, đặt lịch im lặng ban đêm và hỗ trợ tra cứu @username nhanh.",
            false
    ),

    // 06 · Appearance & Performance (5)
    AMOLED_THEME(
            "lk_kx_amoled_theme",
            Section.APPEARANCE_PERF,
            "AMOLED & Glass Backdrop Studio",
            "Nền đen AMOLED & bảng màu nhấn",
            "Applies true OLED black surfaces, frosted glass sheets, and custom gold/accent palettes.",
            "Áp dụng nền đen thuần AMOLED, hiệu ứng kính mờ và bảng màu nhấn tùy biến.",
            false
    ),
    CUSTOM_FONT(
            "lk_kx_custom_font",
            Section.APPEARANCE_PERF,
            "Global Custom Font Studio",
            "Font chữ tùy chỉnh .ttf/.otf",
            "Imports local .ttf/.otf typefaces and applies adjustable font scaling across Locket.",
            "Nhập tệp font .ttf/.otf cục bộ và tùy chỉnh tỷ lệ chữ đồng bộ toàn ứng dụng.",
            false
    ),
    REFRESH_AWAKE(
            "lk_kx_refresh_awake",
            Section.APPEARANCE_PERF,
            "120Hz Refresh & Awake Engine",
            "Khóa 120Hz, giữ sáng & tắt rung",
            "Locks preferred high display refresh rate, keeps screen awake on camera, and mutes haptics.",
            "Khóa tần số quét màn hình cao 120Hz, giữ sáng màn hình và tùy chọn tắt rung phản hồi.",
            false
    ),
    AUTOPLAY_STORAGE(
            "lk_kx_autoplay_storage",
            Section.APPEARANCE_PERF,
            "Wi-Fi Autoplay & Storage Guard",
            "Chỉ tải HD trên Wi-Fi & dọn cache",
            "Defers heavy HD uploads/autoplay to Wi-Fi and trims Coil 3 disk cache automatically.",
            "Chỉ tự phát video/tải HD trên Wi-Fi và tự động dọn bộ nhớ đệm Coil 3.",
            false
    ),
    CUSTOM_LABEL(
            "lk_kx_custom_label",
            Section.APPEARANCE_PERF,
            "Custom Launcher Label",
            "Đổi tên hiển thị ứng dụng",
            "Replaces Locket's launcher label at patch time.",
            "Đổi tên hiển thị của Locket trên màn hình chính khi vá APK.",
            false
    ),

    // 07 · Home Widget & Packaging (4)
    WIDGET_BATTERY(
            "lk_kx_widget_battery",
            Section.WIDGET_PACKAGING,
            "Widget Refresh & Battery Guard",
            "Tiết kiệm pin & nhịp làm mới Widget",
            "Throttles background widget refresh cadence and pauses updates during night/low battery.",
            "Điều chỉnh nhịp cập nhật widget nền và tạm dừng làm mới khi pin yếu hoặc ban đêm.",
            false
    ),
    WIDGET_PRIVACY(
            "lk_kx_widget_privacy",
            Section.WIDGET_PACKAGING,
            "Minimal & Privacy Blur Widget",
            "Widget tối giản & làm mờ bảo mật",
            "Adds privacy blur, AMOLED night dimming, and clean caption-free home widgets.",
            "Bật làm mờ bảo mật, giảm sáng ban đêm AMOLED và giao diện widget tối giản.",
            false
    ),
    QUICK_TILE(
            "lk_kx_quick_tile",
            Section.WIDGET_PACKAGING,
            "Quick Tile & Shortcut Launcher",
            "Ô cài đặt nhanh & phím tắt chụp",
            "Registers Quick Settings tiles and dynamic launcher shortcuts for 1-tap camera or Hub access.",
            "Thêm ô cài đặt nhanh trên thanh trạng thái và phím tắt mở nhanh camera hoặc Hub.",
            true
    ),
    PLAY_SHIELD(
            "lk_kx_play_shield",
            Section.WIDGET_PACKAGING,
            "Play Store Update Shield",
            "Chống Play Store tự cập nhật",
            "Prevents Google Play from overwriting your patched Locket installation.",
            "Ngăn Google Play tự động cập nhật ghi đè bản Locket đã vá.",
            false
    );

    public enum Section {
        CORE_HUB("Core & Hub", "Lõi & Trung tâm"),
        CAMERA_CAPTURE("Camera & Capture", "Camera & Chụp ảnh"),
        CREATIVE_LAB("Creative & Film Lab", "Sáng tạo & Phim"),
        FEED_GOLD("Feed & Gold", "Bảng tin & Gold"),
        PRIVACY_SECURITY("Privacy & Security", "Riêng tư & Bảo mật"),
        APPEARANCE_PERF("Appearance & Speed", "Giao diện & Tốc độ"),
        WIDGET_PACKAGING("Widget & System", "Widget & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String getLocalizedTitle() {
            return AuroraI18n.localize("locket.section." + name(), titleEn, titleVi);
        }
    }

    public final String id;
    public final Section section;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final boolean defaultEnabled;

    private static final Map<String, LocketPatchFeature> BY_ID;

    static {
        Map<String, LocketPatchFeature> map = new HashMap<>();
        for (LocketPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    LocketPatchFeature(
            String id,
            Section section,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi,
            boolean defaultEnabled
    ) {
        this.id = id;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
    }

    public static LocketPatchFeature fromId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public String getTitle() {
        return AuroraI18n.localize("locket.feat." + id + ".title", titleEn, titleVi);
    }

    public String getDescription() {
        return AuroraI18n.localize("locket.feat." + id + ".desc", descEn, descVi);
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) return true;
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (id.toLowerCase(Locale.ROOT).contains(q)) return true;
        return AuroraI18n.matchesCrossLanguage(q, getTitle(), titleEn, titleVi, id)
                || AuroraI18n.matchesCrossLanguage(q, getDescription(), descEn, descVi, id)
                || AuroraI18n.matchesCrossLanguage(q, section.getLocalizedTitle(), section.titleEn, section.titleVi, section.name());
    }
}
