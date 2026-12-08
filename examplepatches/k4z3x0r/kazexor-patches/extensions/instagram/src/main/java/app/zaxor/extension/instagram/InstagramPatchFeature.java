package app.zaxor.extension.instagram;

import java.util.HashMap;
import java.util.Map;

/**
 * Canonical 96-feature catalog for Instagram X0R, synced 1:1 with Kotlin {@code InstagramFeatureId}
 * (strictly enforced by {@code InstagramExtensionSyncTest}).
 *
 * Every single feature listed here is backed by a verified bytecode hook or real runtime engine
 * (zero unbacked stubs). Every Vietnamese and English string is written natively with zero cross-language leaks.
 */
public enum InstagramPatchFeature {
    // ── 1. Setup, Coexistence & Integrity (7) ──────────────────────────────────
    RESTORE_TRUST(
            "restore_trust", null, true, Section.SETUP, false,
            "Khôi phục tin cậy bản ký lại",
            "Restore trust on re-signed builds",
            "Giúp kiểm tra chứng chỉ nội bộ và liên kết sâu chạy mượt khi cài bản đã vá mà vẫn giữ an toàn chữ ký.",
            "Lets internal certificate checks and deep links pass for this re-signed build while protecting signature scope."
    ),
    INSTALL_BESIDE_META_APPS(
            "install_beside_meta_apps", null, true, Section.SETUP, false,
            "Cài song song ứng dụng Meta",
            "Install beside Meta apps",
            "Tách không gian quyền chữ ký Meta để cài mượt cùng Messenger, Facebook và Threads.",
            "Namespaces shared Meta signature permissions to prevent install conflicts beside Messenger, Facebook, and Threads."
    ),
    REMOVE_BUILD_EXPIRED_POPUP(
            "remove_build_expired_popup", "ig_remove_build_expired", true, Section.SETUP, false,
            "Tắt cảnh báo bản dựng hết hạn",
            "Remove build expired popup",
            "Chặn hộp thoại nhắc bản dựng cũ hoặc yêu cầu nâng cấp bắt buộc.",
            "Suppresses build-age lockout dialogs and forced upgrade banners."
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates", null, false, Section.SETUP, false,
            "Chặn CH Play tự cập nhật đè",
            "Disable Play Store auto-updates",
            "Nâng mã phiên bản gói lên mức tối đa và trả về mã gốc nội bộ để CH Play không ghi đè bản vá.",
            "Raises manifest version code to maximum while spoofing internal version reads to stop Play Store overwrites."
    ),
    CLONE_INSTAGRAM(
            "clone_instagram", null, false, Section.SETUP, false,
            "Nhân bản cài song song bản gốc",
            "Clone Instagram side-by-side",
            "Đổi tên gói và nhà cung cấp nội dung để cài độc lập song song Instagram gốc.",
            "Renames package, providers, permissions, and safe package literals for side-by-side installation."
    ),
    GMSCORE_SUPPORT(
            "gmscore_support", null, false, Section.SETUP, false,
            "Hỗ trợ microG không cần Google",
            "microG and GmsCore support",
            "Chuyển luồng dịch vụ Google sang microG trên thiết bị không cài dịch vụ Google.",
            "Redirects Google services and cloud messaging namespaces to microG on de-Googled Android devices."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name", null, false, Section.SETUP, false,
            "Đổi tên biểu tượng ứng dụng",
            "Custom launcher app name",
            "Đặt tên hiển thị tùy chỉnh cho ứng dụng trên màn hình chính khi vá.",
            "Applies a custom launcher display label in resources during patching."
    ),
    TRANSLATED_START_X86(
            "translated_start_x86", null, true, Section.SETUP, false,
            "Khởi chạy ổn định trên thiết bị x86",
            "Start cleanly on x86 devices",
            "Tự động bỏ qua bước bảo vệ trang mã ARM khi chạy qua trình dịch trên Chromebook hoặc giả lập x86, giữ nguyên trên điện thoại ARM.",
            "Skips ARM code-page mprotect on x86 binary-translated hosts while leaving native ARM phones untouched."
    ),

    // ── 2. Power Tools & Diagnostics (4) ───────────────────────────────────────
    UNLOCK_DEVELOPER_OPTIONS(
            "unlock_developer_options", "ig_unlock_dev_options", true, Section.TOOLS, true,
            "Mở khóa Tùy chọn nhà phát triển nội bộ",
            "Unlock internal Developer Options",
            "Mở trình đơn thí nghiệm nội bộ của ứng dụng để xem và tinh chỉnh tham số gốc.",
            "Unlocks the hidden internal QuickExperiment and Developer Options menu."
    ),
    MOBILECONFIG_OVERRIDE_ENGINE(
            "mobileconfig_override_engine", "ig_mc_overrides", true, Section.TOOLS, false,
            "Bộ ghi đè cờ cấu hình thời gian thực",
            "Runtime MobileConfig override engine",
            "Ghi đè trực tiếp các cờ đúng/sai, số nguyên, số thực và chuỗi cấu hình cục bộ không cần quyền gốc.",
            "Intercepts runtime boolean, long, double, and string configuration lookups with local JSON overrides."
    ),
    CLEAR_MEDIA_CACHE_TOOL(
            "clear_media_cache_tool", "ig_cache_cleaner", true, Section.TOOLS, false,
            "Trình dọn bộ nhớ đệm ảnh và video",
            "Media and ExoPlayer cache cleaner",
            "Tính dung lượng và dọn sạch bộ nhớ đệm tạm trên luồng nền mà không mất phiên đăng nhập.",
            "Measures and clears temporary image and video caches asynchronously without touching login data."
    ),
    OFFLINE_USAGE_INSIGHTS(
            "offline_usage_insights", "ig_usage_insights", true, Section.TOOLS, false,
            "Thống kê thời gian dùng ngoại tuyến",
            "Offline usage insights",
            "Ghi nhận thời gian mở ứng dụng mỗi ngày hoàn toàn trên máy, không gửi dữ liệu ra ngoài.",
            "Tracks persisted daily foreground minutes and session counts entirely on-device with zero telemetry."
    ),

