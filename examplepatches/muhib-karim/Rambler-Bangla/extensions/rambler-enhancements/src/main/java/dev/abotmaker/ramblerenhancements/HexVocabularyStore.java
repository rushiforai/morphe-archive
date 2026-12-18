/*
 * Anomaly Hex .hexwords vocabulary & replacement store (SAF v1/v2 import/export + undo).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Direct-Boot-safe vocabulary and find/replace store compatible with Anomaly Hex {@code .hexwords}
 * JSON v1/v2 exports, including single-step import Undo.
 */
public final class HexVocabularyStore {
    public static final int SCHEMA_VERSION = 2;
    public static final int MAX_WORDS = 500;
    public static final int MAX_REPLACEMENTS = 250;
    public static final String EXPORT_FILE_NAME = "rambler-hex-vocab.hexwords";

    private static final String PREF_KEY_WORDS_JSON = "hex_vocab_words_json";
    private static final String PREF_KEY_REPLACEMENTS_JSON = "hex_vocab_replacements_json";
    private static final String PREF_KEY_UNDO_SNAPSHOT_JSON = "hex_vocab_undo_snapshot_json";

    public static final class WordReplacement {
        public final String from;
        public final String to;

        public WordReplacement(String from, String to) {
            this.from = from == null ? "" : from.trim();
            this.to = to == null ? "" : to.trim();
        }
    }

    public static final class VocabSnapshot {
        public final List<String> words;
        public final List<WordReplacement> replacements;

