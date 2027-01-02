/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPatchFeature.java
// Java / Android API 26+ / Canonical 38 Feature IDs for Curated Photos X0R Suite (1:1 synced with Kotlin PhotosFeatureId)

package app.zaxor.extension.photos;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unused")
public enum PhotosPatchFeature {

    // Clean Feed, AI, Promos & Navigation (6)
    HIDE_AI_TOOLS(
            "hide_ai_tools",
            "Hide AI & Gemini tools",
            "Ẩn công cụ AI & Gemini",
            "Hides Ask Photos, Gemini, Help me edit, Magic Editor, Remix and generative Create shortcuts.",
            "Ẩn Ask Photos, Gemini, Help me edit, Magic Editor, Remix và các công cụ tạo ảnh AI.",
            "Shows Google Photos' built-in Ask Photos, Gemini, Magic Editor and AI Create shortcuts normally.",
            "Hiển thị lại đầy đủ Ask Photos, Gemini, Magic Editor và các nút công cụ AI mặc định của Google Photos.",
            true,
            Section.CLEAN_AI,
            false
    ),
    HIDE_STORAGE_PROMOS(
            "hide_storage_promos",
            "Hide Google One & storage promos",
            "Ẩn quảng cáo Google One",
            "Hides Google One upgrade banners, backup nags, winback offers and the account storage upsell card.",
            "Ẩn biểu ngữ mua Google One, nhắc sao lưu, ưu đãi nâng cấp và thẻ quảng cáo dung lượng.",
            "Shows stock Google One storage upgrade banners, backup reminders and account quota offers.",
            "Hiển thị lại các biểu ngữ mời mua Google One, nhắc sao lưu và thẻ nâng cấp dung lượng mặc định.",
            false,
            Section.CLEAN_AI,
            true
    ),
    HIDE_MEMORIES_NAGS(
            "hide_memories_nags",
            "Hide Memories & Creations nags",
            "Ẩn gợi ý Kỷ niệm & Sáng tạo",
            "Suppresses intrusive 'Try this' launch cards, Create tab stamps and memory promo tooltips.",
            "Ẩn thẻ 'Thử ngay', nhãn mới ở tab Tạo và thông báo quảng bá Kỷ niệm gây phiền.",
            "Restores stock 'Try this' suggestion cards, Create tab badges and Memories promotional tips.",
            "Hiển thị lại các thẻ 'Thử ngay', nhãn gợi ý ở tab Tạo và thông báo Kỷ niệm mặc định.",
            false,
            Section.CLEAN_AI,
            true
    ),
    HIDE_MEMORIES_CAROUSEL(
            "hide_memories_carousel",
            "Hide top Memories stories carousel",
            "Ẩn thanh Kỷ niệm trên đầu lưới",
            "Cleanly hides the top Memories / Stories carousel banner on HomeActivity for more grid space and privacy.",
            "Ẩn gọn thanh Kỷ niệm / Stories chiếm đầu màn hình chính để rộng lưới ảnh và tránh lộ ảnh cũ.",
            "Shows the default Memories stories carousel at the top of your main Photos grid.",
            "Hiển thị lại thanh Kỷ niệm / Stories mặc định ở đầu lưới ảnh chính.",
            false,
            Section.CLEAN_AI,
            true
    ),
    HIDE_PRINT_SHOP_OFFERS(
            "hide_print_shop_offers",
            "Hide print & photo-book offers",
            "Ẩn ưu đãi in ảnh & sách ảnh",
            "Blocks photo book, canvas print, mug and retail print store promotional cards.",
            "Chặn thẻ quảng cáo in sách ảnh, tranh canvas và cửa hàng in ấn trong ứng dụng.",
            "Shows Google Photos' built-in photo book, canvas print and retail print store cards.",
            "Hiển thị lại các thẻ giới thiệu in sách ảnh, tranh canvas và cửa hàng in ấn mặc định.",
            false,
            Section.CLEAN_AI,
            true
    ),
    CUSTOMIZE_BOTTOM_NAV(
            "customize_bottom_nav",
            "Customize bottom navigation tabs",
            "Ẩn tab thanh điều hướng dưới",
            "Selectively hides Ask, Create, Updates, Collections or Search tabs while always keeping Photos accessible.",
            "Ẩn tùy chọn các tab Hỏi AI, Tạo, Cập nhật, Bộ sưu tập hoặc Tìm kiếm (luôn giữ tab Ảnh chính).",
            "Shows all default Google Photos bottom navigation tabs without hiding any destination.",
            "Hiển thị lại đầy đủ tất cả các tab mặc định trên thanh điều hướng dưới của Google Photos.",
            false,
            Section.CLEAN_AI,
            true
    ),
    REMOVE_TELEMETRY(
            "remove_telemetry",
            "Remove telemetry & analytics",
            "Chặn đo đạc & phân tích",
            "Blocks Firebase Analytics, Clearcut, Primes, HaTS surveys, Cronet telemetry and GrowthKit promo sync.",
            "Chặn Firebase Analytics, Clearcut, Primes, khảo sát HaTS, đo đạc Cronet và đồng bộ GrowthKit.",
            "Allows Google Photos' stock analytics, Clearcut/Primes telemetry and HaTS surveys to run normally.",
            "Cho phép Google Photos gửi lại dữ liệu đo đạc, thống kê Clearcut/Primes và khảo sát HaTS mặc định.",
            true,
            Section.CLEAN_AI,
            false
    ),

