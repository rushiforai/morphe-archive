package app.template.extension.zalo.messages;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-07] JVM unit tests for Thanos Option 1+3 haptics and smooth row landing curve
public class ThanosHapticAndLandingTest {
    @Test
    public void amplitudeWaveformStartsWithSnapGapAndDecayingCrumble() {
        ThanosEffect.WaveformSpec spec = ThanosEffect.buildDissolveWaveform(1100, 1f, true);
        assertNotNull(spec.amplitudes);
        assertEquals(spec.timings.length, spec.amplitudes.length);
        assertTrue(spec.timings.length >= 9);
        assertEquals(28L, spec.timings[0]);
        assertEquals(195, spec.amplitudes[0]);
        assertEquals(0, spec.amplitudes[1]);

        int previousAmp = Integer.MAX_VALUE;
        for (int i = 2; i < spec.amplitudes.length; i += 2) {
            int amp = spec.amplitudes[i];
            assertTrue("Grain amplitude should be positive", amp >= 18);
            assertTrue("Grain amplitude should taper monotonically", amp <= previousAmp);
            previousAmp = amp;
        }
        assertTrue(spec.totalDurationMs > 200 && spec.totalDurationMs <= 1200);
    }

    @Test
    public void nonAmplitudeWaveformProducesValidLegacyTimings() {
        ThanosEffect.WaveformSpec spec = ThanosEffect.buildDissolveWaveform(900, 1f, false);
        assertNull(spec.amplitudes);
        assertEquals(0L, spec.timings[0]);
        assertTrue(spec.timings.length >= 7);
        for (int i = 1; i < spec.timings.length; i++) {
            assertTrue("Legacy timings must be > 0", spec.timings[i] > 0L);
        }
    }

    @Test
    public void landingPulseScalesSafelyWithinSoftBounds() {
        assertTrue(ThanosEffect.computeLandingDurationMs(0f) >= 16);
        assertTrue(ThanosEffect.computeLandingDurationMs(1f) <= 26);
        assertTrue(ThanosEffect.computeLandingAmplitude(0f) >= 70);
        assertTrue(ThanosEffect.computeLandingAmplitude(1f) <= 140);
        assertTrue(ThanosEffect.computeLandingAmplitude(1f) > ThanosEffect.computeLandingAmplitude(0f));
    }

    @Test
    public void smoothDropIsMonotonicToRestWithoutBounce() {
        float distance = 120f;
        float density = 3f;
        assertEquals(-distance, ThanosEffect.computeLandingOffset(0f, distance, density), 0.001f);
        assertEquals(0f, ThanosEffect.computeLandingOffset(1f, distance, density), 0.001f);

        float prev = -distance;
        for (int step = 1; step <= 99; step++) {
            float progress = step / 100f;
            float offset = ThanosEffect.computeLandingOffset(progress, distance, density);
            assertTrue("Drop must move monotonically toward rest without overshoot",
                offset >= prev && offset <= 0f);
            prev = offset;
        }
    }
}
