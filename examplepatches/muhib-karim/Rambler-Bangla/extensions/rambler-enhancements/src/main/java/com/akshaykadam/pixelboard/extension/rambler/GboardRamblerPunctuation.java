package com.akshaykadam.pixelboard.extension.rambler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;

/**
 * Pure-Java 4-State Bangla Auto-Punctuation model supporting {@code RBPN v1} (Quantized LogReg)
 * and {@code RBPN v2} (Linear-Chain Viterbi CRF). Strictly idempotent ({@code f(f(x)) == f(x)})
 * and zero-FP on already-punctuated text.
 */
public final class GboardRamblerPunctuation {
    public static final String MODE_SMART = "smart";
    public static final String MODE_DARI_ONLY = "dari_only";
    public static final String MODE_OFF = "off";

    private static final int NUM_CLASSES = 4;
    private static final int MAX_INPUT_CHARS = 2048;
    private static final int SINGLE_CHUNK_MAX_CHARS = 512;
    private static final int CHUNK_TARGET_CHARS = 480;
    private static final int CHUNK_PREFERRED_MIN_CHARS = 300;
    private static final float NEG_INF = -1e9f;
    private static final float NEG_INF_CHECK = -1e8f;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private static final HashSet<String> INTERROGATIVES = set(
            "কি", "কী", "কেন", "কোথায়", "কোথা", "কবে", "কখন", "কেমন", "কত", "কতগুলো", "কতগুলি",
            "কতটা", "কতজন", "কততম", "কতখানি", "কতটুকু", "কয়টা", "কয়টি", "কয়জন",
            "কোন", "কোন্", "কোনটা", "কোনটি", "কোনগুলো", "কে", "কারা", "কাকে", "কার", "কাদের",
            "কিসে", "কিসের", "কীসের", "কিভাবে", "কীভাবে", "কিরকম", "কীরকম", "নাকি", "কিনা");

    private static final HashSet<String> STRONG_QUESTION_WORDS = set(
            "কেন", "কোথায়", "কোথা", "কবে", "কখন", "কেমন", "কত", "কতগুলো", "কতগুলি",
            "কতটা", "কতজন", "কততম", "কতখানি", "কতটুকু", "কয়টা", "কয়টি", "কয়জন",
            "কোন", "কোন্", "কোনটা", "কোনটি", "কোনগুলো", "কে", "কারা", "কাকে", "কার", "কাদের",
            "কিসে", "কিসের", "কীসের", "কিভাবে", "কীভাবে", "কিরকম", "কীরকম");

    private static final HashSet<String> INDIRECT_OR_RELATIVE_MARKERS = set(
            "যে", "যিনি", "যারা", "যখন", "যেখানে", "যত", "যতটা", "যতগুলো", "যেন",
            "কিনা", "জানি", "জানিনা", "জানেন", "জানে", "বুঝি", "বুঝিনা", "নিশ্চিত");

    private static final HashSet<String> CLAUSE_STARTERS = set(
            "কিন্তু", "তবে", "তাহলে", "তাই", "কারণ", "যদি", "অথবা", "যাইহোক", "আসলে", "তারপর",
            "তারপরে", "এরপর", "অবশ্য", "নতুবা", "নাহলে", "এছাড়া", "তাছাড়া", "যেহেতু", "যদিও", "বরং", "সুতরাং");

    private static final HashSet<String> END_COPULAS = set(
            "না", "নি", "নেই", "নাই", "নয়", "আছে", "আছি", "আছো", "আছেন", "হয়", "হবে", "ছিল", "ছিলো");

    private static final HashSet<String> NEXT_CLAUSE_PRONOUNS = set(
            "আমি", "তুমি", "আপনি", "সে", "আমরা", "তোমরা", "তারা", "এটা", "ওটা", "আমার", "তোমার");

    private static final HashSet<String> END_QUESTION_WORDS = set(
            "না", "নাকি", "কেন", "কোথায়", "কবে", "কখন", "কেমন", "কত", "কি", "কী");

    private static final HashSet<String> KON_INDEF_NEXT = set("একটা", "একটি", "এক", "কিছু", "সমস্যা", "কাজ");
    private static final HashSet<String> Q_PARTICLES = set("নাকি", "কিনা", "কি", "কী");
    private static final HashSet<String> STRONG_CLAUSE_NEXT = set("তাহলে", "তবে", "কিন্তু", "তাই", "কারণ");

    private static final HashSet<String> INLINE_ABBREVIATIONS = set(
            "dr.", "mr.", "mrs.", "ms.", "prof.", "st.", "jr.", "sr.", "vs.", "etc.",
            "e.g.", "i.e.", "no.", "fig.", "vol.", "dept.", "govt.", "ltd.", "inc.", "co.", "approx.", "v.",
            "ড.", "ডা.", "মো.", "মি.", "নং.", "তাং.", "ইং.", "খ্রি.", "পৃ.", "সে.মি.", "কি.মি.", "মি.লি.");

