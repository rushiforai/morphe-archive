package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class NavigationLabelSizePatch {

    private static final int DEFAULT_PERCENT = 100;
    private static final int PERCENT = loadPercent();
    // Reddit's caption2 style, which the nav labels use.
    private static final float BASE_FONT_SP = 10f;
    private static final int OVERRIDE_STYLE_MASK_BITS = 0x2;
    private static final int OVERRIDE_TEXT_MASK_BITS = 0x800 | 0x2000;
    private static final int ELLIPSIS = 2;

    private NavigationLabelSizePatch() {}

    private static int loadPercent() {
        try {
            return BinocularsMods.getInt("navigation_label_size");
        } catch (Throwable ignored) {
            return DEFAULT_PERCENT;
        }
    }

    private static boolean isDefault() {
        return PERCENT == DEFAULT_PERCENT || PERCENT <= 0;
    }

    public static long labelFontSize(long original) {
        if (isDefault()) {
            return original;
        }
        try {
            return packSp(BASE_FONT_SP * PERCENT / 100f);
        } catch (Throwable ignored) {
            return original;
        }
    }

    public static int labelMask(int original) {
        if (isDefault()) {
            return original;
        }
        return original & ~OVERRIDE_STYLE_MASK_BITS;
    }

    public static boolean labelOverflowed(boolean original) {
        if (isDefault()) {
            return original;
        }
        return false;
    }

    public static int labelOverflow(int original) {
        if (isDefault()) {
            return original;
        }
        return ELLIPSIS;
    }

    public static int labelMaxLines(int original) {
        if (isDefault()) {
            return original;
        }
        return 1;
    }

    public static int labelTextMask(int original) {
        if (isDefault()) {
            return original;
        }
        return original & ~OVERRIDE_TEXT_MASK_BITS;
    }

    private static long packSp(float value) {
        return 0x100000000L | (Float.floatToRawIntBits(value) & 0xFFFFFFFFL);
    }
}
