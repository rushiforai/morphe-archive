package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;

/** Runtime localization backed by JSON dictionaries in assets/harpy_i18n/. */
final class HarpyI18n {

    private static final String TAG = "F4THarpy";

    static final String LANG_SYSTEM = "system";
    static final String LANG_EN_US = "en-US";
    static final String LANG_ZH_CN = "zh-CN";
    static final String LANG_ZH_TW = "zh-TW";
    static final String LANG_ZH_HK = "zh-HK";
    static final String LANG_JA = "ja";
    static final String LANG_KO = "ko";
    static final String LANG_ES = "es";
    static final String LANG_PT_BR = "pt-BR";
    static final String LANG_RU = "ru";
    static final String LANG_DE = "de";
    static final String LANG_FR = "fr";
    static final String LANG_ID = "id";
    static final String LANG_TR = "tr";
    static final String LANG_VI = "vi";
    static final String LANG_TH = "th";
    static final String LANG_PL = "pl";
    static final String LANG_IT = "it";
    static final String LANG_UK = "uk";

    static final String[] ALL_OPTION_CODES = {
            LANG_SYSTEM,
            LANG_EN_US,
            LANG_ZH_CN,
            LANG_ZH_TW,
            LANG_ZH_HK,
            LANG_JA,
            LANG_KO,
            LANG_ES,
            LANG_PT_BR,
            LANG_RU,
            LANG_DE,
            LANG_FR,
            LANG_ID,
            LANG_TR,
            LANG_VI,
            LANG_TH,
            LANG_PL,
            LANG_IT,
            LANG_UK,
    };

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

    static boolean isRtl() {
        if (isRtlLangCode(configuredLang)) return true;
        if (!LANG_SYSTEM.equals(configuredLang)) return false;
        try {
            Locale locale = Locale.getDefault();
            if (locale == null) return false;
            if (TextUtils.getLayoutDirectionFromLocale(locale) == View.LAYOUT_DIRECTION_RTL) {
                return true;
            }
            return isRtlLangCode(locale.getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    static int layoutDirection() {
        return isRtl() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR;
    }

    static void applyLayoutDirection(View view) {
        if (view == null) return;
        try {
            view.setLayoutDirection(layoutDirection());
        } catch (Throwable ignored) {
        }
    }

    private static boolean isRtlLangCode(String code) {
        if (code == null || code.isEmpty()) return false;
        String lower = code.trim().replace('_', '-').toLowerCase(Locale.ROOT);
        int dash = lower.indexOf('-');
        String base = dash > 0 ? lower.substring(0, dash) : lower;
        return "ar".equals(base) || "fa".equals(base) || "he".equals(base)
                || "iw".equals(base) || "ur".equals(base) || "yi".equals(base)
                || "ps".equals(base) || "sd".equals(base) || "ug".equals(base);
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
        if (LANG_EN_US.equals(normalized)) return "English (US)";
        if (LANG_ZH_CN.equals(normalized)) return "简体中文";
        if (LANG_ZH_TW.equals(normalized)) return "繁體中文（台灣）";
        if (LANG_ZH_HK.equals(normalized)) return "繁體中文（香港）";
        if (LANG_JA.equals(normalized)) return "日本語";
        if (LANG_KO.equals(normalized)) return "한국어";
        if (LANG_ES.equals(normalized)) return "Español";
        if (LANG_PT_BR.equals(normalized)) return "Português (Brasil)";
        if (LANG_RU.equals(normalized)) return "Русский";
        if (LANG_DE.equals(normalized)) return "Deutsch";
        if (LANG_FR.equals(normalized)) return "Français";
        if (LANG_ID.equals(normalized)) return "Bahasa Indonesia";
        if (LANG_TR.equals(normalized)) return "Türkçe";
        if (LANG_VI.equals(normalized)) return "Tiếng Việt";
        if (LANG_TH.equals(normalized)) return "ไทย";
        if (LANG_PL.equals(normalized)) return "Polski";
        if (LANG_IT.equals(normalized)) return "Italiano";
        if (LANG_UK.equals(normalized)) return "Українська";
        return t("settings.lang_system", "system default");
    }

    static String normalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) return LANG_SYSTEM;
        String lower = code.trim().replace('_', '-').toLowerCase(Locale.ROOT);
        if (LANG_SYSTEM.equals(lower)) return LANG_SYSTEM;
        if (lower.startsWith("zh-hk") || lower.startsWith("zh-mo")
                || lower.startsWith("zh-hant-hk") || lower.startsWith("zh-hant-mo")) {
            return LANG_ZH_HK;
        }
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hant")) {
            return LANG_ZH_TW;
        }
        if ("zh".equals(lower) || lower.startsWith("zh-cn") || lower.startsWith("zh-sg")
                || lower.startsWith("zh-hans")) {
            return LANG_ZH_CN;
        }
        if ("en".equals(lower) || lower.startsWith("en-")) return LANG_EN_US;
        if ("ja".equals(lower) || lower.startsWith("ja-")) return LANG_JA;
        if ("ko".equals(lower) || lower.startsWith("ko-")) return LANG_KO;
        if ("es".equals(lower) || lower.startsWith("es-")) return LANG_ES;
        if ("pt".equals(lower) || lower.startsWith("pt-")) return LANG_PT_BR;
        if ("ru".equals(lower) || lower.startsWith("ru-")) return LANG_RU;
        if ("de".equals(lower) || lower.startsWith("de-")) return LANG_DE;
        if ("fr".equals(lower) || lower.startsWith("fr-")) return LANG_FR;
        if ("id".equals(lower) || lower.startsWith("id-")
                || "in".equals(lower) || lower.startsWith("in-")) {
            return LANG_ID;
        }
        if ("tr".equals(lower) || lower.startsWith("tr-")) return LANG_TR;
        if ("vi".equals(lower) || lower.startsWith("vi-")) return LANG_VI;
        if ("th".equals(lower) || lower.startsWith("th-")) return LANG_TH;
        if ("pl".equals(lower) || lower.startsWith("pl-")) return LANG_PL;
        if ("it".equals(lower) || lower.startsWith("it-")) return LANG_IT;
        if ("uk".equals(lower) || lower.startsWith("uk-")) return LANG_UK;
        return LANG_SYSTEM;
    }