    // ── 3. Privacy & Ghost Mode (16) ───────────────────────────────────────────
    GHOST_STORIES(
            "ghost_stories", "ig_ghost_stories", false, Section.PRIVACY, false,
            "Xem Tin ẩn danh",
            "View stories anonymously",
            "Ngăn gửi trạng thái đã xem Tin tới máy chủ để tên bạn không hiện trong danh sách người xem.",
            "Blocks story seen-state requests so your account never appears in the viewer list."
    ),
    GHOST_LIVE(
            "ghost_live", "ig_ghost_live", false, Section.PRIVACY, false,
            "Xem phát trực tiếp ẩn danh",
            "View live streams anonymously",
            "Chặn tín hiệu tham gia và nhịp tim đếm người xem khi vào phòng phát trực tiếp.",
            "Blocks live viewer heartbeat and join beacons when watching broadcasts."
    ),
    GHOST_DM_SEEN(
            "ghost_dm_seen", "ig_ghost_dm_seen", false, Section.PRIVACY, false,
            "Ẩn trạng thái đã xem tin nhắn",
            "Hide DM read receipts",
            "Chặn gửi biên nhận đã đọc tin nhắn nhưng vẫn tự đồng bộ đã đọc trên màn hình của bạn.",
            "Suppresses outbound read-receipt mutations while reconciling read state locally on your device."
    ),
    MARK_READ_AFTER_REPLY(
            "mark_read_after_reply", "ig_mark_read_after_reply", false, Section.PRIVACY, false,
            "Tự đánh dấu đã xem sau khi trả lời",
            "Auto-mark DM read after reply",
            "Khi đang ẩn đã xem, tạm mở một nhịp để đánh dấu đã đọc ngay lúc bạn thực sự gửi tin phản hồi.",
            "Allows a single read-receipt window immediately after you send a reply inside a thread."
    ),
    GHOST_TYPING(
            "ghost_typing", "ig_ghost_typing", false, Section.PRIVACY, false,
            "Ẩn trạng thái đang nhập tin",
            "Hide typing indicator",
            "Chặn gói tin báo đang soạn tin nhắn gửi tới đối phương trong hội thoại.",
            "Blocks outbound typing-activity indicators while composing messages."
    ),
    GHOST_ONLINE_STATUS(
            "ghost_online_status", "ig_ghost_online_status", false, Section.PRIVACY, false,
            "Ẩn trạng thái đang hoạt động",
            "Hide active online status",
            "Chặn các yêu cầu cập nhật chấm xanh hoạt động trực tuyến của tài khoản.",
            "Suppresses presence heartbeat endpoints that broadcast online availability."
    ),
    GHOST_INSTANTS(
            "ghost_instants", "ig_ghost_instants", false, Section.PRIVACY, false,
            "Xem ảnh nhanh ẩn danh",
            "View Instants anonymously",
            "Chặn đánh dấu đã xem khi mở khoảnh khắc chụp nhanh từ bạn bè.",
            "Prevents QuickSnap seen-state mutations when viewing received Instants."
    ),
    GHOST_DM_VISUAL_MEDIA(
            "ghost_dm_visual_media", "ig_ghost_dm_visual_media", false, Section.PRIVACY, false,
            "Xem ảnh và video tự hủy ẩn danh",
            "View disappearing DM media anonymously",
            "Chặn báo đã mở hoặc đã xem lại đối với ảnh và video gửi kiểu xem một lần.",
            "Blocks visual-item seen and replay notifications for ephemeral chat photos and videos."
    ),
    GHOST_FEED_HISTORY(
            "ghost_feed_history", "ig_ghost_feed_history", false, Section.PRIVACY, false,
            "Không gửi lịch sử xem bảng tin",
            "Block feed and Reels watch history",
            "Chặn gửi nhật ký thời lượng dừng xem bài viết và thước phim về máy chủ gợi ý.",
            "Drops outbound feed and Reels watch-duration impression beacons."
    ),
    BLOCK_SCREENSHOT_DETECTION(
            "block_screenshot_detection", "ig_block_screenshot_detect", false, Section.PRIVACY, false,
            "Chặn phát hiện chụp và quay màn hình",
            "Block screenshot and recording detection",
            "Vô hiệu hóa bộ theo dõi thư mục chụp màn hình và thông báo chụp ảnh trong đoạn chat.",
            "Disables content-observer, folder-observer, and Android 14+ capture detection callbacks."
    ),
    ALLOW_SCREENSHOTS(
            "allow_screenshots", "ig_allow_screenshots", false, Section.PRIVACY, false,
            "Cho phép chụp màn hình mọi nơi",
            "Allow screenshots everywhere",
            "Gỡ cờ chặn chụp màn hình trên ảnh xem một lần và màn hình bảo mật (tự tắt khi bật khiên khóa).",
            "Strips window secure-flag restrictions on protected media (auto-guarded against app lock shield)."
    ),
    SANITIZE_SHARE_LINKS(
            "sanitize_share_links", "ig_sanitize_share_links", true, Section.PRIVACY, false,
            "Làm sạch mã theo dõi liên kết chia sẻ",
            "Sanitize sharing links",
            "Tự động xóa tham số theo dõi tài khoản khi sao chép hoặc chia sẻ liên kết bài viết.",
            "Strips tracking parameters such as igsh and utm tags from copied and shared links."
    ),
    CUSTOM_SHARING_DOMAIN(
            "custom_sharing_domain", "ig_custom_share_domain", false, Section.PRIVACY, false,
            "Đổi tên miền liên kết chia sẻ",
            "Custom sharing domain",
            "Chuyển tên miền liên kết chia sẻ sang tên miền nhúng đẹp tùy chọn để xem trước tốt hơn.",
            "Rewrites shared links to a custom embed-friendly domain such as ddinstagram or kkinstagram."
    ),
    OPEN_LINKS_EXTERNALLY(
            "open_links_externally", "ig_open_links_externally", false, Section.PRIVACY, false,
            "Mở liên kết bằng trình duyệt ngoài",
            "Open links in external browser",
            "Bỏ qua trình duyệt nội bộ, gỡ chuyển hướng trung gian an toàn và chỉ cho phép liên kết web hợp lệ.",
            "Bypasses the in-app browser, strictly unwraps redirectors, and restricts external launches to http/https."
    ),
    APP_BIOMETRIC_LOCK(
            "app_biometric_lock", "ig_app_biometric_lock", false, Section.PRIVACY, false,
            "Khóa mã PIN và bảo vệ đa nhiệm",
            "PIN app lock and recents shield",
            "Bảo vệ ứng dụng và bảng điều khiển bằng mã PIN băm PBKDF2 an toàn kèm tùy chọn che màn hình đa nhiệm.",
            "Protects both Instagram and the X0R hub with PBKDF2-hashed PIN lock and optional recents privacy shield."
    ),
    APP_PROXY_ROUTER(
            "app_proxy_router", "ig_app_proxy_router", false, Section.PRIVACY, true,
            "Bộ định tuyến máy chủ ủy nhiệm riêng",
            "Per-app HTTP and SOCKS5 proxy",
            "Định tuyến lưu lượng mạng Java/HTTP trong ứng dụng qua máy chủ trung gian HTTP hoặc SOCKS5 riêng.",
            "Routes in-app HTTP and socket traffic through a per-app HTTP or SOCKS5 ProxySelector without root."
    ),
    CONFIRM_BEFORE_FOLLOW(
            "confirm_before_follow", "ig_confirm_before_follow", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi theo dõi",
            "Confirm before following",
            "Xác nhận trước khi theo dõi tài khoản mới và tự động bỏ qua hộp thoại kiểm tra rườm rà.",
            "Asks for confirmation before following a new account and skips redundant review prompts."
    ),
    DONT_SAVE_RECENT_SEARCHES(
            "dont_save_recent_searches", "ig_dont_save_recent_searches", false, Section.PRIVACY, false,
            "Không lưu lịch sử tìm kiếm gần đây",
            "Do not save recent searches",
            "Ngăn ứng dụng lưu từ khóa và tài khoản vừa tìm vào bộ nhớ đệm cục bộ cũng như máy chủ.",
            "Stops Instagram from saving searched queries and profiles locally or registering them remotely."
    ),
    HIDE_GALLERY_LOCATIONS(
            "hide_gallery_locations", "ig_hide_gallery_locations", false, Section.PRIVACY, false,
            "Giấu vị trí ảnh và video thư viện",
            "Keep photo locations from Instagram",
            "Ngăn Instagram đọc tọa độ GPS từ ảnh và video trong thư viện qua MediaStore và siêu dữ liệu EXIF.",
            "Blocks Instagram from reading gallery GPS locations via MediaStore setRequireOriginal, gallery items, and EXIF tags."
    ),
    GHOST_BLEND_VISITS(
            "ghost_blend_visits", "ig_ghost_blend_visits", false, Section.PRIVACY, false,
            "Ẩn lượt ghé thăm Blend trong đoạn chat",
            "Do not report Blend visits",
            "Ngăn gửi thông báo bạn vừa mở Blend và chặn cập nhật thời gian ghé thăm Blend gần nhất.",
            "Omits Blend visit chat notices and skips UpdateBlendLastVisitedTime beacons when opening a Blend."
    ),

