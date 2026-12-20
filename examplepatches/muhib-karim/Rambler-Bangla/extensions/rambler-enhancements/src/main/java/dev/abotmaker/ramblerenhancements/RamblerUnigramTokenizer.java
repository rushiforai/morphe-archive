/*
 * Pure-Java SentencePiece Unigram Viterbi tokenizer for offline MarianMT INT8 ONNX models.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import org.json.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.*;

/** Pure-Java SentencePiece Unigram tokenizer compatible with HuggingFace {@code MarianTokenizer}. */
public final class RamblerUnigramTokenizer {
    private static final double UNK_STEP_PENALTY = -20.0, NEG_INF = -1e30;
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+"),
            LEADING_LANG_PREFIX = Pattern.compile("^\\s*(>>[A-Za-z0-9_]+<<)\\s*");

    private static final class TrieNode {
        char[] keys = new char[0]; TrieNode[] children = new TrieNode[0]; boolean hasPiece; double score; int tokenId;
        TrieNode getChild(char ch) {
            if (keys.length <= 4) { for (int i = 0; i < keys.length; i++) if (keys[i] == ch) return children[i]; return null; }
            int idx = Arrays.binarySearch(keys, ch); return idx >= 0 ? children[idx] : null;
        }
        TrieNode getOrCreateChild(char ch) {
            TrieNode ex = getChild(ch); if (ex != null) return ex;
            int n = keys.length, pos = Arrays.binarySearch(keys, ch), ins = pos >= 0 ? pos : (-pos - 1);
            char[] nk = new char[n + 1]; TrieNode[] nc = new TrieNode[n + 1];
            System.arraycopy(keys, 0, nk, 0, ins); System.arraycopy(children, 0, nc, 0, ins);
            nk[ins] = ch; TrieNode created = nc[ins] = new TrieNode();
            if (ins < n) { System.arraycopy(keys, ins, nk, ins + 1, n - ins); System.arraycopy(children, ins, nc, ins + 1, n - ins); }
            keys = nk; children = nc; return created;
        }
    }

    public final int eosTokenId, padTokenId, unkTokenId, decoderStartTokenId;
    public final boolean nfkcNormalize;
    private final Map<String, Integer> specialTokens;
    private final String[] tgtVocab;
    private final TrieNode root;

    private RamblerUnigramTokenizer(int eos, int pad, int unk, int decStart, boolean nfkc, Map<String, Integer> sp, String[] tgt, TrieNode r) {
        eosTokenId = eos; padTokenId = pad; unkTokenId = unk; decoderStartTokenId = decStart;
        nfkcNormalize = nfkc; specialTokens = sp; tgtVocab = tgt; root = r;
    }

    public static RamblerUnigramTokenizer fromFile(File file) throws IOException {
        if (file == null || !file.isFile()) throw new IOException("Missing NMT tokenizer.json: " + file);
        String raw = RamblerIo.readUtf8(file, 32 * 1024 * 1024);
        try { return fromJson(new JSONObject(raw == null ? "" : raw)); }
        catch (JSONException e) { throw new IOException("Invalid tokenizer.json format: " + e.getMessage(), e); }
    }

    public static RamblerUnigramTokenizer fromJson(JSONObject obj) throws JSONException {
        if (obj == null) throw new JSONException("Null tokenizer JSON");
        int eosId = obj.getInt("eos_token_id"), padId = obj.getInt("pad_token_id"),
                unkId = obj.getInt("unk_token_id"), decId = obj.optInt("decoder_start_token_id", padId);
        boolean nfkc = obj.optBoolean("nfkc_normalize", true);
        Map<String, Integer> sp = new HashMap<>(); JSONObject spObj = obj.optJSONObject("special_tokens");
        if (spObj != null) for (Iterator<String> ks = spObj.keys(); ks.hasNext(); ) { String k = ks.next(); sp.put(k, spObj.getInt(k)); }
        JSONArray tgtArr = obj.getJSONArray("tgt_vocab"); String[] tgt = new String[tgtArr.length()];
        for (int i = 0; i < tgt.length; i++) { String s = tgtArr.optString(i, ""); tgt[i] = s == null ? "" : s; }
        TrieNode root = new TrieNode(); JSONArray pArr = obj.getJSONArray("src_pieces");
        for (int i = 0; i < pArr.length(); i++) {
            JSONArray row = pArr.getJSONArray(i); String pc = row.optString(0, "");
            double sc = row.isNull(1) ? UNK_STEP_PENALTY : row.optDouble(1, UNK_STEP_PENALTY); int tid = row.getInt(2);
            if (pc == null || pc.isEmpty() || isControlPiece(pc) || tid == unkId) continue;
            TrieNode cur = root; for (int c = 0; c < pc.length(); c++) cur = cur.getOrCreateChild(pc.charAt(c));
            if (!cur.hasPiece || sc > cur.score) { cur.hasPiece = true; cur.score = sc; cur.tokenId = tid; }
        }
        return new RamblerUnigramTokenizer(eosId, padId, unkId, decId, nfkc, Collections.unmodifiableMap(sp), tgt, root);
    }

