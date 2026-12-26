package app.threadripper.extension.youtube;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.SystemProperties;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class PreloadTest {
    private static final int MIB = 1 << 20;
    private static final int MAXIMUM = 128 * MIB;

    @Before @After public void reset() {
        SystemProperties.settings.clear();
        Config.get();
    }

    @Test(timeout = 2000)
    public void preloadExtendsOfficialMaximumUntilTheTimeTargetEvenAtTripleSpeed() {
        // At 1080p the old 300 s target added nothing to Maximum's observed 657 s (ADR 0003).
        assertTrue(Preload.shouldContinueLoading(false, MAXIMUM, MAXIMUM, 657_000_000, 3));
        assertTrue(Preload.shouldContinueLoading(false, 166 * MIB, MAXIMUM, 899_999_999, 3));
        assertFalse(Preload.shouldContinueLoading(false, 166 * MIB, MAXIMUM, 900_000_000, 3));
        assertTrue("draining reopens the window",
                Preload.shouldContinueLoading(false, 166 * MIB, MAXIMUM, 897_000_000, 3));
    }

    @Test(timeout = 2000)
    public void highBitratePlaybackMeetsTheMemoryLimitFirst() {
        assertTrue(Preload.shouldContinueLoading(false, 250 * MIB - 1, MAXIMUM, 120_000_000, 1));
        assertFalse(Preload.shouldContinueLoading(false, 250 * MIB, MAXIMUM, 120_000_000, 1));
        assertTrue("never veto the player", Preload.shouldContinueLoading(true, 251 * MIB,
                MAXIMUM, 901_000_000, 1));
    }

    @Test(timeout = 2000)
    public void disablingPreloadKeepsBothDecisions() {
        SystemProperties.settings.put("preload_s", "0");
        Config.get();
        assertFalse(Preload.shouldContinueLoading(false, MAXIMUM, MAXIMUM, 63_000_000, 1));
        assertTrue(Preload.shouldContinueLoading(true, MAXIMUM, MAXIMUM, 63_000_000, 1));
    }
}
