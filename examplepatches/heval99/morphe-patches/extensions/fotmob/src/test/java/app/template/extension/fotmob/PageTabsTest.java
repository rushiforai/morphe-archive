package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Which league, team and player page tabs can be hidden and where a page starts. */
public class PageTabsTest {
    private static final PageTabs.Keys KEYS = tab -> (String) tab;

    private static List<Object> list(Object... tabs) {
        return new ArrayList<>(Arrays.asList(tabs));
    }

    @Test
    public void hiddenTabsAreDroppedByKey() {
        List<Object> tabs = list("TABLE", "FIXTURES", "NEWS", "PLAYER_STATS");
        PageTabs.hide("league", PageTabs.LEAGUE_TABS, tabs, KEYS,
            id -> id.equals("fotmob.hide_league_tab_news") || id.equals("fotmob.hide_league_tab_player_stats"));
        assertEquals(list("TABLE", "FIXTURES"), tabs);
    }

    @Test
    public void theFirstTabOfEachPageAlwaysStays() {
        List<Object> league = list("TABLE", "FIXTURES");
        PageTabs.hide("league", PageTabs.LEAGUE_TABS, league, KEYS, id -> true);
        assertEquals(list("TABLE"), league);
        List<Object> team = list("Overview", "Matches", "Squad");
        PageTabs.hide("team", PageTabs.TEAM_TABS, team, KEYS, id -> true);
        assertEquals(list("Overview"), team);
        List<Object> player = list("Profile", "Matches", "Stats", "History");
        PageTabs.hide("player", PageTabs.PLAYER_TABS, player, KEYS, id -> true);
        assertEquals(list("Profile"), player);
    }

    @Test
    public void aPageIsNeverLeftWithoutTabs() {
        List<Object> cup = list("KNOCKOUT", "FIXTURES");
        PageTabs.hide("league", PageTabs.LEAGUE_TABS, cup, KEYS, id -> true);
        assertEquals(list("KNOCKOUT", "FIXTURES"), cup);
    }

    @Test
    public void switchesOfOnePageDoNotTouchAnother() {
        List<Object> team = list("Overview", "Matches", "Stats");
        PageTabs.hide("team", PageTabs.TEAM_TABS, team, KEYS, id -> id.equals("fotmob.hide_player_tab_matches"));
        assertEquals(3, team.size());
    }

    @Test
    public void unpatchedStubHidesNothing() {
        List<Object> team = list("Overview", "Matches");
        PageTabs.hide("team", PageTabs.TEAM_TABS, team, PageTabs::keyOf, id -> true);
        assertEquals(2, team.size());
    }

    @Test
    public void theStartTabIsTheChosenOne() {
        assertNull(PageTabs.chosen("team", PageTabs.TEAM_TABS, id -> false));
        assertNull(PageTabs.chosen("team", PageTabs.TEAM_TABS, id -> id.equals("fotmob.team_tab_overview")));
        assertEquals("Squad", PageTabs.chosen("team", PageTabs.TEAM_TABS, id -> id.equals("fotmob.team_tab_squad")));
        assertEquals(1, PageTabs.indexOf(list("Overview", "Squad"), "Squad", KEYS));
        assertEquals(-1, PageTabs.indexOf(list("Overview", "Squad"), "News", KEYS));
    }

    @Test
    public void anAskedForLeagueTabWins() {
        assertEquals("NEWS", PageTabs.leagueStart("NEWS"));
    }
}
