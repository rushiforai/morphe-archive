/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoVerticalAlignment;

public class FullscreenVideoAlignmentButtonTest {
    @Test
    public void theFirstTapMovesTheCenteredVideoToTheBottomAndTheCycleReturnsToCenter() {
        VideoVerticalAlignment alignment = VideoVerticalAlignment.CENTER;

        alignment = FullscreenVideoAlignmentButton.nextAlignment(alignment);
        assertEquals(VideoVerticalAlignment.BOTTOM, alignment);
        alignment = FullscreenVideoAlignmentButton.nextAlignment(alignment);
        assertEquals(VideoVerticalAlignment.TOP, alignment);
        alignment = FullscreenVideoAlignmentButton.nextAlignment(alignment);
        assertEquals(VideoVerticalAlignment.CENTER, alignment);
    }
}
