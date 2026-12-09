// extensions/chess/src/test/java/app/zaxor/extension/chess/x0r/ChessWaveVStudioTest.java
// Java / Pure JVM JUnit 4 / ON & OFF + Strict Fair-Play behavioral unit tests for all 5 Chess.com Wave V patches

package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.chess.gamereview.GameReview;

import static org.junit.Assert.*;

public final class ChessWaveVStudioTest {

    @Before
    public void setUp() {
        ChessWaveVStudio.resetForTesting();
    }

    @Test
    public void colorblindOkabeItoPalette_appliesWhenOnAndRestoresStockWhenOff() {
        int stock = 0xFF769656;
        assertEquals(ChessWaveVStudio.OKABE_DARK_SQUARE,
                ChessWaveVStudio.resolvePaletteColor("dark_square", stock, true));
        assertEquals(ChessWaveVStudio.OKABE_ARROW_PRIMARY,
                ChessWaveVStudio.resolvePaletteColor("arrow_primary", stock, true));
        assertEquals(stock,
                ChessWaveVStudio.resolvePaletteColor("dark_square", stock, false));
        assertEquals(ChessWaveVStudio.OKABE_LIGHT_SQUARE,
                ChessWaveVStudio.resolveColorblindColor("light_square", stock, true));
        assertEquals(ChessWaveVStudio.OKABE_CHECK_HIGHLIGHT,
                ChessWaveVStudio.resolveColorblindColor("check_highlight", stock, true));
        assertEquals(stock,
                ChessWaveVStudio.resolveColorblindColor("arrow_primary", stock, false));
    }

    @Test
    public void sessionTiltBreakGuard_triggersAtLimitWithCooldownAndOffSuppresses() {
        assertFalse(ChessWaveVStudio.isTiltBreakDue(50 * 60_000L, 40, 5_000_000L, 0L, false));
        assertFalse(ChessWaveVStudio.isTiltBreakDue(39 * 60_000L, 40, 5_000_000L, 0L, true));
        assertTrue(ChessWaveVStudio.isTiltBreakDue(40 * 60_000L, 40, 5_000_000L, 0L, true));
        assertFalse(ChessWaveVStudio.isTiltBreakDue(45 * 60_000L, 40, 5_100_000L, 5_000_000L, true));
        assertTrue(ChessWaveVStudio.isTiltBreakDue(60 * 60_000L, 40, 6_000_000L, 5_000_000L, true));
    }

    @Test
    public void highContrastClockA11y_parsesClocksWcagContrastAndOnOffToggle() {
        assertEquals(24, ChessWaveVStudio.parseClockSeconds("0:24"));
        assertEquals(8, ChessWaveVStudio.parseClockSeconds("0:08.5"));
        assertEquals(195, ChessWaveVStudio.parseClockSeconds("3:15"));
        assertEquals(-1, ChessWaveVStudio.parseClockSeconds("12:99"));
        assertEquals(-1, ChessWaveVStudio.parseClockSeconds("Resign"));

        assertTrue(ChessWaveVStudio.computeContrastRatio(
                ChessWaveVStudio.CLOCK_LOW_TIME_FG, ChessWaveVStudio.CLOCK_LOW_TIME_BG) >= 7.0);
        assertTrue(ChessWaveVStudio.computeContrastRatio(
                ChessWaveVStudio.CLOCK_NORMAL_FG, ChessWaveVStudio.CLOCK_NORMAL_BG) >= 12.0);

        assertEquals(ChessWaveVStudio.CLOCK_LOW_TIME_BG, ChessWaveVStudio.resolveClockBackgroundColor(15, true));
        assertEquals(ChessWaveVStudio.CLOCK_NORMAL_BG, ChessWaveVStudio.resolveClockBackgroundColor(120, true));
        assertEquals(0, ChessWaveVStudio.resolveClockBackgroundColor(15, false));
    }

