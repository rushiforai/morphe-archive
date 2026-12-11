package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MapsLocationSourceTest {

    @Test
    public void weightedFixArbiterBalancesRecencyAndAccuracy() {
        long t0 = 100_000L;
        // Much newer fix (>20s) wins even with coarser accuracy
        assertTrue(MapsLocationSource.isBetterFix(t0 + 25_000L, 40f, true, t0, 8f, true));
        // Much older fix (>20s behind) loses
        assertFalse(MapsLocationSource.isBetterFix(t0 - 25_000L, 3f, true, t0, 50f, true));
        // Within 20s window, significantly more accurate fix (>10m better) wins even if slightly older
        assertTrue(MapsLocationSource.isBetterFix(t0 - 5_000L, 5f, true, t0, 35f, true));
        // Within 20s window, much worse accuracy (>50m worse) loses even if slightly newer
        assertFalse(MapsLocationSource.isBetterFix(t0 + 5_000L, 120f, true, t0, 12f, true));
        // Comparable accuracy within window: newer wins
        assertTrue(MapsLocationSource.isBetterFix(t0 + 2_000L, 12f, true, t0, 10f, true));
    }

    @Test
    public void mapsMicroGBridgeStateMachineStartsIdleAndHandlesNullContext() {
        MapsMicroG.resetForTesting();
        assertEquals(MapsMicroG.BridgePhase.IDLE, MapsMicroG.currentPhase());
        assertEquals(null, MapsMicroG.getMapsContext(null));
        assertEquals(MapsMicroG.BridgePhase.IDLE, MapsMicroG.currentPhase());
    }
}
