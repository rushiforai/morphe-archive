/*
 * Shobdo Ear FC22 causal streaming Bangla/Banglish ASR frontend + stateful ONNX decoder.
 * Ported 1:1 from muhib-karim/shobdo (EarEngine.kt & ModifiedKneserNeyLM.kt, Apache License 2.0).
 *
 * Copyright (C) 2026 muhib-karim & Shobdo contributors (Apache License 2.0)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the Apache License 2.0 / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import org.json.*;
import java.io.*;
import java.util.*;

/** Runs offline streaming Bangladeshi Bangla + Banglish ASR on Shobdo Ear FC22 via {@link RamblerOrtBridge}. */
public final class RamblerShobdoEarEngine implements Closeable {
    public static final int SAMPLE_RATE = 16_000, WIN_LENGTH = 400, HOP_LENGTH = 160, N_FFT = 512,
            N_BINS = N_FFT / 2 + 1, N_MELS = 80, DEFAULT_CHUNK_MEL_FRAMES = 32, DEFAULT_BEAM_SIZE = 8;
    public static final double PREEMPH = 0.97, LOG_FLOOR = 1e-6;
    private static final double BLANK_SKIP_PROB = 0.995;
    private static final float SILENCE_RMS_THRESHOLD = 0.002f, SILENCE_PEAK_THRESHOLD = 0.008f;

    private static final double[] HANN_WINDOW = buildHannWindow();
    private static final MelBin[] MEL_BANK = buildHtkMelBank();
    private static final String[] CACHE_NAMES = {"cache_k", "cache_v", "cache_conv", "cache_len", "cache_s1", "cache_s2", "cache_s3"};
    private static final long[][] DEFAULT_CACHE_SHAPES = {
            {14, 1, 4, 64, 64}, {14, 1, 4, 64, 64}, {14, 1, 256, 8}, {1}, {1, 1, 2, 80}, {1, 128, 2, 40}, {1, 128, 2, 20}};
    private static final Comparator<Map.Entry<TokenPrefix, double[]>> BEAM_DESC = (a, b) -> {
        int c = Double.compare(RamblerShobdoKnLm.knLogAdd(b.getValue()[0], b.getValue()[1]), RamblerShobdoKnLm.knLogAdd(a.getValue()[0], a.getValue()[1]));
        return c != 0 ? c : a.getKey().compareTo(b.getKey());
    };

    private static final class MelBin {
        final int[] kIndices; final float[] weights;
        MelBin(int[] k, float[] w) { kIndices = k; weights = w; }
    }

    /** Stateful streaming ASR session carrying ONNX caches & residual audio across chunks. */
    public final class StreamSession implements Closeable {
        private final float[][] caches = new float[CACHE_NAMES.length][];
        private final float[] padVec = buildPadVector(), chunkFlat = new float[chunkMelFrames * N_MELS];
        private final String[] inNames = new String[1 + CACHE_NAMES.length], outNames = new String[1 + CACHE_NAMES.length];
        private final int[] inTypes = new int[1 + CACHE_NAMES.length];
        private final long[][] inShapes = new long[1 + CACHE_NAMES.length][];
        private final ArrayList<float[]> pendingMel = new ArrayList<>(), lpRows = new ArrayList<>();
        private float[] pcmTail = new float[0];
        private double prevPcmSample = 0.0;
        private boolean hasPrevSample = false, closed = false;
        private int totalMelFrames = 0;

        private StreamSession() {
            inNames[0] = "mel"; inTypes[0] = RamblerOrtBridge.TYPE_FLOAT; inShapes[0] = new long[] {1, chunkMelFrames, N_MELS}; outNames[0] = "log_probs";
            for (int c = 0; c < CACHE_NAMES.length; c++) {
                caches[c] = new float[product(cacheShapes[c])];
                inNames[1 + c] = CACHE_NAMES[c]; inTypes[1 + c] = RamblerOrtBridge.TYPE_FLOAT;
                inShapes[1 + c] = cacheShapes[c]; outNames[1 + c] = "next_" + CACHE_NAMES[c];
            }
        }

        public synchronized void reset() {
            for (float[] c : caches) Arrays.fill(c, 0.0f);
            pendingMel.clear(); lpRows.clear(); pcmTail = new float[0]; prevPcmSample = 0.0; hasPrevSample = false; totalMelFrames = 0;
        }
        public synchronized int getTotalMelFrames() { return totalMelFrames; }