    @Test
    public void localPgnNotesVault_enforcesPostGameFairPlayAndOnOff() {
        MemPrefs sp = new MemPrefs();
        // STRICT FAIR-PLAY: must reject null, empty, blank, live game, and rated puzzle screens even when ON!
        assertTrue(GameReview.isLiveMatch((String) null));
        assertTrue(GameReview.isLiveMatch(""));
        assertTrue(GameReview.isLiveMatch("   "));
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, null, "C50", "NullScreen", "1. e4 e5", "Nope", true));
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, "", "C50", "EmptyScreen", "1. e4 e5", "Nope", true));
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, "   ", "C50", "BlankScreen", "1. e4 e5", "Nope", true));
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, "com.chess.features.gameplayv6.LiveGameV6Activity", "C50", "Live", "1. e4 e5", "Nope", true));
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, "com.chess.features.puzzles.rated.RatedPuzzlesGameActivity", "C50", "Puzzle", "1. e4 e5", "Nope", true));
        assertFalse(ChessWaveVStudio.isAllowedVaultUiScreen(null));
        assertFalse(ChessWaveVStudio.isAllowedVaultUiScreen(""));
        assertFalse(ChessWaveVStudio.isAllowedVaultUiScreen("com.chess.features.gameplayv6.LiveGameV6Activity"));
        assertTrue(ChessWaveVStudio.isAllowedVaultUiScreen("app.zaxor.extension.chess.settings.ChessX0RSettingsActivity"));
        assertTrue(ChessWaveVStudio.isAllowedVaultUiScreen("com.chess.gamereview.v2.GameReviewActivity"));

        // OFF state blocks saving and returns empty export
        assertFalse(ChessWaveVStudio.savePgnStudyNote(
                sp, "com.chess.gamereview.v2.GameReviewActivity", "B90", "Study", "1. e4 c5", "Note", false));
        assertEquals("", ChessWaveVStudio.exportPgnStudyPack(sp, false));

        // ON state allows finished GameReviewActivity and exports valid PGN study pack
        assertTrue(ChessWaveVStudio.savePgnStudyNote(
                sp, "com.chess.gamereview.v2.GameReviewActivity", "b90", "Najdorf\u202E Review", "1. e4 c5 2. Nf3 d6", "Key endgame plan\u0007", true));
        List<ChessWaveVStudio.PgnStudyEntry> notes = ChessWaveVStudio.listPgnStudyNotes(sp, true);
        assertEquals(1, notes.size());
        assertEquals("B90", notes.get(0).eco);
        assertEquals("Najdorf Review", notes.get(0).title);
        String pgnPack = ChessWaveVStudio.exportPgnStudyPack(sp, true);
        assertTrue(pgnPack.contains("[ECO \"B90\"]"));
        assertTrue(pgnPack.contains("Key endgame plan"));
        assertTrue(ChessWaveVStudio.listPgnStudyNotes(sp, false).isEmpty());
        assertFalse(ChessWaveVStudio.deletePgnStudyNote(sp, notes.get(0).id, false));
        assertTrue(ChessWaveVStudio.deletePgnStudyNote(sp, notes.get(0).id, true));
        assertTrue(ChessWaveVStudio.listPgnStudyNotes(sp, true).isEmpty());
    }

    @Test
    public void thermalBoardGovernor_throttlesUnderThermalOrLowBatteryAndRestoresOff() {
        assertTrue(ChessWaveVStudio.shouldThrottleBoardAnimations(true, 2, 80, true));
        assertTrue(ChessWaveVStudio.shouldThrottleBoardAnimations(true, 0, 12, false));
        assertFalse(ChessWaveVStudio.shouldThrottleBoardAnimations(true, 0, 12, true));
        assertFalse(ChessWaveVStudio.shouldThrottleBoardAnimations(true, 0, 75, false));
        assertFalse(ChessWaveVStudio.shouldThrottleBoardAnimations(false, 3, 5, false));

        assertEquals(0.5f, ChessWaveVStudio.resolveAnimationScale(true, 2, 80, false), 0.001f);
        assertEquals(1.0f, ChessWaveVStudio.resolveAnimationScale(false, 2, 80, false), 0.001f);
    }

    private static final class MemPrefs implements SharedPreferences {
        private final Map<String, Object> m = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(m); }
        @Override public String getString(String k, String d) { return m.get(k) instanceof String ? (String) m.get(k) : d; }
        @Override public Set<String> getStringSet(String k, Set<String> d) { return d; }
        @Override public int getInt(String k, int d) { return m.get(k) instanceof Integer ? (Integer) m.get(k) : d; }
        @Override public long getLong(String k, long d) { return m.get(k) instanceof Long ? (Long) m.get(k) : d; }
        @Override public float getFloat(String k, float d) { return m.get(k) instanceof Float ? (Float) m.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return m.get(k) instanceof Boolean ? (Boolean) m.get(k) : d; }
        @Override public boolean contains(String k) { return m.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                @Override public Editor putString(String k, String v) { m.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { m.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { m.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { m.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { m.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { m.put(k, v); return this; }
                @Override public Editor remove(String k) { m.remove(k); return this; }
                @Override public Editor clear() { m.clear(); return this; }
                @Override public boolean commit() { return true; }
                @Override public void apply() {}
            };
        }
    }
}
