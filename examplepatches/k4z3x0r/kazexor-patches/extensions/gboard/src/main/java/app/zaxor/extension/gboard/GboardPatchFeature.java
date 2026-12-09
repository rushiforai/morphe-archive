// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardPatchFeature.java
// Java / Android API 26+ / 47 Gboard X0R feature descriptors across 6 sections (incl. Wave V UX, Safety & Privacy)

package app.zaxor.extension.gboard;

@SuppressWarnings("unused")
public enum GboardPatchFeature {

    // ---- Typing, Grammar & Smart Input (10) ----
    GRAMMAR_CHECKER(
            "grammar_checker", "gb_grammar_checker", true, Section.TYPING,
            "Grammar Checker & Smart Compose", "Kiểm tra ngữ pháp & Gợi ý thông minh",
            "Enables Gboard inline grammar correction and client-side Smart Compose predictions.",
            "Bật sửa lỗi ngữ pháp trực tiếp và gợi ý hoàn thành câu Smart Compose cục bộ."
    ),
    CURSOR_TRACKPAD(
            "cursor_trackpad", "gb_cursor_trackpad", true, Section.TYPING,
            "2D Cursor Trackpad & Lock Mode", "Bàn di con trỏ 2D & Khóa con trỏ",
            "Turns the spacebar into a 2D trackpad with cursor lock mode for fast text navigation.",
            "Biến phím cách thành bàn di con trỏ 2D và chế độ khóa con trỏ di chuyển cực nhanh."
    ),
    CLOSE_PROACTIVE_SUGGESTIONS(
            "close_proactive_suggestions", "gb_close_proactive_suggestions", true, Section.TYPING,
            "Dismiss Proactive Suggestions (X)", "Nút đóng (X) thanh gợi ý chủ động",
            "Adds a close button (X) to dismiss proactive suggestion chips on the toolbar.",
            "Thêm nút đóng (X) để ẩn nhanh các thẻ gợi ý tự động trên thanh công cụ."
    ),
    QUICK_SUPER_INSERT(
            "quick_super_insert", "gb_quick_super_insert", false, Section.TYPING,
            "Quick Insert / Super Insert (Opt-In)", "Chèn nhanh Super Insert (Tùy chọn)",
            "Enables experimental Super Insert quick-insert chips (off by default for privacy).",
            "Bật tính năng chèn nhanh Super Insert thử nghiệm (mặc định tắt để giữ riêng tư)."
    ),
    DEVICE_INTELLIGENCE(
            "device_intelligence", "gb_device_intelligence", true, Section.TYPING,
            "Device Intelligence & Email Completion", "Trí tuệ thiết bị & Gợi ý tên miền Email",
            "Enables local device intelligence suggestions and email provider auto-completion.",
            "Bật gợi ý thông minh cục bộ và tự động hoàn thành đuôi nhà cung cấp Email."
    ),
    REMOVE_TRANSLATE_LIMIT(
            "remove_translate_limit", "gb_remove_translate_limit", true, Section.TYPING,
            "Remove Inline Translate Limit", "Gỡ giới hạn ký tự dịch trực tiếp",
            "Removes the 200-character length cap on Gboard's inline translation text box.",
            "Xóa bỏ giới hạn 200 ký tự trên khung nhập liệu dịch thuật trực tiếp của Gboard."
    ),
    AI_WRITING_TOOLS(
            "ai_writing_tools", "gb_ai_writing_tools", false, Section.TYPING,
            "AI Writing Tools & Stylization (Opt-In)", "Công cụ viết AI & Đổi văn phong (Tùy chọn)",
            "Exposes Writing Tools & stylization flags on AICore-capable devices (opt-in to prevent crashes on non-AICore phones).",
            "Mở khóa cờ công cụ viết AI cho máy có AICore (tắt mặc định để tránh crash trên máy không có AICore)."
    ),
    OCR_SCAN_TEXT(
            "ocr_scan_text", "gb_ocr_scan_text", false, Section.TYPING,
            "OCR Scan Text (Opt-In)", "Quét chữ bằng Camera OCR (Tùy chọn)",
            "Enables camera OCR text-scanner toolbar tool for supported locales.",
            "Bật công cụ quét chữ OCR bằng camera ngay trên thanh công cụ bàn phím."
    ),
    RAMBLER_AGENTIC_DICTATION(
            "rambler_agentic_dictation", "gb_rambler_agentic_dictation", false, Section.TYPING,
            "Agentic Dictation & Rambler (Opt-In)", "Đọc chính tả Agentic & Rambler (Tùy chọn)",
            "Unlocks experimental Agentic Dictation and Rambler toolbar flags (opt-in).",
            "Mở khóa cờ đọc chính tả Agentic và thanh công cụ Rambler thử nghiệm (tùy chọn)."
    ),
    ADVANCED_VOICE_BLUETOOTH(
            "advanced_voice_bluetooth", "gb_advanced_voice_bluetooth", true, Section.TYPING,
            "Bluetooth Mic & Advanced Voice", "Mic Bluetooth & Nhập giọng nói nâng cao",
            "Enables Bluetooth headset microphone toggle and longform voice dictation flags.",
            "Bật tùy chọn dùng mic tai nghe Bluetooth và đọc chính tả dài hạn."
    ),

