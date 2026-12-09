// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppPatchFeature.java
// Java / Android API 26+ / 35 WhatsApp X0R feature descriptors across 4 sections (incl. Wave V UX, Safety & A11y)

package app.zaxor.extension.whatsapp;

@SuppressWarnings("unused")
public enum WhatsAppPatchFeature {

    // ---- Privacy & Stealth (7) ----
    HIDE_READ_RECEIPTS(
            "hide_read_receipts", "wa_hide_read_receipts", true, Section.PRIVACY,
            "Hide Read Receipts (Blue Ticks)", "Ẩn đã xem (Tích xanh)",
            "Blocks outgoing read receipts while keeping your local unread/read chat state intact.",
            "Chặn gửi báo đã xem (tích xanh) nhưng vẫn giữ trạng thái đã đọc trên máy bạn."
    ),
    HIDE_TYPING_INDICATOR(
            "hide_typing_indicator", "wa_hide_typing_indicator", false, Section.PRIVACY,
            "Hide Typing Indicator", "Ẩn trạng thái đang nhập",
            "Stops broadcasting 'typing...' presence events while composing messages.",
            "Ngăn gửi tín hiệu 'đang nhập...' cho người khác khi bạn đang gõ tin nhắn."
    ),
    FREEZE_LAST_SEEN(
            "freeze_last_seen", "wa_freeze_last_seen", false, Section.PRIVACY,
            "Freeze Last Seen / Online Status", "Đóng băng trạng thái Online / Truy cập gần nhất",
            "Stops publishing available presence transitions so your online/last-seen status stays frozen.",
            "Chặn gửi trạng thái online để đóng băng thời gian truy cập gần nhất."
    ),
    KEEP_DELETED_MESSAGES(
            "keep_deleted_messages", "wa_keep_deleted_messages", true, Section.PRIVACY,
            "Keep Deleted Messages (Anti-Revoke)", "Giữ tin nhắn đã thu hồi (Chống xóa)",
            "Keeps messages deleted for everyone visible locally in your chat history.",
            "Giữ nguyên nội dung tin nhắn bị đối phương thu hồi 'Xóa với mọi người' ngay trong khung chat."
    ),
    BLOCK_FALCO_TELEMETRY(
            "block_falco_telemetry", "wa_block_falco_telemetry", true, Section.PRIVACY,
            "Block Falco Usage Telemetry", "Chặn Telemetry Falco & Dữ liệu sử dụng",
            "Disables WAFalcoLoggerImpl analytics logging and uploads while preserving core registration.",
            "Tắt gửi sự kiện phân tích WAFalcoLoggerImpl mà không ảnh hưởng đăng ký hay bảo mật."
    ),
    SANITIZE_SHARING_LINKS(
            "sanitize_sharing_links", "wa_sanitize_sharing_links", true, Section.PRIVACY,
            "Sanitize Shared Links", "Làm sạch tham số theo dõi trên liên kết",
            "Strips utm_*, fbclid, igshid, gclid, and referral tracking tokens when sharing URLs.",
            "Tự động gỡ bỏ tham số theo dõi utm_*, fbclid, igshid, gclid khi chia sẻ liên kết."
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield", "wa_privacy_recents_shield", false, Section.PRIVACY,
            "Privacy Recents Shield (FLAG_SECURE)", "Che màn hình đa nhiệm (FLAG_SECURE)",
            "Blanks WhatsApp preview in Android Recents and prevents unauthorized screenshots.",
            "Che nội dung WhatsApp trong màn hình đa nhiệm và chặn chụp màn hình ngoài ý muốn."
    ),

