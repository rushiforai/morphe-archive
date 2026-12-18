/*
 * Zero-dependency pure-Java Modified Kneser-Ney 3-Gram Word LM + 4-Gram Char Backoff LM.
 * Ported 1:1 from muhib-karim/shobdo (ModifiedKneserNeyLM.kt, Apache License 2.0).
 *
 * Copyright (C) 2026 muhib-karim & Shobdo contributors (Apache License 2.0)
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the Apache License 2.0 / GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackInputStream;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

/**
 * Compact memory-efficient Modified Kneser-Ney 3-gram word LM with 4-gram character backoff
 * ({@code shobdo-ear-kn3-lm.json.gz}, schema_version = 2) for Bangladeshi Bangla + Banglish CTC
 * beam/N-best rescoring. Uses primitive packed sorted arrays and streaming JSON parsing so mobile
 * heap usage stays tight.
 */
public final class RamblerShobdoKnLm {
    public static final int SCHEMA_VERSION = 2;
    public static final String ARTIFACT_FILENAME = "shobdo-ear-kn3-lm.json.gz";
    public static final String BOS = "<s>";
    public static final String EOS = "</s>";
    public static final String CHAR_BOS = "^";
    public static final String CHAR_EOS = "$";

    public static final float DEFAULT_LM_WEIGHT = 0.10f;
    public static final float DEFAULT_WORD_BONUS = 0.20f;
    public static final float DEFAULT_CHAR_BACKOFF_WEIGHT = 0.70f;
    public static final float FAST_CHAR_BACKOFF_WEIGHT = 0.0f;

    private static final Pattern KN_WHITESPACE_RE = Pattern.compile("[\\s\\u00a0\\p{Z}]+");
    private static final Pattern KN_TOKEN_RE = Pattern.compile("[\\u0980-\\u09ff]+|[a-z0-9]+(?:[-'][a-z0-9]+)*");
    private static final int KN_BN_HASANTA_CP = 0x09cd;
    private static final int GZIP_MAGIC_0 = 0x1f;
    private static final int GZIP_MAGIC_1 = 0x8b;

    public static final class HypothesisInput {
        public final String text;
        public final double acousticScore;

        public HypothesisInput(String text, double acousticScore) {
            this.text = text == null ? "" : text;
            this.acousticScore = acousticScore;
        }
    }

    public static final class RescoredHypothesis {
        public final String text;
        public final double score;
        public final double acousticScore;
        public final double lmScore;
        public final int wordCount;
        public final int oovCount;

        public RescoredHypothesis(
                String text, double score, double acousticScore, double lmScore, int wordCount, int oovCount) {
            this.text = text;
            this.score = score;
            this.acousticScore = acousticScore;
            this.lmScore = lmScore;
            this.wordCount = wordCount;
            this.oovCount = oovCount;
        }
    }

    private static final class SparseRow {
        final int[] wids;
        final float[] logps;
        final float backoff;

        SparseRow(int[] wids, float[] logps, float backoff) {
            this.wids = wids;
            this.logps = logps;
            this.backoff = backoff;
            sortByWid(this.wids, this.logps);
        }

        float findOrNaN(int wid) {
            int idx = Arrays.binarySearch(wids, wid);
            return idx >= 0 ? logps[idx] : Float.NaN;
        }

        private static void sortByWid(int[] ids, float[] vals) {
            int n = ids.length;
            if (n <= 1) return;
            for (int i = 1; i < n; i++) {
                int key = ids[i];
                float val = vals[i];
                int j = i - 1;
                while (j >= 0 && ids[j] > key) {
                    ids[j + 1] = ids[j];
                    vals[j + 1] = vals[j];
                    j--;
                }
                ids[j + 1] = key;
                vals[j + 1] = val;
            }
        }
    }

    private static final class RawBigramRow {
        final int vid;
        final SparseRow row;

        RawBigramRow(int vid, SparseRow row) {
            this.vid = vid;
            this.row = row;
        }
    }

    private static final class RawTrigramRow {
        final int uid;
        final int vid;
        final SparseRow row;

        RawTrigramRow(int uid, int vid, SparseRow row) {
            this.uid = uid;
            this.vid = vid;
            this.row = row;
        }
    }

    public static final class Char4GramBackoffLM {
        private final HashMap<String, Double> unigrams;
        private final HashMap<String, HashMap<String, Double>> n2;
        private final HashMap<String, HashMap<String, Double>> n3;
        private final HashMap<String, HashMap<String, Double>> n4;
        private final HashMap<String, Double> bo2;
        private final HashMap<String, Double> bo3;
        private final HashMap<String, Double> bo4;
        public final double unkCharLogp;
        public final double refAvgLogp;
        public final int numEntries;

        public Char4GramBackoffLM() {
            this(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(),
                    new HashMap<>(), new HashMap<>(), new HashMap<>(), -7.5, -2.2);
        }

