/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.VideoDetails;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.music.patches.downloads.PendingPlaylistCompletionTest")
public class PendingPlaylistCompletionTest {
    private static final String LIVE = "PL_live";
    private static final String STALE = "PL_stale";
    private static final String FIRST = "firstSongId";
    private static final String MISSING = "secondTrack";
    private static final String LEGACY = "thirdSongId";
    private static final String UNRELATED = "anotherSong";
    private static final SourceHeader HEADER = new SourceHeader("Playlist", "", "");
    private static final byte[] AUDIO = {0x1a, 0x45, (byte) 0xdf, (byte) 0xa3, 1, 2, 3, 4};
    private static final Format FORMAT = Format.newBuilder().setItag(251).setMimeType("audio/webm; codecs=\"opus\"")
            .setContentLength(AUDIO.length).setLastModified(123).build();

    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test public void coldRecoveryAndIndividualPublicationClearOnlyTheCompletedPendingRecords() throws Exception {
        var app = RuntimeEnvironment.getApplication();
        Utils.setContext(app);
        var work = new FutureTask<Void>(() -> {
            var sources = new OfflineSourceStore(new File(app.getFilesDir(), "rvx_offline_sources.json"));
            List<String> liveTracks = List.of(FIRST, PlaylistPage.UNAVAILABLE, MISSING, FIRST);
            sources.remember(LIVE, HEADER, liveTracks, 1, true);
            sources.remember(STALE, HEADER, List.of(LEGACY), 1, true);

            synchronized (PlaylistSync.MUTATION) {
                // The unpatched host can write the marker preferences but cannot publish a source through StreamSwap.
                DownloadedMarkers.onPlaylistStarted(LIVE, liveTracks, HEADER);
                DownloadedMarkers.onPlaylistStarted(STALE, List.of(LEGACY), HEADER);
                saveCopy(FIRST, false);
                saveCopy(LEGACY, true); // Saved by the previous app build without a playlist completion event.
            }
            DownloadedMarkers.recoverIndividuallyCompletedSources();
            assertEquals(Set.of(LIVE), DownloadedMarkers.pendingPlaylistIds());
            assertTrue(DownloadedMarkers.completedStreamSource(OfflineCopyStore.source(STALE)));
            assertFalse(DownloadedMarkers.isPlaylistPending(STALE));

            synchronized (PlaylistSync.MUTATION) {
                saveCopy(UNRELATED, true);
                DownloadedMarkers.onIndividualStreamCopyKept(UNRELATED, null);
                assertTrue(DownloadedMarkers.hasPendingDownload(LIVE));
                assertTrue(DownloadedMarkers.isPlaylistPending(LIVE));

                saveCopy(MISSING, true);
                DownloadedMarkers.onIndividualStreamCopyKept(MISSING, null);
            }
            assertTrue(DownloadedMarkers.pendingPlaylistIds().isEmpty());
            assertFalse(DownloadedMarkers.isPlaylistPending(LIVE));
            assertTrue(DownloadedMarkers.completedStreamSource(OfflineCopyStore.source(LIVE)));
            assertEquals(liveTracks, DownloadedMarkers.savedTrackLists().get(LIVE));
            assertTrue(RawAudioStore.individualIds().contains(MISSING));
            return null;
        });
        Thread worker = new Thread(work, "pending-playlist-completion-test");
        worker.setDaemon(true);
        worker.start();
        work.get(10, TimeUnit.SECONDS);
    }

    private void saveCopy(String id, boolean individual) throws Exception {
        File bytes = folder.newFile();
        Files.write(bytes.toPath(), AUDIO);
        var prepared = RawAudioFiles.prepare(id, bytes, FORMAT.getItag(), FORMAT.getMimeType(), AUDIO.length,
                FORMAT.getLastModified(), null, individual);
        assertTrue(RawAudioStore.retain(prepared));
        VideoDetails details = VideoDetails.newBuilder().setVideoId(id).setTitle(id).build();
        OfflineCopyStore.storeDownloaded(id, FORMAT, details, new AudioTagger.Tags(id, "Artist", null, null));
    }
}
