// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteI18n.java
package app.zaxor.extension.tiktoklite;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class TikTokLiteI18n {
    private TikTokLiteI18n() {}

    public static boolean isVietnamese() {
        String pref = TikTokLiteSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isVietnamese(pref);
    }

    public static String t(String en, String vi) {
        String pref = TikTokLiteSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.selectEnViOrTr(pref, en, vi);
    }
}