    // ── 4. Ads, Sponsorships & Meta AI (10) ────────────────────────────────────
    HIDE_FEED_ADS(
            "hide_feed_ads", "ig_hide_feed_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo trên bảng tin",
            "Hide Feed and inline sponsored ads",
            "Lọc sạch bài đăng tài trợ ngay từ tầng phân tích dữ liệu và tầng mạng mà không làm trống dòng thời gian.",
            "Drops sponsored feed posts at both the JSON-parse and Tigon network layers without blank gaps."
    ),
    HIDE_REELS_STORIES_ADS(
            "hide_reels_stories_ads", "ig_hide_reels_stories_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo Thước phim và Tin",
            "Hide Reels, Stories, and Explore ads",
            "Ngắt bộ chèn quảng cáo vào luồng Thước phim, Tin và Khám phá ngay trước khi hiển thị.",
            "Stops the client ad-pod injection engine across Reels, Stories, and Explore surfaces."
    ),
    HIDE_SUGGESTED_POSTS(
            "hide_suggested_posts", "ig_hide_suggested_posts", true, Section.ADS_AI, false,
            "Ẩn bài viết gợi ý trên bảng tin",
            "Hide suggested posts and netego units",
            "Loại bỏ bài gợi ý từ tài khoản chưa theo dõi, khảo sát và thẻ chèn giữa bảng tin.",
            "Filters suggested posts, netego carousels, and end-of-feed recommendations from Home."
    ),
    HIDE_PAID_PARTNERSHIPS(
            "hide_paid_partnerships", "ig_hide_paid_partnerships", false, Section.ADS_AI, false,
            "Ẩn bài hợp tác trả phí",
            "Hide paid partnership posts",
            "Lọc các bài viết và thước phim gắn nhãn hợp tác thương hiệu trả phí.",
            "Filters branded content and paid-partnership sponsored units from feeds."
    ),
    HIDE_META_AI(
            "hide_meta_ai", "ig_hide_meta_ai", true, Section.ADS_AI, false,
            "Gỡ bỏ trí tuệ nhân tạo Meta khắp nơi",
            "Remove Meta AI and Muse everywhere",
            "Ẩn thẻ bảng tin trí tuệ nhân tạo, nút chia sẻ và các biểu ngữ mời gọi Meta AI.",
            "Removes Meta AI and Muse feed units, share targets, network calls, and quick promotions."
    ),
    HIDE_AI_LABELED_CONTENT(
            "hide_ai_labeled_content", "ig_hide_ai_labeled", false, Section.ADS_AI, false,
            "Ẩn nội dung gắn nhãn tạo bằng trí tuệ nhân tạo",
            "Hide AI-labeled content",
            "Lọc bớt bài viết và thước phim được gắn cờ tạo bởi công cụ sinh ảnh trí tuệ nhân tạo.",
            "Filters feed posts and Reels carrying AI-generated provenance flags."
    ),
    HIDE_MADE_WITH_EDITS(
            "hide_made_with_edits", "ig_hide_made_with_edits", true, Section.ADS_AI, false,
            "Ẩn nhãn công cụ dựng phim và gói nâng cấp",
            "Hide Edits badges and Plus promos",
            "Dọn sạch dòng quảng bá công cụ dựng phim và lời mời nâng cấp tài khoản trả phí.",
            "Strips Made with Edits attribution tags and subscription upsell prompts."
    ),
    HIDE_AD_DATA_REMINDERS(
            "hide_ad_data_reminders", "ig_hide_ad_reminders", true, Section.ADS_AI, false,
            "Bỏ qua lời nhắc cá nhân hóa quảng cáo",
            "Skip ad-data consent reminders",
            "Ngăn các hộp thoại nhắc lựa chọn dữ liệu quảng cáo lặp đi lặp lại.",
            "Suppresses recurring ad-preferences and tracking consent reminder sheets."
    ),
    HIDE_SHOPPING_AND_PROMOS(
            "hide_shopping_and_promos", "ig_hide_shopping_promos", false, Section.ADS_AI, false,
            "Ẩn thẻ mua sắm và biểu ngữ quảng bá",
            "Hide shopping tags and promos",
            "Dọn sạch biểu ngữ nhắc nhở, thẻ sản phẩm và khu vực quảng bá trên ứng dụng.",
            "Hides promotional megaphones and shopping product overlays."
    ),
    HIDE_NOTIFICATION_PROMPTS(
            "hide_notification_prompts", "ig_hide_notif_prompts", true, Section.ADS_AI, false,
            "Chặn hộp thoại ép bật thông báo",
            "Hide turn-on-notifications prompts",
            "Ẩn các lời nhắc yêu cầu cấp quyền thông báo nhưng vẫn giữ nguyên thông báo thật của bạn.",
            "Suppresses notification opt-in nag promotions while preserving real notifications."
    ),

    // ── 5. Feed, Home & Distraction-Free (8) ───────────────────────────────────
    LIMIT_FEED_TO_FOLLOWING(
            "limit_feed_to_following", "ig_limit_feed_following", false, Section.FEED, false,
            "Chỉ hiện bài từ người đang theo dõi",
            "Following-only Home feed",
            "Chuyển bảng tin chính sang nguồn theo dõi theo thời gian để bỏ thuật toán gợi ý.",
            "Injects Home feed pagination headers so the timeline shows only followed accounts."
    ),
    HIDE_HOME_FEED(
            "hide_home_feed", "ig_hide_home_feed", false, Section.FEED, false,
            "Ẩn toàn bộ bảng tin chính",
            "Hide Home feed completely",
            "Chặn tải dòng thời gian trang chủ khi bạn chỉ muốn dùng ứng dụng để nhắn tin và tra cứu.",
            "Blocks Home timeline loading for distraction-free focus sessions."
    ),
    HIDE_REELS_IN_FEED(
            "hide_reels_in_feed", "ig_hide_reels_in_feed", false, Section.FEED, false,
            "Ẩn thẻ Thước phim trên bảng tin",
            "Hide Reels cards inside Home feed",
            "Loại bỏ mục thước phim chèn giữa trang chủ mà vẫn mở xem bình thường ở thẻ riêng.",
            "Filters Reels suggestion shelves out of the main Home timeline."
    ),
    HIDE_EXPLORE_GRID(
            "hide_explore_grid", "ig_hide_explore_grid", false, Section.FEED, false,
            "Ẩn lưới gợi ý trang Khám phá",
            "Hide Explore recommendation grid",
            "Giữ thanh tìm kiếm gọn gàng bằng cách chặn lưới hình ảnh gợi ý gây xao nhãng.",
            "Blocks the recommended Explore grid while keeping Search fully functional."
    ),
    HIDE_STORIES_TRAY(
            "hide_stories_tray", "ig_hide_stories_tray", false, Section.FEED, false,
            "Ẩn hàng Tin trên trang chủ",
            "Hide Stories tray on Home",
            "Ẩn dãy vòng tròn Tin ở đầu bảng tin để giao diện trang chủ tối giản hơn.",
            "Hides the top Stories tray row on the Home screen."
    ),
    HIDE_SUGGESTED_STORIES(
            "hide_suggested_stories", "ig_hide_suggested_stories", true, Section.FEED, false,
            "Ẩn Tin gợi ý từ người lạ",
            "Hide suggested stories in tray",
            "Lọc bỏ các vòng tròn Tin được đề xuất từ tài khoản bạn chưa theo dõi.",
            "Filters recommended non-followed story items out of the Stories tray."
    ),
    HIDE_COMMENTS_EVERYWHERE(
            "hide_comments_everywhere", "ig_hide_comments", false, Section.FEED, false,
            "Ẩn nút và khung bình luận",
            "Hide comments everywhere",
            "Ẩn nút bình luận trên bài viết, thước phim và chặn mở bảng bình luận gây phân tâm.",
            "Hides comment buttons on Feed and Reels and prevents opening the comment sheet."
    ),
    HIDE_LIKE_COUNTS(
            "hide_like_counts", "ig_hide_like_counts", false, Section.FEED, false,
            "Ẩn bộ đếm lượt thích",
            "Hide like counts",
            "Ẩn con số lượt thích dưới bài viết để lướt mạng xã hội nhẹ đầu hơn.",
            "Hides public like counters across posts for calmer browsing."
    ),
    DISABLE_DOUBLE_TAP_LIKE(
            "disable_double_tap_like", "ig_disable_double_tap_like", false, Section.FEED, false,
            "Tắt chạm đúp để thả tim",
            "Disable double-tap to like",
            "Ngăn thả tim nhầm khi chạm đúp vào bài viết, Thước phim, bình luận hoặc tin nhắn.",
            "Blocks accidental double-tap likes across Feed posts, Reels, comments, and chat messages."
    ),
    CONFIRM_BEFORE_LIKE(
            "confirm_before_like", "ig_confirm_before_like", false, Section.FEED, false,
            "Hỏi xác nhận trước khi thả tim",
            "Confirm before liking",
            "Hiện hộp thoại xác nhận trước khi thích bài viết, Thước phim hoặc bình luận để tránh bấm nhầm.",
            "Shows a quick confirmation dialog before liking posts, Reels, or comments to prevent mis-taps."
    ),
    STOP_SWIPE_TO_CREATE(
            "stop_swipe_to_create", "ig_stop_swipe_to_create", false, Section.FEED, false,
            "Chặn vuốt ngang mở máy ảnh từ màn hình chính",
            "Stop swipe to create",
            "Ngăn thao tác vuốt sang phải ngoài ý muốn ở trang chủ mở máy ảnh trong khi nút đăng mới vẫn hoạt động bình thường.",
            "Stops sideways swipes on Home from opening the camera while keeping the create button working."
    ),
    HIDE_PROFILE_SUGGESTED_ACCOUNTS(
            "hide_profile_suggested_accounts", "ig_hide_profile_suggested", false, Section.FEED, false,
            "Ẩn tài khoản gợi ý trên trang cá nhân",
            "Hide suggested accounts on profiles",
            "Loại bỏ dãy gợi ý tài khoản tương tự trên trang cá nhân người khác mà không ảnh hưởng mục Khám phá.",
            "Hides the Suggested for you account chaining carousel on user profiles without disabling Explore."
    ),
    SKIP_COLLECTIONS_TRAY(
            "skip_collections_tray", "ig_skip_collections_tray", false, Section.FEED, false,
            "Bỏ qua khay bộ sưu tập khi lưu bài",
            "Skip collections tray on Save",
            "Lưu bài viết và thước phim trực tiếp với thông báo Đã lưu thay vì bật khay gợi ý tạo bộ sưu tập.",
            "Saves posts and Reels directly with the Saved toast instead of popping up the collections creation tray."
    ),
    KEEP_HOME_SCROLL_PLACE(
            "keep_home_scroll_place", "ig_keep_home_scroll_place", false, Section.FEED, false,
            "Giữ nguyên vị trí cuộn trên Trang chủ",
            "Keep your place in Home",
            "Ngăn Instagram tự tải lại bảng tin và nhảy về đầu trang sau khi chuyển ứng dụng hoặc quay lại từ nền.",
            "Prevents background alarms, warm-start timers, and app resets from reloading Home and jumping back to the top."
    ),

