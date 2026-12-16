/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.StateSet;
import android.widget.TextView;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.utils.ThemeUtils;

/** A tint over the existing toolbar, including on devices without blur support. */
final class GlassWideSearchBar {
    // The luminance at which black and white have equal WCAG contrast.
    private static final float CONTRAST_MIDPOINT = 0.179f;
    private static final int TINT_ALPHA = 26;
    private static final int AMBIENT_SCRIM_ALPHA = 174;
    private static final int DARK_AMBIENT_SCRIM_CHANNEL = 40;
    private static final int LIGHT_AMBIENT_SCRIM_CHANNEL = 215;

    private GlassWideSearchBar() {
    }

    static void style(TextView searchBox) {
        style(searchBox, ThemeUtils.getAppBackgroundColor(), Settings.INTERFACE_AMBIENT_COLORS.get());
    }

    static void style(TextView searchBox, int themeColor, boolean ambientColors) {
        boolean darkTheme = Color.luminance(themeColor) < CONTRAST_MIDPOINT;
        int foreground;
        int tint;

        if (ambientColors) {
            // The live toolbar glow can change color while scrolling. Bound the resulting surface even
            // over white or black, while still letting the live color show through the pill.
            int channel = darkTheme ? DARK_AMBIENT_SCRIM_CHANNEL : LIGHT_AMBIENT_SCRIM_CHANNEL;
            tint = Color.argb(AMBIENT_SCRIM_ALPHA, channel, channel, channel);
            foreground = darkTheme ? Color.WHITE : Color.BLACK;
        } else {
            int channel = darkTheme ? 255 : 0;
            tint = Color.argb(TINT_ALPHA, channel, channel, channel);
            int surface = Color.rgb(
                    blend(Color.red(themeColor), channel),
                    blend(Color.green(themeColor), channel),
                    blend(Color.blue(themeColor), channel));
            foreground = Color.luminance(surface) < CONTRAST_MIDPOINT ? Color.WHITE : Color.BLACK;
        }

        searchBox.setTextColor(foreground);

        int start = searchBox.getPaddingStart();
        int top = searchBox.getPaddingTop();
        int end = searchBox.getPaddingEnd();
        int bottom = searchBox.getPaddingBottom();

        // The state layer moves the surface away from the foreground, so focus and press can't reduce contrast.
        int ripple = foreground == Color.WHITE ? 0x26000000 : 0x26FFFFFF;
        // Inset the painted pill; the whole view remains a search touch target.
        searchBox.setBackground(new InsetDrawable(
                new RippleDrawable(
                        ColorStateList.valueOf(ripple), pillWithFocus(tint, foreground), pill(Color.WHITE)),
                0, Dim.dp8, 0, Dim.dp8));
        searchBox.setDefaultFocusHighlightEnabled(false);
        searchBox.setPaddingRelative(start, top, end, bottom);
    }

    private static int blend(int base, int tint) {
        return (base * (255 - TINT_ALPHA) + tint * TINT_ALPHA + 127) / 255;
    }

    private static StateListDrawable pillWithFocus(int tint, int foreground) {
        // On near-black and near-white backgrounds the safe ripple alone may be hard to see.
        GradientDrawable focused = pill(tint);
        focused.setStroke(Dim.dp2, foreground);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(StateSet.WILD_CARD, pill(tint));
        return states;
    }

    private static GradientDrawable pill(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(Dim.dp24);
        return drawable;
    }
}
