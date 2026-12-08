// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookPatchFeature.java
// Java / Android API 26+ / Canonical 52-Feature Zero-Stub Registry for Facebook X0R (100% Non-Root, 589.0.0.103.55)

package app.zaxor.extension.facebook;

public enum FacebookPatchFeature {

    // 1. Ads & Commercial Blockers (7)
    HIDE_SPONSORED_POSTS("hide_sponsored_posts", Section.ADS, true, false,
            "Ẩn bài viết được tài trợ (Feed)", "Hide sponsored posts (Feed)",
            "Lọc bài Sponsored, Promotion và FBMultiAds ngay tại phễu GraphQLFeedUnitEdge không để lại khoảng trống.",
            "Filters Sponsored, Promotion, and FBMultiAds edges at GraphQLFeedUnitEdge with zero blank gaps."),
    HIDE_SPONSORED_STORIES("hide_sponsored_stories", Section.ADS, true, false,
            "Ẩn quảng cáo trong Tin (Stories)", "Hide sponsored stories",
            "Gỡ bỏ thẻ quảng cáo tài trợ trên cả 4 nguồn chèn tin trong trình xem Stories.",
            "Removes sponsored ad cards across all 4 verified bucket insertion sources in the story viewer."),
    BLOCK_AD_PREFETCH("block_ad_prefetch", Section.ADS, true, false,
            "Chặn tải ngầm quảng cáo & ML Ranker", "Block background ad prefetch & ML ranker",
            "Dừng 7 tác vụ WorkManager tải sẵn quảng cáo và bộ xếp hạng quảng cáo chạy ngầm để tiết kiệm pin.",
            "Stops 7 background WorkManager ad-prefetch & ML ad-ranking jobs to save battery and data."),
    DISABLE_AUDIENCE_NETWORK("disable_audience_network", Section.ADS, true, true,
            "Vô hiệu hóa Facebook Audience Network", "Disable Audience Network",
            "Tắt toàn bộ 5 thành phần Audience Network trong manifest và chặn Startup bật lại để không phát quảng cáo sang ứng dụng khác (vá tĩnh).",
            "Disables all 5 Audience Network manifest components and blocks startup re-enabling so Facebook stops serving ads inside other apps (build-time)."),
    BLOCK_INSTANT_GAMES_ADS("block_instant_games_ads", Section.ADS, true, false,
            "Chặn quảng cáo trong Instant Games", "Block Instant Games ads",
            "Ngắt các yêu cầu quảng cáo xen kẽ và biểu ngữ trong cầu nối Quicksilver của Instant Games.",
            "Rejects interstitial and banner ad requests inside Facebook Instant Games' Quicksilver bridge."),
    HIDE_SPONSORED_PROFILE_POSTS("hide_sponsored_profile_posts", Section.ADS, true, false,
            "Ẩn bài quảng cáo trên Trang cá nhân & Fanpage", "Hide sponsored profile posts",
            "Lọc sạch bài được tài trợ xen giữa dòng thời gian trang cá nhân và Fanpage mà không để lại khoảng trống.",
            "Filters sponsored timeline stories rendered on profiles and Pages without leaving blank gaps."),
    BLOCK_PROMO_NOTIFICATIONS("block_promo_notifications", Section.ADS, false, false,
            "Chặn thông báo quảng bá & gợi ý rác", "Block promotional notifications",
            "Chặn các thông báo rác như video thịnh hành, kỷ niệm, PYMK, gợi ý sự kiện mà giữ nguyên tin nhắn, bình luận và cảnh báo đăng nhập.",
            "Blocks noisy promo notifications (trending videos, memories, PYMK, highlights, registration nags) while preserving messages, comments, and login alerts."),