    // ── 6. Reels Controls (4) ──────────────────────────────────────────────────
    DISABLE_REELS_COMPLETELY(
            "disable_reels_completely", "ig_disable_reels", false, Section.REELS, false,
            "Khóa hoàn toàn Thước phim",
            "Disable Reels completely",
            "Chặn luồng tải Thước phim và ẩn thẻ Thước phim để chống cuốn vào video ngắn.",
            "Blocks Reels discovery streams and hides Reels surfaces for distraction-free focus."
    ),
    DISABLE_ENDLESS_REELS_SCROLL(
            "disable_endless_reels_scroll", "ig_disable_endless_reels", false, Section.REELS, false,
            "Chặn vuốt vô tận trên Thước phim",
            "Stop endless Reels scrolling",
            "Vẫn xem được thước phim bạn bè gửi nhưng khóa thao tác vuốt sang video kế tiếp.",
            "Disables vertical swiping to the next Reel while allowing linked Reels to play."
    ),
    KEEP_SCREEN_ON_VIDEO(
            "keep_screen_on_video", "ig_keep_screen_on_video", true, Section.REELS, false,
            "Giữ sáng màn hình khi đang phát video",
            "Keep screen on while playing video",
            "Giữ màn hình sáng khi trình phát video yêu cầu phát chủ động mà không khóa tắt khi tạm dừng.",
            "Keeps the display awake during active video playback while allowing sleep when paused."
    ),
    CONSCIOUS_SCROLL_GATE(
            "conscious_scroll_gate", "ig_conscious_gate", false, Section.REELS, false,
            "Cổng nhắc tỉnh táo và khóa tập trung",
            "Conscious Gate and Focus Lock",
            "Nhắc nghỉ khi vượt hạn mức dùng trong ngày và hỗ trợ khóa tập trung chống tắt nhanh trong 24 giờ.",
            "Shows a mindful breathing gate after daily time limits with optional 24-hour Focus Lock protection."
    ),
    STOP_VIDEO_LOOPING(
            "stop_video_looping", "ig_stop_video_looping", false, Section.REELS, false,
            "Tắt tự động lặp lại video",
            "Stop video looping",
            "Ngăn Thước phim và video trên bảng tin lặp vô hạn sau khi phát xong một lượt.",
            "Prevents Reels and feed videos from looping endlessly after finishing playback."
    ),
    DISABLE_VIDEO_AUTOPLAY(
            "disable_video_autoplay", "ig_disable_video_autoplay", false, Section.REELS, false,
            "Tắt tự động phát video (chạm để phát)",
            "Disable video autoplay",
            "Giữ video đứng yên khi lướt bảng tin và chỉ phát khi bạn chủ động chạm vào.",
            "Stops videos from autoplaying as you scroll and plays only when you tap."
    ),
    START_MEDIA_WITH_SOUND(
            "start_media_with_sound", "ig_start_media_with_sound", false, Section.REELS, false,
            "Tự mở âm thanh khi xem Thước phim và Tin",
            "Start Reels and Stories with sound",
            "Tự bật tiếng khi mở Thước phim hoặc Tin nếu điện thoại đang bật âm lượng, và tự tắt lại khi thoát.",
            "Automatically unmutes Reels and Stories when media volume is up and restores mute on exit."
    ),

    // ── 7. Stories Controls (3) ────────────────────────────────────────────────
    DISABLE_STORY_SWIPE_UP(
            "disable_story_swipe_up", "ig_disable_story_swipe_up", false, Section.STORIES, false,
            "Chặn vuốt lên trả lời nhầm trên Tin",
            "Disable Story swipe-up reply",
            "Ngăn mở hộp trả lời hoặc cảm xúc ngoài ý muốn khi vuốt từ cạnh dưới lúc xem Tin.",
            "Blocks accidental upward swipe gestures on Stories that trigger reply sheets."
    ),
    STORY_MENTION_INDICATOR(
            "story_mention_indicator", "ig_story_mentions", true, Section.STORIES, false,
            "Ghi nhận thẻ nhắc ẩn trên Tin",
            "Inspect hidden Story mentions",
            "Phát hiện các tài khoản bị thu nhỏ hoặc giấu kín trong nhãn gắn thẻ của Tin và lưu nhật ký cục bộ.",
            "Inspects hidden or shrunken account mentions on bound Story items in local diagnostics."
    ),
    DISABLE_HIGHLIGHTS(
            "disable_highlights", "ig_disable_highlights", false, Section.STORIES, false,
            "Ẩn mục Tin nổi bật trên trang cá nhân",
            "Hide profile Story Highlights",
            "Gọn gàng hóa trang cá nhân bằng cách ẩn dãy vòng tròn Tin nổi bật phía trên lưới ảnh.",
            "Blocks the Story Highlights tray requests on profile headers for cleaner layouts."
    ),
    STOP_STORY_AUTO_ADVANCE(
            "stop_story_auto_advance", "ig_stop_story_auto_advance", false, Section.STORIES, false,
            "Chặn Tin tự động chuyển tiếp",
            "Stop Story auto-advance",
            "Giữ nguyên Tin hiện tại khi thanh thời gian chạy hết để bạn đọc kỹ hơn trước khi chạm chuyển.",
            "Holds the current Story when its timer finishes instead of automatically advancing to the next item."
    ),
    KEEP_STORIES_PLAYING_ON_ZOOM(
            "keep_stories_playing_on_zoom", "ig_keep_story_zoom_play", false, Section.STORIES, false,
            "Giữ Tin tiếp tục phát khi phóng to",
            "Keep stories playing while zooming",
            "Ngăn việc chụm hai ngón phóng to làm tạm dừng Tin video, nhưng vẫn giữ nguyên tạm dừng khi bạn nhấn giữ trước đó.",
            "Keeps video Stories playing while pinching to zoom while preserving manual long-press pauses."
    ),

