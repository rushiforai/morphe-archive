package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.security.MessageDigest;

/**
 * Pure-Java streaming RFC 9639 FLAC encoder supporting true 16-bit and 24-bit integer PCM.
 * Guarantees lossless output by choosing the smallest of FIXED (orders 0..4) Rice coding or VERBATIM per subframe.
 */
final class FlacStreamEncoder implements Closeable {

    private static final int BLOCK_SIZE = 4096;
    private static final int MAX_RICE_K = 14;
    private static final int MAX_UNARY_Q = 4096;

    private static final int[] CRC8_TABLE = new int[256];
    private static final int[] CRC16_TABLE = new int[256];

    static {
        for (int i = 0; i < 256; i++) {
            int c8 = i;
            for (int b = 0; b < 8; b++) c8 = (c8 & 0x80) != 0 ? ((c8 << 1) ^ 0x07) & 0xFF : (c8 << 1) & 0xFF;
            CRC8_TABLE[i] = c8;

            int c16 = i << 8;
            for (int b = 0; b < 8; b++) c16 = (c16 & 0x8000) != 0 ? ((c16 << 1) ^ 0x8005) & 0xFFFF : (c16 << 1) & 0xFFFF;
            CRC16_TABLE[i] = c16;
        }
    }

    private final RandomAccessFile raf;
    private final int sampleRate;
    private final int channels;
    private final int bps; // 16 or 24
    private final MessageDigest md5;

    private final int[][] blockSamples;
    private final long[] residuals = new long[BLOCK_SIZE];
    private int bufferedFrames;
    private int frameNumber;
    private long totalFrames;
    private int minBlock = Integer.MAX_VALUE;
    private int maxBlock;
    private byte[] md5Scratch;

    private final BitBuffer frameBuf = new BitBuffer(65536);

    FlacStreamEncoder(File outFile, int sampleRate, int channels, int bps) throws IOException {
        if (channels < 1 || channels > 2) throw new IOException("FLAC supports mono/stereo only");
        if (bps != 16 && bps != 24) throw new IOException("FLAC supports 16/24-bit integer PCM only");
        this.raf = new RandomAccessFile(outFile, "rw");
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.bps = bps;
        this.blockSamples = new int[channels][BLOCK_SIZE];
        this.md5Scratch = new byte[BLOCK_SIZE * channels * (bps / 8)];
        try {
            this.md5 = MessageDigest.getInstance("MD5");
        } catch (Exception e) {
            throw new IOException("MD5 unavailable", e);
        }
        // Magic "fLaC" + metadata block header (last=1, type=0 STREAMINFO, len=34) + placeholder STREAMINFO (34 bytes)
        raf.write(new byte[]{'f', 'L', 'a', 'C', (byte) 0x80, 0x00, 0x00, 0x22});
        raf.write(new byte[34]);
    }

    void writeFrames(double[] interleaved, int frames) throws IOException {
        double maxPos = (bps == 16) ? 32767.0 : 8388607.0;
        double minNeg = (bps == 16) ? -32768.0 : -8388608.0;

        for (int f = 0; f < frames; f++) {
            int base = f * channels;
            for (int c = 0; c < channels; c++) {
                double v = interleaved[base + c];
                if (v > 1.0) v = 1.0;
                else if (v < -1.0) v = -1.0;
                long s = Math.round(v * maxPos);
                if (s > (long) maxPos) s = (long) maxPos;
                if (s < (long) minNeg) s = (long) minNeg;
                blockSamples[c][bufferedFrames] = (int) s;
            }
            bufferedFrames++;
            if (bufferedFrames == BLOCK_SIZE) {
                flushBlock();
            }
        }
    }