        Char4GramBackoffLM(
                HashMap<String, Double> unigrams,
                HashMap<String, HashMap<String, Double>> n2,
                HashMap<String, HashMap<String, Double>> n3,
                HashMap<String, HashMap<String, Double>> n4,
                HashMap<String, Double> bo2,
                HashMap<String, Double> bo3,
                HashMap<String, Double> bo4,
                double unkCharLogp,
                double refAvgLogp) {
            this.unigrams = unigrams;
            this.n2 = n2;
            this.n3 = n3;
            this.n4 = n4;
            this.bo2 = bo2;
            this.bo3 = bo3;
            this.bo4 = bo4;
            this.unkCharLogp = unkCharLogp;
            this.refAvgLogp = refAvgLogp;
            int total = unigrams.size();
            for (HashMap<String, Double> m : n2.values()) total += m.size();
            for (HashMap<String, Double> m : n3.values()) total += m.size();
            for (HashMap<String, Double> m : n4.values()) total += m.size();
            this.numEntries = total;
        }

        public double charLogProb(String ch, String ctx) {
            String c = ctx == null ? "" : ctx;
            if (c.length() != c.codePointCount(0, c.length())) {
                return charLogProbCodePoints(ch, splitKnCodePoints(c));
            }
            if (c.length() >= 3) {
                String c3 = c.substring(c.length() - 3);
                HashMap<String, Double> row4 = n4.get(c3);
                if (row4 != null) {
                    Double hit = row4.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo4.get(c3);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + charLogProb(ch, c3.substring(1)));
                }
                c = c3.substring(1);
            }
            if (c.length() == 2) {
                HashMap<String, Double> row3 = n3.get(c);
                if (row3 != null) {
                    Double hit = row3.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo3.get(c);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + charLogProb(ch, c.substring(1)));
                }
                c = c.substring(1);
            }
            if (c.length() == 1) {
                HashMap<String, Double> row2 = n2.get(c);
                if (row2 != null) {
                    Double hit = row2.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo2.get(c);
                    Double uni = unigrams.get(ch);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + (uni != null ? uni : unkCharLogp));
                }
            }
            Double uni = unigrams.get(ch);
            return uni != null ? uni : unkCharLogp;
        }

        private double charLogProbCodePoints(String ch, List<String> ctxCps) {
            List<String> c = ctxCps;
            if (c.size() >= 3) {
                c = c.subList(c.size() - 3, c.size());
                String k3 = c.get(0) + c.get(1) + c.get(2);
                HashMap<String, Double> row4 = n4.get(k3);
                if (row4 != null) {
                    Double hit = row4.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo4.get(k3);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + charLogProbCodePoints(ch, c.subList(1, 3)));
                }
                c = c.subList(1, 3);
            }
            if (c.size() == 2) {
                String k2 = c.get(0) + c.get(1);
                HashMap<String, Double> row3 = n3.get(k2);
                if (row3 != null) {
                    Double hit = row3.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo3.get(k2);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + charLogProbCodePoints(ch, c.subList(1, 2)));
                }
                c = c.subList(1, 2);
            }
            if (c.size() == 1) {
                String k1 = c.get(0);
                HashMap<String, Double> row2 = n2.get(k1);
                if (row2 != null) {
                    Double hit = row2.get(ch);
                    if (hit != null) return hit;
                    Double bo = bo2.get(k1);
                    Double uni = unigrams.get(ch);
                    return Math.min(0.0, (bo != null ? bo : 0.0) + (uni != null ? uni : unkCharLogp));
                }
            }
            Double uni = unigrams.get(ch);
            return uni != null ? uni : unkCharLogp;
        }

        public double avgWordCharLogProb(String word, int maxOrder) {
            String w = normalizeKnText(word).toLowerCase(Locale.ROOT);
            if (w.isEmpty()) return unkCharLogp;
            List<String> wChars = splitKnCodePoints(w);
            int nSteps = wChars.size() + 1;
            ArrayList<String> padded = new ArrayList<>(nSteps + 3);
            padded.add(CHAR_BOS);
            padded.add(CHAR_BOS);
            padded.add(CHAR_BOS);
            padded.addAll(wChars);
            padded.add(CHAR_EOS);
            double total = 0.0;
            int ctxLen = Math.max(0, Math.min(maxOrder - 1, 3));
            for (int idx = 3; idx < 3 + nSteps; idx++) {
                String ctx;
                if (ctxLen > 0) {
                    StringBuilder sb = new StringBuilder(ctxLen);
                    for (int k = idx - ctxLen; k < idx; k++) sb.append(padded.get(k));
                    ctx = sb.toString();
                } else {
                    ctx = "";
                }
                total += charLogProb(padded.get(idx), ctx);
            }
            return (total / (double) nSteps) + banglaOrthographyPenaltyPerChar(w);
        }
    }

    private final HashMap<String, Integer> wordToId;
    private final float[] unigramLogps;
    private final SparseRow[] bigramsByVid;
    private final long[] triCtxKeys;
    private final SparseRow[] triRows;
    public final Char4GramBackoffLM charLm;
    public final double unkLogp;
    public final double tailUniLogp;
    public final double oovCeilLogp;
    public final double charSlope;
    public final double defaultCharBackoffWeight;
    public final int vocabSize;
    public final int bigramCount;
    public final int trigramCount;
    public final int schemaVersion;

    private RamblerShobdoKnLm(
            HashMap<String, Integer> wordToId,
            float[] unigramLogps,
            SparseRow[] bigramsByVid,
            long[] triCtxKeys,
            SparseRow[] triRows,
            Char4GramBackoffLM charLm,
            double unkLogp,
            double tailUniLogp,
            double oovCeilLogp,
            double charSlope,
            double defaultCharBackoffWeight,
            int vocabSize,
            int bigramCount,
            int trigramCount,
            int schemaVersion) {
        this.wordToId = wordToId;
        this.unigramLogps = unigramLogps;
        this.bigramsByVid = bigramsByVid;
        this.triCtxKeys = triCtxKeys;
        this.triRows = triRows;
        this.charLm = charLm;
        this.unkLogp = unkLogp;
        this.tailUniLogp = tailUniLogp;
        this.oovCeilLogp = oovCeilLogp;
        this.charSlope = charSlope;
        this.defaultCharBackoffWeight = defaultCharBackoffWeight;
        this.vocabSize = vocabSize;
        this.bigramCount = bigramCount;
        this.trigramCount = trigramCount;
        this.schemaVersion = schemaVersion;
    }

    public static RamblerShobdoKnLm fromFile(File file) throws IOException {
        if (file == null || !file.isFile()) {
            throw new IOException("KN3 LM file not found: " + file);
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return fromStream(fis);
        }
    }

    public static RamblerShobdoKnLm fromGzipBytes(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("KN3 LM payload bytes must not be empty");
        }
        return fromStream(new ByteArrayInputStream(bytes));
    }

    public static RamblerShobdoKnLm fromJson(String jsonText) throws IOException {
        if (jsonText == null || jsonText.trim().isEmpty()) {
            throw new IllegalArgumentException("KN3 LM JSON text must not be empty");
        }
        return parseFromReader(new StringReader(jsonText));
    }

    public static RamblerShobdoKnLm fromStream(InputStream rawIn) throws IOException {
        if (rawIn == null) {
            throw new IllegalArgumentException("KN3 LM stream must not be null");
        }
        PushbackInputStream pb = new PushbackInputStream(rawIn, 2);
        int b0 = pb.read();
        int b1 = b0 >= 0 ? pb.read() : -1;
        if (b1 >= 0) pb.unread(b1);
        if (b0 >= 0) pb.unread(b0);
        if (b0 < 0) {
            throw new IllegalArgumentException("KN3 LM payload must not be empty");
        }
        InputStream effective = (b0 == GZIP_MAGIC_0 && b1 == GZIP_MAGIC_1)
                ? new GZIPInputStream(pb, 32 * 1024)
                : pb;
        try (Reader reader = new BufferedReader(new InputStreamReader(effective, StandardCharsets.UTF_8), 32 * 1024)) {
            return parseFromReader(reader);
        }
    }

    public boolean containsWord(String word) {
        if (word == null) return false;
        Integer id = wordToId.get(word);
        return id != null && id >= 0 && id < unigramLogps.length && !Float.isNaN(unigramLogps[id]);
    }

    public double oovLogProb(String word, Double charBackoffWeight) {
        double cw = charBackoffWeight == null ? defaultCharBackoffWeight : Math.max(0.0, charBackoffWeight);
        if (cw <= 0.0 || charLm.numEntries == 0) {
            return unkLogp;
        }
        double avgClp = charLm.avgWordCharLogProb(word, 4);
        double alpha = Math.min(cw, 1.0);
        double baseOov = (1.0 - alpha) * unkLogp + alpha * tailUniLogp;
        double lp = baseOov + cw * charSlope * (avgClp - charLm.refAvgLogp);
        double floorLp = unkLogp - 8.0;
        double ceilLp = Math.min(oovCeilLogp, -0.5);
        if (lp < floorLp) return floorLp;
        if (lp > ceilLp) return ceilLp;
        return lp;
    }

    public double unigramLogProb(String word, Double charBackoffWeight) {
        Integer wid = wordToId.get(word);
        if (wid != null) {
            float hit = unigramLogps[wid];
            if (!Float.isNaN(hit)) return hit;
        }
        return oovLogProb(word, charBackoffWeight);
    }

    public double bigramLogProb(String word, String prev, Double charBackoffWeight) {
        if (prev == null) return unigramLogProb(word, charBackoffWeight);
        Integer vidObj = wordToId.get(prev);
        if (vidObj != null) {
            int vid = vidObj;
            SparseRow row = (vid >= 0 && vid < bigramsByVid.length) ? bigramsByVid[vid] : null;
            if (row != null) {
                Integer widObj = wordToId.get(word);
                if (widObj != null) {
                    float hit = row.findOrNaN(widObj);
                    if (!Float.isNaN(hit)) return hit;
                }
                return Math.min(0.0, (double) row.backoff + unigramLogProb(word, charBackoffWeight));
            }
        }
        return unigramLogProb(word, charBackoffWeight);
    }

    public double wordLogProb(String word, String prev, String prev2, Double charBackoffWeight) {
        if (prev2 != null && prev != null && triCtxKeys.length > 0) {
            Integer uidObj = wordToId.get(prev2);
            Integer vidObj = wordToId.get(prev);
            if (uidObj != null && vidObj != null) {
                long key = packCtx(uidObj, vidObj);
                int idx = Arrays.binarySearch(triCtxKeys, key);
                if (idx >= 0) {
                    SparseRow row = triRows[idx];
                    Integer widObj = wordToId.get(word);
                    if (widObj != null) {
                        float hit = row.findOrNaN(widObj);
                        if (!Float.isNaN(hit)) return hit;
                    }
                    return Math.min(0.0, (double) row.backoff + bigramLogProb(word, prev, charBackoffWeight));
                }
            }
        }
        return bigramLogProb(word, prev, charBackoffWeight);
    }

    public double scoreWords(List<String> words, boolean includeEos, Double charBackoffWeight) {
        if (words == null || words.isEmpty()) return 0.0;
        double total = 0.0;
        String p2 = BOS;
        String p1 = BOS;
        for (int i = 0; i < words.size(); i++) {
            String w = words.get(i);
            total += wordLogProb(w, p1, p2, charBackoffWeight);
            p2 = p1;
            p1 = w;
        }
        if (includeEos) {
            total += wordLogProb(EOS, p1, p2, charBackoffWeight);
        }
        return total;
    }

    public double score(String text) {
        return scoreWords(tokenizeKnText(text), true, null);
    }

    public double score(String text, boolean includeEos, Double charBackoffWeight) {
        return scoreWords(tokenizeKnText(text), includeEos, charBackoffWeight);
    }

    public int countOovWords(List<String> words) {
        if (words == null || words.isEmpty()) return 0;
        int count = 0;
        for (int i = 0; i < words.size(); i++) {
            if (!containsWord(words.get(i))) count++;
        }
        return count;
    }

    public List<RescoredHypothesis> rescoreCtcNbest(List<HypothesisInput> nbestHyps) {
        return rescoreCtcNbest(nbestHyps, this, DEFAULT_LM_WEIGHT, DEFAULT_WORD_BONUS, defaultCharBackoffWeight, true);
    }

    public List<RescoredHypothesis> rescoreCtcNbest(
            List<HypothesisInput> nbestHyps,
            double lmWeight,
            double wordBonus,
            double charBackoffWeight,
            boolean includeEos) {
        return rescoreCtcNbest(nbestHyps, this, lmWeight, wordBonus, charBackoffWeight, includeEos);
    }

    public static List<RescoredHypothesis> rescoreCtcNbest(
            List<HypothesisInput> nbestHyps,
            RamblerShobdoKnLm lm,
            double lmWeight,
            double wordBonus,
            double charBackoffWeight,
            boolean includeEos) {
        if (!Double.isFinite(lmWeight)) throw new IllegalArgumentException("lmWeight must be finite");
        if (!Double.isFinite(wordBonus)) throw new IllegalArgumentException("wordBonus must be finite");
        if (!Double.isFinite(charBackoffWeight)) throw new IllegalArgumentException("charBackoffWeight must be finite");
        if (nbestHyps == null || nbestHyps.isEmpty()) return Collections.emptyList();

        LinkedHashMap<String, Double> merged = new LinkedHashMap<>(nbestHyps.size() * 4 / 3 + 4);
        for (int i = 0; i < nbestHyps.size(); i++) {
            HypothesisInput hyp = nbestHyps.get(i);
            if (hyp == null) continue;
            String norm = normalizeKnText(hyp.text);
            Double existing = merged.get(norm);
            merged.put(norm, existing != null ? knLogAdd(existing, hyp.acousticScore) : hyp.acousticScore);
        }

        ArrayList<RescoredHypothesis> scored = new ArrayList<>(merged.size());
        for (Map.Entry<String, Double> entry : merged.entrySet()) {
            String normText = entry.getKey();
            double acScore = entry.getValue();
            List<String> toks = tokenizeKnText(normText);
            double lmScore = 0.0;
            int oovCount = 0;
            if (lm != null && !toks.isEmpty()) {
                lmScore = lm.scoreWords(toks, includeEos, charBackoffWeight);
                oovCount = lm.countOovWords(toks);
            }
            double totalScore = acScore + (lm != null ? lmWeight * lmScore : 0.0) + wordBonus * toks.size();
            scored.add(new RescoredHypothesis(normText, totalScore, acScore, lmScore, toks.size(), oovCount));
        }

        scored.sort((a, b) -> {
            int cmp = Double.compare(b.score, a.score);
            if (cmp != 0) return cmp;
            cmp = Double.compare(b.acousticScore, a.acousticScore);
            return cmp != 0 ? cmp : a.text.compareTo(b.text);
        });
        return scored;
    }

    public static String normalizeKnText(String text) {
        String raw = text == null ? "" : text.trim();
        if (raw.isEmpty()) return "";
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC);
        if (s.indexOf('\u09bc') >= 0) {
            s = s.replace("\u09a1\u09bc", "\u09dc")
                    .replace("\u09a2\u09bc", "\u09dd")
                    .replace("\u09af\u09bc", "\u09df");
        }
        return KN_WHITESPACE_RE.matcher(s).replaceAll(" ").trim();
    }

    public static List<String> tokenizeKnText(String text) {
        String norm = normalizeKnText(text).toLowerCase(Locale.ROOT);
        if (norm.isEmpty()) return Collections.emptyList();
        ArrayList<String> out = new ArrayList<>();
        Matcher m = KN_TOKEN_RE.matcher(norm);
        while (m.find()) {
            out.add(m.group());
        }
        return out;
    }

    public static double banglaOrthographyPenaltyPerChar(String word) {
        String s = word == null ? "" : word;
        if (s.isEmpty()) return -4.0;
        int n = s.codePointCount(0, s.length());
        if (n <= 0) return -4.0;
        double violations = 0.0;
        int idx = 0;
        int firstC = -1;
        int prevC = -1;
        while (idx < s.length()) {
            int curC = s.codePointAt(idx);
            if (firstC == -1) {
                firstC = curC;
                if (isBnMatra(curC) || curC == KN_BN_HASANTA_CP || isBnSign(curC)) {
                    violations += 1.5;
                }
            } else {
                if (prevC == KN_BN_HASANTA_CP && curC == KN_BN_HASANTA_CP) violations += 2.5;
                else if (isBnMatra(prevC) && curC == KN_BN_HASANTA_CP) violations += 2.0;
                else if (isBnMatra(prevC) && isBnMatra(curC)) violations += 2.0;
                else if (prevC == KN_BN_HASANTA_CP && isBnMatra(curC)) violations += 2.0;
                else if (isBnSign(prevC) && curC == KN_BN_HASANTA_CP) violations += 1.5;
            }
            prevC = curC;
            idx += Character.charCount(curC);
        }
        if (prevC == KN_BN_HASANTA_CP) {
            violations += 1.0;
        }
        if (violations <= 0.0) return 0.0;
        return -Math.min(6.0, 2.2 * violations / (double) Math.max(n, 1));
    }

    private static boolean isBnMatra(int cp) {
        return (cp >= 0x09be && cp <= 0x09c4) || cp == 0x09c7 || cp == 0x09c8
                || cp == 0x09cb || cp == 0x09cc || cp == 0x09d7;
    }

    private static boolean isBnSign(int cp) {
        return cp == 0x0981 || cp == 0x0982 || cp == 0x0983;
    }

    private static List<String> splitKnCodePoints(String text) {
        ArrayList<String> out = new ArrayList<>(text.length());
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            int count = Character.charCount(cp);
            out.add(text.substring(i, i + count));
            i += count;
        }
        return out;
    }

    static double knLogAdd(double a, double b) {
        if (a == Double.NEGATIVE_INFINITY) return b;
        if (b == Double.NEGATIVE_INFINITY) return a;
        if (a < b) {
            double t = a;
            a = b;
            b = t;
        }
        return a + Math.log1p(Math.exp(b - a));
    }

    private static long packCtx(int uid, int vid) {
        return (((long) uid) << 32) | (vid & 0xFFFFFFFFL);
    }

    // --- Streaming Zero-Allocation-Overhead JSON Parser ---

    private static RamblerShobdoKnLm parseFromReader(Reader reader) throws IOException {
        StreamingJsonCursor cur = new StreamingJsonCursor(reader);
        cur.skipWs();
        cur.expect('{');

        int schemaVersion = SCHEMA_VERSION;
        double unkLogp = -11.5;
        double tailUniLogp = -9.5;
        double oovCeilLogp = -7.0;
        double charSlope = 2.5;
        double defaultCw = DEFAULT_CHAR_BACKOFF_WEIGHT;
        Char4GramBackoffLM charLm = null;

        ArrayList<String> vocabList = new ArrayList<>();
        int[] uWids = new int[256];
        float[] uLps = new float[256];
        int uCount = 0;
        ArrayList<RawBigramRow> rawBigrams = new ArrayList<>();
        ArrayList<RawTrigramRow> rawTrigrams = new ArrayList<>();

        cur.skipWs();
        if (cur.peek() != '}') {
            while (true) {
                cur.skipWs();
                String key = cur.readString();
                cur.skipWs();
                cur.expect(':');
                cur.skipWs();
                switch (key) {
                    case "schema_version" -> {
                        schemaVersion = cur.readInt("schema_version");
                        if (schemaVersion != SCHEMA_VERSION) {
                            throw new IllegalArgumentException(
                                    "Unsupported ModifiedKneserNeyLM schema_version=" + schemaVersion);
                        }
                    }
                    case "v" -> {
                        cur.expect('[');
                        cur.skipWs();
                        if (cur.peek() != ']') {
                            while (true) {
                                cur.skipWs();
                                vocabList.add(cur.peek() == 'n' ? cur.readNullAsEmpty() : cur.readString());
                                cur.skipWs();
                                int sep = cur.read();
                                if (sep == ']') break;
                                if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in v");
                            }
                        } else {
                            cur.read();
                        }
                    }
                    case "u" -> {
                        cur.expect('[');
                        cur.skipWs();
                        if (cur.peek() != ']') {
                            while (true) {
                                cur.skipWs();
                                cur.expect('[');
                                cur.skipWs();
                                int wid = cur.readInt("u.wid");
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                float lp = (float) cur.readDouble("u.lp");
                                cur.skipRemainingArrayTail();
                                if (uCount == uWids.length) {
                                    int nextCap = uWids.length * 2;
                                    uWids = Arrays.copyOf(uWids, nextCap);
                                    uLps = Arrays.copyOf(uLps, nextCap);
                                }
                                uWids[uCount] = wid;
                                uLps[uCount] = lp;
                                uCount++;
                                cur.skipWs();
                                int sep = cur.read();
                                if (sep == ']') break;
                                if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in u");
                            }
                        } else {
                            cur.read();
                        }
                    }
                    case "b" -> {
                        cur.expect('[');
                        cur.skipWs();
                        if (cur.peek() != ']') {
                            while (true) {
                                cur.skipWs();
                                cur.expect('[');
                                cur.skipWs();
                                int vid = cur.readInt("b.vid");
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                SparseRowBuilder rowB = readPairsArray(cur);
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                float bo = (float) cur.readDouble("b.bo");
                                cur.skipRemainingArrayTail();
                                rawBigrams.add(new RawBigramRow(vid, rowB.build(bo)));
                                cur.skipWs();
                                int sep = cur.read();
                                if (sep == ']') break;
                                if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in b");
                            }
                        } else {
                            cur.read();
                        }
                    }
                    case "t" -> {
                        cur.expect('[');
                        cur.skipWs();
                        if (cur.peek() != ']') {
                            while (true) {
                                cur.skipWs();
                                cur.expect('[');
                                cur.skipWs();
                                int uid = cur.readInt("t.uid");
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                int vid = cur.readInt("t.vid");
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                SparseRowBuilder rowB = readPairsArray(cur);
                                cur.skipWs();
                                cur.expect(',');
                                cur.skipWs();
                                float bo = (float) cur.readDouble("t.bo");
                                cur.skipRemainingArrayTail();
                                rawTrigrams.add(new RawTrigramRow(uid, vid, rowB.build(bo)));
                                cur.skipWs();
                                int sep = cur.read();
                                if (sep == ']') break;
                                if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in t");
                            }
                        } else {
                            cur.read();
                        }
                    }
                    case "c" -> {
                        if (cur.peek() == 'n') {
                            cur.readLiteral("null");
                        } else {
                            charLm = readCharLmObject(cur);
                        }
                    }
                    case "unk" -> unkLogp = cur.readDouble("unk");
                    case "tail" -> tailUniLogp = cur.readDouble("tail");
                    case "ceil" -> oovCeilLogp = cur.readDouble("ceil");
                    case "slope" -> charSlope = cur.readDouble("slope");
                    case "cw" -> defaultCw = cur.readDouble("cw");
                    default -> cur.skipValue(1);
                }
                cur.skipWs();
                int sep = cur.read();
                if (sep == '}') break;
                if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' in KN3 root object");
            }
        } else {
            cur.read();
        }
        cur.skipWs();
        if (cur.peek() != -1) {
            throw new IllegalArgumentException("Unexpected trailing JSON content in KN3 LM");
        }

        int vSize = vocabList.size();
        HashMap<String, Integer> wordToId = new HashMap<>(vSize * 4 / 3 + 4);
        for (int i = 0; i < vSize; i++) {
            wordToId.put(vocabList.get(i), i);
        }

        float[] unigramLogps = new float[vSize];
        Arrays.fill(unigramLogps, Float.NaN);
        int uniCount = 0;
        for (int i = 0; i < uCount; i++) {
            int wid = uWids[i];
            if (wid < 0 || wid >= vSize) {
                throw new IllegalArgumentException("Unigram wid out of bounds: " + wid);
            }
            if (Float.isNaN(unigramLogps[wid])) uniCount++;
            unigramLogps[wid] = uLps[i];
        }

        SparseRow[] bigramsByVid = new SparseRow[vSize];
        int bigramCount = 0;
        for (int i = 0; i < rawBigrams.size(); i++) {
            RawBigramRow r = rawBigrams.get(i);
            if (r.vid < 0 || r.vid >= vSize) {
                throw new IllegalArgumentException("Bigram vid out of bounds: " + r.vid);
            }
            validateRowWids(r.row.wids, vSize, "b.wid");
            bigramsByVid[r.vid] = r.row;
            bigramCount += r.row.wids.length;
        }
        rawBigrams.clear();

        int tSize = rawTrigrams.size();
        RawTrigramRow[] tArr = rawTrigrams.toArray(new RawTrigramRow[0]);
        rawTrigrams.clear();
        for (RawTrigramRow r : tArr) {
            if (r.uid < 0 || r.uid >= vSize || r.vid < 0 || r.vid >= vSize) {
                throw new IllegalArgumentException("Trigram context out of bounds");
            }
            validateRowWids(r.row.wids, vSize, "t.wid");
        }
        Arrays.sort(tArr, Comparator.comparingLong(r -> packCtx(r.uid, r.vid)));
        long[] triCtxKeys = new long[tSize];
        SparseRow[] triRows = new SparseRow[tSize];
        int trigramCount = 0;
        for (int i = 0; i < tSize; i++) {
            triCtxKeys[i] = packCtx(tArr[i].uid, tArr[i].vid);
            triRows[i] = tArr[i].row;
            trigramCount += tArr[i].row.wids.length;
        }

        return new RamblerShobdoKnLm(
                wordToId,
                unigramLogps,
                bigramsByVid,
                triCtxKeys,
                triRows,
                charLm != null ? charLm : new Char4GramBackoffLM(),
                unkLogp,
                tailUniLogp,
                oovCeilLogp,
                charSlope,
                defaultCw,
                uniCount,
                bigramCount,
                trigramCount,
                schemaVersion);
    }

    private static void validateRowWids(int[] wids, int vSize, String label) {
        for (int wid : wids) {
            if (wid < 0 || wid >= vSize) {
                throw new IllegalArgumentException(label + " out of bounds: " + wid);
            }
        }
    }

    private static final class SparseRowBuilder {
        int[] wids = new int[8];
        float[] lps = new float[8];
        int size = 0;

        void add(int wid, float lp) {
            if (size == wids.length) {
                int cap = wids.length * 2;
                wids = Arrays.copyOf(wids, cap);
                lps = Arrays.copyOf(lps, cap);
            }
            wids[size] = wid;
            lps[size] = lp;
            size++;
        }

        SparseRow build(float bo) {
            return new SparseRow(Arrays.copyOf(wids, size), Arrays.copyOf(lps, size), bo);
        }
    }

    private static SparseRowBuilder readPairsArray(StreamingJsonCursor cur) throws IOException {
        SparseRowBuilder builder = new SparseRowBuilder();
        cur.expect('[');
        cur.skipWs();
        if (cur.peek() == ']') {
            cur.read();
            return builder;
        }
        while (true) {
            cur.skipWs();
            cur.expect('[');
            cur.skipWs();
            int wid = cur.readInt("pair.wid");
            cur.skipWs();
            cur.expect(',');
            cur.skipWs();
            float lp = (float) cur.readDouble("pair.lp");
            cur.skipRemainingArrayTail();
            builder.add(wid, lp);
            cur.skipWs();
            int sep = cur.read();
            if (sep == ']') break;
            if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' in pairs array");
        }
        return builder;
    }

    private static Char4GramBackoffLM readCharLmObject(StreamingJsonCursor cur) throws IOException {
        cur.expect('{');
        HashMap<String, Double> u = new HashMap<>();
        HashMap<String, HashMap<String, Double>> n2 = new HashMap<>();
        HashMap<String, HashMap<String, Double>> n3 = new HashMap<>();
        HashMap<String, HashMap<String, Double>> n4 = new HashMap<>();
        HashMap<String, Double> bo2 = new HashMap<>();
        HashMap<String, Double> bo3 = new HashMap<>();
        HashMap<String, Double> bo4 = new HashMap<>();
        double unk = -7.5;
        double ref = -2.2;

        cur.skipWs();
        if (cur.peek() != '}') {
            while (true) {
                cur.skipWs();
                String key = cur.readString();
                cur.skipWs();
                cur.expect(':');
                cur.skipWs();
                switch (key) {
                    case "u" -> u = readDoubleMap(cur);
                    case "n2" -> n2 = readNestedDoubleMap(cur);
                    case "n3" -> n3 = readNestedDoubleMap(cur);
                    case "n4" -> n4 = readNestedDoubleMap(cur);
                    case "bo2" -> bo2 = readDoubleMap(cur);
                    case "bo3" -> bo3 = readDoubleMap(cur);
                    case "bo4" -> bo4 = readDoubleMap(cur);
                    case "unk" -> unk = cur.readDouble("c.unk");
                    case "ref" -> ref = cur.readDouble("c.ref");
                    default -> cur.skipValue(2);
                }
                cur.skipWs();
                int sep = cur.read();
                if (sep == '}') break;
                if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' in c");
            }
        } else {
            cur.read();
        }
        return new Char4GramBackoffLM(u, n2, n3, n4, bo2, bo3, bo4, unk, ref);
    }

    private static HashMap<String, Double> readDoubleMap(StreamingJsonCursor cur) throws IOException {
        HashMap<String, Double> out = new HashMap<>();
        if (cur.peek() == 'n') {
            cur.readLiteral("null");
            return out;
        }
        cur.expect('{');
        cur.skipWs();
        if (cur.peek() == '}') {
            cur.read();
            return out;
        }
        while (true) {
            cur.skipWs();
            String k = cur.readString();
            cur.skipWs();
            cur.expect(':');
            cur.skipWs();
            out.put(k, cur.readDouble("c.map"));
            cur.skipWs();
            int sep = cur.read();
            if (sep == '}') break;
            if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' in char map");
        }
        return out;
    }

    private static HashMap<String, HashMap<String, Double>> readNestedDoubleMap(StreamingJsonCursor cur)
            throws IOException {
        HashMap<String, HashMap<String, Double>> out = new HashMap<>();
        if (cur.peek() == 'n') {
            cur.readLiteral("null");
            return out;
        }
        cur.expect('{');
        cur.skipWs();
        if (cur.peek() == '}') {
            cur.read();
            return out;
        }
        while (true) {
            cur.skipWs();
            String k = cur.readString();
            cur.skipWs();
            cur.expect(':');
            cur.skipWs();
            out.put(k, readDoubleMap(cur));
            cur.skipWs();
            int sep = cur.read();
            if (sep == '}') break;
            if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' in nested char map");
        }
        return out;
    }

    private static final class StreamingJsonCursor {
        private final Reader in;
        private int lookahead;
        private boolean hasLookahead;

        StreamingJsonCursor(Reader in) {
            this.in = in;
        }

        int peek() throws IOException {
            if (!hasLookahead) {
                lookahead = in.read();
                hasLookahead = true;
            }
            return lookahead;
        }

        int read() throws IOException {
            int c = peek();
            hasLookahead = false;
            return c;
        }

        void skipWs() throws IOException {
            while (true) {
                int c = peek();
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    read();
                } else {
                    return;
                }
            }
        }

        void expect(char expected) throws IOException {
            int c = read();
            if (c != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' in KN3 JSON, got '" + (char) c + "'");
            }
        }

        void skipRemainingArrayTail() throws IOException {
            while (true) {
                skipWs();
                int c = read();
                if (c == ']') return;
                if (c == ',') {
                    skipValue(4);
                    continue;
                }
                throw new IllegalArgumentException("Expected ']' or ',' in KN3 array tuple");
            }
        }

        String readNullAsEmpty() throws IOException {
            readLiteral("null");
            return "";
        }

        void readLiteral(String lit) throws IOException {
            for (int i = 0; i < lit.length(); i++) {
                int c = read();
                if (c != lit.charAt(i)) {
                    throw new IllegalArgumentException("Invalid JSON literal expected '" + lit + "'");
                }
            }
        }

        String readString() throws IOException {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                int c = read();
                if (c < 0) throw new IllegalArgumentException("Unterminated JSON string");
                if (c == '"') return sb.toString();
                if (c < 0x20) throw new IllegalArgumentException("Unescaped control char in JSON string");
                if (c == '\\') {
                    int esc = read();
                    if (esc < 0) throw new IllegalArgumentException("Unterminated JSON escape");
                    switch (esc) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            int code = 0;
                            for (int k = 0; k < 4; k++) {
                                int d = hexDigit(read());
                                if (d < 0) throw new IllegalArgumentException("Invalid \\uXXXX escape");
                                code = (code << 4) | d;
                            }
                            sb.append((char) code);
                        }
                        default -> throw new IllegalArgumentException("Invalid JSON escape '\\" + (char) esc + "'");
                    }
                } else {
                    sb.append((char) c);
                }
            }
        }

        private static int hexDigit(int c) {
            if (c >= '0' && c <= '9') return c - '0';
            if (c >= 'a' && c <= 'f') return c - 'a' + 10;
            if (c >= 'A' && c <= 'F') return c - 'A' + 10;
            return -1;
        }

        int readInt(String label) throws IOException {
            if (peek() == '"') {
                return Integer.parseInt(readString());
            }
            String token = readNumberToken();
            try {
                return Integer.parseInt(token);
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("Expected integer for " + label + ", got '" + token + "'", nfe);
            }
        }

        double readDouble(String label) throws IOException {
            if (peek() == '"') {
                double v = Double.parseDouble(readString());
                if (!Double.isFinite(v)) throw new IllegalArgumentException("Non-finite " + label);
                return v;
            }
            String token = readNumberToken();
            try {
                double v = Double.parseDouble(token);
                if (!Double.isFinite(v)) throw new IllegalArgumentException("Non-finite " + label);
                return v;
            } catch (NumberFormatException nfe) {
                throw new IllegalArgumentException("Expected number for " + label + ", got '" + token + "'", nfe);
            }
        }

        private String readNumberToken() throws IOException {
            StringBuilder sb = new StringBuilder(16);
            int c = peek();
            if (c == '-') {
                sb.append((char) read());
                c = peek();
            }
            if (c == '0') {
                sb.append((char) read());
            } else if (c >= '1' && c <= '9') {
                while (peek() >= '0' && peek() <= '9') sb.append((char) read());
            } else {
                throw new IllegalArgumentException("Invalid JSON number start '" + (char) c + "'");
            }
            if (peek() == '.') {
                sb.append((char) read());
                int d = peek();
                if (d < '0' || d > '9') throw new IllegalArgumentException("Invalid JSON fraction");
                while (peek() >= '0' && peek() <= '9') sb.append((char) read());
            }
            if (peek() == 'e' || peek() == 'E') {
                sb.append((char) read());
                if (peek() == '+' || peek() == '-') sb.append((char) read());
                int d = peek();
                if (d < '0' || d > '9') throw new IllegalArgumentException("Invalid JSON exponent");
                while (peek() >= '0' && peek() <= '9') sb.append((char) read());
            }
            return sb.toString();
        }

        void skipValue(int depth) throws IOException {
            if (depth > 64) throw new IllegalArgumentException("JSON nesting exceeds max depth 64");
            skipWs();
            int c = peek();
            switch (c) {
                case '{' -> {
                    read();
                    skipWs();
                    if (peek() == '}') { read(); return; }
                    while (true) {
                        skipWs();
                        readString();
                        skipWs();
                        expect(':');
                        skipValue(depth + 1);
                        skipWs();
                        int sep = read();
                        if (sep == '}') return;
                        if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}' while skipping");
                    }
                }
                case '[' -> {
                    read();
                    skipWs();
                    if (peek() == ']') { read(); return; }
                    while (true) {
                        skipValue(depth + 1);
                        skipWs();
                        int sep = read();
                        if (sep == ']') return;
                        if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']' while skipping");
                    }
                }
                case '"' -> readString();
                case 't' -> readLiteral("true");
                case 'f' -> readLiteral("false");
                case 'n' -> readLiteral("null");
                default -> {
                    if (c == '-' || (c >= '0' && c <= '9')) readNumberToken();
                    else throw new IllegalArgumentException("Unexpected JSON char '" + (char) c + "'");
                }
            }
        }
    }
}