    private static final String[] FINITE_VERB_SUFFIXES = {
            "লাম", "লেন", "লো", "লি", "ছি", "ছো", "ছে", "ছেন", "ছিলাম", "ছিল", "ছিলো", "ছিলেন",
            "বো", "বে", "বেন", "বা", "বি", "তাম", "তো", "তেন", "তেছি", "তেছে", "তেছো", "তেছেন",
            "েছি", "েছে", "েছো", "েছেন", "েছিলাম", "েছিল", "েছিলো", "েছিলেন"
    };

    private static final ThreadLocal<byte[]> UTF8_SCRATCH = ThreadLocal.withInitial(() -> new byte[128]);

    static final class Snapshot {
        final int version, vocabCount, suffixBuckets, numDense;
        final float scCurr, scPrev, scNext, scPrev2, scNext2, scSuf;
        final float[] bias, thresholds, startTrans, endTrans, trans, denseW;
        final byte[] vocabBlob, currQ, prevQ, nextQ, prev2Q, next2Q, sufQ;
        final int[] vocabOffsets;

        Snapshot(int version, int vocabCount, int suffixBuckets, int numDense,
                float scCurr, float scPrev, float scNext, float scPrev2, float scNext2, float scSuf,
                float[] bias, float[] thresholds, float[] startTrans, float[] endTrans, float[] trans,
                float[] denseW, byte[] vocabBlob, int[] vocabOffsets,
                byte[] currQ, byte[] prevQ, byte[] nextQ, byte[] prev2Q, byte[] next2Q, byte[] sufQ) {
            this.version = version;
            this.vocabCount = vocabCount;
            this.suffixBuckets = suffixBuckets;
            this.numDense = numDense;
            this.scCurr = scCurr;
            this.scPrev = scPrev;
            this.scNext = scNext;
            this.scPrev2 = scPrev2;
            this.scNext2 = scNext2;
            this.scSuf = scSuf;
            this.bias = bias;
            this.thresholds = thresholds;
            this.startTrans = startTrans;
            this.endTrans = endTrans;
            this.trans = trans;
            this.denseW = denseW;
            this.vocabBlob = vocabBlob;
            this.vocabOffsets = vocabOffsets;
            this.currQ = currQ;
            this.prevQ = prevQ;
            this.nextQ = nextQ;
            this.prev2Q = prev2Q;
            this.next2Q = next2Q;
            this.sufQ = sufQ;
        }
    }

    private static final Object LOAD_LOCK = new Object();
    private static volatile Snapshot snapshot;
    private static volatile boolean loading;
    private static volatile long lastLoadFailureMs;

    private GboardRamblerPunctuation() {}

    public static void preload() { if (snapshot == null) loadNow(); }

