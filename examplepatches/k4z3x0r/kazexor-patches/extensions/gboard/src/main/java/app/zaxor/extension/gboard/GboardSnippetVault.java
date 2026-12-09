// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardSnippetVault.java
// Java / Android API 26+ / 100% local offline phrase & snippet vault (zero cloud sync)

package app.zaxor.extension.gboard;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public final class GboardSnippetVault {

    public static final int MAX_SNIPPETS = 40;
    public static final int MAX_LABEL_LEN = 48;
    public static final int MAX_TEXT_LEN = 1200;

    private static final String PREFS_VAULT = "zaxor_gboard_snippet_vault";
    private static final String KEY_ITEMS = "snippets_json";

    private static volatile SharedPreferences prefs;

    public static final class Snippet {
        public final String id;
        public final String label;
        public final String text;

        public Snippet(String id, String label, String text) {
            this.id = id;
            this.label = label;
            this.text = text;
        }
    }

    private GboardSnippetVault() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        if (prefs == null) {
            synchronized (GboardSnippetVault.class) {
                if (prefs == null) {
                    prefs = target.getSharedPreferences(PREFS_VAULT, Context.MODE_PRIVATE);
                }
            }
        }
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    public static List<Snippet> getSnippets() {
        List<Snippet> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        String raw = p.getString(KEY_ITEMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_SNIPPETS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "");
                String label = o.optString("label", "");
                String text = o.optString("text", "");
                if (!label.isEmpty() && !text.isEmpty()) {
                    out.add(new Snippet(id.isEmpty() ? String.valueOf(i) : id, label, text));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean addSnippet(String label, String text) {
        SharedPreferences p = prefs;
        if (p == null || label == null || text == null) return false;
        String cleanLabel = label.trim();
        String cleanText = text.trim();
        if (cleanLabel.isEmpty() || cleanText.isEmpty()) return false;
        if (cleanLabel.length() > MAX_LABEL_LEN) cleanLabel = cleanLabel.substring(0, MAX_LABEL_LEN);
        if (cleanText.length() > MAX_TEXT_LEN) cleanText = cleanText.substring(0, MAX_TEXT_LEN);

        List<Snippet> current = getSnippets();
        if (current.size() >= MAX_SNIPPETS) return false;
        current.add(0, new Snippet(String.valueOf(System.currentTimeMillis()), cleanLabel, cleanText));
        return saveAll(current);
    }

    public static boolean deleteSnippet(String id) {
        if (id == null || prefs == null) return false;
        List<Snippet> current = getSnippets();
        boolean removed = false;
        for (int i = current.size() - 1; i >= 0; i--) {
            if (id.equals(current.get(i).id)) {
                current.remove(i);
                removed = true;
            }
        }
        return removed && saveAll(current);
    }

    public static void clearAll() {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putString(KEY_ITEMS, "[]").commit();
        }
    }

    private static boolean saveAll(List<Snippet> items) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        try {
            JSONArray arr = new JSONArray();
            for (Snippet s : items) {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("label", s.label);
                o.put("text", s.text);
                arr.put(o);
            }
            return p.edit().putString(KEY_ITEMS, arr.toString()).commit();
        } catch (Throwable e) {
            return false;
        }
    }
}