    // 2. Feed, Reels & AI Clean-Up (13)
    HIDE_SUGGESTED_POSTS("hide_suggested_posts", Section.FEED_AI, true, false,
            "Ẩn bài gợi ý, Nhóm gợi ý & PYMK", "Hide suggested, Groups & PYMK units",
            "Lọc bài 'Gợi ý cho bạn', Gợi ý kết bạn (PYMK), Nhóm gợi ý và thẻ Quick Promotion trên bảng tin.",
            "Filters 'Suggested for you', People You May Know, Suggested Groups, and Quick Promotion feed units."),
    HIDE_FEED_REELS("hide_feed_reels", Section.FEED_AI, true, false,
            "Ẩn dải Reels chen giữa bảng tin", "Hide Reels in news feed",
            "Ẩn các cụm video ngắn Reels/Shorts chen vào giữa bài viết của bạn bè trên Trang chủ.",
            "Removes inline Reels/Shorts shelves inserted between regular news feed posts."),
    HIDE_META_AI("hide_meta_ai", Section.FEED_AI, true, false,
            "Ẩn thẻ Meta AI trên bảng tin", "Hide Meta AI feed units",
            "Ẩn thẻ gợi ý Meta AI (XFBFBImplicitMetaAIFeedUnit) và khối GenAI trên bảng tin.",
            "Hides Meta AI feed cards (XFBFBImplicitMetaAIFeedUnit) and GenAI prompts in the News Feed."),
    HIDE_STORIES_TRAY("hide_stories_tray", Section.FEED_AI, false, false,
            "Ẩn thanh Tin (Stories) & Khám phá trên Feed", "Hide Stories tray & Discover units",
            "Ẩn khay StoriesTrayFeedUnit và DiscoverFeedUnit trên bảng tin cho giao diện tối giản.",
            "Hides StoriesTrayFeedUnit and DiscoverFeedUnit rows on Home for a minimal feed."),
    HIDE_MEMORIES_CARDS("hide_memories_cards", Section.FEED_AI, false, false,
            "Ẩn thẻ Kỷ niệm (On This Day)", "Hide Memories & Throwback cards",
            "Ẩn các thẻ kỷ niệm Throwback và chúc mừng bạn bè xen giữa bài viết trên bảng tin.",
            "Hides Throwback Memories and anniversary cards inserted between posts."),
    BLOCK_RETURN_REFRESH("block_return_refresh", Section.FEED_AI, true, false,
            "Chặn tự tải lại bảng tin khi quay lại app", "Block background-return feed refresh",
            "Giữ nguyên vị trí bài đang đọc khi rời ứng dụng rồi quay lại thay vì tự cuộn lên đầu.",
            "Preserves your feed scroll position when returning from background instead of auto-refreshing."),
    HIDE_POSTS_BY_KEYWORDS("hide_posts_by_keywords", Section.FEED_AI, false, false,
            "Ẩn bài viết chứa từ khóa tùy chọn", "Hide posts by custom keywords",
            "Tự động ẩn bài viết chứa từ khóa rác/spoiler cấu hình trực tiếp trong Aurora Hub.",
            "Automatically hides feed units matching custom muted keywords configured live in Aurora Hub."),
    FOLLOWING_FEED_HOME("following_feed_home", Section.FEED_AI, false, false,
            "Trang chủ chỉ hiện bài Đang theo dõi mới nhất", "Following feed on Home",
            "Chuyển bảng tin Trang chủ sang nguồn Đang theo dõi theo thời gian mới nhất thay vì thuật toán xếp hạng.",
            "Switches Home feed requests from ranked top_stories to chronological most_recent posts from people, groups, and Pages you follow."),
    HIDE_SEEN_POSTS("hide_seen_posts", Section.FEED_AI, false, false,
            "Ẩn bài viết đã lướt qua (trong phiên)", "Hide seen posts",
            "Ghi nhớ trong RAM (tối đa 4.096 bài/phiên) mã cache bài đã lướt qua để tránh lặp lại khi tải lại bảng tin (không lưu đĩa, không gửi ra ngoài).",
            "Remembers scrolled-past feed cache IDs in bounded session memory (up to 4,096 items) so already-seen posts stay out of reloads."),
    KEEP_POST_DATES("keep_post_dates", Section.FEED_AI, true, false,
            "Luôn giữ ngày đăng dưới tên tác giả", "Keep post dates",
            "Tắt thử nghiệm xoay dòng phụ dưới tên tác giả để ngày đăng bài luôn hiển thị rõ ràng, không bị trắng dòng.",
            "Disables Facebook's rotating post-subtitle experiment so post timestamps stay visible instead of going blank."),
    HIDE_META_AI_COMMENT_SUMMARIES("hide_meta_ai_comment_summaries", Section.FEED_AI, true, false,
            "Ẩn bản tóm tắt bình luận của Meta AI", "Hide Meta AI comment summaries",
            "Gỡ bỏ khối tóm tắt bình luận do Meta AI tạo ở đầu hộp bình luận và ngay dưới bài viết.",
            "Removes Meta AI comment summaries from the top of comment sheets and below feed posts."),
    HIDE_CARRIER_BANNERS("hide_carrier_banners", Section.FEED_AI, false, false,
            "Ẩn thanh dữ liệu nhà mạng (Facebook Flex)", "Hide carrier data banners",
            "Ẩn dải băng chế độ Data/Free của nhà mạng ở đầu bảng tin để trả lại không gian đọc bài.",
            "Hides Facebook Flex carrier Data mode and Free mode banners at the top of the feed."),
    HIDE_REEL_INTEREST_PROMPTS("hide_reel_interest_prompts", Section.FEED_AI, true, false,
            "Ẩn câu hỏi khảo sát 'Quan tâm Reel này?'", "Hide reel interest prompts",
            "Gỡ bỏ câu hỏi 'Bạn có quan tâm đến thước phim này không?' xen giữa khi đang xem Reels.",
            "Removes 'Are you interested in this reel?' overlay prompts interrupting Reels playback."),

