// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderPatchFeature.java
// Java / Android API 26+ / 35 Canonical Tinder X0R Feature IDs (1:1 synced with Kotlin TinderFeatureId)

package app.zaxor.extension.tinder;

@SuppressWarnings("unused")
public enum TinderPatchFeature {

    // ---- Swipe & Discovery (6) ----
    UNLIMITED_REWIND(
            "unlimited_rewind",
            "tinder_unlimited_rewind",
            true,
            Section.SWIPE,
            "Unlimited Rewind",
            "Quay lại (Rewind) không giới hạn",
            "Allows rewinding the last swipe on free accounts without paywall or rewarded-ad gates.",
            "Cho phép quay lại thẻ vừa quẹt trên tài khoản thường mà không bị chặn paywall hay bắt xem quảng cáo."
    ),
    DISTANCE_FIRST(
            "distance_first",
            "tinder_distance_first",
            true,
            Section.SWIPE,
            "Distance first on swipe cards",
            "Hiện khoảng cách đầu tiên trên thẻ quẹt",
            "Promotes the Tappy slide containing distance to position 0 on Main & Curated swipe decks.",
            "Đưa trang thông tin khoảng cách lên đầu tiên trên thẻ quẹt (Main & Curated deck)."
    ),
    BLOCK_USER_BUTTON(
            "block_user_button",
            "tinder_block_user_button",
            true,
            Section.SWIPE,
            "Block user button on swipe deck",
            "Nút chặn nhanh ngay trên màn hình quẹt",
            "Repurposes the First Impression button on the swipe deck to open Tinder's native block-user flow.",
            "Biến nút First Impression trên màn hình quẹt thành nút mở luồng chặn người dùng gốc của Tinder."
    ),
    SWIPE_STATS(
            "swipe_stats",
            "tinder_swipe_stats",
            true,
            Section.SWIPE,
            "Swipe session stats & counter",
            "Thống kê phiên quẹt cục bộ",
            "Tracks local offline Likes, Passes, Super Likes, Rewinds, and blocked ads/upsells with zero upload.",
            "Đếm lượt Thích, Bỏ qua, Super Like, Rewind và số quảng cáo/upsell đã chặn hoàn toàn cục bộ."
    ),
    CONFIRM_SUPER_LIKE(
            "confirm_super_like",
            "tinder_confirm_super_like",
            false,
            Section.SWIPE,
            "Confirm before Super Like",
            "Hỏi xác nhận trước khi bấm Super Like",
            "Prompts a quick confirmation dialog when tapping the Super Like button to avoid accidental taps.",
            "Hiện hộp thoại xác nhận nhanh khi bấm nút Super Like để tránh lỡ tay."
    ),
    VERSION_WATERMARK(
            "version_watermark",
            "tinder_version_watermark",
            true,
            Section.SWIPE,
            "Version badge watermark",
            "Gắn nhãn Tinder X0R ở mục phiên bản",
            "Appends a subtle '· Tinder X0R' badge to the App Info version line in Settings.",
            "Hiển thị nhãn '· Tinder X0R' tinh gọn ở dòng phiên bản trong Cài đặt Tinder."
    ),
    DAILY_SWIPE_GUARD(
            "daily_swipe_guard",
            "tinder_daily_swipe_guard",
            false,
            Section.SWIPE,
            "Daily swipe focus guard",
            "Giới hạn lượt quẹt mỗi ngày (Focus Guard)",
            "Alerts you at 80% and 100% of your chosen daily swipe budget with optional +25 snooze.",
            "Nhắc nhở khi đạt 80% và 100% hạn mức quẹt trong ngày, kèm nút gia hạn +25 lượt."
    ),
    MATCH_NOTES_VAULT(
            "match_notes_vault",
            "tinder_match_notes_vault",
            true,
            Section.SWIPE,
            "Match & profile notes vault",
            "Sổ ghi chú hồ sơ & tương hợp ngoại tuyến",
            "Stores up to 100 private offline notes per match with tags and search inside Tinder X0R.",
            "Lưu tối đa 100 ghi chú riêng tư ngoại tuyến theo tên tương hợp và thẻ tìm kiếm ngay trong Tinder X0R."
    ),
    ICEBREAKER_TEMPLATES(
            "icebreaker_templates",
            "tinder_icebreaker_templates",
            true,
            Section.SWIPE,
            "Icebreaker & opener studio",
            "Kho câu mở đầu & trả lời nhanh",
            "Bilingual curated & custom conversation openers with 1-tap sensitive-safe clipboard copy.",
            "Kho câu mở đầu song ngữ kèm tự thêm mẫu riêng, sao chép 1 chạm an toàn vào bộ nhớ tạm."
    ),

