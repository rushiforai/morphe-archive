package app.voidhack.extension.applemusic.lyrics;

import org.junit.Test;

import static org.junit.Assert.*;

public class LyricsFrameRatePolicyTest {
    @Test
    public void onlyOffersKnownLimitsAndMatchesFractionalPanelRates() {
        assertEquals(0, LyricsFrameRatePolicy.limit(0));
        assertEquals(0, LyricsFrameRatePolicy.limit(120));
        assertEquals(60, LyricsFrameRatePolicy.limit(60));
        assertEquals(90, LyricsFrameRatePolicy.limit(90));
        float[] rates = {59.94f, 120f};
        assertEquals(59.94f, LyricsFrameRatePolicy.preferredRate(60, rates, false), 0f);
        assertEquals(0f, LyricsFrameRatePolicy.preferredRate(90, rates, true), 0f);
        assertEquals(90f, LyricsFrameRatePolicy.preferredRate(90, new float[]{60, 90, 120}, true), 0f);
        assertEquals(0f, LyricsFrameRatePolicy.preferredRate(60, new float[]{120}, false), 0f);
        assertEquals(60f, LyricsFrameRatePolicy.preferredRate(60, new float[]{120}, true), 0f);
    }

    @Test
    public void keepsCadenceOnFastPanelsWithoutDroppingFramesOnSlowerOnes() {
        for (int hz : new int[]{30, 60, 90, 120, 144, 165}) {
            for (int limit : new int[]{60, 90}) {
                LyricsFrameRatePolicy policy = new LyricsFrameRatePolicy();
                int draws = 0;
                for (int i = 0; i < 10 * hz; i++) {
                    if (policy.allowDraw(1000L + i * 1000L / hz, limit)) draws++;
                }
                assertEquals(hz + " Hz at " + limit, 10 * Math.min(hz, limit), draws);
            }
        }
    }

    @Test
    public void resumesImmediatelyAndDoesNotCatchUpAfterAnIdlePeriod() {
        LyricsFrameRatePolicy policy = new LyricsFrameRatePolicy();
        assertTrue(policy.allowDraw(0, 60));
        assertFalse(policy.allowDraw(8, 60));
        assertTrue(policy.allowDraw(16, 60));
        assertTrue(policy.allowDraw(1000, 60));
        assertFalse(policy.allowDraw(1008, 60));
        policy.reset();
        assertTrue(policy.allowDraw(1008, 90));
        assertFalse(policy.allowDraw(1016, 90));
        assertTrue(policy.allowDraw(1025, 90));
    }
}
