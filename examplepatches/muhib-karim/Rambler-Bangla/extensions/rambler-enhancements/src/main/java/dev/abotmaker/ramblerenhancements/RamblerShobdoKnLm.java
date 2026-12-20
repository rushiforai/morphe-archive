/*
 * Zero-dependency pure-Java Modified Kneser-Ney 3-Gram Word LM + 4-Gram Char Backoff LM.
 * Ported 1:1 from muhib-karim/shobdo (ModifiedKneserNeyLM.kt, Apache License 2.0).
 *
 * Copyright (C) 2026 muhib-karim & Shobdo contributors (Apache License 2.0)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the Apache License 2.0 / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;
import java.util.zip.GZIPInputStream;

/** Compact Modified Kneser-Ney 3-gram word LM + 4-gram character backoff for CTC rescoring. */
public final class RamblerShobdoKnLm {
    public static final int SCHEMA_VERSION = 2;
    public static final String ARTIFACT_FILENAME = "shobdo-ear-kn3-lm.json.gz", BOS = "<s>", EOS = "</s>", CHAR_BOS = "^", CHAR_EOS = "$";
    public static final float DEFAULT_LM_WEIGHT = 0.10f, DEFAULT_WORD_BONUS = 0.20f, DEFAULT_CHAR_BACKOFF_WEIGHT = 0.70f, FAST_CHAR_BACKOFF_WEIGHT = 0.0f;
    private static final Pattern KN_WHITESPACE_RE = Pattern.compile("[\\s\\u00a0\\p{Z}]+"), KN_TOKEN_RE = Pattern.compile("[\\u0980-\\u09ff]+|[a-z0-9]+(?:[-'][a-z0-9]+)*");
    private static final int KN_BN_HASANTA_CP = 0x09cd, GZIP_MAGIC_0 = 0x1f, GZIP_MAGIC_1 = 0x8b;

    public static final class HypothesisInput {
        public final String text; public final double acousticScore;
        public HypothesisInput(String text, double score) { this.text = text == null ? "" : text; acousticScore = score; }
    }
    public static final class RescoredHypothesis {
        public final String text; public final double score, acousticScore, lmScore; public final int wordCount, oovCount;
        public RescoredHypothesis(String t, double sc, double ac, double lm, int wc, int oov) { text = t; score = sc; acousticScore = ac; lmScore = lm; wordCount = wc; oovCount = oov; }
    }
    private static final class SparseRow {
        final int[] wids; final float[] logps; final float backoff;
        SparseRow(int[] wids, float[] logps, float backoff) {
            this.wids = wids; this.logps = logps; this.backoff = backoff;
            for (int i = 1; i < wids.length; i++) {
                int key = wids[i], j = i - 1; float val = logps[i];
                while (j >= 0 && wids[j] > key) { wids[j + 1] = wids[j]; logps[j + 1] = logps[j]; j--; }
                wids[j + 1] = key; logps[j + 1] = val;
            }
        }
        float findOrNaN(int wid) { int i = Arrays.binarySearch(wids, wid); return i >= 0 ? logps[i] : Float.NaN; }
    }
    private static final class RawTriRow { final int uid, vid; final SparseRow row; RawTriRow(int u, int v, SparseRow r) { uid = u; vid = v; row = r; } }

    public static final class Char4GramBackoffLM {
        private final HashMap<String, Double> unigrams, bo2, bo3, bo4;
        private final HashMap<String, HashMap<String, Double>> n2, n3, n4;
        public final double unkCharLogp, refAvgLogp; public final int numEntries;

