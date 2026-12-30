package app.template.extension.firefox;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DuplicateTabsTest {
    private static final String A = "https://e.com/a";
    private static final String B = "https://b.com";

    private static DuplicateTabs.Tab tab(String id, String url, long lastAccess) {
        return new DuplicateTabs.Tab(id, url, lastAccess, true);
    }

    /** In a tab group, or playing. */
    private static DuplicateTabs.Tab fixed(String id, String url, long lastAccess) {
        return new DuplicateTabs.Tab(id, url, lastAccess, false);
    }

    private static List<String> close(String selected, DuplicateTabs.Tab... tabs) {
        return DuplicateTabs.toClose(Arrays.asList(tabs), selected);
    }

    @Test public void keepsTheOneUsedLast() {
        assertEquals(Arrays.asList("1", "3"), close(null, tab("1", A, 10), tab("2", A, 30), tab("3", A, 20)));
    }

    @Test public void keepsTheSelectedOneEvenWhenAnotherWasUsedLater() {
        assertEquals(Arrays.asList("2", "3"), close("1", tab("1", A, 10), tab("2", A, 30), tab("3", A, 20)));
        assertEquals(Arrays.asList("1", "2"), close("3", tab("1", A, 40), tab("2", A, 30), tab("3", A, 20)));
    }

    @Test public void keepsTheLastOneWhenNoneWasUsed() {
        assertEquals(Collections.singletonList("1"), close(null, tab("1", A, 0), tab("2", A, 0)));
    }

    @Test public void onlyExactlyTheSameAddressCounts() {
        assertEquals(Collections.emptyList(), close(null, tab("1", A, 1), tab("2", A + "#part", 2), tab("3", A + "/", 3),
                tab("4", A + "?x=1", 4), tab("5", "http://e.com/a", 5), tab("6", "https://e.com/A", 6)));
        assertEquals(Collections.singletonList("1"), close(null, tab("1", A + "#part", 1), tab("2", A + "#part", 2)));
    }

    @Test public void eachAddressKeepsItsOwnTab() {
        assertEquals(Arrays.asList("1", "4"), close(null, tab("1", A, 1), tab("2", B, 9), tab("3", A, 2), tab("4", B, 3)));
    }

    @Test public void newAndEmptyTabsStay() {
        for (String url : new String[]{"", "  ", null, "about:home", "ABOUT:HOME", "about:blank"}) {
            assertEquals(url, Collections.emptyList(), close("1", tab("1", url, 1), tab("2", url, 2), tab("3", url, 3)));
        }
    }

    @Test public void groupedAndPlayingTabsStay() {
        assertEquals("neither selected nor used last", Collections.singletonList("3"), close(null, fixed("1", A, 1), tab("2", A, 9), tab("3", A, 5)));
        assertEquals("used last", Collections.singletonList("2"), close(null, fixed("1", A, 9), tab("2", A, 1)));
        assertEquals("both fixed", Collections.emptyList(), close(null, fixed("1", A, 9), fixed("2", A, 1)));
        assertEquals("selected and playing", Collections.singletonList("2"), close("1", fixed("1", A, 1), tab("2", A, 9)));
    }

    @Test public void oneTabOfEveryAddressIsAlwaysLeft() {
        assertEquals(Collections.emptyList(), close(null));
        assertEquals(Collections.emptyList(), close("gone", tab("1", A, 1)));
        assertEquals(Collections.singletonList("1"), close("gone", tab("1", A, 1), tab("2", A, 2)));
    }
}
