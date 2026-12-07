package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InboxFilterTest {
    @Test
    public void matchesAllSixModesAccurately() {
        // Direct unread friend
        assertTrue(InboxFilter.matches(InboxFilter.Mode.ALL, true, false, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.UNREAD, true, false, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.DIRECT, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.GROUPS, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, true, false, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OA, true, false, false, false));

        // Read group
        assertTrue(InboxFilter.matches(InboxFilter.Mode.ALL, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.UNREAD, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, false, true, false, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.GROUPS, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, false, true, false, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.OA, false, true, false, false));

        // Unread stranger
        assertTrue(InboxFilter.matches(InboxFilter.Mode.STRANGERS, true, false, true, false));
        assertTrue(InboxFilter.matches(InboxFilter.Mode.UNREAD, true, false, true, false));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, true, false, true, false));

        // Official Account
        assertTrue(InboxFilter.matches(InboxFilter.Mode.OA, false, false, false, true));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.DIRECT, false, false, false, true));
        assertFalse(InboxFilter.matches(InboxFilter.Mode.STRANGERS, false, false, true, true));
    }

    @Test
    public void labelsAreLocalizedInVietnameseAndEnglish() {
        assertEquals("T\u1ea5t c\u1ea3", InboxFilter.Mode.ALL.label(true));
        assertEquals("All", InboxFilter.Mode.ALL.label(false));
        assertEquals("Ch\u01b0a \u0111\u1ecdc", InboxFilter.Mode.UNREAD.label(true));
        assertEquals("Ng\u01b0\u1eddi l\u1ea1", InboxFilter.Mode.STRANGERS.label(true));
        assertEquals("OA", InboxFilter.Mode.OA.label(true));
    }

    @Test
    public void parsesDefaultFilterModeSafely() {
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode(null));
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode(""));
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.parseMode("UNKNOWN"));
        assertEquals(InboxFilter.Mode.UNREAD, InboxFilter.parseMode("unread"));
        assertEquals(InboxFilter.Mode.GROUPS, InboxFilter.parseMode(" GROUPS "));
        assertEquals(InboxFilter.Mode.OA, InboxFilter.parseMode("oa"));
    }
}
