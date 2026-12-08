/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for Hushfacebook (Facebook), 2026, and from there for HushThreads (Threads), 2026.
 */
package app.zaxor.extension.threads.settings;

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

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.Utils;

/**
 * The top of the main settings page: HushThreads' logo at the start, with its name in the logo's
 * blues and the version line beside it, over the notice, the search and the rows. Nothing on it
 * can be tapped. HushGram's is a row of its list; this list's rows are counted and placed by
 * position, so the row goes straight into the page's {@link HeaderColumn}, which slides it up
 * under the bar as the list scrolls.
 */
final class SettingsHeader {
    /** Tags of its parts, for the tests. */
    static final String ICON = "hushthreads-header-icon";
    static final String NAME = "hushthreads-header-name";
    static final String VERSION = "hushthreads-header-version";
    /** The drawable the settings patch adds for the icon, as SettingsLogo.kt names it. */
    static final String LOGO = "zaxor_threads_settings_logo";

    private SettingsHeader() {
    }

    /** The row holding all three. */
    static final String ROW = "hushthreads-header";
    /** The logo's size, and the room between it and the name. */
    static final int LOGO_DP = 44;
    static final int LOGO_GAP_DP = 12;

    /**
     * Adds the header to [column], in [colors]: the logo at the start, with the name and the version
     * line beside it, so the page's rows start higher up. Returns the row.
     */
    static LinearLayout addTo(LinearLayout column, ScreenColors colors) {
        Context context = column.getContext();
        AuroraConfig cfg = AuroraConfig.load(context);
        AuroraTokens.AuroraPalette ap = ScreenColors.aurora(context);
        float density = context.getResources().getDisplayMetrics().density;
        int side = Math.round(ScreenColors.CARD_SIDE_DP * density);

        LinearLayout outer = new LinearLayout(context);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPaddingRelative(side, Math.round(8 * density), side, Math.round(8 * density));

        AuroraGraphics.AuroraHeroContainer hero = new AuroraGraphics.AuroraHeroContainer(context, ap);

        LinearLayout row = new LinearLayout(context);
        row.setTag(ROW);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(Math.round(14 * density), Math.round(14 * density),
                Math.round(14 * density), Math.round(14 * density));

        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        icon.setImageDrawable(icon(context, colors));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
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
        name.setText("Threads X0R");
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setAccessibilityHeading(true);
        ShimmerTitle.wear(name, ap.heroMid);
        text.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(context);
        version.setTag(VERSION);
        float hz = AuroraMotion.detectRefreshRate(context);
        version.setText(L10n.f("Version %1$s for Threads %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))
                + " • " + AuroraConfig.themePresetName(cfg.themePreset, false)
                + String.format(java.util.Locale.US, " • %.0fHz", hz));
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        version.setTextColor(ap.textSecondary);
        version.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams versionSpace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        versionSpace.topMargin = Math.round(2 * density);
        text.addView(version, versionSpace);

        hero.addView(row);
        outer.addView(hero);
        column.addView(outer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return outer;
    }

    /**
     * HushThreads' logo, which the settings patch writes into res/drawable-nodpi so it ships with
     * every patched build. Without it, the app's own launcher icon, which Icon style may have redrawn,
     * or the patched mark the Built-in changes section wears when the package has none to give.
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
