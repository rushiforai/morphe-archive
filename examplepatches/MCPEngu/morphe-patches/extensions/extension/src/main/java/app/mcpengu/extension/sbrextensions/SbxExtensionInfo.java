package app.mcpengu.extension.sbrextensions;

import android.content.Context;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * What the extensions page shows about one extension that the native runtime does not
 * report: icon, description, permissions, host access, keyboard commands, homepage.
 *
 * Read from the CRX kept in {@link SbxStore} (the exact archive the runtime installed) and
 * cached per file size and mtime, because reading a CRX unpacks the whole zip into memory.
 * Extensions Samsung installed itself have no CRX here and get no info (the page falls
 * back to what the runtime reports).
 */
final class SbxExtensionInfo {
    private static final Map<String, Object[]> CACHE = new HashMap<>();
    /** Largest icon embedded in the page; a 128px PNG is what chrome://extensions shows. */
    private static final int MAX_ICON_BYTES = 256 * 1024;

    private SbxExtensionInfo() { }

    static void invalidate(String id) {
        synchronized (CACHE) {
            CACHE.remove(id);
        }
    }

    /** The info object, or null when the extension has no CRX in the store. */
    static JSONObject get(Context context, String id) {
        File crx = SbxStore.crxFile(context, id);
        if (!crx.isFile()) return null;
        String stamp = crx.length() + ":" + crx.lastModified();
        synchronized (CACHE) {
            Object[] hit = CACHE.get(id);
            if (hit != null && stamp.equals(hit[0])) return (JSONObject) hit[1];
        }
        JSONObject info = read(crx);
        if (info == null) return null;
        synchronized (CACHE) {
            CACHE.put(id, new Object[]{stamp, info});
        }
        return info;
    }

