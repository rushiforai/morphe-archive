package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import java.util.Locale;

public final class GboardSettingsText {
    private static final String LANGUAGE_ENGLISH = "en", LANGUAGE_TRADITIONAL_CHINESE = "zh-Hant";
    private GboardSettingsText() { }

    public static String get(Context c, int resId) {
        String lang = resolveLanguageTag(c), stable = formatTemplate(lang, GboardSettingsTextCatalog.template(resId, lang));
        return stable != null ? stable : requireContext(c).getString(resId);
    }
    public static String format(Context c, int resId, Object... args) {
        String lang = resolveLanguageTag(c), stable = formatTemplate(lang, GboardSettingsTextCatalog.template(resId, lang), args);
        return stable != null ? stable : requireContext(c).getString(resId, args);
    }
    public static String quantity(Context c, int resId, int quantity) {
        String lang = resolveLanguageTag(c), stable = formatTemplate(lang, GboardSettingsTextCatalog.quantityTemplate(resId, lang, quantity), quantity);
        return stable != null ? stable : requireContext(c).getResources().getQuantityString(resId, quantity, quantity);
    }
    public static String languageTag(Context c) { return resolveLanguageTag(c); }
    public static String getInLanguage(int resId, String tag) { return GboardSettingsTextCatalog.template(resId, normalizeLanguageTag(tag)); }
    public static String packagedOrDefault(Context c, int resId, String fb) {
        try { String t = GboardSettingsTextCatalog.template(resId, resolveLanguageTag(c)); return t == null || t.isEmpty() ? fb : t; }
        catch (Throwable ignored) { return fb; }
    }
    static String resolveStableTextForTesting(int resId, String tag, Object... args) {
        String n = normalizeLanguageTag(tag); return formatTemplate(n, GboardSettingsTextCatalog.template(resId, n), args);
    }
    static String resolveStableQuantityForTesting(int resId, String tag, int qty) {
        String n = normalizeLanguageTag(tag); return formatTemplate(n, GboardSettingsTextCatalog.quantityTemplate(resId, n, qty), qty);
    }

    private static String formatTemplate(String tag, String tmpl, Object... args) {
        if (tmpl == null) return null; if (args == null || args.length == 0) return tmpl;
        Locale loc = LANGUAGE_ENGLISH.equals(tag) || tag == null || tag.isEmpty() ? Locale.US
                : (LANGUAGE_TRADITIONAL_CHINESE.equals(tag) ? Locale.TRADITIONAL_CHINESE : Locale.forLanguageTag(tag));
        return String.format(loc, tmpl, args);
    }
    private static String resolveLanguageTag(Context c) {
        Locale loc = extractLocale(c);
        if (c != null) try {
            return GboardSettingsLocaleManager.resolveEffectiveLanguageTag(GboardSettingsLocaleManager.readLanguagePreference(GboardPatchesSettings.preferences(c)), loc);
        } catch (Throwable ignored) {}
        return GboardSettingsLocaleManager.matchSupportedLocale(loc);
    }
    @SuppressWarnings("deprecation")
    private static Locale extractLocale(Context c) {
        if (c == null) return Locale.getDefault();
        try {
            if (c.getResources() == null) return Locale.getDefault();
            Configuration cfg = c.getResources().getConfiguration(); if (cfg == null) return Locale.getDefault();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && cfg.getLocales() != null && !cfg.getLocales().isEmpty()) {
                Locale l = cfg.getLocales().get(0); return l != null ? l : Locale.getDefault();
            }
            return cfg.locale != null ? cfg.locale : Locale.getDefault();
        } catch (Throwable ignored) { return Locale.getDefault(); }
    }
    private static String normalizeLanguageTag(String tag) { return GboardSettingsLocaleManager.matchSupportedLanguageTag(tag); }
    private static Context requireContext(Context c) { if (c == null) throw new IllegalStateException("Context required for Gboard settings text lookup."); return c; }
}