    // ── 8. Direct Messages & Chat (6) ──────────────────────────────────────────
    KEEP_DM_SCROLL_POSITION(
            "keep_dm_scroll_position", "ig_keep_dm_scroll", true, Section.DM, false,
            "Giữ nguyên vị trí cuộn khi trả lời tin nhắn",
            "Keep DM scroll position on reply",
            "Ngăn đoạn chat tự giật xuống cuối trang khi bạn đang đọc lại tin cũ và trả lời.",
            "Prevents the Direct thread from snapping to the bottom when replying to older messages."
    ),
    HIDE_NOTES_TRAY(
            "hide_notes_tray", "ig_hide_notes_tray", false, Section.DM, false,
            "Ẩn hàng Ghi chú trong hộp thư",
            "Hide Notes tray in Direct inbox",
            "Dọn sạch bong bóng ghi chú phía trên danh sách tin nhắn ở cả giao diện mới và cũ.",
            "Removes the Notes bubble tray from the Direct inbox across View and Compose layouts."
    ),
    DISABLE_DISAPPEARING_SWIPE(
            "disable_disappearing_swipe", "ig_disable_vanish_swipe", false, Section.DM, false,
            "Chặn vuốt bật chế độ tin nhắn tự hủy",
            "Disable Vanish Mode swipe-up",
            "Vô hiệu hóa thao tác vuốt từ đáy màn hình làm bật nhầm chế độ trò chuyện tự xóa.",
            "Blocks the bottom pull-up gesture that accidentally enters Vanish Mode."
    ),
    MAKE_EPHEMERAL_PERMANENT(
            "make_ephemeral_permanent", "ig_ephemeral_permanent", false, Section.DM, false,
            "Giữ ảnh và video xem một lần phát lại",
            "Unlimited replay for View Once media",
            "Chặn tín hiệu hết hạn lượt xem để không khóa ảnh và video gửi kiểu xem một lần.",
            "Blocks view-once expiration signals so disappearing chat media remains replayable."
    ),
    HIDE_DM_SUGGESTED_ACCOUNTS(
            "hide_dm_suggested_accounts", "ig_hide_dm_suggested", true, Section.DM, false,
            "Ẩn tài khoản gợi ý trong hộp thư",
            "Hide suggested accounts in DMs",
            "Lọc danh sách người lạ gợi ý nhắn tin khỏi trang hộp thư và hộp tìm kiếm người nhận.",
            "Filters suggested non-follower accounts out of the Direct inbox and recipient rankings."
    ),
    CHAT_ONLY_MODE(
            "chat_only_mode", "ig_chat_only_mode", false, Section.DM, false,
            "Chế độ chỉ nhắn tin tập trung",
            "Direct-only focus mode",
            "Mở thẳng hộp thư tin nhắn và tắt Bảng tin, Thước phim, Tin, Khám phá để dùng như ứng dụng nhắn tin.",
            "Turns Instagram into a minimal messenger by hiding Feed, Reels, Stories, and Explore."
    ),
    CONFIRM_BEFORE_CALL(
            "confirm_before_call", "ig_confirm_before_call", false, Section.DM, false,
            "Hỏi xác nhận trước khi gọi điện",
            "Confirm before calling",
            "Chặn bấm nhầm nút gọi thoại hoặc gọi hình trong đoạn chat bằng hộp thoại xác nhận nhanh.",
            "Prevents accidental voice or video calls in Direct threads with a confirmation dialog."
    ),

    // ── 9. Media Download, Instants & Creation (7) ─────────────────────────────
    DOWNLOAD_MEDIA_HD(
            "download_media_hd", "ig_download_media_hd", true, Section.MEDIA, false,
            "Tải ảnh, Thước phim và Tin chất lượng gốc",
            "Download Posts, Reels, and Stories HD",
            "Tải thẳng tệp độ phân giải cao về thư viện qua MediaStore chuẩn không dính hình mờ.",
            "Downloads full-resolution photos, Reels, carousels, and Stories cleanly via Scoped Storage MediaStore."
    ),
    SAVE_PROFILE_PICTURE(
            "save_profile_picture", "ig_save_profile_pic", true, Section.MEDIA, false,
            "Xem và lưu ảnh đại diện siêu nét",
            "View and save HD profile pictures",
            "Nhấn giữ ảnh đại diện trên bất kỳ trang cá nhân nào để tải ngay bản chất lượng cao.",
            "Long-press any profile avatar to download the full-resolution HD profile picture."
    ),
    SAVE_INSTANTS_MEDIA(
            "save_instants_media", "ig_save_instants", true, Section.MEDIA, false,
            "Lưu khoảnh khắc ảnh nhanh không giới hạn",
            "Save Instants to gallery and vault",
            "Lưu giữ khoảnh khắc chụp nhanh và xem lại kho lưu trữ cục bộ an toàn trên máy.",
            "Saves QuickSnap Instants media and keeps a local vault index on device."
    ),
    EXTERNAL_DOWNLOADER_HANDOFF(
            "external_downloader_handoff", "ig_external_downloader", false, Section.MEDIA, false,
            "Chuyển liên kết sang trình tải ngoài",
            "External downloader handoff",
            "Gửi liên kết bài viết, Tin và Thước phim sang ứng dụng tải đa phương tiện ngoài khi tải.",
            "Hands off Posts, Stories, and Reels URLs to external downloader apps on download tap."
    ),
    FULL_RESOLUTION_UPLOADS(
            "full_resolution_uploads", "ig_full_res_uploads", false, Section.MEDIA, false,
            "Tải lên ảnh và Tin giữ nguyên chất lượng",
            "High-quality photo and Story uploads",
            "Nâng chất lượng nén JPEG cục bộ lên mức tối đa để ảnh đăng bớt vỡ hạt và nhòe màu.",
            "Boosts local JPEG compression quality to 100% before upload to minimize blur and banding."
    ),
    PRESERVE_POST_CAPTION(
            "preserve_post_caption", "ig_preserve_caption", true, Section.MEDIA, false,
            "Sửa lỗi mất nội dung chú thích khi đăng bài",
            "Preserve post caption draft fix",
            "Giữ nguyên văn bản chú thích vừa gõ khi chuyển bước chỉnh sửa bài viết mới.",
            "Fixes the upstream draft bug that wipes typed captions when advancing publish steps."
    ),
    PASSIVE_FOLLOWER_TRACKER(
            "passive_follower_tracker", "ig_follower_tracker", false, Section.MEDIA, false,
            "Theo dõi người hủy theo dõi an toàn",
            "Passive follower snapshot tracker",
            "Tự chụp danh sách người theo dõi khi bạn lướt xem và so sánh hoàn toàn cục bộ, không gọi thêm mạng.",
            "Passively snapshots followers as you browse and computes local diffs with zero extra API calls."
    ),
    DOWNLOAD_DM_VOICE_AND_MEDIA(
            "download_dm_voice_and_media", "ig_download_dm_voice_media", true, Section.MEDIA, false,
            "Tải tin nhắn thoại và phương tiện trong chat",
            "Download DM voice notes and media",
            "Mở nút Lưu trong thực đơn tin nhắn để tải ghi âm về thư mục Nhạc và lưu ảnh hoặc video trong chat.",
            "Enables Save in chat message menus to download voice notes to Music and save chat media."
    ),
    STRIP_UPLOAD_EXIF_GPS(
            "strip_upload_exif_gps", "ig_strip_upload_exif_gps", true, Section.MEDIA, false,
            "Xóa siêu dữ liệu EXIF và vị trí GPS khi tải ảnh lên",
            "Strip photo EXIF and GPS on upload",
            "Tự động gỡ toàn bộ thông tin máy ảnh, thời gian và tọa độ vị trí khỏi ảnh JPEG trước khi đăng.",
            "Losslessly scrubs camera EXIF, GPS coordinates, IPTC, and comments from uploaded JPEG photos."
    ),
    PREFER_VP9_OVER_AV1(
            "prefer_vp9_over_av1", "ig_prefer_vp9_over_av1", false, Section.MEDIA, true,
            "Ưu tiên luồng video VP9 thay cho AV1",
            "Ask for VP9 instead of AV1",
            "Báo không hỗ trợ giải mã phần cứng AV1 trong trạng thái thiết bị để máy chủ ưu tiên cấp luồng VP9 dễ tương thích hơn.",
            "Reports no hardware AV1 decoder in device status so video requests prefer widely compatible VP9 streams."
    ),

