// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderI18n.java
// Java / Android API 26+ / Instant Vietnamese/English localization & diacritic-free search folding

package app.zaxor.extension.tinder;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class TinderI18n {

    private TinderI18n() {
    }

    public static boolean isVietnamese() {
        String pref = TinderSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isVietnamese(pref);
    }

    public static boolean isTurkish() {
        String pref = TinderSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isTurkish(pref);
    }

    public static String t(String en, String vi) {
        String pref = TinderSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.selectEnViOrTr(pref, en, vi);
    }

    /**
     * Folds Vietnamese & Turkish diacritics (including đ/Đ and ı/İ) and lowercases text for search.
     */
    public static String foldForSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }

    public static boolean matchesQuery(String foldedQuery, String... fields) {
        if (foldedQuery == null || foldedQuery.isEmpty()) return true;
        for (String field : fields) {
            if (field != null && foldForSearch(field).contains(foldedQuery)) {
                return true;
            }
        }
        return false;
    }
}
