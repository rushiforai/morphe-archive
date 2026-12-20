package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLMData.*;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.util.Arrays;
import java.util.HashSet;

/**
 * Pure-Java Leak-Free Linear-Chain Viterbi Code-Switch Tagger ({@code RBCS v2}),
 * matching {@code scripts/train_codeswitch_tagger.py} over flat primitive arrays.
 */
public final class GboardRamblerCodeSwitchModel {
    private static final int HEADER_BYTES = 42, NUM_CTX_FEATS = 32, MAX_CLAUSE_WORDS = 128;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;
    private static final HashSet<String> EN_LEFT_MODIFIERS = wordSet("the a an my your his her our their this that no any some more big small new old black white red blue green dark light status search nav tool file user domain heart frame exchange flash skin bare sore fine one two very so on in at of want need have going trying used how what why");
    private static final HashSet<String> EN_RIGHT_HEADS = wordSet("file files bar mode rate name care alarm metal throat restaurant video videos app update test bugs options you we they is are was were go be do have get make work no yes not");

    static final class Snapshot {
        final int charBuckets, lexCount;
        final float charScale, lexScale, bias;
        final float[] ctxW, trans, startT, endT;
        final byte[] charQ, lexBlob, lexQ;
        final int[] lexOffsets;

        Snapshot(int cb, int lc, float cs, float ls, float b, float[] cw, float[] tr, float[] st, float[] et, byte[] cq, byte[] lb, int[] lo, byte[] lq) {
            charBuckets = cb; lexCount = lc; charScale = cs; lexScale = ls; bias = b;
            ctxW = cw; trans = tr; startT = st; endT = et; charQ = cq; lexBlob = lb; lexOffsets = lo; lexQ = lq;
        }
    }

    private static final Object LOAD_LOCK = new Object();
    private static volatile Snapshot snapshot; private static volatile boolean loading; private static volatile long lastLoadFailureMs;
    private GboardRamblerCodeSwitchModel() {}

