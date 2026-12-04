/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.shared;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TrackMetadataCleanupTest {
    @Test
    public void titleClutterInBracketsIsRemoved() {
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (Official Video)"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song [Official Audio]"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (Lyric Video)"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (Remastered 2011)"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (2009 Remaster)"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (Live at Wembley)"));
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (HD)"));
    }

    @Test
    public void aTitleWithoutClutterIsKept() {
        assertEquals("Live and Let Die", TrackMetadataCleanup.removeTitleClutter("Live and Let Die"));
        assertEquals("Song (feat. Someone)", TrackMetadataCleanup.removeTitleClutter("Song (feat. Someone)"));
        assertEquals("Video Killed the Radio Star",
                TrackMetadataCleanup.removeTitleClutter("Video Killed the Radio Star"));
    }

    @Test
    public void severalTagsAreAllRemoved() {
        assertEquals("Song", TrackMetadataCleanup.removeTitleClutter("Song (Official Video) [HD]"));
    }

    @Test
    public void theTopicSuffixOfAnArtistIsRemoved() {
        assertEquals("Artist", TrackMetadataCleanup.removeArtistClutter("Artist - Topic"));
        assertEquals("Artist", TrackMetadataCleanup.removeArtistClutter("Artist - topic"));
        assertEquals("Topic Band", TrackMetadataCleanup.removeArtistClutter("Topic Band"));
    }

    @Test
    public void theRemasterTagOfAnAlbumIsRemoved() {
        assertEquals("Album", TrackMetadataCleanup.removeAlbumClutter("Album (Remastered)"));
        assertEquals("Album (Deluxe)", TrackMetadataCleanup.removeAlbumClutter("Album (Deluxe)"));
    }

    @Test
    public void whitespaceIsCollapsedAndTrimmed() {
        assertEquals("a b c", TrackMetadataCleanup.normalizeWhitespace("  a \t b\n c  "));
        assertEquals("", TrackMetadataCleanup.normalizeWhitespace("   "));
    }
}
