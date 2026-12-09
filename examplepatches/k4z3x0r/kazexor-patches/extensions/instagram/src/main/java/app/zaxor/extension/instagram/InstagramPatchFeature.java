package app.zaxor.extension.instagram;

import java.util.HashMap;
import java.util.Map;

/**
 * Canonical 239-feature catalog for Instagram X0R, synced 1:1 with Kotlin {@code InstagramFeatureId}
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
    ),

    // ── 13. Wave O Direct Messages & Privacy Superset (15) ────────────────────
    CHAT_BUBBLES(
            "chat_bubbles", "ig_wo_chat_bubbles", false, Section.DM, false,
            "Bong bóng trò chuyện Android",
            "Android Chat Bubbles",
            "Gắn siêu dữ liệu bong bóng trò chuyện Android 11+ cho thông báo tin nhắn trực tiếp mà không cần quyền vẽ đè.",
            "Attaches Android 11+ Chat Bubble metadata to Direct Message notifications without overlay permissions."
    ),
    CALL_BLOCKER(
            "call_blocker", "ig_wo_call_blocker", false, Section.PRIVACY, false,
            "Chặn cuộc gọi đến",
            "Call blocker",
            "Lặng lẽ chặn cuộc gọi thoại và video đến theo danh sách cho phép hoặc chặn để điện thoại không đổ chuông.",
            "Silently drops incoming audio and video calls based on your allowlist or blocklist so your phone never rings."
    ),
    COPY_CHAT_BUTTON_LINKS(
            "copy_chat_button_links", "ig_wo_copy_chat_button_links", false, Section.DM, false,
            "Sao chép liên kết nút trong tin nhắn",
            "Copy chat button links",
            "Sao chép đường dẫn ẩn đằng sau các nút hành động trong hộp thư và tự động gỡ tham số theo dõi.",
            "Copies hidden URLs behind Direct Message CTA buttons to your clipboard with tracking parameters stripped."
    ),
    BLOCK_GHOST_ACTIONS(
            "block_ghost_actions", "ig_wo_block_ghost_actions", false, Section.PRIVACY, false,
            "Khóa thao tác làm lộ chế độ Ẩn danh",
            "Block ghost-breaking actions",
            "Ngăn bấm nhầm thích, trả lời, bình luận hoặc chia sẻ khi đang bật chế độ Ẩn danh.",
            "Guards accidental likes, story replies, comments, shares, and posts while Ghost Mode is active."
    ),
    GLASS_CHAT_AND_WALLPAPER(
            "glass_chat_and_wallpaper", "ig_wo_glass_chat_wallpaper", false, Section.DM, false,
            "Giao diện kính mờ và hình nền trò chuyện",
            "Frosted glass chat and wallpaper",
            "Tạo thanh kính mờ bán trong suốt và hỗ trợ hình nền tùy chỉnh trong khung trò chuyện.",
            "Applies frosted translucent glass bars and optional custom wallpaper styling inside DM threads."
    ),
    CENTER_CHAT_HEADER(
            "center_chat_header", "ig_wo_center_chat_header", false, Section.DM, false,
            "Căn giữa tiêu đề khung trò chuyện",
            "Center chat header title",
            "Căn giữa tên người nhận và phụ đề gọn gàng trên thanh tiêu đề hội thoại.",
            "Centers the recipient name and subtitle inside the Direct Message thread header bar."
    ),
    CHAT_HISTORY_TOOLS(
            "chat_history_tools", "ig_wo_chat_history_tools", false, Section.DM, false,
            "Tìm kiếm và xuất lịch sử trò chuyện",
            "Chat history search and export",
            "Lưu trích đoạn hội thoại cục bộ để tìm từ khóa nhanh và xuất văn bản ngoại tuyến.",
            "Captures local thread snippets for instant keyword search and offline plain-text export."
    ),
    PER_CHAT_LOCK_AND_VAULT(
            "per_chat_lock_and_vault", "ig_wo_per_chat_lock_vault", false, Section.PRIVACY, false,
            "Khóa sinh trắc học từng cuộc trò chuyện",
            "Per-chat biometric lock and vault",
            "Khóa riêng từng hội thoại bằng mã PIN hoặc sinh trắc học, ẩn cuộc trò chuyện mật và che nội dung thông báo.",
            "Locks individual DM conversations behind PIN or biometric auth, hides secret chats, and redacts notifications."
    ),
    SWIPE_CHAT_REELS(
            "swipe_chat_reels", "ig_wo_swipe_chat_reels", true, Section.DM, true,
            "Vuốt qua các Thước phim đã gửi trong trò chuyện",
            "Swipe through Reels sent in chat",
            "Vuốt mượt giữa tất cả Thước phim được chia sẻ trong cùng đoạn chat mà không bị đẩy sang nguồn đề xuất.",
            "Lets you swipe between Reels shared in a DM thread without leaving the player or entering algorithmic Reels."
    ),
    PREVIEW_CHATS(
            "preview_chats", "ig_wo_preview_chats", false, Section.DM, false,
            "Xem trước tin nhắn không mở hội thoại",
            "Preview chats without opening",
            "Xem nhanh nội dung tin nhắn mới trong cửa sổ xem trước mà không đánh dấu đã đọc.",
            "Peeks at Direct Message conversations in a preview sheet without marking them as read."
    ),
    CUSTOMIZE_CHAT_COMPOSER(
            "customize_chat_composer", "ig_wo_customize_chat_composer", false, Section.DM, false,
            "Tùy biến thanh soạn tin và trình đơn dấu cộng",
            "Customize chat composer and plus menu",
            "Ẩn các nút thừa trên thanh soạn tin như Meta AI, nhãn dán hoặc ghi âm và thu gọn trình đơn đính kèm.",
            "Hides unwanted composer buttons such as Meta AI, stickers, or voice and declutters the attachment sheet."
    ),
    HIDE_INBOX_SEARCH_AND_COMPOSE(
            "hide_inbox_search_and_compose", "ig_wo_hide_inbox_search_compose", false, Section.DM, false,
            "Ẩn thanh tìm kiếm và nút soạn tin hộp thư",
            "Hide inbox search and compose button",
            "Loại bỏ thanh tìm kiếm Meta AI và nút tạo tin nhắn mới để hộp thư tối giản.",
            "Removes the inbox Meta AI search pill and top-right new message button for a clean inbox."
    ),
    MARK_VIEW_ONCE_MEDIA(
            "mark_view_once_media", "ig_wo_mark_view_once_media", true, Section.DM, false,
            "Gắn nhãn rõ ảnh và video xem một lần",
            "Mark view-once media badges",
            "Hiển thị nhãn nhận diện rõ ràng trên ảnh hoặc video tự hủy trước khi bạn chạm mở.",
            "Clearly tags view-once and replayable ephemeral DM photos and videos before you tap them."
    ),
    SEND_KEYBOARD_GIFS(
            "send_keyboard_gifs", "ig_wo_send_keyboard_gifs", true, Section.DM, false,
            "Gửi ảnh động trực tiếp từ bàn phím",
            "Send keyboard GIFs directly",
            "Mở khóa gửi ảnh động từ Gboard, SwiftKey và bàn phím Samsung ngay trong tin nhắn.",
            "Unblocks sending animated GIFs directly from Android keyboards inside Direct Messages."
    ),
    MANUAL_READ_AND_INBOX_TOOLS(
            "manual_read_and_inbox_tools", "ig_wo_manual_read_inbox_tools", false, Section.DM, false,
            "Đánh dấu đã đọc thủ công và ẩn thư mục rác",
            "Manual read, Active-Now timer and hide Spam folder",
            "Cho phép chủ động đánh dấu đã đọc từng hội thoại khi bật Ẩn danh, chỉnh thời gian trực tuyến và ẩn mục Spam.",
            "Adds per-chat manual mark-as-read override, custom Active-Now timeout, and hides the inbox Spam folder row."
    ),

    // ── 14. Wave O Feed, Explore & Comments Superset (25) ─────────────────────
    START_HOME_ON_FOLLOWING(
            "start_home_on_following", "ig_wo_start_home_following", false, Section.FEED, true,
            "Mở Trang chủ mặc định ở Đang theo dõi",
            "Start Home on Following or Favorites",
            "Ghi nhớ và mở thẳng danh sách Đang theo dõi hoặc Yêu thích theo thời gian thực khi vào Trang chủ.",
            "Remembers and launches the Home tab on your chronological Following or Favorites feed."
    ),
    FEED_VIDEO_SEEK_BAR(
            "feed_video_seek_bar", "ig_wo_feed_video_seek_bar", true, Section.FEED, false,
            "Thanh tua và thời lượng video bảng tin",
            "Feed video seek bar and time remaining",
            "Theo dõi tiến trình và hỗ trợ tua nhanh cùng hiển thị thời gian còn lại trên video bảng tin.",
            "Tracks feed video progress and enables scrubbing and remaining-time display on Home feed videos."
    ),
    START_FEED_VIDEOS_WITH_SOUND(
            "start_feed_videos_with_sound", "ig_wo_start_feed_videos_sound", false, Section.FEED, false,
            "Tự bật âm thanh cho video bảng tin",
            "Start feed videos with sound",
            "Phát video trên bảng tin có tiếng ngay lập tức nhưng vẫn tôn trọng khi bạn tự tắt tiếng.",
            "Starts Home feed videos unmuted automatically while respecting manual mute choices in the session."
    ),
    TAP_FEED_VIDEO_TO_PAUSE(
            "tap_feed_video_to_pause", "ig_wo_tap_feed_video_pause", false, Section.FEED, false,
            "Chạm video bảng tin để tạm dừng tại chỗ",
            "Tap feed video to pause",
            "Chạm một lần vào video bảng tin để tạm dừng hoặc phát tiếp ngay thay vì mở toàn màn hình.",
            "Single-tapping a Home feed video pauses or resumes in place instead of opening full-screen Reels."
    ),
    HOLD_FEED_VIDEO_2X(
            "hold_feed_video_2x", "ig_wo_hold_feed_video_2x", true, Section.FEED, true,
            "Nhấn giữ video bảng tin để tua nhanh 2x",
            "Hold feed video for 2x speed",
            "Mở khóa nhấn giữ phát nhanh 2x trên video bảng tin và bài viết nhiều ảnh với tốc độ tùy chỉnh.",
            "Unlocks long-press 2x fast playback on Home feed videos and carousels with tunable speed."
    ),
    WATCH_AGAIN_IN_FEED(
            "watch_again_in_feed", "ig_wo_watch_again_in_feed", true, Section.FEED, false,
            "Xem lại tại chỗ thay vì gợi ý Thước phim",
            "Watch again in feed",
            "Thay lớp phủ gợi ý xem thêm Thước phim sau khi video bảng tin kết thúc bằng phát lại gọn gàng.",
            "Replaces the Watch more Reels overlay after a Home feed video ends with clean in-place replay."
    ),
    HOME_REELS_BELOW_NAME(
            "home_reels_below_name", "ig_wo_home_reels_below_name", false, Section.FEED, false,
            "Hiển thị Thước phim Trang chủ dưới tên tác giả",
            "Home Reels below author name",
            "Đặt video Thước phim trên Trang chủ vào khung bài viết chuẩn bên dưới thanh tên thay vì phủ kín.",
            "Renders Home feed Reels inside the standard post frame below the author header."
    ),
    FEED_AUTO_SCROLL(
            "feed_auto_scroll", "ig_wo_feed_auto_scroll", false, Section.FEED, false,
            "Tự động cuộn bảng tin rảnh tay",
            "Hands-free feed auto-scroll",
            "Tự động chuyển sang bài kế tiếp khi video bảng tin kết thúc và dừng ngay khi bạn chạm màn hình.",
            "Automatically advances to the next feed post after a video finishes, pausing whenever you touch the screen."
    ),
    LONG_PRESS_ZOOM(
            "long_press_zoom", "ig_wo_long_press_zoom", false, Section.FEED, false,
            "Nhấn giữ một tay để phóng to ảnh và video",
            "Long-press photo and video zoom",
            "Cho phép nhấn giữ mượt mà trên ảnh hoặc video bảng tin để phóng to bằng một tay.",
            "Lets you press and hold any feed photo or video to zoom in smoothly with one hand."
    ),
    CAROUSEL_ARROWS(
            "carousel_arrows", "ig_wo_carousel_arrows", false, Section.FEED, false,
            "Mũi tên chuyển trang và lặp vòng bài nhiều ảnh",
            "Carousel navigation arrows and loop",
            "Thêm điều hướng trái phải và tùy chọn lặp vòng mượt khi xem bài viết nhiều trang.",
            "Adds previous/next navigation affordances and optional seamless looping on multi-slide carousels."
    ),
    EXPAND_CAPTIONS(
            "expand_captions", "ig_wo_expand_captions", false, Section.FEED, false,
            "Tự mở rộng chú thích và lọc thẻ bắt đầu bằng dấu thăng",
            "Auto-expand captions and filter hashtags",
            "Hiển thị đầy đủ nội dung chú thích không cần bấm Xem thêm và hỗ trợ ẩn khối hashtag dài.",
            "Automatically expands truncated captions inline without tapping more and optionally strips hashtag blocks."
    ),
    HIDE_CAPTIONS(
            "hide_captions", "ig_wo_hide_captions", false, Section.FEED, false,
            "Ẩn chú thích trên bảng tin và Thước phim",
            "Hide feed and Reel captions",
            "Ẩn gọn chú thích dưới bài viết và trên lớp phủ Thước phim trong khi vẫn đọc được ở mục bình luận.",
            "Hides captions on feed posts and Reel overlays while keeping them readable inside comments."
    ),
    SHOW_POST_EXACT_TIME(
            "show_post_exact_time", "ig_wo_show_post_exact_time", true, Section.FEED, false,
            "Hiện ngày giờ đăng bài chính xác",
            "Show exact post timestamps",
            "Thay thời gian tương đối mờ hồ bằng ngày giờ cụ thể trên các bài đăng bảng tin.",
            "Replaces relative timestamps like 2w or 3d on posts with exact formatted dates and times."
    ),
    ROUNDED_POST_CORNERS(
            "rounded_post_corners", "ig_wo_rounded_post_corners", false, Section.FEED, false,
            "Bo tròn góc ảnh và video bảng tin",
            "Rounded feed media corners",
            "Áp dụng góc bo mềm mại tùy chỉnh cho khung ảnh và video trên bảng tin.",
            "Applies customizable rounded corners to feed images and videos for a cleaner card look."
    ),
    ASK_BEFORE_REFRESH(
            "ask_before_refresh", "ig_wo_ask_before_refresh", false, Section.FEED, false,
            "Hỏi xác nhận trước khi kéo làm mới bảng tin",
            "Confirm before pull-to-refresh and Home retap",
            "Hỏi lại trước khi kéo tải lại bảng tin hoặc bấm nhầm nút Trang chủ làm mất vị trí đang đọc.",
            "Confirms before pulling to refresh or tapping Home so you never lose your scroll position accidentally."
    ),
    HIDE_BLOCKED_POSTS_NOW(
            "hide_blocked_posts_now", "ig_wo_hide_blocked_posts_now", true, Section.FEED, false,
            "Ẩn ngay bài viết của tài khoản vừa chặn",
            "Hide blocked accounts posts immediately",
            "Lập tức xóa bài viết của tài khoản bạn vừa chặn khỏi bảng tin hiện tại và bỏ hộp thoại thừa.",
            "Immediately purges posts from newly blocked accounts out of your live feed and skips redundant popups."
    ),
    HIDE_FEED_FOLLOW_BUTTON(
            "hide_feed_follow_button", "ig_wo_hide_feed_follow_btn", false, Section.FEED, false,
            "Ẩn nút Theo dõi trên bài viết bảng tin",
            "Hide Follow button on feed posts",
            "Gỡ nút Theo dõi cạnh tên tác giả trên bài đăng bảng tin cho gọn gàng hơn.",
            "Removes the inline Follow chip next to usernames on Home feed posts."
    ),
    HIDE_HEADER_SUBTITLE_LINE(
            "hide_header_subtitle_line", "ig_wo_hide_header_subtitle", false, Section.FEED, false,
            "Ẩn dòng phụ đề gây nhiễu dưới tên tác giả",
            "Hide feed header subtitle clutter",
            "Ẩn các thẻ gợi ý, đối tác trả phí và nhãn phụ rườm rà dưới tên tác giả nhưng giữ nguyên địa điểm thật.",
            "Hides noisy subtitle chips under author names while preserving real location tags."
    ),
    GRANULAR_UFI_BUTTON_HIDER(
            "granular_ufi_button_hider", "ig_wo_granular_ufi_hider", false, Section.FEED, false,
            "Ẩn linh hoạt từng nút tương tác bài viết",
            "Granular UFI button hider",
            "Cho phép ẩn độc lập từng biểu tượng Bình luận, Chia sẻ, Đăng lại hoặc Lưu dưới bài viết.",
            "Independently hides Comment, Share, Repost, or Save action icons beneath posts and Reels."
    ),
    EXPLORE_AND_SEARCH_TOOLS(
            "explore_and_search_tools", "ig_wo_explore_search_tools", false, Section.FEED, false,
            "Công cụ Khám phá và Tìm kiếm nâng cao",
            "Explore and search power tools",
            "Khóa chế độ Khám phá không cá nhân hóa, ẩn gợi ý khi ô tìm kiếm trống và mở rộng giới hạn lịch sử tìm.",
            "Locks non-personalized Explore, hides empty-state suggestions, and uncaps recent search history."
    ),
    COPY_AND_SAVE_COMMENTS(
            "copy_and_save_comments", "ig_wo_copy_save_comments", true, Section.FEED, false,
            "Sao chép, lưu ảnh và tìm kiếm trong bình luận",
            "Copy comments, save comment photos and search",
            "Sao chép nội dung bình luận và tên người viết một chạm, lưu ảnh bình luận sắc nét và tìm theo từ khóa.",
            "Adds one-tap comment text copy, full-res comment photo saving, and keyword search across comments."
    ),
    AUTO_TRANSLATE_COMMENTS(
            "auto_translate_comments", "ig_wo_auto_translate_comments", false, Section.FEED, false,
            "Tự động dịch bình luận tiếng nước ngoài",
            "Auto-translate foreign comments",
            "Tự kích hoạt dịch trực tiếp cho bình luận ngoại ngữ mà không cần bấm Xem bản dịch từng dòng.",
            "Automatically triggers inline translation for comments in foreign scripts without tapping each row."
    ),
    HIDE_COMMENT_GIFS_AND_CLUTTER(
            "hide_comment_gifs_and_clutter", "ig_wo_hide_comment_gifs_clutter", false, Section.FEED, false,
            "Ẩn ảnh động, nhãn AI và dòng Facebook trong bình luận",
            "Hide comment GIFs, AI labels and Facebook rows",
            "Loại bỏ ảnh động GIF, nhãn AI và bình luận chéo từ Facebook trong bảng bình luận.",
            "Hides comment GIF embeds, AI comment badges, and cross-posted Facebook rows in comment sheets."
    ),
    DISABLE_COMMENT_TAP_REPLY(
            "disable_comment_tap_reply", "ig_wo_disable_comment_tap_reply", false, Section.FEED, false,
            "Tắt chạm vào nội dung bình luận để trả lời",
            "Disable comment tap-to-reply",
            "Ngăn chạm nhầm vào thân bình luận làm bật bàn phím trả lời trong khi nút Trả lời vẫn dùng bình thường.",
            "Stops single-taps on a comment body from popping up the reply keyboard while keeping the Reply button working."
    ),
    COMMENT_MEDIA_ZOOM_AND_BACK(
            "comment_media_zoom_and_back", "ig_wo_comment_media_zoom_back", true, Section.FEED, false,
            "Phóng to ảnh bình luận và Quay lại chỉ đóng ảnh",
            "Comment media zoom and Back-closes-photo",
            "Hỗ trợ phóng to toàn màn hình ảnh trong bình luận và đảm bảo nút Quay lại chỉ đóng ảnh thay vì đóng hết bình luận.",
            "Enables full-screen comment media zoom and makes Back close only the photo instead of the entire sheet."
    ),

    // ── 15. Wave O Reels Superset (17) ────────────────────────────────────────
    CLEAN_UP_REELS(
            "clean_up_reels", "ig_wo_clean_up_reels", false, Section.REELS, true,
            "Làm sạch giao diện Thước phim và chế độ chụm tay",
            "Clean up Reels overlay and pinch clear mode",
            "Mở khóa chế độ chụm tay ẩn toàn bộ chữ đè và gỡ nút Theo dõi cùng thẻ phụ rối mắt trên Thước phim.",
            "Unlocks pinch-to-clear mode and removes Follow buttons and cluttered overlays from Reels."
    ),
    REEL_SEEK_BAR_ALWAYS(
            "reel_seek_bar_always", "ig_wo_reel_seek_bar_always", true, Section.REELS, true,
            "Luôn hiển thị thanh tua trên mọi Thước phim",
            "Always show Reel seek bar",
            "Hiển thị thanh kéo tua thời gian trên tất cả Thước phim bất kể ngắn hay dài.",
            "Shows the scrubbing bar on every Reel regardless of video duration by lifting the length gate."
    ),
    DOUBLE_TAP_SKIP_REELS(
            "double_tap_skip_reels", "ig_wo_double_tap_skip_reels", false, Section.REELS, true,
            "Chạm đúp hai mép màn hình để tua Thước phim",
            "Double-tap edges to skip Reels",
            "Bật tua nhanh kiểu YouTube khi chạm đúp cạnh trái hoặc phải trên Thước phim với số giây tùy chỉnh.",
            "Enables YouTube-style left and right edge double-tap seeking on Reels with customizable jump seconds."
    ),
    REEL_TAP_AND_VOLUME(
            "reel_tap_and_volume", "ig_wo_reel_tap_volume", false, Section.REELS, false,
            "Chạm tạm dừng Thước phim và điều chỉnh phím âm lượng",
            "Reel tap-to-pause and volume keys",
            "Cho phép chạm một lần trên Thước phim để tạm dừng thay vì tắt tiếng và tùy chỉnh phím âm lượng.",
            "Lets single-tapping a Reel pause or resume cleanly instead of muting, with tunable volume-key behavior."
    ),
    KEEP_REEL_SPEED(
            "keep_reel_speed", "ig_wo_keep_reel_speed", false, Section.REELS, false,
            "Ghi nhớ tốc độ phát qua các Thước phim",
            "Keep Reel playback speed",
            "Giữ nguyên tốc độ phát 1.25x, 1.5x hoặc 2x bạn đã chọn khi lướt sang Thước phim tiếp theo.",
            "Remembers your chosen 1.25x, 1.5x, or 2x playback speed across consecutive Reels instead of resetting."
    ),
    KEEP_REELS_AUTO_SCROLL(
            "keep_reels_auto_scroll", "ig_wo_keep_reels_auto_scroll", false, Section.REELS, true,
            "Giữ chế độ tự cuộn Thước phim luôn bật",
            "Keep Reels auto-scroll enabled",
            "Mở khóa tự cuộn Thước phim gốc cho mọi tài khoản và duy trì trạng thái bật sau khi mở lại ứng dụng.",
            "Unlocks native Reels auto-scroll on all accounts and persists it across restarts with tunable timing."
    ),
    CONTROL_REEL_ABOVE_COMMENTS(
            "control_reel_above_comments", "ig_wo_control_reel_comments", false, Section.REELS, false,
            "Điều khiển Thước phim phía trên bảng bình luận",
            "Control Reel above comments sheet",
            "Cho phép chạm tạm dừng và tua Thước phim đang phát ngay phía trên khung bình luận nửa màn hình.",
            "Lets you tap and scrub the playing Reel directly above the half-height Comments sheet."
    ),
    SHOW_REEL_EXACT_TIME(
            "show_reel_exact_time", "ig_wo_show_reel_exact_time", true, Section.REELS, false,
            "Hiển thị ngày giờ đăng Thước phim chính xác",
            "Show exact Reel timestamps",
            "Đọc trực tiếp trường thời gian gốc để hiển thị chính xác ngày giờ đăng của từng Thước phim.",
            "Reads the real Media taken_at Pando field to display exact Reel upload dates and times."
    ),
    FILTER_BY_CAPTION_WORDS(
            "filter_by_caption_words", "ig_wo_filter_caption_words", false, Section.REELS, false,
            "Lọc bài viết và Thước phim theo từ khóa chặn",
            "Filter posts and Reels by keywords",
            "Tự động ẩn bài đăng và Thước phim có chú thích hoặc mô tả chứa từ khóa bạn đưa vào danh sách đen.",
            "Silently filters feed posts and Reels whose captions or alt-text match your muted keyword list."
    ),
    FILTER_REELS_BY_METRICS(
            "filter_reels_by_metrics", "ig_wo_filter_reels_metrics", false, Section.REELS, false,
            "Lọc Thước phim theo lượt xem và thời lượng",
            "Filter Reels by view count and duration",
            "Ẩn các Thước phim đề xuất dưới ngưỡng lượt xem tối thiểu hoặc dài vượt mức bạn đặt.",
            "Filters algorithmic Reels by minimum play count and maximum duration using zero-reflection Pando bridges."
    ),
    HIDE_LIVE_REELS(
            "hide_live_reels", "ig_wo_hide_live_reels", true, Section.REELS, false,
            "Ẩn phòng phát trực tiếp trong Thước phim",
            "Hide Live broadcasts in Reels",
            "Loại bỏ các thẻ xem trước phát trực tiếp chen ngang vào nguồn Thước phim.",
            "Strips unsolicited live broadcast preview cards out of your algorithmic Reels feed."
    ),
    HIDE_REELS_SUGGESTIONS(
            "hide_reels_suggestions", "ig_wo_hide_reels_suggestions", true, Section.REELS, false,
            "Ẩn thẻ gợi ý và quảng bá xen giữa Thước phim",
            "Hide Reels suggested cards and catch-up",
            "Gỡ các thẻ gợi ý người sáng tạo, hoạt động bạn bè và quảng bá Threads xen giữa Thước phim.",
            "Removes suggested creators, friend-activity cards, and Threads promo cards inserted between Reels."
    ),
    HIDE_SEEN_REELS(
            "hide_seen_reels", "ig_wo_hide_seen_reels", false, Section.REELS, false,
            "Ẩn các Thước phim bạn đã xem trước đó",
            "Hide already-seen Reels",
            "Ghi nhớ cục bộ các Thước phim đã xem và tự lọc bỏ video lặp lại trong mục khám phá Thước phim.",
            "Tracks locally watched Reels and filters repeats out of the algorithmic Reels discovery tab."
    ),
    OPEN_REEL_LINKS_DIRECTLY(
            "open_reel_links_directly", "ig_wo_open_reel_links_direct", true, Section.REELS, true,
            "Mở thẳng liên kết Thước phim không hiện thẻ người gửi",
            "Open shared Reel links directly",
            "Bỏ qua bảng thông báo người chia sẻ và mở thẳng video khi bạn bấm vào liên kết Thước phim.",
            "Skips the shared-by profile sheet and jumps straight to the Reel when opening shared links."
    ),
    KEEP_TAB_BAR_ON_REEL_NAV(
            "keep_tab_bar_on_reel_nav", "ig_wo_keep_tab_bar_reel_nav", false, Section.REELS, false,
            "Giữ thanh điều hướng dưới khi mở Thước phim",
            "Keep bottom tab bar on Reel navigation",
            "Duy trì thanh thẻ dưới cùng luôn hiển thị khi mở Thước phim từ hồ sơ, tin nhắn hoặc tìm kiếm.",
            "Keeps the bottom navigation bar visible when opening Reels from profiles, chats, or search."
    ),
    REEL_SCREEN_SLEEP_ON_PAUSE(
            "reel_screen_sleep_on_pause", "ig_wo_reel_sleep_on_pause", true, Section.REELS, false,
            "Cho phép tắt màn hình khi tạm dừng Thước phim",
            "Allow screen sleep when Reel is paused",
            "Giải phóng khóa sáng màn hình mỗi khi bạn tạm dừng video để bảo vệ tấm nền OLED và tiết kiệm pin.",
            "Releases keep-screen-on whenever a Reel or video is paused so your display can sleep and save battery."
    ),
    PAUSE_REELS_WATCH_HISTORY(
            "pause_reels_watch_history", "ig_wo_pause_reels_watch_history", false, Section.PRIVACY, false,
            "Tạm dừng lưu lịch sử xem Thước phim",
            "Pause Reels watch history",
            "Chặn yêu cầu ghi nhận trạng thái đã xem Thước phim ở tầng mạng để không lưu vào lịch sử xem.",
            "Blocks clips write-seen telemetry at the network layer so watched Reels are not logged to watch history."
    ),

    // ── 16. Wave O Stories Superset (9) ───────────────────────────────────────
    STORY_SEEK_BAR(
            "story_seek_bar", "ig_wo_story_seek_bar", false, Section.STORIES, false,
            "Thanh tua cho Tin video",
            "Story video seek bar",
            "Bổ sung khả năng tua nhanh và kiểm soát vị trí phát trên các Tin dạng video.",
            "Adds interactive scrubbing and playback position control on video Stories."
    ),
    STORY_PLAYBACK_SPEED(
            "story_playback_speed", "ig_wo_story_playback_speed", false, Section.STORIES, false,
            "Điều chỉnh tốc độ phát Tin video",
            "Story playback speed control",
            "Cho phép chuyển đổi hoặc giữ tốc độ phát 1.5x và 2x khi xem các Tin video dài.",
            "Lets you cycle or hold video Stories at 1.5x or 2x playback speed cleanly."
    ),
    STORIES_PRIORITY(
            "stories_priority", "ig_wo_stories_priority", false, Section.STORIES, false,
            "Ghim tài khoản ưu tiên lên đầu khay Tin",
            "Stories priority pinning",
            "Đưa Tin của các tài khoản bạn chọn lên đầu khay Tin trên Trang chủ vượt qua thuật toán sắp xếp.",
            "Pins your chosen accounts permanently to the front of the Home Stories tray ahead of ranking."
    ),
    FILTER_STORIES_BY_CATEGORY(
            "filter_stories_by_category", "ig_wo_filter_stories_category", true, Section.STORIES, false,
            "Lọc bỏ thẻ gợi ý và quảng bá trong khay Tin",
            "Filter Stories by category",
            "Loại bỏ các thẻ gợi ý, netego và quảng bá không mong muốn khỏi khay Tin nhưng giữ nguyên bạn bè.",
            "Removes netego, promo, and non-organic Story cards from the Stories tray while keeping friends."
    ),
    CUSTOMIZE_STORY_RINGS_AND_BAR(
            "customize_story_rings_and_bar", "ig_wo_custom_story_rings_bar", false, Section.STORIES, false,
            "Tùy chỉnh viền vòng tròn Tin và thanh tiến trình",
            "Customize Story rings and progress bar",
            "Điều chỉnh kích thước vòng tròn ảnh đại diện Tin và làm dày thanh tiến trình phía trên cho dễ nhìn.",
            "Scales Story tray ring sizing and thickens the top Story progress bar for better visibility."
    ),
    HIDE_STORY_FOLLOW_AND_REPLY_BOX(
            "hide_story_follow_and_reply_box", "ig_wo_hide_story_follow_reply", false, Section.STORIES, false,
            "Ẩn nút Theo dõi và ô nhắn tin dưới Tin",
            "Hide Story Follow button and reply bar",
            "Gỡ nút Theo dõi và thanh gửi tin nhắn ở đáy trình xem Tin để xem trọn khung hình.",
            "Hides the inline Follow button and bottom reply composer inside the Story viewer."
    ),
    SAVED_POSTS_STORY_RINGS(
            "saved_posts_story_rings", "ig_wo_saved_posts_story_rings", false, Section.STORIES, false,
            "Hiện vòng tròn Tin trên bài viết đã lưu",
            "Show Story rings on saved posts",
            "Hiển thị vòng tròn Tin đang hoạt động trên ảnh đại diện tác giả khi xem danh sách bài đã lưu.",
            "Displays live Story rings on author avatars while browsing your Saved posts feed."
    ),
    IOS_SHARED_POST_STORY_CARD(
            "ios_shared_post_story_card", "ig_wo_ios_shared_post_card", false, Section.STORIES, false,
            "Thẻ chia sẻ bài viết lên Tin kiểu iOS",
            "iOS-style shared post Story cards",
            "Tạo kiểu bo góc mềm mại và chữ tiêu đề sắc nét kiểu iOS khi chia sẻ lại bài đăng lên Tin.",
            "Styles reposted feed posts on your Story canvas with cleaner iOS-inspired corners and typography."
    ),
    ARCHIVE_OWN_STORY_VIEWERS(
            "archive_own_story_viewers", "ig_wo_archive_own_story_viewers", false, Section.STORIES, false,
            "Lưu cục bộ danh sách người xem Tin của bạn",
            "Archive your own Story viewers locally",
            "Lưu lại danh sách người đã xem các Tin chính bạn đăng ngay trên máy trước khi hết hạn sau 48 giờ.",
            "Saves a local searchable archive of viewer lists for your own published Stories before 48h expiry."
    ),

    // ── 17. Wave O Media, Playback & Profile Superset (16) ────────────────────
    BACKGROUND_PLAY_AND_PIP(
            "background_play_and_pip", "ig_wo_bg_play_and_pip", false, Section.MEDIA, false,
            "Phát nhạc nền và cửa sổ nổi Picture-in-Picture",
            "Background audio play and Picture-in-Picture",
            "Tiếp tục phát âm thanh Thước phim, video và Tin dưới nền hoặc thu nhỏ cửa sổ nổi khi chuyển ứng dụng.",
            "Keeps Reels, feed videos, and Stories playing in the background or floating Picture-in-Picture window."
    ),
    DEFAULT_PLAYBACK_QUALITY(
            "default_playback_quality", "ig_wo_default_playback_quality", true, Section.MEDIA, false,
            "Khóa chất lượng phát video mặc định",
            "Default video playback quality",
            "Can thiệp bộ chọn luồng DASH ABR để cố định độ phân giải phát ưu tiên như Cao nhất, 1080p hoặc 720p.",
            "Hooks the DASH ABR format evaluator to pin your preferred video quality automatically."
    ),
    MEDIA_DATA_SAVER(
            "media_data_saver", "ig_wo_media_data_saver", false, Section.MEDIA, false,
            "Tiết kiệm dữ liệu di động thông minh",
            "Mobile Data Saver on metered networks",
            "Tự động hạ băng thông luồng video và chọn ảnh gọn nhẹ hơn mỗi khi máy dùng mạng 4G hoặc 5G.",
            "Automatically picks bandwidth-efficient video streams and photo candidates on metered cellular networks."
    ),
    RESUME_LONG_VIDEOS(
            "resume_long_videos", "ig_wo_resume_long_videos", true, Section.MEDIA, false,
            "Phát tiếp video dài tại đúng mốc đang xem",
            "Resume long videos where left off",
            "Ghi nhớ cục bộ vị trí đang xem của các video dài để quay lại xem tiếp thay vì chạy lại từ đầu.",
            "Remembers local playback timestamps for longer videos so returning resumes instead of restarting."
    ),
    UPLOAD_FULL_QUALITY_VIDEO(
            "upload_full_quality_video", "ig_wo_upload_full_quality_video", true, Section.MEDIA, false,
            "Tải lên Tin và video chất lượng gốc tối đa",
            "Upload Stories and videos at full quality",
            "Nâng trần bitrate, độ phân giải và tốc độ khung hình khi đăng Tin và Thước phim sắc nét.",
            "Lifts Instagram Story and Reel upload bitrate, resolution, and frame-rate ceilings for crisp uploads."
    ),
    KEEP_HDR_UPLOADS(
            "keep_hdr_uploads", "ig_wo_keep_hdr_uploads", false, Section.MEDIA, false,
            "Giữ nguyên dải màu HDR khi đăng ảnh và video",
            "Keep HDR on photo and video uploads",
            "Bảo toàn bản đồ sáng Ultra HDR trên Android 14+ và không gian màu HLG HDR khi tải ảnh, video lên.",
            "Preserves Android 14+ Ultra HDR gain maps on uploaded photos and HLG HDR color spaces on videos."
    ),
    FULL_RES_PHOTO_LOADER(
            "full_res_photo_loader", "ig_wo_full_res_photo_loader", true, Section.MEDIA, false,
            "Luôn tải ảnh bảng tin độ phân giải cao nhất",
            "Full-resolution photo loader",
            "Buộc bộ tải ảnh chọn tệp ảnh CDN sắc nét nhất có sẵn thay vì ảnh nén thấp trên bảng tin.",
            "Forces the feed image loader to fetch the sharpest highest-resolution CDN photo candidate available."
    ),
    PROFILE_VIEWER_AND_COPY_TOOLS(
            "profile_viewer_and_copy_tools", "ig_wo_profile_viewer_copy", true, Section.MEDIA, true,
            "Phóng to ảnh đại diện, sao chép tiểu sử và mở vòng Tin",
            "Profile avatar zoom, bio copy and Story ring fix",
            "Nhấn giữ xem ảnh đại diện nét cao, sao chép nhanh tên và tiểu sử, chạm vòng Tin mở ngay Tin trước.",
            "Supports full-res avatar inspection, clean bio/handle copy, and tapping Story rings to open Stories first."
    ),
    PROFILE_GRID_JUMP_TO_DATE(
            "profile_grid_jump_to_date", "ig_wo_profile_grid_jump_date", false, Section.FEED, false,
            "Nhảy nhanh đến tháng năm trên lưới hồ sơ",
            "Profile grid jump-to-date",
            "Thêm điều hướng nhảy thẳng theo năm tháng trên lưới bài đăng lớn mà không cần cuộn mỏi tay.",
            "Adds quick year and month jumping on large profile grids without endless scrolling."
    ),
    PROFILE_POSTS_AS_LIST(
            "profile_posts_as_list", "ig_wo_profile_posts_as_list", false, Section.FEED, false,
            "Xem bài đăng hồ sơ dạng danh sách lớn",
            "Profile posts as scrollable list",
            "Hiển thị bài viết trên trang cá nhân theo dạng danh sách dọc kích thước đầy đủ thay vì lưới 3 cột nhỏ.",
            "Displays profile posts in full-size vertical list mode instead of cramped 3-column thumbnails."
    ),
    SORT_PROFILE_REELS(
            "sort_profile_reels", "ig_wo_sort_profile_reels", true, Section.FEED, false,
            "Sắp xếp Thước phim hồ sơ theo lượt xem cao nhất",
            "Sort profile Reels by views",
            "Mở khóa bộ chọn sắp xếp Mới nhất hoặc Xem nhiều nhất trên thẻ Thước phim của trang cá nhân.",
            "Unlocks the Latest and Most Viewed sort picker on profile Reels tabs."
    ),
    SAVED_TAB_AND_FAST_SCROLL(
            "saved_tab_and_fast_scroll", "ig_wo_saved_tab_fast_scroll", false, Section.FEED, false,
            "Thẻ Đã lưu trên hồ sơ và cuộn nhanh bộ sưu tập",
            "Saved tab on profile and collection fast-scroll",
            "Đưa lối tắt mở bộ sưu tập đã lưu ngay lên trang cá nhân kèm cuộn nhanh mượt mà.",
            "Brings quick access to Saved collections onto your profile with fast collection scrolling."
    ),
    HIDE_PROFILE_CLUTTER(
            "hide_profile_clutter", "ig_wo_hide_profile_clutter", false, Section.FEED, false,
            "Ẩn thẻ thừa, biểu ngữ và số liệu trang cá nhân",
            "Hide profile tabs, banners and vanity counts",
            "Tùy chọn ẩn các thẻ thừa, biểu ngữ quảng bá và bộ đếm người theo dõi trên hồ sơ.",
            "Selectively hides unwanted profile tabs, promo banners, and optional follower vanity counters."
    ),
    SENT_FOLLOW_REQUESTS_TRACKER(
            "sent_follow_requests_tracker", "ig_wo_sent_follow_requests", false, Section.FEED, false,
            "Theo dõi yêu cầu theo dõi đã gửi",
            "Sent follow requests tracker",
            "Ghi nhận cục bộ các yêu cầu theo dõi bạn đã gửi cho tài khoản riêng tư và bỏ hộp thoại nhắc lặp.",
            "Locally tracks pending follow requests sent to private accounts and skips repetitive review prompts."
    ),
    SEARCH_BLOCKED_ACCOUNTS(
            "search_blocked_accounts", "ig_wo_search_blocked_accounts", false, Section.FEED, false,
            "Tìm kiếm nhanh trong danh sách tài khoản đã chặn",
            "Search blocked accounts list",
            "Thêm ô lọc tìm theo tên người dùng ngay trong mục Tài khoản đã chặn để quản lý nhanh chóng.",
            "Adds instant local username filtering inside your Blocked Accounts settings screen."
    ),
    ACTIVITY_SELECT_ALL(
            "activity_select_all", "ig_wo_activity_select_all", false, Section.FEED, false,
            "Chọn tất cả để dọn dẹp nhanh Hoạt động của bạn",
            "Your Activity select-all cleanup",
            "Bổ sung nút chọn hàng loạt trong mục Hoạt động của bạn để dọn lượt thích và bình luận nhanh hơn.",
            "Adds Select All batch selection inside Your Activity screens for rapid privacy cleanup."
    ),

    // ── 18. Wave O Appearance, Meta AI & System Superset (16) ─────────────────
    FULL_SCREEN_IMMERSIVE_BARS(
            "full_screen_immersive_bars", "ig_wo_full_screen_immersive", false, Section.APPEARANCE, true,
            "Thanh hệ thống trong suốt tràn viền toàn màn hình",
            "Full-screen immersive bars and Reels fill",
            "Làm trong suốt thanh trạng thái và thanh điều hướng đồng thời cho Thước phim tràn mượt ra toàn màn hình.",
            "Renders transparent edge-to-edge system bars and lets Reels fill smoothly behind system bars."
    ),
    TAB_BAR_LAYOUT_SWITCHER(
            "tab_bar_layout_switcher", "ig_wo_tab_bar_layout_switcher", false, Section.APPEARANCE, true,
            "Chuyển đổi bố cục thanh điều hướng dưới",
            "Bottom tab bar layout switcher",
            "Chuyển linh hoạt giữa thứ tự thanh thẻ cổ điển và bố cục ưu tiên Tin nhắn, Thước phim mới.",
            "Switches on demand between classic bottom tab order and the newer Reels/DM-forward tab layout."
    ),
    CUSTOM_APP_FONT(
            "custom_app_font", "ig_wo_custom_app_font", false, Section.APPEARANCE, true,
            "Nạp phông chữ tùy chỉnh toàn ứng dụng",
            "Custom app font loader",
            "Tải tệp phông chữ .ttf hoặc .otf từ thư mục ứng dụng để thay phông mặc định không cần quyền gốc.",
            "Loads a user-supplied TTF or OTF typeface from local app storage without root."
    ),
    CUSTOM_EMOJI_STYLE(
            "custom_emoji_style", "ig_wo_custom_emoji_style", false, Section.APPEARANCE, true,
            "Tùy chỉnh bộ biểu tượng cảm xúc cục bộ",
            "Custom emoji font style",
            "Thay thế phông chữ biểu tượng cảm xúc mặc định bằng tệp emoji .ttf tùy chọn trên máy.",
            "Overrides the bundled emoji typeface with a custom local emoji TTF font placed in app storage."
    ),
    FORCE_PHONE_LAYOUT(
            "force_phone_layout", "ig_wo_force_phone_layout", false, Section.APPEARANCE, true,
            "Ép giao diện điện thoại trên máy tính bảng và máy gập",
            "Force phone layout on tablets and foldables",
            "Giữ thanh điều hướng ở cạnh dưới và bố cục chuẩn điện thoại trên màn hình lớn hoặc điện thoại gập.",
            "Keeps the bottom tab bar and phone layout on foldables and tablets by neutralizing hinge checks."
    ),
    HIDE_INSTAGRAM_SETTINGS_ROWS(
            "hide_instagram_settings_rows", "ig_wo_hide_ig_settings_rows", false, Section.APPEARANCE, false,
            "Ẩn các dòng thừa trong Cài đặt gốc Instagram",
            "Hide cluttered Instagram settings rows",
            "Ẩn gọn các mục quảng cáo Trung tâm tài khoản và Meta Verified trong trình đơn cài đặt gốc.",
            "Selectively hides unwanted native rows inside Instagram's own Settings screen."
    ),
    HIDE_SHARE_SHEET_GROUPS_AND_CLUTTER(
            "hide_share_sheet_groups_and_clutter", "ig_wo_hide_share_sheet_clutter", false, Section.APPEARANCE, true,
            "Ẩn nhóm gợi ý và mục thừa trong bảng Chia sẻ",
            "Hide Share sheet groups and clutter",
            "Gỡ các nhóm chat gợi ý, kênh phát sóng và thanh thừa bên trong hộp thoại Chia sẻ.",
            "Removes suggested group chats, broadcast channels, and redundant clutter inside the Share sheet."
    ),
    HIDDEN_HOME_BACK_EXIT(
            "hidden_home_back_exit", "ig_wo_hidden_home_back_exit", true, Section.APPEARANCE, false,
            "Thoát gọn bằng nút Quay lại khi ẩn thẻ Trang chủ",
            "Clean Back-exit when Home tab is hidden",
            "Khắc phục kẹt nút Quay lại khi tắt thẻ Trang chủ để bấm Quay lại trên thẻ khởi đầu sẽ thoát ngay.",
            "Fixes the stuck Back-button loop when Home is hidden so Back exits cleanly from your start tab."
    ),
    STOP_OS_BACKGROUND_WAKEUPS(
            "stop_os_background_wakeups", "ig_wo_stop_os_bg_wakeups", false, Section.SYSTEM, false,
            "Chặn tác vụ đánh thức nền JobScheduler của hệ thống",
            "Stop OS background JobScheduler wakeups",
            "Ngăn các tác vụ đồng bộ và tải trước định kỳ chạy ngầm gây hao pin nhưng vẫn giữ thông báo tin nhắn.",
            "Blocks periodic JobScheduler and background prefetch wakeups while preserving DM push delivery."
    ),
    AUTO_PRUNE_MEDIA_CACHE(
            "auto_prune_media_cache", "ig_wo_auto_prune_media_cache", true, Section.SYSTEM, false,
            "Tự động cắt gọn bộ nhớ đệm phương tiện khi mở máy",
            "Auto-prune media cache on startup",
            "Tự dọn bớt bộ nhớ đệm video và ảnh cũ trên luồng nền khi dung lượng vượt ngưỡng bạn đặt.",
            "Automatically trims runaway video and image disk caches in the background past your MB cap."
    ),
    SPOOF_LOCATION(
            "spoof_location", "ig_wo_spoof_location", false, Section.PRIVACY, false,
            "Giả lập tọa độ vị trí GPS cho nhãn dán và bản đồ",
            "Spoof GPS location for stickers and maps",
            "Thay tọa độ GPS đọc bởi ứng dụng bằng vị trí bạn tự chọn khi dùng nhãn dán địa điểm hoặc tìm quanh đây.",
            "Replaces Android Location latitude and longitude reads inside Instagram with user-picked coordinates."
    ),
    HIDE_APP_RATING_PROMPT(
            "hide_app_rating_prompt", "ig_wo_hide_app_rating_prompt", true, Section.SYSTEM, false,
            "Tắt hộp thoại mời đánh giá ứng dụng",
            "Hide app rating and review prompts",
            "Chặn các bảng hỏi đánh giá CH Play và lời nhắc chấm điểm xuất hiện đột ngột.",
            "Suppresses in-app Play Store rating popups and review nags across network and UI triggers."
    ),
    STRIP_UNUSED_PERMISSIONS(
            "strip_unused_permissions", null, false, Section.PRIVACY, false,
            "Gỡ các quyền nhạy cảm không cần thiết khi vá",
            "Strip unused manifest permissions",
            "Xóa các quyền danh bạ, trạng thái điện thoại, lịch, NFC, vị trí nền và ID quảng cáo khỏi tệp kê khai.",
            "Removes unnecessary contacts, phone state, calendar, NFC, background location, and Ad ID manifest permissions."
    ),
    OPTIONAL_AR_SLIMMER(
            "optional_ar_slimmer", null, false, Section.SYSTEM, false,
            "Thu gọn gói cài đặt bằng cách cắt bộ lọc AR tùy chọn",
            "Optional AR effects and ARCore APK slimmer",
            "Tùy chọn xóa các gói hiệu ứng AR và thư viện ARCore phụ khi vá để giảm dung lượng tệp APK.",
            "Opt-in APK slimmer that strips optional ARCore binaries and Spark AR mask bundles at patch time."
    ),
    HIDE_META_AI_EXPANDED(
            "hide_meta_ai_expanded", "ig_wo_hide_meta_ai_expanded", true, Section.ADS_AI, true,
            "Gỡ triệt để toàn bộ điểm chạm Meta AI mở rộng",
            "Expanded Meta AI removal across all surfaces",
            "Vô hiệu hóa mọi cờ Meta AI còn lại trên thanh tìm kiếm, Khám phá, tin nhắn AI và nhãn dán tạo sinh.",
            "Disables every remaining Meta AI MobileConfig surface across Search, Explore, DM Agents, and Stickers."
    ),
    RECOMMENDED_MC_PRESETS(
            "recommended_mc_presets", "ig_wo_recommended_mc_presets", false, Section.TOOLS, true,
            "Gói cấu hình cờ MobileConfig chọn lọc",
            "Curated MobileConfig preset packs",
            "Nối bộ giải mã ID MobileConfig phổ quát để kích hoạt nhanh các gói tối ưu hiệu năng và quyền riêng tư.",
            "Hooks the Universal MobileConfig resolver to enable curated performance and privacy preset packs."
    ),

    // ── 19. Wave O Original Innovations (14) ──────────────────────────────────
    ACCOUNT_WORKSPACES(
            "account_workspaces", "ig_wo_account_workspaces", false, Section.TOOLS, false,
            "Không gian cấu hình riêng theo từng tài khoản",
            "Per-account X0R workspaces",
            "Nhận diện chuyển đổi tài khoản để tách biệt cấu hình công việc và cá nhân tự động.",
            "Detects active UserSession switches so Personal and Work accounts track separate X0R workspaces."
    ),
    FEED_TYPE_FILTER_PILLS(
            "feed_type_filter_pills", "ig_wo_feed_type_filter_pills", false, Section.FEED, false,
            "Thẻ lọc nhanh loại bài viết trên bảng tin",
            "Smart Feed type filter pills",
            "Thêm dải nút nổi Tất cả, Ảnh, Album và Video ngay trên Trang chủ để lọc nội dung tức thì.",
            "Adds a floating All, Photos, Carousels, and Videos quick-filter pill bar over Home."
    ),
    SCHEDULED_FOCUS_RULES(
            "scheduled_focus_rules", "ig_wo_scheduled_focus_rules", false, Section.FEED, false,
            "Lịch giờ yên tĩnh tự động chặn xao nhãng",
            "Scheduled Quiet Hours and Focus rules",
            "Tự động khóa nguồn Thước phim và Khám phá trong khung giờ nghỉ hoặc làm việc nhưng vẫn mở Tin nhắn.",
            "Automatically blocks Reels discovery and Explore during configured Quiet Hours while keeping DMs open."
    ),
    OLED_HUD_GUARD(
            "oled_hud_guard", "ig_wo_oled_hud_guard", false, Section.APPEARANCE, false,
            "Bảo vệ chống lưu ảnh màn hình OLED cho thanh điều hướng",
            "OLED burn-in HUD guard",
            "Tự hạ nhẹ độ sáng thanh điều hướng tĩnh khi không chạm và khôi phục ngay khi bạn tương tác.",
            "Subtly dims static bottom bars after idle seconds and restores immediately on touch to protect OLED panels."
    ),
    CAROUSEL_GRID_AND_BATCH_SAVE(
            "carousel_grid_and_batch_save", "ig_wo_carousel_grid_batch_save", true, Section.MEDIA, false,
            "Lưới tổng quan album và tải hàng loạt ảnh nét cao",
            "Carousel contact-sheet and batch HD save",
            "Xem nhanh toàn bộ trang ảnh trong bài album và hỗ trợ lưu hàng loạt sắc nét vào thư viện.",
            "Provides a carousel slide overview and one-tap batch MediaStore saving for multi-slide albums."
    ),
    REELS_GESTURE_STUDIO(
            "reels_gesture_studio", "ig_wo_reels_gesture_studio", false, Section.REELS, false,
            "Cử chỉ vuốt mép chỉnh độ sáng và âm lượng Thước phim",
            "Reels edge-swipe brightness and volume gestures",
            "Vuốt dọc mép trái chỉnh độ sáng riêng cho cửa sổ video và mép phải chỉnh âm lượng ngay khi đang xem.",
            "Adds left-edge vertical swipe for per-window brightness and right-edge swipe for media volume."
    ),
    ACCESSIBILITY_ALT_TEXT_READER(
            "accessibility_alt_text_reader", "ig_wo_alt_text_reader", true, Section.MEDIA, false,
            "Đọc văn bản thay thế và mô tả ảnh ẩn",
            "Accessibility Alt-Text reader",
            "Đọc trực tiếp siêu dữ liệu mô tả ảnh ẩn của bài viết để xem và sao chép mô tả chi tiết.",
            "Reads hidden accessibility_caption Pando metadata so you can inspect and copy image descriptions."
    ),
    OFFLINE_BOOKMARK_VAULT(
            "offline_bookmark_vault", "ig_wo_offline_bookmark_vault", true, Section.TOOLS, false,
            "Két lưu bài viết ngoại tuyến riêng tư",
            "Offline private bookmark vault",
            "Lưu chữ chú thích, tên tác giả và liên kết bài đăng ngay trên thiết bị, không mất ngay cả khi bài bị xóa.",
            "Saves post captions, authors, and URLs into a local device vault that survives deleted posts."
    ),
    OWN_STORY_LIKE_HISTORY(
            "own_story_like_history", "ig_wo_own_story_like_history", true, Section.STORIES, false,
            "Nhật ký các Tin chính bạn đã thả tim",
            "Own Story like history log",
            "Ghi lại cục bộ danh sách Tin bạn từng thả tim để dễ tra cứu lại sau khi Tin hết hạn 24 giờ.",
            "Logs your own Story heart taps locally so you can review Stories you liked even after 24 hours."
    ),
    DM_QUICK_TEMPLATES(
            "dm_quick_templates", "ig_wo_dm_quick_templates", true, Section.DM, false,
            "Kho mẫu câu trả lời nhanh cho Tin nhắn",
            "DM quick-reply template snippets",
            "Lưu sẵn các mẫu câu hay dùng để sao chép và dán trả lời tin nhắn chỉ với một chạm.",
            "Stores reusable quick-reply text snippets so you can copy and send frequent DM replies in one tap."
    ),
    STORAGE_BREAKDOWN_CLEANER(
            "storage_breakdown_cleaner", "ig_wo_storage_breakdown_cleaner", true, Section.SYSTEM, false,
            "Phân tích dung lượng bộ nhớ và dọn theo từng nhóm",
            "Storage breakdown and selective cleaner",
            "Hiển thị rõ dung lượng từng mục bộ nhớ đệm video, ảnh và tệp tạm để xóa riêng từng phần an toàn.",
            "Inspects exact MB usage across video, image, and temp cache buckets so you can purge each safely."
    ),
    THERMAL_BATTERY_MEDIA_GUARD(
            "thermal_battery_media_guard", "ig_wo_thermal_battery_guard", false, Section.SYSTEM, false,
            "Bảo vệ nhiệt độ và pin khi phát video",
            "Thermal and battery saver media guard",
            "Tự động hạ nhẹ tốc độ bit video khi máy nóng hoặc bật Tiết kiệm pin để giảm hao pin và giật lag.",
            "Monitors thermal throttling and Battery Saver to step down DASH ABR bitrate when hot or low on battery."
    ),
    CAPTION_LINK_EXTRACTOR(
            "caption_link_extractor", "ig_wo_caption_link_extractor", true, Section.MEDIA, false,
            "Trích xuất liên kết, tên người dùng và thẻ từ chú thích",
            "Caption URL, mention and hashtag extractor",
            "Tách nhanh mọi đường dẫn, @tên và #thẻ từ chú thích vốn không cho bôi đen và tự gỡ tham số theo dõi.",
            "Extracts clickable URLs, mentions, and hashtags from uncopyable captions with tracking stripped."
    ),
    HOOK_HEALTH_TELEMETRY_LOCAL(
            "hook_health_telemetry_local", "ig_wo_hook_health_local", true, Section.TOOLS, false,
            "Bảng chẩn đoán sức khỏe Hook cục bộ ngoại tuyến",
            "Local hook-health diagnostic dashboard",
            "Cung cấp bảng báo cáo hoàn toàn ngoại tuyến về số bản vá đã áp dụng, trạng thái giờ yên tĩnh và bảo vệ pin.",
            "Provides a 100% offline diagnostics view of applied patches, Quiet Hours, Thermal Guard, and Workspace status."
    ),

    // ── 20. Wave P Fresh Upstream Sync & Ergonomics (8) ───────────────────────
    REELS_NO_LONG_PRESS_MENU(
            "reels_no_long_press_menu", "ig_wp_reels_no_long_press_menu", false, Section.REELS, false,
            "Tắt menu khi nhấn giữ Thước phim",
            "No menu on Reels long press",
            "Chặn bật menu ngữ cảnh khi nhấn giữ vào giữa Thước phim nhưng vẫn giữ thao tác nhấn giữ mép phát 2x.",
            "Suppresses accidental long-press context menus on Reels while keeping edge-hold 2x playback."
    ),
    REELS_START_ON_FOLLOWING(
            "reels_start_on_following", "ig_wp_reels_start_on_following", false, Section.REELS, false,
            "Mở tab Thước phim mặc định ở Đang theo dõi",
            "Open Reels tab on Following",
            "Ưu tiên mở thẳng nguồn Thước phim từ người bạn theo dõi thay vì gợi ý ngẫu nhiên.",
            "Defaults the Reels tab to your Following feed instead of algorithmic suggestions."
    ),
    REELS_DONT_SUGGEST_ACCOUNT(
            "reels_dont_suggest_account", "ig_wp_reels_dont_suggest_account", false, Section.REELS, false,
            "Thêm mục Không gợi ý tài khoản này trong menu Thước phim",
            "Dont suggest posts from account in Reel menu",
            "Bổ sung nút nhanh ẩn vĩnh viễn gợi ý bài từ tài khoản đang xem ngay trong menu ba chấm Thước phim.",
            "Adds a quick mute suggestion action for the current creator inside the Reels three-dot menu."
    ),
    VIDEO_ENDED_REPLAY_BUTTON(
            "video_ended_replay_button", "ig_wp_video_ended_replay_btn", false, Section.REELS, false,
            "Hiện nút Phát lại khi video dừng ở cuối",
            "Replay button over ended video",
            "Hiển thị nút Phát lại gọn gàng trên khung hình khi tính năng Tắt lặp video dừng phát ở cuối clip.",
            "Shows a clean Replay button overlay whenever Stop video looping pauses a video at its end."
    ),
    SEARCH_DATE_FILTER_BUTTON(
            "search_date_filter_button", "ig_wp_search_date_filter_btn", false, Section.FEED, false,
            "Nút lịch lọc kết quả tìm kiếm theo ngày",
            "Search results date filter calendar",
            "Đặt nút chọn lịch nhanh trên thanh đầu kết quả tìm kiếm để lọc bài viết theo mốc thời gian.",
            "Adds a quick calendar date filter trigger to the Search results top bar for jumping by date."
    ),
    HIDE_RECENT_STORIES_IN_SEARCH(
            "hide_recent_stories_in_search", "ig_wp_hide_recent_stories_search", false, Section.FEED, false,
            "Ẩn hàng Tin gần đây trong màn hình Tìm kiếm",
            "Hide Recent stories row in Search",
            "Ẩn dải vòng tròn Tin gần đây thừa phía trên màn hình Tìm kiếm nhưng giữ nguyên danh sách từ khóa gần đây.",
            "Removes the horizontal Recent stories circles row in Search while keeping text recent searches."
    ),
    REEL_ACCENT_CAPTION_TINT(
            "reel_accent_caption_tint", "ig_wp_reel_accent_caption_tint", false, Section.APPEARANCE, false,
            "Nhuộm màu nhấn cho tên và chú thích Thước phim",
            "Accent-tinted Reel username and caption",
            "Áp dụng màu nhấn Aurora X0R hài hòa cho tên tác giả và chú thích nổi bật trên Thước phim.",
            "Tints Reels creator handles and caption highlights using your active Aurora accent color."
    ),
    SAVE_DM_CHAT_MEDIA_GUARD(
            "save_dm_chat_media_guard", "ig_wp_save_dm_chat_media_guard", false, Section.DM, false,
            "Lưu ảnh và video thường trong đoạn chat",
            "Save non-ephemeral chat photos and videos",
            "Cho phép lưu ảnh và video thường trong Tin nhắn trực tiếp (tuyệt đối không hỗ trợ ảnh xem một lần tự hủy).",
            "Allows saving regular Direct Message photos and videos while strictly excluding view-once ephemeral media."
    ),

    // ── 21. Wave T Mega-Expansion: Upstream Piko + HushGram + 457 Surface Shield + Innovations (52) ──
    RUN_WITHOUT_PLAY_SERVICES(
            "run_without_play_services", "ig_wt_without_play_services", true, Section.SETUP, true,
            "Chạy ổn định không cần Google Play Services",
            "Run without Google Play Services",
            "Gắn cờ bất biến cho PendingIntent Firebase để Instagram không văng khi đăng nhập trên máy không cài Google Play hoặc dùng microG.",
            "Marks Firebase token PendingIntents immutable so Instagram stays stable on Android 12+ devices without Google Play Services."
    ),
    DIRECT_SHARE_SHORTCUT_LIMIT(
            "direct_share_shortcut_limit", "ig_wt_direct_share_limit", true, Section.SYSTEM, true,
            "Giới hạn lối tắt chia sẻ nhanh Direct Share",
            "Direct Share shortcut limit guard",
            "Giới hạn số lối tắt chia sẻ động để ngăn đơ bảng Chia sẻ Android và tránh lỗi tràn giới hạn trên bản nhân bản.",
            "Caps dynamic Direct Share shortcuts to stop Android Share Sheet lag and shortcut limit crashes on cloned builds."
    ),
    HIDE_CHAT_CALL_BUTTONS(
            "hide_chat_call_buttons", "ig_wt_hide_chat_calls", false, Section.DM, false,
            "Ẩn nút gọi thoại và gọi video trong đoạn chat",
            "Hide DM audio and video call buttons",
            "Ẩn các nút gọi điện trên thanh tiêu đề Tin nhắn trực tiếp để tránh bấm nhầm cuộc gọi ngoài ý muốn.",
            "Hides audio and video calling buttons from the Direct Message thread header to prevent accidental calls."
    ),
    SAVE_DELETED_DM_MESSAGES(
            "save_deleted_dm_messages", "ig_wt_save_deleted_dm", false, Section.DM, false,
            "Lưu cục bộ tin nhắn trực tiếp bị thu hồi",
            "Save deleted and unsent DM messages",
            "Ghi lại cục bộ trên máy nội dung tin nhắn đã nhận trước khi người gửi thu hồi, có thể xem và xóa bất cứ lúc nào.",
            "Archives received Direct Messages locally on-device when a sender unsends them, with one-tap clear in X0R Hub."
    ),
    HIDE_HIDDEN_REQUESTS_ROW(
            "hide_hidden_requests_row", "ig_wt_hide_hidden_requests", false, Section.DM, false,
            "Ẩn mục Tin nhắn chờ ẩn (Spam)",
            "Hide hidden message requests row",
            "Ẩn dòng thư mục Tin nhắn rác và yêu cầu ẩn gây rối mắt trong danh sách Tin nhắn chờ.",
            "Hides the hidden message requests and spam folder row inside the Direct Message requests inbox."
    ),
    HIDDEN_CHATS_VAULT(
            "hidden_chats_vault", "ig_wt_hidden_chats_vault", false, Section.PRIVACY, false,
            "Két ẩn hội thoại riêng tư trong hộp thư",
            "Hidden chats private vault",
            "Ẩn các cuộc trò chuyện nhạy cảm do bạn chọn khỏi hộp thư đến chính và bảo vệ bằng khóa X0R.",
            "Hides selected Direct Message threads from the visible inbox behind your local X0R privacy lock."
    ),
    CHAT_MEDIA_WALK(
            "chat_media_walk", "ig_wt_chat_media_walk", false, Section.DM, false,
            "Lướt liên tiếp ảnh và bài viết trong đoạn chat",
            "Swipe through chat photos and shared posts",
            "Tạo danh sách xem liên tục cho ảnh và bài viết thường được chia sẻ trong hội thoại (bỏ qua ảnh tự hủy).",
            "Collects permanent chat photos and shared posts in the active thread for continuous swipe-through browsing."
    ),
    PRESERVE_UNKNOWN_FRIENDSHIP_STATE(
            "preserve_unknown_friendship_state", "ig_wt_preserve_friendship", true, Section.APPEARANCE, false,
            "Giữ huy hiệu Theo dõi bạn khi mạng chập chờn",
            "Preserve unknown friendship badge state",
            "Lưu đệm trạng thái quan hệ đã biết để không bị mất huy hiệu Theo dõi bạn khi phản hồi mạng tạm thời trống.",
            "Caches resolved friendship states so transient unknown network responses never wipe out Follows You badges."
    ),
    DM_CHAT_THEME_OVERRIDE(
            "dm_chat_theme_override", "ig_wt_dm_theme_override", false, Section.APPEARANCE, false,
            "Làm phẳng nền chủ đề chat sang đen AMOLED dịu mắt",
            "Flatten DM chat theme to AMOLED dark",
            "Ghi đè nền chủ đề đoạn chat rực rỡ hoặc động sang nền đen thuần dễ đọc và tiết kiệm pin màn hình OLED.",
            "Flattens flashy or animated Direct chat themes to clean AMOLED black for calm readability and OLED savings."
    ),
    SANITIZE_INCOMING_INTENTS(
            "sanitize_incoming_intents", "ig_wt_sanitize_intents", true, Section.PRIVACY, false,
            "Lọc tham số theo dõi khỏi liên kết mở vào ứng dụng",
            "Sanitize incoming share and deep-link intents",
            "Tự động gỡ igsh, fbclid và utm khỏi liên kết chia sẻ và deep-link ngay trước khi Instagram xử lý.",
            "Strips igsh, fbclid, and utm tracking parameters from incoming deep links and share intents before parsing."
    ),
    RESUME_REELS_AFTER_SCROLLING(
            "resume_reels_after_scrolling", "ig_wt_resume_reels_scroll", false, Section.REELS, false,
            "Nhớ vị trí phát Thước phim khi cuộn quay lại",
            "Resume Reels after scrolling back",
            "Ghi nhớ chính xác mốc thời gian phát của Thước phim khi bạn cuộn qua và tiếp tục phát đúng chỗ khi quay lại.",
            "Remembers playback position when you scroll past a Reel and resumes cleanly where you left off upon returning."
    ),
    SWIPE_SAVED_REELS(
            "swipe_saved_reels", "ig_wt_swipe_saved_reels", false, Section.REELS, false,
            "Lướt đúng danh sách Thước phim đã lưu",
            "Swipe through saved Reels collection",
            "Giữ luồng lướt Thước phim mở từ mục Đã lưu nằm gọn trong bộ sưu tập của bạn thay vì chèn gợi ý thuật toán.",
            "Keeps Reels opened from Saved collections paging through your saved items instead of algorithmic picks."
    ),
    FIND_REEL_ORIGIN(
            "find_reel_origin", "ig_wt_find_reel_origin", false, Section.REELS, false,
            "Tìm lại đúng Thước phim gốc trên trang tác giả",
            "Find the Reel you came from",
            "Ghi nhớ Thước phim vừa xem khi bấm vào trang cá nhân tác giả để đánh dấu và quay lại đúng clip đó dễ dàng.",
            "Remembers the Reel you navigated from when visiting a creator profile so you can locate it immediately."
    ),
    HIDE_REEL_AUTHOR_COMMENTS(
            "hide_reel_author_comments", "ig_wt_hide_reel_author_comments", false, Section.REELS, false,
            "Ẩn bình luận tác giả ghim nổi trên Thước phim",
            "Hide Reel pinned author comments",
            "Ẩn bong bóng bình luận của tác giả phủ lên khung hình video Thước phim để xem thoáng mắt hơn.",
            "Hides creator-pinned comment bubbles floating over the Reels video frame for cleaner viewing."
    ),
    HIDE_REELS_COMMENT_BAR(
            "hide_reels_comment_bar", "ig_wt_hide_reels_comment_bar", false, Section.REELS, false,
            "Ẩn thanh nhập bình luận cố định dưới Thước phim",
            "Hide Reels comment input bar",
            "Gỡ thanh Thêm bình luận luôn hiện ở cạnh dưới màn hình Thước phim giúp tăng diện tích hiển thị video.",
            "Hides the persistent bottom Add a comment input strip on Reels to reclaim screen space."
    ),
    HIDE_REELS_SAVE_BUTTON(
            "hide_reels_save_button", "ig_wt_hide_reels_save_btn", false, Section.REELS, false,
            "Ẩn nút Lưu trên Thước phim và bài viết",
            "Hide Reels and Feed save buttons",
            "Ẩn biểu tượng dấu trang Lưu trên thanh tương tác để giao diện tối giản và đỡ chạm nhầm.",
            "Hides Save bookmark buttons on Reels and Feed action bars for a cleaner minimal interface."
    ),
    HIDE_LIKE_BUTTONS(
            "hide_like_buttons", "ig_wt_hide_like_buttons", false, Section.FEED, false,
            "Ẩn hoàn toàn nút thả tim trên toàn ứng dụng",
            "Hide like buttons everywhere",
            "Ẩn hẳn biểu tượng trái tim và dòng người đã thích trên Bảng tin, Thước phim và Tin để lướt không bốc đồng.",
            "Hides heart like buttons and liked-by social context rows across Feed, Reels, and Stories."
    ),
    BLUR_REEL_BARS(
            "blur_reel_bars", "ig_wt_blur_reel_bars", false, Section.APPEARANCE, false,
            "Tạo nền tối chuyển sắc cho viền đen quanh Thước phim",
            "Style letterboxing bars around Reels",
            "Thay viền đen cứng quanh Thước phim không đúng tỷ lệ bằng khung nền chuyển sắc dịu mắt tối ưu GPU.",
            "Styles letterboxing bars around non-9:16 Reels with a smooth low-cost dark gradient frame."
    ),
    SWIPE_LEFT_REEL_PROFILE(
            "swipe_left_reel_profile", "ig_wt_swipe_left_reel_profile", false, Section.REELS, false,
            "Vuốt trái trên Thước phim để mở trang tác giả",
            "Swipe left on Reels to open profile",
            "Khôi phục thao tác vuốt sang trái quen thuộc trên Thước phim để vào thẳng trang cá nhân tác giả.",
            "Restores the classic swipe-left gesture on Reels to jump straight into the creator profile."
    ),
    STORY_BUTTONS_ROOM(
            "story_buttons_room", "ig_wt_story_buttons_room", false, Section.STORIES, false,
            "Giữ nút thao tác nằm gọn bên dưới khung Tin",
            "Keep Story action buttons below canvas",
            "Dành khoảng đệm an toàn dưới khung Tin để nút trả lời và thả tim không đè lên chữ hay nhãn dán của Tin.",
            "Reserves bottom padding below the Story canvas so reply and heart controls never cover captions or stickers."
    ),
    CUSTOM_STORY_TIMESTAMP_FORMAT(
            "custom_story_timestamp_format", "ig_wt_custom_story_ts", false, Section.STORIES, false,
            "Định dạng mốc giờ đăng Tin tùy chỉnh (24h/12h/ISO)",
            "Custom Story timestamp format",
            "Hiển thị mốc giờ đăng Tin theo chuẩn 24 giờ, 12 giờ, ISO hoặc song song tương đối và đồng hồ chính xác.",
            "Formats Story timestamps in 24-hour, 12-hour, ISO date-time, or dual relative-and-clock format."
    ),
    HIDE_FRIEND_MAP(
            "hide_friend_map", "ig_wt_hide_friend_map", false, Section.PRIVACY, false,
            "Chặn Bản đồ bạn bè và lời nhắc chia sẻ vị trí",
            "Hide Friend Map and location map prompts",
            "Chặn thẻ Bản đồ bạn bè và các lời mời bật chia sẻ vị trí trực tiếp trong hộp thư và bảng tin.",
            "Blocks Friend Map endpoints, tray units, and live location-sharing map prompts across Direct and Feed."
    ),
    HIDE_SCHOOLS_PROMPTS(
            "hide_schools_prompts", "ig_wt_hide_schools_prompts", true, Section.FEED, false,
            "Ẩn lời nhắc thêm Trường học và cộng đồng sinh viên",
            "Hide Schools and campus prompts",
            "Chặn các biểu ngữ xác minh trường học và gợi ý danh bạ trường học gây phiền trên trang cá nhân và bảng tin.",
            "Blocks Schools verification banners, campus directory units, and student prompt cards."
    ),
    BLOCK_AI_STUDIO_CHARACTERS(
            "block_ai_studio_characters", "ig_wt_block_ai_studio", true, Section.ADS_AI, false,
            "Chặn AI Studio và các nhân vật trò chuyện AI",
            "Block AI Studio and AI character chats",
            "Chặn hoàn toàn các bot nhân vật AI Studio và thẻ Tạo AI trong hộp thư trực tiếp lẫn màn hình tìm kiếm.",
            "Blocks Meta AI Studio character bots, AI agent threads, and Create-an-AI discovery cards."
    ),
    BLOCK_GENAI_PROMPTS(
            "block_genai_prompts", "ig_wt_block_genai_prompts", true, Section.ADS_AI, false,
            "Chặn gợi ý nhãn dán GenAI, Imagine và viết lại bình luận",
            "Block GenAI stickers and Imagine prompts",
            "Chặn các mục tạo ảnh Imagine, nhãn dán AI và nút viết lại bình luận bằng trí tuệ nhân tạo trên trình soạn thảo.",
            "Blocks GenAI sticker generation, Imagine prompts, and AI comment-rewrite nudges across composers."
    ),
    HIDE_THREADS_CROSSPOSTS(
            "hide_threads_crossposts", "ig_wt_hide_threads_crossposts", true, Section.FEED, false,
            "Ẩn bài chéo Threads và thẻ Barcelona trên Bảng tin",
            "Hide Threads cross-posts and Barcelona cards",
            "Lọc sạch băng chuyền quảng bá bài viết từ Threads xen ngang trong Bảng tin chính của Instagram.",
            "Filters Threads cross-post teaser carousels and Barcelona promo units from your Home feed."
    ),
    HIDE_BOOST_PROMOTE_UPSELLS(
            "hide_boost_promote_upsells", "ig_wt_hide_boost_promote", true, Section.ADS_AI, false,
            "Ẩn nút Quảng cáo bài viết và lời mời chạy Boost",
            "Hide Boost Post and Ad Promote upsells",
            "Ẩn biểu ngữ mời trả tiền chạy quảng cáo và nút Quảng cáo bài viết cho tài khoản Sáng tạo và Doanh nghiệp.",
            "Suppresses Boost Post and Promote Reel ad-spend upsell banners and endpoints for creator accounts."
    ),
    BLOCK_LEAD_GEN_AD_FORMS(
            "block_lead_gen_ad_forms", "ig_wt_block_lead_gen_ads", true, Section.ADS_AI, false,
            "Chặn biểu mẫu quảng cáo thu thập thông tin Lead Ads",
            "Block Lead-Gen and instant ad forms",
            "Chặn các thẻ quảng cáo biểu mẫu điền thông tin tức thì và điểm cuối tải biểu mẫu Lead Ads.",
            "Blocks Lead-Gen instant form ad endpoints and strips lead-capture ad cards from the feed."
    ),
    HIDE_FANCLUB_SUBSCRIPTION_UPSELLS(
            "hide_fanclub_subscription_upsells", "ig_wt_hide_fanclub_upsells", false, Section.ADS_AI, false,
            "Ẩn lời mời đăng ký Hội viên và Fan Club trả phí",
            "Hide Creator Fan Club and subscription upsells",
            "Ẩn biểu ngữ mời mua gói đăng ký nhà sáng tạo mà không ảnh hưởng nội dung bạn đang theo dõi.",
            "Hides Creator Fan Club and paid subscription promo banners without breaking existing subscriptions."
    ),
    HIDE_CARRIER_ZERO_RATING_BANNERS(
            "hide_carrier_zero_rating_banners", "ig_wt_hide_carrier_zero_rating", true, Section.SYSTEM, false,
            "Chặn biểu ngữ Chế độ miễn phí dữ liệu nhà mạng",
            "Hide carrier Free-Mode and Zero-Rating banners",
            "Chặn biểu ngữ nhắc cước dữ liệu nhà mạng và thông báo Chế độ miễn phí xuất hiện liên tục ở đầu màn hình.",
            "Blocks carrier Zero-Rating nag banners and Free-Mode prompts across feed and IgdsBanner surfaces."
    ),
    HIDE_AVATAR_PROMPTS(
            "hide_avatar_prompts", "ig_wt_hide_avatar_prompts", false, Section.APPEARANCE, false,
            "Ẩn lời nhắc tạo Avatar 3D và nhãn dán Avatar",
            "Hide 3D Avatar prompts and sticker nudges",
            "Ẩn thẻ quảng bá tạo hình đại diện 3D và gợi ý bộ nhãn dán Avatar trên trang cá nhân lẫn hộp thoại.",
            "Hides Meta 3D Avatar creation banners, profile avatar nudges, and avatar sticker promos."
    ),
    DISABLE_DISCOVER_PEOPLE(
            "disable_discover_people", "ig_wt_disable_discover_people", false, Section.FEED, false,
            "Tắt Khám phá mọi người và chuỗi gợi ý tài khoản",
            "Disable Discover People and account chaining",
            "Chặn mục Khám phá mọi người và các chuỗi gợi ý theo dõi liên hoàn trên Bảng tin, Hoạt động và Trang cá nhân.",
            "Blocks Discover People and AYML account chaining endpoints and feed recommendation cards."
    ),
    AMBIENT_LIGHT_FEED_GLOW(
            "ambient_light_feed_glow", "ig_wt_ambient_feed_glow", false, Section.APPEARANCE, false,
            "Tạo viền sáng nổi nhẹ quanh khung bài viết",
            "Ambient elevation glow behind Feed media",
            "Tăng độ nổi nhẹ nhàng cho khung ảnh và video bo góc trên Bảng tin với chi phí GPU tối thiểu.",
            "Adds a lightweight ambient elevation backdrop around rounded Feed media containers with zero jank."
    ),
    CUSTOM_LIKE_ANIMATION(
            "custom_like_animation", "ig_wt_custom_like_anim", false, Section.APPEARANCE, false,
            "Tùy biến hiệu ứng hoạt ảnh khi thả tim",
            "Custom Like animation presets",
            "Cho phép chọn giữa hiệu ứng thả tim Cổ điển, Nhịp nhẹ, Ánh màu nhấn hoặc Tức thì không hoạt ảnh.",
            "Lets you pick Classic Heart, Minimal Pulse, Accent Glow, or Instant Zero-Animation like feedback."
    ),
    SAVE_IN_POST_MENU(
            "save_in_post_menu", "ig_wt_save_in_post_menu", false, Section.FEED, false,
            "Đưa nút Lưu vào trình đơn ba chấm của bài viết",
            "Save button in Post three-dot menu",
            "Giữ thao tác Lưu bài viết tiện lợi ngay trong trình đơn ba chấm khi bạn đã ẩn nút Lưu ở thanh tương tác.",
            "Provides convenient Save access inside the post overflow menu even when inline UFI save buttons are hidden."
    ),
    CUSTOMIZE_THREE_DOT_MENU(
            "customize_three_dot_menu", "ig_wt_custom_three_dot_menu", false, Section.APPEARANCE, false,
            "Gọn hóa và sắp xếp ưu tiên trình đơn ba chấm",
            "Three-dot overflow menu declutter and reorder",
            "Ẩn các mục ít dùng như Mã QR, Remix và đưa Lưu, Sao chép liên kết, Không quan tâm lên đầu trình đơn.",
            "Hides low-value overflow items like QR Code and Remix while prioritizing Save, Copy Link, and Not Interested."
    ),
    EXPLORE_NO_PERSONALIZATION(
            "explore_no_personalization", "ig_wt_explore_no_pers", false, Section.FEED, false,
            "Khám phá không gửi tín hiệu cá nhân hóa",
            "Unpersonalized Explore feed mode",
            "Chặn gửi tín hiệu sở thích và phản hồi cá nhân hóa ngược về máy chủ khi bạn lướt tab Khám phá.",
            "Blocks outbound Explore interest and personalization feedback beacons while browsing Explore."
    ),
    SHOW_ALL_RECENT_SEARCHES(
            "show_all_recent_searches", "ig_wt_show_all_recent_searches", false, Section.FEED, false,
            "Hiển thị đầy đủ danh sách tìm kiếm gần đây",
            "Show full recent search history",
            "Mở rộng giới hạn số mục tìm kiếm gần đây hiển thị trên máy để bạn dễ tra lại lịch sử tìm kiếm cũ.",
            "Lifts the tight visible cap on your local recent searches list so older entries stay accessible."
    ),
    REELS_INTEREST_QUICK_CONTROLS(
            "reels_interest_quick_controls", "ig_wt_reels_interest_ctrl", false, Section.REELS, false,
            "Chặn nhanh chủ đề và tác giả không quan tâm trên Thước phim",
            "Quick Not-Interested topic filter on Reels",
            "Cho phép gắn nhãn Không quan tâm cục bộ cho tác giả hoặc từ khóa chủ đề để lọc ngay khỏi luồng Thước phim.",
            "Lets you mute unwanted Reel authors and topic keywords locally for immediate Reels feed filtering."
    ),
    EXACT_LAST_ACTIVE_INDICATOR(
            "exact_last_active_indicator", "ig_wt_exact_last_active", false, Section.DM, false,
            "Hiển thị mốc hoạt động gần nhất chính xác và gọn",
            "Shorter Active-Now and exact Last-Active badge",
            "Thu gọn ngưỡng chấm xanh Đang hoạt động và hiển thị mốc thời gian hoạt động ngắn gọn kiểu 2m, 14m, 1h.",
            "Tightens the Active Now staleness window and formats last-active times cleanly as 2m, 14m, or 1h."
    ),
    DISABLE_COMMENT_DM_DOUBLE_TAP(
            "disable_comment_dm_double_tap", "ig_wt_disable_sec_dtap", false, Section.DM, false,
            "Tắt chạm đúp thả tim trên bình luận và bong bóng chat",
            "Disable double-tap on comments and DM bubbles",
            "Ngăn vô tình thả tim bình luận hoặc tin nhắn trực tiếp khi đang cuộn nhanh hay chọn văn bản.",
            "Prevents accidental double-tap heart reactions on comments and Direct Message bubbles."
    ),
    UPLOAD_VIDEO_60FPS_BITRATE(
            "upload_video_60fps_bitrate", "ig_wt_upload_60fps_bitrate", false, Section.MEDIA, false,
            "Giữ trần 60fps và tốc độ bit cao khi tải video lên",
            "Preserve 60fps and high bitrate on video uploads",
            "Ngăn ứng dụng nén hạ khung hình 60fps và tốc độ bit của video gốc trước khi đăng tải.",
            "Protects 60fps frame rate and high video bitrate parameters inside ClipInfo before uploading."
    ),
    REELS_AUDIO_ONLY_FOCUS(
            "reels_audio_only_focus", "ig_wt_reels_audio_only", false, Section.REELS, false,
            "Chế độ nghe Thước phim tiết kiệm dữ liệu (Ưu tiên âm thanh)",
            "Reels Audio-Only Focus and Podcast mode",
            "Giảm luồng video về mức tối thiểu nhưng giữ trọn âm thanh chất lượng cao để nghe chia sẻ, nhạc và podcast tiết kiệm 75% dữ liệu.",
            "Caps video track bitrate to minimum while keeping full-fidelity audio for listening to Reels like podcasts."
    ),
    DAILY_REELS_TIME_BUDGET(
            "daily_reels_time_budget", "ig_wt_daily_reels_budget", false, Section.FEED, false,
            "Hạn mức thời gian xem Thước phim mỗi ngày",
            "Smart Daily Reels time budget",
            "Đặt giới hạn số phút xem Thước phim trong ngày, tự khóa nhẹ luồng Thước phim khi hết hạn mức nhưng vẫn giữ trọn Tin nhắn.",
            "Enforces a daily Reels minute allowance with gentle cutoff while keeping Direct Messages 100% open."
    ),
    MEDIA_METADATA_INSPECTOR(
            "media_metadata_inspector", "ig_wt_media_meta_inspector", true, Section.MEDIA, false,
            "Trình soi độ phân giải, bộ giải mã và máy chủ ảnh/video",
            "Media resolution, codec and CDN metadata inspector",
            "Ghi nhận tức thời độ phân giải, tỷ lệ khung hình, codec video và máy chủ CDN của bài viết hoặc Thước phim đang xem.",
            "Captures live resolution, aspect ratio, video codec, duration, and CDN host for the current post or Reel."
    ),
    DM_PHISHING_LINK_SHIELD(
            "dm_phishing_link_shield", "ig_wt_dm_phishing_shield", true, Section.PRIVACY, false,
            "Lá chắn cảnh báo liên kết giả mạo và tên miền lừa đảo",
            "DM link phishing and lookalike domain shield",
            "Phát hiện tên miền Punycode, ký tự trộn chữ cái, địa chỉ IP trần và đường dẫn giả mạo Meta trước khi mở liên kết.",
            "Detects Punycode, mixed-script homoglyphs, raw IP URLs, shorteners, and fake Meta login links before opening."
    ),
    DM_SECRET_LEAK_GUARD(
            "dm_secret_leak_guard", "ig_wt_dm_secret_leak_guard", true, Section.PRIVACY, false,
            "Cảnh báo chống lộ khóa API, mã token và thẻ ngân hàng trong DM",
            "DM sensitive secret and token leak guard",
            "Phát hiện cục bộ khóa AWS, GitHub, API, Bearer JWT, khóa riêng PEM và số thẻ Luhn để ngăn gửi nhầm qua tin nhắn.",
            "Locally detects AWS, GitHub, API keys, Bearer JWTs, private PEM blocks, and Luhn cards before sending in DMs."
    ),
    COMMENT_KEYWORD_MUTE_FILTER(
            "comment_keyword_mute_filter", "ig_wt_comment_kw_mute", false, Section.FEED, false,
            "Bộ lọc ẩn bình luận và bài viết theo từ khóa tùy chỉnh",
            "Comment and caption keyword mute filter",
            "Lọc nhanh tuyến tính các bình luận rác, tiết lộ nội dung hoặc bài viết chứa từ khóa do bạn tự thiết lập.",
            "Linear-time filter hiding spam, spoilers, and posts matching your custom keyword mute list."
    ),
    DYSLEXIA_READER_CAPTIONS(
            "dyslexia_reader_captions", "ig_wt_dyslexia_captions", false, Section.APPEARANCE, false,
            "Giãn dòng và chữ dễ đọc cho chú thích dài",
            "High-contrast reader spacing for long captions",
            "Tự động tăng khoảng cách dòng và giãn chữ nhẹ trên các chú thích dài giúp mắt đọc thoải mái và giảm mỏi.",
            "Applies generous line-height and subtle letter-spacing to long captions for effortless reading accessibility."
    ),
    SAVED_COLLECTIONS_EXPORTER(
            "saved_collections_exporter", "ig_wt_saved_collections_exp", true, Section.TOOLS, false,
            "Xuất danh mục Bộ sưu tập đã lưu sang Markdown ngoại tuyến",
            "Offline Saved-Collections Markdown exporter",
            "Lưu trữ cục bộ danh sách bài viết trong các Bộ sưu tập đã xem và xuất tệp Markdown gọn gàng với liên kết sạch.",
            "Captures viewed Saved Collection items locally and exports clean Markdown lists with sanitized URLs."
    ),
    GRAYSCALE_BEDTIME_FILTER(
            "grayscale_bedtime_filter", "ig_wt_grayscale_bedtime", false, Section.APPEARANCE, false,
            "Bộ lọc màn hình đen trắng dịu mắt ban đêm",
            "Grayscale bedtime wind-down color filter",
            "Áp dụng bộ lọc đơn sắc tăng tốc phần cứng lên cửa sổ Instagram giúp giảm kích thích thị giác và dễ ngủ hơn.",
            "Applies a hardware-accelerated ColorMatrix monochrome filter to Instagram for calmer late-night wind-down."
    ),
    QUICK_PROFILE_PRESETS_ENGINE(
            "quick_profile_presets_engine", "ig_wt_quick_profiles", true, Section.TOOLS, false,
            "Bộ chuyển nhanh 4 cấu hình X0R một chạm có hoàn tác",
            "One-tap X0R Quick-Profile preset switcher",
            "Chuyển đổi tức thì giữa 4 cấu hình Tối giản, Ẩn danh tối đa, Sáng tạo HD và Cân bằng kèm hoàn tác một chạm.",
            "Switches atomically between Minimalist, Stealth Ghost Max, Creator HD, and Balanced X0R presets with rollback."
    ),

    // ── 22. Wave V Unique Reclamation Additions (+2 -> 302 Total) ──
    HIDE_PROFILE_FOLLOWER_COUNTS(
            "hide_profile_follower_counts", "ig_wv_hide_profile_follower_counts", false, Section.FEED, false,
            "Ẩn số Người theo dõi và Đang theo dõi trên trang cá nhân",
            "Hide Followers and Following counts on profiles",
            "Ẩn bộ đếm Người theo dõi và Đang theo dõi ở đầu trang cá nhân để duyệt nhẹ nhàng không áp lực con số.",
            "Hides Followers and Following stat counters on profile headers for calmer distraction-free browsing."
    ),
    HIDE_REELS_FOLLOW_BUTTON(
            "hide_reels_follow_button", "ig_wv_hide_reels_follow_btn", false, Section.REELS, false,
            "Ẩn nút Theo dõi trên trình phát Thước phim",
            "Hide Reels Follow button",
            "Ẩn chip nút Theo dõi cạnh tên tác giả ngay trong giao diện trình phát Thước phim.",
            "Hides the inline Follow action chip next to creator handles inside the Reels player overlay."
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
