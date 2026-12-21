/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.video;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.List;
import java.util.function.Predicate;

import app.morphe.extension.youtube.patches.videocodec.VideoCodec;

public class AvailableVideoResolutionsTest {
    private static final String AVC = "video/mp4; codecs=\"avc1.640028\"";
    private static final String VP9 = "video/webm; codecs=\"vp9\"";
    private static final String AV1 = "video/mp4; codecs=\"av01.0.08M.08\"";
    private static final String AUDIO = "audio/mp4; codecs=\"mp4a.40.2\"";

    private record Stream(String mimeType, String label, int width, int height) {}

    private static int[] collect(List<Stream> streams, Predicate<VideoCodec> selectable) {
        return AvailableVideoResolutions.collect(streams, Stream::mimeType, Stream::label, Stream::width,
                Stream::height, selectable);
    }

    @Test
    public void labelNamesTheQuality() {
        assertEquals(1080, AvailableVideoResolutions.resolutionOf("1080p60", 1920, 1080));
        assertEquals(2160, AvailableVideoResolutions.resolutionOf("2160p HDR", 3840, 1608));
        assertEquals(1080, AvailableVideoResolutions.resolutionOf("1080p Premium", 1920, 1080));
    }

    @Test
    public void sizeNamesTheQualityWithoutALabel() {
        assertEquals(1080, AvailableVideoResolutions.resolutionOf(null, 1920, 1080));
        assertEquals(1080, AvailableVideoResolutions.resolutionOf("", 1920, 1088));
        assertEquals(1440, AvailableVideoResolutions.resolutionOf(null, 2560, 1440));
        // A tall video is named by its short side, a wide one by what its height needs.
        assertEquals(1080, AvailableVideoResolutions.resolutionOf(null, 1080, 1920));
        assertEquals(2160, AvailableVideoResolutions.resolutionOf(null, 3840, 1608));
        assertEquals(720, AvailableVideoResolutions.resolutionOf(null, 1280, 536));
        assertEquals(480, AvailableVideoResolutions.resolutionOf(null, 0, 480));
        assertEquals(-1, AvailableVideoResolutions.resolutionOf(null, 0, 0));
    }

    @Test
    public void collectsTheQualitiesOfTheVideoStreamsLargestFirst() {
        int[] resolutions = collect(List.of(
                new Stream(AUDIO, null, 0, 0),
                new Stream(AVC, "360p", 640, 360),
                new Stream(AVC, "1080p", 1920, 1080),
                new Stream(VP9, "1080p", 1920, 1080),
                new Stream(VP9, "720p60", 1280, 720)), codec -> true);

        assertArrayEquals(new int[]{1080, 720, 360}, resolutions);
    }

    @Test
    public void leavesOutTheCodecsThePlayerDoesNotUse() {
        List<Stream> streams = List.of(
                new Stream(AVC, "1080p", 1920, 1080),
                new Stream(VP9, "1440p", 2560, 1440),
                new Stream(AV1, "2160p", 3840, 2160));

        assertArrayEquals(new int[]{2160, 1440, 1080}, collect(streams, codec -> true));
        assertArrayEquals(new int[]{1440, 1080}, collect(streams, codec -> codec != VideoCodec.AV1));
        assertArrayEquals(new int[]{1080}, collect(streams, codec -> codec == VideoCodec.AVC));
        assertArrayEquals(new int[0], collect(streams, codec -> false));
    }

    @Test
    public void fitsTheDefaultQualityToWhatTheVideoOffers() {
        int[] offered = {1080, 720, 480, 360};

        assertEquals(1080, AvailableVideoResolutions.fit(offered, 1440));
        assertEquals(1080, AvailableVideoResolutions.fit(offered, 1080));
        assertEquals(720, AvailableVideoResolutions.fit(offered, 900));
        assertEquals(360, AvailableVideoResolutions.fit(offered, 360));
        // Everything is above it: the player uses the lowest quality.
        assertEquals(240, AvailableVideoResolutions.fit(offered, 240));
    }

    @Test
    public void remembersTheLastVideosAndForgetsAVideoWithoutPlayableStreams() {
        AvailableVideoResolutions.remember("resolutionsKept", new int[]{720});
        assertArrayEquals(new int[]{720}, AvailableVideoResolutions.get("resolutionsKept"));

        AvailableVideoResolutions.remember("resolutionsKept", new int[0]);
        assertNull(AvailableVideoResolutions.get("resolutionsKept"));

        for (int i = 0; i < 20; i++) {
            AvailableVideoResolutions.remember("resolutionsFlood" + i, new int[]{480});
        }
        assertNull(AvailableVideoResolutions.get("resolutionsFlood0"));
        assertArrayEquals(new int[]{480}, AvailableVideoResolutions.get("resolutionsFlood19"));
    }
}
