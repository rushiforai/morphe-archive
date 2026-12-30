package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Pins which match page tabs have a hide switch, which ones Spoiler-free leaves out for a marked live
// match, and that Facts and Odds are never touched by either rule.
public class MatchTabsTest {

    @Test
    public void factsAndOddsAreNeverHidden() {
        for (String key : new String[] {"Facts", "Odds"}) {
            assertFalse(MatchTabs.hideable(key));
            assertFalse(MatchTabs.spoilerHidden(key));
            assertFalse(MatchTabs.hides(key, true, true));
        }
    }

    @Test
    public void everyHideableTabHidesWithItsSwitch() {
        for (String key : MatchTabs.HIDEABLE) {
            assertTrue(key, MatchTabs.hides(key, true, false));
            assertFalse(key, MatchTabs.hides(key, false, false));
        }
    }

    @Test
    public void spoilerFreeLeavesOutTheTabsThatShowTheMatchCourse() {
        for (String key : new String[] {"Ltc", "Lineup", "Stats", "Table", "Playoff"}) {
            assertTrue(key, MatchTabs.hides(key, false, true));
        }
        // Head-to-head only lists earlier matches.
        assertFalse(MatchTabs.hides("H2H", false, true));
        assertTrue(MatchTabs.hides("H2H", true, true));
    }

    @Test
    public void spoilerSetIsInsideTheHideableSet() {
        for (String key : MatchTabs.SPOILER_HIDDEN) assertTrue(key, MatchTabs.hideable(key));
    }

    @Test
    public void switchIdsAreTheLowerCaseKeys() {
        assertEquals("fotmob.hide_match_tab_ltc", MatchTabs.switchId("Ltc"));
        assertEquals("fotmob.hide_match_tab_h2h", MatchTabs.switchId("H2H"));
        assertEquals("fotmob.hide_match_tab_playoff", MatchTabs.switchId("Playoff"));
    }

    @Test
    public void unknownAndNullKeysAreKept() {
        assertFalse(MatchTabs.hides("Something", true, true));
        assertFalse(MatchTabs.hides(null, true, true));
    }

    @Test
    public void defaultMatchTabOptionsAreTheHideableTabs() {
        assertEquals("fotmob.match_tab_lineup", MatchTabs.startOptionId("Lineup"));
        assertEquals("fotmob.match_tab_h2h", MatchTabs.startOptionId("H2H"));
        assertNull(MatchTabs.chosenStartTab(id -> false));
        assertNull(MatchTabs.chosenStartTab(id -> id.equals("fotmob.match_tab_facts") || id.equals("fotmob.match_tab_odds")));
        assertEquals("Stats", MatchTabs.chosenStartTab(id -> id.equals("fotmob.match_tab_stats")));
    }

    @Test
    public void startTabIsFoundByItsRememberedKey() {
        Object facts = new Object();
        Object lineup = new Object();
        Object stats = new Object();
        Map<Object, String> keys = new HashMap<>();
        keys.put(lineup, "Lineup");
        keys.put(stats, "Stats");
        List<Object> tabs = Arrays.asList(facts, lineup, stats);
        assertEquals(2, MatchTabs.indexOf(tabs, "Stats", keys));
        assertEquals(1, MatchTabs.indexOf(tabs, "Lineup", keys));
        // A hidden or missing tab is not in the list: the stock Facts jump runs.
        assertEquals(-1, MatchTabs.indexOf(Arrays.asList(facts, stats), "Lineup", keys));
        assertEquals(-1, MatchTabs.indexOf(null, "Lineup", keys));
    }
}
