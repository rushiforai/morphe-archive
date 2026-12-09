/*
 * Derived from ImNoammm/Noams-Morphe-Patches, hyzor/hyzor-morphe-patches,
 * quwi26/Quwis-Patches, and PrathxmOp/Prathxm-Patches (GPL-3.0),
 * expanded into KazeXor Chess X0R (100% Fair-Play, Zero Paywall Bypass).
 */
package app.zaxor.extension.chess;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Central feature registry & runtime toggle store for Chess X0R.
 * Every optional patch sets its corresponding `*Patched()` marker to true at patch time.
 * Master Pause cleanly disables all runtime modifications without losing saved settings.
 */
public final class Features {
    // Master Pause switch
    public static final String MASTER_PAUSE = "x0r_master_pause";

    // Core & Analysis / Puzzles (Fair-Play Post-Game Only)
    public static final String GAME_REVIEW = "game_review";
    public static final String STOCKFISH = "stockfish";
    public static final String GREAT_MOVES = "great_moves";
    public static final String COMPUTER_REVIEW = "computer_review";
    public static final String NETWORK_SCAN = "network_scan";
    public static final String CLOUD_EVAL = "cloud_eval";
    public static final String OPENING_EXPLORER = "opening_explorer";
    public static final String LICHESS_PUZZLES = "lichess_puzzles";
    public static final String PGN_EXPORT = "pgn_export";
    public static final String FEN_STUDY_VAULT = "fen_study_vault";
    public static final String OPENING_STUDY_FLASHCARDS = "opening_study_flashcards";

    // Board, Gameplay & Accessibility
    public static final String ARROWS = "arrows";
    public static final String ARROWS_REVIEWS = "arrows_reviews";
    public static final String COORDINATES = "coordinates";
    public static final String BLINDFOLD = "blindfold";
    public static final String SPEAK_MOVES = "speak_moves";
    public static final String ARCADE = "arcade";
    public static final String SHORT_TIME_CONTROLS = "short_time_controls";
    public static final String ZEN_MODE = "zen_mode";
    public static final String KEEP_SCREEN_ON = "keep_screen_on";
    public static final String DOUBLE_BACK_EXIT = "double_back_exit";
    public static final String AUDIO_CONTROL = "audio_control";
    public static final String SOUND_PACKS = "sound_packs";
    public static final String HAPTIC_CONTROL = "haptic_control";
    public static final String SESSION_STATS = "session_stats";

    // Interface & Themes
    public static final String AMOLED = "amoled";
    public static final String CURATED_PALETTES = "curated_palettes";
    public static final String ACCENT = "accent";
    public static final String BOARD_COLORS = "board_colors";
    public static final String CUSTOM_HOME = "custom_home";
    public static final String CUSTOM_TABS = "custom_tabs";
    public static final String HIDE_PREMIUM = "hide_premium";
    public static final String LIMIT_TOASTS = "limit_toasts";
    public static final String NO_ADS = "no_ads";
    public static final String NO_RATING_PROMPTS = "no_rating_prompts";
    public static final String HIGH_REFRESH_RATE = "high_refresh_rate";
    public static final String NIGHT_DIMMER = "night_dimmer";
    public static final String DISPLAY_CONTROLS = "display_controls";
    public static final String TYPOGRAPHY = "typography";
    public static final String LOCAL_CUSTOM_TITLE = "local_custom_title";
    public static final String GRAYSCALE_STUDY_MODE = "grayscale_study_mode";
    public static final String OUTDOOR_BOARD_BRIGHTNESS = "outdoor_board_brightness";

    // Privacy, Diagnostics & System
    public static final String BLOCK_TELEMETRY = "block_telemetry";
    public static final String SANITIZE_LINKS = "sanitize_links";
    public static final String BIOMETRIC_LOCK = "biometric_lock";
    public static final String DISCORD = "discord";
    public static final String QUICK_MENU = "quick_menu";
    public static final String CRASH_HANDLER = "crash_handler";
    public static final String LOGS = "logs";
    public static final String CACHE_MANAGER = "cache_manager";
    public static final String PER_APP_PROXY_ROUTER = "per_app_proxy_router";

    // Wave V Original Fair-Play Post-Game & UI Accessibility Features (5)
    public static final String CHESS_COLORBLIND_HIGHLIGHT_PALETTE = "chess_colorblind_highlight_palette";
    public static final String CHESS_SESSION_TILT_BREAK_GUARD = "chess_session_tilt_break_guard";
    public static final String CHESS_HIGH_CONTRAST_CLOCK_A11Y = "chess_high_contrast_clock_a11y";
    public static final String CHESS_LOCAL_PGN_NOTES_VAULT = "chess_local_pgn_notes_vault";
    public static final String CHESS_THERMAL_BOARD_GOVERNOR = "chess_thermal_board_governor";

    // Sub-pages inside ChessX0RSettingsActivity
    public static final String PAGE_HOME = "home";
    public static final String PAGE_TABS = "tabs";
    public static final String PAGE_BOARD_COLORS = "board_colors";
    public static final String PAGE_ARCADE = "arcade";
    public static final String PAGE_ACCENT = "accent";
    public static final String PAGE_PALETTE = "palette";
    public static final String PAGE_STOCKFISH = "stockfish";
    public static final String PAGE_PUZZLES = "lichess_puzzles";
    public static final String PAGE_GAME_REVIEW = "game_review";
    public static final String PAGE_COMPUTER_REVIEW = "computer_review";
    public static final String PAGE_DISCORD = "discord";
    public static final String PAGE_ZEN = "zen";
    public static final String PAGE_DIMMER = "dimmer";
    public static final String PAGE_AUDIO = "audio";
    public static final String PAGE_DISPLAY = "display";
    public static final String PAGE_SECURITY = "security";
    public static final String PAGE_STATS = "stats";
    public static final String PAGE_STUDY_VAULT = "study_vault";
    public static final String PAGE_TITLE = "local_title";
    public static final String PAGE_CACHE = "cache";
    public static final String PAGE_BACKUP = "backup";
    public static final String PAGE_WELCOME = "welcome";
    public static final String PAGE_STUDIO_THEME = "studio_theme";
    public static final String PAGE_ABOUT = "about";

