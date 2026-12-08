package app.zaxor.extension.chess;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.chess.arrows.ArrowsBar;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.gamereview.GameReview;
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.settings.StudioThemeEngine;
import app.zaxor.extension.chess.stockfish.Analysis;
import app.zaxor.extension.chess.stockfish.ApiEngine;
import app.zaxor.extension.chess.stockfish.NetEngine;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.BackupManager;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.CacheManager;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.DoubleBackExit;
import app.zaxor.extension.chess.x0r.FenStudyVault;
import app.zaxor.extension.chess.x0r.LinkSanitizer;
import app.zaxor.extension.chess.x0r.LocalCustomTitle;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.OpeningExplorer;
import app.zaxor.extension.chess.x0r.PgnExport;
import app.zaxor.extension.chess.x0r.SessionStats;
import app.zaxor.extension.chess.x0r.SoundPacks;
import app.zaxor.extension.chess.x0r.TypographyAccessibility;
import app.zaxor.extension.chess.x0r.ZenMode;

import static org.junit.Assert.*;

public class ChessX0RExtensionTest {

    @Test
    public void fairPlayAllowlistBlocksAllLiveAndPuzzleScreens() {
        // Strictly forbidden during active play / puzzles / engineless daily analysis
        String[] blocked = {
            "com.chess.features.gameplayv6.LiveGameV6Activity",
            "com.chess.features.daily.DailyGameActivity",
            "com.chess.features.puzzles.rated.RatedPuzzlesGameActivity",
            "com.chess.features.puzzles.rush.game.RushPuzzlesGameActivity",
            "com.chess.features.puzzles.battle.PuzzlesBattleGameActivity",
            "com.chess.features.versusbots.game.BotGameActivityV2",
            "com.chess.features.guidedcoachgame.GuidedCoachGameActivity",
            "com.chess.features.analysis.selfengineless.AnalysisSelfEnginelessActivity",
            "com.chess.home.HomeActivity",
        };
        for (String screen : blocked) {
            assertFalse("Stockfish must NEVER allow " + screen, Analysis.isFairPlayAllowedScreen(screen));
            assertFalse("PGN Export must NEVER allow " + screen, PgnExport.isAllowedPostGameScreen(screen));
            assertTrue("GameReview.isLiveMatch must block " + screen, GameReview.isLiveMatch(screen));
        }
        assertTrue("GameReview.isLiveMatch must fail-closed on null", GameReview.isLiveMatch((String) null));

        // Allowed post-game / standalone / archive screens
        String[] allowed = {
            "com.chess.features.explorer.GameExplorerActivity",
            "com.chess.features.live.archive.ArchivedLiveGameActivity",
            "com.chess.features.versusbots.archive.ArchivedBotGameActivityV2",
            "com.chess.features.analysis.standalone.StandaloneAnalysisActivity",
            "com.chess.features.analysis.standalonev2.StandaloneAnalysisActivityV2",
            "com.chess.gamereview.v2.GameReviewActivity",
        };
        for (String screen : allowed) {
            assertTrue("Stockfish should allow post-game " + screen, Analysis.isFairPlayAllowedScreen(screen));
            assertTrue("PGN Export should allow post-game " + screen, PgnExport.isAllowedPostGameScreen(screen));
            assertFalse("GameReview.isLiveMatch should allow post-game " + screen, GameReview.isLiveMatch(screen));
        }
    }

    @Test
    public void vietnameseDiacriticSearchMatchesCleanly() {
        assertEquals("che do thien tap trung", ChessI18n.fold("Chế độ Thiền tập trung"));
        assertEquals("doc nuoc di", ChessI18n.fold("Đọc nước đi"));
        assertTrue(ChessI18n.matches("co mu", "Blindfold Mode", "Chế độ Cờ mù (Blindfold)"));
        assertTrue(ChessI18n.matches("doc toa do", "Speak Moves", "Đọc tọa độ & nước đi"));
        assertFalse(ChessI18n.matches("nonexistent_xyz", "Zen Mode", "Chế độ Thiền"));
    }

    @Test
    public void linkSanitizerStripsTrackingParamsOnly() {
        String dirty = "Check out this game: https://www.chess.com/game/live/123456?utm_source=share&utm_medium=android&fbclid=abc&move=12#top";
        String cleaned = LinkSanitizer.cleanText(dirty);
        assertEquals("Check out this game: https://www.chess.com/game/live/123456?move=12#top", cleaned);

        assertEquals(
            "https://www.chess.com/member/magnuscarlsen",
            LinkSanitizer.cleanUrl("https://www.chess.com/member/magnuscarlsen?ref=xyz&af_dp=chess")
        );
    }

