/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-03.
 */
package app.morphe.extension.youtube.patches.shorts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class PlayPauseFeedbackBackgroundTest {
    private static final String PAUSE = "pause_tap_feedback";

    @Test
    public void stockOpacityKeepsStockAnimation() {
        assertNull(PlayPauseFeedbackBackground.getRawName(PAUSE, false, 60));
        // Values that round to the stock opacity are stock too.
        assertNull(PlayPauseFeedbackBackground.getRawName(PAUSE, false, 58));
        assertNull(PlayPauseFeedbackBackground.getRawName(PAUSE, false, 62));
    }

    @Test
    public void edgeValuesUseGeneratedZeroPaddedNames() {
        assertEquals("pause_tap_feedback_opacity_000", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 0));
        assertEquals("pause_tap_feedback_opacity_005", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 5));
        assertEquals("pause_tap_feedback_opacity_100", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 100));
    }

    @Test
    public void unalignedAndOutOfRangeValuesSnapToNearestGeneratedStep() {
        assertEquals("pause_tap_feedback_opacity_050", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 52));
        assertEquals("pause_tap_feedback_opacity_055", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 53));
        assertEquals("pause_tap_feedback_opacity_100", PlayPauseFeedbackBackground.getRawName(PAUSE, false, 250));
        assertEquals("pause_tap_feedback_opacity_000", PlayPauseFeedbackBackground.getRawName(PAUSE, false, -20));
    }

    @Test
    public void hiddenBackgroundUsesTheTransparentCircleWhateverTheOpacity() {
        String transparent = "play_tap_feedback_opacity_000";

        assertEquals(transparent, PlayPauseFeedbackBackground.getRawName("play_tap_feedback", true, 60));
        assertEquals(transparent, PlayPauseFeedbackBackground.getRawName("play_tap_feedback", true, 100));
    }
}
