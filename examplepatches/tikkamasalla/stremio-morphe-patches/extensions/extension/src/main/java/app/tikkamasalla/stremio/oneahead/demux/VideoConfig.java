package app.tikkamasalla.stremio.oneahead.demux;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Video codec-private parsing (avcC/hvcC) and length-prefixed to Annex-B conversion.
 * Pure Java, PC-testable. Container facts: MKV CodecPrivate and MP4 stsd avcC/hvcC hold
 * SPS/PPS (and VPS for HEVC) per ISO 14496-15; frame NALs are big-endian length-prefixed,
 * not Annex-B. Annex-B streams (start code at pos 0) pass through unchanged.
 */
public final class VideoConfig {
    private VideoConfig() {
    }

    /** Parsed avcC: SPS/PPS NALs (raw, no start codes) plus NAL length size in bytes. */
    public static final class AvcC {
        public final List<byte[]> sps = new ArrayList<byte[]>();
        public final List<byte[]> pps = new ArrayList<byte[]>();
        public final int nalLengthSize;
        AvcC(int nalLengthSize) {
            this.nalLengthSize = nalLengthSize;
        }
    }

    /** Parsed hvcC: VPS/SPS/PPS NALs (raw) plus NAL length size in bytes. */
    public static final class HvcC {
        public final List<byte[]> vps = new ArrayList<byte[]>();
        public final List<byte[]> sps = new ArrayList<byte[]>();
        public final List<byte[]> pps = new ArrayList<byte[]>();
        public final int nalLengthSize;
        HvcC(int nalLengthSize) {
            this.nalLengthSize = nalLengthSize;
        }
    }

    /** Parses ISO 14496-15 avcC; null when malformed. */
    public static AvcC parseAvcC(byte[] b) {
        if (b == null || b.length < 7) {
            return null;
        }
        try {
            if ((b[0] & 0xFF) != 1) {
                return null;
            }
            int nalLen = (b[4] & 0x03) + 1;
            if (nalLen != 1 && nalLen != 2 && nalLen != 4) {
                return null;
            }
            AvcC out = new AvcC(nalLen);
            int p = 5;
            int numSps = b[p++] & 0x1F;
            for (int i = 0; i < numSps; i++) {
                if (p + 2 > b.length) {
                    return null;
                }
                int len = ((b[p] & 0xFF) << 8) | (b[p + 1] & 0xFF);
                p += 2;
                if (len <= 0 || p + len > b.length) {
                    return null;
                }
                byte[] nal = new byte[len];
                System.arraycopy(b, p, nal, 0, len);
                p += len;
                out.sps.add(nal);
            }
            if (p + 1 > b.length) {
                return null;
            }
            int numPps = b[p++] & 0xFF;
            for (int i = 0; i < numPps; i++) {
                if (p + 2 > b.length) {
                    return null;
                }
                int len = ((b[p] & 0xFF) << 8) | (b[p + 1] & 0xFF);
                p += 2;
                if (len <= 0 || p + len > b.length) {
                    return null;
                }
                byte[] nal = new byte[len];
                System.arraycopy(b, p, nal, 0, len);
                p += len;
                out.pps.add(nal);
            }
            if (out.sps.isEmpty() || out.pps.isEmpty()) {
                return null;
            }
            return out;
        } catch (ArrayIndexOutOfBoundsException bad) {
            return null;
        }
    }

    /** Parses ISO 14496-15 hvcC; null when malformed. */
    public static HvcC parseHvcC(byte[] b) {
        if (b == null || b.length < 23) {
            return null;
        }
        try {
            if ((b[0] & 0xFF) != 1) {
                return null;
            }
            int nalLen = (b[21] & 0x03) + 1;
            if (nalLen != 1 && nalLen != 2 && nalLen != 4) {
                return null;
            }
            HvcC out = new HvcC(nalLen);
            int numArrays = b[22] & 0xFF;
            int p = 23;
            for (int a = 0; a < numArrays; a++) {
                if (p + 3 > b.length) {
                    return null;
                }
                int type = b[p] & 0x3F;
                int count = ((b[p + 1] & 0xFF) << 8) | (b[p + 2] & 0xFF);
                p += 3;
                for (int i = 0; i < count; i++) {
                    if (p + 2 > b.length) {
                        return null;
                    }
                    int len = ((b[p] & 0xFF) << 8) | (b[p + 1] & 0xFF);
                    p += 2;
                    if (len <= 0 || p + len > b.length) {
                        return null;
                    }
                    byte[] nal = new byte[len];
                    System.arraycopy(b, p, nal, 0, len);
                    p += len;
                    if (type == 32) {
                        out.vps.add(nal);
                    } else if (type == 33) {
                        out.sps.add(nal);
                    } else if (type == 34) {
                        out.pps.add(nal);
                    }
                }
            }
            if (out.sps.isEmpty()) {
                return null;
            }
            return out;
        } catch (ArrayIndexOutOfBoundsException bad) {
            return null;
        }
    }

