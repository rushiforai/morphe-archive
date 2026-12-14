package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MatchTabTest {

    /** Stands in for the page's tab enum (R8-renamed in the app; only the constant names matter). */
    enum Tab { DETAILS, LINEUPS, STATISTICS, COMMENTARY, STANDINGS, MATCHES, MEDIA }

    @Test
    public void chosenReturnsTheSelectedTabOrNull() {
        assertEquals("STATISTICS", MatchTab.chosen(t -> t.equals("STATISTICS")));
        assertEquals("MEDIA", MatchTab.chosen(t -> t.equals("MEDIA")));
        assertNull(MatchTab.chosen(t -> false));
    }

    @Test
    public void everyOfferedTabIsAConstantOfThePageEnum() {
        for (String tab : MatchTab.TABS) {
            assertEquals(tab, Enum.valueOf(Tab.class, tab).name());
        }
    }

    @Test
    public void pickIsStockWithoutAnEnumType() {
        assertNull(MatchTab.pick(null));
        assertNull(MatchTab.pick(String.class));
    }
}
