/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.download;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.TypedValue;

import app.hushgram.extension.shared.Utils;

public final class FeedDownloadButton {
    private static final String ICON_COLOR_ATTR = "igds_color_primary_icon";

    private FeedDownloadButton() {
    }

    /** The color of Instagram's own icons on [context]'s screen. */
    public static int iconColor(Context context) {
        Resources resources = context.getResources();
        int attr = resources.getIdentifier(ICON_COLOR_ATTR, "attr", Utils.resourcePackage(context));
        TypedValue value = new TypedValue();
        if (attr != 0 && context.getTheme().resolveAttribute(attr, value, true)) {
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) return value.data;
            if (value.resourceId != 0) return context.getColor(value.resourceId);
        }
        boolean night = (resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return night ? 0xFFFFFFFF : 0xFF262626;
    }
}
