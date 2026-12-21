/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.music.patches.downloads.StreamDownloads.DeleteAll;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Locale;

public class StreamDownloadsTest {
    private static final long MB = 1024 * 1024;
    private static final StreamDownloads.Summary NO_COPIES = new StreamDownloads.Summary(0, 0, 0, 0);
    private static final StreamDownloads.Summary AUDIO = new StreamDownloads.Summary(5, MB, 0, 0);
    private static final StreamDownloads.Summary WITH_VIDEOS = new StreamDownloads.Summary(5, MB, 2, MB);

    private static final StreamDownloads.Words WORDS = MusicEnglishStrings.WORDS;

    @Test public void theSummaryCountsTheBytesOfTheAudioAndOfTheVideoCopies() {
        StreamDownloads.Summary summary = new StreamDownloads.Summary(22, 22 * 3 * MB, 7, 7 * 12 * MB);

        assertEquals(150 * MB, summary.totalBytes());
        assertEquals("150.0", StreamDownloads.megabytes(summary.totalBytes(), Locale.ROOT));
    }

    @Test public void theSummaryAndTheQuestionUseOneStringWhetherOrNotThereAreVideos() {
        assertEquals("morphe_music_stream_downloads_summary",
                StreamDownloads.summaryKey(AUDIO, DeleteAll.DELETE));
        assertEquals("morphe_music_stream_downloads_summary",
                StreamDownloads.summaryKey(WITH_VIDEOS, DeleteAll.DELETE));
        assertEquals("morphe_music_stream_downloads_delete_message",
                StreamDownloads.confirmMessageKey(DeleteAll.DELETE));
    }

    @Test public void noCopiesAndNoWorkIsTheNoneText() {
        assertEquals("morphe_music_stream_downloads_none",
                StreamDownloads.summaryKey(NO_COPIES, DeleteAll.NOTHING));
    }

    @Test public void savedCopiesAreOfferedForDeletionWhateverElseRuns() {
        assertEquals(DeleteAll.DELETE, StreamDownloads.deleteAllOf(AUDIO, false));
        assertEquals(DeleteAll.DELETE, StreamDownloads.deleteAllOf(AUDIO, true));
        assertEquals(DeleteAll.DELETE, StreamDownloads.deleteAllOf(WITH_VIDEOS, false));
    }

    @Test public void aRunOrPendingDownloadWithNoCopyIsOfferedForCancel() {
        // The first songs of a playlist are not saved yet, or an interrupted download waits to resume.
        assertEquals(DeleteAll.CANCEL, StreamDownloads.deleteAllOf(NO_COPIES, true));
    }

    @Test public void nothingSavedAndNothingRunningOffersNothing() {
        assertEquals(DeleteAll.NOTHING, StreamDownloads.deleteAllOf(NO_COPIES, false));
    }

    @Test public void aCancelOfferIsWordedAsACancelNotADelete() {
        assertEquals("morphe_music_stream_downloads_cancel_title", StreamDownloads.confirmTitleKey(DeleteAll.CANCEL));
        assertEquals("morphe_music_stream_downloads_cancel_message",
                StreamDownloads.confirmMessageKey(DeleteAll.CANCEL));
        assertEquals("morphe_music_stream_downloads_pending_summary",
                StreamDownloads.summaryKey(NO_COPIES, DeleteAll.CANCEL));
        assertEquals("morphe_music_stream_downloads_canceled", StreamDownloads.doneKey(DeleteAll.CANCEL));
    }

    @Test public void aDeleteOfferKeepsTheDeleteWording() {
        assertEquals("morphe_music_stream_downloads_delete_title", StreamDownloads.confirmTitleKey(DeleteAll.DELETE));
        assertEquals("morphe_music_stream_downloads_deleted", StreamDownloads.doneKey(DeleteAll.DELETE));
    }

    @Test public void megabytesHaveOneDecimalInTheGivenLocale() {
        assertEquals("11.3", StreamDownloads.megabytes(11_829_048, Locale.ROOT));
        assertEquals("11,3", StreamDownloads.megabytes(11_829_048, Locale.GERMANY));
    }

    @Test public void exactlyOneIsSingularInEveryCount() {
        assertEquals("1 song", WORDS.text(StreamDownloads.songsKey(1), 1));
        assertEquals("2 songs", WORDS.text(StreamDownloads.songsKey(2), 2));
        assertEquals("1 stream download", WORDS.text(StreamDownloads.copiesKey(1), 1));
        assertEquals("12 stream downloads", WORDS.text(StreamDownloads.copiesKey(12), 12));
        assertEquals("1 video", WORDS.text(StreamDownloads.videosKey(1), 1));
        assertEquals("5 videos", WORDS.text(StreamDownloads.videosKey(5), 5));
    }