    // ---- Toolbar, Keys & Layout (6) ----
    ACCESS_POINTS_REDESIGN(
            "access_points_redesign", "gb_access_points_redesign", true, Section.TOOLBAR,
            "Redesigned Access Points Menu", "Menu thanh công cụ thiết kế mới",
            "Enables Gboard's modern Panel V2 access-points toolbar and customization drawer.",
            "Bật giao diện thanh công cụ Panel V2 hiện đại và ngăn kéo phím tắt mới."
    ),
    CUSTOM_TOOLBAR_ITEM_COUNT(
            "custom_toolbar_item_count", "gb_custom_toolbar_item_count", true, Section.TOOLBAR,
            "Custom Top Toolbar Item Count", "Tùy chỉnh số icon thanh công cụ",
            "Raises the top toolbar slot capacity (configurable 4–10 icons in Toolbar Studio).",
            "Tăng số lượng phím tắt hiển thị trên thanh trên cùng (tùy chỉnh 4–10 icon trong Studio)."
    ),
    KEY_BORDER_SHAPES(
            "key_border_shapes", "gb_key_border_shapes", true, Section.TOOLBAR,
            "Key Border Shapes & Pill Keys", "Kiểu dáng phím bo tròn & Viên thuốc",
            "Unlocks pill-shaped and customizable key border geometry options in themes.",
            "Mở khóa kiểu phím bo tròn viên thuốc và tùy chọn hình dáng viền phím."
    ),
    ZERO_BOTTOM_INSET(
            "zero_bottom_inset", "gb_zero_bottom_inset", true, Section.TOOLBAR,
            "Zero Bottom Inset & Gesture Chin", "Xóa khoảng trống cằm dưới bàn phím",
            "Eliminates the empty gesture-navigation chin below Gboard with custom pixel padding.",
            "Loại bỏ phần cằm trống dưới bàn phím khi dùng cử chỉ, chỉnh được độ cao từng pixel."
    ),
    EXPRESSIVE_UI_LAYOUT(
            "expressive_ui_layout", "gb_expressive_ui_layout", true, Section.TOOLBAR,
            "Expressive Settings & UI Polish", "Giao diện Cài đặt Expressive hiện đại",
            "Enables Material 3 Expressive settings styling and enhanced layout flags.",
            "Bật phong cách Cài đặt Material 3 Expressive và bố cục hiện đại."
    ),
    VOICE_TYPING_INCOGNITO(
            "voice_typing_incognito", "gb_voice_typing_incognito", true, Section.TOOLBAR,
            "Voice Typing in Incognito", "Nhập giọng nói trong chế độ Ẩn danh",
            "Allows voice dictation inside private fields and forced incognito sessions.",
            "Cho phép dùng micro nhập giọng nói ngay cả trong ô ẩn danh hoặc chế độ riêng tư."
    ),

