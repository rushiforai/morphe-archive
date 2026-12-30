package app.template.extension.smartlauncher;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LockRulesTest {
    private static final long FIVE_MINUTES = 5 * 60_000L;

    @Test
    public void aNewProcessLocksOnlyAfterItsScreensWereLeftUnlocked() {
        assertTrue(LockRules.lockAtStart(true, true));
        // A crash or restart in the middle of editing: the screens were still open.
        assertFalse(LockRules.lockAtStart(true, false));
        assertFalse(LockRules.lockAtStart(false, true));
        assertFalse(LockRules.lockAtStart(false, false));
    }

    @Test
    public void countsDownFromTheUnlock() {
        assertEquals(FIVE_MINUTES, LockRules.left(FIVE_MINUTES, 1000, 7, 1000, 7));
        assertEquals(FIVE_MINUTES - 60_000, LockRules.left(FIVE_MINUTES, 1000, 7, 61_000, 7));
        assertEquals(1, LockRules.left(FIVE_MINUTES, 0, 7, FIVE_MINUTES - 1, 7));
    }

    @Test
    public void isOverAtTheLimitAndAfterIt() {
        assertEquals(0, LockRules.left(FIVE_MINUTES, 0, 7, FIVE_MINUTES, 7));
        assertEquals(0, LockRules.left(FIVE_MINUTES, 0, 7, FIVE_MINUTES * 100, 7));
    }

    @Test
    public void aRebootEndsIt() {
        assertEquals(0, LockRules.left(FIVE_MINUTES, 1000, 7, 2000, 8));
        // The boot count could not be read (-1 both times): the clock that went back shows the reboot.
        assertEquals(0, LockRules.left(FIVE_MINUTES, 90_000, -1, 2000, -1));
        assertEquals(FIVE_MINUTES - 1000, LockRules.left(FIVE_MINUTES, 1000, -1, 2000, -1));
    }

    @Test
    public void theChoicesAreTheRegisteredOnes() {
        assertArrayEquals(new int[]{1, 5, 15, 30}, LockRules.MINUTES);
    }
}
