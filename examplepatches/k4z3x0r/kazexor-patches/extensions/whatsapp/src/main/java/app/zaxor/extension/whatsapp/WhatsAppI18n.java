// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppI18n.java
// Java / Android API 26+ / 53-language localization & diacritic-free search folding via AuroraI18n

package app.zaxor.extension.whatsapp;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class WhatsAppI18n {

    private WhatsAppI18n() {
    }

    public static boolean isVietnamese() {
        String pref = WhatsAppSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isVietnamese(pref);
    }

    public static String t(String en, String vi) {
        String pref = WhatsAppSettings.getLanguage();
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
