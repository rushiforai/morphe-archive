/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

/**
 * Curated Messenger X0R flagship feature catalog (85 modular patches),
 * synced 1:1 with Kotlin {@code MessengerFeatureId}.
 *
 * <p>Every feature carries polished 100% Vietnamese ({@code titleVi}/{@code descVi}) and
 * 100% English ({@code titleEn}/{@code descEn}) copy.
 */
public enum MessengerPatchFeature {
    // ── 1. Quyền riêng tư, Tàng hình & Bảo mật (32) ──────────────────────────────────────
    RECALLED_MESSAGE_VAULT(
            "recalled_message_vault", "msg_recalled_message_vault", true, Section.PRIVACY, false,
            "Chống thu hồi tin nhắn & Kho lưu trữ (Mọi loại tin)", "Recalled Message Vault (All message types)",
            "Giữ hiển thị tin nhắn văn bản, ảnh, video, ghi âm, nhãn dán, tệp và liên kết bị thu hồi ngay trong đoạn chat kèm nhãn đỏ [Đã thu hồi], lưu lịch sử sửa tin nhắn, khôi phục dòng xem trước hộp thư và lưu vào Kho cục bộ có tìm kiếm.",
            "Keeps recalled text, photos, videos, voice notes, stickers, files, and links visible in-chat with a crimson [Recalled] badge, captures edit history, restores inbox previews, and archives items into a searchable local Vault."
    ),
    X0R_EPHEMERAL_CAPTURE(
            "x0r_ephemeral_capture", "msg_x0r_ephemeral_capture", true, Section.PRIVACY, false,
            "Xem lại Ảnh 1 lần vô hạn & Chặn báo chụp", "View-Once unlimited replay & stealth screenshot",
            "Mở khóa xem lại ảnh/video Xem 1 lần không giới hạn (kể cả ảnh đã xem được lưu trong Kho X0R), cho phép chụp/quay màn hình và chặn thông báo phát hiện chụp màn hình.",
            "Unlocks unlimited View-Once photo/video replay (including archived restoration), enables screen capture on ephemeral media, and suppresses screenshot detection alerts."
    ),
    HIDE_READ_RECEIPTS(
            "hide_read_receipts", "msg_hide_read_receipts", true, Section.PRIVACY, false,
            "Ẩn trạng thái đã xem", "Hide read receipts",
            "Chặn gửi báo đã xem ở cả trò chuyện thường, ModularSync lẫn trò chuyện mã hóa E2EE.",
            "Blocks read receipt reports across standard, ModularSync, and E2EE MSYS conversations."
    ),
    MARK_CHATS_READ_LOCALLY(
            "mark_chats_read_locally", "msg_mark_chats_read_locally", true, Section.PRIVACY, false,
            "Tự đánh dấu đã đọc cục bộ khi mở chat", "Mark chats read locally when opened",
            "Tự động đánh dấu đoạn chat đã đọc ngay trên máy (xóa chữ in đậm và giảm số chưa đọc) khi mở xem mà không gửi báo Đã xem lên máy chủ.",
            "Automatically marks conversations read locally on this phone (clearing bold text and badge counts) when opened, without sending Seen."
    ),
    LOCAL_READ_STATE(
            "local_read_state", "msg_local_read_state", true, Section.PRIVACY, false,
            "Đánh dấu đã đọc chỉ trên máy này", "Mark as read stays on this phone",
            "Bấm Đánh dấu đã đọc ngoài danh sách chat chỉ xóa in đậm và số chưa đọc trên máy mà không gửi báo Đã xem lên máy chủ.",
            "Pressing Mark as read in the chat list clears unread styling and badge counts locally without notifying the sender."
    ),
    MARK_READ_BUTTON(
            "mark_read_button", "msg_mark_read_button", true, Section.PRIVACY, false,
            "Nút dấu tích xanh đánh dấu đã đọc cục bộ", "Mark as read button in chat",
            "Thêm nút dấu tích xanh nổi trong đoạn chat: bấm để đánh dấu đã đọc cục bộ không gửi Đã xem, hoặc nhấn giữ để xác nhận gửi Đã xem lên máy chủ.",
            "Adds a floating blue checkmark button in chat: tap to mark read locally without sending Seen, or long-press to confirm sending a remote Seen receipt."
    ),
    HIDE_TYPING_INDICATOR(
            "hide_typing_indicator", "msg_hide_typing", true, Section.PRIVACY, false,
            "Ẩn trạng thái đang gõ", "Hide typing indicator",
            "Chặn báo đang soạn tin ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.",
            "Blocks outgoing typing indicators across both regular and E2EE MSYS chats."
    ),
    ANONYMOUS_STORIES(
            "anonymous_stories", "msg_anonymous_stories", true, Section.PRIVACY, false,
            "Xem Tin (Story) ẩn danh", "View stories anonymously",
            "Xem Tin mà không gửi lượt đã xem về máy chủ Meta.",
            "Prevents Messenger from marking stories as seen on Meta servers."
    ),
    APPEAR_OFFLINE(
            "appear_offline", "msg_appear_offline", false, Section.PRIVACY, false,
            "Ẩn trạng thái trực tuyến (Vẫn thấy người khác)", "Appear offline (Keep others' active dots)",
            "Chặn báo trực tuyến chiều gửi đi ở cả 4 kênh nhưng vẫn nhìn thấy chấm xanh của bạn bè.",
            "Suppresses all 4 outbound presence channels while keeping other people's green active dots visible."
    ),
    HIDE_DELIVERY_RECEIPTS(
            "hide_delivery_receipts", "msg_hide_delivery_receipts", false, Section.PRIVACY, false,
            "Ẩn trạng thái đã nhận tin", "Hide delivery receipts",
            "Chặn gửi báo đã nhận tin nhắn an toàn sau khi xả hàng đợi, không tích tụ gói tin.",
            "Drops outbound /t_dr_batch delivery receipts cleanly after holder drain without queuing backlog."
    ),
    X0R_SENSITIVE_LEAK_GUARD(
            "x0r_sensitive_leak_guard", "msg_x0r_sensitive_leak_guard", true, Section.PRIVACY, false,
            "Lá chắn chống lộ CCCD, Số thẻ & Mã OTP", "Sensitive leak guard (CCCD / Card / OTP)",
            "Phát hiện ngoại tuyến số thẻ ngân hàng (kiểm tra Luhn), CCCD 12 số và mã OTP trong ô soạn tin trước khi gửi, kèm nút xóa nhanh 1 chạm.",
            "Detects Luhn-verified payment cards, 12-digit Vietnam CCCD IDs, and bank OTP codes offline in the composer before sending."
    ),
    PHISHING_LINK_GUARD(
            "phishing_link_guard", "msg_phishing_link_guard", true, Section.PRIVACY, false,
            "Lá chắn chống liên kết giả mạo & Punycode", "Phishing & punycode link guard",
            "Kiểm tra ngoại tuyến mọi liên kết sau khi bóc lớp chuyển hướng để cảnh báo trước tên miền Punycode (xn--), ký tự giả mạo, địa chỉ IP trần, link rút gọn và trang giả danh ngân hàng hoặc Meta.",
            "Inspects clicked links offline after unwrapping redirect shims and warns before opening Punycode (xn--), homograph domains, raw IP links, shorteners, or bank and Meta lookalikes."
    ),
    CLEAN_TRACKING_URLS(
            "clean_tracking_urls", "msg_clean_tracking_urls", true, Section.PRIVACY, false,
            "Làm sạch mã theo dõi liên kết (fbclid / utm)", "Clean tracking URLs",
            "Tự giải nén liên kết chuyển hướng l.facebook.com và xóa sạch fbclid, utm_*, igsh, si trước khi mở trình duyệt.",
            "Unwraps l.facebook.com link shims and strips fbclid, utm_*, igsh, si, and referral parameters before opening links."
    ),
    PRE_SEND_EXIF_SCRUBBER(
            "pre_send_exif_scrubber", "msg_pre_send_exif_scrubber", false, Section.PRIVACY, false,
            "Xóa tọa độ GPS & EXIF ảnh trước khi gửi", "Strip photo GPS & EXIF before send",
            "Tự động gột sạch tọa độ GPS, tên máy ảnh, số sê-ri và dữ liệu XMP/IPTC khỏi ảnh JPEG mà không nén lại chất lượng ảnh (giữ nguyên góc xoay).",
            "Losslessly removes GPS coordinates, camera model, serial, IPTC, and XMP metadata from JPEG uploads while preserving image pixels and orientation."
    ),
    X0R_VAULT_ENCRYPTED_BACKUP(
            "x0r_vault_encrypted_backup", "msg_x0r_vault_encrypted_backup", true, Section.PRIVACY, false,
            "Sao lưu Kho thu hồi mã hóa AES-256", "Encrypted Vault backup (AES-256)",
            "Xuất toàn bộ Kho tin nhắn thu hồi ra file .x0r mã hóa PBKDF2 + AES-256-GCM có mật khẩu bảo vệ vào Download/Zaxor/Messenger/Backups/.",
            "Exports your Recalled Message Vault into a password-protected PBKDF2 + AES-256-GCM .x0r archive in Downloads."
    ),
    X0R_VAULT_HTML_EXPORTER(
            "x0r_vault_html_exporter", "msg_x0r_vault_html_exporter", true, Section.PRIVACY, false,
            "Xuất bằng chứng Kho thu hồi ra .HTML in PDF", "Vault HTML evidence exporter",
            "Xuất toàn bộ Kho tin nhắn thu hồi (đủ người gửi, giờ gửi & giờ thu hồi HH:mm:ss) ra file .html đẹp chuẩn in A4 PDF trong Download/Zaxor/Messenger/Exports/.",
            "Exports your Recalled Message Vault into a styled, XSS-safe, print-ready A4 .html evidence dossier in Downloads."
    ),
    X0R_VAULT_AUTO_PRUNE_POLICY(
            "x0r_vault_auto_prune_policy", "msg_x0r_vault_auto_prune_policy", true, Section.PRIVACY, false,
            "Chính sách tự dọn & giới hạn Kho thu hồi", "Vault retention policy",
            "Tùy chọn thời gian lưu trữ Kho thu hồi (Vĩnh viễn / 30 ngày / 90 ngày) trong bảng Kính Lỏng giúp máy luôn nhẹ.",
            "Configures Recalled Vault retention hygiene (Forever / 30 days / 90 days) via a Liquid Glass sheet."
    ),
    MESSENGER_APP_LOCK(
            "messenger_app_lock", "msg_app_lock", false, Section.PRIVACY, false,
            "Khóa ứng dụng Sinh trắc học & Mã PIN", "Biometric & PIN app lock",
            "Bảo vệ Messenger bằng vân tay, khuôn mặt hoặc mã PIN thiết bị kèm lá chắn chống chụp màn hình tự khóa khi rời ứng dụng (không bị tắt bởi Tạm dừng tổng).",
            "Protects Messenger with BiometricPrompt or device PIN behind a fail-closed FLAG_SECURE shield on resume (immune to Master Pause)."
    ),
    X0R_PER_CHAT_LOCK(
            "x0r_per_chat_lock", "msg_x0r_per_chat_lock", false, Section.PRIVACY, false,
            "Khóa sinh trắc học riêng từng đoạn chat", "Per-chat biometric vault lock",
            "Yêu cầu xác thực vân tay, khuôn mặt hoặc mã PIN mỗi khi mở các đoạn chat nhạy cảm đã chọn, che kín màn hình cho tới khi mở khóa.",
            "Protects selected private conversations behind an opaque privacy curtain requiring biometric or device PIN verification before revealing messages."
    ),
    SECURE_CHAT(
            "secure_chat", "msg_secure_chat", false, Section.PRIVACY, false,
            "Khóa riêng tư & ẩn xem trước đa nhiệm", "Secure chat & hide in Recents",
            "Che nội dung Messenger trong màn hình ứng dụng gần đây để bảo vệ tin nhắn riêng tư.",
            "Applies FLAG_SECURE to hide Messenger chat previews in Android Recents."
    ),
    X0R_PRIVACY_BLUR_MODE(
            "x0r_privacy_blur_mode", "msg_x0r_privacy_blur_mode", false, Section.PRIVACY, false,
            "Chế độ làm mờ kính chống nhìn trộm", "Privacy anti-peep blur mode",
            "Phủ lớp kính mờ chống nhìn trộm lên màn hình Messenger khi ngồi quán cafe hoặc quay clip, chạm nút để hé xem nhanh 5 giây.",
            "Applies a privacy blur shield over Messenger in public places or screen recordings with a 5-second tap-to-peek toggle."
    ),
    X0R_HIDE_CHAT_AVATARS_PRIVACY(
            "x0r_hide_chat_avatars_privacy", "msg_x0r_hide_chat_avatars_privacy", false, Section.PRIVACY, false,
            "Ẩn ảnh đại diện khi ngồi chỗ đông người", "Stealth hide contact avatars",
            "Che ảnh đại diện liên hệ ngoài hộp thư và tiêu đề đoạn chat để chống nhìn trộm hoặc quay màn hình.",
            "Hides contact profile photos in inbox and chat headers for public privacy or clean recordings."
    ),
    X0R_INCOGNITO_KEYBOARD(
            "x0r_incognito_keyboard", "msg_x0r_incognito_keyboard", false, Section.PRIVACY, false,
            "Bàn phím ẩn danh (Chặn Gboard/Samsung học từ)", "Incognito keyboard mode",
            "Gắn cờ IME_FLAG_NO_PERSONALIZED_LEARNING lên ô soạn tin để bàn phím không lưu lại từ ngữ riêng tư của bạn vào từ điển gợi ý.",
            "Sets IME_FLAG_NO_PERSONALIZED_LEARNING on Messenger's composer so keyboards never learn your private messages."
    ),
    X0R_COPY_WITHOUT_FORMATTING(
            "x0r_copy_without_formatting", "msg_x0r_copy_without_formatting", true, Section.PRIVACY, false,
            "Sao chép sạch (Xóa ký tự ẩn & mã theo dõi)", "Clean copy sanitizer",
            "Tự động gột sạch ký tự tàng hình (ZWSP/BOM) và tham số theo dõi khi sao chép văn bản hoặc liên kết từ Messenger.",
            "Strips invisible zero-width tracking characters and tracking query params when copying text."
    ),
    X0R_DISABLE_LINK_PREVIEWS(
            "x0r_disable_link_previews", "msg_x0r_disable_link_previews", false, Section.PRIVACY, false,
            "Tắt thẻ xem trước liên kết (Tiết kiệm 4G/Bảo mật)", "Disable rich URL previews",
            "Chặn tải thẻ xem trước liên kết cồng kềnh để tiết kiệm dữ liệu di động và hạn chế lộ siêu dữ liệu trình lấy preview.",
            "Disables rich URL preview cards to save mobile data and prevent preview-fetcher metadata leaks."
    ),
    CONFIRM_BEFORE_CALL(
            "confirm_before_call", "msg_confirm_before_call", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi gọi", "Ask before a call",
            "Hiện hộp thoại xác nhận trước khi đổ chuông mỗi khi bấm nút gọi thoại hoặc gọi video.",
            "Shows a confirmation dialog before starting an audio or video call so stray taps never ring anyone."
    ),
    X0R_SILENT_INCOMING_CALLS(
            "x0r_silent_incoming_calls", "msg_x0r_silent_incoming_calls", false, Section.PRIVACY, false,
            "Khiên cuộc gọi đến im lặng không chiếm màn hình", "Silent incoming call shield",
            "Tắt chuông, tắt rung và chặn màn hình cuộc gọi đến bật đè toàn màn hình khi đang bận hoặc chơi game, chỉ giữ thông báo yên tĩnh.",
            "Silences incoming call ringing, vibration, and full-screen interruptions while preserving a quiet heads-down call notification."
    ),
    RECORD_CALLS(
            "record_calls", "msg_record_calls", false, Section.PRIVACY, true,
            "Ghi âm cuộc gọi thoại & video", "Record calls",
            "Thêm nút Ghi âm nổi trong cuộc gọi để lưu cả hai chiều vào thư mục Recordings/Messenger Calls (không cần root).",
            "Adds a floating Record pill during calls saving dual-side audio to Recordings/Messenger Calls via non-root MediaStore."
    ),
    X0R_STRANGER_SEND_GUARD(
            "x0r_stranger_send_guard", "msg_x0r_stranger_send_guard", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi nhắn người lạ", "Stranger first-send guard",
            "Yêu cầu xác nhận trước khi gửi tin nhắn đầu tiên tới người chưa kết bạn để tránh gửi nhầm.",
            "Prompts for confirmation before sending your first message to a non-friend contact to prevent accidental outreach."
    ),
    X0R_VIP_PRESENCE_RADAR(
            "x0r_vip_presence_radar", "msg_x0r_vip_presence_radar", false, Section.PRIVACY, false,
            "Ra-đa theo dõi người đặc biệt", "VIP contact presence radar",
            "Ghi nhận thời điểm hoạt động gần nhất của danh sách liên hệ ưu tiên ngay trên máy với giới hạn giãn cách thông báo thông minh.",
            "Tracks latest observed activity for chosen VIP contacts on-device with cooldown-protected local alerts."
    ),
    SHOW_RECOVERY_CODE(
            "show_recovery_code", "msg_show_recovery_code", true, Section.PRIVACY, false,
            "Hiện mã khôi phục E2EE 40 ký tự", "Show 40-character recovery code",
            "Luôn hiển thị tùy chọn tạo mã khôi phục 40 ký tự trong cài đặt Bộ nhớ tin nhắn mã hóa đầu cuối.",
            "Restores the 40-character recovery code option inside end-to-end encrypted Message Storage settings."
    ),
    BLOCK_META_AI_CHATS(
            "block_meta_ai_chats", "msg_block_meta_ai_chats", false, Section.PRIVACY, false,
            "Chặn mở đoạn chat với Meta AI", "Block Meta AI chats",
            "Ngăn mở khung trò chuyện riêng với Meta AI và bot AI từ tìm kiếm, liên kết hoặc danh sách đoạn chat.",
            "Blocks opening direct threads with Meta AI and AI bots from search, links, or the chat list."
    ),

