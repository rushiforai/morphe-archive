/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.youtube.patches.MarkAsWatchedFlyoutPolicy.MAX_CLICK_AGE_MS;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.youtube.patches.MarkAsWatchedFlyoutPolicy.Evidence;

public class MarkAsWatchedFlyoutPolicyTest {
    private static final String VIDEO_ID = "dQw4w9WgXcQ";
    private static final String OTHER_VIDEO_ID = "jNQXAC9IVRw";

    private static Evidence confirmed() {
        return new Evidence(VIDEO_ID, VIDEO_ID, true, true, 150);
    }

    @Test
    public void menuOfTheCardOfTheClickIsConfirmed() {
        assertTrue(MarkAsWatchedFlyoutPolicy.isConfirmed(confirmed()));
    }

    @Test
    public void payloadWithoutAWellFormedVideoIdIsNotConfirmed() {
        for (String videoId : new String[]{"", "dQw4w9WgXc", "dQw4w9WgXcQ&", "dQw4w9=gXcQ", "playlist", "not_ready"}) {
            assertFalse(videoId, MarkAsWatchedFlyoutPolicy.isConfirmed(
                    new Evidence(videoId, videoId, true, true, 150)));
        }
    }

    @Test
    public void payloadThatAnotherClickReplacedIsNotConfirmed() {
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, OTHER_VIDEO_ID, true, true, 150)));
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, "", true, true, 150)));
    }

    @Test
    public void typedPayloadOfTheWatchHistoryOrAPlaylistIsNotConfirmed() {
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, VIDEO_ID, false, true, 150)));
    }

    @Test
    public void clickThatIsNotTheMenuButtonOfTheVideoCardIsNotConfirmed() {
        // The comment button of a post with a video, a mix, a playlist, or a card of another video.
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, VIDEO_ID, true, false, 150)));
    }

    @Test
    public void clickThatOpenedNoMenuIsNotConfirmedForALaterMenu() {
        assertTrue(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, VIDEO_ID, true, true, 0)));
        assertTrue(MarkAsWatchedFlyoutPolicy.isConfirmed(
                new Evidence(VIDEO_ID, VIDEO_ID, true, true, MAX_CLICK_AGE_MS)));
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(
                new Evidence(VIDEO_ID, VIDEO_ID, true, true, MAX_CLICK_AGE_MS + 1)));
        assertFalse(MarkAsWatchedFlyoutPolicy.isConfirmed(new Evidence(VIDEO_ID, VIDEO_ID, true, true, -1)));
    }
}
