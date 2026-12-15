package com.akshaykadam.pixelboard.extension.rambler;

import java.util.Arrays;
import java.util.HashSet;

/**
 * Pure-Java Linear-Chain Viterbi Code-Switch Tagger ({@code RBCS v1} / {@code RBCS v2})
 * for Mixed Mode ({@code abc -> বাংলা}).
 */
final class GboardRamblerCodeSwitchModel {
    private static final int MAX_CLAUSE_TOKENS = 128;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private static final HashSet<String> EN_LEFT_MODIFIERS = GboardRamblerPayloadCodec.stringSet(
            "the", "a", "an", "my", "your", "his", "her", "our", "their", "this", "that",
            "no", "any", "some", "more", "big", "small", "new", "old", "black", "white",
            "red", "blue", "green", "dark", "light", "status", "search", "nav", "tool",
            "file", "user", "domain", "heart", "frame", "exchange", "flash", "skin",
            "bare", "sore", "fine", "one", "two", "very", "so", "on", "in", "at", "of",
            "want", "need", "have", "going", "trying", "used", "how", "what", "why");

    private static final HashSet<String> EN_RIGHT_HEADS = GboardRamblerPayloadCodec.stringSet(
            "file", "files", "bar", "mode", "rate", "name", "care", "alarm", "metal",
            "throat", "restaurant", "video", "videos", "app", "update", "test", "bugs",
            "options", "you", "we", "they", "is", "are", "was", "were", "go", "be",
            "do", "have", "get", "make", "work", "no", "yes", "not");

    static final class Snapshot {
        final int version, charBuckets, lexCount;
        final float charScale, lexScale, bias, t00, t01, t10, t11, start0, start1, end0, end1;
        final float[] ctxW;
        final byte[] charQ, lexBlob, lexQ;
        final int[] lexOffsets;

        Snapshot(int version, int charBuckets, float charScale, float lexScale, float bias,
                float t00, float t01, float t10, float t11,
                float start0, float start1, float end0, float end1,
                float[] ctxW, byte[] charQ, byte[] lexBlob, int[] lexOffsets, int lexCount, byte[] lexQ) {
            this.version = version;
            this.charBuckets = charBuckets;
            this.charScale = charScale;
            this.lexScale = lexScale;
            this.bias = bias;
            this.t00 = t00; this.t01 = t01; this.t10 = t10; this.t11 = t11;
            this.start0 = start0; this.start1 = start1; this.end0 = end0; this.end1 = end1;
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
    private static final Object LOAD_LOCK = new Object();

    private GboardRamblerCodeSwitchModel() {}

    static void preload() { if (snapshot == null) loadNow(); }

    private static boolean inFailureCooldown() {
        long failAt = lastLoadFailureMs;
        if (failAt == 0L) return false;
        long elapsed = System.currentTimeMillis() - failAt;
        return elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS;
    }

    /** Loads synchronously on caller's background thread while respecting LOAD_LOCK and retry cooldowns. */
    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading || inFailureCooldown()) return;
        loadNow();
    }

    static boolean isLoaded() { Snapshot s = snapshot; return s != null && s.charBuckets > 0; }

    /** Runs 2-state Viterbi decoding ({@code 0 = EN, 1 = BN}) over Latin words in chunks of 128 tokens. */
    static boolean[] decodeClauseIsBangla(
            String[] lowerWords, boolean[] inEn, boolean[] inBn, boolean[] inColl) {
        if (lowerWords == null || lowerWords.length == 0) return null;
        Snapshot s = snapshot;
        if (s == null) { loadNow(); s = snapshot; }
        if (s == null || s.charBuckets <= 0) return null;

        int total = lowerWords.length;
        boolean[] isBn = new boolean[total];
        int bufCap = Math.min(total, MAX_CLAUSE_TOKENS);
        float[] em = new float[bufCap];
        byte[] bp0 = new byte[bufCap], bp1 = new byte[bufCap];

        for (int chunkStart = 0; chunkStart < total; chunkStart += MAX_CLAUSE_TOKENS) {
            int chunkEnd = Math.min(total, chunkStart + MAX_CLAUSE_TOKENS), chunkLen = chunkEnd - chunkStart;
            int pureEnCnt = 0, pureBnCnt = 0;
            for (int i = chunkStart; i < chunkEnd; i++) {
                if (inEn[i] && !inBn[i] && !inColl[i]) pureEnCnt++;
                else if (inBn[i] && !inEn[i]) pureBnCnt++;
            }
            for (int k = 0; k < chunkLen; k++) {
                int i = chunkStart + k;
                float sc = scoreToken(s, lowerWords, inEn, inBn, inColl, i, chunkStart, chunkEnd, pureEnCnt, pureBnCnt);
                if (inBn[i] && !inEn[i] && !inColl[i] && sc < 6.0f) sc = 6.0f;
                else if (inEn[i] && !inBn[i] && !inColl[i] && sc > -6.0f) sc = -6.0f;
                em[k] = sc;
            }
            float prev0 = s.start0 - 0.5f * em[0], prev1 = s.start1 + 0.5f * em[0];
            for (int k = 1; k < chunkLen; k++) {
                float e0 = -0.5f * em[k], e1 = 0.5f * em[k];
                float c00 = prev0 + s.t00 + e0, c10 = prev1 + s.t10 + e0;
                float cur0 = c10 > c00 ? c10 : c00;
                bp0[k] = (byte) (c10 > c00 ? 1 : 0);
                float c01 = prev0 + s.t01 + e1, c11 = prev1 + s.t11 + e1;
                float cur1 = c11 > c01 ? c11 : c01;
                bp1[k] = (byte) (c11 > c01 ? 1 : 0);
                prev0 = cur0;
                prev1 = cur1;
            }
            int st = (prev1 + s.end1) > (prev0 + s.end0) ? 1 : 0;
            isBn[chunkEnd - 1] = st == 1;
            for (int k = chunkLen - 2; k >= 0; k--) {
                st = st == 1 ? bp1[k + 1] : bp0[k + 1];
                isBn[chunkStart + k] = st == 1;
            }
        }
        return isBn;
    }

