// extensions/alightmotion/src/main/java/app/zaxor/extension/alightmotion/AlightMotionI18n.java
package app.zaxor.extension.alightmotion;

import app.zaxor.aurora.AuroraI18n;

public final class AlightMotionI18n {
    private AlightMotionI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AlightMotionSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(AlightMotionSettings.getLanguage(), en, vi);
    }
}
