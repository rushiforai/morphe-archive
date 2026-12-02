/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

/** The system bar icons of the full player, which the app forces to white. */
public final class Bars {
    private Bars() {
    }

    /** Whether the bar icons should be dark: in the light theme, where the player is pale. */
    public static boolean darkIcons(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night != Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * The color of the selected tab's glyph in the bottom bar: dark in the light theme and light in the dark one, so it
     * reads on the pale accent pill.
     *
     * @param context any context of the app
     * @return the glyph color
     */
    public static int selectedGlyph(Context context) {
        boolean light = darkIcons(context);
        if (Build.VERSION.SDK_INT >= 31) {
            return context.getColor(light ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_100);
        }
        return light ? 0xFF000000 : 0xFFFFFFFF;
    }
}
