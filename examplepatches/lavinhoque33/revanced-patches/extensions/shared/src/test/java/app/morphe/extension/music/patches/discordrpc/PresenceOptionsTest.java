/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PresenceOptionsTest {
    @Test
    public void aPlayingTrackIsAlwaysShown() {
        assertTrue(options(true).shows(true, false));
        assertTrue(options(false).shows(true, false));
    }

    @Test
    public void aPausedTrackIsShownUnlessTheUserHidesIt() {
        assertFalse(options(true).shows(false, false));
        assertTrue(options(false).shows(false, false));
    }

    @Test
    public void stoppedPlaybackShowsNothing() {
        assertFalse(options(true).shows(false, true));
        assertFalse(options(false).shows(false, true));
        assertFalse(options(false).shows(true, true));
    }

    private static PresenceOptions options(boolean hideWhenPaused) {
        return new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC, "{song.name}", "{artist.name}",
                true, false, true, "Listen", hideWhenPaused);
    }

    @Test
    public void theActivityNameIsFixedOrFromTheTrack() {
        DiscordTrack track = new DiscordTrack("Song", "Artist", "Album", "id", 1000);
        assertEquals("YouTube Music", DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC.getText(track));
        assertEquals("YouTube Music RVX", DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC_RVX.getText(track));
        assertEquals("YT Music", DiscordRpcPatch.ActivityName.YT_MUSIC.getText(track));
        assertEquals("YT Music RVX", DiscordRpcPatch.ActivityName.YT_MUSIC_RVX.getText(track));
        assertEquals("Artist", DiscordRpcPatch.ActivityName.ARTIST.getText(track));
        assertEquals("Song", DiscordRpcPatch.ActivityName.SONG_TITLE.getText(track));
    }
}
