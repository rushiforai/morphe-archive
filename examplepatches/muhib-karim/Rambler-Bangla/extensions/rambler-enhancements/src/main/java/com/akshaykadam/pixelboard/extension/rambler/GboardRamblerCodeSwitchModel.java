package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

/**
 * Pure-Java Colab-trained Linear-Chain Viterbi Code-Switch Tagger ({@code RBCS v1} / {@code RBCS v2})
 * for Mixed Mode ({@code abc -> বাংলা}).
 *
 * <p>Decodes compact int8 FNV-1a char 2-4-gram weights, 32 contextual neighbor/dictionary features,
 * 1,500 lexical priors stored as a flat sorted ASCII {@code byte[]} blob, and a 2x2 Viterbi
 * transition matrix (total ~9 KB gzip, ~40 KB heap, &lt;0.10 ms/sentence). Accepts both
 * {@code RBCS v1} and {@code RBCS v2} (identical wire layout, plus optional 16-byte trailing
 * BOS/EOS float32 transitions {@code start0, start1, end0, end1} when present in {@code v2}).</p>
 */
final class GboardRamblerCodeSwitchModel {
    private static final int MAX_CLAUSE_TOKENS = 128;

    private static final HashMap<String, Boolean> EN_LEFT_MODIFIERS = buildSet(
            "the", "a", "an", "my", "your", "his", "her", "our", "their", "this", "that",
            "no", "any", "some", "more", "big", "small", "new", "old", "black", "white",
            "red", "blue", "green", "dark", "light", "status", "search", "nav", "tool",
            "file", "user", "domain", "heart", "frame", "exchange", "flash", "skin",
            "bare", "sore", "fine", "one", "two", "very", "so", "on", "in", "at", "of",
            "want", "need", "have", "going", "trying", "used", "how", "what", "why");

    private static final HashMap<String, Boolean> EN_RIGHT_HEADS = buildSet(
            "file", "files", "bar", "mode", "rate", "name", "care", "alarm", "metal",
            "throat", "restaurant", "video", "videos", "app", "update", "test", "bugs",
            "options", "you", "we", "they", "is", "are", "was", "were", "go", "be",
            "do", "have", "get", "make", "work", "no", "yes", "not");

    static final class Snapshot {
        final int version;
        final int charBuckets;
        final float charScale;
        final float lexScale;
        final float bias;
        final float t00, t01, t10, t11;
        final float start0, start1, end0, end1;
        final float[] ctxW;      // 32 floats
        final byte[] charQ;      // int8[charBuckets]
        final byte[] lexBlob;    // sorted ASCII lexical priors packed without newlines
        final int[] lexOffsets;  // length = lexCount + 1
        final int lexCount;
        final byte[] lexQ;       // int8[lexCount]

        Snapshot(
                int version,
                int charBuckets,
                float charScale,
                float lexScale,
                float bias,
                float t00,
                float t01,
                float t10,
                float t11,
                float start0,
                float start1,
                float end0,
                float end1,
                float[] ctxW,
                byte[] charQ,
                byte[] lexBlob,
                int[] lexOffsets,
                int lexCount,
                byte[] lexQ) {
            this.version = version;
            this.charBuckets = charBuckets;
            this.charScale = charScale;
            this.lexScale = lexScale;
            this.bias = bias;
            this.t00 = t00;
            this.t01 = t01;
            this.t10 = t10;
            this.t11 = t11;
            this.start0 = start0;
            this.start1 = start1;
            this.end0 = end0;
            this.end1 = end1;
            this.ctxW = ctxW;
            this.charQ = charQ;
            this.lexBlob = lexBlob;
            this.lexOffsets = lexOffsets;
            this.lexCount = lexCount;
            this.lexQ = lexQ;
        }
    }

    private static volatile Snapshot snapshot;
    private static volatile boolean loading;
    private static volatile long lastLoadFailureMs;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static final Object LOAD_LOCK = new Object();

    private GboardRamblerCodeSwitchModel() {}

    static void preload() {
        if (snapshot == null) {
            loadNow();
        }
    }

