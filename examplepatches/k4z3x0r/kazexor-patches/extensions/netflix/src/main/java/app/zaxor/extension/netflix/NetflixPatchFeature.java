/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixPatchFeature.java
package app.zaxor.extension.netflix;

/**
 * Master catalog of Zaxor Netflix features. Synced 1:1 with Kotlin {@code NetflixFeatureId}
 * (verified by {@code NetflixExtensionSyncTest}).
 */
public enum NetflixPatchFeature {

    BYPASS_TAMPER(
            "bypass_tamper",
            null,
            true,
            Section.SETUP,
            false,
            "Vượt bảo vệ chống sửa đổi (Tamper)",
            "Bypass tamper protection",
            "Nạp libkxguard.so (W^X KazeXor) lúc khởi động để bản vá chạy ổn định không cần root (giữ nguyên Widevine L1).",
            "Loads KazeXor's W^X libkxguard.so at startup so re-signed builds run without root (Widevine L1 preserved)."
    ),
    AUTO_SKIP(
            "auto_skip",
            "nf_auto_skip",
            false,
            Section.PLAYBACK,
            false,
            "Tự động bỏ qua Intro & Tóm tắt",
            "Auto-skip intros & recaps",
            "Tự nhấn nút Bỏ qua Intro / Tóm tắt ngay khi xuất hiện trên trình phát.",
            "Automatically taps Skip Intro / Skip Recap as soon as the button appears."
    ),
    SKIP_STILL_WATCHING(
            "skip_still_watching",
            "nf_skip_still_watching",
            false,
            Section.PLAYBACK,
            false,
            "Bỏ qua hỏi \"Bạn vẫn đang xem?\"",
            "Skip \"Are you still watching?\"",
            "Tự động nhấn Tiếp tục xem khi hộp thoại ngắt quãng xuất hiện.",
            "Automatically taps Continue Watching when the interrupter prompt appears."
    ),
    DISABLE_PAUSE_TIMEOUT(
            "disable_pause_timeout",
            "nf_disable_pause_timeout",
            false,
            Section.PLAYBACK,
            false,
            "Không tự đóng trình phát khi tạm dừng",
            "Disable pause timeout",
            "Giữ trình phát mở vô thời hạn khi bạn tạm dừng phim (bảo toàn vị trí xem).",
            "Prevents Netflix from closing the player after several minutes paused."
    ),
    BACKGROUND_PLAYBACK(
            "background_playback",
            "nf_background_playback",
            false,
            Section.PLAYBACK,
            true,
            "Phát tiếp ở chế độ nền",
            "Keep playing in background",
            "Cho phép phim/âm thanh tiếp tục phát khi rời ứng dụng hoặc tắt màn hình.",
            "Keeps playback running when you leave Netflix or turn off the screen."
    ),
    ENABLE_PIP(
            "enable_pip",
            "nf_enable_pip",
            false,
            Section.PLAYBACK,
            false,
            "Luôn bật Hình trong Hình (PiP)",
            "Picture-in-Picture always on",
            "Bật PiP ngay cả khi Netflix tắt cờ thiết bị cho máy của bạn.",
            "Keeps Picture-in-Picture enabled even when disabled by device config."
    ),
    DISABLE_AUTOPLAY(
            "disable_autoplay",
            "nf_disable_autoplay",
            false,
            Section.PLAYBACK,
            false,
            "Tắt tự động phát (Trailer & Tập tiếp)",
            "Disable autoplay (previews & next)",
            "Chặn tự phát trailer khi lướt và tự chuyển sang tập tiếp theo.",
            "Stops preview trailers on browse and/or next-episode auto-advance."
    ),
    RESPECT_ROTATION_LOCK(
            "respect_rotation_lock",
            "nf_respect_rotation_lock",
            false,
            Section.PLAYBACK,
            false,
            "Tôn trọng khóa xoay màn hình",
            "Respect rotation lock",
            "Giữ trình phát ở một chiều ngang cố định khi tắt tự động xoay.",
            "Uses USER_LANDSCAPE instead of SENSOR_LANDSCAPE when auto-rotate is off."
    ),
    KEEP_BRIGHTNESS(
            "keep_brightness",
            "nf_keep_brightness",
            false,
            Section.PLAYBACK,
            false,
            "Giữ nguyên độ sáng hệ thống",
            "Keep screen brightness",
            "Ngăn trình phát Netflix tự ghi đè độ sáng màn hình của điện thoại.",
            "Prevents Netflix's player from overriding your system screen brightness."
    ),
    CUSTOM_HOLD_SPEED(
            "custom_hold_speed",
            "nf_custom_hold_speed",
            false,
            Section.PLAYBACK,
            false,
            "Tùy chỉnh tốc độ nhấn giữ tua nhanh",
            "Custom hold-to-speedup rate",
            "Đổi tốc độ khi nhấn giữ màn hình xem (1.5x, 2.0x, 2.5x, 3.0x).",
            "Customize press-and-hold playback speedup (1.5x, 2.0x, 2.5x, or 3.0x)."
    ),
    CUSTOM_SEEK_STEP(
            "custom_seek_step",
            "nf_custom_seek_step",
            false,
            Section.PLAYBACK,
            false,
            "Tùy chỉnh số giây chạm đúp tua",
            "Custom double-tap seek step",
            "Tùy chọn bước tua khi chạm đúp trái/phải (5s, 10s, 15s, 20s, 30s).",
            "Customize double-tap seek jump duration (5s, 10s, 15s, 20s, or 30s)."
    ),
    KEEP_SCREEN_AWAKE(
            "keep_screen_awake",
            "nf_keep_screen_awake",
            false,
            Section.PLAYBACK,
            false,
            "Giữ màn hình luôn sáng & Hẹn giờ ngủ",
            "Keep screen awake & Sleep timer",
            "Giữ màn hình sáng khi mở trình phát và hỗ trợ hẹn giờ tự dừng phát.",
            "Keeps display awake during playback and integrates the in-app Sleep Timer."
    ),
    SKIP_ADS(
            "skip_ads",
            "nf_skip_ads",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Bỏ qua quảng cáo trong video",
            "Skip video ad breaks",
            "Xóa lịch quảng cáo giữa phim trên gói có quảng cáo.",
            "Clears scheduled ad breaks in on-demand playback on ad-supported plans."
    ),
    HIDE_PAUSE_ADS(
            "hide_pause_ads",
            "nf_hide_pause_ads",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn quảng cáo khi tạm dừng",
            "Hide pause ads",
            "Chặn hiển thị màn hình quảng cáo toàn cảnh khi bạn bấm tạm dừng phim.",
            "Suppresses PauseAdsScreen / ModularPauseAdsScreen overlays when paused."
    ),
    REMOVE_NAV_TABS(
            "remove_nav_tabs",
            "nf_remove_nav_tabs",
            false,
            Section.ADS_DECLUTTER,
            true,
            "Ẩn tab thanh điều hướng dưới",
            "Remove bottom navigation tabs",
            "Ẩn từng tab không dùng (Clips, New & Hot, Tìm kiếm, Netflix của tôi).",
            "Selectively hide bottom navigation tabs (Clips, New & Hot, Search, My Netflix)."
    ),
    HIDE_GAMES_ROWS(
            "hide_games_rows",
            "nf_hide_games_rows",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn hàng Netflix Games ở Trang chủ",
            "Hide Games rows from Home feed",
            "Lọc bỏ các hàng trò chơi di động khỏi giao diện duyệt Trang chủ.",
            "Filters mobile Games rows out of the Home browse feed."
    ),
    HIDDEN_CATEGORIES(
            "hidden_categories",
            "nf_hidden_categories",
            false,
            Section.APPEARANCE,
            false,
            "Trình duyệt thể loại ẩn & Ngẫu nhiên",
            "Hidden categories & Surprise me",
            "Tra cứu hơn 260 mã thể loại tuyển chọn theo 12 nhóm của Netflix và mở trực tiếp trong app.",
            "Browse 260+ curated Netflix genre codes across 12 groups with multi-token search and Surprise Me."
    ),
    AMOLED_DARK_THEME(
            "amoled_dark_theme",
            "nf_amoled_dark_theme",
            false,
            Section.APPEARANCE,
            true,
            "Giao diện tối AMOLED đen tuyền",
            "AMOLED true-black theme",
            "Thay nền xám tối bằng đen tuyền #000000 tiết kiệm pin cho màn OLED.",
            "Replaces dark gray surfaces with true #000000 OLED black."
    ),
    ENABLE_SPLIT_SCREEN(
            "enable_split_screen",
            null,
            false,
            Section.APPEARANCE,
            false,
            "Bật chia đôi màn hình & Cửa sổ tự do",
            "Allow split-screen & multi-window",
            "Cho phép thu phóng cửa sổ trình phát trên Android chia đôi màn hình / máy gập.",
            "Sets resizeableActivity=true so Netflix works in Android split-screen."
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            null,
            false,
            Section.APPEARANCE,
            false,
            "Đổi tên ứng dụng trên màn hình chính",
            "Custom launcher app name",
            "Đổi tên hiển thị dưới biểu tượng Netflix ở launcher.",
            "Changes Netflix's home-screen launcher display name."
    ),
    BLOCK_TELEMETRY(
            "block_telemetry",
            "nf_block_telemetry",
            false,
            Section.PRIVACY,
            false,
            "Chặn theo dõi, Bugsnag & AD_ID",
            "Block telemetry, Bugsnag & AD_ID",
            "Chặn Bugsnag crash telemetry, gỡ quyền AD_ID/Install Referrer và giảm log gửi về server.",
            "Silences Bugsnag/telemetry dispatchers and strips AD_ID/Install Referrer permissions."
    ),
    HIDE_DEVICE_IDS(
            "hide_device_ids",
            "nf_hide_device_ids",
            false,
            Section.PRIVACY,
            false,
            "Ẩn định danh thiết bị & Mạng",
            "Hide device & network identifiers",
            "Che giấu ANDROID_ID, giả lập Wi-Fi hoặc ẩn trạng thái VPN ở tầng ứng dụng.",
            "Spoofs ANDROID_ID, reports Wi-Fi, or hides active VPN from client checks."
    ),
    BYPASS_FORCED_UPDATE(
            "bypass_forced_update",
            "nf_bypass_forced_update",
            false,
            Section.PRIVACY,
            false,
            "Bỏ qua khóa phiên bản & Bắt cập nhật",
            "Bypass forced update gates",
            "Vô hiệu hóa kiểm tra appMinVersion / maxAppLifeDays trên bản vá.",
            "Bypasses client-side appMinVersion and maxAppLifeDays expiry checks."
    ),
    UNLOCK_CODECS_HDR(
            "unlock_codecs_hdr",
            "nf_unlock_codecs_hdr",
            false,
            Section.PLAYBACK,
            true,
            "Ép mở Codec AV1 / HDR10 / Dolby Vision",
            "Unlock AV1 / HDR10 / Dolby Vision",
            "Bật cờ giải mã AV1, HDR10, Dolby Vision và AV1 HDR10+ trên máy bị server config tắt oan.",
            "Overrides DeviceConfigData flags to enable AV1, HDR10, Dolby Vision, and AV1 HDR10+."
    ),
    DECLUTTER_HOME_FEED(
            "declutter_home_feed",
            "nf_declutter_home_feed",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Dọn sạch rác Trang chủ (Billboard / Sắp ra mắt)",
            "Declutter Home feed rows",
            "Ẩn chọn lọc các hàng Billboard, Sắp ra mắt, Nhắc nhở, Top 10 và Clips trên Trang chủ.",
            "Selectively hides Billboard, Coming Soon / Trailers, Top 10, and Clips rows from Home."
    ),
    OFFLINE_DOWNLOAD_TWEAKS(
            "offline_download_tweaks",
            "nf_offline_download_tweaks",
            false,
            Section.PLAYBACK,
            true,
            "Tối ưu tải phim Offline & Âm thanh đa kênh",
            "Offline download & surround tweaks",
            "Bật âm thanh đa kênh khi tải offline và ngăn server config vô hiệu hóa tính năng tải về.",
            "Enables multi-channel surround offline audio and ignores server-side offline feature disable flags."
    ),
    PLAYER_SWIPE_GESTURES(
            "player_swipe_gestures",
            "nf_player_swipe_gestures",
            false,
            Section.PLAYBACK,
            false,
            "Vuốt màn hình chỉnh Sáng & Âm lượng",
            "Swipe brightness & volume gestures",
            "Vuốt dọc nửa trái để chỉnh độ sáng, nửa phải để chỉnh âm lượng ngay trên trình phát (kiểu MX Player).",
            "Vertical swipe on left half adjusts brightness; right half adjusts media volume with a live HUD."
    ),
    UNLOCK_CATALOG_LANGUAGES(
            "unlock_catalog_languages",
            "nf_unlock_catalog_languages",
            false,
            Section.APPEARANCE,
            true,
            "Mở kho phim ẩn theo ngôn ngữ (Catalog Locale)",
            "Unlock catalog languages (Catalog Locale)",
            "Ép ngôn ngữ kho phim gửi lên Netflix (en-US, ja, ko...) để hiện phim/anime không có phụ đề Việt — không cần VPN, giữ giao diện app, kèm nút mở nhanh Ngôn ngữ Profile.",
            "Overrides GraphQL/Falkor/manifest catalog locale (en-US, ja, ko...) to surface titles hidden from your UI language without VPN, plus a 1-tap Profile Languages shortcut."
    ),
    AUTO_SELECT_PROFILE(
            "auto_select_profile",
            "nf_auto_select_profile",
            false,
            Section.APPEARANCE,
            false,
            "Tự động vào thẳng Profile (Bỏ qua Chọn hồ sơ)",
            "Auto-select profile (Skip profile gate)",
            "Tự nhớ hồ sơ bạn chọn và vào thẳng Trang chủ mỗi lần mở app (bỏ qua màn hình Chọn hồ sơ của bạn; không tự bấm hồ sơ khóa PIN).",
            "Remembers your chosen profile and skips the \"Who's Watching?\" screen automatically on startup (skips PIN-locked profiles)."
    ),
    CUSTOM_SUBTITLE_STYLE(
            "custom_subtitle_style",
            "nf_custom_subtitle_style",
            false,
            Section.PLAYBACK,
            false,
            "Tùy biến giao diện Phụ đề trực tiếp",
            "Custom subtitle styling",
            "Đổi màu chữ (Trắng/Vàng/Xanh), cỡ chữ (75%–175%), viền bóng và xóa khung nền đen ngay trong app mà không cần vào web Netflix.",
            "Override subtitle text color, font size (75%–175%), drop shadow edge, and transparent background right inside the app."
    ),
    PERSISTENT_PLAYBACK_SPEED(
            "persistent_playback_speed",
            "nf_persistent_playback_speed",
            false,
            Section.PLAYBACK,
            false,
            "Mở rộng tốc độ phát (2.5x/3.0x) & Nhớ tốc độ",
            "Expanded & persistent playback speed",
            "Mở khóa thanh tốc độ trong trình phát lên tới 3.0x (vượt giới hạn 1.5x gốc) và tự áp dụng lại tốc độ xem yêu thích cho mọi tập/phim.",
            "Expands the player speed slider up to 3.0x (past stock 1.5x) and automatically remembers your playback speed across episodes."
    ),
    HIDE_CONTENT_ADVISORY(
            "hide_content_advisory",
            "nf_hide_content_advisory",
            false,
            Section.PLAYBACK,
            false,
            "Ẩn cảnh báo độ tuổi & nội dung đầu phim",
            "Hide content advisory & rating badge",
            "Tắt bảng cảnh báo độ tuổi (16+, 18+, bạo lực, ngôn ngữ...) hiện ở góc trên trái mỗi khi bắt đầu phát tập phim.",
            "Hides the age-rating and content advisory badge shown in the corner at playback start."
    ),
    DISABLE_POST_PLAY_SHRINK(
            "disable_post_play_shrink",
            "nf_disable_post_play_shrink",
            false,
            Section.PLAYBACK,
            false,
            "Chống thu nhỏ màn hình cuối phim (Xem full credits)",
            "Disable Post-Play credit shrink",
            "Tự động giữ toàn màn hình khi phim vào phần danh đề cuối (after-credit) thay vì bị co nhỏ góc màn hình và bật trailer phim khác.",
            "Automatically expands end credits back to full screen instead of shrinking into a Post-Play promo card."
    ),
    BLOCK_UMA_POPUPS(
            "block_uma_popups",
            "nf_block_uma_popups",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Chặn popup quảng bá & nâng cấp gói (UMA)",
            "Block UMA promo & upsell popups",
            "Chặn các hộp thoại/banner rác từ server (mời nâng cấp gói, khảo sát, thêm thành viên); vẫn chừa cảnh báo tài khoản bắt buộc trừ khi bạn chọn chặn hết.",
            "Suppresses server-pushed UMA promo/upsell modals and banners while preserving blocking account alerts unless overridden."
    ),
    HOUSEHOLD_PROMPT_GUARD(
            "household_prompt_guard",
            "nf_household_prompt_guard",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn thông báo xác minh Hộ Gia Đình & Du Lịch",
            "Hide Household & travel verification prompts",
            "Chặn hộp thoại xác minh Hộ Gia Đình (Household), nhận nhầm vị trí và mã du lịch trên cả CLCS lẫn UMA mà vẫn giữ nguyên các màn hình đăng nhập/hợp lệ khác.",
            "Suppresses Netflix Household, misdetection, and travel verification prompts across CLCS interstitials and UMA alerts while preserving normal auth/account flows."
    ),
    SANITIZE_SHARE_LINKS(
            "sanitize_share_links",
            "nf_sanitize_share_links",
            false,
            Section.PRIVACY,
            false,
            "Làm sạch liên kết chia sẻ (Xóa mã theo dõi)",
            "Sanitize sharing links",
            "Xóa các tham số theo dõi (trkid, shareUuid, unifiedEntityIdEncoded, vlang...) khỏi link chia sẻ Netflix, chỉ giữ lại ID phim và mốc thời gian.",
            "Strips tracking query parameters (trkid, shareUuid, unifiedEntityIdEncoded, vlang) from shared Netflix links while preserving timestamps."
    ),
    AUDIO_VOLUME_BOOST(
            "audio_volume_boost",
            "nf_audio_boost",
            false,
            Section.PLAYBACK,
            false,
            "Khuếch đại âm lượng & Night DRC (Loudness Enhancer)",
            "Audio volume boost & Night DRC",
            "Tăng âm lượng phim nhỏ tiếng (+3 dB đến +15 dB) và nén dải động lời thoại ban đêm (Night DRC / Dialogue / Cinema Bass), chỉnh trực tiếp không cần khởi động lại.",
            "Boosts quiet movies (+3 dB to +15 dB) and adds Night Mode DRC, Dialogue Clarity, and Cinema Bass DSP presets, live-adjustable without restart."
    ),
    HIDE_PLAYER_BUTTONS(
            "hide_player_buttons",
            "nf_hide_player_buttons",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ẩn nút thừa trên trình phát (Moments / Cast / Lock)",
            "Hide player overlay buttons",
            "Ẩn gọn các nút không dùng trên thanh điều khiển trình phát (Moments, Cast/Altcast, Khóa màn hình, Báo lỗi, Tập tiếp, Key Plays) không để lại khoảng trống.",
            "Cleanly removes unwanted player bar buttons (Moments, Cast, Lock, Report a Problem, Next Episode, Key Plays) with zero empty gaps."
    ),
    DEFAULT_VIDEO_ZOOM(
            "default_video_zoom",
            "nf_default_video_zoom",
            false,
            Section.PLAYBACK,
            false,
            "Mặc định phóng to toàn màn hình (Fill Screen)",
            "Default fill-screen video zoom",
            "Tự động phóng to vừa khít màn hình (crop-to-fill) mỗi khi bắt đầu phát phim để bỏ viền đen hai bên; vẫn thu nhỏ lại bằng 2 ngón tay bất cứ lúc nào.",
            "Automatically enables crop-to-fill zoom when playback starts to fill wide phone screens; you can still pinch to zoom out anytime."
    ),
    REMOVE_BITRATE_CAP(
            "remove_bitrate_cap",
            "nf_remove_bitrate_cap",
            false,
            Section.PLAYBACK,
            false,
            "Gỡ giới hạn băng thông mạng di động (4G/5G Max)",
            "Remove cellular bitrate cap",
            "Gỡ trần tiết kiệm dữ liệu di động mặc định (600 kbps) để xem chất lượng cao tối đa trên mạng 4G/5G không giới hạn.",
            "Lifts Netflix's client-side cellular bandwidth-saver cap (600 kbps) for maximum streaming quality on unlimited 4G/5G."
    ),
    PREFERRED_LANGUAGE(
            "preferred_language",
            "nf_preferred_language",
            false,
            Section.PLAYBACK,
            false,
            "Tự chọn ngôn ngữ Âm thanh & Phụ đề mặc định",
            "Default audio & subtitle language",
            "Tự động chọn sẵn ngôn ngữ âm thanh (Gốc, Anh, Nhật, Hàn, Việt...) và phụ đề yêu thích (hoặc Tắt phụ đề) mỗi khi mở tập phim mới.",
            "Automatically picks your preferred audio language (Original, EN, JA, KO, VI...) and subtitle language (or Off) when starting playback."
    ),
    DISABLE_HAPTIC_FEEDBACK(
            "disable_haptic_feedback",
            "nf_disable_haptics",
            false,
            Section.APPEARANCE,
            false,
            "Tắt phản hồi rung (Haptic Feedback)",
            "Disable haptic feedback",
            "Tắt hoàn toàn rung phản hồi khi chạm nút, kéo thanh trượt hoặc hiệu ứng rung trên trình phát.",
            "Silences View, Compose, and Vibrator haptic feedback across the Netflix app and player."
    ),
    DISABLE_PLAY_STORE_UPDATES(
            "disable_play_store_updates",
            null,
            false,
            Section.SETUP,
            false,
            "Chặn Play Store tự cập nhật đè bản vá",
            "Disable Play Store auto-updates",
            "Nâng versionCode trong AndroidManifest thêm +10.000.000 để Google Play Store không tự cập nhật đè mất bản vá.",
            "Bumps AndroidManifest versionCode by +10,000,000 so Google Play Store never auto-overwrites your patched build."
    ),
    SKIP_STARTUP_SPLASH(
            "skip_startup_splash",
            "nf_skip_startup_splash",
            false,
            Section.APPEARANCE,
            false,
            "Bỏ qua video mở app & âm thanh Tudum",
            "Skip startup splash & Tudum sound",
            "Bỏ qua hoàn toàn video logo khởi động Netflix và tiếng \"Ta-dum\" để mở app nhanh hơn 1–2 giây và tránh giật mình ban đêm.",
            "Skips the startup Netflix logo video & Tudum sound for faster cold launch and quiet late-night opening."
    ),
    CUSTOM_CONTROLS_TIMEOUT(
            "custom_controls_timeout",
            "nf_custom_controls_timeout",
            false,
            Section.PLAYBACK,
            false,
            "Tùy chỉnh thời gian tự ẩn thanh điều khiển",
            "Custom player controls auto-hide timeout",
            "Tùy chọn thời gian thanh điều khiển trình phát tự ẩn (1.5s, 3s, 5s, 10s hoặc Giữ luôn đến khi chạm).",
            "Customize how quickly the player HUD overlay fades out (1.5s, 3s, 5s, 10s, or Never auto-hide)."
    ),
    PLAYER_ORIENTATION(
            "player_orientation",
            "nf_player_orientation",
            false,
            Section.PLAYBACK,
            false,
            "Khóa hướng xoay trình phát tùy chỉnh",
            "Custom player orientation lock",
            "Chọn cứng hướng xoay màn hình khi xem phim (Ngang, Ngang ngược, Tự xoay cảm biến, hoặc Dọc xem 1 tay trên giường).",
            "Lock the player to Landscape, Reverse Landscape, Sensor Landscape, Auto-Sensor, or Portrait for one-handed viewing."
    ),
    CINEMA_NIGHT_FILTER(
            "cinema_night_filter",
            "nf_cinema_night_filter",
            false,
            Section.PLAYBACK,
            false,
            "Lọc ánh sáng xanh, Giảm sáng sâu & OLED Blackout",
            "Cinema night filter, Extra-Dim & OLED Blackout",
            "Giảm sáng sâu dưới mức 1% của Android, phủ lớp lọc ánh sáng xanh dịu mắt ban đêm và chế độ tắt đen màn hình OLED nghe âm thanh.",
            "Adds Extra-Dim (below 1% brightness), warm blue-light night tint, and 1-tap OLED pure-black screen blackout in the player."
    ),
    PLAYER_AB_LOOP(
            "player_ab_loop",
            "nf_player_ab_loop",
            false,
            Section.PLAYBACK,
            false,
            "Lặp đoạn A-B (Học ngoại ngữ) & Hộp công cụ nổi",
            "Player A-B Loop & Quick Toolbox",
            "Nút nổi \"Aurora\" nhỏ gọn trong trình phát để lặp đoạn thoại A↔B luyện nghe ngoại ngữ và bật nhanh Boost/Lọc đêm/Hẹn ngủ/Blackout.",
            "Adds a compact draggable \"Aurora\" pill inside the player for precision A-B dialogue looping and 1-tap quick controls."
    ),
    APP_REFRESH_RATE(
            "app_refresh_rate",
            "nf_app_refresh_rate",
            false,
            Section.APPEARANCE,
            false,
            "Tần số quét màn hình (60Hz / 90Hz / 120Hz)",
            "App refresh rate (60Hz / 90Hz / 120Hz)",
            "Khóa tần số quét hiển thị: Thông minh (lướt Trang chủ 120Hz siêu mượt, vào phim hạ 60Hz tiết kiệm pin) hoặc cố định 60/90/120Hz.",
            "Controls display refresh rate: Smart Cinema (120Hz Browse + 60Hz Player) or locked 60Hz / 90Hz / 120Hz."
    ),
    MUTE_FEED_TRAILERS(
            "mute_feed_trailers",
            "nf_mute_feed_trailers",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Tắt tiếng trailer tự phát trên Trang chủ",
            "Mute browse & feed trailers",
            "Giữ im lặng toàn bộ video xem trước trên Trang chủ / Sắp ra mắt kể cả khi bạn vẫn bật tự phát trailer.",
            "Forces Home, Billboard, and Coming Soon preview mini-players to stay muted even when preview autoplay is on."
    ),
    DISABLE_SMART_DOWNLOADS(
            "disable_smart_downloads",
            "nf_disable_smart_downloads",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Tắt Tự tải thông minh & Tải xuống cho bạn",
            "Disable Smart Downloads & Downloads For You",
            "Chặn Netflix tự động tải ngầm phim gợi ý gây đầy bộ nhớ (vẫn tải thủ công các phim bạn chọn bình thường).",
            "Stops Smart Downloads and Downloads For You from silently filling storage while keeping manual downloads intact."
    ),
    BLOCK_PROMO_NOTIFICATIONS(
            "block_promo_notifications",
            "nf_block_promo_notifications",
            false,
            Section.PRIVACY,
            false,
            "Chặn thông báo quảng bá & popup đòi quyền thông báo",
            "Block promo notifications & permission nags",
            "Chặn thông báo đẩy quảng cáo phim mới và hộp thoại đòi bật thông báo, vẫn giữ nguyên thông báo tải xuống và trình phát nhạc/video.",
            "Suppresses marketing push notifications and notification permission nag dialogs while keeping playback & download notifications."
    ),
    HIDE_RATING_PROMPT(
            "hide_rating_prompt",
            "nf_hide_rating_prompt",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Chặn hộp thoại xin đánh giá Play Store",
            "Hide Play Store rating prompts",
            "Vô hiệu hóa luồng Google Play In-App Review để Netflix không bao giờ hiện popup xin chấm 5 sao.",
            "Silences Google Play In-App Review prompts so Netflix never pops up 5-star rating dialogs."
    ),
    NETWORK_PROXY(
            "network_proxy",
            "nf_network_proxy",
            false,
            Section.PRIVACY,
            false,
            "Proxy riêng cho Netflix (SOCKS5 / HTTP)",
            "Per-app SOCKS5 / HTTP proxy",
            "Định tuyến kết nối Java/OkHttp của riêng Netflix qua máy chủ SOCKS5 hoặc HTTP Proxy tùy chỉnh (hỗ trợ user/pass).",
            "Routes Netflix's OkHttp & HttpURLConnection traffic through a custom SOCKS5 or HTTP proxy (with optional auth)."
    ),
    HORIZONTAL_SWIPE_SEEK(
            "horizontal_swipe_seek",
            "nf_horizontal_swipe_seek",
            false,
            Section.PLAYBACK,
            false,
            "Vuốt ngang để tua phim (MX Player)",
            "Horizontal swipe-to-seek gesture",
            "Kéo ngang trên màn hình trình phát để tua tiến/lùi kèm bảng hiển thị thời gian trực tiếp.",
            "Drag horizontally on PlayerActivity to scrub forward/backward with a live timestamp delta HUD."
    ),
    PLAYER_TOUCH_LOCK(
            "player_touch_lock",
            "nf_player_touch_lock",
            false,
            Section.PLAYBACK,
            false,
            "Khóa cảm ứng trình phát (Chống chạm nhầm)",
            "Player screen touch lock",
            "Thêm nút khóa màn hình cảm ứng 1 chạm trong Hộp công cụ Aurora (chạm đúp để mở khóa).",
            "Adds a 1-tap Touch Lock overlay in the Aurora Quick Toolbox to prevent accidental taps until double-tapped."
    ),
    WATCH_TIME_GUARD(
            "watch_time_guard",
            "nf_watch_guard",
            false,
            Section.APPEARANCE,
            false,
            "Nhắc nghỉ mắt khi xem phim liên tục",
            "Local watch-time binge guard",
            "Nhắc nhẹ hoàn toàn cục bộ sau số phút xem liên tục (30–120 phút), không thu thập dữ liệu.",
            "Shows a gentle 100% on-device break reminder after configurable continuous watch minutes (30–120m)."
    ),
    APP_LOCK(
            "app_lock",
            "nf_app_lock",
            false,
            Section.PRIVACY,
            false,
            "Khóa ứng dụng bằng Sinh trắc học / PIN",
            "Biometric & PIN app lock",
            "Yêu cầu vân tay, khuôn mặt hoặc mã PIN thiết bị khi mở lại Netflix sau thời gian rời ứng dụng.",
            "Requires Android BiometricPrompt or Device PIN authentication when returning to Netflix."
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "nf_double_back_exit",
            false,
            Section.APPEARANCE,
            false,
            "Nhấn Back 2 lần để thoát ứng dụng",
            "Double-Back to exit app",
            "Chống thoát nhầm ở màn hình chính Netflix (yêu cầu bấm Back 2 lần trong 2 giây; hỗ trợ Predictive Back Android 13+, không ảnh hưởng nút Back trong trình phát hay trang chi tiết).",
            "Prevents accidental exits from Netflix's root screen by requiring a second Back press within 2 seconds (Android 13+ Predictive Back compatible)."
    ),
    EAR_HEALTH_GUARD(
            "ear_health_guard",
            "nf_ear_health_guard",
            false,
            Section.PLAYBACK,
            false,
            "Bảo vệ thính giác & Âm lượng cao",
            "Ear Health & Safe Listening Guard",
            "Theo dõi thời gian nghe tai nghe/Bluetooth ở mức âm lượng >= 80% hoàn toàn cục bộ và nhắc nghỉ hoặc tự hạ nhẹ -15%.",
            "Locally tracks continuous high-volume (>= 80%) headphone/Bluetooth playback and alerts or gently steps down -15%."
    ),
    PER_DEVICE_AUDIO_PROFILES(
            "per_device_audio_profiles",
            "nf_per_device_audio_profiles",
            false,
            Section.PLAYBACK,
            false,
            "Tự đổi cấu hình Âm thanh theo Thiết bị",
            "Per-Device Audio Profiles",
            "Tự động chuyển mức Boost dB & chế độ Cinema DSP riêng cho Bluetooth, Tai nghe dây/USB và Loa ngoài.",
            "Automatically switches saved Boost dB and Cinema DSP presets per output route (Bluetooth, Wired/USB, Speaker)."
    ),
    AUTO_PAUSE_NOISY(
            "auto_pause_noisy",
            "nf_auto_pause_noisy",
            false,
            Section.PLAYBACK,
            false,
            "Tự tạm dừng khi ngắt tai nghe / Bluetooth",
            "Auto-pause on headphone disconnect",
            "Tự động gửi lệnh tạm dừng phát khi tai nghe dây bị rút hoặc Bluetooth bị ngắt đột ngột.",
            "Automatically pauses active playback when wired headphones are unplugged or Bluetooth audio disconnects."
    ),
    VOLUME_KEY_SEEK(
            "volume_key_seek",
            "nf_volume_key_seek",
            false,
            Section.PLAYBACK,
            false,
            "Nhấn giữ phím Âm lượng để tua phim",
            "Volume-key long-press seek",
            "Nhấn giữ Volume+ / Volume- trong trình phát để tua tiến/lùi theo bước tua đã chọn (hoạt động cả khi bật Khóa cảm ứng / OLED Blackout).",
            "Long-press Volume Up/Down in PlayerActivity to seek forward/backward by your seek step (works even under Touch Lock / OLED Blackout)."
    ),
    SCENE_BOOKMARKS(
            "scene_bookmarks",
            "nf_scene_bookmarks",
            false,
            Section.PLAYBACK,
            false,
            "Đánh dấu phân cảnh nhiều mốc thời gian (Scene Bookmarks)",
            "Multi-timestamp scene bookmarks",
            "Lưu nhanh nhiều mốc thời gian yêu thích ngay trong Hộp công cụ Aurora và chạm 1 lần để nhảy lại chính xác từng giây.",
            "Save multiple favorite timestamps directly inside the Aurora Quick Toolbox and tap any bookmark to jump back instantly."
    ),
    AUDIO_CHANNEL_BALANCE(
            "audio_channel_balance",
            "nf_audio_channel_balance",
            false,
            Section.PLAYBACK,
            false,
            "Cân bằng kênh âm thanh Trái/Phải (Stereo Balance)",
            "Stereo audio balance (Left / Right)",
            "Chỉnh cân bằng kênh Trái/Phải (-100% Trái đến +100% Phải) trực tiếp trên AudioTrack cho tai nghe 1 bên hoặc trợ năng thính giác.",
            "Adjusts Left/Right stereo channel balance (-100% Left to +100% Right) live on ExoPlayer's AudioTrack for single-earbud listening."
    ),
    WATCHLIST_NOTES(
            "watchlist_notes",
            "nf_watchlist_notes",
            false,
            Section.APPEARANCE,
            false,
            "Sổ tay phim, Ghi chú tập & Mốc thời gian (Ngoại tuyến)",
            "Local watchlist, episode & timecode notes",
            "Lưu ghi chú phim/tập phim, chấm điểm 1–5 sao và mốc thời gian phân cảnh (HH:MM:SS) dạng JSON/TXT hoàn toàn cục bộ trên máy.",
            "Stores offline show/episode notes, 1–5 star ratings, and HH:MM:SS scene timecode vaults locally with search and TXT/JSON export."
    ),
    GRAYSCALE_BROWSE_MODE(
            "grayscale_browse_mode",
            "nf_grayscale_browse_mode",
            false,
            Section.APPEARANCE,
            false,
            "Chế độ đơn sắc dịu mắt khi lướt ban đêm",
            "Grayscale late-night browse mode",
            "Áp dụng bộ lọc đơn sắc GPU cho màn hình duyệt phim ban đêm, tự động tắt trong trình phát để giữ nguyên màu phim và Widevine L1.",
            "Applies a GPU hardware-layer monochrome filter on Netflix browse screens while automatically skipping PlayerActivity to preserve cinema colors and Widevine L1."
    ),
    CUSTOM_BROWSE_FONT_SCALE(
            "custom_browse_font_scale",
            "nf_custom_browse_font_scale",
            false,
            Section.APPEARANCE,
            false,
            "Tùy chỉnh cỡ chữ giao diện duyệt phim (85%–125%)",
            "Custom UI font scale for browse cards",
            "Điều chỉnh tỷ lệ chữ trên trang duyệt phim (85%–125%) dễ đọc hơn, tự động bỏ qua trình phát để không ảnh hưởng phụ đề & video DRM.",
            "Adjusts browse UI typography scale (85%–125%) for readability or compact rows while strictly skipping PlayerActivity."
    ),
    STORAGE_ARTWORK_CLEANER(
            "storage_artwork_cleaner",
            "nf_storage_artwork_cleaner",
            false,
            Section.APPEARANCE,
            false,
            "Dọn bộ nhớ đệm ảnh bìa an toàn (Giữ nguyên Offline/DRM)",
            "Storage & artwork cache cleaner",
            "Dọn nhanh bộ nhớ đệm ảnh bìa & thumbnail chỉ với 1 chạm, kiểm tra chống symlink và bảo vệ tuyệt đối phim tải Offline, khóa Widevine DRM & đăng nhập.",
            "1-tap symlink-safe artwork & thumbnail cache cleaner that strictly protects Widevine DRM licenses, offline downloads, and login state."
    ),
    NF_HIGH_CONTRAST_SUBTITLE_BOX(
            "nf_high_contrast_subtitle_box",
            "nf_wavev_hc_subtitles",
            false,
            Section.PLAYBACK,
            false,
            "Nền phụ đề tương phản cao chuẩn WCAG AA",
            "High-contrast WCAG AA subtitle backdrop enhancer",
            "Tăng độ tương phản nền chữ phụ đề đạt chuẩn WCAG AA/AAA dễ đọc trên cảnh sáng và khôi phục nguyên bản khi tắt.",
            "Enhances subtitle backdrop legibility to WCAG AA/AAA contrast ratios without touching DRM surfaces and restores cleanly when OFF."
    ),
    NF_THERMAL_PLAYBACK_GOVERNOR(
            "nf_thermal_playback_governor",
            "nf_wavev_thermal_governor",
            false,
            Section.APPEARANCE,
            false,
            "Điều tiết tần số quét UI theo nhiệt độ khi xem phim",
            "Thermal-aware UI refresh governor during playback",
            "Tự động hạ tần số quét giao diện về 60Hz khi máy nóng mức trung bình trở lên để giữ mát máy và ổn định giải mã Widevine L1.",
            "Steps UI refresh rate down to 60Hz under moderate+ thermal pressure during playback and restores automatically when cool or OFF."
    ),
    EXPERIMENTS_FLAG_LAB(
            "experiments_flag_lab",
            "nf_experiments_flag_lab",
            false,
            Section.SETUP,
            false,
            "Phòng Lab Cờ Thí Nghiệm A/B (Widevine-Safe)",
            "A/B Experiments & Hidden Flag Lab",
            "Quét động & ghi đè cờ giao diện/trình phát ẩn của Netflix an toàn tuyệt đối với Widevine L1.",
            "Widevine-L1-safe dynamic A/B test & client config flag scanner, override studio, and internal Activity launcher."
    ),
    CLONE_PACKAGE(
            "clone_package",
            null,
            false,
            Section.SETUP,
            false,
            "Cài song song (Clone Package)",
            "Side-by-side clone package",
            "Đổi tên gói sang com.netflix.mediaclient.x0r để cài song song với bản Netflix gốc mà không cần root.",
            "Renames the package to com.netflix.mediaclient.x0r for non-root side-by-side installation."
    ),
    TRAKT_SCROBBLER(
            "trakt_scrobbler",
            "nf_trakt_scrobbler",
            false,
            Section.APPEARANCE,
            false,
            "Đồng bộ Trakt.tv (Auto-Scrobble)",
            "Trakt.tv auto-scrobbler",
            "Tự động đồng bộ tiến độ phim/tập đang xem lên Trakt.tv bằng OAuth Token cá nhân.",
            "Automatically scrobbles watch progress to Trakt.tv using your personal OAuth token."
    ),
    AI_SUB_TRANSLATOR(
            "ai_sub_translator",
            "nf_ai_sub_translator",
            false,
            Section.PLAYBACK,
            false,
            "AI Dịch Phụ Đề Song Ngữ",
            "AI dual-subtitle translator",
            "Dịch tự động câu phụ đề đang phát sang Tiếng Việt/ngôn ngữ đích và lưu bộ nhớ đệm cục bộ.",
            "Translates active subtitle cues into your target language with local LRU caching."
    ),
    RANDOM_EPISODE_PICKER(
            "random_episode_picker",
            "nf_random_episode_picker",
            false,
            Section.APPEARANCE,
            false,
            "Xổ số chọn tập ngẫu nhiên",
            "Random episode & title picker",
            "Mở nhanh 1 tập phim hoặc tựa phim ngẫu nhiên để cày lại sitcom/anime không cần nghĩ.",
            "Launches a random title or episode pick with 1 tap from Surprise Me or Player Toolbox."
    ),
    CUSTOM_ASPECT_ZOOM(
            "custom_aspect_zoom",
            "nf_custom_aspect_zoom",
            false,
            Section.PLAYBACK,
            false,
            "Tùy chỉnh tỷ lệ khung hình & Zoom %",
            "Custom aspect ratio & zoom %",
            "Xoay vòng tỷ lệ 16:9, 18:9, 21:9 CinemaScope và mức zoom 120%-135% trực tiếp trong trình phát.",
            "Cycles 16:9, 18:9, 21:9 CinemaScope, and 120%-135% zoom scaling inside the player."
    ),
    STUDY_AUTO_PAUSE(
            "study_auto_pause",
            "nf_study_auto_pause",
            false,
            Section.PLAYBACK,
            false,
            "Tự dừng sau mỗi câu phụ đề (Học ngoại ngữ)",
            "Line-by-line study auto-pause",
            "Tự động tạm dừng sau khi kết thúc mỗi câu thoại phụ đề để luyện nghe và nhắc lại.",
            "Automatically pauses playback after each subtitle cue for language study."
    ),
    PIN_MY_LIST_TOP(
            "pin_my_list_top",
            "nf_pin_my_list_top",
            false,
            Section.ADS_DECLUTTER,
            false,
            "Ghim 'Danh sách của tôi' lên đầu Home",
            "Pin My List to top of Home",
            "Đẩy hàng Danh sách của tôi & Đang xem dở lên đầu trang chủ trước các hàng đề xuất.",
            "Promotes My List and Continue Watching rows to the top of the Home feed."
    ),
    INLINE_WORD_LOOKUP(
            "inline_word_lookup",
            "nf_inline_word_lookup",
            false,
            Section.PLAYBACK,
            false,
            "Tra từ điển chạm ngay trên phụ đề",
            "Inline subtitle word lookup",
            "Chạm vào từng từ trong câu phụ đề đang phát để tra nghĩa nhanh.",
            "Tap any word from the active subtitle cue for instant dictionary/translation lookup."
    );

