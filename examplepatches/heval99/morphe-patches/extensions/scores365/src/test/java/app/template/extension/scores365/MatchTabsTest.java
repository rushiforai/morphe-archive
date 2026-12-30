package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

import com.scores365.entitys.GameObj;

import app.template.extension.hevalcontrols.TestSettings;

/** Which match page tabs Hide match tabs drops and where Default match tab opens a match. */
public class MatchTabsTest {

    private enum Tab { DETAILS, LINEUPS, STANDINGS, STATISTICS, HIGHLIGHTS, NEWS, ODDS, PROPS, HEAD_2_HEAD }

    private static Map<String, Set<Object>> groups() {
        Map<String, Set<Object>> groups = new LinkedHashMap<>();
        groups.put("match", new LinkedHashSet<Object>(Arrays.asList(Tab.DETAILS, Tab.LINEUPS, Tab.STATISTICS)));
        groups.put("media", new LinkedHashSet<Object>(Arrays.asList(Tab.HIGHLIGHTS, Tab.NEWS)));
        groups.put("insights", new LinkedHashSet<Object>(Arrays.asList(Tab.ODDS, Tab.PROPS)));
        return groups;
    }

    private static MatchTabs.Check on(String... ids) {
        Set<String> set = new HashSet<>(Arrays.asList(ids));
        return set::contains;
    }

    @Test
    public void nothingIsHiddenWithEverySwitchOff() {
        Map<String, Set<Object>> groups = groups();
        MatchTabs.hide(groups, tab -> (Tab) tab, on());
        assertEquals(groups(), groups);
    }

    @Test
    public void hiddenTabsLeaveTheirGroupAndMayEmptyIt() {
        Map<String, Set<Object>> groups = groups();
        MatchTabs.hide(groups, tab -> (Tab) tab,
            on("scores365.hide_match_tab_lineups", "scores365.hide_match_tab_highlights", "scores365.hide_match_tab_news"));
        assertEquals(new LinkedHashSet<Object>(Arrays.asList(Tab.DETAILS, Tab.STATISTICS)), groups.get("match"));
        assertTrue(groups.get("media").isEmpty());
        assertEquals(2, groups.get("insights").size());
    }

    @Test
    public void detailsAndTheBettingTabsAlwaysStay() {
        for (Tab tab : new Tab[] {Tab.DETAILS, Tab.ODDS, Tab.PROPS}) assertFalse(tab.name(), MatchTabs.hides(tab, id -> true));
        assertTrue(MatchTabs.hides(Tab.HEAD_2_HEAD, id -> true));
        assertFalse(MatchTabs.hides(null, id -> true));
    }

    @Test
    public void unpatchedStubsHideNothing() {
        Map<String, Set<Object>> groups = groups();
        MatchTabs.hide(groups, MatchTabs::tabOf, id -> true);
        assertEquals(groups(), groups);
    }

    @Test
    public void theStartTabIsTheChosenOne() {
        assertNull(MatchTabs.chosen(on()));
        assertNull(MatchTabs.chosen(on("scores365.match_tab_details", "scores365.match_tab_odds")));
        assertEquals("STANDINGS", MatchTabs.chosen(on("scores365.match_tab_standings")));
    }

    @Test
    public void aStartTabMustBeOnOneOfThePages() {
        List<Object> pages = new ArrayList<>();
        pages.add(Collections.singletonMap(Tab.DETAILS, "a"));
        pages.add("an ad page");
        pages.add(Collections.singletonMap(Tab.NEWS, "b"));
        MatchTabs.Reader<Map<?, ?>> reader = page -> page instanceof Map ? (Map<?, ?>) page : null;
        assertSame(Tab.NEWS, MatchTabs.find(pages, "NEWS", reader));
        assertNull(MatchTabs.find(pages, "LINEUPS", reader));
    }

    @Test
    public void onlyTheMatchPageSwitchHidesThePageOfAMarkedMatch() {
        final GameObj live = new GameObj(false, false);
        // Default match tab and Copy match details ask this rule; the list switch alone must not count for them.
        for (boolean matchPage : new boolean[] {true, false}) {
            String surface = SpoilerFree.SURFACE_FEATURES[matchPage ? SpoilerFree.SURFACE_MATCH_HEADER : SpoilerFree.SURFACE_LISTS];
            TestSettings.start(new String[] {SpoilerFree.FEATURE_MASTER, surface}, new String[0], () -> false);
            try {
                SpoilerFree.useMarks(Collections.singleton("1"), Collections.emptySet(), false);
                assertEquals(surface, matchPage, SpoilerTabs.hides(live));
            } finally {
                SpoilerFree.useMarks(null, null, null);
                TestSettings.reset();
            }
        }
    }

    @Test
    public void aLinkToAnotherTabWins() {
        assertSame(Tab.NEWS, MatchTabs.start(Tab.NEWS, new ArrayList<>(), null));
        assertNull(MatchTabs.start(null, new ArrayList<>(), null));
        assertSame(Tab.DETAILS, MatchTabs.start(Tab.DETAILS, null, null));
    }
}