        public synchronized void acceptPcm16(short[] pcm16, int offset, int count) {
            if (closed || pcm16 == null || count <= 0 || offset < 0 || offset >= pcm16.length) return;
            int n = Math.min(count, pcm16.length - offset);
            float[] floats = new float[n]; for (int i = 0; i < n; i++) floats[i] = pcm16[offset + i] / 32768.0f;
            acceptFloatPcm(floats);
        }

        public synchronized void acceptFloatPcm(float[] samples) {
            if (closed || sessionPtr == 0L || samples == null || samples.length == 0) return;
            float[] buf;
            if (pcmTail.length > 0) {
                buf = new float[pcmTail.length + samples.length];
                System.arraycopy(pcmTail, 0, buf, 0, pcmTail.length); System.arraycopy(samples, 0, buf, pcmTail.length, samples.length);
            } else buf = samples;
            if (buf.length < WIN_LENGTH) { pcmTail = Arrays.copyOf(buf, buf.length); return; }
            int nFrames = (buf.length - WIN_LENGTH) / HOP_LENGTH + 1;
            double[] pre = preemphasize(buf, hasPrevSample ? prevPcmSample : 0.0);
            for (float[] frame : extractLogMelFromPreemph(pre, nFrames, melMean, melInvStd)) { pendingMel.add(frame); totalMelFrames++; }
            int consumed = nFrames * HOP_LENGTH;
            if (consumed > 0 && consumed <= buf.length) {
                prevPcmSample = buf[consumed - 1]; hasPrevSample = true;
                int rem = buf.length - consumed; pcmTail = rem > 0 ? Arrays.copyOfRange(buf, consumed, buf.length) : new float[0];
            } else pcmTail = new float[0];
            while (pendingMel.size() >= chunkMelFrames) { runOneMelChunkLocked(chunkMelFrames); pendingMel.subList(0, chunkMelFrames).clear(); }
        }

        public synchronized String getPartialTranscript() {
            return (closed || lpRows.isEmpty()) ? "" : ctcGreedyDecode(lpRows.toArray(new float[0][]), pieces, blankId);
        }

        public synchronized String finishAndDecode() {
            if (closed || sessionPtr == 0L) return "";
            if (!pendingMel.isEmpty()) { runOneMelChunkLocked(pendingMel.size()); pendingMel.clear(); }
            if (lpRows.isEmpty() || totalMelFrames <= 0) return "";
            int used = Math.min(computeExpectedOutputSteps(totalMelFrames), lpRows.size());
            return ctcBeamWithKnLmDecode(lpRows.subList(0, used).toArray(new float[0][]), pieces, beamSizeDefault, blankId, knLm);
        }

        private void runOneMelChunkLocked(int validFrames) {
            int count = Math.min(validFrames, chunkMelFrames);
            for (int r = 0; r < chunkMelFrames; r++) System.arraycopy(r < count ? pendingMel.get(r) : padVec, 0, chunkFlat, r * N_MELS, N_MELS);
            synchronized (RamblerShobdoEarEngine.this) {
                if (sessionPtr == 0L) return;
                Object[] inBufs = new Object[inNames.length]; inBufs[0] = chunkFlat; System.arraycopy(caches, 0, inBufs, 1, CACHE_NAMES.length);
                RamblerOrtBridge.RunResult res = RamblerOrtBridge.run(sessionPtr, inNames, inTypes, inBufs, inShapes, outNames);
                float[] lp = res.floatOutput(0); long[] lpShape = res.shapes[0];
                int tSteps = (lpShape != null && lpShape.length >= 2) ? (int) lpShape[1] : (chunkMelFrames / 8);
                int vDim = (lpShape != null && lpShape.length >= 3) ? (int) lpShape[2] : Math.max(1, pieces.size());
                for (int t = 0; t < tSteps; t++) { float[] row = new float[vDim]; System.arraycopy(lp, t * vDim, row, 0, vDim); lpRows.add(row); }
                for (int c = 0; c < CACHE_NAMES.length; c++) caches[c] = res.floatOutput(1 + c);
            }
        }

        @Override public synchronized void close() { closed = true; pendingMel.clear(); lpRows.clear(); pcmTail = new float[0]; }
    }

    private final List<String> pieces;
    private final int blankId, beamSizeDefault, chunkMelFrames;
    private final float[] melMean, melInvStd;
    private final long[][] cacheShapes;
    private final RamblerShobdoKnLm knLm;
    private long sessionPtr;