    /**
     * Loads synchronously on the caller's background thread while setting {@code loading=true}
     * and respecting retry cooldowns, without holding the class monitor across heavy decoding.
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
        synchronized (GboardRamblerCodeSwitchModel.class) {
            if (snapshot != null || loading) {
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
        }
        loadNow();
    }

    static boolean isLoaded() {
        Snapshot s = snapshot;
        return s != null && s.charBuckets > 0;
    }

    /**
     * Runs 2-state Viterbi decoding ({@code 0 = EN, 1 = BN}) over a sequence of Latin words in a
     * clause. Returns {@code null} if the model is unavailable or the clause is empty.
     */
    static boolean[] decodeClauseIsBangla(
            String[] lowerWords,
            boolean[] inEn,
            boolean[] inBn,
            boolean[] inColl) {
        if (lowerWords == null || lowerWords.length == 0) {
            return null;
        }
        Snapshot s = snapshot;
        if (s == null) {
            loadNow();
            s = snapshot;
        }
        if (s == null || s.charBuckets <= 0) {
            return null;
        }
        int n = Math.min(lowerWords.length, MAX_CLAUSE_TOKENS);
        int pureEnCnt = 0;
        int pureBnCnt = 0;
        for (int i = 0; i < n; i++) {
            if (inEn[i] && !inBn[i] && !inColl[i]) {
                pureEnCnt++;
            } else if (inBn[i] && !inEn[i]) {
                pureBnCnt++;
            }
        }

        float[] em = new float[n];
        for (int i = 0; i < n; i++) {
            float sc = scoreToken(s, lowerWords, inEn, inBn, inColl, i, n, pureEnCnt, pureBnCnt);
            // Protect unambiguous non-colliding tokens from being flipped by flanking Viterbi transitions.
            if (inBn[i] && !inEn[i] && !inColl[i] && sc < 6.0f) {
                sc = 6.0f;
            } else if (inEn[i] && !inBn[i] && !inColl[i] && sc > -6.0f) {
                sc = -6.0f;
            }
            em[i] = sc;
        }

        // 2-state Viterbi with primitive arrays (zero object allocation)
        float prev0 = s.start0 - 0.5f * em[0];
        float prev1 = s.start1 + 0.5f * em[0];
        byte[] bp0 = new byte[n];
        byte[] bp1 = new byte[n];
        for (int i = 1; i < n; i++) {
            float e0 = -0.5f * em[i];
            float e1 = 0.5f * em[i];

            float c00 = prev0 + s.t00 + e0;
            float c10 = prev1 + s.t10 + e0;
            float cur0;
            if (c10 > c00) {
                cur0 = c10;
                bp0[i] = 1;
            } else {
                cur0 = c00;
                bp0[i] = 0;
            }

            float c01 = prev0 + s.t01 + e1;
            float c11 = prev1 + s.t11 + e1;
            float cur1;
            if (c11 > c01) {
                cur1 = c11;
                bp1[i] = 1;
            } else {
                cur1 = c01;
                bp1[i] = 0;
            }
            prev0 = cur0;
            prev1 = cur1;
        }

        boolean[] isBn = new boolean[lowerWords.length];
        int st = (prev1 + s.end1) > (prev0 + s.end0) ? 1 : 0;
        isBn[n - 1] = st == 1;
        for (int i = n - 2; i >= 0; i--) {
            st = (st == 1 ? bp1[i + 1] : bp0[i + 1]);
            isBn[i] = st == 1;
        }
        return isBn;
    }

    /** Convenience score helper for single-token confidence inspection in tests. */
    static float scoreTokenConfidence(
            String[] lowerWords,
            boolean[] inEn,
            boolean[] inBn,
            boolean[] inColl,
            int idx) {
        Snapshot s = snapshot;
        if (s == null) {
            loadNow();
            s = snapshot;
        }
        if (s == null || s.charBuckets <= 0 || lowerWords == null || idx < 0 || idx >= lowerWords.length) {
            return 0f;
        }
        int n = Math.min(lowerWords.length, MAX_CLAUSE_TOKENS);
        int pureEnCnt = 0;
        int pureBnCnt = 0;
        for (int i = 0; i < n; i++) {
            if (inEn[i] && !inBn[i] && !inColl[i]) {
                pureEnCnt++;
            } else if (inBn[i] && !inEn[i]) {
                pureBnCnt++;
            }
        }
        return scoreToken(s, lowerWords, inEn, inBn, inColl, idx, n, pureEnCnt, pureBnCnt);
    }

