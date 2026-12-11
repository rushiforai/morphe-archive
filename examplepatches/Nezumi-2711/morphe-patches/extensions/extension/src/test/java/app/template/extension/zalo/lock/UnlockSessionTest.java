package app.template.extension.zalo.lock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UnlockSessionTest {
    private static final long MIN = 60_000L;

    @Test
    public void stayUnlockedWhileInFront() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        assertTrue(session.isUnlocked("a", 10 * MIN, 0));
        assertFalse(session.isUnlocked("b", 10 * MIN, 0));
        assertFalse(session.isUnlocked(null, 0, 0));
    }

    @Test
    public void zeroGraceRelocksOnAnyAbsence() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        session.onLeave(1000);
        assertFalse(session.isUnlocked("a", 1000, 0));
        session.onReturn(1001, 0);
        assertFalse(session.isUnlocked("a", 1001, 0));
    }

    @Test
    public void graceKeepsUnlockedUntilItRunsOut() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        session.onLeave(0);
        assertTrue(session.isUnlocked("a", MIN, MIN));
        session.onReturn(MIN, MIN);
        assertTrue(session.isUnlocked("a", 2 * MIN, MIN));

        session.onLeave(10 * MIN);
        assertFalse(session.isUnlocked("a", 11 * MIN + 1, MIN));
    }

    @Test
    public void absenceIsMeasuredFromTheFirstLeave() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        session.onLeave(0);
        session.onLeave(4 * MIN);
        session.onReturn(6 * MIN, 5 * MIN);
        assertFalse(session.isUnlocked("a", 6 * MIN, 5 * MIN));
    }

    @Test
    public void returningWithoutLeavingKeepsTheSession() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        session.onReturn(5 * MIN, 0);
        assertTrue(session.isUnlocked("a", 5 * MIN, 0));
    }

    @Test
    public void lockAndLockAll() {
        UnlockSession session = new UnlockSession();
        session.unlock("a");
        session.unlock("b");
        session.lock("a");
        assertFalse(session.isUnlocked("a", 0, 0));
        assertTrue(session.isUnlocked("b", 0, 0));
        session.lockAll();
        assertFalse(session.isUnlocked("b", 0, 0));
    }

    @Test
    public void graceOptionsMapToMillis() {
        assertEquals(0, UnlockSession.graceMillis(0));
        assertEquals(MIN, UnlockSession.graceMillis(1));
        assertEquals(5 * MIN, UnlockSession.graceMillis(5));
        assertEquals(0, UnlockSession.graceMillis(42));
    }
}
