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
import app.zaxor.extension.chess.stockfish.Analysis;
import app.zaxor.extension.chess.stockfish.ApiEngine;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.BackupManager;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.CacheManager;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.DoubleBackExit;
import app.zaxor.extension.chess.x0r.LinkSanitizer;
import app.zaxor.extension.chess.x0r.LocalCustomTitle;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.PgnExport;
import app.zaxor.extension.chess.x0r.SessionStats;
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
            "{\"settings\":{\"zen_mode\":true,\"home_hidden_sections_v2\":[\"news\",\"watch\"],\"board_theme\":[\"poison\"],\"lichess_puzzle_rating\":\"not_a_float\",\"bridge_host\":\"evil.example\",\"biometric_lock\":false,\"x0r_master_pause\":true,\"lichess_cookie\":\"bad\",\"unknown_injected_pref\":\"pwned\"}}"
        );
        assertEquals(Boolean.TRUE, parsed.get("zen_mode"));
        assertTrue(parsed.get("home_hidden_sections_v2") instanceof Set);
        assertNull("Non-Set key must reject JSONArray", parsed.get("board_theme"));
        assertNull("Float key must reject String", parsed.get("lichess_puzzle_rating"));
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
}
