/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderPatchFeature.java

package app.zaxor.extension.tinder;

public enum TinderPatchFeature {
    SETTINGS_HUB("td_settings_hub", "td_settings_hub_on", Section.SETTINGS, "Tinder Aurora Control Hub", "Trung tâm điều khiển Tinder X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Tinder Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Tinder.", true),
    AD_INTERSTITIAL_BLOCKER("td_ad_blocker", "td_ad_blocker_on", Section.DECLUTTER, "Tinder Ad SDK Interstitial Blocker", "Chặn quảng cáo toàn màn hình", "Hooks Meta Audience Network and Google Ad SDK activities to prevent fullscreen ad interruptions.", "Chặn trực tiếp các màn hình quảng cáo Meta Audience Network và Google Ad SDK.", true),
    LINK_SANITIZER("td_link_sanitizer", "td_link_sanitizer_on", Section.PRIVACY, "Tinder Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Tinder.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("td_antiphishing_guard", "td_antiphishing_guard_on", Section.PRIVACY, "Tinder Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Tinder.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("td_telemetry_shield", "td_telemetry_shield_on", Section.PRIVACY, "Tinder Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Tinder.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("td_biometric_lock", "td_biometric_lock_on", Section.PRIVACY, "Tinder Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Tinder behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("td_recents_veil", "td_recents_veil_on", Section.PRIVACY, "Tinder Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Tinder previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("td_flip_panic", "td_flip_panic_on", Section.PRIVACY, "Tinder Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Tinder with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("td_oled_black", "td_oled_black_on", Section.UX, "Tinder OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Tinder.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("td_bedtime_dimmer", "td_bedtime_dimmer_on", Section.UX, "Tinder Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Tinder to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("td_refresh_120hz", "td_refresh_120hz_on", Section.UX, "Tinder High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Tinder.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("td_keep_awake", "td_keep_awake_on", Section.UX, "Tinder Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Tinder.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("td_double_back_exit", "td_double_back_exit_on", Section.UX, "Tinder Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Tinder.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("td_clone_package", "td_clone_package_on", Section.SETUP, "Tinder Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.tinder.x0r ('Tinder X0R') so you can install alongside stock Tinder.", "Đổi tên gói sang com.tinder.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("td_custom_app_name", "td_custom_app_name_on", Section.SETUP, "Tinder Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Tinder's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("td_play_store_shield", "td_play_store_shield_on", Section.SETUP, "Tinder Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Tinder.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    GOLD_PLATINUM_UPSELL_HIDER("td_gold_upsell_hider", "td_gold_upsell_hider_on", Section.DECLUTTER, "Tinder Gold & Platinum Upsell Card Hider", "Ẩn thẻ mời nâng cấp Gold/Platinum", "Hides promotional Gold, Platinum, and Select upsell cards in the discovery stack.", "Dọn sạch thẻ quảng bá nâng cấp Gold/Platinum chen giữa danh sách quẹt.", true),
    SUPERLIKE_ACCIDENT_GUARD("td_superlike_guard", "td_superlike_guard_on", Section.UX, "Tinder Super-Like & Boost Accidental Guard", "Cảnh báo tránh bấm nhầm Super Like", "Helps prevent accidental taps on paid Boost and Super Like upsell prompts.", "Hạn chế thao tác bấm nhầm vào các nút quảng bá Super Like & Boost.", true),
    CHAT_SCAM_LINK_GUARD("td_chat_scam_guard", "td_chat_scam_guard_on", Section.PRIVACY, "Tinder Chat Crypto-Scam & Link Guard", "Cảnh báo link lừa đảo trong chat", "Flags suspicious crypto, shortener, and Punycode phishing URLs offline.", "Phát hiện ngoại tuyến các liên kết giả mạo, tiền ảo hoặc Punycode.", true),
    PROMO_NOISE_FILTER("td_promo_noise_filter", "td_promo_noise_filter_on", Section.DECLUTTER, "Tinder Active Status & Promo Banner Filter", "Ẩn banner nhắc trạng thái & quảng bá", "Hides repetitive active-status and boost notification banners.", "Ẩn các thanh thông báo nhắc bật trạng thái hoạt động và khuyến mãi.", true),
    EMPTY_SPAM_PROFILE_FILTER("td_empty_spam_profile_filter", "td_empty_spam_profile_filter_on", Section.DECLUTTER, "Tinder Empty Bio & Spam Profile Filter", "Lọc hồ sơ trống & spam link", "Flags low-effort empty-bio profiles and spam external handle promotions.", "Đánh dấu và lọc nhanh hồ sơ rác, trống tiểu sử hoặc spam link lạ.", false),
    QUICK_BIO_TRANSLATOR("td_quick_bio_translator", "td_quick_bio_translator_on", Section.UX, "Tinder Quick Bio & Chat Text Helper", "Hỗ trợ chọn & dịch nhanh tiểu sử", "Makes profile bios and chat text selectable for instant one-tap translation.", "Cho phép chọn nhanh chữ trên tiểu sử và tin nhắn để dịch tức thì.", true),
    DISABLE_SHAKE_AUTOPLAY("td_disable_shake_autoplay", "td_disable_shake_autoplay_on", Section.UX, "Tinder Disable Shake Feedback & Loop Auto-Play", "Tắt rung báo lỗi & tự phát video", "Reduces background data and audio noise from auto-playing profile Loops.", "Tắt phản hồi lắc máy và giảm tiêu thụ 4G từ video tự phát.", true),
    STEALTH_LAUNCHER_ALIAS("td_stealth_launcher_alias", "td_stealth_launcher_alias_on", Section.PRIVACY, "Tinder Discreet Privacy App Title Guard", "Chế độ hiển thị kín đáo", "Masks sensitive app titles in Recents alongside the privacy veil for discretion.", "Ẩn thông tin nhạy cảm trên trình đa nhiệm giúp sử dụng kín đáo hơn.", false),
    HIDE_VERIFY_SOCIAL_NAGS("td_hide_verify_social_nags", "td_hide_verify_social_nags_on", Section.DECLUTTER, "Tinder Photo Verify & Social Link Nag Hider", "Ẩn thẻ nhắc liên kết Spotify/IG", "Hides repetitive prompts asking to link Spotify, Instagram, or verify again.", "Tắt các thẻ nhắc liên kết mạng xã hội và xác minh lặp đi lặp lại.", true),
    MUTE_PROFILE_ANTHEMS("td_mute_profile_anthems", "td_mute_profile_anthems_on", Section.UX, "Tinder Profile Anthem & Audio Clip Auto-Mute", "Tự tắt nhạc nền Spotify trên hồ sơ", "Keeps browsing silent by preventing sudden profile anthem audio playback.", "Giữ im lặng khi lướt hồ sơ không bị nhạc nền phát bất ngờ.", true),
    CHAT_COPY_TIMESTAMP("td_chat_copy_timestamp", "td_chat_copy_timestamp_on", Section.UX, "Tinder Chat Text Copy & Timestamp Clarity", "Dễ sao chép tin nhắn & xem giờ gửi", "Improves text selection and message readability inside active match conversations.", "Hỗ trợ chọn sao chép tin nhắn và đọc thời gian gửi rõ ràng hơn.", true),
    HIDE_EXPLORE_RED_DOTS("td_hide_explore_red_dots", "td_hide_explore_red_dots_on", Section.DECLUTTER, "Tinder Top Picks & Explore Red Dot Silencer", "Xóa chấm đỏ câu click ở thanh dưới", "Suppresses distracting red badge dots on Top Picks and Explore navigation tabs.", "Xóa sạch chấm thông báo đỏ ở các tab Top Picks và Khám phá.", true),
    HIDE_EVENT_SWIPENIGHT_BANNERS("td_hide_event_banners", "td_hide_event_banners_on", Section.DECLUTTER, "Tinder Passport & Swipe Night Event Banner Hider", "Ẩn banner sự kiện quảng bá", "Clears promotional Tinder U, Passport, and Swipe Night event cards from home.", "Dọn sạch thẻ sự kiện quảng bá chen vào màn hình quẹt chính.", true),
    REDUCE_CONFETTI_ANIMATIONS("td_reduce_confetti_lag", "td_reduce_confetti_lag_on", Section.UX, "Tinder Match Confetti & Heavy Animation Saver", "Giảm hiệu ứng nặng cho máy mát mượt", "Keeps swiping fluid and cool by trimming heavy particle animations.", "Giảm hiệu ứng pháo giấy nặng giúp máy mát và mượt khi dùng lâu.", false),
    UNMATCH_CONFIRM_SAFETY("td_unmatch_confirm_safety", "td_unmatch_confirm_safety_on", Section.PRIVACY, "Tinder Unmatch & Accidental Action Guard", "Bảo vệ tránh bấm nhầm Unmatch", "Adds extra care around destructive chat and accidental exit gestures.", "Hạn chế thao tác bấm nhầm làm mất cuộc trò chuyện quan trọng.", true),
    BATTERY_GPS_POLLING_GUARD("td_battery_gps_guard", "td_battery_gps_guard_on", Section.PRIVACY, "Tinder Battery-Friendly Foreground Refresh Guard", "Giảm hao pin khi mở ứng dụng lâu", "Pairs OLED dark canvas with conservative foreground power ergonomics.", "Tối ưu hiển thị nền đen và giảm hao pin khi dùng lâu ngoài trời.", true),
    HIDE_BLURRED_LIKES_TEASER("td_hide_blurred_likes_teaser", "td_hide_blurred_likes_teaser_on", Section.DECLUTTER, "Tinder Who-Likes-You Blurred Teaser Hider", "Ẩn thanh mồi nhử trả tiền đầu chat", "Cleans the top of the match list by hiding blurred paywall teaser banners.", "Dọn sạch thanh mồi nhử nâng cấp ở đầu danh sách tin nhắn.", true),
    CHAT_FLAG_SECURE_GUARD("td_chat_flag_secure_guard", "td_chat_flag_secure_guard_on", Section.PRIVACY, "Tinder Private Chat Screen-Capture Guard", "Bảo vệ chống chụp màn hình khung chat", "Reinforces FLAG_SECURE privacy protection across sensitive match conversations.", "Tăng cường lá chắn chống chụp màn hình trong các cuộc trò chuyện riêng tư.", false),
    CLEAN_SWIPE_CARD_FOCUS("td_clean_swipe_card_focus", "td_clean_swipe_card_focus_on", Section.DECLUTTER, "Tinder Clean Swipe Card Badge Declutter", "Ẩn nhãn khuyến mãi che ảnh hồ sơ", "Removes promotional overlay badges that obscure profile photos while swiping.", "Ẩn các huy hiệu quảng bá nổi che khuất ảnh chân dung khi quẹt.", true),
    HIDE_CHAT_STORE_CARDS("td_hide_chat_store_cards", "td_hide_chat_store_cards_on", Section.DECLUTTER, "Tinder Chat Super-Boost & Read-Receipt Store Hider", "Ẩn thẻ bán vật phẩm đầu khung chat", "Clears Super Boost and Read Receipt purchase banners from the chat header.", "Xóa các thẻ mời mua vật phẩm chen ở đầu màn hình tin nhắn.", true),
    MUTE_PROFILE_VIDEO_AUDIO("td_mute_profile_video_audio", "td_mute_profile_video_audio_on", Section.UX, "Tinder Video Profile Audio Silence Guard", "Giữ im lặng clip ngắn trên hồ sơ", "Ensures short video clips inside user profiles stay muted by default.", "Giữ im lặng tuyệt đối khi lướt qua hồ sơ có chèn video ngắn.", true),
    APP_SWITCHER_QUICK_LOCK("td_app_switcher_quick_lock", "td_app_switcher_quick_lock_on", Section.PRIVACY, "Tinder Instant App-Switcher Privacy Lock", "Khóa nhanh khi chuyển sang app khác", "Tightens biometric privacy veil responsiveness when leaving Tinder.", "Tăng độ nhạy màng che riêng tư khi bạn chuyển nhanh sang ứng dụng khác.", false),
    PAYWALL_FLOW_BLOCKER("td_paywall_flow_blocker", "td_paywall_flow_blocker_on", Section.DECLUTTER, "Tinder Paywall Flow Blocker", "Chặn luồng bật Paywall tự động", "Intercepts and cancels forced subscription paywall flow screens before they interrupt swiping.", "Chặn đứng các màn hình ép mua gói thuê bao chen ngang khi đang lướt.", true),
    DYNAMIC_PAYWALL_SHEET_BLOCKER("td_dynamic_paywall_sheet_blocker", "td_dynamic_paywall_sheet_blocker_on", Section.DECLUTTER, "Tinder Dynamic Paywall Sheet Silencer", "Ẩn bảng Paywall động", "Hides dynamic server-driven paywall bottom sheets and promo checkout cards.", "Ẩn các bảng mời nâng cấp động và thẻ thanh toán bật lên từ máy chủ.", true),
    HEADLESS_PURCHASE_BLOCKER("td_headless_purchase_blocker", "td_headless_purchase_blocker_on", Section.DECLUTTER, "Tinder Headless Purchase Upsell Blocker", "Chặn màn hình mua nhanh (Headless)", "Dismisses headless purchase upsell and cross-platform upgrade prompt activities automatically.", "Tự động đóng các màn hình mời mua nhanh và nâng cấp chéo.", true),
    REWARDED_VIDEO_BOUNCER_SILENCER("td_rewarded_video_bouncer_silencer", "td_rewarded_video_bouncer_silencer_on", Section.DECLUTTER, "Tinder Watch-an-Ad & Bouncer Video Silencer", "Chặn bảng xem quảng cáo nhận thưởng", "Blocks Ads-Bouncer rewarded-video paywalls, Watch-an-Ad sheets, and rewarded video modals.", "Chặn các bảng bắt xem video quảng cáo để mở khóa lượt quay lại hoặc thích.", true),
    SWIPE_STACK_ADS_REMOVER("td_swipe_stack_ads_remover", "td_swipe_stack_ads_remover_on", Section.DECLUTTER, "Tinder Main Swipe-Stack Ad Remover", "Xóa thẻ quảng cáo trên chồng thẻ chính", "Hides and auto-dismisses sponsored ad cards injected into the main swipe stack.", "Ẩn và tự động bỏ qua các thẻ quảng cáo chèn vào danh sách quẹt chính.", true),
    CURATED_STACK_ADS_REMOVER("td_curated_stack_ads_remover", "td_curated_stack_ads_remover_on", Section.DECLUTTER, "Tinder Curated Stack Ad Remover", "Xóa quảng cáo trong mục Khám phá (Curated)", "Removes sponsored branded cards and ad overlays inside curated Explore card stacks.", "Loại bỏ thẻ quảng cáo thương hiệu trong các bộ sưu tập Khám phá.", true),
    BOOST_UPSELL_REMOVER("td_boost_upsell_remover", "td_boost_upsell_remover_on", Section.DECLUTTER, "Tinder Boost & Primetime Upsell Remover", "Chặn mời mua Boost & Primetime Boost", "Suppresses Primetime Boost, Auto Top-Up, and FastMatch Boost upsell prompts.", "Dọn sạch các bảng mời mua Boost, Primetime Boost và tự động nạp lượt.", true),
    LIKES_YOU_MYLIKES_UPSELL_REMOVER("td_likes_you_mylikes_upsell_remover", "td_likes_you_mylikes_upsell_remover_on", Section.DECLUTTER, "Tinder Likes You, MyLikes & Platinum Upsell Remover", "Ẩn mời nâng cấp Likes You / Platinum", "Hides Gold Likes You modals, MyLikes upsells, Platinum Likes prompts, and Secret Admirer dialogs.", "Ẩn toàn bộ cửa sổ mời nâng cấp Gold, Platinum, MyLikes và Secret Admirer.", true),
    OFFER_PILL_PLAN_BANNER_REMOVER("td_offer_pill_plan_banner_remover", "td_offer_pill_plan_banner_remover_on", Section.DECLUTTER, "Tinder Offer Pill & Plan Banner Remover", "Xóa viên thuốc ưu đãi & banner gói cước", "Removes floating offer notification pills, subscription plan banners, and countdown upsell bars.", "Xóa viên thuốc thông báo giảm giá và banner quảng cáo gói cước.", true),
    CONSENT_PROMPT_SKIPPER("td_consent_prompt_skipper", "td_consent_prompt_skipper_on", Section.PRIVACY, "Tinder Consent & CMP Nag Skipper", "Bỏ qua bảng hỏi đồng ý (CMP/Consent)", "Auto-dismisses repetitive CMP, TCF, and existing-user consent prompt activities.", "Tự động bỏ qua các màn hình hỏi đồng ý theo dõi CMP/TCF lặp đi lặp lại.", true),
    WEBVIEW_PRECONNECT_BLOCKER("td_webview_preconnect_blocker", "td_webview_preconnect_blocker_on", Section.PRIVACY, "Tinder WebView & Ad Preconnect Guard", "Chặn WebView Preconnect & làm ấm ngầm", "Blocks background ad-SDK WebView preconnect and CustomTabs warmup connections.", "Ngăn SDK quảng cáo tự động kết nối trước (preconnect) và làm ấm trình duyệt ngầm.", true),
    DISTANCE_FIRST_PINNER("td_distance_first_pinner", "td_distance_first_pinner_on", Section.UX, "Tinder Distance-First Card Header", "Đưa khoảng cách lên đầu hồ sơ", "Hoists profile distance to the top of the profile detail header alongside dual-unit km/mi display.", "Đưa thông tin khoảng cách (km/dặm) lên vị trí đầu tiên dễ nhìn nhất trên hồ sơ.", true),
    QUICK_BLOCK_USER_BUTTON("td_quick_block_user_button", "td_quick_block_user_button_on", Section.UX, "Tinder Quick Block User Button", "Thêm nút Chặn nhanh trên hồ sơ", "Adds a one-tap Block User button on profile cards that opens Tinder's native block confirmation sheet.", "Thêm nút Chặn nhanh ngay trên giao diện hồ sơ để chặn người dùng trong 1 chạm.", true),
    UNLIMITED_REWIND_UNLOCKER("td_unlimited_rewind_unlocker", "td_unlimited_rewind_unlocker_on", Section.UX, "Tinder Unlimited Rewind Enhancer", "Mở khóa nút Quay lại (Rewind) liên tục", "Keeps the gamepad Rewind button enabled and visible while suppressing client-side rewind paywalls.", "Giữ nút Quay lại luôn sáng khả dụng và chặn bảng ép nâng cấp khi bấm Quay lại.", true);

    public enum Section {
        SETTINGS("Core Control Hub", "Trung tâm điều khiển"),
        DECLUTTER("Ad-Free & Declutter", "Chặn quảng cáo & Dọn giao diện"),
        PRIVACY("Privacy & Stealth", "Quyền riêng tư & Bảo mật"),
        UX("Appearance & Hardware UX", "Hiển thị & Phần cứng"),
        SETUP("Setup & Coexistence", "Cài đặt & Tương thích");

        public final String en;
        public final String vi;

        Section(String en, String vi) {
            this.en = en;
            this.vi = vi;
        }
    }

    public final String id;
    public final String prefKey;
    public final Section section;
    private final String titleEn;
    private final String titleVi;
    private final String descEn;
    private final String descVi;
    public final boolean defaultEnabled;

    TinderPatchFeature(String id, String prefKey, Section section,
            String titleEn, String titleVi, String descEn, String descVi, boolean defaultEnabled) {
        this.id = id;
        this.prefKey = prefKey;
        this.section = section;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
    }

    public String title(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                titleEn, titleVi);
    }

    public String description(boolean vi) {
        return app.zaxor.aurora.AuroraI18n.localize(
                vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                descEn, descVi);
    }
}
