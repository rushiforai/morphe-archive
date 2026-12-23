package app.tikkamasalla.stremio.oneahead;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.zip.CRC32;

/**
 * SP-312: Compact (~4 KB) audio-proof cross-release anchor.
 * Stores two non-reconstructable 1 kHz 4-bit quantized edge fingerprints (start edge + end edge)
 * of a verified episode intro. When any other release of the same episode (e.g., 4K remux vs
 * 1080p WEB-DL, shifted by recaps or studio logos) is opened, dual-edge FFT normalized
 * cross-correlation locks both edges independently in ~15 ms with zero neighbor downloads.
 *
 * <p>No URLs, titles, or tokens are ever written; filenames are truncated SHA-256 hashes of
 * the episode videoId, and every anchor carries a trailing CRC32 checksum.
 */
public final class AudioAnchor {
    static final int SR = 1000;                      // 4x decimated from Track.SR (4000 Hz)
    static final int DECIM = Track.SR / SR;          // 4
    static final double EDGE_MAX_SEC = 4.0;
    static final double EDGE_MIN_SEC = 2.0;
    static final double MIN_INTRO_SEC = 10.0;
    static final double MAX_INTRO_SEC = 180.0;
    static final double MAX_TARGET_HEAD_SEC = 600.0;
    static final double MIN_PEAK = 0.50;
    static final double MIN_PSR = 1.60;
    static final double MAX_EDGE_DISAGREE_SEC = 0.35;
    static final double MAX_SHIFT_SEC = 180.0;
    static final int EXCLUDE_RADIUS_SAMPLES = (int) (1.5 * SR);
    static final int MAX_ANCHOR_BYTES = 65_536;
    static final int DEFAULT_MAX_ANCHORS = 128;

    private static final int MAGIC = 0x53503332;       // "SP32"
    private static final byte VERSION = 1;

    private AudioAnchor() {}

    public static final class Anchor {
        public final float introStartSec;
        public final float introEndSec;
        public final float durationSec;
        public final int sr;
        public final int nStart;
        public final int nEnd;
        final byte[] startQ4;
        final byte[] endQ4;
        public final int sizeBytes;

        Anchor(float introStartSec, float introEndSec, float durationSec, int sr,
               int nStart, int nEnd, byte[] startQ4, byte[] endQ4, int sizeBytes) {
            this.introStartSec = introStartSec;
            this.introEndSec = introEndSec;
            this.durationSec = durationSec;
            this.sr = sr;
            this.nStart = nStart;
            this.nEnd = nEnd;
            this.startQ4 = startQ4;
            this.endQ4 = endQ4;
            this.sizeBytes = sizeBytes;
        }
    }

    public static final class Match {
        public final double startSec;
        public final double endSec;
        public final double shiftSec;
        public final double startNcc;
        public final double endNcc;
        public final double startPsr;
        public final double endPsr;
        public final int anchorBytes;

        Match(double startSec, double endSec, double shiftSec,
              double startNcc, double endNcc, double startPsr, double endPsr, int anchorBytes) {
            this.startSec = startSec;
            this.endSec = endSec;
            this.shiftSec = shiftSec;
            this.startNcc = startNcc;
            this.endNcc = endNcc;
            this.startPsr = startPsr;
            this.endPsr = endPsr;
            this.anchorBytes = anchorBytes;
        }

        @Override
        public String toString() {
            return String.format(Locale.US,
                    "start=%.2f end=%.2f shift=%.2f sncc=%.2f encc=%.2f psr=%.1f/%.1f anc_b=%d",
                    startSec, endSec, shiftSec, startNcc, endNcc, startPsr, endPsr, anchorBytes);
        }
    }

    /** Downsamples Track (4 kHz) by 4x boxcar average to 1 kHz float[]. */
    private static float[] downsample1k(Track head, int maxSamples1k) {
        if (head == null || head.n < DECIM) return null;
        int m = Math.min(head.n / DECIM, maxSamples1k);
        if (m <= 0) return null;
        float[] out = new float[m];
        for (int i = 0; i < m; i++) {
            int base = i * DECIM;
            out[i] = 0.25f * (head.at(base) + head.at(base + 1) + head.at(base + 2) + head.at(base + 3));
        }
        return out;
    }

