/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazePatchFeature.java

package app.zaxor.extension.waze;

public enum WazePatchFeature {
    SETTINGS_HUB("wz_settings_hub", "wz_settings_hub_on", Section.SETTINGS, "Waze Aurora Control Hub", "Trung tâm điều khiển Waze X0R", "Installs the exclusive Aurora v6.0 Control Hub inside Waze Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.", "Cài đặt trung tâm điều khiển Aurora v6.0 độc quyền cho Waze.", true),
    EXTERNAL_BROWSER("wz_external_browser", "wz_external_browser_on", Section.PRIVACY, "Waze External Browser Redirect", "Mở trình duyệt ngoài", "Bypasses Waze InternalWebBrowser and opens sanitized links in your default browser.", "Bỏ qua trình duyệt nội bộ Waze và mở liên kết sạch bằng trình duyệt mặc định.", true),
    LINK_SANITIZER("wz_link_sanitizer", "wz_link_sanitizer_on", Section.PRIVACY, "Waze Tracking Link Sanitizer", "Gỡ tham số theo dõi liên kết", "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Waze.", "Tự động gỡ bỏ tham số theo dõi khỏi các liên kết chia sẻ.", true),
    ANTIPHISHING_GUARD("wz_antiphishing_guard", "wz_antiphishing_guard_on", Section.PRIVACY, "Waze Anti-Phishing & Punycode Guard", "Chống liên kết giả mạo & Punycode", "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Waze.", "Cảnh báo ngoại tuyến các đường dẫn giả mạo hoặc dùng tên miền Punycode.", true),
    TELEMETRY_SHIELD("wz_telemetry_shield", "wz_telemetry_shield_on", Section.PRIVACY, "Waze Telemetry & Analytics Shield", "Khiên chặn Telemetry & Analytics", "Suppresses background advertising-ID and analytics telemetry signals in Waze.", "Giảm thiểu gửi tín hiệu theo dõi và phân tích nền.", true),
    BIOMETRIC_APP_LOCK("wz_biometric_lock", "wz_biometric_lock_on", Section.PRIVACY, "Waze Biometric Vault App Lock", "Khóa ứng dụng sinh trắc học", "Protects Waze behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection.", "Bảo vệ ứng dụng bằng vân tay/khuôn mặt hoặc mã PIN hệ thống.", false),
    RECENTS_PRIVACY_VEIL("wz_recents_veil", "wz_recents_veil_on", Section.PRIVACY, "Waze Recents & Screenshot Privacy Veil", "Che màn hình đa nhiệm & chống chụp", "Applies FLAG_SECURE to blank Waze previews in Android Recents and prevent unauthorized screen capture.", "Làm đen màn hình ứng dụng trong trình đa nhiệm và ngăn chụp màn hình trái phép.", false),
    FLIP_TO_HIDE_PANIC("wz_flip_panic", "wz_flip_panic_on", Section.PRIVACY, "Waze Flip-to-Hide Panic Shield", "Úp máy che màn hình tức thì", "Placing your phone face-down instantly covers Waze with an opaque black privacy veil.", "Úp màn hình điện thoại xuống để che đen ứng dụng ngay lập tức.", false),
    OLED_BLACK("wz_oled_black", "wz_oled_black_on", Section.UX, "Waze OLED Pure Black Canvas", "Nền đen thuần OLED tiết kiệm pin", "Applies a true #000000 pure black canvas and system bars in dark mode on Waze.", "Ép nền đen tuyệt đối #000000 và thanh hệ thống khi bật chế độ tối.", false),
    BEDTIME_DIMMER("wz_bedtime_dimmer", "wz_bedtime_dimmer_on", Section.UX, "Waze Bedtime Warm Dimmer", "Màng lọc ánh sáng ấm ban đêm", "Applies an adjustable warm night screen overlay inside Waze to reduce eye strain.", "Phủ lớp lọc ánh sáng ấm dịu mắt khi dùng ban đêm.", false),
    REFRESH_120HZ("wz_refresh_120hz", "wz_refresh_120hz_on", Section.UX, "Waze High Refresh Rate Unlocker", "Mở khóa tần số quét cao 90/120Hz", "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Waze.", "Yêu cầu màn hình chạy tần số quét cao nhất giúp cuộn mượt hơn.", false),
    KEEP_SCREEN_AWAKE("wz_keep_awake", "wz_keep_awake_on", Section.UX, "Waze Keep Screen Awake Guard", "Giữ màn hình luôn sáng", "Prevents the display from sleeping while actively using Waze.", "Ngăn màn hình tự tắt khi đang sử dụng ứng dụng.", false),
    DOUBLE_BACK_EXIT("wz_double_back_exit", "wz_double_back_exit_on", Section.UX, "Waze Double-Back Exit Confirmation", "Nhấn Quay lại 2 lần để thoát", "Requires pressing Back twice within 2 seconds to prevent accidental exits in Waze.", "Yêu cầu bấm nút Quay lại 2 lần trong 2 giây để tránh thoát nhầm.", false),
    CLONE_PACKAGE("wz_clone_package", "wz_clone_package_on", Section.SETUP, "Waze Side-by-Side Clone Package", "Cài đặt song song (Clone)", "Renames package & authorities to com.waze.x0r ('Waze X0R') so you can install alongside stock Waze.", "Đổi tên gói sang com.waze.x0r để cài song song với bản gốc.", false),
    CUSTOM_APP_NAME("wz_custom_app_name", "wz_custom_app_name_on", Section.SETUP, "Waze Custom Launcher Label", "Đổi tên hiển thị ứng dụng", "Changes Waze's launcher display name to a custom label.", "Tùy biến tên ứng dụng trên màn hình chính.", false),
    PLAY_STORE_SHIELD("wz_play_store_shield", "wz_play_store_shield_on", Section.SETUP, "Waze Play Store Update Shield", "Chặn CH Play tự ghi đè bản vá", "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Waze.", "Khóa versionCode tối đa để CH Play không tự cập nhật đè bản đã vá.", false),
    STOP_AD_PIN_HIDER("wz_stop_ad_pin_hider", "wz_stop_ad_pin_hider_on", Section.DECLUTTER, "Waze Zero-Speed Stop Ad & Promoted Pin Hider", "Ẩn quảng cáo dừng đèn đỏ & ghim tài trợ", "Hides stop-light banner ads and sponsored promoted pin cards on the map.", "Ẩn banner quảng cáo khi xe dừng và các thẻ ghim địa điểm tài trợ.", true),
    HUD_NIGHT_BRIGHTNESS("wz_hud_night_brightness", "wz_hud_night_brightness_on", Section.UX, "Waze Windshield Night Comfort Guard", "Bảo vệ mắt lái xe ban đêm", "Applies anti-glare OLED dark chrome and warm night comfort for night driving.", "Chống chói mắt khi dẫn đường ban đêm với giao diện OLED tối dịu.", false),
    THERMAL_SAFETY_MONITOR("wz_thermal_safety_monitor", "wz_thermal_safety_monitor_on", Section.UX, "Waze Dashboard Thermal Safety Monitor", "Cảnh báo quá nhiệt taplo (>43°C)", "Passively monitors battery temperature and warns if dashboard heat exceeds 43°C.", "Theo dõi nhiệt độ thụ động và cảnh báo nếu điện thoại trên taplo vượt 43°C.", true),
    DRIVING_RATING_SILENCER("wz_driving_rating_silencer", "wz_driving_rating_silencer_on", Section.DECLUTTER, "Waze Rating & Feedback Nag Silencer", "Tắt hộp thoại làm phiền khi lái xe", "Suppresses non-essential rating and feedback banners during active navigation.", "Ẩn các hộp thoại khảo sát và nhắc đánh giá gây mất tập trung khi lái xe.", true),
    HUD_COCKPIT_SPEEDOMETER("wz_hud_cockpit_speedometer", "wz_hud_cockpit_speedometer_on", Section.UX, "Waze Cockpit Speedometer & Windshield HUD Mode", "Chế độ HUD kính lái ban đêm", "Enhances night driving readability with high-contrast OLED cockpit ergonomics.", "Tăng độ rõ nét đồng hồ tốc độ và hỗ trợ hiển thị lái xe ban đêm.", false),
    PASSENGER_TYPING_GUARD("wz_passenger_typing_guard", "wz_passenger_typing_guard_on", Section.UX, "Waze Passenger Input Convenience Guard", "Hỗ trợ ghế phụ nhập địa chỉ nhanh", "Reduces UI friction when a passenger updates route destinations.", "Giảm cản trở giao diện khi người ngồi ghế phụ cần nhập điểm đến.", false),
    AUTO_BRIGHTNESS_DAY_NIGHT("wz_auto_brightness_day_night", "wz_auto_brightness_day_night_on", Section.UX, "Waze Day/Night Auto-Brightness Comfort Boost", "Tự tối ưu độ sáng ngày & đêm", "Balances crisp daytime visibility with glare-free nighttime OLED dimming.", "Cân bằng độ sáng rõ nét ban ngày và dịu mắt chống chói ban đêm.", true),
    HIDE_PARTNER_PROMO_POPUPS("wz_hide_partner_promos", "wz_hide_partner_promos_on", Section.DECLUTTER, "Waze Partner Brand & Gas Promo Popup Hider", "Ẩn pop-up thương hiệu đối tác dọc đường", "Removes partner brand takeover banners and gas-station promotional popups.", "Dọn sạch banner quảng cáo thương hiệu đối tác khi đang xem bản đồ.", true),
    HIGH_VISIBILITY_NIGHT_ROUTE("wz_high_vis_night_route", "wz_high_vis_night_route_on", Section.UX, "Waze High-Visibility Night Route Ergonomics", "Tăng tương phản tuyến đường lái xe đêm", "Combines OLED dark chrome with crisp contrast to reduce eye fatigue on highways.", "Kết hợp nền đen OLED chống chói giúp nhìn rõ tuyến đường cao tốc ban đêm.", true),
    REPORT_MOOD_CLUTTER_HIDER("wz_report_mood_clutter", "wz_report_mood_clutter_on", Section.DECLUTTER, "Waze Map Mood-Avatar & Report Nag Cleaner", "Giữ bản đồ sạch thoáng chỉ báo cảnh báo chính", "Reduces non-essential map popups so hazards, police, and traffic stay front and center.", "Giảm hộp thoại thừa để tập trung vào cảnh báo giao thông quan trọng.", false),
    VOICE_CLARITY_AUDIO_DUCK("wz_voice_clarity_duck", "wz_voice_clarity_duck_on", Section.UX, "Waze Navigation Voice Clarity & Music Guard", "Giữ giọng chỉ đường rõ trên nền nhạc", "Helps keep turn-by-turn voice prompts audible alongside music apps.", "Hỗ trợ giữ âm lượng chỉ đường rõ ràng khi nghe kèm Spotify/SoundCloud.", true),
    LOW_BATTERY_OLED_SAVER("wz_low_battery_oled_saver", "wz_low_battery_oled_saver_on", Section.UX, "Waze Low-Battery Auto-OLED Saver (<20%)", "Tự tiết kiệm pin OLED khi dưới 20%", "Protects remaining battery on long drives by prioritizing dark OLED power saving.", "Tự ưu tiên chế độ tiết kiệm pin OLED khi điện thoại còn dưới 20%.", true),
    HIDE_INBOX_OFFERS_BADGE("wz_hide_inbox_offers_badge", "wz_hide_inbox_offers_badge_on", Section.DECLUTTER, "Waze Inbox Offers & Promo Badge Silencer", "Xóa chấm đỏ hộp thư khuyến mãi", "Suppresses unread promotional offer badges inside the Waze side menu.", "Xóa chấm đỏ hộp thư ưu đãi gây mất tập trung trong menu Waze.", true),
    DISABLE_SUGGESTED_DEST_POPUP("wz_disable_suggested_dest", "wz_disable_suggested_dest_on", Section.DECLUTTER, "Waze Suggested Destination Popup Cleaner", "Tắt gợi ý điểm đến cũ che ô tìm kiếm", "Prevents automatic suggested-destination cards from covering the search bar.", "Không tự bật gợi ý địa điểm cũ che mất khung tìm đường.", false),
    SMOOTH_120HZ_MAP_PANNING("wz_smooth_120hz_map", "wz_smooth_120hz_map_on", Section.UX, "Waze 120Hz Map Panning & Pinch-Zoom Smoothness", "Phóng to/thu nhỏ bản đồ siêu mượt 120Hz", "Locks peak display refresh rate while panning routes and inspecting junctions.", "Giữ tốc độ khung hình tối đa khi kéo bản đồ và xem ngã rẽ.", true),
    TUNNEL_LOW_SIGNAL_UI_GUARD("wz_tunnel_low_signal_guard", "wz_tunnel_low_signal_guard_on", Section.UX, "Waze Tunnel & Weak-GPS Overlay Clarity Guard", "Giữ rõ bản đồ khi qua hầm yếu GPS", "Keeps the map unobstructed and awake when passing through tunnels with weak signal.", "Giữ màn hình sáng rõ, hạn chế hộp thoại che bản đồ khi đi qua hầm.", true),
    HIDE_CALENDAR_PLAN_NAGS("wz_hide_calendar_plan_nags", "wz_hide_calendar_plan_nags_on", Section.DECLUTTER, "Waze Plan-a-Drive & Calendar Sync Nag Hider", "Ẩn thẻ nhắc đồng bộ lịch thừa thãi", "Clears repetitive Plan a Drive and calendar sync reminder cards.", "Xóa các thẻ nhắc đồng bộ lịch và gợi ý chuyến đi không cần thiết.", true),
    CLEAN_ETA_SHARE_URL("wz_clean_eta_share_url", "wz_clean_eta_share_url_on", Section.PRIVACY, "Waze Clean ETA Share Link Sanitizer", "Gỡ tham số theo dõi khi gửi link giờ đến", "Strips unnecessary tracking query parameters when sharing ETA links with family.", "Làm sạch liên kết chia sẻ thời gian đến dự kiến (ETA) cho người thân.", true),
    LONG_TRIP_HEAT_ALERT("wz_long_trip_heat_alert", "wz_long_trip_heat_alert_on", Section.UX, "Waze Charging & Sun-Exposure Heat Alert", "Cảnh báo sớm nóng máy khi vừa sạc vừa lái", "Monitors battery heat during long daytime drives to protect phone health.", "Cảnh báo sớm khi điện thoại gắn taplo vừa sạc vừa chạy nắng gắt.", true),
    HIDE_AUDIO_BANNER_OVERLAP("wz_hide_audio_banner_overlap", "wz_hide_audio_banner_overlap_on", Section.DECLUTTER, "Waze Floating Audio App Banner Cleaner", "Dọn thanh nhạc nổi che góc bản đồ", "Keeps the map viewport clean if you prefer controlling music from your car.", "Giữ góc bản đồ thoáng sạch không bị thanh nhạc nổi che khuất.", false),
    HIDE_RECENT_SEARCH_CLUTTER("wz_hide_recent_search", "wz_hide_recent_search_on", Section.PRIVACY, "Waze Recent Destinations Privacy Cleaner", "Giữ thanh tìm địa chỉ riêng tư gọn gàng", "Reduces visual clutter and recent destination exposure on the search screen.", "Giữ danh sách tìm kiếm địa chỉ gọn gàng và kín đáo hơn.", false),
    HIGHWAY_OLED_ANTIBURNIN("wz_highway_oled_antiburnin", "wz_highway_oled_antiburnin_on", Section.UX, "Waze Highway Long-Drive OLED Anti-Burn-In Dimmer", "Chống lưu ảnh OLED khi chạy đường dài", "Applies subtle low-glare dimming and periodic pixel-shift to protect OLED screens during multi-hour trips.", "Giảm độ chói thanh tĩnh và dịch điểm ảnh vi mô bảo vệ màn hình OLED khi lái xa.", true),
    GEO_URI_SHARE_CONVERTER("wz_geo_uri_share_converter", "wz_geo_uri_share_converter_on", Section.PRIVACY, "Waze Universal RFC 5870 Geo-URI Map Converter", "Chuyển link waze.com/ul sang chuẩn bản đồ geo:", "Converts waze.com/ul?ll=lat,lon links into universal geo:lat,lon?q=lat,lon URIs compatible with Google Maps, OsmAnd, and Organic Maps.", "Chuyển đổi liên kết tọa độ Waze sang chuẩn mở geo:lat,lon tương thích mọi ứng dụng bản đồ.", false),
    MIRRORED_WINDSHIELD_HUD("wz_mirrored_windshield_hud", "wz_mirrored_windshield_hud_on", Section.UX, "Waze Mirrored OLED Windshield HUD Projector", "Máy Chiếu Gương HUD Kính Lái OLED Ban Đêm", "Projects a horizontally mirrored (scaleX = -1f) #000000 OLED night HUD onto your car windshield with burn-in pixel shift and >= 43°C thermal guard.", "Chiếu ngược ngang tốc độ & hướng đi lên kính chắn gió ban đêm trên nền đen #000000 chống lưu ảnh OLED.", false),
    ALERT_DISTANCE_BOOST("wz_alert_distance_boost", "wz_alert_distance_boost_on", Section.UX, "Extended Police & Hazard Alert Distances", "Tăng khoảng cách cảnh báo sớm (Cảnh sát / Tai nạn)", "Doubles native police, speed camera, blocked-lane, and hazard alert trigger distances on both phone and Android Auto.", "Nhân đôi khoảng cách cảnh báo sớm cảnh sát, camera và tai nạn trên cả điện thoại và Android Auto.", false),
    SPEED_CAM_SOUND_ALWAYS("wz_speed_cam_sound_always", "wz_speed_cam_sound_always_on", Section.UX, "Always Play Speed Camera Sound Below Limit", "Luôn kêu cảnh báo Camera tốc độ (mọi tốc độ)", "Forces Waze to play speed camera warning chimes even when driving below the posted speed limit.", "Ép Waze luôn phát âm thanh cảnh báo camera tốc độ ngay cả khi chạy dưới giới hạn.", false),
    AVG_SPEED_ZONE_BAR("wz_avg_speed_zone_bar", "wz_avg_speed_zone_bar_on", Section.UX, "Average Speed Zone & Recommended Speed Bar", "Thanh đo tốc độ trung bình (Average Speed Zone)", "Unlocks the native average speed camera zone progress bar and recommended speed indicator.", "Mở khóa thanh tiến trình vùng camera đo tốc độ trung bình và tốc độ khuyến nghị.", false),
    ENFORCEMENT_FLOCK_ALERTS("wz_enforcement_flock_alerts", "wz_enforcement_flock_alerts_on", Section.UX, "Enforcement, Bus/HOV & Flock Camera Alerts", "Mở khóa cảnh báo Camera phạt nguội & làn xe", "Enables enforcement, bus-lane, HOV/carpool, and mobile-phone camera alerts on the map.", "Bật đầy đủ cảnh báo camera làn xe buýt, HOV, điện thoại và camera giám sát.", false),
    EARLY_LANE_GUIDANCE("wz_early_lane_guidance", "wz_early_lane_guidance_on", Section.UX, "Force Early Lane Guidance", "Hiển thị chỉ dẫn làn đường sớm", "Enables early lane guidance and straight-through lane indicators on highways and junctions.", "Bật chỉ dẫn làn đường sớm và chỉ dẫn đi thẳng qua các nút giao lớn.", false),
    NATIVE_MAP_FPS("wz_native_map_fps", "wz_native_map_fps_on", Section.UX, "Native Map FPS Counter", "Hiển thị bộ đếm FPS bản đồ", "Enables Waze's built-in real-time map rendering FPS overlay.", "Bật bộ đếm khung hình FPS gốc ngay trên bản đồ Waze.", false),
    DISABLE_REROUTE_SUGGESTION("wz_disable_reroute_suggestion", "wz_disable_reroute_suggestion_on", Section.UX, "Disable Auto Reroute & Suggestions", "Tắt tự động đổi lộ trình (Reroute)", "Prevents Waze from automatically accepting or nagging with unsolicited reroute popups.", "Ngăn Waze tự động chấp nhận hoặc bật popup gợi ý đổi đường.", false),
    BRIEF_VOICE_GUIDANCE("wz_brief_voice_guidance", "wz_brief_voice_guidance_on", Section.UX, "Brief Voice Guidance Mode", "Chế độ giọng chỉ đường ngắn gọn", "Unlocks Waze's concise brief voice guidance mode so prompts stay short and crisp.", "Bật chế độ đọc chỉ đường ngắn gọn, tránh nói dài dòng trên đường quen.", false),
    DISABLE_AI_ASSISTANT("wz_disable_ai_assistant", "wz_disable_ai_assistant_on", Section.PRIVACY, "Disable AI Reporting & Google Assistant Mic", "Tắt báo cáo AI & nút micro Google Assistant", "Hides the conversational AI reporting dialog and Google Assistant mic button from the map.", "Ẩn hộp thoại báo cáo AI và nút micro Google Assistant khỏi màn hình bản đồ.", false),
    UNLOCK_ALL_MOODS("wz_unlock_all_moods", "wz_unlock_all_moods_on", Section.UX, "Unlock All Driver Moods & Rank Badges", "Mở khóa toàn bộ Driver Moods & Huy hiệu", "Unlocks all beta, newbie-locked, and exclusive driver moods and rank badges in MoodManager.", "Mở khóa toàn bộ biểu tượng tâm trạng (Mood) ẩn, beta và huy hiệu cấp bậc cao.", false),
    UNIVERSAL_AUDIO_PARTNER("wz_universal_audio_partner", "wz_universal_audio_partner_on", Section.UX, "Universal Audio Partner (YT Music / SoundCloud / Any App)", "Mở khóa mọi app nghe nhạc (YT Music / SoundCloud)", "Allows YouTube Music (including patched/Morphe builds), SoundCloud, Spotify, and any selected media app to connect as a Waze Audio Partner.", "Cho phép YouTube Music (kể cả bản vá Morphe), SoundCloud, Spotify và mọi app nhạc làm đối tác âm thanh Waze.", false),
    AA_ALLOW_ALL_HOSTS("wz_aa_allow_all_hosts", "wz_aa_allow_all_hosts_on", Section.UX, "Allow Any Android Auto Host (AARE / DHU)", "Chấp nhận mọi màn hình xe Android Auto (AARE / DHU)", "Bypasses Android Auto host signature validation in WazeCarAppService so AARE, DHU, and custom head units work seamlessly.", "Bỏ qua kiểm tra chữ ký Host Android Auto để chạy mượt trên AARE, DHU và đầu xe tùy biến.", false),
    AA_INSTRUMENT_CLUSTER("wz_aa_instrument_cluster", "wz_aa_instrument_cluster_on", Section.UX, "Android Auto Instrument Cluster & Smoother Map", "Hỗ trợ màn hình sau vô-lăng & bản đồ xe mượt", "Enables Instrument Cluster turn/ETA/POI projection and smoother Android Auto map rendering.", "Bật hiển thị chỉ đường/ETA lên màn hình sau vô-lăng và làm mượt bản đồ trên xe.", false),
    AA_RECONNECT_KEEPALIVE("wz_aa_reconnect_keepalive", "wz_aa_reconnect_keepalive_on", Section.UX, "Car Reconnect Grace & Keep Waze Alive", "Giữ Waze sống nền & ân hạn kết nối xe", "Prevents Waze from terminating immediately when the car service disconnects or runs in background.", "Giữ Waze sống nền ổn định và tránh mất phiên khi rút cáp/rớt kết nối xe.", false),
    SYSTEM_TTS_NAVIGATION("wz_system_tts_nav", "wz_system_tts_nav_on", Section.UX, "Android System TTS for Navigation", "Dùng giọng đọc hệ thống Android (System TTS)", "Routes Waze navigation prompts through your device's built-in Android TextToSpeech engine.", "Đọc chỉ đường bằng bộ tổng hợp giọng nói hệ thống Android (Google TTS / giọng máy).", false),
    MAP_SKIN_THEME_OVERRIDE("wz_map_skin_theme_override", "wz_map_skin_theme_override_on", Section.UX, "Custom Map Skin & Theme Override", "Tùy biến giao diện bản đồ (Map Skin)", "Applies your chosen Map Skin override (AMOLED / High Contrast / Night) via MapSkinNativeManager.", "Áp dụng giao diện bản đồ tùy chọn (AMOLED / Tương phản cao / Ban đêm) qua MapSkinNativeManager.", false),
    MINIMIZE_SEARCH_BAR("wz_minimize_search_bar", "wz_minimize_search_bar_on", Section.DECLUTTER, "Minimize Map Search Bar & Route Balloons", "Thu gọn thanh tìm kiếm & ẩn bóng lộ trình", "Compacts search bar clutter and hides intrusive floating route balloons on the map.", "Thu gọn thanh tìm kiếm và dọn sạch các bóng thoại lộ trình che bản đồ.", false),
    SKIP_RESUME_DRIVE("wz_skip_resume_drive", "wz_skip_resume_drive_on", Section.DECLUTTER, "Skip Resume Drive & Onboarding Prompts", "Bỏ qua hộp thoại Tiếp tục chuyến đi (Resume Drive)", "Silences the Resume Drive popup and repetitive onboarding consent nags on launch.", "Tắt hộp thoại hỏi tiếp tục chuyến đi cũ và các màn hình nhắc đồng ý khi mở app.", false),
    PIP_NAVIGATION("wz_pip_navigation", "wz_pip_navigation_on", Section.UX, "Picture-in-Picture (PiP) Navigation Mode", "Chế độ cửa sổ nổi thu nhỏ (Picture-in-Picture)", "Automatically enters compact Picture-in-Picture mode when pressing Home during active Waze sessions.", "Tự động thu nhỏ Waze thành cửa sổ nổi PiP khi bấm Home trong lúc dẫn đường.", false),
    BROADCAST_NAV_DATA("wz_broadcast_nav_data", "wz_broadcast_nav_data_on", Section.UX, "Broadcast Navigation Data & Alerts", "Phát dữ liệu dẫn đường ra ứng dụng ngoài", "Broadcasts turn guidance updates via app.zaxor.waze.NAVIGATION_UPDATE for Tasker, HUDs, and external apps.", "Phát tín hiệu chỉ đường qua Intent app.zaxor.waze.NAVIGATION_UPDATE cho Tasker và app ngoài.", false),
    SPEEDOMETER_PRO_GEARSLIP("wz_speedometer_pro_gearslip", "wz_speedometer_pro_gearslip_on", Section.UX, "Speedometer Pro, Alert Pins & Gearslip Unlock", "Mở khóa Speedometer Pro & tương tác khi đang chạy", "Unlocks Gearslip driving-speed UI locks so passengers can interact freely and boosts speedometer visibility.", "Mở khóa giới hạn thao tác khi xe đang chạy (Gearslip) và tối ưu hiển thị đồng hồ tốc độ.", false);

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

    WazePatchFeature(String id, String prefKey, Section section,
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
