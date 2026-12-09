package app.zaxor.extension.messenger;

/**
 * Canonical Messenger X0R feature catalog (162 features + Settings menu = 163 modular patches),
 * synced 1:1 with Kotlin {@code MessengerFeatureId}.
 *
 * <p>Every feature carries polished 100% Vietnamese ({@code titleVi}/{@code descVi}) and
 * 100% English ({@code titleEn}/{@code descEn}) copy.
 */
public enum MessengerPatchFeature {
    // ── Setup, Coexistence & System (9) ─────────────────────────────────────
    INSTALL_BESIDE_META_APPS(
            "install_beside_meta_apps", null, true, Section.SETUP, true,
            "Cài song song với ứng dụng Meta", "Install beside Meta apps",
            "Đổi tên quyền chữ ký trùng lặp để cài mượt cùng Facebook và Instagram.",
            "Namespaces shared signature permissions so Messenger installs alongside Facebook/Instagram."
    ),
    RESTORE_TRUST(
            "restore_trust", null, true, Section.SETUP, true,
            "Khôi phục tin cậy bản ký lại", "Restore screens on re-signed builds",
            "Sửa lỗi màn hình trắng, thông báo đẩy FBNS và mở liên kết Threads/Instagram trên bản APK đã ký lại.",
            "Fixes blank internal screens, FBNS push checks, and patched Threads/Instagram hand-offs."
    ),
    SKIP_PASSKEY_LOGIN(
            "skip_passkey_login", "msg_skip_passkey_login", false, Section.SETUP, false,
            "Bỏ qua đăng nhập Passkey", "Skip passkey sign-in",
            "Tắt lời nhắc Passkey khi đăng nhập để tránh vòng lặp xác thực trên bản APK ký lại, chuyển sang duyệt thiết bị hoặc mật khẩu.",
            "Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval."
    ),
    KEEP_CHAT_POPUPS(
            "keep_chat_popups", "msg_keep_chat_popups", true, Section.SETUP, false,
            "Giữ thông báo bật lên của đoạn chat", "Keep chat pop-ups",
            "Ngăn Messenger tự hạ mức ưu tiên kênh thông báo tin nhắn xuống im lặng và tự nâng lại nếu chưa bị chỉnh thủ công.",
            "Prevents Messenger from demoting the chat notification channel importance and restores pop-ups automatically."
    ),
    CLONE_COMPAT(
            "clone_compat", null, true, Section.SETUP, true,
            "Giữ bản sao đổi tên gói chạy ổn định", "Keep a renamed copy working",
            "Sửa đường dẫn bộ nhớ sao lưu mã hóa, tệp đính kèm TAM và nhà cung cấp đẩy để bản sao đổi gói ứng dụng không bị treo.",
            "Fixes encrypted backup prefs, TAM attachment checks, and push dedup URIs so renamed/cloned Messenger packages run properly."
    ),
    CLONE_INSTALL(
            "clone_install", null, false, Section.SETUP, true,
            "Nhân bản cài dưới tên gói khác", "Clone install under another package name",
            "Cài bản Messenger thứ hai song song với bản gốc dưới tên gói riêng và tên ứng dụng riêng.",
            "Installs a second copy of Messenger beside the original under a separate package name and app label."
    ),
    GMSCORE_SUPPORT(
            "gmscore_support", null, false, Section.SETUP, true,
            "Hỗ trợ thông báo đẩy qua GmsCore (microG)", "GmsCore support (microG)",
            "Chuyển hướng dịch vụ đẩy và đăng nhập của Messenger qua microG / GmsCore thay cho Google Play Services.",
            "Routes Messenger push notifications and Play Services checks through microG / GmsCore instead of Google Play Services."
    ),
    SPOOF_INSTALL_SOURCE(
            "spoof_install_source", null, false, Section.SETUP, true,
            "Giả lập nguồn cài đặt Google Play", "Spoof install source",
            "Báo nguồn cài đặt là cửa hàng Google Play để tránh cảnh báo hoặc khóa tính năng do cài tệp APK ngoài.",
            "Reports the installer package as Google Play Store to prevent sideloading restrictions."
    ),
    ANDROID_AUTO_MESSAGES(
            "android_auto_messages", "msg_android_auto_messages", true, Section.SETUP, false,
            "Đọc & trả lời tin nhắn qua Android Auto", "Android Auto messages",
            "Bật mở rộng thông báo cho Android Auto để đọc to tin nhắn Messenger và trả lời bằng giọng nói trên xe.",
            "Enables Android Auto notification extensions with mark-as-read actions so Android Auto reads and replies to Messenger chats."
    ),
    OPEN_SETTINGS_FROM_MENU(
            "open_settings_from_menu", "msg_open_settings_from_menu", true, Section.SETUP, false,
            "Mở cài đặt từ Menu & nhấn giữ biểu trưng", "Open settings from menu & logo long-press",
            "Thêm lối vào Messenger X0R vào mục Menu và cho phép nhấn giữ dòng chữ Messenger đầu hộp thư để mở nhanh cài đặt.",
            "Adds a Messenger X0R entry to the Menu tab and opens settings when long-pressing the Messenger header wordmark."
    ),

