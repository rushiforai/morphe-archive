package app.southstar21.extension.reddit.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BarLogicTest {
    private static Tabs.Tab tab(String label, String kind, boolean selected, boolean badged) {
        return new Tabs.Tab(label, kind, selected, null, null, null, null, badged);
    }

    private static Tabs filled() {
        Tabs tabs = new Tabs();
        tabs.order(Arrays.asList("Home", "Create", "You"));
        // Compose may build them in any order.
        tabs.add(tab("You", "Profile", false, false));
        tabs.add(tab("Home", "Home", true, false));
        tabs.add(tab("Create", "Post", false, false));
        return tabs;
    }

    private static List<String> ids(Tabs tabs) {
        List<String> ids = new ArrayList<>();
        for (Tabs.Tab one : tabs.all()) ids.add(one.id());
        return ids;
    }

    @Test
    public void tabsKeepTheListsOrder() {
        assertEquals(Arrays.asList("Home", "Post", "Profile"), ids(filled()));
        assertTrue(filled().complete());
    }

    @Test
    public void aNewListDropsWhatIsGoneAndWaitsForWhatIsNew() {
        Tabs tabs = filled();
        tabs.order(Arrays.asList("Home", "Popular", "You"));
        assertFalse(tabs.complete());
        assertEquals(Arrays.asList("Home", "Profile"), ids(tabs));
        tabs.add(tab("Popular", null, false, false));
        assertTrue(tabs.complete());
        assertEquals(Arrays.asList("Home", "shortcut:Popular", "Profile"), ids(tabs));
    }

    @Test
    public void composingTheSameAgainChangesNothing() {
        Tabs tabs = filled();
        assertTrue(tabs.takeChanged());
        assertFalse(tabs.takeChanged());
        tabs.add(tab("Home", "Home", true, false));
        assertFalse(tabs.takeChanged());
        tabs.add(tab("Home", "Home", false, false));
        assertTrue(tabs.takeChanged());
    }

    @Test
    public void onlyTwoToSixDifferentNamesFit() {
        Tabs tabs = new Tabs();
        assertFalse(tabs.fit());
        tabs.order(Arrays.asList("a"));
        assertFalse(tabs.fit());
        tabs.order(Arrays.asList("a", "b"));
        assertTrue(tabs.fit());
        tabs.order(Arrays.asList("a", "b", "c", "d", "e", "f", "g"));
        assertFalse(tabs.fit());
        tabs.order(Arrays.asList("a", "b", "b"));
        assertFalse(tabs.fit());
    }

    @Test
    public void badgesShowOnlyWhereRedditDrawsOne() {
        Tabs tabs = filled();
        tabs.badge("UnifiedInbox", 3);
        assertEquals(3, tabs.badgeOf(tab("Inbox", "UnifiedInbox", false, true)));
        assertEquals(0, tabs.badgeOf(tab("Inbox", "UnifiedInbox", false, false)));
        assertEquals(-1, tabs.badgeOf(tab("Chat", "Chat", false, true)));
    }

    @Test
    public void oneCrashSkipsOneStartAndASecondStaysOff() {
        StartRule first = StartRule.after(0, true);
        assertFalse(first.allowed);
        assertFalse(first.staysOff());
        StartRule next = StartRule.after(first.crashes, false);
        assertTrue(next.allowed);
        StartRule again = StartRule.after(next.crashes, true);
        assertFalse(again.allowed);
        assertTrue(again.staysOff());
        assertFalse(StartRule.after(again.crashes, false).allowed);
        assertTrue(StartRule.after(0, false).allowed);
    }

    private static long offset(float y) {
        return Float.floatToRawIntBits(y) & 0xFFFFFFFFL;
    }

    @Test
    public void redditsBarIsMeasuredWhereItWouldBe() {
        long size = (1080L << 32) | 150;
        assertEquals(2250f, StockBar.bottom(offset(2100f), size), 0.01f);
        assertEquals(2250f, StockBar.bottom(offset(2100f + StockBar.BELOW), size), 0.01f);
    }

    @Test
    public void awayGoesFromRestToOutOfTheScreen() {
        // With and without the room for the system's bar in it.
        assertEquals(0f, RedditPage.away(2400, 200, 2400), 0f);
        assertEquals(0f, RedditPage.away(2300, 100, 2400), 0f);
        assertEquals(0.5f, RedditPage.away(2500, 200, 2400), 0.001f);
        assertEquals(1f, RedditPage.away(2700, 200, 2400), 0f);
        assertEquals(0f, RedditPage.away(0, 0, 0), 0f);
    }

    @Test
    public void colorsAreDarkOrLight() {
        assertTrue(BarHooks.isDark(0xFF0E1113));
        assertFalse(BarHooks.isDark(0xFFFFFFFF));
    }
}
