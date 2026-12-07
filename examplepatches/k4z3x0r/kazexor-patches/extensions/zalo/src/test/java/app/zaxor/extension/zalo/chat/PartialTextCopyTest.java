package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PartialTextCopyTest {
    @Test
    public void triggersOnlyWhenEnabledAndMessageHasVisibleText() {
        assertFalse(PartialTextCopy.isSelectableCandidate(false, "OTP: 123456"));
        assertFalse(PartialTextCopy.isSelectableCandidate(true, null));
        assertFalse(PartialTextCopy.isSelectableCandidate(true, ""));
        assertFalse(PartialTextCopy.isSelectableCandidate(true, "   \n\t "));
        assertFalse(PartialTextCopy.isSelectableCandidate(true, "{\"href\":\"https://example.com\",\"type\":1}"));
        assertFalse(PartialTextCopy.isSelectableCandidate(true, "[{\"id\":1}]"));
        assertTrue(PartialTextCopy.isSelectableCandidate(true, "STK: 0123456789"));
        assertTrue(PartialTextCopy.isSelectableCandidate(true, "{not json}"));
    }
}
