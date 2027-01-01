package app.mcpengu.extension.sbrsecuredns;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Manages Samsung Internet's Chromium Secure DNS (DNS-over-HTTPS) state across both:
 * <ol>
 *   <li><b>Pre-startup persistence</b>: span-edits {@code dns_over_https.mode} and
 *       {@code dns_over_https.templates} inside {@code <dataDir>/app_<suffix>/Local State}
 *       during {@code TerraceApplication.initializePrivateDirectorySuffix()} before
 *       {@code libterrace.so} or {@code TinStubResolverConfigReader} loads.</li>
 *   <li><b>Live runtime updates</b>: invokes the patched {@code J.N.MOI9juDK(val, isTemplates)}
 *       bridge on the UI thread whenever {@code TerraceHelper.isInitialized()} is true, writing
 *       {@code g_browser_process->local_state()->SetString(...)} so Chromium's
 *       {@code StubResolverConfigReader} {@code PrefChangeRegistrar} immediately reconfigures
 *       {@code NetworkService::ConfigureStubHostResolver} without restarting the browser.</li>
 * </ol>
 */
public final class SecureDnsManager {
    private SecureDnsManager() {
    }

    static final String TAG = "app.mcpengu.sbr.DNS";

    public static final String MODE_OFF = "off";
    public static final String MODE_AUTOMATIC = "automatic";
    public static final String MODE_SECURE = "secure";

    private static final String STATE_FILE = "securedns.json";
    private static final long MAX_LOCAL_STATE_BYTES = 16L * 1024 * 1024;

    public static final class Config {
        /** One of {@link #MODE_OFF}, {@link #MODE_AUTOMATIC}, {@link #MODE_SECURE}. */
        public String mode = MODE_AUTOMATIC;
        /** Mode restored when toggling the main switch back On ("automatic" or "secure"). */
        public String lastOnMode = MODE_AUTOMATIC;
        /** Index into {@link SecureDnsProviders#PROVIDERS}, or -1 for Custom. */
        public int providerIndex = 0;
        /** Saved custom URL template string (may be empty if never entered). */
        public String customTemplate = "";

        public boolean isEnabled() {
            return !MODE_OFF.equals(mode);
        }

        /**
         * The effective Chromium {@code dns_over_https.mode} to apply to {@code Local State} and
         * {@code NetworkService}. If {@code "secure"} is selected with Custom (-1) and the custom
         * URL is empty/invalid, falls back to {@code "automatic"} until a valid URL is entered
         * (matching Chromium's {@code SecureDnsSettings} behavior).
         */
        public String effectiveMode() {
            if (MODE_OFF.equals(mode)) return MODE_OFF;
            if (MODE_SECURE.equals(mode)) {
                return effectiveTemplates().isEmpty() ? MODE_AUTOMATIC : MODE_SECURE;
            }
            return MODE_AUTOMATIC;
        }

        /** The effective {@code dns_over_https.templates} value for Chromium. */
        public String effectiveTemplates() {
            if (!MODE_SECURE.equals(mode)) return "";
            if (providerIndex >= 0 && providerIndex < SecureDnsProviders.PROVIDERS.length) {
                return SecureDnsProviders.PROVIDERS[providerIndex].template;
            }
            String valid = SecureDnsProviders.validateTemplates(customTemplate);
            return valid != null ? valid : "";
        }
    }

    private static volatile Config sCached;
    private static Method sNativeBridge;
    private static boolean sNativeBridgeResolved;

    public static synchronized Config load(Context context) {
        if (sCached != null) return copyOf(sCached);
        Config cfg = new Config();
        if (context == null) return cfg;
        File file = new File(context.getFilesDir(), STATE_FILE);
        String raw = readUtf8(file, 64 * 1024);
        if (raw != null) {
            try {
                JSONObject obj = new JSONObject(raw);
                String m = obj.optString("mode", MODE_AUTOMATIC);
                if (MODE_OFF.equals(m) || MODE_AUTOMATIC.equals(m) || MODE_SECURE.equals(m)) {
                    cfg.mode = m;
                }
                String last = obj.optString("lastOnMode", MODE_AUTOMATIC);
                cfg.lastOnMode = MODE_SECURE.equals(last) ? MODE_SECURE : MODE_AUTOMATIC;
                int idx = obj.optInt("providerIndex", 0);
                if (idx < -1 || idx >= SecureDnsProviders.PROVIDERS.length) idx = 0;
                cfg.providerIndex = idx;
                cfg.customTemplate = obj.optString("customTemplate", "");
            } catch (Throwable t) {
                log("failed to parse securedns.json: " + t);
            }
        }
        sCached = copyOf(cfg);
        return cfg;
    }

