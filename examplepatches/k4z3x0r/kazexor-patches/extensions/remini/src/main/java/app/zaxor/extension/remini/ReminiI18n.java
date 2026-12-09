// extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiI18n.java
package app.zaxor.extension.remini;

import app.zaxor.aurora.AuroraI18n;

public final class ReminiI18n {
    private ReminiI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(ReminiSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(ReminiSettings.getLanguage(), en, vi);
    }
}
