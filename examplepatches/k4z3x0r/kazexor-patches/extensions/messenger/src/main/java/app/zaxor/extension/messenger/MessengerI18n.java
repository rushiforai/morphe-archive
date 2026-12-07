package app.zaxor.extension.messenger;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Bilingual Vietnamese / English localization + diacritic-insensitive search folding.
 */
public final class MessengerI18n {
    private MessengerI18n() {}

    public static boolean isVietnamese() {
        String lang = MessengerSettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang)) return true;
        if ("en".equalsIgnoreCase(lang)) return false;
        Locale locale = Locale.getDefault();
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }

    public static String t(String vi, String en) {
        return isVietnamese() ? vi : en;
    }

    /**
     * Strips Vietnamese diacritics (including đ/Đ) and lowercases for live search.
     */
    public static String fold(String input) {
        if (input == null || input.isEmpty()) return "";
        String replaced = input.replace('đ', 'd').replace('Đ', 'd');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            int type = Character.getType(c);
            if (type != Character.NON_SPACING_MARK
                    && type != Character.COMBINING_SPACING_MARK
                    && type != Character.ENCLOSING_MARK) {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
