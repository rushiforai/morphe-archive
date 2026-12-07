package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.zip.GZIPInputStream;

/**
 * Pure-Java Colab-trained 4-State Bangla Auto-Punctuation model ({@code RBPN v1}:
 * {@code NONE}, {@code COMMA (,)}, {@code DARI (।)}, {@code QMARK (?)}).
 *
 * <p>Strictly idempotent ({@code f(f(x)) == f(x)}) and zero-FP on already-punctuated text:
 * runs ONLY on unpunctuated Bengali utterances of &gt;= 3 words (skipping short fragments,
 * search queries, URLs/emails, and any utterance that already contains terminal or clause
 * punctuation). Payload ~35 KB gzip, ~180 KB heap, &lt;0.10 ms/utterance.</p>
 */
public final class GboardRamblerPunctuation {
    public static final String MODE_SMART = "smart";
    public static final String MODE_DARI_ONLY = "dari_only";
    public static final String MODE_OFF = "off";

    private static final int NUM_CLASSES = 4;
    private static final int MAX_INPUT_CHARS = 512;

    private static final HashSet<String> INTERROGATIVES = set(
            "কি", "কী", "কেন", "কোথায়", "কোথা", "কবে", "কখন", "কেমন", "কত", "কতগুলো", "কতটা",
            "কোন", "কোনটা", "কোনটি", "কোনগুলো", "কে", "কারা", "কাকে", "কার", "কাদের", "কিসে",
            "কিভাবে", "কীভাবে", "কিরকম", "কীরকম", "নাকি", "কিনা");

    private static final HashSet<String> CLAUSE_STARTERS = set(
            "কিন্তু", "তবে", "তাহলে", "তাই", "কারণ", "যদি", "অথবা", "যাইহোক", "আসলে", "তারপর",
            "তারপরে", "এরপর", "অবশ্য", "নতুবা", "নাহলে", "এছাড়া", "তাছাড়া", "যেহেতু", "যদিও",
            "বরং", "সুতরাং");

    private static final HashSet<String> END_COPULAS = set(
            "না", "নি", "নেই", "নাই", "নয়", "আছে", "আছি", "আছো", "আছেন", "হয়", "হবে", "ছিল", "ছিলো");

    private static final HashSet<String> NEXT_CLAUSE_PRONOUNS = set(
            "আমি", "তুমি", "আপনি", "সে", "আমরা", "তোমরা", "তারা", "এটা", "ওটা", "আমার", "তোমার");

    private static final HashSet<String> END_QUESTION_WORDS = set(
            "না", "নাকি", "কেন", "কোথায়", "কবে", "কখন", "কেমন", "কত", "কি", "কী");

    private static final String[] FINITE_VERB_SUFFIXES = new String[] {
            "লাম", "লেন", "লো", "লি", "ছি", "ছো", "ছে", "ছেন", "ছিলাম", "ছিল", "ছিলো", "ছিলেন",
            "বো", "বে", "বেন", "বা", "বি", "তাম", "তো", "তেন", "তেছি", "তেছে", "তেছো", "তেছেন",
            "েছি", "েছে", "েছো", "েছেন", "েছিলাম", "েছিল", "েছিলো", "েছিলেন"
    };

    static final class Snapshot {
        final int vocabCount;
        final int suffixBuckets;
        final int numDense;
        final float scCurr;
        final float scNext;
        final float scSuf;
        final float[] bias;       // [4]
        final float[] thresholds; // [4]
        final float[] denseW;     // [4 * numDense]
        final String[] vocab;     // sorted lexicographically
        final byte[] currQ;       // [4 * vocabCount]
        final byte[] nextQ;       // [4 * vocabCount]
        final byte[] sufQ;        // [4 * suffixBuckets]

        Snapshot(
                int vocabCount,
                int suffixBuckets,
                int numDense,
                float scCurr,
                float scNext,
                float scSuf,
                float[] bias,
                float[] thresholds,
                float[] denseW,
                String[] vocab,
                byte[] currQ,
                byte[] nextQ,
                byte[] sufQ) {
            this.vocabCount = vocabCount;
            this.suffixBuckets = suffixBuckets;
            this.numDense = numDense;
            this.scCurr = scCurr;
            this.scNext = scNext;
            this.scSuf = scSuf;
            this.bias = bias;
            this.thresholds = thresholds;
            this.denseW = denseW;
            this.vocab = vocab;
            this.currQ = currQ;
            this.nextQ = nextQ;
            this.sufQ = sufQ;
        }
    }

