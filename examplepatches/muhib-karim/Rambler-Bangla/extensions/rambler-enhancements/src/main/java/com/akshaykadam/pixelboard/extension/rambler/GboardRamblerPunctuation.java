package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;

/** Pure-Java 4-State Bangla Auto-Punctuation model supporting {@code RBPN v1} (Quantized LogReg) and {@code RBPN v2} (Linear-Chain Viterbi CRF). Strictly idempotent ({@code f(f(x)) == f(x)}) and zero-FP on already-punctuated text. */
public final class GboardRamblerPunctuation {
    public static final String MODE_SMART = "smart", MODE_DARI_ONLY = "dari_only", MODE_OFF = "off";
    private static final int NUM_CLASSES = 4, MAX_INPUT_CHARS = 2048, SINGLE_CHUNK_MAX_CHARS = 512, CHUNK_TARGET_CHARS = 480, CHUNK_PREFERRED_MIN_CHARS = 300;
    private static final float NEG_INF = -1e9f, NEG_INF_CHECK = -1e8f;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private static final HashSet<String> INTERROGATIVES = wordSet("কি কী কেন কোথায় কোথা কবে কখন কেমন কত কতগুলো কতগুলি কতটা কতজন কততম কতখানি কতটুকু কয়টা কয়টি কয়জন কোন কোন্ কোনটা কোনটি কোনগুলো কে কারা কাকে কার কাদের কিসে কিসের কীসের কিভাবে কীভাবে কিরকম কীরকম নাকি কিনা");
    private static final HashSet<String> STRONG_QUESTION_WORDS = wordSet("কেন কোথায় কোথা কবে কখন কেমন কত কতগুলো কতগুলি কতটা কতজন কততম কতখানি কতটুকু কয়টা কয়টি কয়জন কোন কোন্ কোনটা কোনটি কোনগুলো কে কারা কাকে কার কাদের কিসে কিসের কীসের কিভাবে কীভাবে কিরকম কীরকম");
    private static final HashSet<String> INDIRECT_OR_RELATIVE_MARKERS = wordSet("যে যিনি যারা যখন যেখানে যত যতটা যতগুলো যেন কিনা জানি জানিনা জানেন জানে বুঝি বুঝিনা নিশ্চিত");
    private static final HashSet<String> CLAUSE_STARTERS = wordSet("কিন্তু তবে তাহলে তাই কারণ যদি অথবা যাইহোক আসলে তারপর তারপরে এরপর অবশ্য নতুবা নাহলে এছাড়া তাছাড়া যেহেতু যদিও বরং সুতরাং");
    private static final HashSet<String> END_COPULAS = wordSet("না নি নেই নাই নয় আছে আছি আছো আছেন হয় হবে ছিল ছিলো");
    private static final HashSet<String> NEXT_CLAUSE_PRONOUNS = wordSet("আমি তুমি আপনি সে আমরা তোমরা তারা এটা ওটা আমার তোমার");
    private static final HashSet<String> END_QUESTION_WORDS = wordSet("না নাকি কেন কোথায় কবে কখন কেমন কত কি কী");
    private static final HashSet<String> KON_INDEF_NEXT = wordSet("একটা একটি এক কিছু সমস্যা কাজ");
    private static final HashSet<String> Q_PARTICLES = wordSet("নাকি কিনা কি কী");
    private static final HashSet<String> STRONG_CLAUSE_NEXT = wordSet("তাহলে তবে কিন্তু তাই কারণ");
    private static final HashSet<String> INLINE_ABBREVIATIONS = wordSet("dr. mr. mrs. ms. prof. st. jr. sr. vs. etc. e.g. i.e. no. fig. vol. dept. govt. ltd. inc. co. approx. v. ড. ডা. মো. মি. নং. তাং. ইং. খ্রি. পৃ. সে.মি. কি.মি. মি.লি.");
    private static final String[] FINITE_VERB_SUFFIXES = {"লাম", "লেন", "লো", "লি", "ছি", "ছো", "ছে", "ছেন", "ছিলাম", "ছিল", "ছিলো", "ছিলেন", "বো", "বে", "বেন", "বা", "বি", "তাম", "তো", "তেন", "তেছি", "তেছে", "তেছো", "তেছেন", "েছি", "েছে", "েছো", "েছেন", "েছিলাম", "েছিল", "েছিলো", "েছিলেন"};

