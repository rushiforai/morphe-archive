/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.*;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.io.File;
import java.io.FileDescriptor;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The times a streamed video's samples get in the saved MP4, read back from what the muxer was given. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {StreamMuxTest.TimedExtractor.class, StreamMuxTest.TimedMuxer.class})
public class StreamMuxTest {
    private static final File PICTURE = new File("stream.video"), SOUND = new File("stream.audio");

    @Before public void setUp() {
        TimedExtractor.FILES.clear();
        TimedMuxer.WRITTEN.clear();
    }

    @Test public void aStreamWhoseClockRestartsPlaysOnInOrder() throws Exception {
        // Three sources end to end: the clock goes back to its start, then jumps a minute on.
        TimedExtractor.FILES.put(PICTURE.getPath(), new long[]{5_000_000, 5_033_000, 5_066_000, 5_099_000,
                0, 33_000, 66_000, 70_000_000, 70_033_000});
        TimedExtractor.FILES.put(SOUND.getPath(), new long[]{5_000_000, 5_023_000, 5_046_000, 5_069_000, 5_092_000,
                0, 23_000, 46_000, 69_000, 70_000_000, 70_023_000});
        StreamMux.join(PICTURE, SOUND, new FileDescriptor());

        List<Long> picture = times(0), sound = times(1);
        assertEquals(9, picture.size());
        assertEquals(11, sound.size());
        for (List<Long> track : Arrays.asList(picture, sound)) {
            for (int at = 1; at < track.size(); at++) {
                long step = track.get(at) - track.get(at - 1);
                assertTrue("a time went backward: " + track, step > 0);
                assertTrue("a gap was left: " + track, step <= 10_000_000);
            }
        }
        // The first source keeps its own times, and each later one starts its picture and sound together.
        assertEquals(Arrays.asList(5_000_000L, 5_033_000L, 5_066_000L, 5_099_000L), picture.subList(0, 4));
        assertTrue(Math.abs(picture.get(4) - sound.get(5)) < 50_000);
        assertTrue(Math.abs(picture.get(7) - sound.get(9)) < 50_000);
    }

    @Test public void anOrdinaryStreamKeepsEveryTimeItHas() throws Exception {
        // Frames stored in decode order step back a little, a still picture leaves a long gap, and
        // sound can start just before zero, which the file writes as zero.
        TimedExtractor.FILES.put(PICTURE.getPath(), new long[]{0, 100_000, 33_000, 66_000, 1_066_000, 9_000_000});
        TimedExtractor.FILES.put(SOUND.getPath(), new long[]{-21_000, 2_000, 25_000, 90_000, 9_000_001});
        StreamMux.join(PICTURE, SOUND, new FileDescriptor());
        // Track and time of each sample, in the order they were written.
        assertEquals(Arrays.asList("1@0", "0@0", "1@2000", "1@25000", "1@90000", "0@100000", "0@33000", "0@66000",
                "0@1066000", "0@9000000", "1@9000001"), TimedMuxer.WRITTEN);
    }

    private static List<Long> times(int track) {
        List<Long> times = new ArrayList<>();
        for (String sample : TimedMuxer.WRITTEN) {
            if (sample.startsWith(track + "@")) times.add(Long.parseLong(sample.substring(2)));
        }
        return times;
    }

    /** Reads a file of one track whose samples have the times a test gives it, one byte each. */
    @Implements(MediaExtractor.class)
    public static final class TimedExtractor {
        static final Map<String, long[]> FILES = new HashMap<>();
        private long[] times = new long[0];
        private boolean picture;
        private int at;

        @Implementation protected void setDataSource(String path) {
            times = FILES.get(path);
            picture = path.equals(PICTURE.getPath());
        }

        @Implementation protected int getTrackCount() {
            return 1;
        }

        @Implementation protected MediaFormat getTrackFormat(int index) {
            return picture ? MediaFormat.createVideoFormat("video/avc", 720, 1280)
                    : MediaFormat.createAudioFormat("audio/mp4a-latm", 44100, 2);
        }

        @Implementation protected void selectTrack(int index) {}

        @Implementation protected int getSampleTrackIndex() {
            return at < times.length ? 0 : -1;
        }

        @Implementation protected long getSampleTime() {
            return at < times.length ? times[at] : -1;
        }

        @Implementation protected long getSampleSize() {
            return at < times.length ? 1 : -1;
        }

        @Implementation protected int getSampleFlags() {
            return 0;
        }

        @Implementation protected int readSampleData(ByteBuffer into, int offset) {
            return at < times.length ? 1 : -1;
        }

        @Implementation protected boolean advance() {
            return ++at < times.length;
        }
    }

    /** Keeps the track and time of every sample it's given. */
    @Implements(MediaMuxer.class)
    public static final class TimedMuxer {
        static final List<String> WRITTEN = new ArrayList<>();
        private int tracks;

        @Implementation protected int addTrack(MediaFormat format) {
            return tracks++;
        }

        @Implementation protected void start() {}

        @Implementation protected void writeSampleData(int track, ByteBuffer from, MediaCodec.BufferInfo info) {
            WRITTEN.add(track + "@" + info.presentationTimeUs);
        }

        @Implementation protected void stop() {}

        @Implementation protected void release() {}
    }
}
