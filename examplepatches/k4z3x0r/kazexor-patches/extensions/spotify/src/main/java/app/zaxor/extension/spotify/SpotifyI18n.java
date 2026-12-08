// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyI18n.java
// Java / Android API 26+ / Bilingual VI/EN language resolver and diacritic-free normalizer

package app.zaxor.extension.spotify;

import app.zaxor.aurora.AuroraI18n;

public final class SpotifyI18n {

    private SpotifyI18n() {
    }

    public static boolean isVietnamese() {
        String lang = SpotifySettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = SpotifySettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String en, String vi) {
        String lang = SpotifySettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    /** Strips Vietnamese & Turkish diacritics (including đ/Đ and ı/İ) and lowercases text for search. */
    public static String foldForSearch(String raw) {
        return AuroraI18n.foldForSearch(raw);
    }
}