    @Test
    public void backupManagerRedactsAllSensitiveKeys() throws Exception {
        Map<String, Object> raw = new HashMap<>();
        raw.put("zen_mode", true);
        raw.put("x0r_sound_volume_pct", 40);
        raw.put("x0r_sound_pack", SoundPacks.PACK_WOODEN);
        raw.put("x0r_zen_hide_clocks", true);
        raw.put("opening_explorer", true);
        raw.put("sound_packs", true);
        raw.put("x0r_dark_palette", "catppuccin");
        raw.put("home_hidden_tiles_v2", new HashSet<>(Arrays.asList("coach", "lessons")));
        raw.put("lichess_puzzle_rating", 1850.0f);
        raw.put("lichess_puzzle_deviation", 350.0f);
        raw.put("lichess_puzzle_volatility", 0.06f);
        raw.put("lichess_review_method", "cloud");
        raw.put("x0r_lock_pin_hash", "deadbeef");
        raw.put("x0r_lock_pin_salt", "123456");
        raw.put("discord_oauth_token", "secret-token");
        raw.put("lichess_session_cookie", "lila2=xyz");
        raw.put("lichess_cookie", "lila2=direct");
        raw.put("lichess_token", "lip_secret");
        raw.put("lichess_oauth", "oauth_secret");
        raw.put("bridge_auth_token", "lan-secret");
        raw.put("bridge_host", "192.168.1.99");
        raw.put("bridge_saved", "192.168.1.99:7892");
        raw.put("biometric_lock", false);
        raw.put("x0r_recents_shield", false);
        raw.put("x0r_master_pause", true);

        String json = BackupManager.exportMapToJson(raw);
        assertTrue(json.contains("zen_mode"));
        assertTrue(json.contains("catppuccin"));
        assertTrue(json.contains("home_hidden_tiles_v2"));
        assertTrue(json.contains("lichess_puzzle_rating"));
        assertTrue(json.contains("lichess_review_method"));
        assertFalse(json.contains("deadbeef"));
        assertFalse(json.contains("secret-token"));
        assertFalse(json.contains("lila2=xyz"));
        assertFalse(json.contains("lila2=direct"));
        assertFalse(json.contains("lip_secret"));
        assertFalse(json.contains("oauth_secret"));
        assertFalse(json.contains("lan-secret"));
        assertFalse(json.contains("192.168.1.99"));
        assertFalse(json.contains("biometric_lock"));
        assertFalse(json.contains("x0r_recents_shield"));
        assertFalse(json.contains("x0r_master_pause"));

        Map<String, Object> roundtripped = BackupManager.parseBackupJson(json);
        assertTrue(roundtripped.get("home_hidden_tiles_v2") instanceof Set);
        @SuppressWarnings("unchecked")
        Set<String> hiddenTiles = (Set<String>) roundtripped.get("home_hidden_tiles_v2");
        assertTrue(hiddenTiles.contains("coach"));
        assertTrue(hiddenTiles.contains("lessons"));
        assertTrue("Whole-number Float must stay Float after JSON round-trip", roundtripped.get("lichess_puzzle_rating") instanceof Float);
        assertEquals(1850.0f, (Float) roundtripped.get("lichess_puzzle_rating"), 0.001f);
        assertTrue(roundtripped.get("lichess_puzzle_deviation") instanceof Float);
        assertEquals(350.0f, (Float) roundtripped.get("lichess_puzzle_deviation"), 0.001f);
        assertEquals("cloud", roundtripped.get("lichess_review_method"));

        Map<String, Object> parsed = BackupManager.parseBackupJson(
            "{\"settings\":{\"zen_mode\":true,\"home_hidden_sections_v2\":[\"news\",\"watch\"],\"board_theme\":[\"poison\"],\"lichess_puzzle_rating\":\"not_a_float\",\"x0r_tilt_max_games\":\"5\",\"x0r_zen_hide_clocks\":\"true\",\"x0r_sound_pack\":123,\"bridge_host\":\"evil.example\",\"biometric_lock\":false,\"x0r_master_pause\":true,\"lichess_cookie\":\"bad\",\"unknown_injected_pref\":\"pwned\"}}"
        );
        assertEquals(Boolean.TRUE, parsed.get("zen_mode"));
        assertTrue(parsed.get("home_hidden_sections_v2") instanceof Set);
        assertNull("Non-Set key must reject JSONArray", parsed.get("board_theme"));
        assertNull("Float key must reject String", parsed.get("lichess_puzzle_rating"));
        assertNull("Int key must reject String", parsed.get("x0r_tilt_max_games"));
        assertNull("Bool key must reject String", parsed.get("x0r_zen_hide_clocks"));
        assertNull("String key must reject Integer", parsed.get("x0r_sound_pack"));
        assertNull(parsed.get("bridge_host"));
        assertNull(parsed.get("biometric_lock"));
        assertNull(parsed.get("x0r_master_pause"));
        assertNull(parsed.get("lichess_cookie"));
        assertNull("Unknown keys must be rejected by positive allowlist", parsed.get("unknown_injected_pref"));
    }

