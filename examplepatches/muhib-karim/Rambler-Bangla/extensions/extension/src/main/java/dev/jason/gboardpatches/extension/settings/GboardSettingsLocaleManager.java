package dev.jason.gboardpatches.extension.settings;

import android.content.*;
import android.content.res.Configuration;
import android.os.Build;
import java.util.Locale;

public final class GboardSettingsLocaleManager {
    public static final String LANGUAGE_SYSTEM = "system", LANGUAGE_ENGLISH = "en", LANGUAGE_TRADITIONAL_CHINESE = "zh-Hant";
    private GboardSettingsLocaleManager() { }

    public static String readLanguagePreference(SharedPreferences prefs) {
        return prefs == null ? LANGUAGE_SYSTEM : normalizePreferenceValue(prefs.getString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, LANGUAGE_SYSTEM));
    }

    public static void writeLanguagePreference(Context ctx, String value) {
        if (ctx != null) GboardPatchesSettings.preferences(ctx).edit()
                .putString(GboardPatchesSettings.PREF_KEY_SETTINGS_UI_LANGUAGE, normalizePreferenceValue(value)).apply();
    }

    public static String[] supportedLanguageTags() { return GboardSettingsTextCatalog.supportedLanguageTags(); }

    public static String displayNameForLanguageTag(String tag) {
        if (tag == null || tag.isEmpty()) return "English";
        return switch (tag) {
            case "en" -> "English"; case "zh-Hant" -> "\u7e41\u9ad4\u4e2d\u6587"; case "zh-Hans" -> "\u7b80\u4f53\u4e2d\u6587";
            case "ja" -> "\u65e5\u672c\u8a9e"; case "ko" -> "\ud55c\uad6d\uc5b4"; case "es" -> "Espa\u00f1ol";
            case "pt-BR" -> "Portugu\u00eas (Brasil)"; case "ru" -> "\u0420\u0443\u0441\u0441\u043a\u0438\u0439"; case "de" -> "Deutsch";
            case "fr" -> "Fran\u00e7ais"; case "vi" -> "Ti\u1ebfng Vi\u1ec7t"; case "id" -> "Bahasa Indonesia"; case "tr" -> "T\u00fcrk\u00e7e";
            default -> {
                Locale loc = Locale.forLanguageTag(tag); String name = loc.getDisplayName(loc);
                yield name == null || name.isEmpty() ? tag : Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }
        };
    }

    public static String resolveEffectiveLanguageTag(String prefVal, Locale devLoc) {
        String norm = normalizePreferenceValue(prefVal);
        return LANGUAGE_SYSTEM.equals(norm) ? matchSupportedLocale(devLoc != null ? devLoc : Locale.getDefault()) : norm;
    }

    static String matchSupportedLanguageTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) return LANGUAGE_ENGLISH;
        return GboardSettingsTextCatalog.isSupportedLanguageTag(tag) ? tag : matchSupportedLocale(Locale.forLanguageTag(tag));
    }

    static String matchSupportedLocale(Locale locale) {
        if (locale == null) return LANGUAGE_ENGLISH;
        String lang = canonicalizeLanguage(locale.getLanguage()); if (lang.isEmpty()) return LANGUAGE_ENGLISH;
        if ("zh".equals(lang)) {
            String target = isTraditionalChinese(locale) ? LANGUAGE_TRADITIONAL_CHINESE : "zh-Hans";
            return GboardSettingsTextCatalog.isSupportedLanguageTag(target) ? target : LANGUAGE_ENGLISH;
        }
        String country = locale.getCountry();
        if (country != null && !country.isEmpty()) {
            String withRegion = lang + "-" + country.toUpperCase(Locale.ROOT);
            if (GboardSettingsTextCatalog.isSupportedLanguageTag(withRegion)) return withRegion;
        }
        if (GboardSettingsTextCatalog.isSupportedLanguageTag(lang)) return lang;
        String prefix = lang + "-";
        for (String t : GboardSettingsTextCatalog.supportedLanguageTags()) if (t.startsWith(prefix)) return t;
        return LANGUAGE_ENGLISH;
    }

    public static Context wrapContext(Context base) {
        if (base == null) return null;
        try {
            String tag = resolveEffectiveLanguageTag(readLanguagePreference(GboardPatchesSettings.preferences(base)), extractDeviceLocale(base));
            Locale locale = tag == null || LANGUAGE_ENGLISH.equals(tag) ? Locale.ENGLISH : Locale.forLanguageTag(tag);
            Configuration cfg = new Configuration(base.getResources().getConfiguration()); cfg.setLocale(locale);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) cfg.setLocales(new android.os.LocaleList(locale));
            return base.createConfigurationContext(cfg);
        } catch (Throwable ignored) { return base; }
    }

    @SuppressWarnings("deprecation")
    private static Locale extractDeviceLocale(Context ctx) {
        if (ctx == null || ctx.getResources() == null) return Locale.getDefault();
        Configuration cfg = ctx.getResources().getConfiguration(); if (cfg == null) return Locale.getDefault();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && cfg.getLocales() != null && !cfg.getLocales().isEmpty()) return cfg.getLocales().get(0);
        return cfg.locale != null ? cfg.locale : Locale.getDefault();
    }

    private static String canonicalizeLanguage(String l) {
        if (l == null) return ""; String lo = l.toLowerCase(Locale.ROOT);
        return "in".equals(lo) ? "id" : ("iw".equals(lo) ? "he" : ("ji".equals(lo) ? "yi" : lo));
    }

    private static boolean isTraditionalChinese(Locale loc) {
        if (loc == null || !"zh".equalsIgnoreCase(loc.getLanguage())) return false;
        String sc = loc.getScript(); if ("Hant".equalsIgnoreCase(sc)) return true; if ("Hans".equalsIgnoreCase(sc)) return false;
        String c = loc.getCountry(); return "TW".equalsIgnoreCase(c) || "HK".equalsIgnoreCase(c) || "MO".equalsIgnoreCase(c);
    }

    private static String normalizePreferenceValue(String v) {
        return v != null && !v.isEmpty() && !LANGUAGE_SYSTEM.equals(v) && GboardSettingsTextCatalog.isSupportedLanguageTag(v) ? v : LANGUAGE_SYSTEM;
    }
}
