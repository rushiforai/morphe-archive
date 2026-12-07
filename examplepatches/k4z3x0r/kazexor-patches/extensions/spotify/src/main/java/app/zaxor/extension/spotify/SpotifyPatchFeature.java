// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyPatchFeature.java
// Java / Android API 26+ / Single-source-of-truth declarative registry for all 43 Spotify X0R features

package app.zaxor.extension.spotify;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Declarative registry for every toggleable Spotify X0R feature, synchronized 1:1 with Kotlin
 * {@code SpotifyFeatureId} constants (enforced statically by {@code SpotifyExtensionSyncTest}).
 */
public enum SpotifyPatchFeature {

    // ---- Section 1: Playback, Queue & Audio Studio (15) ----

    SHUFFLE_PLUS(
            "shuffle_plus",
            "sp_shuffle_plus",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Shuffle+ (True random shuffle)",
            "Shuffle+ (Xáo trộn ngẫu nhiên thật)",
            "Long-press or tap Now Playing's shuffle button to play playlists, albums, or Liked Songs in cryptographic Fisher-Yates order with recently-played cooldown",
            "Nhấn giữ hoặc chạm nút xáo trộn để phát danh sách phát, album hoặc Bài hát đã thích theo thuật toán ngẫu nhiên thật Fisher-Yates kèm đẩy bài vừa nghe xuống cuối"
    ),
    SHUFFLE_FROM_CAR_CONTROLS(
            "shuffle_from_car_controls",
            "sp_shuffle_car_cmd",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Shuffle+ from car & external controls",
            "Shuffle+ từ xe hơi và nút điều khiển ngoài",
            "Routes shuffle commands from Android Auto, Bluetooth, or external controls through Shuffle+ when enabled",
            "Định tuyến lệnh bật xáo trộn từ Android Auto, tai nghe Bluetooth hoặc màn hình xe hơi sang Shuffle+"
    ),
    DISABLE_SMART_SHUFFLE_DEFAULT(
            "disable_smart_shuffle_default",
            "sp_disable_smart_shuffle",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.RESTART,
            "Disable Smart Shuffle default",
            "Tắt mặc định Xáo trộn thông minh",
            "Stops Smart Shuffle from enabling automatically as the default mode on playlists and Liked Songs",
            "Ngăn chế độ Xáo trộn thông minh tự bật mặc định trên danh sách phát và Bài hát đã thích để giữ hàng đợi sạch"
    ),
    AUTO_SKIP_EXPLICIT(
            "auto_skip_explicit",
            "sp_auto_skip_explicit",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-skip explicit tracks",
            "Tự bỏ qua bài hát gắn nhãn Nhạy cảm",
            "Automatically skips tracks tagged Explicit via Spotify's player bridge (respects account playback rules)",
            "Tự động bỏ qua bài hát gắn nhãn nội dung nhạy cảm qua cầu nối phát nhạc (phù hợp gia đình và nơi công cộng)"
    ),
    AUTO_SKIP_VIDEO(
            "auto_skip_video",
            "sp_auto_skip_video",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-skip music videos",
            "Tự bỏ qua video ca nhạc",
            "Automatically skips non-ad music video items for uninterrupted audio-only listening sessions",
            "Tự động bỏ qua mục video ca nhạc để giữ trải nghiệm nghe âm thanh thuần túy không bị gián đoạn"
    ),
    TRASH_BIN(
            "trash_bin",
            "sp_trash_bin",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Trash Bin (Auto-skip songs & artists)",
            "Thùng rác (Tự bỏ qua bài hát và nghệ sĩ)",
            "Local blocklist that skips trashed songs and artists immediately when played, with Spicetify Desktop JSON import/export",
            "Danh sách chặn cục bộ tự động bỏ qua bài hát hoặc nghệ sĩ không thích khi phát, hỗ trợ nhập/xuất JSON tương thích Spicetify máy tính"
    ),
    KEEP_REPEAT_ONE(
            "keep_repeat_one",
            "sp_keep_repeat_one",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Keep Repeat One across track changes",
            "Giữ chế độ Lặp 1 bài khi chuyển bài",
            "Re-applies Repeat One automatically if you skip manually while Repeat One is active",
            "Tự động giữ lại chế độ Lặp 1 bài ngay cả khi bạn bấm chuyển sang bài hát khác thủ công"
    ),
    RANDOM_SONG_PICKER(
            "random_song_picker",
            "sp_random_song",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Play a random song from Library",
            "Phát ngẫu nhiên 1 bài từ Thư viện",
            "One-tap action in Quick Tools to pick and play a truly random song from your Liked Songs or Library playlists",
            "Nút bấm nhanh chọn và phát một bài hát hoàn toàn ngẫu nhiên từ Bài hát đã thích hoặc danh sách phát trong Thư viện"
    ),
    SLEEP_TIMER_STUDIO(
            "sleep_timer_studio",
            "sp_sleep_timer",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Sleep timer dial & fade-out",
            "Đồng hồ hẹn giờ tắt nhạc và giảm dần",
            "Interactive circular sleep timer (5–180 min) with saved presets, end-of-current-track mode, +5 min extend, and smooth 30s fade-out",
            "Đồng hồ xoay tròn hẹn giờ ngủ 5–180 phút có mốc yêu thích, dừng ở cuối bài hiện tại, gia hạn +5 phút và giảm dần âm lượng 30 giây cuối"
    ),
    AB_LOOP(
            "ab_loop",
            "sp_ab_loop",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "A-B section loop",
            "Lặp đoạn A-B trong bài hát",
            "Loop between custom A and B timestamps inside any track for music practice or language study",
            "Lặp lại liên tục giữa hai mốc thời gian A và B trong bài hát để luyện nhạc, học ngoại ngữ hoặc chép lời"
    ),
    AUDIO_STUDIO_DSP(
            "audio_studio_dsp",
            "sp_audio_studio",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Audio Studio DSP (EQ, Bass & Loudness)",
            "Phòng thu âm thanh DSP (EQ, Bass và Khuếch đại)",
            "Standard Android AudioEffect EQ (12 studio presets), Bass Boost, Loudness Enhancer (+0..+15 dB), and Safe Volume Ceiling attached cleanly to Spotify's audio session",
            "Bộ xử lý âm thanh chuẩn Android gồm EQ nhiều băng tần (12 cấu hình phòng thu), tăng trầm, khuếch đại độ lớn và giới hạn âm lượng bảo vệ tai"
    ),
    PLAYBACK_SPEED_ZEPHYR(
            "playback_speed_zephyr",
            "sp_speed_zephyr",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.RESTART,
            "Native song speed menu (Zephyr)",
            "Bật menu tốc độ bài hát gốc",
            "Enables Spotify's built-in song playback speed menu flag in track context menus without native binary modifications",
            "Bật cờ hiển thị menu chỉnh tốc độ phát bài hát tích hợp sẵn của ứng dụng mà không chỉnh sửa tệp nhị phân hệ thống"
    ),
    PLAY_ALONG_WITH_OTHER_APPS(
            "play_along_with_other_apps",
            "sp_mix_other_apps",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Play along with other apps",
            "Phát nhạc song song ứng dụng khác",
            "Allows Spotify to keep playing alongside games, videos, or maps while still pausing automatically for phone and VoIP calls",
            "Giữ nhạc tiếp tục phát cùng lúc với trò chơi, video hoặc bản đồ nhưng vẫn tự dừng khi có cuộc gọi đến"
    ),
    AUTO_PAUSE_NOISY(
            "auto_pause_noisy",
            "sp_auto_pause_noisy",
            true,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Auto-pause on headset disconnect",
            "Tự tạm dừng khi rút tai nghe hoặc ngắt Bluetooth",
            "Immediately pauses playback on ACTION_AUDIO_BECOMING_NOISY to prevent sudden speaker playback",
            "Tự động tạm dừng ngay khi rút tai nghe dây hoặc ngắt tai nghe Bluetooth để tránh phát bất ngờ ra loa ngoài"
    ),
    SHAKE_CONTROLS(
            "shake_controls",
            "sp_shake_controls",
            false,
            Section.PLAYBACK_AUDIO,
            ToggleMode.LIVE,
            "Shake phone to skip or pause",
            "Lắc máy để chuyển bài hoặc tạm dừng",
            "Foreground-only accelerometer gesture (Next track or Play/Pause) with configurable sensitivity and zero background battery drain",
            "Cảm biến lắc khi mở màn hình để chuyển bài hoặc phát/tạm dừng, tùy chỉnh độ nhạy và không hao pin khi chạy nền"
    ),