    @Test
    public void doubleBackExitRequiresSecondPressWithinWindow() {
        DoubleBackExit.reset();
        // Low boot timestamps (nowMs <= 2000L) must still require two presses
        assertTrue(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 500L, false));
        assertFalse(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 1_500L, false));

        DoubleBackExit.reset();
        assertTrue(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 10_000L, false));
        assertFalse(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 11_200L, false));
        // After reset / expiry, first press intercepts again
        assertTrue(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 15_000L, false));
        assertTrue(DoubleBackExit.shouldInterceptAt("com.chess.home.HomeActivity", 18_500L, false));

        // Screen scope separation: immediate guard covers live/daily/bot/board games; fallback guard covers HomeActivity
        assertTrue(DoubleBackExit.isImmediateGuardedScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertTrue(DoubleBackExit.isImmediateGuardedScreen("com.chess.features.daily.DailyGameActivity"));
        assertTrue(DoubleBackExit.isImmediateGuardedScreen("com.chess.realchess.ui.game.RealGameActivity"));
        assertTrue(DoubleBackExit.isImmediateGuardedScreen("com.chess.features.versusbots.game.BotGameActivityV2"));
        assertTrue(DoubleBackExit.isImmediateGuardedScreen("com.chess.features.connectedboards.ConnectedBoardGameActivity"));
        assertFalse(DoubleBackExit.isImmediateGuardedScreen("com.chess.home.HomeActivity"));
        assertFalse(DoubleBackExit.isImmediateGuardedScreen("com.chess.features.live.archive.ArchivedLiveGameActivity"));
        assertFalse(DoubleBackExit.isImmediateGuardedScreen(null));

        assertTrue(DoubleBackExit.isFallbackGuardedScreen("com.chess.home.HomeActivity"));
        assertFalse(DoubleBackExit.isFallbackGuardedScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertFalse(DoubleBackExit.isFallbackGuardedScreen(null));
    }

    @Test
    public void nightDimmerScheduleHandlesMidnightWrap() {
        assertTrue(NightDimmer.isWithinSchedule(22, 21, 6));
        assertTrue(NightDimmer.isWithinSchedule(3, 21, 6));
        assertFalse(NightDimmer.isWithinSchedule(14, 21, 6));
        assertTrue(NightDimmer.isWithinSchedule(10, 9, 17));
        assertFalse(NightDimmer.isWithinSchedule(20, 9, 17));
    }

    @Test
    public void audioVolumeScalingClampsCleanly() {
        assertEquals(0.0f, AudioHapticsControl.scaleVolumeWithPercent(1.0f, 0), 0.0001f);
        assertEquals(0.5f, AudioHapticsControl.scaleVolumeWithPercent(1.0f, 50), 0.0001f);
        assertEquals(1.0f, AudioHapticsControl.scaleVolumeWithPercent(1.0f, 150), 0.0001f);
        assertEquals(0.25f, AudioHapticsControl.scaleVolumeWithPercent(0.5f, 50), 0.0001f);
    }

    @Test
    public void helperUtilitiesAndRedactionWorkCorrectly() {
        assertEquals("GM", LocalCustomTitle.sanitizeBadge(" gm!! "));
        assertEquals("X0R99", LocalCustomTitle.sanitizeBadge("x0r-99999"));
        assertEquals("1h 5m", SessionStats.formatDuration(3_900_000L));
        assertEquals("1.50 MB", CacheManager.formatBytes(1_572_864L));
        assertEquals(6, CuratedPalettes.PALETTES.length);
        assertTrue(ZenMode.isGameScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertTrue(ZenMode.isGameScreen("com.chess.realchess.ui.game.RealGameActivity"));
        assertTrue(ZenMode.isGameScreen("com.chess.features.connectedboards.ConnectedBoardGameActivity"));
        assertFalse(ZenMode.isGameScreen("com.chess.home.HomeActivity"));

        assertTrue(SessionStats.isPuzzleScreen("com.chess.features.puzzles.rated.RatedPuzzlesGameActivity"));
        assertTrue(SessionStats.isPuzzleScreen("com.chess.features.puzzles.daily.NewDailyPuzzleActivity"));
        assertTrue(SessionStats.isPuzzleScreen("com.chess.features.puzzles.review.ReviewPuzzlesActivity"));
        assertTrue(SessionStats.isPuzzleScreen("com.chess.diagrams.puzzle.DiagramPuzzleActivity"));
        assertFalse(SessionStats.isPuzzleScreen("com.chess.home.HomeActivity"));
        assertTrue(SessionStats.isReviewScreen("com.chess.gamereview.v2.GameReviewActivity"));
        assertFalse(SessionStats.isReviewScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertFalse(SessionStats.shouldResetStretchAfterBreak(4 * 60_000L));
        assertTrue(SessionStats.shouldResetStretchAfterBreak(5 * 60_000L));

        assertEquals(85, TypographyAccessibility.clampPercent(50));
        assertEquals(115, TypographyAccessibility.clampPercent(115));
        assertEquals(135, TypographyAccessibility.clampPercent(200));
        assertEquals(0.85f, TypographyAccessibility.scaleFactorForPercent(50), 0.0001f);
        assertEquals(1.25f, TypographyAccessibility.scaleFactorForPercent(125), 0.0001f);

        String hash1 = BiometricAppLock.hashPin("1234", "saltA");
        String hash2 = BiometricAppLock.hashPin("1234", "saltB");
        assertEquals(64, hash1.length());
        assertNotEquals(hash1, hash2);

        String redacted = Utils.redact(
            "Authorization: Bearer abc123.xyz\n"
                + "Cookie: foo=bar; lila2=secret_val_2\n"
                + "{\"access_token\": \"eyJ_json_secret\", \"refresh_token\": \"ref_999\"}\n"
                + "auth super_bridge_key"
        );
        assertFalse(redacted.contains("abc123.xyz"));
        assertFalse(redacted.contains("secret_val_2"));
        assertFalse(redacted.contains("eyJ_json_secret"));
        assertFalse(redacted.contains("ref_999"));
        assertFalse(redacted.contains("super_bridge_key"));
    }

    @Test
    public void lichessAnalysisUrlFormatsFenProperly() {
        assertEquals(
            "https://lichess.org/analysis/rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR_b_KQkq_-_0_1",
            PgnExport.lichessAnalysisUrl("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1")
        );

        PgnExport.clearLastFen();
        assertNull(PgnExport.lastFen());
        PgnExport.notePositionFen(
            "com.chess.features.gameplayv6.LiveGameV6Activity",
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1"
        );
        assertNull("Live game FEN must NEVER be captured", PgnExport.lastFen());
        PgnExport.notePositionFen(
            "com.chess.features.live.archive.ArchivedLiveGameActivity",
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1"
        );
        assertEquals("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1", PgnExport.lastFen());
        PgnExport.clearLastFen();
        assertNull(PgnExport.lastFen());
    }

    @Test
    public void lichessSecurityPinsStrictHttpsOriginAndBlocksHostileSchemes() {
        assertTrue(LichessSecurity.isTrustedLichessUrl("https://lichess.org/login?referrer=/"));
        assertTrue(LichessSecurity.isTrustedLichessUrl("https://en.lichess.org/analysis"));
        assertTrue(LichessSecurity.isTrustedLichessUrl("https://LICHESS.ORG/robots.txt"));
        assertTrue(LichessSecurity.isTrustedLichessUrl("https://lichess.org/games/search?players[0]=magnus"));
        assertTrue(LichessSecurity.isTrustedLichessUrl("https://lichess.org:443/robots.txt"));

        assertTrue(LichessSecurity.isExactLichessOrigin("https://lichess.org/robots.txt"));
        assertFalse(LichessSecurity.isExactLichessOrigin("https://en.lichess.org/robots.txt"));
        assertFalse(LichessSecurity.isExactLichessOrigin("https://lichess.org:8443/robots.txt"));

        assertFalse(LichessSecurity.isTrustedLichessUrl("https://lichess.org:8443/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("http://lichess.org/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("javascript:alert(1)"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("file:///etc/passwd"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("content://com.chess.provider/db"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("intent://lichess.org/#Intent;scheme=https;end"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("https://evil-lichess.org/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("https://lichess.org.evil.com/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("https://lichess.org@evil.com/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl("https://lichess.org\\@evil.com/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl(" https://lichess.org/login"));
        assertFalse(LichessSecurity.isTrustedLichessUrl(null));
        assertFalse(LichessSecurity.isTrustedLichessUrl(""));

        assertTrue(LichessSecurity.isSafeExternalBrowserUrl("https://lichess.org/AbCd1234"));
        assertTrue(LichessSecurity.isSafeExternalBrowserUrl("http://example.com/path?a[0]=1"));
        assertFalse(LichessSecurity.isSafeExternalBrowserUrl("https://lichess.org@evil.com/phish"));
        assertFalse(LichessSecurity.isSafeExternalBrowserUrl(" https://example.com"));
        assertFalse(LichessSecurity.isSafeExternalBrowserUrl("javascript:void(0)"));
        assertFalse(LichessSecurity.isSafeExternalBrowserUrl("file:///sdcard/x.html"));
        assertFalse(LichessSecurity.isSafeExternalBrowserUrl("intent://foo#Intent;end"));
    }

    @Test
    public void speechDescribeMoveProducesReadableNotation() {
        String knightMove = Speech.describeMove(
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",
            "rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R",
            true
        );
        assertNotNull(knightMove);
        assertTrue(knightMove.contains("f 3"));

        String castles = Speech.describeMove(
            "rnbqk2r/pppp1ppp/5n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R",
            "rnbqk2r/pppp1ppp/5n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1",
            true
        );
        assertNotNull(castles);
        assertTrue(castles.contains("Castles") || castles.contains("Nhập thành"));

        assertNull(Speech.describeMove(null, "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR", true));
        assertNull(Speech.describeMove("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR", null, true));

        assertEquals(5, Analysis.SF_ELO_PRESETS.length);
        assertEquals(4, ApiEngine.PROVIDERS.length);
    }

    /** Minimal Compose MutableState interface shape expected by ArrowsBar.bindState/readState. */
    public interface FakeState {
        Object getValue();
    }

    public interface FakeMutableState extends FakeState {
        void setValue(Object value);
    }

    @Test
    public void arrowsBarReadStateAndBindStateWorkReflectively() {
        ArrowsBar.resetForTest();
        try {
            assertTrue("needsState should be true before bindState", ArrowsBar.needsState());
            assertNull("readState should return null before bindState", ArrowsBar.readState());

            final Object[] holder = {0};
            final int[] reads = {0};
            FakeMutableState state = new FakeMutableState() {
                @Override
                public Object getValue() {
                    reads[0]++;
                    return holder[0];
                }

                @Override
                public void setValue(Object value) {
                    holder[0] = value;
                }
            };

            ArrowsBar.bindState(state);
            assertFalse("needsState should be false after bindState", ArrowsBar.needsState());
            assertSame("readState must return bound MutableState", state, ArrowsBar.readState());
            assertTrue("readState must read Compose state so UI subscribes to invalidations", reads[0] >= 2);

            ArrowsBar.changed();
            assertEquals("ArrowsBar.changed() must increment Compose state to trigger recomposition", 1, holder[0]);
            ArrowsBar.changed();
            assertEquals(2, holder[0]);
        } finally {
            ArrowsBar.resetForTest();
        }
    }

    @Test
    public void waveF_netEngineLanGuardAndBackupStringSetRoundTrip() throws Exception {
        // SSRF guard: LAN/loopback/link-local allowed; public internet & 0.0.0.0 rejected
        assertTrue(NetEngine.isLanAddress(java.net.InetAddress.getByName("127.0.0.1")));
        assertTrue(NetEngine.isLanAddress(java.net.InetAddress.getByName("192.168.1.42")));
        assertTrue(NetEngine.isLanAddress(java.net.InetAddress.getByName("10.0.0.8")));
        assertTrue(NetEngine.isLanAddress(java.net.InetAddress.getByName("169.254.1.2")));
        assertFalse(NetEngine.isLanAddress(java.net.InetAddress.getByName("8.8.8.8")));
        assertFalse(NetEngine.isLanAddress(java.net.InetAddress.getByName("1.1.1.1")));
        assertFalse(NetEngine.isLanAddress(java.net.InetAddress.getByName("0.0.0.0")));
        assertFalse(NetEngine.isLanAddress(null));

        // BackupManager: real Set<String> key (home_hidden_tiles_v2) + newly allowlisted keys round-trip cleanly
        Map<String, Object> sample = new HashMap<>();
        java.util.Set<String> hiddenTiles = new java.util.HashSet<>(java.util.Arrays.asList("news", "watch"));
        sample.put("home_hidden_tiles_v2", hiddenTiles);
        sample.put("lichess_puzzle_target", 1800);
        sample.put("bridge_threads", 4);
        sample.put("bridge_token", "MUST_NEVER_EXPORT");
        sample.put("welcome_shown", true);
        String exported = BackupManager.exportMapToJson(sample);
        assertFalse(exported.contains("MUST_NEVER_EXPORT"));
        assertFalse(exported.contains("welcome_shown"));
        assertTrue(exported.contains("lichess_puzzle_target"));
        assertTrue(exported.contains("bridge_threads"));
        Map<String, Object> parsed = BackupManager.parseBackupJson(exported);
        assertEquals(1800, ((Number) parsed.get("lichess_puzzle_target")).intValue());
        assertEquals(4, ((Number) parsed.get("bridge_threads")).intValue());
        assertTrue(parsed.get("home_hidden_tiles_v2") instanceof java.util.Set);
        assertEquals(hiddenTiles, parsed.get("home_hidden_tiles_v2"));

        // Wave G security regression: strict typed allowlist (zero untyped prefix fallback) + Float overflow rejection
        Map<String, Object> strict = BackupManager.parseBackupJson(
            "{\"settings\":{\"board_dark\":-16777216,\"board_app_theme\":true,\"review_engines\":2,\"tabs_shown\":\"Puzzles,Learn\","
            + "\"board_injected\":\"evil\",\"review_unknown\":123,\"board_dark_wrong\":\"not_int\","
            + "\"stockfish_elo\":\"not_int\",\"lichess_puzzle_rating\":1e308}}"
        );
        assertEquals(Integer.valueOf(-16777216), strict.get("board_dark"));
        assertEquals(Boolean.TRUE, strict.get("board_app_theme"));
        assertEquals(Integer.valueOf(2), strict.get("review_engines"));
        assertEquals("Puzzles,Learn", strict.get("tabs_shown"));
        assertNull("Arbitrary prefix key must be rejected", strict.get("board_injected"));
        assertNull("Arbitrary review_ key must be rejected", strict.get("review_unknown"));
        assertNull("Wrong-typed int key must be rejected", strict.get("stockfish_elo"));
        assertNull("Double overflowing Float.POSITIVE_INFINITY must be rejected", strict.get("lichess_puzzle_rating"));
    }

    @Test
    public void openingExplorerIdentifiesOfflineEcoAndTranspositions() {
        assertTrue(OpeningExplorer.bookSize() >= 70);

        OpeningExplorer.Opening najdorf = OpeningExplorer.identify("rnbqkb1r/1p2pppp/p2p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R w KQkq - 0 6");
        assertNotNull(najdorf);
        assertEquals("B90", najdorf.eco);
        assertTrue(najdorf.name.contains("Najdorf"));

        OpeningExplorer.Opening berlin = OpeningExplorer.identify("r1bqkb1r/pppp1ppp/2n2n2/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4");
        assertNotNull(berlin);
        assertEquals("C65", berlin.eco);

        OpeningExplorer.Opening london = OpeningExplorer.identify("rnbqkb1r/ppp1pppp/5n2/3p4/3P1B2/5N2/PPP1PPPP/RN1QKB1R b KQkq - 3 3");
        assertNotNull(london);
        assertEquals("D02", london.eco);

        assertNull(OpeningExplorer.identify("8/8/8/8/8/8/8/4K2k w - - 0 1"));
        assertNull(OpeningExplorer.identify(null));
    }

    @Test
    public void soundPacksClassifyEventsAndSynthesizeValidWav() {
        assertEquals(SoundPacks.EV_MOVE, SoundPacks.classifyAssetPath("sounds/game-actions/move-self.mp3"));
        assertEquals(SoundPacks.EV_CAPTURE, SoundPacks.classifyAssetPath("sounds/game-actions/capture.mp3"));
        assertEquals(SoundPacks.EV_CHECK, SoundPacks.classifyAssetPath("sounds/game-actions/move-check.mp3"));
        assertEquals(SoundPacks.EV_CASTLE, SoundPacks.classifyAssetPath("sounds/game-actions/castle.mp3"));
        assertEquals(SoundPacks.EV_PROMOTE, SoundPacks.classifyAssetPath("sounds/game-actions/promote.mp3"));
        assertEquals(SoundPacks.EV_GAME_END, SoundPacks.classifyAssetPath("sounds/game-events/game-win.mp3"));
        assertEquals(SoundPacks.EV_ILLEGAL, SoundPacks.classifyAssetPath("sounds/game-actions/illegal.mp3"));
        assertEquals(SoundPacks.EV_NONE, SoundPacks.classifyAssetPath("sounds/onboarding-signup/affirm.mp3"));

        String[] customPacks = {SoundPacks.PACK_WOODEN, SoundPacks.PACK_LICHESS, SoundPacks.PACK_MARBLE, SoundPacks.PACK_FELT, SoundPacks.PACK_RETRO};
        for (String pack : customPacks) {
            byte[] wav = SoundPacks.synthesizeWav(pack, SoundPacks.EV_MOVE);
            assertTrue("WAV too short for " + pack, wav.length > 1000);
            assertEquals('R', (char) wav[0]);
            assertEquals('I', (char) wav[1]);
            assertEquals('F', (char) wav[2]);
            assertEquals('F', (char) wav[3]);
            assertEquals('W', (char) wav[8]);
            assertEquals('A', (char) wav[9]);
            assertEquals('V', (char) wav[10]);
            assertEquals('E', (char) wav[11]);
            // Verify non-silent waveform energy
            long energy = 0L;
            for (int i = 44; i + 1 < wav.length; i += 2) {
                short sample = (short) ((wav[i] & 0xFF) | (wav[i + 1] << 8));
                energy += Math.abs(sample);
            }
            assertTrue("Synthesized WAV must not be silent for " + pack, energy > 50_000L);
        }
    }

    @Test
    public void pgnExportReconstructsMovesAndCooldownTracksTime() {
        assertEquals("e4", PgnExport.inferSanMove(
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR"
        ));
        assertEquals("Nf3", PgnExport.inferSanMove(
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR",
            "rnbqkbnr/pppppppp/8/8/4P3/5N2/PPPP1PPP/RNBQKB1R"
        ));
        assertEquals("O-O", PgnExport.inferSanMove(
            "rnbqk2r/pppp1ppp/5n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R",
            "rnbqk2r/pppp1ppp/5n2/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQ1RK1"
        ));
        // En passant: white pawn on e5 captures black pawn on d5 -> exd6 (NOT d5d6!)
        assertEquals("exd6", PgnExport.inferSanMove(
            "rnbqkbnr/ppp1pppp/8/3pP3/8/8/PPPP1PPP/RNBQKBNR",
            "rnbqkbnr/ppp1pppp/3P4/8/8/8/PPPP1PPP/RNBQKBNR"
        ));
        // Pawn promotion: e7 -> e8=Q
        assertEquals("e8=Q", PgnExport.inferSanMove(
            "8/4P2k/8/8/8/8/8/4K3",
            "4Q3/7k/8/8/8/8/8/4K3"
        ));

        OpeningExplorer.Opening op = new OpeningExplorer.Opening("B90", "Sicilian: Najdorf Variation");
        String startFen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        String curFen = "rnbqkb1r/1p2pppp/p2p1n2/8/3NP3/2N5/PPP2PPP/R1BQKB1R w KQkq - 0 6";
        String pgnFromStart = PgnExport.buildFullPgn(
            startFen,
            curFen,
            Arrays.asList("e4", "c5", "Nf3", "d6"),
            op
        );
        assertTrue(pgnFromStart.contains("[ECO \"B90\"]"));
        assertTrue(pgnFromStart.contains("[Opening \"Sicilian: Najdorf Variation\"]"));
        assertTrue(pgnFromStart.contains("1. e4 c5 2. Nf3 d6 *"));
        assertFalse("Movetext from initial position must NOT emit contradictory end-position [FEN]", pgnFromStart.contains("[FEN "));

        String pgnPositionOnly = PgnExport.buildFullPgn(curFen, curFen, null, op);
        assertTrue(pgnPositionOnly.contains("[SetUp \"1\"]"));
        assertTrue(pgnPositionOnly.contains("[FEN \"" + curFen + "\"]"));

        SessionStats.clearCooldown();
        assertEquals(0L, SessionStats.cooldownRemainingMs());
        SessionStats.startCooldownMinutes(15);
        assertTrue(SessionStats.cooldownRemainingMs() > 14 * 60_000L);
        SessionStats.clearCooldown();
        assertEquals(0L, SessionStats.cooldownRemainingMs());
    }

    @Test
    public void studioThemeEngineProvides10PresetsAccessibleContrastAndBackupKeys() throws Exception {
        assertEquals(10, StudioThemeEngine.PRESETS.length);
        Set<String> seenIds = new HashSet<>();
        for (StudioThemeEngine.Preset p : StudioThemeEngine.PRESETS) {
            assertNotNull(p.id);
            assertTrue("Duplicate Studio preset id: " + p.id, seenIds.add(p.id));
            assertFalse(p.nameEn.isEmpty());
            assertFalse(p.nameVi.isEmpty());
            assertFalse(p.tagEn.isEmpty());
            assertFalse(p.tagVi.isEmpty());
            assertSame(p, StudioThemeEngine.findPreset(p.id));

            // WCAG AA contrast check (>= 4.5:1) for contrastInk on both primary and secondary accents
            int inkPrimary = StudioThemeEngine.contrastInk(p.accentPrimary);
            double crPrimary = StudioThemeEngine.contrastRatio(inkPrimary, p.accentPrimary);
            assertTrue("Low contrast on primary accent for " + p.id + ": " + crPrimary, crPrimary >= 4.5);

            int inkSecondary = StudioThemeEngine.contrastInk(p.accentSecondary);
            double crSecondary = StudioThemeEngine.contrastRatio(inkSecondary, p.accentSecondary);
            assertTrue("Low contrast on secondary accent for " + p.id + ": " + crSecondary, crSecondary >= 4.5);

            // WCAG AA (>= 4.5:1) dual-stop gradient check across BOTH ends for every preset
            int[] grad = StudioThemeEngine.harmonizeGradientWithInk(p.accentPrimary, p.accentSecondary);
            double g1 = StudioThemeEngine.contrastRatio(grad[2], grad[0]);
            double g2 = StudioThemeEngine.contrastRatio(grad[2], grad[1]);
            assertTrue("Gradient start contrast < 4.5 for " + p.id + ": " + g1, g1 >= 4.5);
            assertTrue("Gradient end contrast < 4.5 for " + p.id + ": " + g2, g2 >= 4.5);
        }

        // Light Mode category hues must achieve WCAG AA (>= 4.5:1) on pure white cards
        for (String sec : Features.SECTIONS) {
            int[] lightCols = StudioThemeEngine.semanticCategoryColors(sec, true, false, false, 0xFF047857, 0xFF0E7490);
            double cr = StudioThemeEngine.contrastRatio(lightCols[0], 0xFFFFFFFF);
            assertTrue("Light mode category color < 4.5:1 for " + sec + ": " + cr, cr >= 4.5);
        }

        // Pure color helpers (pure Java bit-math, zero Android Color stub dependency)
        assertEquals(0x8010B981, StudioThemeEngine.withAlpha(0xFF10B981, 0x80));
        assertEquals(0xFF808080, StudioThemeEngine.blend(0xFF000000, 0xFFFFFFFF, 0.5f));
        assertTrue(StudioThemeEngine.contrastRatio(0xFFFFFFFF, 0xFF000000) > 20.9);
        assertTrue(Features.isNewFeature(Features.OPENING_EXPLORER));
        assertTrue(Features.isNewFeature(Features.SOUND_PACKS));
        assertFalse(Features.isNewFeature(Features.CURATED_PALETTES));
        assertFalse(Features.isNewFeature(Features.NO_ADS));

        // BackupManager round-trip + strict type checking for ALL 13 Studio v2 keys
        Map<String, Object> studioPrefs = new HashMap<>();
        studioPrefs.put(StudioThemeEngine.PREF_THEME_MODE, StudioThemeEngine.MODE_LIGHT);
        studioPrefs.put(StudioThemeEngine.PREF_PRESET, StudioThemeEngine.PRESET_AURORA);
        studioPrefs.put(StudioThemeEngine.PREF_CUSTOM_ACCENT, 0xFFEC4899);
        studioPrefs.put(StudioThemeEngine.PREF_USE_CUSTOM_ACCENT, true);
        studioPrefs.put(StudioThemeEngine.PREF_CORNER_DP, 22);
        studioPrefs.put(StudioThemeEngine.PREF_DENSITY, StudioThemeEngine.DENSITY_SPACIOUS);
        studioPrefs.put(StudioThemeEngine.PREF_ICON_STYLE, StudioThemeEngine.ICON_GRADIENT);
        studioPrefs.put(StudioThemeEngine.PREF_SURFACE_STYLE, StudioThemeEngine.SURFACE_GLASS);
        studioPrefs.put(StudioThemeEngine.PREF_HEADER_GRADIENT, true);
        studioPrefs.put(StudioThemeEngine.PREF_ANIM_MODE, StudioThemeEngine.ANIM_SMOOTH);
        studioPrefs.put(StudioThemeEngine.PREF_HAPTICS, true);
        studioPrefs.put(StudioThemeEngine.PREF_FAVORITES, new HashSet<>(Arrays.asList("stockfish", "zen_mode")));
        studioPrefs.put(StudioThemeEngine.PREF_RECENT, "stockfish,opening_explorer");

        String exported = BackupManager.exportMapToJson(studioPrefs);
        assertTrue(exported.contains("aurora_neon"));
        assertTrue(exported.contains("studio_favorites"));
        assertTrue(exported.contains("studio_custom_accent"));
        Map<String, Object> restored = BackupManager.parseBackupJson(exported);
        assertEquals(StudioThemeEngine.MODE_LIGHT, restored.get(StudioThemeEngine.PREF_THEME_MODE));
        assertEquals(StudioThemeEngine.PRESET_AURORA, restored.get(StudioThemeEngine.PREF_PRESET));
        assertEquals(0xFFEC4899, ((Number) restored.get(StudioThemeEngine.PREF_CUSTOM_ACCENT)).intValue());
        assertEquals(Boolean.TRUE, restored.get(StudioThemeEngine.PREF_USE_CUSTOM_ACCENT));
        assertEquals(22, ((Number) restored.get(StudioThemeEngine.PREF_CORNER_DP)).intValue());
        assertEquals(Boolean.TRUE, restored.get(StudioThemeEngine.PREF_HEADER_GRADIENT));
        assertEquals("stockfish,opening_explorer", restored.get(StudioThemeEngine.PREF_RECENT));
        assertTrue(restored.get(StudioThemeEngine.PREF_FAVORITES) instanceof Set);
        @SuppressWarnings("unchecked")
        Set<String> favs = (Set<String>) restored.get(StudioThemeEngine.PREF_FAVORITES);
        assertTrue(favs.contains("stockfish"));
        assertTrue(favs.contains("zen_mode"));

        // Poisoned types on studio keys must be rejected cleanly
        Map<String, Object> bad = BackupManager.parseBackupJson(
            "{\"settings\":{\"studio_corner_dp\":\"22\",\"studio_theme_mode\":123,"
                + "\"studio_haptics\":\"yes\",\"studio_custom_accent\":\"#FF00FF\","
                + "\"studio_use_custom_accent\":1,\"studio_recent\":42,\"studio_favorites\":\"not_an_array\"}}");
        assertNull(bad.get(StudioThemeEngine.PREF_CORNER_DP));
        assertNull(bad.get(StudioThemeEngine.PREF_THEME_MODE));
        assertNull(bad.get(StudioThemeEngine.PREF_HAPTICS));
        assertNull(bad.get(StudioThemeEngine.PREF_CUSTOM_ACCENT));
        assertNull(bad.get(StudioThemeEngine.PREF_USE_CUSTOM_ACCENT));
        assertNull(bad.get(StudioThemeEngine.PREF_RECENT));
        assertNull(bad.get(StudioThemeEngine.PREF_FAVORITES));
    }

    @Test
    public void fenStudyVaultEnforcesFairPlayAndRoundTrips() {
        assertFalse(FenStudyVault.canBookmarkScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertFalse(FenStudyVault.canBookmarkScreen("com.chess.features.daily.DailyGameActivity"));
        assertFalse(FenStudyVault.canBookmarkScreen("com.chess.features.puzzles.rated.RatedPuzzlesGameActivity"));
        assertFalse(FenStudyVault.canBookmarkScreen(null));
        assertTrue(FenStudyVault.canBookmarkScreen("com.chess.gamereview.v2.GameReviewActivity"));
        assertTrue(FenStudyVault.canBookmarkScreen("com.chess.features.live.archive.ArchivedLiveGameActivity"));

        String fen1 = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3";
        String fen2 = "r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4";
        assertTrue(FenStudyVault.isValidFen(fen1));
        assertFalse(FenStudyVault.isValidFen("not a fen"));

        java.util.List<FenStudyVault.Entry> list = FenStudyVault.upsertEntry(null, fen1, "C44", "King's Knight", "Check {Rxc3+}", 1_700_000_000_000L);
        assertEquals(1, list.size());
        assertEquals("Check (Rxc3+)", list.get(0).note);

        // Deduplicates same placement + side to move
        list = FenStudyVault.upsertEntry(list, fen1, "C44", "King's Knight", "Updated note", 1_700_000_010_000L);
        assertEquals(1, list.size());
        assertEquals("Updated note", list.get(0).note);

        list = FenStudyVault.upsertEntry(list, fen2, "C50", "Italian Game", "Ng5 motif", 1_700_000_020_000L);
        assertEquals(2, list.size());
        assertEquals("C50", list.get(0).eco);

        String json = FenStudyVault.serialize(list);
        java.util.List<FenStudyVault.Entry> restored = FenStudyVault.deserialize(json);
        assertEquals(2, restored.size());
        assertEquals("Ng5 motif", restored.get(0).note);
        assertEquals("Updated note", restored.get(1).note);

        String pack = FenStudyVault.exportStudyPack(restored);
        assertTrue(pack.contains("[SetUp \"1\"]"));
        assertTrue(pack.contains("[FEN \"" + fen2 + "\"]"));
        assertTrue(pack.contains("{ Ng5 motif } *"));
        assertTrue(pack.contains("[ECO \"C44\"]"));

        java.util.List<FenStudyVault.Entry> afterRemove = FenStudyVault.removeEntry(restored, FenStudyVault.positionKey(fen2));
        assertEquals(1, afterRemove.size());
        assertEquals(FenStudyVault.positionKey(fen1), afterRemove.get(0).key);
    }
}
