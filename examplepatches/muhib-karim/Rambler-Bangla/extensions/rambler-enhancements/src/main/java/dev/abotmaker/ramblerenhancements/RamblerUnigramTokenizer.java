/*
 * Pure-Java SentencePiece Unigram Viterbi tokenizer for offline MarianMT INT8 ONNX models.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Self-contained pure-Java SentencePiece Unigram tokenizer compatible with HuggingFace
 * {@code MarianTokenizer} ({@code source.spm} + {@code vocab.json} exported into
 * {@code tokenizer.json}). Avoids native libsentencepiece bloat in the APK.
 */
public final class RamblerUnigramTokenizer {
    private static final double UNK_STEP_PENALTY = -20.0;
    private static final double NEG_INF = -1e30;
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");
    private static final Pattern LEADING_LANG_PREFIX = Pattern.compile("^\\s*(>>[A-Za-z0-9_]+<<)\\s*");

    private static final class TrieNode {
        char[] keys = new char[0];
        TrieNode[] children = new TrieNode[0];
        boolean hasPiece;
        double score;
        int tokenId;

        TrieNode getChild(char ch) {
            int n = keys.length;
            if (n <= 4) {
                for (int i = 0; i < n; i++) {
                    if (keys[i] == ch) return children[i];
                }
                return null;
            }
            int idx = Arrays.binarySearch(keys, ch);
            return idx >= 0 ? children[idx] : null;
        }

        TrieNode getOrCreateChild(char ch) {
            TrieNode existing = getChild(ch);
            if (existing != null) return existing;
            int n = keys.length;
            int pos = Arrays.binarySearch(keys, ch);
            int insertAt = pos >= 0 ? pos : (-pos - 1);
            char[] nextKeys = new char[n + 1];
            TrieNode[] nextKids = new TrieNode[n + 1];
            System.arraycopy(keys, 0, nextKeys, 0, insertAt);
            System.arraycopy(children, 0, nextKids, 0, insertAt);
            nextKeys[insertAt] = ch;
            TrieNode created = new TrieNode();
            nextKids[insertAt] = created;
            if (insertAt < n) {
                System.arraycopy(keys, insertAt, nextKeys, insertAt + 1, n - insertAt);
                System.arraycopy(children, insertAt, nextKids, insertAt + 1, n - insertAt);
            }
            keys = nextKeys;
            children = nextKids;
            return created;
        }
    }

    public final int eosTokenId;
    public final int padTokenId;
    public final int unkTokenId;
    public final int decoderStartTokenId;
    public final boolean nfkcNormalize;
    private final Map<String, Integer> specialTokens;
    private final String[] tgtVocab;
    private final TrieNode root;

    private RamblerUnigramTokenizer(
            int eosTokenId,
            int padTokenId,
            int unkTokenId,
            int decoderStartTokenId,
            boolean nfkcNormalize,
            Map<String, Integer> specialTokens,
            String[] tgtVocab,
            TrieNode root) {
        this.eosTokenId = eosTokenId;
        this.padTokenId = padTokenId;
        this.unkTokenId = unkTokenId;
        this.decoderStartTokenId = decoderStartTokenId;
        this.nfkcNormalize = nfkcNormalize;
        this.specialTokens = specialTokens;
        this.tgtVocab = tgtVocab;
        this.root = root;
    }

    public static RamblerUnigramTokenizer fromFile(File tokenizerJsonFile) throws IOException {
        if (tokenizerJsonFile == null || !tokenizerJsonFile.isFile()) {
            throw new IOException("Missing NMT tokenizer.json: " + tokenizerJsonFile);
        }
        String raw = readUtf8File(tokenizerJsonFile);
        try {
            return fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            throw new IOException("Invalid tokenizer.json format: " + e.getMessage(), e);
        }
    }

    public static RamblerUnigramTokenizer fromJson(JSONObject obj) throws JSONException {
        if (obj == null) throw new JSONException("Null tokenizer JSON");
        int eosId = obj.getInt("eos_token_id");
        int padId = obj.getInt("pad_token_id");
        int unkId = obj.getInt("unk_token_id");
        int decStartId = obj.optInt("decoder_start_token_id", padId);
        boolean nfkc = obj.optBoolean("nfkc_normalize", true);

        Map<String, Integer> specials = new HashMap<>();
        JSONObject spObj = obj.optJSONObject("special_tokens");
        if (spObj != null) {
            Iterator<String> keys = spObj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                specials.put(k, spObj.getInt(k));
            }
        }

        JSONArray tgtArr = obj.getJSONArray("tgt_vocab");
        String[] tgt = new String[tgtArr.length()];
        for (int i = 0; i < tgtArr.length(); i++) {
            String s = tgtArr.optString(i, "");
            tgt[i] = s == null ? "" : s;
        }

        TrieNode root = new TrieNode();
        JSONArray piecesArr = obj.getJSONArray("src_pieces");
        for (int i = 0; i < piecesArr.length(); i++) {
            JSONArray row = piecesArr.getJSONArray(i);
            String piece = row.optString(0, "");
            double score = row.isNull(1) ? UNK_STEP_PENALTY : row.optDouble(1, UNK_STEP_PENALTY);
            int tid = row.getInt(2);
            if (piece == null || piece.isEmpty() || isControlPiece(piece) || tid == unkId) continue;
            TrieNode cur = root;
            for (int c = 0; c < piece.length(); c++) {
                cur = cur.getOrCreateChild(piece.charAt(c));
            }
            if (!cur.hasPiece || score > cur.score) {
                cur.hasPiece = true;
                cur.score = score;
                cur.tokenId = tid;
            }
        }

