/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.zip.ZipInputStream;

import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Track;
import app.morphe.extension.youtube.patches.transcript.TranscriptArchive.File;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.RateLimited;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.Video;

public class TranscriptArchiveTest {
    private static final Video FIRST = new Video("first", "Lecture");
    private static final Video LAST = new Video("last", "Finale");

    @Test
    public void archiveKeepsPlaylistNumbersAcrossSkipsAndDuplicateTitles() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var videos = List.of(FIRST, new Video("", "Deleted"), new Video("none", "No captions"),
                new Video("bad", "Error"), FIRST, LAST);
        var progress = new ArrayList<Integer>();
        var result = TranscriptArchive.write(bytes, videos, TranscriptFormat.SRT, id -> switch (id) {
            case "none" -> null;
            case "bad" -> throw new IOException();
            case "first", "last" -> new File("fr", "Épisode " + id);
            default -> throw new AssertionError(id);
        }, () -> {}, (done, saved) -> progress.add(saved));

        assertEquals(List.of(1, 1, 1, 1, 2, 3), progress);
        assertEquals(new TranscriptArchive.Result(3, 2, 1, 0, false), result);
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertEquals("0001 - Lecture [fr].srt", zip.getNextEntry().getName());
            assertEquals("Épisode first", new String(zip.readAllBytes(), UTF_8));
            assertEquals("0005 - Lecture [fr].srt", zip.getNextEntry().getName());
            assertEquals("0006 - Finale [fr].srt", zip.getNextEntry().getName());
            assertEquals("Épisode last", new String(zip.readAllBytes(), UTF_8));
            assertNull(zip.getNextEntry());
        }
    }

    @Test
    public void unsafeNamesStayFlatAndFitOneFilesystemComponent() throws Exception {
        var bytes = new ByteArrayOutputStream();
        String title = "../\\bad:<>?*\n\u202e" + "𐐀".repeat(90);
        TranscriptArchive.write(bytes, List.of(new Video("a", title)), TranscriptFormat.WEBVTT,
                id -> new File("../../en", "WEBVTT"), () -> {}, (done, saved) -> {});
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            String name = zip.getNextEntry().getName();
            assertTrue(name.getBytes(UTF_8).length <= 255);
            assertTrue(name.endsWith(".vtt"));
            assertFalse(name.contains("/"));
            assertFalse(name.contains("\\"));
            assertFalse(name.contains("\u202e"));
            assertFalse(name.contains("?"));
        }
    }

    @Test
    public void ordinaryFailuresCannotTruncateALaterGoodTranscript() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var videos = List.of(FIRST, new Video("bad", ""), new Video("bad", ""), new Video("bad", ""), LAST);
        var result = TranscriptArchive.write(bytes, videos, TranscriptFormat.TEXT, id -> {
            if (id.equals("bad")) throw new IOException("Unavailable");
            return new File("en", id);
        }, () -> {}, (done, saved) -> {});

        assertEquals(new TranscriptArchive.Result(2, 0, 3, 0, false), result);
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertEquals("0001 - Lecture [en].txt", zip.getNextEntry().getName());
            assertEquals("0005 - Finale [en].txt", zip.getNextEntry().getName());
            assertEquals("last", new String(zip.readAllBytes(), UTF_8));
        }
    }

    @Test
    public void rateLimitStopsRequestsAndKeepsAlreadyCompletedFiles() throws Exception {
        var bytes = new ByteArrayOutputStream();
        var result = TranscriptArchive.write(bytes, List.of(FIRST, new Video("limit", ""), LAST),
                TranscriptFormat.TEXT, id -> switch (id) {
                    case "first" -> new File("en", "Lesson");
                    case "limit" -> throw new RateLimited();
                    default -> throw new AssertionError(id);
                }, () -> {}, (done, saved) -> {});
        assertEquals(new TranscriptArchive.Result(1, 0, 1, 1, true), result);
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertEquals("0001 - Lecture [en].txt", zip.getNextEntry().getName());
            assertEquals("Lesson", new String(zip.readAllBytes(), UTF_8));
            assertNull(zip.getNextEntry());
        }
    }

    @Test
    public void storageFailureIsNotReportedAsASuccessfulPartialArchive() {
        var full = new OutputStream() {
            @Override
            public void write(int value) throws IOException {
                throw new IOException("Out of space");
            }
        };
        assertThrows(IOException.class, () -> TranscriptArchive.write(full, List.of(FIRST), TranscriptFormat.SRT,
                id -> new File("en", "Lesson"), () -> {}, (done, saved) -> {}));
    }

    @Test
    public void cancellationDuringFetchIsNotASkippedVideo() {
        var requests = new ArrayList<String>();
        assertThrows(CancellationException.class, () -> TranscriptArchive.write(new ByteArrayOutputStream(),
                List.of(FIRST, LAST), TranscriptFormat.TEXT, id -> {
                    requests.add(id);
                    return new File("en", "Lesson");
                }, () -> {
                    if (!requests.isEmpty()) throw new CancellationException();
                }, (done, saved) -> { throw new AssertionError(); }));
        assertEquals(List.of("first"), requests);
    }

    @Test
    public void languageChoiceUsesThisVideosTracksAndOnlyTranslatesWhenRequested() {
        var old = new TranscriptSource(new Track("old", "fr-CA", "French", false), false);
        var english = new TranscriptSource(new Track("first", "en", "English", false), false);
        var french = new TranscriptSource(new Track("other", "fr", "French", false), false);
        var translate = new TranscriptSource(english.track(), true);
        assertEquals(french, TranscriptArchive.choose(List.of(english, french), old, Locale.US));
        assertEquals(english, TranscriptArchive.choose(List.of(english), old, Locale.US));
        assertEquals(french, TranscriptArchive.choose(List.of(english, french), translate, Locale.FRANCE));
        assertEquals(new TranscriptSource(french.track(), true),
                TranscriptArchive.choose(List.of(french), translate, Locale.GERMANY));
    }
}
