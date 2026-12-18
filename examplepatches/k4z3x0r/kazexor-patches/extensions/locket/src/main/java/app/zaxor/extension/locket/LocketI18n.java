/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketI18n.java
// Java / Android API 26+ / Bilingual Vietnamese & English localization engine for Zaxor Locket UI

package app.zaxor.extension.locket;

import java.util.Locale;

import app.zaxor.aurora.AuroraI18n;

/**
 * Provides seamless trilingual Vietnamese, Turkish, and English UI strings across all Zaxor Locket
 * dialogs, feature toggles, option pickers, and toasts (GitHub Issue #14).
 *
 * <p>Defaults to {@link Language#AUTO}, which automatically renders Vietnamese on {@code vi} devices,
 * Turkish on {@code tr} devices, and English otherwise, while letting users switch live from settings.
 */
@SuppressWarnings("unused")
public final class LocketI18n {

    public enum Language {
        AUTO("auto"),
        VI("vi"),
        TR("tr"),
        EN("en");

        public final String id;

        Language(String id) {
            this.id = id;
        }

        public static Language fromId(String id) {
            if (id == null) {
                return AUTO;
            }
            String norm = id.trim().toLowerCase(Locale.ROOT);
            for (Language l : values()) {
                if (l.id.equals(norm)) {
                    return l;
                }
            }
            return AUTO;
        }

        /**
         * Maps any global Aurora BCP-47 language mode (222+ languages or {@code auto}) to Locket's
         * app-specific language bucket without leaking Vietnamese when an explicit foreign language
         * such as {@code ja}, {@code ko}, {@code ar}, or {@code fr} is chosen.
         */
        public static Language fromGlobalMode(String mode) {
            if (mode == null) {
                return AUTO;
            }
            String norm = AuroraI18n.normalizeMode(mode);
            if (AuroraI18n.LANG_AUTO.equals(norm)) {
                return AUTO;
            }
            if (AuroraI18n.isVietnamese(norm)) {
                return VI;
            }
            if (AuroraI18n.isTurkish(norm)) {
                return TR;
            }
            return EN;
        }

        public String chipLabel() {
            switch (this) {
                case VI:
                    return "Tiếng Việt";
                case TR:
                    return "Türkçe";
                case EN:
                    return "English";
                case AUTO:
                default:
                    if (isVietnamese()) return "Tự động (VI)";
                    if (isTurkish()) return "Otomatik (TR)";
                    return "Auto (EN)";
            }
        }

        public String pickerLabel() {
            switch (this) {
                case VI:
                    return "Tiếng Việt";
                case TR:
                    return "Türkçe";
                case EN:
                    return "English";
                case AUTO:
                default:
                    return tr("Tự động (theo hệ thống)", "Auto (System default)");
            }
        }

        public String pickerDescription() {
            switch (this) {
                case VI:
                    return tr(
                            "Luôn hiển thị toàn bộ cài đặt bằng tiếng Việt",
                            "Always display all patch settings in Vietnamese"
                    );
                case TR:
                    return tr(
                            "Luôn hiển thị toàn bộ cài đặt bằng tiếng Thổ Nhĩ Kỳ (Türkçe)",
                            "Always display all patch settings in Turkish (Türkçe)"
                    );
                case EN:
                    return tr(
                            "Luôn hiển thị toàn bộ cài đặt bằng tiếng Anh",
                            "Always display all patch settings in English"
                    );
                case AUTO:
                default:
                    return tr(
                            "Tự động chọn Tiếng Việt / Türkçe / English theo ngôn ngữ máy",
                            "Automatically selects Vietnamese, Turkish, or English based on device language"
                    );
            }
        }
    }

    private LocketI18n() {
    }

    private static String resolvedModeForLocket() {
        Language lang = LocketPatchesSettings.getLanguage();
        String activeGlobal = AuroraI18n.getActiveLanguageMode();
        if (lang == Language.EN
                && activeGlobal != null
                && !AuroraI18n.LANG_AUTO.equals(activeGlobal)
                && !AuroraI18n.LANG_VI.equals(activeGlobal)
                && !AuroraI18n.LANG_TR.equals(activeGlobal)) {
            return activeGlobal;
        }
        AuroraI18n.syncActiveLanguageMode(lang.id);
        return lang.id;
    }