    // ── Privacy, Ghost Mode & Calls (30) ────────────────────────────────────
    HIDE_READ_RECEIPTS(
            "hide_read_receipts", "msg_hide_read_receipts", true, Section.PRIVACY, false,
            "Ẩn trạng thái đã xem", "Hide read receipts",
            "Chặn gửi báo đã xem ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.",
            "Blocks read receipt reports across both standard and E2EE MSYS conversations."
    ),
    HIDE_DELIVERY_RECEIPTS(
            "hide_delivery_receipts", "msg_hide_delivery_receipts", false, Section.PRIVACY, false,
            "Ẩn trạng thái đã nhận tin", "Hide delivery receipts",
            "Chặn gửi báo đã nhận tin nhắn an toàn sau khi xả hàng đợi, không tích tụ gói tin.",
            "Drops outbound /t_dr_batch delivery receipts cleanly after holder drain without queuing backlog."
    ),
    HIDE_TYPING_INDICATOR(
            "hide_typing_indicator", "msg_hide_typing", true, Section.PRIVACY, false,
            "Ẩn trạng thái đang gõ", "Hide typing indicator",
            "Chặn báo đang soạn tin ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.",
            "Blocks outgoing typing indicators across both regular and E2EE MSYS chats."
    ),
    APPEAR_OFFLINE(
            "appear_offline", "msg_appear_offline", false, Section.PRIVACY, false,
            "Ẩn trạng thái trực tuyến (Vẫn thấy người khác)", "Appear offline (Keep others' active dots)",
            "Chặn báo trực tuyến chiều gửi đi ở cả 4 kênh nhưng vẫn nhìn thấy chấm xanh của bạn bè.",
            "Suppresses all 4 outbound presence channels while keeping other people's green active dots visible."
    ),
    ANONYMOUS_STORIES(
            "anonymous_stories", "msg_anonymous_stories", true, Section.PRIVACY, false,
            "Xem Tin (Story) ẩn danh", "View stories anonymously",
            "Xem Tin mà không gửi lượt đã xem về máy chủ Meta.",
            "Prevents Messenger from marking stories as seen on Meta servers."
    ),
    QUICKSNAP_VIEWONCE_REPLAY(
            "quicksnap_viewonce_replay", "msg_quicksnap_viewonce_replay", true, Section.PRIVACY, false,
            "Xem lại Quicksnap & Ảnh xem 1 lần", "Keep & replay Quicksnap & View Once",
            "Chặn đánh dấu đã xem và chống hết hạn ở cả Quicksnap lẫn Ảnh/Video xem 1 lần (chat thường & E2EE) để xem lại không giới hạn.",
            "Blocks seen/expired reports for both Quicksnap and View Once media (standard & E2EE) enabling unlimited replays."
    ),
    KEEP_UNSENT_MESSAGES(
            "keep_unsent_messages", "msg_keep_unsent", true, Section.PRIVACY, false,
            "Chống thu hồi tin nhắn", "Keep unsent messages",
            "Chặn lệnh xóa tin nhắn thu hồi và tự động đánh dấu tin bị gỡ trong Nhật ký tin nhắn.",
            "Blocks message revocation intents and flags recalled messages in Message Log."
    ),
    MESSAGE_LOG(
            "message_log", "msg_message_log", true, Section.PRIVACY, false,
            "Nhật ký tin nhắn (Cả chat tắt thông báo)", "Message log (Including muted chats)",
            "Lưu bản sao cục bộ tin nhắn đến (kể cả cuộc trò chuyện đã tắt chuông) để xem lại trong Messenger X0R.",
            "Records incoming messages locally (including muted chats) for viewing inside Messenger X0R."
    ),
    ALLOW_SCREENSHOTS(
            "allow_screenshots", "msg_allow_screenshots", true, Section.PRIVACY, false,
            "Cho phép chụp & quay màn hình", "Allow screenshots & screen recording",
            "Gỡ khóa cấm chụp và quay màn hình trên Quicksnap, Ảnh/Video xem 1 lần (cả thường lẫn mã hóa E2EE).",
            "Removes screenshot and screen-recording window locks across Quicksnap and View Once viewers (standard & E2EE)."
    ),
    BLOCK_SCREENSHOT_DETECTION(
            "block_screenshot_detection", "msg_block_screenshot_detection", true, Section.PRIVACY, false,
            "Chặn thông báo khi chụp màn hình", "Block screenshot detection",
            "Chặn cảm biến chụp/quay màn hình trên Android 14/15 và chặn gửi báo cáo chụp màn hình lên máy chủ Meta.",
            "Blocks Android 14/15 capture/recording observers and suppresses outbound screenshot notices to Meta servers."
    ),
    SECURE_CHAT(
            "secure_chat", "msg_secure_chat", false, Section.PRIVACY, false,
            "Khóa riêng tư & ẩn xem trước đa nhiệm", "Secure chat & hide in Recents",
            "Che nội dung Messenger trong màn hình ứng dụng gần đây để bảo vệ tin nhắn riêng tư.",
            "Applies FLAG_SECURE to hide Messenger chat previews in Android Recents."
    ),
    BLOCK_META_AI_CHATS(
            "block_meta_ai_chats", "msg_block_meta_ai_chats", false, Section.PRIVACY, false,
            "Chặn mở đoạn chat với Meta AI", "Block Meta AI chats",
            "Ngăn mở khung trò chuyện riêng với Meta AI và bot AI từ tìm kiếm, liên kết hoặc danh sách đoạn chat.",
            "Blocks opening direct threads with Meta AI and AI bots from search, links, or the chat list."
    ),
    STOP_NEARBY_SCANS(
            "stop_nearby_scans", "msg_stop_nearby_scans", true, Section.PRIVACY, false,
            "Chặn quét Wi-Fi, Bluetooth & vị trí xung quanh", "Stop nearby Wi-Fi & Bluetooth scans",
            "Tắt bộ hẹn giờ quét Wi-Fi/Bluetooth/vị trí nền và ẩn tên/địa chỉ mạng Wi-Fi đang kết nối (trừ cuộc gọi WebRTC).",
            "Stops background Wi-Fi/Bluetooth/location scan timers and masks SSID/BSSID reads outside WebRTC calls."
    ),
    QUIET_INCOMING_CALLS(
            "quiet_incoming_calls", "msg_quiet_incoming_calls", false, Section.PRIVACY, false,
            "Cuộc gọi đến im lặng", "Quiet incoming calls",
            "Tắt đổ chuông, rung và màn hình cuộc gọi bật đè; cuộc gọi đến vẫn chờ gọn trên thanh thông báo.",
            "Silences incoming call ringtone, vibration, and full-screen takeover while keeping Answer/Decline in the shade."
    ),
    QUIET_MODE(
            "quiet_mode", "msg_quiet_mode", false, Section.PRIVACY, false,
            "Chế độ Yên lặng hẹn giờ", "Quiet mode",
            "Tạm tắt chuông tin nhắn và cuộc gọi trong 15 phút, 1 giờ, 2 giờ, 8 giờ hoặc theo lịch ban đêm (ngoại trừ Liên hệ đặc biệt).",
            "Silences Messenger notifications and incoming calls for a timed break or nightly schedule (Special Contacts can bypass)."
    ),
    RECORD_CALLS(
            "record_calls", "msg_record_calls", false, Section.PRIVACY, true,
            "Ghi âm cuộc gọi thoại & video", "Record calls",
            "Thêm nút Ghi âm nổi trong cuộc gọi để lưu cả hai chiều vào thư mục Recordings/Messenger Calls (không cần root).",
            "Adds a floating Record pill during calls saving dual-side audio to Recordings/Messenger Calls via non-root MediaStore."
    ),
    LIVE_CAPTIONS_ON_CALLS(
            "live_captions_on_calls", "msg_live_captions_calls", false, Section.PRIVACY, true,
            "Phụ đề trực tiếp trong cuộc gọi (Android 13+)", "Live captions on calls (Android 13+)",
            "Hiển thị phụ đề nhận diện ngay trên máy và hỗ trợ dịch lời đối phương trong cuộc gọi (yêu cầu Android 13 trở lên).",
            "Displays on-device live call captions and optional translation during calls using Android 13+ speech recognition."
    ),
    NOTIFY_RESTRICTED_CHATS(
            "notify_restricted_chats", "msg_notify_restricted_chats", false, Section.PRIVACY, false,
            "Thông báo cho đoạn chat bị hạn chế", "Notify for restricted chats",
            "Nhận thông báo tin nhắn từ người trong danh sách hạn chế trong khi họ vẫn không thấy trạng thái trực tuyến hay đã xem.",
            "Delivers notifications from restricted contacts while keeping your active status and read receipts hidden."
    ),
    HIDE_BLOCKED_PICTURES(
            "hide_blocked_pictures", "msg_hide_blocked_pictures", false, Section.PRIVACY, false,
            "Ẩn ảnh đại diện trong danh sách Chặn", "Hide pictures on Blocked list",
            "Ẩn ảnh đại diện của những tài khoản đã chặn trong mục Quyền riêng tư & an toàn, chỉ giữ lại tên và nút bỏ chặn.",
            "Hides profile pictures on the Blocked accounts list while keeping names and the Unblock button."
    ),
    SHOW_RECOVERY_CODE(
            "show_recovery_code", "msg_show_recovery_code", true, Section.PRIVACY, false,
            "Hiện mã khôi phục E2EE 40 ký tự", "Show 40-character recovery code",
            "Luôn hiển thị tùy chọn tạo mã khôi phục 40 ký tự trong cài đặt Bộ nhớ tin nhắn mã hóa đầu cuối.",
            "Restores the 40-character recovery code option inside end-to-end encrypted Message Storage settings."
    ),
    HIDE_KEYWORD_MESSAGES(
            "hide_keyword_messages", "msg_hide_keyword_messages", false, Section.PRIVACY, false,
            "Ẩn tin nhắn chứa từ khóa tùy chọn", "Hide messages with chosen words",
            "Che nội dung tin nhắn chứa từ khóa bạn nhập thành [đã ẩn] và tắt thông báo tương ứng ngay trên máy.",
            "Masks messages containing your chosen keywords as [hidden] locally and suppresses their notifications."
    ),
    CONFIRM_BEFORE_STRANGERS(
            "confirm_before_strangers", "msg_confirm_before_strangers", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi nhắn người lạ", "Ask before messaging strangers",
            "Giữ lại lần bấm Gửi đầu tiên trong đoạn chat 1-1 với người chưa kết bạn; bấm lại trong 5 giây mới gửi đi.",
            "Holds the first Send tap in a 1-on-1 chat with non-friends who haven't messaged you; tap again within 5s to send."
    ),
    HIDE_CALL_BUTTONS(
            "hide_call_buttons", "msg_hide_call_buttons", false, Section.PRIVACY, false,
            "Ẩn nút gọi thoại & video", "Hide call buttons",
            "Gỡ bỏ nút gọi thoại và gọi video trên thanh tiêu đề đoạn chat, chat doanh nghiệp và màn tạo tin mới để tránh bấm nhầm.",
            "Removes audio and video call buttons from chat headers, business bars, and the New Message screen."
    ),
    CONFIRM_BEFORE_CALL(
            "confirm_before_call", "msg_confirm_before_call", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi gọi", "Ask before a call",
            "Hiện hộp thoại xác nhận trước khi đổ chuông mỗi khi bấm nút gọi thoại hoặc gọi video.",
            "Shows a confirmation dialog before starting an audio or video call so stray taps never ring anyone."
    ),
    LOCAL_READ_STATE(
            "local_read_state", "msg_local_read_state", true, Section.PRIVACY, false,
            "Đánh dấu đã đọc chỉ trên máy này", "Mark as read stays on this phone",
            "Bấm Đánh dấu đã đọc ngoài danh sách chat chỉ xóa in đậm và số chưa đọc trên máy mà không gửi báo Đã xem lên máy chủ.",
            "Pressing Mark as read in the chat list clears unread styling and badge counts locally without notifying the sender."
    ),
    MARK_CHATS_READ_LOCALLY(
            "mark_chats_read_locally", "msg_mark_chats_read_locally", true, Section.PRIVACY, false,
            "Tự đánh dấu đã đọc cục bộ khi mở chat", "Mark chats read locally when opened",
            "Tự động đánh dấu đoạn chat đã đọc ngay trên máy (xóa chữ in đậm và giảm số chưa đọc) khi mở xem mà không gửi báo Đã xem lên máy chủ.",
            "Automatically marks conversations read locally on this phone (clearing bold text and badge counts) when opened, without sending Seen."
    ),
    MARK_READ_BUTTON(
            "mark_read_button", "msg_mark_read_button", true, Section.PRIVACY, false,
            "Nút dấu tích xanh đánh dấu đã đọc cục bộ", "Mark as read button in chat",
            "Thêm nút dấu tích xanh nổi trong đoạn chat: bấm để đánh dấu đã đọc cục bộ không gửi Đã xem, hoặc nhấn giữ để xác nhận gửi Đã xem lên máy chủ.",
            "Adds a floating blue checkmark button in chat: tap to mark read locally without sending Seen, or long-press to confirm sending a remote Seen receipt."
    ),
    SPECIAL_CONTACTS(
            "special_contacts", "msg_special_contacts", false, Section.PRIVACY, false,
            "Theo dõi Liên hệ đặc biệt", "Special contacts",
            "Thêm mục Theo dõi người này khi nhấn giữ đoạn chat 1-1 để ghi lại lịch sử trực tuyến, đang gõ và cho phép xuyên Chế độ Yên lặng.",
            "Adds Track this person on 1-on-1 chats to log online/typing history locally and allow Quiet Mode bypass."
    ),
    SEEN_MESSAGE_BORDERS(
            "seen_message_borders", "msg_seen_message_borders", false, Section.PRIVACY, false,
            "Huy hiệu tin chưa báo Đã xem & tin đã gỡ", "Unread & deleted message badges",
            "Hiển thị ký hiệu nhỏ gọn cạnh bong bóng tin nhắn đến khi bạn chưa gửi báo Đã xem lên máy chủ hoặc tin bị thu hồi.",
            "Draws a subtle status marker beside incoming bubbles whose Seen receipt is still held back or that were deleted."
    ),
    CLEAN_TRACKING_URLS(
            "clean_tracking_urls", "msg_clean_tracking_urls", true, Section.PRIVACY, false,
            "Làm sạch mã theo dõi liên kết (fbclid / utm)", "Clean tracking URLs",
            "Tự giải nén liên kết chuyển hướng l.facebook.com và xóa sạch fbclid, utm_*, igsh, si trước khi mở trình duyệt.",
            "Unwraps l.facebook.com link shims and strips fbclid, utm_*, igsh, si, and referral parameters before opening links."
    ),
    MESSENGER_APP_LOCK(
            "messenger_app_lock", "msg_app_lock", false, Section.PRIVACY, false,
            "Khóa ứng dụng Sinh trắc học & Mã PIN", "Biometric & PIN app lock",
            "Bảo vệ Messenger bằng vân tay, khuôn mặt hoặc mã PIN thiết bị kèm lá chắn chống chụp màn hình tự khóa khi rời ứng dụng (không bị tắt bởi Tạm dừng tổng).",
            "Protects Messenger with BiometricPrompt or device PIN behind a fail-closed FLAG_SECURE shield on resume (immune to Master Pause)."
    ),

