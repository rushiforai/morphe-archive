// extensions/pinterest/src/main/java/app/zaxor/extension/pinterest/PinterestI18n.java
package app.zaxor.extension.pinterest;

import app.zaxor.aurora.AuroraI18n;

public final class PinterestI18n {
    private PinterestI18n() {}

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(PinterestSettings.getLanguage());
    }

    public static String t(String en, String vi) {
        return AuroraI18n.selectEnViOrTr(PinterestSettings.getLanguage(), en, vi);
    }
}