    private static volatile Snapshot snapshot;
    private static volatile long lastLoadFailureMs;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private GboardRamblerPunctuation() {}

    public static void preload() {
        if (snapshot == null) {
            loadNow();
        }
    }

    public static boolean isLoaded() {
        Snapshot s = snapshot;
        return s != null && s.vocabCount > 0;
    }

    /**
     * Restores missing Bangla punctuation ({@code ,}, {@code ।}, {@code ?}) on unpunctuated
     * Bengali utterances. Guaranteed idempotent: returns {@code text} untouched whenever it
     * already contains punctuation or URLs, or fewer than 3 Bengali words per line. Multi-line
     * text (e.g. after spoken {@code নতুন লাইন}) is punctuated line by line while preserving
     * exact line breaks.
     */
    public static String punctuate(String text, String mode) {
        if (text == null || text.isEmpty() || MODE_OFF.equalsIgnoreCase(mode)) {
            return text;
        }
        if (text.length() > MAX_INPUT_CHARS) {
            return text;
        }
        if (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
            return punctuateMultiline(text, mode);
        }
        return punctuateSingleLine(text, mode);
    }

    private static String punctuateMultiline(String text, String mode) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n + 16);
        boolean changed = false;
        int pos = 0;
        while (pos < n) {
            int nl = pos;
            while (nl < n && text.charAt(nl) != '\n' && text.charAt(nl) != '\r') {
                nl++;
            }
            if (nl > pos) {
                String line = text.substring(pos, nl);
                String punctLine = punctuateSingleLine(line, mode);
                out.append(punctLine);
                if (!punctLine.equals(line)) {
                    changed = true;
                }
            }
            int sepEnd = nl;
            while (sepEnd < n && (text.charAt(sepEnd) == '\n' || text.charAt(sepEnd) == '\r')) {
                sepEnd++;
            }
            if (sepEnd > nl) {
                out.append(text, nl, sepEnd);
            }
            pos = sepEnd;
        }
        return changed ? out.toString() : text;
    }

    private static String punctuateSingleLine(String text, String mode) {
        // Strict idempotency & safety: never re-punctuate text that already has punctuation/URLs/markup
        if (hasExistingPunctuationOrMarkup(text)) {
            return text;
        }

        Snapshot s = snapshot;
        if (s == null) {
            loadNow();
            s = snapshot;
        }
        if (s == null || s.vocabCount <= 0) {
            return text;
        }

        // Split into alternating word & whitespace spans
        ArrayList<String> spans = new ArrayList<>();
        ArrayList<Integer> wordSpanIndices = new ArrayList<>();
        ArrayList<String> words = new ArrayList<>();
        int n = text.length();
        int i = 0;
        int bnWordCount = 0;
        int effectiveWords = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                int j = i + 1;
                while (j < n && Character.isWhitespace(text.charAt(j))) {
                    j++;
                }
                spans.add(text.substring(i, j));
                i = j;
            } else {
                int j = i + 1;
                while (j < n && !Character.isWhitespace(text.charAt(j))) {
                    j++;
                }
                String tok = text.substring(i, j);
                wordSpanIndices.add(spans.size());
                spans.add(tok);
                words.add(tok);
                if (isPureBanglaWord(tok)) {
                    bnWordCount++;
                    effectiveWords++;
                } else if (isBanglaClockToken(tok)) {
                    // ITN collapses 2 spoken words ("সাড়ে পাঁচটায়" -> "৫:৩০টায়") into 1 token
                    bnWordCount++;
                    effectiveWords += 2;
                } else {
                    effectiveWords++;
                }
                i = j;
            }
        }
        // Require at least 3 spoken words and predominantly Bengali script
        if (effectiveWords < 3 || bnWordCount < 2 || bnWordCount * 2 < effectiveWords) {
            return text;
        }

        boolean dariOnly = MODE_DARI_ONLY.equalsIgnoreCase(mode);
        int wCount = words.size();
        char[] insertAfter = new char[wCount];
        boolean changed = false;
        float[] logits = new float[NUM_CLASSES];
        float[] probs = new float[NUM_CLASSES];

        int lastPunctIdx = -1;
        for (int idx = 0; idx < wCount; idx++) {
            String w = words.get(idx);
            if (!isPureBanglaWord(w)) {
                continue;
            }
            scorePosition(s, words, idx, logits);
            softmax(logits, probs);

            int best = 0;
            for (int c = 1; c < NUM_CLASSES; c++) {
                if (probs[c] > probs[best]) {
                    best = c;
                }
            }
            if (best == 0) {
                continue;
            }
            // Enforce minimum clause spacing (never put punctuation on consecutive words)
            if (idx != wCount - 1 && lastPunctIdx >= 0 && (idx - lastPunctIdx) < 2) {
                continue;
            }
            if (probs[best] >= s.thresholds[best]) {
                char punct = 0;
                if (best == 3) {
                    if (!dariOnly) {
                        punct = '?';
                    } else if (idx == wCount - 1) {
                        punct = '\u0964';
                    }
                } else if (best == 2) {
                    if (!dariOnly || idx == wCount - 1) {
                        punct = '\u0964';
                    }
                } else if (best == 1 && !dariOnly && idx < wCount - 1) {
                    punct = ',';
                }
                if (punct != 0) {
                    insertAfter[idx] = punct;
                    lastPunctIdx = idx;
                    changed = true;
                }
            }
        }

        if (!changed) {
            return text;
        }
        StringBuilder out = new StringBuilder(n + 8);
        int nextWordCursor = 0;
        for (int si = 0; si < spans.size(); si++) {
            out.append(spans.get(si));
            if (nextWordCursor < wCount && wordSpanIndices.get(nextWordCursor) == si) {
                char p = insertAfter[nextWordCursor];
                if (p != 0) {
                    out.append(p);
                }
                nextWordCursor++;
            }
        }
        return out.toString();
    }

    private static void scorePosition(Snapshot s, ArrayList<String> words, int idx, float[] logits) {
        int V = s.vocabCount;
        int S = s.suffixBuckets;
        int D = s.numDense;
        int n = words.size();
        String w = words.get(idx);
        String nxt = idx + 1 < n ? words.get(idx + 1) : null;

        for (int c = 0; c < NUM_CLASSES; c++) {
            logits[c] = s.bias[c];
        }

        int wid = Arrays.binarySearch(s.vocab, w);
        if (wid >= 0) {
            for (int c = 0; c < NUM_CLASSES; c++) {
                logits[c] += s.currQ[c * V + wid] * s.scCurr;
            }
        }
        if (nxt != null) {
            int nid = Arrays.binarySearch(s.vocab, nxt);
            if (nid >= 0) {
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.nextQ[c * V + nid] * s.scNext;
                }
            }
        }

        // Suffix buckets (2, 3, 4 chars, UTF-8 FNV-1a matching Python trainer 1:1)
        int wLen = w.length();
        for (int k = 2; k <= 4; k++) {
            if (wLen >= k) {
                int h = fnv1a32Utf8(w, wLen - k, wLen);
                int b = (int) (Integer.toUnsignedLong(h) % S);
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.sufQ[c * S + b] * s.scSuf;
                }
            }
        }

        // 24 dense structural features
        boolean isEnd = idx == n - 1;
        int winStart = Math.max(0, idx - 7);
        boolean hasWhInWin = false;
        for (int k = winStart; k <= idx; k++) {
            if (INTERROGATIVES.contains(words.get(k))) {
                hasWhInWin = true;
                break;
            }
        }
        boolean finiteVerb = hasFiniteVerbSuffix(w);
        boolean endCopula = END_COPULAS.contains(w);

        addDense(s, logits, D, 0, isEnd ? 1f : 0f);
        addDense(s, logits, D, 1, idx == 0 ? 1f : 0f);
        addDense(s, logits, D, 2, idx >= 3 ? 1f : 0f);
        addDense(s, logits, D, 3, idx >= 6 ? 1f : 0f);
        addDense(s, logits, D, 4, (n - 1 - idx) >= 2 ? 1f : 0f);
        addDense(s, logits, D, 5, (n - 1 - idx) >= 4 ? 1f : 0f);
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
        addDense(s, logits, D, 16, ("নাকি".equals(w) || "কিনা".equals(w) || "কি".equals(w) || "কী".equals(w)) ? 1.5f : 0f);
        addDense(s, logits, D, 17, (w.endsWith("লে") || w.endsWith("য়ে") || w.endsWith("তে")) ? 1f : 0f);
        addDense(s, logits, D, 18, ("তাহলে".equals(nxt) || "তবে".equals(nxt) || "কিন্তু".equals(nxt) || "তাই".equals(nxt) || "কারণ".equals(nxt)) ? 1.5f : 0f);
        addDense(s, logits, D, 19, (isEnd && n <= 2) ? 1f : 0f);
        addDense(s, logits, D, 20, (idx > 0 && INTERROGATIVES.contains(words.get(idx - 1))) ? 1f : 0f);
        addDense(s, logits, D, 21, (idx >= 2 && INTERROGATIVES.contains(words.get(idx - 2))) ? 1f : 0f);
        addDense(s, logits, D, 22, (w.endsWith("ে") && !finiteVerb) ? 0.8f : 0f);
        addDense(s, logits, D, 23, (isEnd && END_QUESTION_WORDS.contains(w)) ? 1.5f : 0f);
    }

    private static void addDense(Snapshot s, float[] logits, int D, int featIdx, float val) {
        if (val == 0f || featIdx >= D) {
            return;
        }
        for (int c = 0; c < NUM_CLASSES; c++) {
            logits[c] += s.denseW[c * D + featIdx] * val;
        }
    }

    private static void softmax(float[] logits, float[] out) {
        float max = logits[0];
        for (int c = 1; c < NUM_CLASSES; c++) {
            if (logits[c] > max) {
                max = logits[c];
            }
        }
        float sum = 0f;
        for (int c = 0; c < NUM_CLASSES; c++) {
            float e = (float) Math.exp(logits[c] - max);
            out[c] = e;
            sum += e;
        }
        if (sum > 0f) {
            for (int c = 0; c < NUM_CLASSES; c++) {
                out[c] /= sum;
            }
        }
    }

    private static boolean hasExistingPunctuationOrMarkup(String s) {
        int len = s.length();
        for (int i = 0; i < len; i++) {
            char c = s.charAt(i);
            if (c == ':') {
                // Allow digit-flanked clock/ratio colons (e.g. "৫:৩০টায়", "5:30") from ITN
                if (i > 0 && i + 1 < len
                        && isAsciiOrBanglaDigit(s.charAt(i - 1))
                        && isAsciiOrBanglaDigit(s.charAt(i + 1))) {
                    continue;
                }
                return true;
            }
            if (c == '.' || c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == ','
                    || c == ';' || c == '\n' || c == '\r' || c == '@' || c == '/'
                    || c == '#' || c == '\u2026' || c == '"' || c == '=' || c == '+' || c == '*'
                    || c == '<' || c == '>' || c == '[' || c == ']' || c == '{' || c == '}'
                    || c == '|' || c == '\\') {
                return true;
            }
        }
        return false;
    }

    private static boolean isAsciiOrBanglaDigit(char c) {
        return (c >= '0' && c <= '9') || (c >= '\u09e6' && c <= '\u09ef');
    }

    private static boolean isBanglaClockToken(String w) {
        if (w == null || w.length() < 5) {
            return false;
        }
        int colon = w.indexOf(':');
        if (colon <= 0 || colon + 1 >= w.length()) {
            return false;
        }
        for (int i = 0; i < colon; i++) {
            if (!isAsciiOrBanglaDigit(w.charAt(i))) {
                return false;
            }
        }
        int j = colon + 1;
        int minDigits = 0;
        while (j < w.length() && isAsciiOrBanglaDigit(w.charAt(j))) {
            j++;
            minDigits++;
        }
        if (minDigits == 0 || j >= w.length()) {
            return false;
        }
        for (int i = j; i < w.length(); i++) {
            char c = w.charAt(i);
            boolean bn = (c >= '\u0980' && c <= '\u09ff' && !(c >= '\u09e6' && c <= '\u09ef'))
                    || c == '\u200c' || c == '\u200d';
            if (!bn) {
                return false;
            }
        }
        return true;
    }

    private static boolean isPureBanglaWord(String w) {
        if (w == null || w.isEmpty()) {
            return false;
        }
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            boolean bn = (c >= '\u0980' && c <= '\u09ff' && !(c >= '\u09e6' && c <= '\u09ef'))
                    || c == '\u200c' || c == '\u200d';
            if (!bn) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasFiniteVerbSuffix(String w) {
        for (String suf : FINITE_VERB_SUFFIXES) {
            if (w.length() >= suf.length() && w.endsWith(suf)) {
                return true;
            }
        }
        return false;
    }

    static int fnv1a32Utf8(String s, int start, int end) {
        byte[] utf8 = s.substring(start, end).getBytes(StandardCharsets.UTF_8);
        int h = 0x811c9dc5;
        for (byte b : utf8) {
            h ^= (b & 0xFF);
            h *= 0x01000193;
        }
        return h;
    }

    private static void loadNow() {
        if (snapshot != null) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        synchronized (GboardRamblerPunctuation.class) {
            if (snapshot != null) {
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    return;
                }
            }
            try {
                byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(
                        GboardRamblerPunctuationData.modelGzipBase64Chunks());
                byte[] raw = gunzipAll(gz);
                if (raw.length < 64 || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'P' || raw[3] != 'N') {
                    throw new IllegalStateException("Invalid RBPN header");
                }
                int ver = u16(raw, 4);
                if (ver != 1) {
                    throw new IllegalStateException("Unsupported RBPN version: " + ver);
                }
                int V = u16(raw, 6);
                int S = u16(raw, 8);
                int D = u16(raw, 10);
                int vLen = s32(raw, 12);
                float scC = f32(raw, 16);
                float scN = f32(raw, 20);
                float scS = f32(raw, 24);
                int pos = 28;
                float[] bias = new float[NUM_CLASSES];
                for (int c = 0; c < NUM_CLASSES; c++) {
                    bias[c] = f32(raw, pos);
                    pos += 4;
                }
                float[] thresholds = new float[NUM_CLASSES];
                for (int c = 0; c < NUM_CLASSES; c++) {
                    thresholds[c] = f32(raw, pos);
                    pos += 4;
                }
                float[] denseW = new float[NUM_CLASSES * D];
                for (int i = 0; i < denseW.length; i++) {
                    denseW[i] = f32(raw, pos);
                    pos += 4;
                }
                String joined = new String(raw, pos, vLen, StandardCharsets.UTF_8);
                pos += vLen;
                String[] vocab = joined.split("\n", V);
                byte[] currQ = new byte[NUM_CLASSES * V];
                System.arraycopy(raw, pos, currQ, 0, currQ.length);
                pos += currQ.length;
                byte[] nextQ = new byte[NUM_CLASSES * V];
                System.arraycopy(raw, pos, nextQ, 0, nextQ.length);
                pos += nextQ.length;
                byte[] sufQ = new byte[NUM_CLASSES * S];
                System.arraycopy(raw, pos, sufQ, 0, sufQ.length);

                snapshot = new Snapshot(V, S, D, scC, scN, scS, bias, thresholds, denseW, vocab, currQ, nextQ, sufQ);
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                // Do not permanently cache an empty failed snapshot; allow retry after cooldown.
                lastLoadFailureMs = System.currentTimeMillis();
            }
        }
    }

    private static byte[] gunzipAll(byte[] gz) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream(90000);
        byte[] buf = new byte[8192];
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz))) {
            int n;
            while ((n = gis.read(buf)) >= 0) {
                if (n > 0) {
                    out.write(buf, 0, n);
                }
            }
        }
        return out.toByteArray();
    }

    private static int u16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int s32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static float f32(byte[] b, int off) {
        return Float.intBitsToFloat(s32(b, off));
    }

    private static HashSet<String> set(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }
}
