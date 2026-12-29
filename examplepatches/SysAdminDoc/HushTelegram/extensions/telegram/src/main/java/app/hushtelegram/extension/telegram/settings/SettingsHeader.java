/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram), by way of HushThreads.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for Hushfacebook (Facebook), 2026, and from there for HushThreads (Threads), 2026.
 *
 */
package app.hushtelegram.extension.telegram.settings;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.Logger;

/**
 * The main settings page's name in the bar beside Back (the 2026-12-28 redesign): HushTelegram's
 * logo before the bar's title, which reads "HushTelegram" there. Back sat alone on a bar over a
 * header row of its own with a version line, and the two took about 100 dp before the first
 * setting. The version and build sit under About.
 */
final class SettingsHeader {
    /** The logo's tag, for the tests. */
    static final String ICON = "hushtelegram-header-icon";
    /** HushTelegram's own launcher icon, which the Icon style patch adds as a mipmap. */
    static final String LOGO = "hush_launcher";

    private SettingsHeader() {
    }

    /** The logo's size, and the room between it and the name. */
    static final int LOGO_DP = 26;
    static final int LOGO_GAP_DP = 10;
    /** The name's size in the bar, the same on the main page and a category's. */
    static final int NAME_SP = 20;

    /**
     * The logo for the bar, in [colors], with its gap before the name. Past 130% the name needs the
     * logo's room to stay whole between Back and the search button, so it's gone there.
     */
    static ImageView logo(Context context, ScreenColors colors) {
        float density = context.getResources().getDisplayMetrics().density;
        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        icon.setImageDrawable(icon(context, colors));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        icon.setPaddingRelative(Math.round(4 * density), 0, 0, 0);
        if (bigText(context)) icon.setVisibility(View.GONE);
        return icon;
    }

    /** Whether the text is set past 130%, where the logo gives the name its room. */
    static boolean bigText(Context context) {
        return context.getResources().getConfiguration().fontScale > 1.3f;
    }

    /**
     * One line that shrinks to fit rather than cut a word off, for a long translated page name at a
     * large font size: the bar has no room for a second line.
     */
    static void fitName(TextView name) {
        name.setMaxLines(1);
        name.setAutoSizeTextTypeUniformWithConfiguration(12, NAME_SP, 1, TypedValue.COMPLEX_UNIT_SP);
    }

    /**
     * HushTelegram's logo, which the Icon style patch writes into the mipmaps. A build patched
     * without it has the app's own launcher icon here, or the patched mark when the package has
     * none to give.
     */
    static Drawable icon(Context context, ScreenColors colors) {
        Drawable own = bundledLogo(context);
        if (own == null) own = launcherIcon(context);
        return own != null ? own : SettingsIcons.icon(context, SettingsIcons.PATCHED, colors.heading);
    }

    @Nullable
    private static Drawable bundledLogo(Context context) {
        try {
            int id = context.getResources().getIdentifier(LOGO, "mipmap", context.getPackageName());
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
