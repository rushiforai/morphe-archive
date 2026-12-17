package io.github.sabopura.violatv.playback;

import org.junit.Test;

import java.util.List;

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
        List<AudioChunker.Chunk> emitted = chunker.feedFloats(tone(2.2f, 0.25f));
        assertFalse(emitted.isEmpty());
        assertFalse(emitted.get(0).isFinal);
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
