package dev.vortexnode.sbrowserx.extension;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Adds popular privacy-focused search engines (Brave, Ecosia, Kagi, Perplexity, Mojeek, MetaGer, Wikipedia)
 * and user-defined custom search engines into Samsung Internet's native search_engines.json store,
 * while strictly blocking removed Russian search engines.
 */
public final class SBrowserXSearchEngineManager {
    private static final String TAG = "SBrowserXSearchEng";
    private static final String FILE_NAME = "search_engines.json";
    private static final String ASSET_PATH = "search_engines/search_engines.json";

    public static final class CustomEngine {
        public final String id;
        public final String label;
        public final String searchUrl;

        public CustomEngine(String id, String label, String searchUrl) {
            this.id = id;
            this.label = label;
            this.searchUrl = searchUrl;
        }
    }

    // Key -> {Label, Keyword, FaviconURL, SearchURL, SuggestURL}
    private static final LinkedHashMap<String, String[]> BUILTIN_EXTRA = new LinkedHashMap<>();

    static {
        BUILTIN_EXTRA.put("brave", new String[] {
                "Brave Search",
                "search.brave.com",
                "https://brave.com/static-assets/images/brave-favicon.png",
                "https://search.brave.com/search?q={searchTerms}",
                "https://search.brave.com/api/suggest?q={searchTerms}"
        });
        BUILTIN_EXTRA.put("ecosia", new String[] {
                "Ecosia",
                "ecosia.org",
                "https://www.ecosia.org/favicon.ico",
                "https://www.ecosia.org/search?q={searchTerms}",
                "https://ac.ecosia.org/?q={searchTerms}&type=list"
        });
        BUILTIN_EXTRA.put("kagi", new String[] {
                "Kagi",
                "kagi.com",
                "https://kagi.com/favicon.ico",
                "https://kagi.com/search?q={searchTerms}",
                "https://kagi.com/api/autosuggest?q={searchTerms}"
        });
        BUILTIN_EXTRA.put("perplexity", new String[] {
                "Perplexity",
                "perplexity.ai",
                "https://www.perplexity.ai/favicon.ico",
                "https://www.perplexity.ai/search?q={searchTerms}",
                ""
        });
        BUILTIN_EXTRA.put("mojeek", new String[] {
                "Mojeek",
                "mojeek.com",
                "https://www.mojeek.com/favicon.png",
                "https://www.mojeek.com/search?q={searchTerms}",
                ""
        });
        BUILTIN_EXTRA.put("metager", new String[] {
                "MetaGer",
                "metager.org",
                "https://metager.org/favicon/favicon-32x32.png",
                "https://metager.org/meta/meta.ger3?eingabe={searchTerms}",
                ""
        });
        BUILTIN_EXTRA.put("wikipedia", new String[] {
                "Wikipedia",
                "wikipedia.org",
                "https://en.wikipedia.org/static/favicon/wikipedia.ico",
                "https://en.wikipedia.org/w/index.php?search={searchTerms}",
                "https://en.wikipedia.org/w/api.php?action=opensearch&search={searchTerms}"
        });
    }

    private SBrowserXSearchEngineManager() {}

    public static boolean isBlockedRussianEngine(String text) {
        if (text == null || text.isEmpty()) return false;
        String s = text.toLowerCase(Locale.ROOT);
        return s.contains("yandex") || s.contains("\u044f\u043d\u0434\u0435\u043a\u0441")
                || s.contains("ya.ru")
                || s.contains("mail.ru") || s.contains("mail_ru") || s.contains("mailru") || s.contains("@mail")
                || s.contains("rambler") || s.contains("\u0440\u0430\u043c\u0431\u043b\u0435\u0440")
                || s.contains("dzen.ru") || s.contains("zen.yandex");
    }