    private static float scoreToken(
            Snapshot s,
            String[] words,
            boolean[] inEn,
            boolean[] inBn,
            boolean[] inColl,
            int idx,
            int n,
            int totalPureEn,
            int totalPureBn) {
        String w = words[idx];
        float score = s.bias;

        // 1. Char 2-4-gram hashed features (FNV-1a 32-bit over virtual "^" + w + "$", zero allocation)
        int pLen = w.length() + 2;
        int buckets = s.charBuckets;
        for (int ng = 2; ng <= 4; ng++) {
            for (int i = 0; i <= pLen - ng; i++) {
                int h = fnv1a32Padded(w, i, i + ng);
                int b = (int) (Integer.toUnsignedLong(h) % buckets);
                score += s.charQ[b] * s.charScale;
            }
        }

        // 2. 32 dense context/dictionary/neighbor features
        float[] cw = s.ctxW;
        boolean curEn = inEn[idx];
        boolean curBn = inBn[idx];
        boolean curColl = inColl[idx];
        if (curEn && !curBn) score += cw[0];
        if (curBn && !curEn) score += cw[1];
        if (curEn && curBn) score += cw[2];
        if (curColl) score += cw[3];
        if (w.indexOf('\'') >= 0) score += cw[4];
        if (w.length() <= 2) score += cw[5];
        else if (w.length() >= 7) score += cw[6];

        boolean pEn = idx > 0 && inEn[idx - 1] && !inBn[idx - 1] && !inColl[idx - 1];
        boolean pBn = idx > 0 && inBn[idx - 1] && !inEn[idx - 1];
        boolean pColl = idx > 0 && inColl[idx - 1];
        boolean nEn = idx + 1 < n && inEn[idx + 1] && !inBn[idx + 1] && !inColl[idx + 1];
        boolean nBn = idx + 1 < n && inBn[idx + 1] && !inEn[idx + 1];
        boolean nColl = idx + 1 < n && inColl[idx + 1];
        boolean p2En = idx > 1 && inEn[idx - 2] && !inBn[idx - 2] && !inColl[idx - 2];
        boolean p2Bn = idx > 1 && inBn[idx - 2] && !inEn[idx - 2];
        boolean n2En = idx + 2 < n && inEn[idx + 2] && !inBn[idx + 2] && !inColl[idx + 2];
        boolean n2Bn = idx + 2 < n && inBn[idx + 2] && !inEn[idx + 2];

        if (pEn) score += cw[7];
        if (pBn) score += cw[8];
        if (nEn) score += cw[9];
        if (nBn) score += cw[10];
        if (pEn && curColl) score += 1.5f * cw[11];
        if (nEn && curColl) score += 1.5f * cw[12];
        if (pBn && curColl) score += 1.5f * cw[13];
        if (nBn && curColl) score += 1.5f * cw[14];
        if (pEn && nEn) score += 1.5f * cw[15];
        if (pBn && nBn) score += 1.5f * cw[16];
        if (p2En) score += 0.7f * cw[17];
        if (p2Bn) score += 0.7f * cw[18];
        if (n2En) score += 0.7f * cw[19];
        if (n2Bn) score += 0.7f * cw[20];
        if (idx == 0) score += cw[21];
        if (idx == n - 1) score += cw[22];

        int otherPureEn = totalPureEn - ((curEn && !curBn && !curColl) ? 1 : 0);
        int otherPureBn = totalPureBn - ((curBn && !curEn) ? 1 : 0);
        if (otherPureEn >= 2 && otherPureBn == 0) score += 2.0f * cw[23];
        if (otherPureBn >= 2 && otherPureEn == 0) score += 2.0f * cw[24];
        if (otherPureBn >= 1 && otherPureEn >= 1) score += cw[25];
        if (pColl && nBn) score += cw[26];
        if (pColl && nEn) score += cw[27];
        if (nColl && pBn) score += cw[28];
        if (nColl && pEn) score += cw[29];
        if (idx > 0 && EN_LEFT_MODIFIERS.containsKey(words[idx - 1])) score += 1.8f * cw[30];
        if (idx + 1 < n && EN_RIGHT_HEADS.containsKey(words[idx + 1])) score += 1.8f * cw[31];

        // 3. Lexical prior (O(log L) zero-allocation binary search on flat ASCII byte blob)
        int lid = findLexId(s, w);
        if (lid >= 0) {
            score += s.lexQ[lid] * s.lexScale;
        }
        return score;
    }