    public static synchronized void saveAndApply(Context context, Config cfg) {
        if (cfg == null) return;
        if (!MODE_OFF.equals(cfg.mode)) {
            cfg.lastOnMode = MODE_SECURE.equals(cfg.mode) ? MODE_SECURE : MODE_AUTOMATIC;
        }
        sCached = copyOf(cfg);
        if (context != null) {
            try {
                JSONObject obj = new JSONObject()
                        .put("mode", cfg.mode)
                        .put("lastOnMode", cfg.lastOnMode)
                        .put("providerIndex", cfg.providerIndex)
                        .put("customTemplate", cfg.customTemplate != null ? cfg.customTemplate : "");
                File file = new File(context.getFilesDir(), STATE_FILE);
                writeAtomic(file, obj.toString());
            } catch (Throwable t) {
                log("failed to write securedns.json: " + t);
            }
            markPrivacySettingsModifiedIfNeeded(context, cfg);
        }
        applyLive(context, cfg.effectiveMode(), cfg.effectiveTemplates());
    }

    public static boolean isDefaultState(Context context) {
        Config cfg = load(context);
        return MODE_AUTOMATIC.equals(cfg.mode);
    }

    public static void resetToDefault(Context context) {
        Config def = new Config();
        def.mode = MODE_AUTOMATIC;
        def.lastOnMode = MODE_AUTOMATIC;
        def.providerIndex = 0;
        def.customTemplate = "";
        synchronized (SecureDnsManager.class) {
            sCached = copyOf(def);
            if (context != null) {
                //noinspection ResultOfMethodCallIgnored
                new File(context.getFilesDir(), STATE_FILE).delete();
            }
        }
        applyLive(context, MODE_AUTOMATIC, "");
    }

    /**
     * Summary displayed on the {@code "Use secure DNS"} row in {@code Security and privacy},
     * matching Chromium's {@code SecureDnsSettings.getSummary}.
     */
    public static String getPrivacySummary(Context context) {
        Config cfg = load(context);
        String effMode = cfg.effectiveMode();
        if (MODE_OFF.equals(effMode)) return "Off";
        if (MODE_SECURE.equals(effMode)) {
            String tpl = cfg.effectiveTemplates();
            int idx = SecureDnsProviders.findProviderIndex(tpl);
            if (idx >= 0) {
                return "On - " + SecureDnsProviders.PROVIDERS[idx].name;
            }
            return "On";
        }
        return "Automatic";
    }

    /**
     * Hooked at the end of {@code TerraceApplication.initializePrivateDirectorySuffix()}.
     * Runs once in the browser process before {@code libterrace.so} or {@code Local State} loads.
     */
    public static void onPreBrowserStartup(Object appObj) {
        if (!(appObj instanceof Context)) return;
        Context context = (Context) appObj;
        try {
            Config cfg = load(context);
            syncLocalStateFile(context, cfg.effectiveMode(), cfg.effectiveTemplates());
        } catch (Throwable t) {
            log("pre-startup Local State sync failed: " + t);
        }
    }

    /**
     * Hooked at the end of {@code TerraceHelper.initializeAfterBrowserStartupCompleted(Context)}.
     * Applies the configured mode & templates live to {@code local_state()} as soon as native
     * initialization finishes (including cold first boot before {@code Local State} existed).
     */
    public static void onNativeReady(Context context) {
        try {
            Context app = context != null ? context.getApplicationContext() : null;
            Config cfg = load(app != null ? app : context);
            applyLive(app != null ? app : context, cfg.effectiveMode(), cfg.effectiveTemplates());
        } catch (Throwable t) {
            log("onNativeReady failed: " + t);
        }
    }