    // ---- Ads & Upsells (10) ----
    REMOVE_SWIPE_ADS(
            "remove_swipe_ads",
            "tinder_remove_swipe_ads",
            true,
            Section.ADS,
            "Remove swipe-stack ads",
            "Chặn quảng cáo trên thẻ quẹt",
            "Blocks Google Ads, AdRec card injectors (Main & Curated decks), and Nimbus recs ads.",
            "Chặn quảng cáo Google Ads, thẻ AdRec chèn vào hàng chờ quẹt (Main & Curated) và Nimbus recs."
    ),
    REMOVE_SPONSORED_MESSAGES(
            "remove_sponsored_messages",
            "tinder_remove_sponsored_messages",
            true,
            Section.ADS,
            "Remove sponsored chat messages",
            "Chặn tin nhắn tài trợ trong hộp thư",
            "Suppresses sponsored ad messages (/7214/mat.tinder) in the chat tab without affecting normal observers.",
            "Ẩn tin nhắn quảng cáo tài trợ (/7214/mat.tinder) trong tab tin nhắn, giữ nguyên luồng chat thường."
    ),
    REMOVE_OFFER_PILL(
            "remove_offer_pill",
            "tinder_remove_offer_pill",
            true,
            Section.ADS,
            "Remove offer notification pill",
            "Ẩn thanh khuyến mãi nổi (Offer Pill)",
            "Prevents floating Gold/Platinum promo discount pills from showing on the deck and match list.",
            "Chặn thanh nổi mời mua gói ưu đãi hiện đè trên màn hình quẹt và danh sách tương hợp."
    ),
    REMOVE_PLAN_BANNERS(
            "remove_plan_banners",
            "tinder_remove_plan_banners",
            true,
            Section.ADS,
            "Remove plan banners & upgrade cards",
            "Ẩn banner & thẻ nâng cấp Gold/Platinum/Plus",
            "Removes Gold/Platinum/Plus promo cards across Profile, Settings, Discovery Prefs, and Likes tab CTA.",
            "Ẩn banner mời mua Gold/Platinum/Plus ở Hồ sơ, Cài đặt, Tùy chọn khám phá và nút CTA tab Lượt thích."
    ),
    REMOVE_UPSELL_DIALOGS(
            "remove_upsell_dialogs",
            "tinder_remove_upsell_dialogs",
            true,
            Section.ADS,
            "Remove upsell dialogs",
            "Chặn hộp thoại mời nâng cấp (Upsell)",
            "Dismisses MyLikes Platinum, Boost, Primetime Boost, Headless Purchase, and Secret Admirer upsell popups.",
            "Tự đóng các popup chào mua Platinum Likes, Boost, Primetime Boost, Headless Purchase và Secret Admirer."
    ),
    DISABLE_LIKES_YOU_UPSELL(
            "disable_likes_you_upsell",
            "tinder_disable_likes_you_upsell",
            true,
            Section.ADS,
            "Disable Likes You Gold upsell modal",
            "Chặn modal mời mua Gold ở tab Lượt thích",
            "Blocks the recurring Likes You Gold upsell bottom sheet while keeping normal tab navigation safe.",
            "Chặn bảng dưới mời mua Gold ở mục Lượt thích mà không gây văng app."
    ),
    DISABLE_REWARDED_VIDEO_SHEETS(
            "disable_rewarded_video_sheets",
            "tinder_disable_rewarded_video_sheets",
            true,
            Section.ADS,
            "Disable Watch-an-Ad rewarded video sheets",
            "Chặn bảng xem video quảng cáo nhận thưởng",
            "Dismisses Bouncer and Rewind rewarded-video bottom sheets automatically.",
            "Tự đóng các bảng bắt xem video quảng cáo (Bouncer & Rewind rewarded video)."
    ),
    DISABLE_PAYWALL_FLOW(
            "disable_paywall_flow",
            "tinder_disable_paywall_flow",
            false,
            Section.ADS,
            "Disable paywall flow",
            "Chặn toàn bộ luồng mở Paywall (Nâng cao)",
            "Short-circuits LaunchPaywallFlow screens. Toggle OFF if you ever want to open official upgrade screens.",
            "Chặn luồng mở màn hình Paywall. Tắt công tắc này nếu bạn muốn tự mở trang mua gói chính thức."
    ),
    DISABLE_DYNAMIC_PAYWALL(
            "disable_dynamic_paywall",
            "tinder_disable_dynamic_paywall",
            false,
            Section.ADS,
            "Disable dynamic paywall sheet",
            "Chặn bảng Paywall động (DialogFragment)",
            "Dismisses PaywallDialogFragment popups immediately when triggered.",
            "Đóng ngay hộp thoại Paywall động khi Tinder tự bật lên."
    ),
    DISABLE_CONSENT_PROMPT(
            "disable_consent_prompt",
            "tinder_disable_consent_prompt",
            false,
            Section.ADS,
            "Disable consent (CMP) prompt",
            "Chặn hộp thoại hỏi đồng ý quảng cáo (CMP)",
            "Suppresses automatic TCF/CMP consent popups while still allowing manual opening from Settings.",
            "Chặn popup đồng ý CMP/TCF tự bật lên, vẫn cho mở thủ công trong phần Quyền riêng tư."
    ),

