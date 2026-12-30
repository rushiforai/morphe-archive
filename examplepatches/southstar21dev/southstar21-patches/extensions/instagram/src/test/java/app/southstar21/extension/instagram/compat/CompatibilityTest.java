package app.southstar21.extension.instagram.compat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.instagram.settings.TestPreferences;

/** What stands down for HushGram's settings, and that the page can show every known conflict. */
public class CompatibilityTest {
    private TestPreferences hush;

    @Before
    public void setUp() throws Exception {
        TestPreferences.install();
        hush = TestPreferences.create();
        TestPreferences.setContext(new ContextWrapper(null) {
            @Override
            public Context getApplicationContext() {
                return this;
            }

            @Override
            public SharedPreferences getSharedPreferences(String name, int mode) {
                return "morphe_prefs".equals(name) ? hush : TestPreferences.create();
            }
        });
        startAgain();
    }

    @After
    public void tearDown() throws Exception {
        startAgain();
        TestPreferences.uninstall();
    }

    /** As after Instagram restarts: what stands down is read once per launch. */
    private static void startAgain() throws Exception {
        Field taken = Yields.class.getDeclaredField("taken");
        taken.setAccessible(true);
        taken.set(null, null);
    }

    private static Set<Yields.Part> standingDown() {
        Set<Yields.Part> parts = EnumSet.noneOf(Yields.Part.class);
        for (Yields.Part part : Yields.Part.values()) if (Yields.yields(part)) parts.add(part);
        return parts;
    }

    @Test
    public void nothingStandsDownWithHushGramAtItsDefaults() {
        assertEquals(EnumSet.noneOf(Yields.Part.class), standingDown());
        assertFalse(Yields.bottomEdgesYieldNow());
    }

    @Test
    public void eachSettingTakesOverItsOwnPart() throws Exception {
        Object[][] cases = {
                {"hushgram_glass_tab_bar", EnumSet.of(Yields.Part.BAR)},
                {"hushgram_glass_home_buttons", EnumSet.of(Yields.Part.HOME_BUTTONS)},
                {"hushgram_glass_sheets", EnumSet.of(Yields.Part.SHEETS)},
                {"hushgram_see_through_home_top_bar",
                        EnumSet.of(Yields.Part.HEADER_GLASS, Yields.Part.BOTTOM_EDGES)},
                {"hushgram_glass_screen_edges", EnumSet.of(Yields.Part.GLASS_BAR, Yields.Part.FROSTED_EDGES,
                        Yields.Part.BOTTOM_EDGES)},
        };
        for (Object[] c : cases) {
            hush.edit().clear().commit();
            hush.putRaw((String) c[0], true);
            startAgain();
            assertEquals((String) c[0], c[1], standingDown());
        }
    }

    @Test
    public void pausedHushGramTakesNothingOver() {
        hush.putRaw("hushgram_glass_tab_bar", true);
        hush.putRaw("hushgram_glass_sheets", true);
        hush.putRaw("hushgram_paused", true);
        assertEquals(EnumSet.noneOf(Yields.Part.class), standingDown());
    }

    @Test
    public void wholeNumbersAreReadHoweverTheyAreStored() {
        assertEquals(0, HushGram.integer("hushgram_reel_tab_bar_gap", 0));
        hush.putRaw("hushgram_reel_tab_bar_gap", 30);
        assertEquals(30, HushGram.integer("hushgram_reel_tab_bar_gap", 0));
        hush.putRaw("hushgram_reel_tab_bar_gap", "12");
        assertEquals(12, HushGram.integer("hushgram_reel_tab_bar_gap", 0));
        hush.putRaw("hushgram_reel_tab_bar_gap", "much");
        assertEquals(0, HushGram.integer("hushgram_reel_tab_bar_gap", 0));
    }

    @Test
    public void theirSettingsAreFoundForTheClashes() {
        assertFalse(clash("reels_behind").theirsOn());
        assertFalse(clash("classic_layout").theirsOn());
        assertFalse(clash("reel_space").theirsOn());
        hush.putRaw("hushgram_glass_tab_bar_reels_behind", true);
        hush.putRaw("hushgram_reel_tab_bar_gap", 8);
        assertTrue(clash("reels_behind").theirsOn());
        assertTrue(clash("reel_space").theirsOn());
        // With the Classic layout reels never run behind the bar.
        hush.putRaw("hushgram_tab_bar_layout", "CLASSIC");
        assertTrue(clash("classic_layout").theirsOn());
        assertFalse(clash("reels_behind").theirsOn());
    }

    private static Compatibility.Clash clash(String id) {
        for (Compatibility.Clash clash : Compatibility.clashes(Compatibility.Source.HUSHGRAM)) {
            if (clash.id.equals(id)) return clash;
        }
        throw new AssertionError("No clash " + id);
    }

    @Test
    public void everyConflictHasItsRow() throws Exception {
        Field field = Overlaps.class.getDeclaredField("TOPICS");
        field.setAccessible(true);
        Set<Object> topics = new HashSet<>(((Map<?, ?>) field.get(null)).keySet());
        for (Compatibility.Source source : Compatibility.Source.values()) {
            List<Overlaps.Known> known = Overlaps.known(source);
            assertFalse(known.isEmpty());
            for (Overlaps.Known row : known) {
                assertNotNull(row.what);
                assertFalse(row.theirs.isEmpty() || row.ours.isEmpty() || row.what.contains("%"));
            }
            for (Compatibility.Clash c : Compatibility.clashes(source)) assertTrue(c.id, topics.remove("clash:" + c.id));
            for (Yields.Yield y : Yields.known(source)) assertTrue(y.id, topics.remove("yield:" + y.id));
        }
        assertEquals("topics nothing uses", new HashSet<>(), topics);
    }
}
