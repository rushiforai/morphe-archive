// extensions/vsco/src/main/java/app/zaxor/extension/vsco/VscoI18n.java
package app.zaxor.extension.vsco;

import app.zaxor.aurora.AuroraI18n;

public final class VscoI18n {
    private VscoI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(VscoSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(VscoSettings.getLanguage(), en, vi);
    }
}
