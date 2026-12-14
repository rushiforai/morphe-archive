package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MatchTabTest {

    /** The offered subset of the app's DetailTabs constants (names only matter). */
    enum DetailTabs { SUMMARY, STATISTICS, LINEUPS, LIVE_COMMENTS, MATCH_HISTORY, H2H, STANDINGS }

    @Test
    public void chosenReturnsTheSelectedTabOrNull() {
        assertEquals("H2H", MatchTab.chosen(t -> t.equals("H2H")));
        assertNull(MatchTab.chosen(t -> false));
    }

    @Test
    public void everyOfferedTabIsAConstantOfDetailTabs() {
        for (String tab : MatchTab.TABS) {
            assertEquals(tab, Enum.valueOf(DetailTabs.class, tab).name());
        }
    }

    @Test
    public void pickIsStockWithoutAnEnumType() {
        assertNull(MatchTab.pick(null));
        assertNull(MatchTab.pick(String.class));
    }
}