    static final class Snapshot {
        final int version, vocabCount, suffixBuckets, numDense;
        final float scCurr, scPrev, scNext, scPrev2, scNext2, scSuf;
        final float[] bias, thresholds, startTrans, endTrans, trans, denseW;
        final byte[] vocabBlob, currQ, prevQ, nextQ, prev2Q, next2Q, sufQ; final int[] vocabOffsets;
        Snapshot(int v, int vc, int sb, int nd, float sc, float sp, float sn, float sp2, float sn2, float ss,
                float[] bias, float[] thr, float[] st, float[] et, float[] tr, float[] dw,
                byte[] vb, int[] vo, byte[] cq, byte[] pq, byte[] nq, byte[] p2q, byte[] n2q, byte[] sq) {
            version = v; vocabCount = vc; suffixBuckets = sb; numDense = nd; scCurr = sc; scPrev = sp; scNext = sn; scPrev2 = sp2; scNext2 = sn2; scSuf = ss;
            this.bias = bias; thresholds = thr; startTrans = st; endTrans = et; trans = tr; denseW = dw;
            vocabBlob = vb; vocabOffsets = vo; currQ = cq; prevQ = pq; nextQ = nq; prev2Q = p2q; next2Q = n2q; sufQ = sq;
        }
    }

    private static final Object LOAD_LOCK = new Object();
    private static volatile Snapshot snapshot; private static volatile boolean loading; private static volatile long lastLoadFailureMs;
    private GboardRamblerPunctuation() {}

    public static void preload() { if (snapshot == null) loadNow(); }
    static void loadQuietlyIfNeeded() { if (snapshot == null && !loading && !inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) loadNow(); }
    public static boolean isLoaded() { Snapshot s = snapshot; return s != null && s.vocabCount > 0; }

    public static String punctuate(String text, String mode) {
        if (text == null || text.isEmpty() || MODE_OFF.equalsIgnoreCase(mode) || text.length() > MAX_INPUT_CHARS) return text;
        return (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) ? punctuateMultiline(text, mode) : punctuateSingleLine(text, mode);
    }

    private static String punctuateMultiline(String text, String mode) {
        int n = text.length(), pos = 0; StringBuilder out = new StringBuilder(n + 16); boolean changed = false;
        while (pos < n) {
            int nl = pos; while (nl < n && text.charAt(nl) != '\n' && text.charAt(nl) != '\r') nl++;
            if (nl > pos) { String l = text.substring(pos, nl), pl = punctuateSingleLine(l, mode); out.append(pl); if (!pl.equals(l)) changed = true; }
            int sep = nl; while (sep < n && (text.charAt(sep) == '\n' || text.charAt(sep) == '\r')) sep++;
            if (sep > nl) out.append(text, nl, sep); pos = sep;
        }
        return changed ? out.toString() : text;
    }

    private static String punctuateSingleLine(String text, String mode) {
        if (hasExistingPunctuationOrMarkup(text)) return text;
        Snapshot s = snapshot; if (s == null) { loadNow(); s = snapshot; }
        if (s == null || s.vocabCount <= 0) return text;
        if (text.length() <= SINGLE_CHUNK_MAX_CHARS) return punctuateChunk(s, text, mode, true);
        int n = text.length(), pos = 0; StringBuilder out = new StringBuilder(n + 24); boolean changed = false;
        while (pos < n) {
            if (n - pos <= SINGLE_CHUNK_MAX_CHARS) { String ch = text.substring(pos, n), pch = punctuateChunk(s, ch, mode, true); out.append(pch); if (!pch.equals(ch)) changed = true; break; }
            int splitAt = chooseSafeChunkSplit(text, pos, n); if (splitAt <= pos || splitAt >= n) { out.append(text, pos, n); break; }
            int cEnd = splitAt, nStart = splitAt;
            while (cEnd > pos && Character.isWhitespace(text.charAt(cEnd - 1))) cEnd--;
            while (nStart < n && Character.isWhitespace(text.charAt(nStart))) nStart++;
            if (cEnd > pos) { String ch = text.substring(pos, cEnd), pch = punctuateChunk(s, ch, mode, false); out.append(pch); if (!pch.equals(ch)) changed = true; }
            if (nStart > cEnd) out.append(text, cEnd, nStart); pos = nStart;
        }
        return changed ? out.toString() : text;
    }

