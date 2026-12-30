package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Which clips may be deleted. When in doubt a clip stays. */
public class ClipExpiryTest {
    private static final long HOUR = 60 * 60 * 1000L;
    private static final long NOW = 1798293789000L;

    @Test
    public void anUnpinnedClipGoesOnlyWhenItIsOlderThanTheLimit() {
        assertTrue(ClipExpiry.isExpired(NOW - HOUR - 1, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(NOW - HOUR, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(NOW - 1, 0L, NOW, HOUR));
    }

    @Test
    public void aPinnedClipStaysHoweverOldItIs() {
        assertFalse(ClipExpiry.isExpired(1L, 1L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(1L, -1L, NOW, HOUR));
    }

    @Test
    public void aClipThatCannotBeReadStays() {
        assertFalse(ClipExpiry.isExpired(null, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(1L, null, NOW, HOUR));
        // No time, a broken one and one in the future (the clock was changed).
        assertFalse(ClipExpiry.isExpired(0L, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(-HOUR, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(NOW + 1, 0L, NOW, HOUR));
        assertFalse(ClipExpiry.isExpired(1L, 0L, NOW, 0));
    }
}