    public static final String SEC_ANALYSIS = "analysis";
    public static final String SEC_BOARD = "board";
    public static final String SEC_LOOK = "look";
    public static final String SEC_CLUTTER = "clutter";
    public static final String SEC_PRIVACY = "privacy";

    public static final String[] SECTIONS = {
        SEC_ANALYSIS, SEC_BOARD, SEC_LOOK, SEC_CLUTTER, SEC_PRIVACY
    };

    private static final String PREFERENCES = "zaxor_chess_x0r";

    /** Optional features disabled by default so users consciously opt in. */
    private static final Set<String> DEFAULT_OFF;
    static {
        Set<String> s = new HashSet<>();
        s.add(BLINDFOLD);
        s.add(COORDINATES);
        s.add(SPEAK_MOVES);
        s.add(ZEN_MODE);
        s.add(NIGHT_DIMMER);
        s.add(BIOMETRIC_LOCK);
        s.add(DISCORD);
        s.add(LOCAL_CUSTOM_TITLE);
        s.add(HAPTIC_CONTROL);
        s.add(DISPLAY_CONTROLS);
        s.add(TYPOGRAPHY);
        s.add(CLOUD_EVAL);
        s.add(GRAYSCALE_STUDY_MODE);
        s.add(OUTDOOR_BOARD_BRIGHTNESS);
        s.add(PER_APP_PROXY_ROUTER);
        s.add(CHESS_COLORBLIND_HIGHLIGHT_PALETTE);
        s.add(CHESS_HIGH_CONTRAST_CLOCK_A11Y);
        DEFAULT_OFF = Collections.unmodifiableSet(s);
    }

    public interface Marker {
        boolean patched();
    }

    public static final class Feature {
        public final String id;
        public final String section;
        public final String icon;
        public final String titleEn;
        public final String titleVi;
        public final String summaryEn;
        public final String summaryVi;
        public final String page;
        private final Marker marker;

        Feature(
            String id,
            String section,
            String icon,
            String titleEn,
            String titleVi,
            String summaryEn,
            String summaryVi,
            String page,
            Marker marker
        ) {
            this.id = id;
            this.section = section;
            this.icon = icon;
            this.titleEn = titleEn;
            this.titleVi = titleVi;
            this.summaryEn = summaryEn;
            this.summaryVi = summaryVi;
            this.page = page;
            this.marker = marker;
        }

        public String title() {
            return ChessI18n.t(titleVi, titleEn);
        }

        public String summary() {
            return ChessI18n.t(summaryVi, summaryEn);
        }

        public boolean isPatched() {
            return marker.patched();
        }
    }

    public static String sectionTitle(String section) {
        if (SEC_ANALYSIS.equals(section)) return ChessI18n.t("Phân tích & Bài tập (Fair-Play)", "Analysis & Puzzles (Fair-Play)");
        if (SEC_BOARD.equals(section)) return ChessI18n.t("Bàn cờ & Trải nghiệm", "Board & Gameplay");
        if (SEC_LOOK.equals(section)) return ChessI18n.t("Giao diện & Chủ đề", "Look & Themes");
        if (SEC_CLUTTER.equals(section)) return ChessI18n.t("Dọn dẹp & Quảng cáo", "Declutter & Ad-Free");
        if (SEC_PRIVACY.equals(section)) return ChessI18n.t("Riêng tư, Bảo mật & Hệ thống", "Privacy, Security & System");
        return section;
    }

