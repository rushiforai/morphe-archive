/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.extension.music.patches.casting;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.media.session.MediaSession;
import android.media.session.PlaybackState;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class SpeakerSeekTest {
    @Test
    public void unknownQueueItemCanSeekToZeroEvenInsideTheClockTolerance() {
        assertTrue(SpeakerManager.hasSeeked(stateAt(0, 1100), stateAt(1000, 1000), "song", "song"));
    }

    @Test
    public void newTrackReusingUnknownQueueItemDoesNotLookLikeASeekToZero() {
        assertFalse(SpeakerManager.hasSeeked(stateAt(0, 1100), stateAt(20000, 1000), "next", "previous"));
    }

    @Test
    public void ordinaryClockProgressDoesNotReloadTheSpeaker() {
        assertFalse(SpeakerManager.hasSeeked(stateAt(21000, 2000), stateAt(20000, 1000), "song", "song"));
    }

    private static PlaybackState stateAt(long position, long updatedAt) {
        return new PlaybackState.Builder().setActiveQueueItemId(MediaSession.QueueItem.UNKNOWN_ID)
                .setState(PlaybackState.STATE_PLAYING, position, 1f, updatedAt)
                .build();
    }
}
