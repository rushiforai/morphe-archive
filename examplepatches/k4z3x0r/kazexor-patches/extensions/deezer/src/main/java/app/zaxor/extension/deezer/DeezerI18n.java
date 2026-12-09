// extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerI18n.java
package app.zaxor.extension.deezer;

import app.zaxor.aurora.AuroraI18n;

public final class DeezerI18n {
    private DeezerI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(DeezerSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(DeezerSettings.getLanguage(), en, vi);
    }
}
