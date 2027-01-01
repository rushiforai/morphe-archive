package app.mcpengu.extension.sbrextensions;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * The extensions page's per-extension choices that Samsung's SIX bridge has no call for:
 * file URL access, site access ("On click" / "On specific sites" / "On all sites"),
 * error collection, and keyboard shortcut overrides.
 *
 * Access choices are Chromium profile prefs. Like the userScripts grant they can only be
 * written before the profile loads, so they are stored here and written by
 * {@link #applyPending} from the boot provider; the page offers a restart. Error
 * collection and shortcuts are ours alone ({@link SbxDevTools}, {@link SbxShortcuts}) and
 * apply at once.
 */
final class SbxExtSettings {
    private static final String FILE = "extSettings.json";
    static final String ACCESS_ALL = "all";
    static final String ACCESS_CLICK = "click";
    static final String ACCESS_SPECIFIC = "specific";

    private static JSONObject cache;

    private SbxExtSettings() { }

    private static File file(Context context) {
        return new File(SbxStore.dir(context), FILE);
    }

    private static synchronized JSONObject all(Context context) {
        if (cache != null) return cache;
        JSONObject loaded = new JSONObject();
        File f = file(context);
        if (f.isFile()) {
            try {
                loaded = new JSONObject(new String(java.nio.file.Files.readAllBytes(f.toPath()),
                        StandardCharsets.UTF_8));
            } catch (Exception ignored) {
            }
        }
        return cache = loaded;
    }

    /** A copy of one extension's settings (empty when it has none). */
    static synchronized JSONObject get(Context context, String extId) {
        JSONObject e = all(context).optJSONObject(extId);
        try {
            return e != null ? new JSONObject(e.toString()) : new JSONObject();
        } catch (Exception ex) {
            return new JSONObject();
        }
    }

    static synchronized boolean put(Context context, String extId, String key, Object value) {
        JSONObject root = all(context);
        try {
            JSONObject e = root.optJSONObject(extId);
            if (e == null) {
                e = new JSONObject();
                root.put(extId, e);
            }
            if (value == null) e.remove(key);
            else e.put(key, value);
        } catch (Exception ex) {
            return false;
        }
        return save(context, root);
    }

    static synchronized void forget(Context context, String extId) {
        JSONObject root = all(context);
        if (root.remove(extId) != null) save(context, root);
    }

    private static boolean save(Context context, JSONObject root) {
        File f = file(context);
        File tmp = new File(f.getParentFile(), FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(tmp)) {
            out.write(root.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return false;
        }
        return tmp.renameTo(f);
    }

    private static final java.util.regex.Pattern PORT_PATTERN =
            java.util.regex.Pattern.compile("[0-9]{1,5}|[*]");
    private static final java.util.regex.Pattern HOST_PATTERN =
            java.util.regex.Pattern.compile("([*][.])?[a-z0-9-]+([.][a-z0-9-]+)*");

    /** Whether the Errors page collects this extension's errors (Chromium: on by default). */
    static synchronized boolean collectErrors(Context context, String extId) {
        if (context == null || extId == null) return true;
        JSONObject e = all(context).optJSONObject(extId);
        return e == null || e.optBoolean("collectErrors", true);
    }

    /** User shortcut overrides: command name -> shortcut ("" removes the shortcut). */
    static JSONObject shortcuts(Context context, String extId) {
        JSONObject s = get(context, extId).optJSONObject("shortcuts");
        return s != null ? s : new JSONObject();
    }

    static boolean setShortcut(Context context, String extId, String command, String shortcut) {
        JSONObject s = shortcuts(context, extId);
        try {
            s.put(command, shortcut);
        } catch (Exception e) {
            return false;
        }
        return put(context, extId, "shortcuts", s);
    }

    /**
     * Normalizes a site the user typed ("example.com", "https://*.example.com") to the
     * match pattern Chromium stores for a runtime host grant ("https://example.com/*"),
     * or null when it is not a site.
     */
    static String sitePattern(String input) {
        if (input == null) return null;
        String v = input.trim().toLowerCase(java.util.Locale.ROOT);
        String scheme = "*";
        int sep = v.indexOf("://");
        if (sep >= 0) {
            scheme = v.substring(0, sep);
            v = v.substring(sep + 3);
            if (!scheme.equals("http") && !scheme.equals("https") && !scheme.equals("*")) {
                return null;
            }
        }
        int slash = v.indexOf('/');
        String host = slash >= 0 ? v.substring(0, slash) : v;
        int colon = host.lastIndexOf(':');
        if (colon > 0 && PORT_PATTERN.matcher(host.substring(colon + 1)).matches()) {
            host = host.substring(0, colon);
        }
        if (!HOST_PATTERN.matcher(host).matches()) return null;
        return scheme + "://" + host + "/*";
    }

    static synchronized JSONObject pendingSettings(Context context) {
        if (context == null) return null;
        JSONObject root = all(context);
        JSONObject wanted = new JSONObject();
        JSONArray ids = root.names();
        if (ids == null) return wanted;
        for (int i = 0; i < ids.length(); i++) {
            String id = ids.optString(i);
            JSONObject e = root.optJSONObject(id);
            if (e == null) continue;
            JSONObject w = new JSONObject();
            try {
                if (e.has("fileAccess")) w.put("fileAccess", e.optBoolean("fileAccess"));
                if (e.has("siteAccess")) {
                    w.put("siteAccess", e.optString("siteAccess"));
                    w.put("sites", e.optJSONArray("sites") != null ? e.optJSONArray("sites")
                            : new JSONArray());
                }
                if (w.length() > 0) wanted.put(id, w);
            } catch (Exception ignored) {
            }
        }
        return wanted;
    }

    /** Writes every stored access choice into the profile (boot provider, pre-profile). */
    static void applyPending(Context context) {
        JSONObject wanted = pendingSettings(context);
        if (wanted == null || wanted.length() == 0) return;
        SbxManager.log("extension settings applied: "
                + SbxPrefs.applySettings(context, wanted).size() + "/" + wanted.length());
    }

    /**
     * Whether a stored access choice differs from what the running profile uses, i.e. a
     * restart is still needed for it.
     */
    static boolean pendingRestart(Context context, String extId) {
        boolean hasFile;
        boolean wantFile;
        boolean hasSite;
        String access;
        JSONArray wantSites = null;
        synchronized (SbxExtSettings.class) {
            JSONObject want = all(context).optJSONObject(extId);
            if (want == null) return false;
            hasFile = want.has("fileAccess");
            hasSite = want.has("siteAccess");
            if (!hasFile && !hasSite) return false;
            wantFile = want.optBoolean("fileAccess");
            access = want.optString("siteAccess");
            if (hasSite && ACCESS_SPECIFIC.equals(access)) {
                JSONArray src = want.optJSONArray("sites");
                if (src != null) {
                    wantSites = new JSONArray();
                    for (int i = 0; i < src.length(); i++) wantSites.put(src.opt(i));
                }
            }
        }
        JSONObject now = SbxPrefs.readSettings(context, extId);
        if (now == null) return true;
        if (hasFile && wantFile != now.optBoolean("fileAccess")) {
            return true;
        }
        if (!hasSite) return false;
        boolean withhold = !ACCESS_ALL.equals(access);
        if (withhold != now.optBoolean("withholding")) return true;
        if (!withhold) return false;
        return !sameSet(wantSites, now.optJSONArray("sites"));
    }

    private static boolean sameSet(JSONArray a, JSONArray b) {
        java.util.Set<String> x = new java.util.HashSet<>();
        java.util.Set<String> y = new java.util.HashSet<>();
        for (int i = 0; a != null && i < a.length(); i++) x.add(a.optString(i));
        for (int i = 0; b != null && i < b.length(); i++) y.add(b.optString(i));
        return x.equals(y);
    }
}