    /** Returns {@code true} when Vietnamese should be displayed for the active language setting. */
    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(resolvedModeForLocket());
    }

    /** Returns {@code true} when Turkish should be displayed for the active language setting. */
    public static boolean isTurkish() {
        return AuroraI18n.isTurkish(resolvedModeForLocket());
    }

    /** Selects Vietnamese, Turkish, or English text based on the active language setting. */
    public static String tr(String vi, String en) {
        return AuroraI18n.selectEnViOrTr(resolvedModeForLocket(), en, vi);
    }

    /** Normalizes text to lowercase ASCII without Vietnamese/Turkish diacritics for trilingual search. */
    public static String normalizeSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }

    public static String sectionHeader(LocketPatchFeature.Section section) {
        if (section == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(section.header);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), section.header, null);
        }
        switch (section) {
            case GOLD_APPEARANCE:
                return "LOCKET GOLD & GIAO DIỆN";
            case CAMERA_MEDIA:
                return "CAMERA & PHƯƠNG TIỆN";
            case FEED_PRIVACY:
                return "BẢNG TIN & RIÊNG TƯ";
            case SYSTEM_TOOLS:
                return "TIỆN ÍCH & CÔNG CỤ";
            default:
                return section.header;
        }
    }

    public static String toggleModeLabel(LocketPatchFeature.ToggleMode mode) {
        if (mode == null) {
            return "";
        }
        if (isTurkish()) {
            switch (mode) {
                case LIVE: return "CANLI";
                case RESTART: return "YENİDEN BAŞLAT";
                case PATCH_TIME: return "YAMA ANI";
                default: return mode.label;
            }
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), mode.label, null);
        }
        switch (mode) {
            case LIVE:
                return "TỨC THÌ";
            case RESTART:
                return "KHỞI ĐỘNG LẠI";
            case PATCH_TIME:
                return "KHI VÁ";
            default:
                return mode.label;
        }
    }

    public static String logModeLabel(LocketPatchesLogger.LogMode mode) {
        if (mode == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(mode.label);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), mode.label, null);
        }
        switch (mode) {
            case OFF:
                return "Tắt";
            case STANDARD:
                return "Tiêu chuẩn";
            case DETAILED:
                return "Chi tiết";
            default:
                return mode.label;
        }
    }

    public static String logModeDescription(LocketPatchesLogger.LogMode mode) {
        if (mode == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(mode.description);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), mode.description, null);
        }
        switch (mode) {
            case OFF:
                return "Tắt toàn bộ nhật ký lỗi, Logcat và ghi nhận sự cố";
            case STANDARD:
                return "Ghi lại lỗi, cảnh báo và sự kiện phiên chạy (Mặc định)";
            case DETAILED:
                return "Ghi chi tiết hook, cầu nối runtime, intent và dấu vết video";
            default:
                return mode.description;
        }
    }

    public static String featureTitle(LocketPatchFeature feature) {
        if (feature == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(feature.title);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), feature.title, null);
        }
        switch (feature) {
            case BACKGROUND_BLUR:
                return "Làm mờ nền kính mờ";
            case DISABLE_HAPTICS:
                return "Tắt phản hồi rung";
            case FAST_CAMERA:
                return "Chụp camera siêu nhanh";
            case REMOVE_WATERMARKS:
                return "Xóa logo watermark khi chia sẻ";
            case DEFAULT_BACK_CAMERA:
                return "Mặc định mở camera sau";
            case HIGH_QUALITY_MEDIA:
                return "Ảnh & video chất lượng cao";
            case UNLOCK_OVERLAYS:
                return "Mở khóa toàn bộ nhãn chú thích";
            case SAVE_MOMENTS:
                return "Lưu & chia sẻ mọi khoảnh khắc";
            case UNLIMITED_CAPTIONS:
                return "Chú thích không giới hạn";
            case UNMIRROR_SELFIE:
                return "Chống lật gương camera trước";
            case UNLOCK_QR_CODE:
                return "Mở khóa mã QR & máy quét QR";
            case VIDEO_PASSTHROUGH:
                return "Giữ nguyên chất lượng video vuông";
            case SMOOTH_CAMERA_RENDER:
                return "Làm mượt giao diện camera";
            case PREVENT_DOUBLE_SHUTTER:
                return "Chống chụp đúp hai lần";
            case CAMERA_GRID_OVERLAY:
                return "Lưới căn bố cục camera";
            case ZOOM_TAP_STOPS:
                return "Tùy chỉnh các mức zoom nhanh";
            case VOLUME_ZOOM_AND_TIMER:
                return "Zoom bằng phím âm lượng & hẹn giờ";
            case FORCE_SILENT_SHUTTER:
                return "Ép tắt tiếng chụp ảnh";
            case GHOST_MODE:
                return "Chế độ ẩn danh xem Locket";
            case CHAT_GHOST_MODE:
                return "Chế độ ẩn danh tin nhắn";
            case UNSEND_DELETE:
                return "Thu hồi & xóa mọi lúc";
            case COPY_TEXT:
                return "Nhấn giữ sao chép chú thích";
            case FULL_RES_AVATAR_SAVE:
                return "Xem & lưu ảnh đại diện full HD";
            case UNLOCK_CATCH_UP:
                return "Mở khóa thẻ Catch Up";
            case CUSTOM_QUICK_REACTIONS:
                return "Tùy chỉnh biểu cảm nhanh";
            case ACCOUNT_EXPORT_LINK:
                return "Xuất dữ liệu & sao chép link hồ sơ";
            case REMOVE_ADS:
                return "Chặn toàn bộ quảng cáo";
            case HIDE_UPSELLS:
                return "Ẩn lời mời nâng cấp & giới thiệu";
            case BYPASS_UPDATES:
                return "Bỏ qua ép cập nhật";
            case DISABLE_TRACKING:
                return "Tắt theo dõi & thống kê";
            case FIX_HISTORY_REACTIONS:
                return "Sửa lỗi thả cảm xúc trong Lịch sử";
            case EXACT_TIMESTAMPS:
                return "Hiển thị giờ chính xác";
            case REMOTE_CONFIG_EXPLORER:
                return "Ghi đè Firebase Remote Config";
            case WIDGET_CONTROL:
                return "Điều khiển làm mới Widget";
            case STREAK_NUDGE_SILENCER:
                return "Tắt thông báo nhắc chuỗi & Rollcall";
            case MICROPHONE_AUDIO:
                return "Quay video kèm âm thanh (Mic)";
            case EXTRA_CAPTION_PRESETS:
                return "Thêm 8 mẫu chú thích sẵn";
            case SHOW_USERNAMES:
                return "Hiện @username trong danh sách bạn bè";
            case UPLOAD_SIZE_DEBUG:
                return "Hiện dung lượng tệp khi tải lên";
            case CAMERA_ROLL_HOME_PREVIEW:
                return "Xem trước ảnh thư viện trên camera";
            case FLASHLIST_GALLERY:
                return "Tăng tốc cuộn Lịch sử (FlashList)";
            case HIDE_HISTORY_FRIEND_CARD:
                return "Ẩn thẻ gợi ý kết bạn & mẹo nổi";
            case HIDE_ROLLCALL_BANNERS:
                return "Ẩn banner quảng bá Rollcall";
            case CAMERA_ORIENTATION_ROTATION:
                return "Xoay camera theo hướng cầm máy";
            case KEEP_SCREEN_AWAKE:
                return "Giữ màn hình luôn sáng";
            case CAMERA_BRIGHTNESS_BOOST:
                return "Tăng sáng màn hình tối đa (Đèn Selfie)";
            case CUSTOM_APP_NAME:
                return "Đổi tên ứng dụng ngoài màn hình";
            case FIX_WEATHER_LOCATION_OVERLAYS:
                return "Sửa lỗi Thời tiết & Vị trí";
            case IOS_SMOOTH_HISTORY_BOOST:
                return "Tối ưu Lịch sử mượt & xem hết ảnh như iOS";
            case LIVE_CAMERA_FILTERS:
                return "Bộ lọc màu Camera trực tiếp (iOS & Phim)";
            case RETRO_DATE_STAMP:
                return "Đóng dấu ngày máy phim Retro";
            case NO_CROP_GALLERY_FIT:
                return "Chống cắt vuông ảnh thư viện (Nền mờ / Polaroid)";
            case MONTHLY_REWIND_247:
                return "Mở khóa Video Recap Tháng 24/7";
            case VIETNAMESE_CAPTION_PRESETS:
                return "Kho Caption Tiếng Việt Gen Z (Trend VN)";
            case DEFAULT_START_TAB:
                return "Tab mở mặc định khi vào ứng dụng";
            case SELFIE_SCREEN_FLASH:
                return "Tăng sáng đèn Flash màn hình Selfie";
            case ALWAYS_ON_TORCH:
                return "Đèn Flash chiếu sáng liên tục (Nhấn giữ)";
            case BULK_SAVE_MOMENTS:
                return "Tải hàng loạt khoảnh khắc";
            case VIDEO_PLAYBACK_CONTROL:
                return "Kiểm soát tự phát video & tiết kiệm 4G";
            case APP_CHAT_LOCK:
                return "Khóa ứng dụng & Chat bằng sinh trắc học";
            case LOCAL_FRIEND_MUTE:
                return "Ẩn bài bạn bè khỏi Lịch sử (cục bộ)";
            case FRIEND_NOTIF_MUTE:
                return "Tắt thông báo theo từng bạn bè";
            case CHAT_EXPORT:
                return "Xuất lịch sử cuộc trò chuyện";
            case CAP_CAMERA_PHOTO_RESOLUTION:
                return "Giới hạn độ phân giải camera (1440×1920)";
            case FASTER_PHOTO_FALLBACK:
                return "Chụp ảnh siêu tốc ZSL & chỉnh nén JPEG";
            case AUTO_SAVE_SENT_MOMENTS:
                return "Tự động lưu ảnh/video bạn vừa gửi";
            case FORCE_JPEG_UPLOADS:
                return "Ép tải ảnh chuẩn JPEG sắc nét (Tắt WebP)";
            case NOTIFICATION_PRIVACY_SHIELD:
                return "Khiên ẩn nội dung thông báo đẩy";
            case HIGH_REFRESH_RATE:
                return "Ép tần số quét cao (120Hz / Tối đa)";
            case RECENTS_PRIVACY_SHIELD:
                return "Ẩn màn hình Locket trong Đa nhiệm (Recents)";
            case CLEAN_MINIMAL_WIDGET:
                return "Widget màn hình chính tối giản (Clean Widget)";
            case VIDEO_FILTERS_AND_STAMP:
                return "Bộ lọc GPU, đóng dấu ngày & không cắt cho Video";
            case APP_ICON_STUDIO:
                return "Kho 35 biểu tượng ứng dụng (App Icon Studio)";
            case AMOLED_BACKDROP_THEME:
                return "Giao diện nền đen AMOLED & bảng màu tối";
            case WEATHER_LOCATION_SPOOFER:
                return "Giả lập nhãn Thời tiết & Vị trí trực tiếp";
            case CAMERA_EXPOSURE_FOCUS:
                return "Chỉnh sáng phần cứng (EV), vòng lấy nét & lọc 2 ống kính";
            case PRO_CAMERA_STUDIO:
                return "Hiệu ứng Pro-Mist, khung Leica 35mm & ghép ảnh Photobooth";
            case AUTO_SAVE_VIP_MOMENTS:
                return "Tự động lưu ảnh/video đến từ bạn bè VIP";
            case LOCKET_WRAPPED_STATS:
                return "Locket Wrapped & bảng thống kê tương tác";
            case CUSTOM_LUT_3D_STUDIO:
                return "Bộ lọc màu điện ảnh 3D LUT (.cube)";
            case EXIF_WATERMARK_SIGNATURE:
                return "Thông số EXIF thật & Chữ ký nhiếp ảnh";
            case LOCAL_DRAFTS_VAULT:
                return "Kho lưu nháp cục bộ (Không mất ảnh khi hủy)";
            case DOODLE_BLUR_EDITOR:
                return "Xưởng Vẽ tay, Làm mờ nhạy cảm & Đóng dấu";
            case MEMORIES_CALENDAR_FAVORITES:
                return "Lịch Ký Ức, Album Yêu Thích ★ & Nhắc Giữ Chuỗi";
            case VIP_WIDGET_STUDIO:
                return "Widget VIP độc quyền, Slideshow & Khung viền";
            case CAMERA_GESTURES_REMOTE:
                return "Chụp từ xa tai nghe Bluetooth & Lắc máy thông minh";
            case USERNAME_LOOKUP_BYPASS:
                return "Vượt lỗi Play Integrity khi tìm @username";
            case SHOW_EMAIL_LOGIN:
                return "Luôn hiện đăng nhập bằng Email";
            case CUSTOM_APP_FONT:
                return "Đổi phông chữ toàn ứng dụng & Nạp .TTF/.OTF";
            case CUSTOM_GOLD_COLOR:
                return "Tùy biến màu chủ đề Gold & Điểm nhấn";
            case PRIVACY_EXIF_SCRUBBER:
                return "Tự xóa GPS & dữ liệu EXIF nhạy cảm khi gửi ảnh";
            case ALWAYS_SHOW_ZOOM_BUTTON:
                return "Luôn hiện nút Zoom trên mọi thiết bị";
            case DISABLE_PLAY_STORE_UPDATES:
                return "Chặn Google Play tự cập nhật đè bản vá";
            case INTERACTIVE_ZOOM_PICKER:
                return "Thanh chọn nhanh mức Zoom trên camera";
            case NIGHT_BOOST_OPTICAL_PRO:
                return "Tăng sáng đêm (Low-Light) & Phần cứng Pro";
            case VIRTUAL_HORIZON_HUD:
                return "Thước cân bằng đường chân trời & Thông số ISO";
            case POLL_STREAK_ZODIAC_CAPTIONS:
                return "Mở khóa nhãn Bình chọn (Poll), Chuỗi & Cung Hoàng Đạo";
            case DUAL_CAMERA_PIP:
                return "Chế độ Camera kép Dual-Cam PiP (Kiểu BeReal)";
            case STORY_CARD_STUDIO:
                return "Studio xuất thẻ Story IG / TikTok 9:16";
            case QUICK_TILE_SHORTCUTS:
                return "Ô Cài đặt nhanh & Lối tắt ngoài màn hình chính";
            case CAPTION_TEMPLATES_STUDIO:
                return "Kho mẫu chú thích nhanh & Kaomoji";
            case UNLOCK_GROUPS_ROLLCALL:
                return "Mở khóa Nhóm chat, Tạo nhóm & Rollcall";
            case GRANULAR_CAPTION_FILTERS:
                return "Bộ lọc bật/tắt từng loại nhãn chú thích";
            case MUSIC_CAPTION_SPOOFER:
                return "Nhạc Đang Phát (YouTube Music / Live & Fake)";
            case ZODIAC_SEASON_SPOOFER:
                return "Fake 12 Cung Hoàng Đạo quanh năm";
            case CELEBRITY_STAR_BADGE:
                return "Huy hiệu Ngôi sao Người nổi tiếng (cá nhân)";
            case HISTORY_CACHE_AND_EVENTS:
                return "Mở rộng Cache Lịch sử, Sinh nhật & Giới hạn bạn";
            case LIVE_DYNAMIC_BADGES:
                return "Nhãn Động trên ảnh (% Pin, Đếm ngày yêu & Nhạc)";
            case HALF_FRAME_DIPTYCH:
                return "Chụp phim 35mm Half-Frame ghép đôi (2-in-1)";
            case CINEMA_FILM_FX:
                return "Hiệu ứng phim CineStill 800T, Light Leak & RGB";
            case MECHANICAL_SHUTTER_SOUND:
                return "Âm thanh màn trập máy phim cơ học";
            case GHOST_FRIENDS_RADAR:
                return "Radar soi bạn bè ngủ đông & Tần suất đăng";
            case PANIC_PRIVACY_SHIELD:
                return "Khiên Ẩn Nhanh & Lắc máy khóa ngụy trang";
            case VIDEO_SPEED_AND_MUTE:
                return "Tốc độ Video (Slow-Mo / 2×) & Tắt tiếng xuất";
            case BURST_PHOTOBOOTH_LIVE:
                return "Chụp liên tiếp 4 ảnh Photobooth trực tiếp";
            case NATIVE_UX_POLISH_PACK:
                return "Tinh chỉnh giao diện gốc & Tiện ích ẩn";
            case PRO_COLOR_TONE_STUDIO:
                return "Chỉnh màu Camera trực tiếp & Xem trước 3D LUT";
            case TEXT_STATUS_STUDIO:
                return "Studio Locket Chữ & Tâm Trạng (Không cần cam)";
            case OPTICAL_LENS_FX:
                return "Ống kính Fisheye 0.5×, Xóa phông & Cứu ngược sáng";
            case STICKER_OVERLAY_EDITOR:
                return "Chèn Sticker Phim/VN & Ảnh PNG xoay 2 ngón";
            case BOOMERANG_SLIDESHOW:
                return "Studio Boomerang & Ghép ảnh thành Video Reel";
            case VIDEO_BGM_VOICE_FX:
                return "Đổi giọng Video (Media3) & Ghép nhạc MP3/M4A";
            case SCHEDULED_LOCKET_QUEUE:
                return "Hẹn giờ đăng Locket & Nhắc gửi 1 chạm";
            case MOMENT_SEARCH_VAULT:
                return "Tìm kiếm lịch sử Locket & Két ảnh bí mật";
            case WIDGET_PRO_ENCRYPTED_BACKUP:
                return "Widget Lật ảnh / Làm mờ nhanh & Gói sao lưu .zaxor";
            case KEEP_REACTION_ANIMATIONS:
                return "Giữ hiệu ứng mưa emoji cảm xúc";
            case KEEP_HOLIDAY_CAPTIONS:
                return "Giữ bộ chú thích lễ hội quanh năm";
            case WIDGET_BATTERY_THROTTLE:
                return "Tự giảm tần suất làm mới Widget khi pin yếu";
            case OFFLINE_CAPTION_MUSIC_HISTORY:
                return "Lịch sử chú thích & bài hát ngoại tuyến";
            case HIGH_CONTRAST_CAMERA_HUD:
                return "HUD máy ảnh tương phản cao ngoài trời";
            case GALLERY_PHOTO_UPLOAD:
                return "Đăng ảnh từ thư viện & Đổi nút Flash";
            case UNLOCK_LOCKET_GOLD:
                return "Mở khóa quyền lợi Locket Gold";
            case KEEP_DELETED_LOCKETS:
                return "Giữ lại Locket đã xóa trong Lịch sử";
            case KEEP_UNSENT_MESSAGES:
                return "Giữ tin nhắn đã thu hồi";
            case UNSEND_ANY_MESSAGE:
                return "Thu hồi mọi tin nhắn (bỏ giới hạn 24h)";
            case SCREENSHOT_PRIVACY_UNBLOCK:
                return "Mở khóa chụp màn hình & quay màn hình";
            case BYPASS_PLAY_INTEGRITY:
                return "Vượt kiểm tra Play Integrity & App Check";
            case BYPASS_SSL_PINNING:
                return "Bỏ qua SSL Pinning (kiểm tra TLS)";
            case SYNCED_LYRICS_PHOTO_CARD:
                return "Thẻ Lời Bài Hát Đồng Bộ Trên Ảnh";
            case GALLERY_VIDEO_COMPRESSOR:
                return "Cắt & Nén Video Thư Viện Thông Minh (<6 MiB)";
            case AUTO_APPLY_APEX_FX:
                return "Tự Áp Bộ Màu & Khung Apex Ngay Khi Chụp";
            case LIVE_FOCUS_PEAKING:
                return "Lấy Nét Đỉnh — 4 Góc Viền Xanh Lá (Focus Peaking)";
            case CINEMA_ASPECT_MASKS:
                return "Khung Tỷ Lệ Điện Ảnh 2.39:1 & 16:9";
            case KELVIN_WHITE_BALANCE:
                return "Chỉnh Cân Bằng Trắng Kelvin (2500K–8500K)";
            case ORGANIC_FILM_GRAIN:
                return "Tạo Hạt Nhiễu Phim 35mm Tự Nhiên";
            case OPTICAL_VIGNETTE_GLOW:
                return "Hiệu Ứng Tối Góc Ống Kính & Tỏa Sáng Viền";
            case WARM_RING_LIGHT_FILL:
                return "Đèn Vòng Tông Ấm Chụp Selfie Ban Đêm";
            case ONE_HANDED_SHUTTER_SHIFT:
                return "Dịch Nút Chụp Một Tay Trái/Phải";
            case VIP_QUICK_REACT_MACROS:
                return "Combo Thả Cảm Xúc Nhanh Cho Bạn VIP";
            case CLOSE_FRIENDS_FEED_FILTER:
                return "Lọc Lịch Sử Riêng Nhóm Bạn Thân (VIP)";
            case BIRTHDAY_COUNTDOWN_RIBBON:
                return "Đếm Ngược Sinh Nhật Bạn Thân";
            case FRIEND_NICKNAME_ALIASES:
                return "Đặt Biệt Danh Riêng Cho Bạn Bè";
            case CAPTION_BILINGUAL_TRANSLATOR:
                return "Dịch Nhanh Chú Thích Song Ngữ";
            case MOOD_AURA_RING_OVERLAYS:
                return "Viền Hào Quang Tâm Trạng (Mood Aura)";
            case DAILY_PHOTO_PROMPT_SPARK:
                return "Gợi Ý Chủ Đề Chụp Ảnh Mỗi Ngày";
            case SOCIAL_STORY_CROSS_SHARE:
                return "Chia Sẻ Nhanh 1 Chạm Lên Story MXH";
            case WIDGET_CLOCK_WEATHER_HUD:
                return "Đồng Hồ & Thời Tiết Gọn Trên Widget";
            case WIDGET_CUSTOM_CORNER_RADIUS:
                return "Tùy Chỉnh Độ Bo Góc Widget (8dp–40dp)";
            case WIDGET_AMOLED_NIGHT_DIMMER:
                return "Tự Giảm Sáng Widget Ban Đêm (AMOLED)";
            case WIDGET_CUSTOM_FRAME_UPLOADER:
                return "Tải Ảnh Riêng Làm Khung Viền Widget";
            case WIDGET_NIGHT_BATTERY_GUARD:
                return "Tiết Kiệm Pin Widget Ban Đêm & Pin Yếu";
            case WIDGET_FRIEND_BORDER_PALETTE:
                return "Đổi Màu Viền Widget Theo Từng Người Gửi";
            case PRIVATE_ONLY_ME_POSTING:
                return "Chế Độ Đăng Riêng Tư (Chỉ Mình Tôi)";
            case QUIET_HOURS_DND_SCHEDULER:
                return "Lịch Không Làm Phiền Thông Báo Ban Đêm";
            case CUSTOM_EXIF_MODEL_SIGNATURE:
                return "Tùy Chỉnh Chữ Ký Máy Ảnh EXIF Khi Lưu";
            case WIFI_ONLY_HD_UPLOAD_GUARD:
                return "Bảo Vệ Data 4G/5G — Chỉ Tải Siêu Nét Qua Wi-Fi";
            case THERMAL_VIDEO_BITRATE_SHIELD:
                return "Ổn Định Bitrate Chống Nóng Máy Khi Quay 60s";
            case POCKET_SHUTTER_TOUCH_LOCK:
                return "Khóa Chống Chạm Nhầm Nút Chụp Trong Túi";
            case PIN_FAVORITE_MOMENTS_TOP:
                return "Ghim Khoảnh Khắc Yêu Thích Lên Đầu Lịch Sử";
            case HISTORY_INSTANT_DATE_JUMPER:
                return "Nhảy Nhanh Tới Ngày/Tháng Trong Lịch Sử";
            case PER_FRIEND_FOLDER_ORGANIZER:
                return "Tự Chia Thư Mục Ảnh Theo Tên Từng Bạn Bè";
            case MONTHLY_ARCHIVE_EXPORTER:
                return "Xuất Gói Lưu Trữ Ký Ức Trọn Tháng (Archive)";
            case SMART_STORAGE_AUTO_CLEANER:
                return "Tự Dọn Rác Cache Locket Thông Minh (Giữ Nick)";
            case MULTI_WINDOW_SUPPORT:
                return "Chia Đôi Màn Hình & Cửa Sổ Tự Do (Multi-Window)";
            case MOTION_PHOTO_VIDEO_EXTRACTOR:
                return "Tách & Đăng Ảnh Động (Motion Photo) Thành Video";
            case CAMERA_ROLL_VIDEO_UPLOAD:
                return "Đăng Video Từ Thư Viện Ảnh Lên Locket";
            case SETTINGS_PRIVACY_MASKER:
                return "Ẩn Che Email & SĐT Trong Cài Đặt (Chống Lộ PII)";
            case CAMERA_FILM_STYLES:
                return "Bộ Phong Cách Màu Phim Camera (6 Styles)";
            case STREAK_COUNTER_SPOOFER:
                return "Tùy Biến Số Đếm Chuỗi Lửa (Streak Spoofer)";
            case MOMENT_TIME_SPOOFER:
                return "Chỉnh Giờ Đóng Dấu Khoảnh Khắc (Time Spoofer)";
            case COVER_SCREEN_COMPACT_LAYOUT:
                return "Bố Cục Camera Gọn Cho Màn Phụ Máy Gập";
            case PORTRAIT_SKIN_GLOW:
                return "Làm Đẹp Da Tự Nhiên & Bù Sáng Chân Dung";
            case GRADIENT_CAPTION_STUDIO:
                return "Studio Khung Caption Gradient & Kính Mờ (Kiểu WebApp)";
            case SEND_CIRCLES_PRESETS:
                return "Nhóm Gửi Nhanh 1 Chạm (Close-Friend Circles)";
            case SMART_CAPTION_CHIPS:
                return "Chip Chèn Nhanh Caption (Nhạc / Giờ / Pin)";
            case ON_THIS_DAY_MEMORIES:
                return "Kỷ Niệm Ngày Này Tháng/Năm Trước (Offline)";
            default:
                return feature.title;
        }
    }

    public static String featureSubtitle(LocketPatchFeature feature) {
        if (feature == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(feature.subtitle);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), feature.subtitle, null);
        }
        switch (feature) {
            case BACKGROUND_BLUR:
                return "Bật hiệu ứng kính mờ trên thanh điều hướng, thanh trả lời và các bảng kéo";
            case DISABLE_HAPTICS:
                return "Tắt rung phản hồi khi bấm camera, chuyển tab và các nút giao diện";
            case FAST_CAMERA:
                return "Chụp nhanh khung xem trước trên Android 14+ (đổi HDR/thiếu sáng lấy tốc độ)";
            case REMOVE_WATERMARKS:
                return "Gỡ chữ & logo Locket khi chia sẻ ảnh — có tác dụng ngay lập tức";
            case DEFAULT_BACK_CAMERA:
                return "Mở sẵn camera sau mỗi khi vào ứng dụng thay vì camera selfie";
            case HIGH_QUALITY_MEDIA:
                return "Tải ảnh sắc nét (92%, 1440px+), quay video 1080p dài hơn và tải ảnh gốc trong Lịch sử";
            case UNLOCK_OVERLAYS:
                return "Mở khóa Nhạc, Thời tiết, Vị trí, Đánh giá, Chuỗi & mọi nhãn trang trí 24/7";
            case SAVE_MOMENTS:
                return "Mở khóa chia sẻ bài bị giới hạn, xuất thẳng video MP4 và xóa watermark Rewind";
            case UNLIMITED_CAPTIONS:
                return "Tăng giới hạn dòng/ký tự chú thích (12 dòng / 1.000 ký tự) & hiện đủ nội dung trong Lịch sử";
            case UNMIRROR_SELFIE:
                return "Lật ngang ảnh selfie camera trước để ảnh đăng lên giống đúng khung xem trước";
            case UNLOCK_QR_CODE:
                return "Bật thẻ hồ sơ QR 3D cảm biến nghiêng và máy quét mã QR kết bạn trong camera";
            case VIDEO_PASSTHROUGH:
                return "Bỏ qua nén lại bằng Media3 nếu video đã khớp khung vuông & giới hạn dung lượng";
            case SMOOTH_CAMERA_RENDER:
                return "Đưa cấu hình CameraConfig ra khỏi luồng JS đồng bộ giúp giao diện camera mượt hơn";
            case PREVENT_DOUBLE_SHUTTER:
                return "Chỉ chụp dự phòng ảnh đầy đủ khi khung xem trước thực sự chưa có ảnh";
            case CAMERA_GRID_OVERLAY:
                return "Vẽ lưới căn khung & nút bật nhanh trên màn hình chụp — không dính vào ảnh chụp";
            case ZOOM_TAP_STOPS:
                return "Tùy biến chu kỳ các mức zoom khi chạm nút zoom (vd: 0.5× · 1× · 2× · 3×)";
            case VOLUME_ZOOM_AND_TIMER:
                return "Dùng phím âm lượng để zoom (hoặc chụp/chỉnh loa) và thêm hẹn giờ đếm ngược 1–60 giây";
            case FORCE_SILENT_SHUTTER:
                return "Tắt hoàn toàn tiếng màn trập kể cả khi Remote Config bật hoặc máy vùng Nhật/Hàn";
            case GHOST_MODE:
                return "Không báo đã xem Locket của bạn bè và thêm nút con mắt để tự đánh dấu đã xem";
            case CHAT_GHOST_MODE:
                return "Ẩn trạng thái đã đọc trong chat 1-1 & nhóm (vẫn xóa chấm đỏ) và thêm nút tự đánh dấu";
            case UNSEND_DELETE:
                return "Mở thu hồi tin nhắn nhóm, gỡ giới hạn 24 giờ ở chat 1-1 và xóa mọi khoảnh khắc";
            case COPY_TEXT:
                return "Nhấn giữ chú thích bất kỳ để sao chép tức thì, hỗ trợ cả khoảnh khắc trong chat nhóm";
            case FULL_RES_AVATAR_SAVE:
                return "Nhấn giữ ảnh đại diện bất kỳ để phóng to độ phân giải gốc và lưu về máy";
            case UNLOCK_CATCH_UP:
                return "Bật chồng thẻ vuốt Catch Up cho bài chưa xem & mục xem trước trong Cài đặt";
            case CUSTOM_QUICK_REACTIONS:
                return "Thay thanh cảm xúc nhanh mặc định bằng bộ emoji tự chọn của riêng bạn";
            case ACCOUNT_EXPORT_LINK:
                return "Mở mục Xuất dữ liệu tài khoản trong Quyền riêng tư và nút sao chép nhanh link hồ sơ";
            case REMOVE_ADS:
                return "Tắt quảng cáo trong Lịch sử, chặn báo cáo quảng cáo và vô hiệu hóa SDK Nimbus";
            case HIDE_UPSELLS:
                return "Ẩn nút đăng ký Gold, hộp thoại mời nâng cấp và thông báo giới thiệu bạn bè";
            case BYPASS_UPDATES:
                return "Chặn cửa sổ ép cập nhật, luồng cập nhật Google Play và hộp thoại xin đánh giá";
            case DISABLE_TRACKING:
                return "Vô hiệu hóa AppsFlyer, Amplitude, Sentry và Firebase Analytics / Crashlytics / Sessions";
            case FIX_HISTORY_REACTIONS:
                return "Tự thêm cờ from_memory: true để thả cảm xúc trong Lịch sử ghi nhận chuẩn lên máy chủ";
            case EXACT_TIMESTAMPS:
                return "Hiển thị giờ và ngày chính xác thay cho dạng tương đối (2 giờ, 3 ngày) khắp ứng dụng";
            case REMOTE_CONFIG_EXPLORER:
                return "Áp dụng giá trị ghi đè Firebase Remote Config cục bộ (tức thì với Native, khởi động lại với JS)";
            case WIDGET_CONTROL:
                return "Tùy chỉnh chu kỳ cập nhật Widget ngoài màn hình chính hoặc mở ẩn thẳng vào camera";
            case STREAK_NUDGE_SILENCER:
                return "Mở bảng Cài đặt thông báo ẩn và tắt nhắc chuỗi hằng ngày cùng thông báo Rollcall";
            case MICROPHONE_AUDIO:
                return "Bật/tắt thu âm thanh khi quay video; đổi tức thì từ khay công cụ trên khung ngắm";
            case EXTRA_CAPTION_PRESETS:
                return "Thêm mục ✨ Ideas với 8 thẻ chú thích màu chuyển sắc (Fit check, Coffee run, Weekend...)";
            case SHOW_USERNAMES:
                return "Luôn hiển thị @username dưới tên người dùng trong tìm kiếm và gợi ý kết bạn";
            case UPLOAD_SIZE_DEBUG:
                return "Hiện thông báo Toast & log dung lượng tệp ảnh/video ngay trước khi tải lên máy chủ";
            case CAMERA_ROLL_HOME_PREVIEW:
                return "Hiển thị ảnh thu nhỏ mới nhất từ thư viện ngay trên màn hình chụp chính của Locket";
            case FLASHLIST_GALLERY:
                return "Bật bộ cuộn FlashList hiệu năng cao giúp lướt lưới Lịch sử 120Hz siêu mượt";
            case HIDE_HISTORY_FRIEND_CARD:
                return "Xóa thẻ gợi ý thêm bạn bị chèn trong Lịch sử và tự tắt các mẹo QR / tên người dùng";
            case HIDE_ROLLCALL_BANNERS:
                return "Ẩn các banner mời dùng Rollcall trên màn hình chính & hồ sơ nhưng vẫn xem được bài bạn bè";
            case CAMERA_ORIENTATION_ROTATION:
                return "Mở khóa xoay nút điều khiển & xoay hướng ảnh tự động khi cầm máy chụp ngang";
            case KEEP_SCREEN_AWAKE:
                return "Giữ màn hình không tắt hay giảm sáng khi đang mở Locket (tiện chụp hẹn giờ & đọc chat)";
            case CAMERA_BRIGHTNESS_BOOST:
                return "Đẩy độ sáng màn hình lên 100% làm đèn trợ sáng selfie đêm — có nút mặt trời trên camera";
            case CUSTOM_APP_NAME:
                return "Đổi tên hiển thị của Locket ngoài màn hình chính mà không đổi mã gói ứng dụng";
            case FIX_WEATHER_LOCATION_OVERLAYS:
                return "Khôi phục nhãn Thời tiết (MET Norway / wttr.in / Open-Meteo) & tìm Vị trí (OSM) bị chặn do App Check trên bản vá";
            case IOS_SMOOTH_HISTORY_BOOST:
                return "Mở bộ nhớ đệm 5.000 ảnh (90 ngày), tải trang nhanh gấp 3 lần, đồng bộ lô 100 bạn bè, bỏ giới hạn cuối cache, 24 luồng CDN (OkHttp), đệm Glide 768 MB & tắt App Check gây khựng";
            case LIVE_CAMERA_FILTERS:
                return "15 bộ lọc màu GPU trực tiếp trên khung ngắm & ảnh chụp (iOS Sống động, CPM35, D Classic, GRD R, Fuji, Kodak 90s, Noir...) — đổi ngay trong khay camera";
            case RETRO_DATE_STAMP:
                return "In dấu ngày giờ kiểu máy phim thập niên 90 phát sáng ('26 12 06) ở góc ảnh bạn chọn trên ảnh chụp & ảnh đăng lên";
            case NO_CROP_GALLERY_FIT:
                return "Giữ trọn ảnh dọc/ngang từ thư viện không bị cắt mất đầu/chân bằng nền mờ Gaussian hoặc khung Polaroid cổ điển";
            case MONTHLY_REWIND_247:
                return "Mở khóa tạo & xem video tổng kết Monthly Rewind bất kỳ ngày nào trong tháng thay vì chỉ cuối tháng";
            case VIETNAMESE_CAPTION_PRESETS:
                return "Thêm 12 thẻ chú thích tiếng Việt chuyển sắc siêu trend (🇻🇳 Trend VN: Slay, Cà phê chill, Leo rank...) & hỗ trợ mẫu tự nhập";
            case DEFAULT_START_TAB:
                return "Chọn tab mở sẵn khi mở Locket từ màn hình chính (Camera, Lịch sử hoặc Chat) mà không ảnh hưởng Widget/thông báo";
            case SELFIE_SCREEN_FLASH:
                return "Đẩy độ sáng màn hình lên 100% trước khi chụp đèn selfie và tùy chỉnh tông màu đèn (Trắng, Ấm, Hồng, Vàng)";
            case ALWAYS_ON_TORCH:
                return "Nhấn giữ biểu tượng đèn Flash để bật đèn pin LED chiếu sáng liên tục khi xem trước, chụp ảnh và quay video";
            case BULK_SAVE_MOMENTS:
                return "Tải hàng loạt toàn bộ ảnh & video đã tải trong Lịch sử về DCIM/Locket nguyên chất lượng, giữ nguyên ngày chụp & chống trùng";
            case VIDEO_PLAYBACK_CONTROL:
                return "Chỉnh chế độ tự phát video (Luôn phát, Chỉ Wi-Fi, Chạm mới phát), chặn tải trước trên 4G và mặc định tắt tiếng";
            case APP_CHAT_LOCK:
                return "Khóa Locket và/hoặc mục Chat bằng vân tay, khuôn mặt hoặc mã PIN kèm màn chắn che ảnh xem trước đa nhiệm";
            case LOCAL_FRIEND_MUTE:
                return "Ẩn khoảnh khắc của bạn bè đã chọn khỏi Lịch sử & Catch Up cục bộ mà không hủy kết bạn hay báo họ biết";
            case FRIEND_NOTIF_MUTE:
                return "Tắt thông báo đẩy (ảnh, nhóm, cảm xúc, Rollcall) từ bạn bè đã chọn tức thì, tùy chọn vẫn nhận tin nhắn 1-1";
            case CHAT_EXPORT:
                return "Xuất toàn bộ cuộc trò chuyện 1-1 (gộp cả tin nhắn thu hồi đã giữ) và Nhóm chat ra tệp .txt hoặc .json";
            case CAP_CAMERA_PHOTO_RESOLUTION:
                return "Hạ mức mặc định của VisionCamera từ 12MP UHD_4_3 xuống 1440×1920 FHD_4_3 giúp chụp nhanh gấp ~4 lần & nhẹ RAM";
            case FASTER_PHOTO_FALLBACK:
                return "Chuyển ống kính dự phòng sang ưu tiên tốc độ ZSL và cho phép chỉnh trực tiếp chất lượng JPEG camera (60–100%)";
            case AUTO_SAVE_SENT_MOMENTS:
                return "Tự động lưu một bản sạch sắc nét vào DCIM/Locket cho mỗi khoảnh khắc ảnh/video bạn bấm gửi (không lưu ảnh chụp hỏng)";
            case FORCE_JPEG_UPLOADS:
                return "Tắt ép nén WebP thumbnail của Android để tải ảnh chuẩn JPEG sắc nét đồng bộ chất lượng với Locket iOS";
            case NOTIFICATION_PRIVACY_SHIELD:
                return "Ẩn tên người gửi, nội dung tin nhắn và ảnh xem trước trên màn hình khóa hoặc mọi thông báo đẩy tức thì";
            case HIGH_REFRESH_RATE:
                return "Khóa cửa sổ Locket ở tần số quét màn hình tối đa (120Hz/90Hz/60Hz), chặn máy tự hạ xuống 60Hz khi lướt";
            case RECENTS_PRIVACY_SHIELD:
                return "Che trắng thẻ xem trước Locket trong trình chuyển đổi ứng dụng mà không cần bật khóa vân tay hay chặn chụp màn hình";
            case CLEAN_MINIMAL_WIDGET:
                return "Tùy chọn ẩn chữ chú thích, ảnh đại diện người gửi, số chưa đọc/chuỗi hoặc khung viền trên Widget màn hình chính tức thì";
            case VIDEO_FILTERS_AND_STAMP:
                return "Áp trực tiếp bộ lọc màu phim GPU, đóng dấu ngày Retro hoặc giữ nguyên khung hình không cắt cho video qua Media3";
            case APP_ICON_STUDIO:
                return "Đổi tức thì giữa toàn bộ 35 biểu tượng Gold, Pastel 3D, Neon, Waves, Hoa & Năm Ngọ tích hợp sẵn (tự chống reset)";
            case AMOLED_BACKDROP_THEME:
                return "Thay màu nền động ở Lịch sử thành đen tuyền AMOLED (#000000) hoặc 6 bảng màu tối sang trọng không cần khởi động lại";
            case WEATHER_LOCATION_SPOOFER:
                return "Tùy chỉnh nhiệt độ, biểu tượng thời tiết, ngày/đêm và tên thành phố bất kỳ cho nhãn Thời tiết & Vị trí của Locket";
            case CAMERA_EXPOSURE_FOCUS:
                return "Chỉnh bù sáng phần cứng EV (-2.0..+2.0), hiện vòng lấy nét vàng kiểu iOS khi chạm và đặt bộ lọc riêng cho camera trước";
            case PRO_CAMERA_STUDIO:
                return "Thêm quầng sáng mờ ảo Pro-Mist, khung Leica/cuộn phim 35mm Kodak và studio ghép ảnh Photobooth 2×2 / 4 ảnh tích hợp sẵn";
            case AUTO_SAVE_VIP_MOMENTS:
                return "Tự động tải ngầm toàn bộ ảnh & video mới từ các bạn bè được gắn sao VIP vào thư mục DCIM/Locket/VIP không trùng lặp";
            case LOCKET_WRAPPED_STATS:
                return "Bảng thống kê ngoại tuyến 100% (Top bạn thân, chuỗi ngày, khung giờ đỉnh) kèm nút xuất thẻ Wrapped 1080×1080 để đăng Locket";
            case CUSTOM_LUT_3D_STUDIO:
                return "4 bộ lọc 3D LUT điện ảnh tích hợp sẵn (Kodak 2383, Fuji Eterna, Tokyo Neon, Pastel) & hỗ trợ nhập file .cube ngoài của riêng bạn";
            case EXIF_WATERMARK_SIGNATURE:
                return "Tự động đọc tên máy, tiêu cự, khẩu độ & ISO thật in lên khung Leica/35mm, kèm chữ ký góc ảnh cá nhân né bo góc";
            case LOCAL_DRAFTS_VAULT:
                return "Tự lưu bản sao cục bộ mọi ảnh chụp/chỉnh màu vào kho riêng — bấm hủy (X) trên màn review vẫn còn nguyên ảnh trong Kho Nháp";
            case DOODLE_BLUR_EDITOR:
                return "Trình sửa ảnh cảm ứng tích hợp: bút vẽ 8 màu, cọ làm mờ Mosaic che mặt/biển số xe, đóng chữ nhãn & xuất thẳng DCIM/Locket";
            case MEMORIES_CALENDAR_FAVORITES:
                return "Xem lịch nhiệt ảnh từng ngày trong tháng, ghim Album Yêu Thích offline (chống mất khi bị xóa) & nhắc giữ chuỗi lửa hằng ngày";
            case VIP_WIDGET_STUDIO:
                return "Chỉ hiển thị ảnh từ bạn bè VIP / Yêu thích ngoài Widget màn hình chính, hỗ trợ xoay vòng Slideshow & 4 khung viền Gold/Neon/Polaroid";
            case CAMERA_GESTURES_REMOTE:
                return "Bấm nút tai nghe Bluetooth/gậy tự sướng để chụp từ xa không chạm máy và lắc nhẹ cổ tay để chụp, đổi filter hoặc bật đèn sáng";
            case USERNAME_LOOKUP_BYPASS:
                return "Khi bản vá không có App Check/Play Integrity, tự động tra cứu @username qua locket.cam & fetchUserV2 để tìm bạn bè không bị lỗi 401";
            case SHOW_EMAIL_LOGIN:
                return "Ghim cấu hình đăng nhập ưu tiên Email để Remote Config không thể ép màn hình chỉ còn đăng nhập SĐT";
            case CUSTOM_APP_FONT:
                return "Thay toàn bộ kiểu chữ React Native & Aurora bằng 6 phông dựng sẵn hoặc nạp file phông .ttf/.otf yêu thích của bạn";
            case CUSTOM_GOLD_COLOR:
                return "Đổi màu vàng Gold mặc định sang Hồng Neon, Cyber Cyan, Lavender, Chanh Neon... (áp tức thì cho VIP Glow & tùy chọn khi vá)";
            case PRIVACY_EXIF_SCRUBBER:
                return "Tự động xóa sạch tọa độ GPS nhà riêng, số serial & ghi chú ẩn trong ảnh JPEG trước khi tải lên máy chủ (giữ nguyên hướng ảnh)";
            case ALWAYS_SHOW_ZOOM_BUTTON:
                return "Mở khóa nút chuyển mức Zoom trên khung ngắm cho cả máy không có camera góc siêu rộng (minZoom == neutralZoom)";
            case DISABLE_PLAY_STORE_UPDATES:
                return "Đặt versionCode tối đa trong Manifest để Google Play không tự cập nhật đè bản vá, nhưng vẫn trả về versionCode gốc cho Locket";
            case INTERACTIVE_ZOOM_PICKER:
                return "Thanh chọn nhanh tiêu cự nổi (0.5× / 1× / 2× / 3× / 5×) chạm 1 phát nhảy zoom mượt mà qua VisionCamera 5";
            case NIGHT_BOOST_OPTICAL_PRO:
                return "Kích hoạt Night Low-Light Boost, lấy nét mượt Smooth AF, khử méo ống kính, chỉnh độ sáng đèn LED 10–100% & khóa AE/AF";
            case VIRTUAL_HORIZON_HUD:
                return "Thước cân bằng nghiêng kiểu iOS/Leica không cần quyền (tự khóa màu vàng khi phẳng), dải ISO/Shutter & tùy chọn Debug Overlay";
            case POLL_STREAK_ZODIAC_CAPTIONS:
                return "Mở khóa 3 nhãn gốc bị ẩn của Locket: Bình chọn 2 emoji (Poll), huy hiệu Chuỗi lửa trực tiếp & Cung Hoàng Đạo theo mùa";
            case DUAL_CAMERA_PIP:
                return "Chụp 2 bước ghép góc Selfie PiP như BeReal trực tiếp trên camera, kèm Studio ghép 2 ảnh thư viện 1080×1080";
            case STORY_CARD_STUDIO:
                return "Biến ảnh Locket thành thẻ Story dọc 9:16 (1080×1920) không watermark với 5 chủ đề Kính mờ, AMOLED, Polaroid, Leica, Neon";
            case QUICK_TILE_SHORTCUTS:
                return "Thêm ô 'Locket Snap' trên thanh Trạng thái (Quick Settings) và 4 lối tắt khi nhấn giữ icon (Camera, Lịch sử, Chat, Cài đặt)";
            case CAPTION_TEMPLATES_STUDIO:
                return "Kho 20+ mẫu chú thích Tiếng Việt/English, biểu tượng Kaomoji & lưu mẫu riêng của bạn để sao chép dán 1 chạm";
            case UNLOCK_GROUPS_ROLLCALL:
                return "Bật đầy đủ tính năng Nhóm chat & Tạo nhóm, nâng giới hạn thành viên nhóm, mở Rollcall cuối tuần & cài đặt Quyền riêng tư";
            case GRANULAR_CAPTION_FILTERS:
                return "Tự do ẩn/hiện riêng từng thẻ Nhạc (Now Playing), Thời tiết, Vị trí, Đánh giá, Đồng hồ & Thẻ lễ hội cho gọn bảng chọn";
            case MUSIC_CAPTION_SPOOFER:
                return "Tự động đọc bài hát đang phát từ YouTube Music, Spotify, SoundCloud, Zing MP3 (kèm ảnh bìa & 30s nghe thử) hoặc Fake bài tùy chọn — áp dụng ngay không cần khởi động lại";
            case ZODIAC_SEASON_SPOOFER:
                return "Đổi thẻ Cung Hoàng Đạo gốc của Locket sang bất kỳ cung nào trong 12 cung suốt cả năm thay vì bị khóa theo tháng hiện tại";
            case CELEBRITY_STAR_BADGE:
                return "Hiển thị huy hiệu ngôi sao xác minh Celebrity cạnh bài đăng của riêng bạn trong Lịch sử (hiệu ứng cục bộ, tùy chọn bật)";
            case HISTORY_CACHE_AND_EVENTS:
                return "Tăng độ sâu bộ nhớ đệm Lịch sử lên tới 60 tháng, mở cấu hình khung Sinh nhật & nâng giới hạn hiển thị bạn bè phía máy khách";
            case LIVE_DYNAMIC_BADGES:
                return "In trực tiếp các nhãn kính mờ (% Pin thực tế, Đếm ngày yêu D+ & Nhạc mini) lên ảnh chụp — máy bạn bè xem được 100%";
            case HALF_FRAME_DIPTYCH:
                return "Chụp 2 tấm ghép dọc kiểu máy phim Olympus Pen F 35mm (17A | 18A) có lỗ phim Kodak & Studio ghép 2 ảnh thư viện";
            case CINEMA_FILM_FX:
                return "Xử lý quang học phim nhựa: quầng sáng đỏ CineStill 800T Halation, vệt lọt sáng Light Leak cổ điển & tách sắc RGB Prism";
            case MECHANICAL_SHUTTER_SOUND:
                return "Tổng hợp trực tiếp âm thanh cò chụp máy phim 44.1 kHz (Leica M6, Nikon F3, Polaroid SX-70) — tự nhường nếu bật Tắt tiếng chụp";
            case GHOST_FRIENDS_RADAR:
                return "Quét offline 100% tìm bạn bè lâu chưa đăng bài (Ghost), Top bạn tích cực, hội Cú đêm 23h–5h & xuất thẻ PNG 1080×1080";
            case PANIC_PRIVACY_SHIELD:
                return "Lắc nhanh 2 nhịp khi đang mở Locket (0% tốn pin nền) để bật ngay màn che khóa đen hoặc Máy tính ngụy trang an toàn";
            case VIDEO_SPEED_AND_MUTE:
                return "Chỉnh tốc độ video khi quay/tải lên (0.5× quay chậm đến 2.0× tua nhanh) hoặc tách sạch tiếng micro qua Media3";
            case BURST_PHOTOBOOTH_LIVE:
                return "Bật chế độ chụp liên tiếp 2 hoặc 4 tấm ngay trên camera — tự ghép Photobooth 1440×1440 thẳng vào màn hình đăng";
            case NATIVE_UX_POLISH_PACK:
                return "Tắt khung chờ Catch Up mượt hơn, bật gợi ý @username thông minh, mở icon Năm Ngọ & ẩn bớt bong bóng nhắc mã QR";
            case PRO_COLOR_TONE_STUDIO:
                return "Chỉnh Nhiệt độ màu, Tương phản, Bão hòa & Matte Fade tức thì ngay trên khung ngắm Camera + xem trước 3D LUT mượt";
            case TEXT_STATUS_STUDIO:
                return "Tạo thẻ Locket chỉ có chữ 1080×1080 với 8 giao diện đẹp mắt và nạp thẳng lên màn hình chụp chỉ với 1 chạm";
            case OPTICAL_LENS_FX:
                return "Hiệu ứng ống kính mắt cá 0.5× Fisheye, Xóa phông chân dung Bokeh, Tilt-Shift, Máy phim 1 lần & Cứu ngược sáng HDR";
            case STICKER_OVERLAY_EDITOR:
                return "Thêm bộ 12 nhãn dán Phim/VN & nhập ảnh PNG trong suốt kéo-xoay-phóng 2 ngón trực tiếp trong Studio Vẽ & Làm mờ";
            case BOOMERANG_SLIDESHOW:
                return "Mã hóa H.264 phần cứng biến 2–5 ảnh thành Video Slideshow Ken Burns hoặc biến video ngắn thành Boomerang xuôi-ngược";
            case VIDEO_BGM_VOICE_FX:
                return "Đổi giọng Sóc chuột / Giọng trầm / Heli / Nightcore qua Media3 và ghép file nhạc nền MP3/M4A vào video xuất Movies/Locket";
            case SCHEDULED_LOCKET_QUEUE:
                return "Lên lịch ảnh & chú thích cho mốc 00:00, 23:00 hoặc lặp hằng ngày; bắn thông báo kèm ảnh thu nhỏ & mở nạp sẵn 1 chạm";
            case MOMENT_SEARCH_VAULT:
                return "Tìm kiếm ngoại tuyến theo chú thích, bạn bè, lọc Ảnh/Video kèm Két Ảnh Bí Mật ẩn khỏi Thư viện và khóa bằng vân tay";
            case WIDGET_PRO_ENCRYPTED_BACKUP:
                return "Chạm Widget lật kỷ niệm, ô Quick Settings làm mờ Widget tức thì & sao lưu gói mã hóa AES-256-GCM .zaxor (Cài đặt+LUT+Font)";
            case KEEP_REACTION_ANIMATIONS:
                return "Giữ nguyên hiệu ứng mưa emoji thả cảm xúc kể cả khi tắt hoạt ảnh hệ thống Android (Giảm chuyển động)";
            case KEEP_HOLIDAY_CAPTIONS:
                return "Giữ trọn bộ thẻ chú thích lễ hội quanh năm (Tết, Valentine, Trung Thu, Halloween, Giáng Sinh, Năm Mới) không cần offset cố định";
            case WIDGET_BATTERY_THROTTLE:
                return "Tự động giãn chu kỳ cập nhật Widget lên 60 phút khi bật Tiết kiệm pin hoặc pin <=15% mà không ghi đè cài đặt gốc";
            case OFFLINE_CAPTION_MUSIC_HISTORY:
                return "Lưu cục bộ lịch sử các chú thích và bài hát Now Playing gần đây để tái sử dụng nhanh ngay trên máy";
            case HIGH_CONTRAST_CAMERA_HUD:
                return "Tăng độ tương phản nền mờ WCAG AA cho nhãn zoom, hẹn giờ, đèn flash và đường chân trời khi chụp ngoài trời nắng";
            case GALLERY_PHOTO_UPLOAD:
                return "Chọn ảnh tĩnh từ thư viện máy để đăng thẳng lên Locket, hỗ trợ chuyển nút Flash thành nút chọn ảnh 1 chạm (nhấn giữ vẫn bật đèn pin LED)";
            case UNLOCK_LOCKET_GOLD:
                return "Đánh dấu tài khoản là gói Locket Gold cục bộ và ẩn các màn hình chặn trả phí Gold";
            case KEEP_DELETED_LOCKETS:
                return "Giữ nguyên các khoảnh khắc Locket đã lưu cục bộ trong Lịch sử ngay cả khi người gửi xóa";
            case KEEP_UNSENT_MESSAGES:
                return "Giữ lại nội dung tin nhắn trò chuyện đã lưu cục bộ sau khi người gửi thu hồi";
            case UNSEND_ANY_MESSAGE:
                return "Hiển thị nút Thu hồi cho tin nhắn của bạn ngay cả khi đã quá hạn 24 giờ của Locket";
            case SCREENSHOT_PRIVACY_UNBLOCK:
                return "Gỡ cờ FLAG_SECURE khi Locket đang mở để chụp ảnh và quay video màn hình bình thường";
            case BYPASS_PLAY_INTEGRITY:
                return "Cung cấp fallback App Check sạch và tra cứu bạn bè fetchUserV2 trên bản APK đã vá";
            case BYPASS_SSL_PINNING:
                return "Tắt kiểm tra OkHttp CertificatePinner để chứng chỉ kiểm tra TLS do người dùng cài đặt hoạt động bình thường";
            case SYNCED_LYRICS_PHOTO_CARD:
                return "Tự động in 2–3 câu lời bài hát đang phát từ Apple Music, Spotify hoặc YouTube Music lên góc ảnh Locket";
            case GALLERY_VIDEO_COMPRESSOR:
                return "Tự cắt tối đa 60 giây và nén H.264 gọn dưới 5.2 MiB để đăng video thư viện không bao giờ dính lỗi quá dung lượng";
            case AUTO_APPLY_APEX_FX:
                return "Tự động áp sẵn Tông Da, Black Mist và Khung Polaroid VIP đang chọn ngay sau khi bấm chụp mà không cần mở Studio";
            case LIVE_FOCUS_PEAKING:
                return "Hiển thị 4 góc viền xanh lá (hình chữ L) trên khung ngắm camera để hỗ trợ căn nét (chỉ hiện xem trước, không lưu vào ảnh chụp). Tắt mục này để ẩn 4 góc xanh lá";
            case CINEMA_ASPECT_MASKS:
                return "Hiển thị viền căn khung điện ảnh 2.39:1, 16:9 hoặc 4:5 ngay trên khung ngắm camera Locket";
            case KELVIN_WHITE_BALANCE:
                return "Kéo nhiệt độ màu ấm hoặc lạnh thủ công theo độ Kelvin chuẩn máy ảnh chuyên nghiệp";
            case ORGANIC_FILM_GRAIN:
                return "Phủ lớp hạt phim analog 35mm mịn tự nhiên lên ảnh Locket để tạo chất ảnh hoài cổ";
            case OPTICAL_VIGNETTE_GLOW:
                return "Tạo hiệu ứng tối nhẹ bốn góc kiểu ống kính máy ảnh cổ điển làm nổi bật chủ thể ở trung tâm";
            case WARM_RING_LIGHT_FILL:
                return "Chiếu viền sáng tông đào dịu quanh màn hình camera trước giúp selfie thiếu sáng mịn da và tự nhiên";
            case ONE_HANDED_SHUTTER_SHIFT:
                return "Dịch cụm nút chụp và thanh zoom về sát ngón cái trái hoặc phải giúp chụp Locket bằng một tay cực gọn";
            case VIP_QUICK_REACT_MACROS:
                return "Gán sẵn bộ emoji yêu thích riêng cho từng bạn thân để thả cảm xúc 1 chạm ngay trên Lịch sử";
            case CLOSE_FRIENDS_FEED_FILTER:
                return "Thêm nút lọc 1 chạm chỉ xem ảnh và video từ danh sách bạn thân VIP đã gắn sao";
            case BIRTHDAY_COUNTDOWN_RIBBON:
                return "Hiển thị dải nhắc đếm ngược số ngày tới sinh nhật bạn bè để không bao giờ quên gửi Locket chúc mừng";
            case FRIEND_NICKNAME_ALIASES:
                return "Cho phép đặt biệt danh hiển thị cục bộ cho từng người bạn trên Lịch sử, khung chat và Widget";
            case CAPTION_BILINGUAL_TRANSLATOR:
                return "Thêm nút dịch nhanh chú thích tiếng nước ngoài ngay trên màn hình xem ảnh Lịch sử";
            case MOOD_AURA_RING_OVERLAYS:
                return "Bo viền hào quang màu pastel hoặc neon theo tâm trạng quanh ảnh Locket trước khi gửi";
            case DAILY_PHOTO_PROMPT_SPARK:
                return "Hiển thị gợi ý chủ đề chụp ảnh sáng tạo mỗi ngày (song ngữ Việt/Anh) ngay trong Aurora Hub";
            case SOCIAL_STORY_CROSS_SHARE:
                return "Xuất thẻ dọc 9:16 sạch không logo để đăng thẳng lên Instagram Story, TikTok hoặc Messenger";
            case WIDGET_CLOCK_WEATHER_HUD:
                return "Hiển thị nhãn giờ và nhiệt độ tinh tế ngay góc Widget Locket ngoài màn hình chính";
            case WIDGET_CUSTOM_CORNER_RADIUS:
                return "Cho phép chỉnh độ bo tròn các góc Widget Locket màn hình chính khớp hoàn toàn với launcher của bạn";
            case WIDGET_AMOLED_NIGHT_DIMMER:
                return "Tự động dịu ánh sáng ảnh trên Widget màn hình chính vào ban đêm giúp bảo vệ mắt và màn hình OLED";
            case WIDGET_CUSTOM_FRAME_UPLOADER:
                return "Chọn bất kỳ ảnh PNG/JPG riêng nào từ thư viện để làm khung viền độc quyền cho ảnh và Widget Locket";
            case WIDGET_NIGHT_BATTERY_GUARD:
                return "Tạm dừng làm mới Widget ngầm từ 0h–6h sáng hoặc khi pin dưới 15% để tiết kiệm pin tối đa";
            case WIDGET_FRIEND_BORDER_PALETTE:
                return "Tự động đổi màu viền Widget màn hình chính tương ứng với người bạn vừa gửi ảnh mới nhất";
            case PRIVATE_ONLY_ME_POSTING:
                return "Bật công tắc 1 chạm Chỉ Mình Tôi trong Apex Studio để lưu nhật ký ảnh cá nhân riêng tư";
            case QUIET_HOURS_DND_SCHEDULER:
                return "Tự động tắt chuông thông báo Locket từ bạn thường trong khung giờ ngủ hoặc học tập đã hẹn";
            case CUSTOM_EXIF_MODEL_SIGNATURE:
                return "Gắn tên máy ảnh tùy chỉnh (Leica, Fujifilm, Hasselblad...) vào siêu dữ liệu EXIF của ảnh xuất ra";
            case WIFI_ONLY_HD_UPLOAD_GUARD:
                return "Tự tiết kiệm dung lượng tải lên khi dùng 4G/5G và bung toàn bộ chất lượng HD khi có Wi-Fi";
            case THERMAL_VIDEO_BITRATE_SHIELD:
                return "Tự động điều tiết bitrate quay video dài 30s–60s khi máy nóng giúp chống tụt FPS và đứng hình";
            case POCKET_SHUTTER_TOUCH_LOCK:
                return "Ngăn chạm nhầm nút chụp hoặc quay video khi bỏ điện thoại trong túi quần hoặc cầm ngược tay";
            case PIN_FAVORITE_MOMENTS_TOP:
                return "Ghim tối đa 12 khoảnh khắc yêu thích nhất lên đầu Kho Ký Ức Aurora để mở lại chỉ với 1 chạm";
            case HISTORY_INSTANT_DATE_JUMPER:
                return "Chọn thẳng tháng và năm bất kỳ trên Lịch Ký Ức mà không cần vuốt ngược hàng trăm trang";
            case PER_FRIEND_FOLDER_ORGANIZER:
                return "Tự động lưu ảnh Locket vào thư mục Pictures/Locket/<Tên Bạn> kèm chú thích lưu sẵn trong EXIF";
            case MONTHLY_ARCHIVE_EXPORTER:
                return "Đóng gói toàn bộ ảnh và video Locket trong một tháng thành 1 file lưu trữ gọn gàng ngoại tuyến";
            case SMART_STORAGE_AUTO_CLEANER:
                return "Tự động dọn ảnh đệm rác cũ quá 7 ngày giúp nhẹ bộ nhớ máy mà giữ an toàn 100% tài khoản và Kho Lưu Trữ";
            case MULTI_WINDOW_SUPPORT:
                return "Cho phép chạy Locket ở chế độ chia đôi màn hình, cửa sổ nổi và màn hình gập mượt mà trên Android";
            case MOTION_PHOTO_VIDEO_EXTRACTOR:
                return "Tự động phát hiện Motion Photo khi chọn ảnh thư viện, tách luồng MP4 bên trong để đăng thành video Locket";
            case CAMERA_ROLL_VIDEO_UPLOAD:
                return "Mở rộng bộ chọn thư viện cho phép chọn video MP4 tới 60 giây và chuẩn bị sẵn để đăng lên Locket";
            case SETTINGS_PRIVACY_MASKER:
                return "Tự động che mờ email và số điện thoại cá nhân trong Cài Đặt và nhật ký để chụp ảnh màn hình không lộ thông tin";
            case CAMERA_FILM_STYLES:
                return "Mở khóa Camera Theme gốc của Locket và thêm 6 bộ màu phim tinh chỉnh sẵn (Classic, 90s, CineStill, Pastel, Noir, Sunset)";
            case STREAK_COUNTER_SPOOFER:
                return "Ghi đè cấu hình chuỗi cục bộ và huy hiệu số đếm chuỗi bằng con số tùy chỉnh theo ý thích của bạn";
            case MOMENT_TIME_SPOOFER:
                return "Cho phép ghim giờ HH:mm cố định hoặc dịch lệch múi giờ trên dấu ngày tháng retro và huy hiệu thời gian";
            case COVER_SCREEN_COMPACT_LAYOUT:
                return "Tự động thu gọn khoảng cách khung ngắm và nút chụp cho màn hình phụ điện thoại gập, máy nhỏ hoặc chia đôi màn hình";
            case PORTRAIT_SKIN_GLOW:
                return "Làm mịn da tự nhiên kèm bù sáng ấm nhẹ (0–100%) trực tiếp cho ảnh chụp Locket ngay trên thiết bị";
            case GRADIENT_CAPTION_STUDIO:
                return "Tạo khung caption gradient, neon và kính mờ kèm icon tùy biến ngay trong Locket — không cần giao acc cho WebApp ngoài";
            case SEND_CIRCLES_PRESETS:
                return "Lưu sẵn danh sách nhóm bạn thân, người yêu hoặc gia đình để chọn người nhận chỉ với 1 chạm";
            case SMART_CAPTION_CHIPS:
                return "Chạm 1 phát chèn nhanh bài hát đang phát, giờ hiện tại, phần trăm pin hoặc trạng thái vào ô caption";
            case ON_THIS_DAY_MEMORIES:
                return "Tự động lọc ảnh Locket đã lưu cùng ngày tháng/năm trước hoàn toàn ngoại tuyến để xem lại bất cứ lúc nào";
            default:
                return feature.subtitle;
        }
    }

    public static String optionTitle(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(option.title);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), option.title, null);
        }
        switch (option) {
            case HQ_IMAGE_SIZE_PX:
                return "Kích thước ảnh tải lên";
            case HQ_IMAGE_QUALITY_PCT:
                return "Chất lượng nén JPEG";
            case HQ_VIDEO_RESOLUTION_PX:
                return "Độ phân giải quay video";
            case HQ_MAX_RECORDING_SEC:
                return "Thời lượng quay tối đa";
            case CAPTIONS_MAX_LINES:
                return "Số dòng chú thích tối đa";
            case CAPTIONS_MAX_MULTILINE_CHARS:
                return "Số ký tự tối đa (nhiều dòng)";
            case CAPTIONS_MAX_SINGLE_LINE_CHARS:
                return "Số ký tự tối đa (1 dòng)";
            case CAPTIONS_UNCAP_HISTORY:
                return "Hiện đầy đủ chú thích trong Lịch sử";
            case QUICK_REACTIONS_EMOJIS:
                return "Bộ emoji cảm xúc nhanh";
            case QUICK_REACTIONS_PIN_ORDER:
                return "Giữ cố định thứ tự emoji";
            case CATCH_UP_ALWAYS_OPEN:
                return "Luôn mở Catch Up khi chạm Widget";
            case UNSEND_SKIP_CONFIRMATION:
                return "Bỏ hộp thoại xác nhận";
            case GRID_STYLE:
                return "Kiểu lưới căn khung";
            case GRID_OPACITY_PCT:
                return "Độ đậm đường lưới";
            case GRID_QUICK_TOGGLE:
                return "Nút lưới trên khung ngắm";
            case ZOOM_TAP_STOPS_LIST:
                return "Danh sách mức zoom chạm nhanh";
            case TIMESTAMPS_24_HOUR:
                return "Định dạng giờ 24h";
            case TIMESTAMPS_ALWAYS_IN_CHAT:
                return "Luôn hiện giờ mọi tin nhắn";
            case WIDGET_REFRESH_MINUTES:
                return "Chu kỳ làm mới nền Widget";
            case VOLUME_KEY_ACTION:
                return "Chức năng phím âm lượng";
            case CAMERA_SELF_TIMER_SEC:
                return "Hẹn giờ chụp camera";
            case TIMER_QUICK_TOGGLE:
                return "Nút hẹn giờ trên khung ngắm";
            case SILENCE_DAILY_STREAK_REMINDERS:
                return "Tắt nhắc chuỗi hằng ngày";
            case SILENCE_ROLLCALL_PROMPTS:
                return "Tắt lời nhắc Rollcall";
            case HIDE_STREAK_COUNTERS_UI:
                return "Ẩn số đếm chuỗi trên giao diện";
            case WIDGET_STEALTH_OPEN:
                return "Mở ẩn từ Widget thẳng vào camera";
            case CAMERA_FILTER_PRESET:
                return "Bộ lọc màu camera đang dùng";
            case FILTER_QUICK_TOGGLE:
                return "Nút đổi bộ lọc trên khung ngắm";
            case DATE_STAMP_STYLE:
                return "Kiểu dấu ngày máy phim";
            case NO_CROP_FIT_STYLE:
                return "Kiểu khung chống cắt ảnh";
            case APP_LOCK_SCOPE:
                return "Phạm vi khóa bảo mật";
            case APP_LOCK_TIMEOUT_SEC:
                return "Thời gian tự khóa lại";
            case DEFAULT_START_TAB_TARGET:
                return "Tab mở đầu khi vào app";
            case SELFIE_FLASH_TONE:
                return "Tông màu đèn Selfie RGB";
            case SELFIE_FLASH_BRIGHTNESS_PCT:
                return "Cường độ sáng đèn Selfie";
            case SELFIE_FLASH_PEAK_BRIGHTNESS:
                return "Đẩy độ sáng màn hình lên 100%";
            case SELFIE_FLASH_SETTLE_MS:
                return "Độ trễ ổn định ánh sáng đèn";
            case TORCH_HOLD_DELAY_MS:
                return "Thời gian nhấn giữ nút Flash";
            case TORCH_AUTO_OFF_AFTER_CAPTURE:
                return "Tự tắt đèn pin sau khi chụp";
            case FRIEND_MUTE_ALLOW_DMS:
                return "Vẫn nhận thông báo tin nhắn 1-1";
            case CHAT_EXPORT_FORMAT:
                return "Định dạng tệp xuất mặc định";
            case VIDEO_AUTOPLAY_MODE:
                return "Chế độ tự động phát video";
            case VIDEO_START_MUTED:
                return "Mặc định tắt tiếng khi phát video";
            case CAMERA_JPEG_QUALITY_PCT:
                return "Chất lượng JPEG đầu ra camera";
            case AUTO_SAVE_SENT_SCOPE:
                return "Loại nội dung tự động lưu";
            case HQ_VIDEO_BITRATE_KBPS:
                return "Bitrate mã hóa video tải lên";
            case CAMERA_FILTER_INTENSITY_PCT:
                return "Cường độ bộ lọc màu";
            case CAMERA_FILM_EFFECT:
                return "Hiệu ứng hạt phim 35mm & viền tối";
            case DATE_STAMP_POSITION:
                return "Vị trí góc in dấu ngày";
            case DATE_STAMP_COLOR:
                return "Màu đèn LED dấu ngày";
            case NOTIF_PRIVACY_MODE:
                return "Chế độ ẩn thông báo";
            case NOTIF_PRIVACY_TEXT:
                return "Nội dung chữ thay thế";
            case DISPLAY_REFRESH_MODE:
                return "Mức tần số quét mục tiêu";
            case WIDGET_HIDE_CAPTIONS:
                return "Ẩn chú thích & nhãn trên Widget";
            case WIDGET_HIDE_SENDER_AVATAR:
                return "Ẩn ảnh đại diện người gửi";
            case WIDGET_HIDE_BADGES:
                return "Ẩn huy hiệu chưa đọc & chuỗi lửa";
            case WIDGET_HIDE_FRAME:
                return "Ẩn khung viền trang trí Widget";
            case VIDEO_FILTER_SYNC:
                return "Đồng bộ bộ lọc màu GPU cho Video";
            case VIDEO_DATE_STAMP_SYNC:
                return "Đóng dấu ngày Retro lên Video";
            case VIDEO_NO_CROP_FIT:
                return "Không cắt khung hình Video (Letterbox)";
            case BACKDROP_THEME_PRESET:
                return "Bảng màu nền giao diện";
            case SPOOF_WEATHER_ENABLED:
                return "Bật giả lập nhãn Thời tiết";
            case SPOOF_WEATHER_TEMP_C:
                return "Nhiệt độ giả lập (°C)";
            case SPOOF_WEATHER_CONDITION:
                return "Trạng thái thời tiết giả lập";
            case SPOOF_WEATHER_DAYLIGHT:
                return "Biểu tượng ban ngày (Mặt trời)";
            case SPOOF_LOCATION_ENABLED:
                return "Bật giả lập tìm kiếm Vị trí";
            case CAMERA_EXPOSURE_EV_TENTHS:
                return "Bù sáng phần cứng (EV)";
            case EXPOSURE_QUICK_TOGGLE:
                return "Nút chỉnh EV nhanh trên khung ngắm";
            case FOCUS_RING_HUD:
                return "Vòng lấy nét vàng kiểu iOS";
            case FRONT_CAMERA_FILTER_PRESET:
                return "Bộ lọc riêng cho Camera trước (Selfie)";
            case PRO_MIST_BLOOM:
                return "Hiệu ứng tán sáng Pro-Mist";
            case ARCHIVAL_CAMERA_FRAME:
                return "Khung viền Leica / Phim 35mm";
            case VIP_AUTO_SAVE_SUBFOLDER:
                return "Lưu riêng vào thư mục DCIM/Locket/VIP";
            case LUT_3D_PRESET:
                return "Hồ sơ màu 3D LUT đang bật";
            case LUT_3D_INTENSITY_PCT:
                return "Cường độ hòa trộn 3D LUT";
            case EXIF_REAL_DEVICE_META:
                return "In thông số máy & ống kính EXIF thật";
            case PHOTO_SIGNATURE_STYLE:
                return "Kiểu chữ ký đóng dấu góc ảnh";
            case PHOTO_SIGNATURE_POSITION:
                return "Vị trí góc đặt chữ ký";
            case DRAFTS_AUTO_ARCHIVE:
                return "Tự động lưu nháp khi chụp ảnh";
            case DRAFTS_MAX_ITEMS:
                return "Số bản nháp tối đa lưu giữ";
            case EDITOR_MOSAIC_BLOCK_PX:
                return "Cỡ ô vuông làm mờ riêng tư";
            case STREAK_GUARD_ENABLED:
                return "Bật nhắc nhở giữ chuỗi lửa hằng ngày";
            case STREAK_GUARD_HOUR:
                return "Khung giờ nhắc giữ chuỗi";
            case VIP_WIDGET_MODE:
                return "Nguồn ảnh hiển thị trên Widget VIP";
            case VIP_WIDGET_FRAME:
                return "Khung viền trang trí Widget VIP";
            case HEADSET_REMOTE_SHUTTER:
                return "Chụp bằng nút tai nghe Bluetooth / điều khiển";
            case SHAKE_GESTURE_ACTION:
                return "Hành động khi lắc cổ tay ở màn hình chụp";
            case SHAKE_SENSITIVITY:
                return "Độ nhạy cảm biến lắc máy";
            case CUSTOM_FONT_PRESET:
                return "Kiểu phông chữ đang chọn";
            case CUSTOM_FONT_WEIGHT_BOLD:
                return "Chữ đậm sắc nét hơn";
            case GOLD_ACCENT_COLOR:
                return "Bảng màu Gold & Điểm nhấn";
            case SCRUB_EXIF_CAMERA_MODEL:
                return "Xóa luôn tên hãng & đời máy trong EXIF";
            case ZOOM_PICKER_STOPS:
                return "Các mức tiêu cự trên thanh Zoom nhanh";
            case ZOOM_PICKER_SMOOTH_ANIM:
                return "Hiệu ứng chuyển mức Zoom mượt mà";
            case ZOOM_PICKER_QUICK_TOGGLE:
                return "Nút mở thanh Zoom nhanh trên khung ngắm";
            case OPTICAL_LOW_LIGHT_BOOST:
                return "Tăng sáng ban đêm (Low-Light Boost)";
            case OPTICAL_SMOOTH_AUTOFOCUS:
                return "Lấy nét mượt điện ảnh (Smooth AF)";
            case OPTICAL_DISTORTION_CORRECTION:
                return "Khử méo ống kính góc rộng";
            case OPTICAL_TORCH_STRENGTH_PCT:
                return "Cường độ sáng đèn pin LED";
            case HORIZON_LEVEL_VISIBLE:
                return "Hiện thước cân bằng đường chân trời";
            case HORIZON_LEVEL_HAPTIC:
                return "Rung nhẹ khi cầm máy cân bằng";
            case SENSOR_TELEMETRY_HUD:
                return "Hiện dải thông số ISO / Tốc độ màn trập";
            case CAMERA_DEBUG_OVERLAY_HUD:
                return "Bật bảng gỡ lỗi phần cứng VisionCamera 5";
            case CAPTION_INCLUDE_POLL:
                return "Mở khóa nhãn Bình chọn (Poll 2 emoji)";
            case CAPTION_INCLUDE_STREAK:
                return "Mở khóa nhãn Chuỗi lửa (Streak)";
            case CAPTION_INCLUDE_STAR_SIGN:
                return "Mở khóa nhãn Cung Hoàng Đạo (Zodiac)";
            case DUAL_CAM_CORNER:
                return "Góc đặt khung ảnh phụ Dual-Cam";
            case DUAL_CAM_BORDER_STYLE:
                return "Kiểu viền khung ảnh phụ PiP";
            case DUAL_CAM_PIP_SCALE_PCT:
                return "Kích thước khung ảnh phụ PiP";
            case DUAL_CAM_SWAP_MAIN_PIP:
                return "Đảo vị trí ảnh chính & ảnh phụ";
            case STORY_CARD_THEME:
                return "Chủ đề thẻ Story 9:16 mặc định";
            case GROUPS_USER_LIMIT_CAP:
                return "Giới hạn thành viên nhóm (máy khách)";
            case CAPTION_SHOW_MUSIC:
                return "Hiện thẻ Nhạc (Now Playing)";
            case CAPTION_SHOW_WEATHER:
                return "Hiện thẻ Thời tiết";
            case CAPTION_SHOW_LOCATION:
                return "Hiện thẻ Vị trí";
            case CAPTION_SHOW_REVIEW:
                return "Hiện thẻ Đánh giá 5 sao";
            case CAPTION_SHOW_TIME:
                return "Hiện thẻ Giờ đồng hồ";
            case CAPTION_SHOW_DECORATIVE:
                return "Hiện nhóm thẻ Trang trí & Lễ hội";
            case MUSIC_SPOOF_PROVIDER:
                return "Nền tảng phát nhạc hiển thị";
            case ZODIAC_OVERRIDE_SIGN:
                return "Cung Hoàng Đạo muốn hiển thị";
            case JOURNAL_CACHED_MONTHS:
                return "Độ sâu bộ nhớ đệm Lịch sử";
            case CLIENT_MAX_FRIENDS_CAP:
                return "Giới hạn bạn bè phía ứng dụng";
            case BADGE_SHOW_BATTERY:
                return "In nhãn % Pin điện thoại thực tế";
            case BADGE_SHOW_LOVE_DAYS:
                return "In nhãn Đếm ngày yêu / Kỷ niệm";
            case BADGE_SHOW_MINI_MUSIC:
                return "In nhãn Nhạc Mini góc ảnh";
            case BADGE_POSITION:
                return "Góc đặt Nhãn Động trên ảnh";
            case HALF_FRAME_STYLE:
                return "Kiểu khung phim Half-Frame 35mm";
            case HALF_FRAME_SWAP_SIDES:
                return "Đảo khung ảnh Trái ↔ Phải";
            case CINEMA_FX_PRESET:
                return "Hiệu ứng quang học phim nhựa";
            case CINEMA_FX_INTENSITY_PCT:
                return "Cường độ hiệu ứng phim";
            case SHUTTER_SOUND_PROFILE:
                return "Dòng máy phim giả lập tiếng cò";
            case SHUTTER_SOUND_VOLUME_PCT:
                return "Âm lượng tiếng màn trập";
            case GHOST_RADAR_INACTIVE_DAYS:
                return "Ngưỡng ngày coi là ngủ đông";
            case PANIC_SHIELD_STYLE:
                return "Giao diện màn che Ẩn Nhanh";
            case PANIC_SHAKE_TRIGGER:
                return "Lắc nhanh 2 nhịp để kích hoạt";
            case PANIC_REQUIRE_BIOMETRIC:
                return "Đòi vân tay / PIN khi mở lại";
            case VIDEO_PLAYBACK_SPEED:
                return "Tốc độ xuất video Media3";
            case VIDEO_MUTE_EXPORT_AUDIO:
                return "Tắt âm thanh gốc khi xuất video";
            case BURST_PHOTOBOOTH_LAYOUT:
                return "Bố cục ghép Live Burst Photobooth";
            case BURST_PHOTOBOOTH_THEME:
                return "Màu khung Live Burst Photobooth";
            case UX_HIDE_QR_TOOLTIPS:
                return "Ẩn bong bóng hướng dẫn quét mã QR";
            case UX_USERNAME_SUGGESTIONS:
                return "Bật gợi ý @username thông minh";
            case UX_FESTIVE_HORSE_ICON:
                return "Bật icon lễ hội Năm Ngọ (Year of the Horse)";
            case TONE_TEMP_SHIFT:
                return "Nhiệt độ màu (Lạnh ↔ Ấm)";
            case TONE_CONTRAST_SHIFT:
                return "Độ tương phản (Contrast)";
            case TONE_SATURATION_SHIFT:
                return "Độ bão hòa màu (Saturation)";
            case TONE_FADE_PCT:
                return "Độ mờ đen phim (Matte Fade)";
            case TONE_LIVE_LUT_PREVIEW:
                return "Xem trước 3D LUT ngay trên khung ngắm Camera";
            case TEXT_STATUS_THEME:
                return "Chủ đề nền Locket Chữ mặc định";
            case TEXT_STATUS_STAMP_CLOCK:
                return "Gắn thẻ đồng hồ trực tiếp trên Locket Chữ";
            case LENS_FX_MODE:
                return "Hiệu ứng ống kính quang học";
            case LENS_FX_STRENGTH_PCT:
                return "Cường độ hiệu ứng ống kính";
            case REEL_MOTION_STYLE:
                return "Kiểu chuyển cảnh Video Slideshow";
            case REEL_CLIP_DURATION_SEC:
                return "Thời lượng Video Reel";
            case VIDEO_VOICE_FX_PRESET:
                return "Hiệu ứng đổi giọng Video (Media3)";
            case NOW_PLAYING_AUTO_SYNC:
                return "Tự đồng bộ nhạc YouTube Music / Spotify";
            case NOW_PLAYING_SYNC_BADGE:
                return "Đồng bộ nhạc thật lên Nhãn Nhạc Mini";
            case SCHEDULE_AUTO_COPY_CAPTION:
                return "Tự sao chép chú thích khi mở lịch hẹn";
            case WIDGET_TAP_SHUFFLE:
                return "Chạm Widget để lật kỷ niệm ngẫu nhiên";
            case WIDGET_PRIVACY_BLUR:
                return "Làm mờ ảnh trên Widget màn hình chính";
            case WIDGET_BLUR_STRENGTH:
                return "Mức độ làm mờ riêng tư Widget";
            case SWAP_FLASH_TO_GALLERY:
                return "Chuyển nút Flash thành nút chọn ảnh thư viện";
            case GALLERY_UPLOAD_AUTO_SHUTTER:
                return "Tự mở màn hình xem trước sau khi chọn ảnh";
            case BACKDROP_SURFACE_STYLE:
                return "Phong cách thẻ, bảng & bong bóng chat";
            case CUSTOM_FONT_SCALE_PCT:
                return "Tỷ lệ cỡ chữ giao diện";
            default:
                return option.title;
        }
    }

    public static String optionSubtitle(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(option.subtitle);
        }
        if (!isVietnamese()) {
            return AuroraI18n.localize(resolvedModeForLocket(), option.subtitle, null);
        }
        switch (option) {
            case HQ_IMAGE_SIZE_PX:
                return "Độ phân giải ảnh tối đa gửi lên Locket (1020–2160 px)";
            case HQ_IMAGE_QUALITY_PCT:
                return "Mức chất lượng nén ảnh JPEG (80–100%)";
            case HQ_VIDEO_RESOLUTION_PX:
                return "Độ phân giải khung vuông khi quay video (720–2160p)";
            case HQ_MAX_RECORDING_SEC:
                return "Thời gian quay video tối đa mỗi lần (3–10 giây trên Native 2.2.3+; 3–60 giây trên RN cũ)";
            case CAPTIONS_MAX_LINES:
                return "Số dòng dọc tối đa trong khung nhập chú thích (4–30)";
            case CAPTIONS_MAX_MULTILINE_CHARS:
                return "Giới hạn ký tự cho chú thích nhiều dòng (200–5000)";
            case CAPTIONS_MAX_SINGLE_LINE_CHARS:
                return "Giới hạn ký tự cho chú thích 1 dòng trên nhãn (36–1000)";
            case CAPTIONS_UNCAP_HISTORY:
                return "Gỡ giới hạn cắt 4 dòng ở thẻ khoảnh khắc trong Lịch sử";
            case QUICK_REACTIONS_EMOJIS:
                return "Từ 1–9 emoji hiển thị trên thanh cảm xúc nhanh";
            case QUICK_REACTIONS_PIN_ORDER:
                return "Giữ đúng thứ tự bạn đặt thay vì tự sắp xếp theo tần suất dùng";
            case CATCH_UP_ALWAYS_OPEN:
                return "Mở Catch Up ngay cả khi không có khoảnh khắc mới chưa xem";
            case UNSEND_SKIP_CONFIRMATION:
                return "Thu hồi tin nhắn và xóa khoảnh khắc ngay không hỏi lại";
            case GRID_STYLE:
                return "Đường dẫn bố cục vẽ đè lên khung ngắm camera trực tiếp";
            case GRID_OPACITY_PCT:
                return "Độ rõ của đường lưới trên màn hình chụp (15–90%)";
            case GRID_QUICK_TOGGLE:
                return "Hiện nút lưới trên khung ngắm (chạm để bật/tắt, nhấn giữ để đổi kiểu)";
            case ZOOM_TAP_STOPS_LIST:
                return "Chu kỳ mức zoom khi chạm nút zoom (2–8 mức, từ 0.5× đến 10×)";
            case TIMESTAMPS_24_HOUR:
                return "Hiển thị 14:32 thay vì 2:32 PM ở mốc thời gian chính xác";
            case TIMESTAMPS_ALWAYS_IN_CHAT:
                return "Hiện giờ trên mọi bong bóng chat thay vì gộp tin nhắn gần nhau";
            case WIDGET_REFRESH_MINUTES:
                return "0 = Chỉ thủ công (thông báo đẩy vẫn chạy); <15 phút dùng AlarmManager";
            case VOLUME_KEY_ACTION:
                return "Chọn hành động khi bấm nút Tăng / Giảm âm lượng ở màn hình camera";
            case CAMERA_SELF_TIMER_SEC:
                return "Đếm ngược trước khi chụp/quay (0 = Tắt, hoặc 1–60 giây; chạm nút chụp lần nữa để hủy)";
            case TIMER_QUICK_TOGGLE:
                return "Hiện nút hẹn giờ trên khung ngắm (chạm để đổi mức, nhấn giữ để tắt/bật lại)";
            case SILENCE_DAILY_STREAK_REMINDERS:
                return "Chặn thông báo DailyReminder cục bộ và hủy lịch nhắc hằng ngày tức thì";
            case SILENCE_ROLLCALL_PROMPTS:
                return "Chặn lời nhắc Rollcall hằng tuần nhưng vẫn giữ bài đăng & bình luận của bạn bè";
            case HIDE_STREAK_COUNTERS_UI:
                return "Ẩn biểu tượng đếm chuỗi lửa trên lịch và phần thống kê (khởi động lại để áp dụng)";
            case WIDGET_STEALTH_OPEN:
                return "Mở thẳng vào camera mà không bật Catch Up hay gửi thống kê mở từ Widget";
            case CAMERA_FILTER_PRESET:
                return "Áp dụng bộ lọc màu GPU theo thời gian thực lên khung ngắm, ảnh chụp & ảnh tải từ thư viện";
            case FILTER_QUICK_TOGGLE:
                return "Hiện nút 3 vòng tròn lọc màu trong khay công cụ camera (chạm để đổi màu, nhấn giữ để về Gốc)";
            case DATE_STAMP_STYLE:
                return "Chọn định dạng & phong cách chữ ngày tháng in ở góc ảnh bạn chọn";
            case NO_CROP_FIT_STYLE:
                return "Chọn kiểu nền hoặc khung bao để giữ trọn ảnh dọc/ngang trong khung vuông 1:1";
            case APP_LOCK_SCOPE:
                return "Chọn khóa khi mở ứng dụng, khóa riêng tab/hội thoại Chat, hoặc khóa cả hai";
            case APP_LOCK_TIMEOUT_SEC:
                return "Khoảng chờ trước khi yêu cầu xác thực lại (0 = khóa ngay lập tức, tối đa 3600 giây)";
            case DEFAULT_START_TAB_TARGET:
                return "Tab mở sẵn khi mở Locket bình thường từ biểu tượng (Widget & thông báo giữ nguyên)";
            case SELFIE_FLASH_TONE:
                return "Màu ánh sáng softbox cho đèn flash camera trước (khởi động lại để đổi màu)";
            case SELFIE_FLASH_PEAK_BRIGHTNESS:
                return "Tạm đẩy độ sáng màn hình lên tối đa khi bật flash selfie rồi tự trả lại (tức thì)";
            case SELFIE_FLASH_SETTLE_MS:
                return "Thời gian chờ màn hình sáng ổn định và cân bằng sáng trước khi chụp (200–1000 ms)";
            case TORCH_HOLD_DELAY_MS:
                return "Thời gian giữ biểu tượng Flash để bật/tắt đèn pin LED liên tục (200–1000 ms)";
            case TORCH_AUTO_OFF_AFTER_CAPTURE:
                return "Tự tắt đèn pin liên tục sau mỗi lần chụp ảnh hoặc quay video thay vì bật lại";
            case FRIEND_MUTE_ALLOW_DMS:
                return "Vẫn hiện thông báo tin nhắn riêng 1-1 từ bạn đã tắt tiếng (vẫn chặn ảnh, nhóm & Rollcall)";
            case CHAT_EXPORT_FORMAT:
                return "Định dạng tệp xuất ra khi sao lưu hội thoại 1-1 và Nhóm chat";
            case VIDEO_AUTOPLAY_MODE:
                return "Quy định khi nào video khoảnh khắc tự tải trước và tự phát";
            case VIDEO_START_MUTED:
                return "Tắt tiếng video ban đầu cho tới khi bạn chạm vào video để bật âm thanh";
            case CAMERA_JPEG_QUALITY_PCT:
                return "Chất lượng nén JPEG trực tiếp truyền cho VisionCamera PhotoOutputOptions (60–100%)";
            case AUTO_SAVE_SENT_SCOPE:
                return "Chọn tự động lưu cả ảnh & video đã gửi, chỉ lưu ảnh hoặc chỉ lưu video";
            case HQ_VIDEO_BITRATE_KBPS:
                return "0 = Tự động thích ứng dung lượng (mặc định); hoặc ép bitrate Media3 cố định (600–6000 kbps) tức thì";
            case CAMERA_FILTER_INTENSITY_PCT:
                return "Điều chỉnh độ đậm nhạt của bộ lọc GPU trên khung ngắm trực tiếp & ảnh chụp (20–100%)";
            case CAMERA_FILM_EFFECT:
                return "Thêm viền tối phòng phim (Vignette) và/hoặc nhiễu hạt phim 35mm cổ điển vào ảnh chụp & ảnh thư viện";
            case DATE_STAMP_POSITION:
                return "Chọn 1 trong 4 góc ảnh để in dấu ngày giờ máy phim";
            case DATE_STAMP_COLOR:
                return "Chọn tông màu phát sáng đèn LED quartz cho dấu ngày máy phim";
            case NOTIF_PRIVACY_MODE:
                return "Chỉ ẩn xem trước ngoài màn hình khóa hoặc luôn ẩn tên/nội dung cả khi đã mở khóa máy";
            case NOTIF_PRIVACY_TEXT:
                return "Dòng chữ trung tính hiển thị thay cho tên người gửi và nội dung thật";
            case DISPLAY_REFRESH_MODE:
                return "Chế độ tần số quét ưu tiên áp cho cửa sổ ứng dụng Locket";
            case WIDGET_HIDE_CAPTIONS:
                return "Ẩn toàn bộ chữ chú thích, nhạc, thời tiết, vị trí và đánh giá trên Widget ngoài màn hình chính";
            case WIDGET_HIDE_SENDER_AVATAR:
                return "Ẩn vòng tròn ảnh đại diện của bạn bè ở góc dưới bên trái Widget";
            case WIDGET_HIDE_BADGES:
                return "Ẩn số bài chưa xem góc trên phải và huy hiệu chuỗi lửa góc trên trái Widget";
            case WIDGET_HIDE_FRAME:
                return "Gỡ lớp khung viền trang trí mùa lễ / Gold bao quanh ảnh trên Widget";
            case VIDEO_FILTER_SYNC:
                return "Áp nguyên ma trận màu phim đang chọn vào video quay/tải lên bằng shader OpenGL của Media3";
            case VIDEO_DATE_STAMP_SYNC:
                return "Phủ lớp dấu ngày phim Retro lên video qua GPU OverlayEffect khi tính năng Đóng dấu ngày đang bật";
            case VIDEO_NO_CROP_FIT:
                return "Giữ trọn toàn bộ khung hình dọc/ngang của video tải lên trong khung vuông 1:1 thay vì tự cắt giữa";
            case BACKDROP_THEME_PRESET:
                return "Màu nền tối cố định áp tức thì cho Lịch sử, dải chuyển màu ChromeRamp và mảng màu phụ";
            case SPOOF_WEATHER_ENABLED:
                return "Trả về nhiệt độ, biểu tượng thời tiết và trạng thái ngày/đêm do bạn đặt cho nhãn Thời tiết";
            case SPOOF_WEATHER_TEMP_C:
                return "Nhiệt độ theo độ C hiển thị trên nhãn Thời tiết (-30°C đến +50°C)";
            case SPOOF_WEATHER_CONDITION:
                return "Biểu tượng thời tiết chuẩn WeatherKit hiển thị kèm nhiệt độ";
            case SPOOF_WEATHER_DAYLIGHT:
                return "BẬT hiển thị biểu tượng nắng/ban ngày; TẮT hiển thị mặt trăng/ban đêm";
            case SPOOF_LOCATION_ENABLED:
                return "Đưa địa điểm tùy chỉnh của bạn lên vị trí đầu tiên khi gõ tìm vị trí trong Locket";
            case CAMERA_EXPOSURE_EV_TENTHS:
                return "Điều chỉnh mức phơi sáng trực tiếp trên cảm biến camera (-2.0 EV tối hơn đến +2.0 EV sáng hơn)";
            case EXPOSURE_QUICK_TOGGLE:
                return "Hiển thị nút chỉnh nhanh mức EV trong thanh công cụ khung ngắm (chạm để đổi mức, giữ để về 0.0 EV)";
            case FOCUS_RING_HUD:
                return "Vẽ ô vuông lấy nét màu vàng có hiệu ứng thu phóng mượt kiểu iOS khi bạn chạm lấy nét trên khung ngắm";
            case FRONT_CAMERA_FILTER_PRESET:
                return "Tự động chuyển sang bộ lọc riêng (vd: Peach Glow / Hồng Pastel) khi bật camera trước để chụp selfie";
            case PRO_MIST_BLOOM:
                return "Tạo quầng tán sáng mềm mại ở vùng sáng & làm mịn ánh da kiểu kính lọc Tiffen Black Pro-Mist";
            case ARCHIVAL_CAMERA_FRAME:
                return "Đóng khung ảnh kèm dải thông số Leica chấm đỏ hoặc viền đục lỗ cuộn phim 35mm Kodak Portra 400";
            case VIP_AUTO_SAVE_SUBFOLDER:
                return "Tách riêng ảnh/video tự động lưu của bạn bè VIP vào album VIP riêng trong Thư viện";
            case LUT_3D_PRESET:
                return "Chọn 1 trong 4 LUT điện ảnh dựng sẵn hoặc file .cube bạn tự nạp để áp lên ảnh chụp, thư viện & Photobooth";
            case LUT_3D_INTENSITY_PCT:
                return "Chỉnh độ đậm nhạt hòa trộn của bộ lọc 3D LUT (10–100%)";
            case EXIF_REAL_DEVICE_META:
                return "Thay chữ mặc định trên khung Leica/35mm bằng tên điện thoại, tiêu cự, khẩu độ & ISO thật của máy";
            case PHOTO_SIGNATURE_STYLE:
                return "Đóng chữ ký tác giả/máy ảnh tinh tế ngay góc ảnh kể cả khi không bật khung viền";
            case PHOTO_SIGNATURE_POSITION:
                return "Chọn góc đặt chữ ký (mặc định góc trên trái để không bao giờ đụng khung nhập tin nhắn hoặc dấu ngày tháng)";
            case DRAFTS_AUTO_ARCHIVE:
                return "Tự lưu ngầm ảnh vừa chụp vào kho riêng filesDir/zaxor_drafts để không bao giờ mất ảnh khi bấm hủy";
            case DRAFTS_MAX_ITEMS:
                return "Tự động dọn bản nháp cũ nhất khi vượt quá giới hạn để tiết kiệm dung lượng máy (10–80 ảnh)";
            case EDITOR_MOSAIC_BLOCK_PX:
                return "Kích thước ô pixel làm mờ khi dùng cọ Mosaic che mặt người lạ hoặc biển số xe (12–48 px)";
            case STREAK_GUARD_ENABLED:
                return "Kiểm tra hôm nay đã đăng Locket chưa và bắn thông báo cục bộ nhắc nhẹ trước nửa đêm";
            case STREAK_GUARD_HOUR:
                return "Giờ buổi tối (18:00–23:00) kiểm tra và gửi thông báo nhắc giữ chuỗi lửa";
            case VIP_WIDGET_MODE:
                return "Ghim ảnh mới nhất của bạn VIP hoặc chạy Slideshow ảnh VIP/Yêu thích ngay ngoài Widget màn hình chính";
            case VIP_WIDGET_FRAME:
                return "Vẽ thêm viền Gold phát sáng, Neon Cyber hoặc khung Polaroid VIP quanh ảnh Widget";
            case HEADSET_REMOTE_SHUTTER:
                return "Nhấn nút Play/Pause, nút nghe gọi tai nghe Bluetooth hoặc phím chụp cứng để chụp ảnh tức thì";
            case SHAKE_GESTURE_ACTION:
                return "Chỉ bật cảm biến gia tốc khi đang mở Locket (0% tốn pin nền) để lắc tay chụp, đổi màu hoặc tăng sáng";
            case SHAKE_SENSITIVITY:
                return "Điều chỉnh lực lắc cổ tay cần thiết để tránh kích hoạt nhầm khi di chuyển";
            case CUSTOM_FONT_PRESET:
                return "Thay phông chữ mặc định của Locket trên toàn ứng dụng (khởi động lại để áp toàn bộ giao diện React Native)";
            case CUSTOM_FONT_WEIGHT_BOLD:
                return "Tăng độ đậm nét cho phông tùy chỉnh giúp đọc rõ ràng hơn ngoài trời";
            case GOLD_ACCENT_COLOR:
                return "Chọn tông màu điểm nhấn cho viền VIP Widget Glow & bảng điều khiển Locket Aurora (và màu Gold khi vá APK)";
            case SCRUB_EXIF_CAMERA_MODEL:
                return "Ngoài việc luôn xóa tọa độ GPS, tùy chọn này xóa thêm tên điện thoại, hãng sản xuất & phần mềm chụp trong EXIF";
            case ZOOM_PICKER_STOPS:
                return "Danh sách các mức zoom hiển thị trên thanh chọn nhanh nổi (tối đa 6 mức, vd: 0.5, 1, 2, 3, 5)";
            case ZOOM_PICKER_SMOOTH_ANIM:
                return "Dùng startZoomAnimation để chuyển ống kính êm ái thay vì giật cục";
            case ZOOM_PICKER_QUICK_TOGGLE:
                return "Thêm nút 'Z' trong thanh công cụ camera để bung thanh chọn nhanh 0.5×–5×";
            case OPTICAL_LOW_LIGHT_BOOST:
                return "Bật chế độ tăng sáng thiếu sáng phần cứng của cảm biến khi chụp ban đêm";
            case OPTICAL_SMOOTH_AUTOFOCUS:
                return "Bật chuyển nét mềm mại giảm giật khung hình khi quay video hoặc lia máy";
            case OPTICAL_DISTORTION_CORRECTION:
                return "Tự động khử méo cong rìa ảnh trên camera góc rộng & góc siêu rộng";
            case OPTICAL_TORCH_STRENGTH_PCT:
                return "Điều chỉnh độ sáng đèn pin LED từ 10% đến 100% trên máy Android 13+ có hỗ trợ";
            case HORIZON_LEVEL_VISIBLE:
                return "Vẽ đường chân trời siêu mảnh ở giữa khung ngắm, chuyển màu vàng Gold khi máy phẳng 0°/90° (không dính lên ảnh chụp)";
            case HORIZON_LEVEL_HAPTIC:
                return "Phản hồi rung rất nhẹ khi đường chân trời khớp cân bằng tuyệt đối";
            case SENSOR_TELEMETRY_HUD:
                return "Hiển thị thanh thông số ISO, tốc độ màn trập, khẩu độ f/ & tiêu cự thật phía trên khung ngắm";
            case CAMERA_DEBUG_OVERLAY_HUD:
                return "Mở lớp phủ chẩn đoán phần cứng gốc của VisionCamera 5 (ống kính, AE, FPS — cần khởi động lại)";
            case CAPTION_INCLUDE_POLL:
                return "Thêm công cụ tạo bình chọn 2 nút emoji tương tác gốc của Locket vào bảng nhãn chú thích";
            case CAPTION_INCLUDE_STREAK:
                return "Thêm huy hiệu đếm chuỗi lửa trực tiếp vào bảng nhãn chú thích";
            case CAPTION_INCLUDE_STAR_SIGN:
                return "Thêm thẻ Cung Hoàng Đạo theo mùa của Locket vào bảng nhãn chú thích";
            case DUAL_CAM_CORNER:
                return "Chọn góc đặt ô ảnh selfie nhỏ khi ghép ảnh Dual-Cam kiểu BeReal";
            case DUAL_CAM_BORDER_STYLE:
                return "Chọn viền Vàng Gold phát sáng, Trắng BeReal, Polaroid mini hoặc Viền tối cho ảnh phụ";
            case DUAL_CAM_PIP_SCALE_PCT:
                return "Tỷ lệ chiều rộng khung ảnh phụ so với ảnh chính (22%–40%)";
            case DUAL_CAM_SWAP_MAIN_PIP:
                return "Đưa ảnh chụp thứ 2 ra làm nền lớn và đưa ảnh chụp thứ 1 vào khung nhỏ PiP";
            case STORY_CARD_THEME:
                return "Phong cách mặc định khi mở Studio tạo thẻ Story dọc 9:16 cho Instagram / TikTok";
            case GROUPS_USER_LIMIT_CAP:
                return "Nâng giới hạn số thành viên tối đa của nhóm chat phía ứng dụng (10–100 người)";
            case CAPTION_SHOW_MUSIC:
                return "Hiển thị thẻ bài hát đang phát (Now Playing) trong bảng chọn nhãn";
            case CAPTION_SHOW_WEATHER:
                return "Hiển thị thẻ thời tiết & nhiệt độ trực tiếp trong bảng chọn nhãn";
            case CAPTION_SHOW_LOCATION:
                return "Hiển thị thẻ gắn địa điểm trong bảng chọn nhãn";
            case CAPTION_SHOW_REVIEW:
                return "Hiển thị thẻ chấm điểm 5 sao trong bảng chọn nhãn";
            case CAPTION_SHOW_TIME:
                return "Hiển thị thẻ đồng hồ thời gian thực trong bảng chọn nhãn";
            case CAPTION_SHOW_DECORATIVE:
                return "Hiển thị các thẻ trang trí & lễ hội (Party Time, Good morning, Goodnight, OOTD, Miss you)";
            case MUSIC_SPOOF_PROVIDER:
                return "Chọn biểu tượng Spotify, Apple Music hoặc YouTube Music gắn trên thẻ nhạc Đang phát";
            case ZODIAC_OVERRIDE_SIGN:
                return "Chọn 1 trong 12 Cung Hoàng Đạo (hoặc Tự động theo ngày hiện tại) cho thẻ Star Sign gốc của Locket";
            case JOURNAL_CACHED_MONTHS:
                return "Số tháng lịch sử được giữ sẵn trong bộ đệm cục bộ trên máy (12–60 tháng)";
            case CLIENT_MAX_FRIENDS_CAP:
                return "Nâng mức trần hiển thị max_friends_count phía ứng dụng (máy chủ vẫn kiểm tra khi thêm bạn)";
            case BADGE_SHOW_BATTERY:
                return "Đọc trực tiếp mức pin & trạng thái sạc hiện tại in thành thẻ kính mờ đẹp mắt lên ảnh";
            case BADGE_SHOW_LOVE_DAYS:
                return "Tự động tính số ngày D+xxx kể từ ngày kỷ niệm bạn đặt trong Studio Nhãn Động";
            case BADGE_SHOW_MINI_MUSIC:
                return "Hiển thị tên bài hát & ca sĩ nhỏ gọn lấy từ Studio Fake Nhạc ngay trên ảnh chụp";
            case BADGE_POSITION:
                return "Chọn góc hiển thị cụm Nhãn Động nằm gọn trong vùng an toàn không bị cắt bo tròn";
            case HALF_FRAME_STYLE:
                return "Chọn viền đục lỗ phim Kodak 35mm, khung đen cổ điển hoặc khung trắng tối giản cho ảnh ghép đôi";
            case HALF_FRAME_SWAP_SIDES:
                return "Đưa ảnh chụp thứ 2 sang khung bên trái (17A) và ảnh chụp thứ 1 sang khung bên phải (18A)";
            case CINEMA_FX_PRESET:
                return "Thêm quầng sáng đỏ CineStill 800T, vệt sáng cổ điển Light Leak, tách màu RGB Prism hoặc bộ đầy đủ";
            case CINEMA_FX_INTENSITY_PCT:
                return "Chỉnh độ mạnh yếu của hiệu ứng quang học phim nhựa (20%–100%)";
            case SHUTTER_SOUND_PROFILE:
                return "Chọn chất âm cơ học của Leica M6, Nikon F3 hay Polaroid SX-70 phát ra mỗi khi bấm chụp";
            case SHUTTER_SOUND_VOLUME_PCT:
                return "Điều chỉnh độ lớn âm thanh màn trập cơ học (10%–100%)";
            case GHOST_RADAR_INACTIVE_DAYS:
                return "Số ngày tối thiểu không có bài đăng mới để Radar xếp bạn bè vào danh sách Ngủ đông (7–180 ngày)";
            case PANIC_SHIELD_STYLE:
                return "Chọn màn khóa kính đen Obsidian, Máy tính ngụy trang bấm số thật hoặc màn khóa tối giản";
            case PANIC_SHAKE_TRIGGER:
                return "Theo dõi gia tốc kế chỉ khi mở Locket (0% hao pin nền) và bật màn che ngay khi lắc mạnh 2 nhịp";
            case PANIC_REQUIRE_BIOMETRIC:
                return "Yêu cầu xác thực vân tay, khuôn mặt hoặc mã PIN trước khi gỡ màn che Ẩn Nhanh";
            case SELFIE_FLASH_BRIGHTNESS_PCT:
                return "Độ sáng màn hình mục tiêu khi nháy đèn Selfie (60%–100%, giảm nhẹ để đỡ chói ban đêm)";
            case VIDEO_PLAYBACK_SPEED:
                return "Tốc độ phát được mã hóa thẳng vào video quay/tải lên qua Media3 (0.5× Slow-Mo tới 2.0× Time-Lapse)";
            case VIDEO_MUTE_EXPORT_AUDIO:
                return "Gỡ sạch rãnh âm thanh/micro khi xuất video để gửi video im lặng chuẩn sạch";
            case BURST_PHOTOBOOTH_LAYOUT:
                return "Kiểu bố cục tự động ghép khi chế độ chụp liên tiếp đủ 2 tấm (Polaroid) hoặc 4 tấm (Lưới/Dải phim)";
            case BURST_PHOTOBOOTH_THEME:
                return "Màu viền khung ảnh dùng khi tự ghép Photobooth trực tiếp từ camera";
            case UX_HIDE_QR_TOOLTIPS:
                return "Ẩn các bong bóng giới thiệu mã QR lặp đi lặp lại trên Trang chủ và Hồ sơ cho gọn mắt";
            case UX_USERNAME_SUGGESTIONS:
                return "Kích hoạt bộ gợi ý tên người dùng @username gốc của Locket trong phần hồ sơ";
            case UX_FESTIVE_HORSE_ICON:
                return "Mở khóa cờ biểu tượng lễ hội Năm Ngọ (Year of the Horse) trong bộ icon ứng dụng gốc";
            case TONE_TEMP_SHIFT:
                return "Tinh chỉnh cân bằng trắng lạnh (-50) sang ấm vàng (+50) trực tiếp trên khung ngắm, ảnh chụp & video";
            case TONE_CONTRAST_SHIFT:
                return "Chỉnh độ tương phản từ dịu mềm (-30) tới sắc nét đậm đà (+50) áp dụng trực tiếp";
            case TONE_SATURATION_SHIFT:
                return "Chỉnh độ tươi màu từ đen trắng (-100) đến rực rỡ (+50) áp dụng trực tiếp";
            case TONE_FADE_PCT:
                return "Nâng nhẹ vùng tối tạo chất ảnh phim nhựa mờ cổ điển (0–40%)";
            case TONE_LIVE_LUT_PREVIEW:
                return "Hiển thị trước tông màu 3D LUT .cube ngay trên khung ngắm camera (an toàn GPU Vulkan)";
            case TEXT_STATUS_THEME:
                return "Màu nền mặc định khi mở Studio tạo Locket chỉ có chữ";
            case TEXT_STATUS_STAMP_CLOCK:
                return "Hiển thị thêm khung giờ HH:mm gọn gàng ở góc trên thẻ Locket Chữ";
            case LENS_FX_MODE:
                return "Chọn hiệu ứng Fisheye 0.5×, Xóa phông Bokeh, Tilt-Shift, Máy phim 1 lần hoặc Cứu ngược sáng HDR";
            case LENS_FX_STRENGTH_PCT:
                return "Điều chỉnh mức độ cong mắt cá, bán kính xóa phông hoặc lực cứu sáng HDR (20–100%)";
            case REEL_MOTION_STYLE:
                return "Hiệu ứng chuyển động giữa các tấm ảnh khi xuất Video Slideshow MP4";
            case REEL_CLIP_DURATION_SEC:
                return "Tổng thời lượng tính bằng giây của video Slideshow xuất ra (3–8 giây)";
            case VIDEO_VOICE_FX_PRESET:
                return "Thay đổi cao độ giọng nói trong video quay/tải lên qua Media3 SonicAudioProcessor";
            case NOW_PLAYING_AUTO_SYNC:
                return "Tự động cập nhật tên bài hát & ca sĩ đang phát thật từ YouTube Music / Spotify vào thẻ Now Playing";
            case NOW_PLAYING_SYNC_BADGE:
                return "Tự động lấy bài hát thật đang phát hiển thị lên Nhãn Nhạc Mini in trên ảnh";
            case SCHEDULE_AUTO_COPY_CAPTION:
                return "Tự chép sẵn chú thích vào bộ nhớ tạm khi bấm vào thông báo lịch hẹn để dán ngay";
            case WIDGET_TAP_SHUFFLE:
                return "Bấm trực tiếp vào ảnh trên Widget màn hình chính để đổi sang kỷ niệm VIP/Yêu thích khác";
            case WIDGET_PRIVACY_BLUR:
                return "Làm mờ ảnh trên Widget để bảo mật khi đưa máy cho người khác (có thể bật nhanh từ ô Quick Settings)";
            case WIDGET_BLUR_STRENGTH:
                return "Độ mờ kính khi bật chế độ Làm mờ riêng tư cho Widget màn hình chính (20–100%)";
            case SWAP_FLASH_TO_GALLERY:
                return "Đổi biểu tượng và thao tác chạm nút Flash trên Camera thành nút chọn ảnh thư viện (cần khởi động lại 1 lần; nhấn giữ nút vẫn bật/tắt đèn pin liên tục)";
            case GALLERY_UPLOAD_AUTO_SHUTTER:
                return "Tự động mở màn hình xem trước & nhập chú thích ngay khi chọn xong ảnh từ thư viện (tắt đi để tự bấm nút chụp thủ công)";
            case BACKDROP_SURFACE_STYLE:
                return "Tùy chỉnh độ nổi và sắc ánh của thẻ, bảng điều hướng và bong bóng chat trên nền tối Compose 2.2.3+";
            case CUSTOM_FONT_SCALE_PCT:
                return "Phóng to hoặc thu gọn cỡ chữ toàn giao diện Locket Compose (85% gọn nhẹ đến 125% to rõ)";
            default:
                return option.subtitle;
        }
    }

    public static String presetLabel(LocketPatchOption option, LocketPatchOption.Preset preset) {
        if (preset == null) {
            return "";
        }
        if (isTurkish()) {
            return AuroraI18n.translateEnToTr(preset.label);
        }
        if (!isVietnamese() || option == null) {
            return AuroraI18n.localize(resolvedModeForLocket(), preset.label, null);
        }
        String v = preset.value;
        switch (option) {
            case HQ_IMAGE_SIZE_PX:
                if ("1020".equals(v)) return "1020 px (Gốc)";
                if ("1440".equals(v)) return "1440 px (Mặc định)";
                if ("1920".equals(v)) return "1920 px (Full HD)";
                if ("2160".equals(v)) return "2160 px (4K — nên để chất lượng <= 92%)";
                return preset.label;
            case HQ_IMAGE_QUALITY_PCT:
                if ("83".equals(v)) return "83% (Gốc)";
                if ("90".equals(v)) return "90% (An toàn cho 2160px / 4K)";
                if ("92".equals(v)) return "92% (Mặc định)";
                if ("95".equals(v)) return "95% (Cao — 1440px–1920px)";
                if ("100".equals(v)) return "100% (Tối đa — dễ lỗi trên 1440px)";
                return preset.label;
            case HQ_VIDEO_RESOLUTION_PX:
                if ("720".equals(v)) return "720p (Gốc)";
                if ("1080".equals(v)) return "1080p (Mặc định)";
                if ("1440".equals(v)) return "1440p (2K)";
                if ("2160".equals(v)) return "2160p (4K)";
                return preset.label;
            case HQ_MAX_RECORDING_SEC:
                if ("3".equals(v)) return "3 giây";
                if ("5".equals(v)) return "5 giây";
                if ("8".equals(v)) return "8 giây";
                if ("10".equals(v)) {
                    return preset.label.contains("2.2.3")
                            ? "10 giây (Tối đa trên 2.2.3+)"
                            : "10 giây (Gold gốc)";
                }
                if ("15".equals(v)) return "15 giây (Mặc định)";
                if ("30".equals(v)) return "30 giây";
                if ("60".equals(v)) return "60 giây";
                return preset.label;
            case CAPTIONS_MAX_LINES:
                if ("4".equals(v)) return "4 dòng (Gốc)";
                if ("8".equals(v)) return "8 dòng";
                if ("12".equals(v)) return "12 dòng (Mặc định)";
                if ("20".equals(v)) return "20 dòng";
                return preset.label;
            case CAPTIONS_MAX_MULTILINE_CHARS:
                if ("200".equals(v)) return "200 ký tự (Gốc)";
                if ("500".equals(v)) return "500 ký tự";
                if ("1000".equals(v)) return "1000 ký tự (Mặc định)";
                if ("2500".equals(v)) return "2500 ký tự";
                return preset.label;
            case CAPTIONS_MAX_SINGLE_LINE_CHARS:
                if ("36".equals(v)) return "36 ký tự (Gốc)";
                if ("120".equals(v)) return "120 ký tự";
                if ("240".equals(v)) return "240 ký tự (Mặc định)";
                if ("500".equals(v)) return "500 ký tự";
                return preset.label;
            case QUICK_REACTIONS_EMOJIS:
                if (preset.label.startsWith("Classic")) return "Cổ điển (❤️ 🔥 😂 😭 💀)";
                if (preset.label.startsWith("Warm")) return "Ấm áp (❤️ 🥰 ✨ 🔥 😂)";
                if (preset.label.startsWith("Hype")) return "Cháy phố (🔥 💀 😭 💯 🫶)";
                return preset.label;
            case GRID_STYLE:
                if ("thirds".equals(v)) return "Quy tắc 1/3 (3×3)";
                if ("grid4".equals(v)) return "Lưới 4×4";
                if ("golden".equals(v)) return "Tỷ lệ vàng (φ)";
                if ("crosshair".equals(v)) return "Tâm chữ thập";
                return preset.label;
            case GRID_OPACITY_PCT:
                if ("25".equals(v)) return "25% (Mảnh nhẹ)";
                if ("40".equals(v)) return "40% (Mặc định)";
                if ("60".equals(v)) return "60% (Rõ nét)";
                return preset.label;
            case ZOOM_TAP_STOPS_LIST:
                if ("0.5, 1, 2, 3".equals(v)) return "0.5× · 1× · 2× · 3× (Mặc định)";
                if ("1, 2, 3".equals(v)) return "1× · 2× · 3× (Bỏ góc siêu rộng)";
                return preset.label;
            case WIDGET_REFRESH_MINUTES:
                if ("0".equals(v)) return "Chỉ thủ công (0 phút)";
                if ("5".equals(v)) return "5 phút (Báo thức)";
                if ("8".equals(v)) return "8 phút (Mặc định gốc)";
                if ("15".equals(v)) return "15 phút (Mặc định)";
                if ("30".equals(v)) return "30 phút";
                if ("60".equals(v)) return "60 phút";
                return preset.label;
            case VOLUME_KEY_ACTION:
                if ("zoom_stops".equals(v)) return "Zoom theo mức (tùy chỉnh)";
                if ("zoom_smooth".equals(v)) return "Zoom mượt (±0.5×)";
                if ("shutter".equals(v)) return "Nút chụp gốc";
                if ("system".equals(v)) return "Âm lượng hệ thống";
                return preset.label;
            case CAMERA_SELF_TIMER_SEC:
                if ("0".equals(v)) return "Tắt (0 giây)";
                return v + " giây";
            case CAMERA_FILTER_PRESET:
                if ("none".equals(v)) return "Gốc (Tắt bộ lọc)";
                if ("ios_vivid".equals(v)) return "iOS Sống động (Vivid)";
                if ("fuji_classic".equals(v)) return "Fuji Classic (Màu phim Nhật)";
                if ("golden_hour".equals(v)) return "Hoàng hôn ấm (Golden Hour)";
                if ("cool_tokyo".equals(v)) return "Cool Tokyo (Xanh điện ảnh)";
                if ("bw_noir".equals(v)) return "Đen trắng Noir (Tương phản cao)";
                if ("pastel_dream".equals(v)) return "Pastel Dream (Mộng mơ)";
                if ("kodak_90s".equals(v)) return "Kodak 90s (Dazz Cam)";
                if ("moody_night".equals(v)) return "Moody Night (Trầm lạnh)";
                if ("peach_glow".equals(v)) return "Peach Glow (Hồng đào tôn da)";
                if ("cpm35".equals(v)) return "CPM35 Film (Dazz Cam vàng ấm)";
                if ("d_classic".equals(v)) return "D Classic (Tương phản hoài cổ)";
                if ("grd_r".equals(v)) return "GRD R (Ricoh GR sắc nét)";
                if ("soft_pink".equals(v)) return "Hồng Pastel (Ngọt kiểu Hàn/iOS)";
                if ("cine_teal".equals(v)) return "CineTeal (Điện ảnh xanh cam)";
                if ("disposable".equals(v)) return "Disposable 98 (Máy phim dùng 1 lần)";
                return preset.label;
            case DATE_STAMP_STYLE:
                if ("film_yy_mm_dd".equals(v)) return "Máy phim '26 12 06 (Mặc định)";
                if ("film_dd_mm_yy".equals(v)) return "Máy phim 06.12.26";
                if ("film_datetime".equals(v)) return "Đầy đủ '26 12 06  20:30";
                if ("minimal_white".equals(v)) return "Trắng tối giản 2026.12.06";
                return preset.label;
            case NO_CROP_FIT_STYLE:
                if ("blur_fit".equals(v)) return "Nền mờ Gaussian (Mặc định)";
                if ("polaroid_white".equals(v)) return "Khung Polaroid trắng cổ điển";
                if ("polaroid_black".equals(v)) return "Khung tối phòng phim (Đen)";
                if ("polaroid_date".equals(v)) return "Khung Polaroid trắng + Ngày tự động";
                if ("cinema_matte".equals(v)) return "Khung điện ảnh Cinema Matte";
                return preset.label;
            case APP_LOCK_SCOPE:
                if ("both".equals(v)) return "Ứng dụng & Chat (Mặc định)";
                if ("app".equals(v)) return "Chỉ khóa ứng dụng";
                if ("chat".equals(v)) return "Chỉ khóa Chat";
                return preset.label;
            case APP_LOCK_TIMEOUT_SEC:
                if ("0".equals(v)) return "Ngay lập tức (0 giây)";
                if ("30".equals(v)) return "30 giây";
                if ("60".equals(v)) return "1 phút (Mặc định)";
                if ("300".equals(v)) return "5 phút";
                if ("900".equals(v)) return "15 phút";
                return preset.label;
            case DEFAULT_START_TAB_TARGET:
                if ("camera".equals(v)) return "Camera (Gốc)";
                if ("history".equals(v)) return "Bảng tin Lịch sử";
                if ("chat".equals(v)) return "Tin nhắn (Chat)";
                return preset.label;
            case SELFIE_FLASH_TONE:
                if ("white".equals(v)) return "Trắng tinh khiết (#FFFFFF)";
                if ("warm".equals(v)) return "Softbox ấm (#FFF3DC)";
                if ("rose".equals(v)) return "Ánh hồng nhẹ (#FFE6EE)";
                if ("gold".equals(v)) return "Hoàng hôn vàng (#FFE0B2)";
                if ("peach_glow".equals(v)) return "Đào dịu Peach Glow (#FFD4C4)";
                if ("lavender".equals(v)) return "Tím Oải Hương (#E8D6FF)";
                if ("cyber_cyan".equals(v)) return "Cyber Cyan (#C4F7FF)";
                if ("neon_pink".equals(v)) return "Hồng Neon (#FFB8DE)";
                if ("sunset_coral".equals(v)) return "San Hô Hoàng Hôn (#FFCAB8)";
                if ("mint_studio".equals(v)) return "Bạc Hà Mint Studio (#C8FFE8)";
                if ("ice_blue".equals(v)) return "Xanh Băng Ice Blue (#D4ECFF)";
                if ("crimson_noir".equals(v)) return "Đỏ Rượu Crimson Noir (#FF9CAE)";
                if ("custom".equals(v)) return "Màu #HEX tùy chỉnh (Studio RGB)";
                return preset.label;
            case SELFIE_FLASH_BRIGHTNESS_PCT:
                if ("60".equals(v)) return "60% (Dịu mắt ban đêm)";
                if ("80".equals(v)) return "80% (Cân bằng)";
                if ("90".equals(v)) return "90% (Sáng rõ)";
                if ("100".equals(v)) return "100% (Tối đa — Mặc định)";
                return preset.label;
            case SELFIE_FLASH_SETTLE_MS:
                if ("200".equals(v)) return "200 ms (Gốc — nhanh nhất)";
                if ("350".equals(v)) return "350 ms (Nhanh)";
                if ("500".equals(v)) return "500 ms (Mặc định — cân bằng)";
                if ("700".equals(v)) return "700 ms (OLED chậm / thiếu sáng)";
                return preset.label;
            case TORCH_HOLD_DELAY_MS:
                if ("250".equals(v)) return "250 ms (Nhanh)";
                if ("350".equals(v)) return "350 ms (Mặc định)";
                if ("500".equals(v)) return "500 ms (Tiêu chuẩn)";
                if ("750".equals(v)) return "750 ms (Giữ lâu)";
                return preset.label;
            case CHAT_EXPORT_FORMAT:
                if ("txt".equals(v)) return "Văn bản dễ đọc (.txt)";
                if ("json".equals(v)) return "Dữ liệu JSON (.json)";
                return preset.label;
            case VIDEO_AUTOPLAY_MODE:
                if ("always".equals(v)) return "Luôn tự phát (Gốc)";
                if ("wifi_only".equals(v)) return "Chỉ tự phát qua Wi-Fi";
                if ("off".equals(v)) return "Chạm để phát (Tiết kiệm tối đa)";
                return preset.label;
            case CAMERA_JPEG_QUALITY_PCT:
                if ("75".equals(v)) return "75% (Nhanh nhất / nhẹ nhất)";
                if ("85".equals(v)) return "85% (Mặc định — cân bằng)";
                if ("92".equals(v)) return "92% (Chất lượng cao)";
                if ("100".equals(v)) return "100% (Tối đa)";
                return preset.label;
            case AUTO_SAVE_SENT_SCOPE:
                if ("all".equals(v)) return "Ảnh & Video (Mặc định)";
                if ("photos".equals(v)) return "Chỉ lưu ảnh";
                if ("videos".equals(v)) return "Chỉ lưu video";
                return preset.label;
            case HQ_VIDEO_BITRATE_KBPS:
                if ("0".equals(v)) return "Tự động (Thích ứng dung lượng)";
                if ("600".equals(v)) return "600 kbps (Siêu nhẹ / clip 60s)";
                if ("1000".equals(v)) return "1000 kbps (Cân bằng)";
                if ("1500".equals(v)) return "1500 kbps (Sắc nét)";
                if ("2500".equals(v)) return "2500 kbps (Chất lượng cao)";
                if ("4000".equals(v)) return "4000 kbps (Siêu nét Ultra)";
                return preset.label;
            case CAMERA_FILTER_INTENSITY_PCT:
                if ("25".equals(v)) return "25% (Nhẹ nhàng)";
                if ("50".equals(v)) return "50% (Cân bằng)";
                if ("75".equals(v)) return "75% (Rõ nét)";
                if ("100".equals(v)) return "100% (Toàn phần — Mặc định)";
                return preset.label;
            case CAMERA_FILM_EFFECT:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("vignette".equals(v)) return "Viền tối phòng phim (Vignette)";
                if ("grain".equals(v)) return "Nhiễu hạt phim 35mm";
                if ("analog".equals(v)) return "Analog đầy đủ (Hạt phim + Viền tối)";
                return preset.label;
            case DATE_STAMP_POSITION:
                if ("bottom_right".equals(v)) return "Góc dưới bên phải (Mặc định)";
                if ("bottom_left".equals(v)) return "Góc dưới bên trái";
                if ("top_right".equals(v)) return "Góc trên bên phải";
                if ("top_left".equals(v)) return "Góc trên bên trái";
                return preset.label;
            case DATE_STAMP_COLOR:
                if ("amber".equals(v)) return "Cam hổ phách cổ điển (Mặc định)";
                if ("gold".equals(v)) return "Vàng ánh kim (Gold)";
                if ("white".equals(v)) return "Trắng tối giản sắc nét";
                if ("red".equals(v)) return "Đỏ máy phim cổ điển";
                if ("cyan".equals(v)) return "Xanh Neon Cyan";
                return preset.label;
            case NOTIF_PRIVACY_MODE:
                if ("lockscreen".equals(v)) return "Chỉ ẩn ngoài màn hình khóa (Mặc định)";
                if ("always".equals(v)) return "Luôn ẩn nội dung cả khi mở máy (Stealth)";
                return preset.label;
            case NOTIF_PRIVACY_TEXT:
                if ("generic".equals(v)) return "Bạn có hoạt động mới (Mặc định)";
                if ("minimal".equals(v)) return "Thông báo mới";
                if ("dots".equals(v)) return "• • •";
                return preset.label;
            case DISPLAY_REFRESH_MODE:
                if ("max".equals(v)) return "Tối đa phần cứng (120Hz / 144Hz)";
                if ("hz90".equals(v)) return "Cân bằng (Giới hạn 90Hz)";
                if ("hz60".equals(v)) return "Tiết kiệm pin (Giới hạn 60Hz)";
                return preset.label;
            case BACKDROP_THEME_PRESET:
                if ("amoled_black".equals(v)) return "Đen tuyền AMOLED (#000000)";
                if ("midnight_navy".equals(v)) return "Xanh đêm Midnight (#070D19)";
                if ("obsidian_gray".equals(v)) return "Xám Obsidian (#111216)";
                if ("rose_noir".equals(v)) return "Hồng tối Rose Noir (#170910)";
                if ("emerald_night".equals(v)) return "Ngọc lục bảo tối (#07140E)";
                if ("warm_espresso".equals(v)) return "Nâu Espresso ấm (#160F0A)";
                if ("royal_indigo".equals(v)) return "Tím chàm Royal Indigo (#0E0A1D)";
                if ("cyber_violet".equals(v)) return "Tím Cyber Violet (#120822)";
                if ("cherry_velvet".equals(v)) return "Nhung đỏ Cherry Velvet (#1A080D)";
                if ("deep_teal".equals(v)) return "Xanh biển sâu Deep Teal (#061518)";
                if ("custom_hex".equals(v)) return "Mã màu tùy chỉnh (#RRGGBB)";
                return preset.label;
            case BACKDROP_SURFACE_STYLE:
                if ("auto".equals(v)) return "Tự động hài hòa (Mặc định)";
                if ("flat_oled".equals(v)) return "Phẳng đen sâu OLED";
                if ("accent_tinted".equals(v)) return "Ánh màu điểm nhấn (Accent Tint)";
                if ("frosted_glass".equals(v)) return "Kính mờ tối (Frosted Glass)";
                if ("high_contrast".equals(v)) return "Tương phản cao dễ đọc";
                return preset.label;
            case SPOOF_WEATHER_TEMP_C:
                if ("-5".equals(v)) return "-5 °C (Tuyết rơi đóng băng)";
                if ("0".equals(v)) return "0 °C (Mùa đông)";
                if ("16".equals(v)) return "16 °C (Se lạnh Đà Lạt)";
                if ("22".equals(v)) return "22 °C (Mát mẻ — Mặc định)";
                if ("28".equals(v)) return "28 °C (Ấm áp)";
                if ("36".equals(v)) return "36 °C (Nắng hè rực rỡ)";
                return preset.label;
            case SPOOF_WEATHER_CONDITION:
                if ("Clear".equals(v)) return "Trời quang (Mặc định)";
                if ("PartlyCloudy".equals(v)) return "Ít mây";
                if ("Cloudy".equals(v)) return "Nhiều mây";
                if ("Rain".equals(v)) return "Mưa";
                if ("HeavyRain".equals(v)) return "Mưa lớn";
                if ("Thunderstorms".equals(v)) return "Mưa giông sấm sét";
                if ("Snow".equals(v)) return "Tuyết rơi";
                if ("HeavySnow".equals(v)) return "Bão tuyết lớn";
                if ("Foggy".equals(v)) return "Sương mù";
                return preset.label;
            case CAMERA_EXPOSURE_EV_TENTHS:
                if ("-20".equals(v)) return "-2.0 EV (Tối điện ảnh)";
                if ("-10".equals(v)) return "-1.0 EV (Giảm sáng)";
                if ("-5".equals(v)) return "-0.5 EV (Hơi tối)";
                if ("0".equals(v)) return "0.0 EV (Tự động — Mặc định)";
                if ("5".equals(v)) return "+0.5 EV (Sáng nhẹ)";
                if ("10".equals(v)) return "+1.0 EV (Sáng rõ)";
                if ("15".equals(v)) return "+1.5 EV (Rất sáng)";
                if ("20".equals(v)) return "+2.0 EV (Sáng tối đa)";
                return preset.label;
            case FRONT_CAMERA_FILTER_PRESET:
                if ("same".equals(v)) return "Giống bộ lọc chính (Mặc định)";
                if ("none".equals(v)) return "Ảnh gốc (Tắt lọc trên Selfie)";
                if ("ios_vivid".equals(v)) return "iOS Sống động";
                if ("golden_hour".equals(v)) return "Hoàng hôn ấm";
                if ("bw_noir".equals(v)) return "Đen trắng Noir";
                if ("soft_pink".equals(v)) return "Hồng Pastel";
                return preset.label;
            case PRO_MIST_BLOOM:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("mist_1_8".equals(v)) return "Pro-Mist 1/8 (Ánh mờ nhẹ)";
                if ("mist_1_4".equals(v)) return "Pro-Mist 1/4 (Mơ màng)";
                if ("mist_1_2".equals(v)) return "Pro-Mist 1/2 (Quầng sáng điện ảnh)";
                return preset.label;
            case ARCHIVAL_CAMERA_FRAME:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("leica_white".equals(v)) return "Khung Leica Trắng cổ điển";
                if ("leica_black".equals(v)) return "Khung Leica Đen phòng tối";
                if ("film_35mm".equals(v)) return "Cuộn phim 35mm Kodak Portra";
                return preset.label;
            case LUT_3D_PRESET:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("kodak_2383".equals(v)) return "Kodak 2383 Điện ảnh (Teal-Orange)";
                if ("fuji_eterna".equals(v)) return "Fuji Eterna Phim nhựa";
                if ("tokyo_neon".equals(v)) return "Tokyo Đêm Neon";
                if ("pastel_dream".equals(v)) return "Pastel Mơ Màng";
                if ("custom_cube".equals(v)) return "File .cube tùy chỉnh đã nhập";
                return preset.label;
            case LUT_3D_INTENSITY_PCT:
                if ("25".equals(v)) return "25% (Nhẹ nhàng)";
                if ("50".equals(v)) return "50% (Cân bằng)";
                if ("75".equals(v)) return "75% (Đậm đà)";
                if ("85".equals(v)) return "85% (Điện ảnh — Mặc định)";
                if ("100".equals(v)) return "100% (Toàn phần LUT)";
                return preset.label;
            case PHOTO_SIGNATURE_STYLE:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("minimal_mono".equals(v)) return "Tối giản chữ mảnh (Minimal Mono)";
                if ("leica_pill".equals(v)) return "Nhãn chấm đỏ Leica Pill";
                if ("film_script".equals(v)) return "Chữ ký nghiêng nghệ thuật";
                return preset.label;
            case PHOTO_SIGNATURE_POSITION:
                if ("top_left".equals(v)) return "Góc trên bên trái (Mặc định)";
                if ("top_right".equals(v)) return "Góc trên bên phải";
                if ("bottom_left".equals(v)) return "Góc dưới bên trái (Trên tin nhắn)";
                return preset.label;
            case DRAFTS_MAX_ITEMS:
                if ("15".equals(v)) return "15 bản nháp";
                if ("30".equals(v)) return "30 bản nháp (Mặc định)";
                if ("50".equals(v)) return "50 bản nháp";
                if ("80".equals(v)) return "80 bản nháp";
                return preset.label;
            case EDITOR_MOSAIC_BLOCK_PX:
                if ("16".equals(v)) return "16 px (Mịn)";
                if ("24".equals(v)) return "24 px (Mặc định)";
                if ("36".equals(v)) return "36 px (Che kín mạnh)";
                return preset.label;
            case STREAK_GUARD_HOUR:
                if ("22".equals(v)) return "22:00 (Mặc định)";
                return preset.label;
            case VIP_WIDGET_MODE:
                if ("off".equals(v)) return "Tắt (Hiển thị bảng tin gốc)";
                if ("vip_latest".equals(v)) return "Chỉ hiện ảnh VIP mới nhất";
                if ("vip_slideshow".equals(v)) return "Slideshow xoay vòng ảnh VIP";
                if ("favorites_slideshow".equals(v)) return "Slideshow Album Yêu Thích ★";
                return preset.label;
            case VIP_WIDGET_FRAME:
                if ("none".equals(v)) return "Không khung (Sạch tinh)";
                if ("gold_glow".equals(v)) return "Viền Vàng Gold phát sáng";
                if ("neon_cyber".equals(v)) return "Viền Neon Cyber";
                if ("polaroid".equals(v)) return "Khung Polaroid VIP cổ điển";
                return preset.label;
            case SHAKE_GESTURE_ACTION:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("shutter".equals(v)) return "Chụp ảnh ngay lập tức";
                if ("next_filter".equals(v)) return "Chuyển bộ lọc màu kế tiếp";
                if ("brightness_boost".equals(v)) return "Bật/tắt đèn tăng sáng selfie";
                return preset.label;
            case SHAKE_SENSITIVITY:
                if ("light".equals(v)) return "Nhẹ (Dễ kích hoạt)";
                if ("medium".equals(v)) return "Vừa (Mặc định)";
                if ("strong".equals(v)) return "Mạnh (Chống chạm nhầm)";
                return preset.label;
            case CUSTOM_FONT_PRESET:
                if ("system".equals(v)) return "Mặc định gốc Locket (Tắt)";
                if ("serif".equals(v)) return "Chữ có chân thanh lịch (Serif)";
                if ("monospace".equals(v)) return "Chữ lập trình (Monospace)";
                if ("sans_condensed".equals(v)) return "Chữ thanh mảnh gọn (Condensed)";
                if ("casual".equals(v)) return "Chữ bo tròn thân thiện (Casual)";
                if ("sans_thin".equals(v)) return "Chữ mảnh tạp chí (Editorial)";
                if ("cursive".equals(v)) return "Chữ viết tay mềm mại (Cursive)";
                if ("sans_light".equals(v)) return "Chữ hiện đại nhẹ (Modern Light)";
                if ("sans_black".equals(v)) return "Chữ tiêu đề đậm nét (Display)";
                if ("custom_file".equals(v)) return "File phông .TTF/.OTF tự nạp";
                return preset.label;
            case CUSTOM_FONT_SCALE_PCT:
                if ("85".equals(v)) return "85% (Gọn nhỏ)";
                if ("92".equals(v)) return "92% (Hơi nhỏ)";
                if ("100".equals(v)) return "100% (Mặc định)";
                if ("108".equals(v)) return "108% (Thoải mái)";
                if ("115".equals(v)) return "115% (To rõ)";
                if ("125".equals(v)) return "125% (Cực to dễ đọc)";
                return preset.label;
            case GOLD_ACCENT_COLOR:
                if ("#FFD871".equals(v)) return "Vàng Locket chuẩn (#FFD871)";
                if ("#FF2D65".equals(v)) return "Hồng Neon (#FF2D65)";
                if ("#19F1FF".equals(v)) return "Xanh Cyber (#19F1FF)";
                if ("#88FF6A".equals(v)) return "Xanh Chanh Neon (#88FF6A)";
                if ("#EAAAFF".equals(v)) return "Tím Lavender (#EAAAFF)";
                if ("#FFB800".equals(v)) return "Vàng Hổ Phách (#FFB800)";
                if ("#FFFFFF".equals(v)) return "Trắng Ngọc (#FFFFFF)";
                if ("#000000".equals(v)) return "Đen Obsidian (#000000)";
                if ("#FF7EB6".equals(v)) return "Hồng Sakura (#FF7EB6)";
                if ("#A855F7".equals(v)) return "Tím Điện Quang (#A855F7)";
                if ("#34D399".equals(v)) return "Bạc Hà Aurora (#34D399)";
                if ("#FF6B4A".equals(v)) return "San Hô Hoàng Hôn (#FF6B4A)";
                return preset.label;
            case DUAL_CAM_CORNER:
                if ("top_left".equals(v)) return "Góc trên bên trái (Mặc định)";
                if ("top_right".equals(v)) return "Góc trên bên phải";
                if ("bottom_left".equals(v)) return "Góc dưới bên trái";
                if ("bottom_right".equals(v)) return "Góc dưới bên phải";
                return preset.label;
            case DUAL_CAM_BORDER_STYLE:
                if ("gold_glow".equals(v)) return "Viền Gold / Điểm nhấn phát sáng";
                if ("white".equals(v)) return "Viền Trắng BeReal cổ điển";
                if ("polaroid".equals(v)) return "Khung Polaroid mini";
                if ("dark".equals(v)) return "Viền đen mờ tối giản";
                return preset.label;
            case STORY_CARD_THEME:
                if ("frosted_glass".equals(v)) return "Kính mờ Frosted Glass (Mặc định)";
                if ("amoled_midnight".equals(v)) return "AMOLED Đêm sang trọng";
                if ("polaroid_story".equals(v)) return "Polaroid Story cổ điển";
                if ("leica_editorial".equals(v)) return "Tạp chí Leica Editorial";
                if ("neon_accent".equals(v)) return "Neon Điểm nhấn nổi bật";
                return preset.label;
            case ZODIAC_OVERRIDE_SIGN:
                if ("auto".equals(v)) return "Tự động (Theo mùa hiện tại)";
                if ("aries".equals(v)) return "Bạch Dương ♈ (21/3 – 19/4)";
                if ("taurus".equals(v)) return "Kim Ngưu ♉ (20/4 – 20/5)";
                if ("gemini".equals(v)) return "Song Tử ♊ (21/5 – 20/6)";
                if ("cancer".equals(v)) return "Cự Giải ♋ (21/6 – 22/7)";
                if ("leo".equals(v)) return "Sư Tử ♌ (23/7 – 22/8)";
                if ("virgo".equals(v)) return "Xử Nữ ♍ (23/8 – 22/9)";
                if ("libra".equals(v)) return "Thiên Bình ♎ (23/9 – 22/10)";
                if ("scorpio".equals(v)) return "Bọ Cạp ♏ (23/10 – 21/11)";
                if ("sagittarius".equals(v)) return "Nhân Mã ♐ (22/11 – 21/12)";
                if ("capricorn".equals(v)) return "Ma Kết ♑ (22/12 – 19/1)";
                if ("aquarius".equals(v)) return "Bảo Bình ♒ (20/1 – 18/2)";
                if ("pisces".equals(v)) return "Song Ngư ♓ (19/2 – 20/3)";
                return preset.label;
            case JOURNAL_CACHED_MONTHS:
                if ("12".equals(v)) return "12 tháng (1 năm)";
                if ("24".equals(v)) return "24 tháng (2 năm)";
                if ("36".equals(v)) return "36 tháng (3 năm — Mặc định)";
                if ("60".equals(v)) return "60 tháng (5 năm)";
                return preset.label;
            case CLIENT_MAX_FRIENDS_CAP:
                if ("20".equals(v)) return "20 bạn (Gốc)";
                if ("50".equals(v)) return "50 bạn (Mặc định)";
                return v + " bạn";
            case BADGE_POSITION:
                if ("top_right".equals(v)) return "Góc trên bên phải (Mặc định)";
                if ("top_left".equals(v)) return "Góc trên bên trái";
                if ("bottom_left".equals(v)) return "Góc dưới bên trái";
                if ("bottom_right".equals(v)) return "Góc dưới bên phải";
                return preset.label;
            case HALF_FRAME_STYLE:
                if ("kodak_sprocket".equals(v)) return "Cuộn phim Kodak 35mm (Mặc định)";
                if ("classic_black".equals(v)) return "Viền đen phim cổ điển";
                if ("minimal_white".equals(v)) return "Viền trắng triển lãm tối giản";
                return preset.label;
            case CINEMA_FX_PRESET:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("halation_800t".equals(v)) return "CineStill 800T Quầng đỏ Halation";
                if ("light_leak_warm".equals(v)) return "Vệt lọt sáng cổ điển Light Leak";
                if ("rgb_prism".equals(v)) return "Tách sắc RGB Prism viền ảnh";
                if ("cinestill_pack".equals(v)) return "CineStill Đầy đủ (Halation + Light Leak)";
                return preset.label;
            case CINEMA_FX_INTENSITY_PCT:
                if ("35".equals(v)) return "35% (Nhẹ nhàng)";
                if ("70".equals(v)) return "70% (Cân bằng — Mặc định)";
                if ("100".equals(v)) return "100% (Đậm điện ảnh)";
                return preset.label;
            case SHUTTER_SOUND_PROFILE:
                if ("leica_m6".equals(v)) return "Leica M6 (Màn trập vải êm gọn)";
                if ("nikon_f3".equals(v)) return "Nikon F3 (Gương lật SLR đanh thép)";
                if ("polaroid_sx70".equals(v)) return "Polaroid SX-70 (Cò chụp + Mô-tơ đẩy phim)";
                if ("off".equals(v)) return "Tắt âm (Im lặng)";
                return preset.label;
            case SHUTTER_SOUND_VOLUME_PCT:
                if ("40".equals(v)) return "40% (Nhẹ)";
                if ("75".equals(v)) return "75% (Mặc định)";
                if ("100".equals(v)) return "100% (Tối đa)";
                return preset.label;
            case GHOST_RADAR_INACTIVE_DAYS:
                if ("14".equals(v)) return "14 ngày";
                if ("30".equals(v)) return "30 ngày (Mặc định)";
                if ("60".equals(v)) return "60 ngày";
                if ("90".equals(v)) return "90 ngày";
                return preset.label;
            case PANIC_SHIELD_STYLE:
                if ("frosted_black".equals(v)) return "Màn khóa đen Obsidian (Mặc định)";
                if ("decoy_calculator".equals(v)) return "Máy tính ngụy trang (Giữ '=' mở khóa)";
                if ("minimal_lock".equals(v)) return "Màn khóa tối giản";
                return preset.label;
            case ZOOM_PICKER_STOPS:
                if ("0.5, 1, 2, 3, 5".equals(v)) return "0.5× · 1× · 2× · 3× · 5× (Mặc định)";
                if ("0.5, 1, 2, 3".equals(v)) return "0.5× · 1× · 2× · 3×";
                if ("1, 2, 3, 5".equals(v)) return "1× · 2× · 3× · 5×";
                return preset.label;
            case OPTICAL_TORCH_STRENGTH_PCT:
                if ("25".equals(v)) return "25% (Trợ sáng nhẹ)";
                if ("50".equals(v)) return "50% (Cân bằng)";
                if ("75".equals(v)) return "75% (Sáng rõ)";
                if ("100".equals(v)) return "100% (Tối đa — Mặc định)";
                return preset.label;
            case DUAL_CAM_PIP_SCALE_PCT:
                if ("24".equals(v)) return "24% (Gọn nhỏ)";
                if ("30".equals(v)) return "30% (Chuẩn BeReal — Mặc định)";
                if ("36".equals(v)) return "36% (Lớn rõ)";
                return preset.label;
            case GROUPS_USER_LIMIT_CAP:
                if ("20".equals(v)) return "20 thành viên";
                if ("30".equals(v)) return "30 thành viên (Mặc định)";
                if ("50".equals(v)) return "50 thành viên";
                if ("100".equals(v)) return "100 thành viên";
                return preset.label;
            case MUSIC_SPOOF_PROVIDER:
                if ("spotify".equals(v)) return "Spotify (Xanh lá)";
                if ("apple_music".equals(v)) return "Apple Music (Đỏ hồng)";
                if ("youtube_music".equals(v)) return "YouTube Music (Đỏ)";
                return preset.label;
            case VIDEO_PLAYBACK_SPEED:
                if ("0.5".equals(v)) return "0.5× (Quay chậm Slow-Mo điện ảnh)";
                if ("0.75".equals(v)) return "0.75× (Chậm nhẹ mượt mà)";
                if ("1.0".equals(v)) return "1.0× (Bình thường — Mặc định)";
                if ("1.5".equals(v)) return "1.5× (Tua nhanh vừa)";
                if ("2.0".equals(v)) return "2.0× (Tua nhanh Time-Lapse)";
                return preset.label;
            case BURST_PHOTOBOOTH_LAYOUT:
                if ("grid_2x2".equals(v)) return "Lưới 2×2 (Chụp 4 tấm — Mặc định)";
                if ("strip_4".equals(v)) return "Dải phim 4 ảnh (Chụp 4 tấm)";
                if ("polaroid_duo".equals(v)) return "Polaroid Đôi (Chụp 2 tấm)";
                return preset.label;
            case BURST_PHOTOBOOTH_THEME:
                if ("white".equals(v)) return "Trắng Cổ điển (Mặc định)";
                if ("black".equals(v)) return "Đen Phòng tối";
                if ("cream".equals(v)) return "Kem Phim nhựa";
                if ("pink".equals(v)) return "Hồng Pastel";
                return preset.label;
            case TONE_TEMP_SHIFT:
                if ("-25".equals(v)) return "-25 (Lạnh xanh)";
                if ("0".equals(v)) return "0 (Trung tính — Mặc định)";
                if ("20".equals(v)) return "+20 (Ấm nắng)";
                if ("40".equals(v)) return "+40 (Hoàng hôn)";
                return preset.label;
            case TONE_CONTRAST_SHIFT:
                if ("-15".equals(v)) return "-15 (Dịu nhẹ)";
                if ("0".equals(v)) return "0 (Trung tính — Mặc định)";
                if ("15".equals(v)) return "+15 (Sắc nét)";
                if ("30".equals(v)) return "+30 (Kịch tính)";
                return preset.label;
            case TONE_SATURATION_SHIFT:
                if ("-100".equals(v)) return "-100 (Đen trắng)";
                if ("-20".equals(v)) return "-20 (Phim trầm)";
                if ("0".equals(v)) return "0 (Trung tính — Mặc định)";
                if ("25".equals(v)) return "+25 (Rực rỡ)";
                return preset.label;
            case TONE_FADE_PCT:
                if ("0".equals(v)) return "0% (Tắt — Mặc định)";
                if ("15".equals(v)) return "15% (Mờ phim nhẹ)";
                if ("30".equals(v)) return "30% (Phim cổ điển)";
                return preset.label;
            case TEXT_STATUS_THEME:
                if ("midnight_gold".equals(v)) return "Đêm Vàng Gold (Mặc định)";
                if ("ios_note".equals(v)) return "Giấy Ghi Chú iOS";
                if ("aurora".equals(v)) return "Cực Quang Aurora";
                if ("frosted_obsidian".equals(v)) return "Kính Mờ Obsidian";
                if ("sunset_peach".equals(v)) return "Hoàng Hôn Đào";
                if ("matcha_cream".equals(v)) return "Kem Matcha";
                if ("cyber_neon".equals(v)) return "Đêm Cyber Neon";
                if ("minimal_snow".equals(v)) return "Tuyết Tối Giản";
                return preset.label;
            case LENS_FX_MODE:
                if ("off".equals(v)) return "Tắt (Mặc định)";
                if ("fisheye".equals(v)) return "Ống kính Mắt cá 0.5× Fisheye";
                if ("portrait_bokeh".equals(v)) return "Xóa phông Chân dung Bokeh";
                if ("tilt_shift".equals(v)) return "Thu nhỏ Mô hình Tilt-Shift";
                if ("disposable_lens".equals(v)) return "Ống kính Máy phim 1 lần";
                if ("backlight_hdr".equals(v)) return "Cứu ngược sáng Auto-HDR";
                return preset.label;
            case LENS_FX_STRENGTH_PCT:
                if ("40".equals(v)) return "40% (Nhẹ nhàng)";
                if ("75".equals(v)) return "75% (Cân bằng — Mặc định)";
                if ("100".equals(v)) return "100% (Tối đa)";
                return preset.label;
            case REEL_MOTION_STYLE:
                if ("ken_burns".equals(v)) return "Zoom Ken Burns (Mặc định)";
                if ("crossfade".equals(v)) return "Chuyển mờ êm ái";
                if ("polaroid_flip".equals(v)) return "Lật khung Polaroid";
                if ("film_flash".equals(v)) return "Chớp sáng phim nhựa";
                return preset.label;
            case REEL_CLIP_DURATION_SEC:
                if ("3".equals(v)) return "3 giây (Nhanh gọn)";
                if ("5".equals(v)) return "5 giây (Mặc định)";
                if ("8".equals(v)) return "8 giây (Điện ảnh)";
                return preset.label;
            case VIDEO_VOICE_FX_PRESET:
                if ("off".equals(v)) return "Tắt — Giọng gốc (Mặc định)";
                if ("chipmunk".equals(v)) return "Giọng Sóc chuột (1.45×)";
                if ("deep_bass".equals(v)) return "Giọng Trầm ấm (0.70×)";
                if ("helium".equals(v)) return "Giọng Khí Heli (1.72×)";
                if ("nightcore".equals(v)) return "Giọng Nightcore (1.24×)";
                return preset.label;
            case WIDGET_BLUR_STRENGTH:
                if ("40".equals(v)) return "40% (Kính mờ nhẹ)";
                if ("70".equals(v)) return "70% (Cân bằng — Mặc định)";
                if ("100".equals(v)) return "100% (Che kín tối đa)";
                return preset.label;
            default:
                return preset.label;
        }
    }

    public static String unitLabel(String rawUnit) {
        if (rawUnit == null || rawUnit.isEmpty()) {
            return "";
        }
        if (isTurkish()) {
            switch (rawUnit) {
                case "s": return "sn";
                case "min": return "dk";
                case "h": return "sa";
                case "lines": return "satır";
                case "chars": return "karakter";
                case "mo": return "ay";
                case "d": return "gün";
                default: return rawUnit;
            }
        }
        if (!isVietnamese()) {
            return rawUnit;
        }
        switch (rawUnit) {
            case "s":
                return "giây";
            case "min":
                return "phút";
            case "h":
                return "giờ";
            case "lines":
                return "dòng";
            case "chars":
                return "ký tự";
            case "mo":
                return "tháng";
            case "d":
                return "ngày";
            default:
                return rawUnit;
        }
    }
}
