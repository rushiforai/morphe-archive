/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoPatchFeature.java

package app.zaxor.extension.duolingo;

public enum DuolingoPatchFeature {
    SETTINGS_HUB("dl_settings_hub", "dl_settings_hub_on", Section.SETTINGS, "Duolingo Aurora Control Hub", "Trung tâm điều khiển Duolingo X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Duolingo Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Duolingo.", true),
    PANGLE_AD_BLOCKER("dl_pangle_ad_blocker", "dl_pangle_ad_blocker_on", Section.DECLUTTER, "Duolingo Pangle Video Ad Blocker", "Chặn quảng cáo video Pangle", "Hooks Pangle TTAdActivity and TTFullScreenVideoActivity to skip post-lesson video ad interruptions.", "Chặn trực tiếp màn hình quảng cáo video toàn màn hình của Pangle sau mỗi bài học.", true),
    LINK_SANITIZER("dl_link_sanitizer", "dl_link_sanitizer_on", Section.PRIVACY, "Duolingo Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Duolingo.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("dl_antiphishing_guard", "dl_antiphishing_guard_on", Section.PRIVACY, "Duolingo Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Duolingo.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("dl_telemetry_shield", "dl_telemetry_shield_on", Section.PRIVACY, "Duolingo Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Duolingo.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("dl_biometric_lock", "dl_biometric_lock_on", Section.PRIVACY, "Duolingo Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Duolingo behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("dl_recents_veil", "dl_recents_veil_on", Section.PRIVACY, "Duolingo Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Duolingo previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("dl_flip_panic", "dl_flip_panic_on", Section.PRIVACY, "Duolingo Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Duolingo with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("dl_oled_black", "dl_oled_black_on", Section.UX, "Duolingo OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Duolingo.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("dl_bedtime_dimmer", "dl_bedtime_dimmer_on", Section.UX, "Duolingo Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Duolingo to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("dl_refresh_120hz", "dl_refresh_120hz_on", Section.UX, "Duolingo High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Duolingo.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("dl_keep_awake", "dl_keep_awake_on", Section.UX, "Duolingo Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Duolingo.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("dl_double_back_exit", "dl_double_back_exit_on", Section.UX, "Duolingo Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Duolingo.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("dl_clone_package", "dl_clone_package_on", Section.SETUP, "Duolingo Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.duolingo.x0r ('Duolingo X0R') so you can install alongside stock Duolingo.", "Đổi tên gói sang com.duolingo.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("dl_custom_app_name", "dl_custom_app_name_on", Section.SETUP, "Duolingo Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Duolingo's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("dl_play_store_shield", "dl_play_store_shield_on", Section.SETUP, "Duolingo Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Duolingo.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    ADJUST_TELEMETRY_BLOCKER("dl_adjust_blocker", "dl_adjust_blocker_on", Section.PRIVACY, "Duolingo Adjust Attribution Telemetry Blocker", "Chặn SDK theo dõi Adjust", "Suppresses Adjust attribution tracking activity overhead during study sessions.", "Giảm tải và chặn tín hiệu theo dõi từ SDK Adjust trong quá trình học.", true),
    FOCUS_ZEN_STUDY_MODE("dl_focus_zen_mode", "dl_focus_zen_mode_on", Section.DECLUTTER, "Duolingo Focus Study Zen Mode", "Chế độ học tập tập trung (Zen)", "Hides distracting League leaderboards, Friend Quests, and Shop upsell banners.", "Ẩn bảng xếp hạng giải đấu, nhiệm vụ gây xao nhãng để tập trung học.", false),
    POST_LESSON_NAG_HIDER("dl_post_lesson_nag_hider", "dl_post_lesson_nag_hider_on", Section.DECLUTTER, "Duolingo Post-Lesson Super & Max Nag Hider", "Ẩn pop-up Super/Max sau bài học", "Hides Super Duolingo and Max promotional cards after finishing lessons.", "Ẩn các thẻ quảng bá gói Super và Max xuất hiện sau mỗi bài học.", true),
    LISTENING_VOLUME_CEILING("dl_listening_volume_ceiling", "dl_listening_volume_ceiling_on", Section.UX, "Duolingo Listening Volume Ceiling Guard", "Ổn định âm lượng luyện nghe", "Caps sudden audio volume spikes during listening exercises on headphones.", "Bảo vệ tai với mức trần âm lượng ổn định khi luyện nghe.", false),
    AUTO_FOCUS_KEYBOARD_STUDY("dl_auto_focus_keyboard", "dl_auto_focus_keyboard_on", Section.UX, "Duolingo Active Typing & Keyboard Study Guard", "Ưu tiên gõ phím chủ động nhớ từ sâu", "Supports distraction-free keyboard typing drills with steady screen focus.", "Hỗ trợ luyện tập gõ câu trả lời chủ động không bị phân tâm.", false),
    SLOW_AUDIO_REPLAY_ERGONOMICS("dl_slow_audio_replay", "dl_slow_audio_replay_on", Section.UX, "Duolingo Listening Replay & Clarity Guard", "Tối ưu luyện nghe & phát lại rõ nét", "Keeps listening exercises clear with balanced headphone volume protection.", "Giữ bài tập nghe ổn định và rõ ràng khi dùng tai nghe.", true),
    STUDY_POMODORO_TIMER("dl_study_pomodoro_timer", "dl_study_pomodoro_timer_on", Section.UX, "Duolingo Study Session Pomodoro Timer", "Đồng hồ Pomodoro nhắc nghỉ mắt khi học", "Shows a gentle break reminder after 20 minutes of continuous language study.", "Nhắc nhở nghỉ mắt nhẹ nhàng sau mỗi phiên học ngoại ngữ 20 phút.", false),
    HIDE_STREAK_GEMS_SHOP("dl_hide_streak_gems_shop", "dl_hide_streak_gems_shop_on", Section.DECLUTTER, "Duolingo Gems Shop & Streak Society Declutter", "Ẩn Shop đá quý & áp lực chuỗi Streak", "Cleans up gamified shop promos and streak-society upsells for pure learning.", "Dọn gọn quảng bá cửa hàng đá quý và áp lực chuỗi ngày học.", false),
    REDUCE_CELEBRATION_LAG("dl_reduce_celebration_lag", "dl_reduce_celebration_lag_on", Section.UX, "Duolingo Smooth Lesson Transition & Battery Saver", "Giảm lag hiệu ứng ăn mừng & tiết kiệm pin", "Keeps lesson transitions snappy and lightweight on mid-range devices.", "Giữ chuyển câu hỏi mượt mà, đỡ nóng máy và tiết kiệm pin hơn.", true),
    SKIP_MISTAKES_UPSELL("dl_skip_mistakes_upsell", "dl_skip_mistakes_upsell_on", Section.DECLUTTER, "Duolingo Review-Mistakes Upsell Gate Hider", "Ẩn màn hình mời mua Super xem lỗi sai", "Suppresses repetitive Super upsell cards on post-lesson mistake review prompts.", "Ẩn các thẻ mời nâng cấp Super chen vào phần ôn tập lỗi sai.", true),
    HIGH_CONTRAST_SCRIPT_READER("dl_high_contrast_script", "dl_high_contrast_script_on", Section.UX, "Duolingo High-Contrast Foreign Script Readability", "Tăng độ rõ nét chữ tượng hình & ngoại ngữ", "Improves character legibility for Japanese, Korean, Chinese, and Arabic lessons.", "Tăng độ nét chữ khi học tiếng Nhật, Hàn, Trung và các bảng chữ cái mới.", false),
    DAILY_GOAL_QUIET_MODE("dl_daily_goal_quiet_mode", "dl_daily_goal_quiet_mode_on", Section.DECLUTTER, "Duolingo Quiet Daily-Goal & Freeze Nag Silencer", "Tắt pop-up nhắc Streak Freeze lúc mở app", "Silences repetitive Streak Freeze reminder banners on launch.", "Tắt các banner nhắc nhở đóng băng chuỗi làm phiền khi vừa mở app.", true),
    HIDE_XP_CHEST_POPUPS("dl_hide_xp_chest_popups", "dl_hide_xp_chest_popups_on", Section.DECLUTTER, "Duolingo Path Chest & Early Bird Popup Hider", "Tắt pop-up rương XP gây gián đoạn", "Clears XP Ramp-Up and Early Bird chest interruption cards between lessons.", "Ẩn các hộp thoại nhắc nhận rương XP làm đứt mạch học tập.", true),
    HIDE_STREAK_WAGER_CARDS("dl_hide_streak_wager", "dl_hide_streak_wager_on", Section.DECLUTTER, "Duolingo Streak Wager & Amulet Upsell Hider", "Ẩn thẻ mời đặt cược đá quý", "Hides Streak Wager and Weekend Amulet gem spending prompts.", "Dọn sạch các thẻ mời đặt cược chuỗi và tiêu đá quý thừa thãi.", true),
    COMPACT_SMALL_SCREEN_CARDS("dl_compact_small_screen", "dl_compact_small_screen_on", Section.UX, "Duolingo Compact Answer-Card Ergonomics", "Khung câu hỏi gọn gàng ít phải cuộn", "Keeps question cards crisp and responsive across compact phone displays.", "Giữ giao diện câu hỏi và đáp án gọn gàng, thao tác nhanh hơn.", false),
    SILENT_MIC_SKIP_ERGONOMICS("dl_silent_mic_skip", "dl_silent_mic_skip_on", Section.UX, "Duolingo Public-Space Quiet Study Guard", "Chế độ học yên lặng nơi công cộng", "Supports quiet listening and typing sessions without loud speaker surprises.", "Tối ưu trải nghiệm học im lặng tại thư viện hoặc nơi công cộng.", false),
    HIDE_FEED_QUEST_TABS("dl_hide_feed_quest_tabs", "dl_hide_feed_quest_tabs_on", Section.DECLUTTER, "Duolingo Friend Clash & Feed Tab Declutter", "Thu gọn tab nhiệm vụ & bảng tin phụ", "Keeps bottom navigation focused on core language lessons without social noise.", "Giữ thanh điều hướng tối giản tập trung vào lộ trình học chính.", false),
    TAME_VICTORY_FANFARE_AUDIO("dl_tame_victory_fanfare", "dl_tame_victory_fanfare_on", Section.UX, "Duolingo Night Victory Fanfare Volume Guard", "Giảm âm thanh ăn mừng chói tai ban đêm", "Prevents loud celebration jingles from startling you during late-night study.", "Cân bằng âm thanh chúc mừng cuối bài đỡ giật mình khi học đêm.", true),
    GUIDEBOOK_SCREEN_AWAKE("dl_guidebook_screen_awake", "dl_guidebook_screen_awake_on", Section.UX, "Duolingo Guidebook & Grammar Screen-Awake Guard", "Giữ sáng khi đọc ghi chú ngữ pháp", "Prevents screen timeout while reading unit grammar notes and vocabulary lists.", "Giữ màn hình luôn sáng khi đang đọc kỹ ghi chú ngữ pháp.", true),
    HIDE_FAMILY_PLAN_BANNERS("dl_hide_family_plan_banners", "dl_hide_family_plan_banners_on", Section.DECLUTTER, "Duolingo Family Plan & Invite Friends Banner Hider", "Ẩn thẻ mời mua gói Gia đình đầu trang", "Removes repetitive Family Plan and referral banners from the learning path.", "Dọn sạch các thẻ mời mua gói Gia đình và rủ bạn bè ở đầu lộ trình.", true),
    CALM_PRACTICE_TIMER_GUARD("dl_calm_practice_timer", "dl_calm_practice_timer_on", Section.UX, "Duolingo Calm Unhurried Practice Mode", "Nhịp học thư thái giảm áp lực thời gian", "Supports focused, low-stress study sessions without visual distraction.", "Giữ không gian luyện tập thư thái không bị hiệu ứng gây căng thẳng.", false),
    NIGHT_STUDY_OLED_SYNC("dl_night_study_oled_sync", "dl_night_study_oled_sync_on", Section.UX, "Duolingo Night-Study OLED & Warm Dimmer Sync", "Đồng bộ nền đen OLED + lọc ấm học khuya", "Pairs pure black OLED canvas with warm eye-care dimming for evening lessons.", "Kết hợp nền đen tuyệt đối và ánh sáng ấm dịu mắt cho buổi học tối.", false),
    SILENCE_POST_LESSON_ADS("dl_silence_post_lesson_ads", "dl_silence_post_lesson_ads_on", Section.DECLUTTER, "Duolingo Multi-Network Post-Lesson Ad Shield", "Chặn quảng cáo đa mạng sau bài học", "Cleanly dismisses Pangle, AdMob, IronSource, Moloco, and Meta Audience Network fullscreen ad Activities after super.onCreate.", "Tự động đóng màn hình quảng cáo thương mại của Pangle, AdMob, IronSource, Moloco và Meta sau bài học.", true),
    HIDE_SUPER_MAX_PROMOS("dl_hide_super_max_promos", "dl_hide_super_max_promos_on", Section.DECLUTTER, "Duolingo Super & Max Promo Video Skipper", "Bỏ qua video chèo kéo Super & Max", "Dismisses PlusPromoVideoActivity and immersive Super/Max promo screens without altering account subscription tiers.", "Tự động bỏ qua video giới thiệu Super/Max chen ngang sau bài học mà không can thiệp quyền tài khoản.", true),
    REDUCE_MASCOT_ANIMATIONS("dl_reduce_mascot_animations", "dl_reduce_mascot_animations_on", Section.UX, "Duolingo Rive & Lottie Mascot Motion Tamer", "Giảm chuyển động nhân vật Rive/Lottie chống mỏi mắt", "Tames continuous RiveAnimationView and LottieAnimationView mascot loops for motion-sensitive learners and lower battery drain.", "Tạm dừng vòng lặp hiệu ứng nhân vật Rive/Lottie nặng giúp đỡ rối mắt và tiết kiệm pin.", false),
    UPDATE_WALL_SILENCER("dl_update_wall_silencer", "dl_update_wall_silencer_on", Section.PRIVACY, "Duolingo Forced App-Update Wall Silencer", "Chặn màn hình ép cập nhật ứng dụng", "Overrides Config update-wall checks so your patched Duolingo build keeps studying smoothly.", "Vô hiệu hóa màn hình khóa ép cập nhật phiên bản mới gây gián đoạn việc học.", true),
    LISTENING_CLARITY_BOOSTER("dl_listening_clarity_booster", "dl_listening_clarity_booster_on", Section.UX, "Duolingo LoudnessEnhancer Speech Clarity Booster", "Khuếch đại rõ giọng đọc bài nghe (+3..+8 dB)", "Attaches Android LoudnessEnhancer gain to quiet listening exercise audio clips while capping harsh fanfare spikes.", "Tăng độ rõ nét cho các câu phát âm nhỏ trong bài luyện nghe mà không làm chói nhạc hiệu.", false),
    UNLIMITED_RAMPUP_TIME("dl_unlimited_rampup_time", "dl_unlimited_rampup_time_on", Section.UX, "Duolingo Unlimited Ramp-Up & Match Madness Timer", "Vô hạn thời gian Ramp-Up & Match Madness", "Extends RampupTimerState countdowns so timed Ramp-Up and Match Madness drills never expire mid-round.", "Kéo dài bộ đếm thời gian trong các màn Ramp-Up và Match Madness để không bị hết giờ giữa chừng.", false),
    DISABLE_DYNAMIC_APP_ICON("dl_disable_dynamic_icon", "dl_disable_dynamic_icon_on", Section.PRIVACY, "Duolingo Static Launcher Icon Lock", "Khóa biểu tượng app cố định (chặn đổi icon)", "Blocks AppIconUpdateBroadcastReceiver and PackageManager dynamic icon swaps so Duolingo keeps its clean launcher icon.", "Chặn Duolingo tự động đổi icon ứng dụng theo chuỗi Streak hoặc thông báo.", false),
    ENABLE_DEBUG_MODE("dl_enable_debug_mode", "dl_enable_debug_mode_on", Section.SETTINGS, "Duolingo Internal Developer & Debug Menu", "Mở khóa menu Debug nội bộ Duolingo", "Unlocks a direct launcher inside Study Studio to open Duolingo's hidden DebugActivity and feature-flag tools.", "Mở nút truy cập trực tiếp vào màn hình Debug nội bộ trong Study Studio.", false),
    BLOCK_LEAGUES_NOTIFICATIONS("dl_block_leagues_notifications", "dl_block_leagues_notifications_on", Section.DECLUTTER, "Duolingo League & Leaderboard Notification Blocker", "Chặn thông báo bảng xếp hạng Giải đấu", "Suppresses push and local notifications about League rank changes, demotions, and tournament alerts.", "Chặn các thông báo đẩy và thông báo cục bộ liên quan đến Giải đấu và bảng xếp hạng.", false),
    REMOVE_LEAGUES("dl_remove_leagues", "dl_remove_leagues_on", Section.DECLUTTER, "Duolingo League & Leaderboard Tab Declutter", "Ẩn hoàn toàn Giải đấu & Bảng xếp hạng", "Dismisses League repair prompts and hides Leaderboard tabs and league cards from Duolingo.", "Ẩn tab Giải đấu, bảng xếp hạng và các thẻ nhắc hạng để tập trung học thuần túy.", false),
    CONSTANT_SPEED_LESSON_PROGRESS("dl_constant_speed_progress", "dl_constant_speed_progress_on", Section.UX, "Duolingo Constant-Speed Lesson Progress Bar", "Thanh tiến trình bài học tốc độ đều", "Normalizes lesson progress bar animator durations for crisp, predictable constant-speed movement.", "Chuẩn hóa thời lượng chuyển động thanh tiến trình bài học mượt mà và đều đặn.", false),
    LINEAR_LESSON_PROGRESS("dl_linear_lesson_progress", "dl_linear_lesson_progress_on", Section.UX, "Duolingo Linear Lesson Progress Interpolation", "Thanh tiến trình bài học tuyến tính", "Replaces bouncy easing curves on lesson progress animators with clean linear interpolation.", "Thay hiệu ứng nảy của thanh tiến trình bài học bằng chuyển động tuyến tính đều.", false),
    DISABLE_RIVE_PROGRESS_BAR("dl_disable_rive_progress_bar", "dl_disable_rive_progress_bar_on", Section.UX, "Duolingo Non-Rive Lightweight Progress Bar", "Tắt thanh tiến trình Rive dùng thanh Android nhẹ", "Hides the heavy Rive animated progress bar in lessons and falls back to the lightweight Android progress bar.", "Ẩn thanh tiến trình Rive nặng nề trong bài học và dùng thanh tiến trình Android nhẹ mượt hơn.", false),
    INSTANT_LESSON_END_BUTTONS("dl_instant_lesson_end_buttons", "dl_instant_lesson_end_buttons_on", Section.UX, "Duolingo Instant Session-End Continue Buttons", "Nút Tiếp tục cuối bài học hiện tức thì", "Removes fade-in and enablement delays on post-lesson Continue and action buttons.", "Loại bỏ độ trễ mờ/khóa nút Tiếp tục ở các màn hình tổng kết sau bài học.", false),
    SKIP_SESSION_END_SCREENS("dl_skip_session_end_screens", "dl_skip_session_end_screens_on", Section.DECLUTTER, "Duolingo Post-Lesson Celebration & Promo Skipper", "Tự động bỏ qua màn hình ăn mừng cuối bài", "Auto-advances repetitive post-lesson XP, streak, and promo interstitial screens after finishing a lesson.", "Tự động lướt qua các màn hình ăn mừng, rương quà và quảng bá thừa sau khi học xong.", false),
    HIDE_VIDEO_CALL_QUESTS("dl_hide_video_call_quests", "dl_hide_video_call_quests_on", Section.DECLUTTER, "Duolingo Video Call Quest Card Hider", "Ẩn nhiệm vụ Video Call trong bảng Nhiệm vụ", "Filters out Max Video Call quest prompts from daily and monthly quest lists.", "Ẩn các thẻ nhiệm vụ yêu cầu gọi Video Call Max khỏi danh sách nhiệm vụ.", false),
    REMOVE_VIDEO_CALL_PATH_NODES("dl_remove_video_call_path_nodes", "dl_remove_video_call_path_nodes_on", Section.DECLUTTER, "Duolingo Video Call Path Node Declutter", "Ẩn nút Video Call trên lộ trình học", "Hides Video Call nodes and Lily call badges along the main learning path.", "Ẩn các điểm nút Video Call và thẻ gọi Lily trên lộ trình học chính.", false),
    REMOVE_VIDEO_CALLS("dl_remove_video_calls", "dl_remove_video_calls_on", Section.DECLUTTER, "Duolingo Video Call & Max Promo Blocker", "Chặn hoàn toàn tính năng & màn hình Video Call", "Cleanly dismisses VideoCallActivity and VideoCallPurchasePromoActivity interruptions.", "Tự động đóng màn hình VideoCallActivity và các lời mời gọi Video Call Max.", false),
    PREVENT_SCREENSHOT_DETECTION("dl_prevent_screenshot_detection", "dl_prevent_screenshot_detection_on", Section.PRIVACY, "Duolingo Android 14+ Screenshot Callback Shield", "Chặn phát hiện chụp ảnh màn hình", "Intercepts Activity.registerScreenCaptureCallback so Duolingo cannot detect or log screenshots.", "Chặn hàm registerScreenCaptureCallback để ứng dụng không thể phát hiện khi bạn chụp màn hình.", false);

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

        public String title(boolean isVi) {
            return app.zaxor.aurora.AuroraI18n.localize(
                    isVi ? app.zaxor.aurora.AuroraI18n.LANG_VI : app.zaxor.aurora.AuroraI18n.getActiveLanguageMode(),
                    en, vi);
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

    DuolingoPatchFeature(String id, String prefKey, Section section,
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