    private static int chooseSafeChunkSplit(String text, int pos, int n) {
        int hardLimit = Math.min(n - 1, pos + CHUNK_TARGET_CHARS), prefMin = Math.min(hardLimit, pos + CHUNK_PREFERRED_MIN_CHARS), bestClause = -1, lastSpace = -1;
        for (int i = pos; i < hardLimit; ) {
            if (!Character.isWhitespace(text.charAt(i))) { i++; continue; }
            int wsStart = i; while (i < n && Character.isWhitespace(text.charAt(i))) i++;
            if (wsStart > pos) {
                lastSpace = wsStart;
                if (wsStart >= prefMin && i < n) {
                    int wEnd = i; while (wEnd < n && !Character.isWhitespace(text.charAt(wEnd))) wEnd++;
                    if (wEnd > i && CLAUSE_STARTERS.contains(text.substring(i, wEnd))) bestClause = wsStart;
                }
            }
        }
        int chosen = bestClause > pos ? bestClause : lastSpace; if (chosen <= pos) return -1;
        if (n - chosen < 48 && countWordsInRange(text, chosen, n) < 3) {
            for (int back = chosen, steps = 0; back > pos + 40 && steps < 3; steps++) {
                back--; while (back > pos + 40 && Character.isWhitespace(text.charAt(back))) back--; while (back > pos + 40 && !Character.isWhitespace(text.charAt(back))) back--;
                if (Character.isWhitespace(text.charAt(back)) && countWordsInRange(text, back, n) >= 3) return back;
            }
        }
        return chosen;
    }

    private static int countWordsInRange(String s, int from, int to) {
        int count = 0; boolean inW = false;
        for (int i = from; i < to; i++) { if (Character.isWhitespace(s.charAt(i))) inW = false; else if (!inW) { inW = true; count++; } }
        return count;
    }

    private static String punctuateChunk(Snapshot s, String text, String mode, boolean allowTerminal) {
        String[] spans = new String[64], words = new String[32]; int[] wordSpanIdx = new int[32];
        int n = text.length(), spanCount = 0, wCount = 0, bnWords = 0, effWords = 0;
        for (int i = 0; i < n; ) {
            boolean ws = Character.isWhitespace(text.charAt(i)); int j = i + 1;
            while (j < n && Character.isWhitespace(text.charAt(j)) == ws) j++;
            String tok = text.substring(i, j);
            if (!ws) {
                if (wCount == words.length) { words = Arrays.copyOf(words, wCount * 2); wordSpanIdx = Arrays.copyOf(wordSpanIdx, wCount * 2); }
                wordSpanIdx[wCount] = spanCount; words[wCount++] = tok;
                if (isPureBanglaWord(tok)) { bnWords++; effWords++; } else if (isBanglaClockToken(tok)) { bnWords++; effWords += 2; } else effWords++;
            }
            if (spanCount == spans.length) spans = Arrays.copyOf(spans, spanCount * 2);
            spans[spanCount++] = tok; i = j;
        }
        if (effWords < 3 || bnWords < 2 || bnWords * 2 < effWords) return text;
        boolean dariOnly = MODE_DARI_ONLY.equalsIgnoreCase(mode); int[] vocabIds = new int[wCount];
        for (int i = 0; i < wCount; i++) vocabIds[i] = bsearchUtf8Table(s.vocabBlob, s.vocabOffsets, s.vocabCount, words[i], false);
        char[] insertAfter = new char[wCount];
        boolean changed = (s.version >= 2 && s.trans != null)
                ? decodeViterbiV2(s, words, wCount, vocabIds, dariOnly, allowTerminal, insertAfter)
                : decodeLogRegV1(s, words, wCount, vocabIds, dariOnly, allowTerminal, insertAfter);
        if (!changed) return text;
        StringBuilder out = new StringBuilder(n + 8);
        for (int si = 0, nextWord = 0; si < spanCount; si++) {
            out.append(spans[si]); if (nextWord < wCount && wordSpanIdx[nextWord] == si) { char p = insertAfter[nextWord++]; if (p != 0) out.append(p); }
        }
        return out.toString();
    }

