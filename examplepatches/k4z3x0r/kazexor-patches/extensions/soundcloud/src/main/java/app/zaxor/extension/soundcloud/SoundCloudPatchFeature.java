// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudPatchFeature.java
// Java / Android API 26+ / Single-source-of-truth declarative registry for Zaxor SoundCloud features

package app.zaxor.extension.soundcloud;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Declarative registry for every patchable SoundCloud feature, synchronized 1:1 with Kotlin
 * {@code SoundCloudFeatureId} constants (enforced by {@code SoundCloudExtensionSyncTest}).
 */
public enum SoundCloudPatchFeature {

    // ---- Section 1: Playback & Audio Studio (12) ----

    SOFTWARE_EQUALIZER(
            "software_equalizer",
            "sc_software_eq",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Software EQ & Audio Studio",
            "Equalizer phần mềm & Phòng thu âm thanh",
            "10-band biquad EQ (14 presets), preamp, bass boost, Schroeder reverb, -14 LUFS loudness normalizer, stereo balance, mono downmix, stereo width & safe volume ceiling",
            "EQ 10 dải tần (14 preset), preamp, tăng bass, reverb, cân bằng -14 LUFS, cân bằng trái/phải, trộn Mono trợ năng, độ rộng stereo và giới hạn âm lượng bảo vệ tai"
    ),
    PLAYBACK_SPEED_PITCH(
            "playback_speed_pitch",
            "sc_playback_speed",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Playback speed & pitch",
            "Tốc độ phát & cao độ",
            "Adjusts Media3 playback speed (0.5x–2.0x) with optional pitch-link (Slowed/Nightcore vs Podcast) and smart skip for already-retimed titles",
            "Chỉnh tốc độ phát 0.5x–2.0x, hỗ trợ khóa cao độ hoặc gắn cao độ Slowed/Nightcore và tự bỏ qua bài đã chỉnh sẵn tốc độ"
    ),
    SLEEP_TIMER(
            "sleep_timer",
            "sc_sleep_timer",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Sleep timer in track menu",
            "Hẹn giờ tắt nhạc trong menu bài hát",
            "Bilingual circular sleep timer with saved presets, end-of-current-track mode, +5 min quick extend, and smooth 30-second audio fade-out",
            "Đồng hồ hẹn giờ xoay tròn song ngữ có lưu mốc yêu thích, chế độ dừng cuối bài hiện tại, gia hạn +5 phút và giảm dần âm lượng 30 giây cuối"
    ),
    SMOOTH_CROSSFADE(
            "smooth_crossfade",
            "sc_smooth_crossfade",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Smooth track crossfade",
            "Chuyển bài êm ái (Fade-out / Fade-in)",
            "Gently fades volume down at the end of a track and fades smoothly back in as the next track starts (configurable 2s–8s)",
            "Giảm dần âm lượng êm ái ở cuối bài hát và tăng dần khi bài kế tiếp bắt đầu (tùy chỉnh 2–8 giây)"
    ),
    PLAY_ALONG_WITH_OTHER_APPS(
            "play_along_with_other_apps",
            "sc_mix_other_apps",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Play along with other apps",
            "Phát nhạc song song ứng dụng khác",
            "Keeps SoundCloud playing alongside videos, games, or navigation while still pausing automatically for phone and VoIP calls",
            "Giữ nhạc tiếp tục phát khi xem video, chơi game hoặc mở bản đồ; vẫn tự tạm dừng khi có cuộc gọi đến"
    ),
    AUTO_PAUSE_NOISY(
            "auto_pause_noisy",
            "sc_auto_pause_noisy",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-pause on headset disconnect",
            "Tự tạm dừng khi rút tai nghe / ngắt Bluetooth",
            "Guards against sudden speaker blasts by pausing playback immediately on ACTION_AUDIO_BECOMING_NOISY events",
            "Tự động tạm dừng phát nhạc ngay khi rút tai nghe dây hoặc ngắt kết nối tai nghe Bluetooth để tránh phát bất ngờ ra loa ngoài"
    ),
    ANDROID_AUTO_HOME_QUEUE(
            "android_auto_home_queue",
            "sc_android_auto_home",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Home & Up Next in Android Auto",
            "Trang chủ & Hàng đợi trên Android Auto",
            "Populates the Android Auto Home tab from phone SDUI Home and exports the real Up Next playback queue with direct item selection",
            "Hiển thị đầy đủ trang Khám phá trên Android Auto và đồng bộ hàng đợi phát kế tiếp thật sự cho phép chọn bài trực tiếp"
    ),
    STREAM_CACHE_CONTROL(
            "stream_cache_control",
            "sc_stream_cache",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.RESTART,
            "Stream cache control (up to 20 GB)",
            "Quản lý bộ nhớ đệm nhạc (tối đa 20 GB)",
            "Configures ExoPlayer stream cache capacity (250 MB – 20 GB with 1 GiB free-space guard), safe storage fallback, auto-pruning & one-tap clear",
            "Tùy chỉnh dung lượng bộ nhớ đệm ExoPlayer 250 MB – 20 GB (luôn giữ trống >= 1 GiB), tự dọn cache cũ theo ngày và nút xóa cache an toàn"
    ),
    FIX_PLAY_NEXT_ORDER(
            "fix_play_next_order",
            "sc_fix_play_next",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Fix 'Play next' queue order",
            "Sửa lỗi thứ tự 'Phát kế tiếp'",
            "Queues consecutive 'Play next' taps in natural FIFO order right after the current track without displacing the playing slot",
            "Xếp đúng thứ tự lần lượt (FIFO) khi bấm 'Phát kế tiếp' nhiều bài liên tiếp mà không bị đảo ngược hay nhảy đè bài đang phát"
    ),
    HIDE_POPUP_COMMENTS(
            "hide_popup_comments",
            "sc_hide_popup_comments",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Hide pop-up player comments",
            "Ẩn bình luận nổi che ảnh bìa",
            "Hides timed comment pop-ups floating over the player artwork while keeping the full comments sheet intact",
            "Ẩn các bình luận tự bật đè lên ảnh bìa khi đang phát nhạc, vẫn mở đọc và viết bình luận bình thường"
    ),
    FIX_NOTIFICATION_ARTWORK(
            "fix_notification_artwork",
            "sc_fix_notif_artwork",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Fix notification cover artwork",
            "Sửa lỗi mất ảnh bìa trên thông báo",
            "Fixes Android 13+ notification and lock-screen artwork placeholder by matching the installed package imageProvider authority",
            "Sửa lỗi hiển thị ảnh trống thay vì ảnh bìa bài hát trên thông báo và màn hình khóa Android 13+"
    ),
    FIX_FOREGROUND_SERVICE(
            "fix_foreground_service",
            "sc_fix_foreground_service",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Fix Android 14+ background playback",
            "Sửa lỗi ngắt nhạc nền trên Android 14–17",
            "Detects when Android demotes MediaService out of mediaPlayback foreground state and re-pins it cleanly so background audio never drops",
            "Phát hiện khi hệ thống hạ quyền chạy nền MediaService trên Android 14+ và tự ghim lại để nhạc không bị tắt đột ngột"
    ),

