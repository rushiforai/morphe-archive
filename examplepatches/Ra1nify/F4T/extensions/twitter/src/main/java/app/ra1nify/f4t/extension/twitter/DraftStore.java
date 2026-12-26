package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Local-only draft storage backing the Drafts page and ComposePage draft actions. */
final class DraftStore {

    static final class LocalDraft {
        public String id = "";
        public String text = "";
        public long replyToId;
        public String quoteUrl = "";
        public List<String> mediaUris = new ArrayList<>();
        public List<String> mediaAltTexts = new ArrayList<>();
        public String conversationControl = "";
        public boolean noteTweetMode = false;
        public boolean paidPartnership = false;
        public boolean madeWithAi = false;
        public String placeId = "";
        public String placeName = "";
        public List<String> threadTexts = new ArrayList<String>();
        public long updatedAtMs;
    }

    private static final String PREFS = "f4t_harpy_drafts";
    private static final String KEY_LIST = "local_drafts_v1";
    private static final String KEY_LEGACY_MIGRATED = "legacy_migrated_v1";

    private DraftStore() {
    }

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        return (app != null ? app : context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String scopedKey(Context context) {
        return KEY_LIST + "_" + HarpyAccount.activeScopeKey(context);
    }

    private static String readRawJson(Context context) {
        SharedPreferences p = prefs(context);
        String scope = HarpyAccount.activeScopeKey(context);
        String key = KEY_LIST + "_" + scope;
        if (p.contains(key)) {
            return p.getString(key, "");
        }
        if (!"u_0".equals(scope)
                && !p.getBoolean(KEY_LEGACY_MIGRATED, false)
                && p.contains(KEY_LIST)) {
            String legacy = p.getString(KEY_LIST, "");
            p.edit()
                    .putString(key, legacy != null ? legacy : "")
                    .putBoolean(KEY_LEGACY_MIGRATED, true)
                    .apply();
            return legacy != null ? legacy : "";
        }
        return "";
    }

    private static void normalizeMediaAlts(LocalDraft d) {
        if (d == null) return;
        if (d.mediaUris == null) {
            d.mediaUris = new ArrayList<>();
        }
        if (d.mediaAltTexts == null) {
            d.mediaAltTexts = new ArrayList<>();
        }
        while (d.mediaAltTexts.size() < d.mediaUris.size()) {
            d.mediaAltTexts.add("");
        }
        while (d.mediaAltTexts.size() > d.mediaUris.size()) {
            d.mediaAltTexts.remove(d.mediaAltTexts.size() - 1);
        }
    }

    static synchronized List<LocalDraft> list(Context context) {
        List<LocalDraft> out = new ArrayList<>();
        if (context == null) return out;
        String raw = readRawJson(context);
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                LocalDraft d = new LocalDraft();
                d.id = o.optString("id", "");
                d.text = o.optString("text", "");
                d.replyToId = o.optLong("replyToId", 0L);
                d.quoteUrl = o.optString("quoteUrl", "");
                d.conversationControl = o.optString("conversationControl", "");
                d.noteTweetMode = o.optBoolean("noteTweetMode", false);
                d.paidPartnership = o.optBoolean("paidPartnership", false);
                d.madeWithAi = o.optBoolean("madeWithAi", false);
                d.placeId = o.optString("placeId", "");
                d.placeName = o.optString("placeName", "");
                d.updatedAtMs = o.optLong("updatedAtMs", 0L);
                JSONArray uris = o.optJSONArray("mediaUris");
                JSONArray alts = o.optJSONArray("mediaAltTexts");
                if (uris != null) {
                    for (int j = 0; j < uris.length(); j++) {
                        String u = uris.optString(j, "");
                        if (u.isEmpty()) continue;
                        d.mediaUris.add(u);
                        String alt = (alts != null && j < alts.length())
                                ? alts.optString(j, "") : "";
                        d.mediaAltTexts.add(alt != null ? alt : "");
                    }
                }
                normalizeMediaAlts(d);
                JSONArray threads = o.optJSONArray("threadTexts");
                if (threads != null) {
                    for (int j = 0; j < threads.length(); j++) {
                        d.threadTexts.add(threads.optString(j, ""));
                    }
                }
                if (!d.id.isEmpty()) out.add(d);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    static synchronized LocalDraft get(Context context, String id) {
        if (id == null || id.isEmpty()) return null;
        for (LocalDraft d : list(context)) {
            if (id.equals(d.id)) return d;
        }
        return null;
    }

    static synchronized LocalDraft save(Context context, LocalDraft draft) {
        if (context == null || draft == null) return draft;
        normalizeMediaAlts(draft);
        List<LocalDraft> all = list(context);
        if (draft.id == null || draft.id.isEmpty()) {
            draft.id = "local_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString();
        }
        if (draft.updatedAtMs <= 0L) draft.updatedAtMs = System.currentTimeMillis();
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (draft.id.equals(all.get(i).id)) {
                all.set(i, draft);
                replaced = true;
                break;
            }
        }
        if (!replaced) all.add(0, draft);
        persist(context, all);
        return draft;
    }

    static synchronized void delete(Context context, String id) {
        if (context == null || id == null || id.isEmpty()) return;
        List<LocalDraft> all = list(context);
        for (int i = all.size() - 1; i >= 0; i--) {
            if (id.equals(all.get(i).id)) all.remove(i);
        }
        persist(context, all);
    }

    static synchronized void clearAll(Context context) {
        if (context == null) return;
        prefs(context).edit().remove(scopedKey(context)).apply();
    }

    private static void persist(Context context, List<LocalDraft> drafts) {
        JSONArray arr = new JSONArray();
        for (LocalDraft d : drafts) {
            try {
                normalizeMediaAlts(d);
                JSONObject o = new JSONObject();
                o.put("id", d.id);
                o.put("text", d.text != null ? d.text : "");
                o.put("replyToId", d.replyToId);
                o.put("quoteUrl", d.quoteUrl != null ? d.quoteUrl : "");
                o.put("conversationControl", d.conversationControl != null ? d.conversationControl : "");
                o.put("noteTweetMode", d.noteTweetMode);
                o.put("paidPartnership", d.paidPartnership);
                o.put("madeWithAi", d.madeWithAi);
                o.put("placeId", d.placeId != null ? d.placeId : "");
                o.put("placeName", d.placeName != null ? d.placeName : "");
                o.put("updatedAtMs", d.updatedAtMs);
                JSONArray uris = new JSONArray();
                JSONArray alts = new JSONArray();
                for (int i = 0; i < d.mediaUris.size(); i++) {
                    String u = d.mediaUris.get(i);
                    if (u == null || u.isEmpty()) continue;
                    String a = d.mediaAltTexts.get(i);
                    uris.put(u);
                    alts.put(a != null ? a : "");
                }
                o.put("mediaUris", uris);
                o.put("mediaAltTexts", alts);
                JSONArray threads = new JSONArray();
                if (d.threadTexts != null) {
                    for (String t : d.threadTexts) threads.put(t != null ? t : "");
                }
                o.put("threadTexts", threads);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        prefs(context).edit()
                .putString(scopedKey(context), arr.toString())
                .putBoolean(KEY_LEGACY_MIGRATED, true)
                .apply();
    }
}
