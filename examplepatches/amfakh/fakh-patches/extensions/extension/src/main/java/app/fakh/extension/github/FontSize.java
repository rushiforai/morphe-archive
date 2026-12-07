/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;
import android.webkit.WebView;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;

/**
 * Scales the text of every screen by the percentage the user picked, on top of the system font size. The scale is part
 * of each activity's override configuration, which both the views and Compose read their text size from.
 */
@SuppressWarnings("unused")
public final class FontSize {
    static final String KEY = "fakh_font_size";
    /** The percentages the sheet offers; 100 leaves the text as the system sizes it. */
    static final int[] PERCENTS = {80, 85, 90, 95, 100, 110, 120};
    private static final int DEFAULT = 100;

    private FontSize() {
    }

    /** The chosen percentage, {@value #DEFAULT} until the user picks one. */
    static int percent() {
        try {
            int saved = Integer.parseInt(Features.text(KEY, String.valueOf(DEFAULT)));
            for (int percent : PERCENTS) {
                if (percent == saved) return saved;
            }
        } catch (NumberFormatException ignored) {
            // Falls through to the default.
        }
        return DEFAULT;
    }

    /** The label of a choice in the sheet and under the row. */
    static String choice(int percent) {
        return percent == DEFAULT ? I18n.tr("Default") : percent + "%";
    }

    /**
     * Injected at the start of every activity's attachBaseContext. The scale goes into the activity's own override
     * configuration, which the system keeps on its resources through every configuration change, so a screen that
     * comes back with Back keeps it.
     *
     * @param activity the activity that is attaching
     * @param base     its base context, which has the system's font scale
     */
    public static void attach(Activity activity, Context base) {
        try {
            int percent = percent();
            if (!Features.has(KEY) || percent == DEFAULT) return;
            Configuration override = new Configuration();
            override.fontScale = base.getResources().getConfiguration().fontScale * percent / 100f;
            activity.applyOverrideConfiguration(override);
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Font size", error);
        }
    }

    /**
     * Injected into the constructor of the WebView that renders markdown, whose text is sized in CSS pixels and so
     * ignores the scale of the resources.
     *
     * @param view the new markdown view
     */
    public static void markdownView(WebView view) {
        try {
            if (Features.has(KEY)) view.getSettings().setTextZoom(percent());
        } catch (RuntimeException error) {
            Log.w("FakhPatches", "Font size", error);
        }
    }
}
