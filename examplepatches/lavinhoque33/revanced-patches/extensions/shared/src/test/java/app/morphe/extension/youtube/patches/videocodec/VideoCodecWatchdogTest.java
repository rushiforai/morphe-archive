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

public class VideoCodecWatchdogTest {

    private static final String VIDEO = "aqz-KE-bpKQ";

    private static int startWatching(VideoCodecWatchdog watchdog, VideoCodec codec) {
        watchdog.request(VIDEO, codec);
        return watchdog.start(VIDEO);
    }

    @Test
    public void aCodecThatNeverPlaysIsGivenUpOnce() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int generation = startWatching(watchdog, VideoCodec.AV1);

        // No video format: nothing reports a codec before the time is up.
        assertTrue(watchdog.expire(generation, VIDEO));
        // The reload without the choice must not start another round.
        assertFalse(watchdog.expire(generation, VIDEO));
        assertEquals(0, watchdog.start(VIDEO));
    }

    @Test
    public void aCodecThatPlaysIsLeftAlone() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int generation = startWatching(watchdog, VideoCodec.AVC);

        watchdog.onPlayingCodec(VideoCodec.AVC);

        assertFalse(watchdog.expire(generation, VIDEO));
    }

    @Test
    public void anotherCodecPlayingDoesNotCountAsTheChosenOne() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int generation = startWatching(watchdog, VideoCodec.AVC);

        watchdog.onPlayingCodec(VideoCodec.VP9);
        watchdog.onPlayingCodec(null);

        assertTrue(watchdog.expire(generation, VIDEO));
    }

    @Test
    public void theWatchStartsOnlyOnceForARequest() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int generation = startWatching(watchdog, VideoCodec.AVC);
        watchdog.onPlayingCodec(VideoCodec.AVC);

        // The formats of the same video are filtered again, which must not wait for another format event.
        assertEquals(0, watchdog.start(VIDEO));
        assertFalse(watchdog.expire(generation, VIDEO));
    }

    @Test
    public void formatsOfAnotherVideoDoNotStartTheWatch() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        watchdog.request(VIDEO, VideoCodec.AV1);

        assertEquals(0, watchdog.start("O6HFJWPzeW0"));
    }

    @Test
    public void aChoiceThatWasCancelledOrReplacedDoesNotFireTheOldTimer() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int first = startWatching(watchdog, VideoCodec.AV1);
        watchdog.cancel();
        assertFalse(watchdog.expire(first, VIDEO));

        int second = startWatching(watchdog, VideoCodec.AV1);
        int third = startWatching(watchdog, VideoCodec.AVC);
        assertFalse(watchdog.expire(second, VIDEO));
        assertTrue(watchdog.expire(third, VIDEO));
    }

    @Test
    public void aVideoThatIsNotOpenAnymoreIsNotReloaded() {
        VideoCodecWatchdog watchdog = new VideoCodecWatchdog();
        int generation = startWatching(watchdog, VideoCodec.AV1);

        assertFalse(watchdog.expire(generation, "O6HFJWPzeW0"));
    }
}
