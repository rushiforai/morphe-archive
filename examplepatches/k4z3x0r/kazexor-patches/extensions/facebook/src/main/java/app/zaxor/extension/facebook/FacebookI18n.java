// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookI18n.java
// Java / Android API 26+ / Bilingual (Vietnamese / English) Runtime Language Helper for Facebook X0R

package app.zaxor.extension.facebook;

import app.zaxor.aurora.AuroraI18n;

public final class FacebookI18n {
    private FacebookI18n() {}

    public static boolean isVietnamese() {
        String lang = FacebookSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = FacebookSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String effectiveLang() {
        String lang = FacebookSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.resolveEffective(lang);
    }

    public static String t(String vi, String en) {
        String lang = FacebookSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }
}