    public static boolean isLoaded() { return snapshot != null; }
    public static void preload() { loadQuietlyIfNeeded(); }

    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return;
        synchronized (LOAD_LOCK) { if (snapshot != null || loading || inCooldown(lastLoadFailureMs, LOAD_RETRY_COOLDOWN_MS)) return; loading = true; loadNow(); }
    }

    public static boolean[] decodeClauseIsBangla(String[] lowerWords, boolean[] inEnDict, boolean[] inBnSignals, boolean[] inCollision) {
        if (lowerWords == null || lowerWords.length == 0) return null;
        if (snapshot == null) loadQuietlyIfNeeded();
        Snapshot s = snapshot; if (s == null || s.charBuckets <= 0) return null;
        int total = lowerWords.length; boolean[] out = new boolean[total];
        for (int off = 0; off < total; off += MAX_CLAUSE_WORDS) {
            decodeWindow(s, lowerWords, inEnDict, inBnSignals, inCollision, off, Math.min(MAX_CLAUSE_WORDS, total - off), out);
        }
        return out;
    }

    private static void decodeWindow(Snapshot s, String[] words, boolean[] inEn, boolean[] inBn, boolean[] inColl, int off, int T, boolean[] out) {
        int totalPureEn = 0, totalPureBn = 0;
        for (int t = 0; t < T; t++) {
            int gi = off + t; boolean en = at(inEn, gi), bn = at(inBn, gi), co = at(inColl, gi);
            if (en && !bn && !co) totalPureEn++; if (bn && !en) totalPureBn++;
        }
        float[] em = new float[T]; byte[] bp0 = new byte[T], bp1 = new byte[T];
        for (int t = 0; t < T; t++) em[t] = scoreToken(s, words, inEn, inBn, inColl, off, T, t, totalPureEn, totalPureBn);
        float dp0 = -0.5f * em[0] + s.startT[0], dp1 = 0.5f * em[0] + s.startT[1];
        for (int t = 1; t < T; t++) {
            float e0 = -0.5f * em[t], e1 = 0.5f * em[t], nd0, nd1;
            float s00 = dp0 + s.trans[0] + e0, s10 = dp1 + s.trans[2] + e0;
            if (s10 > s00) { nd0 = s10; bp0[t] = 1; } else { nd0 = s00; bp0[t] = 0; }
            float s01 = dp0 + s.trans[1] + e1, s11 = dp1 + s.trans[3] + e1;
            if (s11 > s01) { nd1 = s11; bp1[t] = 1; } else { nd1 = s01; bp1[t] = 0; }
            dp0 = nd0; dp1 = nd1;
        }
        int cur = (dp1 + s.endT[1]) > (dp0 + s.endT[0]) ? 1 : 0; out[off + T - 1] = cur == 1;
        for (int t = T - 1; t > 0; t--) { cur = cur == 0 ? bp0[t] : bp1[t]; out[off + t - 1] = cur == 1; }
    }

    static float scoreTokenConfidence(String[] lowerWords, boolean[] inEnDict, boolean[] inBnSignals, boolean[] inCollision, int idx) {
        if (lowerWords == null || idx < 0 || idx >= lowerWords.length || idx >= MAX_CLAUSE_WORDS) return 0f;
        if (snapshot == null) loadQuietlyIfNeeded();
        Snapshot s = snapshot; if (s == null || s.charBuckets <= 0) return 0f;
        int T = Math.min(lowerWords.length, MAX_CLAUSE_WORDS), totalPureEn = 0, totalPureBn = 0;
        for (int t = 0; t < T; t++) {
            boolean en = at(inEnDict, t), bn = at(inBnSignals, t), co = at(inCollision, t);
            if (en && !bn && !co) totalPureEn++; if (bn && !en) totalPureBn++;
        }
        return scoreToken(s, lowerWords, inEnDict, inBnSignals, inCollision, 0, T, idx, totalPureEn, totalPureBn);
    }

    private static boolean at(boolean[] a, int i) { return a != null && i >= 0 && i < a.length && a[i]; }

    private static float scoreToken(Snapshot s, String[] words, boolean[] inEnDict, boolean[] inBnSignals, boolean[] inCollision,
            int off, int T, int t, int totalPureEn, int totalPureBn) {
        int gi = off + t; String w = words[gi]; float em = s.bias;
        if (w != null && !w.isEmpty()) {
            int len = w.length(), wrap = len + 2;
            for (int n = 2; n <= 4; n++) for (int i = 0; i + n <= wrap; i++) {
                int h = 0x811c9dc5;
                for (int k = 0; k < n; k++) { int p = i + k; char ch = p == 0 ? '^' : (p == wrap - 1 ? '$' : w.charAt(p - 1)); h = (h ^ (ch & 0xFF)) * 0x01000193; }
                int b = (int) (Integer.toUnsignedLong(h) % s.charBuckets); em += s.charQ[b] * s.charScale;
            }
            if (s.lexCount > 0) {
                int lid = bsearchUtf8Table(s.lexBlob, s.lexOffsets, s.lexCount, w, false);
                if (lid >= 0) em += s.lexQ[lid] * s.lexScale;
            }
        }
        boolean inEn = at(inEnDict, gi), inBn = at(inBnSignals, gi), inColl = at(inCollision, gi);
        int pureEnCnt = totalPureEn - (inEn && !inBn && !inColl ? 1 : 0), pureBnCnt = totalPureBn - (inBn && !inEn ? 1 : 0);
        boolean pEn = t > 0 && at(inEnDict, gi - 1) && !at(inBnSignals, gi - 1) && !at(inCollision, gi - 1);
        boolean pBn = t > 0 && at(inBnSignals, gi - 1) && !at(inEnDict, gi - 1), pColl = t > 0 && at(inCollision, gi - 1);
        boolean nEn = t + 1 < T && at(inEnDict, gi + 1) && !at(inBnSignals, gi + 1) && !at(inCollision, gi + 1);
        boolean nBn = t + 1 < T && at(inBnSignals, gi + 1) && !at(inEnDict, gi + 1), nColl = t + 1 < T && at(inCollision, gi + 1);
        boolean p2En = t > 1 && at(inEnDict, gi - 2) && !at(inBnSignals, gi - 2) && !at(inCollision, gi - 2);
        boolean p2Bn = t > 1 && at(inBnSignals, gi - 2) && !at(inEnDict, gi - 2);
        boolean n2En = t + 2 < T && at(inEnDict, gi + 2) && !at(inBnSignals, gi + 2) && !at(inCollision, gi + 2);
        boolean n2Bn = t + 2 < T && at(inBnSignals, gi + 2) && !at(inEnDict, gi + 2);
        float[] cw = s.ctxW;
        if (inEn && !inBn) em += cw[0]; if (inBn && !inEn) em += cw[1]; if (inEn && inBn) em += cw[2]; if (inColl) em += cw[3];
        if (w != null && w.indexOf('\'') >= 0) em += cw[4]; if (w != null && w.length() <= 2) em += cw[5]; if (w != null && w.length() >= 7) em += cw[6];
        if (pEn) em += cw[7]; if (pBn) em += cw[8]; if (nEn) em += cw[9]; if (nBn) em += cw[10];
        if (pEn && inColl) em += 1.5f * cw[11]; if (nEn && inColl) em += 1.5f * cw[12];
        if (pBn && inColl) em += 1.5f * cw[13]; if (nBn && inColl) em += 1.5f * cw[14];
        if (pEn && nEn) em += 1.5f * cw[15]; if (pBn && nBn) em += 1.5f * cw[16];
        if (p2En) em += 0.7f * cw[17]; if (p2Bn) em += 0.7f * cw[18]; if (n2En) em += 0.7f * cw[19]; if (n2Bn) em += 0.7f * cw[20];
        if (t == 0) em += cw[21]; if (t == T - 1) em += cw[22];
        if (pureEnCnt >= 2 && pureBnCnt == 0) em += 2.0f * cw[23];
        if (pureBnCnt >= 2 && pureEnCnt == 0) em += 2.0f * cw[24];
        if (pureBnCnt >= 1 && pureEnCnt >= 1) em += cw[25];
        if (pColl && nBn) em += cw[26]; if (pColl && nEn) em += cw[27]; if (nColl && pBn) em += cw[28]; if (nColl && pEn) em += cw[29];
        if (t > 0 && words[gi - 1] != null && EN_LEFT_MODIFIERS.contains(words[gi - 1])) em += 1.8f * cw[30];
        if (t + 1 < T && words[gi + 1] != null && EN_RIGHT_HEADS.contains(words[gi + 1])) em += 1.8f * cw[31];
        return em;
    }

    private static void loadNow() {
        try {
            byte[] raw = gunzipAssetAll(GboardRamblerCodeSwitchData.assetName(), 32_768);
            int ver = hasMagic(raw, HEADER_BYTES, 0x52424353) ? u16(raw, 4) : -1;
            if (ver < 1 || ver > 2) throw new IllegalStateException("Invalid RBCS header");
            int cb = u16(raw, 6), lc = u16(raw, 8), lexLen = s32(raw, 10);
            if (cb <= 0 || lexLen < 0) throw new IllegalStateException("Invalid RBCS dims");
            float cSc = f32(raw, 14), lSc = f32(raw, 18), bias = f32(raw, 22);
            float[] trans = {f32(raw, 26), f32(raw, 30), f32(raw, 34), f32(raw, 38)};
            int pos = HEADER_BYTES;
            if (pos + NUM_CTX_FEATS * 4 + cb + lexLen + lc > raw.length) throw new IllegalStateException("Truncated RBCS payload");
            float[] ctxW = readFloats(raw, pos, NUM_CTX_FEATS); pos += NUM_CTX_FEATS * 4;
            byte[] charQ = Arrays.copyOfRange(raw, pos, pos + cb); pos += cb;
            int[] lexOffsets = new int[lc + 1]; byte[] lexBlob = parseLineTable(raw, pos, lexLen, lc, false, lexOffsets); pos += lexLen;
            byte[] lexQ = Arrays.copyOfRange(raw, pos, pos + lc); pos += lc;
            float[] startT = ver >= 2 && pos + 16 <= raw.length ? new float[]{f32(raw, pos), f32(raw, pos + 4)} : new float[2];
            float[] endT = ver >= 2 && pos + 16 <= raw.length ? new float[]{f32(raw, pos + 8), f32(raw, pos + 12)} : new float[2];
            snapshot = new Snapshot(cb, lc, cSc, lSc, bias, ctxW, trans, startT, endT, charQ, lexBlob, lexOffsets, lexQ);
            lastLoadFailureMs = 0L;
        } catch (Throwable err) { lastLoadFailureMs = System.currentTimeMillis(); }
        finally { loading = false; }
    }
}
