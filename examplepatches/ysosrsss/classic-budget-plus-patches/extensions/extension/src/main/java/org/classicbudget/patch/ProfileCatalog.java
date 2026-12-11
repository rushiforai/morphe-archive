package org.classicbudget.patch;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/**
 * The public catalog of notification profiles (github.com/ysosrsss/classic-budget-patterns), read only on the
 * user's tap. profiles/index.json lists the files; each file is imported like a file chosen by hand: it starts
 * switched off and waits for the first reading to be confirmed. Nothing about the user is sent.
 */
final class ProfileCatalog {
    static final String BASE = "https://raw.githubusercontent.com/ysosrsss/classic-budget-patterns/main/profiles/";
    /** Pref key used only by the offline lab tests: a local server reached through adb reverse. */
    static final String TEST_BASE = "catalog-test-base";
    private static final String LOCAL = "http://127.0.0.1:";
    private static final int INDEX_LIMIT = 262144;

    static final class Entry {
        final String path;
        final String name;
        final String source;
        final String country;
        final String status;
        final int rules;
        boolean installed;

        Entry(String path, String name, String source, String country, String status, int rules) {
            this.path = path;
            this.name = name;
            this.source = source;
            this.country = country;
            this.status = status;
            this.rules = rules;
        }
    }

    private ProfileCatalog() { }

    /** The address of the catalog: the public one, or a loopback server set by a lab test. */
    static String base(String testBase) {
        if (testBase != null && testBase.startsWith(LOCAL) && testBase.endsWith("/")) return testBase;
        return BASE;
    }

    /** "pl/iko.json": a country folder and a plain file name, so an index cannot point anywhere else. */
    static boolean validPath(String path) {
        return path != null && path.matches("[a-z]{2}/[a-z0-9][a-z0-9-]{0,60}\\.json");
    }

    /**
     * Parses the index. Entries with a bad path or package are skipped, not fatal: an old app keeps working when
     * the catalog adds fields. Profiles of installed apps come first, then by name.
     */
    static List<Entry> parse(String text, Set<String> installed) throws JSONException {
        if (text.length() > INDEX_LIMIT) throw new JSONException("index too large");
        Object root = new JSONTokener(text).nextValue();
        if (!(root instanceof JSONObject)) throw new JSONException("index");
        JSONObject index = (JSONObject) root;
        if (index.optInt("version") != 1) throw new JSONException("index version");
        JSONArray list = index.getJSONArray("profiles");
        List<Entry> result = new ArrayList<>();
        for (int i = 0; i < list.length() && i < 500; i++) {
            JSONObject o = list.optJSONObject(i);
            if (o == null) continue;
            String path = variant(o.optString("path"), o.optJSONArray("variants"), AlertProfile.FORMAT);
            String pkg = o.optString("package");
            String name = o.optString("name").trim();
            if (!validPath(path)) continue;
            if (!pkg.matches("[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+")) continue;
            if (name.isEmpty() || name.length() > 120) continue;
            Entry e = new Entry(path, name, pkg, path.substring(0, 2), o.optString("status"), o.optInt("rules"));
            e.installed = installed != null && installed.contains(pkg);
            result.add(e);
        }
        Collections.sort(result, (a, b) -> {
            if (a.installed != b.installed) return a.installed ? -1 : 1;
            return a.name.compareToIgnoreCase(b.name);
        });
        return result;
    }

    /**
     * The file for this app: "variants" lists [{"format": 2, "path": "pl/iko-f2.json"}, …]; the highest format not
     * above {@code supported} wins, otherwise the plain "path" (what apps without variants download). A variant with
     * a bad path or format is ignored.
     */
    static String variant(String path, JSONArray variants, int supported) {
        int best = 1;
        for (int i = 0; variants != null && i < variants.length() && i < 16; i++) {
            JSONObject v = variants.optJSONObject(i);
            if (v == null || !(v.opt("format") instanceof Integer)) continue;
            int format = v.optInt("format");
            String candidate = v.optString("path");
            if (format > best && format <= supported && validPath(candidate)
                && candidate.substring(0, 3).equals(path.length() > 3 ? path.substring(0, 3) : "")) {
                best = format;
                path = candidate;
            }
        }
        return path;
    }

    /**
     * Checks a downloaded profile against its index entry: it must parse as a profile and be for the same app, so a
     * file cannot quietly replace another bank's profile.
     */
    static AlertProfile check(Entry entry, String text) throws JSONException {
        AlertProfile p = new AlertProfile(text);
        if (!p.source.equals(entry.source)) throw new JSONException("package " + p.source + " ≠ " + entry.source);
        return p;
    }

    static String fetch(String url, int limit) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("Accept", "application/json");
        try {
            int status = c.getResponseCode();
            if (status != 200) throw new IOException("HTTP " + status);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (InputStream in = c.getInputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (bytes.size() + n > limit) throw new IOException("too large");
                    bytes.write(buf, 0, n);
                }
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            c.disconnect();
        }
    }

    static String index(String base) throws IOException { return fetch(base + "index.json", INDEX_LIMIT); }

    static String profile(String base, Entry e) throws IOException { return fetch(base + e.path, AlertProfile.LIMIT); }
}