    private static boolean inFailureCooldown() {
        long failAt = lastLoadFailureMs;
        if (failAt == 0L) return false;
        long elapsed = System.currentTimeMillis() - failAt;
        return elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS;
    }

    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading || inFailureCooldown()) return;
        loadNow();
    }

    public static boolean isLoaded() { Snapshot s = snapshot; return s != null && s.vocabCount > 0; }

    public static String punctuate(String text, String mode) {
        if (text == null || text.isEmpty() || MODE_OFF.equalsIgnoreCase(mode) || text.length() > MAX_INPUT_CHARS) {
            return text;
        }
        return (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0)
                ? punctuateMultiline(text, mode)
                : punctuateSingleLine(text, mode);
    }

    private static String punctuateMultiline(String text, String mode) {
        int n = text.length(), pos = 0;
        StringBuilder out = new StringBuilder(n + 16);
        boolean changed = false;
        while (pos < n) {
            int nl = pos;
            while (nl < n && text.charAt(nl) != '\n' && text.charAt(nl) != '\r') nl++;
            if (nl > pos) {
                String line = text.substring(pos, nl);
                String punctLine = punctuateSingleLine(line, mode);
                out.append(punctLine);
                if (!punctLine.equals(line)) changed = true;
            }
            int sepEnd = nl;
            while (sepEnd < n && (text.charAt(sepEnd) == '\n' || text.charAt(sepEnd) == '\r')) sepEnd++;
            if (sepEnd > nl) out.append(text, nl, sepEnd);
            pos = sepEnd;
        }
        return changed ? out.toString() : text;
    }

    private static String punctuateSingleLine(String text, String mode) {
        if (hasExistingPunctuationOrMarkup(text)) return text;
        Snapshot s = snapshot;
        if (s == null) { loadNow(); s = snapshot; }
        if (s == null || s.vocabCount <= 0) return text;
        if (text.length() <= SINGLE_CHUNK_MAX_CHARS) return punctuateChunk(s, text, mode, true);

        int n = text.length(), pos = 0;
        StringBuilder out = new StringBuilder(n + 24);
        boolean changed = false;
        while (pos < n) {
            if (n - pos <= SINGLE_CHUNK_MAX_CHARS) {
                String chunk = text.substring(pos, n);
                String pChunk = punctuateChunk(s, chunk, mode, true);
                out.append(pChunk);
                if (!pChunk.equals(chunk)) changed = true;
                break;
            }
            int splitAt = chooseSafeChunkSplit(text, pos, n);
            if (splitAt <= pos || splitAt >= n) { out.append(text, pos, n); break; }
            int chunkEnd = splitAt, nextStart = splitAt;
            while (chunkEnd > pos && Character.isWhitespace(text.charAt(chunkEnd - 1))) chunkEnd--;
            while (nextStart < n && Character.isWhitespace(text.charAt(nextStart))) nextStart++;
            if (chunkEnd > pos) {
                String chunk = text.substring(pos, chunkEnd);
                String pChunk = punctuateChunk(s, chunk, mode, false);
                out.append(pChunk);
                if (!pChunk.equals(chunk)) changed = true;
            }
            if (nextStart > chunkEnd) out.append(text, chunkEnd, nextStart);
            pos = nextStart;
        }
        return changed ? out.toString() : text;
    }

    private static int chooseSafeChunkSplit(String text, int pos, int n) {
        int hardLimit = Math.min(n - 1, pos + CHUNK_TARGET_CHARS);
        int prefMin = Math.min(hardLimit, pos + CHUNK_PREFERRED_MIN_CHARS);
        int bestClauseSplit = -1, lastSpace = -1;
        for (int i = pos; i < hardLimit; ) {
            if (!Character.isWhitespace(text.charAt(i))) { i++; continue; }
            int wsStart = i;
            while (i < n && Character.isWhitespace(text.charAt(i))) i++;
            if (wsStart > pos) {
                lastSpace = wsStart;
                if (wsStart >= prefMin && i < n) {
                    int wEnd = i;
                    while (wEnd < n && !Character.isWhitespace(text.charAt(wEnd))) wEnd++;
                    if (wEnd > i && CLAUSE_STARTERS.contains(text.substring(i, wEnd))) bestClauseSplit = wsStart;
                }
            }
        }
        int chosen = bestClauseSplit > pos ? bestClauseSplit : lastSpace;
        if (chosen <= pos) return -1;
        if (n - chosen < 48 && countWordsInRange(text, chosen, n) < 3) {
            int back = chosen;
            for (int steps = 0; back > pos + 40 && steps < 3; steps++) {
                back--;
                while (back > pos + 40 && Character.isWhitespace(text.charAt(back))) back--;
                while (back > pos + 40 && !Character.isWhitespace(text.charAt(back))) back--;
                if (Character.isWhitespace(text.charAt(back)) && countWordsInRange(text, back, n) >= 3) return back;
            }
        }
        return chosen;
    }

    private static int countWordsInRange(String s, int from, int to) {
        int count = 0;
        boolean inWord = false;
        for (int i = from; i < to; i++) {
            if (Character.isWhitespace(s.charAt(i))) inWord = false;
            else if (!inWord) { inWord = true; count++; }
        }
        return count;
    }

    private static String punctuateChunk(Snapshot s, String text, String mode, boolean allowTerminalPunct) {
        ArrayList<String> spans = new ArrayList<>();
        ArrayList<Integer> wordSpanIndices = new ArrayList<>();
        ArrayList<String> words = new ArrayList<>();
        int n = text.length(), bnWordCount = 0, effectiveWords = 0;
        for (int i = 0; i < n; ) {
            boolean ws = Character.isWhitespace(text.charAt(i));
            int j = i + 1;
            while (j < n && Character.isWhitespace(text.charAt(j)) == ws) j++;
            String tok = text.substring(i, j);
            if (!ws) {
                wordSpanIndices.add(spans.size());
                words.add(tok);
                if (isPureBanglaWord(tok)) { bnWordCount++; effectiveWords++; }
                else if (isBanglaClockToken(tok)) { bnWordCount++; effectiveWords += 2; }
                else effectiveWords++;
            }
            spans.add(tok);
            i = j;
        }
        if (effectiveWords < 3 || bnWordCount < 2 || bnWordCount * 2 < effectiveWords) return text;

        boolean dariOnly = MODE_DARI_ONLY.equalsIgnoreCase(mode);
        int wCount = words.size();
        int[] vocabIds = new int[wCount];
        for (int idx = 0; idx < wCount; idx++) vocabIds[idx] = findVocabId(s, words.get(idx));

        char[] insertAfter = new char[wCount];
        boolean changed = (s.version >= 2 && s.trans != null)
                ? decodeViterbiV2(s, words, vocabIds, dariOnly, allowTerminalPunct, insertAfter)
                : decodeLogRegV1(s, words, vocabIds, dariOnly, allowTerminalPunct, insertAfter);
        if (!changed) return text;

        StringBuilder out = new StringBuilder(n + 8);
        int nextWordCursor = 0;
        for (int si = 0; si < spans.size(); si++) {
            out.append(spans.get(si));
            if (nextWordCursor < wCount && wordSpanIndices.get(nextWordCursor) == si) {
                char p = insertAfter[nextWordCursor++];
                if (p != 0) out.append(p);
            }
        }
        return out.toString();
    }

    private static boolean decodeLogRegV1(
            Snapshot s, ArrayList<String> words, int[] vocabIds,
            boolean dariOnly, boolean allowTerminalPunct, char[] insertAfter) {
        int wCount = words.size(), lastPunctIdx = -1;
        boolean changed = false;
        float[] logits = new float[NUM_CLASSES], probs = new float[NUM_CLASSES];
        for (int idx = 0; idx < wCount; idx++) {
            boolean isEnd = allowTerminalPunct && (idx == wCount - 1);
            if (!isPunctuatableToken(words.get(idx), isEnd)) continue;
            scorePosition(s, words, vocabIds, idx, allowTerminalPunct, logits);
            softmax(logits, probs);
            int best = 0;
            for (int c = 1; c < NUM_CLASSES; c++) if (probs[c] > probs[best]) best = c;
            if (best == 0 || (!isEnd && lastPunctIdx >= 0 && idx - lastPunctIdx < 2)) continue;
            if (probs[best] >= s.thresholds[best]) {
                char punct = stateToPunctChar(best, isEnd, dariOnly);
                if (punct != 0) { insertAfter[idx] = punct; lastPunctIdx = idx; changed = true; }
            }
        }
        return changed;
    }

    private static boolean decodeViterbiV2(
            Snapshot s, ArrayList<String> words, int[] vocabIds,
            boolean dariOnly, boolean allowTerminalPunct, char[] insertAfter) {
        int wCount = words.size();
        float[][] emit = new float[wCount][NUM_CLASSES], dp = new float[wCount][NUM_CLASSES];
        int[][] bp = new int[wCount][NUM_CLASSES];
        float rawEndComma = 0f;
        boolean hasRawEndComma = false;

        for (int t = 0; t < wCount; t++) {
            boolean isEnd = allowTerminalPunct && (t == wCount - 1);
            if (!isPunctuatableToken(words.get(t), isEnd)) {
                emit[t][0] = 0f;
                emit[t][1] = emit[t][2] = emit[t][3] = NEG_INF;
                continue;
            }
            scorePosition(s, words, vocabIds, t, allowTerminalPunct, emit[t]);
            if (isEnd) { rawEndComma = emit[t][1]; hasRawEndComma = true; emit[t][1] = NEG_INF; }
            if (dariOnly && !isEnd) emit[t][1] = emit[t][2] = emit[t][3] = NEG_INF;
        }

        for (int c = 0; c < NUM_CLASSES; c++) {
            dp[0][c] = (emit[0][c] <= NEG_INF_CHECK) ? NEG_INF : (s.startTrans[c] + emit[0][c]);
        }
        float[] trans = s.trans;
        for (int t = 1; t < wCount; t++) {
            for (int curr = 0; curr < NUM_CLASSES; curr++) {
                float em = emit[t][curr];
                if (em <= NEG_INF_CHECK) { dp[t][curr] = NEG_INF; continue; }
                float bestScore = NEG_INF;
                int bestPrev = 0;
                for (int prev = 0; prev < NUM_CLASSES; prev++) {
                    float prevDp = dp[t - 1][prev];
                    if (prevDp <= NEG_INF_CHECK) continue;
                    float cand = prevDp + trans[prev * NUM_CLASSES + curr] + em;
                    if (cand > bestScore) { bestScore = cand; bestPrev = prev; }
                }
                dp[t][curr] = bestScore;
                bp[t][curr] = bestPrev;
            }
        }

        int lastIdx = wCount - 1, bestLast = 0;
        float bestFinal = NEG_INF;
        for (int c = 0; c < NUM_CLASSES; c++) {
            float prevDp = dp[lastIdx][c];
            if (prevDp <= NEG_INF_CHECK) continue;
            float score = allowTerminalPunct ? (prevDp + s.endTrans[c]) : prevDp;
            if (score > bestFinal) { bestFinal = score; bestLast = c; }
        }

        int[] states = new int[wCount];
        states[lastIdx] = bestLast;
        for (int t = lastIdx - 1; t >= 0; t--) states[t] = bp[t + 1][states[t + 1]];
        if (hasRawEndComma) emit[lastIdx][1] = rawEndComma;

        boolean forcedTerminalQmark = false;
        if (allowTerminalPunct && !dariOnly && wCount >= 4 && isPunctuatableToken(words.get(lastIdx), true)
                && (states[lastIdx] == 0 || states[lastIdx] == 2)) {
            boolean hasStrongWh = false, hasIndirect = false;
            for (int k = Math.max(0, lastIdx - 14); k <= lastIdx; k++) {
                String tk = words.get(k);
                if (INDIRECT_OR_RELATIVE_MARKERS.contains(tk)) { hasIndirect = true; break; }
                if (STRONG_QUESTION_WORDS.contains(tk)) {
                    if ("কোন".equals(tk) && k + 1 <= lastIdx && KON_INDEF_NEXT.contains(words.get(k + 1))) continue;
                    hasStrongWh = true;
                }
            }
            if (hasStrongWh && !hasIndirect) { states[lastIdx] = 3; forcedTerminalQmark = true; }
        }

        boolean changed = false;
        int lastPunctIdx = -1;
        float[] probs = null, endLogits = null;
        for (int t = 0; t < wCount; t++) {
            int st = states[t];
            if (st == 0) continue;
            boolean isEnd = allowTerminalPunct && (t == lastIdx);
            if (!isEnd && lastPunctIdx >= 0 && t - lastPunctIdx < 2) continue;
            float thr = (isEnd && forcedTerminalQmark && st == 3)
                    ? 0f : (isEnd ? Math.min(s.thresholds[st], 0.35f) : s.thresholds[st]);
            if (thr > 0f) {
                if (probs == null) probs = new float[NUM_CLASSES];
                if (isEnd) {
                    if (endLogits == null) endLogits = new float[NUM_CLASSES];
                    for (int c = 0; c < NUM_CLASSES; c++) endLogits[c] = emit[t][c] + s.endTrans[c];
                    softmax(endLogits, probs);
                } else {
                    softmax(emit[t], probs);
                }
                if (probs[st] < thr) continue;
            }
            char punct = stateToPunctChar(st, isEnd, dariOnly);
            if (punct != 0) { insertAfter[t] = punct; lastPunctIdx = t; changed = true; }
        }
        return changed;
    }

    private static char stateToPunctChar(int state, boolean isEnd, boolean dariOnly) {
        if (state == 3) return !dariOnly ? '?' : (isEnd ? '\u0964' : 0);
        if (state == 2) return (!dariOnly || isEnd) ? '\u0964' : 0;
        return (state == 1 && !dariOnly && !isEnd) ? ',' : 0;
    }

    private static void addLexical(float[] logits, byte[] q, float scale, int stride, int id) {
        if (q == null || id < 0) return;
        for (int c = 0; c < NUM_CLASSES; c++) logits[c] += q[c * stride + id] * scale;
    }

    private static void scorePosition(
            Snapshot s, ArrayList<String> words, int[] vocabIds,
            int idx, boolean allowTerminalPunct, float[] logits) {
        int V = s.vocabCount, S = s.suffixBuckets, D = s.numDense, n = words.size();
        String w = words.get(idx);
        String nxt = idx + 1 < n ? words.get(idx + 1) : null;
        System.arraycopy(s.bias, 0, logits, 0, NUM_CLASSES);

        addLexical(logits, s.currQ, s.scCurr, V, vocabIds[idx]);
        if (idx + 1 < n) addLexical(logits, s.nextQ, s.scNext, V, vocabIds[idx + 1]);
        if (idx > 0) addLexical(logits, s.prevQ, s.scPrev, V, vocabIds[idx - 1]);
        if (idx >= 2) addLexical(logits, s.prev2Q, s.scPrev2, V, vocabIds[idx - 2]);
        if (idx + 2 < n) addLexical(logits, s.next2Q, s.scNext2, V, vocabIds[idx + 2]);

        for (int k = 2, wLen = w.length(); k <= 4 && wLen >= k; k++) {
            int b = (int) (Integer.toUnsignedLong(fnv1a32Utf8(w, wLen - k, wLen)) % S);
            addLexical(logits, s.sufQ, s.scSuf, S, b);
        }

        boolean isEnd = allowTerminalPunct && (idx == n - 1);
        int tailAfter = allowTerminalPunct ? (n - 1 - idx) : (n - 1 - idx + 4);
        boolean hasWhInWin = false;
        for (int k = Math.max(0, idx - 12); k <= idx; k++) {
            if (INTERROGATIVES.contains(words.get(k))) { hasWhInWin = true; break; }
        }
        boolean finiteVerb = hasFiniteVerbSuffix(w);
        boolean endCopula = END_COPULAS.contains(w);

        addDense(s, logits, D, 0, isEnd ? 1f : 0f);
        addDense(s, logits, D, 1, idx == 0 ? 1f : 0f);
        addDense(s, logits, D, 2, idx >= 3 ? 1f : 0f);
        addDense(s, logits, D, 3, idx >= 6 ? 1f : 0f);
        addDense(s, logits, D, 4, tailAfter >= 2 ? 1f : 0f);
        addDense(s, logits, D, 5, tailAfter >= 4 ? 1f : 0f);
        addDense(s, logits, D, 6, INTERROGATIVES.contains(w) ? 1f : 0f);
        addDense(s, logits, D, 7, (nxt != null && INTERROGATIVES.contains(nxt)) ? 1f : 0f);
        addDense(s, logits, D, 8, (nxt != null && CLAUSE_STARTERS.contains(nxt)) ? 1.5f : 0f);
        addDense(s, logits, D, 9, CLAUSE_STARTERS.contains(w) ? 1f : 0f);
        addDense(s, logits, D, 10, hasWhInWin ? 1f : 0f);
        addDense(s, logits, D, 11, (hasWhInWin && isEnd) ? 2.0f : 0f);
        addDense(s, logits, D, 12, (!hasWhInWin && isEnd) ? 2.0f : 0f);
        addDense(s, logits, D, 13, endCopula ? 1.2f : 0f);
        addDense(s, logits, D, 14, finiteVerb ? 1.2f : 0f);
        addDense(s, logits, D, 15, ((endCopula || finiteVerb) && nxt != null && NEXT_CLAUSE_PRONOUNS.contains(nxt)) ? 1.5f : 0f);
        addDense(s, logits, D, 16, Q_PARTICLES.contains(w) ? 1.5f : 0f);
        addDense(s, logits, D, 17, (w.endsWith("লে") || w.endsWith("য়ে") || w.endsWith("তে")) ? 1f : 0f);
        addDense(s, logits, D, 18, STRONG_CLAUSE_NEXT.contains(nxt) ? 1.5f : 0f);
        addDense(s, logits, D, 19, (isEnd && n <= 4) ? 1f : 0f);
        addDense(s, logits, D, 20, (idx > 0 && INTERROGATIVES.contains(words.get(idx - 1))) ? 1f : 0f);
        addDense(s, logits, D, 21, (idx >= 2 && INTERROGATIVES.contains(words.get(idx - 2))) ? 1f : 0f);
        addDense(s, logits, D, 22, (w.endsWith("ে") && !finiteVerb) ? 0.8f : 0f);
        addDense(s, logits, D, 23, (isEnd && END_QUESTION_WORDS.contains(w)) ? 1.5f : 0f);

        if (D > 24) {
            boolean isLatin = isLatinOrAlphanumToken(w);
            boolean isNumeric = isNumericOrClockToken(w);
            boolean isLoan = !isLatin && !isNumeric && isPureBanglaWord(w)
                    && GboardRamblerLoanSpell.isKnownLoanOutput(w);
            addDense(s, logits, D, 24, isLatin ? 1f : 0f);
            addDense(s, logits, D, 25, isNumeric ? 1f : 0f);
            addDense(s, logits, D, 26, isLoan ? 1f : 0f);
            addDense(s, logits, D, 27, (nxt != null && isLatinOrAlphanumToken(nxt)) ? 1f : 0f);
            addDense(s, logits, D, 28, (idx > 0 && CLAUSE_STARTERS.contains(words.get(idx - 1))) ? 1f : 0f);
            addDense(s, logits, D, 29, (isEnd && idx > 0 && INTERROGATIVES.contains(words.get(idx - 1))) ? 1.5f : 0f);
            addDense(s, logits, D, 30, (isEnd && (isLatin || isNumeric || isLoan)) ? 1.5f : 0f);
            addDense(s, logits, D, 31, idx >= 10 ? 1f : 0f);
        }
    }

    private static void addDense(Snapshot s, float[] logits, int D, int featIdx, float val) {
        if (val == 0f || featIdx >= D) return;
        for (int c = 0; c < NUM_CLASSES; c++) logits[c] += s.denseW[c * D + featIdx] * val;
    }

    private static void softmax(float[] logits, float[] out) {
        float max = Math.max(Math.max(logits[0], logits[1]), Math.max(logits[2], logits[3]));
        float sum = 0f;
        for (int c = 0; c < NUM_CLASSES; c++) { out[c] = (float) Math.exp(logits[c] - max); sum += out[c]; }
        if (sum > 0f) for (int c = 0; c < NUM_CLASSES; c++) out[c] /= sum;
    }

    private static boolean isDigitFlanked(String s, int i, int len) {
        return i > 0 && i + 1 < len && isAsciiOrBanglaDigit(s.charAt(i - 1)) && isAsciiOrBanglaDigit(s.charAt(i + 1));
    }

    private static boolean hasExistingPunctuationOrMarkup(String s) {
        int len = s.length(), trimmedEnd = len;
        while (trimmedEnd > 0 && Character.isWhitespace(s.charAt(trimmedEnd - 1))) trimmedEnd--;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == ':') { if (!isDigitFlanked(s, i, len)) return true; }
            else if (c == '.') {
                if (!isDigitFlanked(s, i, len) && !isInlineNonFinalAbbreviationDot(s, i, len, trimmedEnd)) return true;
            } else if (c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == ',' || c == ';'
                    || c == '\n' || c == '\r' || c == '@' || c == '/' || c == '#' || c == '\u2026'
                    || c == '"' || c == '=' || c == '+' || c == '*' || c == '<' || c == '>'
                    || c == '[' || c == ']' || c == '{' || c == '}' || c == '|' || c == '\\') {
                return true;
            }
        }
        return false;
    }

    private static boolean isInlineNonFinalAbbreviationDot(String s, int dotIdx, int len, int trimmedEnd) {
        int tokStart = dotIdx, tokEnd = dotIdx + 1;
        while (tokStart > 0 && !Character.isWhitespace(s.charAt(tokStart - 1))) tokStart--;
        while (tokEnd < len && !Character.isWhitespace(s.charAt(tokEnd))) tokEnd++;
        if (tokEnd >= trimmedEnd
                || (dotIdx + 1 < tokEnd && s.charAt(dotIdx + 1) == '.')
                || (dotIdx > tokStart && s.charAt(dotIdx - 1) == '.')) return false;
        String tok = s.substring(tokStart, tokEnd);
        return INLINE_ABBREVIATIONS.contains(tok) || INLINE_ABBREVIATIONS.contains(tok.toLowerCase(Locale.ROOT));
    }

    private static boolean isPunctuatableToken(String w, boolean isEnd) {
        return isPureBanglaWord(w) || isBanglaClockToken(w) || (isEnd && isSafeTerminalNonBanglaToken(w));
    }

    private static boolean isSafeTerminalNonBanglaToken(String w) {
        if (w == null || w.isEmpty()) return false;
        int len = w.length();
        char last = w.charAt(len - 1);
        if (last == '.' || last == '-' || last == ':' || last == '\'') return false;
        boolean hasAlnum = false;
        for (int i = 0; i < len; i++) {
            char c = w.charAt(i);
            if (GboardRamblerPayloadCodec.isAsciiLatin(c) || isAsciiOrBanglaDigit(c)
                    || (GboardRamblerPayloadCodec.isBengali(c) && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                    || c == '\u200c' || c == '\u200d') {
                hasAlnum = true;
            } else if ((c == '.' || c == ':') && isDigitFlanked(w, i, len)) {
                // Decimal, version, or clock separator
            } else if ((c == '-' || c == '\'') && i > 0 && i + 1 < len) {
                // Internal hyphen/apostrophe
            } else if ((c == '%' || c == '\u09f3') && i == len - 1 && hasAlnum) {
                // Trailing percent or Taka sign
            } else {
                return false;
            }
        }
        return hasAlnum;
    }

    private static boolean isLatinOrAlphanumToken(String w) {
        if (w == null || w.isEmpty() || !GboardRamblerPayloadCodec.isAsciiLatin(w.charAt(0))) return false;
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i);
            if (!GboardRamblerPayloadCodec.isAsciiLatin(c) && !(c >= '0' && c <= '9')
                    && c != '\'' && c != '.' && c != '-') return false;
        }
        return true;
    }

    private static boolean isNumericOrClockToken(String w) {
        if (w == null || w.isEmpty()) return false;
        int end = w.length();
        if (w.charAt(end - 1) == '%' && --end == 0) return false;
        if (!isAsciiOrBanglaDigit(w.charAt(0)) || !isAsciiOrBanglaDigit(w.charAt(end - 1))) return false;
        boolean prevSep = false;
        for (int i = 0; i < end; i++) {
            char c = w.charAt(i);
            if (isAsciiOrBanglaDigit(c)) prevSep = false;
            else if ((c == '.' || c == ':') && !prevSep) prevSep = true;
            else return false;
        }
        return !prevSep;
    }

    private static boolean isAsciiOrBanglaDigit(char c) {
        return (c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c);
    }

    private static boolean isBnNonDigitChar(char c) {
        return (GboardRamblerPayloadCodec.isBengali(c) && !GboardRamblerPayloadCodec.isBengaliDigit(c))
                || c == '\u200c' || c == '\u200d';
    }

    private static boolean isBanglaClockToken(String w) {
        if (w == null || w.length() < 5) return false;
        int colon = w.indexOf(':');
        if (colon <= 0 || colon + 1 >= w.length()) return false;
        for (int i = 0; i < colon; i++) if (!isAsciiOrBanglaDigit(w.charAt(i))) return false;
        int j = colon + 1;
        while (j < w.length() && isAsciiOrBanglaDigit(w.charAt(j))) j++;
        if (j == colon + 1 || j >= w.length()) return false;
        for (int i = j; i < w.length(); i++) if (!isBnNonDigitChar(w.charAt(i))) return false;
        return true;
    }

    private static boolean isPureBanglaWord(String w) {
        if (w == null || w.isEmpty()) return false;
        for (int i = 0; i < w.length(); i++) if (!isBnNonDigitChar(w.charAt(i))) return false;
        return true;
    }

    private static boolean hasFiniteVerbSuffix(String w) {
        for (String suf : FINITE_VERB_SUFFIXES) {
            if (w.length() >= suf.length() && w.endsWith(suf)) return true;
        }
        return false;
    }

    private static int findVocabId(Snapshot s, String word) {
        if (word == null || word.isEmpty() || s.vocabCount <= 0) return -1;
        int maxBytes = word.length() * 3 + 4;
        byte[] key = UTF8_SCRATCH.get();
        if (key == null || key.length < maxBytes) {
            key = new byte[Math.max(maxBytes, 128)];
            UTF8_SCRATCH.set(key);
        }
        int keyLen = GboardRamblerPayloadCodec.appendUtf8(key, 0, word);
        int lo = 0, hi = s.vocabCount - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int off = s.vocabOffsets[mid], entryLen = s.vocabOffsets[mid + 1] - off;
            int cmp = compareUnsignedBytes(s.vocabBlob, off, entryLen, key, keyLen);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -1;
    }

    private static int compareUnsignedBytes(byte[] a, int aOff, int aLen, byte[] b, int bLen) {
        for (int i = 0, min = Math.min(aLen, bLen); i < min; i++) {
            int diff = (a[aOff + i] & 0xFF) - (b[i] & 0xFF);
            if (diff != 0) return diff;
        }
        return aLen - bLen;
    }

    static int fnv1a32Utf8(String s, int start, int end) {
        int h = 0x811c9dc5;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                h = (h ^ c) * 0x01000193;
            } else if (c < 0x800) {
                h = ((h ^ (0xC0 | (c >>> 6))) * 0x01000193 ^ (0x80 | (c & 0x3F))) * 0x01000193;
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < end && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    h = (h ^ (0xF0 | (cp >>> 18))) * 0x01000193;
                    h = (h ^ (0x80 | ((cp >>> 12) & 0x3F))) * 0x01000193;
                    h = (h ^ (0x80 | ((cp >>> 6) & 0x3F))) * 0x01000193;
                    h = (h ^ (0x80 | (cp & 0x3F))) * 0x01000193;
                } else {
                    h = (h ^ 0x3F) * 0x01000193;
                }
            } else if (Character.isLowSurrogate(c)) {
                h = (h ^ 0x3F) * 0x01000193;
            } else {
                h = (h ^ (0xE0 | (c >>> 12))) * 0x01000193;
                h = (h ^ (0x80 | ((c >>> 6) & 0x3F))) * 0x01000193;
                h = (h ^ (0x80 | (c & 0x3F))) * 0x01000193;
            }
        }
        return h;
    }

    private static float[] readFloats(byte[] raw, int pos, int count) {
        float[] out = new float[count];
        for (int i = 0; i < count; i++) out[i] = GboardRamblerPayloadCodec.f32(raw, pos + i * 4);
        return out;
    }

    private static void loadNow() {
        if (snapshot != null || inFailureCooldown()) return;
        synchronized (LOAD_LOCK) {
            if (snapshot != null || inFailureCooldown()) return;
            loading = true;
            try {
                byte[] raw = GboardRamblerPayloadCodec.gunzipAll(
                        GboardRamblerPunctuationData.modelGzipBase64Chunks(), 90000);
                if (raw.length < 64 || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'P' || raw[3] != 'N') {
                    throw new IllegalStateException("Invalid RBPN header");
                }
                int ver = GboardRamblerPayloadCodec.u16(raw, 4);
                if (ver != 1 && ver != 2) throw new IllegalStateException("Unsupported RBPN version: " + ver);
                int V = GboardRamblerPayloadCodec.u16(raw, 6);
                int S = GboardRamblerPayloadCodec.u16(raw, 8);
                int D = GboardRamblerPayloadCodec.u16(raw, 10);
                int vLen = GboardRamblerPayloadCodec.s32(raw, 12);
                if (V <= 0 || S <= 0 || vLen < 0) throw new IllegalStateException("Invalid RBPN dimensions");

                float scC = GboardRamblerPayloadCodec.f32(raw, 16);
                float scP = 0f, scN, scP2 = 0f, scN2 = 0f, scS;
                int pos;
                if (ver == 1) {
                    scN = GboardRamblerPayloadCodec.f32(raw, 20);
                    scS = GboardRamblerPayloadCodec.f32(raw, 24);
                    pos = 28;
                } else {
                    if (raw.length < 168) throw new IllegalStateException("Truncated RBPN v2 header");
                    scP = GboardRamblerPayloadCodec.f32(raw, 20);
                    scN = GboardRamblerPayloadCodec.f32(raw, 24);
                    scP2 = GboardRamblerPayloadCodec.f32(raw, 28);
                    scN2 = GboardRamblerPayloadCodec.f32(raw, 32);
                    scS = GboardRamblerPayloadCodec.f32(raw, 36);
                    pos = 40;
                }

                float[] bias = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                float[] thresholds = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                float[] startTrans = null, endTrans = null, trans = null;
                if (ver == 2) {
                    startTrans = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                    endTrans = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                    trans = readFloats(raw, pos, NUM_CLASSES * NUM_CLASSES); pos += NUM_CLASSES * NUM_CLASSES * 4;
                }
                float[] denseW = readFloats(raw, pos, NUM_CLASSES * D); pos += NUM_CLASSES * D * 4;

                int vocabEnd = pos + vLen;
                if (vocabEnd > raw.length) throw new IllegalStateException("Truncated RBPN vocab payload");
                int actualBlobLen = 0;
                for (int p = pos; p < vocabEnd; p++) if (raw[p] != '\n') actualBlobLen++;
                byte[] vocabBlob = new byte[actualBlobLen];
                int[] vocabOffsets = new int[V + 1];
                int wIdx = 0, outP = 0;
                for (int p = pos; p < vocabEnd; p++) {
                    byte b = raw[p];
                    if (b == '\n') { if (wIdx + 1 < V) vocabOffsets[++wIdx] = outP; }
                    else vocabBlob[outP++] = b;
                }
                while (wIdx < V) vocabOffsets[++wIdx] = outP;
                pos = vocabEnd;

                int qVocabBytes = NUM_CLASSES * V, qSufBytes = NUM_CLASSES * S;
                int neededTail = (ver == 1 ? 2 * qVocabBytes : 5 * qVocabBytes) + qSufBytes;
                if (pos + neededTail > raw.length) throw new IllegalStateException("Truncated RBPN weight tables");

                byte[] currQ = Arrays.copyOfRange(raw, pos, pos += qVocabBytes);
                byte[] prevQ = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qVocabBytes) : null;
                byte[] nextQ = Arrays.copyOfRange(raw, pos, pos += qVocabBytes);
                byte[] prev2Q = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qVocabBytes) : null;
                byte[] next2Q = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qVocabBytes) : null;
                byte[] sufQ = Arrays.copyOfRange(raw, pos, pos + qSufBytes);

                snapshot = new Snapshot(ver, V, S, D, scC, scP, scN, scP2, scN2, scS,
                        bias, thresholds, startTrans, endTrans, trans, denseW,
                        vocabBlob, vocabOffsets, currQ, prevQ, nextQ, prev2Q, next2Q, sufQ);
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
            }
        }
    }

    private static HashSet<String> set(String... items) {
        return GboardRamblerPayloadCodec.stringSet(items);
    }
}