    @Test public void theDeleteQuestionCountsOneVideoAndManyStreamDownloadsInTheirOwnNumber() {
        StreamDownloads.Summary summary = new StreamDownloads.Summary(12, 50 * MB, 1, 9 * MB);

        assertTrue(StreamDownloads.confirmMessage(summary, DeleteAll.DELETE, WORDS, Locale.ROOT)
                .startsWith("Delete 12 stream downloads and 1 video (59.0 MB)? "));
    }

    @Test public void theDeleteQuestionCountsOneStreamDownloadAndManyVideosInTheirOwnNumber() {
        StreamDownloads.Summary summary = new StreamDownloads.Summary(1, 3 * MB, 4, 12 * MB);

        assertTrue(StreamDownloads.confirmMessage(summary, DeleteAll.DELETE, WORDS, Locale.ROOT)
                .startsWith("Delete 1 stream download and 4 videos (15.0 MB)? "));
    }

    @Test public void theDeleteQuestionOmitsTheVideosWhenThereAreNone() {
        StreamDownloads.Summary summary = new StreamDownloads.Summary(1, 3 * MB, 0, 0);

        assertTrue(StreamDownloads.confirmMessage(summary, DeleteAll.DELETE, WORDS, Locale.ROOT)
                .startsWith("Delete 1 stream download (3.0 MB)? "));
        assertTrue(StreamDownloads.confirmMessage(AUDIO, DeleteAll.DELETE, WORDS, Locale.ROOT)
                .startsWith("Delete 5 stream downloads (1.0 MB)? "));
    }

    @Test public void theSummaryRowCountsSongsAndVideosInTheirOwnNumber() {
        assertEquals("1 song saved for local playback, 3.0 MB. Tap to manage downloads",
                StreamDownloads.summaryText(new StreamDownloads.Summary(1, 3 * MB, 0, 0), DeleteAll.DELETE, WORDS,
                        Locale.ROOT));
        assertEquals("10 songs and 1 video saved for local playback, 58.0 MB. Tap to manage downloads",
                StreamDownloads.summaryText(new StreamDownloads.Summary(10, 40 * MB, 1, 18 * MB), DeleteAll.DELETE,
                        WORDS, Locale.ROOT));
        assertEquals("1 song and 2 videos saved for local playback, 5.0 MB. Tap to manage downloads",
                StreamDownloads.summaryText(new StreamDownloads.Summary(1, 3 * MB, 2, 2 * MB), DeleteAll.DELETE,
                        WORDS, Locale.ROOT));
    }

    @Test public void theSummaryRowForNothingAndForPendingWorkTakesNoCounts() {
        assertEquals("No stream downloads saved",
                StreamDownloads.summaryText(NO_COPIES, DeleteAll.NOTHING, WORDS, Locale.ROOT));
        assertTrue(StreamDownloads.summaryText(NO_COPIES, DeleteAll.CANCEL, WORDS, Locale.ROOT)
                .startsWith("No stream downloads saved yet."));
    }

    @Test public void theDoneToastCountsTheDeletedStreamDownloads() {
        assertEquals("Deleted 1 stream download", StreamDownloads.doneText(DeleteAll.DELETE, 1, WORDS));
        assertEquals("Deleted 12 stream downloads", StreamDownloads.doneText(DeleteAll.DELETE, 12, WORDS));
        assertEquals("Pending stream downloads canceled", StreamDownloads.doneText(DeleteAll.CANCEL, 0, WORDS));
    }

    @Test public void theCancelQuestionTakesNoCounts() {
        assertTrue(StreamDownloads.confirmMessage(NO_COPIES, DeleteAll.CANCEL, WORDS, Locale.ROOT)
                .startsWith("Stream downloads that are running or waiting to resume are canceled"));
    }

    @Test public void theOfflineReadyRowCountsSongsInTheirOwnNumber() {
        assertEquals("Offline ready: 3 of 12 songs. Songs that are not ready fill in while you are online",
                StreamDownloads.readinessText(new StreamDownloads.Readiness(3, 12), WORDS));
        assertEquals("Offline ready: 1 of 1 song. Songs that are not ready fill in while you are online",
                StreamDownloads.readinessText(new StreamDownloads.Readiness(1, 1), WORDS));
        assertEquals("Offline ready: 0 of 1 song. Songs that are not ready fill in while you are online",
                StreamDownloads.readinessText(new StreamDownloads.Readiness(0, 1), WORDS));
    }
}