    // ---- Section 2: Interface, Localization & Themes (12) ----

    VIETNAMESE_LANGUAGE(
            "vietnamese_language",
            "sc_vietnamese_labels",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Vietnamese language & UI labels",
            "Tiếng Việt toàn diện & dịch nhãn SDUI",
            "Full Vietnamese localization resources plus live translation of server-driven Home/Search section headers and system playlists",
            "Việt hóa toàn bộ giao diện ứng dụng cùng bản dịch động các tiêu đề mục Khám phá/Tìm kiếm và danh sách phát hệ thống"
    ),
    LIQUID_GLASS_TAB_BAR(
            "liquid_glass_tab_bar",
            "sc_liquid_glass",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Liquid Glass tab bar & mini-player",
            "Thanh điều hướng & mini-player Kính Lỏng",
            "Floating Liquid Glass bottom capsule and mini-player with real-time AGSL blur, refraction, RGB dispersion, and spring sliding lens",
            "Biến thanh điều hướng và mini-player thành viên nang kính lỏng trong suốt có làm mờ, khúc xạ, tán sắc RGB và thấu kính trượt"
    ),
    AMOLED_DARK_THEME(
            "amoled_dark_theme",
            "sc_amoled_dark",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "AMOLED true black dark theme",
            "Chủ đề tối AMOLED đen tuyền (#000000)",
            "Turns dark theme backgrounds, bottom bar, and mini-player footer pure black (#000000) while preserving orange accents",
            "Chuyển nền chế độ tối, thanh đáy và chân mini-player sang đen tuyền #000000 tiết kiệm pin OLED"
    ),
    MATERIAL_YOU_THEME(
            "material_you_theme",
            null,
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.PATCH_ONLY,
            "Material You dynamic theme",
            "Màu nhấn động Material You (Android 12+)",
            "Applies Android 12+ wallpaper Monet accent colors to SoundCloud buttons, links, and waveform scrubber",
            "Áp dụng màu nhấn động theo hình nền hệ thống Android 12+ cho nút bấm, liên kết và sóng nhạc"
    ),
    CUSTOM_WAVEFORM_COLOR(
            "custom_waveform_color",
            "sc_custom_waveform",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Custom waveform accent color",
            "Đổi màu sóng nhạc phát bài hát",
            "Recolors played audio waveform bars using curated accent presets or any custom #RRGGBB hex color",
            "Tùy chỉnh màu sắc thanh sóng nhạc đang phát theo bảng màu cài sẵn hoặc mã màu #RRGGBB bất kỳ"
    ),
    WHOLE_COVER_PLAYER(
            "whole_cover_player",
            "sc_whole_cover",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Whole square cover in player",
            "Hiển thị trọn vẹn ảnh bìa vuông",
            "Shows the complete rounded square artwork centered on a soft blurred backdrop instead of a cropped sliding strip",
            "Hiển thị trọn vẹn ảnh bìa vuông bo góc trên nền mờ nghệ thuật thay vì bị phóng to cắt hai bên"
    ),
    CUSTOMIZE_BOTTOM_BAR(
            "customize_bottom_bar",
            "sc_custom_bottom_bar",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Customize bottom bar & start tab",
            "Tùy chỉnh thanh đáy & tab mặc định",
            "Hide optional navigation tabs (Home, Feed, Search), preserve selected tab across rebuilds, and choose your default launch tab",
            "Ẩn/hiện các tab điều hướng tùy chọn (Khám phá, Bảng tin, Tìm kiếm), giữ tab đang mở và chọn tab khởi động mặc định"
    ),
    HIDE_FEED_REPOSTS(
            "hide_feed_reposts",
            "sc_hide_feed_reposts",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide reposts in Feed",
            "Ẩn bài đăng lại (Repost) trong Bảng tin",
            "Filters out track and playlist reposts in both legacy Feed and GraphQL Following feed so only original artist uploads appear",
            "Lọc bỏ bài đăng lại khỏi Bảng tin và tab Đang theo dõi để chỉ hiện nhạc gốc của nghệ sĩ"
    ),
    HIDE_CAST_ICON(
            "hide_cast_icon",
            "sc_hide_cast_icon",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide Cast button",
            "Ẩn biểu tượng Truyền phát (Cast)",
            "Hides the Cast button in toolbar menus and standalone media route button views to prevent accidental taps",
            "Ẩn nút Cast truyền phát trên thanh công cụ và giao diện phát nhạc để tránh bấm nhầm"
    ),
    HIDE_MESSAGE_ICON(
            "hide_message_icon",
            "sc_hide_message_icon",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide Message / Inbox icon",
            "Ẩn biểu tượng Tin nhắn / Hộp thư",
            "Hides the top toolbar Inbox icon and direct-message buttons on artist profiles for a cleaner listening interface",
            "Ẩn biểu tượng hộp thư ở thanh tiêu đề và nút nhắn tin trên trang hồ sơ nghệ sĩ để giao diện gọn gàng hơn"
    ),
    PERFORMANCE_SMOOTH_UI(
            "performance_smooth_ui",
            "sc_smooth_ui",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "120Hz Smooth UI & Top Fans",
            "Tối ưu mượt 120Hz & BXH Top Fans",
            "Fixes Likes scroll jank, smooths player sheet collapse, stops idle 120fps ring/marquee/spinner redraws, polishes Read More links, and restores Top Fans",
            "Sửa giật lag cuộn Bài đã thích, vuốt đóng player mượt hơn, tắt vẽ thừa 120fps, làm gọn nút Xem thêm và khôi phục BXH Top Fans"
    ),
    HIDE_IMPORT_BANNER(
            "hide_import_banner",
            "sc_hide_import_banner",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide library import banner",
            "Ẩn banner chuyển thư viện nhạc",
            "Hides the recurring third-party 'Transfer your gems' library import prompt banner inside Library",
            "Ẩn banner mời chuyển thư viện nhạc từ ứng dụng khác hay lặp lại trong mục Thư viện"
    ),

