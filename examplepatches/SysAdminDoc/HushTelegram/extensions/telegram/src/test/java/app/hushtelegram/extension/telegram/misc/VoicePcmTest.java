/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.junit.Test;

/** Read as text (#124): a decoder's sound at any rate turned into the 16 kHz mono sound the recognizer reads. */
public class VoicePcmTest {
    private static float[] tone(int rate, double hz, int frames, int channels) {
        float[] samples = new float[frames * channels];
        for (int frame = 0; frame < frames; frame++) {
            float value = (float) (0.5 * Math.sin(2 * Math.PI * hz * frame / rate));
            for (int channel = 0; channel < channels; channel++) samples[frame * channels + channel] = value;
        }
        return samples;
    }

    /** Rising zero crossings per second, skipping the first tenth where the filters settle. */
    static double pitch(short[] samples, int count, int rate) {
        int start = count / 10;
        int crossings = 0;
        for (int i = start + 1; i < count; i++) if (samples[i - 1] < 0 && samples[i] >= 0) crossings++;
        return crossings * (double) rate / (count - start);
    }

    @Test public void fortyEightKilohertzComesOutAtSixteenWithItsPitchKept() {
        VoicePcm.Resampler resampler = new VoicePcm.Resampler(48000, 1, VoicePcm.RATE);
        float[] in = tone(48000, 440, 48000, 1);
        short[] out = new short[resampler.room(48000)];
        int made = resampler.push(in, 48000, out);
        assertEquals("a third as many samples", 16000, made, 2);
        assertEquals(440, pitch(out, made, 16000), 3);
    }

    @Test public void chunksComeOutTheSameAsOneWholeRun() {
        float[] in = tone(48000, 300, 9600, 1);
        VoicePcm.Resampler whole = new VoicePcm.Resampler(48000, 1, VoicePcm.RATE);
        short[] once = new short[whole.room(9600)];
        int onceMade = whole.push(in, 9600, once);

        VoicePcm.Resampler pieces = new VoicePcm.Resampler(48000, 1, VoicePcm.RATE);
        short[] joined = new short[once.length];
        int joinedMade = 0;
        // Odd chunk sizes, like a decoder's, so the place carried across each edge is fractional.
        int at = 0;
        int[] sizes = {960, 7, 1913, 480, 2203};
        for (int k = 0; at < 9600; k++) {
            int size = Math.min(sizes[k % sizes.length], 9600 - at);
            float[] chunk = Arrays.copyOfRange(in, at, at + size);
            short[] out = new short[pieces.room(size)];
            int made = pieces.push(chunk, size, out);
            System.arraycopy(out, 0, joined, joinedMade, made);
            joinedMade += made;
            at += size;
        }
        assertEquals(onceMade, joinedMade);
        for (int i = 0; i < onceMade; i++) assertEquals("sample " + i, once[i], joined[i], 1);
    }

    @Test public void stereoIsAveragedIntoMono() {
        VoicePcm.Resampler resampler = new VoicePcm.Resampler(16000, 2, VoicePcm.RATE);
        float[] in = {0.5f, -0.5f, 0.25f, 0.25f, 1f, 0f, 0f, 0f};
        short[] out = new short[resampler.room(4)];
        int made = resampler.push(in, 4, out);
        // At the same rate the last frame waits for the next chunk; the ones before come out as they are.
        assertEquals(3, made);
        assertArrayEquals(new short[] {0, VoicePcm.toShort(0.25f), VoicePcm.toShort(0.5f)}, Arrays.copyOf(out, made));
    }

    @Test public void eightKilohertzIsStretchedUpWithoutGaps() {
        VoicePcm.Resampler resampler = new VoicePcm.Resampler(8000, 1, VoicePcm.RATE);
        float[] in = tone(8000, 200, 8000, 1);
        short[] out = new short[resampler.room(8000)];
        int made = resampler.push(in, 8000, out);
        assertEquals(16000, made, 2);
        assertEquals(200, pitch(out, made, 16000), 3);
    }

    @Test public void loudSamplesAreHeldInsideTheRange() {
        assertEquals(Short.MAX_VALUE, VoicePcm.toShort(1.5f));
        assertEquals(Short.MIN_VALUE, VoicePcm.toShort(-2f));
        assertEquals(0, VoicePcm.toShort(0f));
    }

    @Test public void decoderChunksAreReadInThePhonesByteOrderFromTheirOffset() {
        ByteBuffer pcm = ByteBuffer.allocate(10).order(ByteOrder.nativeOrder());
        pcm.putShort(0, (short) 999);
        pcm.putShort(2, (short) 16384);
        pcm.putShort(4, (short) -32768);
        pcm.position(2);
        float[] into = new float[2];
        assertEquals(2, VoicePcm.fromPcm16(pcm, 4, into));
        assertEquals(0.5f, into[0], 1e-6);
        assertEquals(-1f, into[1], 1e-6);

        ByteBuffer floats = ByteBuffer.allocate(8).order(ByteOrder.nativeOrder());
        floats.putFloat(0, 0.25f);
        floats.putFloat(4, -0.75f);
        float[] read = new float[2];
        assertEquals(2, VoicePcm.fromFloat(floats, 8, read));
        assertArrayEquals(new float[] {0.25f, -0.75f}, read, 1e-6f);
    }

    @Test public void theRecognizerGetsLittleEndianBytes() {
        assertArrayEquals(new byte[] {0x34, 0x12, (byte) 0xff, (byte) 0xff}, VoicePcm.littleEndian(new short[] {0x1234, -1, 7}, 2));
    }
}
