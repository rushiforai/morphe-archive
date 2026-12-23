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

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/**
 * The top of the main settings page: HushPinterest's logo at the start, with its name and the
 * version line beside it, over the notice, the search and the rows. Nothing on it
 * can be tapped. HushGram's is a row of its list; this list's rows are counted and placed by
 * position, so the row goes straight into the page's {@link HeaderColumn}, which slides it up
 * under the bar as the list scrolls.
 */
final class SettingsHeader {
    /** Tags of its parts, for the tests. */
    static final String ICON = "hushpinterest-header-icon";
    static final String NAME = "hushpinterest-header-name";
    static final String VERSION = "hushpinterest-header-version";
    /** The drawable the settings patch adds for the icon, as SettingsLogo.kt names it. */
    static final String LOGO = "hushpinterest_settings_logo";

    private SettingsHeader() {
    }

    /** The row holding all three. */
    static final String ROW = "hushpinterest-header";
    /** The logo's size, and the room between it and the name. */
    static final int LOGO_DP = 44;
    static final int LOGO_GAP_DP = 12;
    /**
     * The least the name goes down to, here and in the bar. At 12 it lost its end at twice the text
     * size on a screen 262 dp wide, which a zoomed display comes close to.
     */
    static final int NAME_LEAST_SP = 8;

    /**
     * Adds the header to [column], in [colors]: the logo at the start, with the name and the version
     * line beside it, so the page's rows start higher up. Returns the row.
     */
    static LinearLayout addTo(LinearLayout column, ScreenColors colors) {
        Context context = column.getContext();
        float density = context.getResources().getDisplayMetrics().density;
        int side = Math.round((ScreenColors.CARD_SIDE_DP + 14) * density);

        LinearLayout row = new LinearLayout(context);
        row.setTag(ROW);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(side, Math.round(12 * density), side, Math.round(8 * density));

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

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText("HushPinterest");
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        // One word, so it can't wrap: at large text it gets smaller rather than losing its end.
        name.setMaxLines(1);
        name.setAutoSizeTextTypeUniformWithConfiguration(NAME_LEAST_SP, 22, 1, TypedValue.COMPLEX_UNIT_SP);
        name.setAccessibilityHeading(true);
        name.setTextColor(colors.title);
        text.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(context);
        version.setTag(VERSION);
        version.setText(L10n.f("Version %1$s for Pinterest %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName())));
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        version.setTextColor(colors.summary);
        version.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams versionSpace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        versionSpace.topMargin = Math.round(2 * density);
        text.addView(version, versionSpace);

        column.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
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