    // 3. Privacy & Anti-Tracking (12)
    BLOCK_AD_TELEMETRY("block_ad_telemetry", Section.PRIVACY, true, false,
            "Chặn Telemetry quảng cáo & Advertising ID", "Block ad telemetry & Advertising ID",
            "Chặn 6 tác vụ theo dõi quảng cáo/PrivacySandbox, chặn gửi AD_ID và trả hàng rỗng cho AttributionIdProvider.",
            "Blocks 6 ad-telemetry/PrivacySandbox jobs, stops AD_ID senders, and returns a null row from AttributionIdProvider."),
    BLOCK_SCREENSHOT_DETECTION("block_screenshot_detection", Section.PRIVACY, true, false,
            "Chặn phát hiện chụp & quay màn hình", "Block screenshot & recording detection",
            "Chặn ScreenshotContentObserver và các callback phát hiện chụp/quay màn hình Android 14/15 toàn ứng dụng.",
            "Blocks ScreenshotContentObserver and Android 14/15 screen-capture/recording callbacks app-wide."),
    SANITIZE_SHARING_LINKS("sanitize_sharing_links", Section.PRIVACY, true, false,
            "Làm sạch link chia sẻ (gỡ mibextid/sfnsn/fbclid)", "Sanitize shared links (strip tracking)",
            "Gỡ bỏ mibextid, extid, sfnsn, fbclid, utm_* và giải bọc l.facebook.com/l.php trên link sao chép/chia sẻ.",
            "Strips mibextid, extid, sfnsn, fbclid, utm_* and unwraps l.facebook.com/l.php on copied/shared links."),
    OPEN_LINKS_EXTERNALLY("open_links_externally", Section.PRIVACY, true, false,
            "Mở link web bằng trình duyệt ngoài", "Open web links in external browser",
            "Chuyển hướng link từ BrowserLite sang trình duyệt mặc định kèm làm sạch mã theo dõi (tôn trọng khóa ứng dụng).",
            "Redirects BrowserLite web URLs to Android's default browser with tracking stripped (App Lock safe)."),
    ALLOW_SCREENSHOTS("allow_screenshots", Section.PRIVACY, false, false,
            "Cho phép chụp màn hình ở trang bị khóa", "Allow screenshots on restricted screens",
            "Gỡ FLAG_SECURE do Facebook tự đặt mà không bao giờ ghi đè Lá chắn Đa nhiệm X0R của bạn.",
            "Clears Facebook-imposed FLAG_SECURE blocks without ever overriding your own X0R Recents Shield."),
    HIDE_CHAT_READ_RECEIPTS("hide_chat_read_receipts", Section.PRIVACY, false, false,
            "Ẩn trạng thái 'Đã xem' trong Chat Facebook", "Hide read receipts (FB Chats)",
            "Ngăn hộp thư tích hợp trong Facebook gửi biên nhận đã đọc tin nhắn để bạn đọc thoải mái rồi trả lời sau.",
            "Holds back Mailbox read-receipt dispatches in chats opened inside Facebook so senders don't see you read them."),
    HIDE_TYPING_INDICATOR("hide_typing_indicator", Section.PRIVACY, false, false,
            "Ẩn trạng thái 'Đang nhập' (Chat & Bình luận)", "Hide typing indicator (FB Chats & Comments)",
            "Chặn phát tín hiệu đang soạn tin trong khung chat tích hợp và khi đang viết bình luận.",
            "Stops outbound typing indicators in Facebook's built-in chats and comment composers."),
    DONT_SAVE_SEARCH_HISTORY("dont_save_search_history", Section.PRIVACY, false, false,
            "Không lưu lịch sử tìm kiếm & lượt ghé trang", "Don't save search history",
            "Ngăn Facebook lưu từ khóa vừa tìm vào lịch sử gần đây và chặn sự kiện ghi nhận trang đã ghé thăm.",
            "Prevents searched queries from saving to Recent search history and blocks profile-visit history events."),
    DONT_SEND_REEL_WATCH_HISTORY("dont_send_reel_watch_history", Section.PRIVACY, false, false,
            "Không gửi lịch sử & thời lượng xem Reels/Video", "Don't send reel watch history",
            "Chặn gửi danh sách Reels đã xem, vị trí dừng video và thời lượng xem về nhật ký hoạt động.",
            "Withholds FbShortsSeenStateMutation, watched-position mutations, view-time logs, and playback-history events."),
    SKIP_LOCATION_PROMPTS("skip_location_prompts", Section.PRIVACY, true, false,
            "Bỏ qua màn hình đòi bật Dịch vụ vị trí", "Skip location prompts",
            "Tự động chặn trang quảng bá 'Cho phép Facebook truy cập vị trí' hiện ra sau khi đăng nhập.",
            "Suppresses Facebook's recurring Location Services opt-in interstitial page while keeping manual permissions working."),
    VIEW_STORIES_ANONYMOUSLY("view_stories_anonymously", Section.PRIVACY, false, false,
            "Xem Tin (Stories) ẩn danh", "View stories anonymously",
            "Ngăn Facebook gửi yêu cầu DirectSeenMutation khi bạn xem Tin để tên bạn không xuất hiện trong danh sách người xem.",
            "Withholds DirectSeenMutation story-seen beacons so you stay off story viewer lists."),
    ORIGINAL_CHAT_MEDIA("original_chat_media", Section.PRIVACY, false, false,
            "Gửi ảnh & video chất lượng gốc trong Chat FB", "Send chat photos & videos at original quality",
            "Bỏ nén giảm chất lượng ảnh JPEG (giữ nguyên dữ liệu EXIF gốc của tệp) và giữ nguyên video dưới 25MB không mã hóa lại trong khung chat Facebook.",
            "Sends original JPEG bytes (preserving original file EXIF metadata) and skips lossy re-encoding for videos under 25 MB in Facebook chats."),

