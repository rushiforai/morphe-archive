package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** How many clips can be pinned, and the number in the keyboard's message. */
public class PinnedClipsTest {
    @Test
    public void normalKeepsTheKeyboardsLimit() {
        assertEquals(20, PinnedClips.clamp(20, 0, 40));
        assertEquals(20, PinnedClips.clamp(20, 0, 1000));
    }

    @Test
    public void theChoiceHoldsWhenTheHistoryHasRoom() {
        assertEquals(50, PinnedClips.clamp(20, 50, 200));
        assertEquals(100, PinnedClips.clamp(20, 100, 200));
        assertEquals(50, PinnedClips.clamp(20, 50, 70));
        assertEquals(100, PinnedClips.clamp(20, 100, 120));
    }

    @Test
    public void twentyPlacesStayFreeInASmallHistory() {
        assertEquals(49, PinnedClips.clamp(20, 50, 69));
        assertEquals(80, PinnedClips.clamp(20, 100, 100));
        assertEquals(21, PinnedClips.clamp(20, 100, 41));
    }

    @Test
    public void theLimitIsNeverBelowTheKeyboardsOwn() {
        for (int history : new int[] {-1, 0, 1, 20, 39, 40}) assertEquals(20, PinnedClips.clamp(20, 100, history));
    }

    @Test
    public void pinnedItemsAlwaysLeaveRoomForNewOnes() {
        // The keyboard's own sizes stay as they are: 40 or 200 places, at most 20 pinned.
        for (int pinned : new int[] {0, 1, 20}) {
            assertEquals(40, PinnedClips.room(40, pinned));
            assertEquals(200, PinnedClips.room(200, pinned));
        }
        assertEquals(100, PinnedClips.room(100, 80));
        // More pinned ones than the size allows: after a smaller size was chosen, or a restored backup.
        assertEquals(70, PinnedClips.room(40, 50));
        assertEquals(120, PinnedClips.room(100, 100));
    }

    @Test
    public void theMessageNamesTheLimit() {
        assertEquals("Can't pin more than 50 items.", PinnedClips.renumber("Can't pin more than 20 items.", 50));
        assertEquals("100 items at most", PinnedClips.renumber("20 items at most", 100));
        assertEquals("Max 80", PinnedClips.renumber("Max 20", 80));
    }

    @Test
    public void theMessageKeepsItsOwnDigits() {
        assertEquals("\u0665\u0660 x", PinnedClips.renumber("\u0662\u0660 x", 50));
        assertEquals("x \u09e7\u09e6\u09e6", PinnedClips.renumber("x \u09e8\u09e6", 100));
    }

    @Test
    public void otherTextsAreUntouched() {
        assertEquals("Can't pin more than 20 items.", PinnedClips.renumber("Can't pin more than 20 items.", 20));
        assertEquals("120 or 200", PinnedClips.renumber("120 or 200", 50));
        assertEquals("120, then 50", PinnedClips.renumber("120, then 20", 50));
        assertEquals("no number", PinnedClips.renumber("no number", 50));
        assertNull(PinnedClips.renumber(null, 50));
    }
}