    private RamblerShobdoEarEngine(long ptr, List<String> pieces, int blankId, int beam, int chunkFrames,
            float[] mean, float[] invStd, long[][] shapes, RamblerShobdoKnLm lm) {
        sessionPtr = ptr; this.pieces = pieces; this.blankId = blankId; beamSizeDefault = beam; chunkMelFrames = chunkFrames;
        melMean = mean; melInvStd = invStd; cacheShapes = shapes; knLm = lm;
    }

    public boolean hasKnLm() { return knLm != null; }
    public RamblerShobdoKnLm getKnLm() { return knLm; }

    public static RamblerShobdoEarEngine open(Context ctx, File packDir, int threads) throws Exception {
        if (packDir == null || !packDir.isDirectory()) throw new IllegalArgumentException("Shobdo Ear model directory missing.");
        File onnx = new File(packDir, "shobdo-ear-fc22-int8.onnx"), metaF = new File(packDir, "shobdo-ear-meta.json");
        if (!onnx.isFile() || !metaF.isFile()) throw new IllegalStateException("Shobdo Ear files incomplete in " + packDir);
        String rawMeta = RamblerIo.readUtf8(metaF, 16 * 1024 * 1024);
        JSONObject meta = new JSONObject(rawMeta == null ? "" : rawMeta);
        long sess = RamblerOrtBridge.createSession(ctx, onnx.getAbsolutePath(), Math.max(1, Math.min(4, threads)));
        return new RamblerShobdoEarEngine(sess, parsePieces(meta.optJSONArray("pieces")), meta.optInt("blank_id", 0),
                meta.optInt("beam_size_default", DEFAULT_BEAM_SIZE), meta.optInt("chunk_mel_frames", DEFAULT_CHUNK_MEL_FRAMES),
                parseFloatArray(meta.optJSONArray("mel_mean"), N_MELS), parseFloatArray(meta.optJSONArray("mel_inv_std"), N_MELS),
                parseCacheShapes(meta.optJSONObject("cache_shapes")), loadOptionalKnLm(packDir));
    }

    private static RamblerShobdoKnLm loadOptionalKnLm(File packDir) {
        for (String name : new String[] {RamblerShobdoKnLm.ARTIFACT_FILENAME, "shobdo-ear-kn3-lm.json"}) {
            File f = new File(packDir, name);
            if (f.isFile() && f.length() > 0L) try { return RamblerShobdoKnLm.fromFile(f); } catch (Throwable ignored) {}
        }
        return null;
    }

    public StreamSession createStreamSession() { return new StreamSession(); }
    public StreamSession newStreamSession() { return new StreamSession(); }

    private float[] buildPadVector() {
        float[] p = new float[N_MELS]; float lf = (float) Math.log(LOG_FLOOR);
        if (melMean != null && melInvStd != null) for (int m = 0; m < N_MELS; m++) p[m] = (lf - melMean[m]) * melInvStd[m];
        else Arrays.fill(p, lf);
        return p;
    }

    public synchronized String transcribePcm16(short[] pcm16, int count) {
        return (sessionPtr == 0L || pcm16 == null || count <= 0) ? "" : transcribeFloatPcm(RamblerSherpaAsrEngine.pcm16ToFloats(pcm16, count));
    }

    public synchronized String transcribeFloatPcm(float[] samples) {
        if (sessionPtr == 0L || samples == null || samples.length < WIN_LENGTH) return "";
        float[] stats = RamblerHexWhisperEngine.computeRmsAndPeak(samples);
        if (stats[0] < SILENCE_RMS_THRESHOLD || stats[1] < SILENCE_PEAK_THRESHOLD) return "";
        try (StreamSession s = createStreamSession()) { s.acceptFloatPcm(samples); return s.finishAndDecode(); }
    }

    static int computeExpectedOutputSteps(int rawFrames) { return rawFrames <= 0 ? 0 : Math.max((rawFrames + 7) / 8, 1); }

    @Override public synchronized void close() { if (sessionPtr != 0L) { RamblerOrtBridge.releaseSession(sessionPtr); sessionPtr = 0L; } }

    public static float[][] extractLogMel(float[] pcm, float[] mean, float[] invStd) {
        return (pcm == null || pcm.length < WIN_LENGTH) ? new float[0][]
                : extractLogMelFromPreemph(preemphasize(pcm, 0.0), Math.max(0, (pcm.length - WIN_LENGTH) / HOP_LENGTH + 1), mean, invStd);
    }