    /** Annex-B buffer: 00 00 00 01 + raw NAL. */
    static byte[] annexB(byte[] nal) {
        byte[] out = new byte[nal.length + 4];
        out[0] = 0;
        out[1] = 0;
        out[2] = 0;
        out[3] = 1;
        System.arraycopy(nal, 0, out, 4, nal.length);
        return out;
    }

    /** Concatenates Annex-B NALs in order. */
    static byte[] joinAnnexB(List<byte[]> nals) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] nal : nals) {
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(1);
            out.write(nal, 0, nal.length);
        }
        return out.toByteArray();
    }

    /**
     * csd-0 (SPS) and csd-1 (PPS) for AVC in Annex-B; null when avcC is bad.
     * Android decoders expect SPS and PPS separately (csd-0 / csd-1).
     */
    public static byte[][] csdFromAvcC(byte[] avcC) {
        AvcC c = parseAvcC(avcC);
        if (c == null) {
            return null;
        }
        return new byte[][]{joinAnnexB(c.sps), joinAnnexB(c.pps)};
    }

    /**
     * csd-0 for HEVC in Annex-B (VPS+SPS+PPS in order); null when hvcC is bad.
     */
    public static byte[][] csdFromHvcC(byte[] hvcC) {
        HvcC c = parseHvcC(hvcC);
        if (c == null) {
            return null;
        }
        List<byte[]> all = new ArrayList<byte[]>();
        all.addAll(c.vps);
        all.addAll(c.sps);
        all.addAll(c.pps);
        return new byte[][]{joinAnnexB(all)};
    }

    /** True when the sample already starts with an Annex-B start code. */
    public static boolean isAnnexB(byte[] sample) {
        if (sample == null || sample.length < 3) {
            return false;
        }
        if (sample[0] == 0 && sample[1] == 0) {
            if (sample[2] == 1) {
                return true;
            }
            if (sample.length >= 4 && sample[2] == 0 && sample[3] == 1) {
                return true;
            }
        }
        return false;
    }

    /** Reads one big-endian NAL length of the given size; -1 when it overruns. */
    static int readLen(byte[] b, int p, int size) {
        if (p < 0 || size <= 0 || p + size > b.length) {
            return -1;
        }
        int v = 0;
        for (int i = 0; i < size; i++) {
            v = (v << 8) | (b[p + i] & 0xFF);
        }
        return v;
    }

    /**
     * Converts length-prefixed NALs to Annex-B. Annex-B input passes through unchanged.
     * Returns null when a length overruns (caller falls back or fails the frame).
     */
    public static byte[] toAnnexB(byte[] sample, int nalLengthSize) {
        if (sample == null) {
            return null;
        }
        if (isAnnexB(sample)) {
            return sample;
        }
        if (nalLengthSize != 1 && nalLengthSize != 2 && nalLengthSize != 4) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(sample.length + 16);
        int p = 0;
        while (p + nalLengthSize <= sample.length) {
            int len = readLen(sample, p, nalLengthSize);
            p += nalLengthSize;
            if (len <= 0 || p + len > sample.length) {
                return null;
            }
            out.write(0);
            out.write(0);
            out.write(0);
            out.write(1);
            out.write(sample, p, len);
            p += len;
        }
        if (p != sample.length) {
            return null;
        }
        return out.toByteArray();
    }

    /**
     * 8-bit luma from a P010 16-bit little-endian sample: the value lives in the upper
     * bits, so the high byte is the 8-bit value (low byte holds the 2 LSBs).
     */
    public static int p010ToY(byte low, byte high) {
        return high & 0xFF;
    }
}
