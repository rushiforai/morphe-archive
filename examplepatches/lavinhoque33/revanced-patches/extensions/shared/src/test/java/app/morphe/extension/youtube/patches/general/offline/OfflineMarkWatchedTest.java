/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.general.offline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import fi.iki.elonen.NanoHTTPD;

/**
 * "Mark downloads as watched" starts only after a download was published and listed, and never decides the
 * outcome of the download.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class OfflineMarkWatchedTest {
    private static final AtomicInteger NEXT_VIDEO = new AtomicInteger();
    private static final String TITLE = "Fixture title";
    private static final String LIBRARY = "/library.jpg";

    // An empty moov is enough for the real tagger; the test needs no codec.
    private static final byte[] MP4 = HexFormat.of().parseHex("000000086d6f6f76");
    private static final byte[] LIBRARY_IMAGE = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAIAAACQd1PeAAAADElEQVR4nGNgYPgPAAEDAQAIicLsAAAAAElFTkSuQmCC");

    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    private Context context;
    private NanoHTTPD server;
    private String videoId;
    private OfflineFormats.Stream audio;
    private OfflineFormats.Resolved resolved;

    @Before
    public void setUp() throws IOException {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.39.525";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        Settings.IN_APP_DOWNLOADER.save(true);
        Settings.MARK_DOWNLOADS_AS_WATCHED.save(true);

        File external = temporary.newFolder();
        context = new ContextWrapper(app) {
            @Override
            public File getExternalFilesDir(String type) {
                return new File(external, type);
            }
        };

        // Another video id each time: the offline index outlives a test.
        videoId = String.format("Mark%07d", NEXT_VIDEO.incrementAndGet());
        server = new NanoHTTPD("127.0.0.1", 0) {
            @Override
            public Response serve(IHTTPSession session) {
                if (!LIBRARY.equals(session.getUri())) {
                    return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "");
                }
                return newFixedLengthResponse(Response.Status.OK, "application/octet-stream",
                        new ByteArrayInputStream(LIBRARY_IMAGE), LIBRARY_IMAGE.length);
            }
        };
        server.start(NanoHTTPD.SOCKET_READ_TIMEOUT, true);

        audio = new OfflineFormats.Stream("", 140, "audio/mp4", MP4.length, 0, 0,
                OfflineFormats.CODEC_AAC, 128_000, true, false, false, -1, "");
        resolved = new OfflineFormats.Resolved(videoId, 0, null, null, TITLE, "Fixture channel", "", 0,
                "http://127.0.0.1:" + server.getListeningPort() + LIBRARY, List.of(), audio, null,
                new OfflineCaptions.Catalog(List.of()), List.of());
    }

    @After
    public void tearDown() {
        server.stop();
        Settings.MARK_DOWNLOADS_AS_WATCHED.save(false);
        Settings.IN_APP_DOWNLOADER.save(false);
    }

    @Test
    public void markingStartsOnceAfterTheDownloadIsPublishedAndListed() throws IOException {
        List<Boolean> savedWhenStarted = new ArrayList<>();
        var task = singleTask(() -> savedWhenStarted.add(isPublishedAndListed()));

        complete(task, source());

        assertEquals(List.of(true), savedWhenStarted);
        assertTrue(task.succeeded);
    }

    @Test
    public void everyPlaylistEntryMarksItselfAfterItsOwnSave() throws IOException {
        List<Boolean> savedWhenStarted = new ArrayList<>();
        var task = playlistTask(() -> savedWhenStarted.add(isPublishedAndListed()));

        complete(task, source());

        assertEquals(List.of(true), savedWhenStarted);
        assertTrue(task.succeeded);
    }

    @Test
    public void turningTheSettingOffBeforeTheSaveCompletesSkipsMarkingButKeepsTheDownload() throws IOException {
        List<Boolean> started = new ArrayList<>();
        var task = singleTask(() -> started.add(true));
        Settings.MARK_DOWNLOADS_AS_WATCHED.save(false);

        complete(task, source());

        assertTrue(started.isEmpty());
        assertTrue(task.succeeded);
        assertTrue(isPublishedAndListed());
    }

    @Test
    public void markingNeedsTheBuiltInDownloaderToStillBeOn() throws IOException {
        List<Boolean> started = new ArrayList<>();
        var task = singleTask(() -> started.add(true));
        Settings.IN_APP_DOWNLOADER.save(false);

        complete(task, source());

        assertTrue(started.isEmpty());
        assertTrue(task.succeeded);
    }

    @Test
    public void aCancelledDownloadNeverMarks() throws IOException {
        List<Boolean> started = new ArrayList<>();
        var task = singleTask(() -> started.add(true));
        task.cancelled = true;
        File source = source();

        assertThrows(CancellationException.class, () -> complete(task, source));

        assertTrue(started.isEmpty());
        assertFalse(task.succeeded);
        assertFalse(isPublishedAndListed());
    }

    @Test
    public void aSaveThatFailsNeverMarks() throws IOException {
        List<Boolean> started = new ArrayList<>();
        var task = singleTask(() -> started.add(true));
        File missing = new File(temporary.getRoot(), "missing");

        assertThrows(IOException.class, () -> complete(task, missing));

        assertTrue(started.isEmpty());
        assertFalse(task.succeeded);
        assertFalse(isPublishedAndListed());
    }

    @Test
    public void aMarkingFailureLeavesTheSavedDownloadASuccess() throws IOException {
        var task = singleTask(() -> {
            throw new IllegalStateException("Request failed");
        });

        complete(task, source());

        assertTrue(task.succeeded);
        assertFalse(task.failed);
        assertTrue(isPublishedAndListed());
    }

    @Test
    public void aDownloadQueuedWithoutTheSettingPreparesNoRequest() {
        Settings.MARK_DOWNLOADS_AS_WATCHED.save(false);
        assertNull(OfflineDownloader.prepareWatchedMark(videoId));

        Settings.MARK_DOWNLOADS_AS_WATCHED.save(true);
        Settings.IN_APP_DOWNLOADER.save(false);
        assertNull(OfflineDownloader.prepareWatchedMark(videoId));
    }

    private OfflineDownloader.Task singleTask(Runnable markWatched) {
        var sponsor = new OfflineSponsorBlock.Selection(false, List.of(), null);
        return new OfflineDownloader.Task(resolved, audio, sponsor, null, false, markWatched);
    }

    private OfflineDownloader.Task playlistTask(Runnable markWatched) {
        var sponsor = new OfflineSponsorBlock.Selection(false, List.of(), null);
        var batch = new OfflineDownloader.Batch("Playlist", 1, 0, OfflineCaptions.Selection.none(), sponsor);
        var entry = new OfflinePlaylist.Entry(videoId, TITLE, 1000);
        var item = OfflinePlaylistSelection.from(List.of(entry), key -> false).get(0).format(true, Integer.MAX_VALUE);

        // A playlist entry picks its stream when it starts.
        var task = new OfflineDownloader.Task(item, 1, batch, markWatched);
        task.resolved = resolved;
        task.stream = audio;
        return task;
    }

    private File source() throws IOException {
        File source = temporary.newFile();
        Files.write(source.toPath(), MP4);
        return source;
    }

    private void complete(OfflineDownloader.Task task, File source) throws IOException {
        OfflineDownloader.saveCompletedDownload(context, task, new File[]{source}, null, id -> null);
    }

    private boolean isPublishedAndListed() {
        OfflineVideo saved = OfflineIndex.get(OfflineVideo.keyOf(videoId, true));
        return saved != null && OfflineMediaStore.exists(context, saved.contentUri);
    }
}
