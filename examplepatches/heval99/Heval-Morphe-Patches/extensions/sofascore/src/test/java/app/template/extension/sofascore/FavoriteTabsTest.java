package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Test;

/** The pure Favorites-tab rule behind the Hide Ticket Tracker switch. */
public class FavoriteTabsTest {

    private enum Tab { EVENTS, TICKET_TRACKER, TEAMS, COMPETITIONS, ATHLETES }

    private static ArrayList<Object> tabs() {
        return new ArrayList<Object>(Arrays.asList((Object[]) Tab.values()));
    }

    @Test
    public void ticketTrackerIsDropped() {
        ArrayList<Object> tabs = tabs();
        assertSame(tabs, SofascoreControls.withoutFavoriteTicketTracker(tabs));
        assertEquals(Arrays.asList(Tab.EVENTS, Tab.TEAMS, Tab.COMPETITIONS, Tab.ATHLETES), tabs);
    }

    @Test
    public void listWithoutTicketTrackerIsUnchanged() {
        ArrayList<Object> tabs = new ArrayList<Object>(Arrays.asList(Tab.EVENTS, Tab.TEAMS));
        assertSame(tabs, SofascoreControls.withoutFavoriteTicketTracker(tabs));
        assertEquals(Arrays.asList(Tab.EVENTS, Tab.TEAMS), tabs);
    }

    @Test
    public void onlyTicketTrackerIsKept() {
        ArrayList<Object> tabs = new ArrayList<Object>(Arrays.asList((Object) Tab.TICKET_TRACKER));
        assertSame(tabs, SofascoreControls.withoutFavoriteTicketTracker(tabs));
        assertEquals(Arrays.asList(Tab.TICKET_TRACKER), tabs);
    }

    @Test
    public void nullStaysNull() {
        assertNull(SofascoreControls.withoutFavoriteTicketTracker(null));
    }
}