    // ── 10. Navigation, Appearance & Display (9) ───────────────────────────────
    AMOLED_PURE_BLACK(
            "amoled_pure_black", "ig_amoled_pure_black", false, Section.APPEARANCE, true,
            "Giao diện đen tuyền tiết kiệm màn hình OLED",
            "True AMOLED pure-black theme",
            "Chuyển nền xám tối sang đen tuyền ở cả tài nguyên và giao diện Compose (khởi động lại để áp dụng hoàn toàn).",
            "Switches dark surfaces to true pure black across XML and Compose themes (restart for full effect)."
    ),
    ACCENT_COLOR_STUDIO(
            "accent_color_studio", "ig_accent_studio", false, Section.APPEARANCE, false,
            "Đổi bảng màu nhấn giao diện điều khiển",
            "Custom Accent Color Studio",
            "Tùy biến màu nhấn sang hồng cực quang, tím oải hương, xanh ngọc hoặc mã màu hex riêng.",
            "Applies custom accent palettes across the X0R Control Hub, floating pill, and settings banner."
    ),
    LIQUID_GLASS_TAB_BAR(
            "liquid_glass_tab_bar", "ig_liquid_glass_nav", false, Section.APPEARANCE, false,
            "Thanh điều hướng kính mờ hiện đại",
            "Liquid Glass navigation bar",
            "Tạo hiệu ứng thanh điều hướng kính mờ bo tròn nổi mượt mà và trả nguyên bản khi tắt.",
            "Renders a sleek translucent floating pill tab bar with clean restoration when disabled."
    ),
    CUSTOMIZE_NAV_TABS(
            "customize_nav_tabs", "ig_customize_nav_tabs", false, Section.APPEARANCE, true,
            "Tùy chỉnh ẩn hiện thẻ thanh điều hướng",
            "Customize bottom navigation tabs",
            "Ẩn các thẻ không dùng như Thước phim, Khám phá hoặc Đăng mới và chọn thẻ mở mặc định.",
            "Hides unwanted bottom tabs such as Reels, Explore, or Create and overrides the startup tab."
    ),
    FORCE_SDR_DISPLAY(
            "force_sdr_display", "ig_force_sdr", false, Section.APPEARANCE, false,
            "Tắt HDR chói mắt khi xem ảnh và video",
            "Force SDR display mode",
            "Giữ độ sáng đồng đều khi xem bài viết và thước phim HDR vào ban đêm.",
            "Forces standard dynamic range color rendering to eliminate blinding HDR brightness spikes."
    ),
    SCREEN_REFRESH_RATE(
            "screen_refresh_rate", "ig_refresh_rate_lock", false, Section.APPEARANCE, false,
            "Khóa tần số quét màn hình mượt mà",
            "High refresh rate display lock",
            "Ưu tiên chế độ hiển thị tần số quét cao và trả về mặc định hệ thống khi tắt.",
            "Prefers the highest supported display refresh rate mode and restores default when disabled."
    ),
    AMOLED_NIGHT_DIMMER(
            "amoled_night_dimmer", "ig_night_dimmer", false, Section.APPEARANCE, false,
            "Lọc ánh sáng xanh và giảm sáng ban đêm",
            "AMOLED night dimmer and blue filter",
            "Phủ lớp lọc ấm dịu mắt khi dùng ứng dụng trong phòng tối mà không ảnh hưởng ảnh chụp màn hình.",
            "Applies a gentle warm night dimmer tint inside the app without affecting screenshots."
    ),
    CUSTOM_HOME_HEADER(
            "custom_home_header", "ig_custom_home_header", false, Section.APPEARANCE, false,
            "Đổi chữ tiêu đề màn hình chính",
            "Custom Home header text",
            "Thay thế tiêu đề góc trên màn hình chính bằng tên riêng của bạn.",
            "Replaces the top Home action bar title text with your own custom greeting."
    ),
    HIDE_INSTAGRAM_POPUPS(
            "hide_instagram_popups", "ig_hide_popups", false, Section.APPEARANCE, false,
            "Ẩn thông báo nổi làm phiền",
            "Suppress noisy refresh error toasts",
            "Chặn các thông báo nổi lặp lại như lỗi không làm mới được bảng tin (tắt mặc định để không ẩn thông báo cần thiết).",
            "Suppresses repetitive internal toast popups (off by default so normal system alerts remain visible)."
    ),
    HIDE_PROFILE_THREADS_BUTTON(
            "hide_profile_threads_button", "ig_hide_profile_threads", false, Section.APPEARANCE, false,
            "Ẩn nút và thẻ quảng bá Threads trên hồ sơ",
            "Hide Threads button on profiles",
            "Loại bỏ biểu tượng Threads trên thanh đầu trang cá nhân và thẻ liên kết Threads dưới tiểu sử.",
            "Removes the Threads icon from the profile action bar and hides the Threads bio badge."
    ),
    ALLOW_LANDSCAPE_SPLIT_SCREEN(
            "allow_landscape_split_screen", "ig_allow_landscape_split", false, Section.APPEARANCE, false,
            "Cho phép xoay ngang và chia đôi màn hình",
            "Allow landscape and split-screen",
            "Gỡ khóa hướng dọc cứng nhắc để dùng Instagram ở chế độ xoay ngang hoặc đa cửa sổ linh hoạt.",
            "Removes forced portrait orientation locks and enables multi-window split-screen resizing."
    ),
    SHOW_FOLLOWS_YOU_BADGE(
            "show_follows_you_badge", "ig_show_follows_you_badge", true, Section.APPEARANCE, false,
            "Hiện nhãn đang theo dõi bạn trên hồ sơ",
            "Show if a profile follows you",
            "Hiển thị trực tiếp trạng thái Theo dõi bạn, Theo dõi lẫn nhau hoặc Không theo dõi bạn ngay cạnh tên hồ sơ.",
            "Displays Follows you, Mutual, or Doesn't follow you directly beside the profile header name."
    ),
    VIDEO_TEXTURE_GLASS(
            "video_texture_glass", "ig_video_texture_glass", false, Section.APPEARANCE, false,
            "Kính mờ trong suốt trên video (TextureView)",
            "Glass over videos via TextureView",
            "Phát video bằng TextureView thay cho SurfaceView để thanh kính mờ khúc xạ video mượt mà và giảm chói HDR.",
            "Plays video on TextureView instead of SurfaceView so Liquid Glass bars refract live video cleanly."
    ),
    REMOVE_BOTTOM_SPACE(
            "remove_bottom_space", "ig_remove_bottom_space", false, Section.APPEARANCE, true,
            "Xóa khoảng trống thừa dưới thanh điều hướng",
            "Remove empty space under bottom bar",
            "Loại bỏ khoảng đệm đoán chiều cao thanh điều hướng bị thừa trên máy ẩn thanh cử chỉ hoặc cửa sổ nổi.",
            "Removes the guessed navigation bar gap under the tab bar when the gesture hint is hidden or in pop-up view."
    ),

