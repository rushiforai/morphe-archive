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
    CHECKIN_DATE_CLARITY_FOCUS("bk_checkin_date_clarity", "bk_checkin_date_clarity_on", Section.UX, "Booking High-Contrast Check-In Date Clarity", "Làm rõ ngày nhận/trả phòng tránh đặt nhầm", "Improves date readability on dark OLED themes when booking trips quickly.", "Tăng độ rõ nét ngày nhận và trả phòng trên giao diện tối.", true),
    INCOGNITO_CLIPBOARD("bk_incognito_clipboard", "bk_incognito_clipboard_on", Section.PRIVACY, "Booking Incognito Clipboard URL Auto-Cleaner", "Tự làm sạch link Booking trong bộ nhớ tạm", "Automatically strips aid, label, sid, srpvid, chal_t, force_referer, and utm_* tracking parameters from copied Booking URLs.", "Tự động gỡ mã theo dõi aid, label, sid, srpvid, chal_t khỏi đường dẫn Booking vừa sao chép.", true),
    TRAVEL_PRICE_TAXI_STUDIO("bk_travel_price_taxi_studio", "bk_travel_price_taxi_studio_on", Section.UX, "Booking Travel Price, Tax & Show-Taxi Studio", "Trạm Tính Thuế Phòng, Đổi Tiền & Thẻ Địa Chỉ Taxi", "Unlocks the offline 35-currency & VAT/city-tax calculator, m²/sq ft & km/mi converter, Check-In Brightness Boost, and Full-Screen Show-Taxi-Driver Card.", "Mở trạm quy đổi 35 ngoại tệ & tính tổng giá sau thuế/phí ngoại tuyến, đổi m²/sq ft, tăng sáng quầy lễ tân và thẻ chữ lớn đưa tài xế taxi.", true),
    ALL_INCLUSIVE_PRICE_DISPLAY("bk_all_inclusive_price", "bk_all_inclusive_price_on", Section.UX, "All-Inclusive Total Rate Up Front", "Hiện tổng giá gồm thuế/phí ngay lập tức", "Surfaces the all-inclusive total price (with taxes and excluded charges) directly in hotel price models.", "Ưu tiên hiển thị tổng giá cuối cùng đã bao gồm thuế và phụ phí ngay khi xem phòng.", true),
    PER_NIGHT_PRICE_DISPLAY("bk_per_night_price", "bk_per_night_price_on", Section.UX, "Per-Night Rate Breakdown", "Hiển thị giá trung bình mỗi đêm", "Enables Booking's native per-night rate display variant on multi-night searches.", "Bật chế độ hiển thị giá mỗi đêm trên các tìm kiếm nhiều ngày.", true),
    CROSSED_OUT_PRICE_AUDIT("bk_crossed_out_audit", "bk_crossed_out_audit_on", Section.UX, "Crossed-Out Discount Authenticity Audit", "Kiểm định giá gạch ngang thật hay ảo", "Audits strikethrough prices against net all-inclusive totals to flag inflated discount anchors.", "Đối chiếu giá gốc gạch ngang với tổng giá thực sau thuế để phát hiện giảm giá ảo.", true),
    MULTI_SITE_PRICE_COMPARE("bk_multi_site_compare", "bk_multi_site_compare_on", Section.UX, "Multi-Site Hotel Rate Comparison", "So sánh giá phòng đa nền tảng", "Adds 1-tap rate comparison shortcuts for Google Hotels, Agoda, and Trivago inside the Property Inspector.", "Thêm nút so sánh giá 1 chạm sang Google Hotels, Agoda và Trivago trong bảng Soi Phòng.", true),
    LOCAL_PRICE_WATCH("bk_local_price_watch", "bk_local_price_watch_on", Section.UX, "Local Hotel Rate Watch Ledger", "Sổ theo dõi biến động giá phòng", "Automatically records local price snapshots for visited hotels and highlights price drops or hikes.", "Tự động lưu lịch sử giá các khách sạn đã xem và báo tỷ lệ tăng/giảm khi xem lại.", true),
    HOTEL_DIRECT_CONTACT("bk_hotel_direct_contact", "bk_hotel_direct_contact_on", Section.UX, "Direct Hotel Contact & Maps Finder", "Tìm liên hệ & website trực tiếp khách sạn", "Provides 1-tap lookup for a hotel's official website, phone number, and exact GPS pin on Google Maps.", "Mở nhanh website chính thức, số điện thoại và tọa độ GPS trực tiếp của khách sạn.", true),
    NEWEST_REVIEWS_FIRST("bk_newest_reviews_first", "bk_newest_reviews_first_on", Section.UX, "Chronological Newest-First Reviews", "Ưu tiên đánh giá mới nhất lên đầu", "Prioritizes chronological newest-first guest review inspection so recent property issues are never buried.", "Ưu tiên sắp xếp và kiểm tra các đánh giá mới nhất để tránh bị che giấu lỗi gần đây.", true),
    RECENT_RATING_INSPECTOR("bk_recent_rating_inspector", "bk_recent_rating_inspector_on", Section.UX, "Recent Rating & Trend Inspector", "Phân tích điểm đánh giá gần đây", "Evaluates Bayesian-adjusted rating confidence and provides 1-tap recent external review checks.", "Tính điểm đánh giá hiệu chỉnh theo cỡ mẫu và đối chiếu xu hướng đánh giá gần nhất.", true),
    REVIEW_TRUST_AUDIT("bk_review_trust_audit", "bk_review_trust_audit_on", Section.UX, "Guest Review Reliability Audit", "Kiểm định độ tin cậy đánh giá", "Flags low-sample scores and statistical rating drift inside the Property Inspector.", "Cảnh báo khách sạn ít đánh giá hoặc điểm lệch bất thường trong bảng Soi Phòng.", true),
    REMEMBER_RESULT_SORT("bk_remember_result_sort", "bk_remember_result_sort_on", Section.UX, "Persistent Search Sort Memory", "Tự động ghi nhớ thứ tự sắp xếp tìm kiếm", "Remembers your chosen search result sort order and restores it automatically on new searches.", "Ghi nhớ kiểu sắp xếp kết quả bạn hay dùng và tự áp dụng cho các lần tìm sau.", true),
    STAYS_ONLY_MODE("bk_stays_only_mode", "bk_stays_only_mode_on", Section.DECLUTTER, "Stays-Only Focused Navigation", "Chế độ chỉ tập trung Chỗ nghỉ (Stays)", "Hides Flights, Car Rentals, Taxis, and Attractions from the home vertical navigation bar.", "Ẩn các tab Vé máy bay, Thuê xe, Taxi và Vui chơi khỏi thanh điều hướng trang chủ.", false),
    HIDE_INSURANCE_OFFERS("bk_hide_insurance_offers", "bk_hide_insurance_offers_on", Section.DECLUTTER, "Checkout Insurance Upsell Blocker", "Ẩn thẻ chào mua bảo hiểm du lịch", "Suppresses travel and cancellation insurance upsell cards inside the booking flow.", "Ẩn các thẻ mời mua bảo hiểm du lịch và bảo hiểm hủy phòng khi đặt phòng.", true),
    LABEL_PREFERRED_PROPERTIES("bk_label_preferred_props", "bk_label_preferred_props_on", Section.DECLUTTER, "Preferred Partner Transparency Tag", "Gắn nhãn minh bạch đối tác trả phí", "Surfaces clear transparency tags in the Property Inspector when a hotel pays extra Preferred/Preferred Plus commission.", "Hiển thị nhãn cảnh báo rõ khi khách sạn trả thêm hoa hồng Preferred để đẩy top.", true),
    DISABLE_STARTUP_PROMOTIONS("bk_disable_startup_promos", "bk_disable_startup_promos_on", Section.DECLUTTER, "Cold-Start Promo & Onboarding Blocker", "Chặn pop-up quảng cáo lúc mới mở app", "Blocks full-screen startup promotional sheets and push-consent onboarding nags.", "Chặn các màn hình khuyến mãi và bảng xin quyền thông báo chen ngang lúc khởi động.", true),
    UPDATE_PROMPT_SILENCER("bk_update_prompt_silencer", "bk_update_prompt_silencer_on", Section.DECLUTTER, "In-App Update Prompt Silencer", "Chặn hộp thoại ép cập nhật trong app", "Suppresses Booking's in-app update dialogs and web update banners.", "Chặn hộp thoại nhắc cập nhật ứng dụng và biểu ngữ ép nâng cấp của Booking.", true),
    OPEN_LINKS_EXTERNAL_BROWSER("bk_open_links_browser", "bk_open_links_browser_on", Section.UX, "External System Browser Router", "Mở liên kết ngoài bằng trình duyệt mặc định", "Routes non-payment Custom Tabs links directly to your default external browser after stripping trackers.", "Chuyển hướng liên kết ngoài sang trình duyệt mặc định của máy sau khi lọc mã theo dõi.", false),
    FOLLOW_SYSTEM_THEME("bk_follow_system_theme", "bk_follow_system_theme_on", Section.UX, "Adaptive System Dark/Light Theme Sync", "Tự động đồng bộ Giao diện Sáng/Tối hệ thống", "Synchronizes Booking's dark and light mode directly with Android's system-wide theme setting.", "Đồng bộ tự động chế độ Sáng/Tối của Booking theo cài đặt giao diện hệ thống Android.", true),
    UNRESTRICTED_SCREENSHOTS("bk_unrestricted_screenshots", "bk_unrestricted_screenshots_on", Section.PRIVACY, "Unrestricted Screenshot Capture", "Cho phép chụp màn hình không giới hạn", "Clears FLAG_SECURE restrictions and silences screenshot detection unless Privacy Veil is enabled.", "Gỡ chặn chụp màn hình và tắt cảnh báo chụp màn hình khi không bật Che đa nhiệm.", true),
    REMOVE_MICROPHONE_ACCESS("bk_remove_mic_permission", "bk_remove_mic_permission_on", Section.PRIVACY, "Microphone Permission Revoker", "Gỡ quyền truy cập Micro", "Removes android.permission.RECORD_AUDIO from AndroidManifest.xml at patch time.", "Gỡ bỏ hoàn toàn quyền ghi âm Micro khỏi tệp kê khai ứng dụng.", false),
    REMOVE_UNNEEDED_PERMISSIONS("bk_remove_unneeded_perms", "bk_remove_unneeded_perms_on", Section.PRIVACY, "Unnecessary Permissions Sanitizer", "Dọn sạch quyền thừa không cần thiết", "Strips ad-services, screen-recording detection, phone state, calendar, and boot permissions from AndroidManifest.xml.", "Gỡ bỏ hàng loạt quyền quảng cáo, phát hiện quay màn hình và quyền thừa khỏi ứng dụng.", false),
    MICROG_GMSCORE_BRIDGE("bk_microg_gmscore_bridge", "bk_microg_gmscore_bridge_on", Section.SETUP, "MicroG & GmsCore Compatibility Bridge", "Cầu nối tương thích MicroG / GmsCore", "Routes Google Play Services authorities to MicroG/GmsCore for de-Googled and Huawei devices.", "Định tuyến dịch vụ Google sang MicroG/GmsCore cho máy không có Google Play Services.", false),
    GEO_PRICING_SHIELD("bk_geo_pricing_shield", "bk_geo_pricing_shield_on", Section.PRIVACY, "Geo-Pricing & Country Privacy Shield", "Ẩn quốc gia thật chống tăng giá theo vùng", "Overrides Booking's internal UserLocation country code and US-pricing checks with a configurable region to mitigate geo-based price markups.", "Giả lập mã quốc gia nội bộ trong UserLocation & PriceMode để hạn chế bị đội giá theo vị trí.", false);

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

        public String title(boolean isVi) {
            return app.zaxor.aurora.AuroraI18n.localize(
                    isVi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                    en, vi);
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
