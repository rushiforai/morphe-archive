// extensions/inshot/src/main/java/app/zaxor/extension/inshot/InShotI18n.java
package app.zaxor.extension.inshot;

import app.zaxor.aurora.AuroraI18n;

public final class InShotI18n {
    private InShotI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(InShotSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(InShotSettings.getLanguage(), en, vi);
    }
}