    /** Quantizes float[off..off+len) to zero-mean 4-bit signed (-7..+7), packed 2 samples/byte. Null on silence. */
    private static byte[] quantizePack4(float[] sig, int off, int len) {
        if (sig == null || off < 0 || len <= 0 || off + len > sig.length) return null;
        double sum = 0.0;
        for (int i = 0; i < len; i++) sum += sig[off + i];
        double mean = sum / len;
        double sq = 0.0;
        for (int i = 0; i < len; i++) {
            double d = sig[off + i] - mean;
            sq += d * d;
        }
        double std = Math.sqrt(sq / len);
        if (!Double.isFinite(std) || std < 1e-4) return null;
        double scale = 7.0 / (2.5 * std);
        byte[] packed = new byte[(len + 1) >>> 1];
        for (int i = 0; i < len; i++) {
            int q = (int) Math.round((sig[off + i] - mean) * scale);
            if (q > 7) q = 7;
            else if (q < -7) q = -7;
            int nib = (q + 8) & 0x0F; // biased 1..15
            int idx = i >>> 1;
            if ((i & 1) == 0) packed[idx] = (byte) (nib << 4);
            else packed[idx] |= (byte) nib;
        }
        return packed;
    }

    /** Unpacks biased 4-bit edge samples into a zero-mean, unit-L2-norm float[fftN] array. */
    private static float[] unpackUnit(byte[] packed, int len, int fftN) {
        if (packed == null || len <= 0 || packed.length < ((len + 1) >>> 1)) return null;
        float[] out = new float[fftN];
        double sum = 0.0;
        for (int i = 0; i < len; i++) {
            int b = packed[i >>> 1] & 0xFF;
            int nib = (i & 1) == 0 ? (b >>> 4) : (b & 0x0F);
            float v = (float) (nib - 8);
            out[i] = v;
            sum += v;
        }
        double mean = sum / len;
        double sq = 0.0;
        for (int i = 0; i < len; i++) {
            double d = out[i] - mean;
            out[i] = (float) d;
            sq += d * d;
        }
        double norm = Math.sqrt(sq);
        if (!Double.isFinite(norm) || norm < 1e-6) return null;
        float inv = (float) (1.0 / norm);
        for (int i = 0; i < len; i++) out[i] *= inv;
        return out;
    }

    /** Encodes a compact (~4 KB) dual-edge anchor for a verified intro on {@code head}, or null if invalid/silent. */
    public static Anchor encode(Track head, double introStartSec, double introEndSec, double durationSec) {
        if (head == null || !Double.isFinite(introStartSec) || !Double.isFinite(introEndSec)) return null;
        double introLen = introEndSec - introStartSec;
        if (introLen < MIN_INTRO_SEC || introLen > MAX_INTRO_SEC) return null;
        double headEnd = head.offset + head.n / (double) Track.SR;
        if (introStartSec < head.offset - 0.05 || introEndSec > headEnd + 0.05) return null;

        double edgeSec = Math.min(EDGE_MAX_SEC, introLen * 0.45);
        if (edgeSec < EDGE_MIN_SEC) return null;

        int max1k = (int) Math.ceil(MAX_TARGET_HEAD_SEC * SR);
        float[] sig = downsample1k(head, max1k);
        if (sig == null) return null;
        double sigEnd = head.offset + sig.length / (double) SR;
        if (introEndSec > sigEnd + 0.05) return null;

        int nEdge = (int) Math.round(edgeSec * SR);
        int sOff = (int) Math.round((introStartSec - head.offset) * SR);
        int eOff = (int) Math.round((introEndSec - edgeSec - head.offset) * SR);
        if (sOff < 0) sOff = 0;
        if (eOff + nEdge > sig.length) eOff = sig.length - nEdge;
        if (sOff + nEdge > sig.length || eOff < 0 || eOff < sOff + nEdge) return null;

        byte[] sQ4 = quantizePack4(sig, sOff, nEdge);
        byte[] eQ4 = quantizePack4(sig, eOff, nEdge);
        if (sQ4 == null || eQ4 == null) return null;

        float durF = (durationSec > 0 && Double.isFinite(durationSec)) ? (float) durationSec : 0f;
        int totalBytes = 27 + sQ4.length + eQ4.length;
        return new Anchor((float) introStartSec, (float) introEndSec, durF, SR,
                nEdge, nEdge, sQ4, eQ4, totalBytes);
    }

