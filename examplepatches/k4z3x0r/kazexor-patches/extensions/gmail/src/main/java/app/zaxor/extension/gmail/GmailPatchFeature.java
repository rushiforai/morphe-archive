/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailPatchFeature.java
// Java / Android API 26+ / Complete 20-feature catalog for Gmail X0R (com.google.android.gm)

package app.zaxor.extension.gmail;

public enum GmailPatchFeature {

    HIDE_ADS(
            "hide_ads", "feat_hide_ads",
            Category.PRIVACY, true, false,
            "Hide sponsored ads", "Ẩn thư quảng cáo",
            "Removes sponsored promotional mail from Primary, Promotions, and Social tabs.",
            "Loại bỏ thư tài trợ quảng cáo khỏi hộp thư Chính, Quảng cáo và Mạng xã hội."
    ),
    REMOVE_TELEMETRY(
            "remove_telemetry", "feat_remove_telemetry",
            Category.PRIVACY, true, false,
            "Remove telemetry & promos", "Tắt đo lường & khảo sát",
            "Stops Clearcut/Primes/Cronet telemetry, surveys, GrowthKit promo sync, and link-click logging.",
            "Chặn đo lường Clearcut/Primes/Cronet, khảo sát, GrowthKit và ghi nhận lượt bấm liên kết."
    ),
    BLOCK_REMOTE_IMAGES(
            "block_remote_images", "feat_block_remote_images",
            Category.PRIVACY, true, false,
            "Block remote tracking images", "Chặn ảnh theo dõi từ xa",
            "Defaults accounts to Ask before displaying external images so tracking pixels do not fire automatically.",
            "Đặt mặc định hỏi trước khi tải ảnh ngoài để chặn điểm ảnh theo dõi tự động kích hoạt."
    ),
    STRIP_LINK_TRACKERS(
            "strip_link_trackers", "feat_strip_link_trackers",
            Category.PRIVACY, true, false,
            "Strip link trackers", "Làm sạch tham số theo dõi link",
            "Unwraps google.com/url redirects and removes utm_*/fbclid/gclid parameters while preserving phishing warnings.",
            "Bỏ chuyển hướng google.com/url và xóa tham số utm_*/fbclid/gclid, vẫn giữ cảnh báo liên kết lừa đảo."
    ),
    TURN_OFF_SMART_COMPOSE(
            "turn_off_smart_compose", "feat_turn_off_smart_compose",
            Category.PRIVACY, true, false,
            "Turn off Smart Compose & Reply", "Tắt gợi ý soạn thư đám mây",
            "Disables cloud-based Smart Compose and Smart Reply draft transmission to Google.",
            "Tắt Smart Compose và Smart Reply để nội dung đang gõ không bị gửi lên máy chủ gợi ý."
    ),
    EXTERNAL_LINK_GUARD(
            "external_link_guard", "feat_external_link_guard",
            Category.PRIVACY, true, false,
            "External link safety guard", "Kiểm duyệt trước khi mở link ngoài",
            "Shows a clean destination preview dialog before opening external http(s) links from messages.",
            "Hiện hộp thoại xem trước đích đến đã làm sạch trước khi mở liên kết http(s) từ email."
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield", "feat_privacy_recents_shield",
            Category.PRIVACY, true, false,
            "Privacy recents shield", "Khiên ẩn màn hình đa nhiệm",
            "Applies FLAG_SECURE to hide sensitive emails in Android Recents and screenshots.",
            "Bật FLAG_SECURE để ẩn nội dung thư nhạy cảm trong màn hình đa nhiệm và ảnh chụp."
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock", "feat_biometric_app_lock",
            Category.PRIVACY, false, false,
            "Biometric & PIN app lock", "Khóa ứng dụng sinh trắc học / PIN",
            "Locks Gmail locally with Android device credentials or biometrics after your chosen grace period.",
            "Khóa Gmail cục bộ bằng vân tay, khuôn mặt hoặc mã PIN thiết bị sau thời gian chờ tùy chọn."
    ),
    ACCOUNT_SWITCHER_VISIBILITY(
            "account_switcher_visibility", "feat_account_switcher_visibility",
            Category.PRIVACY, true, false,
            "Account switcher visibility", "Ẩn/hiện tài khoản trong menu chuyển đổi",
            "Hide selected accounts from Gmail's switcher menu locally via SHA-256 hashes without removing accounts or stopping sync.",
            "Ẩn chọn lọc tài khoản khỏi trình chuyển đổi Gmail cục bộ bằng mã băm SHA-256 mà không ảnh hưởng đồng bộ thư."
    ),
    HIDE_AI(
            "hide_ai", "feat_hide_ai",
            Category.INBOX, true, false,
            "Hide Gemini & AI clutter", "Ẩn Gemini & nút AI thừa",
            "Hides Gemini sidekick, Help me write, Polish, AI summaries, AI inbox, and Meet Gemini buttons while keeping calendar detection.",
            "Ẩn Gemini, Help me write, Polish, tóm tắt AI và hộp thư AI nhưng vẫn giữ nhận diện lịch hẹn."
    ),
    HIDE_UPSELLS(
            "hide_upsells", "feat_hide_upsells",
            Category.INBOX, true, false,
            "Hide storage & AI Pro upsells", "Ẩn banner nâng cấp dung lượng & AI Pro",
            "Hides dismissible storage nags, Google One cards, AI Pro promos, and Workspace offers while keeping critical storage-full alerts.",
            "Ẩn thẻ nhắc mua dung lượng, quảng cáo Google One, AI Pro và Workspace nhưng giữ nguyên cảnh báo đầy bộ nhớ."
    ),
    HIDE_MEET_CHAT_TABS(
            "hide_meet_chat_tabs", "feat_hide_meet_chat_tabs",
            Category.INBOX, true, false,
            "Hide bottom Meet & Chat tabs", "Ẩn thanh tab Meet & Chat bên dưới",
            "Hides Gmail's bottom Chat, Spaces, and Meet navigation bar for a distraction-free Mail-only inbox.",
            "Ẩn thanh điều hướng Chat, Spaces và Meet phía dưới để hộp thư gọn gàng chỉ tập trung vào Email."
    ),
    CONFIRM_SEND_DELETE(
            "confirm_send_delete", "feat_confirm_send_delete",
            Category.PRIVACY, true, false,
            "Confirm before Send & Delete", "Xác nhận trước khi Gửi & Xóa",
            "Shows a quick confirmation dialog before sending emails or deleting conversations to prevent accidental taps.",
            "Hiển thị hộp thoại xác nhận trước khi gửi email hoặc xóa cuộc trò chuyện để tránh bấm nhầm."
    ),
    MARK_AS_READ_NOTIFICATION(
            "mark_as_read_notification", "feat_mark_as_read_notification",
            Category.INBOX, true, false,
            "Mark as read in notifications", "Nút Đánh dấu đã đọc trên thông báo",
            "Adds a native Mark as read notification action button for Exchange, IMAP, and POP3 accounts.",
            "Thêm nút Đánh dấu đã đọc ngay trên thông báo email mới cho tài khoản Exchange, IMAP và POP3."
    ),
    BLACK_THEME(
            "black_theme", "feat_black_theme",
            Category.UI, true, true,
            "Pure black AMOLED theme", "Chủ đề đen tuyệt đối AMOLED",
            "Replaces Gmail Material 3 dark backgrounds and message WebView CSS dark blocks with pure #000000 black.",
            "Đổi nền tối Material 3 và giao diện CSS đọc/soạn thư của Gmail sang đen thuần #000000."
    ),
    EXTRA_COMPACT_LIST(
            "extra_compact_list", "feat_extra_compact_list",
            Category.UI, true, true,
            "Extra compact inbox list", "Danh sách hộp thư siêu gọn",
            "Tightens conversation list row padding and vertical spacing so significantly more emails fit on screen.",
            "Thu gọn khoảng đệm dòng hộp thư giúp hiển thị nhiều email hơn trên cùng một màn hình."
    ),
    SQUARE_AVATARS(
            "square_avatars", "feat_square_avatars",
            Category.UI, true, false,
            "Square sender avatars", "Ảnh đại diện người gửi bo vuông",
            "Draws sender photos and letter tiles in the conversation list as classic rounded squares.",
            "Vẽ ảnh đại diện và ô chữ cái người gửi trong hộp thư theo kiểu vuông bo góc cổ điển."
    ),
    MICROG_SUPPORT(
            "microg_support", "feat_microg_support",
            Category.MICROG, true, true,
            "MicroG-RE side-by-side support", "Hỗ trợ MicroG-RE chạy song song",
            "Packages Gmail X0R alongside stock Gmail with MicroG-RE sign-in, push routing, and background sync (no Play Protect bypass).",
            "Cài song song Gmail X0R cạnh Gmail gốc, hỗ trợ đăng nhập MicroG-RE, đẩy thông báo và đồng bộ nền."
    ),
    CHANGE_APP_NAME(
            "change_app_name", "feat_change_app_name",
            Category.SYSTEM, true, true,
            "Custom launcher app name", "Đổi tên ứng dụng trên màn hình chính",
            "Renames the launcher icon label cleanly without altering localized in-app strings.",
            "Đổi tên hiển thị của ứng dụng ngoài màn hình chính mà không ảnh hưởng ngôn ngữ bên trong."
    ),
    DISPLAY_COMFORT(
            "display_comfort", "feat_display_comfort",
            Category.SYSTEM, true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Lọc ánh sáng OLED, Giữ sáng & 120Hz+",
            "Adjustable warm OLED eye-comfort dimmer, Keep Screen Awake, and preferred max display refresh rate.",
            "Lớp dịu mắt OLED tùy chỉnh, giữ màn hình luôn sáng và ưu tiên tần số quét tối đa."
    ),
    FLOATING_PILL_AND_DIAG(
            "floating_pill_and_diag", "feat_floating_pill_and_diag",
            Category.SYSTEM, true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R hub launcher pill and redacted Safe Mode crash diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt không chặn chạm cùng chẩn đoán CrashGuard ẩn danh."
    );

    public enum Category {
        PRIVACY("Privacy & Security", "Riêng tư & Bảo mật", 0xFFEA4335),
        INBOX("Inbox & AI", "Hộp thư & AI", 0xFFFBBC05),
        UI("Theme & Layout", "Giao diện & Bố cục", 0xFF4285F4),
        MICROG("MicroG-RE", "MicroG-RE", 0xFF34A853),
        SYSTEM("Display & System", "Hiển thị & Hệ thống", 0xFF06B6D4);

        public final String en;
        public final String vi;
        public final int accentColor;

        Category(String en, String vi, int accentColor) {
            this.en = en;
            this.vi = vi;
            this.accentColor = accentColor;
        }
    }

    public final String featureId;
    public final String prefKey;
    public final Category category;
    public final boolean defaultEnabled;
    public final boolean requiresRestart;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    GmailPatchFeature(
            String featureId, String prefKey, Category category,
            boolean defaultEnabled, boolean requiresRestart,
            String titleEn, String titleVi, String descEn, String descVi
    ) {
        this.featureId = featureId;
        this.prefKey = prefKey;
        this.category = category;
        this.defaultEnabled = defaultEnabled;
        this.requiresRestart = requiresRestart;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }
}
