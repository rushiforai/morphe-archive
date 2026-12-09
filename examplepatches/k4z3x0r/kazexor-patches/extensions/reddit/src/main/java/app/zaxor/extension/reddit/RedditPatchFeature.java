// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditPatchFeature.java
// Java / Android API 26+ / Complete 30-feature catalog for Reddit X0R

package app.zaxor.extension.reddit;

public enum RedditPatchFeature {

    REMOVE_ADS_TELEMETRY(
            "remove_ads_telemetry", "feat_remove_ads_telemetry",
            Category.PRIVACY, true, false,
            "Remove ads & telemetry", "Chặn quảng cáo & đo lường",
            "Strips GraphQL feed/search/comment ads and blocks Reddit/Branch telemetry endpoints.",
            "Loại bỏ quảng cáo GraphQL trên feed/tìm kiếm/bình luận và chặn telemetry Reddit/Branch."
    ),
    OPEN_LINKS_DIRECTLY(
            "open_links_directly", "feat_open_links_directly",
            Category.PRIVACY, true, false,
            "Open external links directly", "Mở link ngoài trực tiếp",
            "Bypasses out.reddit.com click-tracking redirects when opening links.",
            "Mở thẳng liên kết ngoài mà không qua vòng theo dõi out.reddit.com."
    ),
    SANITIZE_SHARE_LINKS(
            "sanitize_share_links", "feat_sanitize_share_links",
            Category.PRIVACY, true, false,
            "Sanitize share links", "Làm sạch liên kết chia sẻ",
            "Unshortens Reddit share URLs and removes tracking query parameters.",
            "Bỏ rút gọn và xóa tham số theo dõi khỏi liên kết chia sẻ Reddit."
    ),
    DISABLE_SCREENSHOT_BANNER(
            "disable_screenshot_banner", "feat_disable_screenshot_banner",
            Category.PRIVACY, true, false,
            "Disable screenshot banner", "Tắt cảnh báo chụp màn hình",
            "Stops screenshot detection callbacks and post-screenshot share banners.",
            "Chặn phát hiện chụp màn hình và biểu ngữ chia sẻ sau khi chụp."
    ),
    DISABLE_QUIC(
            "disable_quic", "feat_disable_quic",
            Category.PRIVACY, false, true,
            "Disable QUIC (Force TCP)", "Tắt QUIC (Ép dùng TCP)",
            "Routes Cronet traffic over TCP instead of HTTP/3 QUIC for proxy stability.",
            "Chuyển lưu lượng Cronet sang TCP thay vì QUIC để ổn định với proxy/VPN."
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield", "feat_privacy_recents_shield",
            Category.PRIVACY, false, false,
            "Privacy recents shield", "Khiên ẩn màn hình đa nhiệm",
            "Applies FLAG_SECURE to hide Reddit previews in Android Recents.",
            "Bật FLAG_SECURE để ẩn ảnh xem trước Reddit trong màn hình đa nhiệm."
    ),
    AUTOMOD_COMMENTS(
            "automod_comments", "feat_automod_comments",
            Category.FEED, true, false,
            "AutoModerator & bot filter", "Lọc bình luận AutoMod & bot",
            "Collapses or hides u/AutoModerator, App-badged bots, and stickied notices.",
            "Thu gọn hoặc ẩn bình luận từ AutoModerator, bot và bình luận ghim."
    ),
    KEYWORD_CONTENT_FILTER(
            "keyword_content_filter", "feat_keyword_content_filter",
            Category.FEED, true, false,
            "Keyword & subreddit filter", "Lọc từ khóa & subreddit",
            "Hides feed posts matching your custom blocked keywords, subreddits, or authors.",
            "Ẩn bài đăng chứa từ khóa, subreddit hoặc tác giả trong danh sách chặn."
    ),
    BLOCK_NSFW_CONTENT(
            "block_nsfw_content", "feat_block_nsfw_content",
            Category.FEED, false, true,
            "Block NSFW content", "Chặn nội dung NSFW 18+",
            "Enforces Safe Search, hides NSFW posts, and locks mature content off.",
            "Ép Safe Search, ẩn bài đăng 18+ và khóa tắt hiển thị nội dung nhạy cảm."
    ),
    HIDE_RELATED_POSTS(
            "hide_related_posts", "feat_hide_related_posts",
            Category.FEED, true, false,
            "Hide related posts", "Ẩn bài viết liên quan",
            "Removes the Related Posts recommendation list under comment threads.",
            "Ẩn mục bài viết liên quan ở cuối màn hình bình luận."
    ),
    HIDE_VIDEOS_FOR_YOU(
            "hide_videos_for_you", "feat_hide_videos_for_you",
            Category.FEED, true, false,
            "Hide Videos For You", "Ẩn mục Video gợi ý",
            "Removes the Videos For You recommendation carousel from feeds.",
            "Ẩn băng chuyền Video gợi ý xen giữa các bài đăng trên feed."
    ),
    HIDE_VIEW_COUNTS(
            "hide_view_counts", "feat_hide_view_counts",
            Category.FEED, true, false,
            "Hide post view counts", "Ẩn lượt xem bài viết",
            "Removes noisy view count indicators from post headers.",
            "Ẩn chỉ số lượt xem khỏi phần tiêu đề bài đăng."
    ),
    HIDE_AWARDS(
            "hide_awards", "feat_hide_awards",
            Category.UI, false, false,
            "Hide awards & Gold UI", "Ẩn nút Award & Gold",
            "Hides award buttons and Gold entry points on posts and comments.",
            "Ẩn nút tặng thưởng Award và điểm vào Gold trên bài viết/bình luận."
    ),
    HIDE_CROSSPOST(
            "hide_crosspost", "feat_hide_crosspost",
            Category.UI, false, false,
            "Hide crosspost button", "Ẩn nút đăng chéo (Crosspost)",
            "Removes the Crosspost/Repost action button on posts.",
            "Ẩn nút Crosspost/Repost trên thanh tác vụ bài viết."
    ),
    HIDE_SCORES(
            "hide_scores", "feat_hide_scores",
            Category.UI, false, false,
            "Hide upvote scores", "Ẩn điểm upvote",
            "Hides upvote scores on posts and comments for distraction-free reading.",
            "Ẩn số điểm bình chọn trên bài viết và bình luận."
    ),
    HIDE_SHARE_COUNT(
            "hide_share_count", "feat_hide_share_count",
            Category.UI, false, false,
            "Hide share count", "Ẩn số lượt chia sẻ",
            "Hides the numeric share counter on post action bars.",
            "Ẩn con số đếm lượt chia sẻ trên thanh tác vụ bài viết."
    ),
    HIDE_COMMUNITY_BADGES(
            "hide_community_badges", "feat_hide_community_badges",
            Category.UI, false, false,
            "Hide community badges", "Ẩn huy hiệu cộng đồng",
            "Hides author achievement badges beside usernames in comments.",
            "Ẩn huy hiệu thành tích người dùng trong luồng bình luận."
    ),
    HIDE_USER_FLAIRS(
            "hide_user_flairs", "feat_hide_user_flairs",
            Category.UI, false, false,
            "Hide user flairs", "Ẩn nhãn flair người dùng",
            "Hides custom user flairs next to comment authors.",
            "Ẩn nhãn flair cạnh tên tác giả trong bình luận."
    ),
    HIDE_COMMUNITY_HIGHLIGHTS(
            "hide_community_highlights", "feat_hide_community_highlights",
            Category.UI, false, false,
            "Hide community highlights", "Ẩn mục Nổi bật cộng đồng",
            "Hides the pinned Community Highlights carousel at top of subreddits.",
            "Ẩn khu vực bài ghim nổi bật ở đầu mỗi subreddit."
    ),
    HIDE_COMMUNITY_MENU_BADGE(
            "hide_community_menu_badge", "feat_hide_community_menu_badge",
            Category.UI, true, false,
            "Hide menu red badge", "Ẩn chấm đỏ menu cộng đồng",
            "Removes the red unread badge on the top-left community drawer button.",
            "Xóa chấm thông báo đỏ trên nút mở ngăn kéo cộng đồng."
    ),
    HIDE_ANSWERS_AND_ASK(
            "hide_answers_and_ask", "feat_hide_answers_and_ask",
            Category.UI, true, false,
            "Hide Reddit Answers & Ask", "Ẩn Reddit Answers & nút Ask",
            "Hides the Ask AI search button and Answers preview section.",
            "Ẩn nút Ask AI trên thanh tìm kiếm và mục xem trước Reddit Answers."
    ),
    DISABLE_BOTTOM_NAV_AUTOHIDE(
            "disable_bottom_nav_autohide", "feat_disable_bottom_nav_autohide",
            Category.UI, false, false,
            "Pin bottom nav bar", "Cố định thanh điều hướng dưới",
            "Prevents the bottom navigation bar from hiding while scrolling feeds.",
            "Giữ thanh điều hướng dưới luôn hiển thị khi cuộn feed."
    ),
    DISABLE_HOME_SWIPE(
            "disable_home_swipe", "feat_disable_home_swipe",
            Category.UI, false, true,
            "Disable home feed swipe", "Tắt vuốt ngang chuyển feed",
            "Disables accidental horizontal swipes between Home and Popular feeds.",
            "Tắt thao tác vuốt ngang gây chuyển nhầm giữa Home và Popular."
    ),
    DISABLE_POST_SWIPE(
            "disable_post_swipe", "feat_disable_post_swipe",
            Category.UI, false, true,
            "Disable post detail swipe", "Tắt vuốt ngang chuyển bài",
            "Disables accidental horizontal swiping between adjacent posts.",
            "Tắt thao tác vuốt ngang chuyển sang bài viết kế tiếp."
    ),
    TRANSPARENT_NAV_BAR(
            "transparent_nav_bar", "feat_transparent_nav_bar",
            Category.UI, false, true,
            "Transparent system nav bar", "Thanh điều hướng hệ thống trong suốt",
            "Makes Android's bottom system navigation bar fully transparent.",
            "Biến thanh điều hướng hệ thống dưới đáy thành trong suốt hoàn toàn."
    ),
    DISABLE_HOME_REDIRECT(
            "disable_home_redirect", "feat_disable_home_redirect",
            Category.BEHAVIOR, true, false,
            "Disable home screen redirect", "Tắt tự động nhảy về trang chủ",
            "Prevents Reddit from jumping back to Home after background inactivity.",
            "Giữ nguyên vị trí đang đọc khi quay lại ứng dụng sau thời gian chờ."
    ),
    DISABLE_AUTO_REFRESH(
            "disable_auto_refresh", "feat_disable_auto_refresh",
            Category.BEHAVIOR, false, true,
            "Disable feed auto-refresh", "Tắt tự động tải lại feed",
            "Stops automatic feed refresh after reading a post or resuming.",
            "Ngăn ứng dụng tự làm mới bảng tin làm mất vị trí đang đọc."
    ),
    ENABLE_GUEST_MODE(
            "enable_guest_mode", "feat_enable_guest_mode",
            Category.BEHAVIOR, false, false,
            "Enable guest mode", "Bật chế độ xem khách",
            "Allows browsing Reddit without being forced into the login wall.",
            "Cho phép duyệt Reddit mà không bị ép đăng nhập tài khoản."
    ),
    DISPLAY_COMFORT(
            "display_comfort", "feat_display_comfort",
            Category.SYSTEM, true, false,
            "OLED dimmer, Keep awake & 120Hz+", "Lọc ánh sáng OLED, Giữ sáng & 120Hz+",
            "Adjustable warm OLED eye-comfort dimmer, Keep Screen Awake, and max refresh rate.",
            "Lớp dịu mắt OLED tùy chỉnh, giữ màn hình sáng và ép tần số quét tối đa."
    ),
    FLOATING_PILL_AND_DIAG(
            "floating_pill_and_diag", "feat_floating_pill_and_diag",
            Category.SYSTEM, true, false,
            "Floating X0R pill & CrashGuard", "Nút nổi X0R & CrashGuard",
            "Draggable non-blocking Aurora X0R pill and redacted Safe Mode diagnostics.",
            "Nút nổi Aurora X0R kéo thả mượt mà cùng chẩn đoán CrashGuard."
    ),
    CLONE_PACKAGE_BRANDING(
            "clone_package_branding", "feat_clone_package_branding",
            Category.SYSTEM, false, true,
            "Side-by-side clone & label", "Nhân bản song song & tên riêng",
            "Installs Reddit X0R alongside stock Reddit with isolated package & providers.",
            "Cài song song Reddit X0R cạnh Reddit gốc với package và provider tách biệt."
    );

    public enum Category {
        PRIVACY("Privacy & Ads", "Riêng tư & Quảng cáo", 0xFFEF4444),
        FEED("Feed & Filters", "Bảng tin & Bộ lọc", 0xFFFF4500),
        UI("Interface & Nav", "Giao diện & Điều hướng", 0xFF6366F1),
        BEHAVIOR("Behavior", "Hành vi ứng dụng", 0xFF10B981),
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

    RedditPatchFeature(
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
