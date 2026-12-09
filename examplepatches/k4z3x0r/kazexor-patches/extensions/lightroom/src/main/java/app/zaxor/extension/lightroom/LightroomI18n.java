// extensions/lightroom/src/main/java/app/zaxor/extension/lightroom/LightroomI18n.java
package app.zaxor.extension.lightroom;

import app.zaxor.aurora.AuroraI18n;

public final class LightroomI18n {
    private LightroomI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(LightroomSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(LightroomSettings.getLanguage(), en, vi);
    }
}