    // ---- Privacy & Stealth (7) ----
    BLOCK_SCREENSHOT_DETECTION(
            "block_screenshot_detection",
            "tinder_block_screenshot_detection",
            true,
            Section.PRIVACY,
            "Block screenshot & screen-recording detection",
            "Chặn phát hiện chụp & quay màn hình",
            "Prevents Tinder from registering Android 14+ ScreenCaptureCallback and Android 15+ ScreenRecordingCallback.",
            "Chặn Tinder đăng ký callback phát hiện chụp ảnh màn hình (Android 14+) và quay màn hình (Android 15+)."
    ),
    GHOST_TYPING_INDICATOR(
            "ghost_typing_indicator",
            "tinder_ghost_typing_indicator",
            true,
            Section.PRIVACY,
            "Ghost typing indicator",
            "Ẩn trạng thái đang nhập tin nhắn",
            "Blocks outgoing typing and room-typing indicator frames over Tinder's Scarlet WebSocket.",
            "Chặn gửi gói tin trạng thái 'đang gõ...' qua WebSocket trong khung chat Tinder."
    ),
    BLOCK_TRACKERS(
            "block_trackers",
            "tinder_block_trackers",
            true,
            Section.PRIVACY,
            "Block ad & attribution trackers",
            "Chặn SDK theo dõi & quảng cáo nền",
            "Strips Ad ID / AdServices / Install Referrer permissions and blocks AppsFlyer & Meta Audience Network init.",
            "Gỡ quyền AD_ID/AdServices/Install Referrer và chặn khởi chạy AppsFlyer cùng Meta Audience Network."
    ),
    SANITIZE_SHARING_LINKS(
            "sanitize_sharing_links",
            "tinder_sanitize_sharing_links",
            true,
            Section.PRIVACY,
            "Sanitize sharing & copied links",
            "Làm sạch liên kết chia sẻ & sao chép",
            "Strips utm_*, fbclid, gclid, af_*, and referral tracking parameters from shared or copied Tinder URLs.",
            "Xóa các tham số theo dõi (utm_*, fbclid, gclid, af_*) khi sao chép hoặc chia sẻ link Tinder."
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock",
            "tinder_biometric_app_lock",
            false,
            Section.PRIVACY,
            "Biometric / PIN app lock",
            "Khóa ứng dụng bằng Sinh trắc học / PIN",
            "Locks Tinder on background resume using BiometricPrompt / salted PBKDF2 PIN (immune to Master Pause).",
            "Khóa Tinder bằng vân tay/khuôn mặt hoặc mã PIN PBKDF2 khi mở lại (không bị Tạm dừng toàn bộ vô hiệu)."
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield",
            "tinder_privacy_recents_shield",
            false,
            Section.PRIVACY,
            "Hide app in Recents (FLAG_SECURE)",
            "Ẩn màn hình trong Đa nhiệm (FLAG_SECURE)",
            "Applies FLAG_SECURE to Tinder windows to blur/black out Recents thumbnails and block screenshots.",
            "Bật cờ FLAG_SECURE cho cửa sổ Tinder để che nội dung trong màn hình Đa nhiệm."
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "tinder_double_back_exit",
            true,
            Section.PRIVACY,
            "Double-back to exit",
            "Bấm Back 2 lần để thoát ứng dụng",
            "Requires pressing Back twice within 2 seconds on the main screen to avoid accidental exits.",
            "Yêu cầu bấm Back 2 lần trong 2 giây ở màn hình chính để tránh thoát nhầm."
    ),

