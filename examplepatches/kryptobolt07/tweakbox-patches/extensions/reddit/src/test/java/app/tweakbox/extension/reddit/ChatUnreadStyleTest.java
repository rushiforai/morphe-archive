package app.tweakbox.extension.reddit;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ChatUnreadStyleTest {
    @Test public void unknownMarksFallBackToTheBar() {
        assertEquals(ChatUnreadStyle.BAR, ChatUnreadStyle.clamp(-1));
        assertEquals(ChatUnreadStyle.BAR, ChatUnreadStyle.clamp(4));
        assertEquals(ChatUnreadStyle.NONE, ChatUnreadStyle.clamp(ChatUnreadStyle.NONE));
    }

    @Test public void eachMarkShowsOnlyItsOwnIndicators() {
        assertTrue(ChatUnreadStyle.bar(ChatUnreadStyle.BAR, true));
        assertFalse(ChatUnreadStyle.dot(ChatUnreadStyle.BAR, true));
        assertFalse(ChatUnreadStyle.bar(ChatUnreadStyle.DOT, true));
        assertTrue(ChatUnreadStyle.dot(ChatUnreadStyle.DOT, true));
        assertTrue(ChatUnreadStyle.bar(ChatUnreadStyle.BAR_AND_DOT, true));
        assertTrue(ChatUnreadStyle.dot(ChatUnreadStyle.BAR_AND_DOT, true));
        assertFalse(ChatUnreadStyle.bar(ChatUnreadStyle.NONE, true));
        assertFalse(ChatUnreadStyle.dot(ChatUnreadStyle.NONE, true));
    }

    @Test public void readChatsShowNothingAndBoldFollowsItsSwitch() {
        for (int mark = ChatUnreadStyle.BAR; mark <= ChatUnreadStyle.NONE; mark++) {
            assertFalse(ChatUnreadStyle.bar(mark, false));
            assertFalse(ChatUnreadStyle.dot(mark, false));
        }
        assertTrue(ChatUnreadStyle.bold(true, true));
        assertFalse(ChatUnreadStyle.bold(false, true));
        assertFalse(ChatUnreadStyle.bold(true, false));
    }
}
