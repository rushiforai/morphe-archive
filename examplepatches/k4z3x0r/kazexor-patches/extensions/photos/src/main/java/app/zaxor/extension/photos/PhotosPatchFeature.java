// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPatchFeature.java
// Java / Android API 26+ / Canonical 29 Feature IDs for Photos X0R (1:1 synced with Kotlin PhotosFeatureId)

package app.zaxor.extension.photos;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unused")
public enum PhotosPatchFeature {

    // Clean Feed, AI & Promos (5)
    HIDE_AI_TOOLS(
            "hide_ai_tools",
            "Hide AI & Gemini tools",
            "Ẩn công cụ AI & Gemini",
            "Hides Ask Photos, Gemini, Help me edit, Magic Editor, Remix and generative Create shortcuts.",
            "Ẩn Ask Photos, Gemini, Help me edit, Magic Editor, Remix và các công cụ tạo ảnh AI.",
            true,
            Section.CLEAN_AI,
            false
    ),
    HIDE_STORAGE_PROMOS(
            "hide_storage_promos",
            "Hide Google One & storage promos",
            "Ẩn quảng cáo Google One & dung lượng",
            "Hides Google One upgrade banners, backup nags, winback offers and the account storage upsell card.",
            "Ẩn biểu ngữ mua Google One, nhắc sao lưu, ưu đãi nâng cấp và thẻ quảng cáo dung lượng.",
            true,
            Section.CLEAN_AI,
            true
    ),
    HIDE_MEMORIES_NAGS(
            "hide_memories_nags",
            "Hide Memories & Creations nags",
            "Ẩn gợi ý Kỷ niệm & Sáng tạo",
            "Suppresses intrusive 'Try this' launch cards, Create tab stamps and memory promo tooltips.",
            "Ẩn thẻ 'Thử ngay', nhãn mới ở tab Tạo và thông báo quảng bá Kỷ niệm gây phiền.",
            true,
            Section.CLEAN_AI,
            true
    ),
    HIDE_PRINT_SHOP_OFFERS(
            "hide_print_shop_offers",
            "Hide print & photo-book offers",
            "Ẩn ưu đãi in ảnh & sách ảnh",
            "Blocks photo book, canvas print, mug and retail print store promotional cards.",
            "Chặn thẻ quảng cáo in sách ảnh, tranh canvas và cửa hàng in ấn trong ứng dụng.",
            true,
            Section.CLEAN_AI,
            true
    ),
    REMOVE_TELEMETRY(
            "remove_telemetry",
            "Remove telemetry & analytics",
            "Chặn đo đạc & phân tích",
            "Blocks Firebase Analytics, Clearcut, Primes, HaTS surveys, Cronet telemetry and GrowthKit promo sync.",
            "Chặn Firebase Analytics, Clearcut, Primes, khảo sát HaTS, đo đạc Cronet và đồng bộ GrowthKit.",
            true,
            Section.CLEAN_AI,
            false
    ),

    // Camera, DCIM & Local Media (5)
    ONLY_REAL_CAMERA_DCIM(
            "only_real_camera_dcim",
            "Only DCIM/Camera counts as Camera",
            "Chỉ DCIM/Camera là thư mục Máy ảnh",
            "Keeps screenshots and third-party DCIM folders out of Camera so you can control backup per folder.",
            "Tách ảnh chụp màn hình và thư mục DCIM khác khỏi Máy ảnh để tự chọn thư mục sao lưu.",
            true,
            Section.MEDIA_DCIM,
            true
    ),
    ENABLE_DCIM_BACKUP_CONTROL(
            "enable_dcim_backup_control",
            "Enable DCIM folders backup control",
            "Bật điều khiển sao lưu từng thư mục DCIM",
            "Unlocks individual backup toggles for Camera and other folders inside DCIM.",
            "Mở khóa công tắc bật/tắt sao lưu riêng biệt cho từng thư mục nằm trong DCIM.",
            false,
            Section.MEDIA_DCIM,
            true
    ),
    FIX_DCIM_CLASSIFICATION(
            "fix_dcim_classification",
            "Fix DCIM folder classification",
            "Sửa phân loại thư mục DCIM",
            "Prevents non-Camera DCIM media from being forcibly tagged as Camera roll items.",
            "Ngăn ảnh trong thư mục DCIM phụ bị gắn nhầm nhãn thuộc cuộn Camera chính.",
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
            true,
            Section.MEDIA_DCIM,
            true
    ),
    LIFT_200MB_MEDIA_CAP(
            "lift_200mb_media_cap",
            "Lift 200 MiB local file cap",
            "Gỡ giới hạn tệp cục bộ 200 MiB",
            "Raises legacy 200 MiB client-side media size thresholds for large high-bitrate local videos.",
            "Nâng ngưỡng kiểm tra kích thước 200 MiB cũ trên máy cho các video cục bộ dung lượng lớn.",
            false,
            Section.MEDIA_DCIM,
            false
    ),