    private static boolean decodeLogRegV1(Snapshot s, String[] words, int wCount, int[] vocabIds, boolean dariOnly, boolean allowTerminal, char[] insertAfter) {
        int lastPunctIdx = -1; boolean changed = false; float[] logits = new float[NUM_CLASSES], probs = new float[NUM_CLASSES];
        for (int idx = 0; idx < wCount; idx++) {
            boolean isEnd = allowTerminal && (idx == wCount - 1); if (!isPunctuatableToken(words[idx], isEnd)) continue;
            scorePosition(s, words, wCount, vocabIds, idx, allowTerminal, logits, 0); softmax(logits, 0, probs);
            int best = 0; for (int c = 1; c < NUM_CLASSES; c++) if (probs[c] > probs[best]) best = c;
            if (best == 0 || (!isEnd && lastPunctIdx >= 0 && idx - lastPunctIdx < 2)) continue;
            if (probs[best] >= s.thresholds[best]) { char p = stateToPunctChar(best, isEnd, dariOnly); if (p != 0) { insertAfter[idx] = p; lastPunctIdx = idx; changed = true; } }
        }
        return changed;
    }

    private static boolean decodeViterbiV2(Snapshot s, String[] words, int wCount, int[] vocabIds, boolean dariOnly, boolean allowTerminal, char[] insertAfter) {
        float[] emit = new float[wCount * NUM_CLASSES], dp = new float[NUM_CLASSES], nextDp = new float[NUM_CLASSES], trans = s.trans;
        byte[] bp = new byte[wCount * NUM_CLASSES]; float rawEndComma = 0f; boolean hasRawEndComma = false;
        for (int t = 0; t < wCount; t++) {
            int off = t * NUM_CLASSES; boolean isEnd = allowTerminal && (t == wCount - 1);
            if (!isPunctuatableToken(words[t], isEnd)) { emit[off] = 0f; emit[off + 1] = emit[off + 2] = emit[off + 3] = NEG_INF; continue; }
            scorePosition(s, words, wCount, vocabIds, t, allowTerminal, emit, off);
            if (isEnd) { rawEndComma = emit[off + 1]; hasRawEndComma = true; emit[off + 1] = NEG_INF; }
            if (dariOnly && !isEnd) emit[off + 1] = emit[off + 2] = emit[off + 3] = NEG_INF;
        }
        for (int c = 0; c < NUM_CLASSES; c++) dp[c] = (emit[c] <= NEG_INF_CHECK) ? NEG_INF : (s.startTrans[c] + emit[c]);
        for (int t = 1; t < wCount; t++) {
            int off = t * NUM_CLASSES;
            for (int curr = 0; curr < NUM_CLASSES; curr++) {
                float em = emit[off + curr]; if (em <= NEG_INF_CHECK) { nextDp[curr] = NEG_INF; continue; }
                float bestSc = NEG_INF; byte bestPrev = 0;
                for (int prev = 0; prev < NUM_CLASSES; prev++) {
                    if (dp[prev] <= NEG_INF_CHECK) continue;
                    float cand = dp[prev] + trans[prev * NUM_CLASSES + curr] + em;
                    if (cand > bestSc) { bestSc = cand; bestPrev = (byte) prev; }
                }
                nextDp[curr] = bestSc; bp[off + curr] = bestPrev;
            }
            float[] tmp = dp; dp = nextDp; nextDp = tmp;
        }
        int lastIdx = wCount - 1, bestLast = 0; float bestFinal = NEG_INF;
        for (int c = 0; c < NUM_CLASSES; c++) { if (dp[c] <= NEG_INF_CHECK) continue; float sc = allowTerminal ? (dp[c] + s.endTrans[c]) : dp[c]; if (sc > bestFinal) { bestFinal = sc; bestLast = c; } }
        int[] states = new int[wCount]; states[lastIdx] = bestLast;
        for (int t = lastIdx - 1; t >= 0; t--) states[t] = bp[(t + 1) * NUM_CLASSES + states[t + 1]];
        if (hasRawEndComma) emit[lastIdx * NUM_CLASSES + 1] = rawEndComma;
        boolean forcedQ = false;
        if (allowTerminal && !dariOnly && wCount >= 4 && isPunctuatableToken(words[lastIdx], true) && (states[lastIdx] == 0 || states[lastIdx] == 2)) {
            boolean hasWh = false, hasInd = false;
            for (int k = Math.max(0, lastIdx - 14); k <= lastIdx; k++) {
                String tk = words[k]; if (INDIRECT_OR_RELATIVE_MARKERS.contains(tk)) { hasInd = true; break; }
                if (STRONG_QUESTION_WORDS.contains(tk) && !("কোন".equals(tk) && k + 1 <= lastIdx && KON_INDEF_NEXT.contains(words[k + 1]))) hasWh = true;
            }
            if (hasWh && !hasInd) { states[lastIdx] = 3; forcedQ = true; }
        }
        boolean changed = false; int lastPunctIdx = -1; float[] probs = null, endLogits = null;
        for (int t = 0; t < wCount; t++) {
            int st = states[t]; if (st == 0) continue; boolean isEnd = allowTerminal && (t == lastIdx);
            if (!isEnd && lastPunctIdx >= 0 && t - lastPunctIdx < 2) continue;
            float thr = (isEnd && forcedQ && st == 3) ? 0f : (isEnd ? Math.min(s.thresholds[st], 0.35f) : s.thresholds[st]);
            if (thr > 0f) {
                if (probs == null) probs = new float[NUM_CLASSES];
                int off = t * NUM_CLASSES;
                if (isEnd) { if (endLogits == null) endLogits = new float[NUM_CLASSES]; for (int c = 0; c < NUM_CLASSES; c++) endLogits[c] = emit[off + c] + s.endTrans[c]; softmax(endLogits, 0, probs); }
                else softmax(emit, off, probs);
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

    private static void addLexical(float[] l, int off, byte[] q, float sc, int stride, int id) { if (q != null && id >= 0) for (int c = 0; c < NUM_CLASSES; c++) l[off + c] += q[c * stride + id] * sc; }
    private static void df(float[] dw, float[] l, int off, int D, int i, float v) { if (v != 0f && i < D) for (int c = 0; c < NUM_CLASSES; c++) l[off + c] += dw[c * D + i] * v; }

    private static void scorePosition(Snapshot s, String[] words, int n, int[] vocabIds, int idx, boolean allowTerminal, float[] l, int o) {
        int V = s.vocabCount, S = s.suffixBuckets, D = s.numDense; float[] dw = s.denseW; String w = words[idx], nxt = idx + 1 < n ? words[idx + 1] : null;
        System.arraycopy(s.bias, 0, l, o, NUM_CLASSES);
        addLexical(l, o, s.currQ, s.scCurr, V, vocabIds[idx]); if (idx + 1 < n) addLexical(l, o, s.nextQ, s.scNext, V, vocabIds[idx + 1]);
        if (idx > 0) addLexical(l, o, s.prevQ, s.scPrev, V, vocabIds[idx - 1]); if (idx >= 2) addLexical(l, o, s.prev2Q, s.scPrev2, V, vocabIds[idx - 2]);
        if (idx + 2 < n) addLexical(l, o, s.next2Q, s.scNext2, V, vocabIds[idx + 2]);
        for (int k = 2, wLen = w.length(); k <= 4 && wLen >= k; k++) addLexical(l, o, s.sufQ, s.scSuf, S, (int) (Integer.toUnsignedLong(fnv1a32Utf8(w, wLen - k, wLen)) % S));
        boolean isEnd = allowTerminal && (idx == n - 1); int tailAfter = allowTerminal ? (n - 1 - idx) : (n - 1 - idx + 4); boolean hasWh = false;
        for (int k = Math.max(0, idx - 12); k <= idx; k++) if (INTERROGATIVES.contains(words[k])) { hasWh = true; break; }
        boolean finiteVerb = hasFiniteVerbSuffix(w), endCopula = END_COPULAS.contains(w);
        df(dw, l, o, D, 0, isEnd ? 1f : 0f); df(dw, l, o, D, 1, idx == 0 ? 1f : 0f); df(dw, l, o, D, 2, idx >= 3 ? 1f : 0f); df(dw, l, o, D, 3, idx >= 6 ? 1f : 0f);
        df(dw, l, o, D, 4, tailAfter >= 2 ? 1f : 0f); df(dw, l, o, D, 5, tailAfter >= 4 ? 1f : 0f); df(dw, l, o, D, 6, INTERROGATIVES.contains(w) ? 1f : 0f);
        df(dw, l, o, D, 7, (nxt != null && INTERROGATIVES.contains(nxt)) ? 1f : 0f); df(dw, l, o, D, 8, (nxt != null && CLAUSE_STARTERS.contains(nxt)) ? 1.5f : 0f);
        df(dw, l, o, D, 9, CLAUSE_STARTERS.contains(w) ? 1f : 0f); df(dw, l, o, D, 10, hasWh ? 1f : 0f); df(dw, l, o, D, 11, (hasWh && isEnd) ? 2.0f : 0f);
        df(dw, l, o, D, 12, (!hasWh && isEnd) ? 2.0f : 0f); df(dw, l, o, D, 13, endCopula ? 1.2f : 0f); df(dw, l, o, D, 14, finiteVerb ? 1.2f : 0f);
        df(dw, l, o, D, 15, ((endCopula || finiteVerb) && nxt != null && NEXT_CLAUSE_PRONOUNS.contains(nxt)) ? 1.5f : 0f); df(dw, l, o, D, 16, Q_PARTICLES.contains(w) ? 1.5f : 0f);
        df(dw, l, o, D, 17, (w.endsWith("লে") || w.endsWith("য়ে") || w.endsWith("তে")) ? 1f : 0f); df(dw, l, o, D, 18, STRONG_CLAUSE_NEXT.contains(nxt) ? 1.5f : 0f);
        df(dw, l, o, D, 19, (isEnd && n <= 4) ? 1f : 0f); df(dw, l, o, D, 20, (idx > 0 && INTERROGATIVES.contains(words[idx - 1])) ? 1f : 0f);
        df(dw, l, o, D, 21, (idx >= 2 && INTERROGATIVES.contains(words[idx - 2])) ? 1f : 0f); df(dw, l, o, D, 22, (w.endsWith("ে") && !finiteVerb) ? 0.8f : 0f);
        df(dw, l, o, D, 23, (isEnd && END_QUESTION_WORDS.contains(w)) ? 1.5f : 0f);
        if (D > 24) {
            boolean isLat = isLatinOrAlphanumToken(w), isNum = isNumericOrClockToken(w), isLoan = !isLat && !isNum && isPureBanglaWord(w) && GboardRamblerLoanSpell.isKnownLoanOutput(w);
            df(dw, l, o, D, 24, isLat ? 1f : 0f); df(dw, l, o, D, 25, isNum ? 1f : 0f); df(dw, l, o, D, 26, isLoan ? 1f : 0f);
            df(dw, l, o, D, 27, (nxt != null && isLatinOrAlphanumToken(nxt)) ? 1f : 0f); df(dw, l, o, D, 28, (idx > 0 && CLAUSE_STARTERS.contains(words[idx - 1])) ? 1f : 0f);
            df(dw, l, o, D, 29, (isEnd && idx > 0 && INTERROGATIVES.contains(words[idx - 1])) ? 1.5f : 0f); df(dw, l, o, D, 30, (isEnd && (isLat || isNum || isLoan)) ? 1.5f : 0f);
            df(dw, l, o, D, 31, idx >= 10 ? 1f : 0f);
        }
    }

    private static void softmax(float[] logits, int off, float[] out) {
        float max = Math.max(Math.max(logits[off], logits[off + 1]), Math.max(logits[off + 2], logits[off + 3])), sum = 0f;
        for (int c = 0; c < NUM_CLASSES; c++) { out[c] = (float) Math.exp(logits[off + c] - max); sum += out[c]; }
        if (sum > 0f) for (int c = 0; c < NUM_CLASSES; c++) out[c] /= sum;
    }

    private static boolean isDigitFlanked(String s, int i, int len) { return i > 0 && i + 1 < len && isAsciiOrBanglaDigit(s.charAt(i - 1)) && isAsciiOrBanglaDigit(s.charAt(i + 1)); }

    private static boolean hasExistingPunctuationOrMarkup(String s) {
        int len = s.length(), trimmedEnd = len; while (trimmedEnd > 0 && Character.isWhitespace(s.charAt(trimmedEnd - 1))) trimmedEnd--;
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == ':') { if (!isDigitFlanked(s, i, len)) return true; }
            else if (c == '.') { if (!isDigitFlanked(s, i, len) && !isInlineNonFinalAbbreviationDot(s, i, len, trimmedEnd)) return true; }
            else if ("\u0964\u0965?!,;\n\r@#/\u2026\"=+*<>[]{}|\\".indexOf(c) >= 0) return true;
        }
        return false;
    }

    private static boolean isInlineNonFinalAbbreviationDot(String s, int dotIdx, int len, int trimmedEnd) {
        int tokStart = dotIdx, tokEnd = dotIdx + 1;
        while (tokStart > 0 && !Character.isWhitespace(s.charAt(tokStart - 1))) tokStart--;
        while (tokEnd < len && !Character.isWhitespace(s.charAt(tokEnd))) tokEnd++;
        if (tokEnd >= trimmedEnd || (dotIdx + 1 < tokEnd && s.charAt(dotIdx + 1) == '.') || (dotIdx > tokStart && s.charAt(dotIdx - 1) == '.')) return false;
        String tok = s.substring(tokStart, tokEnd);
        return INLINE_ABBREVIATIONS.contains(tok) || INLINE_ABBREVIATIONS.contains(tok.toLowerCase(Locale.ROOT));
    }

    private static boolean isPunctuatableToken(String w, boolean isEnd) { return isPureBanglaWord(w) || isBanglaClockToken(w) || (isEnd && isSafeTerminalNonBanglaToken(w)); }

    private static boolean isSafeTerminalNonBanglaToken(String w) {
        if (w == null || w.isEmpty()) return false;
        int len = w.length(); char last = w.charAt(len - 1); if (last == '.' || last == '-' || last == ':' || last == '\'') return false;
        boolean hasAlnum = false;
        for (int i = 0; i < len; i++) {
            char c = w.charAt(i);
            if (isAsciiLatin(c) || isAsciiOrBanglaDigit(c) || (isBengali(c) && c != '\u0964' && c != '\u0965' && c != '\u09f7') || c == '\u200c' || c == '\u200d') hasAlnum = true;
            else if ((c == '.' || c == ':') && isDigitFlanked(w, i, len)) {} else if ((c == '-' || c == '\'') && i > 0 && i + 1 < len) {} else if ((c == '%' || c == '\u09f3') && i == len - 1 && hasAlnum) {} else return false;
        }
        return hasAlnum;
    }

    private static boolean isLatinOrAlphanumToken(String w) {
        if (w == null || w.isEmpty() || !isAsciiLatin(w.charAt(0))) return false;
        for (int i = 1; i < w.length(); i++) { char c = w.charAt(i); if (!isAsciiLatin(c) && !(c >= '0' && c <= '9') && c != '\'' && c != '.' && c != '-') return false; }
        return true;
    }

    private static boolean isNumericOrClockToken(String w) {
        if (w == null || w.isEmpty()) return false; int end = w.length(); if (w.charAt(end - 1) == '%' && --end == 0) return false;
        if (!isAsciiOrBanglaDigit(w.charAt(0)) || !isAsciiOrBanglaDigit(w.charAt(end - 1))) return false;
        boolean prevSep = false; for (int i = 0; i < end; i++) { char c = w.charAt(i); if (isAsciiOrBanglaDigit(c)) prevSep = false; else if ((c == '.' || c == ':') && !prevSep) prevSep = true; else return false; }
        return !prevSep;
    }

    private static boolean isAsciiOrBanglaDigit(char c) { return (c >= '0' && c <= '9') || isBengaliDigit(c); }
    private static boolean isBnNonDigitChar(char c) { return (isBengali(c) && !isBengaliDigit(c)) || c == '\u200c' || c == '\u200d'; }

    private static boolean isBanglaClockToken(String w) {
        if (w == null || w.length() < 5) return false; int colon = w.indexOf(':'); if (colon <= 0 || colon + 1 >= w.length()) return false;
        for (int i = 0; i < colon; i++) if (!isAsciiOrBanglaDigit(w.charAt(i))) return false;
        int j = colon + 1; while (j < w.length() && isAsciiOrBanglaDigit(w.charAt(j))) j++;
        if (j == colon + 1 || j >= w.length()) return false;
        for (int i = j; i < w.length(); i++) if (!isBnNonDigitChar(w.charAt(i))) return false;
        return true;
    }

    private static boolean isPureBanglaWord(String w) { if (w == null || w.isEmpty()) return false; for (int i = 0; i < w.length(); i++) if (!isBnNonDigitChar(w.charAt(i))) return false; return true; }
    private static boolean hasFiniteVerbSuffix(String w) { for (String suf : FINITE_VERB_SUFFIXES) if (w.length() >= suf.length() && w.endsWith(suf)) return true; return false; }
    static int fnv1a32Utf8(String s, int start, int end) { return GboardRamblerBanglaLMData.fnv1a32Utf8(s, start, end); }

    private static void loadNow() {
        if (snapshot != null || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return;
        synchronized (LOAD_LOCK) {
            if (snapshot != null || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return;
            loading = true;
            try {
                byte[] raw = gunzipAssetAll(GboardRamblerPunctuationData.assetName(), 136_000);
                if (!hasMagic(raw, 64, 0x5242504E)) throw new IllegalStateException("Invalid RBPN header");
                int ver = u16(raw, 4); if (ver != 1 && ver != 2) throw new IllegalStateException("Unsupported RBPN version: " + ver);
                int V = u16(raw, 6), S = u16(raw, 8), D = u16(raw, 10), vLen = s32(raw, 12);
                if (V <= 0 || S <= 0 || vLen < 0) throw new IllegalStateException("Invalid RBPN dimensions");
                if (ver == 2 && raw.length < 168) throw new IllegalStateException("Truncated RBPN v2 header");
                float scC = f32(raw, 16), scP = ver == 2 ? f32(raw, 20) : 0f, scN = f32(raw, ver == 1 ? 20 : 24);
                float scP2 = ver == 2 ? f32(raw, 28) : 0f, scN2 = ver == 2 ? f32(raw, 32) : 0f, scS = f32(raw, ver == 1 ? 24 : 36);
                int pos = ver == 1 ? 28 : 40;
                float[] bias = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                float[] thresholds = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                float[] startTrans = null, endTrans = null, trans = null;
                if (ver == 2) {
                    startTrans = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4; endTrans = readFloats(raw, pos, NUM_CLASSES); pos += NUM_CLASSES * 4;
                    trans = readFloats(raw, pos, NUM_CLASSES * NUM_CLASSES); pos += NUM_CLASSES * NUM_CLASSES * 4;
                }
                float[] denseW = readFloats(raw, pos, NUM_CLASSES * D); pos += NUM_CLASSES * D * 4;
                if (pos + vLen > raw.length) throw new IllegalStateException("Truncated RBPN vocab payload");
                int[] vocabOffsets = new int[V + 1]; byte[] vocabBlob = parseLineTable(raw, pos, vLen, V, false, vocabOffsets); pos += vLen;
                int qV = NUM_CLASSES * V, qS = NUM_CLASSES * S; if (pos + (ver == 1 ? 2 * qV : 5 * qV) + qS > raw.length) throw new IllegalStateException("Truncated RBPN weight tables");
                byte[] currQ = Arrays.copyOfRange(raw, pos, pos += qV), prevQ = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qV) : null;
                byte[] nextQ = Arrays.copyOfRange(raw, pos, pos += qV), prev2Q = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qV) : null;
                byte[] next2Q = ver == 2 ? Arrays.copyOfRange(raw, pos, pos += qV) : null, sufQ = Arrays.copyOfRange(raw, pos, pos + qS);
                snapshot = new Snapshot(ver, V, S, D, scC, scP, scN, scP2, scN2, scS, bias, thresholds, startTrans, endTrans, trans, denseW, vocabBlob, vocabOffsets, currQ, prevQ, nextQ, prev2Q, next2Q, sufQ);
                lastLoadFailureMs = 0L;
            } catch (Throwable err) { lastLoadFailureMs = System.currentTimeMillis(); }
            finally { loading = false; }
        }
    }
}