    // ---- Section 2: Interface, Navigation & Themes (16) ----

    RESTORE_HOME_SCROLL(
            "restore_home_scroll",
            "sp_restore_home_scroll",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Restore Home scroll position",
            "Khôi phục vị trí cuộn Trang chủ",
            "Fixes the blank Home feed bug after pressing Back from an album and preserves both vertical and horizontal carousel scroll positions",
            "Sửa lỗi Trang chủ bị trống khi nhấn Quay lại từ album và ghi nhớ chính xác vị trí cuộn dọc lẫn băng chuyền ngang"
    ),
    HOME_PULL_TO_REFRESH(
            "home_pull_to_refresh",
            "sp_home_pull_refresh",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Home pull-to-refresh",
            "Kéo xuống để làm mới Trang chủ",
            "Enables Spotify's built-in SwipeRefreshLayout pull-to-refresh gesture on the Home feed",
            "Bật cử chỉ kéo xuống làm mới Trang chủ tích hợp sẵn trong ứng dụng"
    ),
    NOW_PLAYING_SCROLL_LOCK(
            "now_playing_scroll_lock",
            "sp_now_playing_scroll_lock",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Now Playing scroll lock button",
            "Nút khóa cuộn màn hình Đang phát",
            "Adds a draggable padlock button on Now Playing that locks accidental vertical scrolling while keeping horizontal song swipes smooth",
            "Thêm nút ổ khóa kéo thả trên màn hình Đang phát giúp khóa cuộn dọc tránh chạm nhầm mà vẫn vuốt ngang đổi bài mượt mà"
    ),
    CUSTOM_THEME_PALETTE(
            "custom_theme_palette",
            "sp_custom_theme_palette",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.PATCH_TIME,
            "Custom AMOLED & curated dark palettes",
            "Chủ đề AMOLED và bảng màu tối tuyển chọn",
            "Applies pitch-black AMOLED (#000000) or curated studio themes (Catppuccin, Nord, Dracula, Tokyo Night, Midnight Ocean, AURA Olive) to resources and Compose UI",
            "Áp dụng nền đen tuyền AMOLED (#000000) hoặc 6 bảng màu tối tuyển chọn cho toàn bộ giao diện tài nguyên và Compose"
    ),
    DARK_AMOLED_PLAYER(
            "dark_amoled_player",
            "sp_dark_amoled_player",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Dark & AMOLED Now Playing player",
            "Trình phát nền tối và AMOLED trực tiếp",
            "Replaces dynamic cover-art gradients on the full-screen and mini player with clean dark, AMOLED black, or selected studio palette surfaces live",
            "Thay nền đổi màu theo ảnh bìa của trình phát toàn màn hình và trình phát thu gọn bằng nền tối hoặc đen tuyền AMOLED bật tắt trực tiếp"
    ),
    CUSTOM_FONT_STUDIO(
            "custom_font_studio",
            "sp_custom_font_studio",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Custom app font & UI scale studio",
            "Xưởng đổi phông chữ và tỉ lệ cỡ chữ",
            "Choose from 6 built-in font styles or import a custom .ttf/.otf file via SAF, plus adjustable UI text scaling (85%–135%)",
            "Chọn 6 kiểu phông chữ dựng sẵn hoặc nạp tệp .ttf/.otf riêng không cần quyền bộ nhớ, kèm tùy chỉnh tỉ lệ cỡ chữ 85%–135%"
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate",
            "sp_high_refresh_rate",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "120Hz / 90Hz high refresh rate",
            "Mở khóa tần số quét cao 90Hz–120Hz",
            "Requests the highest supported display refresh rate mode for silky-smooth Home, Library, and Now Playing scrolling",
            "Ưu tiên tần số quét màn hình cao nhất được thiết bị hỗ trợ giúp cuộn Trang chủ, Thư viện và trình phát siêu mượt"
    ),
    HIDE_PODCASTS_FILTER(
            "hide_podcasts_filter",
            "sp_hide_podcasts",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide podcasts & audiobooks shelves",
            "Ẩn kệ Podcast và Sách nói",
            "Filters podcast and audiobook sections out of Home recommendations for a pure music-focused feed",
            "Ẩn các kệ gợi ý Podcast và Sách nói trên Trang chủ để tập trung hoàn toàn vào nghe nhạc"
    ),
    HIDE_VIDEO_SHELVES(
            "hide_video_shelves",
            "sp_hide_video_shelves",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Hide music video shelves on Home",
            "Ẩn kệ Video ca nhạc trên Trang chủ",
            "Hides Watch Feed and music-video carousel shelves on Home while keeping normal audio sections intact",
            "Ẩn các kệ video ca nhạc và dòng xem video trên Trang chủ để giao diện gọn gàng thuần âm nhạc"
    ),
    AUDIO_ONLY_MODE(
            "audio_only_mode",
            "sp_audio_only_mode",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Audio-only mode (Disable Canvas & video)",
            "Chế độ thuần âm thanh (Tắt Canvas và video)",
            "Disables Canvas loops, music video clips, and video podcast decoding to save battery and mobile data while leaving audio unaffected",
            "Vô hiệu hóa bộ giải mã video cho Canvas, clip nhạc và video podcast giúp tiết kiệm pin và dữ liệu di động mà không ảnh hưởng âm thanh"
    ),
    BLOCK_COVER_IMAGES(
            "block_cover_images",
            "sp_block_cover_images",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Minimal data saver (Block cover images)",
            "Siêu tiết kiệm dữ liệu (Chặn tải ảnh bìa)",
            "Optionally skips decoding downloaded cover art and banners for ultra-low-bandwidth or distraction-free listening",
            "Tùy chọn bỏ qua giải mã ảnh bìa và biểu ngữ tải về cho chế độ siêu tiết kiệm dung lượng mạng hoặc tối giản tối đa"
    ),
    SCREEN_COMFORT_DIMMER(
            "screen_comfort_dimmer",
            "sp_screen_comfort",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Screen comfort & OLED night dimmer",
            "Giữ sáng màn hình và lọc dịu mắt đêm AMOLED",
            "Optional Keep Screen Awake in foreground, ultra-low OLED night brightness dimmer (1%–60%), and warm night tint overlay",
            "Tùy chọn giữ sáng màn hình khi mở ứng dụng, giảm sáng sâu ban đêm 1%–60% và lớp phủ ánh sáng ấm bảo vệ mắt"
    ),
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill",
            "sp_floating_pill",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Floating X0R quick-access button",
            "Nút nổi X0R truy cập nhanh",
            "Draggable translucent emerald pill to open Spotify X0R anytime (long-press opens Sleep Timer directly)",
            "Nút nổi màu ngọc kéo thả để mở trung tâm cài đặt Spotify X0R mọi lúc (nhấn giữ mở nhanh Hẹn giờ ngủ)"
    ),
    HIDE_CREATE_BUTTON(
            "hide_create_button",
            "sp_hide_create_button",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Hide '+ Create' navbar button",
            "Ẩn nút '+ Tạo' trên thanh điều hướng",
            "Hides the bottom navigation '+ Create' button and AI Create entry point via native RemoteConfig flags for a cleaner Home/Search/Library bar",
            "Ẩn nút '+ Tạo' trên thanh điều hướng dưới cùng và lối vào tạo danh sách AI bằng cờ cấu hình gốc giúp thanh điều hướng gọn gàng"
    ),
    LYRICS_STUDIO_COMFORT(
            "lyrics_studio_comfort",
            "sp_lyrics_studio_comfort",
            true,
            Section.INTERFACE_THEMES,
            ToggleMode.LIVE,
            "Fullscreen Lyrics Comfort & Track Swipe",
            "Tối ưu Lời bài hát toàn màn hình & Vuốt đổi bài",
            "Keeps the screen awake automatically on Fullscreen Lyrics and enables Spotify's native fullscreen lyrics track switching",
            "Tự động giữ sáng màn hình khi xem Lời bài hát toàn màn hình và bật tính năng chuyển bài trực tiếp ngay trong màn hình lời"
    ),
    HIDE_CONCERTS_PROMOS(
            "hide_concerts_promos",
            "sp_hide_concerts_promos",
            false,
            Section.INTERFACE_THEMES,
            ToggleMode.RESTART,
            "Hide Concerts & Live Events cards",
            "Ẩn thẻ Sự kiện & Buổi hòa nhạc",
            "Declutters concert carousels, event-day banners, and concert share-card nudges via native RemoteConfig flags for a focused music UI",
            "Thu gọn kệ gợi ý buổi hòa nhạc, biểu ngữ ngày diễn và thẻ nhắc sự kiện bằng cờ gốc cho giao diện nghe nhạc tập trung"
    ),

    // ---- Section 3: Privacy, Navigation & Input (6) ----

    SANITIZE_SHARING_LINKS(
            "sanitize_sharing_links",
            "sp_sanitize_links",
            true,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Sanitize sharing & copied links",
            "Làm sạch liên kết chia sẻ và sao chép",
            "Strips tracking parameters (si, pi, utm_*, fbclid) from shared and copied Spotify links while preserving playback timestamps",
            "Tự động xóa tham số theo dõi (si, pi, utm_*, fbclid) khỏi liên kết chia sẻ hoặc sao chép nhưng vẫn giữ nguyên mốc thời gian phát"
    ),
    LOCAL_LISTENING_STATS(
            "local_listening_stats",
            "sp_listening_stats",
            true,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Offline local listening statistics",
            "Thống kê nghe nhạc ngoại tuyến cục bộ",
            "Tracks total plays, listening minutes, peak listening hour, and Top 10 songs/artists 100% offline on your device",
            "Ghi nhận số lượt phát, tổng thời lượng nghe, khung giờ nghe nhiều nhất và Top 10 bài hát/nghệ sĩ hoàn toàn ngoại tuyến trên máy"
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock",
            "sp_biometric_lock",
            false,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Biometric / PIN lock & Recents shield",
            "Khóa sinh trắc học / mã PIN và Khiên đa nhiệm",
            "Protects opening Spotify with Android BiometricPrompt / PIN and optional FLAG_SECURE recents privacy blanking",
            "Bảo vệ truy cập bằng vân tay, khuôn mặt hoặc mã PIN kèm tùy chọn che nội dung trong màn hình Đa nhiệm"
    ),
    CONFIRM_BEFORE_EXIT(
            "confirm_before_exit",
            "sp_confirm_exit",
            true,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Double-back to exit",
            "Nhấn Quay lại 2 lần để thoát",
            "Prevents accidental exits by requiring two Back presses within 2 seconds on the root screen",
            "Tránh thoát nhầm ứng dụng bằng cách yêu cầu nhấn nút Quay lại hai lần trong vòng 2 giây ở màn hình chính"
    ),
    DISABLE_HAPTICS(
            "disable_haptics",
            "sp_disable_haptics",
            false,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Disable haptic feedback",
            "Tắt phản hồi rung toàn ứng dụng",
            "Suppresses haptic vibration feedback on taps and gestures to reduce distraction and save battery",
            "Tắt toàn bộ rung phản hồi khi chạm nút hoặc vuốt cử chỉ để tiết kiệm pin và tạo cảm giác êm tay"
    ),
    VOLUME_KEY_TRACK_SKIP(
            "volume_key_track_skip",
            "sp_volume_key_skip",
            false,
            Section.PRIVACY_NAV,
            ToggleMode.LIVE,
            "Long-press volume keys to skip tracks",
            "Nhấn giữ phím âm lượng để chuyển bài",
            "Long-press Volume Up for Next Track and Volume Down for Previous Track while Spotify is in the foreground",
            "Nhấn giữ phím Tăng âm lượng để qua bài kế tiếp và Giảm âm lượng để quay lại bài trước khi đang mở ứng dụng"
    ),

    // ---- Section 4: Car, Widgets & System (6) ----

    FIX_THIRD_PARTY_WIDGETS(
            "fix_third_party_widgets",
            "sp_fix_widgets",
            true,
            Section.CAR_SYSTEM,
            ToggleMode.LIVE,
            "Fix third-party launchers widgets",
            "Sửa lỗi tiện ích trên trình khởi chạy bên thứ ba",
            "Allows Spotify home-screen widgets to bind cleanly on Nova, Lawnchair, Niagara, Smart Launcher, and other custom launchers",
            "Sửa lỗi kiểm tra quyền màn hình chính giúp tiện ích Spotify hoạt động mượt trên Nova, Lawnchair, Niagara và các trình khởi chạy tùy biến"
    ),
    ANDROID_AUTO_SUPPORT(
            "android_auto_support",
            "sp_android_auto",
            true,
            Section.CAR_SYSTEM,
            ToggleMode.LIVE,
            "Android Auto support (All car hosts)",
            "Hỗ trợ Android Auto cho mọi đầu giải trí xe hơi",
            "Opt-in: allows third-party Android Auto hosts and DHU head units to connect to Spotify's Car App Library & MediaBrowser (relaxes caller host allow-list; does not alter entitlements)",
            "Tùy chọn: cho phép đầu giải trí Android Auto cộng đồng kết nối Car App Library & MediaBrowser (nới lỏng danh sách host gọi vào; không can thiệp quyền tài khoản)"
    ),
    ORIENTATION_CAR_MODE(
            "orientation_car_mode",
            "sp_orientation_car_mode",
            false,
            Section.CAR_SYSTEM,
            ToggleMode.LIVE,
            "Orientation lock & car landscape mode",
            "Khóa xoay màn hình và chế độ ngang cho xe hơi",
            "Unlocks landscape rotation on phones or locks preferred orientation (Auto / Portrait / Landscape / Sensor) for car dashboards and tablets",
            "Mở khóa xoay ngang trên điện thoại hoặc cố định hướng hiển thị (Tự động / Dọc / Ngang / Cảm biến) cho màn hình ô tô và máy tính bảng"
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            "sp_custom_app_name",
            false,
            Section.CAR_SYSTEM,
            ToggleMode.PATCH_TIME,
            "Custom launcher app name",
            "Đổi tên hiển thị ứng dụng",
            "Customizes the launcher app label at patch time (default: Spotify X0R)",
            "Thay đổi tên biểu tượng ứng dụng ngoài màn hình chính khi vá (mặc định: Spotify X0R)"
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name",
            "sp_change_package_name",
            false,
            Section.CAR_SYSTEM,
            ToggleMode.PATCH_TIME,
            "Change package name (Side-by-side install)",
            "Đổi tên gói để cài đặt song song",
            "Renames the package, custom permissions, and provider authorities so the patched app installs cleanly alongside stock Spotify",
            "Đổi tên gói, quyền tùy chỉnh và provider để cài song song với bản Spotify gốc mà không xung đột dữ liệu"
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates",
            "sp_disable_play_updates",
            false,
            Section.CAR_SYSTEM,
            ToggleMode.PATCH_TIME,
            "Disable Play Store auto-updates",
            "Chặn Google Play tự cập nhật đè bản vá",
            "Sets manifest versionCode to Int.MAX_VALUE while preserving the real versionCode inside PackageInfo so Play Store does not overwrite the patched APK",
            "Đặt versionCode tối đa trong manifest và giữ nguyên versionCode thật trong ứng dụng để Google Play không tự cập nhật đè"
    );

    public enum Section {
        PLAYBACK_AUDIO("Playback & Audio Studio", "Phát nhạc & Phòng thu âm thanh"),
        INTERFACE_THEMES("Interface, Navigation & Themes", "Giao diện, Điều hướng & Chủ đề"),
        PRIVACY_NAV("Privacy, Stats & Input", "Quyền riêng tư, Thống kê & Cử chỉ"),
        CAR_SYSTEM("Car, Widgets & System", "Xe hơi, Tiện ích & Hệ thống");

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
        PATCH_TIME
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final ToggleMode toggleMode;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    private static final Map<String, SpotifyPatchFeature> BY_ID;

    static {
        Map<String, SpotifyPatchFeature> map = new HashMap<>();
        for (SpotifyPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    SpotifyPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            ToggleMode toggleMode,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.toggleMode = toggleMode;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }

    public static SpotifyPatchFeature byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }
}