    // 4. Display, Media & Navigation (10)
    DISABLE_HDR_BRIGHTNESS("disable_hdr_brightness", Section.MEDIA_NAV, true, false,
            "Tắt chói mắt HDR trên video & Reels", "Turn off blinding HDR brightness",
            "Chặn Facebook tự nâng dải màu HDR và kích sáng đột biến trên màn hình khi lướt video.",
            "Clamps Window HDR color mode & HDR headroom boosts so HDR videos never blind you."),
    LIQUID_GLASS_TAB_BAR("liquid_glass_tab_bar", Section.MEDIA_NAV, false, false,
            "Thanh điều hướng Kính Lỏng (Liquid Glass)", "Liquid glass floating tab bar",
            "Tạo hiệu ứng thanh điều hướng kính mờ nổi bo tròn sang trọng trên FbMainTabActivity.",
            "Styles the FbMainTabActivity navigation bar as a floating frosted liquid-glass capsule."),
    UPLOAD_STORIES_HD("upload_stories_hd", Section.MEDIA_NAV, false, false,
            "Đăng video lên Tin (Stories) chuẩn HD", "Upload Stories in HD",
            "Yêu cầu máy chủ Facebook tải lên video Story ở mức chất lượng cao (high) thay vì nén tiêu chuẩn.",
            "Requests high upload quality instead of standard compression when publishing video Stories."),
    LONGER_STORY_MUSIC("longer_story_music", Section.MEDIA_NAV, false, false,
            "Nhạc nền trên Tin ảnh dài gấp đôi (30 giây)", "Longer music on photo stories",
            "Mở rộng giới hạn đoạn nhạc gắn vào Tin ảnh từ 15 giây lên 30 giây.",
            "Raises photo-story background music clip duration from 15 seconds to 30 seconds."),
    SAVE_FILES_TO_DOWNLOADS("save_files_to_downloads", Section.MEDIA_NAV, true, false,
            "Lưu tệp PDF & tài liệu thẳng vào Downloads", "Save files to Downloads",
            "Đưa các tệp PDF, tài liệu tải từ bài viết vào thư mục Downloads công khai thay vì bộ đệm ẩn.",
            "Routes post file attachments downloaded via DownloadManager directly into the public Downloads folder."),
    TAG_SUGGESTIONS_ONLY_AT("tag_suggestions_only_at", Section.MEDIA_NAV, false, false,
            "Chỉ gợi ý gắn thẻ bạn bè khi gõ @", "Tag suggestions only after @",
            "Tắt cửa sổ gợi ý tên người nhảy lên liên tục khi bạn đang gõ từ thông thường trong bài viết hoặc bình luận.",
            "Disables implicit mention popups on ordinary words while keeping @-triggered mentions intact."),
    HIDE_REELS_TAB_DOT("hide_reels_tab_dot", Section.MEDIA_NAV, true, false,
            "Ẩn chấm đỏ & bộ đếm trên thẻ Reels/Video", "Hide the Reels tab dot",
            "Xóa chấm thông báo và số lượng video mới trên thẻ Reels/Video để đỡ gây phân tâm.",
            "Clears the red badge dot and unseen count on the Reels/Video navigation tab."),
    HIDE_TAB_BADGES("hide_tab_badges", Section.MEDIA_NAV, false, false,
            "Ẩn toàn bộ chấm đỏ thanh thẻ & số biểu tượng", "Hide tab badges & app icon count",
            "Xóa chấm đỏ đếm trên các thẻ điều hướng, bộ chuyển tài khoản và số đếm trên biểu tượng màn hình chính.",
            "Clears notification dots across navigation tabs, account switcher, and launcher app icon badges."),
    SELLER_VIEW_PROFILE("seller_view_profile", Section.MEDIA_NAV, true, false,
            "Hiện nút Xem trang cá nhân người bán Marketplace", "Show View profile on Marketplace sellers",
            "Bật lại nút Xem trang cá nhân trên trang người bán Marketplace để kiểm tra độ uy tín dễ dàng.",
            "Restores the View profile button on Marketplace seller pages via MobileConfigNativeModule."),
    HIDE_GET_MESSENGER_CARD("hide_get_messenger_card", Section.MEDIA_NAV, true, false,
            "Ẩn thẻ quảng cáo 'Tải ứng dụng Messenger'", "Hide the Get Messenger card",
            "Gỡ bỏ biểu ngữ 'Tải ứng dụng Messenger' ở đầu hộp thư tích hợp khi đã có Messenger trên máy.",
            "Hides the 'Get the Messenger app' top banner inside Facebook's built-in Chats inbox."),