        public VocabSnapshot(List<String> words, List<WordReplacement> replacements) {
            this.words = words == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(words));
            this.replacements = replacements == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(replacements));
        }

        public static VocabSnapshot empty() {
            return new VocabSnapshot(Collections.emptyList(), Collections.emptyList());
        }
    }

    public static final class ImportSummary {
        public final boolean ok;
        public final int wordsAdded;
        public final int replacementsAdded;
        public final String message;

        ImportSummary(boolean ok, int wordsAdded, int replacementsAdded, String message) {
            this.ok = ok;
            this.wordsAdded = wordsAdded;
            this.replacementsAdded = replacementsAdded;
            this.message = message;
        }
    }

    private HexVocabularyStore() {}

    public static VocabSnapshot snapshot(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return VocabSnapshot.empty();
        return new VocabSnapshot(
                decodeWords(p.getString(PREF_KEY_WORDS_JSON, "[]")),
                decodeReplacements(p.getString(PREF_KEY_REPLACEMENTS_JSON, "[]")));
    }

    public static boolean addWord(Context ctx, String word) {
        if (word == null) return false;
        String clean = word.trim();
        if (clean.isEmpty() || clean.length() > 80) return false;
        VocabSnapshot cur = snapshot(ctx);
        LinkedHashSet<String> set = new LinkedHashSet<>(cur.words);
        if (set.size() >= MAX_WORDS && !set.contains(clean)) return false;
        set.add(clean);
        return save(ctx, new ArrayList<>(set), cur.replacements, false);
    }

    public static boolean removeWord(Context ctx, String word) {
        if (word == null) return false;
        VocabSnapshot cur = snapshot(ctx);
        ArrayList<String> next = new ArrayList<>(cur.words);
        if (!next.remove(word)) return false;
        return save(ctx, next, cur.replacements, false);
    }

    public static boolean upsertReplacement(Context ctx, String from, String to) {
        String f = from == null ? "" : from.trim();
        String t = to == null ? "" : to.trim();
        if (f.isEmpty() || t.isEmpty() || f.length() > 80 || t.length() > 160) return false;
        VocabSnapshot cur = snapshot(ctx);
        LinkedHashMap<String, WordReplacement> map = new LinkedHashMap<>();
        for (WordReplacement r : cur.replacements) {
            map.put(r.from.toLowerCase(Locale.ROOT), r);
        }
        String key = f.toLowerCase(Locale.ROOT);
        if (!map.containsKey(key) && map.size() >= MAX_REPLACEMENTS) return false;
        map.put(key, new WordReplacement(f, t));
        return save(ctx, cur.words, new ArrayList<>(map.values()), false);
    }

    public static boolean removeReplacement(Context ctx, String from) {
        if (from == null) return false;
        VocabSnapshot cur = snapshot(ctx);
        ArrayList<WordReplacement> next = new ArrayList<>();
        boolean removed = false;
        for (WordReplacement r : cur.replacements) {
            if (r.from.equalsIgnoreCase(from.trim())) {
                removed = true;
            } else {
                next.add(r);
            }
        }
        return removed && save(ctx, cur.words, next, false);
    }

    public static String exportHexWordsJson(VocabSnapshot snap) {
        VocabSnapshot s = snap != null ? snap : VocabSnapshot.empty();
        try {
            JSONObject root = new JSONObject();
            root.put("version", SCHEMA_VERSION);
            JSONArray words = new JSONArray();
            for (String w : s.words) words.put(w);
            root.put("words", words);
            JSONArray reps = new JSONArray();
            for (WordReplacement r : s.replacements) {
                JSONObject obj = new JSONObject();
                obj.put("from", r.from);
                obj.put("to", r.to);
                reps.put(obj);
            }
            root.put("replacements", reps);
            return root.toString(2);
        } catch (JSONException e) {
            return "{\"version\":2,\"words\":[],\"replacements\":[]}";
        }
    }

    public static VocabSnapshot parseHexWordsJson(String raw) throws JSONException {
        if (raw == null || raw.trim().isEmpty()) {
            return VocabSnapshot.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("[")) {
            // Hex v1 bare word array support
            return new VocabSnapshot(decodeWords(trimmed), Collections.emptyList());
        }
        JSONObject obj = new JSONObject(trimmed);
        JSONArray wordsArr = obj.optJSONArray("words");
        JSONArray repsArr = obj.optJSONArray("replacements");
        List<String> words = decodeWords(wordsArr != null ? wordsArr.toString() : "[]");
        List<WordReplacement> reps = decodeReplacements(repsArr != null ? repsArr.toString() : "[]");
        return new VocabSnapshot(words, reps);
    }

    public static ImportSummary importHexWordsJson(Context ctx, String rawJson) {
        try {
            VocabSnapshot incoming = parseHexWordsJson(rawJson);
            if (incoming.words.isEmpty() && incoming.replacements.isEmpty()) {
                return new ImportSummary(false, 0, 0, "No words or replacements found in .hexwords file.");
            }
            VocabSnapshot prev = snapshot(ctx);
            String undoSnapshot = exportHexWordsJson(prev);

            LinkedHashSet<String> mergedWords = new LinkedHashSet<>(prev.words);
            int addedWords = 0;
            for (String w : incoming.words) {
                if (mergedWords.size() >= MAX_WORDS) break;
                if (mergedWords.add(w)) addedWords++;
            }

            LinkedHashMap<String, WordReplacement> mergedReps = new LinkedHashMap<>();
            for (WordReplacement r : prev.replacements) {
                mergedReps.put(r.from.toLowerCase(Locale.ROOT), r);
            }
            int addedReps = 0;
            for (WordReplacement r : incoming.replacements) {
                String k = r.from.toLowerCase(Locale.ROOT);
                if (!mergedReps.containsKey(k)) {
                    if (mergedReps.size() >= MAX_REPLACEMENTS) break;
                    addedReps++;
                }
                mergedReps.put(k, r);
            }

            SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
            if (p == null) return new ImportSummary(false, 0, 0, "Storage unavailable.");
            boolean ok = saveInternal(p, new ArrayList<>(mergedWords),
                    new ArrayList<>(mergedReps.values()), undoSnapshot);
            if (!ok) return new ImportSummary(false, 0, 0, "Failed to save imported vocabulary.");
            return new ImportSummary(true, addedWords, addedReps,
                    "Imported +" + addedWords + " words and +" + addedReps + " replacements.");
        } catch (Throwable err) {
            return new ImportSummary(false, 0, 0, "Invalid .hexwords file: " + err.getMessage());
        }
    }

    public static boolean canUndoLastImport(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        String snap = p.getString(PREF_KEY_UNDO_SNAPSHOT_JSON, "");
        return snap != null && !snap.isEmpty();
    }

    public static boolean undoLastImport(Context ctx) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        String snap = p.getString(PREF_KEY_UNDO_SNAPSHOT_JSON, "");
        if (snap == null || snap.isEmpty()) return false;
        try {
            VocabSnapshot prev = parseHexWordsJson(snap);
            return saveInternal(p, prev.words, prev.replacements, "");
        } catch (Throwable err) {
            return false;
        }
    }

    private static boolean save(Context ctx, List<String> words, List<WordReplacement> reps, boolean clearUndo) {
        SharedPreferences p = HexOfflineSettings.preferencesOrNull(ctx);
        return p != null && saveInternal(p, words, reps, clearUndo ? "" : null);
    }

    private static boolean saveInternal(
            SharedPreferences p, List<String> words, List<WordReplacement> reps, String nextUndoOrNull) {
        JSONArray wArr = new JSONArray();
        for (String w : words) wArr.put(w);
        JSONArray rArr = new JSONArray();
        for (WordReplacement r : reps) {
            try {
                JSONObject o = new JSONObject();
                o.put("from", r.from);
                o.put("to", r.to);
                rArr.put(o);
            } catch (JSONException ignored) {}
        }
        SharedPreferences.Editor ed = p.edit()
                .putString(PREF_KEY_WORDS_JSON, wArr.toString())
                .putString(PREF_KEY_REPLACEMENTS_JSON, rArr.toString());
        if (nextUndoOrNull != null) {
            ed.putString(PREF_KEY_UNDO_SNAPSHOT_JSON, nextUndoOrNull);
        }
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
            LinkedHashSet<String> seenKeys = new LinkedHashSet<>();
            for (int i = 0; i < arr.length() && seenKeys.size() < MAX_REPLACEMENTS; i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String f = obj.optString("from", "").trim();
                String t = obj.optString("to", "").trim();
                if (!f.isEmpty() && !t.isEmpty() && seenKeys.add(f.toLowerCase(Locale.ROOT))) {
                    out.add(new WordReplacement(f, t));
                }
            }
        } catch (JSONException ignored) {}
        return out;
    }
}
