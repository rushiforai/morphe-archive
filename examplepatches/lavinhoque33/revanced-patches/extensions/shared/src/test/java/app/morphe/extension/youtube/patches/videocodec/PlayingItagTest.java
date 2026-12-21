/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.videocodec;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PlayingItagTest {

    @Test
    public void aReportWithoutVideoFormatKeepsTheKnownItag() {
        PlayingItag playing = new PlayingItag();

        assertTrue(playing.onReported(244));
        assertFalse(playing.onReported(0));

        assertEquals(244, playing.get());
    }

    @Test
    public void theLatestReportedItagWins() {
        PlayingItag playing = new PlayingItag();

        playing.onReported(244);
        playing.onReported(303);
        playing.onReported(0);

        assertEquals(303, playing.get());
    }

    @Test
    public void anotherVideoStartsWithoutAnItag() {
        PlayingItag playing = new PlayingItag();
        playing.onReported(244);

        playing.reset();

        assertEquals(0, playing.get());
        // Still nothing after a report without a video format.
        playing.onReported(0);
        assertEquals(0, playing.get());
        playing.onReported(247);
        assertEquals(247, playing.get());
    }

    @Test
    public void unknownIsNotACodecForTheWatchdog() {
        // Mirrors VideoCodecPatch: only a report with a video format reaches the watchdog.
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        watchdog.request("video", VideoCodec.AVC);
        int generation = watchdog.start("video");
        PlayingItag playing = new PlayingItag();

        if (playing.onReported(0)) {
            watchdog.onPlayingCodec(VideoCodec.VP9);
        }
        assertEquals(0, playing.get());
        // The later report of the chosen codec still counts.
        if (playing.onReported(299)) {
            watchdog.onPlayingCodec(VideoCodecs.classify(null, playing.get()));
        }

        assertFalse(watchdog.expire(generation, "video"));
    }
}
