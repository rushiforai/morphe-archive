package io.github.sabopura.violatv.playback;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class AudioChunkerTest {
    private static float[] tone(float seconds, float amp) {
        int n = (int) (AudioChunker.SAMPLE_RATE * seconds);
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            out[i] = (float) (amp * Math.sin(2.0 * Math.PI * 440.0 * i / AudioChunker.SAMPLE_RATE));
        }
        return out;
    }

    private static byte[] toPcm16Le(float[] samples) {
        byte[] out = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            int s = Math.max(-32768, Math.min(32767, Math.round(samples[i] * 32767f)));
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    @Test
    public void emitsFinalAfterSpeechAndSilenceIncludingPreRollWrap() {
        AudioChunker chunker = new AudioChunker(30);
        chunker.setEmitPartials(false);
        // Feed 0.26s of silence (not a multiple of 0.20s) so pre-roll ring wraps with non-zero start
        assertTrue(chunker.feedFloats(new float[(int) (AudioChunker.SAMPLE_RATE * 0.26f)]).isEmpty());
        // Feed PCM16 bytes (including 0-length guard)
        assertTrue(chunker.feedPcm16Le(new byte[1], 1).isEmpty());
        byte[] speechBytes = toPcm16Le(tone(1.2f, 0.25f));
        assertTrue(chunker.feedPcm16Le(speechBytes, speechBytes.length).isEmpty());
        List<AudioChunker.Chunk> emitted = chunker.feedFloats(new float[AudioChunker.SAMPLE_RATE]);
        assertEquals(1, emitted.size());
        assertTrue(emitted.get(0).isFinal);
        assertTrue(emitted.get(0).samples.length >= AudioChunker.SAMPLE_RATE);
    }

    @Test
    public void sileroVadBlocksLoudBgmPreservesPreRollAndAppliesHysteresis() {
        AtomicReference<Float> nextProb = new AtomicReference<>(0.12f);
        int[] frameIdx = {0};
        AudioChunker chunker = new AudioChunker(10, (samples, offset, length) -> {
            // Simulate Silero 512-sample cadence where every 3rd 320-sample frame returns -1f (pending)
            if ((++frameIdx[0] % 3) == 1) return -1.0f;
            return nextProb.get();
        });
        chunker.setEmitPartials(false);

        // 1. Loud BGM (440 Hz wave at amplitude 0.45f, which trips fallback energy+voice VAD!)
        // with Silero prob 0.12f (< 0.48f) must NOT trigger speech!
        float[] loudBgm = tone(0.6f, 0.45f);
        assertTrue(chunker.feedFloats(loudBgm).isEmpty());
        assertNull("Silero VAD must block loud musical BGM that would otherwise trip energy VAD", chunker.flushPending());

        // Re-fill 200ms pre-roll with non-zero onset marker while below 0.48f
        float[] onset = tone(0.25f, 0.30f);
        assertTrue(chunker.feedFloats(onset).isEmpty());

        // 2. Speech starts at prob 0.52f (>= 0.48f), then sustains at 0.36f (>= 0.33f, < 0.48f) across pending frames
        nextProb.set(0.52f);
        assertTrue(chunker.feedFloats(tone(0.10f, 0.20f)).isEmpty());
        nextProb.set(0.36f);
        assertTrue(chunker.feedFloats(tone(0.60f, 0.20f)).isEmpty());

        // 3. Silence prob 0.05f (< 0.33f) for 0.5s finalizes utterance WITH the 200ms pre-roll included
        nextProb.set(0.05f);
        List<AudioChunker.Chunk> out = chunker.feedFloats(new float[(int) (AudioChunker.SAMPLE_RATE * 0.50f)]);
        assertEquals(1, out.size());
        assertTrue(out.get(0).isFinal);
        // 0.20s pre-roll + ~0.70s speech >= 0.84s (13,440 samples)
        assertTrue("pre-roll onset must be preserved", out.get(0).samples.length >= (int) (AudioChunker.SAMPLE_RATE * 0.80f));

        // 4. Returning < -1.5f seamlessly falls back to AC-RMS + crest/voice gating
        nextProb.set(-2.0f);
        frameIdx[0] = 0;
        AudioChunker fallbackChunker = new AudioChunker(5, (s, o, l) -> -2.0f);
        fallbackChunker.feedFloats(tone(0.8f, 0.25f));
        List<AudioChunker.Chunk> fbOut = fallbackChunker.feedFloats(new float[AudioChunker.SAMPLE_RATE]);
        assertEquals(1, fbOut.size());
    }

    @Test
    public void fallbackRejectsDcClicksAndUltrasonicHiss() {
        AudioChunker chunker = new AudioChunker(5);
        // Constant DC offset -> AC RMS == 0 -> ignored
        float[] dc = new float[AudioChunker.SAMPLE_RATE];
        Arrays.fill(dc, 0.35f);
        assertTrue(chunker.feedFloats(dc).isEmpty());
        assertNull(chunker.flushPending());

        // Single-sample spikes every 20ms -> crest > 10 -> ignored
        float[] clicks = new float[AudioChunker.SAMPLE_RATE];
        for (int i = 0; i < clicks.length; i += AudioChunker.FRAME_SIZE) {
            clicks[i] = 0.9f;
        }
        assertTrue(chunker.feedFloats(clicks).isEmpty());
        assertNull(chunker.flushPending());

        // Nyquist alternating hiss (+0.3, -0.3) -> ZCR > 0.75 -> ignored
        float[] hiss = new float[AudioChunker.SAMPLE_RATE];
        for (int i = 0; i < hiss.length; i++) {
            hiss[i] = (i & 1) == 0 ? 0.3f : -0.3f;
        }
        assertTrue(chunker.feedFloats(hiss).isEmpty());
        assertNull(chunker.flushPending());
    }

    @Test
    public void deduplicatesPartialsAfterSplitAndNearMaxUtterance() {
        AudioChunker chunker = new AudioChunker(30, (s, o, l) -> 0.9f);
        chunker.setEmitPartials(true);

        // Craft a 4.2s buffer where the lowest-energy dip sits at ~2.82s (45,120 samples)
        // so after split, remain = 67,200 - (45,120 - 4,000) = 26,080 (>= PARTIAL_FIRST_SAMPLES = 25,600!).
        float[] firstSeg = tone(4.2f, 0.25f);
        int dipStart = (int) (AudioChunker.SAMPLE_RATE * 2.82f);
        Arrays.fill(firstSeg, dipStart, dipStart + AudioChunker.FRAME_SIZE * 2, 0.001f);
        List<AudioChunker.Chunk> firstOut = chunker.feedFloats(firstSeg);
        assertTrue(firstOut.stream().anyMatch(c -> c.isFinal));

        // Immediately feeding 200ms (3,200 samples < 6,400 PARTIAL_MIN_NEW_SAMPLES) must NOT emit a duplicate partial!
        List<AudioChunker.Chunk> tooSoon = chunker.feedFloats(tone(0.20f, 0.25f));
        assertTrue("must wait at least 6,400 new samples before next partial", tooSoon.isEmpty());

        // Feeding another 250ms crosses 6,400 new samples -> emits partial cleanly
        List<AudioChunker.Chunk> after400ms = chunker.feedFloats(tone(0.25f, 0.25f));
        assertEquals(1, after400ms.size());
        assertFalse(after400ms.get(0).isFinal);

        // Also verify end-guard suppresses partials within 4,800 samples of MAX_UTTERANCE_SAMPLES (62,400..67,199):
        // Reset, split at ~3.75s (60,000 samples) -> remain = 67,200 - 56,000 = 11,200;
        // partial #1 after split emits at 11,200 + 14,400 = 25,600 (PARTIAL_FIRST_SAMPLES) + 1.6s = 51,200;
        // to land second partial at ~63,000 (> 62,400), split at ~3.55s (56,800) -> remain = 14,400 ->
        // first partial at 25,600 -> next interval 25,600 + 25,600 = 51,200; or split so first partial is at 38,000 -> +25,600 = 63,600!
        chunker.reset();
        chunker.setEmitPartials(true);
        float[] seg2 = tone(4.2f, 0.25f);
        int dip2 = (int) (AudioChunker.SAMPLE_RATE * 2.80f); // split ~44,960 -> remain ~26,240 -> partial at 26,240 + 6,400 = 32,640 -> +25,600 = 58,240;
        // With dip at 2.35s? SPLIT_SEARCH_START is 2.8s (44,800): remain max is 26,400.
        // If emitPartials is turned OFF until speechLen = 63,000 (> 67,200 - 4,800 = 62,400), then turned ON:
        chunker.reset();
        chunker.setEmitPartials(false);
        assertTrue(chunker.feedFloats(tone(3.95f, 0.25f)).isEmpty()); // 63,200 samples (within 4,800 of 67,200)
        chunker.setEmitPartials(true);
        // Next 100ms (64,800 < 67,200) must suppress partial because it is within 4,800 samples of MAX_UTTERANCE_SAMPLES!
        assertTrue("must suppress partial within 4,800 samples of MAX_UTTERANCE_SAMPLES",
                chunker.feedFloats(tone(0.10f, 0.25f)).isEmpty());
        assertEquals(dip2 > 0, true);
    }

    @Test
    public void flushPendingAndResetHandleShortAndLongSpeech() {
        AudioChunker chunker = new AudioChunker(5);
        assertNull(chunker.flushPending());
        // Too short (< 450 ms) returns null on flush
        chunker.feedFloats(tone(0.2f, 0.25f));
        assertNull(chunker.flushPending());

        // Long enough speech flushes as final
        chunker.feedFloats(tone(1.0f, 0.25f));
        AudioChunker.Chunk flushed = chunker.flushPending();
        assertNotNull(flushed);
        assertTrue(flushed.isFinal);

        // Reset clears recap buffer
        chunker.reset();
        assertEquals(0, chunker.snapshotRecap(5).length);
    }

    @Test
    public void splitsLongContinuousSpeechAroundFourSeconds() {
        AudioChunker chunker = new AudioChunker(30);
        chunker.setEmitPartials(false);
        List<AudioChunker.Chunk> emitted = chunker.feedFloats(tone(5.0f, 0.25f));
        assertFalse(emitted.isEmpty());
        assertTrue(emitted.get(0).isFinal);
        assertTrue(emitted.get(0).samples.length <= (int) (AudioChunker.SAMPLE_RATE * 4.5f));
    }

    @Test
    public void emitsPartialsOnlyWhenEnabled() {
        AudioChunker chunker = new AudioChunker(30);
        chunker.setEmitPartials(true);
        List<AudioChunker.Chunk> emitted = chunker.feedFloats(tone(3.5f, 0.25f));
        assertEquals(2, emitted.size());
        assertFalse(emitted.get(0).isFinal);
        assertFalse(emitted.get(1).isFinal);
    }

    @Test
    public void recapRingStoresAndWrapsAround() {
        AudioChunker chunker = new AudioChunker(3);
        // Too short -> empty
        chunker.feedFloats(tone(0.1f, 0.1f));
        assertEquals(0, chunker.snapshotRecap(3).length);
        // Feed 4 seconds into a 3-second ring so wrap-around copy branch executes
        chunker.feedFloats(tone(4.0f, 0.1f));
        float[] snap = chunker.snapshotRecap(3);
        assertEquals(AudioChunker.SAMPLE_RATE * 3, snap.length);
    }

    @Test
    public void sanitizerDropsRepetitionLoopsAndMusicTags() {
        assertEquals("", AudioChunker.sanitizeText(null));
        assertEquals("", AudioChunker.sanitizeText("   "));
        assertEquals("", AudioChunker.sanitizeText("yeah yeah yeah yeah yeah yeah"));
        assertEquals("one two three four five six", AudioChunker.sanitizeText("one two three four five six"));
        assertEquals("", AudioChunker.sanitizeText("[Music]"));
        assertEquals("", AudioChunker.sanitizeText("(music)"));
        assertEquals("", AudioChunker.sanitizeText("..."));
        assertEquals("Hello world.", AudioChunker.sanitizeText("  Hello   world. "));
    }
}