    public enum Section {
        SETUP("Cài đặt hệ thống", "System Setup"),
        PLAYBACK("Phát video & Điều khiển", "Playback & Controls"),
        ADS_DECLUTTER("Quảng cáo & Dọn giao diện", "Ads & Declutter"),
        APPEARANCE("Giao diện & Thể loại ẩn", "Appearance & Categories"),
        PRIVACY("Quyền riêng tư & Mạng", "Privacy & Network");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
        }

        public String title() {
            return app.zaxor.aurora.AuroraI18n.localize(NetflixSettings.getLanguage(), titleEn, titleVi);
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

    NetflixPatchFeature(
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

    /** Flags options that alter client/playback/device checks and carry higher account-risk. */
    public boolean isHighRisk() {
        switch (this) {
            case BYPASS_TAMPER:
            case HIDE_DEVICE_IDS:
            case UNLOCK_CODECS_HDR:
            case UNLOCK_CATALOG_LANGUAGES:
            case REMOVE_BITRATE_CAP:
            case BYPASS_FORCED_UPDATE:
            case HOUSEHOLD_PROMPT_GUARD:
            case BLOCK_TELEMETRY:
            case EXPERIMENTS_FLAG_LAB:
                return true;
            default:
                return false;
        }
    }

    public String title() {
        String base = app.zaxor.aurora.AuroraI18n.localize(NetflixSettings.getLanguage(), titleEn, titleVi);
        return isHighRisk() ? (base + " ⚠️") : base;
    }

    public String desc() {
        String base = app.zaxor.aurora.AuroraI18n.localize(NetflixSettings.getLanguage(), descEn, descVi);
        if (!isHighRisk()) return base;
        String warn = NetflixI18n.t(
                "\n⚠️ Tùy chọn rủi ro cao: can thiệp kiểm tra client/tài khoản, cân nhắc trước khi bật.",
                "\n⚠️ Higher-risk option: modifies client/playback checks and may carry account risk.");
        return base + warn;
    }

    /** Exact behavioral explanation when this Netflix feature is turned ON. */
    public String getWhenOnDescription() {
        return desc();
    }

    /** Exact behavioral explanation when this Netflix feature is turned OFF (restoring stock behavior). */
    public String getWhenOffDescription() {
        if (!isToggleable()) {
            return NetflixI18n.t(
                    "Tính năng này được áp dụng cố định ở cấp độ APK nên luôn duy trì hoạt động.",
                    "This build-time patch stays active at the APK level and has no runtime OFF toggle."
            );
        }
        switch (section) {
            case PLAYBACK:
                return NetflixI18n.t(
                        "Trả trình phát Netflix về hành vi mặc định gốc cho mục \"" + titleVi + "\" (không can thiệp tốc độ, âm thanh hay cử chỉ).",
                        "Restores stock Netflix player behavior for \"" + titleEn + "\" without modifying playback, audio or gestures."
                );
            case ADS_DECLUTTER:
                return NetflixI18n.t(
                        "Hiển thị lại nguyên bản các thành phần/gợi ý mặc định của Netflix cho mục \"" + titleVi + "\".",
                        "Restores default Netflix UI elements and prompts for \"" + titleEn + "\" without filtering."
                );
            case APPEARANCE:
                return NetflixI18n.t(
                        "Giữ nguyên giao diện và hành vi điều hướng mặc định của Netflix cho mục \"" + titleVi + "\".",
                        "Restores stock Netflix visual appearance and navigation behavior for \"" + titleEn + "\"."
                );
            case PRIVACY:
                return NetflixI18n.t(
                        "Ngừng chặn/ẩn mục \"" + titleVi + "\" và để Netflix hoạt động theo cấu hình mạng & riêng tư mặc định.",
                        "Disables \"" + titleEn + "\" so Netflix runs with its stock network and privacy behavior."
                );
            default:
                return NetflixI18n.t(
                        "Khôi phục hành vi mặc định nguyên bản của Netflix (tính năng này hoàn toàn không chạy ngầm).",
                        "Restores stock Netflix default behavior (this hook stays completely inactive)."
                );
        }
    }

    public static NetflixPatchFeature byId(String id) {
        if (id == null) {
            return null;
        }
        for (NetflixPatchFeature f : values()) {
            if (f.id.equals(id)) {
                return f;
            }
        }
        return null;
    }
}
