/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.VideoScaleMode;

public class FullscreenVideoScaleButtonTest {
    @Test
    public void buttonThatWasNeverSetUpForCustomCyclesAsBefore() {
        VideoScaleMode mode = VideoScaleMode.DEFAULT;

        mode = FullscreenVideoScaleButton.nextMode(mode, false);
        assertEquals(VideoScaleMode.STRETCH, mode);
        mode = FullscreenVideoScaleButton.nextMode(mode, false);
        assertEquals(VideoScaleMode.ZOOM, mode);
        mode = FullscreenVideoScaleButton.nextMode(mode, false);
        assertEquals(VideoScaleMode.DEFAULT, mode);
    }

    @Test
    public void configuredCustomFollowsZoomAndThenReturnsToDefault() {
        VideoScaleMode mode = VideoScaleMode.DEFAULT;

        mode = FullscreenVideoScaleButton.nextMode(mode, true);
        assertEquals(VideoScaleMode.STRETCH, mode);
        mode = FullscreenVideoScaleButton.nextMode(mode, true);
        assertEquals(VideoScaleMode.ZOOM, mode);
        mode = FullscreenVideoScaleButton.nextMode(mode, true);
        assertEquals(VideoScaleMode.CUSTOM, mode);
        mode = FullscreenVideoScaleButton.nextMode(mode, true);
        assertEquals(VideoScaleMode.DEFAULT, mode);
    }

    @Test
    public void customChosenInTheSettingsStillLeavesForDefault() {
        // The user can pick Custom in the settings before touching any percentage.
        assertEquals(VideoScaleMode.DEFAULT, FullscreenVideoScaleButton.nextMode(VideoScaleMode.CUSTOM, false));
    }
}
