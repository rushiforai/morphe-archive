package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 100% offline Quick Reply Templates & canned phrases store for Messenger X0R.
 * Bounded to 32 entries, sanitized against control/BiDi characters, stored in private SharedPreferences.
 */
@SuppressWarnings("unused")
public final class MessengerQuickTemplates {
    public static final int MAX_TEMPLATES = 32;
    private static final int MAX_TAG_LEN = 24;
    private static final int MAX_TEXT_LEN = 400;
    private static final String PREF_FILE = "zaxor_messenger_quick_templates";
    private static final String KEY_ITEMS = "templates_json";

    public static final class Template {
        public final long id;
        public final String tag;
        public final String text;

        public Template(long id, String tag, String text) {
            this.id = id;
            this.tag = tag;
            this.text = text;
        }
    }

    private static volatile String memoryJson = "[]";
    private static long nextIdSeq = 1L;

    private MessengerQuickTemplates() {}

    public static String sanitize(String raw, int maxLen, boolean allowNewlines) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (allowNewlines && c == '\n') {
                sb.append(c);
                continue;
            }
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static synchronized List<Template> list() {
        return parseJson(readRaw());
    }

    public static synchronized List<Template> search(String query) {
        List<Template> all = list();
        if (query == null || query.trim().isEmpty()) return all;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<Template> out = new ArrayList<>();
        for (Template t : all) {
            if (t.tag.toLowerCase(Locale.ROOT).contains(needle)
                    || t.text.toLowerCase(Locale.ROOT).contains(needle)) {
                out.add(t);
            }
        }
        return out;
    }

    public static synchronized Template add(String rawTag, String rawText) {
        String text = sanitize(rawText, MAX_TEXT_LEN, true);
        if (text.isEmpty()) return null;
        String tag = sanitize(rawTag, MAX_TAG_LEN, false);
        long id = Math.max(System.currentTimeMillis(), nextIdSeq);
        nextIdSeq = id + 1L;
        Template tpl = new Template(id, tag, text);
        List<Template> items = list();
        items.add(0, tpl);
        while (items.size() > MAX_TEMPLATES) {
            items.remove(items.size() - 1);
        }
        writeRaw(toJson(items));
        return tpl;
    }

    public static synchronized boolean remove(long id) {
        List<Template> items = list();
        boolean removed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).id == id) {
                items.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writeRaw(toJson(items));
        }
        return removed;
    }

    public static synchronized void clearAll() {
        writeRaw("[]");
    }

    public static synchronized String exportPlainText() {
        List<Template> items = list();
        if (items.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("Messenger X0R Quick Reply Templates (").append(items.size()).append(")\n");
        for (Template t : items) {
            if (!t.tag.isEmpty()) {
                sb.append('[').append(t.tag).append("] ");
            }
            sb.append(t.text).append('\n');
        }
        return sb.toString();
    }

    static List<Template> parseJson(String raw) {
        List<Template> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_TEMPLATES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String text = sanitize(o.optString("text", ""), MAX_TEXT_LEN, true);
                if (text.isEmpty()) continue;
                long id = o.optLong("id", i + 1L);
                String tag = sanitize(o.optString("tag", ""), MAX_TAG_LEN, false);
                out.add(new Template(id, tag, text));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    static String toJson(List<Template> items) {
        JSONArray arr = new JSONArray();
        if (items != null) {
            int limit = Math.min(items.size(), MAX_TEMPLATES);
            for (int i = 0; i < limit; i++) {
                Template t = items.get(i);
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", t.id);
                    o.put("tag", t.tag);
                    o.put("text", t.text);
                    arr.put(o);
                } catch (Throwable ignored) {}
            }
        }
        return arr.toString();
    }

    private static String readRaw() {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx != null) {
            try {
                SharedPreferences sp = ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
                return sp.getString(KEY_ITEMS, "[]");
            } catch (Throwable ignored) {}
        }
        return memoryJson;
    }

    private static void writeRaw(String json) {
        memoryJson = json != null ? json : "[]";
        Context ctx = MessengerSettings.getAppContext();
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                        .edit().putString(KEY_ITEMS, memoryJson).apply();
            } catch (Throwable ignored) {}
        }
    }

    static void resetForTest() {
        memoryJson = "[]";
        nextIdSeq = 1L;
    }
}
