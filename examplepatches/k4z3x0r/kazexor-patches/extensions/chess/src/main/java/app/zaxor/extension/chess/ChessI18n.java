package app.zaxor.extension.chess;

import android.content.SharedPreferences;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Bilingual Vietnamese / English localization and diacritic-insensitive search helper for Chess X0R.
 */
public final class ChessI18n {
    public static final String PREF_LANGUAGE = "x0r_language";
    public static final String LANG_AUTO = "auto";
    public static final String LANG_VI = "vi";
    public static final String LANG_EN = "en";

    private ChessI18n() {}

    public static String getLanguageMode() {
        SharedPreferences prefs = Features.preferences();
        return prefs == null ? LANG_AUTO : prefs.getString(PREF_LANGUAGE, LANG_AUTO);
    }

    public static void setLanguageMode(String mode) {
        SharedPreferences prefs = Features.preferences();
        if (prefs == null) return;
        String safe = (LANG_VI.equals(mode) || LANG_EN.equals(mode)) ? mode : LANG_AUTO;
        prefs.edit().putString(PREF_LANGUAGE, safe).apply();
    }

    public static boolean isVietnamese() {
        String mode = getLanguageMode();
        if (LANG_VI.equals(mode)) return true;
        if (LANG_EN.equals(mode)) return false;
        Locale locale = Locale.getDefault();
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }

    public static String t(String vi, String en) {
        return isVietnamese() ? vi : en;
    }

    /**
     * Folds Vietnamese diacritics (including đ/Đ) and case for instant fuzzy/diacritic-free search.
     */
    public static String fold(String input) {
        if (input == null || input.isEmpty()) return "";
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK) {
                continue;
            }
            if (c == '\u0111' || c == '\u0110') {
                out.append('d');
            } else {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString();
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