    void finish() throws IOException {
        if (bufferedFrames > 0) {
            flushBlock();
        }
        if (minBlock == Integer.MAX_VALUE) minBlock = 0;

        byte[] digest = md5.digest();
        byte[] info = new byte[34];
        info[0] = (byte) ((minBlock >>> 8) & 0xFF);
        info[1] = (byte) (minBlock & 0xFF);
        info[2] = (byte) ((maxBlock >>> 8) & 0xFF);
        info[3] = (byte) (maxBlock & 0xFF);
        // minFrameSize/maxFrameSize left 0 (unknown per RFC 9639).

        // 20-bit sampleRate | 3-bit (ch-1) | 5-bit (bps-1) | 36-bit totalFrames
        long sr = sampleRate & 0xFFFFFL;
        info[10] = (byte) (sr >>> 12);
        info[11] = (byte) (sr >>> 4);
        info[12] = (byte) (((sr & 0xF) << 4) | (((channels - 1) & 0x7) << 1) | (((bps - 1) >>> 4) & 0x1));
        info[13] = (byte) ((((bps - 1) & 0xF) << 4) | ((totalFrames >>> 32) & 0xF));
        info[14] = (byte) ((totalFrames >>> 24) & 0xFF);
        info[15] = (byte) ((totalFrames >>> 16) & 0xFF);
        info[16] = (byte) ((totalFrames >>> 8) & 0xFF);
        info[17] = (byte) (totalFrames & 0xFF);
        System.arraycopy(digest, 0, info, 18, 16);

        raf.seek(8L);
        raf.write(info);
    }

    @Override
    public void close() throws IOException {
        raf.close();
    }

    private void flushBlock() throws IOException {
        int n = bufferedFrames;
        bufferedFrames = 0;
        if (n <= 0) return;

        if (n < minBlock) minBlock = n;
        if (n > maxBlock) maxBlock = n;
        totalFrames += n;

        // Feed raw little-endian PCM bytes into MD5 digest (RFC 9639).
        int p = 0;
        for (int i = 0; i < n; i++) {
            for (int c = 0; c < channels; c++) {
                int s = blockSamples[c][i];
                md5Scratch[p++] = (byte) (s & 0xFF);
                md5Scratch[p++] = (byte) ((s >>> 8) & 0xFF);
                if (bps == 24) {
                    md5Scratch[p++] = (byte) ((s >>> 16) & 0xFF);
                }
            }
        }
        md5.update(md5Scratch, 0, p);

        frameBuf.reset();

        // Frame header
        frameBuf.writeByte(0xFF);
        frameBuf.writeByte(0xF8);

        int bsCode = (n == BLOCK_SIZE) ? 12 : 7; // 12 => 4096, 7 => 16-bit (n - 1)
        int srCode = sampleRateCode(sampleRate);
        frameBuf.writeByte((bsCode << 4) | srCode);

        int chAssign = (channels == 1) ? 0 : 1; // independent stereo
        int bpsCode = (bps == 16) ? 4 : 6;
        frameBuf.writeByte((chAssign << 4) | (bpsCode << 1));

        writeUtf8Int(frameBuf, frameNumber++);
        if (bsCode == 7) {
            frameBuf.writeByte(((n - 1) >>> 8) & 0xFF);
            frameBuf.writeByte((n - 1) & 0xFF);
        }
        if (srCode == 13) {
            int val = sampleRate;
            frameBuf.writeByte((val >>> 8) & 0xFF);
            frameBuf.writeByte(val & 0xFF);
        } else if (srCode == 12) {
            frameBuf.writeByte((sampleRate / 10) & 0xFF);
        } else if (srCode == 14) {
            int val = sampleRate / 10;
            frameBuf.writeByte((val >>> 8) & 0xFF);
            frameBuf.writeByte(val & 0xFF);
        }

        int crc8 = computeCrc8(frameBuf.data, frameBuf.bytePos);
        frameBuf.writeByte(crc8);

        // Subframes
        for (int c = 0; c < channels; c++) {
            writeBestSubframe(blockSamples[c], n);
        }

        frameBuf.alignToByte();
        int crc16 = computeCrc16(frameBuf.data, frameBuf.bytePos);
        frameBuf.writeByte((crc16 >>> 8) & 0xFF);
        frameBuf.writeByte(crc16 & 0xFF);

        raf.write(frameBuf.data, 0, frameBuf.bytePos);
    }

