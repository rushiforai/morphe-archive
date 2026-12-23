package app.tikkamasalla.stremio.liveear;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure FLAC frame splitter for the live helper's FLAC queue path (device 2026-11-21:
 * the C2 decoder dies with writeCallback:unexpected when one input buffer holds anything
 * but exactly one whole frame). Finds whole frames in a byte range (sync 0xFFF8/0xFFF9,
 * stream-valid header fields, header CRC-8, frame CRC-16 poly 0x8005 init 0 over the whole
 * frame), locating each end at the first later sync+CRC-8 position whose CRC-16 matches
 * (or the buffer end for the last frame). Search bounded by STREAMINFO max frame size when
 * present, else 20 KB. Non-frame bytes are skipped and counted, never returned.
 */
final class LiveEarFlacFrames {
    private LiveEarFlacFrames() {
    }

    private static final int[] CRC8 = new int[256];
    private static final int[] CRC16 = new int[256];
    private static final int[] SR = {0, 88200, 176400, 192000, 8000, 16000, 22050, 24000,
            32000, 44100, 48000, 96000};

    static {
        for (int i = 0; i < 256; i++) {
            int c = i;
            for (int k = 0; k < 8; k++) c = (c & 0x80) != 0 ? ((c << 1) ^ 0x07) & 0xFF : (c << 1) & 0xFF;
            CRC8[i] = c;
            int w = i << 8;
            for (int k = 0; k < 8; k++) w = (w & 0x8000) != 0 ? ((w << 1) ^ 0x8005) & 0xFFFF : (w << 1) & 0xFFFF;
            CRC16[i] = w;
        }
    }

    static int crc8(byte[] d, int off, int len) {
        int crc = 0;
        for (int i = 0; i < len; i++) crc = CRC8[(crc ^ d[off + i]) & 0xFF];
        return crc;
    }

    static int crc16(byte[] d, int off, int len) {
        int crc = 0;
        for (int i = 0; i < len; i++) crc = ((crc << 8) ^ CRC16[((crc >> 8) ^ d[off + i]) & 0xFF]) & 0xFFFF;
        return crc;
    }

    /** Stream parameters: from STREAMINFO, else target rate/channels; 0 = unknown. */
    static final class Stream {
        final int sampleRate, channels, bps, minBlockSize, maxBlockSize, maxFrameSize;

        Stream(int sampleRate, int channels, int bps, int maxBlockSize, int maxFrameSize) {
            this(sampleRate, channels, bps, 0, maxBlockSize, maxFrameSize);
        }

        Stream(int sampleRate, int channels, int bps, int minBlockSize, int maxBlockSize, int maxFrameSize) {
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.bps = bps;
            this.minBlockSize = minBlockSize;
            this.maxBlockSize = maxBlockSize;
            this.maxFrameSize = maxFrameSize;
        }

        int fixedBlockSize() { return minBlockSize > 0 && minBlockSize == maxBlockSize ? minBlockSize : 0; }
    }

    /** Stream parameters from a 34-byte STREAMINFO, or null when missing/malformed. */
    static Stream fromStreamInfo(byte[] info) {
        if (info == null || info.length != 34) return null;
        int minBlock = ((info[0] & 0xFF) << 8) | (info[1] & 0xFF);
        int maxBlock = ((info[2] & 0xFF) << 8) | (info[3] & 0xFF);
        int maxFrame = ((info[7] & 0xFF) << 16) | ((info[8] & 0xFF) << 8) | (info[9] & 0xFF);
        long packed = 0;
        for (int i = 0; i < 8; i++) packed = (packed << 8) | (info[10 + i] & 0xFF);
        int rate = (int) (packed >>> 44);
        int ch = (int) ((packed >>> 41) & 7) + 1;
        int bps = (int) ((packed >>> 36) & 31) + 1;
        if (rate <= 0 || ch <= 0 || ch > 8 || bps < 4 || bps > 32) return null;
        return new Stream(rate, ch, bps, minBlock, maxBlock, maxFrame);
    }

    /** Stream parameters for a target: STREAMINFO from csd, else target rate/channels. */
    static Stream streamFor(List<byte[]> csd, int sampleRate, int channels) {
        Stream s = fromStreamInfo(LiveEarCodec.flacStreamInfoBytes(csd));
        if (s != null) return s;
        if (sampleRate > 0 || channels > 0) return new Stream(sampleRate, channels, 0, 0, 0);
        return null;
    }

