/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-12-19.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches.font;

import android.annotation.SuppressLint;
import android.graphics.Typeface;
import android.os.Build;

import androidx.annotation.Nullable;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.shared.utils.Logger;

/**
 * Replaces the typefaces that the platform uses for text without a font of its own.
 * <p>
 * Most of the text of the apps, including the settings, does not use a bundled font. These typefaces are
 * not public API, so each one is replaced on its own, and any that can not be replaced keeps the system font.
 * The reads of {@link Typeface#DEFAULT} and the calls of {@link Typeface#create(String, int)} in the app
 * are redirected by the patch, as they can not be replaced here.
 */
@SuppressLint({"DiscouragedPrivateApi", "SoonBlockedPrivateApi", "PrivateApi"})
final class PlatformTypefaces {

    interface Provider {
        Typeface get(int weight, boolean italic);
    }

    private static final int THIN_WEIGHT = 100;
    private static final int LIGHT_WEIGHT = 300;
    private static final int REGULAR_WEIGHT = 400;
    private static final int MEDIUM_WEIGHT = 500;
    private static final int BOLD_WEIGHT = 700;
    private static final int BLACK_WEIGHT = 900;

    /**
     * Sans serif system font families and their weight.
     * Serif, monospace, emoji and other families keep their look.
     */
    private static final Map<String, Integer> SANS_SERIF_FAMILY_WEIGHTS = Map.of(
            "sans-serif", REGULAR_WEIGHT,
            "sans-serif-thin", THIN_WEIGHT,
            "sans-serif-light", LIGHT_WEIGHT,
            "sans-serif-medium", MEDIUM_WEIGHT,
            "sans-serif-black", BLACK_WEIGHT,
            "sans-serif-condensed", REGULAR_WEIGHT,
            "sans-serif-condensed-light", LIGHT_WEIGHT,
            "sans-serif-condensed-medium", MEDIUM_WEIGHT,
            "roboto", REGULAR_WEIGHT
    );

    private PlatformTypefaces() {
    }

    /**
     * @return The weight of a sans serif system font family, or 0 for any other family.
     */
    static int getSansSerifWeight(String lowerCaseFamily) {
        Integer weight = SANS_SERIF_FAMILY_WEIGHTS.get(lowerCaseFamily);
        return weight == null ? 0 : weight;
    }

    /**
     * Replaces every platform typeface that can be replaced.
     *
     * @return The font families that the system has, or null if they can not be read.
     */
    @Nullable
    static Set<String> replaceAll(Provider provider) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                HiddenApiBypass.addHiddenApiExemptions("Landroid/graphics/Typeface;");
            } catch (Throwable ex) {
                Logger.printInfo(() -> "Could not exempt the typeface class from the hidden API restrictions: " + ex);
            }
        }

        Set<String> families = replaceSystemFontMap(provider);
        replaceDefaultStyles(provider);
        replaceDefaultTypeface(provider.get(REGULAR_WEIGHT, false));
        return families;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    private static Set<String> replaceSystemFontMap(Provider provider) {
        try {
            Field field = Typeface.class.getDeclaredField("sSystemFontMap");
            field.setAccessible(true);
            Map<String, Typeface> map = (Map<String, Typeface>) field.get(null);
            if (map == null) {
                Logger.printInfo(() -> "System font map is null");
                return null;
            }

            Set<String> families = new HashSet<>(map.keySet());

            Map<String, Typeface> replacements = new HashMap<>();
            SANS_SERIF_FAMILY_WEIGHTS.forEach((family, weight) ->
                    replacements.put(family, provider.get(weight, false)));
            try {
                map.putAll(replacements);
            } catch (UnsupportedOperationException ex) {
                // Some Android versions use an unmodifiable map.
                Map<String, Typeface> copy = new HashMap<>(map);
                copy.putAll(replacements);
                field.set(null, copy);
            }
            Logger.printDebug(() -> "Replaced system font map families");
            return families;
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not replace system font map", ex);
            return null;
        }
    }

    private static void replaceDefaultStyles(Provider provider) {
        try {
            Field field = Typeface.class.getDeclaredField("sDefaults");
            field.setAccessible(true);
            Typeface[] defaults = (Typeface[]) field.get(null);
            if (defaults == null) {
                Logger.printInfo(() -> "Default typefaces are null");
                return;
            }

            // Index is the typeface style: normal, bold, italic, bold italic.
            for (int style = 0; style < defaults.length; style++) {
                final boolean isBold = (style & Typeface.BOLD) != 0;
                final boolean isItalic = (style & Typeface.ITALIC) != 0;
                defaults[style] = provider.get(isBold ? BOLD_WEIGHT : REGULAR_WEIGHT, isItalic);
            }
            Logger.printDebug(() -> "Replaced default typefaces");
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not replace default typefaces", ex);
        }
    }

    /**
     * Text without any typeface, such as text drawn with a new paint, uses the default typeface
     * of the system, which is not one of the fields of {@link Typeface}.
     */
    private static void replaceDefaultTypeface(Typeface typeface) {
        try {
            Method method = Typeface.class.getDeclaredMethod("setDefault", Typeface.class);
            method.setAccessible(true);
            method.invoke(null, typeface);
            Logger.printDebug(() -> "Replaced default typeface");
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not replace default typeface", ex);
        }
    }
}
