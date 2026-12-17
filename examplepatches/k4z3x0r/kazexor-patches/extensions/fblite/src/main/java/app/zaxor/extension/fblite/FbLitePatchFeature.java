/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLitePatchFeature.java
// Java / Android API 26+ / 50 Clean-Room Facebook Lite feature descriptors & strict isApplied IDs

package app.zaxor.extension.fblite;

public enum FbLitePatchFeature {

    SETTINGS_HUB(
            "fblite_settings_hub",
            Section.SETTINGS,
            "Aurora Control Hub",
            "Trung tâm điều khiển Aurora",
            "Exclusive Settings entry, dynamic launcher shortcut, Safe Mode, and opt-in floating pill (default OFF).",
            "Nút cài đặt riêng, phím tắt Launcher, Safe Mode và nút nổi X0R (mặc định TẮT).",
            true
    ),
    EXTERNAL_BROWSER(
            "fblite_external_browser",
            Section.PRIVACY,
            "External Browser Redirect",
            "Mở liên kết bằng trình duyệt ngoài",
            "Intercepts BrowserLite activities and opens cleaned links directly in your default browser.",
            "Chặn trình duyệt nội bộ BrowserLite và mở thẳng liên kết sạch bằng trình duyệt mặc định.",
            false
    ),
    LINK_TRACKING_STRIPPER(
            "fblite_link_tracking_stripper",
            Section.PRIVACY,
            "Link Tracking Stripper",
            "Lột mã theo dõi liên kết",
            "Unwraps l.facebook.com/l.php redirects and strips fbclid, utm_*, __cft__, and __tn__ from links and clipboard.",
            "Gỡ bỏ chuyển hướng l.facebook.com/l.php và xóa fbclid, utm_*, __cft__, __tn__ trên liên kết và bộ nhớ tạm.",
            true
    ),
    TELEMETRY_OXYGEN_SHIELD(
            "fblite_telemetry_oxygen_shield",
            Section.PRIVACY,
            "Telemetry & Oxygen Shield",
            "Chặn Telemetry & Meta App Manager",
            "Disables analytics/crash uploaders, cross-app spy providers, PhoneId sync, and Oxygen preload updaters.",
            "Tắt dịch vụ gửi telemetry/crash, chặn quét ứng dụng chéo, đồng bộ PhoneId và Oxygen tự cập nhật.",
            true
    ),
    ZERO_RATED_GUARD(
            "fblite_zero_rated_guard",
            Section.PRIVACY,
            "Zero-Rated & Silent Guard",
            "Chặn cửa sổ Zero-Rated & SilentApp",
            "Blocks background OpenZeroRatedCheckoutActivity and SilentAppActivity popups.",
            "Chặn các cửa sổ bật ngầm OpenZeroRatedCheckoutActivity và SilentAppActivity.",
            true
    ),
    BIOMETRIC_APP_LOCK(
            "fblite_biometric_app_lock",
            Section.SECURITY,
            "Biometric / PIN App Lock",
            "Khóa ứng dụng PIN / Sinh trắc học",
            "Protects Facebook Lite behind a local PIN/device lock when returning from background.",
            "Bảo vệ Facebook Lite bằng mã PIN cục bộ khi mở lại từ nền.",
            false
    ),
    RECENTS_PRIVACY_VEIL(
            "fblite_recents_privacy_veil",
            Section.SECURITY,
            "Recents Privacy Veil",
            "Ẩn nội dung trong Đa nhiệm",
            "Applies FLAG_SECURE to hide Facebook Lite thumbnails in Recent Apps and block background capture.",
            "Gắn FLAG_SECURE ẩn xem trước trong Đa nhiệm và chống chụp màn hình nền.",
            false
    ),
    SPONSORED_FILTER(
            "fblite_sponsored_filter",
            Section.FEED_ADS,
            "Sponsored Surface Filter",
            "Lọc thẻ quảng cáo Sponsored",
            "Hides Sponsored, Paid partnership, and Promoted cards rendered in the active view tree.",
            "Ẩn các thẻ bài viết chứa nhãn Được tài trợ / Sponsored trên cây giao diện.",
            false
    ),
    META_AI_PURGE(
            "fblite_meta_ai_purge",
            Section.FEED_ADS,
            "Meta AI Surface Purge",
            "Ẩn bề mặt Meta AI",
            "Hides Meta AI, Ask Meta AI, and Imagine prompts across Feed and Search surfaces.",
            "Ẩn nút và thẻ gợi ý Meta AI, Hỏi Meta AI và Imagine trên Bảng tin và Tìm kiếm.",
            false
    ),
    PYMK_HIDER(
            "fblite_pymk_hider",
            Section.FEED_ADS,
            "PYMK & Suggestions Hider",
            "Ẩn gợi ý kết bạn & nội dung rác",
            "Hides People You May Know and Suggested for you shelves from the view tree.",
            "Ẩn khối Những người bạn có thể biết và Gợi ý cho bạn khỏi bảng tin.",
            false
    ),
    KEYWORD_FILTER(
            "fblite_keyword_filter",
            Section.FEED_ADS,
            "Keyword Content Filter",
            "Bộ lọc từ khóa nội dung",
            "Hides feed cards matching custom comma-separated keywords configured in the Hub.",
            "Ẩn các thẻ bài viết chứa từ khóa bạn tự thiết lập trong Trung tâm điều khiển.",
            false
    ),
    UPSELL_BLOCKER(
            "fblite_upsell_blocker",
            Section.FEED_ADS,
            "Upsell & Backup Nudge Blocker",
            "Chặn nhắc cài Messenger & sao lưu",
            "Dismisses Encrypted Backups upsell banners and cross-app Messenger/Facebook install prompts.",
            "Ẩn biểu ngữ nhắc bật sao lưu mã hóa và lời mời tải ứng dụng Messenger/Facebook chính.",
            false
    ),
    OLED_BLACK(
            "fblite_oled_black",
            Section.APPEARANCE,
            "Pure Black OLED Surface",
            "Nền đen tuyền OLED",
            "Forces true #000000 black background, status bar, and navigation bar for OLED panels.",
            "Ép màu nền, thanh trạng thái và thanh điều hướng đen tuyền #000000 tiết kiệm pin OLED.",
            false
    ),
    BEDTIME_DIMMER(
            "fblite_bedtime_dimmer",
            Section.APPEARANCE,
            "Night Bedtime Dimmer",
            "Màng lọc dịu mắt ban đêm",
            "Adds a non-touch-blocking dark dimming veil (5%-70%) for comfortable night reading.",
            "Phủ màng lọc tối dịu mắt ban đêm (5%-70%) không cản thao tác chạm.",
            false
    ),
    REFRESH_120HZ(
            "fblite_refresh_120hz",
            Section.APPEARANCE,
            "High Refresh Rate Lock",
            "Khóa tần số quét cao 120Hz",
            "Requests the highest supported display refresh mode for smoother scrolling.",
            "Yêu cầu tần số quét màn hình cao nhất hỗ trợ để cuộn mượt mà hơn.",
            false
    ),
    FONT_SCALE(
            "fblite_font_scale",
            Section.APPEARANCE,
            "Custom Typography Scale",
            "Tùy chỉnh cỡ chữ độc lập",
            "Scales Facebook Lite text size independently (75%-140%) without changing system settings.",
            "Phóng to/thu nhỏ cỡ chữ riêng cho Facebook Lite (75%-140%) không ảnh hưởng toàn máy.",
            false
    ),
    KEEP_SCREEN_AWAKE(
            "fblite_keep_screen_awake",
            Section.APPEARANCE,
            "Keep Screen Awake",
            "Giữ màn hình luôn sáng",
            "Keeps the screen awake while viewing media, albums, Reels, or active calls.",
            "Giữ sáng màn hình khi xem ảnh, video, Reels hoặc đang gọi.",
            false
    ),
    VIDEO_AUTO_MUTE(
            "fblite_video_auto_mute",
            Section.MEDIA_UX,
            "Reels & Video Auto-Mute",
            "Tự động tắt tiếng video đầu phiên",
            "Mutes media volume once when entering a session so Reels and videos never blare unexpectedly.",
            "Tự động tắt âm lượng media đầu phiên để tránh Reels/video phát tiếng đột ngột.",
            false
    ),
    EAR_VOLUME_CEILING(
            "fblite_ear_volume_ceiling",
            Section.MEDIA_UX,
            "Ear Safety Volume Ceiling",
            "Giới hạn trần âm lượng an toàn",
            "Caps media stream volume to a comfortable maximum percentage (35%-100%).",
            "Giới hạn âm lượng media tối đa ở ngưỡng an toàn (35%-100%) bảo vệ tai nghe.",
            false
    ),
    DOUBLE_BACK_EXIT(
            "fblite_double_back_exit",
            Section.MEDIA_UX,
            "Double-Back Exit Guard",
            "Nhấn Back 2 lần để thoát",
            "Prevents accidental app exits by requiring a second Back press within 2 seconds.",
            "Chống thoát nhầm ứng dụng bằng cách yêu cầu bấm Back 2 lần trong 2 giây.",
            false
    ),
    COLDSTART_DEV_LAB(
            "fblite_coldstart_dev_lab",
            Section.MEDIA_UX,
            "Cold-Start Developer Lab",
            "Phòng thí nghiệm cờ khởi động",
            "Inspects and toggles Facebook Lite primary_dex_features cold-start flags and Hook Health live.",
            "Xem và chỉnh trực tiếp các cờ khởi động primary_dex_features và trạng thái Hook Health.",
            false
    ),
    CLONE_PACKAGE(
            "fblite_clone_package",
            Section.SETUP,
            "Side-by-Side Clone Package",
            "Cài song song gói nhân bản",
            "Installed as com.facebook.lite.x0r alongside stock Facebook Lite.",
            "Đã cài đặt dưới gói com.facebook.lite.x0r song song với Facebook Lite gốc.",
            true
    ),
    CUSTOM_APP_NAME(
            "fblite_custom_app_name",
            Section.SETUP,
            "Custom Launcher Label",
            "Tên hiển thị tùy chỉnh",
            "Uses a custom launcher label configured at patch time.",
            "Sử dụng tên ứng dụng tùy chỉnh đã thiết lập khi vá.",
            true
    ),
    PLAY_STORE_SHIELD(
            "fblite_play_store_shield",
            Section.SETUP,
            "Play Store Update Shield",
            "Chặn Play Store tự ghi đè",
            "Sets android:versionCode to 2147483647 to block Play Store overwrites.",
            "Đặt versionCode tối đa để ngăn Google Play Store tự động cập nhật đè.",
            true
    ),
    META_COEXISTENCE(
            "fblite_meta_coexistence",
            Section.SETUP,
            "Meta Ecosystem Coexistence",
            "Cài chung hệ sinh thái Meta",
            "Renames shared Meta permissions so patched Facebook Lite installs alongside Facebook, Messenger, and Instagram.",
            "Đổi tên các quyền dùng chung Meta để cài song song Facebook, Messenger và Instagram không lỗi trùng quyền.",
            true
    ),
    REELS_DOUBLE_TAP_SEEK(
            "fblite_reels_double_tap_seek",
            Section.MEDIA_UX,
            "Reels Double-Tap Time Skip",
            "Chạm đúp tua nhanh video/Reels",
            "Double-tap left or right on any video or Reel to jump backward or forward by 5s/10s/15s.",
            "Chạm đúp nửa trái hoặc phải màn hình video/Reels để tua lùi hoặc tới 5s/10s/15s.",
            false
    ),
    SHORT_VIDEO_SCRUBBER(
            "fblite_short_video_scrubber",
            Section.MEDIA_UX,
            "Short Video Scrubber Bar",
            "Thanh tua cho Reels & video ngắn",
            "Shows a compact seek bar and ±10s skip buttons on Reels and short videos when stock controls are hidden.",
            "Hiện thanh kéo thời gian và nút tua ±10s cho Reels/video ngắn khi giao diện gốc ẩn điều khiển.",
            false
    ),
    MEDIA_DOWNLOAD_AUTONEXT(
            "fblite_media_download_autonext",
            Section.MEDIA_UX,
            "Media Downloader & Auto-Advance",
            "Tải HD/SD & tự chuyển Reel kế tiếp",
            "Adds an HD/SD quality video download trigger and optional auto-advance to the next Reel on completion.",
            "Thêm nút tải video chọn chất lượng HD/SD và tùy chọn tự động chuyển sang Reel kế tiếp.",
            false
    ),
    DIRECT_CREATOR_PROFILE(
            "fblite_direct_creator_profile",
            Section.FEED_ADS,
            "Direct Creator Profile Router",
            "Mở thẳng trang cá nhân chính của tác giả",
            "Skips standalone or empty creator Reels shells and routes directly to their main profile.",
            "Bỏ qua trang Reels riêng hoặc trống của tác giả và chuyển thẳng vào trang cá nhân chính đầy đủ.",
            false
    ),
    SYSTEM_FONT_OVERRIDE(
            "fblite_system_font_override",
            Section.APPEARANCE,
            "Native System Font Override",
            "Ép dùng font hệ thống toàn app & Bảng tin",
            "Blocks downloaded Meta fonts (Optimistic, Instagram Sans) and renders feed posts and comments with your native Android system font.",
            "Chặn tải font Meta (Optimistic, Instagram Sans) và vẽ toàn bộ bài viết, bình luận Bảng tin bằng font hệ thống.",
            false
    ),
    COPY_TRANSLATE_STUDIO(
            "fblite_copy_translate_studio",
            Section.MEDIA_UX,
            "Exclusive Text Copy Studio",
            "Mở khóa sao chép văn bản bài viết",
            "Unlocks text selection and copying on news feed posts and comments.",
            "Mở khóa chọn và sao chép văn bản trên mọi bài viết và bình luận trên Bảng tin.",
            false
    ),
    DOOMSCROLL_GUARD(
            "fblite_doomscroll_guard",
            Section.MEDIA_UX,
            "Doomscroll Focus Guard",
            "Cảnh báo giới hạn thời gian lướt",
            "Monitors continuous browsing time and gently reminds you to take a break once your limit is reached.",
            "Theo dõi thời gian lướt liên tục và nhắc nghỉ mắt khi vượt quá giới hạn tập trung của bạn.",
            false
    ),
    CALL_CONFIRM_SHIELD(
            "fblite_call_confirm_shield",
            Section.SECURITY,
            "Call Confirmation Shield",
            "Xác nhận trước khi gọi thoại/video",
            "Intercepts outgoing RTC call launches to prevent accidental voice or video calls.",
            "Chặn mở nhầm cuộc gọi thoại/video RTC và yêu cầu xác nhận trước khi kết nối.",
            false
    ),
    NAVBAR_DECLUTTER(
            "fblite_navbar_declutter",
            Section.APPEARANCE,
            "Navigation Bar Declutter",
            "Ẩn tab thừa trên thanh điều hướng",
            "Hides unwanted Reels, Marketplace, or Video tabs from the navigation bar view tree.",
            "Ẩn các tab thừa như Reels, Marketplace hoặc Video khỏi thanh điều hướng.",
            false
    ),
    UPDATE_CONSENT_SILENCER(
            "fblite_update_consent_silencer",
            Section.PRIVACY,
            "Update & Consent Silencer",
            "Chặn pop-up cập nhật & consent rác",
            "Blocks PlayCore update wrappers, age-consent prompts, and background update download receivers.",
            "Chặn hộp thoại ép cập nhật PlayCore, pop-up đồng ý rác và receiver tự tải cập nhật.",
            true
    ),
    BADGE_PROMO_KILLER(
            "fblite_badge_promo_killer",
            Section.FEED_ADS,
            "Badge & Promo Notif Killer",
            "Diệt chấm đỏ & thông báo mồi",
            "Disables launcher badge presence, empty-app reminders, balance simulation, and campaign promo receivers.",
            "Tắt chấm đỏ icon, thông báo nhắc mở app và receiver quảng bá chiến dịch trong Manifest.",
            true
    ),
    AUTO_CACHE_CLEANER(
            "fblite_auto_cache_cleaner",
            Section.MEDIA_UX,
            "Auto Cache Eco Cleaner",
            "Tự động dọn rác bộ nhớ đệm",
            "Automatically trims temporary cache files on background when exceeding your MB threshold, plus 1-tap clean in Hub.",
            "Tự động dọn bộ nhớ đệm khi vượt ngưỡng dung lượng cài đặt và hỗ trợ dọn 1 chạm trong Hub.",
            false
    ),
    SCREENCAST_GUARD(
            "fblite_screencast_guard",
            Section.PRIVACY,
            "Screencast Reporter Guard",
            "Chặn ghi hình báo lỗi ngầm",
            "Disables Facebook Lite's built-in ScreencastActivity and ScreencastService components.",
            "Vô hiệu hóa hoàn toàn ScreencastActivity và ScreencastService ghi hình báo lỗi ngầm.",
            true
    ),
    STRICT_PERMISSION_STRIPPER(
            "fblite_strict_permission_stripper",
            Section.SETUP,
            "Strict Permission Stripper",
            "Lột sạch quyền nhạy cảm",
            "Removes Contacts, Calendar, Fine/Coarse Location, and Phone State permissions at patch time.",
            "Gỡ bỏ hoàn toàn quyền Danh bạ, Lịch, Vị trí và Trạng thái điện thoại khi vá APK.",
            true
    ),
    TIER2_GHOST_SEEN(
            "fblite_tier2_ghost_seen",
            Section.PRIVACY,
            "Protocol Ghost Read & Typing Shield",
            "Chặn Đã xem & Đang nhập (tầng MSYS)",
            "Disables msg.action.msyslite.MarkThreadAsRead and SendTypingIndication inside unpacked secondary DEXes (takes effect on next restart).",
            "Vô hiệu hóa MarkThreadAsRead và SendTypingIndication trong secondary DEX đã bung (áp dụng từ lần mở kế tiếp).",
            false
    ),
    TIER2_PROTOCOL_ADS(
            "fblite_tier2_protocol_ads",
            Section.FEED_ADS,
            "Protocol Reels & Feed Ad Shield",
            "Chặn Quảng cáo Reels/Feed tầng giao thức",
            "Neutralizes FB_FEED_ADS_DELIVERY and Reels VPV ad actions in unpacked secondary DEXes.",
            "Vô hiệu hóa FB_FEED_ADS_DELIVERY và các action quảng cáo Reels ngay trong secondary DEX.",
            false
    ),
    TIER2_C2PA_STRIPPER(
            "fblite_tier2_c2pa_stripper",
            Section.PRIVACY,
            "C2PA GenAI Provenance Stripper",
            "Tắt gắn dấu AI C2PA khi đăng ảnh",
            "Neutralizes com.meta.genai.c2pa.ProvenanceSignerFactory and C2paJni in unpacked secondary DEXes.",
            "Vô hiệu hóa com.meta.genai.c2pa.ProvenanceSignerFactory và C2paJni gắn dấu AI vào ảnh tải lên.",
            false
    ),
    TIER2_PROTOCOL_PYMK(
            "fblite_tier2_protocol_pymk",
            Section.FEED_ADS,
            "Protocol PYMK & Upsell Blocker",
            "Chặn PYMK & Upsell Sao lưu tầng GraphQL",
            "Neutralizes FBLitePYMKQuery and FBLiteEncryptedBackupsAutoEBUpsellQuery in unpacked secondary DEXes.",
            "Vô hiệu hóa FBLitePYMKQuery và FBLiteEncryptedBackupsAutoEBUpsellQuery ngay tầng GraphQL.",
            false
    ),
    TIER2_PROTOCOL_META_AI(
            "fblite_tier2_protocol_meta_ai",
            Section.FEED_ADS,
            "Protocol Meta AI Consent Blocker",
            "Chặn Meta AI & GenAI tầng GraphQL",
            "Neutralizes FBLiteGenAINuxConsentStatusQuery and FBLiteGenAIWriteConsentMutation in unpacked secondary DEXes.",
            "Vô hiệu hóa FBLiteGenAINuxConsentStatusQuery và FBLiteGenAIWriteConsentMutation ngay tầng GraphQL.",
            false
    ),
    TIER2_IMPRESSION_TELEMETRY(
            "fblite_tier2_impression_telemetry",
            Section.PRIVACY,
            "Protocol Impression Telemetry Shield",
            "Chặn báo cáo Impression & Link Metadata",
            "Neutralizes FBLiteSafetyNoticeImpressionReportMutation and UpdateSharedLinkMetaDataMutation in unpacked secondary DEXes.",
            "Vô hiệu hóa FBLiteSafetyNoticeImpressionReportMutation và UpdateSharedLinkMetaDataMutation trong secondary DEX.",
            false
    ),
    RECALLED_MESSAGE_VAULT(
            "fblite_recalled_message_vault",
            Section.PRIVACY,
            "Anti-Unsend & Recalled Message Vault",
            "Chống thu hồi MSYS & Kho lưu tin nhắn",
            "Neutralizes msg.action.msyslite.GlobalMessageDelete in secondary DEXes and captures visible chat messages into an offline 200-entry ring buffer in the Hub.",
            "Vô hiệu hóa GlobalMessageDelete tầng MSYS và chụp nhanh tin nhắn vào kho cục bộ offline (200 tin) để đọc lại dù đối phương thu hồi.",
            false
    ),
    FORCE_SDR_ANTI_HDR(
            "fblite_force_sdr_anti_hdr",
            Section.APPEARANCE,
            "Force SDR Anti-HDR Brightness",
            "Chống chói sáng HDR khi xem Reels",
            "Locks display color mode to SDR and prevents Reels HDR videos from spiking screen brightness at night.",
            "Khóa chế độ màu SDR và chặn video Reels HDR tự đẩy độ sáng màn hình lên chói mắt vào ban đêm.",
            false
    ),
    STORIES_REELS_SHELF_HIDER(
            "fblite_stories_reels_shelf_hider",
            Section.FEED_ADS,
            "Stories & Reels Shelf Hider",
            "Ẩn khay Stories & Reels đầu bảng tin",
            "Hides the top Stories and Reels shelves for a clean, distraction-free text and posts news feed.",
            "Ẩn hoàn toàn khay Stories và Reels trên đầu bảng tin cho trải nghiệm đọc bài tối giản.",
            false
    ),
    ANTIPHISHING_PUNYCODE_GUARD(
            "fblite_antiphishing_punycode_guard",
            Section.SECURITY,
            "Anti-Phishing Punycode Guard",
            "Cảnh báo link lừa đảo & Punycode",
            "Scans external links for xn-- Punycode homographs and lookalike domains before launching your browser.",
            "Quét tên miền Punycode (xn--) và link giả mạo lừa đảo trước khi mở trình duyệt ngoài.",
            true
    ),
    FLIP_TO_HIDE_PANIC(
            "fblite_flip_to_hide_panic",
            Section.SECURITY,
            "Flip-to-Hide Panic Shield",
            "Úp máy ẩn nhanh & khóa tức thì",
            "Detects placing your phone face-down and immediately hides Facebook Lite to Home and engages App Lock.",
            "Tự động ẩn Facebook Lite về màn hình chính và khóa PIN ngay khi bạn úp ngược điện thoại xuống bàn.",
            false
    );

    public enum Section {
        SETTINGS("Hub & System", "Trung tâm & Hệ thống"),
        PRIVACY("Browser & Privacy", "Trình duyệt & Riêng tư"),
        FEED_ADS("Feed, Ads & AI", "Bảng tin, Quảng cáo & AI"),
        APPEARANCE("Appearance & Display", "Giao diện & Hiển thị"),
        MEDIA_UX("Media, Audio & Labs", "Media, Âm thanh & Labs"),
        SECURITY("Security & Lock", "Bảo mật & Khóa"),
        SETUP("Setup & Packaging", "Cài đặt & Đóng gói");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }

        public String title(boolean vi) {
            return app.zaxor.aurora.AuroraI18n.localize(
                    vi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                    titleEn, titleVi);
        }
    }

    public final String id;
    public final Section section;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final boolean defaultEnabled;

    FbLitePatchFeature(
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

    public static FbLitePatchFeature fromId(String id) {
        if (id == null) return null;
        for (FbLitePatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
