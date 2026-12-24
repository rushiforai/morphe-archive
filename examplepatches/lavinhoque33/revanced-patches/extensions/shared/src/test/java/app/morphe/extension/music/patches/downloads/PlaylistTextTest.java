/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-11-08.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

public class PlaylistTextTest {
    @Test public void theReasonIsTheMessage() {
        assertEquals("Playlist title is unavailable",
                PlaylistText.failureReason(new IOException("Playlist title is unavailable")));
    }

    @Test public void aMessageWithoutTextNamesTheClass() {
        assertEquals("IOException", PlaylistText.failureReason(new IOException()));
        assertEquals("IOException", PlaylistText.failureReason(new IOException("  \n ")));
    }

    @Test public void onlyTheFirstLineIsKept() {
        assertEquals("first", PlaylistText.failureReason(new IOException("first\nsecond")));
        assertEquals("first", PlaylistText.failureReason(new IOException("\n  first  \r\nsecond")));
        assertEquals("first", PlaylistText.failureReason(new IOException("first\rsecond")));
    }

    @Test public void aLongReasonIsCutToOneShortLine() {
        String reason = PlaylistText.failureReason(new IOException("x".repeat(300)));
        assertEquals(PlaylistText.MAX_REASON, reason.length());
        assertTrue(reason.endsWith("…"));
    }

    private static final StreamDownloads.Words WORDS = MusicEnglishStrings.WORDS;

    private static String streamText(int downloaded, int total, int skipped, VideoCopyDownloader.Outcome videos) {
        return PlaylistText.completion(DownloadMode.STREAM_COPY, downloaded, total, skipped, videos, WORDS);
    }

    @Test public void oneVideoAndManyTracksAreEachCountedInTheirOwnNumber() {
        assertEquals("Stream downloads saved: 4 tracks, 1 video",
                streamText(4, 4, 0, new VideoCopyDownloader.Outcome(0, 1, 0)));
        assertEquals("Stream downloads saved: 1 track, 5 videos",
                streamText(1, 1, 0, new VideoCopyDownloader.Outcome(2, 3, 0)));
        assertEquals("Stream downloads saved: 1 track, 1 video",
                streamText(1, 1, 0, new VideoCopyDownloader.Outcome(1, 0, 0)));
    }

    @Test public void aListWithEverythingSavedSaysSoInTheSameCounts() {
        assertEquals("Stream downloads already saved: 3 tracks, 1 video",
                streamText(0, 3, 0, new VideoCopyDownloader.Outcome(1, 0, 0)));
        assertEquals("Stream downloads already saved: 1 track",
                streamText(0, 1, 0, VideoCopyDownloader.Outcome.NONE));
    }

    @Test public void aListWithoutVideosCountsOnlyItsTracks() {
        assertEquals("Stream downloads saved: 1 track", streamText(1, 1, 0, VideoCopyDownloader.Outcome.NONE));
        assertEquals("Stream downloads saved: 4 tracks", streamText(4, 4, 0, VideoCopyDownloader.Outcome.NONE));
    }

    @Test public void videosThatCouldNotBeSavedAreCountedInTheirOwnNumber() {
        assertEquals("Stream downloads saved: 4 tracks, 2 videos (1 video not saved)",
                streamText(4, 4, 0, new VideoCopyDownloader.Outcome(0, 2, 1)));
        assertEquals("Stream downloads saved: 4 tracks, 2 videos (3 videos not saved)",
                streamText(4, 4, 0, new VideoCopyDownloader.Outcome(0, 2, 3)));
    }

    @Test public void completedDownloadsExplainTheDifferenceFromTheOnlineCount() {
        assertEquals("8/13 saved · 5 unavailable", PlaylistText.libraryCount(8, 8, 13, false, "8 songs", WORDS));
        assertEquals("7/8 saved · 1 unavailable", PlaylistText.libraryCount(7, 7, 8, false, "7 songs", WORDS));
        assertEquals("4/7 saved · 3 unavailable", PlaylistText.libraryCount(4, 4, 7, false, "4 songs", WORDS));
        assertEquals("Stream downloads already saved: 7/8 tracks (1 unavailable skipped)",
                streamText(0, 7, 1, VideoCopyDownloader.Outcome.NONE));
        assertEquals("Stream downloads saved: 4/6 tracks, 1 video (1 video not saved) (2 unavailable skipped)",
                streamText(4, 4, 2, new VideoCopyDownloader.Outcome(0, 1, 1)));
    }

    @Test public void aMissingCopyIsNotAnUnavailableRowAndRepeatedSongsKeepTheirPositions() {
        var tracks = List.of("first", PlaylistPage.UNAVAILABLE, "first", "last");
        var progress = PlaylistTransfer.progress(tracks, "first"::equals);
        assertEquals("2/4 saved · 1 unavailable", PlaylistText.libraryCount(progress.ready(), progress.total(),
                tracks.size(), true, "2 songs", WORDS));
        assertEquals("2 of 3 ready", PlaylistText.libraryCount(2, 3, 3, true, "2 songs", WORDS));
        assertEquals("3 songs", PlaylistText.libraryCount(3, 3, 3, false, "3 songs", WORDS));
    }

    @Test public void aDeviceFilesPlaylistCountsItsTracksInTheirOwnNumber() {
        VideoCopyDownloader.Outcome none = VideoCopyDownloader.Outcome.NONE;

        assertEquals("Playlist ready in Device files: 1 track",
                PlaylistText.completion(DownloadMode.LOCAL_FILES, 1, 1, 0, none, WORDS));
        assertEquals("Playlist ready in Device files: 12 tracks",
                PlaylistText.completion(DownloadMode.LOCAL_FILES, 12, 12, 0, none, WORDS));
    }

    @Test public void theDeviceFilesTextKeepsItsTranslatedStringForManyTracks() {
        // Translations of this string take the plain number, so only the singular has a string of its own.
        assertEquals("morphe_music_playlist_download_complete", PlaylistText.deviceFilesCompleteKey(12));
        assertEquals("morphe_music_playlist_download_complete_one", PlaylistText.deviceFilesCompleteKey(1));
    }

    @Test public void aRemovedPlaylistCountsTheDeletedSongsInTheirOwnNumber() {
        assertEquals("Playlist download removed: 1 song deleted", PlaylistText.removedText(1, WORDS));
        assertEquals("Playlist download removed: 12 songs deleted", PlaylistText.removedText(12, WORDS));
    }

    @Test public void aSongHeldByOneOrManyListsNamesThemInTheirOwnNumber() {
        assertTrue(PlaylistText.removeSongMessage(0, WORDS).startsWith("The saved stream copy of this song"));
        assertFalse(PlaylistText.removeSongMessage(0, WORDS).contains("belongs to"));
        assertTrue(PlaylistText.removeSongMessage(1, WORDS)
                .contains("It also belongs to 1 downloaded playlist or album, which will lack it."));
        assertTrue(PlaylistText.removeSongMessage(3, WORDS)
                .contains("It also belongs to 3 downloaded playlists or albums, which will lack it."));
    }
}