    /**
     * Applies {@code (mode, templates)} live to Chromium's {@code g_browser_process->local_state()}
     * when native is initialized, and also updates {@code Local State} on disk if native has not
     * started yet.
     */
    public static void applyLive(final Context context, final String mode, final String templates) {
        final String safeMode;
        final String safeTemplates;
        if (MODE_OFF.equals(mode) || MODE_AUTOMATIC.equals(mode)) {
            safeMode = mode;
            safeTemplates = "";
        } else if (MODE_SECURE.equals(mode)) {
            String validTpl = SecureDnsProviders.validateTemplates(templates);
            if (validTpl != null) {
                safeMode = MODE_SECURE;
                safeTemplates = validTpl;
            } else {
                safeMode = MODE_AUTOMATIC;
                safeTemplates = "";
            }
        } else {
            safeMode = MODE_AUTOMATIC;
            safeTemplates = "";
        }
        Runnable task = () -> {
            if (!isTerraceInitialized()) {
                if (context != null) {
                    syncLocalStateFile(context, safeMode, safeTemplates);
                }
                return;
            }
            Method bridge = resolveNativeBridge();
            if (bridge == null) {
                log("live DoH bridge unavailable");
                return;
            }
            try {
                if (MODE_SECURE.equals(safeMode)) {
                    // Populate templates BEFORE switching mode to "secure" so
                    // StubResolverConfigReader::GetAndUpdateConfiguration never sees an empty
                    // template string while mode == "secure".
                    bridge.invoke(null, safeTemplates, Boolean.TRUE);
                    bridge.invoke(null, safeMode, Boolean.FALSE);
                } else {
                    // Leave "secure" mode BEFORE clearing templates.
                    bridge.invoke(null, safeMode, Boolean.FALSE);
                    bridge.invoke(null, safeTemplates, Boolean.TRUE);
                }
                log("applied live DoH config: mode=" + safeMode
                        + (safeTemplates.isEmpty() ? "" : " templates=" + safeTemplates));
            } catch (Throwable t) {
                log("live DoH invoke failed: " + t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            MAIN_HANDLER.post(task);
        }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile Method sTerraceHelperGetInstance;
    private static volatile Method sTerraceHelperIsInitialized;

    private static boolean isTerraceInitialized() {
        try {
            Method getInst = sTerraceHelperGetInstance;
            Method isInit = sTerraceHelperIsInitialized;
            if (getInst == null || isInit == null) {
                Class<?> helperCls = Class.forName("com.sec.terrace.TerraceHelper");
                getInst = helperCls.getMethod("getInstance");
                isInit = helperCls.getMethod("isInitialized");
                sTerraceHelperGetInstance = getInst;
                sTerraceHelperIsInitialized = isInit;
            }
            Object instance = getInst.invoke(null);
            if (instance == null) return false;
            Object init = isInit.invoke(instance);
            return Boolean.TRUE.equals(init);
        } catch (Throwable t) {
            return false;
        }
    }

    private static synchronized Method resolveNativeBridge() {
        if (sNativeBridgeResolved) return sNativeBridge;
        sNativeBridgeResolved = true;
        try {
            Class<?> jn = Class.forName("J.N");
            for (Method m : jn.getDeclaredMethods()) {
                if ("MOI9juDK".equals(m.getName()) && m.getParameterCount() == 2) {
                    Class<?>[] pt = m.getParameterTypes();
                    if ((pt[0] == Object.class || pt[0] == String.class) && pt[1] == boolean.class) {
                        m.setAccessible(true);
                        sNativeBridge = m;
                        break;
                    }
                }
            }
        } catch (Throwable t) {
            log("J.N.MOI9juDK lookup failed: " + t);
        }
        return sNativeBridge;
    }

    private static void markPrivacySettingsModifiedIfNeeded(Context context, Config cfg) {
        if (MODE_AUTOMATIC.equals(cfg.mode)) return;
        try {
            Class<?> spCls = Class.forName(
                    "com.sec.android.app.sbrowser.common.device.setting_preference.SettingPreference");
            Object inst = spCls.getMethod("getInstance").invoke(null);
            if (inst != null) {
                Object wasReset = spCls.getMethod("isPrivacySettingsReset").invoke(inst);
                if (Boolean.TRUE.equals(wasReset)) {
                    spCls.getMethod("setPrivacySettingsReset", boolean.class).invoke(inst, false);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Local State surgical span editor (preserves floats & formatting) ----------------

    private static void syncLocalStateFile(Context context, String mode, String templates) {
        File dir = userDataDir(context);
        File localState = new File(dir, "Local State");
        if (!localState.isFile()) return;
        String json = readUtf8(localState, MAX_LOCAL_STATE_BYTES);
        if (json == null) return;
        int root = skipWs(json, 0);
        if (root < 0 || root >= json.length() || json.charAt(root) != '{') return;

        String modeLit = JSONObject.quote(mode);
        String tplLit = JSONObject.quote(templates);
        int dohObj = memberValue(json, root, "dns_over_https");
        String updated;
        if (dohObj < 0) {
            String insert = "\"dns_over_https\":{\"mode\":" + modeLit + ",\"templates\":" + tplLit + "}";
            int afterBrace = skipWs(json, root + 1);
            boolean empty = afterBrace < json.length() && json.charAt(afterBrace) == '}';
            updated = json.substring(0, root + 1)
                    + insert + (empty ? "" : ",")
                    + json.substring(root + 1);
        } else if (dohObj < json.length() && json.charAt(dohObj) == '{') {
            updated = upsertObjectStringMember(json, dohObj, "mode", modeLit);
            int dohObj2 = memberValue(updated, skipWs(updated, 0), "dns_over_https");
            if (dohObj2 >= 0 && dohObj2 < updated.length() && updated.charAt(dohObj2) == '{') {
                updated = upsertObjectStringMember(updated, dohObj2, "templates", tplLit);
            }
        } else {
            return;
        }

        if (updated.equals(json)) return;
        try {
            new JSONObject(updated);
        } catch (Exception e) {
            log("Local State span edit validation failed, aborting write: " + e);
            return;
        }
        if (writeAtomic(localState, updated)) {
            log("synced Local State on disk: mode=" + mode);
        }
    }

    private static String upsertObjectStringMember(String json, int objPos, String key, String quotedLiteral) {
        int valPos = memberValue(json, objPos, key);
        if (valPos < 0) {
            int next = skipWs(json, objPos + 1);
            boolean empty = next < json.length() && json.charAt(next) == '}';
            String entry = "\"" + key + "\":" + quotedLiteral + (empty ? "" : ",");
            return json.substring(0, objPos + 1) + entry + json.substring(objPos + 1);
        }
        int end = valueEnd(json, valPos);
        if (quotedLiteral.equals(json.substring(valPos, end))) return json;
        return json.substring(0, valPos) + quotedLiteral + json.substring(end);
    }

    private static File userDataDir(Context context) {
        String suffix = privateDataSuffix(context);
        File data = context.getDataDir();
        if (suffix != null) {
            File dir = new File(data, "app_" + suffix);
            if (dir.isDirectory()) return dir;
        }
        File[] children = data.listFiles();
        if (children != null) {
            for (File child : children) {
                if (child.isDirectory() && child.getName().startsWith("app_")
                        && (new File(child, "Local State").isFile()
                        || new File(child, "Default").isDirectory())) {
                    return child;
                }
            }
        }
        return new File(data, "app_" + (suffix != null ? suffix : "sbrowser"));
    }

    private static String privateDataSuffix(Context context) {
        Object app = context.getApplicationContext();
        if (app == null) app = context;
        try {
            Object s = app.getClass().getMethod("getPrivateDataDirectorySuffix").invoke(app);
            if (s instanceof String && !((String) s).isEmpty()) return (String) s;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int skipWs(String s, int i) {
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') break;
            i++;
        }
        return i;
    }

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

    private static String readUtf8(File file, long maxBytes) {
        if (file == null || !file.isFile()) return null;
        long len = file.length();
        if (len <= 0 || len > maxBytes) return null;
        byte[] buf = new byte[(int) len];
        try (FileInputStream in = new FileInputStream(file)) {
            int off = 0;
            while (off < buf.length) {
                int r = in.read(buf, off, buf.length - off);
                if (r < 0) break;
                off += r;
            }
            if (off != buf.length) return null;
            return new String(buf, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean writeAtomic(File file, String content) {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        File tmp = new File(file.getParentFile(), file.getName() + ".sbrdns.tmp");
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

    private static Config copyOf(Config src) {
        Config dst = new Config();
        dst.mode = src.mode;
        dst.lastOnMode = src.lastOnMode;
        dst.providerIndex = src.providerIndex;
        dst.customTemplate = src.customTemplate;
        return dst;
    }

    static void log(String msg) {
        Log.i(TAG, msg);
    }
}
