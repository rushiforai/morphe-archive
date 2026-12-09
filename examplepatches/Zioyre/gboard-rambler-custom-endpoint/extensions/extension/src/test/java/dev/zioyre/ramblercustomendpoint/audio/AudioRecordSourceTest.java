package dev.zioyre.ramblercustomendpoint.audio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.media.AudioRecord;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** {@link AudioRecordSource} glitch handling against a scripted fake recorder. */
public class AudioRecordSourceTest {
    /** Returns scripted read results; positive values fill that many bytes. */
    static final class ScriptedRecorder implements AudioRecordSource.Recorder {
        final Deque<Integer> script;
        final int whenEmpty;
        volatile boolean stopped;
        volatile boolean released;
        final List<String> log;

        ScriptedRecorder(List<String> log, int whenEmpty, Integer... results) {
            this.log = log;
            this.whenEmpty = whenEmpty;
            this.script = new ArrayDeque<>(Arrays.asList(results));
        }

        @Override
        public synchronized int read(byte[] buffer, int offset, int length) {
            Integer next = script.poll();
            int n = next == null ? whenEmpty : next;
            if (n > 0) {
                n = Math.min(n, length);
                Arrays.fill(buffer, offset, offset + n, (byte) 1);
            }
            return n;
        }

        @Override
        public void stop() {
            stopped = true;
            log.add("stop");
        }

        @Override
        public void release() {
            released = true;
            log.add("release");
        }
    }

    private static AudioRecordSource source(List<AudioRecordSource.Recorder> recorders,
            long zeroTimeoutMs) {
        Deque<AudioRecordSource.Recorder> queue = new ArrayDeque<>(recorders);
        return new AudioRecordSource(() -> {
            AudioRecordSource.Recorder r = queue.poll();
            if (r == null) {
                throw new IOException("no more recorders");
            }
            return r;
        }, zeroTimeoutMs, 1);
    }

    @Test
    public void transientZeroReadsAreNotEndOfStream() throws Exception {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        ScriptedRecorder r = new ScriptedRecorder(log, 0, 0, 0, 0, 1000, 0, 1560);
        AudioRecordSource src = source(Collections.singletonList(r), 2000);
        src.start();
        byte[] frame = new byte[AudioStreamer.FRAME_BYTES];
        assertEquals("a partial read is delivered as-is", 1000, src.read(frame));
        assertEquals(1560, src.read(frame));
    }

    @Test
    public void onlyAboutTwoSecondsOfZeroReadsEndTheStreamCleanly() throws Exception {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        ScriptedRecorder r = new ScriptedRecorder(log, 0);
        AudioRecordSource src = source(Collections.singletonList(r), 150);
        src.start();
        long t0 = System.nanoTime();
        assertEquals(-1, src.read(new byte[AudioStreamer.FRAME_BYTES]));
        long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - t0);
        assertTrue("waited " + ms + " ms", ms >= 140);
        assertEquals(2000, AudioRecordSource.DEFAULT_ZERO_READ_TIMEOUT_MS);
    }

    @Test
    public void deadObjectReopensTheRecorderOnceAndContinues() throws Exception {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        ScriptedRecorder dead = new ScriptedRecorder(log, AudioRecord.ERROR_DEAD_OBJECT);
        ScriptedRecorder fresh = new ScriptedRecorder(log, AudioStreamer.FRAME_BYTES);
        AudioRecordSource src = source(Arrays.asList(dead, fresh), 2000);
        src.start();
        assertEquals(AudioStreamer.FRAME_BYTES, src.read(new byte[AudioStreamer.FRAME_BYTES]));
        assertTrue("dead recorder released", dead.released);
        assertFalse(fresh.released);
        src.stop();
        assertTrue(fresh.stopped);
        assertTrue(fresh.released);
    }

    @Test
    public void secondDeadObjectAndOtherNegativeCodesAreErrorsNotEof() throws Exception {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        ScriptedRecorder dead1 = new ScriptedRecorder(log, AudioRecord.ERROR_DEAD_OBJECT);
        ScriptedRecorder dead2 = new ScriptedRecorder(log, AudioRecord.ERROR_DEAD_OBJECT);
        AudioRecordSource src = source(Arrays.asList(dead1, dead2), 2000);
        src.start();
        try {
            src.read(new byte[AudioStreamer.FRAME_BYTES]);
            fail("expected IOException");
        } catch (IOException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("dead object"));
        }

        ScriptedRecorder broken = new ScriptedRecorder(log, AudioRecord.ERROR_INVALID_OPERATION);
        AudioRecordSource src2 = source(Collections.singletonList(broken), 2000);
        src2.start();
        try {
            src2.read(new byte[AudioStreamer.FRAME_BYTES]);
            fail("expected IOException");
        } catch (IOException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("read failed"));
        }
    }

    @Test
    public void stopNeverReleasesWhileTheAudioThreadIsInsideRead() throws Exception {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch inRead = new CountDownLatch(1);
        CountDownLatch unblock = new CountDownLatch(1);
        AtomicLong readReturnedAt = new AtomicLong();
        AtomicLong releasedAt = new AtomicLong();
        AudioRecordSource.Recorder blocking = new AudioRecordSource.Recorder() {
            @Override
            public int read(byte[] buffer, int offset, int length) {
                inRead.countDown();
                try {
                    unblock.await(2, TimeUnit.SECONDS);
                    Thread.sleep(100); // still inside native read after stop() was called
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                readReturnedAt.set(System.nanoTime());
                return AudioRecord.ERROR_INVALID_OPERATION; // what a stopped recorder returns
            }

            @Override
            public void stop() {
                log.add("stop");
                unblock.countDown();
            }

            @Override
            public void release() {
                releasedAt.set(System.nanoTime());
                log.add("release");
            }
        };
        AudioRecordSource src = source(Collections.singletonList(blocking), 2000);
        src.start();
        int[] result = {0};
        Thread reader = new Thread(() -> {
            try {
                result[0] = src.read(new byte[AudioStreamer.FRAME_BYTES]);
            } catch (IOException e) {
                result[0] = -99;
            }
        });
        reader.start();
        assertTrue(inRead.await(2, TimeUnit.SECONDS));
        src.stop();
        reader.join(2000);
        assertEquals("a stop-induced error is a clean end of stream", -1, result[0]);
        assertEquals(Arrays.asList("stop", "release"), log);
        assertTrue("released only after read() returned", releasedAt.get() >= readReturnedAt.get());
        assertEquals(-1, src.read(new byte[10]));
    }
}