    // ── Ads & Meta AI (11) ──────────────────────────────────────────────────
    HIDE_INBOX_ADS(
            "hide_inbox_ads", "msg_hide_inbox_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo trong hộp thư", "Hide inbox ads",
            "Lọc sạch các dòng quảng cáo tài trợ hiển thị ngay trong danh sách cuộc trò chuyện.",
            "Filters sponsored ad thread rows (AdContextData) directly from the Messenger inbox."
    ),
    REMOVE_META_AI(
            "remove_meta_ai", "msg_remove_meta_ai", true, Section.ADS_AI, true,
            "Gỡ toàn diện Meta AI", "Remove Meta AI",
            "Ẩn nút nổi AI, mục AI/MUSE, nút thanh công cụ, gợi ý @Meta AI và toàn bộ cờ cấu hình Meta AI.",
            "Removes Meta AI FAB, AI/MUSE tabs, toolbar buttons, @Meta AI suggestions, and Meta AI MobileConfig flags."
    ),
    HIDE_AI_SUMMARIES(
            "hide_ai_summaries", "msg_hide_ai_summaries", true, Section.ADS_AI, false,
            "Ẩn tóm tắt tin chưa đọc bằng AI", "Hide AI unread summaries",
            "Ẩn nút 'Tóm tắt tin nhắn chưa đọc' của Meta AI trong khung trò chuyện.",
            "Hides the in-chat 'Summarize unread messages' Meta AI pill."
    ),
    HIDE_AI_STICKERS(
            "hide_ai_stickers", "msg_hide_ai_stickers", true, Section.ADS_AI, true,
            "Ẩn công cụ nhãn dán AI", "Hide AI sticker tools",
            "Ẩn mục tạo nhãn dán bằng AI và hàng gợi ý AI trong khay nhãn dán.",
            "Hides AI sticker generation tabs and GenAI suggested rows in the sticker tray."
    ),
    HIDE_INBOX_PROMOTIONS(
            "hide_inbox_promotions", "msg_hide_inbox_promotions", true, Section.ADS_AI, true,
            "Ẩn bảng khuyến mãi trong hộp thư", "Hide inbox promotions",
            "Chặn các bảng quảng bá nhanh hiển thị ngay trên danh sách đoạn chat.",
            "Blocks QuickPromotion banners displayed inside the inbox chat list."
    ),
    HIDE_CHAT_PROMOTIONS(
            "hide_chat_promotions", "msg_hide_chat_promotions", true, Section.ADS_AI, true,
            "Ẩn bảng khuyến mãi trong khung chat", "Hide chat promotions",
            "Chặn các biểu ngữ quảng bá chen ngang bên trong cuộc trò chuyện.",
            "Blocks promotion banners displayed inside conversations."
    ),
    HIDE_EVENT_PROMOTIONS(
            "hide_event_promotions", "msg_hide_event_promotions", true, Section.ADS_AI, true,
            "Ẩn thẻ gợi ý sự kiện trong chat", "Hide event prompts",
            "Ẩn các thẻ mời tạo hoặc quảng bá sự kiện xuất hiện trong khung trò chuyện.",
            "Hides event promotion prompts inside chats."
    ),
    HIDE_AD_CONTEXT_BANNER(
            "hide_ad_context_banner", "msg_hide_ad_context_banner", true, Section.ADS_AI, true,
            "Ẩn biểu ngữ quảng cáo trong chat doanh nghiệp", "Hide ad banners in business chats",
            "Ẩn biểu ngữ hiển thị bài quảng cáo đầu khung chat khi nhắn tin từ quảng cáo.",
            "Hides the source ad banner inside conversations started from a business ad."
    ),
    HIDE_SUGGESTED_REPLIES(
            "hide_suggested_replies", "msg_hide_suggested_replies", true, Section.ADS_AI, true,
            "Ẩn gợi ý trả lời nhanh doanh nghiệp", "Hide business reply suggestions",
            "Ẩn các nút gợi ý câu trả lời tự động trong cuộc trò chuyện với trang doanh nghiệp.",
            "Hides suggested quick-reply chips inside conversations with businesses."
    ),
    HIDE_BUSINESS_SUGGESTIONS(
            "hide_business_suggestions", "msg_hide_business_suggestions", true, Section.ADS_AI, true,
            "Ẩn gợi ý gõ trong chat doanh nghiệp", "Hide business typing suggestions",
            "Tắt các gợi ý bật lên khi đang gõ tin nhắn trong trò chuyện với doanh nghiệp.",
            "Hides suggest-as-you-type business prompts while typing."
    ),
    HIDE_GROWTH_PROMPTS(
            "hide_growth_prompts", "msg_hide_growth_prompts", true, Section.ADS_AI, true,
            "Ẩn bảng mời dùng thử & mẹo Ghi chú", "Hide growth & notes upsell prompts",
            "Chặn thẻ quảng bá tính năng mới và bảng hướng dẫn Ghi chú gây phiền.",
            "Blocks growth promotion units and repetitive Notes tip sheets."
    ),

    // ── Inbox, Tabs & Declutter (28) ────────────────────────────────────────
    HIDE_STORIES_TRAY(
            "hide_stories_tray", "msg_hide_stories_tray", false, Section.DECLUTTER, true,
            "Ẩn hàng Tin & Ghi chú", "Hide stories and notes tray",
            "Ẩn hàng bong bóng Tin và Ghi chú phía trên cùng danh sách đoạn chat và thu gọn khoảng trắng thừa.",
            "Hides the horizontal Stories and Notes tray at the top of the Chats tab and collapses empty spacing."
    ),
    HIDE_INBOX_SUBTABS(
            "hide_inbox_subtabs", "msg_hide_inbox_subtabs", false, Section.DECLUTTER, true,
            "Ẩn thanh lọc phụ hộp thư", "Hide inbox subtabs",
            "Ẩn các thẻ lọc phụ (Tất cả / Chưa đọc / Nhóm / Kênh) trên đầu hộp thư.",
            "Hides the secondary inbox subtab filter bar."
    ),
    HIDE_PYMK(
            "hide_pymk", "msg_hide_pymk", true, Section.DECLUTTER, true,
            "Ẩn gợi ý Những người bạn có thể biết", "Hide People You May Know",
            "Ẩn mục gợi ý kết bạn ở đầu/cuối danh sách chat và trong kết quả tìm kiếm.",
            "Hides People You May Know inbox sections, end-of-list cards, and search suggestions."
    ),
    HIDE_FRIEND_REQUESTS(
            "hide_friend_requests", "msg_hide_friend_requests", true, Section.DECLUTTER, true,
            "Ẩn thẻ lời mời kết bạn trong hộp thư", "Hide friend request cards",
            "Ẩn các thẻ lời mời kết bạn chiếm chỗ trong danh sách trò chuyện (không tự từ chối ai).",
            "Hides friend request cards from the inbox chat list without declining anyone."
    ),
    HIDE_FACEBOOK_BUTTONS(
            "hide_facebook_buttons", "msg_hide_facebook_buttons", true, Section.DECLUTTER, true,
            "Ẩn các nút & lối tắt Facebook", "Hide Facebook buttons & shortcuts",
            "Ẩn nút nhảy sang Facebook trên thanh công cụ, menu, trang cá nhân và nút chia sẻ Facebook.",
            "Hides Facebook toolbar shortcuts, drawer links, profile links, and share-to-Facebook buttons."
    ),
    HIDE_PEOPLE_TAB(
            "hide_people_tab", "msg_hide_people_tab", false, Section.DECLUTTER, true,
            "Ẩn mục Danh bạ", "Hide People tab",
            "Ẩn mục Danh bạ khỏi thanh điều hướng dưới cùng.",
            "Hides the People tab from the bottom navigation bar."
    ),
    HIDE_NOTIFICATIONS_TAB(
            "hide_notifications_tab", "msg_hide_notifications_tab", false, Section.DECLUTTER, true,
            "Ẩn mục Thông báo", "Hide Notifications tab",
            "Ẩn mục Thông báo khỏi thanh điều hướng dưới cùng.",
            "Hides the Notifications (Jewel) tab from the bottom navigation bar."
    ),
    HIDE_CHAT_MOMENTS(
            "hide_chat_moments", "msg_hide_chat_moments", true, Section.DECLUTTER, true,
            "Ẩn thư mục Khoảnh khắc", "Hide Chat Moments",
            "Ẩn mục Khoảnh khắc khỏi trình đơn điều hướng.",
            "Hides the Chat Moments folder from the navigation menu."
    ),
    HIDE_REELS_BADGE(
            "hide_reels_badge", "msg_hide_reels_badge", true, Section.DECLUTTER, true,
            "Ẩn chấm thông báo Reels", "Hide Reels badge",
            "Ẩn huy hiệu chấm đỏ thông báo Reels gây phân tâm.",
            "Hides the distracting Reels notification badge."
    ),
    HIDE_AVATAR_STICKERS(
            "hide_avatar_stickers", "msg_hide_avatar_stickers", false, Section.DECLUTTER, true,
            "Ẩn mục nhãn dán Avatar", "Hide avatar stickers tab",
            "Ẩn mục nhãn dán Avatar 3D khỏi khay nhãn dán.",
            "Hides the Meta Avatar stickers tab from the sticker keyboard."
    ),
    HIDE_CUSTOMIZE_BUTTON(
            "hide_customize_button", "msg_hide_customize_button", false, Section.DECLUTTER, true,
            "Ẩn nút Tùy chỉnh trong chi tiết chat", "Hide Customize",
            "Gỡ nút Tùy chỉnh khỏi trang chi tiết trò chuyện ở cả chat cá nhân và nhóm.",
            "Hides the Customize action button on chat details pages."
    ),
    HIDE_MARK_READ_ACTION(
            "hide_mark_read_action", "msg_hide_mark_read_action", false, Section.DECLUTTER, true,
            "Ẩn mục Đánh dấu đã đọc khi nhấn giữ", "Hide Mark as read",
            "Gỡ mục Đánh dấu đã đọc khỏi menu nhấn giữ đoạn chat để tránh bấm nhầm làm báo Đã xem.",
            "Hides Mark as read from the chat long-press menu to prevent accidental read receipts."
    ),
    HIDE_RECENT_PHOTO_CARD(
            "hide_recent_photo_card", "msg_hide_recent_photo_card", false, Section.DECLUTTER, false,
            "Ẩn thẻ gợi ý ảnh vừa chụp", "Hide recent photo card",
            "Tắt thẻ gợi ý gửi ảnh chụp màn hình hoặc ảnh vừa chụp hiện phía trên ô soạn tin nhắn.",
            "Stops the quick-send card above the composer that suggests your most recent photo or screenshot."
    ),
    HIDE_INSTANTS_BUTTON(
            "hide_instants_button", "msg_hide_instants_button", false, Section.DECLUTTER, false,
            "Ẩn nút nổi + Instants", "Hide Instants + button",
            "Ẩn nút dấu cộng trượt ở cạnh phải danh sách đoạn chat và nút Instants dưới bong bóng chat.",
            "Hides the floating Instants/Quicksnap + button on the right edge of the inbox and under chat heads."
    ),
    HIDE_CREATE_STORY_TILE(
            "hide_create_story_tile", "msg_hide_create_story_tile", false, Section.DECLUTTER, false,
            "Ẩn ô Tạo tin ở đầu hàng Tin", "Hide Create story tile",
            "Gỡ bỏ ô Tạo tin ở đầu hàng Tin & Ghi chú phía trên danh sách đoạn chat.",
            "Removes the Create story tile at the start of the stories and notes row."
    ),
    HIDE_CALL_GAMES(
            "hide_call_games", "msg_hide_call_games", true, Section.DECLUTTER, false,
            "Ẩn trò chơi trong cuộc gọi video", "Hide games in calls",
            "Gỡ bỏ mục trò chơi trong menu cuộc gọi video để không ai mở nhầm khi đang gọi.",
            "Removes in-call games from video call menus and sharing lists."
    ),
    HIDE_NEW_MESSAGE_BUTTON(
            "hide_new_message_button", "msg_hide_new_message_button", false, Section.DECLUTTER, false,
            "Ẩn nút Soạn tin nhắn mới", "Hide new message button",
            "Gỡ nút soạn tin mới trên thanh đầu hộp thư (vẫn bắt đầu trò chuyện bình thường qua ô Tìm kiếm).",
            "Removes the Compose / New Message toolbar button from the top of the Chats screen."
    ),
    HIDE_VIEW_PROFILE_BUTTON(
            "hide_view_profile_button", "msg_hide_view_profile_button", false, Section.DECLUTTER, false,
            "Ẩn nút Xem trang cá nhân trong chat trống", "Hide View profile in empty chat",
            "Ẩn nút Xem trang cá nhân ở phần mở đầu khi tạo đoạn chat mới.",
            "Hides the View profile action button on the empty conversation header."
    ),
    HIDE_ADD_FRIEND(
            "hide_add_friend", "msg_hide_add_friend", false, Section.DECLUTTER, false,
            "Ẩn nút Thêm bạn bè trên đầu khung chat", "Hide Add friend",
            "Gỡ nút Thêm bạn bè trên thanh tiêu đề của cuộc trò chuyện với người chưa kết bạn.",
            "Removes the Add friend button from the top bar of conversations with non-friends."
    ),
    HIDE_CHOSEN_CHATS(
            "hide_chosen_chats", "msg_hide_chosen_chats", false, Section.DECLUTTER, false,
            "Ẩn các đoạn chat đã chọn khỏi hộp thư", "Hide chosen chats",
            "Thêm mục Ẩn khỏi danh sách chat khi nhấn giữ đoạn chat; đoạn chat ẩn sẽ không tự hiện lại khi có tin mới.",
            "Adds Hide from chat list to the chat long-press menu; hidden chats stay off your main inbox even on new messages."
    ),
    HIDE_JOINED_COMMUNITY_CHATS(
            "hide_joined_community_chats", "msg_hide_joined_community_chats", false, Section.DECLUTTER, false,
            "Ẩn các đoạn chat Cộng đồng đã tham gia", "Hide joined community chats",
            "Ẩn nhóm chat cộng đồng khỏi danh sách chat chính (vẫn mở được trong Tìm kiếm và thư mục Cộng đồng).",
            "Hides joined community chats from your main inbox list while keeping them accessible in Search and Communities."
    ),
    HIDE_SEARCH_SUGGESTED(
            "hide_search_suggested", "msg_hide_search_suggested", false, Section.DECLUTTER, false,
            "Ẩn mục Gợi ý trong Tìm kiếm", "Hide Suggested in search",
            "Ẩn danh sách người được gợi ý trên cùng khi bấm vào ô Tìm kiếm trước lúc gõ.",
            "Hides suggested people shown at the top of Search before you type."
    ),
    HIDE_SEARCH_REELS(
            "hide_search_reels", "msg_hide_search_reels", false, Section.DECLUTTER, false,
            "Ẩn Reels xem gần đây trong Tìm kiếm", "Hide recent reels in search",
            "Ẩn hàng video Reels bạn vừa xem khỏi màn hình Tìm kiếm.",
            "Hides recently watched Reels from Search before you type."
    ),
    HIDE_SEARCH_STRANGERS(
            "hide_search_strangers", "msg_hide_search_strangers", false, Section.DECLUTTER, false,
            "Ẩn người lạ chưa kết bạn trong Tìm kiếm", "Hide people you don't know in search",
            "Chỉ hiện bạn bè và nhóm của bạn khi gõ Tìm kiếm, lọc bỏ tài khoản người lạ để tránh nhắn nhầm.",
            "Filters non-friends and strangers out of Search results while keeping friends and groups."
    ),
    KEEP_SEARCH_BAR(
            "keep_search_bar", "msg_keep_search_bar", false, Section.DECLUTTER, true,
            "Giữ thanh tìm kiếm dạng dài", "Keep the search bar",
            "Giữ nguyên thanh tìm kiếm rộng ở đầu danh sách đoạn chat thay vì bị thu gọn thành một biểu tượng nhỏ.",
            "Keeps the full search bar at the top of the chat list instead of collapsing it into a toolbar icon."
    ),
    RESTORE_OLD_EMOJI_DRAWER(
            "restore_old_emoji_drawer", "msg_restore_old_emoji_drawer", false, Section.DECLUTTER, true,
            "Khôi phục khay Emoji kiểu cũ", "Restore old emoji drawer",
            "Tắt giao diện khay biểu tượng cảm xúc thiết kế mới của Meta để giữ lại bố cục cổ điển quen thuộc.",
            "Turns off Meta's redesigned emoji picker layout to keep the classic emoji drawer."
    ),
    KEEP_EMOJI_SEARCH(
            "keep_emoji_search", "msg_keep_emoji_search", false, Section.DECLUTTER, false,
            "Giữ tìm kiếm trong mục Emoji", "Keep emoji search on emoji",
            "Khi gõ tìm biểu tượng trong khay Emoji, khóa luôn ở mục Emoji thay vì tự nhảy sang tìm nhãn dán.",
            "Stops typing in the emoji keyboard from jumping over into sticker search."
    ),
    CHAT_BAR_PLUS(
            "chat_bar_plus", "msg_chat_bar_plus", false, Section.DECLUTTER, false,
            "Gom nút Máy ảnh, Ảnh & Mic vào dấu +", "Chat bar buttons in the + menu",
            "Thu gọn các nút Máy ảnh, Thư viện ảnh và Ghi âm vào menu dấu + để khung soạn tin rộng rãi hơn.",
            "Moves the camera, gallery, and microphone buttons neatly into the + menu for a cleaner composer bar."
    ),

