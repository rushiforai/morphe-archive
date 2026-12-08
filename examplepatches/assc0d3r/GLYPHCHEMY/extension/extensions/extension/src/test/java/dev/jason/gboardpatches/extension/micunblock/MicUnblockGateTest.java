package dev.jason.gboardpatches.extension.micunblock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class MicUnblockGateTest {
    @Test
    public void stopRestoresOnlyAfterOurUnblockCompletes() {
        MicUnblockGate gate = new MicUnblockGate();

        assertFalse("A microphone we never unblocked must not be restored", gate.beginStop());

        long token = gate.beginStart();
        assertTrue(token > 0);
        assertTrue(gate.completeUnblock(token));
        assertTrue("Our unblock must be restored on stop", gate.beginStop());
        assertFalse("A second stop must not queue another restore", gate.beginStop());
    }

    @Test
    public void stopInvalidatesAPendingStartBeforeItCanUnblock() {
        MicUnblockGate gate = new MicUnblockGate();
        long token = gate.beginStart();

        assertFalse(gate.beginStop());
        assertFalse(gate.isStartCurrent(token));
        assertFalse("A late unblock must not claim ownership", gate.completeUnblock(token));
        assertFalse(gate.beginStop());
    }

    @Test
    public void overlappingStartWhilePendingDoesNotQueueAnotherUnblock() {
        MicUnblockGate gate = new MicUnblockGate();
        long token = gate.beginStart();

        assertEquals(MicUnblockGate.START_IN_FLIGHT, gate.beginStart());
        assertTrue(gate.isStartCurrent(token));

        gate.failStart(token);
        assertFalse(gate.isStartCurrent(token));
        long retry = gate.beginStart();
        assertTrue(retry > token);
        assertTrue(gate.completeUnblock(retry));
        assertTrue(gate.beginStop());
    }

    @Test
    public void failedLateRestoreRetainsOwnershipWithANewerStartPending() {
        MicUnblockGate gate = new MicUnblockGate();
        long stale = gate.beginStart();
        assertFalse(gate.beginStop());

        long newer = gate.beginStart();
        gate.claimForRestoreRetry();
        assertTrue("The stale unblock still needs restoring", gate.isUnblockedByUs());
        assertTrue(gate.isStartCurrent(newer));

        assertTrue(gate.beginStop());
        assertFalse(gate.isStartCurrent(stale));
        assertFalse(gate.isStartCurrent(newer));
        assertFalse(gate.beginStop());
    }

    @Test
    public void startWhileAlreadyUnblockedRefreshesWithoutNewOwnership() {
        MicUnblockGate gate = new MicUnblockGate();
        long token = gate.beginStart();
        assertTrue(gate.completeUnblock(token));

        assertEquals(MicUnblockGate.START_ALREADY_UNBLOCKED, gate.beginStart());
        assertFalse(gate.isStartCurrent(token));
        assertTrue(gate.beginStop());
    }
}
