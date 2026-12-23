package app.tikkamasalla.stremio.oneahead;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * SP-313: the built-in song list. Maps an IMDb series id to the TelevisionTunes page slug(s) the
 * app would otherwise find by Cinemeta + search. Shape of the data (see tools/tvtmap/gen_tvtmap.py):
 * {"v":1,"shows":{"tt0944947":["slug1","slug2"]},"offline":{...}}; "shows" are live-search
 * picks, "offline" lower-confidence sitemap picks, both treated the same. The data ships as the
 * generated class TvtMapData (gzip+base64 in string chunks under 60 KB: the extension has no
 * assets mechanism). Loaded once, lazily, on the calling worker thread (never the main thread:
 * every caller is a prewarm/fetch worker), then kept in memory. TV series only: the list holds
 * no movie ids and every caller already refuses movies and anime.
 */
final class TvtMap {
    private TvtMap() {}

    /** One list entry: where it came from ("shows" or "offline") and its slugs in pick order. */
    static final class Hit {
        final String src;
        final String[] slugs;
        Hit(String src, String[] slugs) { this.src = src; this.slugs = slugs; }
    }

    /** Test seam: replaces the built-in JSON (null = use TvtMapData). */
    static volatile String jsonOverride;

    private static final Object LOCK = new Object();
    private static volatile Map<String, Hit> map;

    /** The entry for this IMDb series id, or null when it is not listed (or the list cannot load). */
    static Hit lookup(String imdb) {
        if (imdb == null || imdb.isEmpty()) return null;
        Map<String, Hit> m = map;
        if (m == null) m = load();
        return m.get(imdb);
    }

    /** Number of listed shows (loads the list when needed). */
    static int size() {
        Map<String, Hit> m = map;
        if (m == null) m = load();
        return m.size();
    }

    static void resetForTest() {
        synchronized (LOCK) { map = null; }
    }

    private static Map<String, Hit> load() {
        synchronized (LOCK) {
            if (map != null) return map;
            Map<String, Hit> out = new HashMap<>();
            try {
                String json = jsonOverride;
                if (json == null) json = builtInJson();
                JSONObject o = new JSONObject(json);
                if (o.optInt("v", 0) == 1) {
                    // "shows" first: a live pick wins over an offline pick for the same id.
                    add(out, o.optJSONObject("shows"), "shows");
                    add(out, o.optJSONObject("offline"), "offline");
                }
            } catch (Throwable bad) {
                out = new HashMap<>(); // a bad list is an empty list: the old path runs
            }
            map = out;
            return out;
        }
    }

    private static void add(Map<String, Hit> out, JSONObject group, String src) {
        if (group == null) return;
        Iterator<String> it = group.keys();
        while (it.hasNext()) {
            String id = it.next();
            if (out.containsKey(id)) continue;
            JSONArray a = group.optJSONArray(id);
            if (a == null || a.length() == 0) continue;
            String[] s = new String[a.length()];
            int n = 0;
            for (int i = 0; i < a.length(); i++) {
                String slug = a.optString(i, "");
                if (!slug.isEmpty() && slug.indexOf('/') < 0 && slug.indexOf('"') < 0) s[n++] = slug;
            }
            if (n == 0) continue;
            out.put(id, new Hit(src, n == s.length ? s : java.util.Arrays.copyOf(s, n)));
        }
    }

    /** gzip + base64 chunks of the generated class -> JSON text. */
    static String builtInJson() throws java.io.IOException {
        StringBuilder sb = new StringBuilder();
        for (String c : TvtMapData.CHUNKS) sb.append(c);
        byte[] gz = unbase64(sb.toString());
        GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(gz));
        ByteArrayOutputStream bos = new ByteArrayOutputStream(gz.length * 4);
        byte[] buf = new byte[16 * 1024];
        int n;
        try {
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        } finally { in.close(); }
        return bos.toString("UTF-8");
    }

    /** Own Base64 decoder (java.util.Base64 needs API 26); standard alphabet, '=' ends. */
    static byte[] unbase64(String s) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(s.length() / 4 * 3 + 3);
        int acc = 0, bits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            int v;
            if (c >= 'A' && c <= 'Z') v = c - 'A';
            else if (c >= 'a' && c <= 'z') v = c - 'a' + 26;
            else if (c >= '0' && c <= '9') v = c - '0' + 52;
            else if (c == '+') v = 62;
            else if (c == '/') v = 63;
            else if (c == '=') break;
            else continue;
            acc = (acc << 6) | v;
            bits += 6;
            if (bits >= 8) {
                bits -= 8;
                out.write((acc >> bits) & 0xFF);
            }
        }
        return out.toByteArray();
    }
}