    // ---- Clipboard Power Suite (5) ----
    CLIPBOARD_EXTENDED_RETENTION(
            "clipboard_extended_retention", "gb_clipboard_extended_retention", true, Section.CLIPBOARD,
            "Extended Clipboard Retention TTL", "Kéo dài thời gian lưu Clipboard",
            "Extends unpinned clipboard history retention from 1 hour up to 168 hours (configurable).",
            "Kéo dài thời hạn giữ mục clipboard chưa ghim từ 1 giờ lên tới 168 giờ (tùy chỉnh được)."
    ),
    CLIPBOARD_RAISE_LIMIT(
            "clipboard_raise_limit", "gb_clipboard_raise_limit", true, Section.CLIPBOARD,
            "Raise Unpinned Clipboard Limit", "Tăng giới hạn số mục Clipboard",
            "Raises the unpinned clipboard item cap beyond stock 5/100 limits (configurable 10–200).",
            "Nâng trần số mục chưa ghim vượt giới hạn 5/100 mặc định (tùy chỉnh 10–200 mục)."
    ),
    CLIPBOARD_GRID_COLUMNS(
            "clipboard_grid_columns", "gb_clipboard_grid_columns", true, Section.CLIPBOARD,
            "Custom Clipboard Grid Columns", "Tùy chỉnh số cột lưới Clipboard",
            "Choose 1, 2, or 3 columns in Gboard's clipboard history grid.",
            "Chọn hiển thị 1, 2 hoặc 3 cột trong giao diện lưới lịch sử clipboard."
    ),
    CLIPBOARD_CHAR_LIMIT(
            "clipboard_char_limit", "gb_clipboard_char_limit", true, Section.CLIPBOARD,
            "Raise Per-Clip Character Limit", "Tăng giới hạn ký tự mỗi mục Clipboard",
            "Raises the per-item text clip character limit (configurable 5k–100k characters).",
            "Nâng giới hạn số ký tự tối đa cho mỗi mục văn bản clipboard (5k–100k ký tự)."
    ),
    CLIPBOARD_QUICK_PASTE_INCOGNITO(
            "clipboard_quick_paste_incognito", "gb_clipboard_quick_paste_incognito", true, Section.CLIPBOARD,
            "Quick Paste & Clipboard in Incognito", "Dán nhanh & Clipboard trong Ẩn danh",
            "Enables direct system clipboard quick paste and keeps clipboard active in incognito mode.",
            "Bật dán nhanh trực tiếp từ clipboard hệ thống và giữ hoạt động khi ở chế độ ẩn danh."
    ),

    // ---- Haptics & Themes (5) ----
    AMOLED_BLACK_THEME(
            "amoled_black_theme", "gb_amoled_black_theme", true, Section.HAPTICS,
            "Pure AMOLED Black Keyboard Theme", "Chủ đề Bàn phím Đen Thuần AMOLED",
            "Applies pure #000000 OLED black stylesheets to Gboard dark themes and Settings surfaces.",
            "Áp dụng bảng màu đen thuần #000000 OLED cho bàn phím tối và giao diện Cài đặt."
    ),
    MODERN_KEYPRESS_HAPTICS(
            "modern_keypress_haptics", "gb_modern_keypress_haptics", true, Section.HAPTICS,
            "Modern Keypress Haptics", "Rung phản hồi phím hiện đại (Primitives)",
            "Lowers vibration_effect_min_sdk to unlock crisp Android haptic tick primitives.",
            "Hạ ngưỡng vibration_effect_min_sdk để kích hoạt xung rung phản hồi phím sắc nét."
    ),
    INDEPENDENT_VIBRATION(
            "independent_vibration", "gb_independent_vibration", true, Section.HAPTICS,
            "Independent Keyboard Vibration", "Rung bàn phím độc lập với Hệ thống",
            "Keeps keypress vibration working even when Android system touch feedback is turned off.",
            "Giữ rung gõ phím hoạt động kể cả khi bạn tắt Phản hồi cảm ứng toàn hệ thống Android."
    ),
    SCREEN_COMFORT_DIMMER(
            "screen_comfort_dimmer", "gb_screen_comfort_dimmer", true, Section.HAPTICS,
            "OLED Screen Comfort Dimmer", "Lớp lọc dịu mắt OLED ban đêm",
            "Adds an adjustable warm or neutral night dimmer overlay on Gboard Settings & Control Hub.",
            "Thêm lớp giảm sáng tông ấm hoặc trung tính dịu mắt trên màn hình Cài đặt & Control Hub."
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate", "gb_high_refresh_rate", true, Section.HAPTICS,
            "High Refresh Rate (120Hz)", "Tần số quét cao (120Hz)",
            "Requests peak display refresh rate on Gboard Settings & Aurora Control Hub windows.",
            "Mở khóa tần số quét màn hình cao nhất trên cửa sổ Cài đặt Gboard & Aurora Hub."
    ),

