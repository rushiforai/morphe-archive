/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for Hushfacebook (Facebook), 2026, and from there for HushThreads (Threads), 2026.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.Logger;

/**
 * The main settings page's name in the bar beside Back (the 2026-12-28 redesign): HushPinterest's
 * logo and its name on one line. Back sat alone on a bar over a header row of its own, and the two
 * took about 100 dp before the first setting. The version and build sit under About.
 */
final class SettingsHeader {
    /** Tags of its parts, for the tests. */
    static final String ICON = "hushpinterest-header-icon";
    static final String NAME = "hushpinterest-header-name";
    /** The drawable the settings patch adds for the icon, as SettingsLogo.kt names it. */
    static final String LOGO = "hushpinterest_settings_logo";

    private SettingsHeader() {
    }

    /** The row holding both. */
    static final String ROW = "hushpinterest-header";
    /** The logo's size, and the room between it and the name. */
    static final int LOGO_DP = 26;
    static final int LOGO_GAP_DP = 10;
    /** The name's size, the same as a category page's name in the bar. */
    static final int NAME_SP = 20;
    /**
     * The least a name in the bar goes down to. At 12 the main page's name lost its end at twice the
     * text size on a screen 262 dp wide, which a zoomed display comes close to.
     */
    static final int NAME_LEAST_SP = 8;

    /** The logo and the name, in [colors], for the bar. */
    static LinearLayout brand(Context context, ScreenColors colors) {
        float density = context.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(context);
        row.setTag(ROW);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        icon.setImageDrawable(icon(context, colors));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = Math.round(LOGO_DP * density);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(size, size);
        iconSpace.setMarginEnd(Math.round(LOGO_GAP_DP * density));
        row.addView(icon, iconSpace);
        // Past 130% the name needs the logo's room to stay whole between Back and the search button.
        if (context.getResources().getConfiguration().fontScale > 1.3f) icon.setVisibility(View.GONE);

        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText("HushPinterest");
        // Plain, in the title color on one line, as a category's name is beside Back.
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, NAME_SP);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setTextColor(colors.title);
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        fitName(name);
        name.setAccessibilityHeading(true);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    /**
     * One line that shrinks to fit rather than cut a word off, for a long translated page name at a
     * large font size: the bar has no room for a second line.
     */
    static void fitName(TextView name) {
        name.setMaxLines(1);
        name.setAutoSizeTextTypeUniformWithConfiguration(NAME_LEAST_SP, NAME_SP, 1, TypedValue.COMPLEX_UNIT_SP);
    }

    /**
     * HushPinterest's logo, which the settings patch writes into res/drawable-nodpi so it ships with
     * every patched build. Without it, the app's own launcher icon, or the patched mark when the
     * package has none to give.
     */
    static Drawable icon(Context context, ScreenColors colors) {
        Drawable own = bundledLogo(context);
        if (own == null) own = launcherIcon(context);
        return own != null ? own : SettingsIcons.icon(context, SettingsIcons.PATCHED, colors.heading);
    }

    @Nullable
    private static Drawable bundledLogo(Context context) {
        try {
            int id = context.getResources().getIdentifier(LOGO, "drawable", context.getPackageName());
            return id == 0 ? null : context.getResources().getDrawable(id, context.getTheme());
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not load the settings logo", ex);
            return null;
        }
    }

    @Nullable
    private static Drawable launcherIcon(Context context) {
        try {
            int id = context.getApplicationInfo().icon;
            if (id == 0) return null;
            return context.getPackageManager().getApplicationIcon(context.getApplicationInfo());
        } catch (RuntimeException ex) {
            Logger.printException(() -> "Could not load the launcher icon", ex);
            return null;
        }
    }
}