    private static final Feature[] ALL = {
        // 1. Analysis & Puzzles (Strictly Fair-Play Post-Game)
        new Feature(GAME_REVIEW, SEC_ANALYSIS, "glyph_board_magnify",
            "Local & Lichess Game Review", "Phân tích ván đấu (Stockfish / Lichess)",
            "Review finished games with local offline Stockfish 19, Lichess servers, or your own PC via sf-bridge. Strictly post-game only.",
            "Xem lại ván đấu đã kết thúc bằng Stockfish 19 ngoại tuyến, máy chủ Lichess hoặc PC qua Wi-Fi. Tuyệt đối chỉ chạy sau khi ván kết thúc.",
            PAGE_GAME_REVIEW, Features::gameReviewPatched),
        new Feature(STOCKFISH, SEC_ANALYSIS, "glyph_device_chip",
            "Stockfish 19 Offline Analysis", "Phân tích Stockfish 19 ngoại tuyến",
            "Offline Stockfish 19 best-move arrows, threat indicator, Elo strength cap & eval bar on finished/analysis boards. Never active in live games.",
            "Mũi tên nước đi tối ưu Stockfish 19, cảnh báo đe dọa, giới hạn Elo & thanh đánh giá trên ván đã lưu/phân tích. Không bao giờ chạy trong ván trực tiếp.",
            PAGE_STOCKFISH, Features::stockfishPatched),
        new Feature(GREAT_MOVES, SEC_ANALYSIS, "glyph_element_spark_trio",
            "Great (!) & Brilliant (!!) Analysis", "Phân loại nước Tuyệt vời (!) & Thiên tài (!!)",
            "MultiPV-2 classification for Great and Brilliant sacrifices in local Stockfish and PC bridge reviews.",
            "Phân tích 2 nhánh (MultiPV-2) để chấm điểm nước đi Tuyệt vời (!) và Thiên tài (!!) khi xem lại ván đấu.",
            null, Features::greatMovesPatched),
        new Feature(COMPUTER_REVIEW, SEC_ANALYSIS, "glyph_device_computer_versus",
            "Game Review on Your Computer", "Phân tích ván đấu trên máy tính (LAN)",
            "Offload post-game Stockfish analysis over Wi-Fi to your own computer running sf-bridge.",
            "Đẩy phân tích sau ván qua Wi-Fi sang Stockfish trên máy tính cá nhân (sf-bridge) với tốc độ cực nhanh.",
            PAGE_COMPUTER_REVIEW, Features::computerReviewPatched),
        new Feature(NETWORK_SCAN, SEC_ANALYSIS, "glyph_device_computer_versus",
            "Find Computer on Network", "Tự động tìm sf-bridge trong mạng LAN",
            "Scans your local Wi-Fi subnet to auto-discover sf-bridge without typing IP addresses.",
            "Quét mạng Wi-Fi cục bộ để tự động tìm máy tính chạy sf-bridge mà không cần nhập IP thủ công.",
            null, Features::networkScanPatched),
        new Feature(CLOUD_EVAL, SEC_ANALYSIS, "glyph_device_chip",
            "Lichess Cloud Eval & Syzygy Tablebase", "Đánh giá đám mây Lichess & Cờ tàn Syzygy",
            "Fast Lichess Cloud Eval (depth 30+) and 7-piece Syzygy endgame tablebase lookup for finished game reviews.",
            "Tra cứu nhanh Lichess Cloud Eval (độ sâu 30+) và dữ liệu cờ tàn 7 quân Syzygy cho phân tích sau ván.",
            PAGE_STOCKFISH, Features::cloudEvalPatched),
        new Feature(OPENING_EXPLORER, SEC_ANALYSIS, "glyph_board_magnify",
            "ECO Opening Book & Masters Explorer", "Nhận diện Khai cuộc ECO & Đại Kiện Tướng",
            "Offline ECO opening badge + live Lichess Masters statistics on finished/archived/analysis screens only.",
            "Nhãn mã khai cuộc ECO ngoại tuyến + thống kê ván đấu Đại Kiện Tướng Lichess (chỉ hiện sau ván đấu).",
            null, Features::openingExplorerPatched),
        new Feature(LICHESS_PUZZLES, SEC_ANALYSIS, "glyph_game_type_puzzle",
            "Lichess Puzzles (CC0 Offline)", "Bài tập Lichess ngoại tuyến",
            "Open-source Lichess puzzles inside Chess.com's native board with local Glicko-2 rating.",
            "Kho bài tập nguồn mở Lichess chạy ngay trên bàn cờ gốc với hệ thống chấm điểm Glicko-2 cục bộ.",
            PAGE_PUZZLES, Features::lichessPuzzlesPatched),
        new Feature(PGN_EXPORT, SEC_ANALYSIS, "glyph_layout_list_bullet",
            "Post-Game FEN, PGN & Board Card Export", "Xuất FEN, PGN & Thẻ Ảnh Thế Cờ hậu-ván",
            "One-tap FEN, full PGN, HD board snapshot PNG card, or Lichess analysis launch from finished games only.",
            "Xuất FEN, biên bản PGN đầy đủ, Thẻ Ảnh Thế Cờ HD hoặc mở trên Lichess chỉ từ ván đã kết thúc.",
            null, Features::pgnExportPatched),
        new Feature(FEN_STUDY_VAULT, SEC_ANALYSIS, "glyph_board_magnify",
            "Post-Game FEN Study Bookmarks Vault", "Kho lưu thế cờ học tập (Study Vault)",
            "Bookmark finished/review positions with ECO tags and personal study notes locally (max 64) and export as PGN Study Packs. Strictly post-game only.",
            "Lưu trữ các thế cờ hay sau ván đấu kèm mã ECO và ghi chú cá nhân ngoại tuyến (tối đa 64) và xuất gói PGN Study Pack. Tuyệt đối chỉ chạy hậu-ván.",
            PAGE_STUDY_VAULT, Features::fenStudyVaultPatched),
        new Feature(OPENING_STUDY_FLASHCARDS, SEC_ANALYSIS, "glyph_board_magnify",
            "Offline Opening Repertoire Notes", "Sổ tay khai cuộc & cờ tàn ngoại tuyến",
            "Save up to 64 personal ECO-tagged repertoire lines and study notes locally with PGN-style export. Strictly study-only, never active in live games.",
            "Lưu trữ tối đa 64 nhánh khai cuộc gắn mã ECO và ghi chú học tập ngoại tuyến kèm xuất văn bản. Tuyệt đối chỉ dùng để học sau ván.",
            PAGE_STUDY_VAULT, Features::openingStudyFlashcardsPatched),

        // 2. Board, Gameplay & Accessibility
        new Feature(ARROWS, SEC_BOARD, "glyph_arrow_line_diagonal_top_right",
            "Arrows in Games", "Vẽ mũi tên trên bàn cờ",
            "Manual finger-drawn planning arrows and square highlights on mobile boards, just like right-click on web.",
            "Thêm nút vẽ mũi tên kế hoạch & đánh dấu ô bằng tay trên di động (giống chuột phải trên web).",
            null, Features::arrowsPatched),
        new Feature(ARROWS_REVIEWS, SEC_BOARD, "glyph_arrow_line_diagonal_top_right",
            "Arrows in Game Reviews", "Vẽ mũi tên trong Phân tích",
            "Adds manual Arrows and Clear buttons directly into Game Review's bottom bar.",
            "Thêm nút Vẽ mũi tên và Xóa trực tiếp vào thanh công cụ của màn hình Xem lại ván đấu.",
            null, Features::arrowsReviewsPatched),
        new Feature(COORDINATES, SEC_BOARD, "glyph_dots_grid_3x3",
            "All-Square Coordinates", "Hiện tọa độ trên mọi ô cờ",
            "Draws algebraic notation (a1–h8) in the corner of every square for notation & blindfold mastery.",
            "Hiển thị tọa độ (a1–h8) tinh tế trên tất cả 64 ô cờ giúp luyện đọc ký hiệu và cờ mù.",
            null, Features::coordinatesPatched),
        new Feature(BLINDFOLD, SEC_BOARD, "glyph_circle_fill_contrast",
            "Blindfold Mode", "Chế độ Cờ mù (Blindfold)",
            "Hides all piece sprites while keeping squares, coordinates, and legal moves active.",
            "Ẩn toàn bộ hình quân cờ để luyện tập cờ mù trong khi vẫn giữ nguyên bàn cờ và luật đi.",
            null, Features::blindfoldPatched),
        new Feature(SPEAK_MOVES, SEC_BOARD, "glyph_element_spark_trio",
            "Speak Coordinates & Moves (TTS)", "Đọc tọa độ & nước đi bằng giọng nói",
            "Speaks tapped square coordinates and played moves in English or Vietnamese via Android TTS.",
            "Đọc to tọa độ ô chạm và nước đi vừa đánh bằng Tiếng Việt hoặc Tiếng Anh qua Android TTS.",
            PAGE_AUDIO, Features::speakMovesPatched),
        new Feature(ARCADE, SEC_BOARD, "glyph_element_spark_trio",
            "Arcade Animations", "Hiệu ứng quân cờ Arcade",
            "Light trails, capture bursts, check flash, and animated move hints on the board.",
            "Vệt sáng, hiệu ứng ăn quân bùng nổ, chớp chiếu tướng và gợi ý di chuyển sinh động.",
            PAGE_ARCADE, Features::arcadePatched),
        new Feature(SHORT_TIME_CONTROLS, SEC_BOARD, "glyph_board_simple_badge_clock",
            "Time Controls Under a Minute", "Cờ siêu chớp dưới 1 phút",
            "Lowers the custom time slider below 1 minute: 10s, 15s, 20s, 30s and 45s.",
            "Mở rộng thanh trượt thời gian xuống dưới 1 phút: 10s, 15s, 20s, 30s và 45s.",
            null, Features::shortTimeControlsPatched),
        new Feature(ZEN_MODE, SEC_BOARD, "glyph_circle_fill_contrast",
            "Zen / Focus Mode", "Chế độ Thiền tập trung (Zen Mode)",
            "Hides opponent rating, trophies, and chat bubbles during matches so you focus purely on chess.",
            "Ẩn Elo đối thủ, huy hiệu và bong bóng chat trong trận để tập trung 100% vào thế cờ.",
            PAGE_ZEN, Features::zenModePatched),
        new Feature(KEEP_SCREEN_ON, SEC_BOARD, "glyph_board_simple_badge_clock",
            "Keep Screen On", "Giữ màn hình luôn sáng",
            "Prevents screen sleep while Chess.com is in the foreground during long games.",
            "Ngăn tắt màn hình khi đang suy nghĩ trong các ván cờ dài hoặc khi xem phân tích.",
            null, Features::keepScreenOnPatched),
        new Feature(DOUBLE_BACK_EXIT, SEC_BOARD, "glyph_board_simple_badge_clock",
            "Double-Back Exit Guard", "Nhấn Back 2 lần để thoát",
            "Requires pressing Back twice within 2 seconds on Home and active boards to prevent accidental exits.",
            "Yêu cầu bấm Quay lại 2 lần trong 2 giây để tránh trượt tay thoát nhầm giữa ván đấu.",
            null, Features::doubleBackExitPatched),
        new Feature(AUDIO_CONTROL, SEC_BOARD, "glyph_element_droplet",
            "Audio Volume & Quiet Study Mode", "Âm lượng bàn cờ & Chế độ im lặng",
            "Independent in-app chess sound volume (0%–100%) without changing your music or system media volume.",
            "Chỉnh riêng âm lượng tiếng quân cờ (0%–100%) mà không ảnh hưởng tới nhạc đang nghe.",
            PAGE_AUDIO, Features::audioControlPatched),
        new Feature(SOUND_PACKS, SEC_BOARD, "glyph_element_spark_trio",
            "Custom Board Sound Packs", "Bộ âm thanh bàn cờ tùy chọn (6 gói)",
            "Switch live between Wooden OTB, Lichess Crisp, Marble, Soft Felt, Retro 8-bit, or Stock sounds with zero restart.",
            "Đổi nóng 6 bộ âm thanh quân cờ (Gỗ OTB, Lichess, Đá cẩm thạch, Nỉ êm, 8-bit, Mặc định) không cần khởi động lại.",
            PAGE_AUDIO, Features::soundPacksPatched),
        new Feature(HAPTIC_CONTROL, SEC_BOARD, "glyph_device_chip",
            "Disable Move Haptics", "Tắt rung khi đi quân",
            "Silences move, capture, and check vibrations inside Chess.com without affecting system haptics.",
            "Tắt phản hồi rung khi đi quân/ăn quân trong app mà không tắt rung hệ thống.",
            null, Features::hapticControlPatched),
        new Feature(SESSION_STATS, SEC_BOARD, "glyph_board_simple_badge_clock",
            "Session Stats & Tilt Guard", "Thống kê phiên & Cảnh báo nghỉ (Tilt Guard)",
            "100% offline local tracker for play time, board sessions, and configurable break reminders.",
            "Theo dõi thời gian chơi ngoại tuyến 100% kèm lời nhắc nghỉ ngơi chống mất bình tĩnh (Tilt Guard).",
            PAGE_STATS, Features::sessionStatsPatched),

        // 3. Interface & Themes
        new Feature(AMOLED, SEC_LOOK, "glyph_circle_fill_contrast",
            "AMOLED Black & Dark Palettes", "Chủ đề đen AMOLED & 6 bảng màu tối",
            "Pure #000000 AMOLED black or 5 curated dark palettes (Catppuccin, Nord, Dracula, Tokyo Night, Forest).",
            "Nền đen tuyền AMOLED #000000 hoặc 5 bảng màu tối cao cấp (Catppuccin, Nord, Dracula, Tokyo Night, Forest).",
            PAGE_PALETTE, Features::amoledPatched),
        new Feature(ACCENT, SEC_LOOK, "glyph_element_droplet",
            "Accent Color", "Đổi màu nhấn toàn ứng dụng",
            "Replace Chess.com's default green with your own custom accent color.",
            "Tùy chỉnh màu nhấn cho nút bấm, đường viền và biểu tượng theo ý thích.",
            PAGE_ACCENT, Features::accentPatched),
        new Feature(BOARD_COLORS, SEC_LOOK, "glyph_board_simple_brush",
            "Board Colors", "Tùy chỉnh màu bàn cờ",
            "Custom light/dark square colors on every board, with toggle to keep the app's native board theme.",
            "Tự chọn màu ô sáng/tối cho bàn cờ, kèm công tắc giữ nguyên chủ đề bàn cờ gốc của app.",
            PAGE_BOARD_COLORS, Features::boardColorsPatched),
        new Feature(CUSTOM_HOME, SEC_LOOK, "glyph_dots_grid_3x3",
            "Customize Home Screen", "Tùy biến Trang chủ",
            "Choose which tiles and sections appear on Home and reorder them.",
            "Ẩn/hiện và sắp xếp lại các thẻ và mục trên màn hình Trang chủ.",
            PAGE_HOME, Features::customHomePatched),
        new Feature(CUSTOM_TABS, SEC_LOOK, "glyph_layout_list_bullet",
            "Customize Bottom Bar", "Tùy biến Thanh điều hướng dưới",
            "Choose which tabs appear between Home and More and reorder them.",
            "Chọn các tab hiển thị ở thanh điều hướng dưới và sắp xếp thứ tự.",
            PAGE_TABS, Features::customTabsPatched),
        new Feature(HIGH_REFRESH_RATE, SEC_LOOK, "glyph_element_spark_trio",
            "120Hz High Refresh Rate", "Mở khóa tần số quét 120Hz/144Hz",
            "Requests highest supported display refresh rate (90/120/144Hz) for ultra-smooth piece dragging.",
            "Ép màn hình chạy tối đa 90Hz/120Hz/144Hz cho thao tác kéo quân cực mượt.",
            PAGE_DISPLAY, Features::highRefreshRatePatched),
        new Feature(NIGHT_DIMMER, SEC_LOOK, "glyph_circle_fill_contrast",
            "Night Dimmer & Blue-Light Filter", "Lọc dịu mắt ban đêm & Giảm sáng sâu",
            "Sub-1% OLED night dimmer and warm amber blue-light filter with optional dusk-to-dawn schedule.",
            "Lớp phủ giảm sáng sâu cho màn hình OLED & lọc ánh sáng xanh ban đêm (có hẹn giờ tự động).",
            PAGE_DIMMER, Features::nightDimmerPatched),
        new Feature(DISPLAY_CONTROLS, SEC_LOOK, "glyph_dots_grid_3x3",
            "Orientation Lock & Fullscreen", "Khóa xoay màn hình & Toàn màn hình",
            "Lock screen orientation (Auto / Portrait / Landscape) and toggle Immersive fullscreen mode.",
            "Khóa hướng xoay màn hình (Tự động / Dọc / Ngang) và bật chế độ toàn màn hình Immersive.",
            PAGE_DISPLAY, Features::displayControlsPatched),
        new Feature(TYPOGRAPHY, SEC_LOOK, "glyph_layout_list_bullet",
            "Custom UI Font Scale", "Tùy chỉnh cỡ chữ giao diện",
            "Scale Chess.com UI typography independently (85%–135%) plus high-contrast coordinate labels.",
            "Phóng to/thu nhỏ cỡ chữ toàn ứng dụng (85%–135%) kèm tọa độ ô cờ độ tương phản cao.",
            PAGE_DISPLAY, Features::typographyPatched),
        new Feature(LOCAL_CUSTOM_TITLE, SEC_LOOK, "glyph_element_spark_trio",
            "Local Cosmetic Title Flair", "Danh hiệu hiển thị cục bộ (Local)",
            "100% local-only cosmetic title badge next to your own username (never sent to any server).",
            "Hiển thị danh hiệu trang trí cục bộ cạnh tên tài khoản của bạn (100% offline, không kết nối máy chủ ngoài).",
            PAGE_TITLE, Features::localCustomTitlePatched),

        // 4. Declutter & Ad-Free
        new Feature(NO_ADS, SEC_CLUTTER, "glyph_board_simple_badge_cross",
            "No Ads", "Chặn toàn bộ quảng cáo",
            "Removes banner, native, and interstitial ad slots across Chess.com.",
            "Loại bỏ hoàn toàn các khung quảng cáo biểu ngữ và xen kẽ trong ứng dụng.",
            null, Features::noAdsPatched),
        new Feature(HIDE_PREMIUM, SEC_CLUTTER, "glyph_board_simple_badge_cross",
            "Hide Premium Upsell Clutter", "Ẩn biểu ngữ mời nâng cấp Premium",
            "UI decluttering only: hides visual upgrade banners, sale popups, and diamond upsell rows.",
            "Chỉ dọn giao diện: ẩn các banner quảng bá gói trả phí, khuyến mãi và popup mời nâng cấp.",
            null, Features::hidePremiumPatched),
        new Feature(LIMIT_TOASTS, SEC_CLUTTER, "glyph_board_simple_badge_cross",
            "Limits as Toasts", "Đổi popup giới hạn sang thông báo gọn",
            "Replaces fullscreen daily-limit popups with quiet, non-blocking toasts.",
            "Thay các hộp thoại giới hạn toàn màn hình gây phiền bằng thông báo nhỏ gọn.",
            null, Features::limitToastsPatched),
        new Feature(NO_RATING_PROMPTS, SEC_CLUTTER, "glyph_board_simple_badge_cross",
            "No Rating Prompts", "Chặn hộp thoại xin đánh giá 5 sao",
            "Suppresses Play Store in-app rating prompts after games.",
            "Chặn hộp thoại yêu cầu đánh giá ứng dụng trên Google Play sau mỗi ván cờ.",
            null, Features::noRatingPromptsPatched),

        // 5. Privacy, Security & System
        new Feature(BLOCK_TELEMETRY, SEC_PRIVACY, "glyph_circle_fill_contrast",
            "Block Telemetry & Trackers", "Chặn theo dõi & Telemetry",
            "Disables AppsFlyer attribution, tracking analytics beacons, and AD_ID while keeping play history intact.",
            "Vô hiệu hóa AppsFlyer, gửi dữ liệu hành vi và quyền AD_ID mà vẫn giữ nguyên lịch sử ván đấu.",
            null, Features::blockTelemetryPatched),
        new Feature(SANITIZE_LINKS, SEC_PRIVACY, "glyph_layout_list_bullet",
            "Sanitize Shared Links", "Làm sạch liên kết chia sẻ",
            "Automatically strips utm_*, ref, fbclid, and marketing tracking parameters from shared URLs.",
            "Tự động xóa các tham số theo dõi (utm_*, ref, fbclid) khỏi link ván cờ khi chia sẻ.",
            null, Features::sanitizeLinksPatched),
        new Feature(BIOMETRIC_LOCK, SEC_PRIVACY, "glyph_circle_fill_contrast",
            "Biometric / PIN App Lock & Privacy Shield", "Khóa ứng dụng Vân tay/PIN & Khiên Đa nhiệm",
            "Protects Chess.com with Biometric/PIN lock and optional FLAG_SECURE Recents screen privacy.",
            "Bảo vệ ứng dụng bằng Vân tay/PIN kèm tùy chọn che màn hình Đa nhiệm (FLAG_SECURE).",
            PAGE_SECURITY, Features::biometricLockPatched),
        new Feature(DISCORD, SEC_PRIVACY, "glyph_element_spark_trio",
            "Discord Rich Presence", "Trạng thái Discord Rich Presence",
            "Opt-in Discord status showing your active chess mode (connect via Discord's official OAuth page).",
            "Hiển thị trạng thái chơi cờ lên Discord (tùy chọn bật thủ công qua trang đăng nhập chính thức của Discord).",
            PAGE_DISCORD, Features::discordPatched),
        new Feature(QUICK_MENU, SEC_PRIVACY, "glyph_dots_grid_3x3",
            "Top-Bar Long-Press Quick Menu", "Menu nhanh khi nhấn giữ thanh trên",
            "Long-press the top bar anywhere in Chess.com for instant access to Zen, Blindfold, Dimmer & Audio controls.",
            "Nhấn giữ thanh tiêu đề trên cùng để mở nhanh Zen Mode, Cờ mù, Lọc đêm, Âm lượng và Cài đặt X0R.",
            null, Features::quickMenuPatched),
        new Feature(CRASH_HANDLER, SEC_PRIVACY, "glyph_device_chip",
            "Global Crash Handler", "Bắt lỗi sập & Báo cáo chi tiết",
            "Catches uncaught crashes and opens a clean diagnostic screen with one-tap log copy.",
            "Bắt lỗi ngoại lệ và hiển thị màn hình chẩn đoán chi tiết kèm nút sao chép nhật ký.",
            null, Features::crashHandlerPatched),
        new Feature(LOGS, SEC_PRIVACY, "glyph_layout_list_bullet",
            "App Diagnostic Logs", "Nhật ký chẩn đoán cục bộ",
            "Keeps rotating redacted app logs locally inside Chess X0R for easy troubleshooting.",
            "Lưu nhật ký cục bộ tự động che thông tin nhạy cảm giúp chẩn đoán lỗi nhanh chóng.",
            null, Features::logsPatched),
        new Feature(CACHE_MANAGER, SEC_PRIVACY, "glyph_device_chip",
            "Storage & Cache Manager", "Quản lý bộ nhớ đệm & Dữ liệu ngoại tuyến",
            "Inspect and safely clear image caches, Lichess puzzle DB, saved reviews, and logs.",
            "Kiểm tra dung lượng và dọn dẹp an toàn bộ nhớ đệm ảnh, bài tập Lichess, phân tích đã lưu và nhật ký.",
            PAGE_CACHE, Features::cacheManagerPatched),
        new Feature(GRAYSCALE_STUDY_MODE, SEC_LOOK, "glyph_device_chip",
            "Grayscale Monochrome Study Mode", "Chế độ học cờ đơn sắc đen trắng",
            "Hardware-accelerated B&W grayscale layer for calm study sessions and zero night glare.",
            "Lớp hiển thị đen trắng tăng tốc phần cứng giúp tập trung nghiên cứu thế cờ và dịu mắt ban đêm.",
            null, Features::grayscaleStudyModePatched),
        new Feature(OUTDOOR_BOARD_BRIGHTNESS, SEC_LOOK, "glyph_device_chip",
            "Outdoor Board Brightness Boost", "Tăng độ sáng bàn cờ ngoài trời",
            "Raises window brightness (50-100%) on Chess.com screens in sunlight and restores system brightness on exit.",
            "Tăng độ sáng cửa sổ (50-100%) khi chơi cờ ngoài trời nắng và tự trả về mức hệ thống khi thoát.",
            null, Features::outdoorBoardBrightnessPatched),
        new Feature(PER_APP_PROXY_ROUTER, SEC_PRIVACY, "glyph_device_chip",
            "Per-App HTTP & SOCKS5 Proxy Router", "Bộ định tuyến Proxy HTTP & SOCKS5 riêng",
            "Routes Java HTTP/SOCKS5 traffic through your proxy while automatically bypassing LAN/localhost for sf-bridge.",
            "Định tuyến lưu lượng mạng HTTP/SOCKS5 qua proxy riêng và tự bỏ qua mạng LAN/localhost cho sf-bridge.",
            null, Features::perAppProxyRouterPatched),
        new Feature(CHESS_COLORBLIND_HIGHLIGHT_PALETTE, SEC_LOOK, "glyph_board_simple_brush",
            "Color-blind safe board & arrow palette (Okabe-Ito)", "Bảng màu bàn cờ & mũi tên thân thiện mù màu (Okabe-Ito)",
            "Applies the Okabe-Ito color-blind safe palette for highlights, checks, and manual arrows and restores stock colors when OFF.",
            "Áp dụng bảng màu Okabe-Ito thân thiện người mù màu cho ô đánh dấu, chiếu tướng và mũi tên thủ công, tự trả màu gốc khi tắt.",
            PAGE_BOARD_COLORS, Features::colorblindHighlightPalettePatched),
        new Feature(CHESS_SESSION_TILT_BREAK_GUARD, SEC_BOARD, "glyph_board_simple_badge_clock",
            "Session fatigue & tilt-break reminder timer", "Hẹn giờ nhắc nghỉ chống mệt mỏi & mất bình tĩnh",
            "Tracks continuous foreground chess duration locally and shows a gentle break reminder after your session limit.",
            "Theo dõi thời gian chơi cờ liên tục trên máy và nhắc nghỉ ngơi nhẹ nhàng giúp giữ tâm lý ổn định.",
            PAGE_STATS, Features::sessionTiltBreakGuardPatched),
        new Feature(CHESS_HIGH_CONTRAST_CLOCK_A11Y, SEC_BOARD, "glyph_circle_fill_contrast",
            "High-contrast low-time clock accessibility boost", "Đồng hồ cạn giờ tương phản cao trợ năng (WCAG AAA)",
            "Boosts chess clock visibility and low-time urgency cues to WCAG AAA contrast ratios and restores cleanly when OFF.",
            "Tăng độ tương phản đồng hồ thi đấu và cảnh báo sắp hết giờ đạt chuẩn WCAG AAA, khôi phục nguyên bản khi tắt.",
            PAGE_DISPLAY, Features::highContrastClockA11yPatched),
        new Feature(CHESS_LOCAL_PGN_NOTES_VAULT, SEC_ANALYSIS, "glyph_layout_list_bullet",
            "Offline post-game PGN & study notes vault", "Kho lưu PGN & ghi chú học cờ hậu-ván ngoại tuyến",
            "Stores up to 64 post-game PGN transcripts and personal study notes locally with clean PGN export. Strictly post-game fair-play only.",
            "Lưu tối đa 64 biên bản PGN và ghi chú học tập sau ván đấu hoàn toàn ngoại tuyến. Tuyệt đối chỉ chạy hậu-ván công bằng.",
            PAGE_STUDY_VAULT, Features::localPgnNotesVaultPatched),
        new Feature(CHESS_THERMAL_BOARD_GOVERNOR, SEC_PRIVACY, "glyph_device_chip",
            "Thermal & battery-aware board animation governor", "Điều tiết hoạt ảnh bàn cờ theo nhiệt độ & pin",
            "Caps display refresh to 60Hz and trims board animation overhead when device temperature rises or unplugged battery <= 15%.",
            "Tự hạ tần số quét về 60Hz và giảm tải hoạt ảnh bàn cờ khi máy nóng hoặc pin dưới 15% chưa cắm sạc.",
            PAGE_DISPLAY, Features::thermalBoardGovernorPatched),
    };

