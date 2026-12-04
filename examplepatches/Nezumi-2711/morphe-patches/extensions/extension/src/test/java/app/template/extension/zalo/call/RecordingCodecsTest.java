package app.template.extension.zalo.call;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;

import org.junit.Test;

public class RecordingCodecsTest {
    @Test
    public void unknownCodecIsAac() {
        assertEquals(RecordingCodecs.AAC, RecordingCodecs.audioCodec(null));
        assertEquals(RecordingCodecs.AAC, RecordingCodecs.audioCodec("mp3"));
        assertEquals(RecordingCodecs.OPUS, RecordingCodecs.audioCodec("opus"));
        assertEquals(RecordingCodecs.OPUS, RecordingCodecs.audioCodec(" OPUS "));
        assertEquals("m4a", RecordingCodecs.audioExtension(RecordingCodecs.AAC));
        assertEquals("ogg", RecordingCodecs.audioExtension(RecordingCodecs.OPUS));
    }

    @Test
    public void eachCodecHasItsOwnPresetsAndDefault() {
        assertArrayEquals(new int[] { 32, 48, 64, 96, 128 }, RecordingCodecs.audioPresets(RecordingCodecs.AAC));
        assertArrayEquals(new int[] { 12, 16, 24, 32, 48 }, RecordingCodecs.audioPresets(RecordingCodecs.OPUS));
        assertEquals(64, RecordingCodecs.defaultAudioKbps(RecordingCodecs.AAC));
        assertEquals(16, RecordingCodecs.defaultAudioKbps(RecordingCodecs.OPUS));
    }