    private static double[] preemphasize(float[] pcm, double prev) {
        double[] pre = new double[pcm.length];
        for (int i = 0; i < pcm.length; i++) { double s = pcm[i]; pre[i] = s - PREEMPH * prev; prev = s; }
        return pre;
    }

    private static float[][] extractLogMelFromPreemph(double[] pre, int nFrames, float[] mean, float[] invStd) {
        if (nFrames <= 0) return new float[0][];
        float[][] frames = new float[nFrames][N_MELS];
        double[] re = new double[N_FFT], im = new double[N_FFT], pwr = new double[N_BINS];
        for (int f = 0; f < nFrames; f++) {
            int st = f * HOP_LENGTH; Arrays.fill(re, 0.0); Arrays.fill(im, 0.0);
            for (int i = 0; i < WIN_LENGTH; i++) re[i] = pre[st + i] * HANN_WINDOW[i];
            computePowerSpectrum512(re, im, pwr);
            for (int m = 0; m < N_MELS; m++) {
                MelBin bin = MEL_BANK[m]; double e = 0.0;
                for (int j = 0; j < bin.kIndices.length; j++) e += pwr[bin.kIndices[j]] * bin.weights[j];
                double lv = Math.log(Math.max(e, LOG_FLOOR));
                frames[f][m] = (float) (mean != null && invStd != null ? (lv - mean[m]) * invStd[m] : lv);
            }
        }
        return frames;
    }

    public static String ctcGreedyDecode(float[][] logProbs, List<String> pieces, int blankId) {
        if (logProbs == null || logProbs.length == 0 || pieces == null || pieces.isEmpty()) return "";
        ArrayList<Integer> emitted = new ArrayList<>(); int last = blankId;
        for (float[] row : logProbs) {
            if (row == null || row.length == 0) continue;
            int best = 0; float bestS = Float.NEGATIVE_INFINITY;
            for (int i = 0; i < row.length; i++) if (row[i] > bestS) { bestS = row[i]; best = i; }
            if (best != blankId && best != last) emitted.add(best);
            last = best;
        }
        if (emitted.isEmpty()) return "";
        int[] ids = new int[emitted.size()]; for (int i = 0; i < ids.length; i++) ids[i] = emitted.get(i);
        return piecesToText(ids, pieces);
    }

    public static String ctcBeamWithKnLmDecode(float[][] lp, List<String> pieces, int beamSize, int blankId, RamblerShobdoKnLm knLm) {
        if (lp == null || lp.length == 0 || pieces == null || pieces.isEmpty()) return "";
        if (knLm == null) return ctcGreedyDecode(lp, pieces, blankId);
        List<RamblerShobdoKnLm.HypothesisInput> nbest = ctcPrefixBeamNBest(lp, pieces, beamSize, blankId);
        List<RamblerShobdoKnLm.RescoredHypothesis> res = nbest.isEmpty() ? Collections.emptyList() : knLm.rescoreCtcNbest(nbest);
        return res.isEmpty() ? ctcGreedyDecode(lp, pieces, blankId) : res.get(0).text;
    }

    public static String ctcPrefixBeamDecode(float[][] lp, List<String> pieces, int beamSize, int blankId) {
        List<RamblerShobdoKnLm.HypothesisInput> nbest = ctcPrefixBeamNBest(lp, pieces, beamSize, blankId);
        return nbest.isEmpty() ? "" : nbest.get(0).text;
    }

