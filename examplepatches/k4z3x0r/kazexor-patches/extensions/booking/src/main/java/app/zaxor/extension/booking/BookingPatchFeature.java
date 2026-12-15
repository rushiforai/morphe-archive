/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingPatchFeature.java

package app.zaxor.extension.booking;

public enum BookingPatchFeature {
    SETTINGS_HUB("bk_settings_hub", "bk_settings_hub_on", Section.SETTINGS, "Booking Aurora Control Hub", "Trung tâm điều khiển Booking X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Booking Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Booking.", true),
    PROMO_DECLUTTER("bk_promo_declutter", "bk_promo_declutter_on", Section.DECLUTTER, "Booking Travel Promo & Ad Declutter", "Ẩn thẻ quảng cáo du lịch", "Hides sponsored travel banners and intrusive promotional cards during search.", "Ẩn các thẻ khuyến mãi tài trợ và banner quảng cáo khi tìm phòng.", true),
    LINK_SANITIZER("bk_link_sanitizer", "bk_link_sanitizer_on", Section.PRIVACY, "Booking Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Booking.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("bk_antiphishing_guard", "bk_antiphishing_guard_on", Section.PRIVACY, "Booking Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Booking.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("bk_telemetry_shield", "bk_telemetry_shield_on", Section.PRIVACY, "Booking Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Booking.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("bk_biometric_lock", "bk_biometric_lock_on", Section.PRIVACY, "Booking Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Booking behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("bk_recents_veil", "bk_recents_veil_on", Section.PRIVACY, "Booking Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Booking previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("bk_flip_panic", "bk_flip_panic_on", Section.PRIVACY, "Booking Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Booking with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("bk_oled_black", "bk_oled_black_on", Section.UX, "Booking OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Booking.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("bk_bedtime_dimmer", "bk_bedtime_dimmer_on", Section.UX, "Booking Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Booking to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("bk_refresh_120hz", "bk_refresh_120hz_on", Section.UX, "Booking High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Booking.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("bk_keep_awake", "bk_keep_awake_on", Section.UX, "Booking Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Booking.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("bk_double_back_exit", "bk_double_back_exit_on", Section.UX, "Booking Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Booking.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("bk_clone_package", "bk_clone_package_on", Section.SETUP, "Booking Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.booking.x0r ('Booking X0R') so you can install alongside stock Booking.", "Đổi tên gói sang com.booking.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("bk_custom_app_name", "bk_custom_app_name_on", Section.SETUP, "Booking Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Booking's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("bk_play_store_shield", "bk_play_store_shield_on", Section.SETUP, "Booking Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Booking.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    SCREENSHOT_DETECTOR_SILENCER("bk_screenshot_silencer", "bk_screenshot_silencer_on", Section.PRIVACY, "Booking Screenshot Detector Silencer", "Chặn phát hiện chụp màn hình", "Hooks com.booking.debug.screenshot.ScreenshotDetector.start() to stop screenshot reporting.", "Hook trực tiếp ScreenshotDetector.start() để chặn app theo dõi khi chụp giá phòng.", true),
    URGENCY_DARKPATTERN_HIDER("bk_urgency_hider", "bk_urgency_hider_on", Section.DECLUTTER, "Booking Urgency & Scarcity Dark-Pattern Hider", "Ẩn dòng hối thúc đặt phòng giả", "Hides artificial scarcity badges like Only 1 room left and people viewing now.", "Ẩn các dòng tạo áp lực tâm lý giả như Chỉ còn 1 phòng hoặc số người đang xem.", true),
    GENIUS_CROSSSELL_DECLUTTER("bk_genius_crosssell_declutter", "bk_genius_crosssell_declutter_on", Section.DECLUTTER, "Booking Genius & Car/Taxi Cross-Sell Declutter", "Ẩn thẻ chèo kéo thuê xe/taxi", "Removes Genius onboarding banners and airport taxi/car rental cross-sell cards.", "Dọn sạch thẻ mời thuê xe, đặt taxi sân bay và banner Genius thừa thãi.", true),
    PREFERRED_PARTNER_HIDER("bk_preferred_partner_hider", "bk_preferred_partner_hider_on", Section.DECLUTTER, "Booking Sponsored & Preferred Partner Filter", "Ẩn thẻ khách sạn tài trợ đẩy top", "Filters sponsored and paid preferred-partner badges in accommodation search.", "Ẩn các thẻ khách sạn trả tiền quảng cáo đẩy top tìm kiếm.", true),
    RATING_NAG_SILENCER("bk_rating_nag_silencer", "bk_rating_nag_silencer_on", Section.UX, "Booking App Rating & Feedback Nag Silencer", "Tắt hộp thoại nhắc đánh giá 5 sao", "Suppresses repetitive app rating and survey prompts after browsing.", "Tắt các hộp thoại nhắc đánh giá ứng dụng và khảo sát làm phiền.", true),
    TOTAL_PRICE_FIRST_HIGHLIGHT("bk_total_price_highlight", "bk_total_price_highlight_on", Section.UX, "Booking Total-Price-First Focus Guard", "Ưu tiên đối chiếu tổng giá cuối cùng", "Keeps comparison screens clean and awake so taxes and hidden fees stay clear.", "Giữ màn hình so sánh giá phòng rõ ràng không bị che bởi banner phụ.", true),
    OFFLINE_CONFIRMATION_VAULT("bk_offline_confirmation_vault", "bk_offline_confirmation_vault_on", Section.PRIVACY, "Booking Offline Confirmation Privacy Vault", "Két bảo vệ mã đặt phòng ngoại tuyến", "Secures itinerary and booking code views behind Biometric Lock & FLAG_SECURE.", "Bảo vệ màn hình mã xác nhận đặt phòng bằng khóa sinh trắc học.", true),
    HOME_TAB_NOISE_FILTER("bk_home_tab_noise_filter", "bk_home_tab_noise_filter_on", Section.DECLUTTER, "Booking Attractions & Bundle Tab Noise Filter", "Gọn màn hình chính tập trung tìm phòng", "Hides extra attractions and bundle upsell shelves so hotel search stays clean.", "Ẩn các mục bán kèm hoạt động vui chơi để tập trung tìm khách sạn.", true),
    PRICE_DROP_PUSH_SILENCER("bk_price_drop_push_silencer", "bk_price_drop_push_silencer_on", Section.DECLUTTER, "Booking Last-Chance & Price-Drop Nag Silencer", "Tắt banner nhắc giá ảo & Last-Chance", "Suppresses high-pressure price-drop notification opt-in banners.", "Tắt các banner nhắc bật thông báo khuyến mãi gây sốt ruột.", true),
    QUICK_ADDRESS_MAPS_COPY("bk_quick_address_maps_copy", "bk_quick_address_maps_copy_on", Section.UX, "Booking 1-Tap Hotel Address Copy Helper", "Sao chép nhanh địa chỉ sang Maps/Waze", "Makes property addresses easy to copy straight into Google Maps, Waze, or Grab.", "Hỗ trợ sao chép nhanh địa chỉ khách sạn để dán sang bản đồ dẫn đường.", true),
    FREE_CANCEL_FOCUS_GUARD("bk_free_cancel_focus_guard", "bk_free_cancel_focus_guard_on", Section.UX, "Booking Free-Cancellation Clarity Guard", "Làm rõ điều kiện Hủy phòng miễn phí", "Keeps policy and cancellation terms readable without overlapping promo banners.", "Giữ rõ thông tin hủy phòng miễn phí không bị banner khuyến mãi che.", true),
    INAPP_SURVEY_SILENCER("bk_inapp_survey_silencer", "bk_inapp_survey_silencer_on", Section.DECLUTTER, "Booking Travel-Credit & Survey Popup Silencer", "Tắt pop-up khảo sát khi xem ảnh phòng", "Blocks distracting survey sheets while inspecting room photos and reviews.", "Tắt hộp thoại khảo sát chen ngang lúc đang xem ảnh phòng.", true),
    HIDE_TOP_SERVICE_CHIPS("bk_hide_top_service_chips", "bk_hide_top_service_chips_on", Section.DECLUTTER, "Booking Flights & Rental Car Top Chip Declutter", "Thu gọn chip Vé máy bay/Thuê xe", "Trims extra vertical service chips so hotel search takes center stage.", "Thu gọn hàng dịch vụ phụ giúp khung tìm phòng rộng rãi hơn.", false),
    HIDE_FILTER_PROMO_BANNERS("bk_hide_filter_promos", "bk_hide_filter_promos_on", Section.DECLUTTER, "Booking Inline Search Promo Banner Cleaner", "Dọn banner chèn giữa kết quả tìm", "Clears promotional info banners inserted between hotel search results.", "Ẩn các banner giới thiệu chen ngang danh sách khách sạn.", true),
    DISABLE_MAP_SCROLL_LAG("bk_disable_map_scroll_lag", "bk_disable_map_scroll_lag_on", Section.UX, "Booking Smooth Search List Scroll Ergonomics", "Cuộn danh sách khách sạn mượt 120Hz", "Keeps rapid scrolling through large hotel lists responsive at peak refresh rate.", "Giữ thao tác cuộn nhanh danh sách phòng mượt mà ít giật lag.", true),
    CHECKOUT_ACCIDENTAL_BACK("bk_checkout_accidental_back", "bk_checkout_accidental_back_on", Section.PRIVACY, "Booking Checkout Accidental-Back Protection", "Chống bấm nhầm Back khi nhập thông tin", "Protects multi-step booking checkout forms from accidental Back exits.", "Bảo vệ màn hình điền thông tin đặt phòng không bị thoát nhầm.", true),
    HIDE_LOYALTY_PRICE_POPUPS("bk_hide_loyalty_popups", "bk_hide_loyalty_popups_on", Section.DECLUTTER, "Booking Price-Match & Loyalty Popup Hider", "Ẩn pop-up hạng thành viên che phòng", "Clears promotional loyalty-tier and price-match popups over hotel listings.", "Xóa các hộp thoại quảng bá hạng thành viên che mất danh sách phòng.", true),
    CLEAN_HOTEL_SHARE_URL("bk_clean_hotel_share_url", "bk_clean_hotel_share_url_on", Section.PRIVACY, "Booking Clean Hotel Share Link Sanitizer", "Gỡ chuỗi aid/label/sid khi gửi link phòng", "Strips long aid, label, and sid tracking parameters from shared property URLs.", "Làm gọn và gỡ sạch mã theo dõi khi gửi link khách sạn cho bạn bè.", true),
    CHECKIN_AWAKE_COPY_GUARD("bk_checkin_awake_copy_guard", "bk_checkin_awake_copy_guard_on", Section.UX, "Booking Check-In Screen-Awake & Copy Guard", "Giữ sáng & dễ copy mã nhận phòng", "Keeps booking confirmation details awake and readable at hotel reception desks.", "Giữ màn hình sáng ổn định khi xuất trình mã đặt phòng tại quầy lễ tân.", true),
    HIDE_SECRET_DEALS_FOOTER("bk_hide_secret_deals_footer", "bk_hide_secret_deals_footer_on", Section.DECLUTTER, "Booking Sign-In Secret Deals Sticky Footer Hider", "Xóa thanh mời đăng nhập dính dưới đáy", "Removes the sticky Sign-In for Secret Deals bar blocking filter controls.", "Xóa thanh quảng bá dính cứng dưới đáy làm che mất nút lọc phòng.", true),
    HIDE_RECENTLY_VIEWED_TRAIL("bk_hide_recently_viewed", "bk_hide_recently_viewed_on", Section.PRIVACY, "Booking Recently Viewed Hotels Privacy Hider", "Ẩn lịch sử khách sạn vừa xem", "Hides recently viewed accommodation cards from the home screen for privacy.", "Ẩn danh sách phòng vừa tìm khỏi trang chủ để giữ riêng tư.", false),
    CHECKIN_DATE_CLARITY_FOCUS("bk_checkin_date_clarity", "bk_checkin_date_clarity_on", Section.UX, "Booking High-Contrast Check-In Date Clarity", "Làm rõ ngày nhận/trả phòng tránh đặt nhầm", "Improves date readability on dark OLED themes when booking trips quickly.", "Tăng độ rõ nét ngày nhận và trả phòng trên giao diện tối.", true);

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

    BookingPatchFeature(String id, String prefKey, Section section,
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

    public String title(boolean vi) { return vi ? titleVi : titleEn; }
    public String description(boolean vi) { return vi ? descVi : descEn; }
}
