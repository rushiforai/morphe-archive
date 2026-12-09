// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutI18n.java
// Java / Android API 26+ / Multilingual localization helper delegating to AuroraI18n (53 languages + 4 RTL)

package app.zaxor.extension.capcut;

import java.util.Locale;

import app.zaxor.aurora.AuroraI18n;

public final class CapCutI18n {
    private CapCutI18n() { }

    public static boolean isVietnamese() {
        String lang = CapCutSettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang)) return true;
        if ("en".equalsIgnoreCase(lang) || "tr".equalsIgnoreCase(lang)) return false;
        String eff = AuroraI18n.resolveEffective(lang);
        if ("vi".equals(eff)) return true;
        if (!"auto".equals(lang)) return false;
        try {
            return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String t(String en, String vi) {
        String eff = AuroraI18n.resolveEffective(CapCutSettings.getLanguage());
        if ("tr".equals(eff)) {
            return AuroraI18n.selectEnViOrTr(eff, en, vi);
        }
        return "vi".equals(eff) ? vi : en;
    }
}
