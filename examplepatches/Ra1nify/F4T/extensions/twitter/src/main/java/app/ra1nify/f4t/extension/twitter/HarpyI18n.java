package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight runtime localization engine backed by bundled JSON dictionaries in
 * assets/harpy_i18n/ (avoids R.string resource ID collisions with the host APK).
 */
final class HarpyI18n {

    private static final String TAG = "F4THarpy";

    static final String LANG_SYSTEM = "system";
    static final String LANG_EN_US = "en-US";
    static final String LANG_ZH_CN = "zh-CN";

    private static volatile java.util.Map<String, String> enMap =
            java.util.Collections.emptyMap();
    private static volatile java.util.Map<String, String> activeMap =
            java.util.Collections.emptyMap();
    private static volatile String configuredLang = LANG_SYSTEM;
    private static volatile String resolvedLang = LANG_EN_US;

    private HarpyI18n() {
    }

    static synchronized void init(Context context, String preferredLang) {
        configuredLang = normalizeCode(preferredLang);
        resolvedLang = resolveEffectiveLang(configuredLang);
        if (context == null) return;
        if (enMap.isEmpty()) {
            java.util.HashMap<String, String> loadedEn = new java.util.HashMap<>();
            loadAssetInto(context, "harpy_i18n/" + LANG_EN_US + ".json", loadedEn);
            enMap = loadedEn;
        }
        if (!LANG_EN_US.equals(resolvedLang)) {
            java.util.HashMap<String, String> loadedActive = new java.util.HashMap<>();
            loadAssetInto(context, "harpy_i18n/" + resolvedLang + ".json", loadedActive);
            activeMap = loadedActive;
        } else {
            activeMap = java.util.Collections.emptyMap();
        }
    }

    static String getConfiguredLang() {
        return configuredLang;
    }

    static String getResolvedLang() {
        return resolvedLang;
    }

    static String t(String key, String fallback) {
        if (key != null) {
            String active = activeMap.get(key);
            if (active != null && !active.isEmpty()) return active;
            String en = enMap.get(key);
            if (en != null && !en.isEmpty()) return en;
        }
        return fallback != null ? fallback : "";
    }

    static String tf(String key, String fallback, Object... args) {
        String pattern = t(key, fallback);
        if (args == null || args.length == 0) return pattern;
        try {
            return String.format(Locale.US, pattern, args);
        } catch (Throwable ignored) {
            return pattern;
        }
    }

    static String displayName(String code) {
        String normalized = normalizeCode(code);
        if (LANG_ZH_CN.equals(normalized)) return t("settings.lang_zh_cn", "简体中文");
        if (LANG_EN_US.equals(normalized)) return t("settings.lang_en_us", "English (US)");
        return t("settings.lang_system", "system default");
    }

    static String normalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) return LANG_SYSTEM;
        String lower = code.trim().toLowerCase(Locale.ROOT);
        if ("zh".equals(lower) || "zh-cn".equals(lower) || "zh_cn".equals(lower)
                || lower.startsWith("zh-hans")) {
            return LANG_ZH_CN;
        }
        if ("en".equals(lower) || "en-us".equals(lower) || "en_us".equals(lower)) {
            return LANG_EN_US;
        }
        return LANG_SYSTEM;
    }

    private static String resolveEffectiveLang(String code) {
        if (LANG_ZH_CN.equals(code)) return LANG_ZH_CN;
        if (LANG_EN_US.equals(code)) return LANG_EN_US;
        try {
            Locale locale = Locale.getDefault();
            String lang = locale != null ? locale.getLanguage() : "";
            if (lang != null && lang.toLowerCase(Locale.ROOT).startsWith("zh")) {
                return LANG_ZH_CN;
            }
        } catch (Throwable ignored) {
        }
        return LANG_EN_US;
    }

    private static void loadAssetInto(Context context, String path,
                                      java.util.Map<String, String> target) {
        try (InputStream stream = context.getAssets().open(path)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = stream.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            JSONObject json = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                String v = json.optString(k, "");
                if (!k.isEmpty() && !v.isEmpty()) {
                    target.put(k, v);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "i18n load failed: " + path, t);
        }
    }
}
