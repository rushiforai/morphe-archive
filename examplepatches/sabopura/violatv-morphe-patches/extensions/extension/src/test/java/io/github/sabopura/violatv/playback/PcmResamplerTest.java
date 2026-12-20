package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.Test;

/** Tests 48 kHz (3:1 anti-aliased) / 44.1 kHz / 16 kHz PCM16 LE downsampling and reusable float[] zero-alloc API. */
public class PcmResamplerTest {
    private static ByteBuffer makePcm(short[] samples) {
        ByteBuffer buf = ByteBuffer.allocate(samples.length * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (short s : samples) buf.putShort(s);
        buf.flip();
        return buf;
    }

    @Test
    public void rejectsNullOrInvalidInputs() {
        PcmResampler r = new PcmResampler();
        assertNull(r.resample(null, 100, 48_000, 2));
        ByteBuffer buf = ByteBuffer.allocate(16);
        assertNull(r.resample(buf, 0, 48_000, 2));
        assertNull(r.resample(buf, 16, 0, 2));
        assertNull(r.resample(buf, 16, 48_000, 0));
        assertNull(r.resample(buf, 2, 48_000, 2));

        float[] out = new float[8];
        assertEquals(0, r.resample(null, 16, 48_000, 2, out));
        assertEquals(0, r.resample(buf, 16, 48_000, 2, null));
        assertEquals(0, r.resample(buf, 16, 48_000, 2, new float[0]));
        assertEquals(0, r.resample(buf, 0, 48_000, 2, out));
        assertEquals(0, r.resample(buf, 16, 0, 2, out));
        assertEquals(0, r.resample(buf, 16, 48_000, 0, out));
        assertEquals(0, r.resample(buf, 2, 48_000, 2, out));

        assertEquals(0, PcmResampler.maxOutputSamples(0, 48_000, 2));
        assertEquals(0, PcmResampler.maxOutputSamples(16, 0, 2));
        assertEquals(0, PcmResampler.maxOutputSamples(16, 48_000, 0));
        assertEquals(0, PcmResampler.maxOutputSamples(2, 48_000, 2));
        assertEquals(4, PcmResampler.maxOutputSamples(8, 16_000, 1));
    }

    @Test
    public void fastPath16kMonoAndMultiChannelPreservePositionAndBytes() {
        PcmResampler r = new PcmResampler();
        short[] samples = new short[] {1000, -1000, 12345, -23456};
        // Even if caller left ByteBuffer in BIG_ENDIAN order, readShortLe decodes PCM16 LE without mutating position
        ByteBuffer buf = makePcm(samples).order(ByteOrder.BIG_ENDIAN);
        buf.position(2);
        byte[] out = r.resample(buf, 6, 16_000, 1);
        assertNotNull(out);
        assertEquals(6, out.length);
        assertEquals(2, buf.position());
        ByteBuffer check = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(-1000, check.getShort());
        assertEquals(12345, check.getShort());
        assertEquals(-23456, check.getShort());

        // 4-channel 16 kHz downmix into reusable float[] buffer
        short[] quad = new short[] {4000, 8000, 12000, 16000};
        float[] reusable = new float[4];
        int written = r.resample(makePcm(quad), 8, 16_000, 4, reusable);
        assertEquals(1, written);
        assertEquals(10_000f / 32768f, reusable[0], 1e-5f);
    }

    @Test
    public void boxcar3To1Downsamples48kCancelsAliasingAndCarriesRemainders() {
        PcmResampler r = new PcmResampler();
        int frames = 480; // 10 ms at 48 kHz
        short[] stereo = new short[frames * 2];
        for (int i = 0; i < frames; i++) {
            stereo[i * 2] = 10_000;
            stereo[i * 2 + 1] = 20_000;
        }
        ByteBuffer buf = makePcm(stereo);
        byte[] out = r.resample(buf, buf.remaining(), 48_000, 2);
        assertNotNull(out);
        assertEquals(160 * 2, out.length);
        assertEquals(0, buf.position());
        ByteBuffer check = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(15_000, check.getShort());

        // Verify 3-sample boxcar average ((3000 + 6000 + 9000) / 3 = 6000) and ultrasonic 16 kHz notch cancellation
        r.reset();
        short[] rampAndAlias = new short[] {
                3000, 6000, 9000,
                24000, -12000, -12000
        };
        float[] floatOut = new float[4];
        int n = r.resample(makePcm(rampAndAlias), rampAndAlias.length * 2, 48_000, 1, floatOut);
        assertEquals(2, n);
        assertEquals(6000f / 32768f, floatOut[0], 1e-5f);
        assertEquals("16 kHz ultrasonic tone must cancel instead of aliasing to DC", 0.0f, floatOut[1], 1e-5f);

        // Remainder carry-over: 1 frame (carryCount=1, returns null byte[]), then 1 frame (carryCount=2, returns null), then 1 frame -> emits 1 sample!
        r.reset();
        assertNull(r.resample(makePcm(new short[]{3000}), 2, 48_000, 1));
        assertNull(r.resample(makePcm(new short[]{6000}), 2, 48_000, 1));
        byte[] completed = r.resample(makePcm(new short[]{9000}), 2, 48_000, 1);
        assertNotNull(completed);
        assertEquals(2, completed.length);
        assertEquals(6000, ByteBuffer.wrap(completed).order(ByteOrder.LITTLE_ENDIAN).getShort());
    }

    @Test
    public void handles44100RateClampingAndReusableBufferBounds() {
        PcmResampler r = new PcmResampler();
        int frames = 441; // 10 ms at 44.1 kHz
        short[] stereo = new short[frames * 2];
        for (int i = 0; i < frames; i++) {
            stereo[i * 2] = Short.MAX_VALUE;
            stereo[i * 2 + 1] = Short.MAX_VALUE;
        }
        ByteBuffer buf = makePcm(stereo);
        byte[] out1 = r.resample(buf, buf.remaining(), 44_100, 2);
        assertNotNull(out1);
        assertTrue(out1.length >= 300 && out1.length <= 340);

        // Continuity across calls + caller-capped float[] output buffer WITHOUT reset() between calls
        // (regression: early output buffer fill must never leave a negative phase that throws AIOOBE on next call)
        float[] capped = new float[10];
        assertEquals(10, r.resample(buf, buf.remaining(), 44_100, 2, capped));
        assertEquals(10, r.resample(buf, buf.remaining(), 44_100, 2, capped));
        for (float v : capped) {
            assertEquals(Short.MAX_VALUE / 32768f, v, 1e-4f);
        }
        r.reset();
        assertEquals(1, r.resample(makePcm(new short[]{12000}), 2, 44_100, 1, capped));
        assertEquals(0, r.resample(makePcm(new short[]{12000}), 2, 44_100, 1, capped));
        assertEquals(1, r.resample(makePcm(new short[]{12000}), 2, 44_100, 1, capped));

        // Negative saturation & reset
        r.reset();
        short[] neg = new short[] {Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE};
        byte[] out3 = r.resample(makePcm(neg), 12, 48_000, 1);
        assertNotNull(out3);
        ByteBuffer check = ByteBuffer.wrap(out3).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(Short.MIN_VALUE, check.getShort());
    }
}
