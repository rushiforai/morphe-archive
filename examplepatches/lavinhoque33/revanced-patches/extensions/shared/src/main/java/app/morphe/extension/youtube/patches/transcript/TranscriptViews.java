/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Creates the texts and icons of the transcript sheets.
 */
final class TranscriptViews {

    private static final int SECONDARY_TEXT_ALPHA = 0xB3;

    private TranscriptViews() {
    }

    static TextView createText(Context context, float sizeSp) {
        TextView view = new TextView(context);
        view.setTextSize(sizeSp);
        view.setTextColor(ThemeUtils.getAppForegroundColor());
        return view;
    }

    static TextView createSecondaryText(Context context, float sizeSp) {
        TextView view = createText(context, sizeSp);
        view.setTextColor(withAlpha(ThemeUtils.getAppForegroundColor(), SECONDARY_TEXT_ALPHA));
        return view;
    }

    static TextView createTitle(Context context, String text) {
        TextView view = createText(context, 16);
        view.setText(text);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        setSingleLine(view);
        return view;
    }

    static void setSingleLine(TextView view) {
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
    }

    static int withAlpha(int color, int alpha) {
        return color & 0x00FFFFFF | alpha << 24;
    }

    /**
     * @return The icon in the color, or null if the app does not have it.
     */
    @Nullable
    static Drawable createIcon(String name, int color) {
        Drawable icon = ResourceUtils.getDrawable(name);
        if (icon == null) {
            return null;
        }

        // Drawables of a resource share their state, so the tint is set on a copy.
        icon = icon.mutate();
        icon.setTint(color);
        return icon;
    }
}