    private static JSONObject read(File crx) {
        try {
            Map<String, byte[]> zip = CrxBuilder.readZipEntries(crx, name -> {
                String norm = name.startsWith("./") ? name.substring(2) : name;
                String lower = norm.toLowerCase(java.util.Locale.ROOT);
                return "manifest.json".equals(norm)
                        || (norm.startsWith("_locales/") && norm.endsWith("/messages.json"))
                        || lower.endsWith(".png")
                        || lower.endsWith(".jpg")
                        || lower.endsWith(".jpeg")
                        || lower.endsWith(".webp");
            }, 16L * 1024 * 1024);
            JSONObject manifest = CrxBuilder.manifest(zip);
            if (manifest == null) return null;
            JSONObject messages = messages(manifest, zip);
            JSONObject info = new JSONObject();
            info.put("name", manifest.optString("name", ""));
            info.put("shortName", localize(manifest.optString("short_name", ""), messages));
            info.put("description", manifest.optString("description", ""));
            info.put("version", manifest.optString("version", ""));
            info.put("manifestVersion", manifest.optInt("manifest_version", 2));
            info.put("homepage", manifest.optString("homepage_url", ""));
            info.put("updateUrl", manifest.optString("update_url", ""));
            info.put("size", crx.length());
            info.put("icon", icon(manifest, zip));
            JSONObject background = manifest.optJSONObject("background");
            info.put("serviceWorker", background != null
                    && !background.optString("service_worker", "").isEmpty());

            Set<String> apis = new LinkedHashSet<>();
            Set<String> hosts = new LinkedHashSet<>();
            split(manifest.optJSONArray("permissions"), apis, hosts);
            split(manifest.optJSONArray("host_permissions"), apis, hosts);
            JSONArray scripts = manifest.optJSONArray("content_scripts");
            if (scripts != null) {
                for (int i = 0; i < scripts.length(); i++) {
                    JSONObject s = scripts.optJSONObject(i);
                    if (s != null) split(s.optJSONArray("matches"), null, hosts);
                }
            }
            Set<String> optApis = new LinkedHashSet<>();
            Set<String> optHosts = new LinkedHashSet<>();
            split(manifest.optJSONArray("optional_permissions"), optApis, optHosts);
            split(manifest.optJSONArray("optional_host_permissions"), optApis, optHosts);
            info.put("permissions", new JSONArray(apis));
            info.put("hosts", new JSONArray(hosts));
            info.put("optionalPermissions", new JSONArray(optApis));
            info.put("optionalHosts", new JSONArray(optHosts));
            info.put("userScriptsSupported", SbxPrefs.declaresUserScripts(manifest));

            JSONArray commands = new JSONArray();
            JSONObject cmds = manifest.optJSONObject("commands");
            if (cmds != null) {
                java.util.Iterator<String> keys = cmds.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject c = cmds.optJSONObject(key);
                    if (c == null) continue;
                    JSONObject out = new JSONObject();
                    out.put("name", key);
                    String desc = localize(c.optString("description", ""), messages);
                    if (desc.isEmpty() && key.startsWith("_execute_")) {
                        desc = "Activate the extension";
                    }
                    out.put("description", desc);
                    JSONObject suggested = c.optJSONObject("suggested_key");
                    String shortcut = "";
                    if (suggested != null) {
                        shortcut = suggested.optString("android",
                                suggested.optString("default", ""));
                    } else if (c.has("suggested_key")) {
                        shortcut = c.optString("suggested_key", "");
                    }
                    out.put("shortcut", shortcut);
                    commands.put(out);
                }
            }
            info.put("commands", commands);
            return info;
        } catch (Throwable t) {
            SbxManager.log("info: " + t);
            return null;
        }
    }

    /** Splits a permission list into API names and host match patterns. */
    private static void split(JSONArray list, Set<String> apis, Set<String> hosts) {
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            Object p = list.opt(i);
            if (!(p instanceof String)) continue;
            String s = (String) p;
            if (s.equals("<all_urls>") || s.contains("://")) {
                hosts.add(s);
            } else if (apis != null) {
                apis.add(s);
            }
        }
    }

    /** The largest PNG/JPEG/WebP icon the manifest names, as a data: URI, or "". */
    private static String icon(JSONObject manifest, Map<String, byte[]> zip) {
        JSONObject icons = manifest.optJSONObject("icons");
        JSONObject action = manifest.optJSONObject("action");
        if (action == null) action = manifest.optJSONObject("browser_action");
        if (icons == null && action != null) icons = action.optJSONObject("default_icon");
        if (icons == null) return "";
        String best = null;
        int bestSize = -1;
        java.util.Iterator<String> keys = icons.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            int size;
            try {
                size = Integer.parseInt(key);
            } catch (NumberFormatException e) {
                continue;
            }
            // Prefer the smallest icon that is still >= 48px; otherwise the largest.
            boolean better = bestSize < 0
                    || (size >= 48 && (bestSize < 48 || size < bestSize))
                    || (size < 48 && bestSize < 48 && size > bestSize);
            if (better) {
                best = icons.optString(key, null);
                bestSize = size;
            }
        }
        if (best == null) return "";
        String path = best.startsWith("/") ? best.substring(1) : best;
        byte[] bytes = CrxBuilder.entryFor(zip, path);
        if (bytes == null || bytes.length > MAX_ICON_BYTES) return "";
        String lower = path.toLowerCase(java.util.Locale.ROOT);
        String mime = lower.endsWith(".jpg") || lower.endsWith(".jpeg") ? "image/jpeg"
                : lower.endsWith(".webp") ? "image/webp"
                : lower.endsWith(".png") ? "image/png" : null;
        if (mime == null) return "";
        return "data:" + mime + ";base64," + Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private static JSONObject messages(JSONObject manifest, Map<String, byte[]> zip) {
        String locale = manifest.optString("default_locale", "");
        if (locale.isEmpty()) return null;
        byte[] raw = CrxBuilder.entryFor(zip, "_locales/" + locale + "/messages.json");
        if (raw == null) return null;
        try {
            return new JSONObject(new String(raw, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return null;
        }
    }

    /** Resolves a {@code __MSG_key__} value against the default locale (case-insensitive). */
    private static String localize(String value, JSONObject messages) {
        if (value == null || messages == null || !value.startsWith("__MSG_")
                || !value.endsWith("__")) {
            return value == null ? "" : value;
        }
        String key = value.substring(6, value.length() - 2);
        java.util.Iterator<String> keys = messages.keys();
        while (keys.hasNext()) {
            String k = keys.next();
            if (k.equalsIgnoreCase(key)) {
                JSONObject m = messages.optJSONObject(k);
                if (m != null) return m.optString("message", value);
            }
        }
        return value;
    }
}
