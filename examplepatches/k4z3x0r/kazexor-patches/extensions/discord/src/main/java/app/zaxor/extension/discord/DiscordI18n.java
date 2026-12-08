// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordI18n.java
// Java / Android API 26+ / Bilingual VI/EN string helper for Discord X0R Aurora Hub

package app.zaxor.extension.discord;

import app.zaxor.aurora.AuroraI18n;

public final class DiscordI18n {
    private DiscordI18n() {
    }

    public static boolean isVietnamese() {
        String lang = DiscordSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = DiscordSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String t(String vi, String en) {
        String lang = DiscordSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }
}
