package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import dev.zioyre.ramblercustomendpoint.audio.AudioStreamer;
import dev.zioyre.ramblercustomendpoint.audio.LevelMeter;
import dev.zioyre.ramblercustomendpoint.audio.SilenceDetector;
import dev.zioyre.ramblercustomendpoint.testing.FakePcmSource;
import dev.zioyre.ramblercustomendpoint.text.AppendSpacing;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class AudioAndTextTest {
    @Test
    public void levelMeterMapsRmsToZeroToHundred() {
        byte[] silent = new byte[AudioStreamer.FRAME_BYTES];
        assertEquals(0, LevelMeter.level(silent, 0, silent.length));
        byte[] loud = new byte[AudioStreamer.FRAME_BYTES];
        FakePcmSource.fill(loud, 32767, 0);
        int loudLevel = LevelMeter.level(loud, 0, loud.length);
        assertTrue("full-scale sine ≈ −3 dBFS → ~95", loudLevel >= 90 && loudLevel <= 100);
        byte[] speech = new byte[AudioStreamer.FRAME_BYTES];
        FakePcmSource.fill(speech, 12000, 0);
        byte[] quiet = new byte[AudioStreamer.FRAME_BYTES];
        FakePcmSource.fill(quiet, 20, 0);
        int s = LevelMeter.level(speech, 0, speech.length);
        int q = LevelMeter.level(quiet, 0, quiet.length);
        assertTrue(s >= SilenceDetector.DEFAULT_SPEECH_LEVEL);
        assertTrue(q < SilenceDetector.DEFAULT_SPEECH_LEVEL);
        assertEquals(1280, AudioStreamer.FRAME_SAMPLES);
        assertEquals(2560, AudioStreamer.FRAME_BYTES);
    }

    @Test
    public void silenceDetectorFiresOnceAfterTimeoutFollowingSpeech() {
        SilenceDetector d = new SilenceDetector(2000);
        for (int i = 0; i < 10; i++) {
            assertFalse(d.update(70, 80));
        }
        assertTrue(d.heardSpeech());
        int fired = -1;
        for (int i = 0; i < 40; i++) {
            if (d.update(5, 80)) {
                fired = i;
                assertFalse("fires only once", d.update(5, 80));
                break;
            }
        }
        assertEquals("2000 ms / 80 ms = 25 frames", 24, fired);
    }

    @Test
    public void speechResetsTheSilenceClock() {
        SilenceDetector d = new SilenceDetector(2000);
        d.update(70, 80);
        for (int i = 0; i < 20; i++) {
            assertFalse(d.update(5, 80));
        }
        d.update(80, 80); // user resumes speaking
        for (int i = 0; i < 24; i++) {
            assertFalse(d.update(5, 80));
        }
        assertTrue(d.update(5, 80));
    }

    @Test
    public void noSpeechAtAllStopsAfterNoSpeechTimeoutAndOffNeverFires() {
        SilenceDetector d = new SilenceDetector(2000);
        int frames = 0;
        while (!d.update(3, 80)) {
            frames++;
            assertTrue(frames < 1000);
        }
        assertEquals(SilenceDetector.MIN_NO_SPEECH_TIMEOUT_MS / 80, frames + 1);
        SilenceDetector off = new SilenceDetector(0);
        for (int i = 0; i < 10000; i++) {
            assertFalse(off.update(0, 80));
        }
    }

    @Test
    public void audioStreamerDeliversFixedFramesAndStopsCleanly() throws Exception {
        FakePcmSource src = new FakePcmSource(3, 2, false, 0);
        List<Integer> sizes = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch ended = new CountDownLatch(1);
        Throwable[] err = {new Throwable("unset")};
        AudioStreamer s = new AudioStreamer(src, new AudioStreamer.Sink() {
            @Override
            public void onFrame(byte[] frame, int level) {
                sizes.add(frame.length);
            }

            @Override
            public void onAudioEnded(Throwable error) {
                err[0] = error;
                ended.countDown();
            }
        });
        s.start();
        assertTrue(ended.await(3, TimeUnit.SECONDS));
        assertEquals(5, sizes.size());
        for (int size : sizes) {
            assertEquals(2560, size);
        }
        assertEquals(null, err[0]);
        assertFalse(s.isRunning());
        s.stop(); // idempotent
    }

    @Test
    public void appendSpacingHandlesWordsPunctuationAndCjk() {
        assertEquals(" world", AppendSpacing.adjust("hello", "", "world"));
        assertEquals("world", AppendSpacing.adjust("hello ", "", "world"));
        assertEquals("world", AppendSpacing.adjust("", "", "world"));
        assertEquals("world", AppendSpacing.adjust(null, null, "world"));
        assertEquals(", and more", AppendSpacing.adjust("hello", "", ", and more"));
        assertEquals("quote", AppendSpacing.adjust("\"", "", "quote"));
        assertEquals("quote", AppendSpacing.adjust("(", "", "quote"));
        assertEquals(" middle ", AppendSpacing.adjust("start", "end", "middle"));
        assertEquals(" middle", AppendSpacing.adjust("start", ".", "middle"));
        assertEquals("middle ", AppendSpacing.adjust("", "end", "middle"));
        assertEquals("世界", AppendSpacing.adjust("你好", "", "世界"));
        assertEquals("", AppendSpacing.adjust("x", "y", ""));
    }
}
