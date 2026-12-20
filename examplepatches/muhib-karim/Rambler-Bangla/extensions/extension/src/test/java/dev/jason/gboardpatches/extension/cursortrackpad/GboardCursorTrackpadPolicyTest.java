package dev.jason.gboardpatches.extension.cursortrackpad;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardCursorTrackpadPolicyTest {
    @Test public void enabledForcesBothFlags() {
        assertEquals(Boolean.TRUE, GboardCursorTrackpadPolicy.maybeForceFlag("free_cursor", Boolean.FALSE, true));
        assertEquals(Boolean.TRUE, GboardCursorTrackpadPolicy.maybeForceFlag("free_cursor_lock_mode", Boolean.FALSE, true));
    }
    @Test public void disabledOrUnrelatedPreservesStock() {
        assertSame(Boolean.FALSE, GboardCursorTrackpadPolicy.maybeForceFlag("free_cursor", Boolean.FALSE, false));
    }
}
