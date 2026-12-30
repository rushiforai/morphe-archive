package app.template.extension.brave;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LongPressMenuChoicesTest {
    private static Object group(String... names) {
        return new ArrayList<>(Arrays.asList(names));
    }

    private static List<Object> menu(Object... groups) {
        return new ArrayList<>(Arrays.asList(groups));
    }

    private static Set<String> set(String... values) {
        return new HashSet<>(Arrays.asList(values));
    }

    private static List<Object> filter(List<Object> menu, String... hidden) {
        return LongPressMenuChoices.filter(menu, set(hidden), entry -> (String) entry);
    }

    @Test
    public void hiddenEntriesGoAndTheOrderStays() {
        List<Object> menu = menu(group("a", "b", "c"), group("d", "e"));
        assertEquals(menu(group("a", "c"), group("e")), filter(menu, "b", "d"));
    }

    @Test
    public void anEmptiedGroupGoesWithItsLine() {
        assertEquals(menu(group("a"), group("d")), filter(menu(group("a"), group("b", "c"), group("d")), "b", "c"));
    }

    @Test
    public void nothingLeftKeepsTheWholeMenu() {
        List<Object> menu = menu(group("a", "b"), group("c"));
        assertSame(menu, filter(menu, "a", "b", "c"));
        assertEquals(menu(group("a", "b"), group("c")), menu);
    }

    @Test
    public void nothingHiddenKeepsTheSameList() {
        List<Object> menu = menu(group("a"), group());
        assertSame(menu, filter(menu));
        assertSame(menu, filter(menu, "x"));
    }

    @Test
    public void entriesWithoutANameStay() {
        List<Object> menu = menu(group("a", null, "b"));
        assertEquals(menu(group((String) null, "b")), filter(menu, "a"));
    }

    @Test
    public void aFailureWhileReadingLeavesTheMenuAsItWas() {
        List<Object> menu = menu(group("a", "b"), group("bad"));
        try {
            LongPressMenuChoices.filter(menu, set("a"), entry -> {
                if ("bad".equals(entry)) throw new IllegalStateException();
                return (String) entry;
            });
        } catch (IllegalStateException expected) {
            assertEquals(menu(group("a", "b"), group("bad")), menu);
            return;
        }
        throw new AssertionError("the failure was swallowed");
    }

    @Test
    public void theTicksAndTheSavedKeysMatch() {
        boolean[] all = LongPressMenuChoices.shown(Collections.emptySet());
        for (boolean shown : all) assertTrue(shown);
        assertEquals(set(), LongPressMenuChoices.hiddenKeys(all));
        Set<String> hidden = set("link_group", "ai");
        assertEquals(hidden, LongPressMenuChoices.hiddenKeys(LongPressMenuChoices.shown(hidden)));
        assertArrayEquals(all, LongPressMenuChoices.shown(set("a key of another version")));
    }

    @Test
    public void aChoiceStandsForItsMenuIds() {
        assertEquals(set("contextmenu_open_image", "contextmenu_open_image_in_new_tab"),
                LongPressMenuChoices.hiddenNames(set("image_open")));
        assertEquals(set(), LongPressMenuChoices.hiddenNames(set("a key of another version")));
    }

    @Test
    public void keysLabelsAndEntriesAreUsedOnce() {
        Set<String> seen = new HashSet<>();
        for (LongPressMenuChoices.Choice choice : LongPressMenuChoices.ALL) {
            assertTrue(choice.key, seen.add("key " + choice.key));
            assertTrue(choice.label, seen.add("label " + choice.label));
            assertTrue(choice.key, choice.entries.length > 0);
            for (String entry : choice.entries) assertTrue(entry, seen.add("entry " + entry));
        }
    }
}
