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
    public void quieterSpeechAfterLoudFirstSentenceDoesNotAutoStop() {
        // Regression: a fixed −37 dBFS speech level treated quieter follow-on speech (common on
        // VOICE_RECOGNITION mics without AGC) as silence, so dictation stopped after one sentence.
        SilenceDetector d = new SilenceDetector(3000);
        for (int i = 0; i < 20; i++) {
            assertFalse(d.update(i % 4 == 3 ? 10 : 55, 80)); // loud sentence with word gaps
        }
        for (int i = 0; i < 10; i++) {
            assertFalse(d.update(8, 80)); // pause at the full stop
        }
        for (int i = 0; i < 150; i++) { // 12 s of quiet speech (≈ −45 dBFS) with brief dips
            assertFalse("quiet speech at frame " + i, d.update(i % 5 == 4 ? 12 : 30, 80));
        }
        int frames = 0;
        while (!d.update(8, 80)) {
            frames++;
            assertTrue(frames < 100);
        }
        assertEquals("still stops 3 s after the speaker finishes", 3000 / 80, frames + 1);
    }

    @Test
    public void steadyBackgroundNoiseIsNotSpeech() {
        SilenceDetector d = new SilenceDetector(2000);
        for (int i = 0; i < 10; i++) {
            d.update(70, 80);
        }
        int frames = 0;
        while (!d.update(30, 80)) { // fan noise at −42 dBFS, never quiet
            frames++;
            assertTrue("noise kept the session alive", frames < 200);
        }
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

    @Test
    public void continuousSpeechLongerThanTheOldFloorWindowThenQuieterSpeechDoesNotAutoStop() {
        // Regression: with a 3 s floor window, 3 s of continuous speech pushed the lead-in silence
        // out of the window, the floor became the quietest *speech* frame, and quieter follow-on
        // speech was treated as silence.
        SilenceDetector d = new SilenceDetector(3000);
        for (int i = 0; i < 4; i++) {
            assertFalse(d.update(8, 80)); // 320 ms lead-in after the tap
        }
        for (int i = 0; i < 63; i++) { // 5 s of loud speech whose word gaps stay at 42
            assertFalse(d.update(i % 4 == 3 ? 42 : 58, 80));
        }
        for (int i = 0; i < 63; i++) { // 5 s of quieter speech
            assertFalse("quiet speech at frame " + i, d.update(i % 5 == 4 ? 24 : 30, 80));
        }
        int frames = 0;
        while (!d.update(8, 80)) {
            frames++;
            assertTrue(frames < 100);
        }
        assertEquals("still stops ≈3 s (38 × 80 ms) after the speaker finishes", 38, frames + 1);
    }

    @Test
    public void speechFromTheVeryFirstFrameIsDetected() {
        SilenceDetector d = new SilenceDetector(2000);
        for (int i = 0; i < 15; i++) {
            assertFalse(d.update(30, 80)); // quiet speaker, no lead-in silence at all
        }
        assertTrue("seeded floor detects speech from frame 0", d.heardSpeech());
        int frames = 0;
        while (!d.update(5, 80)) {
            frames++;
            assertTrue(frames < 100);
        }
        assertEquals("stops 2 s after speech, not after the 8 s no-speech timeout",
                2000 / 80, frames + 1);
    }

    @Test
    public void loudSteadyNoiseRaisesTheCapSoPausesAreStillDetected() {
        // A genuinely noisy room (noise at ≈ −33 dBFS, above the default speech level) used to
        // count as speech forever, so silence auto-stop never fired.
        SilenceDetector d = new SilenceDetector(2000);
        for (int i = 0; i < 12; i++) {
            assertFalse(d.update(75, 80)); // speech over the noise
        }
        int frames = 0;
        while (!d.update(45, 80)) {
            frames++;
            assertTrue("noise kept the session alive", frames < 300);
        }
        assertTrue(d.lastThreshold() > 45);
        // Speech clearly above the noisy floor still counts.
        SilenceDetector d2 = new SilenceDetector(2000);
        for (int i = 0; i < 160; i++) {
            d2.update(45, 80);
        }
        assertTrue(d2.lastThreshold() > SilenceDetector.DEFAULT_SPEECH_LEVEL);
        assertFalse(d2.update(70, 80));
        assertTrue(d2.heardSpeech());
    }

    @Test
    public void thresholdNeverDropsBelowTheMinimumSpeechLevel() {
        SilenceDetector d = new SilenceDetector(2000);
        for (int i = 0; i < 200; i++) {
            d.update(0, 80);
            assertTrue(d.lastThreshold() >= SilenceDetector.MIN_SPEECH_LEVEL);
        }
    }

    @Test
    public void levelMeterRemovesDcOffset() {
        byte[] dc = new byte[AudioStreamer.FRAME_BYTES];
        byte[] sine = new byte[AudioStreamer.FRAME_BYTES];
        FakePcmSource.fill(sine, 20, 0); // near-silence
        for (int i = 0; i < dc.length / 2; i++) {
            int s = 8000 + ((sine[2 * i + 1] << 8) | (sine[2 * i] & 0xFF)); // + large DC bias
            dc[2 * i] = (byte) (s & 0xFF);
            dc[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
        int biased = LevelMeter.level(dc, 0, dc.length);
        int clean = LevelMeter.level(sine, 0, sine.length);
        assertEquals("a DC offset does not pin the level high", clean, biased, 1);
        assertTrue(biased < SilenceDetector.MIN_SPEECH_LEVEL);
    }
}