    // ── Media, Picker & Audio (19) ──────────────────────────────────────────
    ORIGINAL_PHOTO_QUALITY(
            "original_photo_quality", "msg_original_photo", true, Section.MEDIA, false,
            "Gửi ảnh chất lượng gốc (Không nén)", "Send photos at original quality",
            "Giữ nguyên ảnh JPEG độ phân giải gốc (tối đa 20MB, giữ đúng góc xoay) thay vì bị nén mờ.",
            "Sends original JPEG image data (up to 20MB, preserving EXIF rotation) instead of re-encoding."
    ),
    ORIGINAL_VIDEO_PASSTHROUGH(
            "original_video_passthrough", "msg_original_video", true, Section.MEDIA, false,
            "Gửi video chất lượng gốc", "Send videos without re-encoding",
            "Bỏ qua bước nén giảm chất lượng video (trong giới hạn 25MB của Messenger) để giữ nguyên độ nét.",
            "Bypasses bitrate-driven video re-encoding (within Messenger's 25MB cap) to keep original quality."
    ),
    FIX_XHE_AUDIO_VIDEO(
            "fix_xhe_audio_video", "msg_fix_xhe_audio", true, Section.MEDIA, false,
            "Sửa lỗi không gửi được video (xHE-AAC)", "Fix videos that won't send (xHE-AAC)",
            "Tự động chuyển luồng âm thanh xHE-AAC sang AAC-LC chuẩn Android khi gửi hoặc chia sẻ video.",
            "Automatically converts xHE-AAC audio tracks to AAC-LC using Android MediaCodec when sharing/sending."
    ),
    FIX_CHAT_HEAD_VIDEO(
            "fix_chat_head_video", "msg_fix_chat_head_video", true, Section.MEDIA, false,
            "Sửa lỗi đen màn hình video bong bóng chat", "Fix videos in chat heads",
            "Khắc phục tình trạng video bị đen hoặc đứng khung hình khi mở trong bong bóng chat.",
            "Draws videos in chat heads on an inline view layer instead of a broken overlay box."
    ),
    CHANGE_PHOTOS_PICKER_PACKAGE(
            "change_photos_picker_package", null, false, Section.MEDIA, true,
            "Đổi ứng dụng Google Photos khi chọn ảnh", "Change Photos picker package",
            "Mở bản Google Photos tùy chỉnh thay vì bản gốc khi chọn ảnh từ khay phương tiện.",
            "Routes the Messenger media-tray Google Photos shortcut to a custom patched Photos package."
    ),
    FIX_PHOTOS_PICKER(
            "fix_photos_picker", null, true, Section.MEDIA, true,
            "Sửa lỗi bấm nút Google Photos không mở", "Fix Photos picker button not opening",
            "Khắc phục lỗi chặn trình chọn ảnh bên ngoài trên cả khung soạn tin mới và cũ.",
            "Bypasses Meta's fail-closed external media picker filter on both new and legacy composers."
    ),
    SAVE_QUICKSNAP_VIEWONCE(
            "save_quicksnap_viewonce", "msg_save_quicksnap_viewonce", true, Section.MEDIA, false,
            "Lưu ảnh & video Quicksnap / Xem 1 lần", "Save Quicksnap & View Once media",
            "Thêm nút 💾 Lưu nổi (kéo thả được) trên Quicksnap & Xem 1 lần và mở khóa nút Lưu gốc ở chat mã hóa E2EE — lưu thẳng vào thư viện không cần root.",
            "Adds a draggable 💾 Save pill on Quicksnap & View Once viewers and unlocks native Save on E2EE View Once via non-root MediaStore."
    ),
    SAVE_ANY_STORY(
            "save_any_story", "msg_save_any_story", true, Section.MEDIA, false,
            "Lưu mọi Tin (Story) của người khác", "Save any story",
            "Thêm tùy chọn Lưu vào menu dấu ba chấm (⋮) khi xem Tin ảnh hoặc video của bạn bè để tải thẳng về máy.",
            "Adds Messenger's native Save action to the More options menu on other people's photo and video stories."
    ),
    SAVE_VOICE_MESSAGES(
            "save_voice_messages", "msg_save_voice_messages", false, Section.MEDIA, false,
            "Tự động lưu tin nhắn thoại khi phát", "Save voice messages you play",
            "Tự động lưu mỗi tin nhắn thoại bạn bấm nghe vào thư mục Recordings/Messenger (chống lưu trùng).",
            "Automatically saves played voice messages to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated)."
    ),
    SAVE_VOICE_BUTTON(
            "save_voice_button", "msg_save_voice_button", true, Section.MEDIA, false,
            "Nút Lưu khi nhấn giữ tin nhắn thoại", "Save button for voice messages",
            "Thêm tùy chọn Lưu tin nhắn thoại ngay trong menu nhấn giữ tin nhắn thoại để tải riêng từng đoạn.",
            "Adds a Save voice message action directly to the voice message long-press menu."
    ),
    OFFER_VIEW_ONCE_EVERYWHERE(
            "offer_view_once_everywhere", "msg_offer_view_once_everywhere", true, Section.MEDIA, false,
            "Bật tùy chọn Xem 1 lần ở mọi đoạn chat", "Offer View once in every chat",
            "Luôn hiển thị nút chuyển Xem 1 lần trong khay chọn ảnh của mọi cuộc trò chuyện, bao gồm cả nhóm chat.",
            "Offers the View once toggle inside the gallery picker across all conversations including group chats."
    ),
    PASTE_PHOTO_TO_COMPOSER(
            "paste_photo_to_composer", "msg_paste_photo_to_composer", false, Section.MEDIA, false,
            "Dán ảnh vào trình chỉnh sửa trước khi gửi", "Paste photo into composer",
            "Khi dán ảnh từ bàn phím hoặc bộ nhớ tạm, mở trình chỉnh sửa để xem trước/viết chú thích thay vì gửi thẳng ngay lập tức.",
            "Routes pasted non-GIF photos into Messenger's editor so you can caption or review before sending."
    ),
    OPEN_GALLERY_APP(
            "open_gallery_app", "msg_open_gallery_app", false, Section.MEDIA, false,
            "Mở ứng dụng Thư viện ảnh gốc của điện thoại", "Open your gallery app",
            "Bấm nút chọn ảnh trong khung chat sẽ mở ứng dụng Thư viện ảnh của điện thoại thay vì khay ảnh tích hợp.",
            "Opens your phone's own gallery app when tapping the chat gallery button."
    ),
    PUT_GALLERY_PICKS_IN_CHAT(
            "put_gallery_picks_in_chat", "msg_put_gallery_picks_in_chat", false, Section.MEDIA, false,
            "Đưa ảnh đã chọn từ Thư viện vào ô soạn tin", "Put gallery picks in the chat",
            "Khi bật Mở Thư viện ảnh gốc, đưa thẳng ảnh/video vừa chọn vào khung soạn tin thay vì nhảy qua trình sửa toàn màn hình.",
            "Inserts photos picked from your external gallery straight into the chat composer preview tray."
    ),
    USE_PHONE_CAMERA_APP(
            "use_phone_camera_app", "msg_use_phone_camera_app", false, Section.MEDIA, false,
            "Dùng ứng dụng Máy ảnh gốc của điện thoại", "Use the phone's camera app",
            "Bấm nút Máy ảnh trong khung chat sẽ chụp/quay bằng ứng dụng Máy ảnh gốc sắc nét của điện thoại rồi trả về Messenger.",
            "Launches your phone's native camera app from the chat camera button for sharper photos and videos."
    ),
    SEND_INSTANTS_FROM_GALLERY(
            "send_instants_from_gallery", "msg_send_instants_from_gallery", false, Section.MEDIA, false,
            "Gửi Instants (Quicksnap) bằng ảnh có sẵn", "Send Instants from your gallery",
            "Bấm nút chụp trong Instants sẽ mở thư viện ảnh để bạn chọn bất kỳ ảnh nào gửi đi như một Instant mới chụp.",
            "Tapping the Instants shutter opens your phone's gallery so any existing photo can be sent as an Instant."
    ),
    PUT_WORDS_ABOVE_PHOTO(
            "put_words_above_photo", "msg_put_words_above_photo", false, Section.MEDIA, false,
            "Gửi dòng chữ lên phía trên ảnh/video", "Put your words above the photo",
            "Khi vừa gõ chữ vừa đính kèm ảnh/video, tự động gửi dòng chữ đi trước để hiện phía trên ảnh thay vì bên dưới.",
            "Sends typed caption text as its own message immediately before the attached photo or video."
    ),
    CUSTOM_CHAT_SOUNDS(
            "custom_chat_sounds", "msg_custom_chat_sounds", false, Section.MEDIA, false,
            "Tự chọn tệp âm thanh trò chuyện riêng", "Your own chat sounds",
            "Thay âm thanh gửi tin, đã gửi và thông báo trong ứng dụng bằng tệp âm thanh riêng trên máy bất cứ lúc nào.",
            "Plays your own chosen audio files for send, sent, and in-app message sounds without re-patching."
    ),
    CUSTOM_NEW_MESSAGE_SOUND(
            "custom_new_message_sound", null, false, Section.MEDIA, true,
            "Đổi âm báo tin nhắn mới (khi vá)", "Custom new-message sound",
            "Thay âm báo tin nhắn mới mặc định của Messenger bằng tệp .ogg/.mp3/.m4a/.wav riêng ngay lúc vá.",
            "Replaces Messenger's bundled new-message notification sound with your chosen audio file at patch time."
    ),