    static float scoreTokenConfidence(
            String[] lowerWords, boolean[] inEn, boolean[] inBn, boolean[] inColl, int idx) {
        Snapshot s = snapshot;
        if (s == null) { loadNow(); s = snapshot; }
        if (s == null || s.charBuckets <= 0 || lowerWords == null || inEn == null || inBn == null || inColl == null) {
            return 0f;
        }
        int n = Math.min(Math.min(lowerWords.length, MAX_CLAUSE_TOKENS),
                Math.min(inEn.length, Math.min(inBn.length, inColl.length)));
        if (idx < 0 || idx >= n) return 0f;
        int pureEnCnt = 0, pureBnCnt = 0;
        for (int i = 0; i < n; i++) {
            if (inEn[i] && !inBn[i] && !inColl[i]) pureEnCnt++;
            else if (inBn[i] && !inEn[i]) pureBnCnt++;
        }
        return scoreToken(s, lowerWords, inEn, inBn, inColl, idx, 0, n, pureEnCnt, pureBnCnt);
    }

    private static float scoreToken(
            Snapshot s, String[] words, boolean[] inEn, boolean[] inBn, boolean[] inColl,
            int idx, int start, int end, int totalPureEn, int totalPureBn) {
        String w = words[idx];
        float score = s.bias;

        int pLen = w.length() + 2, buckets = s.charBuckets;
        for (int ng = 2; ng <= 4; ng++) {
            for (int i = 0; i <= pLen - ng; i++) {
                int b = (int) (Integer.toUnsignedLong(fnv1a32Padded(w, i, i + ng)) % buckets);
                score += s.charQ[b] * s.charScale;
            }
        }

        float[] cw = s.ctxW;
        boolean curEn = inEn[idx], curBn = inBn[idx], curColl = inColl[idx];
        if (curEn && !curBn) score += cw[0];
        if (curBn && !curEn) score += cw[1];
        if (curEn && curBn) score += cw[2];
        if (curColl) score += cw[3];
        if (w.indexOf('\'') >= 0) score += cw[4];
        if (w.length() <= 2) score += cw[5];
        else if (w.length() >= 7) score += cw[6];

        boolean pEn = idx > start && inEn[idx - 1] && !inBn[idx - 1] && !inColl[idx - 1];
        boolean pBn = idx > start && inBn[idx - 1] && !inEn[idx - 1];
        boolean pColl = idx > start && inColl[idx - 1];
        boolean nEn = idx + 1 < end && inEn[idx + 1] && !inBn[idx + 1] && !inColl[idx + 1];
        boolean nBn = idx + 1 < end && inBn[idx + 1] && !inEn[idx + 1];
        boolean nColl = idx + 1 < end && inColl[idx + 1];
        boolean p2En = idx - 2 >= start && inEn[idx - 2] && !inBn[idx - 2] && !inColl[idx - 2];
        boolean p2Bn = idx - 2 >= start && inBn[idx - 2] && !inEn[idx - 2];
        boolean n2En = idx + 2 < end && inEn[idx + 2] && !inBn[idx + 2] && !inColl[idx + 2];
        boolean n2Bn = idx + 2 < end && inBn[idx + 2] && !inEn[idx + 2];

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
        if (idx == start) score += cw[21];
        if (idx == end - 1) score += cw[22];

        int otherPureEn = totalPureEn - ((curEn && !curBn && !curColl) ? 1 : 0);
        int otherPureBn = totalPureBn - ((curBn && !curEn) ? 1 : 0);
        if (otherPureEn >= 2 && otherPureBn == 0) score += 2.0f * cw[23];
        if (otherPureBn >= 2 && otherPureEn == 0) score += 2.0f * cw[24];
        if (otherPureBn >= 1 && otherPureEn >= 1) score += cw[25];
        if (pColl && nBn) score += cw[26];
        if (pColl && nEn) score += cw[27];
        if (nColl && pBn) score += cw[28];
        if (nColl && pEn) score += cw[29];
        if (idx > start && EN_LEFT_MODIFIERS.contains(words[idx - 1])) score += 1.8f * cw[30];
        if (idx + 1 < end && EN_RIGHT_HEADS.contains(words[idx + 1])) score += 1.8f * cw[31];

        int lid = findLexId(s, w);
        if (lid >= 0) score += s.lexQ[lid] * s.lexScale;
        return score;
    }

