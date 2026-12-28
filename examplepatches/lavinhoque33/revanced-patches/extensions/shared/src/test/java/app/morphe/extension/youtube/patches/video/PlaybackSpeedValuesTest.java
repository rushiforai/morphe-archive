/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-24.
 */
package app.morphe.extension.youtube.patches.video;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlaybackSpeedValuesTest {
    @Test
    public void overlayKeepsWholeSpeedsAndExactCustomPresetsDistinct() {
        assertEquals("1.0x", PlaybackSpeedValues.overlayLabel(1f));
        assertEquals("3.5x", PlaybackSpeedValues.overlayLabel(3.5f));
        assertEquals("0.75x", PlaybackSpeedValues.overlayLabel(0.75f));
        assertEquals("1.125x", PlaybackSpeedValues.overlayLabel(1.125f));
        assertEquals("1.15x", PlaybackSpeedValues.overlayLabel(PlaybackSpeedValues.adjustBySwipe(1.1f, 1)));
    }

    @Test
    public void softwarePathKeepsExactRatesFromCustomSettings() {
        float[] rates = PlaybackSpeedValues.parsePresets(".05\n1.4\n1.45\n1.5\n2.5\n8");
        assertArrayEquals(new float[]{0.05f, 1.4f, 1.45f, 1.5f, 2.5f, 8f}, rates, 0f);
        for (float rate : rates) {
            assertEquals(rate, PlaybackSpeedValues.limitSoftwareSpeed(rate, 0.1f, 8f, true), 0f);
        }
    }

    @Test
    public void stockAndInvalidValuesRetainOriginalBounds() {
        assertEquals(0.1f, PlaybackSpeedValues.limitSoftwareSpeed(0.05f, 0.1f, 8f, false), 0f);
        assertEquals(0.1f, PlaybackSpeedValues.limitSoftwareSpeed(0f, 0.1f, 8f, true), 0f);
        assertEquals(8f, PlaybackSpeedValues.limitSoftwareSpeed(9f, 0.1f, 8f, true), 0f);
    }
}
