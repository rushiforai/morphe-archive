package app.tikkamasalla.stremio.oneahead;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * SP-314 compact theme fingerprint (.tfc): the live matcher's OWN band features of a theme, stored instead of PCM.
 *
 * What is stored: the pre-centred frame summaries {@link FrameSummaries#preCentred} of the prepared core
 * ({@link OneAheadThemeMatcher#prep}), i.e. 12 log band energies 80-1500 Hz per 64 ms frame with the frame's own mean
 * removed, kept every {@code stride}-th 20 ms frame and quantized to {@code bits} bits with one step per file (default:
 * every frame, 3 bits: the measured pick, tfpc-eval REPORT; 25 frames/s lost 9-12 of 145 PAL openings). Speed 1
 * (0.95904, PAL) is either stored the same way or, when absent, derived at load by warping the speed-0 frames in time
 * and band position ({@link #warp}). The loader interpolates the kept frames back to the 20 ms grid, so the matcher
 * ({@link ThemeLive} on {@link ThemeLive.Clip#compact}) runs its own band maths unchanged.
 *
 * Why it cannot be played back: no phase, no waveform; 12 overlapping bands of about 4 semitones each between
 * 80 and 1500 Hz (nothing above 1500 Hz, no harmonics, no note-level pitch); each frame's loudness is removed (no
 * dynamics); 50 frame summaries/s (64 ms windows) of 3 bits per value. The best inverse is 12-band shaped noise at a
 * constant level: rhythm survives, melody, harmony, timbre, voices and loudness do not.
 */
final class ThemeCompact {
    static final int MAGIC = 0x54464331; // "TFC1"
    static final int VERSION = 1;
    /** Owner cap per show. */
    static final int MAX_BYTES = 25 * 1024;

    private ThemeCompact() {}

    /** Encoding choices (the defaults are the measured pick, see tfpc-eval REPORT). */
    static final class Opts {
        int stride = 1;
        int bits = 3;
        boolean bothSpeeds;
        boolean deflate = true;
        /** Quantization range: this quantile of |value| maps to the top level (outliers clip). */
        double clipQ = 0.995;

        Opts() {}

        Opts(int stride, int bits, boolean bothSpeeds) { this.stride = stride; this.bits = bits; this.bothSpeeds = bothSpeeds; }

        @Override public String toString() { return "s" + stride + "b" + bits + (bothSpeeds ? "x2" : "x1") + (deflate ? "z" : ""); }
    }

    /** The matcher's own clip features of one prepared core: centred(framesOf(thp)) == FrameSummaries.featsRaw(thp). */
    static FrameSummaries.Frames framesOf(float[] thp) {
        int t = ThemeCoarse.frameCount(thp == null ? 0 : thp.length);
        return FrameSummaries.preCentred(ThemeCoarse.frameEnergies(thp), t);
    }

    /**
     * Encodes within the owner's per-show cap: the given options first, then one bit fewer per value (down to 2),
     * then a coarser frame stride, until the file fits MAX_BYTES. Returns null when nothing fits (never seen: a
     * 135 s theme at stride 1 / 3 bits is about 24 KB before deflate).
     */
    static byte[] encodeFit(ThemeLive.Clip c, Opts o) throws IOException {
        Opts t = new Opts(o.stride, o.bits, o.bothSpeeds);
        t.deflate = o.deflate;
        t.clipQ = o.clipQ;
        while (true) {
            byte[] b = encode(c, t);
            if (b.length <= MAX_BYTES) return b;
            if (t.bits > 2) t.bits--;
            else if (t.stride < 8) { t.stride++; t.bits = o.bits; }
            else return null;
        }
    }

    /** Encodes a PCM clip (thp of both speeds is built if needed). */
    static byte[] encode(ThemeLive.Clip c, Opts o) throws IOException {
        float[] t0 = c.thp(0);
        FrameSummaries.Frames f0 = framesOf(t0), f1 = null;
        boolean ok1 = Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[1]); // Sp59: no copy at a speed the clamp refuses
        int len0 = t0.length, len1 = ok1 ? Math.max(1, (int) (len0 * OneAheadThemeMatcher.SPEEDS[1])) : 0;
        if (o.bothSpeeds && ok1) {
            float[] t1 = c.thp(1);
            f1 = framesOf(t1);
            len1 = t1.length;
        }
        return encode(c.lead, c.trail, f0, len0, f1, len1, o);
    }

    static byte[] encode(int lead, int trail, FrameSummaries.Frames f0, int len0, FrameSummaries.Frames f1, int len1, Opts o)
            throws IOException {
        if (o.stride < 1 || o.stride > 8 || o.bits < 2 || o.bits > 8) throw new IOException("bad opts");
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bo);
        out.writeInt(MAGIC);
        out.writeByte(VERSION);
        out.writeByte((f1 != null ? 1 : 0) | (o.deflate ? 2 : 0));
        out.writeByte(ThemeCoarse.B);
        out.writeShort(ThemeCoarse.HOP);
        out.writeByte(o.stride);
        out.writeByte(o.bits);
        out.writeInt(lead);
        out.writeInt(trail);
        out.writeInt(len0);
        out.writeInt(len1);
        writeSpeed(out, f0, o);
        if (f1 != null) writeSpeed(out, f1, o);
        out.flush();
        return bo.toByteArray();
    }

    /** Frame indices kept for t frames at this stride: 0, s, 2s, ... and always the last frame. */
    static int[] keptRows(int t, int stride) {
        if (t <= 0) return new int[0];
        int j = (t - 1 + stride - 1) / stride + 1;
        int[] r = new int[j];
        for (int i = 0; i < j; i++) r[i] = Math.min(i * stride, t - 1);
        return r;
    }

    /** Quantization step for these frames: the clipQ quantile of |d| sits at the top level. */
    static float stepOf(FrameSummaries.Frames f, int[] rows, Opts o) {
        int b = ThemeCoarse.B, n = rows.length * b;
        if (n == 0) return 1f;
        float[] a = new float[n];
        for (int i = 0; i < rows.length; i++)
            for (int k = 0; k < b; k++) a[i * b + k] = Math.abs(f.d[rows[i] * b + k]);
        java.util.Arrays.sort(a);
        float q = a[Math.min(n - 1, (int) Math.floor(o.clipQ * (n - 1)))];
        int qmax = (1 << (o.bits - 1)) - 1;
        float s = q / (qmax + 0.5f);
        return s > 1e-6f ? s : 1e-3f;
    }

    private static void writeSpeed(DataOutputStream out, FrameSummaries.Frames f, Opts o) throws IOException {
        int b = ThemeCoarse.B;
        int[] rows = keptRows(f.t, o.stride);
        float step = stepOf(f, rows, o);
        int qmax = (1 << (o.bits - 1)) - 1, off = 1 << (o.bits - 1);
        BitWriter bw = new BitWriter(rows.length * b * o.bits / 8 + 2);
        for (int r : rows)
            for (int k = 0; k < b; k++) {
                int q = Math.round(f.d[r * b + k] / step);
                if (q > qmax) q = qmax;
                else if (q < -qmax) q = -qmax;
                bw.put(q + off, o.bits);
            }
        byte[] raw = bw.bytes();
        byte[] pay = o.deflate ? deflate(raw) : raw;
        out.writeInt(f.t);
        out.writeFloat(step);
        out.writeInt(raw.length);
        out.writeInt(pay.length);
        out.write(pay);
    }

    /** Decodes a .tfc into a compact matcher clip; null on any format error. */
    static ThemeLive.Clip decode(byte[] data, String id) {
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
            if (in.readInt() != MAGIC || in.readUnsignedByte() != VERSION) return null;
            int flags = in.readUnsignedByte();
            if (in.readUnsignedByte() != ThemeCoarse.B || in.readUnsignedShort() != ThemeCoarse.HOP) return null;
            int stride = in.readUnsignedByte(), bits = in.readUnsignedByte();
            if (stride < 1 || stride > 8 || bits < 2 || bits > 8) return null;
            int lead = in.readInt(), trail = in.readInt(), len0 = in.readInt(), len1 = in.readInt();
            int maxLen = 600 * OneAheadThemeMatcher.SR; // no theme is longer; also bounds the PAL warp and every allocation below
            if (lead < 0 || trail < 0 || len0 < 0 || len1 < 0 || len0 > maxLen || len1 > maxLen) return null;
            boolean defl = (flags & 2) != 0;
            FrameSummaries.Frames f0 = readSpeed(in, stride, bits, defl, len0);
            if (f0 == null) return null;
            boolean ok1 = Sp59Tempo.rescaleOk(OneAheadThemeMatcher.SPEEDS[1]); // Sp59: that speed's copy is not used when refused
            FrameSummaries.Frames f1 = (flags & 1) != 0 ? readSpeed(in, stride, bits, defl, len1)
                    : ok1 ? warp(f0, len1, OneAheadThemeMatcher.SPEEDS[1]) : null;
            if ((((flags & 1) != 0 || ok1) && f1 == null) || in.read() != -1) return null; // (review) stored frames that fail are always refused
            return ThemeLive.Clip.compact(id, lead, trail, f0, ok1 ? f1 : null, len0, ok1 ? len1 : 0);
        } catch (Exception bad) {
            return null;
        }
    }

    private static FrameSummaries.Frames readSpeed(DataInputStream in, int stride, int bits, boolean defl, int len)
            throws IOException {
        int t = in.readInt();
        float step = in.readFloat();
        int rawLen = in.readInt(), payLen = in.readInt();
        if (t != ThemeCoarse.frameCount(len) || t <= 0 || !(step > 0) || Float.isInfinite(step) || rawLen < 0 || payLen < 0)
            return null;
        // the sizes follow from t, stride and bits: refuse a lying header before allocating anything from it
        int[] rows = keptRows(t, stride);
        long need = ((long) rows.length * ThemeCoarse.B * bits + 7) / 8;
        if (rawLen != need || payLen > (defl ? need + (need >> 3) + 64 : need) || (!defl && payLen != need)) return null;
        byte[] pay = new byte[payLen];
        in.readFully(pay);
        byte[] raw = defl ? inflate(pay, rawLen) : pay;
        if (raw == null || raw.length != rawLen) return null;
        int b = ThemeCoarse.B, off = 1 << (bits - 1);
        BitReader br = new BitReader(raw);
        float[] kept = new float[rows.length * b];
        for (int i = 0; i < kept.length; i++) kept[i] = (br.get(bits) - off) * step;
        float[] d = new float[t * b];
        if (rows.length == 1) System.arraycopy(kept, 0, d, 0, b); // t == 1
        for (int i = 0; i + 1 < rows.length; i++) { // kept rows strictly increase (keptRows)
            int r0 = rows[i], r1 = rows[i + 1];
            for (int f = r0; f <= r1; f++) {
                double w = (f - r0) / (double) (r1 - r0);
                for (int k = 0; k < b; k++) {
                    double v0 = kept[i * b + k], v1 = kept[(i + 1) * b + k];
                    d[f * b + k] = (float) (v0 + w * (v1 - v0));
                }
            }
        }
        reframe(d, t);
        return new FrameSummaries.Frames(d, new float[t], t);
    }

    /** Re-removes each frame's mean across bands (quantization and interpolation leave a small residue). */
    static void reframe(float[] d, int t) {
        int b = ThemeCoarse.B;
        for (int f = 0; f < t; f++) {
            double m = 0;
            for (int k = 0; k < b; k++) m += d[f * b + k];
            m /= b;
            for (int k = 0; k < b; k++) d[f * b + k] -= (float) m;
        }
    }

    /**
     * Speed-sp frames from speed-1.0 frames, the way OneAheadThemeMatcher.resample(core, sp) then prep moves them:
     * output sample j is source sample j / sp, so output frame g (centre g*HOP + WIN/2) reads source time
     * (g*HOP + WIN/2) / sp and output band b reads the source band at log position b + ln(sp) / ln(r), r the band ratio.
     */
    static FrameSummaries.Frames warp(FrameSummaries.Frames f, int lenOut, double sp) {
        int b = ThemeCoarse.B, tOut = ThemeCoarse.frameCount(lenOut);
        if (f == null || f.t <= 0 || tOut <= 0) return null;
        double r = Math.pow(ThemeCoarse.F1 / ThemeCoarse.F0, 1.0 / (2 * b));
        double shift = Math.log(sp) / Math.log(r);
        float[] d = new float[tOut * b];
        float[] row = new float[b];
        for (int g = 0; g < tOut; g++) {
            double src = ((g * ThemeCoarse.HOP + ThemeCoarse.WIN / 2.0) / sp - ThemeCoarse.WIN / 2.0) / ThemeCoarse.HOP;
            if (src < 0) src = 0;
            if (src > f.t - 1) src = f.t - 1;
            int s0 = (int) Math.floor(src), s1 = Math.min(f.t - 1, s0 + 1);
            double w = src - s0;
            for (int k = 0; k < b; k++) row[k] = (float) (f.d[s0 * b + k] + w * (f.d[s1 * b + k] - f.d[s0 * b + k]));
            for (int k = 0; k < b; k++) {
                double pos = k + shift;
                if (pos < 0) pos = 0;
                if (pos > b - 1) pos = b - 1;
                int p0 = (int) Math.floor(pos), p1 = Math.min(b - 1, p0 + 1);
                double u = pos - p0;
                d[g * b + k] = (float) (row[p0] + u * (row[p1] - row[p0]));
            }
        }
        reframe(d, tOut);
        return new FrameSummaries.Frames(d, new float[tOut], tOut);
    }

    static byte[] deflate(byte[] raw) {
        java.util.zip.Deflater z = new java.util.zip.Deflater(9, true);
        try {
            z.setInput(raw);
            z.finish();
            ByteArrayOutputStream bo = new ByteArrayOutputStream(raw.length / 2 + 16);
            byte[] buf = new byte[8192];
            while (!z.finished()) {
                int n = z.deflate(buf);
                bo.write(buf, 0, n);
            }
            return bo.toByteArray();
        } finally {
            z.end();
        }
    }

    static byte[] inflate(byte[] pay, int rawLen) {
        java.util.zip.Inflater z = new java.util.zip.Inflater(true);
        try {
            z.setInput(pay);
            byte[] out = new byte[rawLen];
            int n = 0;
            while (n < rawLen) {
                int k = z.inflate(out, n, rawLen - n);
                if (k == 0 && (z.finished() || z.needsInput() || z.needsDictionary())) break;
                n += k;
            }
            return n == rawLen ? out : null;
        } catch (java.util.zip.DataFormatException bad) {
            return null;
        } finally {
            z.end();
        }
    }

    static final class BitWriter {
        private byte[] a;
        private long pos;
        BitWriter(int cap) { a = new byte[Math.max(cap, 4)]; }
        void put(int v, int bits) {
            for (int i = bits - 1; i >= 0; i--) {
                int byteIx = (int) (pos >>> 3);
                if (byteIx >= a.length) a = java.util.Arrays.copyOf(a, a.length * 2);
                if (((v >>> i) & 1) != 0) a[byteIx] |= (byte) (0x80 >>> (pos & 7));
                pos++;
            }
        }
        byte[] bytes() { return java.util.Arrays.copyOf(a, (int) ((pos + 7) >>> 3)); }
    }

    static final class BitReader {
        private final byte[] a;
        private long pos;
        BitReader(byte[] a) { this.a = a; }
        int get(int bits) {
            int v = 0;
            for (int i = 0; i < bits; i++) {
                int bit = (a[(int) (pos >>> 3)] >>> (7 - (pos & 7))) & 1;
                v = (v << 1) | bit;
                pos++;
            }
            return v;
        }
    }
}