    /** Parsed frame header (headerLen excludes payload; blockSize is in samples). */
    static final class Header {
        int headerLen, blockSize, sampleRate, channels, bps;
        boolean variableBlockSize;
        long codedNumber;

        /** First sample number given the stream's fixed block size (0 = fall back to blockSize). */
        long firstSample(int fixedBlockSize) {
            if (variableBlockSize) return codedNumber;
            int fb = fixedBlockSize > 0 ? fixedBlockSize : blockSize;
            return codedNumber * (long) fb;
        }
    }

    /** Parse and validate the header at pos (end-exclusive); null when invalid. */
    static Header parseHeader(byte[] d, int pos, int end, Stream s) {
        if (d == null || end - pos < 8) return null;
        if ((d[pos] & 0xFF) != 0xFF || (d[pos + 1] & 0xFE) != 0xF8) return null;
        boolean variable = (d[pos + 1] & 0x01) != 0;
        int bs = (d[pos + 2] >> 4) & 0x0F, sr = d[pos + 2] & 0x0F;
        if (bs == 0 || sr == 0x0F) return null;
        int ch = (d[pos + 3] >> 4) & 0x0F, sz = (d[pos + 3] >> 1) & 0x07;
        if (ch > 0x0A || (d[pos + 3] & 0x01) != 0 || sz == 0x03) return null;
        int lead = d[pos + 4] & 0xFF, extra;
        long coded;
        if (lead < 0x80) { extra = 0; coded = lead; }
        else if ((lead & 0xE0) == 0xC0) { extra = 1; coded = lead & 0x1F; }
        else if ((lead & 0xF0) == 0xE0) { extra = 2; coded = lead & 0x0F; }
        else if ((lead & 0xF8) == 0xF0) { extra = 3; coded = lead & 0x07; }
        else if ((lead & 0xFC) == 0xF8) { extra = 4; coded = lead & 0x03; }
        else if ((lead & 0xFE) == 0xFC) { extra = 5; coded = lead & 0x01; }
        else if (lead == 0xFE) { extra = 6; coded = 0L; }
        else return null;
        int p = pos + 5;
        if (p + extra > end) return null;
        for (int i = 0; i < extra; i++) {
            int b = d[p++] & 0xFF;
            if ((b & 0xC0) != 0x80) return null;
            coded = (coded << 6) | (b & 0x3F);
        }
        int blockSize;
        if (bs == 6) {
            if (p >= end) return null;
            blockSize = (d[p++] & 0xFF) + 1;
        } else if (bs == 7) {
            if (p + 1 >= end) return null;
            blockSize = (((d[p] & 0xFF) << 8) | (d[p + 1] & 0xFF)) + 1;
            p += 2;
        } else if (bs == 1) blockSize = 192;
        else if (bs <= 5) blockSize = 576 << (bs - 2);
        else blockSize = 256 << (bs - 8);
        int rate;
        if (sr == 12) {
            if (p >= end) return null;
            rate = (d[p++] & 0xFF) * 1000;
        } else if (sr == 13) {
            if (p + 1 >= end) return null;
            rate = ((d[p] & 0xFF) << 8) | (d[p + 1] & 0xFF);
            p += 2;
        } else if (sr == 14) {
            if (p + 1 >= end) return null;
            rate = (((d[p] & 0xFF) << 8) | (d[p + 1] & 0xFF)) * 10;
            p += 2;
        } else rate = SR[sr];
        if (p >= end) return null;
        if (crc8(d, pos, p - pos) != (d[p] & 0xFF)) return null;
        Header h = new Header();
        h.headerLen = p - pos + 1;
        h.blockSize = blockSize;
        h.variableBlockSize = variable;
        h.codedNumber = coded;
        h.sampleRate = sr == 0 ? (s != null ? s.sampleRate : 0) : rate;
        h.channels = ch <= 7 ? ch + 1 : 2;
        h.bps = sz == 0 ? (s != null ? s.bps : 0) : sz == 1 ? 8 : sz == 2 ? 12
                : sz == 4 ? 16 : sz == 5 ? 20 : sz == 6 ? 24 : 32;
        if (s != null) {
            if (s.sampleRate > 0 && h.sampleRate > 0 && h.sampleRate != s.sampleRate) return null;
            if (s.channels > 0 && h.channels != s.channels) return null;
            if (s.bps > 0 && h.bps > 0 && h.bps != s.bps) return null;
        }
        return h;
    }