    private static int findLexId(Snapshot s, String w) {
        int lo = 0, hi = s.lexCount - 1, wLen = w.length();
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = s.lexOffsets[mid], len = s.lexOffsets[mid + 1] - start;
            int min = Math.min(len, wLen), cmp = 0;
            for (int k = 0; k < min; k++) {
                int diff = (s.lexBlob[start + k] & 0xFF) - w.charAt(k);
                if (diff != 0) { cmp = diff; break; }
            }
            if (cmp == 0) cmp = len - wLen;
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -1;
    }

    private static int fnv1a32Padded(String w, int start, int end) {
        int wLen = w.length(), h = 0x811c9dc5;
        for (int i = start; i < end; i++) {
            char ch = i == 0 ? '^' : (i == wLen + 1 ? '$' : w.charAt(i - 1));
            h = (h ^ (ch & 0xFF)) * 0x01000193;
        }
        return h;
    }

    static int fnv1a32(String s, int start, int end) {
        int h = 0x811c9dc5;
        for (int i = start; i < end; i++) h = (h ^ (s.charAt(i) & 0xFF)) * 0x01000193;
        return h;
    }

    private static void loadNow() {
        if (snapshot != null || inFailureCooldown()) return;
        synchronized (LOAD_LOCK) {
            if (snapshot != null || inFailureCooldown()) return;
            loading = true;
            try {
                byte[] raw = GboardRamblerPayloadCodec.gunzipAll(
                        GboardRamblerCodeSwitchData.modelGzipBase64Chunks(), 24576);
                if (raw.length < 44 || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'C' || raw[3] != 'S') {
                    throw new IllegalStateException("Invalid RBCS header");
                }
                int ver = GboardRamblerPayloadCodec.u16(raw, 4);
                if (ver != 1 && ver != 2) throw new IllegalStateException("Unsupported RBCS version: " + ver);
                int charBuckets = GboardRamblerPayloadCodec.u16(raw, 6);
                int lexCount = GboardRamblerPayloadCodec.u16(raw, 8);
                int lexUtf8Len = GboardRamblerPayloadCodec.s32(raw, 10);
                float charScale = GboardRamblerPayloadCodec.f32(raw, 14);
                float lexScale = GboardRamblerPayloadCodec.f32(raw, 18);
                float bias = GboardRamblerPayloadCodec.f32(raw, 22);
                float t00 = GboardRamblerPayloadCodec.f32(raw, 26);
                float t01 = GboardRamblerPayloadCodec.f32(raw, 30);
                float t10 = GboardRamblerPayloadCodec.f32(raw, 34);
                float t11 = GboardRamblerPayloadCodec.f32(raw, 38);
                int pos = 42;
                float[] ctxW = new float[32];
                for (int i = 0; i < 32; i++, pos += 4) ctxW[i] = GboardRamblerPayloadCodec.f32(raw, pos);
                byte[] charQ = Arrays.copyOfRange(raw, pos, pos += charBuckets);

                byte[] lexBlob = new byte[Math.max(0, lexUtf8Len)];
                int[] lexOffsets = new int[lexCount + 1];
                int writePos = 0, wIdx = 0;
                for (int i = 0; i < lexUtf8Len; i++) {
                    byte b = raw[pos + i];
                    if (b == '\n') { if (wIdx + 1 < lexCount) lexOffsets[++wIdx] = writePos; }
                    else if (b != '\r') lexBlob[writePos++] = b;
                }
                while (wIdx + 1 < lexCount) lexOffsets[++wIdx] = writePos;
                lexOffsets[lexCount] = writePos;
                if (writePos != lexBlob.length) lexBlob = Arrays.copyOf(lexBlob, writePos);
                pos += lexUtf8Len;

                byte[] lexQ = Arrays.copyOfRange(raw, pos, pos += lexCount);
                float start0 = 0f, start1 = 0f, end0 = 0f, end1 = 0f;
                if (ver == 2 && pos + 16 <= raw.length) {
                    start0 = GboardRamblerPayloadCodec.f32(raw, pos);
                    start1 = GboardRamblerPayloadCodec.f32(raw, pos + 4);
                    end0 = GboardRamblerPayloadCodec.f32(raw, pos + 8);
                    end1 = GboardRamblerPayloadCodec.f32(raw, pos + 12);
                }

                snapshot = new Snapshot(ver, charBuckets, charScale, lexScale, bias,
                        t00, t01, t10, t11, start0, start1, end0, end1,
                        ctxW, charQ, lexBlob, lexOffsets, lexCount, lexQ);
                lastLoadFailureMs = 0L;
            } catch (Throwable err) {
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
            }
        }
    }
}