    public int[] encode(String text, String prefixToken) {
        String s = text == null ? "" : text; int pfxId = -1; Matcher m = LEADING_LANG_PREFIX.matcher(s);
        if (prefixToken == null || prefixToken.trim().isEmpty()) {
            if (m.find()) { Integer f = specialTokens.get(m.group(1)); if (f != null) { pfxId = f; s = s.substring(m.end()); } }
        } else {
            Integer f = specialTokens.get(prefixToken.trim()); if (f != null) pfxId = f;
            if (m.find()) s = s.substring(m.end());
        }
        if (nfkcNormalize) s = Normalizer.normalize(s, Normalizer.Form.NFKC);
        s = WHITESPACE_RUN.matcher(s).replaceAll(" ").trim();
        if (s.isEmpty()) return pfxId >= 0 ? new int[] {pfxId, eosTokenId} : new int[] {eosTokenId};
        String norm = "\u2581" + s.replace(' ', '\u2581'); int n = norm.length();
        double[] best = new double[n + 1]; int[] prev = new int[n + 1], tokAt = new int[n + 1];
        Arrays.fill(best, NEG_INF); Arrays.fill(prev, -1); Arrays.fill(tokAt, unkTokenId); best[0] = 0.0;
        for (int i = 0; i < n; i++) {
            double bi = best[i]; if (bi <= NEG_INF * 0.5) continue;
            TrieNode node = root;
            for (int j = i; j < n; j++) {
                node = node.getChild(norm.charAt(j)); if (node == null) break;
                if (node.hasPiece && bi + node.score > best[j + 1]) { best[j + 1] = bi + node.score; prev[j + 1] = i; tokAt[j + 1] = node.tokenId; }
            }
            int nextIdx = Math.min(n, i + Character.charCount(norm.codePointAt(i)));
            if (bi + UNK_STEP_PENALTY > best[nextIdx]) { best[nextIdx] = bi + UNK_STEP_PENALTY; prev[nextIdx] = i; tokAt[nextIdx] = unkTokenId; }
        }
        int[] rev = new int[n]; int count = 0, lastEm = Integer.MIN_VALUE;
        for (int pos = n; pos > 0 && prev[pos] >= 0; pos = prev[pos]) {
            int tid = tokAt[pos]; if (tid == unkTokenId && lastEm == unkTokenId) continue;
            rev[count++] = tid; lastEm = tid;
        }
        int extra = pfxId >= 0 ? 1 : 0; int[] out = new int[extra + count + 1];
        if (pfxId >= 0) out[0] = pfxId;
        for (int i = 0; i < count; i++) out[extra + i] = rev[count - 1 - i];
        out[out.length - 1] = eosTokenId;
        return out;
    }

    public String decode(int[] ids, int len) {
        if (ids == null || len <= 0) return "";
        int lim = Math.min(ids.length, len); StringBuilder sb = new StringBuilder(lim * 4);
        for (int i = 0; i < lim; i++) {
            int tid = ids[i];
            if (tid == eosTokenId || tid == padTokenId || tid == decoderStartTokenId || tid == unkTokenId) continue;
            if (tid >= 0 && tid < tgtVocab.length) {
                String p = tgtVocab[tid]; if (p == null || p.isEmpty() || isControlPiece(p) || (p.startsWith(">>") && p.endsWith("<<"))) continue;
                sb.append(p);
            }
        }
        String joined = sb.toString().replace('\u2581', ' ').trim();
        return joined.isEmpty() ? "" : Normalizer.normalize(joined, Normalizer.Form.NFC)
                .replace("\u09A1\u09BC", "\u09DC").replace("\u09A2\u09BC", "\u09DD").replace("\u09AF\u09BC", "\u09DF");
    }

    private static boolean isControlPiece(String p) { return "<unk>".equals(p) || "</s>".equals(p) || "<s>".equals(p) || "<pad>".equals(p); }
    public boolean hasSpecialToken(String tok) { return tok != null && specialTokens.containsKey(tok); }
}
