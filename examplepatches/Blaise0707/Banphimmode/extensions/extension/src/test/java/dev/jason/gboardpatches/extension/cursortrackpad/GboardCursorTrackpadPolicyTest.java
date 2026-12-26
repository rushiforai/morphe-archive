package dev.jason.gboardpatches.extension.cursortrackpad;

import org.junit.Assert;
import org.junit.Test;

public final class GboardCursorTrackpadPolicyTest {
    @Test
    public void enabledForcesTheTrackpadButNotItsLock() {
        Assert.assertEquals(Boolean.TRUE, GboardCursorTrackpadPolicy.maybeForceFlag(
                "free_cursor", Boolean.FALSE, true));
        Assert.assertEquals(Boolean.FALSE, GboardCursorTrackpadPolicy.maybeForceFlag(
                "free_cursor_lock_mode", Boolean.FALSE, true));
    }

    @Test
    public void disabledTurnsTheTrackpadOff() {
        Assert.assertEquals(Boolean.FALSE, GboardCursorTrackpadPolicy.maybeForceFlag(
                "free_cursor", Boolean.FALSE, false));
        Assert.assertEquals(Boolean.FALSE, GboardCursorTrackpadPolicy.maybeForceFlag(
                "free_cursor", Boolean.TRUE, false));
    }

    @Test
    public void unrelatedPreservesStock() {
        Assert.assertEquals(Boolean.TRUE, GboardCursorTrackpadPolicy.maybeForceFlag(
                "other", Boolean.TRUE, false));
        Assert.assertEquals("text", GboardCursorTrackpadPolicy.maybeForceFlag(
                "free_cursor", "text", true));
    }
}
