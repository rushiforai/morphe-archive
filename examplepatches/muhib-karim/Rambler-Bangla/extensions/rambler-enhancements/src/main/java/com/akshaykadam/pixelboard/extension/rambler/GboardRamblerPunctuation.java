package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/**
 * Pure-Java Colab-trained 4-State Bangla Auto-Punctuation model supporting both:
 * <ul>
 *   <li><b>{@code RBPN v1}</b>: Quantized 4-class Logistic Regression ({@code NONE}, {@code COMMA (,)},
 *       {@code DARI (।)}, {@code QMARK (?)}) with 24 dense features, {@code currQ/nextQ/sufQ}.</li>
 *   <li><b>{@code RBPN v2}</b>: True 4-State Linear-Chain Viterbi CRF with 4&times;4 transition matrix,
 *       BOS/EOS transitions, 5-word lexical window ({@code prev2/prev/curr/next/next2}), suffix buckets,
 *       and 32 dense features (including loanword/Latin/digit features), decoded via exact 4-state
 *       Viterbi DP.</li>
 * </ul>
 *
 * <h3>{@code RBPN v2} Big-Endian Binary Wire Format (gzipped in {@code GboardRamblerPunctuationData})</h3>
 * <pre>
 * Offset  Size     Type      Field
 * ------  -------  --------  -------------------------------------------------------------------
 * 0       4        ASCII     Magic "RBPN"
 * 4       2        uint16    version = 2
 * 6       2        uint16    vocabCount (V)
 * 8       2        uint16    suffixBuckets (S)
 * 10      2        uint16    flagCount (D, 32 for v2)
 * 12      4        int32     vocabUtf8Len (vLen)
 * 16      4        float32   scCurr  (int8 dequantization scale for currQ)
 * 20      4        float32   scPrev  (int8 dequantization scale for prevQ)
 * 24      4        float32   scNext  (int8 dequantization scale for nextQ)
 * 28      4        float32   scPrev2 (int8 dequantization scale for prev2Q)
 * 32      4        float32   scNext2 (int8 dequantization scale for next2Q)
 * 36      4        float32   scSuf   (int8 dequantization scale for sufQ)
 * 40      16       float32[4]  bias[4]       (per-state emission bias)
 * 56      16       float32[4]  thresholds[4] (optional post-Viterbi softmax prob floor if &gt; 0f; 0f = pure Viterbi)
 * 72      16       float32[4]  startTrans[4] (BOS transition START -&gt; state c at t = 0)
 * 88      16       float32[4]  endTrans[4]   (EOS transition state c -&gt; END at t = T - 1)
 * 104     64       float32[16] trans[16]     (4x4 row-major transition matrix trans[prev * 4 + curr])
 * 168     16*D     float32[4*D] denseW[4*D]  (row-major dense weights denseW[c * D + featIdx])
 * +0      vLen     UTF-8     vocabUtf8       ('\n'-separated UTF-8 lexicographically sorted words)
 * +vLen   4*V      int8      currQ[4*V]      (row-major c * V + wid for w[t])
 * +4*V    4*V      int8      prevQ[4*V]      (row-major c * V + wid for w[t-1])
 * +4*V    4*V      int8      nextQ[4*V]      (row-major c * V + wid for w[t+1])
 * +4*V    4*V      int8      prev2Q[4*V]     (row-major c * V + wid for w[t-2])
 * +4*V    4*V      int8      next2Q[4*V]     (row-major c * V + wid for w[t+2])
 * +4*V    4*S      int8      sufQ[4*S]       (row-major c * S + b for 2/3/4-char UTF-8 FNV-1a suffix buckets)
 * </pre>
 *
 * <p>Strictly idempotent ({@code f(f(x)) == f(x)}) and zero-FP on already-punctuated text:
 * runs ONLY on unpunctuated Bengali utterances of &ge; 3 words (skipping short fragments,
 * search queries, URLs/emails, and utterances that already contain real terminal or clause
 * punctuation, while safely tolerating inline decimals/versions like {@code 3.5}/{@code v39.0}
 * and non-final abbreviations like {@code Dr.}/{@code ডা.}). Long single lines up to 2048 chars
 * are processed in safe clause/word-boundary chunks. Compact UTF-8 vocab blob eliminates
 * {@code String[]} heap bloat.</p>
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

    private static final HashSet<String> INTERROGATIVES = set(
            "কি", "কী", "কেন", "কোথায়", "কোথা", "কবে", "কখন", "কেমন", "কত", "কতগুলো", "কতগুলি",
            "কতটা", "কতজন", "কততম", "কতখানি", "কতটুকু", "কয়টা", "কয়টি", "কয়জন",
            "কোন", "কোন্", "কোনটা", "কোনটি", "কোনগুলো", "কে", "কারা", "কাকে", "কার", "কাদের",
            "কিসে", "কিসের", "কীসের",
            "কিভাবে", "কীভাবে", "কিরকম", "কীরকম", "নাকি", "কিনা");

    /** Unambiguous Bengali wh-interrogatives that signal a direct question when no relative/indirect clause marker is present. */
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
            "তারপরে", "এরপর", "অবশ্য", "নতুবা", "নাহলে", "এছাড়া", "তাছাড়া", "যেহেতু", "যদিও",
            "বরং", "সুতরাং");

    private static final HashSet<String> END_COPULAS = set(
            "না", "নি", "নেই", "নাই", "নয়", "আছে", "আছি", "আছো", "আছেন", "হয়", "হবে", "ছিল", "ছিলো");

    private static final HashSet<String> NEXT_CLAUSE_PRONOUNS = set(
            "আমি", "তুমি", "আপনি", "সে", "আমরা", "তোমরা", "তারা", "এটা", "ওটা", "আমার", "তোমার");

    private static final HashSet<String> END_QUESTION_WORDS = set(
            "না", "নাকি", "কেন", "কোথায়", "কবে", "কখন", "কেমন", "কত", "কি", "কী");

    /** Inline abbreviations whose dot(s) do NOT indicate existing sentence-end punctuation. */
    private static final HashSet<String> INLINE_ABBREVIATIONS = set(
            "dr.", "mr.", "mrs.", "ms.", "prof.", "st.", "jr.", "sr.", "vs.", "etc.",
            "e.g.", "i.e.", "no.", "fig.", "vol.", "dept.", "govt.", "ltd.", "inc.", "co.",
            "approx.", "v.",
            "ড.", "ডা.", "মো.", "মি.", "নং.", "তাং.", "ইং.", "খ্রি.", "পৃ.", "সে.মি.", "কি.মি.", "মি.লি.");

    private static final String[] FINITE_VERB_SUFFIXES = new String[] {
            "লাম", "লেন", "লো", "লি", "ছি", "ছো", "ছে", "ছেন", "ছিলাম", "ছিল", "ছিলো", "ছিলেন",
            "বো", "বে", "বেন", "বা", "বি", "তাম", "তো", "তেন", "তেছি", "তেছে", "তেছো", "তেছেন",
            "েছি", "েছে", "েছো", "েছেন", "েছিলাম", "েছিল", "েছিলো", "েছিলেন"
    };

    private static final ThreadLocal<byte[]> UTF8_SCRATCH = new ThreadLocal<byte[]>() {
        @Override
        protected byte[] initialValue() {
            return new byte[128];
        }
    };

    static final class Snapshot {
        final int version;        // 1 = LogReg, 2 = Linear-Chain Viterbi CRF
        final int vocabCount;
        final int suffixBuckets;
        final int numDense;
        final float scCurr;
        final float scPrev;
        final float scNext;
        final float scPrev2;
        final float scNext2;
        final float scSuf;
        final float[] bias;       // [4]
        final float[] thresholds; // [4]
        final float[] startTrans; // [4] (null in v1)
        final float[] endTrans;   // [4] (null in v1)
        final float[] trans;      // [16] row-major prev*4 + curr (null in v1)
        final float[] denseW;     // [4 * numDense]
        final byte[] vocabBlob;   // compact UTF-8 sorted vocab bytes (zero String[])
        final int[] vocabOffsets; // [vocabCount + 1]
        final byte[] currQ;       // [4 * vocabCount]
        final byte[] prevQ;       // [4 * vocabCount] (null in v1)
        final byte[] nextQ;       // [4 * vocabCount]
        final byte[] prev2Q;      // [4 * vocabCount] (null in v1)
        final byte[] next2Q;      // [4 * vocabCount] (null in v1)
        final byte[] sufQ;        // [4 * suffixBuckets]

        Snapshot(
                int version,
                int vocabCount,
                int suffixBuckets,
                int numDense,
                float scCurr,
                float scPrev,
                float scNext,
                float scPrev2,
                float scNext2,
                float scSuf,
                float[] bias,
                float[] thresholds,
                float[] startTrans,
                float[] endTrans,
                float[] trans,
                float[] denseW,
                byte[] vocabBlob,
                int[] vocabOffsets,
                byte[] currQ,
                byte[] prevQ,
                byte[] nextQ,
                byte[] prev2Q,
                byte[] next2Q,
                byte[] sufQ) {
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
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private GboardRamblerPunctuation() {}

    /** Synchronously loads the punctuation model if not already loaded (used by tests & direct warmup). */
    public static void preload() {
        if (snapshot == null) {
            loadNow();
        }
    }

    /**
     * Non-blocking quiet preload entrypoint for {@link GboardRamblerScriptFix#preloadAllEnginesQuietAsync()}:
     * skips immediately if already loaded, currently loading on another thread, or in failure cooldown.
     */
    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        loadNow();
    }

    public static boolean isLoaded() {
        Snapshot s = snapshot;
        return s != null && s.vocabCount > 0;
    }

    /**
     * Restores missing Bangla punctuation ({@code ,}, {@code ।}, {@code ?}) on unpunctuated
     * Bengali utterances. Guaranteed idempotent: returns {@code text} untouched whenever it
     * already contains real terminal/clause punctuation or URLs, or fewer than 3 Bengali words per
     * line. Multi-line text (e.g. after spoken {@code নতুন লাইন}) is punctuated line by line while
     * preserving exact line breaks. Long single lines (&gt; 512 chars, up to 2048 chars) are
     * processed in safe word/clause-boundary chunks.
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
        // Strict idempotency & safety: never re-punctuate text that already has real punctuation/URLs/markup.
        // Checking the full line BEFORE chunking guarantees f(f(x)) == f(x) even for >512-char inputs.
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

        if (text.length() <= SINGLE_CHUNK_MAX_CHARS) {
            return punctuateChunk(s, text, mode, true);
        }

        // Long single-line dictation (> 512 chars, <= 2048 chars): split at safe word/clause boundaries
        int n = text.length();
        StringBuilder out = new StringBuilder(n + 24);
        boolean changed = false;
        int pos = 0;
        while (pos < n) {
            int remaining = n - pos;
            if (remaining <= SINGLE_CHUNK_MAX_CHARS) {
                String chunk = text.substring(pos, n);
                String pChunk = punctuateChunk(s, chunk, mode, true);
                out.append(pChunk);
                if (!pChunk.equals(chunk)) {
                    changed = true;
                }
                break;
            }
            int splitAt = chooseSafeChunkSplit(text, pos, n);
            if (splitAt <= pos || splitAt >= n) {
                // Fallback: single huge unbroken token, do not corrupt
                out.append(text, pos, n);
                break;
            }
            // Trim trailing whitespace before split so chunk ends on a word, preserve whitespace verbatim
            int chunkEnd = splitAt;
            while (chunkEnd > pos && Character.isWhitespace(text.charAt(chunkEnd - 1))) {
                chunkEnd--;
            }
            int nextStart = splitAt;
            while (nextStart < n && Character.isWhitespace(text.charAt(nextStart))) {
                nextStart++;
            }
            if (chunkEnd > pos) {
                String chunk = text.substring(pos, chunkEnd);
                // Non-final chunk: do not treat chunk boundary as utterance EOS so mid-sentence
                // splits never receive spurious terminal '।' or '?'.
                String pChunk = punctuateChunk(s, chunk, mode, false);
                out.append(pChunk);
                if (!pChunk.equals(chunk)) {
                    changed = true;
                }
            }
            if (nextStart > chunkEnd) {
                out.append(text, chunkEnd, nextStart);
            }
            pos = nextStart;
        }
        return changed ? out.toString() : text;
    }

    /**
     * Chooses a whitespace split index in {@code [pos + 1, min(n, pos + CHUNK_TARGET_CHARS)]},
     * preferring a boundary immediately before a Bengali clause starter when one occurs in the
     * upper window, and avoiding leaving a tiny &lt; 3-word tail at the end of the utterance.
     */
    private static int chooseSafeChunkSplit(String text, int pos, int n) {
        int hardLimit = Math.min(n - 1, pos + CHUNK_TARGET_CHARS);
        int prefMin = Math.min(hardLimit, pos + CHUNK_PREFERRED_MIN_CHARS);

        int bestClauseSplit = -1;
        int lastSpace = -1;
        int i = pos;
        while (i < hardLimit) {
            if (Character.isWhitespace(text.charAt(i))) {
                int wsStart = i;
                while (i < n && Character.isWhitespace(text.charAt(i))) {
                    i++;
                }
                if (wsStart > pos) {
                    lastSpace = wsStart;
                    if (wsStart >= prefMin && i < n) {
                        int wEnd = i;
                        while (wEnd < n && !Character.isWhitespace(text.charAt(wEnd))) {
                            wEnd++;
                        }
                        if (wEnd > i && CLAUSE_STARTERS.contains(text.substring(i, wEnd))) {
                            bestClauseSplit = wsStart;
                        }
                    }
                }
            } else {
                i++;
            }
        }
        int chosen = (bestClauseSplit > pos) ? bestClauseSplit : lastSpace;
        if (chosen <= pos) {
            return -1;
        }
        // If remaining tail is short (<= 2 words) and we can pull the split back slightly so both
        // chunks have >= 3 words, try stepping back 2 whitespace boundaries.
        if (n - chosen < 48 && countWordsInRange(text, chosen, n) < 3) {
            int back = chosen;
            int steps = 0;
            while (back > pos + 40 && steps < 3) {
                back--;
                while (back > pos + 40 && Character.isWhitespace(text.charAt(back))) {
                    back--;
                }
                while (back > pos + 40 && !Character.isWhitespace(text.charAt(back))) {
                    back--;
                }
                if (Character.isWhitespace(text.charAt(back))
                        && countWordsInRange(text, back, n) >= 3) {
                    return back;
                }
                steps++;
            }
        }
        return chosen;
    }

    private static int countWordsInRange(String s, int from, int to) {
        int count = 0;
        boolean inWord = false;
        for (int i = from; i < to; i++) {
            if (Character.isWhitespace(s.charAt(i))) {
                inWord = false;
            } else if (!inWord) {
                inWord = true;
                count++;
            }
        }
        return count;
    }

    private static String punctuateChunk(
            Snapshot s, String text, String mode, boolean allowTerminalPunct) {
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
        int[] vocabIds = new int[wCount];
        for (int idx = 0; idx < wCount; idx++) {
            vocabIds[idx] = findVocabId(s, words.get(idx));
        }

        char[] insertAfter = new char[wCount];
        boolean changed;
        if (s.version >= 2 && s.trans != null) {
            changed = decodeViterbiV2(s, words, vocabIds, dariOnly, allowTerminalPunct, insertAfter);
        } else {
            changed = decodeLogRegV1(s, words, vocabIds, dariOnly, allowTerminalPunct, insertAfter);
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

    private static boolean decodeLogRegV1(
            Snapshot s,
            ArrayList<String> words,
            int[] vocabIds,
            boolean dariOnly,
            boolean allowTerminalPunct,
            char[] insertAfter) {
        int wCount = words.size();
        boolean changed = false;
        float[] logits = new float[NUM_CLASSES];
        float[] probs = new float[NUM_CLASSES];
        int lastPunctIdx = -1;

        for (int idx = 0; idx < wCount; idx++) {
            String w = words.get(idx);
            boolean isEnd = allowTerminalPunct && (idx == wCount - 1);
            if (!isPunctuatableToken(w, isEnd)) {
                continue;
            }
            scorePosition(s, words, vocabIds, idx, allowTerminalPunct, logits);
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
            if (!isEnd && lastPunctIdx >= 0 && (idx - lastPunctIdx) < 2) {
                continue;
            }
            if (probs[best] >= s.thresholds[best]) {
                char punct = stateToPunctChar(best, isEnd, dariOnly);
                if (punct != 0) {
                    insertAfter[idx] = punct;
                    lastPunctIdx = idx;
                    changed = true;
                }
            }
        }
        return changed;
    }

    /** Exact 4-state Linear-Chain Viterbi DP decoder for {@code RBPN v2}. */
    private static boolean decodeViterbiV2(
            Snapshot s,
            ArrayList<String> words,
            int[] vocabIds,
            boolean dariOnly,
            boolean allowTerminalPunct,
            char[] insertAfter) {
        int wCount = words.size();
        float[][] emit = new float[wCount][NUM_CLASSES];
        float[][] dp = new float[wCount][NUM_CLASSES];
        int[][] bp = new int[wCount][NUM_CLASSES];

        float rawEndComma = 0f;
        boolean hasRawEndComma = false;
        for (int t = 0; t < wCount; t++) {
            String w = words.get(t);
            boolean isEnd = allowTerminalPunct && (t == wCount - 1);
            if (!isPunctuatableToken(w, isEnd)) {
                emit[t][0] = 0f;
                emit[t][1] = NEG_INF;
                emit[t][2] = NEG_INF;
                emit[t][3] = NEG_INF;
                continue;
            }
            scorePosition(s, words, vocabIds, t, allowTerminalPunct, emit[t]);
            if (isEnd) {
                // Save unmasked end-comma logit for post-Viterbi softmax parity with Python trainer
                rawEndComma = emit[t][1];
                hasRawEndComma = true;
                emit[t][1] = NEG_INF;
            }
            if (dariOnly && !isEnd) {
                emit[t][1] = NEG_INF;
                emit[t][2] = NEG_INF;
                emit[t][3] = NEG_INF;
            }
        }

        // t = 0 with BOS start transitions
        for (int c = 0; c < NUM_CLASSES; c++) {
            dp[0][c] = (emit[0][c] <= NEG_INF_CHECK) ? NEG_INF : (s.startTrans[c] + emit[0][c]);
            bp[0][c] = 0;
        }

        // Viterbi forward pass
        float[] trans = s.trans;
        for (int t = 1; t < wCount; t++) {
            for (int curr = 0; curr < NUM_CLASSES; curr++) {
                float em = emit[t][curr];
                if (em <= NEG_INF_CHECK) {
                    dp[t][curr] = NEG_INF;
                    bp[t][curr] = 0;
                    continue;
                }
                float bestScore = NEG_INF;
                int bestPrev = 0;
                for (int prev = 0; prev < NUM_CLASSES; prev++) {
                    float prevDp = dp[t - 1][prev];
                    if (prevDp <= NEG_INF_CHECK) {
                        continue;
                    }
                    float cand = prevDp + trans[prev * NUM_CLASSES + curr] + em;
                    if (cand > bestScore) {
                        bestScore = cand;
                        bestPrev = prev;
                    }
                }
                dp[t][curr] = bestScore;
                bp[t][curr] = bestPrev;
            }
        }

        // Termination with EOS end transitions (only on final utterance chunk)
        int bestLast = 0;
        float bestFinal = NEG_INF;
        int lastIdx = wCount - 1;
        for (int c = 0; c < NUM_CLASSES; c++) {
            float prevDp = dp[lastIdx][c];
            if (prevDp <= NEG_INF_CHECK) {
                continue;
            }
            float score = allowTerminalPunct ? (prevDp + s.endTrans[c]) : prevDp;
            if (score > bestFinal) {
                bestFinal = score;
                bestLast = c;
            }
        }

        int[] states = new int[wCount];
        states[lastIdx] = bestLast;
        for (int t = lastIdx - 1; t >= 0; t--) {
            states[t] = bp[t + 1][states[t + 1]];
        }

        // Restore unmasked end-comma logit before optional post-Viterbi softmax floor checks
        if (hasRawEndComma) {
            emit[lastIdx][1] = rawEndComma;
        }
        // Terminal direct-question resolution: in unpunctuated Bengali utterances with an unambiguous
        // wh-interrogative (e.g. "কত সালে", "কার হাতে", "কবে প্রকাশিত হয়", "কতজন ... নিহত হন")
        // and no relative/indirect clause marker, ensure terminal "?" is not drowned out by
        // Wikipedia-declarative verb priors (হন/করেন/হয়/যায়/যান).
        boolean forcedTerminalQmark = false;
        if (allowTerminalPunct && !dariOnly && wCount >= 4 && isPunctuatableToken(words.get(lastIdx), true)
                && (states[lastIdx] == 0 || states[lastIdx] == 2)) {
            int qWinStart = Math.max(0, lastIdx - 14);
            boolean hasStrongWh = false;
            boolean hasIndirect = false;
            for (int k = qWinStart; k <= lastIdx; k++) {
                String tk = words.get(k);
                if (INDIRECT_OR_RELATIVE_MARKERS.contains(tk)) {
                    hasIndirect = true;
                    break;
                }
                if (STRONG_QUESTION_WORDS.contains(tk)) {
                    if ("কোন".equals(tk)) {
                        String nxtW = (k + 1 <= lastIdx) ? words.get(k + 1) : "";
                        if ("একটা".equals(nxtW) || "একটি".equals(nxtW) || "এক".equals(nxtW)
                                || "কিছু".equals(nxtW) || "সমস্যা".equals(nxtW) || "কাজ".equals(nxtW)) {
                            continue;
                        }
                    }
                    hasStrongWh = true;
                }
            }
            if (hasStrongWh && !hasIndirect) {
                states[lastIdx] = 3;
                forcedTerminalQmark = true;
            }
        }
        boolean changed = false;
        int lastPunctIdx = -1;
        float[] probs = null;
        float[] endLogits = null;
        for (int t = 0; t < wCount; t++) {
            int st = states[t];
            if (st == 0) {
                continue;
            }
            boolean isEnd = allowTerminalPunct && (t == lastIdx);
            if (!isEnd && lastPunctIdx >= 0 && (t - lastPunctIdx) < 2) {
                continue;
            }
            // Optional post-Viterbi calibrated confidence floor (active only when > 0f).
            // At utterance end, include learned CRF endTrans[c] so terminal DARI/QMARK matches
            // the full Viterbi posterior instead of discarding end-of-utterance transitions.
            float thr = (isEnd && forcedTerminalQmark && st == 3)
                    ? 0f
                    : (isEnd ? Math.min(s.thresholds[st], 0.35f) : s.thresholds[st]);
            if (thr > 0f) {
                if (probs == null) {
                    probs = new float[NUM_CLASSES];
                }
                if (isEnd) {
                    if (endLogits == null) {
                        endLogits = new float[NUM_CLASSES];
                    }
                    for (int c = 0; c < NUM_CLASSES; c++) {
                        endLogits[c] = emit[t][c] + s.endTrans[c];
                    }
                    softmax(endLogits, probs);
                } else {
                    softmax(emit[t], probs);
                }
                if (probs[st] < thr) {
                    continue;
                }
            }
            char punct = stateToPunctChar(st, isEnd, dariOnly);
            if (punct != 0) {
                insertAfter[t] = punct;
                lastPunctIdx = t;
                changed = true;
            }
        }
        return changed;
    }

    private static char stateToPunctChar(int state, boolean isEnd, boolean dariOnly) {
        if (state == 3) {
            if (!dariOnly) {
                return '?';
            }
            return isEnd ? '\u0964' : 0;
        }
        if (state == 2) {
            return (!dariOnly || isEnd) ? '\u0964' : 0;
        }
        if (state == 1 && !dariOnly && !isEnd) {
            return ',';
        }
        return 0;
    }

    private static void scorePosition(
            Snapshot s,
            ArrayList<String> words,
            int[] vocabIds,
            int idx,
            boolean allowTerminalPunct,
            float[] logits) {
        int V = s.vocabCount;
        int S = s.suffixBuckets;
        int D = s.numDense;
        int n = words.size();
        String w = words.get(idx);
        String nxt = idx + 1 < n ? words.get(idx + 1) : null;

        for (int c = 0; c < NUM_CLASSES; c++) {
            logits[c] = s.bias[c];
        }

        int wid = vocabIds[idx];
        if (wid >= 0) {
            for (int c = 0; c < NUM_CLASSES; c++) {
                logits[c] += s.currQ[c * V + wid] * s.scCurr;
            }
        }
        if (idx + 1 < n) {
            int nid = vocabIds[idx + 1];
            if (nid >= 0) {
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.nextQ[c * V + nid] * s.scNext;
                }
            }
        }
        // Extended 5-word lexical window for RBPN v2 (prev, prev2, next2)
        if (s.prevQ != null && idx > 0) {
            int pid = vocabIds[idx - 1];
            if (pid >= 0) {
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.prevQ[c * V + pid] * s.scPrev;
                }
            }
        }
        if (s.prev2Q != null && idx >= 2) {
            int p2id = vocabIds[idx - 2];
            if (p2id >= 0) {
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.prev2Q[c * V + p2id] * s.scPrev2;
                }
            }
        }
        if (s.next2Q != null && idx + 2 < n) {
            int n2id = vocabIds[idx + 2];
            if (n2id >= 0) {
                for (int c = 0; c < NUM_CLASSES; c++) {
                    logits[c] += s.next2Q[c * V + n2id] * s.scNext2;
                }
            }
        }

        // Suffix buckets (2, 3, 4 chars, zero-alloc UTF-8 FNV-1a matching Python trainer 1:1)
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

        // Dense structural features (0..23 shared by v1 & v2; 24..31 active in v2 when D >= 32)
        boolean isEnd = allowTerminalPunct && (idx == n - 1);
        int tailAfter = allowTerminalPunct ? (n - 1 - idx) : (n - 1 - idx + 4);
        int winStart = Math.max(0, idx - 12);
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
        addDense(s, logits, D, 16, ("নাকি".equals(w) || "কিনা".equals(w) || "কি".equals(w) || "কী".equals(w)) ? 1.5f : 0f);
        addDense(s, logits, D, 17, (w.endsWith("লে") || w.endsWith("য়ে") || w.endsWith("তে")) ? 1f : 0f);
        addDense(s, logits, D, 18, ("তাহলে".equals(nxt) || "তবে".equals(nxt) || "কিন্তু".equals(nxt) || "তাই".equals(nxt) || "কারণ".equals(nxt)) ? 1.5f : 0f);
        // Feature #19 (previously dead `isEnd && n <= 2` with 0.0 weight in v1; active short-utterance end feature in v2)
        addDense(s, logits, D, 19, (isEnd && n <= 4) ? 1f : 0f);
        addDense(s, logits, D, 20, (idx > 0 && INTERROGATIVES.contains(words.get(idx - 1))) ? 1f : 0f);
        addDense(s, logits, D, 21, (idx >= 2 && INTERROGATIVES.contains(words.get(idx - 2))) ? 1f : 0f);
        addDense(s, logits, D, 22, (w.endsWith("ে") && !finiteVerb) ? 0.8f : 0f);
        addDense(s, logits, D, 23, (isEnd && END_QUESTION_WORDS.contains(w)) ? 1.5f : 0f);

        // v2 extended features (24..31): loanword / Latin / numeric / clause context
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
            addDense(s, logits, D, 31, (idx >= 10) ? 1f : 0f);
        }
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
        // Find end of trimmed line so final-token abbreviations (e.g. "আমি ড.") are NOT punctuated as "ড.।"
        int trimmedEnd = len;
        while (trimmedEnd > 0 && Character.isWhitespace(s.charAt(trimmedEnd - 1))) {
            trimmedEnd--;
        }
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
            if (c == '.') {
                // Allow digit-flanked decimal / semver / version dots (e.g. "3.5", "৩.৫", "v39.0", "1.2")
                if (i > 0 && i + 1 < len
                        && isAsciiOrBanglaDigit(s.charAt(i - 1))
                        && isAsciiOrBanglaDigit(s.charAt(i + 1))) {
                    continue;
                }
                // Allow known inline non-final abbreviations ("Dr.", "Mr.", "e.g.", "ডা.", "মো.")
                if (isInlineNonFinalAbbreviationDot(s, i, len, trimmedEnd)) {
                    continue;
                }
                return true;
            }
            if (c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == ','
                    || c == ';' || c == '\n' || c == '\r' || c == '@' || c == '/'
                    || c == '#' || c == '\u2026' || c == '"' || c == '=' || c == '+' || c == '*'
                    || c == '<' || c == '>' || c == '[' || c == ']' || c == '{' || c == '}'
                    || c == '|' || c == '\\') {
                return true;
            }
        }
        return false;
    }

    private static boolean isInlineNonFinalAbbreviationDot(
            String s, int dotIdx, int len, int trimmedEnd) {
        // Locate enclosing whitespace-delimited token
        int tokStart = dotIdx;
        while (tokStart > 0 && !Character.isWhitespace(s.charAt(tokStart - 1))) {
            tokStart--;
        }
        int tokEnd = dotIdx + 1;
        while (tokEnd < len && !Character.isWhitespace(s.charAt(tokEnd))) {
            tokEnd++;
        }
        // Must NOT be the final token of the line (never emit "Dr.।" or "ড.।")
        if (tokEnd >= trimmedEnd) {
            return false;
        }
        // Reject ellipses (".." / "...") immediately
        if (dotIdx + 1 < tokEnd && s.charAt(dotIdx + 1) == '.') {
            return false;
        }
        if (dotIdx > tokStart && s.charAt(dotIdx - 1) == '.') {
            return false;
        }
        String tok = s.substring(tokStart, tokEnd);
        return INLINE_ABBREVIATIONS.contains(tok)
                || INLINE_ABBREVIATIONS.contains(tok.toLowerCase(Locale.ROOT));
    }

    private static boolean isPunctuatableToken(String w, boolean isEnd) {
        if (isPureBanglaWord(w) || isBanglaClockToken(w)) {
            return true;
        }
        return isEnd && isSafeTerminalNonBanglaToken(w);
    }

    /**
     * Returns true for clean terminal loanword / Latin / numeric / percentage / version tokens
     * (e.g. {@code ৫০০}, {@code ৫০%}, {@code ৩.৫}, {@code v39.0}, {@code phone}, {@code Wi-Fi},
     * {@code ফোন-টা}) so Bengali utterances ending in a number or loanword still receive terminal
     * {@code ।} / {@code ?}.
     */
    private static boolean isSafeTerminalNonBanglaToken(String w) {
        if (w == null || w.isEmpty()) {
            return false;
        }
        int len = w.length();
        char last = w.charAt(len - 1);
        // Never append punctuation directly after a trailing dot, dash, or punctuation mark
        if (last == '.' || last == '-' || last == ':' || last == '\'') {
            return false;
        }
        boolean hasAlnum = false;
        for (int i = 0; i < len; i++) {
            char c = w.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || isAsciiOrBanglaDigit(c)
                    || (c >= '\u0980' && c <= '\u09ff' && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                    || c == '\u200c' || c == '\u200d') {
                hasAlnum = true;
            } else if (c == '.' && i > 0 && i + 1 < len
                    && isAsciiOrBanglaDigit(w.charAt(i - 1))
                    && isAsciiOrBanglaDigit(w.charAt(i + 1))) {
                // Decimal or version dot (3.5, v39.0)
            } else if (c == ':' && i > 0 && i + 1 < len
                    && isAsciiOrBanglaDigit(w.charAt(i - 1))
                    && isAsciiOrBanglaDigit(w.charAt(i + 1))) {
                // Clock colon (5:30, ৫:৩০)
            } else if ((c == '-' || c == '\'') && i > 0 && i + 1 < len) {
                // Internal hyphen/apostrophe (Wi-Fi, ফোন-টা)
            } else if ((c == '%' || c == '\u09f3') && i == len - 1 && hasAlnum) {
                // Trailing percent or Taka sign (৫০%, 50%, ৫০০৳)
            } else {
                return false;
            }
        }
        return hasAlnum;
    }

    private static boolean isLatinOrAlphanumToken(String w) {
        if (w == null || w.isEmpty()) {
            return false;
        }
        // Matches Python LATIN_ALNUM_RE = ^[A-Za-z][A-Za-z0-9'.-]*$ 1:1
        char first = w.charAt(0);
        if (!((first >= 'a' && first <= 'z') || (first >= 'A' && first <= 'Z'))) {
            return false;
        }
        for (int i = 1; i < w.length(); i++) {
            char c = w.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '\'' || c == '.' || c == '-';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static boolean isNumericOrClockToken(String w) {
        if (w == null || w.isEmpty()) {
            return false;
        }
        // Matches Python NUM_CLOCK_RE = ^[0-9০-৯]+([.:][0-9০-৯]+)*%?$ 1:1
        int end = w.length();
        if (w.charAt(end - 1) == '%') {
            end--;
            if (end == 0) {
                return false;
            }
        }
        if (!isAsciiOrBanglaDigit(w.charAt(0)) || !isAsciiOrBanglaDigit(w.charAt(end - 1))) {
            return false;
        }
        boolean prevSep = false;
        for (int i = 0; i < end; i++) {
            char c = w.charAt(i);
            if (isAsciiOrBanglaDigit(c)) {
                prevSep = false;
            } else if ((c == '.' || c == ':') && !prevSep) {
                prevSep = true;
            } else {
                return false;
            }
        }
        return !prevSep;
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

    /** Zero-allocation binary search on compact UTF-8 {@code vocabBlob} + {@code vocabOffsets}. */
    private static int findVocabId(Snapshot s, String word) {
        if (word == null || word.isEmpty() || s.vocabCount <= 0) {
            return -1;
        }
        int maxBytes = word.length() * 3;
        byte[] key = UTF8_SCRATCH.get();
        if (key == null || key.length < maxBytes) {
            key = new byte[Math.max(maxBytes, 128)];
            UTF8_SCRATCH.set(key);
        }
        int keyLen = encodeUtf8(word, key);

        byte[] blob = s.vocabBlob;
        int[] offsets = s.vocabOffsets;
        int lo = 0;
        int hi = s.vocabCount - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int off = offsets[mid];
            int entryLen = offsets[mid + 1] - off;
            int cmp = compareUnsignedBytes(blob, off, entryLen, key, keyLen);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return mid;
            }
        }
        return -1;
    }

    private static int compareUnsignedBytes(byte[] a, int aOff, int aLen, byte[] b, int bLen) {
        int minLen = Math.min(aLen, bLen);
        for (int i = 0; i < minLen; i++) {
            int diff = (a[aOff + i] & 0xFF) - (b[i] & 0xFF);
            if (diff != 0) {
                return diff;
            }
        }
        return aLen - bLen;
    }

    private static int encodeUtf8(String s, byte[] out) {
        int n = s.length();
        int p = 0;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                out[p++] = (byte) c;
            } else if (c < 0x800) {
                out[p++] = (byte) (0xC0 | (c >>> 6));
                out[p++] = (byte) (0x80 | (c & 0x3F));
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    out[p++] = (byte) (0xF0 | (cp >>> 18));
                    out[p++] = (byte) (0x80 | ((cp >>> 12) & 0x3F));
                    out[p++] = (byte) (0x80 | ((cp >>> 6) & 0x3F));
                    out[p++] = (byte) (0x80 | (cp & 0x3F));
                } else {
                    out[p++] = 0x3F;
                }
            } else if (Character.isLowSurrogate(c)) {
                out[p++] = 0x3F;
            } else {
                out[p++] = (byte) (0xE0 | (c >>> 12));
                out[p++] = (byte) (0x80 | ((c >>> 6) & 0x3F));
                out[p++] = (byte) (0x80 | (c & 0x3F));
            }
        }
        return p;
    }

    /**
     * Zero-allocation UTF-8 FNV-1a 32-bit hash over {@code s[start..end)}, bit-for-bit identical
     * to {@code s.substring(start, end).getBytes(StandardCharsets.UTF_8)}.
     */
    static int fnv1a32Utf8(String s, int start, int end) {
        int h = 0x811c9dc5;
        for (int i = start; i < end; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                h ^= c;
                h *= 0x01000193;
            } else if (c < 0x800) {
                h ^= (0xC0 | (c >>> 6));
                h *= 0x01000193;
                h ^= (0x80 | (c & 0x3F));
                h *= 0x01000193;
            } else if (Character.isHighSurrogate(c)) {
                if (i + 1 < end && Character.isLowSurrogate(s.charAt(i + 1))) {
                    int cp = Character.toCodePoint(c, s.charAt(++i));
                    h ^= (0xF0 | (cp >>> 18));
                    h *= 0x01000193;
                    h ^= (0x80 | ((cp >>> 12) & 0x3F));
                    h *= 0x01000193;
                    h ^= (0x80 | ((cp >>> 6) & 0x3F));
                    h *= 0x01000193;
                    h ^= (0x80 | (cp & 0x3F));
                    h *= 0x01000193;
                } else {
                    h ^= 0x3F;
                    h *= 0x01000193;
                }
            } else if (Character.isLowSurrogate(c)) {
                h ^= 0x3F;
                h *= 0x01000193;
            } else {
                h ^= (0xE0 | (c >>> 12));
                h *= 0x01000193;
                h ^= (0x80 | ((c >>> 6) & 0x3F));
                h *= 0x01000193;
                h ^= (0x80 | (c & 0x3F));
                h *= 0x01000193;
            }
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
        synchronized (LOAD_LOCK) {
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
            loading = true;
            try {
                byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(
                        GboardRamblerPunctuationData.modelGzipBase64Chunks());
                byte[] raw = gunzipAll(gz);
                if (raw.length < 64 || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'P' || raw[3] != 'N') {
                    throw new IllegalStateException("Invalid RBPN header");
                }
                int ver = u16(raw, 4);
                if (ver != 1 && ver != 2) {
                    throw new IllegalStateException("Unsupported RBPN version: " + ver);
                }
                int V = u16(raw, 6);
                int S = u16(raw, 8);
                int D = u16(raw, 10);
                int vLen = s32(raw, 12);
                if (V <= 0 || S <= 0 || vLen < 0) {
                    throw new IllegalStateException("Invalid RBPN dimensions");
                }

                float scC;
                float scP = 0f;
                float scN;
                float scP2 = 0f;
                float scN2 = 0f;
                float scS;
                int pos;
                if (ver == 1) {
                    scC = f32(raw, 16);
                    scN = f32(raw, 20);
                    scS = f32(raw, 24);
                    pos = 28;
                } else {
                    if (raw.length < 168) {
                        throw new IllegalStateException("Truncated RBPN v2 header");
                    }
                    scC = f32(raw, 16);
                    scP = f32(raw, 20);
                    scN = f32(raw, 24);
                    scP2 = f32(raw, 28);
                    scN2 = f32(raw, 32);
                    scS = f32(raw, 36);
                    pos = 40;
                }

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

                float[] startTrans = null;
                float[] endTrans = null;
                float[] trans = null;
                if (ver == 2) {
                    startTrans = new float[NUM_CLASSES];
                    for (int c = 0; c < NUM_CLASSES; c++) {
                        startTrans[c] = f32(raw, pos);
                        pos += 4;
                    }
                    endTrans = new float[NUM_CLASSES];
                    for (int c = 0; c < NUM_CLASSES; c++) {
                        endTrans[c] = f32(raw, pos);
                        pos += 4;
                    }
                    trans = new float[NUM_CLASSES * NUM_CLASSES];
                    for (int i = 0; i < trans.length; i++) {
                        trans[i] = f32(raw, pos);
                        pos += 4;
                    }
                }

                float[] denseW = new float[NUM_CLASSES * D];
                for (int i = 0; i < denseW.length; i++) {
                    denseW[i] = f32(raw, pos);
                    pos += 4;
                }

                // Pack vocab directly into flat UTF-8 byte[] + int[] offsets (ZERO String allocations!)
                int vocabEnd = pos + vLen;
                if (vocabEnd > raw.length) {
                    throw new IllegalStateException("Truncated RBPN vocab payload");
                }
                int actualBlobLen = 0;
                for (int p = pos; p < vocabEnd; p++) {
                    if (raw[p] != '\n') {
                        actualBlobLen++;
                    }
                }
                byte[] vocabBlob = new byte[actualBlobLen];
                int[] vocabOffsets = new int[V + 1];
                int wIdx = 0;
                int outP = 0;
                vocabOffsets[0] = 0;
                for (int p = pos; p < vocabEnd; p++) {
                    byte b = raw[p];
                    if (b == '\n') {
                        if (wIdx + 1 < V) {
                            wIdx++;
                            vocabOffsets[wIdx] = outP;
                        }
                    } else {
                        vocabBlob[outP++] = b;
                    }
                }
                while (wIdx < V) {
                    vocabOffsets[++wIdx] = outP;
                }
                pos = vocabEnd;

                int qVocabBytes = NUM_CLASSES * V;
                int qSufBytes = NUM_CLASSES * S;
                int neededTail = (ver == 1 ? (2 * qVocabBytes) : (5 * qVocabBytes)) + qSufBytes;
                if (pos + neededTail > raw.length) {
                    throw new IllegalStateException("Truncated RBPN weight tables");
                }

                byte[] currQ = new byte[qVocabBytes];
                System.arraycopy(raw, pos, currQ, 0, qVocabBytes);
                pos += qVocabBytes;

                byte[] prevQ = null;
                byte[] nextQ = new byte[qVocabBytes];
                byte[] prev2Q = null;
                byte[] next2Q = null;
                if (ver == 1) {
                    System.arraycopy(raw, pos, nextQ, 0, qVocabBytes);
                    pos += qVocabBytes;
                } else {
                    prevQ = new byte[qVocabBytes];
                    System.arraycopy(raw, pos, prevQ, 0, qVocabBytes);
                    pos += qVocabBytes;
                    System.arraycopy(raw, pos, nextQ, 0, qVocabBytes);
                    pos += qVocabBytes;
                    prev2Q = new byte[qVocabBytes];
                    System.arraycopy(raw, pos, prev2Q, 0, qVocabBytes);
                    pos += qVocabBytes;
                    next2Q = new byte[qVocabBytes];
                    System.arraycopy(raw, pos, next2Q, 0, qVocabBytes);
                    pos += qVocabBytes;
                }

                byte[] sufQ = new byte[qSufBytes];
                System.arraycopy(raw, pos, sufQ, 0, qSufBytes);

                snapshot = new Snapshot(
                        ver, V, S, D,
                        scC, scP, scN, scP2, scN2, scS,
                        bias, thresholds, startTrans, endTrans, trans,
                        denseW, vocabBlob, vocabOffsets,
                        currQ, prevQ, nextQ, prev2Q, next2Q, sufQ);
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                // Do not permanently cache an empty failed snapshot; allow retry after cooldown.
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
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
