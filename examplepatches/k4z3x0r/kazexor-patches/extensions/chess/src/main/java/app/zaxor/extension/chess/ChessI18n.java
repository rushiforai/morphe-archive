package app.zaxor.extension.chess;

import android.content.SharedPreferences;

import app.zaxor.aurora.AuroraI18n;

/**
 * Trilingual Vietnamese / Turkish / English localization and diacritic-insensitive search helper for Chess X0R.
 */
public final class ChessI18n {
    public static final String PREF_LANGUAGE = "x0r_language";
    public static final String LANG_AUTO = "auto";
    public static final String LANG_VI = "vi";
    public static final String LANG_TR = "tr";
    public static final String LANG_EN = "en";

    private ChessI18n() {}

    public static String getLanguageMode() {
        SharedPreferences prefs = Features.preferences();
        String raw = prefs == null ? LANG_AUTO : prefs.getString(PREF_LANGUAGE, LANG_AUTO);
        return AuroraI18n.normalizeMode(raw);
    }

    public static void setLanguageMode(String mode) {
        String safe = AuroraI18n.normalizeMode(mode);
        AuroraI18n.syncActiveLanguageMode(safe);
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        prefs.edit().putString(PREF_LANGUAGE, safe).apply();
    }

    public static boolean isVietnamese() {
        String mode = getLanguageMode();
        AuroraI18n.syncActiveLanguageMode(mode);
        return AuroraI18n.isVietnamese(mode);
    }

    public static boolean isTurkish() {
        String mode = getLanguageMode();
        AuroraI18n.syncActiveLanguageMode(mode);
        return AuroraI18n.isTurkish(mode);
    }

    public static String t(String vi, String en) {
        String mode = getLanguageMode();
        AuroraI18n.syncActiveLanguageMode(mode);
        return AuroraI18n.selectEnViOrTr(mode, en, vi);
    }

    /**
     * Folds Vietnamese & Turkish diacritics (including đ/Đ and ı/İ) and case for instant search.
     */
    public static String fold(String input) {
        return AuroraI18n.foldForSearch(input);
    }

    public static boolean matches(String query, String... fields) {
        String q = fold(query).trim();
        if (q.isEmpty()) return true;
        String[] tokens = q.split("\\s+");
        StringBuilder combined = new StringBuilder();
        for (String f : fields) {
            if (f != null && !f.isEmpty()) {
                if (combined.length() > 0) combined.append(' ');
                combined.append(fold(f));
            }
        }
        String hay = combined.toString();
        for (String token : tokens) {
            if (!hay.contains(token)) return false;
        }
        return true;
    }
}
