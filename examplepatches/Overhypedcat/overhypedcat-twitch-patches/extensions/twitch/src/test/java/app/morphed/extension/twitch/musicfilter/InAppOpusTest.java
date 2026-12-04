package app.morphed.extension.twitch.musicfilter;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Random;

import io.github.jaredmdobson.concentus.OpusApplication;
import io.github.jaredmdobson.concentus.OpusEncoder;

/** Opus decoded in the app: in parts at once, the same song as in one go. */
public class InAppOpusTest {
    private static final int PACKETS = 6000; // 2 minutes of 20 ms packets: four parts
    private static byte[][] packets;
    private static long[] times;

    @BeforeClass
    public static void encodeASong() throws Exception {
        OpusEncoder encoder = new OpusEncoder(48000, 2, OpusApplication.OPUS_APPLICATION_AUDIO);
        encoder.setBitrate(128000);
        Random noise = new Random(7);
        packets = new byte[PACKETS][];
        times = new long[PACKETS];
        short[] pcm = new short[960 * 2];
        byte[] out = new byte[4000];
        for (int p = 0; p < PACKETS; p++) {
            for (int i = 0; i < 960; i++) {
                double t = (p * 960 + i) / 48000.0;
                short v = (short) (7000 * Math.sin(2 * Math.PI * 220 * t) + 2500 * Math.sin(2 * Math.PI * 1330 * t)
                        + noise.nextGaussian() * 400);
                pcm[2 * i] = v;
                pcm[2 * i + 1] = (short) (v * 0.6);
            }
            int n = encoder.encode(pcm, 0, 960, out, 0, out.length);
            packets[p] = Arrays.copyOf(out, n);
            times[p] = p * 20_000L - 6_500L; // (as a WebM gives them: the first timed before 0)
        }
    }

    private static InAppOpus.Head stereo(int preSkip) {
        return new InAppOpus.Head(2, preSkip, 0);
    }

    @Test
    public void fourPartsGiveTheSameSongAsOne() throws Exception {
        short[][] one = InAppOpus.decode(packets, times, stereo(312), 1, 11 * 60 * 48000, 60);
        short[][] four = InAppOpus.decode(packets, times, stereo(312), 4, 11 * 60 * 48000, 60);
        assertEquals(PACKETS * 960 - 312, one[0].length);
        assertEquals("no frame lost or doubled at a seam", one[0].length, four[0].length);
        for (int channel = 0; channel < 2; channel++) {
            double signal = 0, error = 0;
            for (int i = 0; i < one[channel].length; i++) {
                signal += (double) one[channel][i] * one[channel][i];
                double d = one[channel][i] - four[channel][i];
                error += d * d;
            }
            double snr = 10 * Math.log10(signal / Math.max(error, 1e-9));
            assertTrue("channel " + channel + " differs at the seams: " + snr + " dB", snr > 40);
        }
    }

    @Test
    public void theRightChannelIsItsOwn() throws Exception {
        short[][] song = InAppOpus.decode(packets, times, stereo(312), 4, 11 * 60 * 48000, 60);
        double l = 0, r = 0;
        for (int i = 48000; i < 96000; i++) {
            l += Math.abs(song[0][i]);
            r += Math.abs(song[1][i]);
        }
        assertEquals("right is 0.6 of left", 0.6, r / l, 0.05);
    }

    @Test
    public void aPartSettlesFromEightyMillisecondsBeforeItsStart() {
        assertEquals(96, InAppOpus.warmUpFrom(times, 100));
        assertEquals(0, InAppOpus.warmUpFrom(times, 2));
    }

    @Test
    public void partsAreAtLeastHalfAMinuteAndAtMostFour() {
        assertArrayEquals(new int[]{0}, InAppOpus.partStarts(1499, 4));
        assertArrayEquals(new int[]{0, 1500}, InAppOpus.partStarts(3000, 4));
        assertArrayEquals(new int[]{0, 3000, 6000, 9000}, InAppOpus.partStarts(12000, 4));
        assertEquals(4, InAppOpus.partStarts(40000, 4).length);
    }

    @Test
    public void aSongTooLongIsRefused() {
        try {
            InAppOpus.decode(packets, times, stereo(312), 4, 60 * 48000, 60);
            fail();
        } catch (SongProblem problem) {
            assertEquals(AndroidDecoder.TOO_LONG, problem.getMessage());
        }
    }

    @Test
    public void aBrokenPacketIsNamed() {
        byte[][] broken = packets.clone();
        broken[4000] = new byte[]{(byte) 0x03, 0x00}; // a code 3 packet of no frames: invalid
        try {
            InAppOpus.decode(broken, times, stereo(312), 4, 11 * 60 * 48000, 60);
            fail();
        } catch (SongProblem problem) {
            assertTrue(problem.getMessage(), problem.getMessage().startsWith("packet 4000 of the download couldn't be decoded"));
        }
    }

    @Test
    public void aStoppedDecodeSaysSoAndKeepsTheStop() {
        Thread.currentThread().interrupt();
        try {
            InAppOpus.decode(packets, times, stereo(312), 4, 11 * 60 * 48000, 60);
            fail();
        } catch (SongProblem problem) {
            assertEquals("decoding the download was stopped", problem.getMessage());
            assertTrue("the stop is kept for the song thread", Thread.interrupted());
        }
    }

    @Test
    public void theHeadIsRead() throws Exception {
        InAppOpus.Head head = InAppOpus.Head.parse(head(2, 312, -256, 0));
        assertEquals(2, head.channels);
        assertEquals(312, head.preSkip);
        assertEquals(-256, head.gainQ8);
    }

    @Test(expected = InAppOpus.Unsupported.class)
    public void surroundSoundIsLeftToAndroid() throws Exception {
        InAppOpus.Head.parse(head(6, 312, 0, 1));
    }

    @Test(expected = InAppOpus.Unsupported.class)
    public void noHeadIsLeftToAndroid() throws Exception {
        InAppOpus.Head.parse(null);
    }

    private static ByteBuffer head(int channels, int preSkip, int gain, int mapping) {
        ByteBuffer b = ByteBuffer.allocate(19).order(ByteOrder.LITTLE_ENDIAN);
        b.put("OpusHead".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        b.put((byte) 1).put((byte) channels).putShort((short) preSkip).putInt(48000).putShort((short) gain).put((byte) mapping);
        b.flip();
        return b;
    }
}