    // ---- Privacy, Telemetry & Offline (6) ----
    FORCE_INCOGNITO(
            "force_incognito", "gb_force_incognito", false, Section.PRIVACY,
            "Force Incognito Mode", "Luôn bật Chế độ Ẩn danh",
            "Forces Gboard into incognito mode across all apps to stop learning and typing history.",
            "Ép Gboard luôn chạy ẩn danh ở mọi ứng dụng, ngừng học từ và ngừng lưu lịch sử gõ."
    ),
    BLOCK_TELEMETRY(
            "block_telemetry", "gb_block_telemetry", true, Section.PRIVACY,
            "Block Telemetry & Diagnostics", "Chặn Telemetry & Chẩn đoán Google",
            "Neutralizes Primes LifeboatReceiver, NativeCrashHandler, AppDoctorReceiver, and Google ad/reporting hosts.",
            "Vô hiệu hóa bộ thu thập Primes, Crash Reporter, AppDoctor và các máy chủ quảng cáo/báo cáo."
    ),
    DISABLE_PHENOTYPE_SYNC(
            "disable_phenotype_sync", "gb_disable_phenotype_sync", true, Section.PRIVACY,
            "Disable Remote Phenotype Sync", "Chặn đồng bộ cờ Phenotype từ xa",
            "Blocks background Phenotype broadcast receivers from remotely overriding your settings.",
            "Ngăn tiến trình nền Phenotype tự ý thay đổi cấu hình bàn phím từ máy chủ Google."
    ),
    DISABLE_CLOUD_BACKUP(
            "disable_cloud_backup", "gb_disable_cloud_backup", true, Section.PRIVACY,
            "Disable Cloud Backup", "Tắt sao lưu Đám mây Google Drive",
            "Build-time manifest patch setting allowBackup=false and stripping cloud backup agents.",
            "Bản vá manifest đặt allowBackup=false và gỡ bỏ agent sao lưu dữ liệu gõ lên Drive."
    ),
    HARDEN_COMPONENTS_BRELLA(
            "harden_components_brella", "gb_harden_components_brella", true, Section.PRIVACY,
            "Harden Components & Strip Brella", "Khóa Debug Bridge & Gỡ Brella AI",
            "Build-time manifest hardening removing exported WebDebugBridge, Brella federated training, and Cronet telemetry.",
            "Gỡ WebDebugBridge công khai, dịch vụ huấn luyện Brella và đặt tắt Cronet Telemetry."
    ),
    STRIP_PERMISSIONS_OFFLINE(
            "strip_permissions_offline", "gb_strip_permissions_offline", false, Section.PRIVACY,
            "Strip Permissions & Offline Mode", "Gỡ quyền thừa & Chế độ Ngoại tuyến",
            "Build-time manifest patch removing selected permissions (Contacts, Mic, Media, or full INTERNET).",
            "Bản vá manifest tùy chọn gỡ các quyền không cần thiết hoặc ngắt hoàn toàn quyền INTERNET."
    ),

