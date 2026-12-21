/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU Affero General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-20.
 */
package app.morphe.extension.youtube.patches;

import static app.morphe.extension.youtube.patches.LocalQueuePatch.EndOfVideoAction.ADVANCE_QUEUE;
import static app.morphe.extension.youtube.patches.LocalQueuePatch.EndOfVideoAction.HOLD_QUEUE;
import static app.morphe.extension.youtube.patches.LocalQueuePatch.EndOfVideoAction.LEAVE_TO_YOUTUBE;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LocalQueueEndOfVideoActionTest {
    @Test
    public void automaticPlayOnAlwaysLetsTheQueueAdvance() {
        for (boolean hasVideos : new boolean[] {false, true}) {
            for (boolean startedByQueue : new boolean[] {false, true}) {
                assertEquals(ADVANCE_QUEUE, LocalQueuePatch.getEndOfVideoAction(true, hasVideos, startedByQueue));
            }
        }
    }

    @Test
    public void automaticPlayOffHoldsOnlyAfterAQueuedVideoWithVideosLeft() {
        assertEquals(HOLD_QUEUE, LocalQueuePatch.getEndOfVideoAction(false, true, true));
    }

    @Test
    public void automaticPlayOffLeavesYouTubeAutoplayAfterAVideoTheQueueDidNotStart() {
        assertEquals(LEAVE_TO_YOUTUBE, LocalQueuePatch.getEndOfVideoAction(false, true, false));
    }

    @Test
    public void automaticPlayOffLeavesYouTubeAutoplayWhenTheQueueIsEmpty() {
        assertEquals(LEAVE_TO_YOUTUBE, LocalQueuePatch.getEndOfVideoAction(false, false, true));
        assertEquals(LEAVE_TO_YOUTUBE, LocalQueuePatch.getEndOfVideoAction(false, false, false));
    }
}
