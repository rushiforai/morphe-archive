// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudI18n.java
// Java / Android API 26+ / Bilingual VI/EN language resolver and diacritic-free normalizer

package app.zaxor.extension.soundcloud;

import java.text.Normalizer;
import java.util.Locale;

public final class SoundCloudI18n {

    private SoundCloudI18n() {
    }

    public static boolean isVietnamese() {
        String lang = SoundCloudSettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang)) {
            return true;
        }
        if ("en".equalsIgnoreCase(lang)) {
            return false;
        }
        Locale locale = Locale.getDefault();
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }

    public static String t(String en, String vi) {
        return isVietnamese() ? vi : en;
    }

    public static String foldForSearch(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String norm = Normalizer.normalize(raw, Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            char c = norm.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            if (c == 'đ' || c == 'Đ') {
                out.append('d');
            } else {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString();
    }
}