    // ---- Section 3: Widgets, Stats, Privacy & System (8) ----

    WIDGET_HEART_TINT(
            "widget_heart_tint",
            "sc_widget_heart_tint",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Dynamic cover-tinted widget heart",
            "Nút tim Widget đổi màu theo ảnh bìa",
            "Extracts a contrast-fitted accent color from the playing track's album cover to dynamically tint the home screen player widget heart",
            "Trích xuất màu chủ đạo cân bằng độ tương phản từ ảnh bìa bài hát để nhuộm màu nút tim trên Widget màn hình chính"
    ),
    LISTENING_STATS(
            "listening_stats",
            "sc_listening_stats",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Local listening statistics",
            "Thống kê nghe nhạc riêng tư trên máy",
            "Counts tracks played, listening duration, and recent top plays 100% locally on your device with zero external uploads",
            "Ghi nhận số lượt phát, tổng thời lượng nghe và top bài nghe gần đây hoàn toàn cục bộ trên máy, không gửi ra ngoài"
    ),
    CLEAN_TRACKING_URLS(
            "clean_tracking_urls",
            "sc_clean_tracking_urls",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Clean shared tracking URLs",
            "Xóa tham số theo dõi khi chia sẻ link",
            "Strips si, utm_*, ref, fbclid, and gclid tracking parameters from copied or shared SoundCloud links",
            "Tự động cắt sạch tham số si, utm_*, ref, fbclid khỏi liên kết SoundCloud khi sao chép hoặc chia sẻ"
    ),
    DISABLE_SCREENSHOT_SHARE(
            "disable_screenshot_share",
            "sc_disable_screenshot_share",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Disable screenshot share sheet",
            "Tắt bảng chia sẻ sau khi chụp màn hình",
            "Disables Android 14+ screenshot detection callbacks and the pop-up 'Share screenshot' overlay",
            "Tắt phát hiện chụp màn hình Android 14+ và bảng 'Chia sẻ ảnh chụp màn hình' phiền phức"
    ),
    BATTERY_OPTIMIZATION(
            "battery_optimization",
            "sc_battery_opt",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Battery optimization (polling & Wi-Fi lock)",
            "Tiết kiệm pin (giãn kiểm tra & khóa Wi-Fi)",
            "Extends background inbox polling from 30s to configurable 60s–300s and releases unnecessary ExoPlayer Wi-Fi wake lock during cached playback",
            "Giãn chu kỳ kiểm tra hộp thư nền từ 30s lên 60s–300s và nhả khóa Wi-Fi không cần thiết khi phát nhạc đệm để tiết kiệm pin"
    ),
    SCREEN_COMFORT(
            "screen_comfort",
            "sc_keep_screen_awake",
            false,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Keep screen awake & Night dimmer",
            "Giữ màn hình sáng & Giảm sáng ban đêm",
            "Keeps the display awake (FLAG_KEEP_SCREEN_ON) and offers an optional ultra-low night brightness override for dark-room listening",
            "Giữ màn hình không tự tắt và hỗ trợ hạ độ sáng cực thấp cho chế độ nghe nhạc phòng tối"
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            null,
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.PATCH_ONLY,
            "Custom app name",
            "Đổi tên ứng dụng",
            "Changes the launcher icon display label without changing package ID",
            "Thay đổi tên hiển thị của ứng dụng trên màn hình chính"
    ),
    LOWER_MIN_SDK(
            "lower_min_sdk",
            null,
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.PATCH_ONLY,
            "Lower minimum Android version",
            "Hạ phiên bản Android tối thiểu",
            "Lowers minSdkVersion in AndroidManifest.xml so newer SoundCloud builds can install on older Android devices",
            "Hạ minSdkVersion trong Manifest để cài SoundCloud bản mới trên máy Android đời cũ hơn"
    ),
    SOUNDCLOUD_GO(
            "soundcloud_go",
            "sc_soundcloud_go",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "SoundCloud Go+ & Ad/Upsell Controls",
            "Điều khiển Go+, Chặn quảng cáo & Ẩn chào bán",
            "Local Go+ plan and /configuration flags (offline_sync, no_audio_ads, hq_audio), hides Go upsell & plan conversion screens, and disables client ad requests & placements (server still governs streams/downloads)",
            "Điều khiển gói Go+ cục bộ và công tắc /configuration (offline_sync, no_audio_ads, hq_audio), ẩn màn hình chào bán Go & chuyển đổi gói, tắt yêu cầu & vị trí quảng cáo (máy chủ vẫn quyết định luồng phát/tải)"
    ),
    REMOVE_PLAY_SERVICES_DIALOG(
            "remove_play_services_dialog",
            "sc_remove_gms_dialog",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Hide Play Services missing dialog",
            "Ẩn hộp thoại thiếu Google Play Services",
            "Suppresses Google Play Services availability error dialogs and notifications on Huawei and de-Googled devices",
            "Ẩn hộp thoại và thông báo lỗi thiếu Google Play Services trên máy Huawei hoặc máy không cài dịch vụ Google"
    ),
    AUTO_SKIP_PREVIEWS(
            "auto_skip_previews",
            "sc_auto_skip_previews",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-skip 30s preview tracks",
            "Tự nhảy qua bài nghe thử 30 giây",
            "Automatically skips 30-second snipped Go+ preview tracks in playlists and stations",
            "Tự động chuyển sang bài kế tiếp khi gặp bài Go+ chỉ cho nghe thử 30 giây"
    ),
    AB_LOOP(
            "ab_loop",
            "sc_ab_loop",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "A-B Loop",
            "Lặp đoạn A-B",
            "Repeats a selected A-to-B segment on the current track from the Zaxor panel",
            "Lặp lại liên tục đoạn A đến B đã đánh dấu trên bài đang phát"
    ),
    SILENCE_SKIPPER(
            "silence_skipper",
            "sc_silence_skipper",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Skip extended silence",
            "Bỏ qua khoảng lặng dài",
            "Trims extended silent intro/outro gaps in Media3 audio output",
            "Tự bỏ qua các đoạn im lặng kéo dài ở đầu hoặc cuối bài hát/podcast"
    ),
    HIDE_FEED_PROMOTED(
            "hide_feed_promoted",
            "sc_hide_feed_promoted",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide promoted items in Feed",
            "Ẩn bài & playlist tài trợ trong Feed",
            "Filters promoted tracks and sponsored playlists out of Feed and Following",
            "Lọc sạch bài hát và playlist được tài trợ (Promoted) khỏi Bảng tin và Đang theo dõi"
    ),
    SHAKE_CONTROLS(
            "shake_controls",
            "sc_shake_controls",
            false,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Shake to skip / play-pause",
            "Lắc máy để chuyển bài / phát-tạm dừng",
            "Uses the accelerometer while active to skip tracks or toggle play/pause with configurable sensitivity",
            "Lắc nhẹ điện thoại để chuyển bài hoặc phát/tạm dừng với độ nhạy tùy chỉnh"
    ),
    DISABLE_TELEMETRY(
            "disable_telemetry",
            "sc_disable_telemetry",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Smart telemetry blocker",
            "Chặn Telemetry thông minh (giữ Lịch sử nghe)",
            "Drops UI, screen, ad, error & performance analytics while keeping PlaybackSessionEvent intact so Play History and Top Fans still work",
            "Chặn thu thập dữ liệu UI, quảng cáo, lỗi & hiệu năng nhưng vẫn giữ PlaybackSessionEvent để không mất Lịch sử nghe và BXH Top Fans"
    ),
    DISABLE_CONSENT_POPUP(
            "disable_consent_popup",
            "sc_disable_consent",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.RESTART,
            "Disable OneTrust consent popup",
            "Tắt popup đồng ý cookie OneTrust",
            "Routes SoundCloud to its built-in NoopPrivacyConsentController and collapses the OneTrust consent banner layout",
            "Dùng bộ điều khiển đồng ý rỗng có sẵn của SoundCloud và ẩn hoàn toàn banner cookie OneTrust"
    ),
    REMOVE_PHONE_PERMISSION(
            "remove_phone_permission",
            null,
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.PATCH_ONLY,
            "Remove Phone State permission",
            "Gỡ quyền đọc trạng thái điện thoại",
            "Strips unnecessary READ_PHONE_STATE permission from AndroidManifest.xml (Android audio focus already pauses playback during calls)",
            "Gỡ quyền READ_PHONE_STATE dư thừa khỏi Manifest vì Android AudioFocus đã tự tạm dừng nhạc khi có cuộc gọi"
    ),
    BLOCK_IN_APP_PROMOS(
            "block_in_app_promos",
            "sc_block_in_app_promos",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Block MoEngage promos & upsell banners",
            "Chặn popup khuyến mãi MoEngage & banner chào bán",
            "Blocks startup MoEngage marketing popups/nudges, Library upgrade buttons, and Home SDUI upsell/ad banner placeholders",
            "Chặn popup tiếp thị MoEngage lúc mở app, nút Nâng cấp trong Thư viện và các khung banner quảng cáo/chào bán trên Home"
    ),
    HIDE_DUPLICATE_RECOMMENDATIONS(
            "hide_duplicate_recommendations",
            "sc_hide_duplicate_recs",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide duplicate recommendations",
            "Lọc bài hát trùng trong gợi ý Home",
            "Deduplicates repeated or re-uploaded tracks across Home SDUI carousels, galleries, and Search/Home sections",
            "Tự động lọc bỏ các bài hát trùng lặp hoặc đăng lại nhiều lần trong các mục gợi ý Home và Tìm kiếm"
    ),
    SYNCED_LYRICS(
            "synced_lyrics",
            "sc_synced_lyrics",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Synced Lyrics (LRCLIB) & real track metadata",
            "Lời bài hát đồng bộ (LRCLIB) & tên bài thật",
            "Fetches synced LRC and plain lyrics from open LRCLIB with live line highlight, tap-to-seek, and real track titles for Listening Stats",
            "Tìm và hiển thị lời bài hát đồng bộ từ LRCLIB, tô sáng theo nhịp, chạm dòng để tua và cập nhật tên bài thật cho Thống kê nghe"
    ),
    PLAY_MODE_NOTIFICATION(
            "play_mode_notification",
            "sc_play_mode_notif",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Notification pacing & Play Mode control",
            "Ổn định thông báo & Chế độ phát (Lặp/Trộn)",
            "Paces media notification updates under Android's 5/sec drop cap when skipping fast and adds 5-mode Repeat/Shuffle cycling",
            "Điều tiết tốc độ cập nhật thông báo dưới ngưỡng 5 lần/giây của Android để không đơ tên bài khi bấm qua bài nhanh, kèm chuyển 5 chế độ Lặp/Trộn"
    ),
    QUEUE_SWIPE_ACTIONS(
            "queue_swipe_actions",
            "sc_queue_swipe",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Swipe left in Up Next to Play Next",
            "Vuốt trái trong Hàng đợi để Phát kế tiếp",
            "Adds a left-swipe gesture on Up Next queue rows to queue that track next while preserving stock right-swipe remove",
            "Vuốt sang trái trên bất kỳ bài nào trong danh sách Hàng đợi để đưa lên Phát kế tiếp (vẫn giữ vuốt phải xóa gốc)"
    ),
    FIX_LIKES_WIDGET(
            "fix_likes_widget",
            "sc_fix_likes_widget",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Fix 'Your likes' widget covers",
            "Sửa lỗi ảnh bìa Widget Bài đã thích",
            "Guards BitmapFactory decoding in the 'Your likes' home widget against corrupt/null cached files so the widget never renders an error",
            "Chống lỗi ảnh null/hỏng trong Widget 'Bài đã thích' để không bị hiện ô lỗi hoặc trắng ảnh bìa ngoài màn hình chính"
    ),
    LEGACY_EDGE_TO_EDGE_FIX(
            "legacy_edge_to_edge_fix",
            "sc_legacy_edge_to_edge",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Fix Android 8–10 edge-to-edge overlap",
            "Sửa lỗi tràn thanh điều hướng Android 8–10",
            "Prevents SoundCloud from forcing broken legacy edge-to-edge flags on API < 30 devices (automatic no-op on Android 11+)",
            "Ngăn SoundCloud ép tràn viền gây đè thanh trạng thái/điều hướng trên Android 8–10 (tự bỏ qua trên Android 11+)"
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name",
            null,
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.PATCH_ONLY,
            "Change package name (side-by-side install)",
            "Đổi Package Name (cài song song bản gốc)",
            "Renames the package ID, internal receiver permission, and provider authorities so modded SoundCloud installs alongside stock SoundCloud",
            "Đổi mã gói, quyền receiver nội bộ và provider authorities để cài song song SoundCloud X0R với SoundCloud gốc"
    ),
    STOP_IDLE_DISCOVER_ANIMATIONS(
            "stop_idle_discover_animations",
            null,
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.PATCH_ONLY,
            "Stop idle Discover animations",
            "Tắt hoạt ảnh chạy ngầm tab Khám phá (tiết kiệm pin)",
            "Stops the infinite 'Tap to preview' pulsing redraw loop and hidden loading spinners on Discover cards to save GPU and battery",
            "Ngắt vòng lặp vẽ lại vô tận của biểu tượng loa và vòng xoay ẩn trên thẻ Khám phá giúp giảm nóng máy và tiết kiệm pin"
    ),
    SEARCH_LIKES_BY_LYRICS(
            "search_likes_by_lyrics",
            "sc_search_likes_by_lyrics",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Search Liked Tracks by Lyrics",
            "Tìm bài đã thích theo lời bài hát",
            "Extends 'Your likes' search SQL to match locally cached LRCLIB lyrics so you can find liked songs from any memorized line",
            "Mở rộng thanh tìm kiếm trong 'Bài đã thích' để tìm bài theo câu hát đã lưu từ LRCLIB trên máy"
    ),
    SQUARE_PLAYER_WIDGET(
            "square_player_widget",
            "sc_square_player_widget",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Compact 2×2 square player widget",
            "Widget trình phát vuông 2×2 ngoài màn hình chính",
            "Adds a compact 2×2 dark square home-screen player widget synced live with track cover, title, artist, and transport controls",
            "Thêm widget phát nhạc vuông 2×2 gọn gàng ngoài màn hình chính đồng bộ trực tiếp ảnh bìa, tên bài và nút điều khiển"
    ),
    MULTI_ACCOUNT_SWITCHER(
            "multi_account_switcher",
            "sc_multi_account_switcher",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Multi-account switcher & sign-in fix",
            "Chuyển nhiều tài khoản & sửa lỗi đăng nhập ẩn",
            "Fixes Android's hidden-account sign-in refusal and adds a quick multi-account switcher inside SoundCloud X0R",
            "Sửa lỗi Android từ chối đăng nhập do tài khoản ẩn cũ và cho phép lưu/chuyển nhanh nhiều tài khoản SoundCloud trong X0R"
    ),
    CURATED_THEME_PALETTE(
            "curated_theme_palette",
            null,
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.PATCH_ONLY,
            "Curated dark theme palettes",
            "Bộ bảng màu tối chọn lọc (Catppuccin · Nord · Dracula · Tokyo Night)",
            "Applies curated dark surface and accent palettes (Catppuccin Mocha, Nord, Dracula, Tokyo Night, Midnight Ocean) at patch time",
            "Áp dụng bộ bảng màu tối cao cấp (Catppuccin Mocha, Nord, Dracula, Tokyo Night, Midnight Ocean) khi đóng gói bản vá"
    ),
    STREAMING_QUALITY_INFO(
            "streaming_quality_info",
            "sc_streaming_quality_info",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Streaming quality & Go+ info badge",
            "Thẻ thông tin chất lượng phát & DSP",
            "Shows a clear bilingual status badge inside Streaming Quality settings summarizing local Go+ HQ toggle, server delivery, and active DSP",
            "Hiển thị thẻ thông tin song ngữ trong mục Chất lượng phát giúp nắm rõ trạng thái Go+ HQ cục bộ và bộ xử lý DSP đang chạy"
    ),
    MIX_RESUME_POSITION(
            "mix_resume_position",
            "sc_mix_resume_position",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Resume long mixes & podcasts",
            "Nhớ vị trí phát DJ mix & podcast dài",
            "Automatically remembers playback position on long DJ sets and podcasts (>= 15 min) locally on-device and resumes right where you left off",
            "Tự động lưu mốc phát của các bản DJ mix, live set và podcast dài (>= 15 phút) hoàn toàn cục bộ và phát tiếp đúng vị trí cũ"
    ),
    OUTPUT_DEVICE_AUDIO_PROFILE(
            "output_device_audio_profile",
            "sc_output_device_eq",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-switch EQ per audio output",
            "Tự đổi preset EQ theo thiết bị đầu ra",
            "Detects Bluetooth, Wired/USB-C DAC, and Phone Speaker route changes via Android AudioDeviceCallback and switches your 10-band EQ preset automatically",
            "Tự nhận diện khi chuyển giữa Bluetooth, Tai nghe dây/USB-C DAC và Loa ngoài để tự áp dụng preset EQ 10 dải tần riêng"
    ),
    PLAYER_QUICK_DOCK(
            "player_quick_dock",
            "sc_player_quick_dock",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "In-player X0R Quick Studio Dock",
            "Nút nổi Phòng thu nhanh X0R trong trình phát",
            "Adds a compact X0R quick-action pill inside the full-screen player for 1-tap Speed, EQ Preset, A-B Loop, Sleep Timer, Lyrics & Play Mode",
            "Thêm nút nổi X0R gọn gàng ngay trong màn hình phát nhạc để chỉnh nhanh Tốc độ, EQ, Lặp A-B, Hẹn giờ, Lời bài hát và Chế độ phát"
    ),
    ARTWORK_DOUBLE_TAP_SEEK(
            "artwork_double_tap_seek",
            "sc_artwork_double_tap_seek",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Double-tap artwork to seek",
            "Chạm đúp hai bên ảnh bìa để tua nhanh",
            "Double-tap the left or right side of full-screen player artwork to seek backward/forward by 10s, 15s, or 30s with a subtle HUD badge",
            "Chạm đúp nửa trái/phải ảnh bìa trong trình phát để tua lùi/tiến 10s, 15s hoặc 30s kèm hiệu ứng hiển thị mượt mà"
    ),
    APP_LOCK(
            "app_lock",
            "sc_app_lock",
            false,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Biometric & PIN app lock",
            "Khóa ứng dụng bằng Sinh trắc học / PIN",
            "Protects SoundCloud behind Android BiometricPrompt (fingerprint, face, or device PIN) with configurable lock timeout (100% non-root)",
            "Bảo vệ SoundCloud bằng vân tay, khuôn mặt hoặc mã PIN thiết bị qua Android BiometricPrompt với thời gian tự khóa tùy chỉnh (100% không cần Root)"
    ),
    EAR_HEALTH_GUARD(
            "ear_health_guard",
            "sc_ear_health_guard",
            false,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Ear Health & Safe Listening Guard",
            "Bảo vệ thính giác & Cảnh báo âm lượng cao",
            "Monitors continuous high-volume (>= 80%) headphone/Bluetooth playback and alerts or gently lowers volume (-15%) after your configured safe limit",
            "Theo dõi thời gian đeo tai nghe ở mức âm lượng cao (>= 80%), tự động nhắc nhở hoặc giảm nhẹ âm lượng (-15%) sau ngưỡng an toàn"
    ),
    HD_COVER_ART_SAVER(
            "hd_cover_art_saver",
            "sc_hd_cover_art_saver",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "HD Cover Art Viewer & Saver",
            "Xem & Lưu ảnh bìa bài hát HD",
            "Preview and save high-resolution track cover artwork directly to Pictures/SoundCloud X0R via zero-permission Android MediaStore",
            "Xem phóng to và lưu ảnh bìa bài hát độ phân giải cao trực tiếp vào Pictures/SoundCloud X0R qua MediaStore không cần quyền lưu trữ"
    ),
    TRACK_BOOKMARKS(
            "track_bookmarks",
            "sc_track_bookmarks",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Multi-timestamp track bookmarks",
            "Đánh dấu nhiều mốc thời gian trong bài / DJ mix",
            "Save up to 64 labeled timestamp checkpoints inside long DJ mixes, live sets, and podcasts and jump back in 1 tap from Quick Studio",
            "Lưu tối đa 64 mốc thời gian có nhãn trong DJ mix, live set hoặc podcast dài và nhảy tới ngay bằng 1 chạm trong Phòng thu nhanh"
    ),
    TRASH_BIN(
            "trash_bin",
            "sc_trash_bin",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Trash Bin (Auto-skip tracks & artists)",
            "Thùng rác (Tự bỏ qua bài & nghệ sĩ bị chặn)",
            "Local track and artist blocklist that automatically skips unwanted tracks with 5-skip loop-breaker protection and 1-tap Skip & Trash",
            "Danh sách chặn bài hát và nghệ sĩ cục bộ tự động bỏ qua bài không thích với bảo vệ chống lặp 5 lần và nút Bỏ qua & Chặn 1 chạm"
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "sc_double_back_exit",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Double-back to exit SoundCloud",
            "Nhấn Quay lại 2 lần để thoát SoundCloud",
            "Prevents accidental exits by requiring two Back presses within 2 seconds on the root home screen while preserving in-app back navigation and Android 13+ Predictive Back",
            "Chống bấm nhầm thoát ứng dụng bằng cách yêu cầu nhấn Quay lại 2 lần trong 2 giây tại màn hình chính mà vẫn giữ nút quay lại trong app và Predictive Back Android 13+"
    ),
    VOLUME_KEY_TRACK_SKIP(
            "volume_key_track_skip",
            "sc_volume_key_track_skip",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Long-press volume keys to skip tracks",
            "Nhấn giữ phím âm lượng để chuyển bài",
            "Long-press Volume Up for Next Track or Volume Down for Previous Track while SoundCloud is open; short taps adjust volume normally",
            "Nhấn giữ Tăng âm lượng để chuyển bài tiếp theo hoặc Giảm âm lượng để lùi bài trước khi đang mở SoundCloud; bấm nhanh vẫn chỉnh âm lượng bình thường"
    ),
    ARTIST_TRACK_BLOCKLIST(
            "artist_track_blocklist",
            "sc_artist_track_blocklist",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Song & Artist Blocklist (Auto-Skip)",
            "Danh sách chặn Bài hát & Nghệ sĩ (Tự bỏ qua)",
            "Maintains an on-device blocklist of disliked songs and artists that are automatically skipped when played, protected by a 5-skip loop guard",
            "Lưu danh sách bài hát và nghệ sĩ không thích ngay trên máy để tự động bỏ qua khi phát trúng, kèm chống lặp vô hạn sau 5 lần bỏ qua liên tiếp"
    ),
    DISPLAY_STUDIO(
            "display_studio",
            "sc_display_studio",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Display Studio (120Hz · Orientation · Warm Tint)",
            "Phòng thu hiển thị (120Hz · Khóa xoay · Lọc ánh sáng xanh)",
            "Controls 60/90/120Hz display refresh rate, portrait/landscape lock, warm blue-light tint overlay, and dusk-to-dawn night schedule",
            "Tùy chỉnh tần số quét 60/90/120Hz, khóa hướng xoay màn hình, bộ lọc ánh sáng xanh dịu mắt và lịch ban đêm tự động 21h–6h"
    ),
    CRASH_LOG_DIAGNOSTICS(
            "crash_log_diagnostics",
            "sc_crash_log_diagnostics",
            true,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Crash log & exit diagnostics",
            "Nhật ký sự cố & chẩn đoán thoát ứng dụng",
            "Persists PII-safe uncaught crash traces to a rolling 256 KB fsync log and includes Android 11+ process exit reasons (ANR, native crash, OOM) in X0R diagnostics",
            "Lưu tự động dấu vết sự cố đã lọc thông tin riêng tư vào tệp xoay vòng 256 KB có fsync và hiển thị lý do thoát tiến trình Android 11+ (ANR, crash native, OOM)"
    ),
    FOCUS_POMODORO_TIMER(
            "focus_pomodoro_timer",
            "sc_focus_pomodoro",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Focus Pomodoro listening timer",
            "Đồng hồ Pomodoro tập trung nghe nhạc",
            "Offline work/study Pomodoro timer (25/5, 50/10, 15/3) that cycles focus and break blocks, pauses music on break, and counts completed sessions",
            "Đồng hồ Pomodoro học tập/làm việc ngoại tuyến (25/5, 50/10, 15/3) tự luân phiên phiên tập trung và nghỉ ngắn, tạm dừng nhạc khi tới giờ nghỉ và đếm chuỗi hoàn thành"
    ),
    FILTER_HOME_SECTIONS(
            "filter_home_sections",
            "sc_filter_home_sections",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Filter home sections",
            "Lọc các kệ đề xuất trên Trang chủ",
            "Hides promotional, upsell, buzzing, trending, and noisy algorithmic carousels on the SoundCloud Home feed while keeping your personal shelves",
            "Ẩn các kệ quảng bá, gói trả phí, xu hướng ồn ào và đề xuất thuật toán trên Trang chủ SoundCloud mà vẫn giữ các mục cá nhân"
    ),
    HIDE_UPLOAD_AND_BELL_ICONS(
            "hide_upload_and_bell_icons",
            "sc_hide_upload_bell",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide Upload & Notification Bell icons",
            "Ẩn nút Tải lên & Chuông thông báo",
            "Hides the Upload and Notification Bell icons from the SoundCloud top navigation bar for a cleaner header",
            "Ẩn biểu tượng Tải nhạc lên và Chuông thông báo trên thanh tiêu đề SoundCloud để giao diện gọn gàng hơn"
    ),