    // ── 11. Telemetry, Notifications & System (5) ──────────────────────────────
    BLOCK_TELEMETRY_TRACKERS(
            "block_telemetry_trackers", "ig_block_telemetry", true, Section.SYSTEM, false,
            "Chặn thu thập nhật ký và mã quảng cáo",
            "Block Analytics2 and AD_ID trackers",
            "Cắt đứt các luồng gửi thống kê hành vi, quảng cáo và đồng bộ danh bạ ngầm về máy chủ.",
            "Blocks background Analytics2 telemetry uploads, ad-tracking beacons, and silent data pings."
    ),
    BLOCK_CRASH_DIAGNOSTICS(
            "block_crash_diagnostics", "ig_block_crash_bloat", true, Section.SYSTEM, false,
            "Tắt dịch vụ gửi báo cáo nền tốn pin",
            "Disable background diagnostics bloat",
            "Chặn các đầu cuối gửi báo cáo chẩn đoán và theo dõi hiệu năng nền để tiết kiệm pin.",
            "Blocks background crash-telemetry and diagnostic upload endpoints to save battery."
    ),
    FORCE_NOTIFICATION_GROUPING(
            "force_notification_grouping", "ig_force_notif_group", false, Section.SYSTEM, false,
            "Gom nhóm thông báo gọn gàng theo tài khoản",
            "Force clean notification grouping",
            "Tổ chức thông báo tin nhắn và tương tác gọn theo tài khoản thay vì tách rời từng dòng.",
            "Groups notifications cleanly per account or unified channel so the shade stays organized."
    ),
    STOP_BACKGROUND_WAKEUPS(
            "stop_background_wakeups", "ig_stop_bg_wakeups", false, Section.SYSTEM, false,
            "Giảm đánh thức nền tiết kiệm pin",
            "Reduce background wake-ups",
            "Chặn các yêu cầu đồng bộ ngầm và tải trước không cần thiết để kéo dài thời lượng pin.",
            "Drops non-essential background prefetch and periodic sync network requests to reduce battery drain."
    ),
    HIDE_CLUTTER_UFI_BUTTONS(
            "hide_clutter_ufi_buttons", "ig_hide_clutter_ufi", false, Section.SYSTEM, false,
            "Ẩn nút Đăng lại và biểu tượng rườm rà",
            "Hide Repost and clutter action buttons",
            "Giữ thanh tương tác dưới mỗi bài viết gọn gàng, chỉ giữ lại các nút chính.",
            "Removes extraneous Repost and promotional UFI toggles beneath posts."
    ),
    DISABLE_HAPTICS(
            "disable_haptics", "ig_disable_haptics", false, Section.SYSTEM, false,
            "Tắt rung phản hồi trong ứng dụng",
            "Disable in-app haptic feedback",
            "Chặn toàn bộ phản hồi rung khi thả tim, chuyển thẻ hoặc cuộn trong ứng dụng để tiết kiệm pin.",
            "Silences in-app vibration feedback on likes, swipes, and controls without affecting system calls."
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit", "ig_double_back_exit", false, Section.SYSTEM, false,
            "Nhấn quay lại hai lần để thoát",
            "Double-back press to exit",
            "Yêu cầu nhấn nút Quay lại hai lần trong hai giây tại màn hình chính để tránh thoát ứng dụng nhầm.",
            "Requires pressing Back twice within two seconds on Home to prevent accidental app exits."
    ),
    FIX_NOTIFICATION_REGISTRATION_CRASH(
            "fix_notification_registration_crash", null, true, Section.SYSTEM, false,
            "Sửa lỗi văng khi đăng ký thông báo đẩy (Android 12+)",
            "Fix push notification registration crash (Android 12+)",
            "Bổ sung cờ PendingIntent.FLAG_IMMUTABLE khi đăng ký mã thông báo để tránh văng ứng dụng lúc mở trên Android 12 trở lên.",
            "Ensures PendingIntent.FLAG_IMMUTABLE on IID token registration broadcasts to prevent Android 12+ startup crashes."
    ),

