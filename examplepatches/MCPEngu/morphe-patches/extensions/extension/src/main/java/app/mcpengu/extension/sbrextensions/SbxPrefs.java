package app.mcpengu.extension.sbrextensions;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Reads extension manifests from, and writes per-extension grants into, the browser
 * profile's preference file.
 *
 * The userScripts API is gated by three pieces of profile state, all written here:
 * the per-extension preference {@code user_scripts_enabled} (extensions/browser/
 * user_script_manager.h, which {@code UserScriptManager::AreUserScriptsAllowed()}
 * consults), the {@code userScripts} entry in the extension's
 * {@code runtime_granted_permissions.api} list (what the chrome://extensions toggle
 * grants on desktop), and the profile-wide {@code extensions.ui.developer_mode}
 * flag that SimpleFeature's availability check for the namespace consults. The
 * browser-side handlers for all eight userScripts methods ship in libterrace.so
 * (verified against 30.0.5.27), so the API unlocks from state alone. On Android
 * the profile store is plain JSON: {@code ProfilePrefStoreManager} sets
 * {@code kPlatformSupportsPreferenceTracking = false}, so there is no Secure
 * Preferences super-MAC to defeat.
 *
 * The profile directory comes from the application's private-data suffix:
 * {@code SBrowserApplication.getPrivateDataDirectorySuffix()} returns "sbrowser", so the
 * file is {@code <dataDir>/app_sbrowser/Default/Preferences}. The suffix is read
 * reflectively (TerraceApplication, the base class, returns "terrace" instead) rather than
 * hardcoded.
 *
 * Writes must happen before the profile is loaded: Chromium serializes its in-memory
 * PrefService over this file on shutdown, so a write made while the browser runs is lost.
 * {@link SbxUserScripts#applyPending(Context)} runs from the boot provider, which precedes
 * the first activity that starts the browser process.
 *
 * Writing is a span edit of the existing document rather than a JSON re-serialization:
 * re-encoding would rewrite number formatting (an integral double such as a 1.0 zoom level
 * becomes the integer 1) and Chromium resets prefs whose type no longer matches. Only the
 * keys we own are touched; every other byte is preserved.
 */
final class SbxPrefs {
    private static final String PREF_EXTENSIONS = "extensions";
    private static final String PREF_SETTINGS = "settings";
    /** Extension-specific pref: whether the extension may use the userScripts API. */
    private static final String PREF_USER_SCRIPTS = "user_scripts_enabled";
    /** Profile pref: the one-time dev-mode migration must not run and overwrite the grant. */
    private static final String PREF_MIGRATION_DONE = "migrated_user_scripts_toggle";
    /** Profile pref: SimpleFeature's developer-mode check for the userScripts API. */
    private static final String PREF_UI = "ui";
    private static final String PREF_DEV_MODE = "developer_mode";
    /**
     * Permission-list members inside an extension's settings entry. Chromium stores the
     * manifest-time grant in granted_permissions and the toggle-time grant in
     * runtime_granted_permissions; the userScripts binding consults the latter.
     */
    private static final String PREF_GRANTED = "granted_permissions";
    private static final String PREF_RUNTIME_GRANTED = "runtime_granted_permissions";
    private static final String PREF_API = "api";
    private static final String PERMISSION = "userScripts";
    private static final long MAX_BYTES = 32L * 1024 * 1024;

    private static volatile File cachedProfileDir;
    private static volatile java.lang.reflect.Method sSuffixMethod;
    private static JSONObject cachedPrefsJson;
    private static long cachedPrefsLen = -1L;
    private static long cachedPrefsMtime = -1L;
    private static String cachedPrefsPath;

    private SbxPrefs() { }

    /** The browser profile's preference file. */
    static File profilePrefs(Context context) {
        return new File(profileDir(context), "Default/Preferences");
    }

    /**
     * The browser's user-data directory.
     *
     * Chromium derives it from the application's private data suffix, which
     * {@code SBrowserApplication.getPrivateDataDirectorySuffix()} sets to "sbrowser"
     * (TerraceApplication, the base class, says "terrace" - but the browser process runs
     * SBrowserApplication). The suffix is read reflectively rather than hardcoded so a
     * Samsung rename does not silently point the writer at a directory that never exists,
     * and every sibling directory holding a profile is accepted as a fallback.
     */
    static File profileDir(Context context) {
        File cached = cachedProfileDir;
        if (cached != null) return cached;
        String suffix = privateDataSuffix(context);
        File data = context.getDataDir();
        if (suffix != null) {
            File dir = new File(data, "app_" + suffix);
            if (new File(dir, "Default").isDirectory()) {
                cachedProfileDir = dir;
                return dir;
            }
        }
        File[] candidates = data.listFiles();
        if (candidates != null) {
            for (File candidate : candidates) {
                if (!candidate.isDirectory()) continue;
                if (!candidate.getName().startsWith("app_")) continue;
                if (new File(candidate, "Default").isDirectory()) {
                    cachedProfileDir = candidate;
                    return candidate;
                }
            }
        }
        return new File(data, "app_" + (suffix == null ? "sbrowser" : suffix));
    }

    /** The app's private-data suffix, or null when it cannot be read. */
    private static String privateDataSuffix(Context context) {
        Object application = context.getApplicationContext();
        if (application == null) application = context;
        try {
            java.lang.reflect.Method method = sSuffixMethod;
            if (method == null) {
                method = application.getClass().getMethod("getPrivateDataDirectorySuffix");
                sSuffixMethod = method;
            }
            Object suffix = method.invoke(application);
            if (suffix instanceof String && !((String) suffix).isEmpty()) {
                return (String) suffix;
            }
        } catch (Throwable ignored) {
            // Fall through to the directory scan in profileDir().
        }
        return null;
    }

    private static synchronized JSONObject readPrefsJson(Context context) {
        if (context == null) return null;
        File file = profilePrefs(context);
        if (file == null || !file.isFile()) return null;
        long len = file.length();
        long mtime = file.lastModified();
        String path = file.getAbsolutePath();
        if (cachedPrefsJson != null && len == cachedPrefsLen && mtime == cachedPrefsMtime
                && path.equals(cachedPrefsPath)) {
            return cachedPrefsJson;
        }
        String json = read(file);
        if (json == null) return null;
        try {
            JSONObject obj = new JSONObject(json);
            cachedPrefsJson = obj;
            cachedPrefsLen = len;
            cachedPrefsMtime = mtime;
            cachedPrefsPath = path;
            return obj;
        } catch (Exception e) {
            return null;
        }
    }

    private static synchronized void invalidatePrefsCache() {
        cachedPrefsJson = null;
        cachedPrefsLen = -1L;
        cachedPrefsMtime = -1L;
    }

    /**
     * Whether an installed extension declares the {@code userScripts} permission, read from
     * the manifest Chromium recorded for it in the profile. False when the extension has no
     * profile entry yet (installed in this session, before the first prefs flush).
     */
    static boolean declaresUserScripts(Context context, String extId) {
        if (context == null || extId == null) return false;
        JSONObject root = readPrefsJson(context);
        if (root == null) return false;
        try {
            JSONObject settings = root
                    .getJSONObject(PREF_EXTENSIONS).getJSONObject(PREF_SETTINGS);
            JSONObject entry = settings.optJSONObject(extId);
            if (entry == null) return false;
            return declaresUserScripts(entry.optJSONObject("manifest"));
        } catch (Exception e) {
            return false;
        }
    }

    /** Whether an extension manifest declares the {@code userScripts} permission. */
    static boolean declaresUserScripts(JSONObject manifest) {
        if (manifest == null) return false;
        // The permission feature is manifest-version 3 only (_permission_features.json).
        if (manifest.optInt("manifest_version", 0) != 3) return false;
        return has(manifest.optJSONArray("permissions"), PERMISSION)
                || has(manifest.optJSONArray("optional_permissions"), PERMISSION);
    }

    private static boolean has(JSONArray list, String value) {
        if (list == null) return false;
        for (int i = 0; i < list.length(); i++) {
            if (value.equals(list.optString(i))) return true;
        }
        return false;
    }

    /**
     * Writes the desired grants into the profile, one read and at most one write.
     *
     * Returns the ids whose stored value now matches - already did, or this call wrote it.
     * An id is absent from the result when the profile has no entry for it yet (not
     * installed, or installed in a session that has not flushed), so the caller keeps it
     * pending for the next launch. Returns an empty set when the write failed.
     */
    static Set<String> applyGrants(Context context, Map<String, Boolean> grants) {
        Set<String> applied = new LinkedHashSet<>();
        if (context == null || grants == null || grants.isEmpty()) return applied;
        synchronized (PREFS_LOCK) {
            File file = profilePrefs(context);
            String json = read(file);
            if (json == null) {
                SbxManager.log("prefs: unreadable " + file);
                return applied;
            }
            List<Edit> edits = new ArrayList<>();
            collectGrantEdits(json, grants, edits, applied);
            if (applied.isEmpty() || edits.isEmpty()) return applied;
            if (!write(file, apply(json, edits))) applied.clear();
            return applied;
        }
    }

    private static void collectGrantEdits(
            String json, Map<String, Boolean> grants, List<Edit> edits, Set<String> applied) {
        int root = rootObject(json);
        int settings = root < 0 ? -1 : objectAt(json, root, PREF_EXTENSIONS, PREF_SETTINGS);
        if (settings < 0) {
            SbxManager.log("prefs: no extensions.settings in " + json.length() + " bytes"
                    + " (root=" + root + ")");
            return;
        }

        boolean anyOn = false;
        for (Map.Entry<String, Boolean> grant : grants.entrySet()) {
            String id = grant.getKey();
            if (id == null || id.isEmpty()) continue;
            int entry = objectMember(json, settings, id);
            if (entry < 0) {
                SbxManager.log("prefs: no entry for " + id.substring(0, Math.min(5, id.length())));
                continue;
            }
            String want = Boolean.TRUE.equals(grant.getValue()) ? "true" : "false";
            int value = memberValue(json, entry, PREF_USER_SCRIPTS);
            if (value < 0) {
                edits.add(Edit.insert(json, entry + 1, quote(PREF_USER_SCRIPTS) + ":" + want));
            } else {
                int end = valueEnd(json, value);
                if (!want.equals(json.substring(value, end))) {
                    edits.add(new Edit(value, end - value, want));
                }
            }
            if (Boolean.TRUE.equals(grant.getValue())) {
                anyOn = true;
                editApiList(json, edits, entry, PREF_GRANTED, true);
                editApiList(json, edits, entry, PREF_RUNTIME_GRANTED, true);
            }
            applied.add(id);
        }
        if (applied.isEmpty()) return;

        int migrated = memberValue(json, root, PREF_MIGRATION_DONE);
        if (migrated < 0) {
            edits.add(Edit.insert(json, root + 1, quote(PREF_MIGRATION_DONE) + ":true"));
        } else {
            int end = valueEnd(json, migrated);
            if (!"true".equals(json.substring(migrated, end))) {
                edits.add(new Edit(migrated, end - migrated, "true"));
            }
        }

        if (anyOn) {
            int extensions = memberObject(json, root, PREF_EXTENSIONS);
            int ui = extensions >= 0 ? memberObject(json, extensions, PREF_UI) : -1;
            String devMode = quote(PREF_DEV_MODE) + ":true";
            if (ui < 0) {
                String uiObject = quote(PREF_UI) + ":{" + devMode + "}";
                edits.add(extensions >= 0 ? Edit.insert(json, extensions + 1, uiObject)
                        : Edit.insert(json, root + 1, quote(PREF_EXTENSIONS) + ":{" + uiObject + "}"));
            } else {
                int value = memberValue(json, ui, PREF_DEV_MODE);
                if (value < 0) {
                    edits.add(Edit.insert(json, ui + 1, devMode));
                } else {
                    int end = valueEnd(json, value);
                    if (!"true".equals(json.substring(value, end))) {
                        edits.add(new Edit(value, end - value, "true"));
                    }
                }
            }
        }
        SbxManager.log("prefs: " + edits.size() + " edit(s) needed for " + applied.size()
                + " grant(s)");
    }

    /** Per-extension pref: Chromium's "Allow access to file URLs" (util::AllowFileAccess). */
    private static final String PREF_FILE_ACCESS = "newAllowFileAccess";
    /** Per-extension pref: host permissions are withheld until granted at runtime. */
    private static final String PREF_WITHHOLD = "withholding_permissions";
    private static final String PREF_EXPLICIT_HOST = "explicit_host";
    private static final String PREF_SCRIPTABLE_HOST = "scriptable_host";

    /**
     * Writes the page's per-extension settings into the profile, the same keys
     * chrome://extensions changes:
     *  - {@code fileAccess} -> {@code newAllowFileAccess};
     *  - {@code siteAccess} "all" -> {@code withholding_permissions:false}; "click" and
     *    "specific" -> {@code withholding_permissions:true} with the granted sites as the
     *    {@code runtime_granted_permissions} explicit/scriptable hosts (empty for "click").
     *    PermissionsUpdater then grants the extension only those hosts when it loads.
     * Same constraints as {@link #applyGrants}: before profile load, span edits only.
     * Returns the ids whose profile entry now matches.
     */
    static void applyBootPending(
            Context context, Map<String, Boolean> grants, JSONObject settings) {
        boolean hasGrants = grants != null && !grants.isEmpty();
        boolean hasSettings = settings != null && settings.length() > 0;
        if (context == null || (!hasGrants && !hasSettings)) return;
        synchronized (PREFS_LOCK) {
            File file = profilePrefs(context);
            String json = read(file);
            if (json == null) return;
            boolean modified = false;
            if (hasGrants) {
                List<Edit> grantEdits = new ArrayList<>();
                Set<String> appliedGrants = new LinkedHashSet<>();
                collectGrantEdits(json, grants, grantEdits, appliedGrants);
                SbxManager.log("userScripts grants applied: "
                        + appliedGrants.size() + "/" + grants.size());
                if (!grantEdits.isEmpty()) {
                    json = apply(json, grantEdits);
                    modified = true;
                }
            }
            if (hasSettings) {
                List<Edit> settingEdits = new ArrayList<>();
                Set<String> appliedSettings = new LinkedHashSet<>();
                collectSettingEdits(json, settings, settingEdits, appliedSettings);
                SbxManager.log("extension settings applied: "
                        + appliedSettings.size() + "/" + settings.length());
                if (!settingEdits.isEmpty()) {
                    json = apply(json, settingEdits);
                    modified = true;
                }
            }
            if (modified) {
                write(file, json);
            }
        }
    }

    static Set<String> applySettings(Context context, JSONObject settings) {
        Set<String> applied = new LinkedHashSet<>();
        if (context == null || settings == null || settings.length() == 0) return applied;
        synchronized (PREFS_LOCK) {
            File file = profilePrefs(context);
            String json = read(file);
            if (json == null) return applied;
            List<Edit> edits = new ArrayList<>();
            collectSettingEdits(json, settings, edits, applied);
            SbxManager.log("prefs: " + edits.size() + " settings edit(s) for " + applied.size()
                    + " extension(s)");
            if (edits.isEmpty()) return applied;
            if (!write(file, apply(json, edits))) applied.clear();
            return applied;
        }
    }

    private static void collectSettingEdits(
            String json, JSONObject settings, List<Edit> edits, Set<String> applied) {
        int root = rootObject(json);
        int prefs = root < 0 ? -1 : objectAt(json, root, PREF_EXTENSIONS, PREF_SETTINGS);
        if (prefs < 0) return;
        java.util.Iterator<String> ids = settings.keys();
        while (ids.hasNext()) {
            String id = ids.next();
            JSONObject want = settings.optJSONObject(id);
            int entry = objectMember(json, prefs, id);
            if (want == null || entry < 0) continue;
            List<String> inserts = new ArrayList<>();
            if (want.has("fileAccess")) {
                setBool(json, edits, inserts, entry, PREF_FILE_ACCESS,
                        want.optBoolean("fileAccess"), false);
            }
            String access = want.optString("siteAccess", "");
            if ("all".equals(access)) {
                setBool(json, edits, inserts, entry, PREF_WITHHOLD, false, false);
            } else if ("click".equals(access) || "specific".equals(access)) {
                setBool(json, edits, inserts, entry, PREF_WITHHOLD, true, true);
                JSONArray sites = "specific".equals(access) ? want.optJSONArray("sites") : null;
                String list = (sites != null ? sites : new JSONArray()).toString()
                        .replace("\\/", "/");
                int runtime = memberObject(json, entry, PREF_RUNTIME_GRANTED);
                if (runtime < 0) {
                    inserts.add(quote(PREF_RUNTIME_GRANTED) + ":{" + quote(PREF_EXPLICIT_HOST)
                            + ":" + list + "," + quote(PREF_SCRIPTABLE_HOST) + ":" + list + "}");
                } else {
                    List<String> inner = new ArrayList<>();
                    setValue(json, edits, inner, runtime, PREF_EXPLICIT_HOST, list);
                    setValue(json, edits, inner, runtime, PREF_SCRIPTABLE_HOST, list);
                    if (!inner.isEmpty()) {
                        edits.add(Edit.insert(json, runtime + 1, String.join(",", inner)));
                    }
                }
            }
            if (!inserts.isEmpty()) edits.add(Edit.insert(json, entry + 1, String.join(",", inserts)));
            applied.add(id);
        }
    }

    /**
     * Ids the profile records as installed: an {@code extensions.settings} entry with an
     * install {@code path}. The native runtime loads these by itself once the profile's
     * extension system is up, so their absence from an early registry probe means "not
     * loaded yet", not "gone". Empty when the file cannot be read.
     */
    static Set<String> persistedExtensions(Context context) {
        Set<String> ids = new java.util.HashSet<>();
        JSONObject root = readPrefsJson(context);
        if (root == null) return ids;
        try {
            JSONObject settings = root.getJSONObject(PREF_EXTENSIONS)
                    .getJSONObject(PREF_SETTINGS);
            java.util.Iterator<String> keys = settings.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                JSONObject entry = settings.optJSONObject(id);
                if (entry != null && !entry.optString("path").isEmpty()) ids.add(id);
            }
        } catch (Exception ignored) {
        }
        return ids;
    }

    /**
     * What the profile currently says for one extension: {@code fileAccess},
     * {@code withholding} and the runtime-granted {@code sites}. Null without an entry.
     */
    static JSONObject readSettings(Context context, String extId) {
        JSONObject root = readPrefsJson(context);
        if (root == null) return null;
        try {
            JSONObject entry = root.getJSONObject(PREF_EXTENSIONS)
                    .getJSONObject(PREF_SETTINGS).optJSONObject(extId);
            if (entry == null) return null;
            JSONObject runtime = entry.optJSONObject(PREF_RUNTIME_GRANTED);
            JSONArray sites = runtime != null ? runtime.optJSONArray(PREF_EXPLICIT_HOST) : null;
            return new JSONObject()
                    .put("fileAccess", entry.optBoolean(PREF_FILE_ACCESS, false))
                    .put("withholding", entry.optBoolean(PREF_WITHHOLD, false))
                    .put("sites", sites != null ? sites : new JSONArray());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * The profile's {@code user_scripts_enabled} for one extension, false without an
     * entry. Comparing it against the stored grant tells whether a restart is still owed
     * ({@link #applyGrants} runs only at boot).
     */
    static boolean readGrant(Context context, String extId) {
        JSONObject root = readPrefsJson(context);
        if (root == null) return false;
        try {
            JSONObject entry = root.getJSONObject(PREF_EXTENSIONS)
                    .getJSONObject(PREF_SETTINGS).optJSONObject(extId);
            return entry != null && entry.optBoolean(PREF_USER_SCRIPTS, false);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Queues {@code key:value} in {@code object}: a replacement when the stored value
     * differs, or an entry in {@code inserts} when the key is missing (the caller inserts
     * all missing keys of one object in a single edit, so commas stay valid).
     */
    private static void setValue(String json, List<Edit> edits, List<String> inserts,
                                 int object, String key, String literal) {
        int value = memberValue(json, object, key);
        if (value < 0) {
            inserts.add(quote(key) + ":" + literal);
            return;
        }
        int end = valueEnd(json, value);
        if (!literal.equals(json.substring(value, end))) {
            edits.add(new Edit(value, end - value, literal));
        }
    }

    /** {@link #setValue} for a boolean; a missing key equal to its default is left out. */
    private static void setBool(String json, List<Edit> edits, List<String> inserts,
                                int object, String key, boolean on, boolean writeWhenMissing) {
        if (!on && !writeWhenMissing && memberValue(json, object, key) < 0) return;
        setValue(json, edits, inserts, object, key, on ? "true" : "false");
    }

    /** Index of the object value of {@code key} inside {@code object}, or -1. */
    private static int memberObject(String s, int object, String key) {
        int value = memberValue(s, object, key);
        return value >= 0 && value < s.length() && s.charAt(value) == '{' ? value : -1;
    }

    /**
     * Adds {@code PERMISSION} to the {@code api} array of the {@code listKey} permission
     * set inside an extension's settings entry, creating
     * {@code "listKey":{"api":["userScripts"]}} when the member is missing entirely.
     * Idempotent: no edit is queued when the entry already lists the permission.
     */
    private static void editApiList(String json, List<Edit> edits, int entry,
                                    String listKey, boolean add) {
        int list = memberObject(json, entry, listKey);
        if (list < 0) {
            if (add) {
                edits.add(Edit.insert(json, entry + 1,
                        quote(listKey) + ":{" + quote(PREF_API) + ":[" + quote(PERMISSION) + "]}"));
            }
            return;
        }
        int api = memberValue(json, list, PREF_API);
        if (api < 0) {
            if (add) {
                edits.add(Edit.insert(json, list + 1,
                        quote(PREF_API) + ":[" + quote(PERMISSION) + "]"));
            }
            return;
        }
        if (json.charAt(api) != '[') return;
        if (add) {
            if (arrayHas(json, api, PERMISSION)) return;
            edits.add(Edit.insert(json, api + 1, quote(PERMISSION)));
        }
    }

    /** Whether the JSON string array at {@code array} contains {@code value}. */
    private static boolean arrayHas(String s, int array, String value) {
        int i = skipWs(s, array + 1);
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == ']') return false;
            if (c == ',') {
                i++;
                continue;
            }
            if (c != '"') return false;
            int end = skipString(s, i);
            if (value.equals(s.substring(i + 1, Math.max(i + 1, end - 1)))) return true;
            i = end;
        }
        return false;
    }

    private static String quote(String key) {
        return "\"" + key + "\"";
    }

    /** A replacement of {@code length} chars at {@code offset}, or an insertion. */
    private static final class Edit {
        final int offset;
        final int length;
        final String text;
        /** An insertion of one or more members; {@link #apply} adds the commas. */
        final boolean insert;
        /** For an insertion: the container is empty at {@code offset}. */
        final boolean empty;

        Edit(int offset, int length, String text) {
            this(offset, length, text, false, false);
        }

        private Edit(int offset, int length, String text, boolean insert, boolean empty) {
            this.offset = offset;
            this.length = length;
            this.text = text;
            this.insert = insert;
            this.empty = empty;
        }

        /**
         * An insertion at {@code offset}, right after a container's opening bracket. The
         * separating commas are added when the edits are applied, so several insertions
         * into the same (possibly empty) container stay valid JSON.
         */
        static Edit insert(String json, int offset, String text) {
            int next = skipWs(json, offset);
            boolean empty = next < json.length()
                    && (json.charAt(next) == '}' || json.charAt(next) == ']');
            return new Edit(offset, 0, text, true, empty);
        }
    }

    /**
     * Applies the edits back to front. Insertions at the same offset are joined into one,
     * with a trailing comma only when the container already has members.
     */
    private static String apply(String json, List<Edit> edits) {
        edits.sort((a, b) -> Integer.compare(b.offset, a.offset));
        StringBuilder out = new StringBuilder(json);
        for (int i = 0; i < edits.size(); i++) {
            Edit edit = edits.get(i);
            if (!edit.insert) {
                out.replace(edit.offset, edit.offset + edit.length, edit.text);
                continue;
            }
            StringBuilder text = new StringBuilder(edit.text);
            while (i + 1 < edits.size() && edits.get(i + 1).insert
                    && edits.get(i + 1).offset == edit.offset) {
                text.append(',').append(edits.get(++i).text);
            }
            if (!edit.empty) text.append(',');
            out.insert(edit.offset, text);
        }
        return out.toString();
    }

    /**
     * Whether {@code json} still parses. Chromium discards an unparsable Preferences file
     * and starts with an empty profile, which uninstalls every extension.
     */
    private static boolean valid(String json) {
        try {
            new JSONObject(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ---- minimal JSON span scanner -------------------------------------------------------

    private static int rootObject(String s) {
        int i = skipWs(s, 0);
        return i < s.length() && s.charAt(i) == '{' ? i : -1;
    }

    private static int skipWs(String s, int i) {
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') break;
            i++;
        }
        return i;
    }

    /** Index just past the string literal starting at {@code i}. */
    private static int skipString(String s, int i) {
        int j = i + 1;
        while (j < s.length()) {
            char c = s.charAt(j);
            if (c == '\\') {
                j += 2;
                continue;
            }
            if (c == '"') return j + 1;
            j++;
        }
        return s.length();
    }

    /** Index just past the value starting at {@code i}. */
    private static int valueEnd(String s, int i) {
        if (i >= s.length()) return s.length();
        char c = s.charAt(i);
        if (c == '"') return skipString(s, i);
        if (c == '{' || c == '[') {
            int depth = 0;
            int j = i;
            while (j < s.length()) {
                char ch = s.charAt(j);
                if (ch == '"') {
                    j = skipString(s, j);
                    continue;
                }
                if (ch == '{' || ch == '[') {
                    depth++;
                } else if (ch == '}' || ch == ']') {
                    depth--;
                    j++;
                    if (depth == 0) return j;
                    continue;
                }
                j++;
            }
            return s.length();
        }
        int j = i;
        while (j < s.length()) {
            char ch = s.charAt(j);
            if (ch == ',' || ch == '}' || ch == ']' || ch == ' ' || ch == '\n'
                    || ch == '\r' || ch == '\t') break;
            j++;
        }
        return j;
    }

    /** Index of the value of {@code key} in the object at {@code object}, or -1. */
    private static int memberValue(String s, int object, String key) {
        if (object < 0 || object >= s.length() || s.charAt(object) != '{') return -1;
        int i = object + 1;
        while (true) {
            i = skipWs(s, i);
            if (i >= s.length()) return -1;
            char c = s.charAt(i);
            if (c == '}') return -1;
            if (c == ',') {
                i++;
                continue;
            }
            if (c != '"') return -1;
            int keyEnd = skipString(s, i);
            String name = s.substring(i + 1, Math.max(i + 1, keyEnd - 1));
            int colon = skipWs(s, keyEnd);
            if (colon >= s.length() || s.charAt(colon) != ':') return -1;
            int value = skipWs(s, colon + 1);
            if (name.equals(key)) return value;
            i = valueEnd(s, value);
        }
    }

    /** Index of the object value at {@code object/key...}, or -1. */
    private static int objectAt(String s, int object, String... keys) {
        int current = object;
        for (String key : keys) {
            current = memberValue(s, current, key);
            if (current < 0 || current >= s.length() || s.charAt(current) != '{') return -1;
        }
        return current;
    }

    /** Index of the object value of {@code key} inside {@code object}, or -1. */
    private static int objectMember(String s, int object, String key) {
        int value = memberValue(s, object, key);
        return value >= 0 && value < s.length() && s.charAt(value) == '{' ? value : -1;
    }

    // ---- file IO -------------------------------------------------------------------------

    private static String read(File file) {
        if (file == null || !file.isFile()) return null;
        long length = file.length();
        if (length <= 0 || length > MAX_BYTES) return null;
        byte[] buffer = new byte[(int) length];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < buffer.length) {
                int read = in.read(buffer, offset, buffer.length - offset);
                if (read < 0) break;
                offset += read;
            }
            if (offset != buffer.length) return null;
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static final Object PREFS_LOCK = new Object();

    private static boolean write(File file, String json) {
        if (!valid(json)) {
            SbxManager.log("prefs: edit produced invalid JSON, not written");
            return false;
        }
        invalidatePrefsCache();
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        synchronized (PREFS_LOCK) {
            File tmp = new File(file.getParentFile(), "Preferences.sbx.tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.getFD().sync();
            } catch (Exception e) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
            if (tmp.renameTo(file)) return true;
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(bytes);
                out.getFD().sync();
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return true;
            } catch (Exception e) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return false;
            }
        }
    }
}
