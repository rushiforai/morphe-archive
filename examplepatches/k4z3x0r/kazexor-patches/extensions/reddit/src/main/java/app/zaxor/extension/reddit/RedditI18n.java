// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditI18n.java
// Java / Android API 26+ / 96-language + 9-RTL Aurora localization facade for Reddit X0R

package app.zaxor.extension.reddit;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class RedditI18n {

    private RedditI18n() {
    }

    public static boolean isVietnamese() {
        String pref = RedditSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.isVietnamese(pref);
    }

    public static String t(String en, String vi) {
        String pref = RedditSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(pref);
        return AuroraI18n.selectEnViOrTr(pref, en, vi);
    }

    public static String foldForSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }
}
