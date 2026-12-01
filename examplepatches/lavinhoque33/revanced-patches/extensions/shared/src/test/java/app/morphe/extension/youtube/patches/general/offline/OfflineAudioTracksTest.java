/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */

package app.morphe.extension.youtube.patches.general.offline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.List;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.DownloadAudioTrack;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.StreamingData;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.VideoDetails;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class OfflineAudioTracksTest {
    private static final String VIDEO_ID = "abc12345678";
    private static final String H264 = "video/mp4; codecs=\"avc1.640028\"";
    private static final String VP9 = "video/webm; codecs=\"vp9\"";
    private static final String AAC = "audio/mp4; codecs=\"mp4a.40.2\"";
    private static final String OPUS = "audio/webm; codecs=\"opus\"";
    private static final String ORIGINAL = "&xtags=acont%3Doriginal%3Alang%3Den-US";
    private static final String DUBBED = "&xtags=acont%3Ddubbed%3Alang%3Des-US";

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.39.525";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @Test
    public void everyLanguageIsListedAndTheDefaultAudioStaysTheOriginal() {
        OfflineFormats.Resolved resolved = parse(multiLanguage());
        assertNotNull(resolved);

        List<OfflineFormats.AudioTrack> tracks = resolved.audioTracks();
        assertEquals(List.of("en-US.4", "es-US.10"), tracks.stream().map(OfflineFormats.AudioTrack::id).toList());
        assertEquals("English (United States) original", tracks.get(0).name());
        assertTrue(tracks.get(0).original());
        assertFalse(tracks.get(1).original());

        assertEquals("en-US.4", resolved.audio().audioTrack());
        assertEquals("en-US.4", resolved.webmAudio().audioTrack());
        assertEquals("en-US.4", resolved.defaultTrack().id());
    }

    @Test
    public void aTrackSuppliesTheAudioOfEachVideoAndTheAudioOnlyFiles() {
        OfflineFormats.Resolved resolved = parse(multiLanguage());
        assertNotNull(resolved);
        OfflineFormats.Stream h264 = resolved.videos().stream().filter(video -> !video.isVp9()).findFirst().get();
        OfflineFormats.Stream vp9 = resolved.videos().stream().filter(OfflineFormats.Stream::isVp9).findFirst().get();

        assertEquals(140, resolved.audioFor(h264, null).itag());
        assertEquals(141, resolved.audioFor(h264, "es-US.10").itag());
        assertEquals(251, resolved.audioFor(vp9, null).itag());
        // The Spanish voice has no Opus stream, so its VP9 video cannot be saved with it.
        assertNull(resolved.audioFor(vp9, "es-US.10"));
        assertEquals(List.of(h264), resolved.videosWithAudio("es-US.10"));
        assertEquals(List.of(h264, vp9), resolved.videosWithAudio(null));

        assertEquals(List.of(251, 140), resolved.audioOnly(null).stream().map(OfflineFormats.Stream::itag).toList());
        assertEquals(List.of(141), resolved.audioOnly("es-US.10").stream().map(OfflineFormats.Stream::itag).toList());
    }

    @Test
    public void loudnessNormalizedCopiesAreNotTakenForATrack() {
        PlayerResponse response = multiLanguage().toBuilder().setStreamingData(StreamingData.newBuilder()
                .addAllAdaptiveFormats(multiLanguage().getStreamingData().getAdaptiveFormatsList())
                .addAdaptiveFormats(audio(142, AAC, 256_000, "es-US.10", "Spanish", false, DUBBED + "&drc=1")))
                .build();

        OfflineFormats.Resolved resolved = parse(response);
        assertNotNull(resolved);
        assertEquals(141, resolved.audioOnly("es-US.10").get(0).itag());
    }

    @Test
    public void aVideoInOneLanguageHasNothingToChooseFrom() {
        PlayerResponse single = PlayerResponse.newBuilder().setVideoDetails(details()).setStreamingData(
                StreamingData.newBuilder()
                        .addAdaptiveFormats(video(137, H264, "1080p"))
                        .addAdaptiveFormats(audio(140, AAC, 128_000, "en-US.4", "English", true, ORIGINAL))).build();

        OfflineFormats.Resolved resolved = parse(single);
        assertNotNull(resolved);
        assertTrue(resolved.audioTracks().isEmpty());
        assertEquals(140, resolved.audio().itag());
    }

    @Test
    public void anotherClientIsOnlyUsedWhenItHasTheChosenLanguage() {
        OfflineFormats.Resolved resolved = parse(multiLanguage());
        assertNotNull(resolved);
        OfflineFormats.Stream aac = resolved.audioOnly("es-US.10").get(0);

        assertEquals(aac.itag(), resolved.find(aac.key(), "es-US.10").itag());
        assertNull(resolved.find("audio/Opus", "es-US.10"));
        assertEquals(251, resolved.find("audio/Opus", null).itag());
    }

    private static OfflineFormats.Resolved parse(PlayerResponse response) {
        return OfflineFormats.parse(VIDEO_ID, 0, null, response, false);
    }

    private static PlayerResponse multiLanguage() {
        return PlayerResponse.newBuilder().setVideoDetails(details()).setStreamingData(StreamingData.newBuilder()
                .addAdaptiveFormats(video(137, H264, "1080p"))
                .addAdaptiveFormats(video(248, VP9, "1080p"))
                .addAdaptiveFormats(audio(140, AAC, 128_000, "en-US.4", "English (United States) original", true,
                        ORIGINAL))
                .addAdaptiveFormats(audio(251, OPUS, 130_000, "en-US.4", "English (United States) original", true,
                        ORIGINAL))
                .addAdaptiveFormats(audio(141, AAC, 128_000, "es-US.10", "Spanish (United States)", false, DUBBED)))
                .build();
    }

    private static VideoDetails details() {
        return VideoDetails.newBuilder().setVideoId(VIDEO_ID).setTitle("Multi-language video").setLengthSeconds(60)
                .setOwnerChannelName("Channel").build();
    }

    private static Format video(int itag, String mimeType, String qualityLabel) {
        return Format.newBuilder().setItag(itag).setUrl("https://example.com/video?itag=" + itag)
                .setMimeType(mimeType).setBitrate(4_000_000).setWidth(1920).setHeight(1080).setFps(30)
                .setQualityLabel(qualityLabel).setContentLength(10_000_000L).setLastModified(1L).build();
    }

    private static Format audio(int itag, String mimeType, int bitrate, String trackId, String name,
                                boolean isDefault, String parameters) {
        return Format.newBuilder().setItag(itag).setUrl("https://example.com/audio?itag=" + itag + parameters)
                .setMimeType(mimeType).setBitrate(bitrate).setContentLength(1_000_000L).setLastModified(1L)
                .setAudioTrack(DownloadAudioTrack.newBuilder().setId(trackId).setDisplayName(name)
                        .setAudioIsDefault(isDefault)).build();
    }
}