    private Features() {}

    public static SharedPreferences preferences() {
        Context context = Utils.context();
        return context == null ? null : context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public static boolean isMasterPaused() {
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.getBoolean(MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences prefs = preferences();
        if (prefs != null) prefs.edit().putBoolean(MASTER_PAUSE, paused).apply();
    }

    /** Features recently added or substantially upgraded in Waves 2 & 3 (for the "New" filter chip). */
    private static final Set<String> NEW_FEATURES;
    static {
        Set<String> n = new HashSet<>();
        n.add(OPENING_EXPLORER);
        n.add(SOUND_PACKS);
        n.add(PGN_EXPORT);
        n.add(FEN_STUDY_VAULT);
        n.add(CLOUD_EVAL);
        n.add(ZEN_MODE);
        n.add(SESSION_STATS);
        n.add(NIGHT_DIMMER);
        n.add(TYPOGRAPHY);
        n.add(BIOMETRIC_LOCK);
        n.add(LOCAL_CUSTOM_TITLE);
        NEW_FEATURES = Collections.unmodifiableSet(n);
    }

    public static boolean isNewFeature(String id) {
        return id != null && NEW_FEATURES.contains(id);
    }

    public static boolean defaultEnabled(String id) {
        return !DEFAULT_OFF.contains(id);
    }

    /** True if the feature is enabled AND Master Pause is not active. */
    public static boolean isEnabled(String id) {
        SharedPreferences prefs = preferences();
        if (prefs == null) return defaultEnabled(id);
        if (prefs.getBoolean(MASTER_PAUSE, false)) return false;
        return prefs.getBoolean(id, defaultEnabled(id));
    }

    /** Raw toggle value ignoring Master Pause (for rendering settings UI switches). */
    public static boolean isRawEnabled(String id) {
        SharedPreferences prefs = preferences();
        return prefs == null ? defaultEnabled(id) : prefs.getBoolean(id, defaultEnabled(id));
    }

    public static void setEnabled(String id, boolean enabled) {
        SharedPreferences prefs = preferences();
        if (prefs != null) prefs.edit().putBoolean(id, enabled).apply();
    }

    public static List<Feature> patched() {
        List<Feature> list = new ArrayList<>();
        for (Feature feature : ALL) {
            if (feature.isPatched()) list.add(feature);
        }
        return list;
    }

    public static Feature[] allFeatures() {
        return ALL;
    }

    public static Feature find(String id) {
        for (Feature f : ALL) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }

    public static int patchedCount() {
        int n = 0;
        for (Feature f : ALL) {
            if (f.isPatched()) n++;
        }
        return n;
    }

    public static int enabledCount() {
        int n = 0;
        for (Feature f : ALL) {
            if (f.isPatched() && isEnabled(f.id)) n++;
        }
        return n;
    }

    // ---- Patch-time marker stubs (rewritten to return true by markFeaturePatched) ----
    public static boolean gameReviewPatched() { return false; }
    public static boolean stockfishPatched() { return false; }
    public static boolean greatMovesPatched() { return false; }
    public static boolean computerReviewPatched() { return false; }
    public static boolean networkScanPatched() { return false; }
    public static boolean cloudEvalPatched() { return false; }
    public static boolean openingExplorerPatched() { return false; }
    public static boolean lichessPuzzlesPatched() { return false; }
    public static boolean pgnExportPatched() { return false; }
    public static boolean fenStudyVaultPatched() { return false; }

    public static boolean arrowsPatched() { return false; }
    public static boolean arrowsReviewsPatched() { return false; }
    public static boolean coordinatesPatched() { return false; }
    public static boolean blindfoldPatched() { return false; }
    public static boolean speakMovesPatched() { return false; }
    public static boolean arcadePatched() { return false; }
    public static boolean shortTimeControlsPatched() { return false; }
    public static boolean zenModePatched() { return false; }
    public static boolean keepScreenOnPatched() { return false; }
    public static boolean doubleBackExitPatched() { return false; }
    public static boolean audioControlPatched() { return false; }
    public static boolean soundPacksPatched() { return false; }
    public static boolean hapticControlPatched() { return false; }
    public static boolean sessionStatsPatched() { return false; }

    public static boolean amoledPatched() { return false; }
    public static boolean curatedPalettesPatched() { return false; }
    public static boolean accentPatched() { return false; }
    public static boolean boardColorsPatched() { return false; }
    public static boolean customHomePatched() { return false; }
    public static boolean customTabsPatched() { return false; }
    public static boolean hidePremiumPatched() { return false; }
    public static boolean limitToastsPatched() { return false; }
    public static boolean noAdsPatched() { return false; }
    public static boolean noRatingPromptsPatched() { return false; }
    public static boolean highRefreshRatePatched() { return false; }
    public static boolean nightDimmerPatched() { return false; }
    public static boolean displayControlsPatched() { return false; }
    public static boolean typographyPatched() { return false; }
    public static boolean localCustomTitlePatched() { return false; }

    public static boolean blockTelemetryPatched() { return false; }
    public static boolean sanitizeLinksPatched() { return false; }
    public static boolean biometricLockPatched() { return false; }
    public static boolean discordPatched() { return false; }
    public static boolean quickMenuPatched() { return false; }
    public static boolean crashHandlerPatched() { return false; }
    public static boolean logsPatched() { return false; }
    public static boolean cacheManagerPatched() { return false; }
    public static boolean grayscaleStudyModePatched() { return false; }
    public static boolean outdoorBoardBrightnessPatched() { return false; }
    public static boolean openingStudyFlashcardsPatched() { return false; }
    public static boolean perAppProxyRouterPatched() { return false; }
    public static boolean colorblindHighlightPalettePatched() { return false; }
    public static boolean sessionTiltBreakGuardPatched() { return false; }
    public static boolean highContrastClockA11yPatched() { return false; }
    public static boolean localPgnNotesVaultPatched() { return false; }
    public static boolean thermalBoardGovernorPatched() { return false; }
}
