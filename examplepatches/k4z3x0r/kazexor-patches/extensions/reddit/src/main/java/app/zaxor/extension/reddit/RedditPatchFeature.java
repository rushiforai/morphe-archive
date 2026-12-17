/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditPatchFeature.java

package app.zaxor.extension.reddit;

public enum RedditPatchFeature {
    SETTINGS_HUB("rd_settings_hub", "rd_settings_hub_on", Section.SETTINGS, "Reddit Aurora Control Hub", "Trung tâm điều khiển Reddit X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Reddit Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Reddit.", true),
    EXTERNAL_BROWSER("rd_external_browser", "rd_external_browser_on", Section.PRIVACY, "Reddit External Browser Redirect", "Mở trình duyệt ngoài", "Bypasses Reddit WebBrowserActivity and opens sanitized links in your default browser.", "Bỏ qua trình duyệt nội bộ Reddit và mở liên kết sạch bằng trình duyệt mặc định.", true),
    PROMOTED_FILTER("rd_promoted_filter", "rd_promoted_filter_on", Section.DECLUTTER, "Reddit Promoted Post Declutter", "Ẩn bài đăng quảng bá", "Hides Promoted and sponsored feed cards across subreddits.", "Ẩn các thẻ bài viết Promoted và quảng cáo trong bảng tin.", true),
    LINK_SANITIZER("rd_link_sanitizer", "rd_link_sanitizer_on", Section.PRIVACY, "Reddit Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Reddit.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("rd_antiphishing_guard", "rd_antiphishing_guard_on", Section.PRIVACY, "Reddit Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Reddit.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("rd_telemetry_shield", "rd_telemetry_shield_on", Section.PRIVACY, "Reddit Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Reddit.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("rd_biometric_lock", "rd_biometric_lock_on", Section.PRIVACY, "Reddit Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Reddit behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("rd_recents_veil", "rd_recents_veil_on", Section.PRIVACY, "Reddit Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Reddit previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("rd_flip_panic", "rd_flip_panic_on", Section.PRIVACY, "Reddit Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Reddit with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("rd_oled_black", "rd_oled_black_on", Section.UX, "Reddit OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Reddit.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("rd_bedtime_dimmer", "rd_bedtime_dimmer_on", Section.UX, "Reddit Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Reddit to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("rd_refresh_120hz", "rd_refresh_120hz_on", Section.UX, "Reddit High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Reddit.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("rd_keep_awake", "rd_keep_awake_on", Section.UX, "Reddit Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Reddit.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("rd_double_back_exit", "rd_double_back_exit_on", Section.UX, "Reddit Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Reddit.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("rd_clone_package", "rd_clone_package_on", Section.SETUP, "Reddit Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.reddit.frontpage.x0r ('Reddit X0R') so you can install alongside stock Reddit.", "Đổi tên gói sang com.reddit.frontpage.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("rd_custom_app_name", "rd_custom_app_name_on", Section.SETUP, "Reddit Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Reddit's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("rd_play_store_shield", "rd_play_store_shield_on", Section.SETUP, "Reddit Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Reddit.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    IMAGE_WATERMARK_REMOVER("rd_image_watermark_remover", "rd_image_watermark_remover_on", Section.UX, "Reddit Image Attribution Watermark Remover", "Xóa viền chữ ký khi lưu ảnh", "Strips saved image attribution banners so downloaded photos stay clean.", "Loại bỏ khung viền tên subreddit khi lưu ảnh từ Reddit.", true),
    AUTOMOD_COLLAPSER("rd_automod_collapser", "rd_automod_collapser_on", Section.DECLUTTER, "Reddit AutoModerator Comment Collapser", "Tự thu gọn bình luận AutoModerator", "Automatically collapses pinned AutoModerator bot replies at the top of threads.", "Tự động thu gọn bình luận bot AutoModerator dài ở đầu mỗi bài viết.", true),
    RECOMMENDED_AI_HIDER("rd_recommended_ai_hider", "rd_recommended_ai_hider_on", Section.DECLUTTER, "Reddit Recommended Subreddit & AI Answers Hider", "Ẩn gợi ý Subreddit & Reddit AI", "Hides Because you visited recommendations and Reddit Answers AI cards.", "Ẩn các thẻ gợi ý cộng đồng lạ và hộp trả lời Reddit AI.", true),
    SPOILER_KEYWORD_SHIELD("rd_spoiler_keyword_shield", "rd_spoiler_keyword_shield_on", Section.DECLUTTER, "Reddit Spoiler & Keyword Mute Shield", "Lọc từ khóa & che Spoiler", "Hides feed cards matching muted spoiler or unwanted topic keywords.", "Ẩn các bài đăng chứa từ khóa spoiler hoặc chủ đề không muốn xem.", false),
    SHAKE_REPORT_SILENCER("rd_shake_report_silencer", "rd_shake_report_silencer_on", Section.UX, "Reddit Shake-to-Report & Rate-App Silencer", "Tắt rung máy báo lỗi & nhắc đánh giá", "Suppresses accidental shake-to-report prompts and app rating popups.", "Tắt hộp thoại lắc máy báo lỗi và nhắc đánh giá ứng dụng.", true),
    MEDIA_AUDIO_DOWNLOADER("rd_media_audio_downloader", "rd_media_audio_downloader_on", Section.UX, "Reddit Clean Media & DASH Video Saver Helper", "Hỗ trợ lưu ảnh & video có tiếng", "Streamlines saving Reddit photos and audio-merged video clips cleanly.", "Hỗ trợ lưu nhanh ảnh và video Reddit sạch kèm âm thanh.", true),
    COMPACT_MONOSPACE_READER("rd_compact_monospace_reader", "rd_compact_monospace_reader_on", Section.UX, "Reddit Compact Card & Monospace Code Reader", "Giao diện gọn & đọc code chuẩn nét", "Improves technical subreddit readability with cleaner spacing and high-contrast text.", "Thu gọn mật độ thẻ bài và tối ưu đọc khung code kỹ thuật.", false),
    AUTO_EXPAND_JUMP_PARENT("rd_auto_expand_jump_parent", "rd_auto_expand_jump_parent_on", Section.UX, "Reddit Auto-Expand & Next-Parent Comment Jump", "Tự mở bình luận & nhảy bình luận gốc", "Speeds up reading deep comment chains with quick parent-thread navigation.", "Hỗ trợ đọc nhanh chuỗi bình luận dài và nhảy qua bình luận gốc tiếp theo.", true),
    ANONYMOUS_BROWSING_TOGGLE("rd_anonymous_browsing_toggle", "rd_anonymous_browsing_toggle_on", Section.PRIVACY, "Reddit Anonymous Browsing Quick-Toggle", "Chuyển nhanh chế độ duyệt ẩn danh", "Provides one-tap privacy focus and history minimization while browsing subreddits.", "Bật/tắt nhanh chế độ duyệt riêng tư hạn chế lưu lịch sử xem.", false),
    HIDE_NFT_AVATAR_FRAMES("rd_hide_nft_avatar_frames", "rd_hide_nft_avatar_frames_on", Section.DECLUTTER, "Reddit Collectible Avatar & Hexagon Frame Declutter", "Ẩn khung NFT & avatar rườm rà", "Streamlines comment threads by hiding distracting collectible hexagon frames.", "Làm gọn khung bình luận bằng cách giảm nhiễu từ khung avatar NFT.", false),
    JOIN_COMMUNITY_NAG_HIDER("rd_join_community_nag_hider", "rd_join_community_nag_hider_on", Section.DECLUTTER, "Reddit Join Community & Crosspost Nag Hider", "Tắt pop-up mời tham gia Subreddit", "Suppresses repetitive Join Community popups when opening shared links.", "Ẩn pop-up mời tham gia cộng đồng mỗi khi mở bài từ liên kết ngoài.", true),
    DISABLE_VIDEO_AUTONEXT("rd_disable_video_autonext", "rd_disable_video_autonext_on", Section.UX, "Reddit Video Auto-Next & Endless Watch Guard", "Dừng video không tự nhảy bài lạ", "Stops video feeds from jumping into unrelated clips when you want to read comments.", "Giữ nguyên bài hiện tại sau khi xem xong video để đọc bình luận.", true),
    HIGH_CONTRAST_LINKS_QUOTES("rd_high_contrast_links", "rd_high_contrast_links_on", Section.UX, "Reddit High-Contrast Link & Quote OLED Readability", "Tăng tương phản đường dẫn & trích dẫn", "Improves readability of web links and quoted blocks on pure black OLED displays.", "Làm rõ màu liên kết và khung trích dẫn trên nền đen OLED.", false),
    SCROLL_TOP_DOUBLETAP("rd_scroll_top_doubletap", "rd_scroll_top_doubletap_on", Section.UX, "Reddit Quick Scroll-to-Top Ergonomics", "Chạm nhanh quay về đầu bài viết", "Enhances long-thread navigation ergonomics for fast return to the top post.", "Hỗ trợ cuộn nhanh trở lại đầu bài khi đọc chuỗi bình luận dài.", false),
    HIDE_AWARDS_GOLD_BUTTONS("rd_hide_awards_gold", "rd_hide_awards_gold_on", Section.DECLUTTER, "Reddit Awards & Give Gold Button Declutter", "Ẩn nút tặng thưởng Awards thừa thãi", "Cleans comment action bars by hiding extraneous Award and Give Gold prompts.", "Dọn gọn thanh thao tác dưới bình luận bằng cách ẩn nút tặng thưởng.", true),
    HIDE_TRENDING_SEARCH_BANNER("rd_hide_trending_search", "rd_hide_trending_search_on", Section.DECLUTTER, "Reddit Trending Today & Live Chat Search Cleaner", "Ẩn xu hướng gây xao nhãng khi tìm kiếm", "Removes distracting Trending Today carousels from the search page.", "Xóa thanh xu hướng câu click khỏi màn hình tìm kiếm.", true),
    DISABLE_VOTE_HAPTICS("rd_disable_vote_haptics", "rd_disable_vote_haptics_on", Section.UX, "Reddit Upvote & Comment Haptic Guard", "Tắt rung khi bấm thích/bình luận", "Provides quieter, battery-friendly interaction without repetitive vote vibrations.", "Giảm rung thừa mỗi lần bấm upvote hoặc mở bình luận.", false),
    LONGFORM_READING_COMFORT("rd_longform_reading", "rd_longform_reading_on", Section.UX, "Reddit Long-Form Post Reading Comfort Guard", "Tối ưu đọc bài phân tích dài", "Pairs screen-awake comfort with high-contrast OLED readability for deep essays.", "Tối ưu độ tương phản và giữ sáng khi đọc các bài viết phân tích dài.", false),
    CLEAN_SHARE_URL_SANITIZER("rd_clean_share_url", "rd_clean_share_url_on", Section.PRIVACY, "Reddit Clean Share Link Tracker Remover", "Gỡ tham số utm_source khi chia sẻ", "Strips utm_source=share and user attribution tokens from shared Reddit URLs.", "Gỡ sạch đuôi theo dõi tài khoản khỏi liên kết Reddit khi chia sẻ.", true),
    HIDE_RELATED_POSTS_FOOTER("rd_hide_related_posts_footer", "rd_hide_related_posts_footer_on", Section.DECLUTTER, "Reddit Related Posts & More-From-Community Hider", "Ẩn chuỗi bài gợi ý cuối bình luận", "Removes lengthy Related Posts and More From This Community footers under comments.", "Dọn sạch loạt bài gợi ý dài ngoằng ở cuối trang bình luận.", true),
    QUIET_GIF_STICKER_REPLIES("rd_quiet_gif_sticker_replies", "rd_quiet_gif_sticker_replies_on", Section.DECLUTTER, "Reddit Compact GIF & Sticker Reply Declutter", "Thu gọn khung GIF lớn trong bình luận", "Keeps discussion threads scannable by reducing oversized GIF reply noise.", "Giữ mạch thảo luận gọn mắt hơn trong các bài có nhiều ảnh động GIF.", false),
    HIDE_RECENTLY_VISITED_SIDEBAR("rd_hide_recently_visited", "rd_hide_recently_visited_on", Section.PRIVACY, "Reddit Recently Visited Sidebar Privacy Hider", "Ẩn lịch sử Subreddit vừa ghé thăm", "Keeps your navigation drawer private by hiding recently visited community trails.", "Giữ thanh menu bên riêng tư, không lộ các cộng đồng vừa xem.", false),
    DISABLE_MIDSCROLL_REFRESH("rd_disable_midscroll_refresh", "rd_disable_midscroll_refresh_on", Section.UX, "Reddit Accidental Pull-to-Refresh Guard", "Tránh trượt tay làm mới mất bài đọc", "Helps protect your reading position during long subreddit browsing sessions.", "Hạn chế thao tác kéo nhầm làm tải lại mất vị trí đang đọc dở.", false),
    CELLULAR_GIF_VIDEO_MUTE("rd_cellular_gif_video_mute", "rd_cellular_gif_video_mute_on", Section.UX, "Reddit Cellular Data GIF & Video Auto-Mute", "Giữ im lặng & tiết kiệm data 4G", "Keeps feed videos quiet and light on data when browsing away from Wi-Fi.", "Giữ im lặng và tiết kiệm dung lượng khi lướt Reddit bằng 4G/5G.", true),
    COMMENT_RAINBOW_INDENT("rd_comment_rainbow_indent", "rd_comment_rainbow_indent_on", Section.UX, "Rainbow Comment Depth Bars", "Thanh thụt lề bình luận cầu vồng", "Draws color-coded vertical depth guide bars on nested comment threads.", "Hiển thị thanh màu phân tầng bình luận giúp đọc chuỗi lồng nhau cực dễ.", true),
    COLLAPSE_ALL_COMMENTS("rd_collapse_all_comments", "rd_collapse_all_comments_on", Section.UX, "Auto-Collapse Top-Level Comments", "Tự thu gọn toàn bộ bình luận gốc", "Automatically collapses root comments when opening a thread so you can expand selectively.", "Tự động thu gọn các bình luận gốc khi mở bài để tự chọn đọc.", false),
    REMEMBER_COLLAPSED_COMMENTS("rd_remember_collapsed_comments", "rd_remember_collapsed_comments_on", Section.UX, "Remember Collapsed Comments", "Nhớ trạng thái thu gọn bình luận", "Persists your collapsed comment threads across post re-opens.", "Ghi nhớ các bình luận bạn đã thu gọn khi quay lại bài viết.", true),
    PARENT_COMMENT_JUMPER("rd_parent_comment_jumper", "rd_parent_comment_jumper_on", Section.UX, "Floating Parent Comment Jumper", "Nút nhảy nhanh bình luận gốc", "Shows a sleek floating up/down pill in threads to jump between root comments.", "Hiện nút nổi lên/xuống để nhảy nhanh qua từng bình luận gốc.", true),
    QUICK_COPY_TEXT("rd_quick_copy_text", "rd_quick_copy_text_on", Section.UX, "One-Tap Clean Text Copy", "Sao chép nhanh chữ sạch", "Copies clean post titles, bodies, and comment text without share wrappers.", "Sao chép nhanh nội dung bài viết và bình luận sạch sẽ.", true),
    DOUBLE_TAP_UPVOTE("rd_double_tap_upvote", "rd_double_tap_upvote_on", Section.UX, "Double-Tap Card to Upvote", "Chạm 2 lần để Upvote", "Double-tap a post or comment card to trigger an instant upvote.", "Chạm đúp vào thẻ bài viết hoặc bình luận để Upvote nhanh.", false),
    VOLUME_KEY_NAV("rd_volume_key_nav", "rd_volume_key_nav_on", Section.UX, "Volume Key Post & Comment Stepper", "Dùng phím âm lượng cuộn bài", "Use Volume Up and Volume Down keys to step cleanly through feeds and threads.", "Dùng phím tăng/giảm âm lượng để cuộn từng bài hoặc bình luận.", false),
    FEED_AUTO_SCROLL("rd_feed_auto_scroll", "rd_feed_auto_scroll_on", Section.UX, "Hands-Free Feed Auto-Scroll", "Tự động cuộn bảng tin rảnh tay", "Adds a floating play/pause auto-scroll controller with adjustable speed.", "Thêm nút tự cuộn bảng tin rảnh tay với tốc độ tùy chỉnh.", false),
    POST_DETAIL_SWIPE_GUARD("rd_post_detail_swipe_guard", "rd_post_detail_swipe_guard_on", Section.UX, "Post Detail Swipe & Gesture Guard", "Chặn vuốt ngang nhầm trong bài viết", "Prevents accidental horizontal swipes away from post details and comments.", "Ngăn vuốt ngang nhầm làm thoát khỏi bài viết đang đọc.", false),
    FULLSCREEN_REPLY_COMPACT("rd_fullscreen_reply_compact", "rd_fullscreen_reply_compact_on", Section.UX, "Full-Screen Reply & Compact Headers", "Soạn thảo toàn màn hình & tiêu đề gọn", "Maximizes reply composer height and compacts top headers while scrolling.", "Tối ưu khung viết bình luận rộng rãi và thu gọn thanh tiêu đề.", false),
    HIDE_READ_POSTS("rd_hide_read_posts", "rd_hide_read_posts_on", Section.DECLUTTER, "Hide Already-Read Posts", "Ẩn bài viết đã đọc", "Filters out posts you have already opened or read from Home and Popular feeds.", "Ẩn các bài viết đã xem khỏi bảng tin để luôn thấy nội dung mới.", false),
    HIDE_CROSSPOSTS("rd_hide_crossposts", "rd_hide_crossposts_on", Section.DECLUTTER, "Hide Crosspost Cards", "Ẩn bài đăng chéo (Crosspost)", "Removes crossposted duplicate cards from your feeds.", "Ẩn các bài đăng chéo trùng lặp trên bảng tin.", false),
    HIDE_METRICS_AND_COUNTS("rd_hide_metrics_and_counts", "rd_hide_metrics_and_counts_on", Section.DECLUTTER, "Hide Scores, View & Share Counts", "Ẩn điểm Upvote, lượt xem & chia sẻ", "Hides post view counts, share counters, and upvote scores for calm reading.", "Ẩn số lượt xem, lượt chia sẻ và điểm bình chọn gây xao nhãng.", false),
    HIDE_FLAIRS_AND_BADGES("rd_hide_flairs_and_badges", "rd_hide_flairs_and_badges_on", Section.DECLUTTER, "Hide User Flairs & Community Badges", "Ẩn nhãn Flair & huy hiệu cộng đồng", "Cleans up noisy user flairs, achievement pills, and community badges.", "Dọn sạch các nhãn flair và huy hiệu rườm rà cạnh tên người dùng.", false),
    HIDE_HIGHLIGHTS_STREAMS("rd_hide_highlights_streams", "rd_hide_highlights_streams_on", Section.DECLUTTER, "Hide Highlights, Streams & Nag Banners", "Ẩn Highlights, Live & banner làm phiền", "Suppresses community highlights, live streams, suspension/mod banners, and popups.", "Ẩn ghim nổi bật, phát trực tiếp và các banner cảnh báo thừa.", true),
    CUSTOMIZE_BOTTOM_NAV("rd_customize_bottom_nav", "rd_customize_bottom_nav_on", Section.UX, "Bottom Navigation Tab Customizer", "Tùy chỉnh ẩn nút thanh điều hướng dưới", "Hides unwanted bottom bar tabs such as Answers, Games, Create, or Chat.", "Ẩn bớt các tab thừa ở thanh dưới như Answers, Games, Tạo bài, Chat.", false),
    PIN_BOTTOM_NAV_BAR("rd_pin_bottom_nav_bar", "rd_pin_bottom_nav_bar_on", Section.UX, "Pin Bottom Bar (Disable Auto-Hide)", "Ghim cố định thanh điều hướng dưới", "Keeps the bottom navigation bar pinned and visible while scrolling.", "Giữ thanh điều hướng dưới luôn hiển thị khi cuộn trang.", false),
    DISABLE_FEED_AUTO_REFRESH("rd_disable_feed_auto_refresh", "rd_disable_feed_auto_refresh_on", Section.UX, "Disable Feed Auto-Refresh & Keep Position", "Chặn tự làm mới & giữ vị trí cuộn", "Stops background Home feed auto-refresh and preserves your scroll position.", "Ngăn app tự tải lại bảng tin làm mất vị trí đang đọc.", true),
    LAUNCH_TAB_AND_R_ALL("rd_launch_tab_and_r_all", "rd_launch_tab_and_r_all_on", Section.UX, "Custom Launch Tab & r/all Shortcut", "Chọn tab khởi động & lối tắt r/all", "Sets your preferred startup tab and restores r/all and Custom Feeds shortcuts.", "Chọn tab mở đầu mặc định và khôi phục lối tắt r/all.", false),
    HIDE_SEARCH_ASK_CLUTTER("rd_hide_search_ask_clutter", "rd_hide_search_ask_clutter_on", Section.DECLUTTER, "Hide Search Ask AI & Suggestion Shelves", "Ẩn nút Ask AI & gợi ý tìm kiếm", "Removes Ask AI buttons, Answers previews, and People also search for shelves.", "Xóa nút Ask AI và các kệ gợi ý thừa trong thanh tìm kiếm.", true),
    MEDIA_VIEWER_BLACK_LOCK("rd_media_viewer_black_lock", "rd_media_viewer_black_lock_on", Section.UX, "Pure Black Media Viewer & Subreddit Lock", "Nền đen trình xem ảnh & khóa Subreddit", "Uses a pure #000000 media viewer canvas and keeps swipes within the subreddit.", "Ép nền đen thuần khi xem ảnh/video và không vuốt sang cộng đồng lạ.", true),
    GALLERY_AND_REDGIFS_SAVER("rd_gallery_and_redgifs_saver", "rd_gallery_and_redgifs_saver_on", Section.UX, "Batch Gallery & Redgifs Audio Saver", "Tải trọn bộ ảnh Gallery & Redgifs có tiếng", "Downloads all original images from a gallery in one tap and keeps Redgifs audio.", "Tải hàng loạt ảnh gốc từ album và giữ âm thanh video Redgifs.", true),
    FEED_MEDIA_SIZE_CONTROL("rd_feed_media_size_control", "rd_feed_media_size_control_on", Section.UX, "Feed Media Max-Height & Rounded Cards", "Giới hạn chiều cao ảnh & bo góc thẻ", "Caps tall feed media height and applies clean rounded card styling.", "Giới hạn chiều cao ảnh quá dài trên bảng tin và bo góc thẻ gọn gàng.", false),
    DISABLE_VIDEO_AUTOPLAY("rd_disable_video_autoplay", "rd_disable_video_autoplay_on", Section.UX, "Disable Feed Video Autoplay", "Tắt tự động phát video bảng tin", "Prevents feed videos from auto-playing until you tap them.", "Chặn video tự phát trên bảng tin để tiết kiệm pin và dung lượng.", false),
    SKIP_MATURE_GATE("rd_skip_mature_gate", "rd_skip_mature_gate_on", Section.PRIVACY, "Skip Mature & 18+ Confirmation Dialogs", "Bỏ qua hộp thoại xác nhận 18+", "Automatically dismisses repetitive mature-content confirmation popups.", "Tự động bỏ qua các bảng hỏi xác nhận nội dung 18+ lặp lại.", true),
    STRICT_NSFW_BLOCKER("rd_strict_nsfw_blocker", "rd_strict_nsfw_blocker_on", Section.PRIVACY, "Strict NSFW Content Blocker", "Chặn tuyệt đối nội dung NSFW / 18+", "Completely filters out all 18+/NSFW posts from feeds and search results.", "Ẩn hoàn toàn mọi bài viết gắn nhãn 18+/NSFW khỏi bảng tin.", false),
    AUTO_TRANSLATE_CONTENT("rd_auto_translate_content", "rd_auto_translate_content_on", Section.UX, "Inline Post & Comment Translator", "Dịch nhanh bài viết & bình luận", "Provides one-tap inline translation for foreign-language posts and comments.", "Hỗ trợ dịch nhanh tiêu đề, nội dung bài viết và bình luận.", true),
    RECOVER_DELETED_CONTENT("rd_recover_deleted_content", "rd_recover_deleted_content_on", Section.UX, "Deleted & Removed Content Vault", "Khôi phục bài viết & bình luận đã xóa", "Caches viewed comments locally and recovers [deleted]/[removed] text when available.", "Lưu đệm cục bộ và hỗ trợ xem lại bình luận vừa bị xóa.", true),
    SHOW_FEED_SELFTEXT_FLAIRS("rd_show_feed_selftext_flairs", "rd_show_feed_selftext_flairs_on", Section.UX, "Show Post Body & Flairs in Home Feed", "Hiện trước nội dung chữ & Flair ở bảng tin", "Shows post selftext snippets and link flairs directly in compact feed cards.", "Hiển thị thêm đoạn trích nội dung và nhãn flair ngay ngoài bảng tin.", false),
    USER_INSIGHTS_PILLS("rd_user_insights_pills", "rd_user_insights_pills_on", Section.PRIVACY, "Comment Author User Insights Pills", "Hiện huy hiệu thông tin tác giả bình luận", "Displays local user tags and account-insight pills beside comment authors.", "Hiển thị thẻ ghi chú cá nhân và thông tin nhanh cạnh tên người bình luận.", true),
    SEARCH_HIDDEN_PROFILES("rd_search_hidden_profiles", "rd_search_hidden_profiles_on", Section.PRIVACY, "Hidden Profile Search & Switcher Stealth", "Tìm hồ sơ ẩn & chuyển tài khoản riêng tư", "Enables searching hidden/curated profiles and adds private account-switcher mode.", "Hỗ trợ tìm kiếm hồ sơ bị ẩn và bật nhanh chế độ riêng tư khi đổi nick.", true),
    FINER_TEXT_AND_FONT("rd_finer_text_and_font", "rd_finer_text_and_font_on", Section.UX, "Finer Text Size & System Font Override", "Chỉnh cỡ chữ chi tiết & ép font hệ thống", "Lets you fine-tune text scale (75%-140%) and force the system typeface.", "Tùy chỉnh tỷ lệ cỡ chữ mịn (75%-140%) và dùng font chữ hệ thống.", false),
    TRANSPARENT_BARS_IMMERSIVE("rd_transparent_bars_immersive", "rd_transparent_bars_immersive_on", Section.UX, "Transparent System Bars & Immersive Mode", "Thanh trạng thái trong suốt & toàn màn hình", "Makes status and navigation bars see-through with optional immersive reading mode.", "Làm trong suốt thanh trạng thái/điều hướng và hỗ trợ chế độ toàn màn hình.", false),
    TABLET_GRID_SIDE_PANEL("rd_tablet_grid_side_panel", "rd_tablet_grid_side_panel_on", Section.UX, "Tablet Multi-Column & Side Panel", "Bố cục nhiều cột & khung phụ Tablet", "Optimizes feed card width and side-panel density on large screens.", "Tối ưu chia cột và khung đọc song song trên màn hình lớn/tablet.", false),
    NETWORK_PROXY_AND_QUIC("rd_network_proxy_and_quic", "rd_network_proxy_and_quic_on", Section.SETUP, "Custom Proxy, API Reroute & QUIC Control", "Proxy tùy chỉnh, đổi API & tắt QUIC", "Routes requests through a custom HTTP/SOCKS proxy or API host and controls QUIC.", "Cấu hình Proxy riêng, chuyển hướng API và kiểm soát giao thức QUIC.", false),
    NOTIFICATION_PHONELINK_FIX("rd_notification_phonelink_fix", "rd_notification_phonelink_fix_on", Section.SETUP, "High-Importance Notifications & Phone Link Fix", "Ưu tiên thông báo cao & sửa lỗi Phone Link", "Upgrades notification channels to high importance for reliable Phone Link delivery.", "Nâng mức ưu tiên kênh thông báo giúp hiển thị ổn định trên Phone Link.", true),
    DEBUG_FLAGS_CRASH_LOG("rd_debug_flags_crash_log", "rd_debug_flags_crash_log_on", Section.SETUP, "Employee Debug Flags & Crash Log Vault", "Mở cờ Debug nội bộ & nhật ký lỗi", "Unlocks Reddit's internal Debug menu and records redacted local crash diagnostics.", "Mở khóa menu Debug nội bộ và lưu nhật ký lỗi ẩn danh ngoại tuyến.", true);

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

    RedditPatchFeature(String id, String prefKey, Section section,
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
