// extensions/brave/src/main/java/app/zaxor/extension/brave/BraveI18n.java
// Java / Android API 26+ / 96-language localization & diacritic-free search via AuroraI18n

package app.zaxor.extension.brave;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class BraveI18n {

    private BraveI18n() {
    }

    public static boolean isVietnamese() {
        String pref = BraveSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isVietnamese(pref);
    }

    public static String t(String en, String vi) {
        String pref = BraveSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.selectEnViOrTr(pref, en, vi);
    }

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
