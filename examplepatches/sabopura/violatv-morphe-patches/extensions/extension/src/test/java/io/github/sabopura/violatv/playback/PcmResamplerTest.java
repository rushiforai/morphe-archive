package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import org.junit.Test;

/** Tests 48 kHz / 44.1 kHz / 16 kHz PCM16 LE downsampling to 16 kHz mono without mutating source position. */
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
    }

    @Test
    public void fastPath16kMonoPreservesPositionAndBytes() {
        PcmResampler r = new PcmResampler();
        short[] samples = new short[] {1000, -1000, 12345, -23456};
        ByteBuffer buf = makePcm(samples);
        buf.position(2);
        byte[] out = r.resample(buf, 6, 16_000, 1);
        assertNotNull(out);
        assertEquals(6, out.length);
        assertEquals(2, buf.position());
        ByteBuffer check = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(-1000, check.getShort());
        assertEquals(12345, check.getShort());
        assertEquals(-23456, check.getShort());
    }

    @Test
    public void downsamples48kStereoTo16kMono() {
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
    }

    @Test
    public void handles44100RateAndClampingAndReset() {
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

        // Continuity across calls
        byte[] out2 = r.resample(buf, buf.remaining(), 44_100, 2);
        assertNotNull(out2);

        // Negative saturation & reset
        r.reset();
        short[] neg = new short[] {Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE, Short.MIN_VALUE};
        byte[] out3 = r.resample(makePcm(neg), 12, 48_000, 1);
        assertNotNull(out3);
        ByteBuffer check = ByteBuffer.wrap(out3).order(ByteOrder.LITTLE_ENDIAN);
        assertEquals(Short.MIN_VALUE, check.getShort());
    }
}