    // Viewer, Display & Comfort (6)
    AMOLED_DARK_THEME(
            "amoled_dark_theme",
            "AMOLED pure black dark theme",
            "Giao diện đen tuyền AMOLED",
            "Turns Google Photos dark surfaces, navigation bars and viewer backdrops pure #000000 while preserving Light Mode.",
            "Chuyển nền tối Google Photos thành đen tuyền #000000 tiết kiệm pin OLED, giữ nguyên chế độ Sáng.",
            true,
            Section.VIEWER_DISPLAY,
            true
    ),
    VIEWER_MAX_BRIGHTNESS(
            "viewer_max_brightness",
            "Viewer brightness boost",
            "Tăng độ sáng khi xem ảnh",
            "Boosts screen brightness automatically inside the full-screen photo/video viewer and restores system brightness on exit.",
            "Tự động tăng độ sáng màn hình khi mở ảnh/video toàn màn hình và khôi phục độ sáng hệ thống khi thoát.",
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
            true,
            Section.VIEWER_DISPLAY,
            true
    ),
    HIGH_REFRESH_RATE(
            "high_refresh_rate",
            "120Hz high refresh rate",
            "Tần số quét cao 120Hz",
            "Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) for butter-smooth gallery scrolling.",
            "Yêu cầu tần số quét tối đa màn hình hỗ trợ (90Hz/120Hz/144Hz) giúp cuộn thư viện siêu mượt.",
            true,
            Section.VIEWER_DISPLAY,
            true
    ),
    OLED_NIGHT_DIMMER(
            "oled_night_dimmer",
            "OLED night comfort dimmer",
            "Bộ lọc dịu mắt ban đêm OLED",
            "Applies an adjustable (0-65%) warm amber or pure dim touch-passthrough overlay across gallery screens.",
            "Phủ lớp lọc ấm hoặc làm dịu màn hình (0-65%) không cản chạm khi xem ảnh ban đêm.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),
    DISABLE_HAPTICS(
            "disable_haptics",
            "Disable haptic feedback",
            "Tắt rung phản hồi",
            "Suppresses View haptic taps and Vibrator pulses during multi-select and gallery gestures.",
            "Tắt rung phản hồi khi chọn nhiều ảnh hoặc thao tác cử chỉ trong Google Photos.",
            false,
            Section.VIEWER_DISPLAY,
            true
    ),

    // Privacy, Security & Sharing (6)
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock",
            "Biometric & PIN app lock",
            "Khóa ứng dụng Sinh trắc học & PIN",
            "Protects Google Photos with fail-closed BiometricPrompt and salted PBKDF2-100k PIN lock (immune to Master Pause).",
            "Bảo vệ Google Photos bằng khóa vân tay/khuôn mặt và mã PIN PBKDF2-100k (bất tử trước Tạm dừng).",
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
            false,
            Section.PRIVACY_SECURITY,
            true
    ),
    EXIF_PRIVACY_SCRUBBER(
            "exif_privacy_scrubber",
            "EXIF & GPS privacy scrubber",
            "Xóa EXIF & tọa độ GPS sạch",
            "Losslessly inspects and strips GPS coordinates, camera serials and EXIF/XMP metadata from JPEG photos via SAF.",
            "Kiểm tra và xóa sạch GPS, tên máy ảnh, dữ liệu EXIF/XMP khỏi ảnh JPEG không giảm chất lượng qua SAF.",
            true,
            Section.PRIVACY_SECURITY,
            true
    ),
    SANITIZE_SHARED_LINKS(
            "sanitize_shared_links",
            "Sanitize shared links",
            "Làm sạch liên kết chia sẻ",
            "Strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from outgoing shared URLs.",
            "Tự động loại bỏ tham số theo dõi (utm_*, fbclid, gclid, si, igsh) khỏi liên kết chia sẻ ra ngoài.",
            true,
            Section.PRIVACY_SECURITY,
            true
    ),
    DOUBLE_BACK_EXIT(
            "double_back_exit",
            "Double-back exit guard",
            "Nhấn Quay lại 2 lần để thoát",
            "Requires pressing Back twice within 2 seconds on the Home gallery so accidental gestures never close Photos.",
            "Yêu cầu bấm Quay lại 2 lần trong 2 giây tại màn hình chính để tránh thoát nhầm ứng dụng.",
            true,
            Section.PRIVACY_SECURITY,
            true
    ),
    CACHE_DIAGNOSTICS_CLEANER(
            "cache_diagnostics_cleaner",
            "Storage & cache cleaner",
            "Dọn bộ nhớ đệm an toàn",
            "Safely inspects and clears temporary thumbnail and network caches inside Photos X0R without touching local media.",
            "Phân tích và dọn sạch bộ nhớ đệm tạm trong Photos X0R an toàn, tuyệt đối không xóa ảnh gốc.",
            true,
            Section.PRIVACY_SECURITY,
            true
    ),

