/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.*;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.ByteRange;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.VideoDetails;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.music.patches.downloads.OfflineSongPairTest")
public class OfflineSongPairTest {
    @Rule public final TemporaryFolder temporary = new TemporaryFolder();

    private static Format format(int itag, String mime, int length) {
        return Format.newBuilder().setItag(itag).setMimeType(mime).setContentLength(length).setLastModified(123)
                .setInitRange(ByteRange.newBuilder().setStart(0).setEnd(9))
                .setIndexRange(ByteRange.newBuilder().setStart(10).setEnd(19)).setApproxDurationMs(299_000).build();
    }

    private File stream(int length) throws Exception {
        File file = temporary.newFile();
        Files.write(file.toPath(), new byte[length]);
        return file;
    }

    @Test public void restoredSongUsesItsCommittedPairBeforeRawAudioEvenWithoutAPlaylistCommand() throws Exception {
        var app = RuntimeEnvironment.getApplication();
        Utils.setContext(app);
        var job = new FutureTask<Void>(() -> {
            Format video = format(134, "video/mp4; codecs=\"avc1.4D401E\"", 200);
            Format audio = format(251, "audio/webm; codecs=\"opus\"", 100);
            var details = VideoDetails.newBuilder().setVideoId("clip").setTitle("Video")
                    .setLengthSeconds(299).setMusicVideoType(CommandRewrite.TYPE_OMV);
            byte[] pair = PlayerResponse.newBuilder().setVideoDetails(details).setStreamingData(StreamingData
                    .newBuilder().addAdaptiveFormats(video).addAdaptiveFormats(audio)).build().toByteArray();
            byte[] song = OfflineResponseTrim.fromDownload(audio.toBuilder().setApproxDurationMs(258_000).build(),
                    details.setVideoId("song").setTitle("Recording").setLengthSeconds(258)
                            .setMusicVideoType(CommandRewrite.TYPE_ATV).build());
            var songs = new OfflineCopyFiles(new File(app.getFilesDir(), "rvx_offline"));
            assertNotNull(songs.write(new OfflineCopyMetadata("song", "Recording", "Artist", "Album", 258_000,
                    "", 1000, OfflineCopyMetadata.SOURCE_DOWNLOAD), song, null));
            var folder = new File(app.getFilesDir(), "rvx_video");
            var files = new VideoCopyFiles(folder);
            var download = new VideoCopyLogic.Download(new VideoCopyLogic.Stream(134, video.getMimeType(), 200, 123),
                    new VideoCopyLogic.Stream(251, audio.getMimeType(), 100, 123), 299_000, pair);
            assertTrue(files.retain("clip", "song", "album", stream(200), stream(100), download));

            OfflineCopyStore.loadPlaybackData();
            byte[] answer = OfflineReplay.storedResponseOf("song");
            var restored = PlayerResponse.parseFrom(OfflineReplayResponse.prepare(answer));
            assertTrue(StreamSwapLogic.matchesPair(restored, "song", "clip", "song", 299_000));
            assertEquals("Recording", restored.getVideoDetails().getTitle());
            assertEquals(299, restored.getVideoDetails().getLengthSeconds());
            assertEquals(CommandRewrite.TYPE_OMV, restored.getVideoDetails().getMusicVideoType());
            assertEquals(video, VideoCopyLogic.adaptiveOf(restored, 134));
            assertEquals(audio, VideoCopyLogic.adaptiveOf(restored, 251));
            var exact = PlayerResponse.parseFrom(OfflineReplay.storedResponseOf("clip"));
            assertEquals("clip", exact.getVideoDetails().getVideoId());
            assertEquals("Video", exact.getVideoDetails().getTitle());

            Files.delete(new File(folder, "clip.video").toPath());
            assertArrayEquals(song, OfflineReplay.storedResponseOf("song"));
            return null;
        });
        new Thread(job, "cold-song-pair").start();
        job.get(10, TimeUnit.SECONDS);
    }
}
