package app.zaxor.extension.maps;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Bilingual Vietnamese / English localization and accent-insensitive search helper
 * for Zaxor Google Maps Customization Hub.
 */
public final class MapsI18n {
    private static final String PREFS = "zaxor_maps_prefs";
    private static final String KEY_LANG = "ui_language"; // auto | vi | en

    public static final String LANG_AUTO = "auto";
    public static final String LANG_VI = "vi";
    public static final String LANG_EN = "en";

    private MapsI18n() {}

    public static String getLanguageMode(Context ctx) {
        if (ctx == null) return LANG_AUTO;
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String v = p.getString(KEY_LANG, LANG_AUTO);
        return (LANG_VI.equals(v) || LANG_EN.equals(v)) ? v : LANG_AUTO;
    }

    public static void setLanguageMode(Context ctx, String mode) {
        if (ctx == null) return;
        String clean = (LANG_VI.equals(mode) || LANG_EN.equals(mode)) ? mode : LANG_AUTO;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANG, clean).commit();
    }

    public static boolean isVietnamese(Context ctx) {
        String mode = getLanguageMode(ctx);
        if (LANG_VI.equals(mode)) return true;
        if (LANG_EN.equals(mode)) return false;
        Locale locale = (ctx != null && ctx.getResources() != null && ctx.getResources().getConfiguration() != null)
                ? ctx.getResources().getConfiguration().getLocales().get(0)
                : Locale.getDefault();
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }

    public static String t(Context ctx, String vi, String en) {
        return isVietnamese(ctx) ? vi : en;
    }

    /** Accent-insensitive, lowercase normalization supporting Vietnamese đ/Đ. */
    public static String normalizeSearch(String input) {
        if (input == null) return "";
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) continue;
            if (c == '\u0111' || c == '\u0110') {
                sb.append('d');
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString().trim();
    }
}