    // ---- Media & Clean UI (5) ----
    REMOVE_META_AI(
            "remove_meta_ai", "wa_remove_meta_ai", true, Section.MEDIA_UI,
            "Remove Meta AI Entry Points", "Ẩn nút & lối vào Meta AI",
            "Hides Meta AI home FAB, pill buttons, and show-gates without deleting existing chats.",
            "Ẩn nút tròn Meta AI trên màn hình chính và các nút gợi ý AI mà không xóa lịch sử chat."
    ),
    HD_MEDIA_QUALITY(
            "hd_media_quality", "wa_hd_media_quality", true, Section.MEDIA_UI,
            "HD Media Upload Quality", "Gửi ảnh & video chất lượng HD",
            "Prefers high-definition media quality defaults when processing outgoing photos and videos.",
            "Ưu tiên chế độ chất lượng HD khi xử lý gửi ảnh và video đi."
    ),
    SUPPRESS_SOFTWARE_EXPIRED(
            "suppress_software_expired", "wa_suppress_software_expired", true, Section.MEDIA_UI,
            "Suppress Software Expired Dialog", "Ẩn cảnh báo hết hạn phiên bản",
            "Skips client-side software-expired and force-upgrade nags cleanly.",
            "Bỏ qua hộp thoại nhắc cập nhật bắt buộc và cảnh báo phiên bản cũ phía client."
    ),
    QUICK_REPLY_TEMPLATES(
            "quick_reply_templates", "wa_quick_reply_templates", true, Section.MEDIA_UI,
            "Offline Quick Reply Templates", "Kho mẫu trả lời nhanh ngoại tuyến",
            "Stores reusable quick replies locally in Aurora Hub for 1-tap clipboard copy.",
            "Lưu trữ các mẫu câu trả lời nhanh cục bộ 100%, chạm 1 phát để dán."
    ),
    CONTACT_NOTES_VAULT(
            "contact_notes_vault", "wa_contact_notes_vault", true, Section.MEDIA_UI,
            "Private Contact Notes Vault", "Sổ ghi chú liên hệ riêng tư",
            "Saves private offline reminders per contact inside Aurora Hub (zero cloud sync).",
            "Lưu ghi chú riêng tư theo từng liên hệ cục bộ trên máy, không đồng bộ đám mây."
    ),

    // ---- Appearance & Display (4) ----
    AMOLED_THEME(
            "amoled_theme", "wa_amoled_theme", true, Section.DISPLAY,
            "Pure AMOLED Black Surface", "Giao diện Đen Thuần AMOLED",
            "Forces pure #000000 status bar, navigation bar, and window decor in dark mode.",
            "Ép thanh trạng thái, điều hướng và nền cửa sổ về đen thuần #000000 khi bật nền tối."
    ),
    SCREEN_COMFORT_DIMMER(
            "screen_comfort_dimmer", "wa_screen_comfort_dimmer", true, Section.DISPLAY,
            "OLED Screen Comfort Dimmer", "Lớp lọc dịu mắt OLED ban đêm",
            "Applies an adjustable warm amber or neutral dimmer overlay for late-night reading.",
            "Thêm lớp giảm sáng tông ấm hoặc trung tính bảo vệ mắt khi nhắn tin ban đêm."
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate", "wa_high_refresh_rate", true, Section.DISPLAY,
            "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
            "Requests peak display refresh rate across WhatsApp chats and Aurora Hub.",
            "Mở khóa tần số quét màn hình cao nhất trên khung chat WhatsApp và Aurora Hub."
    ),
    KEEP_SCREEN_ON(
            "keep_screen_on", "wa_keep_screen_on", false, Section.DISPLAY,
            "Keep Screen Awake", "Giữ màn hình luôn sáng",
            "Prevents screen auto-sleep while reading long WhatsApp threads.",
            "Giữ màn hình không tự tắt khi đang đọc các cuộc trò chuyện dài."
    ),

