/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.util.Log;
import android.util.SparseArray;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Swaps the fonts the app bundles for the system font. Every font of the app, Compose text and the conventional commit
 * pills included, is loaded by one ResourcesCompat.getFont, which asks {@link #override} first. The monospace font of
 * code is left as it is.
 */
@SuppressWarnings("unused")
public final class FontStyle {
    static final String KEY = "fakh_font_style";
    static final String DEFAULT = "default";
    static final String SYSTEM = "system";
    private static final SparseArray<Typeface> CACHE = new SparseArray<>();

    private FontStyle() {
    }

    /** The chosen style, {@value #DEFAULT} until the user picks one. */
    static String style() {
        return SYSTEM.equals(Features.text(KEY, DEFAULT)) ? SYSTEM : DEFAULT;
    }

    /** The label of a style in the sheet and under the row. */
    static String choice(String style) {
        return SYSTEM.equals(style) ? I18n.tr("System font") : I18n.tr("Default");
    }

    /**
     * Injected at the start of the app's ResourcesCompat.getFont. Returns the typeface to use instead of the font
     * resource, or null to let the app load the font itself.
     *
     * @param context the context the font is loaded for
     * @param id      the id of the font resource
     * @return the system typeface that takes the place of the font, or null
     */
    public static Typeface override(Context context, int id) {
        try {
            if (!Features.has(KEY) || !SYSTEM.equals(style())) return null;
            Typeface cached = CACHE.get(id);
            if (cached != null) return cached;
            String name = context.getResources().getResourceEntryName(id);
            boolean italic = name.endsWith("_italic");
            int weight;
            if (name.startsWith("roboto_mono")) return null;
            else if (name.contains("light")) weight = 300;
            else if (name.contains("medium")) weight = 500;
            else if (name.contains("semibold")) weight = 600;
            else if (name.contains("bold")) weight = 700;
            else if (name.startsWith("inter") || name.startsWith("monasans")) weight = 400;
            else return null;
            Typeface typeface = Build.VERSION.SDK_INT >= 28
                    ? Typeface.create(Typeface.DEFAULT, weight, italic)
                    : Typeface.create(Typeface.DEFAULT, weight >= 600
                            ? (italic ? Typeface.BOLD_ITALIC : Typeface.BOLD)
                            : (italic ? Typeface.ITALIC : Typeface.NORMAL));
            CACHE.put(id, typeface);
            return typeface;
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Font style", error);
            return null;
        }
    }
}
