package app.patchlab.music.aidj;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Shared bilingual (ES/EN) UI localization helper for PatchLab YouTube Music & AI DJ.
 * Stores the user's explicit language preference (`"auto"`, `"en"`, `"es"`) under
 * `patchlab_music_prefs` key `"ui_language"` so both PatchLabMusicMenu and AI DJ share it.
 */
public final class DjI18n {
    private static final String MUSIC_PREFS_NAME = "patchlab_music_prefs";
    public static final String PREF_UI_LANGUAGE = "ui_language";

    private static volatile SharedPreferences prefs;
    private static volatile String cachedLang;

    private DjI18n() {}

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        if (prefs == null) {
            prefs = app.getSharedPreferences(MUSIC_PREFS_NAME, Context.MODE_PRIVATE);
        }
        cachedLang = normalize(prefs.getString(PREF_UI_LANGUAGE, "auto"));
    }

    private static SharedPreferences ensurePrefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method cur = at.getMethod("currentApplication");
            Application app = (Application) cur.invoke(null);
            if (app != null) {
                init(app);
                return prefs;
            }
        } catch (Throwable ignored) {}
        return prefs;
    }

    private static String normalize(String lang) {
        if ("es".equalsIgnoreCase(lang)) return "es";
        if ("en".equalsIgnoreCase(lang)) return "en";
        return "auto";
    }

    public static String getUiLanguage() {
        String c = cachedLang;
        if (c != null) return c;
        SharedPreferences p = ensurePrefs();
        String val = p != null ? normalize(p.getString(PREF_UI_LANGUAGE, "auto")) : "auto";
        cachedLang = val;
        return val;
    }

    public static void setUiLanguage(String lang) {
        String norm = normalize(lang);
        cachedLang = norm;
        SharedPreferences p = ensurePrefs();
        if (p != null) {
            p.edit().putString(PREF_UI_LANGUAGE, norm).apply();
        }
    }

    public static boolean isSpanish() {
        String lang = getUiLanguage();
        if ("es".equals(lang)) return true;
        if ("en".equals(lang)) return false;
        Locale loc = Locale.getDefault();
        return loc != null && "es".equalsIgnoreCase(loc.getLanguage());
    }

    public static boolean isEnglish() {
        return !isSpanish();
    }

    public static String t(String es, String en) {
        if (isSpanish()) {
            return es != null ? es : "";
        }
        if (en != null) return en;
        return es != null ? es : "";
    }

    public static String uiLanguageLabel(String lang) {
        if ("es".equalsIgnoreCase(lang)) return "Español";
        if ("en".equalsIgnoreCase(lang)) return "English";
        return t("Automático (sistema)", "Automatic (system)");
    }
}
