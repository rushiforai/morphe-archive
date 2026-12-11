package app.template.extension.zalo.share;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PinnedChatsTest {
    private static Set<String> set(String... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    @Test
    public void effectiveIsNativePlusAddedMinusRemoved() {
        Set<String> result = PinnedChats.effective(set("1", "2", "group_3"), set("4", "2"), set("2", "group_3"));
        assertEquals(set("1", "4"), result);
    }

    @Test
    public void effectiveToleratesNullsAndBlankIds() {
        assertEquals(set("1"), PinnedChats.effective(null, Arrays.asList("1", "", null), null));
        assertTrue(PinnedChats.effective(null, null, null).isEmpty());
    }

    @Test
    public void removedBeatsNativeAndAdded() {
        assertFalse(PinnedChats.isPinned("1", set("1"), set("1"), set("1")));
        assertTrue(PinnedChats.isPinned("1", set("1"), Collections.<String>emptySet(), Collections.<String>emptySet()));
        assertTrue(PinnedChats.isPinned("2", Collections.<String>emptySet(), set("2"), Collections.<String>emptySet()));
        assertFalse(PinnedChats.isPinned("3", set("1"), set("2"), set("2")));
        assertFalse(PinnedChats.isPinned(null, set("1"), set("1"), set("1")));
    }

    @Test
    public void toggleFlipsTheEffectiveState() {
        Set<String> nativePinned = set("native");
        Set<String> added = new HashSet<>();
        Set<String> removed = new HashSet<>();
        for (String id : new String[] {"native", "manual"}) {
            boolean before = PinnedChats.isPinned(id, nativePinned, added, removed);
            PinnedChats.setPinned(id, !before, added, removed);
            assertEquals(id, !before, PinnedChats.isPinned(id, nativePinned, added, removed));
            PinnedChats.setPinned(id, before, added, removed);
            assertEquals(id, before, PinnedChats.isPinned(id, nativePinned, added, removed));
        }
    }

    @Test
    public void manualChoiceSurvivesNativeChanges() {
        Set<String> added = new HashSet<>();
        Set<String> removed = new HashSet<>();
        PinnedChats.setPinned("a", false, added, removed);
        PinnedChats.setPinned("b", true, added, removed);
        // Zalo pins "a" and unpins "b" afterwards: the manual choices still win.
        assertFalse(PinnedChats.isPinned("a", set("a"), added, removed));
        assertTrue(PinnedChats.isPinned("b", Collections.<String>emptySet(), added, removed));
    }

    @Test
    public void sectionGoesOnTopOrAfterTheShortcutStrip() {
        List<String> plain = Arrays.asList("1", "2");
        assertEquals(0, PinnedChats.sectionIndex(plain));
        assertEquals(0, PinnedChats.sectionIndex(Collections.<String>emptyList()));
        assertEquals(2, PinnedChats.sectionIndex(Arrays.asList("", "-11", "x")));
        assertEquals(3, PinnedChats.sectionIndex(Arrays.asList("", "-11", "-8", "x")));
        assertEquals(2, PinnedChats.sectionIndex(Arrays.asList("", "-11")));
    }
}