    // 5. System, Security & Coexistence (10)
    AMOLED_DARK_THEME("amoled_dark_theme", Section.SYSTEM, true, true,
            "Giao diện AMOLED Đen Tuyền (#000000)", "AMOLED pure black dark theme",
            "Chuyển các nền tối xám của Facebook trong resources sang đen thuần #000000 tiết kiệm pin OLED (vá tĩnh).",
            "Converts Facebook dark gray surfaces in resources to pure #000000 OLED black (build-time)."),
    OLED_DIMMER_120HZ("oled_dimmer_120hz", Section.SYSTEM, true, false,
            "Lọc dịu mắt OLED & Tần số quét 120Hz", "OLED night dimmer & 120Hz refresh",
            "Lớp phủ dịu mắt tùy chỉnh độ đậm/ấm/tự bật đêm (không cần quyền overlay) + ưu tiên 120Hz mượt mà.",
            "In-window warm/dim OLED comfort filter (intensity/warm/auto-night, zero overlay perm) + 120Hz refresh."),
    BIOMETRIC_APP_LOCK("biometric_app_lock", Section.SYSTEM, false, false,
            "Khóa vân tay, Mã PIN & Lá chắn Đa nhiệm", "Biometric/PIN lock & Recents shield",
            "Bảo vệ Facebook bằng BIOMETRIC_STRONG + PIN PBKDF2-100k, khóa chống chỉnh giờ & FLAG_SECURE che Đa nhiệm.",
            "Locks Facebook with BIOMETRIC_STRONG + PBKDF2-100k PIN, tamper-proof lockout, and FLAG_SECURE shield."),
    FLOATING_PILL_BACK_GUARD("floating_pill_back_guard", Section.SYSTEM, true, false,
            "Nút nổi nhanh X0R & Nhấn Back 2 lần thoát", "Floating X0R pill & double-back guard",
            "Nút nổi 'X0R' kéo thả mở nhanh Aurora Hub và xác nhận 2 lần nút Back ngay tại màn hình chính.",
            "Draggable frosted 'X0R' quick-access pill plus root-screen double-Back exit guard on FbMainTabActivity."),
    TURN_OFF_HAPTICS("turn_off_haptics", Section.SYSTEM, false, false,
            "Tắt rung phản hồi khi chạm & lướt", "Turn off haptics",
            "Tắt các rung nhẹ khó chịu của Facebook khi nhấn thích, kéo hoặc vuốt mà giữ nguyên rung bàn phím và thông báo.",
            "Silences Facebook's in-app tap and gesture haptic feedback while keeping keyboard and notification vibrations."),
    USE_SYSTEM_EMOJI("use_system_emoji", Section.SYSTEM, false, false,
            "Dùng bộ biểu tượng cảm xúc (Emoji) hệ thống", "Use the phone's emoji",
            "Hiển thị emoji trong bài viết, bình luận và chat bằng bộ emoji gốc của điện thoại thay cho bộ của Meta (cần khởi động lại).",
            "Draws emoji across posts, comments, and chats using your device's native system emoji font instead of Meta's."),
    STOP_UPDATE_PROMPTS("stop_update_prompts", Section.SYSTEM, true, false,
            "Chặn hộp thoại nhắc cập nhật Facebook", "Stop update prompts",
            "Chặn các thông báo và lời nhắc cập nhật từ Meta App Manager vốn không thể cài đè lên bản đã vá.",
            "Suppresses Meta App Manager update prompts, force-sync pushes, and old-version chat banners."),
    DISABLE_PLAY_STORE_UPDATES("disable_play_store_updates", Section.SYSTEM, false, true,
            "Chặn CH Play tự cập nhật đè bản vá", "Disable Play Store updates",
            "Nâng mã phiên bản gói lên mức tối đa để CH Play không đề nghị ghi đè bản Facebook X0R (vá tĩnh).",
            "Raises manifest versionCode to Int.MAX_VALUE while returning the real versionCode internally so Google Play skips updates (build-time)."),
    COEXIST_META_RESTORE_TRUST("coexist_meta_restore_trust", Section.SYSTEM, true, true,
            "Cài chung hệ sinh thái Meta & Sửa chữ ký", "Coexist with Meta apps & restore trust",
            "Đổi quyền FB_APP_COMMUNICATION/ACCESS cài cùng Messenger/Lite, khôi phục tự tin cậy ký lại & hỗ trợ x86 (vá tĩnh).",
            "Renames shared Meta permissions for Messenger/Lite coexistence, restores self-trust & fixes x86 start (build-time)."),
    CHANGE_PACKAGE_NAME("change_package_name", Section.SYSTEM, false, true,
            "Cài song song Facebook gốc (Clone)", "Install beside stock Facebook (Clone)",
            "Đổi gói thành com.facebook.katana.x0r, 5 quyền & 31 authority để cài cùng Facebook hệ thống sẵn trên máy (vá tĩnh).",
            "Renames package to com.facebook.katana.x0r, 5 permissions & 31 authorities to coexist with stock Facebook (build-time).");

