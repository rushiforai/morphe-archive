/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Inspired by Morphe's Custom font patch:
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches.font;

import android.graphics.Typeface;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Creates the weights of the custom font.
 * <p>
 * A variable font with a weight axis gets the exact weight that is asked for. A font file with one fixed
 * weight is used for every weight, and the platform adds bold when a bold weight is asked for.
 */
final class CustomFontTypefaces {
    static final int MIN_WEIGHT = 1;
    static final int MAX_WEIGHT = 1000;
    static final int DEFAULT_WEIGHT = 400;
    static final int SEMI_BOLD_WEIGHT = 600;

    private final File file;
    private final CustomFontFile.Info info;
    private final Typeface base;
    private final Map<Integer, Typeface> cache = new ConcurrentHashMap<>();

    private CustomFontTypefaces(File file, CustomFontFile.Info info, Typeface base) {
        this.file = file;
        this.info = info;
        this.base = base;
    }

    /**
     * @return If the platform can use the font file.
     */
    static boolean canLoad(File file) {
        return loadBase(file) != null;
    }

    @Nullable
    private static Typeface loadBase(File file) {
        try {
            // Returns null if the platform can not read the font.
            return new Typeface.Builder(file).build();
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not load font file: " + file, ex);
            return null;
        }
    }

    /**
     * @return The font, or null if the file is not a font that the platform can use.
     */
    @Nullable
    static CustomFontTypefaces load(File file) {
        CustomFontFile.Info info = CustomFontFile.inspect(file);
        if (info == null) {
            return null;
        }

        Typeface base = loadBase(file);
        return base == null ? null : new CustomFontTypefaces(file, info, base);
    }

    Typeface get(int requestedWeight, boolean italic) {
        final int weight = requestedWeight < MIN_WEIGHT || requestedWeight > MAX_WEIGHT
                ? DEFAULT_WEIGHT
                : requestedWeight;

        final int key = (weight << 1) | (italic ? 1 : 0);
        return cache.computeIfAbsent(key, ignored -> create(weight, italic));
    }

    /**
     * @return If the typeface was created by this font.
     */
    boolean owns(Typeface typeface) {
        return cache.containsValue(typeface);
    }

    private Typeface create(int weight, boolean italic) {
        if (info.hasWeightAxis) {
            Typeface variable = createVariable(weight, italic);
            if (variable != null) {
                return variable;
            }
        }

        if (Utils.isSDKAbove(28)) {
            return Typeface.create(base, weight, italic);
        }

        // Before Android 9 only bold and italic can be selected.
        int style = weight >= SEMI_BOLD_WEIGHT ? Typeface.BOLD : Typeface.NORMAL;
        if (italic) {
            style |= Typeface.ITALIC;
        }
        return Typeface.create(base, style);
    }

    @Nullable
    private Typeface createVariable(int weight, boolean italic) {
        try {
            final int axisWeight = Math.max(info.minWeight, Math.min(info.maxWeight, weight));
            StringBuilder settings = new StringBuilder("'wght' ").append(axisWeight);
            if (info.hasItalicAxis) {
                settings.append(", 'ital' ").append(italic ? 1 : 0);
            }

            Typeface weighted = new Typeface.Builder(file)
                    .setFontVariationSettings(settings.toString())
                    .setWeight(axisWeight)
                    .setItalic(italic && info.hasItalicAxis)
                    .build();
            if (weighted == null || !italic || info.hasItalicAxis) {
                return weighted;
            }

            // The font has no italic, so the platform slants it.
            return Utils.isSDKAbove(28)
                    ? Typeface.create(weighted, axisWeight, true)
                    : Typeface.create(weighted, Typeface.ITALIC);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not create the variable font weight: " + weight, ex);
            return null;
        }
    }
}
