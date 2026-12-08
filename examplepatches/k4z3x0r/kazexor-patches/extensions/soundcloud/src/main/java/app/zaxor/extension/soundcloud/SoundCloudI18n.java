// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudI18n.java
// Java / Android API 26+ / Bilingual VI/EN language resolver and diacritic-free normalizer

package app.zaxor.extension.soundcloud;

import app.zaxor.aurora.AuroraI18n;

public final class SoundCloudI18n {

    private SoundCloudI18n() {
    }

    public static boolean isVietnamese() {
        String lang = SoundCloudSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = SoundCloudSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String en, String vi) {
        String lang = SoundCloudSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    public static String foldForSearch(String raw) {
        return AuroraI18n.foldForSearch(raw);
    }
}
