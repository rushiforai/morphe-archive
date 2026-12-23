/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.media.MediaCodec;
import android.media.MediaFormat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** A filmed call's file: its picture and sound in one, and what the phone's encoder is asked for. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class CallVideoFileTest {
    /** Samples at the given times, each one byte long: its place in the file. */
    private static CallVideoFile.Samples samples(long... times) {
        return new CallVideoFile.Samples() {
            private int next;

            @Override public long at() {
                return next < times.length ? times[next] : -1;
            }

            @Override public void read(ByteBuffer into, MediaCodec.BufferInfo info) {
                into.clear();
                into.put((byte) next).flip();
                info.set(0, 1, times[next], next == 0 ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0);
            }

            @Override public void next() {
                next++;
            }
        };
    }

    private static List<String> interleaved(CallVideoFile.Samples pictures, CallVideoFile.Samples sounds) throws IOException {
        List<String> written = new ArrayList<>();
        CallVideoFile.interleave(pictures, sounds, new CallVideoFile.Out() {
            private void write(String track, ByteBuffer sample, MediaCodec.BufferInfo info) {
                assertEquals(info.size, sample.remaining());
                written.add(track + " " + info.presentationTimeUs + (info.size == 0 ? " end" : " #" + sample.get(0)));
                assertEquals(info.size == 0, info.flags == MediaCodec.BUFFER_FLAG_END_OF_STREAM);
            }

            @Override public void picture(ByteBuffer sample, MediaCodec.BufferInfo info) {
                write("picture", sample, info);
            }

            @Override public void sound(ByteBuffer sample, MediaCodec.BufferInfo info) {
                write("sound", sample, info);
            }
        });
        return written;
    }

    @Test public void pictureAndSoundAreWrittenInTheOrderOfTheirTimes() throws IOException {
        assertEquals(Arrays.asList("picture 0 #0", "sound 0 #0", "picture 15 #1", "sound 20 #1", "picture 30 #2", "picture 40 #3", "sound 40 #2",
                "sound 60 #3", "picture 60 end"), interleaved(samples(0, 15, 30, 40), samples(0, 20, 40, 60)));
    }

    @Test public void theFilmEndsWithItsSound() throws IOException {
        // Pictures seen while the call was already quiet have no sound to go with, and the last one before that stays up.
        assertEquals(Arrays.asList("picture 0 #0", "sound 0 #0", "sound 20 #1", "picture 20 end"), interleaved(samples(0, 25, 50), samples(0, 20)));
    }

    @Test public void theEncoderGetsTheVideosOwnSizeOrTheBiggestItTakes() throws IOException {
        assertArrayEquals(new int[]{1280, 720}, CallVideoEncoder.fit(1280, 720, 2, 2, (w, h) -> true));
        assertArrayEquals("odd sides lose a pixel", new int[]{638, 358}, CallVideoEncoder.fit(639, 359, 2, 2, (w, h) -> true));
        assertArrayEquals("on the encoder's grid", new int[]{352, 640}, CallVideoEncoder.fit(360, 640, 16, 16, (w, h) -> true));
        int[] smaller = CallVideoEncoder.fit(2560, 1440, 2, 2, (w, h) -> w <= 1920 && h <= 1088);
        assertArrayEquals(new int[]{1920, 1080}, smaller);
        try {
            CallVideoEncoder.fit(1280, 720, 2, 2, (w, h) -> false);
            fail("nothing fits");
        } catch (IOException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("1280 by 720"));
        }
    }

    @Test public void theEncoderIsAskedForThirtyPicturesASecondInTheOrderTheyreShown() {
        MediaFormat format = CallVideoEncoder.format(1280, 720, CallVideoEncoder.bits(1280, 720));
        assertEquals("video/avc", format.getString(MediaFormat.KEY_MIME));
        assertEquals(30, format.getInteger(MediaFormat.KEY_FRAME_RATE));
        assertEquals(0, format.getInteger(MediaFormat.KEY_MAX_B_FRAMES));
        assertEquals(1_935_360, format.getInteger(MediaFormat.KEY_BIT_RATE));
        assertEquals("never too little to read", 400_000, CallVideoEncoder.bits(320, 180));
        assertEquals("nor more than a call has", 4_000_000, CallVideoEncoder.bits(3840, 2160));
    }
}