    // ── Conversations, Links & Power Tools (24) ─────────────────────────────
    OPEN_LINKS_EXTERNALLY(
            "open_links_externally", "msg_open_links_externally", true, Section.CONVERSATIONS, false,
            "Mở liên kết bằng trình duyệt ngoài", "Open links externally",
            "Luôn mở liên kết web bằng trình duyệt mặc định của máy thay vì trình duyệt tích hợp trong Messenger.",
            "Always opens web links in your system default browser instead of Messenger's in-app browser."
    ),
    PLAY_VIDEO_LINKS_IN_CHAT(
            "play_video_links_in_chat", "msg_play_video_links_in_chat", false, Section.CONVERSATIONS, false,
            "Phát video YouTube/TikTok/IG/FB ngay trong chat", "Play video links in the chat",
            "Mở video liên kết YouTube, TikTok, Instagram hoặc Facebook trong cửa sổ nổi ngay trên khung chat.",
            "Plays shared YouTube, TikTok, Instagram, and Facebook video links in a floating window right over the chat."
    ),
    DISABLE_DISAPPEARING_SWIPE(
            "disable_disappearing_swipe", "msg_disable_disappearing_swipe", true, Section.CONVERSATIONS, false,
            "Chặn vuốt lên bật tin nhắn tự hủy", "Disable disappearing messages swipe-up",
            "Ngăn việc vô tình vuốt mạnh lên trong khung chat làm bật chế độ tin nhắn tự hủy.",
            "Prevents accidental upward overscroll gestures from activating disappearing messages."
    ),
    WRITE_LONGER_NOTES(
            "write_longer_notes", "msg_longer_notes", true, Section.CONVERSATIONS, false,
            "Viết Ghi chú dài hơn (Tới 500 ký tự)", "Write longer notes (Up to 500 chars)",
            "Mở rộng giới hạn 60 ký tự mặc định của Ghi chú lên 120 / 250 / 500 ký tự.",
            "Raises the default 60-character Messenger Notes cap to 120 / 250 / 500 characters."
    ),
    HOLD_STORY_AT_END(
            "hold_story_at_end", "msg_hold_story_at_end", false, Section.CONVERSATIONS, false,
            "Giữ nguyên Tin (Story) khi hết giờ", "Hold stories at the end",
            "Không tự động chuyển sang Tin tiếp theo khi hết thanh thời gian; tự chạm hoặc vuốt để chuyển.",
            "Prevents stories from auto-advancing when the timer or video finishes."
    ),
    OPEN_CHAT_SOUND(
            "open_chat_sound", "msg_open_chat_sound", false, Section.CONVERSATIONS, false,
            "Phát âm báo khi đang mở khung chat", "Play sound in open chat",
            "Phát âm thanh tin nhắn đến ngay cả khi bạn đang mở sẵn cuộc trò chuyện đó (tôn trọng chế độ im lặng).",
            "Plays Messenger's in-app incoming message sound even while the conversation is open on screen."
    ),
    QUICKSNAP_SELECT_ALL(
            "quicksnap_select_all", "msg_quicksnap_select_all", true, Section.CONVERSATIONS, false,
            "Chọn tất cả người nhận Quicksnap (1 chạm)", "Quicksnap Select All recipients (1-tap)",
            "Thêm nút ✓ Chọn tất cả / Bỏ chọn (tự động tải thêm trang) trong màn hình chọn bạn bè & tạo danh sách gửi Quicksnap.",
            "Adds a 1-tap ✓ Select All / Clear All pill with automatic pagination in Quicksnap audience picker and list editor screens."
    ),
    TYPING_IN_CHAT_LIST(
            "typing_in_chat_list", "msg_typing_in_chat_list", true, Section.CONVERSATIONS, true,
            "Hiện trạng thái đang nhập ngoài danh sách chat", "Typing indicator in chat list",
            "Bật hiển thị chữ đang nhập ngay trên dòng tin cuối ở danh sách đoạn chat mà không cần bấm mở khung chat.",
            "Enables Messenger's native typing indicator directly on conversation previews in the inbox list."
    ),
    CHAT_PREVIEW_LONG_PRESS(
            "chat_preview_long_press", "msg_chat_preview_long_press", true, Section.CONVERSATIONS, true,
            "Xem trước đoạn chat khi nhấn giữ", "Preview chats on long press",
            "Bật khung xem trước khi nhấn giữ đoạn chat để đọc trộm mà không gửi báo Đã xem.",
            "Enables long-press chat peeking so you can read conversations without sending Seen."
    ),
    BIGGER_CHAT_PREVIEW(
            "bigger_chat_preview", "msg_bigger_chat_preview", true, Section.CONVERSATIONS, false,
            "Mở rộng khung xem trước đoạn chat (65% + cuộn)", "Bigger chat preview",
            "Tăng chiều cao khung xem trước lên 65% màn hình và cho phép vuốt cuộn đọc lại các tin phía trên.",
            "Expands the long-press chat preview to 65% height and allows dragging to scroll back through messages."
    ),
    KEEP_TAPS_IN_CHAT_PREVIEW(
            "keep_taps_in_chat_preview", "msg_keep_taps_in_chat_preview", false, Section.CONVERSATIONS, false,
            "Giữ thao tác chạm bên trong khung xem trước", "Keep taps in the chat preview",
            "Chạm vào khung xem trước sẽ không tự mở đoạn chat mà gửi thao tác trực tiếp vào khung xem trước (thêm mục Mở đoạn chat bên dưới).",
            "Routes taps inside the long-press preview directly to the previewed chat and adds an Open chat action row."
    ),
    BOLD_ITALIC_TEXT(
            "bold_italic_text", "msg_bold_italic_text", true, Section.CONVERSATIONS, false,
            "Chữ đậm & chữ nghiêng trong khung chat", "Bold and italic text",
            "Thêm nút Đậm và Nghiêng vào thanh công cụ khi bôi đen chữ đang soạn (dùng ký tự Unicode hiển thị trên mọi thiết bị).",
            "Adds Bold and Italic formatting actions to the text selection menu using universal Unicode characters."
    ),
    AUTO_REPLY(
            "auto_reply", "msg_auto_reply", false, Section.CONVERSATIONS, false,
            "Tự động trả lời tin nhắn (hỗ trợ cả E2EE)", "Auto reply to messages",
            "Tự động hồi âm khi nhận tin nhắn khớp từ khóa hoặc mọi tin mới qua phản hồi thông báo (chống vòng lặp & giới hạn tần suất).",
            "Automatically replies to matching or all incoming messages via notification RemoteInput (works on E2EE with anti-loop cooldown)."
    ),
    HIDE_YOUR_STORY_ON_SHARE(
            "hide_your_story_on_share", "msg_hide_your_story_on_share", false, Section.CONVERSATIONS, false,
            "Ẩn mục Tin của bạn khi chia sẻ từ ứng dụng khác", "Hide Your story when sharing",
            "Gỡ mục Tin của bạn khỏi bảng chia sẻ của điện thoại và danh sách Gửi tới để tránh đăng nhầm lên Tin.",
            "Removes Messenger's Your Story target from the system share sheet and Send-to list to avoid accidental posts."
    ),
    PIN_MORE_CHATS(
            "pin_more_chats", "msg_pin_more_chats", true, Section.CONVERSATIONS, false,
            "Ghim không giới hạn đoạn chat lên đầu", "Pin more chats",
            "Mở rộng giới hạn ghim đoạn chat và lưu thêm các đoạn chat ghim ngay trên máy (tới 20 đoạn chat).",
            "Raises the pinned chat cap and stores overflow pinned conversations locally (up to 20 pinned chats)."
    ),
    SHOW_PINNED_MESSAGES(
            "show_pinned_messages", "msg_show_pinned_messages", true, Section.CONVERSATIONS, false,
            "Thanh tin nhắn đã ghim trong chat mã hóa E2EE", "Show pinned messages",
            "Hiển thị thanh tin nhắn ghim mới nhất ngay dưới tên cuộc trò chuyện E2EE, chạm để nhảy thẳng tới tin đó.",
            "Displays a tappable banner showing the newest pinned message under the title bar in E2EE chats."
    ),
    SELECT_ALL_CHATS(
            "select_all_chats", "msg_select_all_chats", true, Section.CONVERSATIONS, false,
            "Chọn tất cả đoạn chat (khi xóa/lưu trữ hàng loạt)", "Select all chats",
            "Thêm nút Chọn tất cả bên cạnh Xóa và Lưu trữ khi bật chế độ chọn nhiều đoạn chat trong hộp thư.",
            "Adds a Select all button next to Delete and Archive when multi-selecting chats in the inbox."
    ),
    JUMP_TO_FIRST_OR_DATE(
            "jump_to_first_or_date", "msg_jump_to_first_or_date", true, Section.CONVERSATIONS, false,
            "Nhảy tới tin nhắn đầu tiên hoặc chọn ngày", "Jump to the first message or a date",
            "Nhấn giữ tên đoạn chat ở đầu khung trò chuyện để nhảy nhanh tới tin đầu tiên hoặc một ngày bất kỳ.",
            "Long-press the chat title bar to jump straight to the first message or pick a target calendar date."
    ),
    SEARCH_SAVED_MESSAGES(
            "search_saved_messages", "msg_search_saved_messages", true, Section.CONVERSATIONS, false,
            "Tìm kiếm trong bộ nhớ tin nhắn lưu cục bộ", "Search saved messages",
            "Thêm nút tìm trực tiếp trong cơ sở dữ liệu tin nhắn đã lưu trên máy cho các đoạn chat cũ.",
            "Adds a button in chat search results to search locally stored messages on this phone."
    ),
    SCHEDULED_MESSAGES(
            "scheduled_messages", "msg_scheduled_messages", true, Section.CONVERSATIONS, false,
            "Hẹn giờ gửi tin nhắn (hỗ trợ cả E2EE)", "Scheduled messages",
            "Thêm mục Hẹn giờ gửi tin khi nhấn giữ đoạn chat — chọn ngày giờ và tin nhắn sẽ tự động gửi đi đúng hẹn.",
            "Adds Schedule a message to the chat long-press menu to send messages automatically at a chosen date and time."
    ),
    UNSEND_SEVERAL_MESSAGES(
            "unsend_several_messages", "msg_unsend_several_messages", true, Section.CONVERSATIONS, false,
            "Thu hồi hàng loạt nhiều tin nhắn cùng lúc", "Unsend several messages",
            "Thêm nút Chọn thêm vào hộp thoại Thu hồi để tích chọn và gỡ hàng loạt tin nhắn bạn đã gửi.",
            "Adds a Pick more button to the Unsend dialog for batch-unsending multiple sent messages."
    ),
    CUSTOMIZE_MESSAGE_ACTIONS(
            "customize_message_actions", "msg_customize_message_actions", false, Section.CONVERSATIONS, false,
            "Tùy chỉnh & sắp xếp menu nhấn giữ tin nhắn", "Customize message actions",
            "Sắp xếp lại thứ tự và ẩn các hành động không dùng trong menu nhấn giữ tin nhắn (riêng cho tin gửi đi và tin nhận).",
            "Reorders and hides actions inside the message long-press bar separately for sent and received messages."
    ),
    HIDE_CHAT_MENU_ITEMS(
            "hide_chat_menu_items", "msg_hide_chat_menu_items", false, Section.CONVERSATIONS, false,
            "Ẩn mục tùy chọn trong menu nhấn giữ đoạn chat", "Hide chat menu items",
            "Cho phép ẩn các mục thừa trong menu khi nhấn giữ một đoạn chat ngoài hộp thư.",
            "Lets you hide chosen entries from the chat-list long-press menu."
    ),
    HIDE_PROFILE_MENU_ITEMS(
            "hide_profile_menu_items", "msg_hide_profile_menu_items", false, Section.CONVERSATIONS, false,
            "Ẩn mục tùy chọn khi chạm ảnh đại diện trong chat", "Hide profile menu items",
            "Cho phép ẩn các mục thừa trong hộp thoại khi bấm vào ảnh đại diện của ai đó trong khung chat.",
            "Lets you hide chosen entries from the popup menu shown when tapping someone's avatar in a chat."
    ),
    MESSAGE_LOG_EXPORT(
            "message_log_export", "msg_message_log_export", true, Section.CONVERSATIONS, false,
            "Xuất Nhật ký tin nhắn & Tin thu hồi (TXT / JSON)", "Export message log (TXT & JSON)",
            "Thêm nút xuất nhanh toàn bộ hoặc kết quả lọc Nhật ký tin nhắn ra định dạng văn bản TXT và lưu trữ JSON ngoại tuyến.",
            "Adds 1-tap TXT and JSON archive export buttons inside the local Message & Unsent Log modal."
    ),
    QUICK_REPLY_TEMPLATES(
            "quick_reply_templates", "msg_quick_reply_templates", true, Section.CONVERSATIONS, false,
            "Kho mẫu câu trả lời nhanh (Ngoại tuyến)", "Quick reply templates & canned phrases",
            "Lưu tối đa 32 mẫu câu trả lời nhanh theo thẻ chủ đề, hỗ trợ tìm kiếm tức thì và sao chép 1 chạm vào khay nhớ tạm.",
            "Stores up to 32 offline reusable reply templates with category tags, instant search, and 1-tap clipboard copy."
    ),
    CHAT_FOCUS_TIMER(
            "chat_focus_timer", "msg_chat_focus_timer", false, Section.CONVERSATIONS, false,
            "Hẹn giờ tập trung & Nhắc nghỉ mắt khi chat", "Chat focus timer & break reminder",
            "Theo dõi thời lượng mở Messenger trong ngày hoàn toàn cục bộ và nhắc nhẹ nghỉ mắt khi chạm mốc 15–60 phút.",
            "Locally tracks active foreground Messenger time today and displays a gentle break reminder after 15–60 minutes."
    ),

