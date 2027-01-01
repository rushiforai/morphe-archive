/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import app.morphe.extension.youtube.shared.ForegroundPlaylist.Watch;

public class CopyTranscriptTest {
    @Test
    public void asynchronousOptionsCannotAdoptAnotherWatchOfTheSameVideo() {
        Object epoch = new Object();
        Watch original = new Watch("lecture", "course", epoch);
        Watch other = new Watch("lecture", "favorites", epoch);
        Watch reopened = new Watch("lecture", "course", epoch);

        assertSame(original, CopyTranscript.playlistForOptions(original, original));
        assertNull(CopyTranscript.playlistForOptions(original, reopened));
        assertNull(CopyTranscript.playlistForOptions(null, other));
        assertNull(CopyTranscript.playlistForOptions(original, null));

        // A watch change during source loading must stay invalid even if the old watch is back at Save.
        Watch sheet = CopyTranscript.playlistForOptions(original, other);
        assertNull(sheet);
        assertNull(CopyTranscript.playlistForOptions(sheet, original));
    }
}