    private static String resolveEffectiveLang(String code) {
        if (!LANG_SYSTEM.equals(code)) {
            return code;
        }
        try {
            Locale locale = Locale.getDefault();
            if (locale == null) return LANG_EN_US;
            String lang = locale.getLanguage() != null
                    ? locale.getLanguage().toLowerCase(Locale.ROOT) : "";
            String script = locale.getScript() != null ? locale.getScript() : "";
            String country = locale.getCountry() != null
                    ? locale.getCountry().toUpperCase(Locale.ROOT) : "";
            if ("zh".equals(lang)) {
                if ("HK".equals(country) || "MO".equals(country)) {
                    return LANG_ZH_HK;
                }
                if ("TW".equals(country) || "Hant".equalsIgnoreCase(script)) {
                    return LANG_ZH_TW;
                }
                return LANG_ZH_CN;
            }
            if ("ja".equals(lang)) return LANG_JA;
            if ("ko".equals(lang)) return LANG_KO;
            if ("es".equals(lang)) return LANG_ES;
            if ("pt".equals(lang)) return LANG_PT_BR;
            if ("ru".equals(lang)) return LANG_RU;
            if ("de".equals(lang)) return LANG_DE;
            if ("fr".equals(lang)) return LANG_FR;
            if ("id".equals(lang) || "in".equals(lang)) return LANG_ID;
            if ("tr".equals(lang)) return LANG_TR;
            if ("vi".equals(lang)) return LANG_VI;
            if ("th".equals(lang)) return LANG_TH;
            if ("pl".equals(lang)) return LANG_PL;
            if ("it".equals(lang)) return LANG_IT;
            if ("uk".equals(lang)) return LANG_UK;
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
