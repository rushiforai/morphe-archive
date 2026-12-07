package me.toidicakhia.extension.locket;

import android.graphics.Typeface;

/** Replaces Locket's bundled font families with a system font when selected. */
public final class LocketFonts {

    private LocketFonts() {
    }

    /**
     * Called from React Native's font loader. Returning null keeps the stock
     * family so the switch only affects the request when a font is selected.
     */
    public static Typeface override(int style) {
        if (!LocketSettings.isCustomFontActive()) {
            return null;
        }
        try {
            return Typeface.create(LocketSettings.getCustomFont(), style);
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
