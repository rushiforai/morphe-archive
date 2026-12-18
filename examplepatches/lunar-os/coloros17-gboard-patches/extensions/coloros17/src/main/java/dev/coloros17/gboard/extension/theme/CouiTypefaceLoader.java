package dev.coloros17.gboard.extension.theme;

import android.graphics.Typeface;
import android.os.Build;

import java.io.File;

/**
 * Loads the ColorOS system variable font (One Sans / OPlus Sans) from /system/fonts/,
 * with graceful fallback to system sans-serif on non-OPPO devices.
 */
public final class CouiTypefaceLoader {
    private static final String[] PREFERRED_FONTS = {
            "/system/fonts/OPSans-En-Regular.ttf",
            "/system/fonts/SysSans-En-Regular.ttf",
            "/system/fonts/SysFont-Regular.ttf"
    };

    private static volatile boolean initialized;
    private static volatile Typeface keyRegular;
    private static volatile Typeface uiMedium;
    private static volatile Typeface uiSemiBold;

    private CouiTypefaceLoader() {
    }

    public static Typeface getKeyTypeface() {
        ensureLoaded();
        return keyRegular;
    }

    public static Typeface getUiMedium() {
        ensureLoaded();
        return uiMedium;
    }

    public static Typeface getUiSemiBold() {
        ensureLoaded();
        return uiSemiBold;
    }

    private static void ensureLoaded() {
        if (initialized) return;
        synchronized (CouiTypefaceLoader.class) {
            if (initialized) return;
            File fontFile = null;
            for (String path : PREFERRED_FONTS) {
                File f = new File(path);
                if (f.exists() && f.canRead()) {
                    fontFile = f;
                    break;
                }
            }

            if (fontFile != null) {
                keyRegular = buildWithWeight(fontFile, 440, Typeface.NORMAL);
                uiMedium = buildWithWeight(fontFile, 500, Typeface.NORMAL);
                uiSemiBold = buildWithWeight(fontFile, 600, Typeface.BOLD);
            }

            if (keyRegular == null) {
                keyRegular = createNamedFallback("op-sans-en", "sys-sans-en", Typeface.NORMAL);
            }
            if (uiMedium == null) {
                uiMedium = createNamedFallback("sans-en-medium", "sans-serif-medium", Typeface.NORMAL);
            }
            if (uiSemiBold == null) {
                uiSemiBold = createNamedFallback("sans-en-semibold", "sans-serif-medium", Typeface.BOLD);
            }
            initialized = true;
        }
    }

    private static Typeface buildWithWeight(File file, int weight, int fallbackStyle) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Typeface tf = new Typeface.Builder(file)
                        .setFontVariationSettings("'wght' " + weight)
                        .build();
                if (tf != null) {
                    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                            ? Typeface.create(tf, weight, false)
                            : tf;
                }
            }
            return Typeface.createFromFile(file);
        } catch (Throwable ignored) {
            try {
                return Typeface.createFromFile(file);
            } catch (Throwable ignored2) {
                return Typeface.create("sans-serif", fallbackStyle);
            }
        }
    }

    private static Typeface createNamedFallback(String primary, String secondary, int style) {
        try {
            Typeface tf = Typeface.create(primary, style);
            if (tf != null) return tf;
        } catch (Throwable ignored) {
        }
        try {
            return Typeface.create(secondary, style);
        } catch (Throwable ignored) {
            return Typeface.DEFAULT;
        }
    }
}