    public static byte[] serialize(Anchor a) throws IOException {
        if (a == null) throw new IOException("null anchor");
        ByteArrayOutputStream bos = new ByteArrayOutputStream(a.sizeBytes);
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeInt(MAGIC);
        dos.writeByte(VERSION);
        dos.writeFloat(a.introStartSec);
        dos.writeFloat(a.introEndSec);
        dos.writeFloat(a.durationSec);
        dos.writeShort(a.sr);
        dos.writeShort(a.nStart);
        dos.writeShort(a.nEnd);
        dos.write(a.startQ4);
        dos.write(a.endQ4);
        dos.flush();
        byte[] payload = bos.toByteArray();
        CRC32 crc = new CRC32();
        crc.update(payload);
        dos.writeInt((int) crc.getValue());
        dos.flush();
        return bos.toByteArray();
    }

    public static Anchor deserialize(byte[] data) {
        if (data == null || data.length < 27 || data.length > MAX_ANCHOR_BYTES) return null;
        try {
            int payloadLen = data.length - 4;
            CRC32 crc = new CRC32();
            crc.update(data, 0, payloadLen);
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
            if (dis.readInt() != MAGIC) return null;
            if (dis.readByte() != VERSION) return null;
            float s = dis.readFloat();
            float e = dis.readFloat();
            float dur = dis.readFloat();
            int sr = dis.readUnsignedShort();
            int nS = dis.readUnsignedShort();
            int nE = dis.readUnsignedShort();
            if (sr != SR || !Float.isFinite(s) || !Float.isFinite(e) || !Float.isFinite(dur) || s < 0f || dur < 0f) return null;
            if (e - s < MIN_INTRO_SEC || e - s > MAX_INTRO_SEC) return null;
            int minS = (int) Math.round(EDGE_MIN_SEC * SR);
            int maxS = (int) Math.round(EDGE_MAX_SEC * SR);
            if (nS < minS || nS > maxS || nE < minS || nE > maxS) return null;
            int bS = (nS + 1) >>> 1;
            int bE = (nE + 1) >>> 1;
            if (23 + bS + bE + 4 != data.length) return null;
            byte[] sQ4 = new byte[bS];
            byte[] eQ4 = new byte[bE];
            dis.readFully(sQ4);
            dis.readFully(eQ4);
            int storedCrc = dis.readInt();
            if (storedCrc != (int) crc.getValue()) return null;
            return new Anchor(s, e, dur, sr, nS, nE, sQ4, eQ4, data.length);
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private static final class EdgeLock {
        final int bestK;
        final double peak;
        final double psr;
        EdgeLock(int bestK, double peak, double psr) {
            this.bestK = bestK;
            this.peak = peak;
            this.psr = psr;
        }
    }

    private static EdgeLock matchEdge(Rfft fft, float[] specT, double[] prefSum, double[] prefSq,
                                      int m, byte[] packedEdge, int len) {
        int n = fft.n;
        float[] edge = unpackUnit(packedEdge, len, n);
        if (edge == null) return null;
        fft.forward(edge);
        // Z = specT * conj(edge) in packed Rfft layout
        float[] z = new float[n];
        z[0] = specT[0] * edge[0];
        z[1] = specT[1] * edge[1];
        for (int k = 1, h = n >>> 1; k < h; k++) {
            int i = k << 1;
            float xr = specT[i], xi = specT[i + 1];
            float yr = edge[i], yi = edge[i + 1];
            z[i] = xr * yr + xi * yi;
            z[i + 1] = xi * yr - xr * yi;
        }
        fft.inverse(z);

        int valid = m - len + 1;
        if (valid <= 0) return null;
        float[] nccs = new float[valid];
        int bestK = -1;
        double bestNcc = -2.0;
        double minVar = 1e-5 * len;
        for (int k = 0; k < valid; k++) {
            double s1 = prefSum[k + len] - prefSum[k];
            double s2 = prefSq[k + len] - prefSq[k];
            double var = s2 - (s1 * s1) / len;
            double v = var > minVar ? (z[k] / Math.sqrt(var)) : 0.0;
            if (!Double.isFinite(v)) v = 0.0;
            nccs[k] = (float) v;
            if (v > bestNcc) {
                bestNcc = v;
                bestK = k;
            }
        }
        if (bestK < 0) return null;
        double peak2 = 0.0;
        for (int k = 0; k < valid; k++) {
            if (Math.abs(k - bestK) < EXCLUDE_RADIUS_SAMPLES) continue;
            if (nccs[k] > peak2) peak2 = nccs[k];
        }
        double psr = bestNcc / Math.max(0.05, peak2);
        return new EdgeLock(bestK, bestNcc, psr);
    }

    /**
     * Aligns {@code anchor} onto {@code targetHead} using dual-edge FFT normalized cross-correlation.
     * Requires both edges to peak strongly, stand clear of sidelobes, and agree on the same release shift.
     * Returns null on any ambiguity or mismatch (zero story cuts).
     */
    public static Match align(Track targetHead, Anchor anchor) {
        if (targetHead == null || anchor == null || anchor.sr != SR) return null;
        int max1k = (int) Math.ceil(MAX_TARGET_HEAD_SEC * SR);
        float[] sig = downsample1k(targetHead, max1k);
        int maxEdge = Math.max(anchor.nStart, anchor.nEnd);
        if (sig == null || sig.length < maxEdge + 4 * SR) return null;

        int m = sig.length;
        int need = m + maxEdge;
        int fftN = 4;
        while (fftN < need && fftN < (1 << 20)) fftN <<= 1;
        if (fftN < need) return null;

        Rfft fft = Rfft.of(fftN);
        float[] specT = new float[fftN];
        System.arraycopy(sig, 0, specT, 0, m);
        fft.forward(specT);

        double[] prefSum = new double[m + 1];
        double[] prefSq = new double[m + 1];
        for (int i = 0; i < m; i++) {
            double v = sig[i];
            prefSum[i + 1] = prefSum[i] + v;
            prefSq[i + 1] = prefSq[i] + v * v;
        }

        EdgeLock sLock = matchEdge(fft, specT, prefSum, prefSq, m, anchor.startQ4, anchor.nStart);
        if (sLock == null || sLock.peak < MIN_PEAK || sLock.psr < MIN_PSR) return null;

        EdgeLock eLock = matchEdge(fft, specT, prefSum, prefSq, m, anchor.endQ4, anchor.nEnd);
        if (eLock == null || eLock.peak < MIN_PEAK || eLock.psr < MIN_PSR) return null;

        double alignedStart = targetHead.offset + sLock.bestK / (double) SR;
        double alignedEnd = targetHead.offset + (eLock.bestK + anchor.nEnd) / (double) SR;
        double shiftStart = alignedStart - anchor.introStartSec;
        double shiftEnd = alignedEnd - anchor.introEndSec;
        if (Math.abs(shiftStart - shiftEnd) > MAX_EDGE_DISAGREE_SEC) return null;
        double shift = 0.5 * (shiftStart + shiftEnd);
        if (Math.abs(shift) > MAX_SHIFT_SEC) return null;

        double headEnd = targetHead.offset + (m / (double) SR);
        double alignedLen = alignedEnd - alignedStart;
        if (alignedStart < -0.05 || alignedLen < MIN_INTRO_SEC || alignedLen > MAX_INTRO_SEC
                || alignedEnd > headEnd + 0.5) {
            return null;
        }
        return new Match(Math.max(0.0, alignedStart), alignedEnd, shift,
                sLock.peak, eLock.peak, sLock.psr, eLock.psr, anchor.sizeBytes);
    }

    /** Disk-backed LRU store for per-episode compact anchors under storeDir/anchors/. */
    public static final class Store {
        private final File dir;
        private final int maxAnchors;

        public Store(File dir) {
            this(dir, DEFAULT_MAX_ANCHORS);
        }

        Store(File dir, int maxAnchors) {
            this.dir = dir;
            this.maxAnchors = Math.max(1, maxAnchors);
        }

        /**
         * SP-353: "<show>_<hash>.anc". The show prefix lets "forget show" (Tt27Forget) wipe a show's anchors. The new
         * name also retires every anchor written before (plain "<hash>.anc"): those may hold a partial span, and the file
         * does not record which, so they are never read again (the LRU drops them; a save deletes the episode's old one).
         */
        File fileFor(String videoId) {
            return new File(dir, showKey(videoId) + "_" + hashKey(videoId) + ".anc");
        }

        /** SP-353: the show part of a video id, letters and digits only ("tt9335498:1:3" -> "tt9335498"). */
        static String showKey(String videoId) {
            String v = videoId == null ? "" : videoId;
            int c = v.indexOf(':');
            String s = (c > 0 ? v.substring(0, c) : v).replaceAll("[^A-Za-z0-9]", "");
            return s.isEmpty() ? "x" : s;
        }

        private static String hashKey(String videoId) {
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] d = md.digest((videoId == null ? "" : videoId).getBytes(StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder(32);
                for (int i = 0; i < 16; i++) {
                    sb.append(Character.forDigit((d[i] >>> 4) & 0xF, 16));
                    sb.append(Character.forDigit(d[i] & 0xF, 16));
                }
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }

        public synchronized Anchor load(String videoId) {
            if (dir == null || videoId == null || videoId.isEmpty()) return null;
            File f = fileFor(videoId);
            if (!f.isFile()) return null;
            long len = f.length();
            if (len < 27 || len > MAX_ANCHOR_BYTES) {
                f.delete();
                return null;
            }
            try {
                byte[] data = Files.readAllBytes(f.toPath());
                Anchor a = deserialize(data);
                if (a == null) {
                    f.delete();
                    return null;
                }
                f.setLastModified(System.currentTimeMillis());
                return a;
            } catch (IOException | RuntimeException e) {
                return null;
            }
        }

        public synchronized void save(String videoId, Anchor anchor) {
            if (dir == null || videoId == null || videoId.isEmpty() || anchor == null) return;
            File tmp = null;
            try {
                if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) return;
                byte[] bytes = serialize(anchor);
                tmp = File.createTempFile("anc-", ".tmp", dir);
                Files.write(tmp.toPath(), bytes);
                File dest = fileFor(videoId);
                try {
                    Files.move(tmp.toPath(), dest.toPath(),
                            StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException e) {
                    Files.move(tmp.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                tmp = null;
                File legacy = new File(dir, hashKey(videoId) + ".anc"); // SP-353: the retired name of this episode
                if (legacy.isFile()) legacy.delete();
                evictIfNeeded();
            } catch (IOException | RuntimeException ignored) {
                // Fail-soft: anchor cache never breaks playback or detection.
            } finally {
                if (tmp != null && tmp.exists()) tmp.delete();
            }
        }

        private void evictIfNeeded() {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".anc"));
            if (files == null || files.length <= maxAnchors) return;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            int drop = files.length - maxAnchors;
            for (int i = 0; i < drop; i++) files[i].delete();
        }
    }
}
