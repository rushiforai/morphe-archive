package app.zaxor.extension.instagram;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Bilingual Vietnamese / English localization helper with diacritic-insensitive search folding.
 */
public final class InstagramI18n {
    private static final String COMBINING_MARKS = "\\p{InCombiningDiacriticalMarks}+";

    private InstagramI18n() {
    }

    public static boolean isVietnamese() {
        String lang = InstagramSettings.getLanguage();
        if ("vi".equals(lang)) {
            return true;
        }
        if ("en".equals(lang)) {
            return false;
        }
        Locale def = Locale.getDefault();
        return def != null && "vi".equalsIgnoreCase(def.getLanguage());
    }

    public static String t(String vi, String en) {
        return isVietnamese() ? vi : en;
    }

    /**
     * Folds Vietnamese diacritics (including d-bar) and lowercases for instant diacritic-free search.
     */
    public static String fold(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String replaced = input
                .replace('\u0111', 'd')
                .replace('\u0110', 'D');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        return normalized.replaceAll(COMBINING_MARKS, "").toLowerCase(Locale.US);
    }

    public static boolean containsFolded(String haystack, String foldedNeedle) {
        if (foldedNeedle == null || foldedNeedle.isEmpty()) {
            return true;
        }
        if (haystack == null || haystack.isEmpty()) {
            return false;
        }
        return fold(haystack).contains(foldedNeedle);
    }
}
