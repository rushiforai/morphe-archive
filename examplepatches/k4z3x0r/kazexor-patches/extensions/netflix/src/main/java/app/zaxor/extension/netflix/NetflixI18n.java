// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixI18n.java
package app.zaxor.extension.netflix;

import java.text.Normalizer;
import java.util.Locale;

public final class NetflixI18n {

    public static final String LANG_AUTO = "auto";
    public static final String LANG_VI = "vi";
    public static final String LANG_EN = "en";

    private NetflixI18n() {
    }

    public static boolean isVietnamese() {
        String lang = NetflixSettings.getLanguage();
        if (LANG_VI.equals(lang)) {
            return true;
        }
        if (LANG_EN.equals(lang)) {
            return false;
        }
        Locale loc = Locale.getDefault();
        return loc != null && "vi".equalsIgnoreCase(loc.getLanguage());
    }

    public static String t(String vi, String en) {
        return isVietnamese() ? vi : en;
    }

    public static String fold(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        String replaced = input.replace('\u0111', 'd').replace('\u0110', 'D');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (Character.getType(c) != Character.NON_SPACING_MARK) {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }
}
