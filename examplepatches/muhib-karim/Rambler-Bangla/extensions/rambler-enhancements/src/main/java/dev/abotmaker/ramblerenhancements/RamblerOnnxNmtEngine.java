/*
 * On-device MarianMT INT8 ONNX seq2seq translator backed by RamblerOrtBridge.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import org.json.*;
import java.io.*;
import java.util.*;

/** Performs causal autoregressive offline MarianMT translation via {@link RamblerOrtBridge}. */
public final class RamblerOnnxNmtEngine implements Closeable {
    private static final int DEFAULT_MAX_LEN = 128, SEGMENT_CHAR_SOFT_LIMIT = 220;
    private static final String[] ENC_IN_NAMES = {"input_ids", "attention_mask"}, ENC_OUT_NAMES = {"last_hidden_state"},
            DEC_IN_NAMES = {"input_ids", "encoder_hidden_states", "encoder_attention_mask"}, DEC_OUT_NAMES = {"next_logits"};
    private static final int[] ENC_IN_TYPES = {RamblerOrtBridge.TYPE_INT64, RamblerOrtBridge.TYPE_INT64},
            DEC_IN_TYPES = {RamblerOrtBridge.TYPE_INT64, RamblerOrtBridge.TYPE_FLOAT, RamblerOrtBridge.TYPE_INT64};

    private final RamblerUnigramTokenizer tokenizer;
    private final int maxSourceLen, maxTargetLen;
    private final Map<String, String> langPrefixMap;
    private long encoderPtr, decoderPtr;

    private RamblerOnnxNmtEngine(long enc, long dec, RamblerUnigramTokenizer tok, int ms, int mt, Map<String, String> pm) {
        encoderPtr = enc; decoderPtr = dec; tokenizer = tok; maxSourceLen = ms; maxTargetLen = mt; langPrefixMap = pm;
    }

    public static RamblerOnnxNmtEngine open(Context ctx, File packDir, int intraOpThreads) throws IOException {
        if (ctx == null || packDir == null || !packDir.isDirectory()) throw new IOException("Invalid offline NMT pack directory.");
        if (!RamblerOfflineNativeLoader.ensureLoaded(ctx)) throw new IllegalStateException("ONNX Runtime unavailable: " + RamblerOfflineNativeLoader.getLastError());
        File metaF = new File(packDir, "meta.json");
        if (!metaF.isFile()) throw new IOException("Missing NMT meta.json in " + packDir.getName());
        JSONObject meta;
        try { String raw = RamblerIo.readUtf8(metaF, 4 * 1024 * 1024); meta = new JSONObject(raw == null ? "" : raw); }
        catch (JSONException e) { throw new IOException("Invalid NMT meta.json: " + e.getMessage(), e); }
        int maxSrc = Math.max(16, meta.optInt("max_source_len", DEFAULT_MAX_LEN)), maxTgt = Math.max(16, meta.optInt("max_target_len", DEFAULT_MAX_LEN));
        Map<String, String> prefixMap = new HashMap<>(); JSONObject pObj = meta.optJSONObject("lang_prefix_map");
        if (pObj != null) for (Iterator<String> ks = pObj.keys(); ks.hasNext(); ) {
            String k = ks.next(), v = pObj.optString(k, "");
            if (k != null && !k.trim().isEmpty() && v != null && !v.trim().isEmpty()) prefixMap.put(k.trim().toLowerCase(Locale.ROOT), v.trim());
        }
        File encF = new File(packDir, meta.optString("encoder_file", "encoder_int8.onnx")),
                decF = new File(packDir, meta.optString("decoder_file", "decoder_int8.onnx")),
                tokF = new File(packDir, meta.optString("tokenizer_file", "tokenizer.json"));
        if (!encF.isFile() || !decF.isFile() || !tokF.isFile()) throw new IOException("Incomplete NMT pack files in " + packDir.getName());
        RamblerUnigramTokenizer tok = RamblerUnigramTokenizer.fromFile(tokF);
        int th = Math.max(1, intraOpThreads); long encPtr = 0L, decPtr = 0L;
        try {
            encPtr = RamblerOrtBridge.createSession(ctx, encF.getAbsolutePath(), th);
            decPtr = RamblerOrtBridge.createSession(ctx, decF.getAbsolutePath(), th);
            return new RamblerOnnxNmtEngine(encPtr, decPtr, tok, maxSrc, maxTgt, Collections.unmodifiableMap(prefixMap));
        } catch (Throwable err) {
            if (decPtr != 0L) RamblerOrtBridge.releaseSession(decPtr);
            if (encPtr != 0L) RamblerOrtBridge.releaseSession(encPtr);
            if (err instanceof IOException ioe) throw ioe;
            if (err instanceof RuntimeException re) throw re;
            throw new IOException("Failed opening NMT sessions: " + err.getMessage(), err);
        }
    }