    // ---- System, Hub & Personalization (5) ----
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill", "gb_floating_settings_pill", true, Section.SYSTEM,
            "Floating X0R Settings Pill", "Nút nổi X0R trên Cài đặt Gboard",
            "Shows a draggable in-window X0R badge inside Gboard Settings (zero overlay permission).",
            "Hiển thị nút kéo thả X0R trong cửa sổ Cài đặt Gboard (không cần quyền vẽ đè)."
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs", "gb_crash_handler_logs", true, Section.SYSTEM,
            "Crash Handler & Safe Mode", "Bẫy lỗi CrashGuard & Chế độ An toàn",
            "Captures redacted crash diagnostics locally and engages Safe Mode after repeated crashes.",
            "Ghi lại nhật ký lỗi đã che thông tin nhạy cảm cục bộ và tự bật Chế độ An toàn khi cần."
    ),
    LOCAL_SNIPPET_VAULT(
            "local_snippet_vault", "gb_local_snippet_vault", true, Section.SYSTEM,
            "Offline Phrase & Snippet Vault", "Kho mẫu câu & Snippet ngoại tuyến",
            "Stores reusable local text snippets inside Aurora Hub for instant 1-tap clipboard copy.",
            "Lưu trữ các đoạn văn bản/mẫu câu thường dùng cục bộ 100%, chạm 1 phát chép ngay."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name", "gb_custom_app_name", false, Section.SYSTEM,
            "Custom App Name", "Đổi tên ứng dụng hiển thị",
            "Build-time manifest option to display a custom name (e.g. Gboard X0R) in launcher & IME picker.",
            "Bản vá manifest cho phép đặt tên hiển thị riêng (VD: Gboard X0R) trong danh sách bàn phím."
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name", "gb_change_package_name", false, Section.SYSTEM,
            "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
            "Build-time clone patch renaming Gboard package, authorities, and custom permissions to coexist with stock.",
            "Đổi mã gói, authorities và quyền tùy chỉnh để cài Gboard X0R song song với bản gốc."
    ),

    // ---- Wave V UX, Accessibility, Clipboard Hygiene & Storage Guards (10) ----
    DISABLE_AI_PROOFREAD_NAGS(
            "disable_ai_proofread_nags", "gb_disable_ai_proofread_nags", true, Section.TYPING,
            "Disable AI Proofread & Rewrite Nags", "Tắt quảng bá AI Proofread & Viết lại",
            "Suppresses AI proofread, magic rewrite, and writing-tools promotional tooltips and banners.",
            "Ẩn các thông báo, tooltip và banner quảng bá công cụ viết lại AI Proofread gây phiền."
    ),
    COMPACT_SUGGESTION_STRIP(
            "compact_suggestion_strip", "gb_compact_suggestion_strip", true, Section.TOOLBAR,
            "Compact Suggestion Strip Density", "Thu gọn thanh gợi ý từ (Compact)",
            "Reduces vertical suggestion strip padding and height for extra screen space while typing.",
            "Thu gọn chiều cao và khoảng đệm thanh gợi ý từ để hiển thị nhiều nội dung màn hình hơn."
    ),
    HIGH_CONTRAST_LONGPRESS_HINTS(
            "high_contrast_longpress_hints", "gb_high_contrast_longpress_hints", true, Section.HAPTICS,
            "High-Contrast Long-Press Symbol Hints", "Ký tự nhấn giữ tương phản cao (WCAG AA)",
            "Boosts key corner long-press symbol hint contrast and opacity to meet WCAG AA (>=4.5:1) legibility.",
            "Tăng độ tương phản và rõ nét cho ký hiệu phụ nhấn giữ trên phím đạt chuẩn WCAG AA (>=4.5:1)."
    ),
    SENSITIVE_CLIPBOARD_AUTO_EXPIRE(
            "sensitive_clipboard_auto_expire", "gb_sensitive_clipboard_auto_expire", true, Section.CLIPBOARD,
            "Sensitive Clipboard Auto-Expire (60s)", "Tự xóa Clipboard nhạy cảm sau 60 giây",
            "Detects OTP codes, payment card numbers, and tokens and auto-clears them from clipboard after 60s.",
            "Nhận diện mã OTP, số thẻ thanh toán và token để tự động dọn sạch khỏi clipboard sau 60 giây."
    ),
    HIDE_STICKER_EMOJI_PROMOS(
            "hide_sticker_emoji_promos", "gb_hide_sticker_emoji_promos", true, Section.TOOLBAR,
            "Hide Sticker & Emoji Promo Badges", "Ẩn huy hiệu quảng bá Sticker & Emoji",
            "Removes floating Emoji Kitchen, sticker pack, and Bitmoji promotional badges from the strip.",
            "Loại bỏ huy hiệu và thẻ mời dùng Sticker, Emoji Kitchen và Bitmoji nổi trên bàn phím."
    ),
    CUSTOM_HAPTIC_DURATION_CAP(
            "custom_haptic_duration_cap", "gb_custom_haptic_duration_cap", true, Section.HAPTICS,
            "Keypress Haptic Duration Cap", "Giới hạn độ dài xung rung phím (ms)",
            "Caps keypress vibration pulse duration (1–40ms) for crisp, battery-friendly tactile feedback.",
            "Khống chế thời lượng xung rung gõ phím (1–40ms) cho cảm giác gõ gọn gàng và tiết kiệm pin."
    ),
    BLOCK_VOICE_FEEDBACK_TELEMETRY(
            "block_voice_feedback_telemetry", "gb_block_voice_feedback_telemetry", true, Section.PRIVACY,
            "Block Voice-Typing Feedback Prompts", "Chặn khảo sát & telemetry nhập giọng nói",
            "Disables voice-typing satisfaction surveys, audio donation banners, and feedback telemetry prompts.",
            "Tắt hoàn toàn biểu mẫu khảo sát nhập giọng nói, lời mời đóng góp âm thanh và telemetry."
    ),
    LANDSCAPE_SPLIT_PREF_GUARD(
            "landscape_split_pref_guard", "gb_landscape_split_pref_guard", true, Section.TOOLBAR,
            "Persist Landscape Split-Keyboard Pref", "Ghi nhớ bố cục tách đôi khi xoay ngang",
            "Persists your preferred split-keyboard layout in landscape across rotations and process restarts.",
            "Lưu cố định lựa chọn bàn phím tách đôi khi xoay ngang qua các lần xoay máy và khởi động lại."
    ),
    LOCAL_SHORTCUT_BACKUP_JSON(
            "local_shortcut_backup_json", "gb_local_shortcut_backup_json", true, Section.SYSTEM,
            "Local Personal Text-Shortcut JSON Backup", "Sao lưu/Khôi phục JSON từ viết tắt cá nhân",
            "Backs up and restores personal text-expansion shortcuts locally as schema-validated JSON (zero cloud).",
            "Sao lưu và khôi phục kho từ viết tắt cá nhân bằng tệp JSON cục bộ 100%, không đồng bộ đám mây."
    ),
    GIF_STICKER_CACHE_CAP(
            "gif_sticker_cache_cap", "gb_gif_sticker_cache_cap", true, Section.SYSTEM,
            "Memory-Safe GIF & Sticker Cache Limiter", "Giới hạn dung lượng bộ nhớ đệm GIF & Sticker",
            "Enforces a configurable MB cap on GIF and sticker caches using symlink-safe oldest-first eviction.",
            "Áp trần dung lượng MB cho bộ đệm GIF và Sticker, tự dọn tệp cũ an toàn chống tràn bộ nhớ."
    );

    public enum Section {
        TYPING("Typing & Smart Input", "Gõ phím & Thông minh"),
        TOOLBAR("Toolbar & Layout", "Thanh công cụ & Bố cục"),
        CLIPBOARD("Clipboard Power", "Siêu Clipboard"),
        HAPTICS("Haptics & Themes", "Rung & Giao diện"),
        PRIVACY("Privacy & Offline", "Riêng tư & Ngoại tuyến"),
        SYSTEM("System & Hub", "Hệ thống & Trung tâm");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String title() {
            return GboardI18n.t(titleEn, titleVi);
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

    GboardPatchFeature(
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
        return GboardI18n.t(titleEn, titleVi);
    }

    public String description() {
        return GboardI18n.t(descEn, descVi);
    }

    public boolean isBuildTimeOnly() {
        return this == DISABLE_CLOUD_BACKUP
                || this == HARDEN_COMPONENTS_BRELLA
                || this == STRIP_PERMISSIONS_OFFLINE
                || this == CUSTOM_APP_NAME
                || this == CHANGE_PACKAGE_NAME;
    }

    public static GboardPatchFeature fromFeatureId(String id) {
        if (id == null) return null;
        for (GboardPatchFeature f : values()) {
            if (f.featureId.equals(id)) return f;
        }
        return null;
    }
}
