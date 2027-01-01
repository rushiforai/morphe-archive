package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TextReactionsTest {
    @Test
    public void textIsOneTrimmedLine() {
        assertEquals("a b", TextReactions.clean("  a \n b "));
        assertEquals("", TextReactions.clean(" \n"));
        assertEquals("", TextReactions.clean(null));
    }

    @Test
    public void limitCountsAnEmojiOnce() {
        assertFalse(TextReactions.tooLong("👍👍👍👍👍👍👍👍👍👍👍👍👍👍👍"));
        assertFalse(TextReactions.tooLong("123456789012345"));
        assertTrue(TextReactions.tooLong("1234567890123456"));
    }

    @Test
    public void onlyTextGetsMoreRoomThanAnEmoji() {
        assertEquals(0, TextReactions.extraRoom(38, 30));
        assertEquals(57, TextReactions.extraRoom(90, 30));
    }

    @Test
    public void shortTextIsToldFromAnEmoji() {
        assertTrue(TextReactions.hasLetter("ok"));
        assertTrue(TextReactions.hasLetter("ừ"));
        assertFalse(TextReactions.hasLetter("🙋🏽‍♀️"));
    }

    @Test
    public void delayIsReadWithACommaOrADot() {
        assertEquals(Integer.valueOf(500), TextReactionSender.parseDelay("0,5"));
        assertEquals(Integer.valueOf(1250), TextReactionSender.parseDelay(" 1.25 "));
        assertEquals(Integer.valueOf(100), TextReactionSender.parseDelay("0.1"));
        assertEquals(Integer.valueOf(10_000), TextReactionSender.parseDelay("10"));
        assertNull(TextReactionSender.parseDelay("0.05"));
        assertNull(TextReactionSender.parseDelay("10.1"));
        assertNull(TextReactionSender.parseDelay("99999999999"));
        assertNull(TextReactionSender.parseDelay(""));
    }

    @Test
    public void delayIsShownTheWayItIsTyped() {
        assertEquals("0,5", TextReactionSender.seconds(500, true));
        assertEquals("10", TextReactionSender.seconds(10_000, false));
        assertEquals("1.25", TextReactionSender.seconds(1250, false));
    }
}
