package dev.jason.gboardpatches.extension.longpressquickactions;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardLongPressShortcutPlacementTest {
    @Test public void normalizeAcceptsOnlyFirstOrLastAndDefaultsToLast() {
        assertEquals("last", GboardLongPressShortcutPlacement.normalize(null)); assertEquals("last", GboardLongPressShortcutPlacement.normalize("bogus"));
        assertEquals("last", GboardLongPressShortcutPlacement.normalize(Boolean.FALSE));
        assertEquals("first", GboardLongPressShortcutPlacement.normalize(" FIRST "));
        assertEquals("last", GboardLongPressShortcutPlacement.normalize("Last")); assertFalse(GboardLongPressShortcutPlacement.isFirst(null));
        assertTrue(GboardLongPressShortcutPlacement.isFirst("first")); assertFalse(GboardLongPressShortcutPlacement.isFirst("last"));
    }
    @Test public void firstPutsShortcutAheadOfStockEntriesInOrder() {
        Object entries = GboardLongPressShortcutPlacement.entries(String.class, new Object[] {
            "\u00e0", "\u00e1", "\u00e2"
        }, "select-all", true);
        assertTrue(entries instanceof String[]);
        assertArrayEquals(new String[] {
            "select-all", "\u00e0", "\u00e1", "\u00e2"
        }, (String[]) entries);
        assertArrayEquals(new String[] {
            null, "\u00e0", "\u00e1", "\u00e2"
        }, GboardLongPressShortcutPlacement.labels(new String[] {
            "\u00e0", "\u00e1", "\u00e2"
        }, 3, true));
        assertArrayEquals(new int[] {
            9, 1, 2, 3
        }, GboardLongPressShortcutPlacement.icons(new int[] {
            1, 2, 3
        }, 3, 9, true));
    }
    @Test public void lastKeepsStockEntriesFirst() {
        assertArrayEquals(new String[] {
            "\u00e7", "copy"
        }, (String[]) GboardLongPressShortcutPlacement.entries(String.class, new Object[] {
            "\u00e7"
        }, "copy", false));
        assertArrayEquals(new String[] {
            "\u00e7", null
        }, GboardLongPressShortcutPlacement.labels(new String[] {
            "\u00e7"
        }, 1, false));
        assertArrayEquals(new int[] {
            0, 9
        }, GboardLongPressShortcutPlacement.icons(new int[] {
            0
        }, 1, 9, false));
    }
    @Test public void sharedLabelAndIconRepeatForEveryStockEntry() {
        assertArrayEquals(new String[] {
            null, "x", "x", "x"
        }, GboardLongPressShortcutPlacement.labels(new String[] {
            "x"
        }, 3, true));
        assertArrayEquals(new String[] {
            "x", "x", "x", null
        }, GboardLongPressShortcutPlacement.labels(new String[] {
            "x"
        }, 3, false));
        assertArrayEquals(new int[] {
            9, 5, 5
        }, GboardLongPressShortcutPlacement.icons(new int[] {
            5
        }, 2, 9, true));
    }
    @Test public void keyWithoutLongPressGetsOnlyTheShortcut() {
        for (boolean first : new boolean[] {
            true, false
        }) {
            assertArrayEquals(new String[] {
                "paste"
            }, (String[]) GboardLongPressShortcutPlacement.entries(String.class, null, "paste", first));
            assertArrayEquals(new String[] {
                null
            }, GboardLongPressShortcutPlacement.labels(new String[0], 0, first));
            assertArrayEquals(new int[] {
                9
            }, GboardLongPressShortcutPlacement.icons(null, 0, 9, first));
        }
    }
    @Test public void shorterStockArraysLeaveMissingSlotsEmpty() {
        assertArrayEquals(new String[] {
            null, "a", "b", null
        }, GboardLongPressShortcutPlacement.labels(new String[] {
            "a", "b"
        }, 3, true));
        assertArrayEquals(new int[] {
            1, 2, 0, 9
        }, GboardLongPressShortcutPlacement.icons(new int[] {
            1, 2
        }, 3, 9, false));
    }
}
