// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutPatchFeature.java
// Java / Android API 26+ / 80 CapCut X0R Toggleable Features (1-to-1 sync with CapCutFeatureId.ALL; 81 total patches incl. Settings Menu)

package app.zaxor.extension.capcut;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public enum CapCutPatchFeature {
    // --- Timeline & Editing Ergonomics (14) ---
    KEEP_SCREEN_ON_EDITOR(
            "keep_screen_on_editor", Section.EDITOR, true, false,
            "Keep screen on in editor", "Giữ màn hình luôn sáng khi dựng phim",
            "Holds FLAG_KEEP_SCREEN_ON inside Editor, Timeline, Preview, and Export screens so edits never sleep.",
            "Giữ màn hình sáng liên tục trong trình dựng phim, xem trước và xuất video."
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate", Section.EDITOR, true, false,
            "120Hz / adaptive high refresh rate", "Tần số quét cao 120Hz mượt mà",
            "Requests the highest supported display refresh rate (90/120/144Hz) for ultra-fluid timeline scrubbing.",
            "Ưu tiên tần số quét cao nhất (90/120/144Hz) giúp kéo timeline siêu mượt."
    ),
    EDITOR_BACK_GUARD(
            "editor_back_guard", Section.EDITOR, true, false,
            "Accidental-exit editor back guard", "Chống thoát nhầm khi đang dựng phim",
            "Requires double-back inside Editor and Export windows so edge-swipes never abort edits or renders.",
            "Yêu cầu bấm Back 2 lần khi đang ở trình dựng hoặc xuất video để tránh thoát nhầm."
    ),
    EXPORT_WAKELOCK_CHIME(
            "export_wakelock_chime", Section.EDITOR, true, false,
            "Export wake-lock & completion chime", "Giữ thức khi xuất & báo xong",
            "Tracks active export duration, keeps screen awake during renders, and triggers a gentle completion pulse.",
            "Theo dõi thời lượng xuất video, giữ sáng màn hình và báo nhẹ khi xuất xong."
    ),
    EDITOR_ORIENTATION_LOCK(
            "editor_orientation_lock", Section.EDITOR, false, false,
            "Editor orientation & landscape lock", "Khóa xoay ngang/dọc trình dựng",
            "Locks Editor windows to Portrait, Landscape, or Sensor Landscape for wide multi-track timelines.",
            "Khóa hướng dọc hoặc ngang cho trình dựng phim để kéo nhiều track thoải mái hơn."
    ),
    DISABLE_HAPTICS(
            "disable_haptics", Section.EDITOR, false, false,
            "Disable haptic feedback", "Tắt rung phản hồi xúc giác",
            "Silences View haptic feedback and Vibrator pulses during repetitive timeline scrubbing and trimming.",
            "Tắt phản hồi rung khi kéo cắt ghép timeline để tiết kiệm pin và đỡ mỏi tay."
    ),
    AMOLED_EDITOR_CANVAS(
            "amoled_editor_canvas", Section.EDITOR, true, false,
            "AMOLED pure black editor canvas", "Nền đen thuần AMOLED cho trình dựng",
            "Applies pure #000000 OLED window, status bar, and navigation bar chrome across dark editor screens.",
            "Áp dụng nền đen tuyền #000000 chuẩn OLED cho thanh trạng thái và khung trình dựng."
    ),
    OLED_NIGHT_DIMMER(
            "oled_night_dimmer", Section.EDITOR, true, false,
            "Color-grading safe OLED night dimmer", "Lọc dịu mắt ban đêm (An toàn chỉnh màu)",
            "Adjustable night screen filter that automatically pauses inside Editor/Preview so color grading stays accurate.",
            "Bộ lọc giảm chói ban đêm tự động tạm tắt trong khung chỉnh màu để không lệch tông màu."
    ),
    OUTDOOR_BRIGHTNESS_BOOST(
            "outdoor_brightness_boost", Section.EDITOR, false, false,
            "Outdoor preview brightness boost", "Tăng sáng khung xem trước ngoài trời",
            "Raises window brightness inside Editor and Preview screens and restores system brightness on exit.",
            "Tự tăng độ sáng khi xem trước video ngoài trời và trả về độ sáng hệ thống khi thoát."
    ),
    FRAMING_SAFE_ZONE_GRID(
            "framing_safe_zone_grid", Section.EDITOR, false, false,
            "Framing & social safe-zone grid overlay", "Lưới bố cục & vùng an toàn TikTok/Reels",
            "Touch-passthrough preview-only Rule of Thirds & 9:16 social HUD safe-zone guide (never baked into exports).",
            "Hiển thị lưới 1/3 và khung vùng an toàn 9:16 chỉ để căn bố cục (không dính vào video xuất)."
    ),
    DEFAULT_STARTUP_EDIT_TAB(
            "default_startup_edit_tab", Section.EDITOR, false, false,
            "Default startup tab (Projects / Edit)", "Mở thẳng tab Dự án khi khởi động",
            "Opens CapCut directly into the local Edit/Projects workspace instead of Discover/Template feeds.",
            "Mở thẳng vào không gian Dự án/Chỉnh sửa thay vì màn hình Mẫu gợi ý."
    ),
    CLEAN_HOME_BADGES(
            "clean_home_badges", Section.EDITOR, false, false,
            "Clean Home badges & red dots", "Ẩn chấm đỏ thông báo thừa",
            "Hides distracting unread red dots and promotional counters on navigation tabs.",
            "Ẩn các chấm đỏ và bộ đếm thông báo gây mất tập trung trên thanh điều hướng."
    ),
    ASPECT_RATIO_CINEMA_MATTE(
            "aspect_ratio_cinema_matte", Section.EDITOR, false, false,
            "Cinema aspect-ratio preview matte", "Khung tỉ lệ điện ảnh (2.39:1 / 1.85:1 / 4:5)",
            "Touch-passthrough preview letterbox/pillarbox matte guide (2.39:1, 1.85:1, 4:5, 1:1) inside Editor — never baked into exports.",
            "Hiển thị khung căn tỉ lệ điện ảnh (2.39:1, 1.85:1, 4:5, 1:1) chỉ xem trước khi dựng phim, không dính vào video xuất."
    ),
    WHITE_BALANCE_REF_PILL(
            "white_balance_ref_pill", Section.EDITOR, false, false,
            "Color-grading 18% gray & D65 reference bar", "Thanh chuẩn xám 18% & trắng D65 chỉnh màu",
            "Compact non-interactive neutral black / 18% middle-gray / D65 white swatch tucked at top of Editor for mobile color grading.",
            "Thanh mẫu chuẩn đen / xám 18% / trắng D65 gọn gàng ở mép trên trình dựng để căn cân bằng trắng khi chỉnh màu."
    ),
    CINEMA_MATTE_GUIDES(
            "cinema_matte_guides", Section.EDITOR, false, false,
            "Cinema 2.39:1 & 4:5 aspect matte guides", "Khung viền tỷ lệ điện ảnh 2.39:1",
            "Touch-passthrough preview-only 2.39:1 anamorphic framing lines inside Editor (never baked into exports).",
            "Hiển thị khung căn bố cục điện ảnh 2.39:1 trong khung xem trước (không dính vào video xuất)."
    ),
    GOLDEN_RATIO_OVERLAY(
            "golden_ratio_overlay", Section.EDITOR, false, false,
            "Golden ratio & center crosshair overlay", "Lưới tỷ lệ vàng & tâm căn chỉnh",
            "Touch-passthrough preview-only Fibonacci golden-ratio grid and center crosshair guide inside Editor.",
            "Hiển thị lưới tỷ lệ vàng Fibonacci và tâm căn chỉnh trực tiếp trong khung dựng phim."
    ),
    WORKSPACE_QUICK_PRESETS(
            "workspace_quick_presets", Section.EDITOR, true, false,
            "Workspace quick presets", "Chế độ không gian dựng phim nhanh",
            "Enables 1-tap studio workspace preset switching (Creator, Color-Safe, Privacy, Battery) with Undo.",
            "Chuyển nhanh bộ cấu hình dựng phim (Sáng tạo, Chỉnh màu, Riêng tư, Tiết kiệm pin) kèm Hoàn tác."
    ),
    OFFLINE_EDITING_BANNER(
            "offline_editing_banner", Section.EDITOR, true, false,
            "Offline editing status badge", "Huy hiệu trạng thái dựng phim offline",
            "Shows a subtle non-blocking corner badge inside Editor when editing without network connection.",
            "Hiển thị huy hiệu góc gọn nhẹ trong trình dựng khi thiết bị đang ngoại tuyến."
    ),

    // --- Drafts, Projects & Storage (13) ---
    PROJECT_NOTES_VAULT(
            "project_notes_vault", Section.DRAFTS, true, false,
            "Local project notes & shot-list vault", "Sổ kịch bản & ghi chú timecode cục bộ",
            "Offline per-project script, teleprompter cues, timecode markers, and shot checklist with JSON export.",
            "Lưu kịch bản, mốc timecode và danh sách cảnh quay hoàn toàn offline kèm xuất JSON."
    ),
    DRAFT_METADATA_INSPECTOR(
            "draft_metadata_inspector", Section.DRAFTS, true, false,
            "On-device draft metadata inspector", "Soi thông số dự án nháp trên máy",
            "Read-only symlink-safe scanner of local Projects/ displaying disk footprint, counts, and missing assets.",
            "Quét an toàn thư mục dự án nháp cục bộ để xem dung lượng, số media và cảnh báo file thiếu."
    ),
    SAFE_DRAFT_BACKUP_EXPORT(
            "safe_draft_backup_export", Section.DRAFTS, true, false,
            "Safe local draft backup & export", "Sao lưu metadata dự án nháp (ZIP)",
            "Exports local draft metadata and creator notes as a timestamped ZIP archive using non-root private storage.",
            "Xuất bản sao lưu metadata dự án và ghi chú thành file ZIP an toàn không cần root."
    ),
    GRANULAR_STORAGE_CLEANER(
            "granular_storage_cleaner", Section.DRAFTS, true, false,
            "Granular storage & cache cleaner", "Dọn bộ nhớ đệm thông minh (Bảo vệ nháp)",
            "Analyzes and clears Thumbnail, Gecko, and Scratch caches while strictly protecting Projects/ user drafts.",
            "Dọn sạch cache ảnh thu nhỏ, web và file tạm trong khi khóa bảo vệ tuyệt đối thư mục Projects/."
    ),
    NOMEDIA_CACHE_GUARD(
            "nomedia_cache_guard", Section.DRAFTS, true, false,
            "Prevent Gallery temp-cache pollution (.nomedia)", "Chống rác ảnh tạm vào Thư viện (.nomedia)",
            "Maintains .nomedia markers inside CapCut external temp caches so preview frames never flood Gallery.",
            "Tự tạo tệp .nomedia trong thư mục cache tạm để khung xem trước không làm rác Thư viện ảnh."
    ),
    PRE_EXPORT_STORAGE_GUARD(
            "pre_export_storage_guard", Section.DRAFTS, true, false,
            "Pre-export low-storage safety guard", "Cảnh báo thiếu bộ nhớ trước khi xuất",
            "Checks free device storage via StatFs before rendering and warns early when space drops below 1.5 GB.",
            "Kiểm tra dung lượng trống trước khi xuất video để tránh lỗi hết bộ nhớ ở 99%."
    ),
    EXPORT_THERMAL_MONITOR(
            "export_thermal_monitor", Section.DRAFTS, true, false,
            "Thermal throttling monitor during export", "Cảnh báo quá nhiệt khi xuất video",
            "Monitors Android PowerManager thermal status (API 29+) during long renders to warn before throttling.",
            "Theo dõi trạng thái nhiệt độ máy khi render video dài và cảnh báo sớm khi máy nóng."
    ),
    EDIT_SESSION_TIMER(
            "edit_session_timer", Section.DRAFTS, false, false,
            "Edit session timer & eye-rest reminder", "Đồng hồ phiên dựng & nhắc nghỉ mắt",
            "Tracks local editing session duration and surfaces gentle 45/60/90-minute eye-rest reminders.",
            "Đo thời gian ngồi dựng phim cục bộ và nhắc nghỉ mắt nhẹ nhàng theo mốc 45/60/90 phút."
    ),
    REMOVE_EXTRA_LANGUAGE_ASSETS(
            "remove_extra_language_assets", Section.DRAFTS, false, true,
            "Remove extra language assets", "Gỡ gói ngôn ngữ thừa (Giảm dung lượng APK)",
            "Build-time slimmer pruning unused assets/locales/*.json while preserving English and chosen locales.",
            "Gỡ bỏ các file assets/locales/*.json không dùng lúc vá để giảm kích thước APK."
    ),
    REMOVE_UNUSED_AD_NATIVE_LIB(
            "remove_unused_ad_native_lib", Section.DRAFTS, false, true,
            "Remove unused native ad crash library", "Gỡ thư viện quảng cáo gốc thừa",
            "Build-time slimmer zeroing libapplovin-native-crash-reporter.so without breaking editing codecs.",
            "Vô hiệu hóa thư viện ad-SDK libapplovin-native-crash-reporter.so mà không ảnh hưởng codec."
    ),
    EXPORT_BATTERY_GUARD(
            "export_battery_guard", Section.DRAFTS, true, false,
            "Pre-export low-battery safety guard", "Cảnh báo pin yếu trước khi xuất video",
            "Checks battery percentage & charging status before rendering and warns early below 15% unplugged to prevent mid-export shutdown.",
            "Kiểm tra mức pin và trạng thái sạc trước khi render, cảnh báo sớm dưới 15% để tránh sập nguồn hỏng dự án."
    ),
    AUTO_TRIM_CACHE_ON_BG(
            "auto_trim_cache_on_bg", Section.DRAFTS, false, false,
            "Auto-trim temp cache on background", "Tự dọn cache tạm khi ẩn app (>512 MB)",
            "Automatically trims scratch/thumbnail caches on background exit when exceeding threshold while strictly protecting Projects/ drafts.",
            "Tự động giải phóng cache tạm khi thoát nền nếu vượt ngưỡng 512 MB trong khi vẫn khóa bảo vệ thư mục Projects/."
    ),
    PINNED_PROJECTS_LEDGER(
            "pinned_projects_ledger", Section.DRAFTS, true, false,
            "Pinned projects & tag ledger", "Ghim & phân loại dự án ưu tiên",
            "Lets you pin favorite local CapCut drafts to the top of Draft Inspector with persistent JSON backup support.",
            "Cho phép ghim các dự án CapCut đang làm dở lên đầu bảng Soi dự án và sao lưu cùng JSON."
    ),
    DRAFT_HEALTH_VERIFIER(
            "draft_health_verifier", Section.DRAFTS, true, false,
            "Local draft health verifier", "Kiểm tra sức khỏe dự án nháp cục bộ",
            "Verifies local Projects/ folders read-only for intact metadata JSON files and flags empty/broken drafts.",
            "Kiểm tra an toàn thư mục dự án nháp cục bộ để phát hiện sớm tệp metadata bị thiếu hoặc hỏng."
    ),
    AUTO_SNAPSHOT_DRAFTS(
            "auto_snapshot_drafts", Section.DRAFTS, false, false,
            "Auto-snapshot draft metadata backups", "Tự sao lưu snapshot metadata dự án",
            "Creates rolling (max 5) metadata ZIP backups on editor close (every 30 min) in private app storage.",
            "Tự động tạo tối đa 5 bản sao lưu ZIP metadata nháp mỗi 30 phút khi đóng trình dựng."
    ),
    PROJECT_STORAGE_BREAKDOWN(
            "project_storage_breakdown", Section.DRAFTS, true, false,
            "Project & cache storage breakdown", "Phân tích tỷ trọng bộ nhớ dự án",
            "Computes ranked project sizes, cache ratio, and remaining free space inside Draft Inspector.",
            "Thống kê chi tiết tỷ trọng dung lượng từng dự án nháp, bộ nhớ đệm và dung lượng trống."
    ),
    PRE_EXPORT_CHECKLIST(
            "pre_export_checklist", Section.DRAFTS, false, false,
            "Pre-export readiness checklist summary", "Tóm tắt kiểm tra nhanh trước khi xuất",
            "Displays storage, thermal, and battery readiness summary upon entering Export screens.",
            "Hiển thị nhanh tình trạng bộ nhớ, nhiệt độ và pin ngay khi vào màn hình xuất video."
    ),
    EXPORT_HISTORY_LOG(
            "export_history_log", Section.DRAFTS, true, false,
            "Local export render history log", "Nhật ký lịch sử thời gian xuất video",
            "Records local export durations and timestamps (zero PII or paths) inside CapCut X0R.",
            "Lưu lịch sử thời lượng xuất video hoàn toàn cục bộ ngay trong CapCut X0R."
    ),
    LOW_BATTERY_EXPORT_WARNING(
            "low_battery_export_warning", Section.DRAFTS, true, false,
            "Low-battery export safety warning", "Cảnh báo pin yếu trước khi xuất video",
            "Warns before starting heavy renders if battery is at or below 20% and not charging.",
            "Cảnh báo sớm khi pin dưới 20% chưa cắm sạc để tránh sập nguồn giữa chừng lúc xuất."
    ),

    // --- Audio, Playback & Monitoring (5) ---
    HEADPHONE_DISCONNECT_AUTOPAUSE(
            "headphone_disconnect_autopause", Section.AUDIO, true, false,
            "Headphone disconnect auto-pause", "Tự dừng phát khi rút tai nghe",
            "Listens to ACTION_AUDIO_BECOMING_NOISY (API 33+ NOT_EXPORTED) to pause previews if headphones unplug.",
            "Tự động tạm dừng phát tiếng ngay khi tai nghe bị ngắt kết nối để tránh phát ra loa ngoài."
    ),
    EAR_HEALTH_VOLUME_GUARD(
            "ear_health_volume_guard", Section.AUDIO, false, false,
            "Studio ear-health volume safety guard", "Bảo vệ thính lực khi đeo tai nghe",
            "Clamps headphone media volume to a safe studio threshold (default 75%) when entering Editor/Preview.",
            "Giới hạn âm lượng tai nghe ở ngưỡng an toàn (mặc định 75%) khi vào phòng dựng phim."
    ),
    PREVIEW_LOUDNESS_MONITOR(
            "preview_loudness_monitor", Section.AUDIO, false, false,
            "Audio preview loudness monitor", "Tăng âm lượng nghe thử (Không đổi file xuất)",
            "Session-local LoudnessEnhancer (+0 to +900 mB) for monitoring quiet speech without altering exported gain.",
            "Khuếch đại âm thanh nghe thử tại chỗ (tối đa +900 mB) mà không làm méo âm lượng video xuất."
    ),
    BLUETOOTH_A2DP_LATENCY_BADGE(
            "bluetooth_a2dp_latency_badge", Section.AUDIO, true, false,
            "Bluetooth A2DP latency awareness badge", "Cảnh báo độ trễ tai nghe Bluetooth A2DP",
            "Detects active Bluetooth A2DP audio output on entering Editor and warns about 100-250ms beat-sync lag.",
            "Phát hiện tai nghe Bluetooth A2DP khi dựng phim để cảnh báo độ trễ nhịp âm thanh 100-250ms."
    ),
    BACKGROUND_PREVIEW_AUTOPAUSE(
            "background_preview_autopause", Section.AUDIO, true, false,
            "Auto-pause preview on app background", "Tự dừng phát khi ẩn ứng dụng",
            "Pauses active preview playback cleanly when switching away from CapCut to another app.",
            "Tự động tạm dừng âm thanh xem trước khi chuyển sang ứng dụng khác."
    ),

    // --- Privacy, Network & Anti-Clutter (11) ---
    BLOCK_TELEMETRY_TRACKERS(
            "block_telemetry_trackers", Section.PRIVACY, true, false,
            "Block telemetry & trackers", "Chặn theo dõi & telemetry nâng cao",
            "Disables analytics/tracking SDKs (AppMeasurement, AppsFlyer, AppLog, APM, Pitaya) while preserving core signing and cloud.",
            "Chặn các SDK theo dõi (AppLog, AppsFlyer, APM, Pitaya) nhưng giữ nguyên dịch vụ đăng nhập & đám mây."
    ),
    ALLOW_FUNCTIONAL_HOSTS(
            "allow_functional_hosts", Section.PRIVACY, true, false,
            "Allow functional network hosts", "Bảo vệ kết nối máy chủ CapCut chính thức",
            "Allowlists official CapCut, EffectPlatform, and asset CDN domains against Helios HTTP 410 drops while excluding telemetry subdomains.",
            "Đảm bảo các tên miền máy chủ CapCut & kho hiệu ứng chính thức không bị Helios chặn nhầm (lỗi 410)."
    ),
    USE_ALTERNATE_API_ENDPOINTS(
            "use_alternate_api_endpoints", Section.PRIVACY, false, true,
            "Use alternate API endpoints (v2-boot)", "Dùng máy chủ API dự phòng v2-boot",
            "Build-time opt-in routing CapCut's 4 official functional API hosts to -v2-boot.capcutapi.com for congested networks.",
            "Chuyển 4 máy chủ API chức năng chính thức sang tuyến v2-boot khi mạng bị nghẽn."
    ),
    VPN_PROXY_COMPATIBILITY(
            "vpn_proxy_compatibility", Section.PRIVACY, false, false,
            "VPN & proxy compatibility", "Tương thích VPN & Proxy mượt mà",
            "Suppresses false VPN/proxy warnings (isWifiProxy, checkIsVpnOn, hasTransport) while preserving real network routing.",
            "Loại bỏ cảnh báo giả khi bật VPN/Proxy bảo mật mà không can thiệp định tuyến mạng."
    ),
    SUPPRESS_LOGIN_NAGS(
            "suppress_login_nags", Section.PRIVACY, false, false,
            "Suppress cold-start & export login nags", "Ẩn bảng nhắc đăng nhập khi mở & xuất",
            "Suppresses repetitive cold-start and post-export login prompts while keeping real account login 100% functional.",
            "Ẩn hộp thoại giục đăng nhập lặp lại nhưng vẫn giữ nguyên chức năng đăng nhập tài khoản thật."
    ),
    HIDE_STARTUP_SPLASH_ADS(
            "hide_startup_splash_ads", Section.PRIVACY, false, false,
            "Hide startup splash ads", "Ẩn quảng cáo màn hình chờ khởi động",
            "Skips non-reward cold/hot startup splash ads while strictly preserving rewarded ads and paid entitlements.",
            "Bỏ qua quảng cáo màn hình chờ mở app (giữ nguyên toàn bộ luồng bản quyền & tài khoản)."
    ),
    SANITIZE_SHARED_LINKS(
            "sanitize_shared_links", Section.PRIVACY, true, false,
            "Sanitize shared & copied links", "Làm sạch tham số theo dõi trong link",
            "Strips utm_*, fbclid, tt_from, share_app_id, u_code, and sec_uid tracking params from shared/copied links.",
            "Tự động gỡ mã theo dõi (utm_*, fbclid, tt_from, u_code...) khi chia sẻ hoặc sao chép liên kết."
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock", Section.PRIVACY, false, false,
            "Biometric & PBKDF2 PIN App Lock", "Khóa ứng dụng vân tay & mã PIN bảo mật",
            "Protects private video drafts with Android BiometricPrompt + salted 100k PBKDF2-HMAC-SHA256 PIN and lockout.",
            "Bảo vệ dự án video riêng tư bằng sinh trắc học hoặc mã PIN băm PBKDF2 chống dò mật khẩu."
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield", Section.PRIVACY, false, false,
            "Privacy Recents shield (FLAG_SECURE)", "Ẩn màn hình đa nhiệm (FLAG_SECURE)",
            "Applies per-window FLAG_SECURE to mask unreleased edits in Android Recents and block unauthorized screenshots.",
            "Che mờ khung xem trước dự án chưa phát hành trong màn hình đa nhiệm Android."
    ),
    STRICT_PRIVACY_CLIPBOARD(
            "strict_privacy_clipboard", Section.PRIVACY, false, false,
            "Sensitive clipboard flag & auto-clear", "Ẩn nội dung sao chép nhạy cảm (API 33+)",
            "Marks sensitive clipboard exports with Android 13+ EXTRA_IS_SENSITIVE so system clipboard previews never leak backup data.",
            "Gắn cờ EXTRA_IS_SENSITIVE (Android 13+) để khung xem trước bộ nhớ tạm không làm lộ dữ liệu sao lưu."
    ),

    // --- System, Diagnostics & Coexistence (8) ---
    SCOPE_CLONE_DEEPLINKS(
            "scope_clone_deeplinks", Section.SYSTEM, true, false,
            "Scope internal deep links to own package", "Khóa liên kết nội bộ trong bản cài song song",
            "Scopes internal capcut:// intents to this app's package ID so side-by-side clones never spam Android's 'Open with' chooser.",
            "Định tuyến liên kết nội bộ capcut:// về đúng gói CapCut X0R để bản cài song song không bị bật bảng chọn 'Mở bằng'."
    ),
    SUPPRESS_FORCED_UPDATE_POPUPS(
            "suppress_forced_update_popups", Section.SYSTEM, true, false,
            "Suppress forced update popups", "Chặn thông báo bắt ép cập nhật",
            "Prevents server-driven forced upgrade dialogs from interrupting active editing sessions.",
            "Ngăn hộp thoại ép cập nhật phiên bản làm gián đoạn quá trình dựng phim."
    ),
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill", Section.SYSTEM, true, false,
            "Floating X0R quick-access pill", "Nút nổi X0R truy cập nhanh",
            "Draggable DecorView pill with saved position and edge-snap (zero overlay permission, auto-hides in preview).",
            "Nút nổi X0R kéo thả lưu vị trí không cần quyền vẽ đè hệ thống."
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs", Section.SYSTEM, true, false,
            "Global crash handler & redacted logs", "Ghi nhận sự cố tự ẩn dữ liệu nhạy cảm",
            "Installs non-root CrashGuard UncaughtExceptionHandler + API 30+ exit diagnostics with automatic Safe Mode.",
            "Tự động ghi log sự cố đã che thông tin nhạy cảm và kích hoạt Chế độ An toàn nếu văng liên tiếp."
    ),
    DRAFT_CRASH_RECOVERY_NOTICE(
            "draft_crash_recovery_notice", Section.SYSTEM, true, false,
            "Draft crash recovery notice", "Cảnh báo khôi phục nháp sau sự cố",
            "Tracks active editing sessions and surfaces an immediate recovery banner if the prior session terminated abnormally.",
            "Ghi nhớ phiên dựng phim đang mở và hiện thông báo hỗ trợ khôi phục ngay sau sự cố bất thường."
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates", Section.SYSTEM, false, true,
            "Disable Play Store auto-updates", "Chặn Google Play tự ghi đè bản vá",
            "Build-time versionCode bump to Int.MAX_VALUE while answering the real versionCode on in-app PackageInfo queries.",
            "Ngăn CH Play tự động cập nhật đè lên bản CapCut X0R trong khi vẫn báo đúng mã phiên bản nội bộ."
    ),
    CUSTOM_LAUNCHER_APP_NAME(
            "custom_launcher_app_name", Section.SYSTEM, false, true,
            "Custom launcher app name", "Đổi tên hiển thị ngoài màn hình chính",
            "Build-time manifest patch customizing the launcher display label (default 'CapCut X0R').",
            "Tùy chỉnh tên ứng dụng ngoài màn hình chính (mặc định 'CapCut X0R')."
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name", Section.SYSTEM, false, true,
            "Change package name (Side-by-side install)", "Đổi tên gói (Cài song song bản gốc)",
            "Renames package ID, custom permissions, and ContentProvider authorities so CapCut X0R coexists with stock CapCut.",
            "Đổi mã gói và quyền/provider để cài CapCut X0R song song mượt mà cạnh bản gốc."
    ),
    MONOCHROME_LUMA_CHECK(
            "monochrome_luma_check", Section.EDITOR, false, false,
            "B&W luminance contrast check mode", "Chế độ kiểm tra tương phản đen trắng",
            "Applies a GPU grayscale layer on Editor/Preview screens for exposure and luminance inspection (never baked into exports).",
            "Bật lớp xem đen trắng tăng tốc phần cứng trong trình dựng để soi độ tương phản và phơi sáng (không ghi vào file xuất)."
    ),
    CUSTOM_UI_FONT_SCALE(
            "custom_ui_font_scale", Section.EDITOR, false, false,
            "Custom UI font scale for dense timelines", "Tùy chỉnh cỡ chữ cho timeline dày đặc",
            "Scales CapCut interface font size cleanly between 85% and 125% without altering system font settings.",
            "Điều chỉnh tỷ lệ chữ trong giao diện CapCut từ 85% đến 125% cho dễ đọc trên màn hình nhỏ."
    ),
    RENDER_SESSION_LEDGER(
            "render_session_ledger", Section.DRAFTS, true, false,
            "Offline editing & render session ledger", "Sổ thống kê phiên dựng & xuất ngoại tuyến",
            "Tracks daily offline editing sessions, cumulative timeline minutes, and completed render timings locally.",
            "Theo dõi số phiên dựng, tổng phút chỉnh sửa và thời gian xuất video hằng ngày hoàn toàn trên máy."
    ),
    PER_APP_PROXY_ROUTER(
            "per_app_proxy_router", Section.PRIVACY, false, false,
            "Per-app HTTP & SOCKS5 proxy router", "Bộ định tuyến Proxy HTTP & SOCKS5 riêng",
            "Routes in-app Java HTTP/SOCKS5 traffic through your custom proxy host/port while bypassing localhost without root.",
            "Định tuyến lưu lượng mạng HTTP/SOCKS5 trong CapCut qua proxy riêng mà không cần quyền root."
    ),
    TIMELINE_PRECISION_SCRUB(
            "timeline_precision_scrub", Section.EDITOR, false, false,
            "Timeline precision scrub multiplier", "Tỉ lệ kéo timeline siêu mịn từng khung hình",
            "Applies a configurable fine-scrubbing horizontal touch scale (0.25x-0.75x) over the Editor timeline for frame-accurate playhead alignment.",
            "Giảm tốc độ kéo ngang (0.25x-0.75x) trên vùng timeline trong trình dựng để căn đầu phát chính xác từng khung hình."
    ),
    COMPACT_MULTITRACK_DENSITY(
            "compact_multitrack_density", Section.EDITOR, false, false,
            "Compact multi-track timeline density", "Thu gọn khoảng đệm timeline đa track",
            "Tightens vertical padding on Editor timeline containers to view more tracks simultaneously and restores original padding cleanly when off.",
            "Thu gọn khoảng đệm dọc các vùng chứa timeline để xem cùng lúc nhiều lớp video và âm thanh hơn, khôi phục nguyên trạng khi tắt."
    ),
    PREVIEW_SPEED_PRESETS(
            "preview_speed_presets", Section.EDITOR, false, false,
            "Preview playback speed quick presets (0.25x-4x)", "Chuyển nhanh tốc độ xem trước (0.25x-4x)",
            "Persists and cycles local preview playback speed presets (0.25x, 0.5x, 1.0x, 1.5x, 2.0x, 4.0x) inside Editor.",
            "Lưu và chuyển nhanh các mức tốc độ xem trước (0.25x, 0.5x, 1.0x, 1.5x, 2.0x, 4.0x) ngay trong trình dựng."
    ),
    PREVIEW_AB_LOOP_REGION(
            "preview_ab_loop_region", Section.EDITOR, false, false,
            "Preview A-B loop region controller", "Vùng lặp xem trước A-B theo mốc thời gian",
            "Manages local In/Out (A-B) timecode loop range markers inside Editor for focused timing and color review.",
            "Quản lý mốc đầu-cuối (A-B) cục bộ trong trình dựng để lặp lại đoạn ngắn khi căn nhịp và chỉnh màu."
    ),
    COLORBLIND_WAVEFORM_PALETTE(
            "colorblind_waveform_palette", Section.EDITOR, false, false,
            "Color-blind safe waveform & marker palette", "Bảng màu sóng âm & mốc thân thiện người mù màu",
            "Applies Okabe-Ito deuteranopia and protanopia-safe highlight tokens across Editor overlays, guides, and audio markers.",
            "Áp dụng bảng màu Okabe-Ito an toàn cho người mù màu đỏ-lục lên lưới căn chỉnh, mốc timeline và cảnh báo âm thanh."
    ),
    HIGH_CONTRAST_TIMELINE_A11Y(
            "high_contrast_timeline_a11y", Section.EDITOR, false, false,
            "High-contrast timeline accessibility mode", "Chế độ timeline tương phản cao chuẩn trợ năng",
            "Boosts Editor playhead hairline, timeline border contrast, and overlay labels to WCAG AAA (>7:1) on bright displays.",
            "Tăng độ tương phản đường phát, viền timeline và nhãn lớp phủ lên chuẩn WCAG AAA (>7:1) giúp dễ nhìn ngoài trời."
    ),
    KEYBOARD_STYLUS_SHORTCUTS(
            "keyboard_stylus_shortcuts", Section.EDITOR, false, false,
            "Keyboard & stylus editing shortcuts bridge", "Cầu nối phím tắt bàn phím rời & bút stylus",
            "Maps hardware keyboard and stylus keys (Space, J, K, L, Left, Right) inside Editor windows while never hijacking text inputs.",
            "Ánh xạ phím bàn phím rời và bút stylus (Space, J, K, L, Trái, Phải) trong trình dựng mà không cản trở nhập chữ."
    ),
    PROJECT_FOLDER_TAGS(
            "project_folder_tags", Section.DRAFTS, true, false,
            "Local project folder & tag organizer", "Phân loại thư mục & thẻ dự án cục bộ",
            "Organizes large draft libraries with local JSON folders and tags inside CapCut X0R (non-destructive, zero cloud mutation).",
            "Sắp xếp kho dự án nháp lớn bằng nhóm thư mục và thẻ JSON cục bộ trong CapCut X0R (không sửa đám mây)."
    ),
    DUPLICATE_CLIP_DETECTOR(
            "duplicate_clip_detector", Section.DRAFTS, true, false,
            "Media bin duplicate-clip detector", "Phát hiện clip trùng lặp trong thư mục media",
            "Scans local draft and media folders read-only by file size + partial SHA-256 hash (symlink-safe) to flag duplicate imports.",
            "Quét an toàn (chống symlink, chỉ đọc) thư mục media theo dung lượng và mã băm SHA-256 đầu/cuối để phát hiện clip trùng."
    ),
    THUMBNAIL_CACHE_BUDGET(
            "thumbnail_cache_budget", Section.DRAFTS, false, false,
            "Thumbnail cache budget & memory limiter", "Giới hạn dung lượng cache ảnh thu nhỏ",
            "Enforces a configurable MB cap on thumbnail caches and evicts oldest thumbnails first on trim-memory while protecting Projects/.",
            "Áp dụng trần dung lượng cho cache ảnh thu nhỏ và tự xóa tệp cũ nhất khi thiếu RAM, vẫn bảo vệ tuyệt đối Projects/."
    ),
    LOW_MEM_RENDER_OOM_SHIELD(
            "low_mem_render_oom_shield", Section.DRAFTS, true, false,
            "Low-memory render OOM shield", "Lá chắn chống tràn RAM (OOM) khi xuất video",
            "Responds to onTrimMemory signals during active exports by flushing non-essential UI bitmap caches before GC stalls.",
            "Phản ứng với tín hiệu onTrimMemory khi đang xuất video bằng cách giải phóng bộ nhớ đệm giao diện trước khi tràn RAM."
    ),
    EXPORT_BITRATE_CALCULATOR(
            "export_bitrate_calculator", Section.DRAFTS, true, false,
            "On-device export bitrate & file-size estimator", "Máy tính ước lượng bitrate & dung lượng xuất MP4",
            "Computes target MP4 bitrate budgets and estimated file size for chosen resolution, FPS, codec, and duration inside Hub.",
            "Ước tính chính xác bitrate và dung lượng tệp MP4 đầu ra theo độ phân giải, FPS, codec và thời lượng ngay trong Hub."
    ),
    AUDIO_PEAK_HEADROOM_METER(
            "audio_peak_headroom_meter", Section.AUDIO, false, false,
            "Preview audio peak & headroom warning pill", "Thanh đo đỉnh âm thanh & cảnh báo rè vỡ tiếng",
            "Monitors active preview audio stream levels in Editor and flags clipping risk locally when levels approach 0 dBFS.",
            "Giám sát mức đỉnh âm thanh xem trước trong trình dựng và bật cảnh báo cục bộ khi tín hiệu gần ngưỡng rè vỡ 0 dBFS."
    ),
    PRE_EXPORT_AUTO_CHECKPOINT(
            "pre_export_auto_checkpoint", Section.DRAFTS, true, false,
            "Auto draft metadata checkpoint before export", "Tự tạo điểm khôi phục metadata trước khi xuất",
            "Captures a fast local draft metadata JSON checkpoint in private app storage immediately before export starts.",
            "Tự động lưu nhanh bản chụp metadata dự án trong bộ nhớ riêng ngay trước khi bắt đầu xuất video."
    );

    public enum Section {
        EDITOR("Timeline & Editor", "Trình dựng & Timeline"),
        DRAFTS("Drafts & Storage", "Dự án & Bộ nhớ"),
        AUDIO("Audio & Playback", "Âm thanh & Phát lại"),
        PRIVACY("Privacy & Network", "Quyền riêng tư & Mạng"),
        SYSTEM("System & Coexistence", "Hệ thống & Cài song song");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }
    }

    public final String id;
    public final Section section;
    public final boolean defaultEnabled;
    public final boolean buildTimeOnly;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;

    CapCutPatchFeature(
            String id,
            Section section,
            boolean defaultEnabled,
            boolean buildTimeOnly,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi) {
        this.id = id;
        this.section = section;
        this.defaultEnabled = defaultEnabled;
        this.buildTimeOnly = buildTimeOnly;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
    }

    private static final Map<String, CapCutPatchFeature> BY_ID;
    static {
        Map<String, CapCutPatchFeature> map = new LinkedHashMap<>();
        for (CapCutPatchFeature f : values()) {
            map.put(f.id, f);
        }
        BY_ID = Collections.unmodifiableMap(map);
    }

    public static CapCutPatchFeature byId(String id) {
        return id == null ? null : BY_ID.get(id);
    }

    public String title() {
        return CapCutI18n.t(titleEn, titleVi);
    }

    public String description() {
        return CapCutI18n.t(descEn, descVi);
    }
}