    public static List<RamblerShobdoKnLm.HypothesisInput> ctcPrefixBeamNBest(float[][] logProbs, List<String> pieces, int beamSize, int blankId) {
        if (logProbs == null || logProbs.length == 0 || beamSize <= 0 || pieces == null || pieces.isEmpty()) return Collections.emptyList();
        final int candK = Math.max(beamSize, 8);
        Map<TokenPrefix, double[]> beams = new HashMap<>(); beams.put(TokenPrefix.EMPTY, new double[] {0.0, Double.NEGATIVE_INFINITY});
        for (float[] row : logProbs) {
            if (row == null || blankId < 0 || blankId >= row.length) continue;
            double pBlank = row[blankId];
            if (Math.exp(pBlank) > BLANK_SKIP_PROB) {
                Map<TokenPrefix, double[]> next = new HashMap<>(beams.size());
                for (Map.Entry<TokenPrefix, double[]> e : beams.entrySet()) {
                    next.put(e.getKey(), new double[] {RamblerShobdoKnLm.knLogAdd(e.getValue()[0], e.getValue()[1]) + pBlank, Double.NEGATIVE_INFINITY});
                }
                beams = next; continue;
            }
            float maxR = Float.NEGATIVE_INFINITY; for (float v : row) if (v > maxR) maxR = v;
            double cut = maxR - 10.0; ArrayList<Integer> topIdx = new ArrayList<>();
            for (int v = 0; v < row.length; v++) if (v != blankId && row[v] >= cut) topIdx.add(v);
            if (topIdx.size() > candK) {
                topIdx.sort((a, b) -> { int c = Float.compare(row[b], row[a]); return c != 0 ? c : Integer.compare(a, b); });
                topIdx.subList(candK, topIdx.size()).clear();
            }
            Map<TokenPrefix, double[]> nxt = new HashMap<>();
            for (Map.Entry<TokenPrefix, double[]> e : beams.entrySet()) {
                TokenPrefix pref = e.getKey(); double pb = e.getValue()[0], pnb = e.getValue()[1], ptot = RamblerShobdoKnLm.knLogAdd(pb, pnb);
                addBeamScore(nxt, pref, ptot + pBlank, true);
                int endT = pref.last();
                for (int c : topIdx) {
                    double lpc = row[c];
                    if (c == endT) {
                        if (pnb != Double.NEGATIVE_INFINITY) addBeamScore(nxt, pref, pnb + lpc, false);
                        if (pb != Double.NEGATIVE_INFINITY) addBeamScore(nxt, pref.append(c), pb + lpc, false);
                    } else addBeamScore(nxt, pref.append(c), ptot + lpc, false);
                }
            }
            List<Map.Entry<TokenPrefix, double[]>> ranked = new ArrayList<>(nxt.entrySet()); ranked.sort(BEAM_DESC);
            beams = new HashMap<>(beamSize);
            for (int i = 0; i < Math.min(beamSize, ranked.size()); i++) beams.put(ranked.get(i).getKey(), ranked.get(i).getValue());
        }
        List<Map.Entry<TokenPrefix, double[]>> fin = new ArrayList<>(beams.entrySet()); fin.sort(BEAM_DESC);
        List<RamblerShobdoKnLm.HypothesisInput> out = new ArrayList<>(fin.size());
        for (Map.Entry<TokenPrefix, double[]> e : fin) {
            out.add(new RamblerShobdoKnLm.HypothesisInput(piecesToText(e.getKey().tokens, pieces), RamblerShobdoKnLm.knLogAdd(e.getValue()[0], e.getValue()[1])));
        }
        return out;
    }

    public static String piecesToText(int[] tokenIds, List<String> pieces) {
        if (tokenIds == null || pieces == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int id : tokenIds) if (id >= 0 && id < pieces.size()) {
            String p = pieces.get(id); if (!"<blank>".equals(p) && !"<unk>".equals(p)) sb.append(p);
        }
        return RamblerShobdoKnLm.normalizeKnText(sb.toString().replace('\u2581', ' '));
    }

    private static final class TokenPrefix implements Comparable<TokenPrefix> {
        static final TokenPrefix EMPTY = new TokenPrefix(new int[0]); final int[] tokens;
        TokenPrefix(int[] t) { tokens = t; }
        int last() { return tokens.length == 0 ? -1 : tokens[tokens.length - 1]; }
        TokenPrefix append(int t) { int[] n = Arrays.copyOf(tokens, tokens.length + 1); n[tokens.length] = t; return new TokenPrefix(n); }
        @Override public int hashCode() { return Arrays.hashCode(tokens); }
        @Override public boolean equals(Object o) { return o instanceof TokenPrefix tp && Arrays.equals(tokens, tp.tokens); }
        @Override public int compareTo(TokenPrefix o) {
            for (int i = 0, n = Math.min(tokens.length, o.tokens.length); i < n; i++) {
                int c = Integer.compare(tokens[i], o.tokens[i]); if (c != 0) return c;
            }
            return Integer.compare(tokens.length, o.tokens.length);
        }
    }

    private static void addBeamScore(Map<TokenPrefix, double[]> map, TokenPrefix p, double v, boolean isBlank) {
        double[] cur = map.get(p);
        if (cur == null) map.put(p, isBlank ? new double[] {v, Double.NEGATIVE_INFINITY} : new double[] {Double.NEGATIVE_INFINITY, v});
        else { int slot = isBlank ? 0 : 1; cur[slot] = RamblerShobdoKnLm.knLogAdd(cur[slot], v); }
    }