    public static List<CustomEngine> getCustomEngines(Context ctx) {
        List<CustomEngine> out = new ArrayList<>();
        if (ctx == null) return out;
        try {
            String raw = SBrowserXPrefs.getCustomSearchEnginesJson(ctx);
            if (raw == null || raw.trim().isEmpty()) return out;
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "").trim();
                String label = o.optString("label", "").trim();
                String url = o.optString("url", "").trim();
                if (!id.isEmpty() && !label.isEmpty() && !url.isEmpty()
                        && !isBlockedRussianEngine(id)
                        && !isBlockedRussianEngine(label)
                        && !isBlockedRussianEngine(url)) {
                    out.add(new CustomEngine(id, label, url));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "getCustomEngines failed", t);
        }
        return out;
    }

    /**
     * Adds a custom search engine. Returns null on success, or an error message if invalid/blocked.
     */
    public static String addCustomEngine(Context ctx, String label, String rawUrl) {
        if (ctx == null) return "Context unavailable";
        String cleanLabel = label != null ? label.trim() : "";
        String cleanUrl = rawUrl != null ? rawUrl.trim() : "";
        if (cleanLabel.isEmpty()) return "Name is required";
        if (cleanUrl.isEmpty()) return "Search URL is required";
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            cleanUrl = "https://" + cleanUrl;
        }
        if (isBlockedRussianEngine(cleanLabel) || isBlockedRussianEngine(cleanUrl)) {
            return "BLOCKED_RU";
        }
        String normalizedUrl = cleanUrl.replace("%s", "{searchTerms}").replace("%S", "{searchTerms}");
        if (!normalizedUrl.contains("{searchTerms}")) {
            if (normalizedUrl.contains("?")) {
                normalizedUrl += "&q={searchTerms}";
            } else {
                normalizedUrl += (normalizedUrl.endsWith("/") ? "" : "/") + "?q={searchTerms}";
            }
        }
        String slug = cleanLabel.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (slug.isEmpty()) slug = "engine_" + (System.currentTimeMillis() % 100000);
        String id = "sbx_" + slug;

        List<CustomEngine> list = getCustomEngines(ctx);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equalsIgnoreCase(id)) {
                list.remove(i);
                break;
            }
        }
        list.add(new CustomEngine(id, cleanLabel, normalizedUrl));
        saveCustomEngines(ctx, list);
        syncSearchEnginesJson(ctx);
        return null;
    }

    public static void removeCustomEngine(Context ctx, String id) {
        if (ctx == null || id == null) return;
        List<CustomEngine> list = getCustomEngines(ctx);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (id.equals(list.get(i).id)) {
                list.remove(i);
            }
        }
        saveCustomEngines(ctx, list);
        syncSearchEnginesJson(ctx);
    }

    private static void saveCustomEngines(Context ctx, List<CustomEngine> list) {
        try {
            JSONArray arr = new JSONArray();
            for (CustomEngine e : list) {
                JSONObject o = new JSONObject();
                o.put("id", e.id);
                o.put("label", e.label);
                o.put("url", e.searchUrl);
                arr.put(o);
            }
            SBrowserXPrefs.setCustomSearchEnginesJson(ctx, arr.toString());
        } catch (Throwable t) {
            Log.w(TAG, "saveCustomEngines failed", t);
        }
    }

    /**
     * Merges built-in privacy search engines + user custom engines into files/search_engines.json
     * so Samsung Internet's SettingSearchEngineHelper natively loads them with favicons and OpenSearch URLs.
     */
    public static synchronized void syncSearchEnginesJson(Context ctx) {
        if (ctx == null) return;
        try {
            String baseJson = loadBaseAssetJson(ctx);
            if (baseJson == null || baseJson.isEmpty()) return;
            JSONObject root = new JSONObject(baseJson);

            // Strip blocked Russian engines from the JSON store too
            List<String> toRemove = new ArrayList<>();
            java.util.Iterator<String> it = root.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (isBlockedRussianEngine(k)) {
                    toRemove.add(k);
                }
            }
            for (String k : toRemove) root.remove(k);

            // Inject popular & privacy-focused built-in engines
            for (Map.Entry<String, String[]> entry : BUILTIN_EXTRA.entrySet()) {
                String key = entry.getKey();
                String[] v = entry.getValue();
                JSONObject obj = new JSONObject();
                obj.put("Label", v[0]);
                obj.put("Keyword", v[1]);
                obj.put("FaviconURL", v[2]);
                obj.put("SearchURL", v[3]);
                obj.put("Encoding", "UTF-8");
                obj.put("SuggestURL", v[4]);
                root.put(key, obj);
            }

            // Inject user-defined custom engines
            for (CustomEngine ce : getCustomEngines(ctx)) {
                String host = extractHost(ce.searchUrl);
                JSONObject obj = new JSONObject();
                obj.put("Label", ce.label);
                obj.put("Keyword", host);
                obj.put("FaviconURL", host.isEmpty() ? "" : ("https://" + host + "/favicon.ico"));
                obj.put("SearchURL", ce.searchUrl);
                obj.put("Encoding", "UTF-8");
                obj.put("SuggestURL", "");
                root.put(ce.id, obj);
            }

            File outFile = new File(ctx.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
            }
            purgeStaleCachedFaviconsOnce(ctx);
        } catch (Throwable t) {
            Log.e(TAG, "syncSearchEnginesJson failed", t);
        }
    }

    /**
     * Augments SettingsUtils.getAddSearchEngineList() with Brave, Ecosia, Kagi, Perplexity,
     * Mojeek, MetaGer, Wikipedia, and all user-defined custom engines while filtering out blocked Russian engines.
     */
    public static String[] augmentAddSearchEngineList(String[] stock) {
        Context ctx = SBrowserXPrefs.getAppContext();
        Set<String> merged = new LinkedHashSet<>();

        // Keep stock non-blocked engines first (e.g. google, bing, DuckDuckGo, youtube...)
        if (stock != null) {
            for (String s : stock) {
                if (s != null && !s.isEmpty() && !isBlockedRussianEngine(s)) {
                    merged.add(s);
                }
            }
        }

        // Add our curated popular & privacy engines right after top stock engines
        List<String> ordered = new ArrayList<>();
        int insertAt = Math.min(3, merged.size());
        List<String> stockList = new ArrayList<>(merged);
        for (int i = 0; i < stockList.size(); i++) {
            if (i == insertAt) {
                for (String key : BUILTIN_EXTRA.keySet()) {
                    if (!merged.contains(key)) ordered.add(key);
                }
                if (ctx != null) {
                    for (CustomEngine ce : getCustomEngines(ctx)) {
                        if (!merged.contains(ce.id)) ordered.add(ce.id);
                    }
                }
            }
            ordered.add(stockList.get(i));
        }
        if (stockList.size() <= insertAt) {
            for (String key : BUILTIN_EXTRA.keySet()) {
                if (!ordered.contains(key)) ordered.add(key);
            }
            if (ctx != null) {
                for (CustomEngine ce : getCustomEngines(ctx)) {
                    if (!ordered.contains(ce.id)) ordered.add(ce.id);
                }
            }
        }
        return ordered.toArray(new String[0]);
    }

    private static void purgeStaleCachedFaviconsOnce(Context ctx) {
        try {
            android.content.SharedPreferences sp = ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE);
            if (sp.getBoolean("se_icons_reset_v142_c_done", false)) return;
            File dbFile = ctx.getDatabasePath("searchengine.db");
            if (dbFile != null && dbFile.exists()) {
                android.database.sqlite.SQLiteDatabase db = null;
                try {
                    db = android.database.sqlite.SQLiteDatabase.openDatabase(
                            dbFile.getAbsolutePath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READWRITE);
                    db.execSQL("DELETE FROM searchengine WHERE image_url LIKE '%google.com/s2/favicons%' "
                            + "OR lower(title) IN ('perplexity','mojeek','metager') "
                            + "OR url LIKE '%perplexity.ai%' OR url LIKE '%mojeek.com%' OR url LIKE '%metager.org%'");
                } finally {
                    if (db != null) try { db.close(); } catch (Throwable ignored) {}
                }
            }
            sp.edit().putBoolean("se_icons_reset_v142_c_done", true).apply();
        } catch (Throwable t) {
            Log.w(TAG, "purgeStaleCachedFaviconsOnce failed", t);
        }
    }

    private static String extractHost(String url) {
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String h = uri.getHost();
            return h != null ? h : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String loadBaseAssetJson(Context ctx) {
        try (InputStream is = ctx.getAssets().open(ASSET_PATH);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("//")) continue;
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (Throwable t) {
            Log.e(TAG, "loadBaseAssetJson failed", t);
            return null;
        }
    }
}