    // ---- Interface & System (12) ----
    FIX_WEBVIEW_PRECONNECT(
            "fix_webview_preconnect",
            "tinder_fix_webview_preconnect",
            true,
            Section.SYSTEM,
            "Fix Google Ads WebView preconnect crash",
            "Sửa lỗi văng app WebView preconnect khi khởi động",
            "Prevents startup IllegalStateException in Google Mobile Ads SDK WebView Profile.preconnect.",
            "Chặn lỗi văng app lúc mở do Google Ads SDK gọi WebView Profile.preconnect sai ngữ cảnh."
    ),
    SPOOF_SIGNATURE(
            "spoof_signature",
            "tinder_spoof_signature",
            true,
            Section.SYSTEM,
            "Spoof signature (Fix push notifications)",
            "Giả lập chữ ký gốc (Sửa lỗi thông báo đẩy FCM)",
            "Answers Tinder's official signing certificate on own-app PackageInfo queries so FCM push works on non-root builds.",
            "Trả về chứng chỉ gốc chính chủ cho truy vấn chữ ký nội bộ để thông báo đẩy FCM hoạt động ổn định (không cần root)."
    ),
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill",
            "tinder_floating_settings_pill",
            true,
            Section.SYSTEM,
            "Floating X0R quick-access pill",
            "Nút nổi X0R truy cập nhanh trung tâm điều khiển",
            "Shows a draggable Obsidian-Flame X0R pill inside MainActivity (zero overlay permission needed).",
            "Hiển thị nút nổi X0R kéo thả ngay trong màn hình chính Tinder (không cần quyền vẽ đè hệ thống)."
    ),
    AMOLED_THEME(
            "amoled_theme",
            "tinder_amoled_theme",
            true,
            Section.SYSTEM,
            "AMOLED pure black theme",
            "Nền đen thuần AMOLED tiết kiệm pin",
            "Applies true #000000 OLED window, status bar, and navigation bar backgrounds when dark mode is active.",
            "Áp dụng nền đen thuần #000000 cho cửa sổ, thanh trạng thái và thanh điều hướng khi dùng chế độ tối."
    ),
    SCREEN_COMFORT_DIMMER(
            "screen_comfort_dimmer",
            "tinder_screen_comfort_dimmer",
            true,
            Section.SYSTEM,
            "Screen comfort & OLED night dimmer",
            "Lọc ánh sáng ấm & giảm sáng màn hình đêm",
            "Overlays a touch-passthrough night comfort tint (0-65% intensity) across Tinder screens.",
            "Phủ lớp lọc dịu mắt ban đêm (chỉnh được 0-65%) xuyên cảm ứng trên mọi màn hình Tinder."
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate",
            "tinder_high_refresh_rate",
            true,
            Section.SYSTEM,
            "120Hz high refresh rate",
            "Bật tần số quét cao 120Hz mượt mà",
            "Requests the display's maximum supported refresh rate mode on every Tinder Activity window.",
            "Ưu tiên tần số quét màn hình cao nhất (90Hz/120Hz) cho các màn hình vuốt thẻ Tinder."
    ),
    DISABLE_HAPTICS(
            "disable_haptics",
            "tinder_disable_haptics",
            false,
            Section.SYSTEM,
            "Disable haptic feedback",
            "Tắt rung phản hồi (Haptics)",
            "Suppresses View haptic feedback and Vibrator pulses during swipes and button presses.",
            "Tắt rung phản hồi khi quẹt thẻ và bấm các nút trong Tinder."
    ),
    KEEP_SCREEN_ON(
            "keep_screen_on",
            "tinder_keep_screen_on",
            false,
            Section.SYSTEM,
            "Keep screen on",
            "Giữ màn hình luôn sáng",
            "Keeps the screen awake while actively browsing Tinder profiles and chats.",
            "Giữ màn hình không tự tắt khi đang lướt hồ sơ hoặc nhắn tin."
    ),
    ORIENTATION_LOCK(
            "orientation_lock",
            "tinder_orientation_lock",
            false,
            Section.SYSTEM,
            "Screen orientation lock",
            "Khóa hướng xoay màn hình",
            "Locks Tinder windows to Portrait, Sensor Portrait, or Full Sensor with reversible restore.",
            "Khóa hướng màn hình Tinder (Dọc / Dọc linh hoạt / Tự do) và tự khôi phục khi tắt."
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs",
            "tinder_crash_handler_logs",
            true,
            Section.SYSTEM,
            "Global crash handler & redacted logs",
            "Bắt lỗi toàn cục & nhật ký chẩn đoán đã ẩn bí mật",
            "Captures redacted crash stack traces and activates CrashGuard Safe Mode after repeated startup crashes.",
            "Ghi lại nhật ký lỗi đã che thông tin nhạy cảm và tự bật Chế độ an toàn nếu văng app liên tiếp."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            "tinder_custom_app_name",
            false,
            Section.SYSTEM,
            "Custom launcher app name",
            "Đổi tên hiển thị ứng dụng (Build-time)",
            "Renames the launcher icon label at patch time (e.g. Tinder X0R).",
            "Đổi tên ứng dụng trên màn hình chính lúc vá APK (ví dụ: Tinder X0R)."
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name",
            "tinder_change_package_name",
            false,
            Section.SYSTEM,
            "Change package name (Side-by-side)",
            "Nhân bản gói cài song song (Build-time)",
            "Renames package ID, custom permissions, and ContentProvider authorities to coexist beside stock Tinder.",
            "Đổi tên gói, quyền tùy chỉnh và provider để cài song song bên cạnh Tinder gốc."
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates",
            "tinder_disable_play_auto_updates",
            false,
            Section.SYSTEM,
            "Disable Play Store auto-updates",
            "Chặn CH Play tự động cập nhật đè (Build-time)",
            "Sets manifest versionCode to Int.MAX_VALUE while restoring the real versionCode to in-app PackageInfo queries.",
            "Đặt versionCode tối đa để CH Play không cập nhật đè, vẫn giữ nguyên versionCode thật cho app."
    );

    public enum Section {
        SWIPE("Swipe & Discovery", "Quẹt & Khám phá"),
        ADS("Ads & Upsells", "Chặn QC & Upsell"),
        PRIVACY("Privacy & Stealth", "Bảo mật & Ẩn danh"),
        SYSTEM("Interface & System", "Giao diện & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String title() {
            return TinderI18n.t(titleEn, titleVi);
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

    TinderPatchFeature(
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
        return TinderI18n.t(titleEn, titleVi);
    }

    public String description() {
        return TinderI18n.t(descEn, descVi);
    }

    public boolean isSecurityCritical() {
        return this == BIOMETRIC_APP_LOCK || this == PRIVACY_RECENTS_SHIELD;
    }

    public boolean isBuildTimeOnly() {
        return this == CUSTOM_APP_NAME || this == CHANGE_PACKAGE_NAME || this == DISABLE_PLAY_AUTO_UPDATES;
    }

    public static TinderPatchFeature fromFeatureId(String id) {
        if (id == null) return null;
        for (TinderPatchFeature f : values()) {
            if (f.featureId.equals(id)) return f;
        }
        return null;
    }
}