    // ---- System, Compatibility & Cloning (7) ----
    MICROG_COMPATIBILITY(
            "microg_compatibility", "wa_microg_compatibility", true, Section.SYSTEM,
            "MicroG Compatibility", "Tương thích MicroG / Non-GMS",
            "Treats Google Play Services availability checks as successful for MicroG / degoogled ROMs.",
            "Báo Google Play Services khả dụng để hoạt động mượt hơn trên máy dùng MicroG."
    ),
    ENABLE_LOCAL_BACKUP(
            "enable_local_backup", "wa_enable_local_backup", true, Section.SYSTEM,
            "Enable Local Backup Friendliness", "Hỗ trợ Sao lưu Cục bộ",
            "Sets android:allowBackup=true and relaxes client-side Drive-only local backup gates.",
            "Đặt allowBackup=true và gỡ rào cản sao lưu cục bộ khi không có Google Drive."
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit", "wa_double_back_exit", true, Section.SYSTEM,
            "Double-Back to Exit", "Bấm Back 2 lần để thoát",
            "Requires pressing Back twice within 2 seconds on HomeActivity to avoid accidental exits.",
            "Yêu cầu bấm Back 2 lần trong 2 giây tại màn hình chính để tránh thoát nhầm."
    ),
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill", "wa_floating_settings_pill", true, Section.SYSTEM,
            "Floating X0R Settings Pill", "Nút nổi X0R trên màn hình chính",
            "Shows a draggable in-window X0R badge on HomeActivity (zero overlay permission).",
            "Hiển thị nút kéo thả X0R ngay trong cửa sổ chính (không cần quyền vẽ đè)."
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs", "wa_crash_handler_logs", true, Section.SYSTEM,
            "Crash Handler & Safe Mode", "Bẫy lỗi CrashGuard & Chế độ An toàn",
            "Captures redacted crash diagnostics locally and engages Safe Mode after repeated crashes.",
            "Ghi nhật ký lỗi ẩn danh cục bộ và tự bật Chế độ An toàn nếu ứng dụng văng liên tục."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name", "wa_custom_app_name", false, Section.SYSTEM,
            "Custom App Name", "Đổi tên ứng dụng hiển thị",
            "Build-time manifest option to rename WhatsApp (e.g. WhatsApp X0R) on the launcher.",
            "Bản vá manifest đặt tên ứng dụng tùy chỉnh (VD: WhatsApp X0R) trên màn hình chính."
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name", "wa_change_package_name", false, Section.SYSTEM,
            "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
            "Build-time clone patch renaming package, authorities, and custom permissions to coexist with stock.",
            "Đổi mã gói, authorities và quyền tùy chỉnh để cài song song với WhatsApp gốc."
    ),

    // ---- Wave V UX, Safety Guards, Privacy Hygiene & Accessibility (12) ----
    CONFIRM_VOICE_VIDEO_CALL(
            "confirm_voice_video_call", "wa_confirm_voice_video_call", true, Section.PRIVACY,
            "Confirm Before Voice or Video Call", "Xác nhận trước khi gọi thoại / video",
            "Requires a second confirmation tap before placing voice or video calls to prevent accidental dials.",
            "Yêu cầu xác nhận lần hai trước khi gọi thoại hoặc video nhằm tránh bấm gọi nhầm."
    ),
    CONFIRM_STATUS_POST(
            "confirm_status_post", "wa_confirm_status_post", true, Section.PRIVACY,
            "Confirm Before Publishing Status", "Xác nhận trước khi đăng Tin (Status)",
            "Guards against accidental Status broadcasts by requiring explicit confirmation before publishing.",
            "Chống đăng nhầm Tin (Status) bằng cách yêu cầu xác nhận rõ ràng trước khi xuất bản."
    ),
    HIDE_CHANNELS_CLUTTER(
            "hide_channels_clutter", "wa_hide_channels_clutter", true, Section.MEDIA_UI,
            "Hide Channels & Communities Promos", "Ẩn banner gợi ý Kênh & Cộng đồng",
            "Hides recommended Channels and Communities promotional banners while keeping your chats intact.",
            "Ẩn các thẻ quảng bá Kênh (Channels) và Cộng đồng gây rối mắt, giữ nguyên đoạn chat của bạn."
    ),
    HIDE_META_AI_ENTRY(
            "hide_meta_ai_entry", "wa_hide_meta_ai_entry", true, Section.MEDIA_UI,
            "Hide Meta AI FAB & Search Suggestions", "Ẩn nút nổi & gợi ý tìm kiếm Meta AI",
            "Suppresses Meta AI floating action buttons and Ask Meta AI search bar suggestion chips.",
            "Ẩn nút nổi Meta AI và các thẻ gợi ý tìm kiếm Ask Meta AI trong thanh tìm kiếm."
    ),
    CLEAN_SHARED_URLS(
            "clean_shared_urls", "wa_clean_shared_urls", true, Section.PRIVACY,
            "Sanitize Tracking Params in Shared URLs", "Lọc sạch tham số theo dõi & link chuyển hướng",
            "Unwraps outbound link redirectors and strips extended tracking parameters from shared URLs.",
            "Gỡ bỏ liên kết chuyển hướng trung gian và xóa toàn bộ tham số theo dõi khi chia sẻ URL."
    ),
    HIGH_CONTRAST_TIMESTAMPS(
            "high_contrast_timestamps", "wa_high_contrast_timestamps", true, Section.DISPLAY,
            "High-Contrast Chat Timestamps (WCAG AA)", "Giờ nhắn tin tương phản cao (WCAG AA)",
            "Upgrades low-contrast chat timestamp colors to meet WCAG AA (>=4.5:1) readability in light and dark modes.",
            "Tăng độ tương phản màu thời gian tin nhắn đạt chuẩn WCAG AA (>=4.5:1) dễ đọc cả ngày lẫn đêm."
    ),
    KEEP_SCREEN_ON_CALLS(
            "keep_screen_on_calls", "wa_keep_screen_on_calls", true, Section.DISPLAY,
            "Keep Screen Awake During Calls", "Giữ màn hình sáng khi đang gọi",
            "Applies FLAG_KEEP_SCREEN_ON exclusively on active voice/video call screens and clears it automatically afterward.",
            "Chỉ giữ màn hình luôn sáng trong cuộc gọi thoại/video và tự tắt khi kết thúc cuộc gọi."
    ),
    HEADPHONE_UNPLUG_AUTOPAUSE(
            "headphone_unplug_autopause", "wa_headphone_unplug_autopause", true, Section.MEDIA_UI,
            "Auto-Pause Voice Notes on Unplug", "Tự tạm dừng ghi âm khi rút tai nghe",
            "Listens for ACTION_AUDIO_BECOMING_NOISY to immediately pause voice note playback when headphones disconnect.",
            "Lắng nghe sự kiện rút tai nghe để tạm dừng phát tin nhắn thoại ngay lập tức, tránh phát ra loa ngoài."
    ),
    STRIP_UPLOAD_EXIF(
            "strip_upload_exif", "wa_strip_upload_exif", true, Section.PRIVACY,
            "Strip GPS & EXIF Metadata on Photos", "Xóa tọa độ GPS & EXIF khi chia sẻ ảnh",
            "Removes JPEG EXIF, GPS coordinates, XMP, and comment segments before uploading or sharing photos.",
            "Tự động gỡ bỏ thẻ EXIF, vị trí GPS và siêu dữ liệu nhạy cảm khỏi ảnh JPEG trước khi gửi."
    ),
    LOCAL_QUICK_REPLY_TEMPLATES(
            "local_quick_reply_templates", "wa_local_quick_reply_templates", true, Section.MEDIA_UI,
            "Local Quick-Reply Message Templates", "Mẫu câu trả lời nhanh cục bộ (/lệnh)",
            "Expands local /shortcut quick replies (e.g. /omw, /busy) with {time}/{date} tokens and offline JSON backup.",
            "Mở rộng lệnh tắt cục bộ (VD: /omw, /busy) kèm biến {time}/{date} và sao lưu JSON ngoại tuyến."
    ),
    DOUBLE_BACK_EXIT_GUARD(
            "double_back_exit_guard", "wa_double_back_exit_guard", true, Section.SYSTEM,
            "Accidental-Exit Double-Back Guard", "Khóa thoát nhầm bằng Back 2 lần",
            "Configurable per-screen double-back confirmation window guarding chats, composers, and home screens.",
            "Cơ chế bảo vệ bấm Back 2 lần theo từng màn hình với thời gian trễ tùy chỉnh, tránh thoát nhầm."
    ),
    THERMAL_SCROLL_GOVERNOR(
            "thermal_scroll_governor", "wa_thermal_scroll_governor", true, Section.SYSTEM,
            "Thermal & Battery Smooth-Scroll Governor", "Điều tiết cuộn mượt theo nhiệt độ & pin",
            "Automatically steps down refresh cap and fling intensity under thermal throttling or low battery to save power.",
            "Tự động giảm trần tần số quét và cường độ cuộn khi máy nóng hoặc pin yếu để mát máy và tiết kiệm pin."
    );

    public enum Section {
        PRIVACY("Privacy & Stealth", "Riêng tư & Ẩn mình"),
        MEDIA_UI("Media & Clean UI", "Đa phương tiện & Giao diện"),
        DISPLAY("Appearance & Display", "Hiển thị & OLED"),
        SYSTEM("System & Cloning", "Hệ thống & Nhân bản");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String title() {
            return WhatsAppI18n.t(titleEn, titleVi);
        }
    }

    public final String featureId;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    WhatsAppPatchFeature(
            String featureId,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi
    ) {
        this.featureId = featureId;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }

    public String title() {
        return WhatsAppI18n.t(titleEn, titleVi);
    }

    public String description() {
        return WhatsAppI18n.t(descEn, descVi);
    }

    public boolean isSecurityCritical() {
        return this == PRIVACY_RECENTS_SHIELD;
    }

    public boolean isBuildTimeOnly() {
        return this == CUSTOM_APP_NAME || this == CHANGE_PACKAGE_NAME;
    }
}
