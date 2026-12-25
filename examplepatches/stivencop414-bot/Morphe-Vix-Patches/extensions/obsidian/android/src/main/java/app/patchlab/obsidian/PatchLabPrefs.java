package app.patchlab.obsidian;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public final class PatchLabPrefs {
    private static final String PREFS_NAME = "patchlab_obsidian_prefs";
    private static volatile SharedPreferences prefs;
    private static volatile JSONObject compiledFeatures;

    private PatchLabPrefs() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (appCtx == null) appCtx = ctx;
        if (prefs == null) {
            prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
        if (compiledFeatures == null) {
            compiledFeatures = loadCompiledFeatures(appCtx);
        }
    }

    private static JSONObject loadCompiledFeatures(Context ctx) {
        try (InputStream in = ctx.getAssets().open("patchlab/features.json")) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream(1024);
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) >= 0) {
                bos.write(buf, 0, n);
            }
            return new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
        } catch (Throwable t) {
            return new JSONObject();
        }
    }

    public static boolean isPatchCompiled(String featureKey) {
        JSONObject f = compiledFeatures;
        return f != null && f.optBoolean(featureKey, false);
    }

    public static JSONObject getCompiledFeatures() {
        return compiledFeatures != null ? compiledFeatures : new JSONObject();
    }

    public static boolean getBool(String key, boolean defaultVal) {
        SharedPreferences p = prefs;
        if (p == null) return defaultVal;
        return p.getBoolean(key, defaultVal);
    }

    public static void setBool(String key, boolean val) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(key, val).apply();
    }

    public static String getString(String key, String defaultVal) {
        SharedPreferences p = prefs;
        if (p == null) return defaultVal;
        return p.getString(key, defaultVal);
    }

    public static void setString(String key, String val) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(key, val).apply();
    }

    public static long getLong(String key, long defaultVal) {
        SharedPreferences p = prefs;
        if (p == null) return defaultVal;
        return p.getLong(key, defaultVal);
    }

    public static void setLong(String key, long val) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putLong(key, val).apply();
    }

    public static String getUiLanguage() {
        String raw = getString("ui_language", "auto");
        if ("en".equalsIgnoreCase(raw)) return "en";
        if ("es".equalsIgnoreCase(raw)) return "es";
        return "auto";
    }

    public static boolean isSpanishUi() {
        String lang = getUiLanguage();
        if ("es".equals(lang)) return true;
        if ("en".equals(lang)) return false;
        try {
            Locale loc = Locale.getDefault();
            return loc != null && "es".equalsIgnoreCase(loc.getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String t(String en, String es) {
        return isSpanishUi() ? es : en;
    }

    public static String exportAllJson() {
        JSONObject out = new JSONObject();
        SharedPreferences p = prefs;
        if (p != null) {
            for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
                try {
                    out.put(e.getKey(), e.getValue());
                } catch (Throwable ignored) {}
            }
        }
        return out.toString();
    }

    public static void importJson(String json) throws Exception {
        SharedPreferences p = prefs;
        if (p == null) return;
        JSONObject obj = new JSONObject(json);
        SharedPreferences.Editor ed = p.edit();
        Iterator<String> it = obj.keys();
        while (it.hasNext()) {
            String k = it.next();
            Object v = obj.opt(k);
            if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
            else if (v instanceof Number) ed.putLong(k, ((Number) v).longValue());
            else if (v instanceof String) ed.putString(k, (String) v);
        }
        ed.apply();
    }
}