    private static void computePowerSpectrum512(double[] re, double[] im, double[] pwr) {
        for (int i = 1, j = 0; i < N_FFT; i++) {
            int bit = N_FFT >> 1; while ((j & bit) != 0) { j ^= bit; bit >>= 1; } j ^= bit;
            if (i < j) { double tr = re[i]; re[i] = re[j]; re[j] = tr; }
        }
        for (int len = 2; len <= N_FFT; len <<= 1) {
            int half = len >> 1; double ang = -2.0 * Math.PI / len, wrS = Math.cos(ang), wiS = Math.sin(ang);
            for (int i = 0; i < N_FFT; i += len) {
                double wr = 1.0, wi = 0.0;
                for (int k = 0; k < half; k++) {
                    int i1 = i + k, i2 = i1 + half;
                    double ur = re[i1], ui = im[i1], vr = re[i2] * wr - im[i2] * wi, vi = re[i2] * wi + im[i2] * wr;
                    re[i1] = ur + vr; im[i1] = ui + vi; re[i2] = ur - vr; im[i2] = ui - vi;
                    double nw = wr * wrS - wi * wiS; wi = wr * wiS + wi * wrS; wr = nw;
                }
            }
        }
        for (int k = 0; k < N_BINS; k++) pwr[k] = re[k] * re[k] + im[k] * im[k];
    }

    private static double[] buildHannWindow() {
        double[] w = new double[WIN_LENGTH];
        for (int i = 0; i < WIN_LENGTH; i++) w[i] = 0.5 - 0.5 * Math.cos(2.0 * Math.PI * i / WIN_LENGTH);
        return w;
    }

    private static MelBin[] buildHtkMelBank() {
        double mHi = 2595.0 * Math.log10(1.0 + 8000.0 / 700.0); double[] hz = new double[N_MELS + 2];
        for (int i = 0; i < hz.length; i++) hz[i] = 700.0 * (Math.pow(10.0, (mHi * i / (N_MELS + 1)) / 2595.0) - 1.0);
        MelBin[] bank = new MelBin[N_MELS];
        for (int m = 0; m < N_MELS; m++) {
            double l = hz[m], c = hz[m + 1], r = hz[m + 2];
            ArrayList<Integer> ks = new ArrayList<>(); ArrayList<Float> ws = new ArrayList<>();
            for (int k = 0; k < N_BINS; k++) {
                double f = SAMPLE_RATE * k / (double) N_FFT, w = 0.0;
                if (l < f && f < c) w = (f - l) / Math.max(c - l, 1e-12);
                else if (c <= f && f < r) w = (r - f) / Math.max(r - c, 1e-12);
                if (w > 0.0) { ks.add(k); ws.add((float) w); }
            }
            int[] idxArr = new int[ks.size()]; float[] wArr = new float[ws.size()];
            for (int j = 0; j < ks.size(); j++) { idxArr[j] = ks.get(j); wArr[j] = ws.get(j); }
            bank[m] = new MelBin(idxArr, wArr);
        }
        return bank;
    }

    private static List<String> parsePieces(JSONArray arr) {
        if (arr == null) return Collections.singletonList("<blank>");
        ArrayList<String> list = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) list.add(arr.optString(i, ""));
        return Collections.unmodifiableList(list);
    }

    private static float[] parseFloatArray(JSONArray arr, int len) {
        if (arr == null || arr.length() < len) return null;
        float[] out = new float[len]; for (int i = 0; i < len; i++) out[i] = (float) arr.optDouble(i, 0.0);
        return out;
    }

    private static long[][] parseCacheShapes(JSONObject obj) {
        long[][] shapes = new long[CACHE_NAMES.length][];
        for (int i = 0; i < CACHE_NAMES.length; i++) {
            JSONArray a = obj == null ? null : obj.optJSONArray(CACHE_NAMES[i]);
            if (a != null && a.length() > 0) {
                shapes[i] = new long[a.length()]; for (int d = 0; d < a.length(); d++) shapes[i][d] = a.optLong(d, 1L);
            } else shapes[i] = DEFAULT_CACHE_SHAPES[i];
        }
        return shapes;
    }

    private static int product(long[] shape) { int p = 1; for (long d : shape) p *= (int) d; return p; }
}
