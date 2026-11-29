package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;


public class PatchedTest {
    private static final String LEDGER = "{\"twitch\":\"32.2.0\",\"applied\":{"
            + "\"core.self_repair\":[\"SkipIf LApp;->onCreate()V\"],\"core.settings\":[\"Manifest +activity: x\"]},"
            + "\"skipped\":{\"fix.push_notifications\":\"fix.firebase \\\"c\\\" matched 2\\u0021\\nmethods\"}}";

    @Test
    public void theLedgerTellsWhatWasPatchedAndWhatWasLeftOut() {
        Patched patched = Patched.parse(LEDGER);
        assertEquals("32.2.0", patched.twitchVersion());
        assertTrue(patched.shown(Features.CORE_SELF_REPAIR));
        assertFalse(patched.skipped(Features.CORE_SELF_REPAIR));
        assertTrue(patched.shown(Features.FIX_PUSH_NOTIFICATIONS));
        assertTrue(patched.skipped(Features.FIX_PUSH_NOTIFICATIONS));
        assertEquals("fix.firebase \"c\" matched 2!\nmethods", patched.reason(Features.FIX_PUSH_NOTIFICATIONS));
        assertFalse(patched.shown(Features.INSTALL_SEPARATE_APP));
        assertEquals(2, patched.appliedCount());
        assertEquals(1, patched.skippedCount());
        assertEquals(Features.FIX_PUSH_NOTIFICATIONS, patched.firstSkipped());
        assertEquals(1, patched.skippedIn(Features.GROUP_CORE));
    }

    @Test
    public void anUnpatchedAppShowsNothing() {
        Patched patched = Patched.parse("{}");
        assertEquals(0, patched.appliedCount());
        assertEquals(-1, patched.firstSkipped());
        assertEquals("?", patched.twitchVersion());
    }

    @Test
    public void aBrokenLedgerShowsNothing() {
        Patched patched = Patched.parse("{\"applied\":{\"core.settings\":[\"x\"]");
        assertEquals(0, patched.appliedCount());
        assertNull(patched.reason(Features.CORE_SETTINGS));
        assertEquals(0, Patched.parse("not json").appliedCount());
    }

    @Test
    public void theAppItselfReadsItsOwnLedger() {
        // Before patching, Applied.json() returns "{}".
        assertEquals(0, Patched.read().appliedCount());
    }
}