        return new RamblerUnigramTokenizer(
                eosId, padId, unkId, decStartId, nfkc,
                Collections.unmodifiableMap(specials), tgt, root);
    }

    public int[] encode(String text, String prefixToken) {
        String s = text == null ? "" : text;
        int prefixId = -1;
        if (prefixToken == null || prefixToken.trim().isEmpty()) {
            Matcher m = LEADING_LANG_PREFIX.matcher(s);
            if (m.find()) {
                Integer found = specialTokens.get(m.group(1));
                if (found != null) {
                    prefixId = found;
                    s = s.substring(m.end());
                }
            }
        } else {
            Integer found = specialTokens.get(prefixToken.trim());
            if (found != null) {
                prefixId = found;
            }
            Matcher m = LEADING_LANG_PREFIX.matcher(s);
            if (m.find()) {
                s = s.substring(m.end());
            }
        }

        if (nfkcNormalize) {
            s = Normalizer.normalize(s, Normalizer.Form.NFKC);
        }
        s = WHITESPACE_RUN.matcher(s).replaceAll(" ").trim();
        if (s.isEmpty()) {
            if (prefixId >= 0) {
                return new int[] {prefixId, eosTokenId};
            }
            return new int[] {eosTokenId};
        }

        String norm = "\u2581" + s.replace(' ', '\u2581');
        int n = norm.length();
        double[] best = new double[n + 1];
        int[] prev = new int[n + 1];
        int[] tokAt = new int[n + 1];
        Arrays.fill(best, NEG_INF);
        Arrays.fill(prev, -1);
        Arrays.fill(tokAt, unkTokenId);
        best[0] = 0.0;

        for (int i = 0; i < n; i++) {
            double bi = best[i];
            if (bi <= NEG_INF * 0.5) continue;

            TrieNode node = root;
            for (int j = i; j < n; j++) {
                node = node.getChild(norm.charAt(j));
                if (node == null) break;
                if (node.hasPiece) {
                    double cand = bi + node.score;
                    if (cand > best[j + 1]) {
                        best[j + 1] = cand;
                        prev[j + 1] = i;
                        tokAt[j + 1] = node.tokenId;
                    }
                }
            }

            int step = Character.charCount(norm.codePointAt(i));
            int nextIdx = Math.min(n, i + step);
            double candUnk = bi + UNK_STEP_PENALTY;
            if (candUnk > best[nextIdx]) {
                best[nextIdx] = candUnk;
                prev[nextIdx] = i;
                tokAt[nextIdx] = unkTokenId;
            }
        }

        int[] rev = new int[n];
        int count = 0;
        int lastEmitted = Integer.MIN_VALUE;
        for (int pos = n; pos > 0; pos = prev[pos]) {
            if (prev[pos] < 0) break;
            int tid = tokAt[pos];
            if (tid == unkTokenId && lastEmitted == unkTokenId) {
                continue;
            }
            rev[count++] = tid;
            lastEmitted = tid;
        }

        int extraPrefix = prefixId >= 0 ? 1 : 0;
        int[] out = new int[extraPrefix + count + 1];
        if (prefixId >= 0) {
            out[0] = prefixId;
        }
        for (int i = 0; i < count; i++) {
            out[extraPrefix + i] = rev[count - 1 - i];
        }
        out[out.length - 1] = eosTokenId;
        return out;
    }

    public String decode(int[] ids, int length) {
        if (ids == null || length <= 0) return "";
        int lim = Math.min(ids.length, length);
        StringBuilder sb = new StringBuilder(lim * 4);
        for (int i = 0; i < lim; i++) {
            int tid = ids[i];
            if (tid == eosTokenId || tid == padTokenId || tid == decoderStartTokenId || tid == unkTokenId) {
                continue;
            }
            if (tid >= 0 && tid < tgtVocab.length) {
                String piece = tgtVocab[tid];
                if (piece == null || piece.isEmpty() || isControlPiece(piece)) continue;
                if (piece.startsWith(">>") && piece.endsWith("<<")) continue;
                sb.append(piece);
            }
        }
        String joined = sb.toString().replace('\u2581', ' ').trim();
        if (joined.isEmpty()) return "";
        String normalized = Normalizer.normalize(joined, Normalizer.Form.NFC);
        return normalized
                .replace("\u09A1\u09BC", "\u09DC")
                .replace("\u09A2\u09BC", "\u09DD")
                .replace("\u09AF\u09BC", "\u09DF");
    }

    private static boolean isControlPiece(String piece) {
        return "<unk>".equals(piece) || "</s>".equals(piece) || "<s>".equals(piece) || "<pad>".equals(piece);
    }

    public boolean hasSpecialToken(String token) {
        return token != null && specialTokens.containsKey(token);
    }

    private static String readUtf8File(File file) throws IOException {
        try (FileInputStream in = new FileInputStream(file)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream((int) Math.min(file.length(), 8_388_608L));
            byte[] buf = new byte[16 * 1024];
            int r;
            while ((r = in.read(buf)) != -1) {
                baos.write(buf, 0, r);
            }
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