    public synchronized String translate(String text, String targetLang) {
        if (encoderPtr == 0L || decoderPtr == 0L) throw new IllegalStateException("Offline NMT engine already closed.");
        if (text == null || text.trim().isEmpty()) return "";
        String prefix = (!langPrefixMap.isEmpty() && targetLang != null) ? langPrefixMap.get(targetLang.trim().toLowerCase(Locale.ROOT)) : null;
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (String seg : splitSegments(text, SEGMENT_CHAR_SOFT_LIMIT)) {
            String tr = translateSingleSegment(seg, prefix);
            if (!tr.isEmpty()) { if (out.length() > 0) out.append(' '); out.append(tr); }
        }
        return out.toString().trim();
    }

    private String translateSingleSegment(String seg, String prefix) {
        boolean hasPfx = prefix != null && !prefix.trim().isEmpty() && tokenizer.hasSpecialToken(prefix.trim());
        StringBuilder joined = new StringBuilder();
        for (int[] ch : chunkTokenIds(tokenizer.encode(seg, prefix), maxSourceLen, tokenizer.eosTokenId, hasPfx)) {
            String part = translateTokenChunk(ch);
            if (part != null && !part.trim().isEmpty()) { if (joined.length() > 0) joined.append(' '); joined.append(part.trim()); }
        }
        return joined.toString();
    }

    static List<int[]> chunkTokenIds(int[] rawIds, int maxTokens, int eosId, boolean hasPfx) {
        if (rawIds == null || rawIds.length == 0) return Collections.emptyList();
        int cap = Math.max(4, maxTokens); if (rawIds.length <= cap) return Collections.singletonList(rawIds);
        boolean inc = hasPfx && rawIds.length >= 2 && rawIds[0] != eosId;
        int pfxTok = inc ? rawIds[0] : -1, bodyStart = inc ? 1 : 0,
                bodyEnd = rawIds[rawIds.length - 1] == eosId ? rawIds.length - 1 : rawIds.length, perChunk = Math.max(1, cap - bodyStart - 1);
        if (bodyStart >= bodyEnd) return Collections.singletonList(inc ? new int[] {pfxTok, eosId} : new int[] {eosId});
        ArrayList<int[]> chunks = new ArrayList<>();
        for (int off = bodyStart; off < bodyEnd; off += perChunk) {
            int len = Math.min(perChunk, bodyEnd - off); int[] chunk = new int[bodyStart + len + 1];
            if (inc) chunk[0] = pfxTok;
            System.arraycopy(rawIds, off, chunk, bodyStart, len); chunk[bodyStart + len] = eosId; chunks.add(chunk);
        }
        return chunks;
    }

