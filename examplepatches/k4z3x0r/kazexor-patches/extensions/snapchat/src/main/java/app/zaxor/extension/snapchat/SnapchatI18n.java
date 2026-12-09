// extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatI18n.java
package app.zaxor.extension.snapchat;

import app.zaxor.aurora.AuroraI18n;

public final class SnapchatI18n {
    private SnapchatI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(SnapchatSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(SnapchatSettings.getLanguage(), en, vi);
    }
}
