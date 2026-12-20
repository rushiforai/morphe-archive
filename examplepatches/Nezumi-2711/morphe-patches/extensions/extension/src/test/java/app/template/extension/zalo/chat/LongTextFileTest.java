package app.template.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LongTextFileTest {
    @Test
    public void onlyNumericIdsAreDirectChats() {
        assertTrue(LongTextFile.isDirectChat("1234567890123456"));
        assertFalse(LongTextFile.isDirectChat("group_123"));
        assertFalse(LongTextFile.isDirectChat("room_123"));
        assertFalse(LongTextFile.isDirectChat("-8"));
        assertFalse(LongTextFile.isDirectChat("0"));
        assertFalse(LongTextFile.isDirectChat(""));
    }
}