    // ── 2. Ảnh 4K, Video, Story & Tin nhắn thoại (20) ──────────────────────────────────────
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
    X0R_PHOTO_WATERMARK(
            "x0r_photo_watermark", "msg_x0r_photo_watermark", false, Section.MEDIA, false,
            "Đóng dấu chìm chống trộm ảnh & CCCD", "Pre-send photo anti-fraud watermark",
            "Tự động đóng chữ chìm chéo (CHỈ DÙNG XÁC MINH — KHÔNG SAO CHÉP hoặc tên shop + ngày giờ) lên ảnh trước khi gửi để chống trộm ảnh CCCD & hàng hóa.",
            "Stamps a customizable diagonal anti-theft / ID-verification watermark directly onto outgoing photos before send."
    ),
    SAVE_ANY_STORY(
            "save_any_story", "msg_save_any_story", true, Section.MEDIA, false,
            "Lưu mọi Tin (Story) của người khác", "Save any story",
            "Thêm tùy chọn Lưu vào menu dấu ba chấm (⋮) khi xem Tin ảnh hoặc video của bạn bè để tải thẳng về máy.",
            "Adds Messenger's native Save action to the More options menu on other people's photo and video stories."
    ),
    MEDIA_VIEW_HD_SAVER(
            "media_view_hd_saver", "msg_media_view_hd_saver", true, Section.MEDIA, false,
            "Nút tải nhanh HD trong trình xem ảnh & video", "One-tap HD saver in media viewer",
            "Thêm nút tải HD nổi ngay trong trình xem ảnh và video toàn màn hình để lưu bản nét gốc thẳng vào thư mục Download/Zaxor/Messenger.",
            "Adds a floating HD download button inside the fullscreen media viewer to save original photos and videos directly to Download/Zaxor/Messenger."
    ),
    X0R_AVATAR_HD_VIEWER(
            "x0r_avatar_hd_viewer", "msg_x0r_avatar_hd_viewer", true, Section.MEDIA, false,
            "Phóng to & tải ảnh đại diện HD", "Avatar HD zoom & saver",
            "Cho phép xem và tải ảnh đại diện sắc nét trong bảng Kính Lỏng đo dung lượng thực tế.",
            "Lets you inspect and download full-resolution profile avatars via the Liquid Glass quality downloader."
    ),
    X0R_VOICE_SPEED_STUDIO(
            "x0r_voice_speed_studio", "msg_x0r_voice_speed_studio", true, Section.MEDIA, false,
            "Tốc độ nghe tin nhắn thoại tự do 0.75x–3.0x", "Free voice playback speed (0.75x-3.0x)",
            "Phá giới hạn tốc độ nghe voice 2x của Meta, hỗ trợ tùy chỉnh mượt từ 0.75x tới 3.0x trong bảng Kính Lỏng.",
            "Unlocks custom voice note playback speeds from 0.75x up to 3.0x via Android MediaPlayer PlaybackParams."
    ),
    SAVE_VOICE_BUTTON(
            "save_voice_button", "msg_save_voice_button", true, Section.MEDIA, false,
            "Nút Lưu khi nhấn giữ tin nhắn thoại", "Save button for voice messages",
            "Thêm tùy chọn Lưu tin nhắn thoại ngay trong menu nhấn giữ tin nhắn thoại để tải riêng từng đoạn.",
            "Adds a Save voice message action directly to the voice message long-press menu."
    ),
    SAVE_VOICE_MESSAGES(
            "save_voice_messages", "msg_save_voice_messages", false, Section.MEDIA, false,
            "Tự động lưu tin nhắn thoại khi phát", "Save voice messages you play",
            "Tự động lưu mỗi tin nhắn thoại bạn bấm nghe vào thư mục Recordings/Messenger (chống lưu trùng).",
            "Automatically saves played voice messages to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated)."
    ),
    X0R_SEND_ANY_FILE(
            "x0r_send_any_file", "msg_x0r_send_any_file", true, Section.MEDIA, false,
            "Gửi mọi định dạng tệp đính kèm", "Send any file attachment",
            "Mở trình chọn tệp hệ thống Android để gửi mọi định dạng tài liệu (.zip, .pdf, .apk, .mp3, .docx...) vào đoạn chat.",
            "Opens Android's document picker to attach and share arbitrary file formats (.zip, .pdf, .apk, .mp3, .docx) into Messenger."
    ),
    X0R_STORY_FREEZE_END(
            "x0r_story_freeze_end", "msg_x0r_story_freeze_end", false, Section.MEDIA, false,
            "Giữ Story dừng lại khi hết thời gian", "Story freeze at end",
            "Giữ nguyên Story hiện tại khi chạy hết thanh thời gian thay vì tự nhảy sang Story người tiếp theo; vẫn chạm hoặc vuốt để chuyển thủ công bình thường.",
            "Holds the current Story on screen when its timer finishes instead of auto-advancing to the next user, while keeping manual taps and swipes intact."
    ),
    X0R_UNIVERSAL_VIEW_ONCE(
            "x0r_universal_view_once", "msg_x0r_universal_view_once", false, Section.MEDIA, false,
            "Mở nút gửi ảnh Xem 1 lần ở mọi chat", "Universal view-once composer",
            "Kích hoạt tùy chọn gửi ảnh Xem 1 lần trên toàn bộ cuộc trò chuyện kể cả nhóm chat.",
            "Enables the View-Once ephemeral photo option across all conversations including group chats."
    ),
    X0R_AUTO_MUTE_VIDEOS(
            "x0r_auto_mute_videos", "msg_x0r_auto_mute_videos", false, Section.MEDIA, false,
            "Tự động tắt tiếng video trong chat", "Auto-mute inline chat videos",
            "Tự động đưa âm lượng video về 0 khi bấm xem trong đoạn chat để tránh phát tiếng lớn đột ngột ở văn phòng hoặc lớp học.",
            "Automatically mutes inline chat video players so accidental taps never blast audio in quiet places."
    ),
    X0R_DISABLE_AUTO_PLAY_GIFS(
            "x0r_disable_auto_play_gifs", "msg_x0r_disable_auto_play_gifs", false, Section.MEDIA, false,
            "Tắt tự động phát GIF & Nhãn dán động", "Disable auto-playing GIFs",
            "Dừng phát lặp vô tận ảnh động GIF và nhãn dán động trong khung chat giúp đỡ rối mắt và tiết kiệm pin.",
            "Stops GIFs and animated stickers from auto-looping endlessly in conversations."
    ),
    X0R_CLIPBOARD_IMAGE_PASTE(
            "x0r_clipboard_image_paste", "msg_x0r_clipboard_image_paste", true, Section.MEDIA, false,
            "Cầu nối dán ảnh từ khay nhớ tạm", "Clipboard image paste bridge",
            "Cho phép dán và gửi nhanh ảnh đang sao chép trong khay nhớ tạm Android trực tiếp vào Messenger.",
            "Bridges copied Android clipboard images straight into Messenger for one-tap sharing."
    ),
    X0R_NATIVE_CAMERA_STORY(
            "x0r_native_camera_story", "msg_x0r_native_camera_story", false, Section.MEDIA, false,
            "Camera gốc của máy & Story video dài hơn", "Native camera & longer Story bridge",
            "Mở nhanh ứng dụng Camera gốc chất lượng cao của điện thoại và mở rộng giới hạn thời lượng video Story lên tới 5 phút.",
            "Launches your device's native high-quality camera app and raises client-side Story video duration ceilings up to 5 minutes."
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
    FIX_PHOTOS_PICKER(
            "fix_photos_picker", null, true, Section.MEDIA, true,
            "Sửa lỗi bấm nút Google Photos không mở", "Fix Photos picker button not opening",
            "Khắc phục lỗi chặn trình chọn ảnh bên ngoài trên cả khung soạn tin mới và cũ.",
            "Bypasses Meta's fail-closed external media picker filter on both new and legacy composers."
    ),
    X0R_QUICKSNAP_DAILY_VAULT(
            "x0r_quicksnap_daily_vault", "msg_x0r_quicksnap_daily_vault", false, Section.MEDIA, true,
            "Lưu ảnh Quicksnap & Kho xem lại cả ngày", "Quicksnap photo saver & Daily Replay Vault",
            "Tự động lưu lại toàn bộ ảnh Quicksnap theo từng ngày (YYYY-MM-DD) để xem lại hết cả ngày hôm đó bất cứ lúc nào và lưu ra Thư viện.",
            "Automatically archives received/viewed Quicksnap photos by day (YYYY-MM-DD) for full-day replay and one-tap Gallery export."
    ),

    // ── 3. Trò chuyện thông minh & Công cụ (27) ──────────────────────────────────────
    EXACT_MESSAGE_TIMESTAMPS(
            "exact_message_timestamps", "msg_exact_message_timestamps", true, Section.CONVERSATIONS, false,
            "Hiện giờ phút giây gửi & thu hồi theo múi giờ", "Exact message & recall timestamps (HH:mm:ss)",
            "Hiển thị chính xác giờ:phút:giây gửi tin nhắn kèm múi giờ tùy chọn theo từng người hoặc toàn ứng dụng, đồng thời hiện rõ giờ:phút:giây đã thu hồi trên cả bong bóng chat lẫn Kho thu hồi.",
            "Shows exact HH:mm:ss sent timestamps with configurable per-contact or global timezone under chat bubbles, plus exact HH:mm:ss recall times on recalled messages and Vault entries."
    ),
    SMART_AUTO_REPLY(
            "smart_auto_reply", "msg_smart_auto_reply", false, Section.CONVERSATIONS, false,
            "Tự động trả lời thông minh & Chế độ yên lặng", "Smart auto-reply & quiet mode",
            "Tự động hồi âm tin nhắn đến theo bộ từ khóa hoặc khung giờ yên lặng với giới hạn giãn cách từng cuộc trò chuyện và chống lặp vòng.",
            "Automatically replies to incoming messages matching keyword rules or active Quiet Mode schedules with per-thread cooldown and loop protection."
    ),
    INLINE_TRANSLATE(
            "inline_translate", "msg_inline_translate", true, Section.CONVERSATIONS, false,
            "Dịch nhanh tin nhắn ngay trong khung chat", "Inline message translator",
            "Hiện nút Dịch nhanh khi nhấn giữ tin nhắn văn bản, hỗ trợ tiếng Việt, Anh, Nhật, Hàn, Trung và cho phép ghim nhãn bản dịch ngay dưới tin nhắn.",
            "Surfaces an on-demand Translate pill when long-pressing text messages with VI, EN, JA, KO, and ZH targets plus optional pinned translation badges."
    ),
    X0R_QUICK_MACROS(
            "x0r_quick_macros", "msg_x0r_quick_macros", true, Section.CONVERSATIONS, false,
            "Tin nhắn mẫu nhanh & lệnh gõ tắt /calc", "Quick macros & slash commands",
            "Tự động bung lệnh gõ tắt (/stk, /dc, /calc 250000*4) ngay trong ô chat và cung cấp bảng Kính Lỏng chọn mẫu câu 1 chạm.",
            "Expands custom slash triggers (/stk, /dc, /calc) inline while typing and offers a Liquid Glass quick-reply snippet sheet."
    ),
    X0R_CONTACT_NOTES(
            "x0r_contact_notes", "msg_x0r_contact_notes", true, Section.CONVERSATIONS, false,
            "Sổ tay ghi chú riêng từng người", "Per-contact private notes",
            "Lưu ghi chú riêng tư ngay trên máy theo từng đoạn chat (SĐT, địa chỉ, công nợ, sinh nhật...) trong bảng Kính Lỏng.",
            "Saves private on-device notepad entries per conversation (phone, address, orders, birthdays) in a Liquid Glass sheet."
    ),
    X0R_MESSAGE_REMINDER(
            "x0r_message_reminder", "msg_x0r_message_reminder", true, Section.CONVERSATIONS, false,
            "Hẹn nhắc trả lời tin nhắn", "Message follow-up reminder",
            "Đặt lịch nhắc cục bộ (15 phút, 1 giờ, 3 giờ hoặc sáng mai 08:00) để không bao giờ bỏ sót tin nhắn quan trọng.",
            "Schedules local reminder notifications (15m, 1h, 3h, or tomorrow 08:00) so important chats are never forgotten."
    ),
    X0R_SCHEDULED_DISPATCH(
            "x0r_scheduled_dispatch", "msg_x0r_scheduled_dispatch", true, Section.CONVERSATIONS, false,
            "Hàng đợi hẹn giờ gửi tin nhắn", "Scheduled message dispatch queue",
            "Đặt lịch hẹn giờ gửi tin nhắn cục bộ, tự sao chép sẵn nội dung vào khay nhớ tạm và bắn thông báo nhắc gửi 1 chạm đúng thời điểm.",
            "Schedules local timed message reminders with automatic clipboard staging and one-tap dispatch notifications."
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
    PIN_MORE_CHATS(
            "pin_more_chats", "msg_pin_more_chats", true, Section.CONVERSATIONS, false,
            "Ghim không giới hạn đoạn chat lên đầu", "Pin more chats",
            "Mở rộng giới hạn ghim đoạn chat và lưu thêm các đoạn chat ghim ngay trên máy (tới 20 đoạn chat).",
            "Raises the pinned chat cap and stores overflow pinned conversations locally (up to 20 pinned chats)."
    ),
    X0R_E2EE_PINNED_BANNER(
            "x0r_e2ee_pinned_banner", "msg_x0r_e2ee_pinned_banner", true, Section.CONVERSATIONS, false,
            "Thanh tin nhắn ghim nổi cho chat mã hóa", "E2EE pinned message banner",
            "Hiển thị thanh ghim tin nhắn gọn gàng trên đầu đoạn chat mã hóa đầu cuối với nút xem nhanh, sao chép và bỏ ghim 1 chạm.",
            "Renders a sleek floating pinned-message bar at the top of encrypted chats with one-tap view, copy, and unpin."
    ),
    UNSEND_SEVERAL_MESSAGES(
            "unsend_several_messages", "msg_unsend_several_messages", true, Section.CONVERSATIONS, false,
            "Thu hồi hàng loạt nhiều tin nhắn cùng lúc", "Unsend several messages",
            "Thêm nút Chọn thêm vào hộp thoại Thu hồi để tích chọn và gỡ hàng loạt tin nhắn bạn đã gửi.",
            "Adds a Pick more button to the Unsend dialog for batch-unsending multiple sent messages."
    ),
    TYPING_IN_CHAT_LIST(
            "typing_in_chat_list", "msg_typing_in_chat_list", true, Section.CONVERSATIONS, true,
            "Hiện trạng thái đang nhập ngoài danh sách chat", "Typing indicator in chat list",
            "Bật hiển thị chữ đang nhập ngay trên dòng tin cuối ở danh sách đoạn chat mà không cần bấm mở khung chat.",
            "Enables Messenger's native typing indicator directly on conversation previews in the inbox list."
    ),
    X0R_THREAD_TIME_JUMP(
            "x0r_thread_time_jump", "msg_x0r_thread_time_jump", true, Section.CONVERSATIONS, false,
            "Nhảy nhanh về tin nhắn đầu tiên", "Thread time-machine jump",
            "Cung cấp nút nhảy 1 chạm lên tin nhắn cũ nhất đã tải trong đoạn chat đang mở mà không cần kéo tay.",
            "Adds a one-tap jump straight to the oldest loaded message in the active conversation without manual scrolling."
    ),
    WRITE_LONGER_NOTES(
            "write_longer_notes", "msg_longer_notes", true, Section.CONVERSATIONS, false,
            "Viết Ghi chú dài hơn (Tới 500 ký tự)", "Write longer notes (Up to 500 chars)",
            "Mở rộng giới hạn 60 ký tự mặc định của Ghi chú lên 120 / 250 / 500 ký tự.",
            "Raises the default 60-character Messenger Notes cap to 120 / 250 / 500 characters."
    ),
    BOLD_ITALIC_TEXT(
            "bold_italic_text", "msg_bold_italic_text", true, Section.CONVERSATIONS, false,
            "Chữ đậm & chữ nghiêng trong khung chat", "Bold and italic text",
            "Thêm nút Đậm và Nghiêng vào thanh công cụ khi bôi đen chữ đang soạn (dùng ký tự Unicode hiển thị trên mọi thiết bị).",
            "Adds Bold and Italic formatting actions to the text selection menu using universal Unicode characters."
    ),
    OPEN_LINKS_EXTERNALLY(
            "open_links_externally", "msg_open_links_externally", true, Section.CONVERSATIONS, false,
            "Mở liên kết bằng trình duyệt ngoài", "Open links externally",
            "Luôn mở liên kết web bằng trình duyệt mặc định của máy thay vì trình duyệt tích hợp trong Messenger.",
            "Always opens web links in your system default browser instead of Messenger's in-app browser."
    ),
    DISABLE_DISAPPEARING_SWIPE(
            "disable_disappearing_swipe", "msg_disable_disappearing_swipe", true, Section.CONVERSATIONS, false,
            "Chặn vuốt lên bật tin nhắn tự hủy", "Disable disappearing messages swipe-up",
            "Ngăn việc vô tình vuốt mạnh lên trong khung chat làm bật chế độ tin nhắn tự hủy.",
            "Prevents accidental upward overscroll gestures from activating disappearing messages."
    ),
    CONFIRM_BEFORE_LIKE(
            "confirm_before_like", "msg_confirm_before_like", false, Section.CONVERSATIONS, false,
            "Hỏi xác nhận trước khi gửi nút Thích nhanh", "Confirm before quick reaction (Like)",
            "Hiện hộp thoại xác nhận trước khi gửi biểu tượng Thích hoặc cảm xúc nhanh để tránh bấm nhầm trong khung chat.",
            "Shows a confirmation dialog before sending a quick thumbs-up or custom emoji reaction so accidental taps never send."
    ),
    X0R_DOUBLE_TAP_ACTION(
            "x0r_double_tap_action", "msg_x0r_double_tap_action", false, Section.CONVERSATIONS, false,
            "Tùy biến cử chỉ chạm đúp chống thả tim nhầm", "Custom double-tap gesture",
            "Chặn thao tác chạm đúp thả cảm xúc nhầm khi lướt tin nhắn cũ hoặc chuyển sang ưu tiên sao chép/dịch.",
            "Prevents accidental double-tap heart reactions while scrolling history or switches double-tap priority to copy/translate."
    ),
    X0R_PREVENT_ACCIDENTAL_VOICE_RECORD(
            "x0r_prevent_accidental_voice_record", "msg_x0r_prevent_accidental_voice_record", false, Section.CONVERSATIONS, false,
            "Chống chạm nhầm nút ghi âm thoại", "Prevent accidental voice clips",
            "Bảo vệ nút Micro trên thanh soạn tin khỏi những cú chạm lướt vô tình gây gửi đoạn ghi âm 1 giây.",
            "Guards the composer microphone button against stray taps that send accidental 1-second audio clips."
    ),
    X0R_KEEP_SCREEN_ON_IN_CHAT(
            "x0r_keep_screen_on_in_chat", "msg_x0r_keep_screen_on_in_chat", false, Section.CONVERSATIONS, false,
            "Giữ sáng màn hình khi đọc đoạn chat dài", "Keep screen awake in chats",
            "Tự giữ màn hình luôn sáng khi đang đọc tin nhắn hoặc tài liệu dài trong Messenger và tự tắt khi rời ứng dụng.",
            "Keeps the screen awake while reading long chats or documents inside Messenger."
    ),
    X0R_INLINE_VIDEO_PIP(
            "x0r_inline_video_pip", "msg_x0r_inline_video_pip", false, Section.CONVERSATIONS, false,
            "Phát link Video nổi ngay trong đoạn chat", "Inline floating video player",
            "Mở liên kết YouTube, TikTok, Instagram Reel và Facebook Watch trong cửa sổ nổi ngay trên khung chat sau khi qua khiên chống lừa đảo.",
            "Plays shared YouTube, TikTok, Instagram Reel, and Facebook Watch links inside a floating window over your chat after phishing checks pass."
    ),
    X0R_KEYWORD_SHIELD(
            "x0r_keyword_shield", "msg_x0r_keyword_shield", false, Section.CONVERSATIONS, false,
            "Khiên lọc & che tin nhắn theo từ khóa", "Keyword message shield",
            "Tự động che các tin nhắn chứa từ khóa rác, tiết lộ nội dung phim hoặc từ nhạy cảm theo danh sách bạn tự định nghĩa.",
            "Automatically masks chat messages matching your custom diacritic-insensitive keyword list to filter spoilers or spam."
    ),
    X0R_ACTION_MENU_EDITOR(
            "x0r_action_menu_editor", "msg_x0r_action_menu_editor", false, Section.CONVERSATIONS, false,
            "Tùy chỉnh ẩn nút trong menu nhấn giữ tin nhắn", "Message action menu editor",
            "Cho phép ẩn bớt các mục không dùng đến trong menu nhấn giữ tin nhắn theo từ khóa nhãn.",
            "Lets you hide unused long-press message actions by label to keep your action menu concise."
    ),
    X0R_BATCH_SELECT_RESTRICTED(
            "x0r_batch_select_restricted", "msg_x0r_batch_select_restricted", false, Section.CONVERSATIONS, false,
            "Chọn hàng loạt đoạn chat & thông báo chat Hạn chế", "Batch chat select & restricted alerts",
            "Hỗ trợ chọn hàng loạt cuộc trò chuyện để dọn dẹp nhanh và khôi phục thông báo cục bộ cho đoạn chat trong danh sách Hạn chế.",
            "Enables bulk chat selection helpers and restores local notifications for conversations in your Restricted list."
    ),

    // ── 4. Giao diện Kính Lỏng iOS 27.3 & Chủ đề (29) ──────────────────────────────────────
    LIQUID_GLASS_TAB_BAR(
            "liquid_glass_tab_bar", "msg_liquid_glass_bar", true, Section.APPEARANCE, false,
            "Thanh điều hướng kính lỏng iOS 27.3 RC (Aurora)", "IOS 27.3 RC Liquid Glass floating tab bar",
            "Biến thanh điều hướng đáy và ô tìm kiếm đầu hộp thư thành kính lỏng nổi khúc xạ GPU thời gian thực trên Android 12+ với giọt kính trượt, độ nảy lò xo và tự khôi phục khi tắt.",
            "Transforms the bottom navigation dock and top inbox search bar into live GPU-refractive iOS 27.3 RC Liquid Glass with a gliding active drop, spring bounce, and clean stock restore."
    ),
    TRANSLUCENT_CHAT_BARS(
            "translucent_chat_bars", "msg_translucent_chat_bars", true, Section.APPEARANCE, false,
            "Thanh tiêu đề & ô soạn tin kính lỏng iOS 27.3 RC", "IOS 27.3 RC Liquid Glass chat bars",
            "Nâng cấp thanh tiêu đề và ô soạn tin trong khung chat thành lớp kính lỏng khúc xạ GPU thời gian thực trên Android 12+, để tin nhắn cuộn mượt xuyên qua phía sau.",
            "Upgrades the chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with specular frosted fallback on Android 8-11."
    ),
    X0R_CUSTOM_ACCENT_COLOR(
            "x0r_custom_accent_color", "msg_x0r_custom_accent_color", false, Section.APPEARANCE, false,
            "Studio màu chủ đạo Kính Lỏng tùy chỉnh", "Custom Liquid Glass accent color",
            "Chọn 8 bảng màu sang trọng hoặc tự nhập mã Hex #RRGGBB để đổi màu viền Kính Lỏng và điểm nhấn tức thì.",
            "Choose from 8 curated luxury palettes or any custom #RRGGBB hex code to tint Liquid Glass surfaces live."
    ),
    AMOLED_DARK_THEME(
            "amoled_dark_theme", "msg_amoled_theme", false, Section.APPEARANCE, false,
            "Giao diện đen tuyền AMOLED (Tiết kiệm pin)", "AMOLED pure black theme",
            "Phủ nền đen tuyệt đối #000000 ở Chế độ tối ngay tầng cửa sổ, không gây nóng máy hay hao CPU.",
            "Applies pure #000000 backgrounds in Dark Mode at the Activity window layer with zero CPU spin."
    ),
    X0R_OLED_STATUS_NAV_BARS(
            "x0r_oled_status_nav_bars", "msg_x0r_oled_status_nav_bars", false, Section.APPEARANCE, false,
            "Thanh trạng thái & điều hướng đen tuyền OLED", "True OLED black system bars",
            "Ép thanh trạng thái và thanh điều hướng hệ thống về đen tuyệt đối #000000 đồng bộ hoàn hảo với nền AMOLED.",
            "Forces pure #000000 status and navigation bars on Messenger windows for seamless OLED immersion."
    ),
    MATERIAL_YOU_THEME(
            "material_you_theme", "msg_material_you_theme", false, Section.APPEARANCE, true,
            "Giao diện động Material You (theo hình nền)", "Material You theme",
            "Nhuộm Chế độ tối Messenger theo bảng màu hình nền động Android 12+ (hoặc bảng màu chọn sẵn trên Android 11).",
            "Colors Messenger Dark Mode dynamically using Android 12+ wallpaper Material You palettes."
    ),
    X0R_CHAT_QUICK_DOCK(
            "x0r_chat_quick_dock", "msg_x0r_chat_quick_dock", false, Section.APPEARANCE, false,
            "Thanh công cụ nhanh Kính Lỏng ✦ X0R", "Liquid Glass chat quick-dock",
            "Tùy chọn (mặc định TẮT) hiện nút kính lỏng nhỏ gọn ✦ X0R để mở nhanh Ghi chú, Nhắc nhở, Tin nhắn mẫu, Gửi file và Dọn cache.",
            "Optional (default OFF) compact floating ✦ X0R Liquid Glass pill for 1-tap access to Notes, Reminders, Macros, File Picker, and Cache Cleaner."
    ),
    X0R_CHAT_FONT_SCALE(
            "x0r_chat_font_scale", "msg_x0r_chat_font_scale", false, Section.APPEARANCE, false,
            "Chỉnh cỡ chữ riêng cho Messenger", "Independent Messenger font scale",
            "Tùy chỉnh cỡ chữ từ 85% đến 130% chỉ riêng trong Messenger mà không ảnh hưởng các ứng dụng khác trên điện thoại.",
            "Scales typography (85%-130%) exclusively inside Messenger without changing system-wide font size."
    ),
    X0R_CUSTOM_WALLPAPER(
            "x0r_custom_wallpaper", "msg_x0r_custom_wallpaper", false, Section.APPEARANCE, false,
            "Hình nền riêng từ thư viện cho từng đoạn chat", "Per-chat custom wallpaper",
            "Áp ảnh cá nhân từ máy làm hình nền riêng cho từng cuộc trò chuyện kèm lớp phủ tối dịu mắt giữ chữ luôn dễ đọc.",
            "Applies a custom local image wallpaper per conversation thread with an automatic dark readability scrim."
    ),
    X0R_COMPACT_INBOX_DENSITY(
            "x0r_compact_inbox_density", "msg_x0r_compact_inbox_density", false, Section.APPEARANCE, false,
            "Hộp thư siêu gọn (Hiển thị nhiều chat hơn)", "Compact inbox density",
            "Thu gọn khoảng đệm dọc giữa các dòng hộp thư để hiển thị nhiều cuộc trò chuyện hơn trên một màn hình.",
            "Reduces vertical padding between inbox rows so more conversations fit on screen at once."
    ),
    FLOATING_TAB_BAR(
            "floating_tab_bar", "msg_floating_tab_bar", true, Section.APPEARANCE, true,
            "Thanh điều hướng nổi gốc của Messenger", "Floating tab bar",
            "Bật thanh điều hướng dạng viên thuốc nổi phía trên danh sách trò chuyện.",
            "Switches the bottom bar to Messenger's floating pill layout hovering over your chat list."
    ),
    SEE_THROUGH_TAB_BAR(
            "see_through_tab_bar", "msg_see_through_tab_bar", true, Section.APPEARANCE, false,
            "Thanh điều hướng nổi trong suốt", "See-through tab bar",
            "Chỉnh độ trong suốt của thanh điều hướng nổi để thấy đoạn chat cuộn mượt bên dưới.",
            "Adjusts the opacity of the floating bottom tab bar so chats show smoothly underneath."
    ),
    BLUR_BEHIND_MENUS(
            "blur_behind_menus", "msg_blur_behind_menus", false, Section.APPEARANCE, false,
            "Làm mờ nền phía sau menu (Android 12+)", "Blur behind menus (Android 12+)",
            "Tạo hiệu ứng làm mờ kính kiểu iPhone phía sau menu nhấn giữ tin nhắn, đoạn chat và các hộp thoại nổi.",
            "Adds native GPU backdrop blur behind long-press message/chat menus and popup sheets on Android 12+."
    ),
    SCREEN_REFRESH_RATE(
            "screen_refresh_rate", "msg_screen_refresh_rate", false, Section.APPEARANCE, false,
            "Tùy chỉnh tần số quét màn hình (60/90/120Hz)", "Screen refresh rate",
            "Yêu cầu màn hình chạy đúng tần số quét đã chọn (60Hz, 90Hz, 120Hz hoặc Tối đa) khi mở Messenger.",
            "Requests your preferred display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows."
    ),
    SLIDE_CHAT_TRANSITIONS(
            "slide_chat_transitions", "msg_slide_chat_transitions", false, Section.APPEARANCE, false,
            "Hiệu ứng trượt ngang khi mở/đóng đoạn chat", "Slide chats in and out",
            "Tạo chuyển động trượt ngang mượt mà kiểu iOS mỗi khi mở đoạn chat hoặc vuốt quay về danh sách.",
            "Applies smooth iOS-style horizontal slide animations when opening and closing conversations."
    ),
    SWIPE_BETWEEN_TABS(
            "swipe_between_tabs", "msg_swipe_between_tabs", false, Section.APPEARANCE, true,
            "Vuốt ngang để chuyển mục thanh điều hướng", "Swipe between tabs",
            "Vuốt trái/phải ngay trên màn hình hộp thư để chuyển nhanh giữa các mục ở thanh điều hướng dưới.",
            "Lets you swipe horizontally across the inbox to switch bottom navigation tabs."
    ),
    ENABLE_CHAT_HEADS_SPLIT(
            "enable_chat_heads_split", "msg_enable_chat_heads", true, Section.APPEARANCE, true,
            "Bật Bong bóng chat & Chia đôi màn hình", "Enable chat heads & split screen",
            "Chọn chế độ Bong bóng chat, Bong bóng Android hoặc Mặc định gốc, đồng thời bật đầy đủ chia đôi màn hình.",
            "Lets you pick Chat Heads, Android Bubbles, or Stock floating mode and unlocks full split-screen resizing."
    ),
    MINICHAT_BOUNDS_ROTATION_GUARD(
            "minichat_bounds_rotation_guard", "msg_minichat_bounds_guard", true, Section.APPEARANCE, false,
            "Chống lệch bong bóng Mini Chat khi xoay màn hình", "Mini Chat rotation & detach guard",
            "Tự khóa tọa độ bong bóng chat trong khung màn hình hiện tại sau khi xoay ngang/dọc hoặc gập màn hình, và dọn sạch trạng thái khi gỡ cửa sổ.",
            "Clamps floating Chat Head coordinates inside active display bounds after rotation or foldable resize and cleans saved state on detach."
    ),
    X0R_FREE_LANDSCAPE(
            "x0r_free_landscape", "msg_x0r_free_landscape", false, Section.APPEARANCE, false,
            "Mở khóa xoay ngang toàn màn hình", "Free landscape rotation",
            "Gỡ bỏ giới hạn khóa dọc của Messenger để xoay ngang thoải mái khi gõ phím rộng hoặc xem ảnh và video cỡ lớn.",
            "Unlocks landscape screen rotation across Messenger for wider typing and larger photo or video viewing."
    ),
    HIDE_TAB_BAR_SCROLLING(
            "hide_tab_bar_scrolling", "msg_hide_tab_bar_scrolling", false, Section.APPEARANCE, true,
            "Tự ẩn thanh điều hướng khi cuộn xuống", "Hide the tab bar while scrolling",
            "Tự động trượt ẩn thanh điều hướng dưới cùng khi cuộn danh sách chat xuống và hiện lại khi cuộn lên.",
            "Slides the bottom navigation bar away while scrolling down and reveals it on scroll up."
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
            "Ẩn chấm đỏ và số đếm trên thanh điều hướng, nút Facebook và biểu tượng ứng dụng trên Vivo. Vẫn giữ thông báo tin nhắn.",
            "Hides badges on tabs, the Facebook button and the Vivo launcher icon. Keeps message notifications."
    ),
    HIDE_STORIES_TAB(
            "hide_stories_tab", "msg_hide_stories_tab", false, Section.APPEARANCE, true,
            "Ẩn mục Tin ở thanh điều hướng dưới", "Hide Stories tab",
            "Gỡ bỏ mục Tin khỏi thanh điều hướng dưới cùng.",
            "Removes the Stories tab from the bottom navigation bar."
    ),
    CUSTOM_HOME_HEADER(
            "custom_home_header", "msg_custom_home_header", false, Section.APPEARANCE, false,
            "Tùy chỉnh tiêu đề Trang chủ", "Custom home header",
            "Thay dòng chữ biểu trưng Messenger ở đầu danh sách đoạn chat bằng tên hoặc dòng chữ riêng của bạn.",
            "Replaces the Messenger wordmark at the top of the inbox with your own custom text and optional centering."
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
    X0R_CUSTOM_CHAT_AUDIO(
            "x0r_custom_chat_audio", "msg_x0r_custom_chat_audio", false, Section.APPEARANCE, false,
            "Âm thanh chat tùy chỉnh & tiếng khi đang mở chat", "Custom chat audio studio",
            "Phát âm báo riêng của bạn hoặc chuông thông báo hệ thống ngay cả khi đang mở sẵn cuộc trò chuyện.",
            "Plays your custom notification tone or system chime even while a conversation is currently open."
    ),
    X0R_META_ONE_APP_ICONS(
            "x0r_meta_one_app_icons", "msg_x0r_meta_one_app_icons", false, Section.APPEARANCE, true,
            "Bộ 12 biểu tượng KazeXor & Meta One (Đổi trực tiếp)", "KazeXor & Meta One App Icons (12 Live Icons)",
            "Mở khóa 5 logo KazeXor Adaptive Vector độc quyền (Aurora Cyan, AMOLED Đen, Kính Lỏng, Tím Hoàng Gia, Ẩn Danh) + 7 logo Meta One, chặn tự thu hồi và đổi trực tiếp.",
            "Unlocks 5 KazeXor Original Adaptive Vector icons (Aurora Cyan, AMOLED Black, Liquid Glass, Royal Violet, Stealth) + 7 Meta One icons, blocks auto-revert, and switches live."
    ),
    X0R_UNLOCK_HIDDEN_FEATURES(
            "x0r_unlock_hidden_features", "msg_x0r_unlock_hidden_features", false, Section.APPEARANCE, true,
            "Mở khóa toàn bộ tính năng ẩn & Meta One", "Unlock all hidden & Meta One features",
            "Mở khóa Branded Chat Themes, Accent Color gốc, Font từng chat, Early Access, Quicksnap, Third-Party Chats (EU), Custom Reactions & công cụ nội bộ Meta.",
            "Unlocks Branded Chat Themes, native Accent Color, per-chat Fonts, Early Access, Quicksnap, Third-Party Chats (EU), Custom Reactions & Meta internal tools."
    ),

    // ── 5. Chặn Quảng cáo & Meta AI (8) ──────────────────────────────────────
    REMOVE_META_AI(
            "remove_meta_ai", "msg_remove_meta_ai", true, Section.ADS_AI, true,
            "Gỡ toàn diện Meta AI", "Remove Meta AI",
            "Ẩn nút nổi AI, mục AI/MUSE, nút thanh công cụ, gợi ý @Meta AI và toàn bộ cờ cấu hình Meta AI.",
            "Removes Meta AI FAB, AI/MUSE tabs, toolbar buttons, @Meta AI suggestions, and Meta AI MobileConfig flags."
    ),
    HIDE_INBOX_ADS(
            "hide_inbox_ads", "msg_hide_inbox_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo trong hộp thư", "Hide inbox ads",
            "Lọc sạch các dòng quảng cáo tài trợ hiển thị ngay trong danh sách cuộc trò chuyện.",
            "Filters sponsored ad thread rows (AdContextData) directly from the Messenger inbox."
    ),
    DISABLE_AUDIENCE_NETWORK(
            "disable_audience_network", null, true, Section.ADS_AI, false,
            "Vô hiệu hóa SDK quảng cáo Audience Network", "Disable Audience Network",
            "Tắt hoạt động AudienceNetworkActivity trong tệp kê khai để chặn SDK quảng cáo bên thứ ba tự khởi chạy.",
            "Disables AudienceNetworkActivity in AndroidManifest.xml so Meta Audience Network ad activities cannot launch."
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
    HIDE_GROWTH_PROMPTS(
            "hide_growth_prompts", "msg_hide_growth_prompts", true, Section.ADS_AI, true,
            "Ẩn bảng mời dùng thử & mẹo Ghi chú", "Hide growth & notes upsell prompts",
            "Chặn thẻ quảng bá tính năng mới và bảng hướng dẫn Ghi chú gây phiền.",
            "Blocks growth promotion units and repetitive Notes tip sheets."
    ),

    // ── 6. Dọn dẹp Hộp thư & Thanh điều hướng (15) ──────────────────────────────────────
    X0R_CLEAN_INBOX_SUBTABS(
            "x0r_clean_inbox_subtabs", "msg_x0r_clean_inbox_subtabs", true, Section.DECLUTTER, false,
            "Dọn thanh tab phụ hộp thư & tắt vòng xoay treo", "Clean inbox subtabs & anti-spinner",
            "Ẩn thanh lọc phụ thừa thãi trên đầu hộp thư và tự động ẩn vòng xoay Đang tải thêm đoạn chat bị treo ở cuối danh sách.",
            "Hides cluttered inbox filter subtabs and automatically collapses Messenger's stuck Loading more chats pagination spinner."
    ),
    HIDE_FACEBOOK_BUTTONS(
            "hide_facebook_buttons", "msg_hide_facebook_buttons", true, Section.DECLUTTER, true,
            "Ẩn các nút & lối tắt Facebook", "Hide Facebook buttons & shortcuts",
            "Ẩn nút nhảy sang Facebook trên thanh công cụ, menu, trang cá nhân và nút chia sẻ Facebook.",
            "Hides Facebook toolbar shortcuts, drawer links, profile links, and share-to-Facebook buttons."
    ),
    HIDE_CHOSEN_CHATS(
            "hide_chosen_chats", "msg_hide_chosen_chats", false, Section.DECLUTTER, false,
            "Ẩn các đoạn chat đã chọn khỏi hộp thư", "Hide chosen chats",
            "Thêm mục Ẩn khỏi danh sách chat khi nhấn giữ đoạn chat; đoạn chat ẩn sẽ không tự hiện lại khi có tin mới.",
            "Adds Hide from chat list to the chat long-press menu; hidden chats stay off your main inbox even on new messages."
    ),
    X0R_HIDE_REELS_TAB_BADGE(
            "x0r_hide_reels_tab_badge", "msg_x0r_hide_reels_tab_badge", false, Section.DECLUTTER, false,
            "Ẩn chấm đỏ & quảng bá Reels / Watch", "Hide Reels & Watch badges",
            "Loại bỏ chấm đỏ và nhãn gợi ý Reels / Watch gây mất tập trung trên thanh điều hướng.",
            "Suppresses distracting Reels and Watch badges and promotional indicators."
    ),
    X0R_HIDE_ACTIVE_NOW_BAR(
            "x0r_hide_active_now_bar", "msg_x0r_hide_active_now_bar", false, Section.DECLUTTER, false,
            "Ẩn riêng hàng Đang hoạt động (Giữ Story)", "Hide Active Now carousel",
            "Ẩn thanh chấm xanh Đang hoạt động ở đầu hộp thư mà vẫn giữ nguyên hàng Tin (Story) nếu muốn.",
            "Hides the Active Now online friends carousel while letting you keep Stories visible."
    ),
    X0R_HIDE_CHANNEL_SUGGESTIONS(
            "x0r_hide_channel_suggestions", "msg_x0r_hide_channel_suggestions", false, Section.DECLUTTER, false,
            "Ẩn gợi ý Kênh thông báo & Cộng đồng", "Hide Channel & Community suggestions",
            "Gỡ bỏ các thẻ gợi ý tham gia Kênh thông báo (Broadcast Channels) và Cộng đồng thừa thãi trong hộp thư.",
            "Removes unsolicited Broadcast Channel and Community recommendation cards from inbox and search."
    ),
    X0R_HIDE_MARKETPLACE_THREADS(
            "x0r_hide_marketplace_threads", "msg_x0r_hide_marketplace_threads", false, Section.DECLUTTER, false,
            "Ẩn biểu ngữ Marketplace trong hộp thư", "Hide Marketplace inbox banners",
            "Dọn sạch các biểu ngữ và thư mục quảng bá Marketplace chen ngang trong danh sách tin nhắn chính.",
            "Hides Marketplace folder banners and commerce promos cluttering your main chat list."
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
    HIDE_STORIES_TRAY(
            "hide_stories_tray", "msg_hide_stories_tray", false, Section.DECLUTTER, true,
            "Ẩn hàng Tin & Ghi chú", "Hide stories and notes tray",
            "Ẩn hàng bong bóng Tin và Ghi chú phía trên cùng danh sách đoạn chat và thu gọn khoảng trắng thừa.",
            "Hides the horizontal Stories and Notes tray at the top of the Chats tab and collapses empty spacing."
    ),
    HIDE_CREATE_STORY_TILE(
            "hide_create_story_tile", "msg_hide_create_story_tile", false, Section.DECLUTTER, false,
            "Ẩn ô Tạo tin ở đầu hàng Tin", "Hide Create story tile",
            "Gỡ bỏ ô Tạo tin ở đầu hàng Tin & Ghi chú phía trên danh sách đoạn chat.",
            "Removes the Create story tile at the start of the stories and notes row."
    ),
    HIDE_INSTANTS_BUTTON(
            "hide_instants_button", "msg_hide_instants_button", false, Section.DECLUTTER, false,
            "Ẩn nút nổi + Instants", "Hide Instants + button",
            "Ẩn nút dấu cộng trượt ở cạnh phải danh sách đoạn chat và nút Instants dưới bong bóng chat.",
            "Hides the floating Instants/Quicksnap + button on the right edge of the inbox and under chat heads."
    ),
    HIDE_SEARCH_SUGGESTED(
            "hide_search_suggested", "msg_hide_search_suggested", false, Section.DECLUTTER, false,
            "Ẩn mục Gợi ý trong Tìm kiếm", "Hide Suggested in search",
            "Ẩn danh sách người được gợi ý trên cùng khi bấm vào ô Tìm kiếm trước lúc gõ.",
            "Hides suggested people shown at the top of Search before you type."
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

    // ── 7. Chặn Theo dõi, Dọn Cache & Chẩn đoán (9) ──────────────────────────────────────
    X0R_SMART_CACHE_CLEANER(
            "x0r_smart_cache_cleaner", "msg_x0r_smart_cache_cleaner", true, Section.TRACKING, false,
            "Dọn rác cache thông minh 1 chạm", "1-tap smart cache cleaner",
            "Đo dung lượng bộ đệm ảnh/video rác của Messenger và dọn sạch 1 chạm mà giữ nguyên 100% đăng nhập và Kho tin nhắn thu hồi X0R.",
            "Measures bloated Messenger media caches and cleans them in one tap while strictly preserving login state and X0R Recalled Vault."
    ),
    X0R_SESSION_DIAGNOSTICS_DASHBOARD(
            "x0r_session_diagnostics_dashboard", "msg_x0r_session_diagnostics_dashboard", true, Section.TRACKING, false,
            "Bảng chẩn đoán hệ thống X0R trực tiếp (Ẩn PII)", "Live system diagnostics cockpit",
            "Hiển thị số bản vá đang chạy, bộ nhớ Heap, số bản ghi Kho thu hồi và sao chép báo cáo chẩn đoán sạch 0% dữ liệu cá nhân.",
            "Displays live applied patch count, heap usage, Vault stats, and 1-tap zero-PII redacted diagnostics copy."
    ),
    MOBILECONFIG_DEV_LAB(
            "mobileconfig_dev_lab", "msg_mobileconfig_dev_lab", false, Section.TRACKING, false,
            "Phòng Lab MobileConfig & Cờ Ẩn Dev", "MobileConfig & Internal Dev Lab",
            "Quét & ghi đè cờ thí nghiệm Quick Experiments / MobileConfig trực tiếp và mở các màn hình Developer ẩn nếu có trong APK.",
            "Live privacy-guarded MobileConfig / Quick Experiments flag scanner, override studio, and internal Developer Activity launcher."
    ),
    BLOCK_ANALYTICS(
            "block_analytics", "msg_block_analytics", true, Section.TRACKING, false,
            "Chặn tải lên dữ liệu phân tích hành vi", "Stop analytics uploads",
            "Chặn toàn bộ dịch vụ nền tải lên thống kê sử dụng, lịch trình Google Play và bộ xả XAnalytics (giải phóng wakelock an toàn).",
            "Blocks Analytics2 upload services, bound tasks, in-process upload starters, and XAnalytics flush timers safely."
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
    X0R_DEEP_PRIVACY_FIREWALL(
            "x0r_deep_privacy_firewall", "msg_x0r_deep_privacy_firewall", true, Section.TRACKING, false,
            "Tường lửa chặn quét Wi-Fi & mã quảng cáo", "Deep telemetry & Wi-Fi scan firewall",
            "Chặn Messenger đọc danh sách mạng Wi-Fi xung quanh và thay mã định danh quảng cáo bằng giá trị trống kèm cờ từ chối theo dõi.",
            "Blocks Messenger from scanning nearby Wi-Fi networks and returns a zeroed, opt-out advertising identifier."
    ),
    X0R_BLOCK_AD_ATTRIBUTION_LINKS(
            "x0r_block_ad_attribution_links", "msg_x0r_block_ad_attribution_links", true, Section.TRACKING, false,
            "Gột sạch mã quy đổi quảng cáo Meta mở rộng", "Strip extended Meta ad attribution",
            "Xóa sạch các tham số theo dõi sâu của Meta (mibextid, sfnsn, fb_source, fb_action_ids, __cft__, __tn__, ref) khỏi mọi liên kết.",
            "Strips extended Meta ad-attribution query parameters (mibextid, sfnsn, fb_source, __cft__, __tn__) from outbound URLs."
    ),
    SPOOF_PACKAGE_VERSION(
            "spoof_package_version", null, false, Section.TRACKING, true,
            "Chống Google Play tự cập nhật ghi đè", "Spoof package version",
            "Nâng mã phiên bản lên mức tối đa để chặn Google Play ghi đè (giữ nguyên mã gốc khi ứng dụng tự đọc để tránh lỗi).",
            "Raises android:versionCode to block Play Store overwrites while preserving self-reads of the original version code."
    ),

    // ── 8. Cài đặt nền tảng, Nhân bản & Ngụy trang (11) ──────────────────────────────────────
    OPEN_SETTINGS_FROM_MENU(
            "open_settings_from_menu", "msg_open_settings_from_menu", true, Section.SETUP, false,
            "Mở cài đặt từ Menu & nhấn giữ biểu trưng", "Open settings from menu & logo long-press",
            "Thêm lối vào Messenger Aurora vào mục Menu và cho phép nhấn giữ dòng chữ Messenger đầu hộp thư để mở nhanh cài đặt.",
            "Adds a Messenger Aurora entry to the Menu tab and opens settings when long-pressing the Messenger header wordmark."
    ),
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
    CLONE_INSTALL(
            "clone_install", null, false, Section.SETUP, true,
            "Nhân bản cài dưới tên gói khác", "Clone install under another package name",
            "Cài bản Messenger thứ hai song song với bản gốc dưới tên gói riêng và tên ứng dụng riêng.",
            "Installs a second copy of Messenger beside the original under a separate package name and app label."
    ),
    CLONE_COMPAT(
            "clone_compat", null, true, Section.SETUP, true,
            "Giữ bản sao đổi tên gói chạy ổn định", "Keep a renamed copy working",
            "Sửa đường dẫn bộ nhớ sao lưu mã hóa, tệp đính kèm TAM và nhà cung cấp đẩy để bản sao đổi gói ứng dụng không bị treo.",
            "Fixes encrypted backup prefs, TAM attachment checks, and push dedup URIs so renamed/cloned Messenger packages run properly."
    ),
    X0R_CUSTOM_APP_ICON(
            "x0r_custom_app_icon", null, false, Section.SETUP, true,
            "Đổi biểu tượng Messenger ngoài màn hình chính", "Custom launcher app icon",
            "Thay thế biểu tượng Messenger bằng tệp PNG riêng của bạn để cá nhân hóa hoặc ngụy trang màn hình chính.",
            "Replaces Messenger's launcher icon with your own PNG image for personalization or home-screen disguise."
    ),
    X0R_CUSTOM_APP_NAME(
            "x0r_custom_app_name", null, false, Section.SETUP, true,
            "Đổi tên ứng dụng độc lập", "Custom app name",
            "Đổi tên hiển thị của Messenger ngoài màn hình chính (VD: Ghi chú, Công việc, Messenger X0R) kể cả không nhân bản.",
            "Renames Messenger's home-screen launcher label independently even without cloning the package."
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
    X0R_BLOCK_UPDATE_NAGS(
            "x0r_block_update_nags", "msg_x0r_block_update_nags", true, Section.SETUP, false,
            "Chặn hộp thoại ép cập nhật trong ứng dụng", "Block in-app update nags",
            "Chặn hoàn toàn các hộp thoại nhắc cập nhật Messenger bật lên trong ứng dụng để giữ ổn định phiên bản đã vá.",
            "Blocks Messenger's in-app update nag dialogs so your patched build runs uninterrupted."
    ),
    X0R_CALL_CAPTIONS_BRIDGE(
            "x0r_call_captions_bridge", "msg_x0r_call_captions_bridge", false, Section.SETUP, false,
            "Phụ đề cuộc gọi cục bộ & cầu nối xe hơi", "Live call subtitles & car bridge",
            "Cung cấp khung phụ đề trực tiếp cục bộ trên màn hình cuộc gọi cùng cờ tương thích Android Auto và MicroG.",
            "Provides an on-device live call subtitle overlay alongside Android Auto and MicroG compatibility flags."
    ),

    // ── Wave I: Tab Navigation & Layout Studio (14) ───────────────────────────────────────
    X0R_HIDE_NOTIFICATIONS_TAB(
            "x0r_hide_notifications_tab", "msg_x0r_hide_notifications_tab", false, Section.APPEARANCE, true,
            "Ẩn tab Thông báo ở thanh đáy", "Hide Notifications bottom tab",
            "Gỡ tab Thông báo / Highlights khỏi thanh điều hướng dưới cùng của Messenger.",
            "Removes the Notifications / Highlights tab from Messenger's bottom navigation bar."
    ),
    X0R_HIDE_PEOPLE_TAB(
            "x0r_hide_people_tab", "msg_x0r_hide_people_tab", false, Section.APPEARANCE, true,
            "Ẩn tab Danh bạ (Mọi người) ở thanh đáy", "Hide People bottom tab",
            "Gỡ tab Danh bạ khỏi thanh điều hướng đáy để giao diện tối giản hơn.",
            "Removes the People / Contacts tab from Messenger's bottom navigation bar."
    ),
    X0R_SHOW_INSTANTS_TAB(
            "x0r_show_instants_tab", "msg_x0r_show_instants_tab", false, Section.APPEARANCE, true,
            "Hiện tab Instants (Quicksnap) ở thanh đáy", "Reveal Instants bottom tab",
            "Đưa tab Instants / Quicksnap lên thanh điều hướng dưới cùng để mở nhanh.",
            "Adds the Instants / Quicksnap tab directly onto Messenger's bottom navigation bar."
    ),
    X0R_SHOW_MENU_TAB(
            "x0r_show_menu_tab", "msg_x0r_show_menu_tab", false, Section.APPEARANCE, true,
            "Hiện tab Menu ở thanh đáy", "Reveal Menu bottom tab",
            "Bật hiển thị tab Menu ở thanh điều hướng dưới cùng của Messenger.",
            "Reveals the Menu tab on Messenger's bottom navigation bar."
    ),
    X0R_SHOW_PEOPLE_TAB(
            "x0r_show_people_tab", "msg_x0r_show_people_tab", false, Section.APPEARANCE, true,
            "Hiện tab Danh bạ (Mọi người) ở thanh đáy", "Reveal People bottom tab",
            "Khôi phục tab Mọi người / Danh bạ lên thanh điều hướng dưới cùng.",
            "Restores the People / Contacts tab onto Messenger's bottom navigation bar."
    ),
    X0R_SHOW_SETTINGS_TAB(
            "x0r_show_settings_tab", "msg_x0r_show_settings_tab", false, Section.APPEARANCE, true,
            "Hiện tab Cài đặt ở thanh đáy", "Reveal Settings bottom tab",
            "Thêm lối vào tab Cài đặt ngay trên thanh điều hướng dưới cùng.",
            "Reveals the Settings / Me tab directly on Messenger's bottom navigation bar."
    ),
    X0R_THIN_STORY_RINGS(
            "x0r_thin_story_rings", "msg_x0r_thin_story_rings", false, Section.APPEARANCE, false,
            "Làm mảnh viền vòng tròn Story", "Slim Story ring stroke",
            "Thu mỏng nét vẽ vòng tròn quanh ảnh đại diện có Story cho thanh thoát và gọn mắt hơn.",
            "Reduces the stroke thickness of active Story rings around profile avatars."
    ),
    X0R_SMALLER_STORIES_ROW(
            "x0r_smaller_stories_row", "msg_x0r_smaller_stories_row", false, Section.APPEARANCE, false,
            "Thu gọn chiều cao hàng Stories & Ghi chú", "Compact Stories & Notes row",
            "Thu nhỏ tỷ lệ thanh Stories và Ghi chú trên đầu hộp thư thay vì ẩn hoàn toàn.",
            "Scales down the height of the top Stories & Notes tray instead of hiding it completely."
    ),
    X0R_SQUARE_PROFILE_AVATARS(
            "x0r_square_profile_avatars", "msg_x0r_square_profile_avatars", false, Section.APPEARANCE, false,
            "Bo vuông ảnh đại diện liên hệ", "Squircle & square contact avatars",
            "Đổi khung ảnh đại diện hình tròn sang dạng vuông bo góc mềm (Squircle).",
            "Shapes circular contact profile pictures into sleek rounded squares."
    ),
    X0R_INVISIBLE_BUTTONS(
            "x0r_invisible_buttons", "msg_x0r_invisible_buttons", false, Section.APPEARANCE, false,
            "Làm mờ tàng hình các nút hành động", "Translucent ghost action buttons",
            "Hạ độ đậm hiển thị của các nút phụ trên thanh công cụ nhưng vẫn giữ nguyên vùng chạm.",
            "Lowers the visual opacity of secondary action buttons while keeping them fully tappable."
    ),
    X0R_CUSTOM_TAB_ICONS(
            "x0r_custom_tab_icons", "msg_x0r_custom_tab_icons", false, Section.APPEARANCE, false,
            "Tùy biến màu & kiểu biểu tượng thanh đáy", "Custom bottom tab icon studio",
            "Áp màu nhấn Kính Lỏng đồng bộ lên các biểu tượng trên thanh điều hướng đáy.",
            "Tints and styles bottom navigation tab icons using your active Liquid Glass accent."
    ),
    X0R_CAPTION_ABOVE_PHOTO(
            "x0r_caption_above_photo", "msg_x0r_caption_above_photo", false, Section.APPEARANCE, false,
            "Đặt chú thích chữ lên phía trên ảnh", "Photo caption above media",
            "Đưa phần chữ chú thích lên phía trên hình ảnh trong khung trò chuyện thay vì nằm bên dưới.",
            "Places photo captions above the image bubble instead of below it."
    ),
    X0R_CLASSIC_EMOJI_DRAWER(
            "x0r_classic_emoji_drawer", "msg_x0r_classic_emoji_drawer", false, Section.APPEARANCE, true,
            "Khôi phục khay biểu tượng cảm xúc cổ điển", "Classic emoji drawer layout",
            "Tắt các bảng gợi ý rối mắt để giữ khay Emoji cổ điển gọn nhẹ, mượt mà.",
            "Restores a cleaner classic emoji drawer layout by suppressing cluttered suggestion rows."
    ),
    X0R_KEEP_EMOJI_SEARCH_TAB(
            "x0r_keep_emoji_search_tab", "msg_x0r_keep_emoji_search_tab", false, Section.APPEARANCE, false,
            "Giữ tìm kiếm biểu cảm ở đúng tab Emoji", "Pin emoji search to emoji tab",
            "Giữ tiêu điểm tìm kiếm ở đúng tab Emoji, không tự chuyển sang tab Sticker hoặc GIF.",
            "Keeps expression search focused on the Emoji tab instead of jumping to stickers or GIFs."
    ),

    // ── Wave J: Deep Declutter & KillSwitch Surgeon (19) ──────────────────────────────────
    X0R_COMPOSER_TOOLS_IN_PLUS(
            "x0r_composer_tools_in_plus", "msg_x0r_composer_tools_in_plus", false, Section.DECLUTTER, false,
            "Gom các nút thanh nhập tin vào dấu +", "Collapse composer tools into + drawer",
            "Thu gọn các nút camera, ảnh và micro phụ vào nút + để ô soạn tin nhắn rộng rãi hơn.",
            "Collapses secondary camera, gallery, and voice buttons into the + drawer for a wider text box."
    ),
    X0R_HIDE_AVATAR_STICKERS(
            "x0r_hide_avatar_stickers", "msg_x0r_hide_avatar_stickers", false, Section.DECLUTTER, true,
            "Ẩn nhãn dán Avatar 3D của Meta", "Strip Avatar 3D sticker tray",
            "Gỡ tab Avatar 3D và các dòng gợi ý sticker Avatar khỏi khay nhãn dán.",
            "Removes the 3D Avatar tab and Avatar sticker suggestions from the sticker tray."
    ),
    X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS(
            "x0r_hide_business_reply_suggestions", "msg_x0r_hide_business_reply_suggestions", false, Section.DECLUTTER, true,
            "Ẩn gợi ý trả lời nhanh ở chat doanh nghiệp", "Suppress business quick-reply chips",
            "Tắt các nút trả lời mẫu và gợi ý mở đầu tự động trong đoạn chat với trang doanh nghiệp.",
            "Suppresses automated quick-reply chips and icebreaker prompts in business chats."
    ),
    X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS(
            "x0r_hide_business_typing_suggestions", "msg_x0r_hide_business_typing_suggestions", false, Section.DECLUTTER, true,
            "Ẩn gợi ý soạn thảo ở chat doanh nghiệp", "Suppress business typing suggestions",
            "Tắt gợi ý tự động điền câu trả lời khi đang gõ trong cuộc trò chuyện doanh nghiệp.",
            "Disables automated typing and re-engagement suggestions in business conversations."
    ),
    X0R_HIDE_CALL_BUTTONS(
            "x0r_hide_call_buttons", "msg_x0r_hide_call_buttons", false, Section.DECLUTTER, false,
            "Ẩn nút gọi thoại & video trên thanh chat", "Hide header audio & video call buttons",
            "Gỡ hai nút gọi thoại và gọi video trên góc phải khung chat để tránh bấm nhầm.",
            "Removes the audio and video call buttons from the conversation header bar."
    ),
    X0R_HIDE_CHAT_MENU_ITEMS(
            "x0r_hide_chat_menu_items", "msg_x0r_hide_chat_menu_items", false, Section.DECLUTTER, false,
            "Dọn bớt mục thừa trong menu thông tin chat", "Clean thread info menu rows",
            "Ẩn các mục ít dùng (Hiệu ứng từ, Meta AI, Album dùng chung...) trong trang thông tin đoạn chat.",
            "Hides cluttered secondary rows inside the conversation info and settings screen."
    ),
    X0R_HIDE_CHAT_MOMENTS(
            "x0r_hide_chat_moments", "msg_x0r_hide_chat_moments", false, Section.DECLUTTER, true,
            "Ẩn thẻ Khoảnh khắc trò chuyện", "Hide Chat Moments cards",
            "Gỡ các thẻ gợi ý và thư mục Khoảnh khắc khỏi hộp thư Messenger.",
            "Suppresses Chat Moments suggestion cards and folder entries."
    ),
    X0R_HIDE_CUSTOMIZE_SHORTCUTS(
            "x0r_hide_customize_shortcuts", "msg_x0r_hide_customize_shortcuts", false, Section.DECLUTTER, true,
            "Ẩn lối tắt Tùy chỉnh chủ đề thừa", "Hide Customize theme shortcuts",
            "Ẩn các nút nhắc Tùy chỉnh chủ đề và phông chữ chiếm chỗ trong cài đặt đoạn chat.",
            "Hides repetitive theme and customization prompts inside chat settings."
    ),
    X0R_HIDE_EVENT_PROMPTS(
            "x0r_hide_event_prompts", "msg_x0r_hide_event_prompts", false, Section.DECLUTTER, true,
            "Ẩn thẻ gợi ý sự kiện trong đoạn chat", "Suppress chat event prompts",
            "Chặn các banner nhắc tạo hoặc tham gia sự kiện xuất hiện trong cuộc trò chuyện.",
            "Suppresses in-chat event creation and reminder prompts."
    ),
    X0R_HIDE_GAMES_IN_CALLS(
            "x0r_hide_games_in_calls", "msg_x0r_hide_games_in_calls", false, Section.DECLUTTER, true,
            "Tắt trò chơi & thử thách trong cuộc gọi", "Disable games & challenges in calls",
            "Gỡ các nút trò chơi, thử thách hàng ngày và lối tắt game khỏi cuộc gọi và khung chat.",
            "Disables mini-games, daily game challenges, and game launcher entrypoints."
    ),
    X0R_HIDE_JOINED_COMMUNITIES(
            "x0r_hide_joined_communities", "msg_x0r_hide_joined_communities", false, Section.DECLUTTER, true,
            "Ẩn thư mục cộng đồng đã tham gia", "Hide joined community folders",
            "Ẩn danh sách kênh cộng đồng đã tham gia khỏi thanh ngăn kéo và hộp thư chính.",
            "Hides joined community chat folders from the main navigation drawer and inbox."
    ),
    X0R_HIDE_MARK_AS_READ_ACTION(
            "x0r_hide_mark_as_read_action", "msg_x0r_hide_mark_as_read_action", false, Section.DECLUTTER, false,
            "Ẩn nút Đánh dấu đã đọc khỏi menu nhấn giữ", "Hide Mark as read in chat menu",
            "Gỡ mục Đánh dấu đã đọc khỏi menu nhấn giữ đoạn chat để tránh lỡ tay làm mất dấu chưa đọc.",
            "Removes the Mark as read row from the chat list long-press menu to prevent accidental taps."
    ),
    X0R_HIDE_BLOCKED_LIST_AVATARS(
            "x0r_hide_blocked_list_avatars", "msg_x0r_hide_blocked_list_avatars", false, Section.PRIVACY, false,
            "Ẩn ảnh đại diện trong danh sách Đã chặn", "Mask avatars on Blocked list",
            "Che sạch ảnh đại diện của các tài khoản nằm trong trang Danh sách đã chặn.",
            "Hides profile pictures on the Blocked Users list screen."
    ),
    X0R_HIDE_PROFILE_MENU_ITEMS(
            "x0r_hide_profile_menu_items", "msg_x0r_hide_profile_menu_items", false, Section.DECLUTTER, false,
            "Dọn bớt mục thừa trong menu Hồ sơ & Cài đặt", "Clean Profile & Drawer menu rows",
            "Ẩn các mục thừa như Đơn hàng, Marketplace, Meta Verified khỏi menu ngăn kéo cá nhân.",
            "Hides promotional rows like Orders, Marketplace, and Meta Verified from the profile drawer."
    ),
    X0R_HIDE_RECENT_REELS_SEARCH(
            "x0r_hide_recent_reels_search", "msg_x0r_hide_recent_reels_search", false, Section.DECLUTTER, false,
            "Ẩn mục Reels gần đây trong Tìm kiếm", "Hide recent Reels in Search",
            "Lọc sạch các hàng video Reels gần đây khỏi màn hình Tìm kiếm của Messenger.",
            "Filters recent Reels suggestion rows out of Messenger Search."
    ),
    X0R_HIDE_NEW_MESSAGE_BUTTON(
            "x0r_hide_new_message_button", "msg_x0r_hide_new_message_button", false, Section.DECLUTTER, false,
            "Ẩn nút bút chì Soạn tin nhắn mới", "Hide compose new-message button",
            "Gỡ nút bút chì Soạn tin nhắn mới ở góc trên thanh tiêu đề Hộp thư.",
            "Removes the compose new-message pencil button from the inbox title bar."
    ),
    X0R_HIDE_RECENT_PHOTO_CARD(
            "x0r_hide_recent_photo_card", "msg_x0r_hide_recent_photo_card", false, Section.DECLUTTER, false,
            "Ẩn thẻ Ảnh vừa chụp gần đây", "Hide recent photo tray card",
            "Ẩn thẻ gợi ý gửi ảnh vừa chụp xuất hiện trong khung trò chuyện.",
            "Hides the recent photo suggestion card inside conversations."
    ),
    X0R_HIDE_YOUR_STORY_SHARE(
            "x0r_hide_your_story_share", "msg_x0r_hide_your_story_share", false, Section.DECLUTTER, true,
            "Ẩn mục Tin của bạn khi chia sẻ", "Hide Your Story in share sheet",
            "Gỡ tùy chọn chia sẻ lên Tin của bạn trong bảng chuyển tiếp để tránh đăng nhầm công khai.",
            "Removes the Your Story target from share and forward sheets to prevent accidental public posts."
    ),
    X0R_DISABLE_QUICKSNAP_SURFACES(
            "x0r_disable_quicksnap_surfaces", "msg_x0r_disable_quicksnap_surfaces", false, Section.DECLUTTER, true,
            "Tắt hoàn toàn bề mặt Quicksnap & Instants", "Disable Quicksnap & Instants surfaces",
            "Tắt sạch các nút công cụ, tab và thông báo phản ứng của Quicksnap trên toàn ứng dụng.",
            "Disables Quicksnap toolbar buttons, tabs, and reaction prompts across Messenger."
    ),

    // ── Wave K: Power Utilities, Contacts & Deep Telemetry Firewall (9) ───────────────────
    X0R_SEND_INSTANTS_FROM_GALLERY(
            "x0r_send_instants_from_gallery", "msg_x0r_send_instants_from_gallery", true, Section.MEDIA, false,
            "Gửi ảnh Instants từ Thư viện máy", "Send Instants from device Gallery",
            "Cho phép chọn ảnh sẵn có trong Thư viện điện thoại để chia sẻ nhanh vào Instants.",
            "Lets you pick existing photos from your device Gallery to share into Instants."
    ),
    X0R_SHOW_REMOVE_CONTACT(
            "x0r_show_remove_contact", "msg_x0r_show_remove_contact", true, Section.CONVERSATIONS, true,
            "Hiện tùy chọn Gỡ liên hệ trực tiếp", "Direct Remove Contact action",
            "Mở khóa lối tắt Gỡ liên hệ trực tiếp trong menu thông tin người dùng.",
            "Surfaces the direct Remove Contact action inside contact info menus."
    ),
    X0R_UNLOCK_SECURE_STORAGE_DELETE(
            "x0r_unlock_secure_storage_delete", "msg_x0r_unlock_secure_storage_delete", true, Section.PRIVACY, false,
            "Hiện nút Tắt & Xóa bộ nhớ an toàn E2EE", "Unlock E2EE Secure Storage reset",
            "Luôn hiển thị tùy chọn Tắt và xóa bộ nhớ an toàn trong cài đặt sao lưu mã hóa đầu cuối.",
            "Ensures the Turn off and delete secure storage option stays accessible in Encrypted Backups."
    ),
    X0R_PATCH_UPDATE_CHECKER(
            "x0r_patch_update_checker", "msg_x0r_patch_update_checker", true, Section.SETUP, false,
            "Kiểm tra phiên bản bản vá KazeXor trong app", "In-app patch update checker",
            "Thêm nút kiểm tra phiên bản bản vá mới nhất từ GitHub Releases ngay trong Messenger X0R Hub (không gửi dữ liệu cá nhân).",
            "Adds an on-demand GitHub Releases update checker directly inside Messenger X0R Hub (Zero PII)."
    ),
    X0R_CUSTOM_PHOTOS_PICKER_PKG(
            "x0r_custom_photos_picker_pkg", null, false, Section.MEDIA, true,
            "Chỉ định ứng dụng Thư viện ảnh mặc định", "Custom Gallery picker package",
            "Chỉ định đích danh gói ứng dụng Thư viện/Ảnh khi bấm chọn ảnh ngoài từ Messenger.",
            "Targets a specific external Gallery or Photos app package when launching the media picker."
    ),
    X0R_BLOCK_ATTENTION_LOGGING(
            "x0r_block_attention_logging", "msg_x0r_block_attention_logging", true, Section.TRACKING, false,
            "Chặn ghi nhận thời gian dừng mắt xem màn hình", "Block attention-time telemetry",
            "Ngăn Messenger gửi các sự kiện đo thời gian nhìn và mức độ chú ý (Viewpoint / Dwell Time).",
            "Blocks Viewpoint and dwell-time attention tracking telemetry events."
    ),
    X0R_BLOCK_INBOX_AD_LOGGING(
            "x0r_block_inbox_ad_logging", "msg_x0r_block_inbox_ad_logging", true, Section.TRACKING, false,
            "Chặn ghi nhật ký bấm link hộp thư & quảng cáo", "Block inbox & ad-click logging",
            "Chặn báo cáo lượt nhấp và lượt hiển thị quảng cáo trong hộp thư về máy chủ Meta.",
            "Drops inbox ad-impression and ad-click telemetry reports."
    ),
    X0R_BLOCK_LIVE_CONN_LOGGING(
            "x0r_block_live_conn_logging", "msg_x0r_block_live_conn_logging", true, Section.TRACKING, false,
            "Chặn ghi nhật ký trạng thái kết nối trực tiếp", "Block live connection telemetry",
            "Loại bỏ các gói log chẩn đoán trạng thái kết nối mạng MQTT / DGW gửi nền.",
            "Suppresses background MQTT and DGW live-connection telemetry logs."
    ),
    X0R_BLOCK_APPLIST_DEVICE_ID(
            "x0r_block_applist_device_id", "msg_x0r_block_applist_device_id", true, Section.TRACKING, false,
            "Chặn quét danh sách ứng dụng & ID thiết bị", "Block installed-app & device-ID scan",
            "Chặn Messenger đọc danh sách các ứng dụng đã cài trên điện thoại và hạn chế lộ định danh thiết bị.",
            "Filters installed-package enumeration and restricts device-ID harvesting."
    ),

    // ── Wave L: Smart Productivity & Media Powerhouse (11) ────────────────────────────────
    X0R_VOICE_NOTE_TRANSCRIBER(
            "x0r_voice_note_transcriber", "msg_x0r_voice_note_transcriber", true, Section.MEDIA, false,
            "Chuyển tin nhắn thoại sang văn bản", "Voice note offline transcriber",
            "Cung cấp công cụ chuyển đổi nhanh tin nhắn thoại thành chữ khi đang họp hoặc không tiện bật loa.",
            "Provides a quick voice-to-text transcription helper when listening out loud is inconvenient."
    ),
    X0R_SMART_24MB_VIDEO_COMPRESSOR(
            "x0r_smart_24mb_video_compressor", "msg_x0r_smart_24mb_video_compressor", true, Section.MEDIA, false,
            "Tự nén video thông minh vừa khít 24MB", "Smart 24MB video compressor",
            "Tính toán tốc độ bit tối ưu để nén video 4K dung lượng lớn vừa khít trần 24MB của Messenger mà vẫn sắc nét.",
            "Calculates optimal target bitrates to fit large videos cleanly under Messenger's 24MB upload ceiling."
    ),
    X0R_BANK_PARCEL_EXTRACTOR(
            "x0r_bank_parcel_extractor", "msg_x0r_bank_parcel_extractor", true, Section.CONVERSATIONS, false,
            "Tự bắt Số tài khoản & Mã vận đơn", "Smart bank & parcel extractor",
            "Nhận diện tự động số tài khoản ngân hàng và mã vận đơn giao hàng trong tin nhắn để sao chép 1 chạm.",
            "Automatically detects bank account numbers and courier tracking codes in messages for one-tap copy."
    ),
    X0R_DECOY_PIN_PANIC_MODE(
            "x0r_decoy_pin_panic_mode", "msg_x0r_decoy_pin_panic_mode", false, Section.PRIVACY, false,
            "Mật khẩu giả & Chế độ ngụy trang khẩn cấp", "Decoy PIN panic vault mode",
            "Nhập mã PIN phụ để mở Messenger ở chế độ sạch, tự động giấu các đoạn chat nhạy cảm và khóa tàng hình Kho thu hồi.",
            "Entering a secondary decoy PIN opens Messenger in a clean facade while hiding sensitive chats and the Vault."
    ),
    X0R_SMART_INBOX_FILTER(
            "x0r_smart_inbox_filter", "msg_x0r_smart_inbox_filter", true, Section.CONVERSATIONS, false,
            "Thanh lọc hộp thư thông minh (Chưa đọc / Nhóm / VIP)", "Liquid Glass smart inbox filter",
            "Bổ sung bộ lọc nhanh gọn để xem riêng tin nhắn chưa đọc, nhóm chat, liên hệ ưu tiên hoặc đoạn chat đã ghim.",
            "Adds a sleek quick filter bar to view Unread, Groups, VIP contacts, or Pinned threads in one tap."
    ),
    X0R_STICKER_FLOOD_COLLAPSER(
            "x0r_sticker_flood_collapser", "msg_x0r_sticker_flood_collapser", false, Section.DECLUTTER, false,
            "Gộp chuỗi nhãn dán thả liên tiếp trong nhóm", "Group sticker flood collapser",
            "Thu gọn các chuỗi nhãn dán hoặc biểu tượng thả dồn liên tiếp trong nhóm chat để không trôi tin quan trọng.",
            "Collapses consecutive bursts of spam stickers in group chats so important messages stay visible."
    ),
    X0R_LATE_NIGHT_SEND_GUARD(
            "x0r_late_night_send_guard", "msg_x0r_late_night_send_guard", false, Section.PRIVACY, false,
            "Lá chắn xác nhận gửi tin nhắn ban đêm", "Late-night send confirmation guard",
            "Bật hộp thoại nhắc xác nhận 2 lần khi gửi tin trong khung giờ khuya (23:00–06:00) để tránh lỡ lời.",
            "Prompts for extra confirmation when sending messages during late-night hours (23:00-06:00)."
    ),
    X0R_CELLULAR_MEDIA_SAVER(
            "x0r_cellular_media_saver", "msg_x0r_cellular_media_saver", false, Section.MEDIA, false,
            "Tiết kiệm 4G/5G (Chặn tải ngầm ảnh & video)", "Cellular media preload saver",
            "Tự phát hiện khi đang dùng dữ liệu di động để hạn chế tải trước ảnh và video độ phân giải cao.",
            "Detects metered cellular networks and pauses background high-res media preloading to save mobile data."
    ),
    X0R_LIVE_COMPOSER_TRANSLATOR(
            "x0r_live_composer_translator", "msg_x0r_live_composer_translator", true, Section.CONVERSATIONS, false,
            "Dịch trực tiếp ngay trong ô soạn tin nhắn", "Live outgoing composer translator",
            "Gõ tiếng Việt ngay trong khung chat và chuyển ngữ nhanh sang tiếng Anh, Trung, Nhật, Hàn trước khi bấm gửi.",
            "Translates text directly inside the composer before sending so you can chat fluently across languages."
    ),
    X0R_WRONG_CHAT_SEND_GUARD(
            "x0r_wrong_chat_send_guard", "msg_x0r_wrong_chat_send_guard", false, Section.PRIVACY, false,
            "Cảnh báo chống gửi nhầm nhóm công ty & gia đình", "Wrong-chat send warning guard",
            "Đánh dấu các nhóm nhạy cảm bằng viền cảnh báo nổi bật và hỏi xác nhận trước khi gửi tệp hoặc hình ảnh.",
            "Marks sensitive group chats with a warning accent and prompts before sending photos or files."
    ),
    X0R_VOICE_AUDIO_ROUTE_LOCK(
            "x0r_voice_audio_route_lock", "msg_x0r_voice_audio_route_lock", false, Section.MEDIA, false,
            "Khóa loa trong chống nhảy loa ngoài khi nghe thoại", "Voice audio route lock",
            "Giữ cố định luồng phát tin nhắn thoại ra loa trong hoặc tai nghe, tránh tự nhảy loa ngoài nơi đông người.",
            "Locks voice note playback to the earpiece or speaker to prevent sudden public speakerphone switches."
    ),

    // ── Wave M: Everyday Power Utilities & Anti-Scam (10) ─────────────────────────────────
    X0R_SENDER_FOLDER_ORGANIZER(
            "x0r_sender_folder_organizer", "msg_x0r_sender_folder_organizer", true, Section.MEDIA, false,
            "Tự phân thư mục theo tên người gửi khi tải ảnh", "Sender-folder media organizer",
            "Tự động lưu ảnh và video tải về vào thư mục con mang tên từng người gửi giúp tìm kiếm siêu nhanh.",
            "Organizes downloaded photos and videos into per-sender subfolders under Download/Zaxor/Messenger."
    ),
    X0R_UNREAD_DIGEST_STUDIO(
            "x0r_unread_digest_studio", "msg_x0r_unread_digest_studio", true, Section.CONVERSATIONS, false,
            "Gom nhanh tin nhắc tên, liên kết & số tiền", "Unread mentions & links digest",
            "Tổng hợp nhanh toàn bộ tin nhắn có nhắc tên, đường dẫn web hoặc mốc tiền bạc từ nhóm chat dài.",
            "Extracts mentions, web links, and monetary amounts from long group threads into a quick digest."
    ),
    X0R_MULTI_PHOTO_PDF_BUNDLER(
            "x0r_multi_photo_pdf_bundler", "msg_x0r_multi_photo_pdf_bundler", true, Section.MEDIA, false,
            "Gom nhiều ảnh thành 1 tệp PDF sắc nét", "Multi-photo to PDF bundler",
            "Gộp nhiều ảnh chụp hóa đơn hoặc tài liệu thành một tệp PDF duy nhất ngay trên máy trước khi gửi.",
            "Combines multiple document photos into a single crisp PDF file on-device before sharing."
    ),
    X0R_AUTO_CACHE_HYGIENE(
            "x0r_auto_cache_hygiene", "msg_x0r_auto_cache_hygiene", true, Section.TRACKING, false,
            "Tự dọn rác bộ nhớ đệm cũ quá 7 ngày", "Auto media cache hygiene",
            "Giải phóng tự động hàng GB ảnh và video tạm cũ quá 7 ngày của Messenger mà không ảnh hưởng đăng nhập.",
            "Reclaims gigabytes of stale temporary Messenger media cache older than 7 days without touching login data."
    ),
    X0R_CUSTOM_LOCATION_PIN(
            "x0r_custom_location_pin", "msg_x0r_custom_location_pin", true, Section.CONVERSATIONS, false,
            "Chia sẻ ghim tọa độ bản đồ tùy chọn", "Custom location pin share",
            "Tạo nhanh liên kết ghim tọa độ điểm hẹn theo ý muốn mà không làm lộ vị trí nhà riêng.",
            "Generates a clean shareable map pin link for any chosen coordinates without exposing your home GPS."
    ),
    X0R_ANTI_SCAM_DETECTOR(
            "x0r_anti_scam_detector", "msg_x0r_anti_scam_detector", true, Section.PRIVACY, false,
            "Lá chắn phát hiện tin nhắn lừa đảo & rác", "Anti-scam & spam message detector",
            "Phát hiện ngoại tuyến các mẫu tin nhắn lừa đảo phổ biến (tuyển cộng tác viên, vay nóng, giả danh ngân hàng) kèm cảnh báo đỏ.",
            "Detects common offline scam and phishing message patterns and flags them with a clear warning."
    ),
    X0R_DRIVE_TTS_READER(
            "x0r_drive_tts_reader", "msg_x0r_drive_tts_reader", false, Section.CONVERSATIONS, false,
            "Đọc to tin nhắn mới khi đang lái xe", "Hands-free drive TTS reader",
            "Tự động đọc to nội dung tin nhắn đến qua tai nghe không dây bằng giọng nói tiếng Việt hoặc tiếng Anh.",
            "Reads incoming messages aloud through Bluetooth headsets using Android Text-to-Speech while driving."
    ),
    X0R_CALL_DURATION_LEDGER(
            "x0r_call_duration_ledger", "msg_x0r_call_duration_ledger", true, Section.PRIVACY, false,
            "Sổ nhật ký cuộc gọi & thời lượng gọi cục bộ", "Local call duration ledger",
            "Ghi lại lịch sử chi tiết từng cuộc gọi Messenger (giờ gọi, nhỡ hay nghe máy, thời lượng) ngay trên máy.",
            "Maintains an on-device ledger of Messenger calls with exact timestamps, missed status, and duration."
    ),
    X0R_SMART_TEXT_FORMATTER(
            "x0r_smart_text_formatter", "msg_x0r_smart_text_formatter", true, Section.CONVERSATIONS, false,
            "Định dạng danh sách & cắt đoạn tin nhắn dài", "Smart text formatter & splitter",
            "Tự đánh số thứ tự danh sách, đóng khung trích dẫn và chia gọn các đoạn văn bản quá dài trước khi gửi.",
            "Formats numbered lists, quotes, and splits overly long text messages cleanly before sending."
    ),
    X0R_SCROLL_ANCHOR_LOCK(
            "x0r_scroll_anchor_lock", "msg_x0r_scroll_anchor_lock", false, Section.CONVERSATIONS, false,
            "Khóa vị trí đang đọc chống giật tụt xuống đáy", "Scroll-position anchor lock",
            "Giữ cố định vị trí khi đang lội tin nhắn cũ để tin mới đến không làm khung chat tự nhảy xuống cuối.",
            "Preserves your scroll position while reading older chat history when new messages arrive."
    ),
    X0R_GMSCORE_PUSH_ROUTING(
            "x0r_gmscore_push_routing", null, false, Section.SETUP, true,
            "Định tuyến thông báo đẩy qua MicroG / GmsCore", "MicroG & GmsCore push routing",
            "Định tuyến thông báo đẩy cho thiết bị không có Dịch vụ Google (Huawei hoặc ROM thuần) thông qua GmsCore / MicroG.",
            "Routes push notifications through MicroG / GmsCore on de-Googled and Huawei devices without Play Services."
    ),
    X0R_GALLERY_TO_COMPOSER_BRIDGE(
            "x0r_gallery_to_composer_bridge", "msg_x0r_gallery_to_composer_bridge", true, Section.MEDIA, false,
            "Đưa thẳng ảnh từ Thư viện ngoài vào ô soạn tin", "Direct Gallery-to-Composer bridge",
            "Đưa trực tiếp ảnh hoặc video chọn từ ứng dụng Thư viện ngoài vào ngay khung soạn tin nhắn đang mở.",
            "Injects photos and videos picked from your external Gallery app straight into the active chat composer."
    ),

    // ── Wave N: Cross-Platform Flagship Finale (8 -> 224 total) ───────────────────────────
    X0R_CHROME_CUSTOM_TABS_BRIDGE(
            "x0r_chrome_custom_tabs_bridge", "msg_x0r_chrome_custom_tabs_bridge", true, Section.CONVERSATIONS, false,
            "Mở liên kết bằng Chrome Custom Tabs", "Chrome Custom Tabs link bridge",
            "Mở liên kết web trong thẻ trình duyệt tích hợp Chrome hoặc Brave giúp giữ đăng nhập, chặn quảng cáo và bấm quay lại ngay đoạn chat.",
            "Opens shared web links in Chrome or Brave Custom Tabs to keep cookies and ad-blocking while returning straight to chat on Back."
    ),
    X0R_SHOULDER_SURF_NAME_MASK(
            "x0r_shoulder_surf_name_mask", "msg_x0r_shoulder_surf_name_mask", false, Section.PRIVACY, false,
            "Ẩn tên liên hệ chống nhìn trộm", "Shoulder-surf contact name mask",
            "Che tên hiển thị của người nhắn bằng bí danh trung tính khi ngồi chỗ đông người hoặc quay màn hình.",
            "Masks contact display names behind neutral aliases for public privacy or screen recordings."
    ),
    X0R_GHOST_EYE_QUICK_SWITCH(
            "x0r_ghost_eye_quick_switch", "msg_x0r_ghost_eye_quick_switch", true, Section.PRIVACY, false,
            "Nút mắt tàng hình chuyển nhanh 1 chạm", "One-tap ghost eye switch",
            "Thêm công tắc nhanh chuyển tức thì giữa chế độ Đọc trộm và Đã xem thật ngay trong thao tác nhanh.",
            "Adds a one-tap quick switch to toggle instantly between Ghost Read and normal Seen receipts."
    ),
    X0R_STORY_AUTO_LOOP_REPLAY(
            "x0r_story_auto_loop_replay", "msg_x0r_story_auto_loop_replay", false, Section.MEDIA, false,
            "Tự động phát lặp lại Story video", "Story auto-loop replay",
            "Tự động lặp vòng video Tin liên tục cho tới khi bạn tự chạm hoặc vuốt chuyển sang Tin kế tiếp.",
            "Continuously loops video Stories smoothly until you manually tap or swipe to the next Story."
    ),
    X0R_TASKER_AUTOMATION_BRIDGE(
            "x0r_tasker_automation_bridge", "msg_x0r_tasker_automation_bridge", false, Section.CONVERSATIONS, false,
            "Cầu nối tự động hóa Tasker & MacroDroid", "Tasker & automation broadcast bridge",
            "Phát sự kiện nội bộ tùy chọn khi có tin nhắn ưu tiên hoặc cuộc gọi để tự nối kịch bản Tasker và MacroDroid.",
            "Emits opt-in local broadcasts for VIP messages and calls so you can wire Tasker or MacroDroid automations."
    ),
    X0R_SHAKE_TO_LOCK_SHIELD(
            "x0r_shake_to_lock_shield", "msg_x0r_shake_to_lock_shield", false, Section.PRIVACY, false,
            "Lắc điện thoại bật khiên khóa mờ khẩn cấp", "Shake-to-lock emergency shield",
            "Dùng cảm biến gia tốc phát hiện cú lắc tay nhanh để lập tức bật lớp làm mờ chống nhìn trộm trong tích tắc.",
            "Uses the accelerometer to activate the privacy blur shield instantly whenever you give your phone a quick shake."
    ),
    X0R_CHAT_QR_VIETQR_BRIDGE(
            "x0r_chat_qr_vietqr_bridge", "msg_x0r_chat_qr_vietqr_bridge", true, Section.MEDIA, false,
            "Cầu nối quét nhanh mã QR & VietQR trong chat", "Chat QR & VietQR instant bridge",
            "Nhận diện chuỗi mã ngân hàng VietQR và mở nhanh ảnh mã QR ngay trong Messenger mà không cần chuyển nhiều bước.",
            "Detects VietQR banking payloads and opens a quick QR image bridge directly from Messenger."
    ),
    X0R_DISGUISED_CHAT_SHORTCUT(
            "x0r_disguised_chat_shortcut", "msg_x0r_disguised_chat_shortcut", true, Section.SETUP, false,
            "Tạo phím tắt đoạn chat ngụy trang ra màn hình chính", "Disguised direct-chat home shortcut",
            "Ghim phím tắt nhảy nhanh vào Messenger ngoài màn hình chính dưới tên hiển thị trung tính (VD: Ghi chú nhanh).",
            "Pins a neutral home-screen launcher shortcut (such as Quick Notes) for discreet one-tap access."
    ),
    X0R_IOS_CALL_ISLAND(
            "x0r_ios_call_island", "msg_x0r_ios_call_island", true, Section.APPEARANCE, false,
            "Đảo cuộc gọi đến Kính Lỏng kiểu iOS", "iOS Liquid Glass incoming call island",
            "Hiển thị viên thuốc nổi Kính Lỏng bo tròn ngay dưới camera đục lỗ khi có cuộc gọi Messenger đến với nút Nghe xanh lá và Từ chối đỏ chuẩn iOS.",
            "Displays a frosted floating Dynamic Island pill below the cutout for incoming Messenger calls with iOS emerald Accept and crimson Decline buttons."
    ),
    X0R_IOS_ONGOING_CALL_PILL(
            "x0r_ios_ongoing_call_pill", "msg_x0r_ios_ongoing_call_pill", false, Section.APPEARANCE, false,
            "Viên thuốc Đảo động khi đang gọi kiểu iOS 27", "Live Activity ongoing call island",
            "Hiển thị viên thuốc kính lỏng nhỏ gọn ôm sát camera trên đỉnh màn hình với bộ đếm thời gian cuộc gọi và nút kết thúc một chạm khi thoát ra ngoài.",
            "Displays a compact Live Activity glass pill around the cutout with a live MM:SS call timer and 1-tap end button while multitasking."
    ),
    X0R_LIQUID_GLASS_CHAT_BUBBLES(
            "x0r_liquid_glass_chat_bubbles", "msg_x0r_liquid_glass_chat_bubbles", false, Section.APPEARANCE, false,
            "Bong bóng tin nhắn Kính Lỏng trong suốt iOS 27", "Liquid Glass iMessage chat bubbles",
            "Biến bong bóng tin nhắn trong phòng trò chuyện thành lớp kính lỏng trong suốt có viền sáng mịn giúp ảnh nền xuyên qua sắc nét.",
            "Renders chat message bubbles with translucent optical Liquid Glass depth and crisp specular borders so custom wallpapers shine through."
    ),
    X0R_LIQUID_GLASS_REACTION_PILL(
            "x0r_liquid_glass_reaction_pill", "msg_x0r_liquid_glass_reaction_pill", false, Section.APPEARANCE, false,
            "Thanh cảm xúc nhấn giữ Kính Lỏng nảy lò xo", "Liquid Glass reaction context pill",
            "Nâng cấp thanh chọn biểu cảm khi nhấn giữ tin nhắn thành viên thuốc kính lỏng sáng bóng kèm hiệu ứng bật lò xo mượt mà.",
            "Transforms the long-press message emoji reaction tray into a frosted Liquid Glass capsule with spring pop-in animation."
    ),
    X0R_IOS_GLASS_PIN_LOCK(
            "x0r_ios_glass_pin_lock", "msg_x0r_ios_glass_pin_lock", false, Section.PRIVACY, false,
            "Màn hình khóa mã PIN Kính Lỏng kiểu iPhone", "iOS 27 Liquid Glass PIN lock screen",
            "Bàn phím số tròn kính lỏng trong suốt trên nền mờ hậu cảnh kiểu màn hình khóa iPhone để mở khóa bảo vệ đoạn trò chuyện.",
            "Presents a translucent circular iPhone-style Liquid Glass passcode keypad over a blurred backdrop for chat and app unlocking."
    ),
    X0R_AURORA_STORY_RINGS(
            "x0r_aurora_story_rings", "msg_x0r_aurora_story_rings", false, Section.APPEARANCE, false,
            "Vòng tin quang phổ cực quang & thẻ hộp thư kính", "Aurora gradient Story rings & glass inbox",
            "Phủ vòng ánh sáng chuyển sắc cực quang quanh ảnh đại diện mục tin và đồng bộ viền kính lỏng nhẹ cho hộp thư.",
            "Wraps inbox Story avatars in smooth Aurora gradient halos and harmonizes inbox highlights with subtle Liquid Glass rims."
    ),
    X0R_IOS_MESSAGE_ISLAND(
            "x0r_ios_message_island", "msg_x0r_ios_message_island", false, Section.CONVERSATIONS, false,
            "Đảo động tin nhắn mới & trả lời nhanh ẩn đã xem", "iOS 27 Message Dynamic Island & quick reply",
            "Hiện viên thuốc kính lỏng nhỏ gọn khi có tin nhắn mới; chạm để mở ô trả lời nhanh ngay tại chỗ mà không thoát ứng dụng đang mở và không báo đã xem.",
            "Pops a frosted Message Dynamic Island on incoming messages; tap to expand an inline RemoteInput ghost quick-reply bar without leaving your current app."
    ),
    X0R_VIP_GROUP_KEYWORD_FILTER(
            "x0r_vip_group_keyword_filter", "msg_x0r_vip_group_keyword_filter", false, Section.CONVERSATIONS, false,
            "Bộ lọc thông báo nhóm ồn ào chỉ báo từ khóa ưu tiên", "VIP keyword-only group alert filter",
            "Tự động tắt tiếng các tin nhắn thường trong nhóm đông người, chỉ giữ thông báo khi có nhắc tên hoặc trúng danh sách từ khóa quan trọng.",
            "Silences routine noisy group chatter and alerts you only when messages match your configured VIP keywords or mentions."
    ),
    X0R_STRANGER_CALL_SHIELD(
            "x0r_stranger_call_shield", "msg_x0r_stranger_call_shield", false, Section.PRIVACY, false,
            "Khiên chặn im lặng cuộc gọi từ người lạ", "Stranger & spam call shield",
            "Tự động ẩn chuông và chặn các cuộc gọi từ tài khoản lạ hoặc mục tin nhắn chờ trong khi vẫn cho người quen gọi bình thường.",
            "Automatically shields incoming calls from unknown accounts and message requests while allowing trusted contacts through."
    ),
    X0R_DRIVING_GAMING_RESPONDER(
            "x0r_driving_gaming_responder", "msg_x0r_driving_gaming_responder", false, Section.CONVERSATIONS, false,
            "Tự trả lời thông minh khi đang lái xe hoặc chơi game", "Driving & gaming auto-responder",
            "Tự nhận diện kết nối âm thanh không dây trên xe hoặc chế độ xoay ngang chơi game để tự động gửi lời nhắn báo bận lịch sự.",
            "Detects active Bluetooth audio or landscape gaming mode and dispatches a polite cooldown-protected RemoteInput busy reply automatically."
    ),
    X0R_CROSS_APP_REF_PIN(
            "x0r_cross_app_ref_pin", "msg_x0r_cross_app_ref_pin", false, Section.CONVERSATIONS, false,
            "Ghim thẻ kính lỏng đối chiếu xuyên ứng dụng", "Cross-app floating reference pin",
            "Ghim nhanh số tài khoản, địa chỉ hoặc mã đơn hàng từ bộ nhớ tạm thành thẻ kính lỏng kéo thả nổi xuyên ứng dụng để chạm sao chép một lần.",
            "Pins clipboard text (bank accounts, addresses, order IDs) into a draggable Liquid Glass mini-card floating over other apps with 1-tap copy."
    ),
    X0R_SENSITIVE_RECALL_TIMER(
            "x0r_sensitive_recall_timer", "msg_x0r_sensitive_recall_timer", false, Section.PRIVACY, false,
            "Hẹn giờ đếm ngược nhắc thu hồi tin nhắn nhạy cảm", "Sensitive message recall countdown",
            "Đặt bộ đếm nhắc tự thu hồi sau vài phút cho mật khẩu, mã xác thực hoặc thông tin riêng tư vừa gửi để tránh quên xóa.",
            "Schedules a local countdown reminder after sending sensitive info (OTPs, passwords) so you never forget to unsend it."
    ),
    X0R_STORAGE_CHAT_INSIGHTS(
            "x0r_storage_chat_insights", "msg_x0r_storage_chat_insights", false, Section.TRACKING, false,
            "Phân tích dung lượng bộ nhớ đệm ngoại tuyến", "On-device storage & chat insights",
            "Quét hoàn toàn ngoại tuyến ngay trên điện thoại để hiển thị chi tiết dung lượng ảnh, video, ghi âm và tệp tạm mà không gửi dữ liệu ra ngoài.",
            "Runs a 100% offline local scan breaking down cached photos, videos, voice notes, and temporary files with zero telemetry."
    ),
    X0R_IOS_TAPTIC_HAPTICS(
            "x0r_ios_taptic_haptics", "msg_x0r_ios_taptic_haptics", false, Section.APPEARANCE, false,
            "Rung vi mô chuẩn Taptic iOS 27", "iOS 27 Taptic micro-haptics",
            "Phát nhịp rung vi mô siêu mịn chuẩn động cơ rung iPhone mỗi khi bung Đảo động, mở khay cảm xúc, bấm phím khóa hoặc nhận cuộc gọi.",
            "Delivers crisp Apple Taptic-style micro-haptics on Dynamic Island morphs, reaction trays, Glass PIN keys, and call confirmations."
    );

    public enum Section {
        PRIVACY("Quyền riêng tư, Tàng hình & Bảo mật", "Privacy, Ghost Mode & Security"),
        MEDIA("Ảnh 4K, Video, Story & Tin nhắn thoại", "4K Media, Stories & Voice"),
        CONVERSATIONS("Trò chuyện thông minh & Công cụ", "Smart Conversations & Tools"),
        APPEARANCE("Giao diện Kính Lỏng iOS 27.3 & Chủ đề", "Liquid Glass iOS 27.3 & Themes"),
        ADS_AI("Chặn Quảng cáo & Meta AI", "Ads & Meta AI"),
        DECLUTTER("Dọn dẹp Hộp thư & Thanh điều hướng", "Inbox & Tab Declutter"),
        TRACKING("Chặn Theo dõi, Dọn Cache & Chẩn đoán", "Tracking, Cache & Diagnostics"),
        SETUP("Cài đặt nền tảng, Nhân bản & Ngụy trang", "Setup, Clone & Disguise");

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