    @Test
    public void storedBitrateSnapsToTheNearestPreset() {
        assertEquals(64, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 64));
        assertEquals(32, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 1));
        assertEquals(128, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 320));
        assertEquals(96, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 90));
        assertEquals(64, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 80)); // tie: the lower one
        assertEquals(64, RecordingCodecs.snapAudioKbps(RecordingCodecs.AAC, 0));
        assertEquals(16, RecordingCodecs.snapAudioKbps(RecordingCodecs.OPUS, -5));
        assertEquals(48, RecordingCodecs.snapAudioKbps(RecordingCodecs.OPUS, 64));
        assertEquals(24, RecordingCodecs.snapAudioKbps(RecordingCodecs.OPUS, 22));
    }

    @Test
    public void aacBitrateIsTheFileTotalExceptTheDefaultStereo() {
        assertEquals(64_000, RecordingCodecs.aacBitRate(64, 1));
        assertEquals(96_000, RecordingCodecs.aacBitRate(64, 2)); // unchanged from before the option
        assertEquals(48_000, RecordingCodecs.aacBitRate(48, 2));
        assertEquals(128_000, RecordingCodecs.aacBitRate(128, 1));
    }

    @Test
    public void opusRateKeepsSupportedRatesAndResamplesTheRest() {
        assertTrue(RecordingCodecs.opusAcceptsRate(16000));
        assertFalse(RecordingCodecs.opusAcceptsRate(44100));
        assertEquals(16000, RecordingCodecs.opusSampleRate(16000, 48));
        assertEquals(48000, RecordingCodecs.opusSampleRate(48000, 12));
        assertEquals(16000, RecordingCodecs.opusSampleRate(44100, 16));
        assertEquals(16000, RecordingCodecs.opusSampleRate(32000, 12));
        assertEquals(48000, RecordingCodecs.opusSampleRate(44100, 24));
        assertEquals(48000, RecordingCodecs.opusSampleRate(22050, 48));
    }

    @Test
    public void sizePerMinuteUsesTheLocaleDecimalMark() {
        assertEquals("~0,12 MB/phút", RecordingCodecs.mbPerMinute(16, true));
        assertEquals("~0.12 MB/min", RecordingCodecs.mbPerMinute(16, false));
        assertEquals("~0,48 MB/phút", RecordingCodecs.mbPerMinute(64, true));
        assertEquals("~0.96 MB/min", RecordingCodecs.mbPerMinute(128, false));
        assertEquals("~0,09 MB/phút", RecordingCodecs.mbPerMinute(12, true));
    }

    @Test
    public void resamplerDoublesARampByInterpolating() {
        RecordingCodecs.Resampler resampler = new RecordingCodecs.Resampler(1, 8000, 16000);
        short[] out = shorts(resampler.process(pcm(new short[] { 0, 100, 200, 300 }), 0, 8));
        // The last input frame has no right neighbour yet, so output stops before it.
        assertArrayEquals(new short[] { 0, 50, 100, 150, 200, 250 }, out);
    }

    @Test
    public void resamplerOutputDoesNotDependOnChunking() {
        short[] input = new short[2 * 4410];
        for (int i = 0; i < input.length; i++) input[i] = (short) ((i * 37) % 20000 - 10000);
        byte[] bytes = pcm(input);
        byte[] whole = new RecordingCodecs.Resampler(2, 44100, 48000).process(bytes, 0, bytes.length);
        RecordingCodecs.Resampler chunked = new RecordingCodecs.Resampler(2, 44100, 48000);
        ByteArrayOutputStream parts = new ByteArrayOutputStream();
        int[] sizes = { 4, 400, 8, 1000, 4 };
        int at = 0;
        for (int index = 0; at < bytes.length; index++) {
            int size = Math.min(sizes[index % sizes.length], bytes.length - at);
            byte[] piece = chunked.process(bytes, at, size);
            parts.write(piece, 0, piece.length);
            at += size;
        }
        assertArrayEquals(whole, parts.toByteArray());
        // ~4410 frames at 44.1 kHz -> ~4800 frames at 48 kHz.
        assertTrue(Math.abs(whole.length / 4 - 4800) <= 2);
    }

    @Test
    public void resamplerKeepsAConstantSignal() {
        short[] input = new short[1000];
        java.util.Arrays.fill(input, (short) -1234);
        short[] out = shorts(new RecordingCodecs.Resampler(1, 44100, 16000).process(pcm(input), 0, 2000));
        assertTrue(out.length > 300);
        for (short value : out) assertEquals(-1234, value);
    }

    @Test
    public void unknownVideoCodecIsH264() {
        assertEquals(RecordingCodecs.AVC, RecordingCodecs.videoCodec(null));
        assertEquals(RecordingCodecs.AVC, RecordingCodecs.videoCodec("vp9"));
        assertEquals(RecordingCodecs.HEVC, RecordingCodecs.videoCodec("hevc"));
        assertEquals("H.264", RecordingCodecs.videoLabel(RecordingCodecs.AVC));
        assertEquals("H.265", RecordingCodecs.videoLabel(RecordingCodecs.HEVC));
    }

    @Test
    public void videoBitrateFollowsLevelAndCodec() {
        assertEquals(1_500_000, RecordingCodecs.videoBitRate(0, RecordingCodecs.AVC));
        assertEquals(3_000_000, RecordingCodecs.videoBitRate(1, RecordingCodecs.AVC));
        assertEquals(5_000_000, RecordingCodecs.videoBitRate(2, RecordingCodecs.AVC));
        assertEquals(900_000, RecordingCodecs.videoBitRate(0, RecordingCodecs.HEVC));
        assertEquals(1_800_000, RecordingCodecs.videoBitRate(1, RecordingCodecs.HEVC));
        assertEquals(3_000_000, RecordingCodecs.videoBitRate(2, RecordingCodecs.HEVC));
        assertEquals(1_800_000, RecordingCodecs.videoBitRate(7, RecordingCodecs.HEVC)); // out of range: Standard
        assertEquals(3_000_000, RecordingCodecs.videoBitRate(-1, "unknown"));
    }

    @Test
    public void mbpsLabelsDropAWholeNumbersDecimal() {
        assertEquals("1.5", RecordingCodecs.mbps(1_500_000));
        assertEquals("3", RecordingCodecs.mbps(3_000_000));
        assertEquals("0.9", RecordingCodecs.mbps(900_000));
        assertEquals("1.8", RecordingCodecs.mbps(1_800_000));
        assertEquals("5", RecordingCodecs.mbps(5_000_000));
    }

    private static byte[] pcm(short[] samples) {
        byte[] bytes = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            bytes[2 * i] = (byte) samples[i];
            bytes[2 * i + 1] = (byte) (samples[i] >> 8);
        }
        return bytes;
    }

    private static short[] shorts(byte[] bytes) {
        short[] samples = new short[bytes.length / 2];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = (short) ((bytes[2 * i] & 0xFF) | (bytes[2 * i + 1] << 8));
        }
        return samples;
    }
}