    private void writeBestSubframe(int[] s, int n) {
        long verbatimBits = 8L + (long) n * bps;
        int bestOrder = -1;
        int bestK = 0;
        long bestBits = verbatimBits;

        for (int order = 0; order <= 4; order++) {
            if (n <= order) continue;
            int resCount = n - order;
            long absSum = 0L;
            for (int i = order; i < n; i++) {
                long r = computeFixedResidual(s, i, order);
                residuals[i - order] = r;
                absSum += r >= 0 ? r : -r;
            }
            // Estimate Rice parameter k from average residual magnitude.
            double mean = (double) absSum / Math.max(1, resCount);
            int estK = 0;
            if (mean >= 1.0) {
                estK = (int) Math.floor(Math.log(mean) / Math.log(2.0));
                if (estK < 0) estK = 0;
                if (estK > MAX_RICE_K) estK = MAX_RICE_K;
            }

            for (int k = Math.max(0, estK - 1); k <= Math.min(MAX_RICE_K, estK + 1); k++) {
                long bits = 8L + (long) order * bps + 2L + 4L + 4L;
                boolean ok = true;
                for (int i = 0; i < resCount; i++) {
                    long r = residuals[i];
                    long u = (r >= 0) ? (r << 1) : (((-r) << 1) - 1L);
                    long q = u >>> k;
                    if (q > MAX_UNARY_Q) {
                        ok = false;
                        break;
                    }
                    bits += q + 1L + k;
                    if (bits >= bestBits) {
                        ok = false;
                        break;
                    }
                }
                if (ok && bits < bestBits) {
                    bestBits = bits;
                    bestOrder = order;
                    bestK = k;
                }
            }
        }

        if (bestOrder < 0) {
            // VERBATIM subframe
            frameBuf.writeBits(0x02, 8);
            for (int i = 0; i < n; i++) {
                frameBuf.writeBits(s[i], bps);
            }
        } else {
            // FIXED predictor subframe
            frameBuf.writeBits(((8 + bestOrder) << 1), 8);
            for (int i = 0; i < bestOrder; i++) {
                frameBuf.writeBits(s[i], bps);
            }
            // Residual header: coding method 00 (4-bit Rice param), partition order 0000, k (4 bits)
            frameBuf.writeBits(0, 2);
            frameBuf.writeBits(0, 4);
            frameBuf.writeBits(bestK, 4);
            long kMask = (1L << bestK) - 1L;
            for (int i = bestOrder; i < n; i++) {
                long r = computeFixedResidual(s, i, bestOrder);
                long u = (r >= 0) ? (r << 1) : (((-r) << 1) - 1L);
                int q = (int) (u >>> bestK);
                frameBuf.writeZeros(q);
                frameBuf.writeBit(1);
                if (bestK > 0) {
                    frameBuf.writeBits((int) (u & kMask), bestK);
                }
            }
        }
    }

    private static long computeFixedResidual(int[] s, int i, int order) {
        switch (order) {
            case 0:
                return s[i];
            case 1:
                return (long) s[i] - s[i - 1];
            case 2:
                return (long) s[i] - 2L * s[i - 1] + s[i - 2];
            case 3:
                return (long) s[i] - 3L * s[i - 1] + 3L * s[i - 2] - s[i - 3];
            default:
                return (long) s[i] - 4L * s[i - 1] + 6L * s[i - 2] - 4L * s[i - 3] + s[i - 4];
        }
    }

