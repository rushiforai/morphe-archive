package app.template.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LongTextFileTest {
    @Test
    public void onlyUsersAndGroupsAreSupported() {
        assertTrue(LongTextFile.isUserOrGroup("1234567890123456"));
        assertTrue(LongTextFile.isUserOrGroup("group_123"));
        assertFalse(LongTextFile.isUserOrGroup("group_"));
        assertFalse(LongTextFile.isUserOrGroup("group_0"));
        assertFalse(LongTextFile.isUserOrGroup("group_12a"));
        assertFalse(LongTextFile.isUserOrGroup("12345678901234567890"));
        assertFalse(LongTextFile.isUserOrGroup("room_123"));
        assertFalse(LongTextFile.isUserOrGroup("-8"));
        assertFalse(LongTextFile.isUserOrGroup("0"));
        assertFalse(LongTextFile.isUserOrGroup(""));
    }
}
