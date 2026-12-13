package me.toidicakhia.extension.locket;

import android.graphics.Typeface;

/** Replaces Locket's bundled font families with a system font when selected. */
@SuppressWarnings("unused")
public final class LocketFonts {

    private LocketFonts() {
    }

    /**
     * Native (2.2.3) entry point called from the Compose resource-font
     * resolver. When a custom font is selected, returns a system Typeface
     * for the requested weight instead of the bundled font; otherwise null
     * keeps the stock resolution. The font object is the app's flattened
     * ResourceFont (weight in field `b`), handled reflectively.
     */
    public static Typeface overrideForResource(Object resourceFont) {
        if (resourceFont == null || !LocketSettings.isCustomFontActive()) {
            return null;
        }
        int style = Typeface.NORMAL;
        try {
            java.lang.reflect.Field weightField = resourceFont.getClass().getDeclaredField("b");
            weightField.setAccessible(true);
            Object weight = weightField.get(resourceFont);
            java.lang.reflect.Field valueField = weight.getClass().getDeclaredField("a");
            valueField.setAccessible(true);
            Object value = valueField.get(weight);
            if (value instanceof Number && ((Number) value).intValue() >= 600) {
                style = Typeface.BOLD;
            }
        } catch (Throwable ignored) {
            // Fall through with the normal style.
        }
        try {
            return Typeface.create(LocketSettings.getCustomFont(), style);
        } catch (RuntimeException ignored) {
            return null;
        }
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