    // ── 12. Wave M Superset Expansion (+20 verified zero-stub features) ─────────
    HIDE_INSTANTS(
            "hide_instants", "ig_hide_instants", false, Section.DM, false,
            "Ẩn mục Ảnh nhanh Instants trong tin nhắn",
            "Hide Instants",
            "Gỡ chồng thẻ Ảnh nhanh Instants ra khỏi màn hình hộp thư trực tiếp.",
            "Hides the Instants quick-photo stack from Direct Messages."
    ),
    INBOX_TABS(
            "inbox_tabs", "ig_inbox_tabs", false, Section.DM, true,
            "Bật thẻ Chính và Chung trong hộp thư",
            "Primary and General tabs",
            "Kích hoạt phân loại hộp thư Chính và Chung giống tài khoản chuyên nghiệp cho mọi tài khoản.",
            "Enables the Primary and General inbox tabs for personal accounts after restart."
    ),
    SPLIT_NOTES_ROW(
            "split_notes_row", "ig_split_notes_row", false, Section.DM, true,
            "Tách hàng Ghi chú thành ba nhóm riêng",
            "Split the notes row",
            "Chia thanh Ghi chú đầu hộp thư thành các ngăn riêng cho Ảnh nhanh, Ghi chú và Tin.",
            "Splits the top inbox notes row into separate stacks after restart."
    ),
    HIDE_KINDNESS_REMINDER(
            "hide_kindness_reminder", "ig_hide_kindness_reminder", true, Section.DM, false,
            "Ẩn biểu ngữ nhắc nhở Tiêu chuẩn cộng đồng",
            "Hide the Community Standards reminder",
            "Loại bỏ thanh nhắc giữ thái độ tôn trọng ở cuối cuộc trò chuyện cá nhân và phòng chat công khai.",
            "Removes the respectful-community reminder banner from the bottom of direct and public chats."
    ),
    HIDE_PLUS_UPSELL(
            "hide_plus_upsell", "ig_hide_plus_upsell", true, Section.ADS_AI, false,
            "Ẩn lời mời dùng thử Instagram Plus",
            "Hide Instagram Plus prompts",
            "Chặn các biểu ngữ và hộp thoại mời đăng ký Instagram Plus trong tin nhắn, Tin và trình đơn.",
            "Suppresses Instagram Plus subscription upsell offers across chats, stories, and menus."
    ),
    SKIP_SETUP_POPUPS(
            "skip_setup_popups", "ig_skip_setup_popups", true, Section.PRIVACY, false,
            "Bỏ qua hộp thoại xin danh bạ và vị trí",
            "Skip the contacts and location popups",
            "Tự động bỏ qua các màn hình nhắc đồng bộ danh bạ và bật dịch vụ vị trí khi mới mở ứng dụng.",
            "Automatically skips cold-start Bloks setup prompts asking to sync contacts or enable location services."
    ),
    LOOP_STORY(
            "loop_story", "ig_loop_story", false, Section.STORIES, false,
            "Phát lặp lại Tin đang xem",
            "Loop a story",
            "Phát lại Tin hiện tại từ đầu khi kết thúc thay vì tự động chuyển sang Tin tiếp theo.",
            "Replays the current story from the beginning when it finishes instead of advancing automatically."
    ),
    SMOOTH_STORY_OPEN(
            "smooth_story_open", "ig_smooth_story_open", false, Section.STORIES, false,
            "Hiệu ứng mở Tin mượt và dịu hơn",
            "Smooth story opening",
            "Giảm độ cứng lò xo hoạt ảnh mở Tin xuống mức êm dịu, không giật nảy khi phóng to từ vòng tròn Tin.",
            "Softens the story reveal spring stiffness and critically damps bounce for a smoother opening animation."
    ),
    SHOW_STORY_EXACT_TIME(
            "show_story_exact_time", "ig_show_story_exact_time", false, Section.STORIES, false,
            "Hiển thị ngày giờ đăng Tin chính xác",
            "Show a story's exact time",
            "Thay nhãn thời gian tương đối trên Tin bằng ngày và giờ đăng chính xác theo múi giờ máy.",
            "Replaces relative story timestamps with the exact localized posting date and time."
    ),
    PINCH_ZOOM_REELS(
            "pinch_zoom_reels", "ig_pinch_zoom_reels", false, Section.REELS, true,
            "Chụm hai ngón để phóng to Thước phim",
            "Pinch to zoom on Reels",
            "Cho phép dùng hai ngón tay phóng to trực tiếp khi đang xem Thước phim giống như xem ảnh.",
            "Enables two-finger pinch-to-zoom gestures on playing Reels after restart."
    ),
    KEEP_REELS_TOP_BAR(
            "keep_reels_top_bar", "ig_keep_reels_top_bar", false, Section.REELS, false,
            "Giữ thanh tiêu đề phía trên Thước phim",
            "Keep the Reels top bar",
            "Cố định thanh tiêu đề Reels và các nút phía trên không bị ẩn đi khi cuộn qua các video.",
            "Keeps the Reels header title and action buttons anchored at the top while swiping through videos."
    ),
    HIDE_REEL_FAST_PLAY_LABEL(
            "hide_reel_fast_play_label", "ig_hide_reel_fast_play_label", false, Section.REELS, false,
            "Ẩn nhãn 2x nổi khi giữ tua nhanh Reels",
            "Hide the 2x popup on Reels",
            "Ẩn biểu tượng 2x và thông báo khóa tốc độ nổi đè lên video trong khi vẫn giữ thao tác tua nhanh.",
            "Hides the floating 2x speed overlay and speed-lock toast messages while keeping 2x playback active."
    ),
    HIDE_ACTIVITY_BUBBLES(
            "hide_activity_bubbles", "ig_hide_activity_bubbles", false, Section.FEED, false,
            "Ẩn bong bóng hoạt động bạn bè trên bài viết",
            "Hide activity bubbles",
            "Gỡ các vòng tròn ảnh đại diện nhỏ báo bạn bè đã thích hoặc bình luận trên bài đăng và Reels.",
            "Hides friend activity avatar bubbles overlaid on feed posts and Reels."
    ),
    HIDE_PROFILE_NOTES(
            "hide_profile_notes", "ig_hide_profile_notes", false, Section.FEED, false,
            "Ẩn bong bóng Ghi chú trên ảnh đại diện trang cá nhân",
            "Hide Notes on profile pictures",
            "Gỡ bong bóng Ghi chú nổi trên ảnh đại diện ở trang cá nhân mà vẫn giữ nguyên Ghi chú trong hộp thư.",
            "Removes floating Notes bubbles from profile avatars while keeping Notes in Messages untouched."
    ),
    STOP_TAB_SWIPING(
            "stop_tab_swiping", "ig_stop_tab_swiping", false, Section.FEED, false,
            "Chặn vuốt ngang chuyển giữa các thẻ chính",
            "Stop swiping between tabs",
            "Ngăn thao tác vuốt ngang vô tình chuyển giữa Trang chủ và Reels nhưng vẫn bấm thanh điều hướng bình thường.",
            "Disables accidental horizontal swipes between main tabs while keeping tab bar taps and carousels working."
    ),
    OPEN_COMMENTS_NO_KEYBOARD(
            "open_comments_no_keyboard", "ig_open_comments_no_keyboard", false, Section.FEED, false,
            "Mở bình luận không tự bật bàn phím",
            "Open comments without the keyboard",
            "Giữ bàn phím đóng gọn khi mở mục bình luận và chỉ hiện lên khi bạn tự chạm vào ô nhập.",
            "Opens comment sheets with the keyboard collapsed until you explicitly tap the input field or Reply."
    ),
    KEEP_HOME_TOP_BAR(
            "keep_home_top_bar", "ig_keep_home_top_bar", false, Section.FEED, false,
            "Cố định thanh tiêu đề Trang chủ khi cuộn",
            "Keep Home's top bar",
            "Giữ nguyên logo và các nút góc trên của Trang chủ luôn hiển thị rõ khi cuộn bảng tin.",
            "Keeps the Home header logo and buttons pinned at the top while scrolling the feed."
    ),
    BACK_LEAVES_HOME(
            "back_leaves_home", "ig_back_leaves_home", false, Section.FEED, false,
            "Nhấn Quay lại trên Trang chủ để thoát ngay",
            "Back leaves Home",
            "Cho phép phím Quay lại trên Trang chủ thoát ứng dụng ngay thay vì cuộn lên đầu và tải lại bảng tin.",
            "Lets pressing Back on Home exit immediately instead of scrolling to the top and refreshing the feed."
    ),
    HIDE_FEED_AUDIO_ICON(
            "hide_feed_audio_icon", "ig_hide_feed_audio_icon", false, Section.FEED, false,
            "Ẩn biểu tượng loa và gắn thẻ góc bài viết",
            "Hide the audio icon on posts",
            "Gỡ nút loa và biểu tượng người được gắn thẻ ở góc video bảng tin trong khi chạm video vẫn bật tắt tiếng.",
            "Hides the corner speaker and tagged-people badges on feed posts while tapping videos still toggles sound."
    ),
    HIDE_COMMENT_EMOJI_ROW(
            "hide_comment_emoji_row", "ig_hide_comment_emoji_row", false, Section.FEED, false,
            "Ẩn hàng biểu tượng cảm xúc nhanh trong bình luận",
            "Hide the comment emoji row",
            "Loại bỏ dải biểu tượng cảm xúc nhanh phía trên ô viết bình luận cho gọn không gian đọc.",
            "Removes the quick-reaction emoji strip above the comment composer box."
    );

    public enum Section {
        PRIVACY("Quyền riêng tư & Ẩn danh", "Privacy & Ghost Mode", 0xFFF43F5E),
        ADS_AI("Quảng cáo & Trí tuệ nhân tạo", "Ads & Meta AI", 0xFFFB923C),
        FEED("Bảng tin & Tập trung", "Feed & Focus", 0xFF34D399),
        REELS("Điều khiển Thước phim", "Reels Controls", 0xFFA78BFA),
        STORIES("Điều khiển Tin", "Stories Controls", 0xFF38BDF8),
        DM("Tin nhắn trực tiếp", "Direct Messages", 0xFF60A5FA),
        MEDIA("Tải phương tiện & Sáng tạo", "Media & Creation", 0xFF2DD4BF),
        APPEARANCE("Giao diện & Hiển thị", "Appearance & Display", 0xFFE879F9),
        TOOLS("Công cụ chuyên sâu", "Power Tools", 0xFFFBBF24),
        SYSTEM("Hệ thống & Tiết kiệm pin", "Telemetry & System", 0xFF94A3B8),
        SETUP("Cài đặt gốc & Tương thích", "Setup & Compatibility", 0xFF818CF8);

        public final String titleVi;
        public final String titleEn;
        public final int accentColor;

        Section(String titleVi, String titleEn, int accentColor) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
            this.accentColor = accentColor;
        }

        public String localizedTitle() {
            return InstagramI18n.t(titleVi, titleEn);
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final boolean restartRequired;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    private static final Map<String, InstagramPatchFeature> BY_ID = new HashMap<>();

    static {
        for (InstagramPatchFeature f : values()) {
            BY_ID.put(f.id, f);
        }
    }

    InstagramPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            boolean restartRequired,
            String titleVi,
            String titleEn,
            String descVi,
            String descEn
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.restartRequired = restartRequired;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public static InstagramPatchFeature byId(String id) {
        return id != null ? BY_ID.get(id) : null;
    }

    public boolean isToggleable() {
        return prefKey != null;
    }

    public String localizedTitle() {
        return InstagramI18n.t(titleVi, titleEn);
    }

    public String localizedDesc() {
        return InstagramI18n.t(descVi, descEn);
    }
}