        public Char4GramBackoffLM() { this(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), -7.5, -2.2); }
        Char4GramBackoffLM(HashMap<String, Double> uni, HashMap<String, HashMap<String, Double>> n2, HashMap<String, HashMap<String, Double>> n3,
                HashMap<String, HashMap<String, Double>> n4, HashMap<String, Double> bo2, HashMap<String, Double> bo3, HashMap<String, Double> bo4, double unk, double ref) {
            unigrams = uni; this.n2 = n2; this.n3 = n3; this.n4 = n4; this.bo2 = bo2; this.bo3 = bo3; this.bo4 = bo4; unkCharLogp = unk; refAvgLogp = ref;
            numEntries = uni.size() + countNested(n2) + countNested(n3) + countNested(n4);
        }
        private static int countNested(HashMap<String, HashMap<String, Double>> map) { int t = 0; for (HashMap<String, Double> m : map.values()) t += m.size(); return t; }

        public double charLogProb(String ch, String ctx) {
            List<String> cps = splitKnCodePoints(ctx == null ? "" : ctx); return charLogProbCps(ch, cps, Math.max(0, cps.size() - 3));
        }
        private double charLogProbCps(String ch, List<String> cps, int from) {
            int order = cps.size() - from;
            if (order <= 0) { Double u = unigrams.get(ch); return u != null ? u : unkCharLogp; }
            StringBuilder sb = new StringBuilder(order); for (int i = from; i < cps.size(); i++) sb.append(cps.get(i)); String key = sb.toString();
            HashMap<String, Double> row = (order == 3 ? n4 : (order == 2 ? n3 : n2)).get(key);
            if (row != null) {
                Double hit = row.get(ch); if (hit != null) return hit;
                Double bo = (order == 3 ? bo4 : (order == 2 ? bo3 : bo2)).get(key);
                return Math.min(0.0, (bo != null ? bo : 0.0) + charLogProbCps(ch, cps, from + 1));
            }
            return charLogProbCps(ch, cps, from + 1);
        }
        public double avgWordCharLogProb(String word, int maxOrder) {
            String w = normalizeKnText(word).toLowerCase(Locale.ROOT); if (w.isEmpty()) return unkCharLogp;
            List<String> wc = splitKnCodePoints(w); int nSteps = wc.size() + 1, ctxLen = Math.max(0, Math.min(maxOrder - 1, 3));
            ArrayList<String> pad = new ArrayList<>(nSteps + 3); Collections.addAll(pad, CHAR_BOS, CHAR_BOS, CHAR_BOS); pad.addAll(wc); pad.add(CHAR_EOS);
            double tot = 0.0; for (int idx = 3; idx < 3 + nSteps; idx++) tot += charLogProbCps(pad.get(idx), pad.subList(idx - ctxLen, idx), 0);
            return (tot / nSteps) + banglaOrthographyPenaltyPerChar(w);
        }
    }

    private final HashMap<String, Integer> wordToId; private final float[] unigramLogps;
    private final SparseRow[] bigramsByVid, triRows; private final long[] triCtxKeys;
    public final Char4GramBackoffLM charLm; public final double unkLogp, tailUniLogp, oovCeilLogp, charSlope, defaultCharBackoffWeight;
    public final int vocabSize, bigramCount, trigramCount, schemaVersion;

    private RamblerShobdoKnLm(HashMap<String, Integer> w2id, float[] uni, SparseRow[] bi, long[] triK, SparseRow[] triR,
            Char4GramBackoffLM clm, double unk, double tail, double ceil, double slope, double cw, int vs, int bc, int tc, int sv) {
        wordToId = w2id; unigramLogps = uni; bigramsByVid = bi; triCtxKeys = triK; triRows = triR; charLm = clm;
        unkLogp = unk; tailUniLogp = tail; oovCeilLogp = ceil; charSlope = slope; defaultCharBackoffWeight = cw;
        vocabSize = vs; bigramCount = bc; trigramCount = tc; schemaVersion = sv;
    }

    public static RamblerShobdoKnLm fromFile(File f) throws IOException {
        if (f == null || !f.isFile()) throw new IOException("KN3 LM file not found: " + f); try (FileInputStream fis = new FileInputStream(f)) { return fromStream(fis); }
    }
    public static RamblerShobdoKnLm fromGzipBytes(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) throw new IllegalArgumentException("KN3 LM payload bytes must not be empty"); return fromStream(new ByteArrayInputStream(bytes));
    }
    public static RamblerShobdoKnLm fromJson(String json) throws IOException {
        if (json == null || json.trim().isEmpty()) throw new IllegalArgumentException("KN3 LM JSON text must not be empty"); return parseFromReader(new StringReader(json));
    }
    public static RamblerShobdoKnLm fromStream(InputStream rawIn) throws IOException {
        if (rawIn == null) throw new IllegalArgumentException("KN3 LM stream must not be null");
        PushbackInputStream pb = new PushbackInputStream(rawIn, 2); int b0 = pb.read(), b1 = b0 >= 0 ? pb.read() : -1;
        if (b1 >= 0) pb.unread(b1); if (b0 >= 0) pb.unread(b0); if (b0 < 0) throw new IllegalArgumentException("KN3 LM payload must not be empty");
        InputStream eff = (b0 == GZIP_MAGIC_0 && b1 == GZIP_MAGIC_1) ? new GZIPInputStream(pb, 32 * 1024) : pb;
        try (Reader r = new BufferedReader(new InputStreamReader(eff, StandardCharsets.UTF_8), 32 * 1024)) { return parseFromReader(r); }
    }

    public boolean containsWord(String w) {
        Integer id = w == null ? null : wordToId.get(w); return id != null && id >= 0 && id < unigramLogps.length && !Float.isNaN(unigramLogps[id]);
    }
    public double oovLogProb(String word, Double cwObj) {
        double cw = cwObj == null ? defaultCharBackoffWeight : Math.max(0.0, cwObj); if (cw <= 0.0 || charLm.numEntries == 0) return unkLogp;
        double alpha = Math.min(cw, 1.0), base = (1.0 - alpha) * unkLogp + alpha * tailUniLogp;
        return Math.max(unkLogp - 8.0, Math.min(Math.min(oovCeilLogp, -0.5), base + cw * charSlope * (charLm.avgWordCharLogProb(word, 4) - charLm.refAvgLogp)));
    }
    public double unigramLogProb(String w, Double cw) { Integer id = wordToId.get(w); return (id != null && !Float.isNaN(unigramLogps[id])) ? unigramLogps[id] : oovLogProb(w, cw); }

    public double bigramLogProb(String word, String prev, Double cw) {
        Integer vid = prev == null ? null : wordToId.get(prev);
        if (vid != null && vid >= 0 && vid < bigramsByVid.length && bigramsByVid[vid] != null) {
            SparseRow row = bigramsByVid[vid]; Integer wid = wordToId.get(word); float hit = wid != null ? row.findOrNaN(wid) : Float.NaN;
            return !Float.isNaN(hit) ? hit : Math.min(0.0, (double) row.backoff + unigramLogProb(word, cw));
        }
        return unigramLogProb(word, cw);
    }

    public double wordLogProb(String word, String prev, String prev2, Double cw) {
        if (prev2 != null && prev != null && triCtxKeys.length > 0) {
            Integer uid = wordToId.get(prev2), vid = wordToId.get(prev);
            if (uid != null && vid != null) {
                int idx = Arrays.binarySearch(triCtxKeys, packCtx(uid, vid));
                if (idx >= 0) {
                    SparseRow row = triRows[idx]; Integer wid = wordToId.get(word); float hit = wid != null ? row.findOrNaN(wid) : Float.NaN;
                    return !Float.isNaN(hit) ? hit : Math.min(0.0, (double) row.backoff + bigramLogProb(word, prev, cw));
                }
            }
        }
        return bigramLogProb(word, prev, cw);
    }

    public double scoreWords(List<String> words, boolean eos, Double cw) {
        if (words == null || words.isEmpty()) return 0.0;
        double tot = 0.0; String p2 = BOS, p1 = BOS; for (String w : words) { tot += wordLogProb(w, p1, p2, cw); p2 = p1; p1 = w; }
        return eos ? tot + wordLogProb(EOS, p1, p2, cw) : tot;
    }
    public double score(String t) { return scoreWords(tokenizeKnText(t), true, null); }
    public double score(String t, boolean eos, Double cw) { return scoreWords(tokenizeKnText(t), eos, cw); }
    public int countOovWords(List<String> words) { if (words == null || words.isEmpty()) return 0; int c = 0; for (String w : words) if (!containsWord(w)) c++; return c; }

    public List<RescoredHypothesis> rescoreCtcNbest(List<HypothesisInput> nbest) { return rescoreCtcNbest(nbest, this, DEFAULT_LM_WEIGHT, DEFAULT_WORD_BONUS, defaultCharBackoffWeight, true); }
    public List<RescoredHypothesis> rescoreCtcNbest(List<HypothesisInput> nbest, double lmW, double wb, double cw, boolean eos) { return rescoreCtcNbest(nbest, this, lmW, wb, cw, eos); }

    public static List<RescoredHypothesis> rescoreCtcNbest(List<HypothesisInput> nbest, RamblerShobdoKnLm lm, double lmW, double wb, double cw, boolean eos) {
        if (!Double.isFinite(lmW) || !Double.isFinite(wb) || !Double.isFinite(cw)) throw new IllegalArgumentException("KN rescore weights must be finite");
        if (nbest == null || nbest.isEmpty()) return Collections.emptyList();
        LinkedHashMap<String, Double> merged = new LinkedHashMap<>(nbest.size() * 4 / 3 + 4);
        for (HypothesisInput h : nbest) { if (h == null) continue; String norm = normalizeKnText(h.text); Double ex = merged.get(norm); merged.put(norm, ex != null ? knLogAdd(ex, h.acousticScore) : h.acousticScore); }
        ArrayList<RescoredHypothesis> out = new ArrayList<>(merged.size());
        for (Map.Entry<String, Double> e : merged.entrySet()) {
            String t = e.getKey(); double ac = e.getValue(); List<String> toks = tokenizeKnText(t);
            double lms = (lm != null && !toks.isEmpty()) ? lm.scoreWords(toks, eos, cw) : 0.0;
            int oov = (lm != null && !toks.isEmpty()) ? lm.countOovWords(toks) : 0;
            out.add(new RescoredHypothesis(t, ac + (lm != null ? lmW * lms : 0.0) + wb * toks.size(), ac, lms, toks.size(), oov));
        }
        out.sort((a, b) -> { int c = Double.compare(b.score, a.score); return c != 0 ? c : ((c = Double.compare(b.acousticScore, a.acousticScore)) != 0 ? c : a.text.compareTo(b.text)); });
        return out;
    }

    public static String normalizeKnText(String text) {
        String raw = text == null ? "" : text.trim(); if (raw.isEmpty()) return "";
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC);
        if (s.indexOf('\u09bc') >= 0) s = s.replace("\u09a1\u09bc", "\u09dc").replace("\u09a2\u09bc", "\u09dd").replace("\u09af\u09bc", "\u09df");
        return KN_WHITESPACE_RE.matcher(s).replaceAll(" ").trim();
    }

    public static List<String> tokenizeKnText(String text) {
        String norm = normalizeKnText(text).toLowerCase(Locale.ROOT); if (norm.isEmpty()) return Collections.emptyList();
        ArrayList<String> out = new ArrayList<>(); for (Matcher m = KN_TOKEN_RE.matcher(norm); m.find(); ) out.add(m.group()); return out;
    }

    public static double banglaOrthographyPenaltyPerChar(String word) {
        String s = word == null ? "" : word; int n = s.isEmpty() ? 0 : s.codePointCount(0, s.length()); if (n <= 0) return -4.0;
        double v = 0.0; int firstC = -1, prevC = -1;
        for (int idx = 0, c; idx < s.length(); prevC = c, idx += Character.charCount(c)) {
            c = s.codePointAt(idx);
            if (firstC == -1) { firstC = c; if (isBnMatra(c) || c == KN_BN_HASANTA_CP || isBnSign(c)) v += 1.5; }
            else if (prevC == KN_BN_HASANTA_CP && c == KN_BN_HASANTA_CP) v += 2.5;
            else if ((isBnMatra(prevC) && (c == KN_BN_HASANTA_CP || isBnMatra(c))) || (prevC == KN_BN_HASANTA_CP && isBnMatra(c))) v += 2.0;
            else if (isBnSign(prevC) && c == KN_BN_HASANTA_CP) v += 1.5;
        }
        if (prevC == KN_BN_HASANTA_CP) v += 1.0;
        return v <= 0.0 ? 0.0 : -Math.min(6.0, 2.2 * v / n);
    }

    private static boolean isBnMatra(int c) { return (c >= 0x09be && c <= 0x09c4) || c == 0x09c7 || c == 0x09c8 || c == 0x09cb || c == 0x09cc || c == 0x09d7; }
    private static boolean isBnSign(int c) { return c == 0x0981 || c == 0x0982 || c == 0x0983; }
    private static List<String> splitKnCodePoints(String t) {
        ArrayList<String> out = new ArrayList<>(t.length()); for (int i = 0, n; i < t.length(); i += n) { n = Character.charCount(t.codePointAt(i)); out.add(t.substring(i, i + n)); } return out;
    }
    static double knLogAdd(double a, double b) {
        if (a == Double.NEGATIVE_INFINITY) return b; if (b == Double.NEGATIVE_INFINITY) return a;
        return a < b ? b + Math.log1p(Math.exp(a - b)) : a + Math.log1p(Math.exp(b - a));
    }
    private static long packCtx(int u, int v) { return (((long) u) << 32) | (v & 0xFFFFFFFFL); }

    private static RamblerShobdoKnLm parseFromReader(Reader reader) throws IOException {
        StreamingJsonCursor cur = new StreamingJsonCursor(reader); cur.skipWs();
        int[] sv = {SCHEMA_VERSION}, uCnt = {0}; double[] params = {-11.5, -9.5, -7.0, 2.5, DEFAULT_CHAR_BACKOFF_WEIGHT};
        Char4GramBackoffLM[] clm = new Char4GramBackoffLM[1]; ArrayList<String> vocab = new ArrayList<>();
        int[][] uWid = {new int[256]}; float[][] uLp = {new float[256]}; ArrayList<RawTriRow> rawBi = new ArrayList<>(), rawTri = new ArrayList<>();

        cur.forEachObjectEntry("KN3 root object", k -> {
            switch (k) {
                case "schema_version" -> { sv[0] = cur.readInt("schema_version"); if (sv[0] != SCHEMA_VERSION) throw new IllegalArgumentException("Unsupported ModifiedKneserNeyLM schema_version=" + sv[0]); }
                case "v" -> cur.forEachArrayItem("v", () -> vocab.add(cur.peek() == 'n' ? cur.readNullAsEmpty() : cur.readString()));
                case "u" -> cur.forEachArrayItem("u", () -> {
                    cur.expect('['); cur.skipWs(); int wid = cur.readInt("u.wid"); cur.nextComma(); float lp = (float) cur.readDouble("u.lp"); cur.skipRemainingArrayTail();
                    int idx = uCnt[0]++; if (idx == uWid[0].length) { uWid[0] = Arrays.copyOf(uWid[0], idx * 2); uLp[0] = Arrays.copyOf(uLp[0], idx * 2); }
                    uWid[0][idx] = wid; uLp[0][idx] = lp;
                });
                case "b" -> cur.forEachArrayItem("b", () -> {
                    cur.expect('['); cur.skipWs(); int vid = cur.readInt("b.vid"); cur.nextComma(); SparseRowBuilder b = readPairsArray(cur); cur.nextComma();
                    rawBi.add(new RawTriRow(-1, vid, b.build((float) cur.readDouble("b.bo")))); cur.skipRemainingArrayTail();
                });
                case "t" -> cur.forEachArrayItem("t", () -> {
                    cur.expect('['); cur.skipWs(); int uid = cur.readInt("t.uid"); cur.nextComma(); int vid = cur.readInt("t.vid"); cur.nextComma();
                    SparseRowBuilder b = readPairsArray(cur); cur.nextComma(); rawTri.add(new RawTriRow(uid, vid, b.build((float) cur.readDouble("t.bo")))); cur.skipRemainingArrayTail();
                });
                case "c" -> { if (cur.peek() == 'n') cur.readLiteral("null"); else clm[0] = readCharLmObject(cur); }
                case "unk" -> params[0] = cur.readDouble("unk"); case "tail" -> params[1] = cur.readDouble("tail");
                case "ceil" -> params[2] = cur.readDouble("ceil"); case "slope" -> params[3] = cur.readDouble("slope");
                case "cw" -> params[4] = cur.readDouble("cw"); default -> cur.skipValue(1);
            }
        });
        cur.skipWs(); if (cur.peek() != -1) throw new IllegalArgumentException("Unexpected trailing JSON content in KN3 LM");

        int vs = vocab.size(), uniC = 0, biC = 0, triC = 0; HashMap<String, Integer> w2id = new HashMap<>(vs * 4 / 3 + 4);
        for (int i = 0; i < vs; i++) w2id.put(vocab.get(i), i);
        float[] uniLp = new float[vs]; Arrays.fill(uniLp, Float.NaN);
        for (int i = 0; i < uCnt[0]; i++) {
            int wid = uWid[0][i]; if (wid < 0 || wid >= vs) throw new IllegalArgumentException("Unigram wid out of bounds: " + wid);
            if (Float.isNaN(uniLp[wid])) uniC++; uniLp[wid] = uLp[0][i];
        }
        SparseRow[] biByV = new SparseRow[vs];
        for (RawTriRow r : rawBi) {
            if (r.vid < 0 || r.vid >= vs) throw new IllegalArgumentException("Bigram vid out of bounds: " + r.vid);
            validateRowWids(r.row.wids, vs, "b.wid"); biByV[r.vid] = r.row; biC += r.row.wids.length;
        }
        RawTriRow[] tArr = rawTri.toArray(new RawTriRow[0]);
        for (RawTriRow r : tArr) {
            if (r.uid < 0 || r.uid >= vs || r.vid < 0 || r.vid >= vs) throw new IllegalArgumentException("Trigram context out of bounds");
            validateRowWids(r.row.wids, vs, "t.wid");
        }
        Arrays.sort(tArr, Comparator.comparingLong(r -> packCtx(r.uid, r.vid)));
        long[] triK = new long[tArr.length]; SparseRow[] triR = new SparseRow[tArr.length];
        for (int i = 0; i < tArr.length; i++) { triK[i] = packCtx(tArr[i].uid, tArr[i].vid); triR[i] = tArr[i].row; triC += tArr[i].row.wids.length; }
        return new RamblerShobdoKnLm(w2id, uniLp, biByV, triK, triR, clm[0] != null ? clm[0] : new Char4GramBackoffLM(),
                params[0], params[1], params[2], params[3], params[4], uniC, biC, triC, sv[0]);
    }

    private static void validateRowWids(int[] wids, int vs, String lbl) {
        for (int w : wids) if (w < 0 || w >= vs) throw new IllegalArgumentException(lbl + " out of bounds: " + w);
    }

    private static final class SparseRowBuilder {
        int[] wids = new int[8]; float[] lps = new float[8]; int size = 0;
        void add(int w, float lp) { if (size == wids.length) { wids = Arrays.copyOf(wids, size * 2); lps = Arrays.copyOf(lps, size * 2); } wids[size] = w; lps[size++] = lp; }
        SparseRow build(float bo) { return new SparseRow(Arrays.copyOf(wids, size), Arrays.copyOf(lps, size), bo); }
    }

    private static SparseRowBuilder readPairsArray(StreamingJsonCursor cur) throws IOException {
        SparseRowBuilder b = new SparseRowBuilder();
        cur.forEachArrayItem("pairs array", () -> {
            cur.expect('['); cur.skipWs(); int wid = cur.readInt("pair.wid"); cur.nextComma();
            b.add(wid, (float) cur.readDouble("pair.lp")); cur.skipRemainingArrayTail();
        });
        return b;
    }

    @SuppressWarnings("unchecked")
    private static Char4GramBackoffLM readCharLmObject(StreamingJsonCursor cur) throws IOException {
        HashMap<String, Double>[] s = new HashMap[] {new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>()};
        HashMap<String, HashMap<String, Double>>[] n = new HashMap[] {new HashMap<>(), new HashMap<>(), new HashMap<>()};
        double[] cp = {-7.5, -2.2};
        cur.forEachObjectEntry("c", k -> {
            switch (k) {
                case "u" -> s[0] = readDoubleMap(cur); case "bo2" -> s[1] = readDoubleMap(cur); case "bo3" -> s[2] = readDoubleMap(cur);
                case "bo4" -> s[3] = readDoubleMap(cur); case "n2" -> n[0] = readNestedDoubleMap(cur); case "n3" -> n[1] = readNestedDoubleMap(cur);
                case "n4" -> n[2] = readNestedDoubleMap(cur); case "unk" -> cp[0] = cur.readDouble("c.unk");
                case "ref" -> cp[1] = cur.readDouble("c.ref"); default -> cur.skipValue(2);
            }
        });
        return new Char4GramBackoffLM(s[0], n[0], n[1], n[2], s[1], s[2], s[3], cp[0], cp[1]);
    }

    private static HashMap<String, Double> readDoubleMap(StreamingJsonCursor cur) throws IOException {
        HashMap<String, Double> out = new HashMap<>();
        if (cur.peek() == 'n') cur.readLiteral("null"); else cur.forEachObjectEntry("char map", k -> out.put(k, cur.readDouble("c.map")));
        return out;
    }
    private static HashMap<String, HashMap<String, Double>> readNestedDoubleMap(StreamingJsonCursor cur) throws IOException {
        HashMap<String, HashMap<String, Double>> out = new HashMap<>();
        if (cur.peek() == 'n') cur.readLiteral("null"); else cur.forEachObjectEntry("nested char map", k -> out.put(k, readDoubleMap(cur)));
        return out;
    }

    private interface JsonItemFn { void run() throws IOException; }
    private interface JsonKeyFn { void accept(String key) throws IOException; }

    private static final class StreamingJsonCursor {
        private final Reader in; private int lookahead; private boolean hasLookahead;
        StreamingJsonCursor(Reader in) { this.in = in; }
        int peek() throws IOException { if (!hasLookahead) { lookahead = in.read(); hasLookahead = true; } return lookahead; }
        int read() throws IOException { int c = peek(); hasLookahead = false; return c; }
        void skipWs() throws IOException { for (int c = peek(); c == ' ' || c == '\t' || c == '\n' || c == '\r'; c = peek()) read(); }
        void expect(char exp) throws IOException { int c = read(); if (c != exp) throw new IllegalArgumentException("Expected '" + exp + "' in KN3 JSON, got '" + (char) c + "'"); }
        void nextComma() throws IOException { skipWs(); expect(','); skipWs(); }

        void forEachArrayItem(String lbl, JsonItemFn fn) throws IOException {
            expect('['); skipWs(); if (peek() == ']') { read(); return; }
            for (;;) { skipWs(); fn.run(); skipWs(); int sep = read(); if (sep == ']') return; if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in " + lbl); }
        }
        void forEachObjectEntry(String lbl, JsonKeyFn fn) throws IOException {
            expect('{'); skipWs(); if (peek() == '}') { read(); return; }
            for (;;) { skipWs(); String k = readString(); skipWs(); expect(':'); skipWs(); fn.accept(k); skipWs(); int sep = read(); if (sep == '}') return; if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' in " + lbl); }
        }
        void skipRemainingArrayTail() throws IOException {
            for (;;) { skipWs(); int c = read(); if (c == ']') return; if (c == ',') skipValue(4); else throw new IllegalArgumentException("Expected ']' or ',' in KN3 array tuple"); }
        }
        String readNullAsEmpty() throws IOException { readLiteral("null"); return ""; }
        void readLiteral(String lit) throws IOException {
            for (int i = 0; i < lit.length(); i++) if (read() != lit.charAt(i)) throw new IllegalArgumentException("Invalid JSON literal expected '" + lit + "'");
        }
        String readString() throws IOException {
            expect('"'); StringBuilder sb = new StringBuilder();
            for (;;) {
                int c = read(); if (c < 0) throw new IllegalArgumentException("Unterminated JSON string"); if (c == '"') return sb.toString();
                if (c < 0x20) throw new IllegalArgumentException("Unescaped control char in JSON string"); if (c != '\\') { sb.append((char) c); continue; }
                int esc = read(); if (esc < 0) throw new IllegalArgumentException("Unterminated JSON escape");
                switch (esc) {
                    case '"', '\\', '/' -> sb.append((char) esc);
                    case 'b' -> sb.append('\b'); case 'f' -> sb.append('\f'); case 'n' -> sb.append('\n'); case 'r' -> sb.append('\r'); case 't' -> sb.append('\t');
                    case 'u' -> {
                        int code = 0; for (int k = 0; k < 4; k++) { int d = Character.digit(read(), 16); if (d < 0) throw new IllegalArgumentException("Invalid \\uXXXX escape"); code = (code << 4) | d; }
                        sb.append((char) code);
                    }
                    default -> throw new IllegalArgumentException("Invalid JSON escape '\\" + (char) esc + "'");
                }
            }
        }
        int readInt(String lbl) throws IOException {
            String tok = peek() == '"' ? readString() : readNumberToken();
            try { return Integer.parseInt(tok); } catch (NumberFormatException nfe) { throw new IllegalArgumentException("Expected integer for " + lbl + ", got '" + tok + "'", nfe); }
        }
        double readDouble(String lbl) throws IOException {
            String tok = peek() == '"' ? readString() : readNumberToken();
            try { double v = Double.parseDouble(tok); if (!Double.isFinite(v)) throw new IllegalArgumentException("Non-finite " + lbl); return v; }
            catch (NumberFormatException nfe) { throw new IllegalArgumentException("Expected number for " + lbl + ", got '" + tok + "'", nfe); }
        }
        private String readNumberToken() throws IOException {
            StringBuilder sb = new StringBuilder(16); int c = peek();
            if (c == '-') { sb.append((char) read()); c = peek(); }
            if (c == '0') sb.append((char) read()); else if (c >= '1' && c <= '9') while (peek() >= '0' && peek() <= '9') sb.append((char) read());
            else throw new IllegalArgumentException("Invalid JSON number start '" + (char) c + "'");
            if (peek() == '.') { sb.append((char) read()); if (peek() < '0' || peek() > '9') throw new IllegalArgumentException("Invalid JSON fraction"); while (peek() >= '0' && peek() <= '9') sb.append((char) read()); }
            if (peek() == 'e' || peek() == 'E') { sb.append((char) read()); if (peek() == '+' || peek() == '-') sb.append((char) read()); if (peek() < '0' || peek() > '9') throw new IllegalArgumentException("Invalid JSON exponent"); while (peek() >= '0' && peek() <= '9') sb.append((char) read()); }
            return sb.toString();
        }
        void skipValue(int depth) throws IOException {
            if (depth > 64) throw new IllegalArgumentException("JSON nesting exceeds max depth 64");
            skipWs(); int c = peek();
            switch (c) {
                case '{' -> forEachObjectEntry("skipping", k -> skipValue(depth + 1));
                case '[' -> forEachArrayItem("skipping", () -> skipValue(depth + 1));
                case '"' -> readString(); case 't' -> readLiteral("true"); case 'f' -> readLiteral("false"); case 'n' -> readLiteral("null");
                default -> { if (c == '-' || (c >= '0' && c <= '9')) readNumberToken(); else throw new IllegalArgumentException("Unexpected JSON char '" + (char) c + "'"); }
            }
        }
    }
}