    // ---- Wave V Original Non-Root Innovations (5) ----

    SC_SLEEP_TIMER_FADEOUT(
            "sc_sleep_timer_fadeout",
            "sc_wavev_sleep_fadeout",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Sleep timer smooth cosine fade-out",
            "Giảm âm lượng đường cong Cosine khi hẹn giờ ngủ",
            "Smooths sleep timer endings with a raised-cosine gain curve so music fades naturally instead of cutting abruptly",
            "Hạ âm lượng mượt theo đường cong Cosine ở cuối đồng hồ hẹn giờ tắt nhạc để tránh dừng đột ngột gây giật mình"
    ),
    SC_METERED_ARTWORK_GUARD(
            "sc_metered_artwork_guard",
            "sc_wavev_metered_artwork",
            false,
            Section.WIDGETS_PRIVACY_SYSTEM,
            ToggleMode.LIVE,
            "Metered cellular artwork & waveform guard",
            "Tiết kiệm dữ liệu ảnh bìa & sóng nhạc trên 4G/5G",
            "Downscales high-res cover artwork requests and suppresses heavy waveform prefetches on metered cellular data",
            "Tự hạ độ phân giải ảnh bìa lớn và giảm tải trước sóng nhạc khi dùng mạng di động 4G/5G giới hạn dung lượng"
    ),
    SC_LOCAL_QUEUE_SNAPSHOT(
            "sc_local_queue_snapshot",
            "sc_wavev_queue_snapshot",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Local queue & track metadata JSON exporter",
            "Xuất & lưu hàng đợi phát nhạc ra JSON cục bộ",
            "Captures your active queue and track metadata into a portable offline UTF-8 JSON snapshot with zero uploads",
            "Lưu nhanh danh sách hàng đợi đang phát và thông tin bài hát ra định dạng JSON hoàn toàn cục bộ trên máy"
    ),
    SC_HIGH_CONTRAST_WAVEFORM(
            "sc_high_contrast_waveform",
            "sc_wavev_hc_waveform",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "High-contrast accessibility waveform palette",
            "Bảng màu sóng nhạc tương phản cao trợ năng (WCAG AAA)",
            "Applies an Okabe-Ito color-blind safe high-contrast waveform palette and restores original colors cleanly when OFF",
            "Áp dụng bảng màu sóng nhạc tương phản cao Okabe-Ito thân thiện người mù màu và khôi phục màu gốc khi tắt"
    ),
    SC_BT_AUTO_RESUME_GUARD(
            "sc_bt_auto_resume_guard",
            "sc_wavev_bt_auto_resume",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Bluetooth reconnect auto-play suppression guard",
            "Chặn tự phát nhạc khi kết nối lại Bluetooth/xe hơi",
            "Suppresses accidental Bluetooth A2DP/BLE reconnect auto-play blasts when playback was paused before connecting",
            "Ngăn tai nghe Bluetooth hoặc đầu giải trí ô tô tự động bấm phát nhạc ngoài ý muốn ngay khi vừa kết nối lại"
    );

    public enum Section {
        PLAYBACK_AUDIO("Playback & Audio Studio", "Phát nhạc & Phòng thu âm thanh"),
        INTERFACE_THEMES("Interface, Glass & Themes", "Giao diện, Kính lỏng & Chủ đề"),
        WIDGETS_PRIVACY_SYSTEM("Widgets, Stats, Privacy & System", "Widget, Thống kê, Riêng tư & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }
    }

    public enum ToggleMode {
        LIVE,
        RESTART,
        PATCH_ONLY
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final ToggleMode toggleMode;
    public final String titleEn;
    public final String titleVi;
    public final String summaryEn;
    public final String summaryVi;

    SoundCloudPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            ToggleMode toggleMode,
            String titleEn,
            String titleVi,
            String summaryEn,
            String summaryVi
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.toggleMode = toggleMode;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.summaryEn = summaryEn;
        this.summaryVi = summaryVi;
    }

    private static final Map<String, SoundCloudPatchFeature> BY_ID;

    static {
        Map<String, SoundCloudPatchFeature> map = new HashMap<>();
        for (SoundCloudPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    public static SoundCloudPatchFeature byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }
}