    // ── Appearance, Navigation & Themes (31) ────────────────────────────────
    AMOLED_DARK_THEME(
            "amoled_dark_theme", "msg_amoled_theme", false, Section.APPEARANCE, false,
            "Giao diện đen tuyền AMOLED (Tiết kiệm pin)", "AMOLED pure black theme",
            "Phủ nền đen tuyệt đối #000000 ở Chế độ tối ngay tầng cửa sổ, không gây nóng máy hay hao CPU.",
            "Applies pure #000000 backgrounds in Dark Mode at the Activity window layer with zero CPU spin."
    ),
    MATERIAL_YOU_THEME(
            "material_you_theme", "msg_material_you_theme", false, Section.APPEARANCE, true,
            "Giao diện động Material You (theo hình nền)", "Material You theme",
            "Nhuộm Chế độ tối Messenger theo bảng màu hình nền động Android 12+ (hoặc bảng màu chọn sẵn trên Android 11).",
            "Colors Messenger Dark Mode dynamically using Android 12+ wallpaper Material You palettes."
    ),
    LIQUID_GLASS_TAB_BAR(
            "liquid_glass_tab_bar", "msg_liquid_glass_bar", false, Section.APPEARANCE, false,
            "Thanh điều hướng kính mờ nổi (X0R)", "Liquid glass floating tab bar",
            "Biến thanh điều hướng đáy thành thanh nổi bo tròn hiệu ứng kính mờ bán trong suốt và tự khôi phục khi tắt.",
            "Styles the bottom navigation bar as a floating translucent rounded glass capsule with automatic stock restore."
    ),
    FLOATING_TAB_BAR(
            "floating_tab_bar", "msg_floating_tab_bar", false, Section.APPEARANCE, true,
            "Thanh điều hướng nổi gốc của Messenger", "Floating tab bar",
            "Bật thanh điều hướng dạng viên thuốc nổi phía trên danh sách trò chuyện.",
            "Switches the bottom bar to Messenger's floating pill layout hovering over your chat list."
    ),
    SEE_THROUGH_TAB_BAR(
            "see_through_tab_bar", "msg_see_through_tab_bar", false, Section.APPEARANCE, false,
            "Thanh điều hướng nổi trong suốt", "See-through tab bar",
            "Chỉnh độ trong suốt của thanh điều hướng nổi để thấy đoạn chat cuộn mượt bên dưới.",
            "Adjusts the opacity of the floating bottom tab bar so chats show smoothly underneath."
    ),
    HIDE_TAB_BAR_SCROLLING(
            "hide_tab_bar_scrolling", "msg_hide_tab_bar_scrolling", false, Section.APPEARANCE, true,
            "Tự ẩn thanh điều hướng khi cuộn xuống", "Hide the tab bar while scrolling",
            "Tự động trượt ẩn thanh điều hướng dưới cùng khi cuộn danh sách chat xuống và hiện lại khi cuộn lên.",
            "Slides the bottom navigation bar away while scrolling down and reveals it on scroll up."
    ),
    SWIPE_BETWEEN_TABS(
            "swipe_between_tabs", "msg_swipe_between_tabs", false, Section.APPEARANCE, true,
            "Vuốt ngang để chuyển mục thanh điều hướng", "Swipe between tabs",
            "Vuốt trái/phải ngay trên màn hình hộp thư để chuyển nhanh giữa các mục ở thanh điều hướng dưới.",
            "Lets you swipe horizontally across the inbox to switch bottom navigation tabs."
    ),
    CUSTOM_TAB_ICONS(
            "custom_tab_icons", "msg_custom_tab_icons", false, Section.APPEARANCE, true,
            "Biểu tượng thanh điều hướng nét mảnh tùy chỉnh", "Your own tab icons",
            "Chuyển các biểu tượng thanh điều hướng dưới sang phong cách nét mảnh tối giản hoặc dùng ảnh riêng của bạn.",
            "Swaps bottom bar icons to clean minimal outlined glyphs or custom user-picked PNG icons."
    ),
    TRANSLUCENT_CHAT_BARS(
            "translucent_chat_bars", "msg_translucent_chat_bars", false, Section.APPEARANCE, false,
            "Thanh trên & ô soạn tin kính mờ trong suốt", "Translucent chat bars",
            "Làm thanh tiêu đề và ô soạn tin trong khung chat trở nên trong suốt làm mờ như iOS với tin nhắn cuộn phía sau.",
            "Makes the chat top bar and composer frosted translucent so messages scroll underneath."
    ),
    ENABLE_CHAT_HEADS_SPLIT(
            "enable_chat_heads_split", "msg_enable_chat_heads", true, Section.APPEARANCE, true,
            "Bật Bong bóng chat & Chia đôi màn hình", "Enable chat heads & split screen",
            "Chọn chế độ Bong bóng chat, Bong bóng Android hoặc Mặc định gốc, đồng thời bật đầy đủ chia đôi màn hình.",
            "Lets you pick Chat Heads, Android Bubbles, or Stock floating mode and unlocks full split-screen resizing."
    ),
    KEEP_SCREEN_AWAKE(
            "keep_screen_awake", "msg_keep_screen_awake", false, Section.APPEARANCE, false,
            "Giữ màn hình luôn sáng trong Messenger", "Keep screen awake",
            "Ngăn màn hình tự tắt khi đang đọc tin nhắn dài hoặc theo dõi cuộc trò chuyện.",
            "Applies FLAG_KEEP_SCREEN_ON while Messenger activities are in the foreground."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name", null, false, Section.APPEARANCE, true,
            "Đổi tên hiển thị ứng dụng", "Custom app name",
            "Tùy chỉnh tên hiển thị của Messenger trên màn hình chính khi vá.",
            "Overrides the launcher display label of Messenger at patch time."
    ),
    HIDE_STORIES_TAB(
            "hide_stories_tab", "msg_hide_stories_tab", false, Section.APPEARANCE, true,
            "Ẩn mục Tin ở thanh điều hướng dưới", "Hide Stories tab",
            "Gỡ bỏ mục Tin khỏi thanh điều hướng dưới cùng.",
            "Removes the Stories tab from the bottom navigation bar."
    ),
    SHOW_MENU_TAB(
            "show_menu_tab", "msg_show_menu_tab", false, Section.APPEARANCE, true,
            "Hiện mục Menu trên thanh điều hướng dưới", "Show Menu tab",
            "Khôi phục mục Menu ngay trên thanh điều hướng đáy cho các tài khoản bị đổi sang thanh trượt bên.",
            "Restores Messenger's own Menu tab onto the bottom navigation bar."
    ),
    SHOW_PEOPLE_TAB(
            "show_people_tab", "msg_show_people_tab", false, Section.APPEARANCE, true,
            "Hiện mục Danh bạ trên thanh điều hướng dưới", "Show People tab",
            "Đưa mục Danh bạ trở lại thanh điều hướng đáy ngay sau mục Đoạn chat.",
            "Restores the People tab to the bottom navigation bar right after Chats."
    ),
    SHOW_SETTINGS_TAB(
            "show_settings_tab", "msg_show_settings_tab", false, Section.APPEARANCE, true,
            "Hiện mục Cài đặt trên thanh điều hướng dưới", "Show settings tab",
            "Đặt mục Cài đặt tài khoản ở cuối thanh điều hướng đáy để mở chỉ với 1 chạm.",
            "Adds Messenger's own Settings tab at the end of the bottom navigation bar."
    ),
    SHOW_INSTANTS_TAB(
            "show_instants_tab", "msg_show_instants_tab", false, Section.APPEARANCE, true,
            "Hiện mục Instants giữa thanh điều hướng", "Show Instants tab",
            "Đưa mục Instants vào vị trí chính giữa thanh điều hướng dưới cùng.",
            "Places the Instants tab in the center of the bottom navigation bar."
    ),
    HIDE_TAB_LABELS(
            "hide_tab_labels", "msg_hide_tab_labels", false, Section.APPEARANCE, true,
            "Ẩn chữ dưới biểu tượng thanh điều hướng", "Hide tab labels",
            "Gỡ dòng chữ mô tả dưới thanh điều hướng dưới, chỉ giữ biểu tượng gọn gàng (vẫn giữ trợ năng đọc màn hình).",
            "Removes text labels under bottom bar icons for a cleaner minimal look while keeping accessibility descriptions."
    ),
    HIDE_TAB_BADGES(
            "hide_tab_badges", "msg_hide_tab_badges", false, Section.APPEARANCE, true,
            "Ẩn chấm đỏ & số đếm trên thanh điều hướng", "Hide tab badges",
            "Ẩn các chấm thông báo đỏ và số đếm trên thanh điều hướng dưới cùng và nút Facebook ở góc trên.",
            "Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button."
    ),
    USE_SYSTEM_EMOJI(
            "use_system_emoji", "msg_use_system_emoji", false, Section.APPEARANCE, true,
            "Dùng bộ Emoji gốc của điện thoại", "Use system emoji",
            "Hiển thị biểu tượng cảm xúc theo bộ phông Emoji của hệ thống thay vì bộ Emoji của Meta (giữ nguyên biểu tượng Thích).",
            "Renders emoji using your device's native system emoji font instead of Meta's bundled emoji."
    ),
    USE_OWN_FONT(
            "use_own_font", "msg_use_own_font", false, Section.APPEARANCE, true,
            "Dùng phông chữ hệ thống hoặc tệp .ttf/.otf riêng", "Use your own font",
            "Hiển thị văn bản Messenger theo phông chữ của điện thoại hoặc tệp phông .ttf/.otf bạn chọn (giữ nguyên Emoji).",
            "Renders Messenger text in your device's system font or a custom .ttf/.otf file while preserving emoji."
    ),
    ALLOW_LANDSCAPE(
            "allow_landscape", "msg_allow_landscape", false, Section.APPEARANCE, true,
            "Cho phép xoay ngang màn hình", "Allow landscape",
            "Mở khóa xoay ngang theo cài đặt tự động xoay của máy để gõ phím rộng và xem ảnh/video thoải mái hơn.",
            "Unlocks landscape orientation following your phone's auto-rotate setting for wider typing and media viewing."
    ),
    SCREEN_REFRESH_RATE(
            "screen_refresh_rate", "msg_screen_refresh_rate", false, Section.APPEARANCE, false,
            "Tùy chỉnh tần số quét màn hình (60/90/120Hz)", "Screen refresh rate",
            "Yêu cầu màn hình chạy đúng tần số quét đã chọn (60Hz, 90Hz, 120Hz hoặc Tối đa) khi mở Messenger.",
            "Requests your preferred display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows."
    ),
    BLUR_BEHIND_MENUS(
            "blur_behind_menus", "msg_blur_behind_menus", false, Section.APPEARANCE, false,
            "Làm mờ nền phía sau menu (Android 12+)", "Blur behind menus (Android 12+)",
            "Tạo hiệu ứng làm mờ kính kiểu iPhone phía sau menu nhấn giữ tin nhắn, đoạn chat và các hộp thoại nổi.",
            "Adds native GPU backdrop blur behind long-press message/chat menus and popup sheets on Android 12+."
    ),
    SLIDE_CHAT_TRANSITIONS(
            "slide_chat_transitions", "msg_slide_chat_transitions", false, Section.APPEARANCE, false,
            "Hiệu ứng trượt ngang khi mở/đóng đoạn chat", "Slide chats in and out",
            "Tạo chuyển động trượt ngang mượt mà kiểu iOS mỗi khi mở đoạn chat hoặc vuốt quay về danh sách.",
            "Applies smooth iOS-style horizontal slide animations when opening and closing conversations."
    ),
    THIN_STORY_RINGS(
            "thin_story_rings", "msg_thin_story_rings", false, Section.APPEARANCE, false,
            "Viền vòng Tin mảnh gọn", "Thin story rings",
            "Thu mảnh đường viền màu quanh ảnh đại diện có Tin theo độ dày tùy chọn (tự ẩn luôn khi tắt hàng Tin).",
            "Draws thinner colored story rings around avatars at your chosen thickness (and hides rings when Stories tray is off)."
    ),
    SQUARE_PROFILE_PICTURES(
            "square_profile_pictures", "msg_square_profile_pictures", false, Section.APPEARANCE, true,
            "Ảnh đại diện hình vuông / bo góc", "Square profile pictures",
            "Đổi ảnh đại diện và viền Tin từ hình tròn sang hình vuông hoặc hình vuông bo góc mềm mại.",
            "Displays profile pictures and story rings as squares or softly rounded squares instead of circles."
    ),
    SMALLER_STORIES_ROW(
            "smaller_stories_row", "msg_smaller_stories_row", false, Section.APPEARANCE, false,
            "Thu nhỏ hàng Tin & Ghi chú đầu hộp thư", "Smaller stories row",
            "Thu gọn tỷ lệ hàng bong bóng Tin và Ghi chú phía trên danh sách chat để hiển thị nhiều người hơn.",
            "Scales the Stories and Notes tray more compactly so more contacts fit across the screen."
    ),
    INVISIBLE_BUTTONS(
            "invisible_buttons", "msg_invisible_buttons", false, Section.APPEARANCE, false,
            "Làm mờ / tàng hình các nút tùy chọn", "Invisible buttons",
            "Làm mờ hoặc ẩn hình ảnh của các nút bạn chọn trong khi vẫn giữ nguyên vùng chạm bình thường.",
            "Makes chosen toolbar or composer buttons translucent or invisible while preserving their full tap area."
    ),
    CUSTOM_HOME_HEADER(
            "custom_home_header", "msg_custom_home_header", false, Section.APPEARANCE, false,
            "Tùy chỉnh tiêu đề Trang chủ", "Custom home header",
            "Thay dòng chữ biểu trưng Messenger ở đầu danh sách đoạn chat bằng tên hoặc dòng chữ riêng của bạn.",
            "Replaces the Messenger wordmark at the top of the inbox with your own custom text and optional centering."
    ),
    CUSTOM_LAUNCHER_ICON(
            "custom_launcher_icon", null, false, Section.APPEARANCE, true,
            "Đổi biểu tượng ứng dụng tối giản", "Custom launcher icon",
            "Đổi biểu tượng Messenger trên màn hình chính sang kiểu trắng trên nền đen hoặc đen trên nền trắng ngay khi vá.",
            "Restyles the adaptive launcher icon to minimal white-on-black or black-on-white at patch time."
    ),

