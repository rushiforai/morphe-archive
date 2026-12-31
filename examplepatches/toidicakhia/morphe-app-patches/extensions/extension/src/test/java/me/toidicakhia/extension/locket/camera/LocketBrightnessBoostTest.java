package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketBrightnessBoostTest {
    @Test
    void appliesChosenPercentageAndRestoresOriginalWindowOverride() {
        LocketBrightnessBoost.BrightnessState state = new LocketBrightnessBoost.BrightnessState();
        assertEquals(0.75f, state.update(-1f, true, 75));
        assertTrue(state.isApplied());
        assertEquals(0.50f, state.update(0.75f, true, 50));
        assertEquals(-1f, state.update(0.50f, false, 50));
        assertFalse(state.isApplied());
        assertEquals(-1f, state.update(-1f, false, 50));
    }

    @Test
    void clampsCorruptPreferencesAndCapturesNextSessionSeparately() {
        LocketBrightnessBoost.BrightnessState state = new LocketBrightnessBoost.BrightnessState();
        assertEquals(0.01f, state.update(0.34f, true, -20));
        assertEquals(0.34f, state.update(0.01f, false, 10));
        assertEquals(1f, state.update(0.62f, true, 150));
        assertEquals(0.62f, state.update(1f, false, 100));
    }
}