    private static int findLexId(Snapshot s, String w) {
        int lo = 0;
        int hi = s.lexCount - 1;
        int wLen = w.length();
        byte[] blob = s.lexBlob;
        int[] offs = s.lexOffsets;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = offs[mid];
            int len = offs[mid + 1] - start;
            int min = len < wLen ? len : wLen;
            int cmp = 0;
            for (int k = 0; k < min; k++) {
                int diff = (blob[start + k] & 0xFF) - w.charAt(k);
                if (diff != 0) {
                    cmp = diff;
                    break;
                }
            }
            if (cmp == 0) {
                cmp = len - wLen;
            }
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

    private static int fnv1a32Padded(String w, int start, int end) {
        int wLen = w.length();
        int h = 0x811c9dc5;
        for (int i = start; i < end; i++) {
            char ch;
            if (i == 0) {
                ch = '^';
            } else if (i == wLen + 1) {
                ch = '$';
            } else {
                ch = w.charAt(i - 1);
            }
            h ^= (ch & 0xFF);
            h *= 0x01000193;
        }
        return h;
    }

    static int fnv1a32(String s, int start, int end) {
        int h = 0x811c9dc5;
        for (int i = start; i < end; i++) {
            h ^= (s.charAt(i) & 0xFF);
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
        synchronized (LOAD_LOCK) {
            if (snapshot != null) {
                loading = false;
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    loading = false;
                    return;
                }
            }
            try {
                byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(
                        GboardRamblerCodeSwitchData.modelGzipBase64Chunks());
                byte[] raw = gunzipAll(gz);
                if (raw.length < 44 || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'C' || raw[3] != 'S') {
                    throw new IllegalStateException("Invalid RBCS header");
                }
                int ver = u16(raw, 4);
                if (ver != 1 && ver != 2) {
                    throw new IllegalStateException("Unsupported RBCS version: " + ver);
                }
                int charBuckets = u16(raw, 6);
                int lexCount = u16(raw, 8);
                int lexUtf8Len = s32(raw, 10);
                float charScale = f32(raw, 14);
                float lexScale = f32(raw, 18);
                float bias = f32(raw, 22);
                float t00 = f32(raw, 26);
                float t01 = f32(raw, 30);
                float t10 = f32(raw, 34);
                float t11 = f32(raw, 38);
                int pos = 42;
                float[] ctxW = new float[32];
                for (int i = 0; i < 32; i++) {
                    ctxW[i] = f32(raw, pos);
                    pos += 4;
                }
                byte[] charQ = new byte[charBuckets];
                System.arraycopy(raw, pos, charQ, 0, charBuckets);
                pos += charBuckets;

                byte[] lexBlob = new byte[Math.max(0, lexUtf8Len)];
                int[] lexOffsets = new int[lexCount + 1];
                int writePos = 0;
                int wIdx = 0;
                lexOffsets[0] = 0;
                for (int i = 0; i < lexUtf8Len; i++) {
                    byte b = raw[pos + i];
                    if (b == '\n' && wIdx + 1 < lexCount) {
                        lexOffsets[++wIdx] = writePos;
                    } else if (b != '\r') {
                        lexBlob[writePos++] = b;
                    }
                }
                while (wIdx + 1 < lexCount) {
                    lexOffsets[++wIdx] = writePos;
                }
                lexOffsets[lexCount] = writePos;
                if (writePos != lexBlob.length) {
                    lexBlob = Arrays.copyOf(lexBlob, writePos);
                }
                pos += lexUtf8Len;

                byte[] lexQ = new byte[lexCount];
                System.arraycopy(raw, pos, lexQ, 0, lexCount);
                pos += lexCount;

                float start0 = 0f;
                float start1 = 0f;
                float end0 = 0f;
                float end1 = 0f;
                if (ver == 2 && pos + 16 <= raw.length) {
                    start0 = f32(raw, pos);
                    start1 = f32(raw, pos + 4);
                    end0 = f32(raw, pos + 8);
                    end1 = f32(raw, pos + 12);
                }

                snapshot = new Snapshot(
                        ver, charBuckets, charScale, lexScale, bias,
                        t00, t01, t10, t11, start0, start1, end0, end1,
                        ctxW, charQ, lexBlob, lexOffsets, lexCount, lexQ);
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
        ByteArrayOutputStream out = new ByteArrayOutputStream(24576);
        byte[] buf = new byte[4096];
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

    private static HashMap<String, Boolean> buildSet(String... items) {
        HashMap<String, Boolean> map = new HashMap<>(items.length * 2);
        for (String item : items) {
            map.put(item.toLowerCase(Locale.US), Boolean.TRUE);
        }
        return map;
    }
}