    // ── Tracking & Telemetry (7) ────────────────────────────────────────────
    BLOCK_ANALYTICS(
            "block_analytics", "msg_block_analytics", true, Section.TRACKING, false,
            "Chặn tải lên dữ liệu phân tích hành vi", "Stop analytics uploads",
            "Chặn toàn bộ dịch vụ nền tải lên thống kê sử dụng, lịch trình Google Play và bộ xả XAnalytics (giải phóng wakelock an toàn).",
            "Blocks Analytics2 upload services, bound tasks, in-process upload starters, and XAnalytics flush timers safely."
    ),
    STOP_ATTRIBUTION_UPLOADS(
            "stop_attribution_uploads", "msg_stop_attribution_uploads", true, Section.TRACKING, false,
            "Chặn gửi mã định danh quảng cáo", "Stop ad attribution uploads",
            "Ngăn tiến trình đọc mã quảng cáo của điện thoại và đồng bộ trạng thái theo dõi quảng cáo về máy chủ Meta.",
            "Stops the background job that uploads your device's advertising ID and attribution state to Meta."
    ),
    STOP_AD_EVENTS(
            "stop_ad_events", "msg_stop_ad_events", true, Section.TRACKING, false,
            "Chặn ghi nhận hiển thị hộp thư & nhấn quảng cáo", "Stop inbox and ad link logging",
            "Chặn ghi nhận vùng hộp thư đang xem (inbox2_vr) và chặn gửi sự kiện khi nhấn vào liên kết quảng cáo.",
            "Blocks inbox visibility impression logging (inbox2_vr) and ad-link click telemetry events."
    ),
    STOP_DWELL_TRACKING(
            "stop_dwell_tracking", "msg_stop_dwell_tracking", true, Section.TRACKING, false,
            "Chặn đo thời gian dừng mắt trên màn hình", "Stop attention time logging",
            "Chặn báo cáo đo thời gian bạn nhìn từng mục trên màn hình và thứ tự tương tác gửi về Meta.",
            "Stops fine-grained dwell time reports measuring how long you looked at each item on screen."
    ),
    STOP_MQTT_TELEMETRY(
            "stop_mqtt_telemetry", "msg_stop_mqtt_telemetry", true, Section.TRACKING, false,
            "Chặn đo đạc kết nối trực tiếp MQTT", "Stop live connection logging",
            "Thay các gói báo cáo sức khỏe MQTT và nhật ký đẩy thử nghiệm bằng gói ping thuần siêu nhẹ.",
            "Drops MQTT health stats, RTC logs, and experimental push telemetry, falling back to plain pings."
    ),
    STOP_PHONEID_SYNC(
            "stop_phoneid_sync", "msg_stop_phoneid_sync", true, Section.TRACKING, false,
            "Chặn quét danh sách ứng dụng & đồng bộ mã thiết bị", "Stop app list and device ID sharing",
            "Chặn Messenger quét các ứng dụng Meta khác trên máy và chặn phát sóng chia sẻ mã thiết bị PhoneID.",
            "Stops Messenger from enumerating installed Meta apps and broadcasting cross-app PhoneID sync requests."
    ),
    SPOOF_PACKAGE_VERSION(
            "spoof_package_version", null, false, Section.TRACKING, true,
            "Chống Google Play tự cập nhật ghi đè", "Spoof package version",
            "Nâng mã phiên bản lên mức tối đa để chặn Google Play ghi đè (giữ nguyên mã gốc khi ứng dụng tự đọc để tránh lỗi).",
            "Raises android:versionCode to block Play Store overwrites while preserving self-reads of the original version code."
    ),
    DISABLE_AUDIENCE_NETWORK(
            "disable_audience_network", null, true, Section.ADS_AI, false,
            "Vô hiệu hóa SDK quảng cáo Audience Network", "Disable Audience Network",
            "Tắt hoạt động AudienceNetworkActivity trong tệp kê khai để chặn SDK quảng cáo bên thứ ba tự khởi chạy.",
            "Disables AudienceNetworkActivity in AndroidManifest.xml so Meta Audience Network ad activities cannot launch."
    ),
    REMOVE_QUICKSNAP(
            "remove_quicksnap", null, true, Section.DECLUTTER, false,
            "Gỡ bỏ hoàn toàn tính năng QuickSnap / Instants", "Remove QuickSnap",
            "Ẩn và tắt toàn bộ bề mặt QuickSnap khỏi hộp thư, góc xem nhanh, thanh công cụ, tiện ích và thông báo đẩy (áp dụng tại lúc vá).",
            "Removes QuickSnap / S'more ephemeral photo sharing from inbox tray, corner peek, toolbar, widgets, and push handlers (applied at patch time)."
    ),

