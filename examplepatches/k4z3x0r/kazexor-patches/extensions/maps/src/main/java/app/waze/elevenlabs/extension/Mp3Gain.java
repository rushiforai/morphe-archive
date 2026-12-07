package app.waze.elevenlabs.extension;

/**
 * Lossless MP3 volume change, the way mp3gain does it: every Layer III granule carries an 8-bit
 * global_gain in the frame's side info, and each step of it scales the decoded audio by 1.5 dB.
 * Only those bytes change (and the frame CRC, when present), so nothing is re-encoded.
 */
final class Mp3Gain {
    static final double DB_PER_STEP = 1.5;

    private static final int[] BITRATE_V1 = {0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320};
    private static final int[] BITRATE_V2 = {0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160};
    private static final int[][] SAMPLE_RATE = {{11025, 12000, 8000}, {}, {22050, 24000, 16000}, {44100, 48000, 32000}};

    private Mp3Gain() {}

    /** Changes the volume of the MP3 in [data] in place by [steps] × 1.5 dB. Returns the frames changed. */
    static int apply(byte[] data, int steps) {
        int pos = id3v2Length(data), frames = 0;
        while (pos + 4 <= data.length) {
            int length = frameLength(data, pos);
            if (length <= 0 || pos + length > data.length) {
                if (data[pos] == 'T' && data[pos + 1] == 'A' && data[pos + 2] == 'G') break;  // ID3v1 at the end
                pos++;   // not a frame header: resynchronize
                continue;
            }
            adjust(data, pos, steps);
            frames++;
            pos += length;
        }
        return frames;
    }

    private static int id3v2Length(byte[] d) {
        if (d.length < 10 || d[0] != 'I' || d[1] != 'D' || d[2] != '3') return 0;
        int size = (d[6] & 0x7f) << 21 | (d[7] & 0x7f) << 14 | (d[8] & 0x7f) << 7 | (d[9] & 0x7f);
        return 10 + size + ((d[5] & 0x10) != 0 ? 10 : 0);
    }

    /** Length of the Layer III frame starting at [p], or 0 when no valid header is there. */
    private static int frameLength(byte[] d, int p) {
        if ((d[p] & 0xff) != 0xff || (d[p + 1] & 0xe0) != 0xe0) return 0;
        int version = (d[p + 1] >> 3) & 3, layer = (d[p + 1] >> 1) & 3;
        int bitrateIndex = (d[p + 2] >> 4) & 15, rateIndex = (d[p + 2] >> 2) & 3, padding = (d[p + 2] >> 1) & 1;
        if (version == 1 || layer != 1 || bitrateIndex == 0 || bitrateIndex == 15 || rateIndex == 3) return 0;
        int bitrate = (version == 3 ? BITRATE_V1 : BITRATE_V2)[bitrateIndex] * 1000;
        int rate = SAMPLE_RATE[version][rateIndex];
        return (version == 3 ? 144 : 72) * bitrate / rate + padding;
    }

    private static void adjust(byte[] d, int frame, int steps) {
        boolean mpeg1 = ((d[frame + 1] >> 3) & 3) == 3;
        boolean crc = (d[frame + 1] & 1) == 0;
        boolean mono = ((d[frame + 3] >> 6) & 3) == 3;
        int channels = mono ? 1 : 2;
        int side = frame + 4 + (crc ? 2 : 0);
        // Bits before the first granule, then per granule and channel: part2_3_length (12) and
        // big_values (9) precede global_gain.
        int bit = mpeg1 ? 9 + (mono ? 5 : 3) + 4 * channels : 8 + (mono ? 1 : 2);
        int block = mpeg1 ? 59 : 63, granules = mpeg1 ? 2 : 1;
        for (int g = 0; g < granules; g++) {
            for (int ch = 0; ch < channels; ch++) {
                int at = side * 8 + bit + (g * channels + ch) * block + 21;
                int gain = read8(d, at);
                write8(d, at, Math.max(0, Math.min(255, gain + steps)));
            }
        }
        if (crc) {
            int sideLength = mpeg1 ? (mono ? 17 : 32) : (mono ? 9 : 17);
            int value = crc16(d, frame + 2, 2, 0xffff);
            value = crc16(d, side, sideLength, value);
            d[frame + 4] = (byte) (value >> 8);
            d[frame + 5] = (byte) value;
        }
    }

    private static int read8(byte[] d, int bit) {
        int i = bit >> 3, shift = bit & 7;
        int word = (d[i] & 0xff) << 8 | (shift == 0 ? 0 : d[i + 1] & 0xff);
        return (word >> (8 - shift)) & 0xff;
    }

    private static void write8(byte[] d, int bit, int value) {
        int i = bit >> 3, shift = bit & 7;
        if (shift == 0) { d[i] = (byte) value; return; }
        d[i] = (byte) ((d[i] & (0xff << (8 - shift))) | (value >> shift));
        d[i + 1] = (byte) ((d[i + 1] & (0xff >> shift)) | (value << (8 - shift)));
    }

    /** CRC-16 (polynomial 0x8005) as MPEG audio frames use it. */
    private static int crc16(byte[] d, int offset, int length, int crc) {
        for (int i = offset; i < offset + length; i++) {
            crc ^= (d[i] & 0xff) << 8;
            for (int b = 0; b < 8; b++) crc = (crc & 0x8000) != 0 ? (crc << 1) ^ 0x8005 : crc << 1;
            crc &= 0xffff;
        }
        return crc;
    }
}