    // Camera, DCIM & Local Media (8)
    ONLY_REAL_CAMERA_DCIM(
            "only_real_camera_dcim",
            "Only DCIM/Camera counts as Camera",
            "Chỉ DCIM/Camera là Máy ảnh",
            "Keeps screenshots and third-party DCIM folders out of Camera so you can control backup per folder.",
            "Tách ảnh chụp màn hình và thư mục DCIM khác khỏi Máy ảnh để tự chọn thư mục sao lưu.",
            "Restores stock Photos behavior where every folder inside DCIM (including Screenshots) is forced into Camera backup.",
            "Trả về mặc định Google Photos: mọi thư mục trong DCIM (gồm cả Ảnh chụp màn hình) sẽ bị gộp chung vào sao lưu Máy ảnh.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    ENABLE_DCIM_BACKUP_CONTROL(
            "enable_dcim_backup_control",
            "Manual DCIM subfolder backup toggles",
            "Điều khiển sao lưu thư mục DCIM",
            "Unlocks individual cloud backup switches for Camera and every other subfolder inside DCIM.",
            "Mở khóa công tắc bật/tắt sao lưu riêng biệt cho Camera và mọi thư mục con trong DCIM.",
            "Hides individual backup switches for DCIM subfolders and follows Google Photos' default automatic Camera rule.",
            "Ẩn công tắc sao lưu riêng từng thư mục con DCIM và dùng quy tắc tự động gộp mặc định của Google Photos.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    FIX_DCIM_CLASSIFICATION(
            "fix_dcim_classification",
            "Accurate DCIM folder classification",
            "Sửa phân loại thư mục DCIM",
            "Prevents non-Camera DCIM media from being forcibly tagged as Camera roll items.",
            "Ngăn ảnh trong thư mục DCIM phụ bị gắn nhầm nhãn thuộc cuộn Camera chính.",
            "Uses stock Google Photos DCIM classification, which may group other DCIM folders under Camera roll.",
            "Dùng cách phân loại DCIM gốc của Google Photos (ảnh trong thư mục DCIM phụ có thể bị gộp vào cuộn Camera).",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    INDEPENDENT_MEDIA_SCANNER(
            "independent_media_scanner",
            "Independent local media scanner",
            "Trình quét tệp nội bộ độc lập",
            "Enhances local media discovery and read permission resilience for folders outside standard MediaStore.",
            "Cải thiện quét ảnh/video cục bộ và ổn định quyền đọc cho các thư mục ngoài MediaStore chuẩn.",
            "Relies solely on Android's standard MediaStore indexing without extra local folder scan hooks.",
            "Chỉ dùng trình lập chỉ mục MediaStore mặc định của Android, không chạy thêm hook quét thư mục nội bộ.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    LIFT_200MB_MEDIA_CAP(
            "lift_200mb_media_cap",
            "Lift 200 MiB cap (10 GiB 4K)",
            "Gỡ giới hạn 200 MiB (Video 4K 10 GiB)",
            "Raises legacy 200 MiB client-side media size thresholds to 10 GiB for large 4K high-bitrate local videos.",
            "Nâng ngưỡng kiểm tra kích thước 200 MiB cũ lên 10 GiB để sao lưu mượt video 4K dung lượng lớn.",
            "Restores Google Photos' stock 200 MiB client-side media check threshold for large local files.",
            "Khôi phục ngưỡng giới hạn kiểm tra tệp 200 MiB mặc định của Google Photos (video 4K nặng có thể bị bỏ qua).",
            true,
            Section.MEDIA_DCIM,
            false
    ),
    SMART_VIDEO_BACKUP_CAP(
            "smart_video_backup_cap",
            "Smart video backup cap / photos-only",
            "Giới hạn dung lượng video sao lưu",
            "Skip all videos or only videos exceeding your chosen MB cap (50 / 200 / 500 MB) during cloud backup.",
            "Bỏ qua toàn bộ video hoặc chỉ bỏ video nặng hơn mức chọn (50 / 200 / 500 MB) khi sao lưu đám mây.",
            "Uploads all videos normally without applying any size filter or photos-only restriction.",
            "Sao lưu bình thường toàn bộ video trong các thư mục đã chọn, không chặn theo dung lượng MB.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    SMART_POWER_NETWORK_BACKUP(
            "smart_power_network_backup",
            "Charging-only, battery & anti-roaming backup guard",
            "Chỉ sao lưu khi cắm sạc, đủ pin & chặn 4G/Roaming",
            "Defers heavy backup uploads unless charging (or above chosen battery %) and blocks metered/roaming cellular backup.",
            "Tạm giữ sao lưu khi chưa cắm sạc (hoặc pin dưới ngưỡng chọn) và chặn sao lưu qua mạng đo lưu lượng / chuyển vùng.",
            "Allows Google Photos to upload according to its stock Wi-Fi/battery behavior at any time.",
            "Để Google Photos tự quyết định thời điểm sao lưu theo mặc định (kể cả khi rút sạc).",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    TIMELINE_FOLDER_FILTER(
            "timeline_folder_filter",
            "Timeline folder filter (Block/Allow)",
            "Lọc thư mục Dòng thời gian",
            "Auto-discovers real device MediaStore folders and filters the main timeline via lexical SQLite rewriting in both Blocklist and Allowlist modes.",
            "Tự quét thư mục MediaStore thật trên máy và lọc Dòng thời gian chính qua SQLite ở cả chế độ Chặn và Cho phép.",
            "Displays every device media folder on the main Photos timeline without SQLite folder filtering.",
            "Hiển thị lại toàn bộ ảnh/video từ mọi thư mục trên Dòng thời gian chính, không lọc ẩn thư mục nào.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    STORAGE_HYGIENE_CLEANER(
            "storage_hygiene_cleaner",
            "Storage hygiene & duplicate cleaner",
            "Dọn ảnh trùng, video nặng & ảnh cũ",
            "Full-gallery 3-zone SHA-256 duplicate finder, heavy video finder (>=100 MB), aging screenshot finder, and Android 11+ reversible System Trash.",
            "Quét ảnh trùng SHA-256 3 vùng toàn thư viện, tìm video nặng (>=100 MB), ảnh chụp màn hình cũ và đưa vào Thùng rác an toàn.",
            "Disables the built-in Storage Hygiene studio tools; no duplicate or large-file scans are performed.",
            "Tạm tắt bộ công cụ Dọn ảnh trùng & video nặng trong danh sách studio; không chạy quét lưu trữ.",
            false,
            Section.MEDIA_DCIM,
            true
    ),

    // Viewer, Display, Gestures & Video Playback (10)
    AMOLED_DARK_THEME(
            "amoled_dark_theme",
            "AMOLED pure black dark theme",
            "Giao diện đen tuyền AMOLED",
            "Turns Google Photos dark surfaces, navigation bars and viewer backdrops pure #000000 while preserving Light Mode.",
            "Chuyển nền tối Google Photos thành đen tuyền #000000 tiết kiệm pin OLED, giữ nguyên chế độ Sáng.",
            "Uses Google Photos' standard Material dark-gray surfaces (#1F1F1F) whenever Dark Mode is active.",
            "Dùng lại nền xám tối Material mặc định của Google Photos khi máy ở chế độ Tối.",
            true,
            Section.VIEWER_DISPLAY,
            true
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate",
            "120Hz high refresh rate",
            "Tần số quét cao 120Hz",
            "Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) with built-in cached thermal & low-battery safety.",
            "Yêu cầu tần số quét tối đa (90Hz/120Hz/144Hz) giúp cuộn mượt và tự hạ nhiệt khi máy nóng/pin yếu.",
            "Leaves display refresh rate entirely to Android and stock Google Photos (often capped at 60Hz in viewer).",
            "Để hệ điều hành và Google Photos tự quyết định tần số quét (thường bị khóa ở 60Hz khi xem ảnh/video).",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    KEEP_SCREEN_ON_VIEWER(
            "keep_screen_on_viewer",
            "Keep screen on in viewer",
            "Giữ sáng màn hình khi xem ảnh",
            "Keeps the screen awake while viewing full-screen photos and videos without affecting idle sleep elsewhere.",
            "Giữ màn hình luôn sáng khi đang xem ảnh hoặc video toàn màn hình, tự tắt lại khi quay về lưới.",
            "Allows the screen to dim and sleep according to your normal Android screen timeout while viewing photos.",
            "Màn hình sẽ tự giảm sáng và tắt theo thời gian chờ mặc định của Android kể cả khi đang xem ảnh.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    VIEWER_MAX_BRIGHTNESS(
            "viewer_max_brightness",
            "Viewer brightness boost",
            "Tăng độ sáng khi xem ảnh",
            "Boosts screen brightness automatically inside the full-screen photo/video viewer and restores system brightness on exit.",
            "Tự động tăng độ sáng màn hình khi mở ảnh/video toàn màn hình và khôi phục độ sáng hệ thống khi thoát.",
            "Keeps your current system brightness unchanged when opening photos and videos full-screen.",
            "Giữ nguyên độ sáng hiện tại của hệ thống, không tự đẩy sáng khi mở xem ảnh/video toàn màn hình.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    OLED_NIGHT_DIMMER(
            "oled_night_dimmer",
            "OLED night comfort dimmer",
            "Bộ lọc dịu mắt ban đêm OLED",
            "Applies an adjustable (0-65%) warm amber or pure dim touch-passthrough overlay across gallery or viewer-only screens.",
            "Phủ lớp lọc ấm hoặc làm dịu màn hình (0-65%) không cản chạm cho toàn app hoặc riêng trình xem ban đêm.",
            "Removes the night comfort overlay completely so photos render with unmodified native display colors.",
            "Tắt hoàn toàn lớp phủ lọc đêm để hiển thị đúng màu sắc gốc 100% của màn hình.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    DISABLE_ULTRA_HDR_BOOST(
            "disable_ultra_hdr_boost",
            "Disable Ultra HDR screen brightness spike",
            "Chống chói Ultra HDR ban đêm",
            "Locks viewer window color mode to SDR (COLOR_MODE_DEFAULT + 1.0x HDR headroom on Android 14+) to stop blinding Ultra HDR flashes at night.",
            "Khóa cửa sổ xem ảnh về chuẩn SDR (COLOR_MODE_DEFAULT + 1.0x headroom trên Android 14+) chống chói mắt khi gặp ảnh Ultra HDR ban đêm.",
            "Allows Android and Google Photos to boost screen HDR headroom automatically when viewing Ultra HDR photos.",
            "Cho phép màn hình tự đẩy độ sáng HDR tối đa khi xem ảnh Ultra HDR như mặc định.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    HIDE_CONFIRM_CAST_BUTTON(
            "hide_confirm_cast_button",
            "Hide or 2-tap confirm TV Cast button",
            "Ẩn hoặc xác nhận 2 chạm nút Cast lên TV",
            "Hides the Chromecast/TV Cast button in the viewer (or requires a 2-tap confirmation) to prevent accidental casting.",
            "Ẩn nút truyền Cast lên TV trong trình xem (hoặc đòi chạm 2 lần xác nhận) để tránh bấm nhầm bắn ảnh riêng tư lên TV.",
            "Shows Google Photos' default TV Cast button with single-tap activation.",
            "Hiển thị lại nút Cast lên TV mặc định với 1 chạm như bản gốc.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "Double-back exit guard",
            "Nhấn Quay lại 2 lần để thoát",
            "Requires pressing Back twice within 2 seconds on Home and full-screen viewer so accidental gestures never close Photos.",
            "Yêu cầu bấm Quay lại 2 lần trong 2 giây tại màn hình chính và trình xem để tránh thoát nhầm.",
            "Restores single-press Back exit behavior immediately without a confirmation toast.",
            "Bấm nút Quay lại 1 lần ở màn hình chính sẽ thoát ứng dụng ngay lập tức như mặc định.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    VIEWER_SWIPE_GESTURES(
            "viewer_swipe_gestures",
            "Edge brightness & volume gestures",
            "Vuốt biên chỉnh sáng & âm lượng",
            "Vertical drag on outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with swipe or zoom.",
            "Vuốt dọc cạnh trái chỉnh độ sáng, cạnh phải chỉnh âm lượng ngay trong trình xem mà không cấn vuốt ảnh hay zoom.",
            "Disables outer-edge swipe HUD controls so vertical swipes only perform Google Photos' stock gestures (info/dismiss).",
            "Tắt cử chỉ vuốt dọc hai cạnh; mọi thao tác vuốt trong trình xem trở về hành vi mặc định của Google Photos.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    LIVE_EXIF_HUD(
            "live_exif_hud",
            "Live EXIF & camera info HUD",
            "Hiển thị nhanh thông số EXIF",
            "Adds a compact EXIF chip in the viewer to inspect resolution, megapixels, camera lens/aperture/ISO/shutter, GPS risk, and 1-tap Clean Share.",
            "Thêm nút EXIF gọn nhẹ trên trình xem để xem độ phân giải, khẩu độ, ISO, tốc độ màn trập, cảnh báo GPS và chia sẻ sạch 1 chạm.",
            "Hides the floating EXIF chip in the photo viewer so only stock Google Photos controls appear.",
            "Ẩn hoàn toàn nút xem nhanh EXIF trong trình xem ảnh, giữ giao diện xem ảnh tối giản như bản gốc.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    VIDEO_PLAYBACK_CONTROLS(
            "video_playback_controls",
            "Video speed (0.5×–2×), loop & mute",
            "Tốc độ video (0.5×–2×), lặp & tắt tiếng",
            "Adds persistent video speed presets (0.5× to 2.0×), outer-edge hold-to-2× boost, auto-loop toggle, and optional start-muted playback.",
            "Thêm tốc độ phát video (0.5×–2.0×), giữ biên tua nhanh 2×, lặp lại video và tùy chọn tự tắt tiếng lúc mới mở.",
            "Plays all videos at stock 1.0× speed with default audio and looping behavior (no hold-to-2× gesture).",
            "Phát video ở tốc độ chuẩn 1.0×, giữ nguyên âm thanh và cách lặp mặc định (không tua 2× khi giữ biên).",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    DISABLE_GRID_VIDEO_AUTOPLAY(
            "disable_grid_video_autoplay",
            "Disable grid video autoplay",
            "Tắt tự phát video trên lưới ảnh",
            "Stops muted video previews from auto-playing while scrolling the main Photos grid to save battery and preserve privacy.",
            "Ngăn video tự chạy xem trước khi cuộn lưới ảnh chính giúp tiết kiệm pin, mượt máy và tránh lộ nội dung nơi công cộng.",
            "Allows videos on the main Photos grid to auto-play muted previews while you scroll, matching stock behavior.",
            "Cho phép video tự động phát xem trước không tiếng trên lưới ảnh chính như mặc định của Google Photos.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),

    // Privacy, Security & Sharing (6)
    AUTO_SCRUB_EXIF_ON_SHARE(
            "auto_scrub_exif_on_share",
            "Auto-scrub EXIF/GPS on Share",
            "Tự xóa EXIF & GPS khi Chia sẻ",
            "Automatically strips GPS, camera EXIF, XMP, IPTC and Motion trailers losslessly whenever you share JPEG photos from Google Photos.",
            "Tự động xóa sạch tọa độ GPS, EXIF máy ảnh, XMP, IPTC và đuôi ẩn không giảm nét mỗi khi bạn bấm Chia sẻ ảnh JPEG.",
            "Shares original photo files untouched, keeping GPS coordinates, camera model and full EXIF metadata intact.",
            "Chia sẻ nguyên vẹn tệp ảnh gốc, giữ nguyên tọa độ GPS, tên máy ảnh và toàn bộ dữ liệu EXIF khi gửi đi.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    EXIF_PRIVACY_SCRUBBER(
            "exif_privacy_scrubber",
            "EXIF & GPS Privacy Lab (SAF)",
            "Phòng thí nghiệm xóa EXIF & GPS",
            "Inspects full JPEG metadata and losslessly scrubs GPS, EXIF, XMP, IPTC and post-EOI trailers via Android SAF.",
            "Kiểm tra chi tiết và xóa sạch GPS, tên máy ảnh, EXIF/XMP/IPTC khỏi ảnh JPEG không giảm chất lượng qua SAF.",
            "Hides manual SAF EXIF inspection & lossless scrubbing tools from the quick studio.",
            "Tạm tắt công cụ soi và tẩy EXIF/GPS thủ công qua SAF; ảnh trong máy không bị đụng tới.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    SANITIZE_SHARED_LINKS(
            "sanitize_shared_links",
            "Sanitize shared links",
            "Làm sạch liên kết chia sẻ",
            "Strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from outgoing shared URLs.",
            "Tự động loại bỏ tham số theo dõi (utm_*, fbclid, gclid, si, igsh) khỏi liên kết chia sẻ ra ngoài.",
            "Leaves shared URLs exactly as generated by Google Photos without stripping query parameters.",
            "Giữ nguyên đường dẫn chia sẻ gốc do Google Photos tạo ra, không cắt bỏ tham số theo dõi trên URL.",
            true,
            Section.PRIVACY_SECURITY,
            true
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock",
            "Biometric & PIN app lock",
            "Khóa ứng dụng Sinh trắc & PIN",
            "Protects Google Photos with fail-closed BiometricPrompt and salted PBKDF2-100k PIN lock (immune to Master Pause).",
            "Bảo vệ Google Photos bằng khóa vân tay/khuôn mặt và mã PIN PBKDF2-100k (bất tử trước Tạm dừng).",
            "Opens Google Photos directly without requiring fingerprint, face unlock or a custom X0R PIN.",
            "Mở thẳng vào Google Photos mà không yêu cầu xác thực vân tay, khuôn mặt hay mã PIN bảo mật.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield",
            "Privacy recents shield",
            "Khiên ẩn màn hình Đa nhiệm",
            "Blanks Google Photos thumbnails in Android Recents and blocks unauthorized captures using owned FLAG_SECURE.",
            "Làm đen ảnh thu nhỏ trong màn hình Đa nhiệm và chống chụp lén bằng FLAG_SECURE an toàn.",
            "Allows normal Recents preview thumbnails and standard Android screenshots inside Google Photos.",
            "Cho phép hiện xem trước trong màn hình Đa nhiệm và chụp màn hình bình thường trong Google Photos.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    SAFE_DELETE_CLOUD_GUARD(
            "safe_delete_cloud_guard",
            "Safe Delete & Cloud-Sync 2-tap guard",
            "Cảnh báo 2 chạm chống xóa nhầm cả Cloud",
            "Requires tapping Trash/Delete twice within 4s in Photos while warning that main Delete removes both Cloud and device copies.",
            "Yêu cầu bấm nút Xóa 2 lần trong 4 giây kèm cảnh báo rõ nút Xóa chính sẽ xóa cả bản trên Cloud lẫn máy.",
            "Triggers stock single-tap Google Photos delete prompts without an extra Cloud-sync warning tap.",
            "Bấm nút Xóa 1 chạm chạy thẳng theo mặc định Google Photos, không thêm bước nhắc chống xóa nhầm Cloud.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    SKIP_TRASH_CONFIRMATION(
            "skip_trash_confirmation",
            "Skip Move to Trash confirmation",
            "Bỏ qua xác nhận Chuyển vào thùng rác",
            "Skips the Move to trash confirmation prompt and moves selected items directly to Trash.",
            "Bỏ qua hộp thoại hỏi xác nhận Chuyển vào thùng rác để xóa nhanh chỉ với 1 chạm.",
            "Shows Google Photos' standard Move to trash confirmation dialog before moving items.",
            "Hiển thị lại hộp thoại xác nhận Chuyển vào thùng rác mặc định của Google Photos.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    CACHE_DIAGNOSTICS_CLEANER(
            "cache_diagnostics_cleaner",
            "Storage & cache cleaner (.nomedia)",
            "Dọn bộ nhớ đệm & bảo vệ .nomedia",
            "Inspects and clears temporary caches with automatic external .nomedia protection and low-RAM expired thumbnail trim without touching local media.",
            "Phân tích và dọn cache tạm kèm chống rác ảnh tạm (.nomedia) và tự giải phóng thumbnail khi thiếu RAM, không đụng ảnh gốc.",
            "Leaves temporary cache files and thumbnail cleanup entirely to stock Google Photos and Android.",
            "Không tự dọn cache tạm hay tạo .nomedia bảo vệ; để Google Photos và Android tự quản lý bộ nhớ đệm.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),

    // Coexistence, MicroG & System (8)
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill",
            "Floating X0R quick-access pill",
            "Nút nổi X0R truy cập nhanh",
            "Shows a draggable frosted 'X0R' pill inside Google Photos with persisted position (zero overlay permission).",
            "Hiển thị nút nổi 'X0R' có thể kéo thả lưu vị trí ngay trong Google Photos (không cần quyền vẽ đè).",
            "Hides the floating 'X0R' pill on the main grid (default OFF); reopen anytime via the exclusive Photos X0R card inside Google Photos Settings or long-pressing the app icon.",
            "Ẩn nút nổi 'X0R' ngoài lưới ảnh chính (mặc định TẮT). Mở lại bất kỳ lúc nào qua thẻ Photos X0R độc quyền trong Cài đặt Google Photos hoặc nhấn giữ icon app.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs",
            "CrashGuard & redacted logs",
            "Chống văng CrashGuard & log sạch",
            "Captures redacted diagnostics (stripping tokens, emails & cookies) and enables Safe Mode after repeated crashes.",
            "Ghi nhật ký chẩn đoán đã ẩn thông tin nhạy cảm và tự kích hoạt Chế độ An toàn nếu văng liên tục.",
            "Disables CrashGuard automatic Safe Mode fallback and stops recording redacted crash logs.",
            "Tắt cơ chế tự bật Chế độ An toàn khi văng liên tục và ngừng ghi nhật ký chẩn đoán nội bộ.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    DEVICE_PROFILE_SPOOF(
            "device_profile_spoof",
            "Spoof Pixel device profile",
            "Giả lập thiết bị Pixel (Auto 4K)",
            "Auto-locks to generation-isolated Pixel XL (4K Unlimited Original Quality) by default across Build and all 3 PackageManager APIs while isolating Media3/ExoPlayer/CameraX/WorkManager.",
            "Tự động khóa cứng hồ sơ Pixel XL 4K (ảnh & video gốc không giới hạn) mặc định, cách ly Media3/ExoPlayer/WorkManager giúp phát & tải 4K mượt tuyệt đối.",
            "Reports your real physical device model and capabilities directly to Google Photos (backup counts against standard Google account storage quota).",
            "Trả về đúng tên máy và cấu hình thiết bị thật cho Google Photos (ảnh/video sao lưu sẽ tính vào dung lượng tài khoản Google bình thường).",
            true,
            Section.SYSTEM_COEXIST,
            false
    ),
    GMSCORE_SUPPORT(
            "gmscore_support",
            "GmsCore / MicroG-RE support",
            "Hỗ trợ GmsCore / MicroG-RE",
            "Routes Play Services calls, push actions and account sign-in through MicroG-RE for non-root installs.",
            "Định tuyến dịch vụ Google Play và đăng nhập qua MicroG-RE cho máy không root.",
            "Routes Play Services calls to standard system Google Play Services (requires root/matching signature).",
            "Dùng trực tiếp Google Play Services mặc định của hệ thống thay vì định tuyến sang MicroG-RE.",
            true,
            Section.SYSTEM_COEXIST,
            false
    ),
    FIX_SELECTED_ACCOUNT(
            "fix_selected_account",
            "Preserve active MicroG account",
            "Giữ đăng nhập tài khoản (MicroG)",
            "Prevents Google Photos from resetting the selected Google account on cold start under MicroG-RE.",
            "Ngăn Google Photos tự xóa tài khoản đã chọn sau khi khởi động lại khi dùng cùng MicroG-RE.",
            "Uses stock account selection persistence (under MicroG-RE, Photos may occasionally ask you to re-pick your account).",
            "Dùng cơ chế nhớ tài khoản gốc (khi chạy với MicroG-RE, đôi lúc mở lại app sẽ hỏi chọn lại tài khoản Google).",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    FIX_SET_WALLPAPER_CRASH(
            "fix_set_wallpaper_crash",
            "Fix set wallpaper crash",
            "Sửa lỗi văng khi đặt hình nền",
            "Opens Photos' own cropper when the system wallpaper cropper rejects a picture.",
            "Mở trình cắt ảnh của Photos khi trình đặt hình nền của máy không nhận ảnh.",
            "Uses the stock wallpaper call, which closes Photos on phones without a matching system cropper.",
            "Dùng lệnh đặt hình nền gốc, Photos sẽ tự đóng trên máy không có trình cắt ảnh phù hợp.",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    FIX_PERMISSION_OVERLAP_CRASH(
            "fix_permission_overlap_crash",
            "Fix overlapping permission crash",
            "Sửa lỗi văng khi xin quyền chồng nhau",
            "Ignores a second permission prompt while one is still open. Repeat the action to ask again.",
            "Bỏ qua yêu cầu quyền thứ hai khi yêu cầu đầu còn mở. Thao tác lại để được hỏi lại.",
            "Photos closes when two permission prompts overlap.",
            "Photos tự đóng khi hai yêu cầu quyền chồng lên nhau.",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    FIX_BACKUP_NOTIFICATION_CRASH(
            "fix_backup_notification_crash",
            "Fix backup notification crash",
            "Sửa lỗi văng do thông báo sao lưu",
            "Creates the backup notification channel when it is missing, so the first backup can start on a new install.",
            "Tạo kênh thông báo sao lưu khi còn thiếu, để lần sao lưu đầu trên bản mới cài chạy được.",
            "On Android 14 and later, Photos can close if a backup starts before it has created its notification channels.",
            "Từ Android 14, Photos có thể tự đóng nếu sao lưu chạy trước khi app tạo xong kênh thông báo.",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name",
            "Install beside stock Photos (Clone)",
            "Cài song song Photos gốc (Clone)",
            "Renames package, all providers (including Samsung, Locked Folder & CleanShare), and permissions for clean side-by-side install.",
            "Đổi tên gói, toàn bộ provider và quyền hạn để cài song song không đụng Google Photos mặc định.",
            "Keeps the stock Google Photos package name (build-time option; replaces stock Photos on root/matching installs).",
            "Giữ nguyên tên gói Google Photos gốc (tùy chọn lúc vá APK; không chạy song song dưới dạng bản nhân bản).",
            false,
            Section.SYSTEM_COEXIST,
            false
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            "Custom app name & 6 launcher icons",
            "Tên app & 6 biểu tượng thích ứng",
            "Customizes launcher display label and adds 6 original vector Adaptive Launcher Icons (Stock, Prism, AMOLED, Emerald, Indigo, Stealth) switchable live.",
            "Tùy chỉnh tên ứng dụng và bổ sung 6 bộ biểu tượng Vector thích ứng (Gốc, Lăng Kính, AMOLED, Ngọc Lục Bảo, Indigo, Ẩn Danh) chuyển đổi trực tiếp.",
            "Uses the default Google Photos launcher name and original app icon.",
            "Giữ tên ứng dụng và biểu tượng Google Photos mặc định trên màn hình chính.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates",
            "Disable Play Store auto-updates",
            "Chặn tự cập nhật Play Store",
            "Suppresses in-app Google Play update prompts and version nags on patched builds.",
            "Chặn hộp thoại nhắc cập nhật từ Google Play Store trên bản đã vá.",
            "Allows Google Photos' built-in update prompts and Play Store version reminders to appear normally.",
            "Cho phép Google Photos hiện lại thông báo mời cập nhật phiên bản mới từ Google Play Store.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    PHENOTYPE_FLAG_LAB(
            "phenotype_flag_lab",
            "Phenotype & Dynamic Flag Lab",
            "Phòng Lab Cờ Ẩn Phenotype",
            "Live privacy-guarded Phenotype / Mendel flag scanner, override studio, curated Pixel experiment presets, and internal Activity launcher.",
            "Quét & ghi đè trực tiếp các cờ thí nghiệm Phenotype / Mendel mới nhất của Google Photos (tắt mặc định, an toàn PII).",
            "Keeps all dynamic Phenotype flag overrides inactive and uses stock Google Photos experiment values.",
            "Tắt lớp ghi đè cờ động Phenotype; Google Photos chạy theo giá trị thí nghiệm mặc định.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    RESTORE_MADE_FOR_YOU_CREATIONS(
            "restore_made_for_you_creations",
            "Restore Creations & Made-for-You archive",
            "Khôi phục Creations & Dành cho bạn",
            "Re-enables Made-for-You Creations cards, saved creations buttons, raw creation downloads, and unlocks the offline Creations Archive exporter.",
            "Bật lại mục Dành cho bạn (Made-for-You), nút tải Creations gốc và mở kho xuất bản sao ngoại tuyến trong Aurora Hub.",
            "Uses stock Google Photos Creations visibility and default download controls.",
            "Giữ nguyên trạng thái hiển thị Creations và nút tải xuống mặc định của Google Photos.",
            false,
            Section.CLEAN_AI,
            true
    ),
    PROACTIVE_AI_MODEL_PREFETCH(
            "proactive_ai_model_prefetch",
            "Proactive on-device AI & MDD prefetcher",
            "Tự động tải trước model AI & MDD",
            "Enables eager background pre-fetching of Magic Eraser v3, Unblur, HDRify, Audio Eraser & Segmentation models while suppressing MDD delays and auto-pruning.",
            "Kích hoạt tải trước chủ động model AI (Magic Eraser v3, Unblur, HDRify, lọc tạp âm) và chặn trì hoãn hay tự xóa model trên máy.",
            "Uses stock lazy on-demand AI model downloads with Google's default scheduling and pruning.",
            "Dùng cơ chế tải model AI theo yêu cầu mặc định của Google Photos.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    FLOATING_DOCK_STORY_TYPOGRAPHY(
            "floating_dock_story_typography",
            "Floating pill dock & Story typography",
            "Thanh nổi Pill & Font chữ Stories",
            "Applies Aurora Floating Pill / Compact / Icon-Only styling natively to FloatingTabBarLayout and activates custom Story typefaces & carousel typography live.",
            "Áp dụng trực tiếp giao diện Thanh nổi bo tròn (Floating Pill) lên thanh điều hướng dưới và đổi font chữ Stories theo thời gian thực.",
            "Keeps Google Photos' stock bottom navigation bar layout and default Stories typography.",
            "Giữ nguyên kiểu thanh điều hướng dưới và font chữ Stories mặc định của Google Photos.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    EXTERNAL_USB_OTG_BRIDGE(
            "external_usb_otg_bridge",
            "External SD & USB OTG gallery bridge",
            "Cầu nối thẻ nhớ SD & USB OTG",
            "Unlocks removable SD card and USB OTG storage volumes in Google Photos' local volume checks with a read-only MediaStore scan of removable drives.",
            "Mở khóa nhận diện thẻ nhớ SD & ổ USB OTG gắn ngoài trong bộ lọc ổ đĩa cục bộ của Photos, kết hợp máy quét SAF 2 pha không cần root.",
            "Uses stock Google Photos removable volume filtering (external USB OTG drives remain hidden).",
            "Dùng bộ lọc ổ đĩa mặc định của Google Photos (ổ USB OTG gắn ngoài sẽ không được lập chỉ mục tự động).",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    PRO_VIDEO_BOOST_RELIGHTING(
            "pro_video_boost_relighting",
            "Pro AI video boost, stabilization & relighting",
            "Video Boost, Chống rung & Ánh sáng AI Pro",
            "Unlocks Video Boost, Spotlight HDRNet & Kalman smoothing, Portrait Relighting high-res EPI, Sky decrypt, Best Take bypass, and cancellable video stabilization.",
            "Mở khóa luồng chỉnh sửa Pro: Video Boost, Spotlight HDRNet, làm sáng chân dung EPI độ phân giải cao, Sky và chống rung video thế hệ mới.",
            "Keeps hidden Pro editor video boost, Spotlight, and relighting pipelines at Google Photos stock defaults.",
            "Giữ các đường ống chỉnh sửa Video Boost, Spotlight và ánh sáng chân dung ở cấu hình mặc định.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    LOCAL_FACE_CLUSTERING_FILTERS(
            "local_face_clustering_filters",
            "Local face clustering & private album filters",
            "Gom nhóm khuôn mặt cục bộ & lọc album",
            "Enables on-device local face clustering, private & shared album face filtering, union cluster filters, and auto-crop face detection.",
            "Bật gom nhóm khuôn mặt trực tiếp trên máy, lọc ảnh theo khuôn mặt trong album riêng/chia sẻ và tự động nhận diện khuôn mặt khi cắt ảnh.",
            "Uses stock Google Photos cloud-gated face grouping and default album filter controls.",
            "Dùng cơ chế gom nhóm khuôn mặt phụ thuộc máy chủ và bộ lọc album mặc định của Google Photos.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    RAW_RETENTION_LOCKED_FOLDER_GUARD(
            "raw_retention_locked_folder_guard",
            "RAW retention & Locked Folder readiness",
            "Giữ file RAW/DNG & Bảo vệ Thư mục Khóa",
            "Prevents post-upload RAW/DNG deletion and skip-RAW filtering, enforces Locked Folder readiness, enables Memory slideshow controls, and protects full Trash retention.",
            "Chặn tự xóa ảnh RAW/DNG sau khi sao lưu, bật sẵn sàng Thư mục Khóa, mở cài đặt trình chiếu Kỷ niệm và giữ nguyên thời gian lưu Thùng rác.",
            "Uses stock Google Photos RAW cleanup behavior, default Locked Folder flags, and standard Trash timing.",
            "Dùng hành vi dọn file RAW, cờ Thư mục Khóa và thời hạn Thùng rác mặc định của Google Photos.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    SMART_BACKUP_GRACE_WINDOW(
            "smart_backup_grace_window",
            "Smart backup grace window",
            "Cửa sổ ân hạn sao lưu (15p–24h)",
            "Holds newly captured photos and videos in the local BackupQueue for 15m/1h/6h/24h so you can cull burst or blurry shots before cloud upload.",
            "Tạm giữ ảnh/video mới chụp trong 15p/1h/6h/24h trước khi đẩy lên Cloud để bạn lọc xóa ảnh lỗi trước.",
            "Uploads new captures immediately as soon as Google Photos schedules cloud backup.",
            "Tự động sao lưu ngay lập tức các ảnh và video mới chụp theo lịch mặc định của Google Photos.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    PRIORITY_BACKUP_JOB(
            "priority_backup_job",
            "Priority background backup",
            "Ưu tiên sao lưu chạy nền",
            "Asks Android 13 or newer to run the backup job before other background work. Uses more battery.",
            "Yêu cầu Android 13 trở lên chạy sao lưu trước các việc nền khác. Tốn pin hơn.",
            "Backup runs with the priority Google Photos chooses.",
            "Sao lưu chạy với mức ưu tiên do Google Photos chọn.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    QUICK_SHARE_PROFILES(
            "quick_share_profiles",
            "Quick share privacy & watermark profiles",
            "Hồ sơ chia sẻ nhanh (Riêng tư / Nén / Bản quyền)",
            "Applies your chosen outgoing share profile (Original, Privacy EXIF/GPS Scrub, Compact <2MB, or Copyright Author Stamp) automatically when sharing.",
            "Tự động áp dụng hồ sơ chia sẻ đã chọn (Nguyên bản, Sạch EXIF/GPS, Nén <2MB, hoặc Đóng dấu bản quyền) khi bấm Chia sẻ.",
            "Shares media using stock Google Photos intent payloads without profile transformation.",
            "Chia sẻ tệp nguyên trạng theo hành vi mặc định của Google Photos không qua hồ sơ chia sẻ nhanh.",
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    FILENAME_EXIF_DATE_GPS_RESTORER(
            "filename_exif_date_gps_restorer",
            "Filename-to-EXIF date & GPS restorer",
            "Khôi phục ngày chụp & GPS theo tên file",
            "Parses timestamps from Zalo, Messenger, Facebook, Pixel, and Screenshot filenames to restore EXIF DateTimeOriginal and fix timeline sorting.",
            "Đọc dấu thời gian từ tên ảnh tải Zalo, Messenger, Facebook, Screenshot để ghi trả EXIF ngày chụp chuẩn xác trên dòng thời gian.",
            "Leaves downloaded social-app photos with their filesystem modification dates unchanged.",
            "Giữ nguyên ngày giờ hệ thống của các ảnh tải từ ứng dụng nhắn tin mà không sửa lại EXIF.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    IMMICH_WEBDAV_NAS_BRIDGE(
            "immich_webdav_nas_bridge",
            "Immich & WebDAV NAS Bridge",
            "Cầu nối NAS Immich & WebDAV",
            "Configure Immich or WebDAV endpoint (HTTPS/private LAN) and test server connectivity without automatic media upload.",
            "Cấu hình máy chủ Immich hoặc WebDAV (HTTPS/LAN nội bộ) và kiểm tra kết nối trực tiếp, không tự động tải ảnh lên.",
            "Hide Immich and WebDAV NAS configuration and connection test tools.",
            "Ẩn công cụ cấu hình và kiểm tra kết nối máy chủ NAS Immich / WebDAV.",
            false,
            Section.SYSTEM_COEXIST,
            true
    ),
    SMART_SCREENSHOT_AUTO_EXPIRY(
            "smart_screenshot_auto_expiry",
            "Smart screenshot & receipt auto-expiry",
            "Dọn ảnh chụp màn hình & hóa đơn quá hạn",
            "Identifies Screenshots and Receipts older than 7/14/30/90 days without ever touching DCIM/Camera and moves clutter safely to System Trash.",
            "Tự lọc ảnh chụp màn hình và hóa đơn cũ quá 7/14/30/90 ngày (không đụng DCIM/Camera) để đưa an toàn vào Thùng rác hệ thống.",
            "Keeps all old screenshots and receipts indefinitely without automated expiry scans.",
            "Giữ toàn bộ ảnh chụp màn hình và hóa đơn cũ mà không quét nhắc dọn tự động.",
            false,
            Section.SYSTEM_COEXIST,
            true
    );

    public enum Section {
        CLEAN_AI("Clean, AI & Nav", "Sạch rác, AI & Điều hướng"),
        MEDIA_DCIM("Camera & Local Media", "Máy ảnh & Tệp nội bộ"),
        VIEWER_DISPLAY("Viewer, Gestures & Video", "Trình xem, Cử chỉ & Video"),
        PRIVACY_SECURITY("Privacy & Clean Share", "Riêng tư & Chia sẻ sạch"),
        SYSTEM_COEXIST("MicroG & System", "MicroG & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }
    }

    public final String id;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final String offDescEn;
    public final String offDescVi;
    public final boolean defaultEnabled;
    public final Section section;
    public final boolean liveToggle;

    private static final Map<String, PhotosPatchFeature> BY_ID;

    static {
        Map<String, PhotosPatchFeature> map = new HashMap<>();
        for (PhotosPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    PhotosPatchFeature(
            String id,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi,
            String offDescEn,
            String offDescVi,
            boolean defaultEnabled,
            Section section,
            boolean liveToggle
    ) {
        this.id = id;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.offDescEn = offDescEn;
        this.offDescVi = offDescVi;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.liveToggle = liveToggle;
    }

    public static PhotosPatchFeature fromId(String id) {
        return id != null ? BY_ID.get(id) : null;
    }

    public String getTitle() {
        return app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), titleEn, titleVi);
    }

    public String getDescription() {
        return app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), descEn, descVi);
    }

    /** Exact localized behavioral explanation when this feature is switched ON. */
    public String getWhenOnDescription() {
        return app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), descEn, descVi);
    }

    /** Exact localized behavioral explanation when this feature is switched OFF (restoring stock behavior). */
    public String getWhenOffDescription() {
        return app.zaxor.aurora.AuroraI18n.localize(PhotosSettings.getLanguage(), offDescEn, offDescVi);
    }
}
