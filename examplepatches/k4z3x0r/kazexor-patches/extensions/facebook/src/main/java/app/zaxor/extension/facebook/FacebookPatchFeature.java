/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookPatchFeature.java
// Java / Android API 26+ / Clean-Room Facebook 589 feature catalog (24 modular patches)

package app.zaxor.extension.facebook;

public enum FacebookPatchFeature {
    SETTINGS_HUB("fb_settings_hub", "fb_settings_hub", true, Section.SETUP,
            "Trung tâm điều khiển Aurora", "Aurora Control Hub",
            "Gắn mục cài đặt Facebook X0R độc quyền trong Cài đặt Facebook và phím tắt màn hình chính.",
            "Installs the exclusive Facebook X0R entry inside Facebook Settings and a launcher shortcut."),
    EXTERNAL_BROWSER("fb_external_browser", "fb_external_browser", false, Section.PRIVACY,
            "Mở liên kết bằng trình duyệt ngoài", "Open links in external browser",
            "Bỏ qua trình duyệt nội bộ Facebook (BrowserLite) và mở thẳng trình duyệt mặc định sau khi làm sạch link.",
            "Bypasses Facebook's in-app BrowserLite and opens cleaned URLs in your default browser."),
    LINK_TRACKING_STRIPPER("fb_link_tracking_stripper", "fb_link_tracking_stripper", true, Section.PRIVACY,
            "Gỡ mã theo dõi liên kết (fbclid / utm)", "Strip tracking parameters (fbclid / utm)",
            "Giải nén liên kết l.facebook.com và xóa sạch fbclid, utm_*, mibextid trước khi mở hoặc sao chép.",
            "Unwraps l.facebook.com link shims and strips fbclid, utm_*, and mibextid tracking parameters."),
    ANTIPHISHING_GUARD("fb_antiphishing_guard", "fb_antiphishing_guard", true, Section.PRIVACY,
            "Lá chắn chống lừa đảo & Punycode", "Anti-phishing & Punycode shield",
            "Cảnh báo ngoại tuyến tên miền giả mạo (xn--), địa chỉ IP trần và đường dẫn mạo danh ngân hàng/Meta.",
            "Warns offline on Punycode (xn--), raw IP hosts, and bank/Meta lookalike links."),
    TELEMETRY_SHIELD("fb_telemetry_shield", "fb_telemetry_shield", false, Section.PRIVACY,
            "Khiên chặn đo lường & theo dõi", "Telemetry & analytics shield",
            "Giảm tải thu thập hành vi nền và gỡ các cờ theo dõi khỏi liên kết chia sẻ.",
            "Suppresses background analytics beacons and strips tracking flags from outbound links."),
    BIOMETRIC_APP_LOCK("fb_biometric_app_lock", "fb_biometric_app_lock", false, Section.PRIVACY,
            "Khóa sinh trắc học & mã PIN", "Biometric & PIN app lock",
            "Bảo vệ Facebook bằng vân tay, khuôn mặt hoặc mã PIN kèm màn chắn FLAG_SECURE tự khóa khi rời app.",
            "Protects Facebook behind an API 29+ BiometricPrompt / device PIN curtain with FLAG_SECURE."),
    RECENTS_PRIVACY_VEIL("fb_recents_privacy_veil", "fb_recents_privacy_veil", false, Section.PRIVACY,
            "Che màn hình đa nhiệm & chống chụp lén", "Recents & capture privacy veil",
            "Gắn cờ FLAG_SECURE để làm trống bản xem trước Facebook trong màn hình đa nhiệm.",
            "Applies FLAG_SECURE to blank Facebook previews in Android Recents and block screen capture."),
    FLIP_TO_HIDE_PANIC("fb_flip_to_hide_panic", "fb_flip_to_hide_panic", false, Section.PRIVACY,
            "Úp máy che màn hình khẩn cấp", "Flip-to-hide panic veil",
            "Úp điện thoại xuống bàn để tự động bật màn che riêng tư tức thì.",
            "Placing the phone face-down automatically triggers an instant privacy curtain."),
    SPONSORED_FILTER("fb_sponsored_filter", "fb_sponsored_filter", false, Section.FEED,
            "Lọc bài viết Được tài trợ (Quảng cáo)", "Hide Sponsored feed posts",
            "Ẩn tự động các thẻ bài viết Được tài trợ và đối tác trả phí trên bảng tin.",
            "Automatically hides Sponsored and Paid Partnership cards in the main feed."),
    META_AI_PURGE("fb_meta_ai_purge", "fb_meta_ai_purge", false, Section.FEED,
            "Ẩn bề mặt Meta AI", "Hide Meta AI surfaces",
            "Ẩn thanh gợi ý Meta AI, vòng tròn nổi và thẻ tóm tắt AI trong bảng tin và tìm kiếm.",
            "Hides Meta AI search prompts, floating rings, and AI summary cards."),
    PYMK_HIDER("fb_pymk_hider", "fb_pymk_hider", false, Section.FEED,
            "Ẩn gợi ý Những người bạn có thể biết", "Hide People You May Know",
            "Ẩn các băng chuyền gợi ý kết bạn xuất hiện xen giữa bảng tin.",
            "Hides People You May Know friend suggestion carousels in the feed."),
    REELS_STORIES_HIDER("fb_reels_stories_hider", "fb_reels_stories_hider", false, Section.FEED,
            "Ẩn kệ Reels & Tin (Story)", "Hide Reels & Stories shelves",
            "Ẩn kệ video ngắn Reels và Tin trên bảng tin để tập trung đọc bài viết.",
            "Hides Reels and Stories shelves in the feed for distraction-free browsing."),
    KEYWORD_FILTER("fb_keyword_filter", "fb_keyword_filter", false, Section.FEED,
            "Lọc bài viết theo từ khóa tùy chỉnh", "Custom feed keyword filter",
            "Ẩn các bài viết chứa từ khóa bạn muốn né (cách nhau bằng dấu phẩy).",
            "Hides feed cards matching your comma-separated muted keyword list."),
    BADGE_PROMO_SILENCER("fb_badge_promo_silencer", "fb_badge_promo_silencer", false, Section.FEED,
            "Ẩn chấm đỏ & banner quảng bá", "Hide tab badges & promo banners",
            "Dọn sạch chấm đỏ thông báo và biểu ngữ nhắc nâng cấp trên thanh điều hướng.",
            "Suppresses red notification dots and promotional banners on navigation tabs."),
    OLED_BLACK("fb_oled_black", "fb_oled_black", false, Section.MEDIA_UX,
            "Nền đen thuần OLED (#000000)", "OLED pure black canvas",
            "Chuyển nền tối sang đen tuyệt đối #000000 giúp tiết kiệm pin màn hình AMOLED.",
            "Applies a true #000000 pure black canvas and system bars in dark mode."),
    BEDTIME_DIMMER("fb_bedtime_dimmer", "fb_bedtime_dimmer", false, Section.MEDIA_UX,
            "Màng lọc ấm dịu mắt ban đêm", "Bedtime warm screen dimmer",
            "Phủ lớp lọc ánh sáng xanh dịu mắt có thể chỉnh cường độ khi lướt đêm.",
            "Applies an adjustable warm night-reading dimmer overlay."),
    REFRESH_120HZ("fb_refresh_120hz", "fb_refresh_120hz", false, Section.MEDIA_UX,
            "Mở khóa tần số quét cao (90/120Hz)", "High refresh rate unlocker",
            "Yêu cầu màn hình duy trì tần số quét cao nhất khi cuộn bảng tin Facebook.",
            "Requests the highest supported display refresh rate for buttery-smooth scrolling."),
    KEEP_SCREEN_AWAKE("fb_keep_screen_awake", "fb_keep_screen_awake", false, Section.MEDIA_UX,
            "Giữ sáng màn hình khi đọc & xem", "Keep screen awake",
            "Ngăn màn hình tự tắt khi đang đọc bài dài hoặc xem video.",
            "Prevents the display from sleeping while reading long posts or watching video."),
    VIDEO_AUDIO_GUARD("fb_video_audio_guard", "fb_video_audio_guard", false, Section.MEDIA_UX,
            "Tự tắt tiếng video & trần âm lượng", "Video auto-mute & volume ceiling",
            "Giảm âm lượng đột ngột của video tự phát trên bảng tin để bảo vệ tai.",
            "Caps sudden media volume spikes while scrolling auto-playing feed videos."),
    DOOMSCROLL_GUARD("fb_doomscroll_guard", "fb_doomscroll_guard", false, Section.MEDIA_UX,
            "Nhắc nghỉ ngơi chống lướt quá đà", "Doomscroll break reminder",
            "Hiển thị lời nhắc nhẹ khi bạn lướt Facebook liên tục vượt ngưỡng đặt trước.",
            "Displays a gentle focus break reminder after continuous browsing."),
    DOUBLE_BACK_EXIT("fb_double_back_exit", "fb_double_back_exit", false, Section.MEDIA_UX,
            "Bấm Quay lại 2 lần để thoát", "Double-back exit confirmation",
            "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm ứng dụng.",
            "Requires pressing Back twice within 2 seconds to avoid accidental exits."),
    CLONE_PACKAGE("fb_clone_package", "fb_clone_package", false, Section.SETUP,
            "Cài song song (Nhân bản gói)", "Side-by-side clone package",
            "Đổi gói cài đặt sang com.facebook.katana.x0r để dùng song song với bản gốc.",
            "Renames package to com.facebook.katana.x0r for side-by-side installation."),
    CUSTOM_APP_NAME("fb_custom_app_name", "fb_custom_app_name", false, Section.SETUP,
            "Đổi tên ứng dụng tùy chỉnh", "Custom launcher label",
            "Đổi tên hiển thị của Facebook ngoài màn hình chính.",
            "Changes Facebook's launcher display name."),
    PLAY_STORE_SHIELD("fb_play_store_shield", "fb_play_store_shield", false, Section.SETUP,
            "Chặn tự cập nhật từ CH Play", "Play Store update shield",
            "Đặt mã phiên bản tối đa để CH Play không tự ghi đè bản Facebook đã vá.",
            "Sets max versionCode so Google Play Store does not overwrite your patched Facebook."),
    SCREENSHOT_DETECTOR_SHIELD("fb_screenshot_detector_shield", "fb_screenshot_detector_shield_on", true, Section.PRIVACY,
            "Chặn phát hiện chụp màn hình", "Facebook Marketplace & Ads Screenshot Shield",
            "Chặn module phát hiện chụp màn hình trên Marketplace và quảng cáo Facebook.",
            "Hooks FBMarketplaceScreenshotDetectorModule.startObserving and addListener to prevent screenshot reporting."),
    SUGGESTED_GROUPS_DECLUTTER("fb_suggested_groups_declutter", "fb_suggested_groups_declutter_on", true, Section.FEED,
            "Ẩn gợi ý nhóm & bài viết", "Facebook Suggested Feed & Groups Declutter",
            "Ẩn các thẻ Gợi ý cho bạn và Nhóm bạn có thể thích khỏi bảng tin.",
            "Filters Suggested for you and Groups you might like algorithmic cards from the timeline."),
    AUTO_REFRESH_GUARD("fb_auto_refresh_guard", "fb_auto_refresh_guard_on", false, Section.MEDIA_UX,
            "Chống tự tải lại bảng tin", "Facebook Auto-Refresh Resume Guard",
            "Giữ nguyên vị trí bài đang đọc khi quay lại ứng dụng từ nền.",
            "Preserves your reading scroll position when returning to Facebook from background apps."),
    QUICK_TEXT_COPY("fb_quick_text_copy", "fb_quick_text_copy_on", true, Section.MEDIA_UX,
            "Mở khóa sao chép bình luận & bài viết", "Facebook Comment & Post Quick Copy",
            "Cho phép bôi đen và sao chép nội dung chữ trên bình luận và bài viết.",
            "Enables native text selection across comments and posts for effortless copying."),
    REELS_AUTO_MUTE("fb_reels_auto_mute", "fb_reels_auto_mute_on", false, Section.MEDIA_UX,
            "Tự hạ âm thanh Reels & Story", "Facebook Story & Reels Auto-Mute Guard",
            "Kiểm soát âm lượng đột ngột khi lướt Reels và Story.",
            "Keeps sudden Reels and Story audio tame when scrolling in quiet environments."),
    FORCE_HD_PHOTO("fb_force_hd_photo", "fb_force_hd_photo_on", true, Section.MEDIA_UX,
            "Ép xem & tải ảnh chất lượng HD gốc", "Facebook Force HD Photo & Upload Quality",
            "Ưu tiên hiển thị và tải lên ảnh chất lượng HD gốc không bị nén mờ.",
            "Prefers high-resolution photo viewing and crisp upload quality on Wi-Fi and mobile data."),
    STEALTH_TYPING_STORY_SEEN("fb_stealth_typing_story_seen", "fb_stealth_typing_story_seen_on", false, Section.PRIVACY,
            "Xem Story & bình luận ẩn dấu vết", "Facebook Story & Comment Stealth Guard",
            "Hạn chế gửi trạng thái đã xem Story và đang nhập khi tương tác.",
            "Minimizes seen and typing presence leaks while viewing Stories and browsing comments."),
    DISABLE_SWIPE_CAMERA_REELS("fb_disable_swipe_camera_reels", "fb_disable_swipe_camera_reels_on", false, Section.MEDIA_UX,
            "Khóa vuốt nhầm mở Camera/Reels", "Facebook Disable Accidental Swipe-to-Camera & Reels",
            "Ngăn thao tác vuốt ngang nhầm tay mở Camera hoặc Reels.",
            "Prevents accidental horizontal swipes from opening Camera or Reels unexpectedly."),
    COMMENT_SORT_NEWEST("fb_comment_sort_newest", "fb_comment_sort_newest_on", true, Section.FEED,
            "Mặc định sắp xếp bình luận mới nhất", "Facebook Default Newest Comment Sort",
            "Ưu tiên hiển thị bình luận mới nhất thay vì lọc Phù hợp nhất.",
            "Prioritizes chronological newest comments instead of filtered Most Relevant sorting."),
    SEARCH_SUGGEST_CLEANER("fb_search_suggest_cleaner", "fb_search_suggest_cleaner_on", true, Section.FEED,
            "Ẩn gợi ý tìm kiếm thừa thãi", "Facebook Search Auto-Suggest & History Cleaner",
            "Giảm gợi ý tìm kiếm thừa và giữ giao diện tìm kiếm gọn sạch.",
            "Reduces People Also Search For prompts and keeps the search surface clutter-free."),
    HIDE_ACTIVE_ONLINE_BAR("fb_hide_active_online_bar", "fb_hide_active_online_bar_on", false, Section.PRIVACY,
            "Ẩn thanh bạn bè đang Online", "Facebook Active Now Bar & Green Dot Hider",
            "Ẩn thanh trạng thái đang hoạt động và chấm xanh gây rối mắt.",
            "Hides distracting Active Now presence bars and green online indicator dots."),
    DISABLE_FULLSCREEN_WATCH_JUMP("fb_disable_watch_jump", "fb_disable_watch_jump_on", false, Section.MEDIA_UX,
            "Chặn tự nhảy sang chuỗi Watch", "Facebook Inline Video Watch-Feed Guard",
            "Giữ xem video tại chỗ, hạn chế bị kéo sang chuỗi Watch/Reels vô tận.",
            "Keeps video viewing focused in place instead of pulling you into endless Watch loops."),
    HIDE_BOOST_SELLER_NAGS("fb_hide_boost_seller_nags", "fb_hide_boost_seller_nags_on", true, Section.FEED,
            "Ẩn nút Quảng cáo bài viết & nhắc bán hàng", "Facebook Boost Post & Marketplace Seller Nag Hider",
            "Dọn sạch nút Boost Post và thẻ nhắc quảng bá Marketplace.",
            "Hides repetitive Boost Post buttons and Marketplace shipping upsell cards."),
    DOMAIN_PREVIEW_TOAST("fb_domain_preview_toast", "fb_domain_preview_toast_on", true, Section.PRIVACY,
            "Hiển thị tên miền thật trước khi mở link", "Facebook Clean Outbound Domain Preview Toast",
            "Hiển thị rõ tên miền đích sạch sau khi gỡ l.facebook.com.",
            "Displays the unwrapped target domain before handing external URLs to your browser."),
    HIDE_MEMORIES_EVENTS_CARDS("fb_hide_memories_events", "fb_hide_memories_events_on", true, Section.FEED,
            "Ẩn thẻ Kỷ niệm & Sự kiện gợi ý", "Facebook Memories & Suggested Events Card Hider",
            "Dọn sạch thẻ Kỷ niệm cũ và Sự kiện gợi ý chèn vào đầu bảng tin.",
            "Hides On This Day memory cards and suggested event insertions from the top of the feed."),
    DISABLE_INAPP_NOTIFY_SOUND("fb_disable_inapp_sound", "fb_disable_inapp_sound_on", false, Section.MEDIA_UX,
            "Tắt âm thanh thông báo trong app", "Facebook In-App Notification Sound & Buzz Guard",
            "Giữ không gian lướt tin yên tĩnh, không bị tiếng tinh tinh làm phiền.",
            "Keeps browsing quiet by reducing jarring in-app notification chimes and buzzes."),
    COMPACT_COMPOSER_BAR("fb_compact_composer_bar", "fb_compact_composer_bar_on", false, Section.FEED,
            "Thu gọn thanh đăng bài & Story đầu trang", "Facebook Compact Story & Composer Bar Declutter",
            "Thu gọn thanh đăng bài thừa thãi giúp đầu bảng tin thoáng mắt hơn.",
            "Trims Create Room, Live, and extra composer shortcuts for a cleaner feed header."),
    LOW_DATA_CELLULAR_SAVER("fb_low_data_cellular", "fb_low_data_cellular_on", false, Section.PRIVACY,
            "Tiết kiệm 4G/5G khi ra ngoài", "Facebook Low-Data Cellular Feed Ergonomics",
            "Hạn chế tải trước media nặng giúp tiết kiệm dung lượng 4G/5G.",
            "Helps reduce heavy background media prefetch bursts when browsing on mobile data."),
    HIDE_REELS_SPONSORED_OVERLAY("fb_hide_reels_sponsored_overlay", "fb_hide_reels_sponsored_overlay_on", true, Section.FEED,
            "Ẩn nhãn tài trợ đè trên Reels", "Facebook Reels Sponsored Overlay Cleaner",
            "Dọn sạch chữ tài trợ và nút mua hàng chèn đè góc dưới Reels.",
            "Clears sponsored and shopping badge overlays on the lower corner of Reels playback."),
    DISABLE_LIVE_SCROLL_AUDIO("fb_disable_live_scroll_audio", "fb_disable_live_scroll_audio_on", true, Section.MEDIA_UX,
            "Tắt tự bật tiếng khi lướt Livestream", "Facebook Live Video Scroll Audio Mute",
            "Lướt qua video Livestream không bị tự bật âm thanh đột ngột.",
            "Keeps live videos silent while scrolling past them in the main feed."),
    CLIPBOARD_LINK_CLEANER("fb_clipboard_link_cleaner", "fb_clipboard_link_cleaner_on", true, Section.PRIVACY,
            "Gỡ fbclid & mibextid khi chia sẻ link", "Facebook Share Link Tracking Guard",
            "Loại bỏ tham số theo dõi khỏi đường dẫn chia sẻ Facebook.",
            "Ensures copied and shared Facebook links stay free of fbclid and mibextid trackers."),
    DISABLE_SEARCH_VIDEO_AUTOPLAY("fb_disable_search_video_autoplay", "fb_disable_search_video_autoplay_on", false, Section.MEDIA_UX,
            "Tắt tự phát video khi tìm kiếm", "Facebook Search Results Video Auto-Play Saver",
            "Giữ trang tìm kiếm mượt mà không bị video tự chạy gây giật lag.",
            "Prevents video previews in search results from auto-playing and causing scroll lag."),
    HIDE_CREATOR_FOLLOW_CARDS("fb_hide_creator_follow_cards", "fb_hide_creator_follow_cards_on", true, Section.FEED,
            "Ẩn thẻ gợi ý theo dõi Creator lạ", "Facebook People You May Follow Creator Hider",
            "Dọn sạch các thẻ mời theo dõi nhà sáng tạo lạ xen giữa bảng tin.",
            "Removes People You May Follow creator carousels from the timeline."),
    COMMENT_PHISHING_LINK_GUARD("fb_comment_phishing_guard", "fb_comment_phishing_guard_on", true, Section.PRIVACY,
            "Chống link lừa đảo trong bình luận", "Facebook Comment & Live Link Phishing Shield",
            "Cảnh báo liên kết giả mạo trong phần bình luận bài viết & livestream.",
            "Protects against suspicious shortened and Punycode scam URLs posted in comments."),
    META_FAMILY_COEXISTENCE("fb_meta_family_coexistence", "fb_meta_family_coexistence_on", false, Section.SETUP,
            "Tương thích cài cùng hệ sinh thái Meta", "Facebook Meta Family Coexistence",
            "Đổi không gian tên quyền chữ ký dùng chung giúp cài Facebook đã ký lại cùng Messenger, Instagram và Threads không cần đổi tên gói.",
            "Namespaces shared Meta signature permissions so re-signed Facebook installs alongside Messenger, Instagram, and Threads."),
    VIVO_LAUNCHER_BADGE_SYNC("fb_vivo_launcher_badge_sync", "fb_vivo_launcher_badge_sync_on", false, Section.FEED,
            "Đồng bộ & xóa chấm đỏ Vivo / iQOO", "Vivo & OEM Launcher Badge Sync",
            "Đồng bộ và xóa số thông báo treo trên biểu tượng màn hình chính Vivo OriginOS, iQOO mà không làm mất thông báo trên thanh trạng thái.",
            "Clears stale Vivo OriginOS, iQOO, and OEM launcher icon badge counts without dismissing system notifications."),
    HD_MEDIA_REELS_SAVER("fb_hd_media_reels_saver", "fb_hd_media_reels_saver_on", false, Section.MEDIA_UX,
            "Kho tải Video, Reels, Story & Ảnh HD", "HD Video, Reels, Story & Photo Saver",
            "Bắt luồng CDN gốc từ Tigon giúp tải nhanh video, Reels, Story và ảnh độ phân giải cao về Thư viện máy.",
            "Captures progressive HD video, Reels, Story, and original photo streams via Tigon for one-tap gallery downloads."),
    LIVE_ICON_NATIVE_LABS("fb_live_icon_native_labs", "fb_live_icon_native_labs_on", false, Section.MEDIA_UX,
            "Đổi 10 biểu tượng có sẵn & Chống chói HDR", "Built-In 10-Icon Studio & Anti-HDR Eye Shield",
            "Chuyển trực tiếp 10 biểu tượng Facebook có sẵn, mở phòng thí nghiệm MobileConfig/Tab ẩn và ép hiển thị SDR chống chói HDR ban đêm.",
            "Unlocks live switching across 10 built-in LoginActivity icons, dormant native MobileConfig/Tab labs, and Force SDR anti-HDR protection.");

    public enum Section {
        PRIVACY("Quyền riêng tư & Bảo mật", "Privacy & Security"),
        FEED("Bảng tin & Chặn quảng cáo", "Feed & Ad Declutter"),
        MEDIA_UX("Giao diện & Tiện ích", "Appearance & UX"),
        SETUP("Cài đặt & Đóng gói", "Setup & Packaging");

        public final String vi;
        public final String en;

        Section(String vi, String en) {
            this.vi = vi;
            this.en = en;
        }

        public String label(boolean viMode) {
            return app.zaxor.aurora.AuroraI18n.localize(
                    viMode ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                    en, vi);
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    FacebookPatchFeature(String id, String prefKey, boolean defaultEnabled, Section section,
                         String titleVi, String titleEn, String descVi, String descEn) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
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