    private String translateTokenChunk(int[] chunkIds) {
        int sLen = chunkIds.length; if (sLen <= 0) return "";
        long[] srcIds = new long[sLen], srcMask = new long[sLen], seqShape = {1L, sLen};
        for (int i = 0; i < sLen; i++) { srcIds[i] = chunkIds[i]; srcMask[i] = 1L; }
        RamblerOrtBridge.RunResult enc = RamblerOrtBridge.run(encoderPtr, ENC_IN_NAMES, ENC_IN_TYPES, new Object[] {srcIds, srcMask}, new long[][] {seqShape, seqShape}, ENC_OUT_NAMES);
        float[] encH = enc.floatOutput(0); long[] encS = enc.shapes[0];
        if (encH == null || encS == null || encS.length < 3) throw new IllegalStateException("Unexpected encoder output shape.");
        int limit = Math.min(maxTargetLen, Math.max(24, sLen * 3 + 12)), decLen = 1;
        int[] hist = new int[limit + 1]; hist[0] = tokenizer.decoderStartTokenId;
        long[] hShape = {encS[0], encS[1], encS[2]}, mShape = {1L, sLen};
        for (int step = 0; step < limit; step++) {
            long[] curIds = new long[decLen]; for (int i = 0; i < decLen; i++) curIds[i] = hist[i];
            float[] logits = RamblerOrtBridge.run(decoderPtr, DEC_IN_NAMES, DEC_IN_TYPES, new Object[] {curIds, encH, srcMask}, new long[][] {{1L, decLen}, hShape, mShape}, DEC_OUT_NAMES).floatOutput(0);
            if (logits == null || logits.length == 0) break;
            int nxt = selectNextToken(logits, hist, decLen, tokenizer.eosTokenId, tokenizer.padTokenId);
            if (nxt < 0) break; hist[decLen++] = nxt; if (nxt == tokenizer.eosTokenId) break;
        }
        return tokenizer.decode(hist, decLen);
    }

    /** Greedy token selection masking {@code pad_token_id} and blocking repeating 3-grams. */
    static int selectNextToken(float[] logits, int[] hist, int hLen, int eosId, int padId) {
        if (logits == null || logits.length == 0) return -1;
        int n = logits.length;
        if (padId >= 0 && padId < n && padId != eosId) logits[padId] = -1e9f;
        if (hist != null && hLen >= 3) {
            int b1 = hist[hLen - 2], b2 = hist[hLen - 1];
            for (int j = 0; j <= hLen - 3; j++) if (hist[j] == b1 && hist[j + 1] == b2) {
                int blk = hist[j + 2]; if (blk >= 0 && blk < n && blk != eosId) logits[blk] = -1e9f;
            }
        }
        int best = 0; float bestV = logits[0];
        for (int i = 1; i < n; i++) if (logits[i] > bestV) { bestV = logits[i]; best = i; }
        return best;
    }

    static List<String> splitSegments(String raw, int limit) {
        String tr = raw == null ? "" : raw.trim();
        if (tr.isEmpty()) return Collections.emptyList();
        if (tr.length() <= limit) return Collections.singletonList(tr);
        ArrayList<String> sents = new ArrayList<>(), batched = new ArrayList<>();
        StringBuilder cur = new StringBuilder(), batch = new StringBuilder();
        for (int i = 0; i < tr.length(); i++) {
            char c = tr.charAt(i); cur.append(c);
            if (c == '.' || c == '!' || c == '?' || c == '\u0964' || c == '\n') {
                String s = cur.toString().trim(); if (!s.isEmpty()) sents.add(s); cur.setLength(0);
            }
        }
        String tail = cur.toString().trim(); if (!tail.isEmpty()) sents.add(tail);
        for (String s : sents) {
            if (s.length() > limit) {
                if (batch.length() > 0) { batched.add(batch.toString()); batch.setLength(0); }
                splitOversizedSentence(s, limit, batched); continue;
            }
            if (batch.length() > 0 && batch.length() + 1 + s.length() > limit) { batched.add(batch.toString()); batch.setLength(0); }
            if (batch.length() > 0) batch.append(' ');
            batch.append(s);
        }
        if (batch.length() > 0) batched.add(batch.toString());
        return batched;
    }

    private static void splitOversizedSentence(String sent, int limit, List<String> out) {
        for (int start = 0, n = sent.length(); start < n; ) {
            while (start < n && Character.isWhitespace(sent.charAt(start))) start++;
            if (start >= n) break;
            int end = Math.min(n, start + limit);
            if (end < n && !Character.isWhitespace(sent.charAt(end))) for (int k = end - 1; k > start; k--) if (Character.isWhitespace(sent.charAt(k))) { end = k; break; }
            String p = sent.substring(start, end).trim(); if (!p.isEmpty()) out.add(p); start = end;
        }
    }

    @Override public synchronized void close() {
        if (decoderPtr != 0L) { RamblerOrtBridge.releaseSession(decoderPtr); decoderPtr = 0L; }
        if (encoderPtr != 0L) { RamblerOrtBridge.releaseSession(encoderPtr); encoderPtr = 0L; }
    }
}
