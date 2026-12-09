// extensions/kinemaster/src/main/java/app/zaxor/extension/kinemaster/KineMasterI18n.java
package app.zaxor.extension.kinemaster;

import app.zaxor.aurora.AuroraI18n;

public final class KineMasterI18n {
    private KineMasterI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(KineMasterSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(KineMasterSettings.getLanguage(), en, vi);
    }
}