    /** One whole checksum-valid frame: offset, length, block size, and sample position. */
    static final class Frame {
        final int off, len, blockSize;
        final boolean variableBlockSize;
        final long codedNumber, firstSample;

        Frame(int off, int len, int blockSize, boolean variableBlockSize, long codedNumber, long firstSample) {
            this.off = off;
            this.len = len;
            this.blockSize = blockSize;
            this.variableBlockSize = variableBlockSize;
            this.codedNumber = codedNumber;
            this.firstSample = firstSample;
        }
    }

    /** Tracks sample-number continuity for one FLAC stream; signals reset on any gap or step back. */
    static final class SequenceTracker {
        private int fixedBlockSize;
        private boolean hasExpected;
        private long expectedSample;

        SequenceTracker() { this(null); }
        SequenceTracker(Stream s) { this.fixedBlockSize = s != null ? s.fixedBlockSize() : 0; }

        long firstSample(boolean variable, long coded, int blockSize) {
            if (variable) return coded;
            if (fixedBlockSize <= 0 && blockSize > 0) fixedBlockSize = blockSize;
            return coded * (long) (fixedBlockSize > 0 ? fixedBlockSize : blockSize);
        }

        long firstSample(Header h) { return firstSample(h.variableBlockSize, h.codedNumber, h.blockSize); }
        long firstSample(Frame f) { return firstSample(f.variableBlockSize, f.codedNumber, f.blockSize); }
        boolean needsReset(long firstSample) { return hasExpected && firstSample != expectedSample; }
        boolean needsReset(Header h) { return needsReset(firstSample(h)); }
        boolean needsReset(Frame f) { return needsReset(firstSample(f)); }
        long expectedSample() { return hasExpected ? expectedSample : -1L; }

        void noteQueued(long firstSample, int blockSize) {
            expectedSample = firstSample + blockSize;
            hasExpected = true;
        }

        void noteQueued(Header h) { noteQueued(firstSample(h), h.blockSize); }
        void noteQueued(Frame f) { noteQueued(firstSample(f), f.blockSize); }
        void reset() { hasExpected = false; expectedSample = 0L; }
    }

    /** Split result: whole frames in order, plus skipped-byte counts. */
    static final class Split {
        final List<Frame> frames = new ArrayList<>();
        int dropped, badCrc;
    }

    /** Split d[off, off+len); non-frame bytes are counted, never returned. */
    static Split split(byte[] d, int off, int len, Stream s) {
        Split out = new Split();
        if (d == null || len <= 0 || off < 0 || off + len > d.length) return out;
        int end = off + len;
        int bound = s != null && s.maxFrameSize > 0 ? Math.min(s.maxFrameSize, 1 << 20) : 20 * 1024;
        int fixedBlock = s != null ? s.fixedBlockSize() : 0;
        int pos = off;
        while (pos < end) {
            boolean sync = end - pos >= 2 && (d[pos] & 0xFF) == 0xFF && (d[pos + 1] & 0xFE) == 0xF8;
            Header h = sync ? parseHeader(d, pos, end, s) : null;
            if (h == null) {
                if (sync) out.badCrc++;
                else out.dropped++;
                pos++;
                continue;
            }
            int limit = Math.min(pos + bound, end), frameEnd = -1;
            int minEnd = Math.max(pos + 9, pos + h.headerLen + 2);
            for (int q = minEnd; q <= limit; q++) {
                if (q < end) {
                    if ((d[q] & 0xFF) != 0xFF || q + 1 >= end || (d[q + 1] & 0xFE) != 0xF8) continue;
                    if (parseHeader(d, q, end, s) == null) continue;
                }
                int want = ((d[q - 2] & 0xFF) << 8) | (d[q - 1] & 0xFF);
                if (crc16(d, pos, q - pos - 2) == want) {
                    frameEnd = q;
                    break;
                }
            }
            if (frameEnd < 0) {
                out.badCrc++;
                pos++;
                continue;
            }
            if (!h.variableBlockSize && fixedBlock <= 0) fixedBlock = h.blockSize;
            out.frames.add(new Frame(pos, frameEnd - pos, h.blockSize,
                    h.variableBlockSize, h.codedNumber, h.firstSample(fixedBlock)));
            pos = frameEnd;
        }
        return out;
    }

    /** Timestamp advance for one frame: block size in samples at the stream rate. */
    static long frameDurationUs(int blockSize, int rate) {
        return blockSize > 0 && rate > 0 ? (long) blockSize * 1000000L / rate : 0;
    }
}