    // Coexistence, MicroG & System (7)
    FLOATING_SETTINGS_PILL(
            "floating_settings_pill",
            "Floating X0R quick-access pill",
            "Nút nổi X0R truy cập nhanh",
            "Shows a draggable frosted 'X0R' pill inside Google Photos with persisted position (zero overlay permission).",
            "Hiển thị nút nổi 'X0R' có thể kéo thả lưu vị trí ngay trong Google Photos (không cần quyền vẽ đè).",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    FIX_SELECTED_ACCOUNT(
            "fix_selected_account",
            "Fix selected account persistence",
            "Giữ đăng nhập tài khoản (MicroG)",
            "Prevents Google Photos from resetting the selected Google account on cold start under MicroG-RE.",
            "Ngăn Google Photos tự xóa tài khoản đã chọn sau khi khởi động lại khi dùng cùng MicroG-RE.",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    GMSCORE_SUPPORT(
            "gmscore_support",
            "GmsCore / MicroG-RE support",
            "Hỗ trợ GmsCore / MicroG-RE",
            "Routes Play Services calls, push actions and account sign-in through MicroG-RE for non-root installs.",
            "Định tuyến dịch vụ Google Play và đăng nhập qua MicroG-RE cho máy không root.",
            true,
            Section.SYSTEM_COEXIST,
            false
    ),
    CHANGE_PACKAGE_NAME(
            "change_package_name",
            "Install beside stock Photos (Clone)",
            "Cài song song với Photos gốc (Clone)",
            "Renames package, all 17 providers (including Samsung & Locked Folder), and permissions for clean side-by-side install.",
            "Đổi tên gói, toàn bộ 17 provider và quyền hạn để cài song song không đụng Google Photos mặc định.",
            true,
            Section.SYSTEM_COEXIST,
            false
    ),
    CUSTOM_APP_NAME(
            "custom_app_name",
            "Custom app name",
            "Tùy chỉnh tên ứng dụng",
            "Changes the Google Photos launcher label in AndroidManifest.xml (default: Photos X0R).",
            "Đổi tên hiển thị của ứng dụng ngoài màn hình chính (mặc định: Photos X0R).",
            true,
            Section.SYSTEM_COEXIST,
            false
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates",
            "Disable Play Store auto-updates",
            "Chặn tự cập nhật từ Play Store",
            "Suppresses in-app Google Play update prompts and version nags on patched builds.",
            "Chặn hộp thoại nhắc cập nhật từ Google Play Store trên bản đã vá.",
            true,
            Section.SYSTEM_COEXIST,
            true
    ),
    CRASH_HANDLER_LOGS(
            "crash_handler_logs",
            "CrashGuard & redacted logs",
            "Chống văng CrashGuard & nhật ký ẩn danh",
            "Captures redacted diagnostics (stripping tokens, emails & cookies) and enables Safe Mode after repeated crashes.",
            "Ghi nhật ký chẩn đoán đã ẩn thông tin nhạy cảm và tự kích hoạt Chế độ An toàn nếu văng liên tục.",
            true,
            Section.SYSTEM_COEXIST,
            true
    );

    public enum Section {
        CLEAN_AI("Clean, AI & Promos", "Sạch rác, AI & Ưu đãi"),
        MEDIA_DCIM("Camera & Local Media", "Máy ảnh & Tệp nội bộ"),
        VIEWER_DISPLAY("Viewer & Display", "Trình xem & Hiển thị"),
        PRIVACY_SECURITY("Privacy & Security", "Riêng tư & Bảo mật"),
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
            boolean defaultEnabled,
            Section section,
            boolean liveToggle
    ) {
        this.id = id;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.liveToggle = liveToggle;
    }

    public static PhotosPatchFeature fromId(String id) {
        return id != null ? BY_ID.get(id) : null;
    }

    public String getTitle() {
        return PhotosI18n.t(titleEn, titleVi);
    }

    public String getDescription() {
        return PhotosI18n.t(descEn, descVi);
    }
}
