package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class PageTabsTest {

    /** Stand in for the pages' tab enums (R8-renamed in the app; only the constant names matter). */
    enum CompetitionTab { DETAILS, MATCHES, STANDINGS, KNOCKOUT, STATS, PLAYER_STATS, POWER_RANKINGS, TRANSACTIONS, DRAFT, AWARDS, ODDS }

    enum TeamTab { DETAILS, MATCHES, STANDINGS, SQUAD, TOP_PLAYERS, PLAYER_STATS, STATISTICS, MEDIA }

    @Test
    public void chosenReturnsTheSelectedTabOrNull() {
        assertEquals("KNOCKOUT", PageTabs.chosen(PageTabs.COMPETITION_TABS, t -> t.equals("KNOCKOUT")));
        assertEquals("SQUAD", PageTabs.chosen(PageTabs.TEAM_TABS, t -> t.equals("SQUAD")));
        assertNull(PageTabs.chosen(PageTabs.TEAM_TABS, t -> t.equals("DETAILS")));
        assertNull(PageTabs.chosen(PageTabs.COMPETITION_TABS, t -> false));
    }

    @Test
    public void everyOfferedTabIsAConstantOfThePageEnum() {
        for (String tab : PageTabs.COMPETITION_TABS) assertEquals(tab, Enum.valueOf(CompetitionTab.class, tab).name());
        for (String tab : PageTabs.TEAM_TABS) assertEquals(tab, Enum.valueOf(TeamTab.class, tab).name());
    }

    @Test
    public void stockWithoutAFreshPageOrAnEnumType() {
        // No onCreate note (a restored page, or a hook that did not run): stock.
        assertNull(PageTabs.competitionTab(null, CompetitionTab.class));
        assertNull(PageTabs.teamTab(null, TeamTab.class));
        assertNull(PageTabs.teamTab(null, null));
        assertNull(PageTabs.competitionTab(null, String.class));
    }
}
