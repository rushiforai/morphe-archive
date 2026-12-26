/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Copyright (C) 2026 RyuuseiAkira
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * 2026-12-18 đến 2026-12-20: thay danh mục, nhóm tính năng và cách tra bản dịch.
 * SPDX-License-Identifier: GPL-3.0-only
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java
// Java / Android API 26+ / 56 Native 2.6.0 Locket feature descriptors & 55+ AuroraI18n localization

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
            "Exclusive native Settings entry, dynamic shortcut, Safe Mode, and opt-in floating pill (default OFF).",
            "Nút cài đặt riêng, phím tắt Launcher, Safe Mode và nút nổi X0R (mặc định TẮT).",
            true
    ),
    UPDATE_BYPASS(
            "lk_kx_update_bypass",
            Section.CORE_HUB,
            "Forced-Update Bypass",
            "Bỏ qua ép cập nhật",
            "Dismisses mandatory update walls on patched builds so Locket keeps launching smoothly.",
            "Bỏ qua màn hình bắt buộc cập nhật trên bản đã vá để Locket mở mượt mà.",
            false
    ),
    EMAIL_LOGIN(
            "lk_kx_email_login",
            Section.CORE_HUB,
            "Email Sign-In Unlocker",
            "Mở khóa đăng nhập Email",
            "Always exposes direct Email sign-in alongside phone authentication.",
            "Luôn hiển thị tùy chọn đăng nhập trực tiếp bằng Email song song với số điện thoại.",
            false
    ),
    FLAG_LAB(
            "lk_kx_flag_lab",
            Section.CORE_HUB,
            "Live Flag Lab",
            "Phòng thí nghiệm cờ cấu hình",
            "Choose app defaults or override nine display settings when Locket reloads them.",
            "Chọn mặc định hoặc điều chỉnh 9 tùy chọn giao diện khi Locket đọc lại cấu hình.",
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
            "Skip camera settling delay",
            "Bỏ thời gian chờ camera",
            "Skip the optional wait before capture. Focus can be less stable.",
            "Bỏ bước chờ trước khi chụp. Ảnh có thể kém nét.",
            false
    ),
    SILENT_SHUTTER(
            "lk_kx_silent_shutter",
            Section.CAMERA_CAPTURE,
            "Mute shutter sounds",
            "Tắt tiếng màn trập",
            "Mute camera sounds played through Android media sound controls.",
            "Tắt âm thanh máy ảnh phát qua bộ điều khiển âm thanh của Android.",
            false
    ),
    REAR_UNMIRROR(
            "lk_kx_rear_unmirror",
            Section.CAMERA_CAPTURE,
            "Flip a photo",
            "Lật ảnh",
            "Mirror the selected photo horizontally in the studio.",
            "Lật ngang ảnh đã chọn trong phòng ảnh.",
            false
    ),
    ZOOM_BAR(
            "lk_kx_zoom_bar",
            Section.CAMERA_CAPTURE,
            "Ultra-wide camera",
            "Camera góc siêu rộng",
            "Request the separate ultra-wide lens on supported devices.",
            "Hiện lựa chọn ống kính góc siêu rộng nếu máy hỗ trợ.",
            false
    ),
    ZOOM_TAP_STOPS(
            "lk_kx_zoom_tap_stops",
            Section.CAMERA_CAPTURE,
            "Camera zoom stops",
            "Các mức thu phóng camera",
            "Cycle through available zoom ratios when tapping the zoom button.",
            "Bấm nút thu phóng để chuyển qua các mức camera hỗ trợ.",
            false
    ),
    EXPOSURE_FOCUS(
            "lk_kx_exposure_focus",
            Section.CAMERA_CAPTURE,
            "Photo brightness",
            "Độ sáng ảnh",
            "Lighten or darken a copy of a photo in the studio.",
            "Tăng hoặc giảm độ sáng bản sao trong phòng ảnh.",
            false
    ),
    GRID_HORIZON(
            "lk_kx_grid_horizon",
            Section.CAMERA_CAPTURE,
            "Camera grid and level",
            "Lưới và thước cân bằng",
            "Show a rule-of-thirds grid and a tilt indicator.",
            "Hiện lưới một phần ba và thanh chỉ độ nghiêng.",
            false
    ),
    SELFIE_FLASH(
            "lk_kx_selfie_flash",
            Section.CAMERA_CAPTURE,
            "Screen fill light",
            "Ánh sáng viền màn hình",
            "Draw a warm light around the edges of the screen.",
            "Hiện viền sáng tông ấm quanh màn hình.",
            false
    ),
    VOLUME_TIMER(
            "lk_kx_volume_timer",
            Section.CAMERA_CAPTURE,
            "Volume Key Countdown",
            "Đếm ngược bằng phím âm lượng",
            "Uses either volume key in Locket to display a 3-second countdown without taking a photo.",
            "Nhấn phím âm lượng trong Locket để đếm ngược 3 giây. Ứng dụng không tự chụp ảnh.",
            false
    ),
    LANDSCAPE_POCKET(
            "lk_kx_landscape_pocket",
            Section.CAMERA_CAPTURE,
            "Camera rotation",
            "Xoay camera",
            "Allow the viewfinder to follow screen rotation.",
            "Cho phép khung ngắm xoay theo màn hình.",
            false
    ),
    HQ_MEDIA(
            "lk_kx_hq_media",
            Section.CAMERA_CAPTURE,
            "JPEG quality",
            "Chất lượng JPEG",
            "Use the JPEG compression quality selected in advanced settings.",
            "Dùng mức chất lượng nén JPEG đã chọn trong phần tinh chỉnh.",
            false
    ),
    PHOTO_UPLOAD_SIZE(
            "lk_kx_photo_upload_size",
            Section.CAMERA_CAPTURE,
            "Photo Upload Size",
            "Dung lượng ảnh tải lên",
            "Show the local photo size in bytes before a new upload.",
            "Hiển thị số byte của ảnh trên máy trước lượt tải lên mới.",
            false
    ),
    VIDEO_UPLOAD_SIZE(
            "lk_kx_video_upload_size",
            Section.CAMERA_CAPTURE,
            "Video Upload Size",
            "Dung lượng video tải lên",
            "Show the local video size in bytes before a new upload.",
            "Hiển thị số byte của video trên máy trước lượt tải lên mới.",
            false
    ),
    POCKET_SHUTTER(
            "lk_kx_pocket_shutter",
            Section.CAMERA_CAPTURE,
            "Pocket Shutter Protection",
            "Chống chạm nhầm nút chụp",
            "Block camera taps when the proximity sensor detects a cover.",
            "Chặn thao tác chạm nút chụp khi cảm biến tiệm cận phát hiện vật che.",
            false
    ),
    CAMERA_JPEG_LIMIT(
            "lk_kx_camera_jpeg_limit",
            Section.CAMERA_CAPTURE,
            "Camera JPEG Size Limit",
            "Giới hạn kích thước JPEG chụp",
            "Limit camera JPEGs to 1600 pixels on the longest side.",
            "Giới hạn cạnh dài nhất của ảnh JPEG chụp ở 1600 pixel.",
            false
    ),
    GALLERY_IMPORT(
            "lk_kx_gallery_import",
            Section.CAMERA_CAPTURE,
            "Gallery studio",
            "Phòng ảnh thư viện",
            "Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting.",
            "Xem ảnh thư viện và lưu bản sao JPEG tối đa 2048 px. Không tự đăng ảnh.",
            false
    ),

    // 03 · Creative FX & Film Lab (9)
    FILM_FILTERS(
            "lk_kx_film_filters",
            Section.CREATIVE_LAB,
            "Film tones",
            "Tông màu phim",
            "Apply warm film or monochrome tones to a photo copy.",
            "Áp tông phim ấm hoặc đen trắng lên bản sao ảnh.",
            false
    ),
    LUT_GRADING(
            "lk_kx_lut_grading",
            Section.CREATIVE_LAB,
            "Photo LUT",
            "Bảng màu ảnh",
            "Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis.",
            "Áp tệp .cube 3D cục bộ có dải đầu vào chuẩn và tối đa 33 điểm mỗi trục.",
            false
    ),
    DUAL_PHOTOBOOTH(
            "lk_kx_dual_photobooth",
            Section.CREATIVE_LAB,
            "Two-photo collage",
            "Ghép hai ảnh",
            "Place a second photo beside the first in the studio.",
            "Ghép ảnh thứ hai cạnh ảnh đầu trong phòng ảnh.",
            false
    ),
    FILM_STRIP(
            "lk_kx_film_strip",
            Section.CREATIVE_LAB,
            "Film Strip Poster",
            "Dải ảnh phim",
            "Arrange 2 to 4 selected photos in a vertical film strip.",
            "Xếp từ 2 đến 4 ảnh đã chọn thành dải phim dọc.",
            false
    ),
    LOCAL_JPEG_MODEL(
            "lk_kx_local_jpeg_model",
            Section.CAMERA_CAPTURE,
            "Camera Model for JPEG Copies",
            "Model máy ảnh cho bản sao JPEG",
            "Add a camera model label to a new JPEG copy from Studio.",
            "Thêm nhãn model máy ảnh vào bản sao JPEG mới từ Studio.",
            false
    ),
    STUDIO_SHARE(
            "lk_kx_studio_share",
            Section.CREATIVE_LAB,
            "Studio Share Sheet",
            "Bảng chia sẻ phòng ảnh",
            "Save a JPEG copy and open the Android share sheet.",
            "Lưu bản sao JPEG và mở bảng chia sẻ Android.",
            false
    ),
    DATE_STAMP(
            "lk_kx_date_stamp",
            Section.CREATIVE_LAB,
            "Today’s date stamp",
            "Đóng dấu ngày hôm nay",
            "Add the current local date to the photo copy.",
            "Thêm ngày hiện tại trên máy vào bản sao ảnh.",
            false
    ),
    DOODLE_STICKER(
            "lk_kx_doodle_sticker",
            Section.CREATIVE_LAB,
            "Draw on a photo",
            "Vẽ lên ảnh",
            "Draw with your finger on a photo copy in the studio.",
            "Dùng ngón tay vẽ lên bản sao trong phòng ảnh.",
            false
    ),
    HISTORY_SOUND(
            "lk_kx_history_sound",
            Section.APPEARANCE_PERF,
            "History video sound",
            "\u00C2m thanh video l\u1ECBch s\u1EED",
            "Play videos in history with sound instead of muted.",
            "Ph\u00E1t video trong l\u1ECBch s\u1EED c\u00F3 ti\u1EBFng thay v\u00EC t\u1EAFt ti\u1EBFng.",
            false
    ),
    VOLUME_ZOOM(
            "lk_kx_volume_zoom",
            Section.CAMERA_CAPTURE,
            "Volume key zoom",
            "Zoom b\u1EB1ng ph\u00EDm \u00E2m l\u01B0\u1EE3ng",
            "Use the volume keys to zoom while the camera is open.",
            "D\u00F9ng ph\u00EDm \u00E2m l\u01B0\u1EE3ng \u0111\u1EC3 zoom khi camera \u0111ang m\u1EDF.",
            false
    ),
    VIDEO_FX(
            "lk_kx_video_fx",
            Section.CREATIVE_LAB,
            "Silent video copy",
            "Bản sao video tắt tiếng",
            "Save an MP4 copy of a selected video without its audio track.",
            "Lưu bản sao MP4 của video đã chọn và bỏ phần âm thanh.",
            false
    ),
    DRAFTS_VAULT(
            "lk_kx_drafts_vault",
            Section.CREATIVE_LAB,
            "Private photo draft",
            "Ảnh nháp riêng",
            "Save one photo draft on this device. Saving again replaces it.",
            "Lưu một ảnh nháp trên thiết bị. Lần lưu tiếp theo sẽ thay bản nháp trước.",
            false
    ),

    // 04 · Feed, Captions & Gold Suite (10)
    GOLD_SUITE(
            "lk_kx_gold_suite",
            Section.FEED_GOLD,
            "Local Gold & Upsell Blocker",
            "Mở khóa Gold cục bộ & ẩn mời nâng cấp",
            "Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts.",
            "Bật tiện ích giao diện Gold cục bộ cùng huy hiệu sao và ẩn biểu ngữ mời mua gói.",
            false
    ),
    AD_SHIELD(
            "lk_kx_ad_shield",
            Section.FEED_GOLD,
            "Limit Nimbus ads",
            "Hạn chế quảng cáo Nimbus",
            "Prevent the Nimbus advertising service from starting.",
            "Ngăn dịch vụ quảng cáo Nimbus khởi động.",
            false
    ),
    CAPTIONS_OVERLAYS(
            "lk_kx_captions_overlays",
            Section.FEED_GOLD,
            "Music captions",
            "Chú thích nhạc",
            "Show the music option in the native caption editor.",
            "Hiện tùy chọn nhạc trong trình soạn chú thích của Locket.",
            false
    ),
    CAPTION_PACKS(
            "lk_kx_caption_packs",
            Section.FEED_GOLD,
            "Caption templates",
            "Mẫu chú thích",
            "Choose a preset caption to copy to the clipboard.",
            "Chọn một mẫu chú thích để sao chép vào bộ nhớ tạm.",
            false
    ),
    CAPTION_PHRASES(
            "lk_kx_caption_phrases",
            Section.FEED_GOLD,
            "Offline Caption Phrases",
            "Dịch cụm từ chú thích ngoại tuyến",
            "Translate common captions between English and Vietnamese.",
            "Dịch chú thích thông dụng giữa tiếng Anh và tiếng Việt.",
            false
    ),
    TIMESTAMPS_COPY(
            "lk_kx_timestamps_copy",
            Section.FEED_GOLD,
            "Copy the current time",
            "Sao chép giờ hiện tại",
            "Add the current time with seconds to the caption menu.",
            "Thêm giờ hiện tại kèm số giây vào trình đơn chú thích.",
            false
    ),
    QUICK_REACTIONS(
            "lk_kx_quick_reactions",
            Section.FEED_GOLD,
            "Quick reactions",
            "Biểu cảm nhanh",
            "Edit the default emoji list in the reaction menu. Reopen Locket to reload.",
            "Sửa danh sách emoji mặc định trong mục Biểu cảm. Mở lại Locket để tải lại.",
            false
    ),
    CLEAN_SAVE(
            "lk_kx_clean_save",
            Section.FEED_GOLD,
            "Request an account archive",
            "Yêu cầu bản lưu tài khoản",
            "Show the export option in Locket settings. Locket controls delivery and contents.",
            "Hiện mục yêu cầu xuất dữ liệu trong cài đặt Locket. Locket quyết định nội dung và thời điểm gửi.",
            false
    ),
    MONTHLY_ZIP(
            "lk_kx_monthly_zip",
            Section.FEED_GOLD,
            "Monthly Media ZIP",
            "ZIP ảnh và video theo tháng",
            "Archive local photos and videos by month.",
            "Lưu ảnh và video trên máy vào ZIP theo tháng.",
            false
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
            "Catch Up in history",
            "Xem nhanh lịch sử",
            "Use the native Catch Up viewer when available.",
            "Dùng chế độ xem nhanh của Locket khi có sẵn.",
            false
    ),

    // 05 · Privacy & Security Shields (8)
    TELEMETRY_SHIELD(
            "lk_kx_telemetry_shield",
            Section.PRIVACY_SECURITY,
            "Limit analytics",
            "Hạn chế phân tích dữ liệu",
            "Block selected analytics services at startup.",
            "Chặn một số dịch vụ phân tích khi khởi động.",
            false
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
            "Local PIN prompt",
            "Yêu cầu mã PIN cục bộ",
            "Ask for the configured PIN when returning to Locket.",
            "Hỏi mã PIN đã đặt khi quay lại Locket.",
            false
    ),
    RECENTS_PUSH(
            "lk_kx_recents_push",
            Section.PRIVACY_SECURITY,
            "Screen and notification privacy",
            "Riêng tư màn hình và thông báo",
            "Restrict screenshots and mark public notifications as private.",
            "Hạn chế chụp màn hình và chuyển thông báo công khai sang riêng tư.",
            false
    ),
    CONTACT_MASK(
            "lk_kx_contact_mask",
            Section.PRIVACY_SECURITY,
            "Profile Contact Mask",
            "Che liên hệ trên hồ sơ",
            "Hide phone and email on the profile screen.",
            "Che số điện thoại và email trên màn hình hồ sơ.",
            false
    ),
    EXIF_SCRUBBER(
            "lk_kx_exif_scrubber",
            Section.PRIVACY_SECURITY,
            "Remove JPEG metadata",
            "Xóa siêu dữ liệu JPEG",
            "Remove EXIF data and comments when encoding JPEG images.",
            "Xóa dữ liệu EXIF và chú thích khi mã hóa ảnh JPEG.",
            false
    ),
    FRIEND_DND(
            "lk_kx_friend_dnd",
            Section.PRIVACY_SECURITY,
            "Quiet hours",
            "Giờ yên lặng",
            "Suppress notifications during the hours set in advanced settings.",
            "Chặn thông báo trong khoảng giờ đã đặt ở phần tinh chỉnh.",
            false
    ),

    // 06 · Appearance & Performance (5)
    AMOLED_THEME(
            "lk_kx_amoled_theme",
            Section.APPEARANCE_PERF,
            "Black system bars",
            "Thanh hệ thống màu đen",
            "Request black status and navigation bars where Android allows it.",
            "Đặt thanh trạng thái và điều hướng thành màu đen nếu Android hỗ trợ.",
            false
    ),
    CUSTOM_FONT(
            "lk_kx_custom_font",
            Section.APPEARANCE_PERF,
            "Text size",
            "Cỡ chữ",
            "Apply the text scale selected in advanced settings.",
            "Áp dụng tỷ lệ cỡ chữ đã chọn trong phần tinh chỉnh.",
            false
    ),
    REFRESH_AWAKE(
            "lk_kx_refresh_awake",
            Section.APPEARANCE_PERF,
            "Refresh rate and screen awake",
            "Tần số quét và giữ sáng",
            "Request the selected refresh rate, keep the screen on and mute touch feedback.",
            "Yêu cầu tần số quét đã chọn, giữ sáng màn hình và tắt rung phản hồi.",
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
            "Giãn cập nhật tiện ích",
            "Limit repeated widget updates in battery saver mode.",
            "Giãn cách cập nhật từng tiện ích khi máy bật tiết kiệm pin.",
            false
    ),
    WIDGET_IMAGE_STYLE(
            "lk_kx_widget_image_style",
            Section.WIDGET_PACKAGING,
            "Widget Image Styling",
            "Kiểu ảnh tiện ích",
            "Round the widget photo corners and reduce brightness at night on the next update.",
            "Bo góc và giảm sáng ảnh tiện ích vào ban đêm ở lần cập nhật tiếp theo.",
            false
    ),
    WIDGET_PRIVACY(
            "lk_kx_widget_privacy",
            Section.WIDGET_PACKAGING,
            "Hide widget photos",
            "Ẩn ảnh trên tiện ích",
            "Hide photos and captions on the next widget update.",
            "Từ lần cập nhật tiếp theo, tiện ích chỉ hiện chữ Locket. Tắt rồi làm mới để xem lại ảnh.",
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
            return AuroraI18n.localize(titleEn, titleVi);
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
        return AuroraI18n.localize(titleEn, titleVi);
    }

    public String getDescription() {
        return AuroraI18n.localize(descEn, descVi);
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
