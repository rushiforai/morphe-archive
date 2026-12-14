package app.template.extension.learnwords;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** JSON file format of a learned-words backup. Pure: no Android storage involved. */
final class WordBackup {
    static final String FORMAT = "gboard-learned-words";
    static final int VERSION = 1;
    private static final int MAX_IMPORT_WORDS = 100000;
    private static final int MAX_COUNT = 1000000;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private WordBackup() {
    }

    static String toJson(List<WordIndex.Entry> entries) throws JSONException {
        JSONArray words = new JSONArray();
        for (WordIndex.Entry entry : entries) {
            JSONObject word = new JSONObject();
            word.put("w", entry.display);
            word.put("c", entry.count);
            word.put("t", entry.last);
            word.put("f", entry.first);
            words.put(word);
        }
        JSONObject root = new JSONObject();
        root.put("format", FORMAT);
        root.put("version", VERSION);
        root.put("exportedAt", System.currentTimeMillis());
        root.put("count", entries.size());
        root.put("words", words);
        return root.toString();
    }

    /** Parses a backup. Words that would not be learned today (digits, too short...) are skipped. */
    static List<WordIndex.Entry> fromJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        if (!FORMAT.equals(root.optString("format"))) {
            throw new JSONException("Not a learned-words backup");
        }
        int version = root.optInt("version", 0);
        if (version < 1 || version > VERSION) {
            throw new JSONException("Unsupported backup version");
        }
        JSONArray words = root.getJSONArray("words");
        long now = System.currentTimeMillis();
        int limit = Math.min(words.length(), MAX_IMPORT_WORDS);
        List<WordIndex.Entry> out = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            JSONObject item = words.optJSONObject(i);
            if (item == null || !item.has("w")) {
                continue;
            }
            String display = WordText.learnable(item.optString("w", ""));
            if (display == null) {
                continue;
            }
            String key = WordText.key(display);
            if (key.isEmpty()) {
                continue;
            }
            int count = Math.max(1, Math.min(MAX_COUNT, item.optInt("c", 1)));
            long last = item.optLong("t", now);
            if (last < 0L || last > now + DAY_MS) {
                last = now;
            }
            // Backups made before "first added" existed have no "f": use the last-used time.
            long first = item.optLong("f", last);
            if (first <= 0L || first > now + DAY_MS) {
                first = last;
            }
            out.add(new WordIndex.Entry(key, display, count, last, first));
        }
        return out;
    }
}