    // ── Wave V Hardening & Original Innovations (8) ─────────────────────────
    MINICHAT_BOUNDS_ROTATION_GUARD(
            "minichat_bounds_rotation_guard", "msg_minichat_bounds_guard", true, Section.APPEARANCE, false,
            "Chống lệch bong bóng Mini Chat khi xoay màn hình", "Mini Chat rotation & detach guard",
            "Tự khóa tọa độ bong bóng chat trong khung màn hình hiện tại sau khi xoay ngang/dọc hoặc gập màn hình, và dọn sạch trạng thái khi gỡ cửa sổ.",
            "Clamps floating Chat Head coordinates inside active display bounds after rotation or foldable resize and cleans saved state on detach."
    ),
    PRE_SEND_EXIF_SCRUBBER(
            "pre_send_exif_scrubber", "msg_pre_send_exif_scrubber", false, Section.PRIVACY, false,
            "Xóa tọa độ GPS & EXIF ảnh trước khi gửi", "Strip photo GPS & EXIF before send",
            "Tự động gột sạch tọa độ GPS, tên máy ảnh, số sê-ri và dữ liệu XMP/IPTC khỏi ảnh JPEG mà không nén lại chất lượng ảnh (giữ nguyên góc xoay).",
            "Losslessly removes GPS coordinates, camera model, serial, IPTC, and XMP metadata from JPEG uploads while preserving image pixels and orientation."
    ),
    VOICE_SPEED_MEMORY(
            "voice_speed_memory", "msg_voice_speed_memory", true, Section.MEDIA, false,
            "Ghi nhớ tốc độ phát tin nhắn thoại", "Remember voice message playback speed",
            "Tự động giữ nguyên tốc độ phát ưa thích (1.25x, 1.5x, 2.0x) giữa các tin nhắn thoại thay vì bị đưa về 1.0x mỗi lần mở đoạn mới.",
            "Remembers your preferred voice note playback speed (1.25x, 1.5x, 2.0x) across voice notes instead of resetting to 1.0x."
    ),
    METERED_MEDIA_PRELOAD_GUARD(
            "metered_media_preload_guard", "msg_metered_preload_guard", false, Section.TRACKING, false,
            "Tạm dừng tải trước video nặng trên 4G/5G", "Pause heavy media preload on cellular",
            "Tiết kiệm dung lượng di động bằng cách chặn tải ngầm video khi dùng mạng tính phí, vẫn phát ngay khi bạn chủ động bấm xem.",
            "Pauses background video/media prefetching on metered cellular networks while allowing manual taps to play immediately."
    ),
    COMPACT_REPLY_QUOTE_PREVIEW(
            "compact_reply_quote_preview", "msg_compact_reply_quote", false, Section.CONVERSATIONS, false,
            "Thu gọn khung trích dẫn trả lời dài", "Compact quoted reply previews",
            "Giới hạn khung trích dẫn tin nhắn trả lời tối đa 2 dòng gọn gàng để hiển thị được nhiều hội thoại hơn trên màn hình.",
            "Clamps oversized quoted-reply previews to 2 lines with ellipsis so more chat messages remain visible."
    ),
    HIGH_CONTRAST_CHAT_TIMESTAMPS(
            "high_contrast_chat_timestamps", "msg_high_contrast_timestamps", false, Section.APPEARANCE, false,
            "Tăng độ tương phản mốc thời gian chat", "High-contrast chat timestamps",
            "Tăng độ sắc nét chuẩn WCAG AA cho mốc giờ và dòng phân cách ngày trong khung chat ở cả nền tối AMOLED lẫn nền sáng.",
            "Boosts chat timestamp and date divider legibility to WCAG AA contrast in both AMOLED dark and light themes."
    ),
    DOUBLE_BACK_EXIT_GUARD(
            "double_back_exit_guard", "msg_double_back_exit", false, Section.CONVERSATIONS, false,
            "Nhấn Quay lại 2 lần để thoát Messenger", "Confirm double-back to exit",
            "Yêu cầu bấm hoặc vuốt Quay lại 2 lần trong 2 giây ở màn hình chính để tránh thoát nhầm ứng dụng khi dùng cử chỉ Android.",
            "Requires pressing Back twice within 2 seconds on the home screen to avoid accidental app exits."
    ),
    THERMAL_SCROLL_GOVERNOR(
            "thermal_scroll_governor", "msg_thermal_scroll_governor", true, Section.APPEARANCE, false,
            "Bộ điều tốc nhiệt & pin thích ứng Aurora", "Adaptive thermal & battery scroll governor",
            "Tự hạ mượt hiệu ứng và tần số quét nền khi máy nóng hoặc bật Tiết kiệm pin nhờ AuroraPerformanceGovernor mà không đổi cài đặt gốc.",
            "Softly throttles decorative animations and refresh rate under thermal load or Battery Saver via AuroraPerformanceGovernor without changing saved settings."
    );

    public enum Section {
        SETUP("Nền tảng & Tương thích", "Setup & Coexistence"),
        PRIVACY("Quyền riêng tư, Tàng hình & Cuộc gọi", "Privacy, Ghost Mode & Calls"),
        ADS_AI("Chặn Quảng cáo & Meta AI", "Ads & Meta AI"),
        DECLUTTER("Dọn dẹp Hộp thư & Thanh điều hướng", "Inbox & Tab Declutter"),
        MEDIA("Ảnh, Video, Máy ảnh & Âm thanh", "Media, Camera & Audio"),
        CONVERSATIONS("Trò chuyện, Công cụ & Trình đơn", "Conversations & Power Tools"),
        APPEARANCE("Giao diện, Chủ đề & Hiệu ứng", "Appearance, Themes & Effects"),
        TRACKING("Chặn Theo dõi & Hệ thống", "Tracking & System");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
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

    MessengerPatchFeature(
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

    public boolean isToggleable() {
        return prefKey != null;
    }

    public static MessengerPatchFeature byId(String id) {
        if (id == null) return null;
        for (MessengerPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
