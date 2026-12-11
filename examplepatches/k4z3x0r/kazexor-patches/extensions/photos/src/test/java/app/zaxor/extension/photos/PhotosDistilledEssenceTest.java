/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.photos;

import android.content.pm.ActivityInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for the 4 distilled Clean-Room Google Photos gems:
 * - Headphone Disconnect Auto-Pause
 * - Video Playback Loudness Normalizer (+0..+800 mB)
 * - Viewer Orientation Lock (Auto / Portrait / Landscape / Sensor Landscape)
 * - Hardware Grayscale Monochrome Viewing Mode
 */
public final class PhotosDistilledEssenceTest {

    @Before
    public void setUp() {
        PhotosVideoPlaybackController.resetForTesting();
    }

    @After
    public void tearDown() {
        PhotosVideoPlaybackController.resetForTesting();
    }

    @Test
    public void videoLoudnessClampsStrictlyWithinSafeBounds() {
        assertEquals(0, PhotosVideoPlaybackController.clampLoudnessMb(-200));
        assertEquals(0, PhotosVideoPlaybackController.clampLoudnessMb(0));
        assertEquals(300, PhotosVideoPlaybackController.clampLoudnessMb(300));
        assertEquals(800, PhotosVideoPlaybackController.clampLoudnessMb(800));
        assertEquals(800, PhotosVideoPlaybackController.clampLoudnessMb(2500));
    }

    @Test
    public void viewerOrientationLockMapsAllFourModesAccurately() {
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
                PhotosWindowController.resolveViewerOrientationFlag(0));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                PhotosWindowController.resolveViewerOrientationFlag(1));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
                PhotosWindowController.resolveViewerOrientationFlag(2));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                PhotosWindowController.resolveViewerOrientationFlag(3));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
                PhotosWindowController.resolveViewerOrientationFlag(99));
    }

    @Test
    public void becomingNoisyPauseReturnsFalseSafelyWithoutActivePlayer() {
        assertFalse(PhotosVideoPlaybackController.pauseActiveVideoForHeadphoneDisconnect());
    }
}
