package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

// [Antigravity 2026-12-06] Unit tests for MessageInputLines.clamp
public class MessageInputLinesTest {
    @Test
    public void clampRespectsFullAndRangeBounds() {
        assertEquals(MessageInputLines.FULL, MessageInputLines.DEFAULT);
        assertEquals(MessageInputLines.FULL, MessageInputLines.clamp(-10));
        assertEquals(MessageInputLines.FULL, MessageInputLines.clamp(0));
        assertEquals(1, MessageInputLines.clamp(1));
        assertEquals(4, MessageInputLines.clamp(4));
        assertEquals(12, MessageInputLines.clamp(12));
        assertEquals(MessageInputLines.MAX, MessageInputLines.clamp(25));
        assertEquals(MessageInputLines.MAX, MessageInputLines.clamp(100));
    }
}
