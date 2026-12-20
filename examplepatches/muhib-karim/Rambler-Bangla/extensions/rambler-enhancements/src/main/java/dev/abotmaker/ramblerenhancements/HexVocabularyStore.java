/*
 * Anomaly Hex .hexwords vocabulary & replacement store (SAF v1/v2 import/export + undo).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

/** Direct-Boot-safe vocabulary and find/replace store compatible with {@code .hexwords} JSON v1/v2. */
public final class HexVocabularyStore {
    public static final int SCHEMA_VERSION = 2, MAX_WORDS = 500, MAX_REPLACEMENTS = 250;
    public static final String EXPORT_FILE_NAME = "rambler-hex-vocab.hexwords";
    private static final String PREF_WORDS = "hex_vocab_words_json",
            PREF_REPS = "hex_vocab_replacements_json", PREF_UNDO = "hex_vocab_undo_snapshot_json";

    public static final class WordReplacement {
        public final String from, to;
        public WordReplacement(String from, String to) {
            this.from = from == null ? "" : from.trim(); this.to = to == null ? "" : to.trim();
        }
    }

    public static final class VocabSnapshot {
        public final List<String> words; public final List<WordReplacement> replacements;
        public VocabSnapshot(List<String> words, List<WordReplacement> replacements) {
            this.words = words == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(words));
            this.replacements = replacements == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(replacements));
        }
        public static VocabSnapshot empty() { return new VocabSnapshot(Collections.emptyList(), Collections.emptyList()); }
    }

    public static final class ImportSummary {
        public final boolean ok; public final int wordsAdded, replacementsAdded; public final String message;
        ImportSummary(boolean ok, int wordsAdded, int replacementsAdded, String message) {
            this.ok = ok; this.wordsAdded = wordsAdded; this.replacementsAdded = replacementsAdded; this.message = message;
        }
    }

    private HexVocabularyStore() {}

    public static VocabSnapshot snapshot(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p == null ? VocabSnapshot.empty()
                : new VocabSnapshot(decodeWords(p.getString(PREF_WORDS, "[]")), decodeReplacements(p.getString(PREF_REPS, "[]")));
    }

    public static boolean addWord(Context ctx, String word) {
        String clean = word == null ? "" : word.trim();
        if (clean.isEmpty() || clean.length() > 80) return false;
        VocabSnapshot cur = snapshot(ctx);
        LinkedHashSet<String> set = new LinkedHashSet<>(cur.words);
        if (set.size() >= MAX_WORDS && !set.contains(clean)) return false;
        set.add(clean);
        return save(ctx, new ArrayList<>(set), cur.replacements);
    }

    public static boolean removeWord(Context ctx, String word) {
        if (word == null) return false;
        VocabSnapshot cur = snapshot(ctx);
        ArrayList<String> next = new ArrayList<>(cur.words);
        return next.remove(word) && save(ctx, next, cur.replacements);
    }

    public static boolean upsertReplacement(Context ctx, String from, String to) {
        String f = from == null ? "" : from.trim(), t = to == null ? "" : to.trim();
        if (f.isEmpty() || t.isEmpty() || f.length() > 80 || t.length() > 160) return false;
        VocabSnapshot cur = snapshot(ctx);
        LinkedHashMap<String, WordReplacement> map = indexReplacements(cur.replacements);
        String key = f.toLowerCase(Locale.ROOT);
        if (!map.containsKey(key) && map.size() >= MAX_REPLACEMENTS) return false;
        map.put(key, new WordReplacement(f, t));
        return save(ctx, cur.words, new ArrayList<>(map.values()));
    }

    public static boolean removeReplacement(Context ctx, String from) {
        if (from == null) return false;
        String target = from.trim();
        VocabSnapshot cur = snapshot(ctx);
        ArrayList<WordReplacement> next = new ArrayList<>();
        boolean removed = false;
        for (WordReplacement r : cur.replacements) { if (r.from.equalsIgnoreCase(target)) removed = true; else next.add(r); }
        return removed && save(ctx, cur.words, next);
    }

    public static String exportHexWordsJson(VocabSnapshot snap) {
        VocabSnapshot s = snap != null ? snap : VocabSnapshot.empty();
        try {
            return new JSONObject().put("version", SCHEMA_VERSION).put("words", encodeWords(s.words))
                    .put("replacements", encodeReplacements(s.replacements)).toString(2);
        } catch (JSONException e) { return "{\"version\":2,\"words\":[],\"replacements\":[]}"; }
    }

    public static VocabSnapshot parseHexWordsJson(String raw) throws JSONException {
        String trimmed = raw == null ? "" : raw.trim();
        if (trimmed.isEmpty()) return VocabSnapshot.empty();
        if (trimmed.startsWith("[")) return new VocabSnapshot(decodeWords(trimmed), Collections.emptyList());
        JSONObject obj = new JSONObject(trimmed);
        JSONArray w = obj.optJSONArray("words"), r = obj.optJSONArray("replacements");
        return new VocabSnapshot(decodeWords(w != null ? w.toString() : "[]"), decodeReplacements(r != null ? r.toString() : "[]"));
    }

    public static ImportSummary importHexWordsJson(Context ctx, String rawJson) {
        try {
            VocabSnapshot incoming = parseHexWordsJson(rawJson);
            if (incoming.words.isEmpty() && incoming.replacements.isEmpty()) return new ImportSummary(false, 0, 0, "No words or replacements found in .hexwords file.");
            VocabSnapshot prev = snapshot(ctx);
            LinkedHashSet<String> mergedWords = new LinkedHashSet<>(prev.words);
            int addedWords = 0, addedReps = 0;
            for (String w : incoming.words) { if (mergedWords.size() >= MAX_WORDS) break; if (mergedWords.add(w)) addedWords++; }
            LinkedHashMap<String, WordReplacement> mergedReps = indexReplacements(prev.replacements);
            for (WordReplacement r : incoming.replacements) {
                String k = r.from.toLowerCase(Locale.ROOT);
                if (!mergedReps.containsKey(k)) { if (mergedReps.size() >= MAX_REPLACEMENTS) break; addedReps++; }
                mergedReps.put(k, r);
            }
            SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
            if (p == null) return new ImportSummary(false, 0, 0, "Storage unavailable.");
            if (!saveInternal(p, new ArrayList<>(mergedWords), new ArrayList<>(mergedReps.values()), exportHexWordsJson(prev))) {
                return new ImportSummary(false, 0, 0, "Failed to save imported vocabulary.");
            }
            return new ImportSummary(true, addedWords, addedReps, "Imported +" + addedWords + " words and +" + addedReps + " replacements.");
        } catch (Throwable err) { return new ImportSummary(false, 0, 0, "Invalid .hexwords file: " + err.getMessage()); }
    }

    public static boolean canUndoLastImport(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        String snap = p == null ? null : p.getString(PREF_UNDO, "");
        return snap != null && !snap.isEmpty();
    }

    public static boolean undoLastImport(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        String snap = p == null ? null : p.getString(PREF_UNDO, "");
        if (snap == null || snap.isEmpty()) return false;
        try { VocabSnapshot prev = parseHexWordsJson(snap); return saveInternal(p, prev.words, prev.replacements, ""); }
        catch (Throwable err) { return false; }
    }

    private static LinkedHashMap<String, WordReplacement> indexReplacements(List<WordReplacement> list) {
        LinkedHashMap<String, WordReplacement> map = new LinkedHashMap<>();
        for (WordReplacement r : list) map.put(r.from.toLowerCase(Locale.ROOT), r);
        return map;
    }

    private static JSONArray encodeWords(List<String> words) { JSONArray arr = new JSONArray(); for (String w : words) arr.put(w); return arr; }

    private static JSONArray encodeReplacements(List<WordReplacement> reps) {
        JSONArray arr = new JSONArray();
        for (WordReplacement r : reps) try { arr.put(new JSONObject().put("from", r.from).put("to", r.to)); } catch (JSONException ignored) {}
        return arr;
    }

    private static boolean save(Context ctx, List<String> words, List<WordReplacement> reps) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p != null && saveInternal(p, words, reps, null);
    }

    private static boolean saveInternal(SharedPreferences p, List<String> words, List<WordReplacement> reps, String nextUndoOrNull) {
        SharedPreferences.Editor ed = p.edit().putString(PREF_WORDS, encodeWords(words).toString()).putString(PREF_REPS, encodeReplacements(reps).toString());
        if (nextUndoOrNull != null) ed.putString(PREF_UNDO, nextUndoOrNull);
        return ed.commit();
    }

    private static List<String> decodeWords(String json) {
        ArrayList<String> out = new ArrayList<>();
        if (json == null || json.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            LinkedHashSet<String> seen = new LinkedHashSet<>();
            for (int i = 0; i < arr.length() && seen.size() < MAX_WORDS; i++) {
                String w = arr.optString(i, "").trim();
                if (!w.isEmpty() && w.length() <= 80 && seen.add(w)) out.add(w);
            }
        } catch (JSONException ignored) {}
        return out;
    }

    private static List<WordReplacement> decodeReplacements(String json) {
        ArrayList<WordReplacement> out = new ArrayList<>();
        if (json == null || json.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json);
            LinkedHashSet<String> seen = new LinkedHashSet<>();
            for (int i = 0; i < arr.length() && seen.size() < MAX_REPLACEMENTS; i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String f = obj.optString("from", "").trim(), t = obj.optString("to", "").trim();
                if (!f.isEmpty() && !t.isEmpty() && seen.add(f.toLowerCase(Locale.ROOT))) out.add(new WordReplacement(f, t));
            }
        } catch (JSONException ignored) {}
        return out;
    }
}