    public enum Section {
        ADS("Chặn Quảng Cáo & Thương Mại", "Ads & Commercial Blockers"),
        FEED_AI("Bảng Tin, Reels & Meta AI", "Feed, Reels & AI Clean-Up"),
        PRIVACY("Quyền Riêng Tư & Chống Theo Dõi", "Privacy & Anti-Tracking"),
        MEDIA_NAV("Hiển Thị Video & Điều Hướng", "Display, Media & Navigation"),
        SYSTEM("Hệ Thống, Bảo Mật & Đồng Tồn Tại", "System, Security & Coexistence");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
        }

        public String title(boolean vi) {
            return vi ? titleVi : titleEn;
        }
    }

    public final String id;
    public final Section section;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    FacebookPatchFeature(String id, Section section, boolean defaultEnabled, boolean buildTimeOnly,
                         String titleVi, String titleEn, String descVi, String descEn) {
        this.id = id;
        this.section = section;
        this.defaultEnabled = defaultEnabled;
        this.buildTimeOnly = buildTimeOnly;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public String title(boolean vi) {
        return vi ? titleVi : titleEn;
    }

    public String description(boolean vi) {
        return vi ? descVi : descEn;
    }

    public static FacebookPatchFeature fromId(String id) {
        if (id == null) return null;
        for (FacebookPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