    private static int sampleRateCode(int sr) {
        switch (sr) {
            case 88200: return 1;
            case 176400: return 2;
            case 192000: return 3;
            case 8000: return 4;
            case 16000: return 5;
            case 22050: return 6;
            case 24000: return 7;
            case 32000: return 8;
            case 44100: return 9;
            case 48000: return 10;
            case 96000: return 11;
            default:
                if (sr % 1000 == 0 && sr / 1000 <= 255) return 12;
                if (sr <= 65535) return 13;
                return 14;
        }
    }

    private static void writeUtf8Int(BitBuffer buf, int v) {
        if (v < 0x80) {
            buf.writeByte(v);
        } else if (v < 0x800) {
            buf.writeByte(0xC0 | (v >>> 6));
            buf.writeByte(0x80 | (v & 0x3F));
        } else if (v < 0x10000) {
            buf.writeByte(0xE0 | (v >>> 12));
            buf.writeByte(0x80 | ((v >>> 6) & 0x3F));
            buf.writeByte(0x80 | (v & 0x3F));
        } else if (v < 0x200000) {
            buf.writeByte(0xF0 | (v >>> 18));
            buf.writeByte(0x80 | ((v >>> 12) & 0x3F));
            buf.writeByte(0x80 | ((v >>> 6) & 0x3F));
            buf.writeByte(0x80 | (v & 0x3F));
        } else {
            buf.writeByte(0xF8 | (v >>> 24));
            buf.writeByte(0x80 | ((v >>> 18) & 0x3F));
            buf.writeByte(0x80 | ((v >>> 12) & 0x3F));
            buf.writeByte(0x80 | ((v >>> 6) & 0x3F));
            buf.writeByte(0x80 | (v & 0x3F));
        }
    }

    private static int computeCrc8(byte[] data, int len) {
        int crc = 0;
        for (int i = 0; i < len; i++) {
            crc = CRC8_TABLE[(crc ^ (data[i] & 0xFF)) & 0xFF];
        }
        return crc & 0xFF;
    }

    private static int computeCrc16(byte[] data, int len) {
        int crc = 0;
        for (int i = 0; i < len; i++) {
            crc = ((crc << 8) ^ CRC16_TABLE[((crc >>> 8) ^ (data[i] & 0xFF)) & 0xFF]) & 0xFFFF;
        }
        return crc & 0xFFFF;
    }

    private static final class BitBuffer {
        byte[] data;
        int bytePos;
        int bitAcc;
        int bitCount;

        BitBuffer(int cap) {
            this.data = new byte[cap];
        }

        void reset() {
            bytePos = 0;
            bitAcc = 0;
            bitCount = 0;
        }

        private void ensure(int extraBytes) {
            int need = bytePos + extraBytes;
            if (need <= data.length) return;
            byte[] next = new byte[Math.max(need, data.length * 2)];
            System.arraycopy(data, 0, next, 0, bytePos);
            data = next;
        }

        void writeByte(int b) {
            ensure(1);
            data[bytePos++] = (byte) b;
        }

        void writeBit(int bit) {
            bitAcc = (bitAcc << 1) | (bit & 1);
            bitCount++;
            if (bitCount == 8) {
                writeByte(bitAcc);
                bitAcc = 0;
                bitCount = 0;
            }
        }

        void writeZeros(int count) {
            int rem = count;
            while (rem > 0 && bitCount != 0) {
                writeBit(0);
                rem--;
            }
            int fullBytes = rem >>> 3;
            if (fullBytes > 0) {
                ensure(fullBytes);
                for (int i = 0; i < fullBytes; i++) data[bytePos++] = 0;
                rem &= 7;
            }
            while (rem-- > 0) writeBit(0);
        }

        void writeBits(int value, int count) {
            for (int i = count - 1; i >= 0; i--) {
                writeBit((value >>> i) & 1);
            }
        }

        void alignToByte() {
            if (bitCount > 0) {
                writeByte(bitAcc << (8 - bitCount));
                bitAcc = 0;
                bitCount = 0;
            }
        }
    }
}
