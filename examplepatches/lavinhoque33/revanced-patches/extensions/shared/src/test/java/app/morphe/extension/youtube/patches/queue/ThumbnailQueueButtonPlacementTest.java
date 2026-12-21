/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-20
 */
package app.morphe.extension.youtube.patches.queue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class ThumbnailQueueButtonPlacementTest {
    private static final int WIDTH = 320;
    private static final int SIZE = 34;
    private static final int MARGIN = 10;
    /** The Watch later button: 8 from the thumbnail end, which is the physical left in RTL. */
    private static final int WATCH_LATER_END_MARGIN = 8;

    @Test
    public void queueAndWatchLaterShareNoCornerInLtrOrRtl() {
        int ltrQueue = ThumbnailQueueButton.restingLeft(WIDTH, SIZE, MARGIN, false, true);
        int rtlQueue = ThumbnailQueueButton.restingLeft(WIDTH, SIZE, MARGIN, true, true);
        int ltrWatchLater = WIDTH - WATCH_LATER_END_MARGIN - SIZE;
        int rtlWatchLater = WATCH_LATER_END_MARGIN;

        assertFalse(overlaps(ltrQueue, ltrWatchLater));
        assertFalse(overlaps(rtlQueue, rtlWatchLater));
        assertEquals(MARGIN, ltrQueue);
        assertEquals(WIDTH - MARGIN - SIZE, rtlQueue);
    }

    @Test
    public void queueAloneKeepsItsPosition() {
        assertEquals(MARGIN, ThumbnailQueueButton.restingLeft(WIDTH, SIZE, MARGIN, false, false));
        assertEquals(MARGIN, ThumbnailQueueButton.restingLeft(WIDTH, SIZE, MARGIN, true, false));
        assertTrue(ThumbnailQueueButton.mirrorsInline(true, false));
        assertFalse(ThumbnailQueueButton.mirrorsInline(false, false));
    }

    @Test
    public void inlineRtlIsNotMirroredTwiceWhenWatchLaterMovedTheButtonAlready() {
        assertFalse(ThumbnailQueueButton.mirrorsInline(true, true));
        assertFalse(ThumbnailQueueButton.mirrorsInline(false, true));
    }

    private static boolean overlaps(int queueLeft, int watchLaterLeft) {
        return queueLeft < watchLaterLeft + SIZE && watchLaterLeft < queueLeft + SIZE;
    }
}
